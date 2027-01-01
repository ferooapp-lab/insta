package com.example.data.model

import java.util.UUID

enum class DetectedMediaType {
    IMAGE,
    VIDEO
}

data class DetectedMediaItem(
    val id: String = UUID.randomUUID().toString(),
    val url: String,
    val type: DetectedMediaType,
    val author: String = "",
    val caption: String = "",
    val width: Int = 0,
    val height: Int = 0,
    val isSelected: Boolean = true,
    val posterUrl: String = "",
    val sourceLabel: String = "",
    val lastError: String = ""
)

data class DownloadedMediaRecord(
    val id: String = UUID.randomUUID().toString(),
    val fileName: String,
    val mediaType: DetectedMediaType,
    val contentUri: String,
    val sourceUrl: String,
    val author: String = "",
    val sizeBytes: Long = 0L,
    val downloadedAtMillis: Long = System.currentTimeMillis(),
    val posterUrl: String = "",
    val resolution: String = ""
)

data class QuickContentNote(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val body: String,
    val category: String = "Fikir",
    val pinned: Boolean = false,
    val updatedAtMillis: Long = System.currentTimeMillis()
)

data class GiveawayResult(
    val winners: List<String> = emptyList(),
    val backups: List<String> = emptyList(),
    val totalEntries: Int = 0,
    val uniqueEntries: Int = 0,
    val drawnAtMillis: Long = System.currentTimeMillis()
)

enum class AspectRatioGuide(val label: String, val ratioW: Float, val ratioH: Float, val recommendedPx: String) {
    SQUARE("1:1 Kare", 1f, 1f, "1080 × 1080 px"),
    PORTRAIT("4:5 Dikey", 4f, 5f, "1080 × 1350 px"),
    REELS("9:16 Reels", 9f, 16f, "1080 × 1920 px"),
    LANDSCAPE("16:9 Yatay", 16f, 9f, "1920 × 1080 px")
}
