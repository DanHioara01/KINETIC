package com.example.kinetic

import android.content.Context
import android.os.VibrationEffect
import android.os.Vibrator
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.ui.res.painterResource
import androidx.compose.material.icons.filled.DirectionsRun
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.example.kinetic.ui.theme.Ember
import com.example.kinetic.ui.theme.EmberLight
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.kinetic.ui.theme.AppPalette
import com.example.kinetic.ui.theme.appPalette
import com.example.kinetic.ui.theme.JetBrainsMono
import com.example.kinetic.ui.theme.overlay
import com.example.kinetic.ui.components.GradientNextExerciseButton
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import com.example.kinetic.shared.ExerciseDefinition
import com.example.kinetic.ui.theme.*

private enum class TimerState { READY, RUNNING, PAUSED, FINISHED }

// ── CULORI (legacy — folosite și de alte ecrane) ───────────────
val BgDeep = StretchBgDeep
val Accent = AccentBrightRed
val AccentGlow = com.example.kinetic.ui.theme.AccentGlow
val AccentSoft = com.example.kinetic.ui.theme.AccentSoft
val Green = LiveGreen
val GreenSoft = LiveSoft
val Amber = AmberWarn
val AmberSoft = com.example.kinetic.ui.theme.AmberSoft
val Blue = InfoBlueSoft
val BlueSoft = com.example.kinetic.ui.theme.BlueSoft
val TextPrimary = InkNearWhite
val TextSecondary = InkNearWhite56
val TextTertiary = InkNearWhite30
val Border = BorderFaintDark
val CardBg = CardFaintWhite

@Composable
fun StretchExerciseScreen(
    exercise: ExerciseDefinition,
    isLbs: Boolean = false,
    isDark: Boolean = false,
    onBackClick: () -> Unit,
    onNextExercise: (() -> Unit)? = null,
    onFinishExercise: () -> Unit = {},
    onOpenProgress: (String) -> Unit = {},
    onWorkoutSaved: () -> Unit = {},
    strings: Strings,
    currentIndex: Int = 0,
    totalExercises: Int = 0,
        nextExerciseName: String? = null,
    nextExerciseSets: String = "",
    phase: String = "WARMUP"
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val p = appPalette(isDark)
    val S1 = if (isDark) DarkCard else Color.White
    val Bdr = if (isDark) Color.White.copy(alpha = 0.10f) else Color.Black.copy(alpha = 0.08f)
    var selectedDuration by remember { mutableIntStateOf(60) }
    var remainingMs by remember { mutableFloatStateOf(60000f) }
    var timerState by remember { mutableStateOf(TimerState.READY) }

    BackHandler {
        timerState = TimerState.READY
        remainingMs = selectedDuration * 1000f
        onBackClick()
    }

    // Timer tick
    LaunchedEffect(timerState) {
        if (timerState == TimerState.RUNNING) {
            while (remainingMs > 0f) {
                delay(100)
                remainingMs = (remainingMs - 100f).coerceAtLeast(0f)
            }
            if (remainingMs <= 0f) {
                timerState = TimerState.FINISHED
                vibratePhone(context)
                scope.launch {
                    delay(1600)
                    if (timerState == TimerState.FINISHED) {
                        if (onNextExercise != null) onNextExercise() else onFinishExercise()
                    }
                }
            }
        }
    }

    // Reset on duration change
    LaunchedEffect(selectedDuration) {
        remainingMs = selectedDuration * 1000f
        timerState = TimerState.READY
    }

    var showDurationDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent)
    ) {
        SessionTopBar(
            eyebrow = strings.stretchSession.ifBlank { "MOBILITY SESSION" },
            title = exercise.nume,
            isDark = isDark,
            onBack = {
                timerState = TimerState.READY
                remainingMs = selectedDuration * 1000f
                onBackClick()
            }
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
        ) {
            SessionProgressBlock(
                index = currentIndex,
                total = totalExercises,
                isDark = isDark,
                label = strings.stretchLabel.ifBlank { "STRETCHING" },
                modifier = Modifier.padding(horizontal = 0.dp)
            )
            Spacer(Modifier.height(16.dp))

            SessionHeroCard(
                exercise = exercise,
                muscleGroup = exercise.group,
                isDark = isDark,
                strings = strings
            )
            Spacer(Modifier.height(20.dp))

            SessionSectionHeader(
                title = strings.holdLabel.ifBlank { "HOLD" },
                isDark = isDark,
                trailing = "${selectedDuration}s"
            )
            Spacer(Modifier.height(10.dp))

            SessionCard(isDark = isDark) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = strings.holdTime.ifBlank { "Hold time" },
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 0.8.sp,
                            color = p.ts
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf(20, 30, 45, 60).forEach { sec ->
                                val selected = sec == selectedDuration
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (selected) p.acs else p.cr)
                                        .border(
                                            1.dp,
                                            if (selected) p.ac.copy(alpha = 0.45f) else p.bd,
                                            RoundedCornerShape(8.dp)
                                        )
                                        .clickable {
                                            if (timerState != TimerState.RUNNING) {
                                                selectedDuration = sec
                                                remainingMs = sec * 1000f
                                                timerState = TimerState.READY
                                            }
                                        }
                                        .padding(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = "${sec}s",
                                        fontFamily = JetBrainsMono,
                                        fontSize = 11.sp,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                        color = if (selected) p.ac else p.ts
                                    )
                                }
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(p.cr)
                                    .border(1.dp, p.bd, RoundedCornerShape(8.dp))
                                    .clickable { showDurationDialog = true }
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = strings.edit,
                                    fontSize = 11.sp,
                                    color = p.ts
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(20.dp))

                    val totalSec = (remainingMs / 1000f).toInt()
                    val mins = totalSec / 60
                    val secs = totalSec % 60
                    Text(
                        text = "${mins}:${secs.toString().padStart(2, '0')}",
                        fontSize = 64.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = JetBrainsMono,
                        letterSpacing = (-2).sp,
                        color = if (timerState == TimerState.RUNNING) p.ac else p.tp
                    )

                    Spacer(Modifier.height(16.dp))

                    val totalMs = selectedDuration * 1000f
                    val progress = (remainingMs / totalMs).coerceIn(0f, 1f)
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(4.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(p.overlay(0.08f))
                    ) {
                        Box(
                            Modifier
                                .fillMaxWidth(progress)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(4.dp))
                                .background(p.ac)
                        )
                    }

                    Spacer(Modifier.height(20.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(p.cr)
                                .border(1.dp, p.bd, RoundedCornerShape(14.dp))
                                .clickable {
                                    remainingMs = selectedDuration * 1000f
                                    timerState = TimerState.READY
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Outlined.Refresh, null, tint = p.ts, modifier = Modifier.size(16.dp))
                        }
                        Box(
                            modifier = Modifier
                                .height(50.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (timerState == TimerState.RUNNING) p.cr else p.ac)
                                .border(
                                    1.dp,
                                    if (timerState == TimerState.RUNNING) p.bd else Color.Transparent,
                                    RoundedCornerShape(14.dp)
                                )
                                .clickable {
                                    when (timerState) {
                                        TimerState.READY -> {
                                            remainingMs = selectedDuration * 1000f
                                            timerState = TimerState.RUNNING
                                        }
                                        TimerState.RUNNING -> timerState = TimerState.PAUSED
                                        TimerState.PAUSED -> timerState = TimerState.RUNNING
                                        TimerState.FINISHED -> {
                                            remainingMs = selectedDuration * 1000f
                                            timerState = TimerState.READY
                                        }
                                    }
                                }
                                .padding(horizontal = 28.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    if (timerState == TimerState.RUNNING) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                    contentDescription = null,
                                    tint = if (timerState == TimerState.RUNNING) p.ac else Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = when (timerState) {
                                        TimerState.RUNNING -> strings.pauseTracking.ifBlank { "Pause" }
                                        TimerState.PAUSED -> strings.start.ifBlank { "Resume" }
                                        else -> strings.start.ifBlank { "Start" }
                                    }.uppercase(),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.sp,
                                    color = if (timerState == TimerState.RUNNING) p.ac else Color.White
                                )
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(20.dp))

            FormTipsCard(
                tips = formTipsFor(exercise.group),
                isDark = isDark,
                strings = strings
            )

            if (nextExerciseName != null) {
                Spacer(Modifier.height(20.dp))
                NextExerciseHint(
                    p = p,
                    name = nextExerciseName,
                    sets = nextExerciseSets,
                    strings = strings,
                    cardBg = p.cr,
                    border = p.bd
                )
            }


            SessionFooter(
                text = strings.footerStretch.ifBlank { "Move well. Breathe deep. Recover faster." },
                isDark = isDark
            )

            Spacer(Modifier.height(AppConstants.BOTTOM_NAV_PADDING))
        }

        // Bara sticky: doar Next Exercise (negru în dark mode).
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(if (isDark) Color.Black else Color.White)
                .padding(bottom = 72.dp)
        ) {
            HorizontalDivider(color = Bdr)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Brush.horizontalGradient(listOf(Ember, EmberDark)))
                        .clickable {
                            if (onNextExercise != null) onNextExercise() else onFinishExercise()
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = (if (onNextExercise != null) strings.nextExercise else strings.finish).uppercase(),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.6.sp,
                            color = Color.White
                        )
                        Spacer(Modifier.width(12.dp))
                        Icon(
                            Icons.Default.SkipNext,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }


    }
    if (showDurationDialog) {
        RestDurationDialog(
            currentSeconds = selectedDuration,
            isDark = isDark,
            strings = strings,
            presets = listOf(20, 30, 45, 60),
            onDismiss = { showDurationDialog = false },
            onConfirm = { seconds ->
                selectedDuration = seconds
                remainingMs = seconds * 1000f
                timerState = TimerState.READY
                showDurationDialog = false
            }
        )
    }
}

// ── GIF CARD ───────────────────────────────────────────────

@Composable
private fun GifCard(
    p: AppPalette,
    isDark: Boolean,
    gifUrl: String?,
    exerciseName: String,
    muscleGroup: String,
    strings: Strings
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(200.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(Color.White)
            .border(1.dp, p.bd, RoundedCornerShape(8.dp))
    ) {
        if (gifUrl != null) {
            AsyncImage(
                model = gifUrl,
                contentDescription = exerciseName,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Fit
            )
        } else {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    Icons.Filled.DirectionsRun,
                    contentDescription = null,
                    tint = p.tt,
                    modifier = Modifier.size(28.dp)
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = strings.exercise.uppercase(),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = p.tt
                )
            }
        }

        // Muscle label bottom-left
        Text(
            text = LanguageManager.translateMuscleGroup(muscleGroup, strings).uppercase(),
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp,
            color = EmberLight.copy(alpha = 0.85f),
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(12.dp)
        )

        // Exercise badge top-right
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(12.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(Ember.copy(alpha = 0.12f))
                .padding(horizontal = 8.dp, vertical = 4.dp)
        ) {
            Text(
                text = strings.exercise.uppercase(),
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp,
                color = EmberLight
            )
        }
    }
}

// ── NEXT EXERCISE HINT ─────────────────────────────────────

@Composable
private fun NextExerciseHint(
    p: AppPalette,
    name: String,
    sets: String,
    strings: Strings,
    cardBg: Color = p.cr,
    border: Color = p.bd
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(cardBg)
            .border(1.dp, border, RoundedCornerShape(12.dp))
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            Icons.Filled.SkipNext,
            contentDescription = null,
            tint = p.tt,
            modifier = Modifier.size(14.dp)
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = "${strings.next}: ",
            fontSize = 12.sp,
            color = p.tt
        )
        Text(
            text = name,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = p.ts,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        if (sets.isNotBlank()) {
            Spacer(Modifier.width(6.dp))
            Text(
                text = sets,
                fontSize = 12.sp,
                color = p.tt
            )
        }
    }
}

private fun vibratePhone(context: Context) {
    try {
        @Suppress("DEPRECATION")
        val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            vibrator?.vibrate(VibrationEffect.createOneShot(500, VibrationEffect.DEFAULT_AMPLITUDE))
        } else {
            @Suppress("DEPRECATION")
            vibrator?.vibrate(500)
        }
    } catch (_: Exception) {}
}
