package com.drodobyte.friendstagram.domain.model

import com.drodobyte.friendstagram.domain.model.Instagram.User.Snapshots as Snapshots
import com.drodobyte.friendstagram.domain.model.User as BaseUser

data class Instagram(val snapshots: Snapshots) {

    val me get() = latest?.user
    val latest get() = snapshots.maxByOrNull { it.timestamp }

    data class User(
        override val id: Id = "",
        override val name: String = "",
        val url: String = "",
        val followers: Followers = emptyList(),
        val following: Following = emptyList()
    ) : BaseUser(id, name) {

        typealias Following = List<BaseUser>
        typealias Followers = List<BaseUser>

        data class Snapshot(val timestamp: Long, val user: User)
        typealias Snapshots = List<Snapshot>

        companion object {
            val New = User()
        }
    }

    companion object {
        val New = Instagram(emptyList())
    }
}
