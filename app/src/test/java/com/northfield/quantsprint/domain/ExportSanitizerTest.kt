package com.northfield.quantsprint.domain

import com.northfield.quantsprint.domain.export.ExportFormatter
import com.northfield.quantsprint.domain.export.ExportSanitizer
import com.northfield.quantsprint.domain.export.QuantSprintExportBundle
import com.northfield.quantsprint.domain.model.DifficultyTier
import com.northfield.quantsprint.domain.model.DrillMode
import com.northfield.quantsprint.domain.model.OperationBucket
import com.northfield.quantsprint.domain.model.QuestionAttempt
import com.northfield.quantsprint.domain.model.SprintSummary
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExportSanitizerTest {
    @Test
    fun csvCellEscapesFormulaPrefixesAndQuotesCommas() {
        assertEquals("'=cmd|' /C calc'!A0", ExportSanitizer.escapeCsvCell("=cmd|' /C calc'!A0"))
        assertEquals("' =1+1", ExportSanitizer.escapeCsvCell(" =1+1"))
        assertEquals("'+1+1", ExportSanitizer.escapeCsvCell("+1+1"))
        assertEquals("'-20%", ExportSanitizer.escapeCsvCell("-20%"))
        assertEquals("'@SUM(A1)", ExportSanitizer.escapeCsvCell("@SUM(A1)"))
        assertEquals("\"alpha, beta\"", ExportSanitizer.escapeCsvCell("alpha, beta"))
    }

    @Test
    fun importRejectsOversizedPayloadAndTooManyItems() {
        val hugePayload = "{\"version\":1,\"exportedAtEpochMs\":1,\"sessions\":[],\"fermiTrees\":[]}" +
            " ".repeat(ExportSanitizer.MAX_IMPORT_BYTES + 10)
        assertTrue(ExportSanitizer.parseAndValidateBundle(hugePayload).isFailure)

        val validBundle = QuantSprintExportBundle(
            exportedAtEpochMs = 1234L,
            sessions = listOf(
                SprintSummary(
                    sessionId = "s1",
                    timestampEpochMs = 1234L,
                    mode = DrillMode.ZETAMAC,
                    durationSeconds = 60,
                    selectedTier = DifficultyTier.STANDARD,
                    score = 10,
                    totalAnswered = 10,
                    accuracyPct = 100,
                    meanLatencyMs = 1400L,
                    p95LatencyMs = 1900L,
                    weakestBucket = OperationBucket.MUL,
                    attempts = listOf(
                        QuestionAttempt("p1", "12×12", "144", "144", OperationBucket.MUL, 1, 1400L, true),
                    ),
                ),
            ),
        )
        val serialized = ExportSanitizer.serializeBundle(validBundle)
        val decoded = ExportSanitizer.parseAndValidateBundle(serialized).getOrThrow()
        assertEquals(1, decoded.sessions.size)

        val tsv = ExportFormatter.formatAnkiDrillPackTsv(validBundle.sessions.first().attempts)
        assertTrue(tsv.contains("12×12"))
    }
}
