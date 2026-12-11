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

    override suspend fun add(snapshot: Snapshot) =
        replace(
            Instagram(
                Timeline(
                    buildList {
                        add(snapshot)
                        addAll(get().timeline.snapshots)
                        sortedByDescending { it.timestamp }
                    }
                )
            )
        )

    override suspend fun delete() =
        dao.delete()
}
