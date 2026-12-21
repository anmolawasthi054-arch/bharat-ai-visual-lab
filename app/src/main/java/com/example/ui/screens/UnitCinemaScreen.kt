package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Pause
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.engine.UnitCinemaCatalog
import com.example.engine.UnitCinemaSaga
import com.example.model.AppLanguage
import com.example.model.SimId
import com.example.model.Subject
import com.example.ui.theme.CardSlate
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ChemistryEmeraldContainer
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
import kotlinx.coroutines.delay

/**
 * Clean, Swayam Prabha-inspired Visual One-Shot Unit Cinema & Video Channel Library.
 * Features bespoke 3D artwork (Bharat Guruji + PCMB domain thumbnails), numbered video channels,
 * 10-year exam weightage callouts, synchronized short notes, and offline revision card export.
 */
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

    LaunchedEffect(autoPlay, selectedSaga.id, activeChapterIdx) {
        if (autoPlay && selectedSaga.chapters.size > 1) {
            delay(5000L)
            activeChapterIdx = (activeChapterIdx + 1) % selectedSaga.chapters.size
        }
    }

    val safeIdx = activeChapterIdx.coerceIn(0, selectedSaga.chapters.lastIndex)
    val ch = selectedSaga.chapters[safeIdx]
    val accent = subjectColor(selectedSaga.subject)
    val activeChannelNo = (UnitCinemaCatalog.sagas.indexOfFirst { it.id == selectedSaga.id } + 1).coerceAtLeast(1)

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 780.dp),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Clean Top Header
        item {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("cinema_back_button")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextPrimary)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isHindi) "यूनिट सिनेमा व वीडियो चैनल" else "Unit Cinema & Video Channels",
                        style = MaterialTheme.typography.headlineMedium,
                        color = ChampagneGold,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (isHindi) "11 स्वच्छ महा-मूवी • भारत गुरुजी • 10-वर्षीय PYQ वेटेज" else "11 Clean PCMB Channels • Bharat Guruji • 10-Yr Weightage",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                }
                Surface(color = GoldContainer, shape = RoundedCornerShape(10.dp), border = BorderStroke(1.dp, GoldBorder)) {
                    Text(
                        text = "CH ${"%02d".format(activeChannelNo)}",
                        fontFamily = MonoFontFamily,
                        style = MaterialTheme.typography.labelLarge,
                        color = ChampagneGold,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }
        }

        // Clean Featured Cinema Player Stage (Bespoke 3D Bharat Guruji Artwork)
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = CardSlate),
                shape = RoundedCornerShape(22.dp),
                border = BorderStroke(1.dp, GoldBorder)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    // Clean 16:9 Studio Stage
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(16f / 9f)
                            .clip(RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp))
                            .background(VoidObsidian)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_guruji_mentor),
                            contentDescription = "Bharat Guruji 3D Educational Video Mentor",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        // Subtle bottom scrim only so Guruji stays bright & crisp
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            Color.Transparent,
                                            Color.Transparent,
                                            VoidObsidian.copy(alpha = 0.88f)
                                        )
                                    )
                                )
                        )
                        // Top-left subtle status badge
                        Surface(
                            color = VoidObsidian.copy(alpha = 0.78f),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, accent.copy(alpha = 0.75f)),
                            modifier = Modifier.align(Alignment.TopStart).padding(10.dp)
                        ) {
                            Text(
                                text = "CH ${"%02d".format(activeChannelNo)} • ${if (isHindi) selectedSaga.subject.titleHindi else selectedSaga.subject.titleHinglish}",
                                fontFamily = MonoFontFamily,
                                style = MaterialTheme.typography.labelSmall,
                                color = accent,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                            )
                        }
                        // Top-right PYQ weightage badge
                        Surface(
                            color = VoidObsidian.copy(alpha = 0.78f),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, LuxuryGold.copy(alpha = 0.75f)),
                            modifier = Modifier.align(Alignment.TopEnd).padding(10.dp)
                        ) {
                            Text(
                                text = "PYQ: ${ch.weightageTag}",
                                fontFamily = MonoFontFamily,
                                style = MaterialTheme.typography.labelSmall,
                                color = ChampagneGold,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                            )
                        }
                        // Bottom clean title + live formula overlay strip
                        Row(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.Bottom,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isHindi) ch.stepTitleHi else ch.stepTitleEn,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimary,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = if (isHindi) "दृश्य ${safeIdx + 1}/${selectedSaga.chapters.size}" else "Scene ${safeIdx + 1} of ${selectedSaga.chapters.size}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = VerifiedMint
                                )
                            }
                            Surface(
                                color = VoidObsidian.copy(alpha = 0.9f),
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, accent.copy(alpha = 0.65f))
                            ) {
                                Text(
                                    text = ch.formula,
                                    fontFamily = MonoFontFamily,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ChampagneGold,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }

                    // Details, Progress, Script & Controls (airy padding)
                    Column(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = if (isHindi) selectedSaga.titleHi else selectedSaga.titleEn,
                            style = MaterialTheme.typography.titleLarge,
                            color = ChampagneGold,
                            fontWeight = FontWeight.Bold
                        )
                        // Clean 10-year exam weightage callout
                        Surface(
                            color = ChemistryEmeraldContainer,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Default.TrendingUp, null, tint = VerifiedMint, modifier = Modifier.size(16.dp))
                                Text(
                                    text = if (isHindi) selectedSaga.examWeightageHi else selectedSaga.examWeightageEn,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = VerifiedMint,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 2
                                )
                            }
                        }

                        LinearProgressIndicator(
                            progress = { (safeIdx + 1f) / selectedSaga.chapters.size },
                            color = LuxuryGold,
                            trackColor = ElevatedSlate,
                            modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp))
                        )

                        // Bharat Guruji clean narration bar
                        Surface(color = VoidObsidian, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = if (isHindi) ch.gurujiLineHi else ch.gurujiLineEn,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextPrimary,
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(
                                    onClick = { onSpeak(if (isHindi) ch.gurujiLineHi else ch.gurujiLineEn) },
                                    modifier = Modifier.testTag("cinema_guruji_voice")
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "Hear Bharat Guruji", tint = LuxuryGold)
                                }
                            }
                        }

                        // Clean Action Row
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp)
                        ) {
                            OutlinedButton(
                                onClick = { autoPlay = !autoPlay },
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, if (autoPlay) VerifiedMint else GoldBorder),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = if (autoPlay) VerifiedMint else ChampagneGold),
                                modifier = Modifier.weight(1f).testTag("cinema_autoplay_button")
                            ) {
                                Icon(if (autoPlay) Icons.Default.Pause else Icons.Default.PlayArrow, null, Modifier.size(18.dp))
                                Spacer(Modifier.size(6.dp))
                                Text(if (autoPlay) (if (isHindi) "रोकें" else "Pause") else (if (isHindi) "प्ले करें" else "Auto-Play"))
                            }
                            Button(
                                onClick = { onOpenSim(ch.simId) },
                                colors = ButtonDefaults.buttonColors(containerColor = LuxuryGold, contentColor = VoidObsidian),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1.2f).testTag("cinema_open_3d_button")
                            ) {
                                Icon(Icons.Default.PlayArrow, null, Modifier.size(18.dp))
                                Spacer(Modifier.size(4.dp))
                                Text(if (isHindi) "लाइव 3D खोलें" else "Open Live 3D", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // Clean Scene Chapter Pills Strip (Switch scenes inside the active video)
        item {
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                selectedSaga.chapters.forEachIndexed { idx, scene ->
                    val isCurr = idx == safeIdx
                    FilterChip(
                        selected = isCurr,
                        onClick = { activeChapterIdx = idx },
                        label = { Text("${idx + 1}. ${(if (isHindi) scene.stepTitleHi else scene.stepTitleEn).take(22)}") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = GoldContainer,
                            selectedLabelColor = ChampagneGold
                        )
                    )
                }
            }
        }

        // Synchronized Short Notes & Connected Flowchart Below Player
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = CardSlate),
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, SurfaceStroke)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = if (isHindi) "सिंक्रनाइज़्ड शॉर्ट नोट्स व फ़्लोचार्ट" else "Synchronized Short Notes & Flowchart",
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
                    val notes = if (isHindi) selectedSaga.shortNotesHi else selectedSaga.shortNotesEn
                    notes.forEach { n ->
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Top) {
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

        // Swayam Prabha-Style Video Channel Library Section Header + Subject Filter
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Column {
                    Text(
                        text = if (isHindi) "सभी यूनिट वीडियो चैनल (${filteredSagas.size})" else "Browse Video Channels (${filteredSagas.size})",
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Box(
                        modifier = Modifier
                            .padding(top = 3.dp)
                            .width(48.dp)
                            .height(3.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(LuxuryGold)
                    )
                }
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
        }

        // Clean Numbered Channel Video Cards (inspired by Swayam Prabha CH 01..11 layout)
        itemsIndexed(filteredSagas, key = { _, s -> s.id }) { _, saga ->
            val chNo = UnitCinemaCatalog.sagas.indexOfFirst { it.id == saga.id } + 1
            val sAccent = subjectColor(saga.subject)
            val isSelected = selectedSaga.id == saga.id
            Card(
                onClick = {
                    selectedSaga = saga
                    activeChapterIdx = 0
                },
                colors = CardDefaults.cardColors(containerColor = if (isSelected) GoldContainer else CardSlate),
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(if (isSelected) 1.5.dp else 1.dp, if (isSelected) LuxuryGold else SurfaceStroke),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("cinema_channel_${saga.id}")
            ) {
                Column {
                    Row(
                        modifier = Modifier.padding(12.dp).fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Clean 4:3 Video Thumbnail with Channel Number Badge
                        Box(
                            modifier = Modifier
                                .width(116.dp)
                                .height(86.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(VoidObsidian)
                        ) {
                            Image(
                                painter = painterResource(id = domainDrawable(saga.subject)),
                                contentDescription = saga.titleEn,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(VoidObsidian.copy(alpha = 0.28f))
                            )
                            Surface(
                                color = LuxuryGold,
                                shape = CircleShape,
                                modifier = Modifier.align(Alignment.TopStart).padding(6.dp).size(26.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = "%02d".format(chNo),
                                        fontFamily = MonoFontFamily,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = VoidObsidian,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                            }
                            Surface(
                                color = VoidObsidian.copy(alpha = 0.85f),
                                shape = CircleShape,
                                modifier = Modifier.align(Alignment.Center).size(34.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(Icons.Default.PlayArrow, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(20.dp))
                                }
                            }
                        }

                        // Clean Metadata (Swayam Prabha Channel Card Style)
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Surface(color = subjectContainer(saga.subject), shape = RoundedCornerShape(6.dp)) {
                                    Text(
                                        text = if (isHindi) saga.subject.titleHindi else saga.subject.titleHinglish,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = sAccent,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                                Text(
                                    text = if (isHindi) "${saga.chapters.size} दृश्य" else "${saga.chapters.size} Scenes",
                                    fontFamily = MonoFontFamily,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondary
                                )
                            }
                            Text(
                                text = if (isHindi) saga.titleHi else saga.titleEn,
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (isHindi) saga.examWeightageHi else saga.examWeightageEn,
                                style = MaterialTheme.typography.labelSmall,
                                color = VerifiedMint,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    // Subtle Bottom Accent Strip (matching Swayam Prabha cards)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(3.dp)
                            .background(if (isSelected) LuxuryGold else sAccent.copy(alpha = 0.5f))
                    )
                }
            }
        }
        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}
