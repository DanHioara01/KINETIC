package com.example.kinetic.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics

/**
 * Kit animații tactile subtile (stil premium, fără bounce).
 *
 * Înlocuiește `Modifier.clickable { }` pe suprafețele custom (Box/Card/Row):
 * la apăsare scalează la 0.97, aprinde un flash alb subtil (0.06) și revine
 * în ~200ms. Flash-ul e desenat în draw-phase (drawBehind), fără recomposition
 * pe frame-urile de mișcare.
 * Material Button-urile își păstrează ripple-ul nativ — nu le înlocuiți.
 */
fun Modifier.pressable(
    enabled: Boolean = true,
    pressedScale: Float = 0.97f,
    durationMs: Int = 200,
    flash: Boolean = true,
    onClick: () -> Unit
): Modifier = composed {
    var pressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (pressed) pressedScale else 1f,
        animationSpec = tween(durationMs),
        label = "pressable"
    )
    val flashAlpha by animateFloatAsState(
        targetValue = if (pressed && flash) 0.06f else 0f,
        animationSpec = tween(if (pressed) 60 else 250),
        label = "pressableFlash"
    )
    this
        .graphicsLayer(scaleX = scale, scaleY = scale)
        .drawBehind {
            // Citit în draw-phase: doar invalidare de desenare, fără recompoziție.
            if (flashAlpha > 0.001f) {
                drawRect(color = Color.White.copy(alpha = flashAlpha))
            }
        }
        .semantics { role = Role.Button }
        .pointerInput(enabled, onClick) {
            detectTapGestures(
                onPress = {
                    if (!enabled) return@detectTapGestures
                    pressed = true
                    tryAwaitRelease()
                    pressed = false
                },
                onTap = { if (enabled) onClick() }
            )
        }
}
