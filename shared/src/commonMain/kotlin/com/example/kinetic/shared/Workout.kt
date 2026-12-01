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
import androidx.room.Relation
import androidx.room.Transaction
import androidx.room.Update

/**
 * F2.3: core workout tables moved from app AppDatabase.kt.
 * Same table names + columns (schema byte-identical), so the app's
 * migrations keep working. KMP adaptations:
 * - `data` / `updatedAt` have no defaults (no clock in common code;
 *   callers pass timestamps explicitly, e.g. via expect/actual Clock).
 */

@Entity(
    tableName = "antrenamente",
    indices = [
        Index(value = ["userId", "data"]),
        Index(value = ["syncUuid"])
    ]
)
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
)], indices = [
    Index(value = ["antrenamentId"]),
    Index(value = ["syncUuid"]),
    Index(value = ["exerciseId"])
])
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
    val createdAt: Long = 0L,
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

/** O serie din ultima sesiune care a conținut un exercițiu (rând de query, nerafinat). */
data class LastSessionSet(
    val exerciseName: String,
    val weightKg: Double,
    val reps: Int,
    val workoutDate: Long
)

/** Ce ai făcut ultima dată pe un exercițiu: cea mai grea serie din ultima sesiune. */
data class LastExerciseSession(
    val exerciseName: String,
    val weightKg: Double,
    val reps: Int,
    val setCount: Int,
    val workoutDate: Long
)

/**
 * Reduce seriile brute ale ultimei sesiuni la o singură cifră per exercițiu:
 * cea mai grea serie (la bodyweight — cea cu cele mai multe repetări), plus câte serii
 * s-au făcut și când. Pură, ca să poată fi testată fără Room.
 */
fun lastSessionsFromSets(rows: List<LastSessionSet>): Map<String, LastExerciseSession> =
    rows.groupBy { it.exerciseName }.mapNotNull { (name, sets) ->
        if (sets.isEmpty()) return@mapNotNull null
        val weighted = sets.filter { it.weightKg > 0.0 }
        val top = if (weighted.isNotEmpty()) {
            weighted.maxWithOrNull(compareBy({ it.weightKg }, { it.reps })) ?: weighted.first()
        } else {
            sets.maxByOrNull { it.reps } ?: sets.first()
        }
        name to LastExerciseSession(
            exerciseName = name,
            weightKg = top.weightKg,
            reps = top.reps,
            setCount = sets.size,
            workoutDate = sets.maxOf { it.workoutDate }
        )
    }.toMap()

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

    /**
     * Toate seriile din ULTIMA sesiune care a conținut fiecare exercițiu cerut.
     * „Ultima sesiune” = antrenamentul cu cea mai recentă dată pentru exercițiul respectiv,
     * deci un singur query acoperă toată ziua, fără N interogări per exercițiu.
     */
    @Query("""
        SELECT e.numeExercitiu AS exerciseName,
               e.greutateKg AS weightKg,
               e.repetari AS reps,
               a.data AS workoutDate
        FROM exercitii e
        INNER JOIN antrenamente a ON e.antrenamentId = a.id
        WHERE a.userId = :userId AND e.numeExercitiu IN (:exerciseNames)
        AND a.id = (
            SELECT a2.id FROM antrenamente a2
            INNER JOIN exercitii e2 ON e2.antrenamentId = a2.id
            WHERE a2.userId = :userId AND e2.numeExercitiu = e.numeExercitiu
            ORDER BY a2.data DESC, a2.id DESC LIMIT 1
        )
        ORDER BY e.numeExercitiu, e.setIndex
    """)
    suspend fun getLastSessionSets(userId: String, exerciseNames: List<String>): List<LastSessionSet>

    @Query("""
        SELECT antrenamentId, COUNT(*) as cnt FROM exercitii
        WHERE antrenamentId IN (:workoutIds)
        GROUP BY antrenamentId
    """)
    suspend fun getSetCountsForWorkouts(workoutIds: List<Long>): List<SetCountResult>
}

/**
 * Rețetă salvată în baza de date (modulul Rețete din Food Journal).
 * Macro-urile sunt stocate PE PORȚIE; pașii de preparare ca JSON (listă de stringuri).
 */
@Entity(
    tableName = "recipes",
    indices = [Index("userId"), Index("syncUuid")]
)
data class RecipeEntity(
    @PrimaryKey val id: String,
    val userId: String = "",
    val name: String,
    val nameEn: String = "",
    val nameRu: String = "",
    val nameUk: String = "",
    val nameFr: String = "",
    val nameDe: String = "",
    val nameEs: String = "",
    val nameIt: String = "",
    val nameTr: String = "",
    val namePt: String = "",
    val namePl: String = "",
    /** breakfast / lunch / dinner / snack / postworkout */
    val meal: String = "",
    val imageUri: String = "",
    val videoUrl: String = "",
    val stepsJson: String = "[]",
    val stepsEn: String = "[]",
    val stepsRu: String = "[]",
    val stepsUk: String = "[]",
    val stepsFr: String = "[]",
    val stepsDe: String = "[]",
    val stepsEs: String = "[]",
    val stepsIt: String = "[]",
    val stepsTr: String = "[]",
    val stepsPt: String = "[]",
    val stepsPl: String = "[]",
    val prepMinutes: Int = 0,
    /** easy / medium / hard */
    val difficulty: String = "",
    val servings: Int = 1,
    val kcalPerServing: Double = 0.0,
    val proteinPerServing: Double = 0.0,
    val carbsPerServing: Double = 0.0,
    val fatPerServing: Double = 0.0,
    val totalGrams: Double = 0.0,
    /** Cheie de căutare normalizată (lowercase, fără diacritice) pentru match rapid. */
    val searchKey: String = "",
    val isSeed: Boolean = false,
    val syncUuid: String = "",
    val createdAt: Long,
    val updatedAt: Long
)

@Entity(
    tableName = "recipe_ingredients",
    foreignKeys = [ForeignKey(
        entity = RecipeEntity::class,
        parentColumns = ["id"],
        childColumns = ["recipeId"],
        onDelete = ForeignKey.CASCADE
    )],
    indices = [Index(value = ["recipeId"])]
)
data class RecipeIngredientEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val recipeId: String,
    val name: String,
    val nameEn: String = "",
    val nameRu: String = "",
    val nameUk: String = "",
    val nameFr: String = "",
    val nameDe: String = "",
    val nameEs: String = "",
    val nameIt: String = "",
    val nameTr: String = "",
    val namePt: String = "",
    val namePl: String = "",
    val grams: Double = 0.0,
    val calories: Double = 0.0,
    val proteinG: Double = 0.0,
    val carbsG: Double = 0.0,
    val fatG: Double = 0.0
) {
    /** Numele ingredientului în limba cerută (fallback: română). */
    fun nameFor(lang: String): String = when (lang) {
        "en" -> nameEn.ifBlank { name }
        "ru" -> nameRu.ifBlank { name }
        "uk" -> nameUk.ifBlank { name }
        "fr" -> nameFr.ifBlank { name }
        "de" -> nameDe.ifBlank { name }
        "es" -> nameEs.ifBlank { name }
        "it" -> nameIt.ifBlank { name }
        "tr" -> nameTr.ifBlank { name }
        "pt" -> namePt.ifBlank { name }
        "pl" -> namePl.ifBlank { name }
        else -> name
    }
}

data class RecipeWithIngredients(
    @Embedded val recipe: RecipeEntity,
    @Relation(parentColumn = "id", entityColumn = "recipeId")
    val ingredients: List<RecipeIngredientEntity>
) {
    /** Numele în limba cerută (fallback: română). */
    fun nameFor(lang: String): String = when (lang) {
        "en" -> recipe.nameEn.ifBlank { recipe.name }
        "ru" -> recipe.nameRu.ifBlank { recipe.name }
        "uk" -> recipe.nameUk.ifBlank { recipe.name }
        "fr" -> recipe.nameFr.ifBlank { recipe.name }
        "de" -> recipe.nameDe.ifBlank { recipe.name }
        "es" -> recipe.nameEs.ifBlank { recipe.name }
        "it" -> recipe.nameIt.ifBlank { recipe.name }
        "tr" -> recipe.nameTr.ifBlank { recipe.name }
        "pt" -> recipe.namePt.ifBlank { recipe.name }
        "pl" -> recipe.namePl.ifBlank { recipe.name }
        else -> recipe.name
    }
}

@Dao
interface RecipeDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(recipe: RecipeEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertIngredients(list: List<RecipeIngredientEntity>)

    @Query("DELETE FROM recipe_ingredients WHERE recipeId = :recipeId")
    suspend fun deleteIngredients(recipeId: String)

    @Query("DELETE FROM recipes WHERE id = :id")
    suspend fun deleteById(id: String)

    @Transaction
    @Query("SELECT * FROM recipes WHERE userId = :userId OR userId = '' ORDER BY createdAt DESC")
    suspend fun getAll(userId: String): List<RecipeWithIngredients>

    @Transaction
    @Query("SELECT * FROM recipes WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): RecipeWithIngredients?

    @Transaction
    @Query("""
        SELECT DISTINCT r.* FROM recipes r
        LEFT JOIN recipe_ingredients i ON i.recipeId = r.id
        WHERE (r.userId = :userId OR r.userId = '')
        AND (r.searchKey LIKE '%' || :query || '%' OR i.name LIKE '%' || :queryRaw || '%')
        ORDER BY r.createdAt DESC
    """)
    suspend fun search(userId: String, query: String, queryRaw: String): List<RecipeWithIngredients>

    @Query("SELECT COUNT(*) FROM recipes WHERE userId = :userId OR userId = ''")
    suspend fun count(userId: String): Int

    @Query("UPDATE recipes SET imageUri = :uri, updatedAt = :now WHERE id = :id")
    suspend fun updateImageUri(id: String, uri: String, now: Long)

    @Query("UPDATE recipes SET searchKey = :key WHERE id = :id")
    suspend fun updateSearchKey(id: String, key: String)
}
