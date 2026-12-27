package com.northfield.quantsprint.domain.model

import kotlinx.serialization.Serializable

@Serializable
enum class DrillMode(val id: String, val label: String) {
    ZETAMAC("zetamac", "Zetamac Mix"),
    PERCENTAGE_DELTA("percentage_delta", "Pct Delta Δ%"),
    COMPOUND_GROWTH("compound_growth", "CAGR Growth"),
    FRACTION_TO_PCT("fraction_to_pct", "Frac → %"),
    CASE_MIX("case_mix", "Case Mix"),
}

@Serializable
enum class OperationBucket(val id: String, val shortLabel: String) {
    ADD("add", "Add (+)"),
    SUB("sub", "Sub (−)"),
    MUL("mul", "Mul (×)"),
    DIV("div", "Div (÷)"),
    PCT_DELTA("pct_delta", "Pct Δ%"),
    COMPOUND("compound", "CAGR"),
    FRACTION("fraction", "Frac %"),
}

@Serializable
enum class DifficultyTier(val level: Int, val code: String) {
    AUTO(0, "Auto"),
    STANDARD(1, "L1"),
    ANALYST(2, "L2"),
    ASSOCIATE(3, "L3"),
    PARTNER(4, "L4"),
    ;

    companion object {
        fun fromLevel(level: Int): DifficultyTier = entries.firstOrNull { it.level == level } ?: STANDARD
    }
}

@Serializable
data class DrillPrompt(
    val id: String,
    val promptText: String,
    val expectedAnswer: String,
    val numericAnswer: Double,
    val tolerance: Double,
    val bucket: OperationBucket,
    val tierLevel: Int,
    val allowsDecimal: Boolean,
    val allowsNegative: Boolean,
    val hintFormula: String,
)

@Serializable
data class QuestionAttempt(
    val promptId: String,
    val promptText: String,
    val expectedAnswer: String,
    val userAnswer: String,
    val bucket: OperationBucket,
    val tierLevel: Int,
    val latencyMs: Long,
    val isCorrect: Boolean,
    val isSkipped: Boolean = false,
)

@Serializable
data class SprintSummary(
    val sessionId: String,
    val timestampEpochMs: Long,
    val mode: DrillMode,
    val durationSeconds: Int,
    val selectedTier: DifficultyTier,
    val score: Int,
    val totalAnswered: Int,
    val accuracyPct: Int,
    val meanLatencyMs: Long,
    val p95LatencyMs: Long,
    val weakestBucket: OperationBucket?,
    val attempts: List<QuestionAttempt>,
)
