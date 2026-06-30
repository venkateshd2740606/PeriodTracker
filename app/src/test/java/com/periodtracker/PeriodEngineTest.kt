package com.periodtracker

import com.periodtracker.domain.model.CycleLog
import com.periodtracker.engine.PeriodEngine
import org.junit.Assert.*
import org.junit.Test

class PeriodEngineTest {
    private val engine = PeriodEngine()

    @Test
    fun periodDays_inclusive() {
        val log = CycleLog(periodStartDate = "2025-01-01", periodEndDate = "2025-01-03")
        assertEquals(3, engine.periodDays(log).size)
    }

    @Test
    fun insights_default_cycle() {
        val insights = engine.insights(emptyList(), 28)
        assertEquals(28, insights.averageCycleDays)
    }
}
