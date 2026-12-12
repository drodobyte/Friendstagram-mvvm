package com.drodobyte.friendstagram.domain.usecase

import com.drodobyte.friendstagram.domain.model.Instagram.User.Snapshot

class NewUnfollowingUseCase {

    operator fun invoke(recent: Snapshot, lessRecent: Snapshot) =
        (lessRecent.user.following.toSet() - recent.user.following.toSet()).toList()
}
