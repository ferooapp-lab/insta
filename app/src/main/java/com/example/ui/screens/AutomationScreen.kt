package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.Block
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DeleteSweep
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.OpenInBrowser
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import com.example.data.model.DailyActivityPoint
import com.example.data.model.ProFeatureKey
import com.example.data.model.ProfileFollowTarget
import com.example.data.model.computeSafetyScore
import com.example.ui.components.ProTinyBadge
import com.example.ui.components.SafetyScoreCard
import com.example.ui.components.SectionHeaderRow
import com.example.ui.components.WeeklyActivityChartCard
import com.example.ui.components.formatEpochMillis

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
    isProActive: Boolean,
    onSettingsChange: (AutomationSettings) -> Unit,
    onApplyPreset: (AutomationPreset) -> Unit,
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
    modifier: Modifier = Modifier
) {
    val isFollowMode = settings.mode == AutomationMode.PROFILE_FOLLOW
    val safetyScore = remember(settings) { computeSafetyScore(settings) }
    val activeDailyUsed = if (isFollowMode) dailyFollowsUsed else dailyLikesUsed
    val activeSessionUsed = if (isFollowMode) runtime.sessionFollows else runtime.sessionLikes
    val activeTotalAllTime = if (isFollowMode) totalFollowsAllTime else totalLikesAllTime
    val rawProgress = if (settings.dailyLimit > 0) {
        (activeDailyUsed.toFloat() / settings.dailyLimit.toFloat()).coerceIn(0f, 1f)
    } else 0f
    val animatedProgress by animateFloatAsState(
        targetValue = rawProgress,
        animationSpec = spring(),
        label = "daily_ring_progress"
    )
    val reachedDailyLimit = activeDailyUsed >= settings.dailyLimit
    val nearDailyLimit = !reachedDailyLimit && rawProgress >= 0.8f

    var whitelistExpanded by remember { mutableStateOf(false) }
    var newWhitelistInput by remember { mutableStateOf("") }

    val heroGradient = Brush.linearGradient(
        listOf(
            MaterialTheme.colorScheme.primary,
            MaterialTheme.colorScheme.secondary
        )
    )

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Modern Hero Ring Stats Card
        item(key = "hero_stats") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                MaterialTheme.colorScheme.surfaceContainerHigh,
                                MaterialTheme.colorScheme.surface
                            )
                        )
                    )
                    .border(
                        1.dp,
                        MaterialTheme.colorScheme.outlineVariant,
                        RoundedCornerShape(24.dp)
                    )
                    .padding(18.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    val ringTrack = MaterialTheme.colorScheme.surfaceVariant
                    val ringStart = if (reachedDailyLimit) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                    val ringEnd = if (reachedDailyLimit) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.secondary

                    Box(
                        modifier = Modifier.size(106.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val stroke = 10.dp.toPx()
                            drawArc(
                                color = ringTrack,
                                startAngle = 0f,
                                sweepAngle = 360f,
                                useCenter = false,
                                style = Stroke(width = stroke, cap = StrokeCap.Round)
                            )
                            drawArc(
                                brush = Brush.sweepGradient(listOf(ringStart, ringEnd, ringStart)),
                                startAngle = -90f,
                                sweepAngle = animatedProgress * 360f,
                                useCenter = false,
                                style = Stroke(width = stroke, cap = StrokeCap.Round)
                            )
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "$activeDailyUsed",
                                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                                color = if (reachedDailyLimit) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "/ ${settings.dailyLimit}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isFollowMode) "Günlük Takip" else "Günlük Beğeni",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = when {
                                        runtime.isRunning && runtime.isPaused -> "Duraklatıldı"
                                        runtime.isRunning -> "Aktif · Arka plan açık"
                                        reachedDailyLimit -> "Günlük limit doldu"
                                        nearDailyLimit -> "Limite yaklaşıldı"
                                        else -> "Arka planda çalışmaya hazır"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = when {
                                        reachedDailyLimit -> MaterialTheme.colorScheme.error
                                        runtime.isRunning -> MaterialTheme.colorScheme.primary
                                        nearDailyLimit -> MaterialTheme.colorScheme.secondary
                                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                                    }
                                )
                            }
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                            ) {
                                Text(
                                    text = "Toplam $activeTotalAllTime",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                )
                            }
                        }
                        if (isFollowMode) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                StatChip("Takip", dailyFollowsUsed.toString(), MaterialTheme.colorScheme.tertiary, Modifier.weight(1f))
                                StatChip("Beğeni", dailyLikesUsed.toString(), MaterialTheme.colorScheme.primary, Modifier.weight(1f))
                            }
                        } else {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                StatChip("Gönderi", dailyFeedLikes.toString(), MaterialTheme.colorScheme.primary, Modifier.weight(1f))
                                StatChip("Hikaye", dailyStoryLikes.toString(), MaterialTheme.colorScheme.secondary, Modifier.weight(1f))
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            StatChip("Oturum", "$activeSessionUsed/${settings.sessionLimit}", MaterialTheme.colorScheme.tertiary, Modifier.weight(1f))
                            StatChip("Atlanan", runtime.sessionSkipped.toString(), MaterialTheme.colorScheme.onSurfaceVariant, Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        // Account Safety Score Card
        item(key = "safety_score") {
            SafetyScoreCard(scoreInfo = safetyScore)
        }

        // Daily Limit Warning Banner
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

        // Modern Mode Cards (Gönderiler, Hikayeler, Profil Takip)
        item(key = "mode_cards") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ModeSelectCard(
                        title = "Gönderiler",
                        subtitle = "Ana sayfayı aç & beğen",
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
                        subtitle = "Hikayeyi aç & beğen",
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

                // Second Row: Combo Smart Mode + Profile Auto-Follow
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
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
                        subtitle = "Takipçi / takip edilen",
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

                AnimatedVisibility(visible = settings.mode == AutomationMode.PROFILE_FOLLOW) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.45f), RoundedCornerShape(20.dp)),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "Hedef Liste Seçimi",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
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
                                onValueChange = { raw ->
                                    onSettingsChange(settings.copy(targetUsername = raw.trim().removePrefix("@")))
                                },
                                enabled = !runtime.isRunning,
                                label = { Text("Hedef kullanıcı adı (opsiyonel)") },
                                placeholder = {
                                    Text(
                                        if (detectedProfileUsername != null) "Açık profil: @$detectedProfileUsername"
                                        else "orn_kullanici"
                                    )
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("follow_target_username_input")
                            )
                            Text(
                                text = if (detectedProfileUsername != null) {
                                    "Boş bırakırsanız Tara'da açık olan @$detectedProfileUsername profili kullanılır."
                                } else {
                                    "Bir kullanıcı adı yazın veya önce Tara sekmesinden hedef kişinin profilini açın."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // Primary Action Controls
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
                                    Brush.linearGradient(
                                        listOf(
                                            MaterialTheme.colorScheme.surfaceVariant,
                                            MaterialTheme.colorScheme.surfaceVariant
                                        )
                                    )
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
                            .border(
                                1.dp,
                                MaterialTheme.colorScheme.outlineVariant,
                                RoundedCornerShape(18.dp)
                            )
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
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                if (runtime.isOnBreak) {
                                    MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.72f)
                                } else {
                                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                                }
                            )
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        val phasePrefix = if (runtime.comboPhase.isNotBlank()) "[${runtime.comboPhase}] " else ""
                        Text(
                            text = if (runtime.nextActionSeconds > 0 && !runtime.isPaused) {
                                "$phasePrefix${runtime.statusText} (${runtime.nextActionSeconds} sn)"
                            } else "$phasePrefix${runtime.statusText}",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = if (runtime.isOnBreak) FontWeight.Bold else FontWeight.Medium),
                            color = if (runtime.isOnBreak) {
                                MaterialTheme.colorScheme.onSecondaryContainer
                            } else {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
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
                            Icon(
                                imageVector = Icons.Filled.Stop,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Durdur")
                        }
                    }
                }
            }
        }

        // Adjustable Limits, Pro Presets & Smart Auto-Break Card
        item(key = "config_card") {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(22.dp)),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = "Pro Hız Profili & Limitler",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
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
                                        Icon(
                                            imageVector = Icons.Filled.Lock,
                                            contentDescription = "Pro özellik",
                                            tint = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.secondary,
                                            modifier = Modifier.size(11.dp)
                                        )
                                        Spacer(modifier = Modifier.width(2.dp))
                                    }
                                    Text(
                                        text = preset.label,
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                        ),
                                        color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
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
                    if (!isProActive && settings.dailyLimit >= 35) {
                        Text(
                            text = "40+ günlük limit için TakipAnaliz Pro gerekir.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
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

                    // Smart Auto-Break Toggle & Steppers
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(MaterialTheme.colorScheme.outlineVariant)
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Akıllı Mola Sistemi",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Her ${settings.breakEveryN} işlemde ${settings.breakDurationSec} sn doğal dinlenme",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = settings.autoBreakEnabled,
                            onCheckedChange = { onSettingsChange(settings.copy(autoBreakEnabled = it, preset = AutomationPreset.CUSTOM)) },
                            enabled = !runtime.isRunning,
                            modifier = Modifier.testTag("auto_break_switch")
                        )
                    }
                    AnimatedVisibility(visible = settings.autoBreakEnabled) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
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

        // 7-Day Activity Analytics Bar Chart + 30-Day Pro Hub Link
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
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Analytics,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "30 Günlük Analitik & Isı Haritası",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                        ProTinyBadge(isUnlocked = isProActive)
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = "Gelişmiş analitiği aç",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Collapsible Whitelist Card (so users can still manage protected accounts with only 2 tabs)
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
                            Icon(
                                imageVector = Icons.Outlined.Shield,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.tertiary,
                                modifier = Modifier.size(20.dp)
                            )
                            Column {
                                Text(
                                    text = "Beyaz Listeyi Atla (${whitelist.size})",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Korunan hesaplar otomatik atlanır",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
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
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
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
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    whitelist.sorted().forEach { name ->
                                        InputChip(
                                            selected = false,
                                            onClick = { onRemoveWhitelist(name) },
                                            label = { Text("@$name") },
                                            trailingIcon = {
                                                Icon(
                                                    imageVector = Icons.Outlined.Close,
                                                    contentDescription = "Beyaz listeden çıkar",
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            },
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

        // Activity Log Header
        item(key = "logs_header") {
            SectionHeaderRow(
                title = "İşlem Günlüğü (${logs.size})",
                subtitle = "Son beğeniler, takipler ve güvenlik olayları",
                trailing = if (logs.isNotEmpty()) {
                    {
                        Row {
                            IconButton(
                                onClick = onExportLogsCsv,
                                modifier = Modifier.testTag("export_automation_logs_csv_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Share,
                                    contentDescription = "Günlüğü CSV olarak paylaş",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                            IconButton(
                                onClick = onClearLogs,
                                modifier = Modifier.testTag("clear_automation_logs_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.DeleteSweep,
                                    contentDescription = "Günlüğü temizle",
                                    tint = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                } else null
            )
        }

        if (logs.isEmpty()) {
            item(key = "logs_empty") {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(18.dp)),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Text(
                        text = "Otomasyon başlatıldığında yapılan her beğeni ve atlanan hesaplar burada listelenir.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(18.dp)
                    )
                }
            }
        } else {
            items(items = logs, key = { it.id }) { log ->
                AutomationLogRow(log)
            }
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
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(if (selected) accent.copy(alpha = 0.24f) else MaterialTheme.colorScheme.surfaceContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = if (selected) accent else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
                if (showProBadge) {
                    ProTinyBadge(isUnlocked = !isProLocked)
                }
            }
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun StatChip(label: String, value: String, accent: Color, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.72f))
            .padding(horizontal = 10.dp, vertical = 7.dp)
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = accent,
            maxLines = 1
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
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
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            IconButton(
                onClick = { onChange((value - step).coerceIn(min, max)) },
                enabled = enabled && value > min
            ) {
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
            IconButton(
                onClick = { onChange((value + step).coerceIn(min, max)) },
                enabled = enabled && value < max
            ) {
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
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = tint.copy(alpha = 0.14f)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = tint,
                    modifier = Modifier
                        .padding(8.dp)
                        .size(18.dp)
                )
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
                    text = (if (log.username.isNotBlank()) "${log.detail} · " else "") +
                        formatEpochMillis(log.createdAtMillis),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
