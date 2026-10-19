package com.ssg9099.sadhanamanager.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ssg9099.sadhanamanager.data.SadhanaWithSessions
import com.ssg9099.sadhanamanager.viewmodel.SadhanaViewModel
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.WeekFields
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SummaryScreen(
    viewModel: SadhanaViewModel,
    onBack: () -> Unit
) {
    var viewMode by remember { mutableIntStateOf(0) } // 0 = Weekly, 1 = Monthly
    var offset by remember { mutableIntStateOf(0) } // 0 = Current period, -1 = Previous, etc.

    val today = LocalDate.now()
    val startDate: LocalDate
    val endDate: LocalDate
    val periodTitle: String

    if (viewMode == 0) {
        // Weekly
        val weekFields = WeekFields.of(Locale.getDefault())
        val currentWeekStart = today.with(weekFields.dayOfWeek(), 1L).plusWeeks(offset.toLong())
        startDate = currentWeekStart
        endDate = currentWeekStart.plusDays(6)
        periodTitle = "${startDate.format(DateTimeFormatter.ofPattern("dd MMM"))} - ${endDate.format(DateTimeFormatter.ofPattern("dd MMM yyyy"))}"
    } else {
        // Monthly
        val currentMonth = today.plusMonths(offset.toLong())
        startDate = currentMonth.withDayOfMonth(1)
        endDate = currentMonth.withDayOfMonth(currentMonth.lengthOfMonth())
        periodTitle = startDate.format(DateTimeFormatter.ofPattern("MMMM yyyy", Locale.getDefault()))
    }

    val records: List<SadhanaWithSessions> by viewModel.getRecordsInRangeFlow(
        startDate.format(DateTimeFormatter.ofPattern("yyyy-MM-dd")),
        endDate.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"))
    ).collectAsState(initial = emptyList())

    // Calculations
    val daysRecorded = records.size
    val totalRounds = records.sumOf { recordWithSessions ->
        val sessionsTotal = recordWithSessions.sessions.sumOf { it.rounds }
        if (sessionsTotal > 0) sessionsTotal else recordWithSessions.record.roundsCompleted
    }
    val avgRounds = if (daysRecorded > 0) totalRounds / daysRecorded else 0
    val goalAchievedDays = records.count { recordWithSessions ->
        val sessionsTotal = recordWithSessions.sessions.sumOf { it.rounds }
        val rounds = if (sessionsTotal > 0) sessionsTotal else recordWithSessions.record.roundsCompleted
        rounds >= 16
    }
    val totalReadingMins = records.sumOf { it.record.readingDurationMinutes }
    val totalHearingMins = records.sumOf { it.record.hearingDurationMinutes }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Sadhana Summary") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .padding(16.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // View Mode Selector (Weekly / Monthly)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (viewMode == 0) {
                    Button(onClick = { viewMode = 0; offset = 0 }, modifier = Modifier.weight(1f)) {
                        Text("Weekly")
                    }
                    OutlinedButton(onClick = { viewMode = 1; offset = 0 }, modifier = Modifier.weight(1f)) {
                        Text("Monthly")
                    }
                } else {
                    OutlinedButton(onClick = { viewMode = 0; offset = 0 }, modifier = Modifier.weight(1f)) {
                        Text("Weekly")
                    }
                    Button(onClick = { viewMode = 1; offset = 0 }, modifier = Modifier.weight(1f)) {
                        Text("Monthly")
                    }
                }
            }

            // Period Navigation
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { offset -= 1 }) {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Previous")
                }
                Text(
                    text = periodTitle,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                IconButton(onClick = { offset += 1 }) {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Next")
                }
            }

            // Summary Cards
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                SummaryCard(
                    title = "Total Rounds",
                    value = totalRounds.toString(),
                    modifier = Modifier.weight(1f)
                )
                SummaryCard(
                    title = "Days Recorded",
                    value = "$daysRecorded days",
                    modifier = Modifier.weight(1f)
                )
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                SummaryCard(
                    title = "Average Rounds",
                    value = "$avgRounds / day",
                    modifier = Modifier.weight(1f)
                )
                SummaryCard(
                    title = "Goal Met (≥16r)",
                    value = "$goalAchievedDays days",
                    modifier = Modifier.weight(1f)
                )
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                SummaryCard(
                    title = "Reading Time",
                    value = "$totalReadingMins mins",
                    modifier = Modifier.weight(1f)
                )
                SummaryCard(
                    title = "Hearing Time",
                    value = "$totalHearingMins mins",
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
fun SummaryCard(title: String, value: String, modifier: Modifier = Modifier) {
    ElevatedCard(
        modifier = modifier,
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(text = title, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(text = value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        }
    }
}
