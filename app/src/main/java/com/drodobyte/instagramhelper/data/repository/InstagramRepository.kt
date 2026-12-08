package com.drodobyte.instagramhelper.data.repository

import com.drodobyte.instagramhelper.domain.model.Instagram
import kotlinx.coroutines.flow.Flow

interface InstagramRepository {
    fun get(): Flow<Instagram>
    suspend fun replace(instagram: Instagram)
    suspend fun delete()
}
