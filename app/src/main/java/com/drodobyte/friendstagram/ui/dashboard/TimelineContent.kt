package com.drodobyte.friendstagram.ui.dashboard

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color.Companion.Green
import androidx.compose.ui.graphics.Color.Companion.Red
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.drodobyte.friendstagram.R
import com.drodobyte.friendstagram.domain.model.Instagram.User.Timeline.Snapshot
import com.drodobyte.friendstagram.domain.usecase.StatsUseCase.Stats
import com.drodobyte.friendstagram.ui.common.dateShort
import com.drodobyte.friendstagram.ui.dashboard.Trend.Down
import com.drodobyte.friendstagram.ui.dashboard.Trend.None
import com.drodobyte.friendstagram.ui.dashboard.Trend.Up
import com.drodobyte.friendstagram.domain.model.Instagram.User.Timeline.Snapshots as Snapshots

@Composable
fun TimelineContent(
    modifier: Modifier = Modifier,
    snapshots: Snapshots,
    stats: List<Stats>
) {
    val pagerState = rememberPagerState(pageCount = { snapshots.size })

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
                SnapshotCard(
                    snapshot = snapshots[page],
                    index = pagerState.currentPage + 1,
                    total = snapshots.size,
                    followersTrend = stats[page].trend,
                    followingTrend = Up
                )
            }
        }
    }
}

@Composable
private fun SnapshotCard(
    snapshot: Snapshot,
    index: Int,
    total: Int,
    followersTrend: Trend = None,
    followingTrend: Trend = None
) {
    val user = snapshot.user

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(400.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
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
                        text = snapshot.timestamp.dateShort,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    StatItem(
                        label = stringResource(R.string.followers),
                        count = user.followers.size,
                        trend = followersTrend
                    )
                    StatItem(
                        label = stringResource(R.string.following),
                        count = user.following.size,
                        trend = followingTrend
                    )
                }
            }

            Text(
                text = if (total == 1) "" else "$index/$total",
                style = MaterialTheme.typography.labelSmall,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(8.dp)
            )
        }
    }
}

@Composable
private fun StatItem(
    label: String,
    count: Int,
    trend: Trend = None
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        if (trend != None) {
            Icon(
                imageVector = if (trend == Up) Icons.Default.ArrowUpward else Icons.Default.ArrowDownward,
                contentDescription = null,
                tint = if (trend == Up) Green else Red
            )
        }
        Text(text = label, style = MaterialTheme.typography.labelMedium)
        Text(
            text = count.toString(),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary
        )
    }
}

enum class Trend {
    Up, Down, None
}

private val Stats.trend
    get() = when {
        followers.size > unfollowers.size -> Up
        followers.size < unfollowers.size -> Down
        else -> None
    }
