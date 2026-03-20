package com.yodgorbek.fitnesscoach.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.yodgorbek.fitnesscoach.data.local.dao.*
import com.yodgorbek.fitnesscoach.data.local.entity.*

@Database(
    entities  = [ChatMessageEntity::class, WorkoutEntity::class, ProgressEntity::class, MealEntity::class],
    version   = 4,
    exportSchema = false
)
abstract class FitnessDatabase : RoomDatabase() {
    abstract fun chatDao(): ChatDao
    abstract fun workoutDao(): WorkoutDao
    abstract fun progressDao(): ProgressDao
    abstract fun mealDao(): MealDao
}
