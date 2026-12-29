package com.biosprint.app.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.biosprint.app.BioSprintApplication
import com.biosprint.app.data.model.Chapter
import com.biosprint.app.data.model.ExamBoosterData
import com.biosprint.app.data.model.Flashcard
import com.biosprint.app.data.model.PracticeQuestion
import com.biosprint.app.data.model.StudyStats
import com.biosprint.app.data.model.TestResultRecord
import com.biosprint.app.data.model.Topic
import com.biosprint.app.data.model.UserSettings
import com.biosprint.app.data.repository.ChemistryRepository
import com.biosprint.app.data.repository.PhysicsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class ActiveQuizSession(
    val title: String,
    val questions: List<PracticeQuestion>,
    val timedMinutes: Int = 0
)

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = (application as BioSprintApplication).repository
    val chemistryRepository = ChemistryRepository(application)
    val physicsRepository = PhysicsRepository(application)

    val chapters: List<Chapter> = repository.getChapters()
    val allTopics: List<Topic> = repository.getAllTopics()
    val allFlashcards: List<Flashcard> = repository.getFlashcards()
    val allQuestions: List<PracticeQuestion> = repository.getAllQuestions()
    val examBooster: ExamBoosterData = repository.getExamBooster()

    private val _settings = MutableStateFlow(repository.getSettings())
    val settings: StateFlow<UserSettings> = _settings.asStateFlow()

    private val _stats = MutableStateFlow(repository.getStudyStats())
    val stats: StateFlow<StudyStats> = _stats.asStateFlow()

    private val _activeQuiz = MutableStateFlow<ActiveQuizSession?>(null)
    val activeQuiz: StateFlow<ActiveQuizSession?> = _activeQuiz.asStateFlow()

    private val _activeFlashcardDeck = MutableStateFlow<Pair<String, List<Flashcard>>?>(null)
    val activeFlashcardDeck: StateFlow<Pair<String, List<Flashcard>>?> = _activeFlashcardDeck.asStateFlow()

    private val isHindiNow: Boolean
        get() = _settings.value.language.equals("Hindi", ignoreCase = true)

    fun getChapter(id: String): Chapter? = repository.getChapter(id, isHindiNow)
    fun getChaptersLocalized(isHindi: Boolean): List<Chapter> = repository.getChapters(isHindi)
    fun getChapterLocalized(id: String, isHindi: Boolean): Chapter? = repository.getChapter(id, isHindi)
    fun getTopicsForChapter(chapterId: String): List<Topic> = repository.getTopicsForChapter(chapterId, isHindiNow)
    fun getTopicsForChapterLocalized(chapterId: String, isHindi: Boolean): List<Topic> = repository.getTopicsForChapter(chapterId, isHindi)
    fun getAllTopicsLocalized(isHindi: Boolean): List<Topic> = repository.getAllTopics(isHindi)
    fun getAllQuestionsLocalized(isHindi: Boolean): List<PracticeQuestion> = repository.getAllQuestions(isHindi)
    fun getTopic(id: String): Topic? = repository.getTopic(id, isHindiNow)
    fun getTopicLocalized(id: String, isHindi: Boolean): Topic? = repository.getTopic(id, isHindi)
    fun getFlashcardsForChapter(chapterId: String): List<Flashcard> = repository.getFlashcardsForChapter(chapterId, isHindiNow)
    fun getFlashcardsLocalized(isHindi: Boolean): List<Flashcard> = repository.getFlashcards(isHindi)
    fun getFlashcardsForChapterLocalized(chapterId: String, isHindi: Boolean): List<Flashcard> = repository.getFlashcardsForChapter(chapterId, isHindi)

    fun refreshStats() {
        _stats.value = repository.getStudyStats()
    }

    fun updateSettings(newSettings: UserSettings) {
        repository.saveSettings(newSettings)
        _settings.value = newSettings
    }

    fun completeOnboarding(
        name: String,
        board: String,
        dailyGoalMinutes: Int,
        language: String = "English",
        preparationLevel: String = "Regular Student",
        studyPriorities: String = "Quick Notes,Previous Year Questions"
    ) {
        val updated = _settings.value.copy(
            studentName = name.ifBlank { "Student" },
            selectedBoard = board,
            dailyGoalMinutes = dailyGoalMinutes,
            language = language,
            preparationLevel = preparationLevel,
            studyPriorities = studyPriorities,
            onboardingCompleted = true
        )
        updateSettings(updated)
    }

    fun markTopicOpened(topicId: String) {
        repository.markTopicOpened(topicId)
        refreshStats()
    }

    fun toggleTopicCompleted(topicId: String) {
        val current = _stats.value.completedTopicIds.contains(topicId)
        repository.setTopicCompleted(topicId, !current)
        refreshStats()
    }

    fun toggleTopicBookmarked(topicId: String) {
        val current = _stats.value.bookmarkedTopicIds.contains(topicId)
        repository.setTopicBookmarked(topicId, !current)
        refreshStats()
    }

    fun recordQuestionAttempt(questionId: String, isCorrect: Boolean) {
        repository.recordQuestionAttempt(questionId, isCorrect)
        refreshStats()
    }

    fun toggleSavedQuestion(questionId: String) {
        repository.toggleSavedQuestion(questionId)
        refreshStats()
    }

    fun clearMistakeQuestion(questionId: String) {
        repository.clearMistakeQuestion(questionId)
        refreshStats()
    }

    fun updateFlashcardProgress(cardId: String, knowIt: Boolean) {
        repository.updateFlashcardProgress(cardId, knowIt)
        refreshStats()
    }

    fun toggleFlashcardBookmark(cardId: String) {
        repository.toggleFlashcardBookmark(cardId)
        refreshStats()
    }

    fun addStudySeconds(seconds: Long) {
        repository.addStudySeconds(seconds)
        refreshStats()
    }

    fun saveTestResult(result: TestResultRecord) {
        repository.saveTestResult(result)
        refreshStats()
    }

    fun startQuiz(title: String, questions: List<PracticeQuestion>, timedMinutes: Int = 0) {
        _activeQuiz.value = ActiveQuizSession(title, questions, timedMinutes)
    }

    fun startChapterQuiz(chapterId: String, timedMinutes: Int = 10) {
        val hi = isHindiNow
        val ch = getChapterLocalized(chapterId, hi) ?: return
        val qs = repository.getQuestionsForChapter(chapterId, hi).filter { it.options.isNotEmpty() }.shuffled()
        val chosen = if (qs.size > 12) qs.take(12) else qs
        startQuiz("${ch.number}: ${ch.title}", chosen, timedMinutes)
    }

    fun startFullMockTest() {
        val hi = isHindiNow
        val mcqs = getAllQuestionsLocalized(hi).filter { it.options.isNotEmpty() }.shuffled().take(20)
        startQuiz(if (hi) "पूर्ण पाठ्यक्रम मॉक टेस्ट" else "Full Syllabus Mock Test", mcqs, timedMinutes = 20)
    }

    fun startMistakeReviewQuiz() {
        val hi = isHindiNow
        val ids = _stats.value.mistakeQuestionIds
        val qs = (getAllQuestionsLocalized(hi) + chemistryRepository.getAllMcqs(hi) + physicsRepository.getAllMcqs(hi)).filter { it.id in ids }
        startQuiz(if (hi) "गलतियों की पुनरावृत्ति" else "Mistake Notebook Review", qs, timedMinutes = 0)
    }

    fun startRandomPracticeQuiz(count: Int = 15) {
        val hi = isHindiNow
        val qs = getAllQuestionsLocalized(hi).filter { it.options.isNotEmpty() }.shuffled().take(count)
        startQuiz(if (hi) "यादृच्छिक अभ्यास" else "Random Practice", qs, timedMinutes = 0)
    }

    fun startTopicQuiz(topicId: String) {
        val hi = isHindiNow
        val topic = getTopicLocalized(topicId, hi) ?: return
        val qs = topic.questions.filter { it.options.isNotEmpty() }.ifEmpty { topic.questions }
        startQuiz(topic.title, qs, timedMinutes = 0)
    }

    fun buildProgressExportText(): String {
        val s = _stats.value
        val st = _settings.value
        val mins = s.totalStudySeconds / 60L
        return buildString {
            appendLine("SciSprint Study Progress Report")
            appendLine("Student: ${st.studentName} (${st.selectedBoard})")
            appendLine("Topics Completed: ${s.completedTopicIds.size}/${allTopics.size}")
            appendLine("Questions Attempted: ${s.totalQuestionsAttempted} (Accuracy: ${s.overallAccuracy}%)")
            appendLine("Flashcards Mastered: ${s.masteredFlashcardCount}/${allFlashcards.size}")
            appendLine("Current Streak: ${s.currentStreakDays} ${if (s.currentStreakDays == 1) "day" else "days"}")
            appendLine("Total Study Time: ${mins} min")
            appendLine("Tests Taken: ${s.testResults.size}")
            appendLine("Bookmarks: ${s.bookmarkedTopicIds.size} topics, ${s.savedQuestionIds.size} questions")
            appendLine("Mistake Notebook: ${s.mistakeQuestionIds.size} questions")
            appendLine()
            appendLine("Developed by Abdus Samad · BootScreen Labs")
        }
    }

    fun startFlashcardDeck(title: String, cards: List<Flashcard>) {
        _activeFlashcardDeck.value = title to cards
    }

    fun chapterCompletionProgress(chapterId: String): Float {
        val topics = getTopicsForChapter(chapterId)
        if (topics.isEmpty()) return 0f
        val done = topics.count { it.id in _stats.value.completedTopicIds }
        return done.toFloat() / topics.size.toFloat()
    }

    fun chapterCompletedCount(chapterId: String): Int =
        getTopicsForChapter(chapterId).count { it.id in _stats.value.completedTopicIds }

    fun resetAllProgress() {
        repository.resetAllProgress()
        refreshStats()
    }

    // --- Independent Chemistry progress helpers (never mixed with Biology stats) ---
    fun chemistryCompletedCount(): Int =
        chemistryRepository.topics.count { it.id in _stats.value.completedTopicIds }

    fun chemistryChapterCompletedCount(chapterId: String): Int =
        chemistryRepository.getTopicsForChapter(chapterId).count { it.id in _stats.value.completedTopicIds }

    fun chemistryCompletionPercent(): Int {
        val total = chemistryRepository.topics.size
        if (total == 0) return 0
        return (chemistryCompletedCount() * 100) / total
    }

    fun biologyCompletionPercent(): Int {
        val bioIds = allTopics.map { it.id }.toSet()
        if (bioIds.isEmpty()) return 0
        val done = _stats.value.completedTopicIds.count { it in bioIds }
        return (done * 100) / bioIds.size
    }

    fun startChemistryChapterQuiz(chapterId: String) {
        val hi = isHindiNow
        val ch = chemistryRepository.getChapter(chapterId) ?: return
        val qs = chemistryRepository.getQuestionsForChapter(chapterId, hi).shuffled()
        val title = if (hi && ch.hindiTitle.isNotBlank()) ch.hindiTitle else "${ch.number}: ${ch.title}"
        startQuiz(title, qs, timedMinutes = 10)
    }

    fun startChemistryFullMockTest() {
        val hi = isHindiNow
        val qs = chemistryRepository.getAllMcqs(hi).shuffled().take(20)
        startQuiz(if (hi) "रसायन विज्ञान मॉक टेस्ट" else "Chemistry Full Mock Test", qs, timedMinutes = 20)
    }

    // --- Independent Physics progress helpers ---
    fun physicsCompletedCount(): Int =
        physicsRepository.topics.count { it.id in _stats.value.completedTopicIds }

    fun physicsChapterCompletedCount(chapterId: String): Int =
        physicsRepository.getTopicsForChapter(chapterId).count { it.id in _stats.value.completedTopicIds }

    fun physicsCompletionPercent(): Int {
        val total = physicsRepository.topics.size
        if (total == 0) return 0
        return (physicsCompletedCount() * 100) / total
    }

    fun startPhysicsChapterQuiz(chapterId: String) {
        val hi = isHindiNow
        val ch = physicsRepository.getChapter(chapterId) ?: return
        val qs = physicsRepository.getQuestionsForChapter(chapterId, hi).shuffled()
        val title = if (hi && ch.hindiTitle.isNotBlank()) ch.hindiTitle else "${ch.number}: ${ch.title}"
        startQuiz(title, qs, timedMinutes = 10)
    }

    fun startPhysicsFullMockTest() {
        val hi = isHindiNow
        val qs = physicsRepository.getAllMcqs(hi).shuffled().take(20)
        startQuiz(if (hi) "भौतिक विज्ञान मॉक टेस्ट" else "Physics Full Mock Test", qs, timedMinutes = 20)
    }

    fun startFullScienceMockTest() {
        startCombinedScienceMock(20)
    }

    fun startCombinedScienceMock(count: Int = 20) {
        val hi = isHindiNow
        val bioPool = getAllQuestionsLocalized(hi).filter { it.options.isNotEmpty() }.shuffled()
        val chemPool = chemistryRepository.getAllMcqs(hi).shuffled()
        val physPool = physicsRepository.getAllMcqs(hi).shuffled()
        val perSub = (count / 3).coerceAtLeast(1)
        val combined = (bioPool.take(count - 2 * perSub) + chemPool.take(perSub) + physPool.take(perSub)).distinctBy { it.id }.shuffled()
        val title = if (hi) "संयुक्त विज्ञान मॉक टेस्ट (${combined.size} प्रश्न)" else "Combined Science Mock (${combined.size} Qs)"
        val mins = (combined.size).coerceIn(10, 60)
        startQuiz(title, combined, timedMinutes = mins)
    }

    fun startBiologyMock(count: Int) {
        val hi = isHindiNow
        val qs = getAllQuestionsLocalized(hi).filter { it.options.isNotEmpty() }.distinctBy { it.id }.shuffled().take(count)
        startQuiz(if (hi) "जीव विज्ञान मॉक (${qs.size} प्रश्न)" else "Biology Mock (${qs.size} Qs)", qs, timedMinutes = qs.size.coerceIn(10, 60))
    }

    fun startChemistryMock(count: Int) {
        val hi = isHindiNow
        val qs = chemistryRepository.getAllMcqs(hi).distinctBy { it.id }.shuffled().take(count)
        startQuiz(if (hi) "रसायन विज्ञान मॉक (${qs.size} प्रश्न)" else "Chemistry Mock (${qs.size} Qs)", qs, timedMinutes = qs.size.coerceIn(10, 60))
    }

    fun startPhysicsMock(count: Int) {
        val hi = isHindiNow
        val qs = physicsRepository.getAllMcqs(hi).distinctBy { it.id }.shuffled().take(count)
        startQuiz(if (hi) "भौतिक विज्ञान मॉक (${qs.size} प्रश्न)" else "Physics Mock (${qs.size} Qs)", qs, timedMinutes = qs.size.coerceIn(10, 60))
    }

    fun startChapterCustomQuiz(subject: String, chapterId: String, count: Int, timedMinutes: Int = 0) {
        val hi = isHindiNow
        val (title, pool) = when (subject.uppercase()) {
            "CHEMISTRY" -> {
                val ch = chemistryRepository.getChapter(chapterId) ?: return
                val t = if (hi && ch.hindiTitle.isNotBlank()) ch.hindiTitle else "${ch.number}: ${ch.title}"
                t to chemistryRepository.getQuestionsForChapter(chapterId, hi)
            }
            "PHYSICS" -> {
                val ch = physicsRepository.getChapter(chapterId) ?: return
                val t = if (hi && ch.hindiTitle.isNotBlank()) ch.hindiTitle else "${ch.number}: ${ch.title}"
                t to physicsRepository.getQuestionsForChapter(chapterId, hi)
            }
            else -> {
                val ch = getChapterLocalized(chapterId, hi) ?: return
                "${ch.number}: ${ch.title}" to repository.getQuestionsForChapter(chapterId, hi).filter { it.options.isNotEmpty() }
            }
        }
        val chosen = pool.distinctBy { it.id }.shuffled().take(count.coerceAtLeast(1))
        startQuiz("$title (${chosen.size} Qs)", chosen, timedMinutes = timedMinutes)
    }

    fun bestChapterScorePercent(chapterNumberOrTitle: String): Int? {
        val matches = _stats.value.testResults.filter {
            it.title.contains(chapterNumberOrTitle, ignoreCase = true)
        }
        return matches.maxOfOrNull { it.accuracyPercent }
    }

    /**
     * Deterministic 40-Test Series per subject (120 total mock slots: 40 Bio + 40 Chem + 40 Phys).
     * Draws 20 UNIQUE non-repeating MCQs from the verified subject pool using a stable test seed,
     * with optional difficulty / Assertion-Reason filtering.
     * Note: Honestly reflects actual pool size — tests sample across the verified pool until it
     * reaches 800 unique MCQs per subject.
     */
    fun startSubjectMockTest(subject: String, testNumber: Int, filter: String = "ALL") {
        val hi = isHindiNow
        val upper = subject.uppercase()
        val fullPool = when (upper) {
            "CHEMISTRY" -> chemistryRepository.getAllMcqs(hi)
            "PHYSICS" -> physicsRepository.getAllMcqs(hi)
            else -> getAllQuestionsLocalized(hi).filter { it.options.isNotEmpty() }
        }.distinctBy { it.id }

        val filteredPool = when (filter.uppercase()) {
            "EASY" -> fullPool.filter { it.difficulty.equals("Easy", true) }
            "MEDIUM", "MODERATE" -> fullPool.filter { it.difficulty.equals("Medium", true) || it.difficulty.equals("Moderate", true) }
            "HARD", "DIFFICULT" -> fullPool.filter { it.difficulty.equals("Hard", true) || it.difficulty.equals("Difficult", true) }
            "AR" -> fullPool.filter {
                it.type.contains("ASSERT", true) ||
                    it.prompt.contains("Assertion", true) ||
                    it.prompt.contains("कथन", true)
            }
            else -> fullPool
        }
        val seed = (upper.hashCode() * 31L) + testNumber * 997L + filter.hashCode() * 17L
        val rng = kotlin.random.Random(seed)
        val chosen = if (filteredPool.size >= 20) {
            filteredPool.shuffled(rng).take(20)
        } else {
            // Keep all matching questions first, top up with remaining unique pool MCQs
            val usedIds = filteredPool.map { it.id }.toSet()
            (filteredPool.shuffled(rng) + fullPool.filter { it.id !in usedIds }.shuffled(rng)).take(20)
        }
        val numStr = testNumber.toString().padStart(2, '0')
        val label = when {
            hi && upper == "CHEMISTRY" -> "रसायन मॉक टेस्ट $numStr"
            hi && upper == "PHYSICS" -> "भौतिक मॉक टेस्ट $numStr"
            hi -> "जीव विज्ञान मॉक टेस्ट $numStr"
            upper == "CHEMISTRY" -> "Chemistry Mock Test $numStr"
            upper == "PHYSICS" -> "Physics Mock Test $numStr"
            else -> "Biology Mock Test $numStr"
        }
        startQuiz(label, chosen, timedMinutes = 20)
    }

    fun mockTestBestScore(subject: String, testNumber: Int): Int? {
        val numStr = testNumber.toString().padStart(2, '0')
        val upper = subject.uppercase()
        val enPrefix = when (upper) {
            "CHEMISTRY" -> "Chemistry Mock Test $numStr"
            "PHYSICS" -> "Physics Mock Test $numStr"
            else -> "Biology Mock Test $numStr"
        }
        val hiPrefix = when (upper) {
            "CHEMISTRY" -> "रसायन मॉक टेस्ट $numStr"
            "PHYSICS" -> "भौतिक मॉक टेस्ट $numStr"
            else -> "जीव विज्ञान मॉक टेस्ट $numStr"
        }
        return _stats.value.testResults
            .filter { it.title == enPrefix || it.title == hiPrefix }
            .maxOfOrNull { it.accuracyPercent }
    }
}
