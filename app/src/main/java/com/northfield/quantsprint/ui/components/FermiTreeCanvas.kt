package com.northfield.quantsprint.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.northfield.quantsprint.R
import com.northfield.quantsprint.domain.engine.FermiEvaluationResult
import com.northfield.quantsprint.domain.engine.FermiTreeEvaluator
import com.northfield.quantsprint.ui.theme.LocalTerminalPalette
import com.northfield.quantsprint.ui.theme.tabularMonoStyle

@Composable
fun FermiTreeCanvas(
    evaluation: FermiEvaluationResult,
    selectedNodeId: String?,
    onSelectNode: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalTerminalPalette.current
    val cdText = stringResource(R.string.cd_fermi_canvas)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(12.dp))
            .border(1.dp, palette.hairline, RoundedCornerShape(12.dp))
            .padding(12.dp)
            .semantics { contentDescription = cdText },
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        evaluation.steps.forEachIndexed { index, step ->
            val isSelected = step.node.id == selectedNodeId
            val borderColor = when {
                step.warning != null -> palette.crimson
                isSelected -> MaterialTheme.colorScheme.primary
                else -> palette.hairline
            }

            if (index > 0) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Canvas(
                        modifier = Modifier
                            .height(22.dp)
                            .fillMaxWidth(0.12f),
                    ) {
                        val cx = size.width * 0.5f
                        drawLine(
                            color = palette.sparklineStroke,
                            start = Offset(cx, 0f),
                            end = Offset(cx, size.height),
                            strokeWidth = 2.dp.toPx(),
                        )
                        drawCircle(
                            color = palette.sparklineStroke,
                            radius = 3.dp.toPx(),
                            center = Offset(cx, size.height * 0.5f),
                        )
                    }
                    Text(
                        text = step.node.operator.symbol,
                        style = tabularMonoStyle(14, FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = "Running: ${FermiTreeEvaluator.formatCompact(step.runningValue)} ${step.runningUnit}",
                        style = tabularMonoStyle(11, FontWeight.Medium),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(
                        if (isSelected) {
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                        },
                    )
                    .border(if (isSelected) 2.dp else 1.dp, borderColor, RoundedCornerShape(10.dp))
                    .testTag("fermi_node_$index")
                    .clickable { onSelectNode(step.node.id) }
                    .padding(horizontal = 12.dp, vertical = 10.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = step.node.label,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "${FermiTreeEvaluator.formatCompact(step.node.value)} ${step.node.unit}",
                            style = tabularMonoStyle(14, FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                    // Precision Canvas magnitude indicator bar
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(5.dp),
                    ) {
                        drawRoundRect(
                            color = palette.hairline,
                            cornerRadius = CornerRadius(4f, 4f),
                        )
                        val fillRatio = when {
                            index == 0 -> 1f
                            step.node.value <= 1.0 -> step.node.value.toFloat().coerceIn(0.08f, 1f)
                            else -> 0.72f
                        }
                        drawRoundRect(
                            color = if (step.warning != null) palette.crimson else palette.emerald,
                            size = Size(size.width * fillRatio, size.height),
                            cornerRadius = CornerRadius(4f, 4f),
                        )
                    }
                }
            }
        }
    }
}
