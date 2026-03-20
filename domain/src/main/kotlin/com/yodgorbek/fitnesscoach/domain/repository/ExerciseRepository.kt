package com.yodgorbek.fitnesscoach.domain.repository

import com.yodgorbek.fitnesscoach.domain.model.ExerciseDefinition
import kotlinx.coroutines.flow.Flow

interface ExerciseRepository {
    fun getAllExercises(): Flow<List<ExerciseDefinition>>
    fun getExercisesByMuscle(muscle: String): Flow<List<ExerciseDefinition>>
}
