package com.northfield.quantsprint.domain

import com.northfield.quantsprint.domain.engine.FermiNode
import com.northfield.quantsprint.domain.engine.FermiOperator
import com.northfield.quantsprint.domain.engine.FermiTemplateKind
import com.northfield.quantsprint.domain.engine.FermiTree
import com.northfield.quantsprint.domain.engine.FermiTreeEvaluator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FermiTreeEvaluatorTest {
    @Test
    fun builtInTemplatesEvaluateWithBalancedUnits() {
        val templates = FermiTreeEvaluator.builtInTemplates(1_000L)
        assertTrue(templates.size >= 3)
        templates.forEach { tree ->
            val result = FermiTreeEvaluator.evaluate(tree)
            assertTrue("${tree.title} expected > 0", result.finalValue > 0.0)
            assertTrue("${tree.title} warnings: ${result.unitWarnings}", result.isUnitBalanced)
        }
    }

    @Test
    fun divisionByZeroProducesWarningAndFiniteValue() {
        val tree = FermiTree(
            id = "div_zero",
            title = "Zero Divisor Test",
            industry = "Energy",
            templateKind = FermiTemplateKind.BOTTOM_UP,
            targetUnit = "stations",
            updatedAtEpochMs = 1L,
            nodes = listOf(
                FermiNode("1", "Cars", 1_000_000.0, "cars", FermiOperator.MULTIPLY),
                FermiNode("2", "Sessions/Station", 0.0, "cars/stations", FermiOperator.DIVIDE),
            ),
        )
        val result = FermiTreeEvaluator.evaluate(tree)
        assertFalse(result.isUnitBalanced)
        assertTrue(result.unitWarnings.any { it.contains("Division by zero") })
        assertTrue(result.finalValue.isFinite())
    }

    @Test
    fun formatCompactHandlesScales() {
        assertEquals("2.50B", FermiTreeEvaluator.formatCompact(2_500_000_000.0))
        assertEquals("14.50M", FermiTreeEvaluator.formatCompact(14_500_000.0))
        assertEquals("42.0K", FermiTreeEvaluator.formatCompact(42_000.0))
        assertEquals("0", FermiTreeEvaluator.formatCompact(0.0))
    }
}
