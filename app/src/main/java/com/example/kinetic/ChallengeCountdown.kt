package com.example.kinetic

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kinetic.ui.theme.JetBrainsMono
import com.example.kinetic.ui.theme.appPalette
import kotlinx.coroutines.delay

private const val DAY_MS = 24L * 60L * 60L * 1000L
private const val HOUR_MS = 60L * 60L * 1000L
private const val MIN_MS = 60L * 1000L
private const val SEC_MS = 1000L

/**
 * Timer live până la sfârșitul provocării (`endMs`). 
 * Când aproape se termină (≤ [nearEndDays] zile) devine evidențiat în accent.
 */
@Composable
fun ChallengeCountdown(
    endMs: Long,
    strings: Strings,
    isDark: Boolean,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
    nearEndDays: Int = 10
) {
    val p = appPalette(isDark)
    var now by remember { mutableStateOf(System.currentTimeMillis()) }

    LaunchedEffect(endMs) {
        while (true) {
            now = System.currentTimeMillis()
            delay(1000L)
        }
    }

    val remaining = (endMs - now).coerceAtLeast(0L)
    val days = (remaining / DAY_MS).toInt()
    val hours = ((remaining % DAY_MS) / HOUR_MS).toInt()
    val mins = ((remaining % HOUR_MS) / MIN_MS).toInt()
    val secs = ((remaining % MIN_MS) / SEC_MS).toInt()
    val ended = remaining <= 0L
    val nearEnd = !ended && days < nearEndDays

    val accentColor = if (nearEnd) p.ac else p.ts
    val bg = if (nearEnd) p.ac.copy(alpha = 0.15f) else p.ts.copy(alpha = 0.10f)

    if (ended) {
        Row(
            modifier = modifier
                .clip(RoundedCornerShape(8.dp))
                .background(p.gn.copy(alpha = 0.15f))
                .padding(horizontal = 8.dp, vertical = 4.dp)
        ) {
            Text(
                strings.challengeComplete,
                color = p.gn,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = JetBrainsMono
            )
        }
        return
    }

    val hh = hours.toString().padStart(2, '0')
    val mm = mins.toString().padStart(2, '0')
    val ss = secs.toString().padStart(2, '0')

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(bg)
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
    ) {
        if (compact) {
            Text(
                "$days ${strings.challengeDaysLeft}",
                color = accentColor,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = JetBrainsMono
            )
        } else {
            Text(
                "$days",
                color = accentColor,
                fontSize = 14.sp,
                fontWeight = FontWeight.Black,
                fontFamily = JetBrainsMono
            )
            Text(
                " ${strings.challengeDaysLeft}",
                color = accentColor,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                "  $hh:$mm:$ss",
                color = accentColor.copy(alpha = 0.85f),
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                fontFamily = JetBrainsMono
            )
        }
    }
}
