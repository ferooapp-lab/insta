package com.example.data.repository

import android.content.Context
import com.example.data.model.DetectedMediaType
import com.example.data.model.DownloadedMediaRecord
import com.example.data.model.GrowthCampaign
import com.example.data.model.GrowthCampaignType
import com.example.data.model.QuickContentNote
import org.json.JSONArray
import org.json.JSONObject

/**
 * Local SharedPreferences/JSON store for v4.0 Media Downloads Vault and Quick Creator Notes.
 */
class V4Store(context: Context) {
    private val prefs = context.getSharedPreferences("takip_analiz_v4", Context.MODE_PRIVATE)

    // ---- Downloaded Media Vault ----
    fun loadMediaRecords(): List<DownloadedMediaRecord> {
        val raw = prefs.getString(KEY_MEDIA_RECORDS, null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    add(
                        DownloadedMediaRecord(
                            id = o.optString("id"),
                            fileName = o.optString("fileName"),
                            mediaType = if (o.optString("mediaType") == "VIDEO") DetectedMediaType.VIDEO else DetectedMediaType.IMAGE,
                            contentUri = o.optString("contentUri"),
                            sourceUrl = o.optString("sourceUrl"),
                            author = o.optString("author"),
                            sizeBytes = o.optLong("sizeBytes", 0L),
                            downloadedAtMillis = o.optLong("downloadedAtMillis", System.currentTimeMillis()),
                            posterUrl = o.optString("posterUrl", ""),
                            resolution = o.optString("resolution", "")
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    fun saveMediaRecords(list: List<DownloadedMediaRecord>) {
        val arr = JSONArray()
        list.take(250).forEach { r ->
            arr.put(
                JSONObject().apply {
                    put("id", r.id)
                    put("fileName", r.fileName)
                    put("mediaType", r.mediaType.name)
                    put("contentUri", r.contentUri)
                    put("sourceUrl", r.sourceUrl)
                    put("author", r.author)
                    put("sizeBytes", r.sizeBytes)
                    put("downloadedAtMillis", r.downloadedAtMillis)
                    put("posterUrl", r.posterUrl)
                    put("resolution", r.resolution)
                }
            )
        }
        prefs.edit().putString(KEY_MEDIA_RECORDS, arr.toString()).apply()
    }

    // ---- Quick Content Notes ----
    fun loadNotes(): List<QuickContentNote> {
        val raw = prefs.getString(KEY_QUICK_NOTES, null) ?: return defaultNotes()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    add(
                        QuickContentNote(
                            id = o.optString("id"),
                            title = o.optString("title"),
                            body = o.optString("body"),
                            category = o.optString("category", "Fikir"),
                            pinned = o.optBoolean("pinned", false),
                            updatedAtMillis = o.optLong("updatedAtMillis", System.currentTimeMillis())
                        )
                    )
                }
            }
        }.getOrDefault(defaultNotes())
    }

    fun saveNotes(list: List<QuickContentNote>) {
        val arr = JSONArray()
        list.take(100).forEach { n ->
            arr.put(
                JSONObject().apply {
                    put("id", n.id)
                    put("title", n.title)
                    put("body", n.body)
                    put("category", n.category)
                    put("pinned", n.pinned)
                    put("updatedAtMillis", n.updatedAtMillis)
                }
            )
        }
        prefs.edit().putString(KEY_QUICK_NOTES, arr.toString()).apply()
    }

    private fun defaultNotes(): List<QuickContentNote> = listOf(
        QuickContentNote(
            title = "Reels İlk 3 Saniye Kancası",
            body = "“Kimse söylemiyor ama bu 3 ayar erişimini ikiye katlıyor…”",
            category = "Hook",
            pinned = true
        ),
        QuickContentNote(
            title = "Hafta Sonu Soru-Cevap",
            body = "Hikaye çıkartmasında takipçilere sonraki konu oylaması aç.",
            category = "Hikaye",
            pinned = false
        )
    )

    // ---- v5.0 Daily Safe Unfollow Tracker, Done Set & Account Notes ----
    private fun todayDateKey(): String {
        val cal = java.util.Calendar.getInstance()
        return "${cal.get(java.util.Calendar.YEAR)}-${cal.get(java.util.Calendar.MONTH) + 1}-${cal.get(java.util.Calendar.DAY_OF_MONTH)}"
    }

    fun loadDailyUnfollowCount(): Int {
        val savedDay = prefs.getString(KEY_UNFOLLOW_DAY, null)
        return if (savedDay == todayDateKey()) prefs.getInt(KEY_UNFOLLOW_COUNT, 0) else 0
    }

    fun incrementDailyUnfollowCount(): Int {
        val today = todayDateKey()
        val current = if (prefs.getString(KEY_UNFOLLOW_DAY, null) == today) prefs.getInt(KEY_UNFOLLOW_COUNT, 0) else 0
        val next = current + 1
        prefs.edit().putString(KEY_UNFOLLOW_DAY, today).putInt(KEY_UNFOLLOW_COUNT, next).apply()
        return next
    }

    fun resetDailyUnfollowCount() {
        prefs.edit().putString(KEY_UNFOLLOW_DAY, todayDateKey()).putInt(KEY_UNFOLLOW_COUNT, 0).apply()
    }

    fun loadDailyUnfollowLimit(): Int = prefs.getInt(KEY_UNFOLLOW_LIMIT, 20).coerceIn(5, 60)

    fun saveDailyUnfollowLimit(limit: Int) {
        prefs.edit().putInt(KEY_UNFOLLOW_LIMIT, limit.coerceIn(5, 60)).apply()
    }

    fun loadUnfollowedDoneSet(): Set<String> =
        prefs.getStringSet(KEY_UNFOLLOWED_DONE_SET, emptySet())?.toSet() ?: emptySet()

    fun saveUnfollowedDoneSet(set: Set<String>) {
        prefs.edit().putStringSet(KEY_UNFOLLOWED_DONE_SET, set.toSet()).apply()
    }

    fun loadAccountNotes(): Map<String, String> {
        val raw = prefs.getString(KEY_ACCOUNT_NOTES, null) ?: return emptyMap()
        return runCatching {
            val obj = JSONObject(raw)
            buildMap {
                val keys = obj.keys()
                while (keys.hasNext()) {
                    val k = keys.next()
                    val v = obj.optString(k)
                    if (v.isNotBlank()) put(k, v)
                }
            }
        }.getOrDefault(emptyMap())
    }

    fun saveAccountNotes(notes: Map<String, String>) {
        val obj = JSONObject()
        notes.forEach { (k, v) ->
            if (v.isNotBlank()) obj.put(k, v.take(80))
        }
        prefs.edit().putString(KEY_ACCOUNT_NOTES, obj.toString()).apply()
    }

    // ---- v6.0 Follower Growth Campaigns & Daily Missions ----
    fun loadGrowthCampaigns(): List<GrowthCampaign> {
        val raw = prefs.getString(KEY_GROWTH_CAMPAIGNS, null) ?: return defaultGrowthCampaigns()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    val type = if (o.optString("type") == GrowthCampaignType.NICHE_HASHTAG.name) {
                        GrowthCampaignType.NICHE_HASHTAG
                    } else {
                        GrowthCampaignType.TARGET_ACCOUNT
                    }
                    add(
                        GrowthCampaign(
                            id = o.optString("id"),
                            target = o.optString("target"),
                            type = type,
                            dailyGoal = o.optInt("dailyGoal", 15),
                            completedToday = o.optInt("completedToday", 0),
                            note = o.optString("note"),
                            isActive = o.optBoolean("isActive", true),
                            createdAtMillis = o.optLong("createdAtMillis", System.currentTimeMillis())
                        )
                    )
                }
            }
        }.getOrDefault(defaultGrowthCampaigns())
    }

    fun saveGrowthCampaigns(list: List<GrowthCampaign>) {
        val arr = JSONArray()
        list.take(50).forEach { c ->
            arr.put(
                JSONObject().apply {
                    put("id", c.id)
                    put("target", c.target)
                    put("type", c.type.name)
                    put("dailyGoal", c.dailyGoal)
                    put("completedToday", c.completedToday)
                    put("note", c.note)
                    put("isActive", c.isActive)
                    put("createdAtMillis", c.createdAtMillis)
                }
            )
        }
        prefs.edit().putString(KEY_GROWTH_CAMPAIGNS, arr.toString()).apply()
    }

    fun loadCompletedMissionIdsToday(): Set<String> {
        val savedDay = prefs.getString(KEY_MISSIONS_DAY, null)
        return if (savedDay == todayDateKey()) {
            prefs.getStringSet(KEY_MISSIONS_DONE, emptySet())?.toSet() ?: emptySet()
        } else {
            emptySet()
        }
    }

    fun saveCompletedMissionIdsToday(ids: Set<String>) {
        prefs.edit()
            .putString(KEY_MISSIONS_DAY, todayDateKey())
            .putStringSet(KEY_MISSIONS_DONE, ids.toSet())
            .apply()
    }

    private fun defaultGrowthCampaigns(): List<GrowthCampaign> = listOf(
        GrowthCampaign(
            id = "gc_default_1",
            target = "girisimcilik",
            type = GrowthCampaignType.NICHE_HASHTAG,
            dailyGoal = 15,
            note = "Keşfet'ten aktif kitle etkileşimi"
        ),
        GrowthCampaign(
            id = "gc_default_2",
            target = "fotografcilik",
            type = GrowthCampaignType.NICHE_HASHTAG,
            dailyGoal = 10,
            note = "Yüksek kaydetme oranlı niş etiket"
        )
    )

    // ---- v8.0 Power Tools Audit Checklist ----
    fun loadAuditCheckedIds(): Set<String> {
        return prefs.getStringSet(KEY_AUDIT_CHECKED, emptySet())?.toSet() ?: emptySet()
    }

    fun saveAuditCheckedIds(ids: Set<String>) {
        prefs.edit().putStringSet(KEY_AUDIT_CHECKED, ids.toSet()).apply()
    }

    // ---- Optional remembered Instagram username ONLY (never stores password) ----
    fun loadRememberedInstagramUsername(): String {
        return prefs.getString(KEY_REMEMBERED_IG_USER, "").orEmpty()
    }

    fun saveRememberedInstagramUsername(username: String) {
        prefs.edit().putString(KEY_REMEMBERED_IG_USER, username.trim()).apply()
    }

    companion object {
        private const val KEY_MEDIA_RECORDS = "media_records_v4"
        private const val KEY_QUICK_NOTES = "quick_notes_v4"
        private const val KEY_UNFOLLOW_DAY = "unfollow_day_v5"
        private const val KEY_UNFOLLOW_COUNT = "unfollow_count_v5"
        private const val KEY_UNFOLLOW_LIMIT = "unfollow_limit_v5"
        private const val KEY_UNFOLLOWED_DONE_SET = "unfollowed_done_set_v5"
        private const val KEY_ACCOUNT_NOTES = "account_notes_v5"
        private const val KEY_GROWTH_CAMPAIGNS = "growth_campaigns_v6"
        private const val KEY_MISSIONS_DAY = "growth_missions_day_v6"
        private const val KEY_MISSIONS_DONE = "growth_missions_done_v6"
        private const val KEY_AUDIT_CHECKED = "audit_checked_v8"
        private const val KEY_REMEMBERED_IG_USER = "remembered_ig_username_v8"
    }
}
