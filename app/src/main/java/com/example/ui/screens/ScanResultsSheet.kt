package com.example.ui.screens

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
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.OpenInNew
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Shield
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.AccountItem
import com.example.data.model.AccountRelation
import com.example.data.model.FilterTab
import com.example.data.model.SnapshotUiSummary
import com.example.ui.components.UserMonogramAvatar
import com.example.ui.components.formatEpochMillis

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScanResultsSheet(
    snapshots: List<SnapshotUiSummary>,
    activeSnapshot: SnapshotUiSummary?,
    accounts: List<AccountItem>,
    selectedFilter: FilterTab,
    countsByTab: Map<FilterTab, Int>,
    searchQuery: String,
    onSelectSnapshot: (Long) -> Unit,
    onDeleteSnapshot: (Long) -> Unit,
    onSelectFilter: (FilterTab) -> Unit,
    onSearchChange: (String) -> Unit,
    onToggleWhitelist: (AccountItem) -> Unit,
    onExportCsv: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    BackHandler(onBack = onClose)

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = "Tarama Sonuçları",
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
                                text = "Tara sekmesinde Instagram hesabınıza giriş yapıp Takip Etmeyenler panelini çalıştırdığınızda tüm sonuçlar otomatik olarak burada saklanır.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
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

                // Active Snapshot Summary Card
                if (activeSnapshot != null) {
                    item(key = "snapshot_summary") {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(20.dp)),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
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
                                    if (activeSnapshot.newUnfollowersCount > 0) {
                                        Surface(
                                            shape = CircleShape,
                                            color = MaterialTheme.colorScheme.primaryContainer
                                        ) {
                                            Text(
                                                text = "Yeni Takip Etmeyen: +${activeSnapshot.newUnfollowersCount}",
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                                            )
                                        }
                                    }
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
                                modifier = Modifier.heightIn(min = 48.dp)
                            )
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

                if (accounts.isEmpty()) {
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
                    items(accounts, key = { "${it.relation.name}_${it.username}" }) { item ->
                        ResultAccountRow(
                            item = item,
                            onOpenProfile = {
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
private fun ResultAccountRow(
    item: AccountItem,
    onOpenProfile: () -> Unit,
    onToggleWhitelist: () -> Unit
) {
    val accent = when {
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
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            UserMonogramAvatar(username = item.username, accentColor = accent)
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "@${item.username}",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = if (item.isWhitelisted) "Beyaz Listede" else when (item.relation) {
                        AccountRelation.UNFOLLOWER -> "Geri takip etmiyor"
                        AccountRelation.FAN -> "Sizi takip ediyor"
                        AccountRelation.MUTUAL -> "Karşılıklı"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = accent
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
