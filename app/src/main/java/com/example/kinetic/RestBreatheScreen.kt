package com.example.kinetic

import android.os.SystemClock
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kinetic.ui.theme.JetBrainsMono
import com.example.kinetic.ui.theme.appPalette
import com.example.kinetic.ui.theme.buttonBg
import com.example.kinetic.ui.theme.buttonText
import kotlinx.coroutines.delay

private const val PHASE_MS = 4000

private enum class BreathPhase { INHALE, HOLD, EXHALE }

/**
 * Box breathing 4-4-4: inspiră 4s (cercul se umflă), ține 4s, expiră 4s
 * (cercul se golește). Ciclurile se numără automat și se salvează pe zi.
 */
@Composable
internal fun RestBreatheScreen(
    isDark: Boolean,
    strings: Strings,
    userId: String,
    modifier: Modifier = Modifier
) {
    val p = appPalette(isDark)
    val context = LocalContext.current

    var running by remember { mutableStateOf(false) }
    var phase by remember { mutableStateOf(BreathPhase.INHALE) }
    var elapsedMs by remember { mutableIntStateOf(0) }
    val startCycles = remember { RestDayPrefs.breatheCycles(context, userId) }
    var todayCycles by remember { mutableIntStateOf(startCycles) }
    var sessionBase by remember { mutableIntStateOf(startCycles) }

    // Timpul fazei vine din ceasul real, nu din numărul de tick-uri.
    LaunchedEffect(running) {
        if (!running) return@LaunchedEffect
        var phaseStartedAt = SystemClock.elapsedRealtime() - elapsedMs
        while (true) {
            var elapsed = (SystemClock.elapsedRealtime() - phaseStartedAt).toInt()
            while (elapsed >= PHASE_MS) {
                elapsed -= PHASE_MS
                phaseStartedAt += PHASE_MS
                when (phase) {
                    BreathPhase.INHALE -> {
                        phase = BreathPhase.HOLD
                        restHaptic(context)
                    }
                    BreathPhase.HOLD -> {
                        phase = BreathPhase.EXHALE
                        restHaptic(context)
                    }
                    BreathPhase.EXHALE -> {
                        phase = BreathPhase.INHALE
                        todayCycles = RestDayPrefs.addBreatheCycle(context, userId)
                        restHaptic(context, 80L)
                    }
                }
            }
            elapsedMs = elapsed
            delay(50)
        }
    }

    PauseTimerWhenBackgrounded { running = false }

    val progress = elapsedMs / PHASE_MS.toFloat()
    val scale = when (phase) {
        BreathPhase.INHALE -> 0.55f + 0.45f * progress
        BreathPhase.HOLD -> 1f
        BreathPhase.EXHALE -> 1f - 0.45f * progress
    }
    val secondsLeft = ((PHASE_MS - elapsedMs + 999) / 1000).coerceAtLeast(1)

    val phaseLabel = when (phase) {
        BreathPhase.INHALE -> strings.restInhale
        BreathPhase.HOLD -> strings.restHold
        BreathPhase.EXHALE -> strings.restExhale
    }
    val sessionCycle = todayCycles - sessionBase + 1

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            strings.restBreathe.uppercase(),
            fontSize = 12.sp,
            letterSpacing = 3.sp,
            fontWeight = FontWeight.Bold,
            color = p.ac
        )
        Spacer(Modifier.height(4.dp))
        Text(strings.boxBreathing, fontSize = 13.sp, color = p.ts)

        Spacer(Modifier.height(36.dp))

        Box(
            modifier = Modifier.size(260.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(260.dp)
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                    }
                    .background(
                        Brush.radialGradient(
                            listOf(
                                p.ac.copy(alpha = 0.38f),
                                p.ac.copy(alpha = 0.12f),
                                Color.Transparent
                            )
                        ),
                        CircleShape
                    )
                    .border(2.dp, p.ac.copy(alpha = 0.55f), CircleShape)
            )
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    phaseLabel.uppercase(),
                    fontSize = 13.sp,
                    letterSpacing = 2.sp,
                    fontWeight = FontWeight.Bold,
                    color = p.ac
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    "$secondsLeft",
                    fontSize = 56.sp,
                    fontWeight = FontWeight.Bold,
                    color = p.tp,
                    fontFamily = JetBrainsMono
                )
            }
        }

        Spacer(Modifier.height(28.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    "${strings.restCycle}",
                    fontSize = 11.sp,
                    letterSpacing = 1.sp,
                    color = p.ts
                )
                Text(
                    "$sessionCycle",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = p.tp,
                    fontFamily = JetBrainsMono
                )
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    strings.restCycles.uppercase(),
                    fontSize = 11.sp,
                    letterSpacing = 1.sp,
                    color = p.ts
                )
                Text(
                    "$todayCycles",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = p.ac,
                    fontFamily = JetBrainsMono
                )
            }
        }

        Spacer(Modifier.height(32.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(
                onClick = { running = !running },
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
                    if (running) Icons.Default.Pause else Icons.Default.PlayArrow,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    if (running) strings.paused else strings.start,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
            OutlinedButton(
                onClick = {
                    running = false
                    phase = BreathPhase.INHALE
                    elapsedMs = 0
                    sessionBase = todayCycles
                },
                modifier = Modifier.height(50.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = p.tp)
            ) {
                Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(strings.reset, fontSize = 13.sp)
            }
        }

        Spacer(Modifier.height(20.dp))
        Text(
            strings.breatheHint,
            fontSize = 12.sp,
            color = p.ts,
            textAlign = TextAlign.Center,
            lineHeight = 17.sp
        )
    }
}
