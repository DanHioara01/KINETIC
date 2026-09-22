package com.example.kinetic.shared

import androidx.room.ColumnInfo
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Update

/**
 * F2.3: core workout tables moved from app AppDatabase.kt.
 * Same table names + columns (schema byte-identical), so the app's
 * migrations keep working. KMP adaptations:
 * - `data` / `updatedAt` have no defaults (no clock in common code;
 *   callers pass timestamps explicitly, e.g. via expect/actual Clock).
 */

@Entity(tableName = "antrenamente")
data class AntrenamentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: String,
    val grupaMusculara: String,
    val data: Long,
    val notes: String = "",
    val totalWeight: Double = 0.0,
    val durationMs: Long = 0L,
    val syncUuid: String = "",
    val updatedAt: Long
)

@Entity(tableName = "exercitii", foreignKeys = [ForeignKey(
    entity = AntrenamentEntity::class,
    parentColumns = ["id"],
    childColumns = ["antrenamentId"],
    onDelete = ForeignKey.CASCADE
)], indices = [Index(value = ["antrenamentId"])])
data class ExercitiuEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val antrenamentId: Long,
    val numeExercitiu: String,
    val exerciseId: String = "",
    val setIndex: Int = 0,
    val greutateKg: Double = 0.0,
    val repetari: Int = 0,
    val setType: String = "working",
    val rpe: Int = 0,
    val notes: String = "",
    val syncUuid: String = "",
    val updatedAt: Long
)

data class ExerciseWithDate(
    @Embedded val exercise: ExercitiuEntity,
    @ColumnInfo(name = "antrenamentData") val antrenamentData: Long
)

data class MostFrequentExercise(
    val numeExercitiu: String,
    val cnt: Int
)

data class ExerciseSummary(
    val exerciseName: String,
    val bestWeight: Double,
    val bestReps: Int,
    val totalSessions: Int
)

data class SetCountResult(val antrenamentId: Long, val cnt: Int)

@Dao
interface AntrenamentDao {
    @Insert
    suspend fun insert(antrenament: AntrenamentEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertByUuid(antrenament: AntrenamentEntity)

    @Update
    suspend fun update(antrenament: AntrenamentEntity)

    @Delete
    suspend fun delete(antrenament: AntrenamentEntity)

    @Query("SELECT * FROM antrenamente WHERE userId = :userId ORDER BY data DESC")
    suspend fun getAllForUser(userId: String): List<AntrenamentEntity>

    @Query("SELECT * FROM antrenamente WHERE id = :id")
    suspend fun getById(id: Long): AntrenamentEntity?

    @Query("SELECT * FROM antrenamente WHERE syncUuid = :uuid LIMIT 1")
    suspend fun getByUuid(uuid: String): AntrenamentEntity?

    @Query("SELECT * FROM antrenamente WHERE syncUuid = ''")
    suspend fun getUnsynced(): List<AntrenamentEntity>

    @Query("UPDATE antrenamente SET syncUuid = ''")
    suspend fun clearAllSyncUuids()

    @Query("DELETE FROM antrenamente WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("SELECT SUM(totalWeight) FROM antrenamente WHERE userId = :userId AND data BETWEEN :startTime AND :endTime")
    suspend fun getTotalVolume(userId: String, startTime: Long, endTime: Long): Double?

    @Query("SELECT COUNT(*) FROM antrenamente WHERE userId = :userId")
    suspend fun countForUser(userId: String): Int

    @Query("SELECT COALESCE(SUM(totalWeight), 0) FROM antrenamente WHERE userId = :userId")
    suspend fun sumVolumeForUser(userId: String): Double

    @Query("SELECT * FROM antrenamente WHERE userId = :userId AND data BETWEEN :startTime AND :endTime ORDER BY data DESC")
    suspend fun getWorkoutsInPeriod(userId: String, startTime: Long, endTime: Long): List<AntrenamentEntity>
}

@Dao
interface ExercitiuDao {
    @Insert
    suspend fun insert(exercitiu: ExercitiuEntity)

    @Insert
    suspend fun insertAll(list: List<ExercitiuEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertByUuid(exercitiu: ExercitiuEntity)

    @Update
    suspend fun update(exercitiu: ExercitiuEntity)

    @Delete
    suspend fun delete(exercitiu: ExercitiuEntity)

    @Query("SELECT * FROM exercitii WHERE antrenamentId = :antrenamentId ORDER BY setIndex")
    suspend fun getForAntrenament(antrenamentId: Long): List<ExercitiuEntity>

    @Query("SELECT * FROM exercitii WHERE antrenamentId IN (:antrenamentIds) ORDER BY antrenamentId, setIndex")
    suspend fun getForAntrenaments(antrenamentIds: List<Long>): List<ExercitiuEntity>

    @Query("SELECT * FROM exercitii WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): ExercitiuEntity?

    @Query("SELECT * FROM exercitii WHERE syncUuid = :uuid LIMIT 1")
    suspend fun getByUuid(uuid: String): ExercitiuEntity?

    @Query("SELECT * FROM exercitii WHERE syncUuid = ''")
    suspend fun getUnsynced(): List<ExercitiuEntity>

    @Query("UPDATE exercitii SET syncUuid = ''")
    suspend fun clearAllSyncUuids()

    @Query("SELECT * FROM exercitii WHERE exerciseId = ''")
    suspend fun getWithoutExerciseId(): List<ExercitiuEntity>

    @Query("UPDATE exercitii SET exerciseId = :exerciseId WHERE id = :id")
    suspend fun updateExerciseId(id: Long, exerciseId: String)

    @Query("DELETE FROM exercitii WHERE antrenamentId = :antrenamentId")
    suspend fun deleteForAntrenament(antrenamentId: Long)

    @Query("""
        SELECT e.numeExercitiu, COUNT(*) as cnt
        FROM exercitii e
        INNER JOIN antrenamente a ON e.antrenamentId = a.id
        WHERE a.userId = :userId AND a.data BETWEEN :startTime AND :endTime
        GROUP BY e.numeExercitiu
        ORDER BY cnt DESC
        LIMIT 1
    """)
    suspend fun getMostFrequentExercise(userId: String, startTime: Long, endTime: Long): MostFrequentExercise?

    @Query("""
        SELECT e.* FROM exercitii e
        INNER JOIN antrenamente a ON e.antrenamentId = a.id
        WHERE a.userId = :userId AND (e.numeExercitiu = :exerciseName OR e.exerciseId = :exerciseId)
        ORDER BY a.data DESC
    """)
    suspend fun getHistoryForExercise(userId: String, exerciseName: String, exerciseId: String): List<ExercitiuEntity>

    @Query("""
        SELECT e.* FROM exercitii e
        INNER JOIN antrenamente a ON e.antrenamentId = a.id
        WHERE a.userId = :userId AND (e.numeExercitiu = :exerciseName OR e.exerciseId = :exerciseId)
        ORDER BY a.data DESC
    """)
    suspend fun getHistoryForExerciseSimple(userId: String, exerciseName: String, exerciseId: String): List<ExercitiuEntity>

    @Query("""
        SELECT e.*, a.data as antrenamentData FROM exercitii e
        INNER JOIN antrenamente a ON e.antrenamentId = a.id
        WHERE a.userId = :userId AND (e.numeExercitiu = :exerciseName OR e.exerciseId = :exerciseId)
        ORDER BY a.data DESC
    """)
    suspend fun getHistoryWithDates(userId: String, exerciseName: String, exerciseId: String): List<ExerciseWithDate>

    @Query("""
        SELECT e.* FROM exercitii e
        INNER JOIN antrenamente a ON e.antrenamentId = a.id
        WHERE a.userId = :userId AND e.numeExercitiu = :exerciseName
        AND DATE(a.data / 1000, 'unixepoch') = :todayKey
        ORDER BY a.data DESC
    """)
    suspend fun getHistoryForTodayExerciseSimple(userId: String, exerciseName: String, todayKey: String): List<ExercitiuEntity>

    @Query("""
        SELECT e.* FROM exercitii e
        INNER JOIN antrenamente a ON e.antrenamentId = a.id
        WHERE a.userId = :userId AND e.numeExercitiu = :exerciseName
        ORDER BY e.greutateKg DESC LIMIT 1
    """)
    suspend fun getBestSetForExercise(userId: String, exerciseName: String): ExercitiuEntity?

    @Query("""
        SELECT DISTINCT a.* FROM antrenamente a
        INNER JOIN exercitii e ON e.antrenamentId = a.id
        WHERE a.userId = :userId AND e.numeExercitiu = :exerciseName
        AND a.data BETWEEN :startTime AND :endTime
        ORDER BY a.data DESC
    """)
    suspend fun getWorkoutsWithExercise(userId: String, exerciseName: String, startTime: Long, endTime: Long): List<AntrenamentEntity>

    @Query("""
        SELECT DISTINCT e.numeExercitiu FROM exercitii e
        INNER JOIN antrenamente a ON e.antrenamentId = a.id
        WHERE a.userId = :userId AND a.data BETWEEN :startTime AND :endTime
        ORDER BY e.numeExercitiu
    """)
    suspend fun getDistinctExerciseNames(userId: String, startTime: Long, endTime: Long): List<String>

    @Query("""
        SELECT e.numeExercitiu, COUNT(*) as cnt
        FROM exercitii e
        INNER JOIN antrenamente a ON e.antrenamentId = a.id
        WHERE a.userId = :userId
        GROUP BY e.numeExercitiu
        ORDER BY cnt DESC
        LIMIT :limit
    """)
    suspend fun getMostFrequentExerciseNames(userId: String, limit: Int): List<MostFrequentExercise>

    @Query("SELECT COUNT(*) FROM exercitii WHERE antrenamentId = :antrenamentId")
    suspend fun getSetCountForWorkout(antrenamentId: Long): Int

    @Query("""
        SELECT e.numeExercitiu as exerciseName,
               MAX(e.greutateKg) as bestWeight,
               (SELECT e2.repetari FROM exercitii e2
                INNER JOIN antrenamente a2 ON e2.antrenamentId = a2.id
                WHERE a2.userId = :userId AND e2.numeExercitiu = e.numeExercitiu
                ORDER BY e2.greutateKg DESC LIMIT 1) as bestReps,
               COUNT(DISTINCT a.id) as totalSessions
        FROM exercitii e
        INNER JOIN antrenamente a ON e.antrenamentId = a.id
        WHERE a.userId = :userId AND e.numeExercitiu IN (:exerciseNames)
        GROUP BY e.numeExercitiu
    """)
    suspend fun getSummariesForExercises(userId: String, exerciseNames: List<String>): List<ExerciseSummary>

    @Query("""
        SELECT antrenamentId, COUNT(*) as cnt FROM exercitii
        WHERE antrenamentId IN (:workoutIds)
        GROUP BY antrenamentId
    """)
    suspend fun getSetCountsForWorkouts(workoutIds: List<Long>): List<SetCountResult>
}
