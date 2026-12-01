package com.example.kinetic

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat

/** Notificare de sistem când pe GitHub apare o versiune mai nouă a aplicației. */
object UpdateNotifier {
    const val CHANNEL_ID = "app_updates"
    const val NOTIFICATION_ID = 1002
    private const val FALLBACK_URL = "https://github.com/DanHioara01/KINETIC/releases"

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val nm = context.getSystemService(NotificationManager::class.java) ?: return
        val s = LanguageManager.getStrings(context)
        val name = s.kineticChannelName.ifBlank { "KINETIC" }
        nm.createNotificationChannel(
            NotificationChannel(CHANNEL_ID, name, NotificationManager.IMPORTANCE_HIGH).apply {
                enableVibration(true)
                vibrationPattern = longArrayOf(0, 300, 200, 300)
            }
        )
    }

    fun notifyUpdate(context: Context, release: UpdateChecker.LatestRelease) {
        try {
            ensureChannel(context)
            val s = LanguageManager.getStrings(context)
            val title = s.updateAvailableTitle.ifBlank { "Update available" }
            val body = s.updateAvailableText
                .ifBlank { release.name }
                .replace("__VERSION__", release.tagName)
                .ifBlank { release.tagName }
            val url = release.htmlUrl.ifBlank { FALLBACK_URL }
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            val pending = PendingIntent.getActivity(
                context,
                0,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            val notification = NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.stat_sys_download_done)
                .setContentTitle(title)
                .setContentText(body)
                .setStyle(NotificationCompat.BigTextStyle().bigText(body))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setDefaults(NotificationCompat.DEFAULT_ALL)
                .setContentIntent(pending)
                .setAutoCancel(true)
                .build()
            NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
        } catch (_: SecurityException) {
        }
    }
}
