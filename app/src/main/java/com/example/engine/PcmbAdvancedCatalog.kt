package com.example.engine

import com.example.model.NarrationPhase
import com.example.model.SimCategory
import com.example.model.SimId
import com.example.model.SimulationMeta
import com.example.model.SliderSpec
import com.example.model.Subject

object PcmbAdvancedCatalog {
    val simulations: List<SimulationMeta> = listOf(
        SimulationMeta(
            id = SimId.CALC_SURFACE_3D,
            subject = Subject.MATHEMATICS,
            category = SimCategory.NCERT_CORE,
            bookTag = "JEE Adv / ISI",
            titleHinglish = "3D Surface & Volume of Revolution",
            titleHindi = "3D पृष्ठ एवं परिक्रमण आयतन (Calculus)",
            subtitleHinglish = "Live saddle/wave z=f(x,y), tangent slope & π∫y²dx",
            subtitleHindi = "3D सतह, स्पर्शरेखा ढाल व परिक्रमण आयतन (π∫y²dx)",
            ncertClass = "Class 12",
            ncertChapterHinglish = "Maths: Application of Integrals & 3D",
            ncertChapterHindi = "गणित: समाकलनों के अनुप्रयोग व 3D",
            ncertPageRef = "JEE Adv / CMI",
            examTag = "JEE Adv / ISI",
            primaryFormula = "V = π ∫[a,b] (f(x))² dx  |  ∇f = (∂f/∂x, ∂f/∂y)",
            sliders = listOf(
                SliderSpec("amp", "Wave Amplitude (A)", "आयाम (A)", "", 0.4f, 2.0f, 0f, 1.1f),
                SliderSpec("freq", "Frequency (k)", "आवृत्ति (k)", "", 0.6f, 2.2f, 0f, 1.2f)
            ),
            phases = listOf(
                NarrationPhase(
                    0f, 0.34f,
                    "Scene 1: 3D Coordinate Setup", "दृश्य 1: 3D अक्ष व पृष्ठ निर्माण",
                    "Dekho, x aur y plane ke upar z equals A sin kx cos ky ka 3D surface ban raha hai. Har point ek exact calculus height show karta hai.",
                    "देखो, x-y तल के ऊपर z = A sin(kx)cos(ky) का 3D पृष्ठ बन रहा है। प्रत्येक बिंदु सटीक ऊँचाई दर्शाता है।"
                ),
                NarrationPhase(
                    0.34f, 0.68f,
                    "Scene 2: Tangent Slope & Discs", "दृश्य 2: स्पर्शरेखा व आयतन डिस्क",
                    "Camera critical crest par zoom karta hai jahan partial derivatives zero hote hain — yahi local maxima aur minima ka secret hai.",
                    "कैमरा शीर्ष बिंदु पर ज़ूम करता है जहाँ आंशिक अवकलज शून्य होते हैं — यही उच्चिष्ठ और निम्निष्ठ का नियम है।"
                ),
                NarrationPhase(
                    0.68f, 1f,
                    "Scene 3: Climax Volume Value", "दृश्य 3: अंतिम आयतन परिणाम",
                    "Ab cross-sectional area integrate karke exact numerical volume aur tangent slope mil jaata hai — bina ratte ke!",
                    "अब अनुप्रस्थ काट का समाकलन करके सटीक आयतन व स्पर्श ढाल तुरंत प्राप्त होता है।"
                )
            ),
            keyNotesHinglish = listOf(
                "At local extremum: ∂f/∂x = 0 and ∂f/∂y = 0 simultaneously.",
                "Volume of revolution about x-axis = π ∫ y² dx."
            ),
            keyNotesHindi = listOf(
                "उच्चिष्ठ/निम्निष्ठ पर ∂f/∂x = 0 तथा ∂f/∂y = 0 होते हैं।",
                "x-अक्ष के परितः परिक्रमण आयतन = π ∫ y² dx।"
            )
        ),
        SimulationMeta(
            id = SimId.VECTOR_PLANES_3D,
            subject = Subject.MATHEMATICS,
            category = SimCategory.NCERT_CORE,
            bookTag = "JEE Adv / Olympiad",
            titleHinglish = "3D Vectors & Planes Intersection",
            titleHindi = "3D सदिश एवं समतल प्रतिच्छेदन",
            subtitleHinglish = "Normal vectors n₁, n₂, cross-product line n₁×n₂ & angle θ",
            subtitleHindi = "अभिलंब सदिश n₁, n₂, प्रतिच्छेदन रेखा व कोण θ",
            ncertClass = "Class 12",
            ncertChapterHinglish = "Maths: Three Dimensional Geometry",
            ncertChapterHindi = "गणित: त्रिविमीय ज्यामिति (3D)",
            ncertPageRef = "Sec 11.6 • p.485",
            examTag = "JEE Adv",
            primaryFormula = "cos θ = |n₁·n₂| / (|n₁||n₂|)  |  d = n₁ × n₂",
            sliders = listOf(
                SliderSpec("angle", "Dihedral Angle (θ)", "समतलों का कोण (θ)", "°", 15f, 90f, 0f, 55f)
            ),
            phases = listOf(
                NarrationPhase(
                    0f, 0.35f,
                    "Scene 1: Two Intersecting Planes", "दृश्य 1: दो प्रतिच्छेदी समतल",
                    "Do 3D planes ek common straight line par milte hain. Har plane ka normal vector n uske exact perpendicular hota hai.",
                    "दो 3D समतल एक उभयनिष्ठ सरल रेखा पर काटते हैं। प्रत्येक समतल का अभिलंब सदिश n उसके लंबवत होता है।"
                ),
                NarrationPhase(
                    0.35f, 0.7f,
                    "Scene 2: Cross-Product Line", "दृश्य 2: सदिश गुणनफल रेखा",
                    "Line of intersection ki direction hamesha n1 cross n2 hoti hai, jo dono normals ke perpendicular rehti hai.",
                    "प्रतिच्छेदन रेखा की दिशा सदैव n₁ × n₂ होती है जो दोनों अभिलंबों के लंबवत होती है।"
                ),
                NarrationPhase(
                    0.7f, 1f,
                    "Scene 3: Angle Verification", "दृश्य 3: कोण सत्यापन",
                    "Isliye dono planes ke beech ka angle seedha unke normals ke dot product formula cos theta se exact nikal jaata hai.",
                    "इसलिए दोनों समतलों के बीच का कोण उनके अभिलंबों के अदिश गुणनफल से सटीक मिलता है।"
                )
            ),
            keyNotesHinglish = listOf(
                "Planes are perpendicular when n₁ · n₂ = 0.",
                "Coplanar lines satisfy (a₂ − a₁) · (b₁ × b₂) = 0."
            ),
            keyNotesHindi = listOf(
                "समतल लंबवत होते हैं यदि n₁ · n₂ = 0।",
                "समतलीय रेखाओं हेतु अदिश त्रि-गुणन शून्य होता है।"
            )
        ),
        SimulationMeta(
            id = SimId.CONIC_LOCUS_3D,
            subject = Subject.MATHEMATICS,
            category = SimCategory.NCERT_CORE,
            bookTag = "JEE Adv / ISI",
            titleHinglish = "Conic Sections Live Locus",
            titleHindi = "शांकव परिच्छेद लाइव पथ (Conics)",
            subtitleHinglish = "Eccentricity e morphs Circle → Ellipse → Parabola → Hyperbola",
            subtitleHindi = "उत्केंद्रता e से वृत्त → दीर्घवृत्त → परवलय → अतिपरवलय",
            ncertClass = "Class 11",
            ncertChapterHinglish = "Maths: Conic Sections",
            ncertChapterHindi = "गणित: शांकव परिच्छेद (Conics)",
            ncertPageRef = "Ch 11 • p.237",
            examTag = "JEE Adv / ISI",
            primaryFormula = "PF / PM = e  |  r = l / (1 + e cos θ)",
            sliders = listOf(
                SliderSpec("ecc", "Eccentricity (e)", "उत्केंद्रता (e)", "", 0.0f, 1.8f, 0f, 0.7f)
            ),
            phases = listOf(
                NarrationPhase(
                    0f, 0.35f,
                    "Scene 1: Focus & Directrix", "दृश्य 1: नाभि व नियता",
                    "Ek fixed point Focus F aur fixed line Directrix ko set karo. Point P is tarah ghoomta hai ki PF upon PM constant ratio e rahe.",
                    "एक स्थिर बिंदु नाभि F और नियता रेखा निर्धारित करें। बिंदु P का पथ PF/PM = e के नियम से बनता है।"
                ),
                NarrationPhase(
                    0.35f, 0.7f,
                    "Scene 2: e-Morphing Magic", "दृश्य 2: e का जादुई रूपांतरण",
                    "e equals 0 par Circle, 0 se 1 par Ellipse, exact 1 par Parabola, aur 1 se bada hone par Hyperbola real-time mein trace hota hai.",
                    "e = 0 पर वृत्त, e < 1 पर दीर्घवृत्त, e = 1 पर परवलय और e > 1 पर अतिपरवलय बनता है।"
                ),
                NarrationPhase(
                    0.7f, 1f,
                    "Scene 3: Conic Classification", "दृश्य 3: शांकव निष्कर्ष",
                    "Exam mein bas eccentricity e dekho aur seconds mein curve, latus rectum aur asymptotes identify karo.",
                    "परीक्षा में केवल उत्केंद्रता e देखकर सेकंडों में वक्र और नाभिलंब ज्ञात करें।"
                )
            ),
            keyNotesHinglish = listOf(
                "e = 0: Circle | 0 < e < 1: Ellipse | e = 1: Parabola | e > 1: Hyperbola.",
                "For rectangular hyperbola, e = √2."
            ),
            keyNotesHindi = listOf(
                "e = 0: वृत्त | 0 < e < 1: दीर्घवृत्त | e = 1: परवलय | e > 1: अतिपरवलय।",
                "आयताकार अतिपरवलय की उत्केंद्रता e = √2 होती है।"
            )
        ),
        SimulationMeta(
            id = SimId.COMPLEX_ARGAND_3D,
            subject = Subject.MATHEMATICS,
            category = SimCategory.NCERT_CORE,
            bookTag = "Olympiad / ISI",
            titleHinglish = "Complex Numbers Argand Rotation",
            titleHindi = "सम्मिश्र संख्या घूर्णन (Argand Plane)",
            subtitleHinglish = "De Moivre zⁿ spiral, modulus |z| & rotation theorem",
            subtitleHindi = "डि-मॉइवर zⁿ सर्पिल, मापांक |z| व घूर्णन प्रमेय",
            ncertClass = "Class 11",
            ncertChapterHinglish = "Maths: Complex Numbers (Rotation)",
            ncertChapterHindi = "गणित: सम्मिश्र संख्याएँ (Argand)",
            ncertPageRef = "JEE Adv / Olympiad",
            examTag = "Olympiad / JEE",
            primaryFormula = "zⁿ = rⁿ (cos nθ + i sin nθ) = rⁿ e^(inθ)",
            sliders = listOf(
                SliderSpec("r", "Modulus (r)", "मापांक (r)", "", 0.6f, 1.35f, 0f, 1.05f),
                SliderSpec("theta", "Arg (θ)", "कोणांक (θ)", "°", 10f, 120f, 0f, 45f),
                SliderSpec("n", "Power (n)", "घात (n)", "", 1f, 8f, 1f, 5f)
            ),
            phases = listOf(
                NarrationPhase(
                    0f, 0.35f,
                    "Scene 1: Vector z in Argand", "दृश्य 1: आर्गंड तल में सदिश z",
                    "Complex number z ko real aur imaginary axes par ek rotating vector ki tarah dekho jiski length r aur angle theta hai.",
                    "सम्मिश्र संख्या z को वास्तविक और काल्पनिक अक्षों पर लंबाई r व कोण θ वाले सदिश की तरह देखें।"
                ),
                NarrationPhase(
                    0.35f, 0.7f,
                    "Scene 2: De Moivre Spiral", "दृश्य 2: डि-मॉइवर सर्पिल",
                    "Jab hum power n badhate hain, har step par vector theta angle se anti-clockwise ghoomta hai aur length r multiply hoti hai.",
                    "घात n बढ़ाने पर प्रत्येक चरण में सदिश θ कोण से घूमता है और लंबाई r गुना हो जाती है।"
                ),
                NarrationPhase(
                    0.7f, 1f,
                    "Scene 3: Roots of Unity Link", "दृश्य 3: इकाई के मूल",
                    "r equals 1 par saare powers unit circle par exact symmetric polygon banate hain — JEE Adv ka favourite visualization!",
                    "r = 1 पर सभी घात इकाई वृत्त पर सममित बहुभुज बनाते हैं — यही Olympiad का मुख्य रहस्य है!"
                )
            ),
            keyNotesHinglish = listOf(
                "Multiplying by i rotates a complex vector +90° anticlockwise.",
                "n-th roots of unity always sum to zero (Σ z_k = 0)."
            ),
            keyNotesHindi = listOf(
                "i से गुणा करने पर सदिश +90° वामावर्त घूमता है।",
                "इकाई के n मूलों का योग सदैव शून्य होता है।"
            )
        ),
        SimulationMeta(
            id = SimId.ROLLING_SLIPPING_3D,
            subject = Subject.PHYSICS,
            category = SimCategory.MASTER_BOOKS,
            bookTag = "Irodov / Pathfinder",
            titleHinglish = "Rolling + Slipping Transition",
            titleHindi = "लोटनिक व फिसलन गति (Pure Rolling)",
            subtitleHinglish = "Forward/backward slip friction flip until v = ωR",
            subtitleHindi = "घर्षण दिशा परिवर्तन जब तक v = ωR न हो जाए",
            ncertClass = "Class 11",
            ncertChapterHinglish = "Physics: Rotational Motion (Adv)",
            ncertChapterHindi = "भौतिकी: घूर्णन गति (JEE Adv)",
            ncertPageRef = "Irodov / HCV",
            examTag = "JEE Adv / Irodov",
            primaryFormula = "v_pure = (v₀ + k·ω₀R) / (1 + k)  |  I = k·mR²",
            sliders = listOf(
                SliderSpec("v0", "Initial v₀", "प्रारंभिक वेग v₀", "m/s", 2f, 20f, 0f, 12f),
                SliderSpec("w0R", "Initial ω₀R", "प्रारंभिक ω₀R", "m/s", 0f, 20f, 0f, 4f),
                SliderSpec("mu", "Friction μ", "घर्षण μ", "", 0.1f, 0.8f, 0f, 0.3f)
            ),
            phases = listOf(
                NarrationPhase(
                    0f, 0.35f,
                    "Scene 1: Contact Point Slip", "दृश्य 1: संपर्क बिंदु फिसलन",
                    "Ground ke contact point par velocity v minus omega R check karo. Agar zero nahi hai, toh sliding ho rahi hai.",
                    "संपर्क बिंदु पर वेग v − ωR जाँचें। यदि यह शून्य नहीं है तो वस्तु फिसल रही है।"
                ),
                NarrationPhase(
                    0.35f, 0.7f,
                    "Scene 2: Friction Torque & Slow", "दृश्य 2: घर्षण बल आघूर्ण",
                    "Forward slip hone par friction peeche lag kar v ko ghatata hai aur torque dekar omega ko badhata hai.",
                    "आगे फिसलने पर घर्षण पीछे लगकर v घटाता है और बल-आघूर्ण से ω बढ़ाता है।"
                ),
                NarrationPhase(
                    0.7f, 1f,
                    "Scene 3: Pure Rolling Achieved", "दृश्य 3: शुद्ध लोटनिक गति",
                    "Transition time t ke baad v exact omega R ke barabar ho jaata hai aur friction zero ho kar pure rolling shuru hoti hai.",
                    "संक्रमण समय t के बाद v = ωR हो जाता है और शुद्ध लोटनिक गति प्रारंभ होती है।"
                )
            ),
            keyNotesHinglish = listOf(
                "For solid sphere k = 2/5, solid cylinder k = 1/2, ring k = 1.",
                "Angular momentum about contact point stays conserved!"
            ),
            keyNotesHindi = listOf(
                "ठोस गोले हेतु k = 2/5, बेलन k = 1/2 और वलय k = 1।",
                "संपर्क बिंदु के परितः कोणीय संवेग संरक्षित रहता है!"
            )
        ),
        SimulationMeta(
            id = SimId.NEWMAN_CONFORMERS_3D,
            subject = Subject.CHEMISTRY,
            category = SimCategory.MASTER_BOOKS,
            bookTag = "MS Chouhan / Adv",
            titleHinglish = "Newman & Sawhorse Conformers",
            titleHindi = "न्यूमैन एवं सॉहॉर्स संरूपण 3D",
            subtitleHinglish = "360° dihedral torsion, Staggered/Gauche/Anti & energy curve",
            subtitleHindi = "360° द्विफलक कोण, स्टैगर्ड/गॉश/एक्लिप्सड ऊर्जा वक्र",
            ncertClass = "Class 11",
            ncertChapterHinglish = "Chemistry: Hydrocarbons (Conformers)",
            ncertChapterHindi = "रसायन: हाइड्रोकार्बन (संरूपण)",
            ncertPageRef = "MS Chouhan Pattern",
            examTag = "JEE Adv / NEET",
            primaryFormula = "ΔE_eclipsed ≈ 12.5 kJ/mol (Ethane) | Anti < Gauche < Eclipsed",
            sliders = listOf(
                SliderSpec("dihedral", "Dihedral Angle (θ)", "द्विफलक कोण (θ)", "°", 0f, 360f, 0f, 60f)
            ),
            phases = listOf(
                NarrationPhase(
                    0f, 0.35f,
                    "Scene 1: C–C Bond Axis View", "दृश्य 1: C–C अक्ष दृश्य",
                    "Front carbon ko dot aur back carbon ko circle maan kar exact C-C single bond ke along dekho.",
                    "आगे वाले कार्बन को बिंदु और पीछे वाले को वृत्त मानकर C–C बंध के अनुदिश देखें।"
                ),
                NarrationPhase(
                    0.35f, 0.7f,
                    "Scene 2: Torsional Repulsion", "दृश्य 2: ऐंठन प्रतिकर्षण",
                    "0, 120 aur 240 degree par bonds ek doosre ke peeche eclipsing mein aate hain jisse torsional strain peak ho jaata hai.",
                    "0°, 120° व 240° पर बंध एक-दूसरे के ठीक पीछे आते हैं जिससे ऐंठन तनाव अधिकतम होता है।"
                ),
                NarrationPhase(
                    0.7f, 1f,
                    "Scene 3: Stability Minimum", "दृश्य 3: स्थायी संरूपण",
                    "60, 180 aur 300 degree Staggered / Anti positions sabse zyada stable energy minima banate hain.",
                    "60°, 180° व 300° पर स्टैगर्ड/एंटाई अवस्था सर्वाधिक स्थायी होती है।"
                )
            ),
            keyNotesHinglish = listOf(
                "Anti (180°) has minimum steric and torsional strain.",
                "Ethylene glycol prefers Gauche due to intramolecular H-bonding."
            ),
            keyNotesHindi = listOf(
                "एंटाई (180°) में न्यूनतम त्रिविम व ऐंठन तनाव होता है।",
                "एथिलीन ग्लाइकॉल अंतःआण्विक H-आबंध से गॉश में स्थायी है।"
            )
        )
    )
}
