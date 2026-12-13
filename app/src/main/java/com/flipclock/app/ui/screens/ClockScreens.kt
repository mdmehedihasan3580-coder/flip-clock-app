package com.flipclock.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import androidx.compose.ui.unit.sp
import com.flipclock.app.model.ClockSettings
import com.flipclock.app.model.PomodoroPhase
import com.flipclock.app.ui.components.FlipDigitPair
import com.flipclock.app.ui.components.TimerActionButtons

@Composable
private fun scaledSp(height: Dp, factor: Float = 0.88f): TextUnit {
    val density = LocalDensity.current
    return with(density) { (height * factor).value / fontScale }.sp
}

@Composable
fun ClockScreen(
    hourText: String,
    minuteText: String,
    secondText: String,
    amPmText: String?,
    settings: ClockSettings,
    isLandscape: Boolean,
    modifier: Modifier = Modifier
) {
    val digitColor = Color(settings.digitColorArgb)
    val bgColor = Color(settings.backgroundColorArgb)

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .padding(
                horizontal = if (isLandscape) 40.dp else 24.dp,
                vertical = if (isLandscape) 20.dp else 28.dp
            )
    ) {
        val boxMaxWidth = maxWidth
        val boxMaxHeight = maxHeight

        if (amPmText != null) {
            Text(
                text = amPmText,
                color = digitColor,
                fontSize = if (isLandscape) 24.sp else 26.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(
                        start = if (isLandscape) 86.dp else 8.dp,
                        top = if (isLandscape) 12.dp else 24.dp
                    )
            )
        }

        if (isLandscape) {
            val pairWidth = min(boxMaxWidth * 0.36f, 250.dp)
            val pairHeight = min(boxMaxHeight * 0.72f, 260.dp)
            val fontSize = scaledSp(pairHeight)

            Row(
                modifier = Modifier.align(Alignment.Center),
                horizontalArrangement = Arrangement.spacedBy(min(boxMaxWidth * 0.08f, 64.dp)),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FlipDigitPair(
                    value = hourText,
                    digitColor = digitColor,
                    backgroundColor = bgColor,
                    showCardBacking = settings.showCardBacking,
                    animateFlip = settings.flipAnimationEnabled,
                    cardWidth = pairWidth,
                    cardHeight = pairHeight,
                    fontSize = fontSize,
                    splitThickness = 4.dp
                )
                FlipDigitPair(
                    value = minuteText,
                    digitColor = digitColor,
                    backgroundColor = bgColor,
                    showCardBacking = settings.showCardBacking,
                    animateFlip = settings.flipAnimationEnabled,
                    cardWidth = pairWidth,
                    cardHeight = pairHeight,
                    fontSize = fontSize,
                    splitThickness = 4.dp
                )
            }
        } else {
            val pairWidth = min(boxMaxWidth * 0.68f, 260.dp)
            val pairHeight = min(boxMaxHeight * 0.32f, 240.dp)
            val fontSize = scaledSp(pairHeight)

            Column(
                modifier = Modifier.align(Alignment.Center),
                verticalArrangement = Arrangement.spacedBy(min(boxMaxHeight * 0.05f, 36.dp)),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                FlipDigitPair(
                    value = hourText,
                    digitColor = digitColor,
                    backgroundColor = bgColor,
                    showCardBacking = settings.showCardBacking,
                    animateFlip = settings.flipAnimationEnabled,
                    cardWidth = pairWidth,
                    cardHeight = pairHeight,
                    fontSize = fontSize,
                    splitThickness = 4.dp
                )
                FlipDigitPair(
                    value = minuteText,
                    digitColor = digitColor,
                    backgroundColor = bgColor,
                    showCardBacking = settings.showCardBacking,
                    animateFlip = settings.flipAnimationEnabled,
                    cardWidth = pairWidth,
                    cardHeight = pairHeight,
                    fontSize = fontSize,
                    splitThickness = 4.dp
                )
            }
        }

        if (settings.showSeconds) {
            val secHeight = 36.dp
            FlipDigitPair(
                value = secondText,
                digitColor = digitColor,
                backgroundColor = bgColor,
                showCardBacking = settings.showCardBacking,
                animateFlip = settings.flipAnimationEnabled,
                cardWidth = 46.dp,
                cardHeight = secHeight,
                fontSize = scaledSp(secHeight, 0.85f),
                splitThickness = 2.dp,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(
                        end = if (isLandscape) 60.dp else 18.dp,
                        bottom = if (isLandscape) 8.dp else 16.dp
                    )
            )
        }
    }
}

@Composable
fun PomodoroScreen(
    remainingSeconds: Int,
    phase: PomodoroPhase,
    isRunning: Boolean,
    settings: ClockSettings,
    isLandscape: Boolean,
    onOpenSettings: () -> Unit,
    onReset: () -> Unit,
    onTogglePlayPause: () -> Unit,
    modifier: Modifier = Modifier
) {
    val minutes = (remainingSeconds / 60).coerceAtLeast(0).toString().padStart(2, '0')
    val seconds = (remainingSeconds % 60).coerceAtLeast(0).toString().padStart(2, '0')
    val subtitle = if (!isRunning && remainingSeconds == settings.pomodoroFocusMinutes * 60 && phase == PomodoroPhase.FOCUS) {
        "FOCUS"
    } else if (!isRunning) {
        "${phase.label} • PAUSED"
    } else {
        phase.label
    }

    TimerModeLayout(
        title = "POMODORO",
        subtitle = subtitle,
        topOrLeftValue = minutes,
        bottomOrRightValue = seconds,
        isRunning = isRunning,
        settings = settings,
        isLandscape = isLandscape,
        onOpenSettings = onOpenSettings,
        onReset = onReset,
        onTogglePlayPause = onTogglePlayPause,
        modifier = modifier
    )
}

@Composable
fun StopwatchScreen(
    elapsedMillis: Long,
    isRunning: Boolean,
    settings: ClockSettings,
    isLandscape: Boolean,
    onOpenSettings: () -> Unit,
    onReset: () -> Unit,
    onTogglePlayPause: () -> Unit,
    modifier: Modifier = Modifier
) {
    val totalSeconds = (elapsedMillis / 1000L).toInt().coerceAtLeast(0)
    val hours = totalSeconds / 3600
    val minutes = (totalSeconds % 3600) / 60
    val seconds = totalSeconds % 60

    val primaryFirst = if (hours > 0) {
        hours.toString().padStart(2, '0')
    } else {
        minutes.toString().padStart(2, '0')
    }
    val primarySecond = if (hours > 0) {
        minutes.toString().padStart(2, '0')
    } else {
        seconds.toString().padStart(2, '0')
    }

    val subtitle = when {
        elapsedMillis == 0L && !isRunning -> "READY"
        isRunning -> "RUNNING"
        else -> "PAUSED"
    }

    TimerModeLayout(
        title = "STOPWATCH",
        subtitle = subtitle,
        topOrLeftValue = primaryFirst,
        bottomOrRightValue = primarySecond,
        isRunning = isRunning,
        settings = settings,
        isLandscape = isLandscape,
        onOpenSettings = onOpenSettings,
        onReset = onReset,
        onTogglePlayPause = onTogglePlayPause,
        modifier = modifier
    )
}

@Composable
private fun TimerModeLayout(
    title: String,
    subtitle: String,
    topOrLeftValue: String,
    bottomOrRightValue: String,
    isRunning: Boolean,
    settings: ClockSettings,
    isLandscape: Boolean,
    onOpenSettings: () -> Unit,
    onReset: () -> Unit,
    onTogglePlayPause: () -> Unit,
    modifier: Modifier = Modifier
) {
    val digitColor = Color(settings.digitColorArgb)
    val bgColor = Color(settings.backgroundColorArgb)

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .padding(
                horizontal = if (isLandscape) 32.dp else 24.dp,
                vertical = if (isLandscape) 16.dp else 28.dp
            )
    ) {
        val boxMaxWidth = maxWidth
        val boxMaxHeight = maxHeight

        if (isLandscape) {
            Column(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 2.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = title,
                    color = Color(0xFF7D7D7D),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.5.sp
                )
            }

            val pairWidth = min(boxMaxWidth * 0.30f, 220.dp)
            val pairHeight = min(boxMaxHeight * 0.68f, 235.dp)
            val fontSize = scaledSp(pairHeight)

            Row(
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(end = 56.dp),
                horizontalArrangement = Arrangement.spacedBy(min(boxMaxWidth * 0.06f, 44.dp)),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FlipDigitPair(
                    value = topOrLeftValue,
                    digitColor = digitColor,
                    backgroundColor = bgColor,
                    showCardBacking = settings.showCardBacking,
                    animateFlip = settings.flipAnimationEnabled,
                    cardWidth = pairWidth,
                    cardHeight = pairHeight,
                    fontSize = fontSize,
                    splitThickness = 4.dp
                )
                FlipDigitPair(
                    value = bottomOrRightValue,
                    digitColor = digitColor,
                    backgroundColor = bgColor,
                    showCardBacking = settings.showCardBacking,
                    animateFlip = settings.flipAnimationEnabled,
                    cardWidth = pairWidth,
                    cardHeight = pairHeight,
                    fontSize = fontSize,
                    splitThickness = 4.dp
                )
            }

            TimerActionButtons(
                isLandscape = true,
                isRunning = isRunning,
                onOpenSettings = onOpenSettings,
                onStopReset = onReset,
                onTogglePlayPause = onTogglePlayPause,
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 24.dp)
            )
        } else {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 26.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = title,
                        color = Color(0xFF8A8A8A),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.5.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = subtitle,
                        color = Color(0xFF707070),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        letterSpacing = 1.2.sp
                    )
                }

                val pairWidth = min(boxMaxWidth * 0.64f, 240.dp)
                val pairHeight = min(boxMaxHeight * 0.28f, 210.dp)
                val fontSize = scaledSp(pairHeight)

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(min(boxMaxHeight * 0.04f, 28.dp))
                ) {
                    FlipDigitPair(
                        value = topOrLeftValue,
                        digitColor = digitColor,
                        backgroundColor = bgColor,
                        showCardBacking = settings.showCardBacking,
                        animateFlip = settings.flipAnimationEnabled,
                        cardWidth = pairWidth,
                        cardHeight = pairHeight,
                        fontSize = fontSize,
                        splitThickness = 4.dp
                    )
                    FlipDigitPair(
                        value = bottomOrRightValue,
                        digitColor = digitColor,
                        backgroundColor = bgColor,
                        showCardBacking = settings.showCardBacking,
                        animateFlip = settings.flipAnimationEnabled,
                        cardWidth = pairWidth,
                        cardHeight = pairHeight,
                        fontSize = fontSize,
                        splitThickness = 4.dp
                    )
                }

                TimerActionButtons(
                    isLandscape = false,
                    isRunning = isRunning,
                    onOpenSettings = onOpenSettings,
                    onStopReset = onReset,
                    onTogglePlayPause = onTogglePlayPause,
                    modifier = Modifier.padding(bottom = 18.dp)
                )
            }
        }
    }
}
