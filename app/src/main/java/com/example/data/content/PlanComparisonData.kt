package com.example.data.content

/**
 * Structured, honest Free vs Pro comparison rows reflecting the exact gating inside TakipAnaliz.
 * Used in both ProPaywallSheet and ProHubSheet so users immediately see "Ücretsiz neler var / Pro neler var".
 */
data class PlanComparisonRow(
    val category: String,
    val feature: String,
    val freeText: String,
    val proText: String,
    val freeAvailable: Boolean
)

object PlanComparisonData {
    val freeHighlights: List<String> = listOf(
        "Canlı takip etmeyenler, hayranlar & karşılıklı analiz",
        "A→Z / Z→A sıralama, arama, hesap notu & beyaz liste",
        "Günlük 20 güvenli çıkarma sayacı & 10'lu sıra kuyruğu",
        "Ana sayfa & hikaye beğeni otomasyonu (Güvenli/Dengeli)",
        "HD fotoğraf/video indirme, CSV dışa aktarma & 9'lu grid"
    )

    val proHighlights: List<String> = listOf(
        "Sınırsız sıralı bırakma kuyruğu & günlük 60 hedef",
        "Kombine mod, profil takip, Reels & Hashtag otomasyonu",
        "30 günlük analitik, 24 saatlik ısı haritası & PNG rapor",
        "Sessiz saatler, kara liste, ısınma planı & PIN/Biyometrik kilit",
        "Çoklu hesap profilleri, tam JSON yedek & 3 Pro tema paleti"
    )

    val rows: List<PlanComparisonRow> = listOf(
        // Tarama & Takip Etmeyenler
        PlanComparisonRow("Takipçi Analizi", "Canlı takip etmeyenler tarayıcısı", "Açık", "Açık", true),
        PlanComparisonRow("Takipçi Analizi", "Hayranlar, Karşılıklı & Beyaz Liste", "Açık", "Açık", true),
        PlanComparisonRow("Takipçi Analizi", "Sıralama, arama & toplu @kopyala", "Açık", "Açık", true),
        PlanComparisonRow("Takipçi Analizi", "Hesap notu / etiketleme (Arkadaş, Marka…)", "Açık", "Açık", true),
        PlanComparisonRow("Takipçi Analizi", "Sıralı bırakma kuyruğu", "Maks. 10", "Sınırsız", true),
        PlanComparisonRow("Takipçi Analizi", "Günlük güvenli bırakma limiti", "20 / gün", "60 / gün", true),
        PlanComparisonRow("Takipçi Analizi", "Çoklu hesap profilleri", "1 hesap", "Sınırsız", true),
        PlanComparisonRow("Takipçi Analizi", "İki tarama karşılaştırma (Diff)", "Açık", "Açık", true),

        // Otomasyon
        PlanComparisonRow("Otomasyon", "Ana sayfa & hikaye beğeni", "Açık", "Açık", true),
        PlanComparisonRow("Otomasyon", "Güvenli & Dengeli hız profili", "Açık", "Açık", true),
        PlanComparisonRow("Otomasyon", "Kombine mod (Hikaye + Gönderi)", "—", "Açık", false),
        PlanComparisonRow("Otomasyon", "Profil takipçi / takip edilen takibi", "—", "Açık", false),
        PlanComparisonRow("Otomasyon", "Reels & Keşfet #etiket otomasyonu", "—", "Açık", false),
        PlanComparisonRow("Otomasyon", "Hızlı & Özel hız / yüksek limit (40+)", "—", "Açık", false),
        PlanComparisonRow("Otomasyon", "Kademeli ısınma modu (Warm-Up)", "—", "Açık", false),

        // Güvenlik & Kurallar
        PlanComparisonRow("Güvenlik", "Güvenlik skoru (0–100) & akıllı mola", "Açık", "Açık", true),
        PlanComparisonRow("Güvenlik", "Sessiz saatler (Gece koruması)", "—", "Açık", false),
        PlanComparisonRow("Güvenlik", "Anahtar kelime kara listesi & jitter", "—", "Açık", false),
        PlanComparisonRow("Güvenlik", "Biyometrik & 4 haneli PIN kilidi", "—", "Açık", false),

        // Medya & Stüdyo
        PlanComparisonRow("Medya & Stüdyo", "HD fotoğraf & video indirme (MediaStore)", "Açık", "Açık", true),
        PlanComparisonRow("Medya & Stüdyo", "Temel fontlar, hashtag & 9'lu grid", "Açık", "Açık", true),
        PlanComparisonRow("Medya & Stüdyo", "Oran rehberi, çekiliş & açıklama aracı", "Açık", "Açık", true),
        PlanComparisonRow("Medya & Stüdyo", "Pro fontlar & Reels hook şablonları", "—", "Açık", false),

        // Analitik & Yedekleme
        PlanComparisonRow("Analitik & Yedek", "7 günlük grafik & rozet sistemi", "Açık", "Açık", true),
        PlanComparisonRow("Analitik & Yedek", "CSV sonuç & günlük paylaşımı", "Açık", "Açık", true),
        PlanComparisonRow("Analitik & Yedek", "30 günlük analitik & 24s ısı haritası", "—", "Açık", false),
        PlanComparisonRow("Analitik & Yedek", "Tam JSON yedek & Beyaz Liste TXT", "—", "Açık", false),
        PlanComparisonRow("Analitik & Yedek", "PNG rapor kartı & Ana ekran widget'ı", "—", "Açık", false),
        PlanComparisonRow("Takipçi Kazanma", "Günlük büyüme görevleri & dönüşüm hunisi", "Açık", "Açık", true),
        PlanComparisonRow("Takipçi Kazanma", "Hedef @profil / #etiket kampanyaları", "Maks. 2", "Sınırsız", true),
        PlanComparisonRow("Takipçi Kazanma", "İş birliği & sponsorluk DM şablonları", "3 temel", "6 VIP", true),
        PlanComparisonRow("Tema", "Koyu/Açık/Sistem & Mercan palet", "Açık", "Açık", true),
        PlanComparisonRow("Tema", "Safir, Zümrüt, Ametist & Altın Obsidyen", "—", "Açık", false)
    )
}
