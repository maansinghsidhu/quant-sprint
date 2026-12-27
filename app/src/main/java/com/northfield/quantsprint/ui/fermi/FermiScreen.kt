package com.northfield.quantsprint.ui.fermi

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.northfield.quantsprint.R
import com.northfield.quantsprint.domain.engine.FermiOperator
import com.northfield.quantsprint.domain.engine.FermiTemplateKind
import com.northfield.quantsprint.domain.engine.FermiTree
import com.northfield.quantsprint.ui.FermiEditorState
import com.northfield.quantsprint.ui.components.FermiTreeCanvas
import com.northfield.quantsprint.ui.theme.LocalTerminalPalette
import com.northfield.quantsprint.ui.theme.tabularMonoStyle
import java.util.Locale

@Composable
fun FermiScreen(
    fermi: FermiEditorState,
    savedTrees: List<FermiTree>,
    isPro: Boolean,
    onSelectTree: (FermiTree) -> Unit,
    onLoadTemplate: (FermiTemplateKind) -> Unit,
    onUpdateHeader: (String, String, String) -> Unit,
    onSelectNode: (String) -> Unit,
    onUpdateNode: (label: String?, value: Double?, unit: String?, operator: FermiOperator?) -> Unit,
    onAddNode: () -> Unit,
    onDeleteNode: () -> Unit,
    onSaveTree: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalTerminalPalette.current
    val selectedNode = fermi.activeTree.nodes.firstOrNull { it.id == fermi.selectedNodeId }
        ?: fermi.activeTree.nodes.firstOrNull()

    var valueDraft by remember(fermi.activeTree.id, selectedNode?.id) {
        mutableStateOf(selectedNode?.value?.toString().orEmpty())
    }
    LaunchedEffect(fermi.activeTree.id, selectedNode?.id) {
        if (selectedNode != null) {
            valueDraft = if (selectedNode.value % 1.0 == 0.0 && selectedNode.value < 1e9) {
                selectedNode.value.toLong().toString()
            } else {
                selectedNode.value.toString()
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = stringResource(R.string.fermi_title),
            style = MaterialTheme.typography.headlineMedium,
        )
        Text(
            text = stringResource(R.string.fermi_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        // Template & Saved Workbooks Strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedButton(
                onClick = { onLoadTemplate(FermiTemplateKind.TOP_DOWN) },
                modifier = Modifier.testTag("btn_template_top_down"),
            ) {
                Text(stringResource(R.string.fermi_template_top_down))
            }
            OutlinedButton(
                onClick = { onLoadTemplate(FermiTemplateKind.BOTTOM_UP) },
                modifier = Modifier.testTag("btn_template_bottom_up"),
            ) {
                Text(stringResource(R.string.fermi_template_bottom_up))
            }
            savedTrees.forEachIndexed { idx, tree ->
                FilterChip(
                    selected = tree.id == fermi.activeTree.id,
                    onClick = { onSelectTree(tree) },
                    label = { Text(tree.title.take(20)) },
                    modifier = Modifier.testTag("fermi_saved_$idx"),
                )
            }
        }

        if (!isPro) {
            Text(
                text = stringResource(R.string.fermi_pro_workbooks_notice),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        // Implied Output Card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(12.dp))
                .border(1.5.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(12.dp))
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = stringResource(R.string.fermi_final_estimate),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = "${fermi.evaluation.formattedFinalValue} ${fermi.evaluation.finalUnit}",
                style = tabularMonoStyle(26, FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.testTag("fermi_final_estimate"),
            )
            if (fermi.evaluation.isUnitBalanced) {
                Text(
                    text = stringResource(R.string.fermi_unit_valid),
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.emerald,
                )
            } else {
                fermi.evaluation.unitWarnings.take(2).forEach { warning ->
                    Text(
                        text = warning,
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.amber,
                    )
                }
            }
        }

        OutlinedTextField(
            value = fermi.activeTree.title,
            onValueChange = {
                onUpdateHeader(it, fermi.activeTree.industry, fermi.activeTree.targetUnit)
            },
            label = { Text("Workbook Title") },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("fermi_title_input"),
        )

        FermiTreeCanvas(
            evaluation = fermi.evaluation,
            selectedNodeId = selectedNode?.id,
            onSelectNode = onSelectNode,
        )

        if (selectedNode != null) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(12.dp))
                    .border(1.dp, palette.hairline, RoundedCornerShape(12.dp))
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "EDIT SELECTED FACTOR",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    TextButton(
                        onClick = onDeleteNode,
                        modifier = Modifier.testTag("btn_delete_node"),
                    ) {
                        Text(stringResource(R.string.fermi_delete_node), color = palette.crimson)
                    }
                }

                OutlinedTextField(
                    value = selectedNode.label,
                    onValueChange = { onUpdateNode(it, null, null, null) },
                    label = { Text(stringResource(R.string.fermi_node_label)) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("fermi_node_label_input"),
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedTextField(
                        value = valueDraft,
                        onValueChange = { raw ->
                            valueDraft = raw
                            raw.toDoubleOrNull()?.let { parsed ->
                                onUpdateNode(null, parsed, null, null)
                            }
                        },
                        label = { Text(stringResource(R.string.fermi_node_value)) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("fermi_node_value_input"),
                    )
                    OutlinedTextField(
                        value = selectedNode.unit,
                        onValueChange = { onUpdateNode(null, null, it, null) },
                        label = { Text(stringResource(R.string.fermi_node_unit)) },
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("fermi_node_unit_input"),
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    FermiOperator.entries.forEach { op ->
                        FilterChip(
                            selected = selectedNode.operator == op,
                            onClick = { onUpdateNode(null, null, null, op) },
                            label = { Text(op.symbol, style = tabularMonoStyle(14)) },
                            modifier = Modifier.testTag("op_${op.name.lowercase(Locale.US)}"),
                        )
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedButton(
                onClick = onAddNode,
                modifier = Modifier
                    .weight(1f)
                    .testTag("btn_add_node"),
            ) {
                Text(stringResource(R.string.fermi_add_node))
            }
            Button(
                onClick = onSaveTree,
                modifier = Modifier
                    .weight(1f)
                    .testTag("btn_save_tree"),
            ) {
                Text(stringResource(R.string.fermi_save_workbook))
            }
        }
    }
}
