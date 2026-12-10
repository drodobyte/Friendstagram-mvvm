package com.drodobyte.friendstagram.domain.usecase

import com.drodobyte.friendstagram.domain.model.Instagram
import com.drodobyte.friendstagram.domain.model.Instagram.User.Timeline.Snapshot
import com.drodobyte.friendstagram.domain.model.User

class StatsUseCase {

    operator fun invoke(instagram: Instagram) =
        with(instagram.timeline.snapshots) {
            sortedByDescending { it.timestamp }
                .windowed(2, 1)
                .map { stats(recent = it[0], lessRecent = it[1]) }
                .toMutableList()
                .apply { add(Stats()) }
        }

    data class Stats(
        val unfollowers: List<User> = emptyList(),
        val followers: List<User> = emptyList()
    )

    private val newFollowers = NewFollowersUseCase()
    private val newUnfollowers = NewUnfollowersUseCase()
    private fun stats(recent: Snapshot, lessRecent: Snapshot) =
        Stats(
            unfollowers = newUnfollowers(recent, lessRecent),
            followers = newFollowers(recent, lessRecent)
        )
}
