package com.drodobyte.friendstagram.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.drodobyte.friendstagram.data.local.dao.InstagramDao
import com.drodobyte.friendstagram.data.local.dao.SnapshotDao
import com.drodobyte.friendstagram.data.local.converters.InstagramConverter
import com.drodobyte.friendstagram.data.local.entities.InstagramEntity
import com.drodobyte.friendstagram.data.local.entities.Snapshot
import com.drodobyte.friendstagram.data.local.entities.SnapshotUser

@Database(
    entities = [InstagramEntity::class, Snapshot::class, SnapshotUser::class],
    version = 2,
    exportSchema = false
)
@TypeConverters(InstagramConverter::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun snapshotDao(): SnapshotDao
    abstract fun instagramDao(): InstagramDao
}
