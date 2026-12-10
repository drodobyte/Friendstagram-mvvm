package com.drodobyte.friendstagram.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.drodobyte.friendstagram.data.local.converters.InstagramConverter
import com.drodobyte.friendstagram.data.local.dao.InstagramDao
import com.drodobyte.friendstagram.data.local.entities.InstagramEntity

@Database(
    entities = [InstagramEntity::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(InstagramConverter::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun instagramDao(): InstagramDao
}
