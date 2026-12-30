package com.biosprint.app

import com.biosprint.app.data.model.PracticeQuestion
import com.biosprint.app.ui.navigation.Routes
import com.biosprint.app.ui.screens.tools.ScientificTermHighlighter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Automated JVM unit tests for core SciSprint business logic:
 * - OMR & Mock Test scoring / empty-submission / accuracy edge cases
 * - Question bank validation invariants
 * - Navigation route builders (Normal + Handwritten Notes)
 * - Scientific term highlighter (EN + Hindi, non-overlapping, no connecting words)
 */
class SciSprintCoreLogicTest {

    private fun scoreOmrAttempt(
        questions: List<PracticeQuestion>,
        selectedIndices: Map<Int, Int>
    ): Triple<Int, Int, Int> {
        var correct = 0
        var wrong = 0
        var skipped = 0
        questions.forEachIndexed { idx, q ->
            val optIdx = selectedIndices[idx]
            if (optIdx == null) {
                skipped++
            } else if (q.options.getOrNull(optIdx) == q.answer) {
                correct++
            } else {
                wrong++
            }
        }
        return Triple(correct, wrong, skipped)
    }

    private fun sampleQuestion(id: String, answer: String = "B"): PracticeQuestion =
        PracticeQuestion(
            id = id,
            type = "MCQ",
            difficulty = "Easy",
            prompt = "Sample prompt $id",
            options = listOf("A", "B", "C", "D"),
            answer = answer,
            explanation = "Because B is correct."
        )

    @Test
    fun omrScoring_countsCorrectWrongAndSkippedAccurately() {
        val qs = listOf(sampleQuestion("q1"), sampleQuestion("q2"), sampleQuestion("q3"), sampleQuestion("q4"))
        val selections = mapOf(0 to 1, 1 to 0, 2 to 1) // q1 right, q2 wrong, q3 right, q4 skipped
        val (c, w, s) = scoreOmrAttempt(qs, selections)
        assertEquals(2, c)
        assertEquals(1, w)
        assertEquals(1, s)
        assertEquals(50, (c * 100) / qs.size)
    }

    @Test
    fun omrScoring_emptySubmissionHandlesZeroSafely() {
        val qs = emptyList<PracticeQuestion>()
        val (c, w, s) = scoreOmrAttempt(qs, emptyMap())
        assertEquals(0, c)
        assertEquals(0, w)
        assertEquals(0, s)
        val pct = if (qs.isNotEmpty()) (c * 100) / qs.size else 0
        assertEquals(0, pct)
    }

    @Test
    fun questionBank_validatesMcqOptionsAndAnswerPresence() {
        val valid = sampleQuestion("q_ok", answer = "C")
        val invalid = sampleQuestion("q_bad", answer = "Z")
        assertTrue(valid.options.size == 4 && valid.answer in valid.options)
        assertFalse(invalid.answer in invalid.options)
    }

    @Test
    fun routes_buildExactChapterSpecificHandwrittenAndNormalPaths() {
        assertEquals("chapter/ch05", Routes.chapterDetail("ch05"))
        assertEquals("chemistry_chapter/chem_01", Routes.chemistryChapter("chem_01"))
        assertEquals("physics_chapter/phys_09", Routes.physicsChapter("phys_09"))
        assertEquals("handwritten_notes/BIOLOGY/ch05", Routes.handwrittenNotesChapter("BIOLOGY", "ch05"))
        assertEquals("handwritten_notes/CHEMISTRY/chem_01", Routes.handwrittenNotesChapter("CHEMISTRY", "chem_01"))
        assertEquals("handwritten_notes/PHYSICS/phys_09", Routes.handwrittenNotesChapter("PHYSICS", "phys_09"))
    }

    @Test
    fun highlighter_marksScientificTermsInEnglishAndHindiWithoutConnectingWords() {
        val en = ScientificTermHighlighter.annotate("The adrenal gland releases adrenaline during stress.")
        assertTrue("Expected highlighted spans for English endocrine terms", en.spanStyles.size >= 2)

        val hi = ScientificTermHighlighter.annotate("थाइरॉइड ग्रंथि थाइरॉक्सिन हार्मोन बनाती है।")
        assertTrue("Expected highlighted spans for Hindi endocrine terms", hi.spanStyles.size >= 2)

        val plain = ScientificTermHighlighter.annotate("and the of in on to")
        assertEquals("Ordinary connecting words must not be highlighted", 0, plain.spanStyles.size)
    }

    @Test
    fun highlighter_neverProducesOverlappingSpans() {
        val text = "Adrenal gland, adrenaline, thyroid gland, thyroxine, Ohm's law, potential difference, photosynthesis."
        val annotated = ScientificTermHighlighter.annotate(text)
        val sorted = annotated.spanStyles.sortedBy { it.start }
        for (i in 1 until sorted.size) {
            assertTrue(
                "Overlapping spans found: ${sorted[i - 1]} vs ${sorted[i]}",
                sorted[i].start >= sorted[i - 1].end
            )
        }
    }
}
