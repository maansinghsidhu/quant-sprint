package com.northfield.quantsprint.domain.engine

import com.northfield.quantsprint.domain.model.DifficultyTier
import com.northfield.quantsprint.domain.model.DrillMode
import com.northfield.quantsprint.domain.model.OperationBucket
import com.northfield.quantsprint.domain.model.QuestionAttempt
import com.northfield.quantsprint.domain.model.SprintSummary
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import kotlin.math.roundToInt

data class HeatmapCell(
    val bucket: OperationBucket,
    val tierLevel: Int,
    val meanLatencyMs: Long,
    val accuracyPct: Int,
    val sampleCount: Int,
)

data class BottleneckDiagnostic(
    val weakestBucket: OperationBucket?,
    val headline: String,
    val prescription: String,
    val recommendedMode: DrillMode,
    val recommendedTier: DifficultyTier,
)

object DiagnosticsAnalyzer {
    fun buildSummary(
        sessionId: String,
        timestampEpochMs: Long,
        mode: DrillMode,
        durationSeconds: Int,
        selectedTier: DifficultyTier,
        attempts: List<QuestionAttempt>,
    ): SprintSummary {
        val correctAttempts = attempts.filter { it.isCorrect }
        val nonSkipped = attempts.filter { !it.isSkipped }
        val latencies = nonSkipped.map { it.latencyMs }.sorted()
        val meanLatency = if (latencies.isEmpty()) 0L else latencies.sum() / latencies.size
        val p95Latency = if (latencies.isEmpty()) {
            0L
        } else {
            val idx = ((latencies.size - 1) * 0.95).roundToInt().coerceIn(0, latencies.lastIndex)
            latencies[idx]
        }
        val accuracyPct = if (attempts.isEmpty()) {
            0
        } else {
            ((correctAttempts.size.toDouble() / attempts.size) * 100.0).roundToInt()
        }

        val weakestBucket = detectWeakestBucket(attempts)
        return SprintSummary(
            sessionId = sessionId,
            timestampEpochMs = timestampEpochMs,
            mode = mode,
            durationSeconds = durationSeconds,
            selectedTier = selectedTier,
            score = correctAttempts.size,
            totalAnswered = attempts.size,
            accuracyPct = accuracyPct,
            meanLatencyMs = meanLatency,
            p95LatencyMs = p95Latency,
            weakestBucket = weakestBucket,
            attempts = attempts,
        )
    }

    fun detectWeakestBucket(attempts: List<QuestionAttempt>): OperationBucket? {
        if (attempts.isEmpty()) return null
        return attempts
            .groupBy { it.bucket }
            .maxByOrNull { (_, group) ->
                val missPenalty = group.count { !it.isCorrect } * 2200.0
                val meanMs = group.map { it.latencyMs }.average()
                meanMs + missPenalty
            }?.key
    }

    fun buildHeatmap(sessions: List<SprintSummary>): List<HeatmapCell> {
        val allAttempts = sessions.flatMap { it.attempts }.filter { !it.isSkipped }
        val grouped = allAttempts.groupBy { it.bucket to it.tierLevel }
        return OperationBucket.entries.flatMap { bucket ->
            (1..4).map { tier ->
                val items = grouped[bucket to tier].orEmpty()
                if (items.isEmpty()) {
                    HeatmapCell(bucket, tier, 0L, 0, 0)
                } else {
                    val meanMs = items.map { it.latencyMs }.sum() / items.size
                    val acc = ((items.count { it.isCorrect }.toDouble() / items.size) * 100.0).roundToInt()
                    HeatmapCell(bucket, tier, meanMs, acc, items.size)
                }
            }
        }
    }

    fun diagnoseOffline(sessions: List<SprintSummary>): BottleneckDiagnostic {
        val allAttempts = sessions.flatMap { it.attempts }
        if (allAttempts.isEmpty()) {
            return BottleneckDiagnostic(
                weakestBucket = null,
                headline = "Baseline Calibration Ready",
                prescription = "Complete your first 60s Zetamac Mix sprint to map per-operation response latency.",
                recommendedMode = DrillMode.ZETAMAC,
                recommendedTier = DifficultyTier.AUTO,
            )
        }
        val weakest = detectWeakestBucket(allAttempts) ?: OperationBucket.MUL
        val bucketAttempts = allAttempts.filter { it.bucket == weakest }
        val meanMs = if (bucketAttempts.isEmpty()) {
            0L
        } else {
            bucketAttempts.map { it.latencyMs }.sum() / bucketAttempts.size
        }
        val acc = if (bucketAttempts.isEmpty()) {
            0
        } else {
            ((bucketAttempts.count { it.isCorrect }.toDouble() / bucketAttempts.size) * 100.0).roundToInt()
        }
        val mode = when (weakest) {
            OperationBucket.PCT_DELTA -> DrillMode.PERCENTAGE_DELTA
            OperationBucket.COMPOUND -> DrillMode.COMPOUND_GROWTH
            OperationBucket.FRACTION -> DrillMode.FRACTION_TO_PCT
            else -> DrillMode.ZETAMAC
        }
        val avgTier = bucketAttempts.map { it.tierLevel }.average().roundToInt().coerceIn(1, 4)
        return BottleneckDiagnostic(
            weakestBucket = weakest,
            headline = "${weakest.shortLabel} Bottleneck (${meanMs}ms · $acc% acc)",
            prescription = "Run 2 focused ${mode.label} sprints at L$avgTier " +
                "targeting sub-1,800ms recall before advancing.",
            recommendedMode = mode,
            recommendedTier = DifficultyTier.fromLevel(avgTier),
        )
    }

    fun computeDailyStreak(
        sessionTimestampsMs: List<Long>,
        zoneId: ZoneId = ZoneId.systemDefault(),
        today: LocalDate = LocalDate.now(zoneId),
    ): Int {
        if (sessionTimestampsMs.isEmpty()) return 0
        val activeDays = sessionTimestampsMs
            .map { Instant.ofEpochMilli(it).atZone(zoneId).toLocalDate() }
            .toSet()

        var cursor = when {
            today in activeDays -> today
            today.minusDays(1) in activeDays -> today.minusDays(1)
            else -> return 0
        }
        var streak = 0
        while (cursor in activeDays) {
            streak++
            cursor = cursor.minusDays(1)
        }
        return streak
    }
}
