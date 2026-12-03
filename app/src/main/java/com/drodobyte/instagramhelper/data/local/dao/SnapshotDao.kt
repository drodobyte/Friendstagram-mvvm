package com.drodobyte.instagramhelper.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Insert
import com.drodobyte.instagramhelper.data.local.entities.Snapshot
import com.drodobyte.instagramhelper.data.local.entities.SnapshotUser
import com.drodobyte.instagramhelper.data.local.entities.SnapshotWithUsers
import kotlinx.coroutines.flow.Flow

@Dao
interface SnapshotDao {
    @Insert
    suspend fun insertSnapshot(snapshot: Snapshot): Long

    @Insert
    suspend fun insertSnapshotUsers(users: List<SnapshotUser>)

    @Transaction
    @Query("SELECT * FROM snapshots ORDER BY timestamp DESC")
    fun getAllSnapshotsWithUsers(): Flow<List<SnapshotWithUsers>>

    @Query("SELECT * FROM snapshots WHERE id = :snapshotId")
    suspend fun getSnapshotById(snapshotId: Long): Snapshot?

    @Transaction
    @Query("SELECT * FROM snapshots WHERE id = :snapshotId")
    suspend fun getSnapshotWithUsersById(snapshotId: Long): SnapshotWithUsers?

    @Query("DELETE FROM snapshots WHERE id = :snapshotId")
    suspend fun deleteSnapshot(snapshotId: Long)
}
