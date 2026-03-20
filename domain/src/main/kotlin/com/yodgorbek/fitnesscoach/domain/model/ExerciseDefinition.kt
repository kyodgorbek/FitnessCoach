package com.yodgorbek.fitnesscoach.domain.model

data class ExerciseDefinition(
    val name: String,
    val bodyPart: String,
    val equipment: String,
    val targetMuscle: String,
    val videoUrl: String,
    val thumbnailUrl: String? = null
)
