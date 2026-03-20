package com.yodgorbek.fitnesscoach.domain.usecase

import com.yodgorbek.fitnesscoach.domain.model.UserProgress
import com.yodgorbek.fitnesscoach.domain.repository.ProgressRepository
import kotlinx.coroutines.flow.Flow

class ObserveProgressUseCase(private val repo: ProgressRepository) {
    operator fun invoke(): Flow<List<UserProgress>> = repo.observeProgress()
}
