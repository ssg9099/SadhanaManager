package com.ssg9099.sadhanamanager.viewmodel

data class SadhanaUiState(
    val date: String = "",
    val wakeUpTime: String = "",
    val sleepTime: String = "",
    val roundsCompleted: Int = 0,
    val readingTopic: String = "",
    val readingDurationMinutes: String = "",
    val isLoading: Boolean = false
)
