package com.biosprint.app.data.ai

import com.biosprint.app.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL

/**
 * Secure Online AI Client for BioSprint.
 *
 * Security rule: NEVER store OpenAI/Gemini API keys inside the Android app or APK.
 * Calls your own backend proxy URL configured via BuildConfig.AI_BACKEND_URL
 * (see backend/worker.js + backend/README.md for 2-minute Cloudflare Worker setup).
 *
 * When AI_BACKEND_URL is blank or unreachable, returns null so the UI honestly
 * falls back to OFFLINE VERIFIED NOTES instead of faking a live AI answer.
 */
object OnlineAiClient {

    val isConfigured: Boolean
        get() = BuildConfig.AI_BACKEND_URL.startsWith("https://") ||
            BuildConfig.AI_BACKEND_URL.startsWith("http://")

    suspend fun askOnlineTutor(
        query: String,
        subject: String,
        board: String,
        language: String,
        responseMode: String,
        retrievedContext: String,
        history: List<Pair<String, String>> = emptyList()
    ): Result<AiTutorReply> = withContext(Dispatchers.IO) {
        if (!isConfigured) {
            return@withContext Result.failure(IllegalStateException("Online AI backend URL is not configured."))
        }

        var conn: HttpURLConnection? = null
        try {
            val base = BuildConfig.AI_BACKEND_URL.trimEnd('/')
            val endpoint = URL("$base/api/tutor")
            conn = (endpoint.openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 15_000
                readTimeout = 30_000
                doOutput = true
                setRequestProperty("Content-Type", "application/json; charset=UTF-8")
                setRequestProperty("Accept", "application/json")
            }

            val historyArr = JSONArray()
            history.takeLast(6).forEach { (q, a) ->
                historyArr.put(JSONObject().put("role", "user").put("content", q))
                historyArr.put(JSONObject().put("role", "assistant").put("content", a))
            }

            val payload = JSONObject()
                .put("query", query)
                .put("subject", subject)
                .put("board", board)
                .put("language", language)
                .put("responseMode", responseMode)
                .put("retrievedContext", retrievedContext)
                .put("history", historyArr)

            conn.outputStream.use { os ->
                os.write(payload.toString().toByteArray(Charsets.UTF_8))
                os.flush()
            }

            val code = conn.responseCode
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            val bodyText = stream?.use { s ->
                BufferedReader(InputStreamReader(s, Charsets.UTF_8)).readText()
            }.orEmpty()

            if (code !in 200..299) {
                return@withContext Result.failure(
                    RuntimeException("Backend returned HTTP $code")
                )
            }

            val json = JSONObject(bodyText)
            val answer = json.optString("answer", "").trim()
            if (answer.isEmpty()) {
                return@withContext Result.failure(RuntimeException("Empty answer from backend."))
            }

            val source = json.optString("source", "Live AI Teacher (grounded in NCERT)")
            val model = json.optString("model", "online-ai")

            Result.success(
                AiTutorReply(
                    subject = subject.lowercase().replaceFirstChar { it.uppercase() },
                    title = if (language.equals("Hindi", true)) "ऑनलाइन AI उत्तर" else "Live AI Answer",
                    body = answer,
                    modeLabel = "ONLINE AI",
                    sourceNote = "$source · $model"
                )
            )
        } catch (e: Exception) {
            Result.failure(e)
        } finally {
            conn?.disconnect()
        }
    }
}
