package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.engine.UnitCinemaCatalog
import com.example.engine.UnitCinemaSaga
import com.example.model.AppLanguage
import com.example.model.SimId
import com.example.model.Subject
import com.example.ui.theme.CardSlate
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ChemistryEmerald
import com.example.ui.theme.ChemistryEmeraldContainer
import com.example.ui.theme.ElevatedSlate
import com.example.ui.theme.GoldBorder
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.LuxuryGold
import com.example.ui.theme.MathsIndigo
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.PhysicsCyan
import com.example.ui.theme.SurfaceStroke
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VerifiedMint
import com.example.ui.theme.VoidObsidian
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun UnitCinemaScreen(
    language: AppLanguage,
    onBack: () -> Unit,
    onOpenSim: (SimId) -> Unit,
    onSpeak: (String) -> Unit,
    onSaveRevisionCard: (UnitCinemaSaga) -> Unit = {},
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }
    val isHindi = language == AppLanguage.HINDI

    var subjectFilter by remember { mutableStateOf<Subject?>(null) }
    val filteredSagas = remember(subjectFilter) {
        if (subjectFilter == null) UnitCinemaCatalog.sagas
        else UnitCinemaCatalog.sagas.filter { it.subject == subjectFilter }
    }
    var selectedSaga by remember(filteredSagas) { mutableStateOf(filteredSagas.first()) }
    var activeChapterIdx by remember(selectedSaga.id) { mutableIntStateOf(0) }
    var autoPlay by remember { mutableStateOf(true) }
    var phase by remember { mutableFloatStateOf(0f) }

    // Continuous 60fps cartoon movie animation clock
    LaunchedEffect(autoPlay) {
        if (!autoPlay) return@LaunchedEffect
        var last = 0L
        while (true) {
            withFrameNanos { now ->
                if (last != 0L) {
                    val dt = (now - last) / 1_000_000_000f
                    phase = (phase + dt * 1.4f) % (2f * PI.toFloat())
                }
                last = now
            }
        }
    }

    LaunchedEffect(autoPlay, selectedSaga.id, activeChapterIdx) {
        if (autoPlay && selectedSaga.chapters.size > 1) {
            delay(5000L)
            activeChapterIdx = (activeChapterIdx + 1) % selectedSaga.chapters.size
        }
    }

    val safeIdx = activeChapterIdx.coerceIn(0, selectedSaga.chapters.lastIndex)
    val ch = selectedSaga.chapters[safeIdx]
    val accent = subjectColor(selectedSaga.subject)

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 760.dp),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header
        item {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("cinema_back_button")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextPrimary)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isHindi) "विजुअल वन-शॉट यूनिट सिनेमा" else "Visual One-Shot Unit Cinema",
                        style = MaterialTheme.typography.headlineMedium,
                        color = ChampagneGold
                    )
                    Text(
                        text = if (isHindi) "11 कनेक्टेड महा-मूवी • भारत गुरुजी + 10-वर्षीय वेटेज" else "11 Connected PCMB Sagas • Bharat Guruji + 10-Yr Weightage",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                }
            }
        }

        // Subject Filter Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = subjectFilter == null,
                    onClick = { subjectFilter = null },
                    label = { Text(if (isHindi) "सभी (${UnitCinemaCatalog.sagas.size})" else "All (${UnitCinemaCatalog.sagas.size})") }
                )
                Subject.entries.forEach { subj ->
                    val count = UnitCinemaCatalog.sagas.count { it.subject == subj }
                    FilterChip(
                        selected = subjectFilter == subj,
                        onClick = { subjectFilter = subj },
                        label = { Text("${if (isHindi) subj.titleHindi else subj.titleHinglish} ($count)") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = subjectContainer(subj),
                            selectedLabelColor = subjectColor(subj)
                        )
                    )
                }
            }
        }

        // Unit Saga Selector Chips
        item {
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                filteredSagas.forEach { saga ->
                    val sAccent = subjectColor(saga.subject)
                    FilterChip(
                        selected = selectedSaga.id == saga.id,
                        onClick = {
                            selectedSaga = saga
                            activeChapterIdx = 0
                        },
                        label = { Text(if (isHindi) saga.titleHi else saga.titleEn, maxLines = 1) },
                        leadingIcon = { Icon(Icons.Default.Movie, null, tint = sAccent, modifier = Modifier.size(16.dp)) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = GoldContainer,
                            selectedLabelColor = ChampagneGold
                        )
                    )
                }
            }
        }

        // Cartoon & 3D Hybrid Movie Stage with Bharat Guruji + Animated Formula Cheat-Sheet
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = CardSlate),
                shape = RoundedCornerShape(22.dp),
                border = BorderStroke(1.5.dp, LuxuryGold)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    // Verified 10-Year Exam Weightage Callout Banner
                    Surface(
                        color = ChemistryEmeraldContainer,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, VerifiedMint.copy(alpha = 0.6f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Default.TrendingUp, null, tint = VerifiedMint, modifier = Modifier.size(16.dp))
                            Text(
                                text = if (isHindi) selectedSaga.examWeightageHi else selectedSaga.examWeightageEn,
                                style = MaterialTheme.typography.labelSmall,
                                color = VerifiedMint,
                                fontWeight = FontWeight.Bold,
                                maxLines = 2
                            )
                        }
                    }

                    // Live Animated Cartoon Mentor + Subject Motion Canvas
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(210.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Brush.radialGradient(listOf(Color(0xFF142442), VoidObsidian)))
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val w = size.width
                            val h = size.height
                            // Subtle chalk grid
                            val gridCol = Color(0xFF1F3860).copy(alpha = 0.5f)
                            var gx = 0f
                            while (gx < w) {
                                drawLine(gridCol, Offset(gx, 0f), Offset(gx, h), 1f)
                                gx += 40f
                            }

                            // Original Stylized "Bharat Guruji" Cartoon Mentor (left side)
                            val bob = sin(phase * 1.5f) * 5f
                            val gxBase = w * 0.17f
                            val gyBase = h * 0.64f + bob
                            // Shoulders / Kurta with Imperial Saffron sash
                            drawArc(
                                color = Color(0xFF1E3A5F),
                                startAngle = 180f, sweepAngle = 180f, useCenter = true,
                                topLeft = Offset(gxBase - 42f, gyBase - 12f),
                                size = Size(84f, 82f)
                            )
                            drawLine(LuxuryGold, Offset(gxBase - 18f, gyBase - 6f), Offset(gxBase + 26f, gyBase + 48f), 10f, StrokeCap.Round)
                            // Head
                            drawCircle(Color(0xFFE7B68A), radius = 26f, center = Offset(gxBase, gyBase - 34f))
                            // Hair & Glasses
                            drawArc(Color(0xFF1E2430), 180f, 180f, true, Offset(gxBase - 27f, gyBase - 61f), Size(54f, 34f))
                            drawCircle(Color(0xFF0A1426), radius = 7f, center = Offset(gxBase - 9f, gyBase - 36f), style = Stroke(2.2f))
                            drawCircle(Color(0xFF0A1426), radius = 7f, center = Offset(gxBase + 9f, gyBase - 36f), style = Stroke(2.2f))
                            drawLine(Color(0xFF0A1426), Offset(gxBase - 2f, gyBase - 36f), Offset(gxBase + 2f, gyBase - 36f), 2f)
                            // Warm smile
                            drawArc(Color(0xFF5A2E1A), 15f, 150f, false, Offset(gxBase - 10f, gyBase - 28f), Size(20f, 12f), style = Stroke(2.6f, cap = StrokeCap.Round))
                            // Animated waving laser pointer hand
                            val tipX = w * 0.43f + cos(phase) * 14f
                            val tipY = h * 0.36f + sin(phase * 2f) * 18f
                            drawLine(Color(0xFFE7B68A), Offset(gxBase + 32f, gyBase + 2f), Offset(tipX - 30f, tipY + 26f), 9f, StrokeCap.Round)
                            drawLine(LuxuryGold, Offset(tipX - 30f, tipY + 26f), Offset(tipX, tipY), 4f, StrokeCap.Round)
                            drawCircle(LuxuryGold.copy(alpha = 0.85f), radius = 6f, center = Offset(tipX, tipY))

                            // Right-side Subject Animated Hybrid Motion Visual
                            val rx = w * 0.68f
                            val ry = h * 0.50f
                            when (selectedSaga.subject) {
                                Subject.PHYSICS -> {
                                    // Moving arc + rolling glowing particle
                                    val path = Path().apply {
                                        moveTo(w * 0.44f, h * 0.78f)
                                        quadraticTo(w * 0.68f, h * 0.14f, w * 0.92f, h * 0.78f)
                                    }
                                    drawPath(path, PhysicsCyan.copy(alpha = 0.7f), style = Stroke(4f))
                                    val t = (phase / (2f * PI.toFloat()))
                                    val px = (1 - t) * (1 - t) * (w * 0.44f) + 2 * (1 - t) * t * (w * 0.68f) + t * t * (w * 0.92f)
                                    val py = (1 - t) * (1 - t) * (h * 0.78f) + 2 * (1 - t) * t * (h * 0.14f) + t * t * (h * 0.78f)
                                    drawCircle(LuxuryGold, 13f, Offset(px, py))
                                    drawCircle(PhysicsCyan.copy(alpha = 0.35f), 22f, Offset(px, py))
                                }
                                Subject.CHEMISTRY -> {
                                    // Spinning electron orbitals & glowing nucleus
                                    drawCircle(ChemistryEmerald, 14f, Offset(rx, ry))
                                    for (k in 0..2) {
                                        val ang = phase + k * 2.09f
                                        drawCircle(ChemistryEmerald.copy(alpha = 0.32f), 42f + k * 14f, Offset(rx, ry), style = Stroke(2f))
                                        drawCircle(LuxuryGold, 7f, Offset(rx + cos(ang) * (42f + k * 14f), ry + sin(ang) * (42f + k * 14f)))
                                    }
                                }
                                Subject.MATHEMATICS -> {
                                    // Morphing Sine / Area-Under-Curve Integral fill
                                    val wave = Path()
                                    val area = Path()
                                    area.moveTo(w * 0.44f, ry + 34f)
                                    for (i in 0..24) {
                                        val f = i / 24f
                                        val wx = w * 0.44f + f * (w * 0.48f)
                                        val wy = ry - sin(f * 2f * PI.toFloat() + phase) * 40f
                                        if (i == 0) wave.moveTo(wx, wy) else wave.lineTo(wx, wy)
                                        area.lineTo(wx, wy)
                                    }
                                    area.lineTo(w * 0.92f, ry + 34f)
                                    area.close()
                                    drawPath(area, MathsIndigo.copy(alpha = 0.28f))
                                    drawPath(wave, MathsIndigo, style = Stroke(4f))
                                }
                                Subject.BIOLOGY -> {
                                    // Animated DNA double helix ladder
                                    for (i in 0..10) {
                                        val f = i / 10f
                                        val y = h * 0.16f + f * (h * 0.68f)
                                        val off = sin(f * 5f + phase) * 34f
                                        drawLine(VerifiedMint.copy(alpha = 0.65f), Offset(rx - off, y), Offset(rx + off, y), 3f)
                                        drawCircle(PhysicsCyan, 6f, Offset(rx - off, y))
                                        drawCircle(LuxuryGold, 6f, Offset(rx + off, y))
                                    }
                                }
                            }
                        }

                        // Scene Weightage Pill (Top-Right)
                        Surface(
                            color = VoidObsidian.copy(alpha = 0.85f),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, LuxuryGold.copy(alpha = 0.7f)),
                            modifier = Modifier.align(Alignment.TopEnd).padding(8.dp)
                        ) {
                            Text(
                                text = "PYQ: ${ch.weightageTag}",
                                fontFamily = MonoFontFamily,
                                style = MaterialTheme.typography.labelSmall,
                                color = ChampagneGold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }

                        // In-Video Animated Formula Cheat-Sheet overlay (Bottom-Right)
                        Surface(
                            color = VoidObsidian.copy(alpha = 0.86f),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, accent.copy(alpha = 0.65f)),
                            modifier = Modifier.align(Alignment.BottomEnd).padding(8.dp)
                        ) {
                            Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
                                Text(
                                    text = if (isHindi) "लाइव सूत्र शीट:" else "Animated Formula:",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = VerifiedMint
                                )
                                Text(
                                    text = ch.formula,
                                    fontFamily = MonoFontFamily,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = ChampagneGold,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    // Connected Chapter Progress & Mentor Script
                    LinearProgressIndicator(
                        progress = { (safeIdx + 1f) / selectedSaga.chapters.size },
                        color = LuxuryGold,
                        trackColor = ElevatedSlate,
                        modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(4.dp))
                    )
                    Surface(color = VoidObsidian, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = if (isHindi) "भारत गुरुजी • ${ch.stepTitleHi}" else "Bharat Guruji • ${ch.stepTitleEn}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = ChampagneGold
                                )
                                Text(
                                    text = if (isHindi) ch.gurujiLineHi else ch.gurujiLineEn,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextPrimary
                                )
                            }
                            IconButton(
                                onClick = { onSpeak(if (isHindi) ch.gurujiLineHi else ch.gurujiLineEn) },
                                modifier = Modifier.testTag("cinema_guruji_voice")
                            ) {
                                Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "Hear Bharat Guruji", tint = LuxuryGold)
                            }
                        }
                    }

                    // Movie Playback Controls
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = { autoPlay = !autoPlay },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (autoPlay) VerifiedMint else ElevatedSlate,
                                contentColor = if (autoPlay) VoidObsidian else ChampagneGold
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f).testTag("cinema_autoplay_button")
                        ) {
                            Text(if (autoPlay) (if (isHindi) "रोकें" else "Pause Movie") else (if (isHindi) "ऑटो-प्ले मूवी" else "Auto-Play Movie"))
                        }
                        Button(
                            onClick = { onOpenSim(ch.simId) },
                            colors = ButtonDefaults.buttonColors(containerColor = LuxuryGold, contentColor = VoidObsidian),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f).testTag("cinema_open_3d_button")
                        ) {
                            Icon(Icons.Default.PlayArrow, null, Modifier.size(18.dp))
                            Spacer(Modifier.size(4.dp))
                            Text(if (isHindi) "लाइव 3D खोलें" else "Open Live 3D", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Synchronized One-Shot Short Notes & Connected Flowchart Card Below Player
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = CardSlate),
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, VerifiedMint.copy(alpha = 0.55f))
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = if (isHindi) "सिंक्रनाइज़्ड वन-शॉट शॉर्ट नोट्स व फ़्लोचार्ट" else "Synchronized One-Shot Short Notes & Flowchart",
                        style = MaterialTheme.typography.titleMedium,
                        color = VerifiedMint,
                        fontWeight = FontWeight.Bold
                    )
                    Surface(color = VoidObsidian, shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = selectedSaga.flowChain,
                            fontFamily = MonoFontFamily,
                            style = MaterialTheme.typography.labelMedium,
                            color = ChampagneGold,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                    Text(
                        text = if (isHindi) selectedSaga.ncertNotesHi else selectedSaga.ncertNotesEn,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextPrimary
                    )
                    val notes = if (isHindi) selectedSaga.shortNotesHi else selectedSaga.shortNotesEn
                    notes.forEach { n ->
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.Top) {
                            Text("✓", color = VerifiedMint, fontWeight = FontWeight.Bold)
                            Text(n, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                        }
                    }
                    OutlinedButton(
                        onClick = { onSaveRevisionCard(selectedSaga) },
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, LuxuryGold),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = ChampagneGold),
                        modifier = Modifier.fillMaxWidth().testTag("cinema_save_revision_card")
                    ) {
                        Icon(Icons.Default.BookmarkAdd, null, Modifier.size(18.dp))
                        Spacer(Modifier.size(6.dp))
                        Text(if (isHindi) "ऑफ़लाइन रिवीजन कार्ड सेव करें" else "Save Offline Revision Card", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Connected Chapter Timeline Cards
        items(selectedSaga.chapters) { itemCh ->
            val idx = selectedSaga.chapters.indexOf(itemCh)
            val isCurrent = idx == safeIdx
            Card(
                onClick = { activeChapterIdx = idx },
                colors = CardDefaults.cardColors(containerColor = if (isCurrent) GoldContainer else CardSlate),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, if (isCurrent) LuxuryGold else SurfaceStroke),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp).fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = if (isHindi) itemCh.stepTitleHi else itemCh.stepTitleEn,
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                        Text(
                            text = "${itemCh.formula}  •  ${itemCh.weightageTag}",
                            fontFamily = MonoFontFamily,
                            style = MaterialTheme.typography.labelSmall,
                            color = VerifiedMint
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(ElevatedSlate),
                        contentAlignment = Alignment.Center
                    ) {
                        IconButton(onClick = { onOpenSim(itemCh.simId) }) {
                            Icon(Icons.Default.PlayArrow, contentDescription = "Open chapter in 3D", tint = LuxuryGold)
                        }
                    }
                }
            }
        }
        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}
