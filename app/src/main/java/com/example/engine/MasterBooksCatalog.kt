package com.example.engine

import com.example.model.NarrationPhase
import com.example.model.SimCategory
import com.example.model.SimId
import com.example.model.SimulationMeta
import com.example.model.SliderSpec
import com.example.model.Subject

object MasterBooksCatalog {
    val extraSimulations: List<SimulationMeta> = listOf(
        SimulationMeta(
            id = SimId.PULLEY_SYSTEM,
            subject = Subject.PHYSICS,
            category = SimCategory.NCERT_CORE,
            bookTag = "NCERT Core",
            titleHinglish = "Atwood Pulley System 3D",
            titleHindi = "घिरनी प्रणाली (Pulley System)",
            subtitleHinglish = "Two-mass tension, exact acceleration & free-body forces",
            subtitleHindi = "दो द्रव्यमानों का तनाव बल (Tension) व सटीक त्वरण",
            ncertClass = "Class 11",
            ncertChapterHinglish = "Physics: Laws of Motion",
            ncertChapterHindi = "भौतिकी: गति के नियम (Laws of Motion)",
            ncertPageRef = "Sec 5.7 • p.100",
            examTag = "JEE / NEET",
            primaryFormula = "a = (m₂−m₁)g/(m₁+m₂)  |  T = 2m₁m₂g/(m₁+m₂)",
            sliders = listOf(
                SliderSpec("m1", "Mass m₁", "द्रव्यमान m₁", "kg", 1f, 15f, 0f, 4f),
                SliderSpec("m2", "Mass m₂", "द्रव्यमान m₂", "kg", 1f, 15f, 0f, 8f)
            ),
            phases = listOf(
                NarrationPhase(
                    0f, 1f,
                    "Ideal String Tension", "आदर्श डोरी तनाव",
                    "Massless frictionless pulley mein tension T dono taraf equal rehta hai. Bhaari block m2 neeche aur halka block m1 upar accelerate hota hai.",
                    "घर्षणरहित घिरनी (Frictionless Pulley) में तनाव बल T दोनों ओर समान रहता है। भारी द्रव्यमान नीचे तथा हल्का ऊपर त्वरित होता है।"
                )
            ),
            keyNotesHinglish = listOf(
                "Total tension on pulley ceiling hook = 2T.",
                "If m₁ = m₂, acceleration is zero and T = mg."
            ),
            keyNotesHindi = listOf(
                "घिरनी के हुक पर कुल बल = 2T होता है।",
                "यदि m₁ = m₂ हो तो त्वरण शून्य और T = mg होगा।"
            )
        ),
        SimulationMeta(
            id = SimId.MONKEY_ROPE,
            subject = Subject.PHYSICS,
            category = SimCategory.MASTER_BOOKS,
            bookTag = "HCV / Irodov Style",
            titleHinglish = "Monkey-Climbing-Rope",
            titleHindi = "बंदर और रस्सी तनाव (Monkey-Rope)",
            subtitleHinglish = "Breaking tension limit, climbing up vs sliding down FBD",
            subtitleHindi = "रस्सी टूटने की सीमा, ऊपर चढ़ने व फिसलने का बल संतुलन",
            ncertClass = "Class 11",
            ncertChapterHinglish = "Laws of Motion (HCV Ch 5 Pattern)",
            ncertChapterHindi = "गति के नियम (HCV पैटर्न)",
            ncertPageRef = "Classic Mechanics",
            examTag = "JEE Adv / Main",
            primaryFormula = "T = m(g + a_up)  |  T_max ≥ m(g + a)",
            sliders = listOf(
                SliderSpec("mass", "Monkey Mass (m)", "द्रव्यमान (m)", "kg", 20f, 60f, 0f, 40f),
                SliderSpec("acc", "Acceleration (a)", "त्वरण (a: +ऊपर, −नीचे)", "m/s²", -8f, 10f, 0f, 4f),
                SliderSpec("tbreak", "Breaking Limit", "रस्सी टूटने की सीमा", "N", 350f, 900f, 0f, 600f)
            ),
            phases = listOf(
                NarrationPhase(
                    0f, 1f,
                    "Tension Spike Analysis", "तनाव विश्लेषण",
                    "Jab monkey upar accelerate karta hai toh rope tension T equals m into g plus a badh jaata hai. Agar T breaking limit se zyada ho toh rope snap kar jaati hai.",
                    "जब बंदर ऊपर की ओर त्वरित होता है तो रस्सी का तनाव बल T = m(g + a) बढ़ जाता है। सीमा पार होते ही रस्सी टूट जाती है।"
                )
            ),
            keyNotesHinglish = listOf(
                "Constant speed climbing (a = 0) gives T = mg.",
                "Sliding down with acceleration a reduces tension: T = m(g − a)."
            ),
            keyNotesHindi = listOf(
                "समान वेग से चढ़ने (a = 0) पर T = mg होता है।",
                "नीचे त्वरण सहित फिसलने पर तनाव घटकर T = m(g − a) होता है।"
            )
        ),
        SimulationMeta(
            id = SimId.ROTATING_DISC,
            subject = Subject.PHYSICS,
            category = SimCategory.MASTER_BOOKS,
            bookTag = "Irodov / HCV Style",
            titleHinglish = "Rotating Disc & Slip Block",
            titleHindi = "घूर्णन डिस्क और फिसलन (Centrifugal)",
            subtitleHinglish = "Centripetal friction threshold, ω²r vs μg in 3D",
            subtitleHindi = "अपकेंद्रीय बल (Centrifugal Force) व घर्षण सीमा",
            ncertClass = "Class 11",
            ncertChapterHinglish = "Circular Motion & Friction",
            ncertChapterHindi = "वृत्तीय गति व जड़त्व आघूर्ण (Circular Motion)",
            ncertPageRef = "Classic Mechanics",
            examTag = "JEE Main / Adv",
            primaryFormula = "mω²r ≤ μmg  ⇒  ω_max = √(μg / r)",
            sliders = listOf(
                SliderSpec("omega", "Angular Speed (ω)", "कोणीय वेग (ω)", "rad/s", 1f, 8f, 0f, 3f),
                SliderSpec("r", "Radius (r)", "त्रिज्या (r)", "m", 0.2f, 1.5f, 0f, 0.5f),
                SliderSpec("mu", "Friction (μ)", "घर्षण गुणांक (μ)", "", 0.1f, 1.0f, 0f, 0.4f)
            ),
            phases = listOf(
                NarrationPhase(
                    0f, 1f,
                    "Centripetal Limit", "अभिकेंद्रीय सीमा",
                    "Rotating frame mein block par outward centrifugal force m omega square r lagta hai, jise static friction mu m g balance karta hai.",
                    "घूर्णन फ्रेम में ब्लॉक पर बाहर की ओर अपकेंद्रीय बल (Centrifugal Force) लगता है, जिसे स्थैतिक घर्षण बल संतुलित करता है।"
                )
            ),
            keyNotesHinglish = listOf(
                "Slip condition is independent of block mass m.",
                "Outer coins slip first because ω²r grows linearly with r."
            ),
            keyNotesHindi = listOf(
                "फिसलन की शर्त ब्लॉक के द्रव्यमान पर निर्भर नहीं करती।",
                "केंद्र से अधिक दूरी वाला ब्लॉक सबसे पहले फिसलता है।"
            )
        ),
        SimulationMeta(
            id = SimId.RAY_OPTICS_3D,
            subject = Subject.PHYSICS,
            category = SimCategory.MASTER_BOOKS,
            bookTag = "HCV Ray Optics",
            titleHinglish = "Moving Lens Ray Optics 3D",
            titleHindi = "लेंस किरण प्रकाशिकी (Ray Optics)",
            subtitleHinglish = "Convex lens principal rays, real vs virtual image flip",
            subtitleHindi = "उत्तल लेंस मुख्य किरणें, वास्तविक व आभासी प्रतिबिंब",
            ncertClass = "Class 12",
            ncertChapterHinglish = "Ray Optics & Optical Instruments",
            ncertChapterHindi = "किरण प्रकाशिकी (Ray Optics)",
            ncertPageRef = "Sec 9.5 • p.327",
            examTag = "JEE / NEET",
            primaryFormula = "1/v − 1/u = 1/f  |  m = v / u",
            sliders = listOf(
                SliderSpec("f", "Focal Length (f)", "फोकस दूरी (f)", "cm", 8f, 25f, 0f, 15f),
                SliderSpec("u", "Object Distance |u|", "वस्तु दूरी |u|", "cm", 6f, 60f, 0f, 30f)
            ),
            phases = listOf(
                NarrationPhase(
                    0f, 1f,
                    "Focus Crossover", "फोकस पार परिवर्तन",
                    "Object ko 2f se focus ki taraf laane par real image door banti hai. Jaise hi object focus ke andar aata hai image virtual aur erect ho jaati hai.",
                    "वस्तु को 2f से फोकस की ओर लाने पर वास्तविक प्रतिबिंब बड़ा व दूर बनता है। फोकस के भीतर प्रतिबिंब आभासी व सीधा बनता है।"
                )
            ),
            keyNotesHinglish = listOf(
                "At u = −2f, real inverted image forms at v = +2f (same size).",
                "For u inside f, convex lens acts as a magnifying glass."
            ),
            keyNotesHindi = listOf(
                "u = −2f पर समान आकार का वास्तविक व उल्टा प्रतिबिंब v = +2f पर बनता है।",
                "फोकस के भीतर उत्तल लेंस आवर्धक लेंस की तरह कार्य करता है।"
            )
        ),
        SimulationMeta(
            id = SimId.CHIRAL_RS,
            subject = Subject.CHEMISTRY,
            category = SimCategory.MASTER_BOOKS,
            bookTag = "MS Chouhan Style",
            titleHinglish = "Chiral Center R/S 3D",
            titleHindi = "किरल केंद्र R/S विन्यास (Stereochemistry)",
            subtitleHinglish = "CIP priority rotation, clockwise R vs anti-clockwise S flip",
            subtitleHindi = "CIP प्राथमिकता क्रम, दक्षिणावर्त (R) व वामावर्त (S) घुमाव",
            ncertClass = "Class 12",
            ncertChapterHinglish = "Optical Isomerism & Chirality",
            ncertChapterHindi = "प्रकाशिक समावयवता (Optical Isomerism)",
            ncertPageRef = "MS Chouhan Pattern",
            examTag = "JEE Adv / NEET",
            primaryFormula = "CIP Priority: Z(Br)=35 > Z(Cl)=17 > C=6 > H=1",
            sliders = listOf(
                SliderSpec("swap", "Swap Groups (0=R, 1=S)", "समूह अदला-बदली (R↔S)", "", 0f, 1f, 1f, 0f)
            ),
            phases = listOf(
                NarrationPhase(
                    0f, 1f,
                    "CIP Priority Rule", "CIP प्राथमिकता नियम",
                    "Lowest priority group Hydrogen ko peeche rakh kar 1 se 2 se 3 trace karein. Clockwise hai toh R, anti-clockwise hai toh S configuration.",
                    "न्यूनतम प्राथमिकता समूह (H) को पीछे रखकर 1 → 2 → 3 देखें। दक्षिणावर्त (Clockwise) होने पर R व वामावर्त होने पर S होता है।"
                )
            ),
            keyNotesHinglish = listOf(
                "One pair exchange converts enantiomer R into S.",
                "Two exchanges retain the original configuration."
            ),
            keyNotesHindi = listOf(
                "किसी एक जोड़े की अदला-बदली R को S में बदल देती है।",
                "दो बार अदला-बदली करने से मूल विन्यास बना रहता है।"
            )
        ),
        SimulationMeta(
            id = SimId.CRYSTAL_FIELD,
            subject = Subject.CHEMISTRY,
            category = SimCategory.MASTER_BOOKS,
            bookTag = "VK Jaiswal Style",
            titleHinglish = "Crystal Field Splitting (Δ₀)",
            titleHindi = "क्रिस्टल क्षेत्र विपाटन (CFT Δ₀)",
            subtitleHinglish = "Octahedral d-orbital splitting, t₂g vs e_g & magnetic μ",
            subtitleHindi = "अष्टफलकीय d-कक्षक विपाटन, t₂g व e_g एवं चुंबकीय आघूर्ण",
            ncertClass = "Class 12",
            ncertChapterHinglish = "Coordination Compounds",
            ncertChapterHindi = "उपसहसंयोजन यौगिक (Coordination)",
            ncertPageRef = "Sec 9.5.1 • p.255",
            examTag = "JEE / NEET",
            primaryFormula = "CFSE = (−0.4·t₂g + 0.6·e_g)Δ₀  |  μ = √n(n+2)",
            sliders = listOf(
                SliderSpec("d", "d-Electrons (d¹–d⁹)", "d-इलेक्ट्रॉन संख्या", "", 1f, 9f, 1f, 6f),
                SliderSpec("strong", "Field (0=Weak, 1=Strong)", "लिगैंड क्षेत्र (0=दुर्बल, 1=प्रबल)", "", 0f, 1f, 1f, 1f)
            ),
            phases = listOf(
                NarrationPhase(
                    0f, 1f,
                    "t2g and eg Energy Gap", "t₂g व e_g ऊर्जा अंतर",
                    "Strong field ligand mein delta zero zyada hota hai, isliye pehle t2g low-spin pair hota hai. Weak field mein electron upar e g mein jaata hai.",
                    "प्रबल क्षेत्र लिगैंड (Strong Field) में ऊर्जा अंतर Δ₀ अधिक होता है, जिससे इलेक्ट्रॉन पहले t₂g कक्षकों में युग्मित होते हैं।"
                )
            ),
            keyNotesHinglish = listOf(
                "d⁶ strong field (e.g. [Fe(CN)₆]⁴⁻) is diamagnetic (n=0).",
                "d⁶ weak field (e.g. [FeF₆]⁴⁻) has n=4 unpaired electrons."
            ),
            keyNotesHindi = listOf(
                "d⁶ प्रबल क्षेत्र (जैसे [Fe(CN)₆]⁴⁻) प्रतिचुंबकीय (n=0) होता है।",
                "d⁶ दुर्बल क्षेत्र में n = 4 अयुग्मित इलेक्ट्रॉन होते हैं।"
            )
        ),
        SimulationMeta(
            id = SimId.SLIDING_FILAMENT,
            subject = Subject.BIOLOGY,
            category = SimCategory.MASTER_BOOKS,
            bookTag = "NCERT Exemplar",
            titleHinglish = "Sliding Filament Theory 3D",
            titleHindi = "सार्कोमियर संकुचन (Sliding Filament)",
            subtitleHinglish = "Actin-Myosin cross-bridge, Z-line pull & ATP cycle",
            subtitleHindi = "एक्टिन-मायोसिन क्रॉस-ब्रिज, Z-रेखा खिंचाव व ATP चक्र",
            ncertClass = "Class 11",
            ncertChapterHinglish = "Locomotion & Movement",
            ncertChapterHindi = "गमन एवं संचलन (Locomotion)",
            ncertPageRef = "Sec 20.2.2 • p.307",
            examTag = "NEET High-Yield",
            primaryFormula = "A-Band = Constant  |  H-Zone & I-Band Shrink",
            sliders = listOf(
                SliderSpec("ca", "Ca²⁺ Ion Trigger", "Ca²⁺ आयन सांद्रता", "%", 0f, 100f, 0f, 80f)
            ),
            phases = listOf(
                NarrationPhase(
                    0f, 1f,
                    "Cross-Bridge Cycling", "क्रॉस-ब्रिज चक्र",
                    "Calcium ions Troponin se jud kar Actin active site kholte hain. Myosin head ATP energy se Actin ko center ki taraf kheenchta hai.",
                    "कैल्शियम आयन (Ca²⁺) ट्रोपोनिन से जुड़कर एक्टिन के सक्रिय स्थल खोलते हैं। मायोसिन शीर्ष ATP ऊर्जा से एक्टिन को भीतर खींचता है।"
                )
            ),
            keyNotesHinglish = listOf(
                "NEET trap: A-band length never changes during contraction.",
                "Z-lines pull inward, sarcomere shortens."
            ),
            keyNotesHindi = listOf(
                "महत्वपूर्ण: संकुचन में A-बैंड की लंबाई नहीं बदलती।",
                "दोनों Z-रेखाएँ केंद्र की ओर खिंचकर सार्कोमियर छोटा करती हैं।"
            )
        ),
        SimulationMeta(
            id = SimId.LAC_OPERON,
            subject = Subject.BIOLOGY,
            category = SimCategory.MASTER_BOOKS,
            bookTag = "NCERT Exemplar",
            titleHinglish = "Lac Operon Gene Switch",
            titleHindi = "लैक ओपेरॉन जीन स्विच (Lac Operon)",
            subtitleHinglish = "Lactose inducer, repressor blockade & RNA Pol transcription",
            subtitleHindi = "लैक्टोज़ प्रेरक, दमनकारी प्रोटीन व प्रतिलेखन (Transcription)",
            ncertClass = "Class 12",
            ncertChapterHinglish = "Molecular Basis of Inheritance",
            ncertChapterHindi = "वंशागति का आणविक आधार (Gene Regulation)",
            ncertPageRef = "Sec 6.8.1 • p.117",
            examTag = "NEET High-Yield",
            primaryFormula = "i (Repressor) → o (Operator) → z, y, a Genes",
            sliders = listOf(
                SliderSpec("lactose", "Lactose Switch (0=OFF, 1=ON)", "लैक्टोज़ उपस्थिति (0=नहीं, 1=हाँ)", "", 0f, 1f, 1f, 1f)
            ),
            phases = listOf(
                NarrationPhase(
                    0f, 1f,
                    "Inducible Regulation", "प्रेरणीय जीन नियमन",
                    "Lactose present hone par repressor inactivate ho jaata hai aur RNA Polymerase lac z, y, a enzymes ka transcription start karta hai.",
                    "लैक्टोज़ की उपस्थिति में दमनकारी प्रोटीन निष्क्रिय हो जाता है और RNA पॉलीमरेज़ z, y, a जीनों का प्रतिलेखन प्रारंभ करता है।"
                )
            ),
            keyNotesHinglish = listOf(
                "lac z = β-galactosidase, lac y = permease, lac a = transacetylase.",
                "Lactose itself acts as the substrate AND inducer."
            ),
            keyNotesHindi = listOf(
                "lac z = β-गैलेक्टोसिडेज़, lac y = पर्मिएज़, lac a = ट्रांसएसिटाइलेज़।",
                "लैक्टोज़ स्वयं क्रियाधार (Substrate) व प्रेरक (Inducer) है।"
            )
        ),
        SimulationMeta(
            id = SimId.NEPHRON_COUNTER,
            subject = Subject.BIOLOGY,
            category = SimCategory.MASTER_BOOKS,
            bookTag = "NCERT High-Yield",
            titleHinglish = "Nephron Counter-Current 3D",
            titleHindi = "नेफ्रॉन प्रतिधारा क्रियाविधि (Counter-Current)",
            subtitleHinglish = "Henle loop & Vasa recta 300→1200 mOsm/L gradient",
            subtitleHindi = "हेनले लूप व वासा रेक्टा परासरण प्रवणता (300→1200 mOsm/L)",
            ncertClass = "Class 11",
            ncertChapterHinglish = "Excretory Products & Elimination",
            ncertChapterHindi = "उत्सर्जी उत्पाद एवं निष्कासन (Excretion)",
            ncertPageRef = "Sec 19.4 • p.295",
            examTag = "NEET High-Yield",
            primaryFormula = "300 (Cortex) → 1200 mOsm/L (Inner Medulla)",
            sliders = listOf(
                SliderSpec("adh", "ADH Hormone Level", "ADH हार्मोन स्तर", "%", 10f, 100f, 0f, 75f)
            ),
            phases = listOf(
                NarrationPhase(
                    0f, 1f,
                    "Osmolarity Gradient", "परासरण प्रवणता",
                    "Descending limb paani ke liye permeable aur ascending limb NaCl ke liye. Is counter-current flow se medulla mein 1200 milliosmol gradient banta hai.",
                    "अवरोही भुजा जल हेतु तथा आरोही भुजा NaCl हेतु पारगम्य है। इससे मध्यांश में 1200 mOsm/L की प्रवणता बनती है।"
                )
            ),
            keyNotesHinglish = listOf(
                "Human kidneys produce urine nearly 4 times more concentrated.",
                "NaCl and Urea are the two primary gradient solutes."
            ),
            keyNotesHindi = listOf(
                "मानव वृक्क प्रारंभिक निस्यंद से 4 गुना अधिक सांद्र मूत्र बनाते हैं।",
                "NaCl और यूरिया प्रवणता बनाए रखने वाले दो मुख्य विलेय हैं।"
            )
        )
    )
}
