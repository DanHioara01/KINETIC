package com.example.kinetic.shared

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Index
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query

/**
 * F2 batch B: personal records + muscle recovery + exercise metadata.
 * Moved from app AppDatabase.kt. Same table names + columns.
 * Timestamp defaults removed (no clock in common code).
 */

@Entity(
    tableName = "personal_records",
    indices = [
        Index(value = ["userId", "exerciseName"]),
        Index(value = ["userId", "date"]),
        Index("syncUuid"),
        Index("exerciseId")
    ]
)
data class PersonalRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: String,
    val exerciseName: String,
    val exerciseId: String = "",
    val weight: Double,
    val reps: Int,
    val volume: Double = 0.0,
    val date: Long,
    val syncUuid: String = "",
    val updatedAt: Long
)

@Entity(
    tableName = "muscle_recovery",
    primaryKeys = ["grupaMusculara", "userId"],
    indices = [Index("userId"), Index("syncUuid")]
)
data class MuscleRecoveryEntity(
    val grupaMusculara: String,
    val userId: String,
    val level: Double = 0.0,
    val lastUpdated: Long,
    val syncUuid: String = "",
    val updatedAt: Long
)

@Entity(
    tableName = "exercise_metadata",
    primaryKeys = ["exerciseName", "userId"],
    indices = [
        Index(value = ["userId", "grupaMusculara"]),
        Index(value = ["userId", "isFavorite"]),
        Index("syncUuid"),
        Index("exerciseId")
    ]
)
data class ExerciseMetadataEntity(
    val exerciseName: String,
    val userId: String,
    val exerciseId: String = "",
    val grupaMusculara: String,
    val isFavorite: Boolean = false,
    val isCustom: Boolean = false,
    val syncUuid: String = "",
    val updatedAt: Long
)

@Dao
interface PersonalRecordDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(pr: PersonalRecordEntity)

    @Query("SELECT * FROM personal_records WHERE syncUuid = :uuid LIMIT 1")
    suspend fun getByUuid(uuid: String): PersonalRecordEntity?

    @Query("SELECT * FROM personal_records WHERE syncUuid = ''")
    suspend fun getUnsynced(): List<PersonalRecordEntity>

    @Query("UPDATE personal_records SET syncUuid = ''")
    suspend fun clearAllSyncUuids()

    @Query("SELECT * FROM personal_records WHERE userId = :userId AND exerciseName = :exerciseName ORDER BY weight DESC LIMIT 1")
    suspend fun getBest(userId: String, exerciseName: String): PersonalRecordEntity?

    @Query("DELETE FROM personal_records WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("SELECT * FROM personal_records WHERE userId = :userId ORDER BY date DESC")
    suspend fun getAllForUser(userId: String): List<PersonalRecordEntity>

    @Query("SELECT * FROM personal_records WHERE userId = :userId ORDER BY weight DESC")
    suspend fun getAllSortedByWeight(userId: String): List<PersonalRecordEntity>

    @Query("SELECT * FROM personal_records WHERE exerciseId = ''")
    suspend fun getWithoutExerciseId(): List<PersonalRecordEntity>

    @Query("UPDATE personal_records SET exerciseId = :exerciseId WHERE id = :id")
    suspend fun updateExerciseId(id: Long, exerciseId: String)
}

@Dao
interface MuscleRecoveryDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(recovery: MuscleRecoveryEntity)

    @Query("SELECT * FROM muscle_recovery WHERE syncUuid = :uuid LIMIT 1")
    suspend fun getByUuid(uuid: String): MuscleRecoveryEntity?

    @Query("SELECT * FROM muscle_recovery WHERE syncUuid = ''")
    suspend fun getUnsynced(): List<MuscleRecoveryEntity>

    @Query("UPDATE muscle_recovery SET syncUuid = ''")
    suspend fun clearAllSyncUuids()

    @Query("SELECT * FROM muscle_recovery WHERE grupaMusculara = :grupa AND userId = :userId")
    suspend fun getByGroup(userId: String, grupa: String): MuscleRecoveryEntity?

    @Query("SELECT * FROM muscle_recovery WHERE userId = :userId")
    suspend fun getAll(userId: String): List<MuscleRecoveryEntity>
}

@Dao
interface ExerciseMetadataDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(metadata: ExerciseMetadataEntity)

    @Query("SELECT * FROM exercise_metadata WHERE syncUuid = :uuid LIMIT 1")
    suspend fun getByUuid(uuid: String): ExerciseMetadataEntity?

    @Query("SELECT * FROM exercise_metadata WHERE syncUuid = ''")
    suspend fun getUnsynced(): List<ExerciseMetadataEntity>

    @Query("UPDATE exercise_metadata SET syncUuid = ''")
    suspend fun clearAllSyncUuids()

    @Query("SELECT * FROM exercise_metadata WHERE exerciseName = :name AND userId = :userId LIMIT 1")
    suspend fun getByName(userId: String, name: String): ExerciseMetadataEntity?

    @Query("SELECT * FROM exercise_metadata WHERE grupaMusculara = :grupa AND userId = :userId")
    suspend fun getByGroup(userId: String, grupa: String): List<ExerciseMetadataEntity>

    @Query("SELECT * FROM exercise_metadata WHERE userId = :userId")
    suspend fun getAll(userId: String): List<ExerciseMetadataEntity>

    @Query("SELECT * FROM exercise_metadata WHERE userId = :userId AND isFavorite = 1 ORDER BY grupaMusculara, exerciseName")
    suspend fun getFavorites(userId: String): List<ExerciseMetadataEntity>

    @Query("UPDATE exercise_metadata SET isFavorite = :isFavorite WHERE exerciseName = :name AND userId = :userId")
    suspend fun setFavorite(userId: String, name: String, isFavorite: Boolean)

    @Query("SELECT * FROM exercise_metadata WHERE exerciseId = ''")
    suspend fun getWithoutExerciseId(): List<ExerciseMetadataEntity>

    @Query("UPDATE exercise_metadata SET exerciseId = :exerciseId WHERE exerciseName = :name AND userId = :userId")
    suspend fun updateExerciseId(name: String, userId: String, exerciseId: String)
}
