@file:Suppress("InlinedApi")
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
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.clickable
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.runtime.saveable.rememberSaveable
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
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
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
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import coil.compose.AsyncImage
import com.example.kinetic.ui.components.AppGlassCard
import com.example.kinetic.ui.components.GradientNextExerciseButton
import com.example.kinetic.ui.components.GlassCard
import com.example.kinetic.ui.components.KineticAppBar
import com.example.kinetic.ui.components.InPageTopActions
import com.example.kinetic.ui.components.MicroLabel
import com.example.kinetic.ui.components.KineticHeaderController
import com.example.kinetic.ui.components.LocalKineticHeader
import com.example.kinetic.ui.components.LiveDot
import com.example.kinetic.ui.components.GlassBottomNavBar
import com.example.kinetic.ui.components.GlassNavBottomMargin
import com.example.kinetic.ui.components.GlassNavTab
import com.example.kinetic.ui.components.TabKeepAliveHost
import com.example.kinetic.ui.theme.*
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Locale
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.runtime.mutableLongStateOf
import androidx.glance.appwidget.updateAll

// True once the navbar/WORKOUT entrance animation has played this app session,
// so it does not replay on recomposition or reloadToken refreshes.
private var navbarEntranceAnimationPlayed = false

// Forțează animațiile Compose să ruleze la viteză normală indiferent de setarea de
// sistem („Elimină animațiile" / animator_duration_scale=0). Compose citește
// MotionDurationScale din contextul coroutine al fiecărei animații; furnizând propriul
// nostru element cu scaleFactor=1f (withContext îl înlocuiește pe cel al framework-ului,
// care oglindește setarea de sistem), animațiile se văd mereu, indiferent de setare.
private object FullSpeedMotion : androidx.compose.ui.MotionDurationScale {
    override val scaleFactor: Float get() = 1f
}

// Istoric navigare pentru back real (pagina anterioara, nu home).
// Oglindește destinațiile flag-based (showXxx) + cele pe currentPage.
enum class NavTarget {
    HOME,
    TEMPLATES,
    CALENDAR,
    CALENDAR_DETAIL,
    BIOMETRIC_INPUT,
    BIOMETRIC_CHARTS,
    FOOD_JOURNAL,
    BARCODE_SCANNER,
    ADD_FOOD,
    PHOTO_SCAN,
    AI_TRAINER,
    FRIENDS,
    LEADERBOARD,
    STRENGTH_TOOLS,
    TOOLS,
    MESSAGES,
    WORKOUT_PLANS,
    WORKOUT_ANALYTICS,
    SAVED_EXERCISES,
    WEIGHT_GOAL,
    BODY_FAT_CALCULATOR,
    GPS_CARDIO,
    REST_DAYS,
    STATS,
    TODAY_WORKOUT
}

class MainActivity : ComponentActivity() {
    // Set when the GPS tracking notification is tapped so the app reopens on the Cardio screen.
    var openGpsCardioRequest by mutableStateOf(false)
    // Set when the water widget is tapped so the app reopens on the Water tab.
    var openWaterTabRequest by mutableStateOf(false)
    // Set when notification deep links are tapped.
    var openTodayWorkoutRequest by mutableStateOf(false)
    var openStatsRequest by mutableStateOf(false)
    var openDashboardRequest by mutableStateOf(false)
    var openFriendChatRequest by mutableStateOf<String?>(null)

    companion object {
        // Hintul de la bucla AI Trainer se afișează o dată per pornire de proces,
        // nu rejudecă la rotiri/recreări de activitate în aceeași sesiune.
        var aiBubbleHintShownThisSession = false
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        // Tema reala peste Launcher (transparent/fara preview): inainte de super.onCreate.
        setTheme(R.style.Theme_Kinetic)
        // Splash-ul (WelcomeScreen) ține ecranul până când dashboard-ul e gata; la fiecare
        // lansare de activitate pornește din nou „nepregătit" (dacă procesul e tot cald).
        AppLaunchState.isReady.value = false
        openGpsCardioRequest = intent.getBooleanExtra("open_gps_cardio", false)
        openWaterTabRequest = intent.getBooleanExtra("open_water_tab", false)
        openTodayWorkoutRequest = intent.getBooleanExtra("open_today_workout", false)
        openStatsRequest = intent.getBooleanExtra("open_stats", false)
        openDashboardRequest = intent.getBooleanExtra("open_dashboard", false)
        openFriendChatRequest = intent.getStringExtra("open_friend_chat")
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.auto(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT
            ),
            navigationBarStyle = SystemBarStyle.auto(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT
            )
        )
        super.onCreate(savedInstanceState)
        val userProfileManager = UserProfileManager(this)
        val preferencesManager = PreferencesManager(this, userProfileManager)
        preferencesManager.migrateLegacyDataIfNeeded()
        LanguageManager.loadSavedLanguage(this)

        // Schedule notification receivers
        WorkoutReminderReceiver().scheduleIfEnabled(this)
        WeeklySummaryReceiver().scheduleIfEnabled(this)
        StreakReminderReceiver().scheduleIfEnabled(this)
        GoalProgressReceiver().scheduleIfEnabled(this)

        setContent {
            val themeMode = remember { mutableStateOf(preferencesManager.getThemeMode()) }
            // Splash-ul existent (WelcomeScreen) rulează la fiecare lansare, inclusiv
            // înainte de ecranul de login (nu doar după autentificare).
            var showWelcome by remember { mutableStateOf(true) }
            val context = androidx.compose.ui.platform.LocalContext.current
            val strings = LanguageManager.getStrings(context)
            val isDark = when (themeMode.value) {
                ThemeMode.DARK -> true
                ThemeMode.LIGHT -> false
                ThemeMode.SYSTEM -> androidx.compose.foundation.isSystemInDarkTheme()
            }
            val userName = remember {
                val profile = UserProfileManager(this).getOwnProfile()
                profile?.name?.takeIf { it.isNotBlank() && it != "Guest" && it != "Facebook User" } ?: ""
            }

            KineticTheme(themeMode = themeMode.value) {
                // ══ Animație de temă UȘOARĂ (crossfade cu scrim) ══
                // Un singur overlay solid acoperă scurt conținutul, DUPĂ care culorile
                // comută (ascunse sub scrim), apoi scrim-ul se dezvăluie → crossfade lin,
                // vizibil pe orice ecran, fără flash de fundal. Un singur nod animat → zero lag.
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                ) {
                    // Fundalul global: culoare plată solidă (AppBackground), pictată o
                    // singură dată aici; toate straturile de mai sus sunt transparente.
                    com.example.kinetic.ui.theme.AppBackground(isDark = isDark)
                    // Splash -> dashboard: conținutul (MuscleGroupList) e compus DE LA
                    // PRIMUL CADRU, sub splash-ul opac — abonamentul și datele de azi
                    // se încarcă în timpul splash-ului, nu după el (fără spinner roșu,
                    // fără skeleton care „sare" la layout-ul final). WelcomeScreen e
                    // un overlay opac deasupra; fade-out-ul lui dezvăluie dashboard-ul complet.
                    Box(modifier = Modifier.fillMaxSize()) {
                        // alpha(1f) creează un hardware layer care asigură că primul frame
                        // e prezentat la pornire (fără el, pe unele device-uri conținutul
                        // rămâne nedesenat până la primul invalidate/scroll). Fără fade.
                        Surface(
                            modifier = Modifier
                                .fillMaxSize()
                                .alpha(1f),
                            color = MaterialTheme.colorScheme.background
                        ) {
                            MuscleGroupList(
                                onThemeChanged = { themeMode.value = it },
                            )
                        }
                        if (showWelcome) {
                            WelcomeScreen(
                                userName = userName.ifEmpty { strings.athlete },
                                strings = strings,
                                isDark = isDark,
                                onFinished = { showWelcome = false }
                            )
                        }
                    } // Box welcome-overlay -> dashboard
                    // Scrim peste tot (acoperă și drawer-ul): crossfade spre tema țintă.
                    // Composable separat → doar el recompune în timpul animației (290ms),
                    // întregul arbore nu. La repaus e absent complet (alpha = 0).
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        if (intent.getBooleanExtra("open_gps_cardio", false)) {
            openGpsCardioRequest = true
        }
        if (intent.getBooleanExtra("open_water_tab", false)) {
            openWaterTabRequest = true
        }
        if (intent.getBooleanExtra("open_today_workout", false)) {
            openTodayWorkoutRequest = true
        }
        if (intent.getBooleanExtra("open_stats", false)) {
            openStatsRequest = true
        }
        if (intent.getBooleanExtra("open_dashboard", false)) {
            openDashboardRequest = true
        }
        intent.getStringExtra("open_friend_chat")?.let { openFriendChatRequest = it }
    }

    fun enterPipMode() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && !isInPictureInPictureMode) {
            val params = PictureInPictureParams.Builder()
                .setAspectRatio(Rational(1, 1))
                .build()
            try {
                enterPictureInPictureMode(params)
            } catch (_: Exception) {
            }
        }
    }

    override fun onPictureInPictureModeChanged(
        isInPictureInPictureMode: Boolean,
        newConfig: android.content.res.Configuration
    ) {
        super.onPictureInPictureModeChanged(isInPictureInPictureMode, newConfig)
        GpsTrackingState.isInPipMode = isInPictureInPictureMode
    }
}

    private fun todayKey(): String {
        val sdf = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US)
        return sdf.format(java.util.Date())
    }

    // ============================================
    // Helper functions for weight conversion
// ============================================
internal fun convertWeight(kg: Double, isLbs: Boolean): Double = if (isLbs) kg * 2.20462 else kg
internal fun weightLabel(kg: Double, isLbs: Boolean): String {
    val value = if (isLbs) kg * 2.20462 else kg
    val unit = if (isLbs) "lbs" else "kg"
    return if (value == value.toLong().toDouble()) "${value.toLong()} $unit" else "${String.format(java.util.Locale.ROOT, "%.1f", value)} $unit"
}

/** Estimated kcal burned per km, matching the GPS Cardio screen estimates. */
internal fun cardioCalPerKm(type: String): Double = when (type) {
    "running" -> 70.0
    "cycling" -> 30.0
    "walking" -> 40.0
    else -> 50.0
}

// ============================================
// Ecranul 1: Lista de Grupe Musculare
// ============================================
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun WorkoutSubTabs(
    subTab: Int,
    onSubTabChange: (Int) -> Unit,
    strings: Strings,
    accent: Color,
    textSecondary: Color,
    surfaceBg: Color,
    alpha: Float
) {
    // 0 la top → 1 când lista s-a derulat sub header (frosted glass)
    val animatedAlpha by animateFloatAsState(
        targetValue = alpha,
        animationSpec = tween(durationMillis = 220),
        label = "workoutTabsAlpha"
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(surfaceBg.copy(alpha = animatedAlpha * 0.92f))
            .drawBehind {
                if (animatedAlpha > 0.02f) {
                    drawLine(
                        color = textSecondary.copy(alpha = animatedAlpha * 0.25f),
                        start = Offset(0f, size.height - 0.5.dp.toPx()),
                        end = Offset(size.width, size.height - 0.5.dp.toPx()),
                        strokeWidth = 0.5.dp.toPx()
                    )
                }
            }
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            val tabLabels = remember(strings) { listOf(strings.templates, strings.muscleGroups) }
            tabLabels.forEachIndexed { index, label ->
                val isActive = subTab == index
                val borderColor by animateColorAsState(
                    targetValue = if (isActive) accent else textSecondary.copy(alpha = 0.2f),
                    animationSpec = tween(240), label = "subTabBorder"
                )
                val borderW by animateDpAsState(
                    targetValue = if (isActive) 1.5.dp else 1.dp,
                    animationSpec = tween(240), label = "subTabBorderW"
                )
                val bgColor by animateColorAsState(
                    targetValue = if (isActive) accent.copy(alpha = 0.08f) else Color.Transparent,
                    animationSpec = tween(240), label = "subTabBg"
                )
                val textColor by animateColorAsState(
                    targetValue = if (isActive) accent else textSecondary,
                    animationSpec = tween(240), label = "subTabText"
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .border(borderW, borderColor, RoundedCornerShape(12.dp))
                        .background(bgColor)
                        .clickable { onSubTabChange(index) }
                        .padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        label,
                        color = textColor,
                        fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
                        fontSize = 14.sp,
                        letterSpacing = 1.sp
                    )
                }
            }
        }
    }
}



@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class, ExperimentalLayoutApi::class)
@Composable
fun MuscleGroupList(
    onThemeChanged: (ThemeMode) -> Unit = {},
    // Scrim-ul de crossfade al temei (din MainActivity). Dacă e furnizat, comutarea
    // temei e secvențiată: acoperire solidă → schimbare culori → dezvăluire lină.

) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val userProfileManager = remember { UserProfileManager(context) }
    val preferencesManager = remember { PreferencesManager(context, userProfileManager) }
    val mainViewModel: MainViewModel = androidx.lifecycle.viewmodel.compose.viewModel()

    LaunchedEffect(Unit) {
        val savedUrl = preferencesManager.getServerUrl()
        if (savedUrl.isNotBlank()) {
            NetworkClient.getApi(savedUrl)
        }
    }

    // „Ține-mă minte” oprit → sesiunea nu supraviețuiește închiderii aplicației.
    // Verificăm o singură dată per proces, ca o rotire de ecran să nu delogeze.
    var isLoggedIn by remember {
        if (!sessionResetDone) {
            sessionResetDone = true
            if (!preferencesManager.isRememberMe() && preferencesManager.isLoggedIn()) {
                preferencesManager.setLoggedIn(false)
                preferencesManager.setLoginMethod("")
                try {
                    com.google.firebase.auth.FirebaseAuth.getInstance().signOut()
                } catch (_: Exception) {}
            }
        }
        mutableStateOf(preferencesManager.isLoggedIn())
    }
    var showOnboarding by remember {
        mutableStateOf(isLoggedIn && !preferencesManager.isOnboardingComplete())
    }
    // Pop-up-ul de MFA: apare după înregistrare, înainte de onboarding.
    var showMfaPrompt by remember { mutableStateOf(false) }
    // Challenge MFA la autentificare (cont cu MFA deja activ).
    var showMfaLoginPrompt by remember { mutableStateOf(false) }
    var mfaLoginCode by remember { mutableStateOf("") }
    var mfaLoginError by remember { mutableStateOf<String?>(null) }

    // Garanția fluxului cerut: pop-up-ul de MFA apare la onboarding (cont nou),
    // precum și imediat după ce un oaspete își leagă un email/Google/Facebook
    // (`MfaPromptTrigger`). Inclusiv dacă procesul a fost omorât imediat după
    // înregistrare, pasul este recuperat la următoarea deschidere.
    val mfaPromptTick = MfaPromptTrigger.tick.intValue
    // Consumăm fiecare semnal o singură dată: altfel, după primul upgrade din
    // oaspete, orice cont autentificat ulterior în același proces ar primi pop-up-ul.
    var handledMfaTick by remember { mutableStateOf(0) }
    LaunchedEffect(showOnboarding, isLoggedIn, mfaPromptTick) {
        if (!isLoggedIn) return@LaunchedEffect
        if (preferencesManager.isMfaPromptDone()) return@LaunchedEffect
        val firebaseUser = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser
            ?: return@LaunchedEffect
        // Conturile oaspete NU pot activa MFA, dar nu marcăm pasul ca văzut: dacă
        // utilizatorul își leagă ulterior un email, pop-up-ul trebuie să apară atunci.
        if (firebaseUser.isAnonymous) return@LaunchedEffect
        if (firebaseUser.multiFactor.enrolledFactors.isNotEmpty()) {
            // Are deja MFA: nu mai întrebăm nimic.
            preferencesManager.setMfaPromptDone(true)
            return@LaunchedEffect
        }
        // La înregistrare (onboarding) sau imediat după upgrade-ul din oaspete.
        if (showOnboarding || mfaPromptTick > handledMfaTick) {
            handledMfaTick = mfaPromptTick
            showMfaPrompt = true
        }
    }
    var showSignUp by remember { mutableStateOf(false) }
    val workoutNavController = rememberNavController()
    val workoutBackStackEntry by workoutNavController.currentBackStackEntryAsState()
    val isWorkoutFlowActive = WorkoutRoutes.isActiveRoute(workoutBackStackEntry?.destination?.route)
    var showTemplates by remember { mutableStateOf(false) }
    var showMonthlyChallenges by remember { mutableStateOf(false) }
    var selectedMonthlyChallengeId by remember { mutableStateOf<String?>(null) }
    var leaderboardChallengeId by remember { mutableStateOf<String?>(null) }
    var showLanguageDialog by remember { mutableStateOf(false) }
    var showUnitsDialog by remember { mutableStateOf(false) }
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    var currentPage by remember { mutableStateOf<DrawerPage?>(null) }
    // Istoric navigare pentru back real (pagina anterioara, nu home).
    // Invariant: pagina vizibila corespunde mereu varfului stivei.
    val navHistory = remember { mutableStateListOf(NavTarget.HOME) }
    var currentDashboardTab by remember { mutableIntStateOf(0) }
    // ── Coregrafiere navbar: cardul alunecă INSTANT, conținutul se schimbă după animație ──
    // Separă animația de recompoziția grea a ecranelor → alunecare fără sacadare.
    var navbarTab by remember { mutableIntStateOf(0) }
    LaunchedEffect(navbarTab) {
        if (navbarTab != currentDashboardTab) {
            kotlinx.coroutines.delay(280)
            currentDashboardTab = navbarTab
        }
    }
    LaunchedEffect(currentDashboardTab) {
        if (navbarTab != currentDashboardTab) navbarTab = currentDashboardTab
    }
    var muscleGroupsSubTab by remember { mutableIntStateOf(0) }
    var selectedTemplate by remember { mutableStateOf<WorkoutTemplate?>(null) }
    var showTodayWorkout by remember { mutableStateOf(false) }
    var quickExerciseGrupa by remember { mutableStateOf<String?>(null) }
    var quickExerciseName by remember { mutableStateOf<String?>(null) }
    var quickExerciseIndex by remember { mutableIntStateOf(0) }
    var quickExerciseList by remember { mutableStateOf<List<Pair<String, String>>>(emptyList()) }
    var selectedProgressFromQuick by remember { mutableStateOf<String?>(null) }
    var isLbs by remember { mutableStateOf(preferencesManager.isLbs()) }
    var currentLanguage by remember { mutableStateOf(LanguageManager.getLanguage()) }
    var currentThemeMode by remember { mutableStateOf(preferencesManager.getThemeMode()) }
    var reloadToken by remember { mutableIntStateOf(0) }
    var badgeCheckTrigger by remember { mutableIntStateOf(0) }
    var showRankUp by remember { mutableStateOf(false) }
    var rankUpName by remember { mutableStateOf("") }
    var xpToastMsg by remember { mutableStateOf("") }
    var totalXp by remember { mutableIntStateOf(0) }
    var lastReloadToken by remember { mutableIntStateOf(0) }
    var profileChangedTrigger by remember { mutableIntStateOf(0) }
    var newBadgeNotifications by remember { mutableStateOf<List<String>>(emptyList()) }
    var updateAvailable by remember { mutableStateOf<UpdateChecker.LatestRelease?>(null) }
    var updateChecked by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }

    // Testare debug: long-press pe insigna rangului din profil declanșează pop-up-ul.
    LaunchedEffect(RankUpTestTrigger.tick) {
        if (BuildConfig.DEBUG && RankUpTestTrigger.tick > 0) {
            rankUpName = RankUpTestTrigger.pendingRank
            showRankUp = true
        }
    }

    val strings = LanguageManager.getStrings(context)
    val isDark = when (currentThemeMode) {
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
        ThemeMode.SYSTEM -> androidx.compose.foundation.isSystemInDarkTheme()
    }

    val profile = userProfileManager.getOwnProfile()
    var profileName by remember { mutableStateOf(profile?.name?.ifBlank { null } ?: strings.guest) }
    var profilePhoto by remember { mutableStateOf(profile?.photoUri ?: "") }
    // Incrementat la fiecare poză nouă ca să forțeze reload-ul (cache-busting Coil)
    var profilePhotoVersion by remember { mutableIntStateOf(0) }
    val userId = profile?.userId ?: userProfileManager.getOwnUserId()
    val userShortId = remember { userProfileManager.getOwnShortId() }
    val userEmail = remember { com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.email }

    LaunchedEffect(isLoggedIn) {
        if (isLoggedIn) {
            val latestProfile = userProfileManager.getOwnProfile()
            if (latestProfile != null && latestProfile.name.isNotBlank()) {
                profileName = latestProfile.name
            }
            if (!preferencesManager.isOnboardingComplete()) {
                val uid = userProfileManager.getOwnUserId()
                var restored = false
                // Try to restore onboarding from Firestore with retry
                for (attempt in 1..3) {
                    if (restored) break
                    restored = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                        try {
                            val onboarding = FirestoreHelper().getOnboarding(uid)
                            if (onboarding != null && onboarding["isComplete"] == true) {
                                preferencesManager.setFitnessGoal(onboarding["goal"] as? String ?: "")
                                preferencesManager.setExperienceLevel(onboarding["experienceLevel"] as? String ?: "")
                                preferencesManager.setEquipmentAvailable(onboarding["equipment"] as? String ?: "")
                                preferencesManager.setSessionsPerWeek((onboarding["sessionsPerWeek"] as? Number)?.toInt() ?: 3)
                                preferencesManager.setPhysicalLimitations(onboarding["limitations"] as? String ?: "")
                                @Suppress("UNCHECKED_CAST")
                                preferencesManager.setSelectedMuscleGroups(onboarding["selectedMuscleGroups"] as? List<String> ?: emptyList())
                                preferencesManager.setOnboardingComplete(true)
                                true
                            } else false
                        } catch (_: Exception) {
                            if (attempt < 3) kotlinx.coroutines.delay(1000L * attempt)
                            false
                        }
                    }
                }
                // Also restore body metrics
                kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                    try {
                        val metrics = FirestoreHelper().getBodyMetrics(uid)
                        if (metrics != null) {
                            val weight = (metrics["weightKg"] as? Number)?.toFloat()
                            val height = (metrics["heightCm"] as? Number)?.toFloat()
                            if (weight != null && weight > 0f) preferencesManager.setUserWeight(weight)
                            if (height != null && height > 0f) preferencesManager.setUserHeight(height)
                        }
                    } catch (_: Exception) {}
                }
                // Also restore settings (age, gender, activity level)
                kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                    try {
                        val settings = FirestoreHelper().getSettings(uid)
                        if (settings != null) {
                            val age = (settings["userAge"] as? Number)?.toInt()
                            val gender = settings["userGender"] as? String
                            val activity = settings["activityLevel"] as? String
                            if (age != null && age > 0) preferencesManager.setUserAge(age)
                            if (gender != null) preferencesManager.setUserGender(gender)
                            if (activity != null) preferencesManager.setActivityLevel(activity)
                        }
                    } catch (_: Exception) {}
                }
                // Restore profile (name, photo) from Firestore if local profile is empty
                kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                    try {
                        val localProfile = userProfileManager.getOwnProfile()
                        val localPhoto = localProfile?.photoUri ?: ""
                        val localName = localProfile?.name ?: ""
                        if (localPhoto.isBlank() || localName.isBlank()) {
                            val profile = FirestoreHelper().getUserProfile(uid)
                            if (profile != null) {
                                val firestoreName = profile["name"] as? String ?: ""
                                val firestorePhoto = profile["photoUri"] as? String ?: ""
                                val firestoreBio = profile["bio"] as? String ?: ""
                                if (firestoreName.isNotBlank() || firestorePhoto.isNotBlank()) {
                                    userProfileManager.createOrUpdateProfile(
                                        name = firestoreName.ifBlank { localName },
                                        photoUri = firestorePhoto.ifBlank { localPhoto },
                                        userId = uid,
                                        bio = firestoreBio.ifBlank { localProfile?.bio ?: "" }
                                    )
                                    withContext(kotlinx.coroutines.Dispatchers.Main) {
                                        if (firestoreName.isNotBlank()) profileName = firestoreName
                                        if (firestorePhoto.isNotBlank()) {
                                            profilePhoto = firestorePhoto
                                            profilePhotoVersion++
                                        }
                                    }
                                }
                            }
                        }
                    } catch (_: Exception) {}
                }
                if (!restored) {
                    showOnboarding = true
                }
            }
            // Verifică o singură dată pe pornire dacă există o versiune nouă pe GitHub
            if (!updateChecked) {
                updateChecked = true
                runCatching { UpdateChecker.checkForUpdate() }.getOrNull()?.let {
                    updateAvailable = it
                    UpdateNotifier.notifyUpdate(context, it)
                }
            }
        }
    }

    LaunchedEffect(isLoggedIn, userId, profileName, profilePhoto) {
        if (isLoggedIn && userId != "local_user") {
            kotlinx.coroutines.Dispatchers.IO.let { dispatcher ->
                kotlinx.coroutines.withContext(dispatcher) {
                    try {
                        FirestoreHelper().saveFcmToken(userId)
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                    try {
                        if (profileName.isNotBlank()) {
                            FirestoreHelper().saveUserProfile(userId, profileName, profilePhoto)
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                    try {
                        if (profileName.isNotBlank()) {
                            val db = AppDatabase.getDatabase(context)
                            // Dacă poza e un path local (file:// / content://), o urcăm în
                            // Supabase Storage ca să fie vizibilă și pentru ceilalți (leaderboard,
                            // căutare); altfel trimitem URL-ul direct.
                            var photoToSync = profilePhoto
                            if (photoToSync.startsWith("file://") || photoToSync.startsWith("content://")) {
                                photoToSync = try {
                                    FirestoreHelper().uploadProfilePhoto(context, userId, android.net.Uri.parse(photoToSync))
                                } catch (_: Exception) {
                                    photoToSync
                                }
                            }
                            SocialRepository(db).syncUserProfile(userId, profileName, photoToSync)
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                    try {
                        val db = AppDatabase.getDatabase(context)
                        val totalVolume = db.antrenamentDao().sumVolumeForUser(userId)
                        val workoutCount = db.antrenamentDao().countForUser(userId)
                        SocialRepository(db).syncVolumeToFirestore(userId, totalVolume, workoutCount)
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                    try {
                        val db = AppDatabase.getDatabase(context)
                        val prefs = PreferencesManager(context, userProfileManager)
                        val syncRepo = SyncRepository(db, NetworkClient.api, prefs)
                        syncRepo.initialSync(userId)
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
            }
        }
    }

    var weeklyTopExercise by remember { mutableStateOf<String?>(null) }
    var weeklyTotalKg by remember { mutableDoubleStateOf(0.0) }
    var todayExercises by remember { mutableStateOf<List<String>>(emptyList()) }
    var todayVolume by remember { mutableDoubleStateOf(0.0) }
    var lastPR by remember { mutableStateOf<PersonalRecordEntity?>(null) }
    var recoveryMap by remember { mutableStateOf<Map<String, Double>>(emptyMap()) }
    var currentStreak by remember { mutableIntStateOf(0) }
    var bestStreak by remember { mutableIntStateOf(0) }
    var badgeCount by remember { mutableIntStateOf(0) }
    var recentBadges by remember { mutableStateOf<List<BadgeEntity>>(emptyList()) }
    var allRecentPRs by remember { mutableStateOf<List<PersonalRecordEntity>>(emptyList()) }
    var allExerciseNames by remember { mutableStateOf<List<String>>(emptyList()) }

    var weekWorkoutCount by remember { mutableIntStateOf(0) }
    var lastWeekWorkoutCount by remember { mutableIntStateOf(0) }
    var weekVolume by remember { mutableDoubleStateOf(0.0) }
    var lastWeekVolume by remember { mutableDoubleStateOf(0.0) }
    var weekWorkoutDurationMs by remember { mutableLongStateOf(0L) }

    var totalAllWorkouts by remember { mutableIntStateOf(0) }
    var totalAllVolume by remember { mutableDoubleStateOf(0.0) }
    var lastBiometric by remember { mutableStateOf<BiometricEntity?>(null) }
    var allBiometrics by remember { mutableStateOf<List<BiometricEntity>>(emptyList()) }
    var weeksSinceMeasurement by remember { mutableIntStateOf(-1) }

    var foodEntries by remember { mutableStateOf<List<FoodEntity>>(emptyList()) }
    var pendingFoodProduct by remember { mutableStateOf<FoodProduct?>(null) }
    var pendingRequestsCount by remember { mutableIntStateOf(0) }
    var showServerDialog by remember { mutableStateOf(false) }

    // ── NavHost top-level (Navigation Compose) ──────────────────────────────
    // Deține toate paginile top-level care înainte erau conduse de flag-uri
    // (showFoodJournal, showBarcodeScanner, showTools...). Back-ul de sistem e
    // gestionat nativ de framework; stiva e salvată automat la rotire.
    // Navigatorul e mereu compus (graf de rute disponibil oricând, inclusiv
    // pentru pop-uri din deep links), dar conținutul "dashboard" rămâne
    // chain-ul legacy de dedesubt, ca tab-urile să-și păstreze starea.
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    // null/"dashboard" = ecranele legacy (flag-uri + currentPage); altfel = rută NavHost.
    val currentRoute = navBackStackEntry?.destination?.route ?: "dashboard"
    val onLegacyScreen = currentRoute == "dashboard"
    val onSideMenuPage = !onLegacyScreen || currentPage != null

    // Highlight-ul de drawer derivat din rută (înainte era setat manual de applyTarget).
    val routeDrawerPage = when (currentRoute) {
        "calendar" -> DrawerPage.CALENDAR
        "foodjournal", "food/barcode", "food/add", "food/scan" -> DrawerPage.FOOD_JOURNAL
        "aitrainer" -> DrawerPage.AI_TRAINER
        "friends", "leaderboard" -> DrawerPage.FRIENDS
        "tools" -> DrawerPage.TOOLS
        "tools/strength" -> DrawerPage.STRENGTH_TOOLS
        "tools/weightgoal" -> DrawerPage.WEIGHT_GOAL
        "tools/bodyfat" -> DrawerPage.BODY_FAT_CALCULATOR
        "messages" -> DrawerPage.MESSAGES
        "workoutplans" -> DrawerPage.WORKOUT_PLANS
        "workoutanalytics" -> DrawerPage.WORKOUT_ANALYTICS
        "savedexercises" -> DrawerPage.SAVED_EXERCISES
        else -> null
    }
    var addPlanTrigger by remember { mutableIntStateOf(0) }
    val msgDao = AppDatabase.getDatabase(context).messageDao()
    val unreadMessagesCount by msgDao.observeUnreadCount().collectAsState(initial = 0)
    val messagesCount by msgDao.observeCount().collectAsState(initial = 0)
    // Incrementat de butonul „Șterge tot" din bara paginii; ecranul ridică dialogul de confirmare.
    var messagesClearAllTrigger by remember { mutableIntStateOf(0) }

    // Open GPS Cardio when the tracking notification is tapped (service keeps running in background)
    val mainActivity = context as? MainActivity
    LaunchedEffect(mainActivity?.openGpsCardioRequest) {
        val act = mainActivity ?: return@LaunchedEffect
        if (act.openGpsCardioRequest) {
            act.openGpsCardioRequest = false
            act.intent?.removeExtra("open_gps_cardio")
            currentPage = DrawerPage.GPS_CARDIO
            showTemplates = false
            navController.popBackStack("dashboard", inclusive = false)
            workoutNavController.popToWorkoutHome()
            navHistory.clear()
            navHistory.add(NavTarget.HOME)
            navHistory.add(NavTarget.GPS_CARDIO)
        }
    }

    // Open the Water tab (water bottle screen) when the water widget is tapped.
    LaunchedEffect(mainActivity?.openWaterTabRequest) {
        val act = mainActivity ?: return@LaunchedEffect
        if (act.openWaterTabRequest) {
            act.openWaterTabRequest = false
            act.intent?.removeExtra("open_water_tab")
            currentPage = null
            showTemplates = false
            navController.popBackStack("dashboard", inclusive = false)
            workoutNavController.popToWorkoutHome()
            navHistory.clear()
            navHistory.add(NavTarget.HOME)
            currentDashboardTab = 3; navbarTab = 3
        }
    }

    // Open Today's Workout when workout reminder notification is tapped.
    LaunchedEffect(mainActivity?.openTodayWorkoutRequest) {
        val act = mainActivity ?: return@LaunchedEffect
        if (act.openTodayWorkoutRequest) {
            act.openTodayWorkoutRequest = false
            act.intent?.removeExtra("open_today_workout")
            currentPage = null
            showTemplates = false
            navController.popBackStack("dashboard", inclusive = false)
            workoutNavController.popToWorkoutHome()
            navHistory.clear()
            navHistory.add(NavTarget.HOME)
            currentDashboardTab = 0; navbarTab = 0
        }
    }

    // Open Stats when weekly summary or achievement notification is tapped.
    LaunchedEffect(mainActivity?.openStatsRequest) {
        val act = mainActivity ?: return@LaunchedEffect
        if (act.openStatsRequest) {
            act.openStatsRequest = false
            act.intent?.removeExtra("open_stats")
            currentPage = DrawerPage.STATS
            showTemplates = false
            navController.popBackStack("dashboard", inclusive = false)
            workoutNavController.popToWorkoutHome()
            navHistory.clear()
            navHistory.add(NavTarget.HOME)
            navHistory.add(NavTarget.STATS)
        }
    }

    // Open friend profile/chat when a chat push notification is tapped.
    LaunchedEffect(mainActivity?.openFriendChatRequest) {
        val act = mainActivity ?: return@LaunchedEffect
        val fid = act.openFriendChatRequest ?: return@LaunchedEffect
        act.openFriendChatRequest = null
        act.intent?.removeExtra("open_friend_chat")
        currentPage = null
        showTemplates = false
        navController.popBackStack("dashboard", inclusive = false)
        workoutNavController.popToWorkoutHome()
        navHistory.clear()
        navHistory.add(NavTarget.HOME)
        navController.navigate("friend/$fid") { launchSingleTop = true }
    }

    // Open Dashboard when streak or goal notification is tapped.
    LaunchedEffect(mainActivity?.openDashboardRequest) {
        val act = mainActivity ?: return@LaunchedEffect
        if (act.openDashboardRequest) {
            act.openDashboardRequest = false
            act.intent?.removeExtra("open_dashboard")
            currentPage = null
            showTemplates = false
            navController.popBackStack("dashboard", inclusive = false)
            workoutNavController.popToWorkoutHome()
            navHistory.clear()
            navHistory.add(NavTarget.HOME)
            currentDashboardTab = 0; navbarTab = 0
        }
    }

    // ===== Monetization =====
    val gymApp = context.applicationContext as? KineticApplication
    val subscriptionRepo = remember { SubscriptionRepository(AppDatabase.getDatabase(context)) }
    val featureAccess = remember { FeatureAccessManager(subscriptionRepo) }
    val activity = context as? androidx.activity.ComponentActivity
    var showPricing by remember { mutableStateOf(false) }
    var pricingOptions by remember { mutableStateOf<List<PricingOption>>(emptyList()) }
    var unlockSheetFeature by remember { mutableStateOf<PremiumFeature?>(null) }
    val subscription by featureAccess.subscription(userId, email = userEmail).collectAsState(initial = UserSubscription.free(userId))

    // ── Navigare cu istoric (back real catre pagina anterioara) ──────────
    // Ecranele migrate pleacă pe rute NavHost din navigateTo; ecranele legacy
    // (GPS, Rest Days, Stats, Today's Workout, Templates) încă trec prin
    // applyTarget și stiva navHistory.
    fun resetNavFlags() {
        showTemplates = false; showTodayWorkout = false
        //currentPage pastreaza highlight-ul de drawer pentru ecranele legacy;
        // pe ecranele migrate highlight-ul vine din rute (routeDrawerPage).
        currentPage = null
        // Provocări lunare nu rămân „în spate" la orice navigare.
        showMonthlyChallenges = false
        selectedMonthlyChallengeId = null
        leaderboardChallengeId = null
    }
    fun closeMonthlyChallenges() {
        showMonthlyChallenges = false
        selectedMonthlyChallengeId = null
        leaderboardChallengeId = null
        navHistory.clear(); navHistory.add(NavTarget.HOME)
        navController.popBackStack("dashboard", inclusive = false)
    }
    fun applyTarget(t: NavTarget) {
        resetNavFlags()
        when (t) {
            NavTarget.HOME -> Unit
            NavTarget.TEMPLATES -> showTemplates = true
            NavTarget.CALENDAR_DETAIL -> currentPage = DrawerPage.CALENDAR
            NavTarget.GPS_CARDIO -> currentPage = DrawerPage.GPS_CARDIO
            NavTarget.REST_DAYS -> currentPage = DrawerPage.REST_DAYS
            NavTarget.STATS -> currentPage = DrawerPage.STATS
            NavTarget.TODAY_WORKOUT -> showTodayWorkout = true
            // Tinte migrate → rute NavHost; navigateTo le interceptează înaintea
            // acestei funcții, deci aici sunt doar reziurali de securitate.
            else -> Unit
        }
    }
    fun navigateTo(t: NavTarget, replaceCurrent: Boolean = false) {
        val route = when (t) {
            NavTarget.CALENDAR -> "calendar"
            NavTarget.CALENDAR_DETAIL -> "calendar"  // deschide CalendarWorkoutScreen cu highlight CALENDAR
            NavTarget.BIOMETRIC_INPUT -> "biometric_input"
            NavTarget.BIOMETRIC_CHARTS -> "biometric_charts"
            NavTarget.FOOD_JOURNAL -> "foodjournal"
            NavTarget.BARCODE_SCANNER -> "food/barcode"
            NavTarget.ADD_FOOD -> "food/add"
            NavTarget.PHOTO_SCAN -> "food/scan"
            NavTarget.AI_TRAINER -> "aitrainer"
            NavTarget.FRIENDS -> "friends"
            NavTarget.LEADERBOARD -> "leaderboard"
            NavTarget.STRENGTH_TOOLS -> "tools/strength"
            NavTarget.MESSAGES -> "messages"
            NavTarget.WORKOUT_PLANS -> "workoutplans"
            NavTarget.WORKOUT_ANALYTICS -> "workoutanalytics"
            NavTarget.SAVED_EXERCISES -> "savedexercises"
            NavTarget.WEIGHT_GOAL -> "tools/weightgoal"
            NavTarget.BODY_FAT_CALCULATOR -> "tools/bodyfat"
            NavTarget.TOOLS -> "tools"
            else -> null
        }
        workoutNavController.popToWorkoutHome()
        // Navigare directă, fără previous pages: reset complet al stivei la dashboard.
        showMonthlyChallenges = false
        selectedMonthlyChallengeId = null
        leaderboardChallengeId = null
        navController.popBackStack("dashboard", inclusive = false)
        if (route != null) {
            // Plecăm de pe ecranul legacy curent dacă există (ex: Messages → Stats).
            currentPage = null
            navHistory.clear(); navHistory.add(NavTarget.HOME); navHistory.add(t)
            navController.navigate(route) {
                launchSingleTop = true
                popUpTo("dashboard") { inclusive = false }
            }
        } else {
            // Ecran legacy: conținutul legacy e vizibil pe dashboard.
            applyTarget(t)
            navHistory.clear(); navHistory.add(NavTarget.HOME); navHistory.add(t)
        }
    }
    fun goBack() {
        if (navHistory.size > 1) navHistory.removeLast()
        applyTarget(navHistory.lastOrNull() ?: NavTarget.HOME)
        // Sigur: dacă în spatele ecranelor legacy a rămas o stivă NavHost,
        // revine pe dashboard (no-op când ruta curentă e deja dashboard).
        navController.popBackStack("dashboard", inclusive = false)
    }
    val rcOfferings by (gymApp?.revenueCatManager?.offerings ?: kotlinx.coroutines.flow.MutableStateFlow(null)).collectAsState()
    var subscriptionLoaded by remember { mutableStateOf(false) }

    LaunchedEffect(rcOfferings) {
        gymApp?.revenueCatManager?.let { pricingOptions = it.buildPricingOptions() }
    }

    DisposableEffect(userId, isLoggedIn) {
        val app = gymApp
        var registration: com.google.firebase.firestore.ListenerRegistration? = null
        if (isLoggedIn && userId != "local_user") {
            subscriptionLoaded = false
            registration = subscriptionRepo.startFirestoreListener(userId)
            scope.launch(kotlinx.coroutines.Dispatchers.IO) {
                // Await RevenueCat login so the entitlement below belongs to THIS user.
                // Without this, the previous account's cached CustomerInfo could be written
                // onto the new account (subscription "contamination" across logins).
                val rc = app?.revenueCatManager
                val info = rc?.logInSuspend(userId)
                subscriptionRepo.cleanupExpiredUnlocks()
                subscriptionRepo.syncFromFirestore(userId)
                // Only overlay a RevenueCat-derived subscription when we actually have a
                // fresh, valid CustomerInfo for this user that is genuinely active.
                // Never downgrade: if Firestore already has a higher tier, keep it.
                if (info != null && rc != null) {
                    if (rc.isKineticProActive()) {
                        subscriptionRepo.updateSubscription(RevenueCatManager.mapToEntity(userId, info))
                    } else {
                        val currentTier = subscriptionRepo.getCurrentTier(userId)
                        if (currentTier == SubscriptionTier.FREE) {
                            subscriptionRepo.resetToFree(userId)
                        }
                    }
                }
                kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                    subscriptionLoaded = true
                }
            }
        }
        onDispose {
            registration?.remove()
            gymApp?.revenueCatManager?.logOut()
        }
    }

    if (isLoggedIn && userId == "local_user") {
        subscriptionLoaded = true
    }

    // Semnalează splash-ului că dashboard-ul e complet: abonament încărcat + antrenamentul
    // de azi setat (+350ms cât se încheie fade-ul cardului). WelcomeScreen așteaptă asta
    // (max 2s) înainte de fade-out → după splash apare direct dashboard-ul complet,
    // fără faza de spinner/skeleton dintre ele.
    LaunchedEffect(subscriptionLoaded) {
        if (!subscriptionLoaded) return@LaunchedEffect
        while (mainViewModel.todayWorkout.value == null) delay(50)
        delay(350)
        AppLaunchState.isReady.value = true
    }

    fun reconcileAfterPurchase() {
        val app = gymApp ?: return
        scope.launch(kotlinx.coroutines.Dispatchers.IO) {
            val info = app.revenueCatManager.customerInfo.value
            if (info != null) {
                subscriptionRepo.updateSubscription(RevenueCatManager.mapToEntity(userId, info))
            }
        }
    }

    fun devSimulatePurchase(tier: SubscriptionTier) {
        scope.launch {
            kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                val expiry = when (tier) {
                    SubscriptionTier.PRO_LIFETIME, SubscriptionTier.FREE -> null
                    SubscriptionTier.PREMIUM_MONTHLY -> System.currentTimeMillis() + 30L * 24 * 60 * 60 * 1000
                    SubscriptionTier.PREMIUM_ANNUAL -> System.currentTimeMillis() + 365L * 24 * 60 * 60 * 1000
                }
                subscriptionRepo.updateSubscription(
                    UserSubscriptionEntity(
                        userId = userId,
                        subscriptionType = tier.id,
                        subscriptionStatus = "ACTIVE",
                        expiryDate = expiry,
                        isLifetime = tier == SubscriptionTier.PRO_LIFETIME,
                        revenueCatId = "",
                        lastSyncedAt = System.currentTimeMillis()
                    )
                )
            }
            snackbarHostState.showSnackbar(strings.purchaseSuccess)
            showPricing = false
        }
    }

    fun purchasePlan(tier: SubscriptionTier) {
        val option = pricingOptions.firstOrNull { it.tier == tier }
        val pkg = option?.rcPackage
        val act = activity
        val app = gymApp
        if (pkg != null && act != null && app != null) {
            scope.launch {
                when (val result = app.revenueCatManager.purchase(act, pkg)) {
                    is PurchaseResult.Success -> {
                        subscriptionRepo.updateSubscription(RevenueCatManager.mapToEntity(userId, result.customerInfo))
                        reconcileAfterPurchase()
                        snackbarHostState.showSnackbar(strings.purchaseSuccess)
                        showPricing = false
                    }
                    is PurchaseResult.Error -> snackbarHostState.showSnackbar(
                        "${strings.purchaseFailed}: ${result.message ?: ""}".trim()
                    )
                    PurchaseResult.Cancelled -> snackbarHostState.showSnackbar(strings.purchaseCancelled)
                }
            }
        } else if (BuildConfig.DEBUG) {
            // Billing not configured yet -> simulate locally so the flow is testable in debug builds.
            devSimulatePurchase(tier)
        } else {
            scope.launch { snackbarHostState.showSnackbar(strings.purchaseFailed) }
        }
    }

    fun restorePurchases() {
        val app = gymApp ?: return
        scope.launch {
            when (val result = app.revenueCatManager.restore()) {
                is PurchaseResult.Success -> {
                    subscriptionRepo.updateSubscription(RevenueCatManager.mapToEntity(userId, result.customerInfo))
                    reconcileAfterPurchase()
                    snackbarHostState.showSnackbar(strings.restoreSuccess)
                }
                is PurchaseResult.Error -> snackbarHostState.showSnackbar(
                    result.message ?: strings.noPurchasesToRestore
                )
                PurchaseResult.Cancelled -> {}
            }
        }
    }

    fun watchAdToUnlock(feature: PremiumFeature) {
        val act = activity ?: return
        val app = gymApp ?: return
        scope.launch {
            val count = subscriptionRepo.getTodayAdUnlockCount(userId)
            if (count >= BillingProducts.MAX_DAILY_AD_UNLOCKS) {
                snackbarHostState.showSnackbar(strings.dailyAdLimitReached)
                return@launch
            }
            if (!app.adUnlockManager.isAdReady()) {
                snackbarHostState.showSnackbar(strings.adNotReady)
                app.adUnlockManager.loadAd()
                return@launch
            }
            app.adUnlockManager.showAd(
                activity = act,
                onRewarded = {
                    scope.launch {
                        subscriptionRepo.saveAdUnlock(userId, feature.id, BillingProducts.AD_UNLOCK_DURATION_MS)
                        snackbarHostState.showSnackbar(strings.adUnlockSuccess)
                    }
                },
                onUnavailable = {
                    scope.launch { snackbarHostState.showSnackbar(strings.adNotReady) }
                }
            )
        }
    }
    var todayCardioDistance by remember { mutableDoubleStateOf(0.0) }
    var todayCardioDuration by remember { mutableLongStateOf(0L) }
    var todayCardioCalories by remember { mutableDoubleStateOf(0.0) }
    var todayStepsEstimate by remember { mutableIntStateOf(0) }
    // Baseline totals from saved routes (DB). Live GPS session values are added on top while tracking.
    var savedTodayCardioDistance by remember { mutableDoubleStateOf(0.0) }
    var savedTodayCardioDuration by remember { mutableLongStateOf(0L) }
    var savedTodayCardioCalories by remember { mutableDoubleStateOf(0.0) }
    var savedTodayStepsEstimate by remember { mutableIntStateOf(0) }
    var pedometerSteps by remember { mutableIntStateOf(0) }
    var stepGoal by remember { mutableIntStateOf(preferencesManager.getStepGoal()) }

    fun refreshStepsWidget() {
        try {
            kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.Main).launch {
                KineticStepsGlanceWidget().updateAll(context)
                KineticGlanceWidget().updateAll(context)
            }
        } catch (_: Exception) {}
    }

    val onDashboard by remember {
        derivedStateOf {
            !isWorkoutFlowActive && onLegacyScreen && !showTemplates &&
                !showPricing &&
                currentPage != DrawerPage.GPS_CARDIO && currentPage != DrawerPage.REST_DAYS
        }
    }

    // Active time tracking state (step-based, persists across app restarts)
    var todayActiveDurationMs by remember { mutableLongStateOf(0L) }

    // Android 10+ requires ACTIVITY_RECOGNITION to read the step counter.
    // Without it the sensor enable fails silently and steps stay at 0.
    var stepSensorPermissionGranted by remember {
        mutableStateOf(
            androidx.core.content.ContextCompat.checkSelfPermission(
                context, android.Manifest.permission.ACTIVITY_RECOGNITION
            ) == PackageManager.PERMISSION_GRANTED
        )
    }
    val stepSensorPermissionLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted -> stepSensorPermissionGranted = granted }

    LaunchedEffect(Unit) {
        if (!stepSensorPermissionGranted) {
            stepSensorPermissionLauncher.launch(android.Manifest.permission.ACTIVITY_RECOGNITION)
        }
    }

    DisposableEffect(stepSensorPermissionGranted) {
        if (!stepSensorPermissionGranted) {
            // Re-runs once the user answers the runtime permission dialog
            onDispose {}
        } else {
        val sensorManager = context.getSystemService(android.content.Context.SENSOR_SERVICE) as SensorManager
        val stepCounter = sensorManager.getDefaultSensor(Sensor.TYPE_STEP_COUNTER)
        val prefs = context.getSharedPreferences("pedometer_prefs", android.content.Context.MODE_PRIVATE)
        var initialSteps = prefs.getFloat("initial_steps_${todayKey()}", -1f).toInt()

        var lastPersistedSteps = -1
        var lastWidgetBroadcast = 0L
        // ── Timp Activ din pași: fiecare pas creditat ~600ms (≈100 pași/min).
        // Senzorul raportează un total cumulativ, deci și pașii făcuți cât timp
        // aplicația a fost închisă se creditează la prima citire. ──
        todayActiveDurationMs = ActiveTimeTracker.activeMs(prefs)
        fun creditActiveTime(steps: Int) {
            todayActiveDurationMs = ActiveTimeTracker.creditSteps(prefs, steps)
        }
        // Ticker: aduce în UI creditele venite din background (worker-ul de pași).
        val tickerJob = kotlinx.coroutines.SupervisorJob()
        val tickerScope = kotlinx.coroutines.CoroutineScope(
            kotlinx.coroutines.Dispatchers.Main + tickerJob
        )
        tickerScope.launch {
            while (true) {
                kotlinx.coroutines.delay(5_000L)
                todayActiveDurationMs = ActiveTimeTracker.activeMs(prefs)
            }
        }
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                val totalSteps = event.values[0].toInt()
                if (initialSteps < 0 || totalSteps < initialSteps) {
                    // First read of the day, or the counter reset on device reboot — re-baseline
                    initialSteps = totalSteps
                    prefs.edit().putFloat("initial_steps_${todayKey()}", initialSteps.toFloat()).apply()
                }
                pedometerSteps = (totalSteps - initialSteps).coerceAtLeast(0)
                // Persist today's steps so the home-screen widget can read them
                if (pedometerSteps != lastPersistedSteps) {
                    lastPersistedSteps = pedometerSteps
                    preferencesManager.setTodaySteps(pedometerSteps)
                }
                // Congratulation notification when the daily step goal is reached (once per day).
                // Uses the same combined total as the dashboard (GPS route estimate + pedometer).
                val combinedSteps = if (GpsTrackingState.isTracking || GpsTrackingState.isPaused) {
                    maxOf(todayStepsEstimate, pedometerSteps)
                } else {
                    todayStepsEstimate + pedometerSteps
                }
                StepGoalNotifier.notifyIfGoalReached(context, combinedSteps, stepGoal)
                // Timp Activ: credităm diferența de pași, inclusiv ce s-a
                // acumulat cât timp aplicația nu a fost deschisă.
                val now = System.currentTimeMillis()
                creditActiveTime(pedometerSteps)
                // Refresh the steps widget at most once a minute
                if (now - lastWidgetBroadcast > 60_000L) {
                    lastWidgetBroadcast = now
                    refreshStepsWidget()
                }
            }
            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }

        if (stepCounter != null) {
            sensorManager.registerListener(listener, stepCounter, SensorManager.SENSOR_DELAY_UI)
        }

        onDispose {
            // Creditarea e incrementala (la fiecare pas), deci nu rămâne restanță.
            tickerJob.cancel()
            sensorManager.unregisterListener(listener)
        }
        }
    }

    val totalSteps by remember(todayStepsEstimate, pedometerSteps) {
        derivedStateOf {
            val base = if (GpsTrackingState.isTracking || GpsTrackingState.isPaused) {
                // GPS already estimates the current session — don't count the same steps twice
                maxOf(todayStepsEstimate, pedometerSteps)
            } else {
                todayStepsEstimate + pedometerSteps
            }
            base.coerceIn(0, 99999)
        }
    }

    // Live GPS cardio totals — while tracking, the home page shows saved + current session values
    LaunchedEffect(Unit) {
        var wasGpsSessionActive = false
        while (true) {
            val sessionActive = GpsTrackingState.isTracking || GpsTrackingState.isPaused
            if (sessionActive) {
                wasGpsSessionActive = true
                val liveDist = GpsTrackingState.totalDistance
                val liveDur = GpsTrackingState.elapsedTime
                val liveCal = liveDist * cardioCalPerKm(GpsTrackingState.activityType)
                val liveSteps = GpsTrackingState.estimatedSteps
                todayCardioDistance = savedTodayCardioDistance + liveDist
                todayCardioDuration = savedTodayCardioDuration + liveDur
                todayCardioCalories = savedTodayCardioCalories + liveCal
                todayStepsEstimate = (savedTodayStepsEstimate + liveSteps).coerceIn(0, 99999)
            } else {
                if (wasGpsSessionActive) {
                    wasGpsSessionActive = false
                    // Session ended (saved or cancelled) — refresh the saved baseline from the DB
                    withContext(kotlinx.coroutines.Dispatchers.IO) {
                        try {
                            val db = AppDatabase.getDatabase(context)
                            val cal = java.util.Calendar.getInstance()
                            cal.set(java.util.Calendar.HOUR_OF_DAY, 0)
                            cal.set(java.util.Calendar.MINUTE, 0)
                            cal.set(java.util.Calendar.SECOND, 0)
                            cal.set(java.util.Calendar.MILLISECOND, 0)
                            val dayStart = cal.timeInMillis
                            val summary = db.cardioRouteDao().getTodaySummary(userId, dayStart, System.currentTimeMillis())
                            savedTodayCardioDistance = summary?.totalDistance ?: 0.0
                            savedTodayCardioDuration = summary?.totalDuration ?: 0L
                            savedTodayCardioCalories = summary?.totalCalories ?: 0.0
                            savedTodayStepsEstimate = (savedTodayCardioDistance * 1312).toInt().coerceIn(0, 99999)
                            // Persist the baseline so the home-screen widget shows the same numbers
                            preferencesManager.setTodayCardioBaseline(
                                savedTodayCardioDistance,
                                savedTodayCardioDuration,
                                savedTodayCardioCalories
                            )
                        } catch (_: Exception) {}
                    }
                    // Refresh the steps widget after the session ends
                    refreshStepsWidget()
                }
                todayCardioDistance = savedTodayCardioDistance
                todayCardioDuration = savedTodayCardioDuration
                todayCardioCalories = savedTodayCardioCalories
                todayStepsEstimate = savedTodayStepsEstimate
            }
            delay(1000)
        }
    }

    LaunchedEffect(isLoggedIn, userId) {
        if (isLoggedIn && userId != "local_user") {
            kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                while (true) {
                    try {
                        val db = AppDatabase.getDatabase(context)
                        val requests = SocialRepository(db).getIncomingRequests(userId)
                        pendingRequestsCount = requests.size
                    } catch (_: Exception) {}
                    kotlinx.coroutines.delay(30000)
                }
            }
        }
    }

    // Sync Workout Plans from Firestore (created on web)
    LaunchedEffect(isLoggedIn, userId) {
        if (isLoggedIn && userId != "local_user") {
            kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                try {
                    val firestore = com.google.firebase.firestore.FirebaseFirestore.getInstance()
                    val doc = firestore.collection("users").document(userId).get().await()
                    if (doc.exists()) {
                        @Suppress("UNCHECKED_CAST")
                        val plansData = doc.get("plans") as? List<Map<String, Any>> ?: emptyList()
                        val planDao = AppDatabase.getDatabase(context).workoutPlanDao()
                        val exerciseDao = AppDatabase.getDatabase(context).workoutPlanExerciseDao()
                        val existingPlans = planDao.getAllForUser(userId)
                        val existingNames = existingPlans.map { it.name }.toSet()

                        for (planMap in plansData) {
                            val planName = planMap["name"] as? String ?: continue
                            if (planName in existingNames) continue // already exists locally

                            val newPlanId = planDao.insert(
                                WorkoutPlanEntity(
                                    userId = userId,
                                    name = planName,
                                    description = planMap["description"] as? String ?: "",
                                    daysPerWeek = (planMap["days"] as? Number)?.toInt() ?: 3,
                                    createdAt = System.currentTimeMillis(),
                                    updatedAt = System.currentTimeMillis()
                                )
                            )

                            @Suppress("UNCHECKED_CAST")
                            val exercises = planMap["exercises"] as? List<Map<String, Any>> ?: emptyList()
                            val exerciseEntities = exercises.mapIndexed { idx, ex ->
                                WorkoutPlanExerciseEntity(
                                    planId = newPlanId,
                                    exerciseName = ex["name"] as? String ?: "",
                                    muscleGroup = ex["muscle"] as? String ?: "",
                                    equipment = ex["equipment"] as? String ?: "",
                                    sets = (ex["sets"] as? Number)?.toInt() ?: 3,
                                    targetReps = (ex["reps"] as? Number)?.toInt() ?: 10,
                                    targetWeight = (ex["weight"] as? Number)?.toDouble() ?: 0.0,
                                    orderIndex = idx,
                                    updatedAt = System.currentTimeMillis()
                                )
                            }
                            if (exerciseEntities.isNotEmpty()) {
                                exerciseDao.insertAll(exerciseEntities)
                            }
                        }
                    }
                } catch (e: Exception) {
                    android.util.Log.e("KINETIC", "Firestore plans sync failed: ${e.message}")
                }
            }
        }
    }

    LaunchedEffect(badgeCheckTrigger) {
        if (badgeCheckTrigger > 0 && userId != "local_user") {
            kotlinx.coroutines.Dispatchers.IO.let { dispatcher ->
                kotlinx.coroutines.withContext(dispatcher) {
                    try {
                        val db = AppDatabase.getDatabase(context)
                        val sm = StreakManager(db)
                        sm.recordWorkout(userId)
                        val be = BadgeEngine(db)
                        val newBadges = be.checkAndAward(userId)
                        if (newBadges.isNotEmpty()) {
                            newBadgeNotifications = newBadges
                            reloadToken++
                        }
                    } catch (_: Exception) { }
                }
            }
        }
    }

    LaunchedEffect(newBadgeNotifications) {
        if (newBadgeNotifications.isNotEmpty()) {
            val badgeNames = newBadgeNotifications.joinToString(", ") { key ->
                LanguageManager.getTranslatedBadge(key).title.ifEmpty { key }
            }
            snackbarHostState.showSnackbar("\uD83C\uDFC6 $badgeNames")
            for (badgeKey in newBadgeNotifications) {
                val badge = LanguageManager.getTranslatedBadge(badgeKey)
                AchievementReceiver.showAchievement(context, badge.title, badge.description)
            }
            newBadgeNotifications = emptyList()
        }
    }

    LaunchedEffect(xpToastMsg) {
        if (xpToastMsg.isNotBlank()) {
            snackbarHostState.showSnackbar(xpToastMsg)
            xpToastMsg = ""
        }
    }

    if (showRankUp) {
        val p = appPalette(isDark)
        val tierAccent = when {
            rankUpName.equals("Fitness Legend", ignoreCase = true) -> Ember
            rankUpName.equals("Champion", ignoreCase = true) -> TanGoldDial
            rankUpName.equals("Elite", ignoreCase = true) -> BadgeTierAqua
            rankUpName.equals("Pro Athlete", ignoreCase = true) -> BadgeTierGold
            else -> p.ts
        }
        val scale = remember { androidx.compose.animation.core.Animatable(0.6f) }
        // Shine effect: o bandă de lumină traversează insigna, în buclă.
        val shineTransition = rememberInfiniteTransition(label = "rankShine")
        val shinePos by shineTransition.animateFloat(
            initialValue = -1.2f,
            targetValue = 2.2f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 2400, easing = androidx.compose.animation.core.LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "rankShinePos"
        )
        LaunchedEffect(Unit) {
            scale.animateTo(1f, animationSpec = androidx.compose.animation.core.spring(dampingRatio = 0.6f, stiffness = 400f))
        }
        androidx.compose.ui.window.Dialog(onDismissRequest = { showRankUp = false }) {
            Column(
                modifier = Modifier
                    .graphicsLayer { scaleX = scale.value; scaleY = scale.value; alpha = scale.value.coerceIn(0f, 1f) }
                    .clip(RoundedCornerShape(24.dp))
                    .background(p.cr)
                    .border(2.dp, tierAccent, RoundedCornerShape(24.dp))
                    .padding(28.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(modifier = Modifier.size(128.dp)) {
                    Image(
                        painter = painterResource(id = rankDrawableRes(rankUpName)),
                        contentDescription = rankUpName,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .drawBehind {
                                val band = size.width * 0.42f
                                val x = shinePos * (size.width + band * 2f) - band
                                drawRect(
                                    brush = Brush.linearGradient(
                                        colors = listOf(
                                            Color.Transparent,
                                            Color.White.copy(alpha = 0.65f),
                                            Color.Transparent
                                        ),
                                        start = Offset(x, 0f),
                                        end = Offset(x + band, size.height)
                                    )
                                )
                            }
                    )
                }
                Spacer(Modifier.height(12.dp))
                Text(strings.rankUpTitle, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = p.tp)
                Spacer(Modifier.height(4.dp))
                Text(rankUpName, fontSize = 18.sp, fontWeight = FontWeight.SemiBold, color = tierAccent)
                Spacer(Modifier.height(8.dp))
                Text(String.format(strings.rankUpSubtitle, rankUpName), fontSize = 13.sp, color = p.ts, textAlign = TextAlign.Center)
                Spacer(Modifier.height(4.dp))
                Text(strings.rankUpBody, fontSize = 12.sp, color = p.ts, textAlign = TextAlign.Center)
                Spacer(Modifier.height(16.dp))
                Button(
                    onClick = { showRankUp = false },
                    colors = ButtonDefaults.buttonColors(containerColor = tierAccent),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(strings.rankUpButton, color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    LaunchedEffect(reloadToken, userId) {
        kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            try {
                val db = AppDatabase.getDatabase(context)
                val prefs = PreferencesManager(context, userProfileManager)
                val syncRepo = SyncRepository(db, NetworkClient.api, prefs)
                val bm = BiometricManager(db, syncRepo)
                val latest = bm.getLatest(userId)
                lastBiometric = latest
                allBiometrics = bm.getAll(userId)
                weeksSinceMeasurement = if (latest != null) {
                    val diffMs = System.currentTimeMillis() - latest.timestamp
                    (diffMs / (7L * 24 * 60 * 60 * 1000)).toInt()
                } else -1
                val fm = FoodManager(db, syncRepo)
                foodEntries = fm.getRecent(userId, 100)
            } catch (_: Exception) { }
        }
    }

    LaunchedEffect(reloadToken, onDashboard, userId) {
        kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
          try {
            val db = AppDatabase.getDatabase(context)
            val cal = java.util.Calendar.getInstance()
            cal.set(java.util.Calendar.HOUR_OF_DAY, 0)
            cal.set(java.util.Calendar.MINUTE, 0)
            cal.set(java.util.Calendar.SECOND, 0)
            cal.set(java.util.Calendar.MILLISECOND, 0)
            val dayStart = cal.timeInMillis
            val dayEnd = System.currentTimeMillis()
            cal.timeInMillis = dayStart
            cal.set(java.util.Calendar.DAY_OF_WEEK, cal.firstDayOfWeek)
            val weekStart = cal.timeInMillis
            cal.add(java.util.Calendar.WEEK_OF_YEAR, 1)
            val weekEnd = cal.timeInMillis

            weeklyTotalKg = db.antrenamentDao().getTotalVolume(userId, weekStart, weekEnd) ?: 0.0
            val mostFrequent = db.exercitiuDao().getMostFrequentExercise(userId, weekStart, weekEnd)
            weeklyTopExercise = mostFrequent?.numeExercitiu

            val weekWorkouts = db.antrenamentDao().getWorkoutsInPeriod(userId, weekStart, weekEnd)
            weekWorkoutCount = weekWorkouts.size
            weekVolume = weekWorkouts.sumOf { it.totalWeight }
            weekWorkoutDurationMs = weekWorkouts.sumOf { it.durationMs }

            val lastWeekStart = weekStart - 7L * 24 * 60 * 60 * 1000
            val lastWeekEnd = weekStart
            val lastWeekWorkouts = db.antrenamentDao().getWorkoutsInPeriod(userId, lastWeekStart, lastWeekEnd)
            lastWeekWorkoutCount = lastWeekWorkouts.size
            lastWeekVolume = lastWeekWorkouts.sumOf { it.totalWeight }

            val todayWorkouts = db.antrenamentDao().getWorkoutsInPeriod(userId, dayStart, dayEnd)
            todayVolume = todayWorkouts.sumOf { it.totalWeight }
            if (todayWorkouts.isNotEmpty()) {
                val allTodayExercises = db.exercitiuDao().getForAntrenaments(todayWorkouts.map { it.id })
                todayExercises = allTodayExercises.map { it.numeExercitiu }.distinct()
            } else {
                todayExercises = emptyList()
            }

            val prs = db.personalRecordDao().getAllForUser(userId)
            lastPR = prs.firstOrNull()
            allRecentPRs = prs.take(5)

            val cal3 = java.util.Calendar.getInstance()
            cal3.timeInMillis = System.currentTimeMillis()
            cal3.add(java.util.Calendar.DAY_OF_YEAR, -365)
            val yearAgo = cal3.timeInMillis
            allExerciseNames = db.exercitiuDao().getDistinctExerciseNames(userId, yearAgo, System.currentTimeMillis())

            recoveryMap = AntrenamentRepository(db).getToateRecuperarile(userId).toMap()

            val streakEntity = db.streakDao().getForUser(userId)
            currentStreak = streakEntity?.currentStreak ?: 0
            bestStreak = streakEntity?.bestStreak ?: 0

            val userBadges = db.userBadgeDao().getForUser(userId)
            badgeCount = userBadges.size
            val allBadges = db.badgeDao().getAll()
            val badgeMap = allBadges.associateBy { it.key }
            recentBadges = userBadges.mapNotNull { badgeMap[it.badgeKey] }

            totalAllWorkouts = db.antrenamentDao().countForUser(userId)
            if (reloadToken == 0) totalXp = totalAllWorkouts * 100

            totalAllVolume = db.antrenamentDao().sumVolumeForUser(userId)

            val cardioSummary = db.cardioRouteDao().getTodaySummary(userId, dayStart, dayEnd)
            savedTodayCardioDistance = cardioSummary?.totalDistance ?: 0.0
            savedTodayCardioDuration = cardioSummary?.totalDuration ?: 0L
            savedTodayCardioCalories = cardioSummary?.totalCalories ?: 0.0
            savedTodayStepsEstimate = (savedTodayCardioDistance * 1312).toInt().coerceIn(0, 99999)
            // Persist the baseline so the home-screen widget shows the same numbers
            preferencesManager.setTodayCardioBaseline(
                savedTodayCardioDistance,
                savedTodayCardioDuration,
                savedTodayCardioCalories
            )
          } catch (_: Exception) { }
        }
    }

    // Auto-refresh recovery la fiecare minut ca bara sa ajunga la 100% cand trece timpul
    LaunchedEffect(userId) {
        while (true) {
            kotlinx.coroutines.delay(60_000)
            try {
                val db = AppDatabase.getDatabase(context)
                recoveryMap = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                    AntrenamentRepository(db).getToateRecuperarile(userId).toMap()
                }
            } catch (_: Exception) { }
        }
    }

    val notificationPermissionLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.RequestPermission()
    ) { _ -> }

    var pendingCameraTarget by remember { mutableStateOf(NavTarget.BARCODE_SCANNER) }
    val cameraPermissionLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            navigateTo(pendingCameraTarget)
        }
    }

    LaunchedEffect(isLoggedIn) {
        if (isLoggedIn) {
            val notifPerm = android.Manifest.permission.POST_NOTIFICATIONS
            val cameraPerm = android.Manifest.permission.CAMERA
            if (androidx.core.content.ContextCompat.checkSelfPermission(context, notifPerm) != android.content.pm.PackageManager.PERMISSION_GRANTED) {
                notificationPermissionLauncher.launch(notifPerm)
            }
        }
    }

    val exportCsvLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.CreateDocument("text/csv")
    ) { uri ->
        uri?.let {
            context.contentResolver.openOutputStream(it)?.use { os ->
                scope.launch {
                    val db = AppDatabase.getDatabase(context)
                    val workouts = db.antrenamentDao().getAllForUser(userId)
                    val exercises = mutableMapOf<Long, List<ExercitiuEntity>>()
                    for (w in workouts) {
                        exercises[w.id] = db.exercitiuDao().getForAntrenament(w.id)
                    }
                    os.bufferedWriter().use { w ->
                        w.write("Date,Group,Exercise,Set,WeightKg,Reps")
                        w.newLine()
                        val sdf = java.text.SimpleDateFormat("yyyy-MM-dd HH:mm", java.util.Locale.getDefault())
                        for (aw in workouts) {
                            val exList = exercises[aw.id] ?: emptyList()
                            for (ex in exList) {
                                w.write("${sdf.format(java.util.Date(aw.data))},${aw.grupaMusculara},${ex.numeExercitiu},${ex.setIndex + 1},${ex.greutateKg},${ex.repetari}")
                                w.newLine()
                            }
                        }
                    }
                }
            }
        }
    }

    val importCsvLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.OpenDocument()
    ) { uri ->
        uri?.let {
            val importer = CsvImporter(context)
            val sessions = importer.importWorkouts(it)
            val repo = AntrenamentRepository(AppDatabase.getDatabase(context))
            scope.launch {
                for (session in sessions) {
                    for (ex in session.exercitii) {
                        repo.salveazaAntrenamentSimple(userId, session.grupaMusculara, ex.numeExercitiu, ex.seturi, "")
                    }
                }
            }
            reloadToken++
        }
    }

    val authManager = remember { AuthManager(context) }
    val loginHandler = remember { LoginHandler(context, preferencesManager, userProfileManager, authManager, scope) }
    var googleSignInError by remember { mutableStateOf<String?>(null) }

    val googleSignInClient = remember {
        val clientId = preferencesManager.getGoogleOAuthClientId()
            .ifBlank { context.getString(R.string.default_web_client_id) }
        if (clientId.isNotBlank()) {
            val gso = com.google.android.gms.auth.api.signin.GoogleSignInOptions.Builder(com.google.android.gms.auth.api.signin.GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestIdToken(clientId)
                .requestEmail()
                .build()
            com.google.android.gms.auth.api.signin.GoogleSignIn.getClient(context, gso)
        } else null
    }

    val performLogout: () -> Unit = {
        preferencesManager.setLoggedIn(false)
        preferencesManager.setLoginMethod("")
        try { authManager.signOut() } catch (_: Exception) {}
        try { googleSignInClient?.signOut() } catch (_: Exception) {}
        isLoggedIn = false
        reloadToken++
    }

    val googleSignInLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val task = com.google.android.gms.auth.api.signin.GoogleSignIn.getSignedInAccountFromIntent(result.data)
        try {
            val account = task.getResult(com.google.android.gms.common.api.ApiException::class.java)
            val idToken = account?.idToken
            if (idToken != null) {
                kotlinx.coroutines.MainScope().launch {
                    val authResult = loginHandler.loginWithGoogle(idToken)
                    authResult.onSuccess {
                        isLoggedIn = true
                    }.onFailure {
                        googleSignInError = it.message
                    }
                }
            }
        } catch (e: Exception) {
            googleSignInError = e.message
        }
    }

    val facebookSignInLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.StartActivityForResult()
    ) { result ->
        // Facebook login callback - handled via CallbackManager
    }

    // MFA — pop-up afișat după înregistrare și înainte de onboarding. Dialogul are
    // fereastră proprie, deci se suprapune peste ecranul de onboarding.
    if (showMfaPrompt) {
        MfaEnrollmentDialog(
            language = currentLanguage,
            onDismiss = {
                preferencesManager.setMfaPromptDone(true)
                showMfaPrompt = false
            }
        )
    }

    // Onboarding — shown after sign-up or when onboarding hasn't been completed yet.
    if (showOnboarding) {
        OnboardingScreen(
            strings = strings,
            onProfileComplete = { profile ->
                preferencesManager.setFitnessGoal(profile.goal)
                preferencesManager.setExperienceLevel(profile.experience)
                preferencesManager.setEquipmentAvailable(profile.equipment)
                preferencesManager.setSessionsPerWeek(profile.sessionsPerWeek)
                preferencesManager.setPhysicalLimitations(profile.limitations)
                preferencesManager.setSelectedMuscleGroups(profile.selectedGroups)
                preferencesManager.setUserAge(profile.age)
                preferencesManager.setUserGender(profile.gender)
                preferencesManager.setActivityLevel(profile.activityLevel)
                preferencesManager.setUserWeight(profile.weight)
                preferencesManager.setUserHeight(profile.height)
                preferencesManager.setOnboardingComplete(true)
                preferencesManager.setWorkoutStartDate(java.time.LocalDate.now())
                preferencesManager.setLoggedIn(true)
                preferencesManager.setAutoDeloadEnabled(false)
                showOnboarding = false
                isLoggedIn = true
                // Save to Firestore for cross-device restoration
                val uid = userProfileManager.getOwnUserId()
                kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.IO).launch {
                    try {
                        FirestoreHelper().saveOnboarding(
                            userId = uid,
                            goal = profile.goal,
                            experience = profile.experience,
                            equipment = profile.equipment,
                            sessionsPerWeek = profile.sessionsPerWeek,
                            limitations = profile.limitations,
                            muscleGroups = profile.selectedGroups
                        )
                    } catch (_: Exception) {}
                    try {
                        FirestoreHelper().saveBodyMetrics(
                            userId = uid,
                            weightKg = profile.weight.toDouble(),
                            heightCm = profile.height.toDouble()
                        )
                    } catch (_: Exception) {}
                    try {
                        val age = profile.age
                        val gender = profile.gender
                        val activityLevel = profile.activityLevel
                        FirestoreHelper().saveSettings(uid, mapOf(
                            "userAge" to age,
                            "userGender" to gender,
                            "activityLevel" to activityLevel
                        ))
                    } catch (_: Exception) {}
                }
            }
        )
        return
    }

    if (!isLoggedIn) {
        val isDark = when (currentThemeMode) {
            ThemeMode.DARK -> true
            ThemeMode.LIGHT -> false
            ThemeMode.SYSTEM -> androidx.compose.foundation.isSystemInDarkTheme()
        }
        LoginScreen(
            strings = strings,
            isDark = isDark,
            error = googleSignInError,
            isGoogleAvailable = googleSignInClient != null,
            isFacebookAvailable = false,
            isAppleAvailable = true,
            rememberMe = preferencesManager.isRememberMe(),
            onRememberMeChange = { preferencesManager.setRememberMe(it) },
            onEmailLogin = { email, password ->
                kotlinx.coroutines.MainScope().launch {
                    loginHandler.loginWithEmail(email, password).onSuccess {
                        isLoggedIn = true
                    }.onFailure { err ->
                        if (err is AuthManager.AuthException && err.code == "mfa_required") {
                            // Parola e corectă, dar contul are MFA: cerem codul.
                            googleSignInError = null
                            mfaLoginCode = ""
                            mfaLoginError = null
                            showMfaLoginPrompt = true
                        } else {
                            googleSignInError = err.message
                        }
                    }
                }
            },
            onGoogleLogin = {
                googleSignInError = null
                googleSignInClient?.signInIntent?.let { intent ->
                    googleSignInLauncher.launch(intent)
                }
            },
            onFacebookLogin = {
                googleSignInError = "Facebook login is not yet configured."
            },
            onAppleLogin = {
                googleSignInError = null
                val activity = context as? android.app.Activity
                if (activity == null) {
                    googleSignInError = "Apple login is not available right now."
                } else {
                    // Apple nu are SDK oficial pe Android: Firebase deschide fluxul web
                    // (necesită providerul Apple activat în Firebase + Service ID/cheie Apple).
                    val provider = com.google.firebase.auth.OAuthProvider.newBuilder("apple.com").build()
                    com.google.firebase.auth.FirebaseAuth.getInstance()
                        .startActivityForSignInWithProvider(activity, provider)
                        .addOnSuccessListener {
                            kotlinx.coroutines.MainScope().launch {
                                loginHandler.loginWithApple().onSuccess {
                                    isLoggedIn = true
                                }.onFailure {
                                    googleSignInError = it.message
                                }
                            }
                        }
                        .addOnFailureListener { e ->
                            googleSignInError = e.message ?: "Apple login failed."
                        }
                }
            },
            onGuestLogin = {
                kotlinx.coroutines.MainScope().launch {
                    loginHandler.loginAsGuest().onSuccess {
                        isLoggedIn = true
                    }.onFailure {
                        googleSignInError = it.message
                    }
                }
            },
            onSignUpClick = { showSignUp = true },
            onLanguageClick = { showLanguageDialog = true },
            onForgotPassword = { email ->
                if (email.isBlank()) {
                    googleSignInError = "Please enter your email address"
                } else {
                    kotlinx.coroutines.MainScope().launch {
                        authManager.sendPasswordResetEmail(email).onSuccess {
                            googleSignInError = "Password reset email sent. Check your inbox."
                        }.onFailure {
                            googleSignInError = it.message
                        }
                    }
                }
            }
        )

        if (showMfaLoginPrompt) {
            MfaSignInDialog(
                language = currentLanguage,
                code = mfaLoginCode,
                error = mfaLoginError,
                onCodeChange = {
                    mfaLoginCode = it
                    mfaLoginError = null
                },
                onCancel = {
                    showMfaLoginPrompt = false
                    authManager.clearPendingMfaChallenge()
                },
                onConfirm = {
                    kotlinx.coroutines.MainScope().launch {
                        loginHandler.completeMfaLogin(mfaLoginCode).onSuccess {
                            showMfaLoginPrompt = false
                            isLoggedIn = true
                        }.onFailure {
                            mfaLoginError = it.message
                        }
                    }
                }
            )
        }

        if (showSignUp) {
            val isDark2 = when (currentThemeMode) {
                ThemeMode.DARK -> true
                ThemeMode.LIGHT -> false
                ThemeMode.SYSTEM -> androidx.compose.foundation.isSystemInDarkTheme()
            }
            SignUpScreen(
                strings = strings,
                isDark = isDark2,
                error = googleSignInError,
                onSignUp = { name, email, password, _, _ ->
                    kotlinx.coroutines.MainScope().launch {
                        googleSignInError = null
                        authManager.signUpWithEmail(email, password).onSuccess { firebaseUser ->
                            authManager.updateDisplayName(name)
                            userProfileManager.createOrUpdateProfile(name = name, userId = firebaseUser.uid)
                            preferencesManager.resetOnboarding()
                            preferencesManager.setLoginMethod("email")
                            // Cont nou: propunem MFA înainte de onboarding (cu skip).
                            preferencesManager.setMfaPromptDone(false)
                            showMfaPrompt = true
                            showOnboarding = true
                        }.onFailure {
                            googleSignInError = it.message
                        }
                    }
                },
                onGoogleSignUp = {},
                onFacebookSignUp = {},
                onLoginClick = { showSignUp = false },
                onLanguageClick = { showLanguageDialog = true },
                emailAlreadyInUseAction = { showSignUp = false }
            )
        }

        if (showLanguageDialog) {
            LanguageSelectionDialog(
                isDark = isDark,
                currentLanguage = currentLanguage,
                strings = strings,
                onSelect = { code ->
                    LanguageManager.saveLanguage(context, code)
                    NotificationChannels.ensureAll(context)
                    currentLanguage = code
                    reloadToken++
                    showLanguageDialog = false
                },
                onDismiss = { showLanguageDialog = false }
            )
        }

        return
    }

    // Back de sistem: NavHost-ul gestionează nativ back pe rutele migrate, deci
    // handler-ul de aici e activ doar pe ecranele legacy (dashboard, GPS, Rest,
    // Stats, Templates, fluxul de antrenament) care încă merg pe flag-uri + stiva.
    BackHandler(enabled = onLegacyScreen) {
        when {
            showMonthlyChallenges -> { closeMonthlyChallenges() }
            showPricing -> { showPricing = false }
            quickExerciseGrupa != null -> {
                if (quickExerciseList.isNotEmpty()) navigateTo(NavTarget.TODAY_WORKOUT)
                quickExerciseGrupa = null; quickExerciseName = null; quickExerciseList = emptyList(); quickExerciseIndex = 0
            }
            showTodayWorkout -> goBack()
            showLanguageDialog -> { showLanguageDialog = false }
            showUnitsDialog -> { showUnitsDialog = false }
            showOnboarding -> { showOnboarding = false }
            showSignUp -> { showSignUp = false }
            showServerDialog -> { showServerDialog = false }
            isWorkoutFlowActive -> workoutNavController.popBackStack()
            showTemplates -> goBack()
            currentPage != null -> goBack()
            currentDashboardTab != 0 -> { currentDashboardTab = 0; navbarTab = 0 }
            drawerState.isOpen -> { /* let drawer close itself */ }
        }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
                DrawerMenu(
                    profileName = profileName,
                    profilePhotoUri = profilePhoto,
                    profilePhotoVersion = profilePhotoVersion,
                    userId = userId,
                    shortId = userShortId,
                    currentPage = routeDrawerPage ?: currentPage,
                    isLbs = isLbs,
                    isDark = isDark,
                    currentLanguage = currentLanguage,
                    badgeCount = badgeCount,
                    currentStreak = currentStreak,
                    pendingRequestsCount = pendingRequestsCount,
                    unreadMessagesCount = unreadMessagesCount,
                    onNavigate = { page ->
                        scope.launch { drawerState.close() }
                        // Provocări lunare nu rămân în spate la navigare din side menu.
                        showMonthlyChallenges = false
                        selectedMonthlyChallengeId = null
                        leaderboardChallengeId = null
                        if (page == DrawerPage.CONTACT) {
                            currentPage = DrawerPage.CONTACT
                        } else if (page == null) {
                            navController.popBackStack("dashboard", inclusive = false)
                            navHistory.clear()
                            navHistory.add(NavTarget.HOME)
                            navigateTo(NavTarget.HOME)
                        } else {
                            val target = when (page) {
                                DrawerPage.CONTACT -> NavTarget.HOME
                                DrawerPage.STATS -> NavTarget.STATS
                                DrawerPage.CALENDAR -> NavTarget.CALENDAR
                                DrawerPage.FOOD_JOURNAL -> NavTarget.FOOD_JOURNAL
                                DrawerPage.AI_TRAINER -> NavTarget.AI_TRAINER
                                DrawerPage.FRIENDS -> NavTarget.FRIENDS
                                DrawerPage.GPS_CARDIO -> NavTarget.GPS_CARDIO
                                DrawerPage.REST_DAYS -> NavTarget.REST_DAYS
                                DrawerPage.STRENGTH_TOOLS -> NavTarget.STRENGTH_TOOLS
                                DrawerPage.WORKOUT_ANALYTICS -> NavTarget.WORKOUT_ANALYTICS
                                DrawerPage.SAVED_EXERCISES -> NavTarget.SAVED_EXERCISES
                                DrawerPage.WEIGHT_GOAL -> NavTarget.WEIGHT_GOAL
                                DrawerPage.BODY_FAT_CALCULATOR -> NavTarget.BODY_FAT_CALCULATOR
                                DrawerPage.TOOLS -> NavTarget.TOOLS
                                DrawerPage.MESSAGES -> NavTarget.MESSAGES
                                DrawerPage.WORKOUT_PLANS -> NavTarget.WORKOUT_PLANS
                            }
                            if (page != DrawerPage.CONTACT) navigateTo(target)
                        }
                    },
                    onExportCsv = {
                        exportCsvLauncher.launch("kinetic_export.csv")
                    },
                    onImportCsv = {
                        importCsvLauncher.launch(arrayOf("text/csv", "text/comma-separated-values", "text/*"))
                    },
                    onLogout = {
                        performLogout()
                    },
                    onLanguageSelected = { code ->
                        LanguageManager.saveLanguage(context, code)
                        NotificationChannels.ensureAll(context)
                        currentLanguage = code
                        reloadToken++
                    },
                    onOpenLanguageDialog = { showLanguageDialog = true },
                    onOpenUnitsDialog = { showUnitsDialog = true },
                    strings = strings,
                    onClose = { scope.launch { drawerState.close() } },
                    onToggleTheme = {
                        val newMode = if (isDark) ThemeMode.LIGHT else ThemeMode.DARK
                        preferencesManager.setThemeMode(newMode)
                        currentThemeMode = newMode
                        onThemeChanged(newMode)
                    },
                    onOpenServerSettings = { showServerDialog = true },
                    onOpenPricing = { showPricing = true },
                    isPremium = subscription.isPremium || AdminManager.isAdmin(userEmail),
                    onOpenAdmin = {
                        scope.launch { drawerState.close() }
                        navController.navigate("admin")
                    }
                )
            }
        ) {
        // PiP activ pe GPS Cardio: randăm doar harta, fără Scaffold/bottom bar
        if (GpsTrackingState.isInPipMode && currentPage == DrawerPage.GPS_CARDIO) {
            GpsCardioScreen(
                isDark = isDark,
                strings = strings,
                userId = userId,
                onBack = { currentPage = null }
            )
            return@ModalNavigationDrawer
        }

        // Content inside drawer
        val p = appPalette(isDark)
        val surfaceBg = p.bg
        val textPrimary = p.tp
        val textSecondary = p.ts
        val cardBg = p.card
        val accent = p.ac
        val iconBg = if (isDark) IconBackground else LightIconBackground

        if (!subscriptionLoaded) {
            androidx.compose.foundation.layout.Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Transparent),
                contentAlignment = androidx.compose.ui.Alignment.Center
            ) {
                androidx.compose.material3.CircularProgressIndicator(color = accent)
            }
            return@ModalNavigationDrawer
        }

        CompositionLocalProvider(
            LocalKineticHeader provides KineticHeaderController(
                isDark = isDark,
                onOpenMenu = { scope.launch { drawerState.open() } },
                pendingRequestsCount = pendingRequestsCount,
                hasUnreadMessages = unreadMessagesCount > 0
            )
        ) {
        Scaffold(
            containerColor = Color.Transparent,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
        ) { paddingValues ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .animateContentSize(tween(300))
            ) {
                // ═══ NavHost top-level: ecranele migrate din sistemul pe flag-uri ═══
                // "dashboard" nu randează nimic — ecranul dashboard (și ecranele legacy
                // rămase: GPS, Rest Days, Stats, Templates, fluxul de workout) se randează
                // prin chain-ul dedesubt, doar când ruta activă e "dashboard".
                NavHost(
                    navController = navController,
                    startDestination = "dashboard",
                    modifier = Modifier.fillMaxSize()
                ) {
                    composable("dashboard") { }
                    composable("about") {
                        AboutScreen(isDark = isDark, strings = strings, onBack = { navController.popBackStack() })
                    }
                    composable("contact") {
                        ContactScreen(isDark = isDark, strings = strings, onBack = { navController.popBackStack() })
                    }
                    composable("admin") {
                        AdminScreen(isDark = isDark, strings = strings, onBack = { navController.popBackStack() })
                    }
                    composable("calendar") {
                        CalendarWorkoutScreen(
                            isDark = isDark,
                            onBackClick = { navController.popBackStack() },
                            onMenuClick = { scope.launch { drawerState.open() } },
                            onWorkoutDeleted = { reloadToken++ },
                            userId = userId
                        )
                    }
                    composable("biometric_input") {
                        if (subscription.hasAccess(PremiumFeature.BIOMETRICS, userEmail)) {
                            BiometricInputScreen(
                                isDark = isDark,
                                strings = strings,
                                latestEntry = lastBiometric,
                                onSave = { weight, bf, waist, hips, thighs, chest, arms ->
                                    scope.launch {
                                        kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                                            val db = AppDatabase.getDatabase(context)
                                            val prefs = PreferencesManager(context, userProfileManager)
                                            val syncRepo = SyncRepository(db, NetworkClient.api, prefs)
                                            val bm = BiometricManager(db, syncRepo)
                                            bm.saveEntry(userId, weight, bf, waist, hips, thighs, chest, arms)
                                            // Update user weight in preferences
                                            prefs.setUserWeight(weight.toFloat())
                                            lastBiometric = bm.getLatest(userId)
                                            allBiometrics = bm.getAll(userId)
                                            weeksSinceMeasurement = bm.getWeeksSinceLastMeasurement(userId)
                                        }
                                    }
                                    navController.popBackStack()
                                    reloadToken++
                                },
                                onBack = { navController.popBackStack() }
                            )
                        } else {
                            LockedFeatureScreen(
                                feature = PremiumFeature.BIOMETRICS,
                                featureLabel = strings.biometricTracking,
                                strings = strings,
                                isAdReady = gymApp?.adUnlockManager?.isAdReady() == true,
                                onWatchAd = { watchAdToUnlock(PremiumFeature.BIOMETRICS) },
                                onUpgrade = { showPricing = true },
                                onBack = { navController.popBackStack() }
                            )
                        }
                    }
                    composable("biometric_charts") {
                        if (subscription.hasAccess(PremiumFeature.BIOMETRICS, userEmail)) {
                            BiometricChartScreen(
                                isDark = isDark,
                                strings = strings,
                                entries = allBiometrics,
                                onDelete = { entry ->
                                    scope.launch {
                                        kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                                            val db = AppDatabase.getDatabase(context)
                                            val prefs = PreferencesManager(context, userProfileManager)
                                            val syncRepo = SyncRepository(db, NetworkClient.api, prefs)
                                            val bm = BiometricManager(db, syncRepo)
                                            bm.delete(entry)
                                            lastBiometric = bm.getLatest(userId)
                                            allBiometrics = bm.getAll(userId)
                                            weeksSinceMeasurement = bm.getWeeksSinceLastMeasurement(userId)
                                        }
                                    }
                                },
                                onBack = { navController.popBackStack() }
                            )
                        } else {
                            LockedFeatureScreen(
                                feature = PremiumFeature.BIOMETRICS,
                                featureLabel = strings.biometricTracking,
                                strings = strings,
                                isAdReady = gymApp?.adUnlockManager?.isAdReady() == true,
                                onWatchAd = { watchAdToUnlock(PremiumFeature.BIOMETRICS) },
                                onUpgrade = { showPricing = true },
                                onBack = { navController.popBackStack() }
                            )
                        }
                    }
                    composable("foodjournal") {
                        if (!subscription.hasAccess(PremiumFeature.FOOD_JOURNAL, userEmail)) {
                            LockedFeatureScreen(
                                feature = PremiumFeature.FOOD_JOURNAL,
                                featureLabel = strings.foodJournal,
                                strings = strings,
                                isAdReady = gymApp?.adUnlockManager?.isAdReady() == true,
                                onWatchAd = { watchAdToUnlock(PremiumFeature.FOOD_JOURNAL) },
                                onUpgrade = { showPricing = true },
                                onBack = { navController.popBackStack() }
                            )
                        } else {
                        FoodJournalScreen(
                            isDark = isDark,
                            strings = strings,
                            entries = foodEntries,
                            onDelete = { entry ->
                                scope.launch {
                                    kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                                        val db = AppDatabase.getDatabase(context)
                                        val fm = FoodManager(db)
                                        fm.delete(entry)
                                        foodEntries = fm.getAll(userId)
                                    }
                                }
                            },
                            onScanBarcode = {
                                val cameraPerm = android.Manifest.permission.CAMERA
                                if (androidx.core.content.ContextCompat.checkSelfPermission(context, cameraPerm) == android.content.pm.PackageManager.PERMISSION_GRANTED) {
                                    navController.navigate("food/barcode") { launchSingleTop = true }
                                } else {
                                    pendingCameraTarget = NavTarget.BARCODE_SCANNER
                                    cameraPermissionLauncher.launch(cameraPerm)
                                }
                            },
                            onAddManual = { navController.navigate("food/add") { launchSingleTop = true } },
                            onBack = { navController.popBackStack() },
                            onMenuClick = { scope.launch { drawerState.open() } },
                            userId = userId,
                            onLoggedRecipe = {
                                scope.launch {
                                    kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                                        val db = AppDatabase.getDatabase(context)
                                        foodEntries = FoodManager(db).getAll(userId)
                                    }
                                }
                            },
                            preferencesManager = preferencesManager,
                            onScanPhoto = {
                                val cameraPerm = android.Manifest.permission.CAMERA
                                if (androidx.core.content.ContextCompat.checkSelfPermission(context, cameraPerm) == android.content.pm.PackageManager.PERMISSION_GRANTED) {
                                    navController.navigate("food/scan") { launchSingleTop = true }
                                } else {
                                    pendingCameraTarget = NavTarget.PHOTO_SCAN
                                    cameraPermissionLauncher.launch(cameraPerm)
                                }
                            }
                        )
                        }
                    }
                    composable("food/barcode") {
                        BarcodeScannerScreen(
                            isDark = isDark,
                            strings = strings,
                            onBarcodeScanned = { barcode ->
                                scope.launch {
                                    val product = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                                        OpenFoodFactsApi.getProduct(barcode)
                                    }
                                    pendingFoodProduct = product
                                    navController.navigate("food/add") { launchSingleTop = true }
                                    android.util.Log.d("BarcodeScan", "barcode=$barcode, found=${product.found}, name=${product.name}, cal=${product.calories}")
                                }
                            },
                            onBack = { navController.popBackStack() }
                        )
                    }
                    composable("food/add") {
                        AddFoodScreen(
                            isDark = isDark,
                            strings = strings,
                            prefilledProduct = pendingFoodProduct,
                            onSave = { name, brand, mealType, servingSize, calories, protein, carbs, fat, fiber, servingUnit ->
                                scope.launch {
                                    kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                                        val db = AppDatabase.getDatabase(context)
                                        val prefs = PreferencesManager(context, userProfileManager)
                                        val syncRepo = SyncRepository(db, NetworkClient.api, prefs)
                                        val fm = FoodManager(db, syncRepo)
                                        fm.addFood(
                                            userId = userId,
                                            barcode = pendingFoodProduct?.barcode ?: "",
                                            name = name,
                                            brand = brand,
                                            mealType = mealType,
                                            servingSize = servingSize,
                                            servingUnit = servingUnit,
                                            calories = calories,
                                            proteinG = protein,
                                            carbsG = carbs,
                                            fatG = fat,
                                            fiberG = fiber
                                        )
                                        foodEntries = fm.getAll(userId)
                                        pendingFoodProduct = null
                                    }
                                }
                                navController.popBackStack("foodjournal", inclusive = false)
                            },
                            onBack = { pendingFoodProduct = null; navController.popBackStack() }
                        )
                    }
                    composable("food/scan") {
                        PhotoScanScreen(
                            isDark = isDark,
                            strings = strings,
                            userId = userId,
                            preferencesManager = preferencesManager,
                            onSaved = {
                                scope.launch {
                                    kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                                        val db = AppDatabase.getDatabase(context)
                                        foodEntries = FoodManager(db).getAll(userId)
                                    }
                                }
                                navController.popBackStack("foodjournal", inclusive = false)
                            },
                            onBack = { navController.popBackStack() }
                        )
                    }
                    composable("aitrainer") {
                        if (subscription.hasAccess(PremiumFeature.AI_TRAINER, userEmail)) {
                            val db = remember { AppDatabase.getDatabase(context) }
                            val manager = remember { AiTrainerManager(db) }
                            AiTrainerScreen(
                                aiManager = manager,
                                isDark = isDark,
                                strings = strings,
                                userId = userId,
                                preferencesManager = preferencesManager,
                                onBack = { navController.popBackStack() },
                                onMenuClick = { scope.launch { drawerState.open() } },
                                onOpenMenu = { scope.launch { drawerState.open() } }
                            )
                        } else {
                            LockedFeatureScreen(
                                feature = PremiumFeature.AI_TRAINER,
                                featureLabel = strings.aiTrainer,
                                strings = strings,
                                isAdReady = gymApp?.adUnlockManager?.isAdReady() == true,
                                onWatchAd = { watchAdToUnlock(PremiumFeature.AI_TRAINER) },
                                onUpgrade = { showPricing = true },
                                onBack = { navController.popBackStack() }
                            )
                        }
                    }
                    composable("leaderboard") {
                        LeaderboardScreen(
                            isDark = isDark,
                            isLbs = isLbs,
                            strings = strings,
                            onBackClick = { navController.popBackStack() }
                        )
                    }
                    composable("friends") {
                        if (subscription.hasAccess(PremiumFeature.FRIENDS_SOCIAL, userEmail)) {
                            FriendsScreen(
                                isDark = isDark,
                                isLbs = isLbs,
                                strings = strings,
                                onBackClick = { navController.popBackStack() },
                                onMenuClick = { scope.launch { drawerState.open() } },
                                onOpenLeaderboard = { navController.navigate("leaderboard") { launchSingleTop = true } },
                                onRequestsChanged = { count -> pendingRequestsCount = count },
                                onOpenFriendProfile = { fid -> navController.navigate("friend/$fid") { launchSingleTop = true } }
                            )
                        } else {
                            LockedFeatureScreen(
                                feature = PremiumFeature.FRIENDS_SOCIAL,
                                featureLabel = strings.friends,
                                strings = strings,
                                isAdReady = gymApp?.adUnlockManager?.isAdReady() == true,
                                onWatchAd = { watchAdToUnlock(PremiumFeature.FRIENDS_SOCIAL) },
                                onUpgrade = { showPricing = true },
                                onBack = { navController.popBackStack() }
                            )
                        }
                    }
                    composable("friend/{friendId}") { backStackEntry ->
                        val fid = backStackEntry.arguments?.getString("friendId").orEmpty()
                        FriendProfileScreen(
                            friendId = fid,
                            isDark = isDark,
                            isLbs = isLbs,
                            strings = strings,
                            onBack = { navController.popBackStack() },
                            onMenuClick = { scope.launch { drawerState.open() } },
                            onOpenChallenge = { id ->
                                navController.popBackStack("dashboard", inclusive = false)
                                selectedMonthlyChallengeId = null
                                showMonthlyChallenges = true
                            }
                        )
                    }
                    composable("tools") {
                        ToolsScreen(
                            isDark = isDark,
                            strings = strings,
                            onBack = { navController.popBackStack() },
                            onMenuClick = { scope.launch { drawerState.open() } },
                            onOpenStrength = { navController.navigate("tools/strength") { launchSingleTop = true } },
                            onOpenWeightGoal = { navController.navigate("tools/weightgoal") { launchSingleTop = true } },
                            onOpenBodyFat = { navController.navigate("tools/bodyfat") { launchSingleTop = true } }
                        )
                    }
                    composable("tools/strength") {
                        val plateOk = subscription.hasAccess(PremiumFeature.PLATE_CALCULATOR, userEmail)
                        val rmOk = subscription.hasAccess(PremiumFeature.ONE_RM_CALCULATOR, userEmail)
                        if (!plateOk && !rmOk) {
                            LockedFeatureScreen(
                                feature = PremiumFeature.PLATE_CALCULATOR,
                                featureLabel = strings.strengthTools.ifBlank { "Strength Lab" },
                                strings = strings,
                                isAdReady = gymApp?.adUnlockManager?.isAdReady() == true,
                                onWatchAd = { watchAdToUnlock(PremiumFeature.PLATE_CALCULATOR) },
                                onUpgrade = {
                                    navController.popBackStack("tools", inclusive = false)
                                    showPricing = true
                                },
                                onBack = { navController.popBackStack() }
                            )
                        } else {
                            StrengthToolsScreen(
                                isDark = isDark,
                                strings = strings,
                                plateLocked = !plateOk,
                                oneRmLocked = !rmOk,
                                onUnlock = {
                                    navController.popBackStack("tools", inclusive = false)
                                    showPricing = true
                                },
                                onBack = { navController.popBackStack() },
                                onMenuClick = { scope.launch { drawerState.open() } }
                            )
                        }
                    }
                    composable("tools/weightgoal") {
                        val weightGoalDb = AppDatabase.getDatabase(context)
                        val weightForGoal = if (lastBiometric != null && lastBiometric!!.weightKg > 0) {
                            lastBiometric!!.weightKg
                        } else {
                            preferencesManager.getUserWeight().toDouble()
                        }
                        WeightGoalScreen(
                            isDark = isDark,
                            strings = strings,
                            db = weightGoalDb,
                            userId = userId,
                            latestWeight = weightForGoal,
                            heightCm = preferencesManager.getUserHeight(),
                            bodyFatPercent = lastBiometric?.bodyFatPercent ?: 0.0,
                            waistCm = lastBiometric?.waistCm ?: 0.0,
                            onBack = { navController.popBackStack() },
                            onMenuClick = { scope.launch { drawerState.open() } }
                        )
                    }
                    composable("tools/bodyfat") {
                        val bfcWeight = if (lastBiometric != null && lastBiometric!!.weightKg > 0) {
                            lastBiometric!!.weightKg
                        } else {
                            preferencesManager.getUserWeight().toDouble()
                        }
                        BodyFatCalculatorScreen(
                            isDark = isDark,
                            strings = strings,
                            latestWeight = bfcWeight,
                            heightCm = preferencesManager.getUserHeight(),
                            onBack = { navController.popBackStack() },
                            onMenuClick = { scope.launch { drawerState.open() } }
                        )
                    }
                    composable("messages") {
                        Scaffold(
                            containerColor = Color.Transparent
                        ) { pad ->
                            val msgDao = AppDatabase.getDatabase(context).messageDao()
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(pad)
                            ) {
                                InPageTopActions(
                                    onBack = { navController.popBackStack() },
                                    onMenuClick = { scope.launch { drawerState.open() } },
                                    extraActions = {
                                        if (unreadMessagesCount > 0) {
                                            IconButton(onClick = { scope.launch { msgDao.markAllAsRead() } }) {
                                                Icon(Icons.Default.MarkEmailRead, strings.markAllRead, tint = accent, modifier = Modifier.size(22.dp))
                                            }
                                        }
                                        if (messagesCount > 0) {
                                            IconButton(onClick = { messagesClearAllTrigger++ }) {
                                                Icon(Icons.Default.DeleteSweep, strings.clearAll, tint = appPalette(isDark).rs, modifier = Modifier.size(22.dp))
                                            }
                                        }
                                    }
                                )
                                Box(modifier = Modifier.fillMaxWidth().weight(1f)) {
                                MessagesScreen(
                                    messageDao = msgDao,
                                    isDark = isDark,
                                    strings = strings,
                                    clearAllTrigger = messagesClearAllTrigger,
                                    onOpenStats = { navigateTo(NavTarget.STATS) },
                                    onOpenTodayWorkout = { navigateTo(NavTarget.TODAY_WORKOUT) },
                                    onRetrySync = {
                                        kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                                            try {
                                                val db = AppDatabase.getDatabase(context)
                                                val prefs = PreferencesManager(context, userProfileManager)
                                                SyncRepository(db, NetworkClient.api, prefs).initialSync(userId)
                                            } catch (_: Exception) {
                                            }
                                        }
                                    },
                                    onCheckUpdate = {
                                        runCatching { UpdateChecker.checkForUpdate() }.getOrNull()?.let { updateAvailable = it }
                                    }
                                )
                                }
                            }
                        }
                    }
                    composable("workoutplans") {
                        Scaffold(
                            containerColor = Color.Transparent
                        ) { pad ->
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(pad)
                            ) {
                                InPageTopActions(
                                    onBack = { navController.popBackStack() },
                                    onMenuClick = { scope.launch { drawerState.open() } },
                                    extraActions = {
                                        IconButton(onClick = { addPlanTrigger++ }) {
                                            Icon(painterResource(R.drawable.ic_plus_plan), contentDescription = "New Plan", tint = Color.Unspecified, modifier = Modifier.size(24.dp))
                                        }
                                    }
                                )
                                Box(modifier = Modifier.fillMaxWidth().weight(1f)) {
                                WorkoutPlansScreen(
                                    isDark = isDark,
                                    userId = userId,
                                    onBack = { navController.popBackStack() },
                                )
                                }
                            }
                        }
                    }
                    composable("workoutanalytics") {
                        if (subscription.hasAccess(PremiumFeature.WORKOUT_ANALYTICS, userEmail)) {
                            Scaffold(
                                containerColor = Color.Transparent
                            ) { pad ->
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(pad)
                                ) {
                                    InPageTopActions(
                                        onBack = { navController.popBackStack() },
                                        onMenuClick = { scope.launch { drawerState.open() } }
                                    )
                                    Box(modifier = Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                                        Text(strings.workoutAnalytics, color = textPrimary, fontSize = 20.sp)
                                    }
                                }
                            }
                        } else {
                            LockedFeatureScreen(
                                feature = PremiumFeature.WORKOUT_ANALYTICS,
                                featureLabel = strings.workoutAnalytics,
                                strings = strings,
                                isAdReady = gymApp?.adUnlockManager?.isAdReady() == true,
                                onWatchAd = { watchAdToUnlock(PremiumFeature.WORKOUT_ANALYTICS) },
                                onUpgrade = { showPricing = true },
                                onBack = { navController.popBackStack() }
                            )
                        }
                    }
                    composable("savedexercises") {
                        SavedExercisesScreen(
                            userId = userId,
                            isDark = isDark,
                            isLbs = isLbs,
                            onBackClick = { navController.popBackStack() },
                            onMenuClick = { scope.launch { drawerState.open() } },
                            onWorkoutSaved = { reloadToken++; badgeCheckTrigger++ },
                            strings = strings
                        )
                    }
                }
                if (onLegacyScreen && showTemplates && !subscription.hasAccess(PremiumFeature.TEMPLATES, userEmail)) {
                    LockedFeatureScreen(
                        feature = PremiumFeature.TEMPLATES,
                        featureLabel = strings.templates,
                        strings = strings,
                        isAdReady = gymApp?.adUnlockManager?.isAdReady() == true,
                        onWatchAd = { watchAdToUnlock(PremiumFeature.TEMPLATES) },
                        onUpgrade = { showTemplates = false; showPricing = true },
                        onBack = { goBack() }
                    )
                } else if (showMonthlyChallenges) {
                    if (leaderboardChallengeId != null) {
                        ChallengeLeaderboardScreen(
                            challengeId = leaderboardChallengeId!!,
                            userId = userId,
                            isDark = isDark,
                            strings = strings,
                            onBack = { closeMonthlyChallenges() },
                            onMenuClick = { scope.launch { drawerState.open() } }
                        )
                    } else if (selectedMonthlyChallengeId != null) {
                        MonthlyChallengeDetailScreen(
                            challengeId = selectedMonthlyChallengeId!!,
                            userId = userId,
                            isDark = isDark,
                            strings = strings,
                            onBack = { closeMonthlyChallenges() },
                            onMenuClick = { scope.launch { drawerState.open() } },
                            onOpenLeaderboard = { leaderboardChallengeId = selectedMonthlyChallengeId }
                        )
                    } else {
                        MonthlyChallengesScreen(
                            userId = userId,
                            isDark = isDark,
                            strings = strings,
                            onBack = { closeMonthlyChallenges() },
                            onMenuClick = { scope.launch { drawerState.open() } },
                            onChallengeClick = { selectedMonthlyChallengeId = it }
                        )
                    }
                } else if (showTemplates) {
                    TemplateScreen(onBackClick = { goBack() })
                } else if (currentPage == DrawerPage.CONTACT) {
                    ContactScreen(isDark = isDark, strings = strings, onBack = { goBack() })
                } else if (currentPage == DrawerPage.GPS_CARDIO) {
                    if (subscription.hasAccess(PremiumFeature.GPS_CARDIO, userEmail)) {
                        GpsCardioScreen(
                            isDark = isDark,
                            strings = strings,
                            userId = userId,
                            onBack = { goBack() },
                            onMenuClick = { scope.launch { drawerState.open() } }
                        )
                    } else {
                        LockedFeatureScreen(
                            feature = PremiumFeature.GPS_CARDIO,
                            featureLabel = strings.gpsCardioMap,
                            strings = strings,
                            isAdReady = gymApp?.adUnlockManager?.isAdReady() == true,
                            onWatchAd = { watchAdToUnlock(PremiumFeature.GPS_CARDIO) },
                            onUpgrade = { currentPage = null; showPricing = true },
                            onBack = { goBack() }
                        )
                    }
                } else if (currentPage == DrawerPage.REST_DAYS) {
                    if (subscription.hasAccess(PremiumFeature.REST_DAYS, userEmail)) {
                        RestDayScreen(
                            isDark = isDark,
                            strings = strings,
                            userId = userId,
                            recoveryMap = recoveryMap,
                            onBack = { goBack() },
                            onMenuClick = { scope.launch { drawerState.open() } }
                        )
                    } else {
                        LockedFeatureScreen(
                            feature = PremiumFeature.REST_DAYS,
                            featureLabel = strings.restDaysTitle,
                            strings = strings,
                            isAdReady = gymApp?.adUnlockManager?.isAdReady() == true,
                            onWatchAd = { watchAdToUnlock(PremiumFeature.REST_DAYS) },
                            onUpgrade = { currentPage = null; showPricing = true },
                            onBack = { goBack() }
                        )
                    }
                } else if (selectedTemplate != null) {
                    TemplateDetailScreen(
                        template = selectedTemplate!!,
                        isLbs = isLbs,
                        isDark = isDark,
                        onBackClick = { selectedTemplate = null },
                        onBackToMain = { navbarTab = 0; selectedTemplate = null },
                        onWorkoutSaved = { reloadToken++; badgeCheckTrigger++ }
                    )
                } else if (quickExerciseGrupa != null && quickExerciseName != null) {
                    if (selectedProgressFromQuick != null) {
                        CalendarScreen(
                            isLbs = isLbs,
                            initialExercise = selectedProgressFromQuick,
                            isDark = isDark,
                            onBackClick = { selectedProgressFromQuick = null }
                        )
                    } else {
                    ExerciseInputScreen(
                        exercise = ExerciseDefinition(quickExerciseName!!, quickExerciseGrupa!!),
                        grupaMusculara = quickExerciseGrupa!!,
                        isLbs = isLbs,
                        isDark = isDark,
                        onBackClick = {
                            // Back from an exercise always returns to the main Today's Workout page
                            if (quickExerciseList.isNotEmpty()) {
                                navigateTo(NavTarget.TODAY_WORKOUT)
                            }
                            quickExerciseGrupa = null
                            quickExerciseName = null
                            quickExerciseList = emptyList()
                            quickExerciseIndex = 0
                        },
                        onNextExercise = if (quickExerciseIndex < quickExerciseList.size - 1) {
                            {
                                quickExerciseIndex++
                                quickExerciseGrupa = quickExerciseList[quickExerciseIndex].first
                                quickExerciseName = quickExerciseList[quickExerciseIndex].second
                            }
                        } else {
                            {
                                quickExerciseGrupa = null
                                quickExerciseName = null
                                quickExerciseList = emptyList()
                                quickExerciseIndex = 0
                                reloadToken++
                                badgeCheckTrigger++
                            }
                        },
                        onOpenProgress = { name ->
                            selectedProgressFromQuick = name
                        },
                        onWorkoutSaved = { reloadToken++; badgeCheckTrigger++ },
                        strings = strings,
                        currentIndex = quickExerciseIndex,
                        totalExercises = quickExerciseList.size,
                        nextExerciseName = quickExerciseList.getOrNull(quickExerciseIndex + 1)?.second,
                        nextExerciseSets = ""
                    )
                    }
                } else if (showTodayWorkout) {
                    val equipKey = preferencesManager.getEquipmentAvailable()
                    val onboardingProfile = remember(equipKey, profileChangedTrigger) { preferencesManager.getOnboardingProfile() }
                    val todayWorkoutData = mainViewModel.todayWorkout.collectAsState()
                    var isTodayScheduledRest by remember { mutableStateOf(false) }
                    LaunchedEffect(showTodayWorkout, equipKey, profileChangedTrigger) {
                        val db = AppDatabase.getDatabase(context)
                        val today = java.util.Calendar.getInstance().apply {
                            set(java.util.Calendar.HOUR_OF_DAY, 0)
                            set(java.util.Calendar.MINUTE, 0)
                            set(java.util.Calendar.SECOND, 0)
                            set(java.util.Calendar.MILLISECOND, 0)
                        }.timeInMillis
                        val tomorrow = today + 86400000L
                        val uid = UserProfileManager(context).getOwnUserId()
                        kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                            val todayRestDay = db.restDayDao().getAllForUser(uid).find { it.date in today until tomorrow }
                            isTodayScheduledRest = todayRestDay != null
                        }
                        mainViewModel.computeTodayWorkout(preferencesManager)
                    }
                            val twSummaries by mainViewModel.exerciseSummaries.collectAsState()
                            val twLastSessions by mainViewModel.lastSessions.collectAsState()
                            val twNames = remember(todayWorkoutData.value) {
                                todayWorkoutData.value?.exercises?.map { it.name } ?: emptyList()
                            }
                            LaunchedEffect(twNames) {
                                if (twNames.isNotEmpty()) {
                                    mainViewModel.loadExerciseSummaries(userId, twNames)
                                    mainViewModel.loadLastSessions(userId, twNames)
                                }
                            }
                            val twEquipMap = remember {
                                DataProvider.exercitiiPeGrupa.values.flatten()
                                    .associate { it.name to it.equipment }
                            }
                            TodayWorkoutScreen(
                                todayWorkout = todayWorkoutData.value,
                                strings = strings,
                                isDark = isDark,
                                isLbs = isLbs,
                                onStartExercise = { grupa, exerciseName ->
                                    val flatList = (todayWorkoutData.value?.exercises ?: emptyList()).map { Pair(it.group, it.name) }
                                    quickExerciseList = flatList
                                    quickExerciseIndex = flatList.indexOfFirst { it.first == grupa && it.second == exerciseName }.coerceAtLeast(0)
                                    showTodayWorkout = false
                                    quickExerciseGrupa = grupa
                                    quickExerciseName = exerciseName
                                },
                                onSaveExercise = { exerciseName, group ->
                                    val uid = UserProfileManager(context).getOwnUserId()
                                    mainViewModel.toggleFavorite(exerciseName, userId = uid, group = group)
                                },
                                onSessionStop = { elapsedMs, grupa, startMs ->
                                    kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.IO + kotlinx.coroutines.Job()).launch {
                                        try {
                                            val uid = UserProfileManager(context).getOwnUserId()
                                            val db = AppDatabase.getDatabase(context)
                                            val cal = java.util.Calendar.getInstance()
                                            cal.set(java.util.Calendar.HOUR_OF_DAY, 0)
                                            cal.set(java.util.Calendar.MINUTE, 0)
                                            cal.set(java.util.Calendar.SECOND, 0)
                                            cal.set(java.util.Calendar.MILLISECOND, 0)
                                            val repo = AntrenamentRepository(db, SyncRepository(db, NetworkClient.api, preferencesManager))
                                            repo.recordSessionDuration(uid, grupa, cal.timeInMillis, startMs, elapsedMs)
                                        } catch (_: Exception) { }
                                    }
                                },
                                onOpenSpotify = { openSpotifyApp(context) },
                                onBack = { goBack() },
                                recoveryMap = recoveryMap,
                                goalKey = preferencesManager.getFitnessGoal(),
                                exerciseSummaries = twSummaries,
                                lastSessions = twLastSessions,
                                equipmentByName = twEquipMap,
                                preferencesManager = preferencesManager,
                                isManualRestDay = isTodayScheduledRest
                            )
                } else if (isWorkoutFlowActive) {
                    WorkoutNavHost(
                        navController = workoutNavController,
                        isLbs = isLbs,
                        isDark = isDark,
                        strings = strings,
                        onWorkoutSaved = { reloadToken++; badgeCheckTrigger++ }
                    )
                } else if (currentPage == DrawerPage.CALENDAR) {
                    CalendarWorkoutScreen(
                        isDark = isDark,
                        onBackClick = { goBack() },
                        onWorkoutDeleted = { reloadToken++ },
                        userId = userId
                    )
                } else if (onLegacyScreen) {
                    // ── Keep-alive tab-uri: vizitate rămân compuse parcate offscreen;
                    // restul se pre-încălzesc eșalonat în fundal (idle, câte 1 la 1,5s) ──
                    val keptTabs = remember { mutableStateOf(setOf(0)) }
                    LaunchedEffect(currentDashboardTab) {
                        if (currentDashboardTab !in keptTabs.value) keptTabs.value = keptTabs.value + currentDashboardTab
                    }
                    LaunchedEffect(Unit) {
                        for (tab in listOf(1, 2, 3, 4)) {
                            kotlinx.coroutines.delay(1500)
                            if (tab !in keptTabs.value) keptTabs.value = keptTabs.value + tab
                        }
                    }
                    Scaffold(
                        containerColor = Color.Transparent,
                        contentWindowInsets = WindowInsets(0, 0, 0, 0),
                        topBar = {
                            KineticAppBar()
                        }
                    ) { innerPadding ->
                        TabKeepAliveHost(
                            activeTab = currentDashboardTab,
                            keptTabs = keptTabs.value
                        ) { keptTab ->
                            when (keptTab) {
                                0 -> {
                            val equipKey = preferencesManager.getEquipmentAvailable()
                            val onboardingProfile = remember(equipKey, profileChangedTrigger) { preferencesManager.getOnboardingProfile() }
                            val fuelDayStart = remember {
                                java.util.Calendar.getInstance().apply {
                                    set(java.util.Calendar.HOUR_OF_DAY, 0)
                                    set(java.util.Calendar.MINUTE, 0)
                                    set(java.util.Calendar.SECOND, 0)
                                    set(java.util.Calendar.MILLISECOND, 0)
                                }.timeInMillis
                            }
                            val todayFoodEntries = remember(foodEntries) {
                                foodEntries.filter { it.timestamp in fuelDayStart until fuelDayStart + 86400000L }
                            }
                            val fuelTargets = remember(foodEntries) { NutritionCalculator.getTargets(preferencesManager) }
                            val todayWorkoutData = mainViewModel.todayWorkout.collectAsState()
                            var deloadDue by remember(equipKey, profileChangedTrigger) { mutableStateOf(false) }
                            // Repausul marcat manual (Rest Days) ascunde antrenamentul și aici,
                            // nu doar în Today's Workout.
                            var isTodayScheduledRest by remember(equipKey, profileChangedTrigger) { mutableStateOf(false) }
                            LaunchedEffect(equipKey, profileChangedTrigger) {
                                mainViewModel.computeTodayWorkout(preferencesManager)
                                val uid = UserProfileManager(context).getOwnUserId()
                                val repo = AntrenamentRepository(AppDatabase.getDatabase(context))
                                deloadDue = preferencesManager.isAutoDeloadEnabled() &&
                                    repo.shouldTriggerDeload(uid, preferencesManager.getDeloadIntervalWeeks()) != null &&
                                    !preferencesManager.isDeloadActive()
                                val dayStart = java.util.Calendar.getInstance().apply {
                                    set(java.util.Calendar.HOUR_OF_DAY, 0)
                                    set(java.util.Calendar.MINUTE, 0)
                                    set(java.util.Calendar.SECOND, 0)
                                    set(java.util.Calendar.MILLISECOND, 0)
                                }.timeInMillis
                                isTodayScheduledRest = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                                    AppDatabase.getDatabase(context).restDayDao()
                                        .getAllForUser(uid)
                                        .any { it.date in dayStart until dayStart + 86400000L }
                                }
                            }
                            DashboardScreen(
                                state = DashboardUiState(
                                    profileName = profileName,
                                    weekWorkoutCount = weekWorkoutCount,
                                    weekVolume = weekVolume,
                                    weekWorkoutDurationMs = weekWorkoutDurationMs,
                                    lastWeekWorkoutCount = lastWeekWorkoutCount,
                                    lastWeekVolume = lastWeekVolume,
                                    currentStreak = currentStreak,
                                    bestStreak = bestStreak,
                                    weeklyTopExercise = weeklyTopExercise,
                                    todayCardioDistance = todayCardioDistance,
                                    todayCardioDuration = todayCardioDuration,
                                    todayActiveDurationMs = todayActiveDurationMs,
                                    todayCardioCalories = todayCardioCalories + (totalSteps * 0.04).coerceAtLeast(0.0),
                                    totalSteps = totalSteps
                                ),
                                todayWorkout = todayWorkoutData.value,
                                strings = strings,
                                isDark = isDark,
                                isLbs = isLbs,
                                onboardingProfile = onboardingProfile,
                                profilePhotoUri = profilePhoto,
                                profilePhotoVersion = profilePhotoVersion,
                                bottomPadding = paddingValues,
                                innerPadding = innerPadding,
                                onStartWorkout = {
                                    Analytics.logOnce(context, "first_workout_started", "first_workout_started")
                                    Analytics.log("workout_started")
                                    navigateTo(NavTarget.TODAY_WORKOUT)
                                },
                                onSetStepGoal = { goal ->
                                    stepGoal = goal
                                    preferencesManager.setStepGoal(goal)
                                    refreshStepsWidget()
                                },
                                stepGoal = stepGoal,
                                deloadDue = deloadDue,
                                onOpenDeload = { navigateTo(NavTarget.REST_DAYS) },
                                todayCalories = todayFoodEntries.sumOf { it.calories },
                                todayProtein = todayFoodEntries.sumOf { it.proteinG },
                                todayCarbs = todayFoodEntries.sumOf { it.carbsG },
                                todayFat = todayFoodEntries.sumOf { it.fatG },
                                calorieTarget = fuelTargets.calories,
                                onOpenFoodJournal = { navigateTo(NavTarget.FOOD_JOURNAL) },
                                dashboardUserId = UserProfileManager(context).getOwnUserId(),
                                initialMood = preferencesManager.getTodayMood(),
                                onMoodSelected = { mood ->
                                    preferencesManager.setTodayMood(mood)
                                    // Volum/ținta de PR pentru azi se recalculează imediat.
                                    mainViewModel.refreshTodayWorkout(preferencesManager)
                                },
                                onMonthlyChallengeClick = { id ->
                                    selectedMonthlyChallengeId = id
                                    showMonthlyChallenges = true
                                },
                                onOpenMonthlyChallenges = { showMonthlyChallenges = true },
                                isManualRestDay = isTodayScheduledRest,
                                tiredMoodStreak = preferencesManager.consecutiveTiredMoods()
                            )
                        }
                            1 -> {
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(innerPadding)
                                ) {
                                    val listState = rememberLazyListState()

                                    // Tab-urile nu mai sunt sticky — fac parte din hero-ul care se ridică la scroll

                                    // Hero ascuns la scroll în jos, reapare la scroll în sus
                                    var heroHidden by remember { mutableStateOf(false) }
                                    var lastHeroScrollTop by remember { mutableIntStateOf(0) }
                                    var selectedMuscleGroup by remember { mutableStateOf<String?>(null) }
                                    LaunchedEffect(listState) {
                                        snapshotFlow {
                                            listState.firstVisibleItemIndex * 100000 + listState.firstVisibleItemScrollOffset
                                        }
                                            .distinctUntilChanged()
                                            .collect { scrollTop ->
                                                val delta = scrollTop - lastHeroScrollTop
                                                if (delta > 32) heroHidden = true
                                                else if (delta < -32) heroHidden = false
                                                lastHeroScrollTop = scrollTop
                                            }
                                    }

                                    AnimatedVisibility(
                                        // Ascunde hero-ul (butonul Today's Workout + taburile Template/Muscle Groups)
                                        // când utilizatorul vede exercițiile unei grupe musculare selectate
                                        visible = !heroHidden && selectedMuscleGroup == null,
                                        enter = expandVertically(
                                            expandFrom = Alignment.Top,
                                            animationSpec = tween(260)
                                        ) + fadeIn(tween(260)),
                                        exit = shrinkVertically(
                                            shrinkTowards = Alignment.Top,
                                            animationSpec = tween(260)
                                        ) + fadeOut(tween(260))
                                    ) {
                                        Column {
                                            Button(
                                                onClick = { navigateTo(NavTarget.TODAY_WORKOUT) },
                                                colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent, contentColor = buttonText(isDark)),
                                                shape = RoundedCornerShape(14.dp),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 16.dp, vertical = 8.dp)
                                                    .height(48.dp)
                                                    .background(buttonBg(isDark), RoundedCornerShape(14.dp))
                                            ) {
                                                Icon(
                                                    Icons.Default.PlayArrow,
                                                    contentDescription = null,
                                                    tint = buttonText(isDark),
                                                    modifier = Modifier.size(20.dp)
                                                )
                                                Spacer(Modifier.width(8.dp))
                                                Text(
                                                    strings.todaysWorkout.uppercase(),
                                                    color = buttonText(isDark),
                                                    fontWeight = FontWeight.ExtraBold,
                                                    letterSpacing = 2.sp,
                                                    fontSize = 14.sp
                                                )
                                            }
                                            // Cardul cu „TEMPLATE / MUSCLE GROUPS" se ridică împreună cu hero-ul
                                            WorkoutSubTabs(
                                                subTab = muscleGroupsSubTab,
                                                onSubTabChange = { muscleGroupsSubTab = it },
                                                strings = strings,
                                                accent = accent,
                                                textSecondary = textSecondary,
                                                surfaceBg = surfaceBg,
                                                alpha = 0f
                                            )
                                        }
                                    }

                                    if (muscleGroupsSubTab == 0) {
                                        LazyColumn(
                                            state = listState,
                                            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = AppConstants.BOTTOM_NAV_PADDING),
                                            verticalArrangement = Arrangement.spacedBy(16.dp)
                                        ) {
                                            items(DataProvider.templateuri) { template ->
                                                val gradientColors = templateGradient(template.nume)
                                                val estimatedDuration = template.exercitii.size * 3
                                                val totalSets = template.exercitii.size * 4
                                                val muscleGroups = templateMuscleGroups(template)

                                                AppGlassCard(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .height(200.dp)
                                                        .clickable { selectedTemplate = template },
                                                    p = p,
                                                    cornerRadius = 24.dp,
                                                    contentPadding = PaddingValues(0.dp)
                                                ) {
                                                    Box(modifier = Modifier.fillMaxSize()) {
                                                        Box(
                                                            modifier = Modifier
                                                                .fillMaxSize()
                                                                .background(
                                                                    gradientColors.first().copy(alpha = if (isDark) 0.26f else 0.12f)
                                                                )
                                                        )
                                                        Image(
                                                            painter = painterResource(id = templateIcon(template.nume.take(20))),
                                                            contentDescription = null,
                                                            modifier = Modifier
                                                                .fillMaxHeight()
                                                                .width(140.dp)
                                                                .align(Alignment.CenterEnd)
                                                                .clip(RoundedCornerShape(topEnd = 24.dp, bottomEnd = 24.dp))
                                                                .alpha(0.55f),
                                                            contentScale = ContentScale.Crop
                                                        )
                                                        Column(
                                                            modifier = Modifier
                                                                .fillMaxSize()
                                                                .padding(22.dp),
                                                            verticalArrangement = Arrangement.SpaceBetween
                                                        ) {
                                                            Column {
                                                                Text(
                                                                    template.nume.uppercase(),
                                                                    fontFamily = EncodeSansSemiExpanded,
                                                                    color = p.tp,
                                                                    fontWeight = FontWeight.Black,
                                                                    fontSize = 24.sp,
                                                                    letterSpacing = 4.sp
                                                                )
                                                                Spacer(modifier = Modifier.height(6.dp))
                                                                Text(
                                                                    "${template.exercitii.size} ${strings.exercises}  ·  ~${estimatedDuration}min  ·  ${totalSets} ${strings.sets}",
                                                                    color = p.ts,
                                                                    fontSize = 13.sp,
                                                                    fontWeight = FontWeight.Medium
                                                                )
                                                            }
                                                            Row(
                                                                modifier = Modifier.fillMaxWidth(),
                                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                                verticalAlignment = Alignment.CenterVertically
                                                            ) {
                                                                LazyRow(
                                                                    modifier = Modifier.weight(1f),
                                                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                                ) {
                                                                    items(muscleGroups) { mg ->
                                                                        Box(
                                                                            modifier = Modifier
                                                                                .clip(RoundedCornerShape(8.dp))
                                                                                .background(p.acs)
                                                                                .padding(horizontal = 12.dp, vertical = 6.dp)
                                                                        ) {
                                                                            Text(
                                                                                LanguageManager.translateMuscleGroup(mg, strings),
                                                                                color = p.ac,
                                                                                fontSize = 12.sp,
                                                                                fontWeight = FontWeight.SemiBold
                                                                            )
                                                                        }
                                                                    }
                                                                }
                                                                Spacer(modifier = Modifier.width(8.dp))
                                                                Box(
                                                                    modifier = Modifier
                                                                        .size(36.dp)
                                                                                                                                                .background(p.acg, CircleShape),
                                                                    contentAlignment = Alignment.Center
                                                                ) {
                                                                    Icon(
                                                                        Icons.Default.ChevronRight,
                                                                        contentDescription = null,
                                                                        tint = p.ac,
                                                                        modifier = Modifier.size(22.dp)
                                                                    )
                        }
                    }
                }
            }
        }
                                            }
                                        }
                                    } else {
                                        var selectedEquipment by remember { mutableStateOf<String?>(null) }
                                        var selectedExerciseFromMG by remember { mutableStateOf<ExerciseDefinition?>(null) }
                                        var selectedProgressFromMG by remember { mutableStateOf<String?>(null) }
                                        var mgSearchQuery by remember { mutableStateOf("") }
                                        var mgIsListening by remember { mutableStateOf(false) }
                                        val mgSpeechRecognizer = remember { SpeechRecognizer.createSpeechRecognizer(context) }
                                        fun mgStartVoiceListening() {
                                            if (!SpeechRecognizer.isRecognitionAvailable(context)) {
                                                android.widget.Toast.makeText(context, strings.voiceSearchError, android.widget.Toast.LENGTH_SHORT).show()
                                                return
                                            }
                                            mgIsListening = true
                                            val recognizerIntent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                                                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                                                putExtra(RecognizerIntent.EXTRA_LANGUAGE, java.util.Locale.getDefault())
                                                putExtra(RecognizerIntent.EXTRA_PROMPT, strings.voiceSearch)
                                            }
                                            mgSpeechRecognizer.setRecognitionListener(object : RecognitionListener {
                                                override fun onResults(results: Bundle?) {
                                                    val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                                                    if (!matches.isNullOrEmpty()) mgSearchQuery = matches[0]
                                                    mgIsListening = false
                                                }
                                                override fun onReadyForSpeech(params: Bundle?) {}
                                                override fun onBeginningOfSpeech() {}
                                                override fun onRmsChanged(rmsdB: Float) {}
                                                override fun onBufferReceived(buffer: ByteArray?) {}
                                                override fun onEndOfSpeech() { mgIsListening = false }
                                                override fun onError(error: Int) {
                                                    mgIsListening = false
                                                    android.widget.Toast.makeText(context, strings.voiceSearchError, android.widget.Toast.LENGTH_SHORT).show()
                                                }
                                                override fun onPartialResults(partialResults: Bundle?) {}
                                                override fun onEvent(eventType: Int, params: Bundle?) {}
                                            })
                                            mgSpeechRecognizer.startListening(recognizerIntent)
                                        }
                                        val mgAudioPermissionLauncher = rememberLauncherForActivityResult(
                                            contract = ActivityResultContracts.RequestPermission()
                                        ) { granted -> if (granted) mgStartVoiceListening() }
                                        DisposableEffect(Unit) {
                                            onDispose { mgSpeechRecognizer.cancel(); mgSpeechRecognizer.destroy() }
                                        }

                                        if (selectedProgressFromMG != null) {
                                            CalendarScreen(
                                                isLbs = isLbs,
                                                initialExercise = selectedProgressFromMG,
                                                isDark = isDark,
                                                onBackClick = { selectedProgressFromMG = null }
                                            )
                                        } else if (selectedExerciseFromMG != null) {
                                            ExerciseInputScreen(
                                                exercise = selectedExerciseFromMG!!,
                                                grupaMusculara = selectedExerciseFromMG!!.group,
                                                isLbs = isLbs,
                                                isDark = isDark,
                                                onBackClick = { selectedExerciseFromMG = null },
                                                onOpenProgress = { name ->
                                                    selectedProgressFromMG = name
                                                },
                                                onWorkoutSaved = { reloadToken++; badgeCheckTrigger++ },
                                                showFinishButton = false,
                                                strings = strings
                                            )
                                        } else {

                                        LazyColumn(
                                            state = listState,
                                            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = AppConstants.BOTTOM_NAV_PADDING),
                                            verticalArrangement = Arrangement.spacedBy(12.dp)
                                        ) {
                                            item {
                                                LazyRow(
                                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                    contentPadding = PaddingValues(vertical = 4.dp)
                                                ) {
                                                    items(DataProvider.grupeMusculare) { group ->
                                                        val isActive = selectedMuscleGroup == group
                                                        val groupRecovery = recoveryMap[group]
                                                        val pillColor = groupRecovery?.let { getRecoveryPillColor(it) } ?: textSecondary
                                                        val iconRes = muscleGroupIcon(group)

                                                        Surface(
                                                            shape = RoundedCornerShape(8.dp),
                                                            color = if (isActive) accent else p.cr,
                                                            modifier = Modifier
                                                                .clip(RoundedCornerShape(8.dp))
                                                                .then(
                                                                    if (!isActive) Modifier.border(1.dp, p.bd, RoundedCornerShape(8.dp))
                                                                    else Modifier
                                                                )
                                                                .clickable {
                                                                    selectedMuscleGroup = if (selectedMuscleGroup == group) null else group
                                                                }
                                                        ) {
                                                            Row(
                                                                verticalAlignment = Alignment.CenterVertically,
                                                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                                            ) {
                                                                Image(
                                                                    painter = painterResource(id = iconRes),
                                                                    contentDescription = null,
                                                                    modifier = Modifier.size(22.dp)
                                                                )
                                                                Spacer(Modifier.width(8.dp))
                                                                Text(
                                                                    LanguageManager.translateMuscleGroup(group, strings),
                                                                    color = if (isActive) Color.White else p.tp,
                                                                    fontSize = 13.sp,
                                                                    fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium
                                                                )
                                                            }
                                                        }
                                                    }
                                                }
                                            }

                                            item {
                                // Figura 2D din backup (BodyAnatomyMapSimple) — revenire
                                // temporară de la varianta 3D (BodyAnatomy3D), care nu
                                // plăcea. Datele/interacțiunea sunt identice.
                                BodyAnatomyMapSimple(
                                    recoveryMap = recoveryMap,
                                    onGroupClick = { group -> selectedMuscleGroup = group },
                                    isDark = isDark,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(320.dp)
                                )
                                            }

                                            item {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.Center,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    val legendItems = remember(strings) { listOf(
                                                        RecoveryGreen to strings.recovered,
                                                        RecoveryYellow to strings.almostRecovered,
                                                        RecoveryRed to strings.tired
                                                    ) }
                                                    legendItems.forEachIndexed { index, pair ->
                                                        val color = pair.first
                                                        val label = pair.second
                                                        Row(
                                                            verticalAlignment = Alignment.CenterVertically,
                                                            modifier = Modifier.padding(horizontal = 8.dp)
                                                        ) {
                                                            Box(
                                                                modifier = Modifier
                                                                    .size(8.dp)
                                                                                                                                        .background(color, CircleShape)
                                                            )
                                                            Spacer(Modifier.width(4.dp))
                                                            Text(
                                                                label,
                                                                fontSize = 12.sp,
                                                                color = textSecondary
                                                            )
                                                        }
                                                        if (index < legendItems.lastIndex) {
                                                            Spacer(Modifier.width(12.dp))
                                                        }
                                                    }
                                                }
                                            }

                                            if (selectedMuscleGroup != null) {
                                                val group = selectedMuscleGroup!!
                                                val allExercises = DataProvider.getDeduplicatedExercises(group)
                                                val equipmentTypes = allExercises.map { it.equipment }.distinct()
                                                val filteredExercises = allExercises.filter { exercise ->
                                                    (selectedEquipment == null || exercise.equipment == selectedEquipment) &&
                                                    (mgSearchQuery.isBlank() || exercise.name.contains(mgSearchQuery, ignoreCase = true))
                                                }

                                                item {
                                                    AppGlassCard(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        p = p,
                                                        cornerRadius = 16.dp
                                                    ) {
                                                        Column {
                                                            Row(
                                                                modifier = Modifier.fillMaxWidth(),
                                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                                verticalAlignment = Alignment.CenterVertically
                                                            ) {
                                                                Text(
                                                                    LanguageManager.translateMuscleGroup(group, strings).uppercase(),
                                                                    fontSize = 16.sp,
                                                                    fontWeight = FontWeight.Black,
                                                                    letterSpacing = 2.sp,
                                                                    color = p.tp
                                                                )
                                                                Text(
                                                                    "${allExercises.size} ${strings.exercises}",
                                                                    fontSize = 12.sp,
                                                                    color = p.ts,
                                                                    fontWeight = FontWeight.Medium
                                                                )
                                                            }
                                                        }
                                                    }
                                                }

                                                item {
                                                    RecoveryBarCard(grupaMusculara = group, isDark = isDark)
                                                }

                                                item {
                                                    OutlinedTextField(
                                                        value = mgSearchQuery,
                                                        onValueChange = { mgSearchQuery = it },
                                                        placeholder = { Text(strings.search, color = textSecondary) },
                                                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = textSecondary) },
                                                        trailingIcon = {
                                                            Row {
                                                                IconButton(
                                                                    onClick = {
                                                                        if (mgIsListening) {
                                                                            mgSpeechRecognizer.stopListening()
                                                                            mgIsListening = false
                                                                        } else if (ActivityCompat.checkSelfPermission(context, android.Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
                                                                            mgStartVoiceListening()
                                                                        } else {
                                                                            mgAudioPermissionLauncher.launch(android.Manifest.permission.RECORD_AUDIO)
                                                                        }
                                                                    }
                                                                ) {
                                                                    Icon(
                                                                        imageVector = if (mgIsListening) Icons.Default.Mic else Icons.Default.MicNone,
                                                                        contentDescription = strings.voiceSearch,
                                                                        tint = if (mgIsListening) accent else textSecondary
                                                                    )
                                                                }
                                                                if (mgSearchQuery.isNotEmpty()) {
                                                                    IconButton(onClick = { mgSearchQuery = "" }) {
                                                                        Icon(Icons.Default.Clear, contentDescription = strings.clear, tint = textSecondary)
                                                                    }
                                                                }
                                                            }
                                                        },
                                                        singleLine = true,
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .padding(horizontal = 0.dp, vertical = 2.dp),
                                                        colors = OutlinedTextFieldDefaults.colors(
                                                            focusedBorderColor = accent,
                                                            unfocusedBorderColor = textSecondary.copy(alpha = 0.2f),
                                                            cursorColor = accent,
                                                            focusedTextColor = textPrimary,
                                                            unfocusedTextColor = textPrimary,
                                                            focusedContainerColor = cardBg.copy(alpha = 0.5f),
                                                            unfocusedContainerColor = cardBg.copy(alpha = 0.5f)
                                                        ),
                                                        shape = RoundedCornerShape(12.dp)
                                                    )
                                                }

                                                item {
                                                    LazyRow(
                                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                        contentPadding = PaddingValues(vertical = 2.dp)
                                                    ) {
                                                        item {
                                                            Surface(
                                                                shape = RoundedCornerShape(16.dp),
                                                                color = if (selectedEquipment == null) accent else p.cr,
                                                                modifier = Modifier
                                                                    .clip(RoundedCornerShape(16.dp))
                                                                    .then(
                                                                        if (selectedEquipment != null) Modifier.border(1.dp, p.bd, RoundedCornerShape(16.dp))
                                                                        else Modifier
                                                                    )
                                                                    .clickable { selectedEquipment = null }
                                                            ) {
                                                                Text(
                                                                    strings.all,
                                                                    color = if (selectedEquipment == null) Color.White else p.tp,
                                                                    fontSize = 12.sp,
                                                                    fontWeight = if (selectedEquipment == null) FontWeight.Bold else FontWeight.Medium,
                                                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                                                                )
                                                            }
                                                        }
                                                        items(equipmentTypes) { equip ->
                                                            val isActive = selectedEquipment == equip
                                                            Surface(
                                                                shape = RoundedCornerShape(16.dp),
                                                                color = if (isActive) accent else p.cr,
                                                                modifier = Modifier
                                                                    .clip(RoundedCornerShape(16.dp))
                                                                    .then(
                                                                        if (!isActive) Modifier.border(1.dp, p.bd, RoundedCornerShape(16.dp))
                                                                        else Modifier
                                                                    )
                                                                    .clickable { selectedEquipment = if (isActive) null else equip }
                                                            ) {
                                                                Text(
                                                                    equip,
                                                                    color = if (isActive) Color.White else p.tp,
                                                                    fontSize = 12.sp,
                                                                    fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
                                                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                                                                )
                                                            }
                                                        }
                                                    }
                                                }

                                                items(filteredExercises) { exercise ->
                                                    val gifUrl = ExerciseGifs.getGif(exercise.name)
                                                    AppGlassCard(
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .height(90.dp)
                                                            .clickable {
                                                                selectedExerciseFromMG = exercise
                                                            },
                                                        p = p,
                                                        cornerRadius = 14.dp,
                                                        contentPadding = PaddingValues(0.dp)
                                                    ) {
                                                        Row(
                                                            modifier = Modifier.fillMaxSize(),
                                                            verticalAlignment = Alignment.CenterVertically
                                                        ) {
                                                            Box(
                                                                modifier = Modifier
                                                                    .size(90.dp)
                                                                    .background(if (isDark) DarkCard else SurfaceMutedLight)
                                                                    .clip(RoundedCornerShape(topStart = 14.dp, bottomStart = 14.dp)),
                                                                contentAlignment = Alignment.Center
                                                            ) {
                                                                if (gifUrl != null) {
                                                                    AsyncImage(
                                                                        model = gifUrl,
                                                                        contentDescription = exercise.name,
                                                                        modifier = Modifier.fillMaxSize(),
                                                                        contentScale = ContentScale.Crop
                                                                    )
                                                                } else {
                                                                    Image(
                                                                        painter = painterResource(id = muscleGroupIcon(group)),
                                                                        contentDescription = null,
                                                                        modifier = Modifier.size(40.dp),
                                                                        alpha = 0.3f
                                                                    )
                                                                }
                                                            }
                                                            Spacer(Modifier.width(12.dp))
                                                            Column(modifier = Modifier.weight(1f)) {
                                                                Text(
                                                                    exercise.name.uppercase(),
                                                                    fontSize = 14.sp,
                                                                    fontWeight = FontWeight.Black,
                                                                    letterSpacing = 1.sp,
                                                                    color = p.tp,
                                                                    maxLines = 1,
                                                                    overflow = TextOverflow.Ellipsis
                                                                )
                                                                Spacer(Modifier.height(2.dp))
                                                                Text(
                                                                    exercise.equipment,
                                                                    fontSize = 12.sp,
                                                                    color = p.ts,
                                                                    fontWeight = FontWeight.Medium
                                                                )
                                                            }
                                                            Icon(
                                                                Icons.Default.ChevronRight,
                                                                contentDescription = null,
                                                                tint = p.ts,
                                                                modifier = Modifier
                                                                    .size(18.dp)
                                                                    .padding(end = 12.dp)
                                                            )
                                                            Spacer(Modifier.width(8.dp))
                                                        }
                                                    }
                                                }
                                             }
                                         }
                                     }
                                 }
                             }
                         }
                            2 -> {
                            StatsScreen(
                                isDark = isDark,
                                isLbs = isLbs,
                                strings = strings,
                                weeklyTopExercise = weeklyTopExercise,
                                weeklyTotalKg = weeklyTotalKg,
                                weekVolume = weekVolume,
                                weekWorkoutCount = weekWorkoutCount,
                                paddingValues = innerPadding,
                                userId = userId,
                                currentStreak = currentStreak,
                                bestStreak = bestStreak,
                                badgeCount = badgeCount,
                                recentBadges = recentBadges,
                                allExerciseNames = allExerciseNames,
                                trainedDays = preferencesManager.countActiveTrainingDays()
                            )
                        }
                            3 -> {
                            WaterTrackingScreen(
                                isDark = isDark,
                                preferencesManager = preferencesManager,
                                strings = strings,
                                paddingValues = innerPadding
                            )
                        }
                            4 -> {
                            ProfileScreen(
                                isDark = isDark,
                                preferencesManager = preferencesManager,
                                userProfileManager = userProfileManager,
                                strings = strings,
                                onLanguageClick = { showLanguageDialog = true },
                                onUnitsClick = { showUnitsDialog = true },
                                onProfileChanged = { profileChangedTrigger++ },
                                onLogout = {
                                    performLogout()
                                },
                                onBiometricClick = {
                                    navigateTo(NavTarget.BIOMETRIC_INPUT)
                                },
                                onBiometricChartsClick = {
                                    navigateTo(NavTarget.BIOMETRIC_CHARTS)
                                },
                                onNameChanged = { newName -> profileName = newName },
                                onPhotoChanged = { newUri ->
                                    profilePhoto = newUri
                                    profilePhotoVersion++
                                },
                                onDeleteAccount = { password, onFinished ->
                                    kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.IO + kotlinx.coroutines.Job()).launch {
                                        val uid = userProfileManager.getOwnUserId()
                                        val authManager = AuthManager(context)
                                        // 1. Reautentificare — la eșec oprim TOT, ca să nu rămână
                                        //    un cont șters pe jumătate.
                                        //    Conturile Google nu au parolă: dacă nu luăm un token
                                        //    proaspăt de la provider, `delete()` eșuează mereu cu
                                        //    „requires-recent-login”.
                                        val currentUser = com.google.firebase.auth.FirebaseAuth
                                            .getInstance().currentUser
                                        val isGoogleAccount = currentUser?.providerData?.any {
                                            it.providerId == com.google.firebase.auth.GoogleAuthProvider.PROVIDER_ID
                                        } == true
                                        val reauth = if (isGoogleAccount) {
                                            runCatching {
                                                val client = googleSignInClient
                                                    ?: throw IllegalStateException("Google sign-in is not configured")
                                                val account = com.google.android.gms.tasks.Tasks
                                                    .await(client.silentSignIn())
                                                val idToken = account?.idToken
                                                    ?: throw IllegalStateException(
                                                        "Nu am putut obține un token Google nou. Autentifică-te din nou."
                                                    )
                                                com.google.android.gms.tasks.Tasks.await(
                                                    currentUser!!.reauthenticate(
                                                        com.google.firebase.auth.GoogleAuthProvider
                                                            .getCredential(idToken, null)
                                                    )
                                                )
                                            }.fold(
                                                onSuccess = { Result.success(Unit) },
                                                onFailure = { Result.failure(it) }
                                            )
                                        } else {
                                            authManager.reauthenticate(password)
                                        }
                                        if (reauth.isFailure) {
                                            withContext(Dispatchers.Main) {
                                                onFinished(reauth.exceptionOrNull()?.message ?: "Failed to delete account")
                                            }
                                            return@launch
                                        }
                                        // 2. Firestore: poză + doc users/{uid} + subcolecții.
                                        try {
                                            FirestoreHelper().deleteUserAccount(uid)
                                        } catch (e: Exception) {
                                            withContext(Dispatchers.Main) {
                                                onFinished(e.message ?: "Cloud deletion failed")
                                            }
                                            return@launch
                                        }
                                        // 3. Postgres (antrenamente sync, prieteni, postări) — tokenul
                                        //    Firebase e încă valid, deci apelul poate fi autorizat.
                                        try {
                                            NetworkClient.api.deleteUser(uid)
                                        } catch (e: Exception) {
                                            android.util.Log.w("DeleteAccount", "backend delete failed", e)
                                        }
                                        // 4. Firebase Auth (reauth deja făcut la pasul 1).
                                        val deleted = authManager.deleteAccount()
                                        if (deleted.isFailure) {
                                            withContext(Dispatchers.Main) {
                                                onFinished(deleted.exceptionOrNull()?.message ?: "Failed to delete account")
                                            }
                                            return@launch
                                        }
                                        // 5. Local: Room + bucket per-cont + session + Google.
                                        try { AppDatabase.getDatabase(context).clearAllTables() } catch (_: Exception) {}
                                        preferencesManager.clearUserData(uid)
                                        preferencesManager.clearSession()
                                        try { googleSignInClient?.signOut() } catch (_: Exception) {}
                                        // 6. Navigare la pagina de auth (LoginScreen).
                                        withContext(Dispatchers.Main) {
                                            navHistory.clear()
                                            navHistory.add(NavTarget.HOME)
                                            isLoggedIn = false
                                            reloadToken++
                                            onFinished(null)
                                        }
                                    }
                                },
                                onChangePassword = { currentPass, newPass ->
                                    kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.IO + kotlinx.coroutines.Job()).launch {
                                        val result = AuthManager(context).changePassword(currentPass, newPass)
                                        withContext(kotlinx.coroutines.Dispatchers.Main) {
                                            if (result.isSuccess) {
                                                android.widget.Toast.makeText(context, "Password changed successfully", android.widget.Toast.LENGTH_SHORT).show()
                                            } else {
                                                android.widget.Toast.makeText(context, result.exceptionOrNull()?.message ?: "Failed to change password", android.widget.Toast.LENGTH_SHORT).show()
                                            }
                                        }
                                    }
                                },
                                lastBiometric = lastBiometric,
                                weeksSinceMeasurement = weeksSinceMeasurement,
                                hasBiometricData = allBiometrics.isNotEmpty(),
                                totalWorkouts = totalAllWorkouts,
                                currentStreak = currentStreak,
                                bestStreak = bestStreak,
                                totalVolume = totalAllVolume,
                                earnedBadges = recentBadges,
                                allBiometrics = allBiometrics,
                                paddingValues = innerPadding,
                                subscriptionTier = subscription.tier
                            )
                            }
                        }
                        }
                    }
                }
                // Floating Navbar — Translucent Glass (sticlă translucidă, indicator animat, card frosted)
                val navbarContext = LocalContext.current

                // ── Entrance animations: navbar fade-in + rise (o dată pe sesiune) ──
                // Animațiile de intrare rulează mereu, indiferent de setarea de sistem
                // („Elimină animațiile"): FullSpeedMotion + withContext forțează scala 1f.
                val playNavbarEntrance = !navbarEntranceAnimationPlayed
                val navbarEntranceAlpha = remember { Animatable(if (playNavbarEntrance) 0f else 1f) }
                val navbarEntranceOffsetY = remember { Animatable(if (playNavbarEntrance) 48f else 0f) }
                LaunchedEffect(Unit) {
                    if (playNavbarEntrance) {
                        navbarEntranceAnimationPlayed = true
                        withContext(FullSpeedMotion) {
                            delay(150)
                            launch { navbarEntranceAlpha.animateTo(1f, tween(800, easing = FastOutSlowInEasing)) }
                            launch { navbarEntranceOffsetY.animateTo(0f, tween(800, easing = FastOutSlowInEasing)) }
                        }
                    }
                }

                // ── Haptic feedback helper ──
                val performHaptic = {
                    try {
                        val vibrator = navbarContext.getSystemService(android.content.Context.VIBRATOR_SERVICE) as? android.os.Vibrator
                        if (vibrator?.hasVibrator() == true) {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                                vibrator.vibrate(android.os.VibrationEffect.createOneShot(15, android.os.VibrationEffect.DEFAULT_AMPLITUDE))
                            } else {
                                @Suppress("DEPRECATION")
                                vibrator.vibrate(15)
                            }
                        }
                    } catch (_: Exception) {}
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter)
                        .graphicsLayer {
                            alpha = navbarEntranceAlpha.value
                            translationY = navbarEntranceOffsetY.value
                        }
                        .padding(horizontal = 16.dp)
                        .padding(bottom = GlassNavBottomMargin)
                ) {
                    GlassBottomNavBar(
                        tabs = listOf(
                            GlassNavTab(R.drawable.ic_tab_feed, strings.navFeed.uppercase(), 0),
                            GlassNavTab(R.drawable.ic_tab_stats, strings.navStats.uppercase(), 2),
                            GlassNavTab(R.drawable.ic_tab_train, strings.navTrain.uppercase(), 1),
                            GlassNavTab(R.drawable.ic_tab_hydro, strings.navHydro.uppercase(), 3),
                            GlassNavTab(R.drawable.ic_tab_athlete, strings.navAthlete.uppercase(), 4)
                        ),
                        selectedIndex = if (onSideMenuPage) -1 else when (navbarTab) {
                            1 -> 2
                            2 -> 1
                            else -> navbarTab
                        },
                        isDark = isDark,
                        onTabSelected = { navTabIndex ->
                            performHaptic()
                            // Reset complet, fără previous pages; re-apăsarea tabului curent = rădăcina tabului.
                            if (navTabIndex == 1) muscleGroupsSubTab = 1
                            showTodayWorkout = false
                            showTemplates = false
                            selectedTemplate = null
                            quickExerciseGrupa = null; quickExerciseName = null
                            quickExerciseList = emptyList(); quickExerciseIndex = 0
                            selectedProgressFromQuick = null
                            // Provocări lunare nu rămân în spate.
                            showMonthlyChallenges = false
                            selectedMonthlyChallengeId = null
                            leaderboardChallengeId = null
                            currentPage = null
                            workoutNavController.popToWorkoutHome()
                            navController.popBackStack("dashboard", inclusive = false)
                            navHistory.clear()
                            navHistory.add(NavTarget.HOME)
                            if (navbarTab != navTabIndex) navbarTab = navTabIndex
                            currentDashboardTab = navTabIndex
                        }
                    )
                }

                // ═══ Bubble AI Trainer — buton flotant deasupra navbar-ului, colț dreapta ═══
                // Vizibil pe toate ecranele top-level, invizibil pe ecranul AI Trainer
                // (rută "aitrainer") ca să nu se suprapună inutil.
                var aiBubbleHintVisible by remember { mutableStateOf(false) }
                LaunchedEffect(Unit) {
                    // Info „✦ AI Trainer” la fiecare pornire a aplicației (per proces);
                    // dispare singur după 4s. Nu rejudecă la rotire în aceeași sesiune.
                    if (!MainActivity.aiBubbleHintShownThisSession) {
                        MainActivity.aiBubbleHintShownThisSession = true
                        aiBubbleHintVisible = true
                        kotlinx.coroutines.delay(4000)
                        aiBubbleHintVisible = false
                    }
                }
                // ═══ AI Trainer side panel — panou care se retrage în marginea dreaptă ═══
                // La intrarea în aplicație se deschide o dată, apoi alunecă în margine.
                // Rămâne un mâner subțire pe muchia telefonului, din care îl redeschizi cu un tap.
                if (currentRoute != "aitrainer") {
                    // rememberSaveable: la rotire/recreare panoul rămâne în starea în care era,
                    // deci nu se redeschide singur și nu se închide peste voința utilizatorului.
                    var aiPanelExpanded by rememberSaveable { mutableStateOf(false) }
                    LaunchedEffect(Unit) {
                        if (!MainActivity.aiBubbleHintShownThisSession) {
                            MainActivity.aiBubbleHintShownThisSession = true
                            aiPanelExpanded = true
                            kotlinx.coroutines.delay(5000)
                            aiPanelExpanded = false
                        }
                    }
                    // Înveliș full-screen: ține overlay-ul de închidere și panoul în același strat.
                    Box(modifier = Modifier.matchParentSize()) {
                        // Overlay transparent — un tap oriunde în afara panoului îl retrage în margine.
                        // Declarat înaintea panoului, ca panoul să fie deasupra și să primească tap-urile lui.
                        AnimatedVisibility(
                            visible = aiPanelExpanded,
                            enter = fadeIn(tween(160)),
                            exit = fadeOut(tween(120))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Color.Black.copy(alpha = if (isDark) 0.34f else 0.18f)
                                    )
                                    .clickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = null
                                    ) {
                                        performHaptic()
                                        aiPanelExpanded = false
                                    }
                            )
                        }
                        Box(
                            modifier = Modifier.align(Alignment.CenterEnd),
                            contentAlignment = Alignment.CenterEnd
                        ) {
                        AnimatedVisibility(
                            visible = aiPanelExpanded,
                            enter = androidx.compose.animation.slideInHorizontally(
                                initialOffsetX = { it },
                                animationSpec = tween(280)
                            ) + fadeIn(tween(200)),
                            exit = androidx.compose.animation.slideOutHorizontally(
                                targetOffsetX = { it },
                                animationSpec = tween(240)
                            ) + fadeOut(tween(160))
                        ) {
                            AiTrainerSidePanel(
                                strings = strings,
                                isDark = isDark,
                                userId = userId,
                                onOpenPlan = {
                                    performHaptic()
                                    aiPanelExpanded = false
                                    currentPage = null
                                    showTemplates = false
                                    navController.popBackStack("dashboard", inclusive = false)
                                    workoutNavController.popToWorkoutHome()
                                    navHistory.clear()
                                    navHistory.add(NavTarget.HOME)
                                    currentDashboardTab = 0
                                    navbarTab = 0
                                },
                                onOpen = {
                                    performHaptic()
                                    aiPanelExpanded = false
                                    navController.navigate("aitrainer") { launchSingleTop = true }
                                },
                                onClose = { aiPanelExpanded = false }
                            )
                        }
                        AnimatedVisibility(
                            visible = !aiPanelExpanded,
                            enter = fadeIn(tween(180)),
                            exit = fadeOut(tween(120))
                        ) {
                            // Mânerul lipit de marginea telefonului
                            Box(
                                modifier = Modifier
                                    .width(26.dp)
                                    .height(76.dp)
                                    .clip(
                                        RoundedCornerShape(
                                            topStart = 18.dp,
                                            bottomStart = 18.dp
                                        )
                                    )
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(VolcanicoLight, Volcanico, VolcanicoDark)
                                        )
                                    )
                                    .clickable {
                                        performHaptic()
                                        aiPanelExpanded = true
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Image(
                                    painter = painterResource(R.drawable.ic_ai_trainer_bubble),
                                    contentDescription = "AI Trainer",
                                    colorFilter = ColorFilter.tint(Color.White),
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                        }
                        }
                    }
                }
            }
        }

    if (showLanguageDialog) {
        LanguageSelectionDialog(
            isDark = isDark,
            currentLanguage = currentLanguage,
            strings = strings,
            onSelect = { code ->
                LanguageManager.saveLanguage(context, code)
                NotificationChannels.ensureAll(context)
                currentLanguage = code
                reloadToken++
                showLanguageDialog = false
            },
            onDismiss = { showLanguageDialog = false }
        )
    }
    updateAvailable?.let { release ->
        AlertDialog(
            onDismissRequest = { updateAvailable = null },
            containerColor = if (isDark) DarkCard else Color.White,
            title = { Text(strings.updateTitle, fontWeight = FontWeight.Bold, color = if (isDark) Color.White else DialogTitleLight) },
            text = {
                Text(
                    strings.updateMessage.format(release.tagName, BuildConfig.VERSION_NAME),
                    color = if (isDark) DialogBodyDark else DialogBodyLight
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    updateAvailable = null
                    try {
                        val intent = android.content.Intent(
                            android.content.Intent.ACTION_VIEW,
                            android.net.Uri.parse(release.htmlUrl)
                        )
                        context.startActivity(intent)
                    } catch (_: Exception) {}
                }) {
                    Text(strings.updateDownload, fontWeight = FontWeight.Bold, color = Volcanico)
                }
            },
            dismissButton = {
                TextButton(onClick = { updateAvailable = null }) {
                    Text(strings.updateLater, color = if (isDark) DialogMutedDark else DialogMutedLight)
                }
            }
        )
    }
    if (showUnitsDialog) {
        UnitsSelectionDialog(
            isDark = isDark,
            isLbs = isLbs,
            strings = strings,
            onSelect = { lbs ->
                isLbs = lbs
                preferencesManager.setLbs(lbs)
                showUnitsDialog = false
            },
            onDismiss = { showUnitsDialog = false }
        )
    }
    if (showServerDialog) {
        ServerUrlDialog(
            isDark = isDark,
            strings = strings,
            currentUrl = preferencesManager.getServerUrl(),
            currentApiKey = preferencesManager.getAiApiKey(),
            onSave = { url, apiKey ->
                preferencesManager.setServerUrl(url)
                preferencesManager.setAiApiKey(apiKey)
                NetworkClient.getApi(url)
                showServerDialog = false
            },
            onDismiss = { showServerDialog = false }
        )
    }

    // ===== Monetization: full-screen pricing overlay =====
    if (showPricing) {
        androidx.compose.ui.window.Dialog(
            onDismissRequest = { showPricing = false },
            properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)
        ) {
            PricingScreen(
                isDark = isDark,
                currentTier = if (AdminManager.isAdmin(userEmail)) SubscriptionTier.PRO_LIFETIME else subscription.tier,
                pricingOptions = pricingOptions,
                strings = strings,
                onSelectPlan = { tier -> purchasePlan(tier) },
                onRestore = { restorePurchases() },
                onBack = { showPricing = false },
                devMode = BuildConfig.DEBUG
            )
        }
    }
        }
}
}

// ============================================
// Forma navbar-ului cu „cradle" (crestătură curbă) pentru butonul de workout
// ============================================
/**
 * Forma navbar-ului cu o crestătură semicirculară pe marginea de sus, în centru.
 * Curba înconjoară partea inferioară a butonului central de workout, ca butonul
 * să pară așezat în navbar, nu plutind deasupra lui.
 */
private class NavbarCradleShape(
    private val cornerRadius: Dp,
    private val cradleRadius: Dp,
    private val cradleCenterY: Dp
) : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density
    ): Outline {
        val cr = with(density) { cornerRadius.toPx() }
        val cradleR = with(density) { cradleRadius.toPx() }
        val cx = size.width / 2f
        val cy = with(density) { cradleCenterY.toPx() } // centrul cercului crestăturii, relativ la marginea de sus
        // Intersecția cercului crestăturii cu marginea de sus (y = 0)
        val dy = cy
        val halfW = if (cradleR > dy) sqrt(cradleR * cradleR - dy * dy) else 0f
        // Unghiul dintre verticală și punctul de intersecție (în radiani)
        val alpha = atan2(dy, halfW)
        // Unghiul de start: punctul stânga-sus al arcului (sistem y în jos)
        val startAngle = atan2(-dy, -halfW) * 180f / PI.toFloat()
        // Sweep-ul trebuie să meargă PE SUB cerc (prin punctul de jos, +90° în sistem y-jos),
        // nu pe deasupra — altfel crestătura iese în sus, invizibilă.
        val sweep = -(180f + 2f * alpha * 180f / PI.toFloat())

        val path = Path().apply {
            // colțul stânga-jos (rotunjit, la fel ca sus)
            moveTo(0f, size.height - cr)
            lineTo(0f, cr)
            // colțul stânga-sus
            arcTo(Rect(0f, 0f, cr * 2f, cr * 2f), 180f, 90f, false)
            // marginea de sus până la crestătură
            lineTo(cx - halfW, 0f)
            // arcul crestăturii — înconjoară partea de jos a butonului
            arcTo(
                Rect(cx - cradleR, cy - cradleR, cx + cradleR, cy + cradleR),
                startAngle,
                sweep,
                false
            )
            // marginea de sus după crestătură
            lineTo(size.width - cr, 0f)
            // colțul dreapta-sus
            arcTo(Rect(size.width - cr * 2f, 0f, size.width, cr * 2f), 270f, 90f, false)
            // latura dreaptă în jos
            lineTo(size.width, size.height - cr)
            // colțul dreapta-jos (rotunjit)
            arcTo(
                Rect(size.width - cr * 2f, size.height - cr * 2f, size.width, size.height),
                0f, 90f, false
            )
            // marginea de jos până la colțul stânga-jos
            lineTo(cr, size.height)
            // colțul stânga-jos (rotunjit)
            arcTo(
                Rect(0f, size.height - cr * 2f, cr * 2f, size.height),
                90f, 90f, false
            )
            close()
        }
        return Outline.Generic(path)
    }
}

// ============================================
// Ecranul 2: Lista de Exercitii
// ============================================
// Template color config
// ============================================
    private fun templateGradient(templateName: String): List<Color> {
    return when (templateName.lowercase()) {
        "push"      -> listOf(Volcanico.copy(alpha = 0.85f), VolcanicoLight.copy(alpha = 0.85f))
        "pull"      -> listOf(InfoBlueDeep.copy(alpha = 0.85f), InfoBlueLight.copy(alpha = 0.85f))
        "legs"      -> listOf(SuccessGreenDeep.copy(alpha = 0.85f), SuccessGreenLight.copy(alpha = 0.85f))
        "upper"     -> listOf(InfoBlueMid.copy(alpha = 0.85f), InfoBlueLight.copy(alpha = 0.85f))
        "full body" -> listOf(VolcanicoDark.copy(alpha = 0.85f), RecoveryOrange.copy(alpha = 0.85f))
        else        -> listOf(Volcanico.copy(alpha = 0.85f), VolcanicoLight.copy(alpha = 0.85f))
    }
}

private fun templateIcon(templateName: String): Int {
    return when (templateName.lowercase()) {
        "push" -> R.drawable.template_push
        "pull" -> R.drawable.template_pull
        "legs" -> R.drawable.template_legs
        "upper" -> R.drawable.template_upper
        "full body" -> R.drawable.template_fullbody
        else -> R.drawable.template_push
    }
}

private fun muscleGroupIcon(group: String): Int {
    return when (group) {
        "Piept" -> R.drawable.ic_piept
        "Spate" -> R.drawable.ic_spate
        "Umeri" -> R.drawable.ic_umeri
        "Biceps" -> R.drawable.ic_biceps
        "Triceps" -> R.drawable.ic_triceps
        "Abdomen" -> R.drawable.ic_abdomen
        "Picioare" -> R.drawable.ic_picioare
        "Fese" -> R.drawable.ic_fese
        "Gambe" -> R.drawable.ic_gambe
        "Antebrate" -> R.drawable.ic_antebrat
        "Gat & Trapezi" -> R.drawable.ic_gat
        "Cardio" -> R.drawable.ic_cardio
        else -> R.drawable.ic_chest
    }
}

private fun templateMuscleGroups(template: WorkoutTemplate): List<String> {
    return template.exercitii.map { it.grupaMusculara }.distinct()
}

// ============================================
// Ecranul Template-uri de antrenament
// ============================================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TemplateScreen(onBackClick: () -> Unit) {
    val context = LocalContext.current
    val strings = LanguageManager.getStrings(context)
    var selectedTemplate by remember { mutableStateOf<WorkoutTemplate?>(null) }

    BackHandler {
        if (selectedTemplate != null) selectedTemplate = null
        else onBackClick()
    }

    if (selectedTemplate != null) {
        TemplateDetailScreen(
            template = selectedTemplate!!,
            onBackClick = { selectedTemplate = null },
            onBackToMain = onBackClick
        )
    } else {
        Scaffold(
            containerColor = bgColor()
        ) { paddingValues ->
            LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = AppConstants.BOTTOM_NAV_PADDING),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.padding(paddingValues)
            ) {
                item {
                    InPageTopActions(
                        onBack = onBackClick,
                        horizontalPadding = 0.dp
                    )
                }
                item {
                    PageTitle(strings.templates)
                }
                items(DataProvider.templateuri) { template ->
                    val gradientColors = templateGradient(template.nume)
                    val estimatedDuration = template.exercitii.size * 3
                    val totalSets = template.exercitii.size * 4
                    val muscleGroups = templateMuscleGroups(template)

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { selectedTemplate = template },
                        shape = RoundedCornerShape(8.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
                    ) {
                        Box(modifier = Modifier.fillMaxSize()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(gradientColors.first())
                            )

                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Color.Black.copy(alpha = 0.35f))
                            )

                            Image(
                                painter = painterResource(id = templateIcon(template.nume)),
                                contentDescription = null,
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .width(200.dp)
                                    .align(Alignment.CenterEnd)
                                    .alpha(0.55f),
                                contentScale = ContentScale.Crop
                            )

                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(22.dp),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text(
                                        template.nume.uppercase().take(20),
                                        color = Color.White,
                                        fontWeight = FontWeight.Black,
                                        fontSize = 28.sp,
                                        letterSpacing = 4.sp
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        "${template.exercitii.size} ${strings.exercises}  ·  ~${estimatedDuration}min  ·  ${totalSets} ${strings.sets}",
                                        color = Color.White.copy(alpha = 0.8f),
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    LazyRow(
                                        modifier = Modifier.weight(1f),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        items(muscleGroups) { mg ->
                                            Surface(
                                                shape = RoundedCornerShape(8.dp),
                                                color = Color.White.copy(alpha = 0.2f)
                                            ) {
                                                Text(
                                                    LanguageManager.translateMuscleGroup(mg, strings),
                                                    color = Color.White,
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                                )
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.width(8.dp))

                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                                                                        .background(Color.White.copy(alpha = 0.2f), CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            Icons.Default.ChevronRight,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(22.dp)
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TemplateDetailScreen(
    template: WorkoutTemplate,
    isLbs: Boolean = false,
    isDark: Boolean = false,
    onBackClick: () -> Unit,
    onBackToMain: () -> Unit,
    onWorkoutSaved: () -> Unit = {}
) {
    val viewModel: MainViewModel = viewModel()
    val context = LocalContext.current
    val strings = LanguageManager.getStrings(context)
    val p = appPalette(isDark)
    var selectedExercise by remember { mutableStateOf<ExerciseDefinition?>(null) }
    var selectedGrupa by remember { mutableStateOf("") }
    var selectedProgressFromTemplate by remember { mutableStateOf<String?>(null) }
    val exerciseSummaries by viewModel.exerciseSummaries.collectAsState()
    var templateRecoveryMap by remember { mutableStateOf<Map<String, Double>>(emptyMap()) }

    val exercises = remember {
        mutableStateListOf<TemplateExercise>().apply {
            addAll(template.exercitii)
        }
    }

    LaunchedEffect(exercises) {
        val allNames = exercises.map { it.exercise.nume }
        val uid = UserProfileManager(context).getOwnUserId()
        if (allNames.isNotEmpty()) {
            viewModel.loadExerciseSummaries(uid, allNames)
        }
        templateRecoveryMap = AntrenamentRepository(AppDatabase.getDatabase(context)).getToateRecuperarile(uid).toMap()
    }

    // Refresh periodic ca avertismentul de oboseala sa dispara dupa 24-48h
    LaunchedEffect(Unit) {
        while (true) {
            kotlinx.coroutines.delay(60_000)
            try {
                val uid = UserProfileManager(context).getOwnUserId()
                templateRecoveryMap = AntrenamentRepository(AppDatabase.getDatabase(context)).getToateRecuperarile(uid).toMap()
            } catch (_: Exception) { }
        }
    }

    var workoutStarted by remember { mutableStateOf(false) }
    var currentExerciseIndex by remember { mutableIntStateOf(0) }

    BackHandler {
        when {
            selectedProgressFromTemplate != null -> selectedProgressFromTemplate = null
            selectedExercise != null -> {
                selectedExercise = null
                workoutStarted = false
                currentExerciseIndex = 0
            }
            workoutStarted -> { workoutStarted = false; currentExerciseIndex = 0 }
            else -> onBackClick()
        }
    }

    if (selectedProgressFromTemplate != null) {
        CalendarScreen(
            isLbs = isLbs,
            initialExercise = selectedProgressFromTemplate,
            isDark = isDark,
            onBackClick = { selectedProgressFromTemplate = null }
        )
    } else if (selectedExercise != null) {
        val hasNextExercise = workoutStarted && currentExerciseIndex < exercises.size - 1
        ExerciseInputScreen(
            exercise = selectedExercise!!,
            grupaMusculara = selectedGrupa,
            isDark = isDark,
            onBackClick = {
                selectedExercise = null
                workoutStarted = false
                currentExerciseIndex = 0
            },
            onNextExercise = {
                if (hasNextExercise) {
                    currentExerciseIndex++
                    selectedExercise = exercises[currentExerciseIndex].exercise
                    selectedGrupa = exercises[currentExerciseIndex].grupaMusculara
                } else {
                    selectedExercise = null
                    workoutStarted = false
                    currentExerciseIndex = 0
                }
            },
            onOpenProgress = { name -> selectedProgressFromTemplate = name },
            onWorkoutSaved = onWorkoutSaved,
            strings = strings,
            currentIndex = currentExerciseIndex,
            totalExercises = exercises.size,
            nextExerciseName = exercises.getOrNull(currentExerciseIndex + 1)?.exercise?.nume
        )
    } else {
        val gradientColors = templateGradient(template.nume)

        Scaffold(
            containerColor = bgColor()
        ) { paddingValues ->
            LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = AppConstants.BOTTOM_NAV_PADDING),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.padding(paddingValues)
            ) {
                item {
                    InPageTopActions(
                        onBack = onBackClick,
                        horizontalPadding = 0.dp
                    )
                }
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp)
                            .clip(RoundedCornerShape(8.dp)),
                        shape = RoundedCornerShape(8.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
                    ) {
                        Box(modifier = Modifier.fillMaxSize()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(gradientColors.first())
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Color.Black.copy(alpha = 0.35f))
                            )
                            Image(
                                painter = painterResource(id = templateIcon(template.nume)),
                                contentDescription = null,
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .width(160.dp)
                                    .align(Alignment.CenterEnd)
                                    .alpha(0.55f),
                                contentScale = ContentScale.Crop
                            )
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(22.dp),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    "${exercises.size} ${strings.exercises}  ·  ~${exercises.size * 3}min",
                                    color = Color.White.copy(alpha = 0.85f),
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium
                                )
                                Button(
                                    onClick = {
                                        workoutStarted = true
                                        currentExerciseIndex = 0
                                        selectedExercise = exercises[0].exercise
                                        selectedGrupa = exercises[0].grupaMusculara
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Color.White
                                    ),
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(50.dp),
                                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
                                ) {
                                    Icon(
                                        Icons.Default.PlayArrow,
                                        contentDescription = null,
                                        tint = gradientColors[0],
                                        modifier = Modifier.size(22.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        strings.startWorkout.uppercase(),
                                        color = gradientColors[0],
                                        fontWeight = FontWeight.ExtraBold,
                                        letterSpacing = 2.sp,
                                        fontSize = 14.sp
                                    )
                                }
                            }
                        }
                    }
                }

                items(exercises.size) { index ->
                    val te = exercises[index]
                    val gifUrl = ExerciseGifs.getGif(te.exercise.nume)

                    AppGlassCard(
                        modifier = Modifier
                            .fillMaxWidth(),
                        p = p,
                        cornerRadius = 14.dp,
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxSize(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(90.dp)
                                    .background(if (isDark) DarkCard else SurfaceMutedLight)
                                    .clip(RoundedCornerShape(topStart = 14.dp, bottomStart = 14.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                if (gifUrl != null) {
                                    AsyncImage(
                                        model = gifUrl,
                                        contentDescription = te.exercise.nume,
                                        modifier = Modifier.fillMaxSize(),
                                        contentScale = ContentScale.Crop
                                    )
                                } else {
                                    Icon(
                                        Icons.Default.FitnessCenter,
                                        contentDescription = null,
                                        tint = p.ac.copy(alpha = 0.5f),
                                        modifier = Modifier.size(32.dp)
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.BottomEnd)
                                        .size(24.dp)
                                        .background(p.ac.copy(alpha = 0.85f), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        "${index + 1}",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable {
                                        workoutStarted = true
                                        currentExerciseIndex = index
                                        selectedExercise = te.exercise
                                        selectedGrupa = te.grupaMusculara
                                    }
                            ) {
                                Text(
                                    te.exercise.nume.uppercase(),
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Black,
                                    letterSpacing = 1.sp,
                                    color = p.tp,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    LanguageManager.translateMuscleGroup(te.grupaMusculara, strings),
                                    color = p.ts,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                            Column(
                                modifier = Modifier.clickable {
                                    workoutStarted = true
                                    currentExerciseIndex = index
                                    selectedExercise = te.exercise
                                    selectedGrupa = te.grupaMusculara
                                },
                                horizontalAlignment = Alignment.End
                            ) {
                                Text(
                                    te.exercise.equipment,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = p.ac
                                )
                            }
                            Icon(
                                Icons.Default.ChevronRight,
                                contentDescription = null,
                                tint = p.ts,
                                modifier = Modifier
                                    .size(18.dp)
                                    .padding(end = 12.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                        }
                    }
                }
            }
        }
    }
}
// Componente Muscle Recovery
// ============================================

fun getRecoveryColor(level: Double): Color {
    return when {
        level < 0.3 -> RecoveryGreen
        level < 0.6 -> RecoveryYellow
        level < 0.8 -> RecoveryOrange
        else -> RecoveryRed
    }
}

internal fun getRecoveryLabel(level: Double, strings: Strings): String {
    return when {
        level < 0.05 -> strings.recovered
        level < 0.3 -> strings.almostRecovered
        level < 0.6 -> strings.moderate
        level < 0.8 -> strings.tired
        else -> strings.exhausted
    }
}

internal fun formatTimpRamas(ms: Long, strings: Strings): String {
    if (ms <= 0) return strings.recovered
    val ore = (ms / 3_600_000).toInt()
    val minute = ((ms % 3_600_000) / 60_000).toInt()
    return if (ore > 0) "~${ore}h ${minute}m" else "~${minute}m"
}

@Composable
fun RecoveryBarCard(grupaMusculara: String, modifier: Modifier = Modifier, isDark: Boolean? = null) {
    val context = LocalContext.current
    // Tema APLICAȚIEI (transmisă de apelant), nu tema sistemului — altfel cardul folosea
    // culorile dark chiar și când aplicația e forțată pe light (dar sistemul e pe dark).
    val resolvedDark = isDark ?: isSystemInDarkTheme()
    val strings = LanguageManager.getStrings(context)
    val userId = remember { UserProfileManager(context).getOwnUserId() }
    var groupLevel by remember { mutableStateOf(0.0) }
    var refreshTick by remember { mutableStateOf(0L) }
    LaunchedEffect(grupaMusculara, userId) {
        while (true) {
            kotlinx.coroutines.delay(60_000)
            refreshTick = System.currentTimeMillis()
        }
    }
    LaunchedEffect(grupaMusculara, userId, refreshTick) {
        val repo = AntrenamentRepository(AppDatabase.getDatabase(context))
        val allRecovery = repo.getToateRecuperarile(userId).toMap()
        groupLevel = allRecovery[grupaMusculara] ?: 0.0
    }
    val recoveryPct = ((1.0 - groupLevel) * 100).toInt().coerceIn(0, 100)
    val barColor = getRecoveryColor(groupLevel)
    val animatedLevel by animateFloatAsState(
        targetValue = groupLevel.toFloat(),
        animationSpec = tween(durationMillis = 1000)
    )
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(if (resolvedDark) DarkCard else surfaceColor())
            .border(1.dp, if (resolvedDark) Color.White.copy(alpha = 0.10f) else dividerColor(), RoundedCornerShape(22.dp))
            .padding(16.dp, 14.dp, 20.dp, 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Default.Favorite, null, tint = barColor, modifier = Modifier.size(15.dp))
        Column(modifier = Modifier.weight(1f).padding(start = 14.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(strings.muscleRecovery, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = secondaryTextColor())
                Text("$recoveryPct%", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = barColor, fontFamily = JetBrainsMono)
            }
            Spacer(Modifier.height(7.dp))
            Box(Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(5.dp)).background(TrackSubtle)) {
                Box(Modifier.fillMaxHeight().fillMaxWidth(fraction = (1f - animatedLevel).coerceIn(0f, 1f)).clip(RoundedCornerShape(5.dp)).background(barColor))
            }
        }
    }
}

@Composable
fun RecoveryBarCompact(
    level: Double,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val strings = LanguageManager.getStrings(context)
    val animatedLevel by animateFloatAsState(
        targetValue = level.toFloat(),
        animationSpec = tween(durationMillis = 1000)
    )
    val barColor = getRecoveryColor(level)

    Column(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                strings.muscleRecovery,
                color = secondaryTextColor(),
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            )
            Text(
                "${((1.0 - level) * 100).toInt()}%",
                color = barColor,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                                .background(RecoveryTrack, RoundedCornerShape(4.dp))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(fraction = (1f - animatedLevel).coerceIn(0f, 1f))
                                        .background(barColor, RoundedCornerShape(4.dp))
            )
        }
    }
}

@Composable
fun RecoveryBarForGroup(grupaMusculara: String) {
    val context = LocalContext.current
    val userId = remember { UserProfileManager(context).getOwnUserId() }
    val viewModel: MainViewModel = viewModel()
    var level by remember { mutableStateOf(0.0) }

    LaunchedEffect(grupaMusculara) {
        viewModel.getRecuperareMusculara(userId, grupaMusculara) { level = it }
    }

    var refreshTick by remember { mutableStateOf(0L) }
    LaunchedEffect(grupaMusculara) {
        while (true) {
            delay(30_000)
            refreshTick = System.currentTimeMillis()
        }
    }
    LaunchedEffect(refreshTick, grupaMusculara) {
        viewModel.getRecuperareMusculara(userId, grupaMusculara) { level = it }
    }

    RecoveryBarCompact(
        level = level,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MuscleRecoveryScreen(onBackClick: () -> Unit) {
    val viewModel: MainViewModel = viewModel()
    val context = LocalContext.current
    val strings = LanguageManager.getStrings(context)
    val userId = remember { UserProfileManager(context).getOwnUserId() }
    var recoveryData by remember { mutableStateOf<List<Pair<String, Double>>>(listOf()) }
    var isLoading by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        viewModel.getToateRecuperarile(userId) { data ->
            recoveryData = data
            isLoading = false
        }
    }

    var refreshTick by remember { mutableStateOf(0L) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(30_000)
            refreshTick = System.currentTimeMillis()
        }
    }
    LaunchedEffect(refreshTick) {
        viewModel.getToateRecuperarile(userId) { data ->
            recoveryData = data
        }
    }

    Scaffold(
        containerColor = bgColor()
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            InPageTopActions(onBack = onBackClick, horizontalPadding = 0.dp)
            if (isLoading) {
                Box(
                    modifier = Modifier.fillMaxWidth().padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = accentColor())
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(recoveryData) { (grupa, level) ->
                        val remainingMs = MainViewModel.calculeazaTimpRamas(level, grupa)
                        val barColor = getRecoveryColor(level)
                        val animatedLevel by animateFloatAsState(
                            targetValue = level.toFloat(),
                            animationSpec = tween(durationMillis = 1000)
                        )

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isSystemInDarkTheme()) DarkCard else surfaceColor()
                            ),
                            border = if (isSystemInDarkTheme()) BorderStroke(1.dp, Color.White.copy(alpha = 0.10f)) else null
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        LanguageManager.translateMuscleGroup(grupa, strings),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = textColor(),
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        getRecoveryLabel(level, strings),
                                        color = barColor,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp
                                    )
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(14.dp)
                                                                                .background(RecoveryTrack, RoundedCornerShape(7.dp))
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxHeight()
                    .fillMaxWidth(fraction = (1f - animatedLevel).coerceIn(0f, 1f))
                                                                                        .background(barColor, RoundedCornerShape(7.dp))
                                    )
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        "${(level * 100).toInt()}% ${strings.fatigue}",
                                        color = secondaryTextColor(),
                                        fontSize = 12.sp
                                    )
                                    if (level > 0.05) {
                                        Text(
                                            formatTimpRamas(remainingMs, strings),
                                            color = secondaryTextColor(),
                                            fontSize = 12.sp
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(4.dp))

                                val recHours = when (grupa) {
                                    "Biceps" -> 24L
                                    "Gambe" -> 24L
                                    "Antebrate" -> 24L
                                    "Triceps" -> 48L
                                    "Abdomen" -> 48L
                                    "Umeri" -> 48L
                                    "Piept" -> 48L
                                    "Gat & Trapezi" -> 48L
                                    "Spate" -> 48L
                                    "Picioare" -> 48L
                                    "Fese" -> 48L
                                    else -> 48L
                                }
                                Text(
                                    "${strings.recommendedRecovery}: ~${recHours}h",
                                    color = accentColor().copy(alpha = 0.7f),
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// ============================================
// Ecranul Progres (redesignat cu Line Chart)
// ============================================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarScreen(
    isLbs: Boolean = false,
    initialExercise: String? = null,
    isDark: Boolean,
    onBackClick: () -> Unit
) {
    val viewModel: MainViewModel = viewModel()
    val context = LocalContext.current
    val userId = remember { UserProfileManager(context).getOwnUserId() }
    val strings = LanguageManager.getStrings(context)
    var selectedExercise by remember { mutableStateOf(initialExercise ?: "") }
    var progresData by remember { mutableStateOf<List<ProgresLunar>>(listOf()) }
    var showExerciseSelector by remember { mutableStateOf(initialExercise == null) }
    var selectedGroupFilter by remember { mutableStateOf<String?>(null) }
    var exerciseSearchQuery by remember { mutableStateOf("") }
    var exerciseEquipmentFilter by remember { mutableStateOf<String?>(null) }
    var isListening by remember { mutableStateOf(false) }
    val speechRecognizer = remember { SpeechRecognizer.createSpeechRecognizer(context) }
    fun startVoiceListening() {
        if (!SpeechRecognizer.isRecognitionAvailable(context)) {
            android.widget.Toast.makeText(context, strings.voiceSearchError, android.widget.Toast.LENGTH_SHORT).show()
            return
        }
        isListening = true
        val recognizerIntent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, java.util.Locale.getDefault())
            putExtra(RecognizerIntent.EXTRA_PROMPT, strings.voiceSearch)
        }
        speechRecognizer.setRecognitionListener(object : RecognitionListener {
            override fun onResults(results: Bundle?) {
                val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                if (!matches.isNullOrEmpty()) {
                    exerciseSearchQuery = matches[0]
                }
                isListening = false
            }
            override fun onReadyForSpeech(params: Bundle?) {}
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() { isListening = false }
            override fun onError(error: Int) {
                isListening = false
                android.widget.Toast.makeText(context, strings.voiceSearchError, android.widget.Toast.LENGTH_SHORT).show()
            }
            override fun onPartialResults(partialResults: Bundle?) {}
            override fun onEvent(eventType: Int, params: Bundle?) {}
        })
        speechRecognizer.startListening(recognizerIntent)
    }
    val audioPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) startVoiceListening()
    }
    DisposableEffect(Unit) {
        onDispose { speechRecognizer.cancel(); speechRecognizer.destroy() }
    }
    LaunchedEffect(selectedGroupFilter) {
        exerciseSearchQuery = ""
        exerciseEquipmentFilter = null
    }
    var stats by remember { mutableStateOf(ExerciseStats(0.0, 0, 0.0)) }
    val textSecondary = appPalette(isDark).ts

    BackHandler {
        when {
            initialExercise != null -> onBackClick()
            !showExerciseSelector -> {
                showExerciseSelector = true
                selectedGroupFilter = null
            }
            selectedGroupFilter != null -> selectedGroupFilter = null
            else -> onBackClick()
        }
    }

    LaunchedEffect(initialExercise) {
        if (initialExercise != null) {
            try {
                viewModel.getProgresLunar(userId, initialExercise) { progres -> progresData = progres }
                viewModel.getStatisticiExercitiu(userId, initialExercise) { stats = it }
            } catch (_: Exception) {}
        }
    }

    Scaffold(
        containerColor = bgColor()
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .padding(horizontal = 16.dp)
                .fillMaxSize()
        ) {
            if (initialExercise != null) {
                InPageTopActions(onBack = onBackClick, horizontalPadding = 0.dp)
            }
            if (showExerciseSelector) {
                if (selectedGroupFilter == null) {
                    Text(
                        strings.chooseMuscleGroup,
                        style = MaterialTheme.typography.titleLarge,
                        color = secondaryTextColor(),
                        modifier = Modifier.padding(bottom = 16.dp)
                    )
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        items(DataProvider.grupeMusculare) { group ->
                            val iconRes = when (group) {
                                "Piept" -> R.drawable.ic_piept
                                "Spate" -> R.drawable.ic_spate
                                "Umeri" -> R.drawable.ic_umeri
                                "Biceps" -> R.drawable.ic_biceps
                                "Triceps" -> R.drawable.ic_triceps
                                "Abdomen" -> R.drawable.ic_abdomen
                                "Picioare" -> R.drawable.ic_picioare
                                "Fese" -> R.drawable.ic_fese
                                "Gambe" -> R.drawable.ic_gambe
                                "Antebrate" -> R.drawable.ic_antebrat
                                "Gat & Trapezi" -> R.drawable.ic_gat
                                else -> R.drawable.ic_piept
                            }
                            GlassCard(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { selectedGroupFilter = group },
                                shape = RoundedCornerShape(14.dp),
                                isDark = isDark,
                                contentPadding = PaddingValues(14.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(46.dp)
                                                                                        .background(IconBackground, CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Image(
                                            painter = painterResource(iconRes),
                                            contentDescription = group,
                                            modifier = Modifier.size(36.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(14.dp))
                                    Text(
                                        text = LanguageManager.translateMuscleGroup(group, strings),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = textColor(),
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Icon(
                                        Icons.Default.ChevronRight,
                                        contentDescription = null,
                                        tint = accentColor(),
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                        }
                    }
                } else {
                    TextButton(onClick = { selectedGroupFilter = null }) {                            IconButton(onClick = { selectedGroupFilter = null }) {
                            Icon(painterResource(R.drawable.ic_back_arrow), contentDescription = strings.back, tint = textSecondary)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("< ${strings.back} ${strings.muscleGroups.lowercase()}", color = accentColor())
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        LanguageManager.translateMuscleGroup(selectedGroupFilter!!, strings).uppercase(),
                        style = MaterialTheme.typography.titleLarge,
                        color = textColor(),
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )
                    // Search + Equipment Filter
                    OutlinedTextField(
                        value = exerciseSearchQuery,
                        onValueChange = { exerciseSearchQuery = it },
                        placeholder = { Text(strings.search, color = textSecondary) },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = textSecondary) },
                        trailingIcon = {
                            Row {
                                // Mic button for voice search
                                IconButton(
                                    onClick = {
                                        if (isListening) {
                                            speechRecognizer.stopListening()
                                            isListening = false
                                        } else if (ActivityCompat.checkSelfPermission(context, android.Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
                                            startVoiceListening()
                                        } else {
                                            audioPermissionLauncher.launch(android.Manifest.permission.RECORD_AUDIO)
                                        }
                                    }
                                ) {
                                    Icon(
                                        imageVector = if (isListening) Icons.Default.Mic else Icons.Default.MicNone,
                                        contentDescription = strings.voiceSearch,
                                        tint = if (isListening) accentColor() else textSecondary
                                    )
                                }
                                // Clear button
                                if (exerciseSearchQuery.isNotEmpty()) {
                                    IconButton(onClick = { exerciseSearchQuery = "" }) {
                                        Icon(Icons.Default.Clear, contentDescription = strings.clear, tint = textSecondary)
                                    }
                                }
                            }
                        },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = accentColor(),
                            unfocusedBorderColor = dividerColor(),
                            cursorColor = accentColor(),
                            focusedTextColor = textColor(),
                            unfocusedTextColor = textColor(),
                            focusedContainerColor = cardColor().copy(alpha = 0.5f),
                            unfocusedContainerColor = cardColor().copy(alpha = 0.5f)
                        ),
                        shape = RoundedCornerShape(12.dp)
                    )
                    val currentGroupFilter2 = selectedGroupFilter
                    val allEquipTypes = remember(currentGroupFilter2) {
                        val equips = if (currentGroupFilter2 != null) {
                            DataProvider.getDeduplicatedExercises(currentGroupFilter2)
                                .map { it.equipment }.filter { it.isNotEmpty() }.distinct().sorted()
                        } else emptyList()
                        equips
                    }
                    if (allEquipTypes.size > 1) {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(bottom = 10.dp)) {
                            item {
                                FilterChip(
                                    selected = exerciseEquipmentFilter == null,
                                    onClick = { exerciseEquipmentFilter = null },
                                    label = { Text(strings.all, fontSize = 12.sp) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = accentColor(),
                                        selectedLabelColor = Color.White
                                    ),
                                    shape = RoundedCornerShape(8.dp)
                                )
                            }
                            items(allEquipTypes) { equip ->
                                FilterChip(
                                    selected = exerciseEquipmentFilter == equip,
                                    onClick = { exerciseEquipmentFilter = if (exerciseEquipmentFilter == equip) null else equip },
                                    label = { Text(equip, fontSize = 12.sp) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = accentColor(),
                                        selectedLabelColor = Color.White
                                    ),
                                    shape = RoundedCornerShape(8.dp)
                                )
                            }
                        }
                    }
                    val currentGroupFilter = selectedGroupFilter
                    val allGroupExercises = remember(currentGroupFilter) {
                        if (currentGroupFilter != null) DataProvider.getDeduplicatedExercises(currentGroupFilter) else emptyList()
                    }
                    val filteredGroupExercises = remember(allGroupExercises, exerciseSearchQuery, exerciseEquipmentFilter) {
                        allGroupExercises.filter { ex ->
                            val matchesSearch = exerciseSearchQuery.isBlank() ||
                                ex.name.contains(exerciseSearchQuery, ignoreCase = true) ||
                                ex.equipment.contains(exerciseSearchQuery, ignoreCase = true)
                            val matchesEquip = exerciseEquipmentFilter == null ||
                                ex.equipment == exerciseEquipmentFilter
                            matchesSearch && matchesEquip
                        }
                    }
                    Text(
                        text = "${"$"}{filteredGroupExercises.size} ${"$"}{strings.exercises}",
                        fontSize = 12.sp,
                        color = textSecondary,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        if (filteredGroupExercises.isEmpty()) {
                            item {
                                Column(
                                    modifier = Modifier.fillMaxWidth().padding(32.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Icon(
                                        Icons.Default.Search,
                                        contentDescription = null,
                                        tint = textSecondary.copy(alpha = 0.4f),
                                        modifier = Modifier.size(48.dp)
                                    )
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Text(
                                        strings.noExercisesFound,
                                        color = textSecondary,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                    Text(
                                        strings.tryDifferentFilter,
                                        color = textSecondary.copy(alpha = 0.6f),
                                        fontSize = 12.sp
                                    )
                                }
                            }
                        }
                        items(filteredGroupExercises) { exercitiu ->
                            GlassCard(
                                modifier = Modifier
                                    .clickable {
                                        selectedExercise = exercitiu.nume
                                        showExerciseSelector = false
                                        selectedGroupFilter = null
                                        viewModel.getProgresLunar(userId, exercitiu.nume) { progres ->
                                            progresData = progres
                                        }
                                        viewModel.getStatisticiExercitiu(userId, exercitiu.nume) { stats = it }
                                    },
                                shape = RoundedCornerShape(14.dp),
                                isDark = isDark,
                                contentPadding = PaddingValues(14.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(42.dp)
                                                                                        .background(DarkRed.copy(alpha = 0.2f), CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            Icons.Default.DirectionsBike,
                                            contentDescription = null,
                                            tint = accentColor(),
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(14.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = exercitiu.nume,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = textColor(),
                                            fontWeight = FontWeight.Medium,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = LanguageManager.translateMuscleGroup(exercitiu.group, strings),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = secondaryTextColor()
                                        )
                                    }
                                    Icon(
                                        Icons.Default.TrendingUp,
                                        contentDescription = null,
                                        tint = accentColor().copy(alpha = 0.6f),
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    isDark = isDark,
                    contentPadding = PaddingValues(20.dp)
                ) {
                    Column {
                        Text(
                            selectedExercise.uppercase(),
                            style = MaterialTheme.typography.headlineSmall,
                            color = textColor(),
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(strings.monthlyProgress, color = secondaryTextColor(), fontSize = 14.sp)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatPill(strings.maxWeight, weightLabel(stats.maxGreutate, isLbs), Modifier.weight(1f), isDark)
                    StatPill(strings.maxReps, "${stats.maxRepetari}", Modifier.weight(1f), isDark)
                    StatPill(strings.maxSet, weightLabel(stats.maxVolumSet, isLbs), Modifier.weight(1f), isDark)
                }

                Spacer(modifier = Modifier.height(16.dp))

                if (progresData.isEmpty()) {
                    GlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        isDark = isDark,
                        contentPadding = PaddingValues(32.dp)
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                Icons.Default.Info,
                                contentDescription = null,
                                tint = secondaryTextColor(),
                                modifier = Modifier.size(48.dp)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(strings.noDataYet, color = secondaryTextColor(), fontSize = 16.sp)
                            Text(
                                strings.completeWorkoutsToSee,
                                color = secondaryTextColor().copy(alpha = 0.7f),
                                fontSize = 13.sp,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                } else {
                    val chartData = progresData.map { p ->
                        val parts = p.luna.split("-")
                        val monthName = when (parts.getOrElse(1) { "" }) {
                            "01" -> strings.jan; "02" -> strings.feb; "03" -> strings.mar
                            "04" -> strings.apr; "05" -> strings.may; "06" -> strings.jun
                            "07" -> strings.jul; "08" -> strings.aug; "09" -> strings.sep
                            "10" -> strings.oct; "11" -> strings.nov; "12" -> strings.dec
                            else -> p.luna
                        }
                        monthName to p.greutateMaxima
                    }

                    GlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        isDark = isDark,
                        contentPadding = PaddingValues(16.dp)
                    ) {
                        Column {
                            Text(strings.weightProgression, color = textColor(), fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Spacer(modifier = Modifier.height(8.dp))
                            LineChart(
                                data = chartData,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(220.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    GlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        isDark = isDark,
                        contentPadding = PaddingValues(14.dp)
                    ) {
                        Column {
                            Text(strings.monthlyDetails, color = textColor(), fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Spacer(modifier = Modifier.height(8.dp))

                            GlassCard(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(8.dp),
                                isDark = isDark,
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(strings.month, color = textColor(), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    Text("${strings.max} ${if (isLbs) strings.lbs else strings.kg}", color = textColor(), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                }
                            }

                            Spacer(modifier = Modifier.height(4.dp))

                            progresData.reversed().forEachIndexed { index, progres ->
                                val bg = if (index % 2 == 0) cardColor() else surfaceColor()
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(containerColor = bg),
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 14.dp, vertical = 10.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(progres.luna, color = textColor(), fontSize = 13.sp)
                                        Box(
                                            modifier = Modifier
                                                                                                .background(DarkRed.copy(alpha = 0.2f), RoundedCornerShape(6.dp))
                                                .padding(horizontal = 10.dp, vertical = 4.dp)
                                        ) {
                                            Text(
                                                "${weightLabel(progres.greutateMaxima, isLbs)}",
                                                 color = accentColor(),
                                                 fontWeight = FontWeight.Bold,
                                                 fontSize = 13.sp,
                                                 fontFamily = JetBrainsMono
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
}

// ============================================
// Profile Screen
// ============================================

/** Paletă de culori pentru pagina Profile, adaptată la tema aplicației (dark / light). */
private data class ProfilePalette(
    val bg: Color,
    val sf: Color,
    val cr: Color,
    val bd: Color,
    val tp: Color,
    val ts: Color,
    val tt: Color,
    val ac: Color,
    val acg: Color,
    val acs: Color,
    val gn: Color,
    val gns: Color,
    val am: Color,
    val ams: Color,
    val bl: Color,
    val bls: Color,
    val pu: Color,
    val pus: Color,
    val rs: Color,
    val rss: Color
)

private fun profilePalette(isDark: Boolean): ProfilePalette {
    val k = Kinetic.colors(isDark)
    val red = k.accent
    val ink = k.t1
    return ProfilePalette(
        bg = k.bg,
        sf = k.bg,
        cr = if (isDark) Color.White.copy(alpha = 0.025f) else Color.Black.copy(alpha = 0.04f),
        bd = if (isDark) Color.White.copy(alpha = 0.04f) else Color.Black.copy(alpha = 0.08f),
        tp = k.t1,
        ts = if (isDark) ink.copy(alpha = 0.48f) else LightTextSecondary,
        tt = if (isDark) ink.copy(alpha = 0.18f) else LightTextSecondary.copy(alpha = 0.45f),
        ac = red,
        acg = red.copy(alpha = 0.2f),
        acs = red.copy(alpha = 0.07f),
        // 1. Un accent, nu cinci: verde/ambră/albastru/violet/roz devin trepte de neutru.
        gn = ink.copy(alpha = 0.85f),
        gns = ink.copy(alpha = 0.06f),
        am = ink.copy(alpha = 0.70f),
        ams = ink.copy(alpha = 0.06f),
        bl = ink.copy(alpha = 0.55f),
        bls = ink.copy(alpha = 0.06f),
        pu = ink.copy(alpha = 0.45f),
        pus = ink.copy(alpha = 0.06f),
        rs = ink.copy(alpha = 0.35f),
        rss = ink.copy(alpha = 0.06f)
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ProfileScreen(
    isDark: Boolean,
    preferencesManager: PreferencesManager,
    userProfileManager: UserProfileManager,
    strings: Strings,
    onLanguageClick: () -> Unit,
    onUnitsClick: () -> Unit,
    onLogout: () -> Unit,
    onProfileChanged: () -> Unit = {},
    onBiometricClick: () -> Unit,
    onBiometricChartsClick: () -> Unit = {},
    onNameChanged: (String) -> Unit = {},
    lastBiometric: BiometricEntity? = null,
    weeksSinceMeasurement: Int = -1,
    hasBiometricData: Boolean = false,
    totalWorkouts: Int = 0,
    currentStreak: Int = 0,
    bestStreak: Int = 0,
    totalVolume: Double = 0.0,
    earnedBadges: List<BadgeEntity> = emptyList(),
    allBiometrics: List<BiometricEntity> = emptyList(),
    paddingValues: PaddingValues = PaddingValues(),
    subscriptionTier: SubscriptionTier = SubscriptionTier.FREE,
    onBioChanged: (String) -> Unit = {},
    onPhotoChanged: (String) -> Unit = {},
    onChangePassword: (String, String) -> Unit = { _, _ -> },
    onDeleteAccount: (String?, (String?) -> Unit) -> Unit = { _, _ -> },
    onNotification: () -> Unit = {}
) {
    val p = profilePalette(isDark)
    val context = androidx.compose.ui.platform.LocalContext.current

    val profile = userProfileManager.getOwnProfile()
    var profileName by remember { mutableStateOf(profile?.name?.ifBlank { null } ?: strings.guest) }
    var profileBio by remember { mutableStateOf(profile?.bio ?: "") }
    var profilePhotoUri by remember { mutableStateOf(profile?.photoUri ?: "") }
    val initials = profileName.split(" ").mapNotNull { it.firstOrNull() }.take(2).joinToString("").uppercase()

    var showEditDialog by remember { mutableStateOf(false) }
    var showPasswordChangeDialog by remember { mutableStateOf(false) }
    var showDeleteAccountDialog by remember { mutableStateOf(false) }
    var isDeletingAccount by remember { mutableStateOf(false) }
    var selectedBadge by remember { mutableStateOf<BadgeEntity?>(null) }
    // Cache-busting local: la fiecare poză nouă forțăm reload-ul în acest ecran
    var photoVersion by remember { mutableIntStateOf(0) }

    // Progres real per badge pentru cele blocate (ex: 3/10 PR-uri)
    var badgeProgress by remember { mutableStateOf<Map<String, Pair<Int, Int>>>(emptyMap()) }
    LaunchedEffect(Unit) {
        kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            val db = AppDatabase.getDatabase(context)
            val uid = userProfileManager.getOwnUserId()
            computeBadgeProgress(db, uid)
        }.let { badgeProgress = it }
    }

    // ── Poză de profil: alege din galerie → upload direct (fără crop) ──
    // Crop-ul clasic ("com.android.camera.action.CROP") e deprecated și instabil
    // pe Android 11+ — uploadăm poza originală, fără pasul intermediar de crop.
    fun uploadPickedPhoto(uri: android.net.Uri) {
        kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.IO + kotlinx.coroutines.Job()).launch {
            try {
                val uid = userProfileManager.getOwnUserId()
                val downloadUrl = FirestoreHelper().uploadProfilePhoto(context, uid, uri)
                withContext(kotlinx.coroutines.Dispatchers.Main) {
                    profilePhotoUri = downloadUrl
                    photoVersion++
                }
                userProfileManager.saveOwnProfile(profileName, downloadUrl, profileBio)
                // Doar URL-urile reale (Supabase Storage) se sincronizează în cloud;
                // URI-urile locale file:// rămân doar pe acest device.
                if (downloadUrl.startsWith("http")) {
                    try { FirestoreHelper().saveUserProfile(uid, profileName, downloadUrl, profileBio) } catch (_: Exception) {}
                    try {
                        val db = AppDatabase.getDatabase(context)
                        SocialRepository(db).syncUserProfile(uid, profileName, downloadUrl)
                    } catch (_: Exception) {}
                }
                withContext(kotlinx.coroutines.Dispatchers.Main) { onPhotoChanged(downloadUrl) }
            } catch (e: Exception) {
                withContext(kotlinx.coroutines.Dispatchers.Main) {
                    android.widget.Toast.makeText(context, "Failed to upload photo: ${e.message}", android.widget.Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    val photoPickerLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let { picked -> uploadPickedPhoto(picked) }
    }

    val allBadgesList = BadgeEngine.ALL_BADGES
    val earnedKeys = earnedBadges.map { it.key }.toSet()

    val isLbs = preferencesManager.isLbs()
    val weightKg = preferencesManager.getUserWeight()
    val heightCm = preferencesManager.getUserHeight()
    val displayWeight = if (isLbs) weightKg * 2.20462f else weightKg
    val weightUnit = if (isLbs) "lbs" else strings.kg
    val bmi = if (heightCm > 0f) weightKg / ((heightCm / 100f) * (heightCm / 100f)) else 0f
    val bmiLabel = when {
        bmi < 18.5f -> "Under"
        bmi < 25f -> "Normal"
        bmi < 30f -> "Over"
        else -> "Obese"
    }
    val bmiColor = when {
        bmi < 18.5f -> p.am
        bmi < 25f -> p.gn
        bmi < 30f -> p.am
        else -> p.ac
    }

    // Motor XP volcanic (Faza 4): curbă 1000 + 250×(n−1), tier după nivel
    val xp = totalWorkouts * 100
    val levelState = com.example.kinetic.shared.XpMath.levelFromXp(xp)
    val level = levelState.level
    val levelRem = levelState.xpIntoLevel
    val levelProgress = levelState.progress
    val volcanicTier = com.example.kinetic.shared.XpMath.tierForLevel(level)
    // Accentul rangului: Fitness Legend Ember, Champion gold, Elite aqua,
    // Pro Athlete gold deschis, restul gri.
    val tierAccent = when {
        volcanicTier.equals("Fitness Legend", ignoreCase = true) -> com.example.kinetic.ui.theme.Ember
        volcanicTier.equals("Champion", ignoreCase = true) -> com.example.kinetic.ui.theme.TanGoldDial
        volcanicTier.equals("Elite", ignoreCase = true) -> com.example.kinetic.ui.theme.BadgeTierAqua
        volcanicTier.equals("Pro Athlete", ignoreCase = true) -> com.example.kinetic.ui.theme.BadgeTierGold
        else -> p.ts
    }

    val memberSince = remember {
        (com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.metadata?.creationTimestamp)
            ?.let { SimpleDateFormat("MMM yyyy", Locale.getDefault()).format(java.util.Date(it)) }
            ?: ""
    }

    val langName = remember(LanguageManager.getLanguage()) {
        getLanguageOptions(strings).firstOrNull { it.code == LanguageManager.getLanguage() }?.name ?: ""
    }

    val tierLabel = when (subscriptionTier) {
        SubscriptionTier.FREE -> strings.tierFree
        SubscriptionTier.PREMIUM_MONTHLY -> strings.tierPro
        SubscriptionTier.PREMIUM_ANNUAL -> strings.tierProPlus
        SubscriptionTier.PRO_LIFETIME -> strings.tierLifetime
    }
    val tierColor = when (subscriptionTier) {
        SubscriptionTier.FREE -> p.ts
        SubscriptionTier.PREMIUM_MONTHLY -> p.ac
        SubscriptionTier.PREMIUM_ANNUAL -> p.tp
        SubscriptionTier.PRO_LIFETIME -> p.tp
    }

    val lastWeight = lastBiometric?.weightKg
    val prevWeight = run {
        val withWeight = allBiometrics.filter { it.weightKg > 0 }
        if (withWeight.size >= 2) withWeight[withWeight.size - 2].weightKg else null
    }
    val delta = if (lastWeight != null && prevWeight != null) lastWeight - prevWeight else null
    val deltaDisplay = delta?.let {
        val d = if (isLbs) it * 2.20462 else it
        String.format(Locale.US, "%+.1f %s", d, weightUnit)
    }
    val deltaIcon = if (delta != null && delta > 0) Icons.Default.TrendingUp else Icons.Default.TrendingDown
    val deltaTint = when { delta == null -> p.ts; delta < 0 -> p.gn; else -> p.am }
    val timeLabel = when {
        weeksSinceMeasurement == 0 -> strings.thisWeek
        weeksSinceMeasurement > 0 -> "$weeksSinceMeasurement ${strings.weeksAgo}"
        else -> ""
    }

    val goalKeys = listOf("strength", "mass", "weight_loss", "maintenance")
    val goalLabels = listOf(strings.goalStrength, strings.goalMass, strings.goalWeightLoss, strings.goalMaintenance)
    val expKeys = listOf("beginner", "intermediate", "advanced")
    val expLabels = listOf(strings.beginnerLabel, strings.intermediateLabel, strings.advancedLabel)
    val equipKeys = listOf("full_gym", "home_dumbbells", "home_no_equipment")
    val equipLabels = listOf(strings.fullGym, strings.homeDumbbells, strings.homeNoEquip)
    var goalKey by remember(preferencesManager.getFitnessGoal()) { mutableStateOf(preferencesManager.getFitnessGoal()) }
    var expKey by remember(preferencesManager.getExperienceLevel()) { mutableStateOf(preferencesManager.getExperienceLevel()) }
    var equipKey by remember(preferencesManager.getEquipmentAvailable()) { mutableStateOf(preferencesManager.getEquipmentAvailable()) }

    val goalSel = goalKeys.indexOf(goalKey).let { if (it >= 0) it else 0 }
    val expSel = expKeys.indexOf(expKey).let { if (it >= 0) it else 1 }
    val equipSel = equipKeys.indexOf(equipKey).let { if (it >= 0) it else 0 }
    val sessions = preferencesManager.getSessionsPerWeek()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent),
        contentAlignment = Alignment.TopCenter
    ) {
        var visibleItems by remember { mutableIntStateOf(0) }
        var expandedMetrics by remember { mutableStateOf(true) }
        var expandedTraining by remember { mutableStateOf(false) }
        var expandedAccount by remember { mutableStateOf(false) }
        LaunchedEffect(Unit) {
            // Fade-in rapid: toate secțiunile apar simultan (300ms), fără stagger
            visibleItems = 8
        }

        Column(
            modifier = Modifier
                .widthIn(max = 420.dp)
                .fillMaxWidth()
                .fillMaxHeight()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(
                    top = paddingValues.calculateTopPadding(),
                    bottom = AppConstants.BOTTOM_NAV_PADDING
                ),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            ProfileHeader(
                p = p,
                title = "",
                subtitle = "LV $level · $volcanicTier",
                onNotification = onNotification,
                onEdit = { showEditDialog = true }
            )

            ProfileHero(
                strings = strings,
                p = p,
                profileName = profileName,
                initials = initials,
                profileBio = profileBio,
                profilePhotoUri = cacheBustedPhotoUrl(profilePhotoUri, photoVersion),
                onAvatarClick = { photoPickerLauncher.launch("image/*") },
                tierLabel = tierLabel,
                tierColor = tierColor,
                tierAccent = tierAccent,
                volcanicTierLabel = volcanicTier,
                onRankBadgeLongPress = { RankUpTestTrigger.triggerNext() },
                level = level,
                xpText = "$levelRem / ${levelState.xpForNext} ${strings.xp}",
                levelProgress = levelProgress,
                totalWorkouts = totalWorkouts,
                currentStreak = currentStreak,
                bestStreak = bestStreak,
                totalVolume = totalVolume,
                workoutsLabel = strings.workoutsLabel.ifBlank { "Workouts" }.uppercase(),
                volumeLabel = strings.totalVolumeLabel.ifBlank { "Volume" }.uppercase(),
                weightUnit = weightUnit
            )

            // ── Accordion: Măsurători ──
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expandedMetrics = !expandedMetrics }
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    strings.measurements.ifBlank { "MEASUREMENTS" }.uppercase(),
                    color = p.tp,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    imageVector = if (expandedMetrics) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                    contentDescription = if (expandedMetrics) "Collapse" else "Expand",
                    tint = p.ts
                )
            }
            if (expandedMetrics) {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    SectionLabel(p, strings.personalInfo.ifBlank { "BODY METRICS" }.uppercase())
                    BodyMetricsCard(
                        p = p,
                        strings = strings,
                        weightValue = String.format(Locale.US, "%.0f", displayWeight),
                        weightUnit = weightUnit,
                        heightValue = String.format(Locale.US, "%.0f", heightCm),
                        heightUnit = "cm",
                        bmiValue = String.format(Locale.US, "%.1f", bmi),
                        bmiLabel = bmiLabel,
                        bmiColor = bmiColor,
                        waterText = "${preferencesManager.getWaterGoalMl()} ${strings.ml}",
                        memberSince = memberSince
                    )
                    SectionLabel(p, strings.biometricTracking.ifBlank { "BIOMETRIC" }.uppercase())
                    BiometricCard(
                        p = p,
                        strings = strings,
                        deltaIcon = deltaIcon,
                        deltaText = deltaDisplay ?: "",
                        deltaTint = deltaTint,
                        timeLabel = timeLabel,
                        lastWeightText = if (lastWeight != null) {
                            val v = if (isLbs) lastWeight * 2.20462 else lastWeight
                            String.format(Locale.US, "%s: %.1f %s", strings.weight, v, weightUnit)
                        } else "",
                        bodyFatText = (lastBiometric?.bodyFatPercent ?: 0.0).takeIf { it > 0 }?.let {
                            String.format(Locale.US, "%s: %.1f%s", strings.bodyFat, it, strings.percent)
                        } ?: "",
                        onMeasure = onBiometricClick,
                        onChart = onBiometricChartsClick,
                        measureLabel = strings.addMeasurement.ifBlank { "Measure" },
                        chartLabel = strings.progressChart.ifBlank { "Chart" }
                    )
                }
            }

            // ── Accordion: Antrenament ──
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expandedTraining = !expandedTraining }
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    strings.trainingSectionLabel.ifBlank { "TRAINING" }.uppercase(),
                    color = p.tp,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    imageVector = if (expandedTraining) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                    contentDescription = if (expandedTraining) "Collapse" else "Expand",
                    tint = p.ts
                )
            }
            if (expandedTraining) {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    SectionLabel(p, strings.badges.ifBlank { "BADGES" }.uppercase())
                    BadgesGrid(
                        p = p,
                        badges = allBadgesList,
                        earnedKeys = earnedKeys,
                        badgeProgress = badgeProgress,
                        onBadgeClick = { selectedBadge = it }
                    )
                    SectionLabel(p, strings.trainingSectionLabel.ifBlank { "TRAINING" }.uppercase())
                    TrainingCard(
                        p = p,
                        strings = strings,
                        goalLabels = goalLabels,
                        goalSel = goalSel,
                        expLabels = expLabels,
                        expSel = expSel,
                        equipLabels = equipLabels,
                        equipSel = equipSel,
                        sessions = sessions,
                        onGoalChange = { i ->
                            val newKey = goalKeys[i]
                            goalKey = newKey
                            preferencesManager.setFitnessGoal(newKey)
                            onProfileChanged()
                        },
                        onExpChange = { i ->
                            val newKey = expKeys[i]
                            expKey = newKey
                            preferencesManager.setExperienceLevel(newKey)
                            onProfileChanged()
                        },
                        onEquipChange = { i ->
                            val newKey = equipKeys[i]
                            equipKey = newKey
                            preferencesManager.setEquipmentAvailable(newKey)
                            onProfileChanged()
                        }
                    )
                }
            }

            // ── Accordion: Cont ──
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expandedAccount = !expandedAccount }
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    strings.account.ifBlank { "ACCOUNT" }.uppercase(),
                    color = p.tp,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    imageVector = if (expandedAccount) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                    contentDescription = if (expandedAccount) "Collapse" else "Expand",
                    tint = p.ts
                )
            }
            if (expandedAccount) {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    val exportScope = rememberCoroutineScope()
                    SectionLabel(p, strings.settingsAndMore.ifBlank { "SETTINGS" }.uppercase())
                    var notifOn by remember { mutableStateOf(preferencesManager.isBiometricReminderEnabled()) }
                    var mfaEnabled by remember { mutableStateOf(MfaManager().isEnrolled()) }
                    var showMfaSettings by remember { mutableStateOf(false) }
                    var showMfaEnroll by remember { mutableStateOf(false) }
                    SettingsCard(
                        p = p,
                        strings = strings,
                        languageValue = langName,
                        unitsValue = weightUnit,
                        notifOn = notifOn,
                        onNotifToggle = { enabled ->
                            notifOn = enabled
                            preferencesManager.setBiometricReminderEnabled(enabled)
                            val receiver = BiometricReminderReceiver()
                            if (enabled) receiver.scheduleWeekly(context) else receiver.cancelAlarm(context)
                        },
                        onLanguageClick = onLanguageClick,
                        onUnitsClick = onUnitsClick,
                        onPasswordClick = { showPasswordChangeDialog = true },
                        mfaEnabled = mfaEnabled,
                        onMfaClick = {
                            mfaEnabled = MfaManager().isEnrolled()
                            showMfaSettings = true
                        }
                    )
                    if (showMfaSettings) {
                        MfaSettingsDialog(
                            language = LanguageManager.getLanguage(),
                            enrolled = mfaEnabled,
                            onDismiss = { showMfaSettings = false },
                            onEnable = {
                                showMfaSettings = false
                                showMfaEnroll = true
                            },
                            onEnrolledChanged = { mfaEnabled = it }
                        )
                    }
                    if (showMfaEnroll) {
                        MfaEnrollmentDialog(
                            language = LanguageManager.getLanguage(),
                            showSkip = false,
                            onDismiss = {
                                showMfaEnroll = false
                                mfaEnabled = MfaManager().isEnrolled()
                            }
                        )
                    }
                    DangerZone(
                        p = p,
                        strings = strings,
                        onDelete = { showDeleteAccountDialog = true },
                        onLogout = onLogout,
                        onExport = {
                            exportScope.launch {
                                val uid = userProfileManager.getOwnUserId()
                                val json = withContext(Dispatchers.IO) {
                                    runCatching {
                                        val local = BackupExporter.exportToJson(
                                            context, AppDatabase.getDatabase(context), uid
                                        )
                                        val root = org.json.JSONObject(local)
                                        // Datele din Postgres (sync + social) nu sunt în Room.
                                        runCatching { NetworkClient.api.exportUserData(uid) }
                                            .getOrNull()
                                            ?.let { root.put("server", org.json.JSONObject(it)) }
                                        root.toString(2)
                                    }.getOrNull()
                                }
                                if (json != null) {
                                    runCatching { BackupExporter.shareBackup(context, json) }
                                        .onFailure {
                                            android.widget.Toast.makeText(
                                                context, "Export failed", android.widget.Toast.LENGTH_SHORT
                                            ).show()
                                        }
                                } else {
                                    android.widget.Toast.makeText(
                                        context, "Export failed", android.widget.Toast.LENGTH_SHORT
                                    ).show()
                                }
                            }
                        }
                    )
                }
            }
        }
    }

    selectedBadge?.let { badge ->
        val translated = LanguageManager.getTranslatedBadge(badge.key)
        AlertDialog(
            onDismissRequest = { selectedBadge = null },
            containerColor = p.sf,
            titleContentColor = p.tp,
            textContentColor = p.ts,
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        painter = painterResource(BadgeEngine.badgeIconRes(badge.key)),
                        contentDescription = badge.title,
                        modifier = Modifier.size(32.dp),
                        colorFilter = androidx.compose.ui.graphics.ColorFilter.tint(p.ac)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(translated.title, fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Column {
                    Text(translated.description, fontSize = 14.sp, color = p.ts)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(strings.howToGet, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = p.ac)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(translated.hint, fontSize = 14.sp, color = p.tp)
                }
            },
            confirmButton = {
                TextButton(onClick = { selectedBadge = null }) {
                    Text("OK", color = p.ac, fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    if (showEditDialog) {
        var nameText by remember { mutableStateOf(profileName) }
        var weightTextEdit by remember { mutableStateOf(String.format(Locale.US, "%.1f", displayWeight).trimEnd('0', '.')) }
        var heightTextEdit by remember { mutableStateOf(String.format(Locale.US, "%.1f", heightCm).trimEnd('0', '.')) }
        var bioEdit by remember { mutableStateOf(profileBio) }

        @Composable
        fun fieldColors() = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = p.ac,
            unfocusedBorderColor = p.ts,
            cursorColor = p.ac,
            focusedTextColor = p.tp,
            unfocusedTextColor = p.tp,
            focusedLabelColor = p.ac,
            unfocusedLabelColor = p.ts
        )

        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            containerColor = p.sf,
            titleContentColor = p.tp,
            textContentColor = p.ts,
            title = { Text(strings.editProfile.ifBlank { "Edit Profile" }, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = nameText,
                        onValueChange = { nameText = it },
                        label = { Text(strings.nameField) },
                        singleLine = true,
                        colors = fieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = weightTextEdit,
                            onValueChange = { weightTextEdit = it },
                            label = { Text("${strings.weight} ($weightUnit)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            colors = fieldColors(),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = heightTextEdit,
                            onValueChange = { heightTextEdit = it },
                            label = { Text("${strings.height} (cm)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            colors = fieldColors(),
                            modifier = Modifier.weight(1f)
                        )
                    }
                    OutlinedTextField(
                        value = bioEdit,
                        onValueChange = { bioEdit = it },
                        label = { Text(strings.bio) },
                        maxLines = 3,
                        colors = fieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val newName = nameText.trim()
                    val newBio = bioEdit.trim()
                    val newW = weightTextEdit.toFloatOrNull()
                    val newH = heightTextEdit.toFloatOrNull()
                    if (newName.isNotBlank() && newName != profileName) {
                        profileName = newName
                        onNameChanged(newName)
                        userProfileManager.saveOwnProfile(newName, profile?.photoUri ?: "")
                        val uid = userProfileManager.getOwnUserId()
                        if (uid != "local_user") {
                            kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.IO + kotlinx.coroutines.Job()).launch {
                                try { FirestoreHelper().saveUserProfile(uid, newName, profile?.photoUri ?: "") } catch (_: Exception) {}
                                try { AuthManager(context).updateDisplayName(newName) } catch (_: Exception) {}
                                try {
                                    val db = AppDatabase.getDatabase(context)
                                    SocialRepository(db).syncUserProfile(uid, newName, profile?.photoUri ?: "")
                                } catch (_: Exception) {}
                            }
                        }
                    }
                    if (newBio != profileBio) {
                        profileBio = newBio
                        onBioChanged(newBio)
                        userProfileManager.saveBio(newBio)
                        val uid = userProfileManager.getOwnUserId()
                        if (uid != "local_user") {
                            kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.IO + kotlinx.coroutines.Job()).launch {
                                try { FirestoreHelper().saveBio(uid, newBio) } catch (_: Exception) {}
                            }
                        }
                    }
                    if (newW != null) preferencesManager.setUserWeight(if (isLbs) newW / 2.20462f else newW)
                    if (newH != null) preferencesManager.setUserHeight(newH)
                    onProfileChanged()
                    showEditDialog = false
                }) {
                    Text(strings.confirm, color = p.ac, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditDialog = false }) {
                    Text(strings.cancel, color = p.ts)
                }
            }
        )
    }

    if (showPasswordChangeDialog) {
        var currentPassword by remember { mutableStateOf("") }
        var newPassword by remember { mutableStateOf("") }
        var confirmPassword by remember { mutableStateOf("") }
        var passwordError by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showPasswordChangeDialog = false },
            containerColor = p.sf,
            titleContentColor = p.tp,
            textContentColor = p.ts,
            title = { Text(strings.changePassword.ifBlank { "Change Password" }, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = currentPassword,
                        onValueChange = { currentPassword = it; passwordError = "" },
                        label = { Text(strings.currentPassword) },
                        visualTransformation = androidx.compose.ui.text.input.PasswordVisualTransformation(),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = p.ac,
                            unfocusedBorderColor = p.ts,
                            cursorColor = p.ac,
                            focusedTextColor = p.tp,
                            unfocusedTextColor = p.tp
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = newPassword,
                        onValueChange = { newPassword = it; passwordError = "" },
                        label = { Text(strings.newPassword) },
                        visualTransformation = androidx.compose.ui.text.input.PasswordVisualTransformation(),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = p.ac,
                            unfocusedBorderColor = p.ts,
                            cursorColor = p.ac,
                            focusedTextColor = p.tp,
                            unfocusedTextColor = p.tp
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = confirmPassword,
                        onValueChange = { confirmPassword = it; passwordError = "" },
                        label = { Text(strings.confirmNewPassword) },
                        visualTransformation = androidx.compose.ui.text.input.PasswordVisualTransformation(),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = p.ac,
                            unfocusedBorderColor = p.ts,
                            cursorColor = p.ac,
                            focusedTextColor = p.tp,
                            unfocusedTextColor = p.tp
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (passwordError.isNotBlank()) {
                        Text(passwordError, color = Color.Red, fontSize = 12.sp)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    when {
                        currentPassword.isBlank() -> passwordError = strings.currentPasswordRequired
                        newPassword.length < AuthManager.MIN_PASSWORD_LENGTH -> passwordError = strings.passwordTooShort
                        newPassword != confirmPassword -> passwordError = strings.passwordMismatch
                        else -> {
                            onChangePassword(currentPassword, newPassword)
                            showPasswordChangeDialog = false
                        }
                    }
                }) {
                    Text(strings.changeLabel, color = p.ac, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showPasswordChangeDialog = false }) {
                    Text(strings.cancel, color = p.ts)
                }
            }
        )
    }

    if (showDeleteAccountDialog) {
        var deletePassword by remember { mutableStateOf("") }
        var deleteError by remember { mutableStateOf("") }
        val isEmailUser = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.providerData
            ?.any { it.providerId == com.google.firebase.auth.EmailAuthProvider.PROVIDER_ID } == true
        val showPasswordField = !userProfileManager.getOwnProfile()?.userId.isNullOrBlank() && isEmailUser

        androidx.compose.ui.window.Dialog(
            onDismissRequest = { if (!isDeletingAccount) showDeleteAccountDialog = false },
            properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.55f))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        enabled = !isDeletingAccount
                    ) { showDeleteAccountDialog = false },
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier
                        .widthIn(max = 340.dp)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(p.sf)
                        .border(1.dp, p.bd, RoundedCornerShape(8.dp))
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Delete, null, tint = Color.Red, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(strings.deleteAccount, color = Color.Red, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }
                    Text(strings.deleteAccountWarning, fontSize = 13.sp, color = p.ts, lineHeight = 19.sp)
                    if (showPasswordField) {
                        OutlinedTextField(
                            value = deletePassword,
                            onValueChange = { deletePassword = it; deleteError = "" },
                            label = { Text(strings.enterPasswordToConfirm) },
                            visualTransformation = androidx.compose.ui.text.input.PasswordVisualTransformation(),
                            singleLine = true,
                            enabled = !isDeletingAccount,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color.Red,
                                unfocusedBorderColor = p.ts,
                                cursorColor = Color.Red,
                                focusedTextColor = p.tp,
                                unfocusedTextColor = p.tp
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    if (deleteError.isNotBlank()) {
                        Text(deleteError, color = Color.Red, fontSize = 12.sp)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(
                            onClick = { showDeleteAccountDialog = false },
                            enabled = !isDeletingAccount,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(strings.no, color = p.ts, fontWeight = FontWeight.SemiBold)
                        }
                        Button(
                            onClick = {
                                if (showPasswordField && deletePassword.isBlank()) {
                                    deleteError = strings.passwordRequiredToDelete
                                } else {
                                    deleteError = ""
                                    isDeletingAccount = true
                                    onDeleteAccount(if (showPasswordField) deletePassword else null) { error ->
                                        isDeletingAccount = false
                                        if (error == null) showDeleteAccountDialog = false else deleteError = error
                                    }
                                }
                            },
                            enabled = !isDeletingAccount,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.Red,
                                contentColor = Color.White
                            ),
                            modifier = Modifier.weight(1f)
                        ) {
                            if (isDeletingAccount) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    color = Color.White,
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Text(strings.yes, color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

// ═══════════════════════════════════════
//  HEADER
// ═══════════════════════════════════════

@Composable
private fun ProfileHeader(p: ProfilePalette, title: String, subtitle: String, onNotification: () -> Unit, onEdit: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 18.dp, bottom = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            // Titlu display opțional (Doar dacă nu e gol).
            if (title.isNotBlank()) {
                val titleWords = title.trim().split("\\s+".toRegex()).filter { it.isNotBlank() }
                Text(
                    if (titleWords.size == 2) titleWords.joinToString("\n") else title,
                    fontFamily = EncodeSansSemiExpanded,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.W900,
                    letterSpacing = (-1).sp,
                    lineHeight = 30.sp,
                    color = p.tp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (subtitle.isNotBlank()) {
                Spacer(Modifier.height(2.dp))
                Text(
                    subtitle,
                    fontSize = 12.sp,
                    color = p.ts,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            HeaderBtn(p, Icons.Default.Edit, onEdit)
        }
    }
}

@Composable
private fun HeaderBtn(p: ProfilePalette, icon: ImageVector, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(34.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(p.cr)
            .border(1.dp, p.bd, RoundedCornerShape(10.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, null, tint = p.ts, modifier = Modifier.size(12.dp))
    }
}

// ═══════════════════════════════════════
//  SECTION LABEL
// ═══════════════════════════════════════

@Composable
private fun SectionLabel(p: ProfilePalette, text: String) {
    // Antet de tabel în stilul Stats: etichetă mono uppercase + hairline dedesubt.
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 12.dp, bottom = 12.dp)
            .drawBehind {
                val hair = 1.dp.toPx()
                drawRect(
                    color = p.ts.copy(alpha = 0.22f),
                    topLeft = Offset(0f, size.height - hair),
                    size = Size(size.width, hair)
                )
            }
    ) {
        Text(
            text.uppercase(),
            fontFamily = JetBrainsMono,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 1.2.sp,
            color = p.ts
        )
    }
}

// Celulă de statistică: valoare mono mare + etichetă mică, separată prin hairline
// vertical (același pattern ca HeroTimeCard din Stats).
@Composable
private fun ProfileStatCell(
    modifier: Modifier = Modifier,
    label: String,
    value: String,
    sub: String? = null,
    valueColor: Color,
    p: ProfilePalette
) {
    Column(modifier = modifier) {
        Text(
            value,
            fontFamily = JetBrainsMono,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 22.sp,
            letterSpacing = (-1).sp,
            color = valueColor
        )
        Spacer(Modifier.height(2.dp))
        Text(
            label.uppercase(),
            fontFamily = JetBrainsMono,
            fontSize = 12.sp,
            letterSpacing = 0.8.sp,
            color = p.tt,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        if (sub != null) {
            Text(
                sub,
                fontFamily = JetBrainsMono,
                fontSize = 12.sp,
                color = p.tt,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

// Linie verticală hairline între celule (separator în rândurile de statistici).
@Composable
private fun ProfileVRule(p: ProfilePalette) {
    Box(
        Modifier
            .width(1.dp)
            .height(34.dp)
            .background(p.bd)
    )
}

// ═══════════════════════════════════════
//  GLASS CARD
// ═══════════════════════════════════════

@Composable
private fun ProfileGlassCard(
    p: ProfilePalette,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(p.cr)
            .border(1.dp, p.bd, RoundedCornerShape(8.dp))
            .padding(14.dp),
        content = content
    )
}

// ═══════════════════════════════════════
//  PROFILE HERO
// ═══════════════════════════════════════

@Composable
private fun ProfileHero(
    strings: Strings,
    p: ProfilePalette,
    profileName: String,
    initials: String,
    profileBio: String,
    profilePhotoUri: String,
    onAvatarClick: () -> Unit,
    tierLabel: String,
    tierColor: Color,
    tierAccent: Color,
    volcanicTierLabel: String,
    onRankBadgeLongPress: () -> Unit = {},
    level: Int,
    xpText: String,
    levelProgress: Float,
    totalWorkouts: Int,
    currentStreak: Int,
    bestStreak: Int,
    totalVolume: Double,
    workoutsLabel: String,
    volumeLabel: String,
    weightUnit: String
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(p.cr)
            .border(1.dp, p.bd, RoundedCornerShape(8.dp))
            .padding(20.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            // Avatar — doar poza, fără fundal/bulină/border
            if (profilePhotoUri.isNotBlank()) {
                AsyncImage(
                    model = profilePhotoUri,
                    contentDescription = null,
                    // Poza implicită cât se încarcă / dacă URL-ul e invalid
                    placeholder = painterResource(id = R.drawable.img_default_avatar),
                    error = painterResource(id = R.drawable.img_default_avatar),
                    fallback = painterResource(id = R.drawable.img_default_avatar),
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onAvatarClick),
                    contentScale = ContentScale.Crop
                )
            } else {
                Image(
                    painter = painterResource(id = R.drawable.img_default_avatar),
                    contentDescription = null,
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onAvatarClick),
                    contentScale = ContentScale.Crop
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.combinedClickable(
                        onClick = {},
                        onLongClick = { if (BuildConfig.DEBUG) onRankBadgeLongPress() }
                    ),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Image(
                        painter = painterResource(id = rankDrawableRes(volcanicTierLabel)),
                        contentDescription = volcanicTierLabel,
                        modifier = Modifier.size(28.dp)
                    )
                    MicroLabel(volcanicTierLabel.uppercase(), color = tierAccent)
                }
                Spacer(Modifier.height(2.dp))
                // Nume lung: la exact 2 cuvinte, câte unul pe rând (ca Stats).
                val profileWords = profileName.trim().split("\\s+".toRegex()).filter { it.isNotBlank() }
                Text(
                    if (profileWords.size == 2) profileWords.joinToString("\n") else profileName,
                    fontFamily = EncodeSansSemiExpanded,
                    fontWeight = FontWeight.W900,
                    fontSize = 22.sp,
                    letterSpacing = 1.sp,
                    lineHeight = 26.sp,
                    color = p.tp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (profileBio.isNotBlank()) {
                    Text(profileBio, fontSize = 12.sp, color = p.ts, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }

        Spacer(Modifier.height(18.dp))

        // Level + XP — bară hairline, accent monocrom.
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                "${strings.lv} $level",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = p.ac,
                letterSpacing = 1.sp,
                fontFamily = JetBrainsMono
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(p.ts.copy(alpha = 0.12f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(levelProgress.coerceIn(0.02f, 1f))
                        .clip(RoundedCornerShape(3.dp))
                        .background(p.ac)
                )
            }
            Text(xpText, fontSize = 12.sp, color = p.tt, fontFamily = JetBrainsMono)
        }

        Spacer(Modifier.height(18.dp))

        // Trei valori pe un rând, despărțite prin hairline verticale (ca Stats).
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top
        ) {
            val volFormatted = if (totalVolume >= 1000) String.format(Locale.US, "%.1fK", totalVolume / 1000) else String.format(Locale.US, "%.0f", totalVolume)
            ProfileStatCell(Modifier.weight(1f), workoutsLabel, "$totalWorkouts", "TOTAL", p.tp, p)
            ProfileVRule(p)
            ProfileStatCell(Modifier.weight(1f), "Streak", "$currentStreak", "BEST $bestStreak", p.tp, p)
            ProfileVRule(p)
            ProfileStatCell(Modifier.weight(1f), volumeLabel, volFormatted, weightUnit.uppercase(), p.tp, p)
        }
    }
}

@Composable
private fun MiniBadge(p: ProfilePalette, icon: androidx.compose.ui.graphics.painter.Painter, text: String, tint: Color, bg: Color) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(5.dp))
            .background(bg)
            .border(1.dp, tint.copy(alpha = 0.08f), RoundedCornerShape(5.dp))
            .padding(3.dp, 3.dp, 8.dp, 3.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Icon(icon, null, tint = if (icon is androidx.compose.ui.graphics.vector.VectorPainter) tint else androidx.compose.ui.graphics.Color.Unspecified, modifier = Modifier.size(8.dp))
        Text(text, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = tint, letterSpacing = 0.6.sp)
    }
}

@Composable
private fun StatItem(
    p: ProfilePalette,
    value: String,
    label: String,
    valueColor: Color,
    sub: String,
    subColor: Color,
    subBg: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(p.cr)
            .border(1.dp, p.bd, RoundedCornerShape(12.dp))
            .padding(12.dp, 10.dp, 8.dp, 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(value, fontFamily = JetBrainsMono, fontSize = 20.sp, fontWeight = FontWeight.W800, color = valueColor)
        Text(label, fontSize = 12.sp, fontWeight = FontWeight.Normal, color = p.tt, letterSpacing = 0.8.sp, maxLines = 1)
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(3.dp))
                .background(subBg)
                .padding(1.dp, 1.dp, 5.dp, 1.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(sub, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = subColor)
        }
    }
}

// ═══════════════════════════════════════
//  BADGES ROW
// ═══════════════════════════════════════

// ═══════════════════════════════════════
//  BADGES GRID (volcanic — mockup Profile & Badges)
//  Carduri 2-colonnte: icon medalie + titlu + progress mono;
//  culori de tier pentru cel mai înalt badge deblocat.
// ═══════════════════════════════════════

// Progres real către deblocare pentru badge-urile blocate (ex: 3/10 PR-uri).
// Funcție pură (primitivoale) — testabilă unitar; sursa de adevăr: aceleași
// criterii ca BadgeEngine.checkAndAward.
internal fun buildBadgeProgressMap(
    workoutCount: Int,
    streakDays: Int,
    prCount: Int,
    acceptedFriends: Int,
    commentCount: Int,
    maxSessionKg: Double
): Map<String, Pair<Int, Int>> = mapOf(
    "first_workout" to (workoutCount to 1),
    "7day_streak" to (streakDays to 7),
    "30day_streak" to (streakDays to 30),
    "pr_machine" to (prCount to 10),
    "century_club" to (workoutCount to 100),
    "social_butterfly" to (acceptedFriends to 10),
    "helping_hand" to (commentCount to 10),
    "1000kg_club" to (maxSessionKg.toInt() to 1000)
)

private suspend fun computeBadgeProgress(db: AppDatabase, userId: String): Map<String, Pair<Int, Int>> {
    return try {
        val workouts = db.antrenamentDao().getAllForUser(userId)
        val streak = db.streakDao().getForUser(userId)
        val prCount = db.personalRecordDao().getAllForUser(userId).size
        val acceptedFriends = db.friendshipDao().getFriendsFor(userId).count { it.status == "accepted" }
        val myComments = db.commentDao().countForUser(userId)
        val maxSessionKg = workouts.maxOfOrNull { it.totalWeight } ?: 0.0
        buildBadgeProgressMap(
            workoutCount = workouts.size,
            streakDays = streak?.currentStreak ?: 0,
            prCount = prCount,
            acceptedFriends = acceptedFriends,
            commentCount = myComments,
            maxSessionKg = maxSessionKg
        )
    } catch (e: Exception) {
        emptyMap()
    }
}

@Composable
private fun BadgesGrid(
    p: ProfilePalette,
    badges: List<BadgeEntity>,
    earnedKeys: Set<String>,
    badgeProgress: Map<String, Pair<Int, Int>> = emptyMap(),
    onBadgeClick: (BadgeEntity) -> Unit
) {
    // Accent pe rânduri: primele obținute ies în evidență volcanic,
    // cele blocate rămân obsidian stins.
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        badges.chunked(2).forEachIndexed { rowIndex, rowBadges ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                rowBadges.forEachIndexed { colIndex, badge ->
                    val earned = badge.key in earnedKeys
                    // Accent monocrom (stil Stats): roșu pentru deblocat, neutru pentru blocat.
                    val color = if (earned) p.ac else p.ts
                    val translated = LanguageManager.getTranslatedBadge(badge.key)
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (earned) p.acs else p.cr)
                            .border(
                                1.dp,
                                if (earned) color.copy(alpha = 0.35f) else p.bd,
                                RoundedCornerShape(16.dp)
                            )
                            .clickable { onBadgeClick(badge) }
                            .padding(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(color.copy(alpha = if (earned) 0.18f else 0.06f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Image(
                                    painter = painterResource(BadgeEngine.badgeIconRes(badge.key)),
                                    contentDescription = translated.title,
                                    modifier = Modifier
                                        .size(20.dp)
                                        .alpha(if (earned) 1f else 0.35f),
                                    colorFilter = ColorFilter.tint(if (earned) color else p.ts.copy(alpha = 0.5f))
                                )
                            }
                            if (earned) {
                                Text("✓", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = color)
                            } else {
                                Text("🔒", fontSize = 12.sp, color = p.ts.copy(alpha = 0.5f))
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            translated.title,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (earned) p.tp else p.ts.copy(alpha = 0.6f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.height(3.dp))
                        if (earned) {
                            Text(
                                "UNLOCKED",
                                fontSize = 12.sp,
                                fontFamily = JetBrainsMono,
                                letterSpacing = 0.6.sp,
                                color = color,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        } else {
                            // Progres real către deblocare (ex: 3/10 PR-uri) + mini-bară
                            val prog = badgeProgress[badge.key]
                            if (prog != null && prog.second > 1) {
                                val cur = prog.first.coerceAtLeast(0)
                                val target = prog.second
                                val frac = if (target > 0) (cur.toFloat() / target).coerceIn(0f, 1f) else 0f
                                Column {
                                    Text(
                                        "$cur/$target",
                                        fontSize = 12.sp,
                                        fontFamily = JetBrainsMono,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 0.6.sp,
                                        color = if (cur > 0) p.ac else p.ts.copy(alpha = 0.45f),
                                        maxLines = 1
                                    )
                                    Spacer(Modifier.height(3.dp))
                                    Box(
                                        Modifier
                                            .fillMaxWidth()
                                            .height(3.dp)
                                            .clip(RoundedCornerShape(2.dp))
                                            .background(p.ts.copy(alpha = 0.12f))
                                    ) {
                                        Box(
                                            Modifier
                                                .fillMaxHeight()
                                                .fillMaxWidth(frac)
                                                .clip(RoundedCornerShape(2.dp))
                                                .background(p.ac)
                                        )
                                    }
                                }
                            } else {
                                Text(
                                    translated.description,
                                    fontSize = 12.sp,
                                    fontFamily = JetBrainsMono,
                                    letterSpacing = 0.6.sp,
                                    color = p.ts.copy(alpha = 0.45f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
                // Completează rândul impar cu un spațiu gol, ca să păstreze lățimea egală
                if (rowBadges.size == 1) Spacer(modifier = Modifier.weight(1f))
            }
        }
    }
}

// ═══════════════════════════════════════
//  BODY METRICS CARD
// ═══════════════════════════════════════

@Composable
private fun BodyMetricsCard(
    p: ProfilePalette,
    strings: Strings,
    weightValue: String,
    weightUnit: String,
    heightValue: String,
    heightUnit: String,
    bmiValue: String,
    bmiLabel: String,
    bmiColor: Color,
    waterText: String,
    memberSince: String
) {
    ProfileGlassCard(p) {
        // Trei valori pe un rând, despărțite prin hairline verticale (ca Stats).
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top
        ) {
            ProfileStatCell(Modifier.weight(1f), strings.weight, weightValue, weightUnit, p.tp, p)
            ProfileVRule(p)
            ProfileStatCell(Modifier.weight(1f), strings.height, heightValue, heightUnit, p.tp, p)
            ProfileVRule(p)
            ProfileStatCell(Modifier.weight(1f), "BMI", bmiValue, bmiLabel, p.tp, p)
        }

        Spacer(Modifier.height(14.dp))

        InfoRow(p, Icons.Default.WaterDrop, p.ts, p.cr, strings.waterGoal, waterText)
        InfoRow(p, Icons.Default.CalendarMonth, p.ts, p.cr, strings.memberSince.ifBlank { "Member since" }, memberSince.ifBlank { "—" })
    }
}

@Composable
private fun MetricBlock(
    p: ProfilePalette,
    label: String,
    value: String,
    unit: String,
    valueColor: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(p.cr)
            .border(1.dp, p.bd, RoundedCornerShape(12.dp))
            .padding(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(label, fontSize = 12.sp, color = p.tt, letterSpacing = 1.sp, fontWeight = FontWeight.Bold, maxLines = 1)
        Spacer(Modifier.height(4.dp))
        Text(value, fontFamily = JetBrainsMono, fontSize = 22.sp, fontWeight = FontWeight.W800, color = valueColor)
        Text(unit, fontSize = 12.sp, color = p.ts, maxLines = 1)
    }
}

@Composable
private fun InfoRow(
    p: ProfilePalette,
    icon: ImageVector,
    iconTint: Color,
    iconBg: Color,
    label: String,
    value: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp)
            .drawBehind {
                drawLine(p.bd, Offset(0f, size.height), Offset(size.width, size.height), strokeWidth = 1.dp.toPx())
            },
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(9.dp)) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(iconBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, null, tint = iconTint, modifier = Modifier.size(11.dp))
            }
            Text(label, fontSize = 12.sp, fontWeight = FontWeight.Medium, color = p.tp)
        }
        Text(value, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = p.ts)
    }
}

// ═══════════════════════════════════════
//  TRAINING CARD
// ═══════════════════════════════════════

@Composable
private fun TrainingCard(
    p: ProfilePalette,
    strings: Strings,
    goalLabels: List<String>,
    goalSel: Int,
    expLabels: List<String>,
    expSel: Int,
    equipLabels: List<String>,
    equipSel: Int,
    sessions: Int,
    onGoalChange: (Int) -> Unit,
    onExpChange: (Int) -> Unit,
    onEquipChange: (Int) -> Unit
) {
    ProfileGlassCard(p) {
        PillSection(p, strings.profileGoalLabel.ifBlank { "GOAL" }.uppercase(), goalLabels, goalSel, onGoalChange, p.acs, p.ac)

        Spacer(Modifier.height(14.dp))

        PillSection(p, strings.profileExperienceLabel.ifBlank { "EXPERIENCE" }.uppercase(), expLabels, expSel, onExpChange, p.acs, p.ac)

        Spacer(Modifier.height(14.dp))

        PillSection(p, strings.profileEquipmentLabel.ifBlank { "EQUIPMENT" }.uppercase(), equipLabels, equipSel, onEquipChange, p.acs, p.ac)

        Spacer(Modifier.height(14.dp))

        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(strings.frequencyLabel.ifBlank { "FREQUENCY" }.uppercase(), fontSize = 12.sp, color = p.tt, letterSpacing = 1.sp, fontWeight = FontWeight.Bold)
            Text("$sessions ${strings.xPerWeek.ifBlank { "x / week" }}", fontSize = 12.sp, color = p.ts, fontFamily = JetBrainsMono)
        }
        Spacer(Modifier.height(7.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(3.dp), modifier = Modifier.fillMaxWidth()) {
            repeat(7) { i ->
                val f = if (i < sessions.coerceIn(0, 7)) 1f - (i * 0.12f) else 0f
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(5.dp)
                        .clip(RoundedCornerShape(2.5.dp))
                        .background(if (f > 0f) p.ac.copy(alpha = f) else p.cr)
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PillSection(
    p: ProfilePalette,
    label: String,
    items: List<String>,
    selected: Int,
    onSelect: (Int) -> Unit,
    selColor: Color,
    selTint: Color
) {
    Text(label, fontFamily = JetBrainsMono, fontSize = 12.sp, color = p.tt, letterSpacing = 1.sp, fontWeight = FontWeight.Medium)
    Spacer(Modifier.height(7.dp))
    FlowRow(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
        items.forEachIndexed { i, item ->
            val isSel = i == selected
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(7.dp))
                    .background(if (isSel) selColor else p.cr)
                    .border(1.dp, if (isSel) Color.Transparent else p.bd, RoundedCornerShape(7.dp))
                    .clickable { onSelect(i) }
                    .padding(5.dp, 5.dp, 10.dp, 5.dp)
            ) {
                Text(
                    item,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (isSel) selTint else p.ts,
                    letterSpacing = 0.3.sp,
                    maxLines = 1
                )
            }
        }
    }
}

// ═══════════════════════════════════════
//  BIOMETRIC CARD
// ═══════════════════════════════════════

@Composable
private fun BiometricCard(
    p: ProfilePalette,
    strings: Strings,
    deltaIcon: ImageVector,
    deltaText: String,
    deltaTint: Color,
    timeLabel: String,
    lastWeightText: String,
    bodyFatText: String,
    measureLabel: String,
    chartLabel: String,
    onMeasure: () -> Unit,
    onChart: () -> Unit
) {
    ProfileGlassCard(p) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(70.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(p.cr)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val path = Path().apply {
                    moveTo(0f, h * 0.85f)
                    cubicTo(w * 0.25f, h * 0.78f, w * 0.35f, h * 0.68f, w * 0.5f, h * 0.5f)
                    cubicTo(w * 0.65f, h * 0.4f, w * 0.85f, h * 0.3f, w, h * 0.28f)
                }
                drawPath(
                    path,
                    color = p.ac,
                    style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
                )
                drawCircle(p.ac, radius = 3.dp.toPx(), center = Offset(w, h * 0.28f))
                drawCircle(p.ac.copy(alpha = 0.12f), radius = 6.dp.toPx(), center = Offset(w, h * 0.28f))
            }

            Row(
                modifier = Modifier.align(Alignment.TopEnd).padding(6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                if (deltaText.isNotBlank()) {
                    Icon(deltaIcon, null, tint = deltaTint, modifier = Modifier.size(7.dp))
                    Text(deltaText, fontSize = 12.sp, color = p.ts, fontFamily = JetBrainsMono)
                }
            }
            Text(
                timeLabel.ifBlank { "—" },
                fontSize = 12.sp,
                color = p.tt,
                modifier = Modifier.align(Alignment.BottomStart).padding(6.dp)
            )
        }

        if (lastWeightText.isNotBlank() || bodyFatText.isNotBlank()) {
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (lastWeightText.isNotBlank()) {
                    Text(lastWeightText, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = p.tp, fontFamily = JetBrainsMono)
                }
                if (bodyFatText.isNotBlank()) {
                    Text(bodyFatText, fontSize = 12.sp, color = p.ts, fontFamily = JetBrainsMono)
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
            Button(
                onClick = onMeasure,
                modifier = Modifier.weight(1f).height(36.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Transparent,
                    contentColor = Color.White
                ),
                contentPadding = PaddingValues(0.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(12.dp))
                        .background(p.ac),
                    contentAlignment = Alignment.Center
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Add, null, modifier = Modifier.size(9.dp))
                        Text(measureLabel, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.3.sp)
                    }
                }
            }

            OutlinedButton(
                onClick = onChart,
                modifier = Modifier.weight(1f).height(36.dp),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, p.bd),
                colors = ButtonDefaults.outlinedButtonColors(containerColor = p.cr, contentColor = p.ts)
            ) {
                Icon(Icons.Default.AreaChart, null, modifier = Modifier.size(9.dp))
                Spacer(Modifier.width(5.dp))
                Text(chartLabel, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.3.sp)
            }
        }
    }
}

// ═══════════════════════════════════════
//  SETTINGS CARD
// ═══════════════════════════════════════

@Composable
private fun SettingsCard(
    p: ProfilePalette,
    strings: Strings,
    languageValue: String,
    unitsValue: String,
    notifOn: Boolean,
    onNotifToggle: (Boolean) -> Unit,
    onLanguageClick: () -> Unit,
    onUnitsClick: () -> Unit,
    onPasswordClick: () -> Unit,
    mfaEnabled: Boolean,
    onMfaClick: () -> Unit
) {
    ProfileGlassCard(p, modifier = Modifier.padding(vertical = 2.dp)) {
        // Iconuri monocrome (neutru), valori mono uppercase — un singur accent în app.
        SettingRow(p, Icons.Default.Language, p.ts, p.cr, strings.language.ifBlank { "Language" }, languageValue?.uppercase(), onClick = onLanguageClick)
        SettingRow(p, Icons.Default.SquareFoot, p.ts, p.cr, strings.units.ifBlank { "Units" }, unitsValue?.uppercase(), onClick = onUnitsClick)
        SettingRowToggle(p, Icons.Default.Notifications, p.ts, p.cr, strings.biometricReminderTitle.ifBlank { "Notifications" }, notifOn, onNotifToggle)
        SettingRow(p, Icons.Default.Lock, p.ts, p.cr, strings.changePassword.ifBlank { "Change Password" }, null, onClick = onPasswordClick)
        // MFA: activare/dezactivare oricând, pentru cine a sărit peste la înregistrare.
        SettingRow(
            p,
            Icons.Default.Lock,
            p.ts,
            p.cr,
            if (LanguageManager.getLanguage().startsWith("ro")) "Autentificare în doi pași (MFA)"
            else "Two-step verification (MFA)",
            if (mfaEnabled) "ON" else "OFF",
            onClick = onMfaClick
        )
    }
}

@Composable
private fun SettingRow(
    p: ProfilePalette,
    icon: ImageVector,
    iconTint: Color,
    iconBg: Color,
    label: String,
    value: String? = null,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 11.dp)
            .drawBehind {
                drawLine(p.bd, Offset(0f, size.height), Offset(size.width, size.height), strokeWidth = 1.dp.toPx())
            },
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.size(28.dp).clip(RoundedCornerShape(8.dp)).background(iconBg),
            contentAlignment = Alignment.Center
        ) { Icon(icon, null, tint = iconTint, modifier = Modifier.size(11.dp)) }
        Spacer(Modifier.width(11.dp))
        Text(
            label.uppercase(),
            fontSize = 12.sp,
            fontFamily = JetBrainsMono,
            fontWeight = FontWeight.Medium,
            letterSpacing = 1.sp,
            color = p.tp,
            modifier = Modifier.weight(1f)
        )
        if (value != null) {
            Text(value, fontSize = 12.sp, fontFamily = JetBrainsMono, color = p.ts.copy(alpha = 0.8f), modifier = Modifier.padding(end = 3.dp), maxLines = 1)
        }
        Icon(Icons.Default.ChevronRight, null, tint = p.tt, modifier = Modifier.size(9.dp))
    }
}

@Composable
private fun SettingRowToggle(
    p: ProfilePalette,
    icon: ImageVector,
    iconTint: Color,
    iconBg: Color,
    label: String,
    isOn: Boolean,
    onToggle: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 11.dp)
            .drawBehind {
                drawLine(p.bd, Offset(0f, size.height), Offset(size.width, size.height), strokeWidth = 1.dp.toPx())
            },
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.size(28.dp).clip(RoundedCornerShape(8.dp)).background(iconBg),
            contentAlignment = Alignment.Center
        ) { Icon(icon, null, tint = iconTint, modifier = Modifier.size(11.dp)) }
        Spacer(Modifier.width(11.dp))
        Text(
            label.uppercase(),
            fontSize = 12.sp,
            fontFamily = JetBrainsMono,
            fontWeight = FontWeight.Medium,
            letterSpacing = 1.sp,
            color = p.tp,
            modifier = Modifier.weight(1f)
        )
        Box(
            modifier = Modifier
                .width(38.dp)
                .height(20.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(if (isOn) p.acs else p.cr)
                .border(1.dp, if (isOn) p.ac.copy(alpha = 0.12f) else p.bd, RoundedCornerShape(10.dp))
                .clickable { onToggle(!isOn) },
            contentAlignment = Alignment.CenterStart
        ) {
            Box(
                modifier = Modifier
                    .padding(2.dp)
                    .size(14.dp)
                    .offset(x = if (isOn) 20.dp else 0.dp)
                    .clip(CircleShape)
                    .background(if (isOn) p.ac else p.ts)
            )
        }
    }
}

// ═══════════════════════════════════════
//  DANGER ZONE
// ═══════════════════════════════════════

@Composable
private fun DangerZone(
    p: ProfilePalette,
    strings: Strings,
    onDelete: () -> Unit,
    onLogout: () -> Unit,
    onExport: () -> Unit = {}
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(p.cr)
                .border(1.dp, p.bd, RoundedCornerShape(12.dp))
                .clickable(onClick = onExport)
                .padding(11.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Default.Share, null, tint = p.ts, modifier = Modifier.size(10.dp))
            Spacer(Modifier.width(5.dp))
            Text(strings.exportData.ifBlank { "Export my data" }, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = p.ts, letterSpacing = 0.3.sp)
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(p.ac.copy(alpha = 0.04f))
                .border(1.dp, p.ac.copy(alpha = 0.08f), RoundedCornerShape(12.dp))
                .clickable(onClick = onDelete)
                .padding(11.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Default.Delete, null, tint = p.ac, modifier = Modifier.size(10.dp))
            Spacer(Modifier.width(5.dp))
            Text(strings.deleteAccount.ifBlank { "Delete Account" }, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = p.ac, letterSpacing = 0.3.sp)
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(p.cr)
                .border(1.dp, p.bd, RoundedCornerShape(12.dp))
                .clickable(onClick = onLogout)
                .padding(11.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Default.Logout, null, tint = p.ts, modifier = Modifier.size(10.dp))
            Spacer(Modifier.width(5.dp))
            Text(strings.logout.ifBlank { "Logout" }, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = p.ts, letterSpacing = 0.3.sp)
        }
    }
}


// ═══════════════════════════════════════════════════════════════
//  AI Trainer — panou lateral care se retrage în marginea ecranului
// ═══════════════════════════════════════════════════════════════

@Composable
private fun AiTrainerSidePanel(
    strings: Strings,
    isDark: Boolean,
    userId: String,
    onOpenPlan: () -> Unit,
    onOpen: () -> Unit,
    onClose: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val prefs = remember { PreferencesManager(context, UserProfileManager(context)) }
    var snapshot by remember { mutableStateOf<AiTodaySnapshot?>(null) }
    // Se incrementează după fiecare acțiune rapidă, ca briefingul să se recalculeze local.
    var briefingRefresh by remember { mutableIntStateOf(0) }
    LaunchedEffect(briefingRefresh) {
        snapshot = withContext(Dispatchers.IO) {
            runCatching {
                AiContextBuilder.build(context, userId, prefs, AppDatabase.getDatabase(context))
            }.getOrNull()
        }
    }
    val shape = RoundedCornerShape(topStart = 20.dp, bottomStart = 20.dp)
    val titleColor = if (isDark) Color.White else DialogTitleLight
    val bodyColor = if (isDark) DialogBodyDark else DialogBodyLight
    val mutedColor = if (isDark) DialogMutedDark else DialogMutedLight
    Column(
        modifier = Modifier
            .padding(end = 10.dp)
            .width(268.dp)
            .clip(shape)
            .background(if (isDark) DarkCard else Color.White)
            .border(1.dp, if (isDark) Color(0xFF3A2A2C) else Color(0xFFE4DCD0), shape)
            .padding(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.verticalGradient(
                            listOf(VolcanicoLight, Volcanico, VolcanicoDark)
                        )
                    )
                    .border(1.5.dp, Color.White, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(R.drawable.ic_ai_trainer_bubble),
                    contentDescription = null,
                    colorFilter = ColorFilter.tint(Color.White),
                    modifier = Modifier.size(19.dp)
                )
            }
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    "AI TRAINER",
                    fontFamily = JetBrainsMono,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    letterSpacing = 1.4.sp,
                    color = Volcanico
                )
                Text(
                    strings.aiTrainerWelcome,
                    fontSize = 11.sp,
                    color = mutedColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { onClose() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.Close,
                    contentDescription = null,
                    tint = mutedColor,
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        Text(
            strings.aiBubbleHint,
            fontSize = 13.sp,
            lineHeight = 18.sp,
            fontWeight = FontWeight.Medium,
            color = titleColor
        )

        Spacer(Modifier.height(12.dp))

        // Briefing zilnic calculat 100% local din AiContextBuilder (fără server).
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(if (isDark) Color.White.copy(alpha = 0.04f) else Color.Black.copy(alpha = 0.03f))
                .border(1.dp, if (isDark) Color(0xFF2E2224) else Color(0xFFE4DCD0), RoundedCornerShape(12.dp))
                .padding(10.dp)
        ) {
            Text(
                strings.dailyAgendaTitle.uppercase(),
                fontFamily = JetBrainsMono,
                fontWeight = FontWeight.Bold,
                fontSize = 9.sp,
                letterSpacing = 1.2.sp,
                color = mutedColor
            )
            Spacer(Modifier.height(7.dp))
            val s = snapshot
            if (s == null) {
                Text(
                    "…",
                    fontSize = 12.sp,
                    color = mutedColor
                )
            } else {
                if (s.waterGoalMl > 0) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("💧", fontSize = 12.sp)
                        Spacer(Modifier.width(6.dp))
                        Text(
                            "${s.waterMl} / ${s.waterGoalMl} ml",
                            fontSize = 12.sp,
                            color = titleColor,
                            fontFamily = JetBrainsMono,
                            modifier = Modifier.weight(1f)
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(Volcanico.copy(alpha = 0.16f))
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null
                                ) {
                                    scope.launch {
                                        withContext(Dispatchers.IO) {
                                            prefs.addWaterMl(250)
                                            WaterLogStore.add(context, 250, "general")
                                            runCatching { KineticGlanceWidget().updateAll(context) }
                                        }
                                        briefingRefresh++
                                    }
                                }
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                "+250 ml",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Volcanico,
                                fontFamily = JetBrainsMono
                            )
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                }
                if (s.proteinGoalG > 0) {
                    val proteinLeft = (s.proteinGoalG - s.protein).toInt().coerceAtLeast(0)
                    Text(
                        if (proteinLeft > 0) "🍗 ${strings.proteinLabel} · $proteinLeft g ${strings.remainingLabel}"
                        else "✅ ${strings.proteinLabel}",
                        fontSize = 12.sp,
                        color = bodyColor
                    )
                    Spacer(Modifier.height(4.dp))
                }
                Text(
                    if (s.tiredMuscles.isEmpty()) "✅ ${strings.muscleRecovery}"
                    else "😴 " + s.tiredMuscles.take(3).joinToString(", ") { (group, pct) ->
                        "${LanguageManager.translateMuscleGroup(group, strings)} $pct%"
                    },
                    fontSize = 12.sp,
                    color = bodyColor,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    (if (s.isRestDay) "🛌 ${strings.restDayMessage}"
                    else "🏋️ ${strings.todaysWorkout}: " + s.todayGroups.joinToString(", ") {
                        LanguageManager.translateMuscleGroup(it, strings)
                    }) + "  ›",
                    fontSize = 12.sp,
                    color = bodyColor,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    // Rândul duce direct în „Antrenamentul de azi".
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) { onOpenPlan() }
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(42.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Brush.horizontalGradient(listOf(VolcanicoLight, Volcanico)))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) { onOpen() },
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Text(
                strings.aiTrainer,
                color = Color.White,
                fontFamily = JetBrainsMono,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                letterSpacing = 0.6.sp
            )
            Spacer(Modifier.width(6.dp))
            Icon(
                Icons.Default.ArrowForward,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(15.dp)
            )
        }

        Spacer(Modifier.height(8.dp))

        Text(
            strings.aiTrainerHint,
            fontSize = 10.sp,
            lineHeight = 13.sp,
            color = mutedColor,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}


/** Mapare nume rang -> resursa drawable a insignei. */
fun rankDrawableRes(rank: String): Int = when (rank) {
    "Beginner" -> R.drawable.rank_beginner
    "Rookie" -> R.drawable.rank_rookie
    "Athlete" -> R.drawable.rank_athlete
    "Advanced" -> R.drawable.rank_advanced
    "Pro Athlete" -> R.drawable.rank_pro_athlete
    "Elite" -> R.drawable.rank_elite
    "Champion" -> R.drawable.rank_champion
    "Fitness Legend" -> R.drawable.rank_fitness_legend
    else -> R.drawable.rank_beginner
}

/**
 * Declanșator de test pentru pop-up-ul de rank-up (doar în build-ul debug).
 * Se activează cu long-press pe insigna rangului din profil și ciclă prin ranguri.
 */
private object RankUpTestTrigger {
    private val ranks = listOf(
        "Rookie",
        "Athlete",
        "Advanced",
        "Pro Athlete",
        "Elite",
        "Champion",
        "Fitness Legend"
    )

    var tick by mutableIntStateOf(0)
        private set

    var pendingRank by mutableStateOf("Rookie")
        private set

    fun triggerNext() {
        pendingRank = ranks[tick % ranks.size]
        tick++
    }
}

/**
 * Setat o singură dată per proces (nu la fiecare recreare a activității): dacă
 * „Ține-mă minte” e oprit, sesiunea salvată e închisă la pornirea aplicației.
 */
private var sessionResetDone = false
