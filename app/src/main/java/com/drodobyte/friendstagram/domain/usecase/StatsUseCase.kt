package com.drodobyte.friendstagram.domain.usecase

import com.drodobyte.friendstagram.domain.model.Instagram
import com.drodobyte.friendstagram.domain.model.User

class StatsUseCase {

    operator fun invoke(instagram: Instagram) =
        instagram.forEachWindowedSnapshot { recent, lessRecent ->
            if (recent == null || lessRecent == null)
                Stats()
            else
                Stats(
                    unfollowers = newUnfollowers(recent, lessRecent),
                    followers = newFollowers(recent, lessRecent),
                    nonMutual = nonMutual(recent)
                )
        }

    data class Stats(
        val unfollowers: List<User> = emptyList(),
        val followers: List<User> = emptyList(),
        val nonMutual: List<User> = emptyList()
    )

    private val newFollowers = NewFollowersUseCase()
    private val newUnfollowers = NewUnfollowersUseCase()
    private val nonMutual = NonMutualConnectionsUseCase()
}
