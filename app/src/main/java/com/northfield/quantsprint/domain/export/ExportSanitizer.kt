package com.northfield.quantsprint.domain.export

import com.northfield.quantsprint.domain.engine.FermiTree
import com.northfield.quantsprint.domain.model.SprintSummary
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
data class QuantSprintExportBundle(
    val version: Int = 1,
    val exportedAtEpochMs: Long,
    val sessions: List<SprintSummary> = emptyList(),
    val fermiTrees: List<FermiTree> = emptyList(),
)

object ExportSanitizer {
    const val MAX_IMPORT_BYTES = 512 * 1024
    const val MAX_IMPORT_ITEMS = 500
    private val formulaTriggerChars = setOf('=', '+', '-', '@', '\t', '\r')
    private val strictJson = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    fun escapeCsvCell(raw: String): String {
        val firstNonWs = raw.trimStart().firstOrNull()
        val neutralized = if (firstNonWs != null && firstNonWs in formulaTriggerChars) {
            "'$raw"
        } else {
            raw
        }
        val needsQuoting = neutralized.contains(',') ||
            neutralized.contains('"') ||
            neutralized.contains('\n') ||
            neutralized.contains('\r')
        return if (needsQuoting) {
            "\"${neutralized.replace("\"", "\"\"")}\""
        } else {
            neutralized
        }
    }

    fun serializeBundle(bundle: QuantSprintExportBundle): String = strictJson.encodeToString(bundle)

    fun parseAndValidateBundle(
        jsonPayload: String,
        maxBytes: Int = MAX_IMPORT_BYTES,
        maxItems: Int = MAX_IMPORT_ITEMS,
    ): Result<QuantSprintExportBundle> = runCatching {
        val byteSize = jsonPayload.toByteArray(Charsets.UTF_8).size
        require(byteSize in 2..maxBytes) {
            "Import payload size ($byteSize bytes) exceeds allowed limit ($maxBytes bytes)."
        }
        val decoded = strictJson.decodeFromString<QuantSprintExportBundle>(jsonPayload)
        require(decoded.sessions.size <= maxItems) {
            "Import contains ${decoded.sessions.size} sessions; limit is $maxItems."
        }
        require(decoded.fermiTrees.size <= maxItems) {
            "Import contains ${decoded.fermiTrees.size} Fermi trees; limit is $maxItems."
        }
        decoded
    }
}
