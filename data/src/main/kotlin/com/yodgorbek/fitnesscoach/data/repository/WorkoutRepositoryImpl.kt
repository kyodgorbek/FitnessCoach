package com.yodgorbek.fitnesscoach.data.repository

import com.yodgorbek.fitnesscoach.data.local.dao.WorkoutDao
import com.yodgorbek.fitnesscoach.data.local.entity.WorkoutEntity
import com.yodgorbek.fitnesscoach.data.remote.GroqApiService
import com.yodgorbek.fitnesscoach.data.remote.PromptTemplates
import com.yodgorbek.fitnesscoach.data.remote.dto.ChatMessageDto
import com.yodgorbek.fitnesscoach.domain.model.*
import com.yodgorbek.fitnesscoach.domain.repository.WorkoutRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.*
import java.util.UUID

class WorkoutRepositoryImpl(
    private val api: GroqApiService,
    private val dao: WorkoutDao
) : WorkoutRepository {

    private val json = Json { ignoreUnknownKeys = true }

    override suspend fun generatePlan(
        fitnessLevel: String,
        goals: List<String>,
        daysPerWeek: Int,
        equipment: List<String>
    ): WorkoutPlan {
        val prompt = PromptTemplates.workoutGenerationPrompt(fitnessLevel, goals, daysPerWeek, equipment)
        val raw = api.chatCompletion(
            messages     = listOf(ChatMessageDto("user", prompt)),
            systemPrompt = "You are a certified personal trainer. Respond only with valid JSON."
        )
        return parseWorkoutPlan(raw)
    }

    private fun parseWorkoutPlan(jsonString: String): WorkoutPlan {
        val cleaned = jsonString.trim().removePrefix("```json").removePrefix("```").removeSuffix("```").trim()
        val root    = json.parseToJsonElement(cleaned).jsonObject
        val title   = root["title"]?.jsonPrimitive?.content ?: "Custom Plan"
        val days    = root["days"]?.jsonArray?.map { dayEl ->
            val d = dayEl.jsonObject
            WorkoutDay(
                day       = d["day"]?.jsonPrimitive?.content ?: "",
                focus     = d["focus"]?.jsonPrimitive?.content ?: "",
                exercises = d["exercises"]?.jsonArray?.map { exEl ->
                    val e = exEl.jsonObject
                    Exercise(
                        name  = e["name"]?.jsonPrimitive?.content ?: "",
                        sets  = e["sets"]?.jsonPrimitive?.int ?: 3,
                        reps  = e["reps"]?.jsonPrimitive?.content ?: "10",
                        rest  = e["rest"]?.jsonPrimitive?.content ?: "60s",
                        notes = e["notes"]?.jsonPrimitive?.content ?: ""
                    )
                } ?: emptyList()
            )
        } ?: emptyList()
        val plan = WorkoutPlan(id = UUID.randomUUID().toString(), title = title, days = days)
        return plan
    }

    override fun observeAllPlans(): Flow<List<WorkoutPlan>> =
        dao.observeAll().map { list ->
            list.map { entity ->
                parseWorkoutPlan(entity.planJson).copy(
                    id = entity.id, 
                    createdAt = entity.createdAt,
                    isCompleted = entity.isCompleted
                )
            }
        }

    override suspend fun savePlan(plan: WorkoutPlan) {
        val jsonString = Json.encodeToString(JsonElement.serializer(), buildJsonObject {
            put("title", plan.title)
            put("days", buildJsonArray {
                plan.days.forEach { day ->
                    add(buildJsonObject {
                        put("day", day.day); put("focus", day.focus)
                        put("exercises", buildJsonArray {
                            day.exercises.forEach { ex ->
                                add(buildJsonObject {
                                    put("name", ex.name); put("sets", ex.sets)
                                    put("reps", ex.reps); put("rest", ex.rest); put("notes", ex.notes)
                                })
                            }
                        })
                    })
                }
            })
        })
        dao.insert(WorkoutEntity(
            id = plan.id, 
            title = plan.title, 
            planJson = jsonString,
            isCompleted = plan.isCompleted,
            createdAt = plan.createdAt
        ))
    }

    override suspend fun markCompleted(planId: String) = dao.markCompleted(planId)
}
