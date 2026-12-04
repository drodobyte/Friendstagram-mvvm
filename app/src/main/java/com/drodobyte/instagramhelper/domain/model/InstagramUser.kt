package com.drodobyte.instagramhelper.domain.model

data class InstagramUser(
    override val id: String,
    override val name: String,
    val followers: Followers,
    val following: Following
) : User(id, name)
