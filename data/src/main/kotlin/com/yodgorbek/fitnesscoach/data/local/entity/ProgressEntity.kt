package com.yodgorbek.fitnesscoach.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "progress")
data class ProgressEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val weightKg: Float?,
    val workoutsCompleted: Int,
    val currentStreak: Int,
    val recordedAt: Long = System.currentTimeMillis()
)
