package com.drodobyte.friendstagram.domain.usecase

import com.drodobyte.friendstagram.domain.model.Instagram
import com.drodobyte.friendstagram.domain.model.Instagram.User.Snapshot
import com.drodobyte.friendstagram.domain.model.User

/**
Identifies common use cases like new unfollowers/followers, non-mutual connections, etc…,
 */
class StatsUseCase {

    operator fun invoke(instagram: Instagram) =
        instagram.forEachWindowedSnapshot { recent, lessRecent ->
            if (recent == null || lessRecent == null)
                Stats()
            else
                stats(recent, lessRecent)
        }

    operator fun invoke(instagram: Instagram, snapshot: Snapshot) =
        instagram.lessRecentFrom(snapshot)?.let {
            stats(snapshot, it)
        } ?: Stats()

    data class Stats(
        val unfollowers: List<User> = emptyList(),
        val followers: List<User> = emptyList(),
        val unfollowing: List<User> = emptyList(),
        val followings: List<User> = emptyList(),
        val nonMutual: List<User> = emptyList()
    ) {
        val followersTrend = trend(gained = followers, lost = unfollowers)
        val followingsTrend = trend(gained = followings, lost = unfollowing)

        enum class Trend {
            Up, Down, Both, None
        }
    }

    private fun stats(
        recent: Snapshot,
        lessRecent: Snapshot
    ): Stats = Stats(
        followers = newFollowers(recent, lessRecent),
        unfollowers = newUnfollowers(recent, lessRecent),
        followings = newFollowings(recent, lessRecent),
        unfollowing = newUnfollowing(recent, lessRecent),
        nonMutual = nonMutual(recent)
    )
}
