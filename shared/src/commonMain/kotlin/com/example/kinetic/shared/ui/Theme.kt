package com.example.kinetic.shared.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/**
 * F4.1: Kinetic Volcanic theme for shared Compose Multiplatform UI.
 * Same Ember identity as the Android app (THEME.md); iOS gets it free.
 */

val Ember = Color(0xFFEC0123)
val EmberDark = Color(0xFFAB0120)
val EmberLight = Color(0xFFFF4444)
val DeepTealBlack = Color(0xFF121212)
val DarkTeal = Color(0xFF1C1416)
val DarkCardElevated = Color(0xFF2A1C1E)
val TextWarmWhite = Color(0xFFF5EDDA)
val LightBackground = Color(0xFFF8F5F0)
val LightCard = Color(0xFFFFFFFF)
val LightTextPrimary = Color(0xFF1A2E32)
val RecoveryGreen = Color(0xFF4CAF50)
val BestSetGold = Color(0xFFFFD700)

private val DarkScheme = darkColorScheme(
    primary = Ember,
    onPrimary = Color.White,
    primaryContainer = EmberDark,
    secondary = EmberLight,
    background = DeepTealBlack,
    surface = DarkTeal,
    surfaceVariant = DarkCardElevated,
    onBackground = TextWarmWhite,
    onSurface = TextWarmWhite,
    tertiary = RecoveryGreen,
)

private val LightScheme = lightColorScheme(
    primary = Ember,
    onPrimary = Color.White,
    primaryContainer = EmberLight,
    secondary = EmberDark,
    background = LightBackground,
    surface = LightCard,
    onBackground = LightTextPrimary,
    onSurface = LightTextPrimary,
    tertiary = RecoveryGreen,
)

@Composable
fun KineticTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkScheme else LightScheme,
        typography = Typography(),
        content = content,
    )
}
