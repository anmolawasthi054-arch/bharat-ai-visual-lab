package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AccessibilityNew
import androidx.compose.material.icons.filled.Biotech
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.DataSaverOn
import androidx.compose.material.icons.filled.Functions
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.engine.ExamMode
import com.example.engine.NcertCatalog
import com.example.model.AppLanguage
import com.example.model.SimId
import com.example.model.SimulationMeta
import com.example.model.Subject
import com.example.ui.UiState
import com.example.ui.theme.BiologyAmber
import com.example.ui.theme.BiologyAmberContainer
import com.example.ui.theme.CardSlate
import com.example.ui.theme.ChemistryEmerald
import com.example.ui.theme.ChemistryEmeraldContainer
import com.example.ui.theme.ElevatedSlate
import com.example.ui.theme.LiteGreen
import com.example.ui.theme.MathsIndigo
import com.example.ui.theme.MathsIndigoContainer
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.PhysicsCyan
import com.example.ui.theme.PhysicsCyanContainer
import com.example.ui.theme.SurfaceStroke
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VerifiedMint
import com.example.ui.theme.VoidObsidian

@Composable
fun HomeScreen(
    uiState: UiState,
    gamification: com.example.engine.GamificationState,
    dailyChallenge: com.example.engine.DailyChallenge,
    onToggleLanguage: () -> Unit,
    onSelectFilter: (Subject?) -> Unit,
    onSearchChange: (String) -> Unit,
    onSearchSubmit: (String) -> Unit,
    onOpenSim: (SimId) -> Unit,
    onOpenFormulas: () -> Unit,
    onOpenSnap: () -> Unit,
    onLaunchDaily: () -> Unit,
    onShareBadge: () -> Unit,
    onToggleLiteMode: () -> Unit = {},
    isOnline: Boolean = false,
    tickerText: String = "",
    onToggleDivyangMode: () -> Unit = {},
    onSelectExamMode: (ExamMode) -> Unit = {},
    onOpenUnitCinema: () -> Unit = {},
    onOpenBoardBooster: (Int) -> Unit = {},
    onOpenGovtImpact: () -> Unit = {},
    onOpenOwnerAdmin: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val isHindi = uiState.language == AppLanguage.HINDI
    val allCore = NcertCatalog.coreSimulations()
    val sims = allCore.filter {
        uiState.selectedSubjectFilter == null || it.subject == uiState.selectedSubjectFilter
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 720.dp),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Prestigious National Initiative Header + Language & Gramin Data-Saver Toggles
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isHindi) "भारत AI विज़ुअल लैब" else "BHARAT AI VISUAL LAB",
                            style = MaterialTheme.typography.titleLarge,
                            color = com.example.ui.theme.ChampagneGold,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (isHindi) "NCERT आधारित 3D लर्निंग इंजन • PCMB" else "NCERT Grounded 3D Learning Engine • PCMB",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        androidx.compose.material3.IconButton(
                            onClick = onOpenGovtImpact,
                            modifier = Modifier.testTag("open_govt_impact_button")
                        ) {
                            Icon(
                                Icons.Default.AccountBalance,
                                contentDescription = "NEP 2020 & Govt Evaluation Report",
                                tint = VerifiedMint
                            )
                        }
                        androidx.compose.material3.IconButton(
                            onClick = onOpenOwnerAdmin,
                            modifier = Modifier.testTag("open_owner_admin_button")
                        ) {
                            Icon(
                                Icons.Default.Lock,
                                contentDescription = "Owner Admin Studio",
                                tint = com.example.ui.theme.ChampagneGold
                            )
                        }
                        androidx.compose.material3.IconButton(
                            onClick = onOpenFormulas,
                            modifier = Modifier.testTag("open_formulas_button")
                        ) {
                            Icon(
                                Icons.Default.Calculate,
                                contentDescription = "NCERT Constants & Formula Sheet",
                                tint = com.example.ui.theme.LuxuryGold
                            )
                        }
                    }
                }
                // Live Admin Announcement Ticker
                if (tickerText.isNotBlank()) {
                    Surface(
                        color = com.example.ui.theme.GoldContainer,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, com.example.ui.theme.GoldBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "📢 $tickerText",
                            style = MaterialTheme.typography.labelSmall,
                            color = com.example.ui.theme.ChampagneGold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
                // Live Status, Divyang, Gramin Data-Saver & Language Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Honest Real-Time Online / Offline Auto-Switch Pill
                    Surface(
                        color = if (isOnline) ChemistryEmeraldContainer.copy(alpha = 0.92f) else ElevatedSlate,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, if (isOnline) VerifiedMint else com.example.ui.theme.LuxuryGold),
                        modifier = Modifier.testTag("network_status_pill")
                    ) {
                        Text(
                            text = if (isOnline) {
                                if (isHindi) "🟢 ऑनलाइन AI सक्रिय" else "🟢 Online Live AI"
                            } else {
                                if (isHindi) "🟠 ऑफ़लाइन मोड सक्रिय" else "🟠 Offline Mode Active"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isOnline) VerifiedMint else com.example.ui.theme.ChampagneGold,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp)
                        )
                    }
                    // Sugamya Bharat Divyang Accessibility Mode Toggle
                    Surface(
                        onClick = onToggleDivyangMode,
                        shape = RoundedCornerShape(20.dp),
                        color = if (uiState.divyangMode) PhysicsCyanContainer else ElevatedSlate,
                        border = BorderStroke(1.dp, if (uiState.divyangMode) PhysicsCyan else SurfaceStroke),
                        modifier = Modifier.testTag("divyang_mode_toggle")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                Icons.Default.AccessibilityNew,
                                contentDescription = "Toggle Sugamya Bharat Divyang Accessibility Mode",
                                tint = if (uiState.divyangMode) PhysicsCyan else TextSecondary,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = if (isHindi) "दिव्यांग" else "Divyang",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (uiState.divyangMode) PhysicsCyan else TextSecondary
                            )
                        }
                    }
                    // Garib Chatra / Gramin Data-Saver Lite Mode Toggle
                    Surface(
                        onClick = onToggleLiteMode,
                        shape = RoundedCornerShape(20.dp),
                        color = if (uiState.liteMode) LiteGreen.copy(alpha = 0.2f) else ElevatedSlate,
                        border = BorderStroke(1.dp, if (uiState.liteMode) LiteGreen else SurfaceStroke),
                        modifier = Modifier.testTag("lite_mode_toggle")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                Icons.Default.DataSaverOn,
                                contentDescription = "Toggle Gramin Data-Saver Lite Mode",
                                tint = if (uiState.liteMode) LiteGreen else TextSecondary,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = if (uiState.liteMode) {
                                    if (isHindi) "ग्रामीण लाइट: ON" else "Lite Saver: ON"
                                } else {
                                    if (isHindi) "डेटा-सेवर" else "Data-Saver"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = if (uiState.liteMode) LiteGreen else TextSecondary
                            )
                        }
                    }
                    Surface(
                        onClick = onToggleLanguage,
                        shape = RoundedCornerShape(20.dp),
                        color = ElevatedSlate,
                        border = BorderStroke(1.dp, com.example.ui.theme.GoldBorder),
                        modifier = Modifier.testTag("language_toggle_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                Icons.Default.Translate,
                                contentDescription = "Switch language",
                                tint = com.example.ui.theme.ChampagneGold,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = if (isHindi) "हिंदी माध्यम" else "English",
                                style = MaterialTheme.typography.labelMedium,
                                color = com.example.ui.theme.ChampagneGold
                            )
                        }
                    }
                }
                // Exam Mode Switcher: Boards 10&12 | JEE Main&Adv | NEET UG
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ExamMode.entries.forEach { mode ->
                        FilterChip(
                            selected = uiState.examMode == mode,
                            onClick = { onSelectExamMode(mode) },
                            label = { Text(if (isHindi) mode.labelHi else mode.labelEn) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = com.example.ui.theme.GoldContainer,
                                selectedLabelColor = com.example.ui.theme.ChampagneGold
                            ),
                            modifier = Modifier.testTag("exam_mode_${mode.name.lowercase()}")
                        )
                    }
                }
                // Quick-Launch National Feature Hub (Unit Cinema, Name Rxns, Board 95%+, NEP Report)
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        onClick = onOpenUnitCinema,
                        shape = RoundedCornerShape(14.dp),
                        color = CardSlate,
                        border = BorderStroke(1.dp, com.example.ui.theme.GoldBorder),
                        modifier = Modifier.testTag("hub_unit_cinema")
                    ) {
                        Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Default.Movie, null, tint = com.example.ui.theme.LuxuryGold, modifier = Modifier.size(18.dp))
                            Text(if (isHindi) "यूनिट सिनेमा" else "Unit Cinema", style = MaterialTheme.typography.labelLarge, color = com.example.ui.theme.ChampagneGold)
                        }
                    }
                    Surface(
                        onClick = { onOpenBoardBooster(0) },
                        shape = RoundedCornerShape(14.dp),
                        color = CardSlate,
                        border = BorderStroke(1.dp, ChemistryEmerald.copy(alpha = 0.6f)),
                        modifier = Modifier.testTag("hub_name_reactions")
                    ) {
                        Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Default.Science, null, tint = ChemistryEmerald, modifier = Modifier.size(18.dp))
                            Text(if (isHindi) "नाम अभिक्रियाएँ" else "Name Rxns (12)", style = MaterialTheme.typography.labelLarge, color = ChemistryEmerald)
                        }
                    }
                    Surface(
                        onClick = { onOpenBoardBooster(1) },
                        shape = RoundedCornerShape(14.dp),
                        color = CardSlate,
                        border = BorderStroke(1.dp, PhysicsCyan.copy(alpha = 0.6f)),
                        modifier = Modifier.testTag("hub_board_booster")
                    ) {
                        Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Default.MenuBook, null, tint = PhysicsCyan, modifier = Modifier.size(18.dp))
                            Text(if (isHindi) "बोर्ड 95%+" else "Board 95%+", style = MaterialTheme.typography.labelLarge, color = PhysicsCyan)
                        }
                    }
                    Surface(
                        onClick = onOpenGovtImpact,
                        shape = RoundedCornerShape(14.dp),
                        color = CardSlate,
                        border = BorderStroke(1.dp, VerifiedMint.copy(alpha = 0.6f)),
                        modifier = Modifier.testTag("hub_nep_report")
                    ) {
                        Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Default.AccountBalance, null, tint = VerifiedMint, modifier = Modifier.size(18.dp))
                            Text(if (isHindi) "NEP रिपोर्ट" else "NEP Report", style = MaterialTheme.typography.labelLarge, color = VerifiedMint)
                        }
                    }
                }
            }
        }

        // Hero Cinematic Banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(168.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(CardSlate)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_lab_hero_1797791980391),
                    contentDescription = "3D Scientific simulation banner",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    VoidObsidian.copy(alpha = 0.92f),
                                    VoidObsidian.copy(alpha = 0.60f),
                                    Color.Transparent
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Surface(
                        color = ChemistryEmeraldContainer.copy(alpha = 0.92f),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, VerifiedMint.copy(alpha = 0.6f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                Icons.Default.Verified,
                                contentDescription = null,
                                tint = VerifiedMint,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = if (isHindi) "NCERT सत्यापित • 100% सटीक गणित" else "NCERT Locked • Zero-Error Math",
                                style = MaterialTheme.typography.labelSmall,
                                color = VerifiedMint,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = if (isHindi) "कांसेप्ट को 3D मूवी\nकी तरह समझो!" else "See NCERT Concepts\nas 3D Movies",
                            style = MaterialTheme.typography.headlineMedium,
                            color = TextPrimary,
                            maxLines = 2
                        )
                        Text(
                            text = if (isHindi) "360° घुमाएँ • स्लाइडर बदलें • हिंदी आवाज़ में सुनें" else "Drag 360° • Live Sliders • Hinglish Voice",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }
                }
            }
        }

        // Flagship Snap-to-3D Camera CTA + Rank/Streak & Daily Challenge
        item {
            Card(
                onClick = onOpenSnap,
                colors = CardDefaults.cardColors(containerColor = com.example.ui.theme.GoldContainer),
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.2.dp, com.example.ui.theme.LuxuryGold),
                modifier = Modifier.fillMaxWidth().testTag("home_snap_to_3d_card")
            ) {
                Row(
                    modifier = Modifier.padding(14.dp).fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(com.example.ui.theme.LuxuryGold),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            androidx.compose.material.icons.Icons.Default.CameraAlt,
                            contentDescription = "Scan question",
                            tint = VoidObsidian,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isHindi) "QR-फ्री स्कैन: कोई भी पेज / चित्र → 3D" else "QR-Free Scan: Any Page / Diagram → 3D",
                            style = MaterialTheme.typography.titleMedium,
                            color = com.example.ui.theme.ChampagneGold,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isHindi) "बिना QR कोड • पैराग्राफ/चित्र से तुरंत 3D (+40 XP)" else "No QR needed • Book page, formula or 2D diagram (+40 XP)",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                    }
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        tint = com.example.ui.theme.LuxuryGold
                    )
                }
            }
        }

        // Gamified Streak, Rank & Shareable Achievement Badge Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = CardSlate),
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, com.example.ui.theme.GoldBorder)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "LVL ${gamification.rank.level} • ${if (isHindi) gamification.rank.titleHi else gamification.rank.titleEn}",
                                style = MaterialTheme.typography.titleMedium,
                                color = com.example.ui.theme.ChampagneGold
                            )
                            Text(
                                text = if (isHindi) "${gamification.streakDays} दिन की स्ट्रीक • ${gamification.xp} Visual XP" else "${gamification.streakDays}-Day Streak • ${gamification.xp} Visual XP",
                                fontFamily = MonoFontFamily,
                                style = MaterialTheme.typography.labelSmall,
                                color = VerifiedMint
                            )
                        }
                        Surface(
                            onClick = onShareBadge,
                            shape = RoundedCornerShape(12.dp),
                            color = ElevatedSlate,
                            border = BorderStroke(1.dp, com.example.ui.theme.GoldBorder),
                            modifier = Modifier.testTag("share_badge_button")
                        ) {
                            Text(
                                text = if (isHindi) "बैज शेयर" else "Share",
                                style = MaterialTheme.typography.labelLarge,
                                color = com.example.ui.theme.ChampagneGold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                            )
                        }
                    }
                    // XP progress bar
                    val span = (gamification.rank.nextXp - gamification.rank.minXp).coerceAtLeast(1)
                    val pct = ((gamification.xp - gamification.rank.minXp).toFloat() / span).coerceIn(0.05f, 1f)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(ElevatedSlate)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(pct)
                                .height(7.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(com.example.ui.theme.LuxuryGold)
                        )
                    }
                    // Daily 3D Challenge inline strip
                    Surface(
                        onClick = onLaunchDaily,
                        shape = RoundedCornerShape(12.dp),
                        color = VoidObsidian,
                        border = BorderStroke(1.dp, if (gamification.dailySolvedToday) VerifiedMint.copy(alpha = 0.4f) else SurfaceStroke),
                        modifier = Modifier.fillMaxWidth().testTag("daily_challenge_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isHindi) "दैनिक 3D चुनौती: ${dailyChallenge.titleHi}" else "Daily 3D Puzzle: ${dailyChallenge.titleEn}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (gamification.dailySolvedToday) VerifiedMint else TextPrimary
                                )
                                Text(
                                    text = if (isHindi) dailyChallenge.promptHi else dailyChallenge.promptEn,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondary,
                                    maxLines = 2
                                )
                            }
                            Text(
                                text = if (gamification.dailySolvedToday) "✓ Done" else "+100 XP",
                                fontFamily = MonoFontFamily,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (gamification.dailySolvedToday) VerifiedMint else com.example.ui.theme.ChampagneGold,
                                modifier = Modifier.padding(start = 8.dp)
                            )
                        }
                    }
                }
            }
        }

        // Deterministic Numerical Auto-Parser Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = CardSlate),
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, SurfaceStroke)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.Calculate, contentDescription = null, tint = BiologyAmber, modifier = Modifier.size(18.dp))
                        Text(
                            text = if (isHindi) "न्यूमेरिकल सॉल्वर (तुरंत 3D)" else "Numerical Solver (Instant 3D Launch)",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = uiState.searchText,
                            onValueChange = onSearchChange,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("numerical_search_input"),
                            placeholder = {
                                Text(
                                    if (isHindi) "जैसे: u=30 angle=45 projectile" else "e.g. u=30 angle=45 projectile",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = PhysicsCyan,
                                unfocusedBorderColor = SurfaceStroke,
                                focusedContainerColor = VoidObsidian,
                                unfocusedContainerColor = VoidObsidian,
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary
                            ),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                            keyboardActions = KeyboardActions(onSearch = { onSearchSubmit(uiState.searchText) })
                        )
                        Button(
                            onClick = { onSearchSubmit(uiState.searchText) },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = PhysicsCyan, contentColor = VoidObsidian),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 14.dp),
                            modifier = Modifier.testTag("solve_launch_button")
                        ) {
                            Icon(Icons.Default.Search, contentDescription = "Launch simulation")
                        }
                    }
                    if (!uiState.searchFeedback.isNullOrBlank()) {
                        Text(
                            text = uiState.searchFeedback,
                            style = MaterialTheme.typography.labelSmall,
                            color = BiologyAmber
                        )
                    }
                    // Quick preset chips
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(
                            "u=40 angle=30 projectile",
                            "mass=8 angle=35 mu=0.2",
                            "conic e=0.7",
                            "newman 180",
                            "rolling v0=12",
                            "NH3 vsepr",
                            "PbI2 ppt",
                            "bp=20 gc=60 dna",
                            "hr=90 heart"
                        ).forEach { preset ->
                            Surface(
                                onClick = {
                                    onSearchChange(preset)
                                    onSearchSubmit(preset)
                                },
                                shape = RoundedCornerShape(12.dp),
                                color = ElevatedSlate,
                                border = BorderStroke(1.dp, SurfaceStroke)
                            ) {
                                Text(
                                    text = preset,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = PhysicsCyan,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Subject Filter Chips
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = uiState.selectedSubjectFilter == null,
                    onClick = { onSelectFilter(null) },
                    label = { Text(if (isHindi) "सभी (${allCore.size})" else "All (${allCore.size})") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = ElevatedSlate,
                        selectedLabelColor = TextPrimary
                    )
                )
                Subject.entries.forEach { subj ->
                    val accent = subjectColor(subj)
                    FilterChip(
                        selected = uiState.selectedSubjectFilter == subj,
                        onClick = { onSelectFilter(subj) },
                        label = { Text(if (isHindi) subj.titleHindi else subj.titleHinglish) },
                        leadingIcon = {
                            Icon(
                                imageVector = subjectIcon(subj),
                                contentDescription = null,
                                tint = accent,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = subjectContainer(subj),
                            selectedLabelColor = accent
                        )
                    )
                }
            }
        }

        // Simulation Cards
        items(sims, key = { it.id.name }) { sim ->
            SimulationCatalogCard(
                sim = sim,
                isHindi = isHindi,
                onClick = { onOpenSim(sim.id) }
            )
        }
        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@Composable
private fun SimulationCatalogCard(
    sim: SimulationMeta,
    isHindi: Boolean,
    onClick: () -> Unit
) {
    val accent = subjectColor(sim.subject)
    val container = subjectContainer(sim.subject)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("sim_card_${sim.id.name.lowercase()}"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = CardSlate),
        border = BorderStroke(1.dp, SurfaceStroke)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = container,
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            Icons.Default.Verified,
                            contentDescription = null,
                            tint = VerifiedMint,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = "${sim.ncertClass} • ${sim.ncertPageRef}",
                            style = MaterialTheme.typography.labelSmall,
                            color = accent,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
                Surface(
                    color = ElevatedSlate,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = sim.examTag,
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(container),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = subjectIcon(sim.subject),
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(26.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = if (isHindi) sim.titleHindi else sim.titleHinglish,
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (isHindi) sim.subtitleHindi else sim.subtitleHinglish,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Icon(
                    Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = "Open simulation",
                    tint = accent,
                    modifier = Modifier.size(22.dp)
                )
            }

            Surface(
                color = VoidObsidian,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = sim.primaryFormula,
                    fontFamily = MonoFontFamily,
                    style = MaterialTheme.typography.labelMedium,
                    color = accent.copy(alpha = 0.92f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                )
            }
        }
    }
}

fun subjectColor(subject: Subject): Color = when (subject) {
    Subject.PHYSICS -> PhysicsCyan
    Subject.CHEMISTRY -> ChemistryEmerald
    Subject.MATHEMATICS -> MathsIndigo
    Subject.BIOLOGY -> BiologyAmber
}

fun subjectContainer(subject: Subject): Color = when (subject) {
    Subject.PHYSICS -> PhysicsCyanContainer
    Subject.CHEMISTRY -> ChemistryEmeraldContainer
    Subject.MATHEMATICS -> MathsIndigoContainer
    Subject.BIOLOGY -> BiologyAmberContainer
}

fun subjectIcon(subject: Subject) = when (subject) {
    Subject.PHYSICS -> Icons.Default.Speed
    Subject.CHEMISTRY -> Icons.Default.Science
    Subject.MATHEMATICS -> Icons.Default.Functions
    Subject.BIOLOGY -> Icons.Default.Biotech
}
