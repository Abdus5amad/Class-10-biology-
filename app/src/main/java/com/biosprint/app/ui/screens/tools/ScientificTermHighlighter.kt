package com.biosprint.app.ui.screens.tools

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import com.biosprint.app.ui.theme.NotebookPaperTokens

/**
 * Semantic annotator that applies natural handwritten underlines ONLY to verified
 * Class 10 Science terms (Biology, Chemistry & Physics — English & Hindi).
 *
 * - Matches whole words/phrases longest-first (never underlines connecting words).
 * - Preserves natural word wrapping across multiple lines.
 * - Avoids underlining entire paragraphs.
 */
object ScientificTermHighlighter {

    private val underlineStyle = SpanStyle(
        textDecoration = TextDecoration.Underline,
        fontWeight = FontWeight.Bold,
        color = NotebookPaperTokens.inkTermUnderline
    )

    // Curated NCERT Class 10 scientific terminology (EN + Hindi Devanagari), sorted longest-first.
    private val coreTerms: List<String> = listOf(
        // Biology — Endocrine, Nervous, Life Processes, Reproduction, Heredity, Environment
        "Bowman's capsule", "double circulation", "anaerobic respiration", "aerobic respiration",
        "autotrophic nutrition", "heterotrophic nutrition", "reflex action", "reflex arc",
        "adrenal gland", "thyroid gland", "pituitary gland", "growth hormone", "abscisic acid",
        "collecting duct", "vegetative propagation", "binary fission", "multiple fission",
        "cross-pollination", "self-pollination", "double fertilization", "monohybrid cross",
        "dihybrid cross", "biological magnification", "ozone layer", "trophic level",
        "endocrine glands", "endocrine gland", "blood glucose", "skeletal muscles",
        "photosynthesis", "chlorophyll", "mitochondria", "haemoglobin", "hemoglobin",
        "adrenaline", "thyroxine", "thyroxin", "insulin", "testosterone", "oestrogen", "estrogen",
        "gibberellins", "gibberellin", "cytokinins", "cytokinin", "auxin", "pancreas",
        "nephron", "glomerulus", "alveoli", "alveolus", "stomata", "guard cells",
        "xylem", "phloem", "transpiration", "translocation", "peristalsis", "villi",
        "neuron", "synapse", "cerebellum", "cerebrum", "medulla", "spinal cord",
        "phototropism", "geotropism", "hydrotropism", "chemotropism", "goitre", "diabetes",
        "dwarfism", "gigantism", "iodine", "placenta", "ovary", "ovaries", "testes",
        "zygote", "embryo", "pollination", "fertilisation", "fertilization", "budding",
        "regeneration", "fragmentation", "allele", "dominant", "recessive", "genotype",
        "phenotype", "chromosome", "chromosomes", "ecosystem", "decomposers", "producers",
        "enzymes", "enzyme", "pepsin", "trypsin", "lipase", "amylase", "bile juice",
        "insulin", "glucose", "pyruvate", "lactic acid", "ethanol", "ATP", "DNA",
        // Chemistry
        "displacement reaction", "double displacement", "neutralization reaction",
        "neutralisation reaction", "precipitation reaction", "exothermic reaction",
        "endothermic reaction", "homologous series", "reactivity series", "functional group",
        "covalent bond", "ionic bond", "electron dot", "electrolysis of water",
        "oxidation", "reduction", "redox", "neutralization", "neutralisation",
        "precipitation", "exothermic", "endothermic", "electrolysis", "corrosion",
        "rancidity", "malleability", "ductility", "amalgam", "esterification",
        "saponification", "hydrogenation", "catenation", "tetravalency", "micelle", "micelles",
        "plaster of paris", "bleaching powder", "baking soda", "washing soda",
        "universal indicator", "phenolphthalein", "methyl orange", "litmus",
        // Physics
        "potential difference", "electric current", "electric circuit", "electric power",
        "electric motor", "electric generator", "electromagnetic induction",
        "magnetic field lines", "magnetic field", "refractive index", "focal length",
        "spherical mirror", "concave mirror", "convex mirror", "concave lens", "convex lens",
        "total internal reflection", "atmospheric refraction", "tyndall effect",
        "fleming's left-hand rule", "fleming's right-hand rule", "joule's law", "ohm's law",
        "power of a lens", "dioptre", "resistance", "resistivity", "solenoid",
        "electromagnet", "accommodation", "myopia", "hypermetropia", "presbyopia",
        "dispersion", "scattering", "reflection", "refraction", "magnification",
        // Hindi Devanagari terms
        "एड्रीनल ग्रंथि", "एड्रीनलीन", "थाइरॉइड ग्रंथि", "थाइरॉक्सिन", "पीयूष ग्रंथि",
        "वृद्धि हार्मोन", "अग्न्याशय", "इंसुलिन", "प्रकाश संश्लेषण", "क्लोरोफिल",
        "माइटोकॉन्ड्रिया", "नेफ्रॉन", "ग्लोमेरुलस", "जाइलम", "फ्लोएम", "रंध्र",
        "प्रतिवर्ती चाप", "न्यूरॉन", "सिनैप्स", "ऑक्सिन", "जिबरेलिन", "साइटोकाइनिन",
        "एब्सिसिक अम्ल", "ओम का नियम", "विभवांतर", "विद्युत धारा", "प्रतिरोध",
        "प्रतिरोधकता", "विद्युत शक्ति", "अपवर्तनांक", "परावर्तन", "अपवर्तन",
        "चुंबकीय क्षेत्र", "सोलेनॉइड", "विद्युत चुंबक", "निकट दृष्टि दोष", "दूर दृष्टि दोष",
        "ऑक्सीकरण", "अपचयन", "रेडॉक्स", "उदासीनीकरण", "संक्षारण", "विकृतगंधिता",
        "समजातीय श्रेणी", "मिसेल", "सहसंयोजक बंध", "आयनिक बंध"
    ).distinct().sortedByDescending { it.length }

    private val pattern: Regex by lazy {
        val escaped = coreTerms.joinToString("|") { term ->
            val e = Regex.escape(term)
            if (term.first().code < 128 && term.last().code < 128) "\\b$e\\b" else e
        }
        Regex("(?i)($escaped)")
    }

    fun annotate(text: String, extraTerms: List<String> = emptyList()): AnnotatedString {
        if (text.isBlank()) return AnnotatedString(text)
        val combinedRegex = if (extraTerms.isEmpty()) {
            pattern
        } else {
            val extra = extraTerms
                .map { it.trim() }
                .filter { it.length >= 3 && it.length <= 40 }
                .distinct()
                .sortedByDescending { it.length }
            if (extra.isEmpty()) pattern
            else {
                val extraPart = extra.joinToString("|") { term ->
                    val e = Regex.escape(term)
                    if (term.first().code < 128 && term.last().code < 128) "\\b$e\\b" else e
                }
                Regex("(?i)($extraPart)|${pattern.pattern}")
            }
        }
        return buildAnnotatedString {
            append(text)
            val seen = mutableListOf<IntRange>()
            combinedRegex.findAll(text).forEach { m ->
                val r = m.range
                if (seen.none { it.first <= r.last && r.first <= it.last }) {
                    seen.add(r)
                    addStyle(underlineStyle, r.first, r.last + 1)
                }
            }
        }
    }
}
