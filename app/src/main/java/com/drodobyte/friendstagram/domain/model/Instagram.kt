package com.drodobyte.friendstagram.domain.model

import com.drodobyte.friendstagram.domain.model.Instagram.User.Timeline
import com.drodobyte.friendstagram.domain.usecase.NewFollowersUseCase
import com.drodobyte.friendstagram.domain.usecase.NewUnfollowersUseCase
import com.drodobyte.friendstagram.domain.model.User as BaseUser

data class Instagram(val timeline: Timeline) {

    val me get() = latest?.user
    val latest get() = timeline.snapshots.maxByOrNull { it.timestamp }
    val newUnfollowers get() = NewUnfollowersUseCase()(this)
    val newFollowers get() = NewFollowersUseCase()(this)

    data class User(
        override val id: Id = "",
        override val name: String = "",
        val url: String = "",
        val followers: Followers = emptyList(),
        val following: Following = emptyList()
    ) : BaseUser(id, name) {

        typealias Following = List<BaseUser>
        typealias Followers = List<BaseUser>

        data class Timeline(val snapshots: Snapshots) {

            data class Snapshot(val timestamp: Long, val user: User)
            typealias Snapshots = List<Snapshot>
        }

        companion object {
            val New = User()
        }
    }

    companion object {
        val New = Instagram(Timeline(emptyList()))
    }
}
