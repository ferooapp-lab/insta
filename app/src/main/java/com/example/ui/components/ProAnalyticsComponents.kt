package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.DailyActivityPoint
import com.example.data.model.SafetyLevel
import com.example.data.model.SafetyScoreInfo

@Composable
fun SafetyScoreCard(
    scoreInfo: SafetyScoreInfo,
    modifier: Modifier = Modifier
) {
    val accent = when (scoreInfo.level) {
        SafetyLevel.LOW_RISK -> MaterialTheme.colorScheme.tertiary
        SafetyLevel.BALANCED -> MaterialTheme.colorScheme.secondary
        SafetyLevel.CAUTION -> MaterialTheme.colorScheme.error
    }
    val icon = if (scoreInfo.level == SafetyLevel.CAUTION) {
        Icons.Outlined.WarningAmber
    } else {
        Icons.Filled.Shield
    }
    val animatedFill by animateFloatAsState(
        targetValue = (scoreInfo.score / 100f).coerceIn(0.05f, 1f),
        animationSpec = spring(),
        label = "safety_score_fill"
    )

    Card(
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, accent.copy(alpha = 0.35f), RoundedCornerShape(22.dp)),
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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(accent.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = "Hesap güvenlik skoru",
                            tint = accent,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "Hesap Güvenlik Skoru",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = scoreInfo.label,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = accent
                        )
                    }
                }
                Surface(
                    shape = CircleShape,
                    color = accent.copy(alpha = 0.15f)
                ) {
                    Text(
                        text = "${scoreInfo.score}/100",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = accent,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }

            // Sleek horizontal safety gauge bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(animatedFill)
                        .height(8.dp)
                        .clip(CircleShape)
                        .background(accent)
                )
            }

            Text(
                text = scoreInfo.hint,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun WeeklyActivityChartCard(
    points: List<DailyActivityPoint>,
    modifier: Modifier = Modifier
) {
    val likesColor = MaterialTheme.colorScheme.primary
    val followsColor = MaterialTheme.colorScheme.tertiary
    val trackColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
    val totalLikes = points.sumOf { it.likes }
    val totalFollows = points.sumOf { it.follows }
    val maxDayTotal = (points.maxOfOrNull { maxOf(it.likes, it.follows, it.likes + it.follows) } ?: 0).coerceAtLeast(1)
    val peakDay = points.maxByOrNull { it.likes + it.follows }?.takeIf { (it.likes + it.follows) > 0 }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(22.dp)),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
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
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.BarChart,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Column {
                        Text(
                            text = "Son 7 Gün Aktivite",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "$totalLikes beğeni · $totalFollows takip",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                if (peakDay != null) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f)
                    ) {
                        Text(
                            text = "Zirve: ${peakDay.label} (${peakDay.likes + peakDay.follows})",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            if (points.isEmpty() || (totalLikes == 0 && totalFollows == 0)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(104.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.5f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Henüz son 7 günde kaydedilmiş işlem yok.\nOtomasyon çalıştıkça grafik canlı güncellenir.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(118.dp)
                ) {
                    val count = points.size
                    val slotWidth = size.width / count.toFloat()
                    val barWidth = (slotWidth * 0.42f).coerceIn(14.dp.toPx(), 28.dp.toPx())
                    val maxBarHeight = size.height - 6.dp.toPx()
                    val radius = CornerRadius(6.dp.toPx(), 6.dp.toPx())

                    points.forEachIndexed { idx, pt ->
                        val centerX = slotWidth * idx + slotWidth / 2f
                        val left = centerX - barWidth / 2f

                        // Background track pill
                        drawRoundRect(
                            color = trackColor,
                            topLeft = Offset(left, 0f),
                            size = Size(barWidth, maxBarHeight),
                            cornerRadius = radius
                        )

                        val likesHeight = (pt.likes.toFloat() / maxDayTotal.toFloat()) * maxBarHeight
                        val followsHeight = (pt.follows.toFloat() / maxDayTotal.toFloat()) * maxBarHeight

                        if (pt.likes > 0) {
                            val clampedLikes = likesHeight.coerceAtLeast(4.dp.toPx())
                            drawRoundRect(
                                color = likesColor,
                                topLeft = Offset(left, maxBarHeight - clampedLikes),
                                size = Size(barWidth, clampedLikes),
                                cornerRadius = radius
                            )
                        }
                        if (pt.follows > 0) {
                            val clampedFollows = followsHeight.coerceAtLeast(4.dp.toPx())
                            val baseOffset = if (pt.likes > 0) likesHeight.coerceAtLeast(4.dp.toPx()) else 0f
                            val topY = (maxBarHeight - baseOffset - clampedFollows).coerceAtLeast(0f)
                            val drawH = (maxBarHeight - baseOffset - topY).coerceAtLeast(3.dp.toPx())
                            drawRoundRect(
                                color = followsColor,
                                topLeft = Offset(left, topY),
                                size = Size(barWidth, drawH),
                                cornerRadius = radius
                            )
                        }
                    }
                }

                // Day labels row aligned with bars
                Row(modifier = Modifier.fillMaxWidth()) {
                    points.forEachIndexed { idx, pt ->
                        val isToday = idx == points.lastIndex
                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = pt.label,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = if (isToday) FontWeight.Bold else FontWeight.Medium
                                ),
                                color = if (isToday) {
                                    MaterialTheme.colorScheme.onSurface
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                }
                            )
                        }
                    }
                }
            }

            // Legend row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LegendDot(color = likesColor, label = "Beğeni")
                LegendDot(color = followsColor, label = "Takip")
            }
        }
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(9.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
