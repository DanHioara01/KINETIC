package com.example.kinetic

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey

/**
 * Criptare locală pentru valorile sensibile din SharedPreferences (cheia API a
 * utilizatorului), cu o cheie AES-256 generată în Android Keystore.
 *
 * Cheia nu poate fi extrasă din Keystore (nu părăsește hardware-ul/Keystore-ul),
 * deci un backup al fișierului de preferințe nu dezvăluie valoarea.
 *
 * Format stocat:
 *  - `enc:v1:<base64(iv || ciphertext)>` — valoare criptată (IV aleator, GCM)
 *  - `raw:<base64(text)>`              — fallback dacă Keystore nu e disponibil
 *  - orice altceva                     — valoare legacy în clar (citită, apoi
 *                                        re-criptată la următoarea scriere)
 */
object SecureStore {
    private const val ANDROID_KEYSTORE = "AndroidKeyStore"
    private const val KEY_ALIAS = "kinetic_secure_values_v1"
    private const val TRANSFORMATION = "AES/GCM/NoPadding"
    private const val TAG_LENGTH_BITS = 128
    private const val PREFIX_ENCRYPTED = "enc:v1:"
    private const val PREFIX_RAW = "raw:"

    private fun getOrCreateKey(): SecretKey {
        val keyStore = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
        (keyStore.getEntry(KEY_ALIAS, null) as? KeyStore.SecretKeyEntry)?.let { return it.secretKey }

        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, ANDROID_KEYSTORE)
        generator.init(
            KeyGenParameterSpec.Builder(
                KEY_ALIAS,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
            )
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256)
                .build()
        )
        return generator.generateKey()
    }

    fun encrypt(context: Context, plain: String): String {
        if (plain.isEmpty()) return ""
        return try {
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.ENCRYPT_MODE, getOrCreateKey())
            val iv = cipher.iv
            val ciphertext = cipher.doFinal(plain.toByteArray(Charsets.UTF_8))
            PREFIX_ENCRYPTED + Base64.encodeToString(iv + ciphertext, Base64.NO_WRAP)
        } catch (_: Exception) {
            // Keystore indisponibil pe acest dispozitiv: păstrăm valoarea, marcată
            // explicit ca necriptată, ca să nu pierdem configurarea utilizatorului.
            PREFIX_RAW + Base64.encodeToString(plain.toByteArray(Charsets.UTF_8), Base64.NO_WRAP)
        }
    }

    fun decrypt(context: Context, stored: String): String {
        if (stored.isEmpty()) return ""
        return try {
            when {
                stored.startsWith(PREFIX_ENCRYPTED) -> {
                    val payload = Base64.decode(stored.removePrefix(PREFIX_ENCRYPTED), Base64.NO_WRAP)
                    if (payload.size <= TAG_LENGTH_BITS / 8) return ""
                    val iv = payload.copyOfRange(0, 12)
                    val ciphertext = payload.copyOfRange(12, payload.size)
                    val cipher = Cipher.getInstance(TRANSFORMATION)
                    cipher.init(
                        Cipher.DECRYPT_MODE,
                        getOrCreateKey(),
                        javax.crypto.spec.GCMParameterSpec(TAG_LENGTH_BITS, iv)
                    )
                    String(cipher.doFinal(ciphertext), Charsets.UTF_8)
                }
                stored.startsWith(PREFIX_RAW) ->
                    String(Base64.decode(stored.removePrefix(PREFIX_RAW), Base64.NO_WRAP), Charsets.UTF_8)
                // Valoare legacy, scrisă înainte de criptare.
                else -> stored
            }
        } catch (_: Exception) {
            // Cheia a fost ștearsă (ex. reset de securitate al dispozitivului) sau
            // datele sunt corupte: mai bine pierdem valoarea decât să blocăm app-ul.
            ""
        }
    }
}
