package com.example.kinetic

import android.util.Log
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

/** Un mesaj din conversația dintre doi utilizatori (Firestore). */
data class ChatMessage(
    val id: String = "",
    val senderId: String = "",
    val text: String = "",
    val timestamp: Long = 0L,
    val read: Boolean = false
)

/**
 * Chat live între utilizatori, pe Firestore.
 *
 * Structură:
 *   conversations/{convId}                         → participants, lastMessage, lastTimestamp
 *   conversations/{convId}/messages/{messageId}    → senderId, text, timestamp, read
 *
 * convId e determinist (cele două UID-uri sortate), deci ambii participanți ajung
 * în același fir fără nicio mapare suplimentară.
 */
class ChatRepository {

    private val db: FirebaseFirestore by lazy { FirebaseFirestore.getInstance() }

    fun conversationId(a: String, b: String): String =
        if (a <= b) "${a}__${b}" else "${b}__${a}"

    private fun conversationRef(me: String, friend: String) =
        db.collection("conversations").document(conversationId(me, friend))

    private fun messagesRef(me: String, friend: String) =
        conversationRef(me, friend).collection("messages")

    /** Ascultă în timp real mesajele conversației (snapshot listener → Flow). */
    fun observe(me: String, friend: String, limit: Long = 200): Flow<List<ChatMessage>> = callbackFlow {
        val registration = messagesRef(me, friend)
            .orderBy("timestamp", Query.Direction.ASCENDING)
            .limit(limit)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.w("ChatRepository", "observe($friend) failed: ${error.message}")
                    return@addSnapshotListener
                }
                val list = snapshot?.documents?.map { doc ->
                    ChatMessage(
                        id = doc.id,
                        senderId = doc.getString("senderId").orEmpty(),
                        text = doc.getString("text").orEmpty(),
                        timestamp = doc.getLong("timestamp") ?: 0L,
                        read = doc.getBoolean("read") ?: false
                    )
                } ?: emptyList()
                trySend(list)
            }
        awaitClose { registration.remove() }
    }

    /** Trimite un mesaj și actualizează rezumatul conversației. */
    suspend fun send(me: String, friend: String, text: String) {
        val clean = text.trim()
        if (clean.isEmpty() || me.isBlank() || friend.isBlank()) return
        val now = System.currentTimeMillis()
        val conv = conversationRef(me, friend)
        conv.set(
            mapOf(
                "participants" to listOf(me, friend),
                "lastMessage" to clean,
                "lastTimestamp" to now,
                "lastSenderId" to me
            ),
            SetOptions.merge()
        ).await()
        conv.collection("messages").add(
            mapOf(
                "senderId" to me,
                "text" to clean,
                "timestamp" to now,
                "read" to false
            )
        ).await()
    }

    /** Marchează ca citite mesajele primite (batch, doar cele necitite). */
    suspend fun markRead(me: String, friend: String, messages: List<ChatMessage>) {
        val unread = messages.filter { it.senderId != me && !it.read && it.id.isNotBlank() }
        if (unread.isEmpty()) return
        runCatching {
            val batch = db.batch()
            val ref = messagesRef(me, friend)
            unread.forEach { batch.update(ref.document(it.id), "read", true) }
            batch.commit().await()
        }.onFailure { Log.w("ChatRepository", "markRead failed: ${it.message}") }
    }
}
