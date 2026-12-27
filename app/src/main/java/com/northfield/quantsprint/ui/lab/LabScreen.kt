package com.northfield.quantsprint.ui.lab

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.northfield.quantsprint.R
import com.northfield.quantsprint.domain.engine.HeatmapCell
import com.northfield.quantsprint.domain.model.OperationBucket
import com.northfield.quantsprint.ui.LabState
import com.northfield.quantsprint.ui.theme.LocalTerminalPalette
import com.northfield.quantsprint.ui.theme.tabularMonoStyle

@Composable
fun LabScreen(
    lab: LabState,
    heatmapCells: List<HeatmapCell>,
    isPro: Boolean,
    onUpdateIndustry: (String) -> Unit,
    onGenerateCase: () -> Unit,
    onLoadIntoFermi: () -> Unit,
    onDiagnoseSpeed: () -> Unit,
    onExportCsv: () -> Unit,
    onExportPdf: () -> Unit,
    onExportAnki: () -> Unit,
    onExportJson: () -> Unit,
    onImportJson: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalTerminalPalette.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text(
            text = stringResource(R.string.lab_title),
            style = MaterialTheme.typography.headlineMedium,
        )

        // Operation × Difficulty Heatmap
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(12.dp))
                .border(1.dp, palette.hairline, RoundedCornerShape(12.dp))
                .padding(12.dp)
                .testTag("lab_heatmap"),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = stringResource(R.string.lab_heatmap_title),
                style = MaterialTheme.typography.titleMedium,
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OperationBucket.entries.forEach { bucket ->
                    val rowCells = heatmapCells.filter { it.bucket == bucket }.sortedBy { it.tierLevel }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = bucket.shortLabel,
                            style = tabularMonoStyle(11, FontWeight.SemiBold),
                            modifier = Modifier.widthIn(min = 76.dp),
                            maxLines = 1,
                        )
                        rowCells.forEach { cell ->
                            val bg = when {
                                cell.sampleCount == 0 -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                                cell.meanLatencyMs <= 1800L && cell.accuracyPct >= 85 ->
                                    palette.emerald.copy(alpha = 0.22f)
                                cell.meanLatencyMs <= 3000L -> palette.amber.copy(alpha = 0.22f)
                                else -> palette.crimson.copy(alpha = 0.22f)
                            }
                            Text(
                                text = if (cell.sampleCount == 0) "L${cell.tierLevel}:—" else "${cell.meanLatencyMs}ms",
                                style = tabularMonoStyle(10, FontWeight.Medium),
                                modifier = Modifier
                                    .widthIn(min = 56.dp)
                                    .background(bg, RoundedCornerShape(6.dp))
                                    .padding(vertical = 6.dp, horizontal = 6.dp),
                                maxLines = 1,
                            )
                        }
                    }
                }
            }
        }

        // Firebase AI Logic Case & Diagnostic Coach
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(12.dp))
                .border(1.dp, palette.hairline, RoundedCornerShape(12.dp))
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.lab_ai_title),
                    style = MaterialTheme.typography.titleMedium,
                )
                if (!isPro) {
                    Text(
                        text = stringResource(R.string.lab_pro_locked),
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.amber,
                    )
                }
            }

            OutlinedTextField(
                value = lab.industryQuery,
                onValueChange = onUpdateIndustry,
                label = { Text(stringResource(R.string.lab_industry_hint)) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("lab_industry_input"),
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Button(
                    onClick = onGenerateCase,
                    enabled = !lab.isGeneratingCase,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("btn_generate_case"),
                ) {
                    if (lab.isGeneratingCase) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                        )
                    } else {
                        Text(stringResource(R.string.lab_generate_case))
                    }
                }
                OutlinedButton(
                    onClick = onDiagnoseSpeed,
                    enabled = !lab.isDiagnosing,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("btn_diagnose_speed"),
                ) {
                    Text(stringResource(R.string.lab_diagnose_speed))
                }
            }

            lab.generatedCase?.let { generated ->
                HorizontalDivider(color = palette.hairline)
                Text(
                    text = "${generated.title} (${generated.sourceLabel})",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = generated.promptBrief,
                    style = MaterialTheme.typography.bodyMedium,
                )
                Text(
                    text = "Sanity Check: ${generated.sanityBenchmark}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                OutlinedButton(
                    onClick = onLoadIntoFermi,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("btn_load_into_fermi"),
                ) {
                    Text(stringResource(R.string.lab_load_into_fermi))
                }
            }

            lab.diagnosticAdvice?.let { advice ->
                HorizontalDivider(color = palette.hairline)
                Text(
                    text = "${advice.headline} (${advice.sourceLabel})",
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.emerald,
                )
                Text(
                    text = advice.prescription,
                    style = MaterialTheme.typography.bodyMedium,
                )
                Text(
                    text = "Focus: ${advice.recommendedFocus}",
                    style = tabularMonoStyle(12, FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }

        // Exports & Portability
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(12.dp))
                .border(1.dp, palette.hairline, RoundedCornerShape(12.dp))
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = stringResource(R.string.lab_exports_title),
                style = MaterialTheme.typography.titleMedium,
            )
            OutlinedButton(
                onClick = onExportCsv,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("btn_export_csv_lab"),
            ) {
                Text(stringResource(R.string.arena_export_csv))
            }
            Button(
                onClick = onExportPdf,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("btn_export_pdf_lab"),
            ) {
                Text(stringResource(R.string.lab_export_pdf))
            }
            OutlinedButton(
                onClick = onExportAnki,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("btn_export_anki_lab"),
            ) {
                Text(stringResource(R.string.lab_export_anki))
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = onExportJson,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("btn_export_json_lab"),
                ) {
                    Text(stringResource(R.string.lab_export_json))
                }
                OutlinedButton(
                    onClick = onImportJson,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("btn_import_json_lab"),
                ) {
                    Text(stringResource(R.string.lab_import_json))
                }
            }
        }
    }
}
