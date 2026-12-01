package com.example.kinetic

import android.graphics.Bitmap
import android.util.Base64
import com.google.android.gms.tasks.Tasks
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.util.concurrent.TimeUnit

data class FoodEstimate(
    val name: String,
    val servingG: Double,
    val calories: Double,
    val proteinG: Double,
    val carbsG: Double,
    val fatG: Double,
    val fiberG: Double = 0.0,
    val confidence: Double = 0.0,
    /** Răspuns servit din cache-ul de hash (aceeași poză) — zero cost provider. */
    val cached: Boolean = false,
    /** Câte scanări mai are contul azi (serverul e autoritatea; -1 = necunoscut). */
    val remaining: Int = -1,
    /** Hash-ul imaginii — cheia din cache-ul serverului, folosită la corecții. */
    val imageHash: String = ""
)

/**
 * Scanare foto de mâncare prin backend (`POST /vision/food`).
 *
 * Cheile Gemini/Groq stau doar în variabilele de environment de pe Render — în APK
 * nu mai există nicio cheie. Telefonul trimite imaginea JPEG (base64) plus token-ul
 * Firebase de ID, iar backend-ul alege providerul (Groq, cu fallback pe Gemini) și
 * întoarce valorile nutriționale deja normalizate.
 */
object FoodVisionApi {

    private val client = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        // Analiza unei imagini poate lua zeci de secunde pe modelele free.
        .readTimeout(120, TimeUnit.SECONDS)
        .retryOnConnectionFailure(true)
        .build()

    private fun compress(bitmap: Bitmap): ByteArray {
        val w = bitmap.width
        val h = bitmap.height
        val maxSide = 1024
        val scale = if (maxOf(w, h) > maxSide) maxSide.toFloat() / maxOf(w, h) else 1f
        val bmp = if (scale < 1f) {
            Bitmap.createScaledBitmap(bitmap, (w * scale).toInt(), (h * scale).toInt(), true)
        } else bitmap
        val out = ByteArrayOutputStream()
        bmp.compress(Bitmap.CompressFormat.JPEG, 80, out)
        return out.toByteArray()
    }

    private fun idToken(): String? = runCatching {
        runBlocking {
            val user = FirebaseAuth.getInstance().currentUser ?: return@runBlocking null
            Tasks.await(user.getIdToken(false)).token
        }
    }.getOrNull()

    suspend fun analyzeFood(
        bitmap: Bitmap,
        serverUrl: String? = null,
        lang: String = "ro"
    ): FoodEstimate = withContext(Dispatchers.IO) {
        val token = idToken() ?: throw IllegalStateException("not_signed_in")
        val body = JSONObject()
            .put("image", Base64.encodeToString(compress(bitmap), Base64.NO_WRAP))
            .put("lang", lang)
            .toString()

        val request = Request.Builder()
            .url(NetworkClient.baseUrl(serverUrl) + "/vision/food")
            .header("Authorization", "Bearer $token")
            .post(body.toRequestBody("application/json".toMediaType()))
            .build()

        client.newCall(request).execute().use { resp ->
            val text = resp.body?.string() ?: ""
            when {
                resp.code == 401 -> throw IllegalStateException("not_signed_in")
                resp.code == 429 -> {
                    val code = runCatching { JSONObject(text).optString("error") }.getOrDefault("")
                    throw IllegalStateException(
                        when (code) {
                            "quota_exceeded" -> "vision_quota"
                            "vision_budget_exhausted" -> "vision_budget"
                            else -> "vision_limit"
                        }
                    )
                }
                resp.code == 503 -> throw IllegalStateException("vision_not_configured")
                !resp.isSuccessful -> throw IllegalStateException("vision_http_${resp.code}")
            }
            val json = JSONObject(text)
            FoodEstimate(
                name = json.optString("name").ifBlank { "Masă scanată" },
                servingG = json.optDouble("servingG", 0.0).coerceIn(0.0, 5000.0),
                calories = json.optDouble("calories", 0.0).coerceIn(0.0, 10000.0),
                proteinG = json.optDouble("proteinG", 0.0).coerceIn(0.0, 1000.0),
                carbsG = json.optDouble("carbsG", 0.0).coerceIn(0.0, 1000.0),
                fatG = json.optDouble("fatG", 0.0).coerceIn(0.0, 1000.0),
                fiberG = json.optDouble("fiberG", 0.0).coerceIn(0.0, 500.0),
                confidence = json.optDouble("confidence", 0.0).coerceIn(0.0, 1.0),
                cached = json.optBoolean("cached", false),
                remaining = json.optInt("remaining", -1),
                imageHash = json.optString("imageHash", "")
            )
        }
    }

    /**
     * Trimite valorile corectate de utilizator înapoi în cache-ul de pe server.
     * Următoarea scanare a aceleiași poze va întoarce corecția (0 cost).
     */
    suspend fun sendFeedback(
        imageHash: String,
        serverUrl: String? = null,
        lang: String = "ro",
        name: String,
        servingG: Double,
        calories: Double,
        proteinG: Double,
        carbsG: Double,
        fatG: Double
    ) = withContext(Dispatchers.IO) {
        if (imageHash.isBlank()) return@withContext
        val token = idToken() ?: return@withContext
        val body = JSONObject()
            .put("imageHash", imageHash)
            .put("lang", lang)
            .put("name", name)
            .put("servingG", servingG)
            .put("calories", calories)
            .put("proteinG", proteinG)
            .put("carbsG", carbsG)
            .put("fatG", fatG)
            .toString()
        runCatching {
            val request = Request.Builder()
                .url(NetworkClient.baseUrl(serverUrl) + "/vision/feedback")
                .header("Authorization", "Bearer $token")
                .post(body.toRequestBody("application/json".toMediaType()))
                .build()
            client.newCall(request).execute().use { it.body?.close() }
        }
    }
}
