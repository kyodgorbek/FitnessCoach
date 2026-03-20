package com.yodgorbek.fitnesscoach.domain.repository

import com.yodgorbek.fitnesscoach.domain.model.UserProgress
import kotlinx.coroutines.flow.Flow

interface ProgressRepository {
    fun observeProgress(): Flow<List<UserProgress>>
    suspend fun addEntry(entry: UserProgress)
    suspend fun getStreak(): Int
}
