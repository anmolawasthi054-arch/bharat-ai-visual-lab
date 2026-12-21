package com.example.engine

import com.example.model.SimId

data class ThreeModeGuide(
    val gurujiWhyEn: String,
    val gurujiWhyHi: String,
    val roughSheetTrickEn: List<String>,
    val roughSheetTrickHi: List<String>,
    val visualTakeawayEn: String,
    val visualTakeawayHi: String,
    val trapAlertEn: String,
    val trapAlertHi: String,
    val desiAnalogEn: String = "",
    val desiAnalogHi: String = "",
    val audioDescEn: String = "",
    val audioDescHi: String = ""
)

/**
 * Provides deterministic Guruji Teacher Explanations (Mode 2),
 * Exam-Hall Rough-Sheet Tricks (Mode 3), Desi/Bolchal everyday analogies (NEP 2020),
 * Audio-Descriptive summaries (Sugamya Bharat Divyang mode), and Master Summary.
 */
object CinemaDirectorEngine {
    fun guideFor(simId: SimId): ThreeModeGuide {
        val meta = NcertCatalog.byId(simId)
        val base = when (simId) {
            SimId.PROJECTILE -> ThreeModeGuide(
                gurujiWhyEn = "Beta, projectile ko 2 alag 1D motions ki tarah dekho: horizontal speed u·cosθ kabhi nahi badalti kyunki wahan koi acceleration nahi hai, aur vertical motion seedha free-fall gravity g ke under chalta hai!",
                gurujiWhyHi = "बेटा, प्रक्षेप्य गति को दो अलग 1D गतियों की तरह देखो: क्षैतिज वेग u·cosθ कभी नहीं बदलता और ऊर्ध्वाधर गति केवल गुरुत्व g के अधीन चलती है!",
                roughSheetTrickEn = listOf("1. Memory hack: H_max / R = (tan θ) / 4", "2. Complementary check: θ & (90°−θ) → SAME Range R!"),
                roughSheetTrickHi = listOf("1. शॉर्टकट: H_max / R = (tan θ) / 4", "2. पूरक कोण: θ व (90°−θ) पर परास R बराबर!"),
                visualTakeawayEn = "Peak speed is NEVER zero (it equals u·cosθ).",
                visualTakeawayHi = "शीर्ष बिंदु पर चाल शून्य नहीं होती (न्यूनतम = u·cosθ)।",
                trapAlertEn = "Don't forget g = 9.8 vs 10 m/s² mentioned in the JEE question!",
                trapAlertHi = "ध्यान दें: प्रश्न में g = 9.8 या 10 m/s² क्या दिया है!",
                desiAnalogEn = "Think of a cricket six or water spraying from a village tubewell pipe — forward speed stays steady while gravity bends the arc downward!",
                desiAnalogHi = "क्रिकेट में छक्का या ट्यूबवेल की धार जैसा समझो — पानी आगे बराबर चाल से जाता है, और धरती का खिंचाव उसे नीचे झुका देता है!",
                audioDescEn = "A glowing cyan ball launches from the bottom-left along a smooth curved arch, reaches its highest point where the horizontal velocity arrow remains visible, and lands at the range marker on the ground.",
                audioDescHi = "एक चमकती नीली गेंद नीचे बाईं ओर से वक्र पथ पर उड़ती है, शीर्ष पर क्षैतिज वेग तीर बना रहता है, और फिर दूरी चिह्न पर उतरती है।"
            )
            SimId.INCLINED_PLANE -> ThreeModeGuide(
                gurujiWhyEn = "Sabse pehle weight mg ko ramp ke along (mg sinθ) aur perpendicular (mg cosθ) todo. Agar mg sinθ friction limit μmg cosθ se bada hai tabhi block slide karega!",
                gurujiWhyHi = "पहले भार mg को तल के अनुदिश (mg sinθ) व लंबवत (mg cosθ) तोड़ो। यदि mg sinθ > μN है तभी ब्लॉक फिसलेगा!",
                roughSheetTrickEn = listOf("1. Compare tan θ vs μ FIRST (skip mass m!)", "2. If tan θ ≤ μ → a = 0 immediately! Else a = g(sinθ − μcosθ)"),
                roughSheetTrickHi = listOf("1. पहले tan θ व μ की तुलना करें (द्रव्यमान छोड़ें!)", "2. tan θ ≤ μ ⇒ तुरंत a = 0 लिखें!"),
                visualTakeawayEn = "Sliding acceleration is independent of block mass.",
                visualTakeawayHi = "फिसलन त्वरण ब्लॉक के द्रव्यमान पर निर्भर नहीं करता।",
                trapAlertEn = "Never write N = mg on an incline — it is always mg·cosθ!",
                trapAlertHi = "आनत तल पर N = mg कभी न लिखें — यह सदैव mg·cosθ होता है!",
                desiAnalogEn = "Like pushing a grain sack off a tractor trolley ramp — steeper the wooden plank, easier gravity wins against rough wood grip!",
                desiAnalogHi = "ट्रैक्टर ट्रॉली के पटरे से बोरी उतारने जैसा — पटरा जितना खड़ा होगा, गुरुत्व उतनी जल्दी खुरदरे घर्षण को हरा देगा!",
                audioDescEn = "A solid block rests on a tilted ramp with downward weight vector, normal vector perpendicular to the surface, and opposing friction vector along the slope.",
                audioDescHi = "आनत तल पर एक ब्लॉक रखा है जिस पर भार, अभिलंब बल और विपरीत दिशा में घर्षण तीर दिखाए गए हैं।"
            )
            SimId.SN2_MECHANISM -> ThreeModeGuide(
                gurujiWhyEn = "OH⁻ nucleophile ko chlorine ke electronic cloud se repulsion milta hai, isliye woh seedha 180° opposite backside se attack karta hai aur molecule ko chhaate ki tarah ulta (Walden Inversion) kar deta hai!",
                gurujiWhyHi = "OH⁻ को क्लोरीन के इलेक्ट्रॉन बादल से प्रतिकर्षण मिलता है, इसलिए वह ठीक 180° पीछे से आक्रमण कर अणु को छाते की तरह पलट देता है!",
                roughSheetTrickEn = listOf("1. Speed check: Less crowded carbon wins (CH₃ > 1° > 2° > 3°)", "2. 1-Step = No carbocation = Polar Aprotic (DMSO/Acetone)"),
                roughSheetTrickHi = listOf("1. गति क्रम: कम भीड़ वाला कार्बन तेज़ (CH₃ > 1° > 2° > 3°)", "2. एकल पद = कोई कार्बधनायन नहीं = ध्रुवीय अप्रोटिक विलायक"),
                visualTakeawayEn = "100% Walden Inversion via single pentacoordinate TS.",
                visualTakeawayHi = "एकल संक्रमण अवस्था से 100% वाल्डेन व्युत्क्रमण।",
                trapAlertEn = "3° haloalkanes do NOT give SN2 due to steric hindrance!",
                trapAlertHi = "3° हैलोऐल्केन त्रिविम बाधा के कारण SN2 नहीं देते!",
                desiAnalogEn = "Just like a strong monsoon gust flipping an open umbrella inside-out from behind!",
                desiAnalogHi = "तेज़ बारिश की हवा में छाते का पीछे से उलट जाने जैसा!"
            )
            SimId.CALC_SURFACE_3D -> ThreeModeGuide(
                gurujiWhyEn = "Calculus ke 3D graph ko hill-station ki tarah samjho: jahan z ki height sabse zyada ya sabse kam hoti hai, wahan tangent flat ho jaata hai — matlab dono partial slopes zero!",
                gurujiWhyHi = "3D ग्राफ को पहाड़ी की तरह समझो: जहाँ ऊँचाई अधिकतम या न्यूनतम होती है वहाँ स्पर्श तल बिल्कुल समतल हो जाता है (दोनों ढाल शून्य)!",
                roughSheetTrickEn = listOf("1. Avg value of sin²(kx) over half/full period = 1/2", "2. V_rev = π · A² · (interval / 2) in 3 seconds!"),
                roughSheetTrickHi = listOf("1. sin²(kx) का औसत मान सदैव 1/2 होता है", "2. V = π · A² · (अंतराल / 2) सीधे लगाएँ!"),
                visualTakeawayEn = "Critical points sit where ∂f/∂x = ∂f/∂y = 0.",
                visualTakeawayHi = "क्रांतिक बिंदुओं पर ∂f/∂x = ∂f/∂y = 0 होते हैं।",
                trapAlertEn = "Always verify the factor of π and square f(x) in V = π∫y²dx!",
                trapAlertHi = "आयतन सूत्र π∫y²dx में π और y² लगाना न भूलें!",
                desiAnalogEn = "Like standing at the exact peak of a plowed field ridge — under your feet the ground is completely flat!",
                desiAnalogHi = "खेत की मेड़ की बिल्कुल चोटी पर खड़े होने जैसा — वहाँ पैर के नीचे ज़मीन समतल हो जाती है!"
            )
            SimId.CONIC_LOCUS_3D -> ThreeModeGuide(
                gurujiWhyEn = "Har conic section ek hi golden rule se paida hota hai: PF / PM = e. Bas e badalte jao aur Circle se Ellipse, Parabola, Hyperbola khud screen par morph hote dekho!",
                gurujiWhyHi = "हर शांकव एक ही सुनहरे नियम PF/PM = e से बनता है। e बदलते ही वृत्त से अतिपरवलय तक सारे वक्र तुरंत बनते हैं!",
                roughSheetTrickEn = listOf("1. e=0 Circle | e<1 Ellipse | e=1 Parabola | e>1 Hyperbola", "2. Orthogonal hyperbola always has e = √2!"),
                roughSheetTrickHi = listOf("1. e=0 वृत्त | <1 दीर्घवृत्त | =1 परवलय | >1 अतिपरवलय", "2. आयताकार अतिपरवलय हेतु e = √2 याद रखें!"),
                visualTakeawayEn = "One ratio e unifies all 4 conic curves.",
                visualTakeawayHi = "एक ही अनुपात e चारों शांकव वक्रों को जोड़ता है।",
                trapAlertEn = "Never confuse parabola focus distance a with ellipse focus ae!",
                trapAlertHi = "परवलय की नाभि a और दीर्घवृत्त की नाभि ae में भ्रमित न हों!",
                desiAnalogEn = "Like shining a village torch straight down (circle), tilting it slightly (ellipse), or skimming it sideways along a wall (hyperbola)!",
                desiAnalogHi = "टॉर्च को सीधा ज़मीन पर (वृत्त), थोड़ा तिरछा (दीर्घवृत्त) या दीवार के समानांतर (अतिपरवलय) चमकाने जैसा!"
            )
            SimId.COMPLEX_ARGAND_3D -> ThreeModeGuide(
                gurujiWhyEn = "Complex number multiplication sirf algebra nahi hai — yeh 2D rotation hai! Jab aap z ko i se multiply karte ho, woh seedha +90° ghoom jaata hai.",
                gurujiWhyHi = "सम्मिश्र गुणा केवल बीजगणित नहीं, बल्कि 2D घूर्णन है! i से गुणा करते ही सदिश +90° वामावर्त घूम जाता है।",
                roughSheetTrickEn = listOf("1. Multiply modulus r₁·r₂, ADD angles θ₁+θ₂", "2. Sum of all n-th roots of unity = 0 instantly!"),
                roughSheetTrickHi = listOf("1. मापांक गुणा करें, कोणांक सीधे जोड़ें (nθ)", "2. इकाई के सभी n मूलों का योग तुरंत 0 लिखें!"),
                visualTakeawayEn = "De Moivre transforms powers into clean spirals.",
                visualTakeawayHi = "डि-मॉइवर नियम घातों को सरल सर्पिल घूर्णन बनाता है।",
                trapAlertEn = "Always place principal argument Arg(z) strictly in (−π, π]!",
                trapAlertHi = "मुख्य कोणांक Arg(z) सदैव (−π, π] के बीच रखें!",
                desiAnalogEn = "Like turning a clock hand forward by the same angle every tick!",
                desiAnalogHi = "घड़ी की सुई को हर कदम पर बराबर कोण से आगे घुमाने जैसा!"
            )
            SimId.ROLLING_SLIPPING_3D -> ThreeModeGuide(
                gurujiWhyEn = "Contact point ko microscope se dekho! Agar v > ωR, toh bottom point aage fisal raha hai — isliye friction peeche lag kar v ko ghatata hai aur ω ko badhata hai jab tak v = ωR na ho jaaye.",
                gurujiWhyHi = "संपर्क बिंदु को देखो: यदि v > ωR है तो तल आगे फिसल रहा है, इसलिए घर्षण पीछे लगकर v घटाता व ω बढ़ाता है।",
                roughSheetTrickEn = listOf("1. Angular momentum about contact point is CONSERVED!", "2. v_pure = (v₀ + k·ω₀R) / (1 + k) — Disc k=1/2, Sphere k=2/5"),
                roughSheetTrickHi = listOf("1. संपर्क बिंदु के परितः कोणीय संवेग संरक्षित रखें!", "2. v_pure = (v₀ + k·ω₀R)/(1+k) तुरंत लगाएँ!"),
                visualTakeawayEn = "Friction vanishes the moment v equals ωR.",
                visualTakeawayHi = "v = ωR होते ही घर्षण शून्य हो जाता है।",
                trapAlertEn = "Don't assume friction is always backward — if ω₀R > v₀ it points FORWARD!",
                trapAlertHi = "घर्षण हमेशा पीछे नहीं होता — यदि ω₀R > v₀ तो आगे लगता है!",
                desiAnalogEn = "Like a spinning bicycle tire touching dusty ground — it kicks dust backward until it rolls cleanly without skidding!",
                desiAnalogHi = "तेज़ घूमते साइकिल के पहिये के धूल भरी सड़क छूने जैसा — थोड़ी फिसलन के बाद वह साफ़ लुढ़कने लगता है!"
            )
            SimId.NEWMAN_CONFORMERS_3D -> ThreeModeGuide(
                gurujiWhyEn = "Front C–H aur back C–H bonds ke electron clouds ek doosre ko repel karte hain. 60°/180° staggered positions mein doori max aur energy min hoti hai!",
                gurujiWhyHi = "आगे व पीछे वाले बंधों के इलेक्ट्रॉन बादल प्रतिकर्षित होते हैं। 60°/180° पर दूरी अधिकतम व ऊर्जा न्यूनतम होती है।",
                roughSheetTrickEn = listOf("1. Angle % 120 == 0° → Eclipsed (MAX strain)", "2. Stability: Anti (180°) > Gauche (60°) > Eclipsed (0°)"),
                roughSheetTrickHi = listOf("1. 0°, 120°, 240° → एक्लिप्सड (अधिकतम तनाव)", "2. स्थायित्व: एंटाई (180°) > गॉश (60°) > एक्लिप्सड"),
                visualTakeawayEn = "180° Anti conformer minimizes both steric & torsional strain.",
                visualTakeawayHi = "180° एंटाई संरूपण न्यूनतम तनाव देता है।",
                trapAlertEn = "Exception: Ethylene glycol prefers Gauche due to intramolecular H-bonding!",
                trapAlertHi = "अपवाद: एथिलीन ग्लाइकॉल H-आबंध के कारण गॉश में स्थायी है!",
                desiAnalogEn = "Like two people sitting on a crowded bus bench — sitting diagonally gives maximum elbow room!",
                desiAnalogHi = "भीड़ भरी बस की सीट पर तिरछे बैठने जैसा — कोहनी के लिए सबसे ज़्यादा जगह मिलती है!"
            )
            else -> ThreeModeGuide(
                gurujiWhyEn = "Dhyan se 3D movie ke teeno scenes dekho! Pehle setup (variables aur forces/bonds) samjho, phir live slider badal kar dekho ki ${meta.primaryFormula} kaise behave karta hai.",
                gurujiWhyHi = "ध्यान से 3D मूवी के तीनों दृश्य देखो! पहले बल/आबंध समझो, फिर स्लाइडर बदलकर ${meta.primaryFormula} का वास्तविक प्रभाव महसूस करो।",
                roughSheetTrickEn = listOf("1. Write exact formula: ${meta.primaryFormula}", "2. Check limiting values & SI units before marking option!"),
                roughSheetTrickHi = listOf("1. मुख्य सूत्र लिखें: ${meta.primaryFormula}", "2. विकल्प चुनने से पहले SI मात्रक व सीमा की जाँच करें!"),
                visualTakeawayEn = "NCERT Grounded (${meta.ncertClass} • ${meta.ncertPageRef}).",
                visualTakeawayHi = "NCERT आधारित (${meta.ncertClass} • ${meta.ncertPageRef})।",
                trapAlertEn = "Always verify sign conventions and limiting regimes first!",
                trapAlertHi = "सबसे पहले चिह्न परिपाटी और सीमा स्थितियों की जाँच करें!",
                desiAnalogEn = "Connect this concept to daily life: watch how changing one slider behaves like tuning a handpump, bicycle brake, or kitchen stove flame!",
                desiAnalogHi = "इसे रोज़मर्रा के जीवन से जोड़ें: एक स्लाइडर बदलकर देखें जैसे हैंडपंप, साइकिल ब्रेक या रसोई की आँच बदलना!"
            )
        }
        return base.copy(
            desiAnalogEn = base.desiAnalogEn.ifBlank { "Observe cause & effect directly using everyday machines, sports, and kitchen examples!" },
            desiAnalogHi = base.desiAnalogHi.ifBlank { "कारण और प्रभाव को खेल, खेती व रसोई के आसान उदाहरणों से जोड़कर देखें!" },
            audioDescEn = base.audioDescEn.ifBlank { "Interactive visual simulation for ${meta.titleHinglish}. Key relation: ${meta.primaryFormula}. ${base.visualTakeawayEn}" },
            audioDescHi = base.audioDescHi.ifBlank { "${meta.titleHindi} का इंटरैक्टिव दृश्य। मुख्य सूत्र: ${meta.primaryFormula}। ${base.visualTakeawayHi}" }
        )
    }
}
