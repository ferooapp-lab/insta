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
    TOGGLE_THEME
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
        "Tarama & Takipçi",
        "Otomasyon",
        "Güvenlik & Kurallar",
        "Analitik & Rapor",
        "İçerik Stüdyosu",
        "Dışa Aktarım & Yedek",
        "Tema & Kişiselleştirme",
        "Google Play & Gizlilik"
    )

    val entries: List<FeatureCatalogEntry> = listOf(
        // 1. Tarama & Takipçi (15)
        FeatureCatalogEntry(1, "Tarama & Takipçi", "Canlı Takip Etmeyenler Tarayıcısı", "Instagram web oturumu ile geri takip etmeyenleri tespit eder", false, FeatureLaunchAction.OPEN_SCANNER),
        FeatureCatalogEntry(2, "Tarama & Takipçi", "Tek Dokunuşla Panel Enjeksiyonu", "Takip Etmeyenler v2.5.2 arayüzünü otomatik açar", false, FeatureLaunchAction.OPEN_SCANNER),
        FeatureCatalogEntry(3, "Tarama & Takipçi", "Tarama Geçmişi Kayıtları", "Her canlı tarama Room veritabanında saklanır", false, FeatureLaunchAction.OPEN_RESULTS),
        FeatureCatalogEntry(4, "Tarama & Takipçi", "Yeni Takip Etmeyen Rozeti", "Önceki taramayla karşılaştırıp farkı gösterir", false, FeatureLaunchAction.OPEN_RESULTS),
        FeatureCatalogEntry(5, "Tarama & Takipçi", "Anlık Kullanıcı Adı Arama", "Sonuç listesinde canlı filtreleme", false, FeatureLaunchAction.OPEN_RESULTS),
        FeatureCatalogEntry(6, "Tarama & Takipçi", "Takip Etmeyenler Filtresi", "Sadece geri takip etmeyenleri listeler", false, FeatureLaunchAction.OPEN_RESULTS),
        FeatureCatalogEntry(7, "Tarama & Takipçi", "Hayranlar (Fans) Filtresi", "Sizi takip edip takip etmediklerinizi gösterir", false, FeatureLaunchAction.OPEN_RESULTS),
        FeatureCatalogEntry(8, "Tarama & Takipçi", "Karşılıklı Takip Filtresi", "Karşılıklı bağlantıları listeler", false, FeatureLaunchAction.OPEN_RESULTS),
        FeatureCatalogEntry(9, "Tarama & Takipçi", "Beyaz Liste (Koruma) Filtresi", "Takipten çıkarılmayacak hesapları gruplar", false, FeatureLaunchAction.OPEN_RESULTS),
        FeatureCatalogEntry(10, "Tarama & Takipçi", "Tek Dokunuşla Beyaz Liste Kalkanı", "Her satırdan anında koruma açıp kapatma", false, FeatureLaunchAction.OPEN_RESULTS),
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
        FeatureCatalogEntry(108, "Google Play & Gizlilik", "Uygulama Sürüm & Destek Merkezi", "v2.0.0 Pro bilgi, paylaşım ve e-posta desteği", false, FeatureLaunchAction.OPEN_SETTINGS)
    )
}
