package com.yodgorbek.fitnesscoach.feature_progress.viewmodel

import app.cash.turbine.test
import com.yodgorbek.fitnesscoach.domain.model.UserProgress
import com.yodgorbek.fitnesscoach.domain.repository.ProgressRepository
import com.yodgorbek.fitnesscoach.domain.usecase.ObserveProgressUseCase
import io.mockk.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.*
import org.junit.*
import org.junit.Assert.*

@OptIn(ExperimentalCoroutinesApi::class)
class ProgressViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private val observeProgressUseCase: ObserveProgressUseCase = mockk()
    private val progressRepository: ProgressRepository = mockk()
    private lateinit var viewModel: ProgressViewModel

    private fun fakeProgress(id: Long, weight: Float, streak: Int = 3) = UserProgress(
        id                = id,
        weightKg          = weight,
        workoutsCompleted = id.toInt(),
        currentStreak     = streak
    )

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        every { observeProgressUseCase() } returns flowOf(emptyList())
        coEvery { progressRepository.getStreak() } returns 0
        viewModel = ProgressViewModel(observeProgressUseCase, progressRepository)
    }

    @After
    fun tearDown() = Dispatchers.resetMain()

    // ─── Initial state ─────────────────────────────────────────────────────────

    @Test
    fun `initial state has empty entries and zero streak`() = runTest {
        testDispatcher.scheduler.advanceUntilIdle()
        val state = viewModel.state.value
        assertTrue(state.entries.isEmpty())
        assertEquals(0, state.currentStreak)
        assertFalse(state.isLoading)
    }

    // ─── Data loading ─────────────────────────────────────────────────────────

    @Test
    fun `state updates when repository emits progress entries`() = runTest {
        val entries = listOf(
            fakeProgress(1L, 80.5f, 3),
            fakeProgress(2L, 79.8f, 4)
        )
        every { observeProgressUseCase() } returns flowOf(entries)
        coEvery { progressRepository.getStreak() } returns 4

        viewModel = ProgressViewModel(observeProgressUseCase, progressRepository)
        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.state.value
        assertEquals(2, state.entries.size)
        assertEquals(4, state.currentStreak)
    }

    @Test
    fun `state preserves entry order from repository`() = runTest {
        val entries = listOf(
            fakeProgress(1L, 85.0f),
            fakeProgress(2L, 83.5f),
            fakeProgress(3L, 82.0f)
        )
        every { observeProgressUseCase() } returns flowOf(entries)
        viewModel = ProgressViewModel(observeProgressUseCase, progressRepository)
        testDispatcher.scheduler.advanceUntilIdle()

        val weights = viewModel.state.value.entries.map { it.weightKg }
        assertEquals(listOf(85.0f, 83.5f, 82.0f), weights)
    }

    // ─── logWeight ────────────────────────────────────────────────────────────

    @Test
    fun `logWeight calls repository addEntry with correct weight`() = runTest {
        val slot = slot<UserProgress>()
        coEvery { progressRepository.addEntry(capture(slot)) } just Runs
        coEvery { progressRepository.getStreak() } returns 2

        testDispatcher.scheduler.advanceUntilIdle()
        viewModel.logWeight(75.5f)
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals(75.5f, slot.captured.weightKg)
    }

    @Test
    fun `logWeight includes current streak in logged entry`() = runTest {
        val slot = slot<UserProgress>()
        coEvery { progressRepository.getStreak() } returns 7
        coEvery { progressRepository.addEntry(capture(slot)) } just Runs

        testDispatcher.scheduler.advanceUntilIdle()
        viewModel.logWeight(70.0f)
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals(7, slot.captured.currentStreak)
    }

    @Test
    fun `logWeight includes current workouts completed count`() = runTest {
        val entries = (1..5).map { fakeProgress(it.toLong(), 80f - it) }
        every { observeProgressUseCase() } returns flowOf(entries)
        coEvery { progressRepository.getStreak() } returns 3
        val slot = slot<UserProgress>()
        coEvery { progressRepository.addEntry(capture(slot)) } just Runs

        viewModel = ProgressViewModel(observeProgressUseCase, progressRepository)
        testDispatcher.scheduler.advanceUntilIdle()
        viewModel.logWeight(75.0f)
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals(5, slot.captured.workoutsCompleted)
    }

    // ─── Reactive updates ─────────────────────────────────────────────────────

    @Test
    fun `state emits multiple updates as repository flow emits`() = runTest {
        val update1 = listOf(fakeProgress(1L, 80.0f))
        val update2 = listOf(fakeProgress(1L, 80.0f), fakeProgress(2L, 79.0f))

        every { observeProgressUseCase() } returns kotlinx.coroutines.flow.flow {
            emit(update1)
            emit(update2)
        }
        coEvery { progressRepository.getStreak() } returns 1

        viewModel = ProgressViewModel(observeProgressUseCase, progressRepository)

        viewModel.state.test {
            awaitItem() // initial empty
            testDispatcher.scheduler.advanceUntilIdle()
            val states = cancelAndConsumeRemainingEvents()
                .filterIsInstance<app.cash.turbine.Event.Item<ProgressUiState>>()
                .map { it.value.entries.size }
            assertTrue(states.contains(1))
            assertTrue(states.contains(2))
        }
    }
}
