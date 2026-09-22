package com.example.kinetic.shared.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/**
 * F4.2: volume trend (bar list), muscle distribution, PR list.
 * Host supplies aggregates computed from shared DAOs.
 */

data class VolumePoint(val label: String, val volumeKg: Double)
data class GroupShare(val group: String, val volumeKg: Double)
data class PrItem(val exerciseName: String, val weightKg: Double, val reps: Int)

@Composable
fun StatsScreen(
    volumes: List<VolumePoint>,
    groups: List<GroupShare>,
    prs: List<PrItem>,
    modifier: Modifier = Modifier,
) {
    val maxVol = (volumes.maxOfOrNull { it.volumeKg } ?: 1.0).coerceAtLeast(1.0)
    val maxGroup = (groups.maxOfOrNull { it.volumeKg } ?: 1.0).coerceAtLeast(1.0)

    LazyColumn(
        modifier = modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        item { Text("Statistici", style = MaterialTheme.typography.headlineMedium) }
        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Volum zilnic (kg)", style = MaterialTheme.typography.titleMedium)
                    volumes.takeLast(14).forEach { v ->
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(v.label, modifier = Modifier.weight(0.35f), style = MaterialTheme.typography.labelSmall)
                            LinearProgressIndicator(
                                progress = { (v.volumeKg / maxVol).toFloat().coerceIn(0f, 1f) },
                                modifier = Modifier.weight(1f).height(10.dp),
                            )
                        }
                    }
                }
            }
        }
        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Grupe musculare", style = MaterialTheme.typography.titleMedium)
                    groups.forEach { g ->
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(g.group, modifier = Modifier.weight(0.35f), style = MaterialTheme.typography.labelSmall)
                            LinearProgressIndicator(
                                progress = { (g.volumeKg / maxGroup).toFloat().coerceIn(0f, 1f) },
                                modifier = Modifier.weight(1f).height(10.dp),
                            )
                        }
                    }
                }
            }
        }
        item { Text("Recorduri personale", style = MaterialTheme.typography.titleMedium) }
        items(prs) { pr ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(pr.exerciseName)
                    Text("🏆 ${pr.weightKg} kg × ${pr.reps}")
                }
            }
        }
    }
}
