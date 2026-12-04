package com.drodobyte.instagramhelper.domain.usecase

import com.drodobyte.instagramhelper.domain.model.User

class IdentifyUnfollowersUseCase {
    /**
     * Identifies users who were in the previous snapshot but are not in the current one.
     *
     * @param previousFollowers The list of followers from the previous snapshot.
     * @param currentFollowers The list of followers from the current snapshot.
     * @return A list of [User] who have unfollowed.
     */
    fun execute(
        previousFollowers: List<User>,
        currentFollowers: List<User>
    ): List<User> {
        val currentUsernames = currentFollowers.map { it.name }.toSet()
        return previousFollowers.filter { it.name !in currentUsernames }
    }
}
