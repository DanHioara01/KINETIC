package com.example.kinetic.shared

import io.ktor.client.HttpClient
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.contentType
import io.ktor.http.path
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

/**
 * F2.K: shared HTTP client (Ktor). Replaces Retrofit/OkHttp in F3+ services.
 * Engine is per-platform (OkHttp Android/JVM, Darwin iOS); JSON ignores
 * unknown keys like Gson did. Auth token comes from platform Firebase
 * (F3 wires the real provider; default returns null = anonymous).
 */

fun interface AuthTokenProvider {
    suspend fun token(): String?
}

object NoAuth : AuthTokenProvider {
    override suspend fun token(): String? = null
}

val sharedJson = Json {
    ignoreUnknownKeys = true
    isLenient = true
    encodeDefaults = true
}

expect fun httpEngine(): HttpClientEngine

object ApiHosts {
    const val PRODUCTION = "https://kinetic-backend-3ff6.onrender.com"
    const val LOCAL = "http://10.0.2.2:4242"
    const val AI_PRODUCTION = "https://ai-server-7tqx.onrender.com"
}

class KineticHttp(
    private val baseUrl: String = ApiHosts.PRODUCTION,
    private val auth: AuthTokenProvider = NoAuth,
    engine: HttpClientEngine = httpEngine(),
) {
    val client = HttpClient(engine) {
        install(ContentNegotiation) {
            json(sharedJson)
        }
        defaultRequest {
            url(baseUrl)
        }
    }

    @PublishedApi
    internal suspend fun authHeaders(): Map<String, String> {
        val t = auth.token()
        return if (t != null) mapOf(HttpHeaders.Authorization to "Bearer $t") else emptyMap()
    }

    suspend fun getText(path: String, params: Map<String, String> = emptyMap()): HttpResponse {
        val headers = authHeaders()
        return client.get {
            url { this.path(path) }
            params.forEach { (k, v) -> url.parameters.append(k, v) }
            headers.forEach { (k, v) -> header(k, v) }
        }
    }

    suspend inline fun <reified T> postJson(path: String, body: T): HttpResponse {
        val headers = authHeaders()
        return client.post {
            url { this.path(path) }
            contentType(ContentType.Application.Json)
            setBody(body)
            headers.forEach { (k, v) -> header(k, v) }
        }
    }

    suspend fun health(): Boolean {
        return try {
            client.get {
                url { path("health") }
            }.status.value in 200..299
        } catch (_: Exception) {
            false
        }
    }

    fun close() = client.close()
}

suspend fun HttpResponse.text(): String = bodyAsText()
