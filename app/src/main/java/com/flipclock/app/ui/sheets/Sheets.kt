package com.flipclock.app.ui.sheets

import android.content.pm.PackageManager
import android.os.Build
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.ArrowOutward
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BrightnessMedium
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.ScreenRotation
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.StayCurrentLandscape
import androidx.compose.material.icons.rounded.StayCurrentPortrait
import androidx.compose.material.icons.rounded.Tag
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.flipclock.app.R
import com.flipclock.app.model.AUTHOR_NAME
import com.flipclock.app.model.AlarmSound
import com.flipclock.app.model.AmbientSound
import com.flipclock.app.model.ClockFont
import com.flipclock.app.model.ClockSettings
import com.flipclock.app.model.ClockTheme
import com.flipclock.app.model.FlipCardStyle
import com.flipclock.app.model.FlipMotionMode
import com.flipclock.app.model.FlipSound
import com.flipclock.app.model.GITHUB_PROFILE_URL
import com.flipclock.app.model.OrientationMode
import com.flipclock.app.model.PORTFOLIO_URL
import com.flipclock.app.model.SOFTWARE_HUB_URL
import com.flipclock.app.model.resolveClockThemeAtmosphere
import com.flipclock.app.model.resolveEffectiveCardStyle
import com.flipclock.app.ui.components.FlipColonDots
import com.flipclock.app.ui.components.FlipDigitPair
import com.flipclock.app.ui.components.resolveClockFontSpec
import com.flipclock.app.util.AlertHelper
import com.flipclock.app.widget.FlipClockWidgetProvider
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt
import kotlinx.coroutines.launch

private val DigitColorPresets = listOf(
    "Classic" to 0xFFDCDCDC,
    "Pure White" to 0xFFFFFFFF,
    "Cyan" to 0xFF38E8FF,
    "Amber" to 0xFFFFB300,
    "Mint" to 0xFF00E676,
    "Coral" to 0xFFFF5252,
    "Ink" to 0xFF1A1917
)

private val BackgroundPresets = listOf(
    "OLED" to 0xFF000000,
    "Charcoal" to 0xFF0D0F14,
    "Midnight" to 0xFF081018
)

private val FocusPresets = listOf(15, 25, 45, 60)
private val BreakPresets = listOf(5, 10, 15)

@Composable
private fun ApplePopupDialog(
    title: String,
    subtitle: String? = null,
    onDismiss: () -> Unit,
    headerExtra: @Composable (() -> Unit)? = null,
    scrollableBody: Boolean = true,
    content: @Composable ColumnScope.() -> Unit
) {
    var entered by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { entered = true }
    val scale by animateFloatAsState(
        targetValue = if (entered) 1f else 0.94f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "popupScale"
    )

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .widthIn(max = 430.dp)
                .then(
                    if (scrollableBody) {
                        Modifier.heightIn(max = 640.dp)
                    } else {
                        Modifier
                            .fillMaxHeight(0.82f)
                            .heightIn(max = 640.dp)
                    }
                )
                .scale(scale)
                .clip(RoundedCornerShape(28.dp))
                .background(Color(0xFF161618))
                .border(1.dp, Color(0x1FFFFFFF), RoundedCornerShape(28.dp))
        ) {
            Column(
                modifier = if (scrollableBody) Modifier.fillMaxWidth() else Modifier.fillMaxSize()
            ) {
                // Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 20.dp, end = 16.dp, top = 18.dp, bottom = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = title,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        if (subtitle != null) {
                            Text(
                                text = subtitle,
                                fontSize = 12.sp,
                                color = Color(0xFF8E8E93)
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF262629))
                            .clickable(onClick = onDismiss),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close",
                            tint = Color(0xFFAFAFB4),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                if (headerExtra != null) {
                    Box(modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp)) {
                        headerExtra()
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }

                HorizontalDivider(color = Color(0x14FFFFFF))

                if (scrollableBody) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 20.dp, vertical = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        content = content
                    )
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        content = content
                    )
                }
            }
        }
    }
}

@Composable
fun TimerSettingsSheet(
    settings: ClockSettings,
    onUpdateSettings: (ClockSettings) -> Unit,
    onDismiss: () -> Unit
) {
    ApplePopupDialog(
        title = "Time Settings",
        subtitle = "Pomodoro timer",
        onDismiss = onDismiss
    ) {
        // Focus Duration Card
        InsetGroupCard {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Focus Session", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                    Text(
                        "${settings.pomodoroFocusMinutes} min",
                        color = Color(0xFF00ACC1),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FocusPresets.forEach { preset ->
                        val active = settings.pomodoroFocusMinutes == preset
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (active) Color(0xFF00ACC1) else Color(0xFF28282C))
                                .border(
                                    width = 1.dp,
                                    color = if (active) Color.Transparent else Color(0x10FFFFFF),
                                    shape = RoundedCornerShape(10.dp)
                                )
                                .clickable { onUpdateSettings(settings.copy(pomodoroFocusMinutes = preset)) }
                                .padding(vertical = 7.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${preset}m",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (active) Color.Black else Color(0xFFD1D1D6)
                            )
                        }
                    }
                }

                Slider(
                    value = settings.pomodoroFocusMinutes.toFloat(),
                    onValueChange = {
                        onUpdateSettings(settings.copy(pomodoroFocusMinutes = it.roundToInt().coerceIn(1, 90)))
                    },
                    valueRange = 1f..90f,
                    colors = SliderDefaults.colors(
                        thumbColor = Color(0xFF00ACC1),
                        activeTrackColor = Color(0xFF00ACC1),
                        inactiveTrackColor = Color(0xFF323236)
                    )
                )

                HorizontalDivider(color = Color(0x14FFFFFF))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "Include Break",
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = if (settings.pomodoroBreakEnabled) {
                                "Rest period after focus"
                            } else {
                                "Continuous focus sessions"
                            },
                            color = Color(0xFF98989E),
                            fontSize = 11.sp
                        )
                    }
                    Switch(
                        checked = settings.pomodoroBreakEnabled,
                        onCheckedChange = {
                            onUpdateSettings(settings.copy(pomodoroBreakEnabled = it))
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = Color(0xFF00ACC1),
                            uncheckedThumbColor = Color(0xFFAEAEB2),
                            uncheckedTrackColor = Color(0xFF3A3A3E)
                        )
                    )
                }

                if (settings.pomodoroBreakEnabled) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Break Duration", color = Color(0xFFE5E5EA), fontSize = 13.sp, fontWeight = FontWeight.Medium)
                        Text(
                            "${settings.pomodoroBreakMinutes} min",
                            color = Color(0xFF00ACC1),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        BreakPresets.forEach { preset ->
                            val active = settings.pomodoroBreakMinutes == preset
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (active) Color(0xFF00ACC1) else Color(0xFF28282C))
                                    .border(
                                        width = 1.dp,
                                        color = if (active) Color.Transparent else Color(0x10FFFFFF),
                                        shape = RoundedCornerShape(10.dp)
                                    )
                                    .clickable { onUpdateSettings(settings.copy(pomodoroBreakMinutes = preset)) }
                                    .padding(vertical = 7.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "${preset}m",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (active) Color.Black else Color(0xFFD1D1D6)
                                )
                            }
                        }
                    }

                    Slider(
                        value = settings.pomodoroBreakMinutes.toFloat(),
                        onValueChange = {
                            onUpdateSettings(settings.copy(pomodoroBreakMinutes = it.roundToInt().coerceIn(1, 30)))
                        },
                        valueRange = 1f..30f,
                        colors = SliderDefaults.colors(
                            thumbColor = Color(0xFF00ACC1),
                            activeTrackColor = Color(0xFF00ACC1),
                            inactiveTrackColor = Color(0xFF323236)
                        )
                    )
                }
            }
        }

        // Cycle, Sound & Alerts Group
        SectionLabel("Cycle & Alerts")
        InsetGroupCard {
            SettingSwitchRow(
                title = "Auto-Loop Cycles",
                subtitle = "Start next session automatically",
                checked = settings.pomodoroAutoLoop,
                onCheckedChange = { onUpdateSettings(settings.copy(pomodoroAutoLoop = it)) }
            )
            InsetDivider()
            SettingSwitchRow(
                title = "Focus Ambience",
                subtitle = "Soft rain during focus",
                checked = settings.ambientFocusSoundEnabled,
                onCheckedChange = { onUpdateSettings(settings.copy(ambientFocusSoundEnabled = it)) },
                trailingExtra = {
                    TestSoundButton(
                        label = "Test",
                        onClick = { AlertHelper.previewAmbientSound(settings.ambientSound) }
                    )
                }
            )
            InsetDivider()
            SettingSwitchRow(
                title = "Completion Alarm",
                subtitle = "Chime when timer ends",
                checked = settings.soundAlertEnabled,
                onCheckedChange = { onUpdateSettings(settings.copy(soundAlertEnabled = it)) },
                trailingExtra = {
                    TestSoundButton(
                        label = "Test",
                        onClick = { AlertHelper.previewAlarmSound(settings.alarmSound) }
                    )
                }
            )
            InsetDivider()
            SettingSwitchRow(
                title = "Flip Leaf Sound",
                subtitle = "Soft click on flip",
                checked = settings.flipSoundEnabled,
                onCheckedChange = { onUpdateSettings(settings.copy(flipSoundEnabled = it)) },
                trailingExtra = {
                    TestSoundButton(
                        label = "Test",
                        onClick = { AlertHelper.previewFlipSound(settings.flipSound) }
                    )
                }
            )
            InsetDivider()
            SettingSwitchRow(
                title = "Vibration",
                subtitle = "Haptic pulse on finish",
                checked = settings.vibrationAlertEnabled,
                onCheckedChange = { onUpdateSettings(settings.copy(vibrationAlertEnabled = it)) }
            )
        }
    }
}

private enum class SoundPickerType {
    FLIP,
    AMBIENT,
    ALARM
}

@Composable
fun SettingsSheet(
    settings: ClockSettings,
    onUpdateSettings: (ClockSettings) -> Unit,
    onDismiss: () -> Unit
) {
    val tabs = listOf("Theme", "Clock", "Sound & Display", "About")
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { tabs.size })
    val scope = rememberCoroutineScope()
    var showRgbFineTune by remember { mutableStateOf(false) }
    var activeSoundPicker by remember { mutableStateOf<SoundPickerType?>(null) }
    val currentColor = Color(settings.digitColorArgb)
    val context = LocalContext.current
    val appVersion = remember(context) {
        runCatching {
            val info = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                context.packageManager.getPackageInfo(
                    context.packageName,
                    PackageManager.PackageInfoFlags.of(0)
                )
            } else {
                @Suppress("DEPRECATION")
                context.packageManager.getPackageInfo(context.packageName, 0)
            }
            info.versionName?.takeIf { it.isNotBlank() } ?: "1.0.0"
        }.getOrDefault("1.0.0")
    }

    val cardStyles = FlipCardStyle.entries
    val effectiveStyle = resolveEffectiveCardStyle(settings.clockTheme, settings.cardStyle)
    val activeStyleIdx = cardStyles.indexOf(effectiveStyle).coerceAtLeast(0)

    fun stepCardStyle(delta: Int) {
        val nextIdx = (activeStyleIdx + delta + cardStyles.size) % cardStyles.size
        onUpdateSettings(settings.copy(cardStyle = cardStyles[nextIdx]))
    }

    ApplePopupDialog(
        title = "Settings",
        onDismiss = onDismiss,
        scrollableBody = false,
        headerExtra = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF232326))
                    .padding(3.dp),
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                tabs.forEachIndexed { idx, label ->
                    val active = idx == pagerState.currentPage
                    Box(
                        modifier = Modifier
                            .weight(if (idx == 2) 1.55f else 1f)
                            .clip(RoundedCornerShape(9.dp))
                            .background(if (active) Color(0xFF3A3A3E) else Color.Transparent)
                            .clickable {
                                scope.launch {
                                    pagerState.animateScrollToPage(idx)
                                }
                            }
                            .padding(vertical = 8.dp, horizontal = 2.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            fontSize = 11.sp,
                            fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium,
                            color = if (active) Color.White else Color(0xFF8E8E93),
                            maxLines = 1
                        )
                    }
                }
            }
        }
    ) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.Top
        ) { tab ->
            if (tab == 3) {
                AboutTabContent(
                    appVersion = appVersion,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 20.dp, vertical = 16.dp)
                )
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    when (tab) {
                    0 -> {
                        val previewAtm = resolveClockThemeAtmosphere(
                            settings.clockTheme,
                            settings.backgroundColorArgb
                        )
                        var dragOffsetX by remember { mutableFloatStateOf(0f) }
                        var totalDragX by remember { mutableFloatStateOf(0f) }

                        // Card Style header + Swipeable live preview
                        SectionLabel(
                            text = "Card Style",
                            rightText = "${activeStyleIdx + 1} / ${cardStyles.size}"
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(18.dp))
                                .background(
                                    Brush.verticalGradient(
                                        listOf(
                                            Color(previewAtm.canvasTopArgb),
                                            Color(previewAtm.canvasMidArgb),
                                            Color(previewAtm.canvasBottomArgb)
                                        )
                                    )
                                )
                                .border(1.dp, Color(0x1FFFFFFF), RoundedCornerShape(18.dp))
                                .pointerInput(activeStyleIdx, settings.clockTheme) {
                                    detectHorizontalDragGestures(
                                        onDragStart = {
                                            totalDragX = 0f
                                            dragOffsetX = 0f
                                        },
                                        onHorizontalDrag = { change, dragAmount ->
                                            change.consume()
                                            totalDragX += dragAmount
                                            dragOffsetX = (totalDragX * 0.4f).coerceIn(-60f, 60f)
                                        },
                                        onDragEnd = {
                                            when {
                                                totalDragX <= -64f -> stepCardStyle(1)
                                                totalDragX >= 64f -> stepCardStyle(-1)
                                            }
                                            totalDragX = 0f
                                            dragOffsetX = 0f
                                        },
                                        onDragCancel = {
                                            totalDragX = 0f
                                            dragOffsetX = 0f
                                        }
                                    )
                                }
                                .padding(top = 16.dp, bottom = 12.dp, start = 10.dp, end = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(CircleShape)
                                        .background(Color(previewAtm.settingsBtnBgArgb))
                                        .clickable { stepCardStyle(-1) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.ChevronLeft,
                                        contentDescription = "Previous card style",
                                        tint = Color(previewAtm.metaTextArgb),
                                        modifier = Modifier.size(18.dp)
                                    )
                                }

                                Row(
                                    modifier = Modifier.offset { IntOffset(dragOffsetX.roundToInt(), 0) },
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    FlipDigitPair(
                                        value = "21",
                                        digitColor = Color(settings.digitColorArgb),
                                        backgroundColor = Color(previewAtm.splitSeamArgb),
                                        showCardBacking = settings.showCardBacking,
                                        animateFlip = false,
                                        cardWidth = 68.dp,
                                        cardHeight = 68.dp,
                                        fontSize = 48.sp,
                                        clockTheme = settings.clockTheme,
                                        cardStyle = settings.cardStyle,
                                        digitFont = settings.digitFont,
                                        splitThickness = 2.dp
                                    )
                                    FlipColonDots(
                                        atmosphere = previewAtm,
                                        cardHeight = 68.dp
                                    )
                                    FlipDigitPair(
                                        value = "29",
                                        digitColor = Color(settings.digitColorArgb),
                                        backgroundColor = Color(previewAtm.splitSeamArgb),
                                        showCardBacking = settings.showCardBacking,
                                        animateFlip = false,
                                        cardWidth = 68.dp,
                                        cardHeight = 68.dp,
                                        fontSize = 48.sp,
                                        clockTheme = settings.clockTheme,
                                        cardStyle = settings.cardStyle,
                                        digitFont = settings.digitFont,
                                        splitThickness = 2.dp
                                    )
                                }

                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(CircleShape)
                                        .background(Color(previewAtm.settingsBtnBgArgb))
                                        .clickable { stepCardStyle(1) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.ChevronRight,
                                        contentDescription = "Next card style",
                                        tint = Color(previewAtm.metaTextArgb),
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }

                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    cardStyles.forEach { style ->
                                        val isDotActive = effectiveStyle == style
                                        Box(
                                            modifier = Modifier
                                                .height(5.dp)
                                                .width(if (isDotActive) 14.dp else 5.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    when {
                                                        isDotActive -> Color(0xFF00ACC1)
                                                        previewAtm.isLightCanvas -> Color(0x47252524)
                                                        else -> Color(0x47FFFFFF)
                                                    }
                                                )
                                                .clickable {
                                                    onUpdateSettings(settings.copy(cardStyle = style))
                                                }
                                        )
                                    }
                                }
                                Text(
                                    text = effectiveStyle.label.uppercase(),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    letterSpacing = 0.8.sp,
                                    color = Color(previewAtm.metaTextArgb).copy(alpha = 0.78f)
                                )
                            }
                        }

                        // Clock Themes (3x2 visual-only grid)
                        SectionLabel("Clock Themes")
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ClockTheme.entries.chunked(3).forEach { rowThemes ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    rowThemes.forEach { theme ->
                                        val selected = settings.clockTheme == theme
                                        val themeFontSpec = resolveClockFontSpec(theme.defaultFont)
                                        val previewCardBg = when (theme) {
                                            ClockTheme.CLASSIC_PAIRED -> Color(0xFF1F1F1F)
                                            ClockTheme.CLASSIC_DARK -> Color(0xFF232428)
                                            ClockTheme.MINIMALIST_LIGHT -> Color(0xFFEDEAE2)
                                            ClockTheme.RETRO_VINTAGE -> Color(0xFFF2EAD6)
                                            ClockTheme.CYBERPUNK_NEON -> Color(0xFF111B3A)
                                            ClockTheme.FOREST_BOTANICAL -> Color(0xFF2E3D30)
                                        }
                                        val miniPx = with(LocalDensity.current) { 16.sp.toPx() }
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(56.dp)
                                                .clip(RoundedCornerShape(14.dp))
                                                .background(Color(theme.defaultBackgroundColorArgb))
                                                .border(
                                                    width = if (selected) 2.dp else 1.dp,
                                                    color = if (selected) Color(0xFF00ACC1) else Color(0x1FFFFFFF),
                                                    shape = RoundedCornerShape(14.dp)
                                                )
                                                .clickable {
                                                    onUpdateSettings(
                                                        settings.copy(
                                                            clockTheme = theme,
                                                            cardStyle = null,
                                                            digitFont = theme.defaultFont,
                                                            digitColorArgb = theme.defaultDigitColorArgb,
                                                            backgroundColorArgb = theme.defaultBackgroundColorArgb,
                                                            showCardBacking = theme.defaultCardBacking
                                                        )
                                                    )
                                                }
                                                .padding(8.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .width(48.dp)
                                                    .height(32.dp)
                                                    .clip(RoundedCornerShape(6.dp))
                                                    .background(previewCardBg),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = "29",
                                                    color = Color(theme.defaultDigitColorArgb),
                                                    style = TextStyle(
                                                        fontSize = 16.sp,
                                                        lineHeight = 16.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        fontFamily = themeFontSpec.fontFamily,
                                                        fontStyle = themeFontSpec.fontStyle,
                                                        platformStyle = PlatformTextStyle(includeFontPadding = false)
                                                    ),
                                                    modifier = Modifier.graphicsLayer {
                                                        translationX = miniPx * themeFontSpec.opticalOffsetXFactor
                                                        translationY = miniPx * themeFontSpec.opticalOffsetYFactor
                                                    }
                                                )
                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .height(1.dp)
                                                        .background(Color(0x4D000000))
                                                        .align(Alignment.Center)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Digit Font (3x2 visual-only grid)
                        SectionLabel("Digit Font")
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ClockFont.entries.chunked(3).forEach { rowFonts ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    rowFonts.forEach { font ->
                                        val selected = settings.digitFont == font
                                        val spec = resolveClockFontSpec(font)
                                        val samplePx = with(LocalDensity.current) { 22.sp.toPx() }
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(50.dp)
                                                .clip(RoundedCornerShape(13.dp))
                                                .background(if (selected) Color(0xFF1D2B2E) else Color(0xFF202023))
                                                .border(
                                                    width = if (selected) 1.5.dp else 1.dp,
                                                    color = if (selected) Color(0xFF00ACC1) else Color(0x14FFFFFF),
                                                    shape = RoundedCornerShape(13.dp)
                                                )
                                                .clickable {
                                                    onUpdateSettings(settings.copy(digitFont = font))
                                                },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = "29",
                                                color = Color.White,
                                                maxLines = 1,
                                                style = TextStyle(
                                                    fontSize = 22.sp,
                                                    lineHeight = 22.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    fontFamily = spec.fontFamily,
                                                    fontStyle = spec.fontStyle,
                                                    platformStyle = PlatformTextStyle(includeFontPadding = false)
                                                ),
                                                modifier = Modifier.graphicsLayer {
                                                    translationX = samplePx * spec.opticalOffsetXFactor
                                                    translationY = samplePx * spec.opticalOffsetYFactor
                                                }
                                            )
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(1.dp)
                                                    .background(Color(0x59000000))
                                                    .align(Alignment.Center)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Minimal Colors & Style
                        SectionLabel("Colors & Style")
                        InsetGroupCard {
                            Column(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Digit Color", fontSize = 13.sp, fontWeight = FontWeight.Medium, color = Color.White)
                                    Text(
                                        text = if (showRgbFineTune) "Done" else "Custom RGB",
                                        fontSize = 11.5.sp,
                                        color = Color(0xFF00ACC1),
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.clickable { showRgbFineTune = !showRgbFineTune }
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    DigitColorPresets.forEach { (_, argb) ->
                                        val selected = settings.digitColorArgb == argb
                                        Box(
                                            modifier = Modifier
                                                .size(28.dp)
                                                .clip(CircleShape)
                                                .background(Color(argb))
                                                .border(
                                                    width = if (selected) 2.5.dp else 1.dp,
                                                    color = if (selected) Color(0xFF00ACC1) else Color(0x2EFFFFFF),
                                                    shape = CircleShape
                                                )
                                                .clickable {
                                                    onUpdateSettings(settings.copy(digitColorArgb = argb))
                                                }
                                        )
                                    }
                                }

                                if (showRgbFineTune) {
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
                                }
                            }
                            InsetDivider()
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Background", fontSize = 13.sp, fontWeight = FontWeight.Medium, color = Color.White)
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    BackgroundPresets.forEach { (label, argb) ->
                                        val selected = settings.backgroundColorArgb == argb
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(Color(argb))
                                                .border(
                                                    width = if (selected) 1.5.dp else 1.dp,
                                                    color = if (selected) Color(0xFF00ACC1) else Color(0x1AFFFFFF),
                                                    shape = RoundedCornerShape(8.dp)
                                                )
                                                .clickable {
                                                    onUpdateSettings(settings.copy(backgroundColorArgb = argb))
                                                }
                                                .padding(horizontal = 10.dp, vertical = 6.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = label,
                                                fontSize = 11.sp,
                                                color = if (selected) Color.White else Color(0xFFAEAEB2),
                                                fontWeight = FontWeight.Medium
                                            )
                                        }
                                    }
                                }
                            }
                            InsetDivider()
                            SettingSwitchRow(
                                title = "Card Backing",
                                subtitle = "Plates behind digits",
                                checked = settings.showCardBacking,
                                onCheckedChange = { onUpdateSettings(settings.copy(showCardBacking = it)) }
                            )
                            InsetDivider()
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
                                    Text(
                                        text = "3D Flip Motion",
                                        fontSize = 13.5.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = Color.White
                                    )
                                    Text(
                                        text = settings.flipMotionMode.subtitle,
                                        fontSize = 11.sp,
                                        color = Color(0xFF8E8E93)
                                    )
                                }
                                Row(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(Color(0x0FFFFFFF))
                                        .border(1.dp, Color(0x14FFFFFF), RoundedCornerShape(12.dp))
                                        .padding(3.dp),
                                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    FlipMotionMode.entries.forEach { mode ->
                                        val selected = settings.flipMotionMode == mode
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(9.dp))
                                                .background(if (selected) Color(0xFF00ACC1) else Color.Transparent)
                                                .clickable {
                                                    onUpdateSettings(
                                                        settings.copy(
                                                            flipMotionMode = mode,
                                                            flipAnimationEnabled = mode != FlipMotionMode.OFF
                                                        )
                                                    )
                                                }
                                                .padding(horizontal = 10.dp, vertical = 5.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = mode.label,
                                                fontSize = 11.5.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = if (selected) Color(0xFF061316) else Color(0xFFAEAEB2),
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    1 -> {
                        SectionLabel("Time Format")
                        InsetGroupCard {
                            SettingSwitchRow(
                                leadingIcon = Icons.Rounded.Schedule,
                                title = "24-Hour Format",
                                checked = settings.is24Hour,
                                onCheckedChange = { onUpdateSettings(settings.copy(is24Hour = it)) }
                            )
                            InsetDivider()
                            SettingSwitchRow(
                                leadingIcon = Icons.Rounded.Timer,
                                title = "Show Seconds",
                                checked = settings.showSeconds,
                                onCheckedChange = { onUpdateSettings(settings.copy(showSeconds = it)) }
                            )
                            InsetDivider()
                            SettingSwitchRow(
                                leadingIcon = Icons.Rounded.Tag,
                                title = "Leading Zero",
                                checked = settings.leadingZeroHour,
                                onCheckedChange = { onUpdateSettings(settings.copy(leadingZeroHour = it)) }
                            )
                            InsetDivider()
                            SettingSwitchRow(
                                leadingIcon = Icons.Rounded.CalendarToday,
                                title = "Show Date",
                                checked = settings.showDate,
                                onCheckedChange = { onUpdateSettings(settings.copy(showDate = it)) }
                            )
                            InsetDivider()
                            SettingSwitchRow(
                                leadingIcon = Icons.Rounded.BatteryChargingFull,
                                title = "Battery & Charging",
                                checked = settings.showBattery,
                                onCheckedChange = { onUpdateSettings(settings.copy(showBattery = it)) }
                            )
                        }

                        SectionLabel("Orientation")
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OrientationMode.entries.forEach { mode ->
                                val selected = settings.orientationMode == mode
                                val modeIcon = when (mode) {
                                    OrientationMode.AUTO -> Icons.Rounded.ScreenRotation
                                    OrientationMode.PORTRAIT -> Icons.Rounded.StayCurrentPortrait
                                    OrientationMode.LANDSCAPE -> Icons.Rounded.StayCurrentLandscape
                                }
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(if (selected) Color(0xFF00ACC1) else Color(0xFF202023))
                                        .border(
                                            width = 1.dp,
                                            color = if (selected) Color.Transparent else Color(0x14FFFFFF),
                                            shape = RoundedCornerShape(12.dp)
                                        )
                                        .clickable {
                                            onUpdateSettings(settings.copy(orientationMode = mode))
                                        }
                                        .padding(vertical = 10.dp, horizontal = 4.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(
                                        imageVector = modeIcon,
                                        contentDescription = null,
                                        tint = if (selected) Color.Black else Color(0xFFD1D1D6),
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = mode.label,
                                        fontSize = 11.sp,
                                        color = if (selected) Color.Black else Color(0xFFD1D1D6),
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1
                                    )
                                }
                            }
                        }

                        SectionLabel("Home Screen Widget")
                        WidgetSetupCard(
                            activeTheme = settings.clockTheme,
                            is24Hour = settings.is24Hour,
                            leadingZeroHour = settings.leadingZeroHour
                        )
                    }

                    2 -> {
                        SectionLabel("Sound & Haptics")
                        InsetGroupCard {
                            SettingSwitchRow(
                                leadingIcon = Icons.Rounded.VolumeUp,
                                title = "Flip Leaf Sound",
                                checked = settings.flipSoundEnabled,
                                onCheckedChange = { onUpdateSettings(settings.copy(flipSoundEnabled = it)) },
                                trailingExtra = {
                                    SoundSelectPill(
                                        label = settings.flipSound.label,
                                        active = settings.flipSoundEnabled,
                                        onClick = { activeSoundPicker = SoundPickerType.FLIP }
                                    )
                                }
                            )
                            InsetDivider()
                            SettingSwitchRow(
                                leadingIcon = Icons.Rounded.WaterDrop,
                                title = "Focus Ambience",
                                checked = settings.ambientFocusSoundEnabled,
                                onCheckedChange = { onUpdateSettings(settings.copy(ambientFocusSoundEnabled = it)) },
                                trailingExtra = {
                                    SoundSelectPill(
                                        label = settings.ambientSound.label,
                                        active = settings.ambientFocusSoundEnabled,
                                        onClick = { activeSoundPicker = SoundPickerType.AMBIENT }
                                    )
                                }
                            )
                            InsetDivider()
                            SettingSwitchRow(
                                leadingIcon = Icons.Rounded.NotificationsActive,
                                title = "Pomodoro Alarm",
                                checked = settings.soundAlertEnabled,
                                onCheckedChange = { onUpdateSettings(settings.copy(soundAlertEnabled = it)) },
                                trailingExtra = {
                                    SoundSelectPill(
                                        label = settings.alarmSound.label,
                                        active = settings.soundAlertEnabled,
                                        onClick = { activeSoundPicker = SoundPickerType.ALARM }
                                    )
                                }
                            )
                            InsetDivider()
                            SettingSwitchRow(
                                leadingIcon = Icons.Rounded.Alarm,
                                title = "Hourly Chime",
                                checked = settings.hourlyChimeEnabled,
                                onCheckedChange = { onUpdateSettings(settings.copy(hourlyChimeEnabled = it)) },
                                trailingExtra = {
                                    TestSoundButton(
                                        label = "Test",
                                        onClick = { AlertHelper.playHourlyChime() }
                                    )
                                }
                            )
                            InsetDivider()
                            SettingSwitchRow(
                                leadingIcon = Icons.Rounded.Vibration,
                                title = "Vibration Alert",
                                checked = settings.vibrationAlertEnabled,
                                onCheckedChange = { onUpdateSettings(settings.copy(vibrationAlertEnabled = it)) }
                            )
                        }

                        SectionLabel("Screen & Controls")
                        InsetGroupCard {
                            SettingSwitchRow(
                                leadingIcon = Icons.Rounded.WbSunny,
                                title = "Keep Screen Awake",
                                checked = settings.keepScreenOn,
                                onCheckedChange = { onUpdateSettings(settings.copy(keepScreenOn = it)) }
                            )
                            InsetDivider()
                            SettingSwitchRow(
                                leadingIcon = Icons.Rounded.Shield,
                                title = "OLED Burn-in Guard",
                                checked = settings.oledBurnInProtection,
                                onCheckedChange = { onUpdateSettings(settings.copy(oledBurnInProtection = it)) }
                            )
                            InsetDivider()
                            SettingSwitchRow(
                                leadingIcon = Icons.Rounded.TouchApp,
                                title = "Double-Tap Start/Pause",
                                checked = settings.doubleTapPauseEnabled,
                                onCheckedChange = { onUpdateSettings(settings.copy(doubleTapPauseEnabled = it)) }
                            )
                            InsetDivider()
                            SettingSwitchRow(
                                leadingIcon = Icons.Rounded.BrightnessMedium,
                                title = "Swipe Brightness",
                                checked = settings.swipeBrightnessEnabled,
                                onCheckedChange = { onUpdateSettings(settings.copy(swipeBrightnessEnabled = it)) }
                            )
                            InsetDivider()
                            SettingSwitchRow(
                                leadingIcon = Icons.Rounded.Fullscreen,
                                title = "Immersive Fullscreen",
                                checked = settings.immersiveFullscreen,
                                onCheckedChange = { onUpdateSettings(settings.copy(immersiveFullscreen = it)) }
                            )
                            InsetDivider()
                            SettingSwitchRow(
                                leadingIcon = Icons.Rounded.Settings,
                                title = "Corner Settings Button",
                                checked = settings.showFloatingColorButton,
                                onCheckedChange = { onUpdateSettings(settings.copy(showFloatingColorButton = it)) }
                            )
                        }
                    }

                    else -> Unit
                }
                }
            }
        }
    }

    val pickerType = activeSoundPicker
    if (pickerType != null) {
        val pickerTitle = when (pickerType) {
            SoundPickerType.FLIP -> "Flip Leaf Sound"
            SoundPickerType.AMBIENT -> "Focus Ambience"
            SoundPickerType.ALARM -> "Pomodoro Alarm"
        }
        val options = when (pickerType) {
            SoundPickerType.FLIP -> FlipSound.entries.map { it.name to it.label }
            SoundPickerType.AMBIENT -> AmbientSound.entries.map { it.name to it.label }
            SoundPickerType.ALARM -> AlarmSound.entries.map { it.name to it.label }
        }
        val selectedId = when (pickerType) {
            SoundPickerType.FLIP -> settings.flipSound.name
            SoundPickerType.AMBIENT -> settings.ambientSound.name
            SoundPickerType.ALARM -> settings.alarmSound.name
        }
        SoundPickerDialog(
            title = pickerTitle,
            options = options,
            selectedId = selectedId,
            onSelect = { id ->
                when (pickerType) {
                    SoundPickerType.FLIP -> {
                        val next = FlipSound.entries.first { it.name == id }
                        onUpdateSettings(settings.copy(flipSound = next))
                        AlertHelper.previewFlipSound(next)
                    }
                    SoundPickerType.AMBIENT -> {
                        val next = AmbientSound.entries.first { it.name == id }
                        onUpdateSettings(settings.copy(ambientSound = next))
                        AlertHelper.previewAmbientSound(next)
                    }
                    SoundPickerType.ALARM -> {
                        val next = AlarmSound.entries.first { it.name == id }
                        onUpdateSettings(settings.copy(alarmSound = next))
                        AlertHelper.previewAlarmSound(next)
                    }
                }
            },
            onDismiss = { activeSoundPicker = null }
        )
    }
}

@Composable
private fun ClockTickDivider(reverse: Boolean, phase: Float) {
    val heights = listOf(10, 18, 12, 12, 22, 12, 12, 18, 12, 12, 24)
    val ordered = if (reverse) heights.reversed() else heights
    Row(
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ordered.forEachIndexed { idx, h ->
            val distanceFromLogo = if (reverse) idx else (ordered.lastIndex - idx)
            val baseAlpha = 0.18f + (1f - distanceFromLogo.toFloat() / ordered.lastIndex.toFloat()) * 0.58f
            val waveOffset = (phase - distanceFromLogo * 0.08f).mod(1f)
            val pulse = kotlin.math.sin(waveOffset * Math.PI * 2.0).toFloat().coerceAtLeast(0f)
            val alpha = (baseAlpha * (0.68f + pulse * 0.62f)).coerceIn(0.10f, 0.95f)
            val scaleY = 0.80f + pulse * 0.30f
            Box(
                modifier = Modifier
                    .width(1.5.dp)
                    .height(h.dp)
                    .graphicsLayer { this.scaleY = scaleY }
                    .clip(CircleShape)
                    .background(Color(0xFF26C6DA).copy(alpha = alpha))
            )
        }
    }
}

@Composable
private fun AboutTabContent(
    appVersion: String,
    modifier: Modifier = Modifier
) {
    val uriHandler = LocalUriHandler.current
    val density = LocalDensity.current
    val infiniteTransition = rememberInfiniteTransition(label = "aboutHero")
    val tickPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "tickPhase"
    )
    val glowScale by infiniteTransition.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glowScale"
    )
    val floatY by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = -3f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "floatY"
    )

    BoxWithConstraints(modifier = modifier) {
        val isCompact = maxHeight < 330.dp
        val isMedium = maxHeight in 330.dp..440.dp

        if (isCompact) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color(0xFF161B20))
                        .border(1.dp, Color(0x1AFFFFFF), RoundedCornerShape(20.dp))
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .graphicsLayer {
                                    translationY = with(density) { floatY.dp.toPx() }
                                }
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color.White),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.ic_about_icon),
                                contentDescription = "Flip Clock Icon",
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "Flip Clock",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    maxLines = 1
                                )
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(999.dp))
                                        .background(Color(0xFF0D2E36))
                                        .padding(horizontal = 8.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = "v$appVersion",
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color(0xFF4DD0E1),
                                        maxLines = 1
                                    )
                                }
                            }
                            Text(
                                text = "Clock · Pomodoro · Stopwatch",
                                fontSize = 11.5.sp,
                                color = Color(0xFF9CA3AF),
                                maxLines = 1
                            )
                        }
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "Developer",
                            fontSize = 10.sp,
                            color = Color(0xFF8E989F)
                        )
                        Text(
                            text = AUTHOR_NAME,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White,
                            maxLines = 1
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1.45f)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(18.dp))
                            .background(Color(0xFF0D2228))
                            .border(1.dp, Color(0x4D26C6DA), RoundedCornerShape(18.dp))
                            .clickable {
                                runCatching { uriHandler.openUri(SOFTWARE_HUB_URL) }
                            }
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color(0xFF26C6DA)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Download,
                                    contentDescription = "Software Hub",
                                    tint = Color(0xFF041C21),
                                    modifier = Modifier.size(17.dp)
                                )
                            }
                            Icon(
                                imageVector = Icons.Rounded.ArrowOutward,
                                contentDescription = "Open Software Hub",
                                tint = Color(0xFF4DD0E1),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "Software Hub",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White,
                                maxLines = 1
                            )
                            Text(
                                text = "Apps & PC (.exe)",
                                fontSize = 10.5.sp,
                                color = Color(0xFF94BAC2),
                                maxLines = 1
                            )
                        }
                    }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(18.dp))
                            .background(Color(0xFF1A1E20))
                            .border(1.dp, Color(0x1AFFFFFF), RoundedCornerShape(18.dp))
                            .clickable {
                                runCatching { uriHandler.openUri(GITHUB_PROFILE_URL) }
                            }
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color(0xFF2D3439)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Code,
                                    contentDescription = "GitHub",
                                    tint = Color.White,
                                    modifier = Modifier.size(17.dp)
                                )
                            }
                            Icon(
                                imageVector = Icons.Rounded.ArrowOutward,
                                contentDescription = "Open GitHub",
                                tint = Color(0xFF8E989F),
                                modifier = Modifier.size(15.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "GitHub",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White,
                                maxLines = 1
                            )
                            Text(
                                text = "Releases",
                                fontSize = 10.5.sp,
                                color = Color(0xFF8E989F),
                                maxLines = 1
                            )
                        }
                    }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(18.dp))
                            .background(Color(0xFF1A1E20))
                            .border(1.dp, Color(0x1AFFFFFF), RoundedCornerShape(18.dp))
                            .clickable {
                                runCatching { uriHandler.openUri(PORTFOLIO_URL) }
                            }
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color(0xFF253238)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Language,
                                    contentDescription = "Portfolio",
                                    tint = Color(0xFF9BE8FF),
                                    modifier = Modifier.size(17.dp)
                                )
                            }
                            Icon(
                                imageVector = Icons.Rounded.ArrowOutward,
                                contentDescription = "Open Portfolio",
                                tint = Color(0xFF8E989F),
                                modifier = Modifier.size(15.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "Portfolio",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White,
                                maxLines = 1
                            )
                            Text(
                                text = "Projects",
                                fontSize = 10.5.sp,
                                color = Color(0xFF8E989F),
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        } else {
            val iconSize = if (isMedium) 64.dp else 76.dp
            val rowVertPad = if (isMedium) 9.dp else 11.dp
            val linkIconSize = if (isMedium) 36.dp else 40.dp

            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(if (isMedium) 10.dp else 12.dp)
            ) {
                // Generous Open Hero Zone (ready for ambient clock-tick + floating logo animation)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .width(290.dp)
                            .height(160.dp)
                            .graphicsLayer {
                                scaleX = glowScale
                                scaleY = glowScale
                                alpha = 0.65f + (glowScale - 0.94f) / 0.14f * 0.35f
                            }
                            .background(
                                Brush.radialGradient(
                                    listOf(Color(0x3300ACC1), Color.Transparent)
                                )
                            )
                    )
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            ClockTickDivider(reverse = false, phase = tickPhase)
                            Box(
                                modifier = Modifier
                                    .size(iconSize)
                                    .graphicsLayer {
                                        translationY = with(density) { floatY.dp.toPx() }
                                    }
                                    .clip(RoundedCornerShape(if (isMedium) 17.dp else 20.dp))
                                    .background(Color.White),
                                contentAlignment = Alignment.Center
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.ic_about_icon),
                                    contentDescription = "Flip Clock Icon",
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                            ClockTickDivider(reverse = true, phase = tickPhase)
                        }
                        Spacer(modifier = Modifier.height(if (isMedium) 10.dp else 12.dp))
                        Text(
                            text = "Flip Clock",
                            fontSize = if (isMedium) 22.sp else 25.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            maxLines = 1
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = "Clock · Pomodoro · Stopwatch",
                            fontSize = 12.5.sp,
                            color = Color(0xFF9CA3AF),
                            maxLines = 1
                        )
                    }
                }

                // Developer & Version Card
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color(0xFF1A1E20))
                        .border(1.dp, Color(0x1AFFFFFF), RoundedCornerShape(18.dp))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = if (isMedium) 8.dp else 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Developer",
                            fontSize = 13.sp,
                            color = Color(0xFF9CA3AF)
                        )
                        Text(
                            text = AUTHOR_NAME,
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White,
                            maxLines = 1
                        )
                    }
                    HorizontalDivider(
                        color = Color(0x14FFFFFF),
                        thickness = 1.dp,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = if (isMedium) 8.dp else 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Version",
                            fontSize = 13.sp,
                            color = Color(0xFF9CA3AF)
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(Color(0xFF0D2E36))
                                .padding(horizontal = 12.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "v$appVersion",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF4DD0E1),
                                maxLines = 1
                            )
                        }
                    }
                }

                // Unified Links Card: Software Hub, GitHub & Portfolio
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color(0xFF1A1E20))
                        .border(1.dp, Color(0x1AFFFFFF), RoundedCornerShape(20.dp))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xBF0D2228))
                            .clickable {
                                runCatching { uriHandler.openUri(SOFTWARE_HUB_URL) }
                            }
                            .padding(horizontal = 14.dp, vertical = rowVertPad),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(linkIconSize)
                                    .clip(RoundedCornerShape(11.dp))
                                    .background(Color(0xFF26C6DA)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Download,
                                    contentDescription = "Software Hub",
                                    tint = Color(0xFF041C21),
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Software Hub",
                                    fontSize = 14.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color.White,
                                    maxLines = 1
                                )
                                Text(
                                    text = "Mobile apps & PC software (.exe)",
                                    fontSize = 11.5.sp,
                                    color = Color(0xFF94BAC2),
                                    maxLines = 1
                                )
                            }
                        }
                        Icon(
                            imageVector = Icons.Rounded.ArrowOutward,
                            contentDescription = "Open Software Hub",
                            tint = Color(0xFF4DD0E1),
                            modifier = Modifier
                                .padding(start = 8.dp)
                                .size(18.dp)
                        )
                    }
                    HorizontalDivider(
                        color = Color(0x14FFFFFF),
                        thickness = 1.dp,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                runCatching { uriHandler.openUri(GITHUB_PROFILE_URL) }
                            }
                            .padding(horizontal = 14.dp, vertical = rowVertPad),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(linkIconSize)
                                    .clip(RoundedCornerShape(11.dp))
                                    .background(Color(0xFF2D3439)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Code,
                                    contentDescription = "GitHub",
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "GitHub",
                                    fontSize = 14.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color.White,
                                    maxLines = 1
                                )
                                Text(
                                    text = "Source code and releases",
                                    fontSize = 11.5.sp,
                                    color = Color(0xFF8E989F),
                                    maxLines = 1
                                )
                            }
                        }
                        Icon(
                            imageVector = Icons.Rounded.ArrowOutward,
                            contentDescription = "Open GitHub",
                            tint = Color(0xFF8E989F),
                            modifier = Modifier
                                .padding(start = 8.dp)
                                .size(18.dp)
                        )
                    }
                    HorizontalDivider(
                        color = Color(0x14FFFFFF),
                        thickness = 1.dp,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                runCatching { uriHandler.openUri(PORTFOLIO_URL) }
                            }
                            .padding(horizontal = 14.dp, vertical = rowVertPad),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(linkIconSize)
                                    .clip(RoundedCornerShape(11.dp))
                                    .background(Color(0xFF253238)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Language,
                                    contentDescription = "Portfolio",
                                    tint = Color(0xFF9BE8FF),
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Portfolio",
                                    fontSize = 14.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color.White,
                                    maxLines = 1
                                )
                                Text(
                                    text = "Projects and profile",
                                    fontSize = 11.5.sp,
                                    color = Color(0xFF8E989F),
                                    maxLines = 1
                                )
                            }
                        }
                        Icon(
                            imageVector = Icons.Rounded.ArrowOutward,
                            contentDescription = "Open Portfolio",
                            tint = Color(0xFF8E989F),
                            modifier = Modifier
                                .padding(start = 8.dp)
                                .size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun InsetGroupCard(content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFF202023))
            .border(1.dp, Color(0x14FFFFFF), RoundedCornerShape(16.dp)),
        content = content
    )
}

@Composable
private fun InsetDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(horizontal = 14.dp),
        color = Color(0x14FFFFFF)
    )
}

@Composable
private fun SectionLabel(text: String, rightText: String? = null) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = text.uppercase(),
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 0.8.sp,
            color = Color(0xFF8E8E93)
        )
        if (rightText != null) {
            Text(
                text = rightText,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = Color(0xFF8E8E93)
            )
        }
    }
}

@Composable
private fun TestSoundButton(label: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(Color(0xFF2E2E33))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Icon(
            imageVector = Icons.Rounded.PlayArrow,
            contentDescription = label,
            tint = Color(0xFF00ACC1),
            modifier = Modifier.size(13.dp)
        )
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color(0xFF00ACC1)
        )
    }
}

@Composable
private fun SoundSelectPill(
    label: String,
    active: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(if (active) Color(0xFF2E2E33) else Color(0xFF262629))
            .border(
                width = 1.dp,
                color = if (active) Color(0x4000ACC1) else Color(0x14FFFFFF),
                shape = RoundedCornerShape(8.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = if (active) Color(0xFF00ACC1) else Color(0xFFAEAEB2),
            maxLines = 1
        )
        Icon(
            imageVector = Icons.Rounded.KeyboardArrowDown,
            contentDescription = "Choose sound",
            tint = if (active) Color(0xFF00ACC1) else Color(0xFFAEAEB2),
            modifier = Modifier.size(14.dp)
        )
    }
}

@Composable
private fun SoundPickerDialog(
    title: String,
    options: List<Pair<String, String>>,
    selectedId: String,
    onSelect: (String) -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0x99000000))
                .clickable(onClick = onDismiss)
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 310.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color(0xFA161618))
                    .border(1.dp, Color(0x24FFFFFF), RoundedCornerShape(24.dp))
                    .clickable(enabled = false) {}
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = title,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF262629))
                            .clickable(onClick = onDismiss),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close",
                            tint = Color(0xFFAFAFB4),
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
                HorizontalDivider(color = Color(0x14FFFFFF))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    options.forEach { (id, label) ->
                        val selected = id == selectedId
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (selected) Color(0x2600ACC1) else Color.Transparent)
                                .clickable { onSelect(id) }
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = label,
                                fontSize = 13.sp,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                color = if (selected) Color(0xFF00ACC1) else Color(0xFFE5E5EA)
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                if (selected) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = null,
                                        tint = Color(0xFF00ACC1),
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                Icon(
                                    imageVector = Icons.Rounded.PlayArrow,
                                    contentDescription = "Preview",
                                    tint = if (selected) Color(0xFF00ACC1) else Color(0xB38E8E93),
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                        }
                    }
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 12.dp, end = 12.dp, bottom = 12.dp, top = 2.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF262629))
                        .clickable(onClick = onDismiss)
                        .padding(vertical = 9.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Done",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingSwitchRow(
    title: String,
    subtitle: String? = null,
    leadingIcon: ImageVector? = null,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    trailingExtra: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 14.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (leadingIcon != null) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (checked) Color(0x2600ACC1) else Color(0x0FFFFFFF)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = if (checked) Color(0xFF00ACC1) else Color(0xFF98989E),
                    modifier = Modifier.size(16.dp)
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
        }
        Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
            Text(text = title, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium)
            if (subtitle != null) {
                Text(text = subtitle, color = Color(0xFF98989E), fontSize = 11.sp)
            }
        }
        if (trailingExtra != null) {
            trailingExtra()
            Spacer(modifier = Modifier.width(8.dp))
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = Color(0xFF00ACC1),
                uncheckedThumbColor = Color(0xFFAEAEB2),
                uncheckedTrackColor = Color(0xFF3A3A3E)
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
            fontSize = 12.sp
        )
        Slider(
            value = value.toFloat(),
            onValueChange = { onValueChange(it.roundToInt().coerceIn(0, 255)) },
            valueRange = 0f..255f,
            modifier = Modifier.weight(1f),
            colors = SliderDefaults.colors(
                thumbColor = activeColor,
                activeTrackColor = activeColor,
                inactiveTrackColor = Color(0xFF323236)
            )
        )
        Text(
            text = value.toString().padStart(3, ' '),
            color = Color(0xFFCCCCCC),
            fontSize = 12.sp
        )
    }
}

private data class WidgetThemeVisuals(
    val theme: ClockTheme,
    val label: String,
    val bgColor: Color,
    val bgBorder: Color,
    val cardColor: Color,
    val cardBorder: Color,
    val digitColor: Color,
    val ampmColor: Color,
    val dotColor: Color,
    val dateColor: Color,
    val seamColor: Color
)

private val WidgetThemeVisualList = listOf(
    WidgetThemeVisuals(
        theme = ClockTheme.CLASSIC_PAIRED,
        label = "Classic",
        bgColor = Color(0xFF09090B),
        bgBorder = Color(0x22FFFFFF),
        cardColor = Color(0xFF1B1B20),
        cardBorder = Color(0x24FFFFFF),
        digitColor = Color(0xFFE8E8EC),
        ampmColor = Color(0xFF8E8E93),
        dotColor = Color(0xFFDCDCDC),
        dateColor = Color(0xFFA0A0A8),
        seamColor = Color(0xCC000000)
    ),
    WidgetThemeVisuals(
        theme = ClockTheme.CLASSIC_DARK,
        label = "Dark",
        bgColor = Color(0xFF141519),
        bgBorder = Color(0x24FFFFFF),
        cardColor = Color(0xFF232428),
        cardBorder = Color(0x22FFFFFF),
        digitColor = Color(0xFFF2F2F5),
        ampmColor = Color(0xFF8E919A),
        dotColor = Color(0xFFE2E4EC),
        dateColor = Color(0xFF8E919A),
        seamColor = Color(0xCC0D0E10)
    ),
    WidgetThemeVisuals(
        theme = ClockTheme.MINIMALIST_LIGHT,
        label = "Light",
        bgColor = Color(0xFFF5F2EB),
        bgBorder = Color(0x1F252524),
        cardColor = Color(0xFFEDEAE2),
        cardBorder = Color(0x1C252524),
        digitColor = Color(0xFF252524),
        ampmColor = Color(0xFF767268),
        dotColor = Color(0xFF3A3833),
        dateColor = Color(0xFF58554E),
        seamColor = Color(0x88C9C3B6)
    ),
    WidgetThemeVisuals(
        theme = ClockTheme.RETRO_VINTAGE,
        label = "Retro",
        bgColor = Color(0xFF2B1B12),
        bgBorder = Color(0x55D69F4C),
        cardColor = Color(0xFFF2EAD6),
        cardBorder = Color(0x44B59467),
        digitColor = Color(0xFF3A2416),
        ampmColor = Color(0xFF7D5A38),
        dotColor = Color(0xFFD69F4C),
        dateColor = Color(0xFFD6B88D),
        seamColor = Color(0x773B281B)
    ),
    WidgetThemeVisuals(
        theme = ClockTheme.CYBERPUNK_NEON,
        label = "Neon",
        bgColor = Color(0xFF0B0D19),
        bgBorder = Color(0x6638E8FF),
        cardColor = Color(0xFF111B3A),
        cardBorder = Color(0x6638E8FF),
        digitColor = Color(0xFF68EEFF),
        ampmColor = Color(0xFF7C74E8),
        dotColor = Color(0xFF38E8FF),
        dateColor = Color(0xFF67C6FF),
        seamColor = Color(0xCC070A16)
    ),
    WidgetThemeVisuals(
        theme = ClockTheme.FOREST_BOTANICAL,
        label = "Forest",
        bgColor = Color(0xFF9EB099),
        bgBorder = Color(0x442E3D30),
        cardColor = Color(0xFF2E3D30),
        cardBorder = Color(0x30EDE7D5),
        digitColor = Color(0xFFEDE7D5),
        ampmColor = Color(0xFFBCC8B8),
        dotColor = Color(0xFFDEC189),
        dateColor = Color(0xFF1F2C21),
        seamColor = Color(0xAA1E2A20)
    )
)

@Composable
private fun WidgetSetupCard(
    activeTheme: ClockTheme,
    is24Hour: Boolean,
    leadingZeroHour: Boolean
) {
    val context = LocalContext.current
    var selectedTheme by remember(activeTheme) { mutableStateOf(activeTheme) }
    var hintMessage by remember { mutableStateOf<String?>(null) }
    val fontSpec = remember { resolveClockFontSpec(ClockFont.SWISS_TALL) }
    val visuals = remember(selectedTheme) {
        WidgetThemeVisualList.firstOrNull { it.theme == selectedTheme } ?: WidgetThemeVisualList.first()
    }

    val now = remember { Date() }
    val hourText = remember(is24Hour, leadingZeroHour) {
        val pattern = when {
            is24Hour -> "HH"
            leadingZeroHour -> "hh"
            else -> "h"
        }
        SimpleDateFormat(pattern, Locale.ENGLISH).format(now)
    }
    val minuteText = remember { SimpleDateFormat("mm", Locale.ENGLISH).format(now) }
    val amPmText = remember(is24Hour) {
        if (is24Hour) null else SimpleDateFormat("a", Locale.ENGLISH).format(now).uppercase(Locale.ENGLISH)
    }
    val dateLabel = remember {
        SimpleDateFormat("EEE · MMM dd", Locale.ENGLISH).format(now).uppercase(Locale.ENGLISH)
    }

    InsetGroupCard {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Live Mini Widget Preview for selected theme
                Column(
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(visuals.bgColor)
                        .border(1.dp, visuals.bgBorder, RoundedCornerShape(14.dp))
                        .padding(horizontal = 12.dp, vertical = 9.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(visuals.cardColor)
                                .border(1.dp, visuals.cardBorder, RoundedCornerShape(8.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            if (amPmText != null) {
                                Text(
                                    text = amPmText,
                                    fontSize = 6.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = visuals.ampmColor,
                                    modifier = Modifier
                                        .align(Alignment.TopStart)
                                        .padding(start = 3.dp, top = 2.dp)
                                )
                            }
                            Text(
                                text = hourText,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = fontSpec.fontFamily,
                                color = visuals.digitColor,
                                style = TextStyle(platformStyle = PlatformTextStyle(includeFontPadding = false))
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(1.dp)
                                    .background(visuals.seamColor)
                                    .align(Alignment.Center)
                            )
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Box(modifier = Modifier.size(3.dp).clip(CircleShape).background(visuals.dotColor))
                            Box(modifier = Modifier.size(3.dp).clip(CircleShape).background(visuals.dotColor))
                        }
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(visuals.cardColor)
                                .border(1.dp, visuals.cardBorder, RoundedCornerShape(8.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = minuteText,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = fontSpec.fontFamily,
                                color = visuals.digitColor,
                                style = TextStyle(platformStyle = PlatformTextStyle(includeFontPadding = false))
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(1.dp)
                                    .background(visuals.seamColor)
                                    .align(Alignment.Center)
                            )
                        }
                    }
                    Text(
                        text = dateLabel,
                        fontSize = 7.5.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp,
                        color = visuals.dateColor
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Widgets,
                            contentDescription = null,
                            tint = Color(0xFF00ACC1),
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = visuals.theme.label,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White,
                            maxLines = 1
                        )
                    }
                    Text(
                        text = "6 themed resizable widgets",
                        fontSize = 10.sp,
                        color = Color(0xFF98989E)
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFF00ACC1))
                            .clickable {
                                val requested = FlipClockWidgetProvider.requestPinWidget(context, selectedTheme)
                                hintMessage = if (requested) {
                                    "Confirm in your launcher prompt to add ${visuals.theme.label}."
                                } else {
                                    "Long-press Home screen → Widgets → Flip Clock · ${visuals.theme.label}."
                                }
                            }
                            .padding(vertical = 7.dp, horizontal = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Add to Home",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black
                        )
                    }
                }
            }

            // 6 Theme Widget Picker Grid (2 rows × 3 columns)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                WidgetThemeVisualList.chunked(3).forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        rowItems.forEach { item ->
                            val isSelected = item.theme == selectedTheme
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (isSelected) Color(0x2900ACC1) else Color(0xFF232327))
                                    .border(
                                        width = if (isSelected) 1.5.dp else 1.dp,
                                        color = if (isSelected) Color(0xFF00ACC1) else Color(0x14FFFFFF),
                                        shape = RoundedCornerShape(10.dp)
                                    )
                                    .clickable {
                                        selectedTheme = item.theme
                                        hintMessage = null
                                    }
                                    .padding(horizontal = 8.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(16.dp)
                                        .clip(RoundedCornerShape(5.dp))
                                        .background(item.bgColor)
                                        .border(1.dp, item.cardColor, RoundedCornerShape(5.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(6.dp)
                                            .clip(CircleShape)
                                            .background(item.digitColor)
                                    )
                                }
                                Text(
                                    text = item.label,
                                    fontSize = 10.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) Color.White else Color(0xFFC8C8CE),
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }

            if (hintMessage != null) {
                Text(
                    text = hintMessage.orEmpty(),
                    fontSize = 10.sp,
                    lineHeight = 13.sp,
                    color = Color(0xFF98989E)
                )
            }
        }
    }
}
