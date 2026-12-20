package com.example.whyopen.viewmodel

import androidx.lifecycle.ViewModel
import com.example.whyopen.storage.WhyOpenRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class AppSelectorUiState(
    val searchQuery: String = "",
    val blockedApps: Set<String> = emptySet()
)

class AppSelectorViewModel(private val repository: WhyOpenRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(AppSelectorUiState())
    val uiState: StateFlow<AppSelectorUiState> = _uiState.asStateFlow()

    fun loadBlockedApps() {
        _uiState.value = _uiState.value.copy(blockedApps = repository.getBlockedApps())
    }

    fun setSearchQuery(query: String) {
        _uiState.value = _uiState.value.copy(searchQuery = query)
    }

    fun toggleAppBlocked(packageName: String, blocked: Boolean) {
        repository.setAppBlocked(packageName, blocked)
        loadBlockedApps()
    }
}
