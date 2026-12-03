package com.drodobyte.instagramhelper.ui.list

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.drodobyte.instagramhelper.domain.model.InstagramUser
import com.drodobyte.instagramhelper.ui.navigation.ListKey
import com.drodobyte.instagramhelper.ui.navigation.ListType
import com.drodobyte.instagramhelper.ui.navigation.Navigator

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListScreen(
    key: ListKey,
    modifier: Modifier = Modifier,
    navigator: Navigator
) {
    val viewModel: ListViewModel = viewModel()
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(key) {
        viewModel.loadUsers(key.type.name)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (key.type == ListType.UNFOLLOWERS) "Unfollowers" else "Non-Mutual Connections") },
                navigationIcon = {
                    IconButton(onClick = { navigator.goBack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
                    }
                }
            )
        }
    ) { paddingValues ->
        Box(modifier = modifier.padding(paddingValues)) {
            if (uiState.isLoading) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            } else if (uiState.users.isEmpty()) {
                Text("No users found", modifier = Modifier.align(Alignment.Center))
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(uiState.users) { user ->
                        ListItem(
                            headlineContent = { Text(user.username) },
                            leadingContent = {
                                Icon(Icons.Default.AccountCircle, contentDescription = null, modifier = Modifier.size(40.dp))
                            }
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopAppBar(
    title: @Composable () -> Unit,
    navigationIcon: @Composable (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {}
) {
    androidx.compose.material3.TopAppBar(
        title = title,
        navigationIcon = navigationIcon!!,
        actions = actions
    )
}
