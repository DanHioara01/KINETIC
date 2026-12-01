package com.example.kinetic

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.time.LocalDate
import java.util.Calendar
import java.util.Date
import java.util.Locale

/**
 * Un singur loc care adună TOATE datele aplicației pentru AI Trainer:
 * profil, apă, nutriție vs. ținte, pași, recuperare, deload, serie, planul de azi/mâine.
 *
 * Rezultatul are două folosiri:
 *  1. `toPromptSection` — secțiunea `=== TODAY (exact numbers) ===` din promptul LLM,
 *     ca modelul să răspundă cu cifre exacte, nu inventate.
 *  2. snapshot-ul tipat e sursa pentru `LocalAnswers` — răspunsurile instant locale
 *     (fără să mai aștepte serverul la întrebări numerice).
 */
data class AiTodaySnapshot(
    val dateLabel: String = "",
    /** Azi e zi de odihnă conform ciclului PPL. */
    val isRestDay: Boolean = true,
    /** Grupele de azi (chei interne; se traduc la afișare). */
    val todayGroups: List<String> = emptyList(),
    val tomorrowRest: Boolean = true,
    val tomorrowGroups: List<String> = emptyList(),
    val waterMl: Int = 0,
    val waterGoalMl: Int = 0,
    val waterStreakDays: Int = 0,
    /** Cât ar fi trebuit să fi băut până acum (7:00–22:00) minus cât a băut; 0 = în ritm. */
    val waterBehindPaceMl: Int = 0,
    val calories: Double = 0.0,
    val calorieGoal: Int = 0,
    val protein: Double = 0.0,
    val proteinGoalG: Int = 0,
    val carbs: Double = 0.0,
    val carbsGoalG: Int = 0,
    val fat: Double = 0.0,
    val fatGoalG: Int = 0,
    val steps: Int = 0,
    val stepsGoal: Int = 0,
    /** 100 = complet refăcut (media inversă a oboselii, ca în RestDayScreen). */
    val avgRecoveryPct: Int = 100,
    /** Grupele cu oboseală > 50%, sortate desc: (grupă, oboseală %). */
    val tiredMuscles: List<Pair<String, Int>> = emptyList(),
    val isDeloadActive: Boolean = false,
    /** Minute dormite noaptea trecută (Health Connect), null = necunoscut. */
    val sleepMinutes: Int? = null,
    val workoutStreakDays: Int = 0,
    val weightKg: Float = 0f,
    val workoutsThisWeek: Int = 0,
    val sessionsPerWeekTarget: Int = 0
)

object AiContextBuilder {

    /** Identice cu WorkoutCycleGenerator.pplSplit (chei EN, traduse la afișare). */
    private val pplSplit = listOf(
        listOf("chest", "shoulders", "triceps"), // push
        listOf("back", "biceps", "forearms"),    // pull
        listOf("legs", "glutes", "calves")       // legs
    )

    suspend fun build(
        context: Context,
        userId: String,
        prefs: PreferencesManager,
        db: AppDatabase
    ): AiTodaySnapshot = withContext(Dispatchers.IO) {
        // Auto-expirarea deload-ului — același comportament ca MainViewModel.computeTodayWorkout,
        // ca snapshot-ul să nu raporteze un deload expirat demult.
        if (prefs.isDeloadActive()) {
            val endDate = prefs.getDeloadEndDate()
            if (endDate > 0 && System.currentTimeMillis() > endDate) {
                prefs.setDeloadActive(false)
                prefs.setDeloadStartDate(0L)
                prefs.setDeloadEndDate(0L)
                prefs.setDeloadReason("")
            }
        }

        val profile = prefs.getOnboardingProfile()
        val startDate = prefs.getWorkoutStartDate()
        val isDeload = prefs.isDeloadActive()

        // ── Planul de azi și de mâine (replică a logicii din WorkoutCycleGenerator) ──
        val today = LocalDate.now()
        val trainingDays = WorkoutCycleGenerator.trainingDayIndices(profile)
        val todayIdx = (today.dayOfWeek.value + 6) % 7
        val todayIsTraining = todayIdx in trainingDays
        val todayGroups = if (todayIsTraining) {
            val session = trainingSessionCount(startDate, today, trainingDays).coerceAtLeast(1)
            pplSplit[(session - 1) % pplSplit.size]
        } else emptyList()

        val tomorrow = today.plusDays(1)
        val tomorrowIdx = (tomorrow.dayOfWeek.value + 6) % 7
        val tomorrowIsTraining = tomorrowIdx in trainingDays
        val tomorrowGroups = if (tomorrowIsTraining) {
            val session = trainingSessionCount(startDate, tomorrow, trainingDays).coerceAtLeast(1)
            pplSplit[(session - 1) % pplSplit.size]
        } else emptyList()

        // ── Apă (aceeași sursă ca Hydro și widget-ul) ──
        val waterMl = prefs.getTodayWaterMl()
        val waterGoal = prefs.getWaterGoalMl()
        val waterStreak = prefs.getWaterStreakDays()
        val nowCal = Calendar.getInstance()
        val minutesNow = nowCal.get(Calendar.HOUR_OF_DAY) * 60 + nowCal.get(Calendar.MINUTE)
        val dayFrac = ((minutesNow - 7 * 60).toFloat() / ((22 - 7) * 60)).coerceIn(0f, 1f)
        val expectedMl = (dayFrac * waterGoal).toInt()
        val behindPace = (expectedMl - waterMl).coerceAtLeast(0)

        // ── Nutriție: consum real vs. ținte din Calculatorul Metabolic ──
        val macros = FoodManager(db).getDailyMacros(userId)
        val targets = NutritionCalculator.getTargets(prefs)

        // ── Pași (sursa unică: ecran + widget + notificări) ──
        val stepsSnapshot = TodaySteps.resolve(context)

        // ── Recuperare musculară (0=fresh, 1=obosit) ──
        val recovery = AntrenamentRepository(db).getToateRecuperarile(userId)
        val avgRecovery = if (recovery.isEmpty()) 100
        else ((1.0 - recovery.map { it.second }.average()) * 100).toInt().coerceIn(0, 100)
        val tired = recovery.filter { it.second > 0.5 }
            .sortedByDescending { it.second }
            .map { it.first to (it.second * 100).toInt() }

        // ── Somn (Health Connect, doar dacă permisiunea e deja acordată) ──
        // Timeout scurt: o citire blocată nu trebuie să întârzie răspunsul AI.
        val sleepMinutes = runCatching {
            kotlinx.coroutines.withTimeoutOrNull(2500) { SleepInsights.lastNightMinutes(context) }
        }.getOrNull()

        // ── Serie de antrenamente (tabelul streaks) ──
        val workoutStreak = try {
            db.streakDao().getForUser(userId)?.currentStreak ?: 0
        } catch (_: Exception) { 0 }

        // ── Antrenamente în săptămâna curentă ──
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
        }
        val todayStart = cal.timeInMillis
        cal.timeInMillis = todayStart
        cal.set(Calendar.DAY_OF_WEEK, cal.firstDayOfWeek)
        val weekStart = cal.timeInMillis
        val weekCount = try {
            db.antrenamentDao().getWorkoutsInPeriod(userId, weekStart, System.currentTimeMillis()).size
        } catch (_: Exception) { 0 }

        AiTodaySnapshot(
            dateLabel = SimpleDateFormat("EEE, d MMM yyyy, HH:mm", Locale.getDefault()).format(Date()),
            isRestDay = !todayIsTraining,
            todayGroups = todayGroups,
            tomorrowRest = !tomorrowIsTraining,
            tomorrowGroups = tomorrowGroups,
            waterMl = waterMl,
            waterGoalMl = waterGoal,
            waterStreakDays = waterStreak,
            waterBehindPaceMl = behindPace,
            calories = macros.calories,
            calorieGoal = targets.calories,
            protein = macros.protein,
            proteinGoalG = targets.proteinG.toInt(),
            carbs = macros.carbs,
            carbsGoalG = targets.carbsG.toInt(),
            fat = macros.fat,
            fatGoalG = targets.fatG.toInt(),
            steps = stepsSnapshot.steps,
            stepsGoal = stepsSnapshot.goal,
            avgRecoveryPct = avgRecovery,
            tiredMuscles = tired,
            isDeloadActive = isDeload,
            sleepMinutes = sleepMinutes,
            workoutStreakDays = workoutStreak,
            weightKg = prefs.getUserWeight(),
            workoutsThisWeek = weekCount,
            sessionsPerWeekTarget = profile.sessionsPerWeek
        )
    }

    /** Numărul de ședințe de antrenament din `start` până la `until` (inclusiv). */
    private fun trainingSessionCount(start: LocalDate, until: LocalDate, trainingDays: List<Int>): Int {
        if (trainingDays.isEmpty()) return 0
        var count = 0
        var day = start
        while (!day.isAfter(until)) {
            val idx = (day.dayOfWeek.value + 6) % 7
            if (idx in trainingDays) count++
            day = day.plusDays(1)
        }
        return count
    }

    private fun fmt(v: Double): String = Math.round(v).toString()

    /** Secțiunea pentru promptul LLM — cifre exacte, fără estimări. */
    fun toPromptSection(s: AiTodaySnapshot): String = buildString {
        appendLine("=== TODAY (exact numbers) ===")
        appendLine("Date/time now: ${s.dateLabel}")
        appendLine(
            "Today plan: " + if (s.isRestDay) "REST day"
            else "training: ${s.todayGroups.joinToString(", ")}"
        )
        appendLine(
            "Tomorrow plan: " + if (s.tomorrowRest) "REST day"
            else "training: ${s.tomorrowGroups.joinToString(", ")}"
        )
        if (s.waterGoalMl > 0) {
            val pct = s.waterMl * 100 / s.waterGoalMl
            val left = (s.waterGoalMl - s.waterMl).coerceAtLeast(0)
            val pace = if (s.waterBehindPaceMl > 0) "${s.waterBehindPaceMl} ml behind pace" else "on/ahead of pace"
            appendLine("Water: ${s.waterMl}/${s.waterGoalMl} ml ($pct%) — $left ml remaining — $pace")
            appendLine("Water goal streak: ${s.waterStreakDays} day(s) with goal reached")
        } else appendLine("Water: not recorded")
        if (s.calorieGoal > 0) appendLine("Calories: ${fmt(s.calories)}/${s.calorieGoal} kcal — ${Math.max(0, s.calorieGoal - Math.round(s.calories)).toInt()} kcal remaining")
        else appendLine("Calories: not recorded")
        if (s.proteinGoalG > 0) appendLine("Protein: ${fmt(s.protein)}/${s.proteinGoalG} g — ${Math.max(0, s.proteinGoalG - Math.round(s.protein)).toInt()} g remaining")
        else appendLine("Protein: not recorded")
        if (s.carbsGoalG > 0) appendLine("Carbs: ${fmt(s.carbs)}/${s.carbsGoalG} g — ${Math.max(0, s.carbsGoalG - Math.round(s.carbs)).toInt()} g remaining")
        else appendLine("Carbs: not recorded")
        if (s.fatGoalG > 0) appendLine("Fat: ${fmt(s.fat)}/${s.fatGoalG} g — ${Math.max(0, s.fatGoalG - Math.round(s.fat)).toInt()} g remaining")
        else appendLine("Fat: not recorded")
        if (s.stepsGoal > 0) appendLine("Steps: ${s.steps}/${s.stepsGoal} — ${Math.max(0, s.stepsGoal - s.steps)} remaining")
        else appendLine("Steps: not recorded")
        appendLine("Average muscle recovery: ${s.avgRecoveryPct}% fresh (100 = fully recovered)")
        appendLine(
            if (s.tiredMuscles.isEmpty()) "Tired muscle groups (>50% fatigue): none"
            else "Tired muscle groups (>50% fatigue): " + s.tiredMuscles.joinToString(", ") { (g, pct) -> "$g $pct%" }
        )
        appendLine(
            when {
                s.sleepMinutes == null -> "Sleep last night: not available (Health Connect not connected)"
                s.sleepMinutes < 420 -> "Sleep last night: ${s.sleepMinutes / 60}h ${s.sleepMinutes % 60}m — under 7h, recovery is slower"
                else -> "Sleep last night: ${s.sleepMinutes / 60}h ${s.sleepMinutes % 60}m — enough for recovery"
            }
        )
        appendLine("Deload week: ${if (s.isDeloadActive) "ACTIVE" else "no"}")
        appendLine("Workout streak: ${s.workoutStreakDays} day(s)")
        appendLine("This week: ${s.workoutsThisWeek}/${s.sessionsPerWeekTarget} planned sessions done")
        if (s.weightKg > 0f) appendLine("Current weight: ${s.weightKg.toInt()} kg")
    }
}
