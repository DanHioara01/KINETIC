package com.example.kinetic.shared

import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/** F2 batch D proof: food journal + catalog through the shared database. */
class FoodTest {

    @Test
    fun journalRoundtrip() = runTest {
        val db = buildKineticDatabase()
        val now = 1700000000000L
        val id = db.foodDao().insert(
            FoodEntity(userId = "u1", name = "Piept de pui", mealType = "lunch", calories = 165.0, proteinG = 31.0, timestamp = now, updatedAt = now)
        )
        assertTrue(id > 0)
        assertEquals(165.0, db.foodDao().getTotalCalories("u1", 0L, now + 1))
        assertEquals(1, db.foodDao().getForDay("u1", 0L, now + 1).size)
    }

    @Test
    fun catalogSearch() = runTest {
        val db = buildKineticDatabase()
        db.foodItemDao().insertAll(
            listOf(
                FoodItemEntity(name = "Ou", unitType = FoodUnitType.PIECE, gramsPerPiece = 60.0, caloriesPer100g = 155.0, searchKey = "ou egg"),
                FoodItemEntity(name = "Orez", caloriesPer100g = 130.0, searchKey = "orez rice")
            )
        )
        assertEquals(2, db.foodItemDao().count())
        val found = db.foodItemDao().search("ou")
        assertEquals(1, found.size)
        assertEquals("Ou", found.first().nameFor("ro"))
        assertEquals(FoodUnitType.PIECE, found.first().unitType)
    }

    @Test
    fun converterRoundtrip() {
        val c = FoodUnitTypeConverter()
        assertEquals(FoodUnitType.GRAM, c.fromString(c.toString(FoodUnitType.GRAM)))
        assertEquals(FoodUnitType.PIECE, c.fromString(c.toString(FoodUnitType.PIECE)))
    }
}
