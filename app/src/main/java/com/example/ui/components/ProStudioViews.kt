package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.content.ContentToolkit
import com.example.data.model.GridPlannerSlot
import com.example.data.model.ProFeatureKey
import com.example.data.model.SavedHashtagFolder

private fun copyToClip(context: Context, label: String, text: String, onNotify: (String, Boolean) -> Unit) {
    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
    cm?.setPrimaryClip(ClipData.newPlainText(label, text))
    onNotify("\"$label\" panoya kopyalandı.", false)
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProStudioContentSection(
    selectedTab: Int,
    onSelectTab: (Int) -> Unit,
    isProActive: Boolean,
    defaultHandle: String,
    defaultName: String,
    gridSlots: List<GridPlannerSlot>,
    hashtagFolders: List<SavedHashtagFolder>,
    onImportGridPhotos: (List<android.net.Uri>) -> Unit,
    onSwapGridSlots: (Int, Int) -> Unit,
    onClearGridSlot: (Int) -> Unit,
    onAddHashtagFolder: (String, List<String>) -> Unit,
    onRotateHashtagFolder: (String) -> Unit,
    onDeleteHashtagFolder: (String) -> Unit,
    onOpenPaywall: (ProFeatureKey) -> Unit,
    onNotify: (String, Boolean) -> Unit
) {
    val context = LocalContext.current
    val tabs = listOf(
        "Fontlar", "Hashtag", "Şablon", "Hesap", "Saatler",
        "Bio Önizle", "9'lu Grid", "Klasörler",
        "Oran / Kapak", "Çekiliş", "Açıklama"
    )
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            tabs.forEachIndexed { idx, title ->
                FilterChip(
                    selected = selectedTab == idx,
                    onClick = { onSelectTab(idx) },
                    label = { Text(title, maxLines = 1) },
                    modifier = Modifier.heightIn(min = 48.dp)
                )
            }
        }

        when (selectedTab) {
            0 -> StylishFontsTool(isProActive, onOpenPaywall, onNotify)
            1 -> HashtagGeneratorTool(onNotify)
            2 -> TemplatesTool(isProActive, onOpenPaywall, onNotify)
            3 -> EngagementCalculatorTool()
            4 -> BestPostingTimesTool()
            5 -> BioPreviewTool(defaultHandle = defaultHandle, defaultName = defaultName, onNotify = onNotify)
            6 -> NineGridPlannerTool(
                slots = gridSlots,
                onImportPhotos = onImportGridPhotos,
                onSwapSlots = onSwapGridSlots,
                onClearSlot = onClearGridSlot
            )
            7 -> HashtagFoldersTool(
                folders = hashtagFolders,
                onAddFolder = onAddHashtagFolder,
                onRotateFolder = onRotateHashtagFolder,
                onDeleteFolder = onDeleteHashtagFolder,
                onNotify = onNotify
            )
            8 -> AspectRatioSafeZoneTool()
            9 -> GiveawayPickerTool(
                onShareResult = { text -> copyToClip(context, "Çekiliş Sonucu", text, onNotify) },
                onNotify = onNotify
            )
            else -> SmartCaptionTool(onNotify = onNotify)
        }
    }
}

@Composable
private fun StylishFontsTool(
    isProActive: Boolean,
    onOpenPaywall: (ProFeatureKey) -> Unit,
    onNotify: (String, Boolean) -> Unit
) {
    val context = LocalContext.current
    var input by remember { mutableStateOf("TakipAnaliz Pro") }
    val styles = remember(input) { ContentToolkit.generateStylishFonts(input) }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(
            value = input,
            onValueChange = { if (it.length <= 150) input = it },
            label = { Text("Biyografi veya Başlık (${input.length}/150)") },
            singleLine = false,
            maxLines = 3,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        )
        styles.forEach { item ->
            val locked = item.isPro && !isProActive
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
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = item.styleName,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary
                            )
                            if (item.isPro) {
                                ProTinyBadge(isUnlocked = isProActive)
                            }
                        }
                        Text(
                            text = if (locked) "Pro ile tüm karakterleri açın" else item.output,
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (locked) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface
                        )
                    }
                    IconButton(
                        onClick = {
                            if (locked) onOpenPaywall(ProFeatureKey.CONTENT_STUDIO)
                            else copyToClip(context, item.styleName, item.output, onNotify)
                        }
                    ) {
                        Icon(
                            imageVector = if (locked) Icons.Filled.Lock else Icons.Outlined.ContentCopy,
                            contentDescription = if (locked) "Pro kilidini aç" else "Kopyala",
                            tint = if (locked) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HashtagGeneratorTool(onNotify: (String, Boolean) -> Unit) {
    val context = LocalContext.current
    var keyword by remember { mutableStateOf("kahve istanbul") }
    val (tags, warnings) = remember(keyword) { ContentToolkit.generateHashtags(keyword) }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(
            value = keyword,
            onValueChange = { keyword = it },
            label = { Text("Anahtar kelimeler") },
            placeholder = { Text("örn: seyahat fotoğraf deniz") },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        )
        if (warnings.isNotEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.errorContainer)
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Outlined.WarningAmber, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                Text(
                    text = "Spam riski olan etiket uyarısı: ${warnings.joinToString(", ") { "#$it" }}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onErrorContainer
                )
            }
        }
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(18.dp)),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Üretilen Etiket Seti (${tags.size}/30)",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    tags.forEach { tag ->
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surfaceContainer
                        ) {
                            Text(
                                text = tag,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
                OutlinedButton(
                    onClick = { copyToClip(context, "Hashtag Seti", tags.joinToString(" "), onNotify) },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                ) {
                    Icon(Icons.Outlined.ContentCopy, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("30 Etiketi Kopyala")
                }
            }
        }
    }
}

@Composable
private fun TemplatesTool(
    isProActive: Boolean,
    onOpenPaywall: (ProFeatureKey) -> Unit,
    onNotify: (String, Boolean) -> Unit
) {
    val context = LocalContext.current
    var spacingDraft by remember { mutableStateOf("İlk satır\n\nBoşluk korumalı ikinci satır") }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(18.dp)),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Görünmez Boşluk Formatlayıcı",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                )
                OutlinedTextField(
                    value = spacingDraft,
                    onValueChange = { spacingDraft = it },
                    minLines = 3,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedButton(
                    onClick = {
                        copyToClip(
                            context,
                            "Formatlı Metin",
                            ContentToolkit.formatInstagramSpacing(spacingDraft),
                            onNotify
                        )
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                ) {
                    Icon(Icons.Outlined.ContentCopy, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Instagram Uyumlu Kopyala")
                }
            }
        }

        ContentToolkit.captionTemplates.forEach { tpl ->
            val locked = tpl.isPro && !isProActive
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
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "${tpl.category} · ${tpl.title}",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary
                            )
                            if (tpl.isPro) ProTinyBadge(isUnlocked = isProActive)
                        }
                        Text(
                            text = if (locked) "Pro şablonun kilidini açarak kopyalayın." else tpl.text,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(
                        onClick = {
                            if (locked) onOpenPaywall(ProFeatureKey.CONTENT_STUDIO)
                            else copyToClip(context, tpl.title, tpl.text, onNotify)
                        }
                    ) {
                        Icon(
                            imageVector = if (locked) Icons.Filled.Lock else Icons.Outlined.ContentCopy,
                            contentDescription = if (locked) "Pro kilidini aç" else "Şablonu kopyala",
                            tint = if (locked) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EngagementCalculatorTool() {
    var followers by remember { mutableStateOf("2500") }
    var avgLikes by remember { mutableStateOf("140") }
    var avgComments by remember { mutableStateOf("12") }
    var avgSaves by remember { mutableStateOf("28") }
    var avgShares by remember { mutableStateOf("16") }
    var dailyGrowth by remember { mutableStateOf("18") }
    var goalFollowers by remember { mutableStateOf("10000") }

    val metrics = remember(followers, avgLikes, avgComments, avgSaves, avgShares, dailyGrowth, goalFollowers) {
        ContentToolkit.calculateCreatorMetrics(
            followers = followers.toIntOrNull() ?: 1,
            avgLikes = avgLikes.toIntOrNull() ?: 0,
            avgComments = avgComments.toIntOrNull() ?: 0,
            avgSaves = avgSaves.toIntOrNull() ?: 0,
            avgShares = avgShares.toIntOrNull() ?: 0,
            dailyGrowth = dailyGrowth.toIntOrNull() ?: 0,
            goalFollowers = goalFollowers.toIntOrNull() ?: 0
        )
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            CalcField("Takipçi", followers, { followers = it.filter(Char::isDigit) }, Modifier.weight(1f))
            CalcField("Ort. Beğeni", avgLikes, { avgLikes = it.filter(Char::isDigit) }, Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            CalcField("Yorum", avgComments, { avgComments = it.filter(Char::isDigit) }, Modifier.weight(1f))
            CalcField("Kaydetme", avgSaves, { avgSaves = it.filter(Char::isDigit) }, Modifier.weight(1f))
            CalcField("Paylaşım", avgShares, { avgShares = it.filter(Char::isDigit) }, Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            CalcField("Günlük Artış", dailyGrowth, { dailyGrowth = it.filter(Char::isDigit) }, Modifier.weight(1f))
            CalcField("Hedef Takipçi", goalFollowers, { goalFollowers = it.filter(Char::isDigit) }, Modifier.weight(1f))
        }

        metrics.chunked(2).forEach { pair ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                pair.forEach { m ->
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp)),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(m.title, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(
                                m.valueText,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(m.hint, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CalcField(label: String, value: String, onValueChange: (String) -> Unit, modifier: Modifier) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, maxLines = 1) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        shape = RoundedCornerShape(14.dp),
        modifier = modifier
    )
}

@Composable
private fun BestPostingTimesTool() {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        ContentToolkit.bestPostingTimes.forEach { slot ->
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
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Schedule,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(slot.category, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                        Text("Hafta içi: ${slot.weekdaySlots}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("Hafta sonu: ${slot.weekendSlots}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.tertiary)
                    }
                }
            }
        }
    }
}

@Composable
fun ProTinyBadge(isUnlocked: Boolean) {
    Surface(
        shape = CircleShape,
        color = if (isUnlocked) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.secondaryContainer
    ) {
        Text(
            text = if (isUnlocked) "PRO" else "PRO",
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = if (isUnlocked) MaterialTheme.colorScheme.onTertiaryContainer else MaterialTheme.colorScheme.onSecondaryContainer,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
        )
    }
}
