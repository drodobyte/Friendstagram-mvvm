package com.drodobyte.friendstagram.data.repository

import com.drodobyte.friendstagram.data.local.dao.InstagramDao
import com.drodobyte.friendstagram.data.local.entities.InstagramEntity
import com.drodobyte.friendstagram.domain.model.Instagram
import kotlinx.coroutines.flow.map

class InstagramRepositoryImpl(
    private val dao: InstagramDao
) : InstagramRepository {

    override suspend fun get() =
        dao.get()?.instagram ?: Instagram.NewUser.also { replace(it) }


    override suspend fun replace(instagram: Instagram) =
        dao.replace(InstagramEntity(instagram = instagram))

    override suspend fun delete() =
        dao.delete()
}
