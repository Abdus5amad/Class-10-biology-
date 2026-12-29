package com.biosprint.app.data.ai

import android.util.Log
import com.biosprint.app.BuildConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.SocketTimeoutException
import java.net.URL

/**
 * Secure Online AI Client for SciSprint.
 *
 * - NEVER embeds OpenAI/Gemini API keys inside the Android APK or repo.
 * - Calls your Cloudflare Worker proxy configured via BuildConfig.AI_BACKEND_URL.
 * - Retries transient HTTP 429 / 503 / timeout errors with exponential backoff.
 * - Safe diagnostic logging (HTTP status, latency, error class — NEVER API keys).
 */
object OnlineAiClient {

    private const val TAG = "BioSprintAI"

    // Strict HTTPS-only enforcement for production security.
    val isConfigured: Boolean
        get() = BuildConfig.AI_BACKEND_URL.startsWith("https://")

    data class HealthStatus(
        val reachable: Boolean,
        val provider: String = "",
        val model: String = "",
        val hasKey: Boolean = false,
        val message: String = ""
    )

    suspend fun checkHealth(): HealthStatus = withContext(Dispatchers.IO) {
        if (!isConfigured) {
            return@withContext HealthStatus(false, message = "Backend URL not configured")
        }
        val maxAttempts = 2
        var lastMessage = "Connection error"
        for (attempt in 1..maxAttempts) {
            var conn: HttpURLConnection? = null
            try {
                val base = BuildConfig.AI_BACKEND_URL.trim().trimEnd('/')
                conn = (URL("$base/health").openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = 12_000
                    readTimeout = 12_000
                    setRequestProperty("Accept", "application/json")
                }
                val code = conn.responseCode
                val text = (if (code in 200..299) conn.inputStream else conn.errorStream)
                    ?.use { BufferedReader(InputStreamReader(it, Charsets.UTF_8)).readText() }
                    .orEmpty()
                Log.d(TAG, "GET /health attempt=$attempt -> HTTP $code")
                if (code !in 200..299) {
                    lastMessage = "HTTP $code"
                    if ((code == 429 || code == 502 || code == 503 || code == 504) && attempt < maxAttempts) {
                        delay(800L * attempt)
                        continue
                    }
                    return@withContext HealthStatus(false, message = lastMessage)
                }
                val json = JSONObject(text)
                val hasKey = json.optBoolean("hasKey", false)
                return@withContext HealthStatus(
                    reachable = json.optBoolean("ok", false) && hasKey,
                    provider = json.optString("provider", ""),
                    model = json.optString("model", ""),
                    hasKey = hasKey,
                    message = if (hasKey) "Connected" else "Server key missing"
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: SocketTimeoutException) {
                Log.w(TAG, "GET /health attempt=$attempt timeout")
                lastMessage = "Timeout"
                if (attempt < maxAttempts) {
                    delay(800L * attempt)
                    continue
                }
            } catch (e: Exception) {
                Log.w(TAG, "GET /health attempt=$attempt failed: ${e.javaClass.simpleName}: ${e.message}")
                lastMessage = e.javaClass.simpleName
                break
            } finally {
                conn?.disconnect()
            }
        }
        HealthStatus(false, message = lastMessage)
    }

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

        val maxAttempts = 2
        var lastError: Exception = RuntimeException("Unknown network error")

        for (attempt in 1..maxAttempts) {
            var conn: HttpURLConnection? = null
            val startMs = System.currentTimeMillis()
            try {
                val base = BuildConfig.AI_BACKEND_URL.trimEnd('/')
                val endpoint = URL("$base/api/tutor")
                conn = (endpoint.openConnection() as HttpURLConnection).apply {
                    requestMethod = "POST"
                    connectTimeout = 12_000
                    readTimeout = 28_000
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
                val latencyMs = System.currentTimeMillis() - startMs
                val stream = if (code in 200..299) conn.inputStream else conn.errorStream
                val bodyText = stream?.use { s ->
                    BufferedReader(InputStreamReader(s, Charsets.UTF_8)).readText()
                }.orEmpty()

                Log.d(TAG, "POST /api/tutor attempt=$attempt -> HTTP $code (${latencyMs}ms)")

                if (code !in 200..299) {
                    val serverErr = runCatching { JSONObject(bodyText).optString("error", "") }.getOrDefault("")
                    val humanMsg = when (code) {
                        401, 403 -> "AI authentication error (HTTP $code). Please check server configuration."
                        429 -> "Rate limit reached (HTTP 429). Please wait a few seconds."
                        500, 502 -> "AI backend error (HTTP $code). Please try again."
                        503 -> "AI service is temporarily overloaded (HTTP 503). Please try again shortly."
                        504 -> "AI service timed out (HTTP 504)."
                        else -> serverErr.ifBlank { "Backend returned HTTP $code" }
                    }
                    lastError = RuntimeException(humanMsg)
                    if ((code == 429 || code == 502 || code == 503 || code == 504) && attempt < maxAttempts) {
                        delay(1_200L * attempt)
                        continue
                    }
                    return@withContext Result.failure(lastError)
                }

                val json = JSONObject(bodyText)
                val answer = json.optString("answer", "").trim()
                if (answer.isEmpty()) {
                    return@withContext Result.failure(RuntimeException("Empty answer received from AI backend."))
                }

                val source = json.optString("source", "SciSprint Live AI")
                val model = json.optString("model", "online-ai")

                return@withContext Result.success(
                    AiTutorReply(
                        subject = subject.lowercase().replaceFirstChar { it.uppercase() },
                        title = if (language.equals("Hindi", true)) "ऑनलाइन AI उत्तर" else "Live AI Answer",
                        body = answer,
                        modeLabel = "ONLINE AI TUTOR",
                        sourceNote = "$source · $model"
                    )
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: SocketTimeoutException) {
                Log.w(TAG, "POST /api/tutor attempt=$attempt timeout")
                lastError = RuntimeException("Connection timed out while contacting AI service.")
                if (attempt < maxAttempts) {
                    delay(1_200L * attempt)
                    continue
                }
            } catch (e: Exception) {
                Log.w(TAG, "POST /api/tutor attempt=$attempt failed: ${e.javaClass.simpleName}: ${e.message}")
                lastError = RuntimeException("AI backend unreachable (${e.javaClass.simpleName}).")
                break
            } finally {
                conn?.disconnect()
            }
        }
        Result.failure(lastError)
    }
}
