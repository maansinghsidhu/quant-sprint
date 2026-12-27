package com.northfield.quantsprint.ui

import android.app.Activity
import android.app.Application
import android.content.Context
import android.net.Uri
import android.os.SystemClock
import androidx.glance.appwidget.updateAll
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.northfield.quantsprint.BuildConfig
import com.northfield.quantsprint.data.AppContainer
import com.northfield.quantsprint.data.QuantSprintApplication
import com.northfield.quantsprint.data.ai.AiDiagnosticAdvice
import com.northfield.quantsprint.data.ai.AiGeneratedCasePrompt
import com.northfield.quantsprint.data.billing.BillingUiState
import com.northfield.quantsprint.data.export.PdfReadinessExporter
import com.northfield.quantsprint.data.local.FermiTreeEntity
import com.northfield.quantsprint.data.local.SprintSessionEntity
import com.northfield.quantsprint.data.local.ThemePreference
import com.northfield.quantsprint.data.local.UserPreferences
import com.northfield.quantsprint.data.remote.CloudSyncState
import com.northfield.quantsprint.domain.engine.DiagnosticsAnalyzer
import com.northfield.quantsprint.domain.engine.DrillGenerator
import com.northfield.quantsprint.domain.engine.FermiEvaluationResult
import com.northfield.quantsprint.domain.engine.FermiNode
import com.northfield.quantsprint.domain.engine.FermiOperator
import com.northfield.quantsprint.domain.engine.FermiTemplateKind
import com.northfield.quantsprint.domain.engine.FermiTree
import com.northfield.quantsprint.domain.engine.FermiTreeEvaluator
import com.northfield.quantsprint.domain.engine.HeatmapCell
import com.northfield.quantsprint.domain.export.ExportFormatter
import com.northfield.quantsprint.domain.export.ExportSanitizer
import com.northfield.quantsprint.domain.export.QuantSprintExportBundle
import com.northfield.quantsprint.domain.model.DifficultyTier
import com.northfield.quantsprint.domain.model.DrillMode
import com.northfield.quantsprint.domain.model.DrillPrompt
import com.northfield.quantsprint.domain.model.OperationBucket
import com.northfield.quantsprint.domain.model.QuestionAttempt
import com.northfield.quantsprint.domain.model.SprintSummary
import com.northfield.quantsprint.widget.QuantSprintWidget
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.UUID

enum class WorkspaceTab(val route: String) {
    ARENA("arena"),
    FERMI("fermi"),
    LAB("lab"),
    SETTINGS("settings"),
}

enum class SprintPhase {
    IDLE,
    ACTIVE,
    DEBRIEF,
}

sealed interface UiEffect {
    data class ShowMessage(val message: String) : UiEffect
    data class ShareFile(val uri: Uri, val mimeType: String, val chooserTitle: String) : UiEffect
    data class ShareText(val text: String, val subject: String) : UiEffect
    data class OpenUrl(val url: String) : UiEffect
}

data class SprintArenaState(
    val phase: SprintPhase = SprintPhase.IDLE,
    val selectedMode: DrillMode = DrillMode.ZETAMAC,
    val durationSeconds: Int = 60,
    val selectedTier: DifficultyTier = DifficultyTier.AUTO,
    val remainingMs: Long = 60_000L,
    val currentPrompt: DrillPrompt? = null,
    val currentInput: String = "",
    val score: Int = 0,
    val streakInSprint: Int = 0,
    val attempts: List<QuestionAttempt> = emptyList(),
    val lastCompletedSummary: SprintSummary? = null,
    val feedbackFlash: Boolean? = null,
)

data class FermiEditorState(
    val activeTree: FermiTree = FermiTreeEvaluator.builtInTemplates().first(),
    val selectedNodeId: String? = null,
    val evaluation: FermiEvaluationResult = FermiTreeEvaluator.evaluate(
        FermiTreeEvaluator.builtInTemplates().first(),
    ),
)

data class LabState(
    val industryQuery: String = "EV Charging",
    val isGeneratingCase: Boolean = false,
    val isDiagnosing: Boolean = false,
    val generatedCase: AiGeneratedCasePrompt? = null,
    val diagnosticAdvice: AiDiagnosticAdvice? = null,
)

data class QuantSprintUiState(
    val activeTab: WorkspaceTab = WorkspaceTab.ARENA,
    val preferences: UserPreferences = UserPreferences(),
    val billing: BillingUiState = BillingUiState(),
    val cloudSync: CloudSyncState = CloudSyncState(),
    val arena: SprintArenaState = SprintArenaState(),
    val sessions: List<SprintSummary> = emptyList(),
    val savedTrees: List<FermiTree> = emptyList(),
    val fermi: FermiEditorState = FermiEditorState(),
    val lab: LabState = LabState(),
    val heatmapCells: List<HeatmapCell> = emptyList(),
    val dailyStreakDays: Int = 0,
    val best60sScore: Int = 0,
)

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val container: AppContainer = (application as QuantSprintApplication).container

    private val activeTabFlow = MutableStateFlow(WorkspaceTab.ARENA)
    private val arenaFlow = MutableStateFlow(SprintArenaState())
    private val fermiFlow = MutableStateFlow(FermiEditorState())
    private val labFlow = MutableStateFlow(LabState())
    private val _effects = MutableSharedFlow<UiEffect>(extraBufferCapacity = 8)
    val effects: SharedFlow<UiEffect> = _effects.asSharedFlow()

    private var timerJob: Job? = null
    private var sprintEndElapsedMs: Long = 0L
    private var questionStartElapsedMs: Long = 0L
    private var questionSequence: Int = 0
    private var adaptiveScores: MutableMap<OperationBucket, Int> = mutableMapOf()

    private val baseDataFlow = combine(
        container.preferencesDataStore.preferencesFlow,
        container.billingManager.state,
        container.cloudSyncRepository.state,
        container.database.sprintSessionDao().observeAll(),
        container.database.fermiTreeDao().observeAll(),
    ) { prefs, billing, sync, sessionEntities, treeEntities ->
        val sessions = sessionEntities.map { it.toDomain() }
        val trees = treeEntities.map { it.toDomain() }.ifEmpty { FermiTreeEvaluator.builtInTemplates() }
        BaseSnapshot(prefs, billing, sync, sessions, trees)
    }

    val uiState: StateFlow<QuantSprintUiState> = combine(
        activeTabFlow,
        baseDataFlow,
        arenaFlow,
        fermiFlow,
        labFlow,
    ) { tab, base, arena, fermi, lab ->
        val streak = DiagnosticsAnalyzer.computeDailyStreak(base.sessions.map { it.timestampEpochMs })
        val best60 = base.sessions.filter { it.durationSeconds == 60 }.maxOfOrNull { it.score }
            ?: base.sessions.maxOfOrNull { it.score }
            ?: 0
        QuantSprintUiState(
            activeTab = tab,
            preferences = base.prefs,
            billing = base.billing,
            cloudSync = base.sync,
            arena = arena,
            sessions = base.sessions,
            savedTrees = base.trees,
            fermi = fermi,
            lab = lab,
            heatmapCells = DiagnosticsAnalyzer.buildHeatmap(base.sessions),
            dailyStreakDays = streak,
            best60sScore = best60,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = QuantSprintUiState(),
    )

    init {
        viewModelScope.launch {
            val prefs = container.preferencesDataStore.getSnapshot()
            adaptiveScores = prefs.adaptiveScores.toMutableMap()
            arenaFlow.update { current ->
                if (current.phase == SprintPhase.IDLE) {
                    current.copy(
                        durationSeconds = prefs.defaultDurationSeconds,
                        remainingMs = prefs.defaultDurationSeconds * 1000L,
                    )
                } else {
                    current
                }
            }
            val trees = container.database.fermiTreeDao().getAll().map { it.toDomain() }
            val initial = trees.firstOrNull() ?: FermiTreeEvaluator.builtInTemplates().first()
            setActiveFermiTree(initial)
        }
    }

    fun selectTab(tab: WorkspaceTab) {
        if (arenaFlow.value.phase == SprintPhase.ACTIVE && tab != WorkspaceTab.ARENA) {
            return
        }
        activeTabFlow.value = tab
    }

    fun handleLaunchAction(action: String?) {
        when (action) {
            "com.northfield.quantsprint.ACTION_START_SPRINT" -> {
                activeTabFlow.value = WorkspaceTab.ARENA
                startSprint(durationOverrideSeconds = 60)
            }
            "com.northfield.quantsprint.ACTION_OPEN_FERMI" -> {
                activeTabFlow.value = WorkspaceTab.FERMI
            }
        }
    }

    fun selectMode(mode: DrillMode) {
        arenaFlow.update { it.copy(selectedMode = mode) }
    }

    fun selectDuration(seconds: Int) {
        arenaFlow.update { it.copy(durationSeconds = seconds, remainingMs = seconds * 1000L) }
        viewModelScope.launch {
            container.preferencesDataStore.setDefaultDurationSeconds(seconds)
        }
    }

    fun selectTier(tier: DifficultyTier) {
        arenaFlow.update { it.copy(selectedTier = tier) }
    }

    fun startSprint(durationOverrideSeconds: Int? = null) {
        timerJob?.cancel()
        val current = arenaFlow.value
        val durationSec = durationOverrideSeconds ?: current.durationSeconds
        questionSequence = 0
        val firstPrompt = DrillGenerator.nextPrompt(
            mode = current.selectedMode,
            requestedTier = current.selectedTier,
            adaptiveScores = adaptiveScores,
            sequenceIndex = questionSequence++,
        )
        val nowElapsed = SystemClock.elapsedRealtime()
        sprintEndElapsedMs = nowElapsed + durationSec * 1000L
        questionStartElapsedMs = nowElapsed

        arenaFlow.value = current.copy(
            phase = SprintPhase.ACTIVE,
            durationSeconds = durationSec,
            remainingMs = durationSec * 1000L,
            currentPrompt = firstPrompt,
            currentInput = "",
            score = 0,
            streakInSprint = 0,
            attempts = emptyList(),
            feedbackFlash = null,
        )

        timerJob = viewModelScope.launch {
            while (true) {
                val left = sprintEndElapsedMs - SystemClock.elapsedRealtime()
                if (left <= 0L) {
                    arenaFlow.update { it.copy(remainingMs = 0L) }
                    finishSprint()
                    break
                }
                arenaFlow.update { it.copy(remainingMs = left) }
                delay(50L)
            }
        }
    }

    fun onKeypadDigit(token: String) {
        val state = arenaFlow.value
        if (state.phase != SprintPhase.ACTIVE) return
        val prompt = state.currentPrompt ?: return

        val nextInput = when (token) {
            "-" -> if (prompt.allowsNegative && state.currentInput.isEmpty()) "-" else state.currentInput
            "." -> if (prompt.allowsDecimal && !state.currentInput.contains(".")) {
                if (state.currentInput.isEmpty()) "0." else "${state.currentInput}."
            } else {
                state.currentInput
            }
            else -> if (state.currentInput.length < 10) state.currentInput + token else state.currentInput
        }

        arenaFlow.update { it.copy(currentInput = nextInput) }

        val autoSubmit = uiState.value.preferences.autoSubmitExact
        if (autoSubmit && DrillGenerator.isExactAutoSubmitMatch(prompt, nextInput)) {
            recordAttemptAndAdvance(prompt, nextInput, isSkipped = false)
        }
    }

    fun onKeypadBackspace() {
        val state = arenaFlow.value
        if (state.phase != SprintPhase.ACTIVE || state.currentInput.isEmpty()) return
        arenaFlow.update { it.copy(currentInput = it.currentInput.dropLast(1)) }
    }

    fun onKeypadClear() {
        if (arenaFlow.value.phase != SprintPhase.ACTIVE) return
        arenaFlow.update { it.copy(currentInput = "") }
    }

    fun onKeypadSkip() {
        val state = arenaFlow.value
        if (state.phase != SprintPhase.ACTIVE) return
        val prompt = state.currentPrompt ?: return
        recordAttemptAndAdvance(prompt, state.currentInput, isSkipped = true)
    }

    fun onKeypadSubmit() {
        val state = arenaFlow.value
        if (state.phase != SprintPhase.ACTIVE) return
        val prompt = state.currentPrompt ?: return
        if (state.currentInput.isBlank()) return
        recordAttemptAndAdvance(prompt, state.currentInput, isSkipped = false)
    }

    private fun recordAttemptAndAdvance(
        prompt: DrillPrompt,
        rawAnswer: String,
        isSkipped: Boolean,
    ) {
        val nowElapsed = SystemClock.elapsedRealtime()
        val latencyMs = (nowElapsed - questionStartElapsedMs).coerceAtLeast(50L)
        val isCorrect = !isSkipped && DrillGenerator.evaluateAnswer(prompt, rawAnswer)

        val currentBucketScore = adaptiveScores[prompt.bucket] ?: 0
        adaptiveScores[prompt.bucket] = if (isCorrect) {
            (currentBucketScore + 1).coerceAtMost(20)
        } else {
            (currentBucketScore - 1).coerceAtLeast(0)
        }

        val attempt = QuestionAttempt(
            promptId = prompt.id,
            promptText = prompt.promptText,
            expectedAnswer = prompt.expectedAnswer,
            userAnswer = rawAnswer.trim(),
            bucket = prompt.bucket,
            tierLevel = prompt.tierLevel,
            latencyMs = latencyMs,
            isCorrect = isCorrect,
            isSkipped = isSkipped,
        )

        val nextPrompt = DrillGenerator.nextPrompt(
            mode = arenaFlow.value.selectedMode,
            requestedTier = arenaFlow.value.selectedTier,
            adaptiveScores = adaptiveScores,
            sequenceIndex = questionSequence++,
        )
        questionStartElapsedMs = nowElapsed

        arenaFlow.update { prev ->
            prev.copy(
                currentPrompt = nextPrompt,
                currentInput = "",
                score = if (isCorrect) prev.score + 1 else prev.score,
                streakInSprint = if (isCorrect) prev.streakInSprint + 1 else 0,
                attempts = prev.attempts + attempt,
                feedbackFlash = isCorrect,
            )
        }
    }

    fun finishSprint() {
        timerJob?.cancel()
        val state = arenaFlow.value
        if (state.phase != SprintPhase.ACTIVE) return

        val summary = DiagnosticsAnalyzer.buildSummary(
            sessionId = UUID.randomUUID().toString(),
            timestampEpochMs = System.currentTimeMillis(),
            mode = state.selectedMode,
            durationSeconds = state.durationSeconds,
            selectedTier = state.selectedTier,
            attempts = state.attempts,
        )

        arenaFlow.value = state.copy(
            phase = if (state.attempts.isEmpty()) SprintPhase.IDLE else SprintPhase.DEBRIEF,
            lastCompletedSummary = if (state.attempts.isEmpty()) state.lastCompletedSummary else summary,
            currentInput = "",
        )

        if (state.attempts.isNotEmpty()) {
            viewModelScope.launch {
                container.database.sprintSessionDao().upsert(SprintSessionEntity.fromDomain(summary))
                container.preferencesDataStore.updateAdaptiveScores(adaptiveScores)
                runCatching { QuantSprintWidget().updateAll(getApplication()) }
            }
        }
    }

    fun returnToArenaReady() {
        arenaFlow.update {
            it.copy(
                phase = SprintPhase.IDLE,
                remainingMs = it.durationSeconds * 1000L,
                currentInput = "",
            )
        }
    }

    // Fermi Workbench
    fun setActiveFermiTree(tree: FermiTree) {
        fermiFlow.value = FermiEditorState(
            activeTree = tree,
            selectedNodeId = tree.nodes.firstOrNull()?.id,
            evaluation = FermiTreeEvaluator.evaluate(tree),
        )
    }

    fun loadFermiTemplate(kind: FermiTemplateKind) {
        val template = FermiTreeEvaluator.builtInTemplates()
            .firstOrNull { it.templateKind == kind }
            ?: FermiTreeEvaluator.builtInTemplates().first()
        val copy = template.copy(
            id = if (uiState.value.preferences.isProEffective) {
                "tree_${System.currentTimeMillis()}"
            } else {
                "free_active_tree"
            },
            updatedAtEpochMs = System.currentTimeMillis(),
        )
        setActiveFermiTree(copy)
    }

    fun updateFermiHeader(title: String, industry: String, targetUnit: String) {
        val updated = fermiFlow.value.activeTree.copy(
            title = title,
            industry = industry,
            targetUnit = targetUnit,
            updatedAtEpochMs = System.currentTimeMillis(),
        )
        fermiFlow.update {
            it.copy(activeTree = updated, evaluation = FermiTreeEvaluator.evaluate(updated))
        }
    }

    fun selectFermiNode(nodeId: String) {
        fermiFlow.update { it.copy(selectedNodeId = nodeId) }
    }

    fun updateSelectedFermiNode(
        label: String? = null,
        value: Double? = null,
        unit: String? = null,
        operator: FermiOperator? = null,
    ) {
        val current = fermiFlow.value
        val targetId = current.selectedNodeId ?: current.activeTree.nodes.firstOrNull()?.id ?: return
        val updatedNodes = current.activeTree.nodes.map { node ->
            if (node.id != targetId) {
                node
            } else {
                node.copy(
                    label = label ?: node.label,
                    value = value ?: node.value,
                    unit = unit ?: node.unit,
                    operator = operator ?: node.operator,
                )
            }
        }
        val updatedTree = current.activeTree.copy(
            nodes = updatedNodes,
            updatedAtEpochMs = System.currentTimeMillis(),
        )
        fermiFlow.update {
            it.copy(activeTree = updatedTree, evaluation = FermiTreeEvaluator.evaluate(updatedTree))
        }
    }

    fun addFermiNode() {
        val current = fermiFlow.value
        val newNode = FermiNode(
            id = "node_${System.currentTimeMillis()}",
            label = "Conversion Factor",
            value = 0.5,
            unit = "ratio",
            operator = FermiOperator.MULTIPLY,
        )
        val updatedTree = current.activeTree.copy(
            nodes = current.activeTree.nodes + newNode,
            updatedAtEpochMs = System.currentTimeMillis(),
        )
        fermiFlow.value = FermiEditorState(
            activeTree = updatedTree,
            selectedNodeId = newNode.id,
            evaluation = FermiTreeEvaluator.evaluate(updatedTree),
        )
    }

    fun deleteSelectedFermiNode() {
        val current = fermiFlow.value
        if (current.activeTree.nodes.size <= 1) {
            emitMessage("Keep at least 1 anchor factor in the tree.")
            return
        }
        val targetId = current.selectedNodeId ?: return
        val remaining = current.activeTree.nodes.filterNot { it.id == targetId }
        val updatedTree = current.activeTree.copy(
            nodes = remaining,
            updatedAtEpochMs = System.currentTimeMillis(),
        )
        fermiFlow.value = FermiEditorState(
            activeTree = updatedTree,
            selectedNodeId = remaining.firstOrNull()?.id,
            evaluation = FermiTreeEvaluator.evaluate(updatedTree),
        )
    }

    fun saveActiveFermiTree() {
        val isPro = uiState.value.preferences.isProEffective
        val rawTree = fermiFlow.value.activeTree
        val treeToSave = if (isPro) {
            rawTree.copy(updatedAtEpochMs = System.currentTimeMillis())
        } else {
            rawTree.copy(id = "free_active_tree", updatedAtEpochMs = System.currentTimeMillis())
        }
        viewModelScope.launch {
            container.database.fermiTreeDao().upsert(FermiTreeEntity.fromDomain(treeToSave))
            setActiveFermiTree(treeToSave)
            emitMessage(
                if (isPro) "Saved Fermi workbook '${treeToSave.title}'." else "Saved Free workbook.",
            )
        }
    }

    // Lab & AI Coach
    fun updateLabIndustry(query: String) {
        labFlow.update { it.copy(industryQuery = query) }
    }

    fun generateAiCasePrompt() {
        val query = labFlow.value.industryQuery
        val isPro = uiState.value.preferences.isProEffective
        labFlow.update { it.copy(isGeneratingCase = true) }
        viewModelScope.launch {
            val result = container.aiCoachRepository.generateIndustryCase(query, isPro)
            labFlow.update { it.copy(isGeneratingCase = false, generatedCase = result) }
        }
    }

    fun loadGeneratedCaseIntoFermi() {
        val spec = labFlow.value.generatedCase ?: return
        val tree = container.aiCoachRepository.toFermiTree(spec)
        setActiveFermiTree(tree)
        activeTabFlow.value = WorkspaceTab.FERMI
        emitMessage("Loaded '${tree.title}' into Fermi Workbench.")
    }

    fun diagnoseBottlenecks() {
        val isPro = uiState.value.preferences.isProEffective
        val sessions = uiState.value.sessions
        labFlow.update { it.copy(isDiagnosing = true) }
        viewModelScope.launch {
            val advice = container.aiCoachRepository.diagnoseBottlenecks(sessions, isPro)
            labFlow.update { it.copy(isDiagnosing = false, diagnosticAdvice = advice) }
        }
    }

    // Exports & Portability
    fun exportLatestSummaryText() {
        val summary = arenaFlow.value.lastCompletedSummary ?: uiState.value.sessions.firstOrNull()
        if (summary == null) {
            emitMessage("Complete a sprint first to export its summary.")
            return
        }
        val text = ExportFormatter.formatPlainTextSummary(summary)
        viewModelScope.launch {
            _effects.emit(UiEffect.ShareText(text, "QuantSprint Drill Summary"))
        }
    }

    fun exportSessionsCsv() {
        val sessions = uiState.value.sessions.ifEmpty {
            listOfNotNull(arenaFlow.value.lastCompletedSummary)
        }
        if (sessions.isEmpty()) {
            emitMessage("Complete a sprint first to export CSV telemetry.")
            return
        }
        val csv = ExportFormatter.formatSessionsCsv(sessions)
        viewModelScope.launch {
            val uri = PdfReadinessExporter.exportFileAndUri(
                context = getApplication(),
                fileName = "quantsprint_sessions.csv",
                content = csv,
            )
            _effects.emit(UiEffect.ShareFile(uri, "text/csv", "Export QuantSprint CSV"))
        }
    }

    fun exportProPdfReport() {
        if (!uiState.value.preferences.isProEffective) {
            emitMessage("PDF Readiness Report requires QuantSprint Pro (enable Pro Preview in Settings).")
            return
        }
        val state = uiState.value
        viewModelScope.launch {
            val uri = PdfReadinessExporter.exportPdfReportUri(
                context = getApplication(),
                sessions = state.sessions,
                trees = state.savedTrees,
                streakDays = state.dailyStreakDays,
            )
            _effects.emit(UiEffect.ShareFile(uri, "application/pdf", "Share QuantSprint Readiness PDF"))
        }
    }

    fun exportProAnkiPack() {
        if (!uiState.value.preferences.isProEffective) {
            emitMessage("Anki Drill Pack export requires QuantSprint Pro.")
            return
        }
        val attempts = uiState.value.sessions.flatMap { it.attempts }
        if (attempts.isEmpty()) {
            emitMessage("Complete at least one sprint to generate an Anki drill pack.")
            return
        }
        val tsv = ExportFormatter.formatAnkiDrillPackTsv(attempts)
        viewModelScope.launch {
            val uri = PdfReadinessExporter.exportFileAndUri(
                context = getApplication(),
                fileName = "quantsprint_anki_pack.tsv",
                content = tsv,
            )
            _effects.emit(UiEffect.ShareFile(uri, "text/tab-separated-values", "Export Anki Drill Pack"))
        }
    }

    fun exportJsonBackup() {
        val state = uiState.value
        val bundle = QuantSprintExportBundle(
            exportedAtEpochMs = System.currentTimeMillis(),
            sessions = state.sessions.take(ExportSanitizer.MAX_IMPORT_ITEMS),
            fermiTrees = state.savedTrees.take(ExportSanitizer.MAX_IMPORT_ITEMS),
        )
        val payload = ExportSanitizer.serializeBundle(bundle)
        viewModelScope.launch {
            val uri = PdfReadinessExporter.exportFileAndUri(
                context = getApplication(),
                fileName = "quantsprint_backup.json",
                content = payload,
            )
            _effects.emit(UiEffect.ShareFile(uri, "application/json", "Export QuantSprint JSON Backup"))
        }
    }

    fun importJsonBackupFromUri(uri: Uri) {
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    val app = getApplication<Application>()
                    val raw = app.contentResolver.openInputStream(uri)?.use { stream ->
                        val buffer = java.io.ByteArrayOutputStream()
                        val chunk = ByteArray(8192)
                        var total = 0
                        while (true) {
                            val read = stream.read(chunk)
                            if (read <= 0) break
                            total += read
                            require(total <= ExportSanitizer.MAX_IMPORT_BYTES) {
                                "Backup exceeds 512 KB safety limit."
                            }
                            buffer.write(chunk, 0, read)
                        }
                        buffer.toString(Charsets.UTF_8.name())
                    }.orEmpty()
                    ExportSanitizer.parseAndValidateBundle(raw).getOrThrow()
                }
            }
            result.onSuccess { bundle ->
                container.database.sprintSessionDao().upsertAll(
                    bundle.sessions.map { SprintSessionEntity.fromDomain(it) },
                )
                container.database.fermiTreeDao().upsertAll(
                    bundle.fermiTrees.map { FermiTreeEntity.fromDomain(it) },
                )
                emitMessage(
                    "Imported ${bundle.sessions.size} sprints & ${bundle.fermiTrees.size} Fermi trees.",
                )
            }.onFailure { err ->
                emitMessage("Import failed: ${err.localizedMessage ?: "invalid file"}")
            }
        }
    }

    // Settings, Billing & Cloud Sync
    fun setProPreviewEnabled(enabled: Boolean) {
        viewModelScope.launch {
            container.preferencesDataStore.setProPreviewEnabled(enabled)
            emitMessage(if (enabled) "QA Pro Preview enabled." else "Switched back to Free tier.")
        }
    }

    fun launchBillingPlan(activity: Activity?, productId: String) {
        if (activity == null) return
        container.billingManager.launchPurchase(activity, productId)
    }

    fun restorePurchases() {
        container.billingManager.restorePurchases()
    }

    fun signInWithGoogle(activityContext: Context) {
        viewModelScope.launch {
            container.cloudSyncRepository.signInWithGoogle(activityContext)
        }
    }

    fun syncCloudNow() {
        val isPro = uiState.value.preferences.isProEffective
        viewModelScope.launch {
            container.cloudSyncRepository.syncNow(isPro)
        }
    }

    fun signOutCloud() {
        container.cloudSyncRepository.signOut()
    }

    fun setAutoSubmitExact(enabled: Boolean) {
        viewModelScope.launch { container.preferencesDataStore.setAutoSubmitExact(enabled) }
    }

    fun setHapticsEnabled(enabled: Boolean) {
        viewModelScope.launch { container.preferencesDataStore.setHapticsEnabled(enabled) }
    }

    fun setDynamicColorEnabled(enabled: Boolean) {
        viewModelScope.launch { container.preferencesDataStore.setDynamicColorEnabled(enabled) }
    }

    fun setThemePreference(theme: ThemePreference) {
        viewModelScope.launch { container.preferencesDataStore.setThemePreference(theme) }
    }

    fun openPrivacyPolicy() {
        viewModelScope.launch {
            _effects.emit(UiEffect.OpenUrl(BuildConfig.PRIVACY_POLICY_URL))
        }
    }

    private fun emitMessage(message: String) {
        viewModelScope.launch {
            _effects.emit(UiEffect.ShowMessage(message))
        }
    }

    override fun onCleared() {
        timerJob?.cancel()
        super.onCleared()
    }

    private data class BaseSnapshot(
        val prefs: UserPreferences,
        val billing: BillingUiState,
        val sync: CloudSyncState,
        val sessions: List<SprintSummary>,
        val trees: List<FermiTree>,
    )
}
