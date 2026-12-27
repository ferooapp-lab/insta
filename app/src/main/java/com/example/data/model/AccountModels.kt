package com.example.data.model

enum class AccountRelation {
    UNFOLLOWER,
    FAN,
    MUTUAL
}

enum class FilterTab(val label: String) {
    UNFOLLOWERS("Takip Etmeyen"),
    FANS("Hayranlar"),
    MUTUALS("Karşılıklı"),
    WHITELIST("Beyaz Liste")
}

enum class SortOrder(val label: String) {
    ALPHA_ASC("A → Z"),
    ALPHA_DESC("Z → A"),
    NEWEST("En Yeni"),
    OLDEST("En Eski")
}

enum class ThemeMode(val label: String) {
    SYSTEM("Sistem"),
    DARK("Koyu"),
    LIGHT("Açık")
}

data class ParsedAccount(
    val username: String,
    val href: String,
    val timestampSec: Long
)

data class AccountItem(
    val username: String,
    val href: String,
    val timestampSec: Long,
    val relation: AccountRelation,
    val isWhitelisted: Boolean
)

data class SnapshotUiSummary(
    val id: Long,
    val createdAtMillis: Long,
    val sourceLabel: String,
    val followersCount: Int,
    val followingCount: Int,
    val unfollowersCount: Int,
    val fansCount: Int,
    val mutualsCount: Int,
    val newUnfollowersCount: Int
)

sealed interface ImportResult {
    data class Success(
        val sourceLabel: String,
        val followers: Map<String, ParsedAccount>,
        val following: Map<String, ParsedAccount>,
        val warnings: List<String> = emptyList()
    ) : ImportResult

    data class Partial(
        val followers: Map<String, ParsedAccount>,
        val following: Map<String, ParsedAccount>,
        val message: String
    ) : ImportResult

    data class Error(val message: String) : ImportResult
}
