package com.example.data.content

import com.example.data.model.AppHubSection
import com.example.data.model.ProFeatureKey

enum class FeatureLaunchAction {
    OPEN_SCANNER,
    OPEN_RESULTS,
    OPEN_AUTOMATION,
    OPEN_ADMIN,
    OPEN_PAYWALL,
    OPEN_ANALYTICS_HUB,
    OPEN_STUDIO_FONTS,
    OPEN_STUDIO_HASHTAGS,
    OPEN_STUDIO_TEMPLATES,
    OPEN_STUDIO_CALC,
    OPEN_STUDIO_TIMES,
    OPEN_RULES,
    OPEN_SETTINGS,
    OPEN_LEGAL_PRIVACY,
    OPEN_LEGAL_TERMS,
    OPEN_DATA_SAFETY,
    OPEN_ONBOARDING,
    EXPORT_RESULTS_CSV,
    EXPORT_LOGS_CSV,
    EXPORT_BACKUP_JSON,
    EXPORT_WHITELIST_TXT,
    TOGGLE_THEME,
    OPEN_DIFF,
    OPEN_PLANNER,
    OPEN_STUDIO_BIO_PREVIEW,
    OPEN_STUDIO_GRID,
    OPEN_STUDIO_FOLDERS,
    IMPORT_BACKUP_JSON,
    SHARE_REPORT_CARD,
    OPEN_SECURITY_LOCK,
    TOGGLE_LANGUAGE,
    REFRESH_WIDGET,
    OPEN_MEDIA,
    CAPTURE_MEDIA,
    OPEN_STUDIO_RATIO,
    OPEN_STUDIO_GIVEAWAY,
    OPEN_STUDIO_CAPTION,
    OPEN_AUTOMATION_REELS,
    OPEN_AUTOMATION_EXPLORE,
    OPEN_PLANNER_NOTES,
    OPEN_RESULTS_UNFOLLOWERS,
    OPEN_RESULTS_FANS,
    OPEN_RESULTS_MUTUALS,
    OPEN_RESULTS_WHITELIST,
    OPEN_RESULTS_QUEUE,
    OPEN_PLAN_COMPARE,
    OPEN_GROWTH,
    OPEN_POWER_SPEED,
    OPEN_POWER_CALC,
    OPEN_POWER_HOOKS,
    OPEN_POWER_CTA,
    OPEN_POWER_REPLIES,
    OPEN_POWER_STORIES,
    OPEN_POWER_CAROUSEL,
    OPEN_POWER_FORMAT,
    OPEN_POWER_CHECKS
}

data class FeatureCatalogEntry(
    val id: Int,
    val category: String,
    val title: String,
    val description: String,
    val isPro: Boolean = false,
    val action: FeatureLaunchAction = FeatureLaunchAction.OPEN_AUTOMATION,
    val proKey: ProFeatureKey? = null
)

/**
 * 108 real, interactive, Play-Store-ready capabilities across 8 structured modules.
 * Every single item launches a working screen, tool, export, rule, or setting.
 */
object FeatureCatalogData {

    val allCategories: List<String> = listOf(
        "Tümü",
        "Hız & Performans",
        "Hesaplayıcılar",
        "Kanca Bankası",
        "CTA Şablonları",
        "DM & Yanıtlar",
        "Hikaye Fikirleri",
        "Carousel Kalıpları",
        "Biçimlendirme",
        "Hesap Kontrol",
        "Tarama & Takipçi",
        "Takipçi Kazanma",
        "Otomasyon",
        "Medya İndirici",
        "Güvenlik & Kurallar",
        "Analitik & Rapor",
        "İçerik Stüdyosu",
        "Dışa Aktarım & Yedek",
        "Tema & Kişiselleştirme",
        "Google Play & Gizlilik"
    )

    private val baseEntries: List<FeatureCatalogEntry> = listOf(
        // 1. Tarama & Takipçi (15)
        FeatureCatalogEntry(1, "Tarama & Takipçi", "Canlı Takip Etmeyenler Tarayıcısı", "Instagram web oturumu ile geri takip etmeyenleri tespit eder", false, FeatureLaunchAction.OPEN_SCANNER),
        FeatureCatalogEntry(2, "Tarama & Takipçi", "Tek Dokunuşla Panel Enjeksiyonu", "Takip Etmeyenler v2.5.2 arayüzünü otomatik açar", false, FeatureLaunchAction.OPEN_SCANNER),
        FeatureCatalogEntry(3, "Tarama & Takipçi", "Tarama Geçmişi Kayıtları", "Her canlı tarama Room veritabanında saklanır", false, FeatureLaunchAction.OPEN_RESULTS),
        FeatureCatalogEntry(4, "Tarama & Takipçi", "Yeni Takip Etmeyen Rozeti", "Önceki taramayla karşılaştırıp farkı gösterir", false, FeatureLaunchAction.OPEN_RESULTS),
        FeatureCatalogEntry(5, "Tarama & Takipçi", "Anlık Kullanıcı Adı Arama", "Sonuç listesinde canlı filtreleme", false, FeatureLaunchAction.OPEN_RESULTS),
        FeatureCatalogEntry(6, "Tarama & Takipçi", "Takip Etmeyenler Filtresi", "Sadece geri takip etmeyenleri listeler", false, FeatureLaunchAction.OPEN_RESULTS_UNFOLLOWERS),
        FeatureCatalogEntry(7, "Tarama & Takipçi", "Hayranlar (Fans) Filtresi", "Sizi takip edip takip etmediklerinizi gösterir", false, FeatureLaunchAction.OPEN_RESULTS_FANS),
        FeatureCatalogEntry(8, "Tarama & Takipçi", "Karşılıklı Takip Filtresi", "Karşılıklı bağlantıları listeler", false, FeatureLaunchAction.OPEN_RESULTS_MUTUALS),
        FeatureCatalogEntry(9, "Tarama & Takipçi", "Beyaz Liste (Koruma) Filtresi", "Takipten çıkarılmayacak hesapları gruplar", false, FeatureLaunchAction.OPEN_RESULTS_WHITELIST),
        FeatureCatalogEntry(10, "Tarama & Takipçi", "Tek Dokunuşla Beyaz Liste Kalkanı", "Her satırdan anında koruma açıp kapatma", false, FeatureLaunchAction.OPEN_RESULTS_WHITELIST),
        FeatureCatalogEntry(11, "Tarama & Takipçi", "Instagram Profiline Direkt Geçiş", "İlgili hesabı tek dokunuşla açar", false, FeatureLaunchAction.OPEN_RESULTS),
        FeatureCatalogEntry(12, "Tarama & Takipçi", "Monogram Renkli Avatarlar", "Hızlı tarama için otomatik kullanıcı simgeleri", false, FeatureLaunchAction.OPEN_RESULTS),
        FeatureCatalogEntry(13, "Tarama & Takipçi", "Masaüstü / Mobil Görünüm Anahtarı", "Web tarayıcı User-Agent geçişi", false, FeatureLaunchAction.OPEN_SCANNER),
        FeatureCatalogEntry(14, "Tarama & Takipçi", "Anlık Oturum Çerez Kontrolü", "Giriş durumunu canlı yeşil/amber noktayla gösterir", false, FeatureLaunchAction.OPEN_SCANNER),
        FeatureCatalogEntry(15, "Tarama & Takipçi", "Tarihsel Anlık Görüntü Silme", "Eski taramaları tek tek temizleme", false, FeatureLaunchAction.OPEN_RESULTS),

        // 2. Otomasyon (18)
        FeatureCatalogEntry(16, "Otomasyon", "Ana Sayfa Gönderi Beğenme", "Instagram ana sayfasını açıp gönderileri otomatik beğenir", false, FeatureLaunchAction.OPEN_AUTOMATION),
        FeatureCatalogEntry(17, "Otomasyon", "Otomatik Hikaye Açma & Beğenme", "İlk hikayeden başlayarak ilerler ve beğenir", false, FeatureLaunchAction.OPEN_AUTOMATION),
        FeatureCatalogEntry(18, "Otomasyon", "Kombine Akıllı Mod (Hikaye + Gönderi)", "Önce hikayeleri sonra gönderileri tek oturumda beğenir", true, FeatureLaunchAction.OPEN_AUTOMATION, ProFeatureKey.COMBO_MODE),
        FeatureCatalogEntry(19, "Otomasyon", "Profil Takipçilerini Otomatik Takip", "Hedef profilin takipçilerini kontrollü takip eder", true, FeatureLaunchAction.OPEN_AUTOMATION, ProFeatureKey.PROFILE_FOLLOW),
        FeatureCatalogEntry(20, "Otomasyon", "Profil Takip Ettiklerini Takip", "Hedef kişinin takip listesini otomatik işler", true, FeatureLaunchAction.OPEN_AUTOMATION, ProFeatureKey.PROFILE_FOLLOW),
        FeatureCatalogEntry(21, "Otomasyon", "Açık Profil Otomatik Algılama", "Tara'daki aktif @kullanıcı adını forma otomatik çeker", true, FeatureLaunchAction.OPEN_AUTOMATION, ProFeatureKey.PROFILE_FOLLOW),
        FeatureCatalogEntry(22, "Otomasyon", "Çok Sinyalli Beğeni Doğrulama", "aria-label, SVG title ve kırmızı renk analizi", false, FeatureLaunchAction.OPEN_AUTOMATION),
        FeatureCatalogEntry(23, "Otomasyon", "3 Aşamalı Yeniden Doğrulama", "Atlanan veya kaçırılan sayımları engeller", false, FeatureLaunchAction.OPEN_AUTOMATION),
        FeatureCatalogEntry(24, "Otomasyon", "Kalıcı Günlük Beğeni Sayacı", "Günlük silmelerden etkilenmeyen sayaç", false, FeatureLaunchAction.OPEN_AUTOMATION),
        FeatureCatalogEntry(25, "Otomasyon", "Kalıcı Toplam Beğeni/Takip Sayacı", "Tüm zamanların istatistiklerini saklar", false, FeatureLaunchAction.OPEN_AUTOMATION),
        FeatureCatalogEntry(26, "Otomasyon", "Canlı Geri Sayım Sayacı", "Bir sonraki işleme kalan süreyi saniye saniye gösterir", false, FeatureLaunchAction.OPEN_AUTOMATION),
        FeatureCatalogEntry(27, "Otomasyon", "Duraklat ve Devam Et", "Oturumu sıfırlamadan anında bekletme", false, FeatureLaunchAction.OPEN_AUTOMATION),
        FeatureCatalogEntry(28, "Otomasyon", "Arka Plan Foreground Servisi", "Bildirim üzerinden çalışmaya devam ve durdurma", false, FeatureLaunchAction.OPEN_AUTOMATION),
        FeatureCatalogEntry(29, "Otomasyon", "Otomatik Ana Sayfa Yönlendirme", "Başlatınca doğru sayfaya kendisi geçer", false, FeatureLaunchAction.OPEN_AUTOMATION),
        FeatureCatalogEntry(30, "Otomasyon", "Beyaz Listeyi Otomatik Atlama", "Korunan kişilere işlem yapmaz", false, FeatureLaunchAction.OPEN_AUTOMATION),
        FeatureCatalogEntry(31, "Otomasyon", "Canlı Banner Oturum Sayacı", "WebView üst şeridinde anlık ♥/limit göstergesi", false, FeatureLaunchAction.OPEN_SCANNER),
        FeatureCatalogEntry(32, "Otomasyon", "Özel Otomasyon JS Yükleyici", "Admin panelinden özel köprü scripti çalıştırma", false, FeatureLaunchAction.OPEN_ADMIN),
        FeatureCatalogEntry(33, "Otomasyon", "Yüksek Günlük Limit Kilidi (40+)", "Pro kullanıcılar için genişletilmiş günlük limit", true, FeatureLaunchAction.OPEN_AUTOMATION, ProFeatureKey.HIGH_LIMITS),

        // 3. Güvenlik & Kurallar (15)
        FeatureCatalogEntry(34, "Güvenlik & Kurallar", "Hesap Güvenlik Skoru (0–100)", "Hız, limit ve molaya göre anlık risk analizi", false, FeatureLaunchAction.OPEN_AUTOMATION),
        FeatureCatalogEntry(35, "Güvenlik & Kurallar", "Güvenli Hız Profili", "Yeni hesaplar için doğal insan temposu", false, FeatureLaunchAction.OPEN_AUTOMATION),
        FeatureCatalogEntry(36, "Güvenlik & Kurallar", "Dengeli Hız Profili", "Günlük düzenli kullanım ön ayarı", false, FeatureLaunchAction.OPEN_AUTOMATION),
        FeatureCatalogEntry(37, "Güvenlik & Kurallar", "Hızlı Hız Profili (Pro)", "Deneyimli hesaplar için optimize tempo", true, FeatureLaunchAction.OPEN_AUTOMATION, ProFeatureKey.FAST_CUSTOM_PRESETS),
        FeatureCatalogEntry(38, "Güvenlik & Kurallar", "Özel Hız & Limit Ayarları (Pro)", "Her sayacı serbestçe özelleştirme", true, FeatureLaunchAction.OPEN_AUTOMATION, ProFeatureKey.FAST_CUSTOM_PRESETS),
        FeatureCatalogEntry(39, "Güvenlik & Kurallar", "Akıllı Mola Sistemi", "Belirli işlem sayısında otomatik dinlenme", false, FeatureLaunchAction.OPEN_AUTOMATION),
        FeatureCatalogEntry(40, "Güvenlik & Kurallar", "Mola Aralığı & Süresi Kontrolü", "Her N işlemde M saniye doğal bekleme", false, FeatureLaunchAction.OPEN_AUTOMATION),
        FeatureCatalogEntry(41, "Güvenlik & Kurallar", "Kısıtlama & Engel Algılama", "Instagram uyarısında anında güvenli duruş", false, FeatureLaunchAction.OPEN_AUTOMATION),
        FeatureCatalogEntry(42, "Güvenlik & Kurallar", "Sessiz Saatler (Gece Koruması)", "Belirlenen saatlerde otomasyonu engeller", true, FeatureLaunchAction.OPEN_RULES, ProFeatureKey.SMART_RULES),
        FeatureCatalogEntry(43, "Güvenlik & Kurallar", "Anahtar Kelime Kara Listesi", "Spam/reklam içeren hesap ve metinleri filtreler", true, FeatureLaunchAction.OPEN_RULES, ProFeatureKey.SMART_RULES),
        FeatureCatalogEntry(44, "Güvenlik & Kurallar", "Rastgele İnsan Jitter Oranı", "Bekleme sürelerine doğal sapma ekler", true, FeatureLaunchAction.OPEN_RULES, ProFeatureKey.SMART_RULES),
        FeatureCatalogEntry(45, "Güvenlik & Kurallar", "Maksimum Ardışık Hata Limiti", "Sorun durumunda otomatik durma eşiği", true, FeatureLaunchAction.OPEN_RULES, ProFeatureKey.SMART_RULES),
        FeatureCatalogEntry(46, "Güvenlik & Kurallar", "Kaydırma Hızı Ayarı", "Yavaş / Normal / Hızlı akış kontrolü", true, FeatureLaunchAction.OPEN_RULES, ProFeatureKey.SMART_RULES),
        FeatureCatalogEntry(47, "Güvenlik & Kurallar", "Günlük Başarı Hedefi Takibi", "Belirlenen hedefe ulaşınca bildirim", false, FeatureLaunchAction.OPEN_RULES),
        FeatureCatalogEntry(48, "Güvenlik & Kurallar", "Silme Öncesi Onay Koruması", "Yanlışlıkla veri silmeyi engeller", false, FeatureLaunchAction.OPEN_RULES),

        // 4. Analitik & Rapor (15)
        FeatureCatalogEntry(49, "Analitik & Rapor", "7 Günlük Aktivite Çubuk Grafiği", "Canlı Room tabanlı beğeni & takip grafiği", false, FeatureLaunchAction.OPEN_AUTOMATION),
        FeatureCatalogEntry(50, "Analitik & Rapor", "30 Günlük Uzun Vadeli Özet", "Son 30 günde tüm eylem toplamları", true, FeatureLaunchAction.OPEN_ANALYTICS_HUB, ProFeatureKey.ADVANCED_ANALYTICS),
        FeatureCatalogEntry(51, "Analitik & Rapor", "24 Saatlik Aktivite Isı Haritası", "Hangi saatte daha aktif olduğunuzu görün", true, FeatureLaunchAction.OPEN_ANALYTICS_HUB, ProFeatureKey.ADVANCED_ANALYTICS),
        FeatureCatalogEntry(52, "Analitik & Rapor", "Eylem Dağılım Analizi", "Gönderi / Hikaye / Takip / Atlanan / Engel", true, FeatureLaunchAction.OPEN_ANALYTICS_HUB, ProFeatureKey.ADVANCED_ANALYTICS),
        FeatureCatalogEntry(53, "Analitik & Rapor", "Aktif Gün Serisi (Streak)", "Kesintisiz kullanım gün sayacı", true, FeatureLaunchAction.OPEN_ANALYTICS_HUB, ProFeatureKey.ADVANCED_ANALYTICS),
        FeatureCatalogEntry(54, "Analitik & Rapor", "Zirve Gün ve Saat Tespiti", "En verimli gün ve saati otomatik bulur", true, FeatureLaunchAction.OPEN_ANALYTICS_HUB, ProFeatureKey.ADVANCED_ANALYTICS),
        FeatureCatalogEntry(55, "Analitik & Rapor", "Günlük Ortalama İşlem", "Aktif gün başına ortalama etkileşim", true, FeatureLaunchAction.OPEN_ANALYTICS_HUB, ProFeatureKey.ADVANCED_ANALYTICS),
        FeatureCatalogEntry(56, "Analitik & Rapor", "Etkileşim Oranı (ER) Hesaplayıcı", "Beğeni, yorum, kaydetme ve paylaşımla gerçek ER", false, FeatureLaunchAction.OPEN_STUDIO_CALC),
        FeatureCatalogEntry(57, "Analitik & Rapor", "Beğeni Oranı Analizi", "Takipçi başına ortalama beğeni yüzdesi", false, FeatureLaunchAction.OPEN_STUDIO_CALC),
        FeatureCatalogEntry(58, "Analitik & Rapor", "Kaydetme Oranı Hesaplayıcı", "Keşfet algoritması için kritik oran", false, FeatureLaunchAction.OPEN_STUDIO_CALC),
        FeatureCatalogEntry(59, "Analitik & Rapor", "Yorum / Beğeni Oranı", "Topluluk sadakati göstergesi", false, FeatureLaunchAction.OPEN_STUDIO_CALC),
        FeatureCatalogEntry(60, "Analitik & Rapor", "Viral Erişim Skoru", "Paylaşım ve kaydetme ağırlıklı endeks", true, FeatureLaunchAction.OPEN_STUDIO_CALC, ProFeatureKey.ADVANCED_ANALYTICS),
        FeatureCatalogEntry(61, "Analitik & Rapor", "Tahmini Hikaye İzlenme Sayısı", "Organik takipçi bazlı ortalama tahmin", false, FeatureLaunchAction.OPEN_STUDIO_CALC),
        FeatureCatalogEntry(62, "Analitik & Rapor", "30 Günlük Büyüme Projeksiyonu", "Günlük artışla 1 ay sonraki takipçi sayısı", true, FeatureLaunchAction.OPEN_STUDIO_CALC, ProFeatureKey.ADVANCED_ANALYTICS),
        FeatureCatalogEntry(63, "Analitik & Rapor", "Hedef Takipçi Gün Hesaplayıcı", "Hedefe kaç günde ulaşılacağını hesaplar", false, FeatureLaunchAction.OPEN_STUDIO_CALC),

        // 5. İçerik Stüdyosu (15)
        FeatureCatalogEntry(64, "İçerik Stüdyosu", "Kalın Serif & Sans Yazı Tipi", "Biyografi için şık Unicode metinler", false, FeatureLaunchAction.OPEN_STUDIO_FONTS),
        FeatureCatalogEntry(65, "İçerik Stüdyosu", "İtalik & Monospace Yazı Tipleri", "Özgün gönderi ve bio vurguları", false, FeatureLaunchAction.OPEN_STUDIO_FONTS),
        FeatureCatalogEntry(66, "İçerik Stüdyosu", "El Yazısı & Gotik Pro Fontlar", "Premium Unicode stil dönüşümleri", true, FeatureLaunchAction.OPEN_STUDIO_FONTS, ProFeatureKey.CONTENT_STUDIO),
        FeatureCatalogEntry(67, "İçerik Stüdyosu", "Çift Çizgili & Yuvarlak Fontlar", "Başlık ve öne çıkan isimler için", true, FeatureLaunchAction.OPEN_STUDIO_FONTS, ProFeatureKey.CONTENT_STUDIO),
        FeatureCatalogEntry(68, "İçerik Stüdyosu", "Kare Blok & Altı Çizgili Stiller", "Dikkat çekici biyografi satırları", true, FeatureLaunchAction.OPEN_STUDIO_FONTS, ProFeatureKey.CONTENT_STUDIO),
        FeatureCatalogEntry(69, "İçerik Stüdyosu", "Küçük Büyük Harf (Small Caps)", "Estetik kullanıcı adı ve bio düzeni", false, FeatureLaunchAction.OPEN_STUDIO_FONTS),
        FeatureCatalogEntry(70, "İçerik Stüdyosu", "Akıllı Hashtag Üretici (30 Adet)", "Anahtar kelimeden keşfet uyumlu etiketler", false, FeatureLaunchAction.OPEN_STUDIO_HASHTAGS),
        FeatureCatalogEntry(71, "İçerik Stüdyosu", "Yasaklı / Spam Hashtag Uyarısı", "Erişim düşüren etiketleri anında uyarır", false, FeatureLaunchAction.OPEN_STUDIO_HASHTAGS),
        FeatureCatalogEntry(72, "İçerik Stüdyosu", "Hashtag Tek Dokunuşla Kopyala", "30'lu seti panoya temiz kopyalar", false, FeatureLaunchAction.OPEN_STUDIO_HASHTAGS),
        FeatureCatalogEntry(73, "İçerik Stüdyosu", "Bio Şablon Kütüphanesi", "Profesyonel, kurucu, e-ticaret şablonları", false, FeatureLaunchAction.OPEN_STUDIO_TEMPLATES),
        FeatureCatalogEntry(74, "İçerik Stüdyosu", "Gönderi Açıklama (Caption) Şablonları", "Etkileşim artıran hazır metinler", false, FeatureLaunchAction.OPEN_STUDIO_TEMPLATES),
        FeatureCatalogEntry(75, "İçerik Stüdyosu", "Hikaye & Reels Hook Şablonları", "İlk 3 saniyede tutan açılış cümleleri", true, FeatureLaunchAction.OPEN_STUDIO_TEMPLATES, ProFeatureKey.CONTENT_STUDIO),
        FeatureCatalogEntry(76, "İçerik Stüdyosu", "Görünmez Boşluk Formatlayıcı", "Instagram'da satır atlama koruması", false, FeatureLaunchAction.OPEN_STUDIO_TEMPLATES),
        FeatureCatalogEntry(77, "İçerik Stüdyosu", "150 Karakter Bio Sayacı", "Canlı karakter limiti göstergesi", false, FeatureLaunchAction.OPEN_STUDIO_FONTS),
        FeatureCatalogEntry(78, "İçerik Stüdyosu", "En İyi Paylaşım Saati Matrisi", "8 içerik kategorisi için ideal saatler", false, FeatureLaunchAction.OPEN_STUDIO_TIMES),

        // 6. Dışa Aktarım & Yedek (10)
        FeatureCatalogEntry(79, "Dışa Aktarım & Yedek", "Tarama Sonuçlarını CSV Paylaş", "Excel/Sheets uyumlu tablo paylaşımı", false, FeatureLaunchAction.EXPORT_RESULTS_CSV),
        FeatureCatalogEntry(80, "Dışa Aktarım & Yedek", "Otomasyon Günlüğünü CSV Paylaş", "Tarih ve olay türlü rapor dışa aktarımı", false, FeatureLaunchAction.EXPORT_LOGS_CSV),
        FeatureCatalogEntry(81, "Dışa Aktarım & Yedek", "Tam JSON Yedek Oluştur (Pro)", "Ayar, tarama, beyaz liste ve günlük yedeği", true, FeatureLaunchAction.EXPORT_BACKUP_JSON, ProFeatureKey.FULL_EXPORTS),
        FeatureCatalogEntry(82, "Dışa Aktarım & Yedek", "Beyaz Liste TXT Dışa Aktar", "Kullanıcı adlarını liste halinde paylaş", true, FeatureLaunchAction.EXPORT_WHITELIST_TXT, ProFeatureKey.FULL_EXPORTS),
        FeatureCatalogEntry(83, "Dışa Aktarım & Yedek", "Beyaz Liste Toplu İçe Aktar", "Ayarlardan metin dosyasıyla hızlı ekleme", false, FeatureLaunchAction.OPEN_SETTINGS),
        FeatureCatalogEntry(84, "Dışa Aktarım & Yedek", "Admin JS Kodu Dosyadan Yükle", "Güncel .js dosyalarını doğrudan editöre al", false, FeatureLaunchAction.OPEN_ADMIN),
        FeatureCatalogEntry(85, "Dışa Aktarım & Yedek", "Admin JS Panodan Yapıştır & Kopyala", "Hızlı güncelleme ve yedekleme araçları", false, FeatureLaunchAction.OPEN_ADMIN),
        FeatureCatalogEntry(86, "Dışa Aktarım & Yedek", "SHA-256 Kod Özeti Doğrulama", "Aktif betik bütünlük kontrolü", false, FeatureLaunchAction.OPEN_ADMIN),
        FeatureCatalogEntry(87, "Dışa Aktarım & Yedek", "Varsayılan v2.5.2 Koduna Tek Tık Dönüş", "Güvenli geri alma koruması", false, FeatureLaunchAction.OPEN_ADMIN),
        FeatureCatalogEntry(88, "Dışa Aktarım & Yedek", "Tüm Verileri Güvenli Sıfırlama", "Onaylı yerel veri ve günlük temizliği", false, FeatureLaunchAction.OPEN_SETTINGS),

        // 7. Tema & Kişiselleştirme (10)
        FeatureCatalogEntry(89, "Tema & Kişiselleştirme", "Koyu (Obsidian) Tema", "Göz yormayan yüksek kontrastlı karanlık tema", false, FeatureLaunchAction.TOGGLE_THEME),
        FeatureCatalogEntry(90, "Tema & Kişiselleştirme", "Açık (Fildişi) Tema", "Gündüz kullanımına uygun ferah açık tema", false, FeatureLaunchAction.TOGGLE_THEME),
        FeatureCatalogEntry(91, "Tema & Kişiselleştirme", "Sistem Teması Uyumu", "Telefon ayarlarıyla otomatik senkronize olur", false, FeatureLaunchAction.TOGGLE_THEME),
        FeatureCatalogEntry(92, "Tema & Kişiselleştirme", "Mercan Rose Renk Paleti", "Ücretsiz modern imza palet", false, FeatureLaunchAction.OPEN_SETTINGS),
        FeatureCatalogEntry(93, "Tema & Kişiselleştirme", "Safir Gece Renk Paleti (Pro)", "Mavi & camgöbeği profesyonel tema", true, FeatureLaunchAction.OPEN_SETTINGS, ProFeatureKey.PREMIUM_PALETTES),
        FeatureCatalogEntry(94, "Tema & Kişiselleştirme", "Zümrüt Orman Renk Paleti (Pro)", "Yeşil & altın doğal görünüm", true, FeatureLaunchAction.OPEN_SETTINGS, ProFeatureKey.PREMIUM_PALETTES),
        FeatureCatalogEntry(95, "Tema & Kişiselleştirme", "Mor Ametist Renk Paleti (Pro)", "Canlı mor & fuşya yaratıcı tema", true, FeatureLaunchAction.OPEN_SETTINGS, ProFeatureKey.PREMIUM_PALETTES),
        FeatureCatalogEntry(96, "Tema & Kişiselleştirme", "Sadece 2 Sekmeli Sade Alt Panel", "Odaklı Tara & Otomasyon gezinmesi", false, FeatureLaunchAction.OPEN_SCANNER),
        FeatureCatalogEntry(97, "Tema & Kişiselleştirme", "Tablet & Geniş Ekran Uyumu", "Otomatik NavigationRail ve akışkan genişlik", false, FeatureLaunchAction.OPEN_SETTINGS),
        FeatureCatalogEntry(98, "Tema & Kişiselleştirme", "Etkileşimli Tanıtım Turu (Onboarding)", "İlk açılış rehberini istediğiniz an tekrar açın", false, FeatureLaunchAction.OPEN_ONBOARDING),

        // 8. Google Play & Gizlilik (10)
        FeatureCatalogEntry(99, "Google Play & Gizlilik", "Google Play Billing Entegrasyonu", "Aylık, yıllık ve ömür boyu Pro abonelik altyapısı", false, FeatureLaunchAction.OPEN_PAYWALL),
        FeatureCatalogEntry(100, "Google Play & Gizlilik", "Satın Alımları Geri Yükle", "Cihaz değişikliğinde lisans doğrulama", false, FeatureLaunchAction.OPEN_PAYWALL),
        FeatureCatalogEntry(101, "Google Play & Gizlilik", "Reklamsız Creator Program Uyumu", "Sıfır reklam SDK'sı ve temiz deneyim", false, FeatureLaunchAction.OPEN_PAYWALL),
        FeatureCatalogEntry(102, "Google Play & Gizlilik", "Uygulama İçi Gizlilik Politikası", "Tam Türkçe şeffaf veri metni", false, FeatureLaunchAction.OPEN_LEGAL_PRIVACY),
        FeatureCatalogEntry(103, "Google Play & Gizlilik", "Kullanım Koşulları Sözleşmesi", "Sorumlu kullanım ve yasal bilgilendirme", false, FeatureLaunchAction.OPEN_LEGAL_TERMS),
        FeatureCatalogEntry(104, "Google Play & Gizlilik", "Play Data Safety Beyanı", "Cihazda işlenen verilerin açık özeti", false, FeatureLaunchAction.OPEN_DATA_SAFETY),
        FeatureCatalogEntry(105, "Google Play & Gizlilik", "Şifre Saklamayan Web Oturumu", "Kimlik bilgileri sadece resmi Instagram sayfasında", false, FeatureLaunchAction.OPEN_LEGAL_PRIVACY),
        FeatureCatalogEntry(106, "Google Play & Gizlilik", "AccessibilityService Olmadan Çalışma", "Google Play politikalarına tam uyumlu mimari", false, FeatureLaunchAction.OPEN_DATA_SAFETY),
        FeatureCatalogEntry(107, "Google Play & Gizlilik", "Minimum İzin Güvenlik Modeli", "Geniş depolama veya rehber izni istemez", false, FeatureLaunchAction.OPEN_DATA_SAFETY),
        FeatureCatalogEntry(108, "Google Play & Gizlilik", "Uygulama Sürüm & Destek Merkezi", "v8.0.0 VIP bilgi, paylaşım ve e-posta desteği", false, FeatureLaunchAction.OPEN_SETTINGS),

        // 9. v3.0 Gelişmiş Araçlar (109-140)
        FeatureCatalogEntry(109, "Analitik & Rapor", "İki Tarama Karşılaştırma (Diff)", "Eski ve yeni taramayı seçip farkları anında görün", false, FeatureLaunchAction.OPEN_DIFF),
        FeatureCatalogEntry(110, "Analitik & Rapor", "Yeni Takipten Çıkanlar Listesi", "İki tarama arasında kaybolan takipçileri listeler", false, FeatureLaunchAction.OPEN_DIFF),
        FeatureCatalogEntry(111, "Analitik & Rapor", "Geri Dönen Takipçiler", "Tekrar takip etmeye başlayan hesapları yakalar", false, FeatureLaunchAction.OPEN_DIFF),
        FeatureCatalogEntry(112, "Analitik & Rapor", "Ortak Kalan Takip Etmeyenler", "İki taramada da değişmeyen hesapları gösterir", false, FeatureLaunchAction.OPEN_DIFF),
        FeatureCatalogEntry(113, "Analitik & Rapor", "Takipçi / Takip Edilen Delta Özeti", "Net değişim oklarıyla trend analizi", false, FeatureLaunchAction.OPEN_DIFF),
        FeatureCatalogEntry(114, "Tarama & Takipçi", "Son Çıkarılanlar Geçmişi", "Instagram'da açtığınız son hesapları kaydeder", false, FeatureLaunchAction.OPEN_DIFF),
        FeatureCatalogEntry(115, "Tarama & Takipçi", "Çoklu Hesap Profilleri (Pro)", "Farklı hesapları ayrı profil altında yönetin", true, FeatureLaunchAction.OPEN_SETTINGS, ProFeatureKey.MULTI_ACCOUNT),
        FeatureCatalogEntry(116, "Tarama & Takipçi", "Profil Bazlı Günlük Hedef", "Her hesap profiline özel hedef tanımlama", true, FeatureLaunchAction.OPEN_SETTINGS, ProFeatureKey.MULTI_ACCOUNT),
        FeatureCatalogEntry(117, "Tarama & Takipçi", "Hızlı Profil Geçişi", "Tek dokunuşla aktif profili değiştirme", true, FeatureLaunchAction.OPEN_SETTINGS, ProFeatureKey.MULTI_ACCOUNT),
        FeatureCatalogEntry(118, "Otomasyon", "Kademeli Isınma Modu (Warm-Up)", "7–14 günlük güvenli limit artırma planı", true, FeatureLaunchAction.OPEN_RULES, ProFeatureKey.WARMUP_PLAN),
        FeatureCatalogEntry(119, "Otomasyon", "Isınma Günlük Öneri Uygulayıcı", "Bugünün güvenli limitini tek dokunuşla uygular", true, FeatureLaunchAction.OPEN_RULES, ProFeatureKey.WARMUP_PLAN),
        FeatureCatalogEntry(120, "Otomasyon", "Hazır Görev Şablonları", "Sabah Hikaye, Akşam Gönderi ve Güvenli Isınma", false, FeatureLaunchAction.OPEN_RULES),
        FeatureCatalogEntry(121, "Otomasyon", "Özel Otomasyon Şablonu Kaydet", "Mevcut ayarlarınızı isimli şablon olarak saklayın", false, FeatureLaunchAction.OPEN_RULES),
        FeatureCatalogEntry(122, "Otomasyon", "Şablon Tek Dokunuşla Yükle", "Tüm gecikme ve mola ayarlarını anında uygular", false, FeatureLaunchAction.OPEN_RULES),
        FeatureCatalogEntry(123, "İçerik Stüdyosu", "Canlı Instagram Bio Önizleyici", "Profil kartı simülatöründe satır kırılımı testi", false, FeatureLaunchAction.OPEN_STUDIO_BIO_PREVIEW),
        FeatureCatalogEntry(124, "İçerik Stüdyosu", "9'lu Grid (Vitrin) Planlayıcı", "Sıfır izinli Fotoğraf Seçici ile 3×3 düzen testi", false, FeatureLaunchAction.OPEN_STUDIO_GRID),
        FeatureCatalogEntry(125, "İçerik Stüdyosu", "Grid Fotoğraf Yer Değiştirme", "Görsellerin sırasını dokunarak değiştirin", false, FeatureLaunchAction.OPEN_STUDIO_GRID),
        FeatureCatalogEntry(126, "İçerik Stüdyosu", "Yerel Küçük Resim Önbelleği", "Grid önizlemeleri uygulama kapansa da kaybolmaz", false, FeatureLaunchAction.OPEN_STUDIO_GRID),
        FeatureCatalogEntry(127, "İçerik Stüdyosu", "Kişisel Hashtag Klasörleri", "Etiket setlerinizi kategorize edip saklayın", false, FeatureLaunchAction.OPEN_STUDIO_FOLDERS),
        FeatureCatalogEntry(128, "İçerik Stüdyosu", "Hashtag Rotasyon Karıştırıcı", "Her gönderide farklı sıralama ile spam riskini azaltır", false, FeatureLaunchAction.OPEN_STUDIO_FOLDERS),
        FeatureCatalogEntry(129, "İçerik Stüdyosu", "Haftalık İçerik Takvimi", "Gönderi, Reels, Hikaye ve Kaydırmalı planlayıcı", false, FeatureLaunchAction.OPEN_PLANNER),
        FeatureCatalogEntry(130, "İçerik Stüdyosu", "Günlük Paylaşım Hatırlatıcısı", "Seçilen saatte yerel bildirim uyarısı", false, FeatureLaunchAction.OPEN_PLANNER),
        FeatureCatalogEntry(131, "Dışa Aktarım & Yedek", "JSON Yedekten Geri Yükleme", "Önceki tam yedeği tek dokunuşla geri alır", false, FeatureLaunchAction.IMPORT_BACKUP_JSON),
        FeatureCatalogEntry(132, "Analitik & Rapor", "Görsel PNG Rapor Kartı Paylaş", "1080×1350 yüksek çözünürlüklü özet kartı", true, FeatureLaunchAction.SHARE_REPORT_CARD, ProFeatureKey.WIDGET_REPORT),
        FeatureCatalogEntry(133, "Tema & Kişiselleştirme", "Ana Ekran Widget'ı (Canlı)", "Beğeni, takip, skor ve takip etmeyen özeti", true, FeatureLaunchAction.REFRESH_WIDGET, ProFeatureKey.WIDGET_REPORT),
        FeatureCatalogEntry(134, "Güvenlik & Kurallar", "Biyometrik Uygulama Kilidi", "Parmak izi veya yüz tanıma ile koruma", true, FeatureLaunchAction.OPEN_SECURITY_LOCK, ProFeatureKey.APP_LOCK),
        FeatureCatalogEntry(135, "Güvenlik & Kurallar", "4 Haneli PIN Koruması (SHA-256)", "Biyometri olmayan cihazlar için güvenli yedek kilit", true, FeatureLaunchAction.OPEN_SECURITY_LOCK, ProFeatureKey.APP_LOCK),
        FeatureCatalogEntry(136, "Güvenlik & Kurallar", "Arka Plana Geçince Otomatik Kilit", "Uygulama gizlendiğinde tekrar doğrulama ister", true, FeatureLaunchAction.OPEN_SECURITY_LOCK, ProFeatureKey.APP_LOCK),
        FeatureCatalogEntry(137, "Analitik & Rapor", "9'lu Başarım & Rozet Sistemi", "Gerçek kullanım verilerinden hesaplanan rozetler", false, FeatureLaunchAction.OPEN_ANALYTICS_HUB),
        FeatureCatalogEntry(138, "Tema & Kişiselleştirme", "Türkçe / English Dil Seçimi", "Yeniden başlatmadan anlık dil geçişi", false, FeatureLaunchAction.TOGGLE_LANGUAGE),
        FeatureCatalogEntry(139, "Google Play & Gizlilik", "Zero-Permission Photo Picker", "Geniş galeri izni istemeden güvenli görsel seçimi", false, FeatureLaunchAction.OPEN_STUDIO_GRID),
        FeatureCatalogEntry(140, "Google Play & Gizlilik", "Exact Alarm Olmadan Hatırlatıcı", "Play politikasına tam uyumlu AlarmManager planlaması", false, FeatureLaunchAction.OPEN_PLANNER),

        // 10. v4.0 HD Medya İndirici, Modern Otomasyon & Üretici Araçları (141-180)
        FeatureCatalogEntry(141, "Medya İndirici", "HD Fotoğraf İndirme (MediaStore)", "Sıfır depolama izniyle yüksek çözünürlüklü görsel kaydı", false, FeatureLaunchAction.OPEN_MEDIA),
        FeatureCatalogEntry(142, "Medya İndirici", "HD Video & Reels İndirme", "MP4/WebM videoları doğrudan Movies/TakipAnaliz klasörüne kaydeder", false, FeatureLaunchAction.OPEN_MEDIA),
        FeatureCatalogEntry(143, "Medya İndirici", "Tek Dokunuş WebView Medya Yakalayıcı", "Açık gönderi, hikaye veya Reels üzerindeki tüm medyaları listeler", false, FeatureLaunchAction.CAPTURE_MEDIA),
        FeatureCatalogEntry(144, "Medya İndirici", "Carousel (Çoklu Gönderi) Toplu Seçim", "Bir gönderideki birden fazla görseli tek seferde indirin", false, FeatureLaunchAction.CAPTURE_MEDIA),
        FeatureCatalogEntry(145, "Medya İndirici", "Video Kapak Görseli (Poster) Yakalama", "Reels ve videoların kapak fotoğrafını ayrı kaydedin", false, FeatureLaunchAction.CAPTURE_MEDIA),
        FeatureCatalogEntry(146, "Medya İndirici", "Doğrudan URL Medya İndirici", "Panodan yapıştırılan https:// fotoğraf/video linklerini indirir", false, FeatureLaunchAction.OPEN_MEDIA),
        FeatureCatalogEntry(147, "Medya İndirici", "Instagram Linkini Tarayıcıda Aç", "Gönderi veya Reels linkini tek tıkla yakalamaya hazır açar", false, FeatureLaunchAction.OPEN_MEDIA),
        FeatureCatalogEntry(148, "Medya İndirici", "İndirilenler Arşivi (Vault)", "Tüm kayıtlı fotoğraf ve videoların yerel geçmişi", false, FeatureLaunchAction.OPEN_MEDIA),
        FeatureCatalogEntry(149, "Medya İndirici", "Fotoğraf / Video Arşiv Filtresi", "Arşivi medya türüne göre anında filtreleme", false, FeatureLaunchAction.OPEN_MEDIA),
        FeatureCatalogEntry(150, "Medya İndirici", "Toplam Depolama Boyut Sayacı", "İndirilen medyaların MB/KB özetini gösterir", false, FeatureLaunchAction.OPEN_MEDIA),
        FeatureCatalogEntry(151, "Medya İndirici", "Canlı İndirme İlerleme Çubuğu", "Yüzdelik aktarım ve güvenlik boyut limiti (80 MB)", false, FeatureLaunchAction.OPEN_MEDIA),
        FeatureCatalogEntry(152, "Medya İndirici", "Arşivden Tek Dokunuş Paylaş & Aç", "Galeri görüntüleyici veya WhatsApp/DM paylaşımı", false, FeatureLaunchAction.OPEN_MEDIA),
        FeatureCatalogEntry(153, "Otomasyon", "Modern Çift Halkalı Kokpit", "Günlük ve oturum ilerlemesini iç içe canlı halkada gösterir", false, FeatureLaunchAction.OPEN_AUTOMATION),
        FeatureCatalogEntry(154, "Otomasyon", "Canlı İşlem Hızı (İşlem / Dakika)", "Oturum boyunca gerçek zamanlı hız ölçümü", false, FeatureLaunchAction.OPEN_AUTOMATION),
        FeatureCatalogEntry(155, "Otomasyon", "Tahmini Bitiş Süresi (ETA)", "Oturumun bitmesine kalan süreyi dinamik hesaplar", false, FeatureLaunchAction.OPEN_AUTOMATION),
        FeatureCatalogEntry(156, "Otomasyon", "Oturum Kronometresi", "Aktif çalışmanın geçen süresini saniye saniye gösterir", false, FeatureLaunchAction.OPEN_AUTOMATION),
        FeatureCatalogEntry(157, "Otomasyon", "Canlı Nabız Durum Göstergesi", "Çalışıyor / Mola / Duraklatıldı / Limit görsel sinyali", false, FeatureLaunchAction.OPEN_AUTOMATION),
        FeatureCatalogEntry(158, "Otomasyon", "Reels İzle & Otomatik Beğen (Pro)", "Dikey Reels akışında izleyip doğal beğeni yapar", true, FeatureLaunchAction.OPEN_AUTOMATION_REELS, ProFeatureKey.REELS_EXPLORE_AUTO),
        FeatureCatalogEntry(159, "Otomasyon", "Keşfet / Hashtag Beğenici (Pro)", "Hedef #etiket altındaki gönderileri otomatik işler", true, FeatureLaunchAction.OPEN_AUTOMATION_EXPLORE, ProFeatureKey.REELS_EXPLORE_AUTO),
        FeatureCatalogEntry(160, "Otomasyon", "İzleme Bekleme Süresi (Dwell Time)", "Beğenmeden önce 1–12 sn doğal izleme ayarı", false, FeatureLaunchAction.OPEN_AUTOMATION),
        FeatureCatalogEntry(161, "Otomasyon", "Doğal Beğenme Olasılığı (%)", "Bazı içerikleri bilerek pas geçip insan gibi davranır", false, FeatureLaunchAction.OPEN_AUTOMATION),
        FeatureCatalogEntry(162, "Otomasyon", "Hızlı Görev Şablon Çubuğu", "Kayıtlı şablonları otomasyon ekranında tek tık uygular", false, FeatureLaunchAction.OPEN_AUTOMATION),
        FeatureCatalogEntry(163, "Otomasyon", "Filtrelenebilir İşlem Günlüğü", "Tümü / Beğeni / Takip / Atlanan / Uyarı hızlı filtreleri", false, FeatureLaunchAction.OPEN_AUTOMATION),
        FeatureCatalogEntry(164, "Otomasyon", "Otomatik 4'lü Aksiyon Dağılımı", "Gönderi, Hikaye, Takip ve Atlanan tek satırda", false, FeatureLaunchAction.OPEN_AUTOMATION),
        FeatureCatalogEntry(165, "İçerik Stüdyosu", "En-Boy Oranı Rehberi (1:1–16:9)", "Doğru Instagram piksel boyutlarıyla önizleme", false, FeatureLaunchAction.OPEN_STUDIO_RATIO),
        FeatureCatalogEntry(166, "İçerik Stüdyosu", "Reels Güvenli Alan (Safe-Zone) Maskesi", "Butonların yazılarınızı kapatmasını önler", false, FeatureLaunchAction.OPEN_STUDIO_RATIO),
        FeatureCatalogEntry(167, "İçerik Stüdyosu", "3×3 Kompozisyon Kılavuzu", "Üçler kuralı çizgilerini açıp kapatın", false, FeatureLaunchAction.OPEN_STUDIO_RATIO),
        FeatureCatalogEntry(168, "İçerik Stüdyosu", "Çekiliş & Yorum Seçici", "Katılımcı listesinden adil ve rastgele kazanan seçer", false, FeatureLaunchAction.OPEN_STUDIO_GIVEAWAY),
        FeatureCatalogEntry(169, "İçerik Stüdyosu", "Çift Katılımcı Otomatik Temizleme", "Aynı hesabı çekilişte tek hak sayar", false, FeatureLaunchAction.OPEN_STUDIO_GIVEAWAY),
        FeatureCatalogEntry(170, "İçerik Stüdyosu", "Asıl & Yedek Talihli Belirleme", "10 asıl ve 10 yedeğe kadar anında seçim", false, FeatureLaunchAction.OPEN_STUDIO_GIVEAWAY),
        FeatureCatalogEntry(171, "İçerik Stüdyosu", "Çekiliş Sonucunu Tek Tık Kopyala", "Hikaye/gönderide paylaşmaya hazır özet metin", false, FeatureLaunchAction.OPEN_STUDIO_GIVEAWAY),
        FeatureCatalogEntry(172, "İçerik Stüdyosu", "Akıllı Açıklama Karakter/Kelime Sayacı", "2200 karakter, kelime, #etiket ve @bahsetme ölçümü", false, FeatureLaunchAction.OPEN_STUDIO_CAPTION),
        FeatureCatalogEntry(173, "İçerik Stüdyosu", "BÜYÜK / küçük Harf Dönüştürücü", "Türkçe karakter uyumlu hızlı metin dönüşümü", false, FeatureLaunchAction.OPEN_STUDIO_CAPTION),
        FeatureCatalogEntry(174, "İçerik Stüdyosu", "Hashtag Otomatik Temizleyici", "Açıklamadan tüm etiketleri tek tık kaldırır", false, FeatureLaunchAction.OPEN_STUDIO_CAPTION),
        FeatureCatalogEntry(175, "İçerik Stüdyosu", "Görünmez Satır Boşluğu Koruyucu", "Instagram'ın satırları birleştirmesini önler", false, FeatureLaunchAction.OPEN_STUDIO_CAPTION),
        FeatureCatalogEntry(176, "İçerik Stüdyosu", "Hazır Etkileşim CTA Bankası", "Kaydet, paylaş ve yorum çağrısı ekleme", false, FeatureLaunchAction.OPEN_STUDIO_CAPTION),
        FeatureCatalogEntry(177, "İçerik Stüdyosu", "Hızlı İçerik & Hook Notları", "Fikir, Reels kancası ve iş birliği not defteri", false, FeatureLaunchAction.OPEN_PLANNER_NOTES),
        FeatureCatalogEntry(178, "İçerik Stüdyosu", "Not Sabitleme (Pin) & Kategoriler", "Önemli fikirleri listenin en üstünde tutun", false, FeatureLaunchAction.OPEN_PLANNER_NOTES),
        FeatureCatalogEntry(179, "Google Play & Gizlilik", "MediaStore Zero-Permission Kayıt", "READ_MEDIA_IMAGES/VIDEO olmadan galeriye kaydetme", false, FeatureLaunchAction.OPEN_MEDIA),
        FeatureCatalogEntry(180, "Google Play & Gizlilik", "Güvenlik Skoru İnsanlaştırma Bonusu", "İzleme süresi ve doğal atlama skora etki eder", false, FeatureLaunchAction.OPEN_AUTOMATION),

        // 11. v5.0 Google Play Tarzı Takipçi Yöneticisi & Free/Pro Ayrımı (181-205)
        FeatureCatalogEntry(181, "Tarama & Takipçi", "Geri Takip Oranı (%) Göstergesi", "Takip ettiğiniz hesapların yüzde kaçının geri döndüğünü ölçer", false, FeatureLaunchAction.OPEN_RESULTS_UNFOLLOWERS),
        FeatureCatalogEntry(182, "Tarama & Takipçi", "Sıralı Güvenli Bırakma Kuyruğu", "10 hesaba kadar adım adım inceleyip güvenle çıkarın", false, FeatureLaunchAction.OPEN_RESULTS_QUEUE),
        FeatureCatalogEntry(183, "Tarama & Takipçi", "Sınırsız Bırakma Kuyruğu (Pro)", "10 üzeri tüm takip etmeyenleri tek kuyrukta yönetin", true, FeatureLaunchAction.OPEN_RESULTS_QUEUE, ProFeatureKey.UNFOLLOW_QUEUE),
        FeatureCatalogEntry(184, "Tarama & Takipçi", "Günlük Güvenli Bırakma Sayacı", "Hesap sağlığı için günlük 20 bırakma hedefini izler", false, FeatureLaunchAction.OPEN_RESULTS_UNFOLLOWERS),
        FeatureCatalogEntry(185, "Tarama & Takipçi", "Genişletilmiş Bırakma Limiti (60/gün)", "Pro ile günlük güvenli bırakma hedefini 60'a yükseltin", true, FeatureLaunchAction.OPEN_RESULTS_UNFOLLOWERS, ProFeatureKey.UNFOLLOW_QUEUE),
        FeatureCatalogEntry(186, "Tarama & Takipçi", "Bırakıldı ✓ İşaretleme & Geri Al", "İlgilendiğiniz hesapları işaretleyip durumu kalıcı saklar", false, FeatureLaunchAction.OPEN_RESULTS_UNFOLLOWERS),
        FeatureCatalogEntry(187, "Tarama & Takipçi", "Bırakılanları Gizle Filtresi", "Sadece henüz işlem yapmadığınız hesaplara odaklanın", false, FeatureLaunchAction.OPEN_RESULTS_UNFOLLOWERS),
        FeatureCatalogEntry(188, "Tarama & Takipçi", "Kişisel Hesap Notu & Etiketleme", "Arkadaş, Marka, Müşteri veya özel not ekleyin", false, FeatureLaunchAction.OPEN_RESULTS),
        FeatureCatalogEntry(189, "Tarama & Takipçi", "A → Z ve Z → A Alfabetik Sıralama", "Takip listelerini tek dokunuşla sıralayın", false, FeatureLaunchAction.OPEN_RESULTS),
        FeatureCatalogEntry(190, "Tarama & Takipçi", "En Yeni / En Eski Tarih Sıralaması", "Zaman damgasına göre en eski veya yeni bağlantıları görün", false, FeatureLaunchAction.OPEN_RESULTS),
        FeatureCatalogEntry(191, "Tarama & Takipçi", "Filtreli Kullanıcı Adı Toplu Kopyala", "Ekrandaki tüm @kullanıcı adlarını tek tık panoya alır", false, FeatureLaunchAction.OPEN_RESULTS),
        FeatureCatalogEntry(192, "Tarama & Takipçi", "2×3 Etkileşimli Ana Ekran Özeti", "Takip etmeyen, hayran, karşılıklı ve korunan KPI kartları", false, FeatureLaunchAction.OPEN_SCANNER),
        FeatureCatalogEntry(193, "Tarama & Takipçi", "Tek Tık Hayranlar Listesi Açılış", "Sizi takip edip dönmediklerinize doğrudan gider", false, FeatureLaunchAction.OPEN_RESULTS_FANS),
        FeatureCatalogEntry(194, "Tarama & Takipçi", "Tek Tık Karşılıklı Takip Açılış", "Sadık bağlantılarınızı anında listeler", false, FeatureLaunchAction.OPEN_RESULTS_MUTUALS),
        FeatureCatalogEntry(195, "Tarama & Takipçi", "Günlük Bırakma Sayacını Sıfırla", "Yeni oturum için sayacı onaylı sıfırlama", false, FeatureLaunchAction.OPEN_RESULTS_UNFOLLOWERS),
        FeatureCatalogEntry(196, "Google Play & Gizlilik", "Ücretsiz vs Pro Karşılaştırma Tablosu", "Tüm plan farklarını yan yana şeffaf olarak inceleyin", false, FeatureLaunchAction.OPEN_PLAN_COMPARE),
        FeatureCatalogEntry(197, "Google Play & Gizlilik", "Ücretsiz / Pro Katalog Filtresi", "Özellikleri plan türüne göre anında ayırın", false, FeatureLaunchAction.OPEN_PLAN_COMPARE),
        FeatureCatalogEntry(198, "Google Play & Gizlilik", "Görünür ÜCRETSİZ / PRO Rozetleri", "Her özellik satırında net plan etiketi", false, FeatureLaunchAction.OPEN_PLAN_COMPARE),
        FeatureCatalogEntry(199, "Tema & Kişiselleştirme", "Ana Sayfa Hızlı TR / EN Anahtarı", "Üst çubuktan tek dokunuşla anlık dil geçişi", false, FeatureLaunchAction.TOGGLE_LANGUAGE),
        FeatureCatalogEntry(200, "Tema & Kişiselleştirme", "Aktif Profil & FREE/PRO Başlık Rozeti", "Hangi hesap ve planın aktif olduğunu anında görün", false, FeatureLaunchAction.OPEN_SETTINGS),
        FeatureCatalogEntry(201, "Tarama & Takipçi", "Kuyruktan Tek Tık Koru & Geç", "Takip etmeyen listeden çıkmadan beyaz listeye alın", false, FeatureLaunchAction.OPEN_RESULTS_QUEUE),
        FeatureCatalogEntry(202, "Tarama & Takipçi", "Kuyruktan Doğrudan Instagram Aç", "Profili resmi uygulamada açıp güvenle kontrol edin", false, FeatureLaunchAction.OPEN_RESULTS_QUEUE),
        FeatureCatalogEntry(203, "Analitik & Rapor", "Takipçi Sağlığı Özet Şeridi", "Geri takip %, yeni çıkan ve korunan sayısını tek kartta görün", false, FeatureLaunchAction.OPEN_RESULTS_UNFOLLOWERS),
        FeatureCatalogEntry(204, "Dışa Aktarım & Yedek", "Kuyruk Sonrası Güvenli Kayıt", "Bırakılan ve açılan tüm hesaplar yerel geçmişte tutulur", false, FeatureLaunchAction.OPEN_DIFF),
        FeatureCatalogEntry(205, "Google Play & Gizlilik", "Dürüst Plan & Önizleme Şeffaflığı", "Gerçek Google Play Faturalandırma + açık test modu", false, FeatureLaunchAction.OPEN_PAYWALL),

        // 12. v6.0 Ultra-Lüks Tasarım & Organik Takipçi Kazanma Paketi (206-235)
        FeatureCatalogEntry(206, "Takipçi Kazanma", "Takipçi Büyüme Stüdyosu Merkezi", "Organik takipçi kazanma, görevler ve kampanyalar tek panelde", false, FeatureLaunchAction.OPEN_GROWTH),
        FeatureCatalogEntry(207, "Takipçi Kazanma", "Hedef @Profil Büyüme Kampanyaları", "Rakip ve benzer hesap kitlelerini planlı hedefleyin", false, FeatureLaunchAction.OPEN_GROWTH),
        FeatureCatalogEntry(208, "Takipçi Kazanma", "Niş #Hashtag Keşfet Kampanyaları", "Sektörünüzdeki yüksek etkileşimli etiketleri yönetin", false, FeatureLaunchAction.OPEN_GROWTH),
        FeatureCatalogEntry(209, "Takipçi Kazanma", "Sınırsız Büyüme Kampanyası (Pro)", "2 üzeri çoklu @profil ve #etiket kampanyası oluşturun", true, FeatureLaunchAction.OPEN_GROWTH, ProFeatureKey.GROWTH_SUITE),
        FeatureCatalogEntry(210, "Takipçi Kazanma", "Kampanyadan Tek Tık Otomasyon", "Seçili @hedef veya #etiketi doğrudan otomasyonda başlatır", false, FeatureLaunchAction.OPEN_GROWTH),
        FeatureCatalogEntry(211, "Takipçi Kazanma", "Kampanya Günlük Hedef Kaydırıcısı", "Her kampanya için 5–45 arası güvenli limit belirleyin", false, FeatureLaunchAction.OPEN_GROWTH),
        FeatureCatalogEntry(212, "Takipçi Kazanma", "Kampanya Duraklat / Aktifleştir", "İstediğiniz kampanyayı silmeden bekletin", false, FeatureLaunchAction.OPEN_GROWTH),
        FeatureCatalogEntry(213, "Takipçi Kazanma", "Günlük 7'li Büyüme Görev Listesi", "Her gün yenilenen organik büyüme kontrol listesi", false, FeatureLaunchAction.OPEN_GROWTH),
        FeatureCatalogEntry(214, "Takipçi Kazanma", "Büyüme XP & İlerleme Çubuğu", "Tamamlanan görevlerle günlük performans takibi", false, FeatureLaunchAction.OPEN_GROWTH),
        FeatureCatalogEntry(215, "Takipçi Kazanma", "Takipçi Dönüşüm Hunisi Hesaplayıcı", "Ziyaret → takip dönüşümü ile haftalık/aylık tahmin", false, FeatureLaunchAction.OPEN_GROWTH),
        FeatureCatalogEntry(216, "Takipçi Kazanma", "Kilometre Taşı Gün Hesabı (1K–250K)", "Hedef takipçi sayısına kalan tahmini gün sayısı", false, FeatureLaunchAction.OPEN_GROWTH),
        FeatureCatalogEntry(217, "Takipçi Kazanma", "Ortak Reels (Collab) DM Şablonu", "Diğer üreticilerle çapraz büyüme mesajı", false, FeatureLaunchAction.OPEN_GROWTH),
        FeatureCatalogEntry(218, "Takipçi Kazanma", "Hikaye Takası (S4S) DM Şablonu", "Karşılıklı tanıtım için hazır davet metni", false, FeatureLaunchAction.OPEN_GROWTH),
        FeatureCatalogEntry(219, "Takipçi Kazanma", "Canlı Yayın / Konuk Davet Şablonu", "Ortak yayınla kitle paylaşımı için profesyonel metin", false, FeatureLaunchAction.OPEN_GROWTH),
        FeatureCatalogEntry(220, "Takipçi Kazanma", "VIP Marka Sponsorluk DM Şablonu", "Sponsorluk ve PR iş birlikleri için kurumsal teklif", true, FeatureLaunchAction.OPEN_GROWTH, ProFeatureKey.GROWTH_SUITE),
        FeatureCatalogEntry(221, "Takipçi Kazanma", "Yeni Takipçi Karşılama Şablonu", "Yeni takipçiyi sadık topluluğa çeviren DM metni", true, FeatureLaunchAction.OPEN_GROWTH, ProFeatureKey.GROWTH_SUITE),
        FeatureCatalogEntry(222, "Takipçi Kazanma", "Çekiliş Ortaklığı Davet Şablonu", "Ortak çekilişle hızlı organik takipçi erişimi", true, FeatureLaunchAction.OPEN_GROWTH, ProFeatureKey.GROWTH_SUITE),
        FeatureCatalogEntry(223, "Takipçi Kazanma", "Güvenli Büyüme Altın Kuralları", "Spam riskini sıfırlayan 5 altın organik büyüme kuralı", false, FeatureLaunchAction.OPEN_GROWTH),
        FeatureCatalogEntry(224, "Takipçi Kazanma", "Çift Modlu Ana Ekran Geçişi", "Tek dokunuşla Çıkarma ↔ Kazanma panelleri arası geçiş", false, FeatureLaunchAction.OPEN_SCANNER),
        FeatureCatalogEntry(225, "Takipçi Kazanma", "Reels Keşfet Etkileşim Kısayolu", "Kazanma panelinden doğrudan Reels otomasyonuna geçiş", true, FeatureLaunchAction.OPEN_AUTOMATION_REELS, ProFeatureKey.REELS_EXPLORE_AUTO),
        FeatureCatalogEntry(226, "Takipçi Kazanma", "Hashtag Beğeni Etkileşim Kısayolu", "Kazanma panelinden keşfet etiket beğenisine geçiş", true, FeatureLaunchAction.OPEN_AUTOMATION_EXPLORE, ProFeatureKey.REELS_EXPLORE_AUTO),
        FeatureCatalogEntry(227, "Tema & Kişiselleştirme", "Altın Obsidyen Lüks Tema (Pro)", "Siyah & şampanya altını ultra lüks VIP görünüm", true, FeatureLaunchAction.OPEN_SETTINGS, ProFeatureKey.PREMIUM_PALETTES),
        FeatureCatalogEntry(228, "Tema & Kişiselleştirme", "Cam Çerçeveli Lüks Üst Panel", "Ana ekranda elmas emblem ve canlı oturum rozetli başlık", false, FeatureLaunchAction.OPEN_SCANNER),
        FeatureCatalogEntry(229, "Tema & Kişiselleştirme", "Modern WebView Komut Çubuğu", "TA monogramlı üst bar ve buzlu hızlı işlem çubuğu", false, FeatureLaunchAction.OPEN_SCANNER),
        FeatureCatalogEntry(230, "Tema & Kişiselleştirme", "VIP PRO / FREE Başlık Rozeti", "Aktif üyelik durumunu üst panelde şık şekilde gösterir", false, FeatureLaunchAction.OPEN_PAYWALL),
        FeatureCatalogEntry(231, "Takipçi Kazanma", "Zirve Saat İçerik Stratejisi Bağlantısı", "Isı haritasından en verimli paylaşım saatini yakala", true, FeatureLaunchAction.OPEN_ANALYTICS_HUB, ProFeatureKey.ADVANCED_ANALYTICS),
        FeatureCatalogEntry(232, "Takipçi Kazanma", "Bio Dönüşüm Testi Kısayolu", "Profil ziyaretçisini takipçiye çeviren canlı bio önizleme", false, FeatureLaunchAction.OPEN_STUDIO_BIO_PREVIEW),
        FeatureCatalogEntry(233, "Takipçi Kazanma", "9'lu Vitrin Estetik Düzeni", "Yeni ziyaretçilerde güven oluşturan 3×3 grid planlayıcı", false, FeatureLaunchAction.OPEN_STUDIO_GRID),
        FeatureCatalogEntry(234, "Takipçi Kazanma", "Etkileşimli Çekiliş Büyüme Aracı", "Adil çekiliş ile yorum ve paylaşım artışını ölç", false, FeatureLaunchAction.OPEN_STUDIO_GIVEAWAY),
        FeatureCatalogEntry(235, "Google Play & Gizlilik", "Botsuz & Şifresiz Organik Büyüme", "Takipçi havuzu/bot olmadan %100 Play uyumlu mimari", false, FeatureLaunchAction.OPEN_DATA_SAFETY),

        // 13. v7.0 HD Medya İndirici Motoru v2 & Arşiv Uzman Araçları (236-255)
        FeatureCatalogEntry(236, "Medya İndirici", "Shortcode → Media ID API Çözücü", "Gönderi, Reels ve hikaye linklerinden gerçek HD kaynak çeker", false, FeatureLaunchAction.OPEN_MEDIA),
        FeatureCatalogEntry(237, "Medya İndirici", "Blob Video Bypass Motoru", "Şifreli blob akışları yerine doğrudan ilerleyici MP4 bulur", false, FeatureLaunchAction.OPEN_MEDIA),
        FeatureCatalogEntry(238, "Medya İndirici", "Çoklu Karusel Slayt Yakalama", "Tek gönderideki tüm fotoğraf ve video slaytlarını listeler", false, FeatureLaunchAction.OPEN_MEDIA),
        FeatureCatalogEntry(239, "Medya İndirici", "Gömülü JSON & Ağ Kaynak Tarayıcı", "API sınırlamalarında bile sayfa içinden MP4 kaynağı yakalar", false, FeatureLaunchAction.OPEN_MEDIA),
        FeatureCatalogEntry(240, "Medya İndirici", "Otomatik Link Aç & Yakala", "Yapıştırılan Reels/gönderi linki yüklenince medyayı otomatik açar", false, FeatureLaunchAction.OPEN_MEDIA),
        FeatureCatalogEntry(241, "Medya İndirici", "Akıllı Pano Bağlantı Algılayıcı", "Panodaki https:// linklerini tek dokunuşla yapıştırmayı önerir", false, FeatureLaunchAction.OPEN_MEDIA),
        FeatureCatalogEntry(242, "Medya İndirici", "Takip Kodu (?igsh / ?utm) Temizleyici", "Instagram bağlantılarındaki gereksiz izleme parametrelerini siler", false, FeatureLaunchAction.OPEN_MEDIA),
        FeatureCatalogEntry(243, "Medya İndirici", "Yönlendirme-Güvenli Çerez Motoru", "Çoklu CDN yönlendirmelerinde oturum çerezini güvenle yönetir", false, FeatureLaunchAction.OPEN_MEDIA),
        FeatureCatalogEntry(244, "Medya İndirici", "HTML Giriş Duvarı & 0-Bayt Koruması", "Bozuk veya giriş sayfası yanıtlarını galeriye kaydetmeden engeller", false, FeatureLaunchAction.OPEN_MEDIA),
        FeatureCatalogEntry(245, "Medya İndirici", "Magic-Byte Dosya Format Algılama", "JPEG/PNG/WebP/MP4/WebM uzantısını dosya içeriğinden doğrular", false, FeatureLaunchAction.OPEN_MEDIA),
        FeatureCatalogEntry(246, "Medya İndirici", "Video Kapak (Poster) Önizleme", "Yakalanan ve arşivlenen videolarda yüksek çözünürlüklü kapak gösterir", false, FeatureLaunchAction.OPEN_MEDIA),
        FeatureCatalogEntry(247, "Medya İndirici", "Çözünürlük & Kaynak Rozetleri", "Her medya kartında API HD / GQL / Ağ kaynağı ve boyut bilgisi", false, FeatureLaunchAction.OPEN_MEDIA),
        FeatureCatalogEntry(248, "Medya İndirici", "Hata Nedeni & Tekrar Dene Akışı", "Başarısız indirmelerde net sebep ve tek tıkla yeniden deneme", false, FeatureLaunchAction.OPEN_MEDIA),
        FeatureCatalogEntry(249, "Medya İndirici", "Arşiv İçi Dosya & @Hesap Arama", "İndirilenler kasasında anlık metin filtreleme", false, FeatureLaunchAction.OPEN_MEDIA),
        FeatureCatalogEntry(250, "Medya İndirici", "Arşiv Sıralama (Yeni / Boyut / Ad)", "Kayıtlı fotoğraf ve videoları 3 farklı kritere göre sırala", false, FeatureLaunchAction.OPEN_MEDIA),
        FeatureCatalogEntry(251, "Medya İndirici", "Eksik / Silinmiş Dosya Temizleyici", "Galeriden silinen kayıtları tarayıp arşivden otomatik kaldırır", false, FeatureLaunchAction.OPEN_MEDIA),
        FeatureCatalogEntry(252, "Medya İndirici", "Arşivden Kaynak Linki Kopyala", "İndirilen herhangi bir medyanın orijinal URL'sini tek tıkla kopyala", false, FeatureLaunchAction.OPEN_MEDIA),
        FeatureCatalogEntry(253, "Medya İndirici", "Tüm Arşivi Güvenli Temizleme", "Onay pencereli toplu medya kasası sıfırlama", false, FeatureLaunchAction.OPEN_MEDIA),
        FeatureCatalogEntry(254, "Medya İndirici", "Canlı Oturum & İzin Sağlığı Şeridi", "Instagram oturum durumu ve izinsiz MediaStore bilgisini gösterir", false, FeatureLaunchAction.OPEN_MEDIA),
        FeatureCatalogEntry(255, "Medya İndirici", "Kalıcı API 24-28 Depolama Yolu", "Eski Android sürümlerinde önbellek silinse de kaybolmayan kayıt", false, FeatureLaunchAction.OPEN_MEDIA)
    )

    val entries: List<FeatureCatalogEntry> by lazy(LazyThreadSafetyMode.NONE) {
        baseEntries + FeatureCatalogV8Data.entries
    }

    val freeCount: Int by lazy(LazyThreadSafetyMode.NONE) {
        entries.count { !it.isPro }
    }

    val proCount: Int by lazy(LazyThreadSafetyMode.NONE) {
        entries.count { it.isPro }
    }

    /**
     * Precomputed lowercase Turkish search tokens for zero-allocation filtering across 360+ features.
     */
    private val searchIndex: Map<Int, String> by lazy(LazyThreadSafetyMode.NONE) {
        val tr = java.util.Locale.forLanguageTag("tr-TR")
        entries.associate { e ->
            e.id to "${e.title} ${e.description} ${e.category}".lowercase(tr)
        }
    }

    fun filterFast(query: String, category: String, tier: String): List<FeatureCatalogEntry> {
        val q = query.trim().lowercase(java.util.Locale.forLanguageTag("tr-TR"))
        return entries.filter { entry ->
            (category == "Tümü" || entry.category == category) &&
                when (tier) {
                    "Ücretsiz" -> !entry.isPro
                    "Pro" -> entry.isPro
                    else -> true
                } &&
                (q.isEmpty() || searchIndex[entry.id]?.contains(q) == true)
        }
    }
}
