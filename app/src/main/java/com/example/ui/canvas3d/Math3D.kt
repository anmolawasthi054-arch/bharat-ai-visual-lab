package com.example.ui.canvas3d

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.sin
import kotlin.math.sqrt

data class Vec3(val x: Float, val y: Float, val z: Float) {
    operator fun plus(o: Vec3) = Vec3(x + o.x, y + o.y, z + o.z)
    operator fun minus(o: Vec3) = Vec3(x - o.x, y - o.y, z - o.z)
    operator fun times(s: Float) = Vec3(x * s, y * s, z * s)
    fun length(): Float = sqrt(x * x + y * y + z * z)
    fun normalized(): Vec3 {
        val l = length()
        return if (l > 1e-5f) Vec3(x / l, y / l, z / l) else Vec3(0f, 1f, 0f)
    }
    fun cross(o: Vec3) = Vec3(
        y * o.z - z * o.y,
        z * o.x - x * o.z,
        x * o.y - y * o.x
    )
}

data class Camera3D(
    val yaw: Float = 0.52f,
    val pitch: Float = 0.34f,
    val zoom: Float = 1.0f
)

data class ProjectedPoint(
    val screen: Offset,
    val depth: Float,
    val scale: Float
)

fun Camera3D.project(
    p: Vec3,
    width: Float,
    height: Float,
    focalScale: Float = 0.36f,
    camDist: Float = 6.2f
): ProjectedPoint {
    val cy = cos(yaw)
    val sy = sin(yaw)
    val cp = cos(pitch)
    val sp = sin(pitch)

    // Rotate around Y (yaw)
    val x1 = p.x * cy - p.z * sy
    val z1 = p.x * sy + p.z * cy
    val y1 = p.y

    // Rotate around X (pitch)
    val y2 = y1 * cp - z1 * sp
    val z2 = y1 * sp + z1 * cp

    val depth = (z2 + camDist).coerceAtLeast(1.1f)
    val fov = minOf(width, height) * focalScale * zoom * 2.1f
    val factor = fov / depth

    return ProjectedPoint(
        screen = Offset(width / 2f + x1 * factor, height / 2f - y2 * factor),
        depth = z2,
        scale = factor
    )
}

fun DrawScope.drawGridFloor3D(
    cam: Camera3D,
    yLevel: Float = -1.1f,
    extent: Float = 3.2f,
    step: Float = 0.8f,
    color: Color = Color(0xFF1D3254)
) {
    var i = -extent
    while (i <= extent + 0.01f) {
        val a1 = cam.project(Vec3(i, yLevel, -extent), size.width, size.height)
        val b1 = cam.project(Vec3(i, yLevel, extent), size.width, size.height)
        drawLine(color, a1.screen, b1.screen, strokeWidth = 1.2f)

        val a2 = cam.project(Vec3(-extent, yLevel, i), size.width, size.height)
        val b2 = cam.project(Vec3(extent, yLevel, i), size.width, size.height)
        drawLine(color, a2.screen, b2.screen, strokeWidth = 1.2f)
        i += step
    }
}

fun DrawScope.drawShadedSphere(
    center: Offset,
    radius: Float,
    baseColor: Color,
    alpha: Float = 1f,
    glow: Boolean = false,
    label: String? = null
) {
    val r = max(2f, radius)
    if (glow) {
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(baseColor.copy(alpha = 0.45f * alpha), Color.Transparent),
                center = center,
                radius = r * 1.9f
            ),
            radius = r * 1.9f,
            center = center
        )
    }
    val lightSpot = Offset(center.x - r * 0.34f, center.y - r * 0.34f)
    val highlight = Color(
        red = (baseColor.red * 0.45f + 0.55f).coerceAtMost(1f),
        green = (baseColor.green * 0.45f + 0.55f).coerceAtMost(1f),
        blue = (baseColor.blue * 0.45f + 0.55f).coerceAtMost(1f),
        alpha = alpha
    )
    val shadow = Color(
        red = baseColor.red * 0.25f,
        green = baseColor.green * 0.25f,
        blue = baseColor.blue * 0.25f,
        alpha = alpha
    )
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(highlight, baseColor.copy(alpha = alpha), shadow),
            center = lightSpot,
            radius = r * 1.45f
        ),
        radius = r,
        center = center
    )
    if (!label.isNullOrBlank()) {
        drawLabel(
            label,
            Offset(center.x, center.y + r * 0.28f),
            Color(0xFF090A0F),
            textSizePx = (r * 0.65f).coerceIn(14f, 28f),
            bold = true,
            center = true
        )
    }
}

fun DrawScope.drawArrow2D(
    start: Offset,
    end: Offset,
    color: Color,
    strokeWidth: Float = 5f,
    headSize: Float = 16f,
    dashed: Boolean = false
) {
    val dx = end.x - start.x
    val dy = end.y - start.y
    val len = sqrt(dx * dx + dy * dy)
    if (len < 4f) return
    val ux = dx / len
    val uy = dy / len
    val hs = minOf(headSize, len * 0.45f)

    drawLine(
        color = color,
        start = start,
        end = Offset(end.x - ux * hs * 0.5f, end.y - uy * hs * 0.5f),
        strokeWidth = strokeWidth,
        cap = StrokeCap.Round,
        pathEffect = if (dashed) PathEffect.dashPathEffect(floatArrayOf(12f, 8f)) else null
    )
    val perpX = -uy
    val perpY = ux
    val path = Path().apply {
        moveTo(end.x, end.y)
        lineTo(end.x - ux * hs + perpX * hs * 0.45f, end.y - uy * hs + perpY * hs * 0.45f)
        lineTo(end.x - ux * hs - perpX * hs * 0.45f, end.y - uy * hs - perpY * hs * 0.45f)
        close()
    }
    drawPath(path, color)
}

fun DrawScope.drawArrow3D(
    cam: Camera3D,
    from: Vec3,
    to: Vec3,
    color: Color,
    strokeWidth: Float = 5f,
    label: String? = null,
    dashed: Boolean = false
) {
    val p1 = cam.project(from, size.width, size.height)
    val p2 = cam.project(to, size.width, size.height)
    drawArrow2D(p1.screen, p2.screen, color, strokeWidth, headSize = 15f, dashed = dashed)
    if (!label.isNullOrBlank()) {
        drawLabel(label, Offset(p2.screen.x + 8f, p2.screen.y - 6f), color, textSizePx = 28f, bold = true)
    }
}

fun DrawScope.drawBond3D(
    cam: Camera3D,
    a: Vec3,
    b: Vec3,
    color: Color = Color(0xFFB0C4DE),
    thickness: Float = 8f,
    dashed: Boolean = false
) {
    val p1 = cam.project(a, size.width, size.height)
    val p2 = cam.project(b, size.width, size.height)
    drawLine(
        color = color.copy(alpha = if (dashed) 0.72f else 0.92f),
        start = p1.screen,
        end = p2.screen,
        strokeWidth = thickness,
        cap = StrokeCap.Round,
        pathEffect = if (dashed) PathEffect.dashPathEffect(floatArrayOf(12f, 10f)) else null
    )
    if (!dashed) {
        drawLine(
            color = Color.White.copy(alpha = 0.25f),
            start = p1.screen,
            end = p2.screen,
            strokeWidth = max(1.5f, thickness * 0.28f),
            cap = StrokeCap.Round
        )
    }
}

fun DrawScope.drawLabel(
    text: String,
    position: Offset,
    color: Color,
    textSizePx: Float = 26f,
    bold: Boolean = false,
    center: Boolean = false,
    withBg: Boolean = false
) {
    val paint = Paint().apply {
        isAntiAlias = true
        this.color = color.toArgb()
        textSize = textSizePx
        typeface = if (bold) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
        textAlign = if (center) Paint.Align.CENTER else Paint.Align.LEFT
    }
    if (withBg) {
        val tw = paint.measureText(text)
        val pad = 8f
        val left = if (center) position.x - tw / 2f - pad else position.x - pad
        val rectTop = position.y - textSizePx + 2f
        val rectBottom = position.y + 8f
        val bgPaint = Paint().apply {
            isAntiAlias = true
            this.color = android.graphics.Color.argb(175, 10, 18, 34)
        }
        drawContext.canvas.nativeCanvas.drawRoundRect(left, rectTop, left + tw + pad * 2f, rectBottom, 10f, 10f, bgPaint)
    }
    drawContext.canvas.nativeCanvas.drawText(text, position.x, position.y, paint)
}

fun DrawScope.drawPoly3D(
    cam: Camera3D,
    pts: List<Vec3>,
    fillColor: Color,
    strokeColor: Color? = null,
    strokeWidth: Float = 2f
) {
    if (pts.size < 3) return
    val proj = pts.map { cam.project(it, size.width, size.height).screen }
    val path = Path().apply {
        moveTo(proj[0].x, proj[0].y)
        for (i in 1 until proj.size) lineTo(proj[i].x, proj[i].y)
        close()
    }
    drawPath(path, fillColor)
    if (strokeColor != null) {
        drawPath(path, strokeColor, style = Stroke(width = strokeWidth))
    }
}

sealed class DepthItem(val depth: Float)
class SphereItem(depth: Float, val screen: Offset, val radius: Float, val color: Color, val alpha: Float = 1f, val glow: Boolean = false, val label: String? = null) : DepthItem(depth)
class LineItem(depth: Float, val a: Offset, val b: Offset, val color: Color, val width: Float, val dashed: Boolean = false) : DepthItem(depth)
class PolyItem(depth: Float, val pts: List<Offset>, val fill: Color, val stroke: Color? = null) : DepthItem(depth)

fun DrawScope.flushDepthItems(items: List<DepthItem>) {
    items.sortedByDescending { it.depth }.forEach { item ->
        when (item) {
            is PolyItem -> {
                val p = Path().apply {
                    moveTo(item.pts[0].x, item.pts[0].y)
                    for (i in 1 until item.pts.size) lineTo(item.pts[i].x, item.pts[i].y)
                    close()
                }
                drawPath(p, item.fill)
                if (item.stroke != null) drawPath(p, item.stroke, style = Stroke(2f))
            }
            is LineItem -> {
                drawLine(
                    color = item.color,
                    start = item.a,
                    end = item.b,
                    strokeWidth = item.width,
                    cap = StrokeCap.Round,
                    pathEffect = if (item.dashed) PathEffect.dashPathEffect(floatArrayOf(10f, 8f)) else null
                )
            }
            is SphereItem -> {
                drawShadedSphere(item.screen, item.radius, item.color, item.alpha, item.glow)
                if (!item.label.isNullOrBlank()) {
                    drawLabel(
                        item.label,
                        Offset(item.screen.x, item.screen.y + item.radius * 0.28f),
                        Color(0xFF060A13),
                        textSizePx = (item.radius * 0.72f).coerceIn(18f, 34f),
                        bold = true,
                        center = true
                    )
                }
            }
        }
    }
}
