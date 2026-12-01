package com.example.kinetic

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Acoperire traduceri rețete: toate ingredientele din retete_fitness.json
 * trebuie să aibă intrare exactă în RecipeIngredientTranslations (47/47),
 * altfel UI-ul cade pe fallback RO și apare mix EN+RO.
 */
class RecipeI18nTest {

    private val expectedIngredients = listOf(
        "Afine", "Albuș de ou", "Ardei gras", "Avocado", "Banane", "Broccoli",
        "Brânză cottage", "Brânză feta", "Carne de vită slabă", "Cartof dulce copt",
        "Cartofi copți", "Castraveți", "Ceapă", "Ciuperci", "Cod (pește alb)",
        "Creveți", "Căpșuni", "Dovlecei", "Fasole neagră fiartă", "Iaurt grecesc",
        "Lapte 2%", "Linte fiartă", "Mere", "Miere", "Migdale", "Morcovi", "Nuci",
        "Năut fiert", "Orez alb fiert", "Orez brun fiert", "Ouă întregi", "Ovăz",
        "Paste integrale fierte", "Piept de curcan", "Piept de pui", "Pudră proteică (whey)",
        "Pâine integrală", "Quinoa fiartă", "Roșii", "Scorțișoară", "Semințe de chia",
        "Somon", "Spanac", "Tofu", "Ton în apă", "Ulei de măsline", "Unt de arahide"
    )

    @Test
    fun allIngredientsHaveExactTranslations() {
        assertEquals(47, expectedIngredients.size)
        val missing = expectedIngredients.filter { RecipeIngredientTranslations.get(it) == null }
        assertTrue("Lipsă traduceri pentru: $missing", missing.isEmpty())
    }

    @Test
    fun allIngredientTranslationsHave10Languages() {
        expectedIngredients.forEach { name ->
            val arr = RecipeIngredientTranslations.get(name)
            assertTrue("$name lipsește", arr != null)
            assertEquals("$name nu are 10 limbi", 10, arr!!.size)
            arr.forEachIndexed { idx, t ->
                assertTrue("$name [$idx] e goală", t.isNotBlank())
            }
        }
    }

    @Test
    fun recipeNamesCovered() {
        assertTrue(
            "RecipeSeedNames trebuie să acopere cele 100 rețete",
            RecipeSeedNames.NAMES.size >= 100
        )
    }

    @Test
    fun geminiEstimateParsesStrictJson() {
        val raw = "Some preamble {\"name\":\"Supă\",\"serving_g\":300,\"calories\":250," +
            "\"protein_g\":20,\"carbs_g\":30,\"fat_g\":8,\"fiber_g\":5,\"confidence\":0.9} trailing"
        val e = GeminiFoodApi.parseEstimate(raw)
        assertEquals("Supă", e.name)
        assertEquals(300.0, e.servingG, 0.001)
        assertEquals(250.0, e.calories, 0.001)
        assertEquals(20.0, e.proteinG, 0.001)
        assertEquals(0.9, e.confidence, 0.001)
    }
}
