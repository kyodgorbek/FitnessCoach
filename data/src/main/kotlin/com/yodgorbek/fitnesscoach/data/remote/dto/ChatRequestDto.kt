package com.yodgorbek.fitnesscoach.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ChatRequestDto(
    val model: String,
    val messages: List<ChatMessageDto>,
    val stream: Boolean,
    @SerialName("max_tokens") val maxTokens: Int,
    val temperature: Double
)

@Serializable
data class ChatMessageDto(val role: String, val content: String)

@Serializable
data class ChatResponseDto(val choices: List<ChoiceDto>)

@Serializable
data class ChoiceDto(val message: ChatMessageDto)

@Serializable
data class StreamChunkDto(val choices: List<StreamChoiceDto>)

@Serializable
data class StreamChoiceDto(val delta: DeltaDto)

@Serializable
data class DeltaDto(val content: String? = null)

@Serializable
data class TranscriptionResponseDto(val text: String)
