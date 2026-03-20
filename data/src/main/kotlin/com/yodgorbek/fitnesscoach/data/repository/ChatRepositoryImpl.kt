package com.yodgorbek.fitnesscoach.data.repository

import com.yodgorbek.fitnesscoach.data.local.dao.ChatDao
import com.yodgorbek.fitnesscoach.data.remote.GroqApiService
import com.yodgorbek.fitnesscoach.data.remote.PromptTemplates
import com.yodgorbek.fitnesscoach.domain.model.ChatMessage
import com.yodgorbek.fitnesscoach.domain.repository.ChatRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking

class ChatRepositoryImpl(
    private val api: GroqApiService,
    private val dao: ChatDao
) : ChatRepository {

    override fun streamResponse(userMessage: String, sessionId: String): Flow<String> = flow {
        val dbMessages = dao.getRecentMessages(sessionId, 10).map { it.toDomain().toDto() }.reversed()
        val finalMessages = if (dbMessages.isNotEmpty() && dbMessages.last().content == userMessage && dbMessages.last().role == "user") {
            dbMessages
        } else {
            dbMessages + listOf(com.yodgorbek.fitnesscoach.data.remote.dto.ChatMessageDto("user", userMessage))
        }
        
        emitAll(api.streamChat(
            messages     = finalMessages,
            systemPrompt = PromptTemplates.coachSystemPrompt()
        ))
    }

    override fun observeMessages(sessionId: String): Flow<List<ChatMessage>> =
        dao.observeSession(sessionId).map { list -> list.map { it.toDomain() } }

    override suspend fun persistMessage(message: ChatMessage, sessionId: String) {
        dao.insertMessage(message.toEntity(sessionId))
    }

    override suspend fun clearSession(sessionId: String) = dao.clearSession(sessionId)

    override suspend fun transcribeAudio(audioBytes: ByteArray): String {
        return api.transcribeAudio(audioBytes)
    }
}
