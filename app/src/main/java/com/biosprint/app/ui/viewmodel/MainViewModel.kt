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

    fun getChapter(id: String): Chapter? = repository.getChapter(id)
    fun getTopicsForChapter(chapterId: String): List<Topic> = repository.getTopicsForChapter(chapterId)
    fun getTopic(id: String): Topic? = repository.getTopic(id)
    fun getFlashcardsForChapter(chapterId: String): List<Flashcard> = repository.getFlashcardsForChapter(chapterId)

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
        val ch = getChapter(chapterId) ?: return
        val qs = repository.getQuestionsForChapter(chapterId).filter { it.options.isNotEmpty() }.shuffled()
        val chosen = if (qs.size > 12) qs.take(12) else qs
        startQuiz("${ch.number}: ${ch.title}", chosen, timedMinutes)
    }

    fun startFullMockTest() {
        val mcqs = allQuestions.filter { it.options.isNotEmpty() }.shuffled().take(20)
        startQuiz("Full Syllabus Mock Test", mcqs, timedMinutes = 20)
    }

    fun startMistakeReviewQuiz() {
        val ids = _stats.value.mistakeQuestionIds
        val qs = allQuestions.filter { it.id in ids }
        startQuiz("Mistake Notebook Review", qs, timedMinutes = 0)
    }

    fun startRandomPracticeQuiz(count: Int = 15) {
        val qs = allQuestions.filter { it.options.isNotEmpty() }.shuffled().take(count)
        startQuiz("Random Practice", qs, timedMinutes = 0)
    }

    fun startTopicQuiz(topicId: String) {
        val topic = getTopic(topicId) ?: return
        val qs = topic.questions.filter { it.options.isNotEmpty() }.ifEmpty { topic.questions }
        startQuiz(topic.title, qs, timedMinutes = 0)
    }

    fun buildProgressExportText(): String {
        val s = _stats.value
        val st = _settings.value
        val mins = s.totalStudySeconds / 60L
        return buildString {
            appendLine("BioSprint Study Progress Report")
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
        val ch = chemistryRepository.getChapter(chapterId) ?: return
        val qs = chemistryRepository.getQuestionsForChapter(chapterId).shuffled()
        startQuiz("${ch.number}: ${ch.title}", qs, timedMinutes = 10)
    }

    fun startChemistryFullMockTest() {
        val qs = chemistryRepository.getAllMcqs().shuffled().take(20)
        startQuiz("Chemistry Full Mock Test", qs, timedMinutes = 20)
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
        val ch = physicsRepository.getChapter(chapterId) ?: return
        val qs = physicsRepository.getQuestionsForChapter(chapterId).shuffled()
        startQuiz("${ch.number}: ${ch.title}", qs, timedMinutes = 10)
    }

    fun startPhysicsFullMockTest() {
        val qs = physicsRepository.getAllMcqs().shuffled().take(20)
        startQuiz("Physics Full Mock Test", qs, timedMinutes = 20)
    }

    fun startFullScienceMockTest() {
        val bio = allQuestions.filter { it.options.isNotEmpty() }.shuffled().take(8)
        val chem = chemistryRepository.getAllMcqs().shuffled().take(6)
        val phys = physicsRepository.getAllMcqs().shuffled().take(6)
        startQuiz("Full Class 10 Science Mock Test", (bio + chem + phys).shuffled(), timedMinutes = 25)
    }
}
