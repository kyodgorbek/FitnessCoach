package com.yodgorbek.fitnesscoach.feature_workout.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yodgorbek.fitnesscoach.domain.model.ExerciseDefinition
import com.yodgorbek.fitnesscoach.domain.repository.ExerciseRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class ExerciseLibraryUiState(
    val exercises: List<ExerciseDefinition> = emptyList(),
    val searchQuery: String = "",
    val selectedMuscle: String = "All",
    val isLoading: Boolean = false
)

class ExerciseLibraryViewModel(
    private val repository: ExerciseRepository
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    private val _selectedMuscle = MutableStateFlow("All")

    val state: StateFlow<ExerciseLibraryUiState> = combine(
        repository.getAllExercises(),
        _searchQuery,
        _selectedMuscle
    ) { allExercises, query, muscle ->
        val filtered = allExercises.filter { 
            (muscle == "All" || it.bodyPart.equals(muscle, ignoreCase = true)) &&
            (query.isBlank() || it.name.contains(query, ignoreCase = true))
        }
        ExerciseLibraryUiState(
            exercises = filtered,
            searchQuery = query,
            selectedMuscle = muscle
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ExerciseLibraryUiState())

    fun onSearchUpdate(query: String) {
        _searchQuery.value = query
    }

    fun onMuscleSelect(muscle: String) {
        _selectedMuscle.value = muscle
    }
}
