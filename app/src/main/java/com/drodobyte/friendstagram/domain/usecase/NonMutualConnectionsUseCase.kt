package com.drodobyte.friendstagram.domain.usecase

import com.drodobyte.friendstagram.domain.model.Instagram.User.Snapshot

/**
 * Identifies users in the 'following' list who are not present in the 'followers' list.
 */
class NonMutualConnectionsUseCase {

    operator fun invoke(snapshot: Snapshot) =
        (snapshot.user.following.toSet() - snapshot.user.followers.toSet()).toList()
}
