package com.yodgorbek.fitnesscoach.domain.usecase

import com.yodgorbek.fitnesscoach.domain.model.WorkoutPlan
import com.yodgorbek.fitnesscoach.domain.repository.WorkoutRepository

class GenerateWorkoutPlanUseCase(private val repo: WorkoutRepository) {
    suspend operator fun invoke(
        fitnessLevel: String = "beginner",
        goals: List<String>  = listOf("general fitness"),
        daysPerWeek: Int     = 3,
        equipment: List<String> = listOf("bodyweight")
    ): WorkoutPlan = repo.generatePlan(fitnessLevel, goals, daysPerWeek, equipment)
}
