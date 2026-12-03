package com.drodobyte.instagramhelper.data.repository

import com.drodobyte.instagramhelper.data.local.dao.SnapshotDao
import com.drodobyte.instagramhelper.data.local.entities.Snapshot
import com.drodobyte.instagramhelper.data.local.entities.SnapshotUser
import com.drodobyte.instagramhelper.data.local.entities.SnapshotWithUsers
import kotlinx.coroutines.flow.Flow

class SnapshotRepositoryImpl(
    private val snapshotDao: SnapshotDao
) : SnapshotRepository {
    override fun getSnapshots(): Flow<List<SnapshotWithUsers>> = snapshotDao.getAllSnapshotsWithUsers()

    override suspend fun saveSnapshot(snapshot: Snapshot, users: List<SnapshotUser>) {
        snapshotDao.insertSnapshot(snapshot)
        snapshotDao.insertSnapshotUsers(users)
    }

    override suspend fun deleteSnapshot(snapshotId: Long) {
        snapshotDao.deleteSnapshot(snapshotId)
    }
}
