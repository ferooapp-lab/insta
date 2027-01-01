package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PlaylistPlay
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.CompareArrows
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.OpenInNew
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.AccountItem
import com.example.data.model.AccountRelation
import com.example.data.model.FilterTab
import com.example.data.model.ProFeatureKey
import com.example.data.model.SnapshotUiSummary
import com.example.data.model.SortOrder
import com.example.ui.components.ProTinyBadge
import com.example.ui.components.UserMonogramAvatar
import com.example.ui.components.formatEpochMillis
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScanResultsSheet(
    snapshots: List<SnapshotUiSummary>,
    activeSnapshot: SnapshotUiSummary?,
    accounts: List<AccountItem>,
    selectedFilter: FilterTab,
    sortOrder: SortOrder = SortOrder.ALPHA_ASC,
    countsByTab: Map<FilterTab, Int>,
    searchQuery: String,
    dailyUnfollowCount: Int = 0,
    dailyUnfollowLimit: Int = 20,
    unfollowedDoneSet: Set<String> = emptySet(),
    accountNotes: Map<String, String> = emptyMap(),
    isProActive: Boolean = false,
    autoStartQueue: Boolean = false,
    onConsumeAutoStartQueue: () -> Unit = {},
    onSelectSnapshot: (Long) -> Unit,
    onDeleteSnapshot: (Long) -> Unit,
    onSelectFilter: (FilterTab) -> Unit,
    onSelectSort: (SortOrder) -> Unit = {},
    onSearchChange: (String) -> Unit,
    onToggleWhitelist: (AccountItem) -> Unit,
    onMarkUnfollowed: (String) -> Unit = {},
    onUnmarkUnfollowed: (String) -> Unit = {},
    onResetUnfollowedToday: () -> Unit = {},
    onUpdateDailyUnfollowLimit: (Int) -> Unit = {},
    onSetAccountNote: (String, String) -> Unit = { _, _ -> },
    onExportCsv: () -> Unit,
    onOpenDiff: () -> Unit = {},
    onOpenPaywall: (ProFeatureKey) -> Unit = {},
    onRecordOpenedProfile: (String) -> Unit = {},
    onNotify: (String, Boolean) -> Unit = { _, _ -> },
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    BackHandler(onBack = onClose)

    var hideDone by remember { mutableStateOf(false) }
    var queueActive by remember { mutableStateOf(false) }
    var queueList by remember { mutableStateOf<List<AccountItem>>(emptyList()) }
    var queueIndex by remember { mutableIntStateOf(0) }
    var noteEditingUser by remember { mutableStateOf<String?>(null) }
    var noteDraft by remember { mutableStateOf("") }
    var showLimitDialog by remember { mutableStateOf(false) }

    val visibleAccounts = remember(accounts, hideDone, unfollowedDoneSet) {
        if (!hideDone) accounts
        else accounts.filterNot { unfollowedDoneSet.contains(it.username.lowercase(Locale.ROOT)) }
    }

    val freeQueueCap = 10

    fun startQueueFromVisible() {
        val candidates = visibleAccounts.filterNot {
            it.isWhitelisted || unfollowedDoneSet.contains(it.username.lowercase(Locale.ROOT))
        }
        if (candidates.isEmpty()) {
            onNotify("Kuyruğa eklenecek uygun hesap yok.", true)
            return
        }
        val limited = if (isProActive) candidates else candidates.take(freeQueueCap)
        if (!isProActive && candidates.size > freeQueueCap) {
            onNotify("Ücretsiz planda ilk $freeQueueCap hesap kuyruğa alındı (Pro ile sınırsız).", false)
        }
        queueList = limited
        queueIndex = 0
        queueActive = true
    }

    LaunchedEffect(autoStartQueue, visibleAccounts.size) {
        if (autoStartQueue) {
            onConsumeAutoStartQueue()
            if (visibleAccounts.isNotEmpty()) {
                startQueueFromVisible()
            }
        }
    }

    fun copyFilteredUsernames() {
        if (visibleAccounts.isEmpty()) {
            onNotify("Kopyalanacak kullanıcı adı yok.", true)
            return
        }
        val text = visibleAccounts.joinToString("\n") { "@${it.username}" }
        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        cm?.setPrimaryClip(ClipData.newPlainText("TakipAnaliz Liste", text))
        onNotify("${visibleAccounts.size} kullanıcı adı panoya kopyalandı.", false)
    }

    // Personal Note Dialog
    if (noteEditingUser != null) {
        val targetUser = noteEditingUser!!
        val quickTags = listOf("Arkadaş", "Aile", "Marka", "Müşteri", "İnaktif", "Bot Şüphesi")
        AlertDialog(
            onDismissRequest = { noteEditingUser = null },
            title = { Text("@$targetUser Notu") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(quickTags) { tag ->
                            FilterChip(
                                selected = noteDraft == tag,
                                onClick = { noteDraft = tag },
                                label = { Text(tag, maxLines = 1) },
                                modifier = Modifier.heightIn(min = 48.dp)
                            )
                        }
                    }
                    OutlinedTextField(
                        value = noteDraft,
                        onValueChange = { noteDraft = it.take(80) },
                        label = { Text("Kısa not veya etiket") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    onSetAccountNote(targetUser, noteDraft)
                    noteEditingUser = null
                }) { Text("Kaydet") }
            },
            dismissButton = {
                Row {
                    if (accountNotes.containsKey(targetUser.lowercase(Locale.ROOT))) {
                        TextButton(onClick = {
                            onSetAccountNote(targetUser, "")
                            noteEditingUser = null
                        }) { Text("Sil", color = MaterialTheme.colorScheme.error) }
                    }
                    TextButton(onClick = { noteEditingUser = null }) { Text("İptal") }
                }
            }
        )
    }

    // Daily Safe Unfollow Limit Dialog
    if (showLimitDialog) {
        var tempLimit by remember(dailyUnfollowLimit) { mutableIntStateOf(dailyUnfollowLimit) }
        AlertDialog(
            onDismissRequest = { showLimitDialog = false },
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Günlük Güvenli Limit")
                    if (!isProActive) ProTinyBadge(isUnlocked = false)
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = if (isProActive) {
                            "Pro ile günlük güvenli takip bırakma hedefini 5–60 arası ayarlayabilirsiniz."
                        } else {
                            "Ücretsiz planda günlük limit en fazla 20'dir. Pro ile 60'a kadar yükseltebilirsiniz."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(MaterialTheme.colorScheme.surfaceContainer)
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        IconButton(onClick = { tempLimit = (tempLimit - 5).coerceAtLeast(5) }) {
                            Icon(Icons.Filled.Remove, contentDescription = "Azalt")
                        }
                        Text(
                            text = "$tempLimit kişi / gün",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        IconButton(onClick = {
                            val next = tempLimit + 5
                            if (!isProActive && next > 20) {
                                showLimitDialog = false
                                onOpenPaywall(ProFeatureKey.UNFOLLOW_QUEUE)
                            } else {
                                tempLimit = next.coerceAtMost(60)
                            }
                        }) {
                            Icon(Icons.Filled.Add, contentDescription = "Artır")
                        }
                    }
                    OutlinedButton(
                        onClick = {
                            onResetUnfollowedToday()
                            showLimitDialog = false
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Outlined.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Bugünkü Sayacı Sıfırla")
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    onUpdateDailyUnfollowLimit(tempLimit)
                    showLimitDialog = false
                }) { Text("Kaydet") }
            },
            dismissButton = {
                TextButton(onClick = { showLimitDialog = false }) { Text("Kapat") }
            }
        )
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = "Takipçi Yöneticisi",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier.testTag("results_sheet_close")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Kapat"
                        )
                    }
                },
                actions = {
                    if (visibleAccounts.isNotEmpty()) {
                        IconButton(
                            onClick = { copyFilteredUsernames() },
                            modifier = Modifier.testTag("results_sheet_copy_all")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.ContentCopy,
                                contentDescription = "Listeyi kopyala",
                                tint = MaterialTheme.colorScheme.onBackground
                            )
                        }
                    }
                    if (snapshots.size >= 2) {
                        IconButton(
                            onClick = onOpenDiff,
                            modifier = Modifier.testTag("results_sheet_open_diff")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.CompareArrows,
                                contentDescription = "İki taramayı karşılaştır",
                                tint = MaterialTheme.colorScheme.secondary
                            )
                        }
                    }
                    if (accounts.isNotEmpty()) {
                        IconButton(
                            onClick = onExportCsv,
                            modifier = Modifier.testTag("results_sheet_export_csv")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Share,
                                contentDescription = "CSV olarak paylaş",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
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
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (snapshots.isEmpty()) {
                item(key = "empty_snapshots") {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(22.dp)),
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Henüz Tarama Kaydı Yok",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Tara ekranından Instagram hesabınıza giriş yapıp tarama başlattığınızda tüm takip etmeyenler, hayranlar ve karşılıklı listeler otomatik burada düzenlenir.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                // Active Sequential Safe Unfollow Queue Card
                if (queueActive && queueList.isNotEmpty()) {
                    val current = queueList.getOrNull(queueIndex)
                    item(key = "active_queue_card") {
                        if (current != null) {
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.5.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(22.dp)),
                                shape = RoundedCornerShape(22.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f)
                                )
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Icon(
                                                Icons.Filled.PlaylistPlay,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary
                                            )
                                            Text(
                                                text = "Sıralı Bırakma Kuyruğu (${queueIndex + 1}/${queueList.size})",
                                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                                            )
                                        }
                                        IconButton(onClick = { queueActive = false }) {
                                            Icon(Icons.Outlined.Close, contentDescription = "Kuyruğu kapat")
                                        }
                                    }
                                    LinearProgressIndicator(
                                        progress = { (queueIndex + 1).toFloat() / queueList.size.toFloat() },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(6.dp)
                                            .clip(CircleShape)
                                    )
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        UserMonogramAvatar(username = current.username, accentColor = MaterialTheme.colorScheme.primary)
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "@${current.username}",
                                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                                            )
                                            val note = accountNotes[current.username.lowercase(Locale.ROOT)]
                                            Text(
                                                text = note ?: "Profili açıp güvenle takipten çıkarabilirsiniz",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Button(
                                            onClick = {
                                                onRecordOpenedProfile(current.username)
                                                val target = current.href.ifBlank { "https://www.instagram.com/${current.username}/" }
                                                runCatching {
                                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(target)))
                                                }
                                            },
                                            shape = RoundedCornerShape(14.dp),
                                            modifier = Modifier
                                                .weight(1f)
                                                .heightIn(min = 48.dp)
                                        ) {
                                            Icon(Icons.Outlined.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("Instagram'da Aç", maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        }
                                        FilledTonalButton(
                                            onClick = {
                                                onMarkUnfollowed(current.username)
                                                if (queueIndex + 1 >= queueList.size) {
                                                    queueActive = false
                                                    onNotify("Kuyruk tamamlandı!", false)
                                                } else {
                                                    queueIndex++
                                                }
                                            },
                                            shape = RoundedCornerShape(14.dp),
                                            modifier = Modifier
                                                .weight(1f)
                                                .heightIn(min = 48.dp)
                                        ) {
                                            Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("Bırakıldı", maxLines = 1)
                                        }
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        OutlinedButton(
                                            onClick = {
                                                onToggleWhitelist(current)
                                                if (queueIndex + 1 >= queueList.size) {
                                                    queueActive = false
                                                } else {
                                                    queueIndex++
                                                }
                                            },
                                            shape = RoundedCornerShape(14.dp),
                                            modifier = Modifier
                                                .weight(1f)
                                                .heightIn(min = 48.dp)
                                        ) {
                                            Icon(Icons.Outlined.Shield, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Koru & Geç")
                                        }
                                        OutlinedButton(
                                            onClick = {
                                                if (queueIndex + 1 >= queueList.size) {
                                                    queueActive = false
                                                    onNotify("Kuyruk sonuna ulaşıldı.", false)
                                                } else {
                                                    queueIndex++
                                                }
                                            },
                                            shape = RoundedCornerShape(14.dp),
                                            modifier = Modifier
                                                .weight(1f)
                                                .heightIn(min = 48.dp)
                                        ) {
                                            Text("Atla")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Snapshot Selector Row
                item(key = "snapshot_chips") {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(snapshots, key = { it.id }) { snap ->
                            val isSelected = snap.id == activeSnapshot?.id
                            FilterChip(
                                selected = isSelected,
                                onClick = { onSelectSnapshot(snap.id) },
                                label = {
                                    Text(
                                        text = "${snap.unfollowersCount} kişi · ${formatEpochMillis(snap.createdAtMillis).substringBefore(",")}",
                                        maxLines = 1
                                    )
                                },
                                modifier = Modifier.heightIn(min = 48.dp)
                            )
                        }
                    }
                }

                // Active Snapshot Summary + Live Play-Store Style KPI Strip
                if (activeSnapshot != null) {
                    val followBackPct = if (activeSnapshot.followingCount > 0) {
                        ((activeSnapshot.mutualsCount.toFloat() / activeSnapshot.followingCount.toFloat()) * 100f).toInt().coerceIn(0, 100)
                    } else 0
                    val dailyPct = (dailyUnfollowCount.toFloat() / dailyUnfollowLimit.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)

                    item(key = "snapshot_summary") {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(20.dp)),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(
                                            text = activeSnapshot.sourceLabel,
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "${formatEpochMillis(activeSnapshot.createdAtMillis)} · ${activeSnapshot.followingCount} takip / ${activeSnapshot.followersCount} takipçi",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    IconButton(
                                        onClick = { onDeleteSnapshot(activeSnapshot.id) },
                                        modifier = Modifier.testTag("results_delete_snapshot")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.DeleteOutline,
                                            contentDescription = "Taramayı sil",
                                            tint = MaterialTheme.colorScheme.error
                                        )
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    MiniHealthChip("Geri Takip", "%$followBackPct", Modifier.weight(1f))
                                    MiniHealthChip("Yeni", "+${activeSnapshot.newUnfollowersCount}", Modifier.weight(1f))
                                    MiniHealthChip("Korunan", "${countsByTab[FilterTab.WHITELIST] ?: 0}", Modifier.weight(1f))
                                }

                                // Daily Safe Unfollow Goal Bar (interactive -> edit limit)
                                Surface(
                                    onClick = { showLimitDialog = true },
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.7f),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 52.dp)
                                        .testTag("results_daily_goal_card")
                                ) {
                                    Column(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "Bugün Güvenli Bırakma: $dailyUnfollowCount / $dailyUnfollowLimit",
                                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                                color = if (dailyUnfollowCount >= dailyUnfollowLimit) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                text = if (isProActive) "Düzenle" else "Limit (Pro 60)",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                        LinearProgressIndicator(
                                            progress = { dailyPct },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(6.dp)
                                                .clip(CircleShape)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Filter Tabs Row
                item(key = "filter_tabs") {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(FilterTab.entries) { tab ->
                            val count = countsByTab[tab] ?: 0
                            FilterChip(
                                selected = selectedFilter == tab,
                                onClick = { onSelectFilter(tab) },
                                label = { Text("${tab.label} ($count)", maxLines = 1) },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("results_filter_${tab.name.lowercase()}")
                            )
                        }
                    }
                }

                // Sort + Hide Done + Start Queue Action Row
                item(key = "sort_and_queue_row") {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(SortOrder.entries) { order ->
                                FilterChip(
                                    selected = sortOrder == order,
                                    onClick = { onSelectSort(order) },
                                    label = { Text(order.label, maxLines = 1) },
                                    modifier = Modifier.heightIn(min = 48.dp)
                                )
                            }
                            item(key = "hide_done_chip") {
                                FilterChip(
                                    selected = hideDone,
                                    onClick = { hideDone = !hideDone },
                                    leadingIcon = {
                                        Icon(Icons.Outlined.VisibilityOff, contentDescription = null, modifier = Modifier.size(16.dp))
                                    },
                                    label = { Text("Bırakılanı Gizle", maxLines = 1) },
                                    modifier = Modifier.heightIn(min = 48.dp)
                                )
                            }
                        }
                        if (!queueActive && visibleAccounts.isNotEmpty() && selectedFilter == FilterTab.UNFOLLOWERS) {
                            FilledTonalButton(
                                onClick = { startQueueFromVisible() },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("results_start_queue_button")
                            ) {
                                Icon(Icons.Filled.PlaylistPlay, contentDescription = null, modifier = Modifier.size(20.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (isProActive) {
                                        "Sıralı Bırakma Kuyruğu (${visibleAccounts.size} kişi)"
                                    } else {
                                        "Sıralı Bırakma Kuyruğu (Maks. 10 Ücretsiz)"
                                    }
                                )
                            }
                        }
                    }
                }

                // Search Bar
                item(key = "search_bar") {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = onSearchChange,
                        placeholder = { Text("Kullanıcı adı ara…") },
                        leadingIcon = {
                            Icon(Icons.Outlined.Search, contentDescription = null)
                        },
                        trailingIcon = if (searchQuery.isNotEmpty()) {
                            {
                                IconButton(onClick = { onSearchChange("") }) {
                                    Icon(Icons.Outlined.Close, contentDescription = "Aramayı temizle")
                                }
                            }
                        } else null,
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("results_search_input")
                    )
                }

                if (visibleAccounts.isEmpty()) {
                    item(key = "empty_filtered") {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 28.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Bu filtrede görüntülenecek hesap yok.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    items(visibleAccounts, key = { "${it.relation.name}_${it.username}" }) { item ->
                        val key = item.username.lowercase(Locale.ROOT)
                        val isDone = unfollowedDoneSet.contains(key)
                        val note = accountNotes[key]
                        ResultAccountRow(
                            item = item,
                            isMarkedUnfollowed = isDone,
                            personalNote = note,
                            onToggleDone = {
                                if (isDone) onUnmarkUnfollowed(item.username)
                                else onMarkUnfollowed(item.username)
                            },
                            onEditNote = {
                                noteDraft = note.orEmpty()
                                noteEditingUser = item.username
                            },
                            onOpenProfile = {
                                onRecordOpenedProfile(item.username)
                                val target = item.href.ifBlank { "https://www.instagram.com/${item.username}/" }
                                runCatching {
                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(target)))
                                }
                            },
                            onToggleWhitelist = { onToggleWhitelist(item) }
                        )
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun MiniHealthChip(label: String, value: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .padding(horizontal = 10.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1
        )
    }
}

@Composable
private fun ResultAccountRow(
    item: AccountItem,
    isMarkedUnfollowed: Boolean,
    personalNote: String?,
    onToggleDone: () -> Unit,
    onEditNote: () -> Unit,
    onOpenProfile: () -> Unit,
    onToggleWhitelist: () -> Unit
) {
    val accent = when {
        isMarkedUnfollowed -> MaterialTheme.colorScheme.outline
        item.isWhitelisted -> MaterialTheme.colorScheme.tertiary
        item.relation == AccountRelation.UNFOLLOWER -> MaterialTheme.colorScheme.primary
        item.relation == AccountRelation.FAN -> MaterialTheme.colorScheme.secondary
        else -> MaterialTheme.colorScheme.tertiary
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(18.dp)),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isMarkedUnfollowed) {
                MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.55f)
            } else {
                MaterialTheme.colorScheme.surface
            }
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            UserMonogramAvatar(username = item.username, accentColor = accent)
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "@${item.username}",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = if (isMarkedUnfollowed) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = when {
                        isMarkedUnfollowed -> "Bırakıldı ✓"
                        item.isWhitelisted -> "Beyaz Listede"
                        item.relation == AccountRelation.UNFOLLOWER -> "Geri takip etmiyor"
                        item.relation == AccountRelation.FAN -> "Sizi takip ediyor"
                        else -> "Karşılıklı"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = accent
                )
                if (!personalNote.isNullOrBlank()) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f)
                    ) {
                        Text(
                            text = personalNote,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }
            if (item.relation == AccountRelation.UNFOLLOWER) {
                IconButton(
                    onClick = onToggleDone,
                    modifier = Modifier.testTag("done_toggle_${item.username}")
                ) {
                    Icon(
                        imageVector = if (isMarkedUnfollowed) Icons.Filled.CheckCircle else Icons.Outlined.CheckCircle,
                        contentDescription = if (isMarkedUnfollowed) "Bırakıldı işaretini kaldır" else "Bırakıldı olarak işaretle",
                        tint = if (isMarkedUnfollowed) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            IconButton(
                onClick = onEditNote,
                modifier = Modifier.testTag("note_edit_${item.username}")
            ) {
                Icon(
                    imageVector = Icons.Outlined.EditNote,
                    contentDescription = "Hesap notu ekle",
                    tint = if (!personalNote.isNullOrBlank()) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(
                onClick = onToggleWhitelist,
                modifier = Modifier.testTag("whitelist_toggle_${item.username}")
            ) {
                Icon(
                    imageVector = if (item.isWhitelisted) Icons.Filled.Shield else Icons.Outlined.Shield,
                    contentDescription = if (item.isWhitelisted) "Beyaz listeden çıkar" else "Beyaz listeye ekle",
                    tint = if (item.isWhitelisted) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(
                onClick = onOpenProfile,
                modifier = Modifier.testTag("open_ig_${item.username}")
            ) {
                Icon(
                    imageVector = Icons.Outlined.OpenInNew,
                    contentDescription = "Instagram'da aç",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}
