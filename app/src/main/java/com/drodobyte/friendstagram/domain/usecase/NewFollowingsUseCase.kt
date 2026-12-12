package com.drodobyte.friendstagram.domain.usecase

import com.drodobyte.friendstagram.domain.model.Instagram.User.Snapshot

class NewFollowingsUseCase {

    operator fun invoke(recent: Snapshot, lessRecent: Snapshot) =
        (recent.user.following.toSet() - lessRecent.user.following.toSet()).toList()
}
