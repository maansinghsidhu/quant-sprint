package com.northfield.quantsprint.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

@Immutable
data class TerminalPalette(
    val emerald: Color,
    val amber: Color,
    val crimson: Color,
    val hairline: Color,
    val keycap: Color,
    val keycapAction: Color,
    val sparklineStroke: Color,
    val sparklineGrid: Color,
)

val LightTerminalPalette = TerminalPalette(
    emerald = Color(0xFF007A52),
    amber = Color(0xFFB45309),
    crimson = Color(0xFFB91C1C),
    hairline = Color(0xFFCBD5E1),
    keycap = Color(0xFFFFFFFF),
    keycapAction = Color(0xFFE2E8F0),
    sparklineStroke = Color(0xFF0066FF),
    sparklineGrid = Color(0xFFE2E8F0),
)

val DarkTerminalPalette = TerminalPalette(
    emerald = Color(0xFF00B87C),
    amber = Color(0xFFF59E0B),
    crimson = Color(0xFFF87171),
    hairline = Color(0xFF2A3648),
    keycap = Color(0xFF1C2634),
    keycapAction = Color(0xFF253244),
    sparklineStroke = Color(0xFF4D94FF),
    sparklineGrid = Color(0xFF1E2A3A),
)

val LocalTerminalPalette = staticCompositionLocalOf { LightTerminalPalette }
