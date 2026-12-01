package com.example.kinetic.ui.theme

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind

/**
 * Fundalul global al aplicației: culoare PLATĂ, solidă — fără gradient, fără
 * straturi radiale, fără animație.
 *
 * Tonul e EXACT `DarkBackground` / `LightBackground` din paletă, adică aceeași
 * valoare pe care o folosește `palette.bg` pentru dialoguri, sheet-uri și
 * rădăcinile ecranelor. Asta elimină complet diferența care exista înainte
 * (gradientul pornea de la #040303, paleta de la #121212) — nu mai apar
 * dreptunghiuri mai deschise sau mai închise între straturi.
 *
 * Se pictează O SINGURĂ DATĂ, la rădăcina din MainActivity; straturile de
 * deasupra (Scaffold-urile, KineticAppBar, rădăcinile ecranelor) sunt
 * transparente, deci culoarea rămâne vizibilă pe tot ecranul.
 *
 * Cost pe frame: un singur `drawRect` static. Zero animații infinite, zero
 * gradiente radiale full-screen redesenate la 60/120fps.
 */
@Composable
fun AppBackground(isDark: Boolean, modifier: Modifier = Modifier) {
    val bg = if (isDark) DarkBackground else LightBackground
    Box(
        modifier = modifier
            .fillMaxSize()
            .drawBehind { drawRect(color = bg) }
    )
}
