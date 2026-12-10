package com.drodobyte.friendstagram.data.repository

import com.drodobyte.friendstagram.domain.model.Instagram

interface InstagramRepository {
    suspend fun get(): Instagram
    suspend fun replace(instagram: Instagram)
    suspend fun delete()
}
