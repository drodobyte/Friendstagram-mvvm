package com.drodobyte.friendstagram.domain.usecase

import com.drodobyte.friendstagram.domain.model.Instagram.User
import com.drodobyte.friendstagram.domain.model.Instagram.User.Following
import com.drodobyte.friendstagram.domain.model.Instagram.User.Timeline.Snapshot

class NewFollowingsUseCase {

    operator fun invoke(recent: Snapshot, lessRecent: Snapshot) =
        this(recent.user, lessRecent.user)

    operator fun invoke(recent: User, lessRecent: User) =
        this(recent.following, lessRecent.following)

    operator fun invoke(recent: Following, lessRecent: Following) =
        (recent.toSet() - lessRecent.toSet()).toList()
}
