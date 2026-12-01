package com.example.kinetic

import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.result.launch
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kinetic.ui.components.AppGlassCard
import com.example.kinetic.ui.components.InPageTopActions
import com.example.kinetic.ui.theme.JetBrainsMono
import com.example.kinetic.ui.theme.appPalette
import com.example.kinetic.ui.theme.DangerTextDark
import com.example.kinetic.ui.theme.DangerTextLight
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PhotoScanScreen(
    isDark: Boolean,
    strings: Strings,
    userId: String,
    preferencesManager: PreferencesManager,
    onSaved: () -> Unit,
    onBack: () -> Unit
) {
    val p = appPalette(isDark)
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val prefs = preferencesManager
    val lang = remember { LanguageManager.getLanguage() }

    var photo by remember { mutableStateOf<Bitmap?>(null) }
    var analyzing by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var estimate by remember { mutableStateOf<FoodEstimate?>(null) }

    var name by remember { mutableStateOf("") }
    var grams by remember { mutableStateOf("") }
    var kcal by remember { mutableStateOf("") }
    var prot by remember { mutableStateOf("") }
    var carbs by remember { mutableStateOf("") }
    var fat by remember { mutableStateOf("") }
    var mealType by remember { mutableStateOf("snack") }
    var mealExpanded by remember { mutableStateOf(false) }
    // Baza nutrițională per porție, ca sliderul să recalculeze macro-urile live.
    var portionGrams by remember { mutableFloatStateOf(100f) }
    var macroBase by remember { mutableStateOf<MacroBase?>(null) }
    // Mesele salvate ca favorite (JSON) — refolosibile dintr-un tap.
    var favorites by remember { mutableStateOf(prefs.getFavoriteMeals()) }
    val mealTypes = listOf(
        "breakfast" to strings.breakfast.ifBlank { "Mic dejun" },
        "lunch" to strings.lunch.ifBlank { "Prânz" },
        "dinner" to strings.dinner.ifBlank { "Cină" },
        "snack" to strings.snack.ifBlank { "Gustare" },
        "postworkout" to strings.mealPostWorkout.ifBlank { "Post-antrenament" },
        "drinks" to strings.drinks.ifBlank { "Băuturi" }
    )

    var autoLaunched by remember { mutableStateOf(false) }
    val cameraLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicturePreview()
    ) { bmp ->
        if (bmp != null) {
            photo = bmp
            estimate = null
            error = null
        } else if (photo == null) {
            onBack()
        }
    }

    // Ultima scanare reușită (per cont) → „refolosește" fără un nou apel plătit.
    var lastScanRaw by remember { mutableStateOf(prefs.getLastPhotoScan()) }
    val lastScan: org.json.JSONObject? = remember(lastScanRaw) {
        if (lastScanRaw.isBlank()) null
        else runCatching { org.json.JSONObject(lastScanRaw) }.getOrNull()
    }

    fun fillFrom(e: FoodEstimate) {
        estimate = e
        name = e.name
        grams = if (e.servingG > 0) e.servingG.toInt().toString() else ""
        kcal = if (e.calories > 0) e.calories.toInt().toString() else ""
        prot = String.format(java.util.Locale.US, "%.1f", e.proteinG)
        carbs = String.format(java.util.Locale.US, "%.1f", e.carbsG)
        fat = String.format(java.util.Locale.US, "%.1f", e.fatG)
        val baseGrams = if (e.servingG > 0) e.servingG else 100.0
        macroBase = MacroBase(baseGrams, e.calories, e.proteinG, e.carbsG, e.fatG)
        portionGrams = baseGrams.toFloat().coerceIn(20f, 800f)
    }

    fun reuseLastScan() {
        val j = lastScan ?: return
        fillFrom(
            FoodEstimate(
                name = j.optString("name"),
                servingG = j.optDouble("grams", 0.0),
                calories = j.optDouble("kcal", 0.0),
                proteinG = j.optDouble("protein", 0.0),
                carbsG = j.optDouble("carbs", 0.0),
                fatG = j.optDouble("fat", 0.0),
                confidence = j.optDouble("confidence", 0.0),
                cached = true,
                remaining = j.optInt("remaining", -1)
            )
        )
    }

    fun analyze() {
        val bmp = photo ?: return
        // Cota e impusă de server (per cont) — nu mai blocăm local, ca un cont premium
        // să nu fie limitat de vechea limită de 10/zi din prefs.
        analyzing = true
        error = null
        scope.launch {
            try {
                // Cheile Gemini/Groq stau pe backend; telefonul trimite doar poza.
                val e = FoodVisionApi.analyzeFood(bmp, prefs.getServerUrl(), lang.ifBlank { "ro" })
                prefs.recordPhotoScan()
                fillFrom(e)
                val j = org.json.JSONObject().apply {
                    put("name", e.name)
                    put("grams", e.servingG)
                    put("kcal", e.calories)
                    put("protein", e.proteinG)
                    put("carbs", e.carbsG)
                    put("fat", e.fatG)
                    put("confidence", e.confidence)
                    put("remaining", e.remaining)
                    put("ts", System.currentTimeMillis())
                }
                prefs.setLastPhotoScan(j.toString())
                lastScanRaw = j.toString()
            } catch (ex: Exception) {
                android.util.Log.w("PhotoScan", "analyze failed: ${ex.javaClass.simpleName}: ${ex.message}", ex)
                error = when {
                    ex.message == "not_signed_in" ->
                        if (lang == "ro") "Conectează-te ca să folosești scanarea AI."
                        else "Sign in to use AI scanning."
                    ex.message == "vision_quota" ->
                        if (lang == "ro") "Ai atins limita de scanări pentru azi. Se resetează mâine."
                        else "Daily scan limit reached. Resets tomorrow."
                    ex.message == "vision_budget" ->
                        if (lang == "ro") "Scanarea AI e temporar indisponibilă (buget zilnic atins). Încearcă mâine."
                        else "AI scanning is temporarily unavailable (daily budget). Try tomorrow."
                    ex.message == "vision_limit" ->
                        if (lang == "ro") "Prea multe scanări într-o oră. Încearcă mai târziu."
                        else "Too many scans this hour. Try later."
                    ex.message == "vision_not_configured" ->
                        if (lang == "ro") "Scanarea AI nu e configurată pe server."
                        else "AI scanning is not configured on the server."
                    ex.message?.startsWith("vision_http_") == true ->
                        if (lang == "ro") "Eroare AI (${ex.message}). Încearcă din nou."
                        else "AI error (${ex.message}). Try again."
                    ex is java.net.SocketTimeoutException || ex is java.io.IOException ->
                        if (lang == "ro") "Analiza a durat prea mult sau rețeaua e lentă. Încearcă din nou."
                        else "Analysis timed out or network is slow. Try again."
                    else -> if (lang == "ro") "Nu am putut analiza poza. Introdu manual valorile."
                    else "Could not analyze. Enter values manually."
                }
            } finally {
                analyzing = false
            }
        }
    }

    // Camera se deschide singură la intrare; analiza pornește singură după poză.
    LaunchedEffect(Unit) {
        if (!autoLaunched) {
            autoLaunched = true
            cameraLauncher.launch()
        }
    }
    LaunchedEffect(photo) {
        if (photo != null && estimate == null && !analyzing) analyze()
    }

    // Shimmer premium pe poză în timpul analizei (bandă de lumină care traversează).
    val shimmerPos = remember { Animatable(0f) }
    LaunchedEffect(analyzing) {
        if (analyzing) {
            shimmerPos.snapTo(0f)
            shimmerPos.animateTo(
                1f,
                animationSpec = infiniteRepeatable(
                    animation = tween(1200, easing = LinearEasing),
                    repeatMode = RepeatMode.Restart
                )
            )
        } else {
            shimmerPos.snapTo(0f)
        }
    }

    Scaffold(
        containerColor = Color.Transparent
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            InPageTopActions(
                onBack = onBack,
                horizontalPadding = 0.dp
            )
            Spacer(Modifier.height(4.dp))

            AppGlassCard(modifier = Modifier.fillMaxWidth(), p = p, cornerRadius = 16.dp, contentPadding = PaddingValues(16.dp)) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    photo?.let {
                        Box(modifier = Modifier.fillMaxWidth()) {
                            Image(
                                bitmap = it.asImageBitmap(),
                                contentDescription = null,
                                modifier = Modifier.fillMaxWidth().height(220.dp).clip(RoundedCornerShape(12.dp))
                                    .graphicsLayer { alpha = if (analyzing) 0.75f else 1f }
                            )
                            // Bandă de lumină (shimmer) care traversează poza în timpul scanării.
                            if (analyzing) {
                                Canvas(
                                    modifier = Modifier
                                        .matchParentSize()
                                        .clip(RoundedCornerShape(12.dp))
                                ) {
                                    val w = size.width
                                    val bandW = w * 0.35f
                                    val x = shimmerPos.value * (w + bandW) - bandW
                                    val brush = Brush.linearGradient(
                                        colors = listOf(
                                            Color.White.copy(alpha = 0f),
                                            Color.White.copy(alpha = 0.18f),
                                            Color.White.copy(alpha = 0f)
                                        ),
                                        start = Offset(x, 0f),
                                        end = Offset(x + bandW, size.height)
                                    )
                                    drawRect(brush = brush)
                                }
                            }
                            IconButton(
                                onClick = { cameraLauncher.launch() },
                                modifier = Modifier.align(Alignment.TopEnd).padding(8.dp)
                                    .background((if (isDark) Color.Black else Color.White).copy(alpha = 0.6f), androidx.compose.foundation.shape.CircleShape)
                            ) {
                                Icon(Icons.Default.CameraAlt, contentDescription = null, tint = p.tp, modifier = Modifier.size(20.dp))
                            }
                        }
                    } ?: run {
                        Box(
                            modifier = Modifier.fillMaxWidth().height(220.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                CircularProgressIndicator(color = p.ac)
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    if (lang == "ro") "Se deschide camera…" else "Opening camera…",
                                    color = p.ts, fontSize = 13.sp
                                )
                            }
                        }
                    }
                    if (analyzing) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(color = p.ac, modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                if (lang == "ro") "Se analizează poza…" else "Analyzing photo…",
                                color = p.ts, fontSize = 13.sp
                            )
                        }
                    }
                    error?.let {
                        Text(it, color = if (isDark) DangerTextDark else DangerTextLight, fontSize = 13.sp)
                    }
                    estimate?.let { e ->
                        AppGlassCard(modifier = Modifier.fillMaxWidth(), p = p, cornerRadius = 12.dp, contentPadding = PaddingValues(12.dp)) {
                            Column {
                                Text(
                                    if (lang == "ro") "Fel detectat" else "Detected dish",
                                    color = p.ts, fontSize = 12.sp, fontWeight = FontWeight.Bold
                                )
                                Text(e.name, color = p.tp, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp)
                                if (e.confidence > 0.0) {
                                    Text(
                                        "${(e.confidence * 100).toInt()}% ${if (lang == "ro") "încredere" else "confidence"}",
                                        color = p.ac, fontSize = 12.sp, fontWeight = FontWeight.SemiBold
                                    )
                                }
                                if (e.confidence in 0.01..0.49) {
                                    Text(
                                        if (lang == "ro") "Încredere scăzută — verifică valorile."
                                        else "Low confidence — please verify.",
                                        color = p.ts, fontSize = 12.sp
                                    )
                                }
                                if (e.cached) {
                                    Text(
                                        if (lang == "ro") "Din istoric · 0 cost" else "From history · no cost",
                                        color = p.ac, fontSize = 12.sp, fontWeight = FontWeight.SemiBold
                                    )
                                }
                                if (e.remaining >= 0) {
                                    Text(
                                        if (lang == "ro") "Îți mai rămân ${e.remaining} scanări azi"
                                        else "${e.remaining} scans left today",
                                        color = p.ts, fontSize = 12.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Refolosește ultima scanare: un tap, zero apeluri către provider.
            if (estimate == null && lastScan != null) {
                AppGlassCard(modifier = Modifier.fillMaxWidth(), p = p, cornerRadius = 16.dp, contentPadding = PaddingValues(16.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                if (lang == "ro") "Ultima scanare" else "Last scan",
                                color = p.ts, fontSize = 12.sp, fontWeight = FontWeight.Bold
                            )
                            Text(
                                lastScan.optString("name").ifBlank {
                                    if (lang == "ro") "Masă scanată" else "Scanned meal"
                                },
                                color = p.tp, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp
                            )
                            Text(
                                "${lastScan.optDouble("kcal", 0.0).toInt()} kcal · " +
                                    "${lastScan.optDouble("grams", 0.0).toInt()} g",
                                color = p.ts, fontSize = 12.sp
                            )
                        }
                        TextButton(onClick = { reuseLastScan() }) {
                            Text(
                                if (lang == "ro") "Refolosește" else "Reuse",
                                color = p.ac, fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            if (estimate != null || name.isNotBlank()) {
                AppGlassCard(modifier = Modifier.fillMaxWidth(), p = p, cornerRadius = 16.dp, contentPadding = PaddingValues(16.dp)) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            if (lang == "ro") "Confirmă și salvează în Daily Intake" else "Confirm and save to Daily Intake",
                            color = p.tp, fontWeight = FontWeight.Bold, fontSize = 16.sp
                        )
                        OutlinedTextField(
                            value = name, onValueChange = { name = it },
                            label = { Text(if (lang == "ro") "Nume" else "Name") },
                            singleLine = true, modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = p.ac, unfocusedBorderColor = p.bd, focusedTextColor = p.tp, unfocusedTextColor = p.tp)
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = grams, onValueChange = { grams = it.filter { c -> c.isDigit() || c == '.' } },
                                label = { Text("g") }, singleLine = true, modifier = Modifier.weight(1f),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = p.ac, unfocusedBorderColor = p.bd, focusedTextColor = p.tp, unfocusedTextColor = p.tp)
                            )
                            OutlinedTextField(
                                value = kcal, onValueChange = { kcal = it.filter { c -> c.isDigit() || c == '.' } },
                                label = { Text("kcal") }, singleLine = true, modifier = Modifier.weight(1f),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = p.ac, unfocusedBorderColor = p.bd, focusedTextColor = p.tp, unfocusedTextColor = p.tp)
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(
                                Triple(prot, "P") { v: String -> prot = v },
                                Triple(carbs, "C") { v: String -> carbs = v },
                                Triple(fat, "F") { v: String -> fat = v }
                            ).forEach { (value, suffix, set) ->
                                OutlinedTextField(
                                    value = value,
                                    onValueChange = { set(it.filter { c -> c.isDigit() || c == '.' }) },
                                    label = { Text(suffix) }, singleLine = true, modifier = Modifier.weight(1f),
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = p.ac, unfocusedBorderColor = p.bd, focusedTextColor = p.tp, unfocusedTextColor = p.tp)
                                )
                            }
                        }

                        // Slider de porție: macro-urile se recalculează live din baza per gram,
                        // ca utilizatorul să corecteze estimarea fără să scrie 4 câmpuri.
                        macroBase?.let { base ->
                            val maxPortion = (base.grams * 3.0).toFloat().coerceIn(150f, 1500f)
                            Column {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        strings.portionLabel.ifBlank { if (lang == "ro") "Porție" else "Portion" },
                                        color = p.ts, fontSize = 12.sp, fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        "${portionGrams.toInt()} g",
                                        color = p.tp, fontSize = 12.sp, fontWeight = FontWeight.Bold,
                                        fontFamily = JetBrainsMono
                                    )
                                }
                                Slider(
                                    value = portionGrams.coerceIn(20f, maxPortion),
                                    onValueChange = { v ->
                                        portionGrams = v
                                        if (base.grams > 0.0) {
                                            val ratio = v / base.grams
                                            grams = v.toInt().toString()
                                            kcal = (base.calories * ratio).toInt().toString()
                                            prot = String.format(java.util.Locale.US, "%.1f", base.proteinG * ratio)
                                            carbs = String.format(java.util.Locale.US, "%.1f", base.carbsG * ratio)
                                            fat = String.format(java.util.Locale.US, "%.1f", base.fatG * ratio)
                                        }
                                    },
                                    valueRange = 20f..maxPortion,
                                    colors = SliderDefaults.colors(
                                        thumbColor = p.ac,
                                        activeTrackColor = p.ac,
                                        inactiveTrackColor = p.bd
                                    )
                                )
                            }
                        }

                        // Favorite: o masă corectată o dată se salvează și se re-adăugă
                        // dintr-un tap, fără scanare nouă.
                        if (favorites.isNotEmpty()) {
                            Text(
                                strings.favoriteMeals.ifBlank { if (lang == "ro") "Favorite" else "Favorites" },
                                color = p.ts, fontSize = 12.sp, fontWeight = FontWeight.SemiBold
                            )
                            androidx.compose.foundation.lazy.LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(favorites.size) { index ->
                                    val fav = runCatching { org.json.JSONObject(favorites[index]) }.getOrNull() ?: return@items
                                    val favName = fav.optString("name")
                                    if (favName.isBlank()) return@items
                                    androidx.compose.material3.AssistChip(
                                        onClick = {
                                            name = favName
                                            grams = fav.optDouble("grams", 0.0).toInt().toString()
                                            kcal = fav.optDouble("kcal", 0.0).toInt().toString()
                                            prot = String.format(java.util.Locale.US, "%.1f", fav.optDouble("protein", 0.0))
                                            carbs = String.format(java.util.Locale.US, "%.1f", fav.optDouble("carbs", 0.0))
                                            fat = String.format(java.util.Locale.US, "%.1f", fav.optDouble("fat", 0.0))
                                            val baseGrams = fav.optDouble("grams", 0.0).let { if (it > 0) it else 100.0 }
                                            macroBase = MacroBase(
                                                baseGrams,
                                                fav.optDouble("kcal", 0.0),
                                                fav.optDouble("protein", 0.0),
                                                fav.optDouble("carbs", 0.0),
                                                fav.optDouble("fat", 0.0)
                                            )
                                            portionGrams = baseGrams.toFloat().coerceIn(20f, 1500f)
                                            mealType = fav.optString("meal", mealType).ifBlank { mealType }
                                        },
                                        label = { Text(favName, fontSize = 11.sp, maxLines = 1) }
                                    )
                                }
                            }
                        }
                        ExposedDropdownMenuBox(expanded = mealExpanded, onExpandedChange = { mealExpanded = !mealExpanded }) {
                            OutlinedTextField(
                                value = mealTypes.find { it.first == mealType }?.second ?: "",
                                onValueChange = {}, readOnly = true, modifier = Modifier.fillMaxWidth().menuAnchor(),
                                label = { Text(strings.selectMealType.ifBlank { "Masă" }) },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = mealExpanded) },
                                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = p.ac, unfocusedBorderColor = p.bd, focusedTextColor = p.tp, unfocusedTextColor = p.tp)
                            )
                            ExposedDropdownMenu(expanded = mealExpanded, onDismissRequest = { mealExpanded = false }, modifier = Modifier.background(p.card)) {
                                mealTypes.forEach { (key, label) ->
                                    DropdownMenuItem(text = { Text(label, color = p.tp) }, onClick = { mealType = key; mealExpanded = false })
                                }
                            }
                        }
                        TextButton(
                            onClick = {
                                val j = org.json.JSONObject().apply {
                                    put("name", name)
                                    put("grams", grams.toDoubleOrNull() ?: 0.0)
                                    put("kcal", kcal.toDoubleOrNull() ?: 0.0)
                                    put("protein", prot.toDoubleOrNull() ?: 0.0)
                                    put("carbs", carbs.toDoubleOrNull() ?: 0.0)
                                    put("fat", fat.toDoubleOrNull() ?: 0.0)
                                    put("meal", mealType)
                                }
                                prefs.addFavoriteMeal(j.toString())
                                favorites = prefs.getFavoriteMeals()
                            },
                            enabled = name.isNotBlank() && (kcal.toDoubleOrNull() ?: 0.0) > 0,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                strings.saveAsFavorite.ifBlank {
                                    if (lang == "ro") "Salvează ca masă favorită" else "Save as favorite meal"
                                },
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = p.ac
                            )
                        }
                        Button(
                            onClick = {
                                scope.launch {
                                    kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                                        val db = AppDatabase.getDatabase(context)
                                        FoodManager(db).addFood(
                                            userId = userId,
                                            barcode = "ai-scan",
                                            name = name.ifBlank { if (lang == "ro") "Masă scanată AI" else "AI scanned meal" },
                                            brand = "",
                                            mealType = mealType,
                                            servingSize = grams.toDoubleOrNull() ?: 0.0,
                                            servingUnit = "g",
                                            calories = kcal.toDoubleOrNull() ?: 0.0,
                                            proteinG = prot.toDoubleOrNull() ?: 0.0,
                                            carbsG = carbs.toDoubleOrNull() ?: 0.0,
                                            fatG = fat.toDoubleOrNull() ?: 0.0,
                                            fiberG = 0.0
                                        )
                                    }
                                    // Corecțiile intră în cache-ul serverului: următoarea
                                    // scanare a aceleiași poze întoarce valorile corectate.
                                    estimate?.imageHash?.takeIf { it.isNotBlank() }?.let { hash ->
                                        val finalName = name.ifBlank { "AI scanned meal" }
                                        val finalGrams = grams.toDoubleOrNull() ?: 0.0
                                        val finalKcal = kcal.toDoubleOrNull() ?: 0.0
                                        val finalProt = prot.toDoubleOrNull() ?: 0.0
                                        val finalCarbs = carbs.toDoubleOrNull() ?: 0.0
                                        val finalFat = fat.toDoubleOrNull() ?: 0.0
                                        kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.IO).launch {
                                            runCatching {
                                                FoodVisionApi.sendFeedback(
                                                    imageHash = hash,
                                                    serverUrl = prefs.getServerUrl(),
                                                    lang = lang.ifBlank { "ro" },
                                                    name = finalName,
                                                    servingG = finalGrams,
                                                    calories = finalKcal,
                                                    proteinG = finalProt,
                                                    carbsG = finalCarbs,
                                                    fatG = finalFat
                                                )
                                            }
                                        }
                                    }
                                    onSaved()
                                }
                            },
                            enabled = name.isNotBlank() && (kcal.toDoubleOrNull() ?: 0.0) > 0,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = p.ac, contentColor = Color.White),
                            modifier = Modifier.fillMaxWidth().height(50.dp)
                        ) {
                            Icon(Icons.Default.Check, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text(strings.addToJournal.ifBlank { "Adaugă în jurnal" }, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
            Spacer(Modifier.height(AppConstants.BOTTOM_NAV_PADDING))
        }
    }
}

/**
 * Baza nutrițională a unei porții de referință. Sliderul de porție scalează
 * aceste valori proporțional, ca macro-urile să rămână consistente.
 */
private data class MacroBase(
    val grams: Double,
    val calories: Double,
    val proteinG: Double,
    val carbsG: Double,
    val fatG: Double
)
