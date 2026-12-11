package com.drodobyte.friendstagram.domain.usecase

import com.drodobyte.friendstagram.domain.model.Instagram
import com.drodobyte.friendstagram.domain.model.Instagram.User.Timeline.Snapshot
import kotlin.collections.windowed

internal fun <T> Instagram.forEachWindowedSnapshot(action: (recent: Snapshot?, lessRecent: Snapshot?) -> T) =
    with(timeline.snapshots) {
        sortedByDescending { it.timestamp }
            .windowed(2, 1)
            .map { action(it[0], it[1]) }
            .toMutableList()
            .apply { add(action(null, null)) }
            .toList()
    }
