package com.example.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "snapshots")
data class SnapshotEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val createdAtMillis: Long,
    val sourceLabel: String,
    val followersCount: Int,
    val followingCount: Int,
    val unfollowersCount: Int,
    val fansCount: Int,
    val mutualsCount: Int,
    val newUnfollowersCount: Int
)

@Entity(
    tableName = "snapshot_accounts",
    foreignKeys = [
        ForeignKey(
            entity = SnapshotEntity::class,
            parentColumns = ["id"],
            childColumns = ["snapshotId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("snapshotId"), Index("username")]
)
data class SnapshotAccountEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val snapshotId: Long,
    val username: String,
    val href: String,
    val timestampSec: Long,
    val relationType: String
)

@Entity(tableName = "whitelist")
data class WhitelistEntity(
    @PrimaryKey val username: String,
    val addedAtMillis: Long
)

@Entity(tableName = "saved_scripts")
data class SavedScriptEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val rawCode: String,
    val oneLineOutput: String,
    val sha256: String,
    val version: String?,
    val charCount: Int,
    val updatedAtMillis: Long
)

@Entity(
    tableName = "automation_logs",
    indices = [Index("dayKey")]
)
data class AutomationLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val createdAtMillis: Long,
    val eventType: String,
    val username: String,
    val detail: String,
    val dayKey: String
)
