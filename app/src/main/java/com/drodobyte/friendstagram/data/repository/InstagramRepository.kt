package com.drodobyte.friendstagram.data.repository

import com.drodobyte.friendstagram.domain.model.Instagram
import com.drodobyte.friendstagram.domain.model.Instagram.User.Timeline.Snapshot

interface InstagramRepository {
    suspend fun get(): Instagram
    suspend fun replace(instagram: Instagram)
    suspend fun snapshot(timestamp: Long): Snapshot?
    suspend fun add(snapshot: Snapshot)
    suspend fun delete(snapshot: Snapshot)
    suspend fun delete()
}
