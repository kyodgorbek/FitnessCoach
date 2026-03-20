package com.yodgorbek.fitnesscoach.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class MealLog(
    val id: String,
    val name: String,
    val calories: Int,
    val protein: Int,
    val carbs: Int,
    val fats: Int,
    val timestamp: Long = System.currentTimeMillis()
)

data class MacroGoal(
    val calorieGoal: Int = 2500,
    val proteinGoal: Int = 150,
    val carbGoal: Int = 300,
    val fatGoal: Int = 80
)
