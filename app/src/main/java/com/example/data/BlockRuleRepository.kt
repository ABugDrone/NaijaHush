package com.example.data

import kotlinx.coroutines.flow.Flow

class BlockRuleRepository(private val dao: BlockRuleDao) {

    val allRules: Flow<List<BlockRule>> = dao.observeAllRules()

    suspend fun getEnabledRulesDirect(): List<BlockRule> {
        val current = dao.getEnabledRulesDirect()
        if (current.isEmpty() && dao.getDefaultRulesDirect().isEmpty()) {
            dao.insertAllIgnore(DefaultRules.nigerianDefaults)
            return dao.getEnabledRulesDirect()
        }
        return current
    }

    suspend fun addRule(pattern: String, ruleType: RuleType, label: String): Result<Long> {
        val sanitized = SpamRuleMatcher.sanitizePattern(pattern, ruleType)
        val validationError = SpamRuleMatcher.validatePattern(sanitized, ruleType)
        if (validationError != null) {
            return Result.failure(IllegalArgumentException(validationError))
        }
        if (dao.countByPattern(sanitized) > 0) {
            return Result.failure(IllegalStateException("This number is already on your blocked list"))
        }
        val finalLabel = label.trim().ifEmpty {
            when (ruleType) {
                RuleType.PREFIX -> "Custom Prefix"
                RuleType.WILDCARD -> "Custom Pattern"
                RuleType.EXACT -> "Custom Number"
            }
        }
        val id = dao.insertRule(
            BlockRule(
                pattern = sanitized,
                ruleType = ruleType.storageValue,
                label = finalLabel,
                isDefault = false,
                isEnabled = true
            )
        )
        return Result.success(id)
    }

    suspend fun updateRule(rule: BlockRule, newPattern: String, newType: RuleType, newLabel: String): Result<Unit> {
        val sanitized = if (rule.isDefault) rule.pattern else SpamRuleMatcher.sanitizePattern(newPattern, newType)
        if (!rule.isDefault) {
            val validationError = SpamRuleMatcher.validatePattern(sanitized, newType)
            if (validationError != null) {
                return Result.failure(IllegalArgumentException(validationError))
            }
            if (dao.countByPattern(sanitized, excludeId = rule.id) > 0) {
                return Result.failure(IllegalStateException("Another entry already uses this number"))
            }
        }
        val updated = rule.copy(
            pattern = sanitized,
            ruleType = if (rule.isDefault) rule.ruleType else newType.storageValue,
            label = newLabel.trim().ifEmpty { rule.label }
        )
        dao.updateRule(updated)
        return Result.success(Unit)
    }

    suspend fun setRuleEnabled(id: Long, enabled: Boolean) {
        dao.setRuleEnabled(id, enabled)
    }

    suspend fun deleteRule(rule: BlockRule) {
        if (!rule.isDefault) {
            dao.deleteRule(rule)
        }
    }

    suspend fun restoreDefaults() {
        dao.insertAllIgnore(DefaultRules.nigerianDefaults)
        val defaults = dao.getDefaultRulesDirect()
        defaults.forEach { rule ->
            if (!rule.isEnabled) {
                dao.setRuleEnabled(rule.id, true)
            }
        }
    }

    suspend fun ensureDefaultsSeeded() {
        if (dao.getDefaultRulesDirect().size < DefaultRules.nigerianDefaults.size) {
            dao.insertAllIgnore(DefaultRules.nigerianDefaults)
        }
    }
}
