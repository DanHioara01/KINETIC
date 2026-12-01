package com.example.kinetic

import java.util.Calendar
import com.example.kinetic.shared.epleyOneRm
import com.example.kinetic.shared.exerciseIdFor

/** Ce a fost șters din istoric, ca UNDO să poată readăuga setul în aceeași sesiune. */
data class DeletedSetUndo(val set: ExercitiuEntity, val workout: AntrenamentEntity?)

class AntrenamentRepository(private val db: AppDatabase, private val syncRepo: SyncRepository? = null) {

    suspend fun saveAntrenament(userId: String, session: TrainingSession, notes: String = "", durationMs: Long = 0L): Long {
        val totalWeight = session.exercitii.sumOf { ex ->
            ex.seturi.sumOf { it.greutateKg * it.repetari }
        }

        val entries = mutableListOf<ExercitiuEntity>()
        val exercises = session.exercitii.map { ex ->
            val volume = ex.seturi.sumOf { it.greutateKg * it.repetari }
            val bestSet = ex.seturi.maxByOrNull { it.greutateKg }
            val setEntities = ex.seturi.mapIndexed { idx, set ->
                ExercitiuEntity(
                    antrenamentId = 0,
                    numeExercitiu = ex.numeExercitiu,
                    exerciseId = exerciseIdFor(ex.numeExercitiu),
                    setIndex = idx,
                    greutateKg = set.greutateKg,
                    repetari = set.repetari,
                    setType = set.setType,
                    rpe = set.rpe,
                    notes = ex.notes,
                    createdAt = session.data,
                    updatedAt = System.currentTimeMillis()
                )
            }
            Triple(ex, setEntities, bestSet)
        }

        val antrenamentId: Long
        // Cheia canonică a grupei — variantele afișate (ex. "Neck & Traps") nu trebuie
        // să ajungă în DB, altfel Stats ar arăta dubluri.
        val canonicalGroup = normalizeMuscleGroupKey(session.grupaMusculara)
        if (syncRepo != null) {
            antrenamentId = syncRepo.saveAntrenament(
                AntrenamentEntity(userId = userId, grupaMusculara = canonicalGroup, data = session.data, totalWeight = totalWeight, notes = notes, durationMs = durationMs, updatedAt = System.currentTimeMillis()),
                exercises.flatMap { it.second }
            )
        } else {
            antrenamentId = db.antrenamentDao().insert(
                AntrenamentEntity(userId = userId, grupaMusculara = canonicalGroup, data = session.data, totalWeight = totalWeight, notes = notes, durationMs = durationMs, updatedAt = System.currentTimeMillis())
            )
            db.exercitiuDao().insertAll(exercises.flatMap { it.second })
        }

        for ((ex, _, bestSet) in exercises) {
            if (bestSet != null) {
                val volume = ex.seturi.sumOf { it.greutateKg * it.repetari }
                val existingPr = db.personalRecordDao().getBest(userId, ex.numeExercitiu)
                if (existingPr == null || bestSet.greutateKg > existingPr.weight) {
                    val pr = PersonalRecordEntity(
                        userId = userId,
                        exerciseName = ex.numeExercitiu,
                        exerciseId = exerciseIdFor(ex.numeExercitiu),
                        weight = bestSet.greutateKg,
                        reps = bestSet.repetari,
                        volume = volume,
                        date = System.currentTimeMillis(),
                        updatedAt = System.currentTimeMillis()
                    )
                    if (syncRepo != null) {
                        syncRepo.savePersonalRecord(pr)
                    } else {
                        db.personalRecordDao().upsert(pr)
                    }
                }
            }
            db.exerciseDefinitionDao().incrementUsage(ex.numeExercitiu)
        }

        val totalSets = session.exercitii.sumOf { it.seturi.size }
        updateMuscleRecovery(userId, session.grupaMusculara, totalSets)

        // Sincronizează statisticile cu backend-ul, ca utilizatorul să apară imediat
        // în leaderboard cu volumul și numărul real de antrenamente.
        try {
            val totalVolume = db.antrenamentDao().sumVolumeForUser(userId)
            val workoutCount = db.antrenamentDao().countForUser(userId)
            SocialRepository(db).syncVolumeToFirestore(userId, totalVolume, workoutCount)
        } catch (_: Exception) {}



        return antrenamentId
    }

    suspend fun getAntrenamente(userId: String): List<AntrenamentEntity> {
        return db.antrenamentDao().getAllForUser(userId)
    }

    suspend fun getExercitii(antrenamentId: Long): List<ExercitiuEntity> {
        return db.exercitiuDao().getForAntrenament(antrenamentId)
    }

    suspend fun deleteAntrenament(antrenamentId: Long) {
        db.exercitiuDao().deleteForAntrenament(antrenamentId)
        db.antrenamentDao().deleteById(antrenamentId)
    }

    suspend fun getAllExercises(): List<ExerciseDefinitionEntity> {
        return db.exerciseDefinitionDao().getAll()
    }

    suspend fun getExercisesByGroup(group: String): List<ExerciseDefinitionEntity> {
        return db.exerciseDefinitionDao().getByGroup(group)
    }

    suspend fun getExerciseHistory(userId: String, exerciseName: String): List<ExercitiuEntity> {
        return db.exercitiuDao().getHistoryForExercise(userId, exerciseName, exerciseIdFor(exerciseName))
    }

    suspend fun getBestSet(userId: String, exerciseName: String): ExercitiuEntity? {
        return db.exercitiuDao().getBestSetForExercise(userId, exerciseName)
    }

    suspend fun getAllPersonalRecords(userId: String): List<PersonalRecordEntity> {
        return db.personalRecordDao().getAllForUser(userId)
    }

    suspend fun getPersonalRecordsSorted(userId: String): List<PersonalRecordEntity> {
        return db.personalRecordDao().getAllSortedByWeight(userId)
    }

    suspend fun getTotalVolume(userId: String, startTime: Long, endTime: Long): Double {
        return db.antrenamentDao().getTotalVolume(userId, startTime, endTime) ?: 0.0
    }

    suspend fun getMostFrequentExercise(userId: String, startTime: Long, endTime: Long): MostFrequentExercise? {
        return db.exercitiuDao().getMostFrequentExercise(userId, startTime, endTime)
    }

    suspend fun getWorkoutsInPeriod(userId: String, startTime: Long, endTime: Long): List<AntrenamentEntity> {
        return db.antrenamentDao().getWorkoutsInPeriod(userId, startTime, endTime)
    }

    suspend fun addCustomExercise(name: String, group: String) {
        db.exerciseDefinitionDao().upsert(
            ExerciseDefinitionEntity(name = name, group = group, isDefault = false, updatedAt = System.currentTimeMillis())
        )
    }

    suspend fun toggleFavorite(name: String, userId: String = "", group: String = "") {
        if (userId.isNotBlank()) {
            val existing = db.exerciseMetadataDao().getByName(userId, name)
            val isFav = !(existing?.isFavorite ?: false)
            val metadata = if (existing != null) {
                existing.copy(isFavorite = isFav)
            } else {
                ExerciseMetadataEntity(exerciseName = name, userId = userId, exerciseId = exerciseIdFor(name), grupaMusculara = group, isFavorite = isFav, updatedAt = System.currentTimeMillis())
            }
            db.exerciseMetadataDao().upsert(metadata)
        } else {
            val exercise = db.exerciseDefinitionDao().getByName(name)
            if (exercise != null) {
                db.exerciseDefinitionDao().setFavorite(name, !exercise.isFavorite)
            }
        }
    }

    suspend fun updateWorkoutNotes(antrenamentId: Long, notes: String) {
        val antrenament = db.antrenamentDao().getById(antrenamentId)
        if (antrenament != null) {
            db.antrenamentDao().update(antrenament.copy(notes = notes))
        }
    }

    suspend fun updateExerciseNotes(exerciseId: Long, notes: String) {
        val exercise = db.exercitiuDao().getById(exerciseId) ?: return
        db.exercitiuDao().update(exercise.copy(notes = notes))
    }

    suspend fun deleteExerciseSet(exerciseId: Long) {
        val exercise = db.exercitiuDao().getById(exerciseId) ?: return
        db.exercitiuDao().delete(exercise)
    }

    suspend fun updateExerciseSet(exerciseId: Long, weight: Double, reps: Int) {
        val exercise = db.exercitiuDao().getById(exerciseId) ?: return
        db.exercitiuDao().update(exercise.copy(greutateKg = weight, repetari = reps))
    }

    // ========== Simple callback-style methods for dark-theme UI ==========

    suspend fun getExercitiiPentruGrupaSimple(userId: String, grupa: String): List<ExerciseListItem> {
        val dbExercises = db.exerciseDefinitionDao().getByGroup(grupa)
        val dbExMap = dbExercises.associateBy { it.name }
        val metadata = db.exerciseMetadataDao().getByGroup(userId, grupa)
        val metaMap = metadata.associateBy { it.exerciseName }

        val hardcoded = DataProvider.getDeduplicatedExercises(grupa)
        val customFromMeta = metadata.filter { it.isCustom }

        val allItems = mutableListOf<ExerciseListItem>()
        hardcoded.forEach { ex ->
            val meta = metaMap[ex.name]
            val equipment = dbExMap[ex.name]?.equipment?.ifBlank { ex.equipment } ?: ex.equipment
            allItems.add(ExerciseListItem(ex, isFavorite = meta?.isFavorite ?: false, equipment = equipment))
        }
        customFromMeta.forEach { me ->
            if (hardcoded.none { it.name == me.exerciseName }) {
                val equipment = dbExMap[me.exerciseName]?.equipment ?: ""
                allItems.add(
                    ExerciseListItem(
                        ExerciseDefinition(me.exerciseName, me.grupaMusculara),
                        isFavorite = me.isFavorite,
                        isCustom = true,
                        equipment = equipment
                    )
                )
            }
        }
        return allItems.sortedByDescending { it.isFavorite }
    }

    suspend fun adaugaExercitiuCustom(userId: String, grupa: String, nume: String) {
        val existing = db.exerciseMetadataDao().getByName(userId, nume)
        val metadata = if (existing == null) {
            ExerciseMetadataEntity(exerciseName = nume, userId = userId, exerciseId = exerciseIdFor(nume), grupaMusculara = grupa, isFavorite = false, isCustom = true, updatedAt = System.currentTimeMillis())
        } else {
            existing
        }
        if (syncRepo != null) {
            syncRepo.saveExerciseMetadata(metadata)
        } else {
            db.exerciseMetadataDao().upsert(metadata)
        }
    }

    suspend fun setFavoriteSimple(userId: String, grupa: String, numeExercitiu: String, isFavorite: Boolean) {
        val existing = db.exerciseMetadataDao().getByName(userId, numeExercitiu)
        val metadata = if (existing != null) {
            existing.copy(isFavorite = isFavorite)
        } else {
            ExerciseMetadataEntity(exerciseName = numeExercitiu, userId = userId, exerciseId = exerciseIdFor(numeExercitiu), grupaMusculara = grupa, isFavorite = isFavorite, updatedAt = System.currentTimeMillis())
        }
        if (syncRepo != null) {
            syncRepo.saveExerciseMetadata(metadata)
        } else {
            db.exerciseMetadataDao().upsert(metadata)
        }
    }

    suspend fun getFavoriteExercises(userId: String): Map<String, List<ExerciseListItem>> {
        val favorites = db.exerciseMetadataDao().getFavorites(userId)
        val grouped = mutableMapOf<String, MutableList<ExerciseListItem>>()
        for (meta in favorites) {
            val dbExercise = db.exerciseDefinitionDao().getByName(meta.exerciseName)
            val equipment = dbExercise?.equipment ?: ""
            val item = ExerciseListItem(
                exercise = ExerciseDefinition(meta.exerciseName, meta.grupaMusculara, equipment),
                isFavorite = true,
                isCustom = meta.isCustom,
                equipment = equipment
            )
            grouped.getOrPut(meta.grupaMusculara) { mutableListOf() }.add(item)
        }
        return grouped.toSortedMap()
    }

    /**
     * Înregistrează durata cronometrului de sesiune (butonul START/STOP din
     * Today's Workout). Acumulează în ultimul rând de azi fără seturi;
     * altfel creează un rând nou de sesiune (fără volum, fără PR-uri).
     */
    suspend fun recordSessionDuration(userId: String, grupaMusculara: String, dayStartMs: Long, startMs: Long, elapsedMs: Long) {
        val rows = db.antrenamentDao().getWorkoutsInPeriod(userId, dayStartMs, System.currentTimeMillis())
        val counts = if (rows.isNotEmpty()) db.exercitiuDao().getSetCountsForWorkouts(rows.map { it.id }) else emptyList()
        val emptyToday = rows.filter { r -> (counts.find { it.antrenamentId == r.id }?.cnt ?: 0) == 0 }
        val target = emptyToday.maxByOrNull { it.data }
        if (target != null) {
            val updated = target.copy(durationMs = target.durationMs + elapsedMs, updatedAt = System.currentTimeMillis())
            db.antrenamentDao().update(updated)
            if (syncRepo != null && updated.syncUuid.isNotEmpty()) {
                syncRepo.pushAntrenamentMeta(updated)
            }
        } else {
            val entity = AntrenamentEntity(userId = userId, grupaMusculara = normalizeMuscleGroupKey(grupaMusculara), data = startMs, totalWeight = 0.0, notes = "", durationMs = elapsedMs, updatedAt = System.currentTimeMillis())
            if (syncRepo != null) {
                syncRepo.saveAntrenament(entity, emptyList())
            } else {
                db.antrenamentDao().insert(entity)
            }
        }
    }

    suspend fun salveazaAntrenamentSimple(userId: String, grupaMusculara: String, numeExercitiu: String, seturi: List<SetEntry>, note: String, durationMs: Long = 0L, recordChallenge: Boolean = true): Boolean {
        val totalWeight = seturi.sumOf { it.greutateKg * it.repetari }
        val now = System.currentTimeMillis()
        val entries = seturi.mapIndexed { idx, set ->
            ExercitiuEntity(antrenamentId = 0, numeExercitiu = numeExercitiu, exerciseId = exerciseIdFor(numeExercitiu), setIndex = idx, greutateKg = set.greutateKg, repetari = set.repetari, setType = set.setType, rpe = set.rpe, notes = note, createdAt = now, updatedAt = now)
        }
        // Cea mai bună serie înainte de salvare — citită înainte de insert, altfel
        // seturile tocmai salvate ar apărea ele însele ca record existent.
        val previousBest = db.exercitiuDao()
            .getHistoryForExercise(userId, numeExercitiu, exerciseIdFor(numeExercitiu))
            .maxWithOrNull(compareBy({ it.greutateKg }, { it.repetari }))
        val antrenamentId: Long
        val canonicalGroup = normalizeMuscleGroupKey(grupaMusculara)
        if (syncRepo != null) {
            antrenamentId = syncRepo.saveAntrenament(
                AntrenamentEntity(userId = userId, grupaMusculara = canonicalGroup, data = System.currentTimeMillis(), totalWeight = totalWeight, notes = note, durationMs = durationMs, updatedAt = System.currentTimeMillis()),
                entries
            )
        } else {
            antrenamentId = db.antrenamentDao().insert(
                AntrenamentEntity(userId = userId, grupaMusculara = canonicalGroup, data = System.currentTimeMillis(), totalWeight = totalWeight, notes = note, durationMs = durationMs, updatedAt = System.currentTimeMillis())
            )
            // FK antrenamentId → antrenamente.id: seturile trebuie legate de rândul
            // abia inserat. Cu antrenamentId = 0, insertAll arunca
            // SQLiteConstraintException și restul funcției (inclusiv numărarea la
            // provocare) nu se mai executa.
            db.exercitiuDao().insertAll(entries.map { it.copy(antrenamentId = antrenamentId) })
        }

        // PR = cea mai grea serie, iar la greutate egală cea cu mai multe repetări.
        // Aceeași regulă ca linia „PR 50×10" din ecranul de exercițiu (istoric), ca
        // dialogul „NEW PR!" să nu contrazică ce se vede sub rând.
        val bestSet = seturi.maxWithOrNull(compareBy({ it.greutateKg }, { it.repetari }))
        var isNewPR = false
        if (bestSet != null) {
            val volume = seturi.sumOf { it.greutateKg * it.repetari }
            val existingPr = db.personalRecordDao().getBest(userId, numeExercitiu)
            // Recordul curent = cel mai bun dintre tabela de PR-uri și istoricul
            // exercițiului; tabela poate să nu aibă încă rând pentru exercițiu.
            val previousRef = listOfNotNull(
                existingPr?.let { it.weight to it.reps },
                previousBest?.let { it.greutateKg to it.repetari }
            ).maxWithOrNull(compareBy({ it.first }, { it.second }))
            val beatsPrevious = previousRef == null ||
                bestSet.greutateKg > previousRef.first ||
                (bestSet.greutateKg == previousRef.first && bestSet.repetari > previousRef.second)
            if (beatsPrevious) {
                val pr = PersonalRecordEntity(userId = userId, exerciseName = numeExercitiu, weight = bestSet.greutateKg, reps = bestSet.repetari, volume = volume, date = System.currentTimeMillis(), updatedAt = System.currentTimeMillis())
                if (syncRepo != null) {
                    syncRepo.savePersonalRecord(pr)
                } else {
                    db.personalRecordDao().upsert(pr)
                }
                isNewPR = true
            }
        }
        db.exerciseDefinitionDao().incrementUsage(numeExercitiu)

        val lastSet = seturi.lastOrNull()
        if (lastSet != null) {
            updateMuscleRecovery(userId, grupaMusculara, seturi.size)
        }

        return isNewPR
    }

    suspend fun getIstoricExercitiu(userId: String, exerciseName: String): List<ExercitiuEntity> {
        return db.exercitiuDao().getHistoryForExercise(userId, exerciseName, exerciseIdFor(exerciseName))
    }

    /** Istoric cu data/Ora antrenamentului părinte — pentru afișare + filtre de interval. */
    suspend fun getIstoricCuDate(userId: String, exerciseName: String): List<ExerciseWithDate> {
        return db.exercitiuDao().getHistoryWithDates(userId, exerciseName, exerciseIdFor(exerciseName))
    }

    /** Trend 1RM estimat (Epley) — câte un punct pe antrenament, sortat cronologic. */
    suspend fun getOneRmTrend(userId: String, exerciseName: String): List<Pair<Long, Double>> {
        val historyWithDates = db.exercitiuDao().getHistoryWithDates(userId, exerciseName, exerciseIdFor(exerciseName))
        val byWorkout = historyWithDates.groupBy { it.exercise.antrenamentId }
        return byWorkout.map { (_, sets) ->
            val date = sets.firstOrNull()?.antrenamentData ?: 0L
            val best = sets
                .filter { it.exercise.greutateKg > 0 && it.exercise.repetari in 1..20 }
                .maxByOrNull { epleyOneRm(it.exercise.greutateKg, it.exercise.repetari) }
            date to (best?.let { epleyOneRm(it.exercise.greutateKg, it.exercise.repetari) } ?: 0.0)
        }.sortedBy { it.first }
    }

    suspend fun getStatisticiExercitiu(userId: String, exerciseName: String): ExerciseStats {
        val history = db.exercitiuDao().getHistoryForExercise(userId, exerciseName, exerciseIdFor(exerciseName))
        val maxGreutate = history.maxOfOrNull { it.greutateKg } ?: 0.0
        val maxRepetari = history.maxOfOrNull { it.repetari } ?: 0
        val maxVolumSet = history.maxOfOrNull { it.greutateKg * it.repetari } ?: 0.0
        return ExerciseStats(maxGreutate, maxRepetari, maxVolumSet)
    }

    suspend fun getVolumeSummary(userId: String): VolumeSummary {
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

        val azi = db.antrenamentDao().getTotalVolume(userId, dayStart, dayEnd) ?: 0.0
        val saptamana = db.antrenamentDao().getTotalVolume(userId, weekStart, weekEnd) ?: 0.0
        val luna = db.antrenamentDao().getTotalVolume(userId, monthStart, monthEnd) ?: 0.0
        return VolumeSummary(azi, saptamana, luna)
    }

    suspend fun getRecuperareMusculara(userId: String, grupa: String): Double {
        val entity = db.muscleRecoveryDao().getByGroup(userId, grupa) ?: return 0.0
        val recoveryHours = getRecoveryHoursForGroup(grupa)
        val elapsedMs = System.currentTimeMillis() - entity.lastUpdated
        val recoveryMs = recoveryHours * 3_600_000
        val drain = elapsedMs.toDouble() / recoveryMs
        val decayed = (entity.level - drain).coerceIn(0.0, 1.0)
        // Reset fizic: cand timpul de recovery a trecut, scrie 0 in DB ca bara sa fie 100%
        if (decayed <= 0.0 && entity.level != 0.0) {
            try {
                val reset = MuscleRecoveryEntity(grupaMusculara = grupa, userId = userId, level = 0.0, lastUpdated = System.currentTimeMillis(), updatedAt = System.currentTimeMillis())
                if (syncRepo != null) {
                    syncRepo.saveMuscleRecovery(reset)
                } else {
                    db.muscleRecoveryDao().upsert(reset)
                }
            } catch (_: Exception) { }
        }
        return decayed
    }

    suspend fun getToateRecuperarile(userId: String): List<Pair<String, Double>> {
        val allRecovery = db.muscleRecoveryDao().getAll(userId)
        val now = System.currentTimeMillis()
        val recoveryMap = mutableMapOf<String, Double>()
        val toReset = mutableListOf<MuscleRecoveryEntity>()
        for (entity in allRecovery) {
            // Variantele vechi de nume (ex. "Neck & Traps") se unesc în cheia canonică.
            val canonical = normalizeMuscleGroupKey(entity.grupaMusculara)
            val recoveryHours = getRecoveryHoursForGroup(canonical)
            val elapsedMs = now - entity.lastUpdated
            val recoveryMs = recoveryHours * 3_600_000
            val drain = elapsedMs.toDouble() / recoveryMs
            val decayed = (entity.level - drain).coerceIn(0.0, 1.0)
            // Dacă există mai multe înregistrări pentru aceeași grupă, rămâne nivelul mai obosit.
            recoveryMap[canonical] = maxOf(decayed, recoveryMap[canonical] ?: 0.0)
            if (decayed <= 0.0 && entity.level != 0.0) {
                toReset.add(MuscleRecoveryEntity(grupaMusculara = entity.grupaMusculara, userId = userId, level = 0.0, lastUpdated = now, updatedAt = now))
            }
        }
        // Persistă resetul pentru grupele complet recuperate -> 100% la următoarea citire
        if (toReset.isNotEmpty()) {
            try {
                for (reset in toReset) {
                    if (syncRepo != null) {
                        syncRepo.saveMuscleRecovery(reset)
                    } else {
                        db.muscleRecoveryDao().upsert(reset)
                    }
                }
            } catch (_: Exception) { }
        }
        return DataProvider.grupeMusculare.map { grupa ->
            grupa to (recoveryMap[grupa] ?: 0.0)
        }
    }

    suspend fun updateMuscleRecovery(userId: String, grupa: String, numSets: Int) {
        // Cheia canonică — recuperarea e ținută pe grupele din DataProvider.grupeMusculare.
        val canonical = normalizeMuscleGroupKey(grupa)
        val currentLevel = getRecuperareMusculara(userId, canonical)
        val fatiguePerSet = 0.12
        val newLevel = (currentLevel + numSets * fatiguePerSet).coerceAtMost(1.0)
        val recovery = MuscleRecoveryEntity(grupaMusculara = canonical, userId = userId, level = newLevel, lastUpdated = System.currentTimeMillis(), updatedAt = System.currentTimeMillis())
        if (syncRepo != null) {
            syncRepo.saveMuscleRecovery(recovery)
        } else {
            db.muscleRecoveryDao().upsert(recovery)
        }
    }

    suspend fun incarcaUltimulAntrenament(userId: String, exerciseName: String): List<SetEntry> {
        val history = db.exercitiuDao().getHistoryForExerciseSimple(userId, exerciseName, exerciseIdFor(exerciseName))
        if (history.isEmpty()) return listOf(SetEntry(0.0, 0))

        val latestAntrenamentId = history.firstOrNull()?.antrenamentId ?: return listOf(SetEntry(0.0, 0))
        val latestSets = db.exercitiuDao().getForAntrenament(latestAntrenamentId)
        return latestSets.map { SetEntry(it.greutateKg, it.repetari, it.setType, it.rpe) }
    }

    suspend fun updateSetSimple(updated: ExercitiuEntity) {
        db.exercitiuDao().update(updated)
    }

    suspend fun deleteSetSimple(set: ExercitiuEntity) {
        // Aceeași cale ca ștergerea din Stats: totalWeight-ul sesiunii și PR-ul se
        // recalculează după setul șters, ca să nu rămână totaluri/recorduri umflate.
        val workout = db.antrenamentDao().getById(set.antrenamentId)
        if (workout == null) {
            db.exercitiuDao().delete(set)
            return
        }
        deleteHistorySession(workout.userId, set.numeExercitiu, listOf(set))
    }

    /**
     * Șterge seturile unei sesiuni din istoric și reface ce depindea de ele: totalWeight-ul
     * antrenamentului (rândul dispare dacă nu mai rămâne niciun set) și PR-ul exercițiului,
     * dacă setul șters era chiar recordul.
     */
    suspend fun deleteHistorySession(userId: String, exerciseName: String, sets: List<ExercitiuEntity>) {
        if (sets.isEmpty()) return
        val antrenamentId = sets.first().antrenamentId
        val existingPr = db.personalRecordDao().getBest(userId, exerciseName)
        val deletedWasPr = existingPr != null && sets.any {
            it.greutateKg == existingPr.weight && it.repetari == existingPr.reps
        }
        sets.forEach { db.exercitiuDao().delete(it) }

        val remaining = db.exercitiuDao().getForAntrenament(antrenamentId)
        val workout = db.antrenamentDao().getById(antrenamentId)
        if (workout != null) {
            if (remaining.isEmpty()) {
                // Fără seturi nu mai există volum de raportat; rândul de sesiune dispare.
                db.antrenamentDao().deleteById(antrenamentId)
            } else {
                val total = remaining.sumOf { it.greutateKg * it.repetari }
                if (workout.totalWeight != total) {
                    db.antrenamentDao().update(workout.copy(totalWeight = total, updatedAt = System.currentTimeMillis()))
                }
            }
        }

        if (!deletedWasPr) return
        recomputePersonalRecord(userId, exerciseName)
    }

    /**
     * Recordul se recalculează din istoricul rămas, cu aceeași regulă ca ecranul de exercițiu:
     * greutate, apoi repetări. Folosit după ștergerea unui set și după UNDO-ul ei.
     */
    private suspend fun recomputePersonalRecord(userId: String, exerciseName: String) {
        val existingPr = db.personalRecordDao().getBest(userId, exerciseName)
        val history = db.exercitiuDao().getHistoryForExercise(userId, exerciseName, exerciseIdFor(exerciseName))
        val best = history.maxWithOrNull(compareBy({ it.greutateKg }, { it.repetari }))
        if (best == null) {
            existingPr?.let { db.personalRecordDao().deleteById(it.id) }
            return
        }
        val volume = history.filter { it.antrenamentId == best.antrenamentId }.sumOf { it.greutateKg * it.repetari }
        val date = db.antrenamentDao().getById(best.antrenamentId)?.data ?: System.currentTimeMillis()
        // Se actualizează rândul existent (păstrează id-ul); un upsert cu id = 0 ar lăsa
        // recordul vechi în tabelă.
        val pr = existingPr?.copy(
            weight = best.greutateKg,
            reps = best.repetari,
            volume = volume,
            date = date,
            updatedAt = System.currentTimeMillis()
        ) ?: PersonalRecordEntity(
            userId = userId,
            exerciseName = exerciseName,
            exerciseId = exerciseIdFor(exerciseName),
            weight = best.greutateKg,
            reps = best.repetari,
            volume = volume,
            date = date,
            updatedAt = System.currentTimeMillis()
        )
        db.personalRecordDao().upsert(pr)
    }

    /** Captează sesiunea setului înainte de ștergere, ca UNDO să poată reface și rândul părinte. */
    suspend fun snapshotForDelete(set: ExercitiuEntity): DeletedSetUndo =
        DeletedSetUndo(set, db.antrenamentDao().getById(set.antrenamentId))

    /**
     * Readaugă un set șters din istoric: reface sesiunea dacă a fost ștearsă (era ultimul set),
     * recalculează totalWeight-ul sesiunii și PR-ul exercițiului.
     */
    suspend fun restoreDeletedSet(deleted: DeletedSetUndo) {
        val workoutDao = db.antrenamentDao()
        val setDao = db.exercitiuDao()
        val antrenamentId = deleted.set.antrenamentId
        if (workoutDao.getById(antrenamentId) == null) {
            // Fără rândul părinte inserarea setului ar încălca cheia străină.
            val workout = deleted.workout ?: return
            workoutDao.insert(workout)
        }
        setDao.insert(deleted.set)

        val workout = workoutDao.getById(antrenamentId)
        if (workout != null) {
            val total = setDao.getForAntrenament(antrenamentId).sumOf { it.greutateKg * it.repetari }
            if (workout.totalWeight != total) {
                workoutDao.update(workout.copy(totalWeight = total, updatedAt = System.currentTimeMillis()))
            }
        }
        val userId = workout?.userId ?: deleted.workout?.userId ?: return
        recomputePersonalRecord(userId, deleted.set.numeExercitiu)
    }

    suspend fun getProgresLunar(userId: String, exerciseName: String): List<ProgresLunar> {
        val historyWithDates = db.exercitiuDao().getHistoryWithDates(userId, exerciseName, exerciseIdFor(exerciseName))
        val grouped = mutableMapOf<String, Double>()
        for (item in historyWithDates) {
            val cal = Calendar.getInstance().apply { timeInMillis = item.antrenamentData }
            val monthKey = "%d-%02d".format(cal.get(Calendar.YEAR), cal.get(Calendar.MONTH) + 1)
            val current = grouped[monthKey] ?: 0.0
            if (item.exercise.greutateKg > current) {
                grouped[monthKey] = item.exercise.greutateKg
            }
        }
        return grouped.map { (luna, greutate) -> ProgresLunar(luna, greutate) }.sortedBy { it.luna }
    }

    suspend fun getExerciseSummaries(userId: String, exerciseNames: List<String>): Map<String, ExerciseSummary> {
        if (exerciseNames.isEmpty()) return emptyMap()
        val results = db.exercitiuDao().getSummariesForExercises(userId, exerciseNames)
        return results.associateBy { it.exerciseName }
    }

    /**
     * Ce ai făcut ultima dată pe fiecare exercițiu, pentru afișarea directă în antrenamentul zilei.
     * Dintr-o sesiune se păstrează cea mai grea serie (la bodyweight: cea cu cele mai multe
     * repetări), plus câte serii ai făcut și când a fost — ca să nu mai deschizi istoricul.
     */
    suspend fun getLastSessions(userId: String, exerciseNames: List<String>): Map<String, LastExerciseSession> {
        if (exerciseNames.isEmpty()) return emptyMap()
        val rows = db.exercitiuDao().getLastSessionSets(userId, exerciseNames)
        return com.example.kinetic.shared.lastSessionsFromSets(rows)
    }

    private fun getRecoveryHoursForGroup(grupa: String): Long {
        // Max 48h ca resetul la 100% sa se intample in 1-2 zile
        return when (grupa) {
            "Abdomen" -> 48
            "Biceps" -> 24
            "Triceps" -> 48
            "Umeri" -> 48
            "Piept" -> 48
            "Spate" -> 48
            "Picioare" -> 48
            "Fese" -> 48
            "Gambe" -> 24
            "Antebrate" -> 24
            "Gat & Trapezi" -> 48
            else -> 48
        }
    }

    fun shouldTriggerDeload(userId: String, intervalWeeks: Int): DeloadTrigger? {
        val app = KineticApplication.get() ?: return null
        val prefs = PreferencesManager(app, UserProfileManager(app))
        val lastTs = prefs.getLastDeloadTimestamp()
        if (lastTs == 0L) {
            val startDate = prefs.getWorkoutStartDate()
            val weeksSinceStart = java.time.temporal.ChronoUnit.WEEKS.between(startDate, java.time.LocalDate.now()).toInt()
            if (weeksSinceStart >= intervalWeeks) {
                return DeloadTrigger("auto", System.currentTimeMillis())
            }
            return null
        }
        val weeksSince = weeksSinceLastDeload(userId)
        if (weeksSince >= intervalWeeks) {
            return DeloadTrigger("auto", System.currentTimeMillis())
        }
        return null
    }

    suspend fun getDeloadHistory(userId: String): List<DeloadWeekEntity> {
        return try {
            db.deloadWeekDao().getHistory(userId)
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun getDeloadReason(trigger: DeloadTrigger?): String {
        return trigger?.reason ?: "general"
    }

    suspend fun startDeload(userId: String, reason: String, reductionFactor: Double, durationWeeks: Int = 1): Long {
        val now = System.currentTimeMillis()
        val endDate = now + durationWeeks * 7L * 24 * 60 * 60 * 1000
        val entity = DeloadWeekEntity(
            userId = userId,
            startDate = now,
            endDate = endDate,
            reason = reason,
            reductionFactor = reductionFactor,
            completed = false
        )
        return try {
            db.deloadWeekDao().insert(entity)
        } catch (_: Exception) {
            0L
        }
    }

    suspend fun getActiveDeload(userId: String): DeloadWeekEntity? {
        return try {
            db.deloadWeekDao().getActive(userId)
        } catch (_: Exception) {
            null
        }
    }

    /** Builds the deload preview from the user's real training history (most frequent exercises). */
    suspend fun getDeloadPreview(userId: String, limit: Int = 8, reductionPercent: Int = 35): List<DeloadExerciseReduction> {
        val topExercises = db.exercitiuDao().getMostFrequentExerciseNames(userId, limit).map { it.numeExercitiu }
        if (topExercises.isEmpty()) return emptyList()
        val reductions = mutableListOf<DeloadExerciseReduction>()
        for (ex in topExercises) {
            val history = db.exercitiuDao().getHistoryForExerciseSimple(userId, ex, exerciseIdFor(ex))
            val lastSets = history.take(5)
            if (lastSets.isEmpty()) continue
            val maxWeight = lastSets.maxOfOrNull { it.greutateKg } ?: continue
            val avgReps = lastSets.map { it.repetari }.average().toInt().coerceAtLeast(8)
            val setCount = lastSets.groupBy { it.antrenamentId }.size.coerceIn(3, 5)
            val isCompound = db.exerciseDefinitionDao().getByName(ex)?.group in COMPOUND_GROUPS
            reductions.add(applyDeloadReduction(maxWeight, setCount, avgReps, ex, reductionPercent, isCompound))
        }
        return reductions
    }

    fun applyDeloadReduction(maxWeight: Double, setCount: Int, avgReps: Int, exerciseName: String, reductionPercent: Int = 35, isCompound: Boolean = false): DeloadExerciseReduction {
        val newWeight = maxWeight * (1.0 - reductionPercent / 100.0)
        val newSets = (setCount * 0.6).toInt().coerceAtLeast(2)
        return DeloadExerciseReduction(
            exerciseName = exerciseName,
            originalWeight = maxWeight,
            originalSets = setCount,
            newWeight = newWeight,
            newSets = newSets,
            weightReductionPercent = reductionPercent,
            setsReduction = setCount - newSets,
            isCompound = isCompound
        )
    }

    companion object {
        /** Core muscle groups whose lifts count as compound exercises for the deload badge. */
        private val COMPOUND_GROUPS = setOf("Piept", "Spate", "Picioare", "Umeri")
    }

    fun weeksSinceLastDeload(userId: String): Int {
        val app = KineticApplication.get() ?: return 0
        val prefs = PreferencesManager(app, UserProfileManager(app))
        val lastTs = prefs.getLastDeloadTimestamp()
        val from: java.time.LocalDate = if (lastTs == 0L) {
            // Never deloaded — fall back to training start so the progress bar is meaningful
            prefs.getWorkoutStartDate()
        } else {
            java.time.Instant.ofEpochMilli(lastTs).atZone(java.time.ZoneId.systemDefault()).toLocalDate()
        }
        val weeks = java.time.temporal.ChronoUnit.WEEKS.between(from, java.time.LocalDate.now()).toInt()
        return weeks.coerceAtLeast(0)
    }

    fun getTiredMusclesCount(recoveryMap: Map<String, Double>): Int {
        return recoveryMap.count { it.value > 0.5 }
    }

    fun getAvgRecoveryPercent(recoveryMap: Map<String, Double>): Int {
        if (recoveryMap.isEmpty()) return 100
        val avg = recoveryMap.values.average()
        return ((1.0 - avg) * 100).toInt().coerceIn(0, 100)
    }

    /** Returns (currentWeek, previousWeek) total volume in kg, for deload comparison. */
    suspend fun getWeeklyVolumeComparison(userId: String): Pair<Double, Double> {
        val cal = Calendar.getInstance()
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        val todayStart = cal.timeInMillis
        val thisWeekStart = todayStart - 6L * 24 * 60 * 60 * 1000
        val lastWeekStart = thisWeekStart - 7L * 24 * 60 * 60 * 1000
        val thisWeek = db.antrenamentDao().getTotalVolume(userId, thisWeekStart, todayStart + 24 * 60 * 60 * 1000) ?: 0.0
        val lastWeek = db.antrenamentDao().getTotalVolume(userId, lastWeekStart, thisWeekStart) ?: 0.0
        return thisWeek to lastWeek
    }

    suspend fun endDeload(deloadId: Long) {
        try {
            db.deloadWeekDao().markCompleted(deloadId)
        } catch (_: Exception) { }
    }
}

/** Localized label for a stored deload reason (keys "auto"/"general", legacy English text falls back to raw). */
fun translateDeloadReason(reason: String, strings: Strings): String {
    return when (reason) {
        "auto" -> strings.deloadReasonAuto
        "general", "" -> strings.deloadReasonGeneral
        else -> reason
    }
}
