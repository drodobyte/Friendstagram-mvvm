package com.drodobyte.friendstagram.di

import android.content.Context
import androidx.room.Room
import com.drodobyte.friendstagram.data.local.AppDatabase

internal object Factory {

    fun appDatabase(context: Context): AppDatabase =
        Room.databaseBuilder(context, AppDatabase::class.java, "friendstagram_db").build()
}
