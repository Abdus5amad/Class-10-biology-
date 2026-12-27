package com.biosprint.app.data.model

/**
 * Explicit Board Curriculum Mapping for CBSE (NCERT) vs Bihar Board (BSEB).
 * Does NOT fabricate historical PYQ examination years.
 */
data class BoardChapterNote(
    val boardLabelEn: String,
    val boardLabelHi: String,
    val syllabusNoteEn: String,
    val syllabusNoteHi: String
)

object BoardCurriculum {
    fun isBiharBoard(selectedBoard: String): Boolean =
        selectedBoard.contains("Bihar", ignoreCase = true) || selectedBoard.contains("BSEB", ignoreCase = true)

    fun boardDisplayName(selectedBoard: String, isHindi: Boolean): String = when {
        isBiharBoard(selectedBoard) && isHindi -> "बिहार बोर्ड (BSEB)"
        isBiharBoard(selectedBoard) -> "Bihar Board (BSEB)"
        isHindi -> "CBSE (NCERT)"
        else -> "CBSE (NCERT)"
    }

    fun subjectSubtitle(subject: String, selectedBoard: String, chapterCount: Int, topicCount: Int, isHindi: Boolean): String {
        val board = boardDisplayName(selectedBoard, isHindi)
        return if (isHindi) {
            when (subject.uppercase()) {
                "CHEMISTRY" -> "कक्षा 10 रसायन विज्ञान · $board · $chapterCount अध्याय · $topicCount विषय"
                "PHYSICS" -> "कक्षा 10 भौतिक विज्ञान · $board · $chapterCount अध्याय · $topicCount विषय"
                else -> "कक्षा 10 जीव विज्ञान · $board · $chapterCount अध्याय · $topicCount विषय"
            }
        } else {
            when (subject.uppercase()) {
                "CHEMISTRY" -> "Class 10 Chemistry · $board · $chapterCount Chapters · $topicCount Topics"
                "PHYSICS" -> "Class 10 Physics · $board · $chapterCount Chapters · $topicCount Topics"
                else -> "Class 10 Biology · $board · $chapterCount Chapters · $topicCount Topics"
            }
        }
    }

    fun chapterBoardNote(chapterId: String, selectedBoard: String): BoardChapterNote {
        val isBseb = isBiharBoard(selectedBoard)
        return when {
            chapterId == "chem_extra" && isBseb -> BoardChapterNote(
                boardLabelEn = "BSEB Syllabus Chapter",
                boardLabelHi = "BSEB पाठ्यक्रम अध्याय",
                syllabusNoteEn = "Included in Bihar Board (BSEB) Class 10 Science syllabus. Enrichment only for CBSE.",
                syllabusNoteHi = "बिहार बोर्ड (BSEB) कक्षा 10 विज्ञान पाठ्यक्रम में शामिल। CBSE में केवल अतिरिक्त अध्ययन।"
            )
            chapterId == "chem_extra" -> BoardChapterNote(
                boardLabelEn = "Non-Board Enrichment (CBSE)",
                boardLabelHi = "अतिरिक्त अध्ययन (CBSE)",
                syllabusNoteEn = "Removed from current CBSE rationalised syllabus; kept for concept building & Bihar Board.",
                syllabusNoteHi = "वर्तमान CBSE संशोधित पाठ्यक्रम से हटाया गया; अवधारणा समझने व बिहार बोर्ड के लिए उपयोगी।"
            )
            isBseb -> BoardChapterNote(
                boardLabelEn = "Bihar Board (BSEB) Core",
                boardLabelHi = "बिहार बोर्ड (BSEB) मुख्य",
                syllabusNoteEn = "Aligned with SCERT/NCERT Bihar Class 10 Science textbook pattern (objective + subjective).",
                syllabusNoteHi = "SCERT/NCERT बिहार कक्षा 10 विज्ञान पाठ्यपुस्तक पैटर्न (वस्तुनिष्ठ + लघु/दीर्घ प्रश्न) के अनुरूप।"
            )
            else -> BoardChapterNote(
                boardLabelEn = "CBSE NCERT Core",
                boardLabelHi = "CBSE NCERT मुख्य",
                syllabusNoteEn = "Aligned with current rationalised NCERT Class 10 Science syllabus.",
                syllabusNoteHi = "वर्तमान संशोधित NCERT कक्षा 10 विज्ञान पाठ्यक्रम के अनुरूप।"
            )
        }
    }
}
