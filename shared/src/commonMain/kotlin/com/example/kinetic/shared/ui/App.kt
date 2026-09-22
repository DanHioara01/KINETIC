package com.example.kinetic.shared.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.example.kinetic.shared.AntrenamentEntity
import com.example.kinetic.shared.FoodEntity
import com.example.kinetic.shared.NutritionTargets
import com.example.kinetic.shared.SetEntry

/**
 * F4.2: shared app shell with bottom tabs. Hosts pass data + persistence
 * callbacks; Android hosts via ComposeView, iOS via ComposeUIViewController.
 */
@Composable
fun KineticApp(
    dashboard: DashboardState = DashboardState(),
    groups: List<String> = emptyList(),
    history: List<Pair<AntrenamentEntity, Int>> = emptyList(),
    foods: List<FoodEntity> = emptyList(),
    targets: NutritionTargets = NutritionTargets(0, 0f, 0f, 0f),
    volumes: List<VolumePoint> = emptyList(),
    groupShares: List<GroupShare> = emptyList(),
    prs: List<PrItem> = emptyList(),
    onSaveWorkout: (String, String, List<SetEntry>) -> Unit = { _, _, _ -> },
    onAddFood: (FoodDraft) -> Unit = {},
    onDeleteFood: (Long) -> Unit = {},
) {
    var tab by remember { mutableStateOf(KineticTab.Dashboard) }

    KineticTheme {
        Scaffold(
            bottomBar = {
                NavigationBar {
                    KineticTab.entries.forEach { t ->
                        NavigationBarItem(
                            selected = tab == t,
                            onClick = { tab = t },
                            icon = {
                                Text(
                                    when (t) {
                                        KineticTab.Dashboard -> "🏠"
                                        KineticTab.Log -> "🏋️"
                                        KineticTab.Food -> "🥗"
                                        KineticTab.Stats -> "📊"
                                    },
                                )
                            },
                            label = { Text(t.title) },
                        )
                    }
                }
            },
        ) { padding ->
            Surface(
                modifier = Modifier.padding(padding),
                color = MaterialTheme.colorScheme.background,
            ) {
                when (tab) {
                    KineticTab.Dashboard -> DashboardScreen(
                        userName = dashboard.userName,
                        streakDays = dashboard.streakDays,
                        weeklyVolumeKg = dashboard.weeklyVolumeKg,
                        weeklyWorkouts = dashboard.weeklyWorkouts,
                        onNavigate = {
                            tab = when (it) {
                                "log" -> KineticTab.Log
                                "food" -> KineticTab.Food
                                "stats" -> KineticTab.Stats
                                else -> KineticTab.Dashboard
                            }
                        },
                    )
                    KineticTab.Log -> LogWorkoutScreen(groups, onSaveWorkout)
                    KineticTab.Food -> FoodScreen(foods, targets, onAddFood, onDeleteFood)
                    KineticTab.Stats -> StatsScreen(volumes, groupShares, prs)
                }
            }
        }
    }
}

enum class KineticTab(val title: String) {
    Dashboard("Acasă"),
    Log("Log"),
    Food("Mese"),
    Stats("Stats"),
}

data class DashboardState(
    val userName: String = "Sportiv",
    val streakDays: Int = 0,
    val weeklyVolumeKg: Double = 0.0,
    val weeklyWorkouts: Int = 0,
)
