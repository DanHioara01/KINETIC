package com.example.kinetic

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kinetic.ui.components.InPageTopActions
import com.example.kinetic.ui.components.KineticPageAppBar
import com.example.kinetic.ui.components.pressable
import com.example.kinetic.ui.theme.*

/**
 * Strength Lab: tool unic care combina 1RM Calculator + Plate Calculator.
 * Tap pe eroul 1RM sau pe o zona de intensitate trimite greutatea
 * in tab-ul Discuri si comuta automat pe el.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StrengthToolsScreen(
    isDark: Boolean,
    strings: Strings,
    plateLocked: Boolean,
    oneRmLocked: Boolean,
    onUnlock: () -> Unit,
    onBack: () -> Unit,
    onMenuClick: () -> Unit = {}
) {
    val p = appPalette(isDark)
    // Tab implicit: primul deblocat (1RM, altfel Discuri).
    var tab by remember(oneRmLocked, plateLocked) {
        mutableIntStateOf(if (oneRmLocked && !plateLocked) 1 else 0)
    }
    var plateTargetKg by remember { mutableStateOf<Double?>(null) }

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
                strings.strengthTools.ifBlank { "Strength Lab" },
                color = p.tp,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            Spacer(Modifier.height(10.dp))
            // Selector taburi (stilul Journal/Recipes/Metabolic).
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(p.cr)
                    .padding(4.dp)
            ) {
                val tabs = listOf(
                    0 to strings.oneRmCalculator.ifBlank { "1RM Calculator" },
                    1 to strings.plateCalculatorTitle.ifBlank { "Plate Calculator" }
                )
                tabs.forEach { (idx, label) ->
                    val sel = tab == idx
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (sel) p.ac else Color.Transparent)
                            .pressable { tab = idx }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            label,
                            color = if (sel) Color.White else p.ts,
                            fontWeight = if (sel) FontWeight.Bold else FontWeight.Medium,
                            fontSize = 13.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            Box(modifier = Modifier.weight(1f)) {
                if (tab == 0) {
                    PremiumGate(
                        feature = PremiumFeature.ONE_RM_CALCULATOR,
                        hasAccess = !oneRmLocked,
                        strings = strings,
                        onUnlockClick = onUnlock
                    ) {
                        OneRMContent(
                            strings = strings,
                            isDark = isDark,
                            onUseWeight = { w ->
                                plateTargetKg = w
                                tab = 1
                            }
                        )
                    }
                } else {
                    PremiumGate(
                        feature = PremiumFeature.PLATE_CALCULATOR,
                        hasAccess = !plateLocked,
                        strings = strings,
                        onUnlockClick = onUnlock
                    ) {
                        PlateCalculatorContent(
                            strings = strings,
                            isDark = isDark,
                            plateTargetKg = plateTargetKg
                        )
                    }
                }
            }
        }
    }
}
