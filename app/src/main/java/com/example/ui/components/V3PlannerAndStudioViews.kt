package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.rememberAsyncImagePainter
import com.example.data.model.ContentCalendarItem
import com.example.data.model.ContentPostType
import com.example.data.model.GridPlannerSlot
import com.example.data.model.ReminderSettings
import com.example.data.model.SavedHashtagFolder
import com.example.ui.i18n.AppStrings
import com.example.ui.i18n.LocalAppLanguage
import java.io.File
import java.util.Locale

@Composable
fun BioPreviewTool(
    defaultHandle: String,
    defaultName: String,
    onNotify: (String, Boolean) -> Unit
) {
    val lang = LocalAppLanguage.current
    val context = LocalContext.current
    var name by remember { mutableStateOf(defaultName) }
    var handle by remember { mutableStateOf(defaultHandle) }
    var bio by remember {
        mutableStateOf("İçerik Üretici | Dijital Strateji\nHer gün yeni ipuçları burada\nİş birliği için DM")
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Live Instagram Profile Mockup Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(22.dp)),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("@$handle", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    UserMonogramAvatar(username = handle, accentColor = MaterialTheme.colorScheme.primary)
                    Row(modifier = Modifier.weight(1f), horizontalArrangement = Arrangement.SpaceEvenly) {
                        MockStat("124", AppStrings.pick(lang, "Gönderi", "Posts"))
                        MockStat("12.4K", AppStrings.pick(lang, "Takipçi", "Followers"))
                        MockStat("348", AppStrings.pick(lang, "Takip", "Following"))
                    }
                }
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(name, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                    Text(bio, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.weight(1f).height(34.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(AppStrings.pick(lang, "Takip Et", "Follow"), style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.onPrimary)
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        modifier = Modifier.weight(1f).height(34.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(AppStrings.pick(lang, "Mesaj", "Message"), style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
                        }
                    }
                }
            }
        }

        OutlinedTextField(value = name, onValueChange = { if (it.length <= 35) name = it }, label = { Text(AppStrings.pick(lang, "Görünen İsim", "Display Name")) }, singleLine = true, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = handle, onValueChange = { handle = it.removePrefix("@").take(30) }, label = { Text(AppStrings.pick(lang, "Kullanıcı Adı", "Handle")) }, singleLine = true, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(
            value = bio,
            onValueChange = { if (it.length <= 150) bio = it },
            label = { Text("Bio (${bio.length}/150)") },
            minLines = 3,
            maxLines = 6,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedButton(
            onClick = {
                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                cm?.setPrimaryClip(ClipData.newPlainText("Instagram Bio", bio))
                onNotify(AppStrings.pick(lang, "Biyografi panoya kopyalandı.", "Bio copied to clipboard."), false)
            },
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
        ) {
            Icon(Icons.Outlined.ContentCopy, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(AppStrings.pick(lang, "Biyografiyi Kopyala", "Copy Bio"))
        }
    }
}

@Composable
private fun MockStat(value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun NineGridPlannerTool(
    slots: List<GridPlannerSlot>,
    onImportPhotos: (List<android.net.Uri>) -> Unit,
    onSwapSlots: (Int, Int) -> Unit,
    onClearSlot: (Int) -> Unit
) {
    val lang = LocalAppLanguage.current
    var selectedForSwap by remember { mutableStateOf<Int?>(null) }

    val picker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(9)
    ) { uris ->
        if (uris.isNotEmpty()) onImportPhotos(uris)
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = AppStrings.pick(
                lang,
                "Sıfır izinli Fotoğraf Seçici ile 9'lu profil vitrinini düzenleyin. Sırasını değiştirmek için iki kareye sırayla dokunun.",
                "Plan your 3×3 Instagram grid using the zero-permission Photo Picker. Tap two tiles in order to swap them."
            ),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Button(
            onClick = {
                picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            },
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp)
        ) {
            Icon(Icons.Filled.AddPhotoAlternate, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text(AppStrings.pick(lang, "Galeriden Görsel Seç (Max 9)", "Pick Photos (Max 9)"))
        }

        // 3x3 Grid Matrix
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            for (row in 0 until 3) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    for (col in 0 until 3) {
                        val idx = row * 3 + col
                        val slot = slots.getOrNull(idx) ?: GridPlannerSlot(idx)
                        val isSelected = selectedForSwap == idx
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.surfaceContainer)
                                .border(
                                    width = if (isSelected) 2.5.dp else 1.dp,
                                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .clickable {
                                    val prev = selectedForSwap
                                    if (prev == null) {
                                        selectedForSwap = idx
                                    } else if (prev == idx) {
                                        selectedForSwap = null
                                    } else {
                                        onSwapSlots(prev, idx)
                                        selectedForSwap = null
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            if (slot.localPath != null && File(slot.localPath).exists()) {
                                Image(
                                    painter = rememberAsyncImagePainter(File(slot.localPath)),
                                    contentDescription = "Grid slot ${idx + 1}",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(4.dp)
                                        .size(26.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.85f))
                                        .clickable { onClearSlot(idx) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Outlined.Close, contentDescription = "Kaldır", modifier = Modifier.size(15.dp))
                                }
                            } else {
                                Text("${idx + 1}", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }
        if (selectedForSwap != null) {
            Text(
                AppStrings.pick(lang, "Şimdi yer değiştirmek istediğiniz diğer kareye dokunun (${selectedForSwap!! + 1} seçili).", "Now tap another tile to swap with tile ${selectedForSwap!! + 1}."),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HashtagFoldersTool(
    folders: List<SavedHashtagFolder>,
    onAddFolder: (String, List<String>) -> Unit,
    onRotateFolder: (String) -> Unit,
    onDeleteFolder: (String) -> Unit,
    onNotify: (String, Boolean) -> Unit
) {
    val lang = LocalAppLanguage.current
    val context = LocalContext.current
    var showAdd by remember { mutableStateOf(false) }
    var nameInput by remember { mutableStateOf("") }
    var tagsInput by remember { mutableStateOf("") }

    if (showAdd) {
        AlertDialog(
            onDismissRequest = { showAdd = false },
            title = { Text(AppStrings.pick(lang, "Yeni Hashtag Klasörü", "New Hashtag Folder")) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(value = nameInput, onValueChange = { nameInput = it }, label = { Text(AppStrings.pick(lang, "Klasör Adı", "Folder Name")) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = tagsInput, onValueChange = { tagsInput = it }, label = { Text(AppStrings.pick(lang, "Etiketler (boşluk/virgülle)", "Tags (space/comma separated)")) }, minLines = 3, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val tags = tagsInput.split(" ", ",", "\n", ";")
                        .map { it.trim() }
                        .filter { it.isNotEmpty() }
                        .map { if (it.startsWith("#")) it else "#$it" }
                        .distinct()
                    if (nameInput.isNotBlank() && tags.isNotEmpty()) {
                        onAddFolder(nameInput.trim(), tags)
                        nameInput = ""
                        tagsInput = ""
                        showAdd = false
                    }
                }) { Text(AppStrings.pick(lang, "Kaydet", "Save")) }
            },
            dismissButton = { TextButton(onClick = { showAdd = false }) { Text(AppStrings.pick(lang, "İptal", "Cancel")) } }
        )
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Button(
            onClick = { showAdd = true },
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
        ) {
            Icon(Icons.Filled.Add, contentDescription = null)
            Spacer(modifier = Modifier.width(6.dp))
            Text(AppStrings.pick(lang, "Klasör Oluştur", "Create Folder"))
        }

        folders.forEach { folder ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(18.dp)),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("${folder.name} (${folder.tags.size})", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                        Row {
                            IconButton(onClick = { onRotateFolder(folder.id) }) {
                                Icon(Icons.Filled.Shuffle, contentDescription = "Sırayı karıştır", tint = MaterialTheme.colorScheme.secondary)
                            }
                            IconButton(onClick = {
                                val text = folder.tags.joinToString(" ")
                                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                cm?.setPrimaryClip(ClipData.newPlainText(folder.name, text))
                                onNotify("\"${folder.name}\" panoya kopyalandı.", false)
                            }) {
                                Icon(Icons.Outlined.ContentCopy, contentDescription = "Kopyala", tint = MaterialTheme.colorScheme.primary)
                            }
                            IconButton(onClick = { onDeleteFolder(folder.id) }) {
                                Icon(Icons.Outlined.DeleteOutline, contentDescription = "Sil", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        folder.tags.forEach { tag ->
                            Surface(shape = CircleShape, color = MaterialTheme.colorScheme.surfaceContainer) {
                                Text(tag, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ContentCalendarSection(
    items: List<ContentCalendarItem>,
    reminder: ReminderSettings,
    notes: List<com.example.data.model.QuickContentNote> = emptyList(),
    onAddNote: (String, String, String) -> Unit = { _, _, _ -> },
    onToggleNotePin: (String) -> Unit = {},
    onDeleteNote: (String) -> Unit = {},
    onAddItem: (String, ContentPostType, Int, Int, String) -> Unit,
    onToggleDone: (String) -> Unit,
    onDeleteItem: (String) -> Unit,
    onUpdateReminder: (ReminderSettings) -> Unit
) {
    val lang = LocalAppLanguage.current
    val dayNames = AppStrings.dayShortLabels(lang)
    var showAdd by remember { mutableStateOf(false) }
    var titleInput by remember { mutableStateOf("") }
    var noteInput by remember { mutableStateOf("") }
    var selectedType by remember { mutableStateOf(ContentPostType.REELS) }
    var selectedDay by remember { mutableIntStateOf(0) }
    var selectedHour by remember { mutableIntStateOf(19) }

    if (showAdd) {
        AlertDialog(
            onDismissRequest = { showAdd = false },
            title = { Text(AppStrings.pick(lang, "İçerik Planla", "Schedule Content")) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = titleInput, onValueChange = { titleInput = it }, label = { Text(AppStrings.pick(lang, "Başlık", "Title")) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = noteInput, onValueChange = { noteInput = it }, label = { Text(AppStrings.pick(lang, "Not / Hook", "Note / Hook")) }, maxLines = 2, modifier = Modifier.fillMaxWidth())
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        ContentPostType.entries.forEach { t ->
                            FilterChip(
                                selected = selectedType == t,
                                onClick = { selectedType = t },
                                label = { Text(AppStrings.pick(lang, t.labelTr, t.labelEn)) },
                                modifier = Modifier.heightIn(min = 48.dp)
                            )
                        }
                    }
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        dayNames.forEachIndexed { idx, d ->
                            FilterChip(
                                selected = selectedDay == idx,
                                onClick = { selectedDay = idx },
                                label = { Text(d) },
                                modifier = Modifier.heightIn(min = 48.dp)
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (titleInput.isNotBlank()) {
                        onAddItem(titleInput.trim(), selectedType, selectedDay, selectedHour, noteInput.trim())
                        titleInput = ""
                        noteInput = ""
                        showAdd = false
                    }
                }) { Text(AppStrings.pick(lang, "Ekle", "Add")) }
            },
            dismissButton = { TextButton(onClick = { showAdd = false }) { Text(AppStrings.pick(lang, "İptal", "Cancel")) } }
        )
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Daily Posting Reminder Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.4f), RoundedCornerShape(20.dp)),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
                        Icon(Icons.Outlined.NotificationsActive, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                        Column {
                            Text(AppStrings.pick(lang, "Günlük Paylaşım Hatırlatıcısı", "Daily Posting Reminder"), style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                            Text(
                                String.format(Locale.US, "%02d:%02d", reminder.hour, reminder.minute),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Switch(
                        checked = reminder.isEnabled,
                        onCheckedChange = { onUpdateReminder(reminder.copy(isEnabled = it)) }
                    )
                }
                if (reminder.isEnabled) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(12, 18, 19, 21).forEach { hr ->
                            FilterChip(
                                selected = reminder.hour == hr,
                                onClick = { onUpdateReminder(reminder.copy(hour = hr, minute = 0)) },
                                label = { Text("${hr}:00") },
                                modifier = Modifier.heightIn(min = 48.dp)
                            )
                        }
                    }
                }
            }
        }

        Button(
            onClick = { showAdd = true },
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp)
        ) {
            Icon(Icons.Filled.Add, contentDescription = null)
            Spacer(modifier = Modifier.width(6.dp))
            Text(AppStrings.pick(lang, "Yeni İçerik Planla", "Add Content Plan"))
        }

        items.forEach { item ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp)),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IconButton(onClick = { onToggleDone(item.id) }) {
                        Icon(
                            imageVector = if (item.isDone) Icons.Filled.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                            contentDescription = "Durum",
                            tint = if (item.isDone) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = item.title,
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.Bold,
                                textDecoration = if (item.isDone) TextDecoration.LineThrough else TextDecoration.None
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${dayNames.getOrElse(item.dayOfWeek) { "" }} ${String.format(Locale.US, "%02d:00", item.hour)} · ${AppStrings.pick(lang, item.postType.labelTr, item.postType.labelEn)}" +
                                (if (item.captionNote.isNotBlank()) " · ${item.captionNote}" else ""),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(onClick = { onDeleteItem(item.id) }) {
                        Icon(Icons.Outlined.DeleteOutline, contentDescription = "Sil", tint = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }

        QuickContentNotesCard(
            notes = notes,
            onAddNote = onAddNote,
            onTogglePin = onToggleNotePin,
            onDeleteNote = onDeleteNote
        )
    }
}
