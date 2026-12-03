package com.drodobyte.instagramhelper

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import com.drodobyte.instagramhelper.ui.dashboard.DashboardScreen
import com.drodobyte.instagramhelper.ui.import.ImportScreen
import com.drodobyte.instagramhelper.ui.list.ListScreen
import com.drodobyte.instagramhelper.ui.navigation.DashboardKey
import com.drodobyte.instagramhelper.ui.navigation.ImportKey
import com.drodobyte.instagramhelper.ui.navigation.ListKey
import com.drodobyte.instagramhelper.ui.navigation.ListType
import com.drodobyte.instagramhelper.ui.navigation.Navigator
import androidx.navigation3.ui.NavDisplay
import com.drodobyte.instagramhelper.ui.navigation.rememberNavigationState

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    InstagramApp()
                }
            }
        }
    }
}

@Composable
fun InstagramApp() {
    val startRoute = DashboardKey
    val topLevelRoutes = setOf(DashboardKey, ImportKey)

    val navigationState = rememberNavigationState(
        startRoute = startRoute,
        topLevelRoutes = topLevelRoutes
    )
    val navigator = remember { Navigator(navigationState) }

    val entryProvider =  @Composable { key: Any ->
        when (key) {
            is DashboardKey -> {
                DashboardScreen(
                    onImportClick = { navigator.navigate(ImportKey) },
                    onUnfollowersClick = { navigator.navigate(ListKey(ListType.UNFOLLOWERS)) },
                    onNonMutualClick = { navigator.navigate(ListKey(ListType.NON_MUTUAL)) }
                )
            }
            is ImportKey -> ImportScreen(navigator = navigator)
            is ListKey -> ListScreen(key = key, navigator = navigator)
            else -> DashboardScreen(
                onImportClick = { navigator.navigate(ImportKey) },
                onUnfollowersClick = { navigator.navigate(ListKey(ListType.UNFOLLOWERS)) },
                onNonMutualClick = { navigator.navigate(ListKey(ListType.NON_MUTUAL)) }
            )
        }
    }

    NavDisplay(
        entries = navigationState.toEntries(entryProvider),
        onBack = { navigator.goBack() }
    )
}
