package com.drodobyte.friendstagram.ui.dashboard

import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardDoubleArrowDown
import androidx.compose.material.icons.filled.KeyboardDoubleArrowUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.drodobyte.friendstagram.R
import com.drodobyte.friendstagram.domain.model.Instagram.User.Snapshot
import com.drodobyte.friendstagram.domain.model.Instagram.User.Snapshots
import com.drodobyte.friendstagram.domain.usecase.StatsUseCase.Stats
import com.drodobyte.friendstagram.domain.usecase.StatsUseCase.Stats.Trend
import com.drodobyte.friendstagram.domain.usecase.StatsUseCase.Stats.Trend.Both
import com.drodobyte.friendstagram.domain.usecase.StatsUseCase.Stats.Trend.Down
import com.drodobyte.friendstagram.domain.usecase.StatsUseCase.Stats.Trend.None
import com.drodobyte.friendstagram.domain.usecase.StatsUseCase.Stats.Trend.Up
import com.drodobyte.friendstagram.ui.common.dateShort
import kotlinx.coroutines.launch

@Composable
fun SnapshotsCards(
    modifier: Modifier = Modifier,
    snapshots: Snapshots,
    selected: Snapshot?,
    stats: List<Stats>,
    onClick: (Snapshot) -> Unit,
    onLongClick: (Snapshot) -> Unit,
    onDateSelected: (Long) -> Unit,
    onPage: (Int) -> Unit
) {
    val pagerState = rememberPagerState(pageCount = { snapshots.size })
    selected?.let {
        LaunchedEffect(selected) {
            snapshots.indexOf(selected).let { i ->
                if (i >= 0) launch { pagerState.animateScrollToPage(i) }
            }
        }
    }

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
                LaunchedEffect(pagerState.settledPage) {
                    onPage(pagerState.settledPage)
                }
                SnapshotCard(
                    snapshot = snapshots[page],
                    index = page + 1,
                    total = snapshots.size,
                    stats = stats[page],
                    onClick = onClick,
                    onLongClick = onLongClick,
                    onDateSelected = onDateSelected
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
    stats: Stats,
    onClick: (Snapshot) -> Unit,
    onLongClick: (Snapshot) -> Unit,
    onDateSelected: (Long) -> Unit,
) {
    val user = snapshot.user

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(400.dp)
            .combinedClickable(
                onLongClick = { onLongClick(snapshot) },
                onClick = { onClick(snapshot) }),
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
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.clickable { onDateSelected(snapshot.timestamp) }
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    Stats(
                        label = stringResource(R.string.followers),
                        count = user.followers.size,
                        trend = stats.followersTrend
                    )
                    Stats(
                        label = stringResource(R.string.following),
                        count = user.following.size,
                        trend = stats.followingsTrend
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
private fun Stats(
    label: String,
    count: Int,
    trend: Trend = None
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Trend(Up, trend)
        Spacer(Modifier.height(12.dp))

        Text(text = label, style = MaterialTheme.typography.labelMedium)
        Text(
            text = count.toString(),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(Modifier.height(12.dp))
        Trend(Down, trend)
    }
}

@Composable
private fun Trend(anchor: Trend, trend: Trend) =
    Box(
        modifier = Modifier.height(32.dp),
        contentAlignment = Alignment.Center
    ) {
        if (anchor == trend || trend == Both)
            Surface(
                color = MaterialTheme.colorScheme.tertiaryContainer,
                contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                shape = CircleShape,
                modifier = Modifier.size(48.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(imageVector = anchor.icon, contentDescription = null)
                }
            }
    }

private val Trend.icon
    get() = when (this) {
        Up -> Icons.Default.KeyboardDoubleArrowUp
        Down -> Icons.Default.KeyboardDoubleArrowDown
        else -> Icons.Default.KeyboardDoubleArrowUp
    }
