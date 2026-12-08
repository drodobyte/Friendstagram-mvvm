package com.drodobyte.instagramhelper.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.drodobyte.instagramhelper.data.local.entities.InstagramEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface InstagramDao {

    @Query("SELECT * FROM instagram LIMIT 1")
    fun get(): Flow<InstagramEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun replace(instagram: InstagramEntity)

    @Query("DELETE FROM instagram")
    suspend fun delete()
}
