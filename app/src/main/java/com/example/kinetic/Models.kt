package com.example.kinetic

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * F1 batch 1: pure training models moved to :shared
 * (com.example.kinetic.shared.TrainingModels.kt). This file keeps
 * source-compatible aliases so app code compiles unchanged, plus the
 * Room entity (stays here until F2 Room KMP).
 */

typealias SetEntry = com.example.kinetic.shared.SetEntry
typealias SetTypes = com.example.kinetic.shared.SetTypes
typealias ExerciseEntry = com.example.kinetic.shared.ExerciseEntry
typealias TrainingSession = com.example.kinetic.shared.TrainingSession
typealias ExerciseStats = com.example.kinetic.shared.ExerciseStats
typealias VolumeSummary = com.example.kinetic.shared.VolumeSummary
typealias ProgresLunar = com.example.kinetic.shared.ProgresLunar
typealias DeloadAdjustedValues = com.example.kinetic.shared.DeloadAdjustedValues
typealias DeloadExerciseReduction = com.example.kinetic.shared.DeloadExerciseReduction
typealias DeloadTrigger = com.example.kinetic.shared.DeloadTrigger

/**
 * These stay here until F1 batch 2 moves DataProvider.kt (which owns
 * ExerciseDefinition) to shared.
 */
data class ExerciseListItem(
    val exercise: ExerciseDefinition,
    val isFavorite: Boolean = false,
    val isCustom: Boolean = false,
    val equipment: String = ""
)

data class TemplateExercise(
    val grupaMusculara: String,
    val exercise: ExerciseDefinition
)

data class WorkoutTemplate(
    val nume: String,
    val exercitii: List<TemplateExercise>
)

@Entity(tableName = "deload_weeks")
data class DeloadWeekEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: String = "",
    val startDate: Long = 0L,
    val endDate: Long = 0L,
    val reason: String = "",
    val reductionFactor: Double = 0.65,
    val completed: Boolean = false
)
