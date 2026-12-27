package com.biosprint.app.data.repository

import android.content.Context
import com.biosprint.app.data.local.BioSprintDatabase
import com.biosprint.app.data.model.BoosterDefinition
import com.biosprint.app.data.model.BoosterQuestion
import com.biosprint.app.data.model.Chapter
import com.biosprint.app.data.model.DefinitionItem
import com.biosprint.app.data.model.DifferenceTable
import com.biosprint.app.data.model.ExamBoosterData
import com.biosprint.app.data.model.Flashcard
import com.biosprint.app.data.model.PracticeQuestion
import com.biosprint.app.data.model.StudyStats
import com.biosprint.app.data.model.TestResultRecord
import com.biosprint.app.data.model.Topic
import com.biosprint.app.data.model.UserSettings
import org.json.JSONArray
import org.json.JSONObject

class BioSprintRepository(
    private val context: Context,
    val database: BioSprintDatabase
) {
    private val chaptersCache: List<Chapter> by lazy { loadChapters() }
    private val topicsByChapterCache: Map<String, List<Topic>> by lazy { loadAllTopics() }
    private val flashcardsCache: List<Flashcard> by lazy { loadFlashcards() }
    private val boosterCache: ExamBoosterData by lazy { loadExamBooster() }

    fun getChapters(): List<Chapter> = chaptersCache

    fun getChapter(chapterId: String): Chapter? = chaptersCache.find { it.id == chapterId }

    fun getAllTopics(): List<Topic> = chaptersCache.flatMap { topicsByChapterCache[it.id].orEmpty() }

    fun getTopicsForChapter(chapterId: String): List<Topic> =
        topicsByChapterCache[chapterId].orEmpty().sortedBy { it.order }

    fun getTopic(topicId: String): Topic? = getAllTopics().find { it.id == topicId }

    fun getAllQuestions(): List<PracticeQuestion> = getAllTopics().flatMap { it.questions }

    fun getQuestionsForChapter(chapterId: String): List<PracticeQuestion> =
        getTopicsForChapter(chapterId).flatMap { it.questions }

    fun getFlashcards(): List<Flashcard> = flashcardsCache

    fun getFlashcardsForChapter(chapterId: String): List<Flashcard> =
        flashcardsCache.filter { it.chapterId == chapterId }

    fun getFlashcardsForTopic(topicId: String): List<Flashcard> =
        flashcardsCache.filter { it.topicId == topicId }

    fun getExamBooster(): ExamBoosterData = boosterCache

    fun getSettings(): UserSettings = database.getSettings()
    fun saveSettings(settings: UserSettings) = database.saveSettings(settings)
    fun getStudyStats(): StudyStats = database.loadStudyStats()
    fun markTopicOpened(topicId: String) = database.markTopicOpened(topicId)
    fun setTopicCompleted(topicId: String, completed: Boolean) = database.setTopicCompleted(topicId, completed)
    fun setTopicBookmarked(topicId: String, bookmarked: Boolean) = database.setTopicBookmarked(topicId, bookmarked)
    fun recordQuestionAttempt(questionId: String, isCorrect: Boolean) = database.recordQuestionAttempt(questionId, isCorrect)
    fun toggleSavedQuestion(questionId: String) = database.toggleSavedQuestion(questionId)
    fun clearMistakeQuestion(questionId: String) = database.clearMistakeQuestion(questionId)
    fun updateFlashcardProgress(cardId: String, knowIt: Boolean) = database.updateFlashcardProgress(cardId, knowIt)
    fun toggleFlashcardBookmark(cardId: String) = database.toggleFlashcardBookmark(cardId)
    fun saveTestResult(result: TestResultRecord) = database.saveTestResult(result)
    fun addStudySeconds(seconds: Long) = database.addStudySeconds(seconds)
    fun resetAllProgress() = database.resetAllProgress()

    private fun readAssetText(path: String): String =
        context.assets.open(path).bufferedReader().use { it.readText() }

    private fun loadChapters(): List<Chapter> {
        val raw = readAssetText("content/chapters.json")
        val arr = JSONArray(raw)
        val result = mutableListOf<Chapter>()
        for (i in 0 until arr.length()) {
            val obj = arr.getJSONObject(i)
            result.add(
                Chapter(
                    id = obj.getString("id"),
                    number = obj.getString("number"),
                    title = obj.getString("title"),
                    subtitle = obj.getString("subtitle"),
                    assetFile = obj.getString("assetFile"),
                    topicCount = obj.getInt("topicCount"),
                    estimatedMinutes = obj.getInt("estimatedMinutes"),
                    accentColor = obj.optString("accentColor", "emerald"),
                    ncertUnit = obj.optString("ncertUnit", "Unit II: World of Living"),
                    keyDiagramIds = obj.optJSONArray("keyDiagramIds").toStringList(),
                    onePageSummary = obj.optJSONArray("onePageSummary").toStringList()
                )
            )
        }
        return result
    }

    private fun loadAllTopics(): Map<String, List<Topic>> {
        val map = mutableMapOf<String, List<Topic>>()
        for (chapter in chaptersCache) {
            val raw = readAssetText("content/${chapter.assetFile}")
            val arr = JSONArray(raw)
            val topics = mutableListOf<Topic>()
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                val topicId = obj.getString("id")
                val topicTitle = obj.getString("title")

                val defs = mutableListOf<DefinitionItem>()
                val defsArr = obj.optJSONArray("definitions")
                if (defsArr != null) {
                    for (d in 0 until defsArr.length()) {
                        val dobj = defsArr.getJSONObject(d)
                        defs.add(DefinitionItem(dobj.getString("term"), dobj.getString("definition")))
                    }
                }

                val questions = mutableListOf<PracticeQuestion>()
                val qArr = obj.optJSONArray("questions")
                if (qArr != null) {
                    for (q in 0 until qArr.length()) {
                        val qobj = qArr.getJSONObject(q)
                        questions.add(
                            PracticeQuestion(
                                id = qobj.getString("id"),
                                type = qobj.optString("type", "MCQ"),
                                difficulty = qobj.optString("difficulty", "Easy"),
                                prompt = qobj.getString("prompt"),
                                options = qobj.optJSONArray("options").toStringList(),
                                answer = qobj.getString("answer"),
                                explanation = qobj.getString("explanation"),
                                chapterId = chapter.id,
                                topicId = topicId,
                                topicTitle = topicTitle
                            )
                        )
                    }
                }

                topics.add(
                    Topic(
                        id = topicId,
                        chapterId = obj.getString("chapterId"),
                        order = obj.getInt("order"),
                        title = topicTitle,
                        readingTime = obj.optString("readingTime", "4 min"),
                        difficulty = obj.optString("difficulty", "Easy"),
                        intro = obj.getString("intro"),
                        notes = obj.optJSONArray("notes").toStringList(),
                        conceptExplanation = obj.getString("conceptExplanation"),
                        diagramId = obj.optString("diagramId", "none"),
                        diagramTitle = obj.optString("diagramTitle", topicTitle),
                        diagramCaption = obj.optString("diagramCaption", ""),
                        definitions = defs,
                        terminology = obj.optJSONArray("terminology").toStringList(),
                        dailyExamples = obj.optJSONArray("dailyExamples").toStringList(),
                        examPoints = obj.optJSONArray("examPoints").toStringList(),
                        commonMistakes = obj.optJSONArray("commonMistakes").toStringList(),
                        questions = questions
                    )
                )
            }
            map[chapter.id] = topics
        }
        return map
    }

    private fun loadFlashcards(): List<Flashcard> {
        val raw = readAssetText("content/flashcards.json")
        val arr = JSONArray(raw)
        val result = mutableListOf<Flashcard>()
        for (i in 0 until arr.length()) {
            val obj = arr.getJSONObject(i)
            result.add(
                Flashcard(
                    id = obj.getString("id"),
                    chapterId = obj.getString("chapterId"),
                    topicId = obj.getString("topicId"),
                    front = obj.getString("front"),
                    back = obj.getString("back")
                )
            )
        }
        return result
    }

    private fun loadExamBooster(): ExamBoosterData {
        val raw = readAssetText("content/exam_booster.json")
        val root = JSONObject(raw)

        val diffs = mutableListOf<DifferenceTable>()
        val diffArr = root.optJSONArray("differences")
        if (diffArr != null) {
            for (i in 0 until diffArr.length()) {
                val o = diffArr.getJSONObject(i)
                val rowsArr = o.getJSONArray("rows")
                val rows = mutableListOf<List<String>>()
                for (r in 0 until rowsArr.length()) {
                    rows.add(rowsArr.getJSONArray(r).toStringList())
                }
                diffs.add(
                    DifferenceTable(
                        id = o.getString("id"),
                        chapterId = o.getString("chapterId"),
                        title = o.getString("title"),
                        leftHeader = o.getString("leftHeader"),
                        rightHeader = o.getString("rightHeader"),
                        rows = rows
                    )
                )
            }
        }

        val defs = mutableListOf<BoosterDefinition>()
        val defsArr = root.optJSONArray("definitions")
        if (defsArr != null) {
            for (i in 0 until defsArr.length()) {
                val o = defsArr.getJSONObject(i)
                defs.add(
                    BoosterDefinition(
                        term = o.getString("term"),
                        chapter = o.getString("chapter"),
                        definition = o.getString("definition")
                    )
                )
            }
        }

        val qs = mutableListOf<BoosterQuestion>()
        val qsArr = root.optJSONArray("importantQuestions")
        if (qsArr != null) {
            for (i in 0 until qsArr.length()) {
                val o = qsArr.getJSONObject(i)
                qs.add(
                    BoosterQuestion(
                        id = o.getString("id"),
                        chapter = o.getString("chapter"),
                        type = o.getString("type"),
                        tag = o.getString("tag"),
                        question = o.getString("question"),
                        answer = o.getString("answer")
                    )
                )
            }
        }

        return ExamBoosterData(
            differences = diffs,
            definitions = defs,
            importantQuestions = qs
        )
    }

    private fun JSONArray?.toStringList(): List<String> {
        if (this == null) return emptyList()
        val list = mutableListOf<String>()
        for (i in 0 until length()) {
            list.add(optString(i, ""))
        }
        return list
    }
}
