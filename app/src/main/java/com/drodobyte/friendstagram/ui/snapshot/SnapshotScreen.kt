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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import com.drodobyte.friendstagram.R
import com.drodobyte.friendstagram.domain.model.Instagram
import com.drodobyte.friendstagram.domain.model.User
import com.drodobyte.friendstagram.ui.common.TopAppBar
import kotlin.reflect.KFunction1

@Composable
fun SnapshotScreen(
    id: Long,
    viewModel: SnapshotViewModel,
    onBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    var isSearchMode by remember { mutableStateOf(false) }

    LaunchedEffect(id) {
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
        if (state.snapshot == null || state.stats == null) return@Scaffold

        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            with(state) {
                UsersColumn(
                    header = R.string.followers,
                    users = snapshot!!.user.followers,
                    gained = stats!!.followers,
                    lost = stats.unfollowers,
                    nonMutual = emptyList(),
                    filter = query,
                    onClick = viewModel::clicked
                )
                UsersColumn(
                    header = R.string.following,
                    users = snapshot.user.following,
                    gained = emptyList(),
                    lost = emptyList(),
                    nonMutual = stats.nonMutual,
                    filter = query,
                    onClick = viewModel::clicked
                )
            }
        }
    }
}

@Composable
private fun RowScope.UsersColumn(
    header: Int,
    users: Instagram.User.Followers,
    gained: List<User>,
    lost: List<User>,
    nonMutual: List<User>,
    filter: String,
    onClick: KFunction1<User, Unit>
) = Column(modifier = Modifier.weight(1f)) {
    Text(
        text = stringResource(header),
        style = MaterialTheme.typography.titleLarge,
        modifier = Modifier.padding(bottom = 8.dp)
    )
    Users(
        list = users,
        gained = gained,
        lost = lost,
        nonMutual = nonMutual,
        filter = filter,
        onClick = onClick
    )
}

@Composable
private fun Users(
    list: Instagram.User.Followers,
    gained: List<User>,
    lost: List<User>,
    nonMutual: List<User>,
    filter: String,
    onClick: (User) -> Unit
) = LazyColumn(
    modifier = Modifier.fillMaxSize(),
    verticalArrangement = Arrangement.spacedBy(4.dp),
    contentPadding = PaddingValues(bottom = 16.dp)
) {
    items(
        items =
            buildList {
                addAll(elements = lost)
                addAll(elements = list)
            }.filter { it.name.contains(other = filter, ignoreCase = true) }
    ) {
        User(it, it.what(gained = gained, lost = lost, nonMutual = nonMutual)) { onClick(it) }
    }
}

private fun User.what(
    gained: List<User>,
    lost: List<User>,
    nonMutual: List<User>
) = when (this) {
    in gained -> What.Gained
    in lost -> What.Lost
    in nonMutual -> What.NonMutual
    else -> What.Else
}

@Composable
private fun User(
    user: User,
    what: What,
    onClick: () -> Unit
) = Card(
    modifier = Modifier
        .fillMaxWidth()
        .clickable { onClick() },
    colors = CardDefaults.cardColors(
        containerColor = what.color
    )
) {
    Column(
        modifier = Modifier.padding(12.dp)
    ) {
        Text(
            text = user.id,
            style = MaterialTheme.typography.bodySmall
        )
    }
}

private enum class What { Gained, Lost, NonMutual, Else }

private val What.color
    @Composable
    get() = when (this) {
        What.Gained -> baseColor().greenish
        What.Lost -> baseColor().reddish
        What.NonMutual -> baseColor().orangeish
        What.Else -> baseColor()
    }

@Composable
private fun baseColor() = MaterialTheme.colorScheme.surfaceVariant
private val Color.reddish get() = copy(red = red + 0.1f)
private val Color.greenish get() = copy(green = green + 0.1f)
private val Color.orangeish get() = copy(green = green + 0.1f, red = red + 0.2f)
