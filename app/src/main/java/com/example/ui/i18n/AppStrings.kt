package com.example.ui.i18n

import androidx.compose.runtime.compositionLocalOf
import com.example.data.model.AppLanguage

val LocalAppLanguage = compositionLocalOf { AppLanguage.TR }

/**
 * Lightweight, zero-overhead live TR/EN string resolver used across new v3.0 UI
 * and core navigation labels so language changes take effect immediately without restarting.
 */
object AppStrings {
    fun pick(lang: AppLanguage, tr: String, en: String): String = if (lang == AppLanguage.EN) en else tr

    fun navScan(lang: AppLanguage) = pick(lang, "Tara", "Scan")
    fun navAutomation(lang: AppLanguage) = pick(lang, "Otomasyon", "Auto")
    fun proHubTitle(lang: AppLanguage, count: Int) = pick(lang, "Pro Merkez ($count)", "Pro Hub ($count)")
    fun landingSubtitle(lang: AppLanguage) = pick(
        lang,
        "Takipçi Çıkarma ve Otomasyon Merkezi",
        "Unfollower & Automation Center"
    )
    fun hubShortcutTitle(lang: AppLanguage, count: Int) = pick(
        lang,
        "Pro Merkez · $count Özellik",
        "Pro Hub · $count Features"
    )
    fun hubShortcutSubtitle(lang: AppLanguage) = pick(
        lang,
        "Karşılaştır, 9'lu grid, ısı haritası, kilit, widget & daha fazlası",
        "Diff, 9-grid, heatmap, lock, widget & more"
    )

    fun dayShortLabels(lang: AppLanguage): List<String> = if (lang == AppLanguage.EN) {
        listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
    } else {
        listOf("Pzt", "Sal", "Çar", "Per", "Cum", "Cmt", "Paz")
    }

    fun sectionLabel(lang: AppLanguage, key: String): String = when (key) {
        "CATALOG" -> pick(lang, "360+ Özellik", "360+ Features")
        "POWER_TOOLS" -> pick(lang, "Araçlar+", "Tools+")
        "GROWTH" -> pick(lang, "Kazanma", "Growth")
        "MEDIA" -> pick(lang, "Medya", "Media")
        "DIFF" -> pick(lang, "Karşılaştır", "Diff")
        "ANALYTICS" -> pick(lang, "Analitik", "Analytics")
        "STUDIO" -> pick(lang, "Stüdyo", "Studio")
        "PLANNER" -> pick(lang, "Planlayıcı", "Planner")
        "RULES" -> pick(lang, "Kurallar", "Rules")
        "SETTINGS" -> pick(lang, "Ayarlar", "Settings")
        else -> key
    }
}
