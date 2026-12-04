package com.drodobyte.instagramhelper.ui.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
enum class ListType {
    UNFOLLOWERS,
    NON_MUTUAL
}

@Serializable
object DashboardKey : NavKey

@Serializable
object ImportKey : NavKey

@Serializable
data class ListKey(val type: ListType) : NavKey

@Serializable
object TimelineKey : NavKey
