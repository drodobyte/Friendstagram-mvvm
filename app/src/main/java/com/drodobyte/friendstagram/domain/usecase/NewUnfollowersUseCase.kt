package com.drodobyte.friendstagram.domain.usecase

import com.drodobyte.friendstagram.domain.model.Instagram.User.Snapshot

/**
 * Identifies users that no longer follow us
 */
class NewUnfollowersUseCase {

    operator fun invoke(recent: Snapshot, lessRecent: Snapshot) =
        (lessRecent.user.followers.toSet() - recent.user.followers.toSet()).toList()
}
