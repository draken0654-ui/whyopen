package com.example.whyopen.backend

import android.content.Context
import com.example.whyopen.storage.SettingsManager

class QuestionManager {
    suspend fun getProfileQuestion(context: Context, settingsManager: SettingsManager): Question =
        AiQuestionEngine.generateQuestion(context, settingsManager)

    suspend fun isAnswerCorrect(
        settingsManager: SettingsManager,
        question: Question,
        userAnswer: String
    ): Boolean = AiSemanticVerifier.isAnswerFactuallyCorrect(settingsManager, question, userAnswer)
}
