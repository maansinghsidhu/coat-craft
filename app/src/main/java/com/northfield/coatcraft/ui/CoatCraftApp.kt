@file:OptIn(ExperimentalComposeUiApi::class)

package com.northfield.coatcraft.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.northfield.coatcraft.R
import com.northfield.coatcraft.domain.model.AppTier
import com.northfield.coatcraft.ui.screens.AiSchemeSheet
import com.northfield.coatcraft.ui.screens.ArmyBacklogScreen
import com.northfield.coatcraft.ui.screens.BenchSettingsSheet
import com.northfield.coatcraft.ui.screens.PaintMatchSheet
import com.northfield.coatcraft.ui.screens.PaintMatrixScreen
import com.northfield.coatcraft.ui.screens.PaywallSheet
import com.northfield.coatcraft.ui.screens.RecipeDrawerScreen
import com.northfield.coatcraft.ui.theme.CoatCraftTheme
import com.northfield.coatcraft.ui.theme.MonoMetricStyle

@Composable
fun CoatCraftApp(
    viewModel: CoatCraftViewModel,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.snackbarMessage) {
        val msg = state.snackbarMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearSnackbar()
        }
    }

    CoatCraftTheme(dynamicColor = state.settings.dynamicColorEnabled) {
        Scaffold(
            modifier = Modifier
                .fillMaxSize()
                .semantics { testTagsAsResourceId = true },
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                WorkbenchTopBar(
                    state = state,
                    onSelectMode = viewModel::setMode,
                    onOpenPaywall = viewModel::openPaywall,
                    onOpenSettings = viewModel::openSettings,
                )
            },
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .navigationBarsPadding(),
            ) {
                when (state.mode) {
                    WorkbenchMode.MATRIX -> PaintMatrixScreen(
                        state = state,
                        onSearchChange = viewModel::setSearchQuery,
                        onBrandSelect = viewModel::setBrandFilter,
                        onToggleOwnedOnly = viewModel::toggleOwnedOnlyFilter,
                        onToggleShoppingList = viewModel::toggleShoppingListFilter,
                        onResetFilters = viewModel::resetFilters,
                        onOpenPaintMatch = { paint -> viewModel.openPaintMatchSheet(paint.id) },
                        onCycleStock = viewModel::cyclePaintStock,
                        onAddCustomPaint = viewModel::addCustomPaint,
                    )
                    WorkbenchMode.RECIPES -> RecipeDrawerScreen(
                        state = state,
                        onSelectRecipe = viewModel::selectRecipe,
                        onSelectStep = viewModel::selectRecipeStep,
                        onCreateRecipe = viewModel::createRecipe,
                        onAddStep = viewModel::addStepToActiveRecipe,
                        onMoveStep = viewModel::moveRecipeStep,
                        onDeleteRecipe = viewModel::deleteActiveRecipe,
                        onOpenAi = viewModel::openAiSheet,
                        onExportShoppingList = viewModel::exportShoppingList,
                        onExportCsv = viewModel::exportInventoryCsv,
                    )
                    WorkbenchMode.ARMY -> ArmyBacklogScreen(
                        state = state,
                        onAddSquad = viewModel::addSquad,
                        onAdjustStage = viewModel::adjustSquadStage,
                        onDeleteSquad = viewModel::deleteSquad,
                        onExportPdf = viewModel::exportArmyGuidePdf,
                        onExportZip = viewModel::exportBackupZip,
                    )
                }
            }
        }

        val selectedPaint = state.selectedPaint
        if (selectedPaint != null) {
            PaintMatchSheet(
                paint = selectedPaint,
                state = state,
                onDismiss = viewModel::closePaintMatchSheet,
                onSetStock = viewModel::setPaintStock,
                onApplyCalibration = viewModel::applyCalibratedHex,
                onResetCalibration = viewModel::resetCalibratedHex,
                onToggleOwnedOnly = viewModel::toggleOwnedEquivalentsOnly,
                onSelectComparison = viewModel::selectComparisonPaint,
            )
        }

        if (state.showAiSheet) {
            AiSchemeSheet(
                state = state,
                onDismiss = viewModel::closeAiSheet,
                onRunAi = viewModel::runAiAdvisor,
                onApplySuggestion = viewModel::applyAiSuggestion,
            )
        }

        if (state.showPaywall) {
            PaywallSheet(
                state = state,
                onDismiss = viewModel::closePaywall,
                onPurchase = viewModel::purchasePlan,
                onRestore = viewModel::restorePurchases,
                onToggleDebugPro = viewModel::setDebugProPreview,
            )
        }

        if (state.showSettings) {
            BenchSettingsSheet(
                state = state,
                onDismiss = viewModel::closeSettings,
                onToggleDynamicColor = viewModel::setDynamicColorEnabled,
                onToggleDebugPro = viewModel::setDebugProPreview,
                onSignInGoogle = viewModel::signInWithGoogle,
                onSyncNow = viewModel::syncNow,
                onSignOut = viewModel::signOut,
                onImportCsv = viewModel::importCsvText,
            )
        }
    }
}

@Composable
private fun WorkbenchTopBar(
    state: CoatCraftUiState,
    onSelectMode: (WorkbenchMode) -> Unit,
    onOpenPaywall: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
        modifier = Modifier.fillMaxWidth().statusBarsPadding(),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.bench_title),
                        style = MaterialTheme.typography.titleLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = stringResource(R.string.bench_subtitle, state.ownedPotCount, state.wishlistPotCount),
                        style = MonoMetricStyle,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        onClick = onOpenPaywall,
                        shape = RoundedCornerShape(10.dp),
                        color = if (state.tier == AppTier.PRO) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.primaryContainer
                        },
                        modifier = Modifier.testTag("btn_open_paywall"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Filled.WorkspacePremium,
                                contentDescription = null,
                                tint = if (state.tier == AppTier.PRO) {
                                    MaterialTheme.colorScheme.onPrimary
                                } else {
                                    MaterialTheme.colorScheme.onPrimaryContainer
                                },
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (state.tier == AppTier.PRO) {
                                    stringResource(R.string.badge_pro_active)
                                } else {
                                    stringResource(R.string.action_upgrade_pro)
                                },
                                style = MaterialTheme.typography.labelLarge,
                                color = if (state.tier == AppTier.PRO) {
                                    MaterialTheme.colorScheme.onPrimary
                                } else {
                                    MaterialTheme.colorScheme.onPrimaryContainer
                                },
                            )
                        }
                    }

                    IconButton(
                        onClick = onOpenSettings,
                        modifier = Modifier.testTag("btn_open_settings"),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Settings,
                            contentDescription = stringResource(R.string.action_settings),
                        )
                    }
                }
            }

            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                val modes = listOf(
                    Triple(WorkbenchMode.MATRIX, R.string.mode_matrix, Icons.Filled.GridView),
                    Triple(WorkbenchMode.RECIPES, R.string.mode_recipes, Icons.Filled.Layers),
                    Triple(WorkbenchMode.ARMY, R.string.mode_army, Icons.Filled.Shield),
                )
                modes.forEachIndexed { idx, (mode, labelRes, icon) ->
                    SegmentedButton(
                        selected = state.mode == mode,
                        onClick = { onSelectMode(mode) },
                        shape = SegmentedButtonDefaults.itemShape(index = idx, count = modes.size),
                        icon = { Icon(icon, contentDescription = null) },
                        modifier = Modifier.testTag("tab_${mode.name.lowercase()}"),
                    ) {
                        Text(
                            text = stringResource(labelRes),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}
