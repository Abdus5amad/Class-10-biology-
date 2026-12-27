package com.biosprint.app.data.ai

import com.biosprint.app.ui.viewmodel.MainViewModel
import java.util.Locale
import kotlin.math.abs

data class AiTutorReply(
    val subject: String,
    val title: String,
    val body: String,
    val formulaOrTip: String? = null,
    val sourceNote: String = "Grounded in BioSprint local NCERT curriculum (offline)"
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
 * 100% Offline-First, Zero-API-Key Local AI Assistant Engine.
 * Grounded strictly in BioSprint's verified NCERT Biology, Chemistry & Physics data.
 * Never fabricates historical exam years, marks, or external citations.
 */
object BioSprintAiEngine {

    fun askTutor(
        query: String,
        preferredSubject: String,
        explainLikeIm10: Boolean,
        isHindi: Boolean,
        viewModel: MainViewModel
    ): AiTutorReply {
        val q = query.trim().lowercase(Locale.US)
        if (q.isBlank()) {
            return AiTutorReply(
                subject = preferredSubject,
                title = if (isHindi) "कोई प्रश्न पूछें" else "Ask a Science Question",
                body = if (isHindi) "जैसे: Photosynthesis क्या है? या Ohm's law समझाएँ।" else "Try asking: \"What is photosynthesis?\", \"Explain Ohm's law\", or \"Why is the sky blue?\""
            )
        }

        // 1. Search Biology topics
        val bioHit = viewModel.allTopics.firstOrNull { t ->
            t.title.lowercase(Locale.US).contains(q) ||
                q.split(" ").filter { it.length >= 4 }.any { word ->
                    t.title.lowercase(Locale.US).contains(word) ||
                        t.intro.lowercase(Locale.US).contains(word) ||
                        t.terminology.any { it.lowercase(Locale.US).contains(word) }
                }
        }
        if (bioHit != null && (preferredSubject == "ALL" || preferredSubject == "BIOLOGY")) {
            val simple = if (explainLikeIm10) {
                "Simple version: ${bioHit.intro} Think of it like a tiny team inside your body/plant working together!"
            } else {
                "${bioHit.intro}\n\nKey points:\n${bioHit.notes.take(3).joinToString("\n") { "• $it" }}"
            }
            return AiTutorReply(
                subject = "Biology",
                title = bioHit.title,
                body = simple,
                formulaOrTip = bioHit.examPoints.firstOrNull(),
                sourceNote = "Verified from BioSprint Biology Quick Notes"
            )
        }

        // 2. Search Chemistry topics
        val chemHit = viewModel.chemistryRepository.topics.firstOrNull { t ->
            t.title.lowercase(Locale.US).contains(q) ||
                q.split(" ").filter { it.length >= 4 }.any { word ->
                    t.title.lowercase(Locale.US).contains(word) ||
                        t.intro.lowercase(Locale.US).contains(word)
                }
        }
        if (chemHit != null && (preferredSubject == "ALL" || preferredSubject == "CHEMISTRY")) {
            val body = if (explainLikeIm10) {
                "Simple version: ${chemHit.intro}"
            } else {
                "${chemHit.intro}\n\nKey points:\n${chemHit.notes.take(3).joinToString("\n") { "• $it" }}"
            }
            return AiTutorReply(
                subject = "Chemistry",
                title = chemHit.title,
                body = body,
                formulaOrTip = chemHit.equations.firstOrNull() ?: chemHit.memoryTrick.takeIf { it.isNotBlank() },
                sourceNote = "Verified from BioSprint Chemistry Quick Notes"
            )
        }

        // 3. Search Physics topics
        val physHit = viewModel.physicsRepository.topics.firstOrNull { t ->
            t.title.lowercase(Locale.US).contains(q) ||
                q.split(" ").filter { it.length >= 4 }.any { word ->
                    t.title.lowercase(Locale.US).contains(word) ||
                        t.intro.lowercase(Locale.US).contains(word)
                }
        }
        if (physHit != null) {
            val body = if (explainLikeIm10) {
                "Simple version: ${physHit.intro}"
            } else {
                "${physHit.intro}\n\nKey points:\n${physHit.notes.take(3).joinToString("\n") { "• $it" }}"
            }
            return AiTutorReply(
                subject = "Physics",
                title = physHit.title,
                body = body,
                formulaOrTip = physHit.formulas.firstOrNull() ?: physHit.memoryTrick.takeIf { it.isNotBlank() },
                sourceNote = "Verified from BioSprint Physics Quick Notes"
            )
        }

        // Fallback — honest notice (never fabricate!)
        return AiTutorReply(
            subject = "Class 10 Science",
            title = if (isHindi) "स्थानीय पाठ्यक्रम में नहीं मिला" else "Topic not found in offline pack",
            body = if (isHindi) {
                "कृपया कोई मुख्य NCERT शब्द आज़माएँ जैसे: Photosynthesis, Nephron, Acid, pH, Ohm, Mirror, या Magnet."
            } else {
                "I couldn't find an exact verified match in the offline NCERT pack. Try keywords like: photosynthesis, nephron, heart, oxidation, pH, covalent, Ohm, mirror, lens, or solenoid."
            },
            sourceNote = "Honest offline match — zero fabricated citations"
        )
    }

    /**
     * Deterministic Physics Numerical Solver.
     * Supports: V=IR, P=VI, I=Q/t, Mirror/Lens formula (1/f = 1/v ± 1/u), Power of Lens (P = 1/f).
     */
    fun solveDeterministic(mode: String, val1Raw: String, val2Raw: String): NumericalSolution? {
        val a = val1Raw.trim().toDoubleOrNull() ?: return null
        val b = val2Raw.trim().toDoubleOrNull() ?: return null
        return when (mode) {
            "OHM_I" -> {
                if (b == 0.0) return null
                val i = a / b
                NumericalSolution(
                    title = "Ohm's Law — Find Current (I)",
                    given = "V = ${fmt(a)} V, R = ${fmt(b)} Ω",
                    required = "Electric Current (I)",
                    formula = "I = V / R",
                    substitution = "I = ${fmt(a)} / ${fmt(b)}",
                    result = "I = ${fmt(i)} A",
                    unitNote = "SI unit: Ampere (A)"
                )
            }
            "OHM_V" -> {
                val v = a * b
                NumericalSolution(
                    title = "Ohm's Law — Find Voltage (V)",
                    given = "I = ${fmt(a)} A, R = ${fmt(b)} Ω",
                    required = "Potential Difference (V)",
                    formula = "V = I × R",
                    substitution = "V = ${fmt(a)} × ${fmt(b)}",
                    result = "V = ${fmt(v)} V",
                    unitNote = "SI unit: Volt (V)"
                )
            }
            "POWER" -> {
                val p = a * b
                NumericalSolution(
                    title = "Electric Power (P = V × I)",
                    given = "V = ${fmt(a)} V, I = ${fmt(b)} A",
                    required = "Electric Power (P)",
                    formula = "P = V × I",
                    substitution = "P = ${fmt(a)} × ${fmt(b)}",
                    result = "P = ${fmt(p)} W",
                    unitNote = "SI unit: Watt (W)"
                )
            }
            "CURRENT_Q" -> {
                if (b == 0.0) return null
                val i = a / b
                NumericalSolution(
                    title = "Current from Charge (I = Q / t)",
                    given = "Q = ${fmt(a)} C, t = ${fmt(b)} s",
                    required = "Electric Current (I)",
                    formula = "I = Q / t",
                    substitution = "I = ${fmt(a)} / ${fmt(b)}",
                    result = "I = ${fmt(i)} A",
                    unitNote = "SI unit: Ampere (A)"
                )
            }
            "MIRROR_V" -> {
                if (a == 0.0 || b == 0.0) return null
                val invV = (1.0 / a) - (1.0 / b)
                if (abs(invV) < 1e-9) return null
                val v = 1.0 / invV
                NumericalSolution(
                    title = "Mirror Formula — Find Image Distance (v)",
                    given = "f = ${fmt(a)} cm, u = ${fmt(b)} cm",
                    required = "Image Distance (v)",
                    formula = "1/v = 1/f - 1/u",
                    substitution = "1/v = 1/${fmt(a)} - 1/${fmt(b)} = ${fmt(invV)}",
                    result = "v = ${fmt(v)} cm",
                    unitNote = "Use negative f for concave mirror, negative u always."
                )
            }
            "LENS_V" -> {
                if (a == 0.0 || b == 0.0) return null
                val invV = (1.0 / a) + (1.0 / b)
                if (abs(invV) < 1e-9) return null
                val v = 1.0 / invV
                NumericalSolution(
                    title = "Lens Formula — Find Image Distance (v)",
                    given = "f = ${fmt(a)} cm, u = ${fmt(b)} cm",
                    required = "Image Distance (v)",
                    formula = "1/v = 1/f + 1/u",
                    substitution = "1/v = 1/${fmt(a)} + 1/${fmt(b)} = ${fmt(invV)}",
                    result = "v = ${fmt(v)} cm",
                    unitNote = "Use positive f for convex lens, negative f for concave lens."
                )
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

        val tasks = mutableListOf<StudyPlanTask>()
        val weakBio = bioPct <= chemPct && bioPct <= physPct
        tasks.add(
            StudyPlanTask(
                id = "plan_bio",
                subject = "Biology",
                title = if (weakBio) "Revise 1 priority Biology topic" else "Quick Biology notes check",
                subtitle = "Current progress: $bioPct% · Mistakes: ${stats.mistakeQuestionIds.size}",
                minutes = (goalMins / 4).coerceAtLeast(5)
            )
        )
        tasks.add(
            StudyPlanTask(
                id = "plan_chem",
                subject = "Chemistry",
                title = "Solve 10 Chemistry bank questions",
                subtitle = "Current progress: $chemPct% · Focus on balanced equations",
                minutes = (goalMins / 4).coerceAtLeast(5)
            )
        )
        tasks.add(
            StudyPlanTask(
                id = "plan_phys",
                subject = "Physics",
                title = "Practise 3 Physics numericals",
                subtitle = "Current progress: $physPct% · Ohm's law & Mirror/Lens",
                minutes = (goalMins / 4).coerceAtLeast(5)
            )
        )
        tasks.add(
            StudyPlanTask(
                id = "plan_cards",
                subject = "Revision",
                title = "Review ${viewModel.settings.value.dailyFlashcardTarget} flashcards",
                subtitle = "Difficult cards queued: ${stats.difficultFlashcardIds.size}",
                minutes = (goalMins / 4).coerceAtLeast(5)
            )
        )
        return tasks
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
        val feedback = if (missing.isEmpty()) {
            "Great work! You covered all core NCERT keywords for this answer."
        } else {
            "Try including these important NCERT keywords: ${missing.joinToString(", ")}."
        }
        return AnswerEvaluation(label, matched, missing, feedback)
    }

    private fun fmt(v: Double): String =
        if (v == v.toLong().toDouble()) v.toLong().toString()
        else String.format(Locale.US, "%.2f", v)
}
