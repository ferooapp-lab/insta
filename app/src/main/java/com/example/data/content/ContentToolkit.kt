package com.example.data.content

import java.util.Locale
import kotlin.math.ceil
import kotlin.math.roundToInt

data class StyledFontResult(
    val styleName: String,
    val output: String,
    val isPro: Boolean
)

data class CaptionTemplate(
    val category: String,
    val title: String,
    val text: String,
    val isPro: Boolean = false
)

data class BestTimeSlot(
    val category: String,
    val weekdaySlots: String,
    val weekendSlots: String
)

data class CalculatorMetric(
    val title: String,
    val valueText: String,
    val hint: String
)

/**
 * 100% offline, deterministic Turkish & global creator toolkit utilities.
 */
object ContentToolkit {

    private const val NORMAL_UPPER = "ABCDEFGHIJKLMNOPQRSTUVWXYZ"
    private const val NORMAL_LOWER = "abcdefghijklmnopqrstuvwxyz"
    private const val NORMAL_DIGITS = "0123456789"

    private fun mapWithOffset(
        input: String,
        upperStart: Int? = null,
        lowerStart: Int? = null,
        digitStart: Int? = null
    ): String {
        val sb = StringBuilder(input.length * 2)
        for (ch in input) {
            val uIdx = NORMAL_UPPER.indexOf(ch)
            val lIdx = NORMAL_LOWER.indexOf(ch)
            val dIdx = NORMAL_DIGITS.indexOf(ch)
            when {
                uIdx >= 0 && upperStart != null -> sb.appendCodePoint(upperStart + uIdx)
                lIdx >= 0 && lowerStart != null -> sb.appendCodePoint(lowerStart + lIdx)
                dIdx >= 0 && digitStart != null -> sb.appendCodePoint(digitStart + dIdx)
                else -> sb.append(ch)
            }
        }
        return sb.toString()
    }

    private fun mapLookup(input: String, table: Map<Char, String>): String {
        val sb = StringBuilder(input.length * 2)
        for (ch in input) {
            sb.append(table[ch] ?: ch.toString())
        }
        return sb.toString()
    }

    private val smallCapsMap = mapOf(
        'a' to "ᴀ", 'b' to "ʙ", 'c' to "ᴄ", 'd' to "ᴅ", 'e' to "ᴇ", 'f' to "ғ",
        'g' to "ɢ", 'h' to "ʜ", 'i' to "ɪ", 'j' to "ᴊ", 'k' to "ᴋ", 'l' to "ʟ",
        'm' to "ᴍ", 'n' to "ɴ", 'o' to "ᴏ", 'p' to "ᴘ", 'q' to "ǫ", 'r' to "ʀ",
        's' to "s", 't' to "ᴛ", 'u' to "ᴜ", 'v' to "ᴠ", 'w' to "ᴡ", 'x' to "x",
        'y' to "ʏ", 'z' to "ᴢ"
    )

    private val squaredMap = ('A'..'Z').associateWith { ch ->
        String(Character.toChars(0x1F130 + (ch - 'A')))
    }

    private val circledUpper = ('A'..'Z').associateWith { ch ->
        String(Character.toChars(0x24B6 + (ch - 'A')))
    }
    private val circledLower = ('a'..'z').associateWith { ch ->
        String(Character.toChars(0x24D0 + (ch - 'a')))
    }

    fun generateStylishFonts(raw: String): List<StyledFontResult> {
        val text = raw.ifBlank { "TakipAnaliz Pro" }
        return listOf(
            StyledFontResult("Kalın Serif", mapWithOffset(text, 0x1D400, 0x1D41A, 0x1D7CE), false),
            StyledFontResult("Kalın Sans", mapWithOffset(text, 0x1D5D4, 0x1D5EE, 0x1D7EC), false),
            StyledFontResult("İtalik Sans", mapWithOffset(text, 0x1D608, 0x1D622), false),
            StyledFontResult("Kalın İtalik", mapWithOffset(text, 0x1D63C, 0x1D656), true),
            StyledFontResult("Daktilo Mono", mapWithOffset(text, 0x1D670, 0x1D68A, 0x1D7F6), false),
            StyledFontResult("Çift Çizgili", mapWithOffset(text, 0x1D538, 0x1D552, 0x1D7D8), true),
            StyledFontResult("El Yazısı", mapWithOffset(text, 0x1D4D0, 0x1D4EA), true),
            StyledFontResult("Gotik", mapWithOffset(text, 0x1D56C, 0x1D586), true),
            StyledFontResult("Küçük Büyük", mapLookup(text.lowercase(Locale.ROOT), smallCapsMap), false),
            StyledFontResult("Yuvarlak", mapLookup(text, circledUpper + circledLower), true),
            StyledFontResult("Kare Blok", mapLookup(text.uppercase(Locale.ROOT), squaredMap), true),
            StyledFontResult("Altı Çizgili", text.map { if (it.isWhitespace()) "$it" else "$it\u0332" }.joinToString(""), true)
        )
    }

    fun formatInstagramSpacing(text: String): String {
        val invisible = "\u2800"
        return text.lines().joinToString("\n") { line ->
            if (line.isBlank()) invisible else line.trimEnd()
        }
    }

    private val spammyHashtags = setOf(
        "follow4follow", "f4f", "like4like", "l4l", "followme", "likesforlikes",
        "takibetakip", "geritakip", "gt", "begeni", "takipci", "spam"
    )

    fun generateHashtags(keywordRaw: String): Pair<List<String>, List<String>> {
        val cleanWords = keywordRaw
            .lowercase(Locale.forLanguageTag("tr-TR"))
            .replace("ı", "i")
            .replace("ğ", "g")
            .replace("ü", "u")
            .replace("ş", "s")
            .replace("ö", "o")
            .replace("ç", "c")
            .split(Regex("[^a-z0-9]+"))
            .filter { it.length >= 2 }
            .distinct()

        val root = cleanWords.firstOrNull() ?: "istanbul"
        val secondary = cleanWords.getOrNull(1) ?: "kesfet"

        val generated = linkedSetOf<String>()
        generated += root
        generated += "${root}life"
        generated += "${root}gunlugu"
        generated += "${root}turkiye"
        generated += "${root}love"
        generated += "${root}vibes"
        generated += "${root}daily"
        generated += "${root}pro"
        generated += "${root}tips"
        generated += "${root}community"
        generated += "${root}style"
        generated += "${root}rehberi"
        generated += "${root}blog"
        generated += "${root}trend"
        generated += "${root}reels"
        generated += secondary
        generated += "${secondary}${root}"
        generated += "${root}${secondary}"
        generated += "kesfet"
        generated += "reelsinstagram"
        generated += "turkiyeblog"
        generated += "gununkaresi"
        generated += "hayat"
        generated += "ilham"
        generated += "motivasyon"
        generated += "icerikureticisi"
        generated += "sosyalmedya"
        generated += "dijital"
        generated += "yenigonderi"
        generated += "instagood"

        val warnings = cleanWords.filter { it in spammyHashtags }
        return generated.take(30).map { "#$it" } to warnings
    }

    val bestPostingTimes: List<BestTimeSlot> = listOf(
        BestTimeSlot("Kişisel / Yaşam", "12:00 – 13:30 · 19:30 – 21:30", "11:00 – 13:00 · 20:00 – 22:00"),
        BestTimeSlot("Moda & Güzellik", "13:00 – 15:00 · 20:00 – 22:00", "12:00 – 14:30 · 19:00 – 21:30"),
        BestTimeSlot("Teknoloji & SaaS", "09:00 – 11:00 · 18:00 – 20:00", "11:00 – 13:00 · 17:00 – 19:00"),
        BestTimeSlot("Spor & Fitness", "07:00 – 09:00 · 17:30 – 19:30", "09:00 – 11:30 · 16:00 – 18:00"),
        BestTimeSlot("Yemek & Kafe", "11:30 – 13:00 · 18:30 – 20:30", "11:00 – 14:00 · 19:00 – 21:00"),
        BestTimeSlot("E-Ticaret & Marka", "10:00 – 12:00 · 20:30 – 22:30", "13:00 – 16:00 · 20:00 – 22:00"),
        BestTimeSlot("Seyahat", "12:30 – 14:30 · 19:00 – 21:00", "10:30 – 13:00 · 18:30 – 21:00"),
        BestTimeSlot("Mizah & Reels", "13:00 – 14:30 · 21:00 – 23:30", "14:00 – 17:00 · 21:00 – 00:00")
    )

    val captionTemplates: List<CaptionTemplate> = listOf(
        CaptionTemplate("Bio", "Minimal Profesyonel", "Dijital içerik üreticisi · İstanbul\nİş birlikleri için DM\nYeni içerikler her hafta"),
        CaptionTemplate("Bio", "Kurucu & Girişimci", "Fikir → Ürün → Büyüme\nMobil & SaaS projeleri geliştiriyorum\nBağlantılar aşağıda"),
        CaptionTemplate("Bio", "Fotoğraf & Seyahat", "Işığın ve yolların peşinde\n35+ şehir, binlerce kare\nSon albüm hikâyelerde", true),
        CaptionTemplate("Bio", "Fitness Koçu", "Bilimsel antrenman & beslenme\nSürdürülebilir dönüşüm\nProgram detayları DM'de", true),
        CaptionTemplate("Bio", "E-Ticaret Mağazası", "El yapımı tasarım ürünler\nAynı gün hızlı kargo · Güvenli ödeme\nSipariş için linke dokun"),
        CaptionTemplate("Gönderi", "Soru & Etkileşim", "Bugün senin favorin hangisi? Yorumlara 1 veya 2 yaz, en çok seçilenle yeni içerik geliyor!"),
        CaptionTemplate("Gönderi", "Değer Listesi", "Bunu keşfettiğimden beri sonuçlar tamamen değişti. Kaydet ki ileride tekrar bakabilesin."),
        CaptionTemplate("Gönderi", "Kısa & Vurucu", "Az konuş, düzenli üret, sonuçların konuşsun."),
        CaptionTemplate("Gönderi", "Hafta Sonu", "Biraz nefes, biraz kahve, bolca ilham. Herkese harika bir hafta sonu!"),
        CaptionTemplate("Gönderi", "Marka Hikayesi", "Her şey tek bir not defterinde başladı. Bugün bu toplulukla birlikte büyümekten gurur duyuyoruz.", true),
        CaptionTemplate("Gönderi", "Reels Hook", "İlk 3 saniyeyi kaçırma: Çoğu kişinin yanlış bildiği o detayı hemen gösteriyorum.", true),
        CaptionTemplate("Gönderi", "Dönüşüm & İlerleme", "6 ay önceki başlangıç noktasına bakınca disiplinin gücünü bir kez daha görüyorum.", true),
        CaptionTemplate("Hikaye", "Anket Açılışı", "Bugün ne paylaşalım? Yeni ipuçları mı, soru-cevap mı?"),
        CaptionTemplate("Hikaye", "Geri Sayım", "Yeni duyuruya çok az kaldı! Bildirimleri açmayı unutmayın."),
        CaptionTemplate("Hikaye", "DM Çağrısı", "Şablonu ücretsiz almak için bu hikayeye \"REHBER\" yazman yeterli.", true),
        CaptionTemplate("Alıntı", "Odak", "Her gün %1 daha iyi olmak, yıl sonunda bambaşka bir sonuç üretir."),
        CaptionTemplate("Alıntı", "Süreklilik", "Mükemmellik bekleme; istikrar her zaman yeteneği geçer."),
        CaptionTemplate("Alıntı", "Yaratıcılık", "İlham çalışırken gelir, beklerken değil.", true)
    )

    fun calculateCreatorMetrics(
        followers: Int,
        avgLikes: Int,
        avgComments: Int,
        avgSaves: Int,
        avgShares: Int,
        dailyGrowth: Int,
        goalFollowers: Int
    ): List<CalculatorMetric> {
        val safeFollowers = followers.coerceAtLeast(1)
        val totalEng = avgLikes + avgComments + avgSaves + avgShares
        val er = (totalEng.toDouble() / safeFollowers) * 100.0
        val erByLikes = (avgLikes.toDouble() / safeFollowers) * 100.0
        val saveRate = (avgSaves.toDouble() / safeFollowers) * 100.0
        val viralIndex = ((avgShares * 2.5 + avgSaves * 1.8 + avgComments * 1.4 + avgLikes * 0.6) / safeFollowers) * 100.0
        val commentRatio = if (avgLikes > 0) (avgComments.toDouble() / avgLikes) * 100.0 else 0.0
        val daysToGoal = if (dailyGrowth > 0 && goalFollowers > followers) {
            ceil((goalFollowers - followers).toDouble() / dailyGrowth).toInt()
        } else 0
        val monthlyProj = followers + (dailyGrowth * 30)
        val estStoryViews = (safeFollowers * 0.085).roundToInt().coerceAtLeast(1)

        val erBadge = when {
            er >= 6.0 -> "Mükemmel (Sektör üstü)"
            er >= 3.0 -> "İyi ve sağlıklı etkileşim"
            er >= 1.5 -> "Ortalama seviye"
            else -> "Geliştirilebilir"
        }

        return listOf(
            CalculatorMetric("Etkileşim Oranı (ER)", String.format(Locale.US, "%.2f%%", er), erBadge),
            CalculatorMetric("Beğeni Oranı", String.format(Locale.US, "%.2f%%", erByLikes), "Takipçi başına beğeni"),
            CalculatorMetric("Kaydetme Oranı", String.format(Locale.US, "%.2f%%", saveRate), "Keşfet algoritması sinyali"),
            CalculatorMetric("Yorum / Beğeni", String.format(Locale.US, "%.1f%%", commentRatio), "İdeal aralık: %2 – %6"),
            CalculatorMetric("Viral Erişim Skoru", String.format(Locale.US, "%.1f", viralIndex.coerceAtMost(100.0)), "Paylaşım ve kaydetme ağırlıklı"),
            CalculatorMetric("Tahmini Hikaye İzlenme", estStoryViews.toString(), "~%8.5 organik ortalama"),
            CalculatorMetric("30 Günlük Tahmin", monthlyProj.toString(), "+${dailyGrowth * 30} tahmini artış"),
            CalculatorMetric(
                "Hedef Takipçi Süresi",
                if (daysToGoal > 0) "$daysToGoal gün" else "Hedefe ulaşıldı",
                if (daysToGoal > 0) "$goalFollowers takipçi için" else "Günlük büyümeyi girin"
            )
        )
    }
}
