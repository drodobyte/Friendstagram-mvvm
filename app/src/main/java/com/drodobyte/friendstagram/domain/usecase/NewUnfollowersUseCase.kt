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
        instagram.twoLatestFollowersLists { latest, beforeLatest ->
            (beforeLatest.toSet() - latest.toSet()).toList()
        }
}
