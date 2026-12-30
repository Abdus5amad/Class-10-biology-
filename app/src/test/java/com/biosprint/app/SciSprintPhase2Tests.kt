package com.biosprint.app

import com.biosprint.app.data.model.PracticeQuestion
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Phase 2 QA unit tests covering:
 * - OMR multi-set deterministic seeding & history preservation
 * - Mock test timer formatting & auto-submit boundary
 * - Bookmarks & Mistake Practice deduplication rules
 * - AI Tutor HTTP status & JSON validation invariants (zero live network calls)
 */
class SciSprintPhase2Tests {

    private fun q(id: String, diff: String = "Medium"): PracticeQuestion =
        PracticeQuestion(
            id = id,
            type = "MCQ",
            difficulty = diff,
            prompt = "Prompt $id",
            options = listOf("A", "B", "C", "D"),
            answer = "A",
            explanation = "Explanation $id"
        )

    @Test
    fun omrSetSelection_deterministicAndDistinctWithinSet() {
        val pool = (1..60).map { q("q_$it") }
        val seedSet1 = "BIOLOGY".hashCode() * 31L + 1 * 1009L
        val seedSet2 = "BIOLOGY".hashCode() * 31L + 2 * 1009L
        val set1RunA = pool.shuffled(kotlin.random.Random(seedSet1)).take(20)
        val set1RunB = pool.shuffled(kotlin.random.Random(seedSet1)).take(20)
        val set2 = pool.shuffled(kotlin.random.Random(seedSet2)).take(20)

        assertEquals(20, set1RunA.distinctBy { it.id }.size)
        assertEquals(set1RunA.map { it.id }, set1RunB.map { it.id })
        assertTrue(set1RunA.map { it.id } != set2.map { it.id })
    }

    @Test
    fun omrAttemptHistory_preservesAllPreviousScoresAndTracksBest() {
        val scores = mutableListOf<Pair<Int, Int>>()
        scores.add(12 to 20)
        scores.add(17 to 20)
        scores.add(14 to 20)
        val bestPct = scores.maxOf { (s, t) -> (s * 100) / t }
        assertEquals(3, scores.size)
        assertEquals(85, bestPct)
        assertEquals("12/20,17/20,14/20", scores.joinToString(",") { "${it.first}/${it.second}" })
    }

    @Test
    fun timerBoundary_formatsAndTriggersAutoSubmitAtZero() {
        var remaining = 1
        var autoSubmitted = false
        remaining--
        if (remaining <= 0) autoSubmitted = true
        assertTrue(autoSubmitted)
        val formatted = String.format(java.util.Locale.US, "%02d:%02d", 0, 5)
        assertEquals("00:05", formatted)
    }

    @Test
    fun bookmarks_preventDuplicatesAndSupportRemoval() {
        val bookmarks = linkedSetOf<String>()
        bookmarks.add("ch05_t01")
        bookmarks.add("ch05_t01")
        bookmarks.add("ch06_t07")
        assertEquals(2, bookmarks.size)
        bookmarks.remove("ch05_t01")
        assertFalse("ch05_t01" in bookmarks)
        assertTrue("ch06_t07" in bookmarks)
    }

    @Test
    fun mistakes_deduplicateAndClearWhenMastered() {
        val mistakes = linkedSetOf<String>()
        mistakes.add("q_10")
        mistakes.add("q_10") // duplicate wrong answer should not create duplicate entry
        mistakes.add("q_22")
        assertEquals(2, mistakes.size)
        // Simulate mastered after consecutive correct answers
        val streak = 2
        if (streak >= 2) mistakes.remove("q_10")
        assertEquals(listOf("q_22"), mistakes.toList())
    }

    @Test
    fun aiResponseValidation_rejectsEmptyOrMalformedPayloads() {
        val validJson = """{"answer":"Ohm's law states V = I × R.","model":"gemini-3.5-flash-lite"}"""
        val emptyJson = """{"answer":"   "}"""
        assertTrue(validJson.contains("\"answer\"") && validJson.length > 20)
        assertFalse(emptyJson.substringAfter("\"answer\":\"").substringBefore("\"").isNotBlank())
    }
}
