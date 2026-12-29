package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "unknown_caller_logs")
data class UnknownCallerLog(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val revealedNumber: String?,
    val displayName: String?,
    val presentationLabel: String,
    val timestamp: Long = System.currentTimeMillis()
)
