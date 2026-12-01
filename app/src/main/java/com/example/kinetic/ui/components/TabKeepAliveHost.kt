package com.example.kinetic.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp

/**
 * Keep-alive host pentru tab-urile dashboard-ului: ecranele odată compuse rămân
 * în arbore, parcate offscreen (offset -10000dp + alpha 0 + clipToBounds → zero
 * desen), deci revenirea la un tab vizitat e instant (zero recompoziție rece).
 * Tab-urile inactive păstrează starea (scroll, câmpuri) — trade-off acceptat
 * pentru navigare instant.
 * La activare, tab-ul intră cu fade + scală subtilă (250ms); ieșirea e
 * instantanee (parcare offscreen), fără dublă animație.
 */
@Composable
fun TabKeepAliveHost(
    activeTab: Int,
    keptTabs: Set<Int>,
    modifier: Modifier = Modifier,
    content: @Composable (keptTab: Int) -> Unit
) {
    Box(modifier = modifier.fillMaxSize().clipToBounds()) {
        keptTabs.sorted().forEach { keptTab ->
            key(keptTab) {
            val isActive = keptTab == activeTab
            // Conținutul rămâne mereu compus (keep-alive); doar vizibilitatea se animă.
            val tabAlpha by animateFloatAsState(
                targetValue = if (isActive) 1f else 0f,
                animationSpec = tween(250),
                label = "tabAlpha"
            )
            val tabScale by animateFloatAsState(
                targetValue = if (isActive) 1f else 0.98f,
                animationSpec = tween(250),
                label = "tabScale"
            )
            val parking = if (isActive) Modifier
            else Modifier
                .offset(x = (-10000).dp)
                .alpha(0f)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .then(parking)
                    .graphicsLayer {
                        alpha = tabAlpha
                        scaleX = tabScale
                        scaleY = tabScale
                    }
            ) {
                content(keptTab)
            }
            }
        }
    }
}
