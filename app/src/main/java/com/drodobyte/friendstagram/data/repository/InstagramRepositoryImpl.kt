package com.drodobyte.friendstagram.data.repository

import com.drodobyte.friendstagram.data.local.dao.InstagramDao
import com.drodobyte.friendstagram.data.local.entities.InstagramEntity
import com.drodobyte.friendstagram.domain.model.Instagram
import com.drodobyte.friendstagram.domain.model.Instagram.User.Snapshot
import com.drodobyte.friendstagram.domain.usecase.sorted

class InstagramRepositoryImpl(
    private val dao: InstagramDao
) : InstagramRepository {

    override suspend fun get() =
        dao.get()?.instagram ?: Instagram.New.also { replace(it) }

    override suspend fun replace(instagram: Instagram) =
        dao.replace(InstagramEntity(instagram = instagram.copy(snapshots = instagram.snapshots.sorted)))

    override suspend fun snapshot(timestamp: Long) =
        get().snapshots.find { it.timestamp == timestamp }

    override suspend fun add(snapshot: Snapshot) =
        replace(buildList {
            add(snapshot)
            addAll(get().snapshots)
            sorted
        })

    override suspend fun delete(snapshot: Snapshot) =
        replace(get().snapshots.filterNot { it == snapshot })

    override suspend fun delete() =
        dao.delete()

    private suspend fun replace(snapshots: List<Snapshot>) =
        replace(Instagram(snapshots))

    private val List<Snapshot>.sorted get() = sortedByDescending { it.timestamp }
}
