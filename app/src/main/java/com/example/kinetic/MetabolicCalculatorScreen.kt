package com.example.kinetic

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.foundation.Canvas
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material.icons.filled.Menu
import com.example.kinetic.shared.NutritionMath
import com.example.kinetic.shared.Strings
import com.example.kinetic.ui.components.InPageTopActions
import com.example.kinetic.ui.components.KineticAppBar
import com.example.kinetic.ui.components.KineticPageAppBar
import com.example.kinetic.ui.components.GradientHeroCard
import com.example.kinetic.ui.components.InsightCard
import com.example.kinetic.ui.components.KineticPrimaryButton
import com.example.kinetic.ui.components.MicroLabel
import com.example.kinetic.ui.components.StatusChip
import com.example.kinetic.ui.components.StackedMacroBar
import com.example.kinetic.ui.components.KineticBarSegment
import com.example.kinetic.ui.theme.Cream
import com.example.kinetic.ui.theme.Ember
import com.example.kinetic.ui.theme.JetBrainsMono
import com.example.kinetic.ui.theme.TanGold
import com.example.kinetic.ui.theme.EncodeSansSemiExpanded
import com.example.kinetic.ui.theme.appPalette
import kotlinx.coroutines.launch
import com.example.kinetic.ui.theme.*

/**
 * Calculator Metabolic (Faza 4 — mockup „Calculator BMR & Deficit Caloric").
 * Formulă duală: Mifflin-St Jeor (fără %grăsime) sau Katch-McArdle (cu %grăsime),
 * multiplicator PAL, obiective de deficit/surplus și distribuție macro protejată.
 *
 * La „Aplică" scrie ținta calorică în PreferencesManager → jurnalul alimentar
 * și profilul folosesc automat noua țintă (NutritionCalculator o citește cu prioritate).
 */
@Composable
fun MetabolicCalculatorScreen(
    isDark: Boolean,
    strings: Strings,
    preferencesManager: PreferencesManager,
    onBack: () -> Unit,
    onMenuClick: () -> Unit = {},
    showHeader: Boolean = true
) {
    val p = appPalette(isDark)
    val context = androidx.compose.ui.platform.LocalContext.current

    // ── Stare biometrică (preluată din profil) ───────────────────────────
    var male by remember {
        mutableStateOf(
            when (preferencesManager.getUserGender()) {
                "female" -> false
                else -> true
            }
        )
    }
    var age by remember { mutableIntStateOf(preferencesManager.getUserAge().coerceIn(10, 100)) }
    var heightCm by remember { mutableIntStateOf(preferencesManager.getUserHeight().toInt()) }
    var weightKgX10 by remember { mutableIntStateOf((preferencesManager.getUserWeight() * 10).toInt()) } // 785 = 78.5
    var bodyFatX10 by remember {
        mutableIntStateOf((preferencesManager.getUserBodyFatPercent() * 10).toInt())
    }
    var useBodyFat by remember { mutableStateOf(preferencesManager.getUserBodyFatPercent() > 0f) }
    var activity by remember {
        mutableStateOf(if (preferencesManager.getActivityLevel().isNotBlank()) preferencesManager.getActivityLevel() else "sedentary")
    }
    var goal by remember {
        mutableStateOf(
            when (preferencesManager.getFitnessGoal()) {
                "weight_loss" -> "weight_loss"
                "mass" -> "mass"
                "strength" -> "strength"
                else -> "maintenance"
            }
        )
    }
    var applied by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    // ── Calcul live (dual-formulă) ───────────────────────────────────────
    val wKg = weightKgX10 / 10f
    val bmr = if (useBodyFat && bodyFatX10 > 0) {
        NutritionMath.calculateBmrKatchMcArdle(wKg, bodyFatX10 / 10f)
    } else {
        NutritionMath.calculateBmr(wKg, heightCm.toFloat(), age, if (male) "male" else "female")
    }
    val pal = NutritionMath.activityFactor(activity)
    val tdee = bmr * pal
    val adjustment = NutritionMath.goalAdjustment(goal)
    val target = (tdee + adjustment).toInt()
    val macroTargets = NutritionMath.calculateTargets(
        target.toFloat(), wKg,
        when (goal) {
            "weight_loss", "recomposition" -> "weight_loss"
            "mass", "strength" -> "strength"
            else -> "maintenance"
        }
    )
    val bmrShare = if (tdee > 0f) (bmr / tdee).coerceIn(0f, 1f) else 0.66f

    var started by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { started = true }
    val dialProgress by animateFloatAsState(
        targetValue = if (started) bmrShare else 0f,
        animationSpec = tween(durationMillis = 900),
        label = "tdeeDial"
    )

    val kgLabel = if (preferencesManager.isLbs()) "kg" else "kg" // afișăm mereu metric intern
    val genderLabel = if (male) strings.male.ifBlank { "Masculin" } else strings.female.ifBlank { "Feminin" }

    Box(modifier = Modifier.fillMaxSize().background(Color.Transparent)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 80.dp)
        ) {
            if (showHeader) {
                InPageTopActions(onBack = onBack, onMenuClick = onMenuClick)
            }

            Column(Modifier.padding(horizontal = 16.dp)) {
                Spacer(Modifier.height(8.dp))

                // ── Header ───────────────────────────────────────────────
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            MicroLabel(strings.metabolicAiEngine.ifBlank { "AI CALIBRAT · DUAL-FORMULA ENGINE" }, color = p.ts)
                        }
                        Text(
                            "Mifflin-St Jeor & Katch-McArdle",
                            fontSize = 12.sp,
                            color = p.ts
                        )
                    }
                }
                Spacer(Modifier.height(14.dp))

                // ── Profil biometric ─────────────────────────────────────
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(p.cr)
                        .border(1.dp, p.bd, RoundedCornerShape(8.dp))
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                strings.metabolicProfile.ifBlank { "Profil Biometric" },
                                fontFamily = EncodeSansSemiExpanded, fontSize = 18.sp, fontWeight = FontWeight.SemiBold, color = p.tp
                            )
                            Text(
                                if (useBodyFat) strings.metabolicDualKatch.ifBlank { "Dual-formulă activă (Katch)" } else "Mifflin-St Jeor",
                                fontSize = 12.sp, color = p.ts
                            )
                        }
                        StatusChip(if (useBodyFat) "KATCH MODE" else "SMART SCALE", accent = Ember)
                    }

                    // Gen: Masculin / Feminin
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(50))
                            .background(p.bg)
                            .padding(4.dp)
                    ) {
                        GenderPill(strings.metabolicMale.ifBlank { "Masculin" }, male, Modifier.weight(1f), p) { male = true }
                        GenderPill(strings.metabolicFemale.ifBlank { "Feminin" }, !male, Modifier.weight(1f), p) { male = false }
                    }

                    // Vârstă / Înălțime / Greutate (stepper tiles)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        StepperTile(strings.metabolicAge.ifBlank { "VÂRSTĂ" }, "$age", strings.metabolicYears.ifBlank { "ani" }, p,
                            onMinus = { if (age > 10) age-- },
                            onPlus = { if (age < 100) age++ },
                            modifier = Modifier.weight(1f)
                        )
                        StepperTile(strings.metabolicHeight.ifBlank { "ÎNĂLȚIME" }, "$heightCm", "cm", p,
                            onMinus = { if (heightCm > 120) heightCm-- },
                            onPlus = { if (heightCm < 230) heightCm++ },
                            modifier = Modifier.weight(1f)
                        )
                        StepperTile(strings.metabolicWeight.ifBlank { "GREUTATE" }, String.format(java.util.Locale.US, "%.1f", wKg), "kg", p,
                            onMinus = { if (weightKgX10 > 300) weightKgX10-- },
                            onPlus = { if (weightKgX10 < 3000) weightKgX10++ },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // % grăsime corporală (toggle Katch-McArdle)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(p.bg)
                            .clickable { useBodyFat = !useBodyFat }
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            MicroLabel(strings.metabolicBodyFat.ifBlank { "PROCENT GRĂSIME CORPORALĂ" }, color = Ember)
                            Spacer(Modifier.height(2.dp))
                            Text(
                                if (useBodyFat) "LBM: %.1f kg".format(java.util.Locale.US, wKg * (1f - bodyFatX10 / 1000f))
                                else strings.metabolicTapKatch.ifBlank { "Tap pentru activare Katch-McArdle" },
                                fontSize = 12.sp, color = p.ts
                            )
                        }
                        Text(
                            if (useBodyFat) "%.1f%%".format(java.util.Locale.US, bodyFatX10 / 10f) else "OFF",
                            fontFamily = JetBrainsMono,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = if (useBodyFat) TanGold else p.ts
                        )
                    }
                    if (useBodyFat) {
                        BfSlider(bodyFatX10, p) { bodyFatX10 = it }
                    }
                }
                Spacer(Modifier.height(16.dp))

                // ── Nivel activitate (PAL) ───────────────────────────────
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(strings.metabolicActivityLevel.ifBlank { "Nivel Activitate Săptămânală" }, fontFamily = EncodeSansSemiExpanded, fontSize = 18.sp, fontWeight = FontWeight.SemiBold, color = p.tp)
                    MicroLabel(strings.metabolicPal.ifBlank { "MULTIPLICATOR PAL" }, color = p.ts, alpha = 0.7f)
                }
                Spacer(Modifier.height(8.dp))
                val activityLevels = listOf(
                    "sedentary" to (strings.sedentary.ifBlank { "Sedentar" }),
                    "lightly_active" to (strings.metabolicLightly.ifBlank { "Ușor Activ" }),
                    "active" to (strings.metabolicModerate.ifBlank { "Moderat" }),
                    "very_active" to (strings.metabolicIntense.ifBlank { "Intens" })
                )
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    activityLevels.forEach { (key, label) ->
                        ActivityRow(
                            label = label,
                            multiplier = NutritionMath.activityFactor(key),
                            selected = activity == key,
                            p = p
                        ) { activity = key }
                    }
                }
                Spacer(Modifier.height(16.dp))

                // ── Dial TDEE ────────────────────────────────────────────
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(p.cr)
                        .border(1.dp, p.bd, RoundedCornerShape(8.dp))
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        MicroLabel(strings.metabolicBmrVsTotal.ifBlank { "METABOLISMUL DE BAZĂ VS TOTAL" }, color = p.ts)
                        StatusChip(strings.metabolicHybrid.ifBlank { "CALCUL HIBRID" }, accent = Ember)
                    }
                    Spacer(Modifier.height(16.dp))
                    Box(contentAlignment = Alignment.Center) {
                        TdeeDial(progress = dialProgress, trackShare = bmrShare, isDark = isDark)
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            MicroLabel(strings.metabolicTdeeBurn.ifBlank { "CONSUM TDEE" }, color = p.ts)
                            Text(
                                String.format(java.util.Locale.US, "%,d", tdee.toInt()).replace(',', '.'),
                                fontFamily = JetBrainsMono,
                                fontWeight = FontWeight.Bold,
                                fontSize = 40.sp,
                                color = p.tp
                            )
                            Text(strings.metabolicKcalPerDay.ifBlank { "kcal / zi" }, fontSize = 13.sp, color = p.ts)
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        BmrTile(strings.metabolicBmrVital.ifBlank { "BMR VITAL" }, String.format(java.util.Locale.US, "%,d", bmr.toInt()).replace(',', '.'), strings.metabolicBmrVitalDesc.ifBlank { "Consum minim în repaus" }, TanGold, p, Modifier.weight(1f))
                        BmrTile(strings.metabolicActivityTef.ifBlank { "ACTIVITATE & TEF" }, "+${(tdee - bmr).toInt()}", strings.metabolicActivityTefDesc.ifBlank { "Antrenamente + digestie" }, Ember, p, Modifier.weight(1f))
                    }
                }
                Spacer(Modifier.height(16.dp))

                // ── Obiectiv & țintă deficit ─────────────────────────────
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(strings.metabolicGoalTarget.ifBlank { "Obiectiv & Țintă" }, fontFamily = EncodeSansSemiExpanded, fontSize = 18.sp, fontWeight = FontWeight.SemiBold, color = p.tp)
                    MicroLabel("${strings.metabolicSelected.ifBlank { "SELECTAT:" }} ${if (adjustment > 0) "+" else ""}$adjustment KCAL", color = Ember)
                }
                Spacer(Modifier.height(8.dp))
                val goalOptions = listOf(
                    "recomposition" to (strings.metabolicGoalRecomp.ifBlank { "Recompunere" } to strings.metabolicGoalRecompDesc.ifBlank { "-350 kcal · pierdere lentă / tonus" }),
                    "weight_loss" to (strings.metabolicGoalLoss.ifBlank { "Fat-loss moderat" } to strings.metabolicGoalLossDesc.ifBlank { "-500 kcal · echilibru catabolism minim" }),
                    "maintenance" to (strings.metabolicGoalMaint.ifBlank { "Menținere" } to strings.metabolicGoalMaintDesc.ifBlank { "±0 kcal · echilibru izocaloric" }),
                    "mass" to (strings.metabolicGoalMass.ifBlank { "Lean bulk" } to strings.metabolicGoalMassDesc.ifBlank { "+250 kcal · surplus masă curată" }),
                    "strength" to (strings.metabolicGoalStrength.ifBlank { "Forță" } to strings.metabolicGoalStrengthDesc.ifBlank { "+150 kcal · performanță neurală" })
                )
                goalOptions.forEach { (key, pair) ->
                    val (label, desc) = pair
                    GoalOptionRow(
                        label = label,
                        desc = desc,
                        adjustment = NutritionMath.goalAdjustment(key),
                        selected = goal == key,
                        p = p
                    ) { goal = key }
                    Spacer(Modifier.height(8.dp))
                }

                // ── Ținta zilnică ────────────────────────────────────────
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(p.cr)
                        .border(1.dp, Ember.copy(alpha = 0.35f), RoundedCornerShape(8.dp))
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        MicroLabel(strings.metabolicDailyTarget.ifBlank { "ȚINTA ZILNICĂ KINETIC" }, color = Ember)
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(
                                String.format(java.util.Locale.US, "%,d", target).replace(',', '.'),
                                fontFamily = JetBrainsMono,
                                fontWeight = FontWeight.Bold,
                                fontSize = 34.sp,
                                color = p.tp
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(strings.metabolicKcalPerDay.ifBlank { "kcal / zi" }, fontSize = 13.sp, color = p.ts, modifier = Modifier.padding(bottom = 5.dp))
                        }
                    }
                    StatusChip(
                        if (adjustment < 0) "${adjustment} KCAL" else (if (adjustment > 0) "+$adjustment KCAL" else "MAINTAIN"),
                        accent = if (adjustment < 0) Ember else TanGold
                    )
                }
                Spacer(Modifier.height(16.dp))

                // ── Distribuție macronutrienți ───────────────────────────
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(p.cr)
                        .border(1.dp, p.bd, RoundedCornerShape(8.dp))
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Column {
                            Text(strings.metabolicMacros.ifBlank { "Distribuție Macronutrienți" }, fontFamily = EncodeSansSemiExpanded, fontSize = 17.sp, fontWeight = FontWeight.SemiBold, color = p.tp)
                            Text(strings.metabolicMacrosDesc.ifBlank { "Protecție musculară & energie" }, fontSize = 12.sp, color = p.ts)
                        }
                        Text(
                            "$target kcal",
                            fontFamily = JetBrainsMono,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TanGold
                        )
                    }
                    val protKcal = macroTargets.proteinG * 4f
                    val carbKcal = macroTargets.carbsG * 4f
                    val fatKcal = macroTargets.fatG * 9f
                    val total = (protKcal + carbKcal + fatKcal).coerceAtLeast(1f)
                    StackedMacroBar(
                        segments = listOf(
                            KineticBarSegment(protKcal, Ember),
                            KineticBarSegment(carbKcal, TanGold),
                            KineticBarSegment(fatKcal, FatMacro)
                        ),
                        height = 10
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        MacroTile(strings.metabolicProtein.ifBlank { "PROTEINE" }, "${macroTargets.proteinG.toInt()}g", strings.metabolicOfKcal.ifBlank { "%.0f%% din kcal" }.format(java.util.Locale.US, protKcal / total * 100f), Ember, p, Modifier.weight(1f))
                        MacroTile(strings.metabolicCarbs.ifBlank { "CARBOHIDRAȚI" }, "${macroTargets.carbsG.toInt()}g", strings.metabolicOfKcal.ifBlank { "%.0f%% din kcal" }.format(java.util.Locale.US, carbKcal / total * 100f), TanGold, p, Modifier.weight(1f))
                        MacroTile(strings.metabolicFat.ifBlank { "LIPIDE" }, "${macroTargets.fatG.toInt()}g", strings.metabolicOfKcal.ifBlank { "%.0f%% din kcal" }.format(java.util.Locale.US, fatKcal / total * 100f), FatMacro, p, Modifier.weight(1f))
                    }
                }
                Spacer(Modifier.height(16.dp))

                // ── Recomandare AI ───────────────────────────────────────
                InsightCard(
                    title = strings.metabolicAiTitle.ifBlank { "Kinetic AI Engine Recomandare" },
                    body = when (goal) {
                        "weight_loss" -> strings.metabolicAiLoss.ifBlank { "Cu sesiile tale săptămânale, un deficit de 500 kcal păstrează forța și accelerează oxidarea acizilor grași fără supresie tiroidiană." }
                        "recomposition" -> strings.metabolicAiRecomp.ifBlank { "Deficitul ușor de 350 kcal susține recompoziția: proteinele la 2.0 g/kg protejează masa musculară în timp ce grăsimea scade." }
                        "maintenance" -> strings.metabolicAiMaint.ifBlank { "Menținerea izocalorică consolidează adaptările nervoase. Ținte pentru forță maximă și recuperare optimă." }
                        "mass" -> strings.metabolicAiMass.ifBlank { "Surplusul curat de 250 kcal limitează acumularea de grăsime. Carbohidrații din jurul antrenamentului alimentează creșterea." }
                        else -> strings.metabolicAiStrength.ifBlank { "Ușor surplus pentru performanță: carbohidrați înainte de sesii intense și proteine distribuite uniform pentru sinteza proteică." }
                    },
                    accent = Ember
                )
                Spacer(Modifier.height(20.dp))

                // ── Acțiuni ──────────────────────────────────────────────
                KineticPrimaryButton(
                    label = if (applied) strings.metabolicApplied.ifBlank { "Aplicat ✓ ținte în Jurnalul Alimentar" } else strings.metabolicApply.ifBlank { "Aplică noile ținte în Jurnalul Alimentar" },
                    icon = Icons.Default.PlayArrow,
                    enabled = !applied && target > 0,
                    isDark = isDark
                ) {
                    preferencesManager.setCustomCalorieTarget(target)
                    preferencesManager.setUserBodyFatPercent(if (useBodyFat) bodyFatX10 / 10f else 0f)
                    preferencesManager.setGranularActivityLevel(activity)
                    preferencesManager.setActivityLevel(activity)
                    if (age in 10..100) preferencesManager.setUserAge(age)
                    preferencesManager.setUserWeight(wKg)
                    preferencesManager.setUserHeight(heightCm.toFloat())
                    preferencesManager.setUserGender(if (male) "male" else "female")
                    applied = true
                }
                Spacer(Modifier.height(10.dp))
                SecondaryButton(
                    label = strings.metabolicRecalc.ifBlank { "Recalculează cu senzorii (Health Connect)" },
                    icon = Icons.Default.Favorite,
                    p = p
                ) {
                    val ctx = context
                    preferencesManager.setCustomCalorieTarget(0)
                    applied = false
                    kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.IO).launch {
                        val steps = com.example.kinetic.TodaySteps.refreshPedometerFromSensor(ctx)
                        kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                            if (steps != null) {
                                val newActivity = when {
                                    steps >= 8000 -> "active"
                                    steps >= 5000 -> "moderate"
                                    else -> "sedentary"
                                }
                                activity = newActivity
                                preferencesManager.setActivityLevel(newActivity)
                                preferencesManager.setGranularActivityLevel(newActivity)
                                android.widget.Toast.makeText(ctx, "Senzori: $steps pași → nivel $newActivity", android.widget.Toast.LENGTH_SHORT).show()
                            } else {
                                android.widget.Toast.makeText(ctx, "Nu s-au putut citi senzorii", android.widget.Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                }
            }
        }
    }
}



@Composable
private fun GenderPill(label: String, selected: Boolean, modifier: Modifier, p: com.example.kinetic.ui.theme.AppPalette, onClick: () -> Unit) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(if (selected) Ember else Color.Transparent)
            .clickable { onClick() }
            .padding(vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            label,
            fontWeight = FontWeight.SemiBold,
            fontSize = 14.sp,
            color = if (selected) Color.White else p.ts
        )
    }
}

@Composable
private fun StepperTile(
    label: String,
    value: String,
    unit: String,
    p: com.example.kinetic.ui.theme.AppPalette,
    onMinus: () -> Unit,
    onPlus: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(p.bg)
            .padding(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        MicroLabel(label, color = p.ts, alpha = 0.9f)
        Row(verticalAlignment = Alignment.Bottom) {
            Text(value, fontFamily = JetBrainsMono, fontWeight = FontWeight.Bold, fontSize = 22.sp, color = p.tp)
            Spacer(Modifier.width(3.dp))
            Text(unit, fontSize = 12.sp, color = p.ts, modifier = Modifier.padding(bottom = 3.dp))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StepBtn("−", p) { onMinus() }
            StepBtn("+", p) { onPlus() }
        }
    }
}

@Composable
private fun StepBtn(sym: String, p: com.example.kinetic.ui.theme.AppPalette, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(30.dp)
            .clip(CircleShape)
            .background(p.cr)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(sym, color = p.tp, fontSize = 16.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun BfSlider(valueX10: Int, p: com.example.kinetic.ui.theme.AppPalette, onChange: (Int) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        androidx.compose.material3.Slider(
            value = valueX10 / 10f,
            onValueChange = { onChange((it * 10).toInt()) },
            valueRange = 5f..50f,
            colors = androidx.compose.material3.SliderDefaults.colors(
                thumbColor = Ember,
                activeTrackColor = Ember,
                inactiveTrackColor = p.bd
            )
        )
    }
}

@Composable
private fun ActivityRow(label: String, multiplier: Float, selected: Boolean, p: com.example.kinetic.ui.theme.AppPalette, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(if (selected) Ember.copy(alpha = 0.12f) else p.cr)
            .border(
                1.dp,
                if (selected) Ember else p.bd,
                RoundedCornerShape(14.dp)
            )
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = p.tp, modifier = Modifier.weight(1f))
        Text(
            "×%.3f".format(java.util.Locale.US, multiplier),
            fontFamily = JetBrainsMono,
            fontSize = 12.sp,
            color = if (selected) Ember else p.ts
        )
        Spacer(Modifier.width(10.dp))
        Box(
            modifier = Modifier
                .size(18.dp)
                .clip(CircleShape)
                .background(if (selected) Ember else Color.Transparent)
                .border(2.dp, if (selected) Ember else p.bd, CircleShape)
        )
    }
}

@Composable
private fun TdeeDial(progress: Float, trackShare: Float, isDark: Boolean) {
    val trackColor = if (isDark) DialTrackDark else DialTrackLight
    Canvas(modifier = Modifier.size(190.dp)) {
        val stroke = Stroke(width = 22f, cap = StrokeCap.Round)
        val inset = stroke.width / 2 + 2f
        drawArc(
            color = trackColor,
            startAngle = 0f, sweepAngle = 360f, useCenter = false,
            style = stroke, size = size.copy(size.width - inset * 2, size.height - inset * 2),
            topLeft = androidx.compose.ui.geometry.Offset(inset, inset)
        )
        // Arcul BMR (tan solid) — porțiunea fixă din TDEE
        drawArc(
            color = TanGold,
            startAngle = -90f, sweepAngle = 360f * trackShare, useCenter = false,
            style = stroke, size = size.copy(size.width - inset * 2, size.height - inset * 2),
            topLeft = androidx.compose.ui.geometry.Offset(inset, inset)
        )
        // Arcul activității (roșu Ember solid) — progresul animat peste track
        drawArc(
            color = Ember,
            startAngle = -90f,
            sweepAngle = 360f * progress,
            useCenter = false,
            style = stroke, size = size.copy(size.width - inset * 2, size.height - inset * 2),
            topLeft = androidx.compose.ui.geometry.Offset(inset, inset)
        )
    }
}

@Composable
private fun BmrTile(label: String, value: String, caption: String, accent: Color, p: com.example.kinetic.ui.theme.AppPalette, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(p.bg)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Box(Modifier.size(6.dp).clip(CircleShape).background(accent))
            MicroLabel(label, color = p.ts)
        }
        Row(verticalAlignment = Alignment.Bottom) {
            Text(value, fontFamily = JetBrainsMono, fontWeight = FontWeight.Bold, fontSize = 22.sp, color = p.tp)
            Spacer(Modifier.width(4.dp))
            Text("kcal", fontSize = 12.sp, color = p.ts, modifier = Modifier.padding(bottom = 3.dp))
        }
        Text(caption, fontSize = 12.sp, color = p.ts.copy(alpha = 0.7f), lineHeight = 13.sp)
    }
}

@Composable
private fun GoalOptionRow(label: String, desc: String, adjustment: Int, selected: Boolean, p: com.example.kinetic.ui.theme.AppPalette, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(if (selected) Ember.copy(alpha = 0.12f) else p.cr)
            .border(1.dp, if (selected) Ember.copy(alpha = 0.6f) else p.bd, RoundedCornerShape(14.dp))
            .clickable { onClick() }
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(label, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = if (selected) p.tp else p.ts)
                Text(
                    if (adjustment > 0) "+$adjustment" else "$adjustment",
                    fontFamily = JetBrainsMono,
                    fontSize = 12.sp,
                    color = if (adjustment < 0) Ember else TanGold
                )
            }
            Text(desc, fontSize = 12.sp, color = p.ts.copy(alpha = 0.75f))
        }
        Box(
            modifier = Modifier
                .size(20.dp)
                .clip(CircleShape)
                .background(if (selected) Ember else Color.Transparent)
                .border(2.dp, if (selected) Ember else p.bd, CircleShape)
        )
    }
}

@Composable
private fun MacroTile(label: String, value: String, caption: String, accent: Color, p: com.example.kinetic.ui.theme.AppPalette, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(p.bg)
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            Box(Modifier.size(5.dp).clip(CircleShape).background(accent))
            MicroLabel(label, color = accent)
        }
        Row(verticalAlignment = Alignment.Bottom) {
            Text(value, fontFamily = JetBrainsMono, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = p.tp)
        }
        Text(caption, fontSize = 12.sp, color = p.ts.copy(alpha = 0.7f))
    }
}

@Composable
private fun SecondaryButton(label: String, icon: androidx.compose.ui.graphics.vector.ImageVector, p: com.example.kinetic.ui.theme.AppPalette, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(26.dp))
            .background(p.cr)
            .border(1.dp, p.bd, RoundedCornerShape(26.dp))
            .clickable { onClick() }
            .padding(horizontal = 20.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = p.tp, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(8.dp))
        Text(label, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = p.tp)
    }
}

