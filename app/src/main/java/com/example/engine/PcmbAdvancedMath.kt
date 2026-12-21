package com.example.engine

import com.example.model.ComputedResult
import com.example.model.DerivationStep
import com.example.model.SimId
import com.example.model.SimMetric
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin

object PcmbAdvancedMath {
    fun compute(simId: SimId, p: Map<String, Float>, g: Double): ComputedResult? = when (simId) {
        SimId.CALC_SURFACE_3D -> computeCalcSurface(p)
        SimId.VECTOR_PLANES_3D -> computeVectorPlanes(p)
        SimId.CONIC_LOCUS_3D -> computeConic(p)
        SimId.COMPLEX_ARGAND_3D -> computeComplex(p)
        SimId.ROLLING_SLIPPING_3D -> computeRollingSlip(p, g)
        SimId.NEWMAN_CONFORMERS_3D -> computeNewman(p)
        else -> null
    }

    private fun computeCalcSurface(p: Map<String, Float>): ComputedResult {
        val amp = (p["amp"] ?: 1.1f).toDouble()
        val k = (p["freq"] ?: 1.2f).toDouble()
        // Volume of revolution of z = A*sin(kx) over [0, pi/k] = pi * A^2 * (pi / (2k))
        val upper = PI / k
        val volRev = PI * amp * amp * (PI / (2.0 * k))
        val peakSlope = amp * k
        return ComputedResult(
            headlineLabelHinglish = "Volume of Revolution",
            headlineLabelHindi = "परिक्रमण आयतन (V)",
            headlineValue = "${SciMathEngine.fmt(volRev, 2)} u³",
            statusHinglish = "Max Slope |∂z/∂x| = ${SciMathEngine.fmt(peakSlope, 2)}",
            statusHindi = "अधिकतम ढाल = ${SciMathEngine.fmt(peakSlope, 2)}",
            metrics = listOf(
                SimMetric("Amplitude (A)", "आयाम (A)", SciMathEngine.fmt(amp, 2), ""),
                SimMetric("Freq (k)", "आवृत्ति (k)", SciMathEngine.fmt(k, 2), ""),
                SimMetric("Half-Period", "अर्ध-आवर्त", SciMathEngine.fmt(upper, 2), "rad"),
                SimMetric("Peak Height", "शीर्ष ऊँचाई", SciMathEngine.fmt(amp, 2), "u")
            ),
            derivation = listOf(
                DerivationStep("Disc Method", "V = π ∫[0→π/k] A² sin²(kx) dx"),
                DerivationStep("Avg sin²(kx) = 1/2", "V = π · A² · (π / 2k)"),
                DerivationStep("Exact Value", "π² · (${SciMathEngine.fmt(amp, 2)})² / (2 × ${SciMathEngine.fmt(k, 2)}) = ${SciMathEngine.fmt(volRev, 2)}")
            )
        )
    }

    private fun computeVectorPlanes(p: Map<String, Float>): ComputedResult {
        val thetaDeg = (p["angle"] ?: 55f).toDouble()
        val rad = thetaDeg * PI / 180.0
        val dot = cos(rad)
        val crossMag = sin(rad)
        return ComputedResult(
            headlineLabelHinglish = "Dihedral Angle (θ)",
            headlineLabelHindi = "समतलों का कोण (θ)",
            headlineValue = "${thetaDeg.roundToInt()}°",
            statusHinglish = if (thetaDeg >= 88.0) "Perpendicular Planes!" else "cos θ = ${SciMathEngine.fmt(dot, 3)}",
            statusHindi = if (thetaDeg >= 88.0) "लंबवत समतल!" else "cos θ = ${SciMathEngine.fmt(dot, 3)}",
            metrics = listOf(
                SimMetric("n̂₁ · n̂₂", "अदिश गुणन (cos θ)", SciMathEngine.fmt(dot, 3), ""),
                SimMetric("|n̂₁ × n̂₂|", "सदिश परिमाण (sin θ)", SciMathEngine.fmt(crossMag, 3), ""),
                SimMetric("Acute Angle", "न्यून कोण", "${thetaDeg.roundToInt()}°", ""),
                SimMetric("Obtuse Angle", "अधिक कोण", "${(180 - thetaDeg).roundToInt()}°", "")
            ),
            derivation = listOf(
                DerivationStep("Unit Normals", "n̂₁ = (0, 1, 0), n̂₂ = (sin θ, cos θ, 0)"),
                DerivationStep("Dot Product", "cos θ = n̂₁ · n̂₂ = ${SciMathEngine.fmt(dot, 3)}"),
                DerivationStep("Line Vector", "d = n̂₁ × n̂₂ = (0, 0, −sin θ) along Z-axis")
            )
        )
    }

    private fun computeConic(p: Map<String, Float>): ComputedResult {
        val e = (p["ecc"] ?: 0.7f).toDouble()
        val (nameEn, nameHi) = when {
            e < 0.05 -> "Circle (वृत्त)" to "वृत्त (Circle)"
            e < 0.96 -> "Ellipse (दीर्घवृत्त)" to "दीर्घवृत्त (Ellipse)"
            e <= 1.04 -> "Parabola (परवलय)" to "परवलय (Parabola)"
            else -> "Hyperbola (अतिपरवलय)" to "अतिपरवलय (Hyperbola)"
        }
        val bRatio = if (e < 0.99) kotlin.math.sqrt(1.0 - e * e) else kotlin.math.sqrt(abs(e * e - 1.0))
        return ComputedResult(
            headlineLabelHinglish = "Conic Locus Type",
            headlineLabelHindi = "शांकव वक्र प्रकार",
            headlineValue = nameEn,
            statusHinglish = "e = ${SciMathEngine.fmt(e, 2)} (PF / PM)",
            statusHindi = "$nameHi • e = ${SciMathEngine.fmt(e, 2)}",
            metrics = listOf(
                SimMetric("Eccentricity (e)", "उत्केंद्रता (e)", SciMathEngine.fmt(e, 2), ""),
                SimMetric("Ratio √|1−e²|", "अनुपात b/a", SciMathEngine.fmt(bRatio, 2), ""),
                SimMetric("Latus Rectum", "नाभिलंब जीवा", if (e < 0.05) "2a" else "2b²/a", ""),
                SimMetric("Directrix", "नियता दूरी", if (e < 0.05) "∞" else "a/e", "")
            ),
            derivation = listOf(
                DerivationStep("Locus Definition", "Distance to Focus / Distance to Directrix = e"),
                DerivationStep("Polar Equation", "r = l / (1 + ${SciMathEngine.fmt(e, 2)} cos θ)"),
                DerivationStep("Classification", "e = ${SciMathEngine.fmt(e, 2)} → $nameEn")
            )
        )
    }

    private fun computeComplex(p: Map<String, Float>): ComputedResult {
        val r = (p["r"] ?: 1.05f).toDouble()
        val thetaDeg = (p["theta"] ?: 45f).toDouble()
        val n = (p["n"] ?: 5f).roundToInt().coerceIn(1, 8)
        val rN = r.pow(n)
        val totalDeg = (thetaDeg * n) % 360.0
        val totalRad = totalDeg * PI / 180.0
        val re = rN * cos(totalRad)
        val im = rN * sin(totalRad)
        return ComputedResult(
            headlineLabelHinglish = "De Moivre z^$n",
            headlineLabelHindi = "डि-मॉइवर परिणाम z^$n",
            headlineValue = "${SciMathEngine.fmt(re, 2)} ${if (im >= 0) "+" else "−"} ${SciMathEngine.fmt(abs(im), 2)}i",
            statusHinglish = "|z^$n| = ${SciMathEngine.fmt(rN, 2)} ∠ ${totalDeg.roundToInt()}°",
            statusHindi = "|z^$n| = ${SciMathEngine.fmt(rN, 2)} ∠ ${totalDeg.roundToInt()}°",
            metrics = listOf(
                SimMetric("Modulus |zⁿ|", "मापांक |zⁿ|", SciMathEngine.fmt(rN, 2), ""),
                SimMetric("Arg (nθ)", "कोणांक (nθ)", "${totalDeg.roundToInt()}°", ""),
                SimMetric("Real Part", "वास्तविक भाग", SciMathEngine.fmt(re, 2), ""),
                SimMetric("Imag Part", "काल्पनिक भाग", SciMathEngine.fmt(im, 2), "i")
            ),
            derivation = listOf(
                DerivationStep("Polar Form", "z = ${SciMathEngine.fmt(r, 2)} · e^(i·${thetaDeg.roundToInt()}°)"),
                DerivationStep("De Moivre Rule", "z^$n = r^$n ∠ (${n}×${thetaDeg.roundToInt()}°)"),
                DerivationStep("Cartesian", "${SciMathEngine.fmt(rN, 2)}(cos ${totalDeg.roundToInt()}° + i sin ${totalDeg.roundToInt()}°)")
            )
        )
    }

    private fun computeRollingSlip(p: Map<String, Float>, g: Double): ComputedResult {
        val v0 = (p["v0"] ?: 12f).toDouble()
        val w0R = (p["w0R"] ?: 4f).toDouble()
        val mu = (p["mu"] ?: 0.3f).toDouble()
        // Solid cylinder/disc k = 0.5 => v_pure = (v0 + 0.5*w0R) / 1.5
        val k = 0.5
        val vPure = (v0 + k * w0R) / (1.0 + k)
        val tSlip = abs(v0 - w0R) / (mu * g * (1.0 + 1.0 / k)).coerceAtLeast(0.01)
        val slipDir = when {
            v0 > w0R + 0.2 -> "Forward Slip (Friction ←)"
            w0R > v0 + 0.2 -> "Backward Slip (Friction →)"
            else -> "Pure Rolling (v = ωR)"
        }
        return ComputedResult(
            headlineLabelHinglish = "Pure Rolling Speed",
            headlineLabelHindi = "शुद्ध लोटनिक वेग (v)",
            headlineValue = "${SciMathEngine.fmt(vPure, 2)} m/s",
            statusHinglish = slipDir,
            statusHindi = slipDir,
            metrics = listOf(
                SimMetric("Transition Time", "संक्रमण समय (t)", SciMathEngine.fmt(tSlip, 2), "s"),
                SimMetric("Initial Slip", "प्रारंभिक फिसलन", SciMathEngine.fmt(v0 - w0R, 1), "m/s"),
                SimMetric("Shape Factor k", "आकार गुणांक k", "0.50", "disc"),
                SimMetric("Friction a_f", "घर्षण मंदन", SciMathEngine.fmt(mu * g, 2), "m/s²")
            ),
            derivation = listOf(
                DerivationStep("Conservation of L", "mv₀R + Iω₀ = mvR + I(v/R)"),
                DerivationStep("Solid Disc (I = ½mR²)", "v = (v₀ + ½ω₀R) / 1.5 = ${SciMathEngine.fmt(vPure, 2)} m/s"),
                DerivationStep("Slip Duration", "t = |v₀ − ω₀R| / (3μg) = ${SciMathEngine.fmt(tSlip, 2)} s")
            )
        )
    }

    private fun computeNewman(p: Map<String, Float>): ComputedResult {
        val deg = ((p["dihedral"] ?: 60f) % 360f).toDouble()
        // Smooth torsional potential for ethane/butane: max at 0, 120, 240; min at 60, 180, 300
        val energyKj = 6.25 * (1.0 + cos(3.0 * deg * PI / 180.0))
        val isEclipsed = energyKj > 9.0
        val stateEn = when {
            abs(deg - 180.0) < 20.0 -> "Anti-Staggered (Most Stable)"
            isEclipsed -> "Eclipsed (Max Strain!)"
            else -> "Gauche / Staggered (Stable)"
        }
        val stateHi = when {
            abs(deg - 180.0) < 20.0 -> "एंटाई-स्टैगर्ड (सर्वाधिक स्थायी)"
            isEclipsed -> "एक्लिप्सड (अधिकतम तनाव!)"
            else -> "गॉश / स्टैगर्ड (स्थायी)"
        }
        return ComputedResult(
            headlineLabelHinglish = "Torsional Strain Energy",
            headlineLabelHindi = "ऐंठन तनाव ऊर्जा",
            headlineValue = "${SciMathEngine.fmt(energyKj, 2)} kJ/mol",
            statusHinglish = stateEn,
            statusHindi = stateHi,
            metrics = listOf(
                SimMetric("Dihedral (θ)", "द्विफलक कोण", "${deg.roundToInt()}°", ""),
                SimMetric("Conformer", "संरूपण", if (isEclipsed) "Eclipsed" else "Staggered", ""),
                SimMetric("Barrier Max", "ऊर्जा अवरोध", "12.5", "kJ/mol"),
                SimMetric("Stability", "स्थायित्व", if (isEclipsed) "Low" else "High", "")
            ),
            derivation = listOf(
                DerivationStep("Torsion Curve", "E(θ) = 6.25 × (1 + cos 3θ) kJ/mol"),
                DerivationStep("At θ = ${deg.roundToInt()}°", "E = ${SciMathEngine.fmt(energyKj, 2)} kJ/mol"),
                DerivationStep("MS Chouhan Rule", "Anti (180°) < Gauche (60°) < Eclipsed (0°)")
            )
        )
    }
}
