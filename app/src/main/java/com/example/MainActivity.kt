package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.automirrored.outlined.TrendingUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmarks
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.ViewInAr
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Bookmarks
import androidx.compose.material.icons.outlined.Science
import androidx.compose.material.icons.outlined.ViewInAr
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.engine.configureAppCheck
import com.example.model.AppLanguage
import com.example.ui.AppRoute
import com.example.ui.MainViewModel
import com.example.ui.screens.BoardBoosterScreen
import com.example.ui.screens.FormulaSheetScreen
import com.example.ui.screens.GovtImpactScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MasterBooksScreen
import com.example.ui.screens.OwnerAdminScreen
import com.example.ui.screens.PyqVaultScreen
import com.example.ui.screens.SimulationScreen
import com.example.ui.screens.SnapTo3DScreen
import com.example.ui.screens.SplashIntroScreen
import com.example.ui.screens.UnitCinemaScreen
import com.example.ui.screens.VaultScreen
import com.example.ui.screens.VirtualLabScreen
import com.example.ui.screens.VivaScreen
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.LuxuryGold
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.Vigyan3DTheme
import com.example.ui.theme.VoidObsidian

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Configure Firebase App Check with launch intent before any UI or Firebase calls.
        configureAppCheck(this, intent)

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        setContent {
            val vm: MainViewModel = viewModel()
            val uiState by vm.uiState.collectAsStateWithLifecycle()
            val snapState by vm.snapState.collectAsStateWithLifecycle()
            val vivaState by vm.vivaState.collectAsStateWithLifecycle()
            val certificates by vm.certificates.collectAsStateWithLifecycle()
            val earnedCertificate by vm.earnedCertificate.collectAsStateWithLifecycle()
            val gamification by vm.gamification.collectAsStateWithLifecycle()
            val isSpeaking by vm.isSpeaking.collectAsStateWithLifecycle()
            val isOnline by vm.isOnline.collectAsStateWithLifecycle()
            val adminSnapshot by vm.adminSnapshot.collectAsStateWithLifecycle()
            val vaultItems by vm.vaultSnapshots.collectAsStateWithLifecycle()
            val snackbarHostState = remember { SnackbarHostState() }
            val context = LocalContext.current
            val isHindi = uiState.language == AppLanguage.HINDI

            LaunchedEffect(uiState.toastMessage) {
                val msg = uiState.toastMessage
                if (!msg.isNullOrBlank()) {
                    snackbarHostState.showSnackbar(msg)
                    vm.clearToast()
                }
            }

            val showBottomChrome = uiState.route != AppRoute.SIMULATION &&
                uiState.route != AppRoute.SNAP_SCANNER &&
                uiState.route != AppRoute.VIVA &&
                uiState.route != AppRoute.UNIT_CINEMA &&
                uiState.route != AppRoute.BOARD_BOOSTER &&
                uiState.route != AppRoute.GOVT_IMPACT &&
                uiState.route != AppRoute.OWNER_ADMIN

            Vigyan3DTheme(isHindi = isHindi) {
                if (uiState.showSplash) {
                    SplashIntroScreen(
                        isLiteMode = uiState.liteMode,
                        onFinished = vm::dismissSplash
                    )
                } else {
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    containerColor = VoidObsidian,
                    contentWindowInsets = WindowInsets.safeDrawing,
                    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                    floatingActionButton = {
                        if (showBottomChrome) {
                            FloatingActionButton(
                                onClick = { vm.openSnapScanner() },
                                containerColor = LuxuryGold,
                                contentColor = VoidObsidian,
                                modifier = Modifier.testTag("fab_snap_to_3d")
                            ) {
                                Icon(Icons.Default.CameraAlt, contentDescription = "Snap-to-3D Question Scanner")
                            }
                        }
                    },
                    bottomBar = {
                        if (showBottomChrome) {
                            NavigationBar(
                                containerColor = DeepNavy,
                                contentColor = TextPrimary
                            ) {
                                val navColors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = ChampagneGold,
                                    selectedTextColor = LuxuryGold,
                                    indicatorColor = GoldContainer,
                                    unselectedIconColor = TextSecondary,
                                    unselectedTextColor = TextSecondary
                                )
                                NavigationBarItem(
                                    selected = uiState.route == AppRoute.HOME,
                                    onClick = { vm.selectTab(AppRoute.HOME) },
                                    icon = { Icon(if (uiState.route == AppRoute.HOME) Icons.Filled.ViewInAr else Icons.Outlined.ViewInAr, "3D Lab") },
                                    label = { Text(if (isHindi) "लैब" else "3D Lab") },
                                    colors = navColors,
                                    modifier = Modifier.testTag("nav_home")
                                )
                                NavigationBarItem(
                                    selected = uiState.route == AppRoute.BOOKS,
                                    onClick = { vm.selectTab(AppRoute.BOOKS) },
                                    icon = { Icon(if (uiState.route == AppRoute.BOOKS) Icons.Filled.AutoAwesome else Icons.Outlined.AutoAwesome, "Books") },
                                    label = { Text(if (isHindi) "बुक्स" else "Books") },
                                    colors = navColors,
                                    modifier = Modifier.testTag("nav_books")
                                )
                                NavigationBarItem(
                                    selected = uiState.route == AppRoute.PYQS,
                                    onClick = { vm.selectTab(AppRoute.PYQS) },
                                    icon = { Icon(if (uiState.route == AppRoute.PYQS) Icons.AutoMirrored.Filled.TrendingUp else Icons.AutoMirrored.Outlined.TrendingUp, "PYQs") },
                                    label = { Text(if (isHindi) "PYQ" else "PYQs") },
                                    colors = navColors,
                                    modifier = Modifier.testTag("nav_pyqs")
                                )
                                NavigationBarItem(
                                    selected = uiState.route == AppRoute.VIRTUAL_LAB,
                                    onClick = { vm.selectTab(AppRoute.VIRTUAL_LAB) },
                                    icon = { Icon(if (uiState.route == AppRoute.VIRTUAL_LAB) Icons.Filled.Science else Icons.Outlined.Science, "Virtual Lab") },
                                    label = { Text(if (isHindi) "प्रयोग" else "V-Lab") },
                                    colors = navColors,
                                    modifier = Modifier.testTag("nav_vlab")
                                )
                                NavigationBarItem(
                                    selected = uiState.route == AppRoute.VAULT,
                                    onClick = { vm.selectTab(AppRoute.VAULT) },
                                    icon = { Icon(if (uiState.route == AppRoute.VAULT) Icons.Filled.Bookmarks else Icons.Outlined.Bookmarks, "Vault") },
                                    label = { Text(if (isHindi) "वॉल्ट" else "Vault") },
                                    colors = navColors,
                                    modifier = Modifier.testTag("nav_vault")
                                )
                            }
                        }
                    }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        when (uiState.route) {
                            AppRoute.HOME -> HomeScreen(
                                uiState = uiState,
                                gamification = gamification,
                                dailyChallenge = vm.dailyChallenge,
                                onToggleLanguage = vm::toggleLanguage,
                                onSelectFilter = vm::setSubjectFilter,
                                onSearchChange = vm::updateSearchText,
                                onSearchSubmit = vm::submitNumericalQuery,
                                onOpenSim = { vm.openSimulation(it) },
                                onOpenFormulas = { vm.selectTab(AppRoute.FORMULAS) },
                                onOpenSnap = vm::openSnapScanner,
                                onLaunchDaily = vm::launchDailyChallenge,
                                onShareBadge = { vm.shareAchievementBadge(context) },
                                onToggleLiteMode = vm::toggleLiteMode,
                                isOnline = isOnline,
                                tickerText = adminSnapshot.tickerText,
                                onToggleDivyangMode = vm::toggleDivyangMode,
                                onSelectExamMode = vm::setExamMode,
                                onOpenUnitCinema = vm::openUnitCinema,
                                onOpenBoardBooster = vm::openBoardBooster,
                                onOpenGovtImpact = vm::openGovtImpact,
                                onShareQrPoster = { vm.shareQrStudyPoster(context) }
                            )
                            AppRoute.BOOKS -> MasterBooksScreen(
                                language = uiState.language,
                                onOpenSim = { vm.openSimulation(it) }
                            )
                            AppRoute.PYQS -> PyqVaultScreen(
                                language = uiState.language,
                                onPlayPyq = { simId, params -> vm.openSimulation(simId, params, xpBonus = 30) }
                            )
                            AppRoute.VIRTUAL_LAB -> VirtualLabScreen(
                                language = uiState.language,
                                gravity = uiState.gravity,
                                onTakeExperimentViva = vm::startVivaForExperiment
                            )
                            AppRoute.VAULT -> VaultScreen(
                                snapshots = vaultItems,
                                certificates = certificates,
                                language = uiState.language,
                                onReplay = vm::replayFromVault,
                                onDelete = vm::deleteFromVault,
                                onShareCertificate = { vm.shareCertificate(context, it) },
                                onDeleteCertificate = vm::deleteCertificate,
                                gamification = gamification,
                                dailyTip = vm.currentDailyTip(),
                                onClaimScratchReward = vm::claimDailyScratchReward,
                                onShareQrPoster = { vm.shareQrStudyPoster(context) },
                                onExploreLab = { vm.selectTab(AppRoute.HOME) }
                            )
                            AppRoute.FORMULAS -> FormulaSheetScreen(
                                uiState = uiState,
                                onToggleGravity = vm::toggleGravity,
                                onToggleLanguage = vm::toggleLanguage,
                                onOpenSim = { vm.openSimulation(it) },
                                onBack = { vm.selectTab(AppRoute.HOME) }
                            )
                            AppRoute.SNAP_SCANNER -> SnapTo3DScreen(
                                language = uiState.language,
                                scanState = snapState,
                                onBack = { vm.selectTab(uiState.lastTab) },
                                onScanWithAi = vm::scanQuestionWithAi,
                                onMatchOffline = vm::matchQuestionOffline,
                                onLaunchSimulation = { simId, params -> vm.openSimulation(simId, params, xpBonus = 40) },
                                onSpeak = vm::speakNarration,
                                onSaveOffline = vm::saveSnapshotForSim
                            )
                            AppRoute.VIVA -> VivaScreen(
                                language = uiState.language,
                                vivaState = vivaState,
                                params = uiState.params,
                                gravity = uiState.gravity,
                                earnedCertificate = earnedCertificate,
                                onBack = vm::navigateBackFromViva,
                                onRetryOffline = vm::loadOfflineViva,
                                onSpeak = vm::speakNarration,
                                onCompleteViva = vm::completeViva,
                                onShareCertificate = { vm.shareCertificate(context, it) }
                            )
                            AppRoute.SIMULATION -> SimulationScreen(
                                uiState = uiState,
                                isSpeaking = isSpeaking,
                                onBack = vm::navigateBackFromSim,
                                onToggleLanguage = vm::toggleLanguage,
                                onSetViewMode = vm::setViewMode,
                                onUpdateParam = vm::updateParam,
                                onSaveVault = vm::saveCurrentToVault,
                                onSpeak = vm::speakNarration,
                                onStopSpeak = vm::stopNarration,
                                onTakeViva = { vm.startVivaForSim(uiState.activeSimId) },
                                onToggleProjectorMode = vm::toggleProjectorMode
                            )
                            AppRoute.UNIT_CINEMA -> UnitCinemaScreen(
                                language = uiState.language,
                                onBack = { vm.selectTab(AppRoute.HOME) },
                                onOpenSim = { vm.openSimulation(it) },
                                onSpeak = vm::speakNarration,
                                onSaveRevisionCard = vm::saveUnitRevisionCard
                            )
                            AppRoute.BOARD_BOOSTER -> BoardBoosterScreen(
                                language = uiState.language,
                                customItems = adminSnapshot.customItems,
                                initialTab = uiState.boosterInitialTab,
                                onBack = { vm.selectTab(AppRoute.HOME) },
                                onOpenSim = { vm.openSimulation(it) }
                            )
                            AppRoute.GOVT_IMPACT -> GovtImpactScreen(
                                language = uiState.language,
                                isOnline = isOnline,
                                adminSnapshot = adminSnapshot,
                                onBack = { vm.selectTab(AppRoute.HOME) },
                                onSubmitFeedback = vm::submitFeedback,
                                onOpenOwnerAdmin = vm::openOwnerAdmin,
                                divyangMode = uiState.divyangMode,
                                liteMode = uiState.liteMode,
                                vaultCount = vaultItems.size,
                                onToggleDivyangMode = vm::toggleDivyangMode,
                                onToggleLiteMode = vm::toggleLiteMode,
                                onClearOfflineCache = vm::clearDemoData
                            )
                            AppRoute.OWNER_ADMIN -> OwnerAdminScreen(
                                language = uiState.language,
                                snapshot = adminSnapshot,
                                onBack = { vm.selectTab(AppRoute.HOME) },
                                onVerifyPin = vm::verifyAdminPin,
                                onUpdatePin = vm::updateAdminPin,
                                onSaveTicker = vm::saveTicker,
                                onToggleModule = vm::toggleModule,
                                onAddCustomItem = vm::addCustomContent,
                                onSetUpgradeDecision = vm::setUpgradeDecision,
                                onSetAuditDecision = vm::setAuditDecision,
                                onExportJson = vm::exportBackupJson,
                                onExportCsv = vm::exportCsvReport,
                                onSaveSheetsUrl = vm::saveSheetsWebhookUrl,
                                onSaveShareUrl = vm::saveSharePortalUrl,
                                onSyncSheetsNow = vm::syncToSheetsWebhook,
                                onToggleQaItem = vm::toggleQaItem,
                                onSaveBugNotes = vm::saveDeviceBugNotes,
                                onClearDemoData = vm::clearDemoData
                            )
                        }
                    }
                }
                }
            }
        }
    }
}
