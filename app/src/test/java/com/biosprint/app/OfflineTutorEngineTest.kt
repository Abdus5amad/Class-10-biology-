package com.biosprint.app

import com.biosprint.app.data.ai.BioSprintAiEngine
import com.biosprint.app.data.ai.ChapterOption
import com.biosprint.app.data.ai.KnowledgeKind
import com.biosprint.app.data.ai.MatchConfidence
import com.biosprint.app.data.ai.OfflineKnowledgeEntry
import com.biosprint.app.data.ai.OfflineKnowledgeRepository
import com.biosprint.app.data.ai.OfflineTutorEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Automated JVM unit tests for the 100% Offline Science Tutor engine.
 * Uses synthetic verified NCERT fixtures only — ZERO network calls, ZERO Gemini/Cloudflare requests.
 */
class OfflineTutorEngineTest {

    private fun buildTestEngine(): OfflineTutorEngine {
        val chapters = listOf(
            ChapterOption("ch05", "BIOLOGY", "Chapter 5: Life Processes", "अध्याय 5: जैव प्रक्रम"),
            ChapterOption("chem_ch02", "CHEMISTRY", "Chapter 2: Acids, Bases and Salts", "अध्याय 2: अम्ल, क्षारक एवं लवण"),
            ChapterOption("phys_ch09", "PHYSICS", "Chapter 9: Light", "अध्याय 9: प्रकाश"),
            ChapterOption("phys_ch11", "PHYSICS", "Chapter 11: Electricity", "अध्याय 11: विद्युत")
        )
        val entries = listOf(
            OfflineKnowledgeEntry(
                id = "bio_photo",
                subject = "BIOLOGY",
                subjectLabel = "Biology",
                subjectLabelHi = "जीव विज्ञान",
                chapterId = "ch05",
                chapterName = "Life Processes",
                chapterNameHi = "जैव प्रक्रम",
                kind = KnowledgeKind.TOPIC,
                title = "Photosynthesis",
                titleHi = "प्रकाश संश्लेषण",
                directAnswer = "Green plants prepare glucose from CO2 and water using sunlight and chlorophyll.",
                directAnswerHi = "हरे पौधे सूर्य के प्रकाश और क्लोरोफिल की सहायता से CO2 और जल से ग्लूकोज़ बनाते हैं।",
                keyPoints = listOf(
                    "Occurs inside chloroplasts of leaf cells.",
                    "6CO2 + 6H2O -> C6H12O6 + 6O2 (in presence of sunlight and chlorophyll)."
                ),
                keyPointsHi = listOf(
                    "यह पत्तियों की कोशिकाओं के क्लोरोप्लास्ट में होता है।",
                    "ऑक्सीजन उपोत्पाद के रूप में मुक्त होती है।"
                ),
                terms = listOf("Photosynthesis", "Chlorophyll", "Chloroplast", "प्रकाश संश्लेषण"),
                example = "Green leaves preparing starch during daylight.",
                examTip = "Mention both light energy absorption and splitting of water.",
                sourceNote = "Test Biology Fixture"
            ),
            OfflineKnowledgeEntry(
                id = "chem_acid_base",
                subject = "CHEMISTRY",
                subjectLabel = "Chemistry",
                subjectLabelHi = "रसायन विज्ञान",
                chapterId = "chem_ch02",
                chapterName = "Acids, Bases and Salts",
                chapterNameHi = "अम्ल, क्षारक एवं लवण",
                kind = KnowledgeKind.TOPIC,
                title = "Acids and Bases",
                titleHi = "अम्ल और क्षारक",
                directAnswer = "Acids produce H+ ions in water and turn blue litmus red; bases produce OH- ions and turn red litmus blue.",
                directAnswerHi = "अम्ल जलीय विलयन में H+ आयन देते हैं और नीले लिटमस को लाल करते हैं; क्षारक OH- आयन देते हैं।",
                keyPoints = listOf("Acid + Base -> Salt + Water (Neutralisation reaction)."),
                formulaOrEquation = "HCl + NaOH -> NaCl + H2O",
                terms = listOf("Acid", "Base", "pH", "Litmus", "अम्ल", "क्षारक"),
                sourceNote = "Test Chemistry Fixture"
            ),
            OfflineKnowledgeEntry(
                id = "phys_ohm",
                subject = "PHYSICS",
                subjectLabel = "Physics",
                subjectLabelHi = "भौतिक विज्ञान",
                chapterId = "phys_ch11",
                chapterName = "Electricity",
                chapterNameHi = "विद्युत",
                kind = KnowledgeKind.FORMULA,
                title = "Ohm's Law",
                titleHi = "ओम का नियम",
                directAnswer = "At constant temperature, current through a metallic conductor is directly proportional to potential difference.",
                directAnswerHi = "नियत ताप पर चालक में धारा विभवांतर के अनुक्रमानुपाती होती है।",
                formulaOrEquation = "V = I × R (SI Unit of R: Ohm Ω)",
                terms = listOf("Ohm's Law", "Resistance", "Voltage", "Current", "ओम का नियम"),
                sourceNote = "Test Physics Fixture"
            ),
            OfflineKnowledgeEntry(
                id = "phys_mirror",
                subject = "PHYSICS",
                subjectLabel = "Physics",
                subjectLabelHi = "भौतिक विज्ञान",
                chapterId = "phys_ch09",
                chapterName = "Light",
                chapterNameHi = "प्रकाश",
                kind = KnowledgeKind.FORMULA,
                title = "Mirror Formula",
                titleHi = "दर्पण सूत्र",
                directAnswer = "Relates focal length (f), object distance (u), and image distance (v) for spherical mirrors.",
                directAnswerHi = "गोलीय दर्पण के लिए फोकस दूरी (f), बिंब दूरी (u) और प्रतिबिंब दूरी (v) में संबंध।",
                formulaOrEquation = "1/f = 1/v + 1/u",
                terms = listOf("Mirror Formula", "Focal length", "दर्पण सूत्र"),
                sourceNote = "Test Physics Fixture"
            ),
            OfflineKnowledgeEntry(
                id = "phys_num_ohm",
                subject = "PHYSICS",
                subjectLabel = "Physics",
                subjectLabelHi = "भौतिक विज्ञान",
                chapterId = "phys_ch11",
                chapterName = "Electricity",
                chapterNameHi = "विद्युत",
                kind = KnowledgeKind.NUMERICAL,
                title = "Calculate current when V = 12 V and R = 4 ohm",
                titleHi = "जब V = 12 V और R = 4 Ω हो तो धारा ज्ञात करें",
                directAnswer = "Final Answer: 3 A",
                directAnswerHi = "अंतिम उत्तर: 3 A",
                formulaOrEquation = "I = V / R",
                numericalSteps = "Given V = 12 V, R = 4 Ω. I = 12 / 4 = 3 A.",
                terms = listOf("current", "ohm", "numerical", "calculate"),
                sourceNote = "Test Numerical Fixture"
            )
        )
        return OfflineTutorEngine(OfflineKnowledgeRepository(entries, chapters))
    }

    @Test
    fun biologyQuestion_matchesPhotosynthesisAndVariations() {
        val engine = buildTestEngine()
        val (r1, _) = engine.ask("What is photosynthesis?", preferredSubject = "ALL")
        val (r2, _) = engine.ask("Define photosynthesis", preferredSubject = "BIOLOGY")
        val (r3, _) = engine.ask("Explain the process of photosynthesis", preferredSubject = "ALL")
        assertEquals(MatchConfidence.VERIFIED, r1.confidence)
        assertEquals("Photosynthesis", r1.title)
        assertEquals("Photosynthesis", r2.title)
        assertEquals("Photosynthesis", r3.title)
        assertTrue(r1.body.contains("chlorophyll", ignoreCase = true))
    }

    @Test
    fun chemistryQuestion_matchesAcidsAndBasesWithEquation() {
        val engine = buildTestEngine()
        val (reply, _) = engine.ask("Explain acids and bases", preferredSubject = "CHEMISTRY")
        assertEquals(MatchConfidence.VERIFIED, reply.confidence)
        assertEquals("Acids and Bases", reply.title)
        assertTrue(reply.body.contains("HCl + NaOH -> NaCl + H2O"))
    }

    @Test
    fun physicsQuestion_matchesOhmsLawAndFormula() {
        val engine = buildTestEngine()
        val (ohm, _) = engine.ask("What is Ohm's law?", preferredSubject = "PHYSICS")
        val (mirror, _) = engine.ask("mirror formula", preferredSubject = "PHYSICS")
        assertEquals(MatchConfidence.VERIFIED, ohm.confidence)
        assertEquals("Ohm's Law", ohm.title)
        assertTrue(ohm.body.contains("V = I × R"))
        assertEquals("Mirror Formula", mirror.title)
        assertTrue(mirror.body.contains("1/f = 1/v + 1/u"))
    }

    @Test
    fun hindiQuestions_returnHindiLocalizedAnswers() {
        val engine = buildTestEngine()
        val (bioHi, _) = engine.ask("पौधों में प्रकाश संश्लेषण क्या है?", preferredSubject = "ALL", isHindi = true)
        val (physHi, _) = engine.ask("ओम का नियम क्या है?", preferredSubject = "PHYSICS", isHindi = true)
        assertEquals(MatchConfidence.VERIFIED, bioHi.confidence)
        assertEquals("प्रकाश संश्लेषण", bioHi.title)
        assertTrue(bioHi.body.contains("क्लोरोफिल"))
        assertEquals("ओम का नियम", physHi.title)
        assertTrue(physHi.body.contains("नियत ताप"))
    }

    @Test
    fun spellingVariations_areCorrectedAndMatched() {
        val engine = buildTestEngine()
        val (reply, _) = engine.ask("What is photosynthsis?", preferredSubject = "ALL")
        assertEquals("Photosynthesis", reply.title)
        assertTrue(reply.confidence == MatchConfidence.VERIFIED || reply.confidence == MatchConfidence.APPROXIMATE)
    }

    @Test
    fun lowConfidenceQuestion_neverFabricatesAnswer() {
        val engine = buildTestEngine()
        val (reply, _) = engine.ask("quantum chromodynamics black hole hawking radiation", preferredSubject = "ALL")
        assertEquals(MatchConfidence.LOW_CONFIDENCE, reply.confidence)
        assertEquals("No exact match found", reply.title)
        assertTrue(reply.body.contains("No verified exact match"))
    }

    @Test
    fun emptyInput_returnsPromptIntent() {
        val engine = buildTestEngine()
        val (reply, _) = engine.ask("   ", preferredSubject = "ALL")
        assertEquals(MatchConfidence.INTENT, reply.confidence)
        assertTrue(reply.isGreeting)
    }

    @Test
    fun incorrectSubjectSelection_preventsCrossSubjectLeak() {
        val engine = buildTestEngine()
        val (reply, _) = engine.ask("What is photosynthesis?", preferredSubject = "PHYSICS")
        assertFalse(reply.title == "Photosynthesis")
        assertEquals(MatchConfidence.LOW_CONFIDENCE, reply.confidence)
    }

    @Test
    fun numericalAnswer_returnsStepsAndDeterministicSolverWorks() {
        val engine = buildTestEngine()
        val (reply, _) = engine.ask("calculate current V = 12 R = 4 ohm numerical", preferredSubject = "PHYSICS")
        assertTrue(reply.body.contains("3 A"))

        val sol = BioSprintAiEngine.solveDeterministic("OHM_I", "12", "4")
        assertNotNull(sol)
        assertEquals("I = 3 A", sol?.result)
    }

    @Test
    fun greetingAndFollowUpContext_workFullyOffline() {
        val engine = buildTestEngine()
        val (greet, ctx0) = engine.ask("Assalamu Alaikum")
        assertEquals(MatchConfidence.INTENT, greet.confidence)
        assertTrue(greet.body.contains("Wa Alaikum Assalam"))

        val (_, ctx1) = engine.ask("What is photosynthesis?", preferredSubject = "BIOLOGY", context = ctx0)
        val (followUp, _) = engine.ask("Where does it occur?", preferredSubject = "BIOLOGY", context = ctx1)
        assertTrue(followUp.body.contains("chloroplasts", ignoreCase = true))
    }

    @Test
    fun nephrologyVsNephron_distinctionPreserved() {
        val engine = buildTestEngine()
        val (reply, _) = engine.ask("What is nephrology?")
        assertEquals(MatchConfidence.VERIFIED, reply.confidence)
        assertTrue(reply.title.contains("Nephrology"))
        assertTrue(reply.body.contains("Nephron"))
    }
}
