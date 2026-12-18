package com.example.whyopen.storage

class WhyOpenRepository(private val settingsManager: SettingsManager) {

    fun getUserName(): String = settingsManager.getUserName()
    fun setUserName(name: String) = settingsManager.setUserName(name)

    fun getUserProfession(): String = settingsManager.getUserProfession()
    fun setUserProfession(profession: String) = settingsManager.setUserProfession(profession)

    fun getUserTopics(): String = settingsManager.getUserTopics()
    fun setUserTopics(topics: String) = settingsManager.setUserTopics(topics)

    fun getDifficultyLevel(): String = settingsManager.getDifficultyLevel()
    fun setDifficultyLevel(level: String) = settingsManager.setDifficultyLevel(level)

    fun isOnboardingCompleted(): Boolean = settingsManager.isOnboardingCompleted()
    fun setOnboardingCompleted(completed: Boolean) = settingsManager.setOnboardingCompleted(completed)

    fun getBlockedApps(): Set<String> = settingsManager.getBlockedApps()
    fun setAppBlocked(packageName: String, blocked: Boolean) = settingsManager.setAppBlocked(packageName, blocked)

    fun getBlockedAttemptsToday(): Int = settingsManager.getBlockedAttemptsToday()
    fun getFocusStreak(): Int = settingsManager.getFocusStreak()
    fun getTotalSavedTime(): Int = settingsManager.getTotalSavedTime()
    fun getDailyFocusScore(): Int = settingsManager.getDailyFocusScore()

    fun getMostDistractingApps(): List<Pair<String, Int>> = settingsManager.getMostDistractingApps()
    fun getWeeklyActivity(): List<DayStats> = settingsManager.getWeeklyActivity()
}
