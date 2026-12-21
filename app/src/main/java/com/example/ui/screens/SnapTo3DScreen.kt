package com.example.ui.screens

import android.app.Activity
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.os.Build
import android.provider.MediaStore
import android.speech.RecognizerIntent
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.DocumentScanner
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.OfflineBolt
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.engine.CareerInnovationCatalog
import com.example.engine.CinemaDirectorEngine
import com.example.engine.NcertCatalog
import com.example.engine.SnapScanResult
import com.example.model.AppLanguage
import com.example.model.SimId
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

sealed interface SnapScanUiState {
    data object Idle : SnapScanUiState
    data object Loading : SnapScanUiState
    data class Success(val result: SnapScanResult) : SnapScanUiState
    data class Error(val message: String) : SnapScanUiState
}

@Composable
fun SnapTo3DScreen(
    language: AppLanguage,
    scanState: SnapScanUiState,
    onBack: () -> Unit,
    onScanWithAi: (String, Bitmap?) -> Unit,
    onMatchOffline: (String) -> Unit,
    onLaunchSimulation: (SimId, Map<String, Float>) -> Unit,
    onSpeak: (String) -> Unit = {},
    onSaveOffline: (SimId, Map<String, Float>) -> Unit = { _, _ -> },
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }
    val context = LocalContext.current
    val isHindi = language == AppLanguage.HINDI

    var questionText by remember { mutableStateOf("") }
    var selectedBitmap by remember { mutableStateOf<Bitmap?>(null) }

    // Zero-permission Android Photo Picker (Play Policy compliant)
    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            runCatching {
                val bmp = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    val source = ImageDecoder.createSource(context.contentResolver, uri)
                    ImageDecoder.decodeBitmap(source) { decoder, _, _ ->
                        decoder.isMutableRequired = true
                    }
                } else {
                    @Suppress("DEPRECATION")
                    MediaStore.Images.Media.getBitmap(context.contentResolver, uri)
                }
                selectedBitmap = bmp.copy(Bitmap.Config.ARGB_8888, false)
            }
        }
    }

    // Standard system camera preview intent (no CAMERA manifest permission needed)
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        if (bitmap != null) selectedBitmap = bitmap
    }

    // Zero-permission Hindi/Hinglish voice input (adapted from Laxmi Mobile Shop Voice AI flow)
    val voiceLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val said = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()
            if (!said.isNullOrBlank()) {
                questionText = said
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 720.dp)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("snap_back_button")) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextPrimary)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isHindi) "QR-फ्री 'Any Page' 3D स्कैनर" else "QR-Free Any-Page 3D Scanner",
                    style = MaterialTheme.typography.headlineMedium,
                    color = ChampagneGold
                )
                Text(
                    text = if (isHindi) "अपग्रेडेड DIKSHA स्कैन • बिना QR कोड के कोई भी पेज/चित्र" else "Upgraded DIKSHA Scan • No QR Code Needed • Firebase AI",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary
                )
            }
        }

        // QR-Free Mode Capability Strip
        Surface(
            color = GoldContainer,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, GoldBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(Icons.Default.DocumentScanner, null, tint = LuxuryGold, modifier = Modifier.size(22.dp))
                Text(
                    text = if (isHindi) {
                        "किसी भी NCERT या रेफरेंस बुक का पैराग्राफ, सूत्र या 2D चित्र स्कैन करें — तुरंत 360° 3D मॉडल व लाइव स्लाइडर खोलें!"
                    } else {
                        "Snap ANY textbook paragraph, formula, or flat 2D diagram — instantly launches its interactive 360° 3D model with live sliders!"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = ChampagneGold
                )
            }
        }

        // Camera & Gallery Capture Card with Gold Corner Reticle
        Card(
            colors = CardDefaults.cardColors(containerColor = CardSlate),
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, GoldBorder)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (selectedBitmap != null) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(185.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(VoidObsidian)
                    ) {
                        Image(
                            bitmap = selectedBitmap!!.asImageBitmap(),
                            contentDescription = "Scanned textbook page or 2D diagram",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.fillMaxSize()
                        )
                        // Gold AI Scan Corner Reticle
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val pad = 18f
                            val arm = 36f
                            val col = LuxuryGold
                            // TL
                            drawLine(col, Offset(pad, pad), Offset(pad + arm, pad), 5f, StrokeCap.Round)
                            drawLine(col, Offset(pad, pad), Offset(pad, pad + arm), 5f, StrokeCap.Round)
                            // TR
                            drawLine(col, Offset(size.width - pad, pad), Offset(size.width - pad - arm, pad), 5f, StrokeCap.Round)
                            drawLine(col, Offset(size.width - pad, pad), Offset(size.width - pad, pad + arm), 5f, StrokeCap.Round)
                            // BL
                            drawLine(col, Offset(pad, size.height - pad), Offset(pad + arm, size.height - pad), 5f, StrokeCap.Round)
                            drawLine(col, Offset(pad, size.height - pad), Offset(pad, size.height - pad - arm), 5f, StrokeCap.Round)
                            // BR
                            drawLine(col, Offset(size.width - pad, size.height - pad), Offset(size.width - pad - arm, size.height - pad), 5f, StrokeCap.Round)
                            drawLine(col, Offset(size.width - pad, size.height - pad), Offset(size.width - pad, size.height - pad - arm), 5f, StrokeCap.Round)
                        }
                        Surface(
                            color = VoidObsidian.copy(alpha = 0.8f),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.align(Alignment.TopEnd).padding(8.dp)
                        ) {
                            Text(
                                text = if (isHindi) "QR-फ्री तैयार ✓" else "QR-Free Ready ✓",
                                style = MaterialTheme.typography.labelSmall,
                                color = VerifiedMint,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = { cameraLauncher.launch(null) },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = GoldContainer, contentColor = ChampagneGold),
                        border = BorderStroke(1.dp, GoldBorder),
                        modifier = Modifier.weight(1f).testTag("snap_camera_button")
                    ) {
                        Icon(Icons.Default.CameraAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.size(6.dp))
                        Text(if (isHindi) "पेज स्कैन करें" else "Scan Page")
                    }
                    Button(
                        onClick = {
                            photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = ElevatedSlate, contentColor = PhysicsCyan),
                        border = BorderStroke(1.dp, PhysicsCyan.copy(alpha = 0.45f)),
                        modifier = Modifier.weight(1f).testTag("snap_gallery_button")
                    ) {
                        Icon(Icons.Default.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.size(6.dp))
                        Text(if (isHindi) "गैलरी चित्र" else "Diagram Img")
                    }
                    Button(
                        onClick = {
                            runCatching {
                                val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                                    putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                                    putExtra(RecognizerIntent.EXTRA_LANGUAGE, if (isHindi) "hi-IN" else "en-IN")
                                    putExtra(RecognizerIntent.EXTRA_PROMPT, if (isHindi) "प्रश्न या सूत्र बोलें..." else "Speak your question or formula...")
                                }
                                voiceLauncher.launch(intent)
                            }
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = LuxuryGold, contentColor = VoidObsidian),
                        modifier = Modifier.testTag("snap_voice_mic_button")
                    ) {
                        Icon(Icons.Default.Mic, contentDescription = "Speak question", modifier = Modifier.size(20.dp))
                    }
                }

                // Quick QR-Free Sample Tap Chips
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        "Convex lens flat ray diagram f=15 u=30",
                        "SN2 backside nucleophilic inversion diagram",
                        "NCERT paragraph: DNA double helix base pairs GC=60%",
                        "Angle of repose formula tan theta = mu = 0.58"
                    ).forEach { sample ->
                        Surface(
                            onClick = { questionText = sample },
                            shape = RoundedCornerShape(10.dp),
                            color = ElevatedSlate,
                            border = BorderStroke(1.dp, SurfaceStroke)
                        ) {
                            Text(
                                text = sample.take(28) + if (sample.length > 28) "…" else "",
                                style = MaterialTheme.typography.labelSmall,
                                color = PhysicsCyan,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = questionText,
                    onValueChange = { questionText = it },
                    modifier = Modifier.fillMaxWidth().testTag("snap_question_input"),
                    minLines = 2,
                    maxLines = 4,
                    label = { Text(if (isHindi) "पैराग्राफ, सूत्र या प्रश्न पेस्ट करें" else "Paste Any Book Paragraph, Formula or Question") },
                    placeholder = {
                        Text(if (isHindi) "जैसे: DNA double helix paragraph या ray diagram..." else "e.g. Convex lens ray diagram f=15cm, u=30cm...")
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = LuxuryGold,
                        unfocusedBorderColor = SurfaceStroke,
                        focusedContainerColor = VoidObsidian,
                        unfocusedContainerColor = VoidObsidian,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    )
                )

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = { onScanWithAi(questionText, selectedBitmap) },
                        enabled = scanState !is SnapScanUiState.Loading && (questionText.isNotBlank() || selectedBitmap != null),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = LuxuryGold, contentColor = VoidObsidian),
                        modifier = Modifier.weight(1.3f).testTag("snap_ai_analyze_button")
                    ) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.size(6.dp))
                        Text(if (isHindi) "AI 3D पहचानें" else "Convert to 3D", fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = { onMatchOffline(questionText) },
                        enabled = questionText.isNotBlank(),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, ChemistryEmerald.copy(alpha = 0.6f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = ChemistryEmerald),
                        modifier = Modifier.weight(1f).testTag("snap_offline_button")
                    ) {
                        Icon(Icons.Default.OfflineBolt, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.size(4.dp))
                        Text(if (isHindi) "ऑफ़लाइन" else "Offline")
                    }
                }
            }
        }

        // Scan State Feedback
        when (scanState) {
            is SnapScanUiState.Loading -> {
                Card(colors = CardDefaults.cardColors(containerColor = CardSlate), shape = RoundedCornerShape(18.dp)) {
                    Row(
                        modifier = Modifier.padding(18.dp).fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        CircularProgressIndicator(color = LuxuryGold, modifier = Modifier.size(28.dp))
                        Text(
                            text = if (isHindi) "Gemini AI बिना QR कोड के चित्र/पैराग्राफ पढ़कर 3D मॉडल तैयार कर रहा है..." else "Gemini AI is reading your page/diagram & building the interactive 3D scene...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextPrimary
                        )
                    }
                }
            }
            is SnapScanUiState.Error -> {
                Card(
                    colors = CardDefaults.cardColors(containerColor = DangerRed.copy(alpha = 0.14f)),
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, DangerRed.copy(alpha = 0.5f))
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = scanState.message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextPrimary
                        )
                        Button(
                            onClick = { onMatchOffline(questionText) },
                            colors = ButtonDefaults.buttonColors(containerColor = ChemistryEmerald, contentColor = VoidObsidian),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.OfflineBolt, null, Modifier.size(18.dp))
                            Spacer(Modifier.size(6.dp))
                            Text(if (isHindi) "ऑफ़लाइन पैटर्न इंजन से खोलें" else "Use Offline Pattern Matcher")
                        }
                    }
                }
            }
            is SnapScanUiState.Success -> {
                val res = scanState.result
                val meta = remember(res.simId) { NcertCatalog.byId(res.simId) }
                val guide = remember(res.simId) { CinemaDirectorEngine.guideFor(res.simId) }
                val career = CareerInnovationCatalog.forSimulation(res.simId)
                var scanTab by remember(res.simId) { mutableStateOf(0) } // 0=Cinema, 1=Guruji, 2=Trick

                Card(
                    colors = CardDefaults.cardColors(containerColor = CardSlate),
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, VerifiedMint.copy(alpha = 0.65f))
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.horizontalScroll(rememberScrollState())
                        ) {
                            Surface(color = ChemistryEmeraldContainer, shape = RoundedCornerShape(10.dp)) {
                                Row(modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Icon(Icons.Default.Verified, null, tint = VerifiedMint, modifier = Modifier.size(14.dp))
                                    Text(res.source, style = MaterialTheme.typography.labelSmall, color = VerifiedMint, fontWeight = FontWeight.Bold)
                                }
                            }
                            Surface(color = GoldContainer, shape = RoundedCornerShape(10.dp)) {
                                Text(res.inputType, style = MaterialTheme.typography.labelSmall, color = ChampagneGold, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                            }
                            Text(res.ncertRef, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                        }
                        Text(res.conceptTitle, style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                        // Part 4: Editable OCR Verification & Honest Fallback Notice
                        var editableOcr by remember(res.conceptTitle) { mutableStateOf(questionText.ifBlank { res.conceptTitle }) }
                        OutlinedTextField(
                            value = editableOcr,
                            onValueChange = { editableOcr = it },
                            label = { Text(if (isHindi) "पहचाना गया प्रश्न (त्रुटि हो तो सुधारें)" else "Recognized Text (Fix OCR typos & re-verify)") },
                            singleLine = true,
                            shape = RoundedCornerShape(10.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = PhysicsCyan,
                                unfocusedBorderColor = SurfaceStroke,
                                focusedContainerColor = VoidObsidian,
                                unfocusedContainerColor = VoidObsidian,
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary
                            ),
                            modifier = Modifier.fillMaxWidth().testTag("snap_ocr_edit_input")
                        )
                        if (res.source.contains("Offline", ignoreCase = true)) {
                            Text(
                                text = if (isHindi) "नोट: यह ऑफ़लाइन कीवर्ड मिलान है; अनदेखे प्रश्नों की पुष्टि हेतु इंटरनेट होने पर ऑनलाइन AI से पुनः जाँचें।" else "Note: Offline keyword match used. Re-verify with Online AI when connected for novel problems.",
                                style = MaterialTheme.typography.labelSmall,
                                color = ChampagneGold
                            )
                        }
                        if (res.detectedLabels.isNotEmpty()) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
                                res.detectedLabels.forEach { lbl ->
                                    Surface(color = ElevatedSlate, shape = RoundedCornerShape(8.dp)) {
                                        Text(lbl, style = MaterialTheme.typography.labelSmall, color = PhysicsCyan, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                                    }
                                }
                            }
                        }

                        // 3-Mode Post-Scan Solution Tabs
                        Row(
                            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            FilterChip(
                                selected = scanTab == 0,
                                onClick = { scanTab = 0 },
                                label = { Text(if (isHindi) "3D सिनेमा" else "3D Cinema") },
                                leadingIcon = { Icon(Icons.Default.Movie, null, Modifier.size(16.dp)) },
                                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = GoldContainer, selectedLabelColor = ChampagneGold, selectedLeadingIconColor = LuxuryGold),
                                modifier = Modifier.testTag("snap_tab_cinema")
                            )
                            FilterChip(
                                selected = scanTab == 1,
                                onClick = { scanTab = 1 },
                                label = { Text(if (isHindi) "गुरुजी मोड" else "Guruji Mode") },
                                leadingIcon = { Icon(Icons.Default.School, null, Modifier.size(16.dp)) },
                                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = GoldContainer, selectedLabelColor = ChampagneGold, selectedLeadingIconColor = LuxuryGold),
                                modifier = Modifier.testTag("snap_tab_guruji")
                            )
                            FilterChip(
                                selected = scanTab == 2,
                                onClick = { scanTab = 2 },
                                label = { Text(if (isHindi) "रफ़-शीट ट्रिक" else "Rough-Sheet") },
                                leadingIcon = { Icon(Icons.Default.Bolt, null, Modifier.size(16.dp)) },
                                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = GoldContainer, selectedLabelColor = ChampagneGold, selectedLeadingIconColor = LuxuryGold),
                                modifier = Modifier.testTag("snap_tab_trick")
                            )
                        }

                        when (scanTab) {
                            0 -> {
                                Text(
                                    text = if (isHindi && res.explanationHi.isNotBlank()) res.explanationHi else res.explanationEn,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextSecondary
                                )
                                Button(
                                    onClick = { onLaunchSimulation(res.simId, res.params) },
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = LuxuryGold, contentColor = VoidObsidian),
                                    modifier = Modifier.fillMaxWidth().testTag("snap_launch_3d_button")
                                ) {
                                    Icon(Icons.Default.PlayArrow, null, Modifier.size(20.dp))
                                    Spacer(Modifier.size(6.dp))
                                    Text(if (isHindi) "लाइव 360° 3D सिनेमा खोलें (+40 XP)" else "Launch 360° 3D Cinema (+40 XP)", fontWeight = FontWeight.Bold)
                                }
                            }
                            1 -> {
                                Surface(color = VoidObsidian, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = if (isHindi) "गुरुजी शिक्षक व सरल बोलचाल" else "Guruji Teacher + Desi Analogy",
                                                style = MaterialTheme.typography.labelLarge,
                                                color = ChampagneGold
                                            )
                                            IconButton(
                                                onClick = { onSpeak(if (isHindi) guide.gurujiWhyHi else guide.gurujiWhyEn) },
                                                modifier = Modifier.testTag("snap_guruji_speak")
                                            ) {
                                                Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "Read Guruji explanation", tint = LuxuryGold)
                                            }
                                        }
                                        Text(
                                            text = if (isHindi) guide.gurujiWhyHi else guide.gurujiWhyEn,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = TextPrimary
                                        )
                                        Text(
                                            text = "🌾 " + if (isHindi) guide.desiAnalogHi else guide.desiAnalogEn,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = VerifiedMint
                                        )
                                    }
                                }
                            }
                            else -> {
                                val tricks = if (isHindi) guide.roughSheetTrickHi else guide.roughSheetTrickEn
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    tricks.forEach { t ->
                                        Surface(color = VoidObsidian, shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
                                            Text(
                                                text = t,
                                                fontFamily = MonoFontFamily,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = VerifiedMint,
                                                modifier = Modifier.padding(10.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Indian Science Mission Link teaser
                        Surface(color = ElevatedSlate, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Default.RocketLaunch, null, tint = LuxuryGold, modifier = Modifier.size(18.dp))
                                Text(
                                    text = "${career.missionTag}: ${if (isHindi) career.titleHi else career.titleEn}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ChampagneGold
                                )
                            }
                        }

                        // Unified Master Summary Card (अंतिम निचोड़)
                        Surface(
                            color = GoldContainer,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, LuxuryGold),
                            modifier = Modifier.fillMaxWidth().testTag("snap_master_summary_card")
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = if (isHindi) "अंतिम निचोड़ (Master Summary)" else "Unified Master Summary (अंतिम निचोड़)",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = ChampagneGold,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "👁️ " + if (isHindi) guide.visualTakeawayHi else guide.visualTakeawayEn,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextPrimary
                                )
                                Text(
                                    text = meta.primaryFormula,
                                    fontFamily = MonoFontFamily,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = VerifiedMint
                                )
                                Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Icon(Icons.Default.Warning, null, tint = DangerRed, modifier = Modifier.size(16.dp))
                                    Text(
                                        text = if (isHindi) guide.trapAlertHi else guide.trapAlertEn,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = DangerRed
                                    )
                                }
                                OutlinedButton(
                                    onClick = { onSaveOffline(res.simId, res.params) },
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, LuxuryGold),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = ChampagneGold),
                                    modifier = Modifier.fillMaxWidth().testTag("snap_save_offline_button")
                                ) {
                                    Icon(Icons.Default.BookmarkAdd, null, Modifier.size(18.dp))
                                    Spacer(Modifier.size(6.dp))
                                    Text(if (isHindi) "ऑफ़लाइन सेव करें" else "Save Offline", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
            SnapScanUiState.Idle -> {}
        }
        Spacer(modifier = Modifier.height(20.dp))
    }
}
