package com.yodgorbek.fitnesscoach.domain.repository

import com.yodgorbek.fitnesscoach.domain.model.ChatMessage
import kotlinx.coroutines.flow.Flow

interface ChatRepository {
    fun streamResponse(userMessage: String, sessionId: String): Flow<String>
    fun observeMessages(sessionId: String): Flow<List<ChatMessage>>
    suspend fun persistMessage(message: ChatMessage, sessionId: String)
    suspend fun clearSession(sessionId: String)
    suspend fun transcribeAudio(audioBytes: ByteArray): String
}
