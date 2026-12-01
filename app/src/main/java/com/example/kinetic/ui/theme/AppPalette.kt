package com.example.kinetic.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance

/**
 * Paleta aplicației — proiecția sistemului de design „KINETIC".
 *
 * Toate câmpurile derivă acum din [Kinetic.colors], deci o singură schimbare în
 * `Tokens.kt` mută TOATĂ aplicația: ecrane, dialoguri, sheet-uri, bare.
 * Numele câmpurilor au rămas aceleași ca înainte ca să nu se atingă niciun
 * call-site (sunt peste 40 de ecrane care le folosesc).
 */
data class AppPalette(
    val bg: Color,
    val sf: Color,
    val cr: Color,
    val card: Color,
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

/**
 * Paleta e STATICĂ: culorile comută instant la schimbarea temei (zero animație
 * per-frame → zero jank). Tranziția vizuală e un singur fade subtil pe conținut
 * în MainActivity, care nu provoacă recompuneri.
 */
@Composable
fun appPalette(isDark: Boolean): AppPalette = buildPalette(isDark)

private fun buildPalette(isDark: Boolean): AppPalette {
    val k = Kinetic.colors(isDark)

    // Culorile semantice rămân singura excepție de la regula „un accent": sunt
    // folosite strict pentru date (inele de activitate, grafice, categorii),
    // unde diferența dintre serii poartă informație. În rest, accentul e unic.
    val gn = k.live
    val am = k.warn
    // Albastru și violet devin două trepte de neutru: în EXERCISES și MOST TRAINED
    // erau singurele pete de culoare rămase, iar informația o duce eticheta.
    val bl = if (isDark) Color(0xFFB9B6B0) else Color(0xFF6E6A64)
    val pu = if (isDark) Color(0xFF9C9994) else Color(0xFF8A857E)
    val rs = if (isDark) Color(0xFFFB7185) else Color(0xFFD14E63)

    return AppPalette(
        bg = k.bg,
        // Suprafețele (dialoguri, sheet-uri) stau cu o treaptă peste carduri.
        sf = if (isDark) k.s2 else Color.White,
        cr = if (isDark) k.s1 else Color.White,
        card = if (isDark) k.s1 else Color.White,
        bd = k.hair,
        tp = k.t1,
        ts = k.t2,
        tt = k.t3,
        ac = k.accent,
        acg = k.accent.copy(alpha = 0.20f),
        acs = k.accent.copy(alpha = 0.07f),
        gn = gn,
        gns = gn.copy(alpha = 0.07f),
        am = am,
        ams = am.copy(alpha = 0.07f),
        bl = bl,
        bls = bl.copy(alpha = 0.07f),
        pu = pu,
        pus = pu.copy(alpha = 0.07f),
        rs = rs,
        rss = rs.copy(alpha = 0.07f)
    )
}

/**
 * Overlay/"track" culoare care se adaptează la temă:
 * alb cu alpha pe dark, negru cu alpha pe light.
 */
fun AppPalette.overlay(alpha: Float): Color {
    val darkBg = bg.luminance() < 0.5f
    return if (darkBg) Color.White.copy(alpha = alpha) else Color.Black.copy(alpha = alpha)
}
