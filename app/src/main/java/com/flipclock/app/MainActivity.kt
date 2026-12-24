package com.flipclock.app

import android.Manifest
import android.app.Activity
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ActivityInfo
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.os.BatteryManager
import android.os.Build
import android.os.Bundle
import android.os.SystemClock
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.flipclock.app.model.AppMode
import com.flipclock.app.model.ClockSettings
import com.flipclock.app.model.OrientationMode
import com.flipclock.app.model.PomodoroPhase
import com.flipclock.app.model.ReminderItem
import com.flipclock.app.model.ReminderRepository
import com.flipclock.app.model.SettingsRepository
import com.flipclock.app.model.resolveClockThemeAtmosphere
import com.flipclock.app.reminder.ReminderScheduler
import com.flipclock.app.ui.components.BatteryStatusBadge
import com.flipclock.app.ui.components.GestureFeedbackHud
import com.flipclock.app.ui.components.GestureHudState
import com.flipclock.app.ui.components.ModeNavigationBar
import com.flipclock.app.ui.components.SubtleReminderButton
import com.flipclock.app.ui.components.SubtleSettingsButton
import com.flipclock.app.ui.screens.ClockScreen
import com.flipclock.app.ui.screens.PomodoroScreen
import com.flipclock.app.ui.screens.StopwatchScreen
import com.flipclock.app.ui.sheets.ReminderAlertOverlay
import com.flipclock.app.ui.sheets.ReminderSheet
import com.flipclock.app.ui.sheets.SettingsSheet
import com.flipclock.app.ui.sheets.TimerSettingsSheet
import com.flipclock.app.util.AlertHelper
import com.flipclock.app.widget.FlipClockWidgetProvider
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

private val BurnInShifts = listOf(
    0 to 0,
    2 to 0,
    2 to 2,
    0 to 2,
    -2 to 2,
    -2 to 0,
    -2 to -2,
    0 to -2,
    2 to -2
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        WindowCompat.setDecorFitsSystemWindows(window, false)

        val repository = SettingsRepository(applicationContext)

        setContent {
            MaterialTheme(
                colorScheme = darkColorScheme(
                    background = Color.Black,
                    surface = Color(0xFF141414),
                    primary = Color(0xFF00ACC1)
                )
            ) {
                FlipClockRoot(repository = repository, activity = this)
            }
        }
    }
}

@Composable
private fun FlipClockRoot(
    repository: SettingsRepository,
    activity: Activity
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE

    var settings by remember { mutableStateOf(repository.load()) }

    // OLED burn-in pixel shift
    var burnInStep by remember { mutableIntStateOf(0) }
    LaunchedEffect(settings.oledBurnInProtection) {
        if (!settings.oledBurnInProtection) {
            burnInStep = 0
            return@LaunchedEffect
        }
        while (true) {
            delay(45000L)
            burnInStep = (burnInStep + 1) % BurnInShifts.size
        }
    }
    val (targetShiftX, targetShiftY) = if (settings.oledBurnInProtection) BurnInShifts[burnInStep] else (0 to 0)
    val burnInShiftX by animateDpAsState(targetShiftX.dp, tween(1200), label = "burnInX")
    val burnInShiftY by animateDpAsState(targetShiftY.dp, tween(1200), label = "burnInY")

    // Pomodoro state
    var pomoPhase by remember { mutableStateOf(PomodoroPhase.FOCUS) }
    var pomoRunning by remember { mutableStateOf(false) }
    var pomoCompletedCount by remember { mutableIntStateOf(0) }
    var pomoRemainingSeconds by remember { mutableIntStateOf(settings.pomodoroFocusMinutes * 60) }

    LaunchedEffect(pomoRunning, settings.ambientFocusSoundEnabled, settings.ambientSound) {
        if (pomoRunning && settings.ambientFocusSoundEnabled) {
            AlertHelper.startAmbientFocusSound(settings.ambientSound)
        } else {
            AlertHelper.stopAmbientFocusSound()
        }
    }

    LaunchedEffect(Unit) {
        FlipClockWidgetProvider.publishDynamicPreviews(context)
    }

    DisposableEffect(Unit) {
        onDispose { AlertHelper.stopAmbientFocusSound() }
    }

    // Battery & charging monitor
    var batteryPercent by remember { mutableStateOf<Int?>(null) }
    var batteryCharging by remember { mutableStateOf(false) }

    DisposableEffect(context) {
        val filter = IntentFilter(Intent.ACTION_BATTERY_CHANGED)
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context?, intent: Intent?) {
                intent ?: return
                val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
                val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, 100).coerceAtLeast(1)
                if (level >= 0) {
                    batteryPercent = ((level * 100f) / scale).toInt().coerceIn(0, 100)
                }
                val status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
                batteryCharging =
                    status == BatteryManager.BATTERY_STATUS_CHARGING ||
                    status == BatteryManager.BATTERY_STATUS_FULL
            }
        }
        val sticky = context.registerReceiver(receiver, filter)
        if (sticky != null) {
            receiver.onReceive(context, sticky)
        }
        onDispose {
            runCatching { context.unregisterReceiver(receiver) }
        }
    }

    fun updateSettings(updated: ClockSettings) {
        val focusChanged = updated.pomodoroFocusMinutes != settings.pomodoroFocusMinutes
        val breakChanged = updated.pomodoroBreakMinutes != settings.pomodoroBreakMinutes
        val breakDisabledNow = !updated.pomodoroBreakEnabled && settings.pomodoroBreakEnabled
        settings = updated
        repository.save(updated)
        FlipClockWidgetProvider.updateAllWidgets(context)
        if (breakDisabledNow && !pomoRunning && pomoPhase == PomodoroPhase.BREAK) {
            pomoPhase = PomodoroPhase.FOCUS
            pomoRemainingSeconds = updated.pomodoroFocusMinutes * 60
        } else if (focusChanged && !pomoRunning && pomoPhase == PomodoroPhase.FOCUS) {
            pomoRemainingSeconds = updated.pomodoroFocusMinutes * 60
        } else if (breakChanged && !pomoRunning && pomoPhase == PomodoroPhase.BREAK) {
            pomoRemainingSeconds = updated.pomodoroBreakMinutes * 60
        }
    }

    // Apply keep-screen-on, orientation, and immersive fullscreen
    LaunchedEffect(settings.keepScreenOn, settings.orientationMode, settings.immersiveFullscreen) {
        if (settings.keepScreenOn) {
            activity.window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        } else {
            activity.window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }

        activity.requestedOrientation = when (settings.orientationMode) {
            OrientationMode.AUTO -> ActivityInfo.SCREEN_ORIENTATION_FULL_SENSOR
            OrientationMode.PORTRAIT -> ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
            OrientationMode.LANDSCAPE -> ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
        }

        val controller = WindowInsetsControllerCompat(activity.window, activity.window.decorView)
        controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        if (settings.immersiveFullscreen) {
            controller.hide(WindowInsetsCompat.Type.systemBars())
        } else {
            controller.show(WindowInsetsCompat.Type.systemBars())
        }
    }

    // Clock state
    var hourText by remember { mutableStateOf("12") }
    var minuteText by remember { mutableStateOf("00") }
    var secondText by remember { mutableStateOf("00") }
    var amPmText by remember { mutableStateOf<String?>("AM") }
    var dateText by remember { mutableStateOf("") }
    val dateFormatter = remember { SimpleDateFormat("EEE • MMM dd", Locale.ENGLISH) }

    LaunchedEffect(settings.is24Hour, settings.leadingZeroHour) {
        while (true) {
            val cal = Calendar.getInstance()
            val minute = cal.get(Calendar.MINUTE)
            val second = cal.get(Calendar.SECOND)
            if (settings.is24Hour) {
                val h24 = cal.get(Calendar.HOUR_OF_DAY)
                hourText = h24.toString().padStart(2, '0')
                amPmText = null
            } else {
                val h12 = cal.get(Calendar.HOUR).let { if (it == 0) 12 else it }
                hourText = if (settings.leadingZeroHour) h12.toString().padStart(2, '0') else h12.toString()
                amPmText = if (cal.get(Calendar.AM_PM) == Calendar.AM) "AM" else "PM"
            }
            minuteText = minute.toString().padStart(2, '0')
            secondText = second.toString().padStart(2, '0')
            dateText = dateFormatter.format(cal.time).uppercase(Locale.ENGLISH)
            delay(200L)
        }
    }

    LaunchedEffect(pomoRunning, pomoPhase, settings.pomodoroAutoLoop, settings.pomodoroBreakEnabled) {
        if (!pomoRunning) return@LaunchedEffect
        var lastTick = SystemClock.elapsedRealtime()
        while (pomoRunning) {
            delay(250L)
            val now = SystemClock.elapsedRealtime()
            val elapsedSec = ((now - lastTick) / 1000L).toInt()
            if (elapsedSec >= 1) {
                lastTick += elapsedSec * 1000L
                val next = (pomoRemainingSeconds - elapsedSec).coerceAtLeast(0)
                pomoRemainingSeconds = next
                if (next == 0) {
                    AlertHelper.triggerCompletionAlert(
                        context = context,
                        playSound = settings.soundAlertEnabled,
                        vibrate = settings.vibrationAlertEnabled,
                        alarmSound = settings.alarmSound
                    )
                    if (pomoPhase == PomodoroPhase.FOCUS) {
                        pomoCompletedCount++
                        if (settings.pomodoroBreakEnabled) {
                            pomoPhase = PomodoroPhase.BREAK
                            pomoRemainingSeconds = settings.pomodoroBreakMinutes * 60
                        } else {
                            pomoPhase = PomodoroPhase.FOCUS
                            pomoRemainingSeconds = settings.pomodoroFocusMinutes * 60
                        }
                    } else {
                        pomoPhase = PomodoroPhase.FOCUS
                        pomoRemainingSeconds = settings.pomodoroFocusMinutes * 60
                    }
                    pomoRunning = settings.pomodoroAutoLoop
                }
            }
        }
    }

    // Stopwatch state
    var swRunning by remember { mutableStateOf(false) }
    var swAccumulatedMs by remember { mutableLongStateOf(0L) }
    var swStartElapsedMs by remember { mutableLongStateOf(0L) }
    var swDisplayMs by remember { mutableLongStateOf(0L) }

    LaunchedEffect(swRunning) {
        if (!swRunning) return@LaunchedEffect
        swStartElapsedMs = SystemClock.elapsedRealtime()
        while (swRunning) {
            swDisplayMs = swAccumulatedMs + (SystemClock.elapsedRealtime() - swStartElapsedMs)
            delay(100L)
        }
    }

    // Pager & overlay controls (CLOCK centered at index 1 between POMODORO and STOPWATCH)
    val pagerState = rememberPagerState(initialPage = AppMode.CLOCK.ordinal, pageCount = { AppMode.entries.size })
    var showModeBar by remember { mutableStateOf(true) }
    var interactionNonce by remember { mutableIntStateOf(0) }
    var showCornerControls by remember { mutableStateOf(false) }
    var cornerInteractionNonce by remember { mutableIntStateOf(0) }
    var showTimerSettingsSheet by remember { mutableStateOf(false) }
    var showSettingsSheet by remember { mutableStateOf(false) }
    var showReminderSheet by remember { mutableStateOf(false) }

    val reminderRepository = remember { ReminderRepository(context.applicationContext) }
    var reminders by remember { mutableStateOf(reminderRepository.load()) }
    var ringingReminder by remember { mutableStateOf<ReminderItem?>(null) }

    val notificationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { }

    fun updateReminders(next: List<ReminderItem>) {
        val sorted = next.sortedBy { it.triggerAtMs }
        reminders = sorted
        reminderRepository.save(sorted)
        ReminderScheduler.syncAll(context.applicationContext, sorted)
    }

    LaunchedEffect(reminders) {
        if (reminders.none { it.enabled }) return@LaunchedEffect
        while (true) {
            val now = System.currentTimeMillis()
            val due = reminders.firstOrNull { it.enabled && it.triggerAtMs <= now }
            if (due != null) {
                updateReminders(
                    reminders.map { if (it.id == due.id) it.copy(enabled = false) else it }
                )
                ringingReminder = due
                AlertHelper.triggerCompletionAlert(
                    context = context,
                    playSound = settings.soundAlertEnabled,
                    vibrate = settings.vibrationAlertEnabled,
                    alarmSound = settings.alarmSound
                )
            }
            delay(1000L)
        }
    }

    // Soft hourly chime on top of the hour in Clock mode
    var lastChimedHour by remember { mutableIntStateOf(Calendar.getInstance().get(Calendar.HOUR_OF_DAY)) }
    LaunchedEffect(settings.hourlyChimeEnabled, pagerState.currentPage) {
        if (!settings.hourlyChimeEnabled || pagerState.currentPage != AppMode.CLOCK.ordinal) {
            return@LaunchedEffect
        }
        while (true) {
            val cal = Calendar.getInstance()
            val hour = cal.get(Calendar.HOUR_OF_DAY)
            val minute = cal.get(Calendar.MINUTE)
            if (minute == 0 && hour != lastChimedHour) {
                lastChimedHour = hour
                AlertHelper.playHourlyChime()
            } else if (minute != 0) {
                lastChimedHour = hour
            }
            delay(1000L)
        }
    }

    var liveBrightness by remember { mutableFloatStateOf(settings.brightnessLevel) }
    LaunchedEffect(settings.brightnessLevel) {
        liveBrightness = settings.brightnessLevel
    }

    LaunchedEffect(liveBrightness, settings.swipeBrightnessEnabled) {
        val lp = activity.window.attributes
        lp.screenBrightness = if (!settings.swipeBrightnessEnabled || liveBrightness >= 0.99f) {
            WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE
        } else {
            liveBrightness.coerceIn(0.05f, 1f)
        }
        activity.window.attributes = lp
    }

    var gestureHudState by remember { mutableStateOf<GestureHudState?>(null) }
    var hudHideJob by remember { mutableStateOf<Job?>(null) }
    fun showGestureHud(state: GestureHudState, durationMs: Long = 1400L) {
        gestureHudState = state
        hudHideJob?.cancel()
        hudHideJob = scope.launch {
            delay(durationMs)
            gestureHudState = null
        }
    }

    fun togglePomodoroPlayPause() {
        if (pomoRemainingSeconds <= 0) {
            pomoRemainingSeconds = if (pomoPhase == PomodoroPhase.FOCUS) {
                settings.pomodoroFocusMinutes * 60
            } else {
                settings.pomodoroBreakMinutes * 60
            }
        }
        pomoRunning = !pomoRunning
    }

    fun toggleStopwatchPlayPause() {
        if (swRunning) {
            swAccumulatedMs += SystemClock.elapsedRealtime() - swStartElapsedMs
            swDisplayMs = swAccumulatedMs
            swRunning = false
        } else {
            swStartElapsedMs = SystemClock.elapsedRealtime()
            swRunning = true
        }
    }

    LaunchedEffect(interactionNonce, pagerState.currentPage) {
        showModeBar = true
        delay(2800L)
        showModeBar = false
    }

    LaunchedEffect(cornerInteractionNonce) {
        if (cornerInteractionNonce == 0) return@LaunchedEffect
        showCornerControls = true
        delay(3000L)
        showCornerControls = false
    }

    val atmosphere = remember(settings.clockTheme, settings.backgroundColorArgb) {
        resolveClockThemeAtmosphere(settings.clockTheme, settings.backgroundColorArgb)
    }

    val canvasBrush = remember(atmosphere) {
        if (atmosphere.isRadialCanvas) {
            Brush.verticalGradient(
                listOf(
                    Color(atmosphere.canvasTopArgb),
                    Color(atmosphere.canvasMidArgb),
                    Color(atmosphere.canvasBottomArgb)
                )
            )
        } else {
            Brush.verticalGradient(
                listOf(
                    Color(atmosphere.canvasTopArgb),
                    Color(atmosphere.canvasMidArgb),
                    Color(atmosphere.canvasBottomArgb)
                )
            )
        }
    }

    val nightScrimAlpha = if (settings.swipeBrightnessEnabled && liveBrightness < 0.25f) {
        ((0.25f - liveBrightness) / 0.20f).coerceIn(0f, 1f) * 0.48f
    } else {
        0f
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(canvasBrush)
            .pointerInput(settings.doubleTapPauseEnabled) {
                detectTapGestures(
                    onTap = {
                        interactionNonce++
                        cornerInteractionNonce++
                    },
                    onDoubleTap = {
                        if (settings.doubleTapPauseEnabled) {
                            when (AppMode.entries[pagerState.currentPage]) {
                                AppMode.POMODORO -> {
                                    togglePomodoroPlayPause()
                                    showGestureHud(GestureHudState.TimerToggle(pomoRunning), 950L)
                                }
                                AppMode.STOPWATCH -> {
                                    toggleStopwatchPlayPause()
                                    showGestureHud(GestureHudState.TimerToggle(swRunning), 950L)
                                }
                                AppMode.CLOCK -> {
                                    interactionNonce++
                                    cornerInteractionNonce++
                                }
                            }
                        } else {
                            interactionNonce++
                            cornerInteractionNonce++
                        }
                    },
                    onLongPress = { showSettingsSheet = true }
                )
            }
            .pointerInput(settings.swipeBrightnessEnabled) {
                if (!settings.swipeBrightnessEnabled) return@pointerInput
                detectVerticalDragGestures(
                    onVerticalDrag = { change, dragAmount ->
                        change.consume()
                        val updated = (liveBrightness - dragAmount / 680f).coerceIn(0.05f, 1f)
                        liveBrightness = updated
                        showGestureHud(GestureHudState.Brightness(updated), 1400L)
                    },
                    onDragEnd = {
                        val rounded = (liveBrightness * 100f).toInt() / 100f
                        updateSettings(settings.copy(brightnessLevel = rounded.coerceIn(0.05f, 1f)))
                    }
                )
            }
    ) {
        // Subtle walnut wood grain & ambient glow textures for full-screen themes
        if (atmosphere.isWoodGrain || atmosphere.showCenterGlow) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                if (atmosphere.isWoodGrain) {
                    var x = 0f
                    var stripeIdx = 0
                    while (x < size.width) {
                        val alpha = if (stripeIdx % 3 == 0) 0.14f else 0.06f
                        val stripeWidth = if (stripeIdx % 2 == 0) 5f else 3f
                        drawRect(
                            color = Color(0xFF120803).copy(alpha = alpha),
                            topLeft = Offset(x, 0f),
                            size = androidx.compose.ui.geometry.Size(stripeWidth, size.height)
                        )
                        x += if (stripeIdx % 2 == 0) 22f else 34f
                        stripeIdx++
                    }
                }
                if (atmosphere.showCenterGlow) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(atmosphere.centerGlowArgb), Color.Transparent),
                            center = center,
                            radius = size.minDimension * 0.72f
                        ),
                        radius = size.minDimension * 0.72f,
                        center = center
                    )
                }
            }
        }

        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    translationX = burnInShiftX.toPx()
                    translationY = burnInShiftY.toPx()
                }
        ) { page ->
            when (AppMode.entries[page]) {
                AppMode.CLOCK -> ClockScreen(
                    hourText = hourText,
                    minuteText = minuteText,
                    secondText = secondText,
                    amPmText = amPmText,
                    dateText = dateText,
                    settings = settings,
                    atmosphere = atmosphere,
                    isLandscape = isLandscape,
                    isActive = pagerState.currentPage == AppMode.CLOCK.ordinal
                )
                AppMode.POMODORO -> PomodoroScreen(
                    remainingSeconds = pomoRemainingSeconds,
                    phase = pomoPhase,
                    completedCount = pomoCompletedCount,
                    isRunning = pomoRunning,
                    settings = settings,
                    atmosphere = atmosphere,
                    isLandscape = isLandscape,
                    isActive = pagerState.currentPage == AppMode.POMODORO.ordinal,
                    onOpenSettings = { showTimerSettingsSheet = true },
                    onReset = {
                        pomoRunning = false
                        pomoPhase = PomodoroPhase.FOCUS
                        pomoCompletedCount = 0
                        pomoRemainingSeconds = settings.pomodoroFocusMinutes * 60
                    },
                    onTogglePlayPause = ::togglePomodoroPlayPause
                )
                AppMode.STOPWATCH -> StopwatchScreen(
                    elapsedMillis = swDisplayMs,
                    isRunning = swRunning,
                    settings = settings,
                    atmosphere = atmosphere,
                    isLandscape = isLandscape,
                    isActive = pagerState.currentPage == AppMode.STOPWATCH.ordinal,
                    onOpenSettings = { showTimerSettingsSheet = true },
                    onReset = {
                        swRunning = false
                        swAccumulatedMs = 0L
                        swDisplayMs = 0L
                    },
                    onTogglePlayPause = ::toggleStopwatchPlayPause
                )
            }
        }

        if (nightScrimAlpha > 0.01f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = nightScrimAlpha))
            )
        }

        // Subtle Battery & Charging badge in Top-Right
        BatteryStatusBadge(
            visible = settings.showBattery && (isLandscape || !showModeBar),
            levelPercent = batteryPercent,
            isCharging = batteryCharging,
            digitColor = Color(atmosphere.metaTextArgb),
            isLightCanvas = atmosphere.isLightCanvas,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .statusBarsPadding()
                .displayCutoutPadding()
                .padding(
                    top = if (isLandscape) 12.dp else 10.dp,
                    end = if (isLandscape) 20.dp else 16.dp
                )
        )

        // Discreet reminder + settings buttons in bottom-right corner (hidden until display tap)
        Row(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .navigationBarsPadding()
                .padding(
                    bottom = if (isLandscape) 16.dp else 26.dp,
                    end = if (isLandscape) 16.dp else 14.dp
                ),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SubtleReminderButton(
                visible = settings.showFloatingColorButton && showCornerControls,
                hasActiveReminder = reminders.any { it.enabled && it.triggerAtMs > System.currentTimeMillis() },
                onClick = {
                    cornerInteractionNonce++
                    showReminderSheet = true
                },
                bgColor = Color(atmosphere.settingsBtnBgArgb),
                iconColor = Color(atmosphere.settingsBtnColorArgb),
                borderColor = Color(atmosphere.navBorderArgb)
            )
            SubtleSettingsButton(
                visible = settings.showFloatingColorButton && showCornerControls,
                onClick = {
                    cornerInteractionNonce++
                    showSettingsSheet = true
                },
                bgColor = Color(atmosphere.settingsBtnBgArgb),
                iconColor = Color(atmosphere.settingsBtnColorArgb),
                borderColor = Color(atmosphere.navBorderArgb)
            )
        }

        // Auto-hiding mode switcher pill (swipe left/right or tap pill)
        ModeNavigationBar(
            visible = showModeBar,
            currentModeIndex = pagerState.currentPage,
            atmosphere = atmosphere,
            onSelectMode = { target ->
                interactionNonce++
                scope.launch {
                    pagerState.animateScrollToPage(target)
                }
            },
            modifier = Modifier
                .align(if (isLandscape) Alignment.BottomCenter else Alignment.TopCenter)
                .then(
                    if (isLandscape) {
                        Modifier
                            .navigationBarsPadding()
                            .displayCutoutPadding()
                            .padding(bottom = 12.dp)
                    } else {
                        Modifier
                            .statusBarsPadding()
                            .displayCutoutPadding()
                            .padding(top = 10.dp)
                    }
                )
        )

        GestureFeedbackHud(
            state = gestureHudState,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .displayCutoutPadding()
                .padding(top = 56.dp)
        )

        if (showTimerSettingsSheet) {
            TimerSettingsSheet(
                settings = settings,
                onUpdateSettings = ::updateSettings,
                onDismiss = { showTimerSettingsSheet = false }
            )
        }

        if (showSettingsSheet) {
            SettingsSheet(
                settings = settings,
                onUpdateSettings = ::updateSettings,
                onDismiss = { showSettingsSheet = false }
            )
        }

        if (showReminderSheet) {
            ReminderSheet(
                reminders = reminders,
                is24Hour = settings.is24Hour,
                onAddReminder = { title, triggerAtMs ->
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                        ContextCompat.checkSelfPermission(
                            context,
                            Manifest.permission.POST_NOTIFICATIONS
                        ) != PackageManager.PERMISSION_GRANTED
                    ) {
                        notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    }
                    val item = ReminderItem(
                        id = "${System.currentTimeMillis()}-${reminders.size}",
                        title = title,
                        triggerAtMs = triggerAtMs,
                        enabled = true,
                        createdAtMs = System.currentTimeMillis()
                    )
                    updateReminders(reminders + item)
                },
                onToggleReminder = { id ->
                    updateReminders(
                        reminders.map { if (it.id == id) it.copy(enabled = !it.enabled) else it }
                    )
                },
                onDeleteReminder = { id ->
                    ReminderScheduler.cancel(context.applicationContext, id)
                    updateReminders(reminders.filterNot { it.id == id })
                },
                onDismiss = { showReminderSheet = false }
            )
        }

        ReminderAlertOverlay(
            reminder = ringingReminder,
            is24Hour = settings.is24Hour,
            onSnooze = { id ->
                val nextMs = System.currentTimeMillis() + 10 * 60_000L
                updateReminders(
                    reminders.map {
                        if (it.id == id) it.copy(triggerAtMs = nextMs, enabled = true) else it
                    }
                )
                ringingReminder = null
            },
            onDismiss = { ringingReminder = null }
        )
    }
}
