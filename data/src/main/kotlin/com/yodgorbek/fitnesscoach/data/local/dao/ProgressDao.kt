package com.yodgorbek.fitnesscoach.data.local.dao

import androidx.room.*
import com.yodgorbek.fitnesscoach.data.local.entity.ProgressEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ProgressDao {
    @Query("SELECT * FROM progress ORDER BY recordedAt ASC")
    fun observeAll(): Flow<List<ProgressEntity>>

    @Insert
    suspend fun insert(entry: ProgressEntity): Long

    @Query("SELECT COUNT(*) FROM progress WHERE recordedAt >= :since")
    suspend fun countSince(since: Long): Int
}
