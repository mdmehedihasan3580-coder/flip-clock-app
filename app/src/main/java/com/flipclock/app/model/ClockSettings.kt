package com.flipclock.app.model

import android.content.Context
import android.content.SharedPreferences

enum class AppMode(val label: String) {
    POMODORO("POMODORO"),
    CLOCK("CLOCK"),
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

enum class AlarmSound(val label: String) {
    CLASSIC_CHIME("Classic"),
    SOFT_BELL("Soft Bell"),
    WARM_HARP("Warm Harp"),
    MUSIC_BOX("Music Box"),
    CALM_GONG("Calm Bell")
}

enum class AmbientSound(val label: String) {
    SOFT_RAIN("Soft Rain"),
    FIREPLACE("Fireplace"),
    NIGHT_CRICKETS("Night Crickets")
}

enum class FlipSound(val label: String) {
    CLASSIC_LEAF("Classic Leaf"),
    SOFT_TAP("Soft Tap"),
    WOODEN_TICK("Wooden Tick"),
    PAPER_BRUSH("Paper Brush")
}

enum class FlipMotionMode(val label: String, val subtitle: String) {
    OFF("Off", "Instant digit change"),
    DIGIT("Digit", "Only the number flips"),
    CARD("Card", "Full top plate flips like a real clock")
}

enum class ClockFont(val label: String) {
    CLASSIC_ITALIC("Flip Italic"),
    SWISS_TALL("Swiss Tall"),
    MODERN_GEOMETRIC("Modern Sans"),
    NEO_GROTESK("Neo Grotesk"),
    STUDIO_MONO("Studio Mono"),
    EDITORIAL_SERIF("Editorial")
}

enum class FlipCardStyle(
    val label: String,
    val subtitle: String,
    val isPairedCard: Boolean
) {
    CLASSIC_PAIRED("Classic Paired", "Unified OLED pair", true),
    CLASSIC_SPLIT("Classic Split", "Obsidian & steel hinges", false),
    NORDIC_PAIRED("Nordic Paired", "Warm ivory paired", true),
    NORDIC_SPLIT("Nordic Split", "Warm ivory split", false),
    RETRO_PAIRED("Retro Paired", "Cream & brass paired", true),
    RETRO_SPLIT("Retro Split", "Cream & brass split", false),
    NEON_PAIRED("Neon Paired", "Electric cyan paired", true),
    NEON_SPLIT("Neon Split", "Electric cyan split", false),
    PINE_PAIRED("Pine Paired", "Botanical sage paired", true),
    PINE_SPLIT("Pine Split", "Botanical sage split", false)
}

enum class ClockTheme(
    val label: String,
    val subtitle: String,
    val isPairedCard: Boolean,
    val defaultDigitColorArgb: Long,
    val defaultBackgroundColorArgb: Long,
    val defaultCardBacking: Boolean,
    val defaultFont: ClockFont
) {
    CLASSIC_PAIRED(
        label = "Classic Paired",
        subtitle = "Pure black OLED",
        isPairedCard = true,
        defaultDigitColorArgb = 0xFFDCDCDC,
        defaultBackgroundColorArgb = 0xFF000000,
        defaultCardBacking = true,
        defaultFont = ClockFont.SWISS_TALL
    ),
    CLASSIC_DARK(
        label = "Classic Dark",
        subtitle = "Matte obsidian",
        isPairedCard = false,
        defaultDigitColorArgb = 0xFFF2F2F5,
        defaultBackgroundColorArgb = 0xFF121214,
        defaultCardBacking = true,
        defaultFont = ClockFont.SWISS_TALL
    ),
    MINIMALIST_LIGHT(
        label = "Minimalist Light",
        subtitle = "Nordic paper",
        isPairedCard = false,
        defaultDigitColorArgb = 0xFF252524,
        defaultBackgroundColorArgb = 0xFFF7F5F0,
        defaultCardBacking = true,
        defaultFont = ClockFont.SWISS_TALL
    ),
    RETRO_VINTAGE(
        label = "Retro Vintage",
        subtitle = "Brass & walnut",
        isPairedCard = false,
        defaultDigitColorArgb = 0xFF3A2416,
        defaultBackgroundColorArgb = 0xFF2B1B12,
        defaultCardBacking = true,
        defaultFont = ClockFont.SWISS_TALL
    ),
    CYBERPUNK_NEON(
        label = "Cyberpunk Neon",
        subtitle = "Electric cyan",
        isPairedCard = false,
        defaultDigitColorArgb = 0xFF68EEFF,
        defaultBackgroundColorArgb = 0xFF0B0D19,
        defaultCardBacking = true,
        defaultFont = ClockFont.MODERN_GEOMETRIC
    ),
    FOREST_BOTANICAL(
        label = "Forest Botanical",
        subtitle = "Botanical sage",
        isPairedCard = false,
        defaultDigitColorArgb = 0xFFEDE7D5,
        defaultBackgroundColorArgb = 0xFF9EB099,
        defaultCardBacking = true,
        defaultFont = ClockFont.SWISS_TALL
    )
}

data class ClockThemeAtmosphere(
    val isLightCanvas: Boolean,
    val canvasTopArgb: Long,
    val canvasMidArgb: Long,
    val canvasBottomArgb: Long,
    val isRadialCanvas: Boolean,
    val metaTextArgb: Long,
    val titleTextArgb: Long,
    val subtitleTextArgb: Long,
    val accentArgb: Long,
    val splitSeamArgb: Long,
    val navBgArgb: Long,
    val navBorderArgb: Long,
    val navActiveBgArgb: Long,
    val navActiveTextArgb: Long,
    val navInactiveTextArgb: Long,
    val settingsBtnBgArgb: Long,
    val settingsBtnColorArgb: Long,
    val actionBtnBgArgb: Long,
    val actionBtnIconArgb: Long,
    val showCenterGlow: Boolean,
    val centerGlowArgb: Long,
    val isWoodGrain: Boolean,
    val colonDotTopArgb: Long,
    val colonDotBottomArgb: Long,
    val colonDotBorderArgb: Long,
    val colonDotGlowArgb: Long
)

fun resolveClockThemeAtmosphere(
    theme: ClockTheme,
    backgroundColorArgb: Long
): ClockThemeAtmosphere {
    val hasCustomBg = (backgroundColorArgb and 0x00FFFFFFL) != (theme.defaultBackgroundColorArgb and 0x00FFFFFFL)
    return when (theme) {
        ClockTheme.CLASSIC_DARK -> ClockThemeAtmosphere(
            isLightCanvas = false,
            canvasTopArgb = if (hasCustomBg) backgroundColorArgb else 0xFF1E1F24,
            canvasMidArgb = if (hasCustomBg) backgroundColorArgb else 0xFF121214,
            canvasBottomArgb = if (hasCustomBg) backgroundColorArgb else 0xFF0A0A0C,
            isRadialCanvas = !hasCustomBg,
            metaTextArgb = 0xFFE5E5EA,
            titleTextArgb = 0xFF8E919A,
            subtitleTextArgb = 0xFF6D7078,
            accentArgb = 0xFFFF9F0A,
            splitSeamArgb = if (hasCustomBg) backgroundColorArgb else 0xFF0D0E10,
            navBgArgb = 0xE01A1B1F,
            navBorderArgb = 0x1AFFFFFF,
            navActiveBgArgb = 0xFF34363D,
            navActiveTextArgb = 0xFFFFFFFF,
            navInactiveTextArgb = 0xFF8E919A,
            settingsBtnBgArgb = 0xC72E3038,
            settingsBtnColorArgb = 0xFFC2C5CE,
            actionBtnBgArgb = 0xFFF2F2F5,
            actionBtnIconArgb = 0xFF121214,
            showCenterGlow = false,
            centerGlowArgb = 0x00000000,
            isWoodGrain = false,
            colonDotTopArgb = 0xFFE2E4EC,
            colonDotBottomArgb = 0xFF787D8A,
            colonDotBorderArgb = 0x38FFFFFF,
            colonDotGlowArgb = 0x00000000
        )
        ClockTheme.MINIMALIST_LIGHT -> ClockThemeAtmosphere(
            isLightCanvas = !hasCustomBg,
            canvasTopArgb = if (hasCustomBg) backgroundColorArgb else 0xFFFBF9F4,
            canvasMidArgb = if (hasCustomBg) backgroundColorArgb else 0xFFF5F2EB,
            canvasBottomArgb = if (hasCustomBg) backgroundColorArgb else 0xFFEAE6DC,
            isRadialCanvas = false,
            metaTextArgb = if (hasCustomBg) 0xFFE5E5EA else 0xFF2E2D2A,
            titleTextArgb = if (hasCustomBg) 0xFF9A9A9A else 0xFF58554E,
            subtitleTextArgb = if (hasCustomBg) 0xFF787878 else 0xFF7D796F,
            accentArgb = 0xFFC26D45,
            splitSeamArgb = if (hasCustomBg) backgroundColorArgb else 0xFFDDD9CE,
            navBgArgb = 0xE6FFFDF8,
            navBorderArgb = 0x1F252524,
            navActiveBgArgb = 0xFF252524,
            navActiveTextArgb = 0xFFF7F5F0,
            navInactiveTextArgb = 0xFF767268,
            settingsBtnBgArgb = 0x3D252524,
            settingsBtnColorArgb = 0xFF2E2D2A,
            actionBtnBgArgb = 0xFF252524,
            actionBtnIconArgb = 0xFFF7F5F0,
            showCenterGlow = false,
            centerGlowArgb = 0x00000000,
            isWoodGrain = false,
            colonDotTopArgb = if (hasCustomBg) 0xFFDCDCE0 else 0xFF5A5851,
            colonDotBottomArgb = if (hasCustomBg) 0xFF7E8088 else 0xFF262522,
            colonDotBorderArgb = if (hasCustomBg) 0x33FFFFFF else 0x2E252524,
            colonDotGlowArgb = 0x00000000
        )
        ClockTheme.RETRO_VINTAGE -> ClockThemeAtmosphere(
            isLightCanvas = false,
            canvasTopArgb = if (hasCustomBg) backgroundColorArgb else 0xFF3D2618,
            canvasMidArgb = if (hasCustomBg) backgroundColorArgb else 0xFF2B1B12,
            canvasBottomArgb = if (hasCustomBg) backgroundColorArgb else 0xFF190E08,
            isRadialCanvas = !hasCustomBg,
            metaTextArgb = 0xFFEFE3CE,
            titleTextArgb = 0xFFD6B88D,
            subtitleTextArgb = 0xFFB59467,
            accentArgb = 0xFFD69F4C,
            splitSeamArgb = if (hasCustomBg) backgroundColorArgb else 0xFF3B281B,
            navBgArgb = 0xE626170E,
            navBorderArgb = 0x40D69F4C,
            navActiveBgArgb = 0xFFC89246,
            navActiveTextArgb = 0xFF1F120A,
            navInactiveTextArgb = 0xFFC9B190,
            settingsBtnBgArgb = 0x5CD69F4C,
            settingsBtnColorArgb = 0xFFF0D5A8,
            actionBtnBgArgb = 0xFFF2EAD6,
            actionBtnIconArgb = 0xFF2B1B12,
            showCenterGlow = true,
            centerGlowArgb = 0x28D69F4C,
            isWoodGrain = !hasCustomBg,
            colonDotTopArgb = 0xFFF0CA82,
            colonDotBottomArgb = 0xFF93621E,
            colonDotBorderArgb = 0x59F0CA82,
            colonDotGlowArgb = 0x44D69F4C
        )
        ClockTheme.CYBERPUNK_NEON -> ClockThemeAtmosphere(
            isLightCanvas = false,
            canvasTopArgb = if (hasCustomBg) backgroundColorArgb else 0xFF161838,
            canvasMidArgb = if (hasCustomBg) backgroundColorArgb else 0xFF0B0D19,
            canvasBottomArgb = if (hasCustomBg) backgroundColorArgb else 0xFF05060D,
            isRadialCanvas = !hasCustomBg,
            metaTextArgb = 0xFF8AEFFF,
            titleTextArgb = 0xFF67C6FF,
            subtitleTextArgb = 0xFF7C74E8,
            accentArgb = 0xFF38E8FF,
            splitSeamArgb = if (hasCustomBg) backgroundColorArgb else 0xFF0B1024,
            navBgArgb = 0xE00D122A,
            navBorderArgb = 0x4238E8FF,
            navActiveBgArgb = 0xFF1D3E78,
            navActiveTextArgb = 0xFF68EEFF,
            navInactiveTextArgb = 0xFF7589B8,
            settingsBtnBgArgb = 0x4D38E8FF,
            settingsBtnColorArgb = 0xFF9BF4FF,
            actionBtnBgArgb = 0xFF5CE7FF,
            actionBtnIconArgb = 0xFF070B18,
            showCenterGlow = true,
            centerGlowArgb = 0x3838E8FF,
            isWoodGrain = false,
            colonDotTopArgb = 0xFFA6F7FF,
            colonDotBottomArgb = 0xFF2BE0FF,
            colonDotBorderArgb = 0xAD8CF6FF,
            colonDotGlowArgb = 0x8838E8FF
        )
        ClockTheme.FOREST_BOTANICAL -> ClockThemeAtmosphere(
            isLightCanvas = !hasCustomBg,
            canvasTopArgb = if (hasCustomBg) backgroundColorArgb else 0xFFAEBFAA,
            canvasMidArgb = if (hasCustomBg) backgroundColorArgb else 0xFF9EB099,
            canvasBottomArgb = if (hasCustomBg) backgroundColorArgb else 0xFF879982,
            isRadialCanvas = false,
            metaTextArgb = if (hasCustomBg) 0xFFEDE7D5 else 0xFF1F2C21,
            titleTextArgb = if (hasCustomBg) 0xFFA8BAA7 else 0xFF28382B,
            subtitleTextArgb = if (hasCustomBg) 0xFF849683 else 0xFF3B4E3E,
            accentArgb = 0xFF2E3D30,
            splitSeamArgb = if (hasCustomBg) backgroundColorArgb else 0xFF1E2A20,
            navBgArgb = 0xE02E3D30,
            navBorderArgb = 0x2EEDE7D5,
            navActiveBgArgb = 0xFFEDE7D5,
            navActiveTextArgb = 0xFF222E24,
            navInactiveTextArgb = 0xFFBCC8B8,
            settingsBtnBgArgb = 0x5C2E3D30,
            settingsBtnColorArgb = 0xFF1A251B,
            actionBtnBgArgb = 0xFF2E3D30,
            actionBtnIconArgb = 0xFFEDE7D5,
            showCenterGlow = false,
            centerGlowArgb = 0x00000000,
            isWoodGrain = false,
            colonDotTopArgb = 0xFFDEC189,
            colonDotBottomArgb = 0xFF846838,
            colonDotBorderArgb = 0x4D362A14,
            colonDotGlowArgb = 0x00000000
        )
        ClockTheme.CLASSIC_PAIRED -> ClockThemeAtmosphere(
            isLightCanvas = false,
            canvasTopArgb = backgroundColorArgb,
            canvasMidArgb = backgroundColorArgb,
            canvasBottomArgb = backgroundColorArgb,
            isRadialCanvas = false,
            metaTextArgb = 0xFFDCDCDC,
            titleTextArgb = 0xFF8A8A8A,
            subtitleTextArgb = 0xFF707070,
            accentArgb = 0xFF00ACC1,
            splitSeamArgb = backgroundColorArgb,
            navBgArgb = 0xCC161616,
            navBorderArgb = 0xFF2B2B2B,
            navActiveBgArgb = 0xFF2E2E2E,
            navActiveTextArgb = 0xFFFFFFFF,
            navInactiveTextArgb = 0xFF888888,
            settingsBtnBgArgb = 0xB33A3C42,
            settingsBtnColorArgb = 0xFFB5B8C2,
            actionBtnBgArgb = 0xFFF2F2F2,
            actionBtnIconArgb = 0xFF121212,
            showCenterGlow = false,
            centerGlowArgb = 0x00000000,
            isWoodGrain = false,
            colonDotTopArgb = 0xFFAEAEB4,
            colonDotBottomArgb = 0xFF5A5A60,
            colonDotBorderArgb = 0x29FFFFFF,
            colonDotGlowArgb = 0x00000000
        )
    }
}

const val AUTHOR_NAME = "MD Mehadi Hassan"
const val PORTFOLIO_URL = "https://the-mehedihasan.vercel.app/"
const val GITHUB_PROFILE_URL = "https://github.com/mdmehedihasan3580-coder"
const val SOFTWARE_HUB_URL = "https://software-release-panel.vercel.app/"

fun resolveEffectiveCardStyle(
    theme: ClockTheme,
    cardStyle: FlipCardStyle?
): FlipCardStyle {
    if (cardStyle != null) return cardStyle
    return when (theme) {
        ClockTheme.CLASSIC_PAIRED -> FlipCardStyle.CLASSIC_PAIRED
        ClockTheme.CLASSIC_DARK -> FlipCardStyle.CLASSIC_SPLIT
        ClockTheme.MINIMALIST_LIGHT -> FlipCardStyle.NORDIC_SPLIT
        ClockTheme.RETRO_VINTAGE -> FlipCardStyle.RETRO_SPLIT
        ClockTheme.CYBERPUNK_NEON -> FlipCardStyle.NEON_SPLIT
        ClockTheme.FOREST_BOTANICAL -> FlipCardStyle.PINE_SPLIT
    }
}

data class ClockSettings(
    val clockTheme: ClockTheme = ClockTheme.CLASSIC_PAIRED,
    val cardStyle: FlipCardStyle? = null,
    val digitFont: ClockFont = ClockFont.SWISS_TALL,
    val digitColorArgb: Long = 0xFFDCDCDC,
    val backgroundColorArgb: Long = 0xFF000000,
    val showCardBacking: Boolean = true,
    val flipAnimationEnabled: Boolean = true,
    val flipMotionMode: FlipMotionMode = FlipMotionMode.CARD,
    val flipSoundEnabled: Boolean = false,
    val flipSound: FlipSound = FlipSound.CLASSIC_LEAF,
    val ambientFocusSoundEnabled: Boolean = false,
    val ambientSound: AmbientSound = AmbientSound.SOFT_RAIN,
    val hourlyChimeEnabled: Boolean = false,
    val is24Hour: Boolean = false,
    val showSeconds: Boolean = true,
    val showDate: Boolean = true,
    val showBattery: Boolean = true,
    val leadingZeroHour: Boolean = true,
    val pomodoroFocusMinutes: Int = 25,
    val pomodoroBreakMinutes: Int = 5,
    val pomodoroBreakEnabled: Boolean = true,
    val pomodoroAutoLoop: Boolean = true,
    val soundAlertEnabled: Boolean = false,
    val alarmSound: AlarmSound = AlarmSound.CLASSIC_CHIME,
    val vibrationAlertEnabled: Boolean = true,
    val keepScreenOn: Boolean = true,
    val oledBurnInProtection: Boolean = true,
    val doubleTapPauseEnabled: Boolean = true,
    val swipeBrightnessEnabled: Boolean = true,
    val brightnessLevel: Float = 1f,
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

        val themeName = prefs.getString("clock_theme", ClockTheme.CLASSIC_PAIRED.name)
        val theme = runCatching {
            ClockTheme.valueOf(themeName ?: ClockTheme.CLASSIC_PAIRED.name)
        }.getOrDefault(ClockTheme.CLASSIC_PAIRED)

        val cardStyleName = prefs.getString("card_style", null)
        val cardStyle = when (cardStyleName) {
            null, "" -> null
            "SPLIT_OBSIDIAN" -> FlipCardStyle.CLASSIC_SPLIT
            "RETRO_IVORY" -> FlipCardStyle.RETRO_SPLIT
            "NEON_GLASS" -> FlipCardStyle.NEON_SPLIT
            "PINE_MATTE" -> FlipCardStyle.PINE_SPLIT
            else -> runCatching { FlipCardStyle.valueOf(cardStyleName) }.getOrNull()
        }

        val fontName = prefs.getString("digit_font", theme.defaultFont.name)
        val font = runCatching {
            ClockFont.valueOf(fontName ?: theme.defaultFont.name)
        }.getOrDefault(theme.defaultFont)

        val alarmSoundName = prefs.getString("alarm_sound", AlarmSound.CLASSIC_CHIME.name)
        val alarmSound = runCatching {
            AlarmSound.valueOf(alarmSoundName ?: AlarmSound.CLASSIC_CHIME.name)
        }.getOrDefault(AlarmSound.CLASSIC_CHIME)

        val ambientSoundName = prefs.getString("ambient_sound", AmbientSound.SOFT_RAIN.name)
        val ambientSound = runCatching {
            AmbientSound.valueOf(ambientSoundName ?: AmbientSound.SOFT_RAIN.name)
        }.getOrDefault(AmbientSound.SOFT_RAIN)

        val flipSoundName = prefs.getString("flip_sound_type", FlipSound.CLASSIC_LEAF.name)
        val flipSound = runCatching {
            FlipSound.valueOf(flipSoundName ?: FlipSound.CLASSIC_LEAF.name)
        }.getOrDefault(FlipSound.CLASSIC_LEAF)

        val flipMotionName = prefs.getString("flip_motion_mode", null)
        val legacyFlipEnabled = prefs.getBoolean("flip_animation", true)
        val flipMotionMode = when {
            !flipMotionName.isNullOrBlank() -> runCatching {
                FlipMotionMode.valueOf(flipMotionName)
            }.getOrDefault(FlipMotionMode.CARD)
            !legacyFlipEnabled -> FlipMotionMode.OFF
            else -> FlipMotionMode.CARD
        }

        return ClockSettings(
            clockTheme = theme,
            cardStyle = cardStyle,
            digitFont = font,
            digitColorArgb = prefs.getLong("digit_color", theme.defaultDigitColorArgb),
            backgroundColorArgb = prefs.getLong("bg_color", theme.defaultBackgroundColorArgb),
            showCardBacking = prefs.getBoolean("show_card_backing", theme.defaultCardBacking),
            flipAnimationEnabled = flipMotionMode != FlipMotionMode.OFF,
            flipMotionMode = flipMotionMode,
            flipSoundEnabled = prefs.getBoolean("flip_sound", false),
            flipSound = flipSound,
            ambientFocusSoundEnabled = prefs.getBoolean("ambient_focus_sound", false),
            ambientSound = ambientSound,
            hourlyChimeEnabled = prefs.getBoolean("hourly_chime", false),
            is24Hour = prefs.getBoolean("is_24_hour", false),
            showSeconds = prefs.getBoolean("show_seconds", true),
            showDate = prefs.getBoolean("show_date", true),
            showBattery = prefs.getBoolean("show_battery", true),
            leadingZeroHour = prefs.getBoolean("leading_zero_hour", true),
            pomodoroFocusMinutes = prefs.getInt("pomo_focus_min", 25).coerceIn(1, 120),
            pomodoroBreakMinutes = prefs.getInt("pomo_break_min", 5).coerceIn(1, 60),
            pomodoroBreakEnabled = prefs.getBoolean("pomo_break_enabled", true),
            pomodoroAutoLoop = prefs.getBoolean("pomo_auto_loop", true),
            soundAlertEnabled = prefs.getBoolean("sound_alert", false),
            alarmSound = alarmSound,
            vibrationAlertEnabled = prefs.getBoolean("vibration_alert", true),
            keepScreenOn = prefs.getBoolean("keep_screen_on", true),
            oledBurnInProtection = prefs.getBoolean("oled_burn_in", true),
            doubleTapPauseEnabled = prefs.getBoolean("double_tap_pause", true),
            swipeBrightnessEnabled = prefs.getBoolean("swipe_brightness", true),
            brightnessLevel = prefs.getFloat("brightness_level", 1f).coerceIn(0.05f, 1f),
            immersiveFullscreen = prefs.getBoolean("immersive_fullscreen", true),
            orientationMode = orientation,
            showFloatingColorButton = prefs.getBoolean("show_floating_color", true)
        )
    }

    fun save(settings: ClockSettings) {
        prefs.edit()
            .putString("clock_theme", settings.clockTheme.name)
            .putString("card_style", settings.cardStyle?.name)
            .putString("digit_font", settings.digitFont.name)
            .putLong("digit_color", settings.digitColorArgb)
            .putLong("bg_color", settings.backgroundColorArgb)
            .putBoolean("show_card_backing", settings.showCardBacking)
            .putBoolean("flip_animation", settings.flipMotionMode != FlipMotionMode.OFF)
            .putString("flip_motion_mode", settings.flipMotionMode.name)
            .putBoolean("flip_sound", settings.flipSoundEnabled)
            .putString("flip_sound_type", settings.flipSound.name)
            .putBoolean("ambient_focus_sound", settings.ambientFocusSoundEnabled)
            .putString("ambient_sound", settings.ambientSound.name)
            .putBoolean("hourly_chime", settings.hourlyChimeEnabled)
            .putBoolean("is_24_hour", settings.is24Hour)
            .putBoolean("show_seconds", settings.showSeconds)
            .putBoolean("show_date", settings.showDate)
            .putBoolean("show_battery", settings.showBattery)
            .putBoolean("leading_zero_hour", settings.leadingZeroHour)
            .putInt("pomo_focus_min", settings.pomodoroFocusMinutes)
            .putInt("pomo_break_min", settings.pomodoroBreakMinutes)
            .putBoolean("pomo_break_enabled", settings.pomodoroBreakEnabled)
            .putBoolean("pomo_auto_loop", settings.pomodoroAutoLoop)
            .putBoolean("sound_alert", settings.soundAlertEnabled)
            .putString("alarm_sound", settings.alarmSound.name)
            .putBoolean("vibration_alert", settings.vibrationAlertEnabled)
            .putBoolean("keep_screen_on", settings.keepScreenOn)
            .putBoolean("oled_burn_in", settings.oledBurnInProtection)
            .putBoolean("double_tap_pause", settings.doubleTapPauseEnabled)
            .putBoolean("swipe_brightness", settings.swipeBrightnessEnabled)
            .putFloat("brightness_level", settings.brightnessLevel)
            .putBoolean("immersive_fullscreen", settings.immersiveFullscreen)
            .putString("orientation_mode", settings.orientationMode.name)
            .putBoolean("show_floating_color", settings.showFloatingColorButton)
            .apply()
    }
}
