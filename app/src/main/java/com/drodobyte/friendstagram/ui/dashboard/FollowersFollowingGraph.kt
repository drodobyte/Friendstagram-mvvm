package com.drodobyte.friendstagram.ui.dashboard

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import kotlin.math.abs

data class GraphPoint(
    val timestamp: Long,
    val followersCount: Int,
    val followingCount: Int
)

@Composable
fun FollowersFollowingGraph(
    points: List<GraphPoint>,
    modifier: Modifier = Modifier,
    selectedTimestamp: Long? = null,
    onGraphClick: (Long) -> Unit = {},
) {
    if (points.size < 2) return

    val colorFollowers = MaterialTheme.colorScheme.primary
    val colorFollowing = MaterialTheme.colorScheme.error

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(200.dp)
    ) {
        val widthPx = constraints.maxWidth.toFloat()
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .scale(-1f, 1f)
                .pointerInput(points, widthPx) {
                    detectTapGestures { offset ->
                        val x = offset.x
                        val minTimestamp = points.minOf { it.timestamp }
                        val maxTimestamp = points.maxOf { it.timestamp }
                        val timestampRange = (maxTimestamp - minTimestamp).coerceAtLeast(1L).toFloat()

                        if (widthPx > 0f) {
                            val ratio = x / widthPx
                            val targetTimestamp = minTimestamp + (ratio * timestampRange).toLong()
                            val closestPoint = points.minByOrNull { abs(it.timestamp - targetTimestamp) }
                            closestPoint?.let { onGraphClick(it.timestamp) }
                        }
                    }
                }
        ) {

            val width = size.width
            val height = size.height

            val maxFollowers = points.maxOf { it.followersCount }.coerceAtLeast(1)
            val maxFollowing = points.maxOf { it.followingCount }.coerceAtLeast(1)
            val maxVal = maxOf(maxFollowers, maxFollowing).toFloat()

            val minTimestamp = points.minOf { it.timestamp }
            val maxTimestamp = points.maxOf { it.timestamp }
            val timestampRange = (maxTimestamp - minTimestamp).coerceAtLeast(1L).toFloat()

            val getX = { timestamp: Long ->
                (timestamp - minTimestamp).toFloat() / timestampRange * width
            }
            val getY = { count: Int ->
                height - (count.toFloat() / maxVal * height)
            }

            val followersPath = Path()
            val followingPath = Path()

            points.forEachIndexed { index, point ->
                val x = getX(point.timestamp)
                val yF = getY(point.followersCount)
                val yT = getY(point.followingCount)

                if (index == 0) {
                    followersPath.moveTo(x, yF)
                    followingPath.moveTo(x, yT)
                } else {
                    val prevX = getX(points[index - 1].timestamp)
                    val prevYF = getY(points[index - 1].followersCount)
                    val prevYT = getY(points[index - 1].followingCount)

                    val dx = x - prevX

                    // Followers
                    followersPath.cubicTo(
                        prevX + dx / 3, prevYF,
                        x - dx / 3, yF,
                        x, yF
                    )
                    // Following
                    followingPath.cubicTo(
                        prevX + dx / 3, prevYT,
                        x - dx / 3, yT,
                        x, yT
                    )
                }
            }

            drawPath(
                path = followersPath,
                color = colorFollowers,
                style = Stroke(width = 4.dp.toPx())
            )
            drawPath(
                path = followingPath,
                color = colorFollowing,
                style = Stroke(width = 4.dp.toPx())
            )

            selectedTimestamp?.let { timestamp ->
                if (timestamp in minTimestamp..maxTimestamp) {
                    val x = getX(timestamp)
                    drawLine(
                        color = colorFollowers.copy(alpha = 0.3f),
                        start = Offset(x, 0f),
                        end = Offset(x, height),
                        strokeWidth = 2.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(
                            floatArrayOf(10f, 10f), 0f
                        )
                    )
                }
            }
        }
    }
}
