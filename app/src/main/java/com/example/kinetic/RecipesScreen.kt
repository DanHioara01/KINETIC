package com.example.kinetic

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.kinetic.shared.Strings
import com.example.kinetic.ui.components.KineticBarSegment
import com.example.kinetic.ui.components.StackedMacroBar
import com.example.kinetic.ui.theme.JetBrainsMono
import com.example.kinetic.ui.theme.TanGold
import com.example.kinetic.ui.theme.appPalette
import kotlinx.coroutines.launch
import com.example.kinetic.ui.theme.*

private const val RECIPE_PROTEIN_SHARE = 0.2

/**
 * Tab-ul „Rețete" din Food Journal: listă + căutare + filtre +
 * selecție după ingredientele avute + detalii + editor + logare în jurnal.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecipesTabContent(
    isDark: Boolean,
    strings: Strings,
    userId: String,
    modifier: Modifier = Modifier,
    onLoggedRecipe: () -> Unit = {}
) {
    val p = appPalette(isDark)
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val repo = remember(context) { RecipeRepository(AppDatabase.getDatabase(context)) }
    val foodManager = remember(context) { FoodManager(AppDatabase.getDatabase(context)) }
    val lang = remember { LanguageManager.getLanguage() }

    var all by remember { mutableStateOf<List<RecipeWithIngredients>>(emptyList()) }
    var query by remember { mutableStateOf("") }
    var filter by remember { mutableIntStateOf(0) } // 0=all 1=protein 2=quick 3=easy
    var mealFilter by remember { mutableStateOf("") } // ""=toate mesele
    var haveIng by remember { mutableStateOf("") }
    var selected by remember { mutableStateOf<RecipeWithIngredients?>(null) }
    var showEditor by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<RecipeWithIngredients?>(null) }
    var loggedMsg by remember { mutableStateOf(false) }

    // Starea listei + vizibilitatea blocului search/filtre: se ascunde cu fade
    // la scroll down, reapare la scroll up (titlul "Rețete" rămâne fix).
    val listState = rememberLazyListState()
    var headerVisible by remember { mutableStateOf(true) }
    LaunchedEffect(listState) {
        var prevIndex = 0
        var prevOffset = 0
        snapshotFlow { listState.firstVisibleItemIndex to listState.firstVisibleItemScrollOffset }
            .collect { (index, offset) ->
                headerVisible = if (index == 0 && offset == 0) {
                    true
                } else if (index > prevIndex) {
                    false // scroll down
                } else if (index < prevIndex) {
                    true // scroll up
                } else {
                    // Acelasi item: prag anti-flicker la micro-miscari
                    if (offset > prevOffset + 10) false
                    else if (offset < prevOffset - 10) true
                    else headerVisible
                }
                prevIndex = index
                prevOffset = offset
            }
    }

    fun refresh() {
        scope.launch {
            try {
                all = repo.all(userId)
                android.util.Log.i("Recipes", "loaded ${all.size} recipes")
                selected?.let { sel -> selected = repo.byId(sel.recipe.id) }
            } catch (e: Exception) {
                android.util.Log.e("Recipes", "load failed", e)
            }
        }
    }
    LaunchedEffect(userId) { refresh() }

    val normQ = remember(query) { RecipeRepository.normalize(query.trim()) }
    val haveTokens = remember(haveIng) {
        haveIng.split(",", ";").map { RecipeRepository.normalize(it.trim()) }.filter { it.isNotBlank() }
    }
    fun matchCount(r: RecipeWithIngredients): Int {
        if (haveTokens.isEmpty()) return -1
        val names = r.ingredients.map { ingredientSearchText(it) }
        return haveTokens.count { tok -> names.any { it.contains(tok) } }
    }
    val visible = remember(all, normQ, filter, haveTokens, mealFilter) {
        all.filter { r ->
            if (mealFilter.isNotBlank() && r.recipe.meal != mealFilter) return@filter false
            val qOk = normQ.isBlank() ||
                r.recipe.searchKey.contains(normQ) ||
                r.ingredients.any { ingredientSearchText(it).contains(normQ) }
            if (!qOk) return@filter false
            when (filter) {
                1 -> (r.recipe.proteinPerServing * 4) / r.recipe.kcalPerServing.coerceAtLeast(1.0) >= RECIPE_PROTEIN_SHARE
                2 -> r.recipe.prepMinutes in 1..30
                3 -> r.recipe.difficulty == "easy"
                else -> true
            }
        }.sortedWith(
            compareByDescending<RecipeWithIngredients> { if (haveTokens.isNotEmpty()) matchCount(it) else 0 }
                .thenByDescending { it.recipe.createdAt }
        )
    }

    if (loggedMsg) {
        LaunchedEffect(loggedMsg) {
            kotlinx.coroutines.delay(1800)
            loggedMsg = false
        }
    }

    selected?.let { sel ->
        Box(modifier = modifier.fillMaxSize()) {
        RecipeDetailView(
            isDark = isDark,
            strings = strings,
            recipe = sel,
            lang = lang,
            initialMeal = sel.recipe.meal.ifBlank { mealFilter.ifBlank { "snack" } },
            userId = userId,
                onBack = { selected = null },
                onDeleted = { selected = null; refresh() },
                onLogged = { loggedMsg = true; onLoggedRecipe() },
                onEdit = { editing = sel; showEditor = true },
                modifier = Modifier.fillMaxSize()
            )
            if (loggedMsg) {
                LoggedToast(strings = strings, modifier = Modifier.align(Alignment.BottomCenter))
            }
        }
        return
    }

    if (showEditor) {
        RecipeEditorDialog(
            isDark = isDark,
            strings = strings,
            initial = editing,
            onDismiss = { showEditor = false; editing = null },
            onSave = { recipe, ings ->
                scope.launch {
                    repo.save(recipe.copy(userId = userId), ings)
                    showEditor = false
                    editing = null
                    refresh()
                }
            }
        )
    }

    Column(modifier = modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            Text(
                strings.recipeTitle.ifBlank { "Rețete" },
                color = p.tp, fontWeight = FontWeight.ExtraBold, fontSize = 24.sp, letterSpacing = (-0.5).sp
            )
            Box(
                modifier = Modifier.clip(RoundedCornerShape(50)).background(p.cr).border(1.dp, p.bd, RoundedCornerShape(50)).padding(horizontal = 10.dp, vertical = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("${visible.size}", color = p.ts, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, fontFamily = JetBrainsMono)
            }
        }
        Spacer(Modifier.height(8.dp))
        // Bloc search + filtre: se ascunde cu fade la scroll down, reapare la scroll up.
        AnimatedVisibility(
            visible = headerVisible,
            enter = fadeIn(animationSpec = tween(250)) + expandVertically(),
            exit = fadeOut(animationSpec = tween(200)) + shrinkVertically()
        ) {
            Column {
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text(strings.recipeSearchHint.ifBlank { "Caută după nume sau ingredient…" }) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = p.ac) },
            trailingIcon = {
                if (query.isNotBlank()) IconButton(onClick = { query = "" }) {
                    Icon(Icons.Default.Clear, contentDescription = null, tint = p.ts)
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).background(p.cr, RoundedCornerShape(16.dp)),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = p.ac, unfocusedBorderColor = p.bd,
                cursorColor = p.ac, focusedTextColor = p.tp, unfocusedTextColor = p.tp
            )
        )
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val filters = listOf(
                Triple(0, strings.recipeFilterAll.ifBlank { "Toate" }, null),
                Triple(1, strings.recipeFilterProtein.ifBlank { "High protein" }, Icons.Default.FitnessCenter),
                Triple(2, strings.recipeFilterQuick.ifBlank { "< 30 min" }, Icons.Default.Timer),
                Triple(3, strings.recipeFilterEasy.ifBlank { "Ușor" }, Icons.Default.Star)
            )
            filters.forEach { (id, label, icon) ->
                val sel = filter == id
                val pillBg by animateColorAsState(
                    targetValue = if (sel) p.ac else Color.Transparent,
                    animationSpec = tween(220), label = "catPill"
                )
                val pillBorder by animateColorAsState(
                    targetValue = if (sel) p.ac else p.ts.copy(alpha = 0.3f),
                    animationSpec = tween(220), label = "catBorder"
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(pillBg)
                        .border(1.dp, pillBorder, RoundedCornerShape(50))
                        .clickable { filter = id }
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        if (icon != null) {
                            Icon(icon, contentDescription = null, tint = if (sel) Color.White else p.ac, modifier = Modifier.size(14.dp))
                        }
                        Text(label, fontSize = 12.sp, fontWeight = if (sel) FontWeight.Bold else FontWeight.Normal, color = if (sel) Color.White else p.ts)
                    }
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val mealFilters = listOf(
                "" to strings.recipeFilterAll.ifBlank { "Toate" },
                "breakfast" to strings.breakfast.ifBlank { "Mic dejun" },
                "lunch" to strings.lunch.ifBlank { "Prânz" },
                "dinner" to strings.dinner.ifBlank { "Cină" },
                "snack" to strings.snack.ifBlank { "Gustare" },
                "postworkout" to strings.mealPostWorkout.ifBlank { "Post-antrenament" }
            )
            mealFilters.forEach { (id, label) ->
                val sel = mealFilter == id
                val pillBg by animateColorAsState(
                    targetValue = if (sel) p.ac else Color.Transparent,
                    animationSpec = tween(220), label = "mealPill"
                )
                val pillBorder by animateColorAsState(
                    targetValue = if (sel) p.ac else p.ts.copy(alpha = 0.3f),
                    animationSpec = tween(220), label = "mealBorder"
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(pillBg)
                        .border(1.dp, pillBorder, RoundedCornerShape(50))
                        .clickable { mealFilter = id }
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(label, fontSize = 12.sp, fontWeight = if (sel) FontWeight.Bold else FontWeight.Normal, color = if (sel) Color.White else p.ts, maxLines = 1)
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = haveIng,
            onValueChange = { haveIng = it },
            placeholder = { Text(strings.recipeMyIngredientsHint.ifBlank { "Ingredientele mele (separate prin virgulă)…" }) },
            leadingIcon = { Icon(Icons.Default.Kitchen, contentDescription = null, tint = p.ts) },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = p.ac, unfocusedBorderColor = p.bd,
                cursorColor = p.ac, focusedTextColor = p.tp, unfocusedTextColor = p.tp
            )
        )
                Spacer(Modifier.height(8.dp))
            } // Column search + filtre
        } // AnimatedVisibility
        Box(modifier = Modifier.fillMaxSize()) {
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = AppConstants.BOTTOM_NAV_PADDING),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (visible.isEmpty()) {
                    item {
                        Text(
                            strings.recipeNoResults.ifBlank { "Nicio rețetă găsită." },
                            color = p.ts, fontSize = 13.sp,
                            modifier = Modifier.padding(vertical = 24.dp)
                        )
                    }
                }
                items(visible, key = { it.recipe.id }) { r ->
                    Box(modifier = Modifier.animateItem(fadeInSpec = tween(240), fadeOutSpec = tween(180), placementSpec = spring(dampingRatio = 0.85f, stiffness = 320f))) {
                        RecipeListItem(
                            isDark = isDark, strings = strings, recipe = r,
                            lang = lang,
                            match = matchCount(r),
                            onClick = { selected = r },
                            onQuickAdd = {
                                scope.launch {
                                    repo.logToJournal(userId, r, 1, "snack", r.nameFor(lang))
                                    loggedMsg = true
                                    onLoggedRecipe()
                                }
                            }
                        )
                    }
                }
            }
            if (loggedMsg) {
                LoggedToast(
                    strings = strings,
                    modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = AppConstants.BOTTOM_NAV_PADDING)
                )
            }
        }
    }
}

@Composable
private fun LoggedToast(
    strings: Strings,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = SuccessGreenDeep,
        modifier = modifier
    ) {
        Text(
            strings.recipeLogged.ifBlank { "Adăugat în jurnal ✓" },
            color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
        )
    }
}

@Composable
private fun RecipeListItem(
    isDark: Boolean,
    strings: Strings,
    recipe: RecipeWithIngredients,
    lang: String,
    match: Int,
    onClick: () -> Unit,
    onQuickAdd: () -> Unit
) {
    val p = appPalette(isDark)
    val r = recipe.recipe
    val displayName = recipe.nameFor(lang)
    val meal = mealLabel(r.meal, strings)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(p.cr)
            .border(1.dp, p.bd, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RecipeThumb(imageUri = r.imageUri, isDark = isDark, size = 56.dp)
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(displayName, color = p.tp, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
            Spacer(Modifier.height(4.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("${r.proteinPerServing.toInt()}g ${strings.proteinLabel.ifBlank { "P" }}", color = p.ac, fontSize = 12.sp, fontFamily = JetBrainsMono, fontWeight = FontWeight.SemiBold)
                Text("${r.carbsPerServing.toInt()}g ${strings.carbsLabel.ifBlank { "C" }}", color = p.ts, fontSize = 12.sp, fontFamily = JetBrainsMono)
                Text("${r.fatPerServing.toInt()}g ${strings.fatLabel.ifBlank { "F" }}", color = p.ts, fontSize = 12.sp, fontFamily = JetBrainsMono)
            }
            if (match >= 0) {
                Text(
                    "$match ${strings.recipeMatch.ifBlank { "potriviri" }}",
                    color = p.ac, fontSize = 12.sp, fontWeight = FontWeight.SemiBold
                )
            }
            if (meal.isNotBlank()) {
                Text(meal, color = p.ts, fontSize = 12.sp)
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Box(
                modifier = Modifier.clip(RoundedCornerShape(50)).background(p.ac.copy(alpha = 0.12f)).padding(horizontal = 8.dp, vertical = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("${r.kcalPerServing.toInt()}", color = p.ac, fontSize = 14.sp, fontWeight = FontWeight.Bold, fontFamily = JetBrainsMono)
            }
            Box(
                modifier = Modifier.size(32.dp).clip(androidx.compose.foundation.shape.CircleShape)
                    .background(p.ac.copy(alpha = 0.12f)).border(1.dp, p.ac.copy(alpha = 0.4f), androidx.compose.foundation.shape.CircleShape)
                    .clickable(onClick = onQuickAdd),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Add, contentDescription = null, tint = p.ac, modifier = Modifier.size(18.dp))
            }
        }
    }
}

@Composable
fun RecipeThumb(imageUri: String, isDark: Boolean, size: androidx.compose.ui.unit.Dp) {
    val p = appPalette(isDark)
    if (imageUri.isNotBlank()) {
        AsyncImage(
            model = imageUri,
            contentDescription = null,
            modifier = Modifier.size(size).clip(RoundedCornerShape(12.dp)),
            contentScale = ContentScale.Crop
        )
    } else {
        Box(
            modifier = Modifier.size(size).clip(RoundedCornerShape(12.dp)).background(p.ac.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.Restaurant, contentDescription = null, tint = p.ac, modifier = Modifier.size(size * 0.5f))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RecipeDetailView(
    isDark: Boolean,
    strings: Strings,
    recipe: RecipeWithIngredients,
    lang: String,
    initialMeal: String = "",
    userId: String,
    onBack: () -> Unit,
    onDeleted: () -> Unit,
    onLogged: () -> Unit,
    onEdit: () -> Unit,
    modifier: Modifier = Modifier
) {
    val p = appPalette(isDark)
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val repo = remember(context) { RecipeRepository(AppDatabase.getDatabase(context)) }
    val r = recipe.recipe
    val displayName = recipe.nameFor(lang)
    val mealName = mealLabel(r.meal, strings)
    var servings by remember(r.id) { mutableIntStateOf(r.servings.coerceAtLeast(1)) }
    var meal by remember(r.id, initialMeal) { mutableStateOf(initialMeal.ifBlank { "snack" }) }
    val steps = remember(r.stepsJson, r.stepsEn, lang) { localizedSteps(r, lang) }

    Column(
        modifier = modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(bottom = AppConstants.BOTTOM_NAV_PADDING)
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            if (r.imageUri.isNotBlank()) {
                AsyncImage(
                    model = r.imageUri,
                    contentDescription = null,
                    modifier = Modifier.fillMaxWidth().height(220.dp).clip(RoundedCornerShape(bottomStart = 20.dp, bottomEnd = 20.dp)),
                    contentScale = ContentScale.Crop
                )
            } else {
                Box(
                    modifier = Modifier.fillMaxWidth().height(140.dp)
                        .clip(RoundedCornerShape(bottomStart = 20.dp, bottomEnd = 20.dp))
                        .background(p.ac.copy(alpha = 0.10f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Restaurant, contentDescription = null, tint = p.ac, modifier = Modifier.size(56.dp))
                }
            }
            IconButton(
                onClick = onBack,
                modifier = Modifier.align(Alignment.TopStart).padding(8.dp)
                    .background((if (isDark) Color.Black else Color.White).copy(alpha = 0.6f), androidx.compose.foundation.shape.CircleShape)
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, tint = p.tp)
            }
        }
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(displayName, color = p.tp, fontWeight = FontWeight.ExtraBold, fontSize = 22.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (mealName.isNotBlank()) RecipeChip(mealName, p)
                if (r.prepMinutes > 0) RecipeChip("${r.prepMinutes} min", p)
                if (r.difficulty.isNotBlank()) RecipeChip(
                    when (r.difficulty) {
                        "easy" -> strings.recipeDiffEasy.ifBlank { "Ușor" }
                        "hard" -> strings.recipeDiffHard.ifBlank { "Greu" }
                        else -> strings.recipeDiffMedium.ifBlank { "Mediu" }
                    }, p
                )
                RecipeChip(
                    "$servings ${strings.recipeServings.ifBlank { "porții" }}", p
                )
            }
            // Hero kcal + distribuție macro
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Column {
                    Text(
                        "${(r.kcalPerServing * servings).toInt()}",
                        color = p.ac, fontWeight = FontWeight.Bold, fontSize = 40.sp, fontFamily = JetBrainsMono, letterSpacing = (-1).sp
                    )
                    Text(
                        "${strings.recipeKcal.ifBlank { "kcal" }} · $servings ${strings.recipeServings.ifBlank { "porții" }}",
                        color = p.ts, fontSize = 12.sp, fontWeight = FontWeight.SemiBold
                    )
                }
                Text(
                    "${(r.proteinPerServing * 4 * servings / (r.kcalPerServing * servings).coerceAtLeast(1.0) * 100).toInt()}% ${strings.proteinLabel.ifBlank { "proteine" }}",
                    color = p.ac, fontSize = 13.sp, fontWeight = FontWeight.Bold, fontFamily = JetBrainsMono
                )
            }
            run {
                val pk = (r.proteinPerServing * 4 * servings).toFloat()
                val ck = (r.carbsPerServing * 4 * servings).toFloat()
                val fk = (r.fatPerServing * 9 * servings).toFloat()
                StackedMacroBar(
                    segments = listOf(
                        KineticBarSegment(pk, p.ac),
                        KineticBarSegment(ck, TanGold),
                        KineticBarSegment(fk, FatMacro)
                    ),
                    height = 10
                )
            }
            // Macro-uri pe porție
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                MacroMini(strings.recipeKcal.ifBlank { "kcal" }, "${(r.kcalPerServing * servings).toInt()}", p, Modifier.weight(1f))
                MacroMini(strings.proteinLabel.ifBlank { "Proteine" }, "${(r.proteinPerServing * servings).toInt()}g", p, Modifier.weight(1f), dotColor = p.ac)
                MacroMini(strings.carbsLabel.ifBlank { "Carbo" }, "${(r.carbsPerServing * servings).toInt()}g", p, Modifier.weight(1f), dotColor = TanGold)
                MacroMini(strings.fatLabel.ifBlank { "Grăsimi" }, "${(r.fatPerServing * servings).toInt()}g", p, Modifier.weight(1f), dotColor = FatMacro)
            }
            Text(
                strings.recipePerServing.ifBlank { "Valori pentru numărul de porții selectat." },
                color = p.ts, fontSize = 12.sp
            )
            // Stepper porții
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                listOf(-1, 1).forEach { delta ->
                    Box(
                        modifier = Modifier.size(36.dp).clip(androidx.compose.foundation.shape.CircleShape)
                            .background(p.cr).border(1.dp, p.bd, androidx.compose.foundation.shape.CircleShape)
                            .clickable { servings = (servings + delta).coerceIn(1, 12) },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(if (delta < 0) "−" else "+", color = p.tp, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    }
                }
                Text("$servings", color = p.tp, fontWeight = FontWeight.Bold, fontSize = 20.sp, fontFamily = JetBrainsMono)
            }
            // Ingrediente
            Text(strings.recipeIngredients.ifBlank { "Ingrediente" }, color = p.tp, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            recipe.ingredients.forEach { ing ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("• ${ing.nameFor(lang)}", color = p.tp, fontSize = 13.sp, modifier = Modifier.weight(1f))
                    Text(
                        if (ing.calories > 0) "${ing.grams.toInt()}g · ${ing.calories.toInt()} kcal" else "${ing.grams.toInt()}g",
                        color = p.ts, fontSize = 12.sp, fontFamily = JetBrainsMono
                    )
                }
            }
            // Pași
            if (steps.isNotEmpty()) {
                Text(strings.recipeSteps.ifBlank { "Preparare" }, color = p.tp, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                steps.forEachIndexed { idx, step ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("${idx + 1}.", color = p.ac, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text(step, color = p.tp, fontSize = 13.sp, modifier = Modifier.weight(1f))
                    }
                }
            }
            // Video
            if (r.videoUrl.isNotBlank()) {
                OutlinedButton(
                    onClick = {
                        runCatching {
                            context.startActivity(Intent(Intent.ACTION_VIEW, android.net.Uri.parse(r.videoUrl)))
                        }
                    },
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null, tint = p.ac)
                    Spacer(Modifier.width(8.dp))
                    Text(strings.recipeWatchVideo.ifBlank { "Vezi video" }, color = p.tp)
                }
            }
            // Masă + logare
            Text(strings.recipeMealHint.ifBlank { "Masa din jurnal" }, color = p.ts, fontSize = 12.sp)
            val meals = listOf("breakfast" to strings.breakfast.ifBlank { "Mic dejun" }, "lunch" to strings.lunch.ifBlank { "Prânz" }, "dinner" to strings.dinner.ifBlank { "Cină" }, "snack" to strings.snack.ifBlank { "Gustare" }, "postworkout" to strings.mealPostWorkout.ifBlank { "Post-antrenament" })
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                meals.forEach { (key, label) ->
                    val sel = meal == key
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (sel) p.ac else p.cr)
                            .border(1.dp, if (sel) p.ac else p.bd, RoundedCornerShape(12.dp))
                            .clickable { meal = key }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(label, color = if (sel) Color.White else p.ts, fontSize = 12.sp, fontWeight = if (sel) FontWeight.Bold else FontWeight.Normal, maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
                    }
                }
            }
            Button(
                onClick = {
                    scope.launch {
                        repo.logToJournal(userId, recipe, servings, meal, displayName)
                        onLogged()
                    }
                },
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(containerColor = p.ac, contentColor = Color.White),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    "${strings.recipeAddToJournal.ifBlank { "Adaugă în jurnal" }} (${(r.kcalPerServing * servings).toInt()} kcal • ${(r.proteinPerServing * servings).toInt()}g P)",
                    fontWeight = FontWeight.Bold
                )
            }
            // Read-only total: fără Edit/Delete — utilizatorul doar loghează în jurnal.
        }
    }
}

/** Pașii de preparare în limba cerută (fallback: română). */
private fun localizedSteps(r: RecipeEntity, lang: String): List<String> {
    val raw = when (lang) {
        "en" -> r.stepsEn
        "ru" -> r.stepsRu
        "uk" -> r.stepsUk
        "fr" -> r.stepsFr
        "de" -> r.stepsDe
        "es" -> r.stepsEs
        "it" -> r.stepsIt
        "tr" -> r.stepsTr
        "pt" -> r.stepsPt
        "pl" -> r.stepsPl
        else -> r.stepsJson
    }.ifBlank { r.stepsJson }
    return runCatching {
        val arr = org.json.JSONArray(raw.ifBlank { "[]" })
        (0 until arr.length()).map { arr.optString(it) }.filter { it.isNotBlank() }
    }.getOrDefault(emptyList())
}

/** Numele ingredientului în toate limbile, pentru potrivirea căutării. */
private fun ingredientSearchText(ing: RecipeIngredientEntity): String =
    listOf(ing.name, ing.nameEn, ing.nameRu, ing.nameUk, ing.nameFr, ing.nameDe, ing.nameEs, ing.nameIt, ing.nameTr, ing.namePt, ing.namePl)
        .filter { it.isNotBlank() }
        .joinToString(" ") { RecipeRepository.normalize(it) }

private fun mealLabel(meal: String, strings: Strings): String = when (meal) {    "breakfast" -> strings.breakfast.ifBlank { "Mic dejun" }
    "lunch" -> strings.lunch.ifBlank { "Prânz" }
    "dinner" -> strings.dinner.ifBlank { "Cină" }
    "snack" -> strings.snack.ifBlank { "Gustare" }
    "postworkout" -> strings.mealPostWorkout.ifBlank { "Post-antrenament" }
    else -> ""
}

@Composable
private fun RecipeChip(label: String, p: com.example.kinetic.ui.theme.AppPalette) {    Box(
        modifier = Modifier.clip(RoundedCornerShape(50)).background(p.ac.copy(alpha = 0.12f)).padding(horizontal = 10.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(label, color = p.ac, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun MacroMini(label: String, value: String, p: com.example.kinetic.ui.theme.AppPalette, modifier: Modifier = Modifier, dotColor: Color? = null) {
    Column(
        modifier = modifier.clip(RoundedCornerShape(12.dp)).background(p.bg).border(1.dp, p.bd, RoundedCornerShape(12.dp)).padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(value, color = p.tp, fontWeight = FontWeight.Bold, fontSize = 15.sp, fontFamily = JetBrainsMono)
        if (dotColor != null) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                Box(modifier = Modifier.size(8.dp).background(dotColor, androidx.compose.foundation.shape.CircleShape))
                Spacer(modifier = Modifier.width(4.dp))
                Text(label, color = p.ts, fontSize = 12.sp)
            }
        } else {
            Text(label, color = p.ts, fontSize = 12.sp)
        }
    }
}

/** Rând de ingredient în editorul de rețete (file-level, folosit de IngredientRowEditor). */
private data class IngRow(
    var name: String,
    var grams: String,
    var kcal: String,
    var prot: String,
    var carbs: String,
    var fat: String,
    var linkedFood: FoodItemEntity? = null
)

/**
 * Rând de ingredient cu autocomplete din baza de alimente: la alegerea unui
 * aliment se completează macro-urile (per 100g × grame); la schimbarea gramelor
 * se recalculează cât timp rândul e legat; editarea manuală rupe legătura.
 */
@Composable
private fun IngredientRowEditor(
    row: IngRow,
    isDark: Boolean,
    strings: Strings,
    lang: String,
    onUpdate: (IngRow) -> Unit,
    onRemove: () -> Unit
) {
    val p = appPalette(isDark)
    val context = LocalContext.current
    val dao = remember(context) { AppDatabase.getDatabase(context).foodItemDao() }
    var suggestions by remember { mutableStateOf<List<FoodItemEntity>>(emptyList()) }

    LaunchedEffect(row.name, lang) {
        val q = row.name.trim()
        if (q.length < 2 || row.linkedFood?.nameFor(lang) == q) {
            suggestions = emptyList()
            return@LaunchedEffect
        }
        kotlinx.coroutines.delay(300)
        suggestions = try {
            dao.search(FoodItemSeeder.normalizeForSearch(q)).take(5)
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun fmt(v: Double): String =
        if (v == v.toLong().toDouble()) v.toLong().toString()
        else String.format(java.util.Locale.US, "%.1f", v)

    fun fillFrom(food: FoodItemEntity, gramsStr: String) {
        val g = gramsStr.toDoubleOrNull()?.takeIf { it > 0 } ?: 100.0
        val f = g / 100.0
        onUpdate(
            row.copy(
                name = food.nameFor(lang),
                grams = fmt(g),
                kcal = fmt(food.caloriesPer100g * f),
                prot = fmt(food.proteinPer100g * f),
                carbs = fmt(food.carbsPer100g * f),
                fat = fmt(food.fatPer100g * f),
                linkedFood = food
            )
        )
        suggestions = emptyList()
    }

    Column(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(p.bg).padding(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = row.name,
                onValueChange = { onUpdate(row.copy(name = it)) },
                label = { Text(strings.recipeIngredientName.ifBlank { "Ingredient" }) },
                singleLine = true,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.weight(1f),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = p.ac, unfocusedBorderColor = p.bd, focusedTextColor = p.tp, unfocusedTextColor = p.tp)
            )
            IconButton(onClick = onRemove) {
                Icon(Icons.Default.Delete, contentDescription = null, tint = Ember, modifier = Modifier.size(20.dp))
            }
        }
        if (suggestions.isNotEmpty()) {
            Column(
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(p.card).border(1.dp, p.bd, RoundedCornerShape(10.dp))
            ) {
                suggestions.forEach { food ->
                    Row(
                        modifier = Modifier.fillMaxWidth().clickable { fillFrom(food, row.grams) }.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(food.nameFor(lang), color = p.tp, fontSize = 13.sp, modifier = Modifier.weight(1f), maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
                        Text("${fmt(food.caloriesPer100g)} kcal", color = p.ts, fontSize = 12.sp, fontFamily = JetBrainsMono)
                    }
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            OutlinedTextField(
                value = row.grams,
                onValueChange = { v ->
                    val clean = v.filter { c -> c.isDigit() || c == '.' }
                    val lf = row.linkedFood
                    if (lf != null) {
                        val g = clean.toDoubleOrNull()?.takeIf { it > 0 }
                        if (g != null) {
                            val f = g / 100.0
                            onUpdate(row.copy(grams = clean, kcal = fmt(lf.caloriesPer100g * f), prot = fmt(lf.proteinPer100g * f), carbs = fmt(lf.carbsPer100g * f), fat = fmt(lf.fatPer100g * f)))
                        } else {
                            onUpdate(row.copy(grams = clean))
                        }
                    } else {
                        onUpdate(row.copy(grams = clean))
                    }
                },
                label = { Text("g", fontSize = 12.sp) },
                singleLine = true,
                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Decimal),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.weight(1f),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = p.ac, unfocusedBorderColor = p.bd, focusedTextColor = p.tp, unfocusedTextColor = p.tp)
            )
            listOf(
                Triple(row.kcal, "kcal") { v: String -> row.copy(kcal = v, linkedFood = null) },
                Triple(row.prot, "P") { v: String -> row.copy(prot = v, linkedFood = null) },
                Triple(row.carbs, "C") { v: String -> row.copy(carbs = v, linkedFood = null) },
                Triple(row.fat, "F") { v: String -> row.copy(fat = v, linkedFood = null) }
            ).forEach { (value, suffix, make) ->
                OutlinedTextField(
                    value = value,
                    onValueChange = { v -> onUpdate(make(v.filter { c -> c.isDigit() || c == '.' })) },
                    label = { Text(suffix, fontSize = 12.sp) },
                    singleLine = true,
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Decimal),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = p.ac, unfocusedBorderColor = p.bd, focusedTextColor = p.tp, unfocusedTextColor = p.tp)
                )
            }
        }
        if (row.linkedFood != null) {
            Text(
                "✓ ${row.linkedFood?.nameFor(lang) ?: ""}",
                color = p.ac, fontSize = 12.sp, fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RecipeEditorDialog(
    isDark: Boolean,
    strings: Strings,
    initial: RecipeWithIngredients?,
    onDismiss: () -> Unit,
    onSave: (RecipeEntity, List<RecipeIngredientEntity>) -> Unit
) {
    val p = appPalette(isDark)
    val context = LocalContext.current
    var name by remember { mutableStateOf(initial?.recipe?.name ?: "") }
    var servings by remember { mutableIntStateOf(initial?.recipe?.servings?.coerceAtLeast(1) ?: 1) }
    var prep by remember { mutableStateOf(initial?.recipe?.prepMinutes?.takeIf { it > 0 }?.toString() ?: "") }
    var difficulty by remember { mutableStateOf(initial?.recipe?.difficulty?.ifBlank { "easy" } ?: "easy") }
    var imageUri by remember { mutableStateOf(initial?.recipe?.imageUri ?: "") }
    var videoUrl by remember { mutableStateOf(initial?.recipe?.videoUrl ?: "") }
    var stepsText by remember {
        mutableStateOf(
            initial?.let {
                runCatching {
                    val arr = org.json.JSONArray(it.recipe.stepsJson)
                    (0 until arr.length()).joinToString("\n") { i -> arr.optString(i) }
                }.getOrDefault("")
            } ?: ""
        )
    }
    val lang = remember { LanguageManager.getLanguage() }
    val ings = remember {
        mutableStateListOf<IngRow>().apply {
            initial?.ingredients?.forEach {
                add(IngRow(it.name, it.grams.toInt().toString(), it.calories.toInt().toString(), it.proteinG.toInt().toString(), it.carbsG.toInt().toString(), it.fatG.toInt().toString()))
            }
            if (isEmpty()) add(IngRow("", "", "", "", "", ""))
        }
    }
    val pickImage = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            imageUri = uri.toString()
        }
    }
    var diffExpanded by remember { mutableStateOf(false) }
    val diffs = listOf(
        "easy" to strings.recipeDiffEasy.ifBlank { "Ușor" },
        "medium" to strings.recipeDiffMedium.ifBlank { "Mediu" },
        "hard" to strings.recipeDiffHard.ifBlank { "Greu" }
    )
    val canSave = name.isNotBlank() && ings.any { it.name.isNotBlank() }

    androidx.compose.ui.window.Dialog(onDismissRequest = onDismiss) {
        Surface(shape = RoundedCornerShape(8.dp), color = p.card, border = androidx.compose.foundation.BorderStroke(1.dp, p.bd)) {
            Column(modifier = Modifier.padding(16.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    if (initial == null) strings.recipeNew.ifBlank { "Rețetă nouă" } else strings.edit.ifBlank { "Editează" },
                    color = p.tp, fontWeight = FontWeight.Bold, fontSize = 18.sp
                )
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text(strings.recipeNameHint.ifBlank { "Nume rețetă" }) }, singleLine = true, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth(), colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = p.ac, unfocusedBorderColor = p.bd, focusedTextColor = p.tp, unfocusedTextColor = p.tp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = prep, onValueChange = { prep = it.filter { c -> c.isDigit() } }, label = { Text(strings.recipePrepHint.ifBlank { "Timp (min)" }) }, singleLine = true, keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number), shape = RoundedCornerShape(12.dp), modifier = Modifier.weight(1f), colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = p.ac, unfocusedBorderColor = p.bd, focusedTextColor = p.tp, unfocusedTextColor = p.tp))
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
                        Box(modifier = Modifier.size(34.dp).clip(androidx.compose.foundation.shape.CircleShape).background(p.bg).border(1.dp, p.bd, androidx.compose.foundation.shape.CircleShape).clickable { servings = (servings - 1).coerceAtLeast(1) }, contentAlignment = Alignment.Center) {
                            Text("−", color = p.tp, fontWeight = FontWeight.Bold)
                        }
                        Text("$servings ${strings.recipeServings.ifBlank { "porții" }}", color = p.tp, fontSize = 13.sp)
                        Box(modifier = Modifier.size(34.dp).clip(androidx.compose.foundation.shape.CircleShape).background(p.bg).border(1.dp, p.bd, androidx.compose.foundation.shape.CircleShape).clickable { servings = (servings + 1).coerceAtMost(12) }, contentAlignment = Alignment.Center) {
                            Text("+", color = p.tp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                ExposedDropdownMenuBox(expanded = diffExpanded, onExpandedChange = { diffExpanded = !diffExpanded }) {
                    OutlinedTextField(value = diffs.firstOrNull { it.first == difficulty }?.second ?: difficulty, onValueChange = {}, readOnly = true, label = { Text(strings.recipeDifficulty.ifBlank { "Dificultate" }) }, trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = diffExpanded) }, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth().menuAnchor(), colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = p.ac, unfocusedBorderColor = p.bd, focusedTextColor = p.tp, unfocusedTextColor = p.tp))
                    ExposedDropdownMenu(
                        expanded = diffExpanded,
                        onDismissRequest = { diffExpanded = false },
                        modifier = Modifier.background(p.card, RoundedCornerShape(12.dp))
                    ) {
                        diffs.forEach { (key, label) ->
                            DropdownMenuItem(
                                text = { Text(label, color = p.tp) },
                                onClick = { difficulty = key; diffExpanded = false }
                            )
                        }
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    RecipeThumb(imageUri = imageUri, isDark = isDark, size = 48.dp)
                    OutlinedButton(onClick = { pickImage.launch("image/*") }, shape = RoundedCornerShape(12.dp)) {
                        Text(strings.recipeSelectImage.ifBlank { "Alege imagine" }, color = p.tp, fontSize = 13.sp)
                    }
                    if (imageUri.isNotBlank()) IconButton(onClick = { imageUri = "" }) {
                        Icon(Icons.Default.Clear, contentDescription = null, tint = p.ts)
                    }
                }
                OutlinedTextField(value = videoUrl, onValueChange = { videoUrl = it }, label = { Text(strings.recipeVideoHint.ifBlank { "Link video (opțional)" }) }, singleLine = true, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth(), colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = p.ac, unfocusedBorderColor = p.bd, focusedTextColor = p.tp, unfocusedTextColor = p.tp))
                Text(strings.recipeIngredients.ifBlank { "Ingrediente" }, color = p.tp, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                ings.forEachIndexed { idx, row ->
                    IngredientRowEditor(
                        row = row,
                        isDark = isDark,
                        strings = strings,
                        lang = lang,
                        onUpdate = { ings[idx] = it },
                        onRemove = { ings.removeAt(idx) }
                    )
                }
                OutlinedButton(onClick = { ings.add(IngRow("", "", "", "", "", "")) }, shape = RoundedCornerShape(12.dp)) {
                    Icon(Icons.Default.Add, contentDescription = null, tint = p.ac, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(strings.recipeAddIngredient.ifBlank { "Adaugă ingredient" }, color = p.tp, fontSize = 13.sp)
                }
                OutlinedTextField(value = stepsText, onValueChange = { stepsText = it }, label = { Text(strings.recipeStepsHint.ifBlank { "Pași de preparare (câte unul pe linie)" }) }, minLines = 3, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth(), colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = p.ac, unfocusedBorderColor = p.bd, focusedTextColor = p.tp, unfocusedTextColor = p.tp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    TextButton(onClick = onDismiss, modifier = Modifier.weight(1f)) {
                        Text(strings.cancel.ifBlank { "Anulează" }, color = p.ts)
                    }
                    Button(
                        onClick = {
                            val now = System.currentTimeMillis()
                            val id = initial?.recipe?.id ?: java.util.UUID.randomUUID().toString()
                            val valid = ings.filter { it.name.isNotBlank() }
                            val totKcal = valid.sumOf { it.kcal.toDoubleOrNull() ?: 0.0 }
                            val totP = valid.sumOf { it.prot.toDoubleOrNull() ?: 0.0 }
                            val totC = valid.sumOf { it.carbs.toDoubleOrNull() ?: 0.0 }
                            val totF = valid.sumOf { it.fat.toDoubleOrNull() ?: 0.0 }
                            val totG = valid.sumOf { it.grams.toDoubleOrNull() ?: 0.0 }
                            val steps = stepsText.lines().map { it.trim() }.filter { it.isNotBlank() }
                            onSave(
                                RecipeEntity(
                                    id = id,
                                    name = name.trim(),
                                    imageUri = imageUri,
                                    videoUrl = videoUrl.trim(),
                                    stepsJson = org.json.JSONArray(steps).toString(),
                                    prepMinutes = prep.toIntOrNull() ?: 0,
                                    difficulty = difficulty,
                                    servings = servings,
                                    kcalPerServing = if (servings > 0) totKcal / servings else totKcal,
                                    proteinPerServing = if (servings > 0) totP / servings else totP,
                                    carbsPerServing = if (servings > 0) totC / servings else totC,
                                    fatPerServing = if (servings > 0) totF / servings else totF,
                                    totalGrams = totG,
                                    createdAt = initial?.recipe?.createdAt?.takeIf { it > 0 } ?: now,
                                    updatedAt = now
                                ),
                                valid.map {
                                    RecipeIngredientEntity(
                                        recipeId = id,
                                        name = it.name.trim(),
                                        grams = it.grams.toDoubleOrNull() ?: 0.0,
                                        calories = it.kcal.toDoubleOrNull() ?: 0.0,
                                        proteinG = it.prot.toDoubleOrNull() ?: 0.0,
                                        carbsG = it.carbs.toDoubleOrNull() ?: 0.0,
                                        fatG = it.fat.toDoubleOrNull() ?: 0.0
                                    )
                                }
                            )
                        },
                        enabled = canSave,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = p.ac, contentColor = Color.White),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(strings.recipeSave.ifBlank { "Salvează" }, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
