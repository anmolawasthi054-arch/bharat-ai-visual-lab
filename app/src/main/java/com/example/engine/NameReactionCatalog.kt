package com.example.engine

import com.example.model.SimId

data class NameReactionItem(
    val id: String,
    val nameEn: String,
    val nameHi: String,
    val classTag: String,
    val equation: String,
    val condition: String,
    val trapAlertEn: String,
    val trapAlertHi: String,
    val desiCueEn: String,
    val desiCueHi: String,
    val linkedSimId: SimId
)

data class BoardBlueprintItem(
    val id: String,
    val classTag: String,
    val subject: String,
    val marksTag: String,
    val questionEn: String,
    val questionHi: String,
    val answerStepsEn: List<String>,
    val answerStepsHi: List<String>,
    val linkedSimId: SimId
)

object NameReactionCatalog {
    val reactions: List<NameReactionItem> = listOf(
        NameReactionItem(
            "wurtz", "Wurtz Reaction", "वुर्ट्ज़ अभिक्रिया", "Class 11–12",
            "2 R–X + 2 Na  →  R–R + 2 NaX", "Dry Ether",
            "Fails for preparing unsymmetrical alkanes cleanly (mixture forms) & 3° halides eliminate!",
            "असममित ऐल्केन बनाने में मिश्रण बनता है; 3° हैलाइड विलोपन देते हैं!",
            "Like joining two identical bamboo halves with a dry sodium clamp!",
            "दो एक जैसे बाँस के टुकड़ों को सूखे सोडियम क्लैम्प से जोड़ने जैसा!",
            SimId.SN2_MECHANISM
        ),
        NameReactionItem(
            "friedel_crafts", "Friedel-Crafts Alkylation/Acylation", "फ़्रीडेल-क्राफ़्ट्स अभिक्रिया", "Class 11–12",
            "C₆H₆ + R–Cl  →  C₆H₅–R + HCl", "Anhydrous AlCl₃",
            "Fails on strongly deactivated rings (–NO₂) and aniline (forms complex with AlCl₃)!",
            "–NO₂ व ऐनिलीन पर यह अभिक्रिया नहीं होती!",
            "AlCl₃ works like a matchmaker plucking Cl⁻ off so benzene accepts the ring partner!",
            "AlCl₃ एक बिचौलिए की तरह Cl⁻ खींचकर बेंजीन से जोड़ता है!",
            SimId.VSEPR_SHAPES
        ),
        NameReactionItem(
            "ozonolysis", "Ozonolysis of Alkenes", "ऐल्कीनों का ओज़ोन अपघटन", "Class 11",
            "R₂C=CR'₂ + O₃, then Zn/H₂O  →  R₂C=O + O=CR'₂", "Zn / H₂O (Reductive)",
            "Without Zn, H₂O₂ oxidizes aldehydes further into carboxylic acids!",
            "Zn न होने पर ऐल्डिहाइड आगे अम्ल में ऑक्सीकृत हो जाता है!",
            "Slice the double bond straight down the middle and put an oxygen cap on each cut!",
            "द्विबंध को बीच से काटकर दोनों सिरों पर ऑक्सीजन की टोपी लगा दें!",
            SimId.NEWMAN_CONFORMERS_3D
        ),
        NameReactionItem(
            "sn2", "SN2 Nucleophilic Substitution", "SN2 नाभिकस्नेही प्रतिस्थापन", "Class 12",
            "HO⁻ + CH₃–Cl  →  HO–CH₃ + Cl⁻", "Polar Aprotic (DMSO/Acetone)",
            "100% Walden inversion! Order: CH₃ > 1° > 2° >> 3° (steric hindrance).",
            "100% वाल्डेन व्युत्क्रमण! गति: CH₃ > 1° > 2° >> 3°।",
            "Strong wind flipping an umbrella inside-out from the backside!",
            "तेज़ हवा में छाते का पीछे से पलट जाना!",
            SimId.SN2_MECHANISM
        ),
        NameReactionItem(
            "sandmeyer", "Sandmeyer Reaction", "सैंडमेयर अभिक्रिया", "Class 12",
            "Ar–N₂⁺Cl⁻ + CuCl/HCl  →  Ar–Cl + N₂↑", "273–278 K (Ice cold!)",
            "Diazonium salt decomposes above 5°C; use KI directly (no Cu salt) for Ar–I!",
            "5°C से ऊपर डायज़ोनियम लवण टूट जाता है; Ar–I हेतु केवल KI लें!",
            "Keep it chilled like kulfi in ice so the nitrogen gas exits cleanly!",
            "कुल्फी की तरह ठंडा रखें ताकि N₂ गैस बिना गड़बड़ बाहर निकले!",
            SimId.PRECIPITATE_LAB
        ),
        NameReactionItem(
            "reimer_tiemann", "Reimer-Tiemann Reaction", "राइमर-टीमान अभिक्रिया", "Class 12",
            "Phenol + CHCl₃ + aq. NaOH  →  Salicylaldehyde (ortho)", "340 K, then H⁺",
            "Electrophile is neutral dichlorocarbene (:CCl₂) — NOT a carbocation!",
            "इलेक्ट्रॉनरागी उदासीन डाइक्लोरोकार्बीन (:CCl₂) है!",
            "Adding a neat perfume-like –CHO tag right next to phenol's –OH gate!",
            "फ़ीनॉल के –OH के ठीक बगल में –CHO तमगा लगाना!",
            SimId.CRYSTAL_FIELD
        ),
        NameReactionItem(
            "aldol", "Aldol Condensation", "ऐल्डोल संघनन", "Class 12",
            "2 CH₃CHO  →  CH₃CH(OH)CH₂CHO  →  CH₃CH=CHCHO + H₂O", "Dilute NaOH, then Δ",
            "Requires at least ONE α-hydrogen! Without α-H, Cannizzaro occurs instead.",
            "कम से कम एक α-हाइड्रोजन अनिवार्य है!",
            "Two friends holding hands via α-carbon like linking two bullock carts!",
            "दो दोस्त α-कार्बन के ज़रिए हाथ पकड़कर लंबी गाड़ी बना लेते हैं!",
            SimId.NEWMAN_CONFORMERS_3D
        ),
        NameReactionItem(
            "cannizzaro", "Cannizzaro Reaction", "कैनिज़ारो अभिक्रिया", "Class 12",
            "2 HCHO + conc. NaOH  →  CH₃OH + HCOONa", "Conc. NaOH (NO α-H!)",
            "Disproportionation! One molecule reduces to alcohol, one oxidizes to salt.",
            "असमानुपातन: एक अणु ऐल्कोहॉल, दूसरा लवण बनता है!",
            "Two brothers sharing wealth: one gains oxygen (acid salt), one gains hydrogen (alcohol)!",
            "दो भाइयों में बँटवारा: एक को ऑक्सीजन, एक को हाइड्रोजन!",
            SimId.PRECIPITATE_LAB
        ),
        NameReactionItem(
            "tollens", "Tollens' Test (Silver Mirror)", "टॉलेन परीक्षण (रजत दर्पण)", "Class 12",
            "R–CHO + 2[Ag(NH₃)₂]⁺ + 3OH⁻  →  R–COO⁻ + 2Ag↓ + 4NH₃ + 2H₂O", "Ammoniacal AgNO₃",
            "Ketones generally do NOT give silver mirror; formic acid (HCOOH) DOES!",
            "कीटोन यह परीक्षण नहीं देते; फॉर्मिक अम्ल देता है!",
            "Coats the inside of the glass tube like a shiny wedding mirror!",
            "परखनली के अंदर शादी के आईने जैसी चाँदी की चमक बनती है!",
            SimId.PRECIPITATE_LAB
        ),
        NameReactionItem(
            "fehling", "Fehling's Test (Red Ppt)", "फ़ेलिंग परीक्षण (लाल अवक्षेप)", "Class 12",
            "R–CHO + 2Cu²⁺ + 5OH⁻  →  R–COO⁻ + Cu₂O↓ (Red-Brown) + 3H₂O", "Fehling A + B, Δ",
            "Aromatic aldehydes like benzaldehyde do NOT give Fehling's test!",
            "बेंज़ैल्डिहाइड (ऐरोमैटिक) फ़ेलिंग परीक्षण नहीं देता!",
            "Turns bright blue solution brick-red like terracotta clay when heated!",
            "नीला घोल गर्म करने पर ईंट जैसे लाल रंग में बदल जाता है!",
            SimId.PRECIPITATE_LAB
        ),
        NameReactionItem(
            "esterification", "Fischer Esterification", "एस्टरीकरण अभिक्रिया", "Class 10 & 12",
            "R–COOH + R'–OH  ⇌  R–COOR' + H₂O", "Conc. H₂SO₄ (Catalyst)",
            "Reversible reaction — remove H₂O to push equilibrium forward (Le Chatelier).",
            "उत्क्रमणीय अभिक्रिया — जल हटाने पर उत्पाद बढ़ता है!",
            "Sour vinegar + spirit makes sweet mango/banana perfume!",
            "खट्टे सिरके और स्पिरिट के मिलने से मीठी खुशबू वाला एस्टर बनता है!",
            SimId.VSEPR_SHAPES
        ),
        NameReactionItem(
            "saponification", "Saponification (Soap Making)", "साबुनीकरण अभिक्रिया", "Class 10 & 12",
            "Ester + NaOH  →  Soap (RCOONa) + Glycerol/Alcohol", "Warm aq. NaOH",
            "Irreversible hydrolysis in base — unlike acid esterification!",
            "क्षारीय माध्यम में अनुत्क्रमणीय जल-अपघटन!",
            "Kitchen oil + caustic soda turns into cleansing soap bars!",
            "रसोई के तेल व कास्टिक सोडा से नहाने/कपड़े धोने का साबुन बनना!",
            SimId.PRECIPITATE_LAB
        )
    )

    val boardBlueprints: List<BoardBlueprintItem> = listOf(
        BoardBlueprintItem(
            "b1", "Class 10 Board", "Physics", "3 Marks",
            "Write Lens Formula and find image distance for f = 15 cm, u = −30 cm.",
            "लेंस सूत्र लिखिए तथा f = 15 cm, u = −30 cm हेतु प्रतिबिंब दूरी ज्ञात कीजिए।",
            listOf("1. Formula: 1/f = 1/v − 1/u (1 mark)", "2. Substitute Cartesian signs: 1/15 = 1/v − 1/(−30) (1 mark)", "3. v = +30 cm → Real, inverted, same-size image at 2F (1 mark)"),
            listOf("1. सूत्र: 1/f = 1/v − 1/u (1 अंक)", "2. चिह्न रखें: 1/15 = 1/v − 1/(−30) (1 अंक)", "3. v = +30 cm → वास्तविक, उल्टा, बराबर आकार (1 अंक)"),
            SimId.RAY_OPTICS_3D
        ),
        BoardBlueprintItem(
            "b2", "Class 12 Board", "Physics", "5 Marks",
            "Derive torque acting on an electric dipole in a uniform electric field E.",
            "एकसमान विद्युत क्षेत्र E में रखे विद्युत द्विध्रुव पर लगने वाले बलआघूर्ण का व्यंजक ज्ञात कीजिए।",
            listOf("1. Sketch dipole (+q, −q) separated by 2a at angle θ (1 mark)", "2. Forces +qE and −qE form a couple; F_net = 0 (1 mark)", "3. Perpendicular arm = 2a sinθ (1 mark)", "4. τ = qE × 2a sinθ = pE sinθ ⇒ τ⃗ = p⃗ × E⃗ (2 marks)"),
            listOf("1. चित्र: +q व −q आवेश, दूरी 2a, कोण θ (1 अंक)", "2. कुल बल F_net = 0, पर बल-युग्म बनता है (1 अंक)", "3. लंबवत दूरी = 2a sinθ (1 अंक)", "4. τ = pE sinθ ⇒ τ⃗ = p⃗ × E⃗ (2 अंक)"),
            SimId.ELECTRIC_DIPOLE
        ),
        BoardBlueprintItem(
            "b3", "Class 12 Board", "Chemistry", "3 Marks",
            "Explain SN2 mechanism of methyl chloride with OH⁻ and why inversion occurs.",
            "मेथिल क्लोराइड की OH⁻ के साथ SN2 क्रियाविधि व वाल्डेन व्युत्क्रमण समझाइए।",
            listOf("1. One-step concerted mechanism, Rate = k[CH₃Cl][OH⁻] (1 mark)", "2. Backside 180° attack avoids Clδ⁻ electrostatic repulsion (1 mark)", "3. Pentacoordinate TS collapses with 100% inversion (1 mark)"),
            listOf("1. एकल पद अभिक्रिया, वेग = k[CH₃Cl][OH⁻] (1 अंक)", "2. Clδ⁻ प्रतिकर्षण से बचने हेतु 180° पृष्ठ आक्रमण (1 अंक)", "3. पंचसंयोजी संक्रमण अवस्था से 100% व्युत्क्रमण (1 अंक)"),
            SimId.SN2_MECHANISM
        ),
        BoardBlueprintItem(
            "b4", "Class 12 Board", "Biology", "5 Marks",
            "State Chargaff's rule and calculate H-bonds in a 20 bp DNA segment with 60% GC.",
            "चारगॉफ का नियम लिखिए तथा 60% GC वाले 20 क्षार-युग्म DNA खंड में H-बंध गिनिए।",
            listOf("1. Chargaff: [A]=[T], [G]=[C] in dsDNA (1 mark)", "2. GC pairs = 60% of 20 = 12 → 12 × 3 = 36 H-bonds (1.5 marks)", "3. AT pairs = 40% of 20 = 8 → 8 × 2 = 16 H-bonds (1.5 marks)", "4. Total = 52 H-bonds; Length = 20 × 0.34 = 6.8 nm (1 mark)"),
            listOf("1. चारगॉफ: dsDNA में [A]=[T], [G]=[C] (1 अंक)", "2. GC युग्म = 12 → 12×3 = 36 H-बंध (1.5 अंक)", "3. AT युग्म = 8 → 8×2 = 16 H-बंध (1.5 अंक)", "4. कुल = 52 H-बंध; लंबाई = 6.8 nm (1 अंक)"),
            SimId.DNA_HELIX
        )
    )
}
