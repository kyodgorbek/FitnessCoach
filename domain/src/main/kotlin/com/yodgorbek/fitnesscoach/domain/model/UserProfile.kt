package com.yodgorbek.fitnesscoach.domain.model

data class UserProfile(
    val name: String = "",
    val fitnessLevel: String = "beginner",   // beginner | intermediate | advanced
    val goals: List<String> = emptyList(),
    val daysPerWeek: Int = 3,
    val availableEquipment: List<String> = listOf("bodyweight")
)
