package com.periodtracker.engine

import org.junit.Assert.assertEquals
import org.junit.Test

class PeriodTrackerEngineTest {
    private val engine = PeriodTrackerEngine()

    @Test
    fun progressPercent_capsAtOne() {
        assertEquals(1f, engine.progressPercent(3000, 2000))
    }

    @Test
    fun weekDates_hasSevenDays() {
        assertEquals(7, engine.weekDates().size)
    }
}
