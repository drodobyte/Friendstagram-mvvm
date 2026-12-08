package com.drodobyte.instagramhelper.data.repository

import com.drodobyte.instagramhelper.data.local.dao.InstagramDao
import com.drodobyte.instagramhelper.data.local.entities.InstagramEntity
import com.drodobyte.instagramhelper.domain.model.Instagram
import kotlinx.coroutines.flow.map

class InstagramRepositoryImpl(
    private val dao: InstagramDao
) : InstagramRepository {

    override fun get() =
        dao.get().map { it.instagram }

    override suspend fun replace(instagram: Instagram) =
        dao.replace(InstagramEntity(instagram = instagram))

    override suspend fun delete() =
        dao.delete()
}
