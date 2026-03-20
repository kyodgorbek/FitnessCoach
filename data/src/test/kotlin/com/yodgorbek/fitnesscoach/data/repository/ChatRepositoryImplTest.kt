package com.yodgorbek.fitnesscoach.data.repository

import app.cash.turbine.test
import com.yodgorbek.fitnesscoach.data.local.dao.ChatDao
import com.yodgorbek.fitnesscoach.data.local.entity.ChatMessageEntity
import com.yodgorbek.fitnesscoach.data.remote.GroqApiService
import com.yodgorbek.fitnesscoach.data.remote.dto.ChatMessageDto
import com.yodgorbek.fitnesscoach.domain.model.ChatMessage
import io.mockk.*
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

/**
 * Unit tests for [ChatRepositoryImpl].
 */
class ChatRepositoryImplTest {

    private val groqApiService: GroqApiService = mockk()
    private val chatDao: ChatDao = mockk()
    private lateinit var repository: ChatRepositoryImpl

    @Before
    fun setUp() {
        repository = ChatRepositoryImpl(groqApiService, chatDao)
    }

    // ─── observeMessages ──────────────────────────────────────────────────────

    @Test
    fun `observeMessages maps entities to domain models`() = runTest {
        val entities = listOf(
            ChatMessageEntity(id = 1L, sessionId = "s1", role = "user",      content = "Hello", timestamp = 1000L),
            ChatMessageEntity(id = 2L, sessionId = "s1", role = "assistant", content = "Hi!",   timestamp = 2000L)
        )
        every { chatDao.observeSession("s1") } returns flowOf(entities)

        repository.observeMessages("s1").test {
            val messages = awaitItem()
            assertEquals(2, messages.size)
            assertEquals(1L,     messages[0].id)
            assertEquals("user", messages[0].role)
            assertEquals("Hello",messages[0].content)
            assertEquals(1000L,  messages[0].timestamp)
            awaitComplete()
        }
    }

    @Test
    fun `observeMessages returns empty list when no messages`() = runTest {
        every { chatDao.observeSession("empty") } returns flowOf(emptyList())

        repository.observeMessages("empty").test {
            assertTrue(awaitItem().isEmpty())
            awaitComplete()
        }
    }

    // ─── persistMessage ───────────────────────────────────────────────────────

    @Test
    fun `persistMessage inserts correct entity to DAO`() = runTest {
        val slot = slot<ChatMessageEntity>()
        coEvery { chatDao.insertMessage(capture(slot)) } returns 1L

        val message = ChatMessage(id = 0L, role = "user", content = "Test message", timestamp = 999L)
        repository.persistMessage(message, "session-1")

        assertEquals("session-1", slot.captured.sessionId)
        assertEquals("user",         slot.captured.role)
        assertEquals("Test message", slot.captured.content)
        assertEquals(999L,           slot.captured.timestamp)
    }

    // ─── clearSession ─────────────────────────────────────────────────────────

    @Test
    fun `clearSession calls DAO with correct sessionId`() = runTest {
        coEvery { chatDao.clearSession(any()) } just Runs

        repository.clearSession("session-to-clear")

        coVerify(exactly = 1) { chatDao.clearSession("session-to-clear") }
    }

    // ─── streamResponse ───────────────────────────────────────────────────────

    @Test
    fun `streamResponse calls Groq API with correct user message`() = runTest {
        coEvery { chatDao.getRecentMessages(any(), any()) } returns emptyList()
        every { groqApiService.streamChat(any(), any()) } returns flowOf("response")

        repository.streamResponse("How to lose weight?", "s1").test {
            awaitItem()
            awaitComplete()
        }

        verify {
            groqApiService.streamChat(
                messages = match { msgs ->
                    msgs.any { it.role == "user" && it.content == "How to lose weight?" }
                },
                systemPrompt = any()
            )
        }
    }

    @Test
    fun `streamResponse includes recent chat history as context`() = runTest {
        val history = listOf(
            ChatMessageEntity(id = 1L, sessionId = "s1", role = "user",      content = "Prior question"),
            ChatMessageEntity(id = 2L, sessionId = "s1", role = "assistant", content = "Prior answer")
        )
        coEvery { chatDao.getRecentMessages("s1", any()) } returns history
        val messagesSlot = slot<List<ChatMessageDto>>()
        every { groqApiService.streamChat(capture(messagesSlot), any()) } returns flowOf("ok")

        repository.streamResponse("Follow-up question", "s1").test {
            awaitItem(); awaitComplete()
        }

        // history + new message should all be present
        val messages = messagesSlot.captured
        assertTrue(messages.any { it.role == "user" && it.content == "Prior question" })
        assertTrue(messages.any { it.role == "assistant" && it.content == "Prior answer" })
        assertTrue(messages.any { it.role == "user" && it.content == "Follow-up question" })
    }
}
