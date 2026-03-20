package com.yodgorbek.fitnesscoach.data.remote

import org.junit.Assert.*
import org.junit.Test

/**
 * Unit tests for [PromptTemplates].
 * Verifies prompts contain required fields and JSON schema instructions.
 */
class PromptTemplatesTest {

    // ─── coachSystemPrompt ────────────────────────────────────────────────────

    @Test
    fun `coachSystemPrompt contains user name`() {
        val prompt = PromptTemplates.coachSystemPrompt(userName = "Alice")
        assertTrue("Prompt should mention user name", prompt.contains("Alice"))
    }

    @Test
    fun `coachSystemPrompt contains fitness level`() {
        val prompt = PromptTemplates.coachSystemPrompt(fitnessLevel = "advanced")
        assertTrue("Prompt should mention fitness level", prompt.contains("advanced"))
    }

    @Test
    fun `coachSystemPrompt default values are sensible`() {
        val prompt = PromptTemplates.coachSystemPrompt()
        assertTrue(prompt.isNotBlank())
        assertTrue(prompt.contains("fitness"))
    }

    @Test
    fun `coachSystemPrompt is not empty`() {
        val prompt = PromptTemplates.coachSystemPrompt("Bob", "intermediate")
        assertTrue(prompt.length > 50)
    }

    // ─── workoutGenerationPrompt ──────────────────────────────────────────────

    @Test
    fun `workoutGenerationPrompt includes fitness level`() {
        val prompt = PromptTemplates.workoutGenerationPrompt(
            level     = "beginner",
            goals     = listOf("strength"),
            days      = 3,
            equipment = listOf("bodyweight")
        )
        assertTrue(prompt.contains("beginner"))
    }

    @Test
    fun `workoutGenerationPrompt includes days per week`() {
        val prompt = PromptTemplates.workoutGenerationPrompt(
            level     = "intermediate",
            goals     = listOf("endurance"),
            days      = 5,
            equipment = listOf("dumbbells")
        )
        assertTrue("Prompt should contain days count", prompt.contains("5"))
    }

    @Test
    fun `workoutGenerationPrompt includes all goals`() {
        val goals  = listOf("weight loss", "endurance", "flexibility")
        val prompt = PromptTemplates.workoutGenerationPrompt(
            level = "beginner", goals = goals, days = 3, equipment = listOf("bodyweight")
        )
        goals.forEach { goal ->
            assertTrue("Prompt should contain goal: $goal", prompt.contains(goal))
        }
    }

    @Test
    fun `workoutGenerationPrompt includes all equipment`() {
        val equipment = listOf("barbell", "dumbbells", "resistance bands")
        val prompt    = PromptTemplates.workoutGenerationPrompt(
            level = "advanced", goals = listOf("strength"), days = 4, equipment = equipment
        )
        equipment.forEach { item ->
            assertTrue("Prompt should contain equipment: $item", prompt.contains(item))
        }
    }

    @Test
    fun `workoutGenerationPrompt instructs JSON-only response`() {
        val prompt = PromptTemplates.workoutGenerationPrompt(
            level     = "beginner",
            goals     = listOf("general fitness"),
            days      = 3,
            equipment = listOf("bodyweight")
        )
        assertTrue("Prompt should request JSON format", prompt.contains("JSON"))
    }

    @Test
    fun `workoutGenerationPrompt contains required JSON schema fields`() {
        val prompt = PromptTemplates.workoutGenerationPrompt(
            level     = "beginner",
            goals     = listOf("general fitness"),
            days      = 3,
            equipment = listOf("bodyweight")
        )
        assertTrue(prompt.contains("title"))
        assertTrue(prompt.contains("exercises"))
        assertTrue(prompt.contains("sets"))
        assertTrue(prompt.contains("reps"))
        assertTrue(prompt.contains("rest"))
    }
}
