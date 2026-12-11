package com.drodobyte.friendstagram.domain.usecase

import com.drodobyte.friendstagram.domain.model.Instagram.User
import com.drodobyte.friendstagram.domain.model.Instagram.User.Followers
import com.drodobyte.friendstagram.domain.model.Instagram.User.Timeline.Snapshot

/**
 * Identifies users that started following us
 */
class NewFollowersUseCase {

    operator fun invoke(recent: Snapshot, lessRecent: Snapshot) =
        this(recent.user, lessRecent.user)

    operator fun invoke(recent: User, lessRecent: User) =
        this(recent.followers, lessRecent.followers)

    operator fun invoke(recent: Followers, lessRecent: Followers) =
        (recent.toSet() - lessRecent.toSet()).toList()
}
