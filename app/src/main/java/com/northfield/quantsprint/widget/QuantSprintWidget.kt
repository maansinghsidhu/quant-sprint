package com.northfield.quantsprint.widget

import android.content.Context
import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.northfield.quantsprint.MainActivity
import com.northfield.quantsprint.data.QuantSprintApplication
import com.northfield.quantsprint.domain.engine.DiagnosticsAnalyzer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class QuantSprintWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val (streakDays, bestScore) = withContext(Dispatchers.IO) {
            val app = context.applicationContext as? QuantSprintApplication
            val sessions = app?.container?.database?.sprintSessionDao()?.getAll().orEmpty()
            val streak = DiagnosticsAnalyzer.computeDailyStreak(sessions.map { it.timestampEpochMs })
            val best = sessions.maxOfOrNull { it.score } ?: 0
            streak to best
        }

        provideContent {
            QuantSprintWidgetContent(
                context = context,
                streakDays = streakDays,
                bestScore = bestScore,
            )
        }
    }
}

@Composable
private fun QuantSprintWidgetContent(
    context: Context,
    streakDays: Int,
    bestScore: Int,
) {
    val launchIntent = Intent(context, MainActivity::class.java).apply {
        action = MainActivity.ACTION_START_SPRINT
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
    }

    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(ColorProvider(Color(0xFF0C1117)))
            .cornerRadius(16.dp)
            .padding(12.dp),
        verticalAlignment = Alignment.Vertical.CenterVertically,
    ) {
        Text(
            text = "QUANTSPRINT",
            style = TextStyle(
                color = ColorProvider(Color(0xFF9FB0C7)),
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
            ),
        )
        Spacer(modifier = GlanceModifier.height(4.dp))
        Row(
            modifier = GlanceModifier.fillMaxWidth(),
            verticalAlignment = Alignment.Vertical.CenterVertically,
        ) {
            Text(
                text = "${streakDays}d",
                style = TextStyle(
                    color = ColorProvider(Color(0xFF00B87C)),
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                ),
            )
            Text(
                text = " · Best $bestScore",
                style = TextStyle(
                    color = ColorProvider(Color(0xFFF1F5F9)),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                ),
            )
        }
        Spacer(modifier = GlanceModifier.height(8.dp))
        Column(
            modifier = GlanceModifier
                .fillMaxWidth()
                .background(ColorProvider(Color(0xFF0066FF)))
                .cornerRadius(10.dp)
                .clickable(actionStartActivity(launchIntent))
                .padding(vertical = 8.dp),
            horizontalAlignment = Alignment.Horizontal.CenterHorizontally,
        ) {
            Text(
                text = "Start 60s",
                style = TextStyle(
                    color = ColorProvider(Color(0xFFFFFFFF)),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                ),
            )
        }
    }
}

class QuantSprintWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = QuantSprintWidget()
}
