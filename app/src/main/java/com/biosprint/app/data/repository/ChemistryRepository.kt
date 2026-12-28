package com.biosprint.app.data.repository

import android.content.Context
import com.biosprint.app.data.model.Flashcard
import com.biosprint.app.data.model.PracticeQuestion
import org.json.JSONArray
import org.json.JSONObject

data class ChemChapter(
    val id: String,
    val number: String,
    val title: String,
    val hindiTitle: String,
    val subtitle: String,
    val isBoardExam: Boolean,
    val badge: String,
    val estimatedMinutes: Int
)

data class ChemTopic(
    val id: String,
    val chapterId: String,
    val order: Int,
    val title: String,
    val readingTime: String,
    val intro: String,
    val notes: List<String>,
    val equations: List<String>,
    val memoryTrick: String,
    val examPoint: String,
    val questions: List<PracticeQuestion>
)

data class ChemBankItem(
    val id: String,
    val chapterId: String,
    val chapterTitle: String,
    val topic: String,
    val type: String,
    val marks: Int,
    val difficulty: String,
    val sourceLabel: String,
    val prompt: String,
    val answer: String,
    val explanation: String
)

data class ChemDefinition(
    val term: String,
    val hindi: String,
    val chapter: String,
    val definition: String,
    val example: String
)

data class ChemMemoryTrick(
    val chapter: String,
    val title: String,
    val formula: String,
    val points: List<String>
)

class ChemistryRepository(private val context: Context) {
    val chapters: List<ChemChapter> by lazy { loadChapters() }
    val topics: List<ChemTopic> by lazy { loadTopics() }
    val bank: List<ChemBankItem> by lazy { loadBank() }
    val flashcards: List<Flashcard> by lazy { loadFlashcards() }
    val definitions: List<ChemDefinition> by lazy { loadDefinitions() }
    val memoryTricks: List<ChemMemoryTrick> by lazy { loadTricks() }
    private val topicsHiCache: Map<String, JSONObject> by lazy { loadHiMap("content/hi/chem_topics_hi.json") }
    private val flashcardsHiCache: Map<String, JSONObject> by lazy { loadHiMap("content/hi/flashcards_hi.json") }
    private val tricksHiCache: Map<String, JSONObject> by lazy { loadHiMapByKey("content/hi/chem_memory_tricks_hi.json", "title") }

    fun getMemoryTricks(isHindi: Boolean): List<ChemMemoryTrick> =
        if (!isHindi) memoryTricks else memoryTricks.map { tr ->
            val hi = tricksHiCache[tr.title] ?: return@map tr
            val ptsHi = hi.optJSONArray("points_hi").toStrList()
            tr.copy(
                chapter = hi.optString("chapter_hi", tr.chapter).ifBlank { tr.chapter },
                title = hi.optString("title_hi", tr.title).ifBlank { tr.title },
                formula = hi.optString("formula_hi", tr.formula).ifBlank { tr.formula },
                points = if (ptsHi.isNotEmpty()) ptsHi else tr.points
            )
        }

    private fun loadHiMapByKey(path: String, keyField: String): Map<String, JSONObject> = runCatching {
        val arr = JSONArray(context.assets.open(path).bufferedReader().use { it.readText() })
        val map = mutableMapOf<String, JSONObject>()
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            map[o.getString(keyField)] = o
        }
        map
    }.getOrDefault(emptyMap())

    fun getChapter(id: String): ChemChapter? = chapters.find { it.id == id }
    fun getTopicsForChapter(chapterId: String): List<ChemTopic> =
        topics.filter { it.chapterId == chapterId }.sortedBy { it.order }
    fun getTopicsForChapter(chapterId: String, isHindi: Boolean): List<ChemTopic> =
        getTopicsForChapter(chapterId).let { list -> if (isHindi) list.map { localizeTopic(it) } else list }
    fun getTopics(isHindi: Boolean): List<ChemTopic> =
        if (!isHindi) topics else topics.map { localizeTopic(it) }
    fun getTopic(id: String): ChemTopic? = topics.find { it.id == id }
    fun getTopic(id: String, isHindi: Boolean): ChemTopic? {
        val t = getTopic(id) ?: return null
        return if (isHindi) localizeTopic(t) else t
    }
    fun getQuestionsForChapter(chapterId: String): List<PracticeQuestion> =
        getTopicsForChapter(chapterId).flatMap { it.questions }
    fun getQuestionsForChapter(chapterId: String, isHindi: Boolean): List<PracticeQuestion> =
        getTopicsForChapter(chapterId, isHindi).flatMap { it.questions }
    fun getAllMcqs(): List<PracticeQuestion> = topics.flatMap { it.questions }
    fun getAllMcqs(isHindi: Boolean): List<PracticeQuestion> = getTopics(isHindi).flatMap { it.questions }
    fun getFlashcardsForChapter(chapterId: String): List<Flashcard> =
        flashcards.filter { it.chapterId == chapterId }
    fun getFlashcards(isHindi: Boolean): List<Flashcard> =
        if (!isHindi) flashcards else flashcards.map { localizeFlashcard(it) }
    fun getFlashcardsForChapter(chapterId: String, isHindi: Boolean): List<Flashcard> =
        getFlashcards(isHindi).filter { it.chapterId == chapterId }

    private fun localizeFlashcard(fc: Flashcard): Flashcard {
        val hi = flashcardsHiCache[fc.id] ?: return fc
        return fc.copy(
            front = hi.optString("front_hi", fc.front).ifBlank { fc.front },
            back = hi.optString("back_hi", fc.back).ifBlank { fc.back }
        )
    }

    private fun localizeTopic(t: ChemTopic): ChemTopic {
        val hi = topicsHiCache[t.id] ?: return t
        val notesHi = hi.optJSONArray("notes_hi").toStrList()
        val qHiMap = mutableMapOf<String, JSONObject>()
        hi.optJSONArray("questions_hi")?.let { arr ->
            for (i in 0 until arr.length()) {
                val qo = arr.getJSONObject(i)
                qHiMap[qo.getString("id")] = qo
            }
        }
        val titleHi = hi.optString("title_hi", t.title).ifBlank { t.title }
        val qsLocalized = t.questions.map { q ->
            val qh = qHiMap[q.id] ?: return@map q.copy(topicTitle = titleHi)
            val optsHi = qh.optJSONArray("options_hi").toStrList()
            q.copy(
                prompt = qh.optString("prompt_hi", q.prompt).ifBlank { q.prompt },
                options = if (optsHi.isNotEmpty()) optsHi else q.options,
                answer = qh.optString("answer_hi", q.answer).ifBlank { q.answer },
                explanation = qh.optString("explanation_hi", q.explanation).ifBlank { q.explanation },
                topicTitle = titleHi
            )
        }
        return t.copy(
            title = titleHi,
            intro = hi.optString("intro_hi", t.intro).ifBlank { t.intro },
            notes = if (notesHi.isNotEmpty()) notesHi else t.notes,
            memoryTrick = hi.optString("memoryTrick_hi", t.memoryTrick).ifBlank { t.memoryTrick },
            examPoint = hi.optString("examPoint_hi", t.examPoint).ifBlank { t.examPoint },
            questions = qsLocalized
        )
    }

    private fun loadHiMap(path: String): Map<String, JSONObject> = runCatching {
        val arr = JSONArray(context.assets.open(path).bufferedReader().use { it.readText() })
        val map = mutableMapOf<String, JSONObject>()
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            map[o.getString("id")] = o
        }
        map
    }.getOrDefault(emptyMap())

    private fun readAsset(name: String): String =
        context.assets.open("content/chemistry/$name").bufferedReader().use { it.readText() }

    private fun loadChapters(): List<ChemChapter> = runCatching {
        val arr = JSONArray(readAsset("chem_chapters.json"))
        List(arr.length()) { i ->
            val o = arr.getJSONObject(i)
            ChemChapter(
                id = o.getString("id"),
                number = o.getString("number"),
                title = o.getString("title"),
                hindiTitle = o.optString("hindiTitle", ""),
                subtitle = o.optString("subtitle", ""),
                isBoardExam = o.optBoolean("isBoardExam", true),
                badge = o.optString("badge", "Board Exam"),
                estimatedMinutes = o.optInt("estimatedMinutes", 40)
            )
        }
    }.getOrDefault(emptyList())

    private fun loadTopics(): List<ChemTopic> = runCatching {
        val arr = JSONArray(readAsset("chem_topics.json"))
        List(arr.length()) { i ->
            val o = arr.getJSONObject(i)
            val chId = o.getString("chapterId")
            val tId = o.getString("id")
            val tTitle = o.getString("title")
            val qArr = o.optJSONArray("questions")
            val qs = mutableListOf<PracticeQuestion>()
            if (qArr != null) {
                for (j in 0 until qArr.length()) {
                    val qo = qArr.getJSONObject(j)
                    qs.add(
                        PracticeQuestion(
                            id = qo.getString("id"),
                            type = qo.optString("type", "MCQ"),
                            difficulty = qo.optString("difficulty", "Easy"),
                            prompt = qo.getString("prompt"),
                            options = qo.optJSONArray("options").toStrList(),
                            answer = qo.getString("answer"),
                            explanation = qo.optString("explanation", ""),
                            chapterId = chId,
                            topicId = tId,
                            topicTitle = tTitle
                        )
                    )
                }
            }
            ChemTopic(
                id = tId,
                chapterId = chId,
                order = o.optInt("order", i + 1),
                title = tTitle,
                readingTime = o.optString("readingTime", "4 min"),
                intro = o.optString("intro", ""),
                notes = o.optJSONArray("notes").toStrList(),
                equations = o.optJSONArray("equations").toStrList(),
                memoryTrick = o.optString("memoryTrick", ""),
                examPoint = o.optString("examPoint", ""),
                questions = qs
            )
        }
    }.getOrDefault(emptyList())

    private fun loadBank(): List<ChemBankItem> = runCatching {
        val arr = JSONArray(readAsset("chem_question_bank.json"))
        List(arr.length()) { i ->
            val o = arr.getJSONObject(i)
            ChemBankItem(
                id = o.getString("id"),
                chapterId = o.getString("chapterId"),
                chapterTitle = o.optString("chapterTitle", ""),
                topic = o.optString("topic", ""),
                type = o.optString("type", "MCQ"),
                marks = o.optInt("marks", 2),
                difficulty = o.optString("difficulty", "Medium"),
                sourceLabel = o.optString("sourceLabel", "CBSE-Pattern Practice"),
                prompt = o.getString("prompt"),
                answer = o.optString("answer", ""),
                explanation = o.optString("explanation", "")
            )
        }
    }.getOrDefault(emptyList())

    private fun loadFlashcards(): List<Flashcard> = runCatching {
        val arr = JSONArray(readAsset("chem_flashcards.json"))
        List(arr.length()) { i ->
            val o = arr.getJSONObject(i)
            Flashcard(
                id = o.getString("id"),
                chapterId = o.getString("chapterId"),
                topicId = o.getString("chapterId"),
                front = o.getString("front"),
                back = o.getString("back")
            )
        }
    }.getOrDefault(emptyList())

    private fun loadDefinitions(): List<ChemDefinition> = runCatching {
        val arr = JSONArray(readAsset("chem_definitions.json"))
        List(arr.length()) { i ->
            val o = arr.getJSONObject(i)
            ChemDefinition(
                term = o.getString("term"),
                hindi = o.optString("hindi", ""),
                chapter = o.optString("chapter", ""),
                definition = o.optString("definition", ""),
                example = o.optString("example", "")
            )
        }
    }.getOrDefault(emptyList())

    private fun loadTricks(): List<ChemMemoryTrick> = runCatching {
        val arr = JSONArray(readAsset("chem_memory_tricks.json"))
        List(arr.length()) { i ->
            val o = arr.getJSONObject(i)
            ChemMemoryTrick(
                chapter = o.optString("chapter", ""),
                title = o.getString("title"),
                formula = o.optString("formula", ""),
                points = o.optJSONArray("points").toStrList()
            )
        }
    }.getOrDefault(emptyList())

    private fun JSONArray?.toStrList(): List<String> {
        if (this == null) return emptyList()
        return List(length()) { optString(it, "") }
    }
}
