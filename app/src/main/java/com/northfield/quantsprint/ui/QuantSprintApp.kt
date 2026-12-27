package com.northfield.quantsprint.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountTree
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.Insights
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import com.northfield.quantsprint.R
import com.northfield.quantsprint.domain.engine.FermiOperator
import com.northfield.quantsprint.domain.engine.FermiTemplateKind
import com.northfield.quantsprint.domain.engine.FermiTree
import com.northfield.quantsprint.domain.model.DifficultyTier
import com.northfield.quantsprint.domain.model.DrillMode
import com.northfield.quantsprint.ui.arena.ArenaScreen
import com.northfield.quantsprint.ui.fermi.FermiScreen
import com.northfield.quantsprint.ui.lab.LabScreen
import com.northfield.quantsprint.ui.settings.SettingsScreen
import com.northfield.quantsprint.ui.theme.QuantSprintTheme

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun QuantSprintRoot(
    state: QuantSprintUiState,
    snackbarHostState: SnackbarHostState,
    onSelectTab: (WorkspaceTab) -> Unit,
    onSelectMode: (DrillMode) -> Unit,
    onSelectDuration: (Int) -> Unit,
    onSelectTier: (DifficultyTier) -> Unit,
    onStartSprint: () -> Unit,
    onDigit: (String) -> Unit,
    onBackspace: () -> Unit,
    onClear: () -> Unit,
    onSkip: () -> Unit,
    onSubmit: () -> Unit,
    onEndSprint: () -> Unit,
    onRunAgain: () -> Unit,
    onExportCsv: () -> Unit,
    onShareSummary: () -> Unit,
    onSelectFermiTree: (FermiTree) -> Unit,
    onLoadFermiTemplate: (FermiTemplateKind) -> Unit,
    onUpdateFermiHeader: (String, String, String) -> Unit,
    onSelectFermiNode: (String) -> Unit,
    onUpdateFermiNode: (String?, Double?, String?, FermiOperator?) -> Unit,
    onAddFermiNode: () -> Unit,
    onDeleteFermiNode: () -> Unit,
    onSaveFermiTree: () -> Unit,
    onUpdateLabIndustry: (String) -> Unit,
    onGenerateCase: () -> Unit,
    onLoadIntoFermi: () -> Unit,
    onDiagnoseSpeed: () -> Unit,
    onExportPdf: () -> Unit,
    onExportAnki: () -> Unit,
    onExportJson: () -> Unit,
    onImportJson: () -> Unit,
    onLaunchBillingPlan: (android.app.Activity?, String) -> Unit,
    onRestorePurchases: () -> Unit,
    onToggleProPreview: (Boolean) -> Unit,
    onSignInGoogle: (android.content.Context) -> Unit,
    onSyncNow: () -> Unit,
    onSignOut: () -> Unit,
    onToggleAutoSubmit: (Boolean) -> Unit,
    onToggleHaptics: (Boolean) -> Unit,
    onToggleDynamicColor: (Boolean) -> Unit,
    onSelectTheme: (com.northfield.quantsprint.data.local.ThemePreference) -> Unit,
    onOpenPrivacyPolicy: () -> Unit,
) {
    QuantSprintTheme(
        themePreference = state.preferences.themePreference,
        dynamicColorEnabled = state.preferences.dynamicColorEnabled,
    ) {
        val showBottomNav = state.arena.phase != SprintPhase.ACTIVE

        Scaffold(
            modifier = Modifier
                .fillMaxSize()
                .semantics { testTagsAsResourceId = true },
            contentWindowInsets = WindowInsets.safeDrawing,
            containerColor = MaterialTheme.colorScheme.background,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (showBottomNav) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                    ) {
                        NavigationBarItem(
                            selected = state.activeTab == WorkspaceTab.ARENA,
                            onClick = { onSelectTab(WorkspaceTab.ARENA) },
                            icon = { Icon(Icons.Outlined.Bolt, contentDescription = null) },
                            label = { Text(stringResource(R.string.nav_arena)) },
                            modifier = Modifier.testTag("nav_arena"),
                        )
                        NavigationBarItem(
                            selected = state.activeTab == WorkspaceTab.FERMI,
                            onClick = { onSelectTab(WorkspaceTab.FERMI) },
                            icon = { Icon(Icons.Outlined.AccountTree, contentDescription = null) },
                            label = { Text(stringResource(R.string.nav_fermi)) },
                            modifier = Modifier.testTag("nav_fermi"),
                        )
                        NavigationBarItem(
                            selected = state.activeTab == WorkspaceTab.LAB,
                            onClick = { onSelectTab(WorkspaceTab.LAB) },
                            icon = { Icon(Icons.Outlined.Insights, contentDescription = null) },
                            label = { Text(stringResource(R.string.nav_lab)) },
                            modifier = Modifier.testTag("nav_lab"),
                        )
                        NavigationBarItem(
                            selected = state.activeTab == WorkspaceTab.SETTINGS,
                            onClick = { onSelectTab(WorkspaceTab.SETTINGS) },
                            icon = { Icon(Icons.Outlined.Tune, contentDescription = null) },
                            label = { Text(stringResource(R.string.nav_settings)) },
                            modifier = Modifier.testTag("nav_settings"),
                        )
                    }
                }
            },
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                when (state.activeTab) {
                    WorkspaceTab.ARENA -> ArenaScreen(
                        arena = state.arena,
                        hapticsEnabled = state.preferences.hapticsEnabled,
                        dailyStreakDays = state.dailyStreakDays,
                        best60sScore = state.best60sScore,
                        recentSessions = state.sessions,
                        onSelectMode = onSelectMode,
                        onSelectDuration = onSelectDuration,
                        onSelectTier = onSelectTier,
                        onStartSprint = onStartSprint,
                        onDigit = onDigit,
                        onBackspace = onBackspace,
                        onClear = onClear,
                        onSkip = onSkip,
                        onSubmit = onSubmit,
                        onEndSprint = onEndSprint,
                        onRunAgain = onRunAgain,
                        onExportCsv = onExportCsv,
                        onShareSummary = onShareSummary,
                        onOpenLab = { onSelectTab(WorkspaceTab.LAB) },
                    )
                    WorkspaceTab.FERMI -> FermiScreen(
                        fermi = state.fermi,
                        savedTrees = state.savedTrees,
                        isPro = state.preferences.isProEffective,
                        onSelectTree = onSelectFermiTree,
                        onLoadTemplate = onLoadFermiTemplate,
                        onUpdateHeader = onUpdateFermiHeader,
                        onSelectNode = onSelectFermiNode,
                        onUpdateNode = onUpdateFermiNode,
                        onAddNode = onAddFermiNode,
                        onDeleteNode = onDeleteFermiNode,
                        onSaveTree = onSaveFermiTree,
                    )
                    WorkspaceTab.LAB -> LabScreen(
                        lab = state.lab,
                        heatmapCells = state.heatmapCells,
                        isPro = state.preferences.isProEffective,
                        onUpdateIndustry = onUpdateLabIndustry,
                        onGenerateCase = onGenerateCase,
                        onLoadIntoFermi = onLoadIntoFermi,
                        onDiagnoseSpeed = onDiagnoseSpeed,
                        onExportCsv = onExportCsv,
                        onExportPdf = onExportPdf,
                        onExportAnki = onExportAnki,
                        onExportJson = onExportJson,
                        onImportJson = onImportJson,
                    )
                    WorkspaceTab.SETTINGS -> SettingsScreen(
                        preferences = state.preferences,
                        billing = state.billing,
                        cloudSync = state.cloudSync,
                        onLaunchBillingPlan = onLaunchBillingPlan,
                        onRestorePurchases = onRestorePurchases,
                        onToggleProPreview = onToggleProPreview,
                        onSignInGoogle = onSignInGoogle,
                        onSyncNow = onSyncNow,
                        onSignOut = onSignOut,
                        onToggleAutoSubmit = onToggleAutoSubmit,
                        onToggleHaptics = onToggleHaptics,
                        onToggleDynamicColor = onToggleDynamicColor,
                        onSelectTheme = onSelectTheme,
                        onOpenPrivacyPolicy = onOpenPrivacyPolicy,
                    )
                }
            }
        }
    }
}
