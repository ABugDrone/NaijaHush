package com.example.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

enum class RuleType(val storageValue: String) {
    PREFIX("PREFIX"),
    WILDCARD("WILDCARD"),
    EXACT("EXACT");

    companion object {
        fun fromStorage(value: String): RuleType =
            entries.firstOrNull { it.storageValue.equals(value, ignoreCase = true) } ?: EXACT
    }
}

@Entity(
    tableName = "block_rules",
    indices = [Index(value = ["pattern"], unique = true)]
)
data class BlockRule(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val pattern: String,
    val ruleType: String,
    val label: String,
    val isDefault: Boolean = false,
    val isEnabled: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
) {
    val type: RuleType
        get() = RuleType.fromStorage(ruleType)
}
