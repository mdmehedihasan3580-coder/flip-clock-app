package com.flipclock.app.ui.sheets

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.flipclock.app.model.ClockSettings
import com.flipclock.app.model.OrientationMode
import kotlin.math.roundToInt

private val DigitColorPresets = listOf(
    "Classic" to 0xFFEBEBEB,
    "Pure White" to 0xFFFFFFFF,
    "Cyan" to 0xFF00E5FF,
    "Amber" to 0xFFFFB300,
    "Mint" to 0xFF00E676,
    "Coral" to 0xFFFF5252,
    "Violet" to 0xFFB388FF
)

private val BackgroundPresets = listOf(
    "Pure OLED Black" to 0xFF000000,
    "Deep Charcoal" to 0xFF0D0F14,
    "Midnight Slate" to 0xFF081018
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ColorThemeSheet(
    settings: ClockSettings,
    onUpdateSettings: (ClockSettings) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val currentColor = Color(settings.digitColorArgb)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color(0xFF141414),
        contentColor = Color.White
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Appearance & Colors",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            Text(
                text = "Digit Color",
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF9E9E9E)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                DigitColorPresets.forEach { (_, argb) ->
                    val selected = settings.digitColorArgb == argb
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color(argb))
                            .border(
                                width = if (selected) 3.dp else 1.dp,
                                color = if (selected) Color(0xFF00ACC1) else Color(0xFF3A3A3A),
                                shape = CircleShape
                            )
                            .clickable {
                                onUpdateSettings(settings.copy(digitColorArgb = argb))
                            }
                    )
                }
            }

            // Custom RGB fine-tuning
            RgbChannelSlider(
                label = "R",
                value = (currentColor.red * 255).roundToInt(),
                activeColor = Color(0xFFFF5252)
            ) { newRed ->
                val updated = Color(
                    red = newRed / 255f,
                    green = currentColor.green,
                    blue = currentColor.blue,
                    alpha = 1f
                ).toArgb().toLong() and 0xFFFFFFFFL
                onUpdateSettings(settings.copy(digitColorArgb = updated))
            }

            RgbChannelSlider(
                label = "G",
                value = (currentColor.green * 255).roundToInt(),
                activeColor = Color(0xFF00E676)
            ) { newGreen ->
                val updated = Color(
                    red = currentColor.red,
                    green = newGreen / 255f,
                    blue = currentColor.blue,
                    alpha = 1f
                ).toArgb().toLong() and 0xFFFFFFFFL
                onUpdateSettings(settings.copy(digitColorArgb = updated))
            }

            RgbChannelSlider(
                label = "B",
                value = (currentColor.blue * 255).roundToInt(),
                activeColor = Color(0xFF40C4FF)
            ) { newBlue ->
                val updated = Color(
                    red = currentColor.red,
                    green = currentColor.green,
                    blue = newBlue / 255f,
                    alpha = 1f
                ).toArgb().toLong() and 0xFFFFFFFFL
                onUpdateSettings(settings.copy(digitColorArgb = updated))
            }

            HorizontalDivider(color = Color(0xFF262626))

            Text(
                text = "Background",
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF9E9E9E)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                BackgroundPresets.forEach { (label, argb) ->
                    val selected = settings.backgroundColorArgb == argb
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(argb))
                            .border(
                                width = if (selected) 2.dp else 1.dp,
                                color = if (selected) Color(0xFF00ACC1) else Color(0xFF333333),
                                shape = RoundedCornerShape(12.dp)
                            )
                            .clickable {
                                onUpdateSettings(settings.copy(backgroundColorArgb = argb))
                            }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            fontSize = 11.sp,
                            color = Color.White,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            SettingSwitchRow(
                title = "Flip Card Backing",
                subtitle = "Show dark tile behind each digit",
                checked = settings.showCardBacking,
                onCheckedChange = { onUpdateSettings(settings.copy(showCardBacking = it)) }
            )

            SettingSwitchRow(
                title = "3D Flip Animation",
                subtitle = "Animate digits when time updates",
                checked = settings.flipAnimationEnabled,
                onCheckedChange = { onUpdateSettings(settings.copy(flipAnimationEnabled = it)) }
            )

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsSheet(
    settings: ClockSettings,
    onUpdateSettings: (ClockSettings) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color(0xFF141414),
        contentColor = Color.White
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "Settings",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            SectionTitle("Clock")
            SettingSwitchRow(
                title = "24-Hour Format",
                subtitle = "Hide AM/PM and use 00–23 hours",
                checked = settings.is24Hour,
                onCheckedChange = { onUpdateSettings(settings.copy(is24Hour = it)) }
            )
            SettingSwitchRow(
                title = "Show Seconds",
                subtitle = "Display small flip seconds in corner",
                checked = settings.showSeconds,
                onCheckedChange = { onUpdateSettings(settings.copy(showSeconds = it)) }
            )
            SettingSwitchRow(
                title = "Leading Zero on Hours",
                subtitle = "Show 02 instead of 2 in 12-hour mode",
                checked = settings.leadingZeroHour,
                onCheckedChange = { onUpdateSettings(settings.copy(leadingZeroHour = it)) }
            )

            HorizontalDivider(color = Color(0xFF262626))
            SectionTitle("Pomodoro Timer")

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Focus Duration", color = Color.White, fontSize = 14.sp)
                    Text("${settings.pomodoroFocusMinutes} min", color = Color(0xFF00ACC1), fontWeight = FontWeight.Bold)
                }
                Slider(
                    value = settings.pomodoroFocusMinutes.toFloat(),
                    onValueChange = {
                        onUpdateSettings(settings.copy(pomodoroFocusMinutes = it.roundToInt().coerceIn(1, 90)))
                    },
                    valueRange = 1f..90f,
                    colors = SliderDefaults.colors(
                        thumbColor = Color(0xFF00ACC1),
                        activeTrackColor = Color(0xFF00ACC1)
                    )
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Break Duration", color = Color.White, fontSize = 14.sp)
                    Text("${settings.pomodoroBreakMinutes} min", color = Color(0xFF00ACC1), fontWeight = FontWeight.Bold)
                }
                Slider(
                    value = settings.pomodoroBreakMinutes.toFloat(),
                    onValueChange = {
                        onUpdateSettings(settings.copy(pomodoroBreakMinutes = it.roundToInt().coerceIn(1, 30)))
                    },
                    valueRange = 1f..30f,
                    colors = SliderDefaults.colors(
                        thumbColor = Color(0xFF00ACC1),
                        activeTrackColor = Color(0xFF00ACC1)
                    )
                )
            }

            SettingSwitchRow(
                title = "Completion Sound",
                subtitle = "Play chime when Pomodoro ends",
                checked = settings.soundAlertEnabled,
                onCheckedChange = { onUpdateSettings(settings.copy(soundAlertEnabled = it)) }
            )
            SettingSwitchRow(
                title = "Completion Vibration",
                subtitle = "Vibrate when Pomodoro ends",
                checked = settings.vibrationAlertEnabled,
                onCheckedChange = { onUpdateSettings(settings.copy(vibrationAlertEnabled = it)) }
            )

            HorizontalDivider(color = Color(0xFF262626))
            SectionTitle("Display & Orientation")

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OrientationMode.entries.forEach { mode ->
                    val selected = settings.orientationMode == mode
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (selected) Color(0xFF00ACC1) else Color(0xFF222222))
                            .clickable {
                                onUpdateSettings(settings.copy(orientationMode = mode))
                            }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = mode.label,
                            fontSize = 11.sp,
                            color = if (selected) Color.Black else Color.White,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            SettingSwitchRow(
                title = "Keep Screen Awake",
                subtitle = "Prevent screen from sleeping while open",
                checked = settings.keepScreenOn,
                onCheckedChange = { onUpdateSettings(settings.copy(keepScreenOn = it)) }
            )
            SettingSwitchRow(
                title = "Immersive Fullscreen",
                subtitle = "Hide Android status and navigation bars",
                checked = settings.immersiveFullscreen,
                onCheckedChange = { onUpdateSettings(settings.copy(immersiveFullscreen = it)) }
            )
            SettingSwitchRow(
                title = "Floating Color Button",
                subtitle = "Show quick color picker tab on left edge",
                checked = settings.showFloatingColorButton,
                onCheckedChange = { onUpdateSettings(settings.copy(showFloatingColorButton = it)) }
            )

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text.uppercase(),
        fontSize = 12.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 1.sp,
        color = Color(0xFF00ACC1)
    )
}

@Composable
private fun SettingSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(text = title, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium)
            Text(text = subtitle, color = Color(0xFF888888), fontSize = 12.sp)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = Color(0xFF00ACC1),
                uncheckedThumbColor = Color(0xFFAAAAAA),
                uncheckedTrackColor = Color(0xFF2B2B2B)
            )
        )
    }
}

@Composable
private fun RgbChannelSlider(
    label: String,
    value: Int,
    activeColor: Color,
    onValueChange: (Int) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = label,
            color = activeColor,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp
        )
        Slider(
            value = value.toFloat(),
            onValueChange = { onValueChange(it.roundToInt().coerceIn(0, 255)) },
            valueRange = 0f..255f,
            modifier = Modifier.weight(1f),
            colors = SliderDefaults.colors(
                thumbColor = activeColor,
                activeTrackColor = activeColor
            )
        )
        Text(
            text = value.toString().padStart(3, ' '),
            color = Color(0xFFCCCCCC),
            fontSize = 12.sp
        )
    }
}
