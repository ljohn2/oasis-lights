package com.local.oasislights.ui

import android.graphics.Color as AndroidColor
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import com.local.oasislights.data.OasisConstants

@Composable
fun ColorPickerDialog(
    title: String,
    initialRgb: Int,
    onColorChange: (Int) -> Unit,
    onDismiss: () -> Unit,
) {
    val initialHsv = remember(initialRgb) {
        FloatArray(3).also {
            AndroidColor.colorToHSV(0xFF000000.toInt() or (initialRgb and 0xFFFFFF), it)
        }
    }
    var hue by remember { mutableFloatStateOf(initialHsv[0]) }
    var sat by remember { mutableFloatStateOf(initialHsv[1].coerceAtLeast(0.6f)) }

    val currentRgb = remember(hue, sat) {
        AndroidColor.HSVToColor(floatArrayOf(hue, sat, 1f)) and 0xFFFFFF
    }
    val currentColor = Color(0xFF000000.toInt() or currentRgb)

    val hueGradient = remember {
        Brush.horizontalGradient(
            listOf(
                Color.Red,
                Color.Yellow,
                Color.Green,
                Color.Cyan,
                Color.Blue,
                Color.Magenta,
                Color.Red,
            )
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(dismissOnClickOutside = false),
        containerColor = Color(0xFF18181B),
        titleContentColor = Color(0xFFF4F4F5),
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(currentColor)
                        .border(2.dp, Color.White.copy(alpha = 0.6f), CircleShape)
                )
                Column {
                    Text(title, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                    Text(
                        OasisConstants.formatHex(currentRgb),
                        fontSize = 12.sp,
                        color = Color(0xFFA1A1AA),
                    )
                }
            }
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text("Hue", fontSize = 12.sp, color = Color(0xFFA1A1AA))
                Spacer(Modifier.height(6.dp))
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(36.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .pointerInput(Unit) {
                            detectTapGestures { offset ->
                                hue = ((offset.x / size.width).coerceIn(0f, 1f)) * 360f
                                val rgb = AndroidColor.HSVToColor(floatArrayOf(hue, sat, 1f)) and 0xFFFFFF
                                onColorChange(rgb)
                            }
                        }
                        .pointerInput(Unit) {
                            detectDragGestures { change, _ ->
                                change.consume()
                                hue = ((change.position.x / size.width).coerceIn(0f, 1f)) * 360f
                                val rgb = AndroidColor.HSVToColor(floatArrayOf(hue, sat, 1f)) and 0xFFFFFF
                                onColorChange(rgb)
                            }
                        }
                ) {
                    drawRect(brush = hueGradient)
                    val cx = (hue / 360f) * size.width
                    drawCircle(
                        color = Color.White,
                        radius = 12.dp.toPx(),
                        center = Offset(cx, size.height / 2f),
                        style = Stroke(width = 3.dp.toPx()),
                    )
                }

                Spacer(Modifier.height(16.dp))
                Text(
                    "Saturation ${(sat * 100).toInt()}%",
                    fontSize = 12.sp,
                    color = Color(0xFFA1A1AA),
                )
                Slider(
                    value = sat,
                    onValueChange = {
                        sat = it
                        val rgb = AndroidColor.HSVToColor(floatArrayOf(hue, sat, 1f)) and 0xFFFFFF
                        onColorChange(rgb)
                    },
                    valueRange = 0.05f..1f,
                    colors = SliderDefaults.colors(
                        thumbColor = currentColor,
                        activeTrackColor = currentColor,
                    ),
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Done", color = Color(0xFFF59E0B), fontWeight = FontWeight.SemiBold)
            }
        },
    )
}
