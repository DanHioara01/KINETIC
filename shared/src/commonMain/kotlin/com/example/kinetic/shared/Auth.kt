package com.example.kinetic.shared

/**
 * F3.1: Firebase Auth bridge. Auth SDKs differ per OS and can't compile
 * against common code, so platforms REGISTER an implementation instead of
 * expect/actual (also avoids expect-object matching quirks across toolchains
 * and keeps every implementation unit-testable with fakes).
 *
 * Mirrors the sign-in surface of app AuthManager.kt (email + anonymous).
 * Google/Facebook federated sign-in stays platform-side (F5).
 */

data class SharedUser(
    val uid: String,
    val email: String?,
    val displayName: String?,
    val isAnonymous: Boolean,
)

interface FirebaseBridge {
    fun currentUser(): SharedUser?
    suspend fun idToken(forceRefresh: Boolean): String?
    suspend fun signInEmail(email: String, password: String): SharedUser
    suspend fun signUpEmail(email: String, password: String, displayName: String?): SharedUser
    suspend fun signInAnonymously(): SharedUser
    suspend fun signOut()
    suspend fun sendPasswordReset(email: String)
}

private class UnimplementedBridge : FirebaseBridge {
    private fun missing(): Nothing =
        error("FirebaseBridge not initialized — call the platform init (initFirebaseBridge/initSharedAuth) first")

    override fun currentUser(): SharedUser? = null
    override suspend fun idToken(forceRefresh: Boolean): String? = null
    override suspend fun signInEmail(email: String, password: String): SharedUser = missing()
    override suspend fun signUpEmail(email: String, password: String, displayName: String?): SharedUser = missing()
    override suspend fun signInAnonymously(): SharedUser = missing()
    override suspend fun signOut() = Unit
    override suspend fun sendPasswordReset(email: String) = missing()
}

object SharedAuth {
    var bridge: FirebaseBridge = UnimplementedBridge()
        private set

    fun init(bridge: FirebaseBridge) {
        this.bridge = bridge
    }

    fun currentUser(): SharedUser? = bridge.currentUser()
}

/** AuthTokenProvider backed by Firebase (plug into KineticHttp). */
class FirebaseTokenProvider : AuthTokenProvider {
    override suspend fun token(): String? =
        try {
            SharedAuth.bridge.idToken(false)
        } catch (_: Exception) {
            null
        }
}
