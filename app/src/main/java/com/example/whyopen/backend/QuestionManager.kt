package com.example.whyopen.backend

import com.example.whyopen.storage.Difficulty
import com.example.whyopen.storage.DomainQuestion
import com.example.whyopen.storage.Profession
import com.example.whyopen.storage.SettingsManager
import com.example.whyopen.storage.SubTopic
import kotlin.random.Random

enum class QuestionType { REFLECTIVE, KNOWLEDGE, LOGIC, MATH }

data class Question(
    val text: String,
    val answer: String? = null,
    val type: QuestionType,
    val hint: String? = null
)

class QuestionManager {

    private val domainQuestions = listOf(
        // --- COMPUTER SCIENCE: DSA ---
        DomainQuestion("cs_dsa_1", Profession.COMPUTER_SCIENCE, SubTopic.DSA, Difficulty.MEDIUM, "What is the worst-case time complexity of QuickSort?", "O(n^2)"),
        DomainQuestion("cs_dsa_2", Profession.COMPUTER_SCIENCE, SubTopic.DSA, Difficulty.EASY, "Which data structure uses LIFO (Last In First Out)?", "Stack"),
        DomainQuestion("cs_dsa_3", Profession.COMPUTER_SCIENCE, SubTopic.DSA, Difficulty.EASY, "Which data structure uses FIFO (First In First Out)?", "Queue"),
        DomainQuestion("cs_dsa_4", Profession.COMPUTER_SCIENCE, SubTopic.DSA, Difficulty.MEDIUM, "What is the average time complexity of searching in a Hash Table?", "O(1)"),
        DomainQuestion("cs_dsa_5", Profession.COMPUTER_SCIENCE, SubTopic.DSA, Difficulty.HARD, "Which algorithm is used to find the shortest path in a weighted graph?", "Dijkstra"),

        // --- COMPUTER SCIENCE: OS ---
        DomainQuestion("cs_os_1", Profession.COMPUTER_SCIENCE, SubTopic.OS, Difficulty.MEDIUM, "Which condition is NOT required for a deadlock to occur?", "Preemption"),
        DomainQuestion("cs_os_2", Profession.COMPUTER_SCIENCE, SubTopic.OS, Difficulty.EASY, "What is the smallest unit of execution in an operating system?", "Thread"),
        DomainQuestion("cs_os_3", Profession.COMPUTER_SCIENCE, SubTopic.OS, Difficulty.MEDIUM, "Which page replacement algorithm suffers from Belady's Anomaly?", "FIFO"),

        // --- COMPUTER SCIENCE: DBMS ---
        DomainQuestion("cs_db_1", Profession.COMPUTER_SCIENCE, SubTopic.DBMS, Difficulty.EASY, "What does the 'A' in ACID properties stand for?", "Atomicity"),
        DomainQuestion("cs_db_2", Profession.COMPUTER_SCIENCE, SubTopic.DBMS, Difficulty.MEDIUM, "Which SQL command is used to remove a table and its structure?", "DROP"),
        DomainQuestion("cs_db_3", Profession.COMPUTER_SCIENCE, SubTopic.DBMS, Difficulty.MEDIUM, "Which normal form eliminates partial dependency?", "2NF"),

        // --- MEDICINE ---
        DomainQuestion("med_ana_1", Profession.MEDICINE, SubTopic.ANATOMY, Difficulty.MEDIUM, "Which valve connects the left atrium and left ventricle?", "Mitral"),
        DomainQuestion("med_pha_1", Profession.MEDICINE, SubTopic.PHARMACOLOGY, Difficulty.MEDIUM, "What is the primary mechanism of action of Penicillin?", "Cell wall synthesis inhibition"),
        DomainQuestion("med_phy_1", Profession.MEDICINE, SubTopic.PHYSIOLOGY, Difficulty.EASY, "What is the normal physiological pH range of arterial blood?", "7.35-7.45"),

        // --- LAW ---
        DomainQuestion("law_con_1", Profession.LAW, SubTopic.CONSTITUTIONAL, Difficulty.MEDIUM, "Which standard of review applies to laws classifying by race?", "Strict Scrutiny"),
        DomainQuestion("law_cnt_1", Profession.LAW, SubTopic.CONTRACTS, Difficulty.MEDIUM, "What legal doctrine prevents revoking a relied-upon promise?", "Promissory Estoppel"),

        // --- FINANCE ---
        DomainQuestion("fin_cor_1", Profession.FINANCE, SubTopic.CORPORATE_FINANCE, Difficulty.MEDIUM, "What formula represents the Capital Asset Pricing Model?", "CAPM"),
        DomainQuestion("fin_acc_1", Profession.FINANCE, SubTopic.ACCOUNTING, Difficulty.EASY, "On a Balance Sheet, Assets minus Liabilities equals what?", "Equity")
    )

    fun isAnswerCorrect(userAnswer: String, expectedAnswer: String?): Boolean {
        if (expectedAnswer == null) return true
        val u = userAnswer.trim().lowercase().replace(" ", "")
        val e = expectedAnswer.trim().lowercase().replace(" ", "")

        if (u == e) return true

        // Strip caret '^' for notation flexibility (e.g. O(n2) vs O(n^2))
        val uNoCaret = u.replace("^", "")
        val eNoCaret = e.replace("^", "")
        if (uNoCaret == eNoCaret) return true

        // Allow shorthand variations without "O()" wrapper (e.g. "n2" or "n^2" for "O(n^2)")
        val eInner = eNoCaret.removePrefix("o(").removeSuffix(")")
        if (uNoCaret == eInner) return true

        return false
    }

    fun getCustomSubjectQuestion(
        settingsManager: SettingsManager,
        customSubject: String
    ): Question {
        val subjectTag = if (customSubject.isBlank()) "Study Subject" else customSubject.trim()
        
        // Match built-in question pool if subject contains keywords
        val lower = subjectTag.lowercase()
        val matchedPool = when {
            lower.contains("algo") || lower.contains("data") || lower.contains("dsa") || lower.contains("cs") || lower.contains("code") || lower.contains("comp") -> {
                domainQuestions.filter { it.profession == Profession.COMPUTER_SCIENCE }
            }
            lower.contains("med") || lower.contains("doctor") || lower.contains("anat") || lower.contains("health") -> {
                domainQuestions.filter { it.profession == Profession.MEDICINE }
            }
            lower.contains("law") || lower.contains("legal") || lower.contains("court") -> {
                domainQuestions.filter { it.profession == Profession.LAW }
            }
            lower.contains("fin") || lower.contains("money") || lower.contains("bank") || lower.contains("acc") -> {
                domainQuestions.filter { it.profession == Profession.FINANCE }
            }
            else -> emptyList()
        }

        if (matchedPool.isNotEmpty()) {
            val index = settingsManager.getNextQuestionIndex(subjectTag, matchedPool.size)
            val selected = matchedPool[index % matchedPool.size]
            return Question(
                text = "[$subjectTag]\n${selected.text}",
                answer = selected.correctAnswer,
                type = QuestionType.KNOWLEDGE,
                hint = "Subject Revision ($subjectTag)"
            )
        }

        // Default dynamic reflection & knowledge tagged with custom subject
        val baseQuestion = getRandomQuestion()
        return Question(
            text = "[$subjectTag]\n${baseQuestion.text}",
            answer = baseQuestion.answer,
            type = baseQuestion.type,
            hint = "Focus Challenge ($subjectTag)"
        )
    }

    fun getDomainQuestion(
        settingsManager: SettingsManager,
        profession: Profession = Profession.COMPUTER_SCIENCE,
        subTopic: SubTopic = SubTopic.DSA,
        difficulty: Difficulty = Difficulty.MEDIUM
    ): Question {
        // Filter question pool matching user criteria
        val pool = domainQuestions.filter {
            it.profession == profession && (it.subTopic == subTopic || it.profession != Profession.COMPUTER_SCIENCE)
        }

        if (pool.isNotEmpty()) {
            val key = "${profession.name}_${subTopic.name}"
            val index = settingsManager.getNextQuestionIndex(key, pool.size)
            val selected = pool[index % pool.size]
            return Question(
                text = "[${selected.subTopic.displayName}]\n${selected.text}",
                answer = selected.correctAnswer,
                type = QuestionType.KNOWLEDGE,
                hint = "Domain Question (${selected.difficulty.displayName})"
            )
        }

        // Fallback to general question if pool is empty
        return getRandomQuestion()
    }

    fun getRandomQuestion(): Question {
        val rand = Random.nextInt(100)
        return try {
            when {
                rand < 40 -> getReflectiveQuestion()
                rand < 75 -> getKnowledgeQuestion()
                rand < 90 -> getLogicQuestion()
                else -> getMathQuestion()
            }
        } catch (e: Exception) {
            Question("Why are you opening this app?", type = QuestionType.REFLECTIVE)
        }
    }

    private fun getReflectiveQuestion(): Question {
        val q = listOf(
            "Why are you opening this app right now?",
            "Will this help your goals today?",
            "What do you plan to achieve here?",
            "How will you feel after spending 30 minutes on this?",
            "Is there something more important you should be doing?",
            "Are you seeking a distraction from a difficult task?"
        )
        return Question(q.random(), type = QuestionType.REFLECTIVE)
    }

    private fun getKnowledgeQuestion(): Question {
        val q = mapOf(
            "Which country has the largest population?" to "India",
            "What is the capital of Australia?" to "Canberra",
            "Which planet has the most moons?" to "Saturn",
            "Who wrote 'Romeo and Juliet'?" to "Shakespeare",
            "What is the chemical symbol for Gold?" to "Au",
            "In which year did World War II end?" to "1945"
        )
        val entry = q.entries.random()
        return Question(entry.key, entry.value, QuestionType.KNOWLEDGE)
    }

    private fun getLogicQuestion(): Question {
        val rand = Random.nextInt(2)
        return if (rand == 0) {
            val words = mapOf("TIVYPRODUCTI" to "PRODUCTIVITY", "CUSFO" to "FOCUS", "CIPLINEDI" to "DISCIPLINE")
            val entry = words.entries.random()
            Question("Unscramble this word: ${entry.key}", entry.value, QuestionType.LOGIC)
        } else {
            val series = listOf("2, 4, 8, 16", "1, 3, 9, 27", "5, 10, 20, 40")
            val answers = listOf("32", "81", "80")
            val idx = Random.nextInt(series.size)
            Question("What comes next: ${series[idx]}?", answers[idx], QuestionType.LOGIC)
        }
    }

    private fun getMathQuestion(): Question {
        val a = Random.nextInt(12, 20)
        val b = Random.nextInt(7, 13)
        return Question("What is $a × $b?", (a * b).toString(), QuestionType.MATH)
    }
}
