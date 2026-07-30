package com.ssg9099.sadhanamanager.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "chanting_sessions",
    foreignKeys = [
        ForeignKey(
            entity = SadhanaRecord::class,
            parentColumns = ["date"],
            childColumns = ["sadhanaDate"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["sadhanaDate"])]
)
data class ChantingSession(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val sadhanaDate: String,
    val time: String,
    val rounds: Int
)
