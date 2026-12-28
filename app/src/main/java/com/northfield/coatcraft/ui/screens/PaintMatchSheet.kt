@file:OptIn(ExperimentalComposeUiApi::class, ExperimentalMaterial3Api::class)

package com.northfield.coatcraft.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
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
import com.northfield.coatcraft.domain.model.ColorMatchResult
import com.northfield.coatcraft.domain.model.DeltaETier
import com.northfield.coatcraft.domain.model.PaintItem
import com.northfield.coatcraft.domain.model.PotStockState
import com.northfield.coatcraft.ui.CoatCraftUiState
import com.northfield.coatcraft.ui.components.DeltaEWheelCanvas
import com.northfield.coatcraft.ui.theme.MonoMetricStyle

@Composable
fun PaintMatchSheet(
    paint: PaintItem,
    state: CoatCraftUiState,
    onDismiss: () -> Unit,
    onSetStock: (PaintItem, PotStockState) -> Unit,
    onApplyCalibration: (PaintItem, String) -> Unit,
    onResetCalibration: (PaintItem) -> Unit,
    onToggleOwnedOnly: () -> Unit,
    onSelectComparison: (String) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val activeMatch = state.comparisonMatch

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .semantics { testTagsAsResourceId = true }
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            MatchSheetHeader(paint = paint, onDismiss = onDismiss)

            if (activeMatch != null) {
                DeltaEWheelCanvas(
                    targetHex = paint.effectiveHex,
                    candidateHex = activeMatch.paint.effectiveHex,
                    targetLabel = paint.name,
                    candidateLabel = "${activeMatch.paint.brand.shortCode} ${activeMatch.paint.name}",
                    deltaE = activeMatch.deltaE,
                    tier = activeMatch.tier,
                )
            }

            StockSelectorSection(paint = paint, onSetStock = onSetStock)
            CalibrationSection(
                paint = paint,
                onApplyCalibration = onApplyCalibration,
                onResetCalibration = onResetCalibration,
            )

            HorizontalDivider()

            EquivalentsSection(
                state = state,
                activeMatch = activeMatch,
                onToggleOwnedOnly = onToggleOwnedOnly,
                onSelectComparison = onSelectComparison,
            )

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun MatchSheetHeader(
    paint: PaintItem,
    onDismiss: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(R.string.sheet_match_title),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                text = "${paint.brand.displayName} · ${paint.name}",
                style = MaterialTheme.typography.headlineSmall,
            )
        }
        TextButton(
            onClick = onDismiss,
            modifier = Modifier.testTag("btn_close_match_sheet"),
        ) {
            Text(stringResource(R.string.action_close))
        }
    }
}

@Composable
private fun StockSelectorSection(
    paint: PaintItem,
    onSetStock: (PaintItem, PotStockState) -> Unit,
) {
    Text(text = stringResource(R.string.sheet_stock_label), style = MaterialTheme.typography.titleMedium)
    Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        PotStockState.entries.forEach { stockOption ->
            FilterChip(
                selected = paint.stockState == stockOption,
                onClick = { onSetStock(paint, stockOption) },
                label = { Text(stockStateLabel(stockOption)) },
                modifier = Modifier.testTag("chip_stock_${stockOption.name}"),
            )
        }
    }
}

@Composable
private fun CalibrationSection(
    paint: PaintItem,
    onApplyCalibration: (PaintItem, String) -> Unit,
    onResetCalibration: (PaintItem) -> Unit,
) {
    var hexInput by rememberSaveable(paint.id, paint.effectiveHex) { mutableStateOf(paint.effectiveHex) }

    Text(text = stringResource(R.string.sheet_calibrate_label), style = MaterialTheme.typography.titleMedium)
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        OutlinedTextField(
            value = hexInput,
            onValueChange = { hexInput = it },
            placeholder = { Text(stringResource(R.string.sheet_calibrate_hint)) },
            singleLine = true,
            modifier = Modifier.weight(1f).testTag("input_calibrate_hex"),
        )
        Button(
            onClick = { onApplyCalibration(paint, hexInput) },
            modifier = Modifier.testTag("btn_apply_hex"),
        ) {
            Text(stringResource(R.string.action_apply_hex))
        }
    }
    if (paint.isCalibrated) {
        OutlinedButton(
            onClick = { onResetCalibration(paint) },
            modifier = Modifier.testTag("btn_reset_hex"),
        ) {
            Text(stringResource(R.string.action_reset_hex))
        }
    }
}

@Composable
private fun EquivalentsSection(
    state: CoatCraftUiState,
    activeMatch: ColorMatchResult?,
    onToggleOwnedOnly: () -> Unit,
    onSelectComparison: (String) -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(
            text = stringResource(R.string.sheet_equivalents_title),
            style = MaterialTheme.typography.titleMedium,
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = stringResource(R.string.sheet_owned_equivalents_only),
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.weight(1f).padding(end = 8.dp),
            )
            Switch(
                checked = state.ownedEquivalentsOnly,
                onCheckedChange = { onToggleOwnedOnly() },
                modifier = Modifier.testTag("switch_owned_equivalents"),
            )
        }
    }

    state.selectedPaintMatches.forEach { match ->
        EquivalentMatchRow(
            match = match,
            isSelected = activeMatch?.paint?.id == match.paint.id,
            onClick = { onSelectComparison(match.paint.id) },
        )
    }
}

@Composable
private fun EquivalentMatchRow(
    match: ColorMatchResult,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    val swatchColor = Color(ColorSpaceMath.hexToColorInt(match.paint.effectiveHex))
    val container = if (isSelected) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        MaterialTheme.colorScheme.surfaceContainerLow
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .testTag("match_row_${match.paint.id}"),
        color = container,
        shape = RoundedCornerShape(12.dp),
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(swatchColor),
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${match.paint.brand.displayName} · ${match.paint.name}",
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                val subText = "${match.paint.code} · ${stockStateLabel(match.paint.stockState)} · " +
                    deltaTierLabel(match.tier)
                Text(
                    text = subText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Text(
                text = stringResource(R.string.delta_e_score, match.deltaE),
                style = MonoMetricStyle,
                color = if (isSelected) {
                    MaterialTheme.colorScheme.onPrimaryContainer
                } else {
                    MaterialTheme.colorScheme.primary
                },
            )
            Spacer(modifier = Modifier.width(2.dp))
        }
    }
}

@Composable
private fun deltaTierLabel(tier: DeltaETier): String = when (tier) {
    DeltaETier.EXACT -> stringResource(R.string.delta_e_exact)
    DeltaETier.CLOSE -> stringResource(R.string.delta_e_close)
    DeltaETier.SHIFT -> stringResource(R.string.delta_e_shift)
    DeltaETier.DISTANT -> stringResource(R.string.delta_e_distant)
}
