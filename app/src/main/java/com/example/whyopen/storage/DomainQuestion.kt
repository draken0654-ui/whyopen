package com.example.whyopen.storage

enum class Profession(val displayName: String) {
    COMPUTER_SCIENCE("Computer Science"),
    MEDICINE("Medicine & Healthcare"),
    LAW("Law & Legal Studies"),
    FINANCE("Finance & Business"),
    GENERAL("General Knowledge & Logic")
}

enum class SubTopic(val displayName: String) {
    // Computer Science
    DSA("Data Structures & Algorithms"),
    OS("Operating Systems"),
    DBMS("Database Management (SQL)"),
    NETWORKS("Computer Networks"),
    OOP("Object-Oriented Programming"),

    // Medicine
    ANATOMY("Anatomy"),
    PHARMACOLOGY("Pharmacology"),
    PHYSIOLOGY("Physiology"),

    // Law
    CONSTITUTIONAL("Constitutional Law"),
    CONTRACTS("Contract Law"),
    TORTS("Tort Law"),

    // Finance
    CORPORATE_FINANCE("Corporate Finance"),
    ACCOUNTING("Financial Accounting"),

    // General
    GENERAL_KNOWLEDGE("General & Reflective")
}

enum class Difficulty(val displayName: String) {
    EASY("Beginner / Freshers"),
    MEDIUM("Intermediate / Core"),
    HARD("Advanced / Interview Prep")
}

data class DomainQuestion(
    val id: String,
    val profession: Profession,
    val subTopic: SubTopic,
    val difficulty: Difficulty,
    val text: String,
    val correctAnswer: String,
    val options: List<String>? = null
)
