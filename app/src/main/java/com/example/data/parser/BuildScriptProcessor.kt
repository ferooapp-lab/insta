package com.example.data.parser

import org.json.JSONArray
import org.json.JSONObject
import java.security.MessageDigest

data class ScriptBuildOutput(
    val oneLine: String,
    val charCount: Int,
    val byteCount: Int,
    val sha256Hex: String,
    val detectedVersion: String?,
    val hasTrailingNewline: Boolean = true
)

data class ValidationCheckResult(
    val name: String,
    val passed: Boolean,
    val detail: String
)

/**
 * Faithful Kotlin port of the stripping, SHA-256 hashing, and JSON manifest
 * validation rules defined in the user's attached build_83d09c27.js script.
 */
object BuildScriptProcessor {

    private val commentOnlyLineRegex = Regex("""^\s*//""")
    private val blockCommentRegex = Regex("""/\*[\s\S]*?\*/""")
    private val versionRegex = Regex("""const VERSION = "([^"]+)";""")
    private val semverRegex = Regex("""^\d+\.\d+\.\d+$""")
    private val dateRegex = Regex("""^\d{4}-\d{2}-\d{2}$""")
    private val instagramHandleRegex = Regex("""^[A-Za-z0-9._]{1,30}$""")
    private val githubHandleRegex = Regex("""^[A-Za-z0-9](?:[A-Za-z0-9-]{0,37}[A-Za-z0-9])?$""")

    fun processScript(rawInput: String): ScriptBuildOutput {
        val raw = rawInput.removePrefix("\uFEFF")

        val stripped = raw
            .split(Regex("""\r?\n"""))
            .joinToString("\n") { line ->
                if (commentOnlyLineRegex.containsMatchIn(line)) "" else line
            }
            .replace(blockCommentRegex, " ")

        val oneLine = stripped
            .split(Regex("""\r?\n"""))
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .joinToString(" ")

        val outputWithNewline = oneLine + "\n"
        val utf8Bytes = outputWithNewline.toByteArray(Charsets.UTF_8)
        val digest = MessageDigest.getInstance("SHA-256").digest(utf8Bytes)
        val sha256 = digest.joinToString("") { "%02x".format(it) }
        val detectedVersion = versionRegex.find(raw)?.groupValues?.getOrNull(1)

        return ScriptBuildOutput(
            oneLine = oneLine,
            charCount = oneLine.length,
            byteCount = utf8Bytes.size,
            sha256Hex = sha256,
            detectedVersion = detectedVersion
        )
    }

    fun validateChangelog(jsonText: String): Pair<ValidationCheckResult, String?> {
        if (jsonText.isBlank()) {
            return ValidationCheckResult("changelog.json", false, "Doğrulamak için changelog.json ekleyin.") to null
        }
        return try {
            val entries = JSONArray(jsonText.removePrefix("\uFEFF"))
            if (entries.length() == 0) {
                return ValidationCheckResult("changelog.json", false, "Boş olmayan bir dizi olmalı.") to null
            }
            var prevDate: String? = null
            var latestVersion: String? = null

            for (i in 0 until entries.length()) {
                val entry = entries.optJSONObject(i)
                    ?: return ValidationCheckResult("changelog.json", false, "changelog.json[$i]: nesne olmalı.") to null
                val where = "changelog.json[$i]"
                val version = entry.optString("version")
                val date = entry.optString("date")

                if (!semverRegex.matches(version)) {
                    return ValidationCheckResult("changelog.json", false, "$where: sürüm 1.2.3 biçiminde olmalı.") to null
                }
                if (!dateRegex.matches(date)) {
                    return ValidationCheckResult("changelog.json", false, "$where: tarih YYYY-AA-GG olmalı.") to null
                }
                for (lang in listOf("tr", "en")) {
                    val arr = entry.optJSONArray(lang)
                    if (arr == null || arr.length() == 0) {
                        return ValidationCheckResult("changelog.json", false, "$where: \"$lang\" boş olamaz.") to null
                    }
                    for (j in 0 until arr.length()) {
                        val line = arr.optString(j)
                        if (line.isBlank()) {
                            return ValidationCheckResult("changelog.json", false, "$where: \"$lang\"[$j] metin olmalı.") to null
                        }
                    }
                }
                if (prevDate != null && prevDate < date) {
                    return ValidationCheckResult("changelog.json", false, "En yeniden en eskiye sıralı olmalı.") to null
                }
                prevDate = date
                if (i == 0) latestVersion = version
            }

            ValidationCheckResult(
                name = "changelog.json",
                passed = true,
                detail = "${entries.length()} kayıt, en güncel v$latestVersion"
            ) to latestVersion
        } catch (e: Exception) {
            ValidationCheckResult("changelog.json", false, "Geçersiz JSON: ${e.localizedMessage}") to null
        }
    }

    fun validateVersionSync(
        panelVersion: String?,
        packageJsonText: String?,
        manifestJsonText: String?,
        changelogLatest: String?
    ): List<ValidationCheckResult> {
        val results = mutableListOf<ValidationCheckResult>()

        val pkgVersion = try {
            if (!packageJsonText.isNullOrBlank()) {
                JSONObject(packageJsonText.removePrefix("\uFEFF")).optString("version").ifBlank { null }
            } else null
        } catch (_: Exception) {
            null
        }

        if (!packageJsonText.isNullOrBlank()) {
            when {
                pkgVersion == null -> results.add(
                    ValidationCheckResult("package.json", false, "Geçerli version alanı bulunamadı.")
                )
                panelVersion != null && panelVersion != pkgVersion -> results.add(
                    ValidationCheckResult("Panel ↔ package.json", false, "Panel ($panelVersion) ≠ package.json ($pkgVersion)")
                )
                changelogLatest != null && pkgVersion != changelogLatest -> results.add(
                    ValidationCheckResult("package.json ↔ changelog", false, "package.json ($pkgVersion) ≠ changelog ($changelogLatest)")
                )
                else -> results.add(
                    ValidationCheckResult("package.json", true, "Sürüm eşleşti: v$pkgVersion")
                )
            }
        }

        if (!manifestJsonText.isNullOrBlank()) {
            val manifestVersion = try {
                JSONObject(manifestJsonText.removePrefix("\uFEFF")).optString("version").ifBlank { null }
            } catch (_: Exception) {
                null
            }
            when {
                manifestVersion == null -> results.add(
                    ValidationCheckResult("manifest.json", false, "Geçerli version alanı bulunamadı.")
                )
                changelogLatest != null && manifestVersion != changelogLatest -> results.add(
                    ValidationCheckResult("manifest.json ↔ changelog", false, "manifest ($manifestVersion) ≠ changelog ($changelogLatest)")
                )
                else -> results.add(
                    ValidationCheckResult("manifest.json", true, "Uzantı sürümü eşleşti: v$manifestVersion")
                )
            }
        }

        return results
    }

    fun validateSponsors(jsonText: String): ValidationCheckResult {
        if (jsonText.isBlank()) {
            return ValidationCheckResult("sponsors.json", false, "Doğrulamak için sponsors.json ekleyin.")
        }
        return try {
            val sponsors = JSONArray(jsonText.removePrefix("\uFEFF"))
            if (sponsors.length() > 10) {
                return ValidationCheckResult("sponsors.json", false, "${sponsors.length()} kayıt var; sınır en fazla 10.")
            }
            for (i in 0 until sponsors.length()) {
                val sponsor = sponsors.optJSONObject(i)
                    ?: return ValidationCheckResult("sponsors.json", false, "sponsors.json[$i]: nesne olmalı.")
                val where = "sponsors.json[$i]"
                val name = sponsor.optString("name")
                if (name.isBlank()) {
                    return ValidationCheckResult("sponsors.json", false, "$where: name boş olamaz.")
                }
                val hasIg = sponsor.has("instagram") && !sponsor.isNull("instagram")
                val hasGh = sponsor.has("github") && !sponsor.isNull("github")
                if (!hasIg && !hasGh) {
                    return ValidationCheckResult("sponsors.json", false, "$where: instagram veya github gerekli.")
                }
                if (hasIg) {
                    val ig = sponsor.optString("instagram")
                    if (!instagramHandleRegex.matches(ig)) {
                        return ValidationCheckResult("sponsors.json", false, "$where: geçersiz Instagram adı ($ig).")
                    }
                }
                if (hasGh) {
                    val gh = sponsor.optString("github")
                    if (!githubHandleRegex.matches(gh)) {
                        return ValidationCheckResult("sponsors.json", false, "$where: geçersiz GitHub adı ($gh).")
                    }
                }
            }
            ValidationCheckResult("sponsors.json", true, "${sponsors.length()}/10 sponsor yuvası geçerli.")
        } catch (e: Exception) {
            ValidationCheckResult("sponsors.json", false, "Geçersiz JSON: ${e.localizedMessage}")
        }
    }
}
