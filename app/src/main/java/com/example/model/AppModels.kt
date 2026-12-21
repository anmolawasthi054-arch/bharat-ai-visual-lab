package com.example.model

enum class AppLanguage(val code: String, val label: String) {
    HINGLISH("english", "English"),
    HINDI("hindi", "हिंदी माध्यम")
}

enum class Subject(
    val titleHinglish: String,
    val titleHindi: String
) {
    PHYSICS("Physics", "भौतिक विज्ञान"),
    CHEMISTRY("Chemistry", "रसायन विज्ञान"),
    MATHEMATICS("Maths", "गणित (Maths)"),
    BIOLOGY("Biology", "जीवविज्ञान")
}

enum class SimCategory {
    NCERT_CORE,
    MASTER_BOOKS
}

enum class SimId {
    // Core NCERT 11 & 12
    PROJECTILE,
    INCLINED_PLANE,
    PULLEY_SYSTEM,
    ELECTRIC_DIPOLE,
    SN2_MECHANISM,
    VSEPR_SHAPES,
    PRECIPITATE_LAB,
    DNA_HELIX,
    ENZYME_DOCKING,
    CARDIAC_CYCLE,
    // Legendary Reference Books 3D Arena
    MONKEY_ROPE,
    ROTATING_DISC,
    RAY_OPTICS_3D,
    CHIRAL_RS,
    CRYSTAL_FIELD,
    SLIDING_FILAMENT,
    LAC_OPERON,
    NEPHRON_COUNTER,
    // Flagship PCMB JEE Advanced & Olympiad Expansion
    CALC_SURFACE_3D,
    VECTOR_PLANES_3D,
    CONIC_LOCUS_3D,
    COMPLEX_ARGAND_3D,
    ROLLING_SLIPPING_3D,
    NEWMAN_CONFORMERS_3D
}

enum class ViewMode {
    VIEW_3D,
    VIEW_2D
}

enum class LabReaction(
    val id: Int,
    val formula: String,
    val reagentA: String,
    val reagentB: String,
    val productNameHinglish: String,
    val productNameHindi: String,
    val appearanceHinglish: String,
    val appearanceHindi: String,
    val isGas: Boolean,
    val molarMassProduct: Double,
    val solutionColorHex: Long,
    val pptColorHex: Long,
    val ncertRef: String
) {
    AGCL(0, "AgNO₃ + NaCl → AgCl↓ + NaNO₃", "AgNO₃", "NaCl", "AgCl (Curdy White ppt)", "AgCl (दही जैसा सफेद अवक्षेप)", "Curdy white precipitate, soluble in NH₄OH", "सफेद दही जैसा अवक्षेप, NH₄OH में घुलनशील", false, 143.32, 0xFF90CAF9, 0xFFF8FAFC, "Class 12 Practical / Haloalkanes"),
    AGI(1, "AgNO₃ + KI → AgI↓ + KNO₃", "AgNO₃", "KI", "AgI (Pale Yellow ppt)", "AgI (हल्का पीला अवक्षेप)", "Yellow ppt, insoluble in NH₄OH", "पीला अवक्षेप, NH₄OH में अघुलनशील", false, 234.77, 0xFFFFF59D, 0xFFFFD54F, "Class 12 Salt Analysis"),
    CUOH2(2, "CuSO₄ + 2NaOH → Cu(OH)₂↓ + Na₂SO₄", "CuSO₄", "NaOH", "Cu(OH)₂ (Pale Blue ppt)", "Cu(OH)₂ (हल्का नीला अवक्षेप)", "Gelatinous pale blue precipitate", "कॉपर हाइड्रॉक्साइड का नीला अवक्षेप", false, 97.56, 0xFF29B6F6, 0xFF00B0FF, "Class 12 d & f Block"),
    PBI2(3, "Pb(NO₃)₂ + 2KI → PbI₂↓ + 2KNO₃", "Pb(NO₃)₂", "KI", "PbI₂ (Golden Rain ppt)", "PbI₂ (सुनहरा पीला अवक्षेप)", "Golden crystalline spangles", "सुनहरा चमकदार पीला अवक्षेप", false, 461.01, 0xFFFFE082, 0xFFF59E0B, "Class 11/12 Salt Analysis"),
    FEOH3(4, "FeCl₃ + 3NH₄OH → Fe(OH)₃↓ + 3NH₄Cl", "FeCl₃", "NH₄OH", "Fe(OH)₃ (Reddish Brown)", "Fe(OH)₃ (लाल-भूरा अवक्षेप)", "Reddish brown gelatinous ppt (Gp III)", "लाल-भूरा चिपचिपा अवक्षेप (समूह III)", false, 106.87, 0xFFFFAB91, 0xFFBF360C, "Group III Cation Test"),
    ZN_H2(5, "Zn + H₂SO₄ → ZnSO₄ + H₂↑", "Zn (s)", "dil. H₂SO₄", "H₂ Gas (Pop Sound)", "H₂ गैस (पॉप ध्वनि)", "Colorless effervescence bubbles", "रंगहीन हाइड्रोजन गैस के बुलबुले", true, 2.016, 0xFF80DEEA, 0xFFE0F7FA, "Class 11 Redox / Hydrogen");

    companion object {
        fun fromIndex(idx: Int): LabReaction = entries.getOrElse(idx.coerceIn(0, entries.lastIndex)) { AGCL }
    }
}

enum class FlameSalt(
    val id: Int,
    val symbol: String,
    val nameEn: String,
    val nameHi: String,
    val flameHex: Long,
    val colorDescEn: String,
    val colorDescHi: String,
    val wavelengthNm: Int
) {
    NA(0, "Na⁺", "Sodium", "सोडियम (Na⁺)", 0xFFFFB300, "Golden Yellow", "सुनहरा पीला", 589),
    K(1, "K⁺", "Potassium", "पोटैशियम (K⁺)", 0xFFC084FC, "Lilac / Violet", "हल्का बैंगनी (Lilac)", 766),
    CU(2, "Cu²⁺", "Copper", "कॉपर (Cu²⁺)", 0xFF10B981, "Bluish Green", "नीला-हरा", 510),
    CA(3, "Ca²⁺", "Calcium", "कैल्शियम (Ca²⁺)", 0xFFEA580C, "Brick Red", "ईंट जैसा लाल", 622),
    SR(4, "Sr²⁺", "Strontium", "स्ट्रॉन्शियम (Sr²⁺)", 0xFFE11D48, "Crimson Red", "गहरा लाल (Crimson)", 660),
    BA(5, "Ba²⁺", "Barium", "बेरियम (Ba²⁺)", 0xFF84CC16, "Apple Green", "सेब जैसा हरा", 524)
}

enum class BioOrgan(val id: Int, val labelEn: String, val labelHi: String) {
    HEART(0, "Heart", "हृदय (Heart)"),
    KIDNEY(1, "Kidney", "वृक्क (Kidney)"),
    LEAF(2, "Leaf", "पत्ती (Leaf)")
}

data class SliderSpec(
    val key: String,
    val labelHinglish: String,
    val labelHindi: String,
    val unit: String,
    val min: Float,
    val max: Float,
    val step: Float = 0f,
    val defaultValue: Float
)

data class NarrationPhase(
    val startProgress: Float,
    val endProgress: Float,
    val titleHinglish: String,
    val titleHindi: String,
    val scriptHinglish: String,
    val scriptHindi: String
)

data class SimulationMeta(
    val id: SimId,
    val subject: Subject,
    val category: SimCategory = SimCategory.NCERT_CORE,
    val bookTag: String = "",
    val titleHinglish: String,
    val titleHindi: String,
    val subtitleHinglish: String,
    val subtitleHindi: String,
    val ncertClass: String,
    val ncertChapterHinglish: String,
    val ncertChapterHindi: String,
    val ncertPageRef: String,
    val examTag: String,
    val primaryFormula: String,
    val sliders: List<SliderSpec>,
    val phases: List<NarrationPhase>,
    val keyNotesHinglish: List<String>,
    val keyNotesHindi: List<String>
)

data class PyqTrendItem(
    val id: String,
    val simId: SimId,
    val subject: Subject,
    val examTag: String,
    val years: String,
    val trendScore: Int,
    val chapterEn: String,
    val chapterHi: String,
    val questionEn: String,
    val questionHi: String,
    val mistakeAlertEn: String,
    val mistakeAlertHi: String,
    val presetParams: Map<String, Float>
)

data class SimMetric(
    val labelHinglish: String,
    val labelHindi: String,
    val value: String,
    val unit: String = ""
)

data class DerivationStep(
    val label: String,
    val expression: String
)

data class ComputedResult(
    val headlineLabelHinglish: String,
    val headlineLabelHindi: String,
    val headlineValue: String,
    val statusHinglish: String = "",
    val statusHindi: String = "",
    val metrics: List<SimMetric>,
    val derivation: List<DerivationStep>
)

data class ParsedQueryResult(
    val simId: SimId,
    val params: Map<String, Float>,
    val summaryHinglish: String,
    val summaryHindi: String
)
