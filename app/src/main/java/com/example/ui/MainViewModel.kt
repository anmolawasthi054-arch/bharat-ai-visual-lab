package com.example.ui

import android.app.Application
import android.content.Context
import android.graphics.Bitmap
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.local.VaultEntity
import com.example.data.local.VaultRepository
import com.example.engine.AchievementCardExporter
import com.example.engine.AdminSnapshot
import com.example.engine.AdminStore
import com.example.engine.AuditDecision
import com.example.engine.CertificateManager
import com.example.engine.DailyChallenge
import com.example.engine.ExamMode
import com.example.engine.GamificationManager
import com.example.engine.GamificationState
import com.example.engine.MasteryCertificate
import com.example.engine.NcertCatalog
import com.example.engine.NetworkMonitor
import com.example.engine.OLabsExperiment
import com.example.engine.UpgradeDecision
import com.example.engine.SciMathEngine
import com.example.engine.SnapTo3DAiService
import com.example.engine.StudyPosterExporter
import com.example.engine.UnitCinemaSaga
import com.example.engine.VivaAiService
import com.example.engine.VivaSessionData
import com.example.engine.VoiceDirector
import com.example.model.AppLanguage
import com.example.model.ComputedResult
import com.example.model.SimId
import com.example.model.Subject
import com.example.model.ViewMode
import com.example.ui.screens.SnapScanUiState
import com.example.ui.screens.VivaUiState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private const val TAG = "MainViewModel"

enum class AppRoute {
    HOME,
    BOOKS,
    PYQS,
    VIRTUAL_LAB,
    VAULT,
    FORMULAS,
    SNAP_SCANNER,
    VIVA,
    SIMULATION,
    UNIT_CINEMA,
    BOARD_BOOSTER,
    GOVT_IMPACT,
    OWNER_ADMIN
}

data class UiState(
    val showSplash: Boolean = true,
    val liteMode: Boolean = false,
    val divyangMode: Boolean = false,
    val projectorMode: Boolean = false,
    val examMode: ExamMode = ExamMode.JEE_MAIN_ADV,
    val boosterInitialTab: Int = 0,
    val route: AppRoute = AppRoute.HOME,
    val lastTab: AppRoute = AppRoute.HOME,
    val language: AppLanguage = AppLanguage.HINGLISH,
    val gravity: Double = 9.8,
    val selectedSubjectFilter: Subject? = null,
    val activeSimId: SimId = SimId.PROJECTILE,
    val params: Map<String, Float> = NcertCatalog.defaultParams(SimId.PROJECTILE),
    val viewMode: ViewMode = ViewMode.VIEW_3D,
    val toastMessage: String? = null,
    val searchText: String = "",
    val searchFeedback: String? = null
)

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val prefs = application.getSharedPreferences("vigyan_prefs", Context.MODE_PRIVATE)
    private val repository = VaultRepository(AppDatabase.getInstance(application).vaultDao())
    private val voiceDirector = VoiceDirector(application)
    private val snapService = SnapTo3DAiService()
    private val vivaService = VivaAiService()
    private val certManager = CertificateManager(application)
    private val gamificationMgr = GamificationManager(application)
    private val networkMonitor = NetworkMonitor(application)
    private val adminStore = AdminStore(application)

    private val initialLang = if (prefs.getString("lang", "english") == "hindi") {
        AppLanguage.HINDI
    } else AppLanguage.HINGLISH
    private val initialGravity = if (prefs.getBoolean("use_g10", false)) 10.0 else 9.8
    private val initialLite = prefs.getBoolean("lite_mode", false)
    private val initialDivyang = prefs.getBoolean("divyang_mode", false)

    private val _uiState = MutableStateFlow(
        UiState(
            language = initialLang,
            gravity = initialGravity,
            liteMode = initialLite,
            divyangMode = initialDivyang
        )
    )
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    val isOnline: StateFlow<Boolean> = networkMonitor.isOnline
    private val _adminSnapshot = MutableStateFlow(adminStore.loadSnapshot())
    val adminSnapshot: StateFlow<AdminSnapshot> = _adminSnapshot.asStateFlow()

    private val _snapState = MutableStateFlow<SnapScanUiState>(SnapScanUiState.Idle)
    val snapState: StateFlow<SnapScanUiState> = _snapState.asStateFlow()

    private val _vivaState = MutableStateFlow<VivaUiState>(VivaUiState.Idle)
    val vivaState: StateFlow<VivaUiState> = _vivaState.asStateFlow()

    private val _certificates = MutableStateFlow(certManager.loadAll())
    val certificates: StateFlow<List<MasteryCertificate>> = _certificates.asStateFlow()

    private val _earnedCertificate = MutableStateFlow<MasteryCertificate?>(null)
    val earnedCertificate: StateFlow<MasteryCertificate?> = _earnedCertificate.asStateFlow()

    private var vivaReturnRoute: AppRoute = AppRoute.HOME

    private val _gamification = MutableStateFlow(gamificationMgr.loadState())
    val gamification: StateFlow<GamificationState> = _gamification.asStateFlow()

    val dailyChallenge: DailyChallenge = gamificationMgr.currentDailyChallenge()

    val isSpeaking: StateFlow<Boolean> = voiceDirector.isSpeaking

    val vaultSnapshots: StateFlow<List<VaultEntity>> = repository.allSnapshots
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun selectTab(tab: AppRoute) {
        voiceDirector.stop()
        _uiState.value = _uiState.value.copy(route = tab, lastTab = tab)
    }

    fun openSnapScanner() {
        voiceDirector.stop()
        _snapState.value = SnapScanUiState.Idle
        _uiState.value = _uiState.value.copy(route = AppRoute.SNAP_SCANNER)
    }

    fun dismissSplash() {
        _uiState.value = _uiState.value.copy(showSplash = false)
    }

    fun toggleLiteMode() {
        val next = !_uiState.value.liteMode
        prefs.edit().putBoolean("lite_mode", next).apply()
        val isHindi = _uiState.value.language == AppLanguage.HINDI
        _uiState.value = _uiState.value.copy(liteMode = next)
        showToast(
            if (next) {
                if (isHindi) "ग्रामीण डेटा-सेवर चालू (<50 KB/दृश्य • 60fps)" else "Data-Saver Lite ON (<50 KB/scene • 60fps)"
            } else {
                if (isHindi) "फुल लग्ज़री 3D मोड चालू" else "Full Luxury 3D Mode ON"
            }
        )
    }

    fun toggleDivyangMode() {
        val next = !_uiState.value.divyangMode
        prefs.edit().putBoolean("divyang_mode", next).apply()
        val isHindi = _uiState.value.language == AppLanguage.HINDI
        _uiState.value = _uiState.value.copy(divyangMode = next)
        showToast(
            if (next) {
                if (isHindi) "सुगम्य भारत दिव्यांग मोड चालू" else "Sugamya Bharat Accessibility Mode ON"
            } else {
                if (isHindi) "सामान्य मोड चालू" else "Standard Mode ON"
            }
        )
    }

    fun toggleProjectorMode() {
        _uiState.value = _uiState.value.copy(projectorMode = !_uiState.value.projectorMode)
    }

    fun setExamMode(mode: ExamMode) {
        _uiState.value = _uiState.value.copy(examMode = mode)
    }

    fun openUnitCinema() {
        voiceDirector.stop()
        _uiState.value = _uiState.value.copy(route = AppRoute.UNIT_CINEMA)
    }

    fun openBoardBooster(initialTab: Int = 0) {
        voiceDirector.stop()
        _uiState.value = _uiState.value.copy(route = AppRoute.BOARD_BOOSTER, boosterInitialTab = initialTab)
    }

    fun openGovtImpact() {
        voiceDirector.stop()
        _uiState.value = _uiState.value.copy(route = AppRoute.GOVT_IMPACT)
    }

    fun openOwnerAdmin() {
        voiceDirector.stop()
        _uiState.value = _uiState.value.copy(route = AppRoute.OWNER_ADMIN)
    }

    fun verifyAdminPin(pin: String): Boolean = adminStore.verifyPin(pin)

    fun updateAdminPin(newPin: String): Boolean {
        val ok = adminStore.updatePin(newPin)
        showToast(if (ok) "Owner PIN updated (SHA-256 hashed)" else "PIN must be at least 4 characters")
        return ok
    }

    fun saveTicker(text: String) {
        adminStore.saveTicker(text)
        _adminSnapshot.value = adminStore.loadSnapshot()
        showToast("Announcement ticker updated!")
    }

    fun toggleModule(id: String, enabled: Boolean) {
        adminStore.toggleModule(id, enabled)
        _adminSnapshot.value = adminStore.loadSnapshot()
    }

    fun addCustomContent(subject: String, title: String, formula: String, explanation: String) {
        adminStore.addCustomItem(subject, title, formula, explanation)
        _adminSnapshot.value = adminStore.loadSnapshot()
        showToast("Added to Board Booster & Name Reactions!")
    }

    fun submitFeedback(rating: Int, comment: String) {
        adminStore.addFeedback(rating, comment)
        _adminSnapshot.value = adminStore.loadSnapshot()
        val isHindi = _uiState.value.language == AppLanguage.HINDI
        showToast(if (isHindi) "धन्यवाद! समीक्षा सहेजी गई।" else "Thank you! Rating saved offline.")
    }

    fun setUpgradeDecision(category: String, decision: UpgradeDecision) {
        adminStore.setUpgradeDecision(category, decision)
        _adminSnapshot.value = adminStore.loadSnapshot()
    }

    fun setAuditDecision(feature: String, decision: AuditDecision) {
        adminStore.setAuditDecision(feature, decision)
        _adminSnapshot.value = adminStore.loadSnapshot()
    }

    fun exportBackupJson(): String = adminStore.exportBackupJson()

    fun exportCsvReport(): String = adminStore.exportCsvReport()

    fun saveSheetsWebhookUrl(url: String) {
        adminStore.saveSheetsWebhookUrl(url)
        _adminSnapshot.value = adminStore.loadSnapshot()
        showToast("Webhook URL saved.")
    }

    fun saveSharePortalUrl(url: String) {
        adminStore.saveSharePortalUrl(url)
        _adminSnapshot.value = adminStore.loadSnapshot()
        showToast("QR Poster portal link saved.")
    }

    fun saveDeviceBugNotes(notes: String) {
        adminStore.saveDeviceBugNotes(notes)
        _adminSnapshot.value = adminStore.loadSnapshot()
        showToast("Device QA notes saved offline.")
    }

    fun toggleQaItem(key: String, checked: Boolean) {
        adminStore.toggleQaItem(key, checked)
        _adminSnapshot.value = adminStore.loadSnapshot()
    }

    fun clearDemoData() {
        adminStore.clearDemoData()
        _adminSnapshot.value = adminStore.loadSnapshot()
        showToast("Demo logs, feedback & custom notes cleared.")
    }

    fun syncToSheetsWebhook() {
        val url = _adminSnapshot.value.sheetsWebhookUrl
        val isHindi = _uiState.value.language == AppLanguage.HINDI
        if (url.isBlank()) {
            showToast(if (isHindi) "पहले HTTPS Webhook URL दर्ज करें।" else "Enter an HTTPS Webhook URL first.")
            return
        }
        viewModelScope.launch {
            val payload = adminStore.exportBackupJson()
            adminStore.syncToSheetsWebhook(url, payload)
                .onSuccess { code ->
                    showToast(if (isHindi) "Google Sheet सिंक सफल! (HTTP $code)" else "Synced to Google Sheet! (HTTP $code)")
                }
                .onFailure { e ->
                    Log.e(TAG, "Sheets webhook sync failed", e)
                    adminStore.logError("Sync error: ${e.message}")
                    _adminSnapshot.value = adminStore.loadSnapshot()
                    showToast(if (isHindi) "सिंक विफल: ${e.message}" else "Sync failed: ${e.message}")
                }
        }
    }

    fun currentDailyTip(): String = gamificationMgr.currentDailyTip(_uiState.value.language == AppLanguage.HINDI)

    fun claimDailyScratchReward() {
        val already = _gamification.value.scratchClaimedToday
        _gamification.value = gamificationMgr.claimDailyScratchReward(30)
        val isHindi = _uiState.value.language == AppLanguage.HINDI
        if (!already) {
            showToast(if (isHindi) "गोल्डन कार्ड खुला! +30 Visual XP 🎉" else "Golden Card Unlocked! +30 Visual XP 🎉")
        }
    }

    fun shareQrStudyPoster(context: Context) {
        val isHindi = _uiState.value.language == AppLanguage.HINDI
        runCatching {
            StudyPosterExporter.shareStudyPoster(
                context = context,
                state = _gamification.value,
                vaultCount = vaultSnapshots.value.size,
                certCount = _certificates.value.size,
                shareUrl = _adminSnapshot.value.sharePortalUrl,
                isHindi = isHindi
            )
        }.onFailure { e ->
            Log.e(TAG, "Failed to export QR study poster", e)
            showToast(if (isHindi) "QR पोस्टर बनाने में त्रुटि।" else "Unable to share QR study poster.")
        }
    }

    fun toggleLanguage() {
        val next = if (_uiState.value.language == AppLanguage.HINGLISH) AppLanguage.HINDI else AppLanguage.HINGLISH
        prefs.edit().putString("lang", next.code).apply()
        voiceDirector.stop()
        _uiState.value = _uiState.value.copy(language = next)
    }

    fun toggleGravity() {
        val next = if (_uiState.value.gravity < 9.9) 10.0 else 9.8
        prefs.edit().putBoolean("use_g10", next >= 9.9).apply()
        _uiState.value = _uiState.value.copy(gravity = next)
    }

    fun setSubjectFilter(subject: Subject?) {
        _uiState.value = _uiState.value.copy(selectedSubjectFilter = subject)
    }

    fun updateSearchText(text: String) {
        _uiState.value = _uiState.value.copy(searchText = text, searchFeedback = null)
    }

    fun openSimulation(
        simId: SimId,
        overrideParams: Map<String, Float>? = null,
        viewMode: ViewMode = ViewMode.VIEW_3D,
        xpBonus: Int = 20
    ) {
        voiceDirector.stop()
        val defaults = NcertCatalog.defaultParams(simId).toMutableMap()
        if (overrideParams != null) {
            defaults.putAll(overrideParams)
        }
        _gamification.value = gamificationMgr.awardXp(xpBonus, countAsSim = true)
        _uiState.value = _uiState.value.copy(
            route = AppRoute.SIMULATION,
            activeSimId = simId,
            params = defaults,
            viewMode = viewMode,
            searchFeedback = null
        )
    }

    fun launchDailyChallenge() {
        val wasSolved = _gamification.value.dailySolvedToday
        _gamification.value = gamificationMgr.markDailyChallengeSolved()
        val isHindi = _uiState.value.language == AppLanguage.HINDI
        openSimulation(dailyChallenge.simId, dailyChallenge.targetParams, xpBonus = 0)
        if (!wasSolved) {
            showToast(if (isHindi) "दैनिक चुनौती पूर्ण! +100 Visual XP" else "Daily Challenge Unlocked! +100 Visual XP")
        }
    }

    fun shareAchievementBadge(context: Context) {
        val isHindi = _uiState.value.language == AppLanguage.HINDI
        runCatching {
            AchievementCardExporter.shareBadgeCard(context, _gamification.value, isHindi)
        }.onFailure { e ->
            Log.e(TAG, "Failed to share achievement badge", e)
            showToast(if (isHindi) "बैज शेयर करने में त्रुटि।" else "Unable to share badge card.")
        }
    }

    fun scanQuestionWithAi(textQuery: String, bitmap: Bitmap?) {
        viewModelScope.launch {
            _snapState.value = SnapScanUiState.Loading
            try {
                val res = snapService.analyzeQuestion(textQuery, bitmap)
                _gamification.value = gamificationMgr.awardXp(40)
                _snapState.value = SnapScanUiState.Success(res)
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Snap-to-3D AI timed out", e)
                _snapState.value = SnapScanUiState.Error(
                    if (_uiState.value.language == AppLanguage.HINDI)
                        "AI समय समाप्त हुआ। नीचे ऑफ़लाइन पैटर्न इंजन का उपयोग करें।"
                    else "Gemini AI request timed out. You can use the Offline Pattern Matcher below."
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Snap-to-3D AI failed", e)
                _snapState.value = SnapScanUiState.Error(
                    e.localizedMessage ?: "AI analysis failed. Check internet connection or use Offline Pattern Matcher."
                )
            }
        }
    }

    fun matchQuestionOffline(textQuery: String) {
        val res = snapService.matchOffline(textQuery)
        _gamification.value = gamificationMgr.awardXp(25)
        _snapState.value = SnapScanUiState.Success(res)
    }

    fun startVivaForSim(simId: SimId) {
        val meta = NcertCatalog.byId(simId)
        vivaReturnRoute = _uiState.value.route
        voiceDirector.stop()
        _earnedCertificate.value = null
        _vivaState.value = VivaUiState.Loading
        _uiState.value = _uiState.value.copy(route = AppRoute.VIVA)
        viewModelScope.launch {
            try {
                val session = vivaService.generateViva(
                    titleEn = meta.titleHinglish,
                    titleHi = meta.titleHindi,
                    ncertRef = "${meta.ncertClass} • ${meta.ncertPageRef}",
                    simId = simId
                )
                _vivaState.value = VivaUiState.Ready(session)
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Viva AI timed out", e)
                _vivaState.value = VivaUiState.Error(
                    if (_uiState.value.language == AppLanguage.HINDI)
                        "AI परीक्षक का समय समाप्त हुआ। नीचे ऑफ़लाइन वाइवा बैंक चुनें।"
                    else "AI Examiner timed out. Start the Offline Viva Bank below.",
                    simId = simId,
                    experiment = null
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Viva AI failed", e)
                _vivaState.value = VivaUiState.Error(
                    e.localizedMessage ?: "AI Viva failed. You can use the Offline Viva Bank below.",
                    simId = simId,
                    experiment = null
                )
            }
        }
    }

    fun startVivaForExperiment(exp: OLabsExperiment) {
        vivaReturnRoute = AppRoute.VIRTUAL_LAB
        voiceDirector.stop()
        _earnedCertificate.value = null
        _vivaState.value = VivaUiState.Loading
        _uiState.value = _uiState.value.copy(route = AppRoute.VIVA)
        viewModelScope.launch {
            try {
                val session = vivaService.generateViva(
                    titleEn = exp.titleEn,
                    titleHi = exp.titleHi,
                    ncertRef = exp.ncertRef,
                    experiment = exp
                )
                _vivaState.value = VivaUiState.Ready(session)
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Viva AI timed out", e)
                _vivaState.value = VivaUiState.Error(
                    if (_uiState.value.language == AppLanguage.HINDI)
                        "AI परीक्षक का समय समाप्त हुआ। नीचे ऑफ़लाइन वाइवा बैंक चुनें।"
                    else "AI Examiner timed out. Start the Offline Viva Bank below.",
                    simId = null,
                    experiment = exp
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Viva AI failed", e)
                _vivaState.value = VivaUiState.Error(
                    e.localizedMessage ?: "AI Viva failed. You can use the Offline Viva Bank below.",
                    simId = null,
                    experiment = exp
                )
            }
        }
    }

    fun loadOfflineViva(simId: SimId?, experiment: OLabsExperiment?) {
        val session = when {
            experiment != null -> vivaService.offlineVivaForExperiment(experiment)
            simId != null -> vivaService.offlineVivaForSim(simId)
            else -> vivaService.offlineVivaForSim(_uiState.value.activeSimId)
        }
        _vivaState.value = VivaUiState.Ready(session)
    }

    fun completeViva(session: VivaSessionData, score: Int) {
        val cert = certManager.saveCertificate(
            titleEn = session.titleEn,
            titleHi = session.titleHi,
            ncertRef = session.ncertRef,
            score = score,
            total = session.questions.size,
            source = session.source
        )
        _earnedCertificate.value = cert
        _certificates.value = certManager.loadAll()
        val bonus = score * 20 + 40
        _gamification.value = gamificationMgr.awardXp(bonus)
        val isHindi = _uiState.value.language == AppLanguage.HINDI
        showToast(if (isHindi) "प्रमाण-पत्र अर्जित! +$bonus Visual XP" else "Mastery Certificate Earned! +$bonus Visual XP")
    }

    fun shareCertificate(context: Context, cert: MasteryCertificate) {
        val isHindi = _uiState.value.language == AppLanguage.HINDI
        runCatching {
            CertificateManager.shareCertificatePng(context, cert, isHindi)
        }.onFailure { e ->
            Log.e(TAG, "Failed to share certificate", e)
            showToast(if (isHindi) "प्रमाण-पत्र शेयर करने में त्रुटि।" else "Unable to share certificate.")
        }
    }

    fun deleteCertificate(id: String) {
        _certificates.value = certManager.deleteCertificate(id)
    }

    fun navigateBackFromViva() {
        voiceDirector.stop()
        _uiState.value = _uiState.value.copy(route = vivaReturnRoute)
    }

    fun navigateBackFromSim() {
        voiceDirector.stop()
        _uiState.value = _uiState.value.copy(route = _uiState.value.lastTab)
    }

    fun setViewMode(mode: ViewMode) {
        _uiState.value = _uiState.value.copy(viewMode = mode)
    }

    fun updateParam(key: String, value: Float) {
        val updated = _uiState.value.params.toMutableMap()
        updated[key] = value
        if (_uiState.value.activeSimId == SimId.VSEPR_SHAPES) {
            val bp = (updated["bp"] ?: 3f).toInt().coerceIn(2, 6)
            val maxLp = (6 - bp).coerceAtMost(2)
            val lp = (updated["lp"] ?: 1f).toInt().coerceIn(0, maxLp)
            updated["bp"] = bp.toFloat()
            updated["lp"] = lp.toFloat()
        }
        _uiState.value = _uiState.value.copy(params = updated)
    }

    fun submitNumericalQuery(query: String = _uiState.value.searchText) {
        val parsed = SciMathEngine.parseNumericalQuery(query)
        val isHindi = _uiState.value.language == AppLanguage.HINDI
        if (parsed != null) {
            openSimulation(parsed.simId, parsed.params)
            showToast(if (isHindi) parsed.summaryHindi else parsed.summaryHinglish)
        } else {
            _uiState.value = _uiState.value.copy(
                searchFeedback = if (isHindi) {
                    "उदाहरण: 'u=30 angle=45 projectile' या 'NH3 vsepr' या Snap-to-3D उपयोग करें"
                } else {
                    "Try: 'u=30 angle=45 projectile', 'monkey m=40 a=6', or tap Snap-to-3D!"
                }
            )
        }
    }

    fun getComputedResult(state: UiState = _uiState.value): ComputedResult {
        return SciMathEngine.compute(state.activeSimId, state.params, state.gravity)
    }

    fun saveCurrentToVault() {
        val state = _uiState.value
        val meta = NcertCatalog.byId(state.activeSimId)
        val computed = getComputedResult(state)
        val isHindi = state.language == AppLanguage.HINDI
        val entity = VaultEntity(
            simId = state.activeSimId.name,
            customTitle = if (isHindi) meta.titleHindi else meta.titleHinglish,
            paramsEncoded = VaultRepository.encodeParams(state.params),
            headlineResult = "${if (isHindi) computed.headlineLabelHindi else computed.headlineLabelHinglish}: ${computed.headlineValue}",
            viewMode = state.viewMode.name
        )
        viewModelScope.launch {
            repository.saveSnapshot(entity)
            _gamification.value = gamificationMgr.awardXp(25)
            showToast(if (isHindi) "वॉल्ट में सेव किया गया! (+25 XP)" else "Saved to Revision Vault (+25 XP)!")
        }
    }

    fun saveSnapshotForSim(simId: SimId, params: Map<String, Float>) {
        val state = _uiState.value
        val mergedParams = NcertCatalog.defaultParams(simId).toMutableMap().apply { putAll(params) }
        val meta = NcertCatalog.byId(simId)
        val computed = SciMathEngine.compute(simId, mergedParams, state.gravity)
        val isHindi = state.language == AppLanguage.HINDI
        val entity = VaultEntity(
            simId = simId.name,
            customTitle = if (isHindi) meta.titleHindi else meta.titleHinglish,
            paramsEncoded = VaultRepository.encodeParams(mergedParams),
            headlineResult = "${if (isHindi) computed.headlineLabelHindi else computed.headlineLabelHinglish}: ${computed.headlineValue}",
            viewMode = ViewMode.VIEW_3D.name
        )
        viewModelScope.launch {
            repository.saveSnapshot(entity)
            _gamification.value = gamificationMgr.awardXp(25)
            showToast(if (isHindi) "ऑफ़लाइन वॉल्ट में सेव! (+25 XP)" else "Saved Offline to Revision Vault (+25 XP)!")
        }
    }

    fun saveUnitRevisionCard(saga: UnitCinemaSaga) {
        val isHindi = _uiState.value.language == AppLanguage.HINDI
        val firstSim = saga.chapters.first().simId
        val entity = VaultEntity(
            simId = firstSim.name,
            customTitle = if (isHindi) saga.titleHi else saga.titleEn,
            paramsEncoded = VaultRepository.encodeParams(NcertCatalog.defaultParams(firstSim)),
            headlineResult = if (isHindi) saga.examWeightageHi else saga.examWeightageEn,
            viewMode = ViewMode.VIEW_3D.name
        )
        viewModelScope.launch {
            repository.saveSnapshot(entity)
            _gamification.value = gamificationMgr.awardXp(25)
            showToast(
                if (isHindi) "रिवीजन कार्ड ऑफ़लाइन सेव हुआ! (+25 XP)"
                else "Unit Revision Card saved offline! (+25 XP)"
            )
        }
    }

    fun replayFromVault(entity: VaultEntity) {
        val simId = runCatching { SimId.valueOf(entity.simId) }.getOrNull() ?: return
        val params = VaultRepository.decodeParams(entity.paramsEncoded)
        val mode = runCatching { ViewMode.valueOf(entity.viewMode) }.getOrDefault(ViewMode.VIEW_3D)
        openSimulation(simId, params, mode, xpBonus = 10)
    }

    fun deleteFromVault(id: Int) {
        viewModelScope.launch {
            repository.deleteSnapshot(id)
        }
    }

    fun speakNarration(text: String) {
        voiceDirector.speak(text, isHindi = _uiState.value.language == AppLanguage.HINDI)
    }

    fun stopNarration() {
        voiceDirector.stop()
    }

    fun showToast(msg: String) {
        _uiState.value = _uiState.value.copy(toastMessage = msg)
    }

    fun clearToast() {
        _uiState.value = _uiState.value.copy(toastMessage = null)
    }

    override fun onCleared() {
        voiceDirector.release()
        networkMonitor.release()
        super.onCleared()
    }
}
