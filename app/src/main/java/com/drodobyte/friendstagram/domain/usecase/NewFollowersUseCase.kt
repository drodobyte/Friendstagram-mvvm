package com.drodobyte.friendstagram.domain.usecase

import com.drodobyte.friendstagram.domain.model.Instagram
import com.drodobyte.friendstagram.domain.model.User

class NewFollowersUseCase {

    /**
     * Identifies users that started following us
     *
     * @param instagram
     * @return A list of [User] who have started following
     */
    operator fun invoke(instagram: Instagram) =
        instagram.twoLatestFollowersLists { latest, beforeLatest ->
            (latest.toSet() - beforeLatest.toSet()).toList()
        }
}
