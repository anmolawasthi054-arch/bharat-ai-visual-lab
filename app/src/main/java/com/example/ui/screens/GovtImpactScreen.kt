package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.engine.AdminSnapshot
import com.example.model.AppLanguage
import com.example.ui.theme.CardSlate
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ChemistryEmeraldContainer
import com.example.ui.theme.ElevatedSlate
import com.example.ui.theme.GoldBorder
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.LuxuryGold
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.PhysicsCyan
import com.example.ui.theme.SurfaceStroke
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VerifiedMint
import com.example.ui.theme.VoidObsidian
import kotlin.math.roundToInt

@Composable
fun GovtImpactScreen(
    language: AppLanguage,
    isOnline: Boolean,
    adminSnapshot: AdminSnapshot,
    onBack: () -> Unit,
    onSubmitFeedback: (Int, String) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }
    val isHindi = language == AppLanguage.HINDI
    var lakhsStudents by remember { mutableFloatStateOf(10f) } // 1..1000 lakh (1000 lakh = 10 crore)
    var stars by remember { mutableIntStateOf(5) }
    var comment by remember { mutableStateOf("") }

    val avgRating = remember(adminSnapshot.feedbacks) {
        if (adminSnapshot.feedbacks.isEmpty()) 0.0
        else adminSnapshot.feedbacks.map { it.rating }.average()
    }
    // Illustrative architectural estimate: MP4 streaming ~45 MB/hr vs procedural ~0.05 MB/scene
    val savedGbPerHr = (lakhsStudents * 100_000.0 * 0.0449) / 1024.0

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 760.dp),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("impact_back_button")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextPrimary)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isHindi) "NEP 2020 एवं सिस्टम मूल्यांकन" else "NEP 2020 & Govt Evaluation Report",
                        style = MaterialTheme.typography.headlineMedium,
                        color = ChampagneGold
                    )
                    Text(
                        text = if (isHindi) "ईमानदार तकनीकी स्थिति, डेटा बचत अनुमान व छात्र समीक्षा" else "Honest Audit, Rural Data Estimator & Student Feedback",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                }
            }
        }

        // Honest Architecture & Online/Offline Status Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = ChemistryEmeraldContainer),
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, VerifiedMint.copy(alpha = 0.6f))
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.AccountBalance, null, tint = VerifiedMint, modifier = Modifier.size(22.dp))
                        Text(
                            text = if (isHindi) "क्लाइंट-साइड प्रोसीजरल 3D इंजन" else "Client-Side Procedural 3D Engine",
                            style = MaterialTheme.typography.titleMedium,
                            color = VerifiedMint,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = if (isHindi) {
                            "नेटवर्क स्थिति: ${if (isOnline) "ऑनलाइन (Live AI उपलब्ध)" else "ऑफ़लाइन (बिल्ट-इन सिम व वॉल्ट सक्रिय)"}। महत्वपूर्ण: ऑनलाइन AI प्रश्न स्कैनिंग हेतु इंटरनेट आवश्यक है; बिना इंटरनेट केवल ऑफ़लाइन सिमुलेशन, गणित इंजन व वॉल्ट काम करते हैं।"
                        } else {
                            "Network Status: ${if (isOnline) "Online (Live AI available)" else "Offline (Built-in sims & Vault active)"}. Transparency note: Cloud AI scanning requires internet; offline mode runs local procedural simulations, deterministic math, and Room Vault."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextPrimary
                    )
                }
            }
        }

        // NEP 2020 Alignment Matrix
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = CardSlate),
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, GoldBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = if (isHindi) "NEP 2020 संरेखण मैट्रिक्स" else "NEP 2020 Alignment Matrix",
                        style = MaterialTheme.typography.titleMedium,
                        color = ChampagneGold
                    )
                    listOf(
                        if (isHindi) "अनुभवात्मक 3D शिक्षा: 24 PCMB सिमुलेशन व 6 OLabs सुरक्षा प्रयोग" else "Experiential 3D Learning: 24 PCMB sims & 6 OLabs safety labs",
                        if (isHindi) "मातृभाषा व सरल बोलचाल: हिंदी माध्यम + देसी बोलचाल उदाहरण" else "Mother-Tongue Support: Hindi Medium + Desi/Bolchal analogies",
                        if (isHindi) "सुगम्य भारत (दिव्यांग): हाई-कंट्रास्ट मोड व ऑडियो-विवरण" else "Sugamya Bharat Divyang: High-contrast toggle & audio descriptions",
                        if (isHindi) "रट्टा-मुक्त मूल्यांकन: 3D वाइवा व मास्टरी प्रमाण-पत्र" else "Zero-Rote Assessment: 3D Viva-Voce & offline mastery certificates"
                    ).forEach { line ->
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Top) {
                            Icon(Icons.Default.CheckCircle, null, tint = VerifiedMint, modifier = Modifier.size(18.dp))
                            Text(line, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                        }
                    }
                }
            }
        }

        // Interactive Rural Data Savings Estimate
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = CardSlate),
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, SurfaceStroke)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = if (isHindi) "ग्रामीण डेटा बचत अनुमानक (अनुमानित)" else "Rural Data Savings Estimator (Illustrative)",
                        style = MaterialTheme.typography.titleMedium,
                        color = PhysicsCyan
                    )
                    Text(
                        text = if (isHindi) "सक्रिय छात्र: ${lakhsStudents.roundToInt()} लाख" else "Simulated Scale: ${lakhsStudents.roundToInt()} Lakh Students",
                        fontFamily = MonoFontFamily,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextPrimary
                    )
                    Slider(
                        value = lakhsStudents,
                        onValueChange = { lakhsStudents = it },
                        valueRange = 1f..500f,
                        colors = SliderDefaults.colors(thumbColor = LuxuryGold, activeTrackColor = LuxuryGold)
                    )
                    Surface(color = VoidObsidian, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(
                                text = "Est. Video Data Saved / Hour: ${"%.0f".format(savedGbPerHr)} TB",
                                fontFamily = MonoFontFamily,
                                style = MaterialTheme.typography.titleMedium,
                                color = VerifiedMint
                            )
                            Text(
                                text = if (isHindi) {
                                    "नोट: यह MP4 वीडियो (~45 MB/घंटा) बनाम प्रोसीजरल ग्राफिक्स पर आधारित अनुमानित तुलना है। क्लाउड AI उपयोग पर सामान्य API लागत लागू होगी।"
                                } else {
                                    "Estimate assumes ~45 MB/hr MP4 streaming vs local procedural rendering. Optional cloud AI calls incur normal API cost."
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                        }
                    }
                }
            }
        }

        // 5-Star Student Feedback Collector
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = CardSlate),
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, GoldBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = if (isHindi) "छात्र रेटिंग व सुझाव (5-स्टार)" else "5-Star Student Feedback",
                            style = MaterialTheme.typography.titleMedium,
                            color = ChampagneGold
                        )
                        if (adminSnapshot.feedbacks.isNotEmpty()) {
                            Surface(color = ElevatedSlate, shape = RoundedCornerShape(8.dp)) {
                                Text(
                                    text = "★ ${"%.1f".format(avgRating)} (${adminSnapshot.feedbacks.size})",
                                    fontFamily = MonoFontFamily,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ChampagneGold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        (1..5).forEach { idx ->
                            Icon(
                                imageVector = if (idx <= stars) Icons.Default.Star else Icons.Outlined.StarOutline,
                                contentDescription = "Rate $idx stars",
                                tint = LuxuryGold,
                                modifier = Modifier
                                    .size(38.dp)
                                    .clickable { stars = idx }
                            )
                        }
                    }
                    OutlinedTextField(
                        value = comment,
                        onValueChange = { comment = it },
                        placeholder = { Text(if (isHindi) "अपना अनुभव या सुझाव लिखें..." else "Share your experience or suggestion...") },
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = LuxuryGold,
                            unfocusedBorderColor = SurfaceStroke,
                            focusedContainerColor = VoidObsidian,
                            unfocusedContainerColor = VoidObsidian,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("feedback_comment_input")
                    )
                    Button(
                        onClick = {
                            onSubmitFeedback(stars, comment.ifBlank { "Great visual learning app!" })
                            comment = ""
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = LuxuryGold, contentColor = VoidObsidian),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().testTag("submit_feedback_button")
                    ) {
                        Text(if (isHindi) "समीक्षा ऑफ़लाइन सहेजें" else "Save Rating Offline", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Creator Attribution
        item {
            Surface(color = GoldContainer, shape = RoundedCornerShape(14.dp), border = BorderStroke(1.dp, GoldBorder), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = adminSnapshot.creatorCredit,
                        style = MaterialTheme.typography.titleMedium,
                        color = ChampagneGold
                    )
                    Text(
                        text = if (isHindi) "प्रोजेक्ट विज़न: हर विद्यार्थी तक आधुनिक विज्ञान और गणित की विजुअल शिक्षा पहुँचाना।" else "Vision: Accessible, scientifically grounded visual STEM education for every student.",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                }
            }
        }
        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}
