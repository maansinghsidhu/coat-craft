@file:OptIn(ExperimentalComposeUiApi::class)

package com.northfield.coatcraft.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.IosShare
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.northfield.coatcraft.R
import com.northfield.coatcraft.domain.color.ColorSpaceMath
import com.northfield.coatcraft.domain.engine.RecipeDagEngine
import com.northfield.coatcraft.domain.model.AppTier
import com.northfield.coatcraft.domain.model.CoatStage
import com.northfield.coatcraft.domain.model.PaintItem
import com.northfield.coatcraft.domain.model.PaintRecipe
import com.northfield.coatcraft.domain.model.RecipeStep
import com.northfield.coatcraft.ui.CoatCraftUiState
import com.northfield.coatcraft.ui.components.LayeredCoatStackCanvas
import com.northfield.coatcraft.ui.theme.MonoMetricStyle

@Composable
fun RecipeDrawerScreen(
    state: CoatCraftUiState,
    onSelectRecipe: (String) -> Unit,
    onSelectStep: (Int) -> Unit,
    onCreateRecipe: (String, String, String) -> Unit,
    onAddStep: (CoatStage, PaintItem, String, Int, Int) -> Unit,
    onMoveStep: (Int, Int) -> Unit,
    onDeleteRecipe: () -> Unit,
    onOpenAi: () -> Unit,
    onExportShoppingList: () -> Unit,
    onExportCsv: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var showNewRecipeDialog by rememberSaveable { mutableStateOf(false) }
    var showAddStepDialog by rememberSaveable { mutableStateOf(false) }
    val activeRecipe = state.activeRecipe
    val haptics = LocalHapticFeedback.current

    Column(
        modifier = modifier.fillMaxSize().padding(horizontal = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        RecipeToolbarRow(
            onNewRecipe = { showNewRecipeDialog = true },
            onOpenAi = onOpenAi,
            onExportShoppingList = onExportShoppingList,
            onExportCsv = onExportCsv,
        )

        if (state.recipes.isNotEmpty()) {
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                state.recipes.forEach { recipe ->
                    FilterChip(
                        selected = activeRecipe?.id == recipe.id,
                        onClick = { onSelectRecipe(recipe.id) },
                        label = { Text(recipe.name, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        modifier = Modifier.testTag("chip_recipe_${recipe.id}"),
                    )
                }
            }
        }

        if (activeRecipe == null) {
            RecipesEmptyState(onNewRecipe = { showNewRecipeDialog = true })
        } else {
            RecipeContentPane(
                activeRecipe = activeRecipe,
                state = state,
                onAddCoat = { showAddStepDialog = true },
                onDeleteRecipe = onDeleteRecipe,
                onSelectStep = onSelectStep,
                onMoveStep = { fromIdx, toIdx ->
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onMoveStep(fromIdx, toIdx)
                },
            )
        }
    }

    if (showNewRecipeDialog) {
        NewRecipeDialog(
            onDismiss = { showNewRecipeDialog = false },
            onSave = { name, army, surface ->
                onCreateRecipe(name, army, surface)
                showNewRecipeDialog = false
            },
        )
    }

    if (showAddStepDialog && activeRecipe != null) {
        AddCoatStepDialog(
            catalog = state.paints,
            isPro = state.tier == AppTier.PRO,
            onDismiss = { showAddStepDialog = false },
            onSave = { stage, paint, note, mixA, mixB ->
                onAddStep(stage, paint, note, mixA, mixB)
                showAddStepDialog = false
            },
        )
    }
}

@Composable
private fun RecipesEmptyState(onNewRecipe: () -> Unit) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.padding(24.dp),
        ) {
            Text(stringResource(R.string.recipes_empty_title), style = MaterialTheme.typography.titleLarge)
            Text(
                stringResource(R.string.recipes_empty_body),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Button(onClick = onNewRecipe, modifier = Modifier.testTag("btn_empty_new_recipe")) {
                Text(stringResource(R.string.action_new_recipe))
            }
        }
    }
}

@Composable
private fun RecipeContentPane(
    activeRecipe: PaintRecipe,
    state: CoatCraftUiState,
    onAddCoat: () -> Unit,
    onDeleteRecipe: () -> Unit,
    onSelectStep: (Int) -> Unit,
    onMoveStep: (Int, Int) -> Unit,
) {
    val missingSteps = RecipeDagEngine.missingPaintsForRecipe(activeRecipe, state.paints)

    LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("recipe_steps_list"),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        item(key = "recipe_header") {
            RecipeHeaderCard(
                recipe = activeRecipe,
                missingCount = missingSteps.size,
                selectedStepIndex = state.selectedStepIndex,
                onAddCoat = onAddCoat,
                onDeleteRecipe = onDeleteRecipe,
            )
        }
        itemsIndexed(activeRecipe.steps, key = { _, step -> step.id }) { index, step ->
            val owned = step.paintId?.let { id ->
                state.paints.firstOrNull { it.id == id }?.stockState?.isOwned
            } ?: false
            RecipeStepRow(
                step = step,
                index = index,
                totalSteps = activeRecipe.steps.size,
                isSelected = index == state.selectedStepIndex,
                isOwned = owned,
                isPro = state.tier == AppTier.PRO,
                onSelect = { onSelectStep(index) },
                onMoveUp = { onMoveStep(index, index - 1) },
                onMoveDown = { onMoveStep(index, index + 1) },
            )
        }
    }
}

@Composable
private fun RecipeToolbarRow(
    onNewRecipe: () -> Unit,
    onOpenAi: () -> Unit,
    onExportShoppingList: () -> Unit,
    onExportCsv: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Button(
            onClick = onNewRecipe,
            modifier = Modifier.testTag("btn_new_recipe"),
        ) {
            Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(stringResource(R.string.action_new_recipe))
        }
        OutlinedButton(
            onClick = onOpenAi,
            modifier = Modifier.testTag("btn_open_ai"),
        ) {
            Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(stringResource(R.string.action_ai_importer))
        }
        OutlinedButton(
            onClick = onExportShoppingList,
            modifier = Modifier.testTag("btn_export_shoplist"),
        ) {
            Icon(Icons.Filled.IosShare, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(stringResource(R.string.action_export_shopping_list))
        }
        OutlinedButton(
            onClick = onExportCsv,
            modifier = Modifier.testTag("btn_export_csv"),
        ) {
            Text(stringResource(R.string.action_export_csv))
        }
    }
}

@Composable
private fun RecipeHeaderCard(
    recipe: PaintRecipe,
    missingCount: Int,
    selectedStepIndex: Int,
    onAddCoat: () -> Unit,
    onDeleteRecipe: () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(recipe.name, style = MaterialTheme.typography.titleLarge)
                    Text(
                        text = "${recipe.armyName} · ${recipe.targetSurface}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                IconButton(
                    onClick = onDeleteRecipe,
                    modifier = Modifier.testTag("btn_delete_recipe"),
                ) {
                    Icon(Icons.Filled.Delete, contentDescription = stringResource(R.string.action_delete))
                }
            }

            LayeredCoatStackCanvas(
                steps = recipe.steps,
                selectedStepIndex = selectedStepIndex,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.recipe_steps_count, recipe.steps.size, missingCount),
                    style = MonoMetricStyle,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f).padding(end = 8.dp),
                )
                Button(
                    onClick = onAddCoat,
                    modifier = Modifier.testTag("btn_add_coat"),
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(stringResource(R.string.recipe_add_coat))
                }
            }
        }
    }
}

@Composable
private fun RecipeStepRow(
    step: RecipeStep,
    index: Int,
    totalSteps: Int,
    isSelected: Boolean,
    isOwned: Boolean,
    isPro: Boolean,
    onSelect: () -> Unit,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
) {
    val swatch = Color(ColorSpaceMath.hexToColorInt(step.hex))
    val container = if (isSelected) {
        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
    } else {
        MaterialTheme.colorScheme.surfaceContainerLow
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onSelect)
            .testTag("recipe_step_row_$index"),
        color = container,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(swatch),
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${stageLabel(step.stage)} · ${step.paintName}",
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                val ownershipTag = if (isOwned) {
                    stringResource(R.string.stock_full)
                } else {
                    stringResource(R.string.stock_wishlist)
                }
                val mixSuffix = if (isPro && step.mixPartsB > 0) {
                    " · " + stringResource(R.string.recipe_mix_ratio, step.mixPartsA, step.mixPartsB)
                } else {
                    ""
                }
                Text(
                    text = "${step.paintBrand.displayName} ($ownershipTag)$mixSuffix — ${step.dilutionNote}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            IconButton(
                onClick = onMoveUp,
                enabled = index > 0,
                modifier = Modifier.testTag("btn_step_up_$index"),
            ) {
                Icon(Icons.Filled.ArrowUpward, contentDescription = stringResource(R.string.recipe_move_up))
            }
            IconButton(
                onClick = onMoveDown,
                enabled = index < totalSteps - 1,
                modifier = Modifier.testTag("btn_step_down_$index"),
            ) {
                Icon(Icons.Filled.ArrowDownward, contentDescription = stringResource(R.string.recipe_move_down))
            }
        }
    }
}

@Composable
private fun stageLabel(stage: CoatStage): String = when (stage) {
    CoatStage.PRIMER -> stringResource(R.string.stage_primer)
    CoatStage.BASE -> stringResource(R.string.stage_base)
    CoatStage.WASH -> stringResource(R.string.stage_wash)
    CoatStage.DRYBRUSH -> stringResource(R.string.stage_drybrush)
    CoatStage.HIGHLIGHT -> stringResource(R.string.stage_highlight)
    CoatStage.GLAZE -> stringResource(R.string.stage_glaze)
    CoatStage.TECHNICAL -> stringResource(R.string.stage_technical)
}

@Composable
private fun NewRecipeDialog(
    onDismiss: () -> Unit,
    onSave: (String, String, String) -> Unit,
) {
    var name by rememberSaveable { mutableStateOf("") }
    var army by rememberSaveable { mutableStateOf("") }
    var surface by rememberSaveable { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.semantics { testTagsAsResourceId = true },
        title = { Text(stringResource(R.string.dialog_new_recipe_title)) },
        text = {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .semantics { testTagsAsResourceId = true },
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(stringResource(R.string.field_recipe_name)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("input_recipe_name"),
                )
                OutlinedTextField(
                    value = army,
                    onValueChange = { army = it },
                    label = { Text(stringResource(R.string.field_army_name)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("input_recipe_army"),
                )
                OutlinedTextField(
                    value = surface,
                    onValueChange = { surface = it },
                    label = { Text(stringResource(R.string.field_target_surface)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("input_recipe_surface"),
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(name, army, surface) },
                modifier = Modifier.testTag("btn_save_recipe"),
            ) {
                Text(stringResource(R.string.action_save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_cancel))
            }
        },
    )
}

@Composable
private fun AddCoatStepDialog(
    catalog: List<PaintItem>,
    isPro: Boolean,
    onDismiss: () -> Unit,
    onSave: (CoatStage, PaintItem, String, Int, Int) -> Unit,
) {
    var stage by rememberSaveable { mutableStateOf(CoatStage.HIGHLIGHT) }
    var selectedPaintId by rememberSaveable { mutableStateOf(catalog.firstOrNull()?.id.orEmpty()) }
    var note by rememberSaveable { mutableStateOf("") }
    var mixA by rememberSaveable { mutableIntStateOf(1) }
    var mixB by rememberSaveable { mutableIntStateOf(0) }
    val selectedPaint = catalog.firstOrNull { it.id == selectedPaintId } ?: catalog.firstOrNull()

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.semantics { testTagsAsResourceId = true },
        title = { Text(stringResource(R.string.dialog_add_step_title)) },
        text = {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .semantics { testTagsAsResourceId = true },
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    CoatStage.entries.forEach { entry ->
                        FilterChip(
                            selected = stage == entry,
                            onClick = { stage = entry },
                            label = { Text(stageLabel(entry)) },
                            modifier = Modifier.testTag("chip_stage_${entry.name}"),
                        )
                    }
                }
                Text(stringResource(R.string.field_paint_picker), style = MaterialTheme.typography.labelLarge)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    catalog.take(15).forEach { paint ->
                        FilterChip(
                            selected = selectedPaint?.id == paint.id,
                            onClick = { selectedPaintId = paint.id },
                            label = { Text("${paint.brand.shortCode} ${paint.name}") },
                            modifier = Modifier.testTag("chip_pick_paint_${paint.id}"),
                        )
                    }
                }
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text(stringResource(R.string.field_dilution_note)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("input_coat_note"),
                )
                if (isPro) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.recipe_mix_ratio, mixA, mixB),
                            style = MonoMetricStyle,
                            modifier = Modifier.weight(1f),
                        )
                        OutlinedButton(onClick = { mixB = (mixB + 1).coerceAtMost(4) }) {
                            Text("+Medium")
                        }
                    }
                } else {
                    Text(
                        text = stringResource(R.string.recipe_pro_mix_hint),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val chosen = selectedPaint ?: return@Button
                    onSave(stage, chosen, note, mixA, mixB)
                },
                enabled = selectedPaint != null,
                modifier = Modifier.testTag("btn_save_coat_step"),
            ) {
                Text(stringResource(R.string.action_save))
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("btn_cancel_coat_step"),
            ) {
                Text(stringResource(R.string.action_cancel))
            }
        },
    )
}
