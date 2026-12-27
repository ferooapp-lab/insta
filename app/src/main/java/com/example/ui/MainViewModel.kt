package com.example.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.billing.BillingManager
import com.example.billing.BillingUiState
import com.example.data.local.SavedScriptEntity
import com.example.data.model.AccountItem
import com.example.data.model.AccountRelation
import com.example.data.model.AdvancedAnalyticsSnapshot
import com.example.data.model.AppHubSection
import com.example.data.model.AutomationEventType
import com.example.data.model.AutomationLogItem
import com.example.data.model.AutomationMode
import com.example.data.model.AutomationPreset
import com.example.data.model.AutomationRuleSettings
import com.example.data.model.AutomationRuntimeState
import com.example.data.model.AutomationSettings
import com.example.data.model.DailyActivityPoint
import com.example.data.model.FilterTab
import com.example.data.model.ImportResult
import com.example.data.model.ParsedAccount
import com.example.data.model.ProFeatureKey
import com.example.data.model.SnapshotUiSummary
import com.example.data.model.SortOrder
import com.example.data.model.ThemeMode
import com.example.data.model.ThemePalette
import com.example.data.parser.BuildScriptProcessor
import com.example.data.parser.InstagramExportParser
import com.example.data.parser.ScriptBuildOutput
import com.example.data.parser.ValidationCheckResult
import com.example.data.repository.ActiveScriptInfo
import com.example.data.repository.ScriptOverrideStore
import com.example.data.repository.TakipRepository
import org.json.JSONObject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Calendar
import java.util.Locale

enum class AppDestination(val label: String) {
    LIVE("Tara"),
    AUTOMATION("Otomasyon")
}

data class ScriptLabState(
    val scriptName: String = "instagram-unfollower.js",
    val rawCode: String = "",
    val buildOutput: ScriptBuildOutput? = null,
    val bundledOutput: ScriptBuildOutput? = null,
    val changelogJson: String = "",
    val packageJson: String = "",
    val manifestJson: String = "",
    val sponsorsJson: String = "",
    val validationResults: List<ValidationCheckResult> = emptyList(),
    val isValidatorExpanded: Boolean = false
)

data class AnalyzerUiState(
    val selectedDestination: AppDestination = AppDestination.LIVE,
    val showLandingPage: Boolean = true,
    val themeMode: ThemeMode = ThemeMode.DARK,
    val themePalette: ThemePalette = ThemePalette.CORAL,
    val selectedSnapshotId: Long? = null,
    val selectedFilter: FilterTab = FilterTab.UNFOLLOWERS,
    val sortOrder: SortOrder = SortOrder.ALPHA_ASC,
    val searchQuery: String = "",
    val isImporting: Boolean = false,
    val statusMessage: String? = null,
    val isStatusError: Boolean = false,
    val pendingFollowersCount: Int = 0,
    val pendingFollowingCount: Int = 0,
    val showGuideExpanded: Boolean = false
)

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = TakipRepository(application)
    val scriptStore = ScriptOverrideStore(application)
    val billingManager = BillingManager(application)
    val billingState: StateFlow<BillingUiState> = billingManager.state

    private var pendingFollowers: Map<String, ParsedAccount> = emptyMap()
    private var pendingFollowing: Map<String, ParsedAccount> = emptyMap()

    private val _uiState = MutableStateFlow(
        AnalyzerUiState(
            themeMode = repository.loadThemeMode(),
            themePalette = repository.loadThemePalette()
        )
    )
    val uiState: StateFlow<AnalyzerUiState> = _uiState.asStateFlow()

    private val _rules = MutableStateFlow(repository.loadAutomationRules())
    val rules: StateFlow<AutomationRuleSettings> = _rules.asStateFlow()

    val isProActive: StateFlow<Boolean> = combine(
        billingState,
        _rules
    ) { billing, rules ->
        billing.hasPlayProEntitlement || rules.proPreviewEnabled
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    private val _scriptState = MutableStateFlow(ScriptLabState())
    val scriptState: StateFlow<ScriptLabState> = _scriptState.asStateFlow()

    private val _automationSettings = MutableStateFlow(repository.loadAutomationSettings())
    val automationSettings: StateFlow<AutomationSettings> = _automationSettings.asStateFlow()

    private val _automationRuntime = MutableStateFlow(AutomationRuntimeState())
    val automationRuntime: StateFlow<AutomationRuntimeState> = _automationRuntime.asStateFlow()

    private val _showAdminPanel = MutableStateFlow(false)
    val showAdminPanel: StateFlow<Boolean> = _showAdminPanel.asStateFlow()

    private val _showScanResultsSheet = MutableStateFlow(false)
    val showScanResultsSheet: StateFlow<Boolean> = _showScanResultsSheet.asStateFlow()

    private val _showProHub = MutableStateFlow(false)
    val showProHub: StateFlow<Boolean> = _showProHub.asStateFlow()

    private val _proHubSection = MutableStateFlow(AppHubSection.CATALOG)
    val proHubSection: StateFlow<AppHubSection> = _proHubSection.asStateFlow()

    private val _studioTabIndex = MutableStateFlow(0)
    val studioTabIndex: StateFlow<Int> = _studioTabIndex.asStateFlow()

    private val _showPaywall = MutableStateFlow(false)
    val showPaywall: StateFlow<Boolean> = _showPaywall.asStateFlow()

    private val _paywallHighlight = MutableStateFlow<ProFeatureKey?>(null)
    val paywallHighlight: StateFlow<ProFeatureKey?> = _paywallHighlight.asStateFlow()

    private val _showOnboarding = MutableStateFlow(!_rules.value.onboardingCompleted)
    val showOnboarding: StateFlow<Boolean> = _showOnboarding.asStateFlow()

    private val _legalDialog = MutableStateFlow<Pair<String, String>?>(null)
    val legalDialog: StateFlow<Pair<String, String>?> = _legalDialog.asStateFlow()

    private val _unfollowerScriptInfo = MutableStateFlow(scriptStore.getUnfollowerInfo())
    val unfollowerScriptInfo: StateFlow<ActiveScriptInfo> = _unfollowerScriptInfo.asStateFlow()

    private val _automationScriptInfo = MutableStateFlow(scriptStore.getAutomationInfo())
    val automationScriptInfo: StateFlow<ActiveScriptInfo> = _automationScriptInfo.asStateFlow()

    private val _adminUnfollowerCode = MutableStateFlow("")
    val adminUnfollowerCode: StateFlow<String> = _adminUnfollowerCode.asStateFlow()

    private val _adminAutomationCode = MutableStateFlow("")
    val adminAutomationCode: StateFlow<String> = _adminAutomationCode.asStateFlow()

    private val _todayKey = MutableStateFlow(repository.todayKey())
    private val _statsRevision = MutableStateFlow(0)

    val dailyFeedLikeCount: StateFlow<Int> = combine(
        _todayKey.flatMapLatest { key -> repository.observeDailyFeedLikeCount(key) },
        _todayKey,
        _statsRevision
    ) { roomCount, key, _ ->
        maxOf(roomCount, repository.loadDailyPrefFeedLikes(key))
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val dailyStoryLikeCount: StateFlow<Int> = combine(
        _todayKey.flatMapLatest { key -> repository.observeDailyStoryLikeCount(key) },
        _todayKey,
        _statsRevision
    ) { roomCount, key, _ ->
        maxOf(roomCount, repository.loadDailyPrefStoryLikes(key))
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val dailyLikeCount: StateFlow<Int> = combine(
        dailyFeedLikeCount,
        dailyStoryLikeCount
    ) { feed, story ->
        feed + story
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val dailyFollowCount: StateFlow<Int> = combine(
        _todayKey.flatMapLatest { key -> repository.observeDailyFollowCount(key) },
        _todayKey,
        _statsRevision
    ) { roomCount, key, _ ->
        maxOf(roomCount, repository.loadDailyPrefFollows(key))
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val totalLikeCount: StateFlow<Int> = combine(
        dailyLikeCount,
        _statsRevision
    ) { daily, _ ->
        maxOf(repository.loadTotalLikeCount(), daily)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), repository.loadTotalLikeCount())

    val totalFollowCount: StateFlow<Int> = combine(
        dailyFollowCount,
        _statsRevision
    ) { daily, _ ->
        maxOf(repository.loadTotalFollowCount(), daily)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), repository.loadTotalFollowCount())

    val automationLogs: StateFlow<List<AutomationLogItem>> = repository.automationLogs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val weeklyActivity: StateFlow<List<DailyActivityPoint>> = _todayKey
        .flatMapLatest { repository.observeLast7DaysActivity() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val advancedAnalytics: StateFlow<AdvancedAnalyticsSnapshot> = _todayKey
        .flatMapLatest { repository.observeAdvancedAnalytics30Days() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AdvancedAnalyticsSnapshot())

    val snapshots: StateFlow<List<SnapshotUiSummary>> = repository.snapshots
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val whitelist: StateFlow<Set<String>> = repository.whitelist
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    val savedScripts: StateFlow<List<SavedScriptEntity>> = repository.savedScripts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeSnapshot: StateFlow<SnapshotUiSummary?> = combine(snapshots, _uiState) { list, state ->
        if (list.isEmpty()) null
        else list.firstOrNull { it.id == state.selectedSnapshotId } ?: list.first()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    private val activeAccountsRaw = activeSnapshot.flatMapLatest { snap ->
        if (snap == null) flowOf(emptyList())
        else repository.observeAccounts(snap.id)
    }

    val displayedAccounts: StateFlow<List<AccountItem>> = combine(
        activeAccountsRaw,
        whitelist,
        _uiState
    ) { rawList, wlSet, state ->
        val mapped = rawList.map { entity ->
            val relation = AccountRelation.entries.firstOrNull { it.name == entity.relationType }
                ?: AccountRelation.UNFOLLOWER
            val isWl = wlSet.contains(entity.username.lowercase(Locale.ROOT))
            AccountItem(
                username = entity.username,
                href = entity.href,
                timestampSec = entity.timestampSec,
                relation = relation,
                isWhitelisted = isWl
            )
        }

        val filteredByTab = when (state.selectedFilter) {
            FilterTab.UNFOLLOWERS -> mapped.filter { it.relation == AccountRelation.UNFOLLOWER && !it.isWhitelisted }
            FilterTab.FANS -> mapped.filter { it.relation == AccountRelation.FAN }
            FilterTab.MUTUALS -> mapped.filter { it.relation == AccountRelation.MUTUAL }
            FilterTab.WHITELIST -> mapped.filter { it.isWhitelisted }
        }

        val query = state.searchQuery.trim().lowercase(Locale.ROOT)
        val filteredBySearch = if (query.isEmpty()) filteredByTab
        else filteredByTab.filter { it.username.lowercase(Locale.ROOT).contains(query) }

        when (state.sortOrder) {
            SortOrder.ALPHA_ASC -> filteredBySearch.sortedBy { it.username.lowercase(Locale.ROOT) }
            SortOrder.ALPHA_DESC -> filteredBySearch.sortedByDescending { it.username.lowercase(Locale.ROOT) }
            SortOrder.NEWEST -> filteredBySearch.sortedByDescending { it.timestampSec }
            SortOrder.OLDEST -> filteredBySearch.sortedWith(
                compareBy<AccountItem> { if (it.timestampSec <= 0L) Long.MAX_VALUE else it.timestampSec }
                    .thenBy { it.username.lowercase(Locale.ROOT) }
            )
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val filteredCountByTab: StateFlow<Map<FilterTab, Int>> = combine(
        activeAccountsRaw,
        whitelist
    ) { rawList, wlSet ->
        var unfollowers = 0
        var fans = 0
        var mutuals = 0
        var wlCount = 0
        for (entity in rawList) {
            val isWl = wlSet.contains(entity.username.lowercase(Locale.ROOT))
            if (isWl) wlCount++
            when (entity.relationType) {
                AccountRelation.UNFOLLOWER.name -> if (!isWl) unfollowers++
                AccountRelation.FAN.name -> fans++
                AccountRelation.MUTUAL.name -> mutuals++
            }
        }
        mapOf(
            FilterTab.UNFOLLOWERS to unfollowers,
            FilterTab.FANS to fans,
            FilterTab.MUTUALS to mutuals,
            FilterTab.WHITELIST to wlCount
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    fun selectDestination(dest: AppDestination) {
        _uiState.update { it.copy(selectedDestination = dest) }
    }

    fun enterInstagramScanner() {
        _uiState.update {
            it.copy(
                selectedDestination = AppDestination.LIVE,
                showLandingPage = false
            )
        }
    }

    fun backToLandingPage() {
        _uiState.update {
            it.copy(
                selectedDestination = AppDestination.LIVE,
                showLandingPage = true
            )
        }
    }

    fun selectFilter(tab: FilterTab) {
        _uiState.update { it.copy(selectedFilter = tab) }
    }

    fun selectSort(order: SortOrder) {
        _uiState.update { it.copy(sortOrder = order) }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun toggleGuideExpanded() {
        _uiState.update { it.copy(showGuideExpanded = !it.showGuideExpanded) }
    }

    fun setThemeMode(mode: ThemeMode) {
        repository.saveThemeMode(mode)
        _uiState.update { it.copy(themeMode = mode) }
    }

    fun setThemePalette(palette: ThemePalette) {
        if (palette.isPro && !isProActive.value) {
            openPaywall(ProFeatureKey.PREMIUM_PALETTES)
            return
        }
        repository.saveThemePalette(palette)
        _uiState.update { it.copy(themePalette = palette, statusMessage = "Renk paleti: ${palette.label}", isStatusError = false) }
    }

    fun updateRules(newRules: AutomationRuleSettings) {
        repository.saveAutomationRules(newRules)
        _rules.value = newRules
    }

    fun toggleProPreview(enabled: Boolean) {
        updateRules(_rules.value.copy(proPreviewEnabled = enabled))
        showToast(
            if (enabled) "Pro Önizleme modu açıldı. Tüm Premium özellikleri deneyebilirsiniz."
            else "Pro Önizleme modu kapatıldı.",
            false
        )
    }

    fun openProHub(section: AppHubSection = AppHubSection.CATALOG, studioTab: Int? = null) {
        _proHubSection.value = section
        if (studioTab != null) _studioTabIndex.value = studioTab
        _showProHub.value = true
    }

    fun selectProHubSection(section: AppHubSection) {
        _proHubSection.value = section
    }

    fun selectStudioTab(index: Int) {
        _studioTabIndex.value = index
    }

    fun closeProHub() {
        _showProHub.value = false
    }

    fun openPaywall(feature: ProFeatureKey? = null) {
        _paywallHighlight.value = feature
        _showPaywall.value = true
    }

    fun closePaywall() {
        _showPaywall.value = false
    }

    fun completeOnboarding() {
        updateRules(_rules.value.copy(onboardingCompleted = true))
        _showOnboarding.value = false
    }

    fun reopenOnboarding() {
        _showOnboarding.value = true
    }

    fun openLegalDialog(title: String, content: String) {
        _legalDialog.value = title to content
    }

    fun closeLegalDialog() {
        _legalDialog.value = null
    }

    fun isCurrentlyInQuietHours(): Boolean {
        val r = _rules.value
        if (!r.quietHoursEnabled) return false
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        return if (r.quietStartHour <= r.quietEndHour) {
            hour in r.quietStartHour until r.quietEndHour
        } else {
            hour >= r.quietStartHour || hour < r.quietEndHour
        }
    }

    fun buildFullBackupJson(): String {
        return repository.buildFullBackupJson(
            settings = _automationSettings.value,
            rules = _rules.value,
            whitelist = whitelist.value,
            snapshots = snapshots.value,
            logs = automationLogs.value
        )
    }

    fun buildWhitelistTxt(): String {
        return whitelist.value.sorted().joinToString("\n") { "@$it" }
    }

    fun importWhitelistFromText(rawText: String) {
        viewModelScope.launch {
            val count = repository.importWhitelistBulk(rawText)
            if (count > 0) {
                showToast("$count kullanıcı beyaz listeye eklendi.", false)
            } else {
                showToast("Geçerli kullanıcı adı bulunamadı.", true)
            }
        }
    }

    fun resetAllLocalData() {
        viewModelScope.launch {
            repository.resetAllLocalData()
            _statsRevision.update { it + 1 }
            _uiState.update {
                it.copy(
                    selectedSnapshotId = null,
                    statusMessage = "Tüm yerel veriler sıfırlandı.",
                    isStatusError = false
                )
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        billingManager.endConnection()
    }

    fun cycleThemeMode() {
        val next = when (_uiState.value.themeMode) {
            ThemeMode.DARK -> ThemeMode.LIGHT
            ThemeMode.LIGHT -> ThemeMode.SYSTEM
            ThemeMode.SYSTEM -> ThemeMode.DARK
        }
        setThemeMode(next)
        _uiState.update {
            it.copy(
                statusMessage = "Tema: ${next.label}",
                isStatusError = false
            )
        }
    }

    fun openScanResultsSheet() {
        _showScanResultsSheet.value = true
    }

    fun closeScanResultsSheet() {
        _showScanResultsSheet.value = false
    }

    fun selectSnapshotInSheet(snapshotId: Long) {
        _uiState.update { it.copy(selectedSnapshotId = snapshotId) }
    }

    fun clearStatusMessage() {
        _uiState.update { it.copy(statusMessage = null, isStatusError = false) }
    }

    fun showToast(message: String, isError: Boolean = false) {
        _uiState.update { it.copy(statusMessage = message, isStatusError = isError) }
    }

    // ---- Admin Panel (JS Script Management) ----

    fun openAdminPanel() {
        _showAdminPanel.value = true
        viewModelScope.launch(Dispatchers.IO) {
            val (unfCode, _) = scriptStore.loadActiveUnfollowerJs()
            val autoCode = scriptStore.loadCustomAutomationJsOrNull().orEmpty()
            val unfInfo = scriptStore.getUnfollowerInfo()
            val autoInfo = scriptStore.getAutomationInfo()
            _adminUnfollowerCode.value = unfCode
            _adminAutomationCode.value = autoCode
            _unfollowerScriptInfo.value = unfInfo
            _automationScriptInfo.value = autoInfo
        }
    }

    fun closeAdminPanel() {
        _showAdminPanel.value = false
    }

    fun saveCustomUnfollowerScript(rawCode: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val res = scriptStore.saveCustomUnfollower(rawCode)
            res.onSuccess { info ->
                _unfollowerScriptInfo.value = info
                _adminUnfollowerCode.value = rawCode.removePrefix("\uFEFF")
                _uiState.update {
                    it.copy(
                        statusMessage = "Yeni Takip Etmeyenler JS kaydedildi ve aktif edildi${info.version?.let { v -> " ($v)" }.orEmpty()}.",
                        isStatusError = false
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        statusMessage = err.message ?: "JS kodu kaydedilemedi.",
                        isStatusError = true
                    )
                }
            }
        }
    }

    fun resetUnfollowerScriptToDefault() {
        viewModelScope.launch(Dispatchers.IO) {
            val info = scriptStore.resetUnfollower()
            val (defaultCode, _) = scriptStore.loadActiveUnfollowerJs()
            _unfollowerScriptInfo.value = info
            _adminUnfollowerCode.value = defaultCode
            _uiState.update {
                it.copy(
                    statusMessage = "Varsayılan v2.5.2 Takip Etmeyenler JS kodu tekrar aktif edildi.",
                    isStatusError = false
                )
            }
        }
    }

    fun saveCustomAutomationScript(rawCode: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val res = scriptStore.saveCustomAutomation(rawCode)
            res.onSuccess { info ->
                _automationScriptInfo.value = info
                _adminAutomationCode.value = rawCode.removePrefix("\uFEFF")
                _uiState.update {
                    it.copy(
                        statusMessage = "Özel Otomasyon JS kaydedildi ve aktif edildi.",
                        isStatusError = false
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        statusMessage = err.message ?: "Otomasyon JS kaydedilemedi.",
                        isStatusError = true
                    )
                }
            }
        }
    }

    fun resetAutomationScriptToDefault() {
        viewModelScope.launch(Dispatchers.IO) {
            val info = scriptStore.resetAutomation()
            _automationScriptInfo.value = info
            _adminAutomationCode.value = ""
            _uiState.update {
                it.copy(
                    statusMessage = "Yerleşik beğeni otomasyon motoru tekrar aktif edildi.",
                    isStatusError = false
                )
            }
        }
    }

    fun readScriptFileForAdmin(uri: Uri, onLoaded: (String) -> Unit) {
        viewModelScope.launch {
            val (name, text) = repository.readUriAsText(uri)
            if (text.isNullOrBlank()) {
                _uiState.update { it.copy(statusMessage = "Dosya okunamadı veya boş.", isStatusError = true) }
            } else {
                onLoaded(text)
                _uiState.update {
                    it.copy(
                        statusMessage = "\"${name ?: "dosya"}\" editöre yüklendi. Aktif etmek için Kaydet'e dokunun.",
                        isStatusError = false
                    )
                }
            }
        }
    }

    fun importInstagramFiles(uris: List<Uri>) {
        if (uris.isEmpty()) return
        viewModelScope.launch {
            _uiState.update { it.copy(isImporting = true, statusMessage = null, isStatusError = false) }
            when (val result = repository.parseImportUris(uris, pendingFollowers, pendingFollowing)) {
                is ImportResult.Success -> {
                    pendingFollowers = emptyMap()
                    pendingFollowing = emptyMap()
                    val newId = repository.saveImportedSnapshot(result)
                    val warnSuffix = if (result.warnings.isNotEmpty()) " (${result.warnings.size} uyarı)" else ""
                    _uiState.update {
                        it.copy(
                            isImporting = false,
                            selectedSnapshotId = newId,
                            selectedFilter = FilterTab.UNFOLLOWERS,
                            pendingFollowersCount = 0,
                            pendingFollowingCount = 0,
                            statusMessage = "Analiz tamamlandı: ${result.followers.size} takipçi, ${result.following.size} takip edilen$warnSuffix.",
                            isStatusError = false
                        )
                    }
                }
                is ImportResult.Partial -> {
                    pendingFollowers = result.followers
                    pendingFollowing = result.following
                    _uiState.update {
                        it.copy(
                            isImporting = false,
                            pendingFollowersCount = result.followers.size,
                            pendingFollowingCount = result.following.size,
                            statusMessage = result.message,
                            isStatusError = false
                        )
                    }
                }
                is ImportResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isImporting = false,
                            statusMessage = result.message,
                            isStatusError = true
                        )
                    }
                }
            }
        }
    }

    fun clearPendingImport() {
        pendingFollowers = emptyMap()
        pendingFollowing = emptyMap()
        _uiState.update {
            it.copy(
                pendingFollowersCount = 0,
                pendingFollowingCount = 0,
                statusMessage = "Bekleyen kısmi içe aktarma temizlendi.",
                isStatusError = false
            )
        }
    }

    fun toggleWhitelist(item: AccountItem) {
        viewModelScope.launch {
            repository.toggleWhitelist(item.username, item.isWhitelisted)
            val msg = if (item.isWhitelisted) {
                "@${item.username} beyaz listeden çıkarıldı."
            } else {
                "@${item.username} beyaz listeye eklendi."
            }
            _uiState.update { it.copy(statusMessage = msg, isStatusError = false) }
        }
    }

    fun addManualWhitelist(username: String) {
        viewModelScope.launch {
            repository.addUsernameToWhitelist(username)
            val clean = username.trim().removePrefix("@").lowercase(Locale.ROOT)
            if (clean.matches(Regex("^[a-z0-9._]{1,30}$"))) {
                _uiState.update { it.copy(statusMessage = "@$clean beyaz listeye eklendi.", isStatusError = false) }
            } else {
                _uiState.update { it.copy(statusMessage = "Geçerli bir Instagram kullanıcı adı girin.", isStatusError = true) }
            }
        }
    }

    fun removeWhitelistUsername(username: String) {
        viewModelScope.launch {
            repository.removeUsernameFromWhitelist(username)
            _uiState.update { it.copy(statusMessage = "@$username beyaz listeden çıkarıldı.", isStatusError = false) }
        }
    }

    // ---- Automation & Live Scan Sync ----

    fun updateAutomationSettings(settings: AutomationSettings) {
        repository.saveAutomationSettings(settings)
        _automationSettings.value = settings
    }

    fun applyPreset(preset: AutomationPreset) {
        val current = _automationSettings.value
        val updated = if (preset == AutomationPreset.CUSTOM) {
            current.copy(preset = AutomationPreset.CUSTOM)
        } else {
            current.copy(
                preset = preset,
                minDelaySec = preset.minDelaySec,
                maxDelaySec = preset.maxDelaySec,
                sessionLimit = preset.sessionLimit,
                dailyLimit = preset.dailyLimit,
                autoBreakEnabled = preset.autoBreakEnabled,
                breakEveryN = preset.breakEveryN,
                breakDurationSec = preset.breakDurationSec
            )
        }
        updateAutomationSettings(updated)
    }

    private fun refreshDayKey() {
        val current = repository.todayKey()
        if (_todayKey.value != current) {
            _todayKey.value = current
        }
    }

    fun markAutomationStarted(mode: AutomationMode) {
        refreshDayKey()
        _automationRuntime.value = AutomationRuntimeState(
            isRunning = true,
            isPaused = false,
            isOnBreak = false,
            comboPhase = if (mode == AutomationMode.COMBO) "Hikayeler" else "",
            activeMode = mode,
            sessionLikes = 0,
            sessionFeedLikes = 0,
            sessionStoryLikes = 0,
            sessionFollows = 0,
            sessionSkipped = 0,
            statusText = when (mode) {
                AutomationMode.STORIES -> "Instagram açılıyor ve hikayeler başlatılıyor…"
                AutomationMode.COMBO -> "Kombine mod: Hikayeler başlatılıyor…"
                AutomationMode.PROFILE_FOLLOW -> "Profil açılıyor ve takip başlatılıyor…"
                AutomationMode.FEED -> "Instagram ana sayfasına geçiliyor…"
            },
            nextActionSeconds = 0,
            limitWarning = null
        )
    }

    fun markAutomationPaused(paused: Boolean) {
        _automationRuntime.update {
            it.copy(
                isPaused = paused,
                statusText = if (paused) "Duraklatıldı" else "Devam ediliyor…"
            )
        }
    }

    fun markAutomationStopped(reason: String = "Durduruldu") {
        _automationRuntime.update {
            it.copy(
                isRunning = false,
                isPaused = false,
                isOnBreak = false,
                comboPhase = "",
                nextActionSeconds = 0,
                statusText = reason
            )
        }
    }

    fun handleAutomationEventJson(jsonPayload: String) {
        try {
            refreshDayKey()
            val obj = JSONObject(jsonPayload)
            val rawType = obj.optString("type").trim()
            val username = obj.optString("username").trim()
            val detail = obj.optString("detail").trim()
            val current = _automationRuntime.value
            val sessionLikes = obj.optInt("sessionLikes", current.sessionLikes)
            val sessionFeedLikes = obj.optInt("sessionFeedLikes", current.sessionFeedLikes)
            val sessionStoryLikes = obj.optInt("sessionStoryLikes", current.sessionStoryLikes)
            val sessionFollows = obj.optInt("sessionFollows", current.sessionFollows)
            val sessionSkipped = obj.optInt("sessionSkipped", current.sessionSkipped)
            val nextSeconds = obj.optInt("nextSeconds", 0)

            val isBreakText = detail.contains("Akıllı mola", ignoreCase = true)

            if (rawType == "TICK") {
                _automationRuntime.update {
                    it.copy(
                        isOnBreak = isBreakText,
                        sessionLikes = sessionLikes,
                        sessionFeedLikes = sessionFeedLikes,
                        sessionStoryLikes = sessionStoryLikes,
                        sessionFollows = sessionFollows,
                        sessionSkipped = sessionSkipped,
                        nextActionSeconds = nextSeconds,
                        statusText = detail.ifBlank { it.statusText }
                    )
                }
                return
            }

            if (rawType == "COMBO_NEXT_FEED") {
                _automationRuntime.update {
                    it.copy(
                        isOnBreak = false,
                        comboPhase = "Gönderiler",
                        sessionLikes = sessionLikes,
                        sessionFeedLikes = sessionFeedLikes,
                        sessionStoryLikes = sessionStoryLikes,
                        sessionFollows = sessionFollows,
                        sessionSkipped = sessionSkipped,
                        statusText = detail.ifBlank { "Ana sayfa gönderilerine geçiliyor…" }
                    )
                }
                return
            }

            val eventType = AutomationEventType.entries.firstOrNull { it.name == rawType }
                ?: AutomationEventType.INFO

            val stopsRunner = eventType == AutomationEventType.LIMIT_REACHED ||
                eventType == AutomationEventType.BLOCKED ||
                eventType == AutomationEventType.ERROR ||
                (eventType == AutomationEventType.INFO && (
                    detail.contains("Otomasyon durduruldu") ||
                        detail.contains("başka hikaye kalmadı") ||
                        detail.contains("yeni hesap kalmadı")
                    ))

            val bumpedLikes = if (eventType == AutomationEventType.FEED_LIKE || eventType == AutomationEventType.STORY_LIKE) {
                maxOf(sessionLikes, current.sessionLikes + 1)
            } else {
                sessionLikes
            }
            val bumpedFeed = if (eventType == AutomationEventType.FEED_LIKE) {
                maxOf(sessionFeedLikes, current.sessionFeedLikes + 1)
            } else {
                sessionFeedLikes
            }
            val bumpedStory = if (eventType == AutomationEventType.STORY_LIKE) {
                maxOf(sessionStoryLikes, current.sessionStoryLikes + 1)
            } else {
                sessionStoryLikes
            }
            val bumpedFollows = if (eventType == AutomationEventType.FOLLOW) {
                maxOf(sessionFollows, current.sessionFollows + 1)
            } else {
                sessionFollows
            }

            _automationRuntime.update {
                it.copy(
                    isRunning = if (stopsRunner) false else it.isRunning,
                    isPaused = if (stopsRunner) false else it.isPaused,
                    isOnBreak = if (stopsRunner) false else isBreakText,
                    comboPhase = if (stopsRunner) "" else it.comboPhase,
                    sessionLikes = bumpedLikes,
                    sessionFeedLikes = bumpedFeed,
                    sessionStoryLikes = bumpedStory,
                    sessionFollows = bumpedFollows,
                    sessionSkipped = sessionSkipped,
                    nextActionSeconds = if (stopsRunner) 0 else nextSeconds,
                    statusText = detail.ifBlank { it.statusText },
                    limitWarning = if (eventType == AutomationEventType.LIMIT_REACHED || eventType == AutomationEventType.BLOCKED) {
                        detail
                    } else {
                        it.limitWarning
                    }
                )
            }

            if (stopsRunner && detail.isNotBlank()) {
                _uiState.update {
                    it.copy(
                        statusMessage = detail,
                        isStatusError = eventType == AutomationEventType.BLOCKED || eventType == AutomationEventType.ERROR
                    )
                }
            }

            // Persist meaningful events into Room + persistent counters
            if (eventType != AutomationEventType.INFO || detail.contains("durduruldu") || detail.contains("başlatıldı")) {
                viewModelScope.launch {
                    repository.recordAutomationLog(eventType, username, detail)
                    if (
                        eventType == AutomationEventType.FEED_LIKE ||
                        eventType == AutomationEventType.STORY_LIKE ||
                        eventType == AutomationEventType.FOLLOW
                    ) {
                        _statsRevision.update { it + 1 }
                    }
                }
            }
        } catch (_: Exception) {
            // Ignore malformed JS bridge events
        }
    }

    fun clearAutomationLogs() {
        viewModelScope.launch {
            repository.clearAutomationLogs()
            _uiState.update { it.copy(statusMessage = "Otomasyon günlüğü temizlendi.", isStatusError = false) }
        }
    }

    fun saveLiveScanFromWebView(rawJson: String) {
        viewModelScope.launch {
            val saved = repository.saveLiveScanJson(rawJson)
            if (saved != null) {
                val (newId, count) = saved
                _uiState.update {
                    it.copy(
                        selectedSnapshotId = newId,
                        statusMessage = "Canlı tarama kaydedildi ($count takip etmeyen).",
                        isStatusError = false
                    )
                }
            }
        }
    }

    fun openSnapshot(snapshotId: Long) {
        _uiState.update {
            it.copy(
                selectedSnapshotId = snapshotId,
                selectedDestination = AppDestination.LIVE
            )
        }
    }

    fun deleteSnapshot(snapshotId: Long) {
        viewModelScope.launch {
            repository.deleteSnapshot(snapshotId)
            _uiState.update {
                val nextSelected = if (it.selectedSnapshotId == snapshotId) null else it.selectedSnapshotId
                it.copy(
                    selectedSnapshotId = nextSelected,
                    statusMessage = "Analiz kaydı silindi.",
                    isStatusError = false
                )
            }
        }
    }

    fun clearAllSnapshots() {
        viewModelScope.launch {
            repository.clearAllSnapshots()
            _uiState.update {
                it.copy(
                    selectedSnapshotId = null,
                    statusMessage = "Tüm analiz geçmişi temizlendi.",
                    isStatusError = false
                )
            }
        }
    }

    fun buildCurrentCsv(): String {
        val label = _uiState.value.selectedFilter.label
        return InstagramExportParser.buildCsv(displayedAccounts.value, label)
    }

    fun buildAutomationLogsCsv(): String {
        return repository.buildAutomationLogsCsv(automationLogs.value)
    }

    // ---- Script Lab (port of attached build_83d09c27.js) ----

    fun updateScriptName(name: String) {
        _scriptState.update { it.copy(scriptName = name) }
    }

    fun updateScriptCode(code: String) {
        _scriptState.update { state ->
            val output = if (code.isBlank()) null else BuildScriptProcessor.processScript(code)
            val updated = state.copy(rawCode = code, buildOutput = output)
            updated.copy(validationResults = computeValidations(updated))
        }
    }

    fun toggleValidatorExpanded() {
        _scriptState.update { it.copy(isValidatorExpanded = !it.isValidatorExpanded) }
    }

    fun updateChangelogJson(text: String) {
        _scriptState.update { state ->
            val updated = state.copy(changelogJson = text)
            updated.copy(validationResults = computeValidations(updated))
        }
    }

    fun updatePackageJson(text: String) {
        _scriptState.update { state ->
            val updated = state.copy(packageJson = text)
            updated.copy(validationResults = computeValidations(updated))
        }
    }

    fun updateManifestJson(text: String) {
        _scriptState.update { state ->
            val updated = state.copy(manifestJson = text)
            updated.copy(validationResults = computeValidations(updated))
        }
    }

    fun updateSponsorsJson(text: String) {
        _scriptState.update { state ->
            val updated = state.copy(sponsorsJson = text)
            updated.copy(validationResults = computeValidations(updated))
        }
    }

    fun loadBundledScriptIfEmpty() {
        if (_scriptState.value.bundledOutput != null) return
        viewModelScope.launch {
            val bundled = withContext(Dispatchers.IO) {
                runCatching {
                    val text = getApplication<Application>().assets
                        .open("instagram_unfollower.js")
                        .bufferedReader(Charsets.UTF_8)
                        .use { it.readText() }
                    BuildScriptProcessor.processScript(text)
                }.getOrNull()
            }
            if (bundled != null) {
                _scriptState.update { it.copy(bundledOutput = bundled) }
            }
        }
    }

    fun importScriptFile(uri: Uri) {
        viewModelScope.launch {
            val (name, text) = repository.readUriAsText(uri)
            if (text == null) {
                _uiState.update { it.copy(statusMessage = "Dosya okunamadı.", isStatusError = true) }
                return@launch
            }
            val lower = (name ?: "").lowercase(Locale.ROOT)
            when {
                lower.contains("changelog") -> {
                    updateChangelogJson(text)
                    _scriptState.update { it.copy(isValidatorExpanded = true) }
                }
                lower.contains("package") -> {
                    updatePackageJson(text)
                    _scriptState.update { it.copy(isValidatorExpanded = true) }
                }
                lower.contains("manifest") -> {
                    updateManifestJson(text)
                    _scriptState.update { it.copy(isValidatorExpanded = true) }
                }
                lower.contains("sponsor") -> {
                    updateSponsorsJson(text)
                    _scriptState.update { it.copy(isValidatorExpanded = true) }
                }
                else -> {
                    _scriptState.update { state ->
                        val output = BuildScriptProcessor.processScript(text)
                        val updated = state.copy(
                            scriptName = name ?: state.scriptName,
                            rawCode = text,
                            buildOutput = output
                        )
                        updated.copy(validationResults = computeValidations(updated))
                    }
                }
            }
            _uiState.update {
                it.copy(
                    statusMessage = "\"${name ?: "dosya"}\" işlendi.",
                    isStatusError = false
                )
            }
        }
    }

    fun saveCurrentScript() {
        val current = _scriptState.value
        if (current.rawCode.isBlank()) {
            _uiState.update { it.copy(statusMessage = "Kaydetmek için önce JS kodu ekleyin.", isStatusError = true) }
            return
        }
        viewModelScope.launch {
            repository.saveScript(current.scriptName, current.rawCode)
            _uiState.update { it.copy(statusMessage = "Betik yerel arşive kaydedildi.", isStatusError = false) }
        }
    }

    fun loadSavedScript(script: SavedScriptEntity) {
        _scriptState.update { state ->
            val output = BuildScriptProcessor.processScript(script.rawCode)
            val updated = state.copy(
                scriptName = script.name,
                rawCode = script.rawCode,
                buildOutput = output
            )
            updated.copy(validationResults = computeValidations(updated))
        }
        _uiState.update { it.copy(statusMessage = "\"${script.name}\" yüklendi.", isStatusError = false) }
    }

    fun deleteSavedScript(script: SavedScriptEntity) {
        viewModelScope.launch {
            repository.deleteScript(script)
            _uiState.update { it.copy(statusMessage = "Kayıtlı betik silindi.", isStatusError = false) }
        }
    }

    private fun computeValidations(state: ScriptLabState): List<ValidationCheckResult> {
        val results = mutableListOf<ValidationCheckResult>()
        val hasAnyJson = state.changelogJson.isNotBlank() ||
            state.packageJson.isNotBlank() ||
            state.manifestJson.isNotBlank() ||
            state.sponsorsJson.isNotBlank()
        if (!hasAnyJson) return emptyList()

        val (changelogResult, latestVersion) = if (state.changelogJson.isNotBlank()) {
            BuildScriptProcessor.validateChangelog(state.changelogJson)
        } else {
            null to null
        }
        if (changelogResult != null) results.add(changelogResult)

        results.addAll(
            BuildScriptProcessor.validateVersionSync(
                panelVersion = state.buildOutput?.detectedVersion,
                packageJsonText = state.packageJson,
                manifestJsonText = state.manifestJson,
                changelogLatest = latestVersion
            )
        )

        if (state.sponsorsJson.isNotBlank()) {
            results.add(BuildScriptProcessor.validateSponsors(state.sponsorsJson))
        }

        return results
    }
}
