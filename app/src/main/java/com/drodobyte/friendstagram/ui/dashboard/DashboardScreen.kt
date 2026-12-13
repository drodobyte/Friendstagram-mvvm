package com.drodobyte.friendstagram.ui.dashboard

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.drodobyte.friendstagram.R
import com.drodobyte.friendstagram.domain.model.Instagram.User.Snapshot
import com.drodobyte.friendstagram.ui.common.dateShort
import com.drodobyte.friendstagram.ui.common.epochDay
import com.drodobyte.friendstagram.ui.common.openInputStreams

@Composable
fun DashboardScreen(
    modifier: Modifier = Modifier,
    viewModel: DashboardViewModel,
    onSnapshotClick: (Snapshot) -> Unit
) {
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    var snackbarMessage by remember { mutableStateOf<String?>(null) }

    val uiState by viewModel.uiState.collectAsState()
    val allowedDays = with(uiState.snapshots) { remember(size) { map { it.timestamp.epochDay } } }

    val successMessage = stringResource(R.string.imported_successfully)
    val errorMessage = stringResource(R.string.error_importing)
    val twoFilesOnly = stringResource(R.string.two_files_only)

    val launcher =
        rememberLauncherForActivityResult(ActivityResultContracts.GetMultipleContents()) { uris: List<Uri> ->
            if (uris.size == 2) {
                context.openInputStreams(uris[0], uris[1]) { stream1, stream2 ->
                    runCatching {
                        viewModel.importJsonFiles(stream1!!, stream2!!) {
                            it.onSuccess { snackbarMessage = successMessage }
                            it.onFailure { snackbarMessage = errorMessage }
                        }
                    }.onFailure {
                        snackbarMessage = errorMessage
                    }
                }
            } else {
                snackbarMessage = twoFilesOnly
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
                onClick = {
                    launcher.launch("application/json")
                },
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
            var snapshotToDelete by remember { mutableStateOf<Snapshot?>(null) }
            var showDatePicker by remember { mutableStateOf(false) }
            val datePickerState = rememberDatePickerState(
                selectableDates = object : SelectableDates {
                    override fun isSelectableDate(utcTimeMillis: Long) =
                        utcTimeMillis.epochDay in allowedDays
                }
            )

            if (showDatePicker) {
                DatePickerDialog(
                    onDismissRequest = { showDatePicker = false },
                    confirmButton = {
                        TextButton(onClick = {
                            datePickerState.selectedDateMillis?.let {
                                snackbarMessage = "Selected date: ${it.dateShort}"
                            }
                            showDatePicker = false
                        }) {
                            Text("OK")
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showDatePicker = false }) {
                            Text("Cancel")
                        }
                    }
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
                stats = uiState.stats,
                onClick = onSnapshotClick,
                onLongClick = { snapshotToDelete = it },
                onDateSelected = { timestamp ->
                    showDatePicker = true
                }
            )
        }
    }
}
