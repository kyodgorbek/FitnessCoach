package com.yodgorbek.fitnesscoach.data.repository

import com.yodgorbek.fitnesscoach.data.local.dao.ProgressDao
import com.yodgorbek.fitnesscoach.domain.model.UserProgress
import com.yodgorbek.fitnesscoach.domain.repository.ProgressRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ProgressRepositoryImpl(private val dao: ProgressDao) : ProgressRepository {
    override fun observeProgress(): Flow<List<UserProgress>> =
        dao.observeAll().map { it.map { e -> e.toDomain() } }

    override suspend fun addEntry(entry: UserProgress) { dao.insert(entry.toEntity()) }

    override suspend fun getStreak(): Int {
        val sevenDaysAgo = System.currentTimeMillis() - 7L * 24 * 60 * 60 * 1000
        return dao.countSince(sevenDaysAgo)
    }
}
