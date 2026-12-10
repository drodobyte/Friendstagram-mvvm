package com.drodobyte.friendstagram.ui.dashboard

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.drodobyte.friendstagram.R
import com.drodobyte.friendstagram.domain.model.Instagram
import java.text.SimpleDateFormat
import java.util.*
import com.drodobyte.friendstagram.domain.model.Instagram.User.Timeline.Snapshots as Snapshots

@Composable
fun TimelineContent(
    modifier: Modifier = Modifier,
    snapshots: Snapshots
) {
    val pagerState = rememberPagerState(pageCount = { snapshots.size })
    val dateFormat = remember { SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize(),
                pageSpacing = 32.dp
            ) { page ->
                val snapshot = snapshots[page]
                SnapshotCard(snapshot, dateFormat)
            }
        }

        if (snapshots.isNotEmpty())
            Text(
                text = stringResource(
                    R.string.snapshot_of, pagerState.currentPage + 1, snapshots.size
                ),
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(vertical = 16.dp)
            )
    }
}

@Composable
private fun SnapshotCard(
    snapshot: Instagram.User.Timeline.Snapshot,
    dateFormat: SimpleDateFormat
) {
    val user = snapshot.user
    val timestamp = dateFormat.format(Date(snapshot.timestamp))

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(400.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = timestamp,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "User:  ${user.name}",
                    style = MaterialTheme.typography.bodyLarge
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                StatItem(label = stringResource(R.string.followers), count = user.followers.size)
                StatItem(label = stringResource(R.string.following), count = user.following.size)
            }
        }
    }
}

@Composable
private fun StatItem(label: String, count: Int) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = label, style = MaterialTheme.typography.labelMedium)
        Text(
            text = count.toString(),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary
        )
    }
}
