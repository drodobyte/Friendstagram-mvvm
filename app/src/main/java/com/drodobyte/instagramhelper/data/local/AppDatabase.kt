package com.drodobyte.instagramhelper.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.drodobyte.instagramhelper.data.local.dao.SnapshotDao
import com.drodobyte.instagramhelper.data.local.entities.Snapshot
import com.drodobyte.instagramhelper.data.local.entities.SnapshotUser

@Database(
    entities = [Snapshot::class, SnapshotUser::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun snapshotDao(): SnapshotDao
}
