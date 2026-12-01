package com.example.kinetic

import android.content.Context
import android.content.SharedPreferences
import org.json.JSONArray
import org.json.JSONObject

/**
 * Rețete multi-ingredient salvate local (Faza 4 — mockup „Rețetă Multi-Ingredient").
 *
 * Stocare: SharedPreferences ca JSON (persistență simplă, sincronizare manuală
 * cu jurnalul prin FoodManager.addFood). Fiecare rețetă ține lista de ingrediente
 * (nume + cantitate + macro-uri pe porția din care provine) și totalurile pe rețetă.
 */
object RecipeStore {

    data class RecipeIngredient(
        val name: String,
        val grams: Double,
        val calories: Double, // pentru gramajul introdus
        val proteinG: Double,
        val carbsG: Double,
        val fatG: Double
    )

    data class Recipe(
        val id: String,
        val name: String,
        val totalGrams: Double,
        val calories: Double,
        val proteinG: Double,
        val carbsG: Double,
        val fatG: Double,
        val ingredients: List<RecipeIngredient>,
        val createdAt: Long
    )

    private const val PREFS = "kinetic_recipes"
    private const val KEY = "recipes_json"

    private fun prefs(context: Context): SharedPreferences =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun save(context: Context, recipe: Recipe) {
        val arr = JSONArray(prefs(context).getString(KEY, "[]"))
        // înlocuiește dacă există același id
        val filtered = JSONArray()
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            if (o.optString("id") != recipe.id) filtered.put(o)
        }
        filtered.put(toJson(recipe))
        prefs(context).edit().putString(KEY, filtered.toString()).apply()
    }

    fun all(context: Context): List<Recipe> {
        return try {
            val arr = JSONArray(prefs(context).getString(KEY, "[]"))
            (0 until arr.length()).mapNotNull { i ->
                runCatching { fromJson(arr.getJSONObject(i)) }.getOrNull()
            }.sortedByDescending { it.createdAt }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun delete(context: Context, id: String) {
        val arr = JSONArray(prefs(context).getString(KEY, "[]"))
        val filtered = JSONArray()
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            if (o.optString("id") != id) filtered.put(o)
        }
        prefs(context).edit().putString(KEY, filtered.toString()).apply()
    }

    private fun toJson(r: Recipe): JSONObject = JSONObject().apply {
        put("id", r.id)
        put("name", r.name)
        put("totalGrams", r.totalGrams)
        put("calories", r.calories)
        put("proteinG", r.proteinG)
        put("carbsG", r.carbsG)
        put("fatG", r.fatG)
        put("createdAt", r.createdAt)
        val ing = JSONArray()
        r.ingredients.forEach { i ->
            ing.put(JSONObject().apply {
                put("name", i.name)
                put("grams", i.grams)
                put("calories", i.calories)
                put("proteinG", i.proteinG)
                put("carbsG", i.carbsG)
                put("fatG", i.fatG)
            })
        }
        put("ingredients", ing)
    }

    private fun fromJson(o: JSONObject): Recipe {
        val ing = mutableListOf<RecipeIngredient>()
        val ingArr = o.optJSONArray("ingredients") ?: JSONArray()
        for (i in 0 until ingArr.length()) {
            val io = ingArr.getJSONObject(i)
            ing.add(
                RecipeIngredient(
                    name = io.optString("name"),
                    grams = io.optDouble("grams", 0.0),
                    calories = io.optDouble("calories", 0.0),
                    proteinG = io.optDouble("proteinG", 0.0),
                    carbsG = io.optDouble("carbsG", 0.0),
                    fatG = io.optDouble("fatG", 0.0)
                )
            )
        }
        return Recipe(
            id = o.optString("id"),
            name = o.optString("name"),
            totalGrams = o.optDouble("totalGrams", 0.0),
            calories = o.optDouble("calories", 0.0),
            proteinG = o.optDouble("proteinG", 0.0),
            carbsG = o.optDouble("carbsG", 0.0),
            fatG = o.optDouble("fatG", 0.0),
            ingredients = ing,
            createdAt = o.optLong("createdAt", 0L)
        )
    }
}
