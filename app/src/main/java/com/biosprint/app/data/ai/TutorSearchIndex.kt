package com.biosprint.app.data.ai

import java.util.Locale

/**
 * Lightweight, lazily-built in-memory inverted search index over verified local
 * Class 10 Science entries (English + Hindi). Zero external libraries, zero network.
 */
class TutorSearchIndex(private val repository: OfflineKnowledgeRepository) {

    private val invertedIndex: Map<String, Set<Int>>
    private val vocabulary: Set<String>

    init {
        val map = mutableMapOf<String, MutableSet<Int>>()
        val vocab = mutableSetOf<String>()

        repository.entries.forEachIndexed { idx, entry ->
            val combined = buildString {
                append(entry.title).append(' ')
                append(entry.titleHi).append(' ')
                append(entry.chapterName).append(' ')
                append(entry.chapterNameHi).append(' ')
                append(entry.terms.joinToString(" ")).append(' ')
                append(entry.directAnswer).append(' ')
                append(entry.directAnswerHi).append(' ')
                append(entry.formulaOrEquation.orEmpty())
            }
            val tokens = tokenize(combined)
            for (tok in tokens) {
                if (tok.length < 2) continue
                map.getOrPut(tok) { mutableSetOf() }.add(idx)
                if (tok.length >= 5 && tok.all { it in 'a'..'z' }) {
                    vocab.add(tok)
                }
            }
        }
        invertedIndex = map
        vocabulary = vocab
    }

    fun candidateIndices(
        tokens: Collection<String>,
        subjectFilter: String,
        chapterFilter: String?
    ): Set<Int> {
        val matched = mutableSetOf<Int>()
        for (tok in tokens) {
            invertedIndex[tok]?.let { matched.addAll(it) }
        }
        // Fallback: if no exact token hits (e.g., partial substring or Devanagari phrase),
        // scan only entries matching the subject/chapter filter.
        val indicesToCheck = if (matched.isNotEmpty()) matched else repository.entries.indices
        return indicesToCheck.filter { idx ->
            val e = repository.entries[idx]
            val subjectOk = subjectFilter.equals("ALL", ignoreCase = true) ||
                e.subject.equals(subjectFilter, ignoreCase = true)
            val chapterOk = chapterFilter.isNullOrBlank() ||
                chapterFilter.equals("ALL", ignoreCase = true) ||
                e.chapterId == chapterFilter
            subjectOk && chapterOk
        }.toSet()
    }

    fun knownVocabulary(): Set<String> = vocabulary

    fun searchSuggestions(
        query: String,
        subjectFilter: String,
        chapterFilter: String?,
        isHindi: Boolean,
        limit: Int = 6
    ): List<Pair<String, String>> {
        val q = normalize(query)
        if (q.length < 2) return emptyList()

        val hits = mutableListOf<Triple<Int, String, String>>()
        for (entry in repository.entries) {
            if (!subjectFilter.equals("ALL", true) && !entry.subject.equals(subjectFilter, true)) continue
            if (!chapterFilter.isNullOrBlank() && !chapterFilter.equals("ALL", true) && entry.chapterId != chapterFilter) continue

            val title = entry.localizedTitle(isHindi)
            val tlEn = normalize(entry.title)
            val tlHi = normalize(entry.titleHi)
            val termText = normalize(entry.terms.joinToString(" "))
            val ansText = normalize(if (isHindi) entry.directAnswerHi else entry.directAnswer)

            val score = when {
                tlEn.startsWith(q) || tlHi.startsWith(q) -> 100
                tlEn.contains(q) || tlHi.contains(q) -> 75
                termText.contains(q) -> 45
                ansText.contains(q) -> 20
                else -> 0
            }
            if (score > 0) {
                hits.add(Triple(score, entry.localizedSubject(isHindi), title))
            }
        }
        return hits
            .sortedByDescending { it.first }
            .distinctBy { it.third.lowercase(Locale.US) }
            .take(limit)
            .map { it.second to it.third }
    }

    companion object {
        fun normalize(text: String): String =
            text.trim()
                .lowercase(Locale.US)
                .replace(Regex("[^a-z0-9\\s\\u0900-\\u097F'=+/]"), " ")
                .replace(Regex("\\s+"), " ")
                .trim()

        fun tokenize(text: String): List<String> =
            normalize(text)
                .split(" ")
                .map { it.trim('\'', '=', '+', '/') }
                .filter { it.length >= 2 }
    }
}
