package com.drodobyte.friendstagram.domain.usecase

import com.drodobyte.friendstagram.domain.model.Instagram.User.Timeline.Snapshot
import com.drodobyte.friendstagram.domain.model.User

class NewFollowersUseCase {

    /**
     * Identifies users that started following us
     *
     * @return A list of [User] who have started following
     */
    operator fun invoke(recent: Snapshot, lessRecent: Snapshot) =
        (recent.user.followers.toSet() - lessRecent.user.followers.toSet()).toList()
}
