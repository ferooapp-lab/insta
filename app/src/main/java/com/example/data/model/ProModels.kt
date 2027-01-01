package com.example.data.model

enum class ThemePalette(
    val label: String,
    val subtitle: String,
    val isPro: Boolean
) {
    CORAL("Mercan Rose", "Klasik modern palet", false),
    SAPPHIRE("Safir Gece", "Soğuk mavi & camgöbeği", true),
    EMERALD("Zümrüt Orman", "Doğal yeşil & altın", true),
    AMETHYST("Mor Ametist", "Canlı mor & fuşya", true),
    GOLD("Altın Obsidyen", "Ultra lüks siyah & şampanya altını", true)
}

enum class ProPlanId(
    val productId: String,
    val isSubscription: Boolean,
    val title: String,
    val fallbackPrice: String,
    val periodLabel: String,
    val badge: String? = null
) {
    MONTHLY(
        productId = "takipanaliz_pro_monthly",
        isSubscription = true,
        title = "Aylık Pro",
        fallbackPrice = "₺79,99",
        periodLabel = "/ ay"
    ),
    YEARLY(
        productId = "takipanaliz_pro_yearly",
        isSubscription = true,
        title = "Yıllık Pro",
        fallbackPrice = "₺499,99",
        periodLabel = "/ yıl",
        badge = "%48 İndirim"
    ),
    LIFETIME(
        productId = "takipanaliz_pro_lifetime",
        isSubscription = false,
        title = "Ömür Boyu Pro",
        fallbackPrice = "₺899,99",
        periodLabel = "tek sefer",
        badge = "En Popüler"
    )
}

enum class ProFeatureKey(val title: String, val shortBenefit: String) {
    COMBO_MODE(
        "Kombine Akıllı Mod",
        "Önce hikayeleri, ardından ana sayfa gönderilerini tek oturumda yönetir."
    ),
    PROFILE_FOLLOW(
        "Profil Otomatik Takip",
        "Hedef profilin takipçilerini veya takip ettiklerini kontrollü şekilde takip eder."
    ),
    FAST_CUSTOM_PRESETS(
        "Hızlı & Özel Hız Profilleri",
        "Tüm gecikme, limit ve mola ayarlarını serbestçe özelleştirin."
    ),
    HIGH_LIMITS(
        "Yüksek Günlük Limitler",
        "Günlük 35 üzeri güvenli işlem hedefleri ve akıllı mola yönetimi."
    ),
    ADVANCED_ANALYTICS(
        "30 Günlük Analitik & Isı Haritası",
        "Saatlik etkinlik ısı haritası, seri takibi ve büyüme projeksiyonu."
    ),
    PREMIUM_PALETTES(
        "Pro Tema Renk Paletleri",
        "Safir Gece, Zümrüt Orman ve Mor Ametist temalarının kilidini açın."
    ),
    FULL_EXPORTS(
        "JSON / TXT / Rapor Dışa Aktarma",
        "Tüm tarama geçmişi, günlükler ve beyaz listeyi yedekleyip geri yükleyin."
    ),
    SMART_RULES(
        "Akıllı Kurallar & Sessiz Saatler",
        "Otomatik gece koruması, anahtar kelime kara listesi ve hata limiti."
    ),
    CONTENT_STUDIO(
        "Pro İçerik & Hashtag Stüdyosu",
        "Sınırsız şık font, hashtag karıştırıcı, 9'lu grid ve bio şablonları."
    ),
    MULTI_ACCOUNT(
        "Çoklu Hesap Profilleri",
        "Birden fazla Instagram hesabı için ayrı profil, hedef ve takip yönetimi."
    ),
    WARMUP_PLAN(
        "Kademeli Isınma Modu (Warm-Up)",
        "Limitleri 7–14 gün içinde güvenle artıran akıllı başlangıç planı."
    ),
    WIDGET_REPORT(
        "Widget & Görsel Rapor Kartı",
        "Ana ekran widget'ı ve paylaşılabilir PNG özet rapor kartları."
    ),
    APP_LOCK(
        "Biyometrik & PIN Uygulama Kilidi",
        "Verilerinizi parmak izi, yüz tanıma veya 4 haneli PIN ile koruyun."
    ),
    MEDIA_DOWNLOADER(
        "HD Fotoğraf & Video İndirici",
        "Toplu indirme kuyruğu, galeri kaydı ve kalıcı medya arşivi."
    ),
    REELS_EXPLORE_AUTO(
        "Reels & Hashtag Otomasyonu",
        "İzleme süreli Reels ve hedef etiket keşfet beğenme modları."
    ),
    UNFOLLOW_QUEUE(
        "Sınırsız Sıralı Bırakma Kuyruğu",
        "10+ hesabı güvenli kuyrukla adım adım bırakın ve günlük limiti 60'a çıkarın."
    ),
    GROWTH_SUITE(
        "Takipçi Kazanma VIP Paketi",
        "Sınırsız büyüme kampanyası, hedef niş otomasyonu, DM iş birliği şablonları ve Altın Obsidyen teması."
    )
}

enum class ScrollSpeed(val label: String, val multiplier: Float) {
    SLOW("Yavaş", 1.35f),
    NORMAL("Normal", 1.0f),
    FAST("Hızlı", 0.72f)
}

data class AutomationRuleSettings(
    val quietHoursEnabled: Boolean = false,
    val quietStartHour: Int = 23,
    val quietEndHour: Int = 7,
    val dailyGoalTarget: Int = 25,
    val blockedKeywordsRaw: String = "reklam,bahis,kumar,spam",
    val jitterPercent: Int = 20,
    val maxConsecutiveErrors: Int = 3,
    val scrollSpeed: ScrollSpeed = ScrollSpeed.NORMAL,
    val notifyOnGoalReached: Boolean = true,
    val vibrateOnEvent: Boolean = false,
    val autoPullScanAfterPanel: Boolean = true,
    val confirmBeforeDestructive: Boolean = true,
    val onboardingCompleted: Boolean = false,
    val proPreviewEnabled: Boolean = false
) {
    val blockedKeywords: List<String>
        get() = blockedKeywordsRaw
            .split(",", ";", "\n")
            .map { it.trim().lowercase() }
            .filter { it.isNotEmpty() }
}

data class HourlyActivityBucket(
    val hour: Int,
    val totalCount: Int
)

data class AdvancedAnalyticsSnapshot(
    val last30DaysLikes: Int = 0,
    val last30DaysFollows: Int = 0,
    val last30DaysSkipped: Int = 0,
    val last30DaysBlocks: Int = 0,
    val last30DaysErrors: Int = 0,
    val currentStreakDays: Int = 0,
    val activeDaysIn30: Int = 0,
    val avgActionsPerActiveDay: Float = 0f,
    val peakHour: Int? = null,
    val peakHourCount: Int = 0,
    val hourlyBuckets: List<HourlyActivityBucket> = List(24) { HourlyActivityBucket(it, 0) },
    val dailyPoints30: List<DailyActivityPoint> = emptyList()
)

enum class AppHubSection(val label: String) {
    CATALOG("360+ Özellik"),
    POWER_TOOLS("Araçlar+"),
    GROWTH("Kazanma"),
    MEDIA("Medya"),
    DIFF("Karşılaştır"),
    ANALYTICS("Analitik"),
    STUDIO("Stüdyo"),
    PLANNER("Planlayıcı"),
    RULES("Kurallar"),
    SETTINGS("Ayarlar")
}
