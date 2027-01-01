package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.outlined.CleaningServices
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Shuffle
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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.content.V8PowerToolsData
import com.example.data.model.DeviceSpeedSnapshot
import com.example.data.model.PowerTemplateItem
import com.example.data.model.PowerToolTab
import com.example.util.MediaDownloadManager
import java.util.Locale
import kotlin.math.roundToInt

/**
 * Interactive v8.0 Power Tools Suite hosting 105+ real working creator tools,
 * live calculators, copyable banks, health checklists, and a real Speed/Cache Booster.
 */
@Composable
fun PowerToolsHubSection(
    activeTab: PowerToolTab,
    speedSnapshot: DeviceSpeedSnapshot,
    isBoosting: Boolean,
    lastFreedBytesText: String,
    checkedAuditIds: Set<String>,
    isProActive: Boolean,
    onSelectTab: (PowerToolTab) -> Unit,
    onRefreshSpeed: () -> Unit,
    onBoostSpeed: () -> Unit,
    onToggleAuditCheck: (String) -> Unit,
    onResetAuditChecks: () -> Unit,
    onOpenPaywall: () -> Unit,
    onNotify: (String, Boolean) -> Unit
) {
    val clipboard = LocalClipboardManager.current

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Luxury Header Banner
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(
                    Brush.linearGradient(
                        listOf(
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f),
                            MaterialTheme.colorScheme.surfaceContainerHigh
                        )
                    )
                )
                .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.38f), RoundedCornerShape(24.dp))
                .padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.secondary)
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.Bolt, contentDescription = null, tint = Color.White, modifier = Modifier.size(24.dp))
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Süper Araçlar & Hız Merkezi",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "105+ yeni araç · Canlı hızlandırma, hesaplayıcılar & şablon bankası",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Fast Horizontal Sub-Tab Bar
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items(PowerToolTab.entries, key = { it.name }) { tab ->
                FilterChip(
                    selected = activeTab == tab,
                    onClick = { onSelectTab(tab) },
                    label = { Text(tab.label, maxLines = 1) },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("power_tab_${tab.name.lowercase()}")
                )
            }
        }

        when (activeTab) {
            PowerToolTab.SPEED -> SpeedOptimizerCard(
                snapshot = speedSnapshot,
                isBoosting = isBoosting,
                lastFreedBytesText = lastFreedBytesText,
                onRefresh = onRefreshSpeed,
                onBoost = onBoostSpeed
            )
            PowerToolTab.CALC -> CalculatorsSuiteCard()
            PowerToolTab.FORMAT -> TextFormatterSuiteCard(
                onCopy = { text, label ->
                    clipboard.setText(AnnotatedString(text))
                    onNotify("$label panoya kopyalandı.", false)
                }
            )
            PowerToolTab.CHECKS -> AuditChecklistCard(
                checkedIds = checkedAuditIds,
                onToggle = onToggleAuditCheck,
                onReset = onResetAuditChecks
            )
            else -> {
                val items = remember(activeTab) {
                    when (activeTab) {
                        PowerToolTab.HOOKS -> V8PowerToolsData.reelsHooks
                        PowerToolTab.CTA -> V8PowerToolsData.ctaTemplates
                        PowerToolTab.REPLIES -> V8PowerToolsData.replyTemplates
                        PowerToolTab.STORIES -> V8PowerToolsData.storyIdeas
                        PowerToolTab.CAROUSEL -> V8PowerToolsData.carouselTemplates
                        else -> emptyList()
                    }
                }
                val proStartIdx = when (activeTab) {
                    PowerToolTab.HOOKS -> 14
                    PowerToolTab.CTA, PowerToolTab.REPLIES, PowerToolTab.STORIES -> 10
                    else -> Int.MAX_VALUE
                }
                TemplateBankList(
                    items = items,
                    proStartIdx = proStartIdx,
                    isProActive = isProActive,
                    onCopy = { item ->
                        clipboard.setText(AnnotatedString(item.content))
                        onNotify("“${item.title}” panoya kopyalandı.", false)
                    },
                    onOpenPaywall = onOpenPaywall
                )
            }
        }
    }
}

@Composable
private fun SpeedOptimizerCard(
    snapshot: DeviceSpeedSnapshot,
    isBoosting: Boolean,
    lastFreedBytesText: String,
    onRefresh: () -> Unit,
    onBoost: () -> Unit
) {
    val speedScore = remember(snapshot) {
        val ramPenalty = (snapshot.ramUsageFraction * 28f).roundToInt()
        val cacheMb = snapshot.cacheSizeBytes / (1024L * 1024L)
        val cachePenalty = (cacheMb.coerceAtMost(80L) / 4L).toInt()
        (100 - ramPenalty - cachePenalty).coerceIn(55, 99)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(22.dp)),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Filled.Speed, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Column {
                        Text("Canlı Hız & Bellek Skoru", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                        Text("Önbellek & JVM RAM anlık ölçümü", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Text(
                        text = "$speedScore / 100",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("RAM Kullanımı", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("${snapshot.usedRamMb} MB / ${snapshot.maxRamMb} MB", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
                }
                LinearProgressIndicator(
                    progress = { snapshot.ramUsageFraction.coerceIn(0.03f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(CircleShape)
                )
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SpeedStatPill("Toplam Önbellek", MediaDownloadManager.formatBytes(snapshot.cacheSizeBytes), Modifier.weight(1f))
                SpeedStatPill("Görsel Önbellek", MediaDownloadManager.formatBytes(snapshot.imageCacheBytes), Modifier.weight(1f))
                SpeedStatPill("Aktif Özellik", snapshot.catalogFeatureCount.toString(), Modifier.weight(1f))
            }

            if (lastFreedBytesText.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.6f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = lastFreedBytesText,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = onBoost,
                    enabled = !isBoosting,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("boost_speed_button")
                ) {
                    Icon(Icons.Outlined.CleaningServices, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (isBoosting) "Temizleniyor…" else "Hızlandır & Temizle", maxLines = 1)
                }
                OutlinedButton(
                    onClick = onRefresh,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Icon(Icons.Outlined.Refresh, contentDescription = "Yenile", modifier = Modifier.size(18.dp))
                }
            }

            Text(
                text = "Not: Hızlandırma yalnızca görsel ve geçici önbelleği temizler; Instagram oturumunuz, taramalarınız ve galeri kayıtlarınız korunur. Aktif optimizasyonlar: RGB_565 görseller, 48 MB disk önbelleği, 160ms akıcı geçiş ve ön-indeksli arama.",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun SpeedStatPill(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold), color = MaterialTheme.colorScheme.primary, maxLines = 1)
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun CalculatorsSuiteCard() {
    var reachInput by remember { mutableStateOf("5000") }
    var likesInput by remember { mutableStateOf("320") }
    var commentsInput by remember { mutableStateOf("28") }
    var savesInput by remember { mutableStateOf("65") }
    var sharesInput by remember { mutableStateOf("40") }
    var unfollowCount by remember { mutableStateOf("180") }
    var dailyGrowth by remember { mutableStateOf("35") }
    var watchSec by remember { mutableStateOf("12") }
    var videoLenSec by remember { mutableStateOf("18") }

    val reach = reachInput.toFloatOrNull()?.coerceAtLeast(1f) ?: 1f
    val likes = likesInput.toFloatOrNull()?.coerceAtLeast(0f) ?: 0f
    val comments = commentsInput.toFloatOrNull()?.coerceAtLeast(0f) ?: 0f
    val saves = savesInput.toFloatOrNull()?.coerceAtLeast(0f) ?: 0f
    val shares = sharesInput.toFloatOrNull()?.coerceAtLeast(0f) ?: 0f
    val totalEng = likes + comments + saves + shares
    val erPct = (totalEng / reach) * 100f
    val saveRatio = if (likes > 0f) (saves / likes) * 100f else 0f
    val estFee = ((reach / 1000f) * (120f + erPct * 22f)).roundToInt()
    val viralBoost = ((shares * 3f + saves * 2f + comments * 1.5f) / reach * 100f)
    val safeDays = ((unfollowCount.toIntOrNull()?.coerceAtLeast(0) ?: 0) + 19) / 20
    val netDaily = dailyGrowth.toIntOrNull()?.coerceAtLeast(0) ?: 0
    val retentionPct = ((watchSec.toFloatOrNull() ?: 0f) / (videoLenSec.toFloatOrNull()?.coerceAtLeast(1f) ?: 1f) * 100f).coerceIn(0f, 150f)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(22.dp)),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("8'li Pro Hesaplayıcı Paketi", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                NumField("Erişim", reachInput, { reachInput = it.filter(Char::isDigit).take(8) }, Modifier.weight(1f))
                NumField("Beğeni", likesInput, { likesInput = it.filter(Char::isDigit).take(7) }, Modifier.weight(1f))
                NumField("Yorum", commentsInput, { commentsInput = it.filter(Char::isDigit).take(6) }, Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                NumField("Kaydetme", savesInput, { savesInput = it.filter(Char::isDigit).take(6) }, Modifier.weight(1f))
                NumField("Paylaşım", sharesInput, { sharesInput = it.filter(Char::isDigit).take(6) }, Modifier.weight(1f))
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CalcResultTile("Gerçek ER%", String.format(Locale.US, "%.2f%%", erPct), Modifier.weight(1f))
                CalcResultTile("Kaydet/Beğen", String.format(Locale.US, "%.1f%%", saveRatio), Modifier.weight(1f))
                CalcResultTile("Önerilen Ücret", "₺$estFee", Modifier.weight(1f))
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                NumField("Çıkarılacak", unfollowCount, { unfollowCount = it.filter(Char::isDigit).take(5) }, Modifier.weight(1f))
                NumField("Günlük +Takip", dailyGrowth, { dailyGrowth = it.filter(Char::isDigit).take(5) }, Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                NumField("Ort. İzleme (sn)", watchSec, { watchSec = it.filter(Char::isDigit).take(4) }, Modifier.weight(1f))
                NumField("Video Süresi (sn)", videoLenSec, { videoLenSec = it.filter(Char::isDigit).take(4) }, Modifier.weight(1f))
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CalcResultTile("Viral Çarpan", String.format(Locale.US, "%.1f", viralBoost), Modifier.weight(1f))
                CalcResultTile("Güvenli Gün", "$safeDays gün", Modifier.weight(1f))
                CalcResultTile("Tutma Oranı", String.format(Locale.US, "%.0f%%", retentionPct), Modifier.weight(1f))
            }

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Büyüme Tahmini: 30 gün +${netDaily * 30} · 90 gün +${netDaily * 90} · 180 gün +${netDaily * 180} takipçi",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(10.dp)
                )
            }
        }
    }
}

@Composable
private fun NumField(label: String, value: String, onValueChange: (String) -> Unit, modifier: Modifier = Modifier) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        shape = RoundedCornerShape(12.dp),
        modifier = modifier
    )
}

@Composable
private fun CalcResultTile(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold), color = MaterialTheme.colorScheme.primary, maxLines = 1)
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
        }
    }
}

@Composable
private fun TextFormatterSuiteCard(onCopy: (String, String) -> Unit) {
    var input by remember { mutableStateOf("") }
    val trLocale = Locale.forLanguageTag("tr-TR")
    val words = remember(input) { input.trim().split(Regex("\\s+")).count { it.isNotBlank() } }
    val hashtags = remember(input) { Regex("#[A-Za-zÇĞİÖŞÜçğıöşü0-9_]+").findAll(input).map { it.value }.toList() }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(22.dp)),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Metin, Bio & Hashtag Biçimlendirici", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
            OutlinedTextField(
                value = input,
                onValueChange = { input = it },
                placeholder = { Text("Bio, açıklama veya #etiketlerinizi buraya yazın…") },
                minLines = 3,
                maxLines = 6,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SpeedStatPill("Karakter", "${input.length}/150", Modifier.weight(1f))
                SpeedStatPill("Kelime", words.toString(), Modifier.weight(1f))
                SpeedStatPill("Hashtag", "${hashtags.size}/30", Modifier.weight(1f))
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = {
                        val cleaned = input.lines().joinToString("\n") { it.ifBlank { "\u2063" } }
                        onCopy(cleaned, "Boşluk korumalı açıklama")
                    },
                    enabled = input.isNotBlank(),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                ) {
                    Text("Satır Koru", maxLines = 1)
                }
                OutlinedButton(
                    onClick = {
                        val titled = input.split(" ").joinToString(" ") { w ->
                            w.replaceFirstChar { if (it.isLowerCase()) it.titlecase(trLocale) else it.toString() }
                        }
                        input = titled
                    },
                    enabled = input.isNotBlank(),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                ) {
                    Text("Başlık Stili", maxLines = 1)
                }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = {
                        val unique = hashtags.distinctBy { it.lowercase(trLocale) }.shuffled()
                        if (unique.isNotEmpty()) {
                            val out = unique.joinToString(" ")
                            input = out
                            onCopy(out, "Karıştırılmış hashtagler")
                        }
                    },
                    enabled = hashtags.isNotEmpty(),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                ) {
                    Icon(Icons.Outlined.Shuffle, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Hashtag Karıştır", maxLines = 1)
                }
                OutlinedButton(
                    onClick = { onCopy(input, "Metin") },
                    enabled = input.isNotBlank(),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Icon(Icons.Outlined.ContentCopy, contentDescription = "Kopyala", modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}

@Composable
private fun AuditChecklistCard(
    checkedIds: Set<String>,
    onToggle: (String) -> Unit,
    onReset: () -> Unit
) {
    val total = V8PowerToolsData.auditChecklist.size
    val done = V8PowerToolsData.auditChecklist.count { it.id in checkedIds }
    val progress = if (total > 0) done.toFloat() / total.toFloat() else 0f

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(18.dp)),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Hesap Sağlığı & SEO ($done/$total)", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                    TextButtonOrSmallReset(onReset = onReset, enabled = done > 0)
                }
                LinearProgressIndicator(
                    progress = { progress.coerceIn(0.02f, 1f) },
                    modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape)
                )
            }
        }

        V8PowerToolsData.auditChecklist.forEach { item ->
            val checked = item.id in checkedIds
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, if (checked) MaterialTheme.colorScheme.tertiary.copy(alpha = 0.5f) else MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp))
                    .clickable { onToggle(item.id) },
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = if (checked) Icons.Filled.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                        contentDescription = null,
                        tint = if (checked) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(22.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(item.title, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold), color = MaterialTheme.colorScheme.onSurface)
                        Text("${item.group} · ${item.tip}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

@Composable
private fun TextButtonOrSmallReset(onReset: () -> Unit, enabled: Boolean) {
    androidx.compose.material3.TextButton(
        onClick = onReset,
        enabled = enabled,
        modifier = Modifier.heightIn(min = 48.dp)
    ) {
        Text("Sıfırla")
    }
}

@Composable
private fun TemplateBankList(
    items: List<PowerTemplateItem>,
    proStartIdx: Int,
    isProActive: Boolean,
    onCopy: (PowerTemplateItem) -> Unit,
    onOpenPaywall: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        items.forEachIndexed { idx, item ->
            val isProItem = idx >= proStartIdx
            val locked = isProItem && !isProActive
            Card(
                onClick = { if (locked) onOpenPaywall() else onCopy(item) },
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp)),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = item.title,
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            if (isProItem) {
                                ProTinyBadge(isUnlocked = isProActive)
                            } else if (item.tag.isNotBlank()) {
                                Surface(shape = CircleShape, color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f)) {
                                    Text(item.tag, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp))
                                }
                            }
                        }
                        Text(
                            text = if (locked) "Bu şablonu açmak için Pro'ya geçin." else item.content,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = { if (locked) onOpenPaywall() else onCopy(item) }) {
                        Icon(
                            imageVector = Icons.Outlined.ContentCopy,
                            contentDescription = "Kopyala",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}
