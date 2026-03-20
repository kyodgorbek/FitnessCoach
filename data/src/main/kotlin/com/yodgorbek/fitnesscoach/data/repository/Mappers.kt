package com.yodgorbek.fitnesscoach.data.repository

import com.yodgorbek.fitnesscoach.data.local.entity.*
import com.yodgorbek.fitnesscoach.data.remote.dto.ChatMessageDto
import com.yodgorbek.fitnesscoach.domain.model.*

fun ChatMessageEntity.toDomain() = ChatMessage(id = id, role = role, content = content, timestamp = timestamp)
fun ChatMessage.toEntity(sessionId: String) = ChatMessageEntity(id = id, sessionId = sessionId, role = role, content = content, timestamp = timestamp)
fun ChatMessage.toDto() = ChatMessageDto(role = role, content = content)

fun ProgressEntity.toDomain() = UserProgress(id = id, weightKg = weightKg, workoutsCompleted = workoutsCompleted, currentStreak = currentStreak, recordedAt = recordedAt)
fun UserProgress.toEntity() = ProgressEntity(id = id, weightKg = weightKg, workoutsCompleted = workoutsCompleted, currentStreak = currentStreak, recordedAt = recordedAt)
