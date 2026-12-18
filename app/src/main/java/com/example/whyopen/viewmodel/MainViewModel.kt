package com.example.whyopen.viewmodel

import androidx.lifecycle.ViewModel
import com.example.whyopen.storage.WhyOpenRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class MainUiState(
    val userName: String = "Focused Mind",
    val userProfession: String = "Software Engineer",
    val savedTimeMins: Int = 0,
    val streakDays: Int = 0,
    val blockedToday: Int = 0,
    val focusScore: Int = 0
)

class MainViewModel(private val repository: WhyOpenRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(MainUiState())
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    fun loadDashboardData() {
        _uiState.value = MainUiState(
            userName = repository.getUserName(),
            userProfession = repository.getUserProfession(),
            savedTimeMins = repository.getTotalSavedTime(),
            streakDays = repository.getFocusStreak(),
            blockedToday = repository.getBlockedAttemptsToday(),
            focusScore = repository.getDailyFocusScore()
        )
    }
}
