package com.northfield.quantsprint.domain.engine

import com.northfield.quantsprint.domain.model.DifficultyTier
import com.northfield.quantsprint.domain.model.DrillMode
import com.northfield.quantsprint.domain.model.DrillPrompt
import com.northfield.quantsprint.domain.model.OperationBucket
import java.util.Locale
import kotlin.math.abs
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.random.Random

object DrillGenerator {
    private val fractionPool: List<Triple<String, Double, Int>> = listOf(
        Triple("1/2", 50.0, 1),
        Triple("1/4", 25.0, 1),
        Triple("3/4", 75.0, 1),
        Triple("1/5", 20.0, 1),
        Triple("2/5", 40.0, 1),
        Triple("3/5", 60.0, 1),
        Triple("4/5", 80.0, 1),
        Triple("1/8", 12.5, 2),
        Triple("3/8", 37.5, 2),
        Triple("5/8", 62.5, 2),
        Triple("7/8", 87.5, 2),
        Triple("1/3", 33.3, 2),
        Triple("2/3", 66.7, 2),
        Triple("1/6", 16.7, 3),
        Triple("5/6", 83.3, 3),
        Triple("1/16", 6.25, 3),
        Triple("3/16", 18.75, 4),
        Triple("5/16", 31.25, 4),
        Triple("7/16", 43.75, 4),
        Triple("9/16", 56.25, 4),
        Triple("1/12", 8.3, 4),
        Triple("1/7", 14.3, 4),
    )

    fun nextPrompt(
        mode: DrillMode,
        requestedTier: DifficultyTier,
        adaptiveScores: Map<OperationBucket, Int> = emptyMap(),
        sequenceIndex: Int = 0,
        random: Random = Random.Default,
    ): DrillPrompt {
        val bucket = pickBucket(mode, random)
        val effectiveTier = resolveEffectiveTier(requestedTier, adaptiveScores[bucket] ?: 0)
        return when (bucket) {
            OperationBucket.ADD -> buildAddition(effectiveTier, sequenceIndex, random)
            OperationBucket.SUB -> buildSubtraction(effectiveTier, sequenceIndex, random)
            OperationBucket.MUL -> buildMultiplication(effectiveTier, sequenceIndex, random)
            OperationBucket.DIV -> buildDivision(effectiveTier, sequenceIndex, random)
            OperationBucket.PCT_DELTA -> buildPercentageDelta(effectiveTier, sequenceIndex, random)
            OperationBucket.COMPOUND -> buildCompoundGrowth(effectiveTier, sequenceIndex, random)
            OperationBucket.FRACTION -> buildFractionToPercent(effectiveTier, sequenceIndex, random)
        }
    }

    fun evaluateAnswer(prompt: DrillPrompt, rawInput: String): Boolean {
        val trimmed = rawInput.trim()
        if (isIncompleteInput(trimmed)) return false
        val parsed = trimmed.toDoubleOrNull() ?: return false
        return abs(parsed - prompt.numericAnswer) <= prompt.tolerance
    }

    private fun isIncompleteInput(trimmed: String): Boolean =
        trimmed.isEmpty() || trimmed == "-" || trimmed == "." || trimmed == "-."

    fun isExactAutoSubmitMatch(prompt: DrillPrompt, rawInput: String): Boolean {
        val trimmed = rawInput.trim()
        if (trimmed.isEmpty() || trimmed == "-" || trimmed.endsWith(".")) return false
        if (!prompt.allowsDecimal && trimmed.contains('.')) return false
        if (!evaluateAnswer(prompt, trimmed)) return false
        return if (!prompt.allowsDecimal) {
            trimmed == prompt.expectedAnswer
        } else {
            val expectedNormalized = prompt.expectedAnswer.trimEnd('0').trimEnd('.')
            trimmed == prompt.expectedAnswer || trimmed == expectedNormalized
        }
    }

    private fun pickBucket(mode: DrillMode, random: Random): OperationBucket = when (mode) {
        DrillMode.ZETAMAC -> {
            val pool = listOf(OperationBucket.ADD, OperationBucket.SUB, OperationBucket.MUL, OperationBucket.DIV)
            pool[random.nextInt(pool.size)]
        }
        DrillMode.PERCENTAGE_DELTA -> OperationBucket.PCT_DELTA
        DrillMode.COMPOUND_GROWTH -> OperationBucket.COMPOUND
        DrillMode.FRACTION_TO_PCT -> OperationBucket.FRACTION
        DrillMode.CASE_MIX -> {
            val pool = OperationBucket.entries
            pool[random.nextInt(pool.size)]
        }
    }

    private fun resolveEffectiveTier(requestedTier: DifficultyTier, streakPoints: Int): Int {
        if (requestedTier != DifficultyTier.AUTO) return requestedTier.level
        return when {
            streakPoints >= 15 -> 4
            streakPoints >= 9 -> 3
            streakPoints >= 4 -> 2
            else -> 1
        }
    }

    private fun buildAddition(tier: Int, seq: Int, random: Random): DrillPrompt {
        val (minVal, maxVal) = when (tier) {
            1 -> 4 to 95
            2 -> 25 to 290
            3 -> 120 to 950
            else -> 450 to 2450
        }
        val a = random.nextInt(minVal, maxVal + 1)
        val b = random.nextInt(minVal, maxVal + 1)
        val ans = a + b
        return DrillPrompt(
            id = "add_${seq}_${a}_$b",
            promptText = "$a + $b",
            expectedAnswer = ans.toString(),
            numericAnswer = ans.toDouble(),
            tolerance = 0.001,
            bucket = OperationBucket.ADD,
            tierLevel = tier,
            allowsDecimal = false,
            allowsNegative = false,
            hintFormula = "$a + $b = $ans",
        )
    }

    private fun buildSubtraction(tier: Int, seq: Int, random: Random): DrillPrompt {
        val (minVal, maxVal) = when (tier) {
            1 -> 5 to 99
            2 -> 30 to 320
            3 -> 140 to 990
            else -> 500 to 2900
        }
        val x = random.nextInt(minVal, maxVal + 1)
        val y = random.nextInt(minVal, maxVal + 1)
        val big = maxOf(x, y)
        val small = minOf(x, y)
        val ans = big - small
        return DrillPrompt(
            id = "sub_${seq}_${big}_$small",
            promptText = "$big − $small",
            expectedAnswer = ans.toString(),
            numericAnswer = ans.toDouble(),
            tolerance = 0.001,
            bucket = OperationBucket.SUB,
            tierLevel = tier,
            allowsDecimal = false,
            allowsNegative = false,
            hintFormula = "$big − $small = $ans",
        )
    }

    private fun buildMultiplication(tier: Int, seq: Int, random: Random): DrillPrompt {
        val (aRange, bRange) = when (tier) {
            1 -> (2..12) to (3..49)
            2 -> (11..24) to (12..89)
            3 -> (14..45) to (22..135)
            else -> (24..89) to (25..185)
        }
        val a = random.nextInt(aRange.first, aRange.last + 1)
        val b = random.nextInt(bRange.first, bRange.last + 1)
        val ans = a * b
        return DrillPrompt(
            id = "mul_${seq}_${a}_$b",
            promptText = "$a × $b",
            expectedAnswer = ans.toString(),
            numericAnswer = ans.toDouble(),
            tolerance = 0.001,
            bucket = OperationBucket.MUL,
            tierLevel = tier,
            allowsDecimal = false,
            allowsNegative = false,
            hintFormula = "$a × $b = $ans",
        )
    }

    private fun buildDivision(tier: Int, seq: Int, random: Random): DrillPrompt {
        val (divRange, qRange) = when (tier) {
            1 -> (2..12) to (3..29)
            2 -> (4..19) to (8..65)
            3 -> (7..29) to (12..95)
            else -> (12..45) to (18..145)
        }
        val divisor = random.nextInt(divRange.first, divRange.last + 1)
        val quotient = random.nextInt(qRange.first, qRange.last + 1)
        val dividend = divisor * quotient
        return DrillPrompt(
            id = "div_${seq}_${dividend}_$divisor",
            promptText = "$dividend ÷ $divisor",
            expectedAnswer = quotient.toString(),
            numericAnswer = quotient.toDouble(),
            tolerance = 0.001,
            bucket = OperationBucket.DIV,
            tierLevel = tier,
            allowsDecimal = false,
            allowsNegative = false,
            hintFormula = "$dividend ÷ $divisor = $quotient",
        )
    }

    private fun buildPercentageDelta(tier: Int, seq: Int, random: Random): DrillPrompt {
        val pctOptions = when (tier) {
            1 -> listOf(10, 20, 25, 50)
            2 -> listOf(5, 10, 15, 20, 25, 30, 40)
            3 -> listOf(8, 12, 15, 18, 25, 35, 45)
            else -> listOf(6, 7, 12, 14, 18, 22, 35, 65)
        }
        val baseMultiplier = when (tier) {
            1 -> listOf(20, 40, 60, 80, 100, 120, 200)
            2 -> listOf(120, 160, 200, 240, 300, 400, 500)
            3 -> listOf(150, 250, 350, 480, 600, 750, 900)
            else -> listOf(250, 450, 650, 850, 1200, 1500, 2400)
        }
        val pct = pctOptions[random.nextInt(pctOptions.size)]
        val base = baseMultiplier[random.nextInt(baseMultiplier.size)]
        val isIncrease = random.nextBoolean()
        val delta = (base * pct) / 100.0
        val result = if (isIncrease) base + delta else base - delta
        val isWhole = abs(result - result.roundToInt()) < 1e-6
        val formatted = if (isWhole) {
            result.roundToInt().toString()
        } else {
            String.format(Locale.US, "%.1f", result)
        }
        val signLabel = if (isIncrease) "+$pct%" else "-$pct%"
        return DrillPrompt(
            id = "pct_${seq}_${base}_$pct",
            promptText = "$base $signLabel",
            expectedAnswer = formatted,
            numericAnswer = result,
            tolerance = 0.05,
            bucket = OperationBucket.PCT_DELTA,
            tierLevel = tier,
            allowsDecimal = !isWhole,
            allowsNegative = false,
            hintFormula = "$base × (1 ${if (isIncrease) "+" else "−"} ${pct / 100.0}) = $formatted",
        )
    }

    private fun buildCompoundGrowth(tier: Int, seq: Int, random: Random): DrillPrompt {
        val useRuleOf72 = tier >= 2 && random.nextInt(3) == 0
        if (useRuleOf72) {
            val rates = listOf(4, 6, 8, 9, 12, 18, 24)
            val rate = rates[random.nextInt(rates.size)]
            val years = 72 / rate
            return DrillPrompt(
                id = "cagr72_${seq}_$rate",
                promptText = "Rule 72 @ $rate% → yrs",
                expectedAnswer = years.toString(),
                numericAnswer = years.toDouble(),
                tolerance = 0.05,
                bucket = OperationBucket.COMPOUND,
                tierLevel = tier,
                allowsDecimal = false,
                allowsNegative = false,
                hintFormula = "72 ÷ $rate = $years yrs",
            )
        }
        val principal = when (tier) {
            1 -> listOf(100, 200, 500, 1000)[random.nextInt(4)]
            2 -> listOf(100, 250, 500, 1000, 2000)[random.nextInt(5)]
            else -> listOf(200, 400, 800, 1000, 2000, 5000)[random.nextInt(6)]
        }
        val rate = when (tier) {
            1 -> listOf(10, 20)[random.nextInt(2)]
            2 -> listOf(5, 10, 20)[random.nextInt(3)]
            else -> listOf(5, 8, 10, 15, 20)[random.nextInt(5)]
        }
        val years = if (tier >= 3 && rate == 10) 3 else 2
        val raw = principal * (1.0 + rate / 100.0).pow(years)
        val rounded = (raw * 10.0).roundToInt() / 10.0
        val isWhole = abs(rounded - rounded.roundToInt()) < 1e-6
        val formatted = if (isWhole) {
            rounded.roundToInt().toString()
        } else {
            String.format(Locale.US, "%.1f", rounded)
        }
        return DrillPrompt(
            id = "cagr_${seq}_${principal}_${rate}_$years",
            promptText = "$principal × (1+$rate%)^$years",
            expectedAnswer = formatted,
            numericAnswer = rounded,
            tolerance = 0.15,
            bucket = OperationBucket.COMPOUND,
            tierLevel = tier,
            allowsDecimal = !isWhole,
            allowsNegative = false,
            hintFormula = "$principal × ${(1.0 + rate / 100.0)}^$years = $formatted",
        )
    }

    private fun buildFractionToPercent(tier: Int, seq: Int, random: Random): DrillPrompt {
        val candidates = fractionPool.filter { it.third <= tier }.ifEmpty { fractionPool }
        val (label, pctVal, _) = candidates[random.nextInt(candidates.size)]
        val isWhole = abs(pctVal - pctVal.roundToInt()) < 1e-6
        val formatted = if (isWhole) {
            pctVal.roundToInt().toString()
        } else {
            pctVal.toString()
        }
        return DrillPrompt(
            id = "frac_${seq}_$label",
            promptText = "$label as %",
            expectedAnswer = formatted,
            numericAnswer = pctVal,
            tolerance = 0.15,
            bucket = OperationBucket.FRACTION,
            tierLevel = tier,
            allowsDecimal = !isWhole,
            allowsNegative = false,
            hintFormula = "$label = $formatted%",
        )
    }
}
