package com.example.kinetic

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.kinetic.ui.theme.*
import com.example.kinetic.ui.components.InPageTopActions

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AboutScreen(
    isDark: Boolean,
    strings: Strings,
    onBack: () -> Unit
) {
    val p = appPalette(isDark)
    Scaffold { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            InPageTopActions(onBack = onBack, horizontalPadding = 0.dp)
            Text("KINETIC", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Text("Jurnal de antrenamente, progres și comunitate.", style = MaterialTheme.typography.bodyLarge)
            Card {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Misiune", fontWeight = FontWeight.SemiBold)
                    Text("Să facem urmărirea progresului simplă, precisă și privată.")
                    Text("Tehnologie", fontWeight = FontWeight.SemiBold)
                    Text("Kotlin Multiplatform, Compose, backend Node/Postgres.")
                    Text("Valori", fontWeight = FontWeight.SemiBold)
                    Text("Claritate, performanță, respect pentru date (export/ștergere cont).")
                }
            }
        }
    }
}