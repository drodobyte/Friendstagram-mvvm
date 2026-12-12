package com.drodobyte.friendstagram.ui.snapshot

import androidx.compose.foundation.clickable
import androidx.compose.animation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import com.drodobyte.friendstagram.R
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

    val uriHandler = LocalUriHandler.current
    LaunchedEffect(state.url) {
        state.url?.let { uriHandler.openUri(it.toUri().toString()) }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.details)) },
                navigationIcon = {
                    IconButton(onClick = {
                        if (isSearchMode) {
                            isSearchMode = false
                            viewModel.onSearch("")
                        } else {
                            onBack()
                        }
                    }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        floatingActionButton = {
            Box(contentAlignment = Alignment.BottomEnd) {
                AnimatedVisibility(
                    visible = isSearchMode,
                    enter = fadeIn() + expandHorizontally(),
                    exit = fadeOut() + shrinkHorizontally()
                ) {
                    Surface(
                        modifier = Modifier
                            .width(300.dp)
                            .wrapContentHeight(),
                        shape = MaterialTheme.shapes.extraLarge,
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        tonalElevation = 6.dp
                    ) {
                        TextField(
                            value = state.query,
                            onValueChange = { viewModel.onSearch(it) },
                            singleLine = true,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                            placeholder = { Text(stringResource(R.string.search_users)) },
                            trailingIcon = {
                                IconButton(onClick = {
                                    isSearchMode = false
                                    viewModel.onSearch("")
                                }) {
                                    Icon(Icons.Default.Close, contentDescription = "Clear search")
                                }
                            }
                        )
                    }
                }

                AnimatedVisibility(
                    visible = !isSearchMode,
                    enter = fadeIn() + scaleIn(),
                    exit = fadeOut() + scaleOut()
                ) {
                    FloatingActionButton(
                        onClick = { isSearchMode = true }
                    ) {
                        Icon(Icons.Default.Search, contentDescription = "Search")
                    }
                }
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
                    text = stringResource(R.string.followers),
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
                        User(user) { viewModel.clicked(user) }
                    }
                }
            }

            // Followings List
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.following),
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
                        User(user) { viewModel.clicked(user) }
                    }
                }
            }
        }
    }
}

@Composable
private fun User(
    user: User,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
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
