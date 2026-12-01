package com.example.kinetic

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.foundation.Canvas
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kinetic.ui.theme.Ember
import com.example.kinetic.ui.theme.FacebookBlue
import com.example.kinetic.ui.theme.GoogleBlue
import com.example.kinetic.ui.theme.RecoveryGreen
import com.example.kinetic.ui.theme.Varien
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

enum class LoginMethod { NONE, EMAIL, GOOGLE, FACEBOOK, APPLE, GUEST }

// ── Paleta ecranului de pornire (ca în prototip) ──────────────────────
private val SplashBlack = Color.Black
private val FieldBg = Color(0xFF14100F)
private val FieldBorder = Color(0xFF2A2321)
private val FieldLabel = Color(0xFFD9535C)
private val BodyGrey = Color(0xFFB9AEB0)
private val MutedGrey = Color(0xFF8C8285)
private val BlobCrimson = Color(0xFF7A0B14)
private val BlobRed = Color(0xFFC0121C)
private val BlobOrange = Color(0xFFB4461D)

/**
 * Ecranul de intrare în aplicație:
 * 0. splash-ul existent (WelcomeScreen) acoperă ecranul la lansare;
 * 1. logo-ul urcă și se micșorează (0,8 s), iar în spate apare o auroră difuză;
 * 3. formularul de login urcă de jos, în cascadă, cu un mic „pop” la final (0,6 s);
 * 4. trei pete de lumină (vișiniu, roșu, portocaliu) se mișcă lent, în buclă de 9 s.
 */
@Composable
fun LoginScreen(
    strings: Strings,
    isDark: Boolean,
    onEmailLogin: (String, String) -> Unit,
    onGoogleLogin: () -> Unit,
    onFacebookLogin: () -> Unit,
    onAppleLogin: () -> Unit,
    onGuestLogin: () -> Unit,
    onSignUpClick: () -> Unit,
    onForgotPassword: ((String) -> Unit)? = null,
    rememberMe: Boolean = true,
    onRememberMeChange: (Boolean) -> Unit = {},
    onLanguageClick: (() -> Unit)? = null,
    error: String? = null,
    isLoadingExternal: Boolean = false,
    isGoogleAvailable: Boolean = true,
    isFacebookAvailable: Boolean = true,
    isAppleAvailable: Boolean = true,
    signUpSuccess: Boolean = false,
    onSignUpSuccessDismiss: () -> Unit = {}
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var activeMethod by remember { mutableStateOf(LoginMethod.NONE) }
    var emailError by remember { mutableStateOf<String?>(null) }
    var passwordError by remember { mutableStateOf<String?>(null) }
    var firebaseError by remember { mutableStateOf<String?>(null) }
    // „Ține-mă minte” — preferință reală, persistată imediat prin callback.
    var rememberChecked by remember { mutableStateOf(rememberMe) }

    val isLoadingCombined = activeMethod != LoginMethod.NONE || isLoadingExternal

    // ── Fazele animației ───────────────────────────────────────────────
    // logo: 0 = centrat mare (splash), 1 = sus, micșorat (login)
    val logo = remember { androidx.compose.animation.core.Animatable(0f) }
    // form: 0 → 1 în 600 ms; fiecare element are propriul delay (cascadă)
    val form = remember { androidx.compose.animation.core.Animatable(0f) }
    var logoDone by remember { mutableStateOf(false) }

    // Dublura splash-ului din WelcomeScreen: aceeași scenă (negru + KINETIC centrat),
    // ca tranziția de la splash-ul de lansare la login să fie invizibilă.
    LaunchedEffect(Unit) {
        // WelcomeScreen stă 0,6 s + max 2 s + fade-out 300 ms și se retrage (≈2,9 s);
        // priceless pornim ridicarea logo-ului, pe aceeași scenă identică.
        delay(2950)
        launch {
            logo.animateTo(1f, tween(durationMillis = 800, easing = androidx.compose.animation.core.FastOutSlowInEasing))
            logoDone = true
        }
        delay(220) // formularul pornește în timp ce logo-ul urcă
        form.animateTo(1f, tween(durationMillis = 1100, easing = LinearEasing))
    }

    LaunchedEffect(error) {
        if (error != null) {
            firebaseError = error
            activeMethod = LoginMethod.NONE
        }
    }

    fun doValidateEmail(value: String): Boolean {
        if (value.isBlank()) { emailError = strings.emailError; return false }
        val emailRegex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$".toRegex()
        if (!emailRegex.matches(value)) { emailError = strings.emailError; return false }
        emailError = null
        return true
    }

    fun doValidatePassword(value: String): Boolean {
        if (value.isBlank()) { passwordError = strings.passwordError; return false }
        if (value.length < AuthManager.MIN_PASSWORD_LENGTH) { passwordError = strings.passwordError; return false }
        passwordError = null
        return true
    }

    fun submit() {
        if (isLoadingCombined) return
        val emailValid = doValidateEmail(email)
        val passValid = doValidatePassword(password)
        if (emailValid && passValid) {
            activeMethod = LoginMethod.EMAIL
            firebaseError = null
            onEmailLogin(email, password)
        }
    }

    val isFormValid = email.isNotBlank() && password.length >= AuthManager.MIN_PASSWORD_LENGTH
    val suffix = remember { LanguageManager.getLanguage() }
    val subtitle = if (suffix.startsWith("ro")) "Introdu datele pentru a continua."
    else "Enter your details to continue."

    Box(modifier = Modifier.fillMaxSize().background(SplashBlack)) {
        // ── Aurora (se aprinde pe măsură ce logo-ul urcă) ───────────────
        AuroraBackground(alpha = { logo.value })

        // ── Granulație fină peste fundal (statică, desenată o singură dată)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .drawWithCache {
                    val random = Random(7)
                    val dots = List(420) {
                        Offset(random.nextFloat() * size.width, random.nextFloat() * size.height)
                    }
                    onDrawBehind {
                        dots.forEach { d ->
                            drawCircle(Color.White.copy(alpha = 0.035f), radius = 1.1f, center = d)
                        }
                    }
                }
        )

        // ── Conținutul de login ─────────────────────────────────────────
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            // Aceeași tipografie ca splash-ul existent (WelcomeScreen): Varien 64 sp,
            // spațiere 16 sp; pe ecrane înguste coboarăm puțin ca să nu iasă din cadru.
            val logoFont = if (maxWidth.value >= 400f) 64.sp else (maxWidth.value / 6.2f).sp
            val heightPx = with(androidx.compose.ui.platform.LocalDensity.current) { maxHeight.toPx() }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp)
                    .padding(top = 148.dp, bottom = 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                StaggerIn(form, index = 0) {
                    Text(
                        strings.login,
                        color = Color.White,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(Modifier.height(8.dp))
                StaggerIn(form, index = 1, distance = 80.dp) {
                    Text(subtitle, color = MutedGrey, fontSize = 13.sp)
                }
                Spacer(Modifier.height(26.dp))

                StaggerIn(form, index = 2, distance = 110.dp) {
                    LoginField(
                        label = strings.email.uppercase(),
                        value = email,
                        onValueChange = {
                            email = it
                            firebaseError = null
                            if (emailError != null) doValidateEmail(it)
                        },
                        placeholder = "name@email.com",
                        icon = Icons.Default.MailOutline,
                        keyboardType = KeyboardType.Email,
                        error = emailError,
                        enabled = !isLoadingCombined
                    )
                }
                Spacer(Modifier.height(12.dp))
                StaggerIn(form, index = 3, distance = 120.dp) {
                    LoginField(
                        label = strings.password.uppercase(),
                        value = password,
                        onValueChange = {
                            password = it
                            firebaseError = null
                            if (passwordError != null) doValidatePassword(it)
                        },
                        placeholder = strings.password,
                        icon = Icons.Default.Lock,
                        keyboardType = KeyboardType.Password,
                        error = passwordError,
                        enabled = !isLoadingCombined,
                        isPassword = true,
                        passwordVisible = showPassword,
                        onTogglePassword = { showPassword = !showPassword },
                        imeAction = ImeAction.Done,
                        onImeAction = { submit() }
                    )
                }

                Spacer(Modifier.height(10.dp))
                StaggerIn(form, index = 4, distance = 60.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // „Ține-mă minte”: bifează dacă sesiunea se păstrează după închidere.
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable(enabled = !isLoadingCombined) {
                                    rememberChecked = !rememberChecked
                                    onRememberMeChange(rememberChecked)
                                }
                                .padding(horizontal = 2.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(18.dp)
                                    .clip(RoundedCornerShape(5.dp))
                                    .background(if (rememberChecked) Ember else Color.Transparent)
                                    .border(
                                        1.dp,
                                        if (rememberChecked) Ember else FieldBorder,
                                        RoundedCornerShape(5.dp)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (rememberChecked) {
                                    Icon(
                                        Icons.Default.Check,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(13.dp)
                                    )
                                }
                            }
                            Spacer(Modifier.width(8.dp))
                            Text(strings.rememberMe, color = BodyGrey, fontSize = 12.sp)
                        }
                        Spacer(Modifier.weight(1f))
                        if (onForgotPassword != null) {
                            Text(
                                strings.forgotPassword,
                                color = Ember,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable(enabled = !isLoadingCombined) { onForgotPassword(email) }
                                    .padding(horizontal = 4.dp, vertical = 4.dp)
                            )
                        }
                    }
                }

                Spacer(Modifier.height(18.dp))
                StaggerIn(form, index = 5, distance = 130.dp) {
                    LoginButton(
                        text = strings.login,
                        enabled = isFormValid && !isLoadingCombined,
                        loading = activeMethod == LoginMethod.EMAIL,
                        onClick = { submit() }
                    )
                }

                AnimatedVisibility(visible = firebaseError != null) {
                    firebaseError?.let { err ->
                        Spacer(Modifier.height(12.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(Ember.copy(alpha = 0.14f))
                                .border(1.dp, Ember.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.ErrorOutline, contentDescription = null, tint = Ember, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(err, color = Ember, fontSize = 12.sp, lineHeight = 16.sp)
                        }
                    }
                }

                AnimatedVisibility(visible = signUpSuccess) {
                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(RecoveryGreen.copy(alpha = 0.14f))
                            .border(1.dp, RecoveryGreen.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = RecoveryGreen, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            strings.signUpSuccessMessage,
                            color = RecoveryGreen,
                            fontSize = 12.sp,
                            lineHeight = 16.sp,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = onSignUpSuccessDismiss, modifier = Modifier.size(20.dp)) {
                            Icon(Icons.Default.Close, contentDescription = strings.close, tint = RecoveryGreen.copy(alpha = 0.8f), modifier = Modifier.size(14.dp))
                        }
                    }
                }

                if (isGoogleAvailable || isFacebookAvailable || isAppleAvailable) {
                    Spacer(Modifier.height(16.dp))
                    StaggerIn(form, index = 6, distance = 90.dp) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(Modifier.weight(1f).height(1.dp).background(Color.White.copy(alpha = 0.08f)))
                            Text(
                                strings.or.uppercase(),
                                color = MutedGrey,
                                fontSize = 10.sp,
                                letterSpacing = 3.sp,
                                modifier = Modifier.padding(horizontal = 14.dp)
                            )
                            Box(Modifier.weight(1f).height(1.dp).background(Color.White.copy(alpha = 0.08f)))
                        }
                    }

                    Spacer(Modifier.height(14.dp))
                    StaggerIn(form, index = 7, distance = 110.dp) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            if (isGoogleAvailable) {
                                ProviderButton(
                                    label = "Google",
                                    enabled = !isLoadingCombined,
                                    loading = activeMethod == LoginMethod.GOOGLE,
                                    modifier = Modifier.weight(1f),
                                    icon = { Text("G", color = GoogleBlue, fontWeight = FontWeight.Bold, fontSize = 18.sp) },
                                    onClick = {
                                        activeMethod = LoginMethod.GOOGLE
                                        firebaseError = null
                                        onGoogleLogin()
                                    }
                                )
                            }
                            if (isFacebookAvailable) {
                                ProviderButton(
                                    label = "Facebook",
                                    enabled = !isLoadingCombined,
                                    loading = activeMethod == LoginMethod.FACEBOOK,
                                    modifier = Modifier.weight(1f),
                                    icon = { Text("f", color = FacebookBlue, fontWeight = FontWeight.Bold, fontSize = 18.sp) },
                                    onClick = {
                                        activeMethod = LoginMethod.FACEBOOK
                                        firebaseError = null
                                        onFacebookLogin()
                                    }
                                )
                            }
                            if (isAppleAvailable) {
                                ProviderButton(
                                    label = "Apple",
                                    enabled = !isLoadingCombined,
                                    loading = activeMethod == LoginMethod.APPLE,
                                    modifier = Modifier.weight(1f),
                                    icon = { AppleLogo(color = Color.White) },
                                    onClick = {
                                        activeMethod = LoginMethod.APPLE
                                        firebaseError = null
                                        onAppleLogin()
                                    }
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(22.dp))
                StaggerIn(form, index = 8, distance = 70.dp) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(strings.dontHaveAccount + " ", color = BodyGrey, fontSize = 13.sp)
                        Text(
                            strings.signUp,
                            color = Ember,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable(enabled = !isLoadingCombined) { onSignUpClick() }
                                .padding(horizontal = 4.dp, vertical = 2.dp)
                        )
                    }
                }

                Spacer(Modifier.height(8.dp))
                StaggerIn(form, index = 9, distance = 60.dp) {
                    Text(
                        strings.privacyPolicyLink,
                        color = MutedGrey.copy(alpha = 0.8f),
                        fontSize = 10.sp,
                        textAlign = TextAlign.Center
                    )
                }

                Spacer(Modifier.height(6.dp))
                StaggerIn(form, index = 10, distance = 50.dp) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(enabled = !isLoadingCombined) {
                                activeMethod = LoginMethod.GUEST
                                firebaseError = null
                                onGuestLogin()
                            }
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (activeMethod == LoginMethod.GUEST) {
                            CircularProgressIndicator(modifier = Modifier.size(14.dp), color = MutedGrey, strokeWidth = 2.dp)
                            Spacer(Modifier.width(8.dp))
                        }
                        Text(strings.loginAsGuest, color = MutedGrey, fontSize = 12.sp)
                    }
                }
            }

            // ── Logo-ul: centrat în splash, apoi sus și mai mic ───────────
            Text(
                "KINETIC",
                color = Color.White,
                fontSize = logoFont,
                letterSpacing = 16.sp,
                fontWeight = FontWeight.Normal,
                fontFamily = Varien,
                maxLines = 1,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .graphicsLayer {
                        val p = logo.value
                        val startY = heightPx * 0.43f
                        val endY = 66.dp.toPx()
                        translationY = startY + (endY - startY) * p
                        val scale = 1f - 0.42f * p
                        scaleX = scale
                        scaleY = scale
                        transformOrigin = TransformOrigin(0.5f, 0f)
                    }
            )
        }

        // ── Loading full-screen ─────────────────────────────────────────
        if (isLoadingCombined) {
            Box(
                modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.45f)),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.size(48.dp),
                    color = Ember,
                    strokeWidth = 4.dp,
                    trackColor = Color.White.copy(alpha = 0.12f)
                )
            }
        }

        // ── Buton de limbă (dreapta sus), ca înainte ─────────────────────
        if (onLanguageClick != null && !isLoadingCombined && logoDone) {
            Box(
                modifier = Modifier
                    .padding(14.dp)
                    .align(Alignment.TopEnd)
                    .background(Color.White.copy(alpha = 0.05f), RoundedCornerShape(12.dp))
                    .border(1.dp, Color.White.copy(alpha = 0.10f), RoundedCornerShape(12.dp))
                    .clickable { onLanguageClick() }
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        Icons.Default.Language,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.8f),
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        LanguageManager.getLanguage().uppercase(),
                        color = Color.White.copy(alpha = 0.8f),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                }
            }
        }
    }
}

// ── Aurora: trei pete de lumină care se mișcă lent, în buclă de 9 s ────
@Composable
private fun AuroraBackground(alpha: () -> Float) {
    val transition = rememberInfiniteTransition(label = "aurora")
    val t by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 9000, easing = LinearEasing),
            repeatMode = androidx.compose.animation.core.RepeatMode.Restart
        ),
        label = "auroraPhase"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer { this.alpha = alpha().coerceIn(0f, 1f) }
    ) {
        Blob(color = BlobCrimson, size = 420.dp, centerXPct = 0.18f, centerYPct = 0.10f, phase = t, radiusPct = 0.16f)
        Blob(color = BlobRed, size = 380.dp, centerXPct = 0.82f, centerYPct = 0.30f, phase = t + 0.33f, radiusPct = 0.20f)
        Blob(color = BlobOrange, size = 340.dp, centerXPct = 0.35f, centerYPct = 0.62f, phase = t + 0.66f, radiusPct = 0.12f)
    }
}

@Composable
private fun BoxScope.Blob(
    color: Color,
    size: Dp,
    centerXPct: Float,
    centerYPct: Float,
    phase: Float,
    radiusPct: Float
) {
    val angle = (phase % 1f) * 2f * PI.toFloat()
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val w = maxWidth
        val h = maxHeight
        Box(
            modifier = Modifier
                .offset(
                    x = w * (centerXPct + radiusPct * cos(angle)) - size / 2,
                    y = h * (centerYPct + radiusPct * sin(angle)) - size / 2
                )
                .size(size)
                .blur(70.dp)
                .background(
                    Brush.radialGradient(
                        colors = listOf(color.copy(alpha = 0.55f), color.copy(alpha = 0.18f), Color.Transparent)
                    ),
                    CircleShape
                )
        )
    }
}

// ── Cascadă: fiecare bloc urcă de la o distanță proprie, cu „pop” ──────
@Composable
private fun StaggerIn(
    progress: androidx.compose.animation.core.Animatable<Float, *>,
    index: Int,
    blockCount: Int = 11,
    blockMillis: Float = 600f,
    staggerMillis: Float = 70f,
    distance: Dp = 90.dp,
    content: @Composable () -> Unit
) {
    val distancePx = with(androidx.compose.ui.platform.LocalDensity.current) { distance.toPx() }
    Box(
        modifier = Modifier.graphicsLayer {
            val total = blockMillis + staggerMillis * (blockCount - 1)
            val t = ((progress.value * total) - staggerMillis * index) / blockMillis
            val c = t.coerceIn(0f, 1f)
            val c1 = 1.70158f
            val c3 = c1 + 1f
            val eased = 1f + c3 * (c - 1f) * (c - 1f) * (c - 1f) + c1 * (c - 1f) * (c - 1f)
            alpha = c
            translationY = (1f - eased) * distancePx
        }
    ) { content() }
}

// ── Câmp de text cu etichetă mică deasupra, ca în prototip ─────────────
@Composable
private fun LoginField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    keyboardType: KeyboardType,
    error: String?,
    enabled: Boolean,
    isPassword: Boolean = false,
    passwordVisible: Boolean = false,
    onTogglePassword: () -> Unit = {},
    imeAction: ImeAction = ImeAction.Next,
    onImeAction: () -> Unit = {}
) {
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    val borderColor = when {
        error != null -> Ember
        focused -> Ember.copy(alpha = 0.75f)
        else -> FieldBorder
    }
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(FieldBg)
                .border(if (focused) 1.5.dp else 1.dp, borderColor, RoundedCornerShape(20.dp))
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = if (focused) Ember else MutedGrey,
                modifier = Modifier.size(20.dp)
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(label, color = FieldLabel, fontSize = 10.sp, letterSpacing = 1.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(3.dp))
                Box {
                    if (value.isEmpty()) {
                        Text(placeholder, color = MutedGrey, fontSize = 14.sp)
                    }
                    BasicTextField(
                        value = value,
                        onValueChange = onValueChange,
                        enabled = enabled,
                        singleLine = true,
                        textStyle = TextStyle(color = Color.White, fontSize = 14.sp),
                        cursorBrush = SolidColor(Ember),
                        interactionSource = interaction,
                        visualTransformation = if (isPassword && !passwordVisible) PasswordVisualTransformation() else VisualTransformation.None,
                        keyboardOptions = KeyboardOptions(keyboardType = keyboardType, imeAction = imeAction),
                        keyboardActions = KeyboardActions(onDone = { onImeAction() }),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
            if (isPassword) {
                IconButton(onClick = onTogglePassword, modifier = Modifier.size(28.dp)) {
                    Icon(
                        if (passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                        contentDescription = null,
                        tint = MutedGrey,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
        if (error != null) {
            Text(
                error,
                color = Ember,
                fontSize = 11.sp,
                modifier = Modifier.padding(start = 18.dp, top = 4.dp)
            )
        }
    }
}

// ── Butonul principal, roșu, cu săgeată în cerc ────────────────────────
@Composable
private fun LoginButton(text: String, enabled: Boolean, loading: Boolean, onClick: () -> Unit) {
    val shape = RoundedCornerShape(20.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(62.dp)
            .clip(shape)
            .background(
                if (enabled) Brush.horizontalGradient(listOf(Color(0xFFD81722), Ember, Color(0xFFA5111A)))
                else SolidColor(Color(0xFF2A1819))
            )
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 22.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (loading) {
            CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
        } else {
            Text(
                text,
                color = if (enabled) Color.White else Color.White.copy(alpha = 0.35f),
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
        Spacer(Modifier.weight(1f))
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = if (enabled) 0.18f else 0.06f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Default.ArrowForward,
                contentDescription = null,
                tint = if (enabled) Color.White else Color.White.copy(alpha = 0.35f),
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

/** Silueta de măr pentru butonul Apple (vector desenat, fără resurse). */
@Composable
private fun AppleLogo(color: Color) {
    Canvas(modifier = Modifier.size(16.dp)) {
        val w = size.width
        val h = size.height
        val body = Path().apply {
            moveTo(w * 0.50f, h * 0.30f)
            cubicTo(w * 0.36f, h * 0.22f, w * 0.14f, h * 0.30f, w * 0.14f, h * 0.56f)
            cubicTo(w * 0.14f, h * 0.79f, w * 0.30f, h * 0.96f, w * 0.42f, h * 0.88f)
            cubicTo(w * 0.47f, h * 0.85f, w * 0.53f, h * 0.85f, w * 0.58f, h * 0.88f)
            cubicTo(w * 0.70f, h * 0.96f, w * 0.86f, h * 0.79f, w * 0.86f, h * 0.56f)
            cubicTo(w * 0.86f, h * 0.30f, w * 0.64f, h * 0.22f, w * 0.50f, h * 0.30f)
            close()
        }
        drawPath(body, color)
        val leaf = Path().apply {
            moveTo(w * 0.52f, h * 0.27f)
            cubicTo(w * 0.55f, h * 0.10f, w * 0.71f, h * 0.02f, w * 0.83f, h * 0.04f)
            cubicTo(w * 0.81f, h * 0.19f, w * 0.67f, h * 0.30f, w * 0.52f, h * 0.27f)
            close()
        }
        drawPath(leaf, color)
    }
}

@Composable
private fun ProviderButton(
    label: String,
    enabled: Boolean,
    loading: Boolean,
    modifier: Modifier = Modifier,
    icon: @Composable () -> Unit,
    onClick: () -> Unit
) {
    Row(
        modifier = modifier
            .height(54.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(FieldBg)
            .border(1.dp, FieldBorder, RoundedCornerShape(18.dp))
            .clickable(enabled = enabled, onClick = onClick),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        if (loading) {
            CircularProgressIndicator(modifier = Modifier.size(18.dp), color = Color.White, strokeWidth = 2.dp)
        } else {
            icon()
            Spacer(Modifier.width(10.dp))
            Text(label, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}
