package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.engine.AdminSnapshot
import com.example.engine.AdminStore
import com.example.engine.AuditDecision
import com.example.engine.UpgradeDecision
import com.example.model.AppLanguage
import com.example.ui.theme.CardSlate
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.DangerRed
import com.example.ui.theme.ElevatedSlate
import com.example.ui.theme.GoldBorder
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.LuxuryGold
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.SurfaceStroke
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VerifiedMint
import com.example.ui.theme.VoidObsidian

@Composable
fun OwnerAdminScreen(
    language: AppLanguage,
    snapshot: AdminSnapshot,
    onBack: () -> Unit,
    onVerifyPin: (String) -> Boolean,
    onUpdatePin: (String) -> Boolean,
    onSaveTicker: (String) -> Unit,
    onToggleModule: (String, Boolean) -> Unit,
    onAddCustomItem: (String, String, String, String) -> Unit,
    onSetUpgradeDecision: (String, UpgradeDecision) -> Unit,
    onSetAuditDecision: (String, AuditDecision) -> Unit,
    onExportJson: () -> String,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }
    val isHindi = language == AppLanguage.HINDI
    val context = LocalContext.current

    var unlocked by remember { mutableStateOf(false) }
    var pinInput by remember { mutableStateOf("") }
    var pinError by remember { mutableStateOf<String?>(null) }
    var tab by remember { mutableIntStateOf(0) } // 0=Controls, 1=Roadmap & Audit, 2=Content & Feedback

    var tickerDraft by remember(snapshot.tickerText) { mutableStateOf(snapshot.tickerText) }
    var newPinDraft by remember { mutableStateOf("") }
    var cSubject by remember { mutableStateOf("Chemistry") }
    var cTitle by remember { mutableStateOf("") }
    var cFormula by remember { mutableStateOf("") }
    var cExplanation by remember { mutableStateOf("") }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 760.dp),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("admin_back_button")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextPrimary)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isHindi) "ओनर एडमिन स्टूडियो" else "Owner Admin Studio",
                        style = MaterialTheme.typography.headlineMedium,
                        color = ChampagneGold
                    )
                    Text(
                        text = if (isHindi) "मॉड्यूल कंट्रोल, ऑडिट रोडमैप व बैकअप" else "Module Control, Upgrade Panel & Local Backup",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                }
            }
        }

        if (!unlocked) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = CardSlate),
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, GoldBorder)
                ) {
                    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Default.Lock, null, tint = LuxuryGold)
                            Text(
                                text = if (isHindi) "सुरक्षित स्थानीय PIN दर्ज करें" else "Enter Local Owner PIN",
                                style = MaterialTheme.typography.titleMedium,
                                color = ChampagneGold
                            )
                        }
                        Text(
                            text = if (isHindi) {
                                "सुरक्षा नोट: PIN salted SHA-256 हैश के रूप में सत्यापित होता है। प्रोडक्शन में सर्वर-साइड ऑथेंटिकेशन उपयोग करें।"
                            } else {
                                "Security note: PIN is verified via salted SHA-256 digest on-device. Use server-side authentication for multi-user production."
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                        OutlinedTextField(
                            value = pinInput,
                            onValueChange = {
                                pinInput = it
                                pinError = null
                            },
                            visualTransformation = PasswordVisualTransformation(),
                            singleLine = true,
                            label = { Text("Owner PIN") },
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = LuxuryGold,
                                unfocusedBorderColor = SurfaceStroke,
                                focusedContainerColor = VoidObsidian,
                                unfocusedContainerColor = VoidObsidian,
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary
                            ),
                            modifier = Modifier.fillMaxWidth().testTag("admin_pin_input")
                        )
                        if (pinError != null) {
                            Text(pinError!!, color = DangerRed, style = MaterialTheme.typography.labelSmall)
                        }
                        Button(
                            onClick = {
                                if (onVerifyPin(pinInput)) {
                                    unlocked = true
                                    pinInput = ""
                                } else {
                                    pinError = if (isHindi) "गलत PIN। कृपया पुनः प्रयास करें।" else "Incorrect PIN. Please try again."
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = LuxuryGold, contentColor = VoidObsidian),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().testTag("admin_unlock_button")
                        ) {
                            Text(if (isHindi) "अनलॉक करें" else "Unlock Studio", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        } else {
            item {
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(
                        if (isHindi) "मॉड्यूल व टिकर" else "Modules & Ticker",
                        if (isHindi) "रोडमैप व ऑडिट" else "Roadmap & Audit",
                        if (isHindi) "कंटेंट व समीक्षा" else "Content & Feedback"
                    ).forEachIndexed { idx, label ->
                        FilterChip(
                            selected = tab == idx,
                            onClick = { tab = idx },
                            label = { Text(label) },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = GoldContainer, selectedLabelColor = ChampagneGold)
                        )
                    }
                }
            }

            when (tab) {
                0 -> {
                    item {
                        Card(colors = CardDefaults.cardColors(containerColor = CardSlate), shape = RoundedCornerShape(18.dp), border = BorderStroke(1.dp, SurfaceStroke)) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(if (isHindi) "होम घोषणा टिकर" else "Home Announcement Ticker", style = MaterialTheme.typography.titleMedium, color = ChampagneGold)
                                OutlinedTextField(
                                    value = tickerDraft,
                                    onValueChange = { tickerDraft = it },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = LuxuryGold, unfocusedBorderColor = SurfaceStroke, focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary),
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Button(
                                    onClick = { onSaveTicker(tickerDraft) },
                                    colors = ButtonDefaults.buttonColors(containerColor = LuxuryGold, contentColor = VoidObsidian),
                                    shape = RoundedCornerShape(12.dp)
                                ) { Text(if (isHindi) "टिकर अपडेट करें" else "Update Ticker") }
                            }
                        }
                    }
                    item {
                        Text(if (isHindi) "12 शिक्षा मॉड्यूल (Enable/Disable)" else "12 Education Modules (Enable/Disable)", style = MaterialTheme.typography.titleMedium, color = ChampagneGold)
                    }
                    items(snapshot.modules, key = { it.id }) { mod ->
                        Surface(color = CardSlate, shape = RoundedCornerShape(14.dp), border = BorderStroke(1.dp, SurfaceStroke)) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(if (isHindi) mod.titleHi else mod.titleEn, color = TextPrimary, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                                Switch(
                                    checked = mod.enabled,
                                    onCheckedChange = { onToggleModule(mod.id, it) },
                                    colors = SwitchDefaults.colors(checkedThumbColor = VoidObsidian, checkedTrackColor = VerifiedMint)
                                )
                            }
                        }
                    }
                    item {
                        Card(colors = CardDefaults.cardColors(containerColor = CardSlate), shape = RoundedCornerShape(18.dp), border = BorderStroke(1.dp, GoldBorder)) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(if (isHindi) "बैकअप व PIN बदलें" else "Export Backup & Change PIN", style = MaterialTheme.typography.titleMedium, color = ChampagneGold)
                                OutlinedTextField(
                                    value = newPinDraft,
                                    onValueChange = { newPinDraft = it },
                                    visualTransformation = PasswordVisualTransformation(),
                                    label = { Text(if (isHindi) "नया PIN (4+ अंक)" else "New PIN (4+ digits)") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = {
                                            if (onUpdatePin(newPinDraft)) newPinDraft = ""
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = ElevatedSlate, contentColor = ChampagneGold),
                                        shape = RoundedCornerShape(12.dp)
                                    ) { Text(if (isHindi) "PIN बदलें" else "Update PIN") }
                                    Button(
                                        onClick = {
                                            val json = onExportJson()
                                            val send = Intent(Intent.ACTION_SEND).apply {
                                                type = "text/plain"
                                                putExtra(Intent.EXTRA_SUBJECT, "Bharat AI Visual Lab Backup JSON")
                                                putExtra(Intent.EXTRA_TEXT, json)
                                            }
                                            context.startActivity(Intent.createChooser(send, "Export Backup JSON"))
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = LuxuryGold, contentColor = VoidObsidian),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Icon(Icons.Default.Share, null)
                                        Text(if (isHindi) " JSON बैकअप" else " Backup JSON")
                                    }
                                }
                            }
                        }
                    }
                }
                1 -> {
                    item {
                        Text(
                            text = if (isHindi) "अपग्रेड कंट्रोल पैनल (भाग 10)" else "Upgrade Options Control Panel (Part 10)",
                            style = MaterialTheme.typography.titleMedium,
                            color = ChampagneGold
                        )
                    }
                    items(AdminStore.roadmapCategories) { (cat, desc) ->
                        val chosen = snapshot.upgradeDecisions[cat] ?: UpgradeDecision.ADD_LATER
                        Card(colors = CardDefaults.cardColors(containerColor = CardSlate), shape = RoundedCornerShape(14.dp)) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(cat, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                Text(desc, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    UpgradeDecision.entries.forEach { d ->
                                        FilterChip(
                                            selected = chosen == d,
                                            onClick = { onSetUpgradeDecision(cat, d) },
                                            label = { Text(d.label) },
                                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = GoldContainer, selectedLabelColor = ChampagneGold)
                                        )
                                    }
                                }
                            }
                        }
                    }
                    item {
                        Text(
                            text = if (isHindi) "मौजूदा फीचर ऑडिट (भाग 11)" else "Existing Feature Audit Panel (Part 11)",
                            style = MaterialTheme.typography.titleMedium,
                            color = VerifiedMint
                        )
                    }
                    items(AdminStore.auditFeatures) { (feat, status) ->
                        val chosen = snapshot.auditDecisions[feat] ?: AuditDecision.KEEP
                        Card(colors = CardDefaults.cardColors(containerColor = CardSlate), shape = RoundedCornerShape(14.dp)) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(feat, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                Text(status, style = MaterialTheme.typography.labelSmall, color = VerifiedMint)
                                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    AuditDecision.entries.forEach { d ->
                                        FilterChip(
                                            selected = chosen == d,
                                            onClick = { onSetAuditDecision(feat, d) },
                                            label = { Text(d.label) },
                                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = ElevatedSlate, selectedLabelColor = VerifiedMint)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                else -> {
                    item {
                        Card(colors = CardDefaults.cardColors(containerColor = CardSlate), shape = RoundedCornerShape(18.dp), border = BorderStroke(1.dp, GoldBorder)) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(if (isHindi) "नया प्रश्न / अभिक्रिया जोड़ें" else "Add Custom Question / Reaction", style = MaterialTheme.typography.titleMedium, color = ChampagneGold)
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
                                    listOf("Physics", "Chemistry", "Maths", "Biology").forEach { s ->
                                        FilterChip(selected = cSubject == s, onClick = { cSubject = s }, label = { Text(s) })
                                    }
                                }
                                OutlinedTextField(value = cTitle, onValueChange = { cTitle = it }, label = { Text("Title / Question") }, modifier = Modifier.fillMaxWidth())
                                OutlinedTextField(value = cFormula, onValueChange = { cFormula = it }, label = { Text("Formula / Condition") }, modifier = Modifier.fillMaxWidth())
                                OutlinedTextField(value = cExplanation, onValueChange = { cExplanation = it }, label = { Text("Short Explanation") }, modifier = Modifier.fillMaxWidth())
                                Button(
                                    onClick = {
                                        if (cTitle.isNotBlank()) {
                                            onAddCustomItem(cSubject, cTitle, cFormula, cExplanation)
                                            cTitle = ""; cFormula = ""; cExplanation = ""
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = LuxuryGold, contentColor = VoidObsidian),
                                    shape = RoundedCornerShape(12.dp)
                                ) { Text(if (isHindi) "बोर्ड बूस्टर में जोड़ें" else "Save to Booster") }
                            }
                        }
                    }
                    item {
                        Text(if (isHindi) "छात्र समीक्षा (${snapshot.feedbacks.size})" else "Student Feedback Logs (${snapshot.feedbacks.size})", style = MaterialTheme.typography.titleMedium, color = ChampagneGold)
                    }
                    items(snapshot.feedbacks, key = { it.id }) { fb ->
                        Surface(color = CardSlate, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text("★".repeat(fb.rating) + "  •  ${fb.timestamp}", fontFamily = MonoFontFamily, style = MaterialTheme.typography.labelSmall, color = ChampagneGold)
                                Text(fb.comment, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                            }
                        }
                    }
                }
            }
        }
        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}
