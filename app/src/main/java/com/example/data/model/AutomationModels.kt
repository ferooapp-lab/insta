package com.example.data.model

enum class AutomationMode(val label: String) {
    FEED("Ana Sayfa Gönderileri"),
    STORIES("Hikayeler"),
    COMBO("Hikaye + Gönderi"),
    PROFILE_FOLLOW("Profil Takip"),
    REELS("Reels İzle & Beğen"),
    EXPLORE("Keşfet / Hashtag")
}

enum class ProfileFollowTarget(val label: String) {
    FOLLOWERS("Takipçileri"),
    FOLLOWING("Takip Ettikleri")
}

enum class AutomationPreset(
    val label: String,
    val description: String,
    val minDelaySec: Int,
    val maxDelaySec: Int,
    val sessionLimit: Int,
    val dailyLimit: Int,
    val autoBreakEnabled: Boolean,
    val breakEveryN: Int,
    val breakDurationSec: Int
) {
    SAFE(
        label = "Güvenli",
        description = "Yeni hesaplar için ideal",
        minDelaySec = 10,
        maxDelaySec = 18,
        sessionLimit = 15,
        dailyLimit = 35,
        autoBreakEnabled = true,
        breakEveryN = 5,
        breakDurationSec = 30
    ),
    BALANCED(
        label = "Dengeli",
        description = "Günlük doğal tempo",
        minDelaySec = 7,
        maxDelaySec = 14,
        sessionLimit = 25,
        dailyLimit = 60,
        autoBreakEnabled = true,
        breakEveryN = 7,
        breakDurationSec = 25
    ),
    FAST(
        label = "Hızlı",
        description = "Deneyimli hesaplar",
        minDelaySec = 4,
        maxDelaySec = 9,
        sessionLimit = 40,
        dailyLimit = 90,
        autoBreakEnabled = true,
        breakEveryN = 10,
        breakDurationSec = 20
    ),
    CUSTOM(
        label = "Özel",
        description = "Kendi ayarların",
        minDelaySec = 8,
        maxDelaySec = 15,
        sessionLimit = 15,
        dailyLimit = 40,
        autoBreakEnabled = true,
        breakEveryN = 6,
        breakDurationSec = 25
    )
}

enum class AutomationEventType {
    FEED_LIKE,
    STORY_LIKE,
    FOLLOW,
    SKIPPED_WHITELIST,
    LIMIT_REACHED,
    BLOCKED,
    ERROR,
    INFO
}

data class AutomationSettings(
    val mode: AutomationMode = AutomationMode.FEED,
    val followTarget: ProfileFollowTarget = ProfileFollowTarget.FOLLOWERS,
    val targetUsername: String = "",
    val targetHashtag: String = "",
    val sessionLimit: Int = 15,
    val dailyLimit: Int = 35,
    val minDelaySec: Int = 10,
    val maxDelaySec: Int = 18,
    val dwellBeforeLikeSec: Int = 3,
    val likeProbabilityPercent: Int = 100,
    val skipWhitelisted: Boolean = true,
    val autoBreakEnabled: Boolean = true,
    val breakEveryN: Int = 5,
    val breakDurationSec: Int = 30,
    val preset: AutomationPreset = AutomationPreset.SAFE
)

data class AutomationRuntimeState(
    val isRunning: Boolean = false,
    val isPaused: Boolean = false,
    val isOnBreak: Boolean = false,
    val comboPhase: String = "",
    val activeMode: AutomationMode = AutomationMode.FEED,
    val sessionLikes: Int = 0,
    val sessionFeedLikes: Int = 0,
    val sessionStoryLikes: Int = 0,
    val sessionFollows: Int = 0,
    val sessionSkipped: Int = 0,
    val sessionErrors: Int = 0,
    val sessionStartedAtMillis: Long = 0L,
    val lastStage: String = "Hazır",
    val statusText: String = "Hazır",
    val nextActionSeconds: Int = 0,
    val limitWarning: String? = null
)

data class AutomationLogItem(
    val id: Long,
    val createdAtMillis: Long,
    val eventType: AutomationEventType,
    val username: String,
    val detail: String,
    val dayKey: String
)

data class DailyActivityPoint(
    val dayKey: String,
    val label: String,
    val likes: Int,
    val follows: Int
)

enum class SafetyLevel {
    LOW_RISK,
    BALANCED,
    CAUTION
}

data class SafetyScoreInfo(
    val score: Int,
    val label: String,
    val hint: String,
    val level: SafetyLevel
)

fun computeSafetyScore(settings: AutomationSettings): SafetyScoreInfo {
    val avgDelay = (settings.minDelaySec + settings.maxDelaySec) / 2.0
    val delayPoints = when {
        settings.minDelaySec >= 10 && avgDelay >= 14.0 -> 40
        settings.minDelaySec >= 7 && avgDelay >= 10.0 -> 32
        settings.minDelaySec >= 5 -> 20
        else -> 8
    }
    val dailyPoints = when {
        settings.dailyLimit <= 40 -> 25
        settings.dailyLimit <= 70 -> 18
        settings.dailyLimit <= 110 -> 10
        else -> 3
    }
    val sessionPoints = when {
        settings.sessionLimit <= 20 -> 15
        settings.sessionLimit <= 35 -> 10
        settings.sessionLimit <= 55 -> 5
        else -> 2
    }
    val breakPoints = when {
        settings.autoBreakEnabled && settings.breakEveryN <= 8 && settings.breakDurationSec >= 20 -> 20
        settings.autoBreakEnabled -> 14
        else -> 2
    }
    val skipBonus = if (settings.likeProbabilityPercent in 60..90) 6 else 0
    val dwellBonus = if (settings.dwellBeforeLikeSec >= 3) 4 else 0
    val total = (delayPoints + dailyPoints + sessionPoints + breakPoints + skipBonus + dwellBonus).coerceIn(0, 100)
    return when {
        total >= 80 -> SafetyScoreInfo(
            score = total,
            label = "Düşük Risk",
            hint = "Doğal insan hızı ve akıllı mola ile hesap güvenliği en üst seviyede.",
            level = SafetyLevel.LOW_RISK
        )
        total >= 55 -> SafetyScoreInfo(
            score = total,
            label = "Dengeli",
            hint = "Günlük kullanım için uygun tempo. Uzun oturumlarda molayı açık tutun.",
            level = SafetyLevel.BALANCED
        )
        else -> SafetyScoreInfo(
            score = total,
            label = "Dikkatli Ol",
            hint = "Hız yüksek veya mola kapalı. Kısıtlama riskini azaltmak için Güvenli profile geçin.",
            level = SafetyLevel.CAUTION
        )
    }
}
