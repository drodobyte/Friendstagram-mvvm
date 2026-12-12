package com.drodobyte.friendstagram.domain.usecase

import com.drodobyte.friendstagram.domain.model.Instagram
import com.drodobyte.friendstagram.domain.model.Instagram.User.Snapshot
import com.drodobyte.friendstagram.domain.usecase.StatsUseCase.Stats.Trend.Down
import com.drodobyte.friendstagram.domain.usecase.StatsUseCase.Stats.Trend.None
import com.drodobyte.friendstagram.domain.usecase.StatsUseCase.Stats.Trend.Up
import kotlin.collections.windowed

internal fun <T> Instagram.forEachWindowedSnapshot(action: (recent: Snapshot?, lessRecent: Snapshot?) -> T) =
    with(snapshots) {
        sortedByDescending { it.timestamp }
            .windowed(2, 1)
            .map { action(it[0], it[1]) }
            .toMutableList()
            .apply { add(action(null, null)) }
            .toList()
    }

internal val newFollowers = NewFollowersUseCase()
internal val newUnfollowers = NewUnfollowersUseCase()
internal val newFollowings = NewFollowingsUseCase()
internal val newUnfollowing = NewUnfollowingUseCase()
internal val nonMutual = NonMutualConnectionsUseCase()

internal val Int.trend
    get() = when {
        this > 0 -> Up
        this < 0 -> Down
        else -> None
    }
