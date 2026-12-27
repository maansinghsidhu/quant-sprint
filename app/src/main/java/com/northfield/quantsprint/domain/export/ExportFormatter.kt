package com.northfield.quantsprint.domain.export

import com.northfield.quantsprint.domain.model.QuestionAttempt
import com.northfield.quantsprint.domain.model.SprintSummary

object ExportFormatter {
    fun formatSessionsCsv(sessions: List<SprintSummary>): String {
        val header = listOf(
            "session_id",
            "timestamp_ms",
            "mode",
            "duration_s",
            "tier",
            "score",
            "total_answered",
            "accuracy_pct",
            "mean_latency_ms",
            "p95_latency_ms",
            "weakest_bucket",
        ).joinToString(",")

        val rows = sessions.map { s ->
            listOf(
                s.sessionId,
                s.timestampEpochMs.toString(),
                s.mode.id,
                s.durationSeconds.toString(),
                s.selectedTier.code,
                s.score.toString(),
                s.totalAnswered.toString(),
                s.accuracyPct.toString(),
                s.meanLatencyMs.toString(),
                s.p95LatencyMs.toString(),
                s.weakestBucket?.id ?: "none",
            ).joinToString(",") { ExportSanitizer.escapeCsvCell(it) }
        }
        return (listOf(header) + rows).joinToString("\n")
    }

    fun formatAnkiDrillPackTsv(attempts: List<QuestionAttempt>): String {
        val header = "front\tback\ttags"
        val targets = attempts
            .filter { !it.isCorrect || it.latencyMs >= 2500L }
            .distinctBy { it.promptText }
            .ifEmpty { attempts.distinctBy { it.promptText } }

        val rows = targets.map { a ->
            val front = ExportSanitizer.escapeCsvCell(a.promptText).replace("\t", " ")
            val back = ExportSanitizer.escapeCsvCell("${a.expectedAnswer} (${a.latencyMs}ms)").replace("\t", " ")
            val tag = "quantsprint::${a.bucket.id}::L${a.tierLevel}"
            "$front\t$back\t$tag"
        }
        return (listOf(header) + rows).joinToString("\n")
    }

    fun formatPlainTextSummary(summary: SprintSummary): String = buildString {
        appendLine("QuantSprint — ${summary.mode.label} (${summary.durationSeconds}s)")
        appendLine("Score: ${summary.score}/${summary.totalAnswered} (${summary.accuracyPct}%)")
        appendLine("Latency: Mean ${summary.meanLatencyMs}ms · P95 ${summary.p95LatencyMs}ms")
        summary.weakestBucket?.let { appendLine("Bottleneck: ${it.shortLabel}") }
        if (summary.attempts.isNotEmpty()) {
            appendLine("Missed / Slowest:")
            summary.attempts
                .sortedByDescending { (if (!it.isCorrect) 10_000L else 0L) + it.latencyMs }
                .take(5)
                .forEach { a ->
                    val status = if (a.isCorrect) "OK" else "MISS(${a.userAnswer.ifBlank { "skip" }})"
                    appendLine(" • ${a.promptText} = ${a.expectedAnswer} [$status · ${a.latencyMs}ms]")
                }
        }
    }
}
