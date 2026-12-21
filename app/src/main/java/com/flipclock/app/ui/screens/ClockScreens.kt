package com.flipclock.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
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
import com.flipclock.app.model.ClockThemeAtmosphere
import com.flipclock.app.model.FlipMotionMode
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
                horizontal = 16.dp,
                vertical = if (isLandscape) 14.dp else 24.dp
            )
    ) {
        val boxMaxWidth = maxWidth
        val boxMaxHeight = maxHeight

        if (isLandscape && amPmText != null) {
            Text(
                text = amPmText,
                color = metaColor,
                fontSize = 22.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 1.2.sp,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .statusBarsPadding()
                    .displayCutoutPadding()
                    .padding(start = 8.dp, top = 10.dp)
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
                    .statusBarsPadding()
                    .displayCutoutPadding()
                    .padding(top = if (isLandscape) 14.dp else 28.dp)
            )
        }

        if (isLandscape) {
            if (settings.showSeconds) {
                val gap = min(boxMaxWidth * 0.018f, 14.dp).coerceAtLeast(5.dp)
                val cardSize = min(
                    (boxMaxWidth - gap * 4 - 24.dp) / 3f,
                    min(boxMaxHeight * 0.76f, 280.dp)
                )
                val fontSize = scaledSp(cardSize, 0.76f)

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
                        animateFlip = settings.flipMotionMode != FlipMotionMode.OFF,
                        flipMotionMode = settings.flipMotionMode,
                        cardWidth = cardSize,
                        cardHeight = cardSize,
                        fontSize = fontSize,
                        clockTheme = settings.clockTheme,
                        cardStyle = settings.cardStyle,
                        digitFont = settings.digitFont,
                        splitThickness = 4.dp,
                        onFlip = onDigitFlip
                    )
                    FlipColonDots(atmosphere = atmosphere, cardHeight = cardSize)
                    FlipDigitPair(
                        value = minuteText,
                        digitColor = digitColor,
                        backgroundColor = bgColor,
                        showCardBacking = settings.showCardBacking,
                        animateFlip = settings.flipMotionMode != FlipMotionMode.OFF,
                        flipMotionMode = settings.flipMotionMode,
                        cardWidth = cardSize,
                        cardHeight = cardSize,
                        fontSize = fontSize,
                        clockTheme = settings.clockTheme,
                        cardStyle = settings.cardStyle,
                        digitFont = settings.digitFont,
                        splitThickness = 4.dp,
                        onFlip = onDigitFlip
                    )
                    FlipColonDots(atmosphere = atmosphere, cardHeight = cardSize)
                    FlipDigitPair(
                        value = secondText,
                        digitColor = digitColor,
                        backgroundColor = bgColor,
                        showCardBacking = settings.showCardBacking,
                        animateFlip = settings.flipMotionMode != FlipMotionMode.OFF,
                        flipMotionMode = settings.flipMotionMode,
                        cardWidth = cardSize,
                        cardHeight = cardSize,
                        fontSize = fontSize,
                        clockTheme = settings.clockTheme,
                        cardStyle = settings.cardStyle,
                        digitFont = settings.digitFont,
                        splitThickness = 4.dp,
                        onFlip = onDigitFlip
                    )
                }
            } else {
                val gap = min(boxMaxWidth * 0.032f, 24.dp).coerceAtLeast(10.dp)
                val cardSize = min(
                    (boxMaxWidth - gap * 2 - 18.dp) * 0.42f,
                    min(boxMaxHeight * 0.76f, 295.dp)
                )
                val fontSize = scaledSp(cardSize, 0.76f)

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
                        animateFlip = settings.flipMotionMode != FlipMotionMode.OFF,
                        flipMotionMode = settings.flipMotionMode,
                        cardWidth = cardSize,
                        cardHeight = cardSize,
                        fontSize = fontSize,
                        clockTheme = settings.clockTheme,
                        cardStyle = settings.cardStyle,
                        digitFont = settings.digitFont,
                        splitThickness = 4.dp,
                        onFlip = onDigitFlip
                    )
                    FlipColonDots(atmosphere = atmosphere, cardHeight = cardSize)
                    FlipDigitPair(
                        value = minuteText,
                        digitColor = digitColor,
                        backgroundColor = bgColor,
                        showCardBacking = settings.showCardBacking,
                        animateFlip = settings.flipMotionMode != FlipMotionMode.OFF,
                        flipMotionMode = settings.flipMotionMode,
                        cardWidth = cardSize,
                        cardHeight = cardSize,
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
            val cardSize = min(min(boxMaxWidth * 0.78f, boxMaxHeight * 0.305f), 310.dp)
            val fontSize = scaledSp(cardSize, 0.76f)
            val dotPad = min(boxMaxHeight * 0.018f, 14.dp)
            val groupWidth = min(boxMaxWidth, cardSize + 20.dp)

            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(bottom = if (settings.showSeconds) 22.dp else 8.dp)
                    .width(groupWidth),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (amPmText != null) {
                    Text(
                        text = amPmText,
                        color = metaColor,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 1.2.sp,
                        modifier = Modifier
                            .align(Alignment.Start)
                            .padding(bottom = 10.dp)
                    )
                }
                FlipDigitPair(
                    value = hourText,
                    digitColor = digitColor,
                    backgroundColor = bgColor,
                    showCardBacking = settings.showCardBacking,
                    animateFlip = settings.flipMotionMode != FlipMotionMode.OFF,
                        flipMotionMode = settings.flipMotionMode,
                    cardWidth = cardSize,
                    cardHeight = cardSize,
                    fontSize = fontSize,
                    clockTheme = settings.clockTheme,
                    cardStyle = settings.cardStyle,
                    digitFont = settings.digitFont,
                    splitThickness = 4.dp,
                    onFlip = onDigitFlip
                )
                Spacer(modifier = Modifier.height(dotPad))
                FlipColonDots(
                    atmosphere = atmosphere,
                    cardHeight = cardSize,
                    isHorizontal = true
                )
                Spacer(modifier = Modifier.height(dotPad))
                FlipDigitPair(
                    value = minuteText,
                    digitColor = digitColor,
                    backgroundColor = bgColor,
                    showCardBacking = settings.showCardBacking,
                    animateFlip = settings.flipMotionMode != FlipMotionMode.OFF,
                        flipMotionMode = settings.flipMotionMode,
                    cardWidth = cardSize,
                    cardHeight = cardSize,
                    fontSize = fontSize,
                    clockTheme = settings.clockTheme,
                    cardStyle = settings.cardStyle,
                    digitFont = settings.digitFont,
                    splitThickness = 4.dp,
                    onFlip = onDigitFlip
                )
                if (settings.showSeconds) {
                    val secSize = 52.dp
                    FlipDigitPair(
                        value = secondText,
                        digitColor = digitColor,
                        backgroundColor = bgColor,
                        showCardBacking = settings.showCardBacking,
                        animateFlip = settings.flipMotionMode != FlipMotionMode.OFF,
                        flipMotionMode = settings.flipMotionMode,
                        cardWidth = secSize,
                        cardHeight = secSize,
                        fontSize = scaledSp(secSize, 0.72f),
                        clockTheme = settings.clockTheme,
                        cardStyle = settings.cardStyle,
                        digitFont = settings.digitFont,
                        splitThickness = 2.dp,
                        onFlip = onDigitFlip,
                        modifier = Modifier
                            .align(Alignment.End)
                            .padding(top = 10.dp)
                    )
                }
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

    Box(modifier = modifier.fillMaxSize()) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    horizontal = 16.dp,
                    vertical = if (isLandscape) 14.dp else 24.dp
                )
        ) {
            val boxMaxWidth = maxWidth
            val boxMaxHeight = maxHeight

        if (isLandscape) {
            Column(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .statusBarsPadding()
                    .displayCutoutPadding()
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

            val sideClearance = 56.dp
            val digitsAreaWidth = (boxMaxWidth - sideClearance * 2).coerceAtLeast(200.dp)
            val gap = min(digitsAreaWidth * 0.018f, 12.dp).coerceAtLeast(5.dp)
            val cardSize = min(
                (digitsAreaWidth - gap * 4 - 22.dp) / 3f,
                min(boxMaxHeight * 0.72f, 260.dp)
            )
            val fontSize = scaledSp(cardSize, 0.76f)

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
                    animateFlip = settings.flipMotionMode != FlipMotionMode.OFF,
                        flipMotionMode = settings.flipMotionMode,
                    cardWidth = cardSize,
                    cardHeight = cardSize,
                    fontSize = fontSize,
                    clockTheme = settings.clockTheme,
                    cardStyle = settings.cardStyle,
                    digitFont = settings.digitFont,
                    splitThickness = 4.dp,
                    onFlip = onDigitFlip
                )
                FlipColonDots(atmosphere = atmosphere, cardHeight = cardSize)
                FlipDigitPair(
                    value = secondValue,
                    digitColor = digitColor,
                    backgroundColor = bgColor,
                    showCardBacking = settings.showCardBacking,
                    animateFlip = settings.flipMotionMode != FlipMotionMode.OFF,
                        flipMotionMode = settings.flipMotionMode,
                    cardWidth = cardSize,
                    cardHeight = cardSize,
                    fontSize = fontSize,
                    clockTheme = settings.clockTheme,
                    cardStyle = settings.cardStyle,
                    digitFont = settings.digitFont,
                    splitThickness = 4.dp,
                    onFlip = onDigitFlip
                )
                FlipColonDots(atmosphere = atmosphere, cardHeight = cardSize)
                FlipDigitPair(
                    value = thirdValue,
                    digitColor = digitColor,
                    backgroundColor = bgColor,
                    showCardBacking = settings.showCardBacking,
                    animateFlip = settings.flipMotionMode != FlipMotionMode.OFF,
                        flipMotionMode = settings.flipMotionMode,
                    cardWidth = cardSize,
                    cardHeight = cardSize,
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
                    .statusBarsPadding()
                    .displayCutoutPadding()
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

            val cardSize = min(min(boxMaxWidth * 0.72f, boxMaxHeight * 0.27f), 255.dp)
            val fontSize = scaledSp(cardSize, 0.76f)
            val dotPad = min(boxMaxHeight * 0.015f, 12.dp)
            val groupWidth = min(boxMaxWidth, cardSize + 20.dp)
            val secSize = 52.dp

            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(bottom = 18.dp)
                    .width(groupWidth),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                FlipDigitPair(
                    value = firstValue,
                    digitColor = digitColor,
                    backgroundColor = bgColor,
                    showCardBacking = settings.showCardBacking,
                    animateFlip = settings.flipMotionMode != FlipMotionMode.OFF,
                        flipMotionMode = settings.flipMotionMode,
                    cardWidth = cardSize,
                    cardHeight = cardSize,
                    fontSize = fontSize,
                    clockTheme = settings.clockTheme,
                    cardStyle = settings.cardStyle,
                    digitFont = settings.digitFont,
                    splitThickness = 4.dp,
                    onFlip = onDigitFlip
                )
                Spacer(modifier = Modifier.height(dotPad))
                FlipColonDots(
                    atmosphere = atmosphere,
                    cardHeight = cardSize,
                    isHorizontal = true
                )
                Spacer(modifier = Modifier.height(dotPad))
                FlipDigitPair(
                    value = secondValue,
                    digitColor = digitColor,
                    backgroundColor = bgColor,
                    showCardBacking = settings.showCardBacking,
                    animateFlip = settings.flipMotionMode != FlipMotionMode.OFF,
                        flipMotionMode = settings.flipMotionMode,
                    cardWidth = cardSize,
                    cardHeight = cardSize,
                    fontSize = fontSize,
                    clockTheme = settings.clockTheme,
                    cardStyle = settings.cardStyle,
                    digitFont = settings.digitFont,
                    splitThickness = 4.dp,
                    onFlip = onDigitFlip
                )
                FlipDigitPair(
                    value = thirdValue,
                    digitColor = digitColor,
                    backgroundColor = bgColor,
                    showCardBacking = settings.showCardBacking,
                    animateFlip = settings.flipMotionMode != FlipMotionMode.OFF,
                        flipMotionMode = settings.flipMotionMode,
                    cardWidth = secSize,
                    cardHeight = secSize,
                    fontSize = scaledSp(secSize, 0.72f),
                    clockTheme = settings.clockTheme,
                    cardStyle = settings.cardStyle,
                    digitFont = settings.digitFont,
                    splitThickness = 2.dp,
                    onFlip = onDigitFlip,
                    modifier = Modifier
                        .align(Alignment.End)
                        .padding(top = 10.dp)
                )
            }

        }
    }

    if (!isLandscape) {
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
                .navigationBarsPadding()
                .padding(bottom = 26.dp)
        )
    }
    }
}
