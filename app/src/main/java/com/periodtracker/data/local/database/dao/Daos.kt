package com.periodtracker.data.local.database.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.periodtracker.data.local.database.entity.CycleLogEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CycleLogDao {
    @Query("SELECT * FROM cycle_logs ORDER BY periodStartDate DESC")
    fun observeAll(): Flow<List<CycleLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: CycleLogEntity): Long

    @Delete
    suspend fun delete(entity: CycleLogEntity)
}
