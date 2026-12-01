@file:Suppress("NewApi")
package com.example.kinetic

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.border
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.WaterDrop
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.Environment
import android.widget.Toast
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import com.example.kinetic.ui.theme.AquaTier
import com.example.kinetic.ui.theme.DialTrackDark
import com.example.kinetic.ui.theme.DialTrackLight
import com.example.kinetic.ui.theme.JetBrainsMono
import com.example.kinetic.ui.theme.TanGoldDial
import com.example.kinetic.ui.theme.EncodeSansSemiExpanded
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kinetic.ui.components.AppGlassCard
import com.example.kinetic.ui.components.MicroLabel
import com.example.kinetic.ui.theme.AppPalette
import com.example.kinetic.ui.theme.buttonBg
import com.example.kinetic.ui.theme.buttonText
import com.example.kinetic.ui.theme.appPalette
import androidx.glance.appwidget.updateAll
import androidx.lifecycle.compose.LifecycleResumeEffect
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.File
import kotlin.math.cos
import kotlin.math.sin
import com.example.kinetic.ui.theme.*


// ═══════════════════════════════════════════════════════════════
//  HIDRATARE ZILNICĂ — redesign Volcanic (mockup Water Intake Tracker)
//  Cadran circular + reminder „următorul pahar" + alimentare rapidă
//  one-tap + Jurnal Orar cu context + export CSV + notificări smart.
// ═══════════════════════════════════════════════════════════════

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WaterTrackingScreen(
    isDark: Boolean = isSystemInDarkTheme(),
    preferencesManager: PreferencesManager,
    strings: Strings,
    paddingValues: PaddingValues
) {
    val p = appPalette(isDark)
    val hydroBackground = if (isDark) Color(0xFF090A0C) else Color(0xFFF4F3EF)
    val hydroSurface = if (isDark) Color(0xFF141619) else Color(0xFFFFFFFF)
    val hydroSurfaceRaised = if (isDark) Color(0xFF202326) else Color(0xFFEAEAE5)
    val hydroText = if (isDark) Color(0xFFF5F4F1) else Color(0xFF171D1B)
    val hydroMuted = if (isDark) Color(0xFFA5AAA9) else Color(0xFF68716E)
    val hydroBorder = if (isDark) Color(0xFF303436) else Color(0xFFD8DCD7)
    var todayWaterMl by remember { mutableIntStateOf(preferencesManager.getTodayWaterMl()) }
    val waterGoal = preferencesManager.getWaterGoalMl()
    var customMl by remember { mutableStateOf("") }
    var waterHistory by remember { mutableStateOf(preferencesManager.getWaterHistory7Days()) }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var waterLog by remember { mutableStateOf(WaterLogStore.today(context)) }
    var alarms by remember { mutableStateOf(preferencesManager.getWaterReminders()) }
    var remindersEnabled by remember { mutableStateOf(alarms.any { it.enabled }) }

    // Re-read the stored water when the app comes back to the foreground, so water
    // added from the home-screen widget shows up here instantly (no restart needed).
    LifecycleResumeEffect(Unit) {
        todayWaterMl = preferencesManager.getTodayWaterMl()
        waterHistory = preferencesManager.getWaterHistory7Days()
        waterLog = WaterLogStore.today(context)
        onPauseOrDispose { }
    }

    val isComplete = todayWaterMl >= waterGoal
    val percentComplete = if (waterGoal > 0) ((todayWaterMl.toFloat() / waterGoal) * 100).toInt().coerceAtMost(100) else 0
    val waterStreak = preferencesManager.getWaterStreakDays()

    // Tick la fiecare minut, aliniat pe granița minutului: markerul de ritm și textul
    // de pace înaintează singure, fără nicio acțiune în pagină.
    var minuteTick by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(60_000L - (System.currentTimeMillis() % 60_000L))
            minuteTick = System.currentTimeMillis()
        }
    }
    // „Unde ar trebui să fii acum": fereastra activă 07:00–22:00, aceeași ca mementourile.
    val dayProgress = remember(todayWaterMl, minuteTick) {
        val cal = java.util.Calendar.getInstance()
        val minutes = cal.get(java.util.Calendar.HOUR_OF_DAY) * 60 + cal.get(java.util.Calendar.MINUTE)
        ((minutes - 7 * 60).toFloat() / ((22 - 7) * 60).toFloat()).coerceIn(0f, 1f)
    }
    val waterFraction = if (waterGoal > 0) todayWaterMl.toFloat() / waterGoal else 0f
    val paceDelta = (todayWaterMl - waterGoal * dayProgress).toInt()
    val paceColor = when {
        paceDelta >= 100 -> AquaTier
        paceDelta <= -100 -> p.tt
        else -> p.ts
    }
    val paceLabel = when {
        paceDelta >= 100 -> "${strings.challengePaceAhead} +$paceDelta ${strings.ml}"
        paceDelta <= -100 -> "${strings.challengePaceBehind} $paceDelta ${strings.ml}"
        else -> strings.challengePaceOn
    }
    val avg7 = if (waterHistory.isNotEmpty()) waterHistory.sumOf { it.second } / waterHistory.size else 0
    val best7 = waterHistory.maxOfOrNull { it.second } ?: 0

    // Următorul memento activ (ora următoare din zi, altfel primul de mâine).
    val nextReminderMin = remember(alarms, minuteTick) {
        val enabled = alarms.filter { it.enabled }.map { it.hour * 60 + it.minute }.sorted()
        if (enabled.isEmpty()) null else {
            val now = java.util.Calendar.getInstance()
            val nowMin = now.get(java.util.Calendar.HOUR_OF_DAY) * 60 + now.get(java.util.Calendar.MINUTE)
            enabled.firstOrNull { it > nowMin } ?: enabled.first()
        }
    }

    // Etapa hidrică din mockup: <35% scăzut, <70% moderat, restul optim.
    val stageAccent = when {
        percentComplete >= 70 -> AquaTier
        percentComplete >= 35 -> TanGoldDial
        else -> com.example.kinetic.ui.theme.Ember
    }
    val stageText = when {
        percentComplete >= 70 -> strings.waterStageOptimal
        percentComplete >= 35 -> strings.waterStageMid
        else -> strings.waterStageLow
    }

    // „Următorul pahar" — ciclu inteligent la fiecare 90 min (mockup).
    val minutesNow = java.util.Calendar.getInstance().let {
        it.get(java.util.Calendar.HOUR_OF_DAY) * 60 + it.get(java.util.Calendar.MINUTE)
    }
    val nextGlassMin = if (isComplete) null else (((minutesNow / 90) + 1) * 90 - minutesNow).coerceIn(1, 90)

    var celebrationScale = remember { Animatable(1f) }
    var showGoalDialog by remember { mutableStateOf(false) }
    var goalInput by remember { mutableStateOf("") }

    var showTimePicker by remember { mutableStateOf(false) }
    var editingAlarmId by remember { mutableIntStateOf(-1) }
    var pickerHour by remember { mutableIntStateOf(9) }
    var pickerMinute by remember { mutableIntStateOf(0) }
    var lastAddedMl by remember { mutableIntStateOf(0) }
    var showRemindersSheet by remember { mutableStateOf(false) }
    var showCustomDialog by remember { mutableStateOf(false) }

    var selectedServing by remember { mutableIntStateOf(200) }
    var showAllLog by remember { mutableStateOf(false) }
    var exportMenuOpen by remember { mutableStateOf(false) }

    LaunchedEffect(isComplete) {
        if (isComplete && todayWaterMl == waterGoal) {
            repeat(3) {
                celebrationScale.animateTo(1.08f, tween(200))
                celebrationScale.animateTo(1f, tween(200))
            }
            try {
                val vibrator = context.getSystemService(Vibrator::class.java)
                if (android.os.Build.VERSION.SDK_INT >= 26) vibrator?.vibrate(VibrationEffect.createOneShot(200, VibrationEffect.DEFAULT_AMPLITUDE)) else @Suppress("DEPRECATION") vibrator?.vibrate(200)
            } catch (_: Exception) {}
        }
    }

    fun contextKeyForNow(): String {
        val hour = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)
        return when {
            hour < 6 -> "early_am"
            hour < 10 -> "morning"
            hour < 12 -> "general"
            hour < 14 -> "meal"
            hour < 17 -> "desk"
            hour < 21 -> "general"
            else -> "evening"
        }
    }

    val onAddWater: (Int) -> Unit = { ml ->
        preferencesManager.addWaterMl(ml)
        lastAddedMl = ml
        WaterLogStore.add(context, ml, contextKeyForNow())
        waterLog = WaterLogStore.today(context)
        todayWaterMl = preferencesManager.getTodayWaterMl()
        waterHistory = preferencesManager.getWaterHistory7Days()
        try {
            val vibrator = context.getSystemService(Vibrator::class.java)
            if (android.os.Build.VERSION.SDK_INT >= 26) vibrator?.vibrate(VibrationEffect.createOneShot(50, VibrationEffect.DEFAULT_AMPLITUDE)) else @Suppress("DEPRECATION") vibrator?.vibrate(50)
        } catch (_: Exception) {}
        scope.launch {
            try {
                KineticGlanceWidget().updateAll(context)
            } catch (_: Exception) {}
        }
    }

    val onUndoWater: () -> Unit = {
        if (lastAddedMl > 0) {
            val toRemove = lastAddedMl.coerceAtMost(todayWaterMl)
            val newTotal = (todayWaterMl - toRemove).coerceAtLeast(0)
            val todayKey = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US).format(java.util.Date())
            val prefs = context.getSharedPreferences("kinetic_prefs_${preferencesManager.getCurrentUserId()}", android.content.Context.MODE_PRIVATE)
            prefs.edit().putInt("water_$todayKey", newTotal).apply()
            WaterLogStore.removeLatest(context, toRemove)
            waterLog = WaterLogStore.today(context)
            todayWaterMl = preferencesManager.getTodayWaterMl()
            waterHistory = preferencesManager.getWaterHistory7Days()
            lastAddedMl = 0
            scope.launch {
                try {
                    KineticGlanceWidget().updateAll(context)
                } catch (_: Exception) {}
            }
        }
    }

    val onExportLog: () -> Unit = {
        try {
            val fileName = "Kinetic_Hydration_Log.csv"
            val csv = buildString {
                append("time,ml,context\n")
                waterLog.forEach { e ->
                    val t = java.text.SimpleDateFormat("HH:mm", java.util.Locale.US)
                        .format(java.util.Date(e.timestamp))
                    append("${t},${e.ml},${e.contextKey}\n")
                }
            }
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
                // Scoped storage: scriem prin MediaStore, direct în Downloads.
                val values = android.content.ContentValues().apply {
                    put(android.provider.MediaStore.MediaColumns.DISPLAY_NAME, fileName)
                    put(android.provider.MediaStore.MediaColumns.MIME_TYPE, "text/csv")
                    put(
                        android.provider.MediaStore.MediaColumns.RELATIVE_PATH,
                        Environment.DIRECTORY_DOWNLOADS
                    )
                }
                val resolver = context.contentResolver
                resolver.delete(
                    android.provider.MediaStore.Downloads.EXTERNAL_CONTENT_URI,
                    "${android.provider.MediaStore.MediaColumns.DISPLAY_NAME} = ?",
                    arrayOf(fileName)
                )
                val uri = resolver.insert(
                    android.provider.MediaStore.Downloads.EXTERNAL_CONTENT_URI, values
                ) ?: error("MediaStore insert returned null")
                resolver.openOutputStream(uri)?.use { it.write(csv.toByteArray()) }
                    ?: error("MediaStore stream unavailable")
            } else {
                @Suppress("DEPRECATION")
                val downloads = Environment.getExternalStoragePublicDirectory(
                    Environment.DIRECTORY_DOWNLOADS
                )
                downloads.mkdirs()
                File(downloads, fileName).writeText(csv)
            }
            Toast.makeText(context, strings.waterExportToast, Toast.LENGTH_LONG).show()
        } catch (t: Throwable) {
            Toast.makeText(
                context,
                "${strings.waterExportError}: ${t.message ?: ""}",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    var visibleItems by remember { mutableIntStateOf(0) }
    LaunchedEffect(Unit) { visibleItems = 8 }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 22.dp, top = paddingValues.calculateTopPadding() + 12.dp, end = 22.dp, bottom = AppConstants.BOTTOM_NAV_PADDING + 24.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        Box(Modifier.size(48.dp).clip(CircleShape).background(hydroSurface).border(1.dp, hydroBorder, CircleShape).clickable { showRemindersSheet = true }, contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.Notifications, strings.waterSmartReminders, tint = if (remindersEnabled) hydroText else hydroMuted, modifier = Modifier.size(22.dp))
                        }
                    }
                    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                        Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.Center) {
                            Text(String.format(java.util.Locale.US, "%,d", todayWaterMl).replace(',', ','), fontFamily = EncodeSansSemiExpanded, fontWeight = FontWeight.Bold, fontSize = 50.sp, letterSpacing = (-1.5).sp, color = hydroText, maxLines = 1, softWrap = false)
                            Spacer(Modifier.width(7.dp))
                            Text(strings.ml, fontFamily = EncodeSansSemiExpanded, fontWeight = FontWeight.Bold, fontSize = 20.sp, color = HydrationBlue, modifier = Modifier.padding(bottom = 7.dp))
                        }
                        Text(
                            "of ${String.format(java.util.Locale.US, "%,d", waterGoal).replace(',', ',')} ${strings.ml}  ·  ${percentComplete}% completed",
                            fontSize = 14.sp, fontWeight = FontWeight.Medium, color = hydroMuted,
                            modifier = Modifier.clickable { goalInput = waterGoal.toString(); showGoalDialog = true }
                        )
                    }
                    Row(Modifier.fillMaxWidth().height(310.dp), verticalAlignment = Alignment.CenterVertically) {
                        TideVessel(
                            fraction = waterFraction,
                            isDark = isDark,
                            modifier = Modifier.weight(1f).fillMaxHeight()
                        )
                        Column(
                            Modifier.width(70.dp).fillMaxHeight().padding(vertical = 2.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            (4 downTo 0).forEach { step ->
                                val mark = (waterGoal * step / 4)
                                val isCurrentLevel = if (waterGoal > 0) kotlin.math.abs(mark - todayWaterMl) <= waterGoal / 8 else false
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(Modifier.width(9.dp).height(2.dp).background(if (isCurrentLevel) HydrationBlue else hydroMuted.copy(alpha = 0.5f)))
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        String.format(java.util.Locale.US, "%,d", mark).replace(',', ','),
                                        fontSize = 12.sp,
                                        fontWeight = if (isCurrentLevel) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isCurrentLevel) HydrationBlue else hydroMuted,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(strings.servingLabel, fontFamily = EncodeSansSemiExpanded, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.8.sp, color = hydroMuted)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        listOf(100, 200, 300).forEach { amount ->
                            val selected = selectedServing == amount
                            val bg by animateColorAsState(if (selected) p.ac.copy(alpha = if (isDark) 0.18f else 0.12f) else hydroSurface, animationSpec = tween(220), label = "serving-bg-${amount}")
                            val border by animateColorAsState(if (selected) p.ac else hydroBorder, animationSpec = tween(220), label = "serving-border-${amount}")
                            val fg by animateColorAsState(if (selected) p.ac else hydroMuted, animationSpec = tween(220), label = "serving-fg-${amount}")
                            Box(Modifier.weight(1f).height(48.dp).clip(RoundedCornerShape(16.dp)).background(bg).border(1.5.dp, border, RoundedCornerShape(16.dp)).clickable { selectedServing = amount }, contentAlignment = Alignment.Center) {
                                Text("${amount} ${strings.ml}", fontFamily = EncodeSansSemiExpanded, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = fg)
                            }
                        }
                    }
                    Row(Modifier.fillMaxWidth().height(66.dp).clip(RoundedCornerShape(22.dp)).background(Brush.horizontalGradient(listOf(p.ac, if (isDark) EmberDark else Ember))), verticalAlignment = Alignment.CenterVertically) {
                        Row(Modifier.weight(1f).fillMaxHeight().clickable { onAddWater(selectedServing) }.padding(horizontal = 18.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.WaterDrop, null, tint = Color.White, modifier = Modifier.size(25.dp))
                            Spacer(Modifier.width(12.dp))
                            Text("${strings.drinkLabel} $selectedServing ${strings.ml}", fontFamily = EncodeSansSemiExpanded, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = Color.White, maxLines = 1)
                        }
                        Box(Modifier.padding(end = 8.dp).size(50.dp).clip(RoundedCornerShape(17.dp)).background(if (isDark) Color(0xFF06121B) else Color.White).clickable { customMl = ""; showCustomDialog = true }, contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.Add, strings.customMl, tint = p.ac, modifier = Modifier.size(27.dp))
                        }
                    }
                    if (lastAddedMl > 0) Text(strings.reset, color = hydroMuted, fontSize = 12.sp, modifier = Modifier.clip(RoundedCornerShape(20.dp)).clickable { onUndoWater() }.padding(horizontal = 10.dp, vertical = 6.dp))
                }
            }
            item {
                Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(25.dp)).background(hydroSurface).border(1.dp, hydroBorder, RoundedCornerShape(25.dp)).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(strings.rhythmLabel, modifier = Modifier.weight(1f), fontFamily = EncodeSansSemiExpanded, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = hydroText)
                        Text(
                            strings.waterLast7Days,
                            color = p.ac, fontSize = 13.sp, fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                        )
                    }
                    Text(strings.glassEveryHourTip, fontSize = 13.sp, color = hydroMuted)
                    TideRhythmCard(
                        waterHistory = waterHistory,
                        waterGoal = waterGoal,
                        accent = HydrationBlue,
                        muted = hydroMuted,
                        track = hydroBorder
                    )
                }
            }
        }
    }

    if (showRemindersSheet) {
        ModalBottomSheet(
            onDismissRequest = { showRemindersSheet = false },
            containerColor = p.sf,
            contentColor = p.tp,
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp)
                    .padding(bottom = 28.dp)
            ) {
                    AppGlassCard(p = p, cornerRadius = 14.dp, contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.Notifications, null,
                                tint = p.tt,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(10.dp))
                            Column(Modifier.weight(1f)) {
                                MicroLabel("SISTEM KINETIC", color = p.ts)
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    strings.waterSmartReminders,
                                    fontFamily = EncodeSansSemiExpanded,
                                    fontSize = 12.sp,
                                    color = p.ts
                                )
                            }
                            Switch(
                                checked = remindersEnabled,
                                onCheckedChange = { on ->
                                    remindersEnabled = on
                                    if (on) {
                                        // Smart schedule: TOATE orele exacte la fiecare 90 min,
                                        // de la 07:00 până la 22:00 inclusiv — apar în lista de reminders.
                                        // 07:00, 08:30, 10:00, 11:30, 13:00, 14:30, 16:00,
                                        // 17:30, 19:00, 20:30, 22:00
                                        val slots = buildList {
                                            var minutes = 7 * 60
                                            while (minutes <= 22 * 60) {
                                                add(minutes / 60 to minutes % 60)
                                                minutes += 90
                                            }
                                        }
                                        val slotSet = slots.map { it.first * 60 + it.second }.toSet()
                                        // Curăță reminderele reziduale care nu sunt pe grila de 90 min
                                        // (ex: vechiul 09:00 creat de logica anterioară)
                                        preferencesManager.getWaterReminders().forEach {
                                            if ((it.hour * 60 + it.minute) !in slotSet) {
                                                preferencesManager.deleteWaterReminder(it.id)
                                            }
                                        }
                                        val existing = slotSet  // sloturile care urmează să existe
                                        val current = preferencesManager.getWaterReminders()
                                            .map { it.hour * 60 + it.minute }.toSet()
                                        slots.forEach { (h, m) ->
                                            if ((h * 60 + m) !in current) {
                                                preferencesManager.addWaterReminder(h, m)
                                            }
                                        }
                                        // Reactivează sloturile care fuseseră dezactivate
                                        preferencesManager.getWaterReminders().forEach {
                                            if (!it.enabled) preferencesManager.toggleWaterReminder(it.id, true)
                                        }
                                        WaterReminderReceiver().scheduleAllEnabledAlarms(context)
                                    } else {
                                        preferencesManager.getWaterReminders().forEach {
                                            preferencesManager.toggleWaterReminder(it.id, false)
                                        }
                                        WaterReminderReceiver().cancelAllAlarms(context)
                                    }
                                    alarms = preferencesManager.getWaterReminders()
                                },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.White,
                                    checkedTrackColor = p.ac,
                                    uncheckedThumbColor = p.ts,
                                    uncheckedTrackColor = p.ts.copy(alpha = 0.3f)
                                )
                            )
                        }
                    }

                    if (alarms.isNotEmpty()) {
                        Spacer(Modifier.height(12.dp))
                        alarms.forEachIndexed { index, alarm ->
                            if (index > 0) Spacer(Modifier.height(8.dp))
                            AlarmItem(
                                alarm = alarm,
                                p = p,
                                onEdit = {
                                    editingAlarmId = alarm.id
                                    pickerHour = alarm.hour
                                    pickerMinute = alarm.minute
                                    showTimePicker = true
                                },
                                onToggle = { enabled ->
                                    preferencesManager.toggleWaterReminder(alarm.id, enabled)
                                    alarms = preferencesManager.getWaterReminders()
                                    val receiver = WaterReminderReceiver()
                                    if (enabled) receiver.scheduleAlarm(context, alarm.id)
                                    else receiver.cancelAlarm(context, alarm.id)
                                },
                                onDelete = {
                                    preferencesManager.deleteWaterReminder(alarm.id)
                                    alarms = preferencesManager.getWaterReminders()
                                    WaterReminderReceiver().cancelAlarm(context, alarm.id)
                                }
                            )
                        }
                    }

                    Spacer(Modifier.height(8.dp))
                    AppGlassCard(
                        modifier = Modifier.fillMaxWidth().clickable {
                            editingAlarmId = -1
                            pickerHour = 9
                            pickerMinute = 0
                            showTimePicker = true
                        },
                        p = p,
                        cornerRadius = 12.dp,
                        contentPadding = PaddingValues(vertical = 14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Notifications, contentDescription = null, tint = p.ac, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(strings.reminder, fontFamily = EncodeSansSemiExpanded, fontWeight = FontWeight.SemiBold, fontSize = 12.sp, color = p.ac)
                        }
                    }
                            }
        }
    }

    if (showTimePicker) {
        var wheelHour by remember { mutableIntStateOf(pickerHour) }
        var wheelMinute by remember { mutableIntStateOf(pickerMinute) }

        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            containerColor = p.sf,
            titleContentColor = p.tp,
            textContentColor = p.ts,
            title = { Text(strings.selectTime, fontFamily = EncodeSansSemiExpanded, fontWeight = FontWeight.Bold) },
            text = {
                WheelTimePicker(
                    selectedHour = wheelHour,
                    selectedMinute = wheelMinute,
                    onHourChange = { wheelHour = it },
                    onMinuteChange = { wheelMinute = it },
                    accentColor = p.ac,
                    textPrimary = p.tp,
                    textSecondary = p.ts,
                    cardBg = p.sf
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (editingAlarmId >= 0) {
                            preferencesManager.updateWaterReminder(editingAlarmId, wheelHour, wheelMinute)
                        } else {
                            preferencesManager.addWaterReminder(wheelHour, wheelMinute)
                        }
                        alarms = preferencesManager.getWaterReminders()
                        remindersEnabled = alarms.any { it.enabled }
                        WaterReminderReceiver().scheduleAllEnabledAlarms(context)
                        showTimePicker = false
                    },
                    modifier = Modifier.background(buttonBg(isDark), RoundedCornerShape(12.dp)),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent, contentColor = buttonText(isDark)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(strings.confirm, fontFamily = EncodeSansSemiExpanded, color = buttonText(isDark), fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                if (editingAlarmId >= 0) {
                    TextButton(onClick = {
                        preferencesManager.deleteWaterReminder(editingAlarmId)
                        alarms = preferencesManager.getWaterReminders()
                        WaterReminderReceiver().cancelAlarm(context, editingAlarmId)
                        showTimePicker = false
                    }) {
                        Text(strings.delete, fontFamily = EncodeSansSemiExpanded, color = p.rs)
                    }
                }
                TextButton(onClick = { showTimePicker = false }) {
                    Text(strings.cancel, fontFamily = EncodeSansSemiExpanded, color = p.ts)
                }
            }
        )
    }

    if (showCustomDialog) {
        AlertDialog(
            onDismissRequest = { showCustomDialog = false },
            containerColor = p.sf,
            titleContentColor = p.tp,
            textContentColor = p.ts,
            title = { Text(strings.customMl, fontFamily = EncodeSansSemiExpanded, fontWeight = FontWeight.Bold) },
            text = {
                OutlinedTextField(
                    value = customMl,
                    onValueChange = { input ->
                        val filtered = input.filter { it.isDigit() }
                        if (filtered.length <= 4) customMl = filtered
                    },
                    placeholder = { Text(strings.customMl, color = p.ts, fontSize = 14.sp) },
                    textStyle = androidx.compose.ui.text.TextStyle(
                        color = p.tp,
                        fontFamily = JetBrainsMono,
                        fontWeight = FontWeight.Medium,
                        fontSize = 16.sp
                    ),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        unfocusedContainerColor = p.cr,
                        focusedContainerColor = p.acs,
                        unfocusedBorderColor = p.bd,
                        focusedBorderColor = p.ac.copy(alpha = 0.3f),
                        cursorColor = p.ac
                    ),
                    singleLine = true
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val v = customMl.toIntOrNull()
                        if (v != null && v in 1..5000) {
                            onAddWater(v)
                            customMl = ""
                            showCustomDialog = false
                        }
                    },
                    modifier = Modifier.background(buttonBg(isDark), RoundedCornerShape(12.dp)),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent, contentColor = buttonText(isDark)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(strings.confirm, fontFamily = EncodeSansSemiExpanded, color = buttonText(isDark), fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showCustomDialog = false }) {
                    Text(strings.cancel, fontFamily = EncodeSansSemiExpanded, color = p.ts)
                }
            }
        )
    }

    if (showGoalDialog) {
        AlertDialog(
            onDismissRequest = { showGoalDialog = false },
            containerColor = p.sf,
            titleContentColor = p.tp,
            textContentColor = p.ts,
            title = { Text(strings.editWaterGoal, fontFamily = EncodeSansSemiExpanded, fontWeight = FontWeight.Bold) },
            text = {
                OutlinedTextField(
                    value = goalInput,
                    onValueChange = { input ->
                        val filtered = input.filter { it.isDigit() }
                        if (filtered.length <= 4) goalInput = filtered
                    },
                    placeholder = { Text(strings.newWaterGoal, color = p.ts, fontSize = 14.sp) },
                    textStyle = androidx.compose.ui.text.TextStyle(
                        color = p.tp,
                        fontFamily = JetBrainsMono,
                        fontWeight = FontWeight.Medium,
                        fontSize = 16.sp
                    ),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        unfocusedContainerColor = p.cr,
                        focusedContainerColor = p.acs,
                        unfocusedBorderColor = p.bd,
                        focusedBorderColor = p.ac.copy(alpha = 0.3f),
                        cursorColor = p.ac
                    ),
                    singleLine = true
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val v = goalInput.toIntOrNull()
                        if (v != null && v in 100..10000) {
                            preferencesManager.setWaterGoalMl(v)
                            todayWaterMl = preferencesManager.getTodayWaterMl()
                            showGoalDialog = false
                        }
                    },
                    modifier = Modifier.background(buttonBg(isDark), RoundedCornerShape(12.dp)),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent, contentColor = buttonText(isDark)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(strings.confirm, fontFamily = EncodeSansSemiExpanded, color = buttonText(isDark), fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showGoalDialog = false }) {
                    Text(strings.cancel, fontFamily = EncodeSansSemiExpanded, color = p.ts)
                }
            }
        )
    }
}

// ═══════════════════════════════════════════════════════════════
//  Cadranul hidric — arc circular AquaTier cu track volcanic
// ═══════════════════════════════════════════════════════════════

@Composable
private fun WaterMetric(
    modifier: Modifier,
    label: String,
    value: String,
    valueColor: Color,
    labelColor: Color
) {
    Column(modifier.padding(horizontal = 10.dp)) {
        Text(
            value,
            fontFamily = JetBrainsMono,
            fontWeight = FontWeight.Medium,
            fontSize = 16.sp,
            color = valueColor
        )
        Spacer(Modifier.height(4.dp))
        Text(
            label,
            fontSize = 12.sp,
            letterSpacing = 0.8.sp,
            color = labelColor,
            // La 12sp „HYDRATION STREAK" nu încape pe un rând într-o treime de ecran;
            // două rânduri sunt mai bune decât „HYDRATION …".
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun TideVessel(fraction: Float, isDark: Boolean, modifier: Modifier = Modifier) {
    val wave by rememberInfiniteTransition(label = "tideWave").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(3600, easing = LinearEasing), RepeatMode.Restart),
        label = "tidePhase"
    )
    val animatedFill by animateFloatAsState(
        targetValue = fraction.coerceIn(0f, 1f),
        animationSpec = tween(900, easing = FastOutSlowInEasing),
        label = "tideFill"
    )
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Box(
            Modifier.fillMaxSize().background(
                Brush.radialGradient(
                    if (isDark) listOf(HydrationBlue.copy(alpha = 0.15f), Color.Transparent)
                    else listOf(HydrationBlue.copy(alpha = 0.12f), Color.Transparent)
                )
            )
        )
        Canvas(Modifier.fillMaxSize().padding(horizontal = 12.dp, vertical = 4.dp)) {
            val left = 4.dp.toPx()
            val right = size.width - 4.dp.toPx()
            val top = 5.dp.toPx()
            val bottom = size.height - 4.dp.toPx()
            val width = right - left
            val corner = 18.dp.toPx()
            val vessel = Path().apply {
                moveTo(left + corner, top)
                lineTo(right - corner, top)
                cubicTo(right - corner / 2, top, right, top + corner / 2, right, top + corner)
                lineTo(right, bottom - 52.dp.toPx())
                cubicTo(right, bottom - 22.dp.toPx(), right - width * 0.24f, bottom, left + width / 2f, bottom)
                cubicTo(left + width * 0.24f, bottom, left, bottom - 22.dp.toPx(), left, bottom - 52.dp.toPx())
                lineTo(left, top + corner)
                cubicTo(left, top + corner / 2, left + corner / 2, top, left + corner, top)
                close()
            }
            drawPath(
                vessel,
                color = if (isDark) Color(0xFF07161C).copy(alpha = 0.42f) else Color.White.copy(alpha = 0.38f)
            )

            if (animatedFill > 0.005f) {
                val surfaceY = bottom - (bottom - top) * animatedFill
                val amplitude = 5.dp.toPx()
                val wavePath = Path().apply {
                    moveTo(left, surfaceY)
                    val segments = 48
                    for (i in 0..segments) {
                        val x = left + width * i / segments
                        val y = surfaceY + sin((i.toFloat() / segments * 2f * Math.PI).toFloat() + wave * 2f * Math.PI.toFloat()) * amplitude
                        lineTo(x, y)
                    }
                    lineTo(right, bottom)
                    lineTo(left, bottom)
                    close()
                }
                clipPath(vessel) {
                    drawPath(
                        wavePath,
                        brush = Brush.verticalGradient(
                            colors = listOf(Color(0xFF67E8F9), HydrationBlue, Color(0xFF2878F0)),
                            startY = surfaceY - amplitude,
                            endY = bottom
                        )
                    )
                    val bubbles = listOf(0.32f to 0.77f, 0.64f to 0.64f, 0.48f to 0.88f, 0.76f to 0.82f)
                    bubbles.forEachIndexed { index, (xFraction, yFraction) ->
                        val y = top + (bottom - top) * yFraction
                        if (y >= surfaceY) {
                            drawCircle(
                                Color.White.copy(alpha = if (index % 2 == 0) 0.32f else 0.2f),
                                radius = (2.2f + index % 2) * density,
                                center = androidx.compose.ui.geometry.Offset(left + width * xFraction, y)
                            )
                        }
                    }
                }
            }
            drawPath(vessel, color = if (isDark) Color(0xFFAFD2DD).copy(alpha = 0.34f) else Color(0xFF426879).copy(alpha = 0.34f), style = Stroke(width = 1.5.dp.toPx()))
            val highlight = Path().apply {
                moveTo(left + 28.dp.toPx(), top + 50.dp.toPx())
                cubicTo(left + 16.dp.toPx(), top + 95.dp.toPx(), left + 16.dp.toPx(), bottom - 110.dp.toPx(), left + 34.dp.toPx(), bottom - 68.dp.toPx())
            }
            drawPath(highlight, color = Color.White.copy(alpha = if (isDark) 0.28f else 0.52f), style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round))
        }
    }
}

@Composable
private fun TideRhythmCard(
    waterHistory: List<Pair<String, Int>>,
    waterGoal: Int,
    accent: Color,
    muted: Color,
    track: Color
) {
    val safeGoal = waterGoal.coerceAtLeast(1)
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        waterHistory.takeLast(7).forEachIndexed { index, (day, ml) ->
            val isToday = index == waterHistory.takeLast(7).lastIndex
            val progress = (ml.toFloat() / safeGoal).coerceIn(0f, 1f)
            val animated by animateFloatAsState(progress, animationSpec = tween(700, easing = FastOutSlowInEasing), label = "tide-day-$index")
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Canvas(Modifier.size(36.dp)) {
                    val stroke = Stroke(width = 3.5.dp.toPx(), cap = StrokeCap.Round)
                    val inset = stroke.width / 2f
                    val arcSize = size.copy(width = size.width - stroke.width, height = size.height - stroke.width)
                    drawArc(track, -90f, 360f, false, androidx.compose.ui.geometry.Offset(inset, inset), arcSize, style = stroke)
                    drawArc(if (isToday) accent else accent.copy(alpha = 0.72f), -90f, 360f * animated, false, androidx.compose.ui.geometry.Offset(inset, inset), arcSize, style = stroke)
                }
                Text(day.take(1).uppercase(), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = if (isToday) Color.White else muted)
            }
        }
    }
}

@Composable
private fun HydrationDial(fraction: Float, trackColor: Color, progressColor: Color) {
    var started by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { started = true }
    val anim by animateFloatAsState(
        targetValue = if (started) fraction.coerceIn(0f, 1f) else 0f,
        animationSpec = tween(durationMillis = 1100, easing = EaseOutCubic),
        label = "hydrationDial"
    )
    Canvas(modifier = Modifier.size(164.dp)) {
        val stroke = Stroke(width = 14.dp.toPx(), cap = StrokeCap.Butt)
        val inset = stroke.width / 2 + 2f
        val arcSize = size.copy(size.width - inset * 2, size.height - inset * 2)
        val topLeft = androidx.compose.ui.geometry.Offset(inset, inset)
        val center = androidx.compose.ui.geometry.Offset(size.width / 2f, size.height / 2f)
        val radius = (size.minDimension - inset * 2) / 2f

        drawArc(
            color = trackColor,
            startAngle = 0f, sweepAngle = 360f, useCenter = false,
            style = stroke, size = arcSize, topLeft = topLeft
        )
        drawArc(
            color = progressColor,
            startAngle = -90f, sweepAngle = 360f * anim, useCenter = false,
            style = stroke, size = arcSize, topLeft = topLeft
        )
        // Cap rotund la vârful arcului
        if (anim > 0.01f) {
            val angle = Math.toRadians((270f + 360f * anim).toDouble())
            drawCircle(
                color = progressColor,
                radius = stroke.width / 2f,
                center = androidx.compose.ui.geometry.Offset(
                    (size.width / 2f + radius * cos(angle)).toFloat(),
                    (size.height / 2f + radius * sin(angle)).toFloat()
                )
            )
        }
    }
}

// ═══════════════════════════════════════════════════════════════
//  Jurnal Orar — rând cu icon contextual + oră + cantitate
// ═══════════════════════════════════════════════════════════════

@Composable
private fun HourlyLogRow(
    entry: WaterLogStore.WaterLogEntry,
    strings: Strings,
    p: AppPalette
) {
    val cal = java.util.Calendar.getInstance().apply { timeInMillis = entry.timestamp }
    val hhmm = "%02d:%02d".format(cal.get(java.util.Calendar.HOUR_OF_DAY), cal.get(java.util.Calendar.MINUTE))
    val ctxLabel = when (entry.contextKey) {
        "morning" -> strings.waterCtxMorningActivation
        "pre" -> strings.waterCtxPreWorkout
        "post" -> strings.waterCtxPostWorkout
        "workout" -> strings.waterCtxWorkout
        "meal" -> strings.waterCtxMeal
        "desk" -> strings.waterCtxDeskBreak
        "evening" -> strings.waterCtxEvening
        "early_am" -> strings.waterCtxEarlyAm
        else -> strings.waterCtxGeneral
    }
    // Iconita din Quick Refuel, dupa cantitate (custom -> pahar).
    val iconRes = when (entry.ml) {
        500 -> R.drawable.sport_bottle
        750 -> R.drawable.shaker
        else -> R.drawable.glass_of_water
    }
    Row(verticalAlignment = Alignment.CenterVertically) {
        Image(
            painter = painterResource(id = iconRes),
            contentDescription = null,
            modifier = Modifier.size(40.dp)
        )
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                hhmm,
                fontFamily = JetBrainsMono,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = p.tp
            )
            Text(
                ctxLabel,
                fontFamily = EncodeSansSemiExpanded,
                fontSize = 12.sp,
                color = p.ts
            )
        }
        Text(
            "+${entry.ml} ${strings.ml}",
            fontFamily = JetBrainsMono,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            color = AquaTier
        )
    }
}

@Composable
private fun HistoryCard(
    waterHistory: List<Pair<String, Int>>,
    waterGoal: Int,
    p: AppPalette,
    strings: Strings
) {
    Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                val maxMl = waterHistory.maxOfOrNull { it.second }?.coerceAtLeast(waterGoal) ?: waterGoal

                waterHistory.forEachIndexed { i, (dayName, ml) ->
                    val isToday = i == waterHistory.lastIndex
                    val barPct = (ml.toFloat() / maxMl).coerceIn(0.02f, 1f)
                    val animatedBar by animateFloatAsState(
                        targetValue = barPct,
                        animationSpec = tween(1200, easing = FastOutSlowInEasing),
                        label = "bar_$i"
                    )

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Zonă dedicată barelor: bara crește DOAR aici și nu poate
                        // acoperi niciodată eticheta zilei de sub ea.
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            contentAlignment = Alignment.BottomCenter
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(0.7f)
                                    .fillMaxHeight(animatedBar.coerceIn(0f, 1f))
                                    .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp, bottomStart = 3.dp, bottomEnd = 3.dp))
                                    .background(
                                        if (isToday) AquaTier
                                        else if (ml >= waterGoal) p.gn
                                        else AquaTier.copy(alpha = 0.3f)
                                    )
                            )
                        }

                        Spacer(Modifier.height(6.dp))

                        Text(
                            dayName,
                            fontFamily = EncodeSansSemiExpanded,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 0.3.sp,
                            color = if (isToday) AquaTier else p.ts
                        )
                    }
                }
            }

            val avg = waterHistory.sumOf { it.second } / waterHistory.size
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("${strings.average}: $avg ${strings.ml}", fontSize = 12.sp, color = p.ts, fontFamily = JetBrainsMono)
                Text("${strings.target}: $waterGoal ${strings.ml}", fontSize = 12.sp, color = p.ts, fontFamily = JetBrainsMono)
            }
    }
}


@Composable
private fun AlarmItem(
    alarm: WaterAlarm,
    p: AppPalette,
    onEdit: () -> Unit,
    onToggle: (Boolean) -> Unit,
    onDelete: () -> Unit
) {
    val context = LocalContext.current
    val strings = LanguageManager.getStrings(context)

    AppGlassCard(
        modifier = Modifier.fillMaxWidth(),
        p = p,
        cornerRadius = 14.dp,
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .background(if (alarm.enabled) p.acs else p.cr, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.Notifications, null,
                    tint = if (alarm.enabled) p.ac else p.ts.copy(alpha = 0.5f),
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(Modifier.width(14.dp))
            Column(
                modifier = Modifier.weight(1f).clickable { onEdit() }
            ) {
                Text(
                    "${alarm.hour.toString().padStart(2, '0')}:${alarm.minute.toString().padStart(2, '0')}",
                    fontFamily = JetBrainsMono,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (alarm.enabled) p.tp else p.ts.copy(alpha = 0.5f),
                    letterSpacing = 1.sp
                )
                Text(
                    strings.everyDay,
                    fontFamily = EncodeSansSemiExpanded,
                    fontSize = 12.sp,
                    color = if (alarm.enabled) p.ac else p.ts.copy(alpha = 0.4f)
                )
            }
            Switch(
                checked = alarm.enabled,
                onCheckedChange = { onToggle(it) },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = p.ac,
                    uncheckedThumbColor = p.ts,
                    uncheckedTrackColor = p.ts.copy(alpha = 0.3f)
                )
            )
        }
    }
}

// Wheel Time Picker
@Composable
private fun WheelTimePicker(
    selectedHour: Int,
    selectedMinute: Int,
    onHourChange: (Int) -> Unit,
    onMinuteChange: (Int) -> Unit,
    accentColor: Color,
    textPrimary: Color,
    textSecondary: Color,
    cardBg: Color
) {
    val context = LocalContext.current
    val vibrator = context.getSystemService(android.content.Context.VIBRATOR_SERVICE) as? android.os.Vibrator
    val coroutineScope = rememberCoroutineScope()

    var editingField by remember { mutableStateOf<String?>(null) }
    var inputText by remember { mutableStateOf("") }

    val hours = (0..23).toList()
    val minutes = (0..59).toList()

    val hourListState = rememberLazyListState(initialFirstVisibleItemIndex = selectedHour)
    val minuteListState = rememberLazyListState(initialFirstVisibleItemIndex = selectedMinute)

    var prevHour by remember { mutableIntStateOf(selectedHour) }
    var prevMinute by remember { mutableIntStateOf(selectedMinute) }

    fun vibrate() {
        try {
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                vibrator?.vibrate(android.os.VibrationEffect.createOneShot(15, android.os.VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                vibrator?.vibrate(15)
            }
        } catch (_: Exception) {}
    }

    LaunchedEffect(hourListState) {
        snapshotFlow { hourListState.firstVisibleItemIndex }.collect { index ->
            val clamped = index.coerceIn(0, 23)
            if (clamped != prevHour) {
                prevHour = clamped
                onHourChange(clamped)
                vibrate()
            }
        }
    }
    LaunchedEffect(minuteListState) {
        snapshotFlow { minuteListState.firstVisibleItemIndex }.collect { index ->
            val clamped = index.coerceIn(0, 59)
            if (clamped != prevMinute) {
                prevMinute = clamped
                onMinuteChange(clamped)
                vibrate()
            }
        }
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxWidth().height(280.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxWidth()
        ) {
            if (editingField == "hour") {
                BasicTextField(
                    value = inputText,
                    onValueChange = { text ->
                        if (text.length <= 2 && text.all { it.isDigit() }) {
                            inputText = text
                            val v = text.toIntOrNull()
                            if (v != null && v in 0..23) {
                                onHourChange(v)
                                coroutineScope.launch { hourListState.animateScrollToItem(v) }
                            }
                        }
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Next),
                    singleLine = true,
                    textStyle = TextStyle(fontSize = 48.sp, fontFamily = JetBrainsMono, fontWeight = FontWeight.Black, color = textPrimary),
                    cursorBrush = SolidColor(accentColor),
                    modifier = Modifier.width(80.dp),
                    decorationBox = { inner -> inner() }
                )
            } else {
                Text(
                    text = "%02d".format(selectedHour),
                    fontFamily = JetBrainsMono, fontSize = 48.sp, fontWeight = FontWeight.Black,
                    color = textPrimary,
                    modifier = Modifier.clickable { editingField = "hour"; inputText = "%02d".format(selectedHour) }
                )
            }
            Text(text = " : ", fontFamily = JetBrainsMono, fontSize = 48.sp, fontWeight = FontWeight.Black, color = accentColor)
            if (editingField == "minute") {
                BasicTextField(
                    value = inputText,
                    onValueChange = { text ->
                        if (text.length <= 2 && text.all { it.isDigit() }) {
                            inputText = text
                            val v = text.toIntOrNull()
                            if (v != null && v in 0..59) {
                                onMinuteChange(v)
                                coroutineScope.launch { minuteListState.animateScrollToItem(v) }
                            }
                        }
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
                    singleLine = true,
                    textStyle = TextStyle(fontSize = 48.sp, fontFamily = JetBrainsMono, fontWeight = FontWeight.Black, color = textPrimary),
                    cursorBrush = SolidColor(accentColor),
                    modifier = Modifier.width(80.dp),
                    decorationBox = { inner -> inner() }
                )
            } else {
                Text(
                    text = "%02d".format(selectedMinute),
                    fontFamily = JetBrainsMono, fontSize = 48.sp, fontWeight = FontWeight.Black,
                    color = textPrimary,
                    modifier = Modifier.clickable { editingField = "minute"; inputText = "%02d".format(selectedMinute) }
                )
            }
        }

        if (editingField != null) {
            Text("Tap number or type", fontSize = 12.sp, color = textSecondary.copy(alpha = 0.6f), modifier = Modifier.padding(top = 4.dp))
        }

        Spacer(Modifier.height(12.dp))

        Row(modifier = Modifier.fillMaxWidth().height(180.dp), horizontalArrangement = Arrangement.Center) {
            WheelColumn(items = hours, selected = selectedHour, listState = hourListState, accentColor = accentColor, textPrimary = textPrimary, textSecondary = textSecondary, cardBg = cardBg, modifier = Modifier.weight(1f))
            Text(":", fontFamily = JetBrainsMono, fontSize = 28.sp, fontWeight = FontWeight.Bold, color = textSecondary, modifier = Modifier.align(Alignment.CenterVertically))
            WheelColumn(items = minutes, selected = selectedMinute, listState = minuteListState, accentColor = accentColor, textPrimary = textPrimary, textSecondary = textSecondary, cardBg = cardBg, modifier = Modifier.weight(1f))
        }
    }
}

@Composable
private fun WheelColumn(items: List<Int>, selected: Int, listState: LazyListState, accentColor: Color, textPrimary: Color, textSecondary: Color, cardBg: Color, modifier: Modifier = Modifier) {
    Box(modifier = modifier) {
        Box(modifier = Modifier.fillMaxWidth().height(44.dp).align(Alignment.Center).clip(RoundedCornerShape(10.dp)).background(accentColor.copy(alpha = 0.12f)))
        LazyColumn(state = listState, contentPadding = PaddingValues(vertical = 68.dp), modifier = Modifier.fillMaxSize()) {
            items(items.size) { index ->
                val isSelected = index == selected
                Box(modifier = Modifier.fillMaxWidth().height(44.dp), contentAlignment = Alignment.Center) {
                    Text(text = "%02d".format(index), fontFamily = JetBrainsMono, fontSize = if (isSelected) 24.sp else 18.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal, color = if (isSelected) accentColor else textSecondary.copy(alpha = 0.5f))
                }
            }
        }
    }
}

// ═══════════════════════════════════════════════════════════════
//  Adăugare rapidă compactă (250 / 500 / 750)
// ═══════════════════════════════════════════════════════════════

@Composable
private fun WaterQuickAdd(
    ml: Int,
    label: String,
    p: AppPalette,
    onAdd: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .height(56.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(p.cr)
            .border(1.dp, p.bd, RoundedCornerShape(14.dp))
            .clickable { onAdd(ml) },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            "+$ml",
            fontFamily = JetBrainsMono,
            fontWeight = FontWeight.SemiBold,
            fontSize = 14.sp,
            color = p.tp
        )
        Text(
            label,
            fontSize = 11.sp,
            color = p.tt,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun WaterTab(
    text: String,
    selected: Boolean,
    p: AppPalette,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(if (selected) AquaTier.copy(alpha = 0.14f) else Color.Transparent)
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Text(
            text,
            fontSize = 12.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            color = if (selected) AquaTier else p.tt
        )
    }
}

// ═══════════════════════════════════════════════════════════════
//  Istoric unificat: Azi (jurnal) / 7 zile (grafic + metrici)
// ═══════════════════════════════════════════════════════════════

@Composable
private fun WaterHistoryCard(
    p: AppPalette,
    strings: Strings,
    tab: Int,
    onTabChange: (Int) -> Unit,
    waterHistory: List<Pair<String, Int>>,
    waterGoal: Int,
    waterLog: List<WaterLogStore.WaterLogEntry>,
    showAllLog: Boolean,
    onToggleAllLog: () -> Unit,
    streak: Int,
    avgMl: Int,
    bestMl: Int,
    exportMenuOpen: Boolean,
    onExportMenuChange: (Boolean) -> Unit,
    onExport: () -> Unit,
    onQuickAdd: (Int) -> Unit
) {
    AppGlassCard(p = p) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                WaterTab(strings.today, tab == 0, p) { onTabChange(0) }
                Spacer(Modifier.width(4.dp))
                WaterTab(strings.waterLast7Days, tab == 1, p) { onTabChange(1) }
                Spacer(Modifier.weight(1f))
                Text(
                    "${waterLog.size} ${strings.waterLogEntries}",
                    fontSize = 11.sp,
                    color = p.tt
                )
                Box {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .clickable { onExportMenuChange(true) },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.MoreVert,
                            contentDescription = strings.waterExportLog,
                            tint = p.tt,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    DropdownMenu(
                        expanded = exportMenuOpen,
                        onDismissRequest = { onExportMenuChange(false) },
                        containerColor = p.sf
                    ) {
                        DropdownMenuItem(
                            text = { Text(strings.waterExportLog, fontSize = 13.sp, color = p.tp) },
                            onClick = {
                                onExportMenuChange(false)
                                onExport()
                            }
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            if (tab == 0) {
                if (waterLog.isEmpty()) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(
                            250 to strings.waterGlass,
                            500 to strings.waterSportsBottle,
                            750 to strings.waterBigShaker
                        ).forEach { (ml, label) ->
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .border(1.dp, p.bd, RoundedCornerShape(10.dp))
                                    .clickable { onQuickAdd(ml) }
                                    .padding(vertical = 10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    "+$ml",
                                    fontFamily = JetBrainsMono,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.sp,
                                    color = p.tp
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    label,
                                    fontSize = 11.sp,
                                    color = p.ts,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                } else {
                    val visibleEntries = if (showAllLog) waterLog else waterLog.take(3)
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        visibleEntries.forEach { entry -> HourlyLogRow(entry, strings, p) }
                    }
                    if (waterLog.size > 3) {
                        Text(
                            (if (showAllLog) strings.waterShowLess else strings.waterSeeAll) + " (${waterLog.size})",
                            fontSize = 12.sp,
                            color = AquaTier,
                            modifier = Modifier
                                .clickable { onToggleAllLog() }
                                .padding(top = 8.dp, bottom = 2.dp)
                        )
                    }
                }
            } else {
                HistoryCard(waterHistory = waterHistory, waterGoal = waterGoal, p = p, strings = strings)
                Spacer(Modifier.height(14.dp))
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
                    WaterMetric(Modifier.weight(1f), strings.waterStreak.uppercase(), "$streak", p.tp, p.tt)
                    Box(Modifier.width(1.dp).height(44.dp).background(p.bd))
                    WaterMetric(Modifier.weight(1f), "${strings.average.uppercase()} · ${strings.ml.uppercase()}", "$avgMl", p.tp, p.tt)
                    Box(Modifier.width(1.dp).height(44.dp).background(p.bd))
                    WaterMetric(Modifier.weight(1f), "${strings.top.uppercase()} · ${strings.ml.uppercase()}", "$bestMl", p.tp, p.tt)
                }
            }
        }
    }
}
