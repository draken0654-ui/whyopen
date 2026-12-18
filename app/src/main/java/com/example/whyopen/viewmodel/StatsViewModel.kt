package com.example.whyopen.viewmodel

import androidx.lifecycle.ViewModel
import com.example.whyopen.storage.DayStats
import com.example.whyopen.storage.WhyOpenRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class StatsUiState(
    val weeklyActivity: List<DayStats> = emptyList(),
    val distractingApps: List<Pair<String, Int>> = emptyList(),
    val selectedDay: DayStats? = null
)

class StatsViewModel(private val repository: WhyOpenRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(StatsUiState())
    val uiState: StateFlow<StatsUiState> = _uiState.asStateFlow()

    fun loadStats() {
        val activity = repository.getWeeklyActivity()
        val apps = repository.getMostDistractingApps()
        _uiState.value = StatsUiState(
            weeklyActivity = activity,
            distractingApps = apps,
            selectedDay = activity.lastOrNull()
        )
    }

    fun selectDay(day: DayStats) {
        _uiState.value = _uiState.value.copy(selectedDay = day)
    }
}
