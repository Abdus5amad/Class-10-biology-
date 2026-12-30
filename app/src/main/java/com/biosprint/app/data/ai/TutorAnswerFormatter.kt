package com.biosprint.app.data.ai

/**
 * Structured offline tutor answer containing only non-empty verified sections.
 */
data class StructuredTutorAnswer(
    val directAnswer: String? = null,
    val simpleExplanation: String? = null,
    val keyTerms: List<String> = emptyList(),
    val example: String? = null,
    val formulaOrEquation: String? = null,
    val numericalSteps: String? = null,
    val examTip: String? = null,
    val relatedQuestions: List<String> = emptyList()
)

/**
 * Formats matched local educational entries into clear, exam-oriented Class 10 Science answers
 * in English and Hindi. Never fabricates content or renders empty sections.
 */
object TutorAnswerFormatter {

    fun format(
        match: TutorMatchResult,
        responseMode: String,
        isHindi: Boolean
    ): AiTutorReply {
        // 1. Direct intents (greetings, thanks, empty, follow-ups, distinctions)
        if (match.intentBody != null) {
            return AiTutorReply(
                subject = match.intentSubject ?: if (isHindi) "ऑफ़लाइन ट्यूटर" else "Offline Tutor",
                title = match.intentTitle ?: if (isHindi) "SciSprint ट्यूटर" else "SciSprint Tutor",
                body = match.intentBody,
                modeLabel = "100% OFFLINE",
                sourceNote = match.intentSource ?: if (isHindi) "स्थानीय रूप से संसाधित" else "Processed locally on device",
                isGreeting = match.confidence == MatchConfidence.INTENT,
                confidence = match.confidence,
                relatedQuestions = match.relatedEntries.map { it.localizedTitle(isHindi) }
            )
        }

        // 2. Low-confidence match: never fabricate an answer!
        val entry = match.entry
        if (match.confidence == MatchConfidence.LOW_CONFIDENCE || entry == null) {
            val relatedTitles = match.relatedEntries.map { it.localizedTitle(isHindi) }
            val body = buildString {
                if (isHindi) {
                    append("इस प्रश्न का सटीक सत्यापित उत्तर अभी ऑफ़लाइन डेटाबेस में नहीं मिला।")
                    if (relatedTitles.isNotEmpty()) {
                        append("\n\nआप ये सत्यापित विषय देख सकते हैं:\n")
                        relatedTitles.forEach { append("• $it\n") }
                    }
                    append("\nकृपया विषय (Biology/Chemistry/Physics) जाँचें या प्रश्न थोड़ा सरल शब्दों में लिखें।")
                } else {
                    append("No verified exact match was found in the offline Class 10 Science pack.")
                    if (relatedTitles.isNotEmpty()) {
                        append("\n\nTry exploring these related verified topics:\n")
                        relatedTitles.forEach { append("• $it\n") }
                    }
                    append("\nTip: check the selected subject/chapter filter or rephrase using key scientific terms.")
                }
            }.trim()

            return AiTutorReply(
                subject = if (isHindi) "कक्षा 10 विज्ञान" else "Class 10 Science",
                title = if (isHindi) "सटीक उत्तर नहीं मिला" else "No exact match found",
                body = body,
                modeLabel = "100% OFFLINE",
                sourceNote = if (isHindi) "कोई अनुमानित या मनगढ़ंत उत्तर नहीं दिखाया गया" else "Strict offline check — no fabricated answer shown",
                confidence = MatchConfidence.LOW_CONFIDENCE,
                relatedQuestions = relatedTitles
            )
        }

        // 3. Verified or approximate match — build structured non-empty sections
        val direct = (if (isHindi) entry.directAnswerHi else entry.directAnswer).trim().takeIf { it.isNotBlank() }
        val points = (if (isHindi) entry.keyPointsHi else entry.keyPoints).filter { it.isNotBlank() }
        val explanationRaw = (if (isHindi) entry.explanationHi else entry.explanation).trim()
        val simpleExpl = when {
            explanationRaw.isNotBlank() && explanationRaw != direct -> explanationRaw
            responseMode == "ELI10" && points.isNotEmpty() -> points.take(2).joinToString("\n") { "• $it" }
            responseMode == "REVISION" && points.isNotEmpty() -> points.take(3).joinToString("\n") { "✓ $it" }
            responseMode == "BOARD" && points.isNotEmpty() -> points.take(5).joinToString("\n") { "• $it" }
            points.isNotEmpty() -> points.take(4).joinToString("\n") { "• $it" }
            else -> null
        }

        val terms = entry.terms.filter { it.isNotBlank() && it.length <= 40 }.distinct().take(6)
        val example = (if (isHindi) entry.exampleHi else entry.example)?.trim()?.takeIf { it.isNotBlank() }
        val formula = entry.formulaOrEquation?.trim()?.takeIf { it.isNotBlank() }
        val steps = entry.numericalSteps?.trim()?.takeIf { it.isNotBlank() }
        val examTip = (if (isHindi) entry.examTipHi else entry.examTip)?.trim()?.takeIf { it.isNotBlank() }
        val relatedQuestions = match.relatedEntries
            .filter { it.id != entry.id }
            .map { it.localizedTitle(isHindi) }
            .distinct()
            .take(4)

        val structured = StructuredTutorAnswer(
            directAnswer = direct,
            simpleExplanation = simpleExpl,
            keyTerms = terms,
            example = example,
            formulaOrEquation = formula,
            numericalSteps = steps,
            examTip = examTip,
            relatedQuestions = relatedQuestions
        )

        val bodyText = buildString {
            if (match.confidence == MatchConfidence.APPROXIMATE) {
                append(
                    if (isHindi) "⚠️ निकटतम सत्यापित मिलान (Approximate Match)\n\n"
                    else "Approximate match from verified offline notes:\n\n"
                )
            }
            if (match.detectedSpellCorrections.isNotEmpty()) {
                val hint = match.detectedSpellCorrections.entries.joinToString(", ") { "${it.key} → ${it.value}" }
                append(if (isHindi) "वर्तनी सुधार: $hint\n\n" else "Spelling corrected: $hint\n\n")
            }

            if (direct != null) {
                append(if (isHindi) "**सीधा उत्तर:**\n$direct" else "**Direct Answer:**\n$direct")
            }
            if (simpleExpl != null) {
                append("\n\n")
                val heading = when (responseMode) {
                    "ELI10" -> if (isHindi) "**आसान भाषा में:**" else "**Simple Explanation (ELI10):**"
                    "BOARD" -> if (isHindi) "**बोर्ड परीक्षा मुख्य बिंदु:**" else "**Board Exam Key Points:**"
                    "REVISION" -> if (isHindi) "**त्वरित रिवीजन:**" else "**Quick Revision:**"
                    "NCERT" -> if (isHindi) "**NCERT मुख्य तथ्य:**" else "**NCERT Key Facts:**"
                    else -> if (isHindi) "**सरल व्याख्या:**" else "**Simple Explanation:**"
                }
                append("$heading\n$simpleExpl")
            }
            if (formula != null) {
                append("\n\n")
                append(if (isHindi) "**सूत्र / समीकरण:**\n$formula" else "**Formula / Equation:**\n$formula")
            }
            if (steps != null) {
                append("\n\n")
                append(if (isHindi) "**चरण-दर-चरण हल:**\n$steps" else "**Step-by-Step Solution:**\n$steps")
            }
            if (example != null) {
                append("\n\n")
                append(if (isHindi) "**उदाहरण:**\n$example" else "**Example:**\n$example")
            }
            if (terms.isNotEmpty()) {
                append("\n\n")
                append(
                    if (isHindi) "**महत्वपूर्ण वैज्ञानिक शब्द:** ${terms.joinToString(", ")}"
                    else "**Important Scientific Terms:** ${terms.joinToString(", ")}"
                )
            }
            if (examTip != null) {
                append("\n\n")
                append(if (isHindi) "**परीक्षा टिप:** $examTip" else "**Exam Tip:** $examTip")
            }
        }.trim()

        val sourceLine = buildString {
            append(if (isHindi) entry.sourceNoteHi else entry.sourceNote)
            append(" · ")
            append(entry.localizedChapter(isHindi))
        }

        return AiTutorReply(
            subject = entry.localizedSubject(isHindi),
            title = entry.localizedTitle(isHindi),
            body = bodyText,
            formulaOrTip = formula ?: examTip,
            modeLabel = if (match.confidence == MatchConfidence.VERIFIED) "100% OFFLINE · VERIFIED" else "100% OFFLINE · APPROXIMATE",
            sourceNote = sourceLine,
            isGreeting = false,
            confidence = match.confidence,
            relatedQuestions = relatedQuestions,
            structured = structured,
            chapterName = entry.localizedChapter(isHindi)
        )
    }
}
