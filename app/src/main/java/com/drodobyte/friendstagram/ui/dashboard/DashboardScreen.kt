package com.drodobyte.friendstagram.ui.dashboard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.drodobyte.friendstagram.R
import com.drodobyte.friendstagram.domain.model.Instagram.User.Snapshot
import com.drodobyte.friendstagram.ui.common.epochDay

@Composable
fun DashboardScreen(
    modifier: Modifier = Modifier,
    viewModel: DashboardViewModel,
    onSnapshotClick: (Snapshot) -> Unit,
    onImport: () -> Unit
) {
    val snackbarHostState = remember { SnackbarHostState() }
    var snackbarMessage by remember { mutableStateOf<String?>(null) }

    val uiState by viewModel.uiState.collectAsState()
    val allowedDays = with(uiState.snapshots) { remember(size) { map { it.timestamp.epochDay } } }

    var selectedTimeline by remember { mutableStateOf(uiState.snapshotSelected?.timestamp) }
    val graphPoints = remember(uiState.snapshots) {
        uiState.snapshots.map { snapshot ->
            GraphPoint(
                timestamp = snapshot.timestamp,
                followersCount = snapshot.user.followers.size,
                followingCount = snapshot.user.following.size
            )
        }
    }

    LaunchedEffect(Unit) {
        viewModel.loadInstagram()
    }

    LaunchedEffect(snackbarMessage) {
        snackbarMessage?.let {
            snackbarHostState.showSnackbar(it)
            snackbarMessage = null
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { onImport() },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(Icons.Default.UploadFile, contentDescription = "Import JSON")
            }
        }
    ) { paddingValues ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = stringResource(R.string.dashboard),
                style = MaterialTheme.typography.headlineLarge
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            ) {
                Column(
                    modifier = modifier,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.DateRange, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = stringResource(
                                        R.string.last_import,
                                        uiState.lastImport ?: stringResource(R.string.never)
                                    )
                                )
                            }
                            if (uiState.newUnfollowers != 0)
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.AutoMirrored.Filled.List, contentDescription = null)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = stringResource(
                                            R.string.unfollowers_found,
                                            uiState.newUnfollowers
                                        )
                                    )
                                }
                            if (uiState.newFollowers != 0)
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.AutoMirrored.Filled.List, contentDescription = null)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = stringResource(
                                            R.string.followers_found,
                                            uiState.newFollowers
                                        )
                                    )
                                }
                            if (uiState.nonMutual != 0)
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.AutoMirrored.Filled.List, contentDescription = null)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = stringResource(
                                            R.string.non_mutual_found,
                                            uiState.nonMutual
                                        )
                                    )
                                }
                        }
                    }
                    FollowersFollowingGraph(
                        points = graphPoints,
                        selectedTimestamp = selectedTimeline,
                        onGraphClick = { timestamp -> viewModel.dateSelected(timestamp) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp)
                    )
                    var snapshotToDelete by remember { mutableStateOf<Snapshot?>(null) }
                    var showDatePicker by remember { mutableStateOf(false) }
                    val datePickerState = rememberDatePickerState(
                        selectableDates = object : SelectableDates {
                            override fun isSelectableDate(utcTimeMillis: Long) =
                                utcTimeMillis.epochDay in allowedDays
                        }
                    )

                    LaunchedEffect(datePickerState.selectedDateMillis) {
                        datePickerState.selectedDateMillis?.let {
                            showDatePicker = false
                            viewModel.dateSelected(it)
                        }
                    }

                    if (showDatePicker) {
                        DatePickerDialog(
                            onDismissRequest = { showDatePicker = false },
                            confirmButton = {},
                        ) {
                            DatePicker(state = datePickerState)
                        }
                    }

                    if (snapshotToDelete != null) {
                        AlertDialog(
                            onDismissRequest = { snapshotToDelete = null },
                            title = { Text(stringResource(R.string.delete_snapshot_title)) },
                            text = { Text(stringResource(R.string.delete_snapshot_message)) },
                            confirmButton = {
                                TextButton(
                                    onClick = {
                                        snapshotToDelete?.let { viewModel.delete(it) }
                                        snapshotToDelete = null
                                    }
                                ) {
                                    Text(stringResource(R.string.confirm))
                                }
                            },
                            dismissButton = {
                                TextButton(onClick = { snapshotToDelete = null }) {
                                    Text(stringResource(R.string.cancel))
                                }
                            }
                        )
                    }
                    SnapshotsCards(
                        modifier = Modifier.weight(1f),
                        snapshots = uiState.snapshots,
                        selected = uiState.snapshotSelected,
                        stats = uiState.stats,
                        onClick = onSnapshotClick,
                        onLongClick = { snapshotToDelete = it },
                        onDateSelected = { showDatePicker = true },
                        onPage = { selectedTimeline = uiState.snapshots[it].timestamp })
                }
                if (uiState.isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
            }
        }
    }
}
