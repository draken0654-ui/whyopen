package com.example.whyopen.backend

import com.example.whyopen.storage.SettingsManager

enum class QuestionType { REFLECTIVE, KNOWLEDGE, LOGIC, MATH }

data class Question(
    val text: String,
    val answer: String? = null,
    val acceptableAnswers: List<String> = emptyList(),
    val type: QuestionType = QuestionType.KNOWLEDGE,
    val hint: String? = null
)

class QuestionManager {

    fun isAnswerCorrect(
        userAnswer: String,
        expectedAnswer: String?,
        acceptableAnswers: List<String> = emptyList()
    ): Boolean {
        if (expectedAnswer == null && acceptableAnswers.isEmpty()) return true

        val u = userAnswer.trim().lowercase().replace(" ", "").replace("^", "").replace("*", "")
        if (u.isBlank()) return false

        // Check main expected answer
        if (expectedAnswer != null) {
            val e = expectedAnswer.trim().lowercase().replace(" ", "").replace("^", "").replace("*", "")
            if (u == e) return true
            val eInner = e.removePrefix("o(").removeSuffix(")")
            if (u == eInner) return true
        }

        // Check all acceptable answer variations & synonyms
        for (alt in acceptableAnswers) {
            val altClean = alt.trim().lowercase().replace(" ", "").replace("^", "").replace("*", "")
            if (u == altClean) return true
            val altInner = altClean.removePrefix("o(").removeSuffix(")")
            if (u == altInner) return true
            if (altClean.length >= 2 && u.contains(altClean)) return true
            if (u.length >= 2 && altClean.contains(u)) return true
        }

        return false
    }

    fun getProfileQuestion(settingsManager: SettingsManager): Question {
        val userName = settingsManager.getUserName()
        val profession = settingsManager.getUserProfession()
        val topics = settingsManager.getUserTopics()
        val level = settingsManager.getDifficultyLevel()

        val generatedQuestions = generateProfileQuestionPool(userName, profession, topics, level)
        val poolKey = "${userName.trim()}_${profession.trim()}_${topics.trim()}_${level.trim()}"
        val index = settingsManager.getNextQuestionIndex(poolKey, generatedQuestions.size)
        return generatedQuestions[index % generatedQuestions.size]
    }

    private fun generateProfileQuestionPool(
        userName: String,
        profession: String,
        topics: String,
        level: String
    ): List<Question> {
        val rawTopics = topics.split(",").map { it.trim() }.filter { it.isNotBlank() }
        val pool = mutableListOf<Question>()

        // 1. Generate Questions dynamically for EACH topic entered by the user
        for (topic in rawTopics) {
            val lowerTopic = topic.lowercase()

            // Subject-specific knowledge matchers
            if (lowerTopic.contains("dsa") || lowerTopic.contains("algo") || lowerTopic.contains("data structure")) {
                pool.add(
                    Question(
                        text = "[$topic • $level]\nWhat is the worst-case time complexity of QuickSort?",
                        answer = "O(n^2)",
                        acceptableAnswers = listOf("O(n^2)", "O(n2)", "n^2", "n2", "o(n*n)", "quadratic"),
                        hint = "Focus: $topic ($level)"
                    )
                )
                pool.add(
                    Question(
                        text = "[$topic • $level]\nWhich data structure uses LIFO (Last In First Out)?",
                        answer = "Stack",
                        acceptableAnswers = listOf("Stack", "stacks", "call stack"),
                        hint = "Focus: $topic ($level)"
                    )
                )
                pool.add(
                    Question(
                        text = "[$topic • $level]\nWhat is the average time complexity of searching in a Hash Table?",
                        answer = "O(1)",
                        acceptableAnswers = listOf("O(1)", "1", "constant"),
                        hint = "Focus: $topic ($level)"
                    )
                )
            } else if (lowerTopic.contains("os") || lowerTopic.contains("operating")) {
                pool.add(
                    Question(
                        text = "[$topic • $level]\nWhich condition is NOT required for a deadlock to occur?",
                        answer = "Preemption",
                        acceptableAnswers = listOf("Preemption", "no preemption"),
                        hint = "Focus: $topic ($level)"
                    )
                )
            } else if (lowerTopic.contains("sql") || lowerTopic.contains("dbms") || lowerTopic.contains("data")) {
                pool.add(
                    Question(
                        text = "[$topic • $level]\nWhat does the 'A' in ACID database properties stand for?",
                        answer = "Atomicity",
                        acceptableAnswers = listOf("Atomicity", "atomic"),
                        hint = "Focus: $topic ($level)"
                    )
                )
            } else {
                // Dynamic prompt generated specifically for any custom topic entered by the user
                pool.add(
                    Question(
                        text = "[$topic • $level]\nWhat is a primary goal or core principle in $topic?",
                        answer = null,
                        type = QuestionType.REFLECTIVE,
                        hint = "Subject Focus: $topic"
                    )
                )
                pool.add(
                    Question(
                        text = "[$topic • $level]\nHow does mastering $topic help your career as a $profession?",
                        answer = null,
                        type = QuestionType.REFLECTIVE,
                        hint = "Career Focus ($profession)"
                    )
                )
            }
        }

        // 2. Add personalized user reflection & mental agility challenges
        val mainTopic = rawTopics.firstOrNull() ?: topics
        pool.add(
            Question(
                text = "Hi $userName, why are you opening this app right now?",
                answer = null,
                type = QuestionType.REFLECTIVE,
                hint = "Goal Focus ($profession)"
            )
        )
        pool.add(
            Question(
                text = "Will opening this app help your $mainTopic goals today?",
                answer = null,
                type = QuestionType.REFLECTIVE,
                hint = "Study Intention ($mainTopic)"
            )
        )
        pool.add(
            Question(
                text = "[$mainTopic • $level]\nUnscramble this core focus word: CIPLINEDI",
                answer = "DISCIPLINE",
                acceptableAnswers = listOf("DISCIPLINE", "discipline"),
                type = QuestionType.LOGIC,
                hint = "Mental Agility Challenge"
            )
        )

        // Return top 20 personalized questions
        return pool.take(20)
    }
}
