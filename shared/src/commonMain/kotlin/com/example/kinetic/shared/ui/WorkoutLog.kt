package com.example.kinetic.shared.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.kinetic.shared.AntrenamentEntity
import com.example.kinetic.shared.ExerciseEntry
import com.example.kinetic.shared.SetEntry

/**
 * F4.2: workout logging (group + exercise + sets editor) and history list.
 * Draft state lives here; the host persists via shared DAOs on save.
 */

data class SetDraft(var weightKg: String = "", var reps: String = "")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LogWorkoutScreen(
    groups: List<String>,
    onSave: (group: String, exerciseName: String, sets: List<SetEntry>) -> Unit,
    modifier: Modifier = Modifier,
) {
    var groupExpanded by remember { mutableStateOf(false) }
    var group by remember { mutableStateOf(groups.firstOrNull() ?: "") }
    var exerciseName by remember { mutableStateOf("") }
    var sets by remember { mutableStateOf(listOf(SetDraft(), SetDraft(), SetDraft())) }

    Column(
        modifier = modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Antrenament nou", style = MaterialTheme.typography.headlineMedium)

        ExposedDropdownMenuBox(expanded = groupExpanded, onExpandedChange = { groupExpanded = it }) {
            OutlinedTextField(
                value = group,
                onValueChange = {},
                readOnly = true,
                label = { Text("Grupă musculară") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = groupExpanded) },
                modifier = Modifier.menuAnchor().fillMaxWidth(),
            )
            ExposedDropdownMenu(expanded = groupExpanded, onDismissRequest = { groupExpanded = false }) {
                groups.forEach { g ->
                    DropdownMenuItem(
                        text = { Text(g) },
                        onClick = { group = g; groupExpanded = false },
                    )
                }
            }
        }

        OutlinedTextField(
            value = exerciseName,
            onValueChange = { exerciseName = it },
            label = { Text("Exercițiu") },
            modifier = Modifier.fillMaxWidth(),
        )

        sets.forEachIndexed { i, set ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text("#${i + 1}", modifier = Modifier.width(32.dp))
                OutlinedTextField(
                    value = set.weightKg,
                    onValueChange = { v -> sets = sets.toMutableList().also { it[i] = set.copy(weightKg = v.filter { c -> c.isDigit() || c == '.' }) } },
                    label = { Text("kg") },
                    modifier = Modifier.weight(1f),
                )
                OutlinedTextField(
                    value = set.reps,
                    onValueChange = { v -> sets = sets.toMutableList().also { it[i] = set.copy(reps = v.filter { c -> c.isDigit() }) } },
                    label = { Text("reps") },
                    modifier = Modifier.weight(1f),
                )
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = { sets = sets + SetDraft() }) { Text("+ Set") }
            Button(
                onClick = {
                    val valid = sets.mapNotNull { s ->
                        val w = s.weightKg.toDoubleOrNull()
                        val r = s.reps.toIntOrNull()
                        if (w != null && r != null && w > 0 && r > 0) SetEntry(w, r) else null
                    }
                    if (exerciseName.isNotBlank() && valid.isNotEmpty()) {
                        onSave(group, exerciseName.trim(), valid)
                        exerciseName = ""
                        sets = listOf(SetDraft(), SetDraft(), SetDraft())
                    }
                },
                enabled = exerciseName.isNotBlank(),
            ) { Text("Salvează") }
        }
    }
}

@Composable
fun WorkoutHistoryScreen(
    sessions: List<Pair<AntrenamentEntity, Int>>,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        item { Text("Istoric", style = MaterialTheme.typography.headlineMedium) }
        items(sessions, key = { it.first.id }) { (s, setCount) ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(s.grupaMusculara, style = MaterialTheme.typography.titleMedium)
                    Text("$setCount seturi · ${s.totalWeight.toInt()} kg")
                }
            }
        }
    }
}

fun List<ExerciseEntry>.toSetDrafts(): List<SetDraft> = flatMap { e ->
    e.seturi.map { SetDraft(it.greutateKg.toString(), it.repetari.toString()) }
}
