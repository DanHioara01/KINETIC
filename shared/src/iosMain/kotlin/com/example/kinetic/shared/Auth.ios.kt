package com.example.kinetic.shared

import cocoapods.FirebaseAuth.FIRAuth
import cocoapods.FirebaseAuth.FIRAuthDataResult
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.coroutines.suspendCancellableCoroutine
import platform.Foundation.NSError
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/**
 * iOS implementation via FirebaseAuth CocoaPods pod.
 * NOTE: needs `pod 'FirebaseAuth'` in iosApp + `FIRApp.configure()` at
 * launch, then call initFirebaseBridge() from Swift (F5, Mac only —
 * this file is not compiled on Windows).
 */
@OptIn(ExperimentalForeignApi::class)
private fun auth(): FIRAuth = FIRAuth.auth() ?: error("FIRApp not configured")

@OptIn(ExperimentalForeignApi::class)
private fun userToShared(u: cocoapods.FirebaseAuth.FIRUser) = SharedUser(
    uid = u.uid(),
    email = u.email(),
    displayName = u.displayName(),
    isAnonymous = u.anonymous(),
)

@OptIn(ExperimentalForeignApi::class)
class IosFirebaseBridge : FirebaseBridge {
    override fun currentUser(): SharedUser? =
        auth().currentUser()?.let(::userToShared)

    override suspend fun idToken(forceRefresh: Boolean): String? =
        suspendCancellableCoroutine { cont ->
            val user = auth().currentUser() ?: return@suspendCancellableCoroutine cont.resume(null)
            user.getIDTokenWithCompletion { token, _ -> cont.resume(token) }
        }

    override suspend fun signInEmail(email: String, password: String): SharedUser =
        suspendCancellableCoroutine { cont ->
            auth().signOut(null)
            auth().signInWithEmail(
                email.trim(), password,
                completion = { result: FIRAuthDataResult?, error: NSError? ->
                    val user = result?.user()
                    if (error != null || user == null) cont.resumeWithException(IllegalStateException(error?.localizedDescription ?: "sign-in failed"))
                    else cont.resume(userToShared(user))
                }
            )
        }

    override suspend fun signUpEmail(email: String, password: String, displayName: String?): SharedUser =
        suspendCancellableCoroutine { cont ->
            auth().createUserWithEmail(
                email.trim(), password,
                completion = { result: FIRAuthDataResult?, error: NSError? ->
                    val user = result?.user()
                    if (error != null || user == null) cont.resumeWithException(IllegalStateException(error?.localizedDescription ?: "sign-up failed"))
                    else {
                        if (displayName != null) {
                            val change = user.profileChangeRequest()
                            change.setDisplayName(displayName.trim())
                            change.commitChangesWithCompletion { _ -> cont.resume(userToShared(user)) }
                        } else cont.resume(userToShared(user))
                    }
                }
            )
        }

    override suspend fun signInAnonymously(): SharedUser =
        suspendCancellableCoroutine { cont ->
            auth().signInAnonymouslyWithCompletion { result: FIRAuthDataResult?, error: NSError? ->
                val user = result?.user()
                if (error != null || user == null) cont.resumeWithException(IllegalStateException(error?.localizedDescription ?: "anonymous sign-in failed"))
                else cont.resume(userToShared(user))
            }
        }

    override suspend fun signOut() {
        auth().signOut(null)
    }

    override suspend fun sendPasswordReset(email: String) {
        suspendCancellableCoroutine<Unit> { cont ->
            auth().sendPasswordResetWithEmail(
                email.trim(),
                completion = { error: NSError? ->
                    if (error != null) cont.resumeWithException(IllegalStateException(error.localizedDescription))
                    else cont.resume(Unit)
                }
            )
        }
    }
}

/** Call once from the Swift entry point after FIRApp.configure(). */
fun initFirebaseBridge() {
    SharedAuth.init(IosFirebaseBridge())
}
