package com.example.data.repository

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import com.example.data.model.AccountProfile
import com.example.data.model.AchievementBadge
import com.example.data.model.AppLanguage
import com.example.data.model.AppLockSettings
import com.example.data.model.AutomationMode
import com.example.data.model.AutomationTemplate
import com.example.data.model.ContentCalendarItem
import com.example.data.model.ContentPostType
import com.example.data.model.GridPlannerSlot
import com.example.data.model.RecentUnfollowedEntry
import com.example.data.model.ReminderSettings
import com.example.data.model.SavedHashtagFolder
import com.example.data.model.WarmupPlanState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.security.MessageDigest

/**
 * Local JSON-backed persistence store for TakipAnaliz v3.0 capabilities:
 * multi-account profiles, hashtag folders, automation templates, content calendar,
 * warm-up plan, 9-grid thumbnails, app lock (SHA-256 PIN + biometric), language,
 * daily reminders, and recently unfollowed history.
 */
class V3Store(context: Context) {
    private val appContext = context.applicationContext
    private val prefs = appContext.getSharedPreferences("takip_analiz_v3", Context.MODE_PRIVATE)
    private val gridDir = File(appContext.filesDir, "grid_thumbs").apply { mkdirs() }

    // ---- Language ----
    fun loadLanguage(): AppLanguage {
        val code = prefs.getString("app_language", AppLanguage.TR.code)
        return AppLanguage.entries.firstOrNull { it.code == code } ?: AppLanguage.TR
    }

    fun saveLanguage(lang: AppLanguage) {
        prefs.edit().putString("app_language", lang.code).apply()
    }

    // ---- App Lock (Biometric + Salted SHA-256 PIN) ----
    fun hashPin(pin: String): String {
        val salted = "takip_analiz_lock_v3:$pin"
        val digest = MessageDigest.getInstance("SHA-256").digest(salted.toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }
    }

    fun loadAppLock(): AppLockSettings = AppLockSettings(
        isEnabled = prefs.getBoolean("lock_enabled", false),
        useBiometric = prefs.getBoolean("lock_biometric", true),
        pinHash = prefs.getString("lock_pin_hash", "").orEmpty(),
        lockOnBackground = prefs.getBoolean("lock_on_bg", true)
    )

    fun saveAppLock(settings: AppLockSettings) {
        prefs.edit()
            .putBoolean("lock_enabled", settings.isEnabled)
            .putBoolean("lock_biometric", settings.useBiometric)
            .putString("lock_pin_hash", settings.pinHash)
            .putBoolean("lock_on_bg", settings.lockOnBackground)
            .apply()
    }

    // ---- Reminder ----
    fun loadReminder(): ReminderSettings = ReminderSettings(
        isEnabled = prefs.getBoolean("reminder_enabled", false),
        hour = prefs.getInt("reminder_hour", 19).coerceIn(0, 23),
        minute = prefs.getInt("reminder_minute", 0).coerceIn(0, 59),
        note = prefs.getString("reminder_note", "En iyi etkileşim saatiniz geldi! İçerik planlayıcınızı kontrol edin.").orEmpty()
    )

    fun saveReminder(settings: ReminderSettings) {
        prefs.edit()
            .putBoolean("reminder_enabled", settings.isEnabled)
            .putInt("reminder_hour", settings.hour.coerceIn(0, 23))
            .putInt("reminder_minute", settings.minute.coerceIn(0, 59))
            .putString("reminder_note", settings.note)
            .apply()
    }

    // ---- Multi-Account Profiles ----
    fun loadProfiles(): List<AccountProfile> {
        val raw = prefs.getString("profiles_json", null)
        if (raw.isNullOrBlank()) {
            return listOf(AccountProfile(id = "default_main", name = "Ana Hesap", handle = "hesabim", dailyGoal = 25))
        }
        return runCatching {
            val arr = JSONArray(raw)
            val list = mutableListOf<AccountProfile>()
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                list.add(
                    AccountProfile(
                        id = o.optString("id"),
                        name = o.optString("name", "Hesap"),
                        handle = o.optString("handle", "hesabim"),
                        dailyGoal = o.optInt("dailyGoal", 25),
                        createdAtMillis = o.optLong("createdAtMillis", System.currentTimeMillis())
                    )
                )
            }
            if (list.isEmpty()) listOf(AccountProfile(id = "default_main", name = "Ana Hesap", handle = "hesabim")) else list
        }.getOrElse {
            listOf(AccountProfile(id = "default_main", name = "Ana Hesap", handle = "hesabim"))
        }
    }

    fun saveProfiles(profiles: List<AccountProfile>) {
        val arr = JSONArray()
        profiles.forEach { p ->
            arr.put(
                JSONObject().apply {
                    put("id", p.id)
                    put("name", p.name)
                    put("handle", p.handle)
                    put("dailyGoal", p.dailyGoal)
                    put("createdAtMillis", p.createdAtMillis)
                }
            )
        }
        prefs.edit().putString("profiles_json", arr.toString()).apply()
    }

    fun loadActiveProfileId(): String = prefs.getString("active_profile_id", "default_main") ?: "default_main"

    fun saveActiveProfileId(id: String) {
        prefs.edit().putString("active_profile_id", id).apply()
    }

    // ---- Saved Hashtag Folders ----
    fun loadHashtagFolders(): List<SavedHashtagFolder> {
        val raw = prefs.getString("hashtag_folders_json", null)
        if (raw.isNullOrBlank()) {
            return listOf(
                SavedHashtagFolder(
                    id = "hf_default_1",
                    name = "Keşfet Genel",
                    tags = listOf("#kesfet", "#reels", "#turkiye", "#trend", "#icerik", "#gunluk", "#instagram")
                ),
                SavedHashtagFolder(
                    id = "hf_default_2",
                    name = "İş & Girişim",
                    tags = listOf("#girisimcilik", "#marka", "#dijitalpazarlama", "#sosyalmedya", "#basari", "#isdunyasi")
                )
            )
        }
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    val tagsArr = o.optJSONArray("tags") ?: JSONArray()
                    val tags = buildList {
                        for (j in 0 until tagsArr.length()) add(tagsArr.optString(j))
                    }
                    add(
                        SavedHashtagFolder(
                            id = o.optString("id"),
                            name = o.optString("name"),
                            tags = tags,
                            rotationIndex = o.optInt("rotationIndex", 0)
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    fun saveHashtagFolders(folders: List<SavedHashtagFolder>) {
        val arr = JSONArray()
        folders.forEach { f ->
            arr.put(
                JSONObject().apply {
                    put("id", f.id)
                    put("name", f.name)
                    put("tags", JSONArray(f.tags))
                    put("rotationIndex", f.rotationIndex)
                }
            )
        }
        prefs.edit().putString("hashtag_folders_json", arr.toString()).apply()
    }

    // ---- Automation Templates ----
    private val builtInTemplates = listOf(
        AutomationTemplate(
            id = "tpl_morning_story",
            name = "Sabah Hafif Hikaye",
            description = "Düşük risk · 10 hikaye, uzun mola",
            mode = AutomationMode.STORIES,
            sessionLimit = 10,
            dailyLimit = 25,
            minDelaySec = 12,
            maxDelaySec = 22,
            autoBreakEnabled = true,
            breakEveryN = 4,
            breakDurationSec = 40,
            isBuiltIn = true
        ),
        AutomationTemplate(
            id = "tpl_evening_feed",
            name = "Akşam Dengeli Gönderi",
            description = "Ana sayfa · 15 beğeni, doğal tempo",
            mode = AutomationMode.FEED,
            sessionLimit = 15,
            dailyLimit = 30,
            minDelaySec = 9,
            maxDelaySec = 16,
            autoBreakEnabled = true,
            breakEveryN = 5,
            breakDurationSec = 30,
            isBuiltIn = true
        ),
        AutomationTemplate(
            id = "tpl_warmup_safe",
            name = "Ultra Güvenli Isınma",
            description = "Yeni hesaplar için yavaş koruma",
            mode = AutomationMode.FEED,
            sessionLimit = 8,
            dailyLimit = 15,
            minDelaySec = 16,
            maxDelaySec = 28,
            autoBreakEnabled = true,
            breakEveryN = 3,
            breakDurationSec = 50,
            isBuiltIn = true
        )
    )

    fun loadTemplates(): List<AutomationTemplate> {
        val raw = prefs.getString("templates_json", null)
        val custom = if (raw.isNullOrBlank()) emptyList() else runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    val mode = AutomationMode.entries.firstOrNull { it.name == o.optString("mode") }
                        ?: AutomationMode.FEED
                    add(
                        AutomationTemplate(
                            id = o.optString("id"),
                            name = o.optString("name"),
                            description = o.optString("description"),
                            mode = mode,
                            sessionLimit = o.optInt("sessionLimit", 15),
                            dailyLimit = o.optInt("dailyLimit", 30),
                            minDelaySec = o.optInt("minDelaySec", 10),
                            maxDelaySec = o.optInt("maxDelaySec", 18),
                            autoBreakEnabled = o.optBoolean("autoBreakEnabled", true),
                            breakEveryN = o.optInt("breakEveryN", 5),
                            breakDurationSec = o.optInt("breakDurationSec", 30),
                            isBuiltIn = false
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
        return builtInTemplates + custom
    }

    fun saveCustomTemplates(all: List<AutomationTemplate>) {
        val arr = JSONArray()
        all.filter { !it.isBuiltIn }.forEach { t ->
            arr.put(
                JSONObject().apply {
                    put("id", t.id)
                    put("name", t.name)
                    put("description", t.description)
                    put("mode", t.mode.name)
                    put("sessionLimit", t.sessionLimit)
                    put("dailyLimit", t.dailyLimit)
                    put("minDelaySec", t.minDelaySec)
                    put("maxDelaySec", t.maxDelaySec)
                    put("autoBreakEnabled", t.autoBreakEnabled)
                    put("breakEveryN", t.breakEveryN)
                    put("breakDurationSec", t.breakDurationSec)
                }
            )
        }
        prefs.edit().putString("templates_json", arr.toString()).apply()
    }

    // ---- Content Calendar ----
    fun loadCalendarItems(): List<ContentCalendarItem> {
        val raw = prefs.getString("calendar_json", null)
        if (raw.isNullOrBlank()) {
            return listOf(
                ContentCalendarItem(
                    id = "cal_seed_1",
                    title = "Haftalık Değer Reels'i",
                    postType = ContentPostType.REELS,
                    dayOfWeek = 1,
                    hour = 19,
                    captionNote = "İlk 3 saniyede merak uyandıran hook ekle"
                ),
                ContentCalendarItem(
                    id = "cal_seed_2",
                    title = "Soru-Cevap Hikaye Serisi",
                    postType = ContentPostType.STORY,
                    dayOfWeek = 4,
                    hour = 21,
                    captionNote = "Etkileşim sticker'ı kullan"
                )
            )
        }
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    val pt = ContentPostType.entries.firstOrNull { it.name == o.optString("postType") }
                        ?: ContentPostType.POST
                    add(
                        ContentCalendarItem(
                            id = o.optString("id"),
                            title = o.optString("title"),
                            postType = pt,
                            dayOfWeek = o.optInt("dayOfWeek", 0).coerceIn(0, 6),
                            hour = o.optInt("hour", 19).coerceIn(0, 23),
                            captionNote = o.optString("captionNote"),
                            isDone = o.optBoolean("isDone", false)
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    fun saveCalendarItems(items: List<ContentCalendarItem>) {
        val arr = JSONArray()
        items.forEach { c ->
            arr.put(
                JSONObject().apply {
                    put("id", c.id)
                    put("title", c.title)
                    put("postType", c.postType.name)
                    put("dayOfWeek", c.dayOfWeek)
                    put("hour", c.hour)
                    put("captionNote", c.captionNote)
                    put("isDone", c.isDone)
                }
            )
        }
        prefs.edit().putString("calendar_json", arr.toString()).apply()
    }

    // ---- Warm-Up Plan ----
    fun loadWarmupPlan(): WarmupPlanState = WarmupPlanState(
        isEnabled = prefs.getBoolean("warmup_enabled", false),
        startEpochMillis = prefs.getLong("warmup_start_ms", System.currentTimeMillis()),
        durationDays = prefs.getInt("warmup_days", 14).coerceIn(7, 30),
        startLimit = prefs.getInt("warmup_start_limit", 10).coerceIn(5, 50),
        targetLimit = prefs.getInt("warmup_target_limit", 45).coerceIn(10, 150)
    )

    fun saveWarmupPlan(plan: WarmupPlanState) {
        prefs.edit()
            .putBoolean("warmup_enabled", plan.isEnabled)
            .putLong("warmup_start_ms", plan.startEpochMillis)
            .putInt("warmup_days", plan.durationDays.coerceIn(7, 30))
            .putInt("warmup_start_limit", plan.startLimit.coerceIn(5, 50))
            .putInt("warmup_target_limit", plan.targetLimit.coerceIn(10, 150))
            .apply()
    }

    // ---- Recently Unfollowed History ----
    fun loadRecentUnfollowed(): List<RecentUnfollowedEntry> {
        val raw = prefs.getString("recent_unfollowed_json", null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    add(
                        RecentUnfollowedEntry(
                            username = o.optString("username"),
                            timestampMillis = o.optLong("timestampMillis", System.currentTimeMillis())
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    fun recordRecentUnfollowed(username: String): List<RecentUnfollowedEntry> {
        val clean = username.trim().removePrefix("@").lowercase()
        if (clean.isBlank()) return loadRecentUnfollowed()
        val updated = (listOf(RecentUnfollowedEntry(clean)) + loadRecentUnfollowed().filterNot { it.username == clean }).take(50)
        val arr = JSONArray()
        updated.forEach {
            arr.put(JSONObject().apply {
                put("username", it.username)
                put("timestampMillis", it.timestampMillis)
            })
        }
        prefs.edit().putString("recent_unfollowed_json", arr.toString()).apply()
        return updated
    }

    fun clearRecentUnfollowed() {
        prefs.edit().remove("recent_unfollowed_json").apply()
    }

    // ---- 9-Grid Planner (Zero-permission Photo Picker thumbnail copies) ----
    fun loadGridSlots(): List<GridPlannerSlot> {
        val raw = prefs.getString("grid_slots_json", null)
        val map = mutableMapOf<Int, GridPlannerSlot>()
        if (!raw.isNullOrBlank()) {
            runCatching {
                val arr = JSONArray(raw)
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    val idx = o.optInt("index", -1)
                    val path = o.optString("localPath").takeIf { it.isNotBlank() && File(it).exists() }
                    if (idx in 0..8) {
                        map[idx] = GridPlannerSlot(idx, path, o.optString("label"))
                    }
                }
            }
        }
        return (0..8).map { map[it] ?: GridPlannerSlot(it) }
    }

    private fun saveGridSlots(slots: List<GridPlannerSlot>) {
        val arr = JSONArray()
        slots.forEach { s ->
            arr.put(
                JSONObject().apply {
                    put("index", s.index)
                    put("localPath", s.localPath.orEmpty())
                    put("label", s.label)
                }
            )
        }
        prefs.edit().putString("grid_slots_json", arr.toString()).apply()
    }

    suspend fun importGridPhotos(uris: List<Uri>, currentSlots: List<GridPlannerSlot>): List<GridPlannerSlot> =
        withContext(Dispatchers.IO) {
            val mutable = currentSlots.toMutableList()
            var nextIdx = mutable.indexOfFirst { it.localPath == null }.let { if (it < 0) 0 else it }
            for (uri in uris.take(9)) {
                val outFile = File(gridDir, "slot_${System.currentTimeMillis()}_${nextIdx}.jpg")
                val ok = runCatching {
                    appContext.contentResolver.openInputStream(uri)?.use { stream ->
                        val bmp = BitmapFactory.decodeStream(stream) ?: return@runCatching false
                        val maxSide = 480
                        val scale = minOf(maxSide.toFloat() / bmp.width, maxSide.toFloat() / bmp.height, 1f)
                        val resized = Bitmap.createScaledBitmap(
                            bmp,
                            (bmp.width * scale).toInt().coerceAtLeast(1),
                            (bmp.height * scale).toInt().coerceAtLeast(1),
                            true
                        )
                        FileOutputStream(outFile).use { fos ->
                            resized.compress(Bitmap.CompressFormat.JPEG, 82, fos)
                        }
                        if (resized !== bmp) resized.recycle()
                        bmp.recycle()
                        true
                    } ?: false
                }.getOrDefault(false)
                if (ok) {
                    mutable[nextIdx].localPath?.let { old -> File(old).delete() }
                    mutable[nextIdx] = GridPlannerSlot(nextIdx, outFile.absolutePath, "Gönderi ${nextIdx + 1}")
                    nextIdx = (nextIdx + 1) % 9
                }
            }
            saveGridSlots(mutable)
            mutable
        }

    fun swapGridSlots(slots: List<GridPlannerSlot>, fromIndex: Int, toIndex: Int): List<GridPlannerSlot> {
        if (fromIndex !in 0..8 || toIndex !in 0..8 || fromIndex == toIndex) return slots
        val mutable = slots.toMutableList()
        val a = mutable[fromIndex]
        val b = mutable[toIndex]
        mutable[fromIndex] = b.copy(index = fromIndex)
        mutable[toIndex] = a.copy(index = toIndex)
        saveGridSlots(mutable)
        return mutable
    }

    fun clearGridSlot(slots: List<GridPlannerSlot>, index: Int): List<GridPlannerSlot> {
        if (index !in 0..8) return slots
        val mutable = slots.toMutableList()
        mutable[index].localPath?.let { File(it).delete() }
        mutable[index] = GridPlannerSlot(index, null, "")
        saveGridSlots(mutable)
        return mutable
    }

    // ---- Flags ----
    fun markBackupCreated() {
        prefs.edit().putBoolean("has_created_backup", true).apply()
    }

    fun hasCreatedBackup(): Boolean = prefs.getBoolean("has_created_backup", false)

    // ---- Achievements computed from real local stats ----
    fun computeAchievements(
        snapshotsCount: Int,
        totalLikes: Int,
        totalFollows: Int,
        streakDays: Int,
        safetyScore: Int,
        whitelistSize: Int,
        calendarCount: Int,
        foldersCount: Int
    ): List<AchievementBadge> = listOf(
        AchievementBadge("first_scan", "İlk Tarama", "First Scan", "İlk takipçi analizini tamamla", "Complete your first scan", snapshotsCount, 1),
        AchievementBadge("likes_50", "Etkileşim Başlangıcı", "Engagement Starter", "Toplam 50 beğeniye ulaş", "Reach 50 total likes", totalLikes, 50),
        AchievementBadge("likes_250", "Süper Beğenici", "Power Engager", "Toplam 250 beğeniye ulaş", "Reach 250 total likes", totalLikes, 250),
        AchievementBadge("follows_25", "Ağ Kurucu", "Network Builder", "Toplam 25 takip işlemi tamamla", "Complete 25 follows", totalFollows, 25),
        AchievementBadge("streak_7", "7 Günlük Seri", "7-Day Streak", "7 gün üst üste aktif ol", "Stay active 7 days in a row", streakDays, 7),
        AchievementBadge("safety_80", "Güvenlik Uzmanı", "Safety Pro", "Güvenlik skorunu 80+ tut", "Keep safety score 80+", safetyScore, 80),
        AchievementBadge("whitelist_10", "Koruma Kalkanı", "Shield Guardian", "Beyaz listeye 10 kişi ekle", "Protect 10 accounts", whitelistSize, 10),
        AchievementBadge("creator_hub", "İçerik Ustası", "Content Master", "Planlayıcı & hashtag klasörü oluştur", "Create calendar & hashtag sets", calendarCount + foldersCount, 5),
        AchievementBadge("backup_hero", "Yedekleme Kahramanı", "Backup Hero", "İlk JSON yedeğini dışa aktar", "Export your first JSON backup", if (hasCreatedBackup()) 1 else 0, 1)
    )
}
