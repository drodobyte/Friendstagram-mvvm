package com.drodobyte.instagramhelper.data.local.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "snapshot_users",
    primaryKeys = ["snapshot_id", "user_id"],
    foreignKeys = [
        ForeignKey(
            entity = Snapshot::class,
            parentColumns = ["id"],
            childColumns = ["snapshot_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["snapshot_id"])]
)
data class SnapshotUser(
    val snapshot_id: Long,
    val user_handle: String,
    val user_id: String
)
