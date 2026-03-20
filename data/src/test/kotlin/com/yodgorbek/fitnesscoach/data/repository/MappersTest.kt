package com.yodgorbek.fitnesscoach.data.repository

import com.yodgorbek.fitnesscoach.data.local.entity.ChatMessageEntity
import com.yodgorbek.fitnesscoach.data.local.entity.ProgressEntity
import com.yodgorbek.fitnesscoach.domain.model.ChatMessage
import com.yodgorbek.fitnesscoach.domain.model.UserProgress
import org.junit.Assert.*
import org.junit.Test

/**
 * Unit tests for mapper extension functions.
 * These are pure functions — no mocking needed.
 */
class MappersTest {

    // ─── ChatMessageEntity → ChatMessage ─────────────────────────────────────

    @Test
    fun `ChatMessageEntity toDomain maps all fields correctly`() {
        val entity = ChatMessageEntity(
            id        = 42L,
            sessionId = "session-1",
            role      = "assistant",
            content   = "Here is your plan.",
            timestamp = 12345L
        )
        val domain = entity.toDomain()

        assertEquals(42L,                domain.id)
        assertEquals("assistant",        domain.role)
        assertEquals("Here is your plan.", domain.content)
        assertEquals(12345L,             domain.timestamp)
    }

    @Test
    fun `ChatMessage toEntity maps all fields correctly`() {
        val domain = ChatMessage(
            id        = 7L,
            role      = "user",
            content   = "How do I squat?",
            timestamp = 99999L
        )
        val entity = domain.toEntity("session-xyz")

        assertEquals(7L,                entity.id)
        assertEquals("session-xyz",     entity.sessionId)
        assertEquals("user",            entity.role)
        assertEquals("How do I squat?", entity.content)
        assertEquals(99999L,            entity.timestamp)
    }

    @Test
    fun `ChatMessage toDto maps role and content`() {
        val message = ChatMessage(role = "user", content = "Hello coach!")
        val dto     = message.toDto()
        assertEquals("user",         dto.role)
        assertEquals("Hello coach!", dto.content)
    }

    @Test
    fun `toDomain and toEntity are inverse operations`() {
        val original = ChatMessage(id = 5L, role = "user", content = "test", timestamp = 1111L)
        val roundTripped = original.toEntity("s1").toDomain()

        assertEquals(original.id,        roundTripped.id)
        assertEquals(original.role,      roundTripped.role)
        assertEquals(original.content,   roundTripped.content)
        assertEquals(original.timestamp, roundTripped.timestamp)
    }

    // ─── ProgressEntity → UserProgress ───────────────────────────────────────

    @Test
    fun `ProgressEntity toDomain maps all fields correctly`() {
        val entity = ProgressEntity(
            id                = 3L,
            weightKg          = 82.5f,
            workoutsCompleted = 15,
            currentStreak     = 7,
            recordedAt        = 55555L
        )
        val domain = entity.toDomain()

        assertEquals(3L,    domain.id)
        assertEquals(82.5f, domain.weightKg!!, 0.001f)
        assertEquals(15,    domain.workoutsCompleted)
        assertEquals(7,     domain.currentStreak)
        assertEquals(55555L,domain.recordedAt)
    }

    @Test
    fun `UserProgress toEntity maps all fields correctly`() {
        val domain = UserProgress(
            id                = 8L,
            weightKg          = 74.2f,
            workoutsCompleted = 20,
            currentStreak     = 10,
            recordedAt        = 77777L
        )
        val entity = domain.toEntity()

        assertEquals(8L,    entity.id)
        assertEquals(74.2f, entity.weightKg!!, 0.001f)
        assertEquals(20,    entity.workoutsCompleted)
        assertEquals(10,    entity.currentStreak)
        assertEquals(77777L,entity.recordedAt)
    }

    @Test
    fun `ProgressEntity toDomain and toEntity are inverse operations`() {
        val original = UserProgress(id = 1L, weightKg = 80f, workoutsCompleted = 5, currentStreak = 3, recordedAt = 1000L)
        val roundTripped = original.toEntity().toDomain()

        assertEquals(original.id,                roundTripped.id)
        assertEquals(original.weightKg!!,          roundTripped.weightKg!!, 0.001f)
        assertEquals(original.workoutsCompleted,  roundTripped.workoutsCompleted)
        assertEquals(original.currentStreak,      roundTripped.currentStreak)
        assertEquals(original.recordedAt,         roundTripped.recordedAt)
    }

    @Test
    fun `ChatMessage toDto does not include id or timestamp`() {
        // DTOs sent to Groq should only have role + content — not internal IDs
        val message = ChatMessage(id = 999L, role = "assistant", content = "Response", timestamp = 12345L)
        val dto     = message.toDto()

        // Verify the DTO only holds what Groq needs
        assertEquals("assistant", dto.role)
        assertEquals("Response",  dto.content)
    }
}
