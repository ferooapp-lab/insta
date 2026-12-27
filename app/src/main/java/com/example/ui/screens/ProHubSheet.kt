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
import com.example.data.content.FeatureCatalogData
import com.example.data.content.FeatureCatalogEntry
import com.example.data.content.FeatureLaunchAction
import com.example.data.model.AdvancedAnalyticsSnapshot
import com.example.data.model.AppHubSection
import com.example.data.model.AutomationRuleSettings
import com.example.data.model.ProFeatureKey
import com.example.data.model.ThemeMode
import com.example.data.model.ThemePalette
import com.example.ui.components.ProAnalyticsDetailSection
import com.example.ui.components.ProRulesSection
import com.example.ui.components.ProSettingsSection
import com.example.ui.components.ProStudioContentSection
import com.example.ui.components.ProTinyBadge
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProHubSheet(
    section: AppHubSection,
    studioTabIndex: Int,
    isProActive: Boolean,
    themeMode: ThemeMode,
    palette: ThemePalette,
    analytics: AdvancedAnalyticsSnapshot,
    rules: AutomationRuleSettings,
    whitelistCount: Int,
    onSelectSection: (AppHubSection) -> Unit,
    onSelectStudioTab: (Int) -> Unit,
    onLaunchFeature: (FeatureCatalogEntry) -> Unit,
    onUpdateRules: (AutomationRuleSettings) -> Unit,
    onSelectThemeMode: (ThemeMode) -> Unit,
    onSelectPalette: (ThemePalette) -> Unit,
    onOpenPaywall: (ProFeatureKey?) -> Unit,
    onExportBackupJson: () -> Unit,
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
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("Tümü") }

    val filteredFeatures = remember(searchQuery, selectedCategory) {
        val q = searchQuery.trim().lowercase(Locale.forLanguageTag("tr-TR"))
        FeatureCatalogData.entries.filter { entry ->
            val catOk = selectedCategory == "Tümü" || entry.category == selectedCategory
            val qOk = q.isEmpty() ||
                entry.title.lowercase(Locale.forLanguageTag("tr-TR")).contains(q) ||
                entry.description.lowercase(Locale.forLanguageTag("tr-TR")).contains(q) ||
                entry.category.lowercase(Locale.forLanguageTag("tr-TR")).contains(q)
            catOk && qOk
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
                        text = "Pro Merkez (${FeatureCatalogData.entries.size})",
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
                            label = { Text(sec.label, maxLines = 1) },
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
                            placeholder = { Text("108 özellik içinde ara…") },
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
                    items(filteredFeatures, key = { it.id }) { entry ->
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
                                        if (entry.isPro) ProTinyBadge(isUnlocked = isProActive)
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

                AppHubSection.ANALYTICS -> {
                    item(key = "analytics_section") {
                        ProAnalyticsDetailSection(
                            analytics = analytics,
                            isProActive = isProActive,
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
                            onOpenPaywall = onOpenPaywall,
                            onNotify = onNotify
                        )
                    }
                }

                AppHubSection.RULES -> {
                    item(key = "rules_section") {
                        ProRulesSection(
                            rules = rules,
                            isProActive = isProActive,
                            onUpdateRules = onUpdateRules,
                            onOpenPaywall = onOpenPaywall
                        )
                    }
                }

                AppHubSection.SETTINGS -> {
                    item(key = "settings_section") {
                        ProSettingsSection(
                            themeMode = themeMode,
                            palette = palette,
                            isProActive = isProActive,
                            rules = rules,
                            whitelistCount = whitelistCount,
                            onSelectThemeMode = onSelectThemeMode,
                            onSelectPalette = onSelectPalette,
                            onOpenPaywall = onOpenPaywall,
                            onExportBackupJson = onExportBackupJson,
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
