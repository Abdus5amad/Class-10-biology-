package com.biosprint.app.data.local

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.biosprint.app.data.model.FlashcardProgress
import com.biosprint.app.data.model.StudyStats
import com.biosprint.app.data.model.TestResultRecord
import com.biosprint.app.data.model.UserSettings
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class BioSprintDatabase(context: Context) :
    SQLiteOpenHelper(context, DB_NAME, null, DB_VERSION) {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE topic_progress (
                topic_id TEXT PRIMARY KEY,
                is_completed INTEGER DEFAULT 0,
                is_bookmarked INTEGER DEFAULT 0,
                last_opened_at INTEGER DEFAULT 0
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE question_flags (
                question_id TEXT PRIMARY KEY,
                is_mistake INTEGER DEFAULT 0,
                is_saved INTEGER DEFAULT 0,
                updated_at INTEGER DEFAULT 0
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE flashcard_progress (
                card_id TEXT PRIMARY KEY,
                status TEXT DEFAULT 'NEW',
                ease_count INTEGER DEFAULT 0,
                next_review_millis INTEGER DEFAULT 0,
                is_bookmarked INTEGER DEFAULT 0
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE test_results (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                title TEXT,
                total_questions INTEGER,
                correct_count INTEGER,
                wrong_count INTEGER,
                time_taken_seconds INTEGER,
                weak_topics TEXT,
                timestamp INTEGER
            )
            """.trimIndent()
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        // Future migrations go here
    }

    fun getSettings(): UserSettings = UserSettings(
        studentName = prefs.getString("student_name", "Student") ?: "Student",
        selectedBoard = prefs.getString("selected_board", "CBSE (NCERT)") ?: "CBSE (NCERT)",
        dailyGoalMinutes = prefs.getInt("daily_goal_minutes", 20),
        themeMode = prefs.getString("theme_mode", "DARK") ?: "DARK",
        onboardingCompleted = prefs.getBoolean("onboarding_completed", false),
        dailyFlashcardTarget = prefs.getInt("daily_flashcard_target", 10),
        autoResumeLastTopic = prefs.getBoolean("auto_resume_last_topic", true),
        readingTextSize = prefs.getInt("reading_text_size", 1),
        diagramZoomHint = prefs.getBoolean("diagram_zoom_hint", true),
        remindersEnabled = prefs.getBoolean("reminders_enabled", false),
        flashcardRemindersEnabled = prefs.getBoolean("flashcard_reminders_enabled", false),
        streakNotificationsEnabled = prefs.getBoolean("streak_notifications_enabled", true),
        goalNotificationsEnabled = prefs.getBoolean("goal_notifications_enabled", true),
        reminderHour = prefs.getInt("reminder_hour", 18),
        reminderMinute = prefs.getInt("reminder_minute", 0),
        defaultStartTab = prefs.getString("default_start_tab", "HOME") ?: "HOME",
        language = prefs.getString("app_language", "English") ?: "English",
        preparationLevel = prefs.getString("preparation_level", "Regular Student") ?: "Regular Student",
        studyPriorities = prefs.getString("study_priorities", "Quick Notes,Previous Year Questions") ?: "Quick Notes,Previous Year Questions",
        selectedSubject = prefs.getString("selected_subject", "BIOLOGY") ?: "BIOLOGY"
    )

    fun saveSettings(settings: UserSettings) {
        prefs.edit()
            .putString("student_name", settings.studentName.ifBlank { "Student" })
            .putString("selected_board", settings.selectedBoard)
            .putInt("daily_goal_minutes", settings.dailyGoalMinutes.coerceIn(5, 180))
            .putString("theme_mode", settings.themeMode)
            .putBoolean("onboarding_completed", settings.onboardingCompleted)
            .putInt("daily_flashcard_target", settings.dailyFlashcardTarget.coerceIn(5, 100))
            .putBoolean("auto_resume_last_topic", settings.autoResumeLastTopic)
            .putInt("reading_text_size", settings.readingTextSize.coerceIn(0, 2))
            .putBoolean("diagram_zoom_hint", settings.diagramZoomHint)
            .putBoolean("reminders_enabled", settings.remindersEnabled)
            .putBoolean("flashcard_reminders_enabled", settings.flashcardRemindersEnabled)
            .putBoolean("streak_notifications_enabled", settings.streakNotificationsEnabled)
            .putBoolean("goal_notifications_enabled", settings.goalNotificationsEnabled)
            .putInt("reminder_hour", settings.reminderHour.coerceIn(0, 23))
            .putInt("reminder_minute", settings.reminderMinute.coerceIn(0, 59))
            .putString("default_start_tab", settings.defaultStartTab)
            .putString("app_language", settings.language)
            .putString("preparation_level", settings.preparationLevel)
            .putString("study_priorities", settings.studyPriorities)
            .putString("selected_subject", settings.selectedSubject)
            .apply()
    }

    private fun todayKey(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    private fun updateStreak() {
        val today = todayKey()
        val lastDay = prefs.getString("last_study_day", null)
        var streak = prefs.getInt("streak_days", 0)
        if (lastDay == null) {
            streak = 1
        } else if (lastDay != today) {
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val diffDays = try {
                val d1 = sdf.parse(lastDay)?.time ?: 0L
                val d2 = sdf.parse(today)?.time ?: 0L
                ((d2 - d1) / (1000L * 60 * 60 * 24)).toInt()
            } catch (_: Exception) {
                1
            }
            streak = if (diffDays == 1) streak + 1 else 1
            prefs.edit().putLong("today_study_seconds", 0L).apply()
        }
        prefs.edit()
            .putString("last_study_day", today)
            .putInt("streak_days", streak.coerceAtLeast(1))
            .apply()
    }

    fun addStudySeconds(seconds: Long) {
        if (seconds <= 0) return
        updateStreak()
        val total = prefs.getLong("total_study_seconds", 0L) + seconds
        val today = prefs.getLong("today_study_seconds", 0L) + seconds
        prefs.edit()
            .putLong("total_study_seconds", total)
            .putLong("today_study_seconds", today)
            .apply()
    }

    fun markTopicOpened(topicId: String) {
        updateStreak()
        val db = writableDatabase
        val existing = db.rawQuery(
            "SELECT is_completed, is_bookmarked FROM topic_progress WHERE topic_id = ?",
            arrayOf(topicId)
        )
        val completed = if (existing.moveToFirst()) existing.getInt(0) else 0
        val bookmarked = if (existing.count > 0) existing.getInt(1) else 0
        existing.close()

        val cv = ContentValues().apply {
            put("topic_id", topicId)
            put("is_completed", completed)
            put("is_bookmarked", bookmarked)
            put("last_opened_at", System.currentTimeMillis())
        }
        db.insertWithOnConflict("topic_progress", null, cv, SQLiteDatabase.CONFLICT_REPLACE)
        prefs.edit().putString("last_topic_id", topicId).apply()
    }

    fun setTopicCompleted(topicId: String, completed: Boolean) {
        updateStreak()
        val db = writableDatabase
        val existing = db.rawQuery(
            "SELECT is_bookmarked, last_opened_at FROM topic_progress WHERE topic_id = ?",
            arrayOf(topicId)
        )
        val bookmarked = if (existing.moveToFirst()) existing.getInt(0) else 0
        val lastOpened = if (existing.count > 0) existing.getLong(1) else System.currentTimeMillis()
        existing.close()

        val cv = ContentValues().apply {
            put("topic_id", topicId)
            put("is_completed", if (completed) 1 else 0)
            put("is_bookmarked", bookmarked)
            put("last_opened_at", lastOpened)
        }
        db.insertWithOnConflict("topic_progress", null, cv, SQLiteDatabase.CONFLICT_REPLACE)
    }

    fun setTopicBookmarked(topicId: String, bookmarked: Boolean) {
        val db = writableDatabase
        val existing = db.rawQuery(
            "SELECT is_completed, last_opened_at FROM topic_progress WHERE topic_id = ?",
            arrayOf(topicId)
        )
        val completed = if (existing.moveToFirst()) existing.getInt(0) else 0
        val lastOpened = if (existing.count > 0) existing.getLong(1) else 0L
        existing.close()

        val cv = ContentValues().apply {
            put("topic_id", topicId)
            put("is_completed", completed)
            put("is_bookmarked", if (bookmarked) 1 else 0)
            put("last_opened_at", lastOpened)
        }
        db.insertWithOnConflict("topic_progress", null, cv, SQLiteDatabase.CONFLICT_REPLACE)
    }

    fun recordQuestionAttempt(questionId: String, isCorrect: Boolean) {
        updateStreak()
        val attempted = prefs.getInt("total_q_attempted", 0) + 1
        val correct = prefs.getInt("total_q_correct", 0) + if (isCorrect) 1 else 0
        prefs.edit()
            .putInt("total_q_attempted", attempted)
            .putInt("total_q_correct", correct)
            .apply()

        val db = writableDatabase
        val existing = db.rawQuery(
            "SELECT is_saved FROM question_flags WHERE question_id = ?",
            arrayOf(questionId)
        )
        val saved = if (existing.moveToFirst()) existing.getInt(0) else 0
        existing.close()

        val cv = ContentValues().apply {
            put("question_id", questionId)
            put("is_mistake", if (isCorrect) 0 else 1)
            put("is_saved", saved)
            put("updated_at", System.currentTimeMillis())
        }
        db.insertWithOnConflict("question_flags", null, cv, SQLiteDatabase.CONFLICT_REPLACE)
    }

    fun toggleSavedQuestion(questionId: String) {
        val db = writableDatabase
        val existing = db.rawQuery(
            "SELECT is_mistake, is_saved FROM question_flags WHERE question_id = ?",
            arrayOf(questionId)
        )
        val mistake = if (existing.moveToFirst()) existing.getInt(0) else 0
        val saved = if (existing.count > 0) existing.getInt(1) else 0
        existing.close()

        val cv = ContentValues().apply {
            put("question_id", questionId)
            put("is_mistake", mistake)
            put("is_saved", if (saved == 1) 0 else 1)
            put("updated_at", System.currentTimeMillis())
        }
        db.insertWithOnConflict("question_flags", null, cv, SQLiteDatabase.CONFLICT_REPLACE)
    }

    fun clearMistakeQuestion(questionId: String) {
        val db = writableDatabase
        val existing = db.rawQuery(
            "SELECT is_saved FROM question_flags WHERE question_id = ?",
            arrayOf(questionId)
        )
        val saved = if (existing.moveToFirst()) existing.getInt(0) else 0
        existing.close()

        val cv = ContentValues().apply {
            put("question_id", questionId)
            put("is_mistake", 0)
            put("is_saved", saved)
            put("updated_at", System.currentTimeMillis())
        }
        db.insertWithOnConflict("question_flags", null, cv, SQLiteDatabase.CONFLICT_REPLACE)
    }

    fun updateFlashcardProgress(cardId: String, knowIt: Boolean) {
        updateStreak()
        val db = writableDatabase
        val existing = db.rawQuery(
            "SELECT ease_count, is_bookmarked FROM flashcard_progress WHERE card_id = ?",
            arrayOf(cardId)
        )
        val oldEase = if (existing.moveToFirst()) existing.getInt(0) else 0
        val bookmarked = if (existing.count > 0) existing.getInt(1) else 0
        existing.close()

        val newEase = if (knowIt) oldEase + 1 else 0
        val status = if (knowIt) "MASTERED" else "LEARNING"
        // Simple spaced repetition interval: 1 day, 3 days, 7 days, 14 days...
        val intervalDays = when {
            !knowIt -> 0L
            newEase == 1 -> 1L
            newEase == 2 -> 3L
            newEase == 3 -> 7L
            else -> 14L
        }
        val nextReview = System.currentTimeMillis() + intervalDays * 24L * 60L * 60L * 1000L

        val cv = ContentValues().apply {
            put("card_id", cardId)
            put("status", status)
            put("ease_count", newEase)
            put("next_review_millis", nextReview)
            put("is_bookmarked", bookmarked)
        }
        db.insertWithOnConflict("flashcard_progress", null, cv, SQLiteDatabase.CONFLICT_REPLACE)
    }

    fun toggleFlashcardBookmark(cardId: String) {
        val db = writableDatabase
        val existing = db.rawQuery(
            "SELECT status, ease_count, next_review_millis, is_bookmarked FROM flashcard_progress WHERE card_id = ?",
            arrayOf(cardId)
        )
        val status = if (existing.moveToFirst()) existing.getString(0) else "NEW"
        val ease = if (existing.count > 0) existing.getInt(1) else 0
        val next = if (existing.count > 0) existing.getLong(2) else 0L
        val bookmarked = if (existing.count > 0) existing.getInt(3) else 0
        existing.close()

        val cv = ContentValues().apply {
            put("card_id", cardId)
            put("status", status)
            put("ease_count", ease)
            put("next_review_millis", next)
            put("is_bookmarked", if (bookmarked == 1) 0 else 1)
        }
        db.insertWithOnConflict("flashcard_progress", null, cv, SQLiteDatabase.CONFLICT_REPLACE)
    }

    fun saveTestResult(result: TestResultRecord) {
        updateStreak()
        val cv = ContentValues().apply {
            put("title", result.title)
            put("total_questions", result.totalQuestions)
            put("correct_count", result.correctCount)
            put("wrong_count", result.wrongCount)
            put("time_taken_seconds", result.timeTakenSeconds)
            put("weak_topics", result.weakTopics.joinToString("||"))
            put("timestamp", result.timestamp)
        }
        writableDatabase.insert("test_results", null, cv)
    }

    fun loadStudyStats(): StudyStats {
        val db = readableDatabase
        val completed = mutableSetOf<String>()
        val bookmarked = mutableSetOf<String>()
        val recents = mutableListOf<String>()

        db.rawQuery(
            "SELECT topic_id, is_completed, is_bookmarked, last_opened_at FROM topic_progress ORDER BY last_opened_at DESC",
            null
        ).use { c ->
            while (c.moveToNext()) {
                val id = c.getString(0)
                if (c.getInt(1) == 1) completed.add(id)
                if (c.getInt(2) == 1) bookmarked.add(id)
                if (c.getLong(3) > 0L && recents.size < 8) recents.add(id)
            }
        }

        val mistakes = mutableSetOf<String>()
        val savedQuestions = mutableSetOf<String>()
        db.rawQuery("SELECT question_id, is_mistake, is_saved FROM question_flags", null).use { c ->
            while (c.moveToNext()) {
                val qid = c.getString(0)
                if (c.getInt(1) == 1) mistakes.add(qid)
                if (c.getInt(2) == 1) savedQuestions.add(qid)
            }
        }

        val flashcards = mutableMapOf<String, FlashcardProgress>()
        db.rawQuery(
            "SELECT card_id, status, ease_count, next_review_millis, is_bookmarked FROM flashcard_progress",
            null
        ).use { c ->
            while (c.moveToNext()) {
                val id = c.getString(0)
                flashcards[id] = FlashcardProgress(
                    cardId = id,
                    status = c.getString(1) ?: "NEW",
                    easeCount = c.getInt(2),
                    nextReviewMillis = c.getLong(3),
                    isBookmarked = c.getInt(4) == 1
                )
            }
        }

        val tests = mutableListOf<TestResultRecord>()
        db.rawQuery(
            "SELECT id, title, total_questions, correct_count, wrong_count, time_taken_seconds, weak_topics, timestamp FROM test_results ORDER BY timestamp DESC LIMIT 25",
            null
        ).use { c ->
            while (c.moveToNext()) {
                val weakRaw = c.getString(6) ?: ""
                tests.add(
                    TestResultRecord(
                        id = c.getLong(0),
                        title = c.getString(1) ?: "",
                        totalQuestions = c.getInt(2),
                        correctCount = c.getInt(3),
                        wrongCount = c.getInt(4),
                        timeTakenSeconds = c.getInt(5),
                        weakTopics = if (weakRaw.isBlank()) emptyList() else weakRaw.split("||"),
                        timestamp = c.getLong(7)
                    )
                )
            }
        }

        val today = todayKey()
        val lastDay = prefs.getString("last_study_day", null)
        val todaySecs = if (lastDay == today) prefs.getLong("today_study_seconds", 0L) else 0L

        return StudyStats(
            completedTopicIds = completed,
            bookmarkedTopicIds = bookmarked,
            mistakeQuestionIds = mistakes,
            savedQuestionIds = savedQuestions,
            flashcardProgress = flashcards,
            recentTopicIds = recents,
            testResults = tests,
            totalQuestionsAttempted = prefs.getInt("total_q_attempted", 0),
            totalCorrectAnswers = prefs.getInt("total_q_correct", 0),
            totalStudySeconds = prefs.getLong("total_study_seconds", 0L),
            todayStudySeconds = todaySecs,
            currentStreakDays = prefs.getInt("streak_days", 1).coerceAtLeast(1),
            lastStudyTopicId = prefs.getString("last_topic_id", null)
        )
    }

    fun resetAllProgress() {
        val db = writableDatabase
        db.delete("topic_progress", null, null)
        db.delete("question_flags", null, null)
        db.delete("flashcard_progress", null, null)
        db.delete("test_results", null, null)
        val settings = getSettings()
        prefs.edit().clear().apply()
        saveSettings(settings)
    }

    companion object {
        private const val DB_NAME = "biosprint_local.db"
        private const val DB_VERSION = 1
        private const val PREFS_NAME = "biosprint_prefs"
    }
}
