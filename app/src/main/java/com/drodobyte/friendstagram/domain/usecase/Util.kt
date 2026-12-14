package com.drodobyte.friendstagram.domain.usecase

import com.drodobyte.friendstagram.domain.model.Instagram
import com.drodobyte.friendstagram.domain.model.Instagram.User.Snapshot
import com.drodobyte.friendstagram.domain.model.User
import com.drodobyte.friendstagram.domain.usecase.StatsUseCase.Stats.Trend.Both
import com.drodobyte.friendstagram.domain.usecase.StatsUseCase.Stats.Trend.Down
import com.drodobyte.friendstagram.domain.usecase.StatsUseCase.Stats.Trend.None
import com.drodobyte.friendstagram.domain.usecase.StatsUseCase.Stats.Trend.Up
import kotlin.collections.windowed
import com.drodobyte.friendstagram.domain.model.Instagram.User.Snapshots as Snapshots

internal fun <T> Instagram.forEachWindowedSnapshot(action: (recent: Snapshot?, lessRecent: Snapshot?) -> T) =
    sortedSnapshots
        .windowed(2, 1)
        .map { action(it[0], it[1]) }
        .toMutableList()
        .apply { add(action(null, null)) }
        .toList()

internal fun Instagram.lessRecentFrom(snapshot: Snapshot) =
    sortedSnapshots
        .indexOf(snapshot).runCatching { snapshots[this + 1] }.getOrNull()

internal val Instagram.sortedSnapshots get() = snapshots.sorted
internal val Snapshots.sorted get() = sortedByDescending { it.timestamp }

internal val newFollowers = NewFollowersUseCase()
internal val newUnfollowers = NewUnfollowersUseCase()
internal val newFollowings = NewFollowingsUseCase()
internal val newUnfollowing = NewUnfollowingUseCase()
internal val nonMutual = NonMutualConnectionsUseCase()

internal fun trend(gained: List<User>, lost: List<User>) = when {
    gained.isNotEmpty() && lost.isNotEmpty() -> Both
    gained.isNotEmpty() -> Up
    lost.isNotEmpty() -> Down
    else -> None
}
