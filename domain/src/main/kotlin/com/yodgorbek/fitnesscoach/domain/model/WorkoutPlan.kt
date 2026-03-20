package com.yodgorbek.fitnesscoach.domain.model

data class WorkoutPlan(
    val id: String,
    val title: String,
    val days: List<WorkoutDay>,
    val createdAt: Long = System.currentTimeMillis(),
    val isCompleted: Boolean = false
)

data class WorkoutDay(
    val day: String,
    val focus: String,
    val exercises: List<Exercise>
)

data class Exercise(
    val name: String,
    val sets: Int,
    val reps: String,
    val rest: String,
    val notes: String = ""
)
