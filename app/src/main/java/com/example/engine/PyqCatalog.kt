package com.example.engine

import com.example.model.PyqTrendItem
import com.example.model.SimId
import com.example.model.Subject

object PyqCatalog {
    val allPyqs: List<PyqTrendItem> = listOf(
        PyqTrendItem(
            id = "pyq_proj",
            simId = SimId.PROJECTILE,
            subject = Subject.PHYSICS,
            examTag = "JEE Main • NEET",
            years = "2017–2026 (9×)",
            trendScore = 96,
            chapterEn = "Motion in a Plane (Projectile)",
            chapterHi = "समतल में गति (प्रक्षेप्य गति)",
            questionEn = "A ball is projected at u = 40 m/s and θ = 30°. Find exact horizontal range R & max height H (g = 10 m/s²).",
            questionHi = "एक गेंद u = 40 m/s तथा θ = 30° कोण पर फेंकी जाती है। क्षैतिज परास R व अधिकतम ऊँचाई H ज्ञात करें।",
            mistakeAlertEn = "Students confuse sin²θ (in H) with sin(2θ) (in R)! Never double θ inside H_max.",
            mistakeAlertHi = "सामान्य गलती: छात्र H में sin²θ और R में sin(2θ) बदल देते हैं! H_max में कोण दोगुना नहीं करना है।",
            presetParams = mapOf("u" to 40f, "theta" to 30f)
        ),
        PyqTrendItem(
            id = "pyq_monkey",
            simId = SimId.MONKEY_ROPE,
            subject = Subject.PHYSICS,
            examTag = "JEE Adv • NEET",
            years = "2016–2025 (6×)",
            trendScore = 89,
            chapterEn = "Laws of Motion (Breaking Tension)",
            chapterHi = "गति के नियम (रस्सी तनाव)",
            questionEn = "A 40 kg monkey climbs a rope that breaks above 600 N. Can it climb with a = 6 m/s² upward?",
            questionHi = "40 kg का बंदर ऐसी रस्सी पर चढ़ता है जो 600 N से अधिक पर टूट जाती है। क्या वह a = 6 m/s² से ऊपर चढ़ सकता है?",
            mistakeAlertEn = "Do NOT use T = ma! Weight mg must be added when climbing up: T = m(g + a).",
            mistakeAlertHi = "सामान्य गलती: T = ma न लगाएँ! ऊपर चढ़ते समय T = m(g + a) होता है।",
            presetParams = mapOf("mass" to 40f, "acc" to 6f, "tbreak" to 600f)
        ),
        PyqTrendItem(
            id = "pyq_disc",
            simId = SimId.ROTATING_DISC,
            subject = Subject.PHYSICS,
            examTag = "JEE Main",
            years = "2018–2026 (7×)",
            trendScore = 91,
            chapterEn = "Circular Motion & Friction",
            chapterHi = "वृत्तीय गति व घर्षण (Circular Motion)",
            questionEn = "A coin sits at r = 0.5 m on a disc spinning at ω = 4 rad/s with μ = 0.4. Will it slip off?",
            questionHi = "μ = 0.4 वाली डिस्क पर r = 0.5 m दूरी पर रखा सिक्का ω = 4 rad/s से घूमता है। क्या वह फिसलेगा?",
            mistakeAlertEn = "Convert RPM to rad/s first! (ω = 2π·RPM / 60). Compare ω²r against μg.",
            mistakeAlertHi = "सामान्य गलती: RPM को पहले rad/s में बदलें (ω = 2π·RPM / 60)।",
            presetParams = mapOf("omega" to 4f, "r" to 0.5f, "mu" to 0.4f)
        ),
        PyqTrendItem(
            id = "pyq_optics",
            simId = SimId.RAY_OPTICS_3D,
            subject = Subject.PHYSICS,
            examTag = "NEET • JEE Main",
            years = "2016–2026 (10×)",
            trendScore = 98,
            chapterEn = "Ray Optics (Lens Formula)",
            chapterHi = "किरण प्रकाशिकी (लेंस सूत्र)",
            questionEn = "An object is at 10 cm before a convex lens of f = 15 cm. Locate the image & its nature.",
            questionHi = "f = 15 cm के उत्तल लेंस के सामने 10 cm पर रखी वस्तु का प्रतिबिंब व प्रकृति ज्ञात करें।",
            mistakeAlertEn = "Always plug u = −10 cm (negative!). Mirror uses +, Lens uses − in 1/v − 1/u = 1/f.",
            mistakeAlertHi = "सामान्य गलती: चिह्न परिपाटी में u को सदैव ऋणात्मक (−10 cm) रखें!",
            presetParams = mapOf("f" to 15f, "u" to 10f)
        ),
        PyqTrendItem(
            id = "pyq_sn2",
            simId = SimId.SN2_MECHANISM,
            subject = Subject.CHEMISTRY,
            examTag = "NEET • JEE Adv",
            years = "2016–2026 (11×)",
            trendScore = 99,
            chapterEn = "Haloalkanes (SN2 Mechanism)",
            chapterHi = "हैलोऐल्केन (नाभिकस्नेही प्रतिस्थापन SN2)",
            questionEn = "Predict stereochemistry & rate change when [OH⁻] doubles in CH₃Cl + OH⁻ at 320 K.",
            questionHi = "320 K पर CH₃Cl + OH⁻ अभिक्रिया में [OH⁻] दोगुना करने पर दर व त्रिविम रसायन बताइए।",
            mistakeAlertEn = "SN2 gives 100% inversion (NOT racemization!) and has zero carbocation rearrangement.",
            mistakeAlertHi = "सामान्य गलती: SN2 में रेसिमीकरण नहीं बल्कि 100% वाल्डेन व्युत्क्रमण (Inversion) होता है!",
            presetParams = mapOf("temp" to 320f, "sub" to 0.5f, "nuc" to 1.0f)
        ),
        PyqTrendItem(
            id = "pyq_cft",
            simId = SimId.CRYSTAL_FIELD,
            subject = Subject.CHEMISTRY,
            examTag = "JEE Main • NEET",
            years = "2017–2026 (9×)",
            trendScore = 95,
            chapterEn = "Coordination Compounds (CFT)",
            chapterHi = "उपसहसंयोजन यौगिक (CFT)",
            questionEn = "Find CFSE & unpaired electrons for [Fe(CN)₆]⁴⁻ (d⁶ strong field) vs [FeF₆]⁴⁻ (weak field).",
            questionHi = "[Fe(CN)₆]⁴⁻ (d⁶ प्रबल क्षेत्र) के लिए CFSE और अयुग्मित इलेक्ट्रॉन ज्ञात करें।",
            mistakeAlertEn = "CN⁻ pairs electrons in t₂g first! Don't confuse pairing energy P with Δ₀.",
            mistakeAlertHi = "सामान्य गलती: प्रबल क्षेत्र लिगैंड (CN⁻) में इलेक्ट्रॉन पहले t₂g में युग्मित होते हैं।",
            presetParams = mapOf("d" to 6f, "strong" to 1f)
        ),
        PyqTrendItem(
            id = "pyq_dna",
            simId = SimId.DNA_HELIX,
            subject = Subject.BIOLOGY,
            examTag = "NEET Special",
            years = "2016–2026 (10×)",
            trendScore = 97,
            chapterEn = "Molecular Basis (Chargaff Rule)",
            chapterHi = "डीएनए प्रतिकृति व चारगाफ नियम",
            questionEn = "A double-stranded DNA segment has 20 bp with 60% GC content. Find exact total Hydrogen bonds & length.",
            questionHi = "20 क्षार युग्म वाले DNA में 60% GC है। कुल हाइड्रोजन आबंध व लंबाई ज्ञात करें।",
            mistakeAlertEn = "Count G≡C with 3 H-bonds (NOT 2!) and multiply bp × 0.34 nm (not total bases).",
            mistakeAlertHi = "सामान्य गलती: G≡C में 3 H-बंध गिनें और लंबाई के लिए bp × 0.34 nm करें।",
            presetParams = mapOf("bp" to 20f, "gc" to 60f)
        ),
        PyqTrendItem(
            id = "pyq_filament",
            simId = SimId.SLIDING_FILAMENT,
            subject = Subject.BIOLOGY,
            examTag = "NEET Special",
            years = "2018–2025 (8×)",
            trendScore = 94,
            chapterEn = "Locomotion (Muscle Contraction)",
            chapterHi = "सार्कोमियर संकुचन (Sliding Filament)",
            questionEn = "Which band remains unchanged during active muscle contraction at high Ca²⁺?",
            questionHi = "सक्रिय पेशी संकुचन के दौरान कौन सा बैंड अपरिवर्तित (Constant) रहता है?",
            mistakeAlertEn = "Never mark I-band or H-zone! ONLY the A-band stays constant during contraction.",
            mistakeAlertHi = "सामान्य गलती: I-बैंड व H-ज़ोन घटते हैं; केवल A-बैंड स्थिर रहता है!",
            presetParams = mapOf("ca" to 92f)
        ),
        PyqTrendItem(
            id = "pyq_nephron",
            simId = SimId.NEPHRON_COUNTER,
            subject = Subject.BIOLOGY,
            examTag = "NEET Special",
            years = "2017–2026 (7×)",
            trendScore = 92,
            chapterEn = "Excretion (Counter-Current)",
            chapterHi = "नेफ्रॉन प्रतिधारा क्रियाविधि",
            questionEn = "Track osmolarity from renal cortex (300 mOsm/L) to inner medulla under high ADH (100%).",
            questionHi = "उच्च ADH में कॉर्टेक्स (300 mOsm/L) से आंतरिक मध्यांश तक परासरणता का मान बताएँ।",
            mistakeAlertEn = "Ascending limb is IMPERMEABLE to water! Only descending limb lets H₂O exit passively.",
            mistakeAlertHi = "सामान्य गलती: आरोही भुजा जल के लिए अपारगम्य (Impermeable) होती है!",
            presetParams = mapOf("adh" to 100f)
        )
    )
}
