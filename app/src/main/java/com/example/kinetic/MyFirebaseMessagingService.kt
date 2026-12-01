package com.example.kinetic

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MyFirebaseMessagingService : FirebaseMessagingService() {

    companion object {
        private const val CHANNEL_ID = "kinetic_notifications"
    }

    private fun ensureChannel() {
        // Canalele (kinetic_notifications + friend_requests) cu nume în limba aplicației.
        NotificationChannels.ensureAll(this)
    }

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        val userId = UserProfileManager(applicationContext).getOwnUserId()
        if (userId != "local_user") {
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    FirestoreHelper().saveFcmToken(userId)
                } catch (e: Exception) {
                    e.printStackTrace()
                }
                try {
                    NetworkClient.api.upsertUser(mapOf(
                        "id" to userId,
                        "fcmToken" to token
                    ))
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }
    }

    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        super.onMessageReceived(remoteMessage)

        ensureChannel()

        val title = remoteMessage.notification?.title ?: remoteMessage.data["title"] ?: "Kinetic"
        val body = remoteMessage.notification?.body ?: remoteMessage.data["body"] ?: ""
        val type = remoteMessage.data["type"] ?: ""
        val senderName = remoteMessage.data["fromUserName"] ?: ""
        val fromUserId = remoteMessage.data["fromUserId"] ?: ""
        // Push-urile backend sunt data-only: titlul/textul se construiesc localizat aici.
        val s = LanguageManager.getStrings(this)

        when (type) {
            "friend_request" -> {
                val notificationHelper = NotificationHelper(applicationContext)
                notificationHelper.showFriendRequestNotification(
                    targetUserId = UserProfileManager(applicationContext).getOwnUserId(),
                    senderName = senderName.ifEmpty { body }
                )
            }
            "friend_accepted" -> {
                val locTitle = s.friendAcceptedTitle.ifEmpty { title }
                val locBody = s.friendAcceptedText
                    .replace("__NAME__", senderName.ifEmpty { s.athlete })
                    .ifEmpty { body }
                val intent = Intent(this, MainActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                    putExtra("open_friends", true)
                }
                val pendingIntent = PendingIntent.getActivity(
                    this,
                    System.currentTimeMillis().toInt(),
                    intent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                val notification = NotificationCompat.Builder(this, CHANNEL_ID)
                    .setSmallIcon(android.R.drawable.ic_dialog_info)
                    .setContentTitle(locTitle)
                    .setContentText(locBody)
                    .setStyle(NotificationCompat.BigTextStyle().bigText(locBody))
                    .setPriority(NotificationCompat.PRIORITY_HIGH)
                    .setDefaults(NotificationCompat.DEFAULT_ALL)
                    .setVibrate(longArrayOf(0, 300, 200, 300))
                    .setContentIntent(pendingIntent)
                    .setAutoCancel(true)
                    .build()
                try {
                    NotificationManagerCompat.from(this).notify(2001, notification)
                } catch (_: SecurityException) { }
            }
            "challenge_won" -> {
                val exercise = remoteMessage.data["exerciseName"] ?: ""
                val locTitle = s.challengeWonTitle
                val locBody = s.challengeWonText.replace("__EXERCISE__", exercise)
                val intent = Intent(this, MainActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                    putExtra("open_stats", true)
                }
                val pendingIntent = PendingIntent.getActivity(
                    this,
                    System.currentTimeMillis().toInt(),
                    intent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                val notification = NotificationCompat.Builder(this, CHANNEL_ID)
                    .setSmallIcon(android.R.drawable.ic_dialog_info)
                    .setContentTitle(locTitle)
                    .setContentText(locBody)
                    .setStyle(NotificationCompat.BigTextStyle().bigText(locBody))
                    .setPriority(NotificationCompat.PRIORITY_HIGH)
                    .setDefaults(NotificationCompat.DEFAULT_ALL)
                    .setVibrate(longArrayOf(0, 300, 200, 300))
                    .setContentIntent(pendingIntent)
                    .setAutoCancel(true)
                    .build()
                try {
                    NotificationManagerCompat.from(this).notify(2002, notification)
                } catch (_: SecurityException) { }
            }
            "chat_message" -> {
                val senderLabel = senderName.ifEmpty { s.athlete }
                val locTitle = s.chatNotificationTitle.ifEmpty { title }
                val locBody = s.chatNotificationText
                    .replace("{name}", senderLabel)
                    .replace("__NAME__", senderLabel)
                    .ifEmpty { body }
                val intent = Intent(this, MainActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                    putExtra("open_friend_chat", fromUserId)
                }
                val pendingIntent = PendingIntent.getActivity(
                    this,
                    System.currentTimeMillis().toInt(),
                    intent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                val notification = NotificationCompat.Builder(this, CHANNEL_ID)
                    .setSmallIcon(android.R.drawable.ic_dialog_info)
                    .setContentTitle(locTitle)
                    .setContentText(locBody)
                    .setStyle(NotificationCompat.BigTextStyle().bigText(locBody))
                    .setPriority(NotificationCompat.PRIORITY_HIGH)
                    .setDefaults(NotificationCompat.DEFAULT_ALL)
                    .setVibrate(longArrayOf(0, 300, 200, 300))
                    .setContentIntent(pendingIntent)
                    .setAutoCancel(true)
                    .build()
                try {
                    NotificationManagerCompat.from(this).notify((System.currentTimeMillis() % Int.MAX_VALUE).toInt(), notification)
                } catch (_: SecurityException) { }
            }
            else -> {
                val intent = Intent(this, MainActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                    putExtra("open_friends", true)
                }
                val pendingIntent = PendingIntent.getActivity(
                    this,
                    System.currentTimeMillis().toInt(),
                    intent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                val notification = NotificationCompat.Builder(this, CHANNEL_ID)
                    .setSmallIcon(android.R.drawable.ic_dialog_info)
                    .setContentTitle(title)
                    .setContentText(body)
                    .setStyle(NotificationCompat.BigTextStyle().bigText(body))
                    .setPriority(NotificationCompat.PRIORITY_HIGH)
                    .setDefaults(NotificationCompat.DEFAULT_ALL)
                    .setVibrate(longArrayOf(0, 300, 200, 300))
                    .setContentIntent(pendingIntent)
                    .setAutoCancel(true)
                    .build()
                try {
                    NotificationManagerCompat.from(this).notify((System.currentTimeMillis() % Int.MAX_VALUE).toInt(), notification)
                } catch (_: SecurityException) { }
            }
        }
    }
}
