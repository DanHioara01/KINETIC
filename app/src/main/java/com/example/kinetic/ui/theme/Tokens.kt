package com.example.kinetic.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Sistemul de design „KINETIC": o singură scară de neutre, un accent,
 * trei roluri tipografice, trei raze.
 *
 * Regula: orice culoare dintr-un ecran vine de aici. Nu se mai scriu hex-uri
 * în fișierele de ecran.
 */
data class KineticColors(
    val bg: Color,
    val s1: Color,
    val s2: Color,
    val s3: Color,
    val hair: Color,
    val hairStrong: Color,
    val t1: Color,
    val t2: Color,
    val t3: Color,
    val t4: Color,
    val accent: Color,
    val warn: Color,
    val live: Color
)

// Neutrele: 7 trepte de alb (sau negru) peste fundal. Nimic improvizat.
private val DarkInk = Color(0xFFF2F1EF)

private val KineticDark = KineticColors(
    bg = Color(0xFF0A0A0A),
    s1 = Color(0xFF141414),
    s2 = Color(0xFF1C1C1C),
    s3 = Color(0xFF262626),
    hair = Color.White.copy(alpha = 0.12f),
    hairStrong = Color.White.copy(alpha = 0.20f),
    t1 = DarkInk,
    t2 = DarkInk.copy(alpha = 0.72f),
    t3 = DarkInk.copy(alpha = 0.58f),
    t4 = DarkInk.copy(alpha = 0.26f),
    accent = Color(0xFFFF3B30),
    warn = Color(0xFFF5A623),
    live = Color(0xFF2DD4A0)
)

private val LightInk = Color(0xFF131110)

private val KineticLight = KineticColors(
    bg = Color(0xFFF2F2F0),
    s1 = Color(0xFFFFFFFF),
    s2 = Color(0xFFF1EDE6),
    s3 = Color(0xFFE7E2D9),
    hair = Color.Black.copy(alpha = 0.10f),
    hairStrong = Color.Black.copy(alpha = 0.16f),
    t1 = LightInk,
    t2 = LightInk.copy(alpha = 0.72f),
    t3 = LightInk.copy(alpha = 0.62f),
    t4 = LightInk.copy(alpha = 0.24f),
    accent = Color(0xFFD7263D),
    warn = Color(0xFF965900),
    live = Color(0xFF147A5A)
)

object Kinetic {
    fun colors(isDark: Boolean): KineticColors = if (isDark) KineticDark else KineticLight

    // ── raze: doar trei ──
    val chip = RoundedCornerShape(4.dp)
    val card = RoundedCornerShape(8.dp)
    val sheet = RoundedCornerShape(14.dp)

    // ── ritm ──
    val gutter = 20.dp        // marginea laterală a ecranului
    val padTop = 20.dp        // padding optic: mai mult sus
    val padBottom = 16.dp     // ...mai puțin jos
    val sectionGap = 32.dp
    val rowGap = 12.dp

    // ── tipografie: trei roluri, nu doisprezece mărimi ──

    /** Display — Barlow Condensed, tracking strâns, greutate extra-bold (sportiv). */
    fun display(size: Int, color: Color): TextStyle = TextStyle(
        fontFamily = BarlowCondensed,
        fontWeight = FontWeight.ExtraBold,
        fontSize = size.sp,
        letterSpacing = 0.5.sp,
        lineHeight = (size * 0.95f).sp,
        color = color
    )

    /** Text — General Sans. */
    fun text(size: Int, color: Color, weight: FontWeight = FontWeight.Normal): TextStyle = TextStyle(
        fontFamily = GeneralSans,
        fontWeight = weight,
        fontSize = size.sp,
        letterSpacing = 0.sp,
        color = color
    )

    /** Data — JetBrains Mono, tabular prin natura fontului. */
    fun data(size: Int, color: Color, weight: FontWeight = FontWeight.Medium): TextStyle = TextStyle(
        fontFamily = JetBrainsMono,
        fontWeight = weight,
        fontSize = size.sp,
        letterSpacing = 0.sp,
        color = color
    )

    /** Eyebrow — un singur tip de etichetă în toată aplicația. */
    fun eyebrow(color: Color): TextStyle = TextStyle(
        fontFamily = Inter,
        fontWeight = FontWeight.SemiBold,
        fontSize = 11.sp,
        letterSpacing = 2.sp,
        color = color
    )

    /** Eticheta din bara de jos: mono, mică, spațiată. */
    fun navLabel(color: Color): TextStyle = TextStyle(
        fontFamily = JetBrainsMono,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        letterSpacing = 0.6.sp,
        color = color
    )
}
