package com.example.kinetic

/**
 * OneRM Calculator calculates your One Repetition Maximum (1RM) using multiple formulas.
 *
 * 1RM represents the maximum weight you can lift for one repetition.
 * The calculator provides estimates using 7 different formulas:
 * - Epley: weight * (1 + reps/30)
 * - Brzycki: weight * (36/(37 - reps))
 * - Lombardi: weight * reps^0.10
 * - O'Conner: weight * (1 + reps * 0.025)
 * - Mayhew: weight * (100 / (52.2 + 41.9 * exp(-0.055 * reps)))
 * - Wathen: weight * (100 / (48.8 + 53.8 * exp(-0.075 * reps)))
 * - Lander: weight * (100 / (101.3 - 2.67123 * reps))
 *
 * Usage: Input weight and reps to estimate 1RM and calculate intensity zones
 * for strength, hypertrophy, and endurance training.
 */

import androidx.compose.foundation.clickable
import com.example.kinetic.ui.components.pressable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kinetic.ui.components.AppGlassCard
import com.example.kinetic.ui.theme.*
import com.example.kinetic.ui.theme.JetBrainsMono
import java.util.Locale
import com.example.kinetic.shared.calculate1RM
import com.example.kinetic.shared.getRepsForPercent

/**
 * F1 batch 1: pure math (OneRMResult, calculate1RM, getRepsForPercent) moved to
 * :shared (StrengthCalculators.kt). UI below unchanged thanks to the aliases.
 */
typealias OneRMResult = com.example.kinetic.shared.OneRMResult

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OneRMContent(
    strings: Strings,
    isDark: Boolean,
    onUseWeight: (Double) -> Unit = {}
) {
    val p = appPalette(isDark)

    var weight by remember { mutableStateOf("") }
    var reps by remember { mutableStateOf("") }
    val weightVal = weight.toDoubleOrNull() ?: 0.0
    val repsVal = reps.toIntOrNull() ?: 0
    val results = remember(weightVal, repsVal) { calculate1RM(weightVal, repsVal) }
    val best1RM = results.maxByOrNull { it.weight }?.weight ?: 0.0

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Spacer(Modifier.height(4.dp))

            AppGlassCard(
                modifier = Modifier.fillMaxWidth(),
                p = p,
                cornerRadius = 16.dp
            ) {
                Text(
                    strings.oneRmCalcNote,
                    color = p.ts,
                    fontSize = 13.sp,
                    lineHeight = 18.sp
                )
            }

            AppGlassCard(
                modifier = Modifier.fillMaxWidth(),
                p = p,
                cornerRadius = 16.dp
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(strings.weightKgLabel, color = p.ts, fontSize = 13.sp)
                            Spacer(Modifier.height(4.dp))
                            OutlinedTextField(
                                value = weight,
                                onValueChange = { weight = it.filter { c -> c.isDigit() || c == '.' } },
                                placeholder = { Text("e.g. 100", color = p.ts.copy(alpha = 0.5f)) },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                suffix = { Text("kg", color = p.ts) },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = p.ac,
                                    unfocusedBorderColor = p.ts.copy(alpha = 0.3f),
                                    cursorColor = p.ac,
                                    focusedTextColor = p.tp,
                                    unfocusedTextColor = p.tp
                                ),
                                shape = RoundedCornerShape(10.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(strings.repsLabel, color = p.ts, fontSize = 13.sp)
                            Spacer(Modifier.height(4.dp))
                            OutlinedTextField(
                                value = reps,
                                onValueChange = { reps = it.filter { c -> c.isDigit() } },
                                placeholder = { Text("e.g. 5", color = p.ts.copy(alpha = 0.5f)) },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = p.ac,
                                    unfocusedBorderColor = p.ts.copy(alpha = 0.3f),
                                    cursorColor = p.ac,
                                    focusedTextColor = p.tp,
                                    unfocusedTextColor = p.tp
                                ),
                                shape = RoundedCornerShape(10.dp)
                            )
                        }
                    }
                }
            }

            if (results.isNotEmpty()) {
                // Tap pe erou trimite 1RM-ul in tab-ul Discuri.
                AppGlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .pressable { onUseWeight(best1RM) },
                    p = p,
                    cornerRadius = 16.dp
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(strings.estimated1rm, color = p.ts, fontSize = 13.sp)
                        Text(
                            "${String.format(Locale.US, "%.1f", best1RM)} kg",
                            color = p.ac,
                            fontWeight = FontWeight.Bold,
                            fontSize = 32.sp,
                            fontFamily = JetBrainsMono
                        )
                    }
                }

                Spacer(Modifier.height(8.dp))
                Text(strings.intensityZones, color = p.tp, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)

                val zones = listOf(
                    0.95 to strings.zoneStrength,
                    0.85 to strings.zoneStrengthHypertrophy,
                    0.75 to strings.zoneHypertrophy,
                    0.65 to strings.zoneHypertrophyEndurance,
                    0.55 to strings.zoneEndurance
                )

                zones.forEach { (pct, label) ->
                    // Tap pe zona trimite greutatea zonei in tab-ul Discuri.
                    AppGlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .pressable { onUseWeight(best1RM * pct) },
                        p = p,
                        cornerRadius = 12.dp
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${(pct * 100).toInt()}%", color = p.ac, fontWeight = FontWeight.Bold, fontSize = 14.sp, fontFamily = JetBrainsMono)
                                Text(label, color = p.ts, fontSize = 12.sp)
                            }
                            Text(
                                "${String.format(Locale.US, "%.1f", best1RM * pct)} kg",
                                color = p.tp,
                                fontWeight = FontWeight.SemiBold,
                                fontFamily = JetBrainsMono
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(AppConstants.BOTTOM_NAV_PADDING))
        }
}
