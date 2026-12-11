package com.drodobyte.friendstagram.domain.usecase

import com.drodobyte.friendstagram.domain.model.Instagram.User
import com.drodobyte.friendstagram.domain.model.Instagram.User.Followers
import com.drodobyte.friendstagram.domain.model.Instagram.User.Following
import com.drodobyte.friendstagram.domain.model.Instagram.User.Timeline.Snapshot

/**
 * Identifies users in the 'following' list who are not present in the 'followers' list.
 */
class NonMutualConnectionsUseCase {

    operator fun invoke(snapshot: Snapshot) =
        this(snapshot.user)

    operator fun invoke(user: User) =
        this(user.following, user.followers)

    operator fun invoke(following: Following, followers: Followers) =
        (following.toSet() - followers.toSet()).toList()
}
