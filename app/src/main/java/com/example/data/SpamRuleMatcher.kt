package com.example.data

/**
 * Pure Kotlin offline matcher for Nigerian spam call numbers, prefixes, and wildcards.
 * Handles exact cross-format equivalence between +234, 234, 00234, and local 0 prefixes.
 */
object SpamRuleMatcher {

    /**
     * Returns the first matching enabled [BlockRule], or null if the incoming number should ring.
     */
    fun findMatchingRule(rawNumber: String, rules: List<BlockRule>): BlockRule? {
        val candidates = buildComparableForms(rawNumber)
        if (candidates.isEmpty()) return null
        return rules.firstOrNull { rule -> rule.isEnabled && matches(candidates, rule) }
    }

    fun matchesRule(rawNumber: String, rule: BlockRule): Boolean {
        val candidates = buildComparableForms(rawNumber)
        if (candidates.isEmpty()) return false
        return matches(candidates, rule)
    }

    private fun matches(numberForms: Set<String>, rule: BlockRule): Boolean {
        val patternForms = buildComparableForms(rule.pattern, allowWildcard = rule.type == RuleType.WILDCARD)
        if (patternForms.isEmpty()) return false

        return when (rule.type) {
            RuleType.PREFIX -> {
                patternForms.any { p ->
                    val cleanPrefix = p.trimEnd('*')
                    cleanPrefix.isNotEmpty() && numberForms.any { n -> n.startsWith(cleanPrefix) }
                }
            }

            RuleType.WILDCARD -> {
                patternForms.any { p ->
                    numberForms.any { n -> wildcardDigitsMatch(n, p) }
                }
            }

            RuleType.EXACT -> {
                patternForms.any { p -> numberForms.contains(p) }
            }
        }
    }

    /**
     * O(N) exact-length digit matcher where lowercase 'x' matches any single digit '0'..'9'.
     */
    private fun wildcardDigitsMatch(number: String, pattern: String): Boolean {
        if (number.length != pattern.length) return false
        for (i in pattern.indices) {
            val pc = pattern[i]
            val nc = number[i]
            if (pc == 'x') {
                if (nc !in '0'..'9') return false
            } else if (pc != nc) {
                return false
            }
        }
        return true
    }

    /**
     * Strips formatting characters and produces canonical Nigerian digit-only forms:
     * - If input starts with +234..., 00234..., or 234..., generates both "234..." and "0..." forms.
     * - If input starts with 0..., generates both "0..." and "234..." forms.
     */
    fun buildComparableForms(input: String, allowWildcard: Boolean = false): Set<String> {
        val cleaned = buildString(input.length) {
            for (ch in input) {
                when {
                    ch in '0'..'9' -> append(ch)
                    allowWildcard && (ch == 'x' || ch == 'X') -> append('x')
                }
            }
        }
        if (cleaned.isEmpty()) return emptySet()

        val forms = linkedSetOf<String>()
        val withoutIdd = if (cleaned.startsWith("00234") && cleaned.length > 5) {
            cleaned.substring(2)
        } else {
            cleaned
        }

        forms.add(withoutIdd)

        when {
            withoutIdd.startsWith("234") && withoutIdd.length > 3 -> {
                val national = withoutIdd.substring(3)
                forms.add("0$national")
            }
            withoutIdd.startsWith("0") && withoutIdd.length > 1 -> {
                val national = withoutIdd.substring(1)
                forms.add("234$national")
            }
        }
        return forms
    }

    fun sanitizePattern(raw: String, ruleType: RuleType): String {
        val trimmed = raw.trim().replace(Regex("[\\s\\-().]"), "")
        val lower = trimmed.lowercase()
        return when (ruleType) {
            RuleType.PREFIX -> lower.trimEnd('*')
            RuleType.WILDCARD -> lower
            RuleType.EXACT -> lower.replace("x", "")
        }
    }

    fun validatePattern(sanitized: String, ruleType: RuleType): String? {
        if (sanitized.isEmpty()) return "Enter a phone number or pattern"
        val allowed = if (ruleType == RuleType.WILDCARD) {
            Regex("^\\+?[0-9x]+$")
        } else {
            Regex("^\\+?[0-9]+$")
        }
        if (!allowed.matches(sanitized)) {
            return if (ruleType == RuleType.WILDCARD) {
                "Use digits, a starting +, and x for any digit"
            } else {
                "Use digits and a starting + only"
            }
        }
        val effectiveCount = sanitized.count { it in '0'..'9' || it == 'x' }
        if (effectiveCount < 3) return "Enter at least 3 digits"
        if (ruleType == RuleType.WILDCARD && !sanitized.contains('x')) {
            return "Add at least one x digit or choose Exact or Starts With"
        }
        return null
    }

    fun equivalentPreview(pattern: String, ruleType: RuleType): String? {
        val sanitized = sanitizePattern(pattern, ruleType)
        if (sanitized.length < 4) return null
        val forms = buildComparableForms(sanitized, allowWildcard = ruleType == RuleType.WILDCARD)
        val alt = forms.firstOrNull { !sanitized.endsWith(it) && sanitized.removePrefix("+") != it }
            ?: return null
        return if (alt.startsWith("234")) "+$alt" else alt
    }
}
