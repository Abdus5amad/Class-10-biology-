package com.biosprint.app.data.ai

import kotlin.math.abs

enum class MatchConfidence {
    INTENT,
    VERIFIED,
    APPROXIMATE,
    LOW_CONFIDENCE
}

data class TutorMatchResult(
    val confidence: MatchConfidence,
    val score: Int,
    val entry: OfflineKnowledgeEntry? = null,
    val relatedEntries: List<OfflineKnowledgeEntry> = emptyList(),
    val intentTitle: String? = null,
    val intentBody: String? = null,
    val intentSource: String? = null,
    val intentSubject: String? = null,
    val detectedSpellCorrections: Map<String, String> = emptyMap()
)

/**
 * Bilingual (English + Hindi + Hinglish) question normalizer, intent detector,
 * fuzzy spell corrector, synonym expander, and weighted relevance ranker.
 */
class TutorQuestionMatcher(
    private val repository: OfflineKnowledgeRepository,
    private val index: TutorSearchIndex
) {
    private val stopWords = setOf(
        "what", "when", "where", "which", "who", "whom", "whose", "why", "how",
        "is", "are", "was", "were", "am", "be", "been", "being",
        "do", "does", "did", "done", "doing", "can", "could", "will", "would", "shall", "should",
        "the", "a", "an", "and", "or", "but", "if", "then", "than", "of", "in", "on", "at", "to",
        "for", "from", "by", "with", "about", "into", "between", "under", "over",
        "explain", "define", "describe", "tell", "give", "show", "write", "name", "list",
        "please", "help", "simple", "easy", "short", "brief", "detail", "details", "meaning",
        "notes", "process", "state", "formula", "equation",
        "kya", "hota", "hote", "hoti", "hai", "hain", "batao", "samjhao", "samjhaiye", "mujhe",
        "क्या", "है", "हैं", "होता", "होती", "होते", "बताओ", "समझाओ", "समझाइए", "किसे", "कहते", "की", "का", "के", "में", "से", "को", "पर", "और", "प्रक्रिया"
    )

    private val greetingPhrases = listOf(
        "assalamu alaikum", "assalam o alaikum", "asalamualaikum", "salam",
        "good morning", "good afternoon", "good evening", "good night",
        "hello", "hii", "hiii", "hi", "hey", "heyy", "namaste", "namaskar", "नमस्ते"
    )

    private val thanksPhrases = listOf(
        "thank you", "thanks", "thx", "shukriya", "dhanyawad", "jazakallah", "धन्यवाद", "शुक्रिया"
    )

    private val synonymGroups: List<Pair<List<String>, List<String>>> = listOf(
        listOf("photosynthesis", "photo synthesis", "prepare their food", "make their food", "प्रकाश संश्लेषण", "प्रकाशसंश्लेषण", "chlorophyll", "chloroplast", "पौधों में प्रकाश") to
            listOf("photosynthesis", "autotrophic", "chlorophyll", "प्रकाश", "संश्लेषण"),
        listOf("ohm", "ओम", "ओम का नियम", "v = ir", "v=ir", "voltage increases", "electric current ohm") to
            listOf("ohm", "ओम", "potential", "resistance", "current"),
        listOf("acid", "acids", "अम्ल", "litmus", "ph scale", "ph value", "क्षार", "क्षारक", "base", "bases", "neutralisation", "neutralization") to
            listOf("acid", "base", "ph", "neutralisation", "अम्ल", "क्षारक"),
        listOf("kidney", "urine", "excretion", "किडनी", "वृक्क", "नेफ्रॉन", "nephron", "उत्सर्जन") to
            listOf("nephron", "excretion", "kidney", "नेफ्रॉन", "उत्सर्जन"),
        listOf("heart", "blood circulation", "हृदय", "double circulation", "दोहरा परिसंचरण") to
            listOf("heart", "circulation", "हृदय"),
        listOf("sky appear blue", "blue sky", "scattering", "tyndall", "आकाश नीला", "प्रकीर्णन") to
            listOf("scattering", "tyndall", "प्रकीर्णन"),
        listOf("mirror formula", "concave mirror", "convex mirror", "lens formula", "दर्पण सूत्र", "लेंस सूत्र") to
            listOf("mirror", "lens", "दर्पण", "लेंस"),
        listOf("refraction", "snell", "refractive index", "अपवर्तन", "स्नेल") to
            listOf("refraction", "refractive", "अपवर्तन"),
        listOf("covalent", "catenation", "tetravalency", "carbon", "सहसंयोजक", "कार्बन") to
            listOf("covalent", "catenation", "carbon", "कार्बन", "सहसंयोजक"),
        listOf("corrosion", "rusting", "galvanisation", "संक्षारण", "जंग") to
            listOf("corrosion", "rusting", "संक्षारण"),
        listOf("heredity", "mendel", "monohybrid", "sex determination", "आनुवंशिकता", "मेंडल") to
            listOf("heredity", "mendel", "आनुवंशिकता"),
        listOf("food chain", "trophic", "ozone", "ecosystem", "खाद्य श्रृंखला", "ओज़ोन", "पारितंत्र") to
            listOf("food", "chain", "ozone", "ecosystem", "पारितंत्र", "ओज़ोन"),
        listOf("solenoid", "electromagnet", "fleming", "magnetic field", "परिनालिका", "चुंबकीय") to
            listOf("solenoid", "magnetic", "fleming", "चुंबकीय"),
        listOf("respiration", "aerobic", "anaerobic", "atp", "श्वसन") to
            listOf("respiration", "aerobic", "anaerobic", "श्वसन"),
        listOf("digestive", "digestion", "stomach", "bile", "villi", "पाचन") to
            listOf("digestion", "digestive", "पाचन"),
        listOf("arteries and veins", "artery and vein", "artery vs vein", "धमनी और शिरा") to
            listOf("arteries", "veins")
    )

    private val coreSpellVocab = setOf(
        "photosynthesis", "chlorophyll", "chloroplast", "respiration", "digestion", "digestive",
        "excretion", "nephron", "neuron", "cerebrum", "cerebellum", "medulla", "reflex",
        "heredity", "variation", "mendel", "ecosystem", "ozone", "acid", "acids", "base", "bases",
        "corrosion", "rusting", "oxidation", "reduction", "covalent", "catenation", "refraction",
        "reflection", "mirror", "lens", "myopia", "hypermetropia", "electricity", "current",
        "resistance", "resistivity", "solenoid", "magnetic", "arteries", "veins", "xylem", "phloem",
        "neutralisation", "displacement", "decomposition", "reproduction"
    )

    fun match(
        query: String,
        subjectFilter: String,
        chapterFilter: String?,
        isHindi: Boolean,
        context: TutorConversationContext
    ): TutorMatchResult {
        val normalized = TutorSearchIndex.normalize(query)

        // 0. Empty input
        if (normalized.isEmpty()) {
            return TutorMatchResult(
                confidence = MatchConfidence.INTENT,
                score = 100,
                intentSubject = if (isHindi) "SciSprint ऑफ़लाइन ट्यूटर" else "SciSprint Offline Tutor",
                intentTitle = if (isHindi) "अपना प्रश्न लिखें" else "Please enter a question",
                intentBody = if (isHindi) {
                    "उदाहरण: \"प्रकाश संश्लेषण क्या है?\", \"ओम का नियम\", या \"अम्ल और क्षारक समझाओ\"।"
                } else {
                    "Try asking: \"What is photosynthesis?\", \"What is Ohm's law?\", or \"Explain acids and bases.\""
                },
                intentSource = if (isHindi) "स्थानीय इनपुट जाँच" else "Local input check"
            )
        }

        // 1. Greeting intent (never searches NCERT notes)
        val wordCount = normalized.split(" ").size
        val isGreeting = wordCount <= 4 && greetingPhrases.any { g ->
            normalized == g || normalized.startsWith("$g ") || normalized.endsWith(" $g")
        }
        if (isGreeting) {
            val replyText = when {
                normalized.contains("salam") ->
                    "Wa Alaikum Assalam! Welcome to SciSprint. I'm your 100% Offline Science Tutor — ask me anything about Class 10 Biology, Chemistry, or Physics."
                isHindi ->
                    "नमस्ते! SciSprint में आपका स्वागत है। मैं आपका 100% ऑफ़लाइन साइंस ट्यूटर हूँ। बिना इंटरनेट के कक्षा 10 जीव विज्ञान, रसायन विज्ञान या भौतिक विज्ञान से कुछ भी पूछें।"
                else ->
                    "Hello! Welcome to SciSprint. I'm your 100% Offline Science Tutor. Ask me anything about Class 10 Biology, Chemistry, or Physics — no internet required."
            }
            return TutorMatchResult(
                confidence = MatchConfidence.INTENT,
                score = 100,
                intentSubject = if (isHindi) "ऑफ़लाइन ट्यूटर" else "Offline Tutor",
                intentTitle = if (isHindi) "स्वागत है!" else "Welcome!",
                intentBody = replyText,
                intentSource = if (isHindi) "स्थानीय अभिवादन पहचान" else "Greeting detected locally"
            )
        }

        // 2. Thanks intent
        val isThanks = wordCount <= 5 && thanksPhrases.any { t ->
            normalized == t || normalized.contains(t)
        }
        if (isThanks) {
            return TutorMatchResult(
                confidence = MatchConfidence.INTENT,
                score = 100,
                intentSubject = if (isHindi) "ऑफ़लाइन ट्यूटर" else "Offline Tutor",
                intentTitle = if (isHindi) "आपका स्वागत है!" else "You're welcome!",
                intentBody = if (isHindi) "पढ़ाई जारी रखें! कोई और प्रश्न हो तो ज़रूर पूछें।" else "You're welcome! Keep learning — ask your next Class 10 Science question anytime.",
                intentSource = if (isHindi) "स्थानीय पहचान" else "Intent detected locally"
            )
        }

        // 3. Scientific distinction check (never confuse Nephrology with Nephron)
        if (normalized.contains("nephrology")) {
            return TutorMatchResult(
                confidence = MatchConfidence.VERIFIED,
                score = 95,
                intentSubject = if (isHindi) "जीव विज्ञान (संदर्भ स्पष्टीकरण)" else "Biology (Term Distinction)",
                intentTitle = if (isHindi) "नेफ्रोलॉजी बनाम नेफ्रॉन" else "Nephrology vs Nephron",
                intentBody = if (isHindi) {
                    "नेफ्रोलॉजी (Nephrology) चिकित्सा विज्ञान की वह शाखा है जो गुर्दे (वृक्क) के रोगों और उनके उपचार का अध्ययन करती है।\n\nमहत्वपूर्ण अंतर: यह 'नेफ्रॉन' (Nephron) से अलग है, जो गुर्दे की सूक्ष्म छनन इकाई है (कक्षा 10 NCERT अध्याय 5)।"
                } else {
                    "Nephrology is the branch of medicine dealing with kidney diseases and their treatment.\n\nImportant distinction: do not confuse it with Nephron — a nephron is the microscopic filtration unit of the kidney studied in Class 10 NCERT Life Processes."
                },
                intentSource = "Verified term distinction"
            )
        }

        // 4. Follow-up intent using conversation context
        val isFollowUp = normalized.contains("where does it") ||
            normalized.contains("where do they") ||
            normalized.contains("in hindi") ||
            normalized.contains("give example") ||
            normalized.contains("example of it") ||
            normalized == "example" ||
            normalized == "formula" ||
            normalized == "why"
        if (isFollowUp && context.lastTitle != null) {
            val followBody = when {
                normalized.contains("where does it") || normalized.contains("where do they") -> {
                    context.lastNotes.firstOrNull {
                        it.contains("chloroplast", true) || it.contains("mitochondria", true) ||
                            it.contains("kidney", true) || it.contains("stomata", true) ||
                            it.contains("oviduct", true) || it.contains("nucleus", true) ||
                            it.contains("occurs", true) || it.contains("takes place", true)
                    } ?: context.lastIntro.orEmpty()
                }
                normalized.contains("hindi") -> {
                    "सरल सारांश (${context.lastTitle}):\n${context.lastIntro.orEmpty()}\n\n${context.lastNotes.take(3).joinToString("\n") { "• $it" }}"
                }
                normalized.contains("example") -> context.lastExample ?: context.lastNotes.lastOrNull() ?: "See Quick Notes for examples."
                normalized.contains("formula") -> context.lastFormulaOrTip ?: "No specific formula stored for this topic."
                else -> context.lastIntro.orEmpty()
            }
            return TutorMatchResult(
                confidence = MatchConfidence.VERIFIED,
                score = 80,
                intentSubject = context.lastSubject ?: "Class 10 Science",
                intentTitle = "Follow-up: ${context.lastTitle}",
                intentBody = followBody,
                intentSource = if (isHindi) "पिछले प्रश्न के संदर्भ से उत्तर" else "Answered from previous local context"
            )
        }

        // 5. Tokenize + stop-word filter + spelling correction + bilingual synonym expansion
        val allVocab = index.knownVocabulary() + coreSpellVocab
        val corrections = mutableMapOf<String, String>()
        val rawTokens = TutorSearchIndex.tokenize(query)
            .filter { it !in stopWords }
            .map { tok ->
                val fixed = correctToken(tok, allVocab)
                if (fixed != tok) corrections[tok] = fixed
                fixed
            }
            .toMutableSet()

        val expandedTokens = rawTokens.toMutableSet()
        val correctedPhrase = rawTokens.joinToString(" ")
        for ((triggers, expansions) in synonymGroups) {
            if (triggers.any { normalized.contains(it) || correctedPhrase.contains(it) }) {
                expandedTokens.addAll(expansions)
            }
        }

        val candidates = index.candidateIndices(expandedTokens, subjectFilter, chapterFilter)
        val effectivePhrase = if (rawTokens.isEmpty()) normalized else rawTokens.joinToString(" ")

        val scored = mutableListOf<Pair<Int, OfflineKnowledgeEntry>>()
        for (idx in candidates) {
            val e = repository.entries[idx]
            val sc = scoreEntry(e, normalized, effectivePhrase, expandedTokens)
            if (sc > 0) scored.add(sc to e)
        }
        scored.sortByDescending { it.first }

        val best = scored.firstOrNull()
        val related = scored.drop(1).map { it.second }.distinctBy { it.title }.take(4)

        if (best == null || best.first < 20) {
            val fallbackRelated = if (related.isNotEmpty()) related else {
                repository.entries
                    .filter {
                        (subjectFilter.equals("ALL", true) || it.subject.equals(subjectFilter, true)) &&
                            (chapterFilter.isNullOrBlank() || chapterFilter.equals("ALL", true) || it.chapterId == chapterFilter)
                    }
                    .take(4)
            }
            return TutorMatchResult(
                confidence = MatchConfidence.LOW_CONFIDENCE,
                score = best?.first ?: 0,
                entry = null,
                relatedEntries = fallbackRelated,
                detectedSpellCorrections = corrections
            )
        }

        val confidence = if (best.first >= 45) MatchConfidence.VERIFIED else MatchConfidence.APPROXIMATE
        return TutorMatchResult(
            confidence = confidence,
            score = best.first,
            entry = best.second,
            relatedEntries = related,
            detectedSpellCorrections = corrections
        )
    }

    private fun scoreEntry(
        entry: OfflineKnowledgeEntry,
        rawNormalized: String,
        effectivePhrase: String,
        tokens: Set<String>
    ): Int {
        val titleEn = TutorSearchIndex.normalize(entry.title)
        val titleHi = TutorSearchIndex.normalize(entry.titleHi)
        val ansEn = TutorSearchIndex.normalize(entry.directAnswer)
        val ansHi = TutorSearchIndex.normalize(entry.directAnswerHi)
        val notesEn = TutorSearchIndex.normalize(entry.keyPoints.joinToString(" "))
        val notesHi = TutorSearchIndex.normalize(entry.keyPointsHi.joinToString(" "))
        val terms = TutorSearchIndex.normalize(entry.terms.joinToString(" "))
        val formula = TutorSearchIndex.normalize(entry.formulaOrEquation.orEmpty())

        var score = 0
        if (effectivePhrase.isNotBlank()) {
            if (titleEn == effectivePhrase || titleHi == effectivePhrase) score += 140
            else if (titleEn.contains(effectivePhrase) || titleHi.contains(effectivePhrase)) score += 95
            else if (rawNormalized.contains(titleEn) && titleEn.length >= 4) score += 85
            else if (rawNormalized.contains(titleHi) && titleHi.length >= 4) score += 85
        }

        for (tok in tokens) {
            if (tok.length < 2) continue
            val isShortKey = tok == "ph" || tok == "o2" || tok == "co2" || tok == "ir"
            if (tok.length < 3 && !isShortKey) continue

            val wordHitTitleEn = containsWord(titleEn, tok)
            val wordHitTitleHi = titleHi.contains(tok)
            when {
                wordHitTitleEn || wordHitTitleHi -> score += 45
                titleEn.contains(tok) -> score += 25
            }
            if (terms.contains(tok) || formula.contains(tok)) score += 30
            if (ansEn.contains(tok) || ansHi.contains(tok)) score += 10
            if (notesEn.contains(tok) || notesHi.contains(tok)) score += 6
        }

        // Slight boost for exact formulas/definitions/numericals when user asks for them
        if (entry.kind == KnowledgeKind.FORMULA &&
            (rawNormalized.contains("formula") || rawNormalized.contains("सूत्र"))
        ) {
            score += 20
        }
        if (entry.kind == KnowledgeKind.NUMERICAL &&
            (rawNormalized.contains("numerical") || rawNormalized.contains("calculate") || rawNormalized.contains("find"))
        ) {
            score += 20
        }
        if (entry.kind == KnowledgeKind.COMPARISON &&
            (rawNormalized.contains("difference") || rawNormalized.contains("compare") || rawNormalized.contains("vs") || rawNormalized.contains("अंतर"))
        ) {
            score += 25
        }

        return score
    }

    private fun containsWord(haystack: String, word: String): Boolean {
        if (haystack.isEmpty() || word.isEmpty()) return false
        return Regex("\\b${Regex.escape(word)}\\b").containsMatchIn(haystack)
    }

    private fun correctToken(tok: String, vocab: Set<String>): String {
        if (tok.length < 5 || !tok.all { it in 'a'..'z' } || tok in vocab) return tok
        var bestWord = tok
        var bestDist = 3
        for (candidate in vocab) {
            if (abs(candidate.length - tok.length) > 2) continue
            val d = levenshtein(tok, candidate)
            if (d < bestDist) {
                bestDist = d
                bestWord = candidate
            }
        }
        return if (bestDist <= 2) bestWord else tok
    }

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
}
