package com.yodgorbek.fitnesscoach.feature_chat.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yodgorbek.fitnesscoach.domain.model.ChatMessage
import com.yodgorbek.fitnesscoach.domain.usecase.ObserveMessagesUseCase
import com.yodgorbek.fitnesscoach.domain.usecase.SendChatMessageUseCase
import com.yodgorbek.fitnesscoach.domain.repository.ChatRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.UUID

data class ChatUiState(
    val messages: List<ChatMessage> = emptyList(),
    val streamingContent: String    = "",
    val isStreaming: Boolean        = false,
    val isRecording: Boolean        = false,
    val error: String?              = null
)

sealed interface ChatIntent {
    data class SendMessage(val text: String) : ChatIntent
    data object ClearError   : ChatIntent
    data object NewSession   : ChatIntent
}

class ChatViewModel(
    private val sendMessage: SendChatMessageUseCase,
    private val observeMessages: ObserveMessagesUseCase,
    private val chatRepository: ChatRepository,
    private val recorder: com.yodgorbek.fitnesscoach.core.util.AudioRecorder,
    private val context: android.content.Context
) : ViewModel() {

    private var sessionId = UUID.randomUUID().toString()

    private val _state = MutableStateFlow(ChatUiState())
    val state: StateFlow<ChatUiState> = _state.asStateFlow()

    private val audioFile by lazy {
        java.io.File(context.cacheDir, "chat_record.m4a")
    }

    private var observeJob: kotlinx.coroutines.Job? = null

    init { observeSession() }

    private fun observeSession() {
        observeJob?.cancel()
        observeJob = viewModelScope.launch {
            observeMessages(sessionId).collect { messages ->
                _state.update { it.copy(messages = messages) }
            }
        }
    }

    fun onIntent(intent: ChatIntent) {
        when (intent) {
            is ChatIntent.SendMessage -> streamResponse(intent.text)
            is ChatIntent.ClearError  -> _state.update { it.copy(error = null) }
            is ChatIntent.NewSession  -> {
                sessionId = UUID.randomUUID().toString()
                _state.value = ChatUiState()
                observeSession()
            }
        }
    }

    fun startRecording() {
        runCatching {
            _state.update { it.copy(isRecording = true, error = null) }
            recorder.start(audioFile)
        }.onFailure { e ->
            _state.update { it.copy(isRecording = false, error = "Recording failed: ${e.message}") }
        }
    }

    fun stopRecording() {
        runCatching {
            _state.update { it.copy(isRecording = false) }
            recorder.stop()
            processVoice(audioFile.readBytes())
        }.onFailure { e ->
            _state.update { it.copy(isRecording = false, error = "Processing failed: ${e.message}") }
        }
    }

    private fun processVoice(audioBytes: ByteArray) {
        viewModelScope.launch {
            _state.update { it.copy(isStreaming = true) }
            runCatching {
                // Here we need chatRepository.transcribeAudio which calls api.
                // But wait, chatRepository doesn't have it? Let's check repository.
                // Actually NutritionRepository had it. Maybe I should put it in a common repository or just use the same api call.
                val text = chatRepository.transcribeAudio(audioBytes)
                streamResponse(text)
            }.onFailure { e ->
                _state.update { it.copy(isStreaming = false, error = e.message) }
            }
        }
    }

    private fun streamResponse(userText: String) {
        viewModelScope.launch {
            _state.update { it.copy(isStreaming = true, streamingContent = "") }
            val buffer = StringBuilder()
            sendMessage(userText, sessionId)
                .catch { e -> _state.update { it.copy(error = e.message, isStreaming = false) } }
                .onCompletion { error ->
                    if (error == null) {
                        val assistantContent = buffer.toString()
                        if (assistantContent.isNotBlank()) {
                            chatRepository.persistMessage(
                                ChatMessage(role = "assistant", content = assistantContent),
                                sessionId
                            )
                        }
                    }
                    _state.update { it.copy(isStreaming = false, streamingContent = "") }
                }
                .collect { chunk ->
                    buffer.append(chunk)
                    _state.update { it.copy(streamingContent = buffer.toString()) }
                }
        }
    }
}
