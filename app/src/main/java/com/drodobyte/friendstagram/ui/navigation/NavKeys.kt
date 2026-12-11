package com.drodobyte.friendstagram.ui.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
object DashboardKey : NavKey

@Serializable
data class SnapshotKey(val timestamp: Long) : NavKey
