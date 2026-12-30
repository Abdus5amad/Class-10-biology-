package com.biosprint.app.data.ai

import com.biosprint.app.ui.viewmodel.MainViewModel
import java.util.Locale

data class AiTutorReply(
    val subject: String,
    val title: String,
    val body: String,
    val formulaOrTip: String? = null,
    val modeLabel: String = "100% OFFLINE",
    val sourceNote: String = "Verified from SciSprint NCERT offline pack",
    val isGreeting: Boolean = false,
    val confidence: MatchConfidence = MatchConfidence.VERIFIED,
    val relatedQuestions: List<String> = emptyList(),
    val structured: StructuredTutorAnswer? = null,
    val chapterName: String? = null
)

data class TutorConversationContext(
    val lastSubject: String? = null,
    val lastTitle: String? = null,
    val lastIntro: String? = null,
    val lastNotes: List<String> = emptyList(),
    val lastFormulaOrTip: String? = null,
    val lastExample: String? = null
)

data class NumericalSolution(
    val title: String,
    val given: String,
    val required: String,
    val formula: String,
    val substitution: String,
    val result: String,
    val unitNote: String
)

data class StudyPlanTask(
    val id: String,
    val subject: String,
    val title: String,
    val subtitle: String,
    val minutes: Int
)

data class AnswerEvaluation(
    val estimatedLabel: String,
    val matchedKeywords: List<String>,
    val missingKeywords: List<String>,
    val feedback: String
)

/**
 * Facade for SciSprint's 100% Offline Science tools:
 * - Delegates all Science Tutor questions to [OfflineTutorEngine] (zero network dependency).
 * - Houses deterministic Physics numerical solver, local study planner, and keyword evaluator.
 */
object BioSprintAiEngine {

    @Volatile
    private var cachedEngine: OfflineTutorEngine? = null

    fun getOfflineEngine(viewModel: MainViewModel): OfflineTutorEngine {
        return cachedEngine ?: synchronized(this) {
            cachedEngine ?: OfflineTutorEngine(
                OfflineKnowledgeRepository.fromViewModel(viewModel)
            ).also { cachedEngine = it }
        }
    }

    fun askTutor(
        query: String,
        preferredSubject: String,
        explainLikeIm10: Boolean,
        isHindi: Boolean,
        viewModel: MainViewModel,
        context: TutorConversationContext = TutorConversationContext(),
        responseMode: String = "SIMPLE",
        chapterFilter: String? = null
    ): Pair<AiTutorReply, TutorConversationContext> {
        val effectiveMode = if (explainLikeIm10) "ELI10" else responseMode
        return getOfflineEngine(viewModel).ask(
            query = query,
            preferredSubject = preferredSubject,
            chapterFilter = chapterFilter,
            responseMode = effectiveMode,
            isHindi = isHindi,
            context = context
        )
    }

    fun searchTopics(
        query: String,
        preferredSubject: String,
        isHindi: Boolean,
        viewModel: MainViewModel,
        limit: Int = 6,
        chapterFilter: String? = null
    ): List<Pair<String, String>> =
        getOfflineEngine(viewModel).searchSuggestions(
            query = query,
            preferredSubject = preferredSubject,
            chapterFilter = chapterFilter,
            isHindi = isHindi,
            limit = limit
        )

    /**
     * Deterministic Physics Numerical Solver.
     */
    fun solveDeterministic(mode: String, val1Raw: String, val2Raw: String): NumericalSolution? {
        val a = val1Raw.trim().toDoubleOrNull() ?: return null
        val b = val2Raw.trim().toDoubleOrNull() ?: return null
        return when (mode) {
            "OHM_I" -> {
                if (b == 0.0) return null
                NumericalSolution("Ohm's Law — Find Current (I)", "V = ${fmt(a)} V, R = ${fmt(b)} Ω", "Electric Current (I)", "I = V / R", "I = ${fmt(a)} / ${fmt(b)}", "I = ${fmt(a / b)} A", "SI unit: Ampere (A)")
            }
            "OHM_V" -> NumericalSolution("Ohm's Law — Find Voltage (V)", "I = ${fmt(a)} A, R = ${fmt(b)} Ω", "Potential Difference (V)", "V = I × R", "V = ${fmt(a)} × ${fmt(b)}", "V = ${fmt(a * b)} V", "SI unit: Volt (V)")
            "POWER" -> NumericalSolution("Electric Power (P = V × I)", "V = ${fmt(a)} V, I = ${fmt(b)} A", "Electric Power (P)", "P = V × I", "P = ${fmt(a)} × ${fmt(b)}", "P = ${fmt(a * b)} W", "SI unit: Watt (W)")
            "CURRENT_Q" -> {
                if (b == 0.0) return null
                NumericalSolution("Current from Charge (I = Q / t)", "Q = ${fmt(a)} C, t = ${fmt(b)} s", "Electric Current (I)", "I = Q / t", "I = ${fmt(a)} / ${fmt(b)}", "I = ${fmt(a / b)} A", "SI unit: Ampere (A)")
            }
            "MIRROR_V" -> {
                if (a == 0.0 || b == 0.0) return null
                val invV = (1.0 / a) - (1.0 / b)
                if (kotlin.math.abs(invV) < 1e-9) return null
                NumericalSolution("Mirror Formula — Find v", "f = ${fmt(a)} cm, u = ${fmt(b)} cm", "Image Distance (v)", "1/v = 1/f - 1/u", "1/v = 1/${fmt(a)} - 1/${fmt(b)} = ${fmt(invV)}", "v = ${fmt(1.0 / invV)} cm", "Use negative f for concave mirror, negative u always.")
            }
            "LENS_V" -> {
                if (a == 0.0 || b == 0.0) return null
                val invV = (1.0 / a) + (1.0 / b)
                if (kotlin.math.abs(invV) < 1e-9) return null
                NumericalSolution("Lens Formula — Find v", "f = ${fmt(a)} cm, u = ${fmt(b)} cm", "Image Distance (v)", "1/v = 1/f + 1/u", "1/v = 1/${fmt(a)} + 1/${fmt(b)} = ${fmt(invV)}", "v = ${fmt(1.0 / invV)} cm", "Use positive f for convex lens, negative f for concave lens.")
            }
            else -> null
        }
    }

    fun buildDailyPlan(viewModel: MainViewModel): List<StudyPlanTask> {
        val goalMins = viewModel.settings.value.dailyGoalMinutes
        val stats = viewModel.stats.value
        val bioPct = viewModel.biologyCompletionPercent()
        val chemPct = viewModel.chemistryCompletionPercent()
        val physPct = viewModel.physicsCompletionPercent()
        return listOf(
            StudyPlanTask("plan_bio", "Biology", "Revise 1 Biology topic", "Progress: $bioPct% · Mistakes: ${stats.mistakeQuestionIds.size}", (goalMins / 4).coerceAtLeast(5)),
            StudyPlanTask("plan_chem", "Chemistry", "Solve 10 Chemistry bank questions", "Progress: $chemPct% · Focus on equations", (goalMins / 4).coerceAtLeast(5)),
            StudyPlanTask("plan_phys", "Physics", "Practise 3 Physics numericals", "Progress: $physPct% · Ohm's law & optics", (goalMins / 4).coerceAtLeast(5)),
            StudyPlanTask("plan_cards", "Revision", "Review ${viewModel.settings.value.dailyFlashcardTarget} flashcards", "Difficult cards: ${stats.difficultFlashcardIds.size}", (goalMins / 4).coerceAtLeast(5))
        )
    }

    fun evaluateAnswer(studentAnswer: String, expectedKeywords: List<String>): AnswerEvaluation {
        val clean = studentAnswer.trim().lowercase(Locale.US)
        val matched = expectedKeywords.filter { clean.contains(it.lowercase(Locale.US)) }
        val missing = expectedKeywords.filterNot { clean.contains(it.lowercase(Locale.US)) }
        val ratio = if (expectedKeywords.isEmpty()) 0f else matched.size.toFloat() / expectedKeywords.size.toFloat()
        val label = when {
            clean.length < 10 -> "Too short — add more detail"
            ratio >= 0.75f -> "Strong Answer (estimated)"
            ratio >= 0.4f -> "Good Start — add missing terms (estimated)"
            else -> "Needs Key Concepts (estimated)"
        }
        val feedback = if (missing.isEmpty()) "Great work! You covered all core NCERT keywords."
        else "Try adding these NCERT keywords: ${missing.joinToString(", ")}."
        return AnswerEvaluation(label, matched, missing, feedback)
    }

    private fun fmt(v: Double): String =
        if (v == v.toLong().toDouble()) v.toLong().toString() else String.format(Locale.US, "%.2f", v)
}
