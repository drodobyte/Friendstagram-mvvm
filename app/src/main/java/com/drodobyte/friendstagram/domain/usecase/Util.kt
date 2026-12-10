package com.drodobyte.friendstagram.domain.usecase

import com.drodobyte.friendstagram.domain.model.Instagram
import com.drodobyte.friendstagram.domain.model.Instagram.User.Followers as Followers

internal fun <T> Instagram.twoLatestFollowersLists(get: (latest: Followers, beforeLatest: Followers) -> T): T =
    with(timeline.snapshots) {
        if (size <= 1)
            get(emptyList(), emptyList())
        else {
            val sorted = sortedByDescending { it.timestamp }
            val latest = sorted[0].user.followers
            val beforeLatest = sorted[1].user.followers

            get(latest, beforeLatest)
        }
    }

