package com.example.data.model

import java.util.UUID

enum class AppLanguage(val code: String, val label: String) {
    TR("tr", "Türkçe"),
    EN("en", "English")
}

data class SnapshotDiffResult(
    val olderId: Long,
    val newerId: Long,
    val olderLabel: String,
    val newerLabel: String,
    val newlyUnfollowed: List<String>,
    val returnedFollowers: List<String>,
    val persistentUnfollowers: List<String>,
    val newFans: List<String>,
    val followerDelta: Int,
    val followingDelta: Int,
    val unfollowerDelta: Int
)

data class AccountProfile(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val handle: String,
    val dailyGoal: Int = 25,
    val createdAtMillis: Long = System.currentTimeMillis()
)

data class SavedHashtagFolder(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val tags: List<String>,
    val rotationIndex: Int = 0
)

data class AutomationTemplate(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val description: String,
    val mode: AutomationMode,
    val sessionLimit: Int,
    val dailyLimit: Int,
    val minDelaySec: Int,
    val maxDelaySec: Int,
    val autoBreakEnabled: Boolean,
    val breakEveryN: Int,
    val breakDurationSec: Int,
    val isBuiltIn: Boolean = false
)

enum class ContentPostType(val labelTr: String, val labelEn: String) {
    POST("Gönderi", "Post"),
    REELS("Reels", "Reels"),
    STORY("Hikaye", "Story"),
    CAROUSEL("Kaydırmalı", "Carousel")
}

data class ContentCalendarItem(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val postType: ContentPostType,
    val dayOfWeek: Int, // 0 = Pzt ... 6 = Paz
    val hour: Int,
    val captionNote: String = "",
    val isDone: Boolean = false
)

data class WarmupPlanState(
    val isEnabled: Boolean = false,
    val startEpochMillis: Long = System.currentTimeMillis(),
    val durationDays: Int = 14,
    val startLimit: Int = 10,
    val targetLimit: Int = 45
) {
    val currentDay: Int
        get() {
            val elapsedDays = ((System.currentTimeMillis() - startEpochMillis) / 86_400_000L).toInt().coerceAtLeast(0)
            return (elapsedDays + 1).coerceIn(1, durationDays)
        }

    val recommendedDailyLimit: Int
        get() {
            if (durationDays <= 1) return targetLimit
            val progress = (currentDay - 1).toFloat() / (durationDays - 1).toFloat()
            return (startLimit + ((targetLimit - startLimit) * progress)).toInt().coerceIn(5, 200)
        }
}

data class AchievementBadge(
    val id: String,
    val titleTr: String,
    val titleEn: String,
    val descriptionTr: String,
    val descriptionEn: String,
    val current: Int,
    val target: Int
) {
    val isUnlocked: Boolean get() = current >= target
}

data class AppLockSettings(
    val isEnabled: Boolean = false,
    val useBiometric: Boolean = true,
    val pinHash: String = "",
    val lockOnBackground: Boolean = true
) {
    val hasPin: Boolean get() = pinHash.isNotBlank()
}

data class RecentUnfollowedEntry(
    val username: String,
    val timestampMillis: Long = System.currentTimeMillis()
)

data class ReminderSettings(
    val isEnabled: Boolean = false,
    val hour: Int = 19,
    val minute: Int = 0,
    val note: String = "En iyi etkileşim saatiniz geldi! İçerik planlayıcınızı kontrol edin."
)

data class GridPlannerSlot(
    val index: Int,
    val localPath: String? = null,
    val label: String = ""
)

data class ReportCardData(
    val profileName: String,
    val handle: String,
    val likes30Days: Int,
    val follows30Days: Int,
    val streakDays: Int,
    val latestUnfollowers: Int,
    val safetyScore: Int,
    val peakHour: Int?
)
