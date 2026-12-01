package com.example.kinetic.shared

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Entity
import androidx.room.Index
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Update

/**
 * F2 batch C: biometrics + weight goals + injury risks.
 * Moved from app AppDatabase.kt. Same table names + columns.
 * Timestamp defaults removed (no clock in common code).
 */

@Entity(
    tableName = "biometric_entries",
    indices = [Index(value = ["userId", "timestamp"]), Index("syncUuid")]
)
data class BiometricEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: String,
    val timestamp: Long,
    val weightKg: Double = 0.0,
    val bodyFatPercent: Double = 0.0,
    val waistCm: Double = 0.0,
    val hipsCm: Double = 0.0,
    val thighsCm: Double = 0.0,
    val chestCm: Double = 0.0,
    val armsCm: Double = 0.0,
    val notes: String = "",
    val syncUuid: String = "",
    val updatedAt: Long
)

@Entity(
    tableName = "weight_goals",
    indices = [Index(value = ["userId", "isActive"]), Index("syncUuid")]
)
data class WeightGoalEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: String,
    val targetWeightKg: Double = 0.0,
    val startWeightKg: Double = 0.0,
    val deadlineTimestamp: Long = 0L,
    val createdAt: Long,
    val isActive: Boolean = true,
    val syncUuid: String = "",
    val updatedAt: Long
)

@Entity(
    tableName = "injury_risks",
    indices = [
        Index(value = ["userId", "muscleGroup"]),
        Index(value = ["userId", "assessedAt"]),
        Index("syncUuid")
    ]
)
data class InjuryRiskEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: String,
    val muscleGroup: String = "",
    val riskLevel: Double = 0.0,
    val reason: String = "",
    val assessedAt: Long,
    val syncUuid: String = "",
    val updatedAt: Long
)

@Dao
interface BiometricDao {
    @Insert
    suspend fun insert(entry: BiometricEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertByUuid(entry: BiometricEntity)

    @Update
    suspend fun update(entry: BiometricEntity)

    @Delete
    suspend fun delete(entry: BiometricEntity)

    @Query("DELETE FROM biometric_entries WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("SELECT * FROM biometric_entries WHERE syncUuid = :uuid LIMIT 1")
    suspend fun getByUuid(uuid: String): BiometricEntity?

    @Query("SELECT * FROM biometric_entries WHERE syncUuid = ''")
    suspend fun getUnsynced(): List<BiometricEntity>

    @Query("UPDATE biometric_entries SET syncUuid = ''")
    suspend fun clearAllSyncUuids()

    @Query("SELECT * FROM biometric_entries WHERE userId = :userId ORDER BY timestamp DESC")
    suspend fun getAllForUser(userId: String): List<BiometricEntity>

    @Query("SELECT * FROM biometric_entries WHERE userId = :userId ORDER BY timestamp DESC LIMIT 1")
    suspend fun getLatest(userId: String): BiometricEntity?

    @Query("SELECT * FROM biometric_entries WHERE userId = :userId ORDER BY timestamp DESC LIMIT :limit")
    suspend fun getRecent(userId: String, limit: Int): List<BiometricEntity>
}

@Dao
interface WeightGoalDao {
    @Insert
    suspend fun insert(goal: WeightGoalEntity): Long

    @Update
    suspend fun update(goal: WeightGoalEntity)

    @Delete
    suspend fun delete(goal: WeightGoalEntity)

    @Query("DELETE FROM weight_goals WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("SELECT * FROM weight_goals WHERE userId = :userId AND isActive = 1 ORDER BY createdAt DESC LIMIT 1")
    suspend fun getActiveGoal(userId: String): WeightGoalEntity?

    @Query("SELECT * FROM weight_goals WHERE userId = :userId ORDER BY createdAt DESC")
    suspend fun getAllForUser(userId: String): List<WeightGoalEntity>

    @Query("UPDATE weight_goals SET isActive = 0 WHERE userId = :userId")
    suspend fun deactivateAll(userId: String)
}

@Dao
interface InjuryRiskDao {
    @Insert
    suspend fun insert(risk: InjuryRiskEntity): Long

    @Update
    suspend fun update(risk: InjuryRiskEntity)

    @Delete
    suspend fun delete(risk: InjuryRiskEntity)

    @Query("SELECT * FROM injury_risks WHERE userId = :userId ORDER BY assessedAt DESC")
    suspend fun getAllForUser(userId: String): List<InjuryRiskEntity>

    @Query("SELECT * FROM injury_risks WHERE userId = :userId AND muscleGroup = :group ORDER BY assessedAt DESC LIMIT 1")
    suspend fun getForGroup(userId: String, group: String): InjuryRiskEntity?
}
