package com.biosprint.app.data.repository

import android.content.Context
import com.biosprint.app.data.model.Flashcard
import com.biosprint.app.data.model.PracticeQuestion
import org.json.JSONArray

data class PhysChapter(
    val id: String,
    val number: String,
    val title: String,
    val hindiTitle: String,
    val subtitle: String,
    val estimatedMinutes: Int
)

data class PhysTopic(
    val id: String,
    val chapterId: String,
    val order: Int,
    val title: String,
    val readingTime: String,
    val intro: String,
    val notes: List<String>,
    val formulas: List<String>,
    val memoryTrick: String,
    val questions: List<PracticeQuestion>
)

data class PhysFormula(
    val chapter: String,
    val name: String,
    val expr: String,
    val symbols: String,
    val unit: String,
    val use: String,
    val example: String
)

data class PhysNumerical(
    val id: String,
    val level: String,
    val chapter: String,
    val prompt: String,
    val given: String,
    val formula: String,
    val steps: String,
    val answer: String,
    val hint: String
)

data class PhysBankItem(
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

data class PhysDefinition(
    val term: String,
    val hindi: String,
    val chapter: String,
    val definition: String,
    val example: String
)

data class PhysMemoryTrick(
    val chapter: String,
    val title: String,
    val formula: String,
    val points: List<String>
)

class PhysicsRepository(private val context: Context) {
    val chapters: List<PhysChapter> by lazy { loadChapters() }
    val topics: List<PhysTopic> by lazy { loadTopics() }
    val bank: List<PhysBankItem> by lazy { loadBank() }
    val formulas: List<PhysFormula> by lazy { loadFormulas() }
    val numericals: List<PhysNumerical> by lazy { loadNumericals() }
    val flashcards: List<Flashcard> by lazy { loadFlashcards() }
    val definitions: List<PhysDefinition> by lazy { loadDefinitions() }
    val memoryTricks: List<PhysMemoryTrick> by lazy { loadTricks() }

    fun getChapter(id: String): PhysChapter? = chapters.find { it.id == id }
    fun getTopicsForChapter(chId: String): List<PhysTopic> = topics.filter { it.chapterId == chId }.sortedBy { it.order }
    fun getTopic(id: String): PhysTopic? = topics.find { it.id == id }
    fun getQuestionsForChapter(chId: String): List<PracticeQuestion> = getTopicsForChapter(chId).flatMap { it.questions }
    fun getAllMcqs(): List<PracticeQuestion> = topics.flatMap { it.questions }
    fun getFlashcardsForChapter(chId: String): List<Flashcard> = flashcards.filter { it.chapterId == chId }

    private fun readAsset(name: String): String =
        context.assets.open("content/physics/$name").bufferedReader().use { it.readText() }

    private fun loadChapters() = runCatching {
        val arr = JSONArray(readAsset("phys_chapters.json"))
        List(arr.length()) { i ->
            val o = arr.getJSONObject(i)
            PhysChapter(o.getString("id"), o.getString("number"), o.getString("title"), o.optString("hindiTitle", ""), o.optString("subtitle", ""), o.optInt("estimatedMinutes", 45))
        }
    }.getOrDefault(emptyList())

    private fun loadTopics() = runCatching {
        val arr = JSONArray(readAsset("phys_topics.json"))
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
            PhysTopic(tId, chId, o.optInt("order", i + 1), tTitle, o.optString("readingTime", "4 min"), o.optString("intro", ""), o.optJSONArray("notes").toStrList(), o.optJSONArray("formulas").toStrList(), o.optString("memoryTrick", ""), qs)
        }
    }.getOrDefault(emptyList())

    private fun loadBank() = runCatching {
        val arr = JSONArray(readAsset("phys_question_bank.json"))
        List(arr.length()) { i ->
            val o = arr.getJSONObject(i)
            PhysBankItem(o.getString("id"), o.getString("chapterId"), o.optString("chapterTitle", ""), o.optString("topic", ""), o.optString("type", "MCQ"), o.optInt("marks", 2), o.optString("difficulty", "Medium"), o.optString("sourceLabel", "CBSE-Pattern Practice"), o.getString("prompt"), o.optString("answer", ""), o.optString("explanation", ""))
        }
    }.getOrDefault(emptyList())

    private fun loadFormulas() = runCatching {
        val arr = JSONArray(readAsset("phys_formulas.json"))
        List(arr.length()) { i ->
            val o = arr.getJSONObject(i)
            PhysFormula(o.optString("chapter", ""), o.getString("name"), o.getString("expr"), o.optString("symbols", ""), o.optString("unit", ""), o.optString("use", ""), o.optString("example", ""))
        }
    }.getOrDefault(emptyList())

    private fun loadNumericals() = runCatching {
        val arr = JSONArray(readAsset("phys_numericals.json"))
        List(arr.length()) { i ->
            val o = arr.getJSONObject(i)
            PhysNumerical(o.getString("id"), o.optString("level", "Beginner"), o.optString("chapter", ""), o.getString("prompt"), o.optString("given", ""), o.optString("formula", ""), o.optString("steps", ""), o.optString("answer", ""), o.optString("hint", ""))
        }
    }.getOrDefault(emptyList())

    private fun loadFlashcards() = runCatching {
        val arr = JSONArray(readAsset("phys_flashcards.json"))
        List(arr.length()) { i ->
            val o = arr.getJSONObject(i)
            Flashcard(o.getString("id"), o.getString("chapterId"), o.getString("chapterId"), o.getString("front"), o.getString("back"))
        }
    }.getOrDefault(emptyList())

    private fun loadDefinitions() = runCatching {
        val arr = JSONArray(readAsset("phys_definitions.json"))
        List(arr.length()) { i ->
            val o = arr.getJSONObject(i)
            PhysDefinition(o.getString("term"), o.optString("hindi", ""), o.optString("chapter", ""), o.optString("definition", ""), o.optString("example", ""))
        }
    }.getOrDefault(emptyList())

    private fun loadTricks() = runCatching {
        val arr = JSONArray(readAsset("phys_memory_tricks.json"))
        List(arr.length()) { i ->
            val o = arr.getJSONObject(i)
            PhysMemoryTrick(o.optString("chapter", ""), o.getString("title"), o.optString("formula", ""), o.optJSONArray("points").toStrList())
        }
    }.getOrDefault(emptyList())

    private fun JSONArray?.toStrList(): List<String> =
        if (this == null) emptyList() else List(length()) { optString(it, "") }
}
