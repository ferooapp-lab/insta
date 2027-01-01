package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import android.net.Uri
import com.example.data.content.FeatureCatalogData
import com.example.data.content.FeatureCatalogEntry
import com.example.data.content.FeatureLaunchAction
import com.example.data.model.AccountProfile
import com.example.data.model.AchievementBadge
import com.example.data.model.AdvancedAnalyticsSnapshot
import com.example.data.model.AppHubSection
import com.example.data.model.AppLanguage
import com.example.data.model.AppLockSettings
import com.example.data.model.AutomationRuleSettings
import com.example.data.model.AutomationTemplate
import com.example.data.model.ContentCalendarItem
import com.example.data.model.ContentPostType
import com.example.data.model.GridPlannerSlot
import com.example.data.model.ProFeatureKey
import com.example.data.model.RecentUnfollowedEntry
import com.example.data.model.ReminderSettings
import com.example.data.model.SavedHashtagFolder
import com.example.data.model.SnapshotDiffResult
import com.example.data.model.SnapshotUiSummary
import com.example.data.model.ThemeMode
import com.example.data.model.ThemePalette
import com.example.data.model.WarmupPlanState
import com.example.ui.components.ContentCalendarSection
import com.example.ui.components.ProAnalyticsDetailSection
import com.example.ui.components.ProDiffCompareSection
import com.example.ui.components.ProRulesSection
import com.example.ui.components.ProSettingsSection
import com.example.ui.components.ProStudioContentSection
import com.example.data.model.DetectedMediaType
import com.example.data.model.DeviceSpeedSnapshot
import com.example.data.model.DownloadedMediaRecord
import com.example.data.model.GrowthCampaign
import com.example.data.model.GrowthCampaignType
import com.example.data.model.PowerToolTab
import com.example.data.model.QuickContentNote
import com.example.ui.components.FollowerGrowthSuiteSection
import com.example.ui.components.PowerToolsHubSection
import com.example.ui.components.ProMediaDownloaderSection
import com.example.ui.components.ProTinyBadge
import com.example.ui.i18n.AppStrings
import com.example.ui.i18n.LocalAppLanguage
import androidx.compose.runtime.derivedStateOf
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProHubSheet(
    section: AppHubSection,
    studioTabIndex: Int,
    isProActive: Boolean,
    themeMode: ThemeMode,
    palette: ThemePalette,
    language: AppLanguage,
    analytics: AdvancedAnalyticsSnapshot,
    achievements: List<AchievementBadge>,
    rules: AutomationRuleSettings,
    warmupPlan: WarmupPlanState,
    templates: List<AutomationTemplate>,
    appLock: AppLockSettings,
    profiles: List<AccountProfile>,
    activeProfileId: String,
    snapshots: List<SnapshotUiSummary>,
    diffResult: SnapshotDiffResult?,
    recentUnfollowed: List<RecentUnfollowedEntry>,
    gridSlots: List<GridPlannerSlot>,
    hashtagFolders: List<SavedHashtagFolder>,
    calendarItems: List<ContentCalendarItem>,
    reminder: ReminderSettings,
    mediaRecords: List<DownloadedMediaRecord> = emptyList(),
    isDownloadingMedia: Boolean = false,
    mediaDownloadProgress: Int = 0,
    mediaDownloadStatus: String = "",
    hasInstagramSession: Boolean = false,
    quickNotes: List<QuickContentNote> = emptyList(),
    growthCampaigns: List<GrowthCampaign> = emptyList(),
    completedMissionIds: Set<String> = emptySet(),
    activePowerTab: PowerToolTab = PowerToolTab.SPEED,
    speedSnapshot: DeviceSpeedSnapshot = DeviceSpeedSnapshot(),
    isBoostingSpeed: Boolean = false,
    lastFreedBytesText: String = "",
    checkedAuditIds: Set<String> = emptySet(),
    currentFollowersHint: Int = 500,
    whitelistCount: Int,
    onSelectSection: (AppHubSection) -> Unit,
    onSelectStudioTab: (Int) -> Unit,
    onLaunchFeature: (FeatureCatalogEntry) -> Unit,
    onUpdateRules: (AutomationRuleSettings) -> Unit,
    onUpdateWarmupPlan: (WarmupPlanState) -> Unit,
    onApplyWarmupLimit: (Int) -> Unit,
    onApplyTemplate: (AutomationTemplate) -> Unit,
    onSaveTemplate: (String) -> Unit,
    onDeleteTemplate: (String) -> Unit,
    onComputeDiff: (SnapshotUiSummary, SnapshotUiSummary) -> Unit,
    onClearRecentUnfollowed: () -> Unit,
    onShareReportCard: () -> Unit,
    onImportGridPhotos: (List<Uri>) -> Unit,
    onSwapGridSlots: (Int, Int) -> Unit,
    onClearGridSlot: (Int) -> Unit,
    onAddHashtagFolder: (String, List<String>) -> Unit,
    onRotateHashtagFolder: (String) -> Unit,
    onDeleteHashtagFolder: (String) -> Unit,
    onAddCalendarItem: (String, ContentPostType, Int, Int, String) -> Unit,
    onToggleCalendarDone: (String) -> Unit,
    onDeleteCalendarItem: (String) -> Unit,
    onUpdateReminder: (ReminderSettings) -> Unit,
    onDownloadMediaUrl: (String, DetectedMediaType) -> Unit = { _, _ -> },
    onOpenUrlInScanner: (String, Boolean) -> Unit = { _, _ -> },
    onCaptureFromActiveScanner: () -> Unit = {},
    onDeleteMediaRecord: (DownloadedMediaRecord) -> Unit = {},
    onCleanMissingMediaRecords: () -> Unit = {},
    onClearAllMediaRecords: () -> Unit = {},
    onAddQuickNote: (String, String, String) -> Unit = { _, _, _ -> },
    onToggleQuickNotePin: (String) -> Unit = {},
    onDeleteQuickNote: (String) -> Unit = {},
    onAddGrowthCampaign: (String, GrowthCampaignType, Int, String) -> Unit = { _, _, _, _ -> },
    onToggleGrowthCampaignActive: (String) -> Unit = {},
    onDeleteGrowthCampaign: (String) -> Unit = {},
    onLaunchGrowthCampaign: (GrowthCampaign) -> Unit = {},
    onToggleGrowthMission: (String) -> Unit = {},
    onSelectPowerTab: (PowerToolTab) -> Unit = {},
    onRefreshSpeed: () -> Unit = {},
    onBoostSpeed: () -> Unit = {},
    onToggleAuditCheck: (String) -> Unit = {},
    onResetAuditChecks: () -> Unit = {},
    onSelectThemeMode: (ThemeMode) -> Unit,
    onSelectPalette: (ThemePalette) -> Unit,
    onSelectLanguage: (AppLanguage) -> Unit,
    onSelectProfile: (String) -> Unit,
    onAddProfile: (String, String, Int) -> Unit,
    onDeleteProfile: (String) -> Unit,
    onConfigurePin: (String) -> Unit,
    onUpdateAppLock: (AppLockSettings) -> Unit,
    onRefreshWidget: () -> Unit,
    onOpenPaywall: (ProFeatureKey?) -> Unit,
    onExportBackupJson: () -> Unit,
    onImportBackupJson: () -> Unit,
    onExportWhitelistTxt: () -> Unit,
    onBulkImportWhitelist: (String) -> Unit,
    onReplayOnboarding: () -> Unit,
    onOpenPrivacy: () -> Unit,
    onOpenTerms: () -> Unit,
    onOpenDataSafety: () -> Unit,
    onShareApp: () -> Unit,
    onSendFeedback: () -> Unit,
    onResetAllData: () -> Unit,
    onNotify: (String, Boolean) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val lang = LocalAppLanguage.current
    val activeProfile = profiles.firstOrNull { it.id == activeProfileId } ?: profiles.firstOrNull()
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("Tümü") }
    var selectedTier by remember { mutableStateOf("Tümü") } // Tümü, Ücretsiz, Pro

    val totalFreeCount = FeatureCatalogData.freeCount
    val totalProCount = FeatureCatalogData.proCount

    val filteredFeatures by remember(searchQuery, selectedCategory, selectedTier) {
        derivedStateOf {
            FeatureCatalogData.filterFast(searchQuery, selectedCategory, selectedTier)
        }
    }

    BackHandler(onBack = onClose)

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = AppStrings.proHubTitle(lang, FeatureCatalogData.entries.size),
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier.testTag("pro_hub_close_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kapat")
                    }
                },
                actions = {
                    IconButton(
                        onClick = { onOpenPaywall(null) },
                        modifier = Modifier.testTag("pro_hub_paywall_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.WorkspacePremium,
                            contentDescription = "TakipAnaliz Pro",
                            tint = if (isProActive) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.secondary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground
                )
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Section Tabs
            item(key = "hub_tabs") {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(AppHubSection.entries) { sec ->
                        FilterChip(
                            selected = section == sec,
                            onClick = { onSelectSection(sec) },
                            label = { Text(AppStrings.sectionLabel(lang, sec.name), maxLines = 1) },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("hub_tab_${sec.name.lowercase()}")
                        )
                    }
                }
            }

            when (section) {
                AppHubSection.CATALOG -> {
                    item(key = "catalog_search") {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = { Text(AppStrings.pick(lang, "${FeatureCatalogData.entries.size} özellik içinde ara…", "Search ${FeatureCatalogData.entries.size} features…")) },
                            leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                            trailingIcon = if (searchQuery.isNotEmpty()) {
                                {
                                    IconButton(onClick = { searchQuery = "" }) {
                                        Icon(Icons.Outlined.Close, contentDescription = "Temizle")
                                    }
                                }
                            } else null,
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("hub_catalog_search")
                        )
                    }
                    item(key = "catalog_plan_banner") {
                        Card(
                            onClick = { onOpenPaywall(null) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f), RoundedCornerShape(18.dp)),
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Ücretsiz & Pro Ayrımı",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "$totalFreeCount Ücretsiz herkes için açık · $totalProCount Pro gelişmiş araç",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    text = "Tablo →",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                    item(key = "catalog_tier_chips") {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(
                                listOf(
                                    "Tümü" to "Tümü (${FeatureCatalogData.entries.size})",
                                    "Ücretsiz" to "Ücretsiz ($totalFreeCount)",
                                    "Pro" to "Pro ($totalProCount)"
                                )
                            ) { (key, label) ->
                                FilterChip(
                                    selected = selectedTier == key,
                                    onClick = { selectedTier = key },
                                    label = { Text(label, maxLines = 1) },
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("catalog_tier_${key.lowercase()}")
                                )
                            }
                        }
                    }
                    item(key = "catalog_categories") {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(FeatureCatalogData.allCategories) { cat ->
                                FilterChip(
                                    selected = selectedCategory == cat,
                                    onClick = { selectedCategory = cat },
                                    label = { Text(cat, maxLines = 1) },
                                    modifier = Modifier.heightIn(min = 48.dp)
                                )
                            }
                        }
                    }
                    item(key = "catalog_count") {
                        val freeCount = filteredFeatures.count { !it.isPro }
                        val proCount = filteredFeatures.count { it.isPro }
                        Text(
                            text = "${filteredFeatures.size} özellik listeleniyor · $freeCount Ücretsiz · $proCount Pro",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    items(
                        items = filteredFeatures,
                        key = { it.id },
                        contentType = { "catalog_entry" }
                    ) { entry ->
                        val locked = entry.isPro && !isProActive
                        Card(
                            onClick = { onLaunchFeature(entry) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp)),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = entry.title,
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f, fill = false)
                                        )
                                        if (entry.isPro) {
                                            ProTinyBadge(isUnlocked = isProActive)
                                        } else {
                                            androidx.compose.material3.Surface(
                                                shape = androidx.compose.foundation.shape.CircleShape,
                                                color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.7f)
                                            ) {
                                                Text(
                                                    text = "ÜCRETSİZ",
                                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                )
                                            }
                                        }
                                    }
                                    Text(
                                        text = "${entry.category} · ${entry.description}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Icon(
                                    imageVector = if (locked) Icons.Filled.Lock else Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                    contentDescription = if (locked) "Pro gerekli" else "Aç",
                                    tint = if (locked) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }

                AppHubSection.POWER_TOOLS -> {
                    item(key = "power_tools_section") {
                        PowerToolsHubSection(
                            activeTab = activePowerTab,
                            speedSnapshot = speedSnapshot,
                            isBoosting = isBoostingSpeed,
                            lastFreedBytesText = lastFreedBytesText,
                            checkedAuditIds = checkedAuditIds,
                            isProActive = isProActive,
                            onSelectTab = onSelectPowerTab,
                            onRefreshSpeed = onRefreshSpeed,
                            onBoostSpeed = onBoostSpeed,
                            onToggleAuditCheck = onToggleAuditCheck,
                            onResetAuditChecks = onResetAuditChecks,
                            onOpenPaywall = { onOpenPaywall(null) },
                            onNotify = onNotify
                        )
                    }
                }

                AppHubSection.GROWTH -> {
                    item(key = "growth_section") {
                        FollowerGrowthSuiteSection(
                            campaigns = growthCampaigns,
                            completedMissionIds = completedMissionIds,
                            currentFollowersHint = currentFollowersHint,
                            isProActive = isProActive,
                            onAddCampaign = onAddGrowthCampaign,
                            onToggleCampaignActive = onToggleGrowthCampaignActive,
                            onDeleteCampaign = onDeleteGrowthCampaign,
                            onLaunchCampaignAutomation = onLaunchGrowthCampaign,
                            onToggleMission = onToggleGrowthMission,
                            onOpenPaywall = onOpenPaywall,
                            onNotify = onNotify
                        )
                    }
                }

                AppHubSection.MEDIA -> {
                    item(key = "media_section") {
                        ProMediaDownloaderSection(
                            mediaRecords = mediaRecords,
                            isDownloading = isDownloadingMedia,
                            downloadProgress = mediaDownloadProgress,
                            downloadStatusText = mediaDownloadStatus,
                            hasInstagramSession = hasInstagramSession,
                            onDownloadFromUrl = onDownloadMediaUrl,
                            onOpenUrlInScanner = onOpenUrlInScanner,
                            onCaptureFromActiveScanner = onCaptureFromActiveScanner,
                            onDeleteRecord = onDeleteMediaRecord,
                            onCleanMissingRecords = onCleanMissingMediaRecords,
                            onClearAllRecords = onClearAllMediaRecords,
                            onNotify = onNotify
                        )
                    }
                }

                AppHubSection.DIFF -> {
                    item(key = "diff_section") {
                        ProDiffCompareSection(
                            snapshots = snapshots,
                            diffResult = diffResult,
                            recentUnfollowed = recentUnfollowed,
                            onComputeDiff = onComputeDiff,
                            onClearRecentUnfollowed = onClearRecentUnfollowed,
                            onShareReportCard = onShareReportCard,
                            isProActive = isProActive,
                            onOpenPaywall = onOpenPaywall
                        )
                    }
                }

                AppHubSection.ANALYTICS -> {
                    item(key = "analytics_section") {
                        ProAnalyticsDetailSection(
                            analytics = analytics,
                            achievements = achievements,
                            isProActive = isProActive,
                            onShareReportCard = onShareReportCard,
                            onOpenPaywall = onOpenPaywall
                        )
                    }
                }

                AppHubSection.STUDIO -> {
                    item(key = "studio_section") {
                        ProStudioContentSection(
                            selectedTab = studioTabIndex,
                            onSelectTab = onSelectStudioTab,
                            isProActive = isProActive,
                            defaultHandle = activeProfile?.handle ?: "hesabim",
                            defaultName = activeProfile?.name ?: "TakipAnaliz",
                            gridSlots = gridSlots,
                            hashtagFolders = hashtagFolders,
                            onImportGridPhotos = onImportGridPhotos,
                            onSwapGridSlots = onSwapGridSlots,
                            onClearGridSlot = onClearGridSlot,
                            onAddHashtagFolder = onAddHashtagFolder,
                            onRotateHashtagFolder = onRotateHashtagFolder,
                            onDeleteHashtagFolder = onDeleteHashtagFolder,
                            onOpenPaywall = onOpenPaywall,
                            onNotify = onNotify
                        )
                    }
                }

                AppHubSection.PLANNER -> {
                    item(key = "planner_section") {
                        ContentCalendarSection(
                            items = calendarItems,
                            reminder = reminder,
                            notes = quickNotes,
                            onAddNote = onAddQuickNote,
                            onToggleNotePin = onToggleQuickNotePin,
                            onDeleteNote = onDeleteQuickNote,
                            onAddItem = onAddCalendarItem,
                            onToggleDone = onToggleCalendarDone,
                            onDeleteItem = onDeleteCalendarItem,
                            onUpdateReminder = onUpdateReminder
                        )
                    }
                }

                AppHubSection.RULES -> {
                    item(key = "rules_section") {
                        ProRulesSection(
                            rules = rules,
                            warmupPlan = warmupPlan,
                            templates = templates,
                            isProActive = isProActive,
                            onUpdateRules = onUpdateRules,
                            onUpdateWarmupPlan = onUpdateWarmupPlan,
                            onApplyWarmupLimit = onApplyWarmupLimit,
                            onApplyTemplate = onApplyTemplate,
                            onSaveTemplate = onSaveTemplate,
                            onDeleteTemplate = onDeleteTemplate,
                            onOpenPaywall = onOpenPaywall
                        )
                    }
                }

                AppHubSection.SETTINGS -> {
                    item(key = "settings_section") {
                        ProSettingsSection(
                            themeMode = themeMode,
                            palette = palette,
                            language = language,
                            isProActive = isProActive,
                            rules = rules,
                            appLock = appLock,
                            profiles = profiles,
                            activeProfileId = activeProfileId,
                            whitelistCount = whitelistCount,
                            onSelectThemeMode = onSelectThemeMode,
                            onSelectPalette = onSelectPalette,
                            onSelectLanguage = onSelectLanguage,
                            onSelectProfile = onSelectProfile,
                            onAddProfile = onAddProfile,
                            onDeleteProfile = onDeleteProfile,
                            onConfigurePin = onConfigurePin,
                            onUpdateAppLock = onUpdateAppLock,
                            onRefreshWidget = onRefreshWidget,
                            onOpenPaywall = onOpenPaywall,
                            onExportBackupJson = onExportBackupJson,
                            onImportBackupJson = onImportBackupJson,
                            onExportWhitelistTxt = onExportWhitelistTxt,
                            onBulkImportWhitelist = onBulkImportWhitelist,
                            onReplayOnboarding = onReplayOnboarding,
                            onOpenPrivacy = onOpenPrivacy,
                            onOpenTerms = onOpenTerms,
                            onOpenDataSafety = onOpenDataSafety,
                            onShareApp = onShareApp,
                            onSendFeedback = onSendFeedback,
                            onResetAllData = onResetAllData
                        )
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }
}

object LegalTexts {
    const val PRIVACY_POLICY = """TakipAnaliz Gizlilik Politikası (v2.0.0)

1. Veri Toplama ve Depolama
TakipAnaliz, Instagram kullanıcı adınızı veya şifrenizi sunucularına göndermez ve saklamaz. Giriş işlemi yalnızca resmi instagram.com web sayfasında cihaz içi oturum çerezleriyle gerçekleştirilir.

2. Yerel Veritabanı
Tarama sonuçları, beyaz liste kayıtları, otomasyon ayarları ve işlem günlükleri yalnızca telefonunuzdaki yerel Room veritabanında tutulur. İstediğiniz zaman Ayarlar → Tüm Yerel Verileri Sıfırla seçeneğiyle kalıcı olarak silebilirsiniz.

3. Reklam ve Üçüncü Taraf Paylaşımı
Bu uygulama reklam SDK'sı içermez ve kişisel verilerinizi üçüncü taraflarla satmaz veya paylaşmaz. Abonelik ödemeleri yalnızca Google Play Faturalandırma altyapısı üzerinden işlenir."""

    const val TERMS_OF_USE = """TakipAnaliz Kullanım Koşulları

1. Sorumlu Kullanım
Kullanıcılar, Instagram platform kurallarına ve günlük işlem limitlerine uygun hareket etmekten sorumludur. Uygulamadaki Güvenlik Skoru ve Akıllı Mola özellikleri hesabınızı korumaya yardımcı olmak için sunulur.

2. Abonelik ve Ödemeler
Pro abonelikler (Aylık / Yıllık) Google Play hesabınız üzerinden yenilenir ve dilediğiniz zaman Google Play Abonelikler bölümünden iptal edilebilir. Ömür Boyu Pro planı tek seferlik bir satın almadır.

3. Bağımsızlık Beyanı
TakipAnaliz bağımsız bir analiz ve verimlilik aracıdır; Instagram veya Meta Platforms, Inc. ile bağlantılı değildir veya desteklenmemektedir."""

    const val DATA_SAFETY = """Google Play Veri Güvenliği Özeti

• Toplanan Kişisel Veri: Yok (geliştirici sunucusuna aktarım yapılmaz).
• Üçüncü Taraflarla Paylaşılan Veri: Yok.
• Şifre Saklama: Yok (yalnızca yerel WebView oturum çerezi).
• İzin Kullanımı: Yalnızca İnternet, Ağ Durumu, Bildirim ve Arka Plan Veri Senkronizasyonu. Broad storage, Rehber, SMS, Konum veya AccessibilityService izni kullanılmaz.
• Veri Silme: Ayarlar menüsünden tek dokunuşla tüm yerel veriler silinebilir."""
}
