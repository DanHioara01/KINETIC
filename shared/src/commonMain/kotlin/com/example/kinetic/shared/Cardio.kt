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
 * F2 batch E: cardio routes + rest days + AI chat history.
 * Moved from app AppDatabase.kt. Same table names + columns.
 * Timestamp defaults removed (no clock in common code).
 */

@Entity(
    tableName = "cardio_routes",
    indices = [Index(value = ["userId", "startTime"]), Index("syncUuid")]
)
data class CardioRouteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: String,
    val name: String,
    val routePoints: String = "",
    val distanceKm: Double = 0.0,
    val durationMs: Long = 0,
    val avgSpeedKmh: Double = 0.0,
    val avgPaceMinKm: Double = 0.0,
    val caloriesBurned: Double = 0.0,
    val startTime: Long,
    val endTime: Long = 0,
    val activityType: String = "running",
    val syncUuid: String = "",
    val updatedAt: Long
)

data class CardioSummary(
    val totalDistance: Double?,
    val totalDuration: Long?,
    val totalCalories: Double?
)

@Entity(
    tableName = "rest_days",
    indices = [Index(value = ["userId", "date"]), Index("syncUuid")]
)
data class RestDayEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: String,
    val date: Long,
    val type: String = "rest",
    val notes: String = "",
    val activities: String = "",
    val completed: Boolean = false,
    val syncUuid: String = "",
    val updatedAt: Long
)

@Entity(
    tableName = "ai_chat_history",
    indices = [
        Index(value = ["userId", "timestamp"]),
        Index(value = ["userId", "sessionId", "timestamp"]),
        Index("syncUuid")
    ]
)
data class AiChatHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: String,
    val sessionId: Long = 0,
    val role: String,
    val message: String,
    val timestamp: Long,
    val syncUuid: String = "",
    val updatedAt: Long
)

@Dao
interface CardioRouteDao {
    @Insert
    suspend fun insert(route: CardioRouteEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertByUuid(route: CardioRouteEntity)

    @Update
    suspend fun update(route: CardioRouteEntity)

    @Delete
    suspend fun delete(route: CardioRouteEntity)

    @Query("DELETE FROM cardio_routes WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("SELECT * FROM cardio_routes WHERE syncUuid = :uuid LIMIT 1")
    suspend fun getByUuid(uuid: String): CardioRouteEntity?

    @Query("SELECT * FROM cardio_routes WHERE syncUuid = ''")
    suspend fun getUnsynced(): List<CardioRouteEntity>

    @Query("UPDATE cardio_routes SET syncUuid = ''")
    suspend fun clearAllSyncUuids()

    @Query("SELECT * FROM cardio_routes WHERE userId = :userId ORDER BY startTime DESC")
    suspend fun getAllForUser(userId: String): List<CardioRouteEntity>

    @Query("SELECT * FROM cardio_routes WHERE id = :id")
    suspend fun getById(id: Long): CardioRouteEntity?

    @Query("SELECT SUM(distanceKm) FROM cardio_routes WHERE userId = :userId")
    suspend fun getTotalDistance(userId: String): Double?

    @Query("SELECT SUM(durationMs) FROM cardio_routes WHERE userId = :userId")
    suspend fun getTotalDuration(userId: String): Long?

    @Query("SELECT SUM(caloriesBurned) FROM cardio_routes WHERE userId = :userId")
    suspend fun getTotalCalories(userId: String): Double?

    @Query("SELECT SUM(distanceKm) FROM cardio_routes WHERE userId = :userId AND startTime BETWEEN :start AND :end")
    suspend fun getTotalDistanceBetween(userId: String, start: Long, end: Long): Double?

    @Query("SELECT SUM(durationMs) FROM cardio_routes WHERE userId = :userId AND startTime BETWEEN :start AND :end")
    suspend fun getTotalDurationBetween(userId: String, start: Long, end: Long): Long?

    @Query("SELECT SUM(caloriesBurned) FROM cardio_routes WHERE userId = :userId AND startTime BETWEEN :start AND :end")
    suspend fun getTotalCaloriesBetween(userId: String, start: Long, end: Long): Double?

    @Query("""
        SELECT SUM(distanceKm) as totalDistance, SUM(durationMs) as totalDuration, SUM(caloriesBurned) as totalCalories
        FROM cardio_routes WHERE userId = :userId AND startTime BETWEEN :start AND :end
    """)
    suspend fun getTodaySummary(userId: String, start: Long, end: Long): CardioSummary?
}

@Dao
interface RestDayDao {
    @Insert
    suspend fun insert(restDay: RestDayEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertByUuid(restDay: RestDayEntity)

    @Update
    suspend fun update(restDay: RestDayEntity)

    @Delete
    suspend fun delete(restDay: RestDayEntity)

    @Query("DELETE FROM rest_days WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("SELECT * FROM rest_days WHERE syncUuid = :uuid LIMIT 1")
    suspend fun getByUuid(uuid: String): RestDayEntity?

    @Query("SELECT * FROM rest_days WHERE syncUuid = ''")
    suspend fun getUnsynced(): List<RestDayEntity>

    @Query("UPDATE rest_days SET syncUuid = ''")
    suspend fun clearAllSyncUuids()

    @Query("SELECT * FROM rest_days WHERE userId = :userId ORDER BY date DESC")
    suspend fun getAllForUser(userId: String): List<RestDayEntity>

    @Query("SELECT * FROM rest_days WHERE userId = :userId AND date BETWEEN :start AND :end ORDER BY date")
    suspend fun getForPeriod(userId: String, start: Long, end: Long): List<RestDayEntity>

    @Query("SELECT * FROM rest_days WHERE userId = :userId AND date >= :today ORDER BY date ASC LIMIT 1")
    suspend fun getNextRestDay(userId: String, today: Long): RestDayEntity?

    @Query("UPDATE rest_days SET completed = 1 WHERE id = :id")
    suspend fun markCompleted(id: Long)

    @Query("UPDATE rest_days SET completed = 0 WHERE id = :id")
    suspend fun markUncompleted(id: Long)
}

@Dao
interface AiChatHistoryDao {
    @Insert
    suspend fun insert(message: AiChatHistoryEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertByUuid(message: AiChatHistoryEntity)

    @Query("SELECT * FROM ai_chat_history WHERE syncUuid = :uuid LIMIT 1")
    suspend fun getByUuid(uuid: String): AiChatHistoryEntity?

    @Query("SELECT * FROM ai_chat_history WHERE syncUuid = ''")
    suspend fun getUnsynced(): List<AiChatHistoryEntity>

    @Query("UPDATE ai_chat_history SET syncUuid = ''")
    suspend fun clearAllSyncUuids()

    @Query("SELECT * FROM ai_chat_history WHERE userId = :userId ORDER BY timestamp ASC")
    suspend fun getAllForUser(userId: String): List<AiChatHistoryEntity>

    @Query("SELECT * FROM ai_chat_history WHERE userId = :userId AND sessionId = :sessionId ORDER BY timestamp ASC")
    suspend fun getForSession(userId: String, sessionId: Long): List<AiChatHistoryEntity>

    @Query("SELECT DISTINCT sessionId FROM ai_chat_history WHERE userId = :userId ORDER BY sessionId DESC")
    suspend fun getSessionIds(userId: String): List<Long>

    @Query("SELECT * FROM ai_chat_history WHERE userId = :userId AND sessionId = :sessionId AND role = 'user' ORDER BY timestamp ASC LIMIT 1")
    suspend fun getFirstUserMessage(userId: String, sessionId: Long): AiChatHistoryEntity?

    @Query("DELETE FROM ai_chat_history WHERE userId = :userId")
    suspend fun deleteAllForUser(userId: String)

    @Query("DELETE FROM ai_chat_history WHERE userId = :userId AND sessionId = :sessionId")
    suspend fun deleteSession(userId: String, sessionId: Long)
}
