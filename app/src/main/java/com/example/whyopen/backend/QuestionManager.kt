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
            if (altClean.length >= 3 && u.contains(altClean)) return true
            if (u.length >= 3 && altClean.contains(u)) return true
        }

        return false
    }

    fun getProfileQuestion(settingsManager: SettingsManager): Question {
        val userName = settingsManager.getUserName()
        val profession = settingsManager.getUserProfession()
        val topics = settingsManager.getUserTopics()
        val level = settingsManager.getDifficultyLevel()

        val generatedQuestions = generateProfileQuestionPool(userName, profession, topics, level)
        val index = settingsManager.getNextQuestionIndex("profile_pool", generatedQuestions.size)
        return generatedQuestions[index % generatedQuestions.size]
    }

    private fun generateProfileQuestionPool(
        userName: String,
        profession: String,
        topics: String,
        level: String
    ): List<Question> {
        val rawTopics = topics.split(",").map { it.trim() }.filter { it.isNotBlank() }
        val mainTopic = rawTopics.firstOrNull() ?: topics
        val lowerTopics = topics.lowercase()

        val pool = mutableListOf<Question>()

        // 1. Technical / Domain Questions matching User Topics
        if (lowerTopics.contains("dsa") || lowerTopics.contains("algo") || lowerTopics.contains("data structure") || lowerTopics.contains("code") || lowerTopics.contains("computer")) {
            pool.add(
                Question(
                    text = "[$mainTopic • $level]\nWhat is the worst-case time complexity of QuickSort?",
                    answer = "O(n^2)",
                    acceptableAnswers = listOf("O(n^2)", "O(n2)", "n^2", "n2", "o(n*n)", "quadratic"),
                    hint = "Topic: $mainTopic ($level)"
                )
            )
            pool.add(
                Question(
                    text = "[$mainTopic • $level]\nWhich data structure uses LIFO (Last In First Out)?",
                    answer = "Stack",
                    acceptableAnswers = listOf("Stack", "stacks", "call stack"),
                    hint = "Topic: $mainTopic ($level)"
                )
            )
            pool.add(
                Question(
                    text = "[$mainTopic • $level]\nWhich data structure uses FIFO (First In First Out)?",
                    answer = "Queue",
                    acceptableAnswers = listOf("Queue", "queues", "fifo queue"),
                    hint = "Topic: $mainTopic ($level)"
                )
            )
            pool.add(
                Question(
                    text = "[$mainTopic • $level]\nWhat is the average time complexity of searching in a Hash Table?",
                    answer = "O(1)",
                    acceptableAnswers = listOf("O(1)", "1", "constant", "O(1) time"),
                    hint = "Topic: $mainTopic ($level)"
                )
            )
            pool.add(
                Question(
                    text = "[$mainTopic • $level]\nWhich algorithm is used to find the shortest path in a weighted graph?",
                    answer = "Dijkstra",
                    acceptableAnswers = listOf("Dijkstra", "dijkstras", "dijkstra's algorithm"),
                    hint = "Topic: $mainTopic ($level)"
                )
            )
        }

        if (lowerTopics.contains("os") || lowerTopics.contains("operating") || lowerTopics.contains("system")) {
            pool.add(
                Question(
                    text = "[$mainTopic • $level]\nWhich condition is NOT required for a deadlock to occur?",
                    answer = "Preemption",
                    acceptableAnswers = listOf("Preemption", "preemption", "no preemption"),
                    hint = "Topic: $mainTopic ($level)"
                )
            )
            pool.add(
                Question(
                    text = "[$mainTopic • $level]\nWhat is the smallest unit of execution in an operating system?",
                    answer = "Thread",
                    acceptableAnswers = listOf("Thread", "threads", "lightweight process"),
                    hint = "Topic: $mainTopic ($level)"
                )
            )
        }

        if (lowerTopics.contains("sql") || lowerTopics.contains("dbms") || lowerTopics.contains("database")) {
            pool.add(
                Question(
                    text = "[$mainTopic • $level]\nWhat does the 'A' in ACID database properties stand for?",
                    answer = "Atomicity",
                    acceptableAnswers = listOf("Atomicity", "atomic", "atomicity property"),
                    hint = "Topic: $mainTopic ($level)"
                )
            )
            pool.add(
                Question(
                    text = "[$mainTopic • $level]\nWhich SQL command removes a table and its structure from a database?",
                    answer = "DROP",
                    acceptableAnswers = listOf("DROP", "drop table", "drop command"),
                    hint = "Topic: $mainTopic ($level)"
                )
            )
        }

        if (lowerTopics.contains("med") || lowerTopics.contains("anat") || lowerTopics.contains("health") || lowerTopics.contains("doctor")) {
            pool.add(
                Question(
                    text = "[$mainTopic • $level]\nWhich heart valve separates the left atrium and left ventricle?",
                    answer = "Mitral",
                    acceptableAnswers = listOf("Mitral", "mitral valve", "bicuspid", "bicuspid valve"),
                    hint = "Topic: $mainTopic ($level)"
                )
            )
            pool.add(
                Question(
                    text = "[$mainTopic • $level]\nWhat is the primary mechanism of action of Penicillin?",
                    answer = "Cell wall synthesis inhibition",
                    acceptableAnswers = listOf("Cell wall synthesis inhibition", "cell wall", "inhibits cell wall", "cell wall inhibition"),
                    hint = "Topic: $mainTopic ($level)"
                )
            )
        }

        if (lowerTopics.contains("law") || lowerTopics.contains("legal") || lowerTopics.contains("court")) {
            pool.add(
                Question(
                    text = "[$mainTopic • $level]\nWhich standard of review applies to laws classifying by race?",
                    answer = "Strict Scrutiny",
                    acceptableAnswers = listOf("Strict Scrutiny", "strict scrutiny standard", "scrutiny"),
                    hint = "Topic: $mainTopic ($level)"
                )
            )
        }

        // 2. Add Dynamic Study Reflection Questions personalized with User Name & Topics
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
                text = "Will this session help your study goal in $mainTopic today?",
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
                hint = "Mental Focus Challenge"
            )
        )
        pool.add(
            Question(
                text = "[$mainTopic • $level]\nWhat comes next in this sequence: 2, 4, 8, 16, ___?",
                answer = "32",
                acceptableAnswers = listOf("32", "thirty two", "thirty-two"),
                type = QuestionType.LOGIC,
                hint = "Mental Agility"
            )
        )

        // Ensure pool size is max 20 questions
        return pool.take(20)
    }
}
