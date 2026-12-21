package com.example.ui.canvas3d

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.model.SimId
import com.example.ui.theme.BiologyAmber
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ChemistryEmerald
import com.example.ui.theme.DangerRed
import com.example.ui.theme.LuxuryGold
import com.example.ui.theme.MathsIndigo
import com.example.ui.theme.PhysicsCyan
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VerifiedMint
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin

fun DrawScope.drawPcmbAdvancedScene(
    simId: SimId,
    cam: Camera3D,
    params: Map<String, Float>,
    progress: Float,
    isLiteMode: Boolean = false
) {
    when (simId) {
        SimId.CALC_SURFACE_3D -> drawCalcSurface3D(cam, params, progress, isLiteMode)
        SimId.VECTOR_PLANES_3D -> drawVectorPlanes3D(cam, params, progress)
        SimId.CONIC_LOCUS_3D -> drawConicLocus2D3D(params, progress)
        SimId.COMPLEX_ARGAND_3D -> drawComplexArgand(params, progress)
        SimId.ROLLING_SLIPPING_3D -> drawRollingSlipping(params, progress)
        SimId.NEWMAN_CONFORMERS_3D -> drawNewmanConformer(params, progress)
        else -> Unit
    }
}

private fun DrawScope.drawCalcSurface3D(cam: Camera3D, p: Map<String, Float>, progress: Float, lite: Boolean) {
    val amp = (p["amp"] ?: 1.1f).coerceIn(0.4f, 2f)
    val k = (p["freq"] ?: 1.2f).coerceIn(0.6f, 2.2f)
    val grid = if (lite) 6 else 10
    val ext = 2.0f
    drawGridFloor3D(cam, yLevel = -1.3f, extent = 2.4f, step = 0.8f, color = Color(0xFF1D3254))

    for (ix in 0 until grid) {
        val x0 = -ext + (2f * ext * ix) / grid
        val x1 = -ext + (2f * ext * (ix + 1)) / grid
        for (iz in 0 until grid) {
            val z0 = -ext + (2f * ext * iz) / grid
            val z1 = -ext + (2f * ext * (iz + 1)) / grid
            val y0 = amp * sin(k * x0 + progress * 2.5f) * cos(k * z0)
            val y1 = amp * sin(k * x1 + progress * 2.5f) * cos(k * z0)
            val y2 = amp * sin(k * x0 + progress * 2.5f) * cos(k * z1)
            val pt0 = cam.project(Vec3(x0, y0 * 0.65f, z0), size.width, size.height).screen
            val pt1 = cam.project(Vec3(x1, y1 * 0.65f, z0), size.width, size.height).screen
            val pt2 = cam.project(Vec3(x0, y2 * 0.65f, z1), size.width, size.height).screen
            val c = if (y0 > 0) MathsIndigo else PhysicsCyan
            drawLine(c.copy(alpha = 0.72f), pt0, pt1, 2.2f)
            drawLine(c.copy(alpha = 0.48f), pt0, pt2, 1.8f)
        }
    }
    // Highlighted crest point
    val crest = cam.project(Vec3(0f, amp * 0.65f * sin(progress * 2.5f), 0f), size.width, size.height).screen
    drawShadedSphere(crest, 12f, LuxuryGold, glow = !lite, label = "∇f=0")
    drawLabel("z = A·sin(kx)·cos(ky)  •  V = π∫y²dx", Offset(size.width / 2f, 34f), ChampagneGold, 18f, bold = true, center = true, withBg = true)
}

private fun DrawScope.drawVectorPlanes3D(cam: Camera3D, p: Map<String, Float>, progress: Float) {
    val ang = ((p["angle"] ?: 55f) * PI / 180.0).toFloat()
    drawGridFloor3D(cam, yLevel = -1.2f, extent = 2.6f, step = 0.65f, color = Color(0xFF1A2C4A))

    // Plane 1 (horizontal XZ)
    val p1 = listOf(Vec3(-1.8f, 0f, -1.6f), Vec3(1.8f, 0f, -1.6f), Vec3(1.8f, 0f, 1.6f), Vec3(-1.8f, 0f, 1.6f))
    drawPoly3D(cam, p1, PhysicsCyan.copy(alpha = 0.25f), PhysicsCyan, 2.5f)
    // Plane 2 rotated by dihedral angle theta around Z-axis
    val cx = cos(ang) * 1.8f
    val sy = sin(ang) * 1.8f
    val p2 = listOf(Vec3(-cx, -sy, -1.6f), Vec3(cx, sy, -1.6f), Vec3(cx, sy, 1.6f), Vec3(-cx, -sy, 1.6f))
    drawPoly3D(cam, p2, MathsIndigo.copy(alpha = 0.28f), MathsIndigo, 2.5f)

    // Line of intersection (Z-axis glowing gold)
    drawArrow3D(cam, Vec3(0f, 0f, -2.0f), Vec3(0f, 0f, 2.0f), LuxuryGold, 5f, label = "n₁×n₂")
    // Normal vectors
    drawArrow3D(cam, Vec3(0f, 0f, 0f), Vec3(0f, 1.4f, 0f), PhysicsCyan, 4f, label = "n₁")
    drawArrow3D(cam, Vec3(0f, 0f, 0f), Vec3(-sin(ang) * 1.4f, cos(ang) * 1.4f, 0f), MathsIndigo, 4f, label = "n₂")
    drawLabel("Dihedral Angle θ = ${(p["angle"] ?: 55f).toInt()}°", Offset(size.width / 2f, 34f), ChampagneGold, 19f, bold = true, center = true, withBg = true)
}

private fun DrawScope.drawConicLocus2D3D(p: Map<String, Float>, progress: Float) {
    val e = (p["ecc"] ?: 0.7f).coerceIn(0f, 1.8f)
    val cx = size.width * 0.45f
    val cy = size.height * 0.54f
    val l = minOf(size.width, size.height) * 0.20f

    // Axes & Directrix
    drawLine(Color(0xFF334155), Offset(24f, cy), Offset(size.width - 24f, cy), 2f)
    drawLine(Color(0xFF334155), Offset(cx, 36f), Offset(cx, size.height - 24f), 2f)
    if (e > 0.06f) {
        val dirX = (cx + l / e).coerceAtMost(size.width - 36f)
        drawLine(DangerRed.copy(alpha = 0.7f), Offset(dirX, 46f), Offset(dirX, size.height - 28f), 2.5f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f)))
        drawLabel("Directrix", Offset(dirX - 8f, 64f), DangerRed, 15f)
    }

    // Polar trace r = l / (1 + e cos θ)
    val path = Path()
    var first = true
    var activePt = Offset(cx, cy)
    val tracerTheta = progress * 2f * PI.toFloat()
    for (i in 0..180) {
        val th = (i / 180f) * 2f * PI.toFloat()
        val denom = 1f + e * cos(th)
        if (denom > 0.22f) {
            val r = (l / denom).coerceAtMost(size.width * 0.65f)
            val px = cx + r * cos(th)
            val py = cy - r * sin(th)
            if (first) {
                path.moveTo(px, py)
                first = false
            } else path.lineTo(px, py)
            if (abs(th - tracerTheta) < 0.06f) activePt = Offset(px, py)
        } else {
            first = true
        }
    }
    val col = when {
        e < 0.05f -> PhysicsCyan
        e < 0.96f -> ChemistryEmerald
        e <= 1.04f -> LuxuryGold
        else -> MathsIndigo
    }
    drawPath(path, col, style = Stroke(4f, cap = StrokeCap.Round))
    drawShadedSphere(Offset(cx, cy), 9f, LuxuryGold, label = "F")
    drawShadedSphere(activePt, 11f, Color.White, glow = true)
    drawLine(Color.White.copy(alpha = 0.5f), Offset(cx, cy), activePt, 2f)
    drawLabel("PF / PM = e = ${String.format("%.2f", e)}", Offset(size.width / 2f, 34f), col, 19f, bold = true, center = true, withBg = true)
}

private fun DrawScope.drawComplexArgand(p: Map<String, Float>, progress: Float) {
    val r = (p["r"] ?: 1.05f).coerceIn(0.6f, 1.35f)
    val thetaDeg = p["theta"] ?: 45f
    val n = (p["n"] ?: 5f).toInt().coerceIn(1, 8)
    val cx = size.width / 2f
    val cy = size.height * 0.54f
    val unitPx = minOf(size.width, size.height) * 0.22f

    // Real & Imag axes + Unit circle
    drawLine(Color(0xFF334155), Offset(28f, cy), Offset(size.width - 28f, cy), 2f)
    drawLine(Color(0xFF334155), Offset(cx, 38f), Offset(cx, size.height - 28f), 2f)
    drawCircle(Color(0xFF23385C), unitPx, Offset(cx, cy), style = Stroke(2f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f))))

    var prev = Offset(cx + unitPx, cy)
    val stepProgress = (progress * (n + 1)).coerceIn(0f, n.toFloat())
    for (k in 1..n) {
        if (k > stepProgress + 0.01f) break
        val rad = k * thetaDeg * PI.toFloat() / 180f
        val mag = unitPx * r.pow(k).coerceAtMost(1.85f)
        val pt = Offset(cx + mag * cos(rad), cy - mag * sin(rad))
        drawLine(MathsIndigo.copy(alpha = 0.65f), prev, pt, 2.5f)
        drawArrow2D(Offset(cx, cy), pt, if (k == n) LuxuryGold else PhysicsCyan, strokeWidth = if (k == n) 4.5f else 2.5f)
        drawShadedSphere(pt, if (k == n) 10f else 6f, if (k == n) LuxuryGold else PhysicsCyan, glow = k == n)
        prev = pt
    }
    drawLabel("De Moivre: zⁿ = rⁿ∠nθ  (n = $n)", Offset(size.width / 2f, 34f), ChampagneGold, 19f, bold = true, center = true, withBg = true)
}

private fun DrawScope.drawRollingSlipping(p: Map<String, Float>, progress: Float) {
    val v0 = p["v0"] ?: 12f
    val w0R = p["w0R"] ?: 4f
    val groundY = size.height * 0.72f
    val wheelR = 54f
    val x = 80f + progress * (size.width - 160f)
    val spinAngle = progress * (3f + w0R * 0.45f) * 2f * PI.toFloat()

    // Road line
    drawLine(Color(0xFF64748B), Offset(24f, groundY), Offset(size.width - 24f, groundY), 6f)
    // Rolling solid cylinder/disc
    val center = Offset(x, groundY - wheelR)
    drawCircle(PhysicsCyan.copy(alpha = 0.25f), wheelR, center)
    drawCircle(PhysicsCyan, wheelR, center, style = Stroke(5f))
    for (i in 0..3) {
        val a = spinAngle + i * PI.toFloat() / 2f
        drawLine(ChampagneGold, center, Offset(center.x + cos(a) * wheelR, center.y + sin(a) * wheelR), 3.5f)
    }
    drawShadedSphere(center, 10f, LuxuryGold)
    // Velocity & friction arrows
    drawArrow2D(center, Offset(center.x + 68f, center.y), VerifiedMint, 5f)
    val slipping = abs(v0 - w0R) > 0.3f && progress < 0.7f
    if (slipping) {
        val dir = if (v0 > w0R) -1f else 1f
        drawArrow2D(Offset(center.x, groundY + 4f), Offset(center.x + dir * 68f, groundY + 4f), DangerRed, 5f)
        drawLabel("SLIPPING! Friction acts to equalize v = ωR", Offset(size.width / 2f, 34f), DangerRed, 18f, bold = true, center = true, withBg = true)
    } else {
        drawLabel("PURE ROLLING ACHIEVED ✓  (v = ωR)", Offset(size.width / 2f, 34f), VerifiedMint, 18f, bold = true, center = true, withBg = true)
    }
}

private fun DrawScope.drawNewmanConformer(p: Map<String, Float>, progress: Float) {
    val deg = (p["dihedral"] ?: 60f) % 360f
    val rad = deg * PI.toFloat() / 180f
    val cx = size.width / 2f
    val cy = size.height * 0.56f
    val bondLen = 78f

    // Back carbon circle (grey ring)
    drawCircle(Color(0xFF475569).copy(alpha = 0.25f), 42f, Offset(cx, cy))
    drawCircle(Color(0xFF94A3B8), 42f, Offset(cx, cy), style = Stroke(4.5f))

    // Back 3 substituents rotating by dihedral angle theta
    for (i in 0..2) {
        val a = -PI.toFloat() / 2f + rad + i * (2f * PI.toFloat() / 3f)
        val start = Offset(cx + cos(a) * 42f, cy + sin(a) * 42f)
        val end = Offset(cx + cos(a) * (bondLen + 26f), cy + sin(a) * (bondLen + 26f))
        drawLine(MathsIndigo, start, end, 6f, StrokeCap.Round)
        drawShadedSphere(end, if (i == 0) 15f else 11f, if (i == 0) BiologyAmber else TextSecondary, label = if (i == 0) "CH₃" else "H")
    }
    // Front 3 substituents fixed
    for (i in 0..2) {
        val a = -PI.toFloat() / 2f + i * (2f * PI.toFloat() / 3f)
        val end = Offset(cx + cos(a) * bondLen, cy + sin(a) * bondLen)
        drawLine(ChemistryEmerald, Offset(cx, cy), end, 6f, StrokeCap.Round)
        drawShadedSphere(end, if (i == 0) 15f else 11f, if (i == 0) LuxuryGold else PhysicsCyan, label = if (i == 0) "CH₃" else "H")
    }
    drawShadedSphere(Offset(cx, cy), 10f, Color.White)
    val label = if ((deg % 120f) < 18f || (deg % 120f) > 102f) "ECLIPSED (High Strain)" else "STAGGERED (Low Energy)"
    drawLabel("Dihedral θ = ${deg.toInt()}° • $label", Offset(cx, 34f), ChampagneGold, 18f, bold = true, center = true, withBg = true)
}
