package com.drodobyte.instagramhelper.data.local.entities

import androidx.room.Embedded
import androidx.room.Relation

data class SnapshotWithUsers(
    @Embedded val snapshot: Snapshot,
    @Relation(
        parentColumn = "id",
        entityColumn = "snapshot_id"
    )
    val users: List<SnapshotUser>
)
