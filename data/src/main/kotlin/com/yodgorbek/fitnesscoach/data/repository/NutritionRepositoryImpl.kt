package com.yodgorbek.fitnesscoach.data.repository

import com.yodgorbek.fitnesscoach.data.local.dao.MealDao
import com.yodgorbek.fitnesscoach.data.local.entity.MealEntity
import com.yodgorbek.fitnesscoach.data.remote.GroqApiService
import com.yodgorbek.fitnesscoach.data.remote.dto.ChatMessageDto
import com.yodgorbek.fitnesscoach.domain.model.MealLog
import com.yodgorbek.fitnesscoach.domain.repository.NutritionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.*
import java.util.UUID

class NutritionRepositoryImpl(
    private val api: GroqApiService,
    private val dao: MealDao
) : NutritionRepository {

    private val json = Json { ignoreUnknownKeys = true }

    override fun observeDailyMeals(): Flow<List<MealLog>> {
        return dao.observeAll().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun parseTextToMeal(text: String): MealLog {
        val systemPrompt = """
            You are a nutrition expert. Parse the user's meal description and return valid JSON with:
            'name' (string), 'calories' (int), 'protein' (int), 'carbs' (int), 'fats' (int).
            Estimate values if not provided.
        """.trimIndent()
        
        val response = api.chatCompletion(
            messages = listOf(ChatMessageDto("user", text)),
            systemPrompt = systemPrompt
        )
        
        // ULTIMATE JSON EXTRACTION (Strips markdown, explanations, and stray symbols)
        val jsonPattern = Regex("""\{.*\}""", RegexOption.DOT_MATCHES_ALL)
        val matched = jsonPattern.find(response)?.value ?: response.trim()
        val cleaned = matched.removePrefix("```json").removePrefix("```").removeSuffix("```").trim()
        
        val root = try {
            json.parseToJsonElement(cleaned).jsonObject
        } catch (e: Exception) {
            // Fallback for extremely malformed responses
            throw Exception("AI response malformed. Please try again.")
        }
        
        return MealLog(
            id = UUID.randomUUID().toString(),
            name = root["name"]?.jsonPrimitive?.content ?: "Unknown Meal",
            calories = root["calories"]?.jsonPrimitive?.int ?: 0,
            protein = root["protein"]?.jsonPrimitive?.int ?: 0,
            carbs = root["carbs"]?.jsonPrimitive?.int ?: 0,
            fats = root["fats"]?.jsonPrimitive?.int ?: 0
        )
    }

    override suspend fun saveMeal(meal: MealLog) {
        dao.insert(meal.toEntity())
    }

    override suspend fun transcribeAudio(audioBytes: ByteArray): String {
        return api.transcribeAudio(audioBytes)
    }

    private fun MealEntity.toDomain() = MealLog(
        id = id, name = name, calories = calories, 
        protein = protein, carbs = carbs, fats = fats, 
        timestamp = timestamp
    )

    private fun MealLog.toEntity() = MealEntity(
        id = id, name = name, calories = calories, 
        protein = protein, carbs = carbs, fats = fats, 
        timestamp = timestamp
    )
}
