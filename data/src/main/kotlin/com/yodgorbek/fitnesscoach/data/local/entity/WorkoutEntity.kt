package com.yodgorbek.fitnesscoach.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "workouts")
data class WorkoutEntity(
    @PrimaryKey val id: String,
    val title: String,
    val planJson: String,
    val isCompleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)
