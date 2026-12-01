package com.example.kinetic

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.runBlocking
import java.util.Locale

/**
 * Singura notificare de agendă a zilei.
 *
 * Înainte, apa, antrenamentul, pașii și seria își afișau fiecare notificarea ei
 * (plus câte una pentru fiecare memento de hidratare), deci utilizatorul putea
 * primi șase notificări într-o zi. Acum toate cele patru surse apelează [show],
 * care construiește o singură notificare (același ID) cu starea zilei:
 *
 *  - apă: consum / țintă, cu acțiunea rapidă „+250 ml" (fără să deschidă aplicația);
 *  - antrenament: grupele de azi sau zi de odihnă, cu acțiunea către plan;
 *  - pași: consum / țintă;
 *  - serie: zilele consecutive de antrenament.
 *
 * Fiecare apel ulterior *actualizează* notificarea existentă în loc să adauge una
 * nouă, deci numărul de notificări rămâne unul, indiferent câte alarme se declanșează.
 */
object DailyAgendaNotifier {

    const val CHANNEL_ID = "daily_agenda"
    const val NOTIFICATION_ID = 8900
    private const val REQUEST_CONTENT = 8900
    private const val REQUEST_ADD_WATER = 8901
    private const val REQUEST_PLAN = 8902

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val nm = context.getSystemService(NotificationManager::class.java) ?: return
        val name = LanguageManager.getStrings(context).dailyAgendaChannelName.ifBlank { "Daily agenda" }
        val channel = NotificationChannel(CHANNEL_ID, name, NotificationManager.IMPORTANCE_HIGH).apply {
            description = "One daily agenda: water, workout, steps and streak"
            enableVibration(true)
            vibrationPattern = longArrayOf(0, 300, 200, 300)
        }
        nm.createNotificationChannel(channel)
    }

    /** Reconstruiește notificarea de agendă cu datele de acum. */
    fun show(context: Context) {
        ensureChannel(context)
        val strings = LanguageManager.getStrings(context)
        val prefs = PreferencesManager(context, UserProfileManager(context))

        val waterMl = prefs.getTodayWaterMl()
        val waterGoal = prefs.getWaterGoalMl()
        val steps = TodaySteps.resolve(context)
        val streak = currentStreak(context)
        // Același snapshot ca panoul AI: apă, proteină rămasă, grupe obosite.
        // Dacă citirea eșuează, notificarea rămâne pe datele simple de mai jos.
        val todaySnapshot = runCatching {
            runBlocking {
                AiContextBuilder.build(context, prefs.getCurrentUserId(), prefs, AppDatabase.getDatabase(context))
            }
        }.getOrNull()

        val workout = WorkoutCycleGenerator.buildTodayWorkout(
            prefs.getOnboardingProfile(),
            prefs.getWorkoutStartDate(),
            isDeloadActive = prefs.isDeloadActive(),
            deloadReductionFactor = prefs.getDeloadReductionFactor()
        )
        // Repausul marcat manual (Rest Days) trebuie respectat aici ca pe dashboard,
        // altfel notificarea anunță antrenament într-o zi declarată de odihnă.
        val isManualRestDay = runCatching {
            runBlocking {
                val dayStart = java.util.Calendar.getInstance().apply {
                    set(java.util.Calendar.HOUR_OF_DAY, 0)
                    set(java.util.Calendar.MINUTE, 0)
                    set(java.util.Calendar.SECOND, 0)
                    set(java.util.Calendar.MILLISECOND, 0)
                }.timeInMillis
                AppDatabase.getDatabase(context).restDayDao()
                    .getAllForUser(prefs.getCurrentUserId())
                    .any { it.date in dayStart until dayStart + 86400000L }
            }
        }.getOrDefault(false)
        val isTrainingDay = !isManualRestDay &&
            workout.dayType == GymDayType.TRAINING && workout.muscleGroups.isNotEmpty()

        val lines = mutableListOf<String>()
        if (waterGoal > 0) {
            val mark = if (waterMl >= waterGoal) "✅" else "💧"
            lines += "$mark ${fmt(waterMl)} / ${fmt(waterGoal)} ml"
        }
        if (isTrainingDay) {
            val groups = workout.muscleGroups.joinToString(", ") {
                WorkoutCycleGenerator.formatGroupName(it, strings)
            }
            lines += "🏋️ ${strings.todaysWorkout}: $groups"
        } else {
            lines += "🛌 ${strings.restDayMessage}"
            val next = nextSessionPreview(workout)
            val nextGroups = WorkoutCycleGenerator.formatFocusGroups(next.muscleGroups, strings)
            val nextDay = next.date
                ?.format(java.time.format.DateTimeFormatter.ofPattern("EEEE", Locale(LanguageManager.getLanguage())))
                ?.replaceFirstChar { it.uppercase() }
            if (nextDay != null && nextGroups.isNotEmpty()) {
                lines += "↪ ${strings.next.ifBlank { "Next" }}: $nextDay · $nextGroups"
            }
        }
        if (steps.goal > 0) {
            val mark = if (steps.steps >= steps.goal) "✅" else "👟"
            lines += "$mark ${fmt(steps.steps)} / ${fmt(steps.goal)}"
        }
        val proteinGoal = todaySnapshot?.proteinGoalG ?: 0
        if (proteinGoal > 0) {
            val eaten = Math.round(todaySnapshot?.protein ?: 0.0).toInt()
            lines += "🍗 ${strings.proteinLabel}: ${fmt(eaten)} / ${fmt(proteinGoal)} g"
        }
        todaySnapshot?.tiredMuscles?.take(2)?.forEach { (group, pct) ->
            lines += "😴 ${LanguageManager.translateMuscleGroup(group, strings)} $pct%"
        }
        if (streak > 0) {
            lines += "🔥 " + strings.streakTitle.replace("__COUNT__", streak.toString())
        }

        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(strings.dailyAgendaTitle.ifBlank { "Today's agenda" })
            .setContentText(lines.joinToString("  ·  "))
            .setStyle(NotificationCompat.BigTextStyle().bigText(lines.joinToString("\n")))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setDefaults(NotificationCompat.DEFAULT_ALL)
            .setContentIntent(openAppIntent(context))
            .setAutoCancel(true)
            .addAction(0, "+250 ml", addWaterIntent(context))
            .addAction(
                0,
                strings.seeTodaysExercises.ifBlank { "Today's exercises" },
                openPlanIntent(context)
            )

        try {
            NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, builder.build())
        } catch (_: SecurityException) {
        }
    }

    private fun openAppIntent(context: Context): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        return PendingIntent.getActivity(
            context,
            REQUEST_CONTENT,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun openPlanIntent(context: Context): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra("open_today_workout", true)
        }
        return PendingIntent.getActivity(
            context,
            REQUEST_PLAN,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun addWaterIntent(context: Context): PendingIntent {
        val intent = Intent(context, DailyAgendaActionReceiver::class.java).apply {
            action = DailyAgendaActionReceiver.ACTION_ADD_WATER
            putExtra(DailyAgendaActionReceiver.EXTRA_ML, 250)
        }
        return PendingIntent.getBroadcast(
            context,
            REQUEST_ADD_WATER,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    /** Aceeași sursă de serie ca ecranele: tabelul `streaks` din Room. */
    private fun currentStreak(context: Context): Int {
        val userId = try {
            FirebaseAuth.getInstance().currentUser?.uid
        } catch (_: Exception) {
            null
        } ?: return 0
        return try {
            runBlocking { AppDatabase.getDatabase(context).streakDao().getForUser(userId) }
                ?.currentStreak ?: 0
        } catch (_: Exception) {
            0
        }
    }

    private fun fmt(value: Int): String = String.format(Locale.getDefault(), "%,d", value)
}
