package com.example.engine

import com.example.model.SimId
import com.example.model.Subject

data class UnitCinemaChapter(
    val simId: SimId,
    val stepTitleEn: String,
    val stepTitleHi: String,
    val formula: String,
    val gurujiLineEn: String,
    val gurujiLineHi: String,
    val weightageTag: String
)

data class UnitCinemaSaga(
    val id: String,
    val subject: Subject,
    val titleEn: String,
    val titleHi: String,
    val subtitleEn: String,
    val subtitleHi: String,
    val flowChain: String,
    val examWeightageEn: String,
    val examWeightageHi: String,
    val ncertNotesEn: String,
    val ncertNotesHi: String,
    val shortNotesEn: List<String>,
    val shortNotesHi: List<String>,
    val chapters: List<UnitCinemaChapter>
)

object UnitCinemaCatalog {
    val sagas: List<UnitCinemaSaga> = listOf(
        // PHYSICS (3 Macro-Units)
        UnitCinemaSaga(
            id = "phy_mechanics",
            subject = Subject.PHYSICS,
            titleEn = "11th Mechanics Saga",
            titleHi = "कक्षा 11 यांत्रिकी महा-मूवी",
            subtitleEn = "Kinematics → NLM → WEP → Circular → COM → Rotational",
            subtitleHi = "गतिकी → न्यूटन नियम → कार्य-ऊर्जा → वृत्तीय → घूर्णन",
            flowChain = "Kinematics → NLM → WEP → COM → Rolling",
            examWeightageEn = "~38% Combined Weightage in JEE Advanced (High-Yield!)",
            examWeightageHi = "JEE एडवांस में संयुक्त रूप से ~38% वेटेज (अति महत्वपूर्ण!)",
            ncertNotesEn = "NCERT Class 11 Ch. 3–7: One moving body travels from projectile launch to ramp friction, pulley constraint, energy conservation, and pure rolling transition.",
            ncertNotesHi = "NCERT कक्षा 11 अध्याय 3–7: एक ही गतिशील वस्तु प्रक्षेप्य, आनत तल घर्षण, घिरनी तनाव, ऊर्जा संरक्षण और शुद्ध लोटनिक गति से गुज़रती है।",
            shortNotesEn = listOf(
                "Projectile peak speed = u·cosθ (never zero!)",
                "Incline slip only when tan θ > μ; N = mg·cosθ",
                "Pure rolling condition: v = ωR (static friction vanishes)"
            ),
            shortNotesHi = listOf(
                "प्रक्षेप्य शीर्ष चाल = u·cosθ (शून्य नहीं होती!)",
                "आनत तल फिसलन तभी जब tan θ > μ; N = mg·cosθ",
                "शुद्ध लोटनिक शर्त: v = ωR (घर्षण शून्य)"
            ),
            chapters = listOf(
                UnitCinemaChapter(SimId.PROJECTILE, "1. Kinematics Launch", "1. प्रक्षेप्य गतिकी", "R = u² sin(2θ) / g", "Watch horizontal glide stay steady while gravity pulls down!", "क्षैतिज चाल एकसमान रहती है और गुरुत्व नीचे खींचता है!", "1–2 Qs/paper"),
                UnitCinemaChapter(SimId.INCLINED_PLANE, "2. NLM & Ramp Friction", "2. आनत तल व घर्षण", "a = g(sinθ − μcosθ)", "Compare tanθ vs μ first before touching mass!", "द्रव्यमान से पहले tanθ व μ की तुलना करें!", "High Yield"),
                UnitCinemaChapter(SimId.PULLEY_SYSTEM, "3. Constraint & Energy", "3. घिरनी व कार्य-ऊर्जा", "a = (m₂−m₁)g/(m₁+m₂)", "One tight rope links both masses together!", "एक ही डोरी दोनों द्रव्यमानों को जोड़ती है!", "1–2 Qs/paper"),
                UnitCinemaChapter(SimId.ROLLING_SLIPPING_3D, "4. Rotational Rolling", "4. घूर्णन व लोटनिक गति", "v = (v₀ + kω₀R)/(1+k)", "Conserve L about contact point until v = ωR!", "संपर्क बिंदु के परितः L संरक्षित रखें!", "~38% Combined")
            )
        ),
        UnitCinemaSaga(
            id = "phy_electrodynamics",
            subject = Subject.PHYSICS,
            titleEn = "Electrodynamics Saga",
            titleHi = "विद्युतगतिकी महा-मूवी",
            subtitleEn = "Electrostatics → Capacitor → Current → Magnetism → EMI → AC → Semi",
            subtitleHi = "स्थिरवैद्युत → संधारित्र → धारा → चुंबकत्व → EMI → AC",
            flowChain = "Charge → Field → Circuit → Magnet → EMI → AC",
            examWeightageEn = "Current & Electrostatics: ~2–3 Qs each • Modern Physics: ~14–18%",
            examWeightageHi = "धारा व स्थिरवैद्युत: प्रत्येक ~2–3 प्रश्न • आधुनिक भौतिकी: ~14–18%",
            ncertNotesEn = "NCERT Class 12 Ch. 1–7 & 14: Track one electron from resting charge field to capacitor storage, circuit drift, magnetic torque, Faraday induction, and semiconductor logic.",
            ncertNotesHi = "NCERT कक्षा 12 अध्याय 1–7 व 14: एक इलेक्ट्रॉन की यात्रा — स्थिर क्षेत्र, संधारित्र ऊर्जा, परिपथ धारा, चुंबकीय बल व फैराडे प्रेरण।",
            shortNotesEn = listOf(
                "Dipole torque τ = pE sinθ; stable equilibrium at θ = 0°",
                "Metre Bridge balance: R / S = l / (100 − l)",
                "Modern Physics delivers ~3–4 Qs per JEE Main paper!"
            ),
            shortNotesHi = listOf(
                "द्विध्रुव बलआघूर्ण τ = pE sinθ; स्थायी संतुलन θ = 0°",
                "मीटर ब्रिज संतुलन: R / S = l / (100 − l)",
                "आधुनिक भौतिकी से प्रति पेपर ~3–4 प्रश्न!"
            ),
            chapters = listOf(
                UnitCinemaChapter(SimId.ELECTRIC_DIPOLE, "1. Dipole Torque Field", "1. विद्युत द्विध्रुव क्षेत्र", "τ = pE sinθ", "Opposing charges twist the dipole straight into E!", "विपरीत आवेश द्विध्रुव को क्षेत्र दिशा में मोड़ देते हैं!", "2–3 Qs each"),
                UnitCinemaChapter(SimId.VECTOR_PLANES_3D, "2. Flux & Normal Planes", "2. विद्युत फ्लक्स व तल", "Φ = E · A cosθ", "Flux peaks when field pierces perpendicular to area!", "जब क्षेत्र तल के लंबवत हो तब फ्लक्स अधिकतम!", "2–3 Qs each"),
                UnitCinemaChapter(SimId.COMPLEX_ARGAND_3D, "3. AC Phasor Rotation", "3. AC फेज़र घूर्णन", "Z = √(R² + (Xʟ−Xc)²)", "Impedance works exactly like rotating vectors in Argand plane!", "प्रतिबाधा बिल्कुल अर्गांड तल सदिश की तरह घूमती है!", "~3–4 Qs Mod")
            )
        ),
        UnitCinemaSaga(
            id = "phy_heat_optics",
            subject = Subject.PHYSICS,
            titleEn = "Heat, Waves & Optics",
            titleHi = "ऊष्मा, तरंग व प्रकाशिकी",
            subtitleEn = "Thermodynamics & KTG → SHM & Waves → Ray & Wave Optics",
            subtitleHi = "ऊष्मागतिकी → सरल आवर्त गति व तरंग → प्रकाशिकी",
            flowChain = "KTG → Thermo → SHM → Waves → Optics",
            examWeightageEn = "Optics & Waves: ~2–3 Qs/paper • Quick formula scoring unit!",
            examWeightageHi = "प्रकाशिकी व तरंग: ~2–3 प्रश्न प्रति पेपर • आसान स्कोरिंग!",
            ncertNotesEn = "NCERT Class 11 Ch. 12–15 & Class 12 Ch. 9–10: Gas molecules transfer energy; oscillators launch waves; rays obey Cartesian sign convention 1/f = 1/v − 1/u.",
            ncertNotesHi = "NCERT कक्षा 11 (12–15) व 12 (9–10): ऊष्मा, दोलन, तरंगें और किरण प्रकाशिकी (1/f = 1/v − 1/u)।",
            shortNotesEn = listOf(
                "Convex lens object at 2F → real inverted same-size image at 2F",
                "SHM total energy E = ½kA² stays constant",
                "Always check focal sign (+ convex, − concave)!"
            ),
            shortNotesHi = listOf(
                "उत्तल लेंस में 2F पर वस्तु → बराबर वास्तविक प्रतिबिंब",
                "सरल आवर्त गति कुल ऊर्जा E = ½kA² नियत रहती है",
                "फोकस चिह्न (+ उत्तल, − अवतल) ज़रूर जाँचें!"
            ),
            chapters = listOf(
                UnitCinemaChapter(SimId.RAY_OPTICS_3D, "1. Lens Image Tracing", "1. लेंस प्रतिबिंब रचना", "1/f = 1/v − 1/u", "Move u toward F and watch image race to infinity!", "वस्तु को F की ओर लाओ और प्रतिबिंब को अनंत भागते देखो!", "2–3 Qs"),
                UnitCinemaChapter(SimId.CALC_SURFACE_3D, "2. 2D Wave Interference", "2. 2D तरंग व्यतिकरण", "y = A sin(kx)·cos(kz)", "Constructive crests brighten while troughs cancel!", "समान कला में तरंगें जुड़कर शिखर बनाती हैं!", "1–2 Qs")
            )
        ),
        // CHEMISTRY (3 Macro-Units)
        UnitCinemaSaga(
            id = "chem_organic",
            subject = Subject.CHEMISTRY,
            titleEn = "Organic Mechanism Journey",
            titleHi = "कार्बनिक अभिक्रिया महा-मूवी",
            subtitleEn = "GOC → Hydrocarbons → Haloalkanes → Alcohols → Carbonyls → Amines → Biomolecules",
            subtitleHi = "GOC → हाइड्रोकार्बन → हैलोऐल्केन → ऐल्कोहॉल → कार्बोनिल → जैव अणु",
            flowChain = "GOC → Alkene → R-X → -OH → -CHO → Biomolecules",
            examWeightageEn = "GOC & Mechanisms: ~12–16% • Biomolecules: ~1–2 Qs consistently",
            examWeightageHi = "GOC व क्रियाविधि: ~12–16% • जैव अणु: हर वर्ष ~1–2 प्रश्न",
            ncertNotesEn = "NCERT Class 11–12 Organic: Follow electrons from nucleophile to electrophile through steric rules, Walden inversion, and conformational energy wells.",
            ncertNotesHi = "NCERT कक्षा 11–12 कार्बनिक: नाभिकस्नेही से इलेक्ट्रॉनरागी तक इलेक्ट्रॉन प्रवाह, वाल्डेन व्युत्क्रमण व संरूपण ऊर्जा।",
            shortNotesEn = listOf(
                "SN2 order: CH₃ > 1° > 2° >> 3° (polar aprotic solvent)",
                "Anti (180°) staggered conformer beats Eclipsed by 12.5 kJ/mol",
                "Aldol needs α-H; Cannizzaro occurs without α-H"
            ),
            shortNotesHi = listOf(
                "SN2 क्रम: CH₃ > 1° > 2° >> 3° (ध्रुवीय अप्रोटिक विलायक)",
                "एंटाई (180°) संरूपण एक्लिप्सड से 12.5 kJ/mol अधिक स्थायी",
                "ऐल्डोल हेतु α-H आवश्यक; कैनिज़ारो बिना α-H के"
            ),
            chapters = listOf(
                UnitCinemaChapter(SimId.VSEPR_SHAPES, "1. GOC & Hybridization", "1. GOC व संकरण", "LP-LP > LP-BP > BP-BP", "Electron clouds push bonds into real 3D angles!", "इलेक्ट्रॉन बादल बंधों को 3D कोण में मोड़ते हैं!", "~12–16%"),
                UnitCinemaChapter(SimId.SN2_MECHANISM, "2. SN2 Backside Attack", "2. SN2 पृष्ठ आक्रमण", "Rate = k[R-X][Nu⁻]", "OH⁻ flips carbon like an umbrella in 1 smooth step!", "OH⁻ कार्बन को छाते की तरह पलट देता है!", "~12–16%"),
                UnitCinemaChapter(SimId.NEWMAN_CONFORMERS_3D, "3. Stereo & Conformers", "3. त्रिविम व संरूपण", "E(θ) = 6.25(1+cos3θ)", "180° Anti keeps bulky groups maximally far apart!", "180° एंटाई पर बड़े समूह सबसे दूर रहते हैं!", "1–2 Qs")
            )
        ),
        UnitCinemaSaga(
            id = "chem_physical",
            subject = Subject.CHEMISTRY,
            titleEn = "Physical Chem Energy Flow",
            titleHi = "भौतिक रसायन ऊर्जा प्रवाह",
            subtitleEn = "Mole → Thermodynamics → Equilibrium → Electrochemistry → Kinetics",
            subtitleHi = "मोल → ऊष्मागतिकी → साम्यावस्था → वैद्युत रसायन → बलगतिकी",
            flowChain = "Mole → ΔG → K_eq → E_cell → Rate k",
            examWeightageEn = "Kinetics & Electrochemistry: ~1–2 Qs consistently every year",
            examWeightageHi = "बलगतिकी व वैद्युत रसायन: प्रति वर्ष ~1–2 प्रश्न निश्चित",
            ncertNotesEn = "NCERT Class 11–12 Physical: ΔG° = −RT ln K = −nFE° links spontaneity, equilibrium, batteries, and reaction speed.",
            ncertNotesHi = "NCERT कक्षा 11–12 भौतिक रसायन: ΔG° = −RT ln K = −nFE° सभी अध्यायों को जोड़ता है।",
            shortNotesEn = listOf(
                "First-order half-life t₁/₂ = 0.693 / k (independent of [R]₀)",
                "ΔG = ΔH − TΔS (< 0 for spontaneous reaction)",
                "Keq > 1 implies negative ΔG° and positive E°cell"
            ),
            shortNotesHi = listOf(
                "प्रथम कोटि अर्ध-आयु t₁/₂ = 0.693 / k (सांद्रता पर अनिर्भर)",
                "ΔG = ΔH − TΔS (स्वतः क्रिया हेतु < 0)",
                "Keq > 1 होने पर ΔG° ऋणात्मक व E°cell धनात्मक"
            ),
            chapters = listOf(
                UnitCinemaChapter(SimId.PRECIPITATE_LAB, "1. Equilibrium & Ppt", "1. साम्यावस्था व अवक्षेप", "Q_sp > K_sp ⇒ Ppt↓", "Exceeding Ksp triggers colorful instant precipitation!", "Ksp पार होते ही रंगीन अवक्षेप गिरता है!", "1–2 Qs"),
                UnitCinemaChapter(SimId.ENZYME_DOCKING, "2. Kinetics & Catalysis", "2. बलगतिकी व उत्प्रेरक", "k = A·e^(−Ea/RT)", "Catalysts carve a lower activation energy tunnel!", "उत्प्रेरक सक्रियण ऊर्जा अवरोध छोटा करता है!", "1–2 Qs")
            )
        ),
        UnitCinemaSaga(
            id = "chem_inorganic",
            subject = Subject.CHEMISTRY,
            titleEn = "Inorganic Logic Map",
            titleHi = "अकार्बनिक तर्क मानचित्र",
            subtitleEn = "Periodic Table → Bonding → Coordination → d & f Block → Salt Analysis",
            subtitleHi = "आवर्त सारणी → बंधन → उपसहसंयोजन → d-f ब्लॉक → लवण विश्लेषण",
            flowChain = "Trends → VSEPR → CFT → d/f Color → Salt Test",
            examWeightageEn = "Coordination & Bonding: ~2–3 Qs each in JEE Main & Adv!",
            examWeightageHi = "उपसहसंयोजन व बंधन: प्रत्येक ~2–3 प्रश्न (JEE मेन व एडवांस)!",
            ncertNotesEn = "NCERT Class 11 Ch. 3–4 & Class 12 Ch. 8–9: Ligand strength splits d-orbitals producing color, magnetism, and exact salt-test precipitates.",
            ncertNotesHi = "NCERT कक्षा 11 (3–4) व 12 (8–9): प्रबल लिगैंड d-कक्षकों का विपाटन कर रंग व चुंबकत्व तय करते हैं।",
            shortNotesEn = listOf(
                "CFSE = (−0.4·t₂g + 0.6·eg)Δ₀",
                "Spin-only moment μ = √(n(n+2)) BM",
                "Spectrochemical: CO/CN⁻ strong > H₂O > halides weak"
            ),
            shortNotesHi = listOf(
                "CFSE = (−0.4·t₂g + 0.6·eg)Δ₀",
                "चुंबकीय आघूर्ण μ = √(n(n+2)) BM",
                "प्रबल लिगैंड CO/CN⁻ इलेक्ट्रॉन युग्मन कराते हैं"
            ),
            chapters = listOf(
                UnitCinemaChapter(SimId.VSEPR_SHAPES, "1. Bonding Geometry", "1. रासायनिक बंधन ज्यामिति", "Steric = BP + LP", "Lone pairs compress H₂O down to 104.5°!", "एकाकी युग्म H₂O का कोण 104.5° कर देते हैं!", "2–3 Qs"),
                UnitCinemaChapter(SimId.CRYSTAL_FIELD, "2. Coordination CFT", "2. उपसहसंयोजन CFT", "CFSE vs Pairing P", "Watch d⁶ flip from paramagnetic to diamagnetic!", "d⁶ को अनुचुंबकीय से प्रतिचुंबकीय बदलते देखें!", "2–3 Qs"),
                UnitCinemaChapter(SimId.PRECIPITATE_LAB, "3. Salt Color Tests", "3. लवण रंग परीक्षण", "AgCl(W) • PbI₂(Y)", "Exact NCERT precipitate colors locked visually!", "NCERT के सटीक अवक्षेप रंग याद रखें!", "1–2 Qs")
            )
        ),
        // MATHEMATICS (2 Macro-Units)
        UnitCinemaSaga(
            id = "math_calculus",
            subject = Subject.MATHEMATICS,
            titleEn = "Calculus Linked Chain",
            titleHi = "कलन (Calculus) महा-मूवी",
            subtitleEn = "Limits → Continuity → Derivatives → Integrals → Area → Diff. Eq.",
            subtitleHi = "सीमा → सांतत्य → अवकलन → समाकलन → क्षेत्रफल → अवकल समीकरण",
            flowChain = "Limit → Slope (dy/dx) → Area (∫y dx) → ODE",
            examWeightageEn = "Calculus: ~30–35% in JEE Adv & ~3–4 Qs in JEE Main!",
            examWeightageHi = "कलन: JEE एडवांस में ~30–35% और JEE मेन में ~3–4 प्रश्न!",
            ncertNotesEn = "NCERT Class 12 Ch. 5–9: Derivative measures instant slope; Integration sweeps area beneath that exact curve; Volume spins area around an axis.",
            ncertNotesHi = "NCERT कक्षा 12 अध्याय 5–9: अवकलन ढाल मापता है और समाकलन उसी वक्र के नीचे का क्षेत्रफल जोड़ता है।",
            shortNotesEn = listOf(
                "At local max/min: ∂f/∂x = ∂f/∂y = 0 (flat tangent)",
                "Volume of revolution: V = π ∫ y² dx",
                "Avg value of sin²(kx) over half/full period = 1/2"
            ),
            shortNotesHi = listOf(
                "स्थानीय उच्चिष्ठ/निम्निष्ठ पर ∂f/∂x = ∂f/∂y = 0",
                "परिक्रमण आयतन: V = π ∫ y² dx",
                "sin²(kx) का औसत मान सदैव 1/2 होता है"
            ),
            chapters = listOf(
                UnitCinemaChapter(SimId.CALC_SURFACE_3D, "1. Slope to Volume 3D", "1. ढाल से आयतन 3D", "V = π∫y²dx", "Watch flat tangent peaks transform into solid volume!", "समतल शिखर को ठोस आयतन बनते देखें!", "30–35% Adv")
            )
        ),
        UnitCinemaSaga(
            id = "math_coord_vec3d",
            subject = Subject.MATHEMATICS,
            titleEn = "Coordinate & Vector-3D",
            titleHi = "निर्देशांक व सदिश-3D मूवी",
            subtitleEn = "Conic Locus → Argand Rotations → Vector Planes Intersection",
            subtitleHi = "शांकव पथ → अर्गांड घूर्णन → समतल प्रतिच्छेदन",
            flowChain = "Locus (e) → Argand (r∠θ) → Planes (n₁×n₂)",
            examWeightageEn = "Vector & 3D Geometry: ~2–3 Qs consistently every paper!",
            examWeightageHi = "सदिश व 3D ज्यामिति: प्रति पेपर ~2–3 प्रश्न निश्चित!",
            ncertNotesEn = "NCERT Class 11–12 Maths: One eccentricity ratio PF/PM = e generates all 4 conics; normal cross-product gives intersecting line.",
            ncertNotesHi = "NCERT कक्षा 11–12 गणित: केवल एक अनुपात PF/PM = e चारों शांकव वक्र बना देता है।",
            shortNotesEn = listOf(
                "e=0 Circle | e<1 Ellipse | e=1 Parabola | e>1 Hyperbola",
                "De Moivre: (r∠θ)ⁿ = rⁿ ∠ (nθ)",
                "Line of intersection direction: n₁ × n₂"
            ),
            shortNotesHi = listOf(
                "e=0 वृत्त | <1 दीर्घवृत्त | =1 परवलय | >1 अतिपरवलय",
                "डि-मॉइवर नियम: (r∠θ)ⁿ = rⁿ ∠ (nθ)",
                "समतलों की प्रतिच्छेदन रेखा दिशा: n₁ × n₂"
            ),
            chapters = listOf(
                UnitCinemaChapter(SimId.CONIC_LOCUS_3D, "1. Conic Morphing (e)", "1. शांकव रूपांतरण (e)", "PF / PM = e", "Slide e from 0 to 1.5 and see all 4 curves!", "e को 0 से 1.5 बदलते ही चारों वक्र बनते हैं!", "1–2 Qs"),
                UnitCinemaChapter(SimId.VECTOR_PLANES_3D, "2. Planes & Normals", "2. समतल व अभिलंब", "d = n₁ × n₂", "Normals reveal dihedral angle instantly!", "अभिलंब तुरंत दोनों समतलों का कोण बताते हैं!", "2–3 Qs"),
                UnitCinemaChapter(SimId.COMPLEX_ARGAND_3D, "3. Complex Spin", "3. सम्मिश्र घूर्णन", "zⁿ = rⁿ ∠ (nθ)", "Multiplying by i rotates any point +90°!", "i से गुणा करते ही सदिश +90° घूमता है!", "1–2 Qs")
            )
        ),
        // BIOLOGY (3 Macro-Units)
        UnitCinemaSaga(
            id = "bio_human_phys",
            subject = Subject.BIOLOGY,
            titleEn = "Human Physiology Cinema",
            titleHi = "मानव शरीर क्रिया मूवी",
            subtitleEn = "Cardiac Cycle → Neural Control → Enzymes & Metabolism",
            subtitleHi = "हृदय चक्र → तंत्रिका नियंत्रण → एंजाइम क्रिया",
            flowChain = "SA Node → Cardiac Pump → Enzyme → Control",
            examWeightageEn = "High-yield NEET scoring unit — clean diagram & sequence Qs!",
            examWeightageHi = "NEET हेतु उच्च स्कोरिंग यूनिट — चित्र व क्रम प्रश्न!",
            ncertNotesEn = "NCERT Class 11 Ch. 18 & 21: Every 0.8s heartbeat executes atrial systole, ventricular systole, and joint diastole in strict order.",
            ncertNotesHi = "NCERT कक्षा 11 अध्याय 18 व 21: हर 0.8s में हृदय चक्र निश्चित क्रम में चलता है।",
            shortNotesEn = listOf(
                "Cardiac Output = HR × Stroke Volume (~5 L/min)",
                "Lub = AV valves close; Dub = Semilunar valves close",
                "Enzymes lower Ea without shifting ΔG"
            ),
            shortNotesHi = listOf(
                "कार्डियक आउटपुट = HR × स्ट्रोक आयतन (~5 L/min)",
                "लब = AV कपाट बंद; डब = अर्धचंद्राकार कपाट बंद",
                "एंजाइम ΔG बदले बिना सक्रियण ऊर्जा घटाते हैं"
            ),
            chapters = listOf(
                UnitCinemaChapter(SimId.CARDIAC_CYCLE, "1. 0.8s Heart Loop", "1. 0.8s हृदय चक्र", "CO = HR × SV", "See Lub-Dub valves open & snap shut live!", "लब-डब कपाटों को खुलते-बंद होते लाइव देखें!", "NEET Core"),
                UnitCinemaChapter(SimId.ENZYME_DOCKING, "2. Enzyme Catalysis", "2. एंजाइम सक्रियता", "v = Vmax[S]/(Km+[S])", "Specific substrate locks right into active site!", "सही सब्सट्रेट सक्रिय स्थल में लॉक होता है!", "NEET Core")
            )
        ),
        UnitCinemaSaga(
            id = "bio_genetics",
            subject = Subject.BIOLOGY,
            titleEn = "Genetics & Molecular Basis",
            titleHi = "आनुवंशिकी व आण्विक आधार",
            subtitleEn = "DNA Structure → Chargaff Rules → Replication → Enzyme Control",
            subtitleHi = "DNA संरचना → चारगॉफ नियम → प्रतिकृति → एंजाइम",
            flowChain = "DNA → H-Bonds → Chargaff → Replication",
            examWeightageEn = "NEET Molecular Basis of Inheritance: ~5–6 Qs EVERY single year!",
            examWeightageHi = "NEET आण्विक आधार: हर वर्ष निश्चित रूप से ~5–6 प्रश्न!",
            ncertNotesEn = "NCERT Class 12 Ch. 5–6: Antiparallel strands hold A=T (2 H-bonds) and G≡C (3 H-bonds) at 0.34 nm base-pair spacing.",
            ncertNotesHi = "NCERT कक्षा 12 अध्याय 5–6: A=T (2 H-बंध) व G≡C (3 H-बंध), क्षार-युग्म दूरी 0.34 nm।",
            shortNotesEn = listOf(
                "Length of DNA = bp × 0.34 nm (E. coli ≈ 1.36 mm)",
                "GC-rich DNA melts at higher temperature (3 H-bonds)",
                "Replication proceeds strictly 5' → 3'!"
            ),
            shortNotesHi = listOf(
                "DNA लंबाई = bp × 0.34 nm",
                "अधिक GC% वाला DNA उच्च ताप पर पिघलता है",
                "प्रतिकृति सदैव 5' → 3' दिशा में चलती है!"
            ),
            chapters = listOf(
                UnitCinemaChapter(SimId.DNA_HELIX, "1. DNA Double Helix", "1. DNA द्वि-कुंडलिनी", "H = 3(GC) + 2(AT)", "Slide GC% to watch H-bonds multiply live!", "GC% बदलकर हाइड्रोजन बंध बढ़ते हुए देखें!", "5–6 Qs/yr!")
            )
        ),
        UnitCinemaSaga(
            id = "bio_plant_eco",
            subject = Subject.BIOLOGY,
            titleEn = "Plant Physiology & Ecology",
            titleHi = "पादप कार्यिकी व पारिस्थितिकी",
            subtitleEn = "Enzymatic Carbon Fixation → Energy Pyramids → Adaptation",
            subtitleHi = "एंजाइम कार्बन स्थिरीकरण → ऊर्जा पिरामिड → अनुकूलन",
            flowChain = "Light → Enzymes → ATP → Pyramid (10%)",
            examWeightageEn = "Consistent high-accuracy NEET NCERT lines (~3–4 Qs combined).",
            examWeightageHi = "NCERT पंक्तियों पर आधारित सटीक NEET प्रश्न (~3–4 प्रश्न)।",
            ncertNotesEn = "NCERT Class 11–12: Energy transfers at ~10% efficiency across trophic levels; RuBisCO enzyme drives carbon fixation.",
            ncertNotesHi = "NCERT कक्षा 11–12: ऊर्जा प्रवाह ~10% नियम मानता है और RuBisCO कार्बन स्थिरीकरण करता है।",
            shortNotesEn = listOf(
                "10% Law: Only 10% energy moves up each trophic level",
                "Pyramids of energy are ALWAYS upright",
                "RuBisCO is the most abundant enzyme in the biosphere"
            ),
            shortNotesHi = listOf(
                "10% नियम: केवल 10% ऊर्जा अगले पोषण स्तर पर जाती है",
                "ऊर्जा का पिरामिड सदैव सीधा होता है",
                "RuBisCO पृथ्वी पर सर्वाधिक पाया जाने वाला एंजाइम है"
            ),
            chapters = listOf(
                UnitCinemaChapter(SimId.ENZYME_DOCKING, "1. RuBisCO Active Site", "1. RuBisCO सक्रिय स्थल", "K_m & V_max", "Temperature & pH tune enzyme reaction rate!", "ताप व pH एंजाइम की गति नियंत्रित करते हैं!", "3–4 Qs")
            )
        )
    )
}
