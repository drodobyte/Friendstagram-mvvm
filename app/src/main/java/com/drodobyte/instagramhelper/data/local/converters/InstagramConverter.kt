package com.drodobyte.instagramhelper.data.local.converters

import androidx.room.TypeConverter
import com.drodobyte.instagramhelper.domain.model.Instagram
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory

class InstagramConverter {
    private val moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()

    @TypeConverter
    fun fromInstagram(instagram: Instagram): String {
        return moshi.adapter(Instagram::class.java).toJson(instagram)
    }

    @TypeConverter
    fun toInstagram(json: String): Instagram {
        return moshi.adapter(Instagram::class.java).fromJson(json)!!
    }
}
