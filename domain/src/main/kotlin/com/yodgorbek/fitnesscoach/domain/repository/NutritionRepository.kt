package com.yodgorbek.fitnesscoach.domain.repository

import com.yodgorbek.fitnesscoach.domain.model.MealLog
import kotlinx.coroutines.flow.Flow

interface NutritionRepository {
    fun observeDailyMeals(): Flow<List<MealLog>>
    suspend fun parseTextToMeal(text: String): MealLog
    suspend fun saveMeal(meal: MealLog)
    suspend fun transcribeAudio(audioBytes: ByteArray): String
}
