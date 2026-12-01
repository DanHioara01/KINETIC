package com.example.kinetic

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.text.Normalizer
import java.util.UUID

/**
 * Rețete din Food Journal — stocare Room (tabelele recipes / recipe_ingredients).
 * La prima accesare: importă rețetele vechi din RecipeStore (SharedPreferences)
 * și inserează câteva rețete predefinite fitness (doar dacă baza e goală).
 */
class RecipeRepository(private val db: AppDatabase) {
    private val dao = db.recipeDao()

    suspend fun all(userId: String): List<RecipeWithIngredients> = withContext(Dispatchers.IO) {
        migrateIfNeeded(userId)
        dao.getAll(userId)
    }

    suspend fun search(userId: String, raw: String): List<RecipeWithIngredients> = withContext(Dispatchers.IO) {
        migrateIfNeeded(userId)
        val q = normalize(raw.trim())
        if (q.isBlank()) dao.getAll(userId) else dao.search(userId, q, raw.trim())
    }

    suspend fun byId(id: String): RecipeWithIngredients? = withContext(Dispatchers.IO) {
        dao.getById(id)
    }

    suspend fun save(recipe: RecipeEntity, ingredients: List<RecipeIngredientEntity>) = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        dao.upsert(recipe.copy(searchKey = normalize(recipe.name), updatedAt = now))
        dao.deleteIngredients(recipe.id)
        dao.insertIngredients(ingredients.map { it.copy(recipeId = recipe.id) })
    }

    suspend fun delete(id: String) = withContext(Dispatchers.IO) {
        dao.deleteIngredients(id)
        dao.deleteById(id)
    }

    suspend fun logToJournal(
        userId: String,
        recipe: RecipeWithIngredients,
        servings: Int,
        mealType: String,
        displayName: String = ""
    ): Long = withContext(Dispatchers.IO) {
        val r = recipe.recipe
        val fm = FoodManager(db)
        fm.addFood(
            userId = userId,
            barcode = "",
            name = "${displayName.ifBlank { r.name }} x$servings",
            brand = "",
            mealType = mealType,
            servingSize = r.totalGrams * servings,
            servingUnit = "g",
            calories = r.kcalPerServing * servings,
            proteinG = r.proteinPerServing * servings,
            carbsG = r.carbsPerServing * servings,
            fatG = r.fatPerServing * servings,
            fiberG = 0.0
        )
    }

    // ── Migrare + seed (o singură dată) ──────────────────────────────
    private var migrated = false

    /** Imagine implicită (drawable) după numele rețetei predefinite. */
    fun seedImageFor(name: String): String {
        val n = normalize(name)
        val res = when {
            "yogurt" in n || "banana" in n -> "recipe_yogurt_bowl"
            "tuna" in n || "pasta" in n -> "recipe_tuna_pasta"
            "chicken" in n || "rice bowl" in n -> "recipe_chicken_rice_bowl"
            "omelette" in n || "omlet" in n || "spinach" in n -> "recipe_protein_omelette"
            else -> return ""
        }
        return "android.resource://com.example.kinetic/drawable/$res"
    }

    /**
     * Imaginile din res/drawable pentru rețetele din assets/retete_fitness.json.
     * Cheia este id-ul din JSON („json-N”), valoarea numele resursei drawable;
     * numele fișierelor sursă coincid cu numele rețetelor (EN).
     */
    private val jsonImages: Map<String, String> = mapOf(
        "json-1" to "recipe_oatmeal_banana",
        "json-2" to "recipe_oatmeal_blueberry",
        "json-3" to "recipe_oatmeal_strawberry",
        "json-4" to "recipe_oatmeal_apple",
        "json-5" to "recipe_oatmeal_almond",
        "json-6" to "recipe_peanut_butter_oatmeal",
        "json-7" to "recipe_honey_oatmeal",
        "json-8" to "recipe_chia_seeds_oatmeal",
        "json-9" to "recipe_spinach_cheese_omelette",
        "json-10" to "recipe_bell_pepper_omelette",
        "json-11" to "recipe_mushroom_omelette",
        "json-12" to "recipe_egg_white_omelette_tomato",
        "json-13" to "recipe_feta_tomato_omelette",
        "json-14" to "recipe_eggs_bread_avocado",
        "json-15" to "recipe_greek_yogurt_blueberry",
        "json-16" to "recipe_greek_yogurt_banana",
        "json-17" to "recipe_greek_yogurt_honey_chia",
        "json-18" to "recipe_cottage_cheese_strawberry",
        "json-19" to "recipe_cottage_cheese_apple",
        "json-20" to "recipe_banana_protein_smoothie",
        "json-21" to "recipe_chicken_brown_rice_carrots",
        "json-22" to "recipe_chicken_sweet_potato_zucchini",
        "json-23" to "recipe_chicken_quinoa_mushrooms",
        "json-24" to "recipe_chicken_pasta_broccoli",
        "json-25" to "recipe_chicken_potatoes_bell_pepper",
        "json-26" to "recipe_turkey_brown_rice_carrots",
        "json-27" to "recipe_turkey_sweet_potato_zucchini",
        "json-28" to "recipe_turkey_quinoa_mushrooms",
        "json-29" to "recipe_turkey_pasta_broccoli",
        "json-30" to "recipe_turkey_potatoes_bell_pepper",
        "json-31" to "recipe_salmon_brown_rice_carrots",
        "json-32" to "recipe_salmon_sweet_potato_zucchini",
        "json-33" to "recipe_salmon_quinoa_mushrooms",
        "json-34" to "recipe_salmon_pasta_broccoli",
        "json-35" to "recipe_salmon_potatoes_bell_pepper",
        "json-36" to "recipe_tuna_brown_rice_carrots",
        "json-37" to "recipe_tuna_sweet_potato_zucchini",
        "json-38" to "recipe_tuna_quinoa_mushrooms",
        "json-39" to "recipe_tuna_pasta_broccoli",
        "json-40" to "recipe_tuna_potatoes_bell_pepper",
        "json-41" to "recipe_beef_brown_rice_carrots",
        "json-42" to "recipe_beef_sweet_potato_zucchini",
        "json-43" to "recipe_beef_quinoa_mushrooms",
        "json-44" to "recipe_beef_pasta_broccoli",
        "json-45" to "recipe_beef_potatoes_bell_pepper",
        "json-87" to "recipe_chicken_white_rice",
        "json-100" to "recipe_lentils_chicken"
    )

    /** URI-ul android.resource pentru imaginea unei rețete JSON („” dacă nu are imagine). */
    private fun jsonImageUri(id: String): String {
        val res = jsonImages[id] ?: return ""
        return "android.resource://com.example.kinetic/drawable/$res"
    }

    private suspend fun migrateIfNeeded(userId: String) {
        if (migrated) return
        try {
            importJsonRecipes()
            if (dao.count(userId) > 0) {
                backfillSeedImages(userId)
                migrated = true
                return
            }
            // 1) importă rețetele vechi din SharedPreferences (totale → porție unică)
            val ctx = AppHolder.context ?: return
            val legacy = RecipeStore.all(ctx)
            val now = System.currentTimeMillis()
            legacy.forEach { old ->
                val servings = 1
                dao.upsert(
                    RecipeEntity(
                        id = old.id.ifBlank { UUID.randomUUID().toString() },
                        userId = userId,
                        name = old.name,
                        imageUri = seedImageFor(old.name),
                        servings = servings,
                        kcalPerServing = old.calories,
                        proteinPerServing = old.proteinG,
                        carbsPerServing = old.carbsG,
                        fatPerServing = old.fatG,
                        totalGrams = old.totalGrams,
                        searchKey = seedSearchKey(old.name).ifBlank { normalize(old.name) },
                        createdAt = old.createdAt.takeIf { it > 0 } ?: now,
                        updatedAt = now
                    )
                )
                dao.insertIngredients(old.ingredients.map {
                    RecipeIngredientEntity(
                        recipeId = old.id,
                        name = it.name,
                        grams = it.grams,
                        calories = it.calories,
                        proteinG = it.proteinG,
                        carbsG = it.carbsG,
                        fatG = it.fatG
                    )
                })
            }
            // 2) seed rețete fitness dacă tot nu există nimic
            if (dao.count(userId) == 0) seedDefaults(userId, now)
        } catch (e: Exception) {
            // Înainte era înghițită tăcut: lista rămânea goală fără nicio urmă
            // în log și fără posibilitatea de a reîncerca.
            android.util.Log.w("Recipes", "migrateIfNeeded failed", e)
        }
        migrated = true
    }

    /** Importă cele 100 de rețete din assets/retete_fitness.json (versionat, cu traduceri). */
    private suspend fun importJsonRecipes() {
        val ctx = AppHolder.context ?: return
        try {
            val prefs = ctx.getSharedPreferences("json_recipes_prefs", android.content.Context.MODE_PRIVATE)
            // Siguranță: dacă tabela e goală (ex. import anterior eșuat), resetăm versiunea
            // pentru a re-rula importul chiar dacă prefs spune că e deja la zi.
            if (db.recipeDao().count("") == 0) {
                prefs.edit().putInt("json_version", 0).apply()
            }
            if (prefs.getInt("json_version", 0) >= 7) return
            val text = ctx.assets.open("retete_fitness.json").bufferedReader().use { it.readText() }
            val arr = org.json.JSONObject(text).optJSONArray("retete") ?: return
            val now = System.currentTimeMillis()
            val foodDao = db.foodItemDao()
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                val roName = o.optString("nume")
                if (roName.isBlank()) continue
                val id = "json-${o.optInt("id", i + 1)}"
                val t = RecipeSeedNames.NAMES[roName]
                val servings = o.optInt("portii", 1).coerceAtLeast(1)
                val meal = when (o.optString("categorie")) {
                    "Mic dejun" -> "breakfast"
                    "Prânz" -> "lunch"
                    "Cină" -> "dinner"
                    "Gustare" -> "snack"
                    "Post-antrenament" -> "postworkout"
                    else -> ""
                }
                val ingArr = o.optJSONArray("ingrediente")
                val ings = mutableListOf<RecipeIngredientEntity>()
                var totalGrams = 0.0
                if (ingArr != null) {
                    for (j in 0 until ingArr.length()) {
                        val io = ingArr.getJSONObject(j)
                        val g = io.optDouble("cantitate_g", 0.0)
                        totalGrams += g
                        val iname = io.optString("nume")
                        // Traducerea exactă (tabelă dedicată) are prioritate față de
                        // potrivirea fuzzy din food_items, care ratează 10 ingrediente.
                        val exact = RecipeIngredientTranslations.get(iname)
                        val tr = if (exact == null) findFoodTranslations(foodDao, iname) else null
                        ings.add(
                            RecipeIngredientEntity(
                                recipeId = id,
                                name = iname,
                                grams = g,
                                nameEn = exact?.getOrNull(0) ?: tr?.nameEn ?: "",
                                nameRu = exact?.getOrNull(1) ?: tr?.nameRu ?: "",
                                nameUk = exact?.getOrNull(2) ?: tr?.nameUk ?: "",
                                nameFr = exact?.getOrNull(3) ?: tr?.nameFr ?: "",
                                nameDe = exact?.getOrNull(4) ?: tr?.nameDe ?: "",
                                nameEs = exact?.getOrNull(5) ?: tr?.nameEs ?: "",
                                nameIt = exact?.getOrNull(6) ?: tr?.nameIt ?: "",
                                nameTr = exact?.getOrNull(7) ?: tr?.nameTr ?: "",
                                namePt = exact?.getOrNull(8) ?: tr?.namePt ?: "",
                                namePl = exact?.getOrNull(9) ?: tr?.namePl ?: ""
                            )
                        )
                    }
                }
                val stepArr = o.optJSONArray("instructiuni")
                val stepsRo = mutableListOf<String>()
                if (stepArr != null) {
                    for (j in 0 until stepArr.length()) {
                        stepArr.optString(j).takeIf { it.isNotBlank() }?.let { stepsRo.add(it) }
                    }
                }
                val langs = listOf("en", "ru", "uk", "fr", "de", "es", "it", "tr", "pt", "pl")
                val stepsByLang = langs.map { lang ->
                    org.json.JSONArray(stepsRo.map { RecipeStepTranslations.translate(it, lang) }).toString()
                }
                val allNames = listOf(roName) + (t?.toList() ?: emptyList())
                val prep = o.optInt("timp_preparare_min", 0)
                val existing = dao.getById(id)
                dao.upsert(
                    RecipeEntity(
                        id = id,
                        userId = existing?.recipe?.userId ?: "",
                        name = roName,
                        nameEn = t?.getOrNull(0) ?: "",
                        nameRu = t?.getOrNull(1) ?: "",
                        nameUk = t?.getOrNull(2) ?: "",
                        nameFr = t?.getOrNull(3) ?: "",
                        nameDe = t?.getOrNull(4) ?: "",
                        nameEs = t?.getOrNull(5) ?: "",
                        nameIt = t?.getOrNull(6) ?: "",
                        nameTr = t?.getOrNull(7) ?: "",
                        namePt = t?.getOrNull(8) ?: "",
                        namePl = t?.getOrNull(9) ?: "",
                        meal = meal,
                        imageUri = existing?.recipe?.imageUri?.takeIf { it.isNotBlank() }
                            ?: jsonImageUri(id),
                        stepsJson = org.json.JSONArray(stepsRo).toString(),
                        stepsEn = stepsByLang[0],
                        stepsRu = stepsByLang[1],
                        stepsUk = stepsByLang[2],
                        stepsFr = stepsByLang[3],
                        stepsDe = stepsByLang[4],
                        stepsEs = stepsByLang[5],
                        stepsIt = stepsByLang[6],
                        stepsTr = stepsByLang[7],
                        stepsPt = stepsByLang[8],
                        stepsPl = stepsByLang[9],
                        prepMinutes = prep,
                        difficulty = if (prep > 15) "medium" else "easy",
                        servings = servings,
                        kcalPerServing = o.optDouble("calorii", 0.0),
                        proteinPerServing = o.optDouble("proteine_g", 0.0),
                        carbsPerServing = o.optDouble("carbohidrati_g", 0.0),
                        fatPerServing = o.optDouble("grasimi_g", 0.0),
                        totalGrams = totalGrams,
                        searchKey = normalize(allNames.joinToString(" ")),
                        createdAt = existing?.recipe?.createdAt?.takeIf { it > 0 } ?: now,
                        updatedAt = now
                    )
                )
                dao.deleteIngredients(id)
                dao.insertIngredients(ings)
            }
            prefs.edit().putInt("json_version", 7).apply()
        } catch (_: Exception) { }
    }

    /** Potrivește ingredientul RO cu un aliment din baza food_items (pentru traduceri). */
    private suspend fun findFoodTranslations(
        foodDao: com.example.kinetic.shared.FoodItemDao,
        roName: String
    ): FoodItemEntity? {
        return try {
            matchFood(foodDao, FoodItemSeeder.normalizeForSearch(roName))
        } catch (_: Exception) { null }
    }

    private suspend fun matchFood(
        foodDao: com.example.kinetic.shared.FoodItemDao,
        q: String
    ): FoodItemEntity? {
        if (q.isBlank()) return null
        val c = foodDao.search(q)
        c.firstOrNull { it.searchKey == q }?.let { return it }
        c.firstOrNull { it.searchKey.contains(q) || q.contains(it.searchKey) }?.let { return it }
        // Fallback 1: taie sufixe de preparare (fiert/copt/...)
        val stripped = q.replace(Regex("\\s(fiert|fiarta|fierte|copt|coapta|copti|coapte)$"), "")
        if (stripped != q && stripped.isNotBlank()) {
            matchFood(foodDao, stripped)?.let { return it }
        }
        // Fallback 2: singular românesc (morcovi→morcov, cartofi→cartof, ...)
        if (q.length > 3 && q.endsWith("i")) {
            matchFood(foodDao, q.dropLast(1))?.let { return it }
        }
        return null
    }

    /** searchKey pentru seed-urile EN: include și echivalentul RO pentru căutare bilingvă. */
    private fun seedSearchKey(name: String): String {
        val ro = when {
            "chicken rice" in name.lowercase() -> "piept de pui cu orez"
            "omelette" in name.lowercase() -> "omleta oua spanac"
            "yogurt" in name.lowercase() -> "iaurt grecesc"
            "tuna pasta" in name.lowercase() -> "ton paste"
            else -> ""
        }
        return normalize("$name $ro")
    }
    /** Completează imaginile rețetelor predefinite salvate fără poză (instalări vechi). */
    private suspend fun backfillSeedImages(userId: String) {
        try {
            val now = System.currentTimeMillis()
            dao.getAll(userId).forEach { item ->
                val r = item.recipe
                if (r.searchKey.isBlank()) {
                    dao.updateSearchKey(r.id, seedSearchKey(r.name).ifBlank { normalize(r.name) })
                }
                if (r.isSeed && r.imageUri.isBlank()) {
                    val uri = seedImageFor(r.name)
                    if (uri.isNotBlank()) dao.updateImageUri(r.id, uri, now)
                }
            }
        } catch (_: Exception) { }
    }

    private suspend fun seedDefaults(userId: String, now: Long) {
        // v7: seed-urile EN-only au fost eliminate — cele 100 rețete din
        // retete_fitness.json (cu traduceri complete RO+10 limbi) sunt singura sursă.
        // Păstrat ca no-op pentru compatibilitate cu instalările vechi.
    }

    companion object {
        fun normalize(s: String): String =
            Normalizer.normalize(s.lowercase(), Normalizer.Form.NFD)
                .replace("\\p{Mn}+".toRegex(), "")
    }
}

/** Context global al aplicației (setat în KineticApplication) pentru migrarea rețetelor. */
object AppHolder {
    var context: Context? = null
}
