package com.periodtracker.di

import com.periodtracker.data.repository.CycleLogRepositoryImpl
import com.periodtracker.data.repository.PreferencesRepositoryImpl
import com.periodtracker.domain.repository.CycleLogRepository
import com.periodtracker.domain.repository.PreferencesRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds @Singleton abstract fun bindCycleLogRepository(impl: CycleLogRepositoryImpl): CycleLogRepository
    @Binds @Singleton abstract fun bindPreferencesRepository(impl: PreferencesRepositoryImpl): PreferencesRepository
}
