package com.example.kinetic.shared

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.UserProfileChangeRequest
import kotlinx.coroutines.tasks.await

private fun com.google.firebase.auth.FirebaseUser.toShared() = SharedUser(
    uid = uid,
    email = email,
    displayName = displayName,
    isAnonymous = isAnonymous,
)

class AndroidFirebaseBridge : FirebaseBridge {
    private val auth: FirebaseAuth get() = FirebaseAuth.getInstance()

    override fun currentUser(): SharedUser? = auth.currentUser?.toShared()

    override suspend fun idToken(forceRefresh: Boolean): String? =
        try {
            auth.currentUser?.getIdToken(forceRefresh)?.await()?.token
        } catch (_: Exception) {
            null
        }

    override suspend fun signInEmail(email: String, password: String): SharedUser {
        if (auth.currentUser != null) auth.signOut()
        return auth.signInWithEmailAndPassword(email.trim(), password).await().user!!.toShared()
    }

    override suspend fun signUpEmail(email: String, password: String, displayName: String?): SharedUser {
        val user = auth.createUserWithEmailAndPassword(email.trim(), password).await().user!!
        if (displayName != null) {
            user.updateProfile(UserProfileChangeRequest.Builder().setDisplayName(displayName.trim()).build()).await()
        }
        return user.toShared()
    }

    override suspend fun signInAnonymously(): SharedUser =
        auth.signInAnonymously().await().user!!.toShared()

    override suspend fun signOut() {
        auth.signOut()
    }

    override suspend fun sendPasswordReset(email: String) {
        auth.sendPasswordResetEmail(email.trim()).await()
    }
}

/** Call once from Application.onCreate (alongside initKineticShared). */
fun initFirebaseBridge() {
    SharedAuth.init(AndroidFirebaseBridge())
}
