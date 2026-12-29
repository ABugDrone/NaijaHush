package com.example.data

object DefaultRules {
    val nigerianDefaults: List<BlockRule> = listOf(
        BlockRule(
            pattern = "+23420",
            ruleType = RuleType.PREFIX.storageValue,
            label = "Nigeria +23420 numbers",
            isDefault = true,
            isEnabled = true
        ),
        BlockRule(
            pattern = "+234700123",
            ruleType = RuleType.PREFIX.storageValue,
            label = "Nigeria +234700123 numbers",
            isDefault = true,
            isEnabled = true
        ),
        BlockRule(
            pattern = "020xxxxxxxx",
            ruleType = RuleType.WILDCARD.storageValue,
            label = "All 020 numbers (8 digits)",
            isDefault = true,
            isEnabled = true
        ),
        BlockRule(
            pattern = "0700123xxxx",
            ruleType = RuleType.WILDCARD.storageValue,
            label = "All 0700123 numbers (4 digits)",
            isDefault = true,
            isEnabled = true
        )
    )
}
