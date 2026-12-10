package com.drodobyte.friendstagram.data.adapter

import com.drodobyte.friendstagram.domain.model.Instagram
import com.drodobyte.friendstagram.domain.model.Instagram.User
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory

val Instagram.json get() = instagramAdapter.toJson(this)
val String.instagram get() = instagramAdapter.fromJson(this)!!
val String.followings
    get() = followingsAdapter.fromJson(this)!!.relationships_following
        .map { it.followingUser }
val String.followers
    get() = followersAdapter.fromJson(this)!!
        .map { it.followerUser }

private val UserData.followingUser
    get() = User(title, title, string_list_data.first().href)
private val UserData.followerUser
    get() = string_list_data.first().let { User(it.value!!, it.value, it.href) }

private data class Followings(val relationships_following: List<UserData>)
private data class UserData(val title: String, val string_list_data: List<StringData>)
private data class StringData(val href: String, val value: String?, val timestamp: Long)

private val typeUserData = Types.newParameterizedType(List::class.java, UserData::class.java)

private val moshi by lazy {
    Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()
}

private val instagramAdapter by lazy { moshi.adapter(Instagram::class.java) }
private val followingsAdapter by lazy { moshi.adapter(Followings::class.java) }
private val followersAdapter by lazy { moshi.adapter<List<UserData>>(typeUserData) }
