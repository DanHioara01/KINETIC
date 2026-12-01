package com.example.kinetic

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.MonitorWeight
import androidx.compose.material.icons.filled.Science
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kinetic.ui.components.InPageTopActions
import com.example.kinetic.ui.components.KineticPageAppBar
import com.example.kinetic.ui.components.pressable
import com.example.kinetic.ui.theme.*

/**
 * Instrumente: hub cu lista scurturilor catre ecranele utilitare
 * (Strength Lab, Obiectiv Greutate, Calculator Grasime corporala).
 * Inlocuieste cele 3 intrari separate din tile-urile drawer-ului:
 * un singur tap intoarce utilizatorul la lista, nu prin tot meniul.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ToolsScreen(
    isDark: Boolean,
    strings: Strings,
    onBack: () -> Unit,
    onMenuClick: () -> Unit = {},
    onOpenStrength: () -> Unit = {},
    onOpenWeightGoal: () -> Unit = {},
    onOpenBodyFat: () -> Unit = {}
) {
    val p = appPalette(isDark)

    Scaffold(
        containerColor = Color.Transparent
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            InPageTopActions(onBack = onBack, onMenuClick = onMenuClick)
            Spacer(Modifier.height(4.dp))
            Text(
                strings.tools.ifBlank { "Tools" },
                color = p.tp,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            Spacer(Modifier.height(12.dp))

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ToolHubRow(
                    icon = Icons.Default.Science,
                    label = strings.strengthTools.ifBlank { "Strength Lab" },
                    accent = p.ac,
                    accentSoft = p.acs,
                    cardBg = p.cr,
                    textPrimary = p.tp,
                    textSecondary = p.ts,
                    onClick = onOpenStrength
                )
                ToolHubRow(
                    icon = Icons.Default.Flag,
                    label = strings.weightGoal.ifBlank { "Weight Goal" },
                    accent = p.ac,
                    accentSoft = p.acs,
                    cardBg = p.cr,
                    textPrimary = p.tp,
                    textSecondary = p.ts,
                    onClick = onOpenWeightGoal
                )
                ToolHubRow(
                    icon = Icons.Default.MonitorWeight,
                    label = strings.bodyFatCalculator.ifBlank { "Body Fat Calculator" },
                    accent = p.ac,
                    accentSoft = p.acs,
                    cardBg = p.cr,
                    textPrimary = p.tp,
                    textSecondary = p.ts,
                    onClick = onOpenBodyFat
                )
            }
        }
    }
}

@Composable
private fun ToolHubRow(
    icon: ImageVector,
    label: String,
    accent: Color,
    accentSoft: Color,
    cardBg: Color,
    textPrimary: Color,
    textSecondary: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(cardBg)
            .pressable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(accentSoft),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(22.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                label,
                color = textPrimary,
                fontWeight = FontWeight.SemiBold,
                fontSize = 15.sp,
                maxLines = 1
            )
        }
        Icon(
            Icons.Default.ChevronRight,
            contentDescription = null,
            tint = textSecondary,
            modifier = Modifier.size(20.dp)
        )
    }
}
