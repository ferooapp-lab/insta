package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.GrowthCampaign
import com.example.data.model.GrowthCampaignType
import com.example.data.model.GrowthStaticData
import com.example.data.model.ProFeatureKey
import kotlin.math.ceil

@Composable
fun FollowerGrowthSuiteSection(
    campaigns: List<GrowthCampaign>,
    completedMissionIds: Set<String>,
    currentFollowersHint: Int,
    isProActive: Boolean,
    onAddCampaign: (String, GrowthCampaignType, Int, String) -> Unit,
    onToggleCampaignActive: (String) -> Unit,
    onDeleteCampaign: (String) -> Unit,
    onLaunchCampaignAutomation: (GrowthCampaign) -> Unit,
    onToggleMission: (String) -> Unit,
    onOpenPaywall: (ProFeatureKey) -> Unit,
    onNotify: (String, Boolean) -> Unit
) {
    val context = LocalContext.current
    var showAddDialog by remember { mutableStateOf(false) }

    val missions = GrowthStaticData.defaultMissions
    val completedCount = missions.count { completedMissionIds.contains(it.id) }
    val earnedXp = missions.filter { completedMissionIds.contains(it.id) }.sumOf { it.xp }
    val totalXp = missions.sumOf { it.xp }.coerceAtLeast(1)

    if (showAddDialog) {
        var target by remember { mutableStateOf("") }
        var note by remember { mutableStateOf("") }
        var selectedType by remember { mutableStateOf(GrowthCampaignType.TARGET_ACCOUNT) }
        var goal by remember { mutableIntStateOf(15) }
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Yeni Büyüme Kampanyası") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        GrowthCampaignType.entries.forEach { t ->
                            FilterChip(
                                selected = selectedType == t,
                                onClick = { selectedType = t },
                                label = { Text(t.label, maxLines = 1) },
                                modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                            )
                        }
                    }
                    OutlinedTextField(
                        value = target,
                        onValueChange = { target = it.trim().removePrefix("@").removePrefix("#") },
                        label = {
                            Text(
                                if (selectedType == GrowthCampaignType.TARGET_ACCOUNT) "Hedef kullanıcı adı"
                                else "Niş hashtag"
                            )
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = note,
                        onValueChange = { note = it.take(60) },
                        label = { Text("Kısa not (opsiyonel)") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Column {
                        Text(
                            text = "Günlük Güvenli Hedef: $goal işlem",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Slider(
                            value = goal.toFloat(),
                            onValueChange = { goal = it.toInt() },
                            valueRange = 5f..if (isProActive) 45f else 20f,
                            steps = if (isProActive) 7 else 2
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    enabled = target.isNotBlank(),
                    onClick = {
                        onAddCampaign(target, selectedType, goal, note)
                        showAddDialog = false
                    }
                ) { Text("Ekle") }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) { Text("İptal") }
            }
        )
    }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // 1. Ultra-Luxury Growth Hero Banner (Coil AsyncImage)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(176.dp)
                .clip(RoundedCornerShape(24.dp))
                .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f), RoundedCornerShape(24.dp))
        ) {
            val previewPainter = if (LocalInspectionMode.current) {
                painterResource(R.drawable.img_luxury_growth_banner_1798793069020)
            } else null

            AsyncImage(
                model = R.drawable.img_luxury_growth_banner_1798793069020,
                contentDescription = "Takipçi kazanma lüks banner",
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxWidth().height(176.dp)
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(176.dp)
                    .background(
                        Brush.horizontalGradient(
                            listOf(Color(0xEE07080B), Color(0xAA07080B), Color(0x4407080B))
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.CenterStart)
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.25f),
                    modifier = Modifier.border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.6f), CircleShape)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(Icons.Filled.TrendingUp, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(13.dp))
                        Text(
                            text = "ORGANİK TAKİPÇİ KAZANMA",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                    }
                }
                Text(
                    text = "Takipçi Büyüme Stüdyosu",
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                    color = Color.White
                )
                Text(
                    text = "$completedCount/${missions.size} günlük görev · $earnedXp/$totalXp XP · ${campaigns.count { it.isActive }} aktif kampanya",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFFDDE2EC)
                )
                LinearProgressIndicator(
                    progress = { earnedXp.toFloat() / totalXp.toFloat() },
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = Color.White.copy(alpha = 0.2f),
                    modifier = Modifier.fillMaxWidth(0.7f).height(6.dp).clip(CircleShape)
                )
            }
        }

        // 2. Target Niche & Competitor Campaigns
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
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Hedef Büyüme Kampanyaları",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = if (isProActive) "Sınırsız kampanya · Tek tık otomasyon başlat" else "Ücretsiz: Maks. 2 kampanya (Pro ile sınırsız)",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    FilledTonalButton(
                        onClick = {
                            if (!isProActive && campaigns.size >= 2) {
                                onOpenPaywall(ProFeatureKey.GROWTH_SUITE)
                            } else {
                                showAddDialog = true
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.heightIn(min = 48.dp).testTag("growth_add_campaign_btn")
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Ekle")
                    }
                }

                campaigns.forEach { camp ->
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.65f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    val prefix = if (camp.type == GrowthCampaignType.TARGET_ACCOUNT) "@" else "#"
                                    Text(
                                        text = "$prefix${camp.target}",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = "${camp.type.label} · Hedef ${camp.dailyGoal}/gün" +
                                            if (camp.note.isNotBlank()) " · ${camp.note}" else "",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Switch(
                                    checked = camp.isActive,
                                    onCheckedChange = { onToggleCampaignActive(camp.id) }
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = { onLaunchCampaignAutomation(camp) },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                                ) {
                                    Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        if (camp.type == GrowthCampaignType.TARGET_ACCOUNT) "Takip Başlat"
                                        else "Keşfet Beğeni"
                                    )
                                }
                                IconButton(onClick = { onDeleteCampaign(camp.id) }) {
                                    Icon(Icons.Outlined.DeleteOutline, contentDescription = "Kampanyayı sil", tint = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    }
                }
            }
        }

        // 3. Daily Growth Mission Checklist
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(22.dp)),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Günlük Büyüme Görevleri", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                    Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primaryContainer) {
                        Text(
                            text = "$earnedXp XP",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
                missions.forEach { mission ->
                    val done = completedMissionIds.contains(mission.id)
                    Surface(
                        onClick = { onToggleMission(mission.id) },
                        shape = RoundedCornerShape(14.dp),
                        color = if (done) MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.45f)
                        else MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.5f),
                        modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = if (done) Icons.Filled.CheckCircle else Icons.Outlined.CheckCircle,
                                contentDescription = null,
                                tint = if (done) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = mission.title,
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = mission.subtitle,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                text = "+${mission.xp}",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (done) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }

        // 4. Follower Conversion Funnel & Milestone Calculator
        GrowthFunnelCalculatorCard(initialFollowers = currentFollowersHint.coerceAtLeast(250))

        // 5. Collab / S4S / VIP Sponsorship DM Outreach Templates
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
                Text("İş Birliği & Büyüme DM Şablonları", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                GrowthStaticData.collabTemplates.forEach { tpl ->
                    val locked = tpl.isPro && !isProActive
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.55f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(tpl.title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    if (tpl.isPro) ProTinyBadge(isUnlocked = isProActive)
                                }
                                Text(tpl.category, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                            }
                            Text(
                                text = if (locked) "Pro ile VIP marka sponsorluğu, karşılama ve çekiliş ortaklığı metinlerini açın." else tpl.message,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            OutlinedButton(
                                onClick = {
                                    if (locked) {
                                        onOpenPaywall(ProFeatureKey.GROWTH_SUITE)
                                    } else {
                                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                        cm?.setPrimaryClip(ClipData.newPlainText(tpl.title, tpl.message))
                                        onNotify("DM şablonu panoya kopyalandı.", false)
                                    }
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                            ) {
                                Icon(
                                    imageVector = if (locked) Icons.Filled.Lock else Icons.Outlined.ContentCopy,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(if (locked) "Pro ile Kilidi Aç" else "Şablonu Kopyala")
                            }
                        }
                    }
                }
            }
        }

        // 6. Organic Growth Safety Guardrails
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.35f), RoundedCornerShape(22.dp)),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.16f))
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Outlined.Shield, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary)
                    Text("Güvenli Büyüme Altın Kuralları", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                }
                GrowthStaticData.safetyRules.forEach { rule ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Top) {
                        Icon(Icons.Filled.WorkspacePremium, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary, modifier = Modifier.padding(top = 2.dp).size(14.dp))
                        Text(rule, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                    }
                }
            }
        }
    }
}

@Composable
private fun GrowthFunnelCalculatorCard(initialFollowers: Int) {
    var followers by remember { mutableFloatStateOf(initialFollowers.coerceIn(100, 100000).toFloat()) }
    var weeklyVisits by remember { mutableFloatStateOf(1200f) }
    var conversionPct by remember { mutableFloatStateOf(6f) }

    val weeklyNew = (weeklyVisits * (conversionPct / 100f)).toInt()
    val monthlyNew = (weeklyNew * 4.3f).toInt()
    val nextMilestone = listOf(1000, 5000, 10000, 25000, 50000, 100000, 250000).firstOrNull { it > followers.toInt() } ?: 500000
    val remaining = (nextMilestone - followers.toInt()).coerceAtLeast(0)
    val daysToGoal = if (weeklyNew > 0) ceil((remaining.toDouble() / weeklyNew.toDouble()) * 7.0).toInt() else 999

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(22.dp)),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("Takipçi Dönüşüm Hunisi & Hedef", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
            Text("Mevcut Takipçi: ${followers.toInt()}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Slider(value = followers, onValueChange = { followers = it }, valueRange = 100f..100000f)

            Text("Haftalık Profil Ziyareti: ${weeklyVisits.toInt()}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Slider(value = weeklyVisits, onValueChange = { weeklyVisits = it }, valueRange = 100f..25000f)

            Text("Takipçi Dönüşüm Oranı: %${conversionPct.toInt()}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Slider(value = conversionPct, onValueChange = { conversionPct = it }, valueRange = 1f..25f)

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FunnelMiniStat("Haftalık", "+$weeklyNew", Modifier.weight(1f))
                FunnelMiniStat("30 Gün", "+$monthlyNew", Modifier.weight(1f))
                FunnelMiniStat("${nextMilestone / 1000}K Hedef", "$daysToGoal gün", Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun FunnelMiniStat(label: String, value: String, modifier: Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f))
            .padding(vertical = 10.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(value, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.primary)
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
    }
}
