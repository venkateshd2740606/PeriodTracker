package com.periodtracker.presentation.ui.screens.period

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.periodtracker.domain.model.CycleLog
import com.periodtracker.engine.PeriodEngine
import com.periodtracker.presentation.viewmodel.PeriodViewModel
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter

private val fmt = DateTimeFormatter.ISO_LOCAL_DATE
private val monthFmt = DateTimeFormatter.ofPattern("MMMM yyyy")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppLockGate(viewModel: PeriodViewModel = hiltViewModel(), content: @Composable () -> Unit) {
    val prefs by viewModel.prefs.collectAsStateWithLifecycle()
    val unlocked by viewModel.unlocked.collectAsStateWithLifecycle()
    var pin by remember { mutableStateOf("") }
    var error by remember { mutableStateOf(false) }

    if (!prefs.appLockEnabled || unlocked) {
        content()
        return
    }

    Scaffold(topBar = { TopAppBar({ Text("Enter PIN") }) }) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("Your data is private. Enter your PIN.", style = MaterialTheme.typography.bodyLarge)
            OutlinedTextField(
                pin, { pin = it; error = false },
                label = { Text("PIN") },
                visualTransformation = PasswordVisualTransformation(),
                isError = error,
                modifier = Modifier.fillMaxWidth()
            )
            Button(onClick = { error = !viewModel.tryUnlock(pin) }, modifier = Modifier.fillMaxWidth()) {
                Text("Unlock")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarScreen(viewModel: PeriodViewModel = hiltViewModel()) {
    val month by viewModel.month.collectAsStateWithLifecycle()
    val periodDays by viewModel.periodDays.collectAsStateWithLifecycle()
    val cells = viewModel.monthCells()
    val today = LocalDate.now().format(fmt)

    Scaffold(topBar = { TopAppBar({ Text("Calendar") }) }) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(16.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { viewModel.prevMonth() }) { Icon(Icons.Default.ChevronLeft, null) }
                Text(month.format(monthFmt), fontWeight = FontWeight.Bold)
                IconButton(onClick = { viewModel.nextMonth() }) { Icon(Icons.Default.ChevronRight, null) }
            }
            Row(Modifier.fillMaxWidth()) {
                listOf("S", "M", "T", "W", "T", "F", "S").forEach {
                    Text(it, Modifier.weight(1f), fontWeight = FontWeight.SemiBold)
                }
            }
            cells.chunked(7).forEach { week ->
                Row(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                    week.forEach { date ->
                        val key = date?.format(fmt)
                        val isPeriod = key != null && periodDays.contains(key)
                        val isToday = key == today
                        Box(
                            Modifier.weight(1f).aspectRatio(1f).padding(2.dp)
                                .clip(CircleShape)
                                .background(
                                    when {
                                        isPeriod -> MaterialTheme.colorScheme.errorContainer
                                        isToday -> MaterialTheme.colorScheme.primaryContainer
                                        else -> MaterialTheme.colorScheme.surface
                                    }
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(date?.dayOfMonth?.toString() ?: "")
                        }
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            Text("Red = period days · Blue = today", style = MaterialTheme.typography.bodySmall)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LogPeriodScreen(viewModel: PeriodViewModel = hiltViewModel()) {
    val form by viewModel.form.collectAsStateWithLifecycle()
    val logs by viewModel.logs.collectAsStateWithLifecycle()
    val engine = remember { PeriodEngine() }

    Scaffold(topBar = { TopAppBar({ Text("Log Period") }) }) { padding ->
        LazyColumn(Modifier.fillMaxSize().padding(padding).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item {
                Text("Period dates", fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(-7, -3, 0).forEach { offset ->
                        val d = LocalDate.now().plusDays(offset.toLong())
                        OutlinedButton(onClick = {
                            val s = d.format(fmt)
                            viewModel.updateForm { it.copy(startDate = s, endDate = s) }
                        }) { Text(d.dayOfMonth.toString()) }
                    }
                }
                Text("Start: ${form.startDate}")
                Text("End: ${form.endDate}")
            }
            item {
                Text("Symptoms", fontWeight = FontWeight.Bold)
                SymptomCheck("Cramps", form.cramps) { viewModel.updateForm { it.copy(cramps = !it.cramps) } }
                SymptomCheck("Low mood", form.moodLow) { viewModel.updateForm { it.copy(moodLow = !it.moodLow) } }
                SymptomCheck("Headache", form.headache) { viewModel.updateForm { it.copy(headache = !it.headache) } }
                SymptomCheck("Bloating", form.bloating) { viewModel.updateForm { it.copy(bloating = !it.bloating) } }
            }
            item {
                Button(onClick = { viewModel.saveLog() }, modifier = Modifier.fillMaxWidth()) { Text("Save Period") }
            }
            item { Text("Recent logs", fontWeight = FontWeight.Bold) }
            items(logs, key = { it.id }) { log ->
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(12.dp)) {
                        Text("${log.periodStartDate} – ${log.periodEndDate}", fontWeight = FontWeight.SemiBold)
                        val symptoms = listOfNotNull(
                            "cramps".takeIf { log.cramps },
                            "mood".takeIf { log.moodLow },
                            "headache".takeIf { log.headache },
                            "bloating".takeIf { log.bloating }
                        )
                        if (symptoms.isNotEmpty()) Text(symptoms.joinToString(", "))
                        TextButton(onClick = { viewModel.deleteLog(log) }) { Text("Delete") }
                    }
                }
            }
        }
    }
}

@Composable
private fun SymptomCheck(label: String, checked: Boolean, onToggle: () -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Checkbox(checked, onCheckedChange = { onToggle() })
        Text(label)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InsightsScreen(viewModel: PeriodViewModel = hiltViewModel()) {
    val insights by viewModel.insights.collectAsStateWithLifecycle()
    Scaffold(topBar = { TopAppBar({ Text("Insights") }) }) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            InsightCard("Average cycle", "${insights.averageCycleDays} days")
            InsightCard("Cycles logged", "${insights.totalCyclesLogged}")
            InsightCard("Next period (est.)", insights.nextPeriodStart ?: "Log more cycles")
            InsightCard("Ovulation window", when {
                insights.ovulationWindowStart != null -> "${insights.ovulationWindowStart} – ${insights.ovulationWindowEnd}"
                else -> "Log at least one cycle"
            })
            Text("Predictions use your average cycle length. All data stays on device.", style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun InsightCard(label: String, value: String) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Text(label, style = MaterialTheme.typography.labelMedium)
            Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PeriodSettingsScreen(viewModel: PeriodViewModel = hiltViewModel()) {
    val prefs by viewModel.prefs.collectAsStateWithLifecycle()
    var cycleText by remember(prefs.averageCycleDays) { mutableStateOf(prefs.averageCycleDays.toString()) }
    var pin by remember { mutableStateOf("") }
    var lockEnabled by remember(prefs.appLockEnabled) { mutableStateOf(prefs.appLockEnabled) }

    Scaffold(topBar = { TopAppBar({ Text("Settings") }) }) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).padding(16.dp).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Privacy: all data stored locally only.", fontWeight = FontWeight.SemiBold)
            OutlinedTextField(cycleText, { cycleText = it }, label = { Text("Average cycle (days)") }, modifier = Modifier.fillMaxWidth())
            Button(onClick = { cycleText.toIntOrNull()?.let { viewModel.setCycleDays(it) } }, modifier = Modifier.fillMaxWidth()) {
                Text("Save cycle length")
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("App lock PIN", Modifier.weight(1f))
                Switch(lockEnabled, onCheckedChange = { lockEnabled = it })
            }
            if (lockEnabled) {
                OutlinedTextField(pin, { pin = it }, label = { Text("Set PIN") },
                    visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth())
                Button(onClick = { viewModel.setAppLock(true, pin) }, modifier = Modifier.fillMaxWidth()) { Text("Enable lock") }
            } else {
                Button(onClick = { viewModel.setAppLock(false, "") }, modifier = Modifier.fillMaxWidth()) { Text("Disable lock") }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Ads", Modifier.weight(1f))
                Switch(prefs.adsEnabled, onCheckedChange = { viewModel.setAds(it) })
            }
        }
    }
}
