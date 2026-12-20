package com.example.whyopen.storage

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

data class LearningRecord(
    val id: Long = 0,
    val questionText: String,
    val expectedAnswer: String,
    val userAnswer: String,
    val isCorrect: Boolean,
    val topic: String,
    val difficulty: String,
    val timestamp: Long = System.currentTimeMillis()
)

data class TopicPerformance(
    val topic: String,
    val correctCount: Int,
    val incorrectCount: Int,
    val accuracyPercentage: Float
)

class LearningDatabase(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "whyopen_learning_db.db"
        private const val DATABASE_VERSION = 1

        private const val TABLE_HISTORY = "learning_history"
        private const val TABLE_TOPICS = "topic_performance"
        private const val TABLE_CACHE = "ai_question_cache"
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE $TABLE_HISTORY (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                question_text TEXT NOT NULL,
                expected_answer TEXT NOT NULL,
                user_answer TEXT NOT NULL,
                is_correct INTEGER NOT NULL,
                topic TEXT NOT NULL,
                difficulty TEXT NOT NULL,
                timestamp INTEGER NOT NULL
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE $TABLE_TOPICS (
                topic TEXT PRIMARY KEY,
                correct_count INTEGER NOT NULL DEFAULT 0,
                incorrect_count INTEGER NOT NULL DEFAULT 0,
                accuracy_percentage REAL NOT NULL DEFAULT 0.0
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE $TABLE_CACHE (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                topic TEXT NOT NULL,
                difficulty TEXT NOT NULL,
                question_text TEXT NOT NULL,
                expected_answer TEXT NOT NULL,
                acceptable_answers_json TEXT NOT NULL,
                hint TEXT NOT NULL,
                is_used INTEGER NOT NULL DEFAULT 0
            )
            """.trimIndent()
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_HISTORY")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_TOPICS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_CACHE")
        onCreate(db)
    }

    fun recordQuestionAttempt(record: LearningRecord) {
        val db = writableDatabase
        val values = ContentValues().apply {
            put("question_text", record.questionText)
            put("expected_answer", record.expectedAnswer)
            put("user_answer", record.userAnswer)
            put("is_correct", if (record.isCorrect) 1 else 0)
            put("topic", record.topic)
            put("difficulty", record.difficulty)
            put("timestamp", record.timestamp)
        }
        db.insert(TABLE_HISTORY, null, values)

        // Update topic performance metrics
        updateTopicPerformance(record.topic, record.isCorrect)
    }

    private fun updateTopicPerformance(topic: String, isCorrect: Boolean) {
        val db = writableDatabase
        val cursor = db.query(TABLE_TOPICS, null, "topic = ?", arrayOf(topic), null, null, null)

        var correct = if (isCorrect) 1 else 0
        var incorrect = if (isCorrect) 0 else 1

        if (cursor.moveToFirst()) {
            correct += cursor.getInt(cursor.getColumnIndexOrThrow("correct_count"))
            incorrect += cursor.getInt(cursor.getColumnIndexOrThrow("incorrect_count"))
            cursor.close()

            val total = correct + incorrect
            val accuracy = if (total > 0) (correct.toFloat() / total.toFloat()) * 100f else 0f

            val cv = ContentValues().apply {
                put("correct_count", correct)
                put("incorrect_count", incorrect)
                put("accuracy_percentage", accuracy)
            }
            db.update(TABLE_TOPICS, cv, "topic = ?", arrayOf(topic))
        } else {
            cursor.close()
            val total = correct + incorrect
            val accuracy = if (total > 0) (correct.toFloat() / total.toFloat()) * 100f else 0f

            val cv = ContentValues().apply {
                put("topic", topic)
                put("correct_count", correct)
                put("incorrect_count", incorrect)
                put("accuracy_percentage", accuracy)
            }
            db.insert(TABLE_TOPICS, null, cv)
        }
    }

    fun getWeakestTopics(): List<String> {
        val list = mutableListOf<String>()
        val db = readableDatabase
        val cursor = db.query(TABLE_TOPICS, arrayOf("topic"), null, null, null, null, "accuracy_percentage ASC", "3")
        while (cursor.moveToNext()) {
            list.add(cursor.getString(cursor.getColumnIndexOrThrow("topic")))
        }
        cursor.close()
        return list
    }

    fun getPreviouslyAskedQuestions(): List<String> {
        val list = mutableListOf<String>()
        val db = readableDatabase
        val cursor = db.query(TABLE_HISTORY, arrayOf("question_text"), null, null, null, null, "id DESC", "50")
        while (cursor.moveToNext()) {
            list.add(cursor.getString(cursor.getColumnIndexOrThrow("question_text")))
        }
        cursor.close()
        return list
    }

    fun getTotalQuestionsAnswered(): Int {
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT COUNT(*) FROM $TABLE_HISTORY", null)
        var count = 0
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0)
        }
        cursor.close()
        return count
    }

    fun getOverallAccuracy(): Int {
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT SUM(is_correct), COUNT(*) FROM $TABLE_HISTORY", null)
        var accuracy = 0
        if (cursor.moveToFirst()) {
            val correct = cursor.getInt(0)
            val total = cursor.getInt(1)
            if (total > 0) {
                accuracy = ((correct.toFloat() / total.toFloat()) * 100).toInt()
            }
        }
        cursor.close()
        return accuracy
    }
}
