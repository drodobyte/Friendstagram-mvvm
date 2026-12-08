package com.drodobyte.friendstagram.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.drodobyte.friendstagram.domain.model.Instagram

@Entity(tableName = "instagram")
data class InstagramEntity(
    @PrimaryKey val id: Int = 1,
    val instagram: Instagram
)
