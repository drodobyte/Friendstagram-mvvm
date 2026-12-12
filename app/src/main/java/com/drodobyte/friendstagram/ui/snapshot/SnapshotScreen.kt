package com.drodobyte.friendstagram.ui.snapshot

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.drodobyte.friendstagram.domain.model.User
import com.drodobyte.friendstagram.ui.common.TopAppBar

@Composable
fun SnapshotScreen(
    id: Long,
    viewModel: SnapshotViewModel,
    onBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    var isSearchMode by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.loadSnapshot(id)
    }

    Scaffold(
        topBar = {
            if (isSearchMode) {
                TopAppBar(
                    title = {
                        TextField(
                            value = state.query,
                            onValueChange = { viewModel.onSearch(it) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            placeholder = { Text("Search users...") },
                            trailingIcon = {
                                IconButton(onClick = {
                                    isSearchMode = false
                                    viewModel.onSearch("")
                                }) {
                                    Icon(Icons.Default.Close, contentDescription = "Clear search")
                                }
                            }
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = {
                            isSearchMode = false
                            viewModel.onSearch("")
                        }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    }
                )
            } else {
                TopAppBar(
                    title = { Text("Snapshot Details") },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    },
                    actions = {
                        IconButton(onClick = { isSearchMode = true }) {
                            Icon(Icons.Default.Search, contentDescription = "Search")
                        }
                    }
                )
            }
        }
    ) { paddingValues ->
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Followers List
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Followers",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    contentPadding = PaddingValues(bottom = 16.dp)
                ) {
                    items(
                        items = state.snapshot?.user?.followers?.filter {
                            it.name.contains(state.query, ignoreCase = true)
                        } ?: emptyList()
                    ) { user ->
                        UserItem(user)
                    }
                }
            }

            // Followings List
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Following",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    contentPadding = PaddingValues(bottom = 16.dp)
                ) {
                    items(
                        items = state.snapshot?.user?.following?.filter {
                            it.name.contains(state.query, ignoreCase = true)
                        } ?: emptyList()
                    ) { user ->
                        UserItem(user)
                    }
                }
            }
        }
    }
}

@Composable
private fun UserItem(user: User) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier.padding(12.dp)
        ) {
            Text(
                text = user.name,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = user.id,
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}
