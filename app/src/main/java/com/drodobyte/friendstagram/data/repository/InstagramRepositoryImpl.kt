package com.drodobyte.friendstagram.data.repository

import com.drodobyte.friendstagram.data.local.dao.InstagramDao
import com.drodobyte.friendstagram.data.local.entities.InstagramEntity
import com.drodobyte.friendstagram.domain.model.Instagram
import com.drodobyte.friendstagram.domain.model.Instagram.User.Timeline
import com.drodobyte.friendstagram.domain.model.Instagram.User.Timeline.Snapshot

class InstagramRepositoryImpl(
    private val dao: InstagramDao
) : InstagramRepository {

    override suspend fun get() =
        dao.get()?.instagram ?: Instagram.New.also { replace(it) }

    override suspend fun replace(instagram: Instagram) =
        dao.replace(InstagramEntity(instagram = instagram))

    override suspend fun snapshot(timestamp: Long) =
        get().timeline.snapshots.find { it.timestamp == timestamp }

    override suspend fun add(snapshot: Snapshot) =
        replace(buildList {
            add(snapshot)
            addAll(get().timeline.snapshots)
            sortedByDescending { it.timestamp }
        })

    override suspend fun delete(snapshot: Snapshot) =
        replace(get().timeline.snapshots.filterNot { it == snapshot })

    override suspend fun delete() =
        dao.delete()

    private suspend fun replace(snapshots: List<Snapshot>) =
        replace(Instagram(Timeline(snapshots)))
}
