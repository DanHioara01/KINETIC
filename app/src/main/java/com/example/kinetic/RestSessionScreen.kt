package com.example.kinetic

import android.os.SystemClock
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kinetic.ui.theme.AppPalette
import com.example.kinetic.ui.theme.JetBrainsMono
import com.example.kinetic.ui.theme.RecoveryGreen
import com.example.kinetic.ui.theme.appPalette
import com.example.kinetic.ui.theme.buttonBg
import com.example.kinetic.ui.theme.buttonText
import kotlinx.coroutines.delay
import java.util.Locale

/**
 * Runner de sesiune (Yoga / Stretch): timer pe fiecare exercițiu, pauză, skip
 * și bifare la finalizare. Progresul se salvează local pe zi (RestDayPrefs).
 */
@Composable
internal fun RestSessionScreen(
    isDark: Boolean,
    strings: Strings,
    userId: String,
    session: RestSession,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val p = appPalette(isDark)
    val context = LocalContext.current

    var index by remember(session.id) { mutableIntStateOf(0) }
    var remainingMs by remember(session.id) {
        mutableIntStateOf(session.exercises.first().seconds * 1000)
    }
    var paused by remember(session.id) { mutableStateOf(false) }
    var finished by remember(session.id) { mutableStateOf(false) }
    val completed = remember(session.id) {
        mutableStateListOf<Boolean>().apply { repeat(session.exercises.size) { add(false) } }
    }

    fun finishSession() {
        finished = true
        RestDayPrefs.markSessionDone(context, userId, session.id)
    }

    fun goTo(next: Int) {
        if (next >= session.exercises.size) {
            finishSession()
            restHaptic(context, 400L)
        } else {
            index = next
            remainingMs = session.exercises[next].seconds * 1000
            restHaptic(context, 120L)
        }
    }

    // Timpul rămas vine din ceasul real, deci o întrerupere nu produce derive.
    LaunchedEffect(index, paused, finished) {
        if (paused || finished) return@LaunchedEffect
        val totalMs = session.exercises[index].seconds * 1000L
        val startedAt = SystemClock.elapsedRealtime() - (totalMs - remainingMs)
        while (true) {
            val left = totalMs - (SystemClock.elapsedRealtime() - startedAt)
            remainingMs = left.coerceAtLeast(0L).toInt()
            if (left <= 0L) break
            delay(100)
        }
        completed[index] = true
        goTo(index + 1)
    }

    PauseTimerWhenBackgrounded { paused = true }

    if (finished) {
        SessionFinished(
            p = p,
            isDark = isDark,
            strings = strings,
            session = session,
            completed = completed,
            onDone = onBack,
            modifier = modifier
        )
        return
    }

    val exercise = session.exercises[index]
    val totalMs = exercise.seconds * 1000f
    val progress = (1f - remainingMs / totalMs).coerceIn(0f, 1f)
    val secondsLeft = ((remainingMs + 999) / 1000).coerceAtLeast(0)

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            session.title.uppercase(),
            fontSize = 12.sp,
            letterSpacing = 3.sp,
            fontWeight = FontWeight.Bold,
            color = p.ac
        )
        Spacer(Modifier.height(6.dp))
        Text(
            "${index + 1} / ${session.exercises.size}",
            fontSize = 13.sp,
            color = p.ts,
            fontFamily = JetBrainsMono
        )

        Spacer(Modifier.height(18.dp))

        // ── Bifare exerciții ────────────────────────────────────
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            session.exercises.indices.forEach { i ->
                val color = when {
                    completed[i] -> RecoveryGreen
                    i == index -> p.ac
                    else -> p.bd
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(4.dp)
                        .background(color, RoundedCornerShape(2.dp))
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        // ── Poză de referință pentru postură ────────────────────
        Image(
            painter = painterResource(exercise.imageRes),
            contentDescription = exercise.name,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(p.cr, RoundedCornerShape(8.dp))
        )

        Spacer(Modifier.height(16.dp))

        Text(
            exercise.name,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = p.tp,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.height(4.dp))
        Text(
            "${exercise.seconds}s · ${session.exercises.size - index - 1} ${strings.remainingLabel}",
            fontSize = 12.sp,
            color = p.ts
        )

        Spacer(Modifier.height(16.dp))

        // ── Timer circular ─────────────────────────────────────
        Box(
            modifier = Modifier.size(240.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val stroke = 10.dp.toPx()
                drawArc(
                    color = p.bd,
                    startAngle = -90f,
                    sweepAngle = 360f,
                    useCenter = false,
                    style = Stroke(width = stroke, cap = StrokeCap.Round)
                )
                drawArc(
                    color = p.ac,
                    startAngle = -90f,
                    sweepAngle = 360f * progress,
                    useCenter = false,
                    style = Stroke(width = stroke, cap = StrokeCap.Round)
                )
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    String.format(Locale.US, "%d:%02d", secondsLeft / 60, secondsLeft % 60),
                    fontSize = 44.sp,
                    fontWeight = FontWeight.Bold,
                    color = p.tp,
                    fontFamily = JetBrainsMono
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    if (paused) strings.paused.uppercase() else strings.duration.uppercase(),
                    fontSize = 11.sp,
                    letterSpacing = 2.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (paused) p.ts else p.ac
                )
            }
        }

        Spacer(Modifier.height(24.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(
                onClick = { paused = !paused },
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp)
                    .background(buttonBg(isDark), RoundedCornerShape(14.dp)),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Transparent,
                    contentColor = buttonText(isDark)
                ),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(
                    if (paused) Icons.Default.PlayArrow else Icons.Default.Pause,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    if (paused) strings.resumeTracking else strings.paused,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
            OutlinedButton(
                onClick = {
                    completed[index] = false
                    goTo(index + 1)
                },
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = p.tp)
            ) {
                Icon(Icons.Default.SkipNext, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(6.dp))
                Text(strings.skip, fontSize = 14.sp)
            }
        }

        Spacer(Modifier.height(10.dp))
        TextButton(onClick = { finishSession() }) {
            Text(strings.finish, fontSize = 13.sp, color = p.ts)
        }
    }
}

@Composable
private fun SessionFinished(
    p: AppPalette,
    isDark: Boolean,
    strings: Strings,
    session: RestSession,
    completed: List<Boolean>,
    onDone: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(24.dp))
        Box(
            modifier = Modifier
                .size(84.dp)
                .background(RecoveryGreen.copy(alpha = 0.12f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Default.CheckCircle,
                contentDescription = null,
                tint = RecoveryGreen,
                modifier = Modifier.size(44.dp)
            )
        }
        Spacer(Modifier.height(16.dp))
        Text(
            strings.sessionComplete,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = p.tp,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(4.dp))
        Text(session.title, fontSize = 13.sp, color = p.ts)

        Spacer(Modifier.height(20.dp))

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            session.exercises.forEachIndexed { i, exercise ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(p.cr, RoundedCornerShape(12.dp))
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        if (completed[i]) Icons.Default.CheckCircle else Icons.Default.RemoveCircleOutline,
                        contentDescription = null,
                        tint = if (completed[i]) RecoveryGreen else p.ts,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        exercise.name,
                        fontSize = 13.sp,
                        color = if (completed[i]) p.tp else p.ts,
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        "${exercise.seconds}s",
                        fontSize = 11.sp,
                        color = p.ts,
                        fontFamily = JetBrainsMono
                    )
                }
            }
        }

        Spacer(Modifier.height(24.dp))

        Button(
            onClick = onDone,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .background(buttonBg(isDark), RoundedCornerShape(14.dp)),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.Transparent,
                contentColor = buttonText(isDark)
            ),
            shape = RoundedCornerShape(14.dp)
        ) {
            Text(strings.done, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}
