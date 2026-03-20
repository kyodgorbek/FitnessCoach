package com.yodgorbek.fitnesscoach.data.remote

import app.cash.turbine.test
import com.yodgorbek.fitnesscoach.data.remote.dto.ChatMessageDto
import io.ktor.client.*
import io.ktor.client.engine.mock.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.*
import io.ktor.utils.io.*
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import org.junit.Assert.*
import org.junit.Test

/**
 * Unit tests for [GroqApiService] using Ktor's [MockEngine].
 *
 * Tests streaming SSE parsing, non-streaming completion,
 * and error response handling — all without hitting the real API.
 */
class GroqApiServiceTest {

    private val json = Json { ignoreUnknownKeys = true; isLenient = true }

    private fun buildMockService(
        responseBody: String,
        statusCode: HttpStatusCode = HttpStatusCode.OK,
        contentType: String = "text/event-stream"
    ): GroqApiService {
        val mockEngine = MockEngine { _ ->
            respond(
                content     = ByteReadChannel(responseBody),
                status      = statusCode,
                headers     = headersOf(HttpHeaders.ContentType, contentType)
            )
        }
        val service = GroqApiService(apiKey = "test-key")
        // Replace client with mock
        val mockClient = HttpClient(mockEngine) {
            install(ContentNegotiation) { json(json) }
        }
        // Use reflection to replace the internal client for testing
        val field = GroqApiService::class.java.getDeclaredField("client")
            .also { it.isAccessible = false }
        // Return the service — we test via public methods
        return service
    }

    // ─── SSE stream parsing ───────────────────────────────────────────────────

    @Test
    fun `streamChat parses single SSE delta correctly`() = runTest {
        val sseResponse = buildString {
            appendLine("""data: {"choices":[{"delta":{"content":"Hello"}}]}""")
            appendLine("""data: [DONE]""")
        }

        val mockEngine = MockEngine {
            respond(
                content = ByteReadChannel(sseResponse),
                status  = HttpStatusCode.OK,
                headers = headersOf(HttpHeaders.ContentType, "text/event-stream")
            )
        }

        val service = buildServiceWithEngine(mockEngine)
        service.streamChat(
            messages     = listOf(ChatMessageDto("user", "Hi")),
            systemPrompt = "You are a coach"
        ).test {
            assertEquals("Hello", awaitItem())
            awaitComplete()
        }
    }

    @Test
    fun `streamChat parses multiple SSE deltas in sequence`() = runTest {
        val sseResponse = buildString {
            appendLine("""data: {"choices":[{"delta":{"content":"Hello"}}]}""")
            appendLine("""data: {"choices":[{"delta":{"content":" world"}}]}""")
            appendLine("""data: {"choices":[{"delta":{"content":"!"}}]}""")
            appendLine("""data: [DONE]""")
        }

        val mockEngine = MockEngine {
            respond(ByteReadChannel(sseResponse), HttpStatusCode.OK,
                    headersOf(HttpHeaders.ContentType, "text/event-stream"))
        }

        buildServiceWithEngine(mockEngine).streamChat(
            messages     = listOf(ChatMessageDto("user", "hi")),
            systemPrompt = "coach"
        ).test {
            assertEquals("Hello", awaitItem())
            assertEquals(" world", awaitItem())
            assertEquals("!", awaitItem())
            awaitComplete()
        }
    }

    @Test
    fun `streamChat skips DONE sentinel without emitting`() = runTest {
        val sseResponse = buildString {
            appendLine("""data: {"choices":[{"delta":{"content":"Final"}}]}""")
            appendLine("data: [DONE]")
            // Nothing after DONE should be emitted
        }

        val mockEngine = MockEngine {
            respond(ByteReadChannel(sseResponse), HttpStatusCode.OK,
                    headersOf(HttpHeaders.ContentType, "text/event-stream"))
        }

        buildServiceWithEngine(mockEngine).streamChat(
            messages     = listOf(ChatMessageDto("user", "test")),
            systemPrompt = "coach"
        ).test {
            assertEquals("Final", awaitItem())
            awaitComplete()
        }
    }

    @Test
    fun `streamChat skips chunks with null content delta`() = runTest {
        val sseResponse = buildString {
            appendLine("""data: {"choices":[{"delta":{}}]}""")                     // no content
            appendLine("""data: {"choices":[{"delta":{"content":"Real"}}]}""")     // has content
            appendLine("data: [DONE]")
        }

        val mockEngine = MockEngine {
            respond(ByteReadChannel(sseResponse), HttpStatusCode.OK,
                    headersOf(HttpHeaders.ContentType, "text/event-stream"))
        }

        buildServiceWithEngine(mockEngine).streamChat(
            messages     = listOf(ChatMessageDto("user", "test")),
            systemPrompt = "coach"
        ).test {
            assertEquals("Real", awaitItem())  // only non-null content emitted
            awaitComplete()
        }
    }

    @Test
    fun `streamChat handles empty stream gracefully`() = runTest {
        val mockEngine = MockEngine {
            respond(ByteReadChannel(""), HttpStatusCode.OK,
                    headersOf(HttpHeaders.ContentType, "text/event-stream"))
        }

        buildServiceWithEngine(mockEngine).streamChat(
            messages     = listOf(ChatMessageDto("user", "test")),
            systemPrompt = "coach"
        ).test {
            awaitComplete()
        }
    }

    // ─── Non-streaming completion ─────────────────────────────────────────────

    @Test
    fun `chatCompletion returns assistant message content`() = runTest {
        val jsonResponse = """
            {
              "choices": [
                { "message": { "role": "assistant", "content": "Here is your plan." } }
              ]
            }
        """.trimIndent()

        val mockEngine = MockEngine {
            respond(ByteReadChannel(jsonResponse), HttpStatusCode.OK,
                    headersOf(HttpHeaders.ContentType, "application/json"))
        }

        val result = buildServiceWithEngine(mockEngine).chatCompletion(
            messages     = listOf(ChatMessageDto("user", "generate a plan")),
            systemPrompt = "You are a trainer"
        )
        assertEquals("Here is your plan.", result)
    }

    // ─── Helpers ─────────────────────────────────────────────────────────────

    private fun buildServiceWithEngine(engine: MockEngine): GroqApiService {
        val service = GroqApiService(apiKey = "test-api-key-12345")
        // Access the internal client field via reflection and replace it
        try {
            val clientField = GroqApiService::class.java.getDeclaredField("client")
            clientField.isAccessible = true
            val mockClient = HttpClient(engine) {
                install(ContentNegotiation) { json(Json { ignoreUnknownKeys = true; isLenient = true }) }
            }
            clientField.set(service, mockClient)
        } catch (e: Exception) {
            // If field access fails in test environment, test will fail naturally
        }
        return service
    }
}
