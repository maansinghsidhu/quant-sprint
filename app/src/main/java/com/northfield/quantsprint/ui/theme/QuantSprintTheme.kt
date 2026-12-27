package com.northfield.quantsprint.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.northfield.quantsprint.data.local.ThemePreference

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

private val LightTerminalPalette = TerminalPalette(
    emerald = Color(0xFF007A52),
    amber = Color(0xFFB45309),
    crimson = Color(0xFFB91C1C),
    hairline = Color(0xFFCBD5E1),
    keycap = Color(0xFFFFFFFF),
    keycapAction = Color(0xFFE2E8F0),
    sparklineStroke = Color(0xFF0066FF),
    sparklineGrid = Color(0xFFE2E8F0),
)

private val DarkTerminalPalette = TerminalPalette(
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

private val SwissLightColorScheme = lightColorScheme(
    primary = Color(0xFF0055D4),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFDCE8FF),
    onPrimaryContainer = Color(0xFF002B73),
    secondary = Color(0xFF007A52),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFD4F5E8),
    onSecondaryContainer = Color(0xFF003D27),
    tertiary = Color(0xFFB45309),
    onTertiary = Color(0xFFFFFFFF),
    background = Color(0xFFF7F8FA),
    onBackground = Color(0xFF0B1220),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF0B1220),
    surfaceVariant = Color(0xFFEAEFF5),
    onSurfaceVariant = Color(0xFF414E66),
    error = Color(0xFFB91C1C),
    onError = Color(0xFFFFFFFF),
    outline = Color(0xFFCBD5E1),
)

private val SwissDarkColorScheme = darkColorScheme(
    primary = Color(0xFF4D94FF),
    onPrimary = Color(0xFF001C4D),
    primaryContainer = Color(0xFF003B99),
    onPrimaryContainer = Color(0xFFDCE8FF),
    secondary = Color(0xFF00B87C),
    onSecondary = Color(0xFF002819),
    secondaryContainer = Color(0xFF004D33),
    onSecondaryContainer = Color(0xFFD4F5E8),
    tertiary = Color(0xFFF59E0B),
    onTertiary = Color(0xFF2B1600),
    background = Color(0xFF0C1117),
    onBackground = Color(0xFFF1F5F9),
    surface = Color(0xFF131A24),
    onSurface = Color(0xFFF1F5F9),
    surfaceVariant = Color(0xFF1C2634),
    onSurfaceVariant = Color(0xFF9FB0C7),
    error = Color(0xFFF87171),
    onError = Color(0xFF450A0A),
    outline = Color(0xFF2A3648),
)

private val QuantTypography = Typography(
    displaySmall = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.Bold,
        fontSize = 32.sp,
        lineHeight = 38.sp,
        letterSpacing = (-0.5).sp,
        fontFeatureSettings = "tnum",
    ),
    headlineMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        lineHeight = 30.sp,
        letterSpacing = (-0.3).sp,
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp,
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp,
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 18.sp,
        fontFeatureSettings = "tnum",
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        fontFeatureSettings = "tnum",
    ),
)

fun tabularMonoStyle(
    fontSizeSp: Int,
    weight: FontWeight = FontWeight.Bold,
): TextStyle = TextStyle(
    fontFamily = FontFamily.Monospace,
    fontWeight = weight,
    fontSize = fontSizeSp.sp,
    fontFeatureSettings = "tnum",
)

@Composable
fun QuantSprintTheme(
    themePreference: ThemePreference = ThemePreference.SYSTEM,
    dynamicColorEnabled: Boolean = false,
    content: @Composable () -> Unit,
) {
    val isDark = when (themePreference) {
        ThemePreference.SYSTEM -> isSystemInDarkTheme()
        ThemePreference.LIGHT -> false
        ThemePreference.DARK -> true
    }

    val context = LocalContext.current
    val colorScheme = when {
        dynamicColorEnabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            if (isDark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        isDark -> SwissDarkColorScheme
        else -> SwissLightColorScheme
    }

    val terminalPalette = if (isDark) DarkTerminalPalette else LightTerminalPalette

    CompositionLocalProvider(LocalTerminalPalette provides terminalPalette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = QuantTypography,
            content = content,
        )
    }
}
