package com.example

import com.example.data.BlockRule
import com.example.data.DefaultRules
import com.example.data.RuleType
import com.example.data.SpamRuleMatcher
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class SpamRuleMatcherTest {

    private val defaults = DefaultRules.nigerianDefaults

    @Test
    fun blocksAllPlus23420PrefixesAndFormattedVariants() {
        assertNotNull(SpamRuleMatcher.findMatchingRule("+2342012345678", defaults))
        assertNotNull(SpamRuleMatcher.findMatchingRule("+234 20 0000 0000", defaults))
        assertNotNull(SpamRuleMatcher.findMatchingRule("2342099999999", defaults))
        assertNotNull(SpamRuleMatcher.findMatchingRule("002342048291034", defaults))
        assertNotNull(SpamRuleMatcher.findMatchingRule("+23420", defaults))
    }

    @Test
    fun blocksAllPlus234700123PrefixesAndLocalEquivalents() {
        assertNotNull(SpamRuleMatcher.findMatchingRule("+2347001230000", defaults))
        assertNotNull(SpamRuleMatcher.findMatchingRule("+2347001239999", defaults))
        assertNotNull(SpamRuleMatcher.findMatchingRule("+234-700-123-4567", defaults))
        assertNotNull(SpamRuleMatcher.findMatchingRule("002347001231111", defaults))
        assertNotNull(SpamRuleMatcher.findMatchingRule("07001238888", defaults))
    }

    @Test
    fun blocksAll020xxxxxxxxWildcardsExactLength() {
        val onlyLocal020 = listOf(defaults.first { it.pattern == "020xxxxxxxx" })
        assertNotNull(SpamRuleMatcher.findMatchingRule("02000000000", onlyLocal020))
        assertNotNull(SpamRuleMatcher.findMatchingRule("02099999999", onlyLocal020))
        assertNotNull(SpamRuleMatcher.findMatchingRule("+2342012345678", onlyLocal020))
        assertNull(SpamRuleMatcher.findMatchingRule("0201234567", onlyLocal020))
        assertNull(SpamRuleMatcher.findMatchingRule("020123456789", onlyLocal020))
        assertNull(SpamRuleMatcher.findMatchingRule("08012345678", onlyLocal020))
    }

    @Test
    fun blocksAll0700123xxxxWildcardsExactLength() {
        val onlyTollFree = listOf(defaults.first { it.pattern == "0700123xxxx" })
        assertNotNull(SpamRuleMatcher.findMatchingRule("07001230000", onlyTollFree))
        assertNotNull(SpamRuleMatcher.findMatchingRule("07001239999", onlyTollFree))
        assertNotNull(SpamRuleMatcher.findMatchingRule("+2347001235555", onlyTollFree))
        assertNull(SpamRuleMatcher.findMatchingRule("0700123999", onlyTollFree))
        assertNull(SpamRuleMatcher.findMatchingRule("07001240000", onlyTollFree))
    }

    @Test
    fun allowsRegularNigerianMobileNumbers() {
        assertNull(SpamRuleMatcher.findMatchingRule("08031234567", defaults))
        assertNull(SpamRuleMatcher.findMatchingRule("+2348091112222", defaults))
        assertNull(SpamRuleMatcher.findMatchingRule("09055556666", defaults))
        assertNull(SpamRuleMatcher.findMatchingRule("07005551234", defaults))
    }

    @Test
    fun respectsDisabledRulesAndCustomExactRules() {
        val disabled = defaults.map { it.copy(isEnabled = false) }
        assertNull(SpamRuleMatcher.findMatchingRule("02012345678", disabled))

        val custom = listOf(
            BlockRule(
                id = 99,
                pattern = "08039998888",
                ruleType = RuleType.EXACT.storageValue,
                label = "Custom spam",
                isDefault = false,
                isEnabled = true
            )
        )
        assertNotNull(SpamRuleMatcher.findMatchingRule("+2348039998888", custom))
        assertNotNull(SpamRuleMatcher.findMatchingRule("08039998888", custom))
        assertNull(SpamRuleMatcher.findMatchingRule("08039998889", custom))
    }

    @Test
    fun validatesRuleInputsProperly() {
        assertNull(SpamRuleMatcher.validatePattern("+23420", RuleType.PREFIX))
        assertNull(SpamRuleMatcher.validatePattern("020xxxxxxxx", RuleType.WILDCARD))
        assertNotNull(SpamRuleMatcher.validatePattern("02012345", RuleType.WILDCARD))
        assertNotNull(SpamRuleMatcher.validatePattern("", RuleType.EXACT))
        assertNotNull(SpamRuleMatcher.validatePattern("12", RuleType.PREFIX))
        assertEquals("020", SpamRuleMatcher.equivalentPreview("+23420", RuleType.PREFIX))
    }
}
