package com.northfield.quantsprint.domain

import com.northfield.quantsprint.domain.engine.DrillGenerator
import com.northfield.quantsprint.domain.model.DifficultyTier
import com.northfield.quantsprint.domain.model.DrillMode
import com.northfield.quantsprint.domain.model.OperationBucket
import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DrillGeneratorTest {
    @Test
    fun zetamacGeneratesExactIntegerDivisionAndValidPrompts() {
        val rng = Random(42)
        repeat(60) { idx ->
            val prompt = DrillGenerator.nextPrompt(
                mode = DrillMode.ZETAMAC,
                requestedTier = DifficultyTier.ANALYST,
                sequenceIndex = idx,
                random = rng,
            )
            assertTrue(prompt.promptText.isNotBlank())
            assertTrue(DrillGenerator.evaluateAnswer(prompt, prompt.expectedAnswer))
            assertTrue(DrillGenerator.isExactAutoSubmitMatch(prompt, prompt.expectedAnswer))
            if (prompt.bucket == OperationBucket.DIV) {
                assertFalse(prompt.allowsDecimal)
                assertEquals(prompt.numericAnswer.toInt().toString(), prompt.expectedAnswer)
            }
        }
    }

    @Test
    fun allDrillModesProduceValidEvaluablePrompts() {
        val rng = Random(7)
        DrillMode.entries.forEach { mode ->
            repeat(15) { idx ->
                val prompt = DrillGenerator.nextPrompt(
                    mode = mode,
                    requestedTier = DifficultyTier.PARTNER,
                    sequenceIndex = idx,
                    random = rng,
                )
                assertTrue(
                    "Mode $mode failed eval on ${prompt.promptText}",
                    DrillGenerator.evaluateAnswer(prompt, prompt.expectedAnswer),
                )
            }
        }
    }

    @Test
    fun adaptiveTierScalesWithStreakPoints() {
        val rng = Random(99)
        val lowPrompt = DrillGenerator.nextPrompt(
            mode = DrillMode.PERCENTAGE_DELTA,
            requestedTier = DifficultyTier.AUTO,
            adaptiveScores = mapOf(OperationBucket.PCT_DELTA to 0),
            random = rng,
        )
        val highPrompt = DrillGenerator.nextPrompt(
            mode = DrillMode.PERCENTAGE_DELTA,
            requestedTier = DifficultyTier.AUTO,
            adaptiveScores = mapOf(OperationBucket.PCT_DELTA to 18),
            random = rng,
        )
        assertEquals(1, lowPrompt.tierLevel)
        assertEquals(4, highPrompt.tierLevel)
    }

    @Test
    fun partialAndMalformedInputsDoNotAutoSubmit() {
        val prompt = DrillGenerator.nextPrompt(
            mode = DrillMode.FRACTION_TO_PCT,
            requestedTier = DifficultyTier.ANALYST,
            random = Random(3),
        )
        assertFalse(DrillGenerator.evaluateAnswer(prompt, ""))
        assertFalse(DrillGenerator.evaluateAnswer(prompt, "-"))
        assertFalse(DrillGenerator.evaluateAnswer(prompt, "."))
        assertFalse(DrillGenerator.isExactAutoSubmitMatch(prompt, "12."))
    }
}
