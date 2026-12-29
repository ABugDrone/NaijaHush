package com.example.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface BlockRuleDao {
    @Query("SELECT * FROM block_rules ORDER BY isDefault DESC, createdAt DESC")
    fun observeAllRules(): Flow<List<BlockRule>>

    @Query("SELECT * FROM block_rules WHERE isEnabled = 1")
    suspend fun getEnabledRulesDirect(): List<BlockRule>

    @Query("SELECT * FROM block_rules WHERE isDefault = 1")
    suspend fun getDefaultRulesDirect(): List<BlockRule>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAllIgnore(rules: List<BlockRule>)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertRule(rule: BlockRule): Long

    @Update
    suspend fun updateRule(rule: BlockRule)

    @Delete
    suspend fun deleteRule(rule: BlockRule)

    @Query("UPDATE block_rules SET isEnabled = :enabled WHERE id = :id")
    suspend fun setRuleEnabled(id: Long, enabled: Boolean)

    @Query("SELECT COUNT(*) FROM block_rules WHERE pattern = :pattern AND id != :excludeId")
    suspend fun countByPattern(pattern: String, excludeId: Long = -1): Int
}
