package com.drodobyte.instagramhelper.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSerializable
import androidx.compose.runtime.setValue
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.rememberDecoratedNavEntries
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.serialization.NavKeySerializer
import androidx.navigation3.ui.NavDisplay
import androidx.savedstate.compose.serialization.serializers.MutableStateSerializer

@Composable
fun rememberNavigationState(
    startRoute: NavKey,
    topLevelRoutes: Set<NavKey>
): NavigationState {

    val topLevelRoute = rememberSerializable(
        startRoute, topLevelRoutes,
        serializer = MutableStateSerializer(NavKeySerializer())
    ) {
        mutableStateOf(startRoute)
    }
    val backStacks = topLevelRoutes.associateWith { key -> rememberNavBackStack(key) }

    return remember(startRoute, topLevelRoutes) {
        NavigationState(
            startRoute = startRoute,
            topLevelRoute = topLevelRoute,
            backStacks = backStacks
        )
    }
}

@Suppress("UNCHECKED_CAST")
class NavigationState(
    val startRoute: NavKey,
    topLevelRoute: MutableState<NavKey>,
    val backStacks: Map<NavKey, NavBackStack<NavKey>>
) {
    fun toEntries(entryProvider: @Composable (Any) -> Unit) =
        backStacks[topLevelRoute]!!.map { NavEntry(key = it, content = entryProvider) }

    var topLevelRoute: NavKey by topLevelRoute
    val stacksInUse: List<NavKey>
        get() = if (topLevelRoute == startRoute) {
            listOf(startRoute)
        } else {
            listOf(startRoute, topLevelRoute)
        }
}

class Navigator(val state: NavigationState) {

    fun navigate(route: NavKey) {
        // Only push route if it's not the current top-level route and not already in this stack.
        if (state.topLevelRoute != route && !state.backStacks[state.topLevelRoute]!!.contains(route)) {
            state.backStacks[state.topLevelRoute]?.add(route)
        } else if (state.topLevelRoute == route) {
             // Optionally, handle re-entry logic here if needed
        }
    }

    fun goBack() {
        val currentStack = state.backStacks[state.topLevelRoute] ?: return
        val poppedRoute = currentStack.removeLastOrNull()

        if (poppedRoute == null) return // Nothing to pop

        // If the stack is now empty, we must transition back to the start route
        if (currentStack.isEmpty()) {
            state.topLevelRoute = state.startRoute
        } else if (poppedRoute == state.topLevelRoute) {
            // Edge case: If we popped the top level itself, reset.
            state.topLevelRoute = state.startRoute
        }
    }
}
