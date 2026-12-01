package com.example.kinetic

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.util.*

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getDatabase(application)
    private val syncRepo = SyncRepository(db, NetworkClient.api, PreferencesManager(application, UserProfileManager(application)))
    private val antrenamentRepo = AntrenamentRepository(db, syncRepo)
    private val socialRepo = SocialRepository(db)
    private val streakManager = StreakManager(db)
    private val badgeEngine = BadgeEngine(db)
    private val featureFlagRepo = FeatureFlagRepository(db)
    private val exerciseSeeder = ExerciseSeeder(db)

    private val _workouts = MutableStateFlow<List<AntrenamentEntity>>(emptyList())
    val workouts: StateFlow<List<AntrenamentEntity>> = _workouts

    private val _exercises = MutableStateFlow<List<ExerciseDefinitionEntity>>(emptyList())
    val exercises: StateFlow<List<ExerciseDefinitionEntity>> = _exercises

    private val _exerciseHistory = MutableStateFlow<List<ExercitiuEntity>>(emptyList())
    val exerciseHistory: StateFlow<List<ExercitiuEntity>> = _exerciseHistory

    private val _bestSet = MutableStateFlow<ExercitiuEntity?>(null)
    val bestSet: StateFlow<ExercitiuEntity?> = _bestSet

    private val _exerciseSummaries = MutableStateFlow<Map<String, ExerciseSummary>>(emptyMap())
    val exerciseSummaries: StateFlow<Map<String, ExerciseSummary>> = _exerciseSummaries

    /** Ce ai făcut ultima dată pe fiecare exercițiu (ultima sesiune, cea mai grea serie). */
    private val _lastSessions = MutableStateFlow<Map<String, LastExerciseSession>>(emptyMap())
    val lastSessions: StateFlow<Map<String, LastExerciseSession>> = _lastSessions

    private val _personalRecords = MutableStateFlow<List<PersonalRecordEntity>>(emptyList())
    val personalRecords: StateFlow<List<PersonalRecordEntity>> = _personalRecords

    private val _dailyVolume = MutableStateFlow(0.0)
    val dailyVolume: StateFlow<Double> = _dailyVolume

    private val _weeklyVolume = MutableStateFlow(0.0)
    val weeklyVolume: StateFlow<Double> = _weeklyVolume

    private val _mostFrequentExercise = MutableStateFlow<String?>(null)
    val mostFrequentExercise: StateFlow<String?> = _mostFrequentExercise

    private val _weeklyTotalWeight = MutableStateFlow(0.0)
    val weeklyTotalWeight: StateFlow<Double> = _weeklyTotalWeight

    private val _monthlyVolume = MutableStateFlow(0.0)
    val monthlyVolume: StateFlow<Double> = _monthlyVolume

    private val _workoutExercises = MutableStateFlow<List<ExercitiuEntity>>(emptyList())
    val workoutExercises: StateFlow<List<ExercitiuEntity>> = _workoutExercises

    private val _todayWorkout = MutableStateFlow<TodayWorkout?>(null)
    val todayWorkout: StateFlow<TodayWorkout?> = _todayWorkout

    private val _debugInfo = MutableStateFlow("Se incarca...")
    val debugInfo: StateFlow<String> = _debugInfo

    init {
        viewModelScope.launch {
            exerciseSeeder.seedIfEmpty()
            badgeEngine.seedBadges()
            seedFeatureFlags()
        }
        // React to account switches: re-seed and reload data for the new user
        viewModelScope.launch {
            CurrentUserProvider.getInstance().currentUserId
                .collect { uid ->
                    loadWorkouts(uid)
                    loadExercises()
                    computeVolumes(uid)
                    loadPersonalRecords(uid)
                }
        }
    }

    private suspend fun seedFeatureFlags() {
        val flags = listOf("social", "gamification", "leaderboard", "advanced_charts", "csv_import", "custom_templates", "dark_mode", "multi_lang", "subscription")
        flags.forEach { featureFlagRepo.setFlag(it, true) }
    }

    fun loadWorkouts(userId: String) {
        viewModelScope.launch {
            _workouts.value = antrenamentRepo.getAntrenamente(userId)
        }
    }

    fun loadExercises() {
        viewModelScope.launch {
            _exercises.value = antrenamentRepo.getAllExercises()
        }
    }

    fun saveWorkout(userId: String, session: TrainingSession, notes: String = "", durationMs: Long = 0L) {
        viewModelScope.launch {
            antrenamentRepo.saveAntrenament(userId, session, notes, durationMs)
            streakManager.recordWorkout(userId)
            badgeEngine.checkAndAward(userId)
            loadWorkouts(userId)
            loadExercises()
            computeVolumes(userId)
            loadPersonalRecords(userId)
        }
    }

    fun deleteWorkout(antrenamentId: Long, userId: String) {
        viewModelScope.launch {
            antrenamentRepo.deleteAntrenament(antrenamentId)
            loadWorkouts(userId)
            computeVolumes(userId)
        }
    }

    fun loadExerciseHistory(userId: String, exerciseName: String) {
        viewModelScope.launch {
            _exerciseHistory.value = antrenamentRepo.getExerciseHistory(userId, exerciseName)
            _bestSet.value = antrenamentRepo.getBestSet(userId, exerciseName)
        }
    }

    fun loadPersonalRecords(userId: String) {
        viewModelScope.launch {
            _personalRecords.value = antrenamentRepo.getPersonalRecordsSorted(userId)
        }
    }

    fun computeVolumes(userId: String) {
        viewModelScope.launch {
            val cal = Calendar.getInstance()
            cal.set(Calendar.HOUR_OF_DAY, 0)
            cal.set(Calendar.MINUTE, 0)
            cal.set(Calendar.SECOND, 0)
            cal.set(Calendar.MILLISECOND, 0)
            val dayStart = cal.timeInMillis
            cal.add(Calendar.DAY_OF_YEAR, 1)
            val dayEnd = cal.timeInMillis

            cal.timeInMillis = dayStart
            cal.set(Calendar.DAY_OF_WEEK, cal.firstDayOfWeek)
            val weekStart = cal.timeInMillis
            cal.add(Calendar.WEEK_OF_YEAR, 1)
            val weekEnd = cal.timeInMillis

            cal.timeInMillis = dayStart
            cal.set(Calendar.DAY_OF_MONTH, 1)
            val monthStart = cal.timeInMillis
            cal.add(Calendar.MONTH, 1)
            val monthEnd = cal.timeInMillis

            _dailyVolume.value = antrenamentRepo.getTotalVolume(userId, dayStart, dayEnd)
            val weeklyVol = antrenamentRepo.getTotalVolume(userId, weekStart, weekEnd)
            _weeklyVolume.value = weeklyVol
            _weeklyTotalWeight.value = weeklyVol
            _monthlyVolume.value = antrenamentRepo.getTotalVolume(userId, monthStart, monthEnd)

            val mostFrequent = antrenamentRepo.getMostFrequentExercise(userId, weekStart, weekEnd)
            _mostFrequentExercise.value = mostFrequent?.numeExercitiu
        }
    }

    fun addCustomExercise(name: String, group: String) {
        viewModelScope.launch {
            antrenamentRepo.addCustomExercise(name, group)
            loadExercises()
        }
    }

    fun toggleFavorite(name: String, userId: String = "", group: String = "") {
        viewModelScope.launch {
            antrenamentRepo.toggleFavorite(name, userId, group)
            loadExercises()
        }
    }

    fun loadWorkoutExercises(antrenamentId: Long) {
        viewModelScope.launch {
            _workoutExercises.value = antrenamentRepo.getExercitii(antrenamentId)
        }
    }

    fun updateExerciseSet(exerciseId: Long, weight: Double, reps: Int) {
        viewModelScope.launch {
            antrenamentRepo.updateExerciseSet(exerciseId, weight, reps)
        }
    }

    fun deleteExerciseSet(exerciseId: Long) {
        viewModelScope.launch {
            antrenamentRepo.deleteExerciseSet(exerciseId)
        }
    }

    fun updateWorkoutNotes(antrenamentId: Long, notes: String) {
        viewModelScope.launch {
            antrenamentRepo.updateWorkoutNotes(antrenamentId, notes)
        }
    }

    fun updateExerciseNotes(exerciseId: Long, notes: String) {
        viewModelScope.launch {
            antrenamentRepo.updateExerciseNotes(exerciseId, notes)
        }
    }

    fun createPost(userId: String, content: String) {
        viewModelScope.launch {
            socialRepo.createPost(userId, content)
        }
    }

    // ========== Simple callback-style methods for dark-theme UI ==========

    fun getExercitiiPentruGrupa(userId: String, grupa: String, callback: (List<ExerciseListItem>) -> Unit) {
        viewModelScope.launch {
            val result = antrenamentRepo.getExercitiiPentruGrupaSimple(userId, grupa)
            callback(result)
        }
    }

    fun adaugaExercitiuCustom(userId: String, grupa: String, nume: String, callback: () -> Unit) {
        viewModelScope.launch {
            antrenamentRepo.adaugaExercitiuCustom(userId, grupa, nume)
            callback()
        }
    }

    fun setFavorite(userId: String, grupa: String, numeExercitiu: String, isFavorite: Boolean, callback: () -> Unit) {
        viewModelScope.launch {
            antrenamentRepo.setFavoriteSimple(userId, grupa, numeExercitiu, isFavorite)
            callback()
        }
    }

    fun getFavoriteExercises(userId: String, callback: (Map<String, List<ExerciseListItem>>) -> Unit) {
        viewModelScope.launch {
            val result = antrenamentRepo.getFavoriteExercises(userId)
            callback(result)
        }
    }

    fun salveazaAntrenament(userId: String, grupaMusculara: String, numeExercitiu: String, seturi: List<SetEntry>, note: String, durationMs: Long = 0L, callback: (Boolean) -> Unit) {
        viewModelScope.launch {
            val isNewPR = antrenamentRepo.salveazaAntrenamentSimple(userId, grupaMusculara, numeExercitiu, seturi, note, durationMs)
            callback(isNewPR)
        }
    }

    fun getIstoricExercitiu(userId: String, exerciseName: String, callback: (List<ExercitiuEntity>) -> Unit) {
        viewModelScope.launch {
            val result = antrenamentRepo.getIstoricExercitiu(userId, exerciseName)
            callback(result)
        }
    }

    fun getIstoricCuDate(userId: String, exerciseName: String, callback: (List<ExerciseWithDate>) -> Unit) {
        viewModelScope.launch {
            val result = antrenamentRepo.getIstoricCuDate(userId, exerciseName)
            callback(result)
        }
    }

    fun getStatisticiExercitiu(userId: String, exerciseName: String, callback: (ExerciseStats) -> Unit) {
        viewModelScope.launch {
            val result = antrenamentRepo.getStatisticiExercitiu(userId, exerciseName)
            callback(result)
        }
    }

    fun getOneRmTrend(userId: String, exerciseName: String, callback: (List<Pair<Long, Double>>) -> Unit) {
        viewModelScope.launch {
            val result = antrenamentRepo.getOneRmTrend(userId, exerciseName)
            callback(result)
        }
    }

    fun getVolumeSummary(userId: String, callback: (VolumeSummary) -> Unit) {
        viewModelScope.launch {
            val result = antrenamentRepo.getVolumeSummary(userId)
            callback(result)
        }
    }

    fun getRecuperareMusculara(userId: String, grupa: String, callback: (Double) -> Unit) {
        viewModelScope.launch {
            val result = antrenamentRepo.getRecuperareMusculara(userId, grupa)
            callback(result)
        }
    }

    fun getToateRecuperarile(userId: String, callback: (List<Pair<String, Double>>) -> Unit) {
        viewModelScope.launch {
            val result = antrenamentRepo.getToateRecuperarile(userId)
            callback(result)
        }
    }

    fun incarcaUltimulAntrenament(userId: String, exerciseName: String, callback: (List<SetEntry>) -> Unit) {
        viewModelScope.launch {
            val result = antrenamentRepo.incarcaUltimulAntrenament(userId, exerciseName)
            callback(result)
        }
    }

    fun updateSet(updated: ExercitiuEntity, callback: () -> Unit) {
        viewModelScope.launch {
            antrenamentRepo.updateSetSimple(updated)
            callback()
        }
    }

    fun deleteSet(set: ExercitiuEntity, callback: () -> Unit) {
        viewModelScope.launch {
            antrenamentRepo.deleteSetSimple(set)
            callback()
        }
    }

    /** Șterge un set din istoric și întoarce ce e nevoie ca UNDO să-l poată readăuga. */
    fun deleteHistorySet(set: ExercitiuEntity, callback: (DeletedSetUndo?) -> Unit) {
        viewModelScope.launch {
            val snapshot = antrenamentRepo.snapshotForDelete(set)
            antrenamentRepo.deleteSetSimple(set)
            callback(snapshot)
        }
    }

    fun restoreHistorySet(deleted: DeletedSetUndo, callback: () -> Unit) {
        viewModelScope.launch {
            antrenamentRepo.restoreDeletedSet(deleted)
            callback()
        }
    }

    fun getProgresLunar(userId: String, exerciseName: String, callback: (List<ProgresLunar>) -> Unit) {
        viewModelScope.launch {
            val result = antrenamentRepo.getProgresLunar(userId, exerciseName)
            callback(result)
        }
    }

    fun loadExerciseSummaries(userId: String, exerciseNames: List<String>) {
        viewModelScope.launch {
            val result = antrenamentRepo.getExerciseSummaries(userId, exerciseNames)
            _exerciseSummaries.value = _exerciseSummaries.value + result
        }
    }

    fun loadLastSessions(userId: String, exerciseNames: List<String>) {
        viewModelScope.launch {
            val result = antrenamentRepo.getLastSessions(userId, exerciseNames)
            if (result.isNotEmpty()) _lastSessions.value = _lastSessions.value + result
        }
    }

    fun computeTodayWorkout(preferencesManager: PreferencesManager) {
        // Auto-expire the deload once its end date passes, so the dashboard/workout
        // don't stay in deload mode forever if the user never reopens the Rest Days page.
        if (preferencesManager.isDeloadActive()) {
            val endDate = preferencesManager.getDeloadEndDate()
            if (endDate > 0 && System.currentTimeMillis() > endDate) {
                preferencesManager.setDeloadActive(false)
                preferencesManager.setDeloadStartDate(0L)
                preferencesManager.setDeloadEndDate(0L)
                preferencesManager.setDeloadReason("")
            }
        }
        val profile = preferencesManager.getOnboardingProfile()
        val startDate = preferencesManager.getWorkoutStartDate()
        val isDeloadActive = preferencesManager.isDeloadActive()
        val deloadFactor = preferencesManager.getDeloadReductionFactor()
        // Starea aleasă azi în „How do you feel” modelează volumul antrenamentului.
        val mood = preferencesManager.getTodayMood()
        val workout = WorkoutCycleGenerator.buildTodayWorkout(profile, startDate, isDeloadActive, deloadFactor, mood)

        val debug = buildString {
            appendLine("=== DEBUG ===")
            appendLine("azi: ${LocalDate.now()}")
            appendLine("startDate: $startDate")
            appendLine("zile/sapt: ${profile.sessionsPerWeek}")
            appendLine("grupe: ${profile.selectedGroups}")
            appendLine("onboarding: ${preferencesManager.isOnboardingComplete()}")
            appendLine("dayInCycle: ${workout.dayInCycle}")
            appendLine("dayType: ${workout.dayType}")
            appendLine("muscleGroups: ${workout.muscleGroups}")
            appendLine("exercises: ${workout.exercises.size}")
            appendLine("deloadActive: $isDeloadActive")
            appendLine("mood: $mood")
        }
        _debugInfo.value = debug
        _todayWorkout.value = workout
    }

    fun refreshTodayWorkout(preferencesManager: PreferencesManager) {
        computeTodayWorkout(preferencesManager)
    }

    companion object {
        private val recoveryHoursMap = mapOf(
            "Abdomen" to 48L,
            "Biceps" to 24L,
            "Triceps" to 48L,
            "Umeri" to 48L,
            "Piept" to 48L,
            "Spate" to 48L,
            "Picioare" to 48L,
            "Fese" to 48L,
            "Gambe" to 24L,
            "Antebrate" to 24L,
            "Gat & Trapezi" to 48L
        )

        fun calculeazaTimpRamas(level: Double, grupa: String): Long {
            if (level <= 0.05) return 0
            val hours = recoveryHoursMap[grupa] ?: 48L
            val recoveryMs = hours * 3_600_000
            return (level * recoveryMs).toLong()
        }
    }
}
