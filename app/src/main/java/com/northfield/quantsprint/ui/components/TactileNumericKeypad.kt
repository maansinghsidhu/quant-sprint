package com.northfield.quantsprint.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.northfield.quantsprint.R
import com.northfield.quantsprint.ui.theme.LocalTerminalPalette
import com.northfield.quantsprint.ui.theme.tabularMonoStyle

@Composable
fun TactileNumericKeypad(
    hapticsEnabled: Boolean,
    allowsDecimal: Boolean,
    allowsNegative: Boolean,
    onDigit: (String) -> Unit,
    onBackspace: () -> Unit,
    onClear: () -> Unit,
    onSkip: () -> Unit,
    onSubmit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptics = LocalHapticFeedback.current
    val palette = LocalTerminalPalette.current

    fun press(action: () -> Unit) {
        if (hapticsEnabled) {
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
        action()
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            KeyCap("1", "key_1", Modifier.weight(1f), palette.keycap) { press { onDigit("1") } }
            KeyCap("2", "key_2", Modifier.weight(1f), palette.keycap) { press { onDigit("2") } }
            KeyCap("3", "key_3", Modifier.weight(1f), palette.keycap) { press { onDigit("3") } }
            KeyCap(
                label = "⌫",
                tag = "key_backspace",
                modifier = Modifier.weight(1f),
                containerColor = palette.keycapAction,
                cdOverride = stringResource(R.string.cd_backspace),
            ) { press(onBackspace) }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            KeyCap("4", "key_4", Modifier.weight(1f), palette.keycap) { press { onDigit("4") } }
            KeyCap("5", "key_5", Modifier.weight(1f), palette.keycap) { press { onDigit("5") } }
            KeyCap("6", "key_6", Modifier.weight(1f), palette.keycap) { press { onDigit("6") } }
            KeyCap(
                label = "CLR",
                tag = "key_clear",
                modifier = Modifier.weight(1f),
                containerColor = palette.keycapAction,
                cdOverride = stringResource(R.string.cd_clear),
            ) { press(onClear) }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            KeyCap("7", "key_7", Modifier.weight(1f), palette.keycap) { press { onDigit("7") } }
            KeyCap("8", "key_8", Modifier.weight(1f), palette.keycap) { press { onDigit("8") } }
            KeyCap("9", "key_9", Modifier.weight(1f), palette.keycap) { press { onDigit("9") } }
            KeyCap(
                label = stringResource(R.string.arena_skip_question),
                tag = "key_skip",
                modifier = Modifier.weight(1f),
                containerColor = palette.keycapAction,
            ) { press(onSkip) }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            KeyCap(
                label = "−",
                tag = "key_minus",
                modifier = Modifier.weight(1f),
                containerColor = palette.keycapAction,
                enabled = allowsNegative,
                cdOverride = "Minus",
            ) { press { onDigit("-") } }
            KeyCap("0", "key_0", Modifier.weight(1f), palette.keycap) { press { onDigit("0") } }
            KeyCap(
                label = ".",
                tag = "key_dot",
                modifier = Modifier.weight(1f),
                containerColor = palette.keycapAction,
                enabled = allowsDecimal,
                cdOverride = "Decimal point",
            ) { press { onDigit(".") } }
            KeyCap(
                label = "↵",
                tag = "key_submit",
                modifier = Modifier.weight(1f),
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                cdOverride = stringResource(R.string.cd_submit),
            ) { press(onSubmit) }
        }
    }
}

@Composable
private fun KeyCap(
    label: String,
    tag: String,
    modifier: Modifier,
    containerColor: Color,
    contentColor: Color = MaterialTheme.colorScheme.onSurface,
    enabled: Boolean = true,
    cdOverride: String? = null,
    onClick: () -> Unit,
) {
    val palette = LocalTerminalPalette.current
    val shape = RoundedCornerShape(10.dp)
    val effectiveContent = if (enabled) contentColor else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)

    Box(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(shape)
            .background(containerColor, shape)
            .border(1.dp, palette.hairline, shape)
            .testTag(tag)
            .semantics {
                if (cdOverride != null) {
                    contentDescription = cdOverride
                }
            }
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .padding(vertical = 6.dp, horizontal = 4.dp),
        contentAlignment = Alignment.Center,
    ) {
        // Swiss corner registration tick drawn on Canvas
        Canvas(modifier = Modifier.matchParentSize()) {
            val tick = 5.dp.toPx()
            val stroke = 1.dp.toPx()
            val tickColor = palette.hairline.copy(alpha = 0.65f)
            drawLine(tickColor, Offset(4f, 4f), Offset(4f + tick, 4f), stroke)
            drawLine(tickColor, Offset(4f, 4f), Offset(4f, 4f + tick), stroke)
        }
        val labelSize = when {
            label.length >= 6 -> 11
            label.length > 2 -> 13
            else -> 20
        }
        Text(
            text = label,
            style = tabularMonoStyle(fontSizeSp = labelSize, weight = FontWeight.Bold),
            color = effectiveContent,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
