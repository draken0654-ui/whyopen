package com.example.whyopen.backend

import com.example.whyopen.storage.SettingsManager

/** AI-backed semantic verification. Failures are surfaced to the UI; they never unlock an app. */
object AiSemanticVerifier {
    suspend fun isAnswerFactuallyCorrect(
        settingsManager: SettingsManager,
        question: Question,
        userAnswer: String
    ): Boolean = AiQuestionEngine.verifyAnswer(settingsManager, question, userAnswer)
}
