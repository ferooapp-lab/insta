package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material.icons.outlined.Backup
import androidx.compose.material.icons.outlined.DeleteForever
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.HelpOutline
import androidx.compose.material.icons.outlined.Policy
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.UploadFile
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.material.icons.outlined.Fingerprint
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Restore
import androidx.compose.material.icons.outlined.Widgets
import com.example.data.model.AccountProfile
import com.example.data.model.AchievementBadge
import com.example.data.model.AdvancedAnalyticsSnapshot
import com.example.data.model.AppLanguage
import com.example.data.model.AppLockSettings
import com.example.data.model.AutomationRuleSettings
import com.example.data.model.AutomationTemplate
import com.example.data.model.ProFeatureKey
import com.example.data.model.ScrollSpeed
import com.example.data.model.ThemeMode
import com.example.data.model.ThemePalette
import com.example.data.model.WarmupPlanState
import java.util.Locale

@Composable
fun ProAnalyticsDetailSection(
    analytics: AdvancedAnalyticsSnapshot,
    achievements: List<AchievementBadge>,
    isProActive: Boolean,
    onShareReportCard: () -> Unit,
    onOpenPaywall: (ProFeatureKey) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (!isProActive) {
            ProLockedBanner(
                title = "30 Günlük Analitik & Isı Haritası",
                body = "Tüm 30 günlük trendler, saatlik aktivite ısı haritası ve aktif seri istatistiklerini Pro ile açın.",
                onUnlock = { onOpenPaywall(ProFeatureKey.ADVANCED_ANALYTICS) }
            )
        }

        // KPI Grid
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            KpiCard(
                label = "30 Gün Beğeni",
                value = if (isProActive) analytics.last30DaysLikes.toString() else "••",
                accent = MaterialTheme.colorScheme.primary,
                modifier = Modifier.weight(1f)
            )
            KpiCard(
                label = "30 Gün Takip",
                value = if (isProActive) analytics.last30DaysFollows.toString() else "••",
                accent = MaterialTheme.colorScheme.tertiary,
                modifier = Modifier.weight(1f)
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            KpiCard(
                label = "Aktif Seri",
                value = if (isProActive) "${analytics.currentStreakDays} gün" else "••",
                accent = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.weight(1f)
            )
            KpiCard(
                label = "Günlük Ort.",
                value = if (isProActive) String.format(Locale.US, "%.1f", analytics.avgActionsPerActiveDay) else "••",
                accent = MaterialTheme.colorScheme.primary,
                modifier = Modifier.weight(1f)
            )
        }

        // 24-Hour Heatmap Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(22.dp)),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "24 Saatlik Aktivite Isı Haritası",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                    )
                    if (isProActive && analytics.peakHour != null) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Text(
                                text = "Zirve ${String.format(Locale.US, "%02d:00", analytics.peakHour)}",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                }

                val maxHr = (analytics.hourlyBuckets.maxOfOrNull { it.totalCount } ?: 1).coerceAtLeast(1)
                val primary = MaterialTheme.colorScheme.primary
                val emptyCell = MaterialTheme.colorScheme.surfaceContainer

                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(64.dp)
                ) {
                    val cols = 12
                    val rows = 2
                    val gap = 4.dp.toPx()
                    val cellW = (size.width - gap * (cols - 1)) / cols
                    val cellH = (size.height - gap) / rows
                    val radius = CornerRadius(5.dp.toPx(), 5.dp.toPx())
                    analytics.hourlyBuckets.forEachIndexed { idx, bucket ->
                        val r = idx / cols
                        val c = idx % cols
                        val alpha = if (!isProActive || bucket.totalCount == 0) {
                            0.12f
                        } else {
                            (0.25f + 0.75f * (bucket.totalCount.toFloat() / maxHr.toFloat())).coerceIn(0.25f, 1f)
                        }
                        val cellColor = if (isProActive && bucket.totalCount > 0) primary.copy(alpha = alpha) else emptyCell
                        drawRoundRect(
                            color = cellColor,
                            topLeft = Offset(c * (cellW + gap), r * (cellH + gap)),
                            size = Size(cellW, cellH),
                            cornerRadius = radius
                        )
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("00:00", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("06:00", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("12:00", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("18:00", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("23:00", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        // Breakdown Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(22.dp)),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("30 Günlük Eylem Dağılımı", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                val denom = (analytics.last30DaysLikes + analytics.last30DaysFollows + analytics.last30DaysSkipped + analytics.last30DaysBlocks + analytics.last30DaysErrors).coerceAtLeast(1)
                BreakdownBar("Beğeni", if (isProActive) analytics.last30DaysLikes else 0, denom, MaterialTheme.colorScheme.primary)
                BreakdownBar("Takip", if (isProActive) analytics.last30DaysFollows else 0, denom, MaterialTheme.colorScheme.tertiary)
                BreakdownBar("Atlanan (Beyaz Liste)", if (isProActive) analytics.last30DaysSkipped else 0, denom, MaterialTheme.colorScheme.secondary)
                BreakdownBar("Engel Uyarısı", if (isProActive) analytics.last30DaysBlocks else 0, denom, MaterialTheme.colorScheme.error)
                BreakdownBar("Hata", if (isProActive) analytics.last30DaysErrors else 0, denom, MaterialTheme.colorScheme.outline)
            }
        }

        // Report Card Share Button
        OutlinedButton(
            onClick = { if (isProActive) onShareReportCard() else onOpenPaywall(ProFeatureKey.WIDGET_REPORT) },
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 50.dp)
        ) {
            Icon(Icons.Outlined.Share, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Görsel PNG Rapor Kartı Paylaş")
            Spacer(modifier = Modifier.width(6.dp))
            ProTinyBadge(isUnlocked = isProActive)
        }

        // Achievements Card (Computed from real local Room stats)
        AchievementsCard(badges = achievements)
    }
}

@Composable
private fun BreakdownBar(label: String, count: Int, denom: Int, color: Color) {
    val pct = (count.toFloat() / denom.toFloat()).coerceIn(0f, 1f)
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text("$count", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.onSurface)
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(7.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceContainer)
        ) {
            if (pct > 0f) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(pct.coerceAtLeast(0.03f))
                        .height(7.dp)
                        .clip(CircleShape)
                        .background(color)
                )
            }
        }
    }
}

@Composable
private fun KpiCard(label: String, value: String, accent: Color, modifier: Modifier) {
    Card(
        modifier = modifier
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(18.dp)),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold), color = accent)
        }
    }
}

@Composable
fun ProRulesSection(
    rules: AutomationRuleSettings,
    warmupPlan: WarmupPlanState,
    templates: List<AutomationTemplate>,
    isProActive: Boolean,
    onUpdateRules: (AutomationRuleSettings) -> Unit,
    onUpdateWarmupPlan: (WarmupPlanState) -> Unit,
    onApplyWarmupLimit: (Int) -> Unit,
    onApplyTemplate: (AutomationTemplate) -> Unit,
    onSaveTemplate: (String) -> Unit,
    onDeleteTemplate: (String) -> Unit,
    onOpenPaywall: (ProFeatureKey) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (!isProActive) {
            ProLockedBanner(
                title = "Akıllı Kurallar & Sessiz Saatler",
                body = "Gece koruması, ısınma modu, anahtar kelime kara listesi ve jitter ayarlarını Pro ile aktifleştirin.",
                onUnlock = { onOpenPaywall(ProFeatureKey.SMART_RULES) }
            )
        }

        WarmupPlanCard(
            plan = warmupPlan,
            isProActive = isProActive,
            onUpdatePlan = onUpdateWarmupPlan,
            onApplyTodayLimit = onApplyWarmupLimit,
            onOpenPaywall = onOpenPaywall
        )

        AutomationTemplatesCard(
            templates = templates,
            onApplyTemplate = onApplyTemplate,
            onSaveCurrentAsTemplate = onSaveTemplate,
            onDeleteTemplate = onDeleteTemplate
        )

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(20.dp)),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                RuleToggleRow(
                    title = "Sessiz Saatler (Gece Koruması)",
                    subtitle = "${String.format(Locale.US, "%02d:00", rules.quietStartHour)} – ${String.format(Locale.US, "%02d:00", rules.quietEndHour)} arası otomasyon başlatılmaz",
                    checked = rules.quietHoursEnabled,
                    isPro = true,
                    isProActive = isProActive,
                    onCheckedChange = {
                        if (!isProActive) onOpenPaywall(ProFeatureKey.SMART_RULES)
                        else onUpdateRules(rules.copy(quietHoursEnabled = it))
                    }
                )
                if (rules.quietHoursEnabled && isProActive) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        MiniStepper("Başlangıç", rules.quietStartHour, 0, 23, { onUpdateRules(rules.copy(quietStartHour = it)) }, Modifier.weight(1f))
                        MiniStepper("Bitiş", rules.quietEndHour, 0, 23, { onUpdateRules(rules.copy(quietEndHour = it)) }, Modifier.weight(1f))
                    }
                }
                HorizontalDividerSoft()
                MiniStepper("Günlük Başarı Hedefi", rules.dailyGoalTarget, 5, 200, { onUpdateRules(rules.copy(dailyGoalTarget = it)) }, Modifier.fillMaxWidth(), step = 5)
                HorizontalDividerSoft()
                RuleToggleRow(
                    title = "Hedefe Ulaşınca Bildirim",
                    subtitle = "Günlük hedef tamamlandığında bilgi verir",
                    checked = rules.notifyOnGoalReached,
                    isPro = false,
                    isProActive = isProActive,
                    onCheckedChange = { onUpdateRules(rules.copy(notifyOnGoalReached = it)) }
                )
                RuleToggleRow(
                    title = "Silme Öncesi Onay Koruması",
                    subtitle = "Veri sıfırlama öncesi uyarı gösterir",
                    checked = rules.confirmBeforeDestructive,
                    isPro = false,
                    isProActive = isProActive,
                    onCheckedChange = { onUpdateRules(rules.copy(confirmBeforeDestructive = it)) }
                )
            }
        }

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(20.dp)),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Gelişmiş Güvenlik Ayarları", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                    ProTinyBadge(isUnlocked = isProActive)
                }
                OutlinedTextField(
                    value = rules.blockedKeywordsRaw,
                    onValueChange = {
                        if (!isProActive) onOpenPaywall(ProFeatureKey.SMART_RULES)
                        else onUpdateRules(rules.copy(blockedKeywordsRaw = it))
                    },
                    label = { Text("Kara Liste Kelimeleri (virgülle ayırın)") },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Kaydırma Hızı", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ScrollSpeed.entries.forEach { spd ->
                        val selected = rules.scrollSpeed == spd
                        Surface(
                            onClick = {
                                if (!isProActive) onOpenPaywall(ProFeatureKey.SMART_RULES)
                                else onUpdateRules(rules.copy(scrollSpeed = spd))
                            },
                            shape = CircleShape,
                            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainer,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    spd.label,
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium),
                                    color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    MiniStepper(
                        "Jitter (%)",
                        rules.jitterPercent,
                        0,
                        50,
                        { if (!isProActive) onOpenPaywall(ProFeatureKey.SMART_RULES) else onUpdateRules(rules.copy(jitterPercent = it)) },
                        Modifier.weight(1f),
                        step = 5
                    )
                    MiniStepper(
                        "Maks Hata",
                        rules.maxConsecutiveErrors,
                        1,
                        15,
                        { if (!isProActive) onOpenPaywall(ProFeatureKey.SMART_RULES) else onUpdateRules(rules.copy(maxConsecutiveErrors = it)) },
                        Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
fun ProSettingsSection(
    themeMode: ThemeMode,
    palette: ThemePalette,
    language: AppLanguage,
    isProActive: Boolean,
    rules: AutomationRuleSettings,
    appLock: AppLockSettings,
    profiles: List<AccountProfile>,
    activeProfileId: String,
    whitelistCount: Int,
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
    onResetAllData: () -> Unit
) {
    var showBulkDialog by remember { mutableStateOf(false) }
    var bulkInput by remember { mutableStateOf("") }
    var showResetConfirm by remember { mutableStateOf(false) }
    var showPinDialog by remember { mutableStateOf(false) }
    var pinInput by remember { mutableStateOf("") }

    if (showPinDialog) {
        AlertDialog(
            onDismissRequest = { showPinDialog = false },
            title = { Text("4 Haneli Uygulama PIN'i") },
            text = {
                OutlinedTextField(
                    value = pinInput,
                    onValueChange = { raw -> pinInput = raw.filter { it.isDigit() }.take(4) },
                    label = { Text("4 haneli PIN belirleyin") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(
                    enabled = pinInput.length == 4,
                    onClick = {
                        onConfigurePin(pinInput)
                        pinInput = ""
                        showPinDialog = false
                    }
                ) { Text("Kaydet") }
            },
            dismissButton = {
                TextButton(onClick = { showPinDialog = false }) { Text("İptal") }
            }
        )
    }

    if (showBulkDialog) {
        AlertDialog(
            onDismissRequest = { showBulkDialog = false },
            title = { Text("Toplu Beyaz Liste İçe Aktar") },
            text = {
                OutlinedTextField(
                    value = bulkInput,
                    onValueChange = { bulkInput = it },
                    placeholder = { Text("@arkadas1, @arkadas2\narkadas3") },
                    minLines = 4,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onBulkImportWhitelist(bulkInput)
                        bulkInput = ""
                        showBulkDialog = false
                    }
                ) { Text("Ekle") }
            },
            dismissButton = {
                TextButton(onClick = { showBulkDialog = false }) { Text("İptal") }
            }
        )
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            title = { Text("Tüm Verileri Sıfırla") },
            text = { Text("Tarama geçmişi, beyaz liste ve otomasyon günlükleri cihazdan kalıcı olarak silinecek. Onaylıyor musunuz?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showResetConfirm = false
                        onResetAllData()
                    }
                ) { Text("Sıfırla", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) { Text("Vazgeç") }
            }
        )
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Membership Status Card
        Card(
            onClick = { onOpenPaywall(null) },
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f), RoundedCornerShape(20.dp)),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(Icons.Filled.WorkspacePremium, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(28.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        if (isProActive) "TakipAnaliz Pro Aktif" else "TakipAnaliz Pro'ya Yükselt",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(
                        if (isProActive) "Tüm Premium özellikler açık · Aboneliği yönet" else "Aylık, yıllık ve ömür boyu Google Play planları",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Theme & 4 Color Palettes
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(20.dp)),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Görünüm & Tema Paleti", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ThemeMode.entries.forEach { m ->
                        val selected = themeMode == m
                        Surface(
                            onClick = { onSelectThemeMode(m) },
                            shape = CircleShape,
                            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainer,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    m.label,
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium),
                                    color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
                ThemePalette.entries.forEach { p ->
                    val selected = palette == p
                    val locked = p.isPro && !isProActive
                    val swatch = when (p) {
                        ThemePalette.CORAL -> Color(0xFFFF4D6D)
                        ThemePalette.SAPPHIRE -> Color(0xFF4F8CFF)
                        ThemePalette.EMERALD -> Color(0xFF10B981)
                        ThemePalette.AMETHYST -> Color(0xFFA855F7)
                        ThemePalette.GOLD -> Color(0xFFE5B869)
                    }
                    Surface(
                        onClick = { onSelectPalette(p) },
                        shape = RoundedCornerShape(14.dp),
                        color = if (selected) swatch.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.55f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                            .border(
                                width = if (selected) 1.5.dp else 0.dp,
                                color = if (selected) swatch else Color.Transparent,
                                shape = RoundedCornerShape(14.dp)
                            )
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(modifier = Modifier.size(22.dp).clip(CircleShape).background(swatch))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(p.label, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                                    if (p.isPro) ProTinyBadge(isUnlocked = isProActive)
                                }
                                Text(p.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            if (selected) {
                                Icon(Icons.Filled.Check, contentDescription = "Seçili", tint = swatch)
                            } else if (locked) {
                                Icon(Icons.Filled.Lock, contentDescription = "Pro", tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
        }

        // Multi-Account Profiles Card
        MultiAccountCard(
            profiles = profiles,
            activeProfileId = activeProfileId,
            isProActive = isProActive,
            onSelectProfile = onSelectProfile,
            onAddProfile = onAddProfile,
            onDeleteProfile = onDeleteProfile,
            onOpenPaywall = { onOpenPaywall(it) }
        )

        // Language & Security Lock Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(20.dp)),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Outlined.Language, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Text("Dil / Language", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AppLanguage.entries.forEach { lang ->
                        val selected = language == lang
                        Surface(
                            onClick = { onSelectLanguage(lang) },
                            shape = CircleShape,
                            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainer,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    lang.label,
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium),
                                    color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
                HorizontalDividerSoft()
                RuleToggleRow(
                    title = "Uygulama Kilidi (Biyometrik / PIN)",
                    subtitle = if (appLock.hasPin) "PIN kayıtlı · Biyometrik doğrulama destekli" else "Etkinleştirince 4 haneli PIN belirlenir",
                    checked = appLock.isEnabled,
                    isPro = true,
                    isProActive = isProActive,
                    onCheckedChange = { enabled ->
                        if (!isProActive) {
                            onOpenPaywall(ProFeatureKey.APP_LOCK)
                        } else if (enabled && !appLock.hasPin) {
                            showPinDialog = true
                        } else {
                            onUpdateAppLock(appLock.copy(isEnabled = enabled))
                        }
                    }
                )
                if (appLock.isEnabled && isProActive) {
                    SettingsActionButton("PIN Değiştir", Icons.Outlined.Fingerprint) {
                        showPinDialog = true
                    }
                }
                SettingsActionButton("Ana Ekran Widget'ını Güncelle", Icons.Outlined.Widgets, isPro = true, isProActive = isProActive) {
                    if (!isProActive) onOpenPaywall(ProFeatureKey.WIDGET_REPORT) else onRefreshWidget()
                }
            }
        }

        // Data Backup & Whitelist Tools
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(20.dp)),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Veri Yönetimi & Yedekleme", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                SettingsActionButton("Tam JSON Yedek Paylaş", Icons.Outlined.Backup, isPro = true, isProActive = isProActive) {
                    if (!isProActive) onOpenPaywall(ProFeatureKey.FULL_EXPORTS) else onExportBackupJson()
                }
                SettingsActionButton("JSON Yedekten Geri Yükle", Icons.Outlined.Restore) {
                    onImportBackupJson()
                }
                SettingsActionButton("Beyaz Liste TXT Paylaş ($whitelistCount)", Icons.Outlined.Description, isPro = true, isProActive = isProActive) {
                    if (!isProActive) onOpenPaywall(ProFeatureKey.FULL_EXPORTS) else onExportWhitelistTxt()
                }
                SettingsActionButton("Toplu Beyaz Liste İçe Aktar", Icons.Outlined.UploadFile) {
                    showBulkDialog = true
                }
                SettingsActionButton("Tüm Yerel Verileri Sıfırla", Icons.Outlined.DeleteForever, isDanger = true) {
                    if (rules.confirmBeforeDestructive) showResetConfirm = true else onResetAllData()
                }
            }
        }

        // Google Play Legal, Support & Info
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(20.dp)),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Google Play, Gizlilik & Destek", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                SettingsActionButton("Gizlilik Politikası", Icons.Outlined.Policy, onClick = onOpenPrivacy)
                SettingsActionButton("Kullanım Koşulları", Icons.Outlined.Description, onClick = onOpenTerms)
                SettingsActionButton("Veri Güvenliği Beyanı (Data Safety)", Icons.Outlined.VerifiedUser, onClick = onOpenDataSafety)
                SettingsActionButton("Tanıtım Turunu Tekrar Aç", Icons.Outlined.HelpOutline, onClick = onReplayOnboarding)
                SettingsActionButton("Uygulamayı Paylaş", Icons.Outlined.Share, onClick = onShareApp)
                SettingsActionButton("Destek & Geri Bildirim Gönder", Icons.Outlined.Email, onClick = onSendFeedback)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "TakipAnaliz v8.0.0 VIP · 360 Özellik · Ultra Hızlı · Reklamsız",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun SettingsActionButton(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    isPro: Boolean = false,
    isProActive: Boolean = false,
    isDanger: Boolean = false,
    onClick: () -> Unit
) {
    OutlinedButton(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (isDanger) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = label,
                    color = if (isDanger) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
                )
            }
            if (isPro) ProTinyBadge(isUnlocked = isProActive)
        }
    }
}

@Composable
private fun ProLockedBanner(title: String, body: String, onUnlock: () -> Unit) {
    Card(
        onClick = onUnlock,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.45f), RoundedCornerShape(18.dp)),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f))
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(Icons.Filled.Lock, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                Text(body, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun RuleToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    isPro: Boolean,
    isProActive: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold))
                if (isPro) ProTinyBadge(isUnlocked = isProActive)
            }
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Spacer(modifier = Modifier.width(8.dp))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun MiniStepper(
    label: String,
    value: Int,
    min: Int,
    max: Int,
    onChange: (Int) -> Unit,
    modifier: Modifier,
    step: Int = 1
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.surfaceContainer)
        ) {
            IconButton(onClick = { onChange((value - step).coerceIn(min, max)) }, enabled = value > min) {
                Icon(Icons.Filled.Remove, contentDescription = "$label azalt", modifier = Modifier.size(16.dp))
            }
            Text(
                text = value.toString(),
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                modifier = Modifier.weight(1f),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
            IconButton(onClick = { onChange((value + step).coerceIn(min, max)) }, enabled = value < max) {
                Icon(Icons.Filled.Add, contentDescription = "$label artır", modifier = Modifier.size(16.dp))
            }
        }
    }
}

@Composable
private fun HorizontalDividerSoft() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(MaterialTheme.colorScheme.outlineVariant)
    )
}
