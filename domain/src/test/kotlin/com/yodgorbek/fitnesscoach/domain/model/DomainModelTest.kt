package com.yodgorbek.fitnesscoach.domain.model

import org.junit.Assert.*
import org.junit.Test

/**
 * Unit tests for domain model data classes.
 * Verifies equality, defaults, and structural correctness.
 */
class DomainModelTest {

    // ─── ChatMessage ──────────────────────────────────────────────────────────

    @Test
    fun `ChatMessage equality is based on all fields`() {
        val msg1 = ChatMessage(id = 1L, role = "user", content = "Hello", timestamp = 1000L)
        val msg2 = ChatMessage(id = 1L, role = "user", content = "Hello", timestamp = 1000L)
        val msg3 = ChatMessage(id = 2L, role = "user", content = "Hello", timestamp = 1000L)

        assertEquals(msg1, msg2)
        assertNotEquals(msg1, msg3)
    }

    @Test
    fun `ChatMessage default id is zero`() {
        val msg = ChatMessage(role = "user", content = "test")
        assertEquals(0L, msg.id)
    }

    @Test
    fun `ChatMessage timestamp defaults to current time`() {
        val before = System.currentTimeMillis()
        val msg = ChatMessage(role = "user", content = "test")
        val after = System.currentTimeMillis()
        assertTrue(msg.timestamp in before..after)
    }

    @Test
    fun `ChatMessage copy works correctly`() {
        val original = ChatMessage(id = 1L, role = "user", content = "original")
        val copied   = original.copy(content = "updated")
        assertEquals(1L, copied.id)
        assertEquals("user", copied.role)
        assertEquals("updated", copied.content)
    }

    @Test
    fun `ChatMessage role can be user or assistant`() {
        val userMsg      = ChatMessage(role = "user",      content = "question")
        val assistantMsg = ChatMessage(role = "assistant", content = "answer")
        assertEquals("user",      userMsg.role)
        assertEquals("assistant", assistantMsg.role)
    }

    // ─── WorkoutPlan ──────────────────────────────────────────────────────────

    @Test
    fun `WorkoutPlan contains correct number of days`() {
        val plan = WorkoutPlan(
            id    = "p1",
            title = "3-Day Split",
            days  = listOf(
                WorkoutDay("Monday",    "Push",  emptyList()),
                WorkoutDay("Wednesday", "Pull",  emptyList()),
                WorkoutDay("Friday",    "Legs",  emptyList())
            )
        )
        assertEquals(3, plan.days.size)
    }

    @Test
    fun `WorkoutDay contains correct exercises`() {
        val day = WorkoutDay(
            day       = "Monday",
            focus     = "Upper Body",
            exercises = listOf(
                Exercise("Bench Press", 4, "8-10", "90s"),
                Exercise("OHP",         3, "10",   "60s")
            )
        )
        assertEquals(2, day.exercises.size)
        assertEquals("Bench Press", day.exercises[0].name)
        assertEquals(4, day.exercises[0].sets)
        assertEquals("8-10", day.exercises[0].reps)
    }

    @Test
    fun `Exercise default notes is empty string`() {
        val exercise = Exercise(name = "Squat", sets = 3, reps = "10", rest = "60s")
        assertEquals("", exercise.notes)
    }

    @Test
    fun `WorkoutPlan timestamp defaults to current time`() {
        val before = System.currentTimeMillis()
        val plan   = WorkoutPlan(id = "p1", title = "Test", days = emptyList())
        val after  = System.currentTimeMillis()
        assertTrue(plan.createdAt in before..after)
    }

    @Test
    fun `WorkoutPlan can have zero days`() {
        val plan = WorkoutPlan(id = "empty", title = "Empty Plan", days = emptyList())
        assertTrue(plan.days.isEmpty())
    }

    // ─── UserProgress ─────────────────────────────────────────────────────────

    @Test
    fun `UserProgress default id is zero`() {
        val progress = UserProgress(weightKg = 80f, workoutsCompleted = 5, currentStreak = 2)
        assertEquals(0L, progress.id)
    }

    @Test
    fun `UserProgress stores weight precisely`() {
        val progress = UserProgress(weightKg = 73.4f, workoutsCompleted = 0, currentStreak = 0)
        assertEquals(73.4f, progress.weightKg!!, 0.01f)
    }

    @Test
    fun `UserProgress equality based on all fields`() {
        val p1 = UserProgress(id = 1L, weightKg = 80f, workoutsCompleted = 5, currentStreak = 3, recordedAt = 1000L)
        val p2 = UserProgress(id = 1L, weightKg = 80f, workoutsCompleted = 5, currentStreak = 3, recordedAt = 1000L)
        assertEquals(p1, p2)
    }

    // ─── UserProfile ──────────────────────────────────────────────────────────

    @Test
    fun `UserProfile has sensible defaults`() {
        val profile = UserProfile()
        assertEquals("",          profile.name)
        assertEquals("beginner",  profile.fitnessLevel)
        assertTrue(profile.goals.isEmpty())
        assertEquals(3,           profile.daysPerWeek)
        assertEquals(listOf("bodyweight"), profile.availableEquipment)
    }

    @Test
    fun `UserProfile copy allows partial updates`() {
        val profile = UserProfile()
        val updated = profile.copy(fitnessLevel = "advanced", daysPerWeek = 5)
        assertEquals("advanced", updated.fitnessLevel)
        assertEquals(5,          updated.daysPerWeek)
        assertEquals("beginner", profile.fitnessLevel) // original unchanged
    }
}
