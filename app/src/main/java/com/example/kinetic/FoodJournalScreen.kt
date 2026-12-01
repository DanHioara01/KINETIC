package com.example.kinetic

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import com.example.kinetic.ui.components.pressable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.res.painterResource
import com.example.kinetic.ui.components.AppGlassCard
import com.example.kinetic.ui.components.InPageTopActions
import com.example.kinetic.ui.components.KineticAppBar
import com.example.kinetic.ui.components.KineticPageAppBar
import com.example.kinetic.ui.theme.*
import com.example.kinetic.ui.theme.appPalette
import com.example.kinetic.ui.theme.AppPalette
import com.example.kinetic.ui.theme.JetBrainsMono
import java.text.SimpleDateFormat
import java.util.*

data class DailyMacros(
    val calories: Double = 0.0,
    val protein: Double = 0.0,
    val carbs: Double = 0.0,
    val fat: Double = 0.0,
    val fiber: Double = 0.0
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FoodJournalScreen(
    isDark: Boolean,
    strings: Strings,
    entries: List<FoodEntity>,
    onDelete: (FoodEntity) -> Unit,
    onScanBarcode: () -> Unit,
    onAddManual: () -> Unit,
    onBack: () -> Unit,
    onMenuClick: () -> Unit = {},
    userId: String,
    onLoggedRecipe: () -> Unit = {},
    preferencesManager: PreferencesManager,
    onScanPhoto: () -> Unit = {}
) {
    val p = appPalette(isDark)

    val dateFormat = remember { SimpleDateFormat("dd MMM yyyy", Locale.getDefault()) }
    val timeFormat = remember { SimpleDateFormat("HH:mm", Locale.getDefault()) }

    val today = remember {
        Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }
    val tomorrow = remember { today + 86400000L }

    val todayEntries = remember(entries) {
        entries.filter { it.timestamp in today until tomorrow }
    }

    val todayMacros = remember(todayEntries) {
        DailyMacros(
            calories = todayEntries.sumOf { it.calories },
            protein = todayEntries.sumOf { it.proteinG },
            carbs = todayEntries.sumOf { it.carbsG },
            fat = todayEntries.sumOf { it.fatG },
            fiber = todayEntries.sumOf { it.fiberG }
        )
    }

    val nutritionTargets = remember { NutritionCalculator.getTargets(preferencesManager) }

    val mealGroups = remember(todayEntries) {
        todayEntries.groupBy { it.mealType }
    }

    var foodTab by remember { mutableIntStateOf(0) }
    val tabTitles = listOf(
        strings.tabJournal.ifBlank { "Journal" },
        strings.tabRecipes.ifBlank { "Recipes" },
        strings.tabMetabolic.ifBlank { "Metabolic" }
    )
    val tabIcons = listOf(Icons.Default.MenuBook, Icons.Default.RestaurantMenu, Icons.Default.Calculate)

    Scaffold(
        containerColor = Color.Transparent
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            InPageTopActions(onBack = onBack, onMenuClick = onMenuClick)
            // Tabs „segment”: track din paletă (dark/light) + pastilă activă care ALUNECĂ (spring).
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(p.cr)
                    .border(1.dp, p.bd, RoundedCornerShape(8.dp))
                    .padding(5.dp)
            ) {
                val slot = maxWidth / tabTitles.size
                val xOffset by animateDpAsState(
                    targetValue = slot * foodTab,
                    animationSpec = spring(dampingRatio = 0.85f, stiffness = 320f),
                    label = "segTab"
                )
                // Box intermediar: se dimensionează după Row (înălțimea reală a tab-ului),
                // ca să nu moștenească height-ul nelimitat al Column-ului.
                Box(modifier = Modifier.fillMaxWidth()) {
                    // Wrapper cu size definit (= Row) ca anchor pentru pastilă.
                    Box(modifier = Modifier.matchParentSize()) {
                        // Pastila activă care alunecă între poziții.
                        Box(
                            modifier = Modifier
                                .align(Alignment.CenterStart)
                                .offset { IntOffset(xOffset.roundToPx(), 0) }
                                .width(slot)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(15.dp))
                                .background(p.ac, RoundedCornerShape(15.dp))
                        )
                    }
                    Row(modifier = Modifier.fillMaxWidth()) {
                        tabTitles.forEachIndexed { idx, title ->
                            val sel = foodTab == idx
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(15.dp))
                                    .pressable { foodTab = idx }
                                    .padding(vertical = 9.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    imageVector = tabIcons[idx],
                                    contentDescription = null,
                                    tint = if (sel) Color.White else p.ts,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.height(3.dp))
                                Text(
                                    title,
                                    fontWeight = if (sel) FontWeight.Bold else FontWeight.Medium,
                                    color = if (sel) Color.White else p.ts,
                                    fontSize = 12.sp,
                                    maxLines = 1,
                                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
            Box(modifier = Modifier.fillMaxSize().weight(1f)) {
                // Tranziție premium pe schimbarea cardului: fade + slide laterală după direcție + scale subtil.
                AnimatedContent(
                    targetState = foodTab,
                    transitionSpec = {
                        val dir = if (targetState > initialState) 1 else -1
                        (fadeIn(tween(280)) + slideInHorizontally(tween(280)) { it / 6 * dir } + scaleIn(
                            initialScale = 0.98f, animationSpec = tween(280)
                        )) togetherWith
                            (fadeOut(tween(180)) + slideOutHorizontally(tween(180)) { -it / 6 * dir } + scaleOut(
                                targetScale = 0.98f, animationSpec = tween(180)
                            ))
                    },
                    label = "foodTabSwap"
                ) { tab ->
                    when (tab) {
                        1 -> RecipesTabContent(
                            isDark = isDark,
                            strings = strings,
                            userId = userId,
                            onLoggedRecipe = onLoggedRecipe
                        )
                        2 -> MetabolicCalculatorScreen(
                            isDark = isDark,
                            strings = strings,
                            preferencesManager = preferencesManager,
                            onBack = onBack,
                            onMenuClick = onMenuClick,
                            showHeader = false
                        )
                        else -> LazyColumn(
            modifier = Modifier
                .fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = AppConstants.BOTTOM_NAV_PADDING),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                MacrosOverviewCard(
                    isDark = isDark,
                    strings = strings,
                    macros = todayMacros,
                    targets = nutritionTargets,
                    p = p
                )
            }

            item {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Button(
                            onClick = onScanBarcode,
                            modifier = Modifier
                                .weight(1f)
                                .height(52.dp)
                                .background(buttonBg(isDark), RoundedCornerShape(12.dp)),
                            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent, contentColor = buttonText(isDark)),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                        ) {
                        Icon(Icons.Default.CameraAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            strings.scanBarcode.ifBlank { strings.scan },
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                        )
                        }
                        Button(
                            onClick = onAddManual,
                            modifier = Modifier
                                .weight(1f)
                                .height(52.dp)
                                .background(buttonBg(isDark), RoundedCornerShape(12.dp)),
                            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent, contentColor = buttonText(isDark)),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                strings.add,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                            )
                        }
                    }
                    Button(
                        onClick = onScanPhoto,
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(p.ac, RoundedCornerShape(12.dp)),
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent, contentColor = Color.White),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(strings.scanFoodAi.ifBlank { strings.scan }, fontWeight = FontWeight.Bold)
                    }
                }
            }

            if (mealGroups.isNotEmpty()) {
                val mealOrder = listOf("breakfast", "lunch", "dinner", "snack", "postworkout", "drinks")
                mealOrder.forEach { mealType ->
                    val meals = mealGroups[mealType]
                    if (!meals.isNullOrEmpty()) {
                        item {
                            MealSection(
                                isDark = isDark,
                                strings = strings,
                                mealType = mealType,
                                entries = meals,
                                dateFormat = dateFormat,
                                timeFormat = timeFormat,
                                p = p,
                                onDelete = onDelete
                            )
                        }
                    }
                }
            }

            if (entries.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            strings.noFoodEntries,
                            color = p.ts,
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }
            }
        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MacrosOverviewCard(
    isDark: Boolean,
    strings: Strings,
    macros: DailyMacros,
    targets: NutritionTargets,
    p: AppPalette
) {
    val remainingCalories = (targets.calories - macros.calories).coerceAtLeast(0.0)
    val hasTargets = targets.calories > 0

    // Card din paleta globală (sticlă translucidă) — aceeași transparență ca restul aplicației
    val cardBg = p.cr
    val primaryText = p.tp

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(cardBg)
            .border(1.dp, p.bd, RoundedCornerShape(16.dp))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
        ) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(topStart = 16.dp, bottomStart = 16.dp))
                    .background(p.ac)
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 16.dp, top = 16.dp, bottom = 16.dp, end = 16.dp)
            ) {
                Text(
                    strings.dailyIntake.uppercase(),
                    color = p.ts,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(4.dp))

                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        String.format(java.util.Locale.ROOT, "%.0f", macros.calories),
                        color = primaryText,
                        fontSize = 36.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = JetBrainsMono
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        strings.kcal,
                        color = p.ac,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 6.dp)
                    )
                }

                if (hasTargets) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            "${String.format(java.util.Locale.ROOT, "%.0f", remainingCalories)} ${strings.remaining}",
                            color = p.ts,
                            fontSize = 12.sp,
                            fontFamily = JetBrainsMono
                        )
                        // Chip „% atins" din mockup-ul Jurnal Nutriție
                        val reachedPct = if (targets.calories > 0) ((macros.calories / targets.calories) * 100).toInt() else 0
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(p.ac.copy(alpha = 0.14f))
                                .padding(horizontal = 8.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "$reachedPct%",
                                color = p.ac,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = JetBrainsMono
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                strings.journalReached.uppercase(),
                                color = p.ac,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                letterSpacing = 0.8.sp
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                MacroRow(
                    isDark = isDark,
                    icon = R.drawable.ic_calories_macro,
                    label = strings.caloriesLabel,
                    value = String.format(java.util.Locale.ROOT, "%.0f", macros.calories),
                    target = if (hasTargets) String.format(java.util.Locale.ROOT, "%d", targets.calories) else "",
                    progress = if (hasTargets && targets.calories > 0) (macros.calories / targets.calories).coerceIn(0.0, 1.0) else 0.0,
                    barColor = p.ac
                )

                Spacer(modifier = Modifier.height(12.dp))

                MacroRow(
                    isDark = isDark,
                    icon = R.drawable.ic_protein_macro,
                    label = strings.proteinLabel,
                    value = String.format(java.util.Locale.ROOT, "%.0f", macros.protein),
                    target = if (hasTargets) String.format(java.util.Locale.ROOT, "%.0f", targets.proteinG) else "",
                    progress = if (hasTargets && targets.proteinG > 0) (macros.protein / targets.proteinG).coerceIn(0.0, 1.0) else 0.0,
                    barColor = p.ac
                )

                Spacer(modifier = Modifier.height(12.dp))

                MacroRow(
                    isDark = isDark,
                    icon = R.drawable.ic_carbs_macro,
                    label = strings.carbsLabel,
                    value = String.format(java.util.Locale.ROOT, "%.0f", macros.carbs),
                    target = if (hasTargets) String.format(java.util.Locale.ROOT, "%.0f", targets.carbsG) else "",
                    progress = if (hasTargets && targets.carbsG > 0) (macros.carbs / targets.carbsG).coerceIn(0.0, 1.0) else 0.0,
                    barColor = p.am
                )

                Spacer(modifier = Modifier.height(12.dp))

                MacroRow(
                    isDark = isDark,
                    icon = R.drawable.ic_fat_macro,
                    label = strings.fatLabel,
                    value = String.format(java.util.Locale.ROOT, "%.0f", macros.fat),
                    target = if (hasTargets) String.format(java.util.Locale.ROOT, "%.0f", targets.fatG) else "",
                    progress = if (hasTargets && targets.fatG > 0) (macros.fat / targets.fatG).coerceIn(0.0, 1.0) else 0.0,
                    barColor = p.rs
                )
            }
        }
    }

    // ── Kinetic AI Insight (mockup: recomandare bazată pe macronutrienți) ──
    if (hasTargets && macros.calories > 0) {
        val proteinDeficit = targets.proteinG - macros.protein
        val insightBody = when {
            macros.calories > targets.calories -> strings.aiInsightOverCalories
            proteinDeficit > 30.0 -> String.format(java.util.Locale.ROOT, strings.aiInsightProteinLow, proteinDeficit.toInt())
            else -> strings.aiInsightOnTrack
        }
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(cardBg)
                .then(
                    if (isDark) Modifier
                    else Modifier.border(1.dp, LightDividerGray, RoundedCornerShape(14.dp))
                )
                .padding(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(RoundedCornerShape(50))
                    .background(p.ac.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.AutoAwesome,
                    contentDescription = null,
                    tint = p.ac,
                    modifier = Modifier.size(16.dp)
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    strings.aiInsightTitle.uppercase(),
                    color = p.ac,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.2.sp
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    insightBody,
                    color = if (isDark) TextWarmGray else LightTextSecondary,
                    fontSize = 12.sp,
                    lineHeight = 17.sp
                )
            }
        }
    }
}

@Composable
private fun MacroRow(
    isDark: Boolean,
    icon: Int,
    label: String,
    value: String,
    target: String,
    progress: Double,
    barColor: Color
) {
    val primaryText = if (isDark) Color.White else LightTextPrimary
    val secondaryText = if (isDark) TextGrayMid else LightTextSecondary
    val trackColor = if (isDark) TrackDarkGray else LightDividerGray

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Container colorat în culoarea macro-ului, cu iconiță mare tintuită
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(barColor.copy(alpha = if (isDark) 0.16f else 0.13f))
                    .border(
                        width = 1.dp,
                        color = barColor.copy(alpha = if (isDark) 0.45f else 0.35f),
                        shape = RoundedCornerShape(12.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(id = icon),
                    contentDescription = label,
                    modifier = Modifier.size(28.dp),
                    tint = barColor
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                label,
                color = primaryText,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(1f)
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(value, color = primaryText, fontSize = 15.sp, fontWeight = FontWeight.Bold, fontFamily = JetBrainsMono)
                if (target.isNotBlank()) {
                    Text(" / $target", color = secondaryText, fontSize = 14.sp, fontFamily = JetBrainsMono)
                }
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 58.dp)
                .height(4.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(trackColor)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(progress.toFloat())
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(2.dp))
                    .background(barColor)
            )
        }
    }
}

@Composable
private fun MealSection(
    isDark: Boolean,
    strings: Strings,
    mealType: String,
    entries: List<FoodEntity>,
    dateFormat: SimpleDateFormat,
    timeFormat: SimpleDateFormat,
    p: AppPalette,
    onDelete: (FoodEntity) -> Unit
) {
      val mealName = when (mealType) {
        "breakfast" -> strings.breakfast
        "lunch" -> strings.lunch
        "dinner" -> strings.dinner
        "drinks" -> strings.drinks
        "postworkout" -> strings.mealPostWorkout.ifBlank { "Post-antrenament" }
        else -> strings.snack
      }

    val mealIcon = when (mealType) {
        "breakfast" -> Icons.Default.WbSunny
        "lunch" -> Icons.Default.WbCloudy
          "dinner" -> Icons.Default.NightsStay
          "drinks" -> Icons.Default.LocalBar
          "postworkout" -> Icons.Default.FitnessCenter
          else -> Icons.Default.Cookie
    }

    var showDeleteDialog by remember { mutableStateOf<FoodEntity?>(null) }

    AppGlassCard(
        modifier = Modifier.fillMaxWidth(),
        p = p,
        cornerRadius = 16.dp,
        contentPadding = PaddingValues(16.dp)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(mealIcon, contentDescription = null, tint = p.ac, modifier = Modifier.size(24.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(mealName, color = p.tp, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                }
                Text(
                    "${String.format(java.util.Locale.ROOT, "%.0f", entries.sumOf { it.calories })} kcal",
                    color = p.ac,
                    fontWeight = FontWeight.Bold,
                    fontFamily = JetBrainsMono
                )
            }
            Spacer(modifier = Modifier.height(8.dp))

            entries.forEach { entry ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showDeleteDialog = entry }
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(entry.name, color = p.tp, fontWeight = FontWeight.Medium)
                        if (entry.brand.isNotBlank()) {
                            Text(entry.brand, color = p.ts, style = MaterialTheme.typography.bodySmall)
                        }
                        Text(
                            "${timeFormat.format(Date(entry.timestamp))} · ${String.format(java.util.Locale.ROOT, "%.0f", entry.calories)} kcal · P:${String.format(java.util.Locale.ROOT, "%.1f", entry.proteinG)} · C:${String.format(java.util.Locale.ROOT, "%.1f", entry.carbsG)} · F:${String.format(java.util.Locale.ROOT, "%.1f", entry.fatG)}",
                            color = p.ts,
                            style = MaterialTheme.typography.bodySmall,
                            fontFamily = JetBrainsMono
                        )
                    }
                    IconButton(onClick = { showDeleteDialog = entry }) {
                        Icon(Icons.Default.Close, contentDescription = null, tint = p.ts, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }

    showDeleteDialog?.let { entry ->
        AlertDialog(
            onDismissRequest = { showDeleteDialog = null },
            // Culori explicite din paletă: în dark mode card-ul era alb (default-urile
            // M3 vin din lightColorScheme), iar în light mode textul era invizibil.
            // p.card = DarkTeal (dark) / alb (light); p.tp / p.ts = text adaptiv.
            containerColor = p.card,
            titleContentColor = p.tp,
            textContentColor = p.ts,
            iconContentColor = p.ts,
            title = { Text(strings.delete) },
            text = { Text(strings.confirm + "?") },
            confirmButton = {
                TextButton(onClick = {
                    onDelete(entry)
                    showDeleteDialog = null
                }) {
                    Text(strings.delete, color = if (isDark) DangerSoft else DangerStrong)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = null }) {
                    Text(strings.cancel, color = p.ac)
                }
            }
        )
    }
}
