package com.drodobyte.friendstagram.domain.usecase

import com.drodobyte.friendstagram.domain.model.Instagram
import com.drodobyte.friendstagram.domain.model.User
import com.drodobyte.friendstagram.domain.usecase.StatsUseCase.Stats.Trend.*

/**
Identifies common use cases like new unfollowers/followers, non-mutual connections, etc…,
 */
class StatsUseCase {

    operator fun invoke(instagram: Instagram) =
        instagram.forEachWindowedSnapshot { recent, lessRecent ->
            if (recent == null || lessRecent == null)
                Stats()
            else
                Stats(
                    followers = newFollowers(recent, lessRecent),
                    unfollowers = newUnfollowers(recent, lessRecent),
                    followings = newFollowings(recent, lessRecent),
                    unfollowing = newUnfollowing(recent, lessRecent),
                    nonMutual = nonMutual(recent)
                )
        }

    data class Stats(
        val unfollowers: List<User> = emptyList(),
        val followers: List<User> = emptyList(),
        val unfollowing: List<User> = emptyList(),
        val followings: List<User> = emptyList(),
        val nonMutual: List<User> = emptyList()
    ) {
        val followersTrend = (followers.size - unfollowers.size).trend
        val followingsTrend = (followings.size - unfollowing.size).trend

        enum class Trend {
            Up, Down, None
        }
    }

    companion object {
        private val newFollowers = NewFollowersUseCase()
        private val newUnfollowers = NewUnfollowersUseCase()
        private val newFollowings = NewFollowingsUseCase()
        private val newUnfollowing = NewUnfollowingUseCase()
        private val nonMutual = NonMutualConnectionsUseCase()

        private val Int.trend
            get() = when {
                this > 0 -> Up
                this < 0 -> Down
                else -> None
            }
    }
}
