@file:OptIn(ExperimentalComposeUiApi::class)

package com.northfield.coatcraft.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.northfield.coatcraft.R
import com.northfield.coatcraft.domain.model.AppTier
import com.northfield.coatcraft.domain.model.ArmySquad
import com.northfield.coatcraft.ui.CoatCraftUiState
import com.northfield.coatcraft.ui.theme.MonoMetricStyle

@Composable
fun ArmyBacklogScreen(
    state: CoatCraftUiState,
    onAddSquad: (String, String, Int) -> Unit,
    onAdjustStage: (ArmySquad, String, Int) -> Unit,
    onDeleteSquad: (String) -> Unit,
    onExportPdf: () -> Unit,
    onExportZip: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var showAddSquadDialog by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = modifier.fillMaxSize().padding(horizontal = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Button(
                onClick = { showAddSquadDialog = true },
                modifier = Modifier.testTag("btn_add_squad"),
            ) {
                Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(stringResource(R.string.action_new_squad))
            }
            OutlinedButton(
                onClick = onExportPdf,
                modifier = Modifier.testTag("btn_export_pdf"),
            ) {
                Icon(Icons.Filled.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(stringResource(R.string.action_export_pdf))
            }
            OutlinedButton(
                onClick = onExportZip,
                modifier = Modifier.testTag("btn_export_zip"),
            ) {
                Icon(Icons.Filled.Archive, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(stringResource(R.string.action_export_zip))
            }
        }

        if (state.squads.isEmpty()) {
            ArmySummaryCard(state = state)
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.padding(24.dp),
                ) {
                    Text(stringResource(R.string.army_empty_title), style = MaterialTheme.typography.titleLarge)
                    Text(
                        stringResource(R.string.army_empty_body),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Button(
                        onClick = { showAddSquadDialog = true },
                        modifier = Modifier.testTag("btn_add_squad_empty"),
                    ) {
                        Text(stringResource(R.string.action_new_squad))
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().testTag("army_squads_list"),
                contentPadding = PaddingValues(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                item(key = "army_summary") {
                    ArmySummaryCard(state = state)
                }
                items(state.squads, key = { it.id }) { squad ->
                    SquadProgressCard(
                        squad = squad,
                        onAdjust = { stage, delta -> onAdjustStage(squad, stage, delta) },
                        onDelete = { onDeleteSquad(squad.id) },
                    )
                }
            }
        }
    }

    if (showAddSquadDialog) {
        NewSquadDialog(
            onDismiss = { showAddSquadDialog = false },
            onSave = { name, faction, count ->
                onAddSquad(name, faction, count)
                showAddSquadDialog = false
            },
        )
    }
}

@Composable
private fun ArmySummaryCard(state: CoatCraftUiState) {
    val summary = state.armySummary
    Card(
        modifier = Modifier.fillMaxWidth().testTag("army_summary_card"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = stringResource(R.string.army_header),
                style = MaterialTheme.typography.titleLarge,
            )
            Text(
                text = stringResource(
                    R.string.army_progress_summary,
                    summary.totalPainted,
                    summary.totalModels,
                    summary.completionPercent,
                ),
                style = MonoMetricStyle,
                modifier = Modifier.testTag("txt_army_progress_summary"),
            )
            LinearProgressIndicator(
                progress = { (summary.completionPercent / 100f).coerceIn(0f, 1f) },
                modifier = Modifier.fillMaxWidth(),
            )
            if (state.tier == AppTier.PRO) {
                Text(
                    text = stringResource(
                        R.string.army_velocity_pro,
                        summary.weeklyVelocityModels,
                        summary.backlogRemaining,
                    ),
                    style = MonoMetricStyle,
                    color = MaterialTheme.colorScheme.secondary,
                )
            }
        }
    }
}

@Composable
private fun SquadProgressCard(
    squad: ArmySquad,
    onAdjust: (String, Int) -> Unit,
    onDelete: () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth().testTag("squad_card_${squad.id}"),
        shape = RoundedCornerShape(14.dp),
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
                    Text(squad.name, style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = "${squad.faction} · ${squad.completionPercent}%",
                        style = MonoMetricStyle,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.testTag("btn_delete_squad_${squad.id}"),
                ) {
                    Icon(Icons.Filled.Delete, contentDescription = stringResource(R.string.action_delete))
                }
            }

            LinearProgressIndicator(
                progress = { (squad.completionPercent / 100f).coerceIn(0f, 1f) },
                modifier = Modifier.fillMaxWidth(),
            )

            StageCounterRow(
                label = stringResource(R.string.army_stage_primed),
                count = squad.primedModels,
                target = squad.targetModels,
                onDec = { onAdjust("primed", -1) },
                onInc = { onAdjust("primed", 1) },
                decTag = "btn_dec_primed_${squad.id}",
                incTag = "btn_inc_primed_${squad.id}",
            )
            StageCounterRow(
                label = stringResource(R.string.army_stage_basecoated),
                count = squad.basecoatedModels,
                target = squad.targetModels,
                onDec = { onAdjust("basecoated", -1) },
                onInc = { onAdjust("basecoated", 1) },
                decTag = "btn_dec_base_${squad.id}",
                incTag = "btn_inc_base_${squad.id}",
            )
            StageCounterRow(
                label = stringResource(R.string.army_stage_shaded),
                count = squad.shadedModels,
                target = squad.targetModels,
                onDec = { onAdjust("shaded", -1) },
                onInc = { onAdjust("shaded", 1) },
                decTag = "btn_dec_shaded_${squad.id}",
                incTag = "btn_inc_shaded_${squad.id}",
            )
            StageCounterRow(
                label = stringResource(R.string.army_stage_painted),
                count = squad.paintedModels,
                target = squad.targetModels,
                onDec = { onAdjust("painted", -1) },
                onInc = { onAdjust("painted", 1) },
                decTag = "btn_dec_painted_${squad.id}",
                incTag = "btn_inc_painted_${squad.id}",
            )
        }
    }
}

@Composable
private fun StageCounterRow(
    label: String,
    count: Int,
    target: Int,
    onDec: () -> Unit,
    onInc: () -> Unit,
    decTag: String,
    incTag: String,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(1f),
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            IconButton(onClick = onDec, modifier = Modifier.testTag(decTag)) {
                Icon(Icons.Filled.Remove, contentDescription = null)
            }
            Text(
                text = "$count/$target",
                style = MonoMetricStyle,
            )
            IconButton(onClick = onInc, modifier = Modifier.testTag(incTag)) {
                Icon(Icons.Filled.Add, contentDescription = null)
            }
        }
    }
}

@Composable
private fun NewSquadDialog(
    onDismiss: () -> Unit,
    onSave: (String, String, Int) -> Unit,
) {
    var name by rememberSaveable { mutableStateOf("") }
    var faction by rememberSaveable { mutableStateOf("") }
    var targetText by rememberSaveable { mutableStateOf("10") }

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.semantics { testTagsAsResourceId = true },
        title = { Text(stringResource(R.string.dialog_new_squad_title)) },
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
                    label = { Text(stringResource(R.string.field_squad_name)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("input_squad_name"),
                )
                OutlinedTextField(
                    value = faction,
                    onValueChange = { faction = it },
                    label = { Text(stringResource(R.string.field_army_name)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("input_squad_faction"),
                )
                OutlinedTextField(
                    value = targetText,
                    onValueChange = { targetText = it.filter { c -> c.isDigit() } },
                    label = { Text(stringResource(R.string.field_target_models)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("input_squad_target"),
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val count = targetText.toIntOrNull() ?: 10
                    onSave(name, faction, count)
                },
                modifier = Modifier.testTag("btn_save_squad"),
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
