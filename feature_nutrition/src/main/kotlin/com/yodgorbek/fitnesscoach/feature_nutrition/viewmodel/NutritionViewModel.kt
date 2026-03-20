package com.yodgorbek.fitnesscoach.feature_nutrition.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yodgorbek.fitnesscoach.domain.model.MacroGoal
import com.yodgorbek.fitnesscoach.domain.model.MealLog
import com.yodgorbek.fitnesscoach.domain.repository.NutritionRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class NutritionUiState(
    val dailyMeals: List<MealLog> = emptyList(),
    val macroGoal: MacroGoal = MacroGoal(),
    val isProcessing: Boolean = false,
    val isRecording: Boolean  = false,
    val error: String? = null
)

sealed interface NutritionIntent {
    data class LogMeal(val text: String) : NutritionIntent
    data class ProcessVoice(val audioBytes: ByteArray) : NutritionIntent
    data class DeleteMeal(val mealId: String) : NutritionIntent
    data object ClearError : NutritionIntent
}

class NutritionViewModel(
    private val repository: NutritionRepository,
    private val recorder: com.yodgorbek.fitnesscoach.core.util.AudioRecorder,
    private val context: android.content.Context
) : ViewModel() {

    private val _state = MutableStateFlow(NutritionUiState())
    val state: StateFlow<NutritionUiState> = _state.asStateFlow()

    private val audioFile by lazy {
        java.io.File(context.cacheDir, "record.m4a")
    }

    init {
        viewModelScope.launch {
            repository.observeDailyMeals().collect { meals ->
                _state.update { it.copy(dailyMeals = meals) }
            }
        }
        
        // Seed initial example if empty
        viewModelScope.launch {
            if (repository.observeDailyMeals().first().isEmpty()) {
                repository.saveMeal(MealLog(
                    id = "welcome_meal",
                    name = "Welcome Meal: Scrambled Eggs",
                    calories = 140, protein = 12, carbs = 1, fats = 10
                ))
            }
        }
    }

    fun onIntent(intent: NutritionIntent) {
        when (intent) {
            is NutritionIntent.LogMeal -> logMeal(intent.text)
            is NutritionIntent.ProcessVoice -> processVoice(intent.audioBytes)
            is NutritionIntent.DeleteMeal -> {} 
            is NutritionIntent.ClearError -> _state.update { it.copy(error = null) }
        }
    }

    fun startRecording() {
        runCatching {
            _state.update { it.copy(isRecording = true, error = null) }
            recorder.start(audioFile)
        }.onFailure { e ->
            _state.update { it.copy(isRecording = false, error = "Recording failed: ${e.message}") }
        }
    }

    fun stopRecording() {
        runCatching {
            _state.update { it.copy(isRecording = false) }
            recorder.stop()
            processVoice(audioFile.readBytes())
        }.onFailure { e ->
            _state.update { it.copy(isRecording = false, error = "Processing failed: ${e.message}") }
        }
    }

    private fun logMeal(text: String) {
        viewModelScope.launch {
            _state.update { it.copy(isProcessing = true, error = null) }
            runCatching {
                val meal = repository.parseTextToMeal(text)
                repository.saveMeal(meal)
            }.onSuccess {
                _state.update { it.copy(isProcessing = false) }
            }.onFailure { e ->
                _state.update { it.copy(isProcessing = false, error = e.message) }
            }
        }
    }

    private fun processVoice(audioBytes: ByteArray) {
        viewModelScope.launch {
            _state.update { it.copy(isProcessing = true, error = null) }
            runCatching {
                val text = repository.transcribeAudio(audioBytes)
                logMeal(text)
            }.onFailure { e ->
                _state.update { it.copy(isProcessing = false, error = e.message) }
            }
        }
    }
}
