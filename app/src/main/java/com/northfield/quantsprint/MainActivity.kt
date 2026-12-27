package com.northfield.quantsprint

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.northfield.quantsprint.data.QuantSprintApplication
import com.northfield.quantsprint.ui.MainViewModel
import com.northfield.quantsprint.ui.QuantSprintRoot
import com.northfield.quantsprint.ui.UiEffect

class MainActivity : ComponentActivity() {
    private val viewModel: MainViewModel by viewModels()

    private val importBackupLauncher = registerForActivityResult(
        ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            viewModel.importJsonBackupFromUri(uri)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        if (savedInstanceState == null) {
            viewModel.handleLaunchAction(intent?.action)
        }

        setContent {
            val state by viewModel.uiState.collectAsStateWithLifecycle()
            val snackbarHostState = remember { SnackbarHostState() }

            LaunchedEffect(Unit) {
                viewModel.effects.collect { effect ->
                    when (effect) {
                        is UiEffect.ShowMessage -> {
                            snackbarHostState.showSnackbar(effect.message)
                        }
                        is UiEffect.ShareFile -> {
                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                type = effect.mimeType
                                putExtra(Intent.EXTRA_STREAM, effect.uri)
                                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                            }
                            startActivity(Intent.createChooser(shareIntent, effect.chooserTitle))
                        }
                        is UiEffect.ShareText -> {
                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_SUBJECT, effect.subject)
                                putExtra(Intent.EXTRA_TEXT, effect.text)
                            }
                            startActivity(Intent.createChooser(shareIntent, effect.subject))
                        }
                        is UiEffect.OpenUrl -> {
                            runCatching {
                                startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(effect.url)))
                            }
                        }
                    }
                }
            }

            QuantSprintRoot(
                state = state,
                snackbarHostState = snackbarHostState,
                onSelectTab = viewModel::selectTab,
                onSelectMode = viewModel::selectMode,
                onSelectDuration = viewModel::selectDuration,
                onSelectTier = viewModel::selectTier,
                onStartSprint = { viewModel.startSprint() },
                onDigit = viewModel::onKeypadDigit,
                onBackspace = viewModel::onKeypadBackspace,
                onClear = viewModel::onKeypadClear,
                onSkip = viewModel::onKeypadSkip,
                onSubmit = viewModel::onKeypadSubmit,
                onEndSprint = viewModel::finishSprint,
                onRunAgain = viewModel::returnToArenaReady,
                onExportCsv = viewModel::exportSessionsCsv,
                onShareSummary = viewModel::exportLatestSummaryText,
                onSelectFermiTree = viewModel::setActiveFermiTree,
                onLoadFermiTemplate = viewModel::loadFermiTemplate,
                onUpdateFermiHeader = viewModel::updateFermiHeader,
                onSelectFermiNode = viewModel::selectFermiNode,
                onUpdateFermiNode = viewModel::updateSelectedFermiNode,
                onAddFermiNode = viewModel::addFermiNode,
                onDeleteFermiNode = viewModel::deleteSelectedFermiNode,
                onSaveFermiTree = viewModel::saveActiveFermiTree,
                onUpdateLabIndustry = viewModel::updateLabIndustry,
                onGenerateCase = viewModel::generateAiCasePrompt,
                onLoadIntoFermi = viewModel::loadGeneratedCaseIntoFermi,
                onDiagnoseSpeed = viewModel::diagnoseBottlenecks,
                onExportPdf = viewModel::exportProPdfReport,
                onExportAnki = viewModel::exportProAnkiPack,
                onExportJson = viewModel::exportJsonBackup,
                onImportJson = {
                    importBackupLauncher.launch(arrayOf("application/json", "*/*"))
                },
                onLaunchBillingPlan = viewModel::launchBillingPlan,
                onRestorePurchases = viewModel::restorePurchases,
                onToggleProPreview = viewModel::setProPreviewEnabled,
                onSignInGoogle = viewModel::signInWithGoogle,
                onSyncNow = viewModel::syncCloudNow,
                onSignOut = viewModel::signOutCloud,
                onToggleAutoSubmit = viewModel::setAutoSubmitExact,
                onToggleHaptics = viewModel::setHapticsEnabled,
                onToggleDynamicColor = viewModel::setDynamicColorEnabled,
                onSelectTheme = viewModel::setThemePreference,
                onOpenPrivacyPolicy = viewModel::openPrivacyPolicy,
            )
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        viewModel.handleLaunchAction(intent.action)
    }

    override fun onResume() {
        super.onResume()
        val app = application as? QuantSprintApplication
        app?.container?.billingManager?.reconcilePurchases()
        app?.container?.cloudSyncRepository?.refreshAuthState()
    }

    companion object {
        const val ACTION_START_SPRINT = "com.northfield.quantsprint.ACTION_START_SPRINT"
        const val ACTION_OPEN_FERMI = "com.northfield.quantsprint.ACTION_OPEN_FERMI"
    }
}
