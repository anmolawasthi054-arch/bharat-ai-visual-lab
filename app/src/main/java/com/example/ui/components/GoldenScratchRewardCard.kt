package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.engine.GamificationState
import com.example.ui.theme.CardSlate
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ChemistryEmeraldContainer
import com.example.ui.theme.GoldBorder
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.LuxuryGold
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VerifiedMint
import com.example.ui.theme.VoidObsidian

/**
 * Educational upgrade of the Laxmi Mobile Shop "Golden Digital Card + Scratch Reward".
 * Strictly for NCERT study milestones, bonus XP, exam tips, and shareable QR study posters.
 */
@Composable
fun GoldenScratchRewardCard(
    gamification: GamificationState,
    dailyTip: String,
    isHindi: Boolean,
    onClaimReward: () -> Unit,
    onShareQrPoster: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scratchPoints = remember(gamification.scratchClaimedToday) { mutableStateListOf<Offset>() }
    var strokes by remember(gamification.scratchClaimedToday) { mutableIntStateOf(0) }
    var revealed by remember(gamification.scratchClaimedToday) { mutableStateOf(gamification.scratchClaimedToday) }

    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = CardSlate),
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.5.dp, LuxuryGold)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.CardGiftcard, contentDescription = null, tint = LuxuryGold, modifier = Modifier.size(24.dp))
                    Column {
                        Text(
                            text = if (isHindi) "गोल्डन स्टडी रिवॉर्ड कार्ड" else "Golden Study Milestone Card",
                            style = MaterialTheme.typography.titleMedium,
                            color = ChampagneGold,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "LVL ${gamification.rank.level} • ${gamification.xp} XP • ${gamification.streakDays}d Streak",
                            fontFamily = MonoFontFamily,
                            style = MaterialTheme.typography.labelSmall,
                            color = VerifiedMint
                        )
                    }
                }
                Surface(color = ChemistryEmeraldContainer, shape = RoundedCornerShape(10.dp)) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Default.Verified, null, tint = VerifiedMint, modifier = Modifier.size(14.dp))
                        Text(
                            text = if (revealed) (if (isHindi) "खुला ✓" else "Claimed ✓") else "+30 XP",
                            style = MaterialTheme.typography.labelSmall,
                            color = VerifiedMint,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Finger Scratch-to-Reveal Area
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(124.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Brush.linearGradient(listOf(GoldContainer, VoidObsidian))),
                contentAlignment = Alignment.Center
            ) {
                // Revealed Educational Reward Content underneath foil
                Column(
                    modifier = Modifier.padding(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = if (isHindi) "🎉 आज का बोनस: +30 Visual XP!" else "🎉 Daily Study Bonus: +30 Visual XP!",
                        style = MaterialTheme.typography.titleMedium,
                        color = ChampagneGold,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = dailyTip,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextPrimary,
                        textAlign = TextAlign.Center,
                        maxLines = 3
                    )
                }

                // Interactive Metallic Gold Scratch Foil Overlay
                if (!revealed) {
                    Canvas(
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
                            .pointerInput(Unit) {
                                detectDragGestures(
                                    onDragStart = { offset ->
                                        scratchPoints.add(offset)
                                        strokes++
                                    },
                                    onDrag = { change, _ ->
                                        change.consume()
                                        scratchPoints.add(change.position)
                                        strokes++
                                        if (strokes >= 18 && !revealed) {
                                            revealed = true
                                            onClaimReward()
                                        }
                                    }
                                )
                            }
                            .testTag("golden_scratch_canvas")
                    ) {
                        // Shimmering Saffron-Gold Foil
                        drawRect(
                            brush = Brush.linearGradient(
                                listOf(Color(0xFFB45309), Color(0xFFF59E0B), Color(0xFFFCD34D), Color(0xFFD97706))
                            )
                        )
                        // Subtle diagonal sparkle bands
                        val step = size.width / 6f
                        for (i in -1..6) {
                            drawLine(
                                color = Color.White.copy(alpha = 0.22f),
                                start = Offset(i * step, 0f),
                                end = Offset(i * step - 40f, size.height),
                                strokeWidth = 14f
                            )
                        }
                        // Erased finger trail
                        scratchPoints.forEachIndexed { idx, pt ->
                            val prev = if (idx > 0) scratchPoints[idx - 1] else pt
                            if ((pt - prev).getDistance() < 120f) {
                                drawLine(
                                    color = Color.Transparent,
                                    start = prev,
                                    end = pt,
                                    strokeWidth = 68f,
                                    cap = StrokeCap.Round,
                                    blendMode = BlendMode.Clear
                                )
                            } else {
                                drawCircle(
                                    color = Color.Transparent,
                                    radius = 34f,
                                    center = pt,
                                    blendMode = BlendMode.Clear
                                )
                            }
                        }
                    }
                    Surface(
                        color = VoidObsidian.copy(alpha = 0.72f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = if (isHindi) "उंगली से स्क्रैच करें (+30 XP व ट्रिक)" else "Scratch with finger (+30 XP & Tip)",
                            style = MaterialTheme.typography.labelLarge,
                            color = ChampagneGold,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                        )
                    }
                }
            }

            // Accessible Reveal + Share Printable QR Study Poster Actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (!revealed) {
                    OutlinedButton(
                        onClick = {
                            revealed = true
                            onClaimReward()
                        },
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, GoldBorder),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = ChampagneGold),
                        modifier = Modifier.weight(1f).testTag("golden_reveal_button")
                    ) {
                        Text(if (isHindi) "टैप कर खोलें" else "Tap to Reveal")
                    }
                }
                Button(
                    onClick = onShareQrPoster,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = LuxuryGold, contentColor = VoidObsidian),
                    modifier = Modifier.weight(1.2f).testTag("share_qr_poster_button")
                ) {
                    Icon(Icons.Default.QrCode2, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.size(6.dp))
                    Text(
                        text = if (isHindi) "QR पोस्टर शेयर" else "Share QR Poster",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            Text(
                text = if (isHindi) "ZXing असली स्कैन होने वाला QR • ऑफ़लाइन माइलस्टोन कार्ड" else "Real ZXing scannable QR • Printable study card PNG",
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary
            )
        }
    }
}
