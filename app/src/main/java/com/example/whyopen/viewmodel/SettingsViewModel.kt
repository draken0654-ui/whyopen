package com.example.whyopen.viewmodel

import androidx.lifecycle.ViewModel
import com.example.whyopen.storage.WhyOpenRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class SettingsUiState(
    val name: String = "",
    val profession: String = "",
    val topics: String = "",
    val difficulty: String = "Intermediate"
)

class SettingsViewModel(private val repository: WhyOpenRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    fun loadSettings() {
        _uiState.value = SettingsUiState(
            name = repository.getUserName(),
            profession = repository.getUserProfession(),
            topics = repository.getUserTopics(),
            difficulty = repository.getDifficultyLevel()
        )
    }

    fun updateName(name: String) {
        _uiState.value = _uiState.value.copy(name = name)
        repository.setUserName(name)
    }

    fun updateProfession(profession: String) {
        _uiState.value = _uiState.value.copy(profession = profession)
        repository.setUserProfession(profession)
    }

    fun updateTopics(topics: String) {
        _uiState.value = _uiState.value.copy(topics = topics)
        repository.setUserTopics(topics)
    }

    fun updateDifficulty(level: String) {
        _uiState.value = _uiState.value.copy(difficulty = level)
        repository.setDifficultyLevel(level)
    }
}
