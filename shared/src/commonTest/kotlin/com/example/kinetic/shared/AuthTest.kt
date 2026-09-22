package com.example.kinetic.shared

import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

/** F3.1 proof: bridge injection + token provider, with a fake (no Firebase SDK). */
class AuthTest {

    private class FakeBridge : FirebaseBridge {
        var user: SharedUser? = SharedUser("uid1", "a@b.c", "A", false)
        override fun currentUser(): SharedUser? = user
        override suspend fun idToken(forceRefresh: Boolean): String? =
            user?.let { "fake-token" }
        override suspend fun signInEmail(email: String, password: String): SharedUser =
            SharedUser("uid2", email, null, false).also { user = it }
        override suspend fun signUpEmail(email: String, password: String, displayName: String?): SharedUser =
            SharedUser("uid3", email, displayName, false).also { user = it }
        override suspend fun signInAnonymously(): SharedUser =
            SharedUser("anon", null, null, true).also { user = it }
        override suspend fun signOut() {
            user = null
        }
        override suspend fun sendPasswordReset(email: String) = Unit
    }

    @Test
    fun bridgeInjectionAndTokens() = runTest {
        SharedAuth.init(FakeBridge())
        try {
            assertEquals("uid1", SharedAuth.currentUser()?.uid)
            assertEquals("fake-token", FirebaseTokenProvider().token())
            SharedAuth.bridge.signOut()
            assertNull(SharedAuth.currentUser())
            assertNull(FirebaseTokenProvider().token())
            val anon = SharedAuth.bridge.signInAnonymously()
            assertEquals(true, anon.isAnonymous)
        } finally {
            SharedAuth.init(JvmBridgeForTests)
        }
    }

    private object JvmBridgeForTests : FirebaseBridge by JvmFirebaseBridge()
}
