package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.ui.canvas3d.Camera3D
import com.example.ui.canvas3d.Vec3
import com.example.ui.canvas3d.drawShadedSphere
import com.example.ui.canvas3d.project
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ChemistryEmerald
import com.example.ui.theme.ChemistryEmeraldContainer
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.GoldBorder
import com.example.ui.theme.LuxuryGold
import com.example.ui.theme.MathsIndigo
import com.example.ui.theme.PhysicsCyan
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VerifiedMint
import com.example.ui.theme.VoidObsidian
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Grand 2.5-second 3D Animated Splash Intro:
 * Glowing procedural 3D rotating Atom/DNA-Orbital Sphere with golden light particles
 * and smooth transition into the main dashboard (0 MB video data, Skip Intro button).
 */
@Composable
fun SplashIntroScreen(
    isLiteMode: Boolean = false,
    onFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    var time by remember { mutableFloatStateOf(0f) }
    val fade = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        fade.animateTo(1f, tween(500, easing = FastOutSlowInEasing))
        delay(2500L)
        onFinished()
    }

    LaunchedEffect(Unit) {
        var last = 0L
        while (true) {
            withFrameNanos { now ->
                if (last != 0L) time += (now - last) / 1_000_000_000f
                last = now
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(Color(0xFF102242), DeepNavy, VoidObsidian)
                )
            )
    ) {
        // 3D Atom + DNA Orbital Sphere Canvas
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cam = Camera3D(yaw = time * 0.9f, pitch = 0.34f + sin(time * 0.8f) * 0.14f, zoom = 1.05f)
            val cx = size.width / 2f
            val cy = size.height * 0.43f
            val w = size.width
            val h = size.height * 0.86f

            // Ambient golden core halo
            if (!isLiteMode) {
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(LuxuryGold.copy(alpha = 0.25f), PhysicsCyan.copy(alpha = 0.08f), Color.Transparent),
                        center = Offset(cx, cy),
                        radius = minOf(w, h) * 0.46f
                    ),
                    radius = minOf(w, h) * 0.46f,
                    center = Offset(cx, cy)
                )
            }

            // 3 tilted 3D golden/cyan/emerald orbital rings
            val ringColors = listOf(LuxuryGold, PhysicsCyan, ChemistryEmerald)
            val tilts = listOf(0.45f, -0.55f, 1.15f)
            ringColors.forEachIndexed { rIdx, col ->
                val tilt = tilts[rIdx]
                var prev: Offset? = null
                val segs = if (isLiteMode) 28 else 48
                for (i in 0..segs) {
                    val a = (i.toFloat() / segs) * 2f * PI.toFloat()
                    val x0 = 1.55f * cos(a)
                    val z0 = 1.55f * sin(a)
                    val y = z0 * sin(tilt)
                    val z = z0 * cos(tilt)
                    val pt = cam.project(Vec3(x0, y, z), w, h).screen
                    if (prev != null) {
                        drawLine(col.copy(alpha = 0.72f), prev!!, pt, if (isLiteMode) 2.5f else 3.8f, StrokeCap.Round)
                    }
                    prev = pt
                }
                // Orbiting electron / light orb
                val ea = time * (2.2f + rIdx * 0.55f) + rIdx * 2.1f
                val ex = 1.55f * cos(ea)
                val ez0 = 1.55f * sin(ea)
                val ep = cam.project(Vec3(ex, ez0 * sin(tilt), ez0 * cos(tilt)), w, h).screen
                drawShadedSphere(ep, if (isLiteMode) 10f else 14f, col, glow = !isLiteMode)
            }

            // Inner rotating DNA double-helix spine inside sphere
            val helixSteps = if (isLiteMode) 8 else 14
            for (i in 0..helixSteps) {
                val frac = (i.toFloat() / helixSteps) - 0.5f
                val y = frac * 1.45f
                val ang = frac * 5.2f + time * 2.4f
                val pA = cam.project(Vec3(cos(ang) * 0.42f, y, sin(ang) * 0.42f), w, h).screen
                val pB = cam.project(Vec3(-cos(ang) * 0.42f, y, -sin(ang) * 0.42f), w, h).screen
                drawLine(ChampagneGold.copy(alpha = 0.65f), pA, pB, 2.5f)
                drawCircle(PhysicsCyan, 5f, pA)
                drawCircle(MathsIndigo, 5f, pB)
            }

            // Central glowing nucleus core
            drawShadedSphere(Offset(cx, cy), if (isLiteMode) 18f else 24f, LuxuryGold, glow = !isLiteMode)

            // Floating golden light particles
            val pCount = if (isLiteMode) 10 else 28
            for (i in 0 until pCount) {
                val angle = i * 1.71f + time * 0.42f
                val rad = 1.85f + (i % 4) * 0.35f
                val py = sin(time * 1.1f + i * 0.8f) * 1.6f
                val pt = cam.project(Vec3(cos(angle) * rad, py, sin(angle) * rad), w, h).screen
                val sz = 2.5f + (i % 3) * 1.6f
                drawCircle(ChampagneGold.copy(alpha = 0.45f + 0.3f * sin(time * 3f + i)), sz, pt)
            }
        }

        // Skip Intro Pill (Top Right)
        Surface(
            onClick = onFinished,
            shape = RoundedCornerShape(20.dp),
            color = DeepNavy.copy(alpha = 0.85f),
            border = BorderStroke(1.dp, GoldBorder),
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 48.dp, end = 20.dp)
                .testTag("splash_skip_button")
        ) {
            Text(
                text = "Skip Intro →",
                style = MaterialTheme.typography.labelLarge,
                color = ChampagneGold,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
            )
        }

        // National Digital Initiative Emblem Text (Bottom)
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(horizontal = 24.dp, vertical = 68.dp)
                .alpha(fade.value),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                color = ChemistryEmeraldContainer.copy(alpha = 0.92f),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, VerifiedMint.copy(alpha = 0.65f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Default.Verified, contentDescription = null, tint = VerifiedMint, modifier = Modifier.size(16.dp))
                    Text(
                        text = "Verified Math Lock • Offline Safe Mode • v0.2.0",
                        style = MaterialTheme.typography.labelSmall,
                        color = VerifiedMint,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            Text(
                text = "BHARAT AI VISUAL LAB",
                style = MaterialTheme.typography.headlineMedium,
                color = ChampagneGold,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center
            )
            Text(
                text = "PCMB 3D Cinema • JEE Adv • NEET • Olympiad\nFree Forever for Every Student Across India",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Procedural 60fps • <50 KB/scene • Zero Video Data",
                style = MaterialTheme.typography.labelSmall,
                color = PhysicsCyan
            )
        }
    }
}
