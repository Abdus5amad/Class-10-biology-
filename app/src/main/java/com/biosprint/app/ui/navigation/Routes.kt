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
    const val PRO = "pro"
    const val PYQ_BANK = "pyq_bank"
    const val DEFINITIONS = "definitions"
    const val DIAGRAMS = "diagrams"
    const val MEMORY_TRICKS = "memory_tricks"
    const val HANDWRITTEN_NOTES = "handwritten_notes"
    const val HANDWRITTEN_NOTES_CHAPTER = "handwritten_notes/{subject}/{chapterId}"
    const val OMR_PRACTICE = "omr_practice"
    const val FORMULA_BANK = "formula_bank"

    // Chemistry subject routes
    const val CHEMISTRY_HOME = "chemistry_home"
    const val CHEMISTRY_CHAPTER = "chemistry_chapter/{chapterId}"
    const val CHEMISTRY_TOPIC = "chemistry_topic/{topicId}"
    const val CHEMISTRY_BANK = "chemistry_bank"
    const val CHEMISTRY_DEFINITIONS = "chemistry_definitions"
    const val CHEMISTRY_TRICKS = "chemistry_tricks"
    const val CHEMISTRY_DIAGRAMS = "chemistry_diagrams"

    // Physics subject routes
    const val PHYSICS_HOME = "physics_home"
    const val PHYSICS_CHAPTER = "physics_chapter/{chapterId}"
    const val PHYSICS_TOPIC = "physics_topic/{topicId}"
    const val PHYSICS_BANK = "physics_bank"
    const val PHYSICS_FORMULAS = "physics_formulas"
    const val PHYSICS_NUMERICALS = "physics_numericals"
    const val PHYSICS_DEFINITIONS = "physics_definitions"
    const val PHYSICS_TRICKS = "physics_tricks"
    const val PHYSICS_DIAGRAMS = "physics_diagrams"

    // AI Science Suite routes
    const val AI_HUB = "ai_hub"
    const val AI_TUTOR = "ai_tutor"
    const val AI_SOLVER = "ai_solver"
    const val AI_PLANNER = "ai_planner"
    const val AI_EVALUATOR = "ai_evaluator"

    fun chapterDetail(chapterId: String) = "chapter/$chapterId"
    fun topicDetail(topicId: String) = "topic/$topicId"
    fun chemistryChapter(chapterId: String) = "chemistry_chapter/$chapterId"
    fun chemistryTopic(topicId: String) = "chemistry_topic/$topicId"
    fun physicsChapter(chapterId: String) = "physics_chapter/$chapterId"
    fun physicsTopic(topicId: String) = "physics_topic/$topicId"
    fun handwrittenNotesChapter(subject: String, chapterId: String) = "handwritten_notes/$subject/$chapterId"
}
