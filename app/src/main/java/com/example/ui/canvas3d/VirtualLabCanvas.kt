package com.example.ui.canvas3d

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.model.BioOrgan
import com.example.model.FlameSalt
import com.example.ui.theme.BiologyCoral
import com.example.ui.theme.ChemistryEmerald
import com.example.ui.theme.DangerRed
import com.example.ui.theme.LuxuryGold
import com.example.ui.theme.PhysicsCyan
import com.example.ui.theme.QuantumViolet
import com.example.ui.theme.TextSecondary
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

// ---------- 1. PHYSICS 3D SANDBOX ----------
fun DrawScope.drawPhysicsSandbox3D(
    cam: Camera3D,
    enableSpring: Boolean,
    enablePendulum: Boolean,
    enableCharge: Boolean,
    springK: Float,
    pendulumL: Float,
    progress: Float,
    g: Double
) {
    drawGridFloor3D(cam, yLevel = -1.25f, extent = 3.0f, step = 0.75f, color = Color(0xFF282D40))
    val t = progress * 6.283f

    if (enableSpring) {
        val omega = sqrt((springK / 2f).toDouble()).toFloat()
        val ext = sin(t * omega * 0.45f) * 0.55f
        val anchor = Vec3(-1.45f, 1.35f, 0f)
        val blockPos = Vec3(-1.45f, -0.05f + ext, 0f)
        // Coil zigzag spring
        var prev = cam.project(anchor, size.width, size.height).screen
        val coils = 8
        for (i in 1..coils) {
            val frac = i.toFloat() / coils
            val xOff = if (i == coils) 0f else if (i % 2 == 0) 0.18f else -0.18f
            val pt = cam.project(Vec3(-1.45f + xOff, anchor.y + (blockPos.y - anchor.y) * frac, 0f), size.width, size.height).screen
            drawLine(LuxuryGold, prev, pt, 4.5f, cap = StrokeCap.Round)
            prev = pt
        }
        val bP = cam.project(blockPos, size.width, size.height)
        drawShadedSphere(bP.screen, 26f * cam.zoom.coerceIn(0.8f, 1.3f), LuxuryGold, glow = true, label = "k")
    }

    if (enablePendulum) {
        val omegaP = sqrt((g / pendulumL.coerceAtLeast(0.4f))).toFloat()
        val ang = sin(t * omegaP * 0.35f) * 0.58f
        val len3D = 1.4f + pendulumL * 0.45f
        val pivot = Vec3(0.15f, 1.5f, 0f)
        val bob = Vec3(pivot.x + len3D * sin(ang), pivot.y - len3D * cos(ang), 0f)
        drawBond3D(cam, pivot, bob, Color(0xFFCBD5E1), 4f)
        val pB = cam.project(bob, size.width, size.height)
        drawShadedSphere(pB.screen, 24f * cam.zoom.coerceIn(0.8f, 1.3f), PhysicsCyan, glow = true, label = "L")
    }

    if (enableCharge) {
        val c1 = Vec3(1.55f, 0.35f + sin(t) * 0.25f, 0f)
        val c2 = Vec3(1.55f, -0.55f - sin(t) * 0.25f, 0f)
        drawBond3D(cam, c1, c2, ChemistryEmerald, 3.5f, dashed = true)
        val p1 = cam.project(c1, size.width, size.height)
        val p2 = cam.project(c2, size.width, size.height)
        drawShadedSphere(p1.screen, 20f * cam.zoom.coerceIn(0.8f, 1.3f), DangerRed, glow = true, label = "+")
        drawShadedSphere(p2.screen, 20f * cam.zoom.coerceIn(0.8f, 1.3f), QuantumViolet, glow = true, label = "−")
    }
}

// ---------- 2. CHEMISTRY WORKBENCH (BUNSEN BURNER + FLAME TEST) ----------
fun DrawScope.drawChemistryWorkbench(
    salt: FlameSalt,
    tempC: Float,
    progress: Float
) {
    val cx = size.width / 2f
    val baseY = size.height - 46f
    val heatNorm = ((tempC - 25f) / 1175f).coerceIn(0f, 1f)
    val flameCol = Color(salt.flameHex)

    // Metallic Bunsen Burner base & barrel
    drawRoundRect(Color(0xFF282D40), Offset(cx - 56f, baseY), androidx.compose.ui.geometry.Size(112f, 22f), androidx.compose.ui.geometry.CornerRadius(10f, 10f))
    drawRoundRect(Color(0xFF475569), Offset(cx - 14f, baseY - 102f), androidx.compose.ui.geometry.Size(28f, 106f), androidx.compose.ui.geometry.CornerRadius(6f, 6f))

    // Animated flame cone (grows with tempC!)
    val flicker = sin(progress * 28f) * 8f
    val flameH = 48f + heatNorm * 125f + flicker
    val flameW = 24f + heatNorm * 32f
    val flameCenter = Offset(cx, baseY - 102f - flameH * 0.45f)

    // Radial flame glow halo
    drawCircle(
        brush = Brush.radialGradient(
            listOf(flameCol.copy(alpha = 0.55f * (0.35f + heatNorm * 0.65f)), Color.Transparent),
            center = flameCenter,
            radius = flameH * 1.15f
        ),
        radius = flameH * 1.15f,
        center = flameCenter
    )
    val outer = Path().apply {
        moveTo(cx - flameW, baseY - 100f)
        quadraticTo(cx - flameW * 0.8f, baseY - 102f - flameH * 0.65f, cx + flicker * 0.35f, baseY - 102f - flameH)
        quadraticTo(cx + flameW * 0.8f, baseY - 102f - flameH * 0.65f, cx + flameW, baseY - 100f)
        close()
    }
    drawPath(outer, flameCol.copy(alpha = 0.88f))
    val core = Path().apply {
        moveTo(cx - flameW * 0.4f, baseY - 100f)
        quadraticTo(cx, baseY - 102f - flameH * 0.52f, cx + flameW * 0.4f, baseY - 100f)
        close()
    }
    drawPath(core, Color.White.copy(alpha = 0.82f))

    // Nichrome wire loop holding salt crystal
    drawLine(Color(0xFF94A3B8), Offset(cx + 125f, baseY - 120f), Offset(cx + 4f, baseY - 148f), 4f)
    drawCircle(flameCol, 8f, Offset(cx, baseY - 148f))

    // Rising glowing spark particles at high temperature
    if (tempC > 250f) {
        for (i in 0..8) {
            val cyP = (baseY - 148f) - ((progress * 2.2f + i * 0.13f) % 1f) * 140f
            val cxP = cx + sin(progress * 10f + i * 2.1f) * 28f
            drawCircle(flameCol.copy(alpha = 0.7f), 3.5f, Offset(cxP, cyP))
        }
    }

    drawLabel("${salt.symbol} • ${salt.colorDescEn} (${salt.wavelengthNm} nm)", Offset(cx, 38f), flameCol, 21f, bold = true, center = true, withBg = true)
    drawLabel("T = ${tempC.toInt()}°C", Offset(cx, 72f), TextSecondary, 19f, center = true)
}

// ---------- 3. BIOLOGY 3D MICROSCOPE (ORGAN -> CELL -> MOLECULAR) ----------
fun DrawScope.drawBioMicroscope(
    organ: BioOrgan,
    zoomLevel: Float, // 0..1: 0=Organ, 0.35=Tissue, 0.7=Cell, 1.0=Molecular
    progress: Float
) {
    val cx = size.width / 2f
    val cy = size.height / 2f
    val pulse = 1f + sin(progress * 2f * PI.toFloat()) * 0.05f

    // Microscope circular aperture ring
    val apR = minOf(size.width, size.height) * 0.42f
    drawCircle(Color(0xFF0A0D16), apR, Offset(cx, cy))
    drawCircle(LuxuryGold.copy(alpha = 0.75f), apR, Offset(cx, cy), style = Stroke(4f))

    val accent = when (organ) {
        BioOrgan.HEART -> BiologyCoral
        BioOrgan.KIDNEY -> LuxuryGold
        BioOrgan.LEAF -> ChemistryEmerald
    }

    when {
        zoomLevel < 0.33f -> {
            // Whole Organ scale
            val s = (1f + zoomLevel * 1.4f) * pulse
            drawShadedSphere(Offset(cx, cy), 68f * s, accent, glow = true)
            drawLabel(
                when (organ) {
                    BioOrgan.HEART -> "1× ORGAN: Heart (Myocardium)"
                    BioOrgan.KIDNEY -> "1× ORGAN: Kidney (Renal Cortex)"
                    BioOrgan.LEAF -> "1× ORGAN: Leaf (Mesophyll)"
                },
                Offset(cx, size.height - 26f), accent, 19f, bold = true, center = true, withBg = true
            )
        }
        zoomLevel < 0.66f -> {
            // Tissue layer grid
            for (r in -1..1) {
                for (c in -1..1) {
                    val ox = cx + c * 62f
                    val oy = cy + r * 54f
                    drawShadedSphere(Offset(ox, oy), 26f * pulse, accent.copy(alpha = 0.8f))
                    drawCircle(Color.White.copy(alpha = 0.4f), 6f, Offset(ox, oy))
                }
            }
            drawLabel("40× TISSUE LEVEL", Offset(cx, size.height - 26f), accent, 19f, bold = true, center = true, withBg = true)
        }
        zoomLevel < 0.85f -> {
            // Single Eukaryotic Cell view
            drawCircle(accent.copy(alpha = 0.2f), 96f, Offset(cx, cy))
            drawCircle(accent, 96f, Offset(cx, cy), style = Stroke(5f))
            drawShadedSphere(Offset(cx - 12f, cy), 34f * pulse, QuantumViolet, glow = true, label = "Nucleus")
            drawShadedSphere(Offset(cx + 46f, cy - 36f), 14f, LuxuryGold, label = "ATP")
            drawShadedSphere(Offset(cx + 44f, cy + 40f), 16f, PhysicsCyan)
            drawLabel("400× CELLULAR LEVEL", Offset(cx, size.height - 26f), PhysicsCyan, 19f, bold = true, center = true, withBg = true)
        }
        else -> {
            // Molecular double helix / ATP ion channel scale
            for (i in 0..10) {
                val y = cy - 90f + i * 18f
                val xOff = sin(progress * 6.28f + i * 0.65f) * 48f
                drawLine(LuxuryGold.copy(alpha = 0.7f), Offset(cx - xOff, y), Offset(cx + xOff, y), 4f)
                drawShadedSphere(Offset(cx - xOff, y), 8f, PhysicsCyan, glow = true)
                drawShadedSphere(Offset(cx + xOff, y), 8f, ChemistryEmerald, glow = true)
            }
            drawLabel("10,000× MOLECULAR LEVEL (DNA / ATP)", Offset(cx, size.height - 26f), ChemistryEmerald, 18f, bold = true, center = true, withBg = true)
        }
    }
}
