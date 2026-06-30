package com.periodtracker.data.local.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cycle_logs")
data class CycleLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val periodStartDate: String,
    val periodEndDate: String,
    val cycleLengthEstimate: Int? = null,
    val cramps: Boolean = false,
    val moodLow: Boolean = false,
    val headache: Boolean = false,
    val bloating: Boolean = false
)
