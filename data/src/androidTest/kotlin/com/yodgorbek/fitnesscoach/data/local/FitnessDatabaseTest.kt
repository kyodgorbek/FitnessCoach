package com.yodgorbek.fitnesscoach.data.local

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import app.cash.turbine.test
import com.yodgorbek.fitnesscoach.data.local.dao.ChatDao
import com.yodgorbek.fitnesscoach.data.local.dao.ProgressDao
import com.yodgorbek.fitnesscoach.data.local.dao.WorkoutDao
import com.yodgorbek.fitnesscoach.data.local.database.FitnessDatabase
import com.yodgorbek.fitnesscoach.data.local.entity.*
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.*
import org.junit.Assert.*
import org.junit.runner.RunWith

/**
 * Instrumented integration tests for Room DAOs.
 * Run on a device/emulator using an in-memory database.
 */
@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(AndroidJUnit4::class)
class FitnessDatabaseTest {

    private lateinit var db: FitnessDatabase
    private lateinit var chatDao: ChatDao
    private lateinit var workoutDao: WorkoutDao
    private lateinit var progressDao: ProgressDao

    @Before
    fun createDb() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, FitnessDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        chatDao    = db.chatDao()
        workoutDao = db.workoutDao()
        progressDao = db.progressDao()
    }

    @After
    fun closeDb() = db.close()

    // ─── ChatDao ──────────────────────────────────────────────────────────────

    @Test
    fun chatDao_insertAndObserveMessages() = runTest {
        // Given
        val msg1 = ChatMessageEntity(sessionId = "s1", role = "user",      content = "Hello")
        val msg2 = ChatMessageEntity(sessionId = "s1", role = "assistant", content = "Hi!")

        // When
        chatDao.insertMessage(msg1)
        chatDao.insertMessage(msg2)

        // Then
        chatDao.observeSession("s1").test {
            val messages = awaitItem()
            assertEquals(2, messages.size)
            assertEquals("user",      messages[0].role)
            assertEquals("assistant", messages[1].role)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun chatDao_insertedMessagesHaveAutoIncrementId() = runTest {
        val msg = ChatMessageEntity(sessionId = "s1", role = "user", content = "test")
        val id = chatDao.insertMessage(msg)
        assertTrue(id > 0)
    }

    @Test
    fun chatDao_observeSession_onlyReturnsMessagesForSession() = runTest {
        // Given - two different sessions
        chatDao.insertMessage(ChatMessageEntity(sessionId = "s1", role = "user", content = "session 1"))
        chatDao.insertMessage(ChatMessageEntity(sessionId = "s2", role = "user", content = "session 2"))

        // Then - only s1 messages returned
        chatDao.observeSession("s1").test {
            val messages = awaitItem()
            assertEquals(1, messages.size)
            assertEquals("session 1", messages.first().content)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun chatDao_getRecentMessages_respectsLimit() = runTest {
        repeat(25) { i ->
            chatDao.insertMessage(ChatMessageEntity(sessionId = "s1", role = "user", content = "msg$i"))
        }
        val recent = chatDao.getRecentMessages("s1", limit = 10)
        assertEquals(10, recent.size)
    }

    @Test
    fun chatDao_clearSession_removesAllMessagesForSession() = runTest {
        chatDao.insertMessage(ChatMessageEntity(sessionId = "s1", role = "user", content = "keep me not"))
        chatDao.insertMessage(ChatMessageEntity(sessionId = "s2", role = "user", content = "keep me"))

        chatDao.clearSession("s1")

        chatDao.observeSession("s1").test {
            assertTrue(awaitItem().isEmpty())
            cancelAndIgnoreRemainingEvents()
        }
        // s2 unaffected
        chatDao.observeSession("s2").test {
            assertEquals(1, awaitItem().size)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun chatDao_messagesOrderedByTimestampAscending() = runTest {
        val now = System.currentTimeMillis()
        chatDao.insertMessage(ChatMessageEntity(sessionId = "s1", role = "user", content = "first",  timestamp = now))
        chatDao.insertMessage(ChatMessageEntity(sessionId = "s1", role = "user", content = "second", timestamp = now + 1000))
        chatDao.insertMessage(ChatMessageEntity(sessionId = "s1", role = "user", content = "third",  timestamp = now + 2000))

        chatDao.observeSession("s1").test {
            val messages = awaitItem()
            assertEquals("first",  messages[0].content)
            assertEquals("second", messages[1].content)
            assertEquals("third",  messages[2].content)
            cancelAndIgnoreRemainingEvents()
        }
    }

    // ─── WorkoutDao ───────────────────────────────────────────────────────────

    @Test
    fun workoutDao_insertAndObserveWorkouts() = runTest {
        val workout = WorkoutEntity(id = "w1", title = "Push Day", planJson = "{}")
        workoutDao.insert(workout)

        workoutDao.observeAll().test {
            val workouts = awaitItem()
            assertEquals(1, workouts.size)
            assertEquals("Push Day", workouts.first().title)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun workoutDao_markCompleted_setsCompletedAt() = runTest {
        workoutDao.insert(WorkoutEntity(id = "w1", title = "Leg Day", planJson = "{}"))
        workoutDao.markCompleted("w1")

        val workout = workoutDao.getById("w1")
        assertNotNull(workout?.completedAt)
    }

    @Test
    fun workoutDao_getById_returnsNullForMissingId() = runTest {
        val result = workoutDao.getById("nonexistent")
        assertNull(result)
    }

    @Test
    fun workoutDao_replaceOnConflict() = runTest {
        workoutDao.insert(WorkoutEntity(id = "w1", title = "Original", planJson = "{}"))
        workoutDao.insert(WorkoutEntity(id = "w1", title = "Updated",  planJson = "{}"))

        val workout = workoutDao.getById("w1")
        assertEquals("Updated", workout?.title)
    }

    @Test
    fun workoutDao_orderedByCreatedAtDescending() = runTest {
        val now = System.currentTimeMillis()
        workoutDao.insert(WorkoutEntity(id = "w1", title = "Older",  planJson = "{}", createdAt = now))
        workoutDao.insert(WorkoutEntity(id = "w2", title = "Newer", planJson = "{}", createdAt = now + 1000))

        workoutDao.observeAll().test {
            val list = awaitItem()
            assertEquals("Newer", list.first().title)
            assertEquals("Older", list.last().title)
            cancelAndIgnoreRemainingEvents()
        }
    }

    // ─── ProgressDao ─────────────────────────────────────────────────────────

    @Test
    fun progressDao_insertAndObserveEntries() = runTest {
        progressDao.insert(ProgressEntity(weightKg = 80.5f, workoutsCompleted = 10, currentStreak = 3))
        progressDao.insert(ProgressEntity(weightKg = 79.0f, workoutsCompleted = 11, currentStreak = 4))

        progressDao.observeAll().test {
            val entries = awaitItem()
            assertEquals(2, entries.size)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun progressDao_countSince_returnsCorrectCount() = runTest {
        val now = System.currentTimeMillis()
        val oneWeekAgo = now - 7L * 24 * 60 * 60 * 1000

        // Insert: 2 recent, 1 old
        progressDao.insert(ProgressEntity(weightKg = 80f, workoutsCompleted = 1, currentStreak = 1, recordedAt = now))
        progressDao.insert(ProgressEntity(weightKg = 80f, workoutsCompleted = 2, currentStreak = 2, recordedAt = now - 1000))
        progressDao.insert(ProgressEntity(weightKg = 80f, workoutsCompleted = 3, currentStreak = 3, recordedAt = oneWeekAgo - 1000))

        val count = progressDao.countSince(oneWeekAgo)
        assertEquals(2, count)
    }

    @Test
    fun progressDao_autoIncrementId_assignsUniqueIds() = runTest {
        val id1 = progressDao.insert(ProgressEntity(weightKg = 80f, workoutsCompleted = 1, currentStreak = 1))
        val id2 = progressDao.insert(ProgressEntity(weightKg = 79f, workoutsCompleted = 2, currentStreak = 2))
        assertNotEquals(id1, id2)
        assertTrue(id2 > id1)
    }
}
