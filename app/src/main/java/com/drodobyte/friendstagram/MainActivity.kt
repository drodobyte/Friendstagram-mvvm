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
import com.drodobyte.friendstagram.data.local.AppDatabase
import com.drodobyte.friendstagram.data.parser.InstagramDataParser
import com.drodobyte.friendstagram.data.repository.SnapshotRepositoryImpl
import com.drodobyte.friendstagram.domain.usecase.CreateSnapshotUseCase
import com.drodobyte.friendstagram.ui.dashboard.DashboardScreen
import com.drodobyte.friendstagram.ui.navigation.DashboardKey
import com.drodobyte.friendstagram.ui.navigation.Navigator
import com.drodobyte.friendstagram.ui.navigation.TimelineKey
import com.drodobyte.friendstagram.ui.navigation.rememberNavigationState
import com.drodobyte.friendstagram.ui.theme.FriendstagramTheme
import com.drodobyte.friendstagram.util.Fixture
import androidx.room.Room

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            FriendstagramTheme {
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
    val context = androidx.compose.ui.platform.LocalContext.current

    val createSnapshotUseCase = remember {
        val db = Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "friendstagram_db"
        ).build()
        val snapshotDao = db.snapshotDao()
        val repository = SnapshotRepositoryImpl(snapshotDao)
        val parser = InstagramDataParser()
        CreateSnapshotUseCase(repository, parser, context)
    }

    val startRoute = DashboardKey
    val topLevelRoutes = setOf(DashboardKey, TimelineKey)

    val navigationState = rememberNavigationState(
        startRoute = startRoute,
        topLevelRoutes = topLevelRoutes
    )
    val navigator = remember { Navigator(navigationState) }

    val entryProvider = @Composable { key: Any ->
        when (key) {
            is DashboardKey -> {
                DashboardScreen(
                    instagram = Fixture.instagram,
                    createSnapshotUseCase = createSnapshotUseCase
                )
            }

            else -> {}
        }
    }

    NavDisplay(
        entries = navigationState.toEntries(entryProvider),
        onBack = { navigator.goBack() }
    )
}
