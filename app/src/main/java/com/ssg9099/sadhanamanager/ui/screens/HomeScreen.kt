package com.ssg9099.sadhanamanager.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenuItem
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.ssg9099.sadhanamanager.ui.components.TimePickerDialog
import com.ssg9099.sadhanamanager.utils.DateUtils
import com.ssg9099.sadhanamanager.utils.ShareUtils
import com.ssg9099.sadhanamanager.viewmodel.SadhanaViewModel
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(viewModel: SadhanaViewModel) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    var showDatePicker by remember { mutableStateOf(false) }
    var showWakeUpPicker by remember { mutableStateOf(false) }
    var showSleepPicker by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Sadhana Manager") },
                actions = {
                    IconButton(onClick = { ShareUtils.shareToWhatsApp(context, uiState) }) {
                        Icon(Icons.Default.Share, contentDescription = "Share")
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

            HorizontalDivider()

            // Wake-up Time
            OutlinedTextField(
                value = uiState.wakeUpTime,
                onValueChange = {},
                label = { Text("Wake-up Time") },
                readOnly = true,
                modifier = Modifier.fillMaxWidth(),
                trailingIcon = {
                    TextButton(onClick = { showWakeUpPicker = true }) {
                        Text("Set")
                    }
                }
            )

            // Sleep Time
            OutlinedTextField(
                value = uiState.sleepTime,
                onValueChange = {},
                label = { Text("Sleep Time") },
                readOnly = true,
                modifier = Modifier.fillMaxWidth(),
                trailingIcon = {
                    TextButton(onClick = { showSleepPicker = true }) {
                        Text("Set")
                    }
                }
            )

            HorizontalDivider()

            // Rounds Completed
            var expanded by remember { mutableStateOf(false) }
            ExposedDropdownMenuBox(
                expanded = expanded,
                onExpandedChange = { expanded = !expanded }
            ) {
                OutlinedTextField(
                    value = uiState.roundsCompleted.toString(),
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Rounds Completed") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                    colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
                    modifier = Modifier
                        .menuAnchor(MenuAnchorType.PrimaryEditable, true)
                        .fillMaxWidth()
                )
                ExposedDropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    (0..16).forEach { round ->
                        DropdownMenuItem(
                            text = { Text(text = round.toString()) },
                            onClick = {
                                viewModel.onRoundsChange(round)
                                expanded = false
                            }
                        )
                    }
                }
            }

            HorizontalDivider()

            // Reading Topic
            OutlinedTextField(
                value = uiState.readingTopic,
                onValueChange = { viewModel.onReadingTopicChange(it) },
                label = { Text("Reading Topic") },
                modifier = Modifier.fillMaxWidth()
            )

            // Reading Duration
            OutlinedTextField(
                value = uiState.readingDurationMinutes,
                onValueChange = { viewModel.onReadingDurationChange(it) },
                label = { Text("Reading Duration (mins)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )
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
                }) {
                    Text("OK")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Cancel")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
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
}
