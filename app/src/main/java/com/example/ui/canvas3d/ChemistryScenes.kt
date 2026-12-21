package com.example.ui.canvas3d

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.engine.SciMathEngine
import com.example.model.LabReaction
import com.example.ui.theme.BiologyAmber
import com.example.ui.theme.ChemistryEmerald
import com.example.ui.theme.DangerRed
import com.example.ui.theme.PhysicsCyan
import com.example.ui.theme.QuantumViolet
import com.example.ui.theme.TextSecondary
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

// ---------- 4. SN2 BACKSIDE ATTACK & WALDEN INVERSION ----------
fun DrawScope.drawSn23D(
    cam: Camera3D,
    progress: Float
) {
    val cPos = Vec3(0f, 0f, 0f)
    // X-offset of Hydrogens flips from +0.45 (tetrahedral pointing right) -> 0 (planar TS) -> -0.45 (inverted!)
    val hX = (0.48f - progress * 0.96f)
    val hRadius = 1.12f
    val hPositions = (0..2).map { i ->
        val ang = i * (2.0 * PI / 3.0) + 0.35
        Vec3(hX, (hRadius * cos(ang)).toFloat(), (hRadius * sin(ang)).toFloat())
    }

    // OH- approaches from left (-X), Cl- departs to right (+X)
    val ohX = (-2.6f + progress * 1.45f).coerceAtMost(-1.15f)
    val clX = (1.28f + (progress - 0.15f).coerceAtLeast(0f) * 2.1f)
    val ohPos = Vec3(ohX, 0f, 0f)
    val clPos = Vec3(clX, 0f, 0f)

    // Backside attack guide arrow in early phase
    if (progress < 0.45f) {
        drawArrow3D(cam, ohPos + Vec3(0.32f, 0f, 0f), cPos + Vec3(-0.36f, 0f, 0f), ChemistryEmerald, 5f, "180°", dashed = true)
    }

    val items = mutableListOf<DepthItem>()
    val cProj = cam.project(cPos, size.width, size.height)
    val zScale = cam.zoom.coerceIn(0.75f, 1.4f)

    // C-H bonds
    for (hp in hPositions) {
        val hProj = cam.project(hp, size.width, size.height)
        items.add(LineItem((cProj.depth + hProj.depth) / 2f, cProj.screen, hProj.screen, Color(0xFFB0BEC5), 8f))
        items.add(SphereItem(hProj.depth, hProj.screen, 20f * zScale, Color(0xFFE2E8F0), label = "H"))
    }

    // Forming C...OH partial bond
    val ohProj = cam.project(ohPos, size.width, size.height)
    if (progress > 0.12f) {
        items.add(
            LineItem(
                (cProj.depth + ohProj.depth) / 2f,
                cProj.screen, ohProj.screen,
                ChemistryEmerald.copy(alpha = (progress * 1.5f).coerceAtMost(1f)),
                if (progress > 0.72f) 10f else 6f,
                dashed = progress < 0.72f
            )
        )
    }

    // Breaking C...Cl partial bond
    val clProj = cam.project(clPos, size.width, size.height)
    if (progress < 0.85f) {
        items.add(
            LineItem(
                (cProj.depth + clProj.depth) / 2f,
                cProj.screen, clProj.screen,
                PhysicsCyan.copy(alpha = ((1f - progress) * 1.6f).coerceAtMost(1f)),
                if (progress < 0.30f) 10f else 6f,
                dashed = progress >= 0.30f
            )
        )
    }

    // Central Carbon
    val isTs = progress in 0.40f..0.60f
    items.add(SphereItem(cProj.depth, cProj.screen, 32f * zScale, if (isTs) BiologyAmber else Color(0xFF94A3B8), glow = isTs, label = "C"))
    // OH- Nucleophile
    items.add(SphereItem(ohProj.depth, ohProj.screen, 27f * zScale, ChemistryEmerald, glow = progress < 0.55f, label = "OH"))
    // Cl- Leaving Group
    items.add(SphereItem(clProj.depth, clProj.screen, 30f * zScale, PhysicsCyan, glow = progress > 0.6f, label = "Cl"))

    flushDepthItems(items)

    val phaseTag = when {
        progress < 0.35f -> "180° Backside Attack (HO⁻ → CH₃Cl)"
        progress < 0.65f -> "Transition State: [HO···CH₃···Cl]⁻ (TBP)"
        else -> "Walden Inversion Complete (CH₃OH + Cl⁻)"
    }
    drawLabel(phaseTag, Offset(size.width / 2f, 42f), if (isTs) BiologyAmber else ChemistryEmerald, 23f, bold = true, center = true, withBg = true)
}

fun DrawScope.drawSn22D(progress: Float) {
    // Reaction coordinate energy profile diagram
    val padL = 65f
    val padR = 45f
    val padT = 65f
    val padB = 65f
    val w = size.width - padL - padR
    val h = size.height - padT - padB
    val ox = padL
    val oy = size.height - padB

    drawArrow2D(Offset(ox, oy), Offset(ox + w + 10f, oy), Color(0xFF4B6B94), 4f)
    drawArrow2D(Offset(ox, oy), Offset(ox, padT - 15f), Color(0xFF4B6B94), 4f)
    drawLabel("Energy (E)", Offset(ox + 12f, padT - 20f), TextSecondary, 22f, bold = true)
    drawLabel("Reaction Coordinate →", Offset(ox + w / 2f, oy + 40f), TextSecondary, 22f, center = true)

    val path = Path()
    for (i in 0..60) {
        val xNorm = i / 60f
        // Smooth exothermic bell curve (single concerted step!)
        val e = 0.30f - 0.14f * xNorm + 0.62f * kotlin.math.exp(-((xNorm - 0.5f) * (xNorm - 0.5f)) / 0.045f)
        val px = ox + xNorm * w
        val py = oy - e * h
        if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
    }
    drawPath(path, ChemistryEmerald, style = Stroke(6f, cap = StrokeCap.Round))

    // Current dot moving on curve
    val eNow = 0.30f - 0.14f * progress + 0.62f * kotlin.math.exp(-((progress - 0.5f) * (progress - 0.5f)) / 0.045f)
    val dx = ox + progress * w
    val dy = oy - eNow * h
    drawShadedSphere(Offset(dx, dy), 14f, BiologyAmber, glow = true)

    // Ea marker
    val peakX = ox + 0.5f * w
    val peakY = oy - 0.85f * h
    val rY = oy - 0.30f * h
    drawLine(BiologyAmber.copy(alpha = 0.6f), Offset(peakX, rY), Offset(peakX, peakY), 2.5f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f)))
    drawLabel("TS‡ (Single Step)", Offset(peakX, peakY - 18f), BiologyAmber, 22f, bold = true, center = true, withBg = true)
    drawLabel("CH₃Cl + OH⁻", Offset(ox + 72f, rY - 14f), PhysicsCyan, 20f, bold = true, center = true)
    drawLabel("CH₃OH + Cl⁻", Offset(ox + w - 72f, oy - 0.16f * h + 28f), ChemistryEmerald, 20f, bold = true, center = true)
    drawLabel("Eₐ", Offset(peakX + 20f, (rY + peakY) / 2f), BiologyAmber, 24f, bold = true)
}

// ---------- 5. VSEPR 3D MOLECULAR GEOMETRY ----------
fun DrawScope.drawVsepr3D(
    cam: Camera3D,
    params: Map<String, Float>
) {
    val bp = (params["bp"] ?: 3f).roundToInt().coerceIn(2, 6)
    val lp = (params["lp"] ?: 1f).roundToInt().coerceIn(0, (6 - bp).coerceAtMost(2))
    val info = SciMathEngine.getVseprInfo(bp, lp)

    val bondLen = 1.55f
    val bondDirs = mutableListOf<Vec3>()
    val loneDirs = mutableListOf<Vec3>()

    when (info.stericNumber) {
        2 -> {
            bondDirs.add(Vec3(-bondLen, 0f, 0f))
            bondDirs.add(Vec3(bondLen, 0f, 0f))
        }
        3 -> {
            val all = (0..2).map { i ->
                val a = i * 2.0 * PI / 3.0 - PI / 2.0
                Vec3((bondLen * cos(a)).toFloat(), (bondLen * sin(a)).toFloat(), 0f)
            }
            if (lp == 1) {
                loneDirs.add(all[0] * 0.85f)
                bondDirs.addAll(all.drop(1))
            } else bondDirs.addAll(all)
        }
        4 -> {
            val tet = listOf(
                Vec3(0f, 1f, 0f),
                Vec3(0.9428f, -0.3333f, 0f),
                Vec3(-0.4714f, -0.3333f, 0.8165f),
                Vec3(-0.4714f, -0.3333f, -0.8165f)
            ).map { it * bondLen }
            repeat(lp) { loneDirs.add(tet[it] * 0.82f) }
            bondDirs.addAll(tet.drop(lp))
        }
        5 -> {
            val ax1 = Vec3(0f, bondLen, 0f)
            val ax2 = Vec3(0f, -bondLen, 0f)
            val eq = (0..2).map { i ->
                val a = i * 2.0 * PI / 3.0
                Vec3((bondLen * cos(a)).toFloat(), 0f, (bondLen * sin(a)).toFloat())
            }
            // NCERT rule: Lone pairs ALWAYS occupy equatorial positions in TBP!
            repeat(lp) { loneDirs.add(eq[it] * 0.85f) }
            bondDirs.add(ax1)
            bondDirs.add(ax2)
            bondDirs.addAll(eq.drop(lp))
        }
        else -> {
            val oct = listOf(
                Vec3(0f, bondLen, 0f),
                Vec3(0f, -bondLen, 0f),
                Vec3(bondLen, 0f, 0f),
                Vec3(-bondLen, 0f, 0f),
                Vec3(0f, 0f, bondLen),
                Vec3(0f, 0f, -bondLen)
            )
            // Lone pairs occupy axial trans positions
            repeat(lp) { loneDirs.add(oct[it] * 0.85f) }
            bondDirs.addAll(oct.drop(lp))
        }
    }

    val cProj = cam.project(Vec3(0f, 0f, 0f), size.width, size.height)
    val zScale = cam.zoom.coerceIn(0.75f, 1.4f)
    val items = mutableListOf<DepthItem>()

    for (bd in bondDirs) {
        val bpProj = cam.project(bd, size.width, size.height)
        items.add(LineItem((cProj.depth + bpProj.depth) / 2f, cProj.screen, bpProj.screen, Color(0xFF94A3B8), 9f))
        items.add(SphereItem(bpProj.depth, bpProj.screen, 22f * zScale, PhysicsCyan, glow = true, label = "X"))
    }
    for (ld in loneDirs) {
        val lpProj = cam.project(ld, size.width, size.height)
        items.add(LineItem((cProj.depth + lpProj.depth) / 2f, cProj.screen, lpProj.screen, BiologyAmber.copy(alpha = 0.5f), 4f, dashed = true))
        items.add(SphereItem(lpProj.depth, lpProj.screen, 30f * zScale, BiologyAmber, alpha = 0.42f, glow = true, label = "LP"))
    }
    items.add(SphereItem(cProj.depth, cProj.screen, 31f * zScale, ChemistryEmerald, glow = true, label = "A"))

    flushDepthItems(items)
    drawLabel("${info.shapeHinglish}  •  ${info.hybridization}  •  ${info.bondAngle}", Offset(size.width / 2f, 42f), ChemistryEmerald, 24f, bold = true, center = true, withBg = true)
}

fun DrawScope.drawVsepr2D(params: Map<String, Float>) {
    val bp = (params["bp"] ?: 3f).roundToInt().coerceIn(2, 6)
    val lp = (params["lp"] ?: 1f).roundToInt().coerceIn(0, (6 - bp).coerceAtMost(2))
    val info = SciMathEngine.getVseprInfo(bp, lp)

    val cx = size.width / 2f
    val cy = size.height / 2f + 10f
    val r = 105f

    // Radial bond angles schematic
    for (i in 0 until bp) {
        val ang = -PI / 2.0 + (i * 2.0 * PI / bp)
        val px = cx + (r * cos(ang)).toFloat()
        val py = cy + (r * sin(ang)).toFloat()
        drawLine(Color(0xFF94A3B8), Offset(cx, cy), Offset(px, py), 7f)
        drawShadedSphere(Offset(px, py), 20f, PhysicsCyan, glow = true)
        drawLabel("X", Offset(px, py + 8f), Color(0xFF060A13), 22f, bold = true, center = true)
    }
    for (j in 0 until lp) {
        val ang = -PI / 2.0 + ((j + 0.5) * 2.0 * PI / (lp + 1))
        val lx = cx + (72f * cos(ang)).toFloat()
        val ly = cy + (72f * sin(ang)).toFloat()
        drawCircle(BiologyAmber.copy(alpha = 0.28f), 26f, Offset(lx, ly))
        drawCircle(BiologyAmber, 5f, Offset(lx - 8f, ly))
        drawCircle(BiologyAmber, 5f, Offset(lx + 8f, ly))
    }
    drawShadedSphere(Offset(cx, cy), 28f, ChemistryEmerald, glow = true)
    drawLabel("A", Offset(cx, cy + 9f), Color(0xFF060A13), 24f, bold = true, center = true)

    drawLabel("Example: ${info.example}", Offset(cx, 44f), PhysicsCyan, 24f, bold = true, center = true)
    drawLabel("Shape: ${info.shapeHinglish}  |  Angle: ${info.bondAngle}", Offset(cx, size.height - 32f), BiologyAmber, 22f, bold = true, center = true, withBg = true)
}

// ---------- 6. NCERT PRECIPITATE & GAS LAB ----------
fun DrawScope.drawPrecipitateLab3D(
    cam: Camera3D,
    params: Map<String, Float>,
    progress: Float
) {
    val rxn = LabReaction.fromIndex((params["rxn"] ?: 0f).roundToInt())
    val solColor = Color(rxn.solutionColorHex)
    val pptColor = Color(rxn.pptColorHex)

    drawGridFloor3D(cam, yLevel = -1.25f, extent = 2.8f, step = 0.7f)

    // Beaker 3D cylinder rim & walls
    val r = 1.05f
    val yBot = -1.2f
    val yTop = 1.15f
    val yLiq = 0.38f

    fun ringPoints(y: Float, segs: Int = 28): List<Offset> = (0 until segs).map { i ->
        val a = i * (2.0 * PI / segs).toFloat()
        cam.project(Vec3(r * cos(a), y, r * sin(a)), size.width, size.height).screen
    }

    val botRing = ringPoints(yBot)
    val topRing = ringPoints(yTop)
    val liqRing = ringPoints(yLiq)

    // Solution volume fill (vertical sides approximated)
    val botPath = Path().apply {
        moveTo(botRing[0].x, botRing[0].y)
        botRing.drop(1).forEach { lineTo(it.x, it.y) }
        close()
    }
    val liqPath = Path().apply {
        moveTo(liqRing[0].x, liqRing[0].y)
        liqRing.drop(1).forEach { lineTo(it.x, it.y) }
        close()
    }
    drawPath(botPath, solColor.copy(alpha = 0.25f + progress * 0.25f))
    drawPath(liqPath, solColor.copy(alpha = 0.28f + progress * 0.18f))

    // Left and right glass wall silhouettes
    val leftBot = cam.project(Vec3(-r, yBot, 0f), size.width, size.height).screen
    val leftTop = cam.project(Vec3(-r, yTop, 0f), size.width, size.height).screen
    val rightBot = cam.project(Vec3(r, yBot, 0f), size.width, size.height).screen
    val rightTop = cam.project(Vec3(r, yTop, 0f), size.width, size.height).screen

    val glassWall = Path().apply {
        moveTo(leftTop.x, leftTop.y)
        lineTo(leftBot.x, leftBot.y)
        lineTo(rightBot.x, rightBot.y)
        lineTo(rightTop.x, rightTop.y)
        close()
    }
    drawPath(glassWall, Color(0xFF90CAF9).copy(alpha = 0.08f))

    // Pouring stream in early phase (0..0.38)
    if (progress < 0.42f) {
        val dropTop = cam.project(Vec3(0f, 1.95f, 0f), size.width, size.height).screen
        val dropHit = cam.project(Vec3(0f, yLiq, 0f), size.width, size.height).screen
        drawLine(solColor.copy(alpha = 0.9f), dropTop, dropHit, strokeWidth = 10f, cap = StrokeCap.Round)
    }

    // Animated Precipitate settling crystals OR rising H₂ gas bubbles!
    val count = 34
    val items = mutableListOf<DepthItem>()
    for (i in 0 until count) {
        val seedA = (i * 2.39996f)
        val rad = 0.15f + ((i * 37) % 100) / 100f * 0.72f
        val x = rad * cos(seedA)
        val z = rad * sin(seedA)
        val y = if (rxn.isGas) {
            val cycle = (progress * 2.6f + (i * 0.11f)) % 1f
            yBot + 0.15f + cycle * (yLiq - yBot + 0.15f)
        } else {
            val startY = yLiq - ((i * 19) % 100) / 100f * 0.3f
            val settle = (progress * 1.45f - ((i % 7) * 0.06f)).coerceIn(0f, 1f)
            startY * (1f - settle) + (yBot + 0.08f + ((i % 5) * 0.03f)) * settle
        }
        val pt = cam.project(Vec3(x, y, z), size.width, size.height)
        val sizePx = if (rxn.isGas) (5f + (i % 4) * 2.5f) else (6f + (i % 5) * 2.2f)
        items.add(
            SphereItem(
                pt.depth, pt.screen, sizePx * cam.zoom.coerceIn(0.8f, 1.35f),
                pptColor,
                alpha = if (rxn.isGas) 0.75f else (0.75f + progress * 0.25f),
                glow = rxn == LabReaction.PBI2 || rxn.isGas
            )
        )
    }
    flushDepthItems(items)

    // Beaker rim outlines
    val topPath = Path().apply {
        moveTo(topRing[0].x, topRing[0].y)
        topRing.drop(1).forEach { lineTo(it.x, it.y) }
        close()
    }
    drawPath(topPath, Color(0xFFB3E5FC).copy(alpha = 0.75f), style = Stroke(3.5f))
    drawPath(botPath, Color(0xFF90CAF9).copy(alpha = 0.45f), style = Stroke(2.5f))
    drawLine(Color(0xFFB3E5FC).copy(alpha = 0.55f), leftTop, leftBot, 3.5f)
    drawLine(Color(0xFFB3E5FC).copy(alpha = 0.55f), rightTop, rightBot, 3.5f)

    drawLabel(rxn.formula, Offset(size.width / 2f, 40f), pptColor, 22f, bold = true, center = true, withBg = true)
}

fun DrawScope.drawPrecipitateLab2D(params: Map<String, Float>) {
    val rxn = LabReaction.fromIndex((params["rxn"] ?: 0f).roundToInt())
    val concA = params["concA"] ?: 0.5f
    val concB = params["concB"] ?: 0.5f
    val cx = size.width / 2f

    drawLabel(rxn.formula, Offset(cx, 54f), Color(rxn.pptColorHex), 24f, bold = true, center = true, withBg = true)
    drawLabel("NCERT: ${rxn.ncertRef}", Offset(cx, 92f), TextSecondary, 20f, center = true)

    // Stoichiometry horizontal bars
    val barW = size.width * 0.62f
    val left = (size.width - barW) / 2f
    val y1 = 150f
    val y2 = 220f

    drawLabel("${rxn.reagentA} (${SciMathEngine.fmt(concA * 0.1, 3)} mol)", Offset(left, y1 - 12f), PhysicsCyan, 20f, bold = true)
    drawRoundRect(Color(0xFF162440), Offset(left, y1), Size(barW, 28f), CornerRadius(12f, 12f))
    drawRoundRect(PhysicsCyan, Offset(left, y1), Size(barW * (concA / 2.0f).coerceIn(0.06f, 1f), 28f), CornerRadius(12f, 12f))

    drawLabel("${rxn.reagentB} (${SciMathEngine.fmt(concB * 0.1, 3)} mol)", Offset(left, y2 - 12f), ChemistryEmerald, 20f, bold = true)
    drawRoundRect(Color(0xFF162440), Offset(left, y2), Size(barW, 28f), CornerRadius(12f, 12f))
    drawRoundRect(ChemistryEmerald, Offset(left, y2), Size(barW * (concB / 2.0f).coerceIn(0.06f, 1f), 28f), CornerRadius(12f, 12f))

    // Color swatch card
    val swY = 290f
    drawRoundRect(Color(rxn.pptColorHex), Offset(cx - 56f, swY), Size(112f, 52f), CornerRadius(16f, 16f))
    drawRoundRect(Color.White.copy(alpha = 0.5f), Offset(cx - 56f, swY), Size(112f, 52f), CornerRadius(16f, 16f), style = Stroke(2.5f))
    drawLabel(rxn.productNameHinglish, Offset(cx, swY + 84f), Color.White, 22f, bold = true, center = true)
    drawLabel(rxn.appearanceHinglish, Offset(cx, swY + 114f), TextSecondary, 19f, center = true)
}
