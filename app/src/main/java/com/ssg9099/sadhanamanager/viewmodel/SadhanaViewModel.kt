package com.ssg9099.sadhanamanager.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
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
    private val dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")

    init {
        setDate(LocalDate.now().format(dateFormatter))
    }

    fun setDate(date: String) {
        _uiState.update { it.copy(date = date, isLoading = true) }
        viewModelScope.launch {
            repository.getRecordByDate(date).collect { record ->
                if (record != null) {
                    _uiState.update {
                        it.copy(
                            wakeUpTime = record.wakeUpTime,
                            sleepTime = record.sleepTime,
                            roundsCompleted = record.roundsCompleted,
                            readingTopic = record.readingTopic,
                            readingDurationMinutes = record.readingDurationMinutes.toString(),
                            isLoading = false
                        )
                    }
                } else {
                    _uiState.update {
                        it.copy(
                            wakeUpTime = "",
                            sleepTime = "",
                            roundsCompleted = 0,
                            readingTopic = "",
                            readingDurationMinutes = "",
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

    fun onSleepTimeChange(time: String) {
        _uiState.update { it.copy(sleepTime = time) }
        scheduleSave()
    }

    fun onRoundsChange(rounds: Int) {
        _uiState.update { it.copy(roundsCompleted = rounds) }
        scheduleSave()
    }

    fun onReadingTopicChange(topic: String) {
        _uiState.update { it.copy(readingTopic = topic) }
        scheduleSave()
    }

    fun onReadingDurationChange(duration: String) {
        // Only update if numeric
        if (duration.isEmpty() || duration.all { it.isDigit() }) {
            _uiState.update { it.copy(readingDurationMinutes = duration) }
            scheduleSave()
        }
    }

    private fun scheduleSave() {
        saveJob?.cancel()
        saveJob = viewModelScope.launch {
            delay(500) // Debounce save
            val state = _uiState.value
            val record = SadhanaRecord(
                date = state.date,
                wakeUpTime = state.wakeUpTime,
                sleepTime = state.sleepTime,
                roundsCompleted = state.roundsCompleted,
                readingTopic = state.readingTopic,
                readingDurationMinutes = state.readingDurationMinutes.toIntOrNull() ?: 0
            )
            repository.saveRecord(record)
        }
    }
}
