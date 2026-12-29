package com.example.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface UnknownCallerLogDao {
    @Query("SELECT * FROM unknown_caller_logs ORDER BY timestamp DESC")
    fun observeAllLogs(): Flow<List<UnknownCallerLog>>

    @Insert
    suspend fun insertLog(log: UnknownCallerLog): Long

    @Delete
    suspend fun deleteLog(log: UnknownCallerLog)

    @Query("DELETE FROM unknown_caller_logs")
    suspend fun clearAll()
}
