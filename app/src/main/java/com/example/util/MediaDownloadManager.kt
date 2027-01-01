package com.example.util

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.webkit.CookieManager
import androidx.core.content.FileProvider
import com.example.data.model.DetectedMediaItem
import com.example.data.model.DetectedMediaType
import com.example.data.model.DownloadedMediaRecord
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.BufferedInputStream
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Zero-permission photo & video downloader v7.0 using Android MediaStore on API 29+
 * and persistent app-scoped Pictures/Movies + FileProvider on API 24-28.
 *
 * Includes manual redirect handling with host-scoped cookie forwarding,
 * HTML/JSON login-wall rejection, 0-byte guards, and magic-byte format detection.
 */
object MediaDownloadManager {

    private const val MAX_BYTES = 100L * 1024L * 1024L // 100 MB safety cap
    private const val MAX_REDIRECTS = 6
    private const val MOBILE_UA =
        "Mozilla/5.0 (Linux; Android 14; Pixel 8) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Mobile Safari/537.36"

    private val allowedCookieHosts = listOf(
        "instagram.com",
        "cdninstagram.com",
        "fbcdn.net"
    )

    private val trackingParams = setOf(
        "igsh", "igshid", "utm_source", "utm_medium", "utm_campaign",
        "utm_term", "utm_content", "fbclid", "gclid", "ref", "s"
    )

    private fun isAllowedCookieHost(host: String): Boolean {
        val h = host.lowercase(Locale.ROOT)
        return allowedCookieHosts.any { h == it || h.endsWith(".$it") }
    }

    /**
     * Strips tracking query parameters (?igsh=, ?utm_*, ?fbclid=) while keeping functional tokens.
     */
    fun cleanTrackingParams(rawUrl: String): String {
        val trimmed = rawUrl.trim()
        val parsed = runCatching { Uri.parse(trimmed) }.getOrNull() ?: return trimmed
        if (parsed.scheme.isNullOrBlank() || parsed.host.isNullOrBlank()) return trimmed
        val params = parsed.queryParameterNames
        if (params.isEmpty()) return trimmed
        val kept = params.filterNot { it.lowercase(Locale.ROOT) in trackingParams }
        if (kept.size == params.size) return trimmed
        val builder = parsed.buildUpon().clearQuery()
        kept.forEach { key ->
            parsed.getQueryParameters(key).forEach { value ->
                builder.appendQueryParameter(key, value)
            }
        }
        return builder.build().toString()
    }

    /**
     * Normalizes instagr.am / m.instagram.com / /reels/ links into canonical www.instagram.com URLs.
     */
    fun normalizeInstagramUrl(rawUrl: String): String {
        val cleaned = cleanTrackingParams(rawUrl.trim())
        val parsed = runCatching { Uri.parse(cleaned) }.getOrNull() ?: return cleaned
        val host = parsed.host?.lowercase(Locale.ROOT).orEmpty()
        val isIg = host == "instagram.com" || host == "m.instagram.com" ||
            host == "www.instagram.com" || host == "instagr.am"
        if (!isIg) return cleaned
        val path = parsed.path.orEmpty().replace(Regex("^/reels/"), "/reel/")
        return "https://www.instagram.com$path" + (parsed.encodedQuery?.takeIf { it.isNotBlank() }?.let { "?$it" } ?: "")
    }

    fun isInstagramMediaPageUrl(rawUrl: String): Boolean {
        val lower = rawUrl.trim().lowercase(Locale.ROOT)
        val hasIgHost = lower.contains("instagram.com") || lower.contains("instagr.am")
        if (!hasIgHost) return false
        return lower.contains("/p/") ||
            lower.contains("/reel/") ||
            lower.contains("/reels/") ||
            lower.contains("/stories/") ||
            lower.contains("/tv/")
    }

    /**
     * Checks if a raw URL points directly to a downloadable binary media resource.
     */
    fun isLikelyDirectMediaUrl(rawUrl: String): Boolean {
        val lower = rawUrl.trim().lowercase(Locale.ROOT)
        val pathOnly = lower.substringBefore("?").substringBefore("#")
        return pathOnly.endsWith(".jpg") || pathOnly.endsWith(".jpeg") ||
            pathOnly.endsWith(".png") || pathOnly.endsWith(".webp") ||
            pathOnly.endsWith(".mp4") || pathOnly.endsWith(".webm") ||
            pathOnly.endsWith(".mov") || pathOnly.endsWith(".gif") ||
            lower.contains("cdninstagram.com") || lower.contains("fbcdn.net")
    }

    private fun openWithRedirects(
        startUrl: String,
        acceptHeader: String,
        secFetchDest: String
    ): Pair<HttpURLConnection, String> {
        var current = startUrl.trim()
        val cookies = runCatching {
            CookieManager.getInstance().getCookie("https://www.instagram.com/")
        }.getOrNull()

        repeat(MAX_REDIRECTS + 1) { hop ->
            val parsed = Uri.parse(current)
            val scheme = parsed.scheme?.lowercase(Locale.ROOT).orEmpty()
            require(scheme == "https" || scheme == "http") { "Yalnızca http/https medya bağlantıları desteklenir." }
            val host = parsed.host?.lowercase(Locale.ROOT).orEmpty()
            require(host.isNotBlank()) { "Geçersiz bağlantı adresi." }

            val conn = (URL(current).openConnection() as HttpURLConnection).apply {
                connectTimeout = 15_000
                readTimeout = 35_000
                instanceFollowRedirects = false
                setRequestProperty("User-Agent", MOBILE_UA)
                setRequestProperty("Accept", acceptHeader)
                setRequestProperty("Accept-Language", "tr-TR,tr;q=0.9,en-US;q=0.8,en;q=0.7")
                setRequestProperty("Sec-Fetch-Dest", secFetchDest)
                setRequestProperty("Sec-Fetch-Mode", "no-cors")
                setRequestProperty("Sec-Fetch-Site", "cross-site")
                if (isAllowedCookieHost(host)) {
                    if (!cookies.isNullOrBlank()) {
                        setRequestProperty("Cookie", cookies)
                    }
                    setRequestProperty("Referer", "https://www.instagram.com/")
                    setRequestProperty("Origin", "https://www.instagram.com")
                }
            }

            conn.connect()
            val code = conn.responseCode
            if (code in 300..399) {
                val location = conn.getHeaderField("Location").orEmpty()
                conn.disconnect()
                require(location.isNotBlank()) { "Yönlendirme adresi boş döndü (HTTP $code)." }
                current = URL(URL(current), location).toString()
                if (hop == MAX_REDIRECTS) {
                    error("Çok fazla yönlendirme nedeniyle indirme durduruldu.")
                }
            } else {
                return conn to current
            }
        }
        error("Bağlantı çözümlenemedi.")
    }

    suspend fun downloadMedia(
        context: Context,
        item: DetectedMediaItem,
        onProgress: (Int) -> Unit = {}
    ): Result<DownloadedMediaRecord> = withContext(Dispatchers.IO) {
        runCatching {
            val trimmed = item.url.trim()
            val dest = if (item.type == DetectedMediaType.VIDEO) "video" else "image"
            val accept = if (item.type == DetectedMediaType.VIDEO) {
                "video/webm,video/mp4,video/*;q=0.9,*/*;q=0.5"
            } else {
                "image/avif,image/webp,image/apng,image/jpeg,image/png,image/*;q=0.8,*/*;q=0.5"
            }
            val (conn, finalUrl) = openWithRedirects(trimmed, accept, dest)

            try {
                val code = conn.responseCode
                when (code) {
                    401, 403 -> error("Erişim reddedildi (HTTP $code). Instagram'da oturum açıp gönderiyi tekrar yakalayın.")
                    404, 410 -> error("Medya bağlantısının süresi dolmuş (HTTP $code). Sayfadan yeniden yakalayın.")
                    in 200..299 -> Unit
                    else -> error("İndirme başarısız (HTTP $code).")
                }

                val contentType = conn.contentType?.lowercase(Locale.ROOT).orEmpty()
                if (contentType.contains("text/html") ||
                    contentType.contains("application/json") ||
                    contentType.contains("text/plain") ||
                    contentType.contains("javascript")
                ) {
                    error("Sunucu medya yerine web sayfası döndürdü. Instagram bağlantısını 'Tarayıcıda Açıp Otomatik Yakala' ile indirin.")
                }

                val contentLength = conn.contentLengthLong.takeIf { it > 0 } ?: -1L
                require(contentLength <= MAX_BYTES) { "Dosya boyutu 100 MB sınırını aşıyor." }

                val buffered = BufferedInputStream(conn.inputStream, 16 * 1024)
                val sniffed = sniffMimeAndExt(buffered, contentType, finalUrl, item.type)
                val resolvedType = if (sniffed.first.startsWith("video/")) {
                    DetectedMediaType.VIDEO
                } else {
                    DetectedMediaType.IMAGE
                }

                val stamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
                val authorSlug = item.author
                    .lowercase(Locale.ROOT)
                    .replace(Regex("[^a-z0-9._]"), "")
                    .take(18)
                    .ifBlank { "media" }
                val fileName = "TakipAnaliz_${authorSlug}_${stamp}_${(100..999).random()}.${sniffed.second}"

                val savedUriAndBytes = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    saveViaMediaStore(context, buffered, fileName, sniffed.first, resolvedType, contentLength, onProgress)
                } else {
                    saveViaAppScopedStorage(context, buffered, fileName, resolvedType, contentLength, onProgress)
                }

                require(savedUriAndBytes.second > 0L) { "İndirilen dosya boş (0 bayt). Yeniden deneyin." }

                val resLabel = if (item.width > 0 && item.height > 0) "${item.width}×${item.height}" else ""

                DownloadedMediaRecord(
                    fileName = fileName,
                    mediaType = resolvedType,
                    contentUri = savedUriAndBytes.first.toString(),
                    sourceUrl = finalUrl,
                    author = item.author,
                    sizeBytes = savedUriAndBytes.second,
                    posterUrl = item.posterUrl,
                    resolution = resLabel
                )
            } finally {
                conn.disconnect()
            }
        }
    }

    /**
     * Reads up to 16 header bytes to identify HTML masquerading or missing Content-Type headers.
     */
    private fun sniffMimeAndExt(
        stream: BufferedInputStream,
        contentType: String,
        url: String,
        hint: DetectedMediaType
    ): Pair<String, String> {
        stream.mark(32)
        val header = ByteArray(16)
        val read = stream.read(header)
        stream.reset()

        if (read >= 4) {
            val b0 = header[0].toInt() and 0xFF
            val b1 = header[1].toInt() and 0xFF
            val b2 = header[2].toInt() and 0xFF
            val b3 = header[3].toInt() and 0xFF

            val asciiHead = String(header, 0, read.coerceAtMost(12), Charsets.ISO_8859_1).lowercase(Locale.ROOT)
            if (asciiHead.startsWith("<!doctype") || asciiHead.startsWith("<html") || asciiHead.startsWith("{\"")) {
                error("Bağlantı geçerli bir medya dosyası değil (giriş veya hata sayfası döndü).")
            }

            // JPEG: FF D8 FF
            if (b0 == 0xFF && b1 == 0xD8 && b2 == 0xFF) return "image/jpeg" to "jpg"
            // PNG: 89 50 4E 47
            if (b0 == 0x89 && b1 == 0x50 && b2 == 0x4E && b3 == 0x47) return "image/png" to "png"
            // GIF: GIF8
            if (asciiHead.startsWith("gif8")) return "image/gif" to "gif"
            // WEBP: RIFF....WEBP
            if (read >= 12 && asciiHead.startsWith("riff") &&
                String(header, 8, 4, Charsets.ISO_8859_1) == "WEBP"
            ) return "image/webp" to "webp"
            // MP4 / MOV: ....ftyp
            if (read >= 8 && String(header, 4, 4, Charsets.ISO_8859_1) == "ftyp") return "video/mp4" to "mp4"
            // WebM / MKV: 1A 45 DF A3
            if (b0 == 0x1A && b1 == 0x45 && b2 == 0xDF && b3 == 0xA3) return "video/webm" to "webm"
        }

        val isVideo = hint == DetectedMediaType.VIDEO ||
            contentType.startsWith("video/") ||
            url.contains(".mp4", ignoreCase = true) ||
            url.contains(".webm", ignoreCase = true)

        return when {
            contentType.contains("webm") -> "video/webm" to "webm"
            isVideo -> "video/mp4" to "mp4"
            contentType.contains("png") -> "image/png" to "png"
            contentType.contains("webp") -> "image/webp" to "webp"
            contentType.contains("gif") -> "image/gif" to "gif"
            else -> "image/jpeg" to "jpg"
        }
    }

    private fun saveViaMediaStore(
        context: Context,
        input: InputStream,
        fileName: String,
        mime: String,
        type: DetectedMediaType,
        expectedLen: Long,
        onProgress: (Int) -> Unit
    ): Pair<Uri, Long> {
        val resolver = context.contentResolver
        val collection = if (type == DetectedMediaType.VIDEO) {
            MediaStore.Video.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
        } else {
            MediaStore.Images.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
        }
        val relPath = if (type == DetectedMediaType.VIDEO) {
            "${Environment.DIRECTORY_MOVIES}/TakipAnaliz"
        } else {
            "${Environment.DIRECTORY_PICTURES}/TakipAnaliz"
        }
        val values = ContentValues().apply {
            put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
            put(MediaStore.MediaColumns.MIME_TYPE, mime)
            put(MediaStore.MediaColumns.RELATIVE_PATH, relPath)
            put(MediaStore.MediaColumns.IS_PENDING, 1)
        }
        val uri = resolver.insert(collection, values)
            ?: error("Galeriye kayıt açılamadı.")

        var totalBytes = 0L
        try {
            resolver.openOutputStream(uri)?.use { out ->
                input.use { src ->
                    val buf = ByteArray(16 * 1024)
                    var read: Int
                    while (src.read(buf).also { read = it } != -1) {
                        totalBytes += read
                        require(totalBytes <= MAX_BYTES) { "Dosya boyutu 100 MB sınırını aşıyor." }
                        out.write(buf, 0, read)
                        if (expectedLen > 0) {
                            onProgress(((totalBytes * 100) / expectedLen).toInt().coerceIn(0, 99))
                        }
                    }
                }
            } ?: error("Medya çıktısı yazılamadı.")

            require(totalBytes > 0L) { "Boş dosya alındı." }
            values.clear()
            values.put(MediaStore.MediaColumns.IS_PENDING, 0)
            resolver.update(uri, values, null, null)
            onProgress(100)
            return uri to totalBytes
        } catch (t: Throwable) {
            runCatching { resolver.delete(uri, null, null) }
            throw t
        }
    }

    private fun saveViaAppScopedStorage(
        context: Context,
        input: InputStream,
        fileName: String,
        type: DetectedMediaType,
        expectedLen: Long,
        onProgress: (Int) -> Unit
    ): Pair<Uri, Long> {
        val envDir = if (type == DetectedMediaType.VIDEO) {
            Environment.DIRECTORY_MOVIES
        } else {
            Environment.DIRECTORY_PICTURES
        }
        val baseDir = context.getExternalFilesDir(envDir) ?: File(context.cacheDir, "exports")
        val dir = File(baseDir, "TakipAnaliz").apply { mkdirs() }
        val file = File(dir, fileName)
        var totalBytes = 0L
        try {
            FileOutputStream(file).use { out ->
                input.use { src ->
                    val buf = ByteArray(16 * 1024)
                    var read: Int
                    while (src.read(buf).also { read = it } != -1) {
                        totalBytes += read
                        require(totalBytes <= MAX_BYTES) { "Dosya boyutu 100 MB sınırını aşıyor." }
                        out.write(buf, 0, read)
                        if (expectedLen > 0) {
                            onProgress(((totalBytes * 100) / expectedLen).toInt().coerceIn(0, 99))
                        }
                    }
                }
            }
            require(totalBytes > 0L) { "Boş dosya alındı." }
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
            onProgress(100)
            return uri to totalBytes
        } catch (t: Throwable) {
            runCatching { file.delete() }
            throw t
        }
    }

    fun recordExists(context: Context, record: DownloadedMediaRecord): Boolean {
        return runCatching {
            val uri = Uri.parse(record.contentUri)
            context.contentResolver.openAssetFileDescriptor(uri, "r")?.use { fd ->
                fd.length != 0L
            } ?: false
        }.getOrDefault(false)
    }

    fun shareRecord(context: Context, record: DownloadedMediaRecord): Result<Unit> = runCatching {
        val uri = Uri.parse(record.contentUri)
        val mime = if (record.mediaType == DetectedMediaType.VIDEO) "video/*" else "image/*"
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = mime
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, record.fileName))
    }

    fun openRecord(context: Context, record: DownloadedMediaRecord): Result<Unit> = runCatching {
        val uri = Uri.parse(record.contentUri)
        val mime = if (record.mediaType == DetectedMediaType.VIDEO) "video/*" else "image/*"
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, mime)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, record.fileName))
    }

    fun deleteRecordMedia(context: Context, record: DownloadedMediaRecord) {
        runCatching {
            val uri = Uri.parse(record.contentUri)
            context.contentResolver.delete(uri, null, null)
        }
    }

    fun formatBytes(bytes: Long): String = when {
        bytes <= 0L -> "—"
        bytes < 1024L -> "$bytes B"
        bytes < 1024L * 1024L -> String.format(Locale.US, "%.1f KB", bytes / 1024.0)
        else -> String.format(Locale.US, "%.2f MB", bytes / (1024.0 * 1024.0))
    }
}
