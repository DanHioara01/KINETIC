package com.example.kinetic

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.kinetic.ui.components.AppGlassCard
import com.example.kinetic.ui.theme.AppPalette
import com.example.kinetic.ui.theme.JetBrainsMono
import com.example.kinetic.ui.theme.RecoveryGreen
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Sub-ecranele hub-ului Rest & Deload. */
internal enum class RestHubView { HUB, BREATHE, YOGA, STRETCH, SLEEP, PLAN }

/**
 * Persistență ușoară pentru hub: SharedPreferences cu cheie pe utilizator și zi.
 * Fără tabele Room și fără migrări în acest pas.
 */
internal object RestDayPrefs {
    private const val PREFS = "kinetic_rest_hub"

    private const val DEFAULT_SLEEP_GOAL_MINUTES = 480
    const val MIN_SLEEP_GOAL_MINUTES = 300
    const val MAX_SLEEP_GOAL_MINUTES = 600

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    private fun dayKey(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    /** Prefixul de utilizator ține progresul separat între conturi. */
    private fun key(userId: String, suffix: String): String =
        "${userId.ifBlank { "local_user" }}_$suffix"

    fun breatheCycles(context: Context, userId: String): Int =
        prefs(context).getInt(key(userId, "breathe_${dayKey()}"), 0)

    /** Incrementează ciclurile de azi și întoarce noul total. */
    fun addBreatheCycle(context: Context, userId: String): Int {
        val next = breatheCycles(context, userId) + 1
        prefs(context).edit().putInt(key(userId, "breathe_${dayKey()}"), next).apply()
        return next
    }

    fun sessionDone(context: Context, userId: String, id: String): Boolean =
        prefs(context).getBoolean(key(userId, "done_${id}_${dayKey()}"), false)

    fun markSessionDone(context: Context, userId: String, id: String) {
        prefs(context).edit().putBoolean(key(userId, "done_${id}_${dayKey()}"), true).apply()
    }

    /** Ținta de somn a utilizatorului, în minute (implicit 8h). */
    fun sleepGoalMinutes(context: Context, userId: String): Int =
        prefs(context).getInt(key(userId, "sleep_goal_minutes"), DEFAULT_SLEEP_GOAL_MINUTES)

    fun setSleepGoalMinutes(context: Context, userId: String, minutes: Int) {
        prefs(context)
            .edit()
            .putInt(key(userId, "sleep_goal_minutes"), minutes.coerceIn(MIN_SLEEP_GOAL_MINUTES, MAX_SLEEP_GOAL_MINUTES))
            .apply()
    }
}

/**
 * Cronometrele se bazează pe timpul real (SystemClock.elapsedRealtime), deci
 * o oprire a ecranului nu mai produce derive. Ca progresul să nu avanseze „în
 * gol" cât aplicația e în fundal, cronometrul se oprește când ecranul iese din
 * prim-plan.
 */
@Composable
internal fun PauseTimerWhenBackgrounded(onBackground: () -> Unit) {
    val owner = LocalLifecycleOwner.current
    val currentOnBackground by rememberUpdatedState(onBackground)
    DisposableEffect(owner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP) currentOnBackground()
        }
        owner.lifecycle.addObserver(observer)
        onDispose { owner.lifecycle.removeObserver(observer) }
    }
}

data class RestSessionExercise(val name: String, val seconds: Int, val imageRes: Int)

data class RestSession(
    val id: String,
    val title: String,
    val exercises: List<RestSessionExercise>
) {
    val totalSeconds: Int get() = exercises.sumOf { it.seconds }
}

/** Sesiunile ghidate disponibile în hub (nume de posturi standard). */
internal object RestSessions {
    fun yoga(strings: Strings) = RestSession(
        id = "yoga",
        title = strings.restYoga,
        exercises = listOf(
            RestSessionExercise("Neck & Shoulder Rolls", 60, R.drawable.pose_yoga_neck_rolls),
            RestSessionExercise("Cat-Cow", 90, R.drawable.pose_yoga_cat_cow),
            RestSessionExercise("Downward Dog", 60, R.drawable.pose_yoga_downward_dog),
            RestSessionExercise("Low Lunge", 90, R.drawable.pose_yoga_low_lunge),
            RestSessionExercise("Child's Pose", 90, R.drawable.pose_yoga_childs_pose),
            RestSessionExercise("Seated Twist", 60, R.drawable.pose_yoga_seated_twist)
        )
    )

    fun stretch(strings: Strings) = RestSession(
        id = "stretch",
        title = strings.restStretch,
        exercises = listOf(
            RestSessionExercise("Neck Side Stretch", 45, R.drawable.pose_stretch_neck_side),
            RestSessionExercise("Cross-Body Shoulder", 60, R.drawable.pose_stretch_cross_body_shoulder),
            RestSessionExercise("Chest Opener", 60, R.drawable.pose_stretch_chest_opener),
            RestSessionExercise("Hip Flexor Stretch", 60, R.drawable.pose_stretch_hip_flexor),
            RestSessionExercise("Hamstring Stretch", 60, R.drawable.pose_stretch_hamstring),
            RestSessionExercise("Calf Stretch", 45, R.drawable.pose_stretch_calf)
        )
    )
}

/** Feedback tactil scurt pentru tranzițiile de fază / exercițiu. */
internal fun restHaptic(context: Context, ms: Long = 40L) {
    try {
        val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator?.vibrate(VibrationEffect.createOneShot(ms, VibrationEffect.DEFAULT_AMPLITUDE))
        } else {
            @Suppress("DEPRECATION")
            vibrator?.vibrate(ms)
        }
    } catch (_: Exception) {
    }
}

@Composable
internal fun RestHubContent(
    p: AppPalette,
    strings: Strings,
    userId: String,
    tiredCount: Int,
    avgRecoveryPct: Int,
    deloadActive: Boolean,
    nextRestDay: Long?,
    modifier: Modifier = Modifier,
    onOpen: (RestHubView) -> Unit
) {
    val context = LocalContext.current
    val breatheCycles = RestDayPrefs.breatheCycles(context, userId)
    val yogaDone = RestDayPrefs.sessionDone(context, userId, "yoga")
    val stretchDone = RestDayPrefs.sessionDone(context, userId, "stretch")
    val yoga = RestSessions.yoga(strings)
    val stretch = RestSessions.stretch(strings)

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = 16.dp,
            bottom = AppConstants.BOTTOM_NAV_PADDING
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(strings.restHubSubtitle, color = p.ts, fontSize = 13.sp, lineHeight = 18.sp)
        }

        // ── Strip recuperare ────────────────────────────────────
        item {
            AppGlassCard(
                modifier = Modifier.fillMaxWidth(),
                p = p,
                cornerRadius = 16.dp,
                contentPadding = PaddingValues(14.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .background(p.ac.copy(alpha = 0.12f), RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            if (deloadActive) Icons.Default.Warning else Icons.Default.FavoriteBorder,
                            contentDescription = null,
                            tint = p.ac,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            if (deloadActive) strings.deloadActive else strings.activeRecovery,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = p.tp
                        )
                        Text(
                            "${strings.avgRecovery}: $avgRecoveryPct% · $tiredCount ${strings.musclesTiredCount}",
                            fontSize = 12.sp,
                            color = p.ts
                        )
                    }
                    if (nextRestDay != null) {
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                strings.nextRestDayShort,
                                fontSize = 12.sp,
                                color = p.ts,
                                letterSpacing = 0.5.sp
                            )
                            Text(
                                SimpleDateFormat("dd MMM", Locale.getDefault()).format(Date(nextRestDay)),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = p.ac,
                                fontFamily = JetBrainsMono
                            )
                        }
                    }
                }
            }
        }

        // ── Breathe (hero) ──────────────────────────────────────
        item {
            AppGlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpen(RestHubView.BREATHE) },
                p = p,
                cornerRadius = 22.dp,
                contentPadding = PaddingValues(20.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier.size(64.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .background(p.ac.copy(alpha = 0.10f), CircleShape)
                        )
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .background(
                                    Brush.radialGradient(
                                        listOf(p.ac.copy(alpha = 0.95f), p.ac.copy(alpha = 0.25f))
                                    ),
                                    CircleShape
                                )
                        )
                    }
                    Spacer(Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            strings.restBreathe.uppercase(),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = p.tp,
                            letterSpacing = 1.5.sp
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(strings.boxBreathing, fontSize = 12.sp, color = p.ts)
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "$breatheCycles ${strings.restCycles}",
                            fontSize = 12.sp,
                            color = p.ac,
                            fontFamily = JetBrainsMono,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Icon(Icons.Default.ChevronRight, contentDescription = null, tint = p.ts)
                }
            }
        }

        // ── Grid activități ─────────────────────────────────────
        item {
            Text(
                strings.suggestedActivities.uppercase(),
                fontSize = 12.sp,
                letterSpacing = 2.sp,
                color = p.ac,
                fontWeight = FontWeight.Bold
            )
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                RestHubTile(
                    p = p,
                    title = strings.restYoga,
                    subtitle = "${(yoga.totalSeconds + 59) / 60} min · ${strings.restGuided}",
                    icon = Icons.Default.SelfImprovement,
                    done = yogaDone,
                    onClick = { onOpen(RestHubView.YOGA) },
                    modifier = Modifier.weight(1f)
                )
                RestHubTile(
                    p = p,
                    title = strings.restStretch,
                    subtitle = "${(stretch.totalSeconds + 59) / 60} min · ${strings.restGuided}",
                    icon = Icons.Default.AccessibilityNew,
                    done = stretchDone,
                    onClick = { onOpen(RestHubView.STRETCH) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
        item {
            RestHubTile(
                p = p,
                title = strings.restSleep,
                subtitle = strings.sleepSubtitle,
                icon = Icons.Default.Bedtime,
                onClick = { onOpen(RestHubView.SLEEP) },
                modifier = Modifier.fillMaxWidth()
            )
        }

        // ── Plan (deload) ───────────────────────────────────────
        item {
            AppGlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpen(RestHubView.PLAN) },
                p = p,
                cornerRadius = 18.dp,
                contentPadding = PaddingValues(18.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .background(p.ac.copy(alpha = 0.12f), RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.EventRepeat,
                            contentDescription = null,
                            tint = p.ac,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            strings.restPlan.uppercase(),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = p.tp,
                            letterSpacing = 1.sp
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(strings.planSubtitle, fontSize = 12.sp, color = p.ts, lineHeight = 16.sp)
                    }
                    Icon(Icons.Default.ChevronRight, contentDescription = null, tint = p.ts)
                }
            }
        }

        item { Spacer(Modifier.height(8.dp)) }
    }
}

@Composable
private fun RestHubTile(
    p: AppPalette,
    title: String,
    subtitle: String,
    icon: ImageVector,
    done: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    AppGlassCard(
        modifier = modifier
            .height(136.dp)
            .clickable { onClick() },
        p = p,
        cornerRadius = 18.dp,
        contentPadding = PaddingValues(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .background(p.ac.copy(alpha = 0.12f), RoundedCornerShape(11.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = p.ac, modifier = Modifier.size(20.dp))
            }
            if (done) {
                Icon(
                    Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = RecoveryGreen,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
        Spacer(Modifier.weight(1f))
        Text(
            title.uppercase(),
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = p.tp,
            letterSpacing = 0.8.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.height(3.dp))
        Text(
            subtitle,
            fontSize = 11.sp,
            color = if (done) RecoveryGreen else p.ts,
            lineHeight = 14.sp,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}
