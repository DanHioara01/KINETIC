package com.example.kinetic.shared

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Update

/**
 * F2 batch A: exercise catalog + templates + workout plans.
 * Moved from app AppDatabase.kt. Same table names + columns.
 * `createdAt` / `sharedAt` / `updatedAt` have no defaults (no clock in
 * common code; callers pass timestamps explicitly).
 */

@Entity(
    tableName = "workout_plans",
    indices = [Index("userId"), Index("syncUuid")]
)
data class WorkoutPlanEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: String,
    val name: String,
    val description: String = "",
    val daysPerWeek: Int = 3,
    val createdAt: Long,
    val syncUuid: String = "",
    val updatedAt: Long
)

@Entity(
    tableName = "workout_plan_exercises",
    foreignKeys = [ForeignKey(
        entity = WorkoutPlanEntity::class,
        parentColumns = ["id"],
        childColumns = ["planId"],
        onDelete = ForeignKey.CASCADE
    )],
    indices = [Index(value = ["planId"]), Index("syncUuid")]
)
data class WorkoutPlanExerciseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val planId: Long,
    val exerciseName: String,
    val muscleGroup: String = "",
    val equipment: String = "",
    val setType: String = "working",
    val targetReps: Int = 10,
    val targetWeight: Double = 0.0,
    val sets: Int = 3,
    val orderIndex: Int = 0,
    val notes: String = "",
    val syncUuid: String = "",
    val updatedAt: Long
)

@Entity(
    tableName = "shared_plans",
    indices = [
        Index(value = ["toUserId", "sharedAt"]),
        Index(value = ["planId", "toUserId"])
    ]
)
data class SharedPlanEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val planId: Long,
    val planName: String,
    val fromUserId: String,
    val fromUserName: String,
    val toUserId: String,
    val status: String = "pending",
    val sharedAt: Long
)

@Entity(
    tableName = "exercises",
    indices = [
        Index("syncUuid"),
        Index("name"),
        Index("group"),
        Index("exerciseId")
    ]
)
data class ExerciseDefinitionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val group: String,
    val equipment: String = "",
    val exerciseId: String = "",
    val isDefault: Boolean = true,
    val isFavorite: Boolean = false,
    val usageCount: Int = 0,
    val syncUuid: String = "",
    val updatedAt: Long
)

@Entity(
    tableName = "templates",
    indices = [Index("userId"), Index("syncUuid")]
)
data class TemplateEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: String,
    val name: String,
    val syncUuid: String = "",
    val updatedAt: Long
)

@Entity(tableName = "template_exercises", foreignKeys = [ForeignKey(
    entity = TemplateEntity::class,
    parentColumns = ["id"],
    childColumns = ["templateId"],
    onDelete = ForeignKey.CASCADE
)], indices = [
    Index(value = ["templateId"]),
    Index("syncUuid"),
    Index("exerciseId")
])
data class TemplateExerciseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val templateId: Long,
    val exerciseName: String,
    val exerciseId: String = "",
    val group: String,
    val syncUuid: String = "",
    val updatedAt: Long
)

@Dao
interface ExerciseDefinitionDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(exercise: ExerciseDefinitionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(exercises: List<ExerciseDefinitionEntity>)

    @Query("SELECT * FROM exercises WHERE syncUuid = :uuid LIMIT 1")
    suspend fun getByUuid(uuid: String): ExerciseDefinitionEntity?

    @Query("SELECT * FROM exercises WHERE syncUuid = ''")
    suspend fun getUnsynced(): List<ExerciseDefinitionEntity>

    @Query("UPDATE exercises SET syncUuid = ''")
    suspend fun clearAllSyncUuids()

    @Query("SELECT * FROM exercises ORDER BY isFavorite DESC, usageCount DESC, `group`, name")
    suspend fun getAll(): List<ExerciseDefinitionEntity>

    @Query("SELECT * FROM exercises WHERE `group` = :groupName ORDER BY isFavorite DESC, usageCount DESC, name")
    suspend fun getByGroup(groupName: String): List<ExerciseDefinitionEntity>

    @Query("SELECT COUNT(*) FROM exercises")
    suspend fun count(): Int

    @Query("UPDATE exercises SET usageCount = usageCount + 1 WHERE name = :name")
    suspend fun incrementUsage(name: String)

    @Query("UPDATE exercises SET isFavorite = :isFavorite WHERE name = :name")
    suspend fun setFavorite(name: String, isFavorite: Boolean)

    @Query("SELECT * FROM exercises WHERE name = :name LIMIT 1")
    suspend fun getByName(name: String): ExerciseDefinitionEntity?

    @Query("SELECT * FROM exercises WHERE exerciseId = ''")
    suspend fun getWithoutExerciseId(): List<ExerciseDefinitionEntity>

    @Query("UPDATE exercises SET exerciseId = :exerciseId WHERE id = :id")
    suspend fun updateExerciseId(id: Long, exerciseId: String)
}

@Dao
interface TemplateDao {
    @Insert
    suspend fun insert(template: TemplateEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertByUuid(template: TemplateEntity)

    @Query("SELECT * FROM templates WHERE userId = :userId")
    suspend fun getAllForUser(userId: String): List<TemplateEntity>

    @Query("SELECT * FROM templates WHERE syncUuid = :uuid LIMIT 1")
    suspend fun getByUuid(uuid: String): TemplateEntity?

    @Query("SELECT * FROM templates WHERE syncUuid = ''")
    suspend fun getUnsynced(): List<TemplateEntity>

    @Query("UPDATE templates SET syncUuid = ''")
    suspend fun clearAllSyncUuids()

    @Delete
    suspend fun delete(template: TemplateEntity)
}

@Dao
interface TemplateExerciseDao {
    @Insert
    suspend fun insert(exercise: TemplateExerciseEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertByUuid(exercise: TemplateExerciseEntity)

    @Query("SELECT * FROM template_exercises WHERE templateId = :templateId")
    suspend fun getForTemplate(templateId: Long): List<TemplateExerciseEntity>

    @Query("SELECT * FROM template_exercises WHERE syncUuid = :uuid LIMIT 1")
    suspend fun getByUuid(uuid: String): TemplateExerciseEntity?

    @Query("SELECT * FROM template_exercises WHERE syncUuid = ''")
    suspend fun getUnsynced(): List<TemplateExerciseEntity>

    @Query("UPDATE template_exercises SET syncUuid = ''")
    suspend fun clearAllSyncUuids()

    @Query("SELECT * FROM template_exercises WHERE exerciseId = ''")
    suspend fun getWithoutExerciseId(): List<TemplateExerciseEntity>

    @Query("UPDATE template_exercises SET exerciseId = :exerciseId WHERE id = :id")
    suspend fun updateExerciseId(id: Long, exerciseId: String)
}

@Dao
interface WorkoutPlanDao {
    @Insert
    suspend fun insert(plan: WorkoutPlanEntity): Long

    @Update
    suspend fun update(plan: WorkoutPlanEntity)

    @Delete
    suspend fun delete(plan: WorkoutPlanEntity)

    @Query("SELECT * FROM workout_plans WHERE userId = :userId ORDER BY createdAt DESC")
    suspend fun getAllForUser(userId: String): List<WorkoutPlanEntity>

    @Query("SELECT * FROM workout_plans WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): WorkoutPlanEntity?

    @Query("DELETE FROM workout_plans WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Dao
interface WorkoutPlanExerciseDao {
    @Insert
    suspend fun insert(exercise: WorkoutPlanExerciseEntity): Long

    @Insert
    suspend fun insertAll(exercises: List<WorkoutPlanExerciseEntity>)

    @Update
    suspend fun update(exercise: WorkoutPlanExerciseEntity)

    @Delete
    suspend fun delete(exercise: WorkoutPlanExerciseEntity)

    @Query("SELECT * FROM workout_plan_exercises WHERE planId = :planId ORDER BY orderIndex")
    suspend fun getForPlan(planId: Long): List<WorkoutPlanExerciseEntity>

    @Query("DELETE FROM workout_plan_exercises WHERE planId = :planId")
    suspend fun deleteAllForPlan(planId: Long)
}

@Dao
interface SharedPlanDao {
    @Insert
    suspend fun insert(shared: SharedPlanEntity): Long

    @Query("SELECT * FROM shared_plans WHERE toUserId = :userId ORDER BY sharedAt DESC")
    suspend fun getReceived(userId: String): List<SharedPlanEntity>

    @Query("SELECT * FROM shared_plans WHERE planId = :planId AND toUserId = :userId LIMIT 1")
    suspend fun getForPlanAndUser(planId: Long, userId: String): SharedPlanEntity?

    @Query("UPDATE shared_plans SET status = :status WHERE id = :id")
    suspend fun updateStatus(id: Long, status: String)

    @Delete
    suspend fun delete(shared: SharedPlanEntity)
}
