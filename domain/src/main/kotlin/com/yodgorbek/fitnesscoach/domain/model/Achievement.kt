package com.yodgorbek.fitnesscoach.domain.model

data class Achievement(
    val title: String,
    val description: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val isUnlocked: Boolean = false,
    val progress: Float = 0f
)
