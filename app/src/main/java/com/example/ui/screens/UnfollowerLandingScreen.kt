package com.example.ui.screens

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.PersonRemove
import androidx.compose.material.icons.filled.PlaylistPlay
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material.icons.outlined.BrightnessAuto
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.CompareArrows
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.filled.Login
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.content.FeatureCatalogData
import com.example.data.content.PlanComparisonData
import com.example.data.model.AppLanguage
import com.example.data.model.FilterTab
import com.example.data.model.GrowthStaticData
import com.example.data.model.ThemeMode
import com.example.ui.i18n.AppStrings
import com.example.ui.i18n.LocalAppLanguage

@Composable
fun UnfollowerLandingScreen(
    activeScriptBadge: String,
    activeProfileName: String = "Ana Hesap",
    themeMode: ThemeMode,
    dailyLikes: Int,
    dailyFollows: Int,
    latestUnfollowersCount: Int,
    latestFansCount: Int = 0,
    latestMutualsCount: Int = 0,
    whitelistCount: Int = 0,
    dailyUnfollowCount: Int = 0,
    dailyUnfollowLimit: Int = 20,
    followBackPercent: Int = 0,
    activeCampaignsCount: Int = 0,
    completedMissionsCount: Int = 0,
    hasActiveSession: Boolean,
    isAutomationRunning: Boolean,
    isProActive: Boolean,
    onStartUnfollowing: () -> Unit,
    onOpenScanResults: () -> Unit,
    onOpenResultsFilter: (FilterTab) -> Unit = {},
    onOpenUnfollowQueue: () -> Unit = {},
    onOpenGrowthSuite: () -> Unit = {},
    onOpenReelsAuto: () -> Unit = {},
    onOpenDiff: () -> Unit = {},
    onOpenMediaVault: () -> Unit = {},
    onOpenAutomation: () -> Unit,
    onOpenAdminPanel: () -> Unit,
    onOpenProHub: () -> Unit,
    onOpenPaywall: () -> Unit,
    onToggleTheme: () -> Unit,
    onToggleLanguage: () -> Unit = {},
    onOpenInstagramLogin: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val lang = LocalAppLanguage.current
    val freeCount = remember { FeatureCatalogData.entries.count { !it.isPro } }
    val proCount = remember { FeatureCatalogData.entries.count { it.isPro } }
    var activeModeTab by remember { mutableIntStateOf(0) } // 0 = Takipçi Çıkarma, 1 = Takipçi Kazanma

    val ctaGradient = Brush.linearGradient(
        listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.secondary)
    )
    val luxuryBorderBrush = Brush.horizontalGradient(
        listOf(
            MaterialTheme.colorScheme.primary.copy(alpha = 0.65f),
            MaterialTheme.colorScheme.secondary.copy(alpha = 0.45f),
            MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)
        )
    )

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. Ultra-Luxury Glass-Bordered Top Command Panel
        item(key = "landing_header") {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 2.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, luxuryBorderBrush, RoundedCornerShape(24.dp))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.16f),
                                    Color.Transparent,
                                    MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.12f)
                                )
                            )
                        )
                        .padding(start = 12.dp, end = 6.dp, top = 10.dp, bottom = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(ctaGradient)
                                .border(1.dp, Color.White.copy(alpha = 0.28f), RoundedCornerShape(14.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Diamond,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(21.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "TakipAnaliz",
                                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                                    color = MaterialTheme.colorScheme.onBackground,
                                    maxLines = 1
                                )
                                Surface(
                                    shape = CircleShape,
                                    color = if (isProActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHigh
                                ) {
                                    Text(
                                        text = if (isProActive) "VIP PRO" else "FREE",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = if (isProActive) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(7.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (hasActiveSession) MaterialTheme.colorScheme.tertiary
                                            else MaterialTheme.colorScheme.secondary
                                        )
                                )
                                Text(
                                    text = "$activeProfileName · $activeScriptBadge",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            onClick = onToggleLanguage,
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .padding(vertical = 8.dp)
                                .testTag("landing_language_toggle")
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 9.dp)) {
                                Text(
                                    text = if (lang == AppLanguage.EN) "EN" else "TR",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                        IconButton(
                            onClick = onOpenPaywall,
                            modifier = Modifier.testTag("landing_pro_crown_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.WorkspacePremium,
                                contentDescription = "Ücretsiz ve Pro Planları",
                                tint = if (isProActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary
                            )
                        }
                        IconButton(
                            onClick = onToggleTheme,
                            modifier = Modifier.testTag("landing_theme_toggle")
                        ) {
                            Icon(
                                imageVector = when (themeMode) {
                                    ThemeMode.DARK -> Icons.Outlined.DarkMode
                                    ThemeMode.LIGHT -> Icons.Outlined.LightMode
                                    ThemeMode.SYSTEM -> Icons.Outlined.BrightnessAuto
                                },
                                contentDescription = "Tema değiştir (${themeMode.label})",
                                tint = MaterialTheme.colorScheme.onBackground
                            )
                        }
                    }
                }
            }
        }

        // 1b. Integrated Instagram Login / Session Strip
        item(key = "instagram_login_strip") {
            Surface(
                onClick = onOpenInstagramLogin,
                shape = RoundedCornerShape(18.dp),
                color = if (hasActiveSession) {
                    MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.42f)
                } else {
                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.48f)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
                    .border(
                        width = 0.9.dp,
                        color = if (hasActiveSession) {
                            MaterialTheme.colorScheme.tertiary.copy(alpha = 0.4f)
                        } else {
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
                        },
                        shape = RoundedCornerShape(18.dp)
                    )
                    .testTag("landing_instagram_login_banner")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (hasActiveSession) MaterialTheme.colorScheme.tertiary
                                    else MaterialTheme.colorScheme.primary
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (hasActiveSession) Icons.Filled.VerifiedUser else Icons.Filled.Login,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (hasActiveSession) "Instagram Oturumu Bağlı" else "Instagram ile Giriş Yap",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (hasActiveSession) {
                                    "Hesap değiştirmek için dokunun"
                                } else {
                                    "Kullanıcı adı & şifre ile otomatik bağlan"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Text(
                        text = if (hasActiveSession) "Değiştir" else "Giriş →",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = if (hasActiveSession) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        // 2. Dual-Suite Luxury Mode Switcher: Takipçi Çıkarma vs Takipçi Kazanma
        item(key = "dual_mode_switcher") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainer)
                    .border(0.8.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(18.dp))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Surface(
                    onClick = { activeModeTab = 0 },
                    shape = RoundedCornerShape(14.dp),
                    color = if (activeModeTab == 0) MaterialTheme.colorScheme.surface else Color.Transparent,
                    tonalElevation = if (activeModeTab == 0) 2.dp else 0.dp,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("landing_mode_unfollow")
                ) {
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.PersonRemove,
                            contentDescription = null,
                            tint = if (activeModeTab == 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(17.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = AppStrings.pick(lang, "Takipçi Çıkarma", "Unfollowers"),
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = if (activeModeTab == 0) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Surface(
                    onClick = { activeModeTab = 1 },
                    shape = RoundedCornerShape(14.dp),
                    color = if (activeModeTab == 1) MaterialTheme.colorScheme.surface else Color.Transparent,
                    tonalElevation = if (activeModeTab == 1) 2.dp else 0.dp,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("landing_mode_growth")
                ) {
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.TrendingUp,
                            contentDescription = null,
                            tint = if (activeModeTab == 1) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(17.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = AppStrings.pick(lang, "Takipçi Kazanma", "Growth Suite"),
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = if (activeModeTab == 1) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        if (activeModeTab == 0) {
            // 3A. Unfollower Hero Card
            item(key = "landing_hero") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .border(1.dp, luxuryBorderBrush, RoundedCornerShape(24.dp))
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_hero_analytics_1798288286630),
                        contentDescription = "Takipçi analizi arka plan görseli",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(176.dp)
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(176.dp)
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color(0x550E1118), Color(0xCC0E1118), Color(0xF80E1118))
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .align(Alignment.BottomStart)
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primary.copy(alpha = 0.28f)) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(Icons.Outlined.VerifiedUser, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(12.dp))
                                    Text("Şifre Saklanmaz", style = MaterialTheme.typography.labelSmall, color = Color.White)
                                }
                            }
                            if (followBackPercent > 0) {
                                Surface(shape = CircleShape, color = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.3f)) {
                                    Text(
                                        text = "Geri Takip %$followBackPercent",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                                    )
                                }
                            }
                        }
                        Text(
                            text = AppStrings.pick(lang, "Takip Etmeyenleri Bul & Yönet", "Find & Manage Unfollowers"),
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                        Surface(
                            onClick = onStartUnfollowing,
                            shape = RoundedCornerShape(14.dp),
                            color = Color.Transparent,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(ctaGradient)
                                .testTag("start_unfollowing_cta_button")
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = if (hasActiveSession) "Instagram'ı Aç ve Tara" else "Giriş Yap & Analize Başla",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }

            // 4A. 2x3 Live Relation Dashboard
            item(key = "kpi_grid_row_1") {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    DashboardKpiTile("Takip Etmeyen", latestUnfollowersCount.toString(), MaterialTheme.colorScheme.primary, Icons.Filled.PersonRemove, { onOpenResultsFilter(FilterTab.UNFOLLOWERS) }, Modifier.weight(1f).testTag("landing_stat_last_scan"))
                    DashboardKpiTile("Hayranlar", latestFansCount.toString(), MaterialTheme.colorScheme.secondary, Icons.Filled.Star, { onOpenResultsFilter(FilterTab.FANS) }, Modifier.weight(1f).testTag("landing_stat_fans"))
                    DashboardKpiTile("Karşılıklı", latestMutualsCount.toString(), MaterialTheme.colorScheme.tertiary, Icons.Filled.Group, { onOpenResultsFilter(FilterTab.MUTUALS) }, Modifier.weight(1f).testTag("landing_stat_mutuals"))
                }
            }
            item(key = "kpi_grid_row_2") {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    DashboardKpiTile("Beyaz Liste", whitelistCount.toString(), MaterialTheme.colorScheme.tertiary, Icons.Filled.Shield, { onOpenResultsFilter(FilterTab.WHITELIST) }, Modifier.weight(1f).testTag("landing_stat_whitelist"))
                    DashboardKpiTile("Bugün Bırakma", "$dailyUnfollowCount/$dailyUnfollowLimit", MaterialTheme.colorScheme.primary, Icons.Filled.PlaylistPlay, onOpenUnfollowQueue, Modifier.weight(1f).testTag("landing_stat_unfollow_daily"))
                    DashboardKpiTile("Beğeni / Takip", "$dailyLikes/$dailyFollows", MaterialTheme.colorScheme.secondary, Icons.Filled.Favorite, onOpenAutomation, Modifier.weight(1f).testTag("landing_stat_auto_daily"))
                }
            }
        } else {
            // 3B. Ultra-Luxury Follower Growth Hero Banner (Coil AsyncImage)
            item(key = "growth_hero_card") {
                val totalMissions = GrowthStaticData.defaultMissions.size
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(190.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .border(1.dp, luxuryBorderBrush, RoundedCornerShape(24.dp))
                ) {
                    val previewPainter = if (LocalInspectionMode.current) {
                        painterResource(R.drawable.img_luxury_growth_banner_1798793069020)
                    } else null
                    AsyncImage(
                        model = R.drawable.img_luxury_growth_banner_1798793069020,
                        contentDescription = "Organik takipçi kazanma banner",
                        placeholder = previewPainter,
                        error = previewPainter,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxWidth().height(190.dp)
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(190.dp)
                            .background(
                                Brush.horizontalGradient(
                                    listOf(Color(0xEE07080B), Color(0xBB07080B), Color(0x5507080B))
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .align(Alignment.BottomStart)
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primary.copy(alpha = 0.28f)) {
                            Text(
                                text = "ORGANİK BÜYÜME · BOTSUZ",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                            )
                        }
                        Text(
                            text = "Gerçek Takipçi Kazanma Stüdyosu",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                        LinearProgressIndicator(
                            progress = { (completedMissionsCount.toFloat() / totalMissions.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f) },
                            color = MaterialTheme.colorScheme.primary,
                            trackColor = Color.White.copy(alpha = 0.25f),
                            modifier = Modifier.fillMaxWidth().height(5.dp).clip(CircleShape)
                        )
                        Surface(
                            onClick = onOpenGrowthSuite,
                            shape = RoundedCornerShape(14.dp),
                            color = Color.Transparent,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(ctaGradient)
                                .testTag("open_growth_suite_cta")
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Text("Büyüme Merkezini Aç", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = Color.White)
                                Spacer(modifier = Modifier.width(8.dp))
                                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }

            // 4B. Follower Growth Quick Dashboard Row
            item(key = "growth_kpi_row") {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    DashboardKpiTile("Kampanya", activeCampaignsCount.toString(), MaterialTheme.colorScheme.primary, Icons.Filled.TrendingUp, onOpenGrowthSuite, Modifier.weight(1f))
                    DashboardKpiTile("Günlük Görev", "$completedMissionsCount/${GrowthStaticData.defaultMissions.size}", MaterialTheme.colorScheme.tertiary, Icons.Filled.Check, onOpenGrowthSuite, Modifier.weight(1f))
                    DashboardKpiTile("Bugün Takip", dailyFollows.toString(), MaterialTheme.colorScheme.secondary, Icons.Filled.PersonAdd, onOpenAutomation, Modifier.weight(1f))
                }
            }
            item(key = "growth_quick_grid") {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    QuickActionTile("Hedef Niş Takip", "Rakip & #etiket", Icons.Filled.PersonAdd, MaterialTheme.colorScheme.primary, onOpenGrowthSuite, Modifier.weight(1f))
                    QuickActionTile("Reels Beğeni", "Keşfet etkileşimi", Icons.Filled.VideoLibrary, MaterialTheme.colorScheme.secondary, onOpenReelsAuto, Modifier.weight(1f))
                }
            }
        }

        // 5. Shared Ultra-Sleek Quick Tools Grid
        item(key = "quick_tools_grid") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = AppStrings.pick(lang, "Hızlı Araçlar", "Quick Tools"),
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onBackground
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    QuickActionTile("Sıralı Kuyruk", "Güvenle çıkar", Icons.Filled.PlaylistPlay, MaterialTheme.colorScheme.primary, onOpenUnfollowQueue, Modifier.weight(1f).testTag("landing_quick_queue"))
                    QuickActionTile("Karşılaştır", "Diff fark analizi", Icons.Outlined.CompareArrows, MaterialTheme.colorScheme.secondary, onOpenDiff, Modifier.weight(1f).testTag("landing_quick_diff"))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    QuickActionTile("Medya İndir", "HD foto & video", Icons.Filled.Download, MaterialTheme.colorScheme.tertiary, onOpenMediaVault, Modifier.weight(1f).testTag("landing_quick_media"))
                    QuickActionTile(
                        title = if (isAutomationRunning) "Otomasyon Aktif" else "Otomasyon",
                        subtitle = "6 modern mod",
                        icon = Icons.Filled.AutoAwesome,
                        tint = MaterialTheme.colorScheme.primary,
                        onClick = onOpenAutomation,
                        modifier = Modifier.weight(1f).testTag("landing_open_automation_button")
                    )
                }
            }
        }

        // 6. Explicit Free vs Pro Comparison Summary Card
        item(key = "free_vs_pro_card") {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(22.dp)),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Ücretsiz vs Pro Planlar", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.onSurface)
                        Text("$freeCount Free · $proCount Pro", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        PlanSummaryColumn("ÜCRETSİZ", MaterialTheme.colorScheme.surfaceContainerHigh, MaterialTheme.colorScheme.onSurface, PlanComparisonData.freeHighlights.take(3), MaterialTheme.colorScheme.tertiary, Modifier.weight(1f))
                        PlanSummaryColumn("PRO VIP", MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.onPrimaryContainer, PlanComparisonData.proHighlights.take(3), MaterialTheme.colorScheme.primary, Modifier.weight(1f))
                    }
                    OutlinedButton(
                        onClick = onOpenPaywall,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("landing_open_plan_compare")
                    ) {
                        Icon(Icons.Filled.WorkspacePremium, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Tüm Ücretsiz / Pro Tablosunu Gör")
                    }
                }
            }
        }

        // 7. Hub (235+ Features) & Footer Controls
        item(key = "landing_hub_and_admin") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(
                    onClick = onOpenProHub,
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 64.dp)
                        .border(1.2.dp, luxuryBorderBrush, RoundedCornerShape(20.dp))
                        .testTag("landing_open_pro_hub_button")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(ctaGradient),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.Apps, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = AppStrings.hubShortcutTitle(lang, FeatureCatalogData.entries.size),
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "$freeCount Ücretsiz · $proCount Pro · Çıkarma & Kazanma",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Özellik Merkezini aç", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = onOpenScanResults, shape = RoundedCornerShape(14.dp), modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("landing_open_results_button")) {
                        Text("Tüm Listeler", maxLines = 1)
                    }
                    OutlinedButton(onClick = onOpenAdminPanel, shape = RoundedCornerShape(14.dp), modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("landing_open_admin_button")) {
                        Icon(Icons.Outlined.Code, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Admin JS", maxLines = 1)
                    }
                }
            }
        }
    }
}

@Composable
private fun DashboardKpiTile(
    title: String,
    value: String,
    accent: Color,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = modifier
            .heightIn(min = 90.dp)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(18.dp))
    ) {
        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Box(
                modifier = Modifier.size(28.dp).clip(CircleShape).background(accent.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(15.dp))
            }
            Text(value, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.onSurface, maxLines = 1)
            Text(title, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun QuickActionTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    tint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = modifier
            .heightIn(min = 60.dp)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(18.dp))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier.size(34.dp).clip(RoundedCornerShape(10.dp)).background(tint.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(18.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

@Composable
private fun PlanSummaryColumn(
    badge: String,
    badgeBg: Color,
    badgeFg: Color,
    items: List<String>,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.6f))
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Surface(shape = CircleShape, color = badgeBg) {
            Text(
                text = badge,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = badgeFg,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
            )
        }
        items.forEach { line ->
            Row(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = Alignment.Top) {
                Icon(Icons.Filled.Check, contentDescription = null, tint = accent, modifier = Modifier.padding(top = 2.dp).size(12.dp))
                Text(line, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface, maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}
