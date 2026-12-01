package com.example.kinetic.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.example.kinetic.ThemeMode

/**
 * Progres global al temei (0f = light, 1f = dark). Valoare STATICĂ — culorile comută
 * instant, fără animație per-frame. Tranziția vizuală e făcută de un singur fade subtil
 * pe conținut în MainActivity (alpha), care nu provoacă recompuneri. Astfel switch-ul
 * nu mai are lag chiar și pe device-uri mid-range.
 */
val LocalThemeProgress = staticCompositionLocalOf { 0f }

/** Tema globală rezolvată (dark = true), pentru componentele care primesc isDark separat. */
val LocalThemeIsDark = staticCompositionLocalOf { false }

@Composable
fun KineticTheme(themeMode: ThemeMode = ThemeMode.SYSTEM, content: @Composable () -> Unit) {
    val isDark = when (themeMode) {
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }

    // Culori directe, fără lerp animat: instant, zero recompuneri la comutare.
    val k = Kinetic.colors(isDark)
    val colorScheme = if (isDark) {
        // Înainte se folosea lightColorScheme și în dark: componentele Material care
        // nu sunt desenate manual (dialoguri, text field-uri, snackbar, ripple,
        // selecție de text) primeau suprafețe albe și text închis peste fundalul
        // negru. Acum fiecare temă are schema ei.
        darkColorScheme(
            primary = k.accent,
            onPrimary = Color.White,
            primaryContainer = k.accent.copy(alpha = 0.22f),
            onPrimaryContainer = k.t1,
            secondary = k.t1,
            onSecondary = k.bg,
            secondaryContainer = k.s3,
            onSecondaryContainer = k.t1,
            tertiary = k.warn,
            onTertiary = Color(0xFF1A1200),
            tertiaryContainer = k.warn.copy(alpha = 0.20f),
            onTertiaryContainer = k.t1,
            // Transparent: fundalul e culoarea plată globală (AppBackground) pictată
            // la rădăcina din MainActivity — orice Scaffold/Surface implicit devine
            // fereastră spre ea, nu un strat opac peste el.
            background = Color.Transparent,
            onBackground = k.t1,
            surface = k.s2,
            onSurface = k.t1,
            surfaceVariant = k.s1,
            onSurfaceVariant = k.t2,
            surfaceTint = k.accent,
            inverseSurface = k.t1,
            inverseOnSurface = k.bg,
            error = k.accent,
            onError = Color.White,
            errorContainer = k.accent.copy(alpha = 0.22f),
            onErrorContainer = k.t1,
            outline = k.hairStrong,
            outlineVariant = k.hair,
            scrim = Color.Black
        )
    } else {
        lightColorScheme(
            primary = k.accent,
            onPrimary = Color.White,
            primaryContainer = k.accent.copy(alpha = 0.12f),
            onPrimaryContainer = k.t1,
            secondary = k.t1,
            onSecondary = Color.White,
            secondaryContainer = k.s3,
            onSecondaryContainer = k.t1,
            tertiary = k.warn,
            onTertiary = Color.White,
            tertiaryContainer = k.warn.copy(alpha = 0.14f),
            onTertiaryContainer = k.t1,
            background = Color.Transparent,
            onBackground = k.t1,
            surface = if (isDark) k.s2 else Color.White,
            onSurface = k.t1,
            surfaceVariant = if (isDark) k.s1 else Color.White,
            onSurfaceVariant = k.t2,
            surfaceTint = k.accent,
            inverseSurface = k.t1,
            inverseOnSurface = Color.White,
            error = k.accent,
            onError = Color.White,
            errorContainer = k.accent.copy(alpha = 0.12f),
            onErrorContainer = k.t1,
            outline = k.hairStrong,
            outlineVariant = k.hair,
            scrim = Color.Black
        )
    }

    CompositionLocalProvider(
        LocalThemeProgress provides if (isDark) 1f else 0f,
        LocalThemeIsDark provides isDark
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = KineticTypography,
            content = content
        )
    }
}
