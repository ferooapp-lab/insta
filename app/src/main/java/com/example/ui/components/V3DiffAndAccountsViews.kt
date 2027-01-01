package com.example.ui.components

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.CompareArrows
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.OpenInNew
import androidx.compose.material.icons.outlined.PersonAddAlt
import androidx.compose.material.icons.outlined.Save
import androidx.compose.material.icons.outlined.TrendingUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.AccountProfile
import com.example.data.model.AchievementBadge
import com.example.data.model.AutomationTemplate
import com.example.data.model.ProFeatureKey
import com.example.data.model.RecentUnfollowedEntry
import com.example.data.model.SnapshotDiffResult
import com.example.data.model.SnapshotUiSummary
import com.example.data.model.WarmupPlanState
import com.example.ui.i18n.AppStrings
import com.example.ui.i18n.LocalAppLanguage

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProDiffCompareSection(
    snapshots: List<SnapshotUiSummary>,
    diffResult: SnapshotDiffResult?,
    recentUnfollowed: List<RecentUnfollowedEntry>,
    onComputeDiff: (SnapshotUiSummary, SnapshotUiSummary) -> Unit,
    onClearRecentUnfollowed: () -> Unit,
    onShareReportCard: () -> Unit,
    isProActive: Boolean,
    onOpenPaywall: (ProFeatureKey) -> Unit
) {
    val lang = LocalAppLanguage.current
    val context = LocalContext.current

    var olderId by remember(snapshots) { mutableStateOf(snapshots.getOrNull(1)?.id ?: snapshots.firstOrNull()?.id) }
    var newerId by remember(snapshots) { mutableStateOf(snapshots.firstOrNull()?.id) }

    LaunchedEffect(olderId, newerId, snapshots) {
        val oldSnap = snapshots.firstOrNull { it.id == olderId }
        val newSnap = snapshots.firstOrNull { it.id == newerId }
        if (oldSnap != null && newSnap != null && oldSnap.id != newSnap.id) {
            onComputeDiff(oldSnap, newSnap)
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Share Visual Report Card CTA
        Card(
            onClick = { if (isProActive) onShareReportCard() else onOpenPaywall(ProFeatureKey.WIDGET_REPORT) },
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f), RoundedCornerShape(18.dp)),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f))
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(Icons.Outlined.TrendingUp, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            AppStrings.pick(lang, "Görsel PNG Rapor Kartı Paylaş", "Share Visual PNG Report Card"),
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                        )
                        ProTinyBadge(isUnlocked = isProActive)
                    }
                    Text(
                        AppStrings.pick(lang, "1080×1350 özet görseli oluştur ve paylaş", "Generate and share a 1080×1350 summary image"),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Snapshot Diff Selector Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(20.dp)),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Outlined.CompareArrows, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Text(
                        AppStrings.pick(lang, "İki Tarama Karşılaştır (Diff)", "Compare Two Scans (Diff)"),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                    )
                }

                if (snapshots.size < 2) {
                    Text(
                        AppStrings.pick(
                            lang,
                            "Karşılaştırma için en az 2 tarama kaydı gerekiyor. Tara sekmesinde yeni bir tarama tamamlayın.",
                            "At least 2 scan records are needed to compare. Complete another scan in the Scan tab."
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    Text(AppStrings.pick(lang, "Eski Tarama:", "Older Scan:"), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(snapshots, key = { "old_${it.id}" }) { snap ->
                            FilterChip(
                                selected = olderId == snap.id,
                                onClick = { olderId = snap.id },
                                label = { Text("${snap.unfollowersCount} · ${formatEpochMillis(snap.createdAtMillis).substringBefore(",")}", maxLines = 1) },
                                modifier = Modifier.heightIn(min = 48.dp)
                            )
                        }
                    }

                    Text(AppStrings.pick(lang, "Yeni Tarama:", "Newer Scan:"), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(snapshots, key = { "new_${it.id}" }) { snap ->
                            FilterChip(
                                selected = newerId == snap.id,
                                onClick = { newerId = snap.id },
                                label = { Text("${snap.unfollowersCount} · ${formatEpochMillis(snap.createdAtMillis).substringBefore(",")}", maxLines = 1) },
                                modifier = Modifier.heightIn(min = 48.dp)
                            )
                        }
                    }

                    if (diffResult != null && olderId != newerId) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            DeltaPill(AppStrings.pick(lang, "Takipçi", "Followers"), diffResult.followerDelta, Modifier.weight(1f))
                            DeltaPill(AppStrings.pick(lang, "Takip Ed.", "Following"), diffResult.followingDelta, Modifier.weight(1f))
                            DeltaPill(AppStrings.pick(lang, "Etmiyor", "Unf."), diffResult.unfollowerDelta, Modifier.weight(1f))
                        }

                        DiffUserGroup(
                            title = AppStrings.pick(lang, "Yeni Takipten Çıkanlar (${diffResult.newlyUnfollowed.size})", "Newly Unfollowed (${diffResult.newlyUnfollowed.size})"),
                            users = diffResult.newlyUnfollowed,
                            accent = MaterialTheme.colorScheme.error
                        )
                        DiffUserGroup(
                            title = AppStrings.pick(lang, "Geri Dönen Takipçiler (${diffResult.returnedFollowers.size})", "Returned Followers (${diffResult.returnedFollowers.size})"),
                            users = diffResult.returnedFollowers,
                            accent = MaterialTheme.colorScheme.tertiary
                        )
                        DiffUserGroup(
                            title = AppStrings.pick(lang, "Değişmeyenler (${diffResult.persistentUnfollowers.size})", "Unchanged (${diffResult.persistentUnfollowers.size})"),
                            users = diffResult.persistentUnfollowers.take(25),
                            accent = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Recently Unfollowed / Opened History
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(20.dp)),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Outlined.History, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                        Text(
                            AppStrings.pick(lang, "Son Açılan / Çıkarılanlar (${recentUnfollowed.size})", "Recently Opened / Unfollowed (${recentUnfollowed.size})"),
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                    if (recentUnfollowed.isNotEmpty()) {
                        IconButton(onClick = onClearRecentUnfollowed) {
                            Icon(Icons.Outlined.DeleteOutline, contentDescription = "Temizle", tint = MaterialTheme.colorScheme.error)
                        }
                    }
                }

                if (recentUnfollowed.isEmpty()) {
                    Text(
                        AppStrings.pick(
                            lang,
                            "Tarama sonuçlarından Instagram profilini açtığınız hesaplar geri dönüş kolaylığı için burada listelenir.",
                            "Accounts opened from scan results are logged here so you can easily revisit or undo."
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    recentUnfollowed.take(15).forEach { entry ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.55f))
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("@${entry.username}", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold))
                                Text(formatEpochMillis(entry.timestampMillis), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            IconButton(onClick = {
                                runCatching {
                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://www.instagram.com/${entry.username}/")))
                                }
                            }) {
                                Icon(Icons.Outlined.OpenInNew, contentDescription = "Profili aç", tint = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DeltaPill(label: String, delta: Int, modifier: Modifier) {
    val color = when {
        delta > 0 -> MaterialTheme.colorScheme.tertiary
        delta < 0 -> MaterialTheme.colorScheme.error
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    val text = if (delta > 0) "+$delta" else delta.toString()
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .padding(vertical = 8.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = color)
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DiffUserGroup(title: String, users: List<String>, accent: Color) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(title, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = accent)
        if (users.isEmpty()) {
            Text("-", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        } else {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                users.forEach { u ->
                    Surface(
                        shape = CircleShape,
                        color = accent.copy(alpha = 0.14f)
                    ) {
                        Text(
                            text = "@$u",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = accent,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun MultiAccountCard(
    profiles: List<AccountProfile>,
    activeProfileId: String,
    isProActive: Boolean,
    onSelectProfile: (String) -> Unit,
    onAddProfile: (String, String, Int) -> Unit,
    onDeleteProfile: (String) -> Unit,
    onOpenPaywall: (ProFeatureKey) -> Unit
) {
    val lang = LocalAppLanguage.current
    var showAdd by remember { mutableStateOf(false) }
    var nameInput by remember { mutableStateOf("") }
    var handleInput by remember { mutableStateOf("") }

    if (showAdd) {
        AlertDialog(
            onDismissRequest = { showAdd = false },
            title = { Text(AppStrings.pick(lang, "Yeni Hesap Profili", "New Account Profile")) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = { nameInput = it },
                        label = { Text(AppStrings.pick(lang, "Profil Adı (ör. Marka)", "Profile Name")) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = handleInput,
                        onValueChange = { handleInput = it.removePrefix("@") },
                        label = { Text(AppStrings.pick(lang, "Instagram Kullanıcı Adı", "Instagram Handle")) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (nameInput.isNotBlank() && handleInput.isNotBlank()) {
                            onAddProfile(nameInput.trim(), handleInput.trim(), 25)
                            nameInput = ""
                            handleInput = ""
                            showAdd = false
                        }
                    }
                ) { Text(AppStrings.pick(lang, "Ekle", "Add")) }
            },
            dismissButton = {
                TextButton(onClick = { showAdd = false }) { Text(AppStrings.pick(lang, "İptal", "Cancel")) }
            }
        )
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(20.dp)),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Outlined.PersonAddAlt, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Text(AppStrings.pick(lang, "Çoklu Hesap Profilleri", "Account Profiles"), style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                    ProTinyBadge(isUnlocked = isProActive)
                }
                IconButton(onClick = {
                    if (!isProActive && profiles.size >= 1) onOpenPaywall(ProFeatureKey.MULTI_ACCOUNT)
                    else showAdd = true
                }) {
                    Icon(Icons.Filled.Add, contentDescription = "Profil ekle", tint = MaterialTheme.colorScheme.primary)
                }
            }

            profiles.forEach { p ->
                val selected = p.id == activeProfileId
                Surface(
                    onClick = { onSelectProfile(p.id) },
                    shape = RoundedCornerShape(14.dp),
                    color = if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                    else MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.55f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        UserMonogramAvatar(username = p.handle, accentColor = MaterialTheme.colorScheme.primary)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(p.name, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text("@${p.handle}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        if (selected) {
                            Icon(Icons.Filled.Check, contentDescription = "Aktif", tint = MaterialTheme.colorScheme.primary)
                        } else if (profiles.size > 1) {
                            IconButton(onClick = { onDeleteProfile(p.id) }) {
                                Icon(Icons.Outlined.DeleteOutline, contentDescription = "Sil", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun WarmupPlanCard(
    plan: WarmupPlanState,
    isProActive: Boolean,
    onUpdatePlan: (WarmupPlanState) -> Unit,
    onApplyTodayLimit: (Int) -> Unit,
    onOpenPaywall: (ProFeatureKey) -> Unit
) {
    val lang = LocalAppLanguage.current
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.4f), RoundedCornerShape(20.dp)),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(AppStrings.pick(lang, "Kademeli Isınma Modu (Warm-Up)", "Warm-Up Ramp Mode"), style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                        ProTinyBadge(isUnlocked = isProActive)
                    }
                    Text(
                        AppStrings.pick(lang, "Yeni hesaplarda limiti ${plan.durationDays} günde güvenle artırır", "Safely ramps daily limit over ${plan.durationDays} days"),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = plan.isEnabled,
                    onCheckedChange = { enabled ->
                        if (!isProActive) onOpenPaywall(ProFeatureKey.WARMUP_PLAN)
                        else onUpdatePlan(plan.copy(isEnabled = enabled, startEpochMillis = System.currentTimeMillis()))
                    }
                )
            }

            if (plan.isEnabled && isProActive) {
                val pct = plan.currentDay.toFloat() / plan.durationDays.coerceAtLeast(1).toFloat()
                LinearProgressIndicator(
                    progress = { pct.coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(CircleShape)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        AppStrings.pick(lang, "Gün ${plan.currentDay} / ${plan.durationDays} · Önerilen: ${plan.recommendedDailyLimit}", "Day ${plan.currentDay}/${plan.durationDays} · Target: ${plan.recommendedDailyLimit}"),
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.tertiary
                    )
                    Button(
                        onClick = { onApplyTodayLimit(plan.recommendedDailyLimit) },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Text(AppStrings.pick(lang, "Uygula", "Apply"))
                    }
                }
            }
        }
    }
}

@Composable
fun AutomationTemplatesCard(
    templates: List<AutomationTemplate>,
    onApplyTemplate: (AutomationTemplate) -> Unit,
    onSaveCurrentAsTemplate: (String) -> Unit,
    onDeleteTemplate: (String) -> Unit
) {
    val lang = LocalAppLanguage.current
    var showSave by remember { mutableStateOf(false) }
    var nameInput by remember { mutableStateOf("") }

    if (showSave) {
        AlertDialog(
            onDismissRequest = { showSave = false },
            title = { Text(AppStrings.pick(lang, "Şablon Olarak Kaydet", "Save as Template")) },
            text = {
                OutlinedTextField(
                    value = nameInput,
                    onValueChange = { nameInput = it },
                    label = { Text(AppStrings.pick(lang, "Şablon Adı", "Template Name")) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    if (nameInput.isNotBlank()) {
                        onSaveCurrentAsTemplate(nameInput.trim())
                        nameInput = ""
                        showSave = false
                    }
                }) { Text(AppStrings.pick(lang, "Kaydet", "Save")) }
            },
            dismissButton = {
                TextButton(onClick = { showSave = false }) { Text(AppStrings.pick(lang, "İptal", "Cancel")) }
            }
        )
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(20.dp)),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    AppStrings.pick(lang, "Otomasyon Şablonları", "Automation Templates"),
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                )
                OutlinedButton(onClick = { showSave = true }, shape = RoundedCornerShape(12.dp), modifier = Modifier.heightIn(min = 48.dp)) {
                    Icon(Icons.Outlined.Save, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(AppStrings.pick(lang, "Kaydet", "Save"))
                }
            }

            templates.forEach { tpl ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.55f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(tpl.name, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                            Text(
                                "${tpl.description} · ${tpl.sessionLimit}/${tpl.dailyLimit} · ${tpl.minDelaySec}-${tpl.maxDelaySec}sn",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (!tpl.isBuiltIn) {
                            IconButton(onClick = { onDeleteTemplate(tpl.id) }) {
                                Icon(Icons.Outlined.DeleteOutline, contentDescription = "Sil", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                        IconButton(onClick = { onApplyTemplate(tpl) }) {
                            Icon(Icons.Filled.PlayArrow, contentDescription = "Uygula", tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AchievementsCard(badges: List<AchievementBadge>) {
    val lang = LocalAppLanguage.current
    val unlockedCount = badges.count { it.isUnlocked }
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(22.dp)),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                    Text(AppStrings.pick(lang, "Başarımlar & Rozetler", "Achievements"), style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                }
                Text("$unlockedCount / ${badges.size}", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.primary)
            }

            badges.forEach { badge ->
                val pct = (badge.current.toFloat() / badge.target.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            if (badge.isUnlocked) MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.35f)
                            else MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.5f)
                        )
                        .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = if (badge.isUnlocked) Icons.Filled.CheckCircle else Icons.Filled.Lock,
                        contentDescription = null,
                        tint = if (badge.isUnlocked) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.outline,
                        modifier = Modifier.size(20.dp)
                    )
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(
                            text = AppStrings.pick(lang, badge.titleTr, badge.titleEn),
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = "${AppStrings.pick(lang, badge.descriptionTr, badge.descriptionEn)} (${minOf(badge.current, badge.target)}/${badge.target})",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        LinearProgressIndicator(
                            progress = { pct },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(5.dp)
                                .clip(CircleShape)
                        )
                    }
                }
            }
        }
    }
}
