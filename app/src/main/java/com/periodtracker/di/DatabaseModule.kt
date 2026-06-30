package com.periodtracker.di

import android.content.Context
import androidx.room.Room
import com.periodtracker.data.local.database.PeriodTrackerDatabase
import com.periodtracker.data.local.database.dao.CycleLogDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    @Provides @Singleton
    fun provideDatabase(@ApplicationContext context: Context): PeriodTrackerDatabase =
        Room.databaseBuilder(context, PeriodTrackerDatabase::class.java, "periodtracker.db")
            .fallbackToDestructiveMigration().build()

    @Provides fun provideCycleLogDao(db: PeriodTrackerDatabase): CycleLogDao = db.cycleLogDao()
}
