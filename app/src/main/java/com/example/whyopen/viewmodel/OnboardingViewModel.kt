package com.example.whyopen.viewmodel

import androidx.lifecycle.ViewModel
import com.example.whyopen.storage.WhyOpenRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class OnboardingUiState(
    val name: String = "",
    val profession: String = "",
    val topics: String = "",
    val difficulty: String = "Intermediate"
)

class OnboardingViewModel(private val repository: WhyOpenRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(OnboardingUiState())
    val uiState: StateFlow<OnboardingUiState> = _uiState.asStateFlow()

    fun updateName(name: String) {
        _uiState.value = _uiState.value.copy(name = name)
    }

    fun updateProfession(profession: String) {
        _uiState.value = _uiState.value.copy(profession = profession)
    }

    fun updateTopics(topics: String) {
        _uiState.value = _uiState.value.copy(topics = topics)
    }

    fun updateDifficulty(level: String) {
        _uiState.value = _uiState.value.copy(difficulty = level)
    }

    fun submitOnboarding(onSuccess: () -> Unit) {
        val state = _uiState.value
        val finalName = if (state.name.isBlank()) "Focused Mind" else state.name.trim()
        val finalProf = if (state.profession.isBlank()) "Software Engineer" else state.profession.trim()
        val finalTopics = if (state.topics.isBlank()) "Data Structures, Algorithms" else state.topics.trim()

        repository.setUserName(finalName)
        repository.setUserProfession(finalProf)
        repository.setUserTopics(finalTopics)
        repository.setDifficultyLevel(state.difficulty)
        repository.setOnboardingCompleted(true)

        onSuccess()
    }
}
