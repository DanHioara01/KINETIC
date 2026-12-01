package com.example.kinetic

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Helper to insert system messages into the inbox.
 * Call these from anywhere in the app.
 *
 * Textele sunt localizate în limba aplicației (LanguageManager, citit din
 * AppHolder.context — setat în Application.onCreate, înaintea oricărui
 * receiver/alarmă din proces rece).
 */
object MessagesHelper {

    fun addWorkoutReminder(dao: MessageDao) {
        val s = LanguageManager.getStrings(AppHolder.context ?: return)
        insert(dao, MessageEntity(
            title = s.workoutReminderTitle,
            body = s.workoutReminderText,
            type = "REMINDER",
            timestamp = System.currentTimeMillis()
        ))
    }

    fun addWaterReminder(dao: MessageDao) {
        val s = LanguageManager.getStrings(AppHolder.context ?: return)
        insert(dao, MessageEntity(
            title = s.waterReminderTitle,
            body = s.waterReminderText,
            type = "REMINDER",
            timestamp = System.currentTimeMillis()
        ))
    }

    fun addSyncSuccess(dao: MessageDao) {
        val s = LanguageManager.getStrings(AppHolder.context ?: return)
        insert(dao, MessageEntity(
            title = s.syncCompleteTitle,
            body = s.syncCompleteText,
            type = "SUCCESS",
            timestamp = System.currentTimeMillis()
        ))
    }

    fun addSyncFailed(dao: MessageDao) {
        val s = LanguageManager.getStrings(AppHolder.context ?: return)
        insert(dao, MessageEntity(
            title = s.syncFailedTitle,
            body = s.syncFailedText,
            type = "WARNING",
            timestamp = System.currentTimeMillis()
        ))
    }

    fun addUpdateAvailable(dao: MessageDao, version: String) {
        val s = LanguageManager.getStrings(AppHolder.context ?: return)
        insert(dao, MessageEntity(
            title = s.updateAvailableTitle,
            body = s.updateAvailableText.replace("__VERSION__", version),
            type = "INFO",
            timestamp = System.currentTimeMillis()
        ))
    }

    fun addStreakMessage(dao: MessageDao, count: Int) {
        val s = LanguageManager.getStrings(AppHolder.context ?: return)
        insert(dao, MessageEntity(
            title = s.streakTitle.replace("__COUNT__", count.toString()),
            body = s.streakText.replace("__COUNT__", count.toString()),
            type = "SUCCESS",
            timestamp = System.currentTimeMillis()
        ))
    }

    fun addPersonalRecord(dao: MessageDao, exercise: String, weight: Double) {
        val s = LanguageManager.getStrings(AppHolder.context ?: return)
        insert(dao, MessageEntity(
            title = s.newPrTitle,
            body = s.newPrText
                .replace("__WEIGHT__", weight.toInt().toString())
                .replace("__EXERCISE__", exercise),
            type = "SUCCESS",
            timestamp = System.currentTimeMillis()
        ))
    }

    fun addRestDay(dao: MessageDao) {
        val s = LanguageManager.getStrings(AppHolder.context ?: return)
        insert(dao, MessageEntity(
            title = s.restDayMsgTitle,
            body = s.restDayMsgText,
            type = "INFO",
            timestamp = System.currentTimeMillis()
        ))
    }

    fun addGeneric(dao: MessageDao, title: String, body: String, type: String = "INFO") = insert(dao, MessageEntity(
        title = title, body = body, type = type, timestamp = System.currentTimeMillis()
    ))

    private fun insert(dao: MessageDao, msg: MessageEntity) {
        CoroutineScope(Dispatchers.IO).launch {
            if (dao.count() >= 50) dao.deleteOlderThan(System.currentTimeMillis() - 7L * 24 * 60 * 60 * 1000)
            dao.insert(msg)
        }
    }
}
