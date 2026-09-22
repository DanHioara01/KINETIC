package com.example.kinetic.shared

import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import io.ktor.utils.io.ByteReadChannel
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.Serializable
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** F2.K proof: shared Ktor client (headers, params, JSON) via MockEngine. */
class NetworkTest {

    @Serializable
    data class Ping(val message: String)

    private fun mockHttp(
        handler: suspend (String) -> Pair<HttpStatusCode, String> = { HttpStatusCode.OK to """{"message":"pong"}""" },
    ): KineticHttp {
        val engine = MockEngine { request ->
            val (status, body) = handler(request.url.encodedPath)
            respond(
                content = ByteReadChannel(body),
                status = status,
                headers = headersOf(HttpHeaders.ContentType, "application/json")
            )
        }
        return KineticHttp(baseUrl = "https://test.local", engine = engine)
    }

    @Test
    fun getWithAuthHeader() = runTest {
        var seenAuth: String? = null
        val engine = MockEngine { request ->
            seenAuth = request.headers[HttpHeaders.Authorization]
            respond(
                content = ByteReadChannel("""{"message":"pong"}"""),
                headers = headersOf(HttpHeaders.ContentType, "application/json")
            )
        }
        val http = KineticHttp(
            baseUrl = "https://test.local",
            auth = AuthTokenProvider { "token123" },
            engine = engine
        )
        val res = http.getText("feed", mapOf("limit" to "10"))
        assertEquals(200, res.status.value)
        assertEquals("Bearer token123", seenAuth)
        assertTrue(res.text().contains("pong"))
        http.close()
    }

    @Test
    fun healthOkAndDown() = runTest {
        val ok = mockHttp()
        assertTrue(ok.health())
        ok.close()
        val down = mockHttp { HttpStatusCode.ServiceUnavailable to "nope" }
        assertEquals(false, down.health())
        down.close()
    }
}
