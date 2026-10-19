package com.ssg9099.sadhanamanager.viewmodel

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ssg9099.sadhanamanager.data.ChantingSession
import com.ssg9099.sadhanamanager.data.SadhanaRecord
import com.ssg9099.sadhanamanager.data.SadhanaWithSessions
import com.ssg9099.sadhanamanager.repository.SadhanaRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter

class SadhanaViewModel(private val repository: SadhanaRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(SadhanaUiState())
    val uiState: StateFlow<SadhanaUiState> = _uiState.asStateFlow()

    val allRecordedDates: Flow<List<String>> = repository.getAllRecordedDates()

    fun getRecordsInRangeFlow(startDate: String, endDate: String): Flow<List<SadhanaWithSessions>> {
        return repository.getRecordsInRange(startDate, endDate)
    }

    private var saveJob: Job? = null
    private var recordJob: Job? = null
    private val dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")

    init {
        setDate(LocalDate.now().format(dateFormatter))
        
        viewModelScope.launch {
            repository.shareHeader.collect { header ->
                _uiState.update { it.copy(shareHeader = header) }
            }
        }
        viewModelScope.launch {
            repository.shareFooter.collect { footer ->
                _uiState.update { it.copy(shareFooter = footer) }
            }
        }
        viewModelScope.launch {
            repository.shareNotes.collect { share ->
                _uiState.update { it.copy(shareNotes = share) }
            }
        }
        viewModelScope.launch {
            repository.themeMode.collect { mode ->
                _uiState.update { it.copy(themeMode = mode) }
            }
        }
        viewModelScope.launch {
            repository.remindersEnabled.collect { enabled ->
                _uiState.update { it.copy(remindersEnabled = enabled) }
            }
        }
        viewModelScope.launch {
            repository.reminderHour.collect { hour ->
                _uiState.update { it.copy(reminderHour = hour) }
            }
        }
        viewModelScope.launch {
            repository.reminderMinute.collect { minute ->
                _uiState.update { it.copy(reminderMinute = minute) }
            }
        }
    }

    fun onThemeModeChange(mode: String) {
        viewModelScope.launch {
            repository.saveThemeMode(mode)
        }
    }

    fun onRemindersToggle(enabled: Boolean) {
        viewModelScope.launch {
            repository.saveRemindersEnabled(enabled, _uiState.value.reminderHour, _uiState.value.reminderMinute)
        }
    }

    fun onReminderTimeChange(hour: Int, minute: Int) {
        viewModelScope.launch {
            repository.saveReminderTime(hour, minute)
            if (_uiState.value.remindersEnabled) {
                repository.saveRemindersEnabled(true, hour, minute)
            }
        }
    }

    fun onChantingCompletedTimeChange(time: String) {
        _uiState.update { it.copy(chantingCompletedTime = time) }
        scheduleSave()
    }

    fun saveCurrentRecord(onResult: (Boolean, String) -> Unit) {
        viewModelScope.launch {
            try {
                val state = _uiState.value
                val record = SadhanaRecord(
                    date = state.date,
                    wakeUpTime = state.wakeUpTime,
                    sleepTime = state.sleepTime,
                    roundsCompleted = state.totalRounds,
                    readingTopic = state.readingTopic,
                    readingDurationMinutes = state.readingDurationMinutes.toIntOrNull() ?: 0,
                    hearingTopic = state.hearingTopic,
                    hearingDurationMinutes = state.hearingDurationMinutes.toIntOrNull() ?: 0,
                    serviceName = state.serviceName,
                    serviceTime = state.serviceTime,
                    wakeUpNotes = state.wakeUpNotes,
                    sleepNotes = state.sleepNotes,
                    chantingCompletedTime = state.chantingCompletedTime
                )
                repository.saveRecord(record)
                onResult(true, "Successfully saved Sadhana record for ${state.date}!")
            } catch (e: Exception) {
                onResult(false, "Failed to save: ${e.localizedMessage}")
            }
        }
    }

    fun setDate(date: String) {
        _uiState.update { it.copy(date = date, isLoading = true) }
        recordJob?.cancel()
        recordJob = viewModelScope.launch {
            repository.getSadhanaWithSessions(date).collect { result ->
                if (result != null) {
                    val record = result.record
                    _uiState.update {
                        it.copy(
                            wakeUpTime = record.wakeUpTime,
                            sleepTime = record.sleepTime,
                            chantingSessions = result.sessions,
                            readingTopic = record.readingTopic,
                            readingDurationMinutes = record.readingDurationMinutes.toString(),
                            hearingTopic = record.hearingTopic,
                            hearingDurationMinutes = record.hearingDurationMinutes.toString(),
                            serviceName = record.serviceName,
                            serviceTime = record.serviceTime,
                            wakeUpNotes = record.wakeUpNotes,
                            sleepNotes = record.sleepNotes,
                            chantingCompletedTime = record.chantingCompletedTime,
                            isLoading = false
                        )
                    }
                } else {
                    _uiState.update {
                        it.copy(
                            wakeUpTime = "",
                            sleepTime = "",
                            chantingSessions = emptyList(),
                            readingTopic = "",
                            readingDurationMinutes = "",
                            hearingTopic = "",
                            hearingDurationMinutes = "",
                            serviceName = "",
                            serviceTime = "",
                            wakeUpNotes = "",
                            sleepNotes = "",
                            chantingCompletedTime = "",
                            isLoading = false
                        )
                    }
                }
            }
        }
    }

    fun onServiceNameChange(name: String) {
        _uiState.update { it.copy(serviceName = name) }
        scheduleSave()
    }

    fun onServiceTimeChange(time: String) {
        _uiState.update { it.copy(serviceTime = time) }
        scheduleSave()
    }

    fun onWakeUpTimeChange(time: String) {
        _uiState.update { it.copy(wakeUpTime = time) }
        scheduleSave()
    }

    fun onWakeUpNotesChange(notes: String) {
        _uiState.update { it.copy(wakeUpNotes = notes) }
        scheduleSave()
    }

    fun onSleepTimeChange(time: String) {
        _uiState.update { it.copy(sleepTime = time) }
        scheduleSave()
    }

    fun onSleepNotesChange(notes: String) {
        _uiState.update { it.copy(sleepNotes = notes) }
        scheduleSave()
    }

    fun onAddChantingSession(time: String, rounds: Int) {
        viewModelScope.launch {
            repository.addChantingSession(
                ChantingSession(
                    sadhanaDate = _uiState.value.date,
                    time = time,
                    rounds = rounds
                )
            )
        }
    }

    fun onDeleteChantingSession(session: ChantingSession) {
        viewModelScope.launch {
            repository.deleteChantingSession(session)
        }
    }

    fun onReadingTopicChange(topic: String) {
        _uiState.update { it.copy(readingTopic = topic) }
        scheduleSave()
    }

    fun onReadingDurationChange(duration: String) {
        if (duration.isEmpty() || duration.all { it.isDigit() }) {
            _uiState.update { it.copy(readingDurationMinutes = duration) }
            scheduleSave()
        }
    }

    fun onHearingTopicChange(topic: String) {
        _uiState.update { it.copy(hearingTopic = topic) }
        scheduleSave()
    }

    fun onHearingDurationChange(duration: String) {
        if (duration.isEmpty() || duration.all { it.isDigit() }) {
            _uiState.update { it.copy(hearingDurationMinutes = duration) }
            scheduleSave()
        }
    }

    fun onShareHeaderChange(header: String) {
        viewModelScope.launch {
            repository.saveShareHeader(header)
        }
    }

    fun onShareFooterChange(footer: String) {
        viewModelScope.launch {
            repository.saveShareFooter(footer)
        }
    }

    fun onShareNotesToggle(share: Boolean) {
        viewModelScope.launch {
            repository.saveShareNotes(share)
        }
    }

    private fun scheduleSave() {
        saveJob?.cancel()
        saveJob = viewModelScope.launch {
            delay(500)
            val state = _uiState.value
            val record = SadhanaRecord(
                date = state.date,
                wakeUpTime = state.wakeUpTime,
                sleepTime = state.sleepTime,
                readingTopic = state.readingTopic,
                readingDurationMinutes = state.readingDurationMinutes.toIntOrNull() ?: 0,
                hearingTopic = state.hearingTopic,
                hearingDurationMinutes = state.hearingDurationMinutes.toIntOrNull() ?: 0,
                serviceName = state.serviceName,
                serviceTime = state.serviceTime,
                wakeUpNotes = state.wakeUpNotes,
                sleepNotes = state.sleepNotes,
                chantingCompletedTime = state.chantingCompletedTime
            )
            repository.saveRecord(record)
        }
    }

    fun exportJsonBackup(context: Context, uri: Uri) {
        viewModelScope.launch {
            try {
                val records = repository.getAllRecordsList().first()
                val jsonStr = com.ssg9099.sadhanamanager.utils.ExportImportUtils.exportToJson(records)
                context.contentResolver.openOutputStream(uri)?.use { outputStream ->
                    outputStream.write(jsonStr.toByteArray())
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun exportSadhanaChartCsv(context: Context, uri: Uri) {
        viewModelScope.launch {
            try {
                val records = repository.getAllRecordsList().first()
                val monthYear = LocalDate.now().format(DateTimeFormatter.ofPattern("MMMM yyyy"))
                val csvStr = com.ssg9099.sadhanamanager.utils.ExportImportUtils.generateSadhanaChartCsv(records, monthYear)
                context.contentResolver.openOutputStream(uri)?.use { outputStream ->
                    outputStream.write(csvStr.toByteArray())
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}
