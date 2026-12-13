package com.flipclock.app.model

import android.content.Context
import android.content.SharedPreferences

enum class AppMode(val label: String) {
    CLOCK("CLOCK"),
    POMODORO("POMODORO"),
    STOPWATCH("STOPWATCH")
}

enum class OrientationMode(val label: String) {
    AUTO("Auto Rotate"),
    PORTRAIT("Lock Portrait"),
    LANDSCAPE("Lock Landscape")
}

enum class PomodoroPhase(val label: String) {
    FOCUS("FOCUS"),
    BREAK("BREAK")
}

data class ClockSettings(
    val digitColorArgb: Long = 0xFFEBEBEB,
    val backgroundColorArgb: Long = 0xFF000000,
    val showCardBacking: Boolean = false,
    val flipAnimationEnabled: Boolean = true,
    val is24Hour: Boolean = false,
    val showSeconds: Boolean = true,
    val leadingZeroHour: Boolean = false,
    val pomodoroFocusMinutes: Int = 25,
    val pomodoroBreakMinutes: Int = 5,
    val soundAlertEnabled: Boolean = true,
    val vibrationAlertEnabled: Boolean = true,
    val keepScreenOn: Boolean = true,
    val immersiveFullscreen: Boolean = true,
    val orientationMode: OrientationMode = OrientationMode.AUTO,
    val showFloatingColorButton: Boolean = true
)

class SettingsRepository(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("flip_clock_prefs", Context.MODE_PRIVATE)

    fun load(): ClockSettings {
        val orientationName = prefs.getString("orientation_mode", OrientationMode.AUTO.name)
        val orientation = runCatching {
            OrientationMode.valueOf(orientationName ?: OrientationMode.AUTO.name)
        }.getOrDefault(OrientationMode.AUTO)

        return ClockSettings(
            digitColorArgb = prefs.getLong("digit_color", 0xFFEBEBEB),
            backgroundColorArgb = prefs.getLong("bg_color", 0xFF000000),
            showCardBacking = prefs.getBoolean("show_card_backing", false),
            flipAnimationEnabled = prefs.getBoolean("flip_animation", true),
            is24Hour = prefs.getBoolean("is_24_hour", false),
            showSeconds = prefs.getBoolean("show_seconds", true),
            leadingZeroHour = prefs.getBoolean("leading_zero_hour", false),
            pomodoroFocusMinutes = prefs.getInt("pomo_focus_min", 25).coerceIn(1, 120),
            pomodoroBreakMinutes = prefs.getInt("pomo_break_min", 5).coerceIn(1, 60),
            soundAlertEnabled = prefs.getBoolean("sound_alert", true),
            vibrationAlertEnabled = prefs.getBoolean("vibration_alert", true),
            keepScreenOn = prefs.getBoolean("keep_screen_on", true),
            immersiveFullscreen = prefs.getBoolean("immersive_fullscreen", true),
            orientationMode = orientation,
            showFloatingColorButton = prefs.getBoolean("show_floating_color", true)
        )
    }

    fun save(settings: ClockSettings) {
        prefs.edit()
            .putLong("digit_color", settings.digitColorArgb)
            .putLong("bg_color", settings.backgroundColorArgb)
            .putBoolean("show_card_backing", settings.showCardBacking)
            .putBoolean("flip_animation", settings.flipAnimationEnabled)
            .putBoolean("is_24_hour", settings.is24Hour)
            .putBoolean("show_seconds", settings.showSeconds)
            .putBoolean("leading_zero_hour", settings.leadingZeroHour)
            .putInt("pomo_focus_min", settings.pomodoroFocusMinutes)
            .putInt("pomo_break_min", settings.pomodoroBreakMinutes)
            .putBoolean("sound_alert", settings.soundAlertEnabled)
            .putBoolean("vibration_alert", settings.vibrationAlertEnabled)
            .putBoolean("keep_screen_on", settings.keepScreenOn)
            .putBoolean("immersive_fullscreen", settings.immersiveFullscreen)
            .putString("orientation_mode", settings.orientationMode.name)
            .putBoolean("show_floating_color", settings.showFloatingColorButton)
            .apply()
    }
}
