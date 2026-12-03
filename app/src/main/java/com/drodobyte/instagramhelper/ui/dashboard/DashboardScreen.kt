package com.drodobyte.instagramhelper.ui.dashboard

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.drodobyte.instagramhelper.ui.navigation.DashboardKey
import com.drodobyte.instagramhelper.ui.navigation.ImportKey
import com.drodobyte.instagramhelper.ui.navigation.ListKey
import com.drodobyte.instagramhelper.ui.navigation.ListType

@Composable
fun DashboardScreen(
    modifier: Modifier = Modifier,
    onImportClick: () -> Unit,
    onUnfollowersClick: () -> Unit,
    onNonMutualClick: () -> Unit
) {
    val viewModel: DashboardViewModel = androidx.lifecycle.viewmodel.compose.viewModel()
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.loadSummary()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Dashboard",
            style = MaterialTheme.typography.headlineLarge
        )

        // Summary Section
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
                Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                    Icon(Icons.Default.DateRange, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = "Last import: ${uiState.lastImportDate}")
                }
                Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                    Icon(Icons.Default.List, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = "Unfollowers found: ${uiState.unfollowersCount}")
                }
            }
        }

        // Navigation Buttons
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            NavigationCard(
                title = "Import Instagram Data",
                icon = Icons.Default.DateRange,
                onClick = onImportClick
            )
            NavigationCard(
                title = "Unfollowers",
                icon = Icons.Default.Person,
                onClick = onUnfollowersClick
            )
            NavigationCard(
                title = "Non-Mutual Connections",
                icon = Icons.Default.List,
                onClick = onNonMutualClick
            )
        }
    }
}

@Composable
fun NavigationCard(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        colors = CardDefaults.cardColors()
    ) {
        Row(
            modifier = Modifier
                .padding(24.dp)
                .fillMaxWidth(),
            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = title, style = MaterialTheme.typography.titleLarge)
            Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(28.dp))
        }
    }
}
