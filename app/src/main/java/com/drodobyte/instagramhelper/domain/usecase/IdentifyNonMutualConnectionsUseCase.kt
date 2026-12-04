package com.drodobyte.instagramhelper.domain.usecase

import com.drodobyte.instagramhelper.domain.model.User

class IdentifyNonMutualConnectionsUseCase {
    /**
     * Identifies users in the 'following' list who are not present in the 'followers' list.
     *
     * @param following The list of users the current user is following.
     * @param followers The list of users following the current user.
     * @return A list of [User] who are not mutual connections.
     */
    fun execute(
        following: List<User>,
        followers: List<User>
    ): List<User> {
        val followerUsernames = followers.map { it.name }.toSet()
        return following.filter { it.name !in followerUsernames }
    }
}
