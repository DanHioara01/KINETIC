package com.example.kinetic.shared

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Entity
import androidx.room.Index
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.TypeConverter
import androidx.room.Update

/**
 * F2 batch D: food journal + food catalog.
 * Moved from app AppDatabase.kt. Same table names + columns.
 * Timestamp defaults removed (no clock in common code).
 */

@Entity(
    tableName = "food_entries",
    indices = [Index(value = ["userId", "timestamp"]), Index("syncUuid")]
)
data class FoodEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: String,
    val barcode: String = "",
    val name: String,
    val brand: String = "",
    val mealType: String = "snack",
    val servingSize: Double = 100.0,
    val servingUnit: String = "g",
    val calories: Double = 0.0,
    val proteinG: Double = 0.0,
    val carbsG: Double = 0.0,
    val fatG: Double = 0.0,
    val fiberG: Double = 0.0,
    val timestamp: Long,
    val syncUuid: String = "",
    val updatedAt: Long
)

/**
 * Unitatea de măsură pentru un aliment din baza de date de alimente.
 * GRAM = valori raportate la 100g; PIECE = alimente numărate pe bucăți (ou, banană...).
 */
enum class FoodUnitType {
    GRAM, PIECE
}

class FoodUnitTypeConverter {
    @TypeConverter
    fun fromString(value: String): FoodUnitType = FoodUnitType.valueOf(value)

    @TypeConverter
    fun toString(value: FoodUnitType): String = value.name
}

/**
 * Baza de date statică de alimente (seed local, offline).
 * Valorile sunt per 100g; pentru PIECE, gramsPerPiece spune cât cântărește o bucată,
 * iar valorile efective per bucată se calculează din valorile per 100g la runtime.
 * Intrările din jurnal (FoodEntity) stochează însă snapshot — nu referință la acest tabel.
 */
@Entity(tableName = "food_items")
data class FoodItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    /** Numele implicit (română) — folosit ca fallback dacă limba curentă nu are traducere. */
    val name: String,
    /** Nume localizate pe limbă (codurile limbilor din LanguageManager). */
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
    val caloriesPer100g: Double = 0.0,
    val proteinPer100g: Double = 0.0,
    val carbsPer100g: Double = 0.0,
    val fatPer100g: Double = 0.0,
    val unitType: FoodUnitType = FoodUnitType.GRAM,
    val gramsPerPiece: Double? = null,
    /** Cheie de căutare normalizată (fără diacritice, lowercase) pentru match case-insensitive. */
    val searchKey: String = ""
) {
    /** Returnează numele alimentului în limba cerută (fallback: română). */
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

@Dao
interface FoodDao {
    @Insert
    suspend fun insert(entry: FoodEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertByUuid(entry: FoodEntity)

    @Update
    suspend fun update(entry: FoodEntity)

    @Delete
    suspend fun delete(entry: FoodEntity)

    @Query("DELETE FROM food_entries WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("SELECT * FROM food_entries WHERE syncUuid = :uuid LIMIT 1")
    suspend fun getByUuid(uuid: String): FoodEntity?

    @Query("SELECT * FROM food_entries WHERE syncUuid = ''")
    suspend fun getUnsynced(): List<FoodEntity>

    @Query("UPDATE food_entries SET syncUuid = ''")
    suspend fun clearAllSyncUuids()

    @Query("SELECT * FROM food_entries WHERE userId = :userId AND timestamp BETWEEN :start AND :end ORDER BY timestamp DESC")
    suspend fun getForDay(userId: String, start: Long, end: Long): List<FoodEntity>

    @Query("SELECT * FROM food_entries WHERE userId = :userId ORDER BY timestamp DESC LIMIT :limit")
    suspend fun getRecent(userId: String, limit: Int): List<FoodEntity>

    @Query("SELECT SUM(calories) FROM food_entries WHERE userId = :userId AND timestamp BETWEEN :start AND :end")
    suspend fun getTotalCalories(userId: String, start: Long, end: Long): Double?

    @Query("SELECT SUM(proteinG) FROM food_entries WHERE userId = :userId AND timestamp BETWEEN :start AND :end")
    suspend fun getTotalProtein(userId: String, start: Long, end: Long): Double?

    @Query("SELECT SUM(carbsG) FROM food_entries WHERE userId = :userId AND timestamp BETWEEN :start AND :end")
    suspend fun getTotalCarbs(userId: String, start: Long, end: Long): Double?

    @Query("SELECT SUM(fatG) FROM food_entries WHERE userId = :userId AND timestamp BETWEEN :start AND :end")
    suspend fun getTotalFat(userId: String, start: Long, end: Long): Double?
}

@Dao
interface FoodItemDao {
    @Insert
    suspend fun insertAll(items: List<FoodItemEntity>)

    @Query("DELETE FROM food_items")
    suspend fun deleteAll()

    @Query("SELECT COUNT(*) FROM food_items")
    suspend fun count(): Int

    @Query("""
        SELECT * FROM food_items
        WHERE searchKey LIKE '%' || :query || '%'
        ORDER BY name LIMIT 10
    """)
    suspend fun search(query: String): List<FoodItemEntity>

    @Query("SELECT * FROM food_items ORDER BY name LIMIT 20")
    suspend fun getPopular(): List<FoodItemEntity>
}
