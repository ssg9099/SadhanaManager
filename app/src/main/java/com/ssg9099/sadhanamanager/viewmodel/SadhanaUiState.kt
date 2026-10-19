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
    val serviceName: String = "",
    val serviceTime: String = "",
    val wakeUpNotes: String = "",
    val sleepNotes: String = "",
    val chantingCompletedTime: String = "",
    val shareHeader: String = "",
    val shareFooter: String = "",
    val shareNotes: Boolean = false,
    val themeMode: String = "SYSTEM",
    val remindersEnabled: Boolean = false,
    val reminderHour: Int = 6,
    val reminderMinute: Int = 0,
    val isLoading: Boolean = false
) {
    val totalRounds: Int
        get() = chantingSessions.sumOf { it.rounds }
}
