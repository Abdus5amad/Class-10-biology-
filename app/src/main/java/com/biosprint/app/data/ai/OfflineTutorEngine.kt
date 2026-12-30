package com.biosprint.app.data.ai

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

/**
 * 100% Offline Science Tutor coordinator.
 *
 * - Zero internet dependency (no Gemini API, no Cloudflare Worker, no HttpURLConnection).
 * - Uses verified local Class 10 Biology, Chemistry, and Physics content only.
 * - Supports English and Hindi queries, spell correction, subject/chapter filters,
 *   follow-up context, structured answers, and related-question suggestions.
 */
class OfflineTutorEngine(
    val repository: OfflineKnowledgeRepository
) {
    private val index: TutorSearchIndex by lazy { TutorSearchIndex(repository) }
    private val matcher: TutorQuestionMatcher by lazy { TutorQuestionMatcher(repository, index) }

    fun knowledgeEntryCount(): Int = repository.entries.size

    fun chaptersForSubject(subject: String): List<ChapterOption> =
        repository.chaptersForSubject(subject)

    fun ask(
        query: String,
        preferredSubject: String = "ALL",
        chapterFilter: String? = null,
        responseMode: String = "SIMPLE",
        isHindi: Boolean = false,
        context: TutorConversationContext = TutorConversationContext()
    ): Pair<AiTutorReply, TutorConversationContext> {
        val match = matcher.match(
            query = query,
            subjectFilter = preferredSubject,
            chapterFilter = chapterFilter,
            isHindi = isHindi,
            context = context
        )
        val reply = TutorAnswerFormatter.format(match, responseMode, isHindi)

        val nextContext = match.entry?.let { e ->
            TutorConversationContext(
                lastSubject = e.localizedSubject(isHindi),
                lastTitle = e.localizedTitle(isHindi),
                lastIntro = if (isHindi) e.directAnswerHi else e.directAnswer,
                lastNotes = if (isHindi) e.keyPointsHi else e.keyPoints,
                lastFormulaOrTip = e.formulaOrEquation ?: (if (isHindi) e.examTipHi else e.examTip),
                lastExample = if (isHindi) e.exampleHi else e.example
            )
        } ?: context

        return reply to nextContext
    }

    fun searchSuggestions(
        query: String,
        preferredSubject: String = "ALL",
        chapterFilter: String? = null,
        isHindi: Boolean = false,
        limit: Int = 6
    ): List<Pair<String, String>> =
        index.searchSuggestions(query, preferredSubject, chapterFilter, isHindi, limit)
}

/**
 * Isolated local persistence for Offline Tutor chat history, recent searches, and bookmarked answers.
 * Stored separately in `scisprint_offline_tutor` SharedPreferences so it NEVER interferes with
 * student progress, chapter bookmarks, quiz scores, or app settings.
 */
object OfflineTutorStorage {
    private const val PREFS_NAME = "scisprint_offline_tutor"
    private const val KEY_CHAT_HISTORY = "chat_history_json"
    private const val KEY_RECENT_SEARCHES = "recent_searches_json"
    private const val KEY_BOOKMARKS = "bookmarked_answers_json"
    private const val MAX_MESSAGES = 40
    private const val MAX_RECENT = 8

    fun loadHistory(context: Context): List<Pair<String, AiTutorReply>> = runCatching {
        val raw = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_CHAT_HISTORY, null) ?: return@runCatching emptyList()
        val arr = JSONArray(raw)
        buildList {
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val q = obj.optString("q", "")
                val title = obj.optString("title", "")
                val body = obj.optString("body", "")
                if (q.isBlank() || body.isBlank()) continue
                val relatedArr = obj.optJSONArray("related")
                val related = buildList {
                    if (relatedArr != null) {
                        for (j in 0 until relatedArr.length()) {
                            relatedArr.optString(j).takeIf { it.isNotBlank() }?.let { add(it) }
                        }
                    }
                }
                val confRaw = obj.optString("confidence", MatchConfidence.VERIFIED.name)
                val confidence = runCatching { MatchConfidence.valueOf(confRaw) }
                    .getOrDefault(MatchConfidence.VERIFIED)
                add(
                    q to AiTutorReply(
                        subject = obj.optString("subject", "Class 10 Science"),
                        title = title,
                        body = body,
                        formulaOrTip = obj.optString("formulaOrTip", "").takeIf { it.isNotBlank() },
                        modeLabel = obj.optString("modeLabel", "100% OFFLINE"),
                        sourceNote = obj.optString("sourceNote", "Saved locally on device"),
                        isGreeting = obj.optBoolean("isGreeting", false),
                        confidence = confidence,
                        relatedQuestions = related
                    )
                )
            }
        }
    }.getOrDefault(emptyList())

    fun saveHistory(context: Context, messages: List<Pair<String, AiTutorReply>>) {
        runCatching {
            val arr = JSONArray()
            messages.takeLast(MAX_MESSAGES).forEach { (q, reply) ->
                val rel = JSONArray().apply { reply.relatedQuestions.forEach { put(it) } }
                arr.put(
                    JSONObject()
                        .put("q", q)
                        .put("subject", reply.subject)
                        .put("title", reply.title)
                        .put("body", reply.body)
                        .put("formulaOrTip", reply.formulaOrTip.orEmpty())
                        .put("modeLabel", reply.modeLabel)
                        .put("sourceNote", reply.sourceNote)
                        .put("isGreeting", reply.isGreeting)
                        .put("confidence", reply.confidence.name)
                        .put("related", rel)
                )
            }
            context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putString(KEY_CHAT_HISTORY, arr.toString())
                .apply()
        }
    }

    fun clearHistory(context: Context) {
        runCatching {
            context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .remove(KEY_CHAT_HISTORY)
                .apply()
        }
    }

    fun loadRecentSearches(context: Context): List<String> = runCatching {
        val raw = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_RECENT_SEARCHES, null) ?: return@runCatching emptyList()
        val arr = JSONArray(raw)
        buildList {
            for (i in 0 until arr.length()) {
                arr.optString(i).takeIf { it.isNotBlank() }?.let { add(it) }
            }
        }
    }.getOrDefault(emptyList())

    fun saveRecentSearches(context: Context, searches: List<String>) {
        runCatching {
            val arr = JSONArray().apply { searches.take(MAX_RECENT).forEach { put(it) } }
            context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putString(KEY_RECENT_SEARCHES, arr.toString())
                .apply()
        }
    }

    fun loadBookmarkedTitles(context: Context): Set<String> = runCatching {
        val raw = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_BOOKMARKS, null) ?: return@runCatching emptySet()
        val arr = JSONArray(raw)
        buildSet {
            for (i in 0 until arr.length()) {
                arr.optString(i).takeIf { it.isNotBlank() }?.let { add(it) }
            }
        }
    }.getOrDefault(emptySet())

    fun toggleBookmark(context: Context, reply: AiTutorReply): Set<String> {
        val current = loadBookmarkedTitles(context).toMutableSet()
        val key = "${reply.subject}::${reply.title}"
        if (key in current) current.remove(key) else current.add(key)
        runCatching {
            val arr = JSONArray().apply { current.forEach { put(it) } }
            context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putString(KEY_BOOKMARKS, arr.toString())
                .apply()
        }
        return current
    }
}
