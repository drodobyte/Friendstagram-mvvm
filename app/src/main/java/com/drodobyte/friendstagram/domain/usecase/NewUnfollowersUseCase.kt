package com.drodobyte.friendstagram.domain.usecase

import com.drodobyte.friendstagram.domain.model.Instagram.User.Timeline.Snapshot
import com.drodobyte.friendstagram.domain.model.User

class NewUnfollowersUseCase {
    /**
     * Identifies users that no longer follow us
     *
     * @return A list of [User] who have unfollowed
     */
    operator fun invoke(recent: Snapshot, lessRecent: Snapshot) =
        (lessRecent.user.followers.toSet() - recent.user.followers.toSet()).toList()
}
