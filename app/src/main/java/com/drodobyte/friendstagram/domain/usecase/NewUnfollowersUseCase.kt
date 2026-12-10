package com.drodobyte.friendstagram.domain.usecase

import com.drodobyte.friendstagram.domain.model.Instagram
import com.drodobyte.friendstagram.domain.model.User

class NewUnfollowersUseCase {
    /**
     * Identifies users that no longer follow us
     *
     * @param instagram
     * @return A list of [User] who have unfollowed
     */
    operator fun invoke(instagram: Instagram) =
        with(instagram.timeline.snapshots) {
            if (size <= 1)
                emptyList()
            else {
                val sorted = sortedBy { it.timestamp }
                val latest = sorted[0].user.followers.toSet()
                val afterLatest = sorted[1].user.followers.toSet()
                (afterLatest - latest).toList()
            }
        }
}
