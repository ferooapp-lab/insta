package com.example.data.model

import java.util.UUID

enum class GrowthCampaignType(val label: String) {
    TARGET_ACCOUNT("@Hedef Profil"),
    NICHE_HASHTAG("#Niş Etiket")
}

data class GrowthCampaign(
    val id: String = UUID.randomUUID().toString(),
    val target: String,
    val type: GrowthCampaignType = GrowthCampaignType.TARGET_ACCOUNT,
    val dailyGoal: Int = 15,
    val completedToday: Int = 0,
    val note: String = "",
    val isActive: Boolean = true,
    val createdAtMillis: Long = System.currentTimeMillis()
)

data class GrowthMission(
    val id: String,
    val title: String,
    val subtitle: String,
    val xp: Int,
    val isCompleted: Boolean = false
)

data class CollabTemplate(
    val id: String,
    val title: String,
    val category: String,
    val message: String,
    val isPro: Boolean = false
)

object GrowthStaticData {
    val defaultMissions: List<GrowthMission> = listOf(
        GrowthMission("m_reels", "1 Reels Paylaş (Güçlü İlk 3 Sn)", "Keşfet erişimi için en yüksek organik kaldıraç", 30),
        GrowthMission("m_stories", "3 Etkileşimli Hikaye Paylaş", "Anket veya soru etiketiyle DM etkileşimi artır", 20),
        GrowthMission("m_niche_follow", "10 Hedef Niş Hesapla Etkileşim", "Hedef kitle profilini ziyaret edip beğen/takip et", 25),
        GrowthMission("m_replies", "Tüm Yorum & DM'lere İlk 1 Saat Yanıt", "Algoritma sadakat sinyalini yükseltir", 15),
        GrowthMission("m_clean", "10 Geri Takip Etmeyeni İncele", "Takipçi/takip oranını sağlıklı tut", 20),
        GrowthMission("m_peak", "Zirve Saatte Gönderi Planla", "Analitik ısı haritasından en verimli saati seç", 15),
        GrowthMission("m_collab", "1 İş Birliği / Shoutout DM Gönder", "Aynı nişteki içerik üreticileriyle çapraz büyüme", 25)
    )

    val collabTemplates: List<CollabTemplate> = listOf(
        CollabTemplate(
            id = "c1",
            title = "Mikro İçerik Üreticisi Ortak Reels",
            category = "İş Birliği",
            message = "Selam {isim}! Paylaşımların çok kaliteli, aynı kitleye hitap ediyoruz. Hafta içi ortak bir Reels (Collab) çekip karşılıklı yeni takipçilere ulaşmak ister misin? 🔥"
        ),
        CollabTemplate(
            id = "c2",
            title = "Hikaye Paylaşım Takası (S4S)",
            category = "Karşılıklı Tanıtım",
            message = "Merhaba {isim}, hesabın harika ilerliyor! Uygun olursan birbirimizin en iyi gönderisini hikayede paylaşarak organik etkileşim paslaşabiliriz. Ne dersin? ✨"
        ),
        CollabTemplate(
            id = "c3",
            title = "Soru-Cevap / Canlı Yayın Daveti",
            category = "Topluluk",
            message = "Selam {isim}! Bu hafta {konu} üzerine 15 dakikalık hızlı bir canlı yayın yapıyorum. Konuk olarak katılıp deneyimlerini paylaşmak ister misin? Takipçilerimiz çok faydalanır."
        ),
        CollabTemplate(
            id = "c4",
            title = "VIP Marka Sponsorluk Teklifi",
            category = "Marka & PR",
            message = "Merhaba {marka} ekibi, {niş} alanında düzenli içerik üretiyorum. Son 30 günde {erişim} organik erişime ulaştık. Ürünleriniz için Reels + Hikaye paketiyle iş birliği teklifimi iletebilirim.",
            isPro = true
        ),
        CollabTemplate(
            id = "c5",
            title = "Yeni Takipçi Karşılama Mesajı",
            category = "Dönüşüm",
            message = "Aramıza hoş geldin {isim}! 👋 Özellikle hangi konuda içerik görmeyi istersin? Sana en faydalı rehberimizi hemen DM'den paylaşabilirim.",
            isPro = true
        ),
        CollabTemplate(
            id = "c6",
            title = "Çekiliş Ortaklığı Daveti",
            category = "Hızlı Büyüme",
            message = "Selam {isim}, hafta sonu niş kitlemize özel kaliteli bir çekiliş planlıyorum. Birlikte düzenleyip hem erişimi hem de kalıcı takipçi dönüşümünü ikiye katlayabiliriz!",
            isPro = true
        )
    )

    val safetyRules: List<String> = listOf(
        "Yeni hesaplarda (0–30 gün) günlük en fazla 15–20 hedef takip ve 30 beğeni yapın.",
        "Takip ile bırakma arasında en az 48–72 saat bekleyerek doğal etkileşim bırakın.",
        "Her 10–12 işlemden sonra otomatik 45–90 saniye mola kullanın.",
        "Takipçi/takip edilen oranınızı %75+ veya üzeri dengede tutmak güven sinyali üretir.",
        "Şifre isteyen, bot/havuz sistemi vaat eden hiçbir üçüncü taraf aracı kullanmayın."
    )
}
