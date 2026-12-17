package com.flipclock.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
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
import com.flipclock.app.model.ClockThemeAtmosphere
import com.flipclock.app.model.PomodoroPhase
import com.flipclock.app.ui.components.FlipColonDots
import com.flipclock.app.ui.components.FlipDigitPair
import com.flipclock.app.ui.components.TimerActionButtons
import com.flipclock.app.util.AlertHelper

@Composable
private fun scaledSp(height: Dp, factor: Float = 0.84f): TextUnit {
    val density = LocalDensity.current
    return with(density) { (height * factor).value / fontScale }.sp
}

@Composable
fun ClockScreen(
    hourText: String,
    minuteText: String,
    secondText: String,
    amPmText: String?,
    dateText: String,
    settings: ClockSettings,
    atmosphere: ClockThemeAtmosphere,
    isLandscape: Boolean,
    isActive: Boolean = true,
    modifier: Modifier = Modifier
) {
    val digitColor = Color(settings.digitColorArgb)
    val bgColor = Color(atmosphere.splitSeamArgb)
    val metaColor = Color(atmosphere.metaTextArgb)
    val onDigitFlip: (() -> Unit)? = if (isActive && settings.flipSoundEnabled) {
        { AlertHelper.playFlipSound(settings.flipSound) }
    } else null

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .padding(
                horizontal = 24.dp,
                vertical = if (isLandscape) 20.dp else 28.dp
            )
    ) {
        val boxMaxWidth = maxWidth
        val boxMaxHeight = maxHeight

        if (amPmText != null) {
            Text(
                text = amPmText,
                color = metaColor,
                fontSize = if (isLandscape) 22.sp else 26.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 1.2.sp,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(
                        start = 8.dp,
                        top = if (isLandscape) 10.dp else 24.dp
                    )
            )
        }

        if (settings.showDate) {
            Text(
                text = dateText,
                color = metaColor.copy(alpha = if (atmosphere.isLightCanvas) 0.68f else 0.62f),
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 2.sp,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = if (isLandscape) 14.dp else 30.dp)
            )
        }

        if (isLandscape) {
            if (settings.showSeconds) {
                val gap = min(boxMaxWidth * 0.022f, 16.dp).coerceAtLeast(6.dp)
                val pairWidth = min((boxMaxWidth - gap * 4 - 22.dp) / 3.25f, 205.dp)
                val pairHeight = min(min(boxMaxHeight * 0.72f, pairWidth * 1.24f), 240.dp)
                val fontSize = scaledSp(min(pairHeight, pairWidth * 0.92f))

                Row(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalArrangement = Arrangement.spacedBy(gap),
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
                        clockTheme = settings.clockTheme,
                        cardStyle = settings.cardStyle,
                        digitFont = settings.digitFont,
                        splitThickness = 4.dp,
                        onFlip = onDigitFlip
                    )
                    FlipColonDots(atmosphere = atmosphere, cardHeight = pairHeight)
                    FlipDigitPair(
                        value = minuteText,
                        digitColor = digitColor,
                        backgroundColor = bgColor,
                        showCardBacking = settings.showCardBacking,
                        animateFlip = settings.flipAnimationEnabled,
                        cardWidth = pairWidth,
                        cardHeight = pairHeight,
                        fontSize = fontSize,
                        clockTheme = settings.clockTheme,
                        cardStyle = settings.cardStyle,
                        digitFont = settings.digitFont,
                        splitThickness = 4.dp,
                        onFlip = onDigitFlip
                    )
                    FlipColonDots(atmosphere = atmosphere, cardHeight = pairHeight)
                    FlipDigitPair(
                        value = secondText,
                        digitColor = digitColor,
                        backgroundColor = bgColor,
                        showCardBacking = settings.showCardBacking,
                        animateFlip = settings.flipAnimationEnabled,
                        cardWidth = pairWidth,
                        cardHeight = pairHeight,
                        fontSize = fontSize,
                        clockTheme = settings.clockTheme,
                        cardStyle = settings.cardStyle,
                        digitFont = settings.digitFont,
                        splitThickness = 4.dp,
                        onFlip = onDigitFlip
                    )
                }
            } else {
                val gap = min(boxMaxWidth * 0.036f, 28.dp).coerceAtLeast(10.dp)
                val pairWidth = min((boxMaxWidth - gap * 2 - 18.dp) * 0.36f, 245.dp)
                val pairHeight = min(boxMaxHeight * 0.72f, 260.dp)
                val fontSize = scaledSp(min(pairHeight, pairWidth * 0.92f))

                Row(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalArrangement = Arrangement.spacedBy(gap),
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
                        clockTheme = settings.clockTheme,
                        cardStyle = settings.cardStyle,
                        digitFont = settings.digitFont,
                        splitThickness = 4.dp,
                        onFlip = onDigitFlip
                    )
                    FlipColonDots(atmosphere = atmosphere, cardHeight = pairHeight)
                    FlipDigitPair(
                        value = minuteText,
                        digitColor = digitColor,
                        backgroundColor = bgColor,
                        showCardBacking = settings.showCardBacking,
                        animateFlip = settings.flipAnimationEnabled,
                        cardWidth = pairWidth,
                        cardHeight = pairHeight,
                        fontSize = fontSize,
                        clockTheme = settings.clockTheme,
                        cardStyle = settings.cardStyle,
                        digitFont = settings.digitFont,
                        splitThickness = 4.dp,
                        onFlip = onDigitFlip
                    )
                }
            }
        } else {
            val pairWidth = min(boxMaxWidth * 0.68f, 260.dp)
            val pairHeight = min(boxMaxHeight * 0.32f, 240.dp)
            val fontSize = scaledSp(min(pairHeight, pairWidth * 0.92f))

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
                    clockTheme = settings.clockTheme,
                    cardStyle = settings.cardStyle,
                    digitFont = settings.digitFont,
                    splitThickness = 4.dp,
                    onFlip = onDigitFlip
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
                    clockTheme = settings.clockTheme,
                    cardStyle = settings.cardStyle,
                    digitFont = settings.digitFont,
                    splitThickness = 4.dp,
                    onFlip = onDigitFlip
                )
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
                    fontSize = scaledSp(secHeight, 0.80f),
                    clockTheme = settings.clockTheme,
                    cardStyle = settings.cardStyle,
                    digitFont = settings.digitFont,
                    splitThickness = 2.dp,
                    onFlip = onDigitFlip,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 18.dp, bottom = 16.dp)
                )
            }
        }
    }
}

@Composable
fun PomodoroScreen(
    remainingSeconds: Int,
    phase: PomodoroPhase,
    completedCount: Int,
    isRunning: Boolean,
    settings: ClockSettings,
    atmosphere: ClockThemeAtmosphere,
    isLandscape: Boolean,
    isActive: Boolean = true,
    onOpenSettings: () -> Unit,
    onReset: () -> Unit,
    onTogglePlayPause: () -> Unit,
    modifier: Modifier = Modifier
) {
    val totalSeconds = remainingSeconds.coerceAtLeast(0)
    val hours = (totalSeconds / 3600).toString().padStart(2, '0')
    val minutes = ((totalSeconds % 3600) / 60).toString().padStart(2, '0')
    val seconds = (totalSeconds % 60).toString().padStart(2, '0')
    val isFreshStart = !isRunning && remainingSeconds == settings.pomodoroFocusMinutes * 60 && phase == PomodoroPhase.FOCUS
    val sessionTag = if (completedCount > 0) " • #${completedCount + if (phase == PomodoroPhase.FOCUS) 1 else 0}" else ""
    val statusTag = when {
        isFreshStart -> if (settings.pomodoroAutoLoop) " • AUTO LOOP" else ""
        !isRunning -> " • PAUSED"
        settings.pomodoroAutoLoop -> " • LOOP"
        else -> ""
    }
    val subtitle = "${phase.label}$sessionTag$statusTag"

    TimerModeLayout(
        title = "POMODORO",
        subtitle = subtitle,
        firstValue = hours,
        secondValue = minutes,
        thirdValue = seconds,
        isRunning = isRunning,
        settings = settings,
        atmosphere = atmosphere,
        isLandscape = isLandscape,
        isActive = isActive,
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
    atmosphere: ClockThemeAtmosphere,
    isLandscape: Boolean,
    isActive: Boolean = true,
    onOpenSettings: () -> Unit,
    onReset: () -> Unit,
    onTogglePlayPause: () -> Unit,
    modifier: Modifier = Modifier
) {
    val totalSeconds = (elapsedMillis / 1000L).toInt().coerceAtLeast(0)
    val hours = (totalSeconds / 3600).toString().padStart(2, '0')
    val minutes = ((totalSeconds % 3600) / 60).toString().padStart(2, '0')
    val seconds = (totalSeconds % 60).toString().padStart(2, '0')

    val subtitle = when {
        elapsedMillis == 0L && !isRunning -> "READY"
        isRunning -> "RUNNING"
        else -> "PAUSED"
    }

    TimerModeLayout(
        title = "STOPWATCH",
        subtitle = subtitle,
        firstValue = hours,
        secondValue = minutes,
        thirdValue = seconds,
        isRunning = isRunning,
        settings = settings,
        atmosphere = atmosphere,
        isLandscape = isLandscape,
        isActive = isActive,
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
    firstValue: String,
    secondValue: String,
    thirdValue: String,
    isRunning: Boolean,
    settings: ClockSettings,
    atmosphere: ClockThemeAtmosphere,
    isLandscape: Boolean,
    isActive: Boolean,
    onOpenSettings: () -> Unit,
    onReset: () -> Unit,
    onTogglePlayPause: () -> Unit,
    modifier: Modifier = Modifier
) {
    val digitColor = Color(settings.digitColorArgb)
    val bgColor = Color(atmosphere.splitSeamArgb)
    val titleColor = Color(atmosphere.titleTextArgb)
    val subtitleColor = Color(atmosphere.subtitleTextArgb)
    val actionBtnBg = Color(atmosphere.actionBtnBgArgb)
    val actionBtnIcon = Color(atmosphere.actionBtnIconArgb)
    val onDigitFlip: (() -> Unit)? = if (isActive && settings.flipSoundEnabled) {
        { AlertHelper.playFlipSound(settings.flipSound) }
    } else null

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .padding(
                horizontal = 24.dp,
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
                    color = titleColor,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.8.sp
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    color = subtitleColor,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 1.4.sp
                )
            }

            val sideClearance = 76.dp
            val digitsAreaWidth = (boxMaxWidth - sideClearance * 2).coerceAtLeast(200.dp)
            val gap = min(digitsAreaWidth * 0.02f, 14.dp).coerceAtLeast(5.dp)
            val pairWidth = min((digitsAreaWidth - gap * 4 - 20.dp) / 3.25f, 185.dp)
            val pairHeight = min(min(boxMaxHeight * 0.64f, pairWidth * 1.24f), 220.dp)
            val fontSize = scaledSp(min(pairHeight, pairWidth * 0.92f))

            Row(
                modifier = Modifier.align(Alignment.Center),
                horizontalArrangement = Arrangement.spacedBy(gap),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FlipDigitPair(
                    value = firstValue,
                    digitColor = digitColor,
                    backgroundColor = bgColor,
                    showCardBacking = settings.showCardBacking,
                    animateFlip = settings.flipAnimationEnabled,
                    cardWidth = pairWidth,
                    cardHeight = pairHeight,
                    fontSize = fontSize,
                    clockTheme = settings.clockTheme,
                    cardStyle = settings.cardStyle,
                    digitFont = settings.digitFont,
                    splitThickness = 4.dp,
                    onFlip = onDigitFlip
                )
                FlipColonDots(atmosphere = atmosphere, cardHeight = pairHeight)
                FlipDigitPair(
                    value = secondValue,
                    digitColor = digitColor,
                    backgroundColor = bgColor,
                    showCardBacking = settings.showCardBacking,
                    animateFlip = settings.flipAnimationEnabled,
                    cardWidth = pairWidth,
                    cardHeight = pairHeight,
                    fontSize = fontSize,
                    clockTheme = settings.clockTheme,
                    cardStyle = settings.cardStyle,
                    digitFont = settings.digitFont,
                    splitThickness = 4.dp,
                    onFlip = onDigitFlip
                )
                FlipColonDots(atmosphere = atmosphere, cardHeight = pairHeight)
                FlipDigitPair(
                    value = thirdValue,
                    digitColor = digitColor,
                    backgroundColor = bgColor,
                    showCardBacking = settings.showCardBacking,
                    animateFlip = settings.flipAnimationEnabled,
                    cardWidth = pairWidth,
                    cardHeight = pairHeight,
                    fontSize = fontSize,
                    clockTheme = settings.clockTheme,
                    cardStyle = settings.cardStyle,
                    digitFont = settings.digitFont,
                    splitThickness = 4.dp,
                    onFlip = onDigitFlip
                )
            }

            TimerActionButtons(
                isLandscape = true,
                isRunning = isRunning,
                onOpenSettings = onOpenSettings,
                onStopReset = onReset,
                onTogglePlayPause = onTogglePlayPause,
                btnBgColor = actionBtnBg,
                btnIconColor = actionBtnIcon,
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 12.dp)
            )
        } else {
            Column(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 26.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = title,
                    color = titleColor,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.8.sp
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = subtitle,
                    color = subtitleColor,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 1.4.sp
                )
            }

            val pairWidth = min(boxMaxWidth * 0.62f, 235.dp)
            val pairHeight = min(boxMaxHeight * 0.255f, 195.dp)
            val fontSize = scaledSp(min(pairHeight, pairWidth * 0.92f))

            Column(
                modifier = Modifier.align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(min(boxMaxHeight * 0.036f, 24.dp))
            ) {
                FlipDigitPair(
                    value = firstValue,
                    digitColor = digitColor,
                    backgroundColor = bgColor,
                    showCardBacking = settings.showCardBacking,
                    animateFlip = settings.flipAnimationEnabled,
                    cardWidth = pairWidth,
                    cardHeight = pairHeight,
                    fontSize = fontSize,
                    clockTheme = settings.clockTheme,
                    cardStyle = settings.cardStyle,
                    digitFont = settings.digitFont,
                    splitThickness = 4.dp,
                    onFlip = onDigitFlip
                )
                FlipDigitPair(
                    value = secondValue,
                    digitColor = digitColor,
                    backgroundColor = bgColor,
                    showCardBacking = settings.showCardBacking,
                    animateFlip = settings.flipAnimationEnabled,
                    cardWidth = pairWidth,
                    cardHeight = pairHeight,
                    fontSize = fontSize,
                    clockTheme = settings.clockTheme,
                    cardStyle = settings.cardStyle,
                    digitFont = settings.digitFont,
                    splitThickness = 4.dp,
                    onFlip = onDigitFlip
                )
            }

            TimerActionButtons(
                isLandscape = false,
                isRunning = isRunning,
                onOpenSettings = onOpenSettings,
                onStopReset = onReset,
                onTogglePlayPause = onTogglePlayPause,
                btnBgColor = actionBtnBg,
                btnIconColor = actionBtnIcon,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 18.dp)
            )

            val secHeight = 36.dp
            FlipDigitPair(
                value = thirdValue,
                digitColor = digitColor,
                backgroundColor = bgColor,
                showCardBacking = settings.showCardBacking,
                animateFlip = settings.flipAnimationEnabled,
                cardWidth = 46.dp,
                cardHeight = secHeight,
                fontSize = scaledSp(secHeight, 0.80f),
                clockTheme = settings.clockTheme,
                cardStyle = settings.cardStyle,
                digitFont = settings.digitFont,
                splitThickness = 2.dp,
                onFlip = onDigitFlip,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 6.dp, bottom = 20.dp)
            )
        }
    }
}
