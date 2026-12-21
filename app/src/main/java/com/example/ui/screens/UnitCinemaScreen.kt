package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.School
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.engine.UnitCinemaCatalog
import com.example.engine.UnitCinemaSaga
import com.example.model.AppLanguage
import com.example.model.SimId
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
import kotlinx.coroutines.delay

@Composable
fun UnitCinemaScreen(
    language: AppLanguage,
    onBack: () -> Unit,
    onOpenSim: (SimId) -> Unit,
    onSpeak: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }
    val isHindi = language == AppLanguage.HINDI
    var selectedSaga by remember { mutableStateOf(UnitCinemaCatalog.sagas.first()) }
    var activeChapterIdx by remember(selectedSaga.id) { mutableIntStateOf(0) }
    var autoPlay by remember { mutableStateOf(false) }

    LaunchedEffect(autoPlay, selectedSaga.id, activeChapterIdx) {
        if (autoPlay) {
            delay(4500L)
            activeChapterIdx = (activeChapterIdx + 1) % selectedSaga.chapters.size
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 760.dp),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("cinema_back_button")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextPrimary)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isHindi) "यूनिट सिनेमा • भारत गुरुजी" else "Unit Cinema • Bharat Guruji",
                        style = MaterialTheme.typography.headlineMedium,
                        color = ChampagneGold
                    )
                    Text(
                        text = if (isHindi) "जुड़े हुए अध्यायों की कहानी + लाइव सूत्र चीट-शीट" else "Connected Chapter Stories + Live Formula Cheat-Sheet",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                }
            }
        }

        // Saga selector chips
        item {
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                UnitCinemaCatalog.sagas.forEach { saga ->
                    val accent = subjectColor(saga.subject)
                    FilterChip(
                        selected = selectedSaga.id == saga.id,
                        onClick = {
                            selectedSaga = saga
                            autoPlay = false
                        },
                        label = { Text(if (isHindi) saga.titleHi.take(20) else saga.titleEn.take(20)) },
                        leadingIcon = { Icon(Icons.Default.Movie, null, tint = accent, modifier = Modifier.size(16.dp)) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = GoldContainer,
                            selectedLabelColor = ChampagneGold
                        )
                    )
                }
            }
        }

        // Active Bharat Guruji Story Stage + Animated Formula Cheat-Sheet
        item {
            val ch = selectedSaga.chapters[activeChapterIdx]
            Card(
                colors = CardDefaults.cardColors(containerColor = CardSlate),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.2.dp, LuxuryGold)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Box(
                            modifier = Modifier.size(48.dp).clip(CircleShape).background(LuxuryGold),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.School, contentDescription = "Bharat Guruji", tint = VoidObsidian, modifier = Modifier.size(28.dp))
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isHindi) selectedSaga.titleHi else selectedSaga.titleEn,
                                style = MaterialTheme.typography.titleMedium,
                                color = ChampagneGold,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (isHindi) "अध्याय ${activeChapterIdx + 1}/${selectedSaga.chapters.size} • ${ch.stepTitleHi}" else "Chapter ${activeChapterIdx + 1}/${selectedSaga.chapters.size} • ${ch.stepTitleEn}",
                                style = MaterialTheme.typography.labelMedium,
                                color = PhysicsCyan
                            )
                        }
                        IconButton(
                            onClick = { onSpeak(if (isHindi) ch.gurujiLineHi else ch.gurujiLineEn) },
                            modifier = Modifier.testTag("cinema_guruji_voice")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "Hear Bharat Guruji", tint = LuxuryGold)
                        }
                    }

                    LinearProgressIndicator(
                        progress = { (activeChapterIdx + 1f) / selectedSaga.chapters.size },
                        color = LuxuryGold,
                        trackColor = ElevatedSlate,
                        modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(4.dp))
                    )

                    Surface(color = VoidObsidian, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = if (isHindi) "भारत गुरुजी:" else "Bharat Guruji:",
                                style = MaterialTheme.typography.labelSmall,
                                color = ChampagneGold,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (isHindi) ch.gurujiLineHi else ch.gurujiLineEn,
                                style = MaterialTheme.typography.bodyLarge,
                                color = TextPrimary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = if (isHindi) "लाइव सूत्र चीट-शीट (अभी तक)" else "Animated Formula Cheat-Sheet (Unlocked)",
                                style = MaterialTheme.typography.labelSmall,
                                color = VerifiedMint
                            )
                            selectedSaga.chapters.take(activeChapterIdx + 1).forEach { unlocked ->
                                Text(
                                    text = "• ${unlocked.formula}",
                                    fontFamily = MonoFontFamily,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = VerifiedMint
                                )
                            }
                        }
                    }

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
                            Text(if (autoPlay) (if (isHindi) "रोकें" else "Pause Saga") else (if (isHindi) "ऑटो-प्ले फिल्म" else "Auto-Play Saga"))
                        }
                        Button(
                            onClick = { onOpenSim(ch.simId) },
                            colors = ButtonDefaults.buttonColors(containerColor = LuxuryGold, contentColor = VoidObsidian),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f).testTag("cinema_open_3d_button")
                        ) {
                            Icon(Icons.Default.PlayArrow, null, Modifier.size(18.dp))
                            Spacer(Modifier.size(4.dp))
                            Text(if (isHindi) "3D खोलें" else "Open 3D", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Exact NCERT notes directly below player
        item {
            Surface(
                color = ChemistryEmeraldContainer,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, VerifiedMint.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = if (isHindi) "सिंक्रनाइज़्ड NCERT नोट्स" else "Synchronized NCERT Notes",
                        style = MaterialTheme.typography.labelLarge,
                        color = VerifiedMint,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (isHindi) selectedSaga.ncertNotesHi else selectedSaga.ncertNotesEn,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextPrimary
                    )
                }
            }
        }

        // Chapter Cards list
        items(selectedSaga.chapters) { ch ->
            val idx = selectedSaga.chapters.indexOf(ch)
            val isCurrent = idx == activeChapterIdx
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
                            text = if (isHindi) ch.stepTitleHi else ch.stepTitleEn,
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                        Text(
                            text = ch.formula,
                            fontFamily = MonoFontFamily,
                            style = MaterialTheme.typography.labelMedium,
                            color = VerifiedMint
                        )
                    }
                    Surface(
                        onClick = { onOpenSim(ch.simId) },
                        color = ElevatedSlate,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, GoldBorder)
                    ) {
                        Text(
                            text = if (isHindi) "लॉन्च →" else "Launch →",
                            style = MaterialTheme.typography.labelMedium,
                            color = ChampagneGold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                        )
                    }
                }
            }
        }
        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}
