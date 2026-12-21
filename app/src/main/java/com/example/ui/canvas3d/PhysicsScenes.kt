package com.example.ui.canvas3d

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.engine.SciMathEngine
import com.example.ui.theme.BiologyAmber
import com.example.ui.theme.ChemistryEmerald
import com.example.ui.theme.DangerRed
import com.example.ui.theme.PhysicsCyan
import com.example.ui.theme.TextSecondary
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

// ---------- 1. PROJECTILE MOTION ----------
fun DrawScope.drawProjectile3D(
    cam: Camera3D,
    params: Map<String, Float>,
    progress: Float,
    gravity: Double
) {
    val u = (params["u"] ?: 28f).toDouble()
    val thetaDeg = (params["theta"] ?: 45f).toDouble()
    val rad = thetaDeg * PI / 180.0
    val ux = u * cos(rad)
    val uy = u * sin(rad)
    val tFlight = (2.0 * uy) / gravity
    val range = (ux * tFlight).coerceAtLeast(1.0)
    val hMax = (uy * uy) / (2.0 * gravity)

    val normScale = 4.6f / maxOf(range.toFloat(), 45f)
    val yBase = -1.0f
    val xStart = -(range.toFloat() * normScale) / 2f

    drawGridFloor3D(cam, yLevel = yBase, extent = 3.1f, step = 0.775f)

    // Launch pedestal
    val startP = Vec3(xStart, yBase, 0f)
    val endP = Vec3(xStart + range.toFloat() * normScale, yBase, 0f)
    drawBond3D(cam, startP, endP, Color(0xFF2B4A73), thickness = 4f, dashed = true)

    // Full parabola path (translucent guide)
    val fullPath = Path()
    val steps = 48
    for (i in 0..steps) {
        val frac = i.toDouble() / steps
        val t = frac * tFlight
        val x = xStart + (ux * t).toFloat() * normScale
        val y = yBase + (uy * t - 0.5 * gravity * t * t).toFloat() * normScale
        val sp = cam.project(Vec3(x, y, 0f), size.width, size.height).screen
        if (i == 0) fullPath.moveTo(sp.x, sp.y) else fullPath.lineTo(sp.x, sp.y)
    }
    drawPath(
        fullPath,
        Color(0xFF1D4D6B),
        style = Stroke(width = 4f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f)))
    )

    // Active traced arc up to progress
    val activePath = Path()
    val curT = progress.toDouble() * tFlight
    val activeSteps = (steps * progress).toInt().coerceAtLeast(1)
    for (i in 0..activeSteps) {
        val t = (i.toDouble() / steps) * tFlight
        val x = xStart + (ux * t).toFloat() * normScale
        val y = yBase + (uy * t - 0.5 * gravity * t * t).toFloat() * normScale
        val sp = cam.project(Vec3(x, y, 0f), size.width, size.height).screen
        if (i == 0) activePath.moveTo(sp.x, sp.y) else activePath.lineTo(sp.x, sp.y)
    }
    drawPath(activePath, PhysicsCyan, style = Stroke(width = 7f, cap = StrokeCap.Round))

    // Current ball position
    val px = xStart + (ux * curT).toFloat() * normScale
    val py = yBase + (uy * curT - 0.5 * gravity * curT * curT).toFloat() * normScale
    val ballPos = Vec3(px, py, 0f)
    val shadowPos = Vec3(px, yBase, 0f)

    // Vertical drop guide & shadow
    drawBond3D(cam, ballPos, shadowPos, BiologyAmber.copy(alpha = 0.5f), thickness = 3f, dashed = true)
    val shadowScreen = cam.project(shadowPos, size.width, size.height)
    drawCircle(Color.Black.copy(alpha = 0.45f), radius = 14f * (shadowScreen.scale / 70f).coerceIn(0.6f, 1.4f), center = shadowScreen.screen)

    // Live velocity components & gravity vector
    val vy = uy - gravity * curT
    val vScale = 0.025f
    drawArrow3D(cam, ballPos, Vec3(px + (ux * vScale).toFloat(), py, 0f), ChemistryEmerald, 5f, "vₓ")
    drawArrow3D(cam, ballPos, Vec3(px, py + (vy * vScale).toFloat(), 0f), BiologyAmber, 5f, "vᵧ")
    drawArrow3D(cam, ballPos, Vec3(px, py - 0.65f, 0f), DangerRed, 5f, "g")

    // Peak marker
    val peakPos = Vec3(xStart + (range * 0.5).toFloat() * normScale, yBase + hMax.toFloat() * normScale, 0f)
    val peakProj = cam.project(peakPos, size.width, size.height)
    drawCircle(BiologyAmber, radius = 6f, center = peakProj.screen)
    drawLabel("H=${SciMathEngine.fmt(hMax, 1)}m", Offset(peakProj.screen.x, peakProj.screen.y - 16f), BiologyAmber, 22f, bold = true, center = true, withBg = true)

    // Ball sphere
    val ballProj = cam.project(ballPos, size.width, size.height)
    drawShadedSphere(ballProj.screen, 22f * cam.zoom.coerceIn(0.75f, 1.45f), PhysicsCyan, glow = true)
    drawLabel("R=${SciMathEngine.fmt(range, 1)}m", cam.project(Vec3(0f, yBase - 0.15f, 0.25f), size.width, size.height).screen, TextSecondary, 24f, bold = true, center = true, withBg = true)
}

fun DrawScope.drawProjectile2D(
    params: Map<String, Float>,
    progress: Float,
    gravity: Double
) {
    val u = (params["u"] ?: 28f).toDouble()
    val thetaDeg = (params["theta"] ?: 45f).toDouble()
    val rad = thetaDeg * PI / 180.0
    val ux = u * cos(rad)
    val uy = u * sin(rad)
    val tFlight = (2.0 * uy) / gravity
    val range = ux * tFlight
    val hMax = (uy * uy) / (2.0 * gravity)

    val padL = 70f
    val padR = 45f
    val padT = 55f
    val padB = 68f
    val plotW = size.width - padL - padR
    val plotH = size.height - padT - padB
    val ox = padL
    val oy = size.height - padB

    val maxX = maxOf(range, 20.0) * 1.12
    val maxY = maxOf(hMax, 10.0) * 1.25
    val sx = plotW / maxX.toFloat()
    val sy = plotH / maxY.toFloat()

    // Axes
    drawArrow2D(Offset(ox, oy), Offset(ox + plotW + 10f, oy), Color(0xFF4B6B94), 4f)
    drawArrow2D(Offset(ox, oy), Offset(ox, padT - 15f), Color(0xFF4B6B94), 4f)
    drawLabel("x (m)", Offset(ox + plotW - 12f, oy + 32f), TextSecondary, 22f, center = true)
    drawLabel("y (m)", Offset(ox - 10f, padT - 24f), TextSecondary, 22f, center = true)

    // Grid lines
    for (i in 1..4) {
        val gy = oy - plotH * (i / 4f)
        drawLine(Color(0xFF172742), Offset(ox, gy), Offset(ox + plotW, gy), 1.5f)
    }

    // Parabola curve
    val path = Path()
    for (i in 0..50) {
        val t = (i / 50.0) * tFlight
        val x = ox + (ux * t).toFloat() * sx
        val y = oy - (uy * t - 0.5 * gravity * t * t).toFloat() * sy
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    drawPath(path, PhysicsCyan, style = Stroke(6f, cap = StrokeCap.Round))

    // Current marker + tangent velocity
    val curT = progress * tFlight
    val cx = ox + (ux * curT).toFloat() * sx
    val cy = oy - (uy * curT - 0.5 * gravity * curT * curT).toFloat() * sy
    val vy = uy - gravity * curT

    drawLine(BiologyAmber.copy(alpha = 0.6f), Offset(cx, cy), Offset(cx, oy), 2.5f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f)))
    drawArrow2D(Offset(cx, cy), Offset(cx + (ux * 2.1).toFloat(), cy), ChemistryEmerald, 5f)
    drawArrow2D(Offset(cx, cy), Offset(cx, cy - (vy * 2.1).toFloat()), BiologyAmber, 5f)
    drawShadedSphere(Offset(cx, cy), 14f, PhysicsCyan, glow = true)

    // Hmax & Range callouts
    val hx = ox + (range * 0.5).toFloat() * sx
    val hy = oy - hMax.toFloat() * sy
    drawLine(BiologyAmber.copy(alpha = 0.5f), Offset(hx, oy), Offset(hx, hy), 2f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f)))
    drawLabel("H = ${SciMathEngine.fmt(hMax, 1)} m", Offset(hx, hy - 14f), BiologyAmber, 24f, bold = true, center = true, withBg = true)
    drawLabel("R = ${SciMathEngine.fmt(range, 1)} m", Offset(ox + (range * 0.5).toFloat() * sx, oy + 34f), PhysicsCyan, 24f, bold = true, center = true)
    drawLabel("θ=${thetaDeg.toInt()}°", Offset(ox + 64f, oy - 22f), ChemistryEmerald, 22f, bold = true)
}

// ---------- 2. INCLINED PLANE & FRICTION ----------
fun DrawScope.drawInclinedPlane3D(
    cam: Camera3D,
    params: Map<String, Float>,
    progress: Float,
    gravity: Double
) {
    val thetaDeg = (params["theta"] ?: 30f).toDouble()
    val mu = (params["mu"] ?: 0.25f).toDouble()
    val rad = thetaDeg * PI / 180.0
    val isSliding = kotlin.math.tan(rad) > mu

    drawGridFloor3D(cam, yLevel = -1.1f, extent = 3.1f, step = 0.775f)

    val wLen = 3.6f
    val wH = (wLen * sin(rad)).toFloat().coerceAtMost(2.4f)
    val wBase = (wLen * cos(rad)).toFloat()
    val x0 = -wBase / 2f
    val y0 = -1.05f
    val zF = 0.9f
    val zB = -0.9f

    val pBLF = Vec3(x0, y0, zF)
    val pBLB = Vec3(x0, y0, zB)
    val pBRF = Vec3(x0 + wBase, y0, zF)
    val pBRB = Vec3(x0 + wBase, y0, zB)
    val pTF = Vec3(x0, y0 + wH, zF)
    val pTB = Vec3(x0, y0 + wH, zB)

    // Wedge faces
    drawPoly3D(cam, listOf(pBLB, pBRB, pTB), Color(0xFF152945), Color(0xFF2B4D7A))
    drawPoly3D(cam, listOf(pBLF, pBRF, pBRB, pBLB), Color(0xFF102036))
    drawPoly3D(cam, listOf(pTF, pTB, pBRB, pBRF), Color(0xFF1B3557), PhysicsCyan.copy(alpha = 0.4f), 2.5f)
    drawPoly3D(cam, listOf(pBLF, pBRF, pTF), Color(0xFF1E3A5F).copy(alpha = 0.92f), PhysicsCyan.copy(alpha = 0.7f), 2.5f)

    // Block sliding position along incline
    val slideFrac = if (isSliding) (0.14f + progress * 0.68f) else 0.36f
    val slopeDir = Vec3(cos(rad).toFloat(), -sin(rad).toFloat(), 0f)
    val normalDir = Vec3(sin(rad).toFloat(), cos(rad).toFloat(), 0f)
    val bCenterBase = Vec3(x0, y0 + wH, 0f) + slopeDir * (slideFrac * sqrt(wBase * wBase + wH * wH))
    val hs = 0.30f
    val bCenter = bCenterBase + normalDir * hs

    // Block cube vertices
    fun corner(s: Float, n: Float, z: Float) = bCenter + slopeDir * s + normalDir * n + Vec3(0f, 0f, z)
    val blockColor = if (isSliding) PhysicsCyan else ChemistryEmerald
    val c1 = corner(-hs, -hs, hs)
    val c2 = corner(hs, -hs, hs)
    val c3 = corner(hs, hs, hs)
    val c4 = corner(-hs, hs, hs)
    val c5 = corner(-hs, -hs, -hs)
    val c6 = corner(hs, -hs, -hs)
    val c7 = corner(hs, hs, -hs)
    val c8 = corner(-hs, hs, -hs)

    drawPoly3D(cam, listOf(c5, c6, c7, c8), blockColor.copy(alpha = 0.45f), blockColor)
    drawPoly3D(cam, listOf(c4, c3, c7, c8), blockColor.copy(alpha = 0.85f), Color.White.copy(alpha = 0.6f))
    drawPoly3D(cam, listOf(c2, c6, c7, c3), blockColor.copy(alpha = 0.65f), blockColor)
    drawPoly3D(cam, listOf(c1, c2, c3, c4), blockColor.copy(alpha = 0.78f), Color.White.copy(alpha = 0.7f))

    // Force Vectors
    drawArrow3D(cam, bCenter, bCenter + Vec3(0f, -1.05f, 0f), DangerRed, 5.5f, "mg")
    drawArrow3D(cam, bCenter, bCenter + normalDir * (0.95f * cos(rad).toFloat()), PhysicsCyan, 5.5f, "N")
    drawArrow3D(cam, bCenter, bCenter + slopeDir * (0.95f * sin(rad).toFloat() + 0.25f), BiologyAmber, 5f, "mg·sinθ")
    drawArrow3D(cam, bCenter, bCenter + slopeDir * (-0.72f), ChemistryEmerald, 5f, "f")

    val statusText = if (isSliding) "SLIDING (tanθ > μ)" else "REST (tanθ ≤ μ)"
    drawLabel(statusText, Offset(size.width / 2f, 44f), if (isSliding) PhysicsCyan else ChemistryEmerald, 26f, bold = true, center = true, withBg = true)
}

fun DrawScope.drawInclinedPlane2D(
    params: Map<String, Float>,
    progress: Float,
    gravity: Double
) {
    val m = (params["mass"] ?: 5f).toDouble()
    val thetaDeg = (params["theta"] ?: 30f).toDouble()
    val mu = (params["mu"] ?: 0.25f).toDouble()
    val rad = thetaDeg * PI / 180.0
    val mgSin = m * gravity * sin(rad)
    val normal = m * gravity * cos(rad)
    val isSliding = mgSin > mu * normal

    val cx = size.width / 2f
    val baseY = size.height - 80f
    val baseLen = size.width * 0.68f
    val leftX = cx - baseLen / 2f
    val topH = (baseLen * kotlin.math.tan(rad)).toFloat().coerceAtMost(size.height * 0.52f)

    // Triangle wedge
    val wedge = Path().apply {
        moveTo(leftX, baseY)
        lineTo(leftX + baseLen, baseY)
        lineTo(leftX, baseY - topH)
        close()
    }
    drawPath(wedge, Color(0xFF142847))
    drawPath(wedge, PhysicsCyan.copy(alpha = 0.65f), style = Stroke(4f))

    // Slope vector in screen space
    val dx = baseLen
    val dy = topH
    val hyp = sqrt(dx * dx + dy * dy)
    val ux = dx / hyp
    val uy = dy / hyp // downward along slope
    val nx = uy
    val ny = -ux // outward normal (up-right)

    val frac = if (isSliding) (0.28f + progress * 0.42f) else 0.45f
    val bx = leftX + ux * hyp * frac + nx * 28f
    val by = (baseY - topH) + uy * hyp * frac + ny * 28f
    val center = Offset(bx, by)

    // Rotated block rectangle
    val half = 26f
    val rectPath = Path().apply {
        moveTo(bx - ux * half - nx * half, by - uy * half - ny * half)
        lineTo(bx + ux * half - nx * half, by + uy * half - ny * half)
        lineTo(bx + ux * half + nx * half, by + uy * half + ny * half)
        lineTo(bx - ux * half + nx * half, by - uy * half + ny * half)
        close()
    }
    drawPath(rectPath, if (isSliding) PhysicsCyan.copy(alpha = 0.85f) else ChemistryEmerald.copy(alpha = 0.85f))
    drawPath(rectPath, Color.White, style = Stroke(3f))

    // Classic NCERT FBD arrows
    drawArrow2D(center, Offset(bx, by + 105f), DangerRed, 6f)
    drawLabel("mg", Offset(bx + 10f, by + 112f), DangerRed, 24f, bold = true)
    drawArrow2D(center, Offset(bx + nx * 92f, by + ny * 92f), PhysicsCyan, 6f)
    drawLabel("N", Offset(bx + nx * 102f, by + ny * 102f), PhysicsCyan, 24f, bold = true)
    drawArrow2D(center, Offset(bx - ux * 78f, by - uy * 78f), ChemistryEmerald, 6f)
    drawLabel("f", Offset(bx - ux * 92f, by - uy * 92f), ChemistryEmerald, 24f, bold = true)
    drawArrow2D(center, Offset(bx + ux * 88f, by + uy * 88f), BiologyAmber, 6f)
    drawLabel("mg sinθ", Offset(bx + ux * 92f + 4f, by + uy * 92f + 16f), BiologyAmber, 22f, bold = true)
    drawArrow2D(center, Offset(bx - nx * 82f, by - ny * 82f), Color(0xFF90A4AE), 4f, dashed = true)
    drawLabel("θ=${thetaDeg.toInt()}°", Offset(leftX + baseLen - 95f, baseY - 14f), TextSecondary, 24f, bold = true)
}

// ---------- 3. ELECTRIC DIPOLE FIELD 3D ----------
fun DrawScope.drawElectricDipole3D(
    cam: Camera3D,
    params: Map<String, Float>,
    progress: Float
) {
    val sepScale = (params["sep"] ?: 4f) / 10f
    val halfD = (0.85f + sepScale * 0.65f)
    val qPos = Vec3(halfD, 0f, 0f)
    val qNeg = Vec3(-halfD, 0f, 0f)

    // Field lines rotated in 4 azimuth planes around X-axis
    val planes = listOf(0f, 0.78f, 1.57f, 2.35f)
    val radii = listOf(1.1f, 1.9f, 2.75f)
    for (az in planes) {
        val caz = cos(az)
        val saz = sin(az)
        for (loopR in radii) {
            val pathPos = Path()
            val pathNeg = Path()
            val pts = 28
            for (i in 0..pts) {
                val t = i.toFloat() / pts
                val ang = t * PI.toFloat() // 0 at +q, PI at -q
                val x = halfD * cos(ang) * (1f + 0.35f * sin(ang) * loopR * 0.35f)
                val radial = loopR * sin(ang) * sin(ang)
                val y = radial * caz
                val z = radial * saz
                val sp1 = cam.project(Vec3(x, y, z), size.width, size.height).screen
                val sp2 = cam.project(Vec3(x, -y, -z), size.width, size.height).screen
                if (i == 0) {
                    pathPos.moveTo(sp1.x, sp1.y)
                    pathNeg.moveTo(sp2.x, sp2.y)
                } else {
                    pathPos.lineTo(sp1.x, sp1.y)
                    pathNeg.lineTo(sp2.x, sp2.y)
                }
            }
            val alpha = (0.55f - loopR * 0.1f).coerceAtLeast(0.22f)
            drawPath(pathPos, PhysicsCyan.copy(alpha = alpha), style = Stroke(2.6f))
            drawPath(pathNeg, PhysicsCyan.copy(alpha = alpha * 0.8f), style = Stroke(2.2f))

            // Animated moving field pulse bead from +q to -q
            val pulseAng = ((progress + loopR * 0.17f + az * 0.1f) % 1f) * PI.toFloat()
            val px = halfD * cos(pulseAng) * (1f + 0.35f * sin(pulseAng) * loopR * 0.35f)
            val prad = loopR * sin(pulseAng) * sin(pulseAng)
            val bead = cam.project(Vec3(px, prad * caz, prad * saz), size.width, size.height).screen
            drawCircle(BiologyAmber.copy(alpha = 0.85f), radius = 4.5f, center = bead)
        }
    }

    // Dipole moment arrow p from -q to +q
    drawArrow3D(cam, Vec3(-halfD * 0.72f, 0f, 0f), Vec3(halfD * 0.72f, 0f, 0f), ChemistryEmerald, 6f, "p⃗")

    // Equatorial plane marker
    val eqTop = cam.project(Vec3(0f, 1.85f, 0f), size.width, size.height).screen
    val eqBot = cam.project(Vec3(0f, -1.85f, 0f), size.width, size.height).screen
    drawLine(BiologyAmber.copy(alpha = 0.35f), eqTop, eqBot, 2f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f)))

    // Spheres depth sorted
    val pPos = cam.project(qPos, size.width, size.height)
    val pNeg = cam.project(qNeg, size.width, size.height)
    flushDepthItems(
        listOf(
            SphereItem(pPos.depth, pPos.screen, 30f * cam.zoom.coerceIn(0.8f, 1.3f), BiologyAmber, glow = true, label = "+q"),
            SphereItem(pNeg.depth, pNeg.screen, 30f * cam.zoom.coerceIn(0.8f, 1.3f), PhysicsCyan, glow = true, label = "−q")
        )
    )
}

fun DrawScope.drawElectricDipole2D(params: Map<String, Float>) {
    val cy = size.height / 2f
    val cx = size.width / 2f
    val d = 80f

    // Dipole axis
    drawLine(Color(0xFF2F4A73), Offset(40f, cy), Offset(size.width - 40f, cy), 2.5f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f)))
    // Equatorial line
    drawLine(Color(0xFF2F4A73), Offset(cx, 35f), Offset(cx, size.height - 35f), 2.5f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f)))

    drawArrow2D(Offset(cx - d + 24f, cy), Offset(cx + d - 24f, cy), ChemistryEmerald, 5f)
    drawLabel("p⃗", Offset(cx, cy - 16f), ChemistryEmerald, 24f, bold = true, center = true)

    drawShadedSphere(Offset(cx - d, cy), 26f, PhysicsCyan, glow = true)
    drawLabel("−q", Offset(cx - d, cy + 8f), Color(0xFF060A13), 24f, bold = true, center = true)

    drawShadedSphere(Offset(cx + d, cy), 26f, BiologyAmber, glow = true)
    drawLabel("+q", Offset(cx + d, cy + 8f), Color(0xFF060A13), 24f, bold = true, center = true)

    // Axial field vector (2kp/r³)
    val axPt = Offset(size.width - 105f, cy)
    drawArrow2D(axPt, Offset(axPt.x + 76f, cy), BiologyAmber, 6f)
    drawLabel("E_axial = 2kp/r³", Offset(axPt.x - 10f, cy - 22f), BiologyAmber, 22f, bold = true, center = true, withBg = true)

    // Equatorial field vector (antiparallel to p)
    val eqPt = Offset(cx, 92f)
    drawArrow2D(eqPt, Offset(eqPt.x - 52f, eqPt.y), PhysicsCyan, 6f)
    drawLabel("E_eq = kp/r³ (anti-parallel)", Offset(cx, 56f), PhysicsCyan, 22f, bold = true, center = true, withBg = true)
}
