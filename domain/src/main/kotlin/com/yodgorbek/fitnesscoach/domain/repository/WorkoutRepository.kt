package com.yodgorbek.fitnesscoach.domain.repository

import com.yodgorbek.fitnesscoach.domain.model.WorkoutPlan
import kotlinx.coroutines.flow.Flow

interface WorkoutRepository {
    suspend fun generatePlan(
        fitnessLevel: String,
        goals: List<String>,
        daysPerWeek: Int,
        equipment: List<String>
    ): WorkoutPlan
    fun observeAllPlans(): Flow<List<WorkoutPlan>>
    suspend fun savePlan(plan: WorkoutPlan)
    suspend fun markCompleted(planId: String)
}
