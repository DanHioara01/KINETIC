package com.example.kinetic

import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.kinetic.shared.ExerciseDefinition
import com.example.kinetic.ui.theme.BarlowCondensed
import com.example.kinetic.ui.theme.DarkCard
import com.example.kinetic.ui.theme.DarkCardHover
import com.example.kinetic.ui.theme.Ember
import com.example.kinetic.ui.theme.EmberDark
import com.example.kinetic.ui.theme.EmberLight
import com.example.kinetic.ui.theme.JetBrainsMono
import com.example.kinetic.ui.theme.LightCardHover
import com.example.kinetic.ui.theme.LightDividerGray
import com.example.kinetic.ui.theme.LightTextPrimary
import com.example.kinetic.ui.theme.LightTextSecondary
import com.example.kinetic.ui.theme.RecoveryYellow
import com.example.kinetic.ui.theme.appPalette

// ─────────────────────────────────────────────────────────────
// Culori semantice pentru ecranul de sesiune (dark + light).
// ─────────────────────────────────────────────────────────────
data class SessionColors(
    val bg: Color,
    val card: Color,
    val cardAlt: Color,
    val border: Color,
    val text: Color,
    val muted: Color,
    val accent: Color,
    val accentText: Color,
    val track: Color
)

@Composable
fun sessionColors(isDark: Boolean): SessionColors {
    val p = appPalette(isDark)
    return SessionColors(
        bg = p.bg,
        card = if (isDark) DarkCard else Color.White,
        cardAlt = if (isDark) DarkCardHover else LightCardHover,
        border = if (isDark) Color.White.copy(alpha = 0.10f) else LightDividerGray.copy(alpha = 0.75f),
        text = if (isDark) p.tp else LightTextPrimary,
        muted = if (isDark) p.ts else LightTextSecondary,
        accent = Ember,
        accentText = if (isDark) EmberLight else EmberDark,
        track = if (isDark) Color.White.copy(alpha = 0.10f) else Color.Black.copy(alpha = 0.08f)
    )
}

// ─────────────────────────────────────────────────────────────
// Header: back + eyebrow + titlu + favorite
// ─────────────────────────────────────────────────────────────
@Composable
fun SessionTopBar(
    eyebrow: String,
    title: String,
    isDark: Boolean,
    onBack: () -> Unit,
    isFavorite: Boolean = false,
    onToggleFavorite: (() -> Unit)? = null,
    trailing: @Composable (() -> Unit)? = null
) {
    val c = sessionColors(isDark)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(c.cardAlt)
                .border(1.dp, c.border, RoundedCornerShape(16.dp))
                .clickable(onClick = onBack),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painterResource(R.drawable.ic_back_arrow),
                contentDescription = null,
                tint = c.text,
                modifier = Modifier.size(20.dp)
            )
        }

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = eyebrow.uppercase(),
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 2.sp,
                color = c.muted,
                maxLines = 1
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = title,
                fontFamily = BarlowCondensed,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.5.sp,
                color = c.text,
                maxLines = 1,
                overflow = TextOverflow.Clip,
                modifier = Modifier
                    .fillMaxWidth()
                    .basicMarquee(iterations = Int.MAX_VALUE, initialDelayMillis = 0, repeatDelayMillis = 500, velocity = 15.dp)
            )
        }

        trailing?.invoke()

        if (onToggleFavorite != null) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(c.cardAlt)
                    .border(1.dp, c.border, RoundedCornerShape(16.dp))
                    .clickable(onClick = onToggleFavorite),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    if (isFavorite) Icons.Default.Star else Icons.Default.StarBorder,
                    contentDescription = null,
                    tint = if (isFavorite) RecoveryYellow else c.muted,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────
// Progres: „1 / 20   EXERCISE" + bară
// ─────────────────────────────────────────────────────────────
@Composable
fun SessionProgressBlock(
    index: Int,
    total: Int,
    isDark: Boolean,
    label: String,
    modifier: Modifier = Modifier
) {
    val c = sessionColors(isDark)
    val progress = if (total > 0) (index + 1).toFloat() / total else 0f
    Column(modifier = modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "${index + 1} / $total",
                fontFamily = JetBrainsMono,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = c.text
            )
            Spacer(Modifier.width(16.dp))
            Text(
                text = label.uppercase(),
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium,
                letterSpacing = 1.8.sp,
                color = c.muted
            )
        }
        Spacer(Modifier.height(8.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(3.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(c.track)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(progress.coerceIn(0.02f, 1f))
                    .fillMaxSize()
                    .clip(RoundedCornerShape(3.dp))
                    .background(c.accent)
            )
        }
    }
}

// ─────────────────────────────────────────────────────────────
// Hero alb cu GIF + tag-uri
// ─────────────────────────────────────────────────────────────
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SessionHeroCard(
    exercise: ExerciseDefinition,
    muscleGroup: String,
    isDark: Boolean,
    strings: Strings,
    modifier: Modifier = Modifier
) {
    val c = sessionColors(isDark)
    val tags = buildList {
        add(LanguageManager.translateMuscleGroup(muscleGroup, strings).uppercase())
        if (exercise.equipment.isNotBlank()) {
            add(LanguageManager.translateEquipment(exercise.equipment, strings).uppercase())
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(Color.White)
            .border(1.dp, LightDividerGray.copy(alpha = 0.6f), RoundedCornerShape(18.dp))
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(210.dp)
        ) {
            val gifUrl = ExerciseGifs.getGif(exercise.nume)
            if (gifUrl != null) {
                AsyncImage(
                    model = gifUrl,
                    contentDescription = exercise.nume,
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
                        painterResource(R.drawable.ic_tab_train),
                        contentDescription = null,
                        tint = LightTextSecondary.copy(alpha = 0.5f),
                        modifier = Modifier.size(30.dp)
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = strings.exercise.uppercase(),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        letterSpacing = 1.2.sp,
                        color = LightTextSecondary
                    )
                }
            }
        }

        FlowRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            tags.forEach { tag ->
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .border(1.dp, LightDividerGray, RoundedCornerShape(50))
                        .padding(horizontal = 18.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = tag,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        letterSpacing = 1.sp,
                        color = LightTextPrimary
                    )
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────
// Titlu de secțiune cu bară roșie
// ─────────────────────────────────────────────────────────────
@Composable
fun SessionSectionHeader(
    title: String,
    isDark: Boolean,
    modifier: Modifier = Modifier,
    trailing: String? = null
) {
    val c = sessionColors(isDark)
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .width(3.dp)
                .height(20.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(c.accent)
        )
        Spacer(Modifier.width(10.dp))
        Text(
            text = title,
            fontFamily = BarlowCondensed,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.5.sp,
            color = c.text
        )
        Spacer(Modifier.weight(1f))
        if (trailing != null) {
            Text(
                text = trailing.uppercase(),
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium,
                letterSpacing = 1.6.sp,
                color = c.muted
            )
        }
    }
}

// ─────────────────────────────────────────────────────────────
// Card generic
// ─────────────────────────────────────────────────────────────
@Composable
fun SessionCard(
    isDark: Boolean,
    modifier: Modifier = Modifier,
    background: Color? = null,
    contentPadding: PaddingValues = PaddingValues(0.dp),
    content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit
) {
    val c = sessionColors(isDark)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(background ?: c.card)
            .border(1.dp, c.border, RoundedCornerShape(20.dp))
            .padding(contentPadding),
        content = content
    )
}

// ─────────────────────────────────────────────────────────────
// Rest timer card
// ─────────────────────────────────────────────────────────────
@Composable
fun RestTimerCard(
    restSeconds: Int,
    remainingSeconds: Int,
    isDark: Boolean,
    strings: Strings,
    onStart: () -> Unit,
    onStop: () -> Unit,
    onEditDuration: () -> Unit,
    modifier: Modifier = Modifier
) {
    val c = sessionColors(isDark)
    val running = remainingSeconds > 0
    val shown = if (running) remainingSeconds else restSeconds
    val timeText = "${shown / 60}:${(shown % 60).toString().padStart(2, '0')}"
    val progress = if (running && restSeconds > 0) remainingSeconds.toFloat() / restSeconds else 0f

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(c.cardAlt)
            .border(1.dp, c.border, RoundedCornerShape(20.dp))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = strings.betweenSets.ifBlank { "BETWEEN SETS" }.uppercase(),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 1.6.sp,
                    color = c.muted
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = strings.restTimerLabel.ifBlank { "Rest timer" },
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = c.text
                )
            }
            Text(
                text = timeText,
                fontFamily = JetBrainsMono,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = c.text,
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(onClick = onEditDuration)
                    .padding(horizontal = 6.dp, vertical = 4.dp)
            )
            Spacer(Modifier.width(10.dp))
            Box(
                modifier = Modifier
                    .height(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (isDark) Color.White else LightTextPrimary)
                    .clickable { if (running) onStop() else onStart() }
                    .padding(horizontal = 20.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (running) strings.stop.ifBlank { "Stop" } else strings.start.ifBlank { "Start" },
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (isDark) LightTextPrimary else Color.White
                )
            }
        }
        if (running) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp)
                    .background(c.track)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progress.coerceIn(0f, 1f))
                        .fillMaxSize()
                        .background(c.accent)
                )
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────
// FOCUS ON FORM
// ─────────────────────────────────────────────────────────────
@Composable
fun FormTipsCard(
    tips: List<String>,
    isDark: Boolean,
    strings: Strings,
    modifier: Modifier = Modifier
) {
    val c = sessionColors(isDark)
    if (tips.isEmpty()) return
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .width(3.dp)
                .height(if (tips.size > 1) 68.dp else 40.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(c.accent)
        )
        Spacer(Modifier.width(12.dp))
        Column {
            Text(
                text = strings.focusOnForm.ifBlank { "FOCUS ON FORM" }.uppercase(),
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium,
                letterSpacing = 1.6.sp,
                color = c.muted
            )
            Spacer(Modifier.height(6.dp))
            tips.forEachIndexed { i, tip ->
                if (i > 0) Spacer(Modifier.height(4.dp))
                Text(
                    text = tip,
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    color = c.text
                )
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────
// Card compact cu link (istoric / PR & volum)
// ─────────────────────────────────────────────────────────────
@Composable
fun SessionLinkCard(
    title: String,
    description: String,
    linkLabel: String,
    isDark: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val c = sessionColors(isDark)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(c.card)
            .border(1.dp, c.border, RoundedCornerShape(18.dp))
            .clickable(onClick = onClick),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .width(3.dp)
                .height(84.dp)
                .background(c.accent)
        )
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
            Text(
                text = title,
                fontFamily = BarlowCondensed,
                fontSize = 21.sp,
                fontWeight = FontWeight.Bold,
                color = c.text
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = description,
                fontSize = 13.sp,
                lineHeight = 18.sp,
                color = c.muted
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = linkLabel,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = c.accentText,
                textDecoration = TextDecoration.Underline
            )
        }
    }
}

// ─────────────────────────────────────────────────────────────
// CTA NEXT EXERCISE
// ─────────────────────────────────────────────────────────────
@Composable
fun NextExerciseCta(
    text: String,
    isDark: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(
                Brush.horizontalGradient(listOf(Ember, EmberDark))
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = text.uppercase(),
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

// ─────────────────────────────────────────────────────────────
// Footer
// ─────────────────────────────────────────────────────────────
@Composable
fun SessionFooter(text: String, isDark: Boolean, modifier: Modifier = Modifier) {
    val c = sessionColors(isDark)
    Text(
        text = text,
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 20.dp, bottom = 4.dp),
        fontSize = 12.sp,
        color = c.muted.copy(alpha = 0.7f),
        textAlign = TextAlign.Center
    )
}

// ─────────────────────────────────────────────────────────────
// Dialog durată pauză
// ─────────────────────────────────────────────────────────────
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RestDurationDialog(
    currentSeconds: Int,
    isDark: Boolean,
    strings: Strings,
    onDismiss: () -> Unit,
    onConfirm: (Int) -> Unit,
    presets: List<Int> = listOf(60, 90, 120, 180)
) {
    val c = sessionColors(isDark)
    var seconds by remember { mutableIntStateOf(currentSeconds.coerceIn(5, 900)) }
    var customText by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = c.card,
        titleContentColor = c.text,
        textContentColor = c.muted,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Timer, contentDescription = null, tint = c.accentText, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    text = strings.editRestDuration.ifBlank { "Rest duration" },
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            }
        },
        text = {
            Column {
                Text(
                    text = strings.betweenSets.ifBlank { "BETWEEN SETS" }.uppercase(),
                    fontSize = 10.sp,
                    letterSpacing = 1.4.sp,
                    color = c.muted
                )
                Spacer(Modifier.height(10.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(60, 90, 120, 180).let { defaultPresets ->
                        (if (presets.isEmpty()) defaultPresets else presets).forEach { preset ->
                        val selected = seconds == preset
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (selected) c.accent.copy(alpha = 0.14f) else c.cardAlt)
                                .border(
                                    1.dp,
                                    if (selected) c.accent.copy(alpha = 0.5f) else c.border,
                                    RoundedCornerShape(10.dp)
                                )
                                .clickable {
                                    seconds = preset
                                    customText = ""
                                }
                                .padding(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = "${preset / 60}:${(preset % 60).toString().padStart(2, '0')}",
                                fontFamily = JetBrainsMono,
                                fontSize = 13.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                color = if (selected) c.accentText else c.text
                            )
                        }
                    }
                    }
                }
                Spacer(Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    StepButton(text = "−15s", isDark = isDark) {
                        seconds = (seconds - 15).coerceAtLeast(5)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "${seconds / 60}:${(seconds % 60).toString().padStart(2, '0')}",
                            fontFamily = JetBrainsMono,
                            fontSize = 30.sp,
                            fontWeight = FontWeight.Bold,
                            color = c.text
                        )
                        Text(
                            text = "${seconds}s",
                            fontSize = 11.sp,
                            color = c.muted
                        )
                    }
                    StepButton(text = "+15s", isDark = isDark) {
                        seconds = (seconds + 15).coerceAtMost(900)
                    }
                }
                Spacer(Modifier.height(16.dp))
                HorizontalDivider(color = c.border)
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = customText,
                    onValueChange = { raw ->
                        customText = raw.filter { it.isDigit() }.take(3)
                        customText.toIntOrNull()?.let { if (it in 5..900) seconds = it }
                    },
                    label = { Text(strings.restDurationHint.ifBlank { "Seconds" }, fontSize = 12.sp) },
                    placeholder = { Text("60", fontSize = 13.sp) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(seconds) }) {
                Text(
                    text = strings.save.ifBlank { "Save" },
                    color = c.accentText,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(strings.cancel.ifBlank { "Cancel" }, color = c.muted)
            }
        }
    )
}

@Composable
private fun StepButton(text: String, isDark: Boolean, onClick: () -> Unit) {
    val c = sessionColors(isDark)
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(c.cardAlt)
            .border(1.dp, c.border, RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 9.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontFamily = JetBrainsMono,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color = c.text
        )
    }
}

// ─────────────────────────────────────────────────────────────
// Sfaturi de formă pe grupă musculară (EN + RO)
// ─────────────────────────────────────────────────────────────
fun formTipsFor(muscleGroup: String): List<String> {
    val ro = LanguageManager.getLanguage().startsWith("ro", ignoreCase = true)
    val g = muscleGroup.lowercase()
    return when {
        g.contains("piept") || g.contains("chest") -> if (ro) listOf(
            "Ține tălpile lipite de sol și coboară bara controlat.",
            "Împinge fără să blochezi complet coatele sus.",
            "Menține omoplații retrași pe toată durata seriei."
        ) else listOf(
            "Keep your feet planted and lower the bar with control.",
            "Press up without locking out your elbows.",
            "Keep your shoulder blades retracted through the set."
        )

        g.contains("spate") || g.contains("back") -> if (ro) listOf(
            "Trage cu coatele, nu cu mâinile.",
            "Începe fiecare repetare din omoplați, nu din lombar.",
            "Evită balansul — trunchiul rămâne stabil."
        ) else listOf(
            "Pull with your elbows, not your hands.",
            "Start every rep from the shoulder blades, not the lower back.",
            "Avoid swinging — keep the torso stable."
        )

        g.contains("umeri") || g.contains("shoulder") -> if (ro) listOf(
            "Ridică până la nivelul umerilor, fără să strângi din gât.",
            "Coboară controlat, fără să lași greutatea să cadă.",
            "Menține coastele jos, fără hiperextensie lombară."
        ) else listOf(
            "Raise to shoulder height without shrugging.",
            "Lower under control — don't let the weight drop.",
            "Keep the ribs down, avoid arching the lower back."
        )

        g.contains("biceps") || g.contains("triceps") || g.contains("arms") || g.contains("braț") -> if (ro) listOf(
            "Fixază coatele lângă corp pe toată repetarea.",
            "Control complet: fără elan din șold.",
            "Extinde complet, dar fără să blochezi articulația."
        ) else listOf(
            "Keep your elbows pinned to your sides.",
            "Full control — no momentum from the hips.",
            "Extend fully without locking the joint."
        )

        g.contains("picioare") || g.contains("legs") || g.contains("fese") || g.contains("glute") -> if (ro) listOf(
            "Împinge prin mijlocul tălpii, genunchii urmăresc vârfurile.",
            "Coboară până simți întinderea, fără să rotunjești spatele.",
            "Strânge fesierii sus, fără hiperextensie."
        ) else listOf(
            "Drive through mid-foot, knees tracking over toes.",
            "Lower until you feel the stretch without rounding your back.",
            "Squeeze the glutes at the top without overextending."
        )

        g.contains("gambe") || g.contains("calf") -> if (ro) listOf(
            "Suspendă călcâiul pentru amplitudine completă.",
            "Ridică până sus și ține o secundă.",
            "Coboară lent, până simți întinderea."
        ) else listOf(
            "Let the heel drop for full range.",
            "Rise all the way up and hold for a second.",
            "Lower slowly until you feel the stretch."
        )

        g.contains("abdomen") || g.contains("core") || g.contains("burt") -> if (ro) listOf(
            "Expiră la fiecare repetare, coastele spre bazin.",
            "Mișcarea vine din trunchi, nu din gât.",
            "Menține lombarul lipit de sol."
        ) else listOf(
            "Exhale on each rep, ribs toward hips.",
            "Move from the trunk, not the neck.",
            "Keep your lower back pressed into the floor."
        )

        g.contains("antebrate") || g.contains("forearm") -> if (ro) listOf(
            "Mișcă doar din încheietură, antebrațul rămâne fix.",
            "Amplitudine completă, fără elan.",
            "Folosește o greutate pe care o controlezi."
        ) else listOf(
            "Move only at the wrist, keep the forearm fixed.",
            "Full range, no momentum.",
            "Use a weight you can control."
        )

        else -> if (ro) listOf(
            "Încălzește-te înainte de prima serie grea.",
            "Menține o respirație constantă pe tot parcursul.",
            "Oprește seria cu 1–2 repetări înainte de eșec."
        ) else listOf(
            "Warm up before your first heavy set.",
            "Keep your breathing steady throughout.",
            "Stop the set 1–2 reps before failure."
        )
    }
}
