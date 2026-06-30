package com.periodtracker.data.repository

import com.periodtracker.data.local.PreferencesDataStore
import com.periodtracker.data.local.database.dao.CycleLogDao
import com.periodtracker.data.local.database.entity.CycleLogEntity
import com.periodtracker.domain.model.CycleLog
import com.periodtracker.domain.model.UserPreferences
import com.periodtracker.domain.repository.CycleLogRepository
import com.periodtracker.domain.repository.PreferencesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CycleLogRepositoryImpl @Inject constructor(private val dao: CycleLogDao) : CycleLogRepository {
    override fun observeLogs(): Flow<List<CycleLog>> =
        dao.observeAll().map { list -> list.map { it.toDomain() } }

    override suspend fun saveLog(log: CycleLog): Long = dao.insert(log.toEntity())
    override suspend fun deleteLog(log: CycleLog) = dao.delete(log.toEntity())
}

@Singleton
class PreferencesRepositoryImpl @Inject constructor(private val dataStore: PreferencesDataStore) : PreferencesRepository {
    override fun getUserPreferences(): Flow<UserPreferences> = dataStore.preferencesFlow
    override suspend fun updatePreferences(transform: (UserPreferences) -> UserPreferences) = dataStore.update(transform)
}

private fun CycleLogEntity.toDomain() = CycleLog(
    id, periodStartDate, periodEndDate, cycleLengthEstimate, cramps, moodLow, headache, bloating
)
private fun CycleLog.toEntity() = CycleLogEntity(
    id, periodStartDate, periodEndDate, cycleLengthEstimate, cramps, moodLow, headache, bloating
)
