package com.northfield.quantsprint.data.ai

import android.content.Context
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend
import com.google.firebase.ai.type.generationConfig
import com.northfield.quantsprint.domain.engine.BottleneckDiagnostic
import com.northfield.quantsprint.domain.engine.DiagnosticsAnalyzer
import com.northfield.quantsprint.domain.engine.FermiNode
import com.northfield.quantsprint.domain.engine.FermiOperator
import com.northfield.quantsprint.domain.engine.FermiTemplateKind
import com.northfield.quantsprint.domain.engine.FermiTree
import com.northfield.quantsprint.domain.model.SprintSummary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.util.Locale

@Serializable
data class AiCaseNodeSpec(
    val label: String,
    val value: Double,
    val unit: String,
    val operator: String = "MULTIPLY",
)

@Serializable
data class AiGeneratedCasePrompt(
    val title: String,
    val industry: String,
    val templateKind: String = "TOP_DOWN",
    val targetUnit: String = "$/yr",
    val promptBrief: String,
    val sanityBenchmark: String,
    val nodes: List<AiCaseNodeSpec>,
    val sourceLabel: String = "Offline Studio Engine",
)

@Serializable
data class AiDiagnosticAdvice(
    val headline: String,
    val prescription: String,
    val recommendedFocus: String,
    val sourceLabel: String = "Offline Studio Engine",
)

class AiCoachRepository(private val context: Context) {
    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    suspend fun generateIndustryCase(
        industryInput: String,
        isPro: Boolean,
    ): AiGeneratedCasePrompt = withContext(Dispatchers.IO) {
        val industry = industryInput.trim().ifEmpty { "FinTech Payments" }
        if (!isPro) {
            return@withContext offlineCaseForIndustry(industry, "Preview (Pro unlocks Gemini 2.5 Flash)")
        }

        if (FirebaseApp.getApps(context).isNotEmpty()) {
            val remoteResult = runCatching {
                val model = Firebase.ai(backend = GenerativeBackend.googleAI()).generativeModel(
                    modelName = "gemini-2.5-flash",
                    generationConfig = generationConfig {
                        responseMimeType = "application/json"
                        temperature = 0.4f
                    },
                )
                val prompt = """
                    Generate a management-consulting Fermi market-sizing case prompt for "$industry".
                    Return STRICT JSON matching:
                    {
                      "title": "short case title",
                      "industry": "$industry",
                      "templateKind": "TOP_DOWN" or "BOTTOM_UP",
                      "targetUnit": "$/yr" or "units",
                      "promptBrief": "2 sentence interviewer prompt",
                      "sanityBenchmark": "1 sentence numerical sanity check",
                      "nodes": [
                        {"label": "factor name", "value": 1000000, "unit": "people", "operator": "MULTIPLY"}
                      ]
                    }
                    Provide 4 to 5 realistic numeric nodes using operators MULTIPLY or DIVIDE.
                """.trimIndent()
                val text = model.generateContent(prompt).text.orEmpty()
                val cleaned = stripCodeFences(text)
                val parsed = json.decodeFromString<AiGeneratedCasePrompt>(cleaned)
                parsed.copy(sourceLabel = "Gemini 2.5 Flash (Live)")
            }
            if (remoteResult.isSuccess && remoteResult.getOrNull()?.nodes?.isNotEmpty() == true) {
                return@withContext remoteResult.getOrThrow()
            }
        }

        offlineCaseForIndustry(industry, "Offline Studio Engine")
    }

    suspend fun diagnoseBottlenecks(
        sessions: List<SprintSummary>,
        isPro: Boolean,
    ): AiDiagnosticAdvice = withContext(Dispatchers.IO) {
        val baseline: BottleneckDiagnostic = DiagnosticsAnalyzer.diagnoseOffline(sessions)
        if (!isPro || sessions.isEmpty()) {
            return@withContext AiDiagnosticAdvice(
                headline = baseline.headline,
                prescription = baseline.prescription,
                recommendedFocus = "${baseline.recommendedMode.label} · ${baseline.recommendedTier.code}",
                sourceLabel = if (isPro) "Offline Studio Engine" else "Free Baseline Analyzer",
            )
        }

        if (FirebaseApp.getApps(context).isNotEmpty()) {
            val statsSummary = sessions.take(5).joinToString("; ") { s ->
                "mode=${s.mode.id},score=${s.score}/${s.totalAnswered}," +
                    "meanMs=${s.meanLatencyMs},weak=${s.weakestBucket?.id}"
            }
            val remoteResult = runCatching {
                val model = Firebase.ai(backend = GenerativeBackend.googleAI()).generativeModel(
                    modelName = "gemini-2.5-flash",
                    generationConfig = generationConfig {
                        responseMimeType = "application/json"
                        temperature = 0.3f
                    },
                )
                val prompt = """
                    Analyze these anonymized mental-math sprint telemetry rows: [$statsSummary].
                    Return STRICT JSON:
                    {
                      "headline": "concise bottleneck finding under 60 chars",
                      "prescription": "specific mental-math shortcut & drill plan in 2 sentences",
                      "recommendedFocus": "recommended mode and target ms"
                    }
                """.trimIndent()
                val cleaned = stripCodeFences(model.generateContent(prompt).text.orEmpty())
                val parsed = json.decodeFromString<AiDiagnosticAdvice>(cleaned)
                parsed.copy(sourceLabel = "Gemini 2.5 Flash (Live)")
            }
            if (remoteResult.isSuccess) {
                return@withContext remoteResult.getOrThrow()
            }
        }

        AiDiagnosticAdvice(
            headline = baseline.headline,
            prescription = baseline.prescription,
            recommendedFocus = "${baseline.recommendedMode.label} · ${baseline.recommendedTier.code}",
            sourceLabel = "Offline Studio Engine",
        )
    }

    fun toFermiTree(spec: AiGeneratedCasePrompt, nowEpochMs: Long = System.currentTimeMillis()): FermiTree {
        val kind = FermiTemplateKind.entries.firstOrNull {
            it.name.equals(spec.templateKind, ignoreCase = true)
        } ?: FermiTemplateKind.TOP_DOWN
        val nodes = spec.nodes.mapIndexed { idx, node ->
            val op = FermiOperator.entries.firstOrNull {
                it.name.equals(node.operator, ignoreCase = true)
            } ?: FermiOperator.MULTIPLY
            FermiNode(
                id = "ai_${nowEpochMs}_$idx",
                label = node.label,
                value = node.value,
                unit = node.unit,
                operator = op,
            )
        }
        return FermiTree(
            id = "ai_tree_$nowEpochMs",
            title = spec.title,
            industry = spec.industry,
            templateKind = kind,
            targetUnit = spec.targetUnit,
            nodes = nodes,
            updatedAtEpochMs = nowEpochMs,
        )
    }

    private fun stripCodeFences(raw: String): String {
        val trimmed = raw.trim()
        return if (trimmed.startsWith("```")) {
            trimmed
                .removePrefix("```json")
                .removePrefix("```")
                .removeSuffix("```")
                .trim()
        } else {
            trimmed
        }
    }

    private fun offlineCaseForIndustry(industry: String, sourceLabel: String): AiGeneratedCasePrompt {
        val key = industry.lowercase(Locale.US)
        return when {
            key.contains("ev") || key.contains("energy") || key.contains("mobility") -> AiGeneratedCasePrompt(
                title = "US Highway DC Fast-Charging Revenue",
                industry = industry,
                templateKind = "BOTTOM_UP",
                targetUnit = "$/yr",
                promptBrief = "Estimate annual US highway DC fast-charging revenue across long-distance BEV " +
                    "corridors. Validate charger utilization against daily corridor traffic.",
                sanityBenchmark = "Cross-check implied kWh sold against ~3M active US BEVs driving ~12K miles/yr.",
                nodes = listOf(
                    AiCaseNodeSpec("US Active BEVs", 3_200_000.0, "vehicles", "MULTIPLY"),
                    AiCaseNodeSpec("Fast-Charge Corridor Trips/Yr", 14.0, "sessions/vehicles", "MULTIPLY"),
                    AiCaseNodeSpec("Avg kWh per Session", 42.0, "kWh/sessions", "MULTIPLY"),
                    AiCaseNodeSpec("Net Tariff per kWh", 0.48, "$/kWh", "MULTIPLY"),
                ),
                sourceLabel = sourceLabel,
            )
            key.contains("health") || key.contains("med") || key.contains("clinic") -> AiGeneratedCasePrompt(
                title = "US Outpatient Imaging Center TAM",
                industry = industry,
                templateKind = "TOP_DOWN",
                targetUnit = "$/yr",
                promptBrief = "Size annual US private outpatient MRI & CT scan spend outside hospital networks. " +
                    "Segment insured adults by annual diagnostic scan incidence.",
                sanityBenchmark = "Expect ~$12B–$25B standalone outpatient diagnostic spend vs " +
                    "~$110B total hospital imaging.",
                nodes = listOf(
                    AiCaseNodeSpec("US Insured Population", 300_000_000.0, "people", "MULTIPLY"),
                    AiCaseNodeSpec("Annual Advanced Scan Rate", 0.12, "scans/people", "MULTIPLY"),
                    AiCaseNodeSpec("Standalone Outpatient Share", 0.35, "ratio", "MULTIPLY"),
                    AiCaseNodeSpec("Blended Reimbursement", 1_150.0, "$/scans", "MULTIPLY"),
                ),
                sourceLabel = sourceLabel,
            )
            else -> AiGeneratedCasePrompt(
                title = "$industry Commercial Spend TAM",
                industry = industry,
                templateKind = "TOP_DOWN",
                targetUnit = "$/yr",
                promptBrief = "Estimate annual US addressable software and services spend in $industry. " +
                    "Anchor on active commercial accounts and realistic annual contract value.",
                sanityBenchmark = "Verify implied penetration does not exceed 3% of sector GDP (~$28T US total).",
                nodes = listOf(
                    AiCaseNodeSpec("Target US Enterprises", 450_000.0, "firms", "MULTIPLY"),
                    AiCaseNodeSpec("Qualified Buyer Penetration", 0.30, "share", "MULTIPLY"),
                    AiCaseNodeSpec("Active Modules per Firm", 2.4, "modules/firms", "MULTIPLY"),
                    AiCaseNodeSpec("Annual Module ACV", 3_500.0, "$/modules", "MULTIPLY"),
                ),
                sourceLabel = sourceLabel,
            )
        }
    }
}
