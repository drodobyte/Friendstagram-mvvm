package com.drodobyte.instagramhelper.util

import com.drodobyte.instagramhelper.domain.model.Instagram
import com.drodobyte.instagramhelper.domain.model.Instagram.User
import com.drodobyte.instagramhelper.domain.model.User as BaseUser
import com.drodobyte.instagramhelper.domain.model.Instagram.User.Timeline
import com.drodobyte.instagramhelper.domain.model.Instagram.User.Timeline.Snapshot

object Fixture {

    val instagram = Instagram(
        Timeline(
            List(20) { i ->
                Snapshot(
                    timestamp = System.currentTimeMillis() - (i * 86400L),
                    user = user(followers = 100 + (i * 5), followings = 50 + (i * 2))
                )
            }
        )
    )

    private fun user(followers: Int, followings: Int) = User(
        id = "cani",
        name = "cani",
        followers = List(followers) { BaseUser("f$it", "Follower $it") },
        following = List(followings) { BaseUser("l$it", "Following $it") }
    )
}
