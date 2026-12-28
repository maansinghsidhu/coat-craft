@file:OptIn(ExperimentalComposeUiApi::class)

package com.northfield.coatcraft.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.northfield.coatcraft.R
import com.northfield.coatcraft.domain.color.ColorSpaceMath
import com.northfield.coatcraft.domain.model.PaintBrand
import com.northfield.coatcraft.domain.model.PaintFinish
import com.northfield.coatcraft.domain.model.PaintItem
import com.northfield.coatcraft.domain.model.PotStockState
import com.northfield.coatcraft.ui.CoatCraftUiState
import com.northfield.coatcraft.ui.theme.MonoMetricStyle

@Composable
fun PaintMatrixScreen(
    state: CoatCraftUiState,
    onSearchChange: (String) -> Unit,
    onBrandSelect: (PaintBrand?) -> Unit,
    onToggleOwnedOnly: () -> Unit,
    onToggleShoppingList: () -> Unit,
    onResetFilters: () -> Unit,
    onOpenPaintMatch: (PaintItem) -> Unit,
    onCycleStock: (PaintItem) -> Unit,
    onAddCustomPaint: (String, String, String, PaintFinish) -> Unit,
    modifier: Modifier = Modifier,
) {
    var showAddPaintDialog by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = modifier.fillMaxSize().padding(horizontal = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        OutlinedTextField(
            value = state.searchQuery,
            onValueChange = onSearchChange,
            modifier = Modifier.fillMaxWidth().testTag("input_paint_search"),
            singleLine = true,
            placeholder = { Text(stringResource(R.string.search_paints_hint)) },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
            trailingIcon = {
                if (state.searchQuery.isNotEmpty()) {
                    IconButton(
                        onClick = { onSearchChange("") },
                        modifier = Modifier.testTag("btn_clear_search"),
                    ) {
                        Icon(
                            Icons.Filled.Clear,
                            contentDescription = stringResource(R.string.action_reset_filters),
                        )
                    }
                }
            },
            shape = RoundedCornerShape(14.dp),
        )

        MatrixFilterRow(
            selectedBrand = state.brandFilter,
            ownedOnly = state.ownedOnlyFilter,
            shoppingListOnly = state.shoppingListFilter,
            onBrandSelect = onBrandSelect,
            onToggleOwnedOnly = onToggleOwnedOnly,
            onToggleShoppingList = onToggleShoppingList,
            onOpenAddCustom = { showAddPaintDialog = true },
        )

        if (state.filteredPaints.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.padding(24.dp),
                ) {
                    Text(
                        text = stringResource(R.string.matrix_empty_title),
                        style = MaterialTheme.typography.titleLarge,
                    )
                    Text(
                        text = stringResource(R.string.matrix_empty_body),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Button(
                        onClick = onResetFilters,
                        modifier = Modifier.testTag("btn_reset_filters"),
                    ) {
                        Text(stringResource(R.string.action_reset_filters))
                    }
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 136.dp),
                contentPadding = PaddingValues(bottom = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize().testTag("paint_matrix_grid"),
            ) {
                items(state.filteredPaints, key = { it.id }) { paint ->
                    PaintMatrixTile(
                        paint = paint,
                        onOpen = { onOpenPaintMatch(paint) },
                        onCycleStock = { onCycleStock(paint) },
                    )
                }
            }
        }
    }

    if (showAddPaintDialog) {
        AddCustomPaintDialog(
            onDismiss = { showAddPaintDialog = false },
            onSave = { name, code, hex, finish ->
                onAddCustomPaint(name, code, hex, finish)
                showAddPaintDialog = false
            },
        )
    }
}

@Composable
private fun MatrixFilterRow(
    selectedBrand: PaintBrand?,
    ownedOnly: Boolean,
    shoppingListOnly: Boolean,
    onBrandSelect: (PaintBrand?) -> Unit,
    onToggleOwnedOnly: () -> Unit,
    onToggleShoppingList: () -> Unit,
    onOpenAddCustom: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        FilterChip(
            selected = ownedOnly,
            onClick = onToggleOwnedOnly,
            label = { Text(stringResource(R.string.filter_owned_only)) },
            modifier = Modifier.testTag("chip_owned_only"),
        )
        FilterChip(
            selected = shoppingListOnly,
            onClick = onToggleShoppingList,
            label = { Text(stringResource(R.string.filter_shopping_list)) },
            modifier = Modifier.testTag("chip_shopping_list"),
        )
        FilterChip(
            selected = selectedBrand == null,
            onClick = { onBrandSelect(null) },
            label = { Text(stringResource(R.string.filter_all_brands)) },
            modifier = Modifier.testTag("chip_brand_ALL"),
        )
        for (brand in PaintBrand.entries.filter { it != PaintBrand.CUSTOM }) {
            FilterChip(
                selected = selectedBrand == brand,
                onClick = { onBrandSelect(if (selectedBrand == brand) null else brand) },
                label = { Text(brand.displayName) },
                modifier = Modifier.testTag("chip_brand_${brand.name}"),
            )
        }
        OutlinedButton(
            onClick = onOpenAddCustom,
            modifier = Modifier.defaultMinSize(minHeight = 48.dp).testTag("btn_add_custom_paint"),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
        ) {
            Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text(stringResource(R.string.action_add_custom_paint), style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
private fun PaintMatrixTile(
    paint: PaintItem,
    onOpen: () -> Unit,
    onCycleStock: () -> Unit,
) {
    val swatchColor = Color(ColorSpaceMath.hexToColorInt(paint.effectiveHex))
    val isLightSwatch = ColorSpaceMath.isLightColor(paint.effectiveHex)
    val badgeInk = if (isLightSwatch) Color(0xFF1A1C1E) else Color(0xFFFDFBF7)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpen)
            .testTag("paint_card_${paint.id}"),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .background(swatchColor)
                    .padding(8.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = paint.brand.shortCode,
                        style = MonoMetricStyle,
                        color = badgeInk,
                    )
                    if (paint.isCalibrated) {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(6.dp),
                        ) {
                            Text(
                                text = stringResource(R.string.label_calibrated),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
                            )
                        }
                    }
                }
            }

            Column(
                modifier = Modifier.padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = paint.name,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "${paint.code} · ${finishLabel(paint.finish)}",
                        style = MonoMetricStyle,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                }
                Spacer(modifier = Modifier.height(2.dp))
                StockStatePill(
                    state = paint.stockState,
                    onClick = onCycleStock,
                    modifier = Modifier.testTag("btn_stock_${paint.id}"),
                )
            }
        }
    }
}

@Composable
fun StockStatePill(
    state: PotStockState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val (bg, fg) = when (state) {
        PotStockState.FULL ->
            MaterialTheme.colorScheme.tertiaryContainer to MaterialTheme.colorScheme.onTertiaryContainer
        PotStockState.LOW ->
            MaterialTheme.colorScheme.primaryContainer to MaterialTheme.colorScheme.onPrimaryContainer
        PotStockState.EMPTY -> MaterialTheme.colorScheme.error.copy(alpha = 0.14f) to MaterialTheme.colorScheme.error
        PotStockState.WISHLIST ->
            MaterialTheme.colorScheme.secondaryContainer to MaterialTheme.colorScheme.onSecondaryContainer
        PotStockState.UNOWNED ->
            MaterialTheme.colorScheme.surfaceContainerHigh to MaterialTheme.colorScheme.onSurfaceVariant
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 48.dp)
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .border(1.dp, fg.copy(alpha = 0.35f), RoundedCornerShape(8.dp)),
        color = bg,
        shape = RoundedCornerShape(8.dp),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(fg),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = stockStateLabel(state),
                style = MaterialTheme.typography.labelLarge,
                color = fg,
                maxLines = 1,
            )
        }
    }
}

@Composable
fun stockStateLabel(state: PotStockState): String = when (state) {
    PotStockState.FULL -> stringResource(R.string.stock_full)
    PotStockState.LOW -> stringResource(R.string.stock_low)
    PotStockState.EMPTY -> stringResource(R.string.stock_empty)
    PotStockState.WISHLIST -> stringResource(R.string.stock_wishlist)
    PotStockState.UNOWNED -> stringResource(R.string.stock_unowned)
}

@Composable
fun finishLabel(finish: PaintFinish): String = when (finish) {
    PaintFinish.BASE -> stringResource(R.string.finish_base)
    PaintFinish.LAYER -> stringResource(R.string.finish_layer)
    PaintFinish.SHADE -> stringResource(R.string.finish_shade)
    PaintFinish.CONTRAST -> stringResource(R.string.finish_contrast)
    PaintFinish.METALLIC -> stringResource(R.string.finish_metallic)
    PaintFinish.TECHNICAL -> stringResource(R.string.finish_technical)
}

@Composable
private fun AddCustomPaintDialog(
    onDismiss: () -> Unit,
    onSave: (String, String, String, PaintFinish) -> Unit,
) {
    var name by rememberSaveable { mutableStateOf("") }
    var code by rememberSaveable { mutableStateOf("") }
    var hex by rememberSaveable { mutableStateOf("#C67D30") }
    var finish by rememberSaveable { mutableStateOf(PaintFinish.LAYER) }

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.semantics { testTagsAsResourceId = true },
        title = { Text(stringResource(R.string.action_add_custom_paint)) },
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
                    modifier = Modifier.fillMaxWidth().testTag("input_custom_paint_name"),
                )
                OutlinedTextField(
                    value = code,
                    onValueChange = { code = it },
                    label = { Text("SKU / Code") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("input_custom_paint_code"),
                )
                OutlinedTextField(
                    value = hex,
                    onValueChange = { hex = it },
                    label = { Text(stringResource(R.string.sheet_calibrate_hint)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("input_custom_paint_hex"),
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    PaintFinish.entries.forEach { entry ->
                        FilterChip(
                            selected = finish == entry,
                            onClick = { finish = entry },
                            label = { Text(finishLabel(entry)) },
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(name, code, hex, finish) },
                modifier = Modifier.testTag("btn_save_custom_paint"),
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
