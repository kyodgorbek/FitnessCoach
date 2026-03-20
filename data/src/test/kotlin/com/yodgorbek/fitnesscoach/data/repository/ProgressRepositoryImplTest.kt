package com.yodgorbek.fitnesscoach.data.repository

import app.cash.turbine.test
import com.yodgorbek.fitnesscoach.data.local.dao.ProgressDao
import com.yodgorbek.fitnesscoach.data.local.entity.ProgressEntity
import com.yodgorbek.fitnesscoach.domain.model.UserProgress
import io.mockk.*
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

class ProgressRepositoryImplTest {

    private val progressDao: ProgressDao = mockk()
    private lateinit var repository: ProgressRepositoryImpl

    @Before
    fun setUp() {
        repository = ProgressRepositoryImpl(progressDao)
    }

    @Test
    fun `observeProgress maps entities to domain models correctly`() = runTest {
        val entities = listOf(
            ProgressEntity(id = 1L, weightKg = 80.5f, workoutsCompleted = 10, currentStreak = 3, recordedAt = 1000L),
            ProgressEntity(id = 2L, weightKg = 79.0f, workoutsCompleted = 11, currentStreak = 4, recordedAt = 2000L)
        )
        every { progressDao.observeAll() } returns flowOf(entities)

        repository.observeProgress().test {
            val result = awaitItem()
            assertEquals(2, result.size)
            assertEquals(80.5f, result[0].weightKg)
            assertEquals(3,     result[0].currentStreak)
            assertEquals(79.0f, result[1].weightKg)
            assertEquals(4,     result[1].currentStreak)
            awaitComplete()
        }
    }

    @Test
    fun `addEntry maps domain model to entity and inserts`() = runTest {
        val slot = slot<ProgressEntity>()
        coEvery { progressDao.insert(capture(slot)) } returns 1L

        val progress = UserProgress(weightKg = 75.5f, workoutsCompleted = 5, currentStreak = 2, recordedAt = 999L)
        repository.addEntry(progress)

        assertEquals(75.5f, slot.captured.weightKg)
        assertEquals(5,     slot.captured.workoutsCompleted)
        assertEquals(2,     slot.captured.currentStreak)
        assertEquals(999L,  slot.captured.recordedAt)
    }

    @Test
    fun `getStreak queries DAO with 7-day window`() = runTest {
        coEvery { progressDao.countSince(any()) } returns 5

        val streak = repository.getStreak()

        assertEquals(5, streak)
        val sevenDaysMs = 7L * 24 * 60 * 60 * 1000
        coVerify {
            progressDao.countSince(
                match { since -> System.currentTimeMillis() - since in (sevenDaysMs - 2000)..(sevenDaysMs + 2000) }
            )
        }
    }

    @Test
    fun `getStreak returns zero when no entries in window`() = runTest {
        coEvery { progressDao.countSince(any()) } returns 0
        assertEquals(0, repository.getStreak())
    }

    @Test
    fun `observeProgress returns empty list when no entries`() = runTest {
        every { progressDao.observeAll() } returns flowOf(emptyList())
        repository.observeProgress().test {
            assertTrue(awaitItem().isEmpty())
            awaitComplete()
        }
    }
}
