package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Warning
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.engine.CustomContentItem
import com.example.engine.NameReactionCatalog
import com.example.model.AppLanguage
import com.example.model.SimId
import com.example.ui.theme.CardSlate
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ChemistryEmerald
import com.example.ui.theme.DangerRed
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

@Composable
fun BoardBoosterScreen(
    language: AppLanguage,
    customItems: List<CustomContentItem>,
    initialTab: Int = 0,
    onBack: () -> Unit,
    onOpenSim: (SimId) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }
    val isHindi = language == AppLanguage.HINDI
    var tab by remember { mutableIntStateOf(initialTab) } // 0=Name Rxns, 1=Board 95%+
    var query by remember { mutableStateOf("") }

    val filteredRxns = remember(query) {
        if (query.isBlank()) NameReactionCatalog.reactions
        else {
            val q = query.lowercase()
            NameReactionCatalog.reactions.filter {
                it.nameEn.lowercase().contains(q) || it.nameHi.contains(q) || it.equation.lowercase().contains(q)
            }
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 760.dp),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("booster_back_button")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextPrimary)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isHindi) "नाम-वार अभिक्रिया व बोर्ड बूस्टर" else "Name Reactions & Board 95%+ Booster",
                        style = MaterialTheme.typography.headlineMedium,
                        color = ChampagneGold
                    )
                    Text(
                        text = if (isHindi) "कक्षा 10, 11, 12 • ऑफ़लाइन NCERT संदर्भ" else "Class 10, 11 & 12 • Offline NCERT Reference",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                }
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = tab == 0,
                    onClick = { tab = 0 },
                    label = { Text(if (isHindi) "नाम अभिक्रियाएँ (12)" else "Name Reactions (12)") },
                    leadingIcon = { Icon(Icons.Default.Science, null, Modifier.size(16.dp)) },
                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = GoldContainer, selectedLabelColor = ChampagneGold),
                    modifier = Modifier.testTag("booster_tab_rxn")
                )
                FilterChip(
                    selected = tab == 1,
                    onClick = { tab = 1 },
                    label = { Text(if (isHindi) "बोर्ड 95%+ ब्लूप्रिंट" else "Board 95%+ Blueprint") },
                    leadingIcon = { Icon(Icons.Default.MenuBook, null, Modifier.size(16.dp)) },
                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = GoldContainer, selectedLabelColor = ChampagneGold),
                    modifier = Modifier.testTag("booster_tab_board")
                )
            }
        }

        if (tab == 0) {
            item {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    leadingIcon = { Icon(Icons.Default.Search, null, tint = ChemistryEmerald) },
                    placeholder = { Text(if (isHindi) "जैसे: Aldol, Wurtz, SN2, Tollens..." else "Search: Aldol, Wurtz, SN2, Tollens...") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ChemistryEmerald,
                        unfocusedBorderColor = SurfaceStroke,
                        focusedContainerColor = VoidObsidian,
                        unfocusedContainerColor = VoidObsidian,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("rxn_search_input")
                )
            }

            items(filteredRxns, key = { it.id }) { rxn ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = CardSlate),
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, SurfaceStroke)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = if (isHindi) rxn.nameHi else rxn.nameEn,
                                style = MaterialTheme.typography.titleMedium,
                                color = ChampagneGold,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(1f)
                            )
                            Surface(color = ElevatedSlate, shape = RoundedCornerShape(8.dp)) {
                                Text(rxn.classTag, style = MaterialTheme.typography.labelSmall, color = PhysicsCyan, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                            }
                        }
                        Surface(color = VoidObsidian, shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(rxn.equation, fontFamily = MonoFontFamily, style = MaterialTheme.typography.bodyMedium, color = VerifiedMint)
                                Text("Condition: ${rxn.condition}", style = MaterialTheme.typography.labelSmall, color = ChampagneGold)
                            }
                        }
                        Text(
                            text = "🌾 " + if (isHindi) rxn.desiCueHi else rxn.desiCueEn,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextPrimary
                        )
                        Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Default.Warning, null, tint = DangerRed, modifier = Modifier.size(16.dp))
                            Text(
                                text = if (isHindi) rxn.trapAlertHi else rxn.trapAlertEn,
                                style = MaterialTheme.typography.labelSmall,
                                color = DangerRed
                            )
                        }
                        Surface(
                            onClick = { onOpenSim(rxn.linkedSimId) },
                            shape = RoundedCornerShape(10.dp),
                            color = ElevatedSlate,
                            border = BorderStroke(1.dp, GoldBorder)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Default.PlayArrow, null, tint = LuxuryGold, modifier = Modifier.size(16.dp))
                                Text(if (isHindi) "संबंधित 3D मॉडल देखें" else "View Linked 3D Model", style = MaterialTheme.typography.labelMedium, color = ChampagneGold)
                            }
                        }
                    }
                }
            }
        } else {
            items(NameReactionCatalog.boardBlueprints, key = { it.id }) { bp ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = CardSlate),
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, GoldBorder)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Surface(color = GoldContainer, shape = RoundedCornerShape(8.dp)) {
                                Text("${bp.classTag} • ${bp.subject}", style = MaterialTheme.typography.labelSmall, color = ChampagneGold, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                            }
                            Surface(color = ElevatedSlate, shape = RoundedCornerShape(8.dp)) {
                                Text(bp.marksTag, style = MaterialTheme.typography.labelSmall, color = VerifiedMint, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                            }
                        }
                        Text(if (isHindi) bp.questionHi else bp.questionEn, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                        val steps = if (isHindi) bp.answerStepsHi else bp.answerStepsEn
                        Surface(color = VoidObsidian, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                steps.forEach { st ->
                                    Text(st, style = MaterialTheme.typography.bodyMedium, color = VerifiedMint)
                                }
                            }
                        }
                        Surface(
                            onClick = { onOpenSim(bp.linkedSimId) },
                            shape = RoundedCornerShape(10.dp),
                            color = ElevatedSlate,
                            border = BorderStroke(1.dp, GoldBorder)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Default.PlayArrow, null, tint = LuxuryGold, modifier = Modifier.size(16.dp))
                                Text(if (isHindi) "3D चित्र अभ्यास खोलें" else "Open 3D Diagram Trainer", style = MaterialTheme.typography.labelMedium, color = ChampagneGold)
                            }
                        }
                    }
                }
            }
        }

        // Owner-added custom notes / reactions appear live here!
        if (customItems.isNotEmpty()) {
            item {
                Text(
                    text = if (isHindi) "एडमिन द्वारा जोड़े गए प्रश्न / नोट्स" else "Owner-Added Custom Concepts",
                    style = MaterialTheme.typography.titleMedium,
                    color = ChampagneGold
                )
            }
            items(customItems, key = { it.id }) { item ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = GoldContainer),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, LuxuryGold)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("${item.subject} • ${item.title}", style = MaterialTheme.typography.titleMedium, color = ChampagneGold)
                        if (item.formulaOrCondition.isNotBlank()) {
                            Text(item.formulaOrCondition, fontFamily = MonoFontFamily, style = MaterialTheme.typography.bodyMedium, color = VerifiedMint)
                        }
                        if (item.explanation.isNotBlank()) {
                            Text(item.explanation, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                        }
                    }
                }
            }
        }
        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}
