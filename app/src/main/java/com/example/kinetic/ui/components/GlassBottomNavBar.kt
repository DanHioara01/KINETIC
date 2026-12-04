package com.example.kinetic.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kinetic.ui.theme.JetBrainsMono
import com.example.kinetic.ui.theme.*

data class GlassNavTab(val iconRes: Int, val label: String, val tabIndex: Int)

/** Padding-ul orizontal al Row-ului de tab-uri (pt. geometria indicatorului/cardului). */
private val GlassNavRowPadding = 6.dp
/** Padding-ul vertical al Row-ului (cardul are înălțimea = 66 - 2*5). */
private const val GlassNavRowVerticalPaddingDp = 5
/** Înălțimea de bază a pilulei, înainte de scalarea cu fontScale. */
private const val GlassNavBaseHeightDp = 66
/** Cât crește bara cu fontScale-ul sistemului (plafonat ca etichetele să nu iasă). */
private const val GlassNavFontScaleCap = 1.3f
/** Marginea de jos a pilulei flotante față de marginea ecranului (aplicată în MainActivity). */
val GlassNavBottomMargin = 10.dp

/**
 * Înălțimea reală a pilulei la fontScale-ul curent — aceeași formulă pe care o folosește
 * [GlassBottomNavBar]. Ecranele care lasă loc sub conținut o folosesc ca să rămână corecte
 * și la font mare.
 */
@Composable
fun glassBottomNavBarHeight(): Dp =
    GlassNavBaseHeightDp.dp * LocalDensity.current.fontScale.coerceAtMost(GlassNavFontScaleCap)

/** Tot spațiul ocupat pe verticală de navbar-ul flotant: pilula + marginea de jos. */
@Composable
fun glassBottomNavOccupiedHeight(): Dp = glassBottomNavBarHeight() + GlassNavBottomMargin

/**
 * Navbar flotant „Translucent Glass": pilulă dark translucidă cu bordură fină,
 * cardul frosted ALUNECĂ lin între tab-uri, indicatorul alb rămâne centrat exact
 * deasupra cardului, icon + label uppercase mono.
 *
 * Performanță: TOT ce se mișcă e animat în draw-phase (graphicsLayer translationX,
 * citind un singur Animatable<Float>) → zero relayout, zero recompoziție pe frame.
 * Glow-ul pulsant își schimbă doar alpha-ul layer-ului, nu recompozează nimic.
 */
@Composable
fun GlassBottomNavBar(
    tabs: List<GlassNavTab>,
    selectedIndex: Int,
    isDark: Boolean,
    modifier: Modifier = Modifier,
    onTabSelected: (Int) -> Unit
) {
    val pillShape = RoundedCornerShape(30.dp)
    val itemShape = RoundedCornerShape(20.dp)
    val rowVerticalPadding = GlassNavRowVerticalPaddingDp.dp
    // Bara creste putin cu fontScale-ul sistemului (plafonat la 1.3x), ca
    // etichetele sa nu iasa din pilula la 2.0x.
    val navFontCap = LocalDensity.current.fontScale.coerceAtMost(GlassNavFontScaleCap)
    val navBarHeight = glassBottomNavBarHeight()
    val cardHeight = navBarHeight - rowVerticalPadding * 2

    // 9. Fundal plat, fără gradient: un singur strat, separare prin hairline.
    val navBg = if (isDark) DeepTealBlack else LightBackground
    val containerBrush = Brush.verticalGradient(listOf(navBg, navBg))
    val borderColor = if (isDark) Color.White.copy(alpha = 0.10f) else Color.Black.copy(alpha = 0.10f)
    val inactiveTint = if (isDark) Color.White.copy(alpha = 0.62f) else Color.Black.copy(alpha = 0.55f)
    val activeTint = if (isDark) Color.White else Color.Black
    val cardBg = if (isDark) Color.White else InkBlackSolid
    val cardBorder = if (isDark) Color.White.copy(alpha = 0.38f) else Color.Black.copy(alpha = 0.10f)
    val indicatorColor = if (isDark) Color.White else Color.Black.copy(alpha = 0.85f)

    // Glow pulsant: State citit DOAR în graphicsLayer → fără recompoziție pe frame
    val glowTransition = rememberInfiniteTransition(label = "glassNavGlow")
    val glowAlphaState = glowTransition.animateFloat(
        initialValue = 0.14f,
        targetValue = 0.26f,
        animationSpec = infiniteRepeatable(
            animation = tween(1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glassNavGlowAlpha"
    )

    BoxWithConstraints(modifier = modifier) {
        val density = LocalDensity.current
        val textMeasurer = rememberTextMeasurer()
        // Geometrie: celulele au lățimea = (lățimea pilulei - 2*padding row) / nr. tab-uri.
        val cellWidth = (maxWidth - GlassNavRowPadding * 2) / tabs.size
        val cellPx = with(density) { cellWidth.toPx() }

        // â”€â”€ UN SINGUR Animatable Float care conduce cardul + indicatorul.
        //    Valorile .value sunt citite exclusiv în blocurile graphicsLayer (draw-phase),
        //    deci animația nu declanșează nici recompoziție, nici relayout. ──
        // selectedIndex < 0 => nicio pagină selectată (niciun card alb).
        val hasSelection = selectedIndex >= 0
        val progress = remember { Animatable(selectedIndex.coerceAtLeast(0).toFloat()) }
        LaunchedEffect(selectedIndex) {
            if (hasSelection) {
                // Tween determinist (nu spring): durata exactă permite coregrafierea
                // cu schimbarea conținutului din MainActivity (delay 280ms acolo).
                progress.animateTo(
                    selectedIndex.toFloat(),
                    tween(durationMillis = 300, easing = FastOutSlowInEasing)
                )
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(pillShape)
                .background(brush = containerBrush)
                .border(1.dp, borderColor, pillShape)
        ) {
            // ── Strat 1: cardul frosted care alunecă (translationX în draw-phase) ──
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(start = GlassNavRowPadding, top = rowVerticalPadding)
                    .size(width = cellWidth, height = cardHeight)
                    .graphicsLayer { translationX = cellPx * progress.value; alpha = if (hasSelection) 1f else 0f }
            ) {
                // Glow pulsant: doar alpha-ul layer-ului se animă, structura statică
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .graphicsLayer {
                            alpha = if (isDark) glowAlphaState.value else 0.07f
                        }
                        .background(cardBg, itemShape)
                )
                // Bordura fină (statică)
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .border(1.dp, cardBorder, itemShape)
                )
            }

            // ── Strat 2: indicatorul alb de sus, centrat pe card (aceeași formulă) ──
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .offset(x = GlassNavRowPadding + (cellWidth - 22.dp) / 2)
                    .graphicsLayer { translationX = cellPx * progress.value; alpha = if (hasSelection) 1f else 0f }
                    .size(width = 22.dp, height = 3.dp)
                    .background(indicatorColor, RoundedCornerShape(2.dp))
            )

            // ── Strat 3: conținutul tab-urilor (icon + label) ──
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(navBarHeight)
                    .padding(horizontal = GlassNavRowPadding, vertical = rowVerticalPadding),
                horizontalArrangement = Arrangement.spacedBy(0.dp)
            ) {
                // O singură mărime pentru toate etichetele (cea care încape în
                // orice celulă) — evită amestecul de mărimi între tab-uri când
                // o limbă are cuvinte mai lungi (ex. ro: „ANTRENAMENT").
                // Pilula are înălțime fixă (66dp), deci creșterea textului e
                // plafonată la 1.3x; altfel la 2.0x etichetele ies din bară.
                val labelScale = navFontCap / density.fontScale
                val navLabelSize = remember(tabs, cellWidth, labelScale) {
                    val available = with(density) { cellWidth.toPx() }
                    val candidates = listOf(12, 11, 10).map { (it * labelScale).sp }
                    candidates.firstOrNull { size ->
                        tabs.all { tab ->
                            textMeasurer.measure(
                                text = AnnotatedString(tab.label),
                                style = TextStyle(
                                    fontFamily = JetBrainsMono,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = size,
                                    letterSpacing = 0.sp
                                ),
                                maxLines = 1
                            ).size.width <= available
                        }
                    } ?: candidates.last()
                }

                tabs.forEachIndexed { index, tab ->
                    val selected = hasSelection && index == selectedIndex

                    // Bounce pe icon: citit în graphicsLayer → draw-phase only
                    val iconBounce by animateFloatAsState(
                        targetValue = if (selected) 1.14f else 1f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMedium
                        ),
                        label = "glassNavBounce$index"
                    )

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(itemShape)
                            .pressable { onTabSelected(tab.tabIndex) },
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                painter = painterResource(tab.iconRes),
                                contentDescription = tab.label,
                                tint = if (selected) activeTint else inactiveTint,
                                modifier = Modifier
                                    .size(23.dp)
                                    .graphicsLayer {
                                        scaleX = iconBounce
                                        scaleY = iconBounce
                                    }
                            )
                            Spacer(Modifier.height(3.dp))
                            Text(
                                tab.label,
                                color = if (selected) activeTint else inactiveTint,
                                fontSize = navLabelSize,
                                lineHeight = navLabelSize * 1.15f,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                letterSpacing = 0.sp,
                                fontFamily = JetBrainsMono,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}
