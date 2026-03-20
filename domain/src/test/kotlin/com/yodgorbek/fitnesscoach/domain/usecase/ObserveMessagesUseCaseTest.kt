package com.yodgorbek.fitnesscoach.domain.usecase

import app.cash.turbine.test
import com.yodgorbek.fitnesscoach.domain.model.ChatMessage
import com.yodgorbek.fitnesscoach.domain.repository.ChatRepository
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Test

/**
 * Unit tests for [ObserveMessagesUseCase].
 */
class ObserveMessagesUseCaseTest {

    private val chatRepository: ChatRepository = mockk()
    private val useCase = ObserveMessagesUseCase(chatRepository)

    @Test
    fun `invoke returns messages from repository for given session`() = runTest {
        // Given
        val sessionId = "session-abc"
        val messages = listOf(
            ChatMessage(id = 1L, role = "user",      content = "Hello"),
            ChatMessage(id = 2L, role = "assistant", content = "Hi there!")
        )
        every { chatRepository.observeMessages(sessionId) } returns flowOf(messages)

        // When / Then
        useCase(sessionId).test {
            val received = awaitItem()
            assertEquals(2, received.size)
            assertEquals("user",      received[0].role)
            assertEquals("Hello",     received[0].content)
            assertEquals("assistant", received[1].role)
            awaitComplete()
        }
    }

    @Test
    fun `invoke returns empty list for new session`() = runTest {
        every { chatRepository.observeMessages("new-session") } returns flowOf(emptyList())

        useCase("new-session").test {
            assertTrue(awaitItem().isEmpty())
            awaitComplete()
        }
    }

    @Test
    fun `invoke passes sessionId to repository`() = runTest {
        val sessionId = "specific-session-id"
        every { chatRepository.observeMessages(sessionId) } returns flowOf(emptyList())

        useCase(sessionId).test { awaitItem(); awaitComplete() }

        verify(exactly = 1) { chatRepository.observeMessages(sessionId) }
    }

    @Test
    fun `invoke emits multiple updates in sequence`() = runTest {
        // Given - simulate Room emitting two updates
        val firstBatch  = listOf(ChatMessage(id = 1L, role = "user", content = "Hi"))
        val secondBatch = listOf(
            ChatMessage(id = 1L, role = "user",      content = "Hi"),
            ChatMessage(id = 2L, role = "assistant", content = "Hello!")
        )
        every { chatRepository.observeMessages("s1") } returns
            kotlinx.coroutines.flow.flow {
                emit(firstBatch)
                emit(secondBatch)
            }

        // When / Then
        useCase("s1").test {
            assertEquals(1, awaitItem().size)
            assertEquals(2, awaitItem().size)
            awaitComplete()
        }
    }

    @Test
    fun `invoke preserves message order`() = runTest {
        val messages = (1..5).map { i ->
            ChatMessage(id = i.toLong(), role = if (i % 2 == 0) "assistant" else "user", content = "msg$i")
        }
        every { chatRepository.observeMessages("s1") } returns flowOf(messages)

        useCase("s1").test {
            val received = awaitItem()
            for (i in messages.indices) {
                assertEquals(messages[i].id, received[i].id)
                assertEquals(messages[i].content, received[i].content)
            }
            awaitComplete()
        }
    }
}
