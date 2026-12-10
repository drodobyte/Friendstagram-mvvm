package com.drodobyte.friendstagram.data.local.converters

import androidx.room.TypeConverter
import com.drodobyte.friendstagram.data.adapter.instagram
import com.drodobyte.friendstagram.data.adapter.json
import com.drodobyte.friendstagram.domain.model.Instagram

class InstagramConverter {

    @TypeConverter
    fun fromInstagram(instagram: Instagram): String = instagram.json

    @TypeConverter
    fun toInstagram(json: String): Instagram = json.instagram
}
