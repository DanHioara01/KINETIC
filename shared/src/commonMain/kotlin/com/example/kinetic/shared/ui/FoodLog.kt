package com.example.kinetic.shared.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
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
import com.example.kinetic.shared.FoodEntity
import com.example.kinetic.shared.NutritionTargets

/**
 * F4.2: food journal with macro progress + quick add. Host supplies today's
 * entries + targets from shared NutritionMath; persists via shared DAOs.
 */

data class FoodDraft(
    val name: String,
    val mealType: String,
    val calories: Double,
    val proteinG: Double,
    val carbsG: Double,
    val fatG: Double,
)

@Composable
fun FoodScreen(
    entries: List<FoodEntity>,
    targets: NutritionTargets,
    onAdd: (FoodDraft) -> Unit,
    onDelete: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    var name by remember { mutableStateOf("") }
    var calories by remember { mutableStateOf("") }
    var protein by remember { mutableStateOf("") }

    val eaten = entries.sumOf { it.calories }
    val eatenProtein = entries.sumOf { it.proteinG }

    LazyColumn(
        modifier = modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        item { Text("Nutriție azi", style = MaterialTheme.typography.headlineMedium) }
        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("${eaten.toInt()} / ${targets.calories} kcal")
                    LinearProgressIndicator(
                        progress = { (eaten / targets.calories.coerceAtLeast(1)).toFloat().coerceIn(0f, 1f) },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Text("Proteine: ${eatenProtein.toInt()} / ${targets.proteinG.toInt()} g")
                    LinearProgressIndicator(
                        progress = { (eatenProtein / targets.proteinG.coerceAtLeast(1f)).toFloat().coerceIn(0f, 1f) },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Adaugă aliment", style = MaterialTheme.typography.titleMedium)
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Nume") }, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = calories, onValueChange = { calories = it.filter { c -> c.isDigit() } }, label = { Text("kcal") }, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = protein, onValueChange = { protein = it.filter { c -> c.isDigit() || c == '.' } }, label = { Text("prot g") }, modifier = Modifier.weight(1f))
                    }
                    Button(
                        onClick = {
                            if (name.isNotBlank()) {
                                onAdd(
                                    FoodDraft(
                                        name = name.trim(),
                                        mealType = "snack",
                                        calories = calories.toDoubleOrNull() ?: 0.0,
                                        proteinG = protein.toDoubleOrNull() ?: 0.0,
                                        carbsG = 0.0,
                                        fatG = 0.0,
                                    )
                                )
                                name = ""; calories = ""; protein = ""
                            }
                        },
                        enabled = name.isNotBlank(),
                    ) { Text("Adaugă") }
                }
            }
        }
        items(entries, key = { it.id }) { e ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(e.name, style = MaterialTheme.typography.titleSmall)
                        Text("${e.calories.toInt()} kcal · P${e.proteinG.toInt()} C${e.carbsG.toInt()} F${e.fatG.toInt()}")
                    }
                    androidx.compose.material3.TextButton(onClick = { onDelete(e.id) }) { Text("Șterge") }
                }
            }
        }
    }
}
