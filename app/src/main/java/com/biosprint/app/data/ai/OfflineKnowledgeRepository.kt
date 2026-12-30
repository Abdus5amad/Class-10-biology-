package com.biosprint.app.data.ai

import com.biosprint.app.ui.viewmodel.MainViewModel

enum class KnowledgeKind {
    TOPIC,
    DEFINITION,
    FORMULA,
    NUMERICAL,
    COMPARISON
}

/**
 * Single verified local educational knowledge entry used by the 100% Offline Science Tutor.
 * Zero remote calls — populated exclusively from SciSprint's bundled NCERT/BSEB JSON assets.
 */
data class OfflineKnowledgeEntry(
    val id: String,
    val subject: String,          // "BIOLOGY" | "CHEMISTRY" | "PHYSICS"
    val subjectLabel: String,     // "Biology" | "Chemistry" | "Physics"
    val subjectLabelHi: String,   // "जीव विज्ञान" | "रसायन विज्ञान" | "भौतिक विज्ञान"
    val chapterId: String,
    val chapterName: String,
    val chapterNameHi: String = chapterName,
    val kind: KnowledgeKind,
    val title: String,
    val titleHi: String = title,
    val directAnswer: String,
    val directAnswerHi: String = directAnswer,
    val explanation: String = "",
    val explanationHi: String = explanation,
    val keyPoints: List<String> = emptyList(),
    val keyPointsHi: List<String> = keyPoints,
    val terms: List<String> = emptyList(),
    val example: String? = null,
    val exampleHi: String? = example,
    val formulaOrEquation: String? = null,
    val numericalSteps: String? = null,
    val examTip: String? = null,
    val examTipHi: String? = examTip,
    val sourceNote: String,
    val sourceNoteHi: String = sourceNote
) {
    fun localizedTitle(isHindi: Boolean): String =
        if (isHindi && titleHi.isNotBlank()) titleHi else title

    fun localizedSubject(isHindi: Boolean): String =
        if (isHindi) subjectLabelHi else subjectLabel

    fun localizedChapter(isHindi: Boolean): String =
        if (isHindi && chapterNameHi.isNotBlank()) chapterNameHi else chapterName
}

data class ChapterOption(
    val id: String,
    val subject: String,
    val name: String,
    val nameHi: String
)

/**
 * Loads and caches all verified local Class 10 Science knowledge entries from existing
 * bundled repositories (Biology, Chemistry, Physics, Exam Booster, Formulas, Numericals).
 *
 * Pure constructor accepts a pre-built list so JVM unit tests run without Android Context.
 */
class OfflineKnowledgeRepository(
    val entries: List<OfflineKnowledgeEntry>,
    val chapters: List<ChapterOption> = emptyList()
) {
    fun chaptersForSubject(subject: String): List<ChapterOption> =
        if (subject.equals("ALL", ignoreCase = true)) chapters
        else chapters.filter { it.subject.equals(subject, ignoreCase = true) }

    fun entryCountBySubject(): Map<String, Int> =
        entries.groupingBy { it.subject }.eachCount()

    companion object {
        fun fromViewModel(viewModel: MainViewModel): OfflineKnowledgeRepository {
            val allEntries = mutableListOf<OfflineKnowledgeEntry>()
            val chapterOptions = mutableListOf<ChapterOption>()

            // 1. Biology Chapters & Topics (43 verified topics)
            val bioEnChapters = viewModel.chapters
            val bioHiChapters = viewModel.getChaptersLocalized(true).associateBy { it.id }
            val bioChapterMap = bioEnChapters.associateBy { it.id }
            bioEnChapters.forEach { ch ->
                chapterOptions.add(
                    ChapterOption(
                        id = ch.id,
                        subject = "BIOLOGY",
                        name = "${ch.number}: ${ch.title}",
                        nameHi = "${ch.number}: ${bioHiChapters[ch.id]?.title ?: ch.title}"
                    )
                )
            }

            val bioEnTopics = viewModel.allTopics
            val bioHiTopics = viewModel.getAllTopicsLocalized(true).associateBy { it.id }
            bioEnTopics.forEach { tEn ->
                val tHi = bioHiTopics[tEn.id] ?: tEn
                val ch = bioChapterMap[tEn.chapterId]
                val chHi = bioHiChapters[tEn.chapterId]
                allEntries.add(
                    OfflineKnowledgeEntry(
                        id = "bio_topic_${tEn.id}",
                        subject = "BIOLOGY",
                        subjectLabel = "Biology",
                        subjectLabelHi = "जीव विज्ञान",
                        chapterId = tEn.chapterId,
                        chapterName = ch?.title ?: "Biology",
                        chapterNameHi = chHi?.title ?: ch?.title ?: "जीव विज्ञान",
                        kind = KnowledgeKind.TOPIC,
                        title = tEn.title,
                        titleHi = tHi.title,
                        directAnswer = tEn.intro,
                        directAnswerHi = tHi.intro,
                        explanation = tEn.conceptExplanation.ifBlank { tEn.intro },
                        explanationHi = tHi.conceptExplanation.ifBlank { tHi.intro },
                        keyPoints = tEn.notes,
                        keyPointsHi = tHi.notes,
                        terms = (tEn.terminology + tHi.terminology).distinct(),
                        example = tEn.dailyExamples.firstOrNull(),
                        exampleHi = tHi.dailyExamples.firstOrNull() ?: tEn.dailyExamples.firstOrNull(),
                        formulaOrEquation = null,
                        examTip = tEn.examPoints.firstOrNull(),
                        examTipHi = tHi.examPoints.firstOrNull() ?: tEn.examPoints.firstOrNull(),
                        sourceNote = "Verified from SciSprint Biology NCERT offline pack",
                        sourceNoteHi = "SciSprint जीव विज्ञान NCERT ऑफ़लाइन पैक से सत्यापित"
                    )
                )
            }

            // 2. Biology Exam Booster Definitions (13 verified definitions)
            viewModel.examBooster.definitions.forEachIndexed { idx, d ->
                allEntries.add(
                    OfflineKnowledgeEntry(
                        id = "bio_def_$idx",
                        subject = "BIOLOGY",
                        subjectLabel = "Biology",
                        subjectLabelHi = "जीव विज्ञान",
                        chapterId = "bio_booster",
                        chapterName = d.chapter.ifBlank { "Biology Definitions" },
                        chapterNameHi = d.chapter.ifBlank { "जीव विज्ञान परिभाषाएँ" },
                        kind = KnowledgeKind.DEFINITION,
                        title = d.term,
                        titleHi = d.term,
                        directAnswer = d.definition,
                        directAnswerHi = d.definition,
                        terms = listOf(d.term),
                        examTip = d.chapter.takeIf { it.isNotBlank() }?.let { "Important Class 10 definition ($it)" },
                        examTipHi = d.chapter.takeIf { it.isNotBlank() }?.let { "महत्वपूर्ण कक्षा 10 परिभाषा ($it)" },
                        sourceNote = "Verified from SciSprint Exam Booster Definitions",
                        sourceNoteHi = "SciSprint एग्ज़ाम बूस्टर परिभाषाओं से सत्यापित"
                    )
                )
            }

            // 3. Biology Exam Booster Comparison Tables (7 verified comparisons)
            viewModel.examBooster.differences.forEachIndexed { idx, diff ->
                val rows = diff.rows.map { r ->
                    if (r.size >= 2) "${diff.leftHeader}: ${r[0]}  |  ${diff.rightHeader}: ${r[1]}"
                    else r.joinToString(" | ")
                }
                allEntries.add(
                    OfflineKnowledgeEntry(
                        id = "bio_diff_$idx",
                        subject = "BIOLOGY",
                        subjectLabel = "Biology",
                        subjectLabelHi = "जीव विज्ञान",
                        chapterId = "bio_booster",
                        chapterName = "Comparisons & Differences",
                        chapterNameHi = "तुलना एवं अंतर",
                        kind = KnowledgeKind.COMPARISON,
                        title = diff.title,
                        titleHi = diff.title,
                        directAnswer = "${diff.leftHeader} vs ${diff.rightHeader} comparison:",
                        directAnswerHi = "${diff.leftHeader} और ${diff.rightHeader} में मुख्य अंतर:",
                        keyPoints = rows,
                        keyPointsHi = rows,
                        terms = listOf(diff.leftHeader, diff.rightHeader),
                        sourceNote = "Verified from SciSprint Comparison Table",
                        sourceNoteHi = "SciSprint तुलना तालिका से सत्यापित"
                    )
                )
            }

            // 4. Chemistry Chapters & Topics (15 verified topics)
            val chemRepo = viewModel.chemistryRepository
            val chemChMap = chemRepo.chapters.associateBy { it.id }
            chemRepo.chapters.forEach { ch ->
                chapterOptions.add(
                    ChapterOption(
                        id = ch.id,
                        subject = "CHEMISTRY",
                        name = "${ch.number}: ${ch.title}",
                        nameHi = "${ch.number}: ${ch.hindiTitle.ifBlank { ch.title }}"
                    )
                )
            }

            val chemEnTopics = chemRepo.topics
            val chemHiTopics = chemRepo.getTopics(true).associateBy { it.id }
            chemEnTopics.forEach { tEn ->
                val tHi = chemHiTopics[tEn.id] ?: tEn
                val ch = chemChMap[tEn.chapterId]
                allEntries.add(
                    OfflineKnowledgeEntry(
                        id = "chem_topic_${tEn.id}",
                        subject = "CHEMISTRY",
                        subjectLabel = "Chemistry",
                        subjectLabelHi = "रसायन विज्ञान",
                        chapterId = tEn.chapterId,
                        chapterName = ch?.title ?: "Chemistry",
                        chapterNameHi = ch?.hindiTitle?.ifBlank { ch.title } ?: "रसायन विज्ञान",
                        kind = KnowledgeKind.TOPIC,
                        title = tEn.title,
                        titleHi = tHi.title,
                        directAnswer = tEn.intro,
                        directAnswerHi = tHi.intro,
                        keyPoints = tEn.notes,
                        keyPointsHi = tHi.notes,
                        terms = (tEn.equations + listOf(tEn.title, tHi.title)).distinct(),
                        example = tEn.equations.getOrNull(1),
                        exampleHi = tHi.equations.getOrNull(1) ?: tEn.equations.getOrNull(1),
                        formulaOrEquation = tEn.equations.firstOrNull(),
                        examTip = tEn.examPoint.ifBlank { tEn.memoryTrick }.takeIf { it.isNotBlank() },
                        examTipHi = tHi.examPoint.ifBlank { tHi.memoryTrick }.takeIf { it.isNotBlank() },
                        sourceNote = "Verified from SciSprint Chemistry NCERT offline pack",
                        sourceNoteHi = "SciSprint रसायन विज्ञान NCERT ऑफ़लाइन पैक से सत्यापित"
                    )
                )
            }

            // 5. Chemistry Definitions (21 verified definitions)
            chemRepo.definitions.forEachIndexed { idx, d ->
                val chMatch = chemRepo.chapters.firstOrNull { d.chapter.contains(it.title, ignoreCase = true) }
                allEntries.add(
                    OfflineKnowledgeEntry(
                        id = "chem_def_$idx",
                        subject = "CHEMISTRY",
                        subjectLabel = "Chemistry",
                        subjectLabelHi = "रसायन विज्ञान",
                        chapterId = chMatch?.id ?: "chem_defs",
                        chapterName = d.chapter.ifBlank { "Chemistry Definitions" },
                        chapterNameHi = chMatch?.hindiTitle?.ifBlank { d.chapter } ?: d.chapter,
                        kind = KnowledgeKind.DEFINITION,
                        title = d.term,
                        titleHi = d.hindi.ifBlank { d.term },
                        directAnswer = d.definition,
                        directAnswerHi = if (d.hindi.isNotBlank()) "${d.hindi}: ${d.definition}" else d.definition,
                        terms = listOfNotNull(d.term, d.hindi.takeIf { it.isNotBlank() }),
                        example = d.example.takeIf { it.isNotBlank() },
                        exampleHi = d.example.takeIf { it.isNotBlank() },
                        sourceNote = "Verified from SciSprint Chemistry Definitions",
                        sourceNoteHi = "SciSprint रसायन विज्ञान परिभाषाओं से सत्यापित"
                    )
                )
            }

            // 6. Physics Chapters & Topics (16 verified topics)
            val physRepo = viewModel.physicsRepository
            val physChMap = physRepo.chapters.associateBy { it.id }
            physRepo.chapters.forEach { ch ->
                chapterOptions.add(
                    ChapterOption(
                        id = ch.id,
                        subject = "PHYSICS",
                        name = "${ch.number}: ${ch.title}",
                        nameHi = "${ch.number}: ${ch.hindiTitle.ifBlank { ch.title }}"
                    )
                )
            }

            val physEnTopics = physRepo.topics
            val physHiTopics = physRepo.getTopics(true).associateBy { it.id }
            physEnTopics.forEach { tEn ->
                val tHi = physHiTopics[tEn.id] ?: tEn
                val ch = physChMap[tEn.chapterId]
                allEntries.add(
                    OfflineKnowledgeEntry(
                        id = "phys_topic_${tEn.id}",
                        subject = "PHYSICS",
                        subjectLabel = "Physics",
                        subjectLabelHi = "भौतिक विज्ञान",
                        chapterId = tEn.chapterId,
                        chapterName = ch?.title ?: "Physics",
                        chapterNameHi = ch?.hindiTitle?.ifBlank { ch.title } ?: "भौतिक विज्ञान",
                        kind = KnowledgeKind.TOPIC,
                        title = tEn.title,
                        titleHi = tHi.title,
                        directAnswer = tEn.intro,
                        directAnswerHi = tHi.intro,
                        keyPoints = tEn.notes,
                        keyPointsHi = tHi.notes,
                        terms = (tEn.formulas + listOf(tEn.title, tHi.title)).distinct(),
                        example = tEn.formulas.getOrNull(1),
                        exampleHi = tHi.formulas.getOrNull(1) ?: tEn.formulas.getOrNull(1),
                        formulaOrEquation = tEn.formulas.firstOrNull(),
                        examTip = tEn.memoryTrick.takeIf { it.isNotBlank() },
                        examTipHi = tHi.memoryTrick.takeIf { it.isNotBlank() },
                        sourceNote = "Verified from SciSprint Physics NCERT offline pack",
                        sourceNoteHi = "SciSprint भौतिक विज्ञान NCERT ऑफ़लाइन पैक से सत्यापित"
                    )
                )
            }

            // 7. Physics Formulas (12 verified formulas)
            val physEnFormulas = physRepo.formulas
            val physHiFormulas = physRepo.getFormulas(true)
            physEnFormulas.forEachIndexed { idx, fEn ->
                val fHi = physHiFormulas.getOrElse(idx) { fEn }
                val chMatch = physRepo.chapters.firstOrNull { fEn.chapter.contains(it.title, ignoreCase = true) }
                allEntries.add(
                    OfflineKnowledgeEntry(
                        id = "phys_formula_$idx",
                        subject = "PHYSICS",
                        subjectLabel = "Physics",
                        subjectLabelHi = "भौतिक विज्ञान",
                        chapterId = chMatch?.id ?: "phys_formulas",
                        chapterName = fEn.chapter.ifBlank { "Physics Formulas" },
                        chapterNameHi = fHi.chapter.ifBlank { fEn.chapter },
                        kind = KnowledgeKind.FORMULA,
                        title = fEn.name,
                        titleHi = fHi.name,
                        directAnswer = "${fEn.name}: ${fEn.expr}",
                        directAnswerHi = "${fHi.name}: ${fHi.expr}",
                        explanation = "Symbols: ${fEn.symbols}\nSI Unit: ${fEn.unit}\nUsed for: ${fEn.use}",
                        explanationHi = "प्रतीक: ${fHi.symbols}\nSI मात्रक: ${fHi.unit}\nउपयोग: ${fHi.use}",
                        terms = listOf(fEn.name, fHi.name, fEn.expr, fEn.unit).distinct(),
                        example = fEn.example.takeIf { it.isNotBlank() },
                        exampleHi = fHi.example.takeIf { it.isNotBlank() },
                        formulaOrEquation = "${fEn.expr}  (SI Unit: ${fEn.unit})",
                        sourceNote = "Verified from SciSprint Physics Formula Bank",
                        sourceNoteHi = "SciSprint भौतिक विज्ञान सूत्र बैंक से सत्यापित"
                    )
                )
            }

            // 8. Physics Worked Numericals (10 verified numericals)
            val physEnNums = physRepo.numericals
            val physHiNums = physRepo.getNumericals(true)
            physEnNums.forEachIndexed { idx, nEn ->
                val nHi = physHiNums.getOrElse(idx) { nEn }
                val chMatch = physRepo.chapters.firstOrNull { nEn.chapter.contains(it.title, ignoreCase = true) }
                allEntries.add(
                    OfflineKnowledgeEntry(
                        id = "phys_num_${nEn.id}",
                        subject = "PHYSICS",
                        subjectLabel = "Physics",
                        subjectLabelHi = "भौतिक विज्ञान",
                        chapterId = chMatch?.id ?: "phys_numericals",
                        chapterName = nEn.chapter.ifBlank { "Physics Numericals" },
                        chapterNameHi = nHi.chapter.ifBlank { nEn.chapter },
                        kind = KnowledgeKind.NUMERICAL,
                        title = nEn.prompt,
                        titleHi = nHi.prompt,
                        directAnswer = "Final Answer: ${nEn.answer}",
                        directAnswerHi = "अंतिम उत्तर: ${nHi.answer}",
                        explanation = "Given: ${nEn.given}",
                        explanationHi = "दिया है: ${nHi.given}",
                        formulaOrEquation = nEn.formula,
                        numericalSteps = nEn.steps,
                        examTip = nEn.hint.takeIf { it.isNotBlank() },
                        examTipHi = nHi.hint.takeIf { it.isNotBlank() },
                        terms = listOf(nEn.chapter, nEn.formula, nEn.level),
                        sourceNote = "Verified Physics Numerical (${nEn.level})",
                        sourceNoteHi = "सत्यापित भौतिक विज्ञान संख्यात्मक प्रश्न (${nHi.level})"
                    )
                )
            }

            // 9. Physics Definitions (18 verified definitions)
            physRepo.definitions.forEachIndexed { idx, d ->
                val chMatch = physRepo.chapters.firstOrNull { d.chapter.contains(it.title, ignoreCase = true) }
                allEntries.add(
                    OfflineKnowledgeEntry(
                        id = "phys_def_$idx",
                        subject = "PHYSICS",
                        subjectLabel = "Physics",
                        subjectLabelHi = "भौतिक विज्ञान",
                        chapterId = chMatch?.id ?: "phys_defs",
                        chapterName = d.chapter.ifBlank { "Physics Definitions" },
                        chapterNameHi = chMatch?.hindiTitle?.ifBlank { d.chapter } ?: d.chapter,
                        kind = KnowledgeKind.DEFINITION,
                        title = d.term,
                        titleHi = d.hindi.ifBlank { d.term },
                        directAnswer = d.definition,
                        directAnswerHi = if (d.hindi.isNotBlank()) "${d.hindi}: ${d.definition}" else d.definition,
                        terms = listOfNotNull(d.term, d.hindi.takeIf { it.isNotBlank() }),
                        example = d.example.takeIf { it.isNotBlank() },
                        exampleHi = d.example.takeIf { it.isNotBlank() },
                        sourceNote = "Verified from SciSprint Physics Definitions",
                        sourceNoteHi = "SciSprint भौतिक विज्ञान परिभाषाओं से सत्यापित"
                    )
                )
            }

            return OfflineKnowledgeRepository(entries = allEntries, chapters = chapterOptions)
        }
    }
}
