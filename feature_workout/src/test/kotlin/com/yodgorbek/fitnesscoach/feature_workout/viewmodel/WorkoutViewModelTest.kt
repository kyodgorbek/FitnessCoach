package com.yodgorbek.fitnesscoach.feature_workout.viewmodel

import app.cash.turbine.test
import com.yodgorbek.fitnesscoach.domain.model.*
import com.yodgorbek.fitnesscoach.domain.repository.WorkoutRepository
import com.yodgorbek.fitnesscoach.domain.usecase.GenerateWorkoutPlanUseCase
import io.mockk.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.*
import org.junit.*
import org.junit.Assert.*

@OptIn(ExperimentalCoroutinesApi::class)
class WorkoutViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    private val generatePlanUseCase: GenerateWorkoutPlanUseCase = mockk()
    private val workoutRepository: WorkoutRepository = mockk()
    private val progressRepository: com.yodgorbek.fitnesscoach.domain.repository.ProgressRepository = mockk()

    private lateinit var viewModel: WorkoutViewModel

    private val fakePlan = WorkoutPlan(
        id    = "plan-test-1",
        title = "Test Plan",
        days  = listOf(
            WorkoutDay("Monday", "Upper Body", listOf(
                Exercise("Bench Press", 4, "8-10", "90s")
            ))
        )
    )

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        every { workoutRepository.observeAllPlans() } returns flowOf(emptyList())
        viewModel = WorkoutViewModel(generatePlanUseCase, workoutRepository, progressRepository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    // ─── Initial state ─────────────────────────────────────────────────────────

    @Test
    fun `initial state has empty plans and not generating`() = runTest {
        testDispatcher.scheduler.advanceUntilIdle()
        val state = viewModel.state.value
        assertTrue(state.plans.isEmpty())
        assertFalse(state.isGenerating)
        assertNull(state.error)
    }

    @Test
    fun `plans update when repository emits`() = runTest {
        every { workoutRepository.observeAllPlans() } returns flowOf(listOf(fakePlan))
        viewModel = WorkoutViewModel(generatePlanUseCase, workoutRepository,progressRepository)
        testDispatcher.scheduler.advanceUntilIdle()
        assertEquals(1, viewModel.state.value.plans.size)
        assertEquals("Test Plan", viewModel.state.value.plans.first().title)
    }

    // ─── GeneratePlan intent ──────────────────────────────────────────────────

    @Test
    fun `GeneratePlan sets isGenerating to true then false on success`() = runTest {
        coEvery { generatePlanUseCase(any(), any(), any(), any()) } returns fakePlan
        coEvery { workoutRepository.savePlan(any()) } just Runs

        viewModel.state.test {
            awaitItem() // initial

            viewModel.onIntent(WorkoutIntent.GeneratePlan())
            testDispatcher.scheduler.advanceUntilIdle()

            // isGenerating should have been true at some point, then false
            val remaining = cancelAndConsumeRemainingEvents()
                .filterIsInstance<app.cash.turbine.Event.Item<WorkoutUiState>>()
                .map { it.value }

            assertTrue(remaining.any { it.isGenerating })
            assertFalse(remaining.last().isGenerating)
        }
    }

    @Test
    fun `GeneratePlan saves plan and sets currentPlan on success`() = runTest {
        coEvery { generatePlanUseCase(any(), any(), any(), any()) } returns fakePlan
        coEvery { workoutRepository.savePlan(any()) } just Runs

        viewModel.onIntent(WorkoutIntent.GeneratePlan())
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals(fakePlan, viewModel.state.value.currentPlan)
        coVerify(exactly = 1) { workoutRepository.savePlan(fakePlan) }
    }

    @Test
    fun `GeneratePlan sets error on failure`() = runTest {
        coEvery { generatePlanUseCase(any(), any(), any(), any()) } throws
            RuntimeException("Rate limit exceeded")

        viewModel.onIntent(WorkoutIntent.GeneratePlan())
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals("Rate limit exceeded", viewModel.state.value.error)
        assertFalse(viewModel.state.value.isGenerating)
    }

    @Test
    fun `GeneratePlan does not save plan on failure`() = runTest {
        coEvery { generatePlanUseCase(any(), any(), any(), any()) } throws RuntimeException("fail")

        viewModel.onIntent(WorkoutIntent.GeneratePlan())
        testDispatcher.scheduler.advanceUntilIdle()

        coVerify(exactly = 0) { workoutRepository.savePlan(any()) }
    }

    // ─── MarkCompleted intent ─────────────────────────────────────────────────

    @Test
    fun `MarkCompleted calls repository and logs progress`() = runTest {
        coEvery { workoutRepository.markCompleted(any()) } just Runs
        coEvery { progressRepository.getStreak() } returns 5
        coEvery { progressRepository.addEntry(any()) } just Runs

        viewModel.onIntent(WorkoutIntent.MarkCompleted("plan-test-1"))
        testDispatcher.scheduler.advanceUntilIdle()

        coVerify(exactly = 1) { workoutRepository.markCompleted("plan-test-1") }
        coVerify(exactly = 1) { progressRepository.addEntry(any()) }
    }

    // ─── SelectPlan intent ────────────────────────────────────────────────────

    @Test
    fun `SelectPlan updates currentPlan in state`() = runTest {
        viewModel.onIntent(WorkoutIntent.SelectPlan(fakePlan))
        assertEquals(fakePlan, viewModel.state.value.currentPlan)
    }

    // ─── ClearError intent ────────────────────────────────────────────────────

    @Test
    fun `ClearError removes error from state`() = runTest {
        coEvery { generatePlanUseCase(any(), any(), any(), any()) } throws RuntimeException("err")
        viewModel.onIntent(WorkoutIntent.GeneratePlan())
        testDispatcher.scheduler.advanceUntilIdle()
        assertNotNull(viewModel.state.value.error)

        viewModel.onIntent(WorkoutIntent.ClearError)
        assertNull(viewModel.state.value.error)
    }
}
