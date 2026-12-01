package com.example.kinetic

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.MultiFactorAssertion
import com.google.firebase.auth.TotpMultiFactorGenerator
import com.google.firebase.auth.TotpSecret
import kotlinx.coroutines.tasks.await

/**
 * Semnal simplu între stratul de login și UI: după ce un cont oaspete este legat
 * de un email/Google/Facebook, pop-up-ul de MFA trebuie reevaluat imediat
 * (contul nu mai e anonim, dar onboarding-ul e deja încheiat).
 */
object MfaPromptTrigger {
    val tick = androidx.compose.runtime.mutableIntStateOf(0)
    fun request() { tick.intValue++ }
}

/**
 * Înrolare/verificare MFA prin aplicație de autentificare (TOTP), folosind
 * multi-factorul nativ din Firebase Authentication.
 *
 * Necesită ca proiectul Firebase să aibă activat:
 *   Authentication → Sign-in method → Advanced → Multi-factor → TOTP (Authenticator app)
 * Dacă nu e activat, Firebase răspunde cu un mesaj de tip „operation not allowed”
 * (fără cod), iar `friendlyMessage` îl traduce și lasă utilizatorul să sară peste pas.
 */
class MfaManager {

    private val auth: FirebaseAuth get() = FirebaseAuth.getInstance()

    fun isSignedIn(): Boolean = auth.currentUser != null

    fun isAnonymous(): Boolean = auth.currentUser?.isAnonymous == true

    fun isEnrolled(): Boolean =
        (auth.currentUser?.multiFactor?.enrolledFactors?.size ?: 0) > 0

    /** UID-ul primului factor înrolat (necesar pentru dezactivare). */
    fun enrolledFactorUid(): String? =
        auth.currentUser?.multiFactor?.enrolledFactors?.firstOrNull()?.uid

    /**
     * Dezactivează MFA. Firebase cere o autentificare recentă; dacă sesiunea e
     * veche, întoarcem `requires_recent_login` ca UI-ul să ceară parola.
     */
    suspend fun disable(): Result<Unit> {
        val user = auth.currentUser
            ?: return Result.failure(MfaException("no_user", "No user signed in."))
        val factorUid = enrolledFactorUid()
            ?: return Result.success(Unit)
        return try {
            user.multiFactor.unenroll(factorUid).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(MfaException(errorCode(e), friendlyMessage(e, "disable"), e))
        }
    }

    /** Primul pas: cere o sesiune MFA și generează secretul TOTP (pentru QR / cod manual). */
    suspend fun beginEnrollment(): Result<TotpSecret> {
        val user = auth.currentUser
            ?: return Result.failure(MfaException("no_user", "No user signed in."))
        if (user.isAnonymous) {
            return Result.failure(MfaException("anonymous", "Guest accounts cannot enable MFA."))
        }
        return try {
            val session = user.multiFactor.session.await()
            val secret = TotpMultiFactorGenerator.generateSecret(session).await()
            Result.success(secret)
        } catch (e: Exception) {
            Result.failure(MfaException(errorCode(e), friendlyMessage(e, "setup"), e))
        }
    }

    /** Al doilea pas: trimite codul din aplicația de autentificare și activează factorul. */
    suspend fun confirmEnrollment(secret: TotpSecret, code: String): Result<Unit> {
        val user = auth.currentUser
            ?: return Result.failure(MfaException("no_user", "No user signed in."))
        val trimmed = code.filter { it.isDigit() }
        if (trimmed.length != 6) {
            return Result.failure(MfaException("invalid_code", "Enter the 6-digit code."))
        }
        return try {
            val assertion: MultiFactorAssertion =
                TotpMultiFactorGenerator.getAssertionForEnrollment(secret, trimmed)
            user.multiFactor.enroll(assertion, "Authenticator app").await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(MfaException(errorCode(e), friendlyMessage(e, "confirm"), e))
        }
    }

    /**
     * Firebase nu raportează lipsa TOTP prin cod, ci prin textul
     * „This operation is not allowed... [TOTP based MFA not enabled.]”,
     * deci verificăm și codul, și mesajul.
     */
    private fun isNotEnabled(e: Exception): Boolean {
        val message = e.message?.lowercase() ?: ""
        val code = (e as? FirebaseAuthException)
            ?.errorCode?.lowercase()?.removePrefix("error_") ?: ""
        return code.contains("operation_not_allowed") ||
            message.contains("operation-not-allowed") ||
            message.contains("not allowed") ||
            message.contains("not enabled") ||
            message.contains("disabled for this firebase project")
    }

    private fun errorCode(e: Exception): String {
        val message = e.message?.lowercase() ?: ""
        return when {
            isNotEnabled(e) -> "not_enabled"
            message.contains("second-factor-already-enrolled") -> "already_enrolled"
            message.contains("invalid-verification-code") -> "invalid_code"
            message.contains("requires-recent-login") -> "requires_recent_login"
            message.contains("network") -> "network"
            else -> "unknown"
        }
    }

    private fun friendlyMessage(e: Exception, stage: String): String {
        val ro = LanguageManager.getLanguage().startsWith("ro")
        val message = (e.message ?: "").lowercase()
        return when {
            isNotEnabled(e) -> if (ro)
                "MFA (TOTP) nu este activat în proiectul Firebase. Activează-l din Firebase Console → Authentication → Sign-in method → Advanced → Multi-factor → TOTP, apoi reîncearcă."
            else
                "TOTP MFA is not enabled in this Firebase project. Enable it in Firebase Console → Authentication → Sign-in method → Advanced → Multi-factor → TOTP, then try again."
            stage == "disable" && message.contains("requires-recent-login") -> if (ro)
                "Din motive de securitate, autentifică-te din nou înainte de a dezactiva MFA."
            else
                "For security reasons, sign in again before disabling MFA."
            message.contains("requires-recent-login") -> if (ro)
                "Sesiunea a expirat. Autentifică-te din nou și reîncearcă."
            else
                "Your session expired. Sign in again and retry."
            stage == "confirm" -> e.message
                ?: if (ro) "Codul nu a putut fi verificat." else "The code could not be verified."
            else -> e.message
                ?: if (ro) "MFA nu a putut fi pornit." else "MFA could not be started."
        }
    }

    class MfaException(val code: String, override val message: String, cause: Throwable? = null) :
        Exception(message, cause)
}
