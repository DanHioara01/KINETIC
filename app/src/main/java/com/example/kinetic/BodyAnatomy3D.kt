package com.example.kinetic

import android.os.SystemClock
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.RotateRight
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import kotlin.math.abs
import kotlin.math.exp
import com.example.kinetic.ui.theme.*

/**
 * Harta de recuperare 3D: o singură figură care se rotește pe axa verticală.
 *
 * - rotație automată lină (360° continuu);
 * - drag orizontal pentru rotație manuală; după [idleResumeMillis] fără
 *   interacțiune, rotația automată reia cu o rampă scurtă;
 * - randarea se oprește când composable-ul iese din compoziție (LazyColumn)
 *   sau când aplicația nu mai e în prim-plan;
 * - atingerea unei grupe întoarce cheia existentă din catalog prin
 *   [onGroupClick], ca filtrele ecranului să funcționeze neschimbate.
 */
@Composable
fun BodyAnatomy3D(
    recoveryMap: Map<String, Double>,
    onGroupClick: (String) -> Unit = {},
    modifier: Modifier = Modifier,
    autoRotate: Boolean = true,
    idleResumeMillis: Long = 3_000L,
    contentDescription: String? = null
) {
    val renderer = remember { AnatomyRenderer() }
    val levels = remember(recoveryMap) {
        FloatArray(MuscleGroup.entries.size) { i ->
            MuscleGroup.entries[i].levelIn(recoveryMap)
        }
    }
    val rotation = remember { mutableFloatStateOf(18f) }
    // 0 = nicio interacțiune încă, deci rotația automată pornește imediat.
    val lastInteraction = remember { mutableLongStateOf(0L) }
    val isDragging = remember { mutableStateOf(false) }

    // Oprește bucla când aplicația nu mai e vizibilă (ON_STOP), nu la dialoguri.
    val lifecycleOwner = LocalLifecycleOwner.current
    var screenActive by remember {
        mutableStateOf(lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED))
    }
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> screenActive = true
                Lifecycle.Event.ON_STOP -> {
                    screenActive = false
                    // un gest întrerupt de background nu trebuie să blocheze rotația la revenire
                    isDragging.value = false
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(screenActive, autoRotate) {
        if (!screenActive || !autoRotate) return@LaunchedEffect
        var speed = 0f
        var lastFrame = withFrameNanos { it }
        while (true) {
            withFrameNanos { now ->
                val dt = ((now - lastFrame) / 1_000_000_000.0).toFloat().coerceIn(0f, 0.05f)
                lastFrame = now
                if (isDragging.value) {
                    // Degetul are control deplin: fără inerție din rotația automată.
                    speed = 0f
                } else {
                    val idleFor = SystemClock.uptimeMillis() - lastInteraction.longValue
                    val target = if (idleFor >= idleResumeMillis) AUTO_DEGREES_PER_SECOND else 0f
                    speed += (target - speed) * (1f - exp(-dt * 4f))
                    if (abs(speed) > 0.02f) {
                        rotation.floatValue = (rotation.floatValue + speed * dt + 360f) % 360f
                    }
                }
            }
        }
    }

    Box(modifier = modifier) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .then(
                    if (contentDescription != null) {
                        Modifier.semantics { this.contentDescription = contentDescription ?: "" }
                    } else Modifier
                )
                .pointerInput(Unit) {
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        isDragging.value = true
                        lastInteraction.longValue = SystemClock.uptimeMillis()
                        var totalX = 0f
                        var totalY = 0f
                        var mode = 0 // 0 = indecis, 1 = rotire, 2 = scroll vertical
                        var change = down
                        do {
                            val event = awaitPointerEvent()
                            val pointer = event.changes.firstOrNull { it.id == down.id } ?: break
                            change = pointer
                            val delta = pointer.positionChange()
                            totalX += delta.x
                            totalY += delta.y
                            if (mode == 0) {
                                if (abs(totalX) > viewConfiguration.touchSlop || abs(totalY) > viewConfiguration.touchSlop) {
                                    mode = if (abs(totalX) > abs(totalY)) 1 else 2
                                }
                            }
                            if (mode == 1) {
                                rotation.floatValue = (rotation.floatValue + delta.x * 0.55f + 360f) % 360f
                                lastInteraction.longValue = SystemClock.uptimeMillis()
                                pointer.consume()
                            }
                        } while (change.pressed)
                        isDragging.value = false

                        if (mode == 0) {
                            renderer.hitTest(down.position.x, down.position.y)?.let { group ->
                                onGroupClick(group.catalogKey)
                            }
                        }
                    }
                }
        ) {
            val center = Offset(size.width * 0.5f, size.height * 0.47f)
            val haloRadius = size.minDimension * 0.56f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        AccentVeil,
                        AccentVeilSoft,
                        Color.Transparent
                    ),
                    center = center,
                    radius = haloRadius
                ),
                radius = haloRadius,
                center = center
            )
            // umbră caldă la sol, fără fundal opac
            val floorTop = size.height * 0.885f
            val floorWidth = size.width * 0.46f
            drawOval(
                brush = Brush.radialGradient(
                    colors = listOf(AccentGlowSoft, AccentGlowFaint, Color.Transparent),
                    center = Offset(size.width * 0.5f, floorTop + size.height * 0.018f),
                    radius = floorWidth * 0.6f
                ),
                topLeft = Offset(size.width * 0.5f - floorWidth * 0.5f, floorTop),
                size = Size(floorWidth, size.height * 0.055f)
            )
            renderer.updateLevels(levels)
            drawIntoCanvas { canvas ->
                renderer.draw(
                    canvas = canvas.nativeCanvas,
                    widthPx = size.width,
                    heightPx = size.height,
                    rotationDegrees = rotation.floatValue
                )
            }
        }

        Row(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 10.dp, bottom = 10.dp)
                .background(ScrimDeep, RoundedCornerShape(50))
                .border(1.dp, HairWhite10, RoundedCornerShape(50))
                .padding(horizontal = 8.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.RotateRight,
                contentDescription = null,
                tint = CreamSoft80,
                modifier = Modifier.size(12.dp)
            )
            Spacer(Modifier.width(4.dp))
            Text(
                text = "360°",
                color = CreamSoft80,
                fontSize = 12.sp
            )
        }
    }
}

private const val AUTO_DEGREES_PER_SECOND = 23f
