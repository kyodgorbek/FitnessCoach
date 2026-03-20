package com.yodgorbek.fitnesscoach.feature_progress.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yodgorbek.fitnesscoach.domain.model.UserProgress
import com.yodgorbek.fitnesscoach.domain.repository.ProgressRepository
import com.yodgorbek.fitnesscoach.domain.usecase.ObserveProgressUseCase
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class ProgressUiState(
    val entries: List<UserProgress> = emptyList(),
    val currentStreak: Int          = 0,
    val isLoading: Boolean          = false
)

class ProgressViewModel(
    private val observeProgress: ObserveProgressUseCase,
    private val progressRepository: ProgressRepository
) : ViewModel() {

    private val _state = MutableStateFlow(ProgressUiState())
    val state: StateFlow<ProgressUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            observeProgress().collect { entries ->
                val streak = progressRepository.getStreak()
                _state.update { it.copy(entries = entries, currentStreak = streak) }
            }
        }
    }

    fun logWeight(weightKg: Float) {
        viewModelScope.launch {
            val streak = progressRepository.getStreak()
            progressRepository.addEntry(
                UserProgress(
                    weightKg           = weightKg,
                    workoutsCompleted  = _state.value.entries.size,
                    currentStreak      = streak
                )
            )
        }
    }
}
