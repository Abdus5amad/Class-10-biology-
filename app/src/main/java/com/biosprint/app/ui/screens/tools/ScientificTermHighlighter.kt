package com.biosprint.app.ui.screens.tools

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import com.biosprint.app.ui.theme.NotebookPaperTokens

/**
 * 6-Colour Semantic Pastel Highlighter + Natural Underline Annotator
 * for SciSprint Handwritten Notes (Biology, Chemistry & Physics — EN + HI).
 *
 * Colour meaning (consistent across every chapter and subject):
 * - Yellow: Important definitions & key facts
 * - Green:  Important scientific terms (organs, glands, structures, processes)
 * - Pink:   Important concepts & exam-critical keywords
 * - Blue:   Formulas, equations, laws & scientific rules
 * - Orange: Warnings, exceptions, deficiencies & common mistakes
 * - Purple: Important examples, chemical compounds & special notes
 */
object ScientificTermHighlighter {

    private val styleGreen = SpanStyle(
        background = Color(0x70BBF7D0),
        textDecoration = TextDecoration.Underline,
        fontWeight = FontWeight.Bold,
        color = NotebookPaperTokens.inkTermUnderline
    )
    private val styleBlue = SpanStyle(
        background = Color(0x75BAE6FD),
        textDecoration = TextDecoration.Underline,
        fontWeight = FontWeight.Bold,
        color = Color(0xFF0C4A6E)
    )
    private val stylePink = SpanStyle(
        background = Color(0x75FBCFE8),
        fontWeight = FontWeight.Bold,
        color = Color(0xFF831843)
    )
    private val styleOrange = SpanStyle(
        background = Color(0x80FED7AA),
        fontWeight = FontWeight.Bold,
        color = Color(0xFF7C2D12)
    )
    private val stylePurple = SpanStyle(
        background = Color(0x75E9D5FF),
        fontWeight = FontWeight.Bold,
        color = Color(0xFF4C1D95)
    )
    private val styleYellow = SpanStyle(
        background = Color(0x80FEF08A),
        textDecoration = TextDecoration.Underline,
        fontWeight = FontWeight.Bold,
        color = NotebookPaperTokens.inkTermUnderline
    )

    private val categoryTerms: List<Pair<String, SpanStyle>> = buildList {
        // Blue: Laws, formulas, equations & rules
        listOf(
            "Ohm's law", "Joule's law", "Fleming's left-hand rule", "Fleming's right-hand rule",
            "power of a lens", "refractive index", "focal length", "potential difference",
            "electric current", "electric power", "electromagnetic induction",
            "displacement reaction", "double displacement", "neutralization reaction",
            "neutralisation reaction", "precipitation reaction", "exothermic reaction",
            "endothermic reaction", "electrolysis of water", "electrolysis",
            "ओम का नियम", "विभवांतर", "विद्युत धारा", "विद्युत शक्ति", "अपवर्तनांक",
            "उदासीनीकरण", "रेडॉक्स", "ऑक्सीकरण", "अपचयन"
        ).forEach { add(it to styleBlue) }

        // Orange: Warnings, deficiencies, disorders & common mistakes
        listOf(
            "deficiency", "goitre", "diabetes", "dwarfism", "gigantism", "myopia",
            "hypermetropia", "presbyopia", "corrosion", "rancidity", "lactic acid",
            "cramps", "abscisic acid", "inhibitor", "warning", "exception",
            "निकट दृष्टि दोष", "दूर दृष्टि दोष", "संक्षारण", "विकृतगंधिता", "एब्सिसिक अम्ल"
        ).forEach { add(it to styleOrange) }

        // Purple: Key chemical compounds, molecules & notable examples
        listOf(
            "plaster of paris", "bleaching powder", "baking soda", "washing soda",
            "universal indicator", "phenolphthalein", "methyl orange", "litmus",
            "glucose", "pyruvate", "ethanol", "iodine", "haemoglobin", "hemoglobin",
            "ATP", "DNA", "micelle", "micelles", "amalgam"
        ).forEach { add(it to stylePurple) }

        // Pink: High-yield concepts & exam keywords
        listOf(
            "double circulation", "anaerobic respiration", "aerobic respiration",
            "autotrophic nutrition", "heterotrophic nutrition", "reflex action", "reflex arc",
            "biological magnification", "ozone layer", "trophic level", "double fertilization",
            "monohybrid cross", "dihybrid cross", "homologous series", "reactivity series",
            "functional group", "covalent bond", "ionic bond", "catenation", "tetravalency",
            "total internal reflection", "atmospheric refraction", "tyndall effect",
            "magnetic field lines", "magnetic field", "dispersion", "scattering",
            "प्रकाश संश्लेषण", "प्रतिवर्ती चाप", "समजातीय श्रेणी", "सहसंयोजक बंध",
            "आयनिक बंध", "चुंबकीय क्षेत्र", "परावर्तन", "अपवर्तन"
        ).forEach { add(it to stylePink) }

        // Yellow: Core definitions / foundational concepts
        listOf(
            "photosynthesis", "transpiration", "translocation", "peristalsis",
            "pollination", "fertilisation", "fertilization", "regeneration",
            "fragmentation", "binary fission", "multiple fission", "vegetative propagation",
            "oxidation", "reduction", "redox", "neutralization", "neutralisation",
            "esterification", "saponification", "hydrogenation", "malleability", "ductility",
            "resistance", "resistivity", "magnification", "accommodation",
            "प्रतिरोध", "प्रतिरोधकता"
        ).forEach { add(it to styleYellow) }

        // Green: Biological organs, glands, hormones, structures & physics devices
        listOf(
            "Bowman's capsule", "adrenal gland", "thyroid gland", "pituitary gland",
            "growth hormone", "collecting duct", "endocrine glands", "endocrine gland",
            "blood glucose", "skeletal muscles", "chlorophyll", "mitochondria",
            "adrenaline", "thyroxine", "insulin", "testosterone", "oestrogen", "estrogen",
            "gibberellins", "gibberellin", "cytokinins", "cytokinin", "auxin", "pancreas",
            "nephron", "glomerulus", "alveoli", "alveolus", "stomata", "guard cells",
            "xylem", "phloem", "villi", "neuron", "synapse", "cerebellum", "cerebrum",
            "medulla", "spinal cord", "phototropism", "geotropism", "hydrotropism",
            "chemotropism", "placenta", "ovary", "ovaries", "testes", "zygote", "embryo",
            "budding", "allele", "dominant", "recessive", "genotype", "phenotype",
            "chromosome", "chromosomes", "ecosystem", "decomposers", "producers",
            "enzymes", "enzyme", "pepsin", "trypsin", "lipase", "amylase", "bile juice",
            "spherical mirror", "concave mirror", "convex mirror", "concave lens",
            "convex lens", "electric motor", "electric generator", "electric circuit",
            "solenoid", "electromagnet", "dioptre",
            "एड्रीनल ग्रंथि", "एड्रीनलीन", "थाइरॉइड ग्रंथि", "थाइरॉक्सिन", "पीयूष ग्रंथि",
            "वृद्धि हार्मोन", "अग्न्याशय", "इंसुलिन", "क्लोरोफिल", "माइटोकॉन्ड्रिया",
            "नेफ्रॉन", "ग्लोमेरुलस", "जाइलम", "फ्लोएम", "रंध्र", "न्यूरॉन", "सिनैप्स",
            "ऑक्सिन", "जिबरेलिन", "साइटोकाइनिन", "सोलेनॉइड", "विद्युत चुंबक", "मिसेल"
        ).forEach { add(it to styleGreen) }
    }

    private val styleByLower: Map<String, SpanStyle> by lazy {
        val m = mutableMapOf<String, SpanStyle>()
        for ((term, style) in categoryTerms) {
            m.putIfAbsent(term.lowercase(), style)
        }
        m
    }

    private val pattern: Regex by lazy {
        val escaped = styleByLower.keys
            .sortedByDescending { it.length }
            .joinToString("|") { term ->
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
                    val style = styleByLower[m.value.lowercase()] ?: styleYellow
                    addStyle(style, r.first, r.last + 1)
                }
            }
        }
    }
}
