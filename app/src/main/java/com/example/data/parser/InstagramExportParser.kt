package com.example.data.parser

import android.content.ContentResolver
import android.net.Uri
import android.provider.OpenableColumns
import com.example.data.model.AccountItem
import com.example.data.model.ImportResult
import com.example.data.model.ParsedAccount
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedInputStream
import java.io.ByteArrayOutputStream
import java.nio.charset.StandardCharsets
import java.util.Locale
import java.util.zip.ZipInputStream

object InstagramExportParser {

    private const val MAX_FILE_BYTES = 50L * 1024L * 1024L

    fun parseUris(
        contentResolver: ContentResolver,
        uris: List<Uri>,
        existingFollowers: Map<String, ParsedAccount> = emptyMap(),
        existingFollowing: Map<String, ParsedAccount> = emptyMap()
    ): ImportResult {
        if (uris.isEmpty()) {
            return ImportResult.Error("Herhangi bir dosya seçilmedi.")
        }

        val followers = existingFollowers.toMutableMap()
        val following = existingFollowing.toMutableMap()
        val warnings = mutableListOf<String>()
        var foundFollowersFile = existingFollowers.isNotEmpty()
        var foundFollowingFile = existingFollowing.isNotEmpty()
        val labels = mutableListOf<String>()

        for (uri in uris) {
            val fileName = resolveDisplayName(contentResolver, uri) ?: "dosya"
            val lower = fileName.lowercase(Locale.ROOT)
            val isZip = lower.endsWith(".zip") ||
                (contentResolver.getType(uri)?.contains("zip", ignoreCase = true) == true)

            try {
                if (isZip) {
                    val zipOutcome = parseZipUri(contentResolver, uri, followers, following)
                    foundFollowersFile = foundFollowersFile || zipOutcome.foundFollowers
                    foundFollowingFile = foundFollowingFile || zipOutcome.foundFollowing
                    warnings.addAll(zipOutcome.warnings)
                    labels.add(fileName)
                } else {
                    val text = readTextSafely(contentResolver, uri)
                        ?: return ImportResult.Error("\"$fileName\" okunamadı veya çok büyük.")
                    val classified = parseJsonContent(text, fileName, followers, following)
                    when (classified) {
                        JsonKind.FOLLOWERS -> foundFollowersFile = true
                        JsonKind.FOLLOWING -> foundFollowingFile = true
                        JsonKind.UNKNOWN -> warnings.add("\"$fileName\" takipçi/takip edilen şemasıyla eşleşmedi.")
                    }
                    labels.add(fileName)
                }
            } catch (e: Exception) {
                warnings.add("\"$fileName\" işlenirken hata: ${e.localizedMessage ?: "Bilinmeyen hata"}")
            }
        }

        val sourceLabel = labels.distinct().take(2).joinToString(" + ").ifBlank { "Instagram Dışa Aktarma" }

        return when {
            foundFollowersFile && foundFollowingFile && (followers.isNotEmpty() || following.isNotEmpty()) -> {
                ImportResult.Success(
                    sourceLabel = sourceLabel,
                    followers = followers,
                    following = following,
                    warnings = warnings
                )
            }
            foundFollowersFile && !foundFollowingFile -> {
                ImportResult.Partial(
                    followers = followers,
                    following = following,
                    message = "${followers.size} takipçi yüklendi. Şimdi karşılaştırmak için \"following.json\" dosyasını da seçin."
                )
            }
            !foundFollowersFile && foundFollowingFile -> {
                ImportResult.Partial(
                    followers = followers,
                    following = following,
                    message = "${following.size} takip edilen yüklendi. Şimdi \"followers_1.json\" dosyasını da seçin."
                )
            }
            else -> {
                ImportResult.Error(
                    warnings.firstOrNull()
                        ?: "Seçilen dosyalarda followers_1.json veya following.json verisi bulunamadı."
                )
            }
        }
    }

    private data class ZipOutcome(
        val foundFollowers: Boolean,
        val foundFollowing: Boolean,
        val warnings: List<String>
    )

    private enum class JsonKind { FOLLOWERS, FOLLOWING, UNKNOWN }

    private fun parseZipUri(
        contentResolver: ContentResolver,
        uri: Uri,
        followersOut: MutableMap<String, ParsedAccount>,
        followingOut: MutableMap<String, ParsedAccount>
    ): ZipOutcome {
        var foundFollowers = false
        var foundFollowing = false
        val warnings = mutableListOf<String>()

        contentResolver.openInputStream(uri)?.use { raw ->
            ZipInputStream(BufferedInputStream(raw)).use { zis ->
                var entry = zis.nextEntry
                while (entry != null) {
                    if (!entry.isDirectory) {
                        val name = entry.name.lowercase(Locale.ROOT)
                        val simpleName = name.substringAfterLast('/')
                        val isFollowersJson = simpleName.startsWith("followers") && simpleName.endsWith(".json")
                        val isFollowingJson = (simpleName == "following.json" || simpleName.startsWith("following_")) &&
                            simpleName.endsWith(".json")

                        if (isFollowersJson || isFollowingJson) {
                            val content = readZipEntryText(zis)
                            if (content != null) {
                                val kind = parseJsonContent(content, simpleName, followersOut, followingOut)
                                if (kind == JsonKind.FOLLOWERS) foundFollowers = true
                                if (kind == JsonKind.FOLLOWING) foundFollowing = true
                            } else {
                                warnings.add("$simpleName boyut sınırını aştığı için atlandı.")
                            }
                        }
                    }
                    zis.closeEntry()
                    entry = zis.nextEntry
                }
            }
        }

        return ZipOutcome(foundFollowers, foundFollowing, warnings)
    }

    private fun parseJsonContent(
        rawText: String,
        fileName: String,
        followersOut: MutableMap<String, ParsedAccount>,
        followingOut: MutableMap<String, ParsedAccount>
    ): JsonKind {
        val cleaned = rawText.removePrefix("\uFEFF").trim()
        if (cleaned.isEmpty()) return JsonKind.UNKNOWN
        val lowerName = fileName.lowercase(Locale.ROOT)

        return if (cleaned.startsWith("{")) {
            val obj = JSONObject(cleaned)
            when {
                obj.has("relationships_following") -> {
                    extractAccounts(obj.optJSONArray("relationships_following"), followingOut)
                    JsonKind.FOLLOWING
                }
                obj.has("relationships_followers") -> {
                    extractAccounts(obj.optJSONArray("relationships_followers"), followersOut)
                    JsonKind.FOLLOWERS
                }
                else -> JsonKind.UNKNOWN
            }
        } else if (cleaned.startsWith("[")) {
            val arr = JSONArray(cleaned)
            when {
                lowerName.contains("following") -> {
                    extractAccounts(arr, followingOut)
                    JsonKind.FOLLOWING
                }
                lowerName.contains("follower") -> {
                    extractAccounts(arr, followersOut)
                    JsonKind.FOLLOWERS
                }
                else -> {
                    // Fallback: default root arrays to followers only if it resembles Instagram schema
                    val temp = mutableMapOf<String, ParsedAccount>()
                    extractAccounts(arr, temp)
                    if (temp.isNotEmpty()) {
                        followersOut.putAll(temp)
                        JsonKind.FOLLOWERS
                    } else {
                        JsonKind.UNKNOWN
                    }
                }
            }
        } else {
            JsonKind.UNKNOWN
        }
    }

    private fun extractAccounts(array: JSONArray?, out: MutableMap<String, ParsedAccount>) {
        if (array == null) return
        for (i in 0 until array.length()) {
            val item = array.optJSONObject(i) ?: continue
            val titleUsername = item.optString("title").trim()
            val stringList = item.optJSONArray("string_list_data")
            val firstEntry = stringList?.optJSONObject(0)

            val valueUsername = firstEntry?.optString("value")?.trim().orEmpty()
            val rawHref = firstEntry?.optString("href")?.trim().orEmpty()
            val timestamp = firstEntry?.optLong("timestamp", 0L) ?: 0L

            val username = when {
                valueUsername.isNotEmpty() -> valueUsername
                titleUsername.isNotEmpty() -> titleUsername
                rawHref.contains("instagram.com/") -> {
                    rawHref.substringAfter("instagram.com/")
                        .removePrefix("_u/")
                        .substringBefore('/')
                        .substringBefore('?')
                        .trim()
                }
                else -> ""
            }

            if (username.isNotEmpty()) {
                val safeHref = if (rawHref.startsWith("https://")) {
                    rawHref
                } else {
                    "https://www.instagram.com/$username/"
                }
                val key = username.lowercase(Locale.ROOT)
                val existing = out[key]
                if (existing == null || timestamp > existing.timestampSec) {
                    out[key] = ParsedAccount(
                        username = username,
                        href = safeHref,
                        timestampSec = timestamp
                    )
                }
            }
        }
    }

    fun buildCsv(items: List<AccountItem>, label: String): String {
        val sb = StringBuilder()
        sb.append('\uFEFF')
        sb.append("KullaniciAdi,Kategori,BeyazListe,ProfilLinki,ZamanDamgasi\n")
        for (item in items) {
            val escapedUser = "\"${item.username.replace("\"", "\"\"")}\""
            val escapedLabel = "\"${label.replace("\"", "\"\"")}\""
            val wl = if (item.isWhitelisted) "Evet" else "Hayir"
            val escapedHref = "\"${item.href.replace("\"", "\"\"")}\""
            sb.append("$escapedUser,$escapedLabel,$wl,$escapedHref,${item.timestampSec}\n")
        }
        return sb.toString()
    }

    fun resolveDisplayName(contentResolver: ContentResolver, uri: Uri): String? {
        return try {
            contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (idx >= 0) cursor.getString(idx) else null
                } else null
            }
        } catch (_: Exception) {
            null
        }
    }

    fun readTextSafely(contentResolver: ContentResolver, uri: Uri): String? {
        return contentResolver.openInputStream(uri)?.use { stream ->
            val out = ByteArrayOutputStream()
            val buffer = ByteArray(8192)
            var total = 0L
            while (true) {
                val read = stream.read(buffer)
                if (read <= 0) break
                total += read
                if (total > MAX_FILE_BYTES) return null
                out.write(buffer, 0, read)
            }
            out.toString(StandardCharsets.UTF_8.name())
        }
    }

    private fun readZipEntryText(zis: ZipInputStream): String? {
        val out = ByteArrayOutputStream()
        val buffer = ByteArray(8192)
        var total = 0L
        while (true) {
            val read = zis.read(buffer)
            if (read <= 0) break
            total += read
            if (total > MAX_FILE_BYTES) return null
            out.write(buffer, 0, read)
        }
        return out.toString(StandardCharsets.UTF_8.name())
    }
}
