package com.drodobyte.instagramhelper.domain.usecase

import com.drodobyte.instagramhelper.domain.model.InstagramUser

class IdentifyNonMutualConnectionsUseCase {
    /**
     * Identifies users in the 'following' list who are not present in the 'followers' list.
     *
     * @param following The list of users the current user is following.
     * @param followers The list of users following the current user.
     * @return A list of [InstagramUser] who are not mutual connections.
     */
    fun execute(
        following: List<InstagramUser>,
        followers: List<InstagramUser>
    ): List<InstagramUser> {
        val followerUsernames = followers.map { it.username }.toSet()
        return following.filter { it.username !in followerUsernames }
    }
}
