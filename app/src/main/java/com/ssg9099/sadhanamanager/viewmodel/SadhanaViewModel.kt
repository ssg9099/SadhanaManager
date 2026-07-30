package com.ssg9099.sadhanamanager.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ssg9099.sadhanamanager.data.ChantingSession
import com.ssg9099.sadhanamanager.data.SadhanaRecord
import com.ssg9099.sadhanamanager.repository.SadhanaRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter

class SadhanaViewModel(private val repository: SadhanaRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(SadhanaUiState())
    val uiState: StateFlow<SadhanaUiState> = _uiState.asStateFlow()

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
                            wakeUpNotes = record.wakeUpNotes,
                            sleepNotes = record.sleepNotes,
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
                            wakeUpNotes = "",
                            sleepNotes = "",
                            isLoading = false
                        )
                    }
                }
            }
        }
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
                wakeUpNotes = state.wakeUpNotes,
                sleepNotes = state.sleepNotes
            )
            repository.saveRecord(record)
        }
    }
}
