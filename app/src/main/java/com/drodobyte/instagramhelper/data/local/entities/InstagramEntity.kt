package com.drodobyte.instagramhelper.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.drodobyte.instagramhelper.domain.model.Instagram

@Entity(tableName = "instagram")
data class InstagramEntity(
    @PrimaryKey val id: Int = 1,
    val instagram: Instagram
)
