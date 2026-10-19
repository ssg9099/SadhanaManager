package com.ssg9099.sadhanamanager.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Button
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ssg9099.sadhanamanager.utils.DateUtils
import com.ssg9099.sadhanamanager.viewmodel.SadhanaViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryDetailScreen(
    viewModel: SadhanaViewModel,
    date: String,
    onBack: () -> Unit,
    onEdit: () -> Unit
) {
    LaunchedEffect(date) {
        viewModel.setDate(date)
    }

    val uiState by viewModel.uiState.collectAsState()
    val scrollState = rememberScrollState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Sadhana Record: ${DateUtils.getDisplayDate(date)}") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = {
                        viewModel.setDate(date)
                        onEdit()
                    }) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit Record")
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
                .verticalScroll(scrollState),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // View Mode Notice
            Text(
                text = "Viewing in Read-Only Mode",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )

            // Times Card
            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Daily Times", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("Wake-up Time: ${uiState.wakeUpTime.ifEmpty { "Not recorded" }}")
                    if (uiState.wakeUpNotes.isNotEmpty()) Text("Wake-up Notes: ${uiState.wakeUpNotes}", style = MaterialTheme.typography.bodySmall)
                    Text("Sleep Time: ${uiState.sleepTime.ifEmpty { "Not recorded" }}")
                    if (uiState.sleepNotes.isNotEmpty()) Text("Sleep Notes: ${uiState.sleepNotes}", style = MaterialTheme.typography.bodySmall)
                }
            }

            // Chanting Card
            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Chanting (Japa)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    if (uiState.chantingSessions.isEmpty()) {
                        Text("No chanting sessions recorded.")
                    } else {
                        uiState.chantingSessions.forEach { session ->
                            Text("• ${session.time} — ${session.rounds} rounds")
                        }
                    }
                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                    Text("Total Rounds: ${uiState.totalRounds}", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    if (uiState.chantingCompletedTime.isNotEmpty()) {
                        Text("Chanting Completed Time: ${uiState.chantingCompletedTime}")
                    }
                }
            }

            // Reading Card
            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Reading", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("Topic: ${uiState.readingTopic.ifEmpty { "None" }}")
                    Text("Duration: ${uiState.readingDurationMinutes.ifEmpty { "0" }} mins")
                }
            }

            // Hearing Card
            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Hearing / Lectures", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("Topic: ${uiState.hearingTopic.ifEmpty { "None" }}")
                    Text("Duration: ${uiState.hearingDurationMinutes.ifEmpty { "0" }} mins")
                }
            }

            // Service Card
            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Service / Practical Engagement", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("Service Name: ${uiState.serviceName.ifEmpty { "None" }}")
                    Text("Service Time: ${uiState.serviceTime.ifEmpty { "None" }}")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = {
                    viewModel.setDate(date)
                    onEdit()
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.Edit, contentDescription = null)
                Spacer(modifier = Modifier.padding(4.dp))
                Text("Edit This Record")
            }
        }
    }
}
