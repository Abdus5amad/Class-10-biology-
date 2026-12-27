package com.biosprint.app.ui.navigation

object Routes {
    const val SPLASH = "splash"
    const val ONBOARDING = "onboarding"
    const val HOME = "home"
    const val QUICK_NOTES = "quick_notes"
    const val FLASHCARDS = "flashcards"
    const val PRACTICE = "practice"
    const val PROFILE = "profile"

    const val CHAPTER_DETAIL = "chapter/{chapterId}"
    const val TOPIC_DETAIL = "topic/{topicId}"
    const val FLASHCARD_STUDY = "flashcard_study"
    const val QUIZ_PLAYER = "quiz_player"
    const val EXAM_BOOSTER = "exam_booster"
    const val SETTINGS = "settings"
    const val ABOUT = "about"
    const val PYQ_BANK = "pyq_bank"
    const val DEFINITIONS = "definitions"
    const val DIAGRAMS = "diagrams"
    const val MEMORY_TRICKS = "memory_tricks"

    fun chapterDetail(chapterId: String) = "chapter/$chapterId"
    fun topicDetail(topicId: String) = "topic/$topicId"
}
