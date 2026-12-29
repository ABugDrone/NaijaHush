package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.BlockRule
import com.example.data.BlockRuleRepository
import com.example.data.RuleType
import com.example.data.SpamRuleMatcher
import com.example.data.UnknownCallerLog
import com.example.data.UnknownCallerLogRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class RuleFilter {
    ALL,
    DEFAULT_NG,
    CUSTOM,
    ACTIVE
}

data class ScreeningRoleState(
    val isSupported: Boolean = true,
    val isHeld: Boolean = false
)

data class MainUiState(
    val allRules: List<BlockRule> = emptyList(),
    val filteredRules: List<BlockRule> = emptyList(),
    val unknownCallerLogs: List<UnknownCallerLog> = emptyList(),
    val searchQuery: String = "",
    val selectedFilter: RuleFilter = RuleFilter.ALL,
    val roleState: ScreeningRoleState = ScreeningRoleState(),
    val defaultCount: Int = 0,
    val customCount: Int = 0,
    val activeCount: Int = 0,
    val isLoading: Boolean = true
)

class MainViewModel(
    private val repository: BlockRuleRepository,
    private val unknownLogRepository: UnknownCallerLogRepository
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    private val _selectedFilter = MutableStateFlow(RuleFilter.ALL)
    private val _roleState = MutableStateFlow(ScreeningRoleState())
    private val _events = MutableSharedFlow<String>(extraBufferCapacity = 4)

    val events: SharedFlow<String> = _events.asSharedFlow()

    val uiState: StateFlow<MainUiState> = combine(
        repository.allRules,
        unknownLogRepository.allLogs,
        _searchQuery,
        _selectedFilter,
        _roleState
    ) { rules, unknownLogs, query, filter, role ->
        val trimmed = query.trim()
        val filtered = rules.filter { rule ->
            val matchesFilter = when (filter) {
                RuleFilter.ALL -> true
                RuleFilter.DEFAULT_NG -> rule.isDefault
                RuleFilter.CUSTOM -> !rule.isDefault
                RuleFilter.ACTIVE -> rule.isEnabled
            }
            val matchesQuery = if (trimmed.isEmpty()) {
                true
            } else {
                rule.pattern.contains(trimmed, ignoreCase = true) ||
                    rule.label.contains(trimmed, ignoreCase = true) ||
                    rule.ruleType.contains(trimmed, ignoreCase = true)
            }
            matchesFilter && matchesQuery
        }
        MainUiState(
            allRules = rules,
            filteredRules = filtered,
            unknownCallerLogs = unknownLogs,
            searchQuery = query,
            selectedFilter = filter,
            roleState = role,
            defaultCount = rules.count { it.isDefault },
            customCount = rules.count { !it.isDefault },
            activeCount = rules.count { it.isEnabled },
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = MainUiState()
    )

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun selectFilter(filter: RuleFilter) {
        _selectedFilter.value = filter
    }

    fun updateRoleState(isSupported: Boolean, isHeld: Boolean) {
        _roleState.value = ScreeningRoleState(isSupported = isSupported, isHeld = isHeld)
    }

    fun toggleRule(rule: BlockRule, enabled: Boolean) {
        viewModelScope.launch {
            repository.setRuleEnabled(rule.id, enabled)
        }
    }

    fun addRule(
        pattern: String,
        ruleType: RuleType,
        label: String,
        onSuccess: () -> Unit = {},
        onError: (String) -> Unit = {}
    ) {
        viewModelScope.launch {
            repository.addRule(pattern, ruleType, label)
                .onSuccess {
                    _events.tryEmit("Number added to your blocked list")
                    onSuccess()
                }
                .onFailure { err ->
                    onError(err.message ?: "Could not save this number")
                }
        }
    }

    fun updateRule(
        rule: BlockRule,
        pattern: String,
        ruleType: RuleType,
        label: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            repository.updateRule(rule, pattern, ruleType, label)
                .onSuccess {
                    _events.tryEmit("Rule updated")
                    onSuccess()
                }
                .onFailure { err ->
                    onError(err.message ?: "Could not update this rule")
                }
        }
    }

    fun deleteRule(rule: BlockRule) {
        viewModelScope.launch {
            repository.deleteRule(rule)
            _events.tryEmit("Removed from your blocked list")
        }
    }

    fun restoreDefaults() {
        viewModelScope.launch {
            repository.restoreDefaults()
            _events.tryEmit("Default Nigerian numbers restored")
        }
    }

    fun deleteUnknownLog(log: UnknownCallerLog) {
        viewModelScope.launch {
            unknownLogRepository.deleteLog(log)
            _events.tryEmit("Entry removed")
        }
    }

    fun clearUnknownLogs() {
        viewModelScope.launch {
            unknownLogRepository.clearAll()
            _events.tryEmit("Log cleared")
        }
    }

    fun notifyMessage(message: String) {
        _events.tryEmit(message)
    }

    fun testNumber(rawNumber: String): BlockRule? {
        return SpamRuleMatcher.findMatchingRule(rawNumber, uiState.value.allRules)
    }

    fun formatShareableList(): String {
        val active = uiState.value.allRules.filter { it.isEnabled }
        return buildString {
            appendLine("NaijaHush Blocked Numbers")
            appendLine("by Dronebug Technologies & Services")
            appendLine("https://www.dronebugtech.shop")
            appendLine()
            active.forEach { rule ->
                appendLine("${rule.pattern} - ${rule.label}")
            }
        }.trim()
    }

    fun formatPrefixClipboard(): String {
        return uiState.value.allRules
            .filter { it.isEnabled }
            .joinToString("\n") { it.pattern }
    }

    class Factory(
        private val repository: BlockRuleRepository,
        private val unknownLogRepository: UnknownCallerLogRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(MainViewModel::class.java)) {
                return MainViewModel(repository, unknownLogRepository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
