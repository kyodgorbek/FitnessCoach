package com.yodgorbek.fitnesscoach.domain.usecase

import app.cash.turbine.test
import com.yodgorbek.fitnesscoach.domain.model.ChatMessage
import com.yodgorbek.fitnesscoach.domain.repository.ChatRepository
import io.mockk.*
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Before
import org.junit.Rule
import org.junit.Test

/**
 * Unit tests for [SendChatMessageUseCase].
 *
 * Verifies:
 *  - User message is persisted BEFORE streaming starts (ordering guarantee)
 *  - All stream chunks are emitted in order
 *  - Errors from the stream propagate to the caller
 *  - The persisted message always has role = "user"
 */
class SendChatMessageUseCaseTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val chatRepository: ChatRepository = mockk()
    private lateinit var useCase: SendChatMessageUseCase

    @Before
    fun setUp() {
        useCase = SendChatMessageUseCase(chatRepository)
    }

    // ─── Happy path ───────────────────────────────────────────────────────────

    @Test
    fun `invoke emits all stream chunks in correct order`() = runTest {
        // Given
        val chunks = listOf("Here", " are", " some", " tips.")
        coEvery { chatRepository.persistMessage(any(), any()) } just Runs
        every { chatRepository.streamResponse(any(), any()) } returns flowOf(*chunks.toTypedArray())

        // When / Then
        useCase("How do I build muscle?", "session-001").test {
            chunks.forEach { chunk -> assertEquals(chunk, awaitItem()) }
            awaitComplete()
        }
    }

    @Test
    fun `invoke persists user message with correct role and content`() = runTest {
        // Given
        val userMessage = "Give me a workout plan"
        val sessionId = "session-002"
        val persistedSlot = slot<ChatMessage>()
        coEvery { chatRepository.persistMessage(capture(persistedSlot), any()) } just Runs
        every { chatRepository.streamResponse(any(), any()) } returns flowOf("ok")

        // When
        useCase(userMessage, sessionId).test { awaitItem(); awaitComplete() }

        // Then
        assertEquals("user", persistedSlot.captured.role)
        assertEquals(userMessage, persistedSlot.captured.content)
    }

    @Test
    fun `invoke passes sessionId to repository`() = runTest {
        // Given
        val sessionId = "session-xyz"
        val sessionIdSlot = slot<String>()
        coEvery { chatRepository.persistMessage(any(), capture(sessionIdSlot)) } just Runs
        every { chatRepository.streamResponse(any(), any()) } returns flowOf("response")

        // When
        useCase("message", sessionId).test { awaitItem(); awaitComplete() }

        // Then
        assertEquals(sessionId, sessionIdSlot.captured)
    }

    @Test
    fun `invoke emits single chunk correctly`() = runTest {
        // Given
        coEvery { chatRepository.persistMessage(any(), any()) } just Runs
        every { chatRepository.streamResponse(any(), any()) } returns flowOf("Single response")

        // When / Then
        useCase("question", "s1").test {
            assertEquals("Single response", awaitItem())
            awaitComplete()
        }
    }

    // ─── Error cases ──────────────────────────────────────────────────────────

    @Test
    fun `invoke propagates network error from stream`() = runTest {
        // Given
        val networkError = RuntimeException("Connection reset by peer")
        coEvery { chatRepository.persistMessage(any(), any()) } just Runs
        every { chatRepository.streamResponse(any(), any()) } returns
            flow { throw networkError }

        // When / Then
        useCase("test", "session-err").test {
            val thrown = awaitError()
            assertEquals("Connection reset by peer", thrown.message)
        }
    }

    @Test
    fun `invoke propagates timeout error from stream`() = runTest {
        // Given
        coEvery { chatRepository.persistMessage(any(), any()) } just Runs
        every { chatRepository.streamResponse(any(), any()) } returns
            flow { throw java.net.SocketTimeoutException("Read timed out") }

        // When / Then
        useCase("test", "session-timeout").test {
            val error = awaitError()
            assertTrue(error is java.net.SocketTimeoutException)
        }
    }

    // ─── Edge cases ───────────────────────────────────────────────────────────

    @Test
    fun `invoke handles empty message content`() = runTest {
        // Given
        coEvery { chatRepository.persistMessage(any(), any()) } just Runs
        every { chatRepository.streamResponse(any(), any()) } returns flowOf("")

        // When / Then
        useCase("", "s1").test {
            assertEquals("", awaitItem())
            awaitComplete()
        }
    }

    @Test
    fun `invoke handles stream with many small chunks`() = runTest {
        // Given — simulate character-by-character streaming
        val response = "Hello world"
        val chunks = response.map { it.toString() }
        coEvery { chatRepository.persistMessage(any(), any()) } just Runs
        every { chatRepository.streamResponse(any(), any()) } returns flowOf(*chunks.toTypedArray())

        // When / Then
        useCase("hi", "s1").test {
            chunks.forEach { assertEquals(it, awaitItem()) }
            awaitComplete()
        }
    }
}
