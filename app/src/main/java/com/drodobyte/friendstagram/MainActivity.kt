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
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.ui.NavDisplay
import androidx.room.Room
import com.drodobyte.friendstagram.data.local.AppDatabase
import com.drodobyte.friendstagram.data.parser.InstagramDataParser
import com.drodobyte.friendstagram.data.repository.SnapshotRepositoryImpl
import com.drodobyte.friendstagram.domain.usecase.CreateSnapshotUseCase
import com.drodobyte.friendstagram.ui.dashboard.DashboardScreen
import com.drodobyte.friendstagram.ui.dashboard.TimelineScreen
import com.drodobyte.friendstagram.ui.import.ImportScreen
import com.drodobyte.friendstagram.ui.import.ImportViewModel
import com.drodobyte.friendstagram.ui.list.ListScreen
import com.drodobyte.friendstagram.ui.navigation.DashboardKey
import com.drodobyte.friendstagram.ui.navigation.ImportKey
import com.drodobyte.friendstagram.ui.navigation.ListKey
import com.drodobyte.friendstagram.ui.navigation.ListType
import com.drodobyte.friendstagram.ui.navigation.Navigator
import com.drodobyte.friendstagram.ui.navigation.TimelineKey
import com.drodobyte.friendstagram.ui.navigation.rememberNavigationState
import com.drodobyte.friendstagram.ui.theme.FriendstagramTheme
import com.drodobyte.friendstagram.util.Fixture

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val db = Room.databaseBuilder(this, AppDatabase::class.java, "followers").build()

        setContent {
            FriendstagramTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val viewModel = viewModel {
                        ImportViewModel(
                            CreateSnapshotUseCase(
                                repository = SnapshotRepositoryImpl(db.snapshotDao()),
                                parser = InstagramDataParser(),
                                context = this@MainActivity
                            )
                        )
                    }

                    InstagramApp(viewModel)
                }
            }
        }
    }
}

@Composable
fun InstagramApp(viewModel: ImportViewModel) {
    val startRoute = DashboardKey
    val topLevelRoutes = setOf(DashboardKey, ImportKey)

    val navigationState = rememberNavigationState(
        startRoute = startRoute,
        topLevelRoutes = topLevelRoutes
    )
    val navigator = remember { Navigator(navigationState) }

    val entryProvider = @Composable { key: Any ->
        when (key) {
            is DashboardKey -> {
                DashboardScreen(
                    onImportClick = { navigator.navigate(ImportKey) },
                    onUnfollowersClick = { navigator.navigate(ListKey(ListType.UNFOLLOWERS)) },
                    onNonMutualClick = { navigator.navigate(ListKey(ListType.NON_MUTUAL)) },
                    onTimelineClick = { navigator.navigate(TimelineKey) }
                )
            }

            is ImportKey -> ImportScreen(navigator = navigator, viewModel = viewModel)
            is ListKey -> ListScreen(key = key, navigator = navigator)
            is TimelineKey ->
                TimelineScreen(
                    onBackClick = { navigator.goBack() },
                    instagram = Fixture.instagram
                )

            else -> DashboardScreen(
                onImportClick = { navigator.navigate(ImportKey) },
                onUnfollowersClick = { navigator.navigate(ListKey(ListType.UNFOLLOWERS)) },
                onNonMutualClick = { navigator.navigate(ListKey(ListType.NON_MUTUAL)) },
                onTimelineClick = { navigator.navigate(TimelineKey) }
            )
        }
    }

    NavDisplay(
        entries = navigationState.toEntries(entryProvider),
        onBack = { navigator.goBack() }
    )
}
