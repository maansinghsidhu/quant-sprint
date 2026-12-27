package com.northfield.quantsprint.ui.arena

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.northfield.quantsprint.R
import com.northfield.quantsprint.domain.model.DifficultyTier
import com.northfield.quantsprint.domain.model.DrillMode
import com.northfield.quantsprint.domain.model.SprintSummary
import com.northfield.quantsprint.ui.SprintArenaState
import com.northfield.quantsprint.ui.SprintPhase
import com.northfield.quantsprint.ui.components.LatencySparklineCanvas
import com.northfield.quantsprint.ui.components.TactileNumericKeypad
import com.northfield.quantsprint.ui.theme.LocalTerminalPalette
import com.northfield.quantsprint.ui.theme.tabularMonoStyle
import java.util.Locale

@Composable
fun ArenaScreen(
    arena: SprintArenaState,
    hapticsEnabled: Boolean,
    dailyStreakDays: Int,
    best60sScore: Int,
    recentSessions: List<SprintSummary>,
    onSelectMode: (DrillMode) -> Unit,
    onSelectDuration: (Int) -> Unit,
    onSelectTier: (DifficultyTier) -> Unit,
    onStartSprint: () -> Unit,
    onDigit: (String) -> Unit,
    onBackspace: () -> Unit,
    onClear: () -> Unit,
    onSkip: () -> Unit,
    onSubmit: () -> Unit,
    onEndSprint: () -> Unit,
    onRunAgain: () -> Unit,
    onExportCsv: () -> Unit,
    onShareSummary: () -> Unit,
    onOpenLab: () -> Unit,
    modifier: Modifier = Modifier,
) {
    when (arena.phase) {
        SprintPhase.IDLE -> ArenaReadyContent(
            arena = arena,
            dailyStreakDays = dailyStreakDays,
            best60sScore = best60sScore,
            lastSummary = arena.lastCompletedSummary ?: recentSessions.firstOrNull(),
            onSelectMode = onSelectMode,
            onSelectDuration = onSelectDuration,
            onSelectTier = onSelectTier,
            onStartSprint = onStartSprint,
            modifier = modifier,
        )
        SprintPhase.ACTIVE -> ArenaActiveContent(
            arena = arena,
            hapticsEnabled = hapticsEnabled,
            onDigit = onDigit,
            onBackspace = onBackspace,
            onClear = onClear,
            onSkip = onSkip,
            onSubmit = onSubmit,
            onEndSprint = onEndSprint,
            modifier = modifier,
        )
        SprintPhase.DEBRIEF -> ArenaDebriefContent(
            summary = arena.lastCompletedSummary,
            onRunAgain = onRunAgain,
            onExportCsv = onExportCsv,
            onShareSummary = onShareSummary,
            onOpenLab = onOpenLab,
            modifier = modifier,
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ArenaReadyContent(
    arena: SprintArenaState,
    dailyStreakDays: Int,
    best60sScore: Int,
    lastSummary: SprintSummary?,
    onSelectMode: (DrillMode) -> Unit,
    onSelectDuration: (Int) -> Unit,
    onSelectTier: (DifficultyTier) -> Unit,
    onStartSprint: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalTerminalPalette.current
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.arena_title),
                    style = MaterialTheme.typography.headlineMedium,
                )
                Text(
                    text = stringResource(R.string.arena_ready_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        // Swiss Telemetry Strip
        FlowRow(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(10.dp))
                .border(1.dp, palette.hairline, RoundedCornerShape(10.dp))
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            TelemetryStat(
                label = stringResource(R.string.arena_streak_label),
                value = "${dailyStreakDays}d",
                accent = palette.emerald,
            )
            TelemetryStat(
                label = stringResource(R.string.arena_best_label),
                value = best60sScore.toString(),
                accent = MaterialTheme.colorScheme.primary,
            )
            TelemetryStat(
                label = stringResource(R.string.arena_mean_ms_label),
                value = if (lastSummary != null) "${lastSummary.meanLatencyMs}ms" else "—",
                accent = MaterialTheme.colorScheme.onSurface,
            )
            TelemetryStat(
                label = stringResource(R.string.arena_accuracy_label),
                value = if (lastSummary != null) "${lastSummary.accuracyPct}%" else "—",
                accent = MaterialTheme.colorScheme.onSurface,
            )
        }

        // Mode Selector
        Text(
            text = "DRILL ENGINE",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            DrillMode.entries.forEach { mode ->
                FilterChip(
                    selected = arena.selectedMode == mode,
                    onClick = { onSelectMode(mode) },
                    label = { Text(mode.label) },
                    modifier = Modifier.testTag("mode_${mode.id}"),
                )
            }
        }

        // Duration & Adaptive Tier
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            listOf(60, 120).forEach { sec ->
                FilterChip(
                    selected = arena.durationSeconds == sec,
                    onClick = { onSelectDuration(sec) },
                    label = { Text("${sec}s", style = tabularMonoStyle(13)) },
                    modifier = Modifier.testTag("duration_$sec"),
                )
            }
            DifficultyTier.entries.forEach { tier ->
                FilterChip(
                    selected = arena.selectedTier == tier,
                    onClick = { onSelectTier(tier) },
                    label = { Text(tier.code, style = tabularMonoStyle(13)) },
                    modifier = Modifier.testTag("tier_${tier.code.lowercase(Locale.US)}"),
                )
            }
        }

        Button(
            onClick = onStartSprint,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .testTag("btn_start_sprint"),
            shape = RoundedCornerShape(12.dp),
        ) {
            Text(
                text = stringResource(R.string.arena_start_sprint, arena.durationSeconds),
                style = MaterialTheme.typography.titleMedium,
            )
        }

        LatencySparklineCanvas(
            attempts = lastSummary?.attempts.orEmpty(),
        )
    }
}

@Composable
private fun ArenaActiveContent(
    arena: SprintArenaState,
    hapticsEnabled: Boolean,
    onDigit: (String) -> Unit,
    onBackspace: () -> Unit,
    onClear: () -> Unit,
    onSkip: () -> Unit,
    onSubmit: () -> Unit,
    onEndSprint: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalTerminalPalette.current
    val secondsLeft = arena.remainingMs / 1000.0
    val formattedTimer = String.format(Locale.US, "%.1fs", secondsLeft)
    val prompt = arena.currentPrompt

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        // Minimal Zero-Chrome Header Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(10.dp))
                .border(1.dp, palette.hairline, RoundedCornerShape(10.dp))
                .padding(horizontal = 12.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = formattedTimer,
                style = tabularMonoStyle(20, FontWeight.Bold),
                color = if (arena.remainingMs <= 10_000L) palette.crimson else MaterialTheme.colorScheme.primary,
                modifier = Modifier.testTag("sprint_timer"),
            )
            Text(
                text = "SCORE ${arena.score} · STREAK ${arena.streakInSprint}",
                style = tabularMonoStyle(13, FontWeight.SemiBold),
                color = palette.emerald,
            )
            TextButton(
                onClick = onEndSprint,
                modifier = Modifier.testTag("btn_end_sprint"),
            ) {
                Text(stringResource(R.string.arena_end_sprint))
            }
        }

        LatencySparklineCanvas(
            attempts = arena.attempts,
            chartHeight = 32.dp,
        )

        // Central Prompt + Tabular Input Display
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(12.dp))
                .border(1.dp, palette.hairline, RoundedCornerShape(12.dp))
                .verticalScroll(rememberScrollState())
                .padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            if (prompt != null) {
                Text(
                    text = "${prompt.bucket.shortLabel} · L${prompt.tierLevel}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = prompt.promptText,
                    style = tabularMonoStyle(28, FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.testTag("sprint_prompt"),
                )
                Spacer(modifier = Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.78f)
                        .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(10.dp))
                        .border(1.5.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(10.dp))
                        .padding(vertical = 8.dp, horizontal = 14.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = arena.currentInput.ifEmpty { "—" },
                        style = tabularMonoStyle(24, FontWeight.Bold),
                        color = if (arena.currentInput.isEmpty()) {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        } else {
                            MaterialTheme.colorScheme.primary
                        },
                        modifier = Modifier.testTag("sprint_input"),
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = stringResource(R.string.arena_target_hint),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        TactileNumericKeypad(
            hapticsEnabled = hapticsEnabled,
            allowsDecimal = prompt?.allowsDecimal ?: false,
            allowsNegative = prompt?.allowsNegative ?: false,
            onDigit = onDigit,
            onBackspace = onBackspace,
            onClear = onClear,
            onSkip = onSkip,
            onSubmit = onSubmit,
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ArenaDebriefContent(
    summary: SprintSummary?,
    onRunAgain: () -> Unit,
    onExportCsv: () -> Unit,
    onShareSummary: () -> Unit,
    onOpenLab: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalTerminalPalette.current
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = stringResource(R.string.arena_debrief_title),
            style = MaterialTheme.typography.headlineMedium,
        )

        if (summary != null) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(12.dp))
                    .border(1.dp, palette.hairline, RoundedCornerShape(12.dp))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    TelemetryStat(
                        label = stringResource(R.string.arena_score_label),
                        value = "${summary.score}/${summary.totalAnswered}",
                        accent = MaterialTheme.colorScheme.primary,
                        valueModifier = Modifier.testTag("debrief_score"),
                    )
                    TelemetryStat(
                        label = stringResource(R.string.arena_accuracy_label),
                        value = "${summary.accuracyPct}%",
                        accent = palette.emerald,
                    )
                    TelemetryStat(
                        label = stringResource(R.string.arena_mean_ms_label),
                        value = "${summary.meanLatencyMs}ms",
                        accent = MaterialTheme.colorScheme.onSurface,
                    )
                    TelemetryStat(
                        label = stringResource(R.string.arena_p95_ms_label),
                        value = "${summary.p95LatencyMs}ms",
                        accent = palette.amber,
                    )
                }
                HorizontalDivider(color = palette.hairline)
                summary.weakestBucket?.let { weakest ->
                    Text(
                        text = stringResource(R.string.arena_weakest_bucket, weakest.shortLabel),
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.amber,
                    )
                }
            }

            LatencySparklineCanvas(attempts = summary.attempts)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = onExportCsv,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("btn_export_csv"),
                ) {
                    Text(stringResource(R.string.arena_export_csv))
                }
                OutlinedButton(
                    onClick = onShareSummary,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("btn_share_summary"),
                ) {
                    Text(stringResource(R.string.arena_share_summary))
                }
            }
            OutlinedButton(
                onClick = onOpenLab,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("btn_open_lab"),
            ) {
                Text(stringResource(R.string.arena_open_lab))
            }
        }

        Button(
            onClick = onRunAgain,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("btn_run_again"),
        ) {
            Text(stringResource(R.string.arena_run_again))
        }
    }
}

@Composable
private fun TelemetryStat(
    label: String,
    value: String,
    accent: androidx.compose.ui.graphics.Color,
    valueModifier: Modifier = Modifier,
) {
    Column(horizontalAlignment = Alignment.Start) {
        Text(
            text = label.uppercase(Locale.US),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = value,
            style = tabularMonoStyle(18, FontWeight.Bold),
            color = accent,
            modifier = valueModifier,
        )
    }
}
