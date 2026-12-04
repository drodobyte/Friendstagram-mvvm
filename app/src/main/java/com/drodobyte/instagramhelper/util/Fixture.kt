package com.drodobyte.instagramhelper.util

import com.drodobyte.instagramhelper.domain.model.Instagram
import com.drodobyte.instagramhelper.domain.model.Instagram.User
import com.drodobyte.instagramhelper.domain.model.Instagram.User.Timeline
import com.drodobyte.instagramhelper.domain.model.Instagram.User.Timeline.Snapshot

object Fixture {

    val instagram = Instagram(
        Timeline(
            listOf(
                Snapshot(
                    0L,
                    User(
                        id = "0",
                        name = "cani",
                        followers = listOf(),
                        following = listOf()
                    )
                ),
                Snapshot(
                    1L,
                    User(
                        id = "1",
                        name = "cani",
                        followers = listOf(),
                        following = listOf()
                    )
                ),
            )
        )
    )
}
