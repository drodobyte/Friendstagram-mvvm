package com.drodobyte.instagramhelper.data.parser

import com.drodobyte.instagramhelper.domain.model.InstagramUser
import org.json.JSONObject
import java.io.InputStream

class InstagramDataParser {
    /**
     * Parses Instagram export JSON data for a given key (e.g., "relationships_followers" or "relationships_following").
     * @param inputStream The input stream of the JSON file.
     * @param key The key in the JSON object that contains the user list.
     * @return A list of [InstagramUser] extracted from the JSON.
     */
    fun parseUsers(inputStream: InputStream, key: String): List<InstagramUser> {
        val jsonString = inputStream.bufferedReader().use { it.readText() }
        return try {
            val firstChar = jsonString.trim().firstOrNull()
            if (firstChar == '[') {
                parseJSONArray(org.json.JSONArray(jsonString))
            } else {
                val jsonObject = org.json.JSONObject(jsonString)
                val relationshipsArray = jsonObject.optJSONArray(key)
                if (relationshipsArray != null) {
                    parseJSONArray(relationshipsArray)
                } else {
                    emptyList()
                }
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    private fun parseJSONArray(array: org.json.JSONArray): List<InstagramUser> {
        val users = mutableListOf<InstagramUser>()
        for (i in 0 until array.length()) {
            val item = array.getJSONObject(i)
            val stringListData = item.optJSONArray("string_list_data") ?: continue
            for (j in 0 until stringListData.length()) {
                val data = stringListData.getJSONObject(j)
                val value = data.optString("value")
                if (value.isNotEmpty()) {
                    users.add(InstagramUser(username = value, userId = value))
                }
            }
        }
        return users
    }
}
