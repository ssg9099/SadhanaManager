package com.ssg9099.sadhanamanager.viewmodel

import com.ssg9099.sadhanamanager.data.ChantingSession

data class SadhanaUiState(
    val date: String = "",
    val wakeUpTime: String = "",
    val sleepTime: String = "",
    val chantingSessions: List<ChantingSession> = emptyList(),
    val readingTopic: String = "",
    val readingDurationMinutes: String = "",
    val hearingTopic: String = "",
    val hearingDurationMinutes: String = "",
    val wakeUpNotes: String = "",
    val sleepNotes: String = "",
    val shareHeader: String = "",
    val shareFooter: String = "",
    val shareNotes: Boolean = false,
    val isLoading: Boolean = false
) {
    val totalRounds: Int
        get() = chantingSessions.sumOf { it.rounds }
}
