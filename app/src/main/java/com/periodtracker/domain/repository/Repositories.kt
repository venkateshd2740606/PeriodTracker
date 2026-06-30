package com.periodtracker.domain.repository

import com.periodtracker.domain.model.CycleLog
import com.periodtracker.domain.model.UserPreferences
import kotlinx.coroutines.flow.Flow

interface CycleLogRepository {
    fun observeLogs(): Flow<List<CycleLog>>
    suspend fun saveLog(log: CycleLog): Long
    suspend fun deleteLog(log: CycleLog)
}

interface PreferencesRepository {
    fun getUserPreferences(): Flow<UserPreferences>
    suspend fun updatePreferences(transform: (UserPreferences) -> UserPreferences)
}
