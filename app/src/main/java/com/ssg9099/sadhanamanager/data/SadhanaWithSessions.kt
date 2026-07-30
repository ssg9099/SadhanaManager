package com.ssg9099.sadhanamanager.data

import androidx.room.Embedded
import androidx.room.Relation

data class SadhanaWithSessions(
    @Embedded val record: SadhanaRecord,
    @Relation(
        parentColumn = "date",
        entityColumn = "sadhanaDate"
    )
    val sessions: List<ChantingSession>
)
