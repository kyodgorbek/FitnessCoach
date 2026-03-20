package com.yodgorbek.fitnesscoach.domain.usecase

import com.yodgorbek.fitnesscoach.domain.model.ChatMessage
import com.yodgorbek.fitnesscoach.domain.repository.ChatRepository
import kotlinx.coroutines.flow.Flow

class ObserveMessagesUseCase(private val repo: ChatRepository) {
    operator fun invoke(sessionId: String): Flow<List<ChatMessage>> =
        repo.observeMessages(sessionId)
}
