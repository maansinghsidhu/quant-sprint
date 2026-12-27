package com.northfield.quantsprint.ui

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.northfield.quantsprint.data.local.ThemePreference
import com.northfield.quantsprint.data.local.UserPreferences
import com.northfield.quantsprint.domain.engine.DrillGenerator
import com.northfield.quantsprint.domain.engine.FermiTreeEvaluator
import com.northfield.quantsprint.domain.model.DifficultyTier
import com.northfield.quantsprint.domain.model.DrillMode
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class QuantSprintUiTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun coldStartArenaSprintAndProPreviewNavigationRenderCleanly() {
        composeRule.setContent {
            var state by remember {
                mutableStateOf(
                    QuantSprintUiState(
                        savedTrees = FermiTreeEvaluator.builtInTemplates(),
                    ),
                )
            }
            val snackbar = remember { SnackbarHostState() }

            QuantSprintRoot(
                state = state,
                snackbarHostState = snackbar,
                onSelectTab = { tab -> state = state.copy(activeTab = tab) },
                onSelectMode = { mode ->
                    state = state.copy(arena = state.arena.copy(selectedMode = mode))
                },
                onSelectDuration = { sec ->
                    state = state.copy(arena = state.arena.copy(durationSeconds = sec))
                },
                onSelectTier = { tier ->
                    state = state.copy(arena = state.arena.copy(selectedTier = tier))
                },
                onStartSprint = {
                    val prompt = DrillGenerator.nextPrompt(DrillMode.ZETAMAC, DifficultyTier.STANDARD)
                    state = state.copy(
                        arena = state.arena.copy(
                            phase = SprintPhase.ACTIVE,
                            currentPrompt = prompt,
                        ),
                    )
                },
                onDigit = { digit ->
                    state = state.copy(
                        arena = state.arena.copy(currentInput = state.arena.currentInput + digit),
                    )
                },
                onBackspace = {
                    state = state.copy(
                        arena = state.arena.copy(currentInput = state.arena.currentInput.dropLast(1)),
                    )
                },
                onClear = { state = state.copy(arena = state.arena.copy(currentInput = "")) },
                onSkip = {},
                onSubmit = {},
                onEndSprint = {
                    state = state.copy(arena = state.arena.copy(phase = SprintPhase.IDLE))
                },
                onRunAgain = {
                    state = state.copy(arena = state.arena.copy(phase = SprintPhase.IDLE))
                },
                onExportCsv = {},
                onShareSummary = {},
                onSelectFermiTree = {},
                onLoadFermiTemplate = {},
                onUpdateFermiHeader = { _, _, _ -> },
                onSelectFermiNode = {},
                onUpdateFermiNode = { _, _, _, _ -> },
                onAddFermiNode = {},
                onDeleteFermiNode = {},
                onSaveFermiTree = {},
                onUpdateLabIndustry = {},
                onGenerateCase = {},
                onLoadIntoFermi = {},
                onDiagnoseSpeed = {},
                onExportPdf = {},
                onExportAnki = {},
                onExportJson = {},
                onImportJson = {},
                onLaunchBillingPlan = { _, _ -> },
                onRestorePurchases = {},
                onToggleProPreview = { enabled ->
                    state = state.copy(
                        preferences = UserPreferences(
                            proPreviewEnabled = enabled,
                            themePreference = if (enabled) ThemePreference.DARK else ThemePreference.LIGHT,
                        ),
                    )
                },
                onSignInGoogle = {},
                onSyncNow = {},
                onSignOut = {},
                onToggleAutoSubmit = {},
                onToggleHaptics = {},
                onToggleDynamicColor = {},
                onSelectTheme = {},
                onOpenPrivacyPolicy = {},
            )
        }

        composeRule.onNodeWithTag("btn_start_sprint").performScrollTo().assertIsDisplayed().performClick()
        composeRule.onNodeWithTag("sprint_prompt").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("key_1").assertIsDisplayed().performClick()
        composeRule.onNodeWithTag("btn_end_sprint").performClick()

        composeRule.onNodeWithTag("nav_fermi").performClick()
        composeRule.onNodeWithTag("fermi_final_estimate").performScrollTo().assertIsDisplayed()

        composeRule.onNodeWithTag("nav_settings").performClick()
        composeRule.onNodeWithTag("pro_preview_switch").performScrollTo().performClick()
        composeRule.onNodeWithTag("pro_status_badge").performScrollTo().assertIsDisplayed()
    }
}
