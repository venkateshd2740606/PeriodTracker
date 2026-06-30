package com.periodtracker.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.periodtracker.domain.model.CycleInsights
import com.periodtracker.domain.model.CycleLog
import com.periodtracker.domain.model.UserPreferences
import com.periodtracker.domain.repository.CycleLogRepository
import com.periodtracker.domain.repository.PreferencesRepository
import com.periodtracker.engine.PeriodEngine
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import javax.inject.Inject

data class LogFormState(
    val startDate: String = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE),
    val endDate: String = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE),
    val cramps: Boolean = false,
    val moodLow: Boolean = false,
    val headache: Boolean = false,
    val bloating: Boolean = false,
    val saved: Boolean = false
)

@HiltViewModel
class PeriodViewModel @Inject constructor(
    private val cycleLogRepository: CycleLogRepository,
    private val preferencesRepository: PreferencesRepository,
    private val engine: PeriodEngine
) : ViewModel() {

    val prefs = preferencesRepository.getUserPreferences()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserPreferences())

    val logs = cycleLogRepository.observeLogs()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val insights: StateFlow<CycleInsights> = combine(logs, prefs) { l, p ->
        engine.insights(l, p.averageCycleDays)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), CycleInsights(28, null, null, null, 0))

    val periodDays: StateFlow<Set<String>> = logs.map { engine.allPeriodDays(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    private val _month = MutableStateFlow(YearMonth.now())
    val month: StateFlow<YearMonth> = _month

    private val _form = MutableStateFlow(LogFormState())
    val form: StateFlow<LogFormState> = _form

    private val _unlocked = MutableStateFlow(false)
    val unlocked: StateFlow<Boolean> = _unlocked

    init {
        viewModelScope.launch {
            prefs.collect { if (!it.appLockEnabled) _unlocked.value = true }
        }
    }

    fun prevMonth() { _month.value = _month.value.minusMonths(1) }
    fun nextMonth() { _month.value = _month.value.plusMonths(1) }

    fun updateForm(t: (LogFormState) -> LogFormState) { _form.value = t(_form.value).copy(saved = false) }

    fun saveLog() {
        val f = _form.value
        viewModelScope.launch {
            cycleLogRepository.saveLog(CycleLog(
                periodStartDate = f.startDate, periodEndDate = f.endDate,
                cramps = f.cramps, moodLow = f.moodLow, headache = f.headache, bloating = f.bloating
            ))
            _form.value = f.copy(saved = true)
        }
    }

    fun deleteLog(log: CycleLog) = viewModelScope.launch { cycleLogRepository.deleteLog(log) }

    fun setCycleDays(days: Int) = viewModelScope.launch {
        preferencesRepository.updatePreferences { it.copy(averageCycleDays = days.coerceIn(21, 40)) }
    }

    fun setAppLock(enabled: Boolean, pin: String) = viewModelScope.launch {
        preferencesRepository.updatePreferences { it.copy(appLockEnabled = enabled, appLockPin = pin) }
        if (!enabled) _unlocked.value = true
    }

    fun tryUnlock(pin: String): Boolean {
        val ok = pin == prefs.value.appLockPin
        if (ok) _unlocked.value = true
        return ok
    }

    fun setAds(enabled: Boolean) = viewModelScope.launch {
        preferencesRepository.updatePreferences { it.copy(adsEnabled = enabled) }
    }

    fun monthCells(): List<LocalDate?> = engine.monthGrid(_month.value.year, _month.value.monthValue)
}
