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
import androidx.compose.material.icons.filled.Bookmarks
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.VaultEntity
import com.example.data.local.VaultRepository
import com.example.engine.GamificationState
import com.example.engine.MasteryCertificate
import com.example.engine.NcertCatalog
import com.example.ui.components.GoldenScratchRewardCard
import com.example.model.AppLanguage
import com.example.model.SimId
import com.example.ui.theme.BiologyAmber
import com.example.ui.theme.CardSlate
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ChemistryEmeraldContainer
import com.example.ui.theme.DangerRed
import com.example.ui.theme.ElevatedSlate
import com.example.ui.theme.GoldBorder
import com.example.ui.theme.LuxuryGold
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.PhysicsCyan
import com.example.ui.theme.SurfaceStroke
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VerifiedMint
import com.example.ui.theme.VoidObsidian

@Composable
fun VaultScreen(
    snapshots: List<VaultEntity>,
    certificates: List<MasteryCertificate> = emptyList(),
    language: AppLanguage,
    onReplay: (VaultEntity) -> Unit,
    onDelete: (Int) -> Unit,
    onShareCertificate: (MasteryCertificate) -> Unit = {},
    onDeleteCertificate: (String) -> Unit = {},
    gamification: GamificationState = GamificationState(),
    dailyTip: String = "",
    onClaimScratchReward: () -> Unit = {},
    onShareQrPoster: () -> Unit = {},
    onExploreLab: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isHindi = language == AppLanguage.HINDI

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
                    text = if (isHindi) "मेरा रिवीजन वॉल्ट व प्रमाण-पत्र" else "Revision Vault & Certificates",
                    style = MaterialTheme.typography.headlineMedium,
                    color = ChampagneGold
                )
                Text(
                    text = if (isHindi) "ऑफ़लाइन 3D रीप्ले (${snapshots.size}) • मास्टरी प्रमाण-पत्र (${certificates.size})" else "Offline 3D replays (${snapshots.size}) • Practical certificates (${certificates.size})",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            }
        }

        // Golden Milestone Scratch Reward Card & Real ZXing QR Study Poster
        item {
            GoldenScratchRewardCard(
                gamification = gamification,
                dailyTip = dailyTip.ifBlank {
                    if (isHindi) "नियमित विज़ुअल अभ्यास और 3D वाइवा से फॉर्मूला रटना बंद करें!"
                    else "Practice 3D visuals daily & take a Viva to master concepts without rote!"
                },
                isHindi = isHindi,
                onClaimReward = onClaimScratchReward,
                onShareQrPoster = onShareQrPoster
            )
        }

        // Offline Verified 3D Practical Mastery Certificates
        if (certificates.isNotEmpty()) {
            item {
                Text(
                    text = if (isHindi) "सत्यापित 3D प्रैक्टिकल प्रमाण-पत्र" else "Verified 3D Practical Certificates",
                    style = MaterialTheme.typography.titleMedium,
                    color = LuxuryGold
                )
            }
            items(certificates, key = { it.id }) { cert ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = CardSlate),
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, GoldBorder)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Default.Verified, null, tint = LuxuryGold, modifier = Modifier.size(24.dp))
                                Column {
                                    Text(if (isHindi) cert.titleHi else cert.titleEn, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                    Text("${cert.id} • ${cert.dateLabel} • ${cert.source}", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                                }
                            }
                            IconButton(onClick = { onDeleteCertificate(cert.id) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete certificate", tint = DangerRed)
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(color = ChemistryEmeraldContainer, shape = RoundedCornerShape(10.dp)) {
                                Text(
                                    text = "Score: ${cert.score}/${cert.total}",
                                    fontFamily = MonoFontFamily,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = VerifiedMint,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                            Button(
                                onClick = { onShareCertificate(cert) },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = LuxuryGold, contentColor = VoidObsidian)
                            ) {
                                Icon(Icons.Default.Share, null, Modifier.size(16.dp))
                                Spacer(Modifier.size(6.dp))
                                Text(if (isHindi) "शेयर PNG" else "Share PNG", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        if (snapshots.isEmpty() && certificates.isEmpty()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = CardSlate),
                    shape = RoundedCornerShape(22.dp),
                    border = BorderStroke(1.dp, SurfaceStroke),
                    modifier = Modifier.fillMaxWidth().padding(top = 18.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(28.dp).fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            Icons.Default.Bookmarks,
                            contentDescription = null,
                            tint = BiologyAmber,
                            modifier = Modifier.size(48.dp)
                        )
                        Text(
                            text = if (isHindi) "अभी कुछ सहेजा नहीं गया" else "Your Vault is Empty",
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary
                        )
                        Text(
                            text = if (isHindi) "किसी भी 3D सिमुलेशन को बुकमार्क करें या वाइवा देकर प्रमाण-पत्र अर्जित करें।" else "Bookmark any 3D simulation or complete a 3D Viva to save offline certificates here.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                        Button(
                            onClick = onExploreLab,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = PhysicsCyan, contentColor = VoidObsidian),
                            modifier = Modifier.testTag("vault_explore_button")
                        ) {
                            Text(if (isHindi) "3D लैब खोलें" else "Explore 3D Lab")
                        }
                    }
                }
            }
        } else if (snapshots.isNotEmpty()) {
            item {
                Text(
                    text = if (isHindi) "सहेजे गए 3D स्नैपशॉट" else "Saved 3D Snapshots",
                    style = MaterialTheme.typography.titleMedium,
                    color = PhysicsCyan
                )
            }
            items(snapshots, key = { it.id }) { item ->
                val simId = runCatching { SimId.valueOf(item.simId) }.getOrNull()
                val accent = simId?.let { subjectColor(NcertCatalog.byId(it).subject) } ?: PhysicsCyan
                val params = VaultRepository.decodeParams(item.paramsEncoded)
                Card(
                    colors = CardDefaults.cardColors(containerColor = CardSlate),
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, SurfaceStroke)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(item.customTitle, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                Text(
                                    item.headlineResult,
                                    fontFamily = MonoFontFamily,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = accent
                                )
                            }
                            IconButton(
                                onClick = { onDelete(item.id) },
                                modifier = Modifier.testTag("delete_vault_${item.id}")
                            ) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete snapshot", tint = DangerRed)
                            }
                        }

                        if (params.isNotEmpty()) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                params.entries.take(4).forEach { (k, v) ->
                                    Surface(color = ElevatedSlate, shape = RoundedCornerShape(8.dp)) {
                                        Text(
                                            text = "$k=${if (v % 1f == 0f) v.toInt() else String.format("%.1f", v)}",
                                            fontFamily = MonoFontFamily,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = TextSecondary,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                        }

                        Button(
                            onClick = { onReplay(item) },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = VoidObsidian),
                            modifier = Modifier.fillMaxWidth().testTag("replay_vault_${item.id}")
                        ) {
                            Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                            Text(
                                text = if (isHindi) "ऑफ़लाइन 3D रीप्ले करें" else "Replay Saved 3D Setup",
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}
