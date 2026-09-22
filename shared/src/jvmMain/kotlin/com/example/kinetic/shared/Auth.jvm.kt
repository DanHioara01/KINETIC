package com.example.kinetic.shared

/** JVM (tests/devtools only): explicit failure unless tests install a fake. */
class JvmFirebaseBridge : FirebaseBridge {
    override fun currentUser(): SharedUser? = null
    override suspend fun idToken(forceRefresh: Boolean): String? = null
    override suspend fun signInEmail(email: String, password: String): SharedUser =
        throw UnsupportedOperationException("Firebase auth is unavailable on JVM")
    override suspend fun signUpEmail(email: String, password: String, displayName: String?): SharedUser =
        throw UnsupportedOperationException("Firebase auth is unavailable on JVM")
    override suspend fun signInAnonymously(): SharedUser =
        throw UnsupportedOperationException("Firebase auth is unavailable on JVM")
    override suspend fun signOut() = Unit
    override suspend fun sendPasswordReset(email: String) =
        throw UnsupportedOperationException("Firebase auth is unavailable on JVM")
}
