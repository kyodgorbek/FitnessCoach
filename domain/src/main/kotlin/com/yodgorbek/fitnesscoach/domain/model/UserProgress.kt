package com.yodgorbek.fitnesscoach.domain.model

data class UserProgress(
    val id: Long = 0,
    val weightKg: Float?,
    val workoutsCompleted: Int,
    val currentStreak: Int,
    val recordedAt: Long = System.currentTimeMillis()
)
