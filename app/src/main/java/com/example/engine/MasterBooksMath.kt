package com.example.engine

import com.example.model.ComputedResult
import com.example.model.DerivationStep
import com.example.model.SimId
import com.example.model.SimMetric
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.sqrt

object MasterBooksMath {
    fun compute(simId: SimId, p: Map<String, Float>, g: Double): ComputedResult? = when (simId) {
        SimId.PULLEY_SYSTEM -> computePulley(p, g)
        SimId.MONKEY_ROPE -> computeMonkeyRope(p, g)
        SimId.ROTATING_DISC -> computeRotatingDisc(p, g)
        SimId.RAY_OPTICS_3D -> computeRayOptics(p)
        SimId.CHIRAL_RS -> computeChiralRs(p)
        SimId.CRYSTAL_FIELD -> computeCrystalField(p)
        SimId.SLIDING_FILAMENT -> computeSlidingFilament(p)
        SimId.LAC_OPERON -> computeLacOperon(p)
        SimId.NEPHRON_COUNTER -> computeNephron(p)
        else -> null
    }

    private fun computePulley(p: Map<String, Float>, g: Double): ComputedResult {
        val m1 = (p["m1"] ?: 4f).toDouble()
        val m2 = (p["m2"] ?: 8f).toDouble()
        val a = ((m2 - m1) * g) / (m1 + m2)
        val tension = (2.0 * m1 * m2 * g) / (m1 + m2)
        val dir = if (abs(a) < 0.01) "Balanced (संतुलन)" else if (a > 0) "m₂ Down ↓" else "m₁ Down ↓"
        return ComputedResult(
            headlineLabelHinglish = "Acceleration (a)",
            headlineLabelHindi = "त्वरण (Acceleration, a)",
            headlineValue = "${SciMathEngine.fmt(abs(a))} m/s²",
            statusHinglish = dir,
            statusHindi = dir,
            metrics = listOf(
                SimMetric("Tension (T)", "तनाव बल (Tension, T)", SciMathEngine.fmt(tension), "N"),
                SimMetric("Net Pull Force", "नेट बल (Net Force)", SciMathEngine.fmt(abs(m2 - m1) * g), "N"),
                SimMetric("Total Mass", "कुल द्रव्यमान", SciMathEngine.fmt(m1 + m2, 1), "kg"),
                SimMetric("m₂ / m₁ Ratio", "द्रव्यमान अनुपात", SciMathEngine.fmt(m2 / m1, 2), "")
            ),
            derivation = listOf(
                DerivationStep("a = (m₂ − m₁)g / (m₁ + m₂)", "(${SciMathEngine.fmt(m2, 1)} − ${SciMathEngine.fmt(m1, 1)}) × $g / ${SciMathEngine.fmt(m1 + m2, 1)} = ${SciMathEngine.fmt(a)} m/s²"),
                DerivationStep("T = 2m₁m₂g / (m₁ + m₂)", "2 × ${SciMathEngine.fmt(m1, 1)} × ${SciMathEngine.fmt(m2, 1)} × $g / ${SciMathEngine.fmt(m1 + m2, 1)} = ${SciMathEngine.fmt(tension)} N"),
                DerivationStep("Check: m₁(g + a)", "T = ${SciMathEngine.fmt(m1 * (g + a))} N (Verified ✓)")
            )
        )
    }

    private fun computeMonkeyRope(p: Map<String, Float>, g: Double): ComputedResult {
        val m = (p["mass"] ?: 40f).toDouble()
        val a = (p["acc"] ?: 4f).toDouble() // +ve up, -ve down
        val tBreak = (p["tbreak"] ?: 600f).toDouble()
        val tension = (m * (g + a)).coerceAtLeast(0.0)
        val broken = tension > tBreak
        val aMaxSafe = ((tBreak / m) - g).coerceAtLeast(0.0)
        return ComputedResult(
            headlineLabelHinglish = "Rope Tension (T)",
            headlineLabelHindi = "रस्सी तनाव (Tension, T)",
            headlineValue = "${SciMathEngine.fmt(tension, 1)} N",
            statusHinglish = if (broken) "ROPE SNAPS! (T > T_max)" else "SAFE (T ≤ ${tBreak.toInt()} N)",
            statusHindi = if (broken) "रस्सी टूट गई! (T > T_max)" else "सुरक्षित (T ≤ ${tBreak.toInt()} N)",
            metrics = listOf(
                SimMetric("Max Safe a_up", "अधिकतम सुरक्षित त्वरण", SciMathEngine.fmt(aMaxSafe, 2), "m/s²"),
                SimMetric("Weight (mg)", "भार (Weight, mg)", SciMathEngine.fmt(m * g, 1), "N"),
                SimMetric("Breaking Limit", "टूटने की सीमा", SciMathEngine.fmt(tBreak, 0), "N"),
                SimMetric("State", "अवस्था", if (a > 0.1) "Climbing ↑" else if (a < -0.1) "Sliding ↓" else "Hanging", "")
            ),
            derivation = listOf(
                DerivationStep("FBD on Monkey", "T − mg = ma  ⇒  T = m(g + a)"),
                DerivationStep("Substitute Values", "T = ${m.toInt()} × ($g + ${SciMathEngine.fmt(a, 1)}) = ${SciMathEngine.fmt(tension, 1)} N"),
                DerivationStep("Safe Upper Limit", "a_max = (T_break / m) − g = ${SciMathEngine.fmt(aMaxSafe, 2)} m/s²")
            )
        )
    }

    private fun computeRotatingDisc(p: Map<String, Float>, g: Double): ComputedResult {
        val omega = (p["omega"] ?: 3f).toDouble() // rad/s
        val r = (p["r"] ?: 0.5f).toDouble() // m
        val mu = (p["mu"] ?: 0.4f).toDouble()
        val aCent = omega * omega * r
        val fMaxG = mu * g
        val rCrit = fMaxG / (omega * omega).coerceAtLeast(0.01)
        val omegaMax = sqrt(fMaxG / r.coerceAtLeast(0.05))
        val slipping = aCent > fMaxG
        return ComputedResult(
            headlineLabelHinglish = if (slipping) "SLIPPING OUTWARD!" else "STABLE ROTATION",
            headlineLabelHindi = if (slipping) "ब्लॉक बाहर फिसला! (Slip)" else "स्थिर घूर्णन (No Slip)",
            headlineValue = "${SciMathEngine.fmt(aCent)} m/s²",
            statusHinglish = "ω_max = ${SciMathEngine.fmt(omegaMax)} rad/s",
            statusHindi = "अधिकतम ω = ${SciMathEngine.fmt(omegaMax)} rad/s",
            metrics = listOf(
                SimMetric("Centripetal ω²r", "अभिकेंद्रीय त्वरण (ω²r)", SciMathEngine.fmt(aCent), "m/s²"),
                SimMetric("Max Friction μg", "अधिकतम घर्षण (μg)", SciMathEngine.fmt(fMaxG), "m/s²"),
                SimMetric("Critical r_max", "क्रांतिक त्रिज्या (r_max)", SciMathEngine.fmt(rCrit), "m"),
                SimMetric("RPM", "घूर्णन गति (RPM)", SciMathEngine.fmt(omega * 60.0 / (2.0 * PI), 1), "rpm")
            ),
            derivation = listOf(
                DerivationStep("Condition to Stay", "mω²r ≤ μmg  ⇒  ω²r ≤ μg"),
                DerivationStep("Centripetal Need", "${SciMathEngine.fmt(omega, 1)}² × ${SciMathEngine.fmt(r, 2)} = ${SciMathEngine.fmt(aCent)} m/s²"),
                DerivationStep("Friction Capacity", "μg = ${SciMathEngine.fmt(mu)} × $g = ${SciMathEngine.fmt(fMaxG)} m/s²"),
                DerivationStep("Critical ω_max", "√(μg / r) = ${SciMathEngine.fmt(omegaMax)} rad/s")
            )
        )
    }

    private fun computeRayOptics(p: Map<String, Float>): ComputedResult {
        val f = (p["f"] ?: 15f).toDouble() // convex lens +f cm
        val uMag = (p["u"] ?: 30f).toDouble() // object distance magnitude cm
        val u = -uMag
        val denom = (1.0 / f) + (1.0 / u)
        val v = if (abs(denom) < 0.0005) 999.0 else 1.0 / denom
        val m = if (abs(v) > 500.0) Double.POSITIVE_INFINITY else v / u
        val natureEn = when {
            abs(v) > 500.0 -> "At Infinity (Parallel Rays)"
            v > 0 -> "Real & Inverted"
            else -> "Virtual & Erect"
        }
        val natureHi = when {
            abs(v) > 500.0 -> "अनंत पर (समानांतर किरणें)"
            v > 0 -> "वास्तविक एवं उल्टा (Real & Inverted)"
            else -> "आभासी एवं सीधा (Virtual & Erect)"
        }
        return ComputedResult(
            headlineLabelHinglish = "Image Distance (v)",
            headlineLabelHindi = "प्रतिबिंब दूरी (Image, v)",
            headlineValue = if (abs(v) > 500.0) "∞" else "${SciMathEngine.fmt(v, 1)} cm",
            statusHinglish = natureEn,
            statusHindi = natureHi,
            metrics = listOf(
                SimMetric("Magnification (m)", "आवर्धन (Magnification)", if (m.isInfinite()) "∞" else SciMathEngine.fmt(m, 2), "×"),
                SimMetric("Power (P = 100/f)", "क्षमता (Power, P)", "+${SciMathEngine.fmt(100.0 / f, 2)}", "D"),
                SimMetric("Object (u)", "वस्तु दूरी (u)", "-${uMag.toInt()}", "cm"),
                SimMetric("2f Position", "2f बिंदु", "${(2 * f).toInt()}", "cm")
            ),
            derivation = listOf(
                DerivationStep("Lens Formula", "1/v − 1/u = 1/f  (NCERT Sign Conv.)"),
                DerivationStep("Substitute", "1/v = 1/${f.toInt()} + 1/(−${uMag.toInt()})"),
                DerivationStep("Result v", if (abs(v) > 500.0) "v → ∞ (Object at Focus F)" else "v = ${SciMathEngine.fmt(v, 1)} cm"),
                DerivationStep("Magnification", "m = v / u = ${if (m.isInfinite()) "∞" else SciMathEngine.fmt(m, 2)}")
            )
        )
    }

    private fun computeChiralRs(p: Map<String, Float>): ComputedResult {
        val swapped = (p["swap"] ?: 0f) >= 0.5f
        val config = if (!swapped) "R (Rectus)" else "S (Sinister)"
        return ComputedResult(
            headlineLabelHinglish = "CIP Configuration",
            headlineLabelHindi = "CIP विन्यास (Configuration)",
            headlineValue = config,
            statusHinglish = if (!swapped) "Clockwise 1 → 2 → 3" else "Counter-clockwise 1 → 2 → 3",
            statusHindi = if (!swapped) "दक्षिणावर्त (Clockwise 1→2→3)" else "वामावर्त (Counter-clockwise)",
            metrics = listOf(
                SimMetric("Priority 1", "प्राथमिकता 1 (Z=35)", "Br", "Max Z"),
                SimMetric("Priority 2", "प्राथमिकता 2 (Z=17)", "Cl", ""),
                SimMetric("Priority 3", "प्राथमिकता 3 (Z=6)", "CH₃", ""),
                SimMetric("Lowest (Dash)", "न्यूनतम (पीछे)", "H", "Z=1")
            ),
            derivation = listOf(
                DerivationStep("CIP Rule 1", "Higher atomic number → Higher priority (Br > Cl > C > H)"),
                DerivationStep("Lowest Group", "Group 4 (H) placed away from viewer (dashed)"),
                DerivationStep("Trace 1 → 2 → 3", if (!swapped) "Clockwise path → R configuration" else "Anti-clockwise path → S configuration"),
                DerivationStep("Single Swap Rule", "Exchanging any 2 groups flips R ↔ S")
            )
        )
    }

    private fun computeCrystalField(p: Map<String, Float>): ComputedResult {
        val dCount = (p["d"] ?: 6f).roundToInt().coerceIn(1, 9)
        val isStrong = (p["strong"] ?: 1f) >= 0.5f // Strong field (CN⁻/CO) vs Weak (F⁻/H₂O)
        // Determine t2g & eg electron counts
        val (t2g, eg) = if (isStrong) {
            when (dCount) {
                1 -> 1 to 0; 2 -> 2 to 0; 3 -> 3 to 0
                4 -> 4 to 0; 5 -> 5 to 0; 6 -> 6 to 0
                7 -> 6 to 1; 8 -> 6 to 2; else -> 6 to 3
            }
        } else {
            when (dCount) {
                1 -> 1 to 0; 2 -> 2 to 0; 3 -> 3 to 0
                4 -> 3 to 1; 5 -> 3 to 2; 6 -> 4 to 2
                7 -> 5 to 2; 8 -> 6 to 2; else -> 6 to 3
            }
        }
        val unpaired = (if (t2g <= 3) t2g else 6 - t2g) + (if (eg <= 2) eg else 4 - eg)
        val muB = sqrt((unpaired * (unpaired + 2)).toDouble())
        val cfse = (-0.4 * t2g + 0.6 * eg)
        return ComputedResult(
            headlineLabelHinglish = "CFSE (Octahedral Δ₀)",
            headlineLabelHindi = "क्रिस्टल क्षेत्र स्थायीकरण ऊर्जा",
            headlineValue = "${SciMathEngine.fmt(cfse, 1)} Δ₀",
            statusHinglish = if (isStrong) "Strong Field (Low Spin)" else "Weak Field (High Spin)",
            statusHindi = if (isStrong) "प्रबल क्षेत्र लिगैंड (Low Spin)" else "दुर्बल क्षेत्र लिगैंड (High Spin)",
            metrics = listOf(
                SimMetric("Config", "इलेक्ट्रॉन विन्यास", "t₂g${t2g} e_g${eg}", ""),
                SimMetric("Unpaired e⁻ (n)", "अयुग्मित इलेक्ट्रॉन", "$unpaired", ""),
                SimMetric("Magnetic μ", "चुंबकीय आघूर्ण (μ)", SciMathEngine.fmt(muB, 2), "BM"),
                SimMetric("Magnetism", "चुंबकीय प्रकृति", if (unpaired > 0) "Paramagnetic" else "Diamagnetic", "")
            ),
            derivation = listOf(
                DerivationStep("CFSE Formula", "CFSE = (−0.4 × t₂g + 0.6 × e_g) Δ₀"),
                DerivationStep("Substitute", "(−0.4 × $t2g + 0.6 × $eg) = ${SciMathEngine.fmt(cfse, 1)} Δ₀"),
                DerivationStep("Spin-Only Moment", "μ = √(n(n+2)) = √($unpaired × ${unpaired + 2}) = ${SciMathEngine.fmt(muB, 2)} BM")
            )
        )
    }

    private fun computeSlidingFilament(p: Map<String, Float>): ComputedResult {
        val ca = (p["ca"] ?: 80f).toDouble() // % Ca2+ availability
        val stateEn = if (ca > 50) "Active Contraction (ATP)" else "Relaxed (Troponin Blocking)"
        val stateHi = if (ca > 50) "सक्रिय संकुचन (ATP सक्रिय)" else "शिथिल अवस्था (ट्रोपोनिन अवरोध)"
        val sarcomereUm = 2.6 - (ca / 100.0) * 0.65
        val hZoneUm = (0.60 - (ca / 100.0) * 0.56).coerceAtLeast(0.02)
        return ComputedResult(
            headlineLabelHinglish = "Sarcomere Length",
            headlineLabelHindi = "सार्कोमियर लंबाई",
            headlineValue = "${SciMathEngine.fmt(sarcomereUm, 2)} μm",
            statusHinglish = stateEn,
            statusHindi = stateHi,
            metrics = listOf(
                SimMetric("A-Band (Myosin)", "A-बैंड (स्थिर!)", "1.50", "μm"),
                SimMetric("H-Zone", "H-ज़ोन (घटता है)", SciMathEngine.fmt(hZoneUm, 2), "μm"),
                SimMetric("Ca²⁺ Level", "Ca²⁺ आयन स्तर", "${ca.toInt()}", "%"),
                SimMetric("I-Band", "I-बैंड (सिकुड़ता है)", SciMathEngine.fmt((1.1 - (ca / 100.0) * 0.65), 2), "μm")
            ),
            derivation = listOf(
                DerivationStep("NCERT Golden Rule", "A-band length stays CONSTANT during contraction"),
                DerivationStep("Shortening Zones", "I-band & H-zone shrink as Actin slides over Myosin"),
                DerivationStep("Trigger Ion", "Ca²⁺ binds Troponin → exposes Actin active sites")
            )
        )
    }

    private fun computeLacOperon(p: Map<String, Float>): ComputedResult {
        val lactoseOn = (p["lactose"] ?: 1f) >= 0.5f
        return ComputedResult(
            headlineLabelHinglish = "Operon Switch",
            headlineLabelHindi = "ओपेरॉन स्विच (Gene)",
            headlineValue = if (lactoseOn) "ON (Transcribing)" else "OFF (Repressed)",
            statusHinglish = if (lactoseOn) "Inducer binds Repressor" else "Repressor blocks Operator",
            statusHindi = if (lactoseOn) "प्रेरक (Lactose) ने दमनकारी को रोका" else "दमनकारी ऑपरेटर से जुड़ा",
            metrics = listOf(
                SimMetric("lac z", "lac z (β-Gal)", if (lactoseOn) "ACTIVE" else "BLOCKED", ""),
                SimMetric("lac y", "lac y (Permease)", if (lactoseOn) "ACTIVE" else "BLOCKED", ""),
                SimMetric("lac a", "lac a (Transac.)", if (lactoseOn) "ACTIVE" else "BLOCKED", ""),
                SimMetric("Regulation", "नियमन प्रकार", "Negative", "")
            ),
            derivation = listOf(
                DerivationStep("Gene i (Always ON)", "Synthesizes Repressor protein continuously"),
                DerivationStep("When Lactose Present", "Allolactose inactivates repressor → RNA Pol transcribes z, y, a"),
                DerivationStep("When Lactose Absent", "Repressor binds Operator 'o' → blocks transcription")
            )
        )
    }

    private fun computeNephron(p: Map<String, Float>): ComputedResult {
        val adh = (p["adh"] ?: 75f).toDouble() // % ADH level
        val maxOsm = (600.0 + (adh / 100.0) * 600.0) // 600 -> 1200 mOsm/L
        return ComputedResult(
            headlineLabelHinglish = "Inner Medulla Osmolarity",
            headlineLabelHindi = "आंतरिक मध्यांश परासरणता",
            headlineValue = "${maxOsm.toInt()} mOsm/L",
            statusHinglish = "4× Urine Concentration (NCERT)",
            statusHindi = "मूत्र 4 गुना सांद्रित (NCERT)",
            metrics = listOf(
                SimMetric("Cortex Baseline", "कॉर्टेक्स आधार", "300", "mOsm/L"),
                SimMetric("Medullary Tip", "मध्यांश शीर्ष", "${maxOsm.toInt()}", "mOsm/L"),
                SimMetric("ADH Activity", "ADH हार्मोन", "${adh.toInt()}", "%"),
                SimMetric("Gradient Ratio", "सांद्रता गुणांक", SciMathEngine.fmt(maxOsm / 300.0, 1), "×")
            ),
            derivation = listOf(
                DerivationStep("Descending Limb", "Permeable to H₂O, impermeable to electrolytes → hypertonic"),
                DerivationStep("Ascending Limb", "Impermeable to H₂O, actively pumps NaCl out → hypotonic"),
                DerivationStep("Counter-Current", "Vasa recta & Henle loop maintain 300 → 1200 mOsm/L")
            )
        )
    }
}
