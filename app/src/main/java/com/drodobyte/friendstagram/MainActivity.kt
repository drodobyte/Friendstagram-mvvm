package com.drodobyte.friendstagram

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
import androidx.navigation3.ui.NavDisplay
import com.drodobyte.friendstagram.di.DI
import com.drodobyte.friendstagram.ui.common.requestDirSelection
import com.drodobyte.friendstagram.ui.dashboard.DashboardScreen
import com.drodobyte.friendstagram.ui.dashboard.DashboardViewModel
import com.drodobyte.friendstagram.ui.navigation.DashboardKey
import com.drodobyte.friendstagram.ui.navigation.Navigator
import com.drodobyte.friendstagram.ui.navigation.SnapshotKey
import com.drodobyte.friendstagram.ui.navigation.rememberNavigationState
import com.drodobyte.friendstagram.ui.snapshot.SnapshotScreen
import com.drodobyte.friendstagram.ui.snapshot.SnapshotViewModel
import com.drodobyte.friendstagram.ui.theme.FriendstagramTheme

class MainActivity : ComponentActivity() {

    private val di by lazy { DI(this) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val launcher = requestDirSelection { dir -> di.dashboardViewModel.import(dir) }

        setContent {
            FriendstagramTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    InstagramApp(
                        dashboardViewModel = di.dashboardViewModel,
                        snapshotViewModel = di.snapshotViewModel,
                        onImport = { launcher.launch(null) },
                    )
                }
            }
        }
    }
}

@Composable
fun InstagramApp(
    dashboardViewModel: DashboardViewModel,
    snapshotViewModel: SnapshotViewModel,
    onImport: () -> Unit,
) {
    val startRoute = DashboardKey
    val topLevelRoutes = setOf(DashboardKey)

    val navigationState = rememberNavigationState(
        startRoute = startRoute,
        topLevelRoutes = topLevelRoutes
    )
    val nav = remember { Navigator(navigationState) }

    val entryProvider = @Composable { key: Any ->
        when (key) {
            is DashboardKey -> {
                DashboardScreen(
                    viewModel = dashboardViewModel,
                    onSnapshotClick = { nav.navigate(SnapshotKey(it.timestamp)) },
                    onImport = onImport
                )
            }

            is SnapshotKey -> SnapshotScreen(key.timestamp, snapshotViewModel) { }
            else -> {}
        }
    }

    NavDisplay(
        entries = navigationState.toEntries(entryProvider),
        onBack = { nav.goBack() }
    )
}
