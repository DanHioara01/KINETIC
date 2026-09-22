package com.example.kinetic.shared.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/**
 * F4.2: dashboard with streak + weekly stats. Host supplies data from
 * shared DAOs (app Room today, KineticDatabase after cutover); navigation
 * is a plain callback so Android/iOS hosts wire their own graphs.
 */
@Composable
fun DashboardScreen(
    userName: String,
    streakDays: Int,
    weeklyVolumeKg: Double,
    weeklyWorkouts: Int,
    onNavigate: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = "Salut, $userName",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary,
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            StatCard("🔥 Serie", "$streakDays zile", Modifier.weight(1f))
            StatCard("🏋️ Volum/săpt", "${weeklyVolumeKg.toInt()} kg", Modifier.weight(1f))
            StatCard("📅 Ședințe", "$weeklyWorkouts", Modifier.weight(1f))
        }
        QuickRow("Antrenament", "Loghează o sesiune") { onNavigate("log") }
        QuickRow("Nutriție", "Jurnal mese + macrouri") { onNavigate("food") }
        QuickRow("Statistici", "Volum + recorduri") { onNavigate("stats") }
    }
}

@Composable
private fun StatCard(label: String, value: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(text = label, style = MaterialTheme.typography.labelMedium)
            Text(text = value, style = MaterialTheme.typography.titleLarge)
        }
    }
}

@Composable
private fun QuickRow(title: String, subtitle: String, onClick: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth().clickable(onClick = onClick)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = title, style = MaterialTheme.typography.titleMedium)
            Text(text = subtitle, style = MaterialTheme.typography.bodyMedium)
        }
    }
}
