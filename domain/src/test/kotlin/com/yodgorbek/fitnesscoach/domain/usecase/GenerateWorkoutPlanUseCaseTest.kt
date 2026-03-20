package com.yodgorbek.fitnesscoach.domain.usecase

import com.yodgorbek.fitnesscoach.domain.model.*
import com.yodgorbek.fitnesscoach.domain.repository.WorkoutRepository
import io.mockk.*
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

/**
 * Unit tests for [GenerateWorkoutPlanUseCase].
 *
 * Verifies:
 *  - Correct parameters are forwarded to the repository
 *  - Sensible defaults are applied when none provided
 *  - Repository result is returned unchanged
 *  - Exceptions propagate to the caller
 */
class GenerateWorkoutPlanUseCaseTest {

    private val workoutRepository: WorkoutRepository = mockk()
    private lateinit var useCase: GenerateWorkoutPlanUseCase

    private val fakePlan = WorkoutPlan(
        id    = "plan-1",
        title = "Beginner Full Body 3x/week",
        days  = listOf(
            WorkoutDay(
                day       = "Monday",
                focus     = "Full Body",
                exercises = listOf(
                    Exercise(name = "Push-up",     sets = 3, reps = "10-15", rest = "60s"),
                    Exercise(name = "Bodyweight Squat", sets = 3, reps = "12", rest = "60s"),
                    Exercise(name = "Plank",       sets = 3, reps = "30s",  rest = "45s")
                )
            ),
            WorkoutDay(
                day       = "Wednesday",
                focus     = "Full Body",
                exercises = listOf(
                    Exercise(name = "Pull-up",     sets = 3, reps = "6-8",  rest = "90s"),
                    Exercise(name = "Lunge",       sets = 3, reps = "10",   rest = "60s")
                )
            )
        )
    )

    @Before
    fun setUp() {
        useCase = GenerateWorkoutPlanUseCase(workoutRepository)
    }

    // ─── Default parameters ────────────────────────────────────────────────────

    @Test
    fun `invoke with defaults uses beginner level 3 days bodyweight`() = runTest {
        coEvery { workoutRepository.generatePlan(any(), any(), any(), any()) } returns fakePlan

        useCase()

        coVerify {
            workoutRepository.generatePlan(
                fitnessLevel = "beginner",
                goals        = listOf("general fitness"),
                daysPerWeek  = 3,
                equipment    = listOf("bodyweight")
            )
        }
    }

    // ─── Parameter forwarding ─────────────────────────────────────────────────

    @Test
    fun `invoke forwards all custom parameters to repository`() = runTest {
        coEvery { workoutRepository.generatePlan(any(), any(), any(), any()) } returns fakePlan

        useCase(
            fitnessLevel = "advanced",
            goals        = listOf("hypertrophy", "strength"),
            daysPerWeek  = 6,
            equipment    = listOf("barbell", "dumbbells", "cable machine")
        )

        coVerify {
            workoutRepository.generatePlan(
                fitnessLevel = "advanced",
                goals        = listOf("hypertrophy", "strength"),
                daysPerWeek  = 6,
                equipment    = listOf("barbell", "dumbbells", "cable machine")
            )
        }
    }

    @Test
    fun `invoke with intermediate level is forwarded correctly`() = runTest {
        coEvery { workoutRepository.generatePlan(any(), any(), any(), any()) } returns fakePlan

        useCase(fitnessLevel = "intermediate", goals = listOf("weight loss"), daysPerWeek = 4)

        coVerify {
            workoutRepository.generatePlan(
                fitnessLevel = "intermediate",
                goals        = listOf("weight loss"),
                daysPerWeek  = 4,
                equipment    = listOf("bodyweight")   // default
            )
        }
    }

    // ─── Return value ─────────────────────────────────────────────────────────

    @Test
    fun `invoke returns plan from repository unchanged`() = runTest {
        coEvery { workoutRepository.generatePlan(any(), any(), any(), any()) } returns fakePlan

        val result = useCase()

        assertEquals("plan-1", result.id)
        assertEquals("Beginner Full Body 3x/week", result.title)
        assertEquals(2, result.days.size)
        assertEquals(3, result.days.first().exercises.size)
    }

    @Test
    fun `invoke returns plan with correct exercise structure`() = runTest {
        coEvery { workoutRepository.generatePlan(any(), any(), any(), any()) } returns fakePlan

        val result = useCase()

        val firstExercise = result.days.first().exercises.first()
        assertEquals("Push-up", firstExercise.name)
        assertEquals(3, firstExercise.sets)
        assertEquals("10-15", firstExercise.reps)
        assertEquals("60s", firstExercise.rest)
    }

    // ─── Error handling ───────────────────────────────────────────────────────

    @Test(expected = Exception::class)
    fun `invoke rethrows API exceptions`() = runTest {
        coEvery { workoutRepository.generatePlan(any(), any(), any(), any()) } throws
            Exception("Groq API rate limit exceeded")
        useCase()
    }

    @Test(expected = IllegalStateException::class)
    fun `invoke rethrows illegal state exception`() = runTest {
        coEvery { workoutRepository.generatePlan(any(), any(), any(), any()) } throws
            IllegalStateException("JSON parse error")
        useCase()
    }

    // ─── Repository call count ────────────────────────────────────────────────

    @Test
    fun `invoke calls repository exactly once per invocation`() = runTest {
        coEvery { workoutRepository.generatePlan(any(), any(), any(), any()) } returns fakePlan

        useCase()
        useCase()

        coVerify(exactly = 2) { workoutRepository.generatePlan(any(), any(), any(), any()) }
    }
}
