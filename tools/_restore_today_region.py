"""Reconstruiește porțiunea ștearsă din TodayWorkoutScreen.kt (recuperată din bytecode).

Rulează din rădăcina proiectului: python tools/_restore_today_region.py
"""
import io
import re

PATH = 'app/src/main/java/com/example/kinetic/TodayWorkoutScreen.kt'

ANCHOR = (
    '                    Spacer(Modifier.height(6.dp))\n'
    '                // Tap pe titlu = începe exercițiul; tap pe restul cardului = extinde.\n'
)

REGION = '''                    Spacer(Modifier.height(6.dp))
                    if (headerExpanded) {
                        Spacer(Modifier.height(12.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            regularExercises.forEachIndexed { idx, ex ->
                                val gColor = groupColor(ex.group, p)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .pressable { onStartExercise(ex.group, ex.name) }
                                        .padding(vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(28.dp)
                                            .clip(androidx.compose.foundation.shape.CircleShape)
                                            .background(gColor.copy(alpha = 0.15f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            "${exNumbers[ex] ?: (idx + 1)}",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp,
                                            fontFamily = JetBrainsMono,
                                            color = gColor
                                        )
                                    }
                                    Spacer(Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            ex.name,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = p.tp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            "${ex.sets} \u00d7 ${ex.reps} \u2022 ${WorkoutCycleGenerator.formatGroupName(ex.group, strings).uppercase()}",
                                            fontSize = 11.sp,
                                            color = p.ts,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Icon(
                                        Icons.Default.ChevronRight,
                                        contentDescription = null,
                                        tint = p.ts,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Țintele de azi: figura de recuperare cu grupele musculare evidențiate.
        if (targetHighlights.isNotEmpty()) {
            item {
                AppGlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    p = p,
                    cornerRadius = 24.dp,
                    contentPadding = PaddingValues(20.dp)
                ) {
                    Column {
                        Text(
                            strings.todaysTargets.uppercase(Locale.ROOT),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp,
                            color = p.ac
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            todayWorkout.muscleGroups.joinToString(" \u2022 ") {
                                WorkoutCycleGenerator.formatGroupName(it, strings)
                            },
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = p.tp
                        )
                        Spacer(Modifier.height(12.dp))
                        Box(
                            modifier = Modifier.fillMaxWidth().height(240.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            BodyAnatomyTargets(
                                highlights = targetHighlights,
                                modifier = Modifier.fillMaxSize(),
                                contentDescription = strings.todaysTargets,
                                isDark = isDark
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            todayWorkout.muscleGroups.forEach { g ->
                                MiniChip(
                                    WorkoutCycleGenerator.formatGroupName(g, strings),
                                    groupColor(g, p)
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MetricTile(strings.exercises.uppercase(Locale.ROOT), regularExercises.size.toString(), p, Modifier.weight(1f))
                MetricTile(strings.sets.uppercase(Locale.ROOT), totalSets.toString(), p, Modifier.weight(1f))
                MetricTile(strings.durationLabel.uppercase(Locale.ROOT), "~${estMinutes}m", p, Modifier.weight(1f))
            }
        }

        item {
            SpotifyWorkoutCard(onOpenSpotify = onOpenSpotify, strings = strings)
        }

        if (warmupStretch != null) {
            item {
                BlockHeader(
                    n = groupBlockBase,
                    title = strings.warmupDynamic,
                    sub = "1 ${strings.exercises}",
                    accent = p.ac,
                    textPrimary = p.tp
                )
            }
            item {
                StretchBlockCard(
                    ex = warmupStretch,
                    rightValue = "60s",
                    strings = strings,
                    p = p,
                    isDark = isDark,
                    onStartExercise = onStartExercise
                )
            }
        }

        for ((groupIndex, group) in groupNames.withIndex()) {
            val exercises = groupedByGroup[group] ?: continue
            if (exercises.isEmpty()) continue

            item {
                BlockHeader(
                    n = groupBlockBase + groupIndex,
                    title = WorkoutCycleGenerator.formatGroupName(group, strings),
                    sub = "${exercises.size} ${strings.exercises}",
                    accent = p.ac,
                    textPrimary = p.tp
                )
            }

            for (ex in exercises) {
                item {
                    WorkoutExerciseCard(
                        ex = ex,
                        restSec = restSecForExercise(ex.name, false),
                        strings = strings,
                        p = p,
                        isDark = isDark,
                        prTarget = prTarget?.takeIf { it.exerciseName == ex.name }?.text,
                        lastTime = lastSessions[ex.name]?.let { lastTimeText(it.weightKg, it.reps, isLbs) },
                        onStartExercise = onStartExercise
                    )
                }
                if (ex.sets > 0) {
                    item {
                        ExerciseSetPillsRow(
                            ex = ex,
                            completed = completed,
                            setKey = { idx -> setKey(ex.name, idx) },
                            onToggleSet = { idx ->
                                val key = setKey(ex.name, idx)
                                if (preferencesManager != null) {
                                    preferencesManager.toggleCompletedSet(key)
                                    completed = preferencesManager.getCompletedSets()
                                } else {
                                    completed = if (key in completed) completed - key else completed + key
                                }
                            },
                            p = p
                        )
                    }
                }
            }
        }

        if (cooldownStretch != null) {
            item {
                BlockHeader(
                    n = cooldownBlockNo,
                    title = strings.cooldownStretch,
                    sub = "1 ${strings.exercises}",
                    accent = p.ac,
                    textPrimary = p.tp
                )
            }
            item {
                StretchBlockCard(
                    ex = cooldownStretch,
                    rightValue = "60s",
                    strings = strings,
                    p = p,
                    isDark = isDark,
                    onStartExercise = onStartExercise
                )
            }
        }

        item {
            AppGlassCard(
                modifier = Modifier.fillMaxWidth(),
                p = p,
                cornerRadius = 20.dp,
                contentPadding = PaddingValues(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(p.ac.copy(alpha = 0.13f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.WaterDrop, contentDescription = null, tint = p.ac, modifier = Modifier.size(20.dp))
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(strings.postTitle, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = p.tp)
                        Text(strings.postBody, fontSize = 12.sp, color = p.ts)
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "${strings.waterAmount} \u2022 ${strings.proteinAmount}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = p.ac
                        )
                    }
                }
            }
        }

        item {
            val progress = if (regularExercises.isEmpty()) 0f else (doneCount.toFloat() / regularExercises.size).coerceIn(0f, 1f)
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "$doneCount/${regularExercises.size} ${strings.executedLabel}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = p.ts
                    )
                    if (sessionStart > 0L) {
                        Text(
                            formatElapsed(nowTick - sessionStart),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = JetBrainsMono,
                            color = p.ac
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(RecoveryTrack)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(progress)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(6.dp))
                            .background(p.ac)
                    )
                }
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(if (isReady) Color(0xFF4CAF50) else RecoveryOrange)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                if (isReady) strings.readyState else strings.tiredState,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = p.tp
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "${strings.recovery} $recPct%",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            fontFamily = JetBrainsMono,
                            color = p.ts
                        )
                    }
                    Button(
                        onClick = {
                            if (sessionStart > 0L) {
                                val startMs = sessionStart
                                val elapsed = System.currentTimeMillis() - startMs
                                preferencesManager?.clearSessionStart()
                                sessionStart = 0L
                                if (elapsed >= 60_000L) {
                                    val capped = minOf(elapsed, 43_200_000L)
                                    val grupa = todayWorkout.muscleGroups.joinToString(" \u2022 ") {
                                        WorkoutCycleGenerator.formatGroupName(it, strings)
                                    }
                                    onSessionStop(capped, grupa, startMs)
                                }
                            } else {
                                val now = System.currentTimeMillis()
                                preferencesManager?.setSessionStartMs(now)
                                sessionStart = now
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = p.ac, contentColor = Color.White),
                        shape = RoundedCornerShape(50),
                        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp)
                    ) {
                        if (sessionStart > 0L) {
                            Text(
                                formatElapsed(nowTick - sessionStart),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = JetBrainsMono
                            )
                        } else {
                            Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                strings.startSession.uppercase(Locale.ROOT),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.5.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun WorkoutExerciseCard(
    ex: ExerciseRecommendation,
    restSec: Int,
    strings: Strings,
    p: AppPalette,
    isDark: Boolean,
    prTarget: String? = null,
    lastTime: String? = null,
    onStartExercise: (String, String) -> Unit
) {
    // Cardul redesenat după PDF-ul „Kinetic Exercise Card”: eticheta grupei deasupra
    // titlului, titlu condensat în majuscule, „N Sets” pe pastilă + dificultatea la
    // bază, iar demo-ul GIF în panoul deschis din dreapta.
    var expanded by remember(ex.name) { mutableStateOf(false) }
    val seed = remember(ex.name) { seedForExercise(ex.name) }
    val lang = LanguageManager.getLanguage().ifEmpty { "en" }
    val groupLabel = WorkoutCycleGenerator.formatGroupName(ex.group, strings).uppercase()
    val accent = cardAccent(isDark)
    val diffLevel = difficultyLevel(false, restSec)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(p.card)
            .border(1.dp, p.bd, RoundedCornerShape(24.dp))
            .pressable { expanded = !expanded }
            .padding(20.dp)
    ) {
        Row(verticalAlignment = Alignment.Top) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    groupLabel,
                    fontFamily = BarlowCondensed,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 13.sp,
                    letterSpacing = 1.6.sp,
                    color = accent,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(6.dp))
'''


def main() -> None:
    src = io.open(PATH, encoding='utf-8').read()
    count = src.count(ANCHOR)
    assert count == 1, f'anchor găsit de {count} ori'
    out = src.replace(ANCHOR, REGION, 1)
    io.open(PATH, 'w', encoding='utf-8', newline='\n').write(out)

    code = re.sub(r'"(?:\\.|[^"\\])*"', '""', out)
    code = re.sub(r'//.*', '', code)
    print('braces delta', code.count('{') - code.count('}'))
    print('parens delta', code.count('(') - code.count(')'))
    print('lines', out.count('\n'))


if __name__ == '__main__':
    main()
