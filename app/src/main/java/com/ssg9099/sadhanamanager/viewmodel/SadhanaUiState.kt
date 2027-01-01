package com.ssg9099.sadhanamanager.viewmodel

import com.ssg9099.sadhanamanager.data.SadhanaWithSessions

data class SadhanaUiState(
    val card: SadhanaWithSessions? = null,
    val saving: Boolean = false,
    val failed: Boolean = false
)
