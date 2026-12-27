package com.biosprint.app.data.model

data class Chapter(
    val id: String,
    val number: String,
    val title: String,
    val subtitle: String,
    val assetFile: String,
    val topicCount: Int,
    val estimatedMinutes: Int,
    val accentColor: String,
    val ncertUnit: String,
    val keyDiagramIds: List<String>,
    val onePageSummary: List<String>
)

data class DefinitionItem(
    val term: String,
    val definition: String
)

data class PracticeQuestion(
    val id: String,
    val type: String, // MCQ, FILL_BLANK, SHORT_ANSWER, CONCEPTUAL, APPLICATION
    val difficulty: String, // Easy, Medium
    val prompt: String,
    val options: List<String>,
    val answer: String,
    val explanation: String,
    val chapterId: String = "",
    val topicId: String = "",
    val topicTitle: String = ""
)

data class Topic(
    val id: String,
    val chapterId: String,
    val order: Int,
    val title: String,
    val readingTime: String,
    val difficulty: String,
    val intro: String,
    val notes: List<String>,
    val conceptExplanation: String,
    val diagramId: String,
    val diagramTitle: String,
    val diagramCaption: String,
    val definitions: List<DefinitionItem>,
    val terminology: List<String>,
    val dailyExamples: List<String>,
    val examPoints: List<String>,
    val commonMistakes: List<String>,
    val questions: List<PracticeQuestion>
)

data class Flashcard(
    val id: String,
    val chapterId: String,
    val topicId: String,
    val front: String,
    val back: String
)

data class FlashcardProgress(
    val cardId: String,
    val status: String, // NEW, LEARNING, MASTERED
    val easeCount: Int,
    val nextReviewMillis: Long,
    val isBookmarked: Boolean
)

data class DifferenceTable(
    val id: String,
    val chapterId: String,
    val title: String,
    val leftHeader: String,
    val rightHeader: String,
    val rows: List<List<String>>
)

data class BoosterDefinition(
    val term: String,
    val chapter: String,
    val definition: String
)

data class BoosterQuestion(
    val id: String,
    val chapter: String,
    val type: String,
    val tag: String,
    val question: String,
    val answer: String
)

data class ExamBoosterData(
    val differences: List<DifferenceTable>,
    val definitions: List<BoosterDefinition>,
    val importantQuestions: List<BoosterQuestion>
)

data class TestResultRecord(
    val id: Long = 0,
    val title: String,
    val totalQuestions: Int,
    val correctCount: Int,
    val wrongCount: Int,
    val timeTakenSeconds: Int,
    val weakTopics: List<String>,
    val timestamp: Long
) {
    val accuracyPercent: Int
        get() = if (totalQuestions == 0) 0 else ((correctCount * 100f) / totalQuestions).toInt()
}

data class UserSettings(
    val studentName: String = "Student",
    val selectedBoard: String = "CBSE (NCERT)",
    val dailyGoalMinutes: Int = 20,
    val themeMode: String = "DARK", // LIGHT, DARK, SYSTEM
    val onboardingCompleted: Boolean = false,
    val dailyFlashcardTarget: Int = 10,
    val autoResumeLastTopic: Boolean = true,
    val readingTextSize: Int = 1, // 0 = Small, 1 = Medium, 2 = Large
    val diagramZoomHint: Boolean = true,
    val remindersEnabled: Boolean = false,
    val flashcardRemindersEnabled: Boolean = false,
    val streakNotificationsEnabled: Boolean = true,
    val goalNotificationsEnabled: Boolean = true,
    val reminderHour: Int = 18,
    val reminderMinute: Int = 0,
    val defaultStartTab: String = "HOME",
    val language: String = "English",
    val preparationLevel: String = "Regular Student",
    val studyPriorities: String = "Quick Notes,Previous Year Questions",
    val selectedSubject: String = "BIOLOGY" // BIOLOGY or CHEMISTRY
)

data class StudyStats(
    val completedTopicIds: Set<String> = emptySet(),
    val bookmarkedTopicIds: Set<String> = emptySet(),
    val mistakeQuestionIds: Set<String> = emptySet(),
    val savedQuestionIds: Set<String> = emptySet(),
    val flashcardProgress: Map<String, FlashcardProgress> = emptyMap(),
    val recentTopicIds: List<String> = emptyList(),
    val testResults: List<TestResultRecord> = emptyList(),
    val totalQuestionsAttempted: Int = 0,
    val totalCorrectAnswers: Int = 0,
    val totalStudySeconds: Long = 0,
    val todayStudySeconds: Long = 0,
    val currentStreakDays: Int = 1,
    val lastStudyTopicId: String? = null
) {
    val overallAccuracy: Int
        get() = if (totalQuestionsAttempted == 0) 0 else ((totalCorrectAnswers * 100f) / totalQuestionsAttempted).toInt()

    val masteredFlashcardCount: Int
        get() = flashcardProgress.values.count { it.status == "MASTERED" }

    val difficultFlashcardIds: Set<String>
        get() = flashcardProgress.values.filter { it.status == "LEARNING" }.map { it.cardId }.toSet()

    val bookmarkedFlashcardIds: Set<String>
        get() = flashcardProgress.values.filter { it.isBookmarked }.map { it.cardId }.toSet()
}
