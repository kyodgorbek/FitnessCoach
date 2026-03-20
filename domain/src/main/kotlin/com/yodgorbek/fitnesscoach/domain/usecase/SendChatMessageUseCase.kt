package com.yodgorbek.fitnesscoach.domain.usecase

import com.yodgorbek.fitnesscoach.domain.model.ChatMessage
import com.yodgorbek.fitnesscoach.domain.repository.ChatRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.onStart

class SendChatMessageUseCase(private val repo: ChatRepository) {
    operator fun invoke(userMessage: String, sessionId: String): Flow<String> =
        repo.streamResponse(userMessage, sessionId)
            .onStart {
                repo.persistMessage(
                    ChatMessage(role = "user", content = userMessage),
                    sessionId
                )
            }
}
