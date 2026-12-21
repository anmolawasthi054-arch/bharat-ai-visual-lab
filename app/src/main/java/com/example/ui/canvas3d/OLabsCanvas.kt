package com.example.ui.canvas3d

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.model.FlameSalt
import com.example.ui.theme.BiologyAmber
import com.example.ui.theme.ChemistryEmerald
import com.example.ui.theme.DangerRed
import com.example.ui.theme.LuxuryGold
import com.example.ui.theme.PhysicsCyan
import com.example.ui.theme.QuantumViolet
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VerifiedMint
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

// ---------- 1. TITRATION 3D (BURETTE + CONICAL FLASK + OVERSHOOT ERROR) ----------
fun DrawScope.drawTitrationLab(
    titrantMl: Float, // 0..35 mL, endpoint ~ 20.0 mL
    mistakeOvershoot: Boolean,
    progress: Float
) {
    val cx = size.width / 2f
    val baseY = size.height - 34f
    val isOvershot = mistakeOvershoot || titrantMl > 21.5f
    val isEndPoint = !isOvershot && titrantMl in 19.2f..21.5f

    // Lab stand & clamp
    drawLine(Color(0xFF475569), Offset(cx - 115f, baseY), Offset(cx - 115f, 38f), 8f, StrokeCap.Round)
    drawLine(Color(0xFF475569), Offset(cx - 145f, baseY), Offset(cx + 95f, baseY), 10f, StrokeCap.Round)
    drawLine(Color(0xFF64748B), Offset(cx - 115f, 118f), Offset(cx - 18f, 118f), 6f)

    // Burette glass tube
    drawRoundRect(
        color = Color(0xFFCBD5E1).copy(alpha = 0.25f),
        topLeft = Offset(cx - 16f, 34f),
        size = Size(32f, 180f),
        cornerRadius = CornerRadius(6f, 6f)
    )
    drawRoundRect(
        color = Color(0xFF94A3B8),
        topLeft = Offset(cx - 16f, 34f),
        size = Size(32f, 180f),
        cornerRadius = CornerRadius(6f, 6f),
        style = Stroke(2.5f)
    )
    // Burette liquid remaining
    val fracUsed = (titrantMl / 35f).coerceIn(0f, 1f)
    val liqTop = 44f + fracUsed * 150f
    drawRect(
        color = PhysicsCyan.copy(alpha = 0.65f),
        topLeft = Offset(cx - 13f, liqTop),
        size = Size(26f, (206f - liqTop).coerceAtLeast(8f))
    )
    // Graduations
    for (i in 0..8) {
        val gy = 48f + i * 19f
        drawLine(Color.White.copy(alpha = 0.5f), Offset(cx - 14f, gy), Offset(cx - 4f, gy), 1.5f)
    }
    // Nozzle tip + falling drop
    drawLine(Color(0xFFCBD5E1), Offset(cx - 6f, 214f), Offset(cx - 2f, 240f), 3f)
    drawLine(Color(0xFFCBD5E1), Offset(cx + 6f, 214f), Offset(cx + 2f, 240f), 3f)
    val dropY = 240f + ((progress * 3.5f) % 1f) * 90f
    drawCircle(PhysicsCyan, if (isOvershot) 7.5f else 5f, Offset(cx, dropY))

    // Conical Flask
    val flaskColor = when {
        isOvershot -> Color(0xFFEC4899).copy(alpha = 0.88f) // deep magenta overshoot!
        isEndPoint -> Color(0xFFF9A8D4).copy(alpha = 0.78f) // faint baby pink
        else -> Color(0xFFBAE6FD).copy(alpha = 0.28f) // colorless indicator
    }
    val flask = Path().apply {
        moveTo(cx - 22f, baseY - 120f)
        lineTo(cx + 22f, baseY - 120f)
        lineTo(cx + 76f, baseY - 12f)
        lineTo(cx - 76f, baseY - 12f)
        close()
    }
    val liqPath = Path().apply {
        moveTo(cx - 44f, baseY - 70f)
        lineTo(cx + 44f, baseY - 70f)
        lineTo(cx + 73f, baseY - 14f)
        lineTo(cx - 73f, baseY - 14f)
        close()
    }
    drawPath(liqPath, flaskColor)
    drawPath(flask, Color(0xFFE2E8F0).copy(alpha = 0.75f), style = Stroke(3.5f))

    // Dramatic splash / fume rings on overshoot mistake
    if (isOvershot) {
        for (i in 0..4) {
            val fy = baseY - 125f - ((progress * 1.8f + i * 0.22f) % 1f) * 85f
            val fx = cx + sin(progress * 9f + i * 1.7f) * 38f
            drawCircle(DangerRed.copy(alpha = 0.35f), 14f + i * 3f, Offset(fx, fy))
        }
        drawLabel("OVERSHOT! Deep Magenta (${titrantMl.toInt()} mL)", Offset(cx, 26f), DangerRed, 19f, bold = true, center = true, withBg = true)
    } else if (isEndPoint) {
        drawLabel("PERFECT END POINT ✓ (${String.format("%.1f", titrantMl)} mL)", Offset(cx, 26f), VerifiedMint, 19f, bold = true, center = true, withBg = true)
    } else {
        drawLabel("Titration • V = ${String.format("%.1f", titrantMl)} mL (Target 20.0 mL)", Offset(cx, 26f), PhysicsCyan, 18f, center = true, withBg = true)
    }
}

// ---------- 2. SALT ANALYSIS & OVERHEATING TOXIC FUMES ERROR ----------
fun DrawScope.drawSaltAnalysisLab(
    salt: FlameSalt,
    tempC: Float,
    mistakeOverheat: Boolean,
    progress: Float
) {
    val activeTemp = if (mistakeOverheat) maxOf(tempC, 1140f) else tempC
    drawChemistryWorkbench(salt, activeTemp, progress)

    if (activeTemp > 1040f || mistakeOverheat) {
        val cx = size.width / 2f
        val baseY = size.height - 46f
        // Dense toxic brown NO2 / NH4Cl fumes billowing out!
        for (i in 0..10) {
            val frac = (progress * 1.5f + i * 0.11f) % 1f
            val fx = cx + sin(frac * 9f + i * 2.1f) * (24f + frac * 68f)
            val fy = baseY - 175f - frac * 170f
            val fumeColor = if (i % 2 == 0) Color(0xFFB45309) else Color(0xFF94A3B8)
            drawCircle(fumeColor.copy(alpha = (1f - frac) * 0.55f), 20f + frac * 34f, Offset(fx, fy))
        }
        drawLabel("⚠ OVERHEAT FUMES! NO₂ / Toxic Gas", Offset(cx, size.height - 18f), DangerRed, 18f, bold = true, center = true, withBg = true)
    }
}

// ---------- 3. SCREW GAUGE / VERNIER (OVER-TIGHTENING & ZERO ERROR) ----------
fun DrawScope.drawScrewGaugeLab(
    readingMm: Float, // 0..10 mm
    mistakeOvertight: Boolean,
    progress: Float
) {
    val cy = size.height / 2f + 12f
    val leftX = size.width * 0.14f
    val gapPx = (34f + readingMm * 14f).coerceAtMost(size.width * 0.34f)
    val crush = if (mistakeOvertight) sin(progress * 16f) * 3f + 9f else 0f

    // U-frame body
    drawArc(
        color = Color(0xFF64748B),
        startAngle = 90f,
        sweepAngle = 180f,
        useCenter = false,
        topLeft = Offset(leftX - 42f, cy - 110f),
        size = Size(125f, 220f),
        style = Stroke(18f, cap = StrokeCap.Round)
    )
    // Anvil
    drawRoundRect(Color(0xFFCBD5E1), Offset(leftX + 18f, cy - 16f), Size(28f, 32f), CornerRadius(4f, 4f))

    // Wire specimen (deformed red oval if over-tightened!)
    val wireColor = if (mistakeOvertight) DangerRed else LuxuryGold
    val wireW = (gapPx - 2f).coerceAtLeast(18f) - crush
    val wireH = 38f + crush * 1.4f
    drawOval(
        color = wireColor,
        topLeft = Offset(leftX + 46f, cy - wireH / 2f),
        size = Size(wireW.coerceAtLeast(10f), wireH)
    )
    if (mistakeOvertight) {
        drawCircle(
            brush = Brush.radialGradient(listOf(DangerRed.copy(alpha = 0.45f), Color.Transparent), Offset(leftX + 46f + wireW / 2f, cy), 68f),
            radius = 68f,
            center = Offset(leftX + 46f + wireW / 2f, cy)
        )
    }

    // Spindle + Main Sleeve + Thimble
    val spStart = leftX + 46f + wireW.coerceAtLeast(10f)
    drawRect(Color(0xFFE2E8F0), Offset(spStart, cy - 12f), Size(70f, 24f))
    val sleeveX = spStart + 44f
    drawRoundRect(Color(0xFF334155), Offset(sleeveX, cy - 28f), Size(145f, 56f), CornerRadius(8f, 8f))
    drawLine(Color.White, Offset(sleeveX + 6f, cy), Offset(sleeveX + 140f, cy), 2.5f)
    for (i in 0..9) {
        val tx = sleeveX + 10f + i * 13f
        drawLine(Color.White, Offset(tx, cy - 12f), Offset(tx, cy + 4f), 2f)
    }
    // Rotating thimble
    val thX = sleeveX + 76f
    drawRoundRect(
        color = if (mistakeOvertight) DangerRed.copy(alpha = 0.85f) else PhysicsCyan.copy(alpha = 0.72f),
        topLeft = Offset(thX, cy - 42f),
        size = Size(92f, 84f),
        cornerRadius = CornerRadius(12f, 12f)
    )
    // Ratchet knob
    drawRoundRect(LuxuryGold, Offset(thX + 92f, cy - 20f), Size(32f, 40f), CornerRadius(8f, 8f))

    val displayMm = if (mistakeOvertight) readingMm - 0.34f else readingMm
    drawLabel(
        text = if (mistakeOvertight) "⚠ CRUSHED! Zero/Ratchet Error (${String.format("%.2f", displayMm)} mm)"
        else "Screw Gauge • d = ${String.format("%.2f", displayMm)} mm (LC = 0.01 mm)",
        position = Offset(size.width / 2f, 34f),
        color = if (mistakeOvertight) DangerRed else PhysicsCyan,
        textSizePx = 19f,
        bold = true,
        center = true,
        withBg = true
    )
}

// ---------- 4. METRE BRIDGE (WHEATSTONE + VOLTMETER-IN-SERIES ERROR) ----------
fun DrawScope.drawMetreBridgeLab(
    jockeyPosCm: Float, // 0..100 cm
    mistakeSeriesMeter: Boolean,
    progress: Float
) {
    val leftX = 56f
    val rightX = size.width - 56f
    val wireY = size.height * 0.68f
    val wireLen = rightX - leftX

    // Wooden board & brass L-strips
    drawRoundRect(Color(0xFF1F2438), Offset(28f, wireY - 125f), Size(size.width - 56f, 175f), CornerRadius(18f, 18f))
    drawLine(LuxuryGold, Offset(leftX, wireY - 96f), Offset(leftX + wireLen * 0.32f, wireY - 96f), 10f)
    drawLine(LuxuryGold, Offset(rightX - wireLen * 0.32f, wireY - 96f), Offset(rightX, wireY - 96f), 10f)
    // Resistor R & S boxes
    drawRoundRect(ChemistryEmerald.copy(alpha = 0.85f), Offset(leftX + wireLen * 0.12f, wireY - 114f), Size(54f, 36f), CornerRadius(8f, 8f))
    drawRoundRect(BiologyAmber.copy(alpha = 0.85f), Offset(rightX - wireLen * 0.12f - 54f, wireY - 114f), Size(54f, 36f), CornerRadius(8f, 8f))

    // 100 cm Manganin wire (glows red if high-current / wrong connection!)
    val wireColor = if (mistakeSeriesMeter) DangerRed else Color(0xFFCBD5E1)
    drawLine(wireColor, Offset(leftX, wireY), Offset(rightX, wireY), if (mistakeSeriesMeter) 7f else 4.5f)
    if (mistakeSeriesMeter) {
        drawLine(DangerRed.copy(alpha = 0.4f), Offset(leftX, wireY), Offset(rightX, wireY), 22f)
    }

    // Jockey sliding along wire
    val jx = leftX + (jockeyPosCm / 100f).coerceIn(0f, 1f) * wireLen
    drawLine(PhysicsCyan, Offset(size.width / 2f, wireY - 96f), Offset(jx, wireY), 3.5f)
    drawCircle(PhysicsCyan, 10f, Offset(jx, wireY))

    // Galvanometer dial at top center
    val gCenter = Offset(size.width / 2f, 84f)
    drawCircle(Color(0xFF0F172A), 42f, gCenter)
    drawCircle(if (mistakeSeriesMeter) DangerRed else VerifiedMint, 42f, gCenter, style = Stroke(4f))
    val offsetBalance = (jockeyPosCm - 50f) / 50f
    val needleAngle = if (mistakeSeriesMeter) -PI.toFloat() / 2f else (-PI.toFloat() / 2f + offsetBalance * 0.9f)
    drawLine(
        color = if (mistakeSeriesMeter) DangerRed else LuxuryGold,
        start = gCenter,
        end = Offset(gCenter.x + cos(needleAngle) * 32f, gCenter.y + sin(needleAngle) * 32f),
        strokeWidth = 4f,
        cap = StrokeCap.Round
    )

    // Sparks on series-voltmeter mistake
    if (mistakeSeriesMeter) {
        for (i in 0..5) {
            val sa = progress * 14f + i * 1.1f
            drawLine(
                LuxuryGold,
                Offset(jx, wireY),
                Offset(jx + cos(sa) * 26f, wireY + sin(sa) * 26f),
                3f
            )
        }
        drawLabel("⚠ ZERO DEFLECTION! Voltmeter in Series!", Offset(size.width / 2f, size.height - 20f), DangerRed, 18f, bold = true, center = true, withBg = true)
    } else {
        val ratio = jockeyPosCm / (100f - jockeyPosCm).coerceAtLeast(1f)
        drawLabel("Bridge Balance l = ${jockeyPosCm.toInt()} cm • R/X = ${String.format("%.2f", ratio)}", Offset(size.width / 2f, size.height - 20f), VerifiedMint, 18f, bold = true, center = true, withBg = true)
    }
}

// ---------- 5. RAY OPTICS BENCH (VIRTUAL IMAGE / PARALLAX ERROR) ----------
fun DrawScope.drawRayOpticsBenchLab(
    objectU: Float, // 8..60 cm, f = 20 cm
    mistakeInsideFocus: Boolean,
    progress: Float
) {
    val f = 20f
    val u = if (mistakeInsideFocus) 12f else objectU
    val cx = size.width / 2f
    val axisY = size.height * 0.56f
    val pxPerCm = (size.width * 0.42f) / 60f

    // Optical bench rail & principal axis
    drawLine(Color(0xFF475569), Offset(24f, axisY + 95f), Offset(size.width - 24f, axisY + 95f), 10f)
    drawLine(Color(0xFF64748B), Offset(24f, axisY), Offset(size.width - 24f, axisY), 2f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f)))

    // Convex Lens at center
    val lensPath = Path().apply {
        moveTo(cx, axisY - 82f)
        quadraticTo(cx + 22f, axisY, cx, axisY + 82f)
        quadraticTo(cx - 22f, axisY, cx, axisY - 82f)
        close()
    }
    drawPath(lensPath, PhysicsCyan.copy(alpha = 0.25f))
    drawPath(lensPath, PhysicsCyan, style = Stroke(3.5f))

    // Focus markers
    drawCircle(LuxuryGold, 5f, Offset(cx - f * pxPerCm, axisY))
    drawCircle(LuxuryGold, 5f, Offset(cx + f * pxPerCm, axisY))

    // Object arrow (left)
    val objX = cx - u * pxPerCm
    drawLine(BiologyAmber, Offset(objX, axisY), Offset(objX, axisY - 52f), 5f, StrokeCap.Round)
    drawCircle(BiologyAmber, 6f, Offset(objX, axisY - 52f))

    if (u <= f) {
        // Diverging rays -> NO REAL IMAGE on screen!
        drawLine(LuxuryGold, Offset(objX, axisY - 52f), Offset(cx, axisY - 52f), 3f)
        drawLine(LuxuryGold, Offset(cx, axisY - 52f), Offset(size.width - 30f, axisY - 22f + (f - u) * 2f), 3f)
        drawLine(QuantumViolet.copy(alpha = 0.8f), Offset(objX, axisY - 52f), Offset(size.width - 30f, axisY + 14f), 3f)
        // Virtual ghost image behind object
        val vVirtualX = (cx - 1.55f * u * pxPerCm).coerceAtLeast(36f)
        drawLine(DangerRed.copy(alpha = 0.5f + 0.3f * sin(progress * 8f)), Offset(vVirtualX, axisY), Offset(vVirtualX, axisY - 86f), 4f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f)))
        drawLabel("⚠ u < f! No Real Image on Screen (Virtual Erect)", Offset(cx, 32f), DangerRed, 18f, bold = true, center = true, withBg = true)
    } else {
        val v = (1f / ((1f / f) - (1f / u))).coerceIn(10f, 62f)
        val imgX = cx + v * pxPerCm
        val imgH = (52f * (v / u)).coerceIn(22f, 92f)
        drawLine(LuxuryGold, Offset(objX, axisY - 52f), Offset(cx, axisY - 52f), 3f)
        drawLine(LuxuryGold, Offset(cx, axisY - 52f), Offset(imgX, axisY + imgH), 3f)
        drawLine(ChemistryEmerald, Offset(objX, axisY - 52f), Offset(imgX, axisY + imgH), 3f)
        // Screen & sharp real inverted image
        drawLine(Color(0xFF94A3B8), Offset(imgX, axisY - 72f), Offset(imgX, axisY + 95f), 6f)
        drawLine(VerifiedMint, Offset(imgX, axisY), Offset(imgX, axisY + imgH), 5f, StrokeCap.Round)
        drawLabel("Sharp Real Image • u=${u.toInt()} cm, v=${String.format("%.1f", v)} cm", Offset(cx, 32f), VerifiedMint, 18f, bold = true, center = true, withBg = true)
    }
}

// ---------- 6. HISTOLOGY SLIDE MICROSCOPE (CRACKED SLIDE / DEFOCUS ERROR) ----------
fun DrawScope.drawHistologySlideLab(
    zoomLevel: Float,
    mistakeCrashLens: Boolean,
    progress: Float
) {
    val cx = size.width / 2f
    val cy = size.height / 2f
    val apR = minOf(size.width, size.height) * 0.42f
    drawBioMicroscope(com.example.model.BioOrgan.HEART, zoomLevel, progress)

    if (mistakeCrashLens) {
        // Dramatic cracked coverslip fracture overlay!
        drawCircle(Color(0xFFCBD5E1).copy(alpha = 0.25f), apR, Offset(cx, cy))
        val crackCenter = Offset(cx + 12f, cy - 8f)
        for (i in 0..6) {
            val ang = i * 0.92f + 0.3f
            val len = apR * (0.65f + (i % 2) * 0.28f)
            drawLine(
                color = Color.White.copy(alpha = 0.85f),
                start = crackCenter,
                end = Offset(crackCenter.x + cos(ang) * len, crackCenter.y + sin(ang) * len),
                strokeWidth = 3f
            )
        }
        drawLabel("⚠ LENS CRASHED! Slide Cracked (No Coverslip)", Offset(cx, 30f), DangerRed, 18f, bold = true, center = true, withBg = true)
    }
}
