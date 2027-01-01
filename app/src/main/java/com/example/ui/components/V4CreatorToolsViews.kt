package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilledTonalButton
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.AspectRatioGuide
import com.example.data.model.GiveawayResult
import com.example.data.model.QuickContentNote
import java.util.Locale

@Composable
fun AspectRatioSafeZoneTool() {
    var selected by remember { mutableStateOf(AspectRatioGuide.REELS) }
    var showGrid by remember { mutableStateOf(true) }
    var showSafeZone by remember { mutableStateOf(true) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = "En-Boy Oranı & Güvenli Alan Rehberi",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = "Reels/Hikaye arayüz düğmelerinin yazılarınızı kapatmaması için piksel güvenli alanını test edin.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            AspectRatioGuide.entries.forEach { guide ->
                FilterChip(
                    selected = selected == guide,
                    onClick = { selected = guide },
                    label = { Text(guide.label, maxLines = 1) },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                )
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(MaterialTheme.colorScheme.surfaceContainer)
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(20.dp))
                .padding(18.dp),
            contentAlignment = Alignment.Center
        ) {
            val primaryColor = MaterialTheme.colorScheme.primary
            val tertiaryColor = MaterialTheme.colorScheme.tertiary
            val errorColor = MaterialTheme.colorScheme.error
            Box(
                modifier = Modifier
                    .fillMaxWidth(if (selected == AspectRatioGuide.REELS) 0.56f else 0.92f)
                    .aspectRatio(selected.ratioW / selected.ratioH)
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(
                                primaryColor.copy(alpha = 0.22f),
                                tertiaryColor.copy(alpha = 0.16f)
                            )
                        )
                    )
                    .border(2.dp, primaryColor, RoundedCornerShape(14.dp))
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    if (showGrid) {
                        val lineColor = Color.White.copy(alpha = 0.4f)
                        drawLine(lineColor, Offset(size.width / 3f, 0f), Offset(size.width / 3f, size.height), 1.5f)
                        drawLine(lineColor, Offset(size.width * 2f / 3f, 0f), Offset(size.width * 2f / 3f, size.height), 1.5f)
                        drawLine(lineColor, Offset(0f, size.height / 3f), Offset(size.width, size.height / 3f), 1.5f)
                        drawLine(lineColor, Offset(0f, size.height * 2f / 3f), Offset(size.width, size.height * 2f / 3f), 1.5f)
                    }
                    if (showSafeZone) {
                        val dash = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f)
                        val padTop = if (selected == AspectRatioGuide.REELS) size.height * 0.14f else size.height * 0.08f
                        val padBottom = if (selected == AspectRatioGuide.REELS) size.height * 0.24f else size.height * 0.08f
                        val padRight = if (selected == AspectRatioGuide.REELS) size.width * 0.16f else size.width * 0.06f
                        val padLeft = size.width * 0.06f
                        drawRect(
                            color = errorColor.copy(alpha = 0.22f),
                            topLeft = Offset(0f, size.height - padBottom),
                            size = Size(size.width, padBottom)
                        )
                        drawRect(
                            color = tertiaryColor,
                            topLeft = Offset(padLeft, padTop),
                            size = Size(size.width - padLeft - padRight, size.height - padTop - padBottom),
                            style = Stroke(width = 3f, pathEffect = dash)
                        )
                    }
                }
                Column(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = selected.label,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = selected.recommendedPx,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = showGrid,
                onClick = { showGrid = !showGrid },
                label = { Text("3×3 Kılavuz") },
                modifier = Modifier.heightIn(min = 48.dp)
            )
            FilterChip(
                selected = showSafeZone,
                onClick = { showSafeZone = !showSafeZone },
                label = { Text("Güvenli Metin Alanı") },
                modifier = Modifier.heightIn(min = 48.dp)
            )
        }
    }
}

@Composable
fun GiveawayPickerTool(
    onShareResult: (String) -> Unit,
    onNotify: (String, Boolean) -> Unit
) {
    var rawParticipants by remember { mutableStateOf("") }
    var winnerCount by remember { mutableIntStateOf(1) }
    var backupCount by remember { mutableIntStateOf(2) }
    var deduplicate by remember { mutableStateOf(true) }
    var result by remember { mutableStateOf<GiveawayResult?>(null) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = "Çekiliş & Yorum Seçici",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = "Her satıra bir kullanıcı adı yapıştırın, adil ve rastgele kazanan + yedek belirleyin.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        OutlinedTextField(
            value = rawParticipants,
            onValueChange = { rawParticipants = it },
            label = { Text("Katılımcılar (her satıra bir @kullanici)") },
            placeholder = { Text("@ayse\n@mehmet\n@deniz\n@can") },
            minLines = 4,
            maxLines = 7,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("giveaway_input")
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Checkbox(checked = deduplicate, onCheckedChange = { deduplicate = it })
                Text("Çiftleri temizle", style = MaterialTheme.typography.bodySmall)
            }
            OutlinedButton(
                onClick = { winnerCount = if (winnerCount >= 10) 1 else winnerCount + 1 },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.heightIn(min = 48.dp)
            ) { Text("Asıl: $winnerCount") }
            OutlinedButton(
                onClick = { backupCount = if (backupCount >= 10) 0 else backupCount + 1 },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.heightIn(min = 48.dp)
            ) { Text("Yedek: $backupCount") }
        }

        Button(
            onClick = {
                val all = rawParticipants
                    .split("\n", ",", ";")
                    .map { it.trim().removePrefix("@") }
                    .filter { it.isNotEmpty() }
                val pool = if (deduplicate) all.distinctBy { it.lowercase(Locale.ROOT) } else all
                if (pool.isEmpty()) {
                    onNotify("Önce en az bir katılımcı ekleyin.", true)
                    return@Button
                }
                val shuffled = pool.shuffled()
                val winners = shuffled.take(winnerCount)
                val backups = shuffled.drop(winnerCount).take(backupCount)
                result = GiveawayResult(
                    winners = winners,
                    backups = backups,
                    totalEntries = all.size,
                    uniqueEntries = pool.distinctBy { it.lowercase(Locale.ROOT) }.size
                )
            },
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 50.dp)
                .testTag("giveaway_draw_button")
        ) {
            Icon(Icons.Filled.Casino, contentDescription = null, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Çekilişi Başlat")
        }

        result?.let { r ->
            val summaryText = buildString {
                appendLine("🎉 Çekiliş Sonuçları (${r.uniqueEntries} tekil katılımcı)")
                appendLine()
                appendLine("Kazananlar:")
                r.winners.forEachIndexed { i, u -> appendLine("${i + 1}. @$u") }
                if (r.backups.isNotEmpty()) {
                    appendLine()
                    appendLine("Yedek Talihliler:")
                    r.backups.forEachIndexed { i, u -> appendLine("${i + 1}. @$u") }
                }
            }.trim()

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.5.dp, MaterialTheme.colorScheme.tertiary, RoundedCornerShape(18.dp)),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.25f))
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = summaryText,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    FilledTonalButton(
                        onClick = { onShareResult(summaryText) },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Outlined.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Sonucu Paylaş")
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SmartCaptionTool(
    onNotify: (String, Boolean) -> Unit
) {
    val clipboard = LocalClipboardManager.current
    var text by remember { mutableStateOf("") }

    val words = remember(text) { text.trim().split(Regex("\\s+")).count { it.isNotEmpty() } }
    val hashtags = remember(text) { Regex("#[\\p{L}0-9_]+").findAll(text).count() }
    val mentions = remember(text) { Regex("@[A-Za-z0-9._]+").findAll(text).count() }

    val ctas = listOf(
        "Kaydet ki lazım olunca kaybetme! 📌",
        "Arkadaşına gönder, o da görsün 🚀",
        "Yorumlara en beğendiğini yaz 👇",
        "Takipte kal, devamı geliyor ✨"
    )

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = "Akıllı Açıklama & Metin Araçları",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface
        )
        OutlinedTextField(
            value = text,
            onValueChange = { text = it },
            label = { Text("Gönderi açıklaması") },
            minLines = 4,
            maxLines = 8,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        )
        Text(
            text = "${text.length}/2200 karakter · $words kelime · $hashtags etiket · $mentions bahsetme",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            OutlinedButton(
                onClick = { text = text.uppercase(Locale.forLanguageTag("tr-TR")) },
                modifier = Modifier.heightIn(min = 48.dp)
            ) { Text("BÜYÜK") }
            OutlinedButton(
                onClick = { text = text.lowercase(Locale.forLanguageTag("tr-TR")) },
                modifier = Modifier.heightIn(min = 48.dp)
            ) { Text("küçük") }
            OutlinedButton(
                onClick = { text = text.replace(Regex("#[\\p{L}0-9_]+"), "").replace(Regex(" {2,}"), " ").trim() },
                modifier = Modifier.heightIn(min = 48.dp)
            ) { Text("Etiket Sil") }
            OutlinedButton(
                onClick = { text = text.lines().joinToString("\n\u2063\n") { it.trim() } },
                modifier = Modifier.heightIn(min = 48.dp)
            ) { Text("Boşluk Koru") }
            Button(
                onClick = {
                    if (text.isNotBlank()) {
                        clipboard.setText(AnnotatedString(text))
                        onNotify("Açıklama panoya kopyalandı.", false)
                    }
                },
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Kopyala")
            }
        }
        Text(
            text = "Tek Dokunuş CTA Ekle",
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onSurface
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            ctas.forEach { cta ->
                FilterChip(
                    selected = false,
                    onClick = { text = if (text.isBlank()) cta else "$text\n\n$cta" },
                    label = { Text(cta, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    modifier = Modifier.heightIn(min = 48.dp)
                )
            }
        }
    }
}

@Composable
fun QuickContentNotesCard(
    notes: List<QuickContentNote>,
    onAddNote: (String, String, String) -> Unit,
    onTogglePin: (String) -> Unit,
    onDeleteNote: (String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var body by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Fikir") }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(20.dp)),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = "Hızlı İçerik Notları (${notes.size})",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Başlık") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = body,
                onValueChange = { body = it },
                label = { Text("Fikir, kanca veya iş birliği notu…") },
                minLines = 2,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                listOf("Fikir", "Hook", "Reels").forEach { cat ->
                    FilterChip(
                        selected = category == cat,
                        onClick = { category = cat },
                        label = { Text(cat) },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                }
                Spacer(modifier = Modifier.weight(1f))
                FilledTonalButton(
                    onClick = {
                        if (title.isNotBlank() || body.isNotBlank()) {
                            onAddNote(title.ifBlank { category }, body, category)
                            title = ""
                            body = ""
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Text("Ekle")
                }
            }
            notes.sortedByDescending { it.pinned }.forEach { note ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (note.pinned) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f) else MaterialTheme.colorScheme.surfaceContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = note.title,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.secondaryContainer
                                ) {
                                    Text(
                                        text = note.category,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            if (note.body.isNotBlank()) {
                                Text(
                                    text = note.body,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        IconButton(onClick = { onTogglePin(note.id) }) {
                            Icon(
                                imageVector = if (note.pinned) Icons.Filled.PushPin else Icons.Outlined.PushPin,
                                contentDescription = "Sabitle",
                                tint = if (note.pinned) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        IconButton(onClick = { onDeleteNote(note.id) }) {
                            Icon(
                                imageVector = Icons.Outlined.DeleteOutline,
                                contentDescription = "Sil",
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
