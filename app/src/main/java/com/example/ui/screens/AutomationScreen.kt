package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.Block
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DeleteSweep
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.OpenInBrowser
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.AutomationEventType
import com.example.data.model.AutomationLogItem
import com.example.data.model.AutomationMode
import com.example.data.model.AutomationPreset
import com.example.data.model.AutomationRuntimeState
import com.example.data.model.AutomationSettings
import com.example.data.model.AutomationTemplate
import com.example.data.model.DailyActivityPoint
import com.example.data.model.ProFeatureKey
import com.example.data.model.ProfileFollowTarget
import com.example.data.model.computeSafetyScore
import com.example.ui.components.ProTinyBadge
import com.example.ui.components.SafetyScoreCard
import com.example.ui.components.SectionHeaderRow
import com.example.ui.components.WeeklyActivityChartCard
import com.example.ui.components.formatEpochMillis
import kotlinx.coroutines.delay
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AutomationScreen(
    settings: AutomationSettings,
    runtime: AutomationRuntimeState,
    dailyLikesUsed: Int,
    dailyFeedLikes: Int,
    dailyStoryLikes: Int,
    dailyFollowsUsed: Int,
    totalLikesAllTime: Int,
    totalFollowsAllTime: Int,
    detectedProfileUsername: String?,
    whitelist: Set<String>,
    logs: List<AutomationLogItem>,
    weeklyActivity: List<DailyActivityPoint>,
    templates: List<AutomationTemplate> = emptyList(),
    isProActive: Boolean,
    onSettingsChange: (AutomationSettings) -> Unit,
    onApplyPreset: (AutomationPreset) -> Unit,
    onApplyTemplate: (AutomationTemplate) -> Unit = {},
    onAddWhitelist: (String) -> Unit,
    onRemoveWhitelist: (String) -> Unit,
    onStart: () -> Unit,
    onPauseToggle: () -> Unit,
    onStop: () -> Unit,
    onOpenLiveTab: () -> Unit,
    onClearLogs: () -> Unit,
    onExportLogsCsv: () -> Unit,
    onOpenPaywall: (ProFeatureKey) -> Unit,
    onOpenProHub: () -> Unit,
    onOpenMediaVault: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val isFollowMode = settings.mode == AutomationMode.PROFILE_FOLLOW
    val safetyScore = remember(settings) { computeSafetyScore(settings) }
    val activeDailyUsed = if (isFollowMode) dailyFollowsUsed else dailyLikesUsed
    val activeSessionUsed = if (isFollowMode) runtime.sessionFollows else runtime.sessionLikes
    val activeTotalAllTime = if (isFollowMode) totalFollowsAllTime else totalLikesAllTime
    val dailyRatio = if (settings.dailyLimit > 0) {
        (activeDailyUsed.toFloat() / settings.dailyLimit.toFloat()).coerceIn(0f, 1f)
    } else 0f
    val sessionRatio = if (settings.sessionLimit > 0) {
        (activeSessionUsed.toFloat() / settings.sessionLimit.toFloat()).coerceIn(0f, 1f)
    } else 0f

    val animDaily by animateFloatAsState(dailyRatio, spring(), label = "daily_ring")
    val animSession by animateFloatAsState(sessionRatio, spring(), label = "session_ring")
    val reachedDailyLimit = activeDailyUsed >= settings.dailyLimit
    val nearDailyLimit = !reachedDailyLimit && dailyRatio >= 0.8f

    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(runtime.isRunning) {
        while (runtime.isRunning) {
            nowMillis = System.currentTimeMillis()
            delay(1000L)
        }
    }

    val elapsedSec = if (runtime.isRunning && runtime.sessionStartedAtMillis > 0L) {
        ((nowMillis - runtime.sessionStartedAtMillis) / 1000L).coerceAtLeast(1L)
    } else 0L
    val ratePerMin = if (elapsedSec >= 10L && activeSessionUsed > 0) {
        (activeSessionUsed * 60f / elapsedSec.toFloat())
    } else {
        val avgDelay = (settings.minDelaySec + settings.maxDelaySec) / 2f + if (settings.mode == AutomationMode.REELS) settings.dwellBeforeLikeSec else 0
        if (avgDelay > 0f) 60f / avgDelay else 0f
    }
    val remainingCount = (settings.sessionLimit - activeSessionUsed).coerceAtLeast(0)
    val etaSeconds = if (ratePerMin > 0.1f && remainingCount > 0) {
        ((remainingCount / ratePerMin) * 60f).toInt()
    } else 0

    val pulseTransition = rememberInfiniteTransition(label = "live_pulse")
    val pulseScale by pulseTransition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.25f,
        animationSpec = infiniteRepeatable(tween(900, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "pulse_scale"
    )

    var whitelistExpanded by remember { mutableStateOf(false) }
    var advancedExpanded by remember { mutableStateOf(false) }
    var newWhitelistInput by remember { mutableStateOf("") }
    var logFilter by remember { mutableStateOf("Tümü") }

    val filteredLogs = remember(logs, logFilter) {
        when (logFilter) {
            "Beğeni" -> logs.filter { it.eventType == AutomationEventType.FEED_LIKE || it.eventType == AutomationEventType.STORY_LIKE }
            "Takip" -> logs.filter { it.eventType == AutomationEventType.FOLLOW }
            "Atlanan" -> logs.filter { it.eventType == AutomationEventType.SKIPPED_WHITELIST }
            "Uyarı" -> logs.filter { it.eventType == AutomationEventType.LIMIT_REACHED || it.eventType == AutomationEventType.BLOCKED || it.eventType == AutomationEventType.ERROR }
            else -> logs
        }
    }

    val heroGradient = Brush.linearGradient(
        listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.secondary)
    )

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Modern Mission-Control Cockpit Card
        item(key = "hero_cockpit") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(26.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(
                                MaterialTheme.colorScheme.surfaceContainerHigh,
                                MaterialTheme.colorScheme.surface,
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.28f)
                            )
                        )
                    )
                    .border(
                        width = 1.dp,
                        color = if (runtime.isRunning) MaterialTheme.colorScheme.primary.copy(alpha = 0.5f) else MaterialTheme.colorScheme.outlineVariant,
                        shape = RoundedCornerShape(26.dp)
                    )
                    .padding(18.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    // Header Status Strip
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .scale(if (runtime.isRunning && !runtime.isPaused) pulseScale else 1f)
                                    .clip(CircleShape)
                                    .background(
                                        when {
                                            reachedDailyLimit -> MaterialTheme.colorScheme.error
                                            runtime.isRunning && runtime.isPaused -> MaterialTheme.colorScheme.secondary
                                            runtime.isRunning -> MaterialTheme.colorScheme.tertiary
                                            else -> MaterialTheme.colorScheme.primary
                                        }
                                    )
                            )
                            Text(
                                text = when {
                                    runtime.isRunning && runtime.isOnBreak -> "AKILLI MOLA AKTİF"
                                    runtime.isRunning && runtime.isPaused -> "DURAKLATILDI"
                                    runtime.isRunning -> "CANLI ÇALIŞIYOR"
                                    reachedDailyLimit -> "GÜNLÜK LİMİT DOLDU"
                                    else -> "OTOMASYON STÜDYOSU"
                                },
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f)
                        ) {
                            Text(
                                text = "Toplam $activeTotalAllTime",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    // Concentric Dual Ring + Telemetry Metrics
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        val trackColor = MaterialTheme.colorScheme.surfaceVariant
                        val primaryRingStart = if (reachedDailyLimit) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                        val primaryRingEnd = if (reachedDailyLimit) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.secondary
                        val sessionRingColor = MaterialTheme.colorScheme.tertiary

                        Box(modifier = Modifier.size(116.dp), contentAlignment = Alignment.Center) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val outerStroke = 10.dp.toPx()
                                val innerInset = 15.dp.toPx()
                                val innerStroke = 6.dp.toPx()
                                drawArc(
                                    color = trackColor,
                                    startAngle = 0f,
                                    sweepAngle = 360f,
                                    useCenter = false,
                                    style = Stroke(outerStroke, cap = StrokeCap.Round)
                                )
                                drawArc(
                                    brush = Brush.sweepGradient(listOf(primaryRingStart, primaryRingEnd, primaryRingStart)),
                                    startAngle = -90f,
                                    sweepAngle = animDaily * 360f,
                                    useCenter = false,
                                    style = Stroke(outerStroke, cap = StrokeCap.Round)
                                )
                                drawArc(
                                    color = trackColor.copy(alpha = 0.6f),
                                    startAngle = 0f,
                                    sweepAngle = 360f,
                                    useCenter = false,
                                    topLeft = androidx.compose.ui.geometry.Offset(innerInset, innerInset),
                                    size = androidx.compose.ui.geometry.Size(size.width - innerInset * 2, size.height - innerInset * 2),
                                    style = Stroke(innerStroke, cap = StrokeCap.Round)
                                )
                                drawArc(
                                    color = sessionRingColor,
                                    startAngle = -90f,
                                    sweepAngle = animSession * 360f,
                                    useCenter = false,
                                    topLeft = androidx.compose.ui.geometry.Offset(innerInset, innerInset),
                                    size = androidx.compose.ui.geometry.Size(size.width - innerInset * 2, size.height - innerInset * 2),
                                    style = Stroke(innerStroke, cap = StrokeCap.Round)
                                )
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "$activeDailyUsed",
                                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                                    color = if (reachedDailyLimit) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "/ ${settings.dailyLimit} gün",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                CockpitMetric("Oturum", "$activeSessionUsed/${settings.sessionLimit}", MaterialTheme.colorScheme.tertiary, Modifier.weight(1f))
                                CockpitMetric("Hız/dk", String.format(Locale.US, "%.1f", ratePerMin), MaterialTheme.colorScheme.primary, Modifier.weight(1f))
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                CockpitMetric(
                                    label = if (runtime.isRunning) "Kalan Süre" else "Tahmini",
                                    value = formatDurationShort(etaSeconds),
                                    accent = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.weight(1f)
                                )
                                CockpitMetric(
                                    label = if (isFollowMode) "Takip" else "Skor",
                                    value = if (isFollowMode) dailyFollowsUsed.toString() else "${safetyScore.score}/100",
                                    accent = if (safetyScore.score >= 80) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    // Action Breakdown Pill Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        BreakdownChip("Gönderi", "$dailyFeedLikes", MaterialTheme.colorScheme.primary, Modifier.weight(1f))
                        BreakdownChip("Hikaye", "$dailyStoryLikes", MaterialTheme.colorScheme.secondary, Modifier.weight(1f))
                        BreakdownChip("Takip", "$dailyFollowsUsed", MaterialTheme.colorScheme.tertiary, Modifier.weight(1f))
                        BreakdownChip("Atlanan", "${runtime.sessionSkipped}", MaterialTheme.colorScheme.onSurfaceVariant, Modifier.weight(1f))
                    }

                    // Active Stage Progress Timeline
                    if (runtime.isRunning) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(MaterialTheme.colorScheme.surfaceContainer)
                                .padding(horizontal = 12.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            val stagePrefix = if (runtime.comboPhase.isNotBlank()) "[${runtime.comboPhase}] " else ""
                            Text(
                                text = "$stagePrefix${runtime.statusText}" +
                                    if (runtime.nextActionSeconds > 0 && !runtime.isPaused) " (${runtime.nextActionSeconds} sn)" else "",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = formatDurationShort(elapsedSec.toInt()),
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }

        // 2. Quick Media Downloader Shortcut Banner
        item(key = "media_downloader_shortcut") {
            Surface(
                onClick = onOpenMediaVault,
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 54.dp)
                    .border(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.4f), RoundedCornerShape(18.dp))
                    .testTag("open_media_vault_from_auto")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(MaterialTheme.colorScheme.secondaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Download,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "HD Resim & Video İndirici",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Gönderi, Reels ve hikayeleri galeriye kaydet",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = "Medya indiriciyi aç",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // 3. Limit Warning Banner
        item(key = "limit_warning") {
            AnimatedVisibility(visible = reachedDailyLimit || nearDailyLimit || runtime.limitWarning != null) {
                val isCritical = reachedDailyLimit
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            if (isCritical) MaterialTheme.colorScheme.errorContainer
                            else MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f)
                        )
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.WarningAmber,
                        contentDescription = null,
                        tint = if (isCritical) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = when {
                            reachedDailyLimit -> "Günlük limite ulaşıldı ($activeDailyUsed / ${settings.dailyLimit}). Hesap güvenliği için yarını bekleyin veya limiti güncelleyin."
                            runtime.limitWarning != null -> runtime.limitWarning
                            else -> "Günlük limite yaklaşıyorsunuz ($activeDailyUsed / ${settings.dailyLimit})."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isCritical) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }
        }

        // 4. Primary Action Controls (Start / Pause / Stop / Open Browser)
        item(key = "controls") {
            if (!runtime.isRunning) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        onClick = { if (!reachedDailyLimit) onStart() },
                        shape = RoundedCornerShape(18.dp),
                        color = Color.Transparent,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 56.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(
                                if (reachedDailyLimit) {
                                    Brush.linearGradient(listOf(MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.colorScheme.surfaceVariant))
                                } else heroGradient
                            )
                            .testTag("start_automation_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.PlayArrow,
                                contentDescription = null,
                                tint = if (reachedDailyLimit) MaterialTheme.colorScheme.onSurfaceVariant else Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Otomasyonu Başlat",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (reachedDailyLimit) MaterialTheme.colorScheme.onSurfaceVariant else Color.White
                            )
                        }
                    }

                    Surface(
                        onClick = onOpenLiveTab,
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier
                            .size(56.dp)
                            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(18.dp))
                            .testTag("go_live_webview_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Outlined.OpenInBrowser,
                                contentDescription = "Tara ekranına git",
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onPauseToggle,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 52.dp)
                            .testTag("pause_automation_button")
                    ) {
                        Icon(
                            imageVector = if (runtime.isPaused) Icons.Filled.PlayArrow else Icons.Filled.Pause,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (runtime.isPaused) "Devam Et" else "Duraklat")
                    }
                    Button(
                        onClick = onStop,
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.error,
                            contentColor = MaterialTheme.colorScheme.onError
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 52.dp)
                            .testTag("stop_automation_button")
                    ) {
                        Icon(Icons.Filled.Stop, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Durdur")
                    }
                }
            }
        }

        // 5. Modern 6-Mode Studio Grid (FEED, STORIES, COMBO, PROFILE_FOLLOW, REELS, EXPLORE)
        item(key = "mode_cards") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Otomasyon Modu (6 Mod)",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ModeSelectCard(
                        title = "Gönderiler",
                        subtitle = "Ana sayfa akışı",
                        icon = Icons.Filled.Favorite,
                        selected = settings.mode == AutomationMode.FEED,
                        enabled = !runtime.isRunning,
                        accent = MaterialTheme.colorScheme.primary,
                        onClick = { onSettingsChange(settings.copy(mode = AutomationMode.FEED)) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("auto_mode_feed")
                    )
                    ModeSelectCard(
                        title = "Hikayeler",
                        subtitle = "Hikaye aç & beğen",
                        icon = Icons.Filled.AutoAwesome,
                        selected = settings.mode == AutomationMode.STORIES,
                        enabled = !runtime.isRunning,
                        accent = MaterialTheme.colorScheme.secondary,
                        onClick = { onSettingsChange(settings.copy(mode = AutomationMode.STORIES)) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("auto_mode_stories")
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ModeSelectCard(
                        title = "Kombine Mod",
                        subtitle = "Hikaye + gönderi",
                        icon = Icons.Filled.Bolt,
                        selected = settings.mode == AutomationMode.COMBO,
                        enabled = !runtime.isRunning,
                        accent = MaterialTheme.colorScheme.primary,
                        showProBadge = true,
                        isProLocked = !isProActive,
                        onClick = {
                            if (isProActive) onSettingsChange(settings.copy(mode = AutomationMode.COMBO))
                            else onOpenPaywall(ProFeatureKey.COMBO_MODE)
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("auto_mode_combo")
                    )
                    ModeSelectCard(
                        title = "Profil Takip",
                        subtitle = "Takipçi / takip",
                        icon = Icons.Filled.PersonAdd,
                        selected = settings.mode == AutomationMode.PROFILE_FOLLOW,
                        enabled = !runtime.isRunning,
                        accent = MaterialTheme.colorScheme.tertiary,
                        showProBadge = true,
                        isProLocked = !isProActive,
                        onClick = {
                            if (isProActive) onSettingsChange(settings.copy(mode = AutomationMode.PROFILE_FOLLOW))
                            else onOpenPaywall(ProFeatureKey.PROFILE_FOLLOW)
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("auto_mode_profile_follow")
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ModeSelectCard(
                        title = "Reels Akışı",
                        subtitle = "İzle & doğal beğen",
                        icon = Icons.Filled.VideoLibrary,
                        selected = settings.mode == AutomationMode.REELS,
                        enabled = !runtime.isRunning,
                        accent = MaterialTheme.colorScheme.secondary,
                        showProBadge = true,
                        isProLocked = !isProActive,
                        onClick = {
                            if (isProActive) onSettingsChange(settings.copy(mode = AutomationMode.REELS))
                            else onOpenPaywall(ProFeatureKey.REELS_EXPLORE_AUTO)
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("auto_mode_reels")
                    )
                    ModeSelectCard(
                        title = "Keşfet / #",
                        subtitle = "Etiket hedefleme",
                        icon = Icons.Filled.Explore,
                        selected = settings.mode == AutomationMode.EXPLORE,
                        enabled = !runtime.isRunning,
                        accent = MaterialTheme.colorScheme.tertiary,
                        showProBadge = true,
                        isProLocked = !isProActive,
                        onClick = {
                            if (isProActive) onSettingsChange(settings.copy(mode = AutomationMode.EXPLORE))
                            else onOpenPaywall(ProFeatureKey.REELS_EXPLORE_AUTO)
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("auto_mode_explore")
                    )
                }

                // Dynamic Target Panel for PROFILE_FOLLOW
                AnimatedVisibility(visible = settings.mode == AutomationMode.PROFILE_FOLLOW) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.45f), RoundedCornerShape(20.dp)),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("Hedef Liste Seçimi", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                ProfileFollowTarget.entries.forEach { target ->
                                    val selected = settings.followTarget == target
                                    Surface(
                                        onClick = { if (!runtime.isRunning) onSettingsChange(settings.copy(followTarget = target)) },
                                        shape = CircleShape,
                                        color = if (selected) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.surfaceContainer,
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                            .testTag("follow_target_${target.name.lowercase()}")
                                    ) {
                                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 10.dp)) {
                                            Text(
                                                text = target.label,
                                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium),
                                                color = if (selected) MaterialTheme.colorScheme.onTertiary else MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }
                            }
                            OutlinedTextField(
                                value = settings.targetUsername,
                                onValueChange = { raw -> onSettingsChange(settings.copy(targetUsername = raw.trim().removePrefix("@"))) },
                                enabled = !runtime.isRunning,
                                label = { Text("Hedef kullanıcı adı (opsiyonel)") },
                                placeholder = { Text(if (detectedProfileUsername != null) "Açık profil: @$detectedProfileUsername" else "orn_kullanici") },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("follow_target_username_input")
                            )
                        }
                    }
                }

                // Dynamic Target Panel for EXPLORE / Hashtag
                AnimatedVisibility(visible = settings.mode == AutomationMode.EXPLORE) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.45f), RoundedCornerShape(20.dp)),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Keşfet / Hashtag Hedefi", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                            OutlinedTextField(
                                value = settings.targetHashtag,
                                onValueChange = { raw -> onSettingsChange(settings.copy(targetHashtag = raw.trim().removePrefix("#"))) },
                                enabled = !runtime.isRunning,
                                label = { Text("Hashtag (opsiyonel)") },
                                placeholder = { Text("istanbul, teknoloji, fotograf") },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("explore_hashtag_input")
                            )
                            Text(
                                text = "Boş bırakırsanız genel Keşfet akışı kullanılır.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // 6. One-Tap Quick Templates Strip
        if (templates.isNotEmpty()) {
            item(key = "quick_templates") {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Hızlı Görev Şablonları",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(templates, key = { it.id }) { tpl ->
                            FilterChip(
                                selected = false,
                                enabled = !runtime.isRunning,
                                onClick = { onApplyTemplate(tpl) },
                                label = { Text(tpl.name, maxLines = 1) },
                                modifier = Modifier.heightIn(min = 48.dp)
                            )
                        }
                    }
                }
            }
        }

        // 7. Safety Score Card
        item(key = "safety_score") {
            SafetyScoreCard(scoreInfo = safetyScore)
        }

        // 8. Presets, Limits & Humanization Controls
        item(key = "config_card") {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(22.dp)),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Outlined.Speed, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                        Text(
                            text = "Hız Profili & Limitler",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        AutomationPreset.entries.forEach { preset ->
                            val selected = settings.preset == preset
                            val isProPreset = preset == AutomationPreset.FAST || preset == AutomationPreset.CUSTOM
                            val locked = isProPreset && !isProActive
                            Surface(
                                onClick = {
                                    if (!runtime.isRunning) {
                                        if (locked) onOpenPaywall(ProFeatureKey.FAST_CUSTOM_PRESETS)
                                        else onApplyPreset(preset)
                                    }
                                },
                                shape = CircleShape,
                                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainer,
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("preset_${preset.name.lowercase()}")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center,
                                    modifier = Modifier.padding(horizontal = 4.dp)
                                ) {
                                    if (locked) {
                                        Icon(Icons.Filled.Lock, contentDescription = "Pro", tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(11.dp))
                                        Spacer(modifier = Modifier.width(2.dp))
                                    }
                                    Text(
                                        text = preset.label,
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium),
                                        color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        LimitNumberStepper(
                            label = "Oturum Limiti",
                            value = settings.sessionLimit,
                            min = 1,
                            max = 100,
                            step = 5,
                            enabled = !runtime.isRunning,
                            onChange = { next ->
                                val targetPreset = if (isProActive) AutomationPreset.CUSTOM else settings.preset
                                onSettingsChange(settings.copy(sessionLimit = next, preset = targetPreset))
                            },
                            modifier = Modifier.weight(1f)
                        )
                        LimitNumberStepper(
                            label = "Günlük Limit",
                            value = settings.dailyLimit,
                            min = 1,
                            max = 200,
                            step = 5,
                            enabled = !runtime.isRunning,
                            onChange = { next ->
                                if (next > 35 && !isProActive) {
                                    onOpenPaywall(ProFeatureKey.HIGH_LIMITS)
                                } else {
                                    val targetPreset = if (isProActive) AutomationPreset.CUSTOM else settings.preset
                                    onSettingsChange(settings.copy(dailyLimit = next, preset = targetPreset))
                                }
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        LimitNumberStepper(
                            label = "Min Bekleme (sn)",
                            value = settings.minDelaySec,
                            min = 3,
                            max = 120,
                            step = 1,
                            enabled = !runtime.isRunning,
                            onChange = { nextMin ->
                                val adjustedMax = maxOf(nextMin, settings.maxDelaySec)
                                onSettingsChange(settings.copy(minDelaySec = nextMin, maxDelaySec = adjustedMax, preset = AutomationPreset.CUSTOM))
                            },
                            modifier = Modifier.weight(1f)
                        )
                        LimitNumberStepper(
                            label = "Maks Bekleme (sn)",
                            value = settings.maxDelaySec,
                            min = settings.minDelaySec,
                            max = 180,
                            step = 1,
                            enabled = !runtime.isRunning,
                            onChange = { onSettingsChange(settings.copy(maxDelaySec = it, preset = AutomationPreset.CUSTOM)) },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // Collapsible Humanization & Smart Auto-Break Accordion
                    Surface(
                        onClick = { advancedExpanded = !advancedExpanded },
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Outlined.Tune, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                                Text(
                                    text = "İnsanlaştırma & Akıllı Mola",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold)
                                )
                            }
                            Icon(
                                imageVector = if (advancedExpanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                                contentDescription = "Gelişmiş ayarları aç/kapat"
                            )
                        }
                    }

                    AnimatedVisibility(visible = advancedExpanded) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Column {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Önce İzleme Süresi (Reels / Keşfet)", style = MaterialTheme.typography.labelMedium)
                                    Text("${settings.dwellBeforeLikeSec} sn", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.primary)
                                }
                                Slider(
                                    value = settings.dwellBeforeLikeSec.toFloat(),
                                    onValueChange = { onSettingsChange(settings.copy(dwellBeforeLikeSec = it.toInt())) },
                                    valueRange = 1f..12f,
                                    steps = 10,
                                    enabled = !runtime.isRunning
                                )
                            }
                            Column {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Doğal Beğenme Olasılığı", style = MaterialTheme.typography.labelMedium)
                                    Text("%${settings.likeProbabilityPercent}", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.tertiary)
                                }
                                Slider(
                                    value = settings.likeProbabilityPercent.toFloat(),
                                    onValueChange = { onSettingsChange(settings.copy(likeProbabilityPercent = it.toInt())) },
                                    valueRange = 30f..100f,
                                    steps = 6,
                                    enabled = !runtime.isRunning
                                )
                                Text(
                                    text = "%80 ayarı her 5 içerikten 1'ini doğal olarak izletip geçer.",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Akıllı Mola Sistemi", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold))
                                    Text("Her ${settings.breakEveryN} işlemde ${settings.breakDurationSec} sn dinlenme", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Switch(
                                    checked = settings.autoBreakEnabled,
                                    onCheckedChange = { onSettingsChange(settings.copy(autoBreakEnabled = it, preset = AutomationPreset.CUSTOM)) },
                                    enabled = !runtime.isRunning,
                                    modifier = Modifier.testTag("auto_break_switch")
                                )
                            }
                            AnimatedVisibility(visible = settings.autoBreakEnabled) {
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    LimitNumberStepper(
                                        label = "Kaç İşlemde Bir",
                                        value = settings.breakEveryN,
                                        min = 2,
                                        max = 50,
                                        step = 1,
                                        enabled = !runtime.isRunning,
                                        onChange = { onSettingsChange(settings.copy(breakEveryN = it, preset = AutomationPreset.CUSTOM)) },
                                        modifier = Modifier.weight(1f)
                                    )
                                    LimitNumberStepper(
                                        label = "Mola Süresi (sn)",
                                        value = settings.breakDurationSec,
                                        min = 10,
                                        max = 180,
                                        step = 5,
                                        enabled = !runtime.isRunning,
                                        onChange = { onSettingsChange(settings.copy(breakDurationSec = it, preset = AutomationPreset.CUSTOM)) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 9. Weekly Chart & Pro Hub Link
        item(key = "weekly_chart") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                WeeklyActivityChartCard(points = weeklyActivity)
                Surface(
                    onClick = onOpenProHub,
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp)
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp))
                        .testTag("open_advanced_analytics_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Outlined.Analytics, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                        Text(
                            text = "30 Günlük Analitik & Isı Haritası",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                            modifier = Modifier.weight(1f)
                        )
                        ProTinyBadge(isUnlocked = isProActive)
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Gelişmiş analitiği aç", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }

        // 10. Collapsible Whitelist Card
        item(key = "whitelist_card") {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(22.dp)),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Outlined.Shield, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary, modifier = Modifier.size(20.dp))
                            Column {
                                Text("Beyaz Listeyi Atla (${whitelist.size})", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold))
                                Text("Korunan hesaplar otomatik atlanır", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Switch(
                                checked = settings.skipWhitelisted,
                                onCheckedChange = { onSettingsChange(settings.copy(skipWhitelisted = it)) },
                                enabled = !runtime.isRunning,
                                modifier = Modifier.testTag("skip_whitelist_switch")
                            )
                            IconButton(onClick = { whitelistExpanded = !whitelistExpanded }) {
                                Icon(
                                    imageVector = if (whitelistExpanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                                    contentDescription = "Beyaz listeyi yönet",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    AnimatedVisibility(visible = whitelistExpanded) {
                        Column(
                            modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                OutlinedTextField(
                                    value = newWhitelistInput,
                                    onValueChange = { newWhitelistInput = it },
                                    placeholder = { Text("@kullanici_adi") },
                                    singleLine = true,
                                    shape = MaterialTheme.shapes.medium,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("whitelist_inline_input")
                                )
                                FilledTonalButton(
                                    onClick = {
                                        if (newWhitelistInput.isNotBlank()) {
                                            onAddWhitelist(newWhitelistInput)
                                            newWhitelistInput = ""
                                        }
                                    },
                                    shape = MaterialTheme.shapes.medium,
                                    modifier = Modifier
                                        .heightIn(min = 52.dp)
                                        .testTag("whitelist_inline_add")
                                ) {
                                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Ekle")
                                }
                            }
                            if (whitelist.isNotEmpty()) {
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    whitelist.sorted().forEach { name ->
                                        InputChip(
                                            selected = false,
                                            onClick = { onRemoveWhitelist(name) },
                                            label = { Text("@$name") },
                                            trailingIcon = { Icon(Icons.Outlined.Close, contentDescription = "Çıkar", modifier = Modifier.size(16.dp)) },
                                            modifier = Modifier.heightIn(min = 48.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // 11. Live Filterable Activity Logs
        item(key = "logs_header") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SectionHeaderRow(
                    title = "İşlem Günlüğü (${filteredLogs.size})",
                    subtitle = "Filtrelenebilir canlı etkinlik akışı",
                    trailing = if (logs.isNotEmpty()) {
                        {
                            Row {
                                IconButton(
                                    onClick = onExportLogsCsv,
                                    modifier = Modifier.testTag("export_automation_logs_csv_button")
                                ) {
                                    Icon(Icons.Outlined.Share, contentDescription = "CSV paylaş", tint = MaterialTheme.colorScheme.primary)
                                }
                                IconButton(
                                    onClick = onClearLogs,
                                    modifier = Modifier.testTag("clear_automation_logs_button")
                                ) {
                                    Icon(Icons.Outlined.DeleteSweep, contentDescription = "Günlüğü temizle", tint = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    } else null
                )
                if (logs.isNotEmpty()) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(listOf("Tümü", "Beğeni", "Takip", "Atlanan", "Uyarı")) { f ->
                            FilterChip(
                                selected = logFilter == f,
                                onClick = { logFilter = f },
                                label = { Text(f) },
                                modifier = Modifier.heightIn(min = 48.dp)
                            )
                        }
                    }
                }
            }
        }

        if (filteredLogs.isEmpty()) {
            item(key = "logs_empty") {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(18.dp)),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Text(
                        text = "Otomasyon başlatıldığında yapılan her beğeni, Reels izleme, takip ve uyarı burada canlı listelenir.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(18.dp)
                    )
                }
            }
        } else {
            items(items = filteredLogs, key = { it.id }) { log ->
                AutomationLogRow(log)
            }
        }
    }
}

private fun formatDurationShort(totalSeconds: Int): String {
    if (totalSeconds <= 0) return "—"
    val mins = totalSeconds / 60
    val secs = totalSeconds % 60
    return if (mins > 0) "${mins}d ${secs}s" else "${secs} sn"
}

@Composable
private fun CockpitMetric(label: String, value: String, accent: Color, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.78f))
            .padding(horizontal = 10.dp, vertical = 8.dp)
    ) {
        Text(text = value, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = accent, maxLines = 1)
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun BreakdownChip(label: String, value: String, accent: Color, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.75f),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(vertical = 7.dp, horizontal = 6.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(text = value, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = accent, maxLines = 1)
            Text(text = label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
        }
    }
}

@Composable
private fun ModeSelectCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    selected: Boolean,
    enabled: Boolean,
    accent: Color,
    showProBadge: Boolean = false,
    isProLocked: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(20.dp),
        color = if (selected) accent.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surface,
        modifier = modifier
            .heightIn(min = 84.dp)
            .border(
                width = if (selected) 1.5.dp else 1.dp,
                color = if (selected) accent else MaterialTheme.colorScheme.outlineVariant,
                shape = RoundedCornerShape(20.dp)
            )
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(if (selected) accent.copy(alpha = 0.24f) else MaterialTheme.colorScheme.surfaceContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icon, contentDescription = null, tint = if (selected) accent else MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
                }
                if (showProBadge) ProTinyBadge(isUnlocked = !isProLocked)
            }
            Column {
                Text(title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.onSurface)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

@Composable
private fun LimitNumberStepper(
    label: String,
    value: Int,
    min: Int,
    max: Int,
    step: Int,
    enabled: Boolean,
    onChange: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
            IconButton(onClick = { onChange((value - step).coerceIn(min, max)) }, enabled = enabled && value > min) {
                Icon(Icons.Filled.Remove, contentDescription = "$label azalt", modifier = Modifier.size(18.dp))
            }
            OutlinedTextField(
                value = value.toString(),
                onValueChange = { raw ->
                    val parsed = raw.filter { it.isDigit() }.toIntOrNull()
                    if (parsed != null) onChange(parsed.coerceIn(min, max))
                },
                enabled = enabled,
                singleLine = true,
                textStyle = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = { onChange((value + step).coerceIn(min, max)) }, enabled = enabled && value < max) {
                Icon(Icons.Filled.Add, contentDescription = "$label artır", modifier = Modifier.size(18.dp))
            }
        }
    }
}

@Composable
private fun AutomationLogRow(log: AutomationLogItem) {
    val (icon, tint) = when (log.eventType) {
        AutomationEventType.FEED_LIKE -> Icons.Filled.Favorite to MaterialTheme.colorScheme.primary
        AutomationEventType.STORY_LIKE -> Icons.Filled.AutoAwesome to MaterialTheme.colorScheme.secondary
        AutomationEventType.FOLLOW -> Icons.Filled.PersonAdd to MaterialTheme.colorScheme.tertiary
        AutomationEventType.SKIPPED_WHITELIST -> Icons.Outlined.Shield to MaterialTheme.colorScheme.tertiary
        AutomationEventType.LIMIT_REACHED -> Icons.Outlined.WarningAmber to MaterialTheme.colorScheme.secondary
        AutomationEventType.BLOCKED, AutomationEventType.ERROR -> Icons.Outlined.Block to MaterialTheme.colorScheme.error
        AutomationEventType.INFO -> Icons.Outlined.OpenInBrowser to MaterialTheme.colorScheme.onSurfaceVariant
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(shape = RoundedCornerShape(10.dp), color = tint.copy(alpha = 0.14f)) {
                Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.padding(8.dp).size(18.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (log.username.isNotBlank()) "@${log.username}" else log.detail,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = (if (log.username.isNotBlank()) "${log.detail} · " else "") + formatEpochMillis(log.createdAtMillis),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
