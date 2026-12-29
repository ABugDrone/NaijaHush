package com.example.data

import kotlinx.coroutines.flow.Flow

class UnknownCallerLogRepository(private val dao: UnknownCallerLogDao) {

    val allLogs: Flow<List<UnknownCallerLog>> = dao.observeAllLogs()

    suspend fun recordUnknownCall(
        revealedNumber: String?,
        displayName: String?,
        presentationLabel: String,
        timestamp: Long = System.currentTimeMillis()
    ) {
        val cleanNumber = revealedNumber?.trim()?.takeIf { it.isNotEmpty() }
        val cleanName = displayName?.trim()?.takeIf { it.isNotEmpty() }
        dao.insertLog(
            UnknownCallerLog(
                revealedNumber = cleanNumber,
                displayName = cleanName,
                presentationLabel = presentationLabel,
                timestamp = timestamp
            )
        )
    }

    suspend fun deleteLog(log: UnknownCallerLog) {
        dao.deleteLog(log)
    }

    suspend fun clearAll() {
        dao.clearAll()
    }
}
