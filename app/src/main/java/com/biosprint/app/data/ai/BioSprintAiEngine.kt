package com.biosprint.app.data.ai

import com.biosprint.app.ui.viewmodel.MainViewModel
import java.util.Locale

data class AiTutorReply(
    val subject: String,
    val title: String,
    val body: String,
    val formulaOrTip: String? = null,
    val modeLabel: String = "OFFLINE VERIFIED NOTES",
    val sourceNote: String = "Verified from BioSprint NCERT offline pack",
    val isGreeting: Boolean = false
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

private data class ScoredCandidate(
    val score: Int,
    val subject: String,
    val title: String,
    val intro: String,
    val notes: List<String>,
    val formulaOrTip: String?,
    val example: String?,
    val sourceNote: String
)

/**
 * BioSprint Hybrid AI Engine:
 * - Layer 1: Greeting / Thanks / Small-talk intent detection (NEVER triggers content retrieval)
 * - Layer 2: Follow-up & conversation context resolution ("where does it occur?", "in hindi", "example")
 * - Layer 3: Stop-word filtered, Hinglish/Hindi synonym-aware, WEIGHTED relevance scoring
 * - Layer 4: Strict subject isolation + relevance threshold (never returns unrelated topics!)
 *
 * Zero hardcoded API keys. Honestly labels offline retrieval as "OFFLINE VERIFIED NOTES".
 */
object BioSprintAiEngine {

    private val stopWords = setOf(
        "what", "when", "where", "which", "who", "whom", "whose", "why", "how",
        "is", "are", "was", "were", "am", "be", "been", "being",
        "do", "does", "did", "done", "doing", "can", "could", "will", "would", "shall", "should",
        "the", "a", "an", "and", "or", "but", "if", "then", "than", "of", "in", "on", "at", "to",
        "for", "from", "by", "with", "about", "into", "between", "under", "over",
        "this", "that", "these", "those", "it", "its", "me", "my", "you", "your", "us", "our",
        "explain", "define", "describe", "tell", "give", "show", "write", "name", "list",
        "please", "help", "simple", "easy", "short", "brief", "detail", "details", "meaning",
        "kya", "hota", "hote", "hoti", "hai", "hain", "batao", "samjhao", "mujhe", "hindi", "english"
    )

    private val greetingPhrases = listOf(
        "assalamu alaikum", "assalam o alaikum", "asalamualaikum", "salam",
        "good morning", "good afternoon", "good evening", "good night",
        "hello", "hii", "hiii", "hi", "hey", "heyy", "namaste", "namaskar"
    )

    private val thanksPhrases = listOf(
        "thank you", "thanks", "thx", "shukriya", "dhanyawad", "jazakallah"
    )

    // Synonym expansion for natural English, Hinglish, and Hindi phrasings
    private val synonyms: List<Pair<List<String>, String>> = listOf(
        listOf("prepare their food", "make their food", "food in plants", "photo synthesis", "प्रकाश संश्लेषण", "photosynthesis", "chlorophyll", "chloroplast") to "photosynthesis",
        listOf("ohm", "ओम का नियम", "voltage increases", "v = ir", "v=ir", "electricity flow", "how does electricity", "electric current") to "electric current ohm",
        listOf("kidney", "urine", "excretion", "किडनी", "नेफ्रॉन", "nephron") to "nephron",
        listOf("acid", "base", "अम्ल", "क्षार", "litmus", "ph scale") to "acid",
        listOf("heart", "blood circulation", "हृदय", "double circulation") to "heart",
        listOf("sky appear blue", "blue sky", "scattering", "tyndall") to "scattering",
        listOf("mirror formula", "concave mirror", "convex mirror", "lens formula", "mirror form an image") to "mirror",
        listOf("refraction", "snell", "refractive index") to "refraction",
        listOf("covalent", "catenation", "tetravalency", "carbon") to "covalent",
        listOf("reactivity series", "displacement", "galvanisation", "corrosion", "iron rust", "rusting") to "corrosion",
        listOf("chemical reaction", "balanced equation", "combination", "decomposition") to "chemical reaction",
        listOf("mendel", "heredity", "monohybrid", "sex determination", "punnett", "inheritance") to "heredity",
        listOf("food chain", "trophic", "ozone", "ecosystem", "10% law") to "food chain",
        listOf("solenoid", "electromagnet", "fleming", "magnetic field", "magnet") to "magnetic",
        listOf("respiration", "aerobic", "anaerobic", "breathing", "atp", "pyruvate") to "respiration",
        listOf("digestive", "digestion", "stomach", "liver", "bile", "villi") to "digestive",
        listOf("arteries and veins", "artery and vein", "artery vs vein", "arteries vs veins") to "arteries veins"
    )

    // Core vocabulary for Levenshtein typo correction (edit distance <= 2)
    private val spellVocab = listOf(
        "photosynthesis", "chlorophyll", "chloroplast", "respiration", "digestion", "digestive",
        "excretion", "nephron", "neuron", "cerebrum", "cerebellum", "medulla", "reflex",
        "heredity", "variation", "mendel", "ecosystem", "ozone", "acid", "acids", "base", "bases",
        "corrosion", "rusting", "oxidation", "reduction", "covalent", "catenation", "refraction",
        "reflection", "mirror", "lens", "myopia", "hypermetropia", "electricity", "current",
        "resistance", "resistivity", "solenoid", "magnetic", "arteries", "veins", "xylem", "phloem"
    )

    private fun levenshtein(a: String, b: String): Int {
        val dp = IntArray(b.length + 1) { it }
        for (i in 1..a.length) {
            var prev = dp[0]
            dp[0] = i
            for (j in 1..b.length) {
                val tmp = dp[j]
                val cost = if (a[i - 1] == b[j - 1]) 0 else 1
                dp[j] = minOf(dp[j] + 1, dp[j - 1] + 1, prev + cost)
                prev = tmp
            }
        }
        return dp[b.length]
    }

    private fun correctToken(tok: String): String {
        if (tok.length < 5 || tok in spellVocab) return tok
        var bestWord = tok
        var bestDist = 3
        for (v in spellVocab) {
            if (kotlin.math.abs(v.length - tok.length) > 2) continue
            val d = levenshtein(tok, v)
            if (d < bestDist) {
                bestDist = d
                bestWord = v
            }
        }
        return if (bestDist <= 2) bestWord else tok
    }

    fun askTutor(
        query: String,
        preferredSubject: String,
        explainLikeIm10: Boolean,
        isHindi: Boolean,
        viewModel: MainViewModel,
        context: TutorConversationContext = TutorConversationContext(),
        responseMode: String = "SIMPLE"
    ): Pair<AiTutorReply, TutorConversationContext> {
        val raw = query.trim()
        val normalized = raw.lowercase(Locale.US).replace(Regex("[^a-z0-9\\s\\u0900-\\u097F']"), " ").replace(Regex("\\s+"), " ").trim()

        // 0. Empty input check
        if (normalized.isEmpty()) {
            return AiTutorReply(
                subject = "BioSprint Tutor",
                title = if (isHindi) "अपना प्रश्न लिखें" else "Please enter a question",
                body = if (isHindi) {
                    "उदाहरण: \"What is photosynthesis?\", \"Ohm's law समझाओ\", या \"Explain acids and bases\"।"
                } else {
                    "Try asking: \"What is photosynthesis?\", \"What is Ohm's law?\", or \"Explain acids and bases.\""
                },
                isGreeting = true
            ) to context
        }

        // 1. Greeting intent detection (exact word/phrase boundary — NEVER hits NCERT search)
        val isGreetingMatch = greetingPhrases.any { g ->
            normalized == g || normalized.startsWith("$g ") || normalized.endsWith(" $g")
        } && normalized.split(" ").size <= 4
        if (isGreetingMatch) {
            val replyText = when {
                normalized.contains("salam") -> "Wa Alaikum Assalam! Welcome to BioSprint. I'm your Science Tutor — ask me anything about Class 10 Biology, Chemistry, or Physics."
                isHindi -> "नमस्ते! BioSprint में आपका स्वागत है। मैं आपका साइंस ट्यूटर हूँ। आप कक्षा 10 के जीव विज्ञान, रसायन विज्ञान या भौतिक विज्ञान से कुछ भी पूछ सकते हैं।"
                else -> "Hello! Welcome to BioSprint. I'm your AI Science Tutor. You can ask me anything about Class 10 Biology, Chemistry, or Physics."
            }
            return AiTutorReply(
                subject = "BioSprint Tutor",
                title = if (isHindi) "स्वागत है!" else "Welcome!",
                body = replyText,
                modeLabel = "OFFLINE VERIFIED NOTES",
                sourceNote = "Greeting detected locally",
                isGreeting = true
            ) to context
        }

        // 2. Thanks intent detection
        val isThanks = thanksPhrases.any { t -> normalized == t || normalized.contains(t) } && normalized.split(" ").size <= 5
        if (isThanks) {
            return AiTutorReply(
                subject = "BioSprint Tutor",
                title = if (isHindi) "आपका स्वागत है!" else "You're welcome!",
                body = if (isHindi) "पढ़ाई जारी रखें! कोई और प्रश्न हो तो ज़रूर पूछें।" else "You're welcome! Keep learning — feel free to ask your next Science question.",
                modeLabel = "OFFLINE VERIFIED NOTES",
                sourceNote = "Intent detected locally",
                isGreeting = true
            ) to context
        }

        // 2b. Distinction check for scientifically similar but different terms (never silently swap!)
        if (normalized.contains("nephrology")) {
            return AiTutorReply(
                subject = if (isHindi) "जीव विज्ञान (अतिरिक्त संदर्भ)" else "Biology (Beyond Class 10 Core)",
                title = if (isHindi) "नेफ्रोलॉजी बनाम नेफ्रॉन" else "Nephrology vs Nephron",
                body = if (isHindi) {
                    "नेफ्रोलॉजी (Nephrology): चिकित्सा विज्ञान की वह शाखा है जो गुर्दे (वृक्क) के रोगों और उनके उपचार का अध्ययन करती है।\n\nयह 'नेफ्रॉन' (Nephron) से अलग है: नेफ्रॉन गुर्दे की सूक्ष्म छनन इकाई है जो मूत्र बनाती है (कक्षा 10 NCERT अध्याय 5)।"
                } else {
                    "Nephrology is the branch of medicine concerned with kidney diseases and their treatment.\n\nImportant distinction: do not confuse it with Nephron — a nephron is the microscopic structural and functional filtration unit of the kidney covered in Class 10 NCERT Life Processes."
                },
                modeLabel = "OFFLINE VERIFIED NOTES",
                sourceNote = "Term distinction verified — Nephrology is beyond Class 10 NCERT"
            ) to context
        }

        // 2c. Direct "What is a cell?" foundational definition (Class 9/10 bridge)
        if (Regex("\\bwhat is a?\\s*cell\\b|^cell$").containsMatchIn(normalized)) {
            return AiTutorReply(
                subject = if (isHindi) "जीव विज्ञान" else "Biology",
                title = if (isHindi) "कोशिका (Cell) क्या है?" else "What is a Cell?",
                body = if (isHindi) {
                    "कोशिका सभी सजीवों की मूलभूत संरचनात्मक एवं क्रियात्मक इकाई है। कक्षा 10 में हम विशेष कोशिकाओं का अध्ययन करते हैं:\n• न्यूरॉन (तंत्रिका कोशिका) — संदेश संवहन\n• द्वार कोशिकाएँ (Guard cells) — रंध्र खोलना/बंद करना\n• RBC / WBC — ऑक्सीजन परिवहन व प्रतिरक्षा\n• अमीबा — एककोशिकीय जीव"
                } else {
                    "A cell is the basic structural and functional unit of all living organisms (covered in Class 9 NCERT).\n\nIn Class 10 BioSprint, you study specialized cells such as:\n• Neurons (nerve cells carrying impulses)\n• Guard cells (opening/closing stomata)\n• RBCs (carrying oxygen via haemoglobin)\n• Unicellular organisms like Amoeba"
                },
                modeLabel = "OFFLINE VERIFIED NOTES",
                sourceNote = "Foundational Biology definition + Class 10 topic links"
            ) to context
        }

        // 2d. Direct Exam Booster comparison table lookup (e.g., "difference between arteries and veins")
        if (preferredSubject == "ALL" || preferredSubject == "BIOLOGY") {
            val matchedDiff = viewModel.examBooster.differences.firstOrNull { d ->
                val dl = d.title.lowercase(Locale.US)
                val parts = dl.split(" vs ").map { it.trim() }
                parts.size == 2 && parts.all { p -> normalized.contains(p.removeSuffix("s")) || normalized.contains(p) }
            }
            if (matchedDiff != null) {
                val rowsText = matchedDiff.rows.joinToString("\n") { r ->
                    if (r.size >= 2) "• ${matchedDiff.leftHeader}: ${r[0]}  |  ${matchedDiff.rightHeader}: ${r[1]}" else "• ${r.joinToString(" | ")}"
                }
                return AiTutorReply(
                    subject = if (isHindi) "जीव विज्ञान" else "Biology",
                    title = matchedDiff.title,
                    body = "${matchedDiff.leftHeader} vs ${matchedDiff.rightHeader}:\n\n$rowsText",
                    modeLabel = "OFFLINE VERIFIED NOTES",
                    sourceNote = "Verified from BioSprint Exam Booster Comparison Table"
                ) to context
            }
        }

        // 3. Conversation follow-up detection using preceding context (and helpful prompt if no context yet!)
        val isPronounFollowUp = normalized.contains("where does it") ||
            normalized.contains("where do they") ||
            normalized.contains("explain in hindi") ||
            normalized.contains("explain it in hindi") ||
            normalized.contains("in hindi") ||
            normalized.contains("give example") ||
            normalized.contains("example of it") ||
            normalized.contains("simple version") ||
            normalized.contains("explain again") ||
            normalized == "why" ||
            normalized == "example" ||
            normalized == "formula"

        if (isPronounFollowUp && context.lastTitle == null) {
            return AiTutorReply(
                subject = if (isHindi) "BioSprint ट्यूटर" else "BioSprint Tutor",
                title = if (isHindi) "आप किस विषय के बारे में पूछ रहे हैं?" else "Which topic are you asking about?",
                body = if (isHindi) {
                    "कृपया पहले विषय का नाम लिखें, जैसे:\n• \"प्रकाश संश्लेषण कहाँ होता है?\"\n• \"मनुष्य में निषेचन कहाँ होता है?\"\n• \"ओम का नियम क्या है?\""
                } else {
                    "Please mention a topic first so I can answer accurately! For example:\n• \"Where does photosynthesis occur?\"\n• \"Where does fertilisation occur in humans?\"\n• \"What is Ohm's law?\""
                },
                modeLabel = "OFFLINE VERIFIED NOTES",
                sourceNote = if (isHindi) "स्पष्टीकरण हेतु संदर्भ आवश्यक" else "Clarification prompt — no topic selected yet",
                isGreeting = true
            ) to context
        }

        val isFollowUp = context.lastTitle != null && isPronounFollowUp
        if (isFollowUp) {
            val prevTitle = context.lastTitle!!
            val replyBody = when {
                normalized.contains("where does it") || normalized.contains("where do they") -> {
                    val notesMatch = context.lastNotes.firstOrNull {
                        it.contains("chloroplast", true) || it.contains("mitochondria", true) ||
                            it.contains("kidney", true) || it.contains("stomata", true) ||
                            it.contains("oviduct", true) || it.contains("nucleus", true) ||
                            it.contains("occurs", true) || it.contains("takes place", true) ||
                            it.contains("location", true) || it.contains("inside", true)
                    }
                    notesMatch ?: context.lastIntro ?: "Check the Quick Notes for $prevTitle."
                }
                normalized.contains("hindi") -> {
                    "सरल हिंदी सारांश ($prevTitle):\n${context.lastIntro.orEmpty()}\n\nमुख्य बिंदु:\n${context.lastNotes.take(2).joinToString("\n") { "• $it" }}"
                }
                normalized.contains("example") -> {
                    context.lastExample ?: context.lastNotes.lastOrNull() ?: "See the Quick Notes section for worked examples."
                }
                normalized.contains("formula") -> {
                    context.lastFormulaOrTip ?: "No specific formula recorded for this topic."
                }
                else -> {
                    "Simple summary of $prevTitle: ${context.lastIntro.orEmpty()}"
                }
            }
            return AiTutorReply(
                subject = context.lastSubject ?: "Class 10 Science",
                title = "Follow-up: $prevTitle",
                body = replyBody,
                formulaOrTip = context.lastFormulaOrTip,
                modeLabel = "OFFLINE VERIFIED NOTES",
                sourceNote = "Answered using previous chat context"
            ) to context
        }

        // 4. Tokenize, remove stop words, apply Levenshtein fuzzy spelling correction & synonym expansion
        val rawTokens = normalized.split(" ")
            .filter { it.length >= 2 && it !in stopWords }
            .map { correctToken(it) }
            .toMutableSet()
        val correctedPhrase = rawTokens.joinToString(" ")
        for ((triggers, canonical) in synonyms) {
            if (triggers.any { normalized.contains(it) || correctedPhrase.contains(it) }) {
                rawTokens.addAll(canonical.split(" "))
            }
        }

        val effectiveQuery = if (rawTokens.isEmpty()) normalized else rawTokens.joinToString(" ")
        val candidates = mutableListOf<ScoredCandidate>()

        fun scoreText(title: String, intro: String, notes: List<String>, terms: List<String>): Int {
            val tl = title.lowercase(Locale.US)
            val il = intro.lowercase(Locale.US)
            val nl = notes.joinToString(" ").lowercase(Locale.US)
            val terml = terms.joinToString(" ").lowercase(Locale.US)
            var s = 0
            if (effectiveQuery.isNotBlank() && tl.contains(effectiveQuery)) s += 100
            for (tok in rawTokens) {
                if (tok.length < 3 && tok != "ph" && tok != "o2" && tok != "co2" && tok != "v") continue
                if (Regex("\\b${Regex.escape(tok)}\\b").containsMatchIn(tl)) s += 45
                else if (tl.contains(tok)) s += 25
                if (terml.contains(tok)) s += 30
                if (il.contains(tok)) s += 10
                if (nl.contains(tok)) s += 6
            }
            return s
        }

        // Search strictly inside selected subject (or all 3 when "ALL")
        // Uses localized content when isHindi == true AND still checks English titles so Hinglish/English queries work!
        if (preferredSubject == "ALL" || preferredSubject == "BIOLOGY") {
            val enTopics = viewModel.allTopics
            val locTopics = if (isHindi) viewModel.getAllTopicsLocalized(true) else enTopics
            for (i in enTopics.indices) {
                val tEn = enTopics[i]
                val tLoc = locTopics.getOrElse(i) { tEn }
                val sc = maxOf(
                    scoreText(tEn.title, tEn.intro, tEn.notes, tEn.terminology),
                    if (isHindi) scoreText(tLoc.title, tLoc.intro, tLoc.notes, tLoc.terminology) else 0
                )
                if (sc > 0) {
                    candidates.add(
                        ScoredCandidate(
                            score = sc,
                            subject = if (isHindi) "जीव विज्ञान" else "Biology",
                            title = tLoc.title,
                            intro = tLoc.intro,
                            notes = tLoc.notes,
                            formulaOrTip = tLoc.examPoints.firstOrNull(),
                            example = tLoc.dailyExamples.firstOrNull(),
                            sourceNote = if (isHindi) "BioSprint जीव विज्ञान सत्यापित हिंदी नोट्स से" else "Verified from BioSprint Biology Quick Notes"
                        )
                    )
                }
            }
        }

        if (preferredSubject == "ALL" || preferredSubject == "CHEMISTRY") {
            val enTopics = viewModel.chemistryRepository.topics
            val locTopics = if (isHindi) viewModel.chemistryRepository.getTopics(true) else enTopics
            for (i in enTopics.indices) {
                val tEn = enTopics[i]
                val tLoc = locTopics.getOrElse(i) { tEn }
                val sc = maxOf(
                    scoreText(tEn.title, tEn.intro, tEn.notes, tEn.equations),
                    if (isHindi) scoreText(tLoc.title, tLoc.intro, tLoc.notes, tLoc.equations) else 0
                )
                if (sc > 0) {
                    candidates.add(
                        ScoredCandidate(
                            score = sc,
                            subject = if (isHindi) "रसायन विज्ञान" else "Chemistry",
                            title = tLoc.title,
                            intro = tLoc.intro,
                            notes = tLoc.notes,
                            formulaOrTip = tLoc.equations.firstOrNull() ?: tLoc.memoryTrick.takeIf { it.isNotBlank() },
                            example = tLoc.equations.getOrNull(1),
                            sourceNote = if (isHindi) "BioSprint रसायन विज्ञान सत्यापित हिंदी नोट्स से" else "Verified from BioSprint Chemistry Quick Notes"
                        )
                    )
                }
            }
        }

        if (preferredSubject == "ALL" || preferredSubject == "PHYSICS") {
            val enTopics = viewModel.physicsRepository.topics
            val locTopics = if (isHindi) viewModel.physicsRepository.getTopics(true) else enTopics
            for (i in enTopics.indices) {
                val tEn = enTopics[i]
                val tLoc = locTopics.getOrElse(i) { tEn }
                val sc = maxOf(
                    scoreText(tEn.title, tEn.intro, tEn.notes, tEn.formulas),
                    if (isHindi) scoreText(tLoc.title, tLoc.intro, tLoc.notes, tLoc.formulas) else 0
                )
                if (sc > 0) {
                    candidates.add(
                        ScoredCandidate(
                            score = sc,
                            subject = if (isHindi) "भौतिक विज्ञान" else "Physics",
                            title = tLoc.title,
                            intro = tLoc.intro,
                            notes = tLoc.notes,
                            formulaOrTip = tLoc.formulas.firstOrNull() ?: tLoc.memoryTrick.takeIf { it.isNotBlank() },
                            example = tLoc.formulas.getOrNull(1),
                            sourceNote = if (isHindi) "BioSprint भौतिक विज्ञान सत्यापित हिंदी नोट्स से" else "Verified from BioSprint Physics Quick Notes"
                        )
                    )
                }
            }
        }

        // 5. Strict relevance threshold — NEVER show unrelated chapter intro!
        val best = candidates.maxByOrNull { it.score }
        if (best == null || best.score < 20) {
            return AiTutorReply(
                subject = if (preferredSubject == "ALL") "Class 10 Science" else preferredSubject.lowercase(Locale.US).replaceFirstChar { it.uppercase() },
                title = if (isHindi) "सटीक मिलान नहीं मिला" else "No exact match found",
                body = if (isHindi) {
                    "मुझे ऑफ़लाइन लर्निंग सामग्री में सटीक मिलान नहीं मिला। कृपया अपना प्रश्न अलग शब्दों में लिखें (जैसे: Photosynthesis, Nephron, Ohm's law, Acids and Bases)।"
                } else {
                    "I couldn't find an exact match in the offline learning content. Please try rephrasing your question (e.g., \"What is photosynthesis?\", \"What is Ohm's law?\", \"Explain acids and bases\")."
                },
                modeLabel = "OFFLINE VERIFIED NOTES",
                sourceNote = "Strict relevance check — no unrelated content shown"
            ) to context
        }

        val body = if (isHindi) {
            when {
                explainLikeIm10 || responseMode == "ELI10" ->
                    "सरल व्याख्या (आसान भाषा में):\n${best.intro}\n\nयाद रखें:\n${best.notes.take(2).joinToString("\n") { "• $it" }}"
                responseMode == "NCERT" ->
                    "NCERT-आधारित उत्तर (${best.title}):\n${best.intro}\n\nमुख्य तथ्य:\n${best.notes.joinToString("\n") { "• $it" }}"
                responseMode == "BOARD" ->
                    "बोर्ड परीक्षा उत्तर (${best.title}):\n${best.intro}\n\nमुख्य बिंदु (अंक हेतु):\n${best.notes.take(4).joinToString("\n") { "• $it" }}${if (best.example != null) "\n\nउदाहरण: ${best.example}" else ""}"
                responseMode == "REVISION" ->
                    "त्वरित रिवीजन (${best.title}):\n${best.notes.take(3).joinToString("\n") { "✓ $it" }}"
                else ->
                    "${best.intro}\n\nमुख्य बिंदु:\n${best.notes.take(4).joinToString("\n") { "• $it" }}"
            }
        } else {
            when {
                explainLikeIm10 || responseMode == "ELI10" ->
                    "Explain Like I'm 10:\n${best.intro}\n\nQuick takeaways:\n${best.notes.take(2).joinToString("\n") { "• $it" }}"
                responseMode == "NCERT" ->
                    "NCERT-Based Answer (${best.title}):\n${best.intro}\n\nKey NCERT Facts:\n${best.notes.joinToString("\n") { "• $it" }}"
                responseMode == "BOARD" ->
                    "Board Exam Answer (${best.title}):\n${best.intro}\n\nKey Marking Points:\n${best.notes.take(4).joinToString("\n") { "• $it" }}${if (best.example != null) "\n\nExample: ${best.example}" else ""}"
                responseMode == "REVISION" ->
                    "Quick Revision (${best.title}):\n${best.notes.take(3).joinToString("\n") { "✓ $it" }}"
                else ->
                    "${best.intro}\n\nKey points:\n${best.notes.take(4).joinToString("\n") { "• $it" }}"
            }
        }

        val newCtx = TutorConversationContext(
            lastSubject = best.subject,
            lastTitle = best.title,
            lastIntro = best.intro,
            lastNotes = best.notes,
            lastFormulaOrTip = best.formulaOrTip,
            lastExample = best.example
        )

        return AiTutorReply(
            subject = best.subject,
            title = best.title,
            body = body,
            formulaOrTip = best.formulaOrTip,
            modeLabel = "OFFLINE VERIFIED NOTES",
            sourceNote = best.sourceNote
        ) to newCtx
    }

    /**
     * Offline instant search suggestions across all 3 subjects (74 verified topics).
     */
    fun searchTopics(
        query: String,
        preferredSubject: String,
        isHindi: Boolean,
        viewModel: MainViewModel,
        limit: Int = 6
    ): List<Pair<String, String>> {
        val q = query.trim().lowercase(Locale.US)
        if (q.length < 2) return emptyList()
        val hits = mutableListOf<Triple<Int, String, String>>() // score, subject, title

        fun check(subjLabel: String, title: String, intro: String, extras: List<String>) {
            val tl = title.lowercase(Locale.US)
            val il = intro.lowercase(Locale.US)
            val ex = extras.joinToString(" ").lowercase(Locale.US)
            val score = when {
                tl.startsWith(q) -> 100
                tl.contains(q) -> 70
                ex.contains(q) -> 40
                il.contains(q) -> 20
                else -> 0
            }
            if (score > 0) hits.add(Triple(score, subjLabel, title))
        }

        if (preferredSubject == "ALL" || preferredSubject == "BIOLOGY") {
            val label = if (isHindi) "जीव विज्ञान" else "Biology"
            viewModel.getAllTopicsLocalized(isHindi).forEach { check(label, it.title, it.intro, it.terminology) }
        }
        if (preferredSubject == "ALL" || preferredSubject == "CHEMISTRY") {
            val label = if (isHindi) "रसायन" else "Chemistry"
            viewModel.chemistryRepository.getTopics(isHindi).forEach { check(label, it.title, it.intro, it.equations) }
        }
        if (preferredSubject == "ALL" || preferredSubject == "PHYSICS") {
            val label = if (isHindi) "भौतिक" else "Physics"
            viewModel.physicsRepository.getTopics(isHindi).forEach { check(label, it.title, it.intro, it.formulas) }
        }
        return hits.sortedByDescending { it.first }.distinctBy { it.third }.take(limit).map { it.second to it.third }
    }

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
