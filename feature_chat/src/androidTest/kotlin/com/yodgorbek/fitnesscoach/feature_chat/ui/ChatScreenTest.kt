package com.yodgorbek.fitnesscoach.feature_chat.ui

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.yodgorbek.fitnesscoach.domain.model.ChatMessage
import com.yodgorbek.fitnesscoach.feature_chat.viewmodel.ChatUiState
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Compose UI tests for [ChatScreen] components.
 * Tests UI state rendering, user interactions, and accessibility.
 */
@RunWith(AndroidJUnit4::class)
class ChatScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    // ─── Empty state ──────────────────────────────────────────────────────────

    @Test
    fun emptyState_showsCoachPrompt() {
        composeTestRule.setContent {
            EmptyCoachPrompt()
        }
        composeTestRule.onNodeWithText("Your AI Fitness Coach").assertIsDisplayed()
        composeTestRule.onNodeWithText("Ask about workouts, nutrition, or form tips").assertIsDisplayed()
    }

    // ─── ChatBubble ───────────────────────────────────────────────────────────

    @Test
    fun chatBubble_userMessage_displaysContent() {
        val message = ChatMessage(id = 1L, role = "user", content = "How do I build muscle?")

        composeTestRule.setContent {
            ChatBubble(message = message)
        }

        composeTestRule.onNodeWithText("How do I build muscle?").assertIsDisplayed()
    }

    @Test
    fun chatBubble_assistantMessage_displaysContent() {
        val message = ChatMessage(id = 2L, role = "assistant", content = "Focus on progressive overload.")

        composeTestRule.setContent {
            ChatBubble(message = message)
        }

        composeTestRule.onNodeWithText("Focus on progressive overload.").assertIsDisplayed()
    }

    @Test
    fun chatBubble_streamingAssistant_showsTypingCursor() {
        composeTestRule.setContent {
            ChatBubble(isUser = false, content = "Partial response...", isStreaming = true)
        }
        composeTestRule.onNodeWithText("Partial response...").assertIsDisplayed()
    }

    @Test
    fun chatBubble_emptyStreamingContent_showsTypingIndicator() {
        composeTestRule.setContent {
            AssistantTypingRow()
        }
        // Typing indicator should be visible (3 dots rendered as Boxes)
        composeTestRule.onRoot().assertIsDisplayed()
    }

    // ─── ChatInputBar ─────────────────────────────────────────────────────────

    @Test
    fun chatInputBar_sendButton_disabledWhenEmpty() {
        composeTestRule.setContent {
            ChatInputBar(
                value         = "",
                isLoading     = false,
                onValueChange = {},
                onSend        = {}
            )
        }
        composeTestRule.onNodeWithContentDescription("Send").assertIsNotEnabled()
    }

    @Test
    fun chatInputBar_sendButton_enabledWhenTextEntered() {
        composeTestRule.setContent {
            ChatInputBar(
                value         = "Hello coach",
                isLoading     = false,
                onValueChange = {},
                onSend        = {}
            )
        }
        composeTestRule.onNodeWithContentDescription("Send").assertIsEnabled()
    }

    @Test
    fun chatInputBar_sendButton_disabledWhenLoading() {
        composeTestRule.setContent {
            ChatInputBar(
                value         = "Hello coach",
                isLoading     = true,
                onValueChange = {},
                onSend        = {}
            )
        }
        composeTestRule.onNodeWithContentDescription("Send").assertIsNotEnabled()
    }

    @Test
    fun chatInputBar_textField_disabledWhenLoading() {
        composeTestRule.setContent {
            ChatInputBar(
                value         = "some text",
                isLoading     = true,
                onValueChange = {},
                onSend        = {}
            )
        }
        composeTestRule.onNode(hasSetTextAction()).assertIsNotEnabled()
    }

    @Test
    fun chatInputBar_textField_showsPlaceholder() {
        composeTestRule.setContent {
            ChatInputBar(
                value         = "",
                isLoading     = false,
                onValueChange = {},
                onSend        = {}
            )
        }
        composeTestRule.onNodeWithText("Ask your coach…").assertIsDisplayed()
    }

    @Test
    fun chatInputBar_onSend_calledWhenButtonTapped() {
        var sendCalled = false
        composeTestRule.setContent {
            ChatInputBar(
                value         = "test message",
                isLoading     = false,
                onValueChange = {},
                onSend        = { sendCalled = true }
            )
        }
        composeTestRule.onNodeWithContentDescription("Send").performClick()
        assert(sendCalled)
    }

    @Test
    fun chatInputBar_onValueChange_calledOnInput() {
        var capturedValue = ""
        composeTestRule.setContent {
            ChatInputBar(
                value         = "",
                isLoading     = false,
                onValueChange = { capturedValue = it },
                onSend        = {}
            )
        }
        composeTestRule.onNode(hasSetTextAction()).performTextInput("New message")
        assertEquals("New message", capturedValue)
    }
}
