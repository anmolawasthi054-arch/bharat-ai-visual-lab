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
import androidx.compose.material.icons.filled.AccessibilityNew
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.OfflinePin
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import com.example.engine.AdminStore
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
    onOpenOwnerAdmin: () -> Unit = {},
    divyangMode: Boolean = false,
    liteMode: Boolean = false,
    vaultCount: Int = 0,
    onToggleDivyangMode: () -> Unit = {},
    onToggleLiteMode: () -> Unit = {},
    onClearOfflineCache: () -> Unit = {},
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
                        text = if (isHindi) "ईमानदार तकनीकी स्थिति, सेटिंग्स व छात्र समीक्षा" else "Honest Audit, Settings & Student Feedback",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                }
                Surface(color = GoldContainer, shape = RoundedCornerShape(8.dp), border = BorderStroke(1.dp, GoldBorder)) {
                    Text(
                        text = AdminStore.APP_VERSION_TAG,
                        fontFamily = MonoFontFamily,
                        style = MaterialTheme.typography.labelSmall,
                        color = ChampagneGold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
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
                    Surface(
                        color = VoidObsidian.copy(alpha = 0.72f),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, VerifiedMint.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth().testTag("privacy_demo_mode_badge")
                    ) {
                        Text(
                            text = if (isHindi) {
                                "गोपनीयता: No-Login / शून्य-डेटा संग्रह डेमो मोड सक्रिय (स्कूल/सरकारी मूल्यांकन हेतु सुरक्षित)।"
                            } else {
                                "Privacy: No-Login / Zero-Data Collection Demo Mode active (safe for school & govt evaluation)."
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = VerifiedMint,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                        )
                    }
                }
            }
        }

        // Sugamya Bharat Accessibility & Offline Pack Manager Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = CardSlate),
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, SurfaceStroke)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.AccessibilityNew, contentDescription = null, tint = PhysicsCyan, modifier = Modifier.size(20.dp))
                        Text(
                            text = if (isHindi) "सुगम्य भारत व लो-एंड सेटिंग्स" else "Accessibility & Low-RAM Controls",
                            style = MaterialTheme.typography.titleMedium,
                            color = ChampagneGold
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(if (isHindi) "दिव्यांग व हाई-कंट्रास्ट मोड" else "Sugamya High-Contrast Mode", style = MaterialTheme.typography.bodyMedium, color = TextPrimary, fontWeight = FontWeight.SemiBold)
                            Text(if (isHindi) "साफ़ हिंदी/हिंग्लिश वॉइस वर्णन + बड़ा कंट्रास्ट" else "Audio-guided narration & higher contrast", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                        }
                        Switch(
                            checked = divyangMode,
                            onCheckedChange = { onToggleDivyangMode() },
                            colors = SwitchDefaults.colors(checkedTrackColor = VerifiedMint),
                            modifier = Modifier.testTag("settings_divyang_switch")
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(if (isHindi) "डेटा-सेवर लाइट मोड (₹6,000 फोन)" else "Lite Low-RAM Saver Mode", style = MaterialTheme.typography.bodyMedium, color = TextPrimary, fontWeight = FontWeight.SemiBold)
                            Text(if (isHindi) "कम GPU भार पर स्मूद 3D सिमुलेशन" else "Reduced glow for smooth low-RAM FPS", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                        }
                        Switch(
                            checked = liteMode,
                            onCheckedChange = { onToggleLiteMode() },
                            colors = SwitchDefaults.colors(checkedTrackColor = LuxuryGold),
                            modifier = Modifier.testTag("settings_lite_switch")
                        )
                    }
                    Surface(color = ElevatedSlate, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Default.OfflinePin, contentDescription = null, tint = VerifiedMint, modifier = Modifier.size(20.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isHindi) "ऑफ़लाइन पैक मैनेजर" else "Offline Pack Manager",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = VerifiedMint
                                )
                                Text(
                                    text = if (isHindi) "24 PCMB सिम • 6 OLabs • 11 सिनेमा बंडल्ड • वॉल्ट: $vaultCount आइटम" else "24 PCMB sims • 6 OLabs • 11 Cinema bundled • Vault: $vaultCount saved",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondary
                                )
                            }
                        }
                    }
                    OutlinedButton(
                        onClick = onClearOfflineCache,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, SurfaceStroke),
                        modifier = Modifier.fillMaxWidth().testTag("settings_clear_cache_button")
                    ) {
                        Icon(Icons.Default.DeleteSweep, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.size(6.dp))
                        Text(
                            text = if (isHindi) "डेमो/अस्थायी कैश डेटा साफ़ करें" else "Clear Demo & Temp Cache Data",
                            color = ChampagneGold,
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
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
                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        (1..5).forEach { idx ->
                            IconButton(
                                onClick = { stars = idx },
                                modifier = Modifier.testTag("rate_star_$idx")
                            ) {
                                Icon(
                                    imageVector = if (idx <= stars) Icons.Default.Star else Icons.Outlined.StarOutline,
                                    contentDescription = "Rate $idx stars",
                                    tint = LuxuryGold,
                                    modifier = Modifier.size(32.dp)
                                )
                            }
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

        // Creator Attribution & Settings -> Protected Owner Studio Entry (no hardcoded PIN shown)
        item {
            Surface(color = GoldContainer, shape = RoundedCornerShape(14.dp), border = BorderStroke(1.dp, GoldBorder), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = adminSnapshot.creatorCredit,
                        style = MaterialTheme.typography.titleMedium,
                        color = ChampagneGold
                    )
                    Text(
                        text = if (isHindi) "आर्किटेक्चर: Verified Math Lock + Offline-First Low-Cost • ${AdminStore.APP_VERSION_TAG}" else "Architecture: Verified Math Lock + Offline-First Low-Cost • ${AdminStore.APP_VERSION_TAG}",
                        style = MaterialTheme.typography.labelSmall,
                        color = VerifiedMint
                    )
                    Button(
                        onClick = onOpenOwnerAdmin,
                        colors = ButtonDefaults.buttonColors(containerColor = ElevatedSlate, contentColor = ChampagneGold),
                        border = BorderStroke(1.dp, GoldBorder),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().padding(top = 6.dp).testTag("settings_open_owner_admin_button")
                    ) {
                        Icon(Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.size(6.dp))
                        Text(if (isHindi) "एडमिन स्टूडियो व Micro-QA (PIN सुरक्षित)" else "Owner Studio & Micro-QA (PIN Protected)")
                    }
                }
            }
        }
        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}
