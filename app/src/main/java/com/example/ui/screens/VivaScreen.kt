package com.example.ui.screens

import android.app.Activity
import android.content.Intent
import android.speech.RecognizerIntent
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.CenterFocusStrong
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.OfflineBolt
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.engine.MasteryCertificate
import com.example.engine.OLabsExperiment
import com.example.engine.VivaSessionData
import com.example.model.AppLanguage
import com.example.model.FlameSalt
import com.example.model.SimId
import com.example.ui.canvas3d.Camera3D
import com.example.ui.canvas3d.drawCardiac3D
import com.example.ui.canvas3d.drawDnaHelix3D
import com.example.ui.canvas3d.drawElectricDipole3D
import com.example.ui.canvas3d.drawEnzyme3D
import com.example.ui.canvas3d.drawExtraSimulation
import com.example.ui.canvas3d.drawHistologySlideLab
import com.example.ui.canvas3d.drawInclinedPlane3D
import com.example.ui.canvas3d.drawMetreBridgeLab
import com.example.ui.canvas3d.drawPcmbAdvancedScene
import com.example.ui.canvas3d.drawPrecipitateLab3D
import com.example.ui.canvas3d.drawProjectile3D
import com.example.ui.canvas3d.drawRayOpticsBenchLab
import com.example.ui.canvas3d.drawSaltAnalysisLab
import com.example.ui.canvas3d.drawScrewGaugeLab
import com.example.ui.canvas3d.drawSn23D
import com.example.ui.canvas3d.drawTitrationLab
import com.example.ui.canvas3d.drawVsepr3D
import com.example.ui.theme.CardSlate
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ChemistryEmerald
import com.example.ui.theme.ChemistryEmeraldContainer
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

sealed interface VivaUiState {
    data object Idle : VivaUiState
    data object Loading : VivaUiState
    data class Ready(val session: VivaSessionData) : VivaUiState
    data class Error(val message: String, val simId: SimId?, val experiment: OLabsExperiment?) : VivaUiState
}

@Composable
fun VivaScreen(
    language: AppLanguage,
    vivaState: VivaUiState,
    params: Map<String, Float>,
    gravity: Double,
    earnedCertificate: MasteryCertificate?,
    onBack: () -> Unit,
    onRetryOffline: (SimId?, OLabsExperiment?) -> Unit,
    onSpeak: (String) -> Unit,
    onCompleteViva: (VivaSessionData, Int) -> Unit,
    onShareCertificate: (MasteryCertificate) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }
    val isHindi = language == AppLanguage.HINDI

    Column(
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 740.dp)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("viva_back_button")) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextPrimary)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isHindi) "3D वाइवा-वोस AI परीक्षक" else "3D Viva-Voce AI Examiner",
                    style = MaterialTheme.typography.headlineMedium,
                    color = ChampagneGold
                )
                Text(
                    text = if (isHindi) "5 अनुकूली JEE/NEET प्रश्न • आवाज़ या विकल्प से उत्तर दें" else "5 Adaptive Questions • Voice or Quick Options • Certificate",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary
                )
            }
        }

        when (vivaState) {
            VivaUiState.Idle, VivaUiState.Loading -> {
                Card(colors = CardDefaults.cardColors(containerColor = CardSlate), shape = RoundedCornerShape(20.dp)) {
                    Row(
                        modifier = Modifier.padding(24.dp).fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        CircularProgressIndicator(color = LuxuryGold, modifier = Modifier.size(30.dp))
                        Text(
                            text = if (isHindi) "Gemini AI परीक्षक आपके लिए 5 JEE/NEET प्रश्न बना रहा है..." else "Gemini AI Examiner is preparing 5 adaptive 3D viva questions...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextPrimary
                        )
                    }
                }
            }
            is VivaUiState.Error -> {
                Card(
                    colors = CardDefaults.cardColors(containerColor = DangerRed.copy(alpha = 0.14f)),
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, DangerRed.copy(alpha = 0.5f))
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(vivaState.message, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                        Button(
                            onClick = { onRetryOffline(vivaState.simId, vivaState.experiment) },
                            colors = ButtonDefaults.buttonColors(containerColor = ChemistryEmerald, contentColor = VoidObsidian),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.testTag("viva_offline_fallback_button")
                        ) {
                            Icon(Icons.Default.OfflineBolt, null, Modifier.size(18.dp))
                            Spacer(Modifier.size(6.dp))
                            Text(if (isHindi) "ऑफ़लाइन वाइवा बैंक से शुरू करें" else "Start Offline Viva Bank")
                        }
                    }
                }
            }
            is VivaUiState.Ready -> {
                val session = vivaState.session
                var qIdx by remember(session) { mutableIntStateOf(0) }
                var score by remember(session) { mutableIntStateOf(0) }
                var selectedIdx by remember(session, qIdx) { mutableStateOf<Int?>(null) }
                var finished by remember(session) { mutableStateOf(false) }
                var spokenAnswer by remember(session, qIdx) { mutableStateOf<String?>(null) }

                // Zero-permission system speech recognizer intent!
                val voiceLauncher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.StartActivityForResult()
                ) { result ->
                    if (result.resultCode == Activity.RESULT_OK) {
                        val matches = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                        val said = matches?.firstOrNull()
                        if (!said.isNullOrBlank()) {
                            spokenAnswer = said
                            // Best-effort match against option strings
                            val q = session.questions[qIdx]
                            val opts = if (isHindi) q.optionsHi else q.optionsEn
                            val matchIdx = opts.indexOfFirst { opt ->
                                said.lowercase().contains(opt.lowercase().take(6)) || opt.lowercase().contains(said.lowercase().take(6))
                            }
                            if (matchIdx >= 0 && selectedIdx == null) {
                                selectedIdx = matchIdx
                                if (matchIdx == q.correctIndex) score++
                            }
                        }
                    }
                }

                if (finished) {
                    // Verified 3D Practical Mastery Certificate View
                    Card(
                        colors = CardDefaults.cardColors(containerColor = CardSlate),
                        shape = RoundedCornerShape(22.dp),
                        border = BorderStroke(1.5.dp, LuxuryGold)
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp).fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(Icons.Default.Verified, null, tint = LuxuryGold, modifier = Modifier.size(56.dp))
                            Text(
                                text = if (isHindi) "सत्यापित 3D प्रैक्टिकल मास्टरी प्रमाण-पत्र" else "Verified 3D Practical Mastery Certificate",
                                style = MaterialTheme.typography.titleLarge,
                                color = ChampagneGold
                            )
                            Text(
                                text = if (isHindi) session.titleHi else session.titleEn,
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary
                            )
                            Surface(color = ChemistryEmeraldContainer, shape = RoundedCornerShape(14.dp)) {
                                Text(
                                    text = "${score} / ${session.questions.size} • +${score * 20 + 40} Visual XP",
                                    fontFamily = MonoFontFamily,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = VerifiedMint,
                                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp)
                                )
                            }
                            Text(
                                text = if (isHindi) "ऑफ़लाइन रिवीजन वॉल्ट में सुरक्षित रूप से सहेजा गया!" else "Saved permanently offline inside your Revision Vault!",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                            if (earnedCertificate != null) {
                                Button(
                                    onClick = { onShareCertificate(earnedCertificate) },
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = LuxuryGold, contentColor = VoidObsidian),
                                    modifier = Modifier.fillMaxWidth().testTag("viva_share_cert_button")
                                ) {
                                    Icon(Icons.Default.Share, null, Modifier.size(18.dp))
                                    Spacer(Modifier.size(8.dp))
                                    Text(if (isHindi) "प्रमाण-पत्र PNG डाउनलोड / शेयर करें" else "Download / Share Certificate PNG", fontWeight = FontWeight.Bold)
                                }
                            }
                            OutlinedButton(
                                onClick = onBack,
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, GoldBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(if (isHindi) "लैब पर वापस जाएँ" else "Return to Lab", color = ChampagneGold)
                            }
                        }
                    }
                } else {
                    val q = session.questions[qIdx]
                    val pulse = rememberInfiniteTransition(label = "spotlight")
                        .animateFloat(
                            initialValue = 0.45f,
                            targetValue = 1f,
                            animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
                            label = "alpha"
                        ).value

                    // Progress & Source
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Q${qIdx + 1} / ${session.questions.size} • Score: $score",
                            fontFamily = MonoFontFamily,
                            style = MaterialTheme.typography.labelLarge,
                            color = ChampagneGold
                        )
                        Surface(color = GoldContainer, shape = RoundedCornerShape(8.dp)) {
                            Text(
                                text = session.source,
                                style = MaterialTheme.typography.labelSmall,
                                color = ChampagneGold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                    LinearProgressIndicator(
                        progress = { (qIdx + 1).toFloat() / session.questions.size },
                        color = LuxuryGold,
                        trackColor = ElevatedSlate,
                        modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp))
                    )

                    // Live 3D Stage with Pulsing Examiner Spotlight Callout
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(190.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(Brush.radialGradient(listOf(Color(0xFF171B2B), VoidObsidian)))
                    ) {
                        val cam = remember { Camera3D(yaw = 0.35f, pitch = 0.22f, zoom = 0.92f) }
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val simId = session.simId
                            val exp = session.experiment
                            when {
                                simId == SimId.PROJECTILE -> drawProjectile3D(cam, params, 0.45f, gravity)
                                simId == SimId.INCLINED_PLANE -> drawInclinedPlane3D(cam, params, 0.4f, gravity)
                                simId == SimId.ELECTRIC_DIPOLE -> drawElectricDipole3D(cam, params, 0.3f)
                                simId == SimId.SN2_MECHANISM -> drawSn23D(cam, 0.5f)
                                simId == SimId.VSEPR_SHAPES -> drawVsepr3D(cam, params)
                                simId == SimId.PRECIPITATE_LAB -> drawPrecipitateLab3D(cam, params, 0.6f)
                                simId == SimId.DNA_HELIX -> drawDnaHelix3D(cam, params, 0.35f)
                                simId == SimId.ENZYME_DOCKING -> drawEnzyme3D(cam, params, 0.5f)
                                simId == SimId.CARDIAC_CYCLE -> drawCardiac3D(cam, 0.35f)
                                simId == SimId.CALC_SURFACE_3D || simId == SimId.VECTOR_PLANES_3D ||
                                    simId == SimId.CONIC_LOCUS_3D || simId == SimId.COMPLEX_ARGAND_3D ||
                                    simId == SimId.ROLLING_SLIPPING_3D || simId == SimId.NEWMAN_CONFORMERS_3D ->
                                    drawPcmbAdvancedScene(simId, cam, params, 0.4f, isLiteMode = false)
                                simId != null -> drawExtraSimulation(simId, cam, params, 0.4f, gravity)
                                exp == OLabsExperiment.TITRATION -> drawTitrationLab(20.0f, false, 0.4f)
                                exp == OLabsExperiment.SALT_ANALYSIS -> drawSaltAnalysisLab(FlameSalt.CU, 820f, false, 0.4f)
                                exp == OLabsExperiment.SCREW_GAUGE -> drawScrewGaugeLab(4.2f, false, 0.4f)
                                exp == OLabsExperiment.METRE_BRIDGE -> drawMetreBridgeLab(50f, false, 0.4f)
                                exp == OLabsExperiment.RAY_OPTICS_BENCH -> drawRayOpticsBenchLab(35f, false, 0.4f)
                                exp == OLabsExperiment.HISTOLOGY_SLIDE -> drawHistologySlideLab(0.65f, false, 0.4f)
                            }
                        }
                        Surface(
                            color = VoidObsidian.copy(alpha = 0.85f),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.5.dp, LuxuryGold.copy(alpha = pulse)),
                            modifier = Modifier.align(Alignment.TopStart).padding(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(Icons.Default.CenterFocusStrong, null, tint = LuxuryGold, modifier = Modifier.size(15.dp))
                                Text(
                                    text = "Spotlight: ${q.highlightTarget}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ChampagneGold,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    // Question Card + Voice Examiner Readout + Voice Answer Button
                    Card(
                        colors = CardDefaults.cardColors(containerColor = CardSlate),
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.dp, GoldBorder)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                text = if (isHindi) q.questionHi else q.questionEn,
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(
                                    onClick = { onSpeak(if (isHindi) q.questionHi else q.questionEn) },
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, PhysicsCyan.copy(alpha = 0.6f)),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = PhysicsCyan),
                                    modifier = Modifier.weight(1f).testTag("viva_speak_question")
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.VolumeUp, null, Modifier.size(17.dp))
                                    Spacer(Modifier.size(5.dp))
                                    Text(if (isHindi) "प्रश्न सुनें" else "Hear Q")
                                }
                                OutlinedButton(
                                    onClick = {
                                        runCatching {
                                            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                                                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                                                putExtra(RecognizerIntent.EXTRA_LANGUAGE, if (isHindi) "hi-IN" else "en-IN")
                                                putExtra(RecognizerIntent.EXTRA_PROMPT, if (isHindi) "अपना उत्तर बोलें..." else "Speak your viva answer...")
                                            }
                                            voiceLauncher.launch(intent)
                                        }
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, LuxuryGold.copy(alpha = 0.7f)),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = ChampagneGold),
                                    modifier = Modifier.weight(1f).testTag("viva_mic_answer")
                                ) {
                                    Icon(Icons.Default.Mic, null, Modifier.size(17.dp))
                                    Spacer(Modifier.size(5.dp))
                                    Text(if (isHindi) "बोलकर दें" else "Voice Ans")
                                }
                            }
                            if (!spokenAnswer.isNullOrBlank()) {
                                Text(
                                    text = if (isHindi) "आपने कहा: \"$spokenAnswer\"" else "Heard: \"$spokenAnswer\"",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = PhysicsCyan
                                )
                            }

                            // 4 Quick Options
                            val options = if (isHindi) q.optionsHi else q.optionsEn
                            options.forEachIndexed { idx, opt ->
                                val picked = selectedIdx != null
                                val isCorrect = idx == q.correctIndex
                                val bgColor = when {
                                    picked && isCorrect -> ChemistryEmeraldContainer
                                    picked && selectedIdx == idx -> DangerRed.copy(alpha = 0.22f)
                                    else -> VoidObsidian
                                }
                                val borderColor = when {
                                    picked && isCorrect -> VerifiedMint
                                    picked && selectedIdx == idx -> DangerRed
                                    else -> SurfaceStroke
                                }
                                Surface(
                                    onClick = {
                                        if (selectedIdx == null) {
                                            selectedIdx = idx
                                            if (idx == q.correctIndex) score++
                                            val fb = if (isHindi) q.feedbackHi else q.feedbackEn
                                            onSpeak(fb)
                                        }
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    color = bgColor,
                                    border = BorderStroke(1.dp, borderColor),
                                    modifier = Modifier.fillMaxWidth().testTag("viva_option_$idx")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(
                                            text = "${('A' + idx)}.",
                                            fontFamily = MonoFontFamily,
                                            color = ChampagneGold,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = opt,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = TextPrimary,
                                            modifier = Modifier.weight(1f)
                                        )
                                        if (picked && isCorrect) {
                                            Icon(Icons.Default.CheckCircle, null, tint = VerifiedMint, modifier = Modifier.size(18.dp))
                                        }
                                    }
                                }
                            }

                            // Instant Hinglish/Hindi Feedback & Next Button
                            AnimatedVisibility(visible = selectedIdx != null) {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Surface(color = ElevatedSlate, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                                        Text(
                                            text = if (isHindi) q.feedbackHi else q.feedbackEn,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = VerifiedMint,
                                            modifier = Modifier.padding(10.dp)
                                        )
                                    }
                                    Button(
                                        onClick = {
                                            if (qIdx < session.questions.lastIndex) {
                                                qIdx++
                                            } else {
                                                finished = true
                                                onCompleteViva(session, score)
                                            }
                                        },
                                        shape = RoundedCornerShape(14.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = LuxuryGold, contentColor = VoidObsidian),
                                        modifier = Modifier.fillMaxWidth().testTag("viva_next_button")
                                    ) {
                                        Text(
                                            text = if (qIdx < session.questions.lastIndex) {
                                                if (isHindi) "अगला प्रश्न →" else "Next Question →"
                                            } else {
                                                if (isHindi) "प्रमाण-पत्र प्राप्त करें ✓" else "Claim 3D Mastery Certificate ✓"
                                            },
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
    }
}
