package com.ssg9099.sadhanamanager.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Represents a daily Sadhana record.
 * The primary key is the date in "yyyy-MM-dd" format to ensure one record per day.
 */
@Entity(tableName = "sadhana_records")
data class SadhanaRecord(
    @PrimaryKey
    val date: String,
    val wakeUpTime: String = "",
    val sleepTime: String = "",
    val roundsCompleted: Int = 0,
    val readingTopic: String = "",
    val readingDurationMinutes: Int = 0,
    val hearingTopic: String = "",
    val hearingDurationMinutes: Int = 0,
    val wakeUpNotes: String = "",
    val sleepNotes: String = "",
    val serviceName: String = "",
    val serviceTime: String = "",
    val chantingCompletedTime: String = "",
    val chapter: String = "",
    val notes: String = "",
    val goal: Int = 0,
    val hearingSpeaker: String = ""
)
