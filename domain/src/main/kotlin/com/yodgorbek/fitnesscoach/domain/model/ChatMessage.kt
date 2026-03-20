package com.yodgorbek.fitnesscoach.domain.model

data class ChatMessage(
    val id: Long = 0,
    val role: String,       // "user" | "assistant"
    val content: String,
    val timestamp: Long = System.currentTimeMillis()
)
