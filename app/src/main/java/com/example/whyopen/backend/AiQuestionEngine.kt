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
import java.net.ConnectException
import java.net.HttpURLConnection
import java.net.MalformedURLException
import java.net.SocketTimeoutException
import java.net.URL
import java.net.UnknownHostException

data class ApiStatus(
    val aiService: String,
    val questionGeneration: String,
    val answerVerification: String,
    val failureReason: String? = null,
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

    fun getBackendBaseUrl(settingsManager: SettingsManager): String {
        // In Production Mode (Release builds), always use the permanent production HTTPS endpoint.
        // End users must NEVER manually configure server URLs or IP addresses.
        if (!com.example.whyopen.BuildConfig.IS_DEVELOPMENT_BUILD) {
            return com.example.whyopen.BuildConfig.DEFAULT_BACKEND_URL.removeSuffix("/")
        }
        // In Development Mode (Debug builds), check for developer-configured LAN IP, else default to emulator URL.
        val customUrl = settingsManager.getBackendUrl().trim()
        return if (customUrl.isNotBlank()) customUrl.removeSuffix("/") else com.example.whyopen.BuildConfig.DEFAULT_BACKEND_URL.removeSuffix("/")
    }

    fun isValidBackendUrl(urlStr: String): Boolean {
        val trimmed = urlStr.trim()
        if (!trimmed.startsWith("http://") && !trimmed.startsWith("https://")) return false
        return try {
            val url = URL(trimmed)
            url.host.isNotBlank()
        } catch (_: Exception) {
            false
        }
    }

    /** Checks backend AI service status with comprehensive error diagnostics. */
    suspend fun checkStatus(context: Context, settingsManager: SettingsManager): ApiStatus =
        withContext(Dispatchers.IO) {
            val baseUrl = getBackendBaseUrl(settingsManager)
            val url = try {
                URL("$baseUrl/api/status")
            } catch (_: MalformedURLException) {
                return@withContext ApiStatus(
                    aiService = "Disconnected",
                    questionGeneration = "Unavailable",
                    answerVerification = "Unavailable",
                    failureReason = "Invalid backend URL format: '$baseUrl'. Must start with http:// or https://"
                )
            }

            var connection: HttpURLConnection? = null
            try {
                connection = (url.openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = CONNECT_TIMEOUT_MS
                    readTimeout = READ_TIMEOUT_MS
                    setRequestProperty("Accept", "application/json")
                    setRequestProperty("X-App-Token", APP_AUTH_TOKEN)
                }

                val status = connection.responseCode
                val stream: InputStream? = if (status in 200..299) connection.inputStream else connection.errorStream
                val responseText = stream?.bufferedReader()?.use { it.readText() }.orEmpty()

                if (status in 200..299) {
                    val json = JSONObject(responseText)
                    val aiService = json.optString("aiService", "Disconnected")
                    val questionGen = json.optString("questionGeneration", "Unavailable")
                    val answerVerif = json.optString("answerVerification", "Unavailable")
                    val failureReason = json.optString("failureReason", "").takeIf(String::isNotBlank)

                    ApiStatus(
                        aiService = aiService,
                        questionGeneration = questionGen,
                        answerVerification = answerVerif,
                        failureReason = failureReason
                    )
                } else {
                    val serverError = try {
                        JSONObject(responseText).optString("error")
                    } catch (_: Exception) { null }

                    val reason = serverError ?: when (status) {
                        401, 403 -> "Backend authentication failed (HTTP $status). Check X-App-Token header."
                        404 -> "Backend endpoint not found (HTTP 404)."
                        429 -> "Backend rate limit exceeded (HTTP 429)."
                        in 500..599 -> "Backend server error (HTTP $status)."
                        else -> "Backend HTTP request failed with status code $status."
                    }

                    ApiStatus(
                        aiService = "Disconnected",
                        questionGeneration = "Unavailable",
                        answerVerification = "Unavailable",
                        failureReason = reason
                    )
                }
            } catch (e: ConnectException) {
                Log.e(TAG, "Connection refused", e)
                ApiStatus(
                    aiService = "Disconnected",
                    questionGeneration = "Unavailable",
                    answerVerification = "Unavailable",
                    failureReason = "Backend connection refused at '$baseUrl'. Ensure Python server app.py is running on target computer."
                )
            } catch (e: UnknownHostException) {
                Log.e(TAG, "Unknown host", e)
                ApiStatus(
                    aiService = "Disconnected",
                    questionGeneration = "Unavailable",
                    answerVerification = "Unavailable",
                    failureReason = "Backend server unreachable. Unknown host or unresolvable IP address: '${url.host}'."
                )
            } catch (e: SocketTimeoutException) {
                Log.e(TAG, "Connection timed out", e)
                ApiStatus(
                    aiService = "Disconnected",
                    questionGeneration = "Unavailable",
                    answerVerification = "Unavailable",
                    failureReason = "Connection timed out while reaching '$baseUrl'. Verify IP address and Wi-Fi connection."
                )
            } catch (e: Exception) {
                Log.e(TAG, "Failed to check backend status", e)
                ApiStatus(
                    aiService = "Disconnected",
                    questionGeneration = "Unavailable",
                    answerVerification = "Unavailable",
                    failureReason = e.message ?: "Failed to connect to backend server at '$baseUrl'."
                )
            } finally {
                connection?.disconnect()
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
            throw BackendException(status.failureReason ?: "Could not connect to AI Backend Service.")
        }
    }

    private fun postJson(urlString: String, body: JSONObject): JSONObject {
        val url = try {
            URL(urlString)
        } catch (e: MalformedURLException) {
            throw BackendException("Invalid backend URL format: '$urlString'")
        }

        var connection: HttpURLConnection? = null
        try {
            connection = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = CONNECT_TIMEOUT_MS
                readTimeout = READ_TIMEOUT_MS
                doOutput = true
                setRequestProperty("Content-Type", "application/json; charset=utf-8")
                setRequestProperty("Accept", "application/json")
                setRequestProperty("X-App-Token", APP_AUTH_TOKEN)
            }

            connection.outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }
            val status = connection.responseCode
            val stream: InputStream? = if (status in 200..299) connection.inputStream else connection.errorStream
            val responseText = stream?.bufferedReader()?.use { it.readText() }.orEmpty()

            if (status !in 200..299) {
                val serverErrorMessage = try {
                    JSONObject(responseText).optString("error")
                } catch (_: Exception) { null }

                val message = serverErrorMessage ?: when (status) {
                    401, 403 -> "Backend authentication failed (HTTP $status). Check client X-App-Token configuration."
                    404 -> "Backend endpoint not found (HTTP 404)."
                    429 -> "Rate limit exceeded (HTTP 429). Please wait before trying again."
                    in 500..599 -> "Backend service error (HTTP $status)."
                    else -> "Backend request failed with HTTP status code $status."
                }
                throw BackendException(message)
            }
            return try {
                JSONObject(responseText)
            } catch (e: Exception) {
                throw BackendException("Backend returned invalid response format.", e)
            }
        } catch (e: ConnectException) {
            throw BackendException("Backend connection refused at '$urlString'. Ensure Python app.py server is running.", e)
        } catch (e: UnknownHostException) {
            throw BackendException("Backend server unreachable. Unknown host or IP address.", e)
        } catch (e: SocketTimeoutException) {
            throw BackendException("Connection timed out reaching backend server.", e)
        } catch (e: BackendException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Backend network request failed", e)
            throw BackendException("Could not reach AI backend service: ${e.message}", e)
        } finally {
            connection?.disconnect()
        }
    }
}
