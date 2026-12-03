package com.drodobyte.instagramhelper.ui.import

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.drodobyte.instagramhelper.ui.navigation.Navigator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.InputStream

@Composable
fun ImportScreen(
    modifier: Modifier = Modifier,
    navigator: Navigator
) {
    val viewModel: ImportViewModel = viewModel()
    val uiState by viewModel.uiState.collectAsState()

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let {
            viewModel.importFile(uri.toString())
            // In a real app, we would open an input stream from the URI
            // and pass it to the viewModel.
            // For this demo, we just pass a dummy string.
            // viewModel.importFile(uri.toString())
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally
    ) {
        Icon(
            Icons.Default.CloudUpload,
            contentDescription = null,
            modifier = Modifier.size(64.dp),
            tint = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Import Instagram Data",
            style = MaterialTheme.typography.headlineMedium
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Select a JSON file exported from Instagram to analyze your followers.",
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(32.dp))

        if (uiState.isLoading) {
            CircularProgressIndicator()
        } else {
            Button(
                onClick = { launcher.launch("application/json") },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Select JSON File")
            }
        }

        if (uiState.successMessage != null) {
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text =
                    uiState.successMessage!!, // FIXME
                color = MaterialTheme.colorScheme.primary
            )
            Button(onClick = { viewModel.clearSuccess() }) {
                Text("OK")
            }
        }

        if (uiState.errorMessage != null) {
            Spacer(modifier = Modifier.height(16.dp))
            Text(text = uiState.errorMessage!!, color = MaterialTheme.colorScheme.error)
            Button(onClick = { viewModel.clearError() }) {
                Text("Dismiss")
            }
        }
    }
}
