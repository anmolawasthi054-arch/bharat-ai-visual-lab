package com.example.engine

import com.example.model.NarrationPhase
import com.example.model.SimId
import com.example.model.SimulationMeta
import com.example.model.SliderSpec
import com.example.model.Subject

object NcertCatalog {
    val allSimulations: List<SimulationMeta> = listOf(
        SimulationMeta(
            id = SimId.PROJECTILE,
            subject = Subject.PHYSICS,
            titleHinglish = "Projectile Motion 3D",
            titleHindi = "प्रक्षेप्य गति 3D",
            subtitleHinglish = "Parabolic trajectory, live velocity & gravity vectors",
            subtitleHindi = "परवलयाकार पथ, वेग और गुरुत्व वेक्टर विश्लेषण",
            ncertClass = "Class 11",
            ncertChapterHinglish = "Physics: Motion in a Plane",
            ncertChapterHindi = "भौतिकी: समतल में गति",
            ncertPageRef = "Sec 4.10 • p.77",
            examTag = "JEE / NEET",
            primaryFormula = "R = u² sin(2θ) / g  |  H = u² sin²θ / 2g",
            sliders = listOf(
                SliderSpec("u", "Launch Speed (u)", "प्रारंभिक वेग (u)", "m/s", 5f, 60f, 0f, 28f),
                SliderSpec("theta", "Angle (θ)", "प्रक्षेपण कोण (θ)", "°", 10f, 85f, 0f, 45f)
            ),
            phases = listOf(
                NarrationPhase(
                    0f, 0.35f,
                    "Launch Phase", "प्रक्षेपण चरण",
                    "Yahan projectile u velocity se theta angle par launch ho raha hai. Horizontal component u cos theta poori flight mein constant rehta hai.",
                    "यहाँ प्रक्षेप्य u वेग से थीटा कोण पर छोड़ा जा रहा है। क्षैतिज वेग घटक u cos थीटा पूरी गति में स्थिर रहता है।"
                ),
                NarrationPhase(
                    0.35f, 0.65f,
                    "Maximum Height (Apex)", "अधिकतम ऊँचाई (शीर्ष)",
                    "Topmost point par vertical velocity v y zero ho jaati hai, lekin gravity g neeche lagti rehti hai.",
                    "उच्चतम बिंदु पर ऊर्ध्वाधर वेग शून्य हो जाता है, परंतु गुरुत्वीय त्वरण नीचे की ओर लगता रहता है।"
                ),
                NarrationPhase(
                    0.65f, 1f,
                    "Descent & Range", "अवरोहण और परास",
                    "Ab vertical velocity downward badh rahi hai aur projectile exact range R par ground se takraata hai. 45 degree par range maximum hoti hai.",
                    "अब ऊर्ध्वाधर वेग नीचे की ओर बढ़ रहा है और प्रक्षेप्य परास R पर पृथ्वी से टकराता है। 45 डिग्री पर परास अधिकतम होती है।"
                )
            ),
            keyNotesHinglish = listOf(
                "Trajectory is always a parabola (neglecting air drag).",
                "Complementary angles (θ and 90°-θ) give identical Range R.",
                "At peak H_max, speed is minimum = u·cosθ."
            ),
            keyNotesHindi = listOf(
                "वायु प्रतिरोध न मानने पर पथ सदैव परवलयाकार होता है।",
                "पूरक कोणों (θ और 90°-θ) के लिए क्षैतिज परास समान होती है।",
                "अधिकतम ऊँचाई पर न्यूनतम चाल u·cosθ होती है।"
            )
        ),
        SimulationMeta(
            id = SimId.INCLINED_PLANE,
            subject = Subject.PHYSICS,
            titleHinglish = "Inclined Plane & Friction",
            titleHindi = "आनत तल और घर्षण",
            subtitleHinglish = "3D wedge FBD, normal force, static vs kinetic slip",
            subtitleHindi = "3D आनत तल, अभिलंब बल, स्थैतिक व गतिज घर्षण",
            ncertClass = "Class 11",
            ncertChapterHinglish = "Physics: Laws of Motion",
            ncertChapterHindi = "भौतिकी: गति के नियम",
            ncertPageRef = "Sec 5.9 • p.102",
            examTag = "JEE / NEET",
            primaryFormula = "a = g(sinθ − μ cosθ)  |  tan(θ_r) = μ",
            sliders = listOf(
                SliderSpec("mass", "Mass (m)", "द्रव्यमान (m)", "kg", 1f, 20f, 0f, 5f),
                SliderSpec("theta", "Incline Angle (θ)", "झुकाव कोण (θ)", "°", 5f, 60f, 0f, 30f),
                SliderSpec("mu", "Friction Coeff (μ)", "घर्षण गुणांक (μ)", "", 0f, 1.0f, 0f, 0.25f)
            ),
            phases = listOf(
                NarrationPhase(
                    0f, 0.45f,
                    "Weight Resolution", "भार का वियोजन",
                    "Block ka weight m g neeche lagta hai, jise do components mein toda jaata hai: m g sin theta ramp ke along aur m g cos theta perpendicular.",
                    "ब्लॉक का भार नीचे लगता है, जिसे दो घटकों में तोड़ा जाता है: तल के अनुदिश mg sin थीटा और लंबवत mg cos थीटा।"
                ),
                NarrationPhase(
                    0.45f, 1f,
                    "Slip vs Equilibrium", "फिसलन बनाम संतुलन",
                    "Agar m g sin theta max friction mu N se bada hai tab block neeche slide karega, warna static friction use rok kar rakhega.",
                    "यदि mg sin थीटा अधिकतम घर्षण μN से बड़ा है तो ब्लॉक फिसलेगा, अन्यथा स्थैतिक घर्षण उसे स्थिर रखेगा।"
                )
            ),
            keyNotesHinglish = listOf(
                "Normal reaction N = mg·cosθ (never mg on an incline).",
                "Angle of repose is θ = tan⁻¹(μ).",
                "Sliding acceleration is independent of block mass."
            ),
            keyNotesHindi = listOf(
                "आनत तल पर अभिलंब बल N = mg·cosθ होता है।",
                "विराम कोण θ = tan⁻¹(μ) होता है।",
                "त्वरण ब्लॉक के द्रव्यमान पर निर्भर नहीं करता।"
            )
        ),
        SimulationMeta(
            id = SimId.ELECTRIC_DIPOLE,
            subject = Subject.PHYSICS,
            titleHinglish = "Electric Dipole Field 3D",
            titleHindi = "विद्युत द्विध्रुव क्षेत्र 3D",
            subtitleHinglish = "Curved 3D field lines, axial vs equatorial strength",
            subtitleHindi = "3D विद्युत क्षेत्र रेखाएँ, अक्षीय व निरक्षीय तुलना",
            ncertClass = "Class 12",
            ncertChapterHinglish = "Physics: Electric Charges & Fields",
            ncertChapterHindi = "भौतिकी: वैद्युत आवेश तथा क्षेत्र",
            ncertPageRef = "Sec 1.11 • p.27",
            examTag = "JEE / NEET",
            primaryFormula = "E_axial = 2kp / r³  |  E_eq = kp / r³",
            sliders = listOf(
                SliderSpec("q", "Charge (q)", "आवेश (q)", "μC", 1f, 10f, 0f, 4f),
                SliderSpec("sep", "Separation (2a)", "दूरी (2a)", "cm", 1f, 10f, 0f, 4f),
                SliderSpec("r", "Point Dist (r)", "प्रेक्षण दूरी (r)", "cm", 10f, 50f, 0f, 20f)
            ),
            phases = listOf(
                NarrationPhase(
                    0f, 0.5f,
                    "Dipole Moment Direction", "द्विध्रुव आघूर्ण दिशा",
                    "Electric field lines positive q charge se nikal kar negative q charge mein jaati hain. Dipole moment vector p ki direction minus q se plus q hoti hai.",
                    "विद्युत क्षेत्र रेखाएँ धन आवेश से निकलकर ऋण आवेश की ओर जाती हैं। द्विध्रुव आघूर्ण p की दिशा ऋण से धन आवेश की ओर होती है।"
                ),
                NarrationPhase(
                    0.5f, 1f,
                    "1/r³ Falloff Law", "1/r³ नियम",
                    "Short dipole ke liye axial point par electric field equatorial point se exact double hoti hai aur distance cube ke inversely proportional ghat ti hai.",
                    "लघु द्विध्रुव के लिए अक्षीय बिंदु पर क्षेत्र निरक्षीय बिंदु से दोगुना होता है और दूरी के घन के व्युत्क्रमानुपाती होता है।"
                )
            ),
            keyNotesHinglish = listOf(
                "Direction of p is always from −q to +q (Physics convention).",
                "E_equatorial is antiparallel to dipole moment p.",
                "Electric potential V on equatorial plane is strictly zero."
            ),
            keyNotesHindi = listOf(
                "द्विध्रुव आघूर्ण p की दिशा −q से +q की ओर होती है।",
                "निरक्षीय क्षेत्र p के विपरीत दिशा में होता है।",
                "निरक्षीय तल पर विद्युत विभव शून्य होता है।"
            )
        ),
        SimulationMeta(
            id = SimId.SN2_MECHANISM,
            subject = Subject.CHEMISTRY,
            titleHinglish = "SN2 Backside Attack",
            titleHindi = "SN2 नाभिकरागी प्रतिस्थापन",
            subtitleHinglish = "Walden inversion, partial bonds & transition state",
            subtitleHindi = "वाल्डेन व्युत्क्रमण, आंशिक बंध और संक्रमण अवस्था",
            ncertClass = "Class 12",
            ncertChapterHinglish = "Chemistry: Haloalkanes & Haloarenes",
            ncertChapterHindi = "रसायन: हैलोऐल्केन तथा हैलोऐरीन",
            ncertPageRef = "Sec 10.7.1 • p.301",
            examTag = "JEE / NEET",
            primaryFormula = "Rate = k[CH₃Cl][OH⁻]  (2nd Order)",
            sliders = listOf(
                SliderSpec("temp", "Temperature (T)", "तापमान (T)", "K", 250f, 380f, 0f, 298f),
                SliderSpec("sub", "[CH₃Cl] Conc", "[CH₃Cl] सांद्रता", "M", 0.1f, 2.0f, 0f, 0.5f),
                SliderSpec("nuc", "[OH⁻] Conc", "[OH⁻] सांद्रता", "M", 0.1f, 2.0f, 0f, 0.5f)
            ),
            phases = listOf(
                NarrationPhase(
                    0f, 0.35f,
                    "180° Backside Approach", "180° पीछे से आक्रमण",
                    "OH minus nucleophile Chlorine ke exact opposite 180 degree backside se attack karta hai taaki steric repulsion kam rahe.",
                    "OH माइनस नाभिकरागी क्लोरीन के ठीक 180 डिग्री विपरीत पीछे से आक्रमण करता है ताकि प्रतिकर्षण न्यूनतम रहे।"
                ),
                NarrationPhase(
                    0.35f, 0.65f,
                    "Pentacoordinate Transition State", "संक्रमण अवस्था (TBP)",
                    "Is single concerted step mein Carbon ke paanch bonds dikhte hain: teen C H bonds ek plane mein, ek forming C O H aur ek breaking C C l partial bond.",
                    "इस एकल पद में कार्बन पाँच बंधों वाली संक्रमण अवस्था बनाता है जिसमें C-OH बंध बनता और C-Cl बंध टूटता है।"
                ),
                NarrationPhase(
                    0.65f, 1f,
                    "Walden Inversion", "वाल्डेन व्युत्क्रमण",
                    "Chloride ion nikal jaata hai aur teeno hydrogen chhaate ki tarah ulte ho jaate hain. Ise complete Walden inversion kehte hain.",
                    "क्लोराइड आयन बाहर निकल जाता है और तीनों हाइड्रोजन छाते की तरह पलट जाते हैं। इसे वाल्डेन व्युत्क्रमण कहते हैं।"
                )
            ),
            keyNotesHinglish = listOf(
                "Reactivity order: CH₃X > 1° > 2° > 3° (steric hindrance).",
                "Favored by polar aprotic solvents (DMSO, Acetone, DMF).",
                "No carbocation intermediate, no rearrangement."
            ),
            keyNotesHindi = listOf(
                "क्रियाशीलता क्रम: CH₃X > 1° > 2° > 3° (त्रिविम बाधा)।",
                "ध्रुवीय अप्रोटिक विलायक (DMSO, एसीटोन) में तीव्र गति।",
                "कोई कार्बधनायन मध्यवर्ती नहीं बनता।"
            )
        ),
        SimulationMeta(
            id = SimId.VSEPR_SHAPES,
            subject = Subject.CHEMISTRY,
            titleHinglish = "VSEPR 3D Molecular Lab",
            titleHindi = "VSEPR 3D आणविक ज्यामिति",
            subtitleHinglish = "Bond pairs, glowing lone-pair lobes & real angles",
            subtitleHindi = "आबंध युग्म, एकाकी युग्म लोब और सटीक कोण",
            ncertClass = "Class 11",
            ncertChapterHinglish = "Chemistry: Chemical Bonding",
            ncertChapterHindi = "रसायन: रासायनिक आबंधन",
            ncertPageRef = "Sec 4.2 • p.112",
            examTag = "JEE / NEET",
            primaryFormula = "Repulsion: lp–lp > lp–bp > bp–bp",
            sliders = listOf(
                SliderSpec("bp", "Bond Pairs (BP)", "आबंध युग्म (BP)", "", 2f, 6f, 1f, 3f),
                SliderSpec("lp", "Lone Pairs (LP)", "एकाकी युग्म (LP)", "", 0f, 2f, 1f, 1f)
            ),
            phases = listOf(
                NarrationPhase(
                    0f, 0.5f,
                    "Steric Number & Hybridization", "स्टेरिक संख्या व संकरण",
                    "Central atom ke around bond pairs aur lone pairs ek doosre ko maximum doori par rakhte hain. Total pairs steric number aur hybridization batate hain.",
                    "केंद्रीय परमाणु के चारों ओर आबंध युग्म और एकाकी युग्म अधिकतम दूरी पर रहते हैं। इनका योग संकरण निर्धारित करता है।"
                ),
                NarrationPhase(
                    0.5f, 1f,
                    "Lone Pair Compression", "एकाकी युग्म संपीड़न",
                    "Glowing amber lone pair lobe zyada jagah leta hai, isliye bond angle ideal angle se kam ho jaata hai, jaise NH3 mein 107 degree aur H2O mein 104.5 degree.",
                    "एकाकी युग्म अधिक स्थान घेरता है जिससे आबंध कोण आदर्श कोण से कम हो जाता है, जैसे NH3 में 107° और H2O में 104.5°।"
                )
            ),
            keyNotesHinglish = listOf(
                "H₂O (2 BP + 2 LP): Bent shape, 104.5° (sp³).",
                "NH₃ (3 BP + 1 LP): Trigonal pyramidal, 107° (sp³).",
                "XeF₄ (4 BP + 2 LP): Square planar, 90° (sp³d²)."
            ),
            keyNotesHindi = listOf(
                "H₂O (2 BP + 2 LP): कोणीय आकार, 104.5° (sp³)।",
                "NH₃ (3 BP + 1 LP): त्रिकोणीय पिरामिडीय, 107° (sp³)।",
                "XeF₄ (4 BP + 2 LP): वर्ग समतलीय, 90° (sp³d²)।"
            )
        ),
        SimulationMeta(
            id = SimId.PRECIPITATE_LAB,
            subject = Subject.CHEMISTRY,
            titleHinglish = "NCERT Precipitate & Gas Lab",
            titleHindi = "NCERT अवक्षेप व गैस प्रयोगशाला",
            subtitleHinglish = "Exact salt analysis ppt colors, H₂ bubbles & limiting reagent",
            subtitleHindi = "सटीक अवक्षेप रंग, H₂ बुलबुले और सीमांत अभिकर्मक",
            ncertClass = "Class 12",
            ncertChapterHinglish = "Chemistry: d/f-Block & Salt Analysis",
            ncertChapterHindi = "रसायन: लवण विश्लेषण व d-ब्लॉक",
            ncertPageRef = "Lab Manual • Group Tests",
            examTag = "NEET / JEE",
            primaryFormula = "Mass = n_limiting × M  |  V_STP = n × 22.4 L",
            sliders = listOf(
                SliderSpec("concA", "Reagent A Conc", "अभिकर्मक A सांद्रता", "M", 0.1f, 2.0f, 0f, 0.5f),
                SliderSpec("concB", "Reagent B Conc", "अभिकर्मक B सांद्रता", "M", 0.1f, 2.0f, 0f, 0.5f)
            ),
            phases = listOf(
                NarrationPhase(
                    0f, 0.4f,
                    "Mixing Aqueous Ions", "जलीय आयनों का मिश्रण",
                    "Do aqueous solutions mix karne par ions beaker mein collide karte hain aur rapid ionic reaction shuru hoti hai.",
                    "दो जलीय विलयन मिलाने पर आयन बीकर में टकराते हैं और तीव्र आयनिक अभिक्रिया शुरू होती है।"
                ),
                NarrationPhase(
                    0.4f, 1f,
                    "NCERT Color Precipitation", "सटीक अवक्षेप निर्माण",
                    "Insoluble product beaker ke bottom par exact NCERT color precipitate ke roop mein settle hota hai. Gas test mein H2 bubbles upar nikalte hain.",
                    "अघुलनशील उत्पाद बीकर की तली में सटीक NCERT रंग के अवक्षेप के रूप में बैठ जाता है। हाइड्रोजन गैस होने पर बुलबुले उठते हैं।"
                )
            ),
            keyNotesHinglish = listOf(
                "AgCl: Curdy white ppt, dissolves in excess NH₄OH.",
                "PbI₂: Golden yellow crystalline spangles (Golden Rain).",
                "Fe(OH)₃: Reddish-brown gelatinous ppt (Group III)."
            ),
            keyNotesHindi = listOf(
                "AgCl: दही जैसा सफेद अवक्षेप, NH₄OH में घुलनशील।",
                "PbI₂: सुनहरा पीला चमकदार अवक्षेप (गोल्डन रेन)।",
                "Fe(OH)₃: लाल-भूरा अवक्षेप (समूह III धनायन परीक्षण)।"
            )
        ),
        SimulationMeta(
            id = SimId.DNA_HELIX,
            subject = Subject.BIOLOGY,
            titleHinglish = "DNA Double Helix 3D",
            titleHindi = "डीएनए द्विकुंडलित संरचना 3D",
            subtitleHinglish = "Antiparallel B-DNA, A=T & G≡C H-bonds, Chargaff rule",
            subtitleHindi = "प्रतिसमांतर B-DNA, A=T व G≡C आबंध, चारगाफ नियम",
            ncertClass = "Class 12",
            ncertChapterHinglish = "Biology: Molecular Basis of Inheritance",
            ncertChapterHindi = "जीवविज्ञान: वंशागति का आणविक आधार",
            ncertPageRef = "Sec 6.1 • p.96",
            examTag = "NEET Special",
            primaryFormula = "L = N × 0.34 nm  |  H = 2(A=T) + 3(G≡C)",
            sliders = listOf(
                SliderSpec("bp", "Base Pairs (N)", "क्षार युग्म (N)", "bp", 8f, 32f, 1f, 16f),
                SliderSpec("gc", "GC Content", "GC प्रतिशत", "%", 20f, 80f, 1f, 50f)
            ),
            phases = listOf(
                NarrationPhase(
                    0f, 0.5f,
                    "Antiparallel Backbone", "प्रतिसमांतर श्रृंखला",
                    "Dono sugar-phosphate ribbons antiparallel chalte hain: ek 5 prime se 3 prime aur doosra 3 prime se 5 prime direction mein.",
                    "दोनों शर्करा-फॉस्फेट श्रृंखलाएँ प्रतिसमांतर होती हैं: एक 5′ से 3′ और दूसरी 3′ से 5′ दिशा में।"
                ),
                NarrationPhase(
                    0.5f, 1f,
                    "Chargaff Base Pairing", "चारगाफ क्षार युग्मन",
                    "Adenine hamesha Thymine se do hydrogen bonds se aur Guanine hamesha Cytosine se teen hydrogen bonds se judta hai. Zyada G C matlab stronger DNA.",
                    "एडेनीन सदैव थाइमीन से दो हाइड्रोजन आबंधों से तथा ग्वानीन साइटोसीन से तीन आबंधों से जुड़ता है।"
                )
            ),
            keyNotesHinglish = listOf(
                "Right-handed B-DNA helix pitch = 3.4 nm (10 bp per turn).",
                "Uniform diameter of DNA helix ≈ 2.0 nm (Purine + Pyrimidine).",
                "Each turn is rotated by 36° between adjacent base pairs."
            ),
            keyNotesHindi = listOf(
                "B-DNA की पिच 3.4 nm होती है (प्रति चक्कर 10 क्षार युग्म)।",
                "हेलिक्स का व्यास लगभग 2.0 nm समान रहता है।",
                "दो क्रमागत क्षार युग्मों के बीच 36° का घूर्णन होता है।"
            )
        ),
        SimulationMeta(
            id = SimId.ENZYME_DOCKING,
            subject = Subject.BIOLOGY,
            titleHinglish = "Enzyme Lock & Key 3D",
            titleHindi = "एंजाइम ताला-चाबी मॉडल 3D",
            subtitleHinglish = "Active site ES complex, Michaelis-Menten & denaturation",
            subtitleHindi = "सक्रिय स्थल ES जटिल, वेग वक्र और ताप विकृतीकरण",
            ncertClass = "Class 11",
            ncertChapterHinglish = "Biology: Biomolecules",
            ncertChapterHindi = "जीवविज्ञान: जैव अणु",
            ncertPageRef = "Sec 9.12 • p.156",
            examTag = "NEET Special",
            primaryFormula = "V₀ = V_max[S] / (Kₘ + [S])",
            sliders = listOf(
                SliderSpec("substrate", "Substrate [S]", "सब्स्ट्रेट सांद्रता [S]", "mM", 1f, 100f, 0f, 30f),
                SliderSpec("temp", "Temperature (T)", "तापमान (T)", "°C", 10f, 65f, 0f, 37f),
                SliderSpec("km", "Kₘ Value", "Kₘ स्थिरांक", "mM", 5f, 40f, 0f, 20f)
            ),
            phases = listOf(
                NarrationPhase(
                    0f, 0.38f,
                    "Substrate Recognition", "सब्स्ट्रेट पहचान",
                    "Substrate molecule enzyme ke 3D active site cleft ki taraf move karta hai aur exact lock-and-key fit banata hai.",
                    "सब्स्ट्रेट अणु एंजाइम के त्रिविम सक्रिय स्थल की ओर बढ़ता है और ताला-चाबी के समान फिट होता है।"
                ),
                NarrationPhase(
                    0.38f, 0.7f,
                    "ES Complex Catalysis", "ES जटिल उत्प्रेरण",
                    "Transition state par activation energy kam hoti hai. Dhyan dein, 50 degree celsius se upar enzyme protein denature hone lagta hai.",
                    "संक्रमण अवस्था पर सक्रियण ऊर्जा घटती है। 50°C से ऊपर एंजाइम प्रोटीन विकृत होने लगता है।"
                ),
                NarrationPhase(
                    0.7f, 1f,
                    "Product Release", "उत्पाद विमोचन",
                    "Products active site se nikal jaate hain aur enzyme bina consume hue agle substrate ke liye ready rehta hai.",
                    "उत्पाद सक्रिय स्थल से मुक्त हो जाते हैं और एंजाइम बिना नष्ट हुए अगली अभिक्रिया के लिए तैयार रहता है।"
                )
            ),
            keyNotesHinglish = listOf(
                "E + S ⇌ ES → EP → E + P (NCERT catalytic cycle).",
                "Kₘ = [S] at which reaction velocity equals V_max / 2.",
                "High temperature breaks H-bonds causing irreversible denaturation."
            ),
            keyNotesHindi = listOf(
                "E + S ⇌ ES → EP → E + P (NCERT उत्प्रेरक चक्र)।",
                "Kₘ वह सांद्रता है जिस पर वेग V_max/2 होता है।",
                "उच्च ताप पर प्रोटीन विकृत होकर निष्क्रिय हो जाता है।"
            )
        ),
        SimulationMeta(
            id = SimId.CARDIAC_CYCLE,
            subject = Subject.BIOLOGY,
            titleHinglish = "Cardiac Cycle & Valves 3D",
            titleHindi = "हृदय चक्र एवं कपाट 3D",
            subtitleHinglish = "4 chambers, AV/semilunar valves, LUB-DUB & live ECG",
            subtitleHindi = "4 कक्ष, कपाट खुलना-बंद होना, लब-डब व ECG",
            ncertClass = "Class 11",
            ncertChapterHinglish = "Biology: Body Fluids & Circulation",
            ncertChapterHindi = "जीवविज्ञान: शरीर द्रव तथा परिसंचरण",
            ncertPageRef = "Sec 18.3.2 • p.284",
            examTag = "NEET Special",
            primaryFormula = "CO = HR × Stroke Volume (70 mL)",
            sliders = listOf(
                SliderSpec("hr", "Heart Rate (HR)", "हृदय दर (HR)", "BPM", 40f, 150f, 0f, 75f)
            ),
            phases = listOf(
                NarrationPhase(
                    0f, 0.18f,
                    "Atrial Systole (P Wave)", "आलिंद प्रकुंचन (P तरंग)",
                    "SA node impulse se dono atria contract hote hain aur extra 30 percent blood ventricles mein push hota hai.",
                    "SA नोड से उत्पन्न आवेग से दोनों आलिंद संकुचित होते हैं और शेष 30 प्रतिशत रक्त निलयों में भरता है।"
                ),
                NarrationPhase(
                    0.18f, 0.52f,
                    "Ventricular Systole (QRS & LUB)", "निलय प्रकुंचन (LUB ध्वनि)",
                    "AV valves band hone se pehli heart sound LUB aati hai. Semilunar valves khulte hain aur blood aorta aur pulmonary artery mein pump hota hai.",
                    "AV कपाट बंद होने पर पहली ध्वनि लब आती है। अर्धचंद्राकार कपाट खुलते हैं और रक्त महाधमनी व फुफ्फुसीय धमनी में जाता है।"
                ),
                NarrationPhase(
                    0.52f, 1f,
                    "Joint Diastole (T Wave & DUB)", "संयुक्त अनुशिथिलन (DUB ध्वनि)",
                    "Semilunar valves band hone se doosri heart sound DUB aati hai. Charo chambers relax ho kar passive filling karte hain.",
                    "अर्धचंद्राकार कपाट बंद होने पर दूसरी ध्वनि डब आती है। चारों कक्ष शिथिल होकर पुनः रक्त से भरते हैं।"
                )
            ),
            keyNotesHinglish = listOf(
                "At 75 BPM: 1 cycle = 0.8s (AS 0.1s, VS 0.3s, JD 0.4s).",
                "LUB (S1) = closure of Tricuspid & Bicuspid (AV) valves.",
                "DUB (S2) = closure of Semilunar valves."
            ),
            keyNotesHindi = listOf(
                "75 BPM पर 1 चक्र = 0.8 सेकंड (AS 0.1s, VS 0.3s, JD 0.4s)।",
                "लब (S1) ध्वनि = त्रिवलन व द्विवलन (AV) कपाट बंद होना।",
                "डब (S2) ध्वनि = अर्धचंद्राकार कपाट बंद होना।"
            )
        )
    ) + MasterBooksCatalog.extraSimulations + PcmbAdvancedCatalog.simulations

    fun coreSimulations(): List<SimulationMeta> = allSimulations.filter { it.category == com.example.model.SimCategory.NCERT_CORE }
    fun masterBookSimulations(): List<SimulationMeta> = allSimulations.filter { it.category == com.example.model.SimCategory.MASTER_BOOKS }
    fun byId(id: SimId): SimulationMeta = allSimulations.first { it.id == id }
    fun defaultParams(id: SimId): Map<String, Float> {
        val meta = byId(id)
        val map = meta.sliders.associate { it.key to it.defaultValue }.toMutableMap()
        if (id == SimId.PRECIPITATE_LAB) map["rxn"] = 0f
        return map
    }
}
