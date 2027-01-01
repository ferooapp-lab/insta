package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.outlined.AutoFixHigh
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.CleaningServices
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.ContentPaste
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Link
import androidx.compose.material.icons.outlined.OpenInBrowser
import androidx.compose.material.icons.outlined.OpenInNew
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Sort
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.model.DetectedMediaItem
import com.example.data.model.DetectedMediaType
import com.example.data.model.DownloadedMediaRecord
import com.example.ui.i18n.AppStrings
import com.example.ui.i18n.LocalAppLanguage
import com.example.util.MediaDownloadManager
import java.util.Locale

@Composable
fun ProMediaDownloaderSection(
    mediaRecords: List<DownloadedMediaRecord>,
    isDownloading: Boolean,
    downloadProgress: Int,
    downloadStatusText: String,
    hasInstagramSession: Boolean = false,
    onDownloadFromUrl: (String, DetectedMediaType) -> Unit,
    onOpenUrlInScanner: (String, Boolean) -> Unit,
    onCaptureFromActiveScanner: () -> Unit,
    onDeleteRecord: (DownloadedMediaRecord) -> Unit,
    onCleanMissingRecords: () -> Unit = {},
    onClearAllRecords: () -> Unit = {},
    onNotify: (String, Boolean) -> Unit
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val lang = LocalAppLanguage.current

    var urlInput by remember { mutableStateOf("") }
    var clipboardSuggestion by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf("Tümü") }
    var vaultQuery by remember { mutableStateOf("") }
    var vaultSort by remember { mutableStateOf("Yeni") } // Yeni, Boyut, Ad
    var showClearDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        val clip = runCatching { clipboard.getText()?.text.orEmpty().trim() }.getOrDefault("")
        if (clip.startsWith("http://") || clip.startsWith("https://")) {
            clipboardSuggestion = clip
        }
    }

    val totalBytes = remember(mediaRecords) { mediaRecords.sumOf { it.sizeBytes } }
    val filteredRecords = remember(mediaRecords, filter, vaultQuery, vaultSort) {
        val q = vaultQuery.trim().lowercase(Locale.forLanguageTag("tr-TR"))
        val base = mediaRecords.filter { rec ->
            val typeOk = when (filter) {
                "Fotoğraf" -> rec.mediaType == DetectedMediaType.IMAGE
                "Video" -> rec.mediaType == DetectedMediaType.VIDEO
                else -> true
            }
            val queryOk = q.isEmpty() ||
                rec.fileName.lowercase(Locale.forLanguageTag("tr-TR")).contains(q) ||
                rec.author.lowercase(Locale.forLanguageTag("tr-TR")).contains(q)
            typeOk && queryOk
        }
        when (vaultSort) {
            "Boyut" -> base.sortedByDescending { it.sizeBytes }
            "Ad" -> base.sortedBy { it.fileName.lowercase(Locale.ROOT) }
            else -> base.sortedByDescending { it.downloadedAtMillis }
        }
    }

    val heroGradient = Brush.linearGradient(
        listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.secondary)
    )
    val glassBorder = Brush.horizontalGradient(
        listOf(
            MaterialTheme.colorScheme.outlineVariant,
            MaterialTheme.colorScheme.primary.copy(alpha = 0.55f),
            MaterialTheme.colorScheme.outlineVariant
        )
    )

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            title = { Text("Arşivi Temizle") },
            text = { Text("İndirilenler listesindeki tüm ${mediaRecords.size} medya kaydı kaldırılsın mı?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showClearDialog = false
                        onClearAllRecords()
                    }
                ) {
                    Text("Tümünü Sil", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) { Text("İptal") }
            }
        )
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Ultra-Luxury Glass Hero Downloader Card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(26.dp))
                .background(
                    Brush.verticalGradient(
                        listOf(
                            MaterialTheme.colorScheme.surfaceContainerHigh,
                            MaterialTheme.colorScheme.surface
                        )
                    )
                )
                .border(1.1.dp, glassBorder, RoundedCornerShape(26.dp))
                .padding(16.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(15.dp))
                            .background(heroGradient),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Download,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = AppStrings.pick(lang, "HD Medya İndirici v7", "HD Media Downloader v7"),
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                            ) {
                                Text(
                                    text = "MP4 + HD",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Text(
                            text = AppStrings.pick(
                                lang,
                                "API + JSON + Blob-Bypass motoruyla fotoğraf, Reels & karusel indirir",
                                "API + JSON + Blob-bypass engine for photos, Reels & carousels"
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Live Session & Zero-Permission Health Strip
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (hasInstagramSession) {
                            MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.65f)
                        } else {
                            MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f)
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = if (hasInstagramSession) Icons.Outlined.CheckCircle else Icons.Outlined.Info,
                                contentDescription = null,
                                tint = if (hasInstagramSession) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = if (hasInstagramSession) "Oturum Hazır" else "Giriş Önerilir",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        modifier = Modifier.weight(1f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.VerifiedUser,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = "İzinsiz MediaStore",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                // Smart Clipboard Auto-Detect Pill
                AnimatedVisibility(visible = clipboardSuggestion.isNotBlank() && urlInput.isBlank()) {
                    Surface(
                        onClick = {
                            urlInput = MediaDownloadManager.cleanTrackingParams(clipboardSuggestion)
                            clipboardSuggestion = ""
                            onNotify("Bağlantı yapıştırıldı ve takip kodları temizlendi.", false)
                        },
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .border(0.8.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Link,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Panoda bağlantı algılandı · Tek dokunuşla yapıştır",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = clipboardSuggestion,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            IconButton(onClick = { clipboardSuggestion = "" }) {
                                Icon(Icons.Outlined.Close, contentDescription = "Gizle", modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = urlInput,
                    onValueChange = { urlInput = it },
                    label = { Text(AppStrings.pick(lang, "Instagram Reels/gönderi veya doğrudan link", "Instagram Reel/post or direct media URL")) },
                    placeholder = { Text("https://www.instagram.com/reel/...") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    trailingIcon = {
                        Row {
                            if (urlInput.isNotEmpty()) {
                                IconButton(
                                    onClick = {
                                        val cleaned = MediaDownloadManager.cleanTrackingParams(urlInput)
                                        urlInput = cleaned
                                        onNotify("Takip parametreleri (?igsh / ?utm) temizlendi.", false)
                                    }
                                ) {
                                    Icon(Icons.Outlined.AutoFixHigh, contentDescription = "Linki temizle", tint = MaterialTheme.colorScheme.primary)
                                }
                                IconButton(onClick = { urlInput = "" }) {
                                    Icon(Icons.Outlined.Close, contentDescription = "Temizle")
                                }
                            } else {
                                IconButton(
                                    onClick = {
                                        val pasted = runCatching { clipboard.getText()?.text.orEmpty().trim() }.getOrDefault("")
                                        if (pasted.isNotEmpty()) {
                                            urlInput = MediaDownloadManager.cleanTrackingParams(pasted)
                                        } else {
                                            onNotify("Panoda bağlantı bulunamadı.", true)
                                        }
                                    }
                                ) {
                                    Icon(Icons.Outlined.ContentPaste, contentDescription = "Yapıştır")
                                }
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("media_url_input")
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            val raw = urlInput.trim()
                            if (!raw.startsWith("http://") && !raw.startsWith("https://")) {
                                onNotify("Lütfen geçerli bir https:// bağlantısı girin.", true)
                                return@Button
                            }
                            val clean = MediaDownloadManager.cleanTrackingParams(raw)
                            if (MediaDownloadManager.isInstagramMediaPageUrl(clean) && !MediaDownloadManager.isLikelyDirectMediaUrl(clean)) {
                                onOpenUrlInScanner(clean, true)
                            } else {
                                val type = if (clean.contains(".mp4", true) || clean.contains(".webm", true) || clean.contains(".mov", true)) {
                                    DetectedMediaType.VIDEO
                                } else {
                                    DetectedMediaType.IMAGE
                                }
                                onDownloadFromUrl(clean, type)
                            }
                        },
                        enabled = !isDownloading,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("media_download_url_button")
                    ) {
                        Icon(Icons.Outlined.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(AppStrings.pick(lang, "Otomatik Yakala / İndir", "Auto-Grab / Download"), maxLines = 1)
                    }

                    FilledTonalButton(
                        onClick = onCaptureFromActiveScanner,
                        enabled = !isDownloading,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("media_capture_active_page_button")
                    ) {
                        Icon(Icons.Outlined.OpenInBrowser, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(AppStrings.pick(lang, "Sayfa", "Page"), maxLines = 1)
                    }
                }

                AnimatedVisibility(visible = isDownloading || downloadStatusText.isNotBlank()) {
                    val isErrorLike = downloadStatusText.contains("başarısız", true) ||
                        downloadStatusText.contains("reddedildi", true) ||
                        downloadStatusText.contains("bulunamadı", true) ||
                        downloadStatusText.contains("hata", true) ||
                        downloadStatusText.contains("dolmuş", true) ||
                        downloadStatusText.contains("giriş yap", true)
                    Column(
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (isErrorLike) MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.55f)
                                else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                            )
                            .padding(10.dp)
                    ) {
                        if (isDownloading) {
                            LinearProgressIndicator(
                                progress = { (downloadProgress / 100f).coerceIn(0.05f, 1f) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(CircleShape)
                            )
                        }
                        if (downloadStatusText.isNotBlank()) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = if (isErrorLike) Icons.Outlined.ErrorOutline else Icons.Outlined.CheckCircle,
                                    contentDescription = null,
                                    tint = if (isErrorLike) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = downloadStatusText,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                                    color = if (isErrorLike) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }

                // Helpful Guide Strip
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainer)
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Shield,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = AppStrings.pick(
                            lang,
                            "Kayıt yeri: Galeri → Pictures/TakipAnaliz & Movies/TakipAnaliz. Yalnızca izinli içerikleri indirin.",
                            "Saved to: Gallery → Pictures/TakipAnaliz & Movies/TakipAnaliz. Only save permitted content."
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Vault Stats Strip
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            MiniVaultStat(label = "Toplam", value = mediaRecords.size.toString(), modifier = Modifier.weight(1f))
            MiniVaultStat(label = "Fotoğraf", value = mediaRecords.count { it.mediaType == DetectedMediaType.IMAGE }.toString(), modifier = Modifier.weight(1f))
            MiniVaultStat(label = "Video", value = mediaRecords.count { it.mediaType == DetectedMediaType.VIDEO }.toString(), modifier = Modifier.weight(1f))
            MiniVaultStat(label = "Boyut", value = MediaDownloadManager.formatBytes(totalBytes), modifier = Modifier.weight(1f))
        }

        // Search + Sort + Maintenance Bar
        if (mediaRecords.isNotEmpty()) {
            OutlinedTextField(
                value = vaultQuery,
                onValueChange = { vaultQuery = it },
                placeholder = { Text("Arşivde dosya veya @hesap ara…") },
                leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                trailingIcon = {
                    if (vaultQuery.isNotEmpty()) {
                        IconButton(onClick = { vaultQuery = "" }) {
                            Icon(Icons.Outlined.Close, contentDescription = "Temizle")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Tümü", "Fotoğraf", "Video").forEach { item ->
                        FilterChip(
                            selected = filter == item,
                            onClick = { filter = item },
                            label = { Text(item) },
                            modifier = Modifier.heightIn(min = 48.dp)
                        )
                    }
                }
                TextButton(
                    onClick = {
                        vaultSort = when (vaultSort) {
                            "Yeni" -> "Boyut"
                            "Boyut" -> "Ad"
                            else -> "Yeni"
                        }
                    },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Icon(Icons.Outlined.Sort, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(vaultSort)
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onCleanMissingRecords,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                ) {
                    Icon(Icons.Outlined.CleaningServices, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(5.dp))
                    Text("Eksikleri Temizle", maxLines = 1)
                }
                OutlinedButton(
                    onClick = { showClearDialog = true },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Icon(Icons.Outlined.DeleteOutline, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Temizle", maxLines = 1)
                }
            }
        }

        if (filteredRecords.isEmpty()) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(20.dp)),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.FolderOpen,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(36.dp)
                    )
                    Text(
                        text = if (mediaRecords.isEmpty()) {
                            AppStrings.pick(lang, "İndirilenler arşivi henüz boş", "Downloads vault is empty")
                        } else {
                            "Arama/filtreyle eşleşen dosya yok"
                        },
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = AppStrings.pick(
                            lang,
                            "Yukarıya bir Reels/gönderi linki yapıştırıp 'Otomatik Yakala'ya basın veya Tara ekranındaki İndir simgesini kullanın.",
                            "Paste a Reel/post link above to auto-grab, or tap Download in Scan."
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                filteredRecords.forEach { record ->
                    MediaVaultRow(
                        record = record,
                        onOpen = {
                            MediaDownloadManager.openRecord(context, record).onFailure {
                                onNotify("Dosya açılamadı. Galeri uygulamasında silinmiş olabilir.", true)
                            }
                        },
                        onShare = {
                            MediaDownloadManager.shareRecord(context, record).onFailure {
                                onNotify("Dosya paylaşılamadı.", true)
                            }
                        },
                        onCopyUrl = {
                            clipboard.setText(AnnotatedString(record.sourceUrl))
                            onNotify("Kaynak bağlantı panoya kopyalandı.", false)
                        },
                        onDelete = { onDeleteRecord(record) }
                    )
                }
            }
        }
    }
}

@Composable
private fun MiniVaultStat(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(15.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = modifier.border(0.9.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(15.dp))
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun MediaVaultRow(
    record: DownloadedMediaRecord,
    onOpen: () -> Unit,
    onShare: () -> Unit,
    onCopyUrl: () -> Unit,
    onDelete: () -> Unit
) {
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
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(58.dp)
                    .clip(RoundedCornerShape(13.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainer),
                contentAlignment = Alignment.Center
            ) {
                val thumbModel = when {
                    record.mediaType == DetectedMediaType.IMAGE -> record.contentUri
                    record.posterUrl.isNotBlank() -> record.posterUrl
                    else -> null
                }
                if (thumbModel != null) {
                    AsyncImage(
                        model = thumbModel,
                        contentDescription = record.fileName,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                if (record.mediaType == DetectedMediaType.VIDEO) {
                    Box(
                        modifier = Modifier
                            .size(26.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.58f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.PlayArrow,
                            contentDescription = "Video",
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = record.author.takeIf { it.isNotBlank() && it != "direct" }?.let { "@$it · ${record.fileName}" } ?: record.fileName,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = buildString {
                        append(if (record.mediaType == DetectedMediaType.VIDEO) "VİDEO" else "FOTO")
                        if (record.resolution.isNotBlank()) append(" · ${record.resolution}")
                        append(" · ${MediaDownloadManager.formatBytes(record.sizeBytes)}")
                        append(" · ${formatEpochMillis(record.downloadedAtMillis)}")
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Row {
                IconButton(onClick = onOpen) {
                    Icon(Icons.Outlined.OpenInNew, contentDescription = "Aç", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
                }
                IconButton(onClick = onCopyUrl) {
                    Icon(Icons.Outlined.ContentCopy, contentDescription = "Bağlantıyı kopyala", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
                }
                IconButton(onClick = onShare) {
                    Icon(Icons.Outlined.Share, contentDescription = "Paylaş", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Outlined.DeleteOutline, contentDescription = "Sil", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CapturedMediaSheet(
    items: List<DetectedMediaItem>,
    isDownloading: Boolean,
    downloadProgress: Int,
    statusText: String,
    onToggleSelect: (String) -> Unit,
    onSelectAll: (Boolean) -> Unit,
    onDownloadSelected: () -> Unit,
    onRetryFailed: () -> Unit = {},
    onOpenVault: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    var sheetFilter by remember { mutableStateOf("Tümü") }
    val visibleItems = remember(items, sheetFilter) {
        when (sheetFilter) {
            "Video" -> items.filter { it.type == DetectedMediaType.VIDEO }
            "Fotoğraf" -> items.filter { it.type == DetectedMediaType.IMAGE }
            else -> items
        }
    }
    val selectedCount = items.count { it.isSelected }
    val failedCount = items.count { it.lastError.isNotBlank() }
    val allSelected = items.isNotEmpty() && selectedCount == items.size
    BackHandler(onBack = onClose)

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = "Yakalanan Medya (${items.size})",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier.testTag("captured_media_close")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kapat")
                    }
                },
                actions = {
                    if (items.isNotEmpty()) {
                        TextButton(
                            onClick = { onSelectAll(!allSelected) },
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Text(if (allSelected) "Hiçbiri" else "Tümü")
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        bottomBar = {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (isDownloading) {
                        LinearProgressIndicator(
                            progress = { (downloadProgress / 100f).coerceIn(0.05f, 1f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(CircleShape)
                        )
                    }
                    if (statusText.isNotBlank()) {
                        Text(
                            text = statusText,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                            color = if (failedCount > 0) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                        )
                    }
                    if (failedCount > 0 && !isDownloading) {
                        OutlinedButton(
                            onClick = onRetryFailed,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                        ) {
                            Icon(Icons.Outlined.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Hatalıları Tekrar Dene ($failedCount)")
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = onOpenVault,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.heightIn(min = 50.dp)
                        ) {
                            Text("Arşiv")
                        }
                        Button(
                            onClick = onDownloadSelected,
                            enabled = selectedCount > 0 && !isDownloading,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 50.dp)
                                .testTag("download_selected_media_button")
                        ) {
                            Icon(Icons.Filled.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isDownloading) "İndiriliyor… $downloadProgress%" else "Seçilenleri İndir ($selectedCount)",
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        if (items.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Outlined.Info,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(44.dp)
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "İndirilebilir medya bulunamadı",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = statusText.ifBlank {
                        "Instagram'da giriş yapın, bir gönderi, Reels veya hikaye açın ve ardından sağ üstteki İndir simgesine dokunun."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        "Tümü" to items.size,
                        "Video" to items.count { it.type == DetectedMediaType.VIDEO },
                        "Fotoğraf" to items.count { it.type == DetectedMediaType.IMAGE }
                    ).forEach { (label, count) ->
                        FilterChip(
                            selected = sheetFilter == label,
                            onClick = { sheetFilter = label },
                            label = { Text("$label ($count)") },
                            modifier = Modifier.heightIn(min = 48.dp)
                        )
                    }
                }

                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(visibleItems, key = { it.id }) { item ->
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(0.82f)
                                .clip(RoundedCornerShape(18.dp))
                                .background(MaterialTheme.colorScheme.surfaceContainer)
                                .border(
                                    width = when {
                                        item.lastError.isNotBlank() -> 2.5.dp
                                        item.isSelected -> 2.5.dp
                                        else -> 1.dp
                                    },
                                    color = when {
                                        item.lastError.isNotBlank() -> MaterialTheme.colorScheme.error
                                        item.isSelected -> MaterialTheme.colorScheme.primary
                                        else -> MaterialTheme.colorScheme.outlineVariant
                                    },
                                    shape = RoundedCornerShape(18.dp)
                                )
                                .clickable { onToggleSelect(item.id) }
                        ) {
                            val previewUrl = if (item.type == DetectedMediaType.IMAGE) item.url else item.posterUrl
                            if (previewUrl.isNotBlank()) {
                                AsyncImage(
                                    model = previewUrl,
                                    contentDescription = item.caption.ifBlank { "Medya önizleme" },
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(
                                            Brush.linearGradient(
                                                listOf(
                                                    MaterialTheme.colorScheme.secondaryContainer,
                                                    MaterialTheme.colorScheme.primaryContainer
                                                )
                                            )
                                        )
                                )
                            }

                            if (item.type == DetectedMediaType.VIDEO) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.Center)
                                        .size(46.dp)
                                        .clip(CircleShape)
                                        .background(Color.Black.copy(alpha = 0.55f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.PlayArrow,
                                        contentDescription = "Video",
                                        tint = Color.White,
                                        modifier = Modifier.size(30.dp)
                                    )
                                }
                            }

                            // Type + Source badge top-left
                            Surface(
                                shape = CircleShape,
                                color = Color.Black.copy(alpha = 0.72f),
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .padding(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = if (item.type == DetectedMediaType.VIDEO) Icons.Filled.Videocam else Icons.Filled.Image,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Text(
                                        text = buildString {
                                            append(if (item.type == DetectedMediaType.VIDEO) "VİDEO" else "FOTO")
                                            if (item.sourceLabel.isNotBlank()) append(" · ${item.sourceLabel}")
                                        },
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = Color.White,
                                        maxLines = 1
                                    )
                                }
                            }

                            // Check icon top-right
                            Icon(
                                imageVector = if (item.isSelected) Icons.Filled.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                                contentDescription = "Seç",
                                tint = if (item.isSelected) MaterialTheme.colorScheme.primary else Color.White,
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(8.dp)
                                    .size(26.dp)
                            )

                            // Bottom info or error scrim
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .fillMaxWidth()
                                    .background(
                                        if (item.lastError.isNotBlank()) Color(0xCC9B1C1C) else Color.Black.copy(alpha = 0.62f)
                                    )
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = if (item.lastError.isNotBlank()) {
                                        item.lastError
                                    } else {
                                        buildString {
                                            if (item.author.isNotBlank()) append("@${item.author}")
                                            if (item.width > 0 && item.height > 0) {
                                                if (isNotEmpty()) append(" · ")
                                                append("${item.width}×${item.height}")
                                            }
                                            if (isEmpty()) append("İndirmeye hazır")
                                        }
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
