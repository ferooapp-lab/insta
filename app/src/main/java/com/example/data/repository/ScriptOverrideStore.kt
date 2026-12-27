package com.example.data.repository

import android.content.Context
import java.io.File
import java.security.MessageDigest

data class ActiveScriptInfo(
    val isCustom: Boolean,
    val sourceLabel: String,
    val version: String?,
    val charCount: Int,
    val byteCount: Int,
    val sha256Short: String,
    val updatedAtMillis: Long
)

/**
 * Persists user-updated JavaScript code safely inside app-private filesDir so
 * large scripts (100 KB–2 MB) never bloat SharedPreferences or Room CursorWindow
 * and take effect immediately without reinstalling the APK.
 */
class ScriptOverrideStore(context: Context) {
    private val appContext = context.applicationContext
    private val prefs = appContext.getSharedPreferences("takip_script_overrides", Context.MODE_PRIVATE)

    private val unfollowerFile: File
        get() = File(appContext.filesDir, "custom_unfollower.js")

    private val automationFile: File
        get() = File(appContext.filesDir, "custom_automation.js")

    companion object {
        const val BUNDLED_UNFOLLOWER_ASSET = "instagram_unfollower.js"
        const val MAX_SCRIPT_BYTES = 2 * 1024 * 1024 // 2 MB UTF-8 guard
        private val versionRegex = Regex("""(?:const|let|var)\s+VERSION\s*=\s*["']([^"']+)["']""")
        private val altVersionRegex = Regex("""\bv(\d+\.\d+(?:\.\d+)?)\b""")
    }

    fun loadBundledUnfollowerJs(): String {
        return appContext.assets.open(BUNDLED_UNFOLLOWER_ASSET)
            .bufferedReader(Charsets.UTF_8)
            .use { it.readText() }
    }

    fun loadActiveUnfollowerJs(): Pair<String, Boolean> {
        val file = unfollowerFile
        if (file.exists() && file.length() > 0L) {
            val text = runCatching { file.readText(Charsets.UTF_8) }.getOrNull()
            if (!text.isNullOrBlank()) {
                return text to true
            }
        }
        return loadBundledUnfollowerJs() to false
    }

    fun loadCustomAutomationJsOrNull(): String? {
        val file = automationFile
        if (!file.exists() || file.length() == 0L) return null
        return runCatching { file.readText(Charsets.UTF_8) }.getOrNull()?.takeIf { it.isNotBlank() }
    }

    fun saveCustomUnfollower(rawCode: String): Result<ActiveScriptInfo> {
        return saveAtomic(
            target = unfollowerFile,
            rawCode = rawCode,
            tsPrefKey = "unfollower_updated_at",
            customLabel = "Özel JS (Güncel)"
        )
    }

    fun resetUnfollower(): ActiveScriptInfo {
        runCatching { if (unfollowerFile.exists()) unfollowerFile.delete() }
        prefs.edit().remove("unfollower_updated_at").apply()
        return getUnfollowerInfo()
    }

    fun saveCustomAutomation(rawCode: String): Result<ActiveScriptInfo> {
        return saveAtomic(
            target = automationFile,
            rawCode = rawCode,
            tsPrefKey = "automation_updated_at",
            customLabel = "Özel Otomasyon JS"
        )
    }

    fun resetAutomation(): ActiveScriptInfo {
        runCatching { if (automationFile.exists()) automationFile.delete() }
        prefs.edit().remove("automation_updated_at").apply()
        return getAutomationInfo()
    }

    fun getUnfollowerInfo(): ActiveScriptInfo {
        val (code, isCustom) = loadActiveUnfollowerJs()
        val updatedAt = if (isCustom) prefs.getLong("unfollower_updated_at", unfollowerFile.lastModified()) else 0L
        return buildInfo(
            code = code,
            isCustom = isCustom,
            sourceLabel = if (isCustom) "Özel JS (Aktif)" else "Gömülü Varsayılan",
            updatedAtMillis = updatedAt
        )
    }

    fun getAutomationInfo(): ActiveScriptInfo {
        val custom = loadCustomAutomationJsOrNull()
        return if (custom != null) {
            buildInfo(
                code = custom,
                isCustom = true,
                sourceLabel = "Özel Otomasyon JS",
                updatedAtMillis = prefs.getLong("automation_updated_at", automationFile.lastModified())
            )
        } else {
            ActiveScriptInfo(
                isCustom = false,
                sourceLabel = "Yerleşik Motor",
                version = "v2.0",
                charCount = 0,
                byteCount = 0,
                sha256Short = "yerleşik",
                updatedAtMillis = 0L
            )
        }
    }

    private fun saveAtomic(
        target: File,
        rawCode: String,
        tsPrefKey: String,
        customLabel: String
    ): Result<ActiveScriptInfo> {
        val cleaned = rawCode.removePrefix("\uFEFF")
        if (cleaned.isBlank()) {
            return Result.failure(IllegalArgumentException("JavaScript kodu boş olamaz."))
        }
        val bytes = cleaned.toByteArray(Charsets.UTF_8)
        if (bytes.size > MAX_SCRIPT_BYTES) {
            return Result.failure(IllegalArgumentException("Kod boyutu 2 MB sınırını aşıyor."))
        }
        return runCatching {
            val tmp = File(target.parentFile, "${target.name}.tmp")
            tmp.writeBytes(bytes)
            if (target.exists()) target.delete()
            if (!tmp.renameTo(target)) {
                tmp.copyTo(target, overwrite = true)
                tmp.delete()
            }
            val now = System.currentTimeMillis()
            prefs.edit().putLong(tsPrefKey, now).apply()
            buildInfo(
                code = cleaned,
                isCustom = true,
                sourceLabel = customLabel,
                updatedAtMillis = now
            )
        }
    }

    private fun buildInfo(
        code: String,
        isCustom: Boolean,
        sourceLabel: String,
        updatedAtMillis: Long
    ): ActiveScriptInfo {
        val bytes = code.toByteArray(Charsets.UTF_8)
        val digest = MessageDigest.getInstance("SHA-256").digest(bytes)
        val shortHash = digest.take(4).joinToString("") { "%02x".format(it) }
        val detected = versionRegex.find(code)?.groupValues?.getOrNull(1)
            ?: altVersionRegex.find(code.take(4000))?.groupValues?.getOrNull(1)
        return ActiveScriptInfo(
            isCustom = isCustom,
            sourceLabel = sourceLabel,
            version = detected?.let { if (it.startsWith("v")) it else "v$it" },
            charCount = code.length,
            byteCount = bytes.size,
            sha256Short = shortHash,
            updatedAtMillis = updatedAtMillis
        )
    }
}
