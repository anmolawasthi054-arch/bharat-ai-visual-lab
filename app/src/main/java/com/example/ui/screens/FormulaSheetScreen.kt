package com.example.ui.screens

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
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.engine.NcertCatalog
import com.example.model.AppLanguage
import com.example.model.SimId
import com.example.ui.UiState
import com.example.ui.theme.BiologyAmber
import com.example.ui.theme.CardSlate
import com.example.ui.theme.ChemistryEmerald
import com.example.ui.theme.ChemistryEmeraldContainer
import com.example.ui.theme.ElevatedSlate
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.PhysicsCyan
import com.example.ui.theme.SurfaceStroke
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VerifiedMint
import com.example.ui.theme.VoidObsidian

@Composable
fun FormulaSheetScreen(
    uiState: UiState,
    onToggleGravity: () -> Unit,
    onToggleLanguage: () -> Unit,
    onOpenSim: (SimId) -> Unit,
    onBack: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    androidx.activity.compose.BackHandler { onBack() }
    val isHindi = uiState.language == AppLanguage.HINDI
    val useG10 = uiState.gravity >= 9.9

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 720.dp),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = if (isHindi) "NCERT सूत्र एवं स्थिरांक" else "NCERT Constants & Formulas",
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextPrimary
                )
                Text(
                    text = if (isHindi) "सत्यापित कक्षा 11 और 12 मानक संदर्भ" else "Verified Class 11 & 12 textbook authority",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            }
        }

        // Settings Card (g = 9.8 vs 10 & Hindi/Hinglish)
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = CardSlate),
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, SurfaceStroke)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.Tune, contentDescription = null, tint = BiologyAmber, modifier = Modifier.size(18.dp))
                        Text(
                            text = if (isHindi) "इंजन सेटिंग्स" else "Math & Voice Settings",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isHindi) "गुरुत्वाकर्षण स्थिरांक (g)" else "Gravity Constant (g)",
                                style = MaterialTheme.typography.bodyLarge,
                                color = TextPrimary
                            )
                            Text(
                                text = if (useG10) "JEE Shortcut: g = 10.0 m/s²" else "NCERT Exact: g = 9.8 m/s²",
                                style = MaterialTheme.typography.bodyMedium,
                                color = PhysicsCyan
                            )
                        }
                        Switch(
                            checked = useG10,
                            onCheckedChange = { onToggleGravity() },
                            colors = SwitchDefaults.colors(checkedTrackColor = PhysicsCyan),
                            modifier = Modifier.testTag("gravity_switch")
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isHindi) "ऐप एवं वॉइस भाषा" else "App & Voice Language",
                                style = MaterialTheme.typography.bodyLarge,
                                color = TextPrimary
                            )
                            Text(
                                text = if (isHindi) "हिन्दी (देवनागरी)" else "Hinglish (Conversational)",
                                style = MaterialTheme.typography.bodyMedium,
                                color = ChemistryEmerald
                            )
                        }
                        Switch(
                            checked = isHindi,
                            onCheckedChange = { onToggleLanguage() },
                            colors = SwitchDefaults.colors(checkedTrackColor = ChemistryEmerald),
                            modifier = Modifier.testTag("settings_lang_switch")
                        )
                    }
                }
            }
        }

        // Standard NCERT Constants Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = CardSlate),
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, VerifiedMint.copy(alpha = 0.4f))
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Default.Verified, contentDescription = null, tint = VerifiedMint, modifier = Modifier.size(16.dp))
                        Text(
                            text = if (isHindi) "आधिकारिक NCERT स्थिरांक" else "Locked NCERT Constants",
                            style = MaterialTheme.typography.titleMedium,
                            color = VerifiedMint
                        )
                    }
                    listOf(
                        "g (Gravity)" to "${uiState.gravity} m/s²",
                        "k = 1/(4πε₀)" to "9.0 × 10⁹ N·m²/C²",
                        "R (Gas Constant)" to "8.314 J/(mol·K)",
                        "V_m (STP)" to "22.4 L/mol",
                        "DNA Pitch / Step" to "3.4 nm / 0.34 nm",
                        "Stroke Volume" to "70 mL (0.8 s cycle)"
                    ).forEach { (k, v) ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(k, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                            Text(v, fontFamily = MonoFontFamily, style = MaterialTheme.typography.labelLarge, color = TextPrimary)
                        }
                    }
                }
            }
        }

        // Formula Index per Simulation
        items(NcertCatalog.allSimulations, key = { it.id.name }) { sim ->
            val accent = subjectColor(sim.subject)
            Card(
                onClick = { onOpenSim(sim.id) },
                colors = CardDefaults.cardColors(containerColor = CardSlate),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, SurfaceStroke)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Default.MenuBook, contentDescription = null, tint = accent, modifier = Modifier.size(16.dp))
                            Text(
                                text = if (isHindi) sim.titleHindi else sim.titleHinglish,
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary
                            )
                        }
                        Surface(color = ChemistryEmeraldContainer, shape = RoundedCornerShape(8.dp)) {
                            Text(
                                text = sim.ncertClass,
                                style = MaterialTheme.typography.labelSmall,
                                color = VerifiedMint,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                    Surface(color = VoidObsidian, shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = sim.primaryFormula,
                            fontFamily = MonoFontFamily,
                            style = MaterialTheme.typography.labelMedium,
                            color = accent,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                        )
                    }
                    Text(
                        text = if (isHindi) "${sim.ncertChapterHindi} (${sim.ncertPageRef})" else "${sim.ncertChapterHinglish} (${sim.ncertPageRef})",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                }
            }
        }
        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}
