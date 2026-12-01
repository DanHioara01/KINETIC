package com.example.kinetic

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.BedtimeOff
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.health.connect.client.HealthConnectClient
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.health.connect.client.PermissionController
import androidx.health.connect.client.permission.HealthPermission
import androidx.health.connect.client.records.SleepSessionRecord
import androidx.health.connect.client.request.ReadRecordsRequest
import androidx.health.connect.client.time.TimeRangeFilter
import com.example.kinetic.ui.components.AppGlassCard
import com.example.kinetic.ui.theme.AppPalette
import com.example.kinetic.ui.theme.JetBrainsMono
import com.example.kinetic.ui.theme.appPalette
import com.example.kinetic.ui.theme.buttonBg
import com.example.kinetic.ui.theme.buttonText
import com.example.kinetic.ui.theme.overlay
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.Duration
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

private const val HEALTH_CONNECT_PACKAGE = "com.google.android.apps.healthdata"
private const val SLEEP_GOAL_STEP_MINUTES = 30
private const val LOOKBACK_HOURS = 36L
private const val SESSION_MAX_AGE_HOURS = 18L

private enum class SleepStage { DEEP, REM, LIGHT, AWAKE }

private data class SleepStageMinutes(val stage: SleepStage, val minutes: Int)

private data class NightSleep(
    val start: Instant,
    val end: Instant,
    val stages: List<SleepStageMinutes>
) {
    val inBedMinutes: Int = Duration.between(start, end).toMinutes().toInt()
}

/**
 * Somnul nopții trecute, citit din Health Connect (smartwatch / smartband).
 *
 * Health Connect e singurul punct de integrare: Samsung, Fitbit, Garmin, Amazfit,
 * Huawei și Oura sincronizează acolo, deci nu e nevoie de SDK-uri per producător.
 */
@Composable
internal fun RestSleepScreen(
    isDark: Boolean,
    strings: Strings,
    userId: String,
    modifier: Modifier = Modifier
) {
    val p = appPalette(isDark)

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 20.dp)
    ) {
        Text(
            strings.restSleep.uppercase(),
            fontSize = 12.sp,
            letterSpacing = 3.sp,
            fontWeight = FontWeight.Bold,
            color = p.ac
        )
        Spacer(Modifier.height(4.dp))
        Text(strings.sleepSubtitle, fontSize = 13.sp, color = p.ts)
        Spacer(Modifier.height(20.dp))

        // Health Connect cere Android 9+; pe restul dispozitivelor nu atingem SDK-ul.
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) {
            SleepMessageCard(
                p = p,
                icon = Icons.Default.BedtimeOff,
                text = strings.sleepUnavailable
            )
        } else {
            SleepFromHealthConnect(p = p, strings = strings, isDark = isDark, userId = userId)
        }
    }
}

@Composable
private fun SleepFromHealthConnect(
    p: AppPalette,
    strings: Strings,
    isDark: Boolean,
    userId: String
) {
    val context = LocalContext.current
    val sdkStatus = remember { HealthConnectClient.getSdkStatus(context) }
    val sleepPermission = remember { HealthPermission.getReadPermission(SleepSessionRecord::class) }

    var granted by remember { mutableStateOf(false) }
    var loading by remember { mutableStateOf(false) }
    var night by remember { mutableStateOf<NightSleep?>(null) }
    var reload by remember { mutableIntStateOf(0) }
    var goalMinutes by remember { mutableIntStateOf(RestDayPrefs.sleepGoalMinutes(context, userId)) }

    val permissionLauncher = rememberLauncherForActivityResult(
        PermissionController.createRequestPermissionResultContract()
    ) { result ->
        granted = sleepPermission in result
        if (granted) reload++
    }

    // Ceasul poate sincroniza cât timp ecranul e în fundal: recitim la fiecare revenire,
    // inclusiv după dialogul de permisiune sau după Health Connect settings.
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) reload++
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(sdkStatus, reload) {
        if (sdkStatus != HealthConnectClient.SDK_AVAILABLE) return@LaunchedEffect
        val client = runCatching { HealthConnectClient.getOrCreate(context) }.getOrNull()
            ?: return@LaunchedEffect
        granted = runCatching {
            sleepPermission in client.permissionController.getGrantedPermissions()
        }.getOrDefault(false)
        if (!granted) return@LaunchedEffect

        loading = true
        night = runCatching {
            withContext(Dispatchers.IO) { readLastNight(client) }
        }.getOrNull()
        loading = false
    }

    when {
        // Fie că lipsește aplicația, fie că e prea veche, Play Store rezolvă ambele cazuri.
        sdkStatus != HealthConnectClient.SDK_AVAILABLE -> {
            val needsUpdate =
                sdkStatus == HealthConnectClient.SDK_UNAVAILABLE_PROVIDER_UPDATE_REQUIRED
            SleepMessageCard(
                p = p,
                icon = Icons.Default.BedtimeOff,
                text = if (needsUpdate) strings.sleepUpdateRequired else strings.sleepUnavailable
            ) {
                TextButton(onClick = { openHealthConnectStore(context) }) {
                    Text(
                        if (needsUpdate) strings.sleepOpenStore else strings.sleepInstallHealthConnect,
                        color = p.ac
                    )
                }
            }
        }

        !granted -> {
            AppGlassCard(
                modifier = Modifier.fillMaxWidth(),
                p = p,
                cornerRadius = 18.dp,
                contentPadding = PaddingValues(18.dp)
            ) {
                Text(strings.sleepPermissionHint, fontSize = 13.sp, color = p.ts, lineHeight = 18.sp)
                Spacer(Modifier.height(14.dp))
                Button(
                    onClick = { permissionLauncher.launch(setOf(sleepPermission)) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = buttonBg(isDark),
                        contentColor = buttonText(isDark)
                    )
                ) {
                    Text(strings.sleepConnect, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        // Prima citire: spinner. La reîmprospătare păstrăm datele deja afișate,
        // ca revenirea în ecran să nu clipească.
        night == null && loading -> {
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                CircularProgressIndicator(modifier = Modifier.size(18.dp), color = p.ac)
                Spacer(Modifier.width(10.dp))
                Text(strings.sleepLoading, fontSize = 13.sp, color = p.ts)
            }
        }

        night == null -> {
            AppGlassCard(
                modifier = Modifier.fillMaxWidth(),
                p = p,
                cornerRadius = 18.dp,
                contentPadding = PaddingValues(18.dp)
            ) {
                Text(strings.sleepNoData, fontSize = 13.sp, color = p.ts, lineHeight = 18.sp)
                Spacer(Modifier.height(8.dp))
                TextButton(onClick = { reload++ }) {
                    Icon(Icons.Default.Refresh, contentDescription = null, tint = p.ac, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(strings.sleepRefresh, color = p.ac)
                }
            }
        }

        else -> {
            val data = night!!
            NightSleepCard(
                p = p,
                strings = strings,
                night = data,
                goalMinutes = goalMinutes,
                onGoalChange = {
                    goalMinutes = it
                    RestDayPrefs.setSleepGoalMinutes(context, userId, it)
                },
                onRefresh = { reload++ }
            )
        }
    }
}

@Composable
private fun NightSleepCard(
    p: AppPalette,
    strings: Strings,
    night: NightSleep,
    goalMinutes: Int,
    onGoalChange: (Int) -> Unit,
    onRefresh: () -> Unit
) {
    val zone: ZoneId = remember { ZoneId.systemDefault() }
    val timeFormat = remember { DateTimeFormatter.ofPattern("HH:mm") }
    val advice = when {
        night.inBedMinutes < 360 -> strings.sleepAdviceShort
        night.inBedMinutes < 420 -> strings.sleepAdviceOk
        else -> strings.sleepAdviceGood
    }

    AppGlassCard(
        modifier = Modifier.fillMaxWidth(),
        p = p,
        cornerRadius = 22.dp,
        contentPadding = PaddingValues(20.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .background(p.ac.copy(alpha = 0.12f), RoundedCornerShape(11.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Bedtime, contentDescription = null, tint = p.ac, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(strings.sleepLastNight.uppercase(), fontSize = 12.sp, letterSpacing = 1.5.sp, color = p.ac, fontWeight = FontWeight.Bold)
                Text(
                    "${timeFormat.format(night.start.atZone(zone))} → ${timeFormat.format(night.end.atZone(zone))}",
                    fontSize = 12.sp,
                    color = p.ts
                )
            }
            Text(
                formatSleepDuration(night.inBedMinutes),
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = p.tp,
                fontFamily = JetBrainsMono
            )
        }

        Spacer(Modifier.height(16.dp))

        // Progres către ținta de somn a utilizatorului
        val goalProgress = (night.inBedMinutes.toFloat() / goalMinutes).coerceIn(0f, 1f)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(p.overlay(0.08f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(goalProgress)
                    .fillMaxHeight()
                    .background(p.ac, RoundedCornerShape(4.dp))
            )
        }
        Spacer(Modifier.height(6.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                "${strings.sleepGoal}: ${formatSleepDuration(goalMinutes)}",
                fontSize = 11.sp,
                color = p.ts,
                modifier = Modifier.weight(1f)
            )
            GoalStepButton(
                p = p,
                icon = Icons.Default.Remove,
                enabled = goalMinutes > RestDayPrefs.MIN_SLEEP_GOAL_MINUTES,
                onClick = { onGoalChange(goalMinutes - SLEEP_GOAL_STEP_MINUTES) }
            )
            Spacer(Modifier.width(8.dp))
            GoalStepButton(
                p = p,
                icon = Icons.Default.Add,
                enabled = goalMinutes < RestDayPrefs.MAX_SLEEP_GOAL_MINUTES,
                onClick = { onGoalChange(goalMinutes + SLEEP_GOAL_STEP_MINUTES) }
            )
        }

        if (night.stages.isNotEmpty()) {
            Spacer(Modifier.height(18.dp))
            Text(
                strings.sleepStages.uppercase(),
                fontSize = 11.sp,
                letterSpacing = 1.5.sp,
                fontWeight = FontWeight.Bold,
                color = p.ac
            )
            Spacer(Modifier.height(8.dp))
            SleepStageBar(p = p, stages = night.stages)
            Spacer(Modifier.height(10.dp))
            night.stages.forEach { stage ->
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .background(sleepStageColor(p, stage.stage), CircleShape)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        sleepStageLabel(stage.stage, strings),
                        fontSize = 12.sp,
                        color = p.ts,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        formatSleepDuration(stage.minutes),
                        fontSize = 12.sp,
                        color = p.tp,
                        fontFamily = JetBrainsMono
                    )
                }
            }
        }

        Spacer(Modifier.height(16.dp))
        Text(advice, fontSize = 13.sp, color = p.ts, lineHeight = 18.sp)

        Spacer(Modifier.height(6.dp))
        TextButton(onClick = onRefresh) {
            Icon(Icons.Default.Refresh, contentDescription = null, tint = p.ac, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
            Text(strings.sleepRefresh, color = p.ac)
        }
    }
}

@Composable
private fun SleepMessageCard(
    p: AppPalette,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    text: String,
    action: (@Composable () -> Unit)? = null
) {
    AppGlassCard(
        modifier = Modifier.fillMaxWidth(),
        p = p,
        cornerRadius = 18.dp,
        contentPadding = PaddingValues(18.dp)
    ) {
        Icon(icon, contentDescription = null, tint = p.ts, modifier = Modifier.size(22.dp))
        Spacer(Modifier.height(10.dp))
        Text(text, fontSize = 13.sp, color = p.ts, lineHeight = 18.sp)
        if (action != null) {
            Spacer(Modifier.height(6.dp))
            action()
        }
    }
}

@Composable
private fun SleepStageBar(p: AppPalette, stages: List<SleepStageMinutes>) {
    val total = stages.sumOf { it.minutes }.coerceAtLeast(1)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(10.dp)
            .clip(RoundedCornerShape(5.dp))
    ) {
        stages.forEach { stage ->
            if (stage.minutes <= 0) return@forEach
            Box(
                modifier = Modifier
                    .weight(stage.minutes.toFloat() / total)
                    .fillMaxHeight()
                    .background(sleepStageColor(p, stage.stage))
            )
        }
    }
}

private fun sleepStageColor(p: AppPalette, stage: SleepStage) = when (stage) {
    SleepStage.DEEP -> p.ac
    SleepStage.REM -> p.pu
    SleepStage.LIGHT -> p.bl
    SleepStage.AWAKE -> p.am
}

private fun sleepStageLabel(stage: SleepStage, strings: Strings) = when (stage) {
    SleepStage.DEEP -> strings.sleepDeep
    SleepStage.REM -> strings.sleepRem
    SleepStage.LIGHT -> strings.sleepLight
    SleepStage.AWAKE -> strings.sleepAwake
}

/** "8h" / "7h 42m" / "48m" — forma scurtă e aceeași în RO și EN. */
private fun formatSleepDuration(minutes: Int): String = when {
    minutes >= 60 && minutes % 60 == 0 -> "${minutes / 60}h"
    minutes >= 60 -> "${minutes / 60}h ${minutes % 60}m"
    else -> "${minutes}m"
}

@Composable
private fun GoalStepButton(
    p: AppPalette,
    icon: ImageVector,
    enabled: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(30.dp)
            .background(p.overlay(if (enabled) 0.08f else 0.03f), CircleShape)
            .clickable(enabled = enabled) { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            icon,
            contentDescription = null,
            tint = if (enabled) p.ac else p.ts.copy(alpha = 0.4f),
            modifier = Modifier.size(16.dp)
        )
    }
}

private suspend fun readLastNight(client: HealthConnectClient): NightSleep? {
    val now = Instant.now()
    val response = client.readRecords(
        ReadRecordsRequest(
            recordType = SleepSessionRecord::class,
            timeRangeFilter = TimeRangeFilter.between(
                now.minus(Duration.ofHours(LOOKBACK_HOURS)),
                now
            )
        )
    )

    val session = response.records
        .filter { it.endTime.isAfter(now.minus(Duration.ofHours(SESSION_MAX_AGE_HOURS))) }
        .maxByOrNull { it.endTime }
        ?: return null

    val stages = session.stages
        .groupBy { it.stage }
        .mapNotNull { (type, slices) ->
            val stage = when (type) {
                SleepSessionRecord.STAGE_TYPE_DEEP -> SleepStage.DEEP
                SleepSessionRecord.STAGE_TYPE_REM -> SleepStage.REM
                SleepSessionRecord.STAGE_TYPE_LIGHT -> SleepStage.LIGHT
                SleepSessionRecord.STAGE_TYPE_AWAKE,
                SleepSessionRecord.STAGE_TYPE_OUT_OF_BED -> SleepStage.AWAKE
                else -> null
            } ?: return@mapNotNull null
            SleepStageMinutes(
                stage = stage,
                minutes = slices.sumOf {
                    Duration.between(it.startTime, it.endTime).toMinutes().toInt()
                }
            )
        }
        .sortedBy { it.stage.ordinal }

    return NightSleep(session.startTime, session.endTime, stages)
}

private fun openHealthConnectStore(context: Context) {
    val market = Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=$HEALTH_CONNECT_PACKAGE"))
    runCatching { context.startActivity(market) }.onFailure {
        runCatching {
            context.startActivity(
                Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse("https://play.google.com/store/apps/details?id=$HEALTH_CONNECT_PACKAGE")
                )
            )
        }
    }
}
