package com.northfield.quantsprint.data.export

import android.content.Context
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import com.northfield.quantsprint.domain.engine.DiagnosticsAnalyzer
import com.northfield.quantsprint.domain.engine.FermiTree
import com.northfield.quantsprint.domain.engine.FermiTreeEvaluator
import com.northfield.quantsprint.domain.model.SprintSummary
import java.io.File
import java.io.FileOutputStream
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object PdfReadinessExporter {
    suspend fun exportFileAndUri(
        context: Context,
        fileName: String,
        content: String,
    ) = withContext(Dispatchers.IO) {
        val dir = File(context.cacheDir, "exports").apply { mkdirs() }
        val file = File(dir, fileName)
        file.writeText(content, Charsets.UTF_8)
        FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    }

    suspend fun exportPdfReportUri(
        context: Context,
        sessions: List<SprintSummary>,
        trees: List<FermiTree>,
        streakDays: Int,
    ) = withContext(Dispatchers.IO) {
        val dir = File(context.cacheDir, "exports").apply { mkdirs() }
        val outFile = File(dir, "quantsprint_readiness_report.pdf")

        val document = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
        val page = document.startPage(pageInfo)
        val canvas = page.canvas

        val titlePaint = Paint().apply {
            color = Color.parseColor("#0B1220")
            textSize = 20f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            isAntiAlias = true
        }
        val accentPaint = Paint().apply {
            color = Color.parseColor("#0055D4")
            strokeWidth = 3f
        }
        val headingPaint = Paint().apply {
            color = Color.parseColor("#0055D4")
            textSize = 13f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            isAntiAlias = true
        }
        val bodyPaint = Paint().apply {
            color = Color.parseColor("#1E293B")
            textSize = 11f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.NORMAL)
            isAntiAlias = true
        }

        var y = 52f
        canvas.drawText("QuantSprint · Case Quantitative Readiness Report", 40f, y, titlePaint)
        y += 14f
        canvas.drawLine(40f, y, 555f, y, accentPaint)
        y += 28f

        val bestScore = sessions.maxOfOrNull { it.score } ?: 0
        val avgMeanMs = if (sessions.isEmpty()) 0L else sessions.map { it.meanLatencyMs }.sum() / sessions.size
        val avgAcc = if (sessions.isEmpty()) 0 else sessions.map { it.accuracyPct }.sum() / sessions.size
        val diagnostic = DiagnosticsAnalyzer.diagnoseOffline(sessions)

        canvas.drawText("EXECUTIVE TELEMETRY", 40f, y, headingPaint)
        y += 20f
        canvas.drawText("Completed Sprints : ${sessions.size}", 40f, y, bodyPaint)
        y += 18f
        canvas.drawText("Daily Streak      : $streakDays days", 40f, y, bodyPaint)
        y += 18f
        canvas.drawText("Best Sprint Score : $bestScore", 40f, y, bodyPaint)
        y += 18f
        canvas.drawText("Avg Mean Latency  : ${avgMeanMs} ms   |   Avg Accuracy: $avgAcc%", 40f, y, bodyPaint)
        y += 28f

        canvas.drawText("BOTTLENECK DIAGNOSIS", 40f, y, headingPaint)
        y += 20f
        canvas.drawText(diagnostic.headline.take(72), 40f, y, bodyPaint)
        y += 18f
        canvas.drawText(diagnostic.prescription.take(72), 40f, y, bodyPaint)
        y += 28f

        canvas.drawText("RECENT SPRINT SESSIONS", 40f, y, headingPaint)
        y += 20f
        sessions.take(8).forEach { s ->
            val row = "${s.mode.label.padEnd(16)} | Score ${s.score}/${s.totalAnswered} " +
                "| ${s.accuracyPct}% | Mean ${s.meanLatencyMs}ms"
            canvas.drawText(row, 40f, y, bodyPaint)
            y += 16f
        }
        y += 18f

        canvas.drawText("FERMI MARKET-SIZING WORKBOOKS", 40f, y, headingPaint)
        y += 20f
        trees.take(5).forEach { tree ->
            val eval = FermiTreeEvaluator.evaluate(tree)
            val line = "${tree.title.take(36).padEnd(38)} => ${eval.formattedFinalValue} ${eval.finalUnit}"
            canvas.drawText(line, 40f, y, bodyPaint)
            y += 16f
        }

        document.finishPage(page)
        FileOutputStream(outFile).use { fos ->
            document.writeTo(fos)
        }
        document.close()

        FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", outFile)
    }
}
