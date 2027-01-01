package com.example.data.repository

import android.content.Context
import android.net.Uri
import com.example.data.local.AppDatabase
import com.example.data.local.AutomationLogEntity
import com.example.data.local.SavedScriptEntity
import com.example.data.local.SnapshotAccountEntity
import com.example.data.local.SnapshotEntity
import com.example.data.local.WhitelistEntity
import com.example.data.model.AccountRelation
import com.example.data.model.AdvancedAnalyticsSnapshot
import com.example.data.model.AutomationEventType
import com.example.data.model.AutomationLogItem
import com.example.data.model.AutomationMode
import com.example.data.model.AutomationPreset
import com.example.data.model.AutomationRuleSettings
import com.example.data.model.AutomationSettings
import com.example.data.model.DailyActivityPoint
import com.example.data.model.HourlyActivityBucket
import com.example.data.model.ImportResult
import com.example.data.model.ParsedAccount
import com.example.data.model.ProfileFollowTarget
import com.example.data.model.ScrollSpeed
import com.example.data.model.SnapshotDiffResult
import com.example.data.model.SnapshotUiSummary
import com.example.data.model.ThemeMode
import com.example.data.model.ThemePalette
import com.example.data.parser.BuildScriptProcessor
import com.example.data.parser.InstagramExportParser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class TakipRepository(context: Context) {
    private val appContext = context.applicationContext
    private val dao = AppDatabase.getInstance(appContext).takipDao()
    private val prefs = appContext.getSharedPreferences("takip_analiz_prefs", Context.MODE_PRIVATE)

    val snapshots: Flow<List<SnapshotUiSummary>> = dao.observeSnapshots().map { list ->
        list.map {
            SnapshotUiSummary(
                id = it.id,
                createdAtMillis = it.createdAtMillis,
                sourceLabel = it.sourceLabel,
                followersCount = it.followersCount,
                followingCount = it.followingCount,
                unfollowersCount = it.unfollowersCount,
                fansCount = it.fansCount,
                mutualsCount = it.mutualsCount,
                newUnfollowersCount = it.newUnfollowersCount
            )
        }
    }

    val whitelist: Flow<Set<String>> = dao.observeWhitelist().map { it.toSet() }

    val savedScripts: Flow<List<SavedScriptEntity>> = dao.observeSavedScripts()

    val automationLogs: Flow<List<AutomationLogItem>> = dao.observeAutomationLogs().map { list ->
        list.map { entity ->
            val type = AutomationEventType.entries.firstOrNull { it.name == entity.eventType }
                ?: AutomationEventType.INFO
            AutomationLogItem(
                id = entity.id,
                createdAtMillis = entity.createdAtMillis,
                eventType = type,
                username = entity.username,
                detail = entity.detail,
                dayKey = entity.dayKey
            )
        }
    }

    fun todayKey(): String {
        return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
    }

    fun observeDailyLikeCount(dayKey: String): Flow<Int> = dao.observeDailyLikeCount(dayKey)

    fun observeDailyFeedLikeCount(dayKey: String): Flow<Int> = dao.observeDailyFeedLikeCount(dayKey)

    fun observeDailyStoryLikeCount(dayKey: String): Flow<Int> = dao.observeDailyStoryLikeCount(dayKey)

    fun observeDailyFollowCount(dayKey: String): Flow<Int> = dao.observeDailyFollowCount(dayKey)

    fun observeAccounts(snapshotId: Long): Flow<List<SnapshotAccountEntity>> =
        dao.observeAccountsForSnapshot(snapshotId)

    fun loadThemeMode(): ThemeMode {
        val stored = prefs.getString("theme_mode", ThemeMode.DARK.name) ?: ThemeMode.DARK.name
        return ThemeMode.entries.firstOrNull { it.name == stored } ?: ThemeMode.DARK
    }

    fun saveThemeMode(mode: ThemeMode) {
        prefs.edit().putString("theme_mode", mode.name).apply()
    }

    fun loadThemePalette(): ThemePalette {
        val stored = prefs.getString("theme_palette", ThemePalette.CORAL.name) ?: ThemePalette.CORAL.name
        return ThemePalette.entries.firstOrNull { it.name == stored } ?: ThemePalette.CORAL
    }

    fun saveThemePalette(palette: ThemePalette) {
        prefs.edit().putString("theme_palette", palette.name).apply()
    }

    fun loadAutomationRules(): AutomationRuleSettings {
        val scrollName = prefs.getString("rule_scroll_speed", ScrollSpeed.NORMAL.name) ?: ScrollSpeed.NORMAL.name
        val scroll = ScrollSpeed.entries.firstOrNull { it.name == scrollName } ?: ScrollSpeed.NORMAL
        return AutomationRuleSettings(
            quietHoursEnabled = prefs.getBoolean("rule_quiet_enabled", false),
            quietStartHour = prefs.getInt("rule_quiet_start", 23).coerceIn(0, 23),
            quietEndHour = prefs.getInt("rule_quiet_end", 7).coerceIn(0, 23),
            dailyGoalTarget = prefs.getInt("rule_daily_goal", 25).coerceIn(1, 200),
            blockedKeywordsRaw = prefs.getString("rule_blocked_keywords", "reklam,bahis,kumar,spam").orEmpty(),
            jitterPercent = prefs.getInt("rule_jitter_pct", 20).coerceIn(0, 50),
            maxConsecutiveErrors = prefs.getInt("rule_max_errors", 3).coerceIn(1, 15),
            scrollSpeed = scroll,
            notifyOnGoalReached = prefs.getBoolean("rule_notify_goal", true),
            vibrateOnEvent = prefs.getBoolean("rule_vibrate_event", false),
            autoPullScanAfterPanel = prefs.getBoolean("rule_auto_pull", true),
            confirmBeforeDestructive = prefs.getBoolean("rule_confirm_destructive", true),
            onboardingCompleted = prefs.getBoolean("onboarding_completed", false),
            proPreviewEnabled = prefs.getBoolean("pro_preview_enabled", false)
        )
    }

    fun saveAutomationRules(rules: AutomationRuleSettings) {
        prefs.edit()
            .putBoolean("rule_quiet_enabled", rules.quietHoursEnabled)
            .putInt("rule_quiet_start", rules.quietStartHour.coerceIn(0, 23))
            .putInt("rule_quiet_end", rules.quietEndHour.coerceIn(0, 23))
            .putInt("rule_daily_goal", rules.dailyGoalTarget.coerceIn(1, 200))
            .putString("rule_blocked_keywords", rules.blockedKeywordsRaw)
            .putInt("rule_jitter_pct", rules.jitterPercent.coerceIn(0, 50))
            .putInt("rule_max_errors", rules.maxConsecutiveErrors.coerceIn(1, 15))
            .putString("rule_scroll_speed", rules.scrollSpeed.name)
            .putBoolean("rule_notify_goal", rules.notifyOnGoalReached)
            .putBoolean("rule_vibrate_event", rules.vibrateOnEvent)
            .putBoolean("rule_auto_pull", rules.autoPullScanAfterPanel)
            .putBoolean("rule_confirm_destructive", rules.confirmBeforeDestructive)
            .putBoolean("onboarding_completed", rules.onboardingCompleted)
            .putBoolean("pro_preview_enabled", rules.proPreviewEnabled)
            .apply()
    }

    fun observeAdvancedAnalytics30Days(): Flow<AdvancedAnalyticsSnapshot> {
        val dayFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val trShortDays = arrayOf("Paz", "Pzt", "Sal", "Çar", "Per", "Cum", "Cmt")
        val minCal = Calendar.getInstance()
        minCal.add(Calendar.DAY_OF_YEAR, -29)
        minCal.set(Calendar.HOUR_OF_DAY, 0)
        minCal.set(Calendar.MINUTE, 0)
        minCal.set(Calendar.SECOND, 0)
        minCal.set(Calendar.MILLISECOND, 0)
        val minMillis = minCal.timeInMillis

        return dao.observeLogsSince(minMillis).map { logs ->
            var likes = 0
            var follows = 0
            var skipped = 0
            var blocks = 0
            var errors = 0
            val hourCounts = IntArray(24)
            val likesByDay = mutableMapOf<String, Int>()
            val followsByDay = mutableMapOf<String, Int>()
            val activeDaysSet = mutableSetOf<String>()
            val tmpCal = Calendar.getInstance()

            for (log in logs) {
                tmpCal.timeInMillis = log.createdAtMillis
                val hr = tmpCal.get(Calendar.HOUR_OF_DAY).coerceIn(0, 23)
                when (log.eventType) {
                    AutomationEventType.FEED_LIKE.name,
                    AutomationEventType.STORY_LIKE.name -> {
                        likes += 1
                        hourCounts[hr] += 1
                        likesByDay[log.dayKey] = (likesByDay[log.dayKey] ?: 0) + 1
                        activeDaysSet.add(log.dayKey)
                    }
                    AutomationEventType.FOLLOW.name -> {
                        follows += 1
                        hourCounts[hr] += 1
                        followsByDay[log.dayKey] = (followsByDay[log.dayKey] ?: 0) + 1
                        activeDaysSet.add(log.dayKey)
                    }
                    AutomationEventType.SKIPPED_WHITELIST.name -> skipped += 1
                    AutomationEventType.BLOCKED.name -> blocks += 1
                    AutomationEventType.ERROR.name -> errors += 1
                }
            }

            // Compute current streak ending today (or yesterday if nothing yet today)
            var streak = 0
            val streakCal = Calendar.getInstance()
            val todayStr = dayFmt.format(streakCal.time)
            if (!activeDaysSet.contains(todayStr)) {
                streakCal.add(Calendar.DAY_OF_YEAR, -1)
            }
            for (i in 0 until 30) {
                val k = dayFmt.format(streakCal.time)
                if (activeDaysSet.contains(k)) {
                    streak += 1
                    streakCal.add(Calendar.DAY_OF_YEAR, -1)
                } else {
                    break
                }
            }

            val peakIdx = hourCounts.indices.maxByOrNull { hourCounts[it] } ?: 0
            val peakCount = hourCounts[peakIdx]

            val dailyPoints = mutableListOf<DailyActivityPoint>()
            val iterCal = Calendar.getInstance()
            iterCal.add(Calendar.DAY_OF_YEAR, -29)
            for (i in 0 until 30) {
                val key = dayFmt.format(iterCal.time)
                val dow = iterCal.get(Calendar.DAY_OF_WEEK) - 1
                dailyPoints.add(
                    DailyActivityPoint(
                        dayKey = key,
                        label = trShortDays.getOrElse(dow) { "" },
                        likes = likesByDay[key] ?: 0,
                        follows = followsByDay[key] ?: 0
                    )
                )
                iterCal.add(Calendar.DAY_OF_YEAR, 1)
            }

            val activeCount = activeDaysSet.size
            val totalActions = likes + follows
            AdvancedAnalyticsSnapshot(
                last30DaysLikes = likes,
                last30DaysFollows = follows,
                last30DaysSkipped = skipped,
                last30DaysBlocks = blocks,
                last30DaysErrors = errors,
                currentStreakDays = streak,
                activeDaysIn30 = activeCount,
                avgActionsPerActiveDay = if (activeCount > 0) totalActions.toFloat() / activeCount.toFloat() else 0f,
                peakHour = if (peakCount > 0) peakIdx else null,
                peakHourCount = peakCount,
                hourlyBuckets = hourCounts.mapIndexed { h, c -> HourlyActivityBucket(h, c) },
                dailyPoints30 = dailyPoints
            )
        }
    }

    fun buildFullBackupJson(
        settings: AutomationSettings,
        rules: AutomationRuleSettings,
        whitelist: Set<String>,
        snapshots: List<SnapshotUiSummary>,
        logs: List<AutomationLogItem>
    ): String {
        val root = JSONObject()
        root.put("app", "TakipAnaliz")
        root.put("version", "2.0.0")
        root.put("exportedAtMillis", System.currentTimeMillis())

        val sObj = JSONObject().apply {
            put("mode", settings.mode.name)
            put("preset", settings.preset.name)
            put("sessionLimit", settings.sessionLimit)
            put("dailyLimit", settings.dailyLimit)
            put("minDelaySec", settings.minDelaySec)
            put("maxDelaySec", settings.maxDelaySec)
            put("autoBreakEnabled", settings.autoBreakEnabled)
            put("breakEveryN", settings.breakEveryN)
            put("breakDurationSec", settings.breakDurationSec)
            put("skipWhitelisted", settings.skipWhitelisted)
        }
        root.put("automationSettings", sObj)

        val rObj = JSONObject().apply {
            put("quietHoursEnabled", rules.quietHoursEnabled)
            put("quietStartHour", rules.quietStartHour)
            put("quietEndHour", rules.quietEndHour)
            put("dailyGoalTarget", rules.dailyGoalTarget)
            put("blockedKeywords", rules.blockedKeywordsRaw)
            put("jitterPercent", rules.jitterPercent)
            put("maxConsecutiveErrors", rules.maxConsecutiveErrors)
            put("scrollSpeed", rules.scrollSpeed.name)
        }
        root.put("rules", rObj)

        root.put("whitelist", JSONArray(whitelist.sorted()))
        root.put("totalLikesAllTime", loadTotalLikeCount())
        root.put("totalFollowsAllTime", loadTotalFollowCount())

        val snapsArr = JSONArray()
        for (sn in snapshots) {
            snapsArr.put(
                JSONObject().apply {
                    put("id", sn.id)
                    put("createdAtMillis", sn.createdAtMillis)
                    put("sourceLabel", sn.sourceLabel)
                    put("followersCount", sn.followersCount)
                    put("followingCount", sn.followingCount)
                    put("unfollowersCount", sn.unfollowersCount)
                    put("newUnfollowersCount", sn.newUnfollowersCount)
                }
            )
        }
        root.put("snapshots", snapsArr)

        val logsArr = JSONArray()
        for (lg in logs) {
            logsArr.put(
                JSONObject().apply {
                    put("createdAtMillis", lg.createdAtMillis)
                    put("eventType", lg.eventType.name)
                    put("username", lg.username)
                    put("detail", lg.detail)
                    put("dayKey", lg.dayKey)
                }
            )
        }
        root.put("recentLogs", logsArr)
        return root.toString(2)
    }

    suspend fun importWhitelistBulk(rawText: String): Int = withContext(Dispatchers.IO) {
        val tokens = rawText
            .split(",", ";", "\n", "\r", " ", "\t")
            .map { it.trim().removePrefix("@").lowercase(Locale.ROOT) }
            .filter { it.matches(Regex("^[a-z0-9._]{1,30}$")) }
            .distinct()
        val now = System.currentTimeMillis()
        for (username in tokens) {
            dao.addToWhitelist(WhitelistEntity(username = username, addedAtMillis = now))
        }
        tokens.size
    }

    suspend fun computeSnapshotDiff(
        older: SnapshotUiSummary,
        newer: SnapshotUiSummary
    ): SnapshotDiffResult = withContext(Dispatchers.IO) {
        val oldUnf = dao.getUnfollowerUsernames(older.id).map { it.lowercase(Locale.ROOT) }.toSet()
        val newUnf = dao.getUnfollowerUsernames(newer.id).map { it.lowercase(Locale.ROOT) }.toSet()
        val newlyUnfollowed = (newUnf - oldUnf).sorted()
        val returnedFollowers = (oldUnf - newUnf).sorted()
        val persistent = (oldUnf intersect newUnf).sorted()

        SnapshotDiffResult(
            olderId = older.id,
            newerId = newer.id,
            olderLabel = older.sourceLabel,
            newerLabel = newer.sourceLabel,
            newlyUnfollowed = newlyUnfollowed,
            returnedFollowers = returnedFollowers,
            persistentUnfollowers = persistent,
            newFans = emptyList(),
            followerDelta = newer.followersCount - older.followersCount,
            followingDelta = newer.followingCount - older.followingCount,
            unfollowerDelta = newer.unfollowersCount - older.unfollowersCount
        )
    }

    suspend fun importFullBackupJson(rawJson: String): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val root = JSONObject(rawJson)
            if (root.optString("app") != "TakipAnaliz") {
                error("Geçersiz TakipAnaliz yedek dosyası.")
            }

            root.optJSONObject("automationSettings")?.let { s ->
                val mode = AutomationMode.entries.firstOrNull { it.name == s.optString("mode") } ?: AutomationMode.FEED
                val preset = AutomationPreset.entries.firstOrNull { it.name == s.optString("preset") } ?: AutomationPreset.SAFE
                saveAutomationSettings(
                    AutomationSettings(
                        mode = mode,
                        preset = preset,
                        sessionLimit = s.optInt("sessionLimit", 15),
                        dailyLimit = s.optInt("dailyLimit", 35),
                        minDelaySec = s.optInt("minDelaySec", 10),
                        maxDelaySec = s.optInt("maxDelaySec", 18),
                        autoBreakEnabled = s.optBoolean("autoBreakEnabled", true),
                        breakEveryN = s.optInt("breakEveryN", 5),
                        breakDurationSec = s.optInt("breakDurationSec", 30),
                        skipWhitelisted = s.optBoolean("skipWhitelisted", true)
                    )
                )
            }

            root.optJSONObject("rules")?.let { r ->
                val spd = ScrollSpeed.entries.firstOrNull { it.name == r.optString("scrollSpeed") } ?: ScrollSpeed.NORMAL
                saveAutomationRules(
                    loadAutomationRules().copy(
                        quietHoursEnabled = r.optBoolean("quietHoursEnabled", false),
                        quietStartHour = r.optInt("quietStartHour", 23),
                        quietEndHour = r.optInt("quietEndHour", 7),
                        dailyGoalTarget = r.optInt("dailyGoalTarget", 25),
                        blockedKeywordsRaw = r.optString("blockedKeywords", "reklam,bahis,kumar,spam"),
                        jitterPercent = r.optInt("jitterPercent", 20),
                        maxConsecutiveErrors = r.optInt("maxConsecutiveErrors", 3),
                        scrollSpeed = spd
                    )
                )
            }

            var restoredWl = 0
            root.optJSONArray("whitelist")?.let { arr ->
                val now = System.currentTimeMillis()
                for (i in 0 until arr.length()) {
                    val user = arr.optString(i).trim().removePrefix("@").lowercase(Locale.ROOT)
                    if (user.matches(Regex("^[a-z0-9._]{1,30}$"))) {
                        dao.addToWhitelist(WhitelistEntity(username = user, addedAtMillis = now))
                        restoredWl++
                    }
                }
            }

            val totalLikes = root.optInt("totalLikesAllTime", -1)
            val totalFollows = root.optInt("totalFollowsAllTime", -1)
            val edit = prefs.edit()
            if (totalLikes > loadTotalLikeCount()) edit.putInt("auto_total_likes", totalLikes)
            if (totalFollows > loadTotalFollowCount()) edit.putInt("auto_total_follows", totalFollows)
            edit.apply()

            "Yedek geri yüklendi! Ayarlar, kurallar ve $restoredWl beyaz liste kaydı güncellendi."
        }
    }

    suspend fun resetAllLocalData() = withContext(Dispatchers.IO) {
        dao.clearAllSnapshots()
        dao.clearAutomationLogs()
        dao.clearWhitelist()
        prefs.edit()
            .remove("auto_total_likes")
            .remove("auto_total_follows")
            .remove("auto_daily_feed_likes")
            .remove("auto_daily_story_likes")
            .remove("auto_daily_follows")
            .remove("last_live_scan_saved_at")
            .apply()
    }

    fun loadAutomationSettings(): AutomationSettings {
        val modeName = prefs.getString("auto_mode", AutomationMode.FEED.name) ?: AutomationMode.FEED.name
        val mode = AutomationMode.entries.firstOrNull { it.name == modeName } ?: AutomationMode.FEED
        val targetName = prefs.getString("auto_follow_target", ProfileFollowTarget.FOLLOWERS.name)
            ?: ProfileFollowTarget.FOLLOWERS.name
        val followTarget = ProfileFollowTarget.entries.firstOrNull { it.name == targetName }
            ?: ProfileFollowTarget.FOLLOWERS
        val presetName = prefs.getString("auto_preset", AutomationPreset.SAFE.name) ?: AutomationPreset.SAFE.name
        val preset = AutomationPreset.entries.firstOrNull { it.name == presetName } ?: AutomationPreset.SAFE
        val minDelay = prefs.getInt("auto_min_delay", 10).coerceIn(3, 120)
        val maxDelay = prefs.getInt("auto_max_delay", 18).coerceIn(minDelay, 180)
        return AutomationSettings(
            mode = mode,
            followTarget = followTarget,
            targetUsername = prefs.getString("auto_target_username", "").orEmpty(),
            sessionLimit = prefs.getInt("auto_session_limit", 15).coerceIn(1, 100),
            dailyLimit = prefs.getInt("auto_daily_limit", 35).coerceIn(1, 200),
            minDelaySec = minDelay,
            maxDelaySec = maxDelay,
            skipWhitelisted = prefs.getBoolean("auto_skip_whitelist", true),
            autoBreakEnabled = prefs.getBoolean("auto_break_enabled", true),
            breakEveryN = prefs.getInt("auto_break_every_n", 5).coerceIn(2, 50),
            breakDurationSec = prefs.getInt("auto_break_duration_sec", 30).coerceIn(10, 180),
            preset = preset
        )
    }

    fun saveAutomationSettings(settings: AutomationSettings) {
        val safeMin = settings.minDelaySec.coerceIn(3, 120)
        val safeMax = settings.maxDelaySec.coerceIn(safeMin, 180)
        val cleanTarget = settings.targetUsername.trim().removePrefix("@")
        prefs.edit()
            .putString("auto_mode", settings.mode.name)
            .putString("auto_follow_target", settings.followTarget.name)
            .putString("auto_target_username", cleanTarget)
            .putInt("auto_session_limit", settings.sessionLimit.coerceIn(1, 100))
            .putInt("auto_daily_limit", settings.dailyLimit.coerceIn(1, 200))
            .putInt("auto_min_delay", safeMin)
            .putInt("auto_max_delay", safeMax)
            .putBoolean("auto_skip_whitelist", settings.skipWhitelisted)
            .putBoolean("auto_break_enabled", settings.autoBreakEnabled)
            .putInt("auto_break_every_n", settings.breakEveryN.coerceIn(2, 50))
            .putInt("auto_break_duration_sec", settings.breakDurationSec.coerceIn(10, 180))
            .putString("auto_preset", settings.preset.name)
            .apply()
    }

    fun observeLast7DaysActivity(): Flow<List<DailyActivityPoint>> {
        val dayFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val trShortDays = arrayOf("Paz", "Pzt", "Sal", "Çar", "Per", "Cum", "Cmt")
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, -6)
        val minDayKey = dayFmt.format(cal.time)
        return dao.observeDailyActivitySince(minDayKey).map { rows ->
            val likesByDay = mutableMapOf<String, Int>()
            val followsByDay = mutableMapOf<String, Int>()
            for (row in rows) {
                when (row.eventType) {
                    AutomationEventType.FEED_LIKE.name,
                    AutomationEventType.STORY_LIKE.name -> {
                        likesByDay[row.dayKey] = (likesByDay[row.dayKey] ?: 0) + row.total
                    }
                    AutomationEventType.FOLLOW.name -> {
                        followsByDay[row.dayKey] = (followsByDay[row.dayKey] ?: 0) + row.total
                    }
                }
            }
            val result = mutableListOf<DailyActivityPoint>()
            val iterCal = Calendar.getInstance()
            iterCal.add(Calendar.DAY_OF_YEAR, -6)
            for (i in 0 until 7) {
                val key = dayFmt.format(iterCal.time)
                val dow = iterCal.get(Calendar.DAY_OF_WEEK) - 1
                val label = trShortDays.getOrElse(dow) { "" }
                result.add(
                    DailyActivityPoint(
                        dayKey = key,
                        label = label,
                        likes = likesByDay[key] ?: 0,
                        follows = followsByDay[key] ?: 0
                    )
                )
                iterCal.add(Calendar.DAY_OF_YEAR, 1)
            }
            result
        }
    }

    fun buildAutomationLogsCsv(logs: List<AutomationLogItem>): String {
        val timeFmt = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US)
        fun esc(raw: String): String = "\"" + raw.replace("\"", "\"\"") + "\""
        return buildString {
            appendLine("Tarih,Tür,Kullanıcı,Detay")
            for (item in logs) {
                append(esc(timeFmt.format(Date(item.createdAtMillis))))
                append(',')
                append(esc(item.eventType.name))
                append(',')
                append(esc(item.username))
                append(',')
                appendLine(esc(item.detail))
            }
        }
    }

    fun loadTotalLikeCount(): Int = prefs.getInt("auto_total_likes", 0).coerceAtLeast(0)

    fun loadTotalFollowCount(): Int = prefs.getInt("auto_total_follows", 0).coerceAtLeast(0)

    fun loadDailyPrefFeedLikes(dayKey: String): Int {
        return if (prefs.getString("auto_stats_day", "") == dayKey) {
            prefs.getInt("auto_daily_feed_likes", 0).coerceAtLeast(0)
        } else 0
    }

    fun loadDailyPrefStoryLikes(dayKey: String): Int {
        return if (prefs.getString("auto_stats_day", "") == dayKey) {
            prefs.getInt("auto_daily_story_likes", 0).coerceAtLeast(0)
        } else 0
    }

    fun loadDailyPrefFollows(dayKey: String): Int {
        return if (prefs.getString("auto_stats_day", "") == dayKey) {
            prefs.getInt("auto_daily_follows", 0).coerceAtLeast(0)
        } else 0
    }

    private fun incrementPersistentActionCounter(eventType: AutomationEventType, dayKey: String) {
        val storedDay = prefs.getString("auto_stats_day", "")
        val currentFeed = if (storedDay == dayKey) prefs.getInt("auto_daily_feed_likes", 0) else 0
        val currentStory = if (storedDay == dayKey) prefs.getInt("auto_daily_story_likes", 0) else 0
        val currentFollows = if (storedDay == dayKey) prefs.getInt("auto_daily_follows", 0) else 0
        val totalLikes = prefs.getInt("auto_total_likes", 0)
        val totalFollows = prefs.getInt("auto_total_follows", 0)

        when (eventType) {
            AutomationEventType.FEED_LIKE -> prefs.edit()
                .putString("auto_stats_day", dayKey)
                .putInt("auto_daily_feed_likes", currentFeed + 1)
                .putInt("auto_total_likes", totalLikes + 1)
                .apply()
            AutomationEventType.STORY_LIKE -> prefs.edit()
                .putString("auto_stats_day", dayKey)
                .putInt("auto_daily_story_likes", currentStory + 1)
                .putInt("auto_total_likes", totalLikes + 1)
                .apply()
            AutomationEventType.FOLLOW -> prefs.edit()
                .putString("auto_stats_day", dayKey)
                .putInt("auto_daily_follows", currentFollows + 1)
                .putInt("auto_total_follows", totalFollows + 1)
                .apply()
            else -> Unit
        }
    }

    suspend fun recordAutomationLog(
        eventType: AutomationEventType,
        username: String,
        detail: String
    ) = withContext(Dispatchers.IO) {
        val dayKey = todayKey()
        incrementPersistentActionCounter(eventType, dayKey)
        dao.insertAutomationLog(
            AutomationLogEntity(
                createdAtMillis = System.currentTimeMillis(),
                eventType = eventType.name,
                username = username.trim(),
                detail = detail.trim(),
                dayKey = dayKey
            )
        )
    }

    suspend fun clearAutomationLogs() = withContext(Dispatchers.IO) {
        dao.clearAutomationLogs()
    }

    suspend fun parseImportUris(
        uris: List<Uri>,
        pendingFollowers: Map<String, ParsedAccount>,
        pendingFollowing: Map<String, ParsedAccount>
    ): ImportResult = withContext(Dispatchers.IO) {
        InstagramExportParser.parseUris(
            contentResolver = appContext.contentResolver,
            uris = uris,
            existingFollowers = pendingFollowers,
            existingFollowing = pendingFollowing
        )
    }

    suspend fun saveImportedSnapshot(result: ImportResult.Success): Long = withContext(Dispatchers.IO) {
        val followersKeys = result.followers.keys
        val followingKeys = result.following.keys

        val unfollowerKeys = followingKeys - followersKeys
        val fanKeys = followersKeys - followingKeys
        val mutualKeys = followingKeys intersect followersKeys

        val prevSnapshot = dao.getLatestSnapshot()
        val prevUnfollowers = if (prevSnapshot != null) {
            dao.getUnfollowerUsernames(prevSnapshot.id).map { it.lowercase(Locale.ROOT) }.toSet()
        } else {
            emptySet()
        }
        val newUnfollowersCount = if (prevSnapshot != null) {
            (unfollowerKeys - prevUnfollowers).size
        } else {
            0
        }

        val accounts = buildList {
            for (key in unfollowerKeys) {
                val p = result.following[key] ?: continue
                add(
                    SnapshotAccountEntity(
                        snapshotId = 0L,
                        username = p.username,
                        href = p.href,
                        timestampSec = p.timestampSec,
                        relationType = AccountRelation.UNFOLLOWER.name
                    )
                )
            }
            for (key in fanKeys) {
                val p = result.followers[key] ?: continue
                add(
                    SnapshotAccountEntity(
                        snapshotId = 0L,
                        username = p.username,
                        href = p.href,
                        timestampSec = p.timestampSec,
                        relationType = AccountRelation.FAN.name
                    )
                )
            }
            for (key in mutualKeys) {
                val p = result.following[key] ?: result.followers[key] ?: continue
                add(
                    SnapshotAccountEntity(
                        snapshotId = 0L,
                        username = p.username,
                        href = p.href,
                        timestampSec = p.timestampSec,
                        relationType = AccountRelation.MUTUAL.name
                    )
                )
            }
        }

        val entity = SnapshotEntity(
            createdAtMillis = System.currentTimeMillis(),
            sourceLabel = result.sourceLabel,
            followersCount = result.followers.size,
            followingCount = result.following.size,
            unfollowersCount = unfollowerKeys.size,
            fansCount = fanKeys.size,
            mutualsCount = mutualKeys.size,
            newUnfollowersCount = newUnfollowersCount
        )

        dao.saveFullSnapshot(entity, accounts)
    }

    /**
     * Parses the JSON written by the bundled instagram_unfollower.js v2.5.2 script
     * under localStorage key "iu_last_scan_v1" and stores it in local Room history.
     */
    suspend fun saveLiveScanJson(rawJson: String): Pair<Long, Int>? = withContext(Dispatchers.IO) {
        try {
            val root = JSONObject(rawJson)
            val savedAt = root.optLong("savedAt", System.currentTimeMillis())
            val usersArr = root.optJSONArray("users") ?: return@withContext null

            val seen = mutableSetOf<String>()
            val accounts = mutableListOf<SnapshotAccountEntity>()

            for (i in 0 until usersArr.length()) {
                val u = usersArr.optJSONObject(i) ?: continue
                val username = u.optString("username").trim()
                if (username.isEmpty()) continue
                val key = username.lowercase(Locale.ROOT)
                if (!seen.add(key)) continue
                accounts.add(
                    SnapshotAccountEntity(
                        snapshotId = 0L,
                        username = username,
                        href = "https://www.instagram.com/$username/",
                        timestampSec = savedAt / 1000L,
                        relationType = AccountRelation.UNFOLLOWER.name
                    )
                )
            }

            // Avoid duplicating an identical live scan timestamp
            val lastSavedTs = prefs.getLong("last_live_scan_saved_at", 0L)
            if (savedAt > 0L && savedAt == lastSavedTs) {
                return@withContext null
            }

            val prevSnapshot = dao.getLatestSnapshot()
            val prevUnfollowers = if (prevSnapshot != null) {
                dao.getUnfollowerUsernames(prevSnapshot.id).map { it.lowercase(Locale.ROOT) }.toSet()
            } else {
                emptySet()
            }
            val newUnfollowersCount = if (prevSnapshot != null) {
                (seen - prevUnfollowers).size
            } else {
                0
            }

            val entity = SnapshotEntity(
                createdAtMillis = if (savedAt > 0L) savedAt else System.currentTimeMillis(),
                sourceLabel = "Canlı Tarama v2.5.2",
                followersCount = root.optInt("followersCount", 0),
                followingCount = root.optInt("followingCount", accounts.size),
                unfollowersCount = accounts.size,
                fansCount = 0,
                mutualsCount = 0,
                newUnfollowersCount = newUnfollowersCount
            )

            val id = dao.saveFullSnapshot(entity, accounts)
            prefs.edit().putLong("last_live_scan_saved_at", savedAt).apply()
            id to accounts.size
        } catch (_: Exception) {
            null
        }
    }

    suspend fun toggleWhitelist(username: String, currentlyWhitelisted: Boolean) = withContext(Dispatchers.IO) {
        val key = username.lowercase(Locale.ROOT)
        if (currentlyWhitelisted) {
            dao.removeFromWhitelist(key)
        } else {
            dao.addToWhitelist(WhitelistEntity(username = key, addedAtMillis = System.currentTimeMillis()))
        }
    }

    suspend fun addUsernameToWhitelist(rawUsername: String) = withContext(Dispatchers.IO) {
        val clean = rawUsername.trim().removePrefix("@").lowercase(Locale.ROOT)
        if (clean.matches(Regex("^[a-z0-9._]{1,30}$"))) {
            dao.addToWhitelist(WhitelistEntity(username = clean, addedAtMillis = System.currentTimeMillis()))
        }
    }

    suspend fun removeUsernameFromWhitelist(username: String) = withContext(Dispatchers.IO) {
        dao.removeFromWhitelist(username.lowercase(Locale.ROOT))
    }

    suspend fun deleteSnapshot(id: Long) = withContext(Dispatchers.IO) {
        dao.deleteSnapshot(
            SnapshotEntity(
                id = id,
                createdAtMillis = 0L,
                sourceLabel = "",
                followersCount = 0,
                followingCount = 0,
                unfollowersCount = 0,
                fansCount = 0,
                mutualsCount = 0,
                newUnfollowersCount = 0
            )
        )
    }

    suspend fun clearAllSnapshots() = withContext(Dispatchers.IO) {
        dao.clearAllSnapshots()
    }

    suspend fun readUriAsText(uri: Uri): Pair<String?, String?> = withContext(Dispatchers.IO) {
        val name = InstagramExportParser.resolveDisplayName(appContext.contentResolver, uri)
        val text = InstagramExportParser.readTextSafely(appContext.contentResolver, uri)
        name to text
    }

    suspend fun saveScript(name: String, rawCode: String) = withContext(Dispatchers.IO) {
        val output = BuildScriptProcessor.processScript(rawCode)
        dao.insertSavedScript(
            SavedScriptEntity(
                name = name.trim().ifBlank { "instagram-unfollower.js" },
                rawCode = rawCode,
                oneLineOutput = output.oneLine,
                sha256 = output.sha256Hex,
                version = output.detectedVersion,
                charCount = output.charCount,
                updatedAtMillis = System.currentTimeMillis()
            )
        )
    }

    suspend fun deleteScript(script: SavedScriptEntity) = withContext(Dispatchers.IO) {
        dao.deleteSavedScript(script)
    }
}
