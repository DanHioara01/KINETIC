package com.example.kinetic.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kinetic.LanguageManager
import com.example.kinetic.R
import com.example.kinetic.ui.theme.*

/**
 * Paleta de bază pentru efectul glass — ajustează la roșu/negru din tema Kinetic.
 */
object GlassPalette {
    val darkBackgroundTint = DeepTealBlack   // navbar dark
    val darkGlassBase = Color.White               // pearl glass base (navbar)
    val darkBorderHighlight = Color.White         // pearl hairline border
    val lightGlassBase = Color.White              // Pearl base for light mode gradient
    val lightBorderHighlight = BorderPearlLight  // Soft gray pearl border for light mode
    val lightCardTop = Color.White                // Pearl white at top
    val lightCardBottom = Color.White      // White at bottom
}

/**
 * Fundal pentru întreaga pagină — setează culoarea de fundal în funcție de tema curentă.
 * Folosit de DashboardScreen, StatsScreen etc.
 */
@Composable
fun GlassBackground(
    isDark: Boolean = isSystemInDarkTheme(),
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        AppBackground(isDark = isDark)
        content()
    }
}

/**
 * Card cu efect de glassmorphism premium.
 */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(8.dp),
    isDark: Boolean = isSystemInDarkTheme(),
    cornerRadius: Dp = 20.dp,
    contentPadding: PaddingValues = PaddingValues(20.dp),
    tint: Color? = null,
    borderColor: Color? = null,
    content: @Composable () -> Unit
) {
    val (defaultTint, defaultBorder) = GlassPalette.darkGlassBase to GlassPalette.darkBorderHighlight
    val lightTint = GlassPalette.lightGlassBase
    val lightBorder = GlassPalette.lightBorderHighlight

    val resolvedTint = tint ?: if (isDark) defaultTint else lightTint
    val resolvedBorder = borderColor ?: if (isDark) defaultBorder else lightBorder

    val solidBg = if (isDark) {
        DarkCard
    } else {
        Color.White
    }
    Box(
        modifier = modifier
            .clip(shape)
            .background(solidBg, shape = shape)
            .border(
                width = 1.dp,
                color = resolvedBorder.copy(alpha = if (isDark) 0.35f else 0.40f),
                shape = shape
            )
            .padding(contentPadding)
    ) {
        content()
    }
}

/**
 * Variantă cu blur real în spatele card-ului (API 31+ / Android 12+).
 */
@Composable
fun BlurredGlassBackground(
    modifier: Modifier = Modifier,
    blurRadius: Dp = 24.dp,
    shape: Shape = RectangleShape,
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier.blur(radius = blurRadius)
    ) {
        content()
    }
}

@Composable
fun AppGlassCard(
    modifier: Modifier = Modifier,
    p: AppPalette = appPalette(isSystemInDarkTheme()),
    cornerRadius: Dp = 18.dp,
    contentPadding: PaddingValues = PaddingValues(14.dp),
    containerColor: Color = p.cr,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    Column(
        modifier = modifier
            .clip(shape)
            .background(containerColor)
            .border(1.dp, p.bd, shape)
            .padding(contentPadding),
        content = content
    )
}

@Composable
fun AppSectionLabel(
    text: String,
    p: AppPalette = appPalette(isSystemInDarkTheme()),
    modifier: Modifier = Modifier
) {
    Text(
        text = text.uppercase(),
        fontSize = 12.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 2.5.sp,
        color = p.tt,
        modifier = modifier.padding(start = 2.dp, bottom = 10.dp)
    )
}

@Composable
fun AppBg(
    isDark: Boolean = isSystemInDarkTheme(),
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier.fillMaxSize()
    ) {
        AppBackground(isDark = isDark)
        content()
    }
}

/**
 * Acțiuni globale ale header-ului: deschiderea drawer-ului și comutarea temei.
 * Acțiunile sunt furnizate la nivelul root (MainActivity) prin CompositionLocal,
 * astfel încât KineticAppBar să funcționeze identic pe orice ecran.
 */
class KineticHeaderController(
    val isDark: Boolean,
    val onOpenMenu: () -> Unit,
    val pendingRequestsCount: Int = 0,
    val hasUnreadMessages: Boolean = false
)

val LocalKineticHeader = staticCompositionLocalOf<KineticHeaderController?> { null }

/** Marime unica pentru textul KINETIC peste tot: 20sp (ca Food Journal). */
val KineticTitleFontSize = 20.sp
val KineticTitleLetterSpacing = 4.sp

/**
 * Titlul de brand KINETIC — aceeasi marime peste tot (20sp, ca Food Journal).
 */
@Composable
fun KineticBrandTitle(
    color: Color,
    modifier: Modifier = Modifier
) {
    Text(
        "KINETIC",
        fontFamily = Varien,
        fontSize = KineticTitleFontSize,
        letterSpacing = KineticTitleLetterSpacing,
        // letterSpacing adaugă spațiu și după ultima literă; compensăm ca
        // centrul VIZUAL al textului să fie exact pe mijlocul ecranului.
        modifier = modifier.padding(end = 2.dp),
        color = color
    )
}

/**
 * Header-ul global Kinetic: iconiță (back sau meniu) + textul „KINETIC" +
 * comutatorul dark/light. Folosit pe TOATE ecranele aplicației.
 */
@Composable
fun KineticAppBar(
    onBack: (() -> Unit)? = null,
    title: (@Composable () -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val strings = LanguageManager.getStrings(context)
    val controller = LocalKineticHeader.current
    val isDark = controller?.isDark ?: isSystemInDarkTheme()
    val p = appPalette(isDark)

    // Header construit manual (fără TopAppBar) ca textul „KINETIC" să fie EXACT pe mijlocul
    // ecranului, indiferent de lățimea iconițelor laterale sau a acțiunilor.
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(64.dp)
            .background(p.bg)
    ) {
        // Titlul de brand: ancorat la stânga, cu aer în jur (nu mai concurează
        // cu nimic). Titlurile de pagină primite prin `title` rămân centrate.
        if (title != null) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                title()
            }
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(start = 56.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                KineticBrandTitle(color = p.tp)
            }
        }
        // Iconița de navigare — stânga
        Box(
            modifier = Modifier.fillMaxHeight(),
            contentAlignment = Alignment.CenterStart
        ) {
            if (onBack != null) {
                IconButton(onClick = onBack) {
                    Icon(
                        painterResource(R.drawable.ic_back_arrow),
                        contentDescription = strings.back,
                        tint = p.tp,
                        modifier = Modifier.size(24.dp)
                    )
                }
            } else {
                val hasPending = (controller?.pendingRequestsCount ?: 0) > 0
                val hasUnread = controller?.hasUnreadMessages == true
                Box {
                    IconButton(onClick = controller?.onOpenMenu ?: {}) {
                        Icon(
                            painterResource(R.drawable.ic_kinetic_menu),
                            contentDescription = strings.menu,
                            tint = p.tp,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    // Dot roșu pe hamburger când există cereri de prietenie primite
                    if (hasPending) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(top = 6.dp, end = 6.dp)
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(Ember)
                                .border(2.dp, p.bg, CircleShape)
                        )
                    }
                    // Dot verde pe hamburger când există mesaje necitite
                    if (hasUnread) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(top = if (hasPending) 18.dp else 6.dp, end = 6.dp)
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(RecoveryGreen)
                                .border(2.dp, p.bg, CircleShape)
                        )
                    }
                }
            }
        }
        // Acțiuni — dreapta (într-un Box, copiii stau implicit în TopStart;
        // fără align(...) acțiunile cădeau în stânga, peste butonul de back)
        Row(
            modifier = Modifier
                .fillMaxHeight()
                .align(Alignment.CenterEnd),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically
        ) {
            actions()
        }
    }
}

/**
 * Header standard al paginilor din sidemenu (model Calculator Metabolic):
 * back arrow în stânga, titlu KINETIC centrat, buton meniu în dreapta.
 */
@Composable
fun KineticPageAppBar(
    onBack: () -> Unit,
    onMenuClick: () -> Unit,
    modifier: Modifier = Modifier,
    extraActions: @Composable RowScope.() -> Unit = {}
) {
    val context = LocalContext.current
    val strings = LanguageManager.getStrings(context)
    val controller = LocalKineticHeader.current
    val isDark = controller?.isDark ?: isSystemInDarkTheme()
    val p = appPalette(isDark)
    KineticAppBar(
        onBack = onBack,
        // Fără `title` → KineticAppBar randează brand-ul „KINETIC" aliniat la stânga
        // (varianta else: CenterStart + padding 56 după săgeata de back).
        actions = {
            extraActions()
            IconButton(onClick = onMenuClick) {
                Icon(Icons.Default.Menu, contentDescription = strings.menu, tint = p.tp, modifier = Modifier.size(24.dp))
            }
        },
        modifier = modifier
    )
}

/**
 * Rând compact de acțiuni pentru paginile secundare (fără header-ul KINETIC).
 * Stă direct în conținutul paginii, deci defilează împreună cu ea.
 */
@Composable
fun InPageTopActions(
    onBack: (() -> Unit)? = null,
    onMenuClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    horizontalPadding: Dp = 16.dp,
    verticalPadding: Dp = 8.dp,
    extraActions: @Composable RowScope.() -> Unit = {}
) {
    val context = LocalContext.current
    val strings = LanguageManager.getStrings(context)
    val controller = LocalKineticHeader.current
    val isDark = controller?.isDark ?: isSystemInDarkTheme()
    val p = appPalette(isDark)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = horizontalPadding, vertical = verticalPadding),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (onBack != null) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(p.cr)
                    .border(1.dp, p.bd, RoundedCornerShape(14.dp))
                    .clickable(onClick = onBack),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painterResource(R.drawable.ic_back_arrow),
                    contentDescription = strings.back,
                    tint = p.ts,
                    modifier = Modifier.size(18.dp)
                )
            }
        } else {
            Spacer(Modifier.size(44.dp))
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            extraActions()
            if (onMenuClick != null) {
                val hasPending = (controller?.pendingRequestsCount ?: 0) > 0
                val hasUnread = controller?.hasUnreadMessages == true
                Box {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(p.cr)
                            .border(1.dp, p.bd, RoundedCornerShape(14.dp))
                            .clickable(onClick = onMenuClick),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painterResource(R.drawable.ic_kinetic_menu),
                            contentDescription = strings.menu,
                            tint = p.tp,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    if (hasPending) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(top = 5.dp, end = 5.dp)
                                .size(9.dp)
                                .clip(CircleShape)
                                .background(Ember)
                                .border(2.dp, p.bg, CircleShape)
                        )
                    }
                    if (hasUnread) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(top = if (hasPending) 16.dp else 5.dp, end = 5.dp)
                                .size(9.dp)
                                .clip(CircleShape)
                                .background(RecoveryGreen)
                                .border(2.dp, p.bg, CircleShape)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun GradientNextExerciseButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val p = appPalette(isSystemInDarkTheme())
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(p.ac)
            .clickable { onClick() }
            .padding(vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = text.uppercase(),
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp,
                color = Color.White
            )
            Icon(
                Icons.Filled.SkipNext,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}
