package com.example.kinetic

/**
 * Local exercise photo catalog (batch 1 — from stitch_sports_analytics_dashboard).
 *
 * Priority in UI: local photo here -> group poster (gp_*) -> remote GIF (ExerciseGifs) -> generic icon.
 * Add new entries via tools/import_exercise_images.py <zip> [--apply]: matches each folder
 * inside a stitch zip against the catalog, saves ex_<exercise>.jpg and updates the map below.
 * Coverage per profile (which exercises still have no photo) comes from the same tool with
 * --coverage and lands in docs/exercise-image-coverage.md.
 *
 * Posterele per grupa (gp_*, 800x800, generate de .freebuff/gen_group_posters.py)
 * sunt fundalul implicit pentru exercitiile care nu au poza proprie, ca hero-ul
 * sa arate consistent si offline in loc sa cada pe un GIF remot sau pe o iconita.
 */
object ExerciseImages {

    private val images = mapOf(
        // ── Batch 1: stitch_sports_analytics_dashboard(1).zip ──
        "Upper Back Stretch" to R.drawable.ex_upper_back_stretch,
        "Band One Arm Standing Low Row" to R.drawable.ex_band_one_arm_standing_row,
        "Band One Arm Twisting Seated Row" to R.drawable.ex_band_one_arm_twisting_row,
        "Bodyweight Squatting Row" to R.drawable.ex_bodyweight_squatting_row,
        "Biceps Narrow Pull-ups" to R.drawable.ex_biceps_narrow_pull_ups,
        "Band Wrist Curl" to R.drawable.ex_band_wrist_curl,
        "Dumbbell Incline Biceps Curl" to R.drawable.ex_dumbbell_incline_biceps_curl,
        // ── Batch 2: stitch_sports_analytics_dashboard(2).zip ──
        "Biceps Pull-up" to R.drawable.ex_biceps_pull_up,
        "Band One Arm Twisting Chest Press" to R.drawable.ex_band_one_arm_twisting_chest_press,
        "Kettlebell Alternating Hang Clean" to R.drawable.ex_kettlebell_alternating_hang_clean,
        "Assisted Chest Dip (kneeling)" to R.drawable.ex_assisted_chest_dip,
        "Assisted Wide-grip Chest Dip (kneeling)" to R.drawable.ex_assisted_wide_grip_chest_dip,
        "Band Bench Press" to R.drawable.ex_band_bench_press,
        "Barbell Palms Down Wrist Curl Over A Bench" to R.drawable.ex_barbell_palms_down_wrist_curl_over_a_bench,
        "Cable Squatting Curl" to R.drawable.ex_cable_squatting_curl,
        "Dumbbell Bicep Curl Lunge With Bowling Motion" to R.drawable.ex_dumbbell_bicep_curl_lunge_with_bowling_motion,
        // (refresh) Biceps Narrow Pull-ups + Band Wrist Curl: poze re-generate in batch 2
        "Bodyweight Drop Jump Squat" to R.drawable.ex_bodyweight_drop_jump_squat,
        "Band Single Leg Split Squat" to R.drawable.ex_band_single_leg_split_squat,
        "Band Squat Row" to R.drawable.ex_band_squat_row,
        "Band One Arm Single Leg Split Squat" to R.drawable.ex_band_one_arm_single_leg_split_squat,
        "Band Squat" to R.drawable.ex_band_squat,
        "Dumbbell Seated Calf Raise" to R.drawable.ex_dumbbell_seated_calf_raise,
        "Dumbbell Seated One Leg Calf Raise" to R.drawable.ex_dumbbell_seated_one_leg_calf_raise,
        "Dumbbell Single Leg Split Squat" to R.drawable.ex_dumbbell_single_leg_split_squat,
        "Dumbbell Goblet Squat" to R.drawable.ex_dumbbell_goblet_squat,
        "Curtsey Squat" to R.drawable.ex_curtsey_squat,
    )

    /** Postere per grupa musculara, in aceleasi accente ca groupColor() din UI. */
    private val groupImages = mapOf(
        "chest" to R.drawable.gp_chest,
        "back" to R.drawable.gp_back,
        "shoulders" to R.drawable.gp_shoulders,
        "biceps" to R.drawable.gp_biceps,
        "triceps" to R.drawable.gp_triceps,
        "core" to R.drawable.gp_core,
        "legs" to R.drawable.gp_legs,
        "hamstrings" to R.drawable.gp_hamstrings,
        "glutes" to R.drawable.gp_glutes,
        "calves" to R.drawable.gp_calves
    )

    /** Grupe care nu au poster propriu, dar impart silueta unei grupe apropiate. */
    private val groupAliases = mapOf(
        "abs" to "core",
        "quads" to "legs",
        "thighs" to "legs",
        "arms" to "biceps",
        "forearms" to "biceps",
        "cardio" to "legs",
        "fullbody" to "back",
        "full_body" to "back",
        "full-body" to "back"
    )

    /**
     * Grupele din catalog (DataProvider) sunt in ROMANA, iar cheile posterelor sunt
     * in engleza. Fara aceasta normalizare, ExerciseRecommendation.group ("Spate",
     * "Piept", ...) nu s-ar potrivi niciodata si posterul de grupa nu s-ar afisa.
     */
    private val providerGroupKeys = mapOf(
        "piept" to "chest",
        "spate" to "back",
        "umeri" to "shoulders",
        "biceps" to "biceps",
        "triceps" to "triceps",
        "abdomen" to "core",
        "picioare" to "legs",
        "fese" to "glutes",
        "gambe" to "calves",
        "antebrate" to "biceps",
        "gat & trapezi" to "back",
        "gat" to "back",
        "trapezi" to "back",
        "cardio" to "legs"
    )

    /**
     * Fuzzy lookup, mirroring ExerciseGifs.getGif(): exact match, then
     * case-insensitive title case, then partial match (key starts with name,
     * min 5 chars to avoid false positives).
     */
    fun getRes(exerciseName: String): Int? {
        // 1. Exact match
        images[exerciseName]?.let { return it }

        // 2. Case-insensitive first-char capitalization
        val titleCase = exerciseName.lowercase().replaceFirstChar { it.uppercase() }
        images[titleCase]?.let { return it }

        // 3. Partial match: key starts with the exercise name (min 5 chars)
        if (exerciseName.length >= 5) {
            for ((key, res) in images) {
                if (key.lowercase().startsWith(exerciseName.lowercase())) {
                    return res
                }
            }
        }

        return null
    }

    /**
     * Poster de grupa, folosit cand exercitiul nu are poza proprie.
     * Rezolva si sinonimele (abs -> core, quads -> legs, ...) si prefixele,
     * deci merge si pentru grupe scrise cu majuscule sau cu sufixe.
     */
    fun getGroupRes(group: String?): Int? {
        val g = group?.trim()?.lowercase() ?: return null
        if (g.isEmpty()) return null

        // 1. cheie interna engleza ("back", "chest", ...)
        resolveGroup(g)?.let { return it }

        // 2. nume de grupa din catalog, in romana ("Spate", "Piept", ...)
        providerGroupKeys[g]?.let { mapped -> resolveGroup(mapped)?.let { return it } }

        return null
    }

    /** Rezolva o cheie interna: poster direct, alias, apoi potrivire pe prefix. */
    private fun resolveGroup(g: String): Int? {
        groupImages[g]?.let { return it }
        groupAliases[g]?.let { alias -> groupImages[alias]?.let { return it } }

        // Prefix tolerant, ex. "full body" cu spatiu sau "upper back".
        for ((key, res) in groupImages) {
            if (g.startsWith(key) || key.startsWith(g)) return res
        }
        for ((alias, target) in groupAliases) {
            if (g.startsWith(alias) || alias.startsWith(g)) {
                groupImages[target]?.let { return it }
            }
        }

        return null
    }
}
