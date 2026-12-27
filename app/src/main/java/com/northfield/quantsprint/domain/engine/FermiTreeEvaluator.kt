package com.northfield.quantsprint.domain.engine

import kotlinx.serialization.Serializable
import java.util.Locale
import kotlin.math.abs

@Serializable
enum class FermiOperator(val symbol: String) {
    MULTIPLY("×"),
    DIVIDE("÷"),
    ADD("+"),
    SUBTRACT("−"),
}

@Serializable
enum class FermiTemplateKind(val label: String) {
    TOP_DOWN("Top-Down"),
    BOTTOM_UP("Bottom-Up"),
}

@Serializable
data class FermiNode(
    val id: String,
    val label: String,
    val value: Double,
    val unit: String,
    val operator: FermiOperator = FermiOperator.MULTIPLY,
    val notes: String = "",
)

@Serializable
data class FermiTree(
    val id: String,
    val title: String,
    val industry: String,
    val templateKind: FermiTemplateKind,
    val targetUnit: String,
    val nodes: List<FermiNode>,
    val updatedAtEpochMs: Long,
)

data class FermiNodeStep(
    val node: FermiNode,
    val runningValue: Double,
    val runningUnit: String,
    val warning: String?,
)

data class FermiEvaluationResult(
    val finalValue: Double,
    val formattedFinalValue: String,
    val finalUnit: String,
    val steps: List<FermiNodeStep>,
    val unitWarnings: List<String>,
    val isUnitBalanced: Boolean,
)

object FermiTreeEvaluator {
    fun evaluate(tree: FermiTree): FermiEvaluationResult {
        if (tree.nodes.isEmpty()) {
            return FermiEvaluationResult(
                finalValue = 0.0,
                formattedFinalValue = "0",
                finalUnit = tree.targetUnit,
                steps = emptyList(),
                unitWarnings = listOf("Tree has no assumption nodes."),
                isUnitBalanced = false,
            )
        }

        val warnings = mutableListOf<String>()
        val steps = mutableListOf<FermiNodeStep>()
        var runningValue = 0.0
        var runningUnit = ""

        tree.nodes.forEachIndexed { index, node ->
            var stepWarning: String? = null
            if (node.unit.isBlank()) {
                stepWarning = "Missing unit on '${node.label}'."
            } else if (!node.value.isFinite() || node.value < 0.0) {
                stepWarning = "Invalid negative or non-finite value on '${node.label}'."
            }

            if (index == 0) {
                runningValue = node.value
                runningUnit = node.unit.trim().ifEmpty { "units" }
            } else {
                when (node.operator) {
                    FermiOperator.MULTIPLY -> {
                        runningValue *= node.value
                        runningUnit = combineMultiplyUnits(runningUnit, node.unit.trim())
                    }
                    FermiOperator.DIVIDE -> {
                        if (abs(node.value) < 1e-12) {
                            stepWarning = "Division by zero on '${node.label}'."
                        } else {
                            runningValue /= node.value
                            runningUnit = combineDivideUnits(runningUnit, node.unit.trim())
                        }
                    }
                    FermiOperator.ADD -> {
                        if (runningUnit.isNotBlank() && node.unit.isNotBlank() &&
                            !runningUnit.equals(node.unit.trim(), ignoreCase = true)
                        ) {
                            stepWarning = "Unit mismatch on + '${node.label}' ($runningUnit vs ${node.unit})."
                        }
                        runningValue += node.value
                    }
                    FermiOperator.SUBTRACT -> {
                        if (runningUnit.isNotBlank() && node.unit.isNotBlank() &&
                            !runningUnit.equals(node.unit.trim(), ignoreCase = true)
                        ) {
                            stepWarning = "Unit mismatch on − '${node.label}' ($runningUnit vs ${node.unit})."
                        }
                        runningValue -= node.value
                    }
                }
            }

            if (stepWarning != null) warnings += stepWarning
            steps += FermiNodeStep(
                node = node,
                runningValue = runningValue,
                runningUnit = runningUnit,
                warning = stepWarning,
            )
        }

        val targetNormalized = tree.targetUnit.trim()
        if (targetNormalized.isNotBlank() && !isUnitCompatible(runningUnit, targetNormalized)) {
            warnings += "Output unit '$runningUnit' differs from target '$targetNormalized'."
        }

        return FermiEvaluationResult(
            finalValue = runningValue,
            formattedFinalValue = formatCompact(runningValue),
            finalUnit = runningUnit,
            steps = steps,
            unitWarnings = warnings,
            isUnitBalanced = warnings.isEmpty(),
        )
    }

    fun formatCompact(value: Double): String {
        if (!value.isFinite()) return "0"
        val absVal = abs(value)
        return when {
            absVal >= 1_000_000_000_000.0 -> String.format(Locale.US, "%.2fT", value / 1_000_000_000_000.0)
            absVal >= 1_000_000_000.0 -> String.format(Locale.US, "%.2fB", value / 1_000_000_000.0)
            absVal >= 1_000_000.0 -> String.format(Locale.US, "%.2fM", value / 1_000_000.0)
            absVal >= 1_000.0 -> String.format(Locale.US, "%.1fK", value / 1_000.0)
            absVal >= 100.0 -> String.format(Locale.US, "%.0f", value)
            absVal == 0.0 -> "0"
            else -> String.format(Locale.US, "%.2f", value)
        }
    }

    private fun combineMultiplyUnits(current: String, next: String): String {
        if (isDimensionlessUnit(next)) {
            return current
        }
        val slashIndex = next.indexOf('/')
        if (slashIndex > 0) {
            val num = next.substring(0, slashIndex).trim()
            val den = next.substring(slashIndex + 1).trim()
            if (current.equals(den, ignoreCase = true)) {
                return num
            }
        }
        return if (current == next) current else "$current·$next"
    }

    private fun isDimensionlessUnit(unit: String): Boolean =
        unit.isBlank() ||
            unit == "%" ||
            unit.equals("ratio", ignoreCase = true) ||
            unit.equals("share", ignoreCase = true)

    private fun combineDivideUnits(current: String, next: String): String {
        if (next.isBlank() || next == "%" || next.equals("ratio", ignoreCase = true)) return current
        return if (current.equals(next, ignoreCase = true)) "ratio" else "$current/$next"
    }

    private fun isUnitCompatible(computed: String, target: String): Boolean {
        if (computed.equals(target, ignoreCase = true)) return true
        val normComputed = computed.lowercase(Locale.US).replace("usd", "$")
        val normTarget = target.lowercase(Locale.US).replace("usd", "$")
        return normComputed.contains(normTarget) || normTarget.contains(normComputed)
    }

    fun builtInTemplates(nowEpochMs: Long = System.currentTimeMillis()): List<FermiTree> = listOf(
        FermiTree(
            id = "tpl_us_coffee_tam",
            title = "US Specialty Coffee Annual TAM",
            industry = "Food & Beverage",
            templateKind = FermiTemplateKind.TOP_DOWN,
            targetUnit = "$/yr",
            updatedAtEpochMs = nowEpochMs,
            nodes = listOf(
                FermiNode("n1", "US Population", 335_000_000.0, "people", FermiOperator.MULTIPLY),
                FermiNode("n2", "Adult Coffee Drinkers", 0.65, "share", FermiOperator.MULTIPLY),
                FermiNode("n3", "Cups per Person / Yr", 250.0, "cups/people", FermiOperator.MULTIPLY),
                FermiNode("n4", "Avg Specialty Ticket", 4.5, "$/cups", FermiOperator.MULTIPLY),
                FermiNode("n5", "Out-of-Home Share", 0.45, "ratio", FermiOperator.MULTIPLY),
            ),
        ),
        FermiTree(
            id = "tpl_nyc_ev_chargers",
            title = "NYC Public Fast EV Chargers Needed",
            industry = "Mobility & Energy",
            templateKind = FermiTemplateKind.BOTTOM_UP,
            targetUnit = "chargers",
            updatedAtEpochMs = nowEpochMs,
            nodes = listOf(
                FermiNode("n1", "NYC Passenger Vehicles", 2_100_000.0, "vehicles", FermiOperator.MULTIPLY),
                FermiNode("n2", "EV Adoption Target", 0.25, "share", FermiOperator.MULTIPLY),
                FermiNode("n3", "Public Charging Reliant", 0.60, "ratio", FermiOperator.MULTIPLY),
                FermiNode("n4", "Charges per Week", 1.5, "sessions/vehicles", FermiOperator.MULTIPLY),
                FermiNode("n5", "Weekly Sessions / Charger", 120.0, "sessions/chargers", FermiOperator.DIVIDE),
            ),
        ),
        FermiTree(
            id = "tpl_b2b_saas_seats",
            title = "US Mid-Market FinOps SaaS TAM",
            industry = "Enterprise SaaS",
            templateKind = FermiTemplateKind.TOP_DOWN,
            targetUnit = "$/yr",
            updatedAtEpochMs = nowEpochMs,
            nodes = listOf(
                FermiNode("n1", "US Mid-Market Firms", 200_000.0, "firms", FermiOperator.MULTIPLY),
                FermiNode("n2", "Cloud-Native Share", 0.55, "share", FermiOperator.MULTIPLY),
                FermiNode("n3", "Avg Seats per Firm", 12.0, "seats/firms", FermiOperator.MULTIPLY),
                FermiNode("n4", "Annual Seat Price", 1_200.0, "$/seats", FermiOperator.MULTIPLY),
            ),
        ),
    )
}
