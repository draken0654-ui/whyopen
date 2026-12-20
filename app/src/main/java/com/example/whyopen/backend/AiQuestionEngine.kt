package com.example.whyopen.backend

import android.content.Context
import android.util.Log
import com.example.whyopen.storage.LearningDatabase
import com.example.whyopen.storage.SettingsManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.InputStream
import java.net.HttpURLConnection
import java.net.URL

data class ApiStatus(
    val aiService: String,
    val questionGeneration: String,
    val answerVerification: String,
)

/**
 * AI Question Engine communicating with the developer's backend server.
 * Network requests run on Dispatchers.IO.
 */
object AiQuestionEngine {
    private const val TAG = "WhyOpen_Backend"
    private const val DEFAULT_BACKEND_URL = "http://10.0.2.2:8080"
    private const val APP_AUTH_TOKEN = "whyopen_secure_app_token_2026"
    private const val CONNECT_TIMEOUT_MS = 10_000
    private const val READ_TIMEOUT_MS = 25_000

    const val NO_TOPIC_WARNING = "No learning topics found. Add subjects or topics in Settings."

    class BackendException(message: String, cause: Throwable? = null) : Exception(message, cause)
    typealias GeminiException = BackendException

    private fun getBackendBaseUrl(settingsManager: SettingsManager): String {
        val customUrl = settingsManager.getBackendUrl().trim()
        return if (customUrl.isNotBlank()) customUrl.removeSuffix("/") else DEFAULT_BACKEND_URL
    }

    /** Checks backend AI service status. */
    suspend fun checkStatus(context: Context, settingsManager: SettingsManager): ApiStatus =
        withContext(Dispatchers.IO) {
            val baseUrl = getBackendBaseUrl(settingsManager)
            val url = URL("$baseUrl/api/status")
            val connection = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = CONNECT_TIMEOUT_MS
                readTimeout = READ_TIMEOUT_MS
                setRequestProperty("Accept", "application/json")
                setRequestProperty("X-App-Token", APP_AUTH_TOKEN)
            }

            try {
                val status = connection.responseCode
                val stream: InputStream? = if (status in 200..299) connection.inputStream else connection.errorStream
                val responseText = stream?.bufferedReader()?.use { it.readText() }.orEmpty()
                if (status in 200..299) {
                    val json = JSONObject(responseText)
                    ApiStatus(
                        aiService = json.optString("aiService", "Connected"),
                        questionGeneration = json.optString("questionGeneration", "Available"),
                        answerVerification = json.optString("answerVerification", "Available")
                    )
                } else {
                    ApiStatus(
                        aiService = "Disconnected",
                        questionGeneration = "Unavailable",
                        answerVerification = "Unavailable"
                    )
                }
            } catch (e: Exception) {
                Log.e(TAG, "Failed to check backend status", e)
                ApiStatus(
                    aiService = "Disconnected",
                    questionGeneration = "Unavailable",
                    answerVerification = "Unavailable"
                )
            } finally {
                connection.disconnect()
            }
        }

    /** Generates exactly one fresh question via backend AI service. */
    suspend fun generateQuestion(context: Context, settingsManager: SettingsManager): Question =
        withContext(Dispatchers.IO) {
            val topics = settingsManager.getUserTopics()
                .split(',', '\n', ';')
                .map { it.trim() }
                .filter { it.isNotBlank() }
                .distinct()
            if (topics.isEmpty()) throw BackendException(NO_TOPIC_WARNING)

            val difficulty = settingsManager.getDifficultyLevel().ifBlank { "Intermediate" }
            val profession = settingsManager.getUserProfession().trim()
            val db = LearningDatabase(context.applicationContext)
            val previous = db.getPreviouslyAskedQuestions().take(30)
            val weakSelectedTopics = db.getWeakestTopics().filter { weak ->
                topics.any { it.equals(weak, ignoreCase = true) }
            }

            val requestBody = JSONObject().apply {
                put("topics", JSONArray(topics))
                put("difficulty", difficulty)
                put("profession", profession)
                put("previousQuestions", JSONArray(previous))
                put("weakTopics", JSONArray(weakSelectedTopics))
            }

            val baseUrl = getBackendBaseUrl(settingsManager)
            val response = postJson("$baseUrl/api/generate-question", requestBody)

            val questionText = response.optString("question", "").trim()
            val answer = response.optString("answer", "").trim()
            if (questionText.isBlank() || answer.isBlank()) {
                throw BackendException("Backend returned an incomplete question. Please retry.")
            }

            val acceptable = response.optJSONArray("acceptableAnswers")?.let { array ->
                (0 until array.length()).mapNotNull { array.optString(it).trim().takeIf(String::isNotBlank) }
            }.orEmpty()

            Log.d(TAG, "Question generated successfully via backend for topics '${topics.joinToString()}'")
            Question(
                text = questionText,
                answer = answer,
                acceptableAnswers = (acceptable + answer).distinct(),
                type = QuestionType.KNOWLEDGE,
                hint = response.optString("hint", "").trim().ifBlank { null }
            )
        }

    /** Submits user answer to backend for factual verification. */
    suspend fun verifyAnswer(
        settingsManager: SettingsManager,
        question: Question,
        submittedAnswer: String
    ): Boolean = withContext(Dispatchers.IO) {
        if (submittedAnswer.isBlank()) return@withContext false

        val questionJson = JSONObject().apply {
            put("text", question.text)
            put("answer", question.answer.orEmpty())
            put("acceptableAnswers", JSONArray(question.acceptableAnswers))
        }

        val requestBody = JSONObject().apply {
            put("question", questionJson)
            put("userAnswer", submittedAnswer)
        }

        val baseUrl = getBackendBaseUrl(settingsManager)
        val response = postJson("$baseUrl/api/verify-answer", requestBody)
        response.optBoolean("isCorrect", false)
    }

    /** Performs connection test to the backend server. */
    suspend fun testConnection(settingsManager: SettingsManager): String = withContext(Dispatchers.IO) {
        val status = checkStatus(settingsManager.context, settingsManager)
        if (status.aiService == "Connected") {
            "Backend connection successful. AI Service is connected."
        } else {
            throw BackendException("Could not connect to AI Backend Service. Check server connection.")
        }
    }

    private fun postJson(urlString: String, body: JSONObject): JSONObject {
        val url = URL(urlString)
        val connection = (url.openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            connectTimeout = CONNECT_TIMEOUT_MS
            readTimeout = READ_TIMEOUT_MS
            doOutput = true
            setRequestProperty("Content-Type", "application/json; charset=utf-8")
            setRequestProperty("Accept", "application/json")
            setRequestProperty("X-App-Token", APP_AUTH_TOKEN)
        }

        try {
            connection.outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }
            val status = connection.responseCode
            val stream: InputStream? = if (status in 200..299) connection.inputStream else connection.errorStream
            val responseText = stream?.bufferedReader()?.use { it.readText() }.orEmpty()

            if (status !in 200..299) {
                val serverErrorMessage = try {
                    JSONObject(responseText).optString("error")
                } catch (_: Exception) { null }

                val message = serverErrorMessage ?: when (status) {
                    401 -> "Backend authentication failed (401)."
                    429 -> "Rate limit exceeded (429). Please wait before trying again."
                    in 500..599 -> "Backend service error ($status)."
                    else -> "Backend request failed ($status)."
                }
                throw BackendException(message)
            }
            return try {
                JSONObject(responseText)
            } catch (e: Exception) {
                throw BackendException("Backend returned invalid response format.", e)
            }
        } catch (e: BackendException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Backend network request failed", e)
            throw BackendException("Could not reach AI backend service. Ensure server is running and reachable.", e)
        } finally {
            connection.disconnect()
        }
    }
}
