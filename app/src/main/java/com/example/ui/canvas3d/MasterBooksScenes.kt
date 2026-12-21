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
import com.example.ui.theme.BiologyAmber
import com.example.ui.theme.BiologyCoral
import com.example.ui.theme.ChemistryEmerald
import com.example.ui.theme.DangerRed
import com.example.ui.theme.LuxuryGold
import com.example.ui.theme.PhysicsCyan
import com.example.ui.theme.QuantumViolet
import com.example.ui.theme.TextSecondary
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

// ---------- PULLEY SYSTEM (ATWOOD) ----------
fun DrawScope.drawPulley3D(cam: Camera3D, p: Map<String, Float>, progress: Float) {
    val m1 = p["m1"] ?: 4f
    val m2 = p["m2"] ?: 8f
    val dir = if (m2 > m1) 1f else if (m1 > m2) -1f else 0f
    val shift = dir * (sin(progress * PI.toFloat()).coerceAtLeast(0f) * 0.65f)
    val wheelPos = Vec3(0f, 1.25f, 0f)
    val y1 = -0.15f + shift
    val y2 = -0.15f - shift
    val b1 = Vec3(-0.78f, y1, 0f)
    val b2 = Vec3(0.78f, y2, 0f)

    // Support ceiling beam
    drawBond3D(cam, Vec3(-1.3f, 1.95f, 0f), Vec3(1.3f, 1.95f, 0f), Color(0xFF475569), 10f)
    drawBond3D(cam, Vec3(0f, 1.95f, 0f), wheelPos, LuxuryGold, 7f)
    // Strings
    drawBond3D(cam, Vec3(-0.78f, 1.25f, 0f), b1, Color(0xFFE2E8F0), 4f)
    drawBond3D(cam, Vec3(0.78f, 1.25f, 0f), b2, Color(0xFFE2E8F0), 4f)
    // Pulley wheel
    val wProj = cam.project(wheelPos, size.width, size.height)
    drawShadedSphere(wProj.screen, 32f * cam.zoom.coerceIn(0.8f, 1.3f), LuxuryGold, glow = true)
    // Masses
    val p1 = cam.project(b1, size.width, size.height)
    val p2 = cam.project(b2, size.width, size.height)
    flushDepthItems(
        listOf(
            SphereItem(p1.depth, p1.screen, (20f + m1 * 1.4f) * cam.zoom.coerceIn(0.8f, 1.25f), PhysicsCyan, glow = true, label = "${m1.toInt()}kg"),
            SphereItem(p2.depth, p2.screen, (20f + m2 * 1.4f) * cam.zoom.coerceIn(0.8f, 1.25f), ChemistryEmerald, glow = true, label = "${m2.toInt()}kg")
        )
    )
    drawArrow3D(cam, b1, b1 + Vec3(0f, 0.72f, 0f), LuxuryGold, 4.5f, "T")
    drawArrow3D(cam, b2, b2 + Vec3(0f, 0.72f, 0f), LuxuryGold, 4.5f, "T")
    drawArrow3D(cam, b1, b1 + Vec3(0f, -0.7f, 0f), DangerRed, 4.5f, "m₁g")
    drawArrow3D(cam, b2, b2 + Vec3(0f, -0.7f, 0f), DangerRed, 4.5f, "m₂g")
}

// ---------- MONKEY-CLIMBING-ROPE ----------
fun DrawScope.drawMonkeyRope3D(cam: Camera3D, p: Map<String, Float>, progress: Float, g: Double) {
    val m = (p["mass"] ?: 40f).toDouble()
    val a = (p["acc"] ?: 4f).toDouble()
    val tBreak = (p["tbreak"] ?: 600f).toDouble()
    val tension = (m * (g + a)).coerceAtLeast(0.0)
    val snapped = tension > tBreak

    val top = Vec3(0f, 1.85f, 0f)
    val bot = Vec3(0f, -1.65f, 0f)
    val yClimber = if (snapped) (-0.1f - progress * 1.1f).coerceAtLeast(-1.45f)
    else if (a >= 0) (-0.7f + progress * 1.4f) else (0.7f - progress * 1.4f)

    // Support beam
    drawBond3D(cam, Vec3(-1.4f, 1.85f, 0f), Vec3(1.4f, 1.85f, 0f), Color(0xFF475569), 10f)
    // Rope (splits if snapped!)
    if (!snapped) {
        drawBond3D(cam, top, bot, LuxuryGold, 6f)
    } else {
        drawBond3D(cam, top, Vec3(0.08f, 0.65f, 0f), DangerRed, 6f, dashed = true)
        drawBond3D(cam, Vec3(-0.08f, yClimber + 0.25f, 0f), Vec3(0f, yClimber - 0.6f, 0f), DangerRed, 5f)
    }
    val mp = Vec3(0f, yClimber, 0f)
    val mProj = cam.project(mp, size.width, size.height)
    drawShadedSphere(mProj.screen, 32f * cam.zoom.coerceIn(0.8f, 1.25f), if (snapped) DangerRed else LuxuryGold, glow = true)
    drawLabel("${m.toInt()}kg", Offset(mProj.screen.x, mProj.screen.y + 8f), Color(0xFF090A0F), 20f, bold = true, center = true)

    drawArrow3D(cam, mp, mp + Vec3(0f, 0.9f, 0f), if (snapped) DangerRed else ChemistryEmerald, 5f, "T=${tension.toInt()}N")
    drawArrow3D(cam, mp, mp + Vec3(0f, -0.8f, 0f), DangerRed, 5f, "mg")
    drawLabel(if (snapped) "ROPE SNAPPED! (T > ${tBreak.toInt()}N)" else "SAFE (T ≤ ${tBreak.toInt()}N)", Offset(size.width / 2f, 42f), if (snapped) DangerRed else ChemistryEmerald, 22f, bold = true, center = true, withBg = true)
}

// ---------- ROTATING DISC & CENTRIFUGAL SLIP ----------
fun DrawScope.drawRotatingDisc3D(cam: Camera3D, p: Map<String, Float>, progress: Float, g: Double) {
    val omega = (p["omega"] ?: 3f).toDouble()
    val rNorm = ((p["r"] ?: 0.5f) / 1.5f).coerceIn(0.22f, 0.95f)
    val mu = (p["mu"] ?: 0.4f).toDouble()
    val slipping = (omega * omega * (p["r"] ?: 0.5f)) > (mu * g)

    drawGridFloor3D(cam, yLevel = -0.8f, extent = 2.8f, step = 0.7f, color = Color(0xFF282D40))
    // 3D turntable ring
    val discR = 1.95f
    val ring = (0 until 32).map { i ->
        val a = i * (2.0 * PI / 32.0).toFloat()
        cam.project(Vec3(discR * cos(a), -0.35f, discR * sin(a)), size.width, size.height).screen
    }
    val discPath = Path().apply {
        moveTo(ring[0].x, ring[0].y)
        ring.drop(1).forEach { lineTo(it.x, it.y) }
        close()
    }
    drawPath(discPath, Color(0xFF1D2233).copy(alpha = 0.92f))
    drawPath(discPath, LuxuryGold.copy(alpha = 0.7f), style = Stroke(3.5f))

    // Center axle
    drawBond3D(cam, Vec3(0f, -0.85f, 0f), Vec3(0f, 0.85f, 0f), LuxuryGold, 7f)

    // Rotating angle
    val theta = (progress * omega.toFloat() * 1.4f)
    val blockR = if (slipping) (rNorm * 1.75f + progress * 0.95f).coerceAtMost(2.55f) else rNorm * 1.75f
    val blockPos = Vec3(blockR * cos(theta), -0.15f, blockR * sin(theta))
    val outDir = Vec3(cos(theta), 0f, sin(theta))

    drawBond3D(cam, Vec3(0f, -0.32f, 0f), Vec3(blockPos.x, -0.32f, blockPos.z), PhysicsCyan.copy(alpha = 0.65f), 4f, dashed = true)
    drawArrow3D(cam, blockPos, blockPos + outDir * 0.78f, DangerRed, 5f, "ω²r")
    drawArrow3D(cam, blockPos, blockPos + outDir * (-0.72f), ChemistryEmerald, 5f, "μg")

    val bp = cam.project(blockPos, size.width, size.height)
    drawShadedSphere(bp.screen, 22f * cam.zoom.coerceIn(0.8f, 1.3f), if (slipping) DangerRed else PhysicsCyan, glow = true)
    drawLabel(if (slipping) "SLIPPING! (ω²r > μg)" else "GRIP HELD (ω²r ≤ μg)", Offset(size.width / 2f, 42f), if (slipping) DangerRed else ChemistryEmerald, 22f, bold = true, center = true, withBg = true)
}

// ---------- MOVING LENS RAY OPTICS ----------
fun DrawScope.drawRayOptics3D(cam: Camera3D, p: Map<String, Float>) {
    val f = (p["f"] ?: 15f)
    val uMag = (p["u"] ?: 30f)
    val scale = 0.055f // 1 cm -> 0.055 3D units
    val denom = (1f / f) - (1f / uMag)
    val v = if (abs(denom) < 0.002f) 45f else (1f / denom).coerceIn(-45f, 45f)
    val objH = 0.9f
    val imgH = (v / (-uMag)) * objH

    // Principal axis
    drawBond3D(cam, Vec3(-3.0f, 0f, 0f), Vec3(3.0f, 0f, 0f), Color(0xFF64748B), 3.5f, dashed = true)
    // Convex lens vertical profile
    val top = cam.project(Vec3(0f, 1.5f, 0f), size.width, size.height).screen
    val bot = cam.project(Vec3(0f, -1.5f, 0f), size.width, size.height).screen
    drawLine(PhysicsCyan, top, bot, strokeWidth = 10f, cap = StrokeCap.Round)
    // Focal points
    val fL = cam.project(Vec3(-f * scale, 0f, 0f), size.width, size.height).screen
    val fR = cam.project(Vec3(f * scale, 0f, 0f), size.width, size.height).screen
    drawCircle(LuxuryGold, 6f, fL)
    drawCircle(LuxuryGold, 6f, fR)
    drawLabel("F", Offset(fL.x, fL.y + 24f), LuxuryGold, 20f, bold = true, center = true)
    drawLabel("F", Offset(fR.x, fR.y + 24f), LuxuryGold, 20f, bold = true, center = true)

    val objX = (-uMag * scale).coerceAtLeast(-2.7f)
    val imgX = (v * scale).coerceIn(-2.7f, 2.7f)
    val objTip = Vec3(objX, objH, 0f)
    val imgTip = Vec3(imgX, imgH.coerceIn(-1.45f, 1.45f), 0f)

    // Object & Image Arrows
    drawArrow3D(cam, Vec3(objX, 0f, 0f), objTip, ChemistryEmerald, 6f, "Obj")
    drawArrow3D(cam, Vec3(imgX, 0f, 0f), imgTip, if (v > 0) BiologyAmber else QuantumViolet, 6f, if (v > 0) "Real" else "Virt", dashed = v < 0)

    // Two NCERT Principal Rays
    drawBond3D(cam, objTip, Vec3(0f, objH, 0f), LuxuryGold, 3.5f)
    drawBond3D(cam, Vec3(0f, objH, 0f), imgTip, LuxuryGold, 3.5f, dashed = v < 0)
    drawBond3D(cam, objTip, imgTip, PhysicsCyan.copy(alpha = 0.85f), 3.5f, dashed = v < 0)
}

// ---------- CHIRAL CENTER R/S 3D ----------
fun DrawScope.drawChiralRs3D(cam: Camera3D, p: Map<String, Float>, progress: Float) {
    val swapped = (p["swap"] ?: 0f) >= 0.5f
    val cPos = Vec3(0f, 0f, 0f)
    val brPos = Vec3(0f, 1.45f, 0.1f) // #1
    val clPos = if (!swapped) Vec3(1.32f, -0.45f, 0.35f) else Vec3(-1.32f, -0.45f, 0.35f) // #2
    val ch3Pos = if (!swapped) Vec3(-1.32f, -0.45f, 0.35f) else Vec3(1.32f, -0.45f, 0.35f) // #3
    val hPos = Vec3(0f, -0.4f, -1.45f) // #4 away

    val cP = cam.project(cPos, size.width, size.height)
    val items = mutableListOf<DepthItem>()
    val z = cam.zoom.coerceIn(0.78f, 1.3f)

    listOf(
        Triple(brPos, DangerRed, "1:Br"),
        Triple(clPos, ChemistryEmerald, "2:Cl"),
        Triple(ch3Pos, PhysicsCyan, "3:CH₃"),
        Triple(hPos, Color(0xFFE2E8F0), "4:H")
    ).forEach { (pos, col, lbl) ->
        val pr = cam.project(pos, size.width, size.height)
        items.add(LineItem((cP.depth + pr.depth) / 2f, cP.screen, pr.screen, col.copy(alpha = 0.7f), if (lbl.startsWith("4")) 4.5f else 9f, dashed = lbl.startsWith("4")))
        items.add(SphereItem(pr.depth, pr.screen, if (lbl.startsWith("4")) 18f * z else 28f * z, col, glow = !lbl.startsWith("4"), label = lbl))
    }
    items.add(SphereItem(cP.depth, cP.screen, 26f * z, LuxuryGold, glow = true, label = "C*"))
    flushDepthItems(items)

    // Animated circular direction ring (R clockwise vs S anti-clockwise)
    val dirText = if (!swapped) "R (Rectus • Clockwise 1→2→3)" else "S (Sinister • Counter-clockwise 1→2→3)"
    drawLabel(dirText, Offset(size.width / 2f, 40f), if (!swapped) LuxuryGold else QuantumViolet, 22f, bold = true, center = true, withBg = true)
    val cx = size.width / 2f
    val cy = size.height / 2f + 12f
    val startDeg = if (!swapped) -90f + progress * 360f else -90f - progress * 360f
    drawArc(if (!swapped) LuxuryGold else QuantumViolet, startDeg, 95f, false, Offset(cx - 105f, cy - 105f), Size(210f, 210f), style = Stroke(5f, cap = StrokeCap.Round))
}

// ---------- CRYSTAL FIELD SPLITTING (t2g vs eg) ----------
fun DrawScope.drawCrystalFieldView(p: Map<String, Float>) {
    val dCount = (p["d"] ?: 6f).roundToInt().coerceIn(1, 9)
    val isStrong = (p["strong"] ?: 1f) >= 0.5f
    val (t2g, eg) = if (isStrong) {
        when (dCount) {
            1 -> 1 to 0; 2 -> 2 to 0; 3 -> 3 to 0; 4 -> 4 to 0; 5 -> 5 to 0; 6 -> 6 to 0
            7 -> 6 to 1; 8 -> 6 to 2; else -> 6 to 3
        }
    } else {
        when (dCount) {
            1 -> 1 to 0; 2 -> 2 to 0; 3 -> 3 to 0; 4 -> 3 to 1; 5 -> 3 to 2; 6 -> 4 to 2
            7 -> 5 to 2; 8 -> 6 to 2; else -> 6 to 3
        }
    }

    val cx = size.width / 2f
    val egY = size.height * 0.28f
    val baryY = size.height * 0.52f
    val t2gY = size.height * 0.72f

    // Barycenter dashed line
    drawLine(Color(0xFF475569), Offset(50f, baryY), Offset(size.width - 50f, baryY), 2.5f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f)))
    drawLabel("Barycenter (0 Δ₀)", Offset(size.width - 56f, baryY - 10f), TextSecondary, 18f, center = false)

    // Δ₀ splitting vertical indicator
    drawArrow2D(Offset(76f, baryY), Offset(76f, egY), LuxuryGold, 4f)
    drawArrow2D(Offset(76f, baryY), Offset(76f, t2gY), PhysicsCyan, 4f)
    drawLabel("+0.6Δ₀", Offset(22f, egY + 8f), LuxuryGold, 18f, bold = true)
    drawLabel("−0.4Δ₀", Offset(22f, t2gY + 8f), PhysicsCyan, 18f, bold = true)

    fun drawOrbitalBox(x: Float, y: Float, electrons: Int, label: String, color: Color) {
        drawRoundRect(Color(0xFF131621), Offset(x - 36f, y - 24f), Size(72f, 48f), CornerRadius(10f, 10f))
        drawRoundRect(color, Offset(x - 36f, y - 24f), Size(72f, 48f), CornerRadius(10f, 10f), style = Stroke(3f))
        if (electrons >= 1) drawArrow2D(Offset(x - 10f, y + 14f), Offset(x - 10f, y - 14f), color, 4.5f, 11f)
        if (electrons >= 2) drawArrow2D(Offset(x + 12f, y - 14f), Offset(x + 12f, y + 14f), BiologyCoral, 4.5f, 11f)
        drawLabel(label, Offset(x, y + 44f), TextSecondary, 16f, center = true)
    }

    // e_g pair (dx²-y², dz²)
    val eg1 = if (eg >= 1) if (eg >= 3) 2 else 1 else 0
    val eg2 = if (eg >= 2) if (eg >= 4) 2 else 1 else 0
    drawOrbitalBox(cx - 64f, egY, eg1, "dₓ²₋ᵧ²", LuxuryGold)
    drawOrbitalBox(cx + 64f, egY, eg2, "dz²", LuxuryGold)

    // t₂g trio (dxy, dyz, dxz)
    val t1 = if (t2g >= 1) if (t2g >= 4) 2 else 1 else 0
    val t2 = if (t2g >= 2) if (t2g >= 5) 2 else 1 else 0
    val t3 = if (t2g >= 3) if (t2g >= 6) 2 else 1 else 0
    drawOrbitalBox(cx - 102f, t2gY, t1, "dₓᵧ", PhysicsCyan)
    drawOrbitalBox(cx, t2gY, t2, "dᵧz", PhysicsCyan)
    drawOrbitalBox(cx + 102f, t2gY, t3, "dₓz", PhysicsCyan)

    drawLabel(if (isStrong) "Strong Field (Low Spin) • d$dCount" else "Weak Field (High Spin) • d$dCount", Offset(cx, 38f), if (isStrong) ChemistryEmerald else LuxuryGold, 22f, bold = true, center = true, withBg = true)
}

// ---------- SLIDING FILAMENT THEORY ----------
fun DrawScope.drawSlidingFilamentView(p: Map<String, Float>, progress: Float) {
    val ca = (p["ca"] ?: 80f) / 100f
    val pull = ca * (0.35f + 0.65f * ((sin(progress * 2f * PI.toFloat()) + 1f) / 2f))
    val cx = size.width / 2f
    val cy = size.height / 2f + 10f
    val zGap = (size.width * 0.42f) * (1f - pull * 0.32f)

    // Z-lines
    drawLine(LuxuryGold, Offset(cx - zGap, cy - 115f), Offset(cx - zGap, cy + 115f), 10f, cap = StrokeCap.Round)
    drawLine(LuxuryGold, Offset(cx + zGap, cy - 115f), Offset(cx + zGap, cy + 115f), 10f, cap = StrokeCap.Round)
    drawLabel("Z-line", Offset(cx - zGap, cy - 126f), LuxuryGold, 18f, bold = true, center = true)
    drawLabel("Z-line", Offset(cx + zGap, cy - 126f), LuxuryGold, 18f, bold = true, center = true)

    // Thin Actin filaments sliding inward from both Z-lines
    val actinLen = size.width * 0.25f
    listOf(-64f, 0f, 64f).forEach { dy ->
        drawLine(PhysicsCyan, Offset(cx - zGap, cy + dy), Offset(cx - zGap + actinLen, cy + dy), 9f, cap = StrokeCap.Round)
        drawLine(PhysicsCyan, Offset(cx + zGap, cy + dy), Offset(cx + zGap - actinLen, cy + dy), 9f, cap = StrokeCap.Round)
    }

    // Thick Myosin filaments (FIXED A-Band length!)
    val aHalf = size.width * 0.24f
    listOf(-32f, 32f).forEach { dy ->
        drawLine(BiologyCoral, Offset(cx - aHalf, cy + dy), Offset(cx + aHalf, cy + dy), 16f, cap = StrokeCap.Round)
        // Cross-bridge heads pulling
        if (ca > 0.45f) {
            listOf(-0.6f, -0.3f, 0.3f, 0.6f).forEach { frac ->
                val hx = cx + aHalf * frac
                drawLine(LuxuryGold, Offset(hx, cy + dy), Offset(hx + (if (frac < 0) -6f else 6f), cy + dy - 18f), 4f)
            }
        }
    }

    // Constant A-Band bracket
    drawLine(ChemistryEmerald, Offset(cx - aHalf, cy + 112f), Offset(cx + aHalf, cy + 112f), 4f)
    drawLabel("A-Band (ALWAYS CONSTANT!)", Offset(cx, cy + 138f), ChemistryEmerald, 19f, bold = true, center = true, withBg = true)
    drawLabel("H-Zone shrinks • Ca²⁺=${(ca * 100).toInt()}%", Offset(cx, 38f), PhysicsCyan, 21f, bold = true, center = true, withBg = true)
}

// ---------- LAC OPERON SWITCH ----------
fun DrawScope.drawLacOperonView(p: Map<String, Float>, progress: Float) {
    val isOn = (p["lactose"] ?: 1f) >= 0.5f
    val cy = size.height / 2f
    val segs = listOf("i" to QuantumViolet, "p" to Color(0xFF64748B), "o" to LuxuryGold, "lac z" to PhysicsCyan, "lac y" to ChemistryEmerald, "lac a" to BiologyCoral)
    val startX = 40f
    val totalW = size.width - 80f
    val segW = totalW / segs.size

    // DNA backbone strip
    drawLine(Color(0xFF475569), Offset(startX - 10f, cy), Offset(startX + totalW + 10f, cy), 12f)
    segs.forEachIndexed { idx, (label, col) ->
        val x = startX + idx * segW
        drawRoundRect(col.copy(alpha = if (idx >= 3 && !isOn) 0.25f else 0.9f), Offset(x + 4f, cy - 26f), Size(segW - 8f, 52f), CornerRadius(10f, 10f))
        drawLabel(label, Offset(x + segW / 2f, cy + 7f), Color(0xFF090A0F), 18f, bold = true, center = true)
    }

    if (!isOn) {
        // Repressor sits right on Operator 'o' blocking RNA Pol
        val oX = startX + 2.5f * segW
        drawShadedSphere(Offset(oX, cy - 52f), 26f, DangerRed, glow = true)
        drawLabel("Repressor BLOCKS 'o'", Offset(oX, cy - 92f), DangerRed, 20f, bold = true, center = true, withBg = true)
        drawLabel("OFF • No Lactose (No Transcription)", Offset(size.width / 2f, size.height - 34f), DangerRed, 20f, bold = true, center = true)
    } else {
        // Inactivated Repressor + Moving RNA Polymerase transcribing z, y, a!
        val rnaX = startX + (1.5f + progress * 3.8f) * segW
        drawShadedSphere(Offset(rnaX, cy - 50f), 24f, ChemistryEmerald, glow = true)
        drawLabel("RNA Pol →", Offset(rnaX, cy - 86f), ChemistryEmerald, 19f, bold = true, center = true, withBg = true)
        drawShadedSphere(Offset(startX + segW * 0.6f, cy - 115f), 18f, QuantumViolet)
        drawCircle(LuxuryGold, 10f, Offset(startX + segW * 0.6f + 22f, cy - 115f))
        drawLabel("ON • β-Gal, Permease, Transacetylase", Offset(size.width / 2f, size.height - 34f), ChemistryEmerald, 20f, bold = true, center = true)
    }
}

// ---------- NEPHRON COUNTER-CURRENT ----------
fun DrawScope.drawNephronView(p: Map<String, Float>, progress: Float) {
    val adh = (p["adh"] ?: 75f) / 100f
    val maxOsm = (600f + adh * 600f).toInt()
    val cx = size.width / 2f

    // Cortex vs Medulla background bands
    drawRoundRect(Color(0xFF152236), Offset(28f, 52f), Size(size.width - 56f, 92f), CornerRadius(14f, 14f))
    drawRoundRect(Color(0xFF2B1C10), Offset(28f, 152f), Size(size.width - 56f, size.height - 190f), CornerRadius(14f, 14f))
    drawLabel("Cortex • 300 mOsm/L", Offset(42f, 80f), PhysicsCyan, 18f, bold = true)
    drawLabel("Inner Medulla • $maxOsm mOsm/L", Offset(42f, size.height - 54f), LuxuryGold, 18f, bold = true)

    // U-shaped Henle's Loop
    val loopPath = Path().apply {
        moveTo(cx - 88f, 70f)
        lineTo(cx - 88f, size.height - 96f)
        cubicTo(cx - 88f, size.height - 46f, cx + 88f, size.height - 46f, cx + 88f, size.height - 96f)
        lineTo(cx + 88f, 70f)
    }
    drawPath(loopPath, PhysicsCyan.copy(alpha = 0.78f), style = Stroke(24f, cap = StrokeCap.Round))

    // Animated H2O exit arrows on descending limb & NaCl pump arrows on ascending limb
    val dotY = 82f + progress * (size.height - 180f)
    drawCircle(Color.White, 8f, Offset(cx - 88f, dotY))
    drawCircle(LuxuryGold, 8f, Offset(cx + 88f, size.height - 96f - progress * (size.height - 180f)))
    drawArrow2D(Offset(cx - 104f, size.height * 0.52f), Offset(cx - 150f, size.height * 0.52f), PhysicsCyan, 4.5f)
    drawLabel("H₂O", Offset(cx - 166f, size.height * 0.52f + 8f), PhysicsCyan, 18f, bold = true, center = true)
    drawArrow2D(Offset(cx + 104f, size.height * 0.52f), Offset(cx + 150f, size.height * 0.52f), LuxuryGold, 4.5f)
    drawLabel("NaCl", Offset(cx + 168f, size.height * 0.52f + 8f), LuxuryGold, 18f, bold = true, center = true)
}

// Convenience wrapper for dispatching new 3D/2D scenes
fun DrawScope.drawExtraSimulation(
    id: com.example.model.SimId,
    cam: Camera3D,
    params: Map<String, Float>,
    progress: Float,
    gravity: Double
) {
    when (id) {
        com.example.model.SimId.PULLEY_SYSTEM -> drawPulley3D(cam, params, progress)
        com.example.model.SimId.MONKEY_ROPE -> drawMonkeyRope3D(cam, params, progress, gravity)
        com.example.model.SimId.ROTATING_DISC -> drawRotatingDisc3D(cam, params, progress, gravity)
        com.example.model.SimId.RAY_OPTICS_3D -> drawRayOptics3D(cam, params)
        com.example.model.SimId.CHIRAL_RS -> drawChiralRs3D(cam, params, progress)
        com.example.model.SimId.CRYSTAL_FIELD -> drawCrystalFieldView(params)
        com.example.model.SimId.SLIDING_FILAMENT -> drawSlidingFilamentView(params, progress)
        com.example.model.SimId.LAC_OPERON -> drawLacOperonView(params, progress)
        com.example.model.SimId.NEPHRON_COUNTER -> drawNephronView(params, progress)
        else -> {}
    }
}
