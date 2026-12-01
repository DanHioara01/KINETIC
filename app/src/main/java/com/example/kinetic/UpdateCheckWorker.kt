package com.example.kinetic

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters

/** Periodic: verifică GitHub Releases și emite notificare de update. */
class UpdateCheckWorker(appContext: Context, params: WorkerParameters) : CoroutineWorker(appContext, params) {
    override suspend fun doWork(): Result {
        val release = try {
            UpdateChecker.checkForUpdate()
        } catch (_: Exception) {
            null
        }
        if (release != null) {
            UpdateNotifier.notifyUpdate(applicationContext, release)
            runCatching {
                MessagesHelper.addUpdateAvailable(
                    AppDatabase.getDatabase(applicationContext).messageDao(),
                    release.tagName
                )
            }
        }
        return Result.success()
    }
}
