package com.periodtracker.engine

import com.periodtracker.domain.model.CycleInsights
import com.periodtracker.domain.model.CycleLog
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PeriodEngine @Inject constructor() {
    private val fmt = DateTimeFormatter.ISO_LOCAL_DATE

    fun parse(date: String): LocalDate = LocalDate.parse(date, fmt)
    fun format(date: LocalDate): String = date.format(fmt)

    fun periodDays(log: CycleLog): Set<String> {
        val start = parse(log.periodStartDate)
        val end = parse(log.periodEndDate)
        val days = mutableSetOf<String>()
        var d = start
        while (!d.isAfter(end)) {
            days.add(format(d))
            d = d.plusDays(1)
        }
        return days
    }

    fun allPeriodDays(logs: List<CycleLog>): Set<String> = logs.flatMap { periodDays(it) }.toSet()

    fun averageCycleLength(logs: List<CycleLog>, defaultDays: Int): Int {
        val sorted = logs.sortedBy { it.periodStartDate }
        if (sorted.size < 2) return defaultDays
        val lengths = sorted.zipWithNext { a, b ->
            ChronoUnit.DAYS.between(parse(a.periodStartDate), parse(b.periodStartDate)).toInt()
        }.filter { it in 20..45 }
        return if (lengths.isEmpty()) defaultDays else lengths.average().toInt()
    }

    fun insights(logs: List<CycleLog>, defaultCycleDays: Int): CycleInsights {
        val avg = averageCycleLength(logs, defaultCycleDays)
        val latest = logs.maxByOrNull { it.periodStartDate }
        val nextPeriod = latest?.let {
            format(parse(it.periodStartDate).plusDays(avg.toLong()))
        }
        val ovulation = latest?.let {
            val ovDay = parse(it.periodStartDate).plusDays((avg - 14).toLong())
            format(ovDay.minusDays(2)) to format(ovDay.plusDays(2))
        }
        return CycleInsights(
            averageCycleDays = avg,
            nextPeriodStart = nextPeriod,
            ovulationWindowStart = ovulation?.first,
            ovulationWindowEnd = ovulation?.second,
            totalCyclesLogged = logs.size
        )
    }

    fun monthGrid(year: Int, month: Int): List<LocalDate?> {
        val first = LocalDate.of(year, month, 1)
        val startOffset = first.dayOfWeek.value % 7
        val daysInMonth = first.lengthOfMonth()
        val cells = mutableListOf<LocalDate?>()
        repeat(startOffset) { cells.add(null) }
        for (d in 1..daysInMonth) cells.add(LocalDate.of(year, month, d))
        while (cells.size % 7 != 0) cells.add(null)
        return cells
    }
}
