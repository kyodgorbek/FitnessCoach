package com.yodgorbek.fitnesscoach.data.local.dao

import androidx.room.*
import com.yodgorbek.fitnesscoach.data.local.entity.WorkoutEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface WorkoutDao {
    @Query("SELECT * FROM workouts ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<WorkoutEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(workout: WorkoutEntity)

    @Query("UPDATE workouts SET isCompleted = 1 WHERE id = :id")
    suspend fun markCompleted(id: String)

    @Query("SELECT * FROM workouts WHERE id = :id")
    suspend fun getById(id: String): WorkoutEntity?
}
