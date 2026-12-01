package com.example.kinetic


import android.app.PictureInPictureParams
import android.app.PendingIntent
import android.content.Intent
import android.content.pm.PackageManager
import android.speech.SpeechRecognizer
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import androidx.compose.foundation.BorderStroke
import android.os.Build
import android.os.Bundle
import android.util.Rational
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.app.ActivityCompat
import androidx.annotation.RequiresApi
import kotlinx.coroutines.tasks.await
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableDoubleStateOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.distinctUntilChanged
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import com.example.kinetic.ui.theme.JetBrainsMono
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import coil.compose.AsyncImage
import com.example.kinetic.ui.components.AppGlassCard
import com.example.kinetic.ui.components.GradientNextExerciseButton
import com.example.kinetic.ui.components.GlassCard
import com.example.kinetic.ui.components.InPageTopActions
import com.example.kinetic.ui.components.KineticHeaderController
import com.example.kinetic.ui.components.LocalKineticHeader
import com.example.kinetic.ui.theme.*
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Locale
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.foundation.text.BasicTextField
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.kinetic.shared.SetTypes
import androidx.glance.appwidget.updateAll


// ============================================
// Ecranele de workout extrase din MainActivity
// ============================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExerciseListScreen(grupaMusculara: String, isLbs: Boolean = false, isDark: Boolean = true, onBackClick: () -> Unit, onWorkoutSaved: () -> Unit = {}) {
    val context = LocalContext.current
    val userId = remember { UserProfileManager(context).getOwnUserId() }
    val strings = LanguageManager.getStrings(context)
    val viewModel: MainViewModel = viewModel()
    var exercitii by remember { mutableStateOf<List<ExerciseListItem>>(emptyList()) }
    var selectedExercise: ExerciseDefinition? by remember { mutableStateOf(null) }
    var selectedProgressExercise: String? by remember { mutableStateOf(null) }
    var reloadToken by remember { mutableStateOf(0) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedEquipment by remember { mutableStateOf<String?>(null) }
    val exerciseSummaries by viewModel.exerciseSummaries.collectAsState()

    val p = appPalette(isDark)
    val surfaceBg = p.bg
    val textPrimary = p.tp
    val textSecondary = p.ts
    val cardBg = p.card
    val accent = p.ac

    LaunchedEffect(grupaMusculara, reloadToken) {
        viewModel.getExercitiiPentruGrupa(userId, grupaMusculara) { exercitii = it }
    }

    LaunchedEffect(exercitii) {
        val allNames = exercitii.map { it.exercise.nume }
        if (allNames.isNotEmpty()) {
            viewModel.loadExerciseSummaries(userId, allNames)
        }
    }

    val equipmentTypes = remember {
        listOf("Dumbbells", "Barbell", "Machine", "Cable", "Bodyweight", "EZ Bar", "Smith Machine", "Kettlebell", "Stability Ball", "Sled Machine", "Band")
    }
    val filteredExercises by remember(exercitii, searchQuery, selectedEquipment) {
        derivedStateOf {
            exercitii.filter { item ->
                (searchQuery.isBlank() || item.exercise.nume.contains(searchQuery, ignoreCase = true)) &&
                (selectedEquipment == null || item.equipment == selectedEquipment)
            }
        }
    }

    BackHandler {
        when {
            selectedProgressExercise != null -> selectedProgressExercise = null
            selectedExercise != null -> selectedExercise = null
            else -> onBackClick()
        }
    }

    if (selectedProgressExercise != null) {
        CalendarScreen(
            isLbs = isLbs,
            initialExercise = selectedProgressExercise,
            isDark = isDark,
            onBackClick = { selectedProgressExercise = null }
        )
    } else if (selectedExercise != null) {
        ExerciseInputScreen(
            exercise = selectedExercise!!,
            grupaMusculara = grupaMusculara,
            isLbs = isLbs,
            isDark = isDark,
            onBackClick = { selectedExercise = null },
            onOpenProgress = { name -> selectedProgressExercise = name },
            onWorkoutSaved = onWorkoutSaved,
            strings = strings
        )
    } else {
    val listState = rememberLazyListState()
    val searchBarPx = with(LocalDensity.current) { 170.dp.roundToPx() }
    var scrollOffset by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(listState) {
        snapshotFlow {
            val firstItem = listState.layoutInfo.visibleItemsInfo.firstOrNull()
            if (firstItem != null && firstItem.index == 0) {
                -firstItem.offset.toFloat() / firstItem.size.toFloat()
            } else if (firstItem != null) {
                1f
            } else {
                0f
            }
        }.collect { progress ->
            scrollOffset = progress.coerceIn(0f, 1f)
        }
    }

    val offsetAnim by animateFloatAsState(
        targetValue = scrollOffset,
        animationSpec = spring(dampingRatio = 0.8f, stiffness = 400f),
        label = "offset"
    )

    Scaffold(
        containerColor = bgColor()
        ) { paddingValues ->
            Box(modifier = Modifier.padding(paddingValues).fillMaxSize()) {
                LazyColumn(
                    state = listState,
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 238.dp, bottom = AppConstants.BOTTOM_NAV_PADDING),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(filteredExercises) { item ->
                        val exercitiu = item.exercise
                        GlassCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { selectedExercise = exercitiu },
                            shape = RoundedCornerShape(16.dp),
                            isDark = isDark,
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Column {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(240.dp)
                                        .background(if (isDark) DarkCard else SurfaceMutedLight),
                                    contentAlignment = Alignment.Center
                                ) {
                                    val gifUrl = ExerciseGifs.getGif(exercitiu.nume)
                                    if (gifUrl != null) {
                                        AsyncImage(
                                            model = gifUrl,
                                            contentDescription = exercitiu.nume,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(240.dp)
                                                .padding(4.dp),
                                            contentScale = ContentScale.Fit
                                        )
                                    } else {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Icon(
                                                Icons.Default.PlayCircle,
                                                contentDescription = null,
                                                tint = accentColor().copy(alpha = 0.6f),
                                                modifier = Modifier.size(48.dp)
                                            )
                                            Spacer(modifier = Modifier.height(8.dp))
                                            Text(
                                                text = strings.demoExercise,
                                                style = MaterialTheme.typography.labelLarge,
                                                color = secondaryTextColor(),
                                                letterSpacing = 2.sp
                                            )
                                        }
                                    }
                                }

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = exercitiu.nume,
                                            style = MaterialTheme.typography.titleLarge,
                                            color = textColor(),
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            softWrap = false,
                                            modifier = Modifier.basicMarquee(iterations = Int.MAX_VALUE, initialDelayMillis = 0, repeatDelayMillis = 500, velocity = 15.dp)
                                        )
                                        val summary = exerciseSummaries[exercitiu.nume]
                                        if (summary != null && summary.bestWeight > 0) {
                                            Text(
                                                text = "PR: ${summary.bestWeight.toInt()}kg × ${summary.bestReps}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = DangerMuted
                                            )
                                        }
                                    }
                                    IconButton(
                                        onClick = {
                                            viewModel.setFavorite(
                                                userId = userId,
                                                grupa = grupaMusculara,
                                                numeExercitiu = exercitiu.nume,
                                                isFavorite = !item.isFavorite
                                            ) {
                                                reloadToken++
                                            }
                                        },
                                        modifier = Modifier.size(40.dp)
                                    ) {
                                        Icon(
                                            if (item.isFavorite) Icons.Default.Star else Icons.Default.StarBorder,
                                            contentDescription = strings.favorite,
                                            tint = if (item.isFavorite) RecoveryYellow else secondaryTextColor()
                                        )
                                    }
                                    Box(
                                        modifier = Modifier
                                                                                        .background(DarkRed.copy(alpha = 0.2f), RoundedCornerShape(8.dp))
                                            .padding(horizontal = 12.dp, vertical = 6.dp)
                                    ) {
                                        Text(
                                            strings.add,
                                            color = accentColor(),
                                            fontWeight = FontWeight.Medium,
                                            fontSize = 13.sp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .offset(y = (-238 * offsetAnim).dp)
                        .alpha(1f - offsetAnim)
                        .background(surfaceBg)
                ) {
                    InPageTopActions(
                        onBack = onBackClick,
                        horizontalPadding = 16.dp,
                        verticalPadding = 4.dp
                    )
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text(strings.search, color = textSecondary) },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = textSecondary) },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(Icons.Default.Clear, contentDescription = strings.clear, tint = textSecondary)
                                }
                            }
                        },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = accent,
                            unfocusedBorderColor = dividerColor(),
                            cursorColor = accent,
                            focusedTextColor = textPrimary,
                            unfocusedTextColor = textPrimary,
                            focusedContainerColor = cardBg.copy(alpha = 0.5f),
                            unfocusedContainerColor = cardBg.copy(alpha = 0.5f)
                        ),
                        shape = RoundedCornerShape(12.dp)
                    )

                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(vertical = 4.dp)
                    ) {
                        item {
                            FilterChip(
                                selected = selectedEquipment == null,
                                onClick = { selectedEquipment = null },
                                label = { Text(strings.allGroups) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = accent,
                                    selectedLabelColor = androidx.compose.material3.MaterialTheme.colorScheme.onPrimary,
                                    containerColor = cardBg,
                                    labelColor = textSecondary
                                ),
                                shape = RoundedCornerShape(10.dp)
                            )
                        }
                        items(equipmentTypes) { eq ->
                            FilterChip(
                                selected = selectedEquipment == eq,
                                onClick = { selectedEquipment = if (selectedEquipment == eq) null else eq },
                                label = { Text(LanguageManager.translateEquipment(eq, strings)) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = accent,
                                    selectedLabelColor = androidx.compose.material3.MaterialTheme.colorScheme.onPrimary,
                                    containerColor = cardBg,
                                    labelColor = textSecondary
                                ),
                                shape = RoundedCornerShape(10.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

// ── Confetti/particle burst: particule efemere care radiază din butonul de save ──
private data class ConfettiParticle(
    val color: Color,
    val angle: Float,      // radiani; π..2π → evantai în sus (sin negativ = sus în Compose)
    val distance: Float,   // în dp
    val size: Float,       // în dp
    val rotationSpeed: Float,
    val delay: Float       // 0..0.35 stagger pentru efect natural
)

@Composable
private fun ConfettiBurst(
    trigger: Int,
    isDark: Boolean,
    isPR: Boolean = false,
    // Overlay peste rând: nu participă la layout, ca să nu lase spațiu gol sub rândul salvat.
    modifier: Modifier = Modifier
) {
    if (trigger <= 0) return
    val progress = remember { Animatable(0f) }
    val particles = remember(trigger, isPR) {
        val rnd = Random(trigger * 7919L + 31L)
        val base = if (isPR) {
            if (isDark) {
                listOf(GoldPR, RecoveryOrange, MuscleCalves, GoldPale, Color.White)
            } else {
                listOf(RecoveryOrange, WarningAmberDeep, MuscleCalves, GoldPale, Color.White)
            }
        } else {
            if (isDark) {
                listOf(RecoveryGreen, TimerGreen, SuccessGreenPale, SuccessLime, Color.White)
            } else {
                listOf(SuccessGreenVivid, RecoveryGreen, SuccessGreenPale, SuccessLime, Color.White)
            }
        }
        List(30) {
            ConfettiParticle(
                color = base[rnd.nextInt(base.size)],
                angle = PI.toFloat() + rnd.nextFloat() * PI.toFloat(), // π..2π → jumătate de cerc în sus
                distance = 36f + rnd.nextFloat() * 66f,
                size = 3f + rnd.nextFloat() * 3.2f,
                rotationSpeed = (if (rnd.nextBoolean()) 1 else -1) * (200f + rnd.nextFloat() * 400f),
                delay = rnd.nextFloat() * 0.35f
            )
        }
    }
    val playedFor = remember { mutableIntStateOf(0) }
    LaunchedEffect(trigger) {
        if (playedFor.intValue != trigger) {
            playedFor.intValue = trigger
            progress.snapTo(0f)
            progress.animateTo(1f, tween(900, easing = FastOutSlowInEasing))
        }
    }
    Canvas(modifier = modifier) {
        val cx = size.width - 60.dp.toPx() // în dreptul butonului de save
        val cy = size.height - 10.dp.toPx() // jos în rând, de unde pleacă burst-ul
        val gravity = 26.dp.toPx()
        particles.forEach { p ->
            val t = ((progress.value - p.delay) / (1f - p.delay)).coerceIn(0f, 1f)
            if (t <= 0f) return@forEach
            val radius = p.distance.dp.toPx() * t
            val x = cx + cos(p.angle) * radius
            val y = cy + sin(p.angle) * radius + gravity * t * t
            val alpha = if (t > 0.72f) (1f - (t - 0.72f) / 0.28f) else 1f
            val half = p.size.dp.toPx() / 2f
            rotate(degrees = p.rotationSpeed * t, pivot = Offset(x, y)) {
                drawRect(
                    color = p.color.copy(alpha = alpha.coerceIn(0f, 1f)),
                    topLeft = Offset(x - half, y - half),
                    size = Size(half * 2f, half * 2f)
                )
            }
        }
    }
}

// ============================================
// Ecranul 3: Input Seturi
// ============================================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExerciseInputScreen(
    exercise: ExerciseDefinition,
    grupaMusculara: String,
    isLbs: Boolean = false,
    isDark: Boolean = false,
    onBackClick: () -> Unit,
    onNextExercise: (() -> Unit)? = null,
    onFinishExercise: () -> Unit = {},
    onOpenProgress: (String) -> Unit = {},
    onWorkoutSaved: () -> Unit = {},
    workoutStartTimeMs: Long = System.currentTimeMillis(),
    showFinishButton: Boolean = true,
    strings: Strings,
    currentIndex: Int = 0,
    totalExercises: Int = 0,
    nextExerciseName: String? = null,
    nextExerciseSets: String = "",
    phase: String = "WARMUP"
) {
    val isStretch = exercise.nume.contains("Stretch", ignoreCase = true)
    if (isStretch) {
        StretchExerciseScreen(
            exercise = exercise,
            isLbs = isLbs,
            isDark = isDark,
            onBackClick = onBackClick,
            onNextExercise = onNextExercise,
            onFinishExercise = onFinishExercise,
            onOpenProgress = onOpenProgress,
            onWorkoutSaved = onWorkoutSaved,
            strings = strings,
            currentIndex = currentIndex,
            totalExercises = totalExercises,
            nextExerciseName = nextExerciseName,
            nextExerciseSets = nextExerciseSets,
            phase = phase
        )
        return
    }
    val context = LocalContext.current
    val userId = remember { UserProfileManager(context).getOwnUserId() }
    val viewModel: MainViewModel = viewModel()
    val soundManager = remember { SoundManager(context.applicationContext) }
    DisposableEffect(Unit) {
        onDispose { soundManager.release() }
    }
    // Cât timp ecranul de exercițiu e deschis, display-ul nu se stinge între serii.
    val activity = context as? android.app.Activity
    DisposableEffect(activity) {
        activity?.window?.addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        onDispose {
            activity?.window?.clearFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }
    var currentSets by remember { mutableStateOf(listOf<SetEntry>(SetEntry(0.0, 0))) }
    var showSaveConfirmation by remember { mutableStateOf(false) }
    var isPR by remember { mutableStateOf(false) }
    // Pulsul de succes pe butonul de save al seriei
    var lastSavedSetIndex by remember { mutableIntStateOf(-1) }
    var savePulseTick by remember { mutableIntStateOf(0) }
    var lastPRSetIndex by remember { mutableIntStateOf(-1) }
    var prBurstTick by remember { mutableIntStateOf(0) }
    val pulseScope = rememberCoroutineScope()
    var noteText by remember { mutableStateOf("") }
    var history by remember { mutableStateOf<List<ExerciseWithDate>>(emptyList()) }
    var stats by remember { mutableStateOf(ExerciseStats(0.0, 0, 0.0)) }
    var oneRmTrend by remember { mutableStateOf<List<Pair<Long, Double>>>(emptyList()) }
    val textSecondary = if (isSystemInDarkTheme()) secondaryTextColor() else LightTextSecondary
    var volumeSummary by remember { mutableStateOf(VolumeSummary(0.0, 0.0, 0.0)) }
    val prefs = remember { PreferencesManager(context, UserProfileManager(context)) }
    // Pauza trăiește în prefs ca timestamp de final; remainingSeconds e doar UI.
    var restSeconds by remember { mutableStateOf(prefs.getRestDurationSec()) }
    var restEndAtMs by remember { mutableStateOf(prefs.getRestEndAtMs()) }
    var remainingSeconds by remember { mutableStateOf(0) }
    // Rândul de set expandat (steppere vizibile doar la editare). -1 = niciunul.
    var editingSetIndex by remember { mutableIntStateOf(-1) }
    var showNotesDialog by remember { mutableStateOf(false) }
    var showHistorySheet by remember { mutableStateOf(false) }
    var showStatsSheet by remember { mutableStateOf(false) }
    var showRestDialog by remember { mutableStateOf(false) }
    var showTimerExpired by remember { mutableStateOf(false) }
    // Ultimul rând șters local — UNDO îl pune la loc, la aceeași poziție.
    var undoSet by remember { mutableStateOf<Pair<Int, SetEntry>?>(null) }
    // Ultimul set șters din cardul de istorie — UNDO îl readaugă în DB (total + PR recalculate).
    var undoHistorySet by remember { mutableStateOf<DeletedSetUndo?>(null) }
    var customTimerText by remember { mutableStateOf("") }
    var editingSet by remember { mutableStateOf<ExercitiuEntity?>(null) }
    var isFavorite by remember { mutableStateOf(false) }
    // Ultima salvare de set — delta dintre salvări se acumulează corect în Weekly Summary.
    // (Fiecare set creează un rând separat în antrenamente, deci salvăm timpul scurs de la ultimul
    //  set, nu durata totală a sesiunii — altfel weekly sum ar fi durata × numărul de seturi.)
    var lastSetSavedMs by remember { mutableLongStateOf(workoutStartTimeMs) }

    LaunchedEffect(exercise.nume, userId) {
        val meta = AppDatabase.getDatabase(context).exerciseMetadataDao().getByName(userId, exercise.nume)
        isFavorite = meta?.isFavorite == true
    }

    BackHandler {
        when {
            editingSet != null -> editingSet = null
            else -> onBackClick()
        }
    }

    fun refreshExerciseData() {
        viewModel.getIstoricCuDate(userId, exercise.nume) { history = it }
        viewModel.getStatisticiExercitiu(userId, exercise.nume) { stats = it }
        viewModel.getVolumeSummary(userId) { volumeSummary = it }
        viewModel.getOneRmTrend(userId, exercise.nume) { oneRmTrend = it }
    }

    // Salvare unică — folosită de butonul principal din bara fixă de jos.
    fun saveCurrentSets() {
        val filled = currentSets.filter { it.greutateKg > 0 || it.repetari > 0 }
        if (filled.isEmpty()) return
        val nowMs = System.currentTimeMillis()
        val elapsedDelta = (nowMs - lastSetSavedMs).coerceAtLeast(0L)
        lastSetSavedMs = nowMs
        val savedIndex = currentSets.indexOfLast { it.greutateKg > 0 || it.repetari > 0 }
        viewModel.salveazaAntrenament(
            userId = userId,
            grupaMusculara = grupaMusculara,
            numeExercitiu = exercise.nume,
            seturi = filled,
            note = noteText,
            durationMs = elapsedDelta
        ) { newPR ->
            refreshExerciseData()
            onWorkoutSaved()
            Analytics.logOnce(context, "first_set_logged", "first_set_logged")
            Analytics.log("set_logged", mapOf("exercise" to exercise.nume, "sets" to filled.size))
            isPR = newPR
            lastSavedSetIndex = savedIndex
            savePulseTick++
            if (newPR) {
                lastPRSetIndex = savedIndex
                prBurstTick++
                soundManager.playPrSound()
            }
            // Pauza pornește singură după fiecare serie salvată.
            val endAt = System.currentTimeMillis() + restSeconds * 1000L
            restEndAtMs = endAt
            remainingSeconds = restSeconds
            prefs.setRestEndAtMs(endAt)
            RestTimerNotifier.ensureChannel(context)
            pulseScope.launch {
                delay(if (newPR) 950 else 420)
                showSaveConfirmation = true
            }
        }
    }

    LaunchedEffect(exercise.nume) {
        refreshExerciseData()
    }

    fun startRestTimer(seconds: Int) {
        val endAt = System.currentTimeMillis() + seconds * 1000L
        restEndAtMs = endAt
        remainingSeconds = seconds
        prefs.setRestEndAtMs(endAt)
        RestTimerNotifier.ensureChannel(context)
    }

    fun stopRestTimer() {
        restEndAtMs = 0L
        remainingSeconds = 0
        prefs.clearRestEndAtMs()
        RestTimerNotifier.cancel(context)
    }

    // Cât timp ecranul e vizibil, dialogul din aplicație e suficient; alarma e
    // programată doar când aplicația trece în fundal, ca să nu avem două semnale.
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_STOP -> {
                    val endAt = restEndAtMs
                    if (endAt > System.currentTimeMillis()) {
                        RestTimerNotifier.schedule(context, endAt, exercise.nume)
                    }
                }
                Lifecycle.Event.ON_START -> RestTimerNotifier.cancel(context)
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            // Navigarea în afara ecranului nu oprește pauza: o anunțăm prin alarmă.
            val endAt = restEndAtMs
            if (endAt > System.currentTimeMillis()) {
                RestTimerNotifier.schedule(context, endAt, exercise.nume)
            }
        }
    }

    // UNDO-ul dispare singur după câteva secunde.
    LaunchedEffect(undoSet, undoHistorySet) {
        if (undoSet != null || undoHistorySet != null) {
            delay(4_000)
            undoSet = null
            undoHistorySet = null
        }
    }

    // Referință sub fiecare rând: ultima serie din altă zi pentru aceeași poziție + cea mai bună serie (PR).
    val pastPerformance = remember(history) {
        val dayStart = java.util.Calendar.getInstance().apply {
            set(java.util.Calendar.HOUR_OF_DAY, 0)
            set(java.util.Calendar.MINUTE, 0)
            set(java.util.Calendar.SECOND, 0)
            set(java.util.Calendar.MILLISECOND, 0)
        }.timeInMillis
        val past = history
            .filter { it.antrenamentData < dayStart }
            .sortedByDescending { it.antrenamentData }
        val byIndex = LinkedHashMap<Int, ExercitiuEntity>()
        past.forEach { entry ->
            if (!byIndex.containsKey(entry.exercise.setIndex)) byIndex[entry.exercise.setIndex] = entry.exercise
        }
        PastPerformance(
            byIndex = byIndex,
            last = past.firstOrNull()?.exercise,
            pr = history.maxWithOrNull(
                compareBy({ it.exercise.greutateKg }, { it.exercise.repetari })
            )?.exercise
        )
    }

    // Serie curentă bate recordul? Indicatorul apare direct pe SET DONE.
    val livePr = remember(currentSets, pastPerformance) {
        val current = currentSets.lastOrNull { it.greutateKg > 0 || it.repetari > 0 }
            ?: return@remember false
        val ref = pastPerformance.pr ?: return@remember false
        current.greutateKg > ref.greutateKg ||
            (current.greutateKg == ref.greutateKg && current.repetari > ref.repetari)
    }

    // Primul set preia ultima serie salvată pentru exercițiul curent (dacă e încă gol).
    LaunchedEffect(history) {
        val latest = history.maxByOrNull { it.antrenamentData }?.exercise ?: return@LaunchedEffect
        if (latest.greutateKg <= 0.0 && latest.repetari <= 0) return@LaunchedEffect
        if (currentSets.size == 1 && currentSets[0].greutateKg <= 0.0 && currentSets[0].repetari <= 0) {
            currentSets = listOf(SetEntry(latest.greutateKg, latest.repetari))
        }
    }

    // Ciorna sesiunii: seriile și notița se scriu imediat în prefs, deci un proces
    // omorât între seturi revine exact de unde a rămas.
    LaunchedEffect(exercise.nume) {
        val draft = prefs.getDraftSets(exercise.nume)
        if (draft.isNotEmpty()) currentSets = draft
        noteText = prefs.getDraftNote(exercise.nume)
    }

    LaunchedEffect(currentSets, noteText, exercise.nume) {
        prefs.setDraftSets(exercise.nume, currentSets)
        prefs.setDraftNote(exercise.nume, noteText)
    }

    // Pauza: recalculăm din timestamp la fiecare 500 ms. Dacă a expirat cât
    // aplicația era închisă, o arătăm imediat ca terminată.
    LaunchedEffect(restEndAtMs) {
        if (restEndAtMs <= 0L) {
            remainingSeconds = 0
            return@LaunchedEffect
        }
        while (true) {
            val leftMs = restEndAtMs - System.currentTimeMillis()
            remainingSeconds = ((leftMs + 999) / 1000L).toInt().coerceAtLeast(0)
            if (leftMs <= 0L) break
            delay(500)
        }
        restEndAtMs = 0L
        prefs.clearRestEndAtMs()
        RestTimerNotifier.cancel(context)
        vibratePhone(context)
        showTimerExpired = true
    }

    editingSet?.let { set ->
        EditSetDialog(
            set = set,
            isLbs = isLbs,
            onDismiss = { editingSet = null },
            onSave = { updated ->
                viewModel.updateSet(updated) {
                    editingSet = null
                    refreshExerciseData()
                }
            }
        )
    }

    if (showSaveConfirmation) {
        var animScale by remember { mutableFloatStateOf(0f) }
        LaunchedEffect(Unit) { animScale = 1f }
        val scale by animateFloatAsState(targetValue = animScale, animationSpec = spring(dampingRatio = 0.4f, stiffness = 300f), label = "check")
        val iconColor = if (isPR) GoldPR else RecoveryGreen
        val icon: androidx.compose.ui.graphics.painter.Painter = if (isPR) androidx.compose.ui.res.painterResource(R.drawable.trophy_star) else androidx.compose.ui.graphics.vector.rememberVectorPainter(Icons.Default.CheckCircle)

        val validSets = currentSets.filter { it.greutateKg > 0 || it.repetari > 0 }
        val totalVolume = validSets.sumOf { it.greutateKg * it.repetari }
        val totalSets = validSets.size
        val maxWeight = validSets.maxOfOrNull { it.greutateKg } ?: 0.0
        val totalReps = validSets.sumOf { it.repetari }

        AlertDialog(
            onDismissRequest = { showSaveConfirmation = false },
            containerColor = Color.Transparent,
            titleContentColor = textColor(),
            textContentColor = secondaryTextColor(),
            title = {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Icon(
                        icon,
                        contentDescription = null,
                        tint = if (icon is androidx.compose.ui.graphics.vector.VectorPainter) iconColor else androidx.compose.ui.graphics.Color.Unspecified,
                        modifier = Modifier.size(56.dp).scale(scale)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = if (isPR) "\uD83C\uDFC6 NEW PR!" else LanguageManager.getStrings(context).workoutCompleted,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = textColor(),
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = exercise.nume,
                        fontSize = 14.sp,
                        color = secondaryTextColor(),
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            },
            text = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        StatItem(label = LanguageManager.getStrings(context).volume, value = String.format(java.util.Locale.ROOT, "%.0f", totalVolume), unit = "kg", accent = accentColor())
                        StatItem(label = LanguageManager.getStrings(context).sets, value = "$totalSets", unit = "", accent = accentColor())
                        StatItem(label = LanguageManager.getStrings(context).reps, value = "$totalReps", unit = "", accent = accentColor())
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        StatItem(label = LanguageManager.getStrings(context).maxWeight, value = String.format(java.util.Locale.ROOT, "%.1f", maxWeight), unit = "kg", accent = accentColor())
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        // Doar închide dialogul — utilizatorul rămâne în exercițiul selectat
                        // și poate adăuga alte seturi sau ieși prin săgeata de back.
                        showSaveConfirmation = false
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(strings.ok, color = accentColor(), fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
            },
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .background(
                    if (isDark) DarkCard else Color.White
                )
                .border(
                    width = 1.dp,
                    color = if (isDark) Color.White.copy(alpha = 0.12f) else Color.Black.copy(alpha = 0.08f),
                    shape = RoundedCornerShape(8.dp)
                )
        )
    }

    val dark = isDark
    val Bg = if (dark) DarkBackground else LightBackground
    val S1 = if (dark) DarkCard else Color.White
    val S2 = if (dark) DarkCard else SurfaceMutedLight
    val RedC = Ember
    val RedL = EmberLight
    val RedD = Ember.copy(alpha = 0.22f)
    val AmberC = AmberCoral
    val Mut = secondaryTextColor()
    val Dim = if (dark) DimTextDark else DimTextLight
    val Txt = if (dark) textColor() else LightTextPrimary
    val Bdr = if (dark) Color.White.copy(alpha = 0.10f) else Color.Black.copy(alpha = 0.08f)
    val BdrInput = if (dark) NeutralBorderDark else LightDividerGray
    val Bdr2 = if (dark) DarkDivider else LightDividerGray

    if (showTimerExpired) {
        AlertDialog(
            onDismissRequest = { showTimerExpired = false },
            containerColor = Color.Transparent,
            titleContentColor = textColor(),
            title = {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Icon(
                        Icons.Default.Timer,
                        contentDescription = null,
                        tint = accentColor(),
                        modifier = Modifier.size(56.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = LanguageManager.getStrings(context).timerFinished,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = textColor(),
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = LanguageManager.getStrings(context).timeToStartNextSet,
                        fontSize = 14.sp,
                        color = secondaryTextColor(),
                        textAlign = TextAlign.Center
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = { showTimerExpired = false },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(strings.ok, color = accentColor(), fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
            },
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .background(S1)
                .border(1.dp, Bdr, RoundedCornerShape(8.dp))
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
        ) {
            SessionTopBar(
                eyebrow = strings.strengthSession.ifBlank { "STRENGTH SESSION" },
                title = exercise.nume,
                isDark = isDark,
                onBack = onBackClick,
                isFavorite = isFavorite,
                onToggleFavorite = {
                    viewModel.setFavorite(userId, grupaMusculara, exercise.nume, !isFavorite) {
                        isFavorite = !isFavorite
                    }
                },
                trailing = if (remainingSeconds > 0) {
                    {
                        Box(
                            modifier = Modifier
                                .height(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(S1)
                                .border(1.dp, Bdr, RoundedCornerShape(12.dp))
                                .clickable { stopRestTimer() }
                                .padding(horizontal = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                "${remainingSeconds / 60}:${(remainingSeconds % 60).toString().padStart(2, '0')}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = JetBrainsMono,
                                color = EmberLight
                            )
                        }
                    }
                } else null
            )

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(start = 16.dp, top = 0.dp, end = 16.dp, bottom = 12.dp)
            ) {
                item {
                    SessionProgressBlock(
                        index = currentIndex,
                        total = totalExercises,
                        isDark = isDark,
                        label = strings.exercise,
                        modifier = Modifier.padding(horizontal = 0.dp)
                    )
                    Spacer(Modifier.height(16.dp))
                }
                item {
                    SessionHeroCard(
                        exercise = exercise,
                        muscleGroup = grupaMusculara,
                        isDark = isDark,
                        strings = strings
                    )
                    Spacer(Modifier.height(20.dp))
                }
                item {
                    val done = currentSets.count { it.greutateKg > 0 || it.repetari > 0 }
                    SessionSectionHeader(
                        title = strings.sets,
                        isDark = isDark,
                        trailing = "$done/${currentSets.size} ${strings.setLog}"
                    )
                    Spacer(Modifier.height(10.dp))
                }
                item {
                    // Progresie RPE-aware: sugerează greutatea următoarei serii și
                    // explică „de ce +2.5 kg" (sau de ce păstrăm / scădem).
                    val lastFilledSet = currentSets.lastOrNull { it.greutateKg > 0 || it.repetari > 0 }
                    val stallCount = remember(history) {
                        val bestPerSession = history.groupBy { it.exercise.antrenamentId }
                            .entries
                            .sortedByDescending { it.value.first().antrenamentData }
                            .map { (_, sets) -> sets.maxOf { it.exercise.greutateKg } }
                        com.example.kinetic.shared.consecutiveStalls(bestPerSession)
                    }
                    val progression = remember(lastFilledSet, history, stallCount) {
                        val anchor = lastFilledSet
                            ?: history.maxByOrNull { it.antrenamentData }?.exercise?.let {
                                SetEntry(it.greutateKg, it.repetari, it.setType, it.rpe)
                            }
                        anchor?.let { set ->
                            com.example.kinetic.shared.suggestProgression(
                                com.example.kinetic.shared.ProgressionInput(
                                    lastWeightKg = set.greutateKg,
                                    lastReps = set.repetari,
                                    lastRpe = set.rpe,
                                    repMin = prefs.getDefaultRepRangeMin(),
                                    repMax = prefs.getDefaultRepRangeMax(),
                                    consecutiveStalls = stallCount
                                )
                            )
                        }
                    }
                    if (progression != null) {
                        var showWhy by remember { mutableStateOf(false) }
                        val delta = progression.deltaKg
                        val deltaLabel = when {
                            delta > 0.01 -> "+${weightLabel(delta, isLbs)}"
                            delta < -0.01 -> "−${weightLabel(-delta, isLbs)}"
                            else -> ""
                        }
                        val anchorRpe = lastFilledSet?.rpe
                            ?: history.maxByOrNull { it.antrenamentData }?.exercise?.rpe ?: 0
                        val anchorReps = lastFilledSet?.repetari
                            ?: history.maxByOrNull { it.antrenamentData }?.exercise?.repetari ?: 0
                        val why = when (progression.reasonCode) {
                            "top_range_easy" -> if (anchorRpe > 0) {
                                String.format(
                                    strings.whyTopRangeEasy.ifBlank {
                                        "You hit %d reps at RPE %d. We add %.1f kg."
                                    },
                                    anchorReps, anchorRpe, delta
                                )
                            } else {
                                String.format(
                                    strings.whyTopRangeNoRpe.ifBlank { "You hit %d reps. We add %.1f kg." },
                                    anchorReps, delta
                                )
                            }
                            "high_rpe" -> String.format(
                                strings.whyHighRpe.ifBlank {
                                    "RPE %d is close to failure. Keep the weight until it feels easier."
                                },
                                anchorRpe
                            )
                            "add_reps" -> strings.whyAddReps.ifBlank {
                                "You're in range. Add reps at the same weight."
                            }
                            "too_heavy" -> String.format(
                                strings.whyTooHeavy.ifBlank { "Under %d reps at RPE %d. We drop %.1f kg." },
                                anchorReps, anchorRpe, -delta
                            )
                            "stalled" -> String.format(
                                strings.whyStalled.ifBlank { "No progress for %d sessions. Local deload −10%%." },
                                stallCount
                            )
                            "build_reps" -> strings.whyBuildReps.ifBlank {
                                "Close to the lower bound. Build the reps first."
                            }
                            else -> ""
                        }
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 10.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(accentColor().copy(alpha = if (isDark) 0.14f else 0.10f))
                                .padding(horizontal = 12.dp, vertical = 9.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Default.TrendingUp,
                                    contentDescription = null,
                                    tint = accentColor(),
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(
                                        "${strings.suggestedWeight.ifBlank { "Suggested" }}: " +
                                            "${weightLabel(progression.weightKg, isLbs)} × ${progression.targetReps}" +
                                            if (deltaLabel.isNotEmpty()) "  ($deltaLabel)" else "",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Txt
                                    )
                                    Text(
                                        strings.whyThis.ifBlank { "Why?" },
                                        fontSize = 10.sp,
                                        color = Dim,
                                        modifier = Modifier
                                            .padding(top = 2.dp)
                                            .clickable { showWhy = !showWhy }
                                    )
                                }
                                Text(
                                    strings.applySuggestion.ifBlank { "Apply" },
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = accentColor(),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable {
                                            val suggested = progression
                                            val idx = currentSets.indexOfLast {
                                                it.greutateKg <= 0.0 && it.repetari <= 0
                                            }
                                            currentSets = if (idx >= 0) {
                                                currentSets.mapIndexed { i, s ->
                                                    if (i == idx) s.copy(
                                                        greutateKg = suggested.weightKg,
                                                        repetari = suggested.targetReps
                                                    ) else s
                                                }
                                            } else {
                                                currentSets + SetEntry(suggested.weightKg, suggested.targetReps)
                                            }
                                        }
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                            if (showWhy && why.isNotBlank()) {
                                Text(
                                    why,
                                    fontSize = 11.sp,
                                    color = Txt.copy(alpha = 0.85f),
                                    modifier = Modifier.padding(top = 6.dp)
                                )
                            }
                        }
                    }
                }
                item {
                    val hasAnyDraft = currentSets.any { it.greutateKg > 0 || it.repetari > 0 }
                    SessionCard(isDark = isDark) {
                        // Antet tabel
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                strings.sets.uppercase(),
                                fontSize = 10.sp,
                                letterSpacing = 1.4.sp,
                                color = Mut,
                                modifier = Modifier.width(34.dp)
                            )
                            Text(
                                if (isLbs) "LBS" else "KG",
                                fontSize = 10.sp,
                                letterSpacing = 1.4.sp,
                                color = Mut,
                                modifier = Modifier.weight(1f),
                                textAlign = TextAlign.Center
                            )
                            Text(
                                strings.reps.uppercase(),
                                fontSize = 10.sp,
                                letterSpacing = 1.4.sp,
                                color = Mut,
                                modifier = Modifier.weight(0.7f),
                                textAlign = TextAlign.Center
                            )
                            Spacer(Modifier.width(38.dp))
                        }
                        HorizontalDivider(color = Bdr, modifier = Modifier.padding(horizontal = 16.dp))

                        if (!hasAnyDraft && history.isEmpty()) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 22.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = strings.emptySetTitle.ifBlank { "Your first set starts here" },
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Txt,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = strings.emptySetSubtitle.ifBlank { "Log your weight and reps to track your progress." },
                                    fontSize = 12.sp,
                                    color = Mut,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }

                        currentSets.forEachIndexed { index, set ->
                            key(index) {
                                val prevSet = pastPerformance.byIndex[index] ?: pastPerformance.last
                                val prSet = pastPerformance.pr
                                val showPr = prSet != null && (prevSet == null ||
                                    prSet.greutateKg > prevSet.greutateKg ||
                                    (prSet.greutateKg == prevSet.greutateKg && prSet.repetari > prevSet.repetari))
                                SetLogRow(
                                    index = index,
                                    set = set,
                                    isLbs = isLbs,
                                    isDark = isDark,
                                    strings = strings,
                                    isEditing = editingSetIndex == index,
                                    onToggleEdit = { editingSetIndex = if (editingSetIndex == index) -1 else index },
                                    onUpdate = { updated ->
                                        currentSets = currentSets.mapIndexed { i, s -> if (i == index) updated else s }
                                    },
                                    canDelete = currentSets.size > 1,
                                    onDelete = {
                                        currentSets = currentSets.filterIndexed { i, _ -> i != index }
                                        if (currentSets.isEmpty()) currentSets = listOf(SetEntry(0.0, 0))
                                        editingSetIndex = -1
                                    },
                                    onDeletedWithUndo = { removed ->
                                        undoSet = index to removed
                                    },
                                    prevSet = prevSet,
                                    prSet = prSet,
                                    showPr = showPr,
                                    savePulseTick = savePulseTick,
                                    isSavedSet = lastSavedSetIndex == index,
                                    isPrSet = lastPRSetIndex == index
                                )
                            }
                        }

                        Box(modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp)) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .border(1.dp, RedL.copy(alpha = 0.55f), RoundedCornerShape(14.dp))
                                    .clickable {
                                        val prev = currentSets.lastOrNull()
                                        currentSets = currentSets + SetEntry(prev?.greutateKg ?: 0.0, prev?.repetari ?: 0)
                                        editingSetIndex = -1
                                    }
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.Add, null, tint = RedL, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    strings.addSet.ifBlank { "Add Set" },
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = RedL
                                )
                            }
                        }
                        // Buton SET DONE — sub „+ Add Set".
                        Box(modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(46.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(if (currentSets.any { it.greutateKg > 0 || it.repetari > 0 }) RecoveryGreen else RecoveryGreen.copy(alpha = 0.30f))
                                    .clickable(
                                        enabled = currentSets.any { it.greutateKg > 0 || it.repetari > 0 },
                                        onClick = { saveCurrentSets() }
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    strings.setDone.uppercase(),
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 1.sp,
                                    color = Color.White
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                }
                item {
                    RestTimerCard(
                        restSeconds = restSeconds,
                        remainingSeconds = remainingSeconds,
                        isDark = isDark,
                        strings = strings,
                        onStart = { startRestTimer(restSeconds) },
                        onStop = { stopRestTimer() },
                        onEditDuration = { showRestDialog = true }
                    )
                    Spacer(Modifier.height(20.dp))
                }
                item {
                    FormTipsCard(
                        tips = formTipsFor(grupaMusculara),
                        isDark = isDark,
                        strings = strings
                    )
                    Spacer(Modifier.height(20.dp))
                }
                item {
                    SessionLinkCard(
                        title = strings.exerciseHistory.ifBlank { "Exercise history" },
                        description = strings.exerciseHistoryDesc.ifBlank { "Review past sessions and logged sets." },
                        linkLabel = strings.viewHistory.ifBlank { "View history" },
                        isDark = isDark,
                        onClick = { showHistorySheet = true }
                    )
                    Spacer(Modifier.height(10.dp))
                }
                item {
                    SessionLinkCard(
                        title = strings.prAndVolume.ifBlank { "PRs & volume" },
                        description = strings.prsVolumeDesc.ifBlank { "Track personal records and total training volume." },
                        linkLabel = strings.viewRecordsVolume.ifBlank { "View records & volume" },
                        isDark = isDark,
                        onClick = { showStatsSheet = true }
                    )
                }
                item {
                    SessionFooter(
                        text = strings.footerStrength.ifBlank { "Build strength. One set at a time." },
                        isDark = isDark
                    )
                }
            }

            // UNDO pentru ultimul rând șters: îl pune la loc, la aceeași poziție.
            undoSet?.let { (removedIndex, removedSet) ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(S1)
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        "${strings.sets} ${removedIndex + 1}",
                        fontSize = 12.sp,
                        color = Mut,
                        fontFamily = JetBrainsMono
                    )
                    Text(
                        strings.undo,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = RedL,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable {
                                val safeIndex = removedIndex.coerceIn(0, currentSets.size)
                                val safeIdx = safeIndex.coerceIn(0, currentSets.size)
                                currentSets = currentSets.take(safeIdx) + removedSet + currentSets.drop(safeIdx)
                                undoSet = null
                            }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }

            // UNDO pentru un set șters din istoric: îl readaugă în DB și recalculează totalul + PR.
            undoHistorySet?.let { deleted ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(S1)
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        "${strings.exerciseHistory} · ${weightLabel(deleted.set.greutateKg, isLbs)} x ${deleted.set.repetari}",
                        fontSize = 12.sp,
                        color = Mut,
                        fontFamily = JetBrainsMono,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        strings.undo,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = RedL,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable {
                                undoHistorySet = null
                                viewModel.restoreHistorySet(deleted) { refreshExerciseData() }
                            }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }

            // Bară sticky: doar „Next Exercise" — doar în fluxul „today's workout" (onNextExercise != null).
            if (onNextExercise != null) {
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
            } else {
            Spacer(Modifier.height(AppConstants.BOTTOM_NAV_PADDING))
            }

    if (showNotesDialog) {
        NotesHistoryDialog(
            noteText = noteText,
            onNoteChange = { noteText = it },
            history = history,
            isLbs = isLbs,
            strings = strings,
            onDismiss = { showNotesDialog = false }
        )
    }

    if (showRestDialog) {
        RestDurationDialog(
            currentSeconds = restSeconds,
            isDark = isDark,
            strings = strings,
            onDismiss = { showRestDialog = false },
            onConfirm = { seconds ->
                restSeconds = seconds
                prefs.setRestDurationSec(seconds)
                stopRestTimer()
                showRestDialog = false
            }
        )
    }

    if (showHistorySheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showHistorySheet = false },
            sheetState = sheetState,
            containerColor = S1
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 24.dp)
            ) {
                ExerciseHistoryCard(
                    history = history,
                    isLbs = isLbs,
                    isDark = isDark,
                    onEdit = { editingSet = it },
                    onDelete = { set ->
                        viewModel.deleteHistorySet(set) { snapshot ->
                            if (snapshot != null) undoHistorySet = snapshot
                            refreshExerciseData()
                        }
                    }
                )
            }
        }
    }

    if (showStatsSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showStatsSheet = false },
            sheetState = sheetState,
            containerColor = S1
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 24.dp)
            ) {
                ExerciseStatsCard(
                    stats = stats,
                    volumeSummary = volumeSummary,
                    isLbs = isLbs,
                    isDark = isDark,
                    oneRmTrend = oneRmTrend
                )
            }
        }
    }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun SetLogRow(
    index: Int,
    set: SetEntry,
    isLbs: Boolean,
    isDark: Boolean,
    strings: Strings,
    isEditing: Boolean,
    onToggleEdit: () -> Unit,
    onUpdate: (SetEntry) -> Unit,
    canDelete: Boolean,
    onDelete: () -> Unit,
    onDeletedWithUndo: (SetEntry) -> Unit,
    prevSet: ExercitiuEntity?,
    prSet: ExercitiuEntity?,
    showPr: Boolean,
    savePulseTick: Int,
    isSavedSet: Boolean,
    isPrSet: Boolean
) {
    val c = sessionColors(isDark)
    var showSetMenu by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val deleteScale = remember { Animatable(1f) }
    val deleteAlpha = remember { Animatable(1f) }
    val weightDisplay = if (isLbs) set.greutateKg * 2.20462 else set.greutateKg
    val weightStepKg = if (isLbs) 5.0 / 2.20462 else 2.5

    Box {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .graphicsLayer {
                    scaleX = deleteScale.value
                    scaleY = deleteScale.value
                    alpha = deleteAlpha.value
                }
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    "${index + 1}",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = c.muted,
                    fontFamily = JetBrainsMono,
                    modifier = Modifier.width(24.dp),
                    textAlign = TextAlign.Center
                )

                if (isEditing) {
                    Row(
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SetStepper(
                            label = if (isLbs) "LBS" else "KG",
                            value = if (set.greutateKg > 0) displayNumber(weightDisplay) else "",
                            modifier = Modifier.weight(1f),
                            editable = true,
                            onValueChange = { raw ->
                                val parsed = raw.toDoubleOrNull() ?: 0.0
                                val kg = if (isLbs) parsed / 2.20462 else parsed
                                onUpdate(set.copy(greutateKg = (kg * 100).roundToInt() / 100.0))
                            },
                            onMinus = {
                                val next = (set.greutateKg - weightStepKg).coerceAtLeast(0.0)
                                onUpdate(set.copy(greutateKg = (next * 100).roundToInt() / 100.0))
                            },
                            onPlus = {
                                val next = set.greutateKg + weightStepKg
                                onUpdate(set.copy(greutateKg = (next * 100).roundToInt() / 100.0))
                            }
                        )
                        SetStepper(
                            label = strings.reps.uppercase(),
                            value = if (set.repetari > 0) set.repetari.toString() else "",
                            modifier = Modifier.weight(1f),
                            editable = true,
                            onValueChange = { raw ->
                                onUpdate(set.copy(repetari = (raw.toIntOrNull() ?: 0).coerceAtLeast(0)))
                            },
                            onMinus = { onUpdate(set.copy(repetari = (set.repetari - 1).coerceAtLeast(0))) },
                            onPlus = { onUpdate(set.copy(repetari = set.repetari + 1)) }
                        )
                    }
                } else {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .combinedClickable(
                                onClick = onToggleEdit,
                                onLongClick = { showSetMenu = true }
                            )
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            if (set.greutateKg > 0) displayNumber(weightDisplay) else "\u2014",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = JetBrainsMono,
                            color = c.text,
                            modifier = Modifier.weight(1f),
                            textAlign = TextAlign.Center
                        )
                        Text(
                            if (set.repetari > 0) set.repetari.toString() else "\u2014",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = JetBrainsMono,
                            color = c.text,
                            modifier = Modifier.weight(0.7f),
                            textAlign = TextAlign.Center
                        )
                        Icon(
                            Icons.Default.Edit,
                            contentDescription = strings.edit,
                            tint = c.muted.copy(alpha = 0.55f),
                            modifier = Modifier.size(13.dp)
                        )
                    }
                }

                if (canDelete) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isDark) EmberLight.copy(alpha = 0.18f) else DarkRed.copy(alpha = 0.12f))
                            .border(
                                1.dp,
                                if (isDark) EmberLight.copy(alpha = 0.5f) else DarkRed.copy(alpha = 0.35f),
                                RoundedCornerShape(10.dp)
                            )
                            .clickable {
                                if (deleteAlpha.value > 0.5f) {
                                    scope.launch {
                                        kotlinx.coroutines.coroutineScope {
                                            launch { deleteScale.animateTo(0.55f, tween(220, easing = FastOutSlowInEasing)) }
                                            launch { deleteAlpha.animateTo(0f, tween(220, easing = FastOutSlowInEasing)) }
                                        }
                                        onDeletedWithUndo(set)
                                        onDelete()
                                    }
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.Close,
                            contentDescription = null,
                            tint = if (isDark) EmberLight else DarkRed,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.padding(start = 34.dp, top = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (set.setType != SetTypes.WORKING || set.rpe > 0) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(Ember.copy(alpha = 0.14f))
                            .padding(horizontal = 5.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            setTypeLabel(set.setType, strings).uppercase().take(6),
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold,
                            color = c.accentText,
                            maxLines = 1
                        )
                        if (set.rpe > 0) {
                            Text(
                                " ${strings.rpeLabel}${set.rpe}",
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold,
                                color = c.accentText,
                                maxLines = 1
                            )
                        }
                    }
                    Spacer(Modifier.width(8.dp))
                }
                if (prevSet != null) {
                    Text(
                        "${strings.lastTime} ${setRefLabel(prevSet, isLbs)}",
                        fontSize = 11.sp,
                        color = c.muted,
                        maxLines = 1
                    )
                }
                if (prevSet != null && showPr && prSet != null) {
                    Text("  ·  ", fontSize = 11.sp, color = c.muted.copy(alpha = 0.6f))
                }
                if (showPr && prSet != null) {
                    Icon(
                        painterResource(R.drawable.trophy_star),
                        contentDescription = null,
                        modifier = Modifier.size(10.dp)
                    )
                    Spacer(Modifier.width(3.dp))
                    Text(
                        "PR ${setRefLabel(prSet, isLbs)}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = RecoveryYellow,
                        maxLines = 1
                    )
                }
            }
        }

        if (isSavedSet && savePulseTick > 0) {
            ConfettiBurst(
                trigger = savePulseTick,
                isDark = isDark,
                isPR = isPrSet,
                modifier = Modifier.matchParentSize()
            )
        }

        DropdownMenu(
            expanded = showSetMenu,
            onDismissRequest = { showSetMenu = false },
            containerColor = c.card
        ) {
            SetTypes.ALL.forEach { type ->
                DropdownMenuItem(
                    text = { Text(setTypeLabel(type, strings), fontSize = 13.sp, color = c.text) },
                    trailingIcon = if (set.setType == type) {
                        { Icon(Icons.Default.Check, null, tint = c.accentText, modifier = Modifier.size(16.dp)) }
                    } else null,
                    onClick = {
                        onUpdate(set.copy(setType = type))
                        showSetMenu = false
                    }
                )
            }
            HorizontalDivider(color = c.border)
            listOf(0, 6, 7, 8, 9, 10).forEach { value ->
                DropdownMenuItem(
                    text = {
                        Text(
                            if (value == 0) "${strings.rpeLabel} \u2014"
                            else "${strings.rpeLabel} $value",
                            fontSize = 13.sp,
                            fontWeight = if (set.rpe == value) FontWeight.Bold else FontWeight.Normal,
                            color = if (set.rpe == value) c.accentText else c.text
                        )
                    },
                    onClick = {
                        onUpdate(set.copy(rpe = value))
                        showSetMenu = false
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ExerciseBottomBar(
    setSummary: String,
    livePr: Boolean,
    canSave: Boolean,
    restSeconds: Int,
    remainingSeconds: Int,
    isDark: Boolean,
    strings: Strings,
    onSetDone: () -> Unit,
    onPreset: (Int) -> Unit,
    onResetTimer: () -> Unit,
    onToggleTimer: () -> Unit,
    onOpenNotes: () -> Unit
) {
    val Bg = if (isDark) DarkBackground else LightBackground
    val S1 = if (isDark) DarkCard else Color.White
    // DimTextLight e aproape transparent pe fundal deschis — etichetele barei trebuie citibile.
    val Dim = if (isDark) DimTextDark else LightTextSecondary
    val Bdr = if (isDark) Color.White.copy(alpha = 0.10f) else Color.Black.copy(alpha = 0.08f)
    val running = remainingSeconds > 0
    val progress = if (restSeconds > 0) remainingSeconds.toFloat() / restSeconds else 0f
    val shown = if (running) remainingSeconds else restSeconds
    val timeText = "${shown / 60}:${(shown % 60).toString().padStart(2, '0')}"

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Bg)
            // Bara de navigație a aplicației e desenată peste conținut — lăsăm locul ei sub butoane.
            .padding(bottom = AppConstants.BOTTOM_NAV_PADDING)
    ) {
        HorizontalDivider(color = Bdr)
        // Presetele de pauză nu mai au rând propriu: stau într-un meniu care apare
        // la apăsare lungă pe butonul de pauză. Tap simplu rămâne start/stop.
        var showPresets by remember { mutableStateOf(false) }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 5.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Acțiunea principală: închide setul curent.
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (canSave) RecoveryGreen else RecoveryGreen.copy(alpha = 0.30f))
                    .border(
                        width = if (livePr) 2.dp else 0.dp,
                        color = if (livePr) GoldPR else Color.Transparent,
                        shape = RoundedCornerShape(14.dp)
                    )
                    .clickable(enabled = canSave, onClick = onSetDone),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (livePr) {
                            Spacer(Modifier.width(4.dp))
                            Icon(
                                painterResource(R.drawable.trophy_star),
                                contentDescription = null,
                                modifier = Modifier.size(11.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                        }
                        Text(
                            strings.setDone.uppercase(),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.sp,
                            color = Color.White
                        )
                    }
                    if (setSummary.isNotBlank()) {
                        Text(
                            setSummary,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Medium,
                            fontFamily = JetBrainsMono,
                            color = if (livePr) GoldPR else Color.White.copy(alpha = 0.88f)
                        )
                    }
                }
            }
            // Pauză: inel + timp (adică și presetul activ). Tap = start/stop, apăsare lungă = presete.
            Box {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(S1)
                    .border(1.dp, Bdr, RoundedCornerShape(14.dp))
                    .combinedClickable(onClick = onToggleTimer, onLongClick = { showPresets = true }),
                contentAlignment = Alignment.Center
            ) {
                Canvas(Modifier.fillMaxSize().padding(5.dp)) {
                    val stroke = 2.5.dp.toPx()
                    val inset = stroke / 2f
                    drawArc(
                        color = TrackSubtle,
                        startAngle = -90f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = Offset(inset, inset),
                        size = Size(size.width - stroke, size.height - stroke),
                        style = Stroke(stroke, cap = StrokeCap.Round)
                    )
                    if (progress > 0f) {
                        drawArc(
                            color = Ember,
                            startAngle = -90f,
                            sweepAngle = 360f * progress.coerceIn(0f, 1f),
                            useCenter = false,
                            topLeft = Offset(inset, inset),
                            size = Size(size.width - stroke, size.height - stroke),
                            style = Stroke(stroke, cap = StrokeCap.Round)
                        )
                    }
                }
                Text(
                    timeText,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = JetBrainsMono,
                    color = if (running) EmberLight else Dim
                )
            }
            DropdownMenu(
                expanded = showPresets,
                onDismissRequest = { showPresets = false },
                containerColor = S1
            ) {
                listOf(60, 90, 120, 180).forEach { sec ->
                    val selected = sec == restSeconds
                    DropdownMenuItem(
                        text = {
                            Text(
                                "${sec / 60}:${(sec % 60).toString().padStart(2, '0')}",
                                fontFamily = JetBrainsMono,
                                fontSize = 13.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                color = if (selected) EmberLight else textColor()
                            )
                        },
                        trailingIcon = if (selected) {
                            { Icon(Icons.Default.Check, null, tint = EmberLight, modifier = Modifier.size(16.dp)) }
                        } else null,
                        onClick = {
                            onPreset(sec)
                            showPresets = false
                        }
                    )
                }
                if (running) {
                    HorizontalDivider(color = Bdr)
                    DropdownMenuItem(
                        text = { Text(strings.reset, fontSize = 13.sp, color = Dim) },
                        leadingIcon = { Icon(Icons.Default.Replay, null, tint = Dim, modifier = Modifier.size(16.dp)) },
                        onClick = {
                            onResetTimer()
                            showPresets = false
                        }
                    )
                }
            }
            }
            // Notiță + istoric rapid.
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(S1)
                    .border(1.dp, Bdr, RoundedCornerShape(14.dp))
                    .clickable(onClick = onOpenNotes),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.Edit, null, tint = Dim, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.height(1.dp))
                    Text(
                        strings.notes,
                        fontSize = 7.sp,
                        color = Dim,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun NotesHistoryDialog(
    noteText: String,
    onNoteChange: (String) -> Unit,
    history: List<ExerciseWithDate>,
    isLbs: Boolean,
    strings: Strings,
    onDismiss: () -> Unit
) {
    val dateFmt = remember { SimpleDateFormat("dd MMM", Locale.getDefault()) }
    val visible = remember(history) { history.sortedByDescending { it.antrenamentData }.take(5) }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = if (isSystemInDarkTheme()) DarkCard else Color.White,
        titleContentColor = textColor(),
        textContentColor = secondaryTextColor(),
        title = { Text(strings.exerciseNotes) },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = noteText,
                    onValueChange = onNoteChange,
                    label = { Text(strings.notes) },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2,
                    shape = RoundedCornerShape(12.dp)
                )
                Text(
                    strings.exerciseHistory,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = secondaryTextColor(),
                    letterSpacing = 0.5.sp
                )
                if (visible.isEmpty()) {
                    Text(strings.noSavedSetsYet, fontSize = 12.sp, color = secondaryTextColor())
                } else {
                    visible.forEach { entry ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                setRefLabel(entry.exercise, isLbs),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = JetBrainsMono,
                                color = textColor(),
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                dateFmt.format(java.util.Date(entry.antrenamentData)),
                                fontSize = 11.sp,
                                color = secondaryTextColor()
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(strings.ok, color = accentColor(), fontWeight = FontWeight.Bold)
            }
        }
    )
}

/** Eticheta localizată a tipului de serie ("working"/"drop"/...). */
private fun setTypeLabel(type: String, strings: Strings): String = when (type) {
    SetTypes.WARMUP -> strings.setTypeWarmup
    SetTypes.DROP -> strings.setTypeDrop
    SetTypes.AMRAP -> strings.setTypeAmrap
    SetTypes.PAUSED -> strings.setTypePaused
    SetTypes.TEMPO -> strings.setTypeTempo
    else -> strings.setTypeWorking
}

/** 82.5 -> "82.5", 80.0 -> "80" */
private fun displayNumber(value: Double): String =
    if (value == value.toLong().toDouble()) value.toLong().toString()
    else String.format(Locale.ROOT, "%.1f", value)

/** Referință compactă pentru o serie din istoric: "60×8". */
private fun setRefLabel(set: ExercitiuEntity, isLbs: Boolean): String {
    val weight = if (isLbs) set.greutateKg * 2.20462 else set.greutateKg
    return "${displayNumber(weight)}×${set.repetari}"
}

/** Aceeași referință pentru setul curent (încă nesalvat), afișată în bara de jos. */
private fun setRefLabel(set: SetEntry, isLbs: Boolean): String {
    val weight = if (isLbs) set.greutateKg * 2.20462 else set.greutateKg
    return "${displayNumber(weight)}×${set.repetari}"
}

/** Ultima serie din altă zi per poziție de set + ultima serie și PR-ul exercițiului. */
private data class PastPerformance(
    val byIndex: Map<Int, ExercitiuEntity>,
    val last: ExercitiuEntity?,
    val pr: ExercitiuEntity?
)

@Composable
private fun SetStepper(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    editable: Boolean = false,
    onValueChange: ((String) -> Unit)? = null,
    onMinus: () -> Unit,
    onPlus: () -> Unit
) {
    val S2 = if (isSystemInDarkTheme()) DarkCard else SurfaceMutedLight
    val Dim = secondaryTextColor()
    Column(modifier = modifier) {
        Text(
            label,
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            color = Dim,
            letterSpacing = 0.8.sp,
            maxLines = 1
        )
        Spacer(Modifier.height(3.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(9.dp))
                .background(S2),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onMinus),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Remove, null, tint = Dim, modifier = Modifier.size(13.dp))
            }
            if (editable && onValueChange != null) {
                var text by remember { mutableStateOf(value) }
                // Stepperele schimbă valoarea din afară; sincronizăm doar când diferă
                // numeric, ca un punct zecimal în curs de tastare să nu fie șters.
                LaunchedEffect(value) {
                    val external = value.toDoubleOrNull() ?: 0.0
                    val local = text.toDoubleOrNull() ?: 0.0
                    if (external != local) text = value
                }
                BasicTextField(
                    value = text,
                    onValueChange = { raw ->
                        val cleaned = raw.replace(',', '.').filter { it.isDigit() || it == '.' }
                        text = cleaned
                        onValueChange(cleaned)
                    },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    textStyle = TextStyle(
                        textAlign = TextAlign.Center,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = JetBrainsMono,
                        color = textColor()
                    ),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    decorationBox = { inner ->
                        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                            if (text.isEmpty()) {
                                Text(
                                    "0",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = JetBrainsMono,
                                    color = secondaryTextColor().copy(alpha = 0.45f)
                                )
                            }
                            inner()
                        }
                    }
                )
            } else {
                Text(
                    value,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = JetBrainsMono,
                    color = textColor(),
                    maxLines = 1
                )
            }
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onPlus),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Add, null, tint = Dim, modifier = Modifier.size(13.dp))
            }
        }
    }
}

private fun vibratePhone(context: android.content.Context) {
    try {
        @Suppress("DEPRECATION")
        val vibrator = context.getSystemService(android.content.Context.VIBRATOR_SERVICE) as? android.os.Vibrator
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            vibrator?.vibrate(android.os.VibrationEffect.createOneShot(500, android.os.VibrationEffect.DEFAULT_AMPLITUDE))
        } else {
            @Suppress("DEPRECATION")
            vibrator?.vibrate(500)
        }
    } catch (_: Exception) {}
}

// ============================================
// Componenta: Statistici + PR-uri
// ============================================
@Composable
fun ExerciseStatsCard(stats: ExerciseStats, volumeSummary: VolumeSummary, isLbs: Boolean = false, isDark: Boolean = false, oneRmTrend: List<Pair<Long, Double>> = emptyList()) {
    val strings = LanguageManager.getStrings(LocalContext.current)
    val cardBg = if (isDark) DarkCard else Color.White
    val cardBorder = if (isDark) Color.White.copy(alpha = 0.10f) else Color.Black.copy(alpha = 0.08f)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(cardBg)
            .border(1.dp, cardBorder, RoundedCornerShape(22.dp))
            .padding(22.dp)
    ) {
        Text(strings.prAndVolume, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = secondaryTextColor(), letterSpacing = 0.5.sp)
        Spacer(modifier = Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StatPill(strings.maxWeight, weightLabel(stats.maxGreutate, isLbs), Modifier.weight(1f), isDark)
            StatPill(strings.maxReps, "${stats.maxRepetari}", Modifier.weight(1f), isDark)
            StatPill(strings.maxSet, weightLabel(stats.maxVolumSet, isLbs), Modifier.weight(1f), isDark)
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StatPill(strings.today, weightLabel(volumeSummary.azi, isLbs), Modifier.weight(1f), isDark)
            StatPill(strings.thisWeek, weightLabel(volumeSummary.saptamana, isLbs), Modifier.weight(1f), isDark)
            StatPill(strings.thisMonth, weightLabel(volumeSummary.luna, isLbs), Modifier.weight(1f), isDark)
        }

        val trendPoints = oneRmTrend.filter { it.second > 0 }
        if (trendPoints.isNotEmpty()) {
            Spacer(modifier = Modifier.height(14.dp))
            val best1rm = trendPoints.maxOf { it.second }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(strings.estimatedOneRm, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = secondaryTextColor(), letterSpacing = 0.5.sp)
                Spacer(modifier = Modifier.weight(1f))
                Text(
                    weightLabel(best1rm, isLbs),
                    color = textColor(), fontWeight = FontWeight.Bold, fontSize = 14.sp, fontFamily = JetBrainsMono
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            val max1rm = trendPoints.maxOf { it.second }
            Row(
                modifier = Modifier.fillMaxWidth().height(36.dp),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                trendPoints.takeLast(12).forEach { (_, v) ->
                    val frac = if (max1rm > 0) (v / max1rm).toFloat().coerceIn(0.08f, 1f) else 0.08f
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(frac)
                            .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                            .background(accentColor().copy(alpha = 0.55f))
                    )
                }
            }
        }
    }
}

@Composable
fun StatPill(label: String, value: String, modifier: Modifier = Modifier, isDark: Boolean = false) {
    val pillBg = if (isDark) DarkCard else SurfaceMutedLight
    val pillBorder = if (isDark) Color.White.copy(alpha = 0.08f) else Color.Black.copy(alpha = 0.06f)
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(pillBg)
            .border(1.dp, pillBorder, RoundedCornerShape(12.dp))
            .padding(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(label, color = secondaryTextColor(), fontSize = 12.sp, fontWeight = FontWeight.Medium)
        Text(value, color = textColor(), fontWeight = FontWeight.Bold, fontSize = 13.sp, fontFamily = JetBrainsMono)
    }
}

// ============================================
// Componenta: Timer Pauza
// ============================================
@Composable
fun ExerciseHistoryCard(
    history: List<ExerciseWithDate>,
    isLbs: Boolean = false,
    isDark: Boolean = false,
    onEdit: (ExercitiuEntity) -> Unit,
    onDelete: (ExercitiuEntity) -> Unit
) {
    val strings = LanguageManager.getStrings(LocalContext.current)
    // Iconițele DarkRed (#6D0122) sunt invizibile pe fundalul închis → roșu deschis în dark mode
    val cardBg = if (isDark) DarkCard else Color.White
    val cardBorder = if (isDark) Color.White.copy(alpha = 0.10f) else Color.Black.copy(alpha = 0.08f)
    val deleteTint = if (isDark) EmberLight else DarkRed
    // Filtru interval: null = tot, altfel ultimele N zile. Sortare descrescătoare după dată.
    var rangeDays by remember { mutableIntStateOf(0) }
    // Cardul pornește colapsat (ultimele serii), se extinde la tap pe antet.
    var expanded by remember { mutableStateOf(false) }
    val collapsedCount = 3
    val now = System.currentTimeMillis()
    val dayMs = 24L * 60 * 60 * 1000
    val visible = remember(history, rangeDays, now) {
        history
            .filter { rangeDays <= 0 || it.antrenamentData >= now - rangeDays * dayMs }
            .sortedByDescending { it.antrenamentData }
    }
    val dateFmt = remember { SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault()) }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(cardBg)
            .border(1.dp, cardBorder, RoundedCornerShape(22.dp))
            .padding(22.dp)
    ) {
        // Antet apăsabil: colapsează / extinde istoricul.
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .clickable { expanded = !expanded }
                .padding(vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(strings.exerciseHistory, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = secondaryTextColor(), letterSpacing = 0.5.sp)
            Spacer(Modifier.weight(1f))
            if (!expanded && visible.size > collapsedCount) {
                Text(
                    "+${visible.size - collapsedCount}",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = secondaryTextColor()
                )
                Spacer(Modifier.width(4.dp))
            }
            Icon(
                if (expanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                contentDescription = null,
                tint = secondaryTextColor(),
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        // Filtrele de interval apar doar când istoricul e extins.
        if (expanded) {
        // Chips filtru interval
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            val options = listOf(
                0 to strings.historyAll.ifBlank { "Toate" },
                7 to strings.historyLast7.ifBlank { "7 zile" },
                30 to strings.historyLast30.ifBlank { "30 zile" },
                90 to strings.historyLast90.ifBlank { "90 zile" }
            )
            options.forEach { (days, label) ->
                val sel = rangeDays == days
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(if (sel) accentColor().copy(alpha = 0.15f) else Color.Transparent)
                        .border(1.dp, if (sel) accentColor() else secondaryTextColor().copy(alpha = 0.3f), RoundedCornerShape(50))
                        .clickable { rangeDays = days }
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(label, fontSize = 12.sp, fontWeight = if (sel) FontWeight.Bold else FontWeight.Normal, color = if (sel) accentColor() else secondaryTextColor())
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        }
        if (visible.isEmpty()) {
            Text(strings.noSavedSetsYet, color = secondaryTextColor(), fontSize = 13.sp)
        } else {
            (if (expanded) visible.take(20) else visible.take(collapsedCount)).forEach { item ->
                val set = item.exercise
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "${weightLabel(set.greutateKg, isLbs)} x ${set.repetari} reps",
                            color = textColor(),
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            "Set ${set.setIndex + 1} · ${dateFmt.format(java.util.Date(item.antrenamentData))}",
                            color = secondaryTextColor(),
                            fontSize = 12.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (set.notes.isNotBlank()) {
                            Text(set.notes, color = secondaryTextColor(), fontSize = 12.sp)
                        }
                    }
                    IconButton(onClick = { onEdit(set) }) {
                        Icon(Icons.Default.Edit, contentDescription = strings.edit, tint = accentColor())
                    }
                    IconButton(onClick = { onDelete(set) }) {
                        Icon(Icons.Default.Delete, contentDescription = strings.delete, tint = deleteTint)
                    }
                }
                HorizontalDivider(color = if (isDark) Color.White.copy(alpha = 0.05f) else dividerColor().copy(alpha = 0.5f))
            }
        }
    }
}

@Composable
fun EditSetDialog(
    set: ExercitiuEntity,
    isLbs: Boolean = false,
    onDismiss: () -> Unit,
    onSave: (ExercitiuEntity) -> Unit
) {
    val strings = LanguageManager.getStrings(LocalContext.current)
    val displayWeight = convertWeight(set.greutateKg, isLbs)
    var kgText by remember(set.id) { mutableStateOf(String.format(java.util.Locale.ROOT, "%.1f", displayWeight)) }
    var repsText by remember(set.id) { mutableStateOf(set.repetari.toString()) }
    var noteText by remember(set.id) { mutableStateOf(set.notes) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = if (isSystemInDarkTheme()) DarkCard else Color.White,
        titleContentColor = textColor(),
        textContentColor = secondaryTextColor(),
        title = { Text(strings.editSet) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = kgText,
                    onValueChange = { kgText = it.filter { char -> char.isDigit() || char == '.' } },
                    label = { Text(if (isLbs) "lbs" else "kg") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true
                )
                OutlinedTextField(
                    value = repsText,
                    onValueChange = { repsText = it.filter { char -> char.isDigit() } },
                    label = { Text(strings.reps) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
                OutlinedTextField(
                    value = noteText,
                    onValueChange = { noteText = it },
                    label = { Text(strings.notes) },
                    minLines = 2
                )
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val displayVal = kgText.toDoubleOrNull() ?: (if (isLbs) set.greutateKg * 2.20462 else set.greutateKg)
                val kgVal = if (isLbs) displayVal / 2.20462 else displayVal
                onSave(
                    set.copy(
                        greutateKg = kgVal,
                        repetari = repsText.toIntOrNull() ?: set.repetari,
                        notes = noteText,
                        // createdAt se păstrează (copy), updatedAt marchează editarea
                        updatedAt = System.currentTimeMillis()
                    )
                )
            }) {
                Text(strings.saveNotes, color = accentColor())
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(strings.cancel, color = secondaryTextColor())
            }
        }
    )
}

@Composable
fun DailyActivityCard(
    strings: Strings,
    isDark: Boolean,
    cardBg: Color,
    textPrimary: Color,
    textSecondary: Color,
    accent: Color,
    iconBg: Color,
    todayDistanceKm: Double,
    todayDurationMs: Long,
    todayCalories: Double,
    stepsEstimate: Int,
    stepGoal: Int = 7000,
    activeTimeGoalMin: Int = 90,
    calorieGoal: Int = 500,
    onSetStepGoal: ((Int) -> Unit)? = null
) {
    val activeMinutes = todayDurationMs / 60000
    var showSetGoalDialog by remember { mutableStateOf(false) }
    var goalInput by remember { mutableStateOf("") }
    var currentStepGoal by remember { mutableIntStateOf(stepGoal) }

    if (showSetGoalDialog) {
        androidx.compose.ui.window.Dialog(onDismissRequest = { showSetGoalDialog = false }) {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = DarkCard,
                tonalElevation = 6.dp
            ) {
                Column(modifier = Modifier.padding(24.dp)) {
                    Text(
                        strings.setStepGoal,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextWarmWhiteSoft
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(
                        strings.enterDailyStepGoal,
                        color = TextGrayLight,
                        fontSize = 14.sp,
                        lineHeight = 20.sp
                    )
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(
                        value = goalInput,
                        onValueChange = { goalInput = it.filter { c -> c.isDigit() } },
                        placeholder = { Text("e.g. 7000", color = textSecondary.copy(alpha = 0.5f), fontFamily = JetBrainsMono) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = accent,
                            unfocusedBorderColor = textSecondary.copy(alpha = 0.3f),
                            cursorColor = accent,
                            focusedTextColor = textPrimary,
                            unfocusedTextColor = textPrimary
                        ),
                        shape = RoundedCornerShape(10.dp)
                    )
                    Spacer(Modifier.height(24.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(onClick = { showSetGoalDialog = false }) {
                            Text(strings.cancel, color = accent)
                        }
                        Spacer(Modifier.width(8.dp))
                        Button(
                            onClick = {
                                val goal = goalInput.toIntOrNull() ?: 0
                                if (goal > 0) {
                                    currentStepGoal = goal
                                    onSetStepGoal?.invoke(goal)
                                    showSetGoalDialog = false
                                }
                            },
                            modifier = Modifier.background(PearlButtonGradient, RoundedCornerShape(10.dp)),
                            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent, contentColor = PearlButtonTextColor),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(strings.save, color = PearlButtonTextColor, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }
    }

    // Monocrom: un accent pentru seria principală, două trepte de neutru pentru rest.
    // Ordinea se citește din poziția inelului (exterior → interior), nu din nuanță.
    val ink = Kinetic.colors(isDark).t1
    val calColor = ink.copy(alpha = 0.30f)
    // Timpul activ are culoarea semantică „live" din tokens (verde), statică.
    val timeColor = com.example.kinetic.ui.theme.Kinetic.colors(isDark).live
    val stepsColor = Kinetic.colors(isDark).accent

    val calProgress by animateFloatAsState(
        targetValue = (todayCalories.toFloat() / calorieGoal.coerceAtLeast(1)).coerceIn(0f, 1f),
        animationSpec = tween(1200),
        label = "calProgress"
    )
    val timeProgress by animateFloatAsState(
        targetValue = (activeMinutes.toFloat() / activeTimeGoalMin.coerceAtLeast(1)).coerceIn(0f, 1f),
        animationSpec = tween(1200),
        label = "timeProgress"
    )
    val stepsProgress by animateFloatAsState(
        targetValue = (stepsEstimate.toFloat() / currentStepGoal.coerceAtLeast(1)).coerceIn(0f, 1f),
        animationSpec = tween(1200),
        label = "stepsProgress"
    )

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = cardBg),
        border = BorderStroke(1.dp, if (isDark) BorderFaintDark else BorderFaintLight)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // ── Inele concentrice (stânga) — fără text în mijloc ──
            Box(
                modifier = Modifier.size(128.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val centerX = size.width / 2
                    val centerY = size.height / 2
                    val strokeWidth = 12.dp.toPx()
                    val outerRadius = size.minDimension / 2 - strokeWidth / 2 - 3.dp.toPx()

                    fun ring(color: Color, radius: Float, progress: Float) {
                        val topLeft = Offset(centerX - radius, centerY - radius)
                        val ringSize = Size(radius * 2, radius * 2)
                        drawArc(
                            color = color.copy(alpha = 0.15f),
                            startAngle = 135f,
                            sweepAngle = 270f,
                            useCenter = false,
                            topLeft = topLeft,
                            size = ringSize,
                            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                        )
                        drawArc(
                            color = color,
                            startAngle = 135f,
                            sweepAngle = 270f * progress,
                            useCenter = false,
                            topLeft = topLeft,
                            size = ringSize,
                            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                        )
                    }

                    // Exterior: pași (roșu, mare) · mijloc: timp activ (verde) · interior: calorii (albastru, mic)
                    ring(stepsColor, outerRadius, stepsProgress)
                    ring(timeColor, outerRadius - strokeWidth - 6.dp.toPx(), timeProgress)
                    ring(calColor, outerRadius - 2 * (strokeWidth + 6.dp.toPx()), calProgress)
                }
            }

            Spacer(Modifier.width(20.dp))

            // ── Rânduri metrici (dreapta), ca în widget ──
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                DailyMetricRow(
                    color = stepsColor,
                    label = strings.stepsLabel.uppercase(),
                    valueText = String.format(Locale.US, "%,d", stepsEstimate),
                    goalText = "/ ${formatStepGoalShort(currentStepGoal)}",
                    textPrimary = textPrimary,
                    textSecondary = textSecondary,
                    goalLabel = strings.plusGoal,
                    onSetGoal = onSetStepGoal?.let { { showSetGoalDialog = true } }
                )
                DailyMetricRow(
                    color = timeColor,
                    label = strings.activeTimeLabel.uppercase(),
                    valueText = "$activeMinutes",
                    unit = "min",
                    goalText = "/ $activeTimeGoalMin",
                    textPrimary = textPrimary,
                    textSecondary = textSecondary
                )
                DailyMetricRow(
                    color = calColor,
                    label = strings.caloriesLabel.uppercase(),
                    valueText = todayCalories.toInt().toString(),
                    goalText = "/ $calorieGoal",
                    textPrimary = textPrimary,
                    textSecondary = textSecondary
                )
            }
        }
    }
}

@Composable
private fun DailyMetricRow(
    color: Color,
    label: String,
    valueText: String,
    goalText: String,
    textPrimary: Color,
    textSecondary: Color,
    unit: String? = null,
    goalLabel: String = "+ Goal",
    onSetGoal: (() -> Unit)? = null
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        // Punct static, în culoarea seriei — fără puls „live".
        Box(
            modifier = Modifier
                .size(9.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(Modifier.width(11.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                fontSize = 12.sp,
                letterSpacing = 1.2.sp,
                fontWeight = FontWeight.SemiBold,
                color = textSecondary
            )
            Spacer(Modifier.height(2.dp))
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = valueText,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Black,
                    color = textPrimary,
                    fontFamily = JetBrainsMono,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                if (unit != null) {
                    Spacer(Modifier.width(3.dp))
                    Text(
                        text = unit,
                        fontSize = 12.sp,
                        color = textSecondary,
                        modifier = Modifier.padding(bottom = 2.dp)
                    )
                }
                Text(
                    text = goalText,
                    fontSize = 12.sp,
                    color = textSecondary,
                    fontFamily = JetBrainsMono,
                    modifier = Modifier.padding(start = 3.dp, bottom = 1.dp)
                )
                if (onSetGoal != null) {
                    Spacer(Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(color.copy(alpha = 0.12f))
                            .border(1.dp, color.copy(alpha = 0.6f), RoundedCornerShape(8.dp))
                            .clickable { onSetGoal() }
                            .padding(horizontal = 8.dp, vertical = 2.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(goalLabel, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = color)
                    }
                }
            }
        }
    }
}

private fun formatStepGoalShort(goal: Int): String = when {
    goal >= 1000 && goal % 1000 == 0 -> "${goal / 1000}K"
    goal >= 1000 -> String.format(Locale.US, "%.1fK", goal / 1000.0)
    else -> goal.toString()
}

// ============================================
// Page Title with border
// ============================================
@Composable
fun PageTitle(title: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .border(2.dp, Color.Red, RoundedCornerShape(8.dp))
                .padding(horizontal = 32.dp, vertical = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = title.uppercase(),
                color = Color.Red,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 4.sp
            )
        }
    }
}

// ============================================
// StatItem (folosit de ExerciseInputScreen)
// ============================================

@Composable
private fun StatItem(label: String, value: String, unit: String, accent: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            fontSize = 22.sp,
            fontWeight = FontWeight.ExtraBold,
            fontFamily = JetBrainsMono,
            color = accent
        )
        if (unit.isNotBlank()) {
            Text(text = unit.uppercase(), fontSize = 12.sp, fontFamily = JetBrainsMono, letterSpacing = 1.sp, color = secondaryTextColor())
        }
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label.uppercase(),
            fontSize = 12.sp,
            fontFamily = JetBrainsMono,
            fontWeight = FontWeight.Medium,
            letterSpacing = 1.sp,
            color = secondaryTextColor()
        )
    }
}

