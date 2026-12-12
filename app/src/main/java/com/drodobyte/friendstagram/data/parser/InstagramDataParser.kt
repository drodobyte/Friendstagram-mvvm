package com.drodobyte.friendstagram.data.parser

import com.drodobyte.friendstagram.data.adapter.followers
import com.drodobyte.friendstagram.data.adapter.followings
import com.drodobyte.friendstagram.domain.model.Instagram.User
import java.io.InputStream

class InstagramDataParser {
    /**
     * Parses 'following' and 'follower' relationships
     * @param input JSON as [InputStream]
     * @return A map containing entries with keys ["followers","followings"]
     */
    fun relationships(input: InputStream): Map<String, List<User>> =
        input.bufferedReader().use { it.readText() }.let { json ->
            buildMap {
                put("followers", usersOrEmpty { json.followers })
                put("followings", usersOrEmpty { json.followings })
            }
        }

    private fun usersOrEmpty(from: () -> List<User>) =
        runCatching { from() }.getOrDefault(emptyList())
}
