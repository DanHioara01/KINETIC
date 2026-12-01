package com.example.kinetic.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.kinetic.R

// Toate familiile de text folosesc variantele `*_mono`: sunt aceleași fonturi cu
// glifele 0–9 înlocuite cu cele din JetBrains Mono (avans uniform 600/1000).
// Astfel cifrele ies mono oriunde, inclusiv în propoziții, fără să schimbăm
// fiecare apel `Text(...)` în parte.
val Oswald = FontFamily(
    Font(R.font.oswald_medium_mono, FontWeight.Medium),
    Font(R.font.oswald_semibold_mono, FontWeight.SemiBold),
)

val GeneralSans = FontFamily(
    Font(R.font.general_sans_regular_mono, FontWeight.Normal),
    Font(R.font.general_sans_medium_mono, FontWeight.Medium),
    Font(R.font.general_sans_semibold_mono, FontWeight.SemiBold),
)

val EncodeSansSemiExpanded = FontFamily(
    Font(R.font.encode_sans_semi_expanded_regular_mono, FontWeight.Normal),
    Font(R.font.encode_sans_semi_expanded_medium_mono, FontWeight.Medium),
    Font(R.font.encode_sans_semi_expanded_semibold_mono, FontWeight.SemiBold),
    Font(R.font.encode_sans_semi_expanded_bold_mono, FontWeight.Bold),
)

val Varien = FontFamily(
    Font(R.font.varien, FontWeight.Normal),
)

/**
 * Titlurile cardurilor de exercițiu (PDF-ul „Kinetic Exercise Card”):
 * condensat, foarte gras, folosit exclusiv în majuscule.
 */
val BarlowCondensed = FontFamily(
    Font(R.font.barlow_condensed_extrabold_mono, FontWeight.ExtraBold),
)

val Inter = FontFamily(
    Font(R.font.inter_regular_mono, FontWeight.Normal),
    Font(R.font.inter_medium_mono, FontWeight.Medium),
    Font(R.font.inter_semibold_mono, FontWeight.SemiBold),
    Font(R.font.inter_bold_mono, FontWeight.Bold),
)

val JetBrainsMono = FontFamily(
    Font(R.font.jetbrains_mono_regular, FontWeight.Normal),
    Font(R.font.jetbrains_mono_medium, FontWeight.Medium),
    Font(R.font.jetbrains_mono_semibold, FontWeight.SemiBold),
    Font(R.font.jetbrains_mono_bold, FontWeight.Bold),
)

val KineticTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = EncodeSansSemiExpanded,
        fontSize = 48.sp,
        fontWeight = FontWeight.Normal,
        letterSpacing = 0.sp,
    ),
    displayMedium = TextStyle(
        fontFamily = EncodeSansSemiExpanded,
        fontSize = 40.sp,
        fontWeight = FontWeight.Normal,
        letterSpacing = 0.sp,
    ),
    displaySmall = TextStyle(
        fontFamily = EncodeSansSemiExpanded,
        fontSize = 32.sp,
        fontWeight = FontWeight.Normal,
        letterSpacing = 0.sp,
    ),
    headlineLarge = TextStyle(
        fontFamily = EncodeSansSemiExpanded,
        fontSize = 28.sp,
        fontWeight = FontWeight.Normal,
        letterSpacing = 0.sp,
    ),
    headlineMedium = TextStyle(
        fontFamily = EncodeSansSemiExpanded,
        fontSize = 24.sp,
        fontWeight = FontWeight.Normal,
        letterSpacing = 0.sp,
    ),
    headlineSmall = TextStyle(
        fontFamily = EncodeSansSemiExpanded,
        fontSize = 20.sp,
        fontWeight = FontWeight.Normal,
        letterSpacing = 0.sp,
    ),
    titleLarge = TextStyle(
        fontFamily = EncodeSansSemiExpanded,
        fontSize = 16.sp,
        fontWeight = FontWeight.Normal,
        letterSpacing = 0.sp,
    ),
    titleMedium = TextStyle(
        fontFamily = EncodeSansSemiExpanded,
        fontSize = 15.sp,
        fontWeight = FontWeight.Normal,
        letterSpacing = 0.sp,
    ),
    titleSmall = TextStyle(
        fontFamily = EncodeSansSemiExpanded,
        fontSize = 13.sp,
        fontWeight = FontWeight.Normal,
        letterSpacing = 0.04.sp,
    ),
    bodyLarge = TextStyle(
        fontFamily = EncodeSansSemiExpanded,
        fontSize = 16.sp,
        fontWeight = FontWeight.Normal,
        lineHeight = 24.sp,
        letterSpacing = 0.sp,
    ),
    bodyMedium = TextStyle(
        fontFamily = EncodeSansSemiExpanded,
        fontSize = 13.sp,
        fontWeight = FontWeight.Normal,
        letterSpacing = 0.sp,
    ),
    bodySmall = TextStyle(
        fontFamily = EncodeSansSemiExpanded,
        fontSize = 12.sp,
        fontWeight = FontWeight.Normal,
        letterSpacing = 0.sp,
    ),
    labelLarge = TextStyle(
        fontFamily = EncodeSansSemiExpanded,
        fontSize = 14.sp,
        fontWeight = FontWeight.Medium,
        letterSpacing = 0.sp,
    ),
    labelMedium = TextStyle(
        fontFamily = EncodeSansSemiExpanded,
        fontSize = 13.sp,
        fontWeight = FontWeight.Medium,
        letterSpacing = 0.sp,
    ),
    labelSmall = TextStyle(
        fontFamily = EncodeSansSemiExpanded,
        fontSize = 12.sp,
        fontWeight = FontWeight.Medium,
        letterSpacing = 0.sp,
    ),
)
