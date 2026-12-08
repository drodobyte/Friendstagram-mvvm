package com.drodobyte.friendstagram.data.repository

import com.drodobyte.friendstagram.data.local.entities.Snapshot
import com.drodobyte.friendstagram.data.local.entities.SnapshotUser
import com.drodobyte.friendstagram.data.local.entities.SnapshotWithUsers
import kotlinx.coroutines.flow.Flow

interface SnapshotRepository {
    fun getSnapshots(): Flow<List<SnapshotWithUsers>>
    suspend fun saveSnapshot(snapshot: Snapshot, users: List<SnapshotUser>)
    suspend fun deleteSnapshot(snapshotId: Long)
}
