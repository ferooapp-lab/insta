package com.example.data.content

import com.example.data.model.ProFeatureKey

/**
 * Companion v8.0 catalog adding 105 real working features (#256-#360),
 * bringing the total active catalog to 360 features.
 */
object FeatureCatalogV8Data {
    val entries: List<FeatureCatalogEntry> = buildList {
        // 14. Hız, Bellek & Akıcılık Optimizasyonu (256-270)
        add(FeatureCatalogEntry(256, "Hız & Performans", "Hız & Bellek Merkezi", "Canlı RAM, önbellek boyutu ve tek dokunuş hızlandırma", false, FeatureLaunchAction.OPEN_POWER_SPEED))
        add(FeatureCatalogEntry(257, "Hız & Performans", "Canlı JVM RAM Göstergesi", "Anlık bellek kullanım yüzdesi ve kalan kapasite", false, FeatureLaunchAction.OPEN_POWER_SPEED))
        add(FeatureCatalogEntry(258, "Hız & Performans", "Tek Dokunuş Önbellek Temizleyici", "Coil görsel ve geçici önbelleği sıfırlayıp yer açar", false, FeatureLaunchAction.OPEN_POWER_SPEED))
        add(FeatureCatalogEntry(259, "Hız & Performans", "RGB_565 Düşük RAM Görsel Motoru", "Görsel bellek tüketimini yarıya indiren Coil ayarı", false, FeatureLaunchAction.OPEN_POWER_SPEED))
        add(FeatureCatalogEntry(260, "Hız & Performans", "48 MB Akıllı Disk Görsel Önbelleği", "Tekrar yüklenen medya kapaklarını anında açar", false, FeatureLaunchAction.OPEN_POWER_SPEED))
        add(FeatureCatalogEntry(261, "Hız & Performans", "Ön-İndeksli Anlık Özellik Arama", "360+ özellikte sıfır takılmayla kelime arama", false, FeatureLaunchAction.OPEN_POWER_SPEED))
        add(FeatureCatalogEntry(262, "Hız & Performans", "Arka Plan (IO) Disk Hesaplama", "UI iş parçacığını yormayan asenkron önbellek ölçümü", false, FeatureLaunchAction.OPEN_POWER_SPEED))
        add(FeatureCatalogEntry(263, "Hız & Performans", "Hızlı Ekran Geçiş Animasyonu", "Kısa ve akıcı 160ms Crossfade geçiş motoru", false, FeatureLaunchAction.OPEN_POWER_SPEED))
        add(FeatureCatalogEntry(264, "Hız & Performans", "LazyColumn İçerik Tipi Geri Dönüşümü", "Uzun listelerde 120Hz akıcılık için contentType", false, FeatureLaunchAction.OPEN_POWER_SPEED))
        add(FeatureCatalogEntry(265, "Hız & Performans", "derivedStateOf Akıllı Rekompozisyon", "Arama ve filtre değişimlerinde gereksiz çizimi önler", false, FeatureLaunchAction.OPEN_POWER_SPEED))
        add(FeatureCatalogEntry(266, "Hız & Performans", "Video Decoder Oto-Duraklatma", "Sekme değiştirince WebView videolarını otomatik durdurur", false, FeatureLaunchAction.OPEN_POWER_SPEED))
        add(FeatureCatalogEntry(267, "Hız & Performans", "Uygulama İçi Performans Skoru", "Bellek ve önbellek durumuna göre canlı hız puanı", false, FeatureLaunchAction.OPEN_POWER_SPEED))
        add(FeatureCatalogEntry(268, "Hız & Performans", "Görsel Önbellek Sıfırlama", "Sadece resim önbelleğini temizler, oturumu korur", false, FeatureLaunchAction.OPEN_POWER_SPEED))
        add(FeatureCatalogEntry(269, "Hız & Performans", "Arka Plan Dosya Boyut Analizi", "Toplam geçici veri boyutunu MB/KB olarak gösterir", false, FeatureLaunchAction.OPEN_POWER_SPEED))
        add(FeatureCatalogEntry(270, "Hız & Performans", "100% Yerel & Sıfır Reklam Yükü", "Reklam SDK'sı olmadan hızlı açılış ve hafif APK", false, FeatureLaunchAction.OPEN_POWER_SPEED))

        // 15. Etkileşim & Büyüme Hesaplayıcıları (271-278)
        add(FeatureCatalogEntry(271, "Hesaplayıcılar", "Etkileşim Oranı (ER) Hesaplayıcı", "Beğeni, yorum, kaydetme ve paylaşımla gerçek ER%", false, FeatureLaunchAction.OPEN_POWER_CALC))
        add(FeatureCatalogEntry(272, "Hesaplayıcılar", "Kaydetme / Beğeni Oranı Ölçer", "İçeriğin keşfet kalitesini ölçen viral oran", false, FeatureLaunchAction.OPEN_POWER_CALC))
        add(FeatureCatalogEntry(273, "Hesaplayıcılar", "Sponsorluk & CPM Ücret Hesabı", "Erişim ve ER değerine göre önerilen marka ücreti", false, FeatureLaunchAction.OPEN_POWER_CALC))
        add(FeatureCatalogEntry(274, "Hesaplayıcılar", "Takipçi Büyüme Projeksiyonu", "Günlük net artışla 30/90/180 günlük hedef tahmin", false, FeatureLaunchAction.OPEN_POWER_CALC))
        add(FeatureCatalogEntry(275, "Hesaplayıcılar", "Güvenli Unfollow Gün Hesabı", "Bırakılacak hesap sayısını güvenli günlere böler", false, FeatureLaunchAction.OPEN_POWER_CALC))
        add(FeatureCatalogEntry(276, "Hesaplayıcılar", "Viral Erişim Çarpanı", "Paylaşım ağırlığına göre tahmini keşfet gücü", false, FeatureLaunchAction.OPEN_POWER_CALC))
        add(FeatureCatalogEntry(277, "Hesaplayıcılar", "Reels Tamamlanma Skoru", "İzlenme süresi ve uzunluğa göre tutma (retention) %", false, FeatureLaunchAction.OPEN_POWER_CALC))
        add(FeatureCatalogEntry(278, "Hesaplayıcılar", "Hashtag Çeşitlilik Skoru", "Etiket tekrar riskini ve uzunluk dengesini ölçer", false, FeatureLaunchAction.OPEN_POWER_CALC))

        // 16. Viral Reels Kanca Bankası (279-298) — 20 active templates
        V8PowerToolsData.reelsHooks.forEachIndexed { idx, item ->
            add(
                FeatureCatalogEntry(
                    id = 279 + idx,
                    category = "Kanca Bankası",
                    title = "Reels Kanca: ${item.title}",
                    description = item.content,
                    isPro = idx >= 14,
                    action = FeatureLaunchAction.OPEN_POWER_HOOKS,
                    proKey = if (idx >= 14) ProFeatureKey.GROWTH_SUITE else null
                )
            )
        }

        // 17. CTA (Aksiyon Çağrısı) Bankası (299-313) — 15 active templates
        V8PowerToolsData.ctaTemplates.forEachIndexed { idx, item ->
            add(
                FeatureCatalogEntry(
                    id = 299 + idx,
                    category = "CTA Şablonları",
                    title = item.title,
                    description = item.content,
                    isPro = idx >= 10,
                    action = FeatureLaunchAction.OPEN_POWER_CTA,
                    proKey = if (idx >= 10) ProFeatureKey.GROWTH_SUITE else null
                )
            )
        }

        // 18. Hızlı DM & Yorum Yanıtları (314-328) — 15 active templates
        V8PowerToolsData.replyTemplates.forEachIndexed { idx, item ->
            add(
                FeatureCatalogEntry(
                    id = 314 + idx,
                    category = "DM & Yanıtlar",
                    title = "Yanıt: ${item.title}",
                    description = item.content,
                    isPro = idx >= 10,
                    action = FeatureLaunchAction.OPEN_POWER_REPLIES,
                    proKey = if (idx >= 10) ProFeatureKey.GROWTH_SUITE else null
                )
            )
        }

        // 19. Hikaye Anket & Quiz Fikirleri (329-343) — 15 active ideas
        V8PowerToolsData.storyIdeas.forEachIndexed { idx, item ->
            add(
                FeatureCatalogEntry(
                    id = 329 + idx,
                    category = "Hikaye Fikirleri",
                    title = item.title,
                    description = item.content,
                    isPro = idx >= 10,
                    action = FeatureLaunchAction.OPEN_POWER_STORIES,
                    proKey = if (idx >= 10) ProFeatureKey.GROWTH_SUITE else null
                )
            )
        }

        // 20. Carousel & Slayt Yapıları (344-353) — 10 active outlines
        V8PowerToolsData.carouselTemplates.forEachIndexed { idx, item ->
            add(
                FeatureCatalogEntry(
                    id = 344 + idx,
                    category = "Carousel Kalıpları",
                    title = item.title,
                    description = item.content,
                    isPro = false,
                    action = FeatureLaunchAction.OPEN_POWER_CAROUSEL
                )
            )
        }

        // 21. Biçimlendirme & Metin Stüdyosu + SEO Kontrol (354-360)
        add(FeatureCatalogEntry(354, "Biçimlendirme", "Satır Arası Boşluk Düzenleyici", "Instagram açıklamasında bozulan satır boşluklarını korur", false, FeatureLaunchAction.OPEN_POWER_FORMAT))
        add(FeatureCatalogEntry(355, "Biçimlendirme", "Hashtag Karıştırıcı & Seçici", "Girilen etiketleri rastgele karıştırıp tekrarları siler", false, FeatureLaunchAction.OPEN_POWER_FORMAT))
        add(FeatureCatalogEntry(356, "Biçimlendirme", "Bio & Açıklama Karakter Sayacı", "150 karakter bio ve 2.200 karakter caption limiti ölçer", false, FeatureLaunchAction.OPEN_POWER_FORMAT))
        add(FeatureCatalogEntry(357, "Biçimlendirme", "Büyük / Küçük / Başlık Dönüştürücü", "Metni tek tıkla başlık düzenine veya temiz stile çevirir", false, FeatureLaunchAction.OPEN_POWER_FORMAT))
        add(FeatureCatalogEntry(358, "Hesap Kontrol", "SEO & Profil Sağlık Testi", "15 maddelik işaretlenebilir profil & Reels denetim listesi", false, FeatureLaunchAction.OPEN_POWER_CHECKS))
        add(FeatureCatalogEntry(359, "Hesap Kontrol", "Shadowban & Soğuma Kontrolü", "Erişim düşüşünde 48 saatlik güvenli kurtarma adımları", false, FeatureLaunchAction.OPEN_POWER_CHECKS))
        add(FeatureCatalogEntry(360, "Hesap Kontrol", "2FA & Güvenlik Kontrol Rozeti", "Şifresiz kullanım ve 2FA tamamlama yüzdesi takibi", false, FeatureLaunchAction.OPEN_POWER_CHECKS))
    }
}
