package com.example.kinetic

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.kinetic.ui.theme.*

fun getRecoveryPillColor(level: Double): Color {
    return when {
        level < 0.3 -> RecoveryGreen
        level < 0.6 -> RecoveryOrange
        else -> Volcanico
    }
}

fun getRecoveryBodyAlpha(level: Double): Float {
    return when {
        level < 0.05 -> 0.0f
        level < 0.3 -> 0.55f
        level < 0.6 -> 0.65f
        else -> 0.75f
    }
}

fun getRecoveryBodyColor(level: Double): Color {
    return when {
        level < 0.3 -> RecoveryGreen
        level < 0.6 -> RecoveryOrange
        else -> Volcanico
    }
}

private const val SVG_VIEWPORT_W = 68.587668f
private const val SVG_VIEWPORT_H = 92.604164f

data class OverlayBox(val left: Float, val top: Float, val right: Float, val bottom: Float)

data class MuscleGroupRegion(
    val group: String,
    val overlayRes: Int,
    val hitBoxes: List<OverlayBox>,
    val pillFractionX: Float,
    val pillFractionY: Float
)

private val muscleGroupRegions = listOf(
    MuscleGroupRegion(
        group = "Gat & Trapezi",
        overlayRes = R.drawable.overlay_gat_trapezi,
        hitBoxes = listOf(
            OverlayBox(0.15f, 0.00f, 0.30f, 0.16f),
            OverlayBox(0.68f, 0.00f, 0.90f, 0.17f)
        ),
        pillFractionX = 0.50f, pillFractionY = 0.08f
    ),
    MuscleGroupRegion(
        group = "Umeri",
        overlayRes = R.drawable.overlay_umeri,
        hitBoxes = listOf(
            OverlayBox(0.05f, 0.14f, 0.41f, 0.26f),
            OverlayBox(0.64f, 0.13f, 0.90f, 0.26f)
        ),
        pillFractionX = 0.50f, pillFractionY = 0.18f
    ),
    MuscleGroupRegion(
        group = "Piept",
        overlayRes = R.drawable.overlay_piept,
        hitBoxes = listOf(
            OverlayBox(0.10f, 0.18f, 0.38f, 0.30f)
        ),
        pillFractionX = 0.24f, pillFractionY = 0.24f
    ),
    MuscleGroupRegion(
        group = "Biceps",
        overlayRes = R.drawable.overlay_biceps,
        hitBoxes = listOf(
            OverlayBox(0.03f, 0.28f, 0.41f, 0.40f)
        ),
        pillFractionX = 0.22f, pillFractionY = 0.34f
    ),
    MuscleGroupRegion(
        group = "Triceps",
        overlayRes = R.drawable.overlay_triceps,
        hitBoxes = listOf(
            OverlayBox(0.58f, 0.28f, 0.96f, 0.48f)
        ),
        pillFractionX = 0.78f, pillFractionY = 0.38f
    ),
    MuscleGroupRegion(
        group = "Antebrate",
        overlayRes = R.drawable.overlay_antebrate,
        hitBoxes = listOf(
            OverlayBox(0.02f, 0.40f, 0.42f, 0.52f)
        ),
        pillFractionX = 0.22f, pillFractionY = 0.46f
    ),
    MuscleGroupRegion(
        group = "Abdomen",
        overlayRes = R.drawable.overlay_abdomen,
        hitBoxes = listOf(
            OverlayBox(0.16f, 0.26f, 0.34f, 0.55f),
            OverlayBox(0.64f, 0.38f, 0.90f, 0.48f)
        ),
        pillFractionX = 0.25f, pillFractionY = 0.40f
    ),
    MuscleGroupRegion(
        group = "Picioare",
        overlayRes = R.drawable.overlay_picioare,
        hitBoxes = listOf(
            OverlayBox(0.11f, 0.42f, 0.37f, 0.64f),
            OverlayBox(0.64f, 0.42f, 0.91f, 0.64f)
        ),
        pillFractionX = 0.25f, pillFractionY = 0.54f
    ),
    MuscleGroupRegion(
        group = "Fese",
        overlayRes = R.drawable.overlay_fese,
        hitBoxes = listOf(
            OverlayBox(0.60f, 0.38f, 0.94f, 0.48f)
        ),
        pillFractionX = 0.78f, pillFractionY = 0.43f
    ),
    MuscleGroupRegion(
        group = "Spate",
        overlayRes = R.drawable.overlay_spate,
        hitBoxes = listOf(
            OverlayBox(0.60f, 0.14f, 0.96f, 0.40f)
        ),
        pillFractionX = 0.78f, pillFractionY = 0.26f
    ),
    MuscleGroupRegion(
        group = "Gambe",
        overlayRes = R.drawable.overlay_gambe,
        hitBoxes = listOf(
            OverlayBox(0.14f, 0.64f, 0.34f, 1.00f),
            OverlayBox(0.64f, 0.64f, 0.92f, 1.00f)
        ),
        pillFractionX = 0.25f, pillFractionY = 0.84f
    )
)

@Composable
fun BodyAnatomyMapSimple(
    recoveryMap: Map<String, Double>,
    onGroupClick: (String) -> Unit = {},
    modifier: Modifier = Modifier,
    isDark: Boolean = false,
    strings: Strings = LanguageManager.getStrings(LocalContext.current)
) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .aspectRatio(SVG_VIEWPORT_W / SVG_VIEWPORT_H),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(R.drawable.body_anatomy),
                contentDescription = strings.bodyAnatomy,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.FillBounds,
                // Dark: silueta albă (#2A2A2A -> White); light: neschimbat.
                colorFilter = if (isDark) ColorFilter.tint(Color.White) else null
            )

            muscleGroupRegions.forEach { region ->
                val level = recoveryMap[region.group] ?: 0.0
                val alpha = getRecoveryBodyAlpha(level)
                val color = getRecoveryBodyColor(level)

                Image(
                    painter = painterResource(region.overlayRes),
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.FillBounds,
                    colorFilter = if (alpha > 0f) ColorFilter.tint(color.copy(alpha = alpha)) else ColorFilter.tint(Color.Transparent)
                )
            }
        }
    }
}

// ---------- Mod „tinte ale zilei": evidentiaza doar grupele de antrenat ----------
// Regiunile din muscleGroupRegions sunt cheiate in romana („Piept", „Umeri", ...),
// iar TodayWorkout.muscleGroups vine cu chei englezesti („chest", „shoulders", ...).
// „arms" acopera biceps + triceps, „legs" acopera cvadriceps + ischioamblandzi
// (ambele traiesc sub „Picioare"), exact ca in pplSplit.
private val targetRegionAliases = mapOf(
    "chest" to listOf("Piept"),
    "piept" to listOf("Piept"),
    "back" to listOf("Spate"),
    "spate" to listOf("Spate"),
    "shoulders" to listOf("Umeri"),
    "umeri" to listOf("Umeri"),
    "biceps" to listOf("Biceps"),
    "triceps" to listOf("Triceps"),
    "forearms" to listOf("Antebrate"),
    "antebrate" to listOf("Antebrate"),
    "abs" to listOf("Abdomen"),
    "core" to listOf("Abdomen"),
    "abdomen" to listOf("Abdomen"),
    "legs" to listOf("Picioare"),
    "quads" to listOf("Picioare"),
    "thighs" to listOf("Picioare"),
    "coapse" to listOf("Picioare"),
    "hamstrings" to listOf("Picioare"),
    "picioare" to listOf("Picioare"),
    "glutes" to listOf("Fese"),
    "fese" to listOf("Fese"),
    "fesieri" to listOf("Fese"),
    "calves" to listOf("Gambe"),
    "gambe" to listOf("Gambe"),
    "arms" to listOf("Biceps", "Triceps"),
    "brațe" to listOf("Biceps", "Triceps"),
    "brate" to listOf("Biceps", "Triceps"),
    "traps" to listOf("Gat & Trapezi"),
    "trapezi" to listOf("Gat & Trapezi"),
    "gat" to listOf("Gat & Trapezi"),
    "gat & trapezi" to listOf("Gat & Trapezi"),
    "neck & traps" to listOf("Gat & Trapezi")
)

/**
 * Anatomie pentru „tintele zilei": evidentiaza doar grupele din [highlights]
 * (chei EN sau RO), fiecare cu culoarea proprie — restul siluetei ramane neutru.
 * Layout identic cu BodyAnatomyMapSimple, deci aceeasi pereche fata + spate.
 */
@Composable
fun BodyAnatomyTargets(
    highlights: Map<String, Color>,
    modifier: Modifier = Modifier,
    contentDescription: String = "body anatomy",
    isDark: Boolean = false
) {
    val colorByRegion = remember(highlights) {
        buildMap {
            highlights.forEach { (group, color) ->
                targetRegionAliases[group.trim().lowercase()]?.forEach { region -> put(region, color) }
            }
        }
    }
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .aspectRatio(SVG_VIEWPORT_W / SVG_VIEWPORT_H),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(R.drawable.body_anatomy),
                contentDescription = contentDescription,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.FillBounds,
                // Dark: silueta albă; light: neschimbat (varianta default).
                colorFilter = if (isDark) ColorFilter.tint(Color.White) else null
            )
            muscleGroupRegions.forEach { region ->
                val color = colorByRegion[region.group]
                Image(
                    painter = painterResource(region.overlayRes),
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.FillBounds,
                    colorFilter = if (color != null) ColorFilter.tint(color.copy(alpha = 0.85f)) else ColorFilter.tint(Color.Transparent)
                )
            }
        }
    }
}
