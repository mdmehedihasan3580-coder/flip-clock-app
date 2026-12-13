package com.flipclock.app

import android.app.Activity
import android.content.pm.ActivityInfo
import android.content.res.Configuration
import android.os.Bundle
import android.os.SystemClock
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.flipclock.app.model.AppMode
import com.flipclock.app.model.ClockSettings
import com.flipclock.app.model.OrientationMode
import com.flipclock.app.model.PomodoroPhase
import com.flipclock.app.model.SettingsRepository
import com.flipclock.app.ui.components.FloatingColorPickerPill
import com.flipclock.app.ui.components.ModeNavigationBar
import com.flipclock.app.ui.screens.ClockScreen
import com.flipclock.app.ui.screens.PomodoroScreen
import com.flipclock.app.ui.screens.StopwatchScreen
import com.flipclock.app.ui.sheets.ColorThemeSheet
import com.flipclock.app.ui.sheets.SettingsSheet
import com.flipclock.app.util.AlertHelper
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Calendar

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

    // Pomodoro state
    var pomoPhase by remember { mutableStateOf(PomodoroPhase.FOCUS) }
    var pomoRunning by remember { mutableStateOf(false) }
    var pomoRemainingSeconds by remember { mutableIntStateOf(settings.pomodoroFocusMinutes * 60) }

    fun updateSettings(updated: ClockSettings) {
        val focusChanged = updated.pomodoroFocusMinutes != settings.pomodoroFocusMinutes
        settings = updated
        repository.save(updated)
        if (focusChanged && !pomoRunning && pomoPhase == PomodoroPhase.FOCUS) {
            pomoRemainingSeconds = updated.pomodoroFocusMinutes * 60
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
            delay(200L)
        }
    }

    LaunchedEffect(pomoRunning, pomoPhase) {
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
                        vibrate = settings.vibrationAlertEnabled
                    )
                    pomoPhase = if (pomoPhase == PomodoroPhase.FOCUS) PomodoroPhase.BREAK else PomodoroPhase.FOCUS
                    pomoRemainingSeconds = if (pomoPhase == PomodoroPhase.FOCUS) {
                        settings.pomodoroFocusMinutes * 60
                    } else {
                        settings.pomodoroBreakMinutes * 60
                    }
                    pomoRunning = false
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

    // Pager & overlay controls
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { AppMode.entries.size })
    var showModeBar by remember { mutableStateOf(true) }
    var interactionNonce by remember { mutableIntStateOf(0) }
    var showColorSheet by remember { mutableStateOf(false) }
    var showSettingsSheet by remember { mutableStateOf(false) }

    LaunchedEffect(interactionNonce, pagerState.currentPage) {
        showModeBar = true
        delay(2800L)
        showModeBar = false
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(settings.backgroundColorArgb))
            .pointerInput(Unit) {
                detectTapGestures(
                    onTap = { interactionNonce++ },
                    onLongPress = { showSettingsSheet = true }
                )
            }
    ) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize()
        ) { page ->
            when (AppMode.entries[page]) {
                AppMode.CLOCK -> ClockScreen(
                    hourText = hourText,
                    minuteText = minuteText,
                    secondText = secondText,
                    amPmText = amPmText,
                    settings = settings,
                    isLandscape = isLandscape
                )
                AppMode.POMODORO -> PomodoroScreen(
                    remainingSeconds = pomoRemainingSeconds,
                    phase = pomoPhase,
                    isRunning = pomoRunning,
                    settings = settings,
                    isLandscape = isLandscape,
                    onOpenSettings = { showSettingsSheet = true },
                    onReset = {
                        pomoRunning = false
                        pomoPhase = PomodoroPhase.FOCUS
                        pomoRemainingSeconds = settings.pomodoroFocusMinutes * 60
                    },
                    onTogglePlayPause = {
                        if (pomoRemainingSeconds <= 0) {
                            pomoRemainingSeconds = settings.pomodoroFocusMinutes * 60
                        }
                        pomoRunning = !pomoRunning
                    }
                )
                AppMode.STOPWATCH -> StopwatchScreen(
                    elapsedMillis = swDisplayMs,
                    isRunning = swRunning,
                    settings = settings,
                    isLandscape = isLandscape,
                    onOpenSettings = { showSettingsSheet = true },
                    onReset = {
                        swRunning = false
                        swAccumulatedMs = 0L
                        swDisplayMs = 0L
                    },
                    onTogglePlayPause = {
                        if (swRunning) {
                            swAccumulatedMs += SystemClock.elapsedRealtime() - swStartElapsedMs
                            swDisplayMs = swAccumulatedMs
                            swRunning = false
                        } else {
                            swStartElapsedMs = SystemClock.elapsedRealtime()
                            swRunning = true
                        }
                    }
                )
            }
        }

        // Top-left floating color picker pill matching the reference screenshots
        FloatingColorPickerPill(
            visible = settings.showFloatingColorButton,
            onClick = { showColorSheet = true },
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(top = if (isLandscape) 20.dp else 96.dp)
        )

        // Auto-hiding mode switcher pill (swipe left/right or tap pill)
        ModeNavigationBar(
            visible = showModeBar,
            currentModeIndex = pagerState.currentPage,
            onSelectMode = { target ->
                interactionNonce++
                scope.launch {
                    pagerState.animateScrollToPage(target)
                }
            },
            modifier = Modifier
                .align(if (isLandscape) Alignment.BottomCenter else Alignment.TopCenter)
                .padding(
                    top = if (isLandscape) 0.dp else 10.dp,
                    bottom = if (isLandscape) 10.dp else 0.dp
                )
        )

        if (showColorSheet) {
            ColorThemeSheet(
                settings = settings,
                onUpdateSettings = ::updateSettings,
                onDismiss = { showColorSheet = false }
            )
        }

        if (showSettingsSheet) {
            SettingsSheet(
                settings = settings,
                onUpdateSettings = ::updateSettings,
                onDismiss = { showSettingsSheet = false }
            )
        }
    }
}
