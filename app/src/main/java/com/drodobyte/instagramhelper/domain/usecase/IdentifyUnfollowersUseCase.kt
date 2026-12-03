package com.drodobyte.instagramhelper.domain.usecase

import com.drodobyte.instagramhelper.domain.model.InstagramUser

class IdentifyUnfollowersUseCase {
    /**
     * Identifies users who were in the previous snapshot but are not in the current one.
     *
     * @param previousFollowers The list of followers from the previous snapshot.
     * @param currentFollowers The list of followers from the current snapshot.
     * @return A list of [InstagramUser] who have unfollowed.
     */
    fun execute(
        previousFollowers: List<InstagramUser>,
        currentFollowers: List<InstagramUser>
    ): List<InstagramUser> {
        val currentUsernames = currentFollowers.map { it.username }.toSet()
        return previousFollowers.filter { it.username !in currentUsernames }
    }
}
