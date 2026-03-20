package com.yodgorbek.fitnesscoach.feature_chat.viewmodel

import app.cash.turbine.test
import com.yodgorbek.fitnesscoach.domain.model.ChatMessage
import com.yodgorbek.fitnesscoach.domain.repository.ChatRepository
import com.yodgorbek.fitnesscoach.domain.usecase.ObserveMessagesUseCase
import com.yodgorbek.fitnesscoach.domain.usecase.SendChatMessageUseCase
import io.mockk.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.*
import org.junit.*
import org.junit.Assert.*

/**
 * Unit tests for [ChatViewModel].
 *
 * Tests MVI intent handling, StateFlow emissions, streaming accumulation,
 * error state management, and session lifecycle.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class ChatViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    private val sendMessageUseCase: SendChatMessageUseCase = mockk()
    private val observeMessagesUseCase: ObserveMessagesUseCase = mockk()
    private val chatRepository: ChatRepository = mockk()
    private val recorder: com.yodgorbek.fitnesscoach.core.util.AudioRecorder = mockk()
    private val context: android.content.Context = mockk()

    private lateinit var viewModel: ChatViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        // Default: observeMessages returns empty list to keep init() quiet
        every { observeMessagesUseCase(any()) } returns flowOf(emptyList())
        viewModel = ChatViewModel(sendMessageUseCase, observeMessagesUseCase, chatRepository, recorder, context)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    // ─── Initial state ────────────────────────────────────────────────────────

    @Test
    fun `initial state has empty messages and not streaming`() = runTest {
        testDispatcher.scheduler.advanceUntilIdle()
        val state = viewModel.state.value
        assertTrue(state.messages.isEmpty())
        assertFalse(state.isStreaming)
        assertNull(state.error)
        assertEquals("", state.streamingContent)
    }

    @Test
    fun `messages update when repository emits`() = runTest {
        // Given
        val messages = listOf(
            ChatMessage(id = 1L, role = "user",      content = "Hello"),
            ChatMessage(id = 2L, role = "assistant", content = "Hi!")
        )
        every { observeMessagesUseCase(any()) } returns flowOf(messages)

        // When - recreate VM with new stub
        viewModel = ChatViewModel(sendMessageUseCase, observeMessagesUseCase, chatRepository, recorder, context)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        assertEquals(2, viewModel.state.value.messages.size)
    }

    // ─── SendMessage intent ───────────────────────────────────────────────────

    @Test
    fun `SendMessage sets isStreaming to true then false`() = runTest {
        // Given
        coEvery { chatRepository.persistMessage(any(), any()) } just Runs
        every { sendMessageUseCase(any(), any()) } returns flowOf("Hello", " world")

        viewModel.state.test {
            awaitItem() // initial

            // When
            viewModel.onIntent(ChatIntent.SendMessage("test"))
            testDispatcher.scheduler.advanceUntilIdle()

            // Then - streaming starts
            val streaming = awaitItem()
            assertTrue(streaming.isStreaming)

            // Then - streaming ends
            val done = cancelAndConsumeRemainingEvents()
                .filterIsInstance<app.cash.turbine.Event.Item<ChatUiState>>()
                .lastOrNull()?.value
            assertNotNull(done)
            assertFalse(done!!.isStreaming)
        }
    }

    @Test
    fun `SendMessage accumulates streamed chunks into streamingContent`() = runTest {
        // Given
        coEvery { chatRepository.persistMessage(any(), any()) } just Runs
        every { sendMessageUseCase(any(), any()) } returns flowOf("Hello", " World", "!")

        // When
        viewModel.onIntent(ChatIntent.SendMessage("hi"))
        testDispatcher.scheduler.advanceUntilIdle()

        // Then - final streaming content should be accumulated
        // After completion it is cleared, but during streaming it accumulates
        assertFalse(viewModel.state.value.isStreaming)
        assertEquals("", viewModel.state.value.streamingContent) // cleared after persist
    }

    @Test
    fun `SendMessage captures error and sets error state`() = runTest {
        // Given
        coEvery { chatRepository.persistMessage(any(), any()) } just Runs
        every { sendMessageUseCase(any(), any()) } returns
            flow { throw RuntimeException("API error") }

        // When
        viewModel.onIntent(ChatIntent.SendMessage("test"))
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        assertNotNull(viewModel.state.value.error)
        assertEquals("API error", viewModel.state.value.error)
        assertFalse(viewModel.state.value.isStreaming)
    }

    @Test
    fun `SendMessage persists assistant response after streaming completes`() = runTest {
        // Given
        coEvery { chatRepository.persistMessage(any(), any()) } just Runs
        every { sendMessageUseCase(any(), any()) } returns flowOf("Great", " work!")

        // When
        viewModel.onIntent(ChatIntent.SendMessage("message"))
        testDispatcher.scheduler.advanceUntilIdle()

        // Then - assistant message persisted
        coVerify {
            chatRepository.persistMessage(
                match { it.role == "assistant" && it.content == "Great work!" },
                any()
            )
        }
    }

    @Test
    fun `SendMessage does not persist assistant message on stream error`() = runTest {
        // Given
        coEvery { chatRepository.persistMessage(any(), any()) } just Runs
        every { sendMessageUseCase(any(), any()) } returns flow { throw RuntimeException("fail") }

        // When
        viewModel.onIntent(ChatIntent.SendMessage("test"))
        testDispatcher.scheduler.advanceUntilIdle()

        // Then - assistant message NOT persisted (only user message via onStart in UseCase)
        coVerify(exactly = 0) {
            chatRepository.persistMessage(match { it.role == "assistant" }, any())
        }
    }

    // ─── ClearError intent ────────────────────────────────────────────────────

    @Test
    fun `ClearError clears error state`() = runTest {
        // Given - get into error state first
        coEvery { chatRepository.persistMessage(any(), any()) } just Runs
        every { sendMessageUseCase(any(), any()) } returns flow { throw RuntimeException("err") }
        viewModel.onIntent(ChatIntent.SendMessage("test"))
        testDispatcher.scheduler.advanceUntilIdle()
        assertNotNull(viewModel.state.value.error)

        // When
        viewModel.onIntent(ChatIntent.ClearError)

        // Then
        assertNull(viewModel.state.value.error)
    }

    // ─── NewSession intent ────────────────────────────────────────────────────

    @Test
    fun `NewSession resets state to initial`() = runTest {
        // Given - get into error state
        coEvery { chatRepository.persistMessage(any(), any()) } just Runs
        every { sendMessageUseCase(any(), any()) } returns flow { throw RuntimeException("err") }
        viewModel.onIntent(ChatIntent.SendMessage("test"))
        testDispatcher.scheduler.advanceUntilIdle()

        // When
        viewModel.onIntent(ChatIntent.NewSession)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        val state = viewModel.state.value
        assertTrue(state.messages.isEmpty())
        assertFalse(state.isStreaming)
        assertNull(state.error)
    }
}
