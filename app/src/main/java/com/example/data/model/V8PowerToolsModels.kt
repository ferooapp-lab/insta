package com.example.data.model

enum class PowerToolTab(val label: String) {
    SPEED("Hız"),
    CALC("Hesap"),
    HOOKS("Kancalar"),
    CTA("CTA"),
    REPLIES("DM/Yanıt"),
    STORIES("Hikaye"),
    CAROUSEL("Slayt"),
    CHECKS("Kontrol"),
    FORMAT("Biçim")
}

data class PowerTemplateItem(
    val id: String,
    val category: PowerToolTab,
    val title: String,
    val content: String,
    val tag: String = ""
)

data class PowerChecklistItem(
    val id: String,
    val group: String,
    val title: String,
    val tip: String
)

data class DeviceSpeedSnapshot(
    val usedRamMb: Long = 0L,
    val maxRamMb: Long = 1L,
    val cacheSizeBytes: Long = 0L,
    val imageCacheBytes: Long = 0L,
    val catalogFeatureCount: Int = 0
) {
    val ramUsageFraction: Float
        get() = (usedRamMb.toFloat() / maxRamMb.coerceAtLeast(1L).toFloat()).coerceIn(0f, 1f)
}
