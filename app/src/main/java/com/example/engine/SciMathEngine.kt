package com.example.engine

import com.example.model.ComputedResult
import com.example.model.DerivationStep
import com.example.model.LabReaction
import com.example.model.ParsedQueryResult
import com.example.model.SimId
import com.example.model.SimMetric
import java.util.Locale
import kotlin.math.PI
import kotlin.math.atan
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tan

data class VseprShapeInfo(
    val bondPairs: Int,
    val lonePairs: Int,
    val stericNumber: Int,
    val hybridization: String,
    val geometry: String,
    val shapeHinglish: String,
    val shapeHindi: String,
    val example: String,
    val bondAngle: String
)

object SciMathEngine {
    const val K_COULOMB_NCERT = 9.0e9 // N·m²/C² (NCERT Class 12 Ch 1)
    const val R_GAS = 8.314 // J/(mol·K) (NCERT)
    const val STROKE_VOLUME_ML = 70.0 // mL (NCERT Class 11 Ch 18 exact)
    const val STP_MOLAR_VOL_L = 22.4 // L/mol (NCERT)

    fun fmt(value: Double, decimals: Int = 2): String =
        String.format(Locale.US, "%.${decimals}f", value)

    fun compute(
        simId: SimId,
        params: Map<String, Float>,
        gravity: Double = 9.8
    ): ComputedResult = when (simId) {
        SimId.PROJECTILE -> computeProjectile(params, gravity)
        SimId.INCLINED_PLANE -> computeInclinedPlane(params, gravity)
        SimId.ELECTRIC_DIPOLE -> computeDipole(params)
        SimId.SN2_MECHANISM -> computeSn2(params)
        SimId.VSEPR_SHAPES -> computeVsepr(params)
        SimId.PRECIPITATE_LAB -> computePrecipitate(params)
        SimId.DNA_HELIX -> computeDna(params)
        SimId.ENZYME_DOCKING -> computeEnzyme(params)
        SimId.CARDIAC_CYCLE -> computeCardiac(params)
        else -> PcmbAdvancedMath.compute(simId, params, gravity)
            ?: MasterBooksMath.compute(simId, params, gravity)
            ?: computeProjectile(params, gravity)
    }

    private fun computeProjectile(p: Map<String, Float>, g: Double): ComputedResult {
        val u = (p["u"] ?: 28f).toDouble()
        val thetaDeg = (p["theta"] ?: 45f).toDouble()
        val rad = thetaDeg * PI / 180.0
        val ux = u * cos(rad)
        val uy = u * sin(rad)
        val tFlight = (2.0 * uy) / g
        val hMax = (uy * uy) / (2.0 * g)
        val range = (u * u * sin(2.0 * rad)) / g
        return ComputedResult(
            headlineLabelHinglish = "Horizontal Range (R)",
            headlineLabelHindi = "क्षैतिज परास (R)",
            headlineValue = "${fmt(range)} m",
            statusHinglish = if (thetaDeg in 44.0..46.0) "Maximum Range Angle (45°)" else "g = $g m/s² (NCERT)",
            statusHindi = if (thetaDeg in 44.0..46.0) "अधिकतम परास कोण (45°)" else "g = $g m/s² (NCERT)",
            metrics = listOf(
                SimMetric("Time of Flight (T)", "उड्डयन काल (T)", fmt(tFlight), "s"),
                SimMetric("Max Height (H)", "अधिकतम ऊँचाई (H)", fmt(hMax), "m"),
                SimMetric("uₓ (Horizontal)", "uₓ (क्षैतिज वेग)", fmt(ux), "m/s"),
                SimMetric("uᵧ (Vertical)", "uᵧ (ऊर्ध्वाधर वेग)", fmt(uy), "m/s")
            ),
            derivation = listOf(
                DerivationStep("uₓ = u·cosθ", "${fmt(u, 1)} × cos(${fmt(thetaDeg, 0)}°) = ${fmt(ux)} m/s"),
                DerivationStep("uᵧ = u·sinθ", "${fmt(u, 1)} × sin(${fmt(thetaDeg, 0)}°) = ${fmt(uy)} m/s"),
                DerivationStep("T = 2uᵧ / g", "2 × ${fmt(uy)} / $g = ${fmt(tFlight)} s"),
                DerivationStep("H = uᵧ² / 2g", "${fmt(uy)}² / ${fmt(2 * g, 1)} = ${fmt(hMax)} m"),
                DerivationStep("R = u²·sin(2θ) / g", "${fmt(u * u, 1)} × sin(${fmt(2 * thetaDeg, 0)}°) / $g = ${fmt(range)} m")
            )
        )
    }

    private fun computeInclinedPlane(p: Map<String, Float>, g: Double): ComputedResult {
        val m = (p["mass"] ?: 5f).toDouble()
        val thetaDeg = (p["theta"] ?: 30f).toDouble()
        val mu = (p["mu"] ?: 0.25f).toDouble()
        val rad = thetaDeg * PI / 180.0
        val mgSin = m * g * sin(rad)
        val normal = m * g * cos(rad)
        val fMax = mu * normal
        val reposeDeg = atan(mu) * 180.0 / PI
        val isSliding = mgSin > fMax
        val friction = if (isSliding) fMax else mgSin
        val netForce = if (isSliding) mgSin - fMax else 0.0
        val accel = netForce / m

        return ComputedResult(
            headlineLabelHinglish = if (isSliding) "Acceleration (a)" else "Static Equilibrium",
            headlineLabelHindi = if (isSliding) "त्वरण (a)" else "स्थैतिक संतुलन",
            headlineValue = if (isSliding) "${fmt(accel)} m/s²" else "0.00 m/s²",
            statusHinglish = if (isSliding) "Block slides down (tan θ > μ)" else "Block stays at rest (tan θ ≤ μ)",
            statusHindi = if (isSliding) "ब्लॉक फिसल रहा है (tan θ > μ)" else "ब्लॉक स्थिर है (tan θ ≤ μ)",
            metrics = listOf(
                SimMetric("Normal (N)", "अभिलंब बल (N)", fmt(normal), "N"),
                SimMetric("mg·sinθ", "mg·sinθ", fmt(mgSin), "N"),
                SimMetric("Friction (f)", "घर्षण बल (f)", fmt(friction), "N"),
                SimMetric("Repose Angle", "विराम कोण", "${fmt(reposeDeg, 1)}°", "")
            ),
            derivation = listOf(
                DerivationStep("N = mg·cosθ", "${fmt(m, 1)} × $g × cos(${fmt(thetaDeg, 0)}°) = ${fmt(normal)} N"),
                DerivationStep("F_down = mg·sinθ", "${fmt(m, 1)} × $g × sin(${fmt(thetaDeg, 0)}°) = ${fmt(mgSin)} N"),
                DerivationStep("f_max = μN", "${fmt(mu)} × ${fmt(normal)} = ${fmt(fMax)} N"),
                DerivationStep("tan⁻¹(μ)", "Angle of repose = ${fmt(reposeDeg, 1)}°"),
                DerivationStep(
                    if (isSliding) "a = (F_down - f_max)/m" else "F_down ≤ f_max",
                    if (isSliding) "(${fmt(mgSin)} - ${fmt(fMax)}) / ${fmt(m, 1)} = ${fmt(accel)} m/s²"
                    else "Net force = 0 N (static friction = ${fmt(friction)} N)"
                )
            )
        )
    }

    private fun computeDipole(p: Map<String, Float>): ComputedResult {
        val qMicroC = (p["q"] ?: 4f).toDouble()
        val sepCm = (p["sep"] ?: 4f).toDouble()
        val rCm = (p["r"] ?: 20f).toDouble()

        val qC = qMicroC * 1e-6
        val dM = sepCm * 1e-2
        val rM = rCm * 1e-2
        val dipoleP = qC * dM // C·m
        val eAxial = (2.0 * K_COULOMB_NCERT * dipoleP) / rM.pow(3)
        val eEq = (K_COULOMB_NCERT * dipoleP) / rM.pow(3)
        val vAxial = (K_COULOMB_NCERT * dipoleP) / rM.pow(2)

        return ComputedResult(
            headlineLabelHinglish = "Axial Field (E_axial)",
            headlineLabelHindi = "अक्षीय क्षेत्र (E_axial)",
            headlineValue = "${fmt(eAxial / 1000.0, 2)} kN/C",
            statusHinglish = "E_axial = 2 × E_equatorial",
            statusHindi = "E_axial = 2 × E_equatorial",
            metrics = listOf(
                SimMetric("Dipole (p)", "द्विध्रुव आघूर्ण (p)", fmt(dipoleP * 1e7, 2), "×10⁻⁷ C·m"),
                SimMetric("E_equatorial", "निरक्षीय क्षेत्र", fmt(eEq / 1000.0, 2), "kN/C"),
                SimMetric("V_axial", "अक्षीय विभव", fmt(vAxial, 1), "V"),
                SimMetric("Ratio E_ax/E_eq", "अनुपात E_ax/E_eq", "2.00", "")
            ),
            derivation = listOf(
                DerivationStep("p = q × 2a", "${fmt(qMicroC, 1)}×10⁻⁶ × ${fmt(dM, 2)} = ${fmt(dipoleP * 1e7, 2)}×10⁻⁷ C·m"),
                DerivationStep("E_axial = 2kp / r³", "2 × 9×10⁹ × p / (${fmt(rM, 2)})³ = ${fmt(eAxial / 1000.0, 2)} kN/C"),
                DerivationStep("E_eq = kp / r³", "Half of E_axial = ${fmt(eEq / 1000.0, 2)} kN/C"),
                DerivationStep("V_axial = kp / r²", "9×10⁹ × p / (${fmt(rM, 2)})² = ${fmt(vAxial, 1)} V")
            )
        )
    }

    private fun computeSn2(p: Map<String, Float>): ComputedResult {
        val tempK = (p["temp"] ?: 298f).toDouble()
        val concSub = (p["sub"] ?: 0.5f).toDouble()
        val concNuc = (p["nuc"] ?: 0.5f).toDouble()
        // Deterministic Arrhenius model relative to 298 K reference (Ea = 54 kJ/mol approx for haloalkane SN2)
        val ea = 54000.0
        val kRef = 0.042 // M⁻¹s⁻¹
        val kTemp = kRef * exp((-ea / R_GAS) * ((1.0 / tempK) - (1.0 / 298.0)))
        val rate = kTemp * concSub * concNuc
        val tHalf = if (concSub > 0 && kTemp > 0) 1.0 / (kTemp * concSub) else 0.0

        return ComputedResult(
            headlineLabelHinglish = "SN2 Reaction Rate",
            headlineLabelHindi = "SN2 अभिक्रिया वेग",
            headlineValue = "${fmt(rate, 4)} M/s",
            statusHinglish = "Order = 2 | 100% Walden Inversion",
            statusHindi = "कोटि = 2 | 100% वाल्डेन व्युत्क्रमण",
            metrics = listOf(
                SimMetric("Rate Const (k)", "वेग स्थिरांक (k)", fmt(kTemp, 3), "M⁻¹s⁻¹"),
                SimMetric("Attack Angle", "आक्रमण कोण", "180°", "back"),
                SimMetric("TS Geometry", "संक्रमण अवस्था", "TBP", "sp²"),
                SimMetric("Est. t₁/₂", "अर्ध-आयु t₁/₂", fmt(min(tHalf, 9999.0), 1), "s")
            ),
            derivation = listOf(
                DerivationStep("Rate Law", "Rate = k[CH₃Cl]¹[OH⁻]¹ (2nd order)"),
                DerivationStep("Arrhenius k(T)", "k(${fmt(tempK, 0)} K) = ${fmt(kTemp, 4)} M⁻¹s⁻¹ (R = 8.314)"),
                DerivationStep("Rate", "${fmt(kTemp, 4)} × ${fmt(concSub, 2)} × ${fmt(concNuc, 2)} = ${fmt(rate, 4)} M/s"),
                DerivationStep("Stereochemistry", "Tetrahedral (109.5°) → TBP (90°) → Inverted (109.5°)")
            )
        )
    }

    fun getVseprInfo(bondPairs: Int, lonePairs: Int): VseprShapeInfo {
        val bp = bondPairs.coerceIn(2, 6)
        val maxLp = (6 - bp).coerceAtMost(2)
        val lp = lonePairs.coerceIn(0, maxLp)
        return when (bp to lp) {
            2 to 0 -> VseprShapeInfo(2, 0, 2, "sp", "Linear", "Linear", "रेखीय", "BeCl₂, CO₂", "180°")
            2 to 1 -> VseprShapeInfo(2, 1, 3, "sp²", "Trigonal Planar", "Bent (V-shaped)", "मुड़ा हुआ (V-आकार)", "SO₂, O₃", "< 120° (119°)")
            2 to 2 -> VseprShapeInfo(2, 2, 4, "sp³", "Tetrahedral", "Bent (Angular)", "कोणीय (Bent)", "H₂O", "104.5°")
            3 to 0 -> VseprShapeInfo(3, 0, 3, "sp²", "Trigonal Planar", "Trigonal Planar", "त्रिकोणीय समतलीय", "BF₃, AlCl₃", "120°")
            3 to 1 -> VseprShapeInfo(3, 1, 4, "sp³", "Tetrahedral", "Trigonal Pyramidal", "त्रिकोणीय पिरामिडीय", "NH₃", "107°")
            3 to 2 -> VseprShapeInfo(3, 2, 5, "sp³d", "Trigonal Bipyramidal", "T-Shaped", "T-आकार", "ClF₃", "~87.5°")
            4 to 0 -> VseprShapeInfo(4, 0, 4, "sp³", "Tetrahedral", "Tetrahedral", "चतुष्फलकीय", "CH₄, CCl₄", "109.5°")
            4 to 1 -> VseprShapeInfo(4, 1, 5, "sp³d", "Trigonal Bipyramidal", "See-Saw", "सी-सॉ (See-Saw)", "SF₄", "101.5° / 173°")
            4 to 2 -> VseprShapeInfo(4, 2, 6, "sp³d²", "Octahedral", "Square Planar", "वर्ग समतलीय", "XeF₄", "90°")
            5 to 0 -> VseprShapeInfo(5, 0, 5, "sp³d", "Trigonal Bipyramidal", "Trigonal Bipyramidal", "त्रिकोणीय द्विपिरामिडीय", "PCl₅", "90° & 120°")
            5 to 1 -> VseprShapeInfo(5, 1, 6, "sp³d²", "Octahedral", "Square Pyramidal", "वर्ग पिरामिडीय", "BrF₅", "84.8°")
            else -> VseprShapeInfo(6, 0, 6, "sp³d²", "Octahedral", "Octahedral", "अष्टफलकीय", "SF₆", "90°")
        }
    }

    private fun computeVsepr(p: Map<String, Float>): ComputedResult {
        val bp = (p["bp"] ?: 3f).roundToInt().coerceIn(2, 6)
        val lp = (p["lp"] ?: 1f).roundToInt().coerceIn(0, (6 - bp).coerceAtMost(2))
        val info = getVseprInfo(bp, lp)
        return ComputedResult(
            headlineLabelHinglish = "Molecular Shape (${info.example})",
            headlineLabelHindi = "आणविक आकार (${info.example})",
            headlineValue = info.shapeHinglish,
            statusHinglish = "Repulsion: lp-lp > lp-bp > bp-bp",
            statusHindi = "प्रतिकर्षण: lp-lp > lp-bp > bp-bp",
            metrics = listOf(
                SimMetric("Hybridization", "संकरण", info.hybridization, ""),
                SimMetric("Bond Angle", "आबंध कोण", info.bondAngle, ""),
                SimMetric("Steric No.", "स्टेरिक संख्या", "${info.stericNumber}", "($bp+$lp)"),
                SimMetric("e⁻ Geometry", "e⁻ ज्यामिति", info.geometry.split(" ").first(), "")
            ),
            derivation = listOf(
                DerivationStep("Steric Number", "BP + LP = $bp + $lp = ${info.stericNumber}"),
                DerivationStep("Hybridization", "NCERT: SN ${info.stericNumber} → ${info.hybridization}"),
                DerivationStep("e⁻ Pair Geometry", info.geometry),
                DerivationStep("Actual Shape", "${info.shapeHinglish} (Example: ${info.example})"),
                DerivationStep("Angle", "${info.bondAngle} (LP compresses bond angle)")
            )
        )
    }

    private fun computePrecipitate(p: Map<String, Float>): ComputedResult {
        val rxn = LabReaction.fromIndex((p["rxn"] ?: 0f).roundToInt())
        val concA = (p["concA"] ?: 0.5f).toDouble() // mol in 100 mL scaled
        val concB = (p["concB"] ?: 0.5f).toDouble()
        val coeffB = when (rxn) {
            LabReaction.CUOH2, LabReaction.PBI2 -> 2.0
            LabReaction.FEOH3 -> 3.0
            else -> 1.0
        }
        val molesA = concA * 0.1 // 100 mL beaker
        val molesB = concB * 0.1
        val limitingMoles = min(molesA, molesB / coeffB)
        val limitingName = if (molesA <= molesB / coeffB) rxn.reagentA else rxn.reagentB
        val massPpt = limitingMoles * rxn.molarMassProduct
        val gasVolMl = limitingMoles * STP_MOLAR_VOL_L * 1000.0

        return ComputedResult(
            headlineLabelHinglish = if (rxn.isGas) "H₂ Gas Volume (STP)" else "Precipitate Mass",
            headlineLabelHindi = if (rxn.isGas) "H₂ गैस आयतन (STP)" else "अवक्षेप द्रव्यमान",
            headlineValue = if (rxn.isGas) "${fmt(gasVolMl, 1)} mL" else "${fmt(massPpt, 2)} g",
            statusHinglish = rxn.productNameHinglish,
            statusHindi = rxn.productNameHindi,
            metrics = listOf(
                SimMetric("Limiting Reagent", "सीमांत अभिकर्मक", limitingName, ""),
                SimMetric("Product Moles", "उत्पाद मोल", fmt(limitingMoles, 3), "mol"),
                SimMetric("Molar Mass", "मोलर द्रव्यमान", fmt(rxn.molarMassProduct, 1), "g/mol"),
                SimMetric("Beaker Vol.", "बीकर आयतन", "100", "mL")
            ),
            derivation = listOf(
                DerivationStep("Equation", rxn.formula),
                DerivationStep("Moles in 100 mL", "n(${rxn.reagentA})=${fmt(molesA, 3)}, n(${rxn.reagentB})=${fmt(molesB, 3)}"),
                DerivationStep("Limiting Check", "Ratio requires 1:${fmt(coeffB, 0)} → Limiting = $limitingName"),
                DerivationStep(
                    if (rxn.isGas) "V(STP) = n × 22.4 L" else "Mass = n × M",
                    if (rxn.isGas) "${fmt(limitingMoles, 3)} × 22400 = ${fmt(gasVolMl, 1)} mL H₂"
                    else "${fmt(limitingMoles, 3)} × ${fmt(rxn.molarMassProduct, 2)} = ${fmt(massPpt, 2)} g"
                )
            )
        )
    }

    private fun computeDna(p: Map<String, Float>): ComputedResult {
        val bp = (p["bp"] ?: 16f).roundToInt().coerceIn(8, 32)
        val gcPct = (p["gc"] ?: 50f).roundToInt().coerceIn(20, 80)
        val gcPairs = ((bp * gcPct) / 100.0).roundToInt().coerceIn(0, bp)
        val atPairs = bp - gcPairs
        val hBonds = (2 * atPairs) + (3 * gcPairs)
        val lengthNm = bp * 0.34 // NCERT exact: 0.34 nm per bp
        val turns = bp / 10.0 // NCERT exact: 10 bp per turn (3.4 nm pitch)
        val tmC = 2.0 * (atPairs * 2) + 4.0 * (gcPairs * 2) // Wallace rule for short oligo

        return ComputedResult(
            headlineLabelHinglish = "Total Hydrogen Bonds",
            headlineLabelHindi = "कुल हाइड्रोजन आबंध",
            headlineValue = "$hBonds H-bonds",
            statusHinglish = "Chargaff: A=T (${(atPairs * 100 / bp)}%), G=C (${(gcPairs * 100 / bp)}%)",
            statusHindi = "चारगाफ नियम: A=T (${(atPairs * 100 / bp)}%), G=C (${(gcPairs * 100 / bp)}%)",
            metrics = listOf(
                SimMetric("Helix Length", "हेलिक्स लंबाई", fmt(lengthNm, 2), "nm"),
                SimMetric("Turns (3.4 nm)", "चक्कर (3.4 nm)", fmt(turns, 1), ""),
                SimMetric("A=T Pairs (2 H)", "A=T युग्म (2 H)", "$atPairs", "bp"),
                SimMetric("G≡C Pairs (3 H)", "G≡C युग्म (3 H)", "$gcPairs", "bp")
            ),
            derivation = listOf(
                DerivationStep("Step (NCERT)", "Pitch = 3.4 nm, 10 bp/turn → 0.34 nm/bp"),
                DerivationStep("Length", "$bp × 0.34 nm = ${fmt(lengthNm, 2)} nm"),
                DerivationStep("Chargaff Rule", "A = T = $atPairs, G = C = $gcPairs (Purine = Pyrimidine)"),
                DerivationStep("H-bonds", "(2 × $atPairs) + (3 × $gcPairs) = $hBonds"),
                DerivationStep("Stability (Tₘ)", "Higher GC% → stronger duplex (Est. ${fmt(tmC, 0)} °C)")
            )
        )
    }

    private fun computeEnzyme(p: Map<String, Float>): ComputedResult {
        val s = (p["substrate"] ?: 30f).toDouble() // mM
        val tempC = (p["temp"] ?: 37f).toDouble()
        val km = (p["km"] ?: 20f).toDouble()
        val vMaxBase = 100.0 // µmol/min
        // Gaussian optimum around 37°C with rapid denaturation above 48°C
        val tempFactor = if (tempC <= 37.0) {
            exp(-((tempC - 37.0).pow(2)) / (2.0 * 16.0 * 16.0))
        } else {
            exp(-((tempC - 37.0).pow(2)) / (2.0 * 8.5 * 8.5))
        }.coerceIn(0.02, 1.0)
        val v0 = (vMaxBase * s / (km + s)) * tempFactor
        val denatured = tempC > 50.0
        return ComputedResult(
            headlineLabelHinglish = "Reaction Velocity (V₀)",
            headlineLabelHindi = "अभिक्रिया वेग (V₀)",
            headlineValue = "${fmt(v0, 1)} µM/s",
            statusHinglish = when {
                denatured -> "Thermal Denaturation (>50°C)!"
                tempC in 34.0..40.0 -> "Optimum Enzyme Activity (37°C)"
                else -> "Active Catalysis (ES Complex)"
            },
            statusHindi = when {
                denatured -> "ताप विकृतीकरण (>50°C)!"
                tempC in 34.0..40.0 -> "इष्टतम एंजाइम सक्रियता (37°C)"
                else -> "सक्रिय उत्प्रेरण (ES जटिल)"
            },
            metrics = listOf(
                SimMetric("Kₘ Constant", "Kₘ स्थिरांक", fmt(km, 0), "mM"),
                SimMetric("Temp Activity", "ताप सक्रियता", fmt(tempFactor * 100, 0), "%"),
                SimMetric("V_max/2 At", "V_max/2 मान", fmt(km, 0), "mM"),
                SimMetric("Saturation", "संतृप्ति", fmt((s / (km + s)) * 100, 0), "%")
            ),
            derivation = listOf(
                DerivationStep("Michaelis-Menten", "V₀ = V_max[S] / (Kₘ + [S])"),
                DerivationStep("At [S]=${fmt(s, 0)}, Kₘ=${fmt(km, 0)}", "100 × ${fmt(s, 0)} / ${fmt(km + s, 0)} = ${fmt(vMaxBase * s / (km + s), 1)}"),
                DerivationStep("Temp Factor (${fmt(tempC, 0)}°C)", "${fmt(tempFactor * 100, 0)}% active conformation"),
                DerivationStep("Effective V₀", "${fmt(v0, 1)} µM/s (${if (denatured) "Denatured" else "Functional"})")
            )
        )
    }

    private fun computeCardiac(p: Map<String, Float>): ComputedResult {
        val hr = (p["hr"] ?: 75f).toDouble()
        val cycleSec = 60.0 / hr
        val asSec = cycleSec * (0.1 / 0.8)
        val vsSec = cycleSec * (0.3 / 0.8)
        val jdSec = cycleSec * (0.4 / 0.8)
        val cardiacOutputMl = hr * STROKE_VOLUME_ML

        return ComputedResult(
            headlineLabelHinglish = "Cardiac Output",
            headlineLabelHindi = "हृदय निकास (Cardiac Output)",
            headlineValue = "${fmt(cardiacOutputMl / 1000.0, 2)} L/min",
            statusHinglish = "Stroke Volume = 70 mL (NCERT)",
            statusHindi = "स्ट्रोक आयतन = 70 mL (NCERT)",
            metrics = listOf(
                SimMetric("1 Cycle Time", "1 चक्र अवधि", fmt(cycleSec, 2), "s"),
                SimMetric("Atrial Systole", "आलिंद प्रकुंचन", fmt(asSec, 2), "s"),
                SimMetric("Vent. Systole", "निलय प्रकुंचन", fmt(vsSec, 2), "s"),
                SimMetric("Joint Diastole", "संयुक्त अनुशिथिलन", fmt(jdSec, 2), "s")
            ),
            derivation = listOf(
                DerivationStep("NCERT Cycle (75 BPM)", "Total = 0.8 s (AS 0.1s + VS 0.3s + JD 0.4s)"),
                DerivationStep("At ${fmt(hr, 0)} BPM", "60 / ${fmt(hr, 0)} = ${fmt(cycleSec, 2)} s per beat"),
                DerivationStep("Cardiac Output", "CO = HR × Stroke Volume (70 mL)"),
                DerivationStep("Result", "${fmt(hr, 0)} × 70 = ${fmt(cardiacOutputMl, 0)} mL/min = ${fmt(cardiacOutputMl / 1000.0, 2)} L/min")
            )
        )
    }

    /**
     * Deterministic regex-based numerical & concept parser. Zero AI hallucination.
     */
    fun parseNumericalQuery(rawQuery: String): ParsedQueryResult? {
        val q = rawQuery.lowercase(Locale.ROOT).trim()
        if (q.isEmpty()) return null

        fun grabNum(vararg keys: String): Float? {
            for (k in keys) {
                val regex = Regex("""\b$k\s*[=:]?\s*(\d+(?:\.\d+)?)""")
                val match = regex.find(q)
                if (match != null) return match.groupValues[1].toFloatOrNull()
            }
            return null
        }

        return when {
            q.contains("projectile") || q.contains("range") || q.contains("parabola") || q.contains("प्रक्षेप्य") -> {
                val u = grabNum("u", "v", "speed", "vel", "velocity") ?: 30f
                val theta = grabNum("angle", "theta", "deg") ?: 45f
                ParsedQueryResult(
                    SimId.PROJECTILE,
                    mapOf("u" to u.coerceIn(5f, 60f), "theta" to theta.coerceIn(10f, 85f)),
                    "Loaded Projectile: u=${u.toInt()} m/s, θ=${theta.toInt()}°",
                    "प्रक्षेप्य लोड हुआ: u=${u.toInt()} m/s, θ=${theta.toInt()}°"
                )
            }
            q.contains("incline") || q.contains("friction") || q.contains("wedge") || q.contains("ramp") || q.contains("घर्षण") -> {
                val m = grabNum("m", "mass") ?: 5f
                val theta = grabNum("angle", "theta") ?: 30f
                val mu = grabNum("mu", "u", "friction") ?: 0.25f
                ParsedQueryResult(
                    SimId.INCLINED_PLANE,
                    mapOf("mass" to m.coerceIn(1f, 20f), "theta" to theta.coerceIn(5f, 60f), "mu" to mu.coerceIn(0f, 1f)),
                    "Loaded Incline: m=${m.toInt()} kg, θ=${theta.toInt()}°, μ=$mu",
                    "आनत तल लोड हुआ: m=${m.toInt()} kg, θ=${theta.toInt()}°, μ=$mu"
                )
            }
            q.contains("dipole") || q.contains("electric") || q.contains("coulomb") || q.contains("द्विध्रुव") -> {
                val charge = grabNum("q", "charge") ?: 4f
                val r = grabNum("r", "dist") ?: 20f
                ParsedQueryResult(
                    SimId.ELECTRIC_DIPOLE,
                    mapOf("q" to charge.coerceIn(1f, 10f), "r" to r.coerceIn(10f, 50f)),
                    "Loaded Dipole: q=${charge.toInt()} μC, r=${r.toInt()} cm",
                    "द्विध्रुव लोड हुआ: q=${charge.toInt()} μC, r=${r.toInt()} cm"
                )
            }
            q.contains("sn2") || q.contains("walden") || q.contains("haloalkane") || q.contains("inversion") || q.contains("ch3cl") -> {
                val t = grabNum("t", "temp") ?: 310f
                ParsedQueryResult(
                    SimId.SN2_MECHANISM,
                    mapOf("temp" to t.coerceIn(250f, 380f)),
                    "Loaded SN2 Inversion at T=${t.toInt()} K",
                    "SN2 अभिक्रिया लोड हुई (T=${t.toInt()} K)"
                )
            }
            q.contains("vsepr") || q.contains("nh3") || q.contains("h2o") || q.contains("sf6") || q.contains("pcl5") || q.contains("ch4") || q.contains("xef4") || q.contains("bf3") -> {
                val (bp, lp) = when {
                    q.contains("nh3") -> 3f to 1f
                    q.contains("h2o") -> 2f to 2f
                    q.contains("sf6") -> 6f to 0f
                    q.contains("pcl5") -> 5f to 0f
                    q.contains("xef4") -> 4f to 2f
                    q.contains("bf3") -> 3f to 0f
                    q.contains("ch4") -> 4f to 0f
                    else -> (grabNum("bp") ?: 3f) to (grabNum("lp") ?: 1f)
                }
                ParsedQueryResult(
                    SimId.VSEPR_SHAPES,
                    mapOf("bp" to bp, "lp" to lp),
                    "Loaded VSEPR: BP=${bp.toInt()}, LP=${lp.toInt()}",
                    "VSEPR लोड हुआ: BP=${bp.toInt()}, LP=${lp.toInt()}"
                )
            }
            q.contains("ppt") || q.contains("precip") || q.contains("agno3") || q.contains("agcl") || q.contains("agi") || q.contains("pbi2") || q.contains("cuoh") || q.contains("feoh") || q.contains("h2") || q.contains("zn") || q.contains("अवक्षेप") -> {
                val idx = when {
                    q.contains("agi") -> 1f
                    q.contains("cu") -> 2f
                    q.contains("pb") -> 3f
                    q.contains("fe") -> 4f
                    q.contains("zn") || q.contains("h2") -> 5f
                    else -> 0f
                }
                ParsedQueryResult(
                    SimId.PRECIPITATE_LAB,
                    mapOf("rxn" to idx),
                    "Loaded Lab Reaction: ${LabReaction.fromIndex(idx.toInt()).productNameHinglish}",
                    "प्रयोगशाला अभिक्रिया: ${LabReaction.fromIndex(idx.toInt()).productNameHindi}"
                )
            }
            q.contains("dna") || q.contains("helix") || q.contains("chargaff") || q.contains("gc") || q.contains("डीएनए") -> {
                val bp = grabNum("bp", "base") ?: 18f
                val gc = grabNum("gc") ?: 60f
                ParsedQueryResult(
                    SimId.DNA_HELIX,
                    mapOf("bp" to bp.coerceIn(8f, 32f), "gc" to gc.coerceIn(20f, 80f)),
                    "Loaded DNA Helix: ${bp.toInt()} bp, ${gc.toInt()}% GC",
                    "DNA हेलिक्स लोड हुआ: ${bp.toInt()} bp, ${gc.toInt()}% GC"
                )
            }
            q.contains("enzyme") || q.contains("km") || q.contains("substrate") || q.contains("एंजाइम") -> {
                val s = grabNum("s", "sub", "substrate") ?: 30f
                val t = grabNum("t", "temp") ?: 37f
                ParsedQueryResult(
                    SimId.ENZYME_DOCKING,
                    mapOf("substrate" to s.coerceIn(1f, 100f), "temp" to t.coerceIn(10f, 65f)),
                    "Loaded Enzyme Kinetics: [S]=${s.toInt()} mM, T=${t.toInt()}°C",
                    "एंजाइम गतिकी लोड हुई: [S]=${s.toInt()} mM, T=${t.toInt()}°C"
                )
            }
            q.contains("heart") || q.contains("cardiac") || q.contains("bpm") || q.contains("valve") || q.contains("ecg") || q.contains("हृदय") -> {
                val hr = grabNum("hr", "bpm") ?: 75f
                ParsedQueryResult(
                    SimId.CARDIAC_CYCLE,
                    mapOf("hr" to hr.coerceIn(40f, 150f)),
                    "Loaded Cardiac Cycle at ${hr.toInt()} BPM",
                    "हृदय चक्र लोड हुआ (${hr.toInt()} BPM)"
                )
            }
            q.contains("pulley") || q.contains("atwood") || q.contains("घिरनी") -> {
                val m1 = grabNum("m1") ?: 4f
                val m2 = grabNum("m2") ?: 8f
                ParsedQueryResult(SimId.PULLEY_SYSTEM, mapOf("m1" to m1.coerceIn(1f, 15f), "m2" to m2.coerceIn(1f, 15f)), "Loaded Pulley: m₁=${m1.toInt()} kg, m₂=${m2.toInt()} kg", "घिरनी प्रणाली लोड हुई: m₁=${m1.toInt()}, m₂=${m2.toInt()}")
            }
            q.contains("monkey") || q.contains("rope") || q.contains("बंदर") -> {
                val m = grabNum("m", "mass") ?: 40f
                val a = grabNum("a", "acc") ?: 4f
                ParsedQueryResult(SimId.MONKEY_ROPE, mapOf("mass" to m.coerceIn(20f, 60f), "acc" to a.coerceIn(-8f, 10f)), "Loaded Monkey-Rope: m=${m.toInt()} kg, a=${a.toInt()} m/s²", "बंदर-रस्सी लोड हुआ: m=${m.toInt()} kg, a=${a.toInt()}")
            }
            q.contains("disc") || q.contains("centrifugal") || q.contains("omega") || q.contains("डिस्क") -> {
                val w = grabNum("w", "omega") ?: 3f
                val r = grabNum("r") ?: 0.5f
                ParsedQueryResult(SimId.ROTATING_DISC, mapOf("omega" to w.coerceIn(1f, 8f), "r" to r.coerceIn(0.2f, 1.5f)), "Loaded Rotating Disc: ω=$w, r=$r m", "घूर्णन डिस्क लोड हुई: ω=$w, r=$r m")
            }
            q.contains("lens") || q.contains("optics") || q.contains("focal") || q.contains("लेंस") -> {
                val f = grabNum("f", "focal") ?: 15f
                val u = grabNum("u") ?: 30f
                ParsedQueryResult(SimId.RAY_OPTICS_3D, mapOf("f" to f.coerceIn(8f, 25f), "u" to u.coerceIn(6f, 60f)), "Loaded Lens Optics: f=${f.toInt()}, |u|=${u.toInt()} cm", "लेंस प्रकाशिकी लोड हुई: f=${f.toInt()}, |u|=${u.toInt()} cm")
            }
            q.contains("chiral") || q.contains("stereochem") || q.contains("किरल") -> {
                ParsedQueryResult(SimId.CHIRAL_RS, mapOf("swap" to if (q.contains("s")) 1f else 0f), "Loaded Chiral Center R/S 3D", "किरल केंद्र R/S लोड हुआ")
            }
            q.contains("cft") || q.contains("crystal") || q.contains("cfse") || q.contains("ligand") -> {
                val d = grabNum("d") ?: 6f
                ParsedQueryResult(SimId.CRYSTAL_FIELD, mapOf("d" to d.coerceIn(1f, 9f), "strong" to if (q.contains("weak")) 0f else 1f), "Loaded Crystal Field Splitting: d${d.toInt()}", "क्रिस्टल क्षेत्र विपाटन लोड हुआ: d${d.toInt()}")
            }
            q.contains("filament") || q.contains("actin") || q.contains("myosin") || q.contains("sarcomere") -> {
                ParsedQueryResult(SimId.SLIDING_FILAMENT, mapOf("ca" to 85f), "Loaded Sliding Filament Theory 3D", "सार्कोमियर संकुचन लोड हुआ")
            }
            q.contains("operon") || q.contains("lac") || q.contains("ओपेरॉन") -> {
                ParsedQueryResult(SimId.LAC_OPERON, mapOf("lactose" to if (q.contains("off")) 0f else 1f), "Loaded Lac Operon Gene Switch", "लैक ओपेरॉन स्विच लोड हुआ")
            }
            q.contains("nephron") || q.contains("henle") || q.contains("kidney") || q.contains("नेफ्रॉन") -> {
                ParsedQueryResult(SimId.NEPHRON_COUNTER, mapOf("adh" to 80f), "Loaded Nephron Counter-Current 3D", "नेफ्रॉन प्रतिधारा लोड हुई")
            }
            q.contains("calculus") || q.contains("surface") || q.contains("integral") || q.contains("volume") || q.contains("समाकलन") -> {
                val amp = grabNum("a", "amp") ?: 1.1f
                ParsedQueryResult(SimId.CALC_SURFACE_3D, mapOf("amp" to amp.coerceIn(0.4f, 2f)), "Loaded 3D Calculus Surface", "3D कलन पृष्ठ लोड हुआ")
            }
            q.contains("vector") || q.contains("plane") || q.contains("normal") || q.contains("सदिश") || q.contains("समतल") -> {
                val ang = grabNum("angle", "theta") ?: 55f
                ParsedQueryResult(SimId.VECTOR_PLANES_3D, mapOf("angle" to ang.coerceIn(15f, 90f)), "Loaded 3D Vector & Planes Intersection", "3D सदिश एवं समतल लोड हुए")
            }
            q.contains("conic") || q.contains("ellipse") || q.contains("hyperbola") || q.contains("eccentricity") || q.contains("शांकव") -> {
                val e = grabNum("e", "ecc") ?: if (q.contains("hyper")) 1.35f else if (q.contains("para")) 1.0f else 0.7f
                ParsedQueryResult(SimId.CONIC_LOCUS_3D, mapOf("ecc" to e.coerceIn(0f, 1.8f)), "Loaded Conic Locus (e=$e)", "शांकव पथ लोड हुआ (e=$e)")
            }
            q.contains("complex") || q.contains("argand") || q.contains("moivre") || q.contains("सम्मिश्र") -> {
                val n = grabNum("n") ?: 5f
                ParsedQueryResult(SimId.COMPLEX_ARGAND_3D, mapOf("n" to n.coerceIn(1f, 8f)), "Loaded Complex Argand Rotation (n=${n.toInt()})", "आर्गंड घूर्णन लोड हुआ")
            }
            q.contains("rolling") || q.contains("slip") || q.contains("लोटनिक") -> {
                val v0 = grabNum("v", "v0") ?: 12f
                ParsedQueryResult(SimId.ROLLING_SLIPPING_3D, mapOf("v0" to v0.coerceIn(2f, 20f)), "Loaded Rolling + Slipping Transition", "लोटनिक व फिसलन गति लोड हुई")
            }
            q.contains("newman") || q.contains("sawhorse") || q.contains("conformer") || q.contains("staggered") || q.contains("eclipsed") || q.contains("संरूपण") -> {
                val deg = grabNum("angle", "deg", "theta") ?: 60f
                ParsedQueryResult(SimId.NEWMAN_CONFORMERS_3D, mapOf("dihedral" to deg.coerceIn(0f, 360f)), "Loaded Newman Conformers (θ=${deg.toInt()}°)", "न्यूमैन संरूपण लोड हुआ")
            }
            else -> null
        }
    }
}
