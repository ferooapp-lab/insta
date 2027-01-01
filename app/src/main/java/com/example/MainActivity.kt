package com.example

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import androidx.fragment.app.FragmentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.core.content.ContextCompat
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Radar
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.Radar
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.automation.AutomationKeepAliveService
import com.example.data.content.FeatureCatalogEntry
import com.example.data.content.FeatureLaunchAction
import com.example.data.model.AppHubSection
import com.example.data.model.AppLanguage
import com.example.data.model.AutomationMode
import com.example.ui.AppDestination
import com.example.ui.MainViewModel
import com.example.ui.i18n.AppStrings
import com.example.ui.i18n.LocalAppLanguage
import com.example.ui.components.CapturedMediaSheet
import com.example.ui.components.InstagramLoginSheet
import com.example.ui.screens.AdminPanelScreen
import com.example.ui.screens.AppLockOverlay
import com.example.ui.screens.AutomationScreen
import com.example.ui.screens.InstagramWebController
import com.example.ui.screens.LegalTexts
import com.example.ui.screens.LiveScannerScreen
import com.example.ui.screens.OnboardingOverlay
import com.example.ui.screens.ProHubSheet
import com.example.ui.screens.ProPaywallSheet
import com.example.ui.screens.ScanResultsSheet
import com.example.ui.screens.UnfollowerLandingScreen
import com.example.ui.theme.TakipAnalizTheme
import com.example.util.AppLockHelper
import com.example.util.ReportCardGenerator
import kotlinx.coroutines.launch
import org.json.JSONObject

class MainActivity : FragmentActivity() {
    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val language by viewModel.language.collectAsStateWithLifecycle()
            TakipAnalizTheme(themeMode = uiState.themeMode, palette = uiState.themePalette) {
                CompositionLocalProvider(LocalAppLanguage provides language) {
                    TakipAnalizApp(viewModel = viewModel)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TakipAnalizApp(viewModel: MainViewModel) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val automationSettings by viewModel.automationSettings.collectAsStateWithLifecycle()
    val automationRuntime by viewModel.automationRuntime.collectAsStateWithLifecycle()
    val dailyLikeCount by viewModel.dailyLikeCount.collectAsStateWithLifecycle()
    val dailyFeedLikeCount by viewModel.dailyFeedLikeCount.collectAsStateWithLifecycle()
    val dailyStoryLikeCount by viewModel.dailyStoryLikeCount.collectAsStateWithLifecycle()
    val dailyFollowCount by viewModel.dailyFollowCount.collectAsStateWithLifecycle()
    val totalLikeCount by viewModel.totalLikeCount.collectAsStateWithLifecycle()
    val totalFollowCount by viewModel.totalFollowCount.collectAsStateWithLifecycle()
    val snapshots by viewModel.snapshots.collectAsStateWithLifecycle()
    val activeSnapshot by viewModel.activeSnapshot.collectAsStateWithLifecycle()
    val displayedAccounts by viewModel.displayedAccounts.collectAsStateWithLifecycle()
    val countsByTab by viewModel.filteredCountByTab.collectAsStateWithLifecycle()
    val automationLogs by viewModel.automationLogs.collectAsStateWithLifecycle()
    val weeklyActivity by viewModel.weeklyActivity.collectAsStateWithLifecycle()
    val whitelist by viewModel.whitelist.collectAsStateWithLifecycle()
    val showAdminPanel by viewModel.showAdminPanel.collectAsStateWithLifecycle()
    val showScanResultsSheet by viewModel.showScanResultsSheet.collectAsStateWithLifecycle()
    val showProHub by viewModel.showProHub.collectAsStateWithLifecycle()
    val proHubSection by viewModel.proHubSection.collectAsStateWithLifecycle()
    val studioTabIndex by viewModel.studioTabIndex.collectAsStateWithLifecycle()
    val showPaywall by viewModel.showPaywall.collectAsStateWithLifecycle()
    val paywallHighlight by viewModel.paywallHighlight.collectAsStateWithLifecycle()
    val showOnboarding by viewModel.showOnboarding.collectAsStateWithLifecycle()
    val legalDialog by viewModel.legalDialog.collectAsStateWithLifecycle()
    val billingState by viewModel.billingState.collectAsStateWithLifecycle()
    val isProActive by viewModel.isProActive.collectAsStateWithLifecycle()
    val rules by viewModel.rules.collectAsStateWithLifecycle()
    val advancedAnalytics by viewModel.advancedAnalytics.collectAsStateWithLifecycle()
    val unfollowerScriptInfo by viewModel.unfollowerScriptInfo.collectAsStateWithLifecycle()
    val automationScriptInfo by viewModel.automationScriptInfo.collectAsStateWithLifecycle()
    val adminUnfollowerCode by viewModel.adminUnfollowerCode.collectAsStateWithLifecycle()
    val adminAutomationCode by viewModel.adminAutomationCode.collectAsStateWithLifecycle()
    val language by viewModel.language.collectAsStateWithLifecycle()
    val appLock by viewModel.appLock.collectAsStateWithLifecycle()
    val isAppLocked by viewModel.isAppLocked.collectAsStateWithLifecycle()
    val profiles by viewModel.profiles.collectAsStateWithLifecycle()
    val activeProfileId by viewModel.activeProfileId.collectAsStateWithLifecycle()
    val hashtagFolders by viewModel.hashtagFolders.collectAsStateWithLifecycle()
    val templates by viewModel.templates.collectAsStateWithLifecycle()
    val calendarItems by viewModel.calendarItems.collectAsStateWithLifecycle()
    val warmupPlan by viewModel.warmupPlan.collectAsStateWithLifecycle()
    val recentUnfollowed by viewModel.recentUnfollowed.collectAsStateWithLifecycle()
    val reminder by viewModel.reminder.collectAsStateWithLifecycle()
    val gridSlots by viewModel.gridSlots.collectAsStateWithLifecycle()
    val diffResult by viewModel.diffResult.collectAsStateWithLifecycle()
    val achievements by viewModel.achievements.collectAsStateWithLifecycle()
    val mediaRecords by viewModel.mediaRecords.collectAsStateWithLifecycle()
    val detectedMedia by viewModel.detectedMedia.collectAsStateWithLifecycle()
    val showCapturedMediaSheet by viewModel.showCapturedMediaSheet.collectAsStateWithLifecycle()
    val isDownloadingMedia by viewModel.isDownloadingMedia.collectAsStateWithLifecycle()
    val mediaDownloadProgress by viewModel.mediaDownloadProgress.collectAsStateWithLifecycle()
    val mediaDownloadStatus by viewModel.mediaDownloadStatus.collectAsStateWithLifecycle()
    val quickNotes by viewModel.quickNotes.collectAsStateWithLifecycle()
    val dailyUnfollowCount by viewModel.dailyUnfollowCount.collectAsStateWithLifecycle()
    val dailyUnfollowLimit by viewModel.dailyUnfollowLimit.collectAsStateWithLifecycle()
    val unfollowedDoneSet by viewModel.unfollowedDoneSet.collectAsStateWithLifecycle()
    val accountNotes by viewModel.accountNotes.collectAsStateWithLifecycle()
    val startQueueOnOpen by viewModel.startQueueOnOpen.collectAsStateWithLifecycle()
    val growthCampaigns by viewModel.growthCampaigns.collectAsStateWithLifecycle()
    val completedMissionIds by viewModel.completedMissionIds.collectAsStateWithLifecycle()
    val activePowerTab by viewModel.activePowerTab.collectAsStateWithLifecycle()
    val speedSnapshot by viewModel.speedSnapshot.collectAsStateWithLifecycle()
    val isBoostingSpeed by viewModel.isBoostingSpeed.collectAsStateWithLifecycle()
    val lastFreedBytesText by viewModel.lastFreedBytesText.collectAsStateWithLifecycle()
    val checkedAuditIds by viewModel.checkedAuditIds.collectAsStateWithLifecycle()
    val showInstagramLoginSheet by viewModel.showInstagramLoginSheet.collectAsStateWithLifecycle()
    val rememberedInstagramUsername by viewModel.rememberedInstagramUsername.collectAsStateWithLifecycle()
    val isSubmittingLogin by viewModel.isSubmittingLogin.collectAsStateWithLifecycle()
    val loginStatusMessage by viewModel.loginStatusMessage.collectAsStateWithLifecycle()
    val loginStatusIsError by viewModel.loginStatusIsError.collectAsStateWithLifecycle()
    val lifecycleOwner = LocalLifecycleOwner.current
    val hostActivity = context as? FragmentActivity

    LaunchedEffect(Unit) {
        viewModel.billingManager.connect()
    }

    LaunchedEffect(
        dailyLikeCount,
        dailyFollowCount,
        snapshots.firstOrNull()?.unfollowersCount,
        activeProfileId
    ) {
        viewModel.refreshHomeWidget(notify = false)
    }

    fun shareText(text: String, mimeType: String, title: String) {
        if (text.isBlank()) {
            viewModel.showToast("Paylaşılacak veri bulunamadı.", true)
            return
        }
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_SUBJECT, title)
            putExtra(Intent.EXTRA_TEXT, text)
        }
        runCatching {
            context.startActivity(Intent.createChooser(intent, title))
        }.onFailure {
            viewModel.showToast("Paylaşım penceresi açılamadı.", true)
        }
    }

    fun shareCsvText(csv: String, title: String) = shareText(csv, "text/csv", title)

    fun shareReportCard() {
        ReportCardGenerator.generateAndShare(context, viewModel.buildReportCardData())
            .onFailure {
                viewModel.showToast(
                    AppStrings.pick(language, "Rapor kartı paylaşılamadı.", "Could not share report card."),
                    true
                )
            }
    }

    fun shareAppInvite() {
        shareText(
            "TakipAnaliz v8.0 VIP ile takip etmeyenleri güvenle yönet, organik takipçi kazan, HD fotoğraf/Reels indir ve 360+ hızlı aracı tek uygulamada kullan!",
            "text/plain",
            "TakipAnaliz Paylaş"
        )
    }

    fun sendFeedbackEmail() {
        val intent = Intent(Intent.ACTION_SENDTO).apply {
            data = Uri.parse("mailto:")
            putExtra(Intent.EXTRA_SUBJECT, "TakipAnaliz v8.0 VIP Geri Bildirim")
            putExtra(Intent.EXTRA_TEXT, "Merhaba TakipAnaliz ekibi,\n\n")
        }
        runCatching {
            context.startActivity(Intent.createChooser(intent, "Geri Bildirim Gönder"))
        }.onFailure {
            viewModel.showToast("E-posta uygulaması bulunamadı.", true)
        }
    }

    val notifPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { _ ->
        // Automation proceeds seamlessly whether notification permission is granted or denied
    }

    val backupImportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            viewModel.importBackupJsonFromUri(uri)
        }
    }

    val webControllerRef = remember { arrayOfNulls<InstagramWebController>(1) }
    val webController = remember {
        InstagramWebController(
            context = context,
            scriptStore = viewModel.scriptStore,
            onMessage = { message, _ ->
                scope.launch { snackbarHostState.showSnackbar(message) }
            },
            onLiveScanCaptured = { json ->
                viewModel.saveLiveScanFromWebView(json)
            },
            onAutomationEvent = { json ->
                runCatching {
                    val obj = JSONObject(json)
                    if (obj.optString("type") == "COMBO_NEXT_FEED") {
                        val likesSoFar = obj.optInt("sessionLikes", 0)
                        val feedSoFar = obj.optInt("sessionFeedLikes", 0)
                        val storySoFar = obj.optInt("sessionStoryLikes", 0)
                        val skippedSoFar = obj.optInt("sessionSkipped", 0)
                        webControllerRef[0]?.continueComboToFeed(
                            settings = viewModel.automationSettings.value,
                            dailyActionsUsed = viewModel.dailyLikeCount.value,
                            whitelist = viewModel.whitelist.value,
                            likesSoFar = likesSoFar,
                            feedLikesSoFar = feedSoFar,
                            storyLikesSoFar = storySoFar,
                            skippedSoFar = skippedSoFar
                        )
                    }
                }
                viewModel.handleAutomationEventJson(json)
            },
            onAutomationInterrupted = { reason ->
                if (viewModel.automationRuntime.value.isRunning) {
                    viewModel.markAutomationStopped(reason)
                }
            },
            onMediaDetected = { json ->
                viewModel.handleDetectedMediaJson(json)
            }
        )
    }
    var didPromptStartupLogin by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(webController) {
        webControllerRef[0] = webController
        webController.refreshSessionState()
    }

    LaunchedEffect(showOnboarding, isAppLocked, appLock.isEnabled, isProActive) {
        val lockActive = isAppLocked && appLock.isEnabled && isProActive
        if (!didPromptStartupLogin && !showOnboarding && !lockActive) {
            webController.refreshSessionState()
            if (!webController.hasSessionCookie) {
                didPromptStartupLogin = true
                viewModel.openInstagramLoginSheet()
            } else {
                didPromptStartupLogin = true
            }
        }
    }

    fun handleFeatureLaunch(entry: FeatureCatalogEntry) {
        if (entry.isPro && !isProActive) {
            viewModel.openPaywall(entry.proKey)
            return
        }
        when (entry.action) {
            FeatureLaunchAction.OPEN_SCANNER -> {
                viewModel.closeProHub()
                viewModel.enterInstagramScanner()
                webController.obtainWebView()
            }
            FeatureLaunchAction.OPEN_RESULTS -> {
                viewModel.closeProHub()
                viewModel.openScanResultsSheet()
            }
            FeatureLaunchAction.OPEN_AUTOMATION -> {
                viewModel.closeProHub()
                viewModel.selectDestination(AppDestination.AUTOMATION)
            }
            FeatureLaunchAction.OPEN_ADMIN -> {
                viewModel.closeProHub()
                viewModel.openAdminPanel()
            }
            FeatureLaunchAction.OPEN_PAYWALL -> viewModel.openPaywall(entry.proKey)
            FeatureLaunchAction.OPEN_ANALYTICS_HUB -> viewModel.selectProHubSection(AppHubSection.ANALYTICS)
            FeatureLaunchAction.OPEN_STUDIO_FONTS -> {
                viewModel.selectStudioTab(0)
                viewModel.selectProHubSection(AppHubSection.STUDIO)
            }
            FeatureLaunchAction.OPEN_STUDIO_HASHTAGS -> {
                viewModel.selectStudioTab(1)
                viewModel.selectProHubSection(AppHubSection.STUDIO)
            }
            FeatureLaunchAction.OPEN_STUDIO_TEMPLATES -> {
                viewModel.selectStudioTab(2)
                viewModel.selectProHubSection(AppHubSection.STUDIO)
            }
            FeatureLaunchAction.OPEN_STUDIO_CALC -> {
                viewModel.selectStudioTab(3)
                viewModel.selectProHubSection(AppHubSection.STUDIO)
            }
            FeatureLaunchAction.OPEN_STUDIO_TIMES -> {
                viewModel.selectStudioTab(4)
                viewModel.selectProHubSection(AppHubSection.STUDIO)
            }
            FeatureLaunchAction.OPEN_RULES -> viewModel.selectProHubSection(AppHubSection.RULES)
            FeatureLaunchAction.OPEN_SETTINGS -> viewModel.selectProHubSection(AppHubSection.SETTINGS)
            FeatureLaunchAction.OPEN_LEGAL_PRIVACY -> viewModel.openLegalDialog("Gizlilik Politikası", LegalTexts.PRIVACY_POLICY)
            FeatureLaunchAction.OPEN_LEGAL_TERMS -> viewModel.openLegalDialog("Kullanım Koşulları", LegalTexts.TERMS_OF_USE)
            FeatureLaunchAction.OPEN_DATA_SAFETY -> viewModel.openLegalDialog("Google Play Veri Güvenliği", LegalTexts.DATA_SAFETY)
            FeatureLaunchAction.OPEN_ONBOARDING -> viewModel.reopenOnboarding()
            FeatureLaunchAction.EXPORT_RESULTS_CSV -> shareCsvText(viewModel.buildCurrentCsv(), "TakipAnaliz Tarama Sonuçları.csv")
            FeatureLaunchAction.EXPORT_LOGS_CSV -> shareCsvText(viewModel.buildAutomationLogsCsv(), "TakipAnaliz Otomasyon Günlüğü.csv")
            FeatureLaunchAction.EXPORT_BACKUP_JSON -> shareText(viewModel.buildFullBackupJson(), "application/json", "TakipAnaliz Yedek.json")
            FeatureLaunchAction.EXPORT_WHITELIST_TXT -> shareText(viewModel.buildWhitelistTxt(), "text/plain", "TakipAnaliz Beyaz Liste.txt")
            FeatureLaunchAction.TOGGLE_THEME -> viewModel.cycleThemeMode()
            FeatureLaunchAction.OPEN_DIFF -> viewModel.selectProHubSection(AppHubSection.DIFF)
            FeatureLaunchAction.OPEN_PLANNER -> viewModel.selectProHubSection(AppHubSection.PLANNER)
            FeatureLaunchAction.OPEN_STUDIO_BIO_PREVIEW -> {
                viewModel.selectStudioTab(5)
                viewModel.selectProHubSection(AppHubSection.STUDIO)
            }
            FeatureLaunchAction.OPEN_STUDIO_GRID -> {
                viewModel.selectStudioTab(6)
                viewModel.selectProHubSection(AppHubSection.STUDIO)
            }
            FeatureLaunchAction.OPEN_STUDIO_FOLDERS -> {
                viewModel.selectStudioTab(7)
                viewModel.selectProHubSection(AppHubSection.STUDIO)
            }
            FeatureLaunchAction.IMPORT_BACKUP_JSON -> {
                backupImportLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
            }
            FeatureLaunchAction.SHARE_REPORT_CARD -> shareReportCard()
            FeatureLaunchAction.OPEN_SECURITY_LOCK -> viewModel.selectProHubSection(AppHubSection.SETTINGS)
            FeatureLaunchAction.TOGGLE_LANGUAGE -> viewModel.toggleLanguage()
            FeatureLaunchAction.REFRESH_WIDGET -> viewModel.refreshHomeWidget(notify = true)
            FeatureLaunchAction.OPEN_MEDIA -> viewModel.selectProHubSection(AppHubSection.MEDIA)
            FeatureLaunchAction.CAPTURE_MEDIA -> {
                viewModel.closeProHub()
                viewModel.enterInstagramScanner()
                webController.detectCurrentPageMedia()
            }
            FeatureLaunchAction.OPEN_STUDIO_RATIO -> {
                viewModel.selectStudioTab(8)
                viewModel.selectProHubSection(AppHubSection.STUDIO)
            }
            FeatureLaunchAction.OPEN_STUDIO_GIVEAWAY -> {
                viewModel.selectStudioTab(9)
                viewModel.selectProHubSection(AppHubSection.STUDIO)
            }
            FeatureLaunchAction.OPEN_STUDIO_CAPTION -> {
                viewModel.selectStudioTab(10)
                viewModel.selectProHubSection(AppHubSection.STUDIO)
            }
            FeatureLaunchAction.OPEN_AUTOMATION_REELS -> {
                viewModel.updateAutomationSettings(automationSettings.copy(mode = AutomationMode.REELS))
                viewModel.closeProHub()
                viewModel.selectDestination(AppDestination.AUTOMATION)
            }
            FeatureLaunchAction.OPEN_AUTOMATION_EXPLORE -> {
                viewModel.updateAutomationSettings(automationSettings.copy(mode = AutomationMode.EXPLORE))
                viewModel.closeProHub()
                viewModel.selectDestination(AppDestination.AUTOMATION)
            }
            FeatureLaunchAction.OPEN_PLANNER_NOTES -> viewModel.selectProHubSection(AppHubSection.PLANNER)
            FeatureLaunchAction.OPEN_RESULTS_UNFOLLOWERS -> {
                viewModel.closeProHub()
                viewModel.openScanResultsWithFilter(com.example.data.model.FilterTab.UNFOLLOWERS)
            }
            FeatureLaunchAction.OPEN_RESULTS_FANS -> {
                viewModel.closeProHub()
                viewModel.openScanResultsWithFilter(com.example.data.model.FilterTab.FANS)
            }
            FeatureLaunchAction.OPEN_RESULTS_MUTUALS -> {
                viewModel.closeProHub()
                viewModel.openScanResultsWithFilter(com.example.data.model.FilterTab.MUTUALS)
            }
            FeatureLaunchAction.OPEN_RESULTS_WHITELIST -> {
                viewModel.closeProHub()
                viewModel.openScanResultsWithFilter(com.example.data.model.FilterTab.WHITELIST)
            }
            FeatureLaunchAction.OPEN_RESULTS_QUEUE -> {
                viewModel.closeProHub()
                viewModel.openScanResultsWithFilter(com.example.data.model.FilterTab.UNFOLLOWERS, openQueue = true)
            }
            FeatureLaunchAction.OPEN_PLAN_COMPARE -> viewModel.openPaywall(null)
            FeatureLaunchAction.OPEN_GROWTH -> viewModel.selectProHubSection(AppHubSection.GROWTH)
            FeatureLaunchAction.OPEN_POWER_SPEED -> {
                viewModel.selectPowerTab(com.example.data.model.PowerToolTab.SPEED)
                viewModel.selectProHubSection(AppHubSection.POWER_TOOLS)
            }
            FeatureLaunchAction.OPEN_POWER_CALC -> {
                viewModel.selectPowerTab(com.example.data.model.PowerToolTab.CALC)
                viewModel.selectProHubSection(AppHubSection.POWER_TOOLS)
            }
            FeatureLaunchAction.OPEN_POWER_HOOKS -> {
                viewModel.selectPowerTab(com.example.data.model.PowerToolTab.HOOKS)
                viewModel.selectProHubSection(AppHubSection.POWER_TOOLS)
            }
            FeatureLaunchAction.OPEN_POWER_CTA -> {
                viewModel.selectPowerTab(com.example.data.model.PowerToolTab.CTA)
                viewModel.selectProHubSection(AppHubSection.POWER_TOOLS)
            }
            FeatureLaunchAction.OPEN_POWER_REPLIES -> {
                viewModel.selectPowerTab(com.example.data.model.PowerToolTab.REPLIES)
                viewModel.selectProHubSection(AppHubSection.POWER_TOOLS)
            }
            FeatureLaunchAction.OPEN_POWER_STORIES -> {
                viewModel.selectPowerTab(com.example.data.model.PowerToolTab.STORIES)
                viewModel.selectProHubSection(AppHubSection.POWER_TOOLS)
            }
            FeatureLaunchAction.OPEN_POWER_CAROUSEL -> {
                viewModel.selectPowerTab(com.example.data.model.PowerToolTab.CAROUSEL)
                viewModel.selectProHubSection(AppHubSection.POWER_TOOLS)
            }
            FeatureLaunchAction.OPEN_POWER_FORMAT -> {
                viewModel.selectPowerTab(com.example.data.model.PowerToolTab.FORMAT)
                viewModel.selectProHubSection(AppHubSection.POWER_TOOLS)
            }
            FeatureLaunchAction.OPEN_POWER_CHECKS -> {
                viewModel.selectPowerTab(com.example.data.model.PowerToolTab.CHECKS)
                viewModel.selectProHubSection(AppHubSection.POWER_TOOLS)
            }
        }
    }

    val activeScriptBadge = if (unfollowerScriptInfo.isCustom) {
        "Özel ${unfollowerScriptInfo.version ?: "JS"}"
    } else {
        unfollowerScriptInfo.version ?: "v2.5.2"
    }

    // Listen to "Durdur" taps from the background foreground-service notification
    LaunchedEffect(Unit) {
        AutomationKeepAliveService.stopSignals.collect {
            webController.stopAutomation()
            viewModel.markAutomationStopped("Bildirim üzerinden durduruldu")
        }
    }

    // Keep foreground service notification synced with live automation counts
    LaunchedEffect(
        automationRuntime.isRunning,
        automationRuntime.isPaused,
        automationRuntime.sessionLikes,
        automationRuntime.sessionFollows,
        automationRuntime.statusText,
        automationRuntime.activeMode
    ) {
        if (automationRuntime.isRunning) {
            val isFollow = automationRuntime.activeMode == AutomationMode.PROFILE_FOLLOW
            val countLabel = if (isFollow) {
                "Takip: ${automationRuntime.sessionFollows}/${automationSettings.sessionLimit}"
            } else {
                "Beğeni: ${automationRuntime.sessionLikes}/${automationSettings.sessionLimit}"
            }
            val title = if (automationRuntime.isPaused) {
                "TakipAnaliz · Duraklatıldı ($countLabel)"
            } else {
                "TakipAnaliz · Arka Plan Aktif ($countLabel)"
            }
            AutomationKeepAliveService.startOrUpdate(
                context = context,
                title = title,
                text = automationRuntime.statusText
            )
        } else {
            AutomationKeepAliveService.stop(context)
        }
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_STOP -> {
                    val keepAlive = viewModel.automationRuntime.value.isRunning || webController.panelInjected
                    // Never freeze JS timers while automation or scan panel runs in the background!
                    webController.setTabVisible(visible = false, keepJsAlive = keepAlive)
                    viewModel.lockIfEnabledOnBackground()
                }
                Lifecycle.Event.ON_START -> {
                    val isVisible = viewModel.uiState.value.selectedDestination == AppDestination.LIVE &&
                        !viewModel.uiState.value.showLandingPage
                    val keepAlive = viewModel.automationRuntime.value.isRunning || webController.panelInjected
                    webController.setTabVisible(visible = isVisible, keepJsAlive = keepAlive)
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            if (!viewModel.automationRuntime.value.isRunning) {
                webController.destroy()
            }
        }
    }

    LaunchedEffect(uiState.statusMessage) {
        val msg = uiState.statusMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.clearStatusMessage()
    }

    LaunchedEffect(
        uiState.selectedDestination,
        uiState.showLandingPage,
        automationRuntime.isRunning,
        webController.panelInjected
    ) {
        val isVisible = uiState.selectedDestination == AppDestination.LIVE && !uiState.showLandingPage
        val keepJsAlive = automationRuntime.isRunning || webController.panelInjected
        webController.setTabVisible(visible = isVisible, keepJsAlive = keepJsAlive)
    }

    BackHandler(
        enabled = uiState.selectedDestination != AppDestination.LIVE ||
            !uiState.showLandingPage ||
            webController.canGoBack()
    ) {
        when {
            uiState.selectedDestination == AppDestination.LIVE && !uiState.showLandingPage && webController.canGoBack() -> {
                webController.goBack()
            }
            uiState.selectedDestination == AppDestination.LIVE && !uiState.showLandingPage -> {
                viewModel.backToLandingPage()
            }
            else -> {
                viewModel.selectDestination(AppDestination.LIVE)
            }
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isExpanded = maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            contentWindowInsets = WindowInsets.safeDrawing,
            containerColor = MaterialTheme.colorScheme.background,
            topBar = {
                if (uiState.selectedDestination == AppDestination.AUTOMATION) {
                    CenterAlignedTopAppBar(
                        title = {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = AppStrings.navAutomation(language),
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold)
                                )
                                Text(
                                    text = if (isProActive) "VIP Stüdyo · 6 Mod" else "Büyüme & Otomasyon",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        },
                        actions = {
                            IconButton(
                                onClick = { viewModel.openPaywall(null) },
                                modifier = Modifier.testTag("open_paywall_from_automation")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.WorkspacePremium,
                                    contentDescription = "TakipAnaliz Pro",
                                    tint = if (isProActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary
                                )
                            }
                            IconButton(
                                onClick = { viewModel.openProHub(AppHubSection.CATALOG) },
                                modifier = Modifier.testTag("open_pro_hub_from_automation")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Apps,
                                    contentDescription = AppStrings.proHubTitle(language, 360),
                                    tint = MaterialTheme.colorScheme.onBackground
                                )
                            }
                            IconButton(
                                onClick = viewModel::openAdminPanel,
                                modifier = Modifier.testTag("open_admin_panel_from_automation")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Code,
                                    contentDescription = "Admin paneli ve JS kodu yönetimi",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.surface,
                            titleContentColor = MaterialTheme.colorScheme.onSurface
                        )
                    )
                }
            },
            snackbarHost = {
                if (!showAdminPanel && !showScanResultsSheet && !showProHub && !showPaywall && !showOnboarding && !(isAppLocked && appLock.isEnabled && isProActive)) {
                    SnackbarHost(hostState = snackbarHostState) { data ->
                        Snackbar(
                            snackbarData = data,
                            containerColor = if (uiState.isStatusError) {
                                MaterialTheme.colorScheme.errorContainer
                            } else {
                                MaterialTheme.colorScheme.surfaceContainerHigh
                            },
                            contentColor = if (uiState.isStatusError) {
                                MaterialTheme.colorScheme.onErrorContainer
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            }
                        )
                    }
                }
            },
            bottomBar = {
                if (!isExpanded) {
                    ModernTwoTabBottomBar(
                        selected = uiState.selectedDestination,
                        onSelect = viewModel::selectDestination
                    )
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (isExpanded) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        Spacer(modifier = Modifier.weight(1f))
                        AppDestination.entries.forEach { dest ->
                            val selected = uiState.selectedDestination == dest
                            val navLabel = if (dest == AppDestination.LIVE) AppStrings.navScan(language) else AppStrings.navAutomation(language)
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.selectDestination(dest) },
                                icon = {
                                    Icon(
                                        imageVector = destinationIcon(dest, selected),
                                        contentDescription = navLabel
                                    )
                                },
                                label = { Text(navLabel, maxLines = 1) },
                                modifier = Modifier.testTag("rail_${dest.name.lowercase()}")
                            )
                        }
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    val isLiveWebVisible = uiState.selectedDestination == AppDestination.LIVE && !uiState.showLandingPage

                    LiveScannerScreen(
                        controller = webController,
                        activeScriptBadge = activeScriptBadge,
                        isAutomationRunning = automationRuntime.isRunning,
                        activeAutomationMode = automationRuntime.activeMode,
                        automationStatusText = if (automationRuntime.nextActionSeconds > 0 && !automationRuntime.isPaused) {
                            "${automationRuntime.statusText} (${automationRuntime.nextActionSeconds} sn)"
                        } else {
                            automationRuntime.statusText
                        },
                        sessionCount = if (automationRuntime.activeMode == AutomationMode.PROFILE_FOLLOW) {
                            automationRuntime.sessionFollows
                        } else {
                            automationRuntime.sessionLikes
                        },
                        sessionLimit = automationSettings.sessionLimit,
                        onStopAutomation = {
                            webController.stopAutomation()
                            viewModel.markAutomationStopped()
                        },
                        onOpenScanResults = viewModel::openScanResultsSheet,
                        onOpenAdminPanel = viewModel::openAdminPanel,
                        onOpenInstagramLogin = viewModel::openInstagramLoginSheet,
                        onBackToLanding = viewModel::backToLandingPage,
                        modifier = Modifier
                            .fillMaxSize()
                            .zIndex(if (isLiveWebVisible) 1f else 0f)
                            .alpha(if (isLiveWebVisible) 1f else 0f)
                    )

                    if (!isLiveWebVisible) {
                        Surface(
                            color = MaterialTheme.colorScheme.background,
                            modifier = Modifier
                                .fillMaxSize()
                                .zIndex(2f)
                                .pointerInput(Unit) {}
                        ) {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.TopCenter
                            ) {
                                Crossfade(
                                    targetState = uiState.selectedDestination,
                                    animationSpec = androidx.compose.animation.core.tween(durationMillis = 160),
                                    label = "destination_crossfade",
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .fillMaxHeight()
                                        .widthIn(max = 720.dp)
                                ) { destination ->
                                    if (destination == AppDestination.LIVE) {
                                        val latestSnap = snapshots.firstOrNull()
                                        val activeProf = profiles.firstOrNull { it.id == activeProfileId } ?: profiles.firstOrNull()
                                        val fbPct = if (latestSnap != null && latestSnap.followingCount > 0) {
                                            ((latestSnap.mutualsCount.toFloat() / latestSnap.followingCount.toFloat()) * 100f).toInt().coerceIn(0, 100)
                                        } else 0
                                        UnfollowerLandingScreen(
                                            activeScriptBadge = activeScriptBadge,
                                            activeProfileName = activeProf?.name ?: "Ana Hesap",
                                            themeMode = uiState.themeMode,
                                            dailyLikes = dailyLikeCount,
                                            dailyFollows = dailyFollowCount,
                                            latestUnfollowersCount = latestSnap?.unfollowersCount ?: 0,
                                            latestFansCount = latestSnap?.fansCount ?: 0,
                                            latestMutualsCount = latestSnap?.mutualsCount ?: 0,
                                            whitelistCount = whitelist.size,
                                            dailyUnfollowCount = dailyUnfollowCount,
                                            dailyUnfollowLimit = dailyUnfollowLimit,
                                            followBackPercent = fbPct,
                                            activeCampaignsCount = growthCampaigns.count { it.isActive },
                                            completedMissionsCount = completedMissionIds.size,
                                            hasActiveSession = webController.hasSessionCookie,
                                            isAutomationRunning = automationRuntime.isRunning,
                                            isProActive = isProActive,
                                            onStartUnfollowing = {
                                                viewModel.enterInstagramScanner()
                                                webController.obtainWebView()
                                            },
                                            onOpenScanResults = viewModel::openScanResultsSheet,
                                            onOpenResultsFilter = { tab ->
                                                viewModel.openScanResultsWithFilter(tab)
                                            },
                                            onOpenUnfollowQueue = {
                                                viewModel.openScanResultsWithFilter(
                                                    com.example.data.model.FilterTab.UNFOLLOWERS,
                                                    openQueue = true
                                                )
                                            },
                                            onOpenGrowthSuite = { viewModel.openProHub(AppHubSection.GROWTH) },
                                            onOpenReelsAuto = {
                                                if (!isProActive) {
                                                    viewModel.openPaywall(com.example.data.model.ProFeatureKey.REELS_EXPLORE_AUTO)
                                                } else {
                                                    viewModel.updateAutomationSettings(automationSettings.copy(mode = AutomationMode.REELS))
                                                    viewModel.selectDestination(AppDestination.AUTOMATION)
                                                }
                                            },
                                            onOpenDiff = { viewModel.openProHub(AppHubSection.DIFF) },
                                            onOpenMediaVault = { viewModel.openProHub(AppHubSection.MEDIA) },
                                            onOpenAutomation = {
                                                viewModel.selectDestination(AppDestination.AUTOMATION)
                                            },
                                            onOpenAdminPanel = viewModel::openAdminPanel,
                                            onOpenProHub = { viewModel.openProHub(AppHubSection.CATALOG) },
                                            onOpenPaywall = { viewModel.openPaywall(null) },
                                            onToggleTheme = viewModel::cycleThemeMode,
                                            onToggleLanguage = viewModel::toggleLanguage,
                                            onOpenInstagramLogin = viewModel::openInstagramLoginSheet
                                        )
                                    } else {
                                        AutomationScreen(
                                            settings = automationSettings,
                                            runtime = automationRuntime,
                                            dailyLikesUsed = dailyLikeCount,
                                            dailyFeedLikes = dailyFeedLikeCount,
                                            dailyStoryLikes = dailyStoryLikeCount,
                                            dailyFollowsUsed = dailyFollowCount,
                                            totalLikesAllTime = totalLikeCount,
                                            totalFollowsAllTime = totalFollowCount,
                                            detectedProfileUsername = webController.currentProfileUsernameOrNull(),
                                            whitelist = whitelist,
                                            logs = automationLogs,
                                            weeklyActivity = weeklyActivity,
                                            templates = templates,
                                            isProActive = isProActive,
                                            onSettingsChange = viewModel::updateAutomationSettings,
                                            onApplyPreset = viewModel::applyPreset,
                                            onApplyTemplate = viewModel::applyTemplate,
                                            onAddWhitelist = viewModel::addManualWhitelist,
                                            onRemoveWhitelist = viewModel::removeWhitelistUsername,
                                            onStart = {
                                                if (viewModel.isCurrentlyInQuietHours()) {
                                                    viewModel.showToast(
                                                        "Sessiz saatler aktif (${rules.quietStartHour}:00–${rules.quietEndHour}:00). Kurallardan değiştirebilirsiniz.",
                                                        true
                                                    )
                                                    return@AutomationScreen
                                                }
                                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                                    val granted = ContextCompat.checkSelfPermission(
                                                        context,
                                                        Manifest.permission.POST_NOTIFICATIONS
                                                    ) == PackageManager.PERMISSION_GRANTED
                                                    if (!granted) {
                                                        notifPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                                    }
                                                }
                                                val dailyUsed = if (automationSettings.mode == AutomationMode.PROFILE_FOLLOW) {
                                                    dailyFollowCount
                                                } else {
                                                    dailyLikeCount
                                                }
                                                // Immediately switch to Instagram WebView so rendering, navigation, and counting work reliably
                                                viewModel.enterInstagramScanner()
                                                val started = webController.startAutomation(
                                                    settings = automationSettings,
                                                    dailyActionsUsed = dailyUsed,
                                                    whitelist = whitelist
                                                )
                                                if (started) {
                                                    viewModel.markAutomationStarted(automationSettings.mode)
                                                }
                                            },
                                            onPauseToggle = {
                                                if (automationRuntime.isPaused) {
                                                    webController.resumeAutomation()
                                                    viewModel.markAutomationPaused(false)
                                                } else {
                                                    webController.pauseAutomation()
                                                    viewModel.markAutomationPaused(true)
                                                }
                                            },
                                            onStop = {
                                                webController.stopAutomation()
                                                viewModel.markAutomationStopped()
                                            },
                                            onOpenLiveTab = {
                                                viewModel.enterInstagramScanner()
                                            },
                                            onClearLogs = viewModel::clearAutomationLogs,
                                            onExportLogsCsv = {
                                                shareCsvText(viewModel.buildAutomationLogsCsv(), "TakipAnaliz Otomasyon Günlüğü.csv")
                                            },
                                            onOpenPaywall = { feature -> viewModel.openPaywall(feature) },
                                            onOpenProHub = { viewModel.openProHub(AppHubSection.ANALYTICS) },
                                            onOpenMediaVault = { viewModel.openProHub(AppHubSection.MEDIA) }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        if (showScanResultsSheet) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .zIndex(4f)
                    .pointerInput(Unit) {}
            ) {
                ScanResultsSheet(
                    snapshots = snapshots,
                    activeSnapshot = activeSnapshot,
                    accounts = displayedAccounts,
                    selectedFilter = uiState.selectedFilter,
                    sortOrder = uiState.sortOrder,
                    countsByTab = countsByTab,
                    searchQuery = uiState.searchQuery,
                    dailyUnfollowCount = dailyUnfollowCount,
                    dailyUnfollowLimit = dailyUnfollowLimit,
                    unfollowedDoneSet = unfollowedDoneSet,
                    accountNotes = accountNotes,
                    isProActive = isProActive,
                    autoStartQueue = startQueueOnOpen,
                    onConsumeAutoStartQueue = viewModel::consumeStartQueueOnOpen,
                    onSelectSnapshot = viewModel::selectSnapshotInSheet,
                    onDeleteSnapshot = viewModel::deleteSnapshot,
                    onSelectFilter = viewModel::selectFilter,
                    onSelectSort = viewModel::selectSort,
                    onSearchChange = viewModel::updateSearchQuery,
                    onToggleWhitelist = viewModel::toggleWhitelist,
                    onMarkUnfollowed = viewModel::markAccountUnfollowed,
                    onUnmarkUnfollowed = viewModel::unmarkAccountUnfollowed,
                    onResetUnfollowedToday = viewModel::resetUnfollowedDoneToday,
                    onUpdateDailyUnfollowLimit = viewModel::updateDailyUnfollowLimit,
                    onSetAccountNote = viewModel::setAccountNote,
                    onExportCsv = {
                        shareCsvText(viewModel.buildCurrentCsv(), "TakipAnaliz Tarama Sonuçları.csv")
                    },
                    onOpenDiff = {
                        viewModel.closeScanResultsSheet()
                        viewModel.openProHub(AppHubSection.DIFF)
                    },
                    onOpenPaywall = { feature -> viewModel.openPaywall(feature) },
                    onRecordOpenedProfile = viewModel::recordOpenedProfile,
                    onNotify = { msg, isErr -> viewModel.showToast(msg, isErr) },
                    onClose = viewModel::closeScanResultsSheet
                )
                SnackbarHost(
                    hostState = snackbarHostState,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                        .padding(bottom = 12.dp)
                ) { data ->
                    Snackbar(
                        snackbarData = data,
                        containerColor = if (uiState.isStatusError) {
                            MaterialTheme.colorScheme.errorContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerHigh
                        },
                        contentColor = if (uiState.isStatusError) {
                            MaterialTheme.colorScheme.onErrorContainer
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        }
                    )
                }
            }
        }

        if (showProHub) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .zIndex(5f)
                    .pointerInput(Unit) {}
            ) {
                ProHubSheet(
                    section = proHubSection,
                    studioTabIndex = studioTabIndex,
                    isProActive = isProActive,
                    themeMode = uiState.themeMode,
                    palette = uiState.themePalette,
                    language = language,
                    analytics = advancedAnalytics,
                    achievements = achievements,
                    rules = rules,
                    warmupPlan = warmupPlan,
                    templates = templates,
                    appLock = appLock,
                    profiles = profiles,
                    activeProfileId = activeProfileId,
                    snapshots = snapshots,
                    diffResult = diffResult,
                    recentUnfollowed = recentUnfollowed,
                    gridSlots = gridSlots,
                    hashtagFolders = hashtagFolders,
                    calendarItems = calendarItems,
                    reminder = reminder,
                    mediaRecords = mediaRecords,
                    isDownloadingMedia = isDownloadingMedia,
                    mediaDownloadProgress = mediaDownloadProgress,
                    mediaDownloadStatus = mediaDownloadStatus,
                    quickNotes = quickNotes,
                    growthCampaigns = growthCampaigns,
                    completedMissionIds = completedMissionIds,
                    currentFollowersHint = snapshots.firstOrNull()?.followersCount ?: 500,
                    whitelistCount = whitelist.size,
                    onSelectSection = viewModel::selectProHubSection,
                    onSelectStudioTab = viewModel::selectStudioTab,
                    onLaunchFeature = ::handleFeatureLaunch,
                    onUpdateRules = viewModel::updateRules,
                    onUpdateWarmupPlan = viewModel::updateWarmupPlan,
                    onApplyWarmupLimit = viewModel::applyWarmupLimit,
                    onApplyTemplate = viewModel::applyTemplate,
                    onSaveTemplate = viewModel::saveCurrentAsTemplate,
                    onDeleteTemplate = viewModel::deleteTemplate,
                    onComputeDiff = viewModel::computeDiff,
                    onClearRecentUnfollowed = viewModel::clearRecentUnfollowed,
                    onShareReportCard = ::shareReportCard,
                    onImportGridPhotos = viewModel::importGridPhotos,
                    onSwapGridSlots = viewModel::swapGridSlots,
                    onClearGridSlot = viewModel::clearGridSlot,
                    onAddHashtagFolder = viewModel::addHashtagFolder,
                    onRotateHashtagFolder = viewModel::rotateHashtagFolder,
                    onDeleteHashtagFolder = viewModel::deleteHashtagFolder,
                    onAddCalendarItem = viewModel::addCalendarItem,
                    onToggleCalendarDone = viewModel::toggleCalendarDone,
                    onDeleteCalendarItem = viewModel::deleteCalendarItem,
                    onUpdateReminder = viewModel::updateReminder,
                    hasInstagramSession = webController.hasSessionCookie,
                    onDownloadMediaUrl = viewModel::downloadDirectMediaUrl,
                    onOpenUrlInScanner = { url, autoCapture ->
                        viewModel.closeProHub()
                        viewModel.enterInstagramScanner()
                        webController.openInstagramUrl(url, autoCapture = autoCapture)
                    },
                    onCaptureFromActiveScanner = {
                        viewModel.closeProHub()
                        viewModel.enterInstagramScanner()
                        webController.detectCurrentPageMedia()
                    },
                    onDeleteMediaRecord = viewModel::deleteMediaRecord,
                    onCleanMissingMediaRecords = viewModel::cleanMissingMediaRecords,
                    onClearAllMediaRecords = viewModel::clearAllMediaRecords,
                    onAddQuickNote = viewModel::addQuickNote,
                    onToggleQuickNotePin = viewModel::toggleQuickNotePin,
                    onDeleteQuickNote = viewModel::deleteQuickNote,
                    onAddGrowthCampaign = viewModel::addGrowthCampaign,
                    onToggleGrowthCampaignActive = viewModel::toggleGrowthCampaignActive,
                    onDeleteGrowthCampaign = viewModel::deleteGrowthCampaign,
                    onLaunchGrowthCampaign = viewModel::launchGrowthCampaignInAutomation,
                    onToggleGrowthMission = viewModel::toggleGrowthMission,
                    activePowerTab = activePowerTab,
                    speedSnapshot = speedSnapshot,
                    isBoostingSpeed = isBoostingSpeed,
                    lastFreedBytesText = lastFreedBytesText,
                    checkedAuditIds = checkedAuditIds,
                    onSelectPowerTab = viewModel::selectPowerTab,
                    onRefreshSpeed = viewModel::refreshSpeedMetrics,
                    onBoostSpeed = viewModel::boostAppSpeed,
                    onToggleAuditCheck = viewModel::toggleAuditCheck,
                    onResetAuditChecks = viewModel::resetAuditChecks,
                    onSelectThemeMode = viewModel::setThemeMode,
                    onSelectPalette = viewModel::setThemePalette,
                    onSelectLanguage = viewModel::setLanguage,
                    onSelectProfile = viewModel::selectProfile,
                    onAddProfile = viewModel::addProfile,
                    onDeleteProfile = viewModel::deleteProfile,
                    onConfigurePin = viewModel::configureAppLockPin,
                    onUpdateAppLock = viewModel::updateAppLock,
                    onRefreshWidget = { viewModel.refreshHomeWidget(notify = true) },
                    onOpenPaywall = { feature -> viewModel.openPaywall(feature) },
                    onExportBackupJson = { shareText(viewModel.buildFullBackupJson(), "application/json", "TakipAnaliz Yedek.json") },
                    onImportBackupJson = { backupImportLauncher.launch(arrayOf("application/json", "text/plain", "*/*")) },
                    onExportWhitelistTxt = { shareText(viewModel.buildWhitelistTxt(), "text/plain", "TakipAnaliz Beyaz Liste.txt") },
                    onBulkImportWhitelist = viewModel::importWhitelistFromText,
                    onReplayOnboarding = viewModel::reopenOnboarding,
                    onOpenPrivacy = { viewModel.openLegalDialog("Gizlilik Politikası", LegalTexts.PRIVACY_POLICY) },
                    onOpenTerms = { viewModel.openLegalDialog("Kullanım Koşulları", LegalTexts.TERMS_OF_USE) },
                    onOpenDataSafety = { viewModel.openLegalDialog("Google Play Veri Güvenliği", LegalTexts.DATA_SAFETY) },
                    onShareApp = ::shareAppInvite,
                    onSendFeedback = ::sendFeedbackEmail,
                    onResetAllData = viewModel::resetAllLocalData,
                    onNotify = { msg, isErr -> viewModel.showToast(msg, isErr) },
                    onClose = viewModel::closeProHub
                )
                SnackbarHost(
                    hostState = snackbarHostState,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                        .padding(bottom = 12.dp)
                ) { data ->
                    Snackbar(
                        snackbarData = data,
                        containerColor = if (uiState.isStatusError) {
                            MaterialTheme.colorScheme.errorContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerHigh
                        },
                        contentColor = if (uiState.isStatusError) {
                            MaterialTheme.colorScheme.onErrorContainer
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        }
                    )
                }
            }
        }

        if (showAdminPanel) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .zIndex(6f)
                    .pointerInput(Unit) {}
            ) {
                AdminPanelScreen(
                    unfollowerInfo = unfollowerScriptInfo,
                    automationInfo = automationScriptInfo,
                    unfollowerCode = adminUnfollowerCode,
                    automationCode = adminAutomationCode,
                    onSaveUnfollower = viewModel::saveCustomUnfollowerScript,
                    onResetUnfollower = viewModel::resetUnfollowerScriptToDefault,
                    onSaveAutomation = viewModel::saveCustomAutomationScript,
                    onResetAutomation = viewModel::resetAutomationScriptToDefault,
                    onImportFileToEditor = viewModel::readScriptFileForAdmin,
                    onNotify = { msg, isErr -> viewModel.showToast(msg, isErr) },
                    themeMode = uiState.themeMode,
                    onToggleTheme = viewModel::cycleThemeMode,
                    onClose = viewModel::closeAdminPanel
                )
                SnackbarHost(
                    hostState = snackbarHostState,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                        .padding(bottom = 12.dp)
                ) { data ->
                    Snackbar(
                        snackbarData = data,
                        containerColor = if (uiState.isStatusError) {
                            MaterialTheme.colorScheme.errorContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerHigh
                        },
                        contentColor = if (uiState.isStatusError) {
                            MaterialTheme.colorScheme.onErrorContainer
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        }
                    )
                }
            }
        }

        if (showPaywall) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .zIndex(7f)
                    .pointerInput(Unit) {}
            ) {
                ProPaywallSheet(
                    billingState = billingState,
                    isProActive = isProActive,
                    isPreviewEnabled = rules.proPreviewEnabled,
                    highlightedFeature = paywallHighlight,
                    onSelectPurchase = { activity, plan ->
                        viewModel.billingManager.launchPurchase(activity, plan) { msg, isErr ->
                            viewModel.showToast(msg, isErr)
                        }
                    },
                    onRestorePurchases = {
                        viewModel.billingManager.queryExistingPurchases { msg ->
                            viewModel.showToast(msg, false)
                        }
                    },
                    onTogglePreviewMode = viewModel::toggleProPreview,
                    onOpenPrivacy = { viewModel.openLegalDialog("Gizlilik Politikası", LegalTexts.PRIVACY_POLICY) },
                    onOpenTerms = { viewModel.openLegalDialog("Kullanım Koşulları", LegalTexts.TERMS_OF_USE) },
                    onClose = viewModel::closePaywall
                )
                SnackbarHost(
                    hostState = snackbarHostState,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                        .padding(bottom = 12.dp)
                ) { data ->
                    Snackbar(
                        snackbarData = data,
                        containerColor = if (uiState.isStatusError) {
                            MaterialTheme.colorScheme.errorContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerHigh
                        },
                        contentColor = if (uiState.isStatusError) {
                            MaterialTheme.colorScheme.onErrorContainer
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        }
                    )
                }
            }
        }

        if (showOnboarding) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .zIndex(8f)
                    .pointerInput(Unit) {}
            ) {
                OnboardingOverlay(onFinish = viewModel::completeOnboarding)
            }
        }

        val activeLegal = legalDialog
        if (activeLegal != null) {
            AlertDialog(
                onDismissRequest = viewModel::closeLegalDialog,
                title = { Text(activeLegal.first, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)) },
                text = {
                    Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                        Text(
                            text = activeLegal.second,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                confirmButton = {
                    TextButton(onClick = viewModel::closeLegalDialog) {
                        Text("Anladım")
                    }
                }
            )
        }
        if (showCapturedMediaSheet) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .zIndex(9f)
                    .pointerInput(Unit) {}
            ) {
                CapturedMediaSheet(
                    items = detectedMedia,
                    isDownloading = isDownloadingMedia,
                    downloadProgress = mediaDownloadProgress,
                    statusText = mediaDownloadStatus,
                    onToggleSelect = viewModel::toggleDetectedMediaSelection,
                    onSelectAll = viewModel::selectAllDetectedMedia,
                    onDownloadSelected = viewModel::downloadSelectedMedia,
                    onRetryFailed = viewModel::retryFailedMedia,
                    onOpenVault = {
                        viewModel.closeCapturedMediaSheet()
                        viewModel.openProHub(AppHubSection.MEDIA)
                    },
                    onClose = viewModel::closeCapturedMediaSheet
                )
            }
        }

        if (showInstagramLoginSheet) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .zIndex(9.5f)
                    .pointerInput(Unit) {}
            ) {
                InstagramLoginSheet(
                    initialUsername = rememberedInstagramUsername,
                    hasActiveSession = webController.hasSessionCookie,
                    isSubmitting = isSubmittingLogin,
                    statusMessage = loginStatusMessage,
                    isErrorStatus = loginStatusIsError,
                    onSubmitAutoLogin = { username, password, rememberUser ->
                        viewModel.setRememberedInstagramUsername(username, rememberUser)
                        viewModel.updateLoginFlowStatus(true, "Resmi Instagram girişine bağlanılıyor…", false)
                        viewModel.enterInstagramScanner()
                        webController.startInstagramAutoLogin(username, password) { state, msg ->
                            when (state) {
                                "progress" -> viewModel.updateLoginFlowStatus(true, msg, false)
                                "success" -> {
                                    viewModel.closeInstagramLoginSheet()
                                    viewModel.enterInstagramScanner()
                                    viewModel.showToast(msg, false)
                                }
                                "2fa", "manual" -> {
                                    viewModel.closeInstagramLoginSheet()
                                    viewModel.enterInstagramScanner()
                                    viewModel.showToast(msg, false)
                                }
                                else -> {
                                    viewModel.updateLoginFlowStatus(false, msg, true)
                                }
                            }
                        }
                    },
                    onOpenManualLogin = {
                        viewModel.closeInstagramLoginSheet()
                        viewModel.enterInstagramScanner()
                        webController.openOfficialLoginPage()
                        viewModel.showToast("Resmi Instagram giriş ekranı açıldı.", false)
                    },
                    onClose = viewModel::closeInstagramLoginSheet
                )
            }
        }

        if (isAppLocked && appLock.isEnabled && isProActive) {
            val canBio = hostActivity?.let { AppLockHelper.canUseBiometric(it) } == true
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .zIndex(10f)
                    .pointerInput(Unit) {}
            ) {
                AppLockOverlay(
                    lockSettings = appLock,
                    canUseBiometric = canBio,
                    onVerifyPin = viewModel::verifyPin,
                    onRequestBiometric = {
                        val act = hostActivity ?: return@AppLockOverlay
                        AppLockHelper.showBiometricPrompt(
                            activity = act,
                            title = AppStrings.pick(language, "TakipAnaliz Kilidi", "Unlock TakipAnaliz"),
                            subtitle = AppStrings.pick(language, "Devam etmek için doğrulayın", "Verify to continue"),
                            negativeButtonText = AppStrings.pick(language, "PIN Kullan", "Use PIN"),
                            onSuccess = viewModel::unlockApp,
                            onError = { msg -> viewModel.showToast(msg, true) }
                        )
                    },
                    onUnlocked = viewModel::unlockApp
                )
            }
        }
    }
}

@Composable
private fun ModernTwoTabBottomBar(
    selected: AppDestination,
    onSelect: (AppDestination) -> Unit
) {
    val lang = LocalAppLanguage.current
    val activeGradient = Brush.linearGradient(
        listOf(
            MaterialTheme.colorScheme.primary,
            MaterialTheme.colorScheme.secondary
        )
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding()
            .padding(horizontal = 24.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 360.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surface)
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape)
                .padding(5.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            AppDestination.entries.forEach { dest ->
                val isSelected = selected == dest
                val navLabel = if (dest == AppDestination.LIVE) AppStrings.navScan(lang) else AppStrings.navAutomation(lang)
                val contentColor by animateColorAsState(
                    targetValue = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                    label = "tab_content_color"
                )
                Surface(
                    onClick = { onSelect(dest) },
                    shape = CircleShape,
                    color = Color.Transparent,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .clip(CircleShape)
                        .then(
                            if (isSelected) Modifier.background(activeGradient)
                            else Modifier
                        )
                        .testTag("nav_${dest.name.lowercase()}")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                    ) {
                        Icon(
                            imageVector = destinationIcon(dest, isSelected),
                            contentDescription = navLabel,
                            tint = contentColor,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = navLabel,
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = contentColor,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

private fun destinationIcon(dest: AppDestination, selected: Boolean) = when (dest) {
    AppDestination.LIVE -> if (selected) Icons.Filled.Radar else Icons.Outlined.Radar
    AppDestination.AUTOMATION -> if (selected) Icons.Filled.AutoAwesome else Icons.Outlined.AutoAwesome
}
