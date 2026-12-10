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

@Composable
fun DashboardScreen(
    modifier: Modifier = Modifier,
    viewModel: DashboardViewModel
) {
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    var snackbarMessage by remember { mutableStateOf<String?>(null) }

    val uiState by viewModel.uiState.collectAsState()

    val successMessage = stringResource(R.string.imported_successfully)
    val errorMessage = stringResource(R.string.error_importing)
    val twoFilesOnly = stringResource(R.string.two_files_only)

    val launcher =
        rememberLauncherForActivityResult(ActivityResultContracts.GetMultipleContents()) { uris: List<Uri> ->
            if (uris.size == 2) {
                context.contentResolver.openInputStream(uris[0]).use { stream1 ->
                    stream1?.let {
                        context.contentResolver.openInputStream(uris[1]).use { stream2 ->
                            stream2?.let {
                                viewModel.importJsonFiles(stream1, stream2) {
                                    it.onSuccess { snackbarMessage = successMessage }
                                    it.onFailure { snackbarMessage = errorMessage }
                                }
                            }
                        }
                    }
                }
            } else {
                snackbarMessage = twoFilesOnly
            }
        }

    LaunchedEffect(Unit) {
        viewModel.loadSummary()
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
                text = "Dashboard",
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
                                uiState.lastImport
                            )
                        )
                    }
                    if (uiState.unfollowers != 0)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.AutoMirrored.Filled.List, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = stringResource(
                                    R.string.unfollowers_found,
                                    uiState.unfollowers
                                )
                            )
                        }
                }
            }

            TimelineContent(
                instagram = uiState.instagram,
                modifier = Modifier.weight(1f)
            )
        }
    }
}
