package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.engine.CareerInnovationCatalog
import com.example.engine.OLabsExperiment
import com.example.model.AppLanguage
import com.example.model.FlameSalt
import com.example.ui.components.OLabsPreviewThumbnail
import com.example.ui.canvas3d.drawHistologySlideLab
import com.example.ui.canvas3d.drawMetreBridgeLab
import com.example.ui.canvas3d.drawRayOpticsBenchLab
import com.example.ui.canvas3d.drawSaltAnalysisLab
import com.example.ui.canvas3d.drawScrewGaugeLab
import com.example.ui.canvas3d.drawTitrationLab
import com.example.ui.theme.CardSlate
import com.example.ui.theme.ChampagneGold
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
fun VirtualLabScreen(
    language: AppLanguage,
    gravity: Double,
    onTakeExperimentViva: (OLabsExperiment) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val isHindi = language == AppLanguage.HINDI
    var activeExp by remember { mutableStateOf(OLabsExperiment.TITRATION) }
    var mistakeMode by remember(activeExp) { mutableStateOf(false) }
    var progress by remember { mutableFloatStateOf(0f) }

    // Practical parameters
    var titrantMl by remember { mutableFloatStateOf(18.5f) }
    var selectedSalt by remember { mutableStateOf(FlameSalt.CU) }
    var tempC by remember { mutableFloatStateOf(780f) }
    var screwMm by remember { mutableFloatStateOf(4.25f) }
    var jockeyCm by remember { mutableFloatStateOf(50f) }
    var opticsU by remember { mutableFloatStateOf(35f) }
    var microZoom by remember { mutableFloatStateOf(0.65f) }

    LaunchedEffect(Unit) {
        var lastNanos = 0L
        while (true) {
            withFrameNanos { now ->
                if (lastNanos != 0L) {
                    progress = (progress + (now - lastNanos) / 4_000_000_000f) % 1f
                }
                lastNanos = now
            }
        }
    }

    val isMistakeTriggered = mistakeMode || when (activeExp) {
        OLabsExperiment.TITRATION -> titrantMl > 21.5f
        OLabsExperiment.SALT_ANALYSIS -> tempC > 1040f
        OLabsExperiment.RAY_OPTICS_BENCH -> opticsU <= 20f
        else -> false
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 760.dp)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = if (isHindi) "प्रैक्टिकल गलती व सुरक्षा 3D लैब" else "Practical Mistake & Safety 3D Lab",
                style = MaterialTheme.typography.headlineMedium,
                color = ChampagneGold
            )
            Text(
                text = if (isHindi) "अपग्रेडेड OLabs • असली गलतियाँ करके NCERT सुधार सीखें" else "Upgraded OLabs Sandbox • 6 JEE/NEET Practicals with Real Error Physics",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
        }

        // OLabs-Style Visual Apparatus Grid (Tap real picture to switch experiment!)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            OLabsExperiment.entries.chunked(2).forEach { rowExps ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    rowExps.forEach { exp ->
                        val selected = activeExp == exp
                        Card(
                            onClick = { activeExp = exp },
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = if (selected) GoldContainer else CardSlate),
                            border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) LuxuryGold else SurfaceStroke),
                            modifier = Modifier.weight(1f).testTag("olab_chip_${exp.id}")
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                OLabsPreviewThumbnail(
                                    exp = exp,
                                    modifier = Modifier.fillMaxWidth().height(76.dp)
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(2.5.dp)
                                        .background(if (selected) LuxuryGold else VerifiedMint.copy(alpha = 0.45f))
                                )
                                Text(
                                    text = if (isHindi) exp.titleHi else exp.titleEn,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (selected) ChampagneGold else TextPrimary,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 7.dp)
                                )
                            }
                        }
                    }
                    if (rowExps.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }

        // Interactive 3D Practical Stage
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(300.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(Brush.radialGradient(listOf(Color(0xFF181D2E), VoidObsidian)))
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                when (activeExp) {
                    OLabsExperiment.TITRATION -> drawTitrationLab(titrantMl, mistakeMode, progress)
                    OLabsExperiment.SALT_ANALYSIS -> drawSaltAnalysisLab(selectedSalt, tempC, mistakeMode, progress)
                    OLabsExperiment.SCREW_GAUGE -> drawScrewGaugeLab(screwMm, mistakeMode, progress)
                    OLabsExperiment.METRE_BRIDGE -> drawMetreBridgeLab(jockeyCm, mistakeMode, progress)
                    OLabsExperiment.RAY_OPTICS_BENCH -> drawRayOpticsBenchLab(opticsU, mistakeMode, progress)
                    OLabsExperiment.HISTOLOGY_SLIDE -> drawHistologySlideLab(microZoom, mistakeMode, progress)
                }
            }
        }

        // Mandatory Educational Safety Disclaimer
        Surface(
            color = GoldContainer.copy(alpha = 0.7f),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, GoldBorder.copy(alpha = 0.65f)),
            modifier = Modifier.fillMaxWidth().testTag("olab_safety_disclaimer")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Default.Warning, contentDescription = "Safety Disclaimer", tint = ChampagneGold, modifier = Modifier.size(16.dp))
                Text(
                    text = if (isHindi) {
                        "केवल शैक्षणिक सिमुलेशन — वास्तविक प्रयोगशाला प्रयोग हमेशा शिक्षक की देखरेख में ही करें।"
                    } else {
                        "Educational simulation only—perform real lab experiments under teacher supervision."
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = ChampagneGold
                )
            }
        }

        // Mistake Trigger & Controls Card
        Card(
            colors = CardDefaults.cardColors(containerColor = CardSlate),
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.dp, if (isMistakeTriggered) DangerRed.copy(alpha = 0.75f) else GoldBorder.copy(alpha = 0.5f))
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = activeExp.ncertRef,
                        style = MaterialTheme.typography.labelLarge,
                        color = VerifiedMint
                    )
                    OutlinedButton(
                        onClick = { mistakeMode = !mistakeMode },
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, if (mistakeMode) VerifiedMint else DangerRed),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = if (mistakeMode) VerifiedMint else DangerRed),
                        modifier = Modifier.testTag("olab_mistake_toggle")
                    ) {
                        Icon(Icons.Default.Warning, null, Modifier.size(16.dp))
                        Spacer(Modifier.size(4.dp))
                        Text(
                            text = if (mistakeMode) (if (isHindi) "सही करें" else "Fix Error") else (if (isHindi) "गलती करें" else "Simulate Mistake"),
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }

                // Per-experiment interactive sliders
                when (activeExp) {
                    OLabsExperiment.TITRATION -> {
                        Text(if (isHindi) "ब्यूरेट NaOH मात्रा: ${String.format("%.1f", titrantMl)} mL (लक्ष्य: 20.0 mL)" else "Burette NaOH Volume: ${String.format("%.1f", titrantMl)} mL (End-point: 20.0 mL)", fontFamily = MonoFontFamily, color = PhysicsCyan, style = MaterialTheme.typography.bodyMedium)
                        Slider(value = titrantMl, onValueChange = { titrantMl = it }, valueRange = 0f..35f, colors = SliderDefaults.colors(thumbColor = LuxuryGold, activeTrackColor = LuxuryGold))
                    }
                    OLabsExperiment.SALT_ANALYSIS -> {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
                            FlameSalt.entries.forEach { salt ->
                                FilterChip(
                                    selected = selectedSalt == salt,
                                    onClick = { selectedSalt = salt },
                                    label = { Text(salt.symbol) }
                                )
                            }
                        }
                        Text(if (isHindi) "बंसन तापमान: ${tempC.toInt()}°C (>1040°C पर धुआँ!)" else "Burner Temp: ${tempC.toInt()}°C (>1040°C = toxic fumes)", fontFamily = MonoFontFamily, color = ChampagneGold, style = MaterialTheme.typography.bodyMedium)
                        Slider(value = tempC, onValueChange = { tempC = it }, valueRange = 200f..1200f, colors = SliderDefaults.colors(thumbColor = DangerRed, activeTrackColor = LuxuryGold))
                    }
                    OLabsExperiment.SCREW_GAUGE -> {
                        Text(if (isHindi) "तार का व्यास: ${String.format("%.2f", screwMm)} mm (LC = 0.01 mm)" else "Wire Diameter: ${String.format("%.2f", screwMm)} mm (LC = 0.01 mm)", fontFamily = MonoFontFamily, color = PhysicsCyan, style = MaterialTheme.typography.bodyMedium)
                        Slider(value = screwMm, onValueChange = { screwMm = it }, valueRange = 1f..8f, colors = SliderDefaults.colors(thumbColor = PhysicsCyan, activeTrackColor = PhysicsCyan))
                    }
                    OLabsExperiment.METRE_BRIDGE -> {
                        Text(if (isHindi) "जॉकी स्थिति: ${jockeyCm.toInt()} cm (संतुलन: 50 cm)" else "Jockey Position: ${jockeyCm.toInt()} cm (Null point: 50 cm)", fontFamily = MonoFontFamily, color = VerifiedMint, style = MaterialTheme.typography.bodyMedium)
                        Slider(value = jockeyCm, onValueChange = { jockeyCm = it }, valueRange = 10f..90f, colors = SliderDefaults.colors(thumbColor = VerifiedMint, activeTrackColor = VerifiedMint))
                    }
                    OLabsExperiment.RAY_OPTICS_BENCH -> {
                        Text(if (isHindi) "वस्तु दूरी u: ${opticsU.toInt()} cm (फोकस f = 20 cm)" else "Object Distance u: ${opticsU.toInt()} cm (Focal f = 20 cm)", fontFamily = MonoFontFamily, color = PhysicsCyan, style = MaterialTheme.typography.bodyMedium)
                        Slider(value = opticsU, onValueChange = { opticsU = it }, valueRange = 8f..58f, colors = SliderDefaults.colors(thumbColor = LuxuryGold, activeTrackColor = LuxuryGold))
                    }
                    OLabsExperiment.HISTOLOGY_SLIDE -> {
                        Text(if (isHindi) "आवर्धन ज़ूम: ${(microZoom * 100).toInt()}%" else "Objective Magnification Zoom: ${(microZoom * 100).toInt()}%", fontFamily = MonoFontFamily, color = VerifiedMint, style = MaterialTheme.typography.bodyMedium)
                        Slider(value = microZoom, onValueChange = { microZoom = it }, valueRange = 0.1f..1f, colors = SliderDefaults.colors(thumbColor = VerifiedMint, activeTrackColor = VerifiedMint))
                    }
                }

                // Instant NCERT Error Correction & Safety Tip
                if (isMistakeTriggered) {
                    Surface(
                        color = DangerRed.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, DangerRed.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(
                                text = if (isHindi) "NCERT सुरक्षा व सुधार सुझाव" else "NCERT Safety & Correction Tip",
                                style = MaterialTheme.typography.labelLarge,
                                color = DangerRed
                            )
                            Text(
                                text = mistakeTip(activeExp, isHindi),
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextPrimary
                            )
                        }
                    }
                }

                // Take 3D Viva Button
                Button(
                    onClick = { onTakeExperimentViva(activeExp) },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = LuxuryGold, contentColor = VoidObsidian),
                    modifier = Modifier.fillMaxWidth().testTag("olab_take_viva_button")
                ) {
                    Icon(Icons.Default.RecordVoiceOver, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.size(8.dp))
                    Text(if (isHindi) "इस प्रैक्टिकल का 3D AI वाइवा दें" else "Take 3D AI Viva-Voce (5 Qs)", fontWeight = FontWeight.Bold)
                }
            }
        }

        // Concept-to-Career & NEP 2020 Indian Science Mission Card
        val link = CareerInnovationCatalog.forExperiment(activeExp)
        CareerInnovationCard(link = link, isHindi = isHindi)
        Spacer(modifier = Modifier.height(16.dp))
    }
}

private fun mistakeTip(exp: OLabsExperiment, isHindi: Boolean): String = when (exp) {
    OLabsExperiment.TITRATION -> if (isHindi) {
        "अधिक NaOH डालने से गहरा गुलाबी (Overshoot) रंग आ गया। अंतिम बिंदु पर केवल हल्का गुलाबी रंग स्थिर रहने तक बूंद-बूंद मिलाएँ और लगातार हिलाएँ।"
    } else "Excess base overshot the equivalence point (deep magenta). Add titrant dropwise while swirling until a permanent faint pink persists for 30s."
    OLabsExperiment.SALT_ANALYSIS -> if (isHindi) {
        "अति-ऊष्मा से NO₂/विषैला धुआँ निकला! हमेशा धीमी ऑक्सीकरण ज्वाला में गर्म करें और फ्यूम हुड या खुले स्थान में परीक्षण करें।"
    } else "Overheating above 1040°C decomposed the salt into brown NO₂ fumes. Use a steady non-luminous flame and point test tubes away from yourself."
    OLabsExperiment.SCREW_GAUGE -> if (isHindi) {
        "अधिक कसने (Over-tightening) से तार दब गया और त्रुटि बढ़ गई। हमेशा रैचेट नॉब का उपयोग करें और क्लिक ध्वनि पर रुक जाएँ।"
    } else "Over-tightening deformed the metal wire and skewed reading. Rotate only the ratchet knob until it clicks, and subtract zero error (±)."
    OLabsExperiment.METRE_BRIDGE -> if (isHindi) {
        "वोल्टमीटर को श्रेणीक्रम (Series) में जोड़ने से प्रतिरोध अनंत हो गया और विक्षेप शून्य है! हमेशा गैल्वेनोमीटर बीच में व जॉकी से धीरे-धीरे छुएँ।"
    } else "Connecting a voltmeter in series blocks current (infinite resistance → zero deflection). Wire the galvanometer across the bridge mid-point and tap jockey gently."
    OLabsExperiment.RAY_OPTICS_BENCH -> if (isHindi) {
        "वस्तु को फोकस दूरी (u < f) के भीतर रखने पर वास्तविक प्रतिबिंब पर्दे पर नहीं बनता (आभासी सीधा प्रतिबिंब)। पर्दे पर छवि हेतु u > f रखें।"
    } else "Placing object inside focus (u < f) produces a virtual, erect image that cannot be caught on a screen. Move the candle beyond f = 20 cm."
    OLabsExperiment.HISTOLOGY_SLIDE -> if (isHindi) {
        "कवरस्लिप के बिना उच्च-शक्ति लेंस टकराने से स्लाइड चटक गई! पहले 10× पर कोर्स फोकस करें, फिर फाइन नॉब से धीरे-धीरे 40×/100× पर जाएँ।"
    } else "Coarse-focusing down with 100× objective cracked the slide. Always focus on 10× low power first and use only the fine knob on high power."
}

@Composable
fun CareerInnovationCard(
    link: com.example.engine.CareerInnovationLink,
    isHindi: Boolean,
    modifier: Modifier = Modifier
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = CardSlate),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, GoldBorder.copy(alpha = 0.65f)),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Default.RocketLaunch, contentDescription = null, tint = LuxuryGold, modifier = Modifier.size(18.dp))
                Surface(color = GoldContainer, shape = RoundedCornerShape(8.dp)) {
                    Text(
                        text = link.missionTag,
                        style = MaterialTheme.typography.labelSmall,
                        color = ChampagneGold,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
                Text(
                    text = link.orgName,
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary
                )
            }
            Text(
                text = if (isHindi) "रियल-वर्ल्ड व सरकारी नवाचार: ${link.titleHi}" else "Real-World & Govt Innovation: ${link.titleEn}",
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary
            )
            Text(
                text = if (isHindi) link.descHi else link.descEn,
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
            Surface(color = ElevatedSlate, shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = if (isHindi) "NEP 2020 करियर पथ: ${link.careerRoleHi}" else "NEP 2020 Career Path: ${link.careerRoleEn}",
                    style = MaterialTheme.typography.labelSmall,
                    color = VerifiedMint,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                )
            }
        }
    }
}
