package com.drodobyte.instagramhelper.domain.model

import com.drodobyte.instagramhelper.domain.model.Instagram.User.Timeline
import com.drodobyte.instagramhelper.domain.model.User as BaseUser

data class Instagram(val timeline: Timeline) {

    val me get() = latest.user
    val latest get() = timeline.snapshots.maxBy { it.timestamp }

    data class User(
        override val id: Id,
        override val name: String,
        val followers: Followers,
        val following: Following
    ) : BaseUser(id, name) {

        typealias Following = List<BaseUser>
        typealias Followers = List<BaseUser>

        data class Timeline(val snapshots: Snapshots) {

            data class Snapshot(val timestamp: Long, val user: User)
            typealias Snapshots = List<Snapshot>
        }
    }
}
