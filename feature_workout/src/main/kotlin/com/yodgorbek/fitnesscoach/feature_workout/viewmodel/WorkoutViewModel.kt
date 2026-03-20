package com.yodgorbek.fitnesscoach.feature_workout.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yodgorbek.fitnesscoach.domain.model.WorkoutPlan
import com.yodgorbek.fitnesscoach.domain.usecase.GenerateWorkoutPlanUseCase
import com.yodgorbek.fitnesscoach.domain.repository.WorkoutRepository
import com.yodgorbek.fitnesscoach.domain.model.UserProgress
import com.yodgorbek.fitnesscoach.domain.repository.ProgressRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class WorkoutUiState(
    val plans: List<WorkoutPlan>  = emptyList(),
    val isGenerating: Boolean     = false,
    val currentPlan: WorkoutPlan? = null,
    val error: String?            = null
)

sealed interface WorkoutIntent {
    data class GeneratePlan(
        val fitnessLevel: String   = "beginner",
        val goals: List<String>    = listOf("general fitness"),
        val daysPerWeek: Int       = 3,
        val equipment: List<String> = listOf("bodyweight")
    ) : WorkoutIntent
    data class MarkCompleted(val planId: String) : WorkoutIntent
    data class SelectPlan(val plan: WorkoutPlan) : WorkoutIntent
    data class SavePlan(val plan: WorkoutPlan) : WorkoutIntent
    data object ClearError : WorkoutIntent
}

class WorkoutViewModel(
    private val generatePlan: GenerateWorkoutPlanUseCase,
    private val workoutRepository: WorkoutRepository,
    private val progressRepository: ProgressRepository
) : ViewModel() {

    private val _state = MutableStateFlow(WorkoutUiState())
    val state: StateFlow<WorkoutUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            workoutRepository.observeAllPlans().collect { plans ->
                _state.update { it.copy(plans = plans) }
            }
        }
    }

    fun onIntent(intent: WorkoutIntent) {
        when (intent) {
            is WorkoutIntent.GeneratePlan -> generate(intent)
            is WorkoutIntent.SavePlan -> viewModelScope.launch { workoutRepository.savePlan(intent.plan) }
            is WorkoutIntent.MarkCompleted -> viewModelScope.launch { 
                workoutRepository.markCompleted(intent.planId)
                // Also log to progress table to update Global Stats
                val streak = progressRepository.getStreak()
                progressRepository.addEntry(
                    UserProgress(
                        weightKg = null, // Weight is optional now!
                        workoutsCompleted = 0, // Placeholder, DAO or UI uses list size
                        currentStreak = streak
                    )
                )
            }
            is WorkoutIntent.SelectPlan   -> _state.update { it.copy(currentPlan = intent.plan) }
            is WorkoutIntent.ClearError   -> _state.update { it.copy(error = null) }
        }
    }

    private fun generate(intent: WorkoutIntent.GeneratePlan) {
        viewModelScope.launch {
            _state.update { it.copy(isGenerating = true, error = null) }
            runCatching {
                generatePlan(intent.fitnessLevel, intent.goals, intent.daysPerWeek, intent.equipment)
            }.onSuccess { plan ->
                workoutRepository.savePlan(plan)
                _state.update { it.copy(isGenerating = false, currentPlan = plan) }
            }.onFailure { e ->
                _state.update { it.copy(isGenerating = false, error = e.message) }
            }
        }
    }
}
