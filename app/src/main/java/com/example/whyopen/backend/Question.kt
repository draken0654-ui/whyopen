package com.example.whyopen.backend

enum class QuestionType {
    KNOWLEDGE,
    REASONING,
    REFLECTION
}

data class Question(
    val text: String,
    val answer: String? = null,
    val acceptableAnswers: List<String> = emptyList(),
    val type: QuestionType = QuestionType.KNOWLEDGE,
    val hint: String? = null,
)
