package com.local.oasislights.ui

import android.graphics.Color as AndroidColor
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.local.oasislights.OasisUiState
import com.local.oasislights.OasisViewModel
import com.local.oasislights.data.OasisConstants
import com.local.oasislights.data.OasisLight
import kotlin.math.abs
import kotlin.math.pow
import kotlin.math.roundToInt

private val BgOled = Color(0xFF070709)
private val CardSurface = Color(0xFF131317)
private val CardElevated = Color(0xFF1A1A20)
private val Hairline = Color(0xFF26262E)
private val TextMain = Color(0xFFF6F6F8)
private val TextSub = Color(0xFF9A9AA6)
private val WarmGold = Color(0xFFFFB240)
private val ErrorCoral = Color(0xFFFF6B6B)

private fun kelvinToComposeColor(kelvin: Int): Color {
    val t = ((kelvin - 1000) / 3000f).coerceIn(0f, 1f)
    val g = (68 + 178 * t.toDouble().pow(0.82)).roundToInt().coerceIn(0, 255)
    val b = (14 + 225 * t.toDouble().pow(1.38)).roundToInt().coerceIn(0, 255)
    return Color(255, g, b)
}

private fun lightDisplayColor(on: Boolean, kelvin: Int, colorRgb: Int?): Color {
    if (!on) return Color(0xFF3A3A44)
    return if (colorRgb != null) Color(0xFF000000.toInt() or (colorRgb and 0xFFFFFF))
    else kelvinToComposeColor(kelvin)
}

private fun inferRoomTitle(lights: List<OasisLight>): String {
    val prefixes = lights.mapNotNull { l ->
        Regex("^(.+?)[- ]ambient\\d*[- ]?", RegexOption.IGNORE_CASE)
            .find(l.name)
            ?.groupValues
            ?.getOrNull(1)
            ?.trim()
            ?.takeIf { it.isNotEmpty() }
    }.distinct()
    return if (prefixes.size == 1) prefixes.first() else "Oasis Lights"
}

private fun shortBulbName(name: String, roomPrefix: String? = null): String {
    var cleaned = name
    if (!roomPrefix.isNullOrBlank()) {
        cleaned = cleaned.replace(Regex("^${Regex.escape(roomPrefix)}[- ]?", RegexOption.IGNORE_CASE), "")
    }
    return cleaned
        .replace(Regex("^ambient\\d*[- ]?", RegexOption.IGNORE_CASE), "Bulb ")
        .trim()
        .ifEmpty { name }
}

@Composable
fun OasisRoot(vm: OasisViewModel) {
    val ui by vm.state.collectAsState()
    Surface(modifier = Modifier.fillMaxSize(), color = BgOled) {
        if (!ui.signedIn) {
            LoginScreen(ui = ui, onLogin = vm::login)
        } else {
            DashboardScreen(vm = vm, ui = ui)
        }
    }
}

@Composable
private fun LoginScreen(ui: OasisUiState, onLogin: (String, String) -> Unit) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(WarmGold.copy(alpha = 0.22f), Color.Transparent),
                    center = Offset(500f, 220f),
                    radius = 900f,
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(horizontal = 28.dp),
            verticalArrangement = Arrangement.Center,
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            listOf(Color(0xFFFFF3CC), WarmGold, WarmGold.copy(alpha = 0.2f))
                        )
                    )
            )
            Spacer(Modifier.height(20.dp))
            Text("Oasis", color = TextMain, fontSize = 34.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.5).sp)
            Spacer(Modifier.height(6.dp))
            Text(
                "Sign in to control your bulbs directly from anywhere.",
                color = TextSub,
                fontSize = 14.sp,
                lineHeight = 20.sp,
            )
            Spacer(Modifier.height(28.dp))

            val fieldColors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = WarmGold,
                unfocusedBorderColor = Hairline,
                focusedContainerColor = CardSurface,
                unfocusedContainerColor = CardSurface,
                focusedTextColor = TextMain,
                unfocusedTextColor = TextMain,
                focusedLabelColor = WarmGold,
                unfocusedLabelColor = TextSub,
                cursorColor = WarmGold,
            )

            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Email") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                colors = fieldColors,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Password") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                colors = fieldColors,
                modifier = Modifier.fillMaxWidth(),
            )

            if (ui.error != null) {
                Spacer(Modifier.height(12.dp))
                Text(ui.error, color = ErrorCoral, fontSize = 13.sp)
            }

            Spacer(Modifier.height(22.dp))
            Button(
                onClick = { onLogin(email, password) },
                enabled = !ui.loading && email.isNotBlank() && password.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = WarmGold, contentColor = BgOled),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
            ) {
                if (ui.loading) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), color = BgOled, strokeWidth = 2.dp)
                } else {
                    Text("Sign In", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DashboardScreen(vm: OasisViewModel, ui: OasisUiState) {
    var selectedLightId by remember { mutableStateOf<String?>(null) }
    var mainTab by remember { mutableIntStateOf(0) } // 0 = Lights, 1 = Schedules
    var roomTab by remember { mutableIntStateOf(0) } // 0 = Warmth, 1 = Color

    val anyOn = ui.lights.any { it.power }
    val onLights = ui.lights.filter { it.power }
    val refLights = onLights.ifEmpty { ui.lights }
    val avgB = if (refLights.isNotEmpty()) refLights.map { it.brightness }.average().roundToInt() else 80
    val avgK = if (refLights.isNotEmpty()) ((refLights.map { it.kelvin }.average() / 100.0).roundToInt() * 100) else 2800
    val colorLights = onLights.mapNotNull { it.colorRgb }
    val roomColorRgb = if (anyOn && colorLights.isNotEmpty() && colorLights.size == onLights.size) colorLights.first() else null

    val targetAmbient = if (anyOn) {
        lightDisplayColor(true, avgK, roomColorRgb).copy(alpha = (0.14f + 0.20f * (avgB / 100f)))
    } else {
        Color.Transparent
    }
    val ambientGlow by animateColorAsState(targetAmbient, animationSpec = tween(450), label = "ambient")

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BgOled)
            .background(
                Brush.verticalGradient(
                    colors = listOf(ambientGlow, BgOled),
                    startY = 0f,
                    endY = 950f,
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                val roomTitle = remember(ui.lights) { inferRoomTitle(ui.lights) }
                Column {
                    Text(
                        roomTitle,
                        color = TextMain,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-0.5).sp,
                    )
                    Spacer(Modifier.height(2.dp))
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        val onlineCount = ui.lights.count { it.online }
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(if (onlineCount > 0) Color(0xFF34D399) else ErrorCoral)
                        )
                        val meta = buildString {
                            append("$onlineCount/${ui.lights.size} online")
                            ui.lastAckMs?.let { append(" · ${it}ms") }
                                ?: ui.lastPollMs?.let { append(" · ${it}ms") }
                        }
                        Text(meta, color = TextSub, fontSize = 12.sp)
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    HeaderChip(if (ui.loading) "…" else "Sync", onClick = { vm.refresh() })
                    HeaderChip("Sign Out", muted = true, onClick = { vm.signOut() })
                }
            }

            if (ui.error != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(ErrorCoral.copy(alpha = 0.14f))
                        .border(1.dp, ErrorCoral.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Text(ui.error, color = ErrorCoral, fontSize = 13.sp)
                }
            }

            // Top-level Lights | Schedules switcher
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(CardSurface)
                    .border(1.dp, Hairline, RoundedCornerShape(14.dp))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                val totalScheds = ui.automations.size + ui.colorSchedules.size
                listOf("Lights", "Schedules ($totalScheds)").forEachIndexed { idx, label ->
                    val sel = mainTab == idx
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (sel) CardElevated else Color.Transparent)
                            .clickable { mainTab = idx }
                            .padding(vertical = 9.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            label,
                            color = if (sel) TextMain else TextSub,
                            fontSize = 13.sp,
                            fontWeight = if (sel) FontWeight.SemiBold else FontWeight.Medium,
                        )
                    }
                }
            }

            if (mainTab == 1) {
                SchedulesContent(
                    automations = ui.automations,
                    paused = ui.automationsPaused,
                    colorSchedules = ui.colorSchedules,
                    savedColors = ui.savedColors,
                    onTogglePaused = vm::setAutomationsPaused,
                    onToggleItem = vm::toggleAutomation,
                    onSaveItem = vm::saveAutomation,
                    onDeleteItem = vm::deleteAutomation,
                    onToggleColorSchedule = vm::toggleColorSchedule,
                    onSaveColorSchedule = vm::saveColorSchedule,
                    onDeleteColorSchedule = vm::deleteColorSchedule,
                )
            } else {
            // Master Room Control Panel
            if (ui.lights.isNotEmpty()) {
                val activeTint = lightDisplayColor(anyOn, avgK, roomColorRgb)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(CardSurface.copy(alpha = 0.92f))
                        .border(
                            1.dp,
                            if (anyOn) activeTint.copy(alpha = 0.35f) else Hairline,
                            RoundedCornerShape(24.dp),
                        )
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    // Top row: status + big master power pill
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            GlowOrb(on = anyOn, brightness = avgB, kelvin = avgK, colorRgb = roomColorRgb, sizeDp = 42)
                            Column {
                                Text("All Lights", color = TextMain, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                                Text(
                                    if (anyOn) {
                                        "${onLights.size} on · $avgB% · ${roomColorRgb?.let(OasisConstants::formatHex) ?: "${avgK}K"}"
                                    } else {
                                        "All off"
                                    },
                                    color = TextSub,
                                    fontSize = 12.sp,
                                )
                            }
                        }

                        PowerPill(
                            isOn = anyOn,
                            accent = activeTint,
                            onClick = { vm.setAllPower(!anyOn) },
                        )
                    }

                    // Thick tactile brightness bar
                    BrightnessBar(
                        brightness = avgB,
                        tint = if (anyOn) activeTint else WarmGold,
                        onChange = { vm.setAllBrightness(it) },
                    )

                    // Segmented Warmth | Color switcher
                    ModeSegmentedControl(
                        selected = roomTab,
                        onSelect = { roomTab = it },
                    )

                    if (roomTab == 0) {
                        KelvinSpectrumSlider(
                            kelvin = avgK,
                            onChange = { vm.setAllKelvin(it, immediate = false) },
                        )
                        WarmthPresetStrip(
                            selectedKelvin = if (anyOn && roomColorRgb == null) avgK else null,
                            onSelect = { vm.setAllKelvin(it, immediate = true) },
                        )
                    } else {
                        InlineColorPad(
                            currentRgb = roomColorRgb ?: 0x2563EB,
                            savedColors = ui.savedColors,
                            onColorChange = { rgb, imm -> vm.setAllColor(rgb, immediate = imm) },
                            onSaveColor = vm::saveCustomColor,
                            onRemoveSavedColor = vm::removeCustomColor,
                        )
                    }
                }
            }

            // Individual Bulbs 2x2 Grid
            if (ui.lights.isNotEmpty()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Bulbs", color = TextMain, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                    Text("Tap card for individual controls", color = TextSub, fontSize = 11.sp)
                }

                val tileRoomPrefix = remember(ui.lights) {
                    inferRoomTitle(ui.lights).takeIf { it != "Oasis Lights" }
                }
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    ui.lights.chunked(2).forEach { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            pair.forEach { light ->
                                BulbTile(
                                    light = light,
                                    roomPrefix = tileRoomPrefix,
                                    modifier = Modifier.weight(1f),
                                    onToggle = { vm.setLightPower(light, !light.power) },
                                    onOpen = { selectedLightId = light.id },
                                )
                            }
                            if (pair.size == 1) {
                                Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                }
            } else if (!ui.loading) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 48.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text("No bulbs found", color = TextSub, fontSize = 14.sp)
                }
            }
            }

            Spacer(Modifier.height(12.dp))
        }
    }

    // Individual Bulb Bottom Sheet
    val activeLight = ui.lights.firstOrNull { it.id == selectedLightId }
    if (activeLight != null) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        var bulbTab by remember(activeLight.id) { mutableIntStateOf(if (activeLight.colorRgb != null) 1 else 0) }
        val tint = lightDisplayColor(activeLight.power, activeLight.kelvin, activeLight.colorRgb)

        ModalBottomSheet(
            onDismissRequest = { selectedLightId = null },
            sheetState = sheetState,
            containerColor = Color(0xFF141419),
            dragHandle = {
                Box(
                    modifier = Modifier
                        .padding(vertical = 12.dp)
                        .width(38.dp)
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(Hairline)
                )
            },
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        GlowOrb(
                            on = activeLight.power,
                            brightness = activeLight.brightness,
                            kelvin = activeLight.kelvin,
                            colorRgb = activeLight.colorRgb,
                            sizeDp = 44,
                        )
                        Column {
                            Text(activeLight.name, color = TextMain, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                            Text(
                                if (activeLight.power) {
                                    "${activeLight.brightness}% · ${activeLight.colorRgb?.let(OasisConstants::formatHex) ?: "${activeLight.kelvin}K"}"
                                } else {
                                    "Off"
                                },
                                color = TextSub,
                                fontSize = 12.sp,
                            )
                        }
                    }
                    PowerPill(
                        isOn = activeLight.power,
                        accent = tint,
                        onClick = { vm.setLightPower(activeLight, !activeLight.power) },
                    )
                }

                BrightnessBar(
                    brightness = activeLight.brightness,
                    tint = if (activeLight.power) tint else WarmGold,
                    onChange = { vm.setLightBrightness(activeLight, it) },
                )

                ModeSegmentedControl(selected = bulbTab, onSelect = { bulbTab = it })

                if (bulbTab == 0) {
                    KelvinSpectrumSlider(
                        kelvin = activeLight.kelvin,
                        onChange = { vm.setLightKelvin(activeLight, it, immediate = false) },
                    )
                    WarmthPresetStrip(
                        selectedKelvin = if (activeLight.power && activeLight.colorRgb == null) activeLight.kelvin else null,
                        onSelect = { vm.setLightKelvin(activeLight, it, immediate = true) },
                    )
                } else {
                    InlineColorPad(
                        currentRgb = activeLight.colorRgb ?: 0x2563EB,
                        savedColors = ui.savedColors,
                        onColorChange = { rgb, imm -> vm.setLightColor(activeLight, rgb, immediate = imm) },
                        onSaveColor = vm::saveCustomColor,
                        onRemoveSavedColor = vm::removeCustomColor,
                    )
                }
            }
        }
    }
}

@Composable
private fun HeaderChip(label: String, muted: Boolean = false, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .background(CardSurface)
            .border(1.dp, Hairline, RoundedCornerShape(999.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 7.dp)
    ) {
        Text(label, color = if (muted) TextSub else TextMain, fontSize = 12.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun PowerPill(isOn: Boolean, accent: Color, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .background(if (isOn) accent else CardElevated)
            .border(1.dp, if (isOn) Color.Transparent else Hairline, RoundedCornerShape(999.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 9.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            if (isOn) "ON" else "OFF",
            color = if (isOn) BgOled else TextSub,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.6.sp,
        )
    }
}

@Composable
private fun BrightnessBar(brightness: Int, tint: Color, onChange: (Int) -> Unit) {
    val pct = brightness.coerceIn(1, 100)
    val frac = pct / 100f

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(46.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(CardElevated)
            .border(1.dp, Hairline, RoundedCornerShape(14.dp))
            .pointerInput(Unit) {
                detectTapGestures { offset ->
                    val next = ((offset.x / size.width).coerceIn(0.01f, 1f) * 100f).roundToInt().coerceIn(1, 100)
                    onChange(next)
                }
            }
            .pointerInput(Unit) {
                detectDragGestures { change, _ ->
                    change.consume()
                    val next = ((change.position.x / size.width).coerceIn(0.01f, 1f) * 100f).roundToInt().coerceIn(1, 100)
                    onChange(next)
                }
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val fillW = size.width * frac
            drawRoundRect(
                brush = Brush.horizontalGradient(
                    listOf(tint.copy(alpha = 0.55f), tint.copy(alpha = 0.92f))
                ),
                size = Size(fillW, size.height),
                cornerRadius = CornerRadius(14.dp.toPx(), 14.dp.toPx()),
            )
        }
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                "Brightness",
                color = if (frac > 0.35f) BgOled.copy(alpha = 0.85f) else TextMain,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                "$pct%",
                color = if (frac > 0.82f) BgOled else TextMain,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

@Composable
private fun ModeSegmentedControl(selected: Int, onSelect: (Int) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(CardElevated)
            .padding(3.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        listOf("Warmth", "Color").forEachIndexed { idx, label ->
            val isSel = selected == idx
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(9.dp))
                    .background(if (isSel) Color(0xFF2B2B34) else Color.Transparent)
                    .clickable { onSelect(idx) }
                    .padding(vertical = 8.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    label,
                    color = if (isSel) TextMain else TextSub,
                    fontSize = 13.sp,
                    fontWeight = if (isSel) FontWeight.SemiBold else FontWeight.Medium,
                )
            }
        }
    }
}

@Composable
private fun KelvinSpectrumSlider(kelvin: Int, onChange: (Int) -> Unit) {
    val clamped = kelvin.coerceIn(1000, 4000)
    val frac = (clamped - 1000f) / 3000f
    val gradient = remember {
        Brush.horizontalGradient(
            listOf(
                Color(0xFFFF3B1F), // 1000K Red
                Color(0xFFFF7A26), // 1800K Dusk
                Color(0xFFFFA844), // 2400K Amber
                Color(0xFFFFD399), // 3200K Soft
                Color(0xFFFFF4E6), // 4000K Bright
            )
        )
    }

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Temperature", color = TextSub, fontSize = 12.sp)
            Text("${clamped}K", color = TextMain, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        }
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(34.dp)
                .clip(RoundedCornerShape(17.dp))
                .pointerInput(Unit) {
                    detectTapGestures { offset ->
                        val f = (offset.x / size.width).coerceIn(0f, 1f)
                        val k = (1000 + ((f * 30f).roundToInt() * 100)).coerceIn(1000, 4000)
                        onChange(k)
                    }
                }
                .pointerInput(Unit) {
                    detectDragGestures { change, _ ->
                        change.consume()
                        val f = (change.position.x / size.width).coerceIn(0f, 1f)
                        val k = (1000 + ((f * 30f).roundToInt() * 100)).coerceIn(1000, 4000)
                        onChange(k)
                    }
                }
        ) {
            drawRoundRect(brush = gradient, cornerRadius = CornerRadius(17.dp.toPx(), 17.dp.toPx()))
            val cx = (frac * size.width).coerceIn(16.dp.toPx(), size.width - 16.dp.toPx())
            drawCircle(
                color = BgOled.copy(alpha = 0.35f),
                radius = 13.dp.toPx(),
                center = Offset(cx, size.height / 2f),
            )
            drawCircle(
                color = Color.White,
                radius = 11.dp.toPx(),
                center = Offset(cx, size.height / 2f),
                style = Stroke(width = 3.dp.toPx()),
            )
        }
    }
}

@Composable
private fun WarmthPresetStrip(selectedKelvin: Int?, onSelect: (Int) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        OasisConstants.WHITE_PRESETS.forEach { preset ->
            val active = selectedKelvin != null && abs(preset.kelvin - selectedKelvin) <= 50
            val dotColor = kelvinToComposeColor(preset.kelvin)
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(if (active) dotColor.copy(alpha = 0.22f) else CardElevated)
                    .border(
                        1.dp,
                        if (active) dotColor else Hairline,
                        RoundedCornerShape(999.dp),
                    )
                    .clickable { onSelect(preset.kelvin) }
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(dotColor)
                )
                Text(
                    preset.name,
                    color = if (active) TextMain else TextSub,
                    fontSize = 12.sp,
                    fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium,
                )
            }
        }
    }
}

@Composable
private fun InlineColorPad(
    currentRgb: Int,
    savedColors: List<Int>,
    onColorChange: (Int, Boolean) -> Unit,
    onSaveColor: (Int) -> Unit,
    onRemoveSavedColor: (Int) -> Unit,
) {
    val initHsv = remember(currentRgb) {
        FloatArray(3).also {
            AndroidColor.colorToHSV(0xFF000000.toInt() or (currentRgb and 0xFFFFFF), it)
        }
    }
    var hue by remember { mutableFloatStateOf(initHsv[0]) }
    var sat by remember { mutableFloatStateOf(initHsv[1].coerceIn(0.15f, 1f)) }
    var hexInput by remember(currentRgb) { mutableStateOf(OasisConstants.formatHex(currentRgb)) }
    val focusManager = LocalFocusManager.current
    val keyboard = LocalSoftwareKeyboardController.current

    val parsedPreviewRgb = remember(hexInput) {
        val cleaned = hexInput.trim().removePrefix("#")
        if (cleaned.length == 6) cleaned.toIntOrNull(16) else null
    }

    fun applyHex() {
        parsedPreviewRgb?.let { rgb ->
            val hsv = FloatArray(3)
            AndroidColor.colorToHSV(0xFF000000.toInt() or rgb, hsv)
            hue = hsv[0]
            sat = hsv[1].coerceIn(0.05f, 1f)
            hexInput = OasisConstants.formatHex(rgb)
            onColorChange(rgb, true)
            focusManager.clearFocus()
            keyboard?.hide()
        }
    }

    val hueBrush = remember {
        Brush.horizontalGradient(
            listOf(Color.Red, Color.Yellow, Color.Green, Color.Cyan, Color.Blue, Color.Magenta, Color.Red)
        )
    }
    val satOverlay = remember {
        Brush.verticalGradient(listOf(Color.Transparent, Color.White.copy(alpha = 0.88f)))
    }
    val pureHueColor = remember(hue) {
        Color(AndroidColor.HSVToColor(floatArrayOf(hue, 1f, 1f)))
    }
    val satBrush = remember(pureHueColor) {
        Brush.horizontalGradient(listOf(Color.White, pureHueColor))
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // 2D Hue (X) x Saturation (Y: top=vivid, bottom=pastel) touch pad
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(128.dp)
                .clip(RoundedCornerShape(16.dp))
                .border(1.dp, Hairline, RoundedCornerShape(16.dp))
                .pointerInput(Unit) {
                    detectTapGestures { offset ->
                        hue = ((offset.x / size.width).coerceIn(0f, 1f)) * 360f
                        sat = (1f - (offset.y / size.height).coerceIn(0f, 0.95f)).coerceIn(0.05f, 1f)
                        val rgb = AndroidColor.HSVToColor(floatArrayOf(hue, sat, 1f)) and 0xFFFFFF
                        hexInput = OasisConstants.formatHex(rgb)
                        onColorChange(rgb, true)
                    }
                }
                .pointerInput(Unit) {
                    detectDragGestures { change, _ ->
                        change.consume()
                        hue = ((change.position.x / size.width).coerceIn(0f, 1f)) * 360f
                        sat = (1f - (change.position.y / size.height).coerceIn(0f, 0.95f)).coerceIn(0.05f, 1f)
                        val rgb = AndroidColor.HSVToColor(floatArrayOf(hue, sat, 1f)) and 0xFFFFFF
                        hexInput = OasisConstants.formatHex(rgb)
                        onColorChange(rgb, false)
                    }
                }
        ) {
            drawRect(brush = hueBrush)
            drawRect(brush = satOverlay)
            val cx = (hue / 360f) * size.width
            val cy = (1f - sat) * size.height
            drawCircle(
                color = BgOled.copy(alpha = 0.45f),
                radius = 13.dp.toPx(),
                center = Offset(cx, cy),
            )
            drawCircle(
                color = Color.White,
                radius = 11.dp.toPx(),
                center = Offset(cx, cy),
                style = Stroke(width = 3.dp.toPx()),
            )
        }

        // Dedicated Saturation slider bar
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Saturation", color = TextSub, fontSize = 12.sp)
                Text("${(sat * 100).roundToInt()}%", color = TextMain, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(34.dp)
                    .clip(RoundedCornerShape(17.dp))
                    .pointerInput(Unit) {
                        detectTapGestures { offset ->
                            sat = (offset.x / size.width).coerceIn(0.05f, 1f)
                            val rgb = AndroidColor.HSVToColor(floatArrayOf(hue, sat, 1f)) and 0xFFFFFF
                            hexInput = OasisConstants.formatHex(rgb)
                            onColorChange(rgb, true)
                        }
                    }
                    .pointerInput(Unit) {
                        detectDragGestures { change, _ ->
                            change.consume()
                            sat = (change.position.x / size.width).coerceIn(0.05f, 1f)
                            val rgb = AndroidColor.HSVToColor(floatArrayOf(hue, sat, 1f)) and 0xFFFFFF
                            hexInput = OasisConstants.formatHex(rgb)
                            onColorChange(rgb, false)
                        }
                    }
            ) {
                drawRoundRect(brush = satBrush, cornerRadius = CornerRadius(17.dp.toPx(), 17.dp.toPx()))
                val cx = (sat * size.width).coerceIn(16.dp.toPx(), size.width - 16.dp.toPx())
                drawCircle(
                    color = BgOled.copy(alpha = 0.35f),
                    radius = 13.dp.toPx(),
                    center = Offset(cx, size.height / 2f),
                )
                drawCircle(
                    color = Color.White,
                    radius = 11.dp.toPx(),
                    center = Offset(cx, size.height / 2f),
                    style = Stroke(width = 3.dp.toPx()),
                )
            }
        }

        // Hex color code input
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            val previewColor = parsedPreviewRgb?.let { Color(0xFF000000.toInt() or it) } ?: Color(0xFF2B2B34)
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(previewColor)
                    .border(1.5.dp, Color.White.copy(alpha = 0.35f), CircleShape)
            )
            OutlinedTextField(
                value = hexInput,
                onValueChange = { raw ->
                    val filtered = raw.uppercase().filter { it == '#' || it in '0'..'9' || it in 'A'..'F' }.take(7)
                    hexInput = filtered
                },
                placeholder = { Text("#FF6B2B", color = TextSub, fontSize = 13.sp) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { applyHex() }),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = WarmGold,
                    unfocusedBorderColor = Hairline,
                    focusedContainerColor = CardElevated,
                    unfocusedContainerColor = CardElevated,
                    focusedTextColor = TextMain,
                    unfocusedTextColor = TextMain,
                    cursorColor = WarmGold,
                ),
                modifier = Modifier.weight(1f),
            )
            Button(
                onClick = { applyHex() },
                enabled = parsedPreviewRgb != null,
                colors = ButtonDefaults.buttonColors(containerColor = WarmGold, contentColor = BgOled),
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            ) {
                Text("Apply", fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
        }

        // Quick vivid color swatches + Save button
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val activeRgb = AndroidColor.HSVToColor(floatArrayOf(hue, sat, 1f)) and 0xFFFFFF
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(CardElevated)
                    .border(1.dp, WarmGold.copy(alpha = 0.6f), RoundedCornerShape(999.dp))
                    .clickable {
                        val toSave = parsedPreviewRgb ?: activeRgb
                        onSaveColor(toSave)
                    }
                    .padding(horizontal = 12.dp, vertical = 7.dp)
            ) {
                Text("+ Save", color = WarmGold, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }
            OasisConstants.COLOR_SWATCHES.forEach { sw ->
                val active = (currentRgb and 0xFFFFFF) == (sw.rgb and 0xFFFFFF)
                val c = Color(0xFF000000.toInt() or sw.rgb)
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(c)
                        .border(
                            width = if (active) 2.5.dp else 1.dp,
                            color = if (active) Color.White else Color.White.copy(alpha = 0.2f),
                            shape = CircleShape,
                        )
                        .clickable {
                            val hsv = FloatArray(3)
                            AndroidColor.colorToHSV(0xFF000000.toInt() or sw.rgb, hsv)
                            hue = hsv[0]
                            sat = hsv[1]
                            hexInput = OasisConstants.formatHex(sw.rgb)
                            onColorChange(sw.rgb, true)
                        }
                )
            }
        }

        // Saved custom colors row
        if (savedColors.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Saved Colors", color = TextSub, fontSize = 11.sp)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    savedColors.forEach { rgb ->
                        val active = (currentRgb and 0xFFFFFF) == (rgb and 0xFFFFFF)
                        val c = Color(0xFF000000.toInt() or rgb)
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(if (active) c.copy(alpha = 0.22f) else CardElevated)
                                .border(1.dp, if (active) c else Hairline, RoundedCornerShape(999.dp))
                                .clickable {
                                    val hsv = FloatArray(3)
                                    AndroidColor.colorToHSV(0xFF000000.toInt() or rgb, hsv)
                                    hue = hsv[0]
                                    sat = hsv[1].coerceIn(0.05f, 1f)
                                    hexInput = OasisConstants.formatHex(rgb)
                                    onColorChange(rgb, true)
                                }
                                .padding(start = 8.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(14.dp)
                                    .clip(CircleShape)
                                    .background(c)
                                    .border(1.dp, Color.White.copy(alpha = 0.35f), CircleShape)
                            )
                            Text(
                                OasisConstants.formatHex(rgb),
                                color = TextMain,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                            )
                            Text(
                                "×",
                                color = TextSub,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .clickable { onRemoveSavedColor(rgb) }
                                    .padding(horizontal = 4.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BulbTile(
    light: OasisLight,
    roomPrefix: String? = null,
    modifier: Modifier = Modifier,
    onToggle: () -> Unit,
    onOpen: () -> Unit,
) {
    val tint = lightDisplayColor(light.power, light.kelvin, light.colorRgb)
    val bgBrush = if (light.power) {
        Brush.verticalGradient(
            listOf(tint.copy(alpha = 0.20f), CardSurface)
        )
    } else {
        Brush.verticalGradient(listOf(CardSurface, CardSurface))
    }

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(bgBrush)
            .border(
                1.dp,
                if (light.power) tint.copy(alpha = 0.35f) else Hairline,
                RoundedCornerShape(20.dp),
            )
            .clickable(onClick = onOpen)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(modifier = Modifier.clickable(onClick = onToggle)) {
                GlowOrb(
                    on = light.power,
                    brightness = light.brightness,
                    kelvin = light.kelvin,
                    colorRgb = light.colorRgb,
                    sizeDp = 38,
                )
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(if (light.power) tint.copy(alpha = 0.24f) else CardElevated)
                    .clickable(onClick = onToggle)
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(
                    if (light.power) "ON" else "OFF",
                    color = if (light.power) TextMain else TextSub,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                shortBulbName(light.name, roomPrefix),
                color = TextMain,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            val status = when {
                !light.online -> "Offline"
                !light.power -> "Off"
                light.syncing -> "${light.brightness}% · Syncing…"
                light.colorRgb != null -> "${light.brightness}% · ${OasisConstants.formatHex(light.colorRgb)}"
                else -> "${light.brightness}% · ${light.kelvin}K"
            }
            Text(
                status,
                color = if (!light.online) ErrorCoral else TextSub,
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun GlowOrb(on: Boolean, brightness: Int, kelvin: Int, colorRgb: Int?, sizeDp: Int) {
    val core = lightDisplayColor(on, kelvin, colorRgb)
    val alpha = if (on) (0.40f + 0.60f * (brightness / 100f)).coerceIn(0.25f, 1f) else 0.30f

    Box(
        modifier = Modifier
            .size(sizeDp.dp)
            .clip(CircleShape)
            .background(
                Brush.radialGradient(
                    listOf(
                        core.copy(alpha = alpha),
                        core.copy(alpha = alpha * 0.35f),
                        Color.Transparent,
                    )
                )
            ),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size((sizeDp * 0.42f).dp)
                .clip(CircleShape)
                .background(if (on) core else Color(0xFF2E2E36))
        )
    }
}
