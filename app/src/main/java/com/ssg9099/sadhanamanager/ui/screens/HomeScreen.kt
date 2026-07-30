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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.ssg9099.sadhanamanager.ui.components.TimePickerDialog
import com.ssg9099.sadhanamanager.utils.DateUtils
import com.ssg9099.sadhanamanager.utils.ShareUtils
import com.ssg9099.sadhanamanager.viewmodel.SadhanaViewModel
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: SadhanaViewModel,
    onSettingsClick: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    var showDatePicker by remember { mutableStateOf(false) }
    var showWakeUpPicker by remember { mutableStateOf(false) }
    var showSleepPicker by remember { mutableStateOf(false) }
    var showChantingTimePicker by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Sadhana Manager") },
                actions = {
                    IconButton(onClick = { ShareUtils.shareReport(context, uiState) }) {
                        Icon(Icons.Default.Share, contentDescription = "Share")
                    }
                    IconButton(onClick = onSettingsClick) {
                        Icon(Icons.Default.Settings, contentDescription = "Settings")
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
            // Date Selection
            OutlinedTextField(
                value = DateUtils.getDisplayDate(uiState.date),
                onValueChange = {},
                label = { Text("Date") },
                readOnly = true,
                modifier = Modifier.fillMaxWidth(),
                trailingIcon = {
                    IconButton(onClick = { showDatePicker = true }) {
                        Icon(Icons.Default.CalendarToday, contentDescription = "Select Date")
                    }
                }
            )

            // Times Section
            ElevatedCard {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Daily Times", style = MaterialTheme.typography.titleMedium)
                    OutlinedTextField(
                        value = uiState.wakeUpTime,
                        onValueChange = {},
                        label = { Text("Wake-up Time") },
                        readOnly = true,
                        modifier = Modifier.fillMaxWidth(),
                        trailingIcon = {
                            TextButton(onClick = { showWakeUpPicker = true }) { Text("Set") }
                        }
                    )
                    OutlinedTextField(
                        value = uiState.wakeUpNotes,
                        onValueChange = { viewModel.onWakeUpNotesChange(it) },
                        label = { Text("Wake-up Notes (Optional)") },
                        modifier = Modifier.fillMaxWidth(),
                        textStyle = MaterialTheme.typography.bodySmall
                    )
                    OutlinedTextField(
                        value = uiState.sleepTime,
                        onValueChange = {},
                        label = { Text("Sleep Time") },
                        readOnly = true,
                        modifier = Modifier.fillMaxWidth(),
                        trailingIcon = {
                            TextButton(onClick = { showSleepPicker = true }) { Text("Set") }
                        }
                    )
                    OutlinedTextField(
                        value = uiState.sleepNotes,
                        onValueChange = { viewModel.onSleepNotesChange(it) },
                        label = { Text("Sleep Notes (Optional)") },
                        modifier = Modifier.fillMaxWidth(),
                        textStyle = MaterialTheme.typography.bodySmall
                    )
                }
            }

            // Chanting Section
            ElevatedCard {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Chanting", style = MaterialTheme.typography.titleMedium)
                        IconButton(onClick = { showChantingTimePicker = true }) {
                            Icon(Icons.Default.Add, contentDescription = "Add Session")
                        }
                    }

                    uiState.chantingSessions.forEach { session ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("${session.time} - ${session.rounds} rounds")
                            IconButton(onClick = { viewModel.onDeleteChantingSession(session) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                    Text(
                        text = "Total Rounds: ${uiState.totalRounds}",
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            // Reading Section
            ElevatedCard {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Reading", style = MaterialTheme.typography.titleMedium)
                    OutlinedTextField(
                        value = uiState.readingTopic,
                        onValueChange = { viewModel.onReadingTopicChange(it) },
                        label = { Text("Topic") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = uiState.readingDurationMinutes,
                        onValueChange = { viewModel.onReadingDurationChange(it) },
                        label = { Text("Duration (mins)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // Hearing Section
            ElevatedCard {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Hearing", style = MaterialTheme.typography.titleMedium)
                    OutlinedTextField(
                        value = uiState.hearingTopic,
                        onValueChange = { viewModel.onHearingTopicChange(it) },
                        label = { Text("Topic") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = uiState.hearingDurationMinutes,
                        onValueChange = { viewModel.onHearingDurationChange(it) },
                        label = { Text("Duration (mins)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }

    // Dialogs
    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = Instant.now().toEpochMilli()
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { millis ->
                        val date = Instant.ofEpochMilli(millis)
                            .atZone(ZoneId.systemDefault())
                            .toLocalDate()
                        viewModel.setDate(date.format(DateTimeFormatter.ofPattern("yyyy-MM-dd")))
                    }
                    showDatePicker = false
                }) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Cancel") }
            }
        ) { DatePicker(state = datePickerState) }
    }

    if (showWakeUpPicker) {
        TimePickerDialog(
            onDismissRequest = { showWakeUpPicker = false },
            onTimeSelected = { hour, minute ->
                val amPm = if (hour < 12) "AM" else "PM"
                val displayHour = if (hour % 12 == 0) 12 else hour % 12
                val time = String.format(Locale.getDefault(), "%02d:%02d %s", displayHour, minute, amPm)
                viewModel.onWakeUpTimeChange(time)
            }
        )
    }

    if (showSleepPicker) {
        TimePickerDialog(
            onDismissRequest = { showSleepPicker = false },
            onTimeSelected = { hour, minute ->
                val amPm = if (hour < 12) "AM" else "PM"
                val displayHour = if (hour % 12 == 0) 12 else hour % 12
                val time = String.format(Locale.getDefault(), "%02d:%02d %s", displayHour, minute, amPm)
                viewModel.onSleepTimeChange(time)
            }
        )
    }

    if (showChantingTimePicker) {
        var selectedHour by remember { mutableStateOf(0) }
        var selectedMinute by remember { mutableStateOf(0) }
        var selectedTime by remember { mutableStateOf("") }
        var selectedRounds by remember { mutableStateOf("1") }
        var showActualTimePicker by remember { mutableStateOf(false) }

        androidx.compose.material3.BasicAlertDialog(onDismissRequest = { showChantingTimePicker = false }) {
            androidx.compose.material3.Surface(shape = MaterialTheme.shapes.extraLarge, tonalElevation = 6.dp) {
                Column(modifier = Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Add Chanting", style = MaterialTheme.typography.labelLarge)
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    OutlinedTextField(
                        value = selectedTime,
                        onValueChange = {},
                        label = { Text("Time") },
                        readOnly = true,
                        modifier = Modifier.fillMaxWidth(),
                        trailingIcon = {
                            TextButton(onClick = { showActualTimePicker = true }) {
                                Text("Set")
                            }
                        }
                    )
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    OutlinedTextField(
                        value = selectedRounds,
                        onValueChange = {
                            if (it.isEmpty() || it.all { char -> char.isDigit() }) {
                                selectedRounds = it
                            }
                        },
                        label = { Text("Rounds") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                    
                    Spacer(modifier = Modifier.height(24.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        TextButton(onClick = { showChantingTimePicker = false }) { Text("Cancel") }
                        TextButton(
                            enabled = selectedRounds.isNotEmpty() && selectedRounds.toInt() > 0 && selectedTime.isNotEmpty(),
                            onClick = {
                                viewModel.onAddChantingSession(selectedTime, selectedRounds.toInt())
                                showChantingTimePicker = false
                            }
                        ) { Text("Add") }
                    }
                }
            }
        }

        if (showActualTimePicker) {
            TimePickerDialog(
                onDismissRequest = { showActualTimePicker = false },
                onTimeSelected = { hour, minute ->
                    selectedHour = hour
                    selectedMinute = minute
                    val amPm = if (hour < 12) "AM" else "PM"
                    val displayHour = if (hour % 12 == 0) 12 else hour % 12
                    selectedTime = String.format(Locale.getDefault(), "%02d:%02d %s", displayHour, minute, amPm)
                    showActualTimePicker = false
                }
            )
        }
    }
}
