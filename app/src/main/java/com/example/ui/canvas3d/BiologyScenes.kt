package com.example.ui.canvas3d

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
import com.example.ui.theme.PhysicsCyan
import com.example.ui.theme.QuantumViolet
import com.example.ui.theme.TextSecondary
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.roundToInt
import kotlin.math.sin

// ---------- 7. DNA DOUBLE HELIX 3D ----------
fun DrawScope.drawDnaHelix3D(
    cam: Camera3D,
    params: Map<String, Float>,
    progress: Float
) {
    val bpCount = (params["bp"] ?: 16f).roundToInt().coerceIn(8, 28)
    val gcPct = (params["gc"] ?: 50f).roundToInt().coerceIn(20, 80)
    val gcTarget = (bpCount * gcPct) / 100

    val spinOffset = progress * (2.0 * PI).toFloat()
    val heightSpan = 3.8f
    val radius = 0.96f
    val zScale = cam.zoom.coerceIn(0.75f, 1.35f)

    val items = mutableListOf<DepthItem>()
    var prev1: ProjectedPoint? = null
    var prev2: ProjectedPoint? = null

    for (i in 0 until bpCount) {
        val frac = i.toFloat() / (bpCount - 1).coerceAtLeast(1)
        val y = (frac - 0.5f) * heightSpan
        val theta = frac * (bpCount / 10f) * (2.0 * PI).toFloat() + spinOffset

        val p1 = Vec3(radius * cos(theta), y, radius * sin(theta))
        val p2 = Vec3(-radius * cos(theta), y, -radius * sin(theta))
        val proj1 = cam.project(p1, size.width, size.height)
        val proj2 = cam.project(p2, size.width, size.height)

        // Backbones
        if (prev1 != null) {
            items.add(LineItem((prev1.depth + proj1.depth) / 2f, prev1.screen, proj1.screen, PhysicsCyan, 9f))
        }
        if (prev2 != null) {
            items.add(LineItem((prev2.depth + proj2.depth) / 2f, prev2.screen, proj2.screen, BiologyAmber, 9f))
        }
        prev1 = proj1
        prev2 = proj2

        // Base pair rung: deterministic spread of G≡C vs A=T
        val isGc = ((i * gcTarget) / bpCount) != (((i + 1) * gcTarget) / bpCount)
        val mid = Vec3(0f, y, 0f)
        val midProj = cam.project(mid, size.width, size.height)
        val colA = if (isGc) PhysicsCyan else BiologyAmber
        val colB = if (isGc) QuantumViolet else ChemistryEmerald

        items.add(LineItem((proj1.depth + midProj.depth) / 2f, proj1.screen, midProj.screen, colA.copy(alpha = 0.9f), 6f))
        items.add(LineItem((proj2.depth + midProj.depth) / 2f, proj2.screen, midProj.screen, colB.copy(alpha = 0.9f), 6f))
        // Hydrogen bond gap indicator (3 dots for GC, 2 for AT)
        items.add(SphereItem(midProj.depth, midProj.screen, if (isGc) 7f else 5f, Color.White.copy(alpha = 0.85f)))

        // Sugar-phosphate backbone spheres
        items.add(SphereItem(proj1.depth, proj1.screen, 13f * zScale, PhysicsCyan, glow = true))
        items.add(SphereItem(proj2.depth, proj2.screen, 13f * zScale, BiologyAmber, glow = true))
    }

    flushDepthItems(items)
    drawLabel("5′ → 3′ (Cyan)   |   3′ ← 5′ (Amber)", Offset(size.width / 2f, 40f), TextSecondary, 21f, bold = true, center = true, withBg = true)
    drawLabel("A=T (2 H-bonds)  •  G≡C (3 H-bonds)", Offset(size.width / 2f, size.height - 26f), ChemistryEmerald, 21f, bold = true, center = true, withBg = true)
}

fun DrawScope.drawDnaHelix2D(params: Map<String, Float>) {
    val bp = (params["bp"] ?: 16f).roundToInt().coerceIn(8, 32)
    val gcPct = (params["gc"] ?: 50f).roundToInt().coerceIn(20, 80)
    val atPct = 100 - gcPct
    val cx = size.width / 2f

    // Antiparallel ladder schematic
    val leftX = cx - 95f
    val rightX = cx + 95f
    val topY = 85f
    val botY = size.height - 95f
    drawLine(PhysicsCyan, Offset(leftX, topY), Offset(leftX, botY), 10f, cap = StrokeCap.Round)
    drawLine(BiologyAmber, Offset(rightX, topY), Offset(rightX, botY), 10f, cap = StrokeCap.Round)
    drawLabel("5′", Offset(leftX, topY - 18f), PhysicsCyan, 24f, bold = true, center = true)
    drawLabel("3′", Offset(leftX, botY + 32f), PhysicsCyan, 24f, bold = true, center = true)
    drawLabel("3′", Offset(rightX, topY - 18f), BiologyAmber, 24f, bold = true, center = true)
    drawLabel("5′", Offset(rightX, botY + 32f), BiologyAmber, 24f, bold = true, center = true)

    val rows = 6
    for (i in 0 until rows) {
        val y = topY + 25f + i * ((botY - topY - 50f) / (rows - 1))
        val isGc = i % 2 == 0
        drawLine(if (isGc) PhysicsCyan else BiologyAmber, Offset(leftX + 5f, y), Offset(cx - 24f, y), 7f)
        drawLine(if (isGc) QuantumViolet else ChemistryEmerald, Offset(cx + 24f, y), Offset(rightX - 5f, y), 7f)
        drawLabel(if (isGc) "G ≡ C" else "A = T", Offset(cx, y + 8f), Color.White, 22f, bold = true, center = true)
    }

    drawLabel("Pitch = 3.4 nm  |  Step = 0.34 nm  |  Ø = 2.0 nm", Offset(cx, 38f), PhysicsCyan, 20f, bold = true, center = true, withBg = true)
    drawLabel("Chargaff: A=T (${atPct / 2}% ea)  •  G=C (${gcPct / 2}% ea)", Offset(cx, size.height - 28f), ChemistryEmerald, 20f, bold = true, center = true)
}

// ---------- 8. ENZYME LOCK & KEY 3D ----------
fun DrawScope.drawEnzyme3D(
    cam: Camera3D,
    params: Map<String, Float>,
    progress: Float
) {
    val tempC = params["temp"] ?: 37f
    val denatured = tempC > 50f
    val zScale = cam.zoom.coerceIn(0.75f, 1.35f)
    val jitter = if (denatured) sin(progress * 40f) * 0.16f else 0f

    // Sculpted C-shaped enzyme protein globule around active site at (+0.75, 0, 0)
    val lobes = listOf(
        Vec3(-0.75f, 0.72f + jitter, -0.15f) to 0.62f,
        Vec3(-1.05f, 0f - jitter, 0f) to 0.68f,
        Vec3(-0.75f, -0.72f + jitter, 0.15f) to 0.62f,
        Vec3(0.02f, 0.92f + jitter * 1.4f, 0.1f) to 0.50f,
        Vec3(0.02f, -0.92f - jitter * 1.4f, -0.1f) to 0.50f
    )

    val items = mutableListOf<DepthItem>()
    val enzColor = if (denatured) DangerRed else PhysicsCyan
    for ((pos, r) in lobes) {
        val pr = cam.project(pos, size.width, size.height)
        items.add(SphereItem(pr.depth, pr.screen, r * 62f * zScale, enzColor, alpha = if (denatured) 0.75f else 0.92f))
    }

    // Active site glow cleft
    val cleft = cam.project(Vec3(0.18f, 0f, 0f), size.width, size.height)
    val isCatalysis = progress in 0.38f..0.68f && !denatured
    items.add(SphereItem(cleft.depth + 0.1f, cleft.screen, 26f * zScale, if (isCatalysis) BiologyAmber else ChemistryEmerald, alpha = if (isCatalysis) 0.85f else 0.25f, glow = true))

    // Substrate approaches (0..0.42), docks ES complex (0.42..0.68), splits into 2 Products (0.68..1.0)
    if (progress < 0.68f || denatured) {
        val sx = if (denatured) 1.55f + sin(progress * 12f) * 0.2f else {
            val dock = (progress / 0.42f).coerceIn(0f, 1f)
            2.15f * (1f - dock) + 0.32f * dock
        }
        val subPos = cam.project(Vec3(sx, 0f, 0.12f), size.width, size.height)
        items.add(SphereItem(subPos.depth, subPos.screen, 30f * zScale, BiologyAmber, glow = isCatalysis, label = "S"))
    } else {
        val release = ((progress - 0.68f) / 0.32f).coerceIn(0f, 1f)
        val p1 = cam.project(Vec3(0.45f + release * 1.95f, release * 0.72f, 0.18f), size.width, size.height)
        val p2 = cam.project(Vec3(0.45f + release * 1.95f, -release * 0.72f, -0.18f), size.width, size.height)
        items.add(SphereItem(p1.depth, p1.screen, 22f * zScale, ChemistryEmerald, glow = true, label = "P₁"))
        items.add(SphereItem(p2.depth, p2.screen, 22f * zScale, QuantumViolet, glow = true, label = "P₂"))
    }

    flushDepthItems(items)
    val label = when {
        denatured -> "DENATURED (${tempC.toInt()}°C > 50°C)! Active site lost"
        progress < 0.38f -> "E + S  (Lock & Key Recognition)"
        progress < 0.68f -> "ES Complex (Transition State Catalysis)"
        else -> "E + P₁ + P₂  (Products Released)"
    }
    drawLabel(label, Offset(size.width / 2f, 40f), if (denatured) DangerRed else BiologyAmber, 22f, bold = true, center = true, withBg = true)
}

fun DrawScope.drawEnzyme2D(params: Map<String, Float>) {
    // Michaelis-Menten velocity curve V₀ vs [S]
    val sNow = params["substrate"] ?: 30f
    val km = params["km"] ?: 20f
    val tempC = params["temp"] ?: 37f
    val tempFactor = if (tempC <= 37f) exp(-((tempC - 37f) * (tempC - 37f)) / 512f) else exp(-((tempC - 37f) * (tempC - 37f)) / 145f)

    val padL = 66f
    val padR = 40f
    val padT = 65f
    val padB = 64f
    val w = size.width - padL - padR
    val h = size.height - padT - padB
    val ox = padL
    val oy = size.height - padB

    drawArrow2D(Offset(ox, oy), Offset(ox + w + 8f, oy), Color(0xFF4B6B94), 4f)
    drawArrow2D(Offset(ox, oy), Offset(ox, padT - 10f), Color(0xFF4B6B94), 4f)
    drawLabel("V₀", Offset(ox - 24f, padT - 12f), TextSecondary, 22f, bold = true)
    drawLabel("Substrate [S] (mM)", Offset(ox + w / 2f, oy + 40f), TextSecondary, 22f, center = true)

    // Vmax asymptote
    val vMaxY = oy - h * 0.92f * tempFactor.coerceIn(0.08f, 1f)
    drawLine(BiologyAmber.copy(alpha = 0.55f), Offset(ox, vMaxY), Offset(ox + w, vMaxY), 2.5f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f)))
    drawLabel("V_max", Offset(ox + w - 42f, vMaxY - 12f), BiologyAmber, 20f, bold = true)

    val path = Path()
    for (i in 0..50) {
        val sVal = i * 2f // 0..100 mM
        val v = (sVal / (km + sVal)) * tempFactor.coerceIn(0.05f, 1f)
        val px = ox + (sVal / 100f) * w
        val py = oy - v * h * 0.92f
        if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
    }
    drawPath(path, if (tempC > 50f) DangerRed else ChemistryEmerald, style = Stroke(6f, cap = StrokeCap.Round))

    // Km point marker
    val kmX = ox + (km / 100f) * w
    val kmY = oy - (0.5f * tempFactor.coerceIn(0.05f, 1f)) * h * 0.92f
    drawLine(PhysicsCyan.copy(alpha = 0.6f), Offset(kmX, oy), Offset(kmX, kmY), 2f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f)))
    drawLabel("Kₘ=${km.toInt()}", Offset(kmX, oy + 22f), PhysicsCyan, 18f, bold = true, center = true)

    // Current operating point
    val curV = (sNow / (km + sNow)) * tempFactor.coerceIn(0.05f, 1f)
    drawShadedSphere(Offset(ox + (sNow / 100f) * w, oy - curV * h * 0.92f), 12f, BiologyAmber, glow = true)
    drawLabel("Michaelis-Menten Curve (T=${tempC.toInt()}°C)", Offset(size.width / 2f, 38f), TextSecondary, 21f, bold = true, center = true, withBg = true)
}

// ---------- 9. CARDIAC CYCLE & VALVES 3D ----------
fun DrawScope.drawCardiac3D(
    cam: Camera3D,
    progress: Float
) {
    val isAS = progress < 0.16f
    val isVS = progress in 0.16f..0.52f
    val aScale = if (isAS) 0.84f else 1.0f
    val vScale = if (isVS) 0.82f else 1.02f
    val avOpen = !isVS
    val slOpen = isVS

    val zScale = cam.zoom.coerceIn(0.75f, 1.35f)
    val ra = Vec3(-0.78f, 0.72f, 0f)
    val la = Vec3(0.78f, 0.72f, 0f)
    val rv = Vec3(-0.62f, -0.58f, 0.12f)
    val lv = Vec3(0.62f, -0.58f, 0.12f)
    val aortaTop = Vec3(0.25f, 1.55f, -0.25f)
    val pulmTop = Vec3(-0.35f, 1.48f, 0.35f)

    val items = mutableListOf<DepthItem>()

    val raP = cam.project(ra, size.width, size.height)
    val laP = cam.project(la, size.width, size.height)
    val rvP = cam.project(rv, size.width, size.height)
    val lvP = cam.project(lv, size.width, size.height)
    val aoP = cam.project(aortaTop, size.width, size.height)
    val puP = cam.project(pulmTop, size.width, size.height)

    // Vessel conduits
    items.add(LineItem(aoP.depth, lvP.screen, aoP.screen, DangerRed.copy(alpha = 0.8f), 16f))
    items.add(LineItem(puP.depth, rvP.screen, puP.screen, PhysicsCyan.copy(alpha = 0.8f), 14f))
    items.add(LineItem((raP.depth + rvP.depth) / 2f, raP.screen, rvP.screen, PhysicsCyan.copy(alpha = 0.5f), 18f))
    items.add(LineItem((laP.depth + lvP.depth) / 2f, laP.screen, lvP.screen, DangerRed.copy(alpha = 0.5f), 18f))

    // 4 Heart chambers (Right = deoxygenated Cyan/Blue, Left = oxygenated Red/Coral)
    items.add(SphereItem(raP.depth, raP.screen, 44f * aScale * zScale, Color(0xFF29B6F6), glow = isAS, label = "RA"))
    items.add(SphereItem(laP.depth, laP.screen, 44f * aScale * zScale, BiologyCoral, glow = isAS, label = "LA"))
    items.add(SphereItem(rvP.depth, rvP.screen, 52f * vScale * zScale, Color(0xFF0288D1), glow = isVS, label = "RV"))
    items.add(SphereItem(lvP.depth, lvP.screen, 56f * vScale * zScale, DangerRed, glow = isVS, label = "LV"))

    // AV Valves (Tricuspid / Bicuspid) indicator spheres
    val tv = cam.project((ra + rv) * 0.5f, size.width, size.height)
    val bv = cam.project((la + lv) * 0.5f, size.width, size.height)
    val avCol = if (avOpen) ChemistryEmerald else BiologyAmber
    items.add(SphereItem(tv.depth - 0.5f, tv.screen, 13f * zScale, avCol, glow = !avOpen))
    items.add(SphereItem(bv.depth - 0.5f, bv.screen, 13f * zScale, avCol, glow = !avOpen))

    flushDepthItems(items)

    val phaseText = when {
        isAS -> "ATRIAL SYSTOLE (0.1s) • AV OPEN • P-Wave"
        isVS -> "VENTRICULAR SYSTOLE (0.3s) • LUB (S1) • SL OPEN"
        else -> "JOINT DIASTOLE (0.4s) • DUB (S2) • AV FILLING"
    }
    drawLabel(phaseText, Offset(size.width / 2f, 40f), if (isVS) DangerRed else if (isAS) BiologyAmber else ChemistryEmerald, 20f, bold = true, center = true, withBg = true)
    drawLabel("AV Valves: ${if (avOpen) "OPEN" else "CLOSED"}   |   SL Valves: ${if (slOpen) "OPEN" else "CLOSED"}", Offset(size.width / 2f, size.height - 26f), TextSecondary, 20f, bold = true, center = true, withBg = true)
}

fun DrawScope.drawCardiac2D(params: Map<String, Float>, progress: Float) {
    val hr = params["hr"] ?: 75f
    val cx = size.width / 2f
    val cy = size.height * 0.38f
    val rad = minOf(size.width, size.height) * 0.22f

    // NCERT 0.8s Cardiac Cycle Wheel (AS 45°, VS 135°, JD 180°)
    val topLeft = Offset(cx - rad, cy - rad)
    val sz = Size(rad * 2f, rad * 2f)
    drawArc(BiologyAmber, -90f, 45f, false, topLeft, sz, style = Stroke(24f))
    drawArc(DangerRed, -45f, 135f, false, topLeft, sz, style = Stroke(24f))
    drawArc(ChemistryEmerald, 90f, 180f, false, topLeft, sz, style = Stroke(24f))

    // Rotating hand synced to progress
    val handAng = (-90f + progress * 360f) * (PI / 180.0)
    drawArrow2D(Offset(cx, cy), Offset(cx + (rad * 0.82f * cos(handAng)).toFloat(), cy + (rad * 0.82f * sin(handAng)).toFloat()), Color.White, 5f)
    drawLabel("${SciMathEngine.fmt(60.0 / hr, 2)} s", Offset(cx, cy + 8f), Color.White, 22f, bold = true, center = true, withBg = true)

    drawLabel("AS 0.1s", Offset(cx + rad + 26f, cy - rad * 0.65f), BiologyAmber, 18f, bold = true)
    drawLabel("VS 0.3s", Offset(cx + rad + 26f, cy + rad * 0.45f), DangerRed, 18f, bold = true)
    drawLabel("JD 0.4s", Offset(cx - rad - 54f, cy), ChemistryEmerald, 18f, bold = true)

    // Live ECG P-QRS-T waveform strip at bottom
    val ecgL = 40f
    val ecgW = size.width - 80f
    val ecgY = size.height - 62f
    drawLine(Color(0xFF21375A), Offset(ecgL, ecgY), Offset(ecgL + ecgW, ecgY), 2f)

    val ecg = Path()
    for (i in 0..100) {
        val t = i / 100f
        val pWave = -20f * exp(-((t - 0.12f) * (t - 0.12f)) / 0.0012f)
        val qDip = 16f * exp(-((t - 0.24f) * (t - 0.24f)) / 0.00025f)
        val rSpike = -74f * exp(-((t - 0.28f) * (t - 0.28f)) / 0.00035f)
        val sDip = 22f * exp(-((t - 0.32f) * (t - 0.32f)) / 0.00025f)
        val tWave = -28f * exp(-((t - 0.62f) * (t - 0.62f)) / 0.0032f)
        val px = ecgL + t * ecgW
        val py = ecgY + pWave + qDip + rSpike + sDip + tWave
        if (i == 0) ecg.moveTo(px, py) else ecg.lineTo(px, py)
    }
    drawPath(ecg, ChemistryEmerald, style = Stroke(4.5f, cap = StrokeCap.Round))
    val scanX = ecgL + progress * ecgW
    drawLine(BiologyAmber, Offset(scanX, ecgY - 76f), Offset(scanX, ecgY + 26f), 3f)
    drawLabel("P", Offset(ecgL + 0.12f * ecgW, ecgY - 26f), BiologyAmber, 18f, bold = true, center = true)
    drawLabel("QRS", Offset(ecgL + 0.28f * ecgW, ecgY - 82f), DangerRed, 18f, bold = true, center = true)
    drawLabel("T", Offset(ecgL + 0.62f * ecgW, ecgY - 36f), PhysicsCyan, 18f, bold = true, center = true)
}
