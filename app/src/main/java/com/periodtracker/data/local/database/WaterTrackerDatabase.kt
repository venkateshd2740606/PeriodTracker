package com.periodtracker.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.periodtracker.data.local.database.dao.CycleLogDao
import com.periodtracker.data.local.database.entity.CycleLogEntity

@Database(entities = [CycleLogEntity::class], version = 1, exportSchema = false)
abstract class PeriodTrackerDatabase : RoomDatabase() {
    abstract fun cycleLogDao(): CycleLogDao
}
