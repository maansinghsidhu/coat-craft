package com.northfield.coatcraft.ui

import android.app.Activity
import android.app.Application
import android.graphics.Bitmap
import androidx.glance.appwidget.updateAll
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.northfield.coatcraft.BuildConfig
import com.northfield.coatcraft.CoatCraftApplication
import com.northfield.coatcraft.data.ai.AiSchemeSuggestion
import com.northfield.coatcraft.data.billing.BillingState
import com.northfield.coatcraft.data.export.CoatCraftExporters
import com.northfield.coatcraft.data.preferences.BenchSettings
import com.northfield.coatcraft.domain.color.ColorSpaceMath
import com.northfield.coatcraft.domain.engine.ArmyRollupEngine
import com.northfield.coatcraft.domain.engine.ArmySummaryMetrics
import com.northfield.coatcraft.domain.engine.PaintMatcherEngine
import com.northfield.coatcraft.domain.engine.RecipeDagEngine
import com.northfield.coatcraft.domain.model.AppTier
import com.northfield.coatcraft.domain.model.ArmySquad
import com.northfield.coatcraft.domain.model.CoatStage
import com.northfield.coatcraft.domain.model.ColorMatchResult
import com.northfield.coatcraft.domain.model.PaintBrand
import com.northfield.coatcraft.domain.model.PaintFinish
import com.northfield.coatcraft.domain.model.PaintItem
import com.northfield.coatcraft.domain.model.PaintRecipe
import com.northfield.coatcraft.domain.model.PotStockState
import com.northfield.coatcraft.domain.model.RecipeStep
import com.northfield.coatcraft.widget.CoatCraftBacklogWidget
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

enum class WorkbenchMode {
    MATRIX,
    RECIPES,
    ARMY,
}

data class CoatCraftUiState(
    val mode: WorkbenchMode = WorkbenchMode.MATRIX,
    val paints: List<PaintItem> = emptyList(),
    val filteredPaints: List<PaintItem> = emptyList(),
    val recipes: List<PaintRecipe> = emptyList(),
    val selectedRecipeId: String? = null,
    val selectedStepIndex: Int = 0,
    val squads: List<ArmySquad> = emptyList(),
    val armySummary: ArmySummaryMetrics = ArmyRollupEngine.summarize(emptyList()),
    val searchQuery: String = "",
    val brandFilter: PaintBrand? = null,
    val ownedOnlyFilter: Boolean = false,
    val shoppingListFilter: Boolean = false,
    val selectedPaintId: String? = null,
    val comparisonPaintId: String? = null,
    val ownedEquivalentsOnly: Boolean = false,
    val selectedPaintMatches: List<ColorMatchResult> = emptyList(),
    val settings: BenchSettings = BenchSettings(),
    val billingState: BillingState = BillingState(),
    val tier: AppTier = AppTier.FREE,
    val showPaywall: Boolean = false,
    val showSettings: Boolean = false,
    val showAiSheet: Boolean = false,
    val aiLoading: Boolean = false,
    val aiSuggestion: AiSchemeSuggestion? = null,
    val snackbarMessage: String? = null,
    val ownedPotCount: Int = 0,
    val wishlistPotCount: Int = 0,
) {
    val selectedPaint: PaintItem?
        get() = paints.firstOrNull { it.id == selectedPaintId }

    val comparisonMatch: ColorMatchResult?
        get() = selectedPaintMatches.firstOrNull { it.paint.id == comparisonPaintId }
            ?: selectedPaintMatches.firstOrNull()

    val activeRecipe: PaintRecipe?
        get() = recipes.firstOrNull { it.id == selectedRecipeId } ?: recipes.firstOrNull()
}

private data class WorkbenchFilterParams(
    val mode: WorkbenchMode,
    val searchQuery: String,
    val brandFilter: PaintBrand?,
    val ownedOnlyFilter: Boolean,
    val shoppingListFilter: Boolean,
    val selectedPaintId: String?,
    val comparisonPaintId: String?,
    val ownedEquivalentsOnly: Boolean,
    val selectedRecipeId: String?,
    val selectedStepIndex: Int,
)

private data class ModalParams(
    val showPaywall: Boolean,
    val showSettings: Boolean,
    val showAiSheet: Boolean,
    val aiLoading: Boolean,
    val aiSuggestion: AiSchemeSuggestion?,
    val snackbarMessage: String?,
    val debugProOverride: Boolean? = null,
)

class CoatCraftViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as CoatCraftApplication
    private val repository = app.repository
    private val billingManager = app.billingManager
    private val aiAdvisor = app.aiAdvisor
    private val cloudSync = app.cloudSync

    private val filterState = MutableStateFlow(
        WorkbenchFilterParams(
            mode = WorkbenchMode.MATRIX,
            searchQuery = "",
            brandFilter = null,
            ownedOnlyFilter = false,
            shoppingListFilter = false,
            selectedPaintId = null,
            comparisonPaintId = null,
            ownedEquivalentsOnly = false,
            selectedRecipeId = null,
            selectedStepIndex = 0,
        ),
    )

    private val modalState = MutableStateFlow(
        ModalParams(
            showPaywall = false,
            showSettings = false,
            showAiSheet = false,
            aiLoading = false,
            aiSuggestion = null,
            snackbarMessage = null,
        ),
    )

    private var latestSettings = BenchSettings()

    private val dataFlow = combine(
        repository.paintsFlow,
        repository.recipesFlow,
        repository.squadsFlow,
        repository.settingsFlow,
        billingManager.billingState,
    ) { paints, recipes, squads, settings, billing ->
        latestSettings = settings
        DataBundle(paints, recipes, squads, settings, billing)
    }

    val uiState: StateFlow<CoatCraftUiState> = combine(
        dataFlow,
        filterState,
        modalState,
    ) { data, filters, modals ->
        buildUiState(data, filters, modals)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = CoatCraftUiState(),
    )

    init {
        viewModelScope.launch(Dispatchers.IO) {
            repository.ensureSeeded()
        }
    }

    fun onActivityResumed() {
        billingManager.onActivityResumed()
    }

    fun setMode(mode: WorkbenchMode) {
        filterState.update { it.copy(mode = mode) }
    }

    fun openStoreLookupShortcut() {
        filterState.update {
            it.copy(
                mode = WorkbenchMode.MATRIX,
                ownedOnlyFilter = false,
                shoppingListFilter = false,
            )
        }
    }

    fun setSearchQuery(query: String) {
        filterState.update { it.copy(searchQuery = query) }
    }

    fun setBrandFilter(brand: PaintBrand?) {
        filterState.update { it.copy(brandFilter = brand) }
    }

    fun toggleOwnedOnlyFilter() {
        filterState.update {
            it.copy(
                ownedOnlyFilter = !it.ownedOnlyFilter,
                shoppingListFilter = false,
            )
        }
    }

    fun toggleShoppingListFilter() {
        filterState.update {
            it.copy(
                shoppingListFilter = !it.shoppingListFilter,
                ownedOnlyFilter = false,
            )
        }
    }

    fun resetFilters() {
        filterState.update {
            it.copy(
                searchQuery = "",
                brandFilter = null,
                ownedOnlyFilter = false,
                shoppingListFilter = false,
            )
        }
    }

    fun openPaintMatchSheet(paintId: String) {
        filterState.update {
            it.copy(
                selectedPaintId = paintId,
                comparisonPaintId = null,
            )
        }
    }

    fun closePaintMatchSheet() {
        filterState.update {
            it.copy(
                selectedPaintId = null,
                comparisonPaintId = null,
            )
        }
    }

    fun selectComparisonPaint(paintId: String) {
        filterState.update { it.copy(comparisonPaintId = paintId) }
    }

    fun toggleOwnedEquivalentsOnly() {
        filterState.update {
            it.copy(
                ownedEquivalentsOnly = !it.ownedEquivalentsOnly,
                comparisonPaintId = null,
            )
        }
    }

    fun cyclePaintStock(paint: PaintItem) {
        val next = PaintMatcherEngine.nextStockState(paint.stockState)
        setPaintStock(paint, next)
    }

    fun setPaintStock(paint: PaintItem, state: PotStockState) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.updatePaint(paint.copy(stockState = state))
            refreshWidget()
        }
    }

    fun applyCalibratedHex(paint: PaintItem, rawHex: String) {
        val normalized = ColorSpaceMath.normalizeHex(rawHex)
        if (normalized == null) {
            postMessage("Enter a valid 6-digit hex code such as #9A1115.")
            return
        }
        viewModelScope.launch(Dispatchers.IO) {
            repository.updatePaint(paint.copy(calibratedHex = normalized))
            postMessage("Calibrated ${paint.name} to $normalized")
        }
    }

    fun resetCalibratedHex(paint: PaintItem) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.updatePaint(paint.copy(calibratedHex = null))
            postMessage("Reset ${paint.name} to factory swatch")
        }
    }

    fun addCustomPaint(name: String, code: String, rawHex: String, finish: PaintFinish) {
        val normalized = ColorSpaceMath.normalizeHex(rawHex) ?: "#C67D30"
        if (name.isBlank()) {
            postMessage("Paint name cannot be empty.")
            return
        }
        viewModelScope.launch(Dispatchers.IO) {
            repository.addCustomPaint(
                name = name,
                code = code,
                hex = normalized,
                finish = finish,
                stockState = PotStockState.FULL,
            )
            refreshWidget()
            postMessage("Added $name ($normalized) to inventory.")
        }
    }

    fun selectRecipe(recipeId: String) {
        filterState.update {
            it.copy(
                selectedRecipeId = recipeId,
                selectedStepIndex = 0,
            )
        }
    }

    fun selectRecipeStep(index: Int) {
        filterState.update { it.copy(selectedStepIndex = index) }
    }

    fun createRecipe(name: String, armyName: String, targetSurface: String) {
        if (name.isBlank()) {
            postMessage("Recipe name is required.")
            return
        }
        val id = "recipe_${UUID.randomUUID().toString().take(8)}"
        val starterPaint = uiState.value.paints.firstOrNull { it.stockState.isOwned }
            ?: uiState.value.paints.firstOrNull()
        val initialStep = starterPaint?.let {
            listOf(
                RecipeStep(
                    id = "${id}_s0",
                    recipeId = id,
                    stepOrder = 0,
                    stage = CoatStage.BASE,
                    paintId = it.id,
                    paintName = it.name,
                    paintBrand = it.brand,
                    hex = it.effectiveHex,
                    dilutionNote = "2 thin coats",
                ),
            )
        }.orEmpty()
        val recipe = PaintRecipe(
            id = id,
            name = name.trim(),
            armyName = armyName.trim().ifBlank { "Custom Army" },
            targetSurface = targetSurface.trim().ifBlank { "Armor" },
            steps = initialStep,
        )
        viewModelScope.launch(Dispatchers.IO) {
            repository.saveRecipe(recipe)
            filterState.update { it.copy(selectedRecipeId = id, selectedStepIndex = 0) }
            postMessage("Created recipe ${recipe.name}")
        }
    }

    fun addStepToActiveRecipe(
        stage: CoatStage,
        paint: PaintItem,
        dilutionNote: String,
        mixPartsA: Int = 1,
        mixPartsB: Int = 0,
    ) {
        val recipe = uiState.value.activeRecipe ?: return
        val newStep = RecipeStep(
            id = "${recipe.id}_s_${UUID.randomUUID().toString().take(6)}",
            recipeId = recipe.id,
            stepOrder = recipe.steps.size,
            stage = stage,
            paintId = paint.id,
            paintName = paint.name,
            paintBrand = paint.brand,
            hex = paint.effectiveHex,
            mixPartsA = mixPartsA.coerceAtLeast(1),
            mixPartsB = mixPartsB.coerceAtLeast(0),
            dilutionNote = dilutionNote.trim().ifBlank { "Even coat" },
        )
        val updated = recipe.copy(steps = recipe.steps + newStep)
        viewModelScope.launch(Dispatchers.IO) {
            repository.saveRecipe(updated)
            filterState.update { it.copy(selectedStepIndex = updated.steps.lastIndex) }
        }
    }

    fun moveRecipeStep(fromIndex: Int, toIndex: Int) {
        val recipe = uiState.value.activeRecipe ?: return
        val reordered = RecipeDagEngine.reorderSteps(recipe.steps, fromIndex, toIndex)
        if (reordered == recipe.steps) return
        filterState.update { it.copy(selectedStepIndex = toIndex) }
        viewModelScope.launch(Dispatchers.IO) {
            repository.saveRecipe(recipe.copy(steps = reordered))
        }
    }

    fun deleteActiveRecipe() {
        val recipe = uiState.value.activeRecipe ?: return
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteRecipe(recipe.id)
            filterState.update { it.copy(selectedRecipeId = null, selectedStepIndex = 0) }
            postMessage("Deleted ${recipe.name}")
        }
    }

    fun addSquad(name: String, faction: String, targetModels: Int) {
        if (name.isBlank()) {
            postMessage("Squad name is required.")
            return
        }
        val squad = ArmySquad(
            id = "squad_${UUID.randomUUID().toString().take(8)}",
            name = name.trim(),
            faction = faction.trim().ifBlank { "Tabletop Force" },
            targetModels = targetModels.coerceIn(1, 500),
        )
        viewModelScope.launch(Dispatchers.IO) {
            repository.saveSquad(squad)
            refreshWidget()
            postMessage("Added squad ${squad.name}")
        }
    }

    fun adjustSquadStage(squad: ArmySquad, stage: String, delta: Int) {
        val maxModels = squad.targetModels.coerceAtLeast(1)
        val updated = when (stage) {
            "primed" -> squad.copy(primedModels = (squad.primedModels + delta).coerceIn(0, maxModels))
            "basecoated" -> squad.copy(basecoatedModels = (squad.basecoatedModels + delta).coerceIn(0, maxModels))
            "shaded" -> squad.copy(shadedModels = (squad.shadedModels + delta).coerceIn(0, maxModels))
            else -> {
                val nextPainted = (squad.paintedModels + delta).coerceIn(0, maxModels)
                squad.copy(
                    paintedModels = nextPainted,
                    primedModels = maxOf(squad.primedModels, nextPainted),
                    basecoatedModels = maxOf(squad.basecoatedModels, nextPainted),
                    shadedModels = maxOf(squad.shadedModels, nextPainted),
                )
            }
        }
        viewModelScope.launch(Dispatchers.IO) {
            repository.saveSquad(updated)
            refreshWidget()
        }
    }

    fun deleteSquad(squadId: String) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteSquad(squadId)
            refreshWidget()
        }
    }

    private fun isProUnlockedNow(): Boolean {
        val debugOverride = modalState.value.debugProOverride ?: latestSettings.debugProPreview
        return billingManager.billingState.value.isPlayProActive || (BuildConfig.DEBUG && debugOverride)
    }

    fun openAiSheet() {
        if (!isProUnlockedNow()) {
            openPaywall()
            return
        }
        modalState.update { it.copy(showAiSheet = true) }
    }

    fun closeAiSheet() {
        modalState.update { it.copy(showAiSheet = false) }
    }

    fun runAiAdvisor(prompt: String, photo: Bitmap?) {
        modalState.update { it.copy(aiLoading = true) }
        val snapshotPaints = uiState.value.paints
        val owned = snapshotPaints.filter { it.stockState.isOwned }
        viewModelScope.launch {
            val suggestion = aiAdvisor.generateOwnedPaintScheme(
                prompt = prompt,
                ownedPaints = owned,
                allPaints = snapshotPaints,
                photo = photo,
            )
            modalState.update {
                it.copy(
                    aiLoading = false,
                    aiSuggestion = suggestion,
                )
            }
        }
    }

    fun applyAiSuggestion() {
        val suggestion = modalState.value.aiSuggestion ?: return
        viewModelScope.launch(Dispatchers.IO) {
            repository.saveRecipe(suggestion.suggestedRecipe)
            filterState.update {
                it.copy(
                    mode = WorkbenchMode.RECIPES,
                    selectedRecipeId = suggestion.suggestedRecipe.id,
                    selectedStepIndex = 0,
                )
            }
            modalState.update {
                it.copy(
                    showAiSheet = false,
                    snackbarMessage = "Saved AI recipe: ${suggestion.title}",
                )
            }
        }
    }

    fun openPaywall() {
        modalState.update { it.copy(showPaywall = true) }
    }

    fun closePaywall() {
        modalState.update { it.copy(showPaywall = false) }
    }

    fun openSettings() {
        modalState.update { it.copy(showSettings = true) }
    }

    fun closeSettings() {
        modalState.update { it.copy(showSettings = false) }
    }

    fun setDynamicColorEnabled(enabled: Boolean) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.setDynamicColorEnabled(enabled)
        }
    }

    fun setDebugProPreview(enabled: Boolean) {
        if (!BuildConfig.DEBUG) return
        modalState.update { it.copy(debugProOverride = enabled) }
        viewModelScope.launch(Dispatchers.IO) {
            repository.setDebugProPreview(enabled)
        }
    }

    fun purchasePlan(activity: Activity, productId: String) {
        val launched = billingManager.launchPurchaseFlow(activity, productId)
        if (!launched) {
            postMessage("Google Play Billing is unavailable in this environment.")
        }
    }

    fun restorePurchases() {
        billingManager.restorePurchases()
    }

    fun signInWithGoogle(activity: Activity) {
        viewModelScope.launch {
            val result = cloudSync.signInWithGoogle(activity)
            if (result.success) {
                repository.recordSyncMetadata(result.signedInEmail, result.syncedAtEpochMs)
            }
            postMessage(result.message)
        }
    }

    fun syncNow() {
        if (uiState.value.tier != AppTier.PRO) {
            openPaywall()
            return
        }
        viewModelScope.launch {
            val state = uiState.value
            val result = cloudSync.syncBenchData(state.paints, state.recipes, state.squads)
            if (result.success) {
                repository.recordSyncMetadata(result.signedInEmail, result.syncedAtEpochMs)
            }
            postMessage(result.message)
        }
    }

    fun signOut() {
        cloudSync.signOut()
        viewModelScope.launch(Dispatchers.IO) {
            repository.clearSyncMetadata()
            postMessage("Signed out of cloud sync.")
        }
    }

    fun deleteCloudAccountData() {
        viewModelScope.launch {
            val result = cloudSync.deleteAccountAndCloudData()
            repository.clearSyncMetadata()
            postMessage(result.message)
        }
    }

    fun exportShoppingList() {
        val state = uiState.value
        val text = RecipeDagEngine.buildShoppingListText(state.paints, state.recipes)
        runCatching {
            CoatCraftExporters.shareText(app, text, "Share Paint Shopping List")
        }.onFailure {
            postMessage(text.lines().firstOrNull() ?: "Shopping list ready.")
        }
    }

    fun exportInventoryCsv() {
        val state = uiState.value
        viewModelScope.launch(Dispatchers.IO) {
            val file = CoatCraftExporters.writeCsvFile(app, state.paints)
            runCatching {
                CoatCraftExporters.shareFile(app, file, "text/csv", "Export Inventory CSV")
            }
            postMessage("Exported ${state.paints.size} paints to ${file.name}")
        }
    }

    fun exportArmyGuidePdf() {
        if (uiState.value.tier != AppTier.PRO) {
            openPaywall()
            return
        }
        val state = uiState.value
        viewModelScope.launch(Dispatchers.IO) {
            val file = CoatCraftExporters.writeArmyGuidePdf(app, state.squads, state.recipes)
            runCatching {
                CoatCraftExporters.shareFile(app, file, "application/pdf", "Share Army Painting Guide PDF")
            }
            postMessage("Generated ${file.name}")
        }
    }

    fun exportBackupZip() {
        if (uiState.value.tier != AppTier.PRO) {
            openPaywall()
            return
        }
        val state = uiState.value
        viewModelScope.launch(Dispatchers.IO) {
            val file = CoatCraftExporters.writeFullBackupZip(app, state.paints, state.recipes, state.squads)
            runCatching {
                CoatCraftExporters.shareFile(app, file, "application/zip", "Export CoatCraft Backup ZIP")
            }
            postMessage("Created backup ${file.name}")
        }
    }

    fun importCsvText(rawCsv: String) {
        viewModelScope.launch(Dispatchers.IO) {
            runCatching {
                val updates = RecipeDagEngine.parseInventoryImportCsv(rawCsv)
                repository.applyInventoryUpdates(updates)
                refreshWidget()
                postMessage("Updated ${updates.size} paint pots from CSV.")
            }.onFailure { err ->
                postMessage(err.message ?: "Could not parse CSV file.")
            }
        }
    }

    fun clearSnackbar() {
        modalState.update { it.copy(snackbarMessage = null) }
        billingManager.clearStatusMessage()
    }

    private fun postMessage(msg: String) {
        modalState.update { it.copy(snackbarMessage = msg) }
    }

    private suspend fun refreshWidget() {
        runCatching { CoatCraftBacklogWidget().updateAll(app) }
    }

    private fun buildUiState(
        data: DataBundle,
        filters: WorkbenchFilterParams,
        modals: ModalParams,
    ): CoatCraftUiState {
        val filtered = filterPaints(data.paints, filters)
        val selectedPaint = data.paints.firstOrNull { it.id == filters.selectedPaintId }
        val matches = if (selectedPaint != null) {
            PaintMatcherEngine.findEquivalents(
                target = selectedPaint,
                catalog = data.paints,
                ownedOnly = filters.ownedEquivalentsOnly,
                excludeSameBrand = true,
                limit = 8,
            )
        } else {
            emptyList()
        }

        val effectiveDebugPro = modals.debugProOverride ?: data.settings.debugProPreview
        val isPro = data.billing.isPlayProActive || (BuildConfig.DEBUG && effectiveDebugPro)
        val mergedSettings = data.settings.copy(debugProPreview = effectiveDebugPro)

        return CoatCraftUiState(
            mode = filters.mode,
            paints = data.paints,
            filteredPaints = filtered,
            recipes = data.recipes,
            selectedRecipeId = filters.selectedRecipeId,
            selectedStepIndex = filters.selectedStepIndex,
            squads = data.squads,
            armySummary = ArmyRollupEngine.summarize(data.squads),
            searchQuery = filters.searchQuery,
            brandFilter = filters.brandFilter,
            ownedOnlyFilter = filters.ownedOnlyFilter,
            shoppingListFilter = filters.shoppingListFilter,
            selectedPaintId = filters.selectedPaintId,
            comparisonPaintId = filters.comparisonPaintId,
            ownedEquivalentsOnly = filters.ownedEquivalentsOnly,
            selectedPaintMatches = matches,
            settings = mergedSettings,
            billingState = data.billing,
            tier = if (isPro) AppTier.PRO else AppTier.FREE,
            showPaywall = modals.showPaywall,
            showSettings = modals.showSettings,
            showAiSheet = modals.showAiSheet,
            aiLoading = modals.aiLoading,
            aiSuggestion = modals.aiSuggestion,
            snackbarMessage = modals.snackbarMessage ?: data.billing.statusMessage,
            ownedPotCount = data.paints.count { it.stockState.isOwned },
            wishlistPotCount = data.paints.count { it.stockState.needsShopping },
        )
    }

    private fun filterPaints(
        paints: List<PaintItem>,
        filters: WorkbenchFilterParams,
    ): List<PaintItem> {
        val query = filters.searchQuery.trim().lowercase()
        return paints.filter { paint ->
            val brandOk = filters.brandFilter == null || paint.brand == filters.brandFilter
            val ownedOk = !filters.ownedOnlyFilter || paint.stockState.isOwned
            val shopOk = !filters.shoppingListFilter || paint.stockState.needsShopping
            val queryOk = query.isBlank() ||
                paint.name.lowercase().contains(query) ||
                paint.brand.displayName.lowercase().contains(query) ||
                paint.code.lowercase().contains(query)
            brandOk && ownedOk && shopOk && queryOk
        }
    }

    private data class DataBundle(
        val paints: List<PaintItem>,
        val recipes: List<PaintRecipe>,
        val squads: List<ArmySquad>,
        val settings: BenchSettings,
        val billing: BillingState,
    )
}
