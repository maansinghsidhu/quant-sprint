package com.northfield.quantsprint.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.northfield.quantsprint.R
import com.northfield.quantsprint.domain.model.QuestionAttempt
import com.northfield.quantsprint.ui.theme.LocalTerminalPalette
import com.northfield.quantsprint.ui.theme.tabularMonoStyle

@Composable
fun LatencySparklineCanvas(
    attempts: List<QuestionAttempt>,
    modifier: Modifier = Modifier,
    chartHeight: Dp = 48.dp,
) {
    val palette = LocalTerminalPalette.current
    val recent = attempts.takeLast(20)
    val latestMs = recent.lastOrNull()?.latencyMs ?: 0L
    val meanMs = if (recent.isEmpty()) 0L else recent.map { it.latencyMs }.sum() / recent.size
    val cdText = stringResource(R.string.cd_sparkline)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(10.dp))
            .border(1.dp, palette.hairline, RoundedCornerShape(10.dp))
            .padding(horizontal = 12.dp, vertical = 8.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "LATENCY TELEMETRY",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = if (recent.isEmpty()) "TARGET ≤2000ms" else "LAST ${latestMs}ms · AVG ${meanMs}ms",
                style = tabularMonoStyle(11),
                color = if (latestMs in 1..2000L) palette.emerald else MaterialTheme.colorScheme.primary,
            )
        }

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(chartHeight)
                .padding(top = 4.dp)
                .semantics { contentDescription = cdText },
        ) {
            val w = size.width
            val h = size.height
            val maxScaleMs = maxOf(4000f, (recent.maxOfOrNull { it.latencyMs } ?: 2500L).toFloat())

            // Swiss benchmark 2000ms hairline
            val targetY = h * (1f - (2000f / maxScaleMs).coerceIn(0.05f, 0.95f))
            drawLine(
                color = palette.sparklineGrid,
                start = Offset(0f, h * 0.5f),
                end = Offset(w, h * 0.5f),
                strokeWidth = 1.dp.toPx(),
            )
            drawLine(
                color = palette.emerald.copy(alpha = 0.55f),
                start = Offset(0f, targetY),
                end = Offset(w, targetY),
                strokeWidth = 1.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f),
            )

            if (recent.isEmpty()) return@Canvas

            val stepX = if (recent.size == 1) 0f else w / (recent.size - 1).coerceAtLeast(1)
            val points = recent.mapIndexed { idx, attempt ->
                val x = if (recent.size == 1) w * 0.5f else idx * stepX
                val ratio = (attempt.latencyMs.toFloat() / maxScaleMs).coerceIn(0.04f, 0.96f)
                val y = h * (1f - ratio)
                Offset(x, y)
            }

            if (points.size >= 2) {
                val fillPath = Path().apply {
                    moveTo(points.first().x, h)
                    points.forEach { lineTo(it.x, it.y) }
                    lineTo(points.last().x, h)
                    close()
                }
                drawPath(
                    path = fillPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            palette.sparklineStroke.copy(alpha = 0.24f),
                            palette.sparklineStroke.copy(alpha = 0.02f),
                        ),
                    ),
                )

                val strokePath = Path().apply {
                    moveTo(points.first().x, points.first().y)
                    for (i in 1 until points.size) {
                        lineTo(points[i].x, points[i].y)
                    }
                }
                drawPath(
                    path = strokePath,
                    color = palette.sparklineStroke,
                    style = Stroke(
                        width = 2.dp.toPx(),
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round,
                    ),
                )
            }

            points.forEachIndexed { idx, pt ->
                val attempt = recent[idx]
                val dotColor = when {
                    !attempt.isCorrect -> palette.crimson
                    attempt.latencyMs <= 1800L -> palette.emerald
                    attempt.latencyMs <= 3200L -> palette.amber
                    else -> palette.crimson
                }
                drawCircle(
                    color = dotColor,
                    radius = 3.2.dp.toPx(),
                    center = pt,
                )
            }
        }
    }
}
