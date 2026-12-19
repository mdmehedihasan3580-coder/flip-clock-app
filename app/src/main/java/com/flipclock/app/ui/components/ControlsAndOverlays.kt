package com.flipclock.app.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.flipclock.app.model.AppMode
import com.flipclock.app.model.ClockThemeAtmosphere

@Composable
fun SubtleSettingsButton(
    visible: Boolean,
    onClick: () -> Unit,
    bgColor: Color = Color(0xB33A3C42),
    iconColor: Color = Color(0xFFB5B8C2),
    borderColor: Color = Color(0x26FFFFFF),
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(),
        exit = fadeOut(),
        modifier = modifier
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(bgColor)
                .border(1.dp, borderColor, CircleShape)
                .clickable(onClick = onClick),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Settings,
                contentDescription = "Settings",
                tint = iconColor,
                modifier = Modifier.size(15.dp)
            )
        }
    }
}

@Composable
fun SubtleReminderButton(
    visible: Boolean,
    hasActiveReminder: Boolean = false,
    onClick: () -> Unit,
    bgColor: Color = Color(0xB33A3C42),
    iconColor: Color = Color(0xFFB5B8C2),
    borderColor: Color = Color(0x26FFFFFF),
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(),
        exit = fadeOut(),
        modifier = modifier
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(bgColor)
                .border(1.dp, borderColor, CircleShape)
                .clickable(onClick = onClick),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Alarm,
                contentDescription = "Reminders",
                tint = iconColor,
                modifier = Modifier.size(15.dp)
            )
            if (hasActiveReminder) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 5.dp, end = 5.dp)
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF00ACC1))
                )
            }
        }
    }
}

@Composable
fun TimerActionButtons(
    isLandscape: Boolean,
    isRunning: Boolean,
    onOpenSettings: () -> Unit,
    onStopReset: () -> Unit,
    onTogglePlayPause: () -> Unit,
    btnBgColor: Color = Color(0xFFF2F2F2),
    btnIconColor: Color = Color(0xFF121212),
    modifier: Modifier = Modifier
) {
    if (isLandscape) {
        Column(
            modifier = modifier,
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            CircleActionButton(
                icon = Icons.Rounded.Schedule,
                contentDescription = "Time Settings",
                onClick = onOpenSettings,
                bgColor = btnBgColor,
                iconColor = btnIconColor
            )
            CircleActionButton(
                icon = Icons.Rounded.Stop,
                contentDescription = "Reset",
                onClick = onStopReset,
                bgColor = btnBgColor,
                iconColor = btnIconColor
            )
            CircleActionButton(
                icon = if (isRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                contentDescription = if (isRunning) "Pause" else "Start",
                onClick = onTogglePlayPause,
                bgColor = btnBgColor,
                iconColor = btnIconColor
            )
        }
    } else {
        Row(
            modifier = modifier,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CircleActionButton(
                icon = Icons.Rounded.Schedule,
                contentDescription = "Time Settings",
                onClick = onOpenSettings,
                bgColor = btnBgColor,
                iconColor = btnIconColor
            )
            CircleActionButton(
                icon = Icons.Rounded.Stop,
                contentDescription = "Reset",
                onClick = onStopReset,
                bgColor = btnBgColor,
                iconColor = btnIconColor
            )
            CircleActionButton(
                icon = if (isRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                contentDescription = if (isRunning) "Pause" else "Start",
                onClick = onTogglePlayPause,
                bgColor = btnBgColor,
                iconColor = btnIconColor
            )
        }
    }
}

@Composable
fun CircleActionButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    bgColor: Color = Color(0xFFF2F2F2),
    iconColor: Color = Color(0xFF121212),
    size: Dp = 32.dp
) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(bgColor)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = iconColor,
            modifier = Modifier.size(15.dp)
        )
    }
}

@Composable
fun ModeNavigationBar(
    visible: Boolean,
    currentModeIndex: Int,
    onSelectMode: (Int) -> Unit,
    atmosphere: ClockThemeAtmosphere? = null,
    modifier: Modifier = Modifier
) {
    val barBg = atmosphere?.let { Color(it.navBgArgb) } ?: Color(0xCC161616)
    val barBorder = atmosphere?.let { Color(it.navBorderArgb) } ?: Color(0xFF2B2B2B)
    val activeBg = atmosphere?.let { Color(it.navActiveBgArgb) } ?: Color(0xFF2E2E2E)
    val activeText = atmosphere?.let { Color(it.navActiveTextArgb) } ?: Color.White
    val inactiveText = atmosphere?.let { Color(it.navInactiveTextArgb) } ?: Color(0xFF888888)

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(),
        exit = fadeOut(),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier
                .clip(CircleShape)
                .background(barBg)
                .border(1.dp, barBorder, CircleShape)
                .padding(horizontal = 4.dp, vertical = 3.dp),
            horizontalArrangement = Arrangement.spacedBy(3.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AppMode.entries.forEachIndexed { index, mode ->
                val selected = index == currentModeIndex
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(if (selected) activeBg else Color.Transparent)
                        .clickable { onSelectMode(index) }
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = mode.label,
                        color = if (selected) activeText else inactiveText,
                        fontSize = 9.5.sp,
                        lineHeight = 11.sp,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                        letterSpacing = 0.8.sp
                    )
                }
            }
        }
    }
}

@Composable
fun BatteryStatusBadge(
    visible: Boolean,
    levelPercent: Int?,
    isCharging: Boolean,
    digitColor: Color,
    isLightCanvas: Boolean = false,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = visible && levelPercent != null,
        enter = fadeIn(),
        exit = fadeOut(),
        modifier = modifier
    ) {
        if (levelPercent != null) {
            val isLow = levelPercent <= 15 && !isCharging
            val tint = when {
                isCharging -> if (isLightCanvas) Color(0xFF15803D) else Color(0xFF00E676)
                isLow -> Color(0xFFFF5252)
                else -> digitColor
            }
            val badgeAlpha = if (isCharging || isLow) 0.85f else 0.52f

            Row(
                modifier = Modifier
                    .height(32.dp)
                    .alpha(badgeAlpha),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = if (isCharging) Icons.Rounded.BatteryChargingFull else Icons.Rounded.BatteryStd,
                    contentDescription = "Battery $levelPercent%",
                    tint = tint,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "$levelPercent%",
                    color = tint,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.6.sp
                )
            }
        }
    }
}

sealed interface GestureHudState {
    data class Brightness(val level: Float) : GestureHudState
    data class TimerToggle(val running: Boolean) : GestureHudState
}

@Composable
fun GestureFeedbackHud(
    state: GestureHudState?,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = state != null,
        enter = fadeIn(),
        exit = fadeOut(),
        modifier = modifier
    ) {
        if (state != null) {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xE6161618))
                    .border(1.dp, Color(0x1FFFFFFF), RoundedCornerShape(16.dp))
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                when (state) {
                    is GestureHudState.Brightness -> {
                        val pct = (state.level * 100f).toInt().coerceIn(5, 100)
                        Icon(
                            imageVector = Icons.Rounded.WbSunny,
                            contentDescription = "Brightness",
                            tint = Color(0xFF00ACC1),
                            modifier = Modifier.size(16.dp)
                        )
                        Box(
                            modifier = Modifier
                                .width(88.dp)
                                .height(5.dp)
                                .clip(RoundedCornerShape(3.dp))
                                .background(Color(0x26FFFFFF))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .fillMaxWidth(state.level.coerceIn(0.05f, 1f))
                                    .clip(RoundedCornerShape(3.dp))
                                    .background(Color(0xFF00ACC1))
                            )
                        }
                        Text(
                            text = "$pct%",
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    is GestureHudState.TimerToggle -> {
                        Icon(
                            imageVector = if (state.running) Icons.Rounded.PlayArrow else Icons.Rounded.Pause,
                            contentDescription = null,
                            tint = if (state.running) Color(0xFF00ACC1) else Color(0xFFE5E5EA),
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = if (state.running) "Resumed" else "Paused",
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}
