package com.drodobyte.friendstagram.domain.usecase

import com.drodobyte.friendstagram.domain.model.Instagram.User.Snapshot

/**
 * Identifies users that started following us
 */
class NewFollowersUseCase {

    operator fun invoke(recent: Snapshot, lessRecent: Snapshot) =
        (recent.user.followers.toSet() - lessRecent.user.followers.toSet()).toList()
}
