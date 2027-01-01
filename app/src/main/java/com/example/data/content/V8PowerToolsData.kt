package com.example.data.content

import com.example.data.model.PowerChecklistItem
import com.example.data.model.PowerTemplateItem
import com.example.data.model.PowerToolTab

/**
 * Curated v8.0 Power Toolkit dataset: 90 interactive copyable templates & checkable audits
 * (20 Reels Hooks + 15 CTAs + 15 DM/Comment Replies + 15 Story Ideas + 10 Carousel Titles + 15 Health Checks).
 */
object V8PowerToolsData {

    val reelsHooks: List<PowerTemplateItem> = listOf(
        PowerTemplateItem("hk_1", PowerToolTab.HOOKS, "Hata Uyarısı", "Çoğu kişinin yaptığı bu 1 hata erişimini %70 düşürüyor…", "Viral"),
        PowerTemplateItem("hk_2", PowerToolTab.HOOKS, "Gizli Ayar", "Kimse söylemiyor ama bu 3 ayar keşfeti açıyor:", "Keşfet"),
        PowerTemplateItem("hk_3", PowerToolTab.HOOKS, "Zaman Kazandıran", "Bunu 1 yıl önce bilseydim saatlerim boşa gitmezdi:", "Pratik"),
        PowerTemplateItem("hk_4", PowerToolTab.HOOKS, "Önce / Sonra", "Sadece 14 günde profilimde neyin değiştiğini izle:", "Dönüşüm"),
        PowerTemplateItem("hk_5", PowerToolTab.HOOKS, "Karşılaştırma", "Amatör vs Profesyonel: Aradaki tek fark 3 saniye.", "Eğitim"),
        PowerTemplateItem("hk_6", PowerToolTab.HOOKS, "Sert Gerçek", "Eğer hâlâ bunu yapıyorsan takipçi kazanamaman normal:", "Dikkat"),
        PowerTemplateItem("hk_7", PowerToolTab.HOOKS, "Liste Kancası", "Kaydetmeden geçme: Ücretsiz ama altın değerinde 5 araç.", "Kaydet"),
        PowerTemplateItem("hk_8", PowerToolTab.HOOKS, "Soru Kancası", "Tek bir Reels ile 10.000 yeni kişiye ulaşmak ister misin?", "Etkileşim"),
        PowerTemplateItem("hk_9", PowerToolTab.HOOKS, "Dur! Kancası", "Kaydırmayı durdur — bu ekran görüntüsü işine yarayacak.", "Durdur"),
        PowerTemplateItem("hk_10", PowerToolTab.HOOKS, "Sır Açıklama", "Büyük hesapların asla anlatmadığı etkileşim formülü:", "Strateji"),
        PowerTemplateItem("hk_11", PowerToolTab.HOOKS, "Deney", "30 gün boyunca her gün aynı saatte paylaştım, sonuç şaşırttı:", "Deney"),
        PowerTemplateItem("hk_12", PowerToolTab.HOOKS, "Hızlı Rehber", "30 saniyede sıfırdan profesyonel profil düzeni:", "Rehber"),
        PowerTemplateItem("hk_13", PowerToolTab.HOOKS, "Yanlış Bilinen", "Bu mit yüzünden hâlâ yanlış saatte paylaşım yapıyorsun.", "Mit"),
        PowerTemplateItem("hk_14", PowerToolTab.HOOKS, "Kanıtlı Başlangıç", "İşte tam olarak kullandığım 3 adımlı şablon:", "Şablon"),
        PowerTemplateItem("hk_15", PowerToolTab.HOOKS, "FOMO Kancası", "Herkes buna geçmeden önce ilk uygulayanlardan ol:", "Trend"),
        PowerTemplateItem("hk_16", PowerToolTab.HOOKS, "Bütçe Dostu", "Sıfır bütçeyle daha profesyonel görünmenin 3 yolu:", "Değer"),
        PowerTemplateItem("hk_17", PowerToolTab.HOOKS, "İlk 3 Saniye", "İzleyicinin ilk 3 saniyede çıkmamasını sağlayan cümle:", "İzlenme"),
        PowerTemplateItem("hk_18", PowerToolTab.HOOKS, "Hikaye Açılışı", "Geçen hafta aldığım tek bir DM bütün stratejimi değiştirdi.", "Hikaye"),
        PowerTemplateItem("hk_19", PowerToolTab.HOOKS, "Checklist", "Paylaşmadan önce bu 4 maddeyi kontrol etmiyorsan bekle:", "Kontrol"),
        PowerTemplateItem("hk_20", PowerToolTab.HOOKS, "POV Açılışı", "POV: Algoritmayı sonunda çözdüğün o an.", "POV")
    )

    val ctaTemplates: List<PowerTemplateItem> = listOf(
        PowerTemplateItem("cta_1", PowerToolTab.CTA, "Kaydetme CTA", "Lazım olunca aramamak için şimdi kaydet! 🔖", "Kaydet"),
        PowerTemplateItem("cta_2", PowerToolTab.CTA, "DM Paylaşım CTA", "Bunu mutlaka görmesi gereken 1 arkadaşına gönder. 📩", "Paylaş"),
        PowerTemplateItem("cta_3", PowerToolTab.CTA, "Yorum Tetikleyici", "Sence 1 mi yoksa 2 mi? Yorumlara yaz, tartışalım 👇", "Yorum"),
        PowerTemplateItem("cta_4", PowerToolTab.CTA, "Anahtar Kelime", "Tam listeyi istiyorsan yorumlara “REHBER” yaz, atayım.", "DM"),
        PowerTemplateItem("cta_5", PowerToolTab.CTA, "Takip Daveti", "Her gün böyle net taktikler için takip etmeyi unutma ✨", "Takip"),
        PowerTemplateItem("cta_6", PowerToolTab.CTA, "Bölüm 2 Çağrısı", "Bölüm 2 gelsin diyorsan beğenip “EVET” bırak.", "Seri"),
        PowerTemplateItem("cta_7", PowerToolTab.CTA, "Profil Yönlendirme", "Tüm ücretsiz araçlar biyografimdeki bağlantıda.", "Bio"),
        PowerTemplateItem("cta_8", PowerToolTab.CTA, "Anket Bağlantısı", "Hikayede bunun detaylı oylamasını açtım, oy ver!", "Hikaye"),
        PowerTemplateItem("cta_9", PowerToolTab.CTA, "Kısa & Net", "Kaydet • Paylaş • Uygula ✅", "Hızlı"),
        PowerTemplateItem("cta_10", PowerToolTab.CTA, "Deneyim Sorusu", "Senin en iyi sonucun hangisi oldu? Paylaş:", "Topluluk"),
        PowerTemplateItem("cta_11", PowerToolTab.CTA, "Favori Numara", "En çok işine yarayan madde kaç numara? Yaz 👇", "Liste"),
        PowerTemplateItem("cta_12", PowerToolTab.CTA, "Hatırlatma", "Akşam tekrar bakmak için bu gönderiyi işaretle.", "Kaydet"),
        PowerTemplateItem("cta_13", PowerToolTab.CTA, "İş Birliği Çağrısı", "Ortak Reels fikrin varsa DM'den yazabilirsin.", "Collab"),
        PowerTemplateItem("cta_14", PowerToolTab.CTA, "Ağ Büyütme", "Yorumlarda kendi sayfanı 1 cümleyle tanıt!", "Ağ"),
        PowerTemplateItem("cta_15", PowerToolTab.CTA, "Soru Kutusu", "Aklına takılanı yaz, bir sonraki Reels'te cevaplayayım.", "Soru")
    )

    val replyTemplates: List<PowerTemplateItem> = listOf(
        PowerTemplateItem("rp_1", PowerToolTab.REPLIES, "Fiyat Sorusu", "Merhaba! Detayları ve paket seçeneklerini hemen DM üzerinden iletiyorum ✨", "Satış"),
        PowerTemplateItem("rp_2", PowerToolTab.REPLIES, "Link İsteyen", "Rica ederim! Bağlantıyı mesaj kutuna gönderdim, kontrol edebilirsin 🙌", "DM"),
        PowerTemplateItem("rp_3", PowerToolTab.REPLIES, "Teşekkür Yanıtı", "Güzel sözlerin için çok teşekkürler! Destek olmaya devam edeceğim 💙", "Topluluk"),
        PowerTemplateItem("rp_4", PowerToolTab.REPLIES, "Eleştiri Yanıtı", "Geri bildirimin için teşekkürler, farklı bir bakış açısı katmış oldun!", "Sakin"),
        PowerTemplateItem("rp_5", PowerToolTab.REPLIES, "İlk Takipçi DM", "Aramıza hoş geldin! En çok hangi konuda içerik görmek istersin?", "Karşılama"),
        PowerTemplateItem("rp_6", PowerToolTab.REPLIES, "Reels Kayıt Teşekkürü", "Kaydettiğin için teşekkürler! Uygularken takılırsan yazabilirsin.", "Destek"),
        PowerTemplateItem("rp_7", PowerToolTab.REPLIES, "Sponsorluk Yanıtı", "Merhaba, iş birliği teklifiniz için teşekkürler. Brief ve tarih paylaşır mısınız?", "PR"),
        PowerTemplateItem("rp_8", PowerToolTab.REPLIES, "Ortak Yayın Teklifi", "Harika olur! Bu hafta müsait olduğun 2 saat dilimini yazarsan planlayalım.", "Collab"),
        PowerTemplateItem("rp_9", PowerToolTab.REPLIES, "İçerik Önerisi", "Süper fikir! Bunu not aldım, önümüzdeki hafta hazırlamayı planlıyorum.", "İçerik"),
        PowerTemplateItem("rp_10", PowerToolTab.REPLIES, "Hızlı Cevap (Detay)", "Selam, konuyla ilgili kısa özeti hemen aşağıda paylaştım:", "Hızlı"),
        PowerTemplateItem("rp_11", PowerToolTab.REPLIES, "Hikaye Yanıtı", "Hikayeye verdiğin tepki çok mutlu etti, günün harika geçsin!", "Hikaye"),
        PowerTemplateItem("rp_12", PowerToolTab.REPLIES, "Tebrik Mesajı", "Tebrikler! İstikrarlı emeğin karşılığını alman çok güzel 🎉", "Ağ"),
        PowerTemplateItem("rp_13", PowerToolTab.REPLIES, "Hatırlatma DM", "Merhaba, geçen gün konuştuğumuz konuyla ilgili güncel durum nedir?", "Takip"),
        PowerTemplateItem("rp_14", PowerToolTab.REPLIES, "Hediye/Çekiliş Yanıtı", "Katılımın için bol şans! Sonuçları hikayede şeffaf şekilde açıklayacağız.", "Çekiliş"),
        PowerTemplateItem("rp_15", PowerToolTab.REPLIES, "Kapanış / İyi Akşamlar", "Yazdığın için teşekkürler, her zaman buradayım. İyi akşamlar! 🌟", "Kapanış")
    )

    val storyIdeas: List<PowerTemplateItem> = listOf(
        PowerTemplateItem("st_1", PowerToolTab.STORIES, "Sabah Anketi", "Anket: Bugün hangi içeriği görmek istersin? (A: İpucu / B: Sahne Arkası)", "Anket"),
        PowerTemplateItem("st_2", PowerToolTab.STORIES, "Doğru / Yanlış Quiz", "Quiz çıkartmasıyla sektöründeki en yaygın 1 miti test et.", "Quiz"),
        PowerTemplateItem("st_3", PowerToolTab.STORIES, "Emoji Kaydırıcı", "“Bu ipucuna ihtiyacın var mı?” — 🔥 kaydırıcı çıkartması ekle.", "Etkileşim"),
        PowerTemplateItem("st_4", PowerToolTab.STORIES, "Soru Kutusu", "“Profilini 1 cümlede incelememi ister misin? @hesabını bırak.”", "Soru"),
        PowerTemplateItem("st_5", PowerToolTab.STORIES, "Günün Aracı", "Sık kullandığın 1 ücretsiz aracı ekran görüntüsüyle öner.", "Değer"),
        PowerTemplateItem("st_6", PowerToolTab.STORIES, "Sahne Arkası", "İçerik hazırlarken 5 saniyelik doğal çalışma masası videosu.", "Güven"),
        PowerTemplateItem("st_7", PowerToolTab.STORIES, "Haftalık Özet", "Bu hafta en çok beğenilen 2 gönderiyi tek kolajda paylaş.", "Trafik"),
        PowerTemplateItem("st_8", PowerToolTab.STORIES, "Geri Sayım", "Yeni Reels veya canlı yayın için geri sayım çıkartması kur.", "Merak"),
        PowerTemplateItem("st_9", PowerToolTab.STORIES, "Yeni Takipçi Anketi", "“Beni nasıl buldun?” (Reels / Keşfet / Arkadaş / Arama)", "Analiz"),
        PowerTemplateItem("st_10", PowerToolTab.STORIES, "Önce / Sonra Slayt", "Eski ve yeni tasarım/sonuç görselini 2 hikaye halinde kıyasla.", "Kanıt"),
        PowerTemplateItem("st_11", PowerToolTab.STORIES, "Mini Vaka Analizi", "3 hikayede: Sorun → Denenen Çözüm → Net Sonuç.", "Eğitim"),
        PowerTemplateItem("st_12", PowerToolTab.STORIES, "Topluluk Spotlight", "Takipçinden gelen güzel bir yorumu/mesajı isim gizleyerek paylaş.", "Sosyal"),
        PowerTemplateItem("st_13", PowerToolTab.STORIES, "Bu mu Şu mu?", "İki kapak/tasarım seçeneğini koyup takipçilere seçtir.", "Oylama"),
        PowerTemplateItem("st_14", PowerToolTab.STORIES, "Kısa Rutin", "Bugünün 3 maddelik hedef listesini sade bir arka planda göster.", "Doğal"),
        PowerTemplateItem("st_15", PowerToolTab.STORIES, "DM Çağrısı", "“Şu an en büyük hedefin ne? Tek kelimeyle yaz.”", "DM")
    )

    val carouselTemplates: List<PowerTemplateItem> = listOf(
        PowerTemplateItem("cr_1", PowerToolTab.CAROUSEL, "Adım Adım Yol Haritası", "Kapak: “0'dan 10K'ya 7 Adım” → 2-6: Tek fikir/slayt → 7: Özet + CTA", "Rehber"),
        PowerTemplateItem("cr_2", PowerToolTab.CAROUSEL, "Yapma / Bunu Yap", "Kapak: “5 Büyük Hata” → Sol: Yanlış (Kırmızı) → Sağ: Doğru (Yeşil)", "Kıyas"),
        PowerTemplateItem("cr_3", PowerToolTab.CAROUSEL, "Araç Kutusu", "Kapak: “Zaman Kazandıran 6 Araç” → Her slaytta 1 araç + kısa fayda", "Liste"),
        PowerTemplateItem("cr_4", PowerToolTab.CAROUSEL, "Vaka Analizi", "Kapak: “Bu Gönderi Neden Tuttu?” → Veri → Sebep → Sen Nasıl Yaparsın", "Analiz"),
        PowerTemplateItem("cr_5", PowerToolTab.CAROUSEL, "Sözlük / Terimler", "Kapak: “Bilinmesi Gereken 8 Terim” → Basit Türkçe açıklama + örnek", "Eğitim"),
        PowerTemplateItem("cr_6", PowerToolTab.CAROUSEL, "Efsane vs Gerçek", "Kapak: “İnandığın 4 Yanlış” → Her slaytta kısa açıklama", "Mit"),
        PowerTemplateItem("cr_7", PowerToolTab.CAROUSEL, "Başlangıç Kiti", "Kapak: “Yeni Başlayanlar İçin” → Öncelik sırasına göre 5 görev", "Başlangıç"),
        PowerTemplateItem("cr_8", PowerToolTab.CAROUSEL, "Haftalık Plan", "Kapak: “7 Günlük İçerik Takvimi” → Pzt–Paz net görevler", "Plan"),
        PowerTemplateItem("cr_9", PowerToolTab.CAROUSEL, "Mini Röportaj / İpucu", "Kapak: “1 Soruda Ustalık” → Soru → 3 Net Yanıt → Sonuç", "Hikaye"),
        PowerTemplateItem("cr_10", PowerToolTab.CAROUSEL, "Kaydedilecek Özet", "Kapak: “Tek Sayfalık Kontrol Listesi” → Madde madde kontrol kutuları", "Kaydet")
    )

    val auditChecklist: List<PowerChecklistItem> = listOf(
        PowerChecklistItem("ck_1", "SEO & Profil", "Kullanıcı adı kolay yazılır ve akılda kalıcı", "Rakam ve gereksiz alt çizgileri azalt."),
        PowerChecklistItem("ck_2", "SEO & Profil", "Ad alanında (Name) 1 anahtar kelime var", "Örn: “Ahmet · Dijital Pazarlama”"),
        PowerChecklistItem("ck_3", "SEO & Profil", "Profil fotoğrafı net ve yüksek kontrastlı", "Küçük yuvarlakta yüz/logo net görünmeli."),
        PowerChecklistItem("ck_4", "SEO & Profil", "Bio 3 satırda kim, kime, ne fayda anlatıyor", "İlk bakışta neden takip etmeli sorusunu yanıtla."),
        PowerChecklistItem("ck_5", "SEO & Profil", "Bio'da net bir aksiyon çağrısı (CTA) var", "Örn: “Ücretsiz rehber için aşağıya dokun 👇”"),
        PowerChecklistItem("ck_6", "SEO & Profil", "Öne Çıkanlar kapakları düzenli ve güncel", "Hakkımda, SSS, Kanıt, Araçlar klasörleri önerilir."),
        PowerChecklistItem("ck_7", "İçerik & Reels", "Sabitlenmiş 3 gönderi en iyi dönüşümü gösteriyor", "1 tanıtım + 1 viral + 1 otorite içeriği sabitle."),
        PowerChecklistItem("ck_8", "İçerik & Reels", "Reels ilk 3 saniyesinde görsel + metin kanca var", "Ses kapalı izleyenler için altyazı ekle."),
        PowerChecklistItem("ck_9", "İçerik & Reels", "Haftada en az 3 Reels + 2 Carousel planlandı", "Tutarlılık, ani patlamadan daha kalıcıdır."),
        PowerChecklistItem("ck_10", "İçerik & Reels", "Hashtagler 3–8 arası niş odaklı seçildi", "Her gönderide birebir aynı seti kopyalamaktan kaçın."),
        PowerChecklistItem("ck_11", "Güvenlik", "Günlük takip/beğeni/çıkarma limiti aşılmadı", "Güvenli aralıklar ve rastgele gecikmeler kullan."),
        PowerChecklistItem("ck_12", "Güvenlik", "Üçüncü parti şifre isteyen servisler kullanılmıyor", "Yalnızca resmi Instagram oturumu güvenli."),
        PowerChecklistItem("ck_13", "Güvenlik", "Shadowban şüphesinde 48 saat soğuma planı hazır", "Ani limit düşüşü ve organik hikaye etkileşimi uygula."),
        PowerChecklistItem("ck_14", "Güvenlik", "İki faktörlü doğrulama (2FA) hesapta aktif", "Hesap güvenliğini en üst düzeyde tutar."),
        PowerChecklistItem("ck_15", "Topluluk", "Son 24 saatteki yorum ve DM'ler yanıtlandı", "İlk 1 saatte verilen yanıt erişimi güçlendirir.")
    )

    val allTemplates: List<PowerTemplateItem> =
        reelsHooks + ctaTemplates + replyTemplates + storyIdeas + carouselTemplates
}
