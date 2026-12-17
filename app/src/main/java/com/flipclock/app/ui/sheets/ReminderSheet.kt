package com.flipclock.app.ui.sheets

import android.app.DatePickerDialog
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.flipclock.app.model.ReminderItem
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.pow

private val Hours24Items = List(24) { it.toString().padStart(2, '0') }
private val Hours12Items = List(12) { (it + 1).toString().padStart(2, '0') }
private val SixtyItems = List(60) { it.toString().padStart(2, '0') }
private val PeriodItems = listOf("AM", "PM")

private fun formatTargetLabel(triggerAtMs: Long, is24Hour: Boolean): String {
    val cal = Calendar.getInstance().apply { timeInMillis = triggerAtMs }
    val now = Calendar.getInstance()
    val todayDay = now.get(Calendar.YEAR) * 400 + now.get(Calendar.DAY_OF_YEAR)
    val targetDay = cal.get(Calendar.YEAR) * 400 + cal.get(Calendar.DAY_OF_YEAR)
    val dayDiff = targetDay - todayDay

    val dayPart = when (dayDiff) {
        0 -> "Today"
        1 -> "Tomorrow"
        else -> SimpleDateFormat("EEE, MMM d", Locale.ENGLISH).format(Date(triggerAtMs))
    }
    val timePattern = if (is24Hour) "HH:mm" else "h:mm a"
    val timePart = SimpleDateFormat(timePattern, Locale.ENGLISH).format(Date(triggerAtMs))
    return "$dayPart, $timePart"
}

private fun formatRemainingLabel(triggerAtMs: Long, nowMs: Long): String {
    val diffMs = triggerAtMs - nowMs
    if (diffMs <= 0L) return "Due"
    if (diffMs < 60_000L) {
        return "in ${ceil(diffMs / 1000.0).toLong().coerceAtLeast(1L)}s"
    }
    val totalMin = ceil(diffMs / 60000.0).toLong()
    if (totalMin < 60L) return "in ${totalMin}m"
    val hrs = totalMin / 60L
    val mins = totalMin % 60L
    if (hrs < 24L) return if (mins > 0L) "in ${hrs}h ${mins}m" else "in ${hrs}h"
    val days = hrs / 24L
    val remHrs = hrs % 24L
    return if (remHrs > 0L) "in ${days}d ${remHrs}h" else "in ${days}d"
}

@Composable
fun ReminderSheet(
    reminders: List<ReminderItem>,
    is24Hour: Boolean,
    onAddReminder: (title: String, triggerAtMs: Long) -> Unit,
    onToggleReminder: (id: String) -> Unit,
    onDeleteReminder: (id: String) -> Unit,
    onDismiss: () -> Unit
) {
    var mode by remember { mutableIntStateOf(0) } // 0 = After Time, 1 = Date & Time
    var pickerModeOpen by remember { mutableStateOf<Int?>(null) }

    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(10000L)
            nowMs = System.currentTimeMillis()
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .widthIn(max = 430.dp)
                .heightIn(max = 620.dp)
                .clip(RoundedCornerShape(28.dp))
                .background(Color(0xF2161618))
                .border(1.dp, Color(0x1FFFFFFF), RoundedCornerShape(28.dp))
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 16.dp, top = 16.dp, bottom = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0x2600ACC1)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Alarm,
                            contentDescription = null,
                            tint = Color(0xFF00ACC1),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Text(
                        text = "Reminders",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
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

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(start = 20.dp, end = 20.dp, bottom = 20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Top Mode Segmented Switch
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0xFF222225))
                        .border(1.dp, Color(0x14FFFFFF), RoundedCornerShape(14.dp))
                        .padding(4.dp)
                ) {
                    listOf(
                        "After Time" to Icons.Rounded.Schedule,
                        "Date & Time" to Icons.Rounded.CalendarToday
                    ).forEachIndexed { idx, (label, icon) ->
                        val selected = mode == idx
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (selected) Color(0xFF323236) else Color.Transparent)
                                .clickable { mode = idx }
                                .padding(vertical = 7.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = if (selected) Color.White else Color(0xFF8E8E93),
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = label,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (selected) Color.White else Color(0xFF8E8E93)
                            )
                        }
                    }
                }

                // Dynamic Mode Action Card with single Set Reminder button
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFF202023))
                        .border(1.dp, Color(0x14FFFFFF), RoundedCornerShape(16.dp))
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0x2600ACC1)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (mode == 0) Icons.Rounded.Schedule else Icons.Rounded.CalendarToday,
                                contentDescription = null,
                                tint = Color(0xFF00ACC1),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = if (mode == 0) "After Time" else "Date & Time",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White
                            )
                            Text(
                                text = if (mode == 0) "Scroll hours, minutes & seconds" else "Pick date & clock time",
                                fontSize = 11.sp,
                                color = Color(0xFF8E8E93),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFF00ACC1))
                            .clickable { pickerModeOpen = mode }
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Set Reminder",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black
                        )
                    }
                }

                // Scheduled List
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = if (reminders.isEmpty()) "SCHEDULED" else "SCHEDULED (${reminders.size})",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.8.sp,
                        color = Color(0xFF8E8E93)
                    )
                    if (reminders.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color(0xFF202023))
                                .border(1.dp, Color(0x14FFFFFF), RoundedCornerShape(16.dp))
                                .padding(horizontal = 16.dp, vertical = 18.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "No reminders scheduled",
                                fontSize = 12.sp,
                                color = Color(0xFF8E8E93)
                            )
                        }
                    } else {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color(0xFF202023))
                                .border(1.dp, Color(0x14FFFFFF), RoundedCornerShape(16.dp))
                        ) {
                            reminders.forEachIndexed { idx, item ->
                                if (idx > 0) {
                                    HorizontalDivider(
                                        modifier = Modifier.padding(horizontal = 14.dp),
                                        color = Color(0x14FFFFFF)
                                    )
                                }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(32.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(if (item.enabled) Color(0x2600ACC1) else Color(0x0FFFFFFF))
                                            .clickable { onToggleReminder(item.id) },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.NotificationsActive,
                                            contentDescription = null,
                                            tint = if (item.enabled) Color(0xFF00ACC1) else Color(0xFF7C7C82),
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .alpha(if (item.enabled) 1f else 0.45f)
                                    ) {
                                        Text(
                                            text = item.title,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = Color.White,
                                            maxLines = 1
                                        )
                                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                            Text(
                                                text = formatTargetLabel(item.triggerAtMs, is24Hour),
                                                fontSize = 11.sp,
                                                color = Color(0xFF8E8E93)
                                            )
                                            Text(
                                                text = "· ${formatRemainingLabel(item.triggerAtMs, nowMs)}",
                                                fontSize = 11.sp,
                                                color = Color(0xFF00ACC1)
                                            )
                                        }
                                    }
                                    Box(
                                        modifier = Modifier
                                            .size(28.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .clickable { onDeleteReminder(item.id) },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.DeleteOutline,
                                            contentDescription = "Delete",
                                            tint = Color(0xFF8E8E93),
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    val openMode = pickerModeOpen
    if (openMode != null) {
        ReminderWheelModal(
            initialMode = openMode,
            is24Hour = is24Hour,
            onConfirm = { title, triggerAtMs ->
                onAddReminder(title, triggerAtMs)
                pickerModeOpen = null
            },
            onDismiss = { pickerModeOpen = null }
        )
    }
}

private data class DateWheelEntry(
    val year: Int,
    val month: Int,
    val dayOfMonth: Int,
    val label: String,
    val shortLabel: String
)

@Composable
private fun ReminderWheelModal(
    initialMode: Int,
    is24Hour: Boolean,
    onConfirm: (title: String, triggerAtMs: Long) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var delayHours by remember { mutableIntStateOf(0) }
    var delayMinutes by remember { mutableIntStateOf(15) }
    var delaySeconds by remember { mutableIntStateOf(0) }

    val dateEntries = remember {
        val fmtShort = SimpleDateFormat("MMM d", Locale.ENGLISH)
        val fmtCard = SimpleDateFormat("MMM dd, yyyy", Locale.ENGLISH)
        List(365) { offset ->
            val cal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, offset) }
            val label = when (offset) {
                0 -> "Today"
                1 -> "Tomorrow"
                else -> fmtShort.format(cal.time)
            }
            DateWheelEntry(
                year = cal.get(Calendar.YEAR),
                month = cal.get(Calendar.MONTH),
                dayOfMonth = cal.get(Calendar.DAY_OF_MONTH),
                label = label,
                shortLabel = fmtCard.format(cal.time)
            )
        }
    }

    val initialTarget = remember {
        Calendar.getInstance().apply { add(Calendar.HOUR_OF_DAY, 1) }
    }
    val initialDayIdx = remember(dateEntries) {
        val y = initialTarget.get(Calendar.YEAR)
        val m = initialTarget.get(Calendar.MONTH)
        val d = initialTarget.get(Calendar.DAY_OF_MONTH)
        dateEntries.indexOfFirst { it.year == y && it.month == m && it.dayOfMonth == d }.coerceAtLeast(0)
    }

    var dayIdx by remember { mutableIntStateOf(initialDayIdx) }
    var pickedHour24 by remember { mutableIntStateOf(initialTarget.get(Calendar.HOUR_OF_DAY)) }
    var pickedMinute by remember { mutableIntStateOf(initialTarget.get(Calendar.MINUTE)) }

    var note by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    // Manual typing buffers synced with wheels (preserve partial input while focused)
    var focusedField by remember { mutableStateOf<String?>(null) }
    var hrText by remember { mutableStateOf("00") }
    var minText by remember { mutableStateOf("15") }
    var secText by remember { mutableStateOf("00") }
    LaunchedEffect(delayHours, focusedField) {
        if (focusedField != "hr") hrText = delayHours.toString().padStart(2, '0')
    }
    LaunchedEffect(delayMinutes, focusedField) {
        if (focusedField != "min") minText = delayMinutes.toString().padStart(2, '0')
    }
    LaunchedEffect(delaySeconds, focusedField) {
        if (focusedField != "sec") secText = delaySeconds.toString().padStart(2, '0')
    }

    var dtHrText by remember {
        val initH = if (is24Hour) pickedHour24 else ((pickedHour24 % 12).let { if (it == 0) 12 else it })
        mutableStateOf(initH.toString().padStart(2, '0'))
    }
    var dtMinText by remember { mutableStateOf(pickedMinute.toString().padStart(2, '0')) }
    LaunchedEffect(pickedHour24, is24Hour, focusedField) {
        if (focusedField != "dtHr") {
            val displayH = if (is24Hour) pickedHour24 else ((pickedHour24 % 12).let { if (it == 0) 12 else it })
            dtHrText = displayH.toString().padStart(2, '0')
        }
    }
    LaunchedEffect(pickedMinute, focusedField) {
        if (focusedField != "dtMin") {
            dtMinText = pickedMinute.toString().padStart(2, '0')
        }
    }

    val delayPreviewMs = remember(delayHours, delayMinutes, delaySeconds) {
        System.currentTimeMillis() + (delayHours * 3600L + delayMinutes * 60L + delaySeconds) * 1000L
    }

    val hour12Idx = ((pickedHour24 % 12) + 11) % 12
    val periodIdx = if (pickedHour24 >= 12) 1 else 0

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xB8000000))
                .clickable(onClick = onDismiss)
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 390.dp)
                    .clip(RoundedCornerShape(28.dp))
                    .background(Color(0xFF101012))
                    .border(1.dp, Color(0x20FFFFFF), RoundedCornerShape(28.dp))
                    .clickable(enabled = false) {}
                    .padding(horizontal = 20.dp, vertical = 18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (initialMode == 0) "After Time" else "Date & Time",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF222226))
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

                // Minimal Dark Drum Wheel Picker
                if (initialMode == 0) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        WheelColumn(
                            label = "HRS",
                            items = Hours24Items,
                            selectedIndex = delayHours,
                            onChange = {
                                delayHours = it
                                errorMsg = null
                            },
                            modifier = Modifier.weight(1f)
                        )
                        WheelColumn(
                            label = "MIN",
                            items = SixtyItems,
                            selectedIndex = delayMinutes,
                            onChange = {
                                delayMinutes = it
                                errorMsg = null
                            },
                            modifier = Modifier.weight(1f)
                        )
                        WheelColumn(
                            label = "SEC",
                            items = SixtyItems,
                            selectedIndex = delaySeconds,
                            onChange = {
                                delaySeconds = it
                                errorMsg = null
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        WheelColumn(
                            label = "DATE",
                            items = dateEntries.map { it.label },
                            selectedIndex = dayIdx,
                            loop = false,
                            onChange = {
                                dayIdx = it
                                errorMsg = null
                            },
                            modifier = Modifier.weight(1.4f)
                        )
                        WheelColumn(
                            label = "HR",
                            items = if (is24Hour) Hours24Items else Hours12Items,
                            selectedIndex = if (is24Hour) pickedHour24 else hour12Idx,
                            onChange = { idx ->
                                if (is24Hour) {
                                    pickedHour24 = idx
                                } else {
                                    val h12 = (idx + 1) % 12
                                    pickedHour24 = if (periodIdx == 1) h12 + 12 else h12
                                }
                                errorMsg = null
                            },
                            modifier = Modifier.weight(0.9f)
                        )
                        WheelColumn(
                            label = "MIN",
                            items = SixtyItems,
                            selectedIndex = pickedMinute,
                            onChange = {
                                pickedMinute = it
                                errorMsg = null
                            },
                            modifier = Modifier.weight(0.9f)
                        )
                        if (!is24Hour) {
                            WheelColumn(
                                label = "AM/PM",
                                items = PeriodItems,
                                selectedIndex = periodIdx,
                                loop = false,
                                onChange = { idx ->
                                    val h12 = pickedHour24 % 12
                                    pickedHour24 = if (idx == 1) h12 + 12 else h12
                                    errorMsg = null
                                },
                                modifier = Modifier.weight(0.75f)
                            )
                        }
                    }
                }

                // Direct typing + Note container
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFF1A1A1E))
                        .border(1.dp, Color(0x14FFFFFF), RoundedCornerShape(16.dp))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (initialMode == 0) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Keyboard,
                                    contentDescription = null,
                                    tint = Color(0xFF00ACC1),
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = "Type",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Color(0xFF8E8E93)
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                CompactNumericField(
                                    value = hrText,
                                    onFocusChange = { focused ->
                                        if (focused) {
                                            focusedField = "hr"
                                        } else {
                                            if (focusedField == "hr") focusedField = null
                                            hrText = delayHours.toString().padStart(2, '0')
                                        }
                                    },
                                    onValueChange = { raw ->
                                        val clean = raw.filter { it.isDigit() }.take(2)
                                        hrText = clean
                                        clean.toIntOrNull()?.let {
                                            delayHours = it.coerceIn(0, 23)
                                            errorMsg = null
                                        }
                                    }
                                )
                                Text(text = ":", color = Color(0xFF6E6E73), fontWeight = FontWeight.Bold)
                                CompactNumericField(
                                    value = minText,
                                    onFocusChange = { focused ->
                                        if (focused) {
                                            focusedField = "min"
                                        } else {
                                            if (focusedField == "min") focusedField = null
                                            minText = delayMinutes.toString().padStart(2, '0')
                                        }
                                    },
                                    onValueChange = { raw ->
                                        val clean = raw.filter { it.isDigit() }.take(2)
                                        minText = clean
                                        clean.toIntOrNull()?.let {
                                            delayMinutes = it.coerceIn(0, 59)
                                            errorMsg = null
                                        }
                                    }
                                )
                                Text(text = ":", color = Color(0xFF6E6E73), fontWeight = FontWeight.Bold)
                                CompactNumericField(
                                    value = secText,
                                    onFocusChange = { focused ->
                                        if (focused) {
                                            focusedField = "sec"
                                        } else {
                                            if (focusedField == "sec") focusedField = null
                                            secText = delaySeconds.toString().padStart(2, '0')
                                        }
                                    },
                                    onValueChange = { raw ->
                                        val clean = raw.filter { it.isDigit() }.take(2)
                                        secText = clean
                                        clean.toIntOrNull()?.let {
                                            delaySeconds = it.coerceIn(0, 59)
                                            errorMsg = null
                                        }
                                    }
                                )
                            }
                        }
                    } else {
                        val activeEntry = dateEntries[dayIdx]
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color(0xFF26262B))
                                    .border(1.dp, Color(0x18FFFFFF), RoundedCornerShape(10.dp))
                                    .clickable {
                                        DatePickerDialog(
                                            context,
                                            { _, year, month, day ->
                                                val matchIdx = dateEntries.indexOfFirst {
                                                    it.year == year && it.month == month && it.dayOfMonth == day
                                                }
                                                if (matchIdx >= 0) {
                                                    dayIdx = matchIdx
                                                    errorMsg = null
                                                }
                                            },
                                            activeEntry.year,
                                            activeEntry.month,
                                            activeEntry.dayOfMonth
                                        ).apply {
                                            datePicker.minDate = System.currentTimeMillis() - 1000L
                                        }.show()
                                    }
                                    .padding(horizontal = 10.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CalendarToday,
                                    contentDescription = "Date",
                                    tint = Color(0xFF00ACC1),
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = activeEntry.shortLabel,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Color.White
                                )
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                CompactNumericField(
                                    value = dtHrText,
                                    onFocusChange = { focused ->
                                        if (focused) {
                                            focusedField = "dtHr"
                                        } else {
                                            if (focusedField == "dtHr") focusedField = null
                                            val displayH = if (is24Hour) pickedHour24 else ((pickedHour24 % 12).let { if (it == 0) 12 else it })
                                            dtHrText = displayH.toString().padStart(2, '0')
                                        }
                                    },
                                    onValueChange = { raw ->
                                        val clean = raw.filter { it.isDigit() }.take(2)
                                        dtHrText = clean
                                        clean.toIntOrNull()?.let { v ->
                                            if (is24Hour) {
                                                pickedHour24 = v.coerceIn(0, 23)
                                            } else {
                                                val h12 = v.coerceIn(1, 12) % 12
                                                pickedHour24 = if (periodIdx == 1) h12 + 12 else h12
                                            }
                                            errorMsg = null
                                        }
                                    }
                                )
                                Text(text = ":", color = Color(0xFF6E6E73), fontWeight = FontWeight.Bold)
                                CompactNumericField(
                                    value = dtMinText,
                                    onFocusChange = { focused ->
                                        if (focused) {
                                            focusedField = "dtMin"
                                        } else {
                                            if (focusedField == "dtMin") focusedField = null
                                            dtMinText = pickedMinute.toString().padStart(2, '0')
                                        }
                                    },
                                    onValueChange = { raw ->
                                        val clean = raw.filter { it.isDigit() }.take(2)
                                        dtMinText = clean
                                        clean.toIntOrNull()?.let {
                                            pickedMinute = it.coerceIn(0, 59)
                                            errorMsg = null
                                        }
                                    }
                                )
                                if (!is24Hour) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(Color(0xFF26262B))
                                            .border(1.dp, Color(0x18FFFFFF), RoundedCornerShape(8.dp))
                                            .clickable {
                                                val h12 = pickedHour24 % 12
                                                pickedHour24 = if (periodIdx == 1) h12 else h12 + 12
                                                errorMsg = null
                                            }
                                            .padding(horizontal = 8.dp, vertical = 6.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = PeriodItems[periodIdx],
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = Color(0xFF00ACC1)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    OutlinedTextField(
                        value = note,
                        onValueChange = { if (it.length <= 48) note = it },
                        placeholder = {
                            Text(
                                text = "Reminder note (optional)",
                                fontSize = 13.sp,
                                color = Color(0xFF7C7C82)
                            )
                        },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedContainerColor = Color(0xFF26262B),
                            unfocusedContainerColor = Color(0xFF26262B),
                            focusedBorderColor = Color(0xFF00ACC1),
                            unfocusedBorderColor = Color(0x14FFFFFF),
                            cursorColor = Color(0xFF00ACC1)
                        )
                    )
                }

                if (initialMode == 0 && (delayHours + delayMinutes + delaySeconds > 0) && errorMsg == null) {
                    Text(
                        text = "Rings ${formatTargetLabel(delayPreviewMs, is24Hour)}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF00ACC1),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                if (errorMsg != null) {
                    Text(
                        text = errorMsg.orEmpty(),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFFFF5252),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0xFF00ACC1))
                        .clickable {
                            errorMsg = null
                            val triggerAtMs = if (initialMode == 0) {
                                val totalSecs = delayHours * 3600L + delayMinutes * 60L + delaySeconds
                                if (totalSecs <= 0L) {
                                    errorMsg = "Choose at least 1 second ahead."
                                    return@clickable
                                }
                                System.currentTimeMillis() + totalSecs * 1000L
                            } else {
                                val entry = dateEntries[dayIdx]
                                val targetMs = Calendar.getInstance().apply {
                                    set(entry.year, entry.month, entry.dayOfMonth, pickedHour24, pickedMinute, 0)
                                    set(Calendar.MILLISECOND, 0)
                                }.timeInMillis
                                if (targetMs <= System.currentTimeMillis() + 5000L) {
                                    errorMsg = "Selected date & time must be in the future."
                                    return@clickable
                                }
                                targetMs
                            }
                            onConfirm(note.trim().ifBlank { "Reminder" }, triggerAtMs)
                        }
                        .padding(vertical = 11.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Set Reminder",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )
                }
            }
        }
    }
}

@Composable
private fun CompactNumericField(
    value: String,
    onFocusChange: (Boolean) -> Unit = {},
    onValueChange: (String) -> Unit
) {
    Box(
        modifier = Modifier
            .width(40.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(Color(0xFF26262B))
            .border(1.dp, Color(0x18FFFFFF), RoundedCornerShape(8.dp))
            .padding(vertical = 6.dp, horizontal = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            cursorBrush = SolidColor(Color(0xFF00ACC1)),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            textStyle = TextStyle(
                color = Color.White,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center
            ),
            modifier = Modifier
                .fillMaxWidth()
                .onFocusChanged { onFocusChange(it.isFocused) }
        )
    }
}

@Composable
private fun WheelColumn(
    label: String,
    items: List<String>,
    selectedIndex: Int,
    onChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    loop: Boolean = true
) {
    val itemHeight = 44.dp
    val count = items.size.coerceAtLeast(1)
    val virtualCount = if (loop) count * 400 else count
    val baseOffset = if (loop) count * 200 else 0
    val initialVirtualIndex = (baseOffset + selectedIndex.coerceIn(0, count - 1))

    val listState = rememberLazyListState(initialFirstVisibleItemIndex = initialVirtualIndex)
    val flingBehavior = rememberSnapFlingBehavior(lazyListState = listState)
    val coroutineScope = rememberCoroutineScope()
    val latestOnChange by rememberUpdatedState(onChange)
    var lastWheelEmitted by remember { mutableIntStateOf(selectedIndex.coerceIn(0, count - 1)) }
    var isProgrammaticScroll by remember { mutableStateOf(false) }

    val centerVirtualIndex by remember {
        derivedStateOf {
            val layoutInfo = listState.layoutInfo
            val viewportCenter = (layoutInfo.viewportStartOffset + layoutInfo.viewportEndOffset) / 2
            layoutInfo.visibleItemsInfo.minByOrNull { item ->
                abs((item.offset + item.size / 2) - viewportCenter)
            }?.index ?: listState.firstVisibleItemIndex
        }
    }

    LaunchedEffect(listState) {
        snapshotFlow { centerVirtualIndex }
            .distinctUntilChanged()
            .collect { vIdx ->
                if (!isProgrammaticScroll) {
                    val norm = ((vIdx % count) + count) % count
                    lastWheelEmitted = norm
                    latestOnChange(norm)
                }
            }
    }

    // Sync external edits (e.g. from rapid typing fields) smoothly even across back-to-back keystrokes
    LaunchedEffect(selectedIndex) {
        val targetNorm = selectedIndex.coerceIn(0, count - 1)
        if (targetNorm != lastWheelEmitted) {
            lastWheelEmitted = targetNorm
            val currentVirtual = centerVirtualIndex
            val currentNorm = ((currentVirtual % count) + count) % count
            if (currentNorm != targetNorm) {
                val targetVirtual = if (loop) {
                    var delta = targetNorm - currentNorm
                    if (delta > count / 2) delta -= count
                    if (delta < -count / 2) delta += count
                    (currentVirtual + delta).coerceIn(0, virtualCount - 1)
                } else {
                    targetNorm
                }
                isProgrammaticScroll = true
                try {
                    listState.animateScrollToItem(targetVirtual)
                } finally {
                    isProgrammaticScroll = false
                }
            }
        }
    }

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = label,
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 1.2.sp,
            color = Color(0xFF6E6E73),
            modifier = Modifier.padding(bottom = 4.dp)
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(itemHeight * 5)
        ) {
            LazyColumn(
                state = listState,
                flingBehavior = flingBehavior,
                contentPadding = PaddingValues(vertical = itemHeight * 2),
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                items(virtualCount) { index ->
                    val norm = ((index % count) + count) % count
                    val dist by remember {
                        derivedStateOf {
                            val layoutInfo = listState.layoutInfo
                            val info = layoutInfo.visibleItemsInfo.firstOrNull { it.index == index }
                            if (info == null || info.size <= 0) {
                                3f
                            } else {
                                val vpCenter = (layoutInfo.viewportStartOffset + layoutInfo.viewportEndOffset) / 2f
                                val itemCenter = info.offset + info.size / 2f
                                (abs(itemCenter - vpCenter) / info.size.toFloat()).coerceIn(0f, 3f)
                            }
                        }
                    }

                    val scale = (1f - dist * 0.21f).coerceAtLeast(0.56f)
                    val alphaVal = (1f - (dist / 2.65f).pow(1.35f)).coerceIn(0f, 1f)
                    val textColor = when {
                        dist < 0.45f -> Color.White
                        dist < 1.45f -> Color(0xFF8E8E93)
                        else -> Color(0xFF4A4A50)
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(itemHeight)
                            .clickable {
                                coroutineScope.launch {
                                    listState.animateScrollToItem(index)
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = items[norm],
                            fontSize = 28.sp,
                            fontWeight = if (dist < 0.45f) FontWeight.Medium else FontWeight.Normal,
                            color = textColor,
                            maxLines = 1,
                            modifier = Modifier.graphicsLayer {
                                scaleX = scale
                                scaleY = scale
                                alpha = alphaVal
                            }
                        )
                    }
                }
            }

            // Soft top & bottom fade masks
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(42.dp)
                    .align(Alignment.TopCenter)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color(0xEB101012), Color.Transparent)
                        )
                    )
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(42.dp)
                    .align(Alignment.BottomCenter)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Transparent, Color(0xEB101012))
                        )
                    )
            )
        }
    }
}

@Composable
fun ReminderAlertOverlay(
    reminder: ReminderItem?,
    is24Hour: Boolean,
    onSnooze: (id: String) -> Unit,
    onDismiss: (id: String) -> Unit
) {
    if (reminder == null) return

    Dialog(
        onDismissRequest = { onDismiss(reminder.id) },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.85f)
                .widthIn(max = 340.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(Color(0xFF18181B))
                .border(1.dp, Color(0x24FFFFFF), RoundedCornerShape(24.dp))
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0x2600ACC1)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.NotificationsActive,
                    contentDescription = null,
                    tint = Color(0xFF00ACC1),
                    modifier = Modifier.size(24.dp)
                )
            }
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "REMINDER",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.4.sp,
                    color = Color(0xFF00ACC1)
                )
                Text(
                    text = reminder.title,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = formatTargetLabel(reminder.triggerAtMs, is24Hour),
                    fontSize = 12.sp,
                    color = Color(0xFF8E8E93)
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF28282C))
                        .clickable { onSnooze(reminder.id) }
                        .padding(vertical = 11.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "+10m Snooze",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFFE5E5EA)
                    )
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF00ACC1))
                        .clickable { onDismiss(reminder.id) }
                        .padding(vertical = 11.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Dismiss",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )
                }
            }
        }
    }
}
