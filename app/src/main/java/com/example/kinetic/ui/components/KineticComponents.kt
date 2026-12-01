package com.example.kinetic.ui.components

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.EaseOutCubic
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kinetic.ui.theme.AppPalette
import com.example.kinetic.ui.theme.Cream
import com.example.kinetic.ui.theme.Ember
import com.example.kinetic.ui.theme.JetBrainsMono
import com.example.kinetic.ui.theme.LightCard
import com.example.kinetic.ui.theme.buttonBg
import com.example.kinetic.ui.theme.buttonText
import com.example.kinetic.ui.theme.RedButtonGradient
import com.example.kinetic.ui.theme.TanGold
import com.example.kinetic.ui.theme.EncodeSansSemiExpanded
import com.example.kinetic.ui.theme.*

// ============================================================
// KINETIC Volcanic design system — componente reutilizabile.
// Folosite de tab-urile principale (Home/Stats/Water/Profile),
// jurnalul alimentar și noile ecrane (Calculator Metabolic).
// ============================================================

/** Etichetă micro mono uppercase — „CALCUL HIBRID", „ONE-TAP LOG" etc. */
@Composable
fun MicroLabel(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = Ember,
    alpha: Float = 0.95f,
    fontSize: androidx.compose.ui.unit.TextUnit = 11.sp
) {
    Text(
        text = text.uppercase(),
        modifier = modifier,
        fontFamily = JetBrainsMono,
        fontWeight = FontWeight.Medium,
        fontSize = fontSize,
        letterSpacing = 1.6.sp,
        color = color.copy(alpha = alpha)
    )
}

/** Antet de secțiune din mockup-uri: titlu mare Varien + etichetă mono uppercase în dreapta. */
@Composable
fun KineticSectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    titleColor: Color = Cream,
    actionColor: Color = Ember,
    onActionClick: (() -> Unit)? = null
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = title,
            fontFamily = EncodeSansSemiExpanded,
            fontWeight = FontWeight.Bold,
            fontSize = 22.sp,
            color = titleColor
        )
        if (actionLabel != null) {
            Text(
                text = actionLabel.uppercase(),
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .clickable(enabled = onActionClick != null) { onActionClick?.invoke() }
                    .padding(horizontal = 4.dp, vertical = 2.dp),
                fontFamily = JetBrainsMono,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp,
                letterSpacing = 1.4.sp,
                color = actionColor
            )
        }
    }
}

/** Pill mono mic de status („SINCRONIZAT", „CONECTAT", „PRO"). */
@Composable
fun StatusChip(
    text: String,
    modifier: Modifier = Modifier,
    accent: Color = Ember,
    filled: Boolean = false,
    leadingDot: Boolean = true
) {
    val bg = if (filled) accent else accent.copy(alpha = 0.15f)
    val fg = if (filled) Color.White else accent
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(bg)
            .border(1.dp, accent.copy(alpha = if (filled) 0f else 0.35f), RoundedCornerShape(50))
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        if (leadingDot) {
            Box(
                modifier = Modifier
                    .size(5.dp)
                    .clip(CircleShape)
                    .background(fg)
            )
        }
        Text(
            text = text.uppercase(),
            fontFamily = JetBrainsMono,
            fontWeight = FontWeight.SemiBold,
            fontSize = 12.sp,
            letterSpacing = 1.2.sp,
            color = fg
        )
    }
}

/** Un segment colorat dintr-o bară stacked; se folosește doar în interiorul [StackedMacroBar]. */
data class KineticBarSegment(
    val weight: Float,
    val color: Color
)

/** Bară orizontală stacked (distribuție macro / musculară) cu colțuri rotunjite la capete. */
@Composable
fun StackedMacroBar(
    segments: List<KineticBarSegment>,
    modifier: Modifier = Modifier,
    height: Int = 8
) {
    val total = segments.sumOf { it.weight.toDouble() }.toFloat().coerceAtLeast(0.0001f)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(height.dp)
            .clip(RoundedCornerShape(50)),
        horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        segments.forEach { seg ->
            Box(
                modifier = Modifier
                    .weight(seg.weight.coerceAtLeast(0.01f) / total)
                    .fillMaxHeight()
                    .background(seg.color)
            )
        }
    }
}

/**
 * Bară de progres pe segmente discrete (stil „Distribuție Musculară" din Stats):
 * prima porțiune capătă culoarea de accent, restul rămân pe track-uri calde.
 */
@Composable
fun SegmentedMacroBar(
    progress: Float,
    modifier: Modifier = Modifier,
    accent: Color = Ember,
    segmentCount: Int = 12,
    height: Int = 8
) {
    val p = progress.coerceIn(0f, 1f)
    val filled = (p * segmentCount).toInt()
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(height.dp),
        horizontalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        repeat(segmentCount) { i ->
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(2.dp))
                    .background(if (i < filled) accent else accent.copy(alpha = 0.14f))
            )
        }
    }
}

/** Card hero solid (design premium simplu, fără gradient): card închis + border subtil. */
@Composable
fun GradientHeroCard(
    modifier: Modifier = Modifier,
    cornerRadius: Int = 8,
    isDark: Boolean = isSystemInDarkTheme(),
    content: @Composable RowScope.() -> Unit
) {
    val bg = if (isDark) DarkCard else LightCard
    val bd = if (isDark) Color.White.copy(alpha = 0.12f) else Color.Black.copy(alpha = 0.10f)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(cornerRadius.dp))
            .background(bg)
            .border(1.dp, bd, RoundedCornerShape(cornerRadius.dp))
            .padding(18.dp),
        content = content
    )
}

/** Butonul primar solid sportiv: accent roșu, uppercase, colțuri ascuțite. */
@Composable
fun KineticPrimaryButton(
    label: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    isDark: Boolean = isSystemInDarkTheme(),
    onClick: () -> Unit
) {
    val p = appPalette(isDark)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 50.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(if (enabled) SolidColor(p.ac) else SolidColor(Color.Gray))
            .clickable(enabled = enabled) { onClick() }
            .padding(horizontal = 20.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(8.dp))
        }
        Text(
            text = label.uppercase(),
            fontFamily = Kinetic.display(15, Color.White).fontFamily ?: FontFamily.Default,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 14.sp,
            letterSpacing = 2.sp,
            color = Color.White
        )
    }
}

/** Bară XP cu progress animat — folosită în Profile („Lvl. 28 Elite • 8,420 / 10,000 XP"). */
@Composable
fun XPBar(
    progress: Float,
    modifier: Modifier = Modifier,
    trackColor: Color = TrackWhite33,
    fillBrush: Brush = SolidColor(Ember)
) {
    var started by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { started = true }
    val anim by animateFloatAsState(
        targetValue = if (started) progress.coerceIn(0f, 1f) else 0f,
        animationSpec = tween(durationMillis = 900, easing = EaseOutCubic),
        label = "xpProgress"
    )
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(8.dp)
            .clip(RoundedCornerShape(50))
            .background(trackColor)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(anim)
                .fillMaxHeight()
                .clip(RoundedCornerShape(50))
                .background(fillBrush)
        )
    }
}

/** Card de recomandare AI („Kinetic AI Insight") cu accent stânga + titlu mono. */
@Composable
fun InsightCard(
    title: String,
    body: String,
    modifier: Modifier = Modifier,
    accent: Color = Ember,
    cardColor: Color = CardDeepDark,
    footer: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(cardColor)
            .border(1.dp, accent.copy(alpha = 0.25f), RoundedCornerShape(8.dp))
            .padding(14.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(accent.copy(alpha = 0.18f)),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(accent)
            )
        }
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = title.uppercase(),
                fontFamily = JetBrainsMono,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp,
                letterSpacing = 1.4.sp,
                color = accent
            )
            Text(
                text = body,
                fontFamily = EncodeSansSemiExpanded,
                fontWeight = FontWeight.Normal,
                fontSize = 13.sp,
                lineHeight = 18.sp,
                color = Cream.copy(alpha = 0.88f)
            )
            footer?.invoke()
        }
    }
}

/** Text care numără crescător de la 0 la țintă (easeOutQuint premium, 900ms). */
@Composable
fun CountUpText(
    target: Int,
    modifier: Modifier = Modifier,
    fontFamily: FontFamily = JetBrainsMono,
    fontWeight: FontWeight = FontWeight.Bold,
    fontSize: androidx.compose.ui.unit.TextUnit = 22.sp,
    color: Color = Cream
) {
    val anim by animateIntAsState(
        targetValue = target,
        animationSpec = tween(900, easing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)),
        label = "countUp"
    )
    Text(
        text = anim.toString(),
        fontFamily = fontFamily,
        fontWeight = fontWeight,
        fontSize = fontSize,
        color = color,
        modifier = modifier
    )
}

/** Tile mic de metrică 2×2 (Stats): etichetă mono + valoare mare + caption. */
@Composable
fun MetricTile(
    label: String,
    value: String,
    caption: String,
    modifier: Modifier = Modifier,
    valueColor: Color = Cream,
    labelColor: Color = Ember,
    icon: ImageVector? = null,
    animatedInt: Int? = null,
    pulseIcon: Boolean = false
) {
    val pulse by rememberInfiniteTransition(label = "tilePulse").animateFloat(
        initialValue = 1f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(2400),
            repeatMode = RepeatMode.Reverse
        ),
        label = "tilePulseF"
    )
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(CardDeepDarkAlt)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            MicroLabel(text = label, color = labelColor)
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = labelColor.copy(alpha = 0.8f),
                    modifier = Modifier
                        .size(14.dp)
                        .then(
                            if (pulseIcon) Modifier.graphicsLayer {
                                scaleX = pulse
                                scaleY = pulse
                            } else Modifier
                        )
                )
            }
        }
        if (animatedInt != null) {
            CountUpText(
                target = animatedInt,
                fontSize = 22.sp,
                color = valueColor
            )
        } else {
            Text(
                text = value,
                fontFamily = JetBrainsMono,
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp,
                color = valueColor
            )
        }
        Text(
            text = caption,
            fontFamily = EncodeSansSemiExpanded,
            fontSize = 12.sp,
            color = Cream.copy(alpha = 0.5f)
        )
    }
}

/** Puls subtil de „live" pentru punctele roșii de status. */
@Composable
fun LiveDot(modifier: Modifier = Modifier, color: Color = Ember) {
    val transition = rememberInfiniteTransition(label = "liveDot")
    val alpha by transition.animateFloat(
        initialValue = 1f,
        targetValue = 0.25f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900),
            repeatMode = RepeatMode.Reverse
        ),
        label = "dotAlpha"
    )
    Box(
        modifier = modifier
            .size(7.dp)
            .graphicsLayer { this.alpha = alpha }
            .clip(CircleShape)
            .background(color)
    )
}

// ═══════════════════════════════════════
//  DESIGN TOKENS — componente shared (stil Stats)
// ═══════════════════════════════════════

/**
 * Antet de secțiune în stilul Stats: etichetă mono uppercase + hairline dedesubt.
 * Folosit de toate paginile redesign-uite pentru un header consistent.
 * Padding-ul e configurabil ca să funcționeze atât standalone (12/12) cât și în-card (0/8).
 */
@Composable
fun SectionTitle(
    p: AppPalette,
    text: String,
    modifier: Modifier = Modifier,
    topPadding: androidx.compose.ui.unit.Dp = 12.dp,
    bottomPadding: androidx.compose.ui.unit.Dp = 12.dp,
    showHairline: Boolean = true
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = topPadding, bottom = bottomPadding)
            .drawBehind {
                if (showHairline) {
                    val hair = 1.dp.toPx()
                    drawRect(
                        color = p.ts.copy(alpha = 0.22f),
                        topLeft = Offset(0f, size.height - hair),
                        size = Size(size.width, hair)
                    )
                }
            }
    ) {
        Text(
            text.uppercase(),
            fontFamily = JetBrainsMono,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 1.2.sp,
            color = p.ts
        )
    }
}

/**
 * Celulă de statistică: valoare mono mare + etichetă mică uppercase.
 * Același pattern ca HeroTimeCard din Stats / ProfileStatCell din Profile.
 */
@Composable
fun StatCell(
    p: AppPalette,
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    sub: String? = null,
    valueColor: Color = p.tp
) {
    Column(modifier = modifier) {
        Text(
            value,
            fontFamily = JetBrainsMono,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 22.sp,
            letterSpacing = (-1).sp,
            color = valueColor
        )
        Spacer(Modifier.height(2.dp))
        Text(
            label.uppercase(),
            fontFamily = JetBrainsMono,
            fontSize = 12.sp,
            letterSpacing = 0.8.sp,
            color = p.tt,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        if (sub != null) {
            Text(
                sub,
                fontFamily = JetBrainsMono,
                fontSize = 12.sp,
                color = p.tt,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/** Shimmer subtil pentru loading (premium, fără glow). */
@Composable
fun ShimmerBox(
    modifier: Modifier = Modifier,
    isDark: Boolean = isSystemInDarkTheme()
) {
    val transition = rememberInfiniteTransition(label = "shimmer")
    val x by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmerX"
    )
    val base = if (isDark) Color(0xFF1C1C1C) else Color(0xFFEAEAEA)
    val highlight = if (isDark) Color(0xFF2A2A2A) else Color(0xFFF5F5F5)
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(base)
            .drawBehind {
                val w = size.width
                val h = size.height
                val startX = (x * (w + h)) - h
                drawRect(
                    brush = Brush.linearGradient(
                        colors = listOf(base, highlight, base),
                        start = Offset(startX, 0f),
                        end = Offset(startX + h, h)
                    )
                )
            }
    )
}
@Composable
fun VRule(p: AppPalette, modifier: Modifier = Modifier) {
    Box(
        modifier
            .width(1.dp)
            .height(34.dp)
            .background(p.bd)
    )
}
