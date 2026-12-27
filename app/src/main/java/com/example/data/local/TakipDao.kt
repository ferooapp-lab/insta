package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface TakipDao {
    @Query("SELECT * FROM snapshots ORDER BY createdAtMillis DESC")
    fun observeSnapshots(): Flow<List<SnapshotEntity>>

    @Query("SELECT * FROM snapshots ORDER BY createdAtMillis DESC LIMIT 1")
    suspend fun getLatestSnapshot(): SnapshotEntity?

    @Query("SELECT * FROM snapshot_accounts WHERE snapshotId = :snapshotId ORDER BY username COLLATE NOCASE ASC")
    fun observeAccountsForSnapshot(snapshotId: Long): Flow<List<SnapshotAccountEntity>>

    @Query("SELECT username FROM snapshot_accounts WHERE snapshotId = :snapshotId AND relationType = 'UNFOLLOWER'")
    suspend fun getUnfollowerUsernames(snapshotId: Long): List<String>

    @Insert
    suspend fun insertSnapshot(snapshot: SnapshotEntity): Long

    @Insert
    suspend fun insertAccounts(accounts: List<SnapshotAccountEntity>)

    @Transaction
    suspend fun saveFullSnapshot(
        snapshot: SnapshotEntity,
        accounts: List<SnapshotAccountEntity>
    ): Long {
        val id = insertSnapshot(snapshot)
        if (accounts.isNotEmpty()) {
            insertAccounts(accounts.map { it.copy(snapshotId = id) })
        }
        return id
    }

    @Delete
    suspend fun deleteSnapshot(snapshot: SnapshotEntity)

    @Query("DELETE FROM snapshots")
    suspend fun clearAllSnapshots()

    @Query("SELECT username FROM whitelist ORDER BY addedAtMillis DESC")
    fun observeWhitelist(): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addToWhitelist(entry: WhitelistEntity)

    @Query("DELETE FROM whitelist WHERE username = :username")
    suspend fun removeFromWhitelist(username: String)

    @Query("SELECT * FROM saved_scripts ORDER BY updatedAtMillis DESC")
    fun observeSavedScripts(): Flow<List<SavedScriptEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSavedScript(script: SavedScriptEntity): Long

    @Delete
    suspend fun deleteSavedScript(script: SavedScriptEntity)

    @Query("SELECT * FROM automation_logs ORDER BY createdAtMillis DESC LIMIT 100")
    fun observeAutomationLogs(): Flow<List<AutomationLogEntity>>

    @Query("SELECT COUNT(*) FROM automation_logs WHERE dayKey = :dayKey AND eventType IN ('FEED_LIKE', 'STORY_LIKE')")
    fun observeDailyLikeCount(dayKey: String): Flow<Int>

    @Query("SELECT COUNT(*) FROM automation_logs WHERE dayKey = :dayKey AND eventType = 'FEED_LIKE'")
    fun observeDailyFeedLikeCount(dayKey: String): Flow<Int>

    @Query("SELECT COUNT(*) FROM automation_logs WHERE dayKey = :dayKey AND eventType = 'STORY_LIKE'")
    fun observeDailyStoryLikeCount(dayKey: String): Flow<Int>

    @Query("SELECT COUNT(*) FROM automation_logs WHERE dayKey = :dayKey AND eventType = 'FOLLOW'")
    fun observeDailyFollowCount(dayKey: String): Flow<Int>

    @Insert
    suspend fun insertAutomationLog(log: AutomationLogEntity)

    @Query("DELETE FROM automation_logs")
    suspend fun clearAutomationLogs()

    @Query(
        "SELECT dayKey, eventType, COUNT(*) AS total FROM automation_logs " +
            "WHERE dayKey >= :minDayKey AND eventType IN ('FEED_LIKE', 'STORY_LIKE', 'FOLLOW') " +
            "GROUP BY dayKey, eventType"
    )
    fun observeDailyActivitySince(minDayKey: String): Flow<List<DailyEventCountRow>>

    @Query("SELECT * FROM automation_logs WHERE createdAtMillis >= :minMillis ORDER BY createdAtMillis DESC")
    fun observeLogsSince(minMillis: Long): Flow<List<AutomationLogEntity>>

    @Query("DELETE FROM whitelist")
    suspend fun clearWhitelist()
}

data class DailyEventCountRow(
    val dayKey: String,
    val eventType: String,
    val total: Int
)
