package com.example.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.billing.BillingManager
import com.example.billing.BillingUiState
import com.example.data.local.SavedScriptEntity
import com.example.data.model.AccountItem
import com.example.data.model.AccountProfile
import com.example.data.model.AccountRelation
import com.example.data.model.AchievementBadge
import com.example.data.model.AdvancedAnalyticsSnapshot
import com.example.data.model.AppHubSection
import com.example.data.model.AppLanguage
import com.example.data.model.AppLockSettings
import com.example.data.model.AutomationEventType
import com.example.data.model.AutomationLogItem
import com.example.data.model.AutomationMode
import com.example.data.model.AutomationPreset
import com.example.data.model.AutomationRuleSettings
import com.example.data.model.AutomationRuntimeState
import com.example.data.model.AutomationSettings
import com.example.data.model.AutomationTemplate
import com.example.data.model.ContentCalendarItem
import com.example.data.model.ContentPostType
import com.example.data.model.DailyActivityPoint
import com.example.data.model.FilterTab
import com.example.data.model.GridPlannerSlot
import com.example.data.model.ImportResult
import com.example.data.model.ParsedAccount
import com.example.data.model.ProFeatureKey
import com.example.data.model.RecentUnfollowedEntry
import com.example.data.model.ReminderSettings
import com.example.data.model.ReportCardData
import com.example.data.model.SavedHashtagFolder
import com.example.data.model.SnapshotDiffResult
import com.example.data.model.SnapshotUiSummary
import com.example.data.model.SortOrder
import com.example.data.model.ThemeMode
import com.example.data.model.ThemePalette
import com.example.data.model.WarmupPlanState
import com.example.data.model.computeSafetyScore
import com.example.data.parser.BuildScriptProcessor
import com.example.data.parser.InstagramExportParser
import com.example.data.parser.ScriptBuildOutput
import com.example.data.parser.ValidationCheckResult
import com.example.data.repository.ActiveScriptInfo
import com.example.data.repository.ScriptOverrideStore
import com.example.data.repository.TakipRepository
import com.example.data.repository.V3Store
import com.example.data.model.DetectedMediaItem
import com.example.data.model.DetectedMediaType
import com.example.data.model.DownloadedMediaRecord
import com.example.data.model.GrowthCampaign
import com.example.data.model.GrowthCampaignType
import com.example.data.model.DeviceSpeedSnapshot
import com.example.data.model.PowerToolTab
import com.example.data.model.QuickContentNote
import com.example.data.repository.V4Store
import com.example.util.MediaDownloadManager
import com.example.util.PerformanceOptimizer
import com.example.notifications.ReminderScheduler
import com.example.widget.TakipStatsWidgetProvider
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
    private val v3Store = V3Store(application)
    private val v4Store = V4Store(application)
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

    // ---- v3.0 StateFlows ----
    private val _language = MutableStateFlow(v3Store.loadLanguage())
    val language: StateFlow<AppLanguage> = _language.asStateFlow()

    private val _appLock = MutableStateFlow(v3Store.loadAppLock())
    val appLock: StateFlow<AppLockSettings> = _appLock.asStateFlow()

    private val _isAppLocked = MutableStateFlow(_appLock.value.isEnabled)
    val isAppLocked: StateFlow<Boolean> = _isAppLocked.asStateFlow()

    private val _profiles = MutableStateFlow(v3Store.loadProfiles())
    val profiles: StateFlow<List<AccountProfile>> = _profiles.asStateFlow()

    private val _activeProfileId = MutableStateFlow(v3Store.loadActiveProfileId())
    val activeProfileId: StateFlow<String> = _activeProfileId.asStateFlow()

    private val _hashtagFolders = MutableStateFlow(v3Store.loadHashtagFolders())
    val hashtagFolders: StateFlow<List<SavedHashtagFolder>> = _hashtagFolders.asStateFlow()

    private val _templates = MutableStateFlow(v3Store.loadTemplates())
    val templates: StateFlow<List<AutomationTemplate>> = _templates.asStateFlow()

    private val _calendarItems = MutableStateFlow(v3Store.loadCalendarItems())
    val calendarItems: StateFlow<List<ContentCalendarItem>> = _calendarItems.asStateFlow()

    private val _warmupPlan = MutableStateFlow(v3Store.loadWarmupPlan())
    val warmupPlan: StateFlow<WarmupPlanState> = _warmupPlan.asStateFlow()

    private val _recentUnfollowed = MutableStateFlow(v3Store.loadRecentUnfollowed())
    val recentUnfollowed: StateFlow<List<RecentUnfollowedEntry>> = _recentUnfollowed.asStateFlow()

    private val _reminder = MutableStateFlow(v3Store.loadReminder())
    val reminder: StateFlow<ReminderSettings> = _reminder.asStateFlow()

    private val _gridSlots = MutableStateFlow(v3Store.loadGridSlots())
    val gridSlots: StateFlow<List<GridPlannerSlot>> = _gridSlots.asStateFlow()

    private val _diffResult = MutableStateFlow<SnapshotDiffResult?>(null)
    val diffResult: StateFlow<SnapshotDiffResult?> = _diffResult.asStateFlow()

    // ---- v4.0 StateFlows (Media Downloader & Quick Creator Notes) ----
    private val _mediaRecords = MutableStateFlow(v4Store.loadMediaRecords())
    val mediaRecords: StateFlow<List<DownloadedMediaRecord>> = _mediaRecords.asStateFlow()

    private val _detectedMedia = MutableStateFlow<List<DetectedMediaItem>>(emptyList())
    val detectedMedia: StateFlow<List<DetectedMediaItem>> = _detectedMedia.asStateFlow()

    private val _showCapturedMediaSheet = MutableStateFlow(false)
    val showCapturedMediaSheet: StateFlow<Boolean> = _showCapturedMediaSheet.asStateFlow()

    private val _isDownloadingMedia = MutableStateFlow(false)
    val isDownloadingMedia: StateFlow<Boolean> = _isDownloadingMedia.asStateFlow()

    private val _mediaDownloadProgress = MutableStateFlow(0)
    val mediaDownloadProgress: StateFlow<Int> = _mediaDownloadProgress.asStateFlow()

    private val _mediaDownloadStatus = MutableStateFlow("")
    val mediaDownloadStatus: StateFlow<String> = _mediaDownloadStatus.asStateFlow()

    private val _quickNotes = MutableStateFlow(v4Store.loadNotes())
    val quickNotes: StateFlow<List<QuickContentNote>> = _quickNotes.asStateFlow()

    // ---- v5.0 Unfollower Tracker StateFlows ----
    private val _dailyUnfollowCount = MutableStateFlow(v4Store.loadDailyUnfollowCount())
    val dailyUnfollowCount: StateFlow<Int> = _dailyUnfollowCount.asStateFlow()

    private val _dailyUnfollowLimit = MutableStateFlow(v4Store.loadDailyUnfollowLimit())
    val dailyUnfollowLimit: StateFlow<Int> = _dailyUnfollowLimit.asStateFlow()

    private val _unfollowedDoneSet = MutableStateFlow(v4Store.loadUnfollowedDoneSet())
    val unfollowedDoneSet: StateFlow<Set<String>> = _unfollowedDoneSet.asStateFlow()

    private val _accountNotes = MutableStateFlow(v4Store.loadAccountNotes())
    val accountNotes: StateFlow<Map<String, String>> = _accountNotes.asStateFlow()

    private val _startQueueOnOpen = MutableStateFlow(false)
    val startQueueOnOpen: StateFlow<Boolean> = _startQueueOnOpen.asStateFlow()

    // ---- v6.0 Follower Growth Suite StateFlows ----
    private val _growthCampaigns = MutableStateFlow(v4Store.loadGrowthCampaigns())
    val growthCampaigns: StateFlow<List<GrowthCampaign>> = _growthCampaigns.asStateFlow()

    private val _completedMissionIds = MutableStateFlow(v4Store.loadCompletedMissionIdsToday())
    val completedMissionIds: StateFlow<Set<String>> = _completedMissionIds.asStateFlow()

    // ---- v8.0 Power Tools & Speed Optimizer StateFlows ----
    private val _activePowerTab = MutableStateFlow(PowerToolTab.SPEED)
    val activePowerTab: StateFlow<PowerToolTab> = _activePowerTab.asStateFlow()

    private val _speedSnapshot = MutableStateFlow(DeviceSpeedSnapshot())
    val speedSnapshot: StateFlow<DeviceSpeedSnapshot> = _speedSnapshot.asStateFlow()

    private val _isBoostingSpeed = MutableStateFlow(false)
    val isBoostingSpeed: StateFlow<Boolean> = _isBoostingSpeed.asStateFlow()

    private val _lastFreedBytesText = MutableStateFlow("")
    val lastFreedBytesText: StateFlow<String> = _lastFreedBytesText.asStateFlow()

    private val _checkedAuditIds = MutableStateFlow(v4Store.loadAuditCheckedIds())
    val checkedAuditIds: StateFlow<Set<String>> = _checkedAuditIds.asStateFlow()

    // ---- Integrated Instagram Login Sheet State (NEVER stores password) ----
    private val _showInstagramLoginSheet = MutableStateFlow(false)
    val showInstagramLoginSheet: StateFlow<Boolean> = _showInstagramLoginSheet.asStateFlow()

    private val _rememberedInstagramUsername = MutableStateFlow(v4Store.loadRememberedInstagramUsername())
    val rememberedInstagramUsername: StateFlow<String> = _rememberedInstagramUsername.asStateFlow()

    private val _isSubmittingLogin = MutableStateFlow(false)
    val isSubmittingLogin: StateFlow<Boolean> = _isSubmittingLogin.asStateFlow()

    private val _loginStatusMessage = MutableStateFlow("")
    val loginStatusMessage: StateFlow<String> = _loginStatusMessage.asStateFlow()

    private val _loginStatusIsError = MutableStateFlow(false)
    val loginStatusIsError: StateFlow<Boolean> = _loginStatusIsError.asStateFlow()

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

    val achievements: StateFlow<List<AchievementBadge>> = combine(
        snapshots,
        totalLikeCount,
        totalFollowCount,
        advancedAnalytics,
        combine(_automationSettings, whitelist, _calendarItems, _hashtagFolders) { s, wl, cal, hf ->
            listOf(computeSafetyScore(s).score, wl.size, cal.size, hf.size)
        }
    ) { snaps, likes, follows, adv, extras ->
        v3Store.computeAchievements(
            snapshotsCount = snaps.size,
            totalLikes = likes,
            totalFollows = follows,
            streakDays = adv.currentStreakDays,
            safetyScore = extras[0],
            whitelistSize = extras[1],
            calendarCount = extras[2],
            foldersCount = extras[3]
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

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
        if (section == AppHubSection.POWER_TOOLS) refreshSpeedMetrics()
        _showProHub.value = true
    }

    fun selectProHubSection(section: AppHubSection) {
        _proHubSection.value = section
        if (section == AppHubSection.POWER_TOOLS) refreshSpeedMetrics()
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
        v3Store.markBackupCreated()
        return repository.buildFullBackupJson(
            settings = _automationSettings.value,
            rules = _rules.value,
            whitelist = whitelist.value,
            snapshots = snapshots.value,
            logs = automationLogs.value
        )
    }

    fun importBackupJsonFromUri(uri: Uri) {
        viewModelScope.launch {
            val (_, text) = repository.readUriAsText(uri)
            if (text.isNullOrBlank()) {
                showToast("Yedek dosyası okunamadı.", true)
                return@launch
            }
            val result = repository.importFullBackupJson(text)
            result.onSuccess { msg ->
                _automationSettings.value = repository.loadAutomationSettings()
                _rules.value = repository.loadAutomationRules()
                _statsRevision.update { it + 1 }
                showToast(msg, false)
            }.onFailure { err ->
                showToast(err.message ?: "Geçersiz yedek dosyası.", true)
            }
        }
    }

    // ---- v3.0 Feature Actions ----

    fun setLanguage(lang: AppLanguage) {
        v3Store.saveLanguage(lang)
        _language.value = lang
        showToast(if (lang == AppLanguage.EN) "Language switched to English" else "Dil Türkçe olarak ayarlandı", false)
    }

    fun toggleLanguage() {
        setLanguage(if (_language.value == AppLanguage.TR) AppLanguage.EN else AppLanguage.TR)
    }

    fun configureAppLockPin(pin: String) {
        if (pin.length != 4) return
        val next = _appLock.value.copy(isEnabled = true, pinHash = v3Store.hashPin(pin))
        v3Store.saveAppLock(next)
        _appLock.value = next
        showToast("Uygulama kilidi etkinleştirildi.", false)
    }

    fun updateAppLock(settings: AppLockSettings) {
        v3Store.saveAppLock(settings)
        _appLock.value = settings
        if (!settings.isEnabled) _isAppLocked.value = false
    }

    fun verifyPin(pin: String): Boolean {
        val stored = _appLock.value.pinHash
        return stored.isNotBlank() && stored == v3Store.hashPin(pin)
    }

    fun unlockApp() {
        _isAppLocked.value = false
    }

    fun lockIfEnabledOnBackground() {
        if (_appLock.value.isEnabled && _appLock.value.lockOnBackground && isProActive.value) {
            _isAppLocked.value = true
        }
    }

    fun activeProfile(): AccountProfile =
        _profiles.value.firstOrNull { it.id == _activeProfileId.value }
            ?: _profiles.value.first()

    fun selectProfile(id: String) {
        v3Store.saveActiveProfileId(id)
        _activeProfileId.value = id
        refreshHomeWidget()
        val p = activeProfile()
        showToast("Aktif profil: ${p.name} (@${p.handle})", false)
    }

    fun addProfile(name: String, handle: String, dailyGoal: Int) {
        val cleanHandle = handle.trim().removePrefix("@").ifBlank { "hesap" }
        val newProfile = AccountProfile(name = name.trim(), handle = cleanHandle, dailyGoal = dailyGoal)
        val updated = _profiles.value + newProfile
        v3Store.saveProfiles(updated)
        _profiles.value = updated
        selectProfile(newProfile.id)
    }

    fun deleteProfile(id: String) {
        if (_profiles.value.size <= 1) return
        val updated = _profiles.value.filterNot { it.id == id }
        v3Store.saveProfiles(updated)
        _profiles.value = updated
        if (_activeProfileId.value == id) {
            selectProfile(updated.first().id)
        }
    }

    fun computeDiff(older: SnapshotUiSummary, newer: SnapshotUiSummary) {
        viewModelScope.launch {
            _diffResult.value = repository.computeSnapshotDiff(older, newer)
        }
    }

    fun recordOpenedProfile(username: String) {
        _recentUnfollowed.value = v3Store.recordRecentUnfollowed(username)
    }

    fun markAccountUnfollowed(username: String) {
        val key = username.trim().removePrefix("@").lowercase(Locale.ROOT)
        if (key.isEmpty()) return
        val updated = _unfollowedDoneSet.value + key
        if (updated.size != _unfollowedDoneSet.value.size) {
            _unfollowedDoneSet.value = updated
            v4Store.saveUnfollowedDoneSet(updated)
            _dailyUnfollowCount.value = v4Store.incrementDailyUnfollowCount()
        }
        _recentUnfollowed.value = v3Store.recordRecentUnfollowed(key)
    }

    fun unmarkAccountUnfollowed(username: String) {
        val key = username.trim().removePrefix("@").lowercase(Locale.ROOT)
        val updated = _unfollowedDoneSet.value - key
        _unfollowedDoneSet.value = updated
        v4Store.saveUnfollowedDoneSet(updated)
    }

    fun resetUnfollowedDoneToday() {
        _unfollowedDoneSet.value = emptySet()
        v4Store.saveUnfollowedDoneSet(emptySet())
        v4Store.resetDailyUnfollowCount()
        _dailyUnfollowCount.value = 0
        showToast("Günlük bırakma sayacı sıfırlandı.", false)
    }

    fun updateDailyUnfollowLimit(limit: Int) {
        val maxAllowed = if (isProActive.value) 60 else 20
        val clamped = limit.coerceIn(5, maxAllowed)
        if (!isProActive.value && limit > 20) {
            openPaywall(ProFeatureKey.UNFOLLOW_QUEUE)
            return
        }
        _dailyUnfollowLimit.value = clamped
        v4Store.saveDailyUnfollowLimit(clamped)
        showToast("Günlük güvenli bırakma hedefi: $clamped", false)
    }

    fun setAccountNote(username: String, note: String) {
        val key = username.trim().removePrefix("@").lowercase(Locale.ROOT)
        if (key.isEmpty()) return
        val trimmed = note.trim().take(80)
        val updated = if (trimmed.isEmpty()) {
            _accountNotes.value - key
        } else {
            _accountNotes.value + (key to trimmed)
        }
        _accountNotes.value = updated
        v4Store.saveAccountNotes(updated)
        showToast(if (trimmed.isEmpty()) "Hesap notu silindi." else "Not kaydedildi: @$key", false)
    }

    fun consumeStartQueueOnOpen() {
        _startQueueOnOpen.value = false
    }

    // ---- v8.0 Power Tools & Real Speed Optimizer Actions ----
    fun selectPowerTab(tab: PowerToolTab) {
        _activePowerTab.value = tab
        if (tab == PowerToolTab.SPEED) {
            refreshSpeedMetrics()
        }
    }

    fun refreshSpeedMetrics() {
        viewModelScope.launch {
            _speedSnapshot.value = PerformanceOptimizer.inspectDevice(getApplication())
        }
    }

    fun boostAppSpeed() {
        if (_isBoostingSpeed.value) return
        viewModelScope.launch {
            _isBoostingSpeed.value = true
            val freed = PerformanceOptimizer.clearCachesSafely(getApplication())
            _speedSnapshot.value = PerformanceOptimizer.inspectDevice(getApplication())
            _isBoostingSpeed.value = false
            val text = if (freed > 0L) {
                "Önbellek temizlendi · ${MediaDownloadManager.formatBytes(freed)} yer açıldı."
            } else {
                "Uygulama zaten maksimum hızda · Bellek optimize edildi."
            }
            _lastFreedBytesText.value = text
            showToast(text, false)
        }
    }

    fun toggleAuditCheck(id: String) {
        val next = _checkedAuditIds.value.toMutableSet().apply {
            if (!add(id)) remove(id)
        }
        _checkedAuditIds.value = next
        v4Store.saveAuditCheckedIds(next)
    }

    fun resetAuditChecks() {
        _checkedAuditIds.value = emptySet()
        v4Store.saveAuditCheckedIds(emptySet())
        showToast("Kontrol listesi sıfırlandı.", false)
    }

    // ---- Integrated Instagram Login Sheet Actions ----
    fun openInstagramLoginSheet() {
        _loginStatusMessage.value = ""
        _loginStatusIsError.value = false
        _isSubmittingLogin.value = false
        _showInstagramLoginSheet.value = true
    }

    fun closeInstagramLoginSheet() {
        _isSubmittingLogin.value = false
        _loginStatusMessage.value = ""
        _loginStatusIsError.value = false
        _showInstagramLoginSheet.value = false
    }

    fun setRememberedInstagramUsername(username: String, remember: Boolean) {
        val toSave = if (remember) username.trim() else ""
        v4Store.saveRememberedInstagramUsername(toSave)
        _rememberedInstagramUsername.value = toSave
    }

    fun updateLoginFlowStatus(submitting: Boolean, message: String, isError: Boolean) {
        _isSubmittingLogin.value = submitting
        _loginStatusMessage.value = message
        _loginStatusIsError.value = isError
    }

    // ---- v6.0 Follower Growth Suite Actions ----
    fun addGrowthCampaign(target: String, type: GrowthCampaignType, dailyGoal: Int, note: String) {
        val clean = target.trim().removePrefix("@").removePrefix("#")
        if (clean.isEmpty()) return
        if (!isProActive.value && _growthCampaigns.value.size >= 2) {
            openPaywall(ProFeatureKey.GROWTH_SUITE)
            return
        }
        val item = GrowthCampaign(
            target = clean,
            type = type,
            dailyGoal = dailyGoal.coerceIn(5, if (isProActive.value) 45 else 20),
            note = note.trim()
        )
        val updated = listOf(item) + _growthCampaigns.value
        _growthCampaigns.value = updated
        v4Store.saveGrowthCampaigns(updated)
        showToast("Büyüme kampanyası eklendi: ${if (type == GrowthCampaignType.TARGET_ACCOUNT) "@" else "#"}$clean", false)
    }

    fun toggleGrowthCampaignActive(id: String) {
        val updated = _growthCampaigns.value.map {
            if (it.id == id) it.copy(isActive = !it.isActive) else it
        }
        _growthCampaigns.value = updated
        v4Store.saveGrowthCampaigns(updated)
    }

    fun deleteGrowthCampaign(id: String) {
        val updated = _growthCampaigns.value.filterNot { it.id == id }
        _growthCampaigns.value = updated
        v4Store.saveGrowthCampaigns(updated)
    }

    fun toggleGrowthMission(missionId: String) {
        val current = _completedMissionIds.value
        val updated = if (current.contains(missionId)) current - missionId else current + missionId
        _completedMissionIds.value = updated
        v4Store.saveCompletedMissionIdsToday(updated)
    }

    fun launchGrowthCampaignInAutomation(campaign: GrowthCampaign) {
        val current = _automationSettings.value
        if (campaign.type == GrowthCampaignType.TARGET_ACCOUNT) {
            if (!isProActive.value) {
                openPaywall(ProFeatureKey.PROFILE_FOLLOW)
                return
            }
            updateAutomationSettings(
                current.copy(
                    mode = AutomationMode.PROFILE_FOLLOW,
                    targetUsername = campaign.target,
                    sessionLimit = campaign.dailyGoal.coerceIn(5, 45)
                )
            )
        } else {
            if (!isProActive.value) {
                openPaywall(ProFeatureKey.REELS_EXPLORE_AUTO)
                return
            }
            updateAutomationSettings(
                current.copy(
                    mode = AutomationMode.EXPLORE,
                    targetHashtag = campaign.target,
                    sessionLimit = campaign.dailyGoal.coerceIn(5, 45)
                )
            )
        }
        closeProHub()
        selectDestination(AppDestination.AUTOMATION)
        showToast("Kampanya otomasyona aktarıldı: ${campaign.target}", false)
    }

    fun clearRecentUnfollowed() {
        v3Store.clearRecentUnfollowed()
        _recentUnfollowed.value = emptyList()
    }

    fun updateWarmupPlan(plan: WarmupPlanState) {
        v3Store.saveWarmupPlan(plan)
        _warmupPlan.value = plan
    }

    fun applyWarmupLimit(limit: Int) {
        updateAutomationSettings(_automationSettings.value.copy(dailyLimit = limit.coerceIn(5, 200)))
        showToast("Isınma modu günlük limiti uygulandı: $limit", false)
    }

    fun applyTemplate(tpl: AutomationTemplate) {
        val current = _automationSettings.value
        updateAutomationSettings(
            current.copy(
                mode = tpl.mode,
                sessionLimit = tpl.sessionLimit,
                dailyLimit = tpl.dailyLimit,
                minDelaySec = tpl.minDelaySec,
                maxDelaySec = tpl.maxDelaySec,
                autoBreakEnabled = tpl.autoBreakEnabled,
                breakEveryN = tpl.breakEveryN,
                breakDurationSec = tpl.breakDurationSec
            )
        )
        showToast("\"${tpl.name}\" şablonu uygulandı.", false)
    }

    fun saveCurrentAsTemplate(name: String) {
        val s = _automationSettings.value
        val tpl = AutomationTemplate(
            name = name,
            description = "${s.mode.name} · özel kayıt",
            mode = s.mode,
            sessionLimit = s.sessionLimit,
            dailyLimit = s.dailyLimit,
            minDelaySec = s.minDelaySec,
            maxDelaySec = s.maxDelaySec,
            autoBreakEnabled = s.autoBreakEnabled,
            breakEveryN = s.breakEveryN,
            breakDurationSec = s.breakDurationSec,
            isBuiltIn = false
        )
        val updated = _templates.value + tpl
        v3Store.saveCustomTemplates(updated)
        _templates.value = updated
        showToast("\"$name\" şablonu kaydedildi.", false)
    }

    fun deleteTemplate(id: String) {
        val updated = _templates.value.filterNot { it.id == id && !it.isBuiltIn }
        v3Store.saveCustomTemplates(updated)
        _templates.value = updated
    }

    fun addHashtagFolder(name: String, tags: List<String>) {
        val updated = _hashtagFolders.value + SavedHashtagFolder(name = name, tags = tags)
        v3Store.saveHashtagFolders(updated)
        _hashtagFolders.value = updated
    }

    fun rotateHashtagFolder(id: String) {
        val updated = _hashtagFolders.value.map { f ->
            if (f.id == id) f.copy(tags = f.tags.shuffled(), rotationIndex = f.rotationIndex + 1) else f
        }
        v3Store.saveHashtagFolders(updated)
        _hashtagFolders.value = updated
        showToast("Hashtag sırası karıştırıldı.", false)
    }

    fun deleteHashtagFolder(id: String) {
        val updated = _hashtagFolders.value.filterNot { it.id == id }
        v3Store.saveHashtagFolders(updated)
        _hashtagFolders.value = updated
    }

    fun addCalendarItem(title: String, postType: ContentPostType, dayOfWeek: Int, hour: Int, note: String) {
        val updated = _calendarItems.value + ContentCalendarItem(
            title = title,
            postType = postType,
            dayOfWeek = dayOfWeek,
            hour = hour,
            captionNote = note
        )
        v3Store.saveCalendarItems(updated)
        _calendarItems.value = updated
    }

    fun toggleCalendarDone(id: String) {
        val updated = _calendarItems.value.map { if (it.id == id) it.copy(isDone = !it.isDone) else it }
        v3Store.saveCalendarItems(updated)
        _calendarItems.value = updated
    }

    fun deleteCalendarItem(id: String) {
        val updated = _calendarItems.value.filterNot { it.id == id }
        v3Store.saveCalendarItems(updated)
        _calendarItems.value = updated
    }

    fun updateReminder(settings: ReminderSettings) {
        v3Store.saveReminder(settings)
        _reminder.value = settings
        val ctx = getApplication<Application>()
        if (settings.isEnabled) {
            ReminderScheduler.scheduleDaily(ctx, settings.hour, settings.minute, settings.note)
            showToast(String.format(Locale.US, "Günlük hatırlatıcı kuruldu: %02d:%02d", settings.hour, settings.minute), false)
        } else {
            ReminderScheduler.cancel(ctx)
            showToast("Günlük hatırlatıcı kapatıldı.", false)
        }
    }

    fun importGridPhotos(uris: List<Uri>) {
        viewModelScope.launch {
            _gridSlots.value = v3Store.importGridPhotos(uris, _gridSlots.value)
            showToast("Görseller 9'lu vitrine eklendi.", false)
        }
    }

    fun swapGridSlots(fromIndex: Int, toIndex: Int) {
        _gridSlots.value = v3Store.swapGridSlots(_gridSlots.value, fromIndex, toIndex)
    }

    fun clearGridSlot(index: Int) {
        _gridSlots.value = v3Store.clearGridSlot(_gridSlots.value, index)
    }

    fun refreshHomeWidget(notify: Boolean = false) {
        val profile = activeProfile()
        TakipStatsWidgetProvider.saveAndRefresh(
            context = getApplication(),
            unfollowersCount = snapshots.value.firstOrNull()?.unfollowersCount ?: 0,
            dailyLikes = dailyLikeCount.value,
            dailyFollows = dailyFollowCount.value,
            safetyScore = computeSafetyScore(_automationSettings.value).score,
            profileName = profile.name
        )
        if (notify) {
            showToast("Ana ekran widget'ı güncellendi.", false)
        }
    }

    // ---- v7.0 Media Downloader & Vault Actions ----
    fun handleDetectedMediaJson(rawJson: String) {
        var diagnostic = ""
        val parsed = runCatching {
            val trimmed = rawJson.trim()
            val arr = if (trimmed.startsWith("{")) {
                val root = org.json.JSONObject(trimmed)
                diagnostic = root.optString("diagnostic", "")
                root.optJSONArray("items") ?: org.json.JSONArray()
            } else {
                org.json.JSONArray(trimmed)
            }
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    val url = o.optString("url")
                    if (url.startsWith("http://") || url.startsWith("https://")) {
                        val typeStr = o.optString("type").uppercase(Locale.ROOT)
                        add(
                            DetectedMediaItem(
                                url = url,
                                type = if (typeStr == "VIDEO") DetectedMediaType.VIDEO else DetectedMediaType.IMAGE,
                                author = o.optString("author"),
                                caption = o.optString("caption"),
                                width = o.optInt("width", 0),
                                height = o.optInt("height", 0),
                                isSelected = true,
                                posterUrl = o.optString("posterUrl", ""),
                                sourceLabel = o.optString("sourceLabel", "")
                            )
                        )
                    }
                }
            }
        }.getOrDefault(emptyList())

        _detectedMedia.value = parsed
        _mediaDownloadStatus.value = diagnostic.ifBlank {
            if (parsed.isEmpty()) "Bu sayfada indirilebilir medya bulunamadı." else "${parsed.size} medya yakalandı."
        }
        _showCapturedMediaSheet.value = true
    }

    fun closeCapturedMediaSheet() {
        _showCapturedMediaSheet.value = false
    }

    fun toggleDetectedMediaSelection(id: String) {
        _detectedMedia.update { list ->
            list.map { if (it.id == id) it.copy(isSelected = !it.isSelected) else it }
        }
    }

    fun selectAllDetectedMedia(selected: Boolean) {
        _detectedMedia.update { list -> list.map { it.copy(isSelected = selected) } }
    }

    fun downloadSelectedMedia() {
        val selected = _detectedMedia.value.filter { it.isSelected }
        if (selected.isEmpty() || _isDownloadingMedia.value) return
        executeMediaBatch(selected)
    }

    fun retryFailedMedia() {
        val failed = _detectedMedia.value.filter { it.lastError.isNotBlank() }
        if (failed.isEmpty() || _isDownloadingMedia.value) return
        executeMediaBatch(failed)
    }

    private fun executeMediaBatch(targets: List<DetectedMediaItem>) {
        viewModelScope.launch {
            _isDownloadingMedia.value = true
            _mediaDownloadProgress.value = 0
            var success = 0
            var failed = 0
            var firstError = ""
            val newRecords = mutableListOf<DownloadedMediaRecord>()
            val errorById = mutableMapOf<String, String>()

            targets.forEachIndexed { idx, item ->
                _mediaDownloadStatus.value = "İndiriliyor (${idx + 1}/${targets.size})…"
                val res = MediaDownloadManager.downloadMedia(getApplication(), item) { pct ->
                    val overall = (((idx * 100) + pct) / targets.size).coerceIn(0, 100)
                    _mediaDownloadProgress.value = overall
                }
                res.onSuccess { rec ->
                    success += 1
                    newRecords.add(rec)
                    errorById[item.id] = ""
                }.onFailure { err ->
                    failed += 1
                    val errText = err.message ?: "İndirilemedi"
                    errorById[item.id] = errText
                    if (firstError.isBlank()) firstError = errText
                }
            }

            _detectedMedia.update { list ->
                list.map { item ->
                    val e = errorById[item.id]
                    if (e != null) item.copy(lastError = e) else item
                }
            }

            if (newRecords.isNotEmpty()) {
                val updated = newRecords.reversed() + _mediaRecords.value
                v4Store.saveMediaRecords(updated)
                _mediaRecords.value = updated
            }
            _isDownloadingMedia.value = false
            _mediaDownloadProgress.value = if (success > 0) 100 else 0
            val msg = when {
                failed == 0 -> "$success medya Galeriye kaydedildi."
                success == 0 -> firstError.ifBlank { "Medya indirilemedi." }
                else -> "$success kaydedildi, $failed başarısız ($firstError)"
            }
            _mediaDownloadStatus.value = msg
            showToast(msg, failed > 0 && success == 0)
        }
    }

    fun downloadDirectMediaUrl(url: String, type: DetectedMediaType) {
        if (_isDownloadingMedia.value) return
        val cleaned = MediaDownloadManager.cleanTrackingParams(url.trim())
        viewModelScope.launch {
            _isDownloadingMedia.value = true
            _mediaDownloadProgress.value = 0
            _mediaDownloadStatus.value = "Bağlantıdan indiriliyor…"
            val res = MediaDownloadManager.downloadMedia(
                context = getApplication(),
                item = DetectedMediaItem(url = cleaned, type = type, author = "direct")
            ) { pct ->
                _mediaDownloadProgress.value = pct
            }
            _isDownloadingMedia.value = false
            res.onSuccess { rec ->
                val updated = listOf(rec) + _mediaRecords.value
                v4Store.saveMediaRecords(updated)
                _mediaRecords.value = updated
                _mediaDownloadProgress.value = 100
                _mediaDownloadStatus.value = "Galeriye kaydedildi: ${rec.fileName}"
                showToast("Medya Galeriye kaydedildi.", false)
            }.onFailure { err ->
                val msg = err.message ?: "İndirme başarısız oldu."
                _mediaDownloadStatus.value = msg
                showToast(msg, true)
            }
        }
    }

    fun deleteMediaRecord(record: DownloadedMediaRecord) {
        MediaDownloadManager.deleteRecordMedia(getApplication(), record)
        val updated = _mediaRecords.value.filterNot { it.id == record.id }
        v4Store.saveMediaRecords(updated)
        _mediaRecords.value = updated
        showToast("Medya kaydı silindi.", false)
    }

    fun cleanMissingMediaRecords() {
        val ctx = getApplication<Application>()
        val existing = _mediaRecords.value.filter { MediaDownloadManager.recordExists(ctx, it) }
        val removed = _mediaRecords.value.size - existing.size
        if (removed > 0) {
            v4Store.saveMediaRecords(existing)
            _mediaRecords.value = existing
            showToast("$removed eksik/silinmiş kayıt arşivden temizlendi.", false)
        } else {
            showToast("Tüm arşiv dosyaları sağlam görünüyor.", false)
        }
    }

    fun clearAllMediaRecords() {
        val ctx = getApplication<Application>()
        _mediaRecords.value.forEach { MediaDownloadManager.deleteRecordMedia(ctx, it) }
        v4Store.saveMediaRecords(emptyList())
        _mediaRecords.value = emptyList()
        _mediaDownloadStatus.value = ""
        showToast("İndirilenler arşivi temizlendi.", false)
    }

    fun addQuickNote(title: String, body: String, category: String) {
        val note = QuickContentNote(title = title.trim(), body = body.trim(), category = category)
        val updated = listOf(note) + _quickNotes.value
        v4Store.saveNotes(updated)
        _quickNotes.value = updated
    }

    fun toggleQuickNotePin(id: String) {
        val updated = _quickNotes.value.map { if (it.id == id) it.copy(pinned = !it.pinned) else it }
        v4Store.saveNotes(updated)
        _quickNotes.value = updated
    }

    fun deleteQuickNote(id: String) {
        val updated = _quickNotes.value.filterNot { it.id == id }
        v4Store.saveNotes(updated)
        _quickNotes.value = updated
    }

    fun buildReportCardData(): ReportCardData {
        val profile = activeProfile()
        val adv = advancedAnalytics.value
        return ReportCardData(
            profileName = profile.name,
            handle = profile.handle,
            likes30Days = adv.last30DaysLikes,
            follows30Days = adv.last30DaysFollows,
            streakDays = adv.currentStreakDays,
            latestUnfollowers = snapshots.value.firstOrNull()?.unfollowersCount ?: 0,
            safetyScore = computeSafetyScore(_automationSettings.value).score,
            peakHour = adv.peakHour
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
        _startQueueOnOpen.value = false
        _showScanResultsSheet.value = true
    }

    fun openScanResultsWithFilter(initialFilter: FilterTab, openQueue: Boolean = false) {
        _uiState.update { it.copy(selectedFilter = initialFilter) }
        _startQueueOnOpen.value = openQueue
        _showScanResultsSheet.value = true
    }

    fun closeScanResultsSheet() {
        _startQueueOnOpen.value = false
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
            sessionErrors = 0,
            sessionStartedAtMillis = System.currentTimeMillis(),
            lastStage = "Başlatıldı",
            statusText = when (mode) {
                AutomationMode.STORIES -> "Instagram açılıyor ve hikayeler başlatılıyor…"
                AutomationMode.COMBO -> "Kombine mod: Hikayeler başlatılıyor…"
                AutomationMode.PROFILE_FOLLOW -> "Profil açılıyor ve takip başlatılıyor…"
                AutomationMode.REELS -> "Reels akışı açılıyor…"
                AutomationMode.EXPLORE -> "Keşfet / etiket sayfası açılıyor…"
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
