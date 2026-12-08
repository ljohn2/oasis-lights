package com.local.oasislights.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.local.oasislights.MainActivity
import com.local.oasislights.R
import com.local.oasislights.data.OasisApi
import com.local.oasislights.data.TokenStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.json.JSONObject

class OasisWidgetProvider : AppWidgetProvider() {

    companion object {
        const val ACTION_WIDGET = "com.local.oasislights.WIDGET_ACTION"
        private const val EXTRA_CMD = "cmd"
        private const val CMD_ON = "on"
        private const val CMD_OFF = "off"
        private const val CMD_CANDLE = "candle"
        private const val CMD_GLOW = "glow"
        private const val CMD_BRIGHT = "bright"

        fun updateAll(context: Context, statusText: String = "Ready") {
            val mgr = AppWidgetManager.getInstance(context)
            val ids = mgr.getAppWidgetIds(ComponentName(context, OasisWidgetProvider::class.java))
            for (id in ids) {
                mgr.updateAppWidget(id, buildViews(context, statusText))
            }
        }

        private fun buildViews(context: Context, statusText: String): RemoteViews {
            val views = RemoteViews(context.packageName, R.layout.oasis_widget)
            views.setTextViewText(R.id.widget_status, statusText)

            val openIntent = PendingIntent.getActivity(
                context,
                0,
                Intent(context, MainActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                },
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
            views.setOnClickPendingIntent(R.id.widget_title, openIntent)

            fun cmdIntent(cmd: String, reqCode: Int): PendingIntent {
                val i = Intent(context, OasisWidgetProvider::class.java).apply {
                    action = ACTION_WIDGET
                    putExtra(EXTRA_CMD, cmd)
                }
                return PendingIntent.getBroadcast(
                    context,
                    reqCode,
                    i,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
                )
            }

            views.setOnClickPendingIntent(R.id.btn_all_on, cmdIntent(CMD_ON, 1))
            views.setOnClickPendingIntent(R.id.btn_all_off, cmdIntent(CMD_OFF, 2))
            views.setOnClickPendingIntent(R.id.btn_candle, cmdIntent(CMD_CANDLE, 3))
            views.setOnClickPendingIntent(R.id.btn_glow, cmdIntent(CMD_GLOW, 4))
            views.setOnClickPendingIntent(R.id.btn_bright, cmdIntent(CMD_BRIGHT, 5))
            return views
        }
    }

    override fun onUpdate(context: Context, mgr: AppWidgetManager, appWidgetIds: IntArray) {
        val signedIn = TokenStore(context).load() != null
        val status = if (signedIn) "Ready" else "Sign in in app"
        for (id in appWidgetIds) {
            mgr.updateAppWidget(id, buildViews(context, status))
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action != ACTION_WIDGET) return
        val cmd = intent.getStringExtra(EXTRA_CMD) ?: return

        val pending = goAsync()
        updateAll(context, "Sending…")
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val store = TokenStore(context)
                if (store.load() == null) {
                    updateAll(context, "Sign in in app")
                    return@launch
                }
                val api = OasisApi(store)
                var nodes = store.loadNodes()
                if (nodes.isEmpty()) {
                    api.getLights()
                    nodes = store.loadNodes()
                }
                if (nodes.isEmpty()) {
                    updateAll(context, "No bulbs")
                    return@launch
                }
                val entries = nodes.map { n ->
                    val dev = JSONObject()
                    when (cmd) {
                        CMD_ON -> dev.put(n.keyPower, true)
                        CMD_OFF -> dev.put(n.keyPower, false)
                        CMD_CANDLE -> dev.put(n.keyPower, true).put(n.keyCct, 2000)
                        CMD_GLOW -> dev.put(n.keyPower, true).put(n.keyCct, 2800)
                        CMD_BRIGHT -> dev.put(n.keyPower, true).put(n.keyCct, 4000)
                    }
                    n.id to JSONObject().put(n.device, dev)
                }
                api.putParamsSync(entries)
                val label = when (cmd) {
                    CMD_ON -> "All On"
                    CMD_OFF -> "All Off"
                    CMD_CANDLE -> "Candle 2000K"
                    CMD_GLOW -> "Glow 2800K"
                    CMD_BRIGHT -> "Bright 4000K"
                    else -> "Done"
                }
                updateAll(context, label)
            } catch (_: Exception) {
                updateAll(context, "Failed")
            } finally {
                pending.finish()
            }
        }
    }
}
