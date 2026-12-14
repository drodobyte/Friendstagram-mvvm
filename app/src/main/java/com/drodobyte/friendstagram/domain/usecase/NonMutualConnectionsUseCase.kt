package com.drodobyte.friendstagram.domain.usecase

import com.drodobyte.friendstagram.domain.model.Instagram.User.Snapshot

/**
 * Identifies users in the 'following' list who are not present in the 'followers' list.
 */
class NonMutualConnectionsUseCase {

    operator fun invoke(snapshot: Snapshot) =
        snapshot.user.let { user ->
            user.followers.map { it.name }.let { names ->
                user.following.filter { it.name !in names }
            }
        }
}
