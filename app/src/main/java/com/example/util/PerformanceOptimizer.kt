package com.example.util

import android.content.Context
import coil.imageLoader
import com.example.data.content.FeatureCatalogData
import com.example.data.model.DeviceSpeedSnapshot
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

/**
 * Real device performance telemetry and non-destructive cache optimizer.
 * Never touches user logins, cookies, Room database, or saved gallery media.
 */
object PerformanceOptimizer {

    suspend fun inspectDevice(context: Context): DeviceSpeedSnapshot = withContext(Dispatchers.IO) {
        val rt = Runtime.getRuntime()
        val maxBytes = rt.maxMemory()
        val usedBytes = (rt.totalMemory() - rt.freeMemory()).coerceAtLeast(0L)
        val cacheTotal = folderSize(context.cacheDir)
        val imgCache = folderSize(File(context.cacheDir, "image_cache"))
        DeviceSpeedSnapshot(
            usedRamMb = usedBytes / (1024L * 1024L),
            maxRamMb = (maxBytes / (1024L * 1024L)).coerceAtLeast(1L),
            cacheSizeBytes = cacheTotal,
            imageCacheBytes = imgCache,
            catalogFeatureCount = FeatureCatalogData.entries.size
        )
    }

    /**
     * Clears Coil memory/disk image cache and temp export cache on Dispatchers.IO.
     * Returns approximate freed bytes.
     */
    @OptIn(coil.annotation.ExperimentalCoilApi::class)
    suspend fun clearCachesSafely(context: Context): Long = withContext(Dispatchers.IO) {
        val before = folderSize(context.cacheDir)
        runCatching {
            val loader = context.imageLoader
            loader.memoryCache?.clear()
            loader.diskCache?.clear()
        }
        runCatching { deleteChildren(File(context.cacheDir, "image_cache")) }
        runCatching { deleteChildren(File(context.cacheDir, "reports")) }
        runCatching { deleteChildren(File(context.cacheDir, "exports")) }
        System.gc()
        val after = folderSize(context.cacheDir)
        (before - after).coerceAtLeast(0L)
    }

    private fun folderSize(dir: File?): Long {
        if (dir == null || !dir.exists()) return 0L
        if (dir.isFile) return dir.length()
        var sum = 0L
        dir.listFiles()?.forEach { child ->
            sum += folderSize(child)
        }
        return sum
    }

    private fun deleteChildren(dir: File?) {
        if (dir == null || !dir.exists()) return
        dir.listFiles()?.forEach { child ->
            runCatching { child.deleteRecursively() }
        }
    }
}
