package com.northfield.quantsprint.domain

import com.northfield.quantsprint.domain.engine.DiagnosticsAnalyzer
import com.northfield.quantsprint.domain.model.DifficultyTier
import com.northfield.quantsprint.domain.model.DrillMode
import com.northfield.quantsprint.domain.model.OperationBucket
import com.northfield.quantsprint.domain.model.QuestionAttempt
import java.time.LocalDate
import java.time.ZoneOffset
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DiagnosticsAnalyzerTest {
    @Test
    fun summaryCalculatesAccuracyLatencyAndWeakestBucket() {
        val attempts = listOf(
            QuestionAttempt("1", "12+13", "25", "25", OperationBucket.ADD, 1, 900L, true),
            QuestionAttempt("2", "18×14", "252", "242", OperationBucket.MUL, 2, 3400L, false),
            QuestionAttempt("3", "15×12", "180", "180", OperationBucket.MUL, 2, 2600L, true),
            QuestionAttempt("4", "20+15", "35", "35", OperationBucket.ADD, 1, 1100L, true),
        )
        val summary = DiagnosticsAnalyzer.buildSummary(
            sessionId = "s1",
            timestampEpochMs = 1_000L,
            mode = DrillMode.ZETAMAC,
            durationSeconds = 60,
            selectedTier = DifficultyTier.AUTO,
            attempts = attempts,
        )
        assertEquals(3, summary.score)
        assertEquals(4, summary.totalAnswered)
        assertEquals(75, summary.accuracyPct)
        assertEquals(2000L, summary.meanLatencyMs)
        assertEquals(OperationBucket.MUL, summary.weakestBucket)

        val heatmap = DiagnosticsAnalyzer.buildHeatmap(listOf(summary))
        assertEquals(OperationBucket.entries.size * 4, heatmap.size)
        val mulL2 = heatmap.first { it.bucket == OperationBucket.MUL && it.tierLevel == 2 }
        assertEquals(2, mulL2.sampleCount)
        assertEquals(50, mulL2.accuracyPct)
    }

    @Test
    fun dailyStreakCountsConsecutiveDaysAndBreaksOnGap() {
        val zone = ZoneOffset.UTC
        val today = LocalDate.of(2026, 12, 27)
        val timestamps = listOf(
            today.atStartOfDay(zone).toInstant().toEpochMilli(),
            today.minusDays(1).atStartOfDay(zone).toInstant().toEpochMilli(),
            today.minusDays(2).atStartOfDay(zone).toInstant().toEpochMilli(),
            today.minusDays(5).atStartOfDay(zone).toInstant().toEpochMilli(),
        )
        assertEquals(3, DiagnosticsAnalyzer.computeDailyStreak(timestamps, zone, today))

        val brokenTimestamps = listOf(
            today.minusDays(2).atStartOfDay(zone).toInstant().toEpochMilli(),
        )
        assertEquals(0, DiagnosticsAnalyzer.computeDailyStreak(brokenTimestamps, zone, today))
        assertTrue(DiagnosticsAnalyzer.diagnoseOffline(emptyList()).headline.isNotBlank())
    }
}
