@file:OptIn(ExperimentalComposeUiApi::class, ExperimentalMaterial3Api::class)

package com.northfield.coatcraft.ui.screens

import android.app.Activity
import android.graphics.Bitmap
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.unit.dp
import com.northfield.coatcraft.BuildConfig
import com.northfield.coatcraft.R
import com.northfield.coatcraft.data.ai.AiSchemeSuggestion
import com.northfield.coatcraft.data.billing.BillingProductOffer
import com.northfield.coatcraft.ui.CoatCraftUiState
import com.northfield.coatcraft.ui.theme.MonoMetricStyle

@Composable
fun AiSchemeSheet(
    state: CoatCraftUiState,
    onDismiss: () -> Unit,
    onRunAi: (String, Bitmap?) -> Unit,
    onApplySuggestion: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var prompt by rememberSaveable { mutableStateOf("") }
    var capturedBitmap by remember { mutableStateOf<Bitmap?>(null) }
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview(),
    ) { bitmap ->
        if (bitmap != null) {
            capturedBitmap = bitmap
        }
    }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .semantics { testTagsAsResourceId = true }
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            SheetHeaderRow(
                title = stringResource(R.string.ai_sheet_title),
                closeTag = "btn_close_ai_sheet",
                onDismiss = onDismiss,
            )
            OutlinedTextField(
                value = prompt,
                onValueChange = { prompt = it },
                placeholder = { Text(stringResource(R.string.ai_prompt_hint)) },
                modifier = Modifier.fillMaxWidth().testTag("input_ai_prompt"),
                minLines = 2,
            )
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = { runCatching { cameraLauncher.launch(null) } },
                    modifier = Modifier.weight(1f).testTag("btn_ai_camera"),
                ) {
                    Text(stringResource(R.string.action_capture_photo))
                }
                Button(
                    onClick = { onRunAi(prompt, capturedBitmap) },
                    enabled = !state.aiLoading,
                    modifier = Modifier.weight(1f).testTag("btn_run_ai"),
                ) {
                    Text(stringResource(R.string.action_run_ai))
                }
            }
            if (state.aiLoading) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
            }
            state.aiSuggestion?.let { suggestion ->
                AiSuggestionCard(suggestion = suggestion, onApplySuggestion = onApplySuggestion)
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun AiSuggestionCard(
    suggestion: AiSchemeSuggestion,
    onApplySuggestion: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = if (suggestion.isLiveGemini) {
                    stringResource(R.string.ai_live_badge)
                } else {
                    stringResource(R.string.ai_offline_badge)
                },
                style = MonoMetricStyle,
                color = MaterialTheme.colorScheme.secondary,
            )
            Text(suggestion.title, style = MaterialTheme.typography.titleMedium)
            Text(suggestion.summary, style = MaterialTheme.typography.bodyMedium)
            Button(
                onClick = onApplySuggestion,
                modifier = Modifier.fillMaxWidth().testTag("btn_apply_ai_result"),
            ) {
                Text(stringResource(R.string.action_apply_ai_result))
            }
        }
    }
}

@Composable
fun PaywallSheet(
    state: CoatCraftUiState,
    onDismiss: () -> Unit,
    onPurchase: (Activity, String) -> Unit,
    onRestore: () -> Unit,
    onToggleDebugPro: (Boolean) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val activity = LocalActivity.current
    var selectedPlanId by rememberSaveable { mutableStateOf(BuildConfig.PRODUCT_PRO_YEARLY) }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .semantics { testTagsAsResourceId = true }
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            SheetHeaderRow(
                title = stringResource(R.string.paywall_title),
                closeTag = "btn_close_paywall",
                onDismiss = onDismiss,
            )
            Text(
                text = stringResource(R.string.paywall_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (BuildConfig.DEBUG) {
                ToggleSettingRow(
                    label = stringResource(R.string.settings_debug_pro_preview),
                    checked = state.settings.debugProPreview,
                    onCheckedChange = onToggleDebugPro,
                    testTag = "switch_debug_pro_paywall",
                )
                HorizontalDivider()
            }
            state.billingState.offers.forEach { offer ->
                PaywallOfferCard(
                    offer = offer,
                    isSelected = selectedPlanId == offer.productId,
                    onClick = { selectedPlanId = offer.productId },
                )
            }
            Button(
                onClick = { activity?.let { onPurchase(it, selectedPlanId) } },
                modifier = Modifier.fillMaxWidth().testTag("btn_subscribe_now"),
            ) {
                Text(stringResource(R.string.action_subscribe_now))
            }
            OutlinedButton(
                onClick = onRestore,
                modifier = Modifier.fillMaxWidth().testTag("btn_restore_purchases"),
            ) {
                Text(stringResource(R.string.action_restore_purchases))
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun PaywallOfferCard(
    offer: BillingProductOffer,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    val isBestValue = offer.productId == BuildConfig.PRODUCT_PRO_YEARLY
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("plan_card_${offer.productId}"),
        shape = RoundedCornerShape(14.dp),
        color = if (isSelected) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceContainerLow
        },
        border = BorderStroke(
            width = if (isSelected) 2.dp else 1.dp,
            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
        ),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(offer.title, style = MaterialTheme.typography.titleMedium)
                if (isBestValue) {
                    Text(
                        text = stringResource(R.string.plan_yearly_badge),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isSelected) {
                            MaterialTheme.colorScheme.onPrimaryContainer
                        } else {
                            MaterialTheme.colorScheme.primary
                        },
                    )
                }
            }
            Text(offer.formattedPrice, style = MonoMetricStyle)
        }
    }
}

@Composable
fun BenchSettingsSheet(
    state: CoatCraftUiState,
    onDismiss: () -> Unit,
    onToggleDynamicColor: (Boolean) -> Unit,
    onToggleDebugPro: (Boolean) -> Unit,
    onSignInGoogle: (Activity) -> Unit,
    onSyncNow: () -> Unit,
    onSignOut: () -> Unit,
    onDeleteCloudData: () -> Unit,
    onImportCsv: (String) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val context = LocalContext.current
    val activity = LocalActivity.current
    val csvLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            val content = runCatching {
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    stream.readBytes().toString(Charsets.UTF_8)
                }
            }.getOrNull()
            if (!content.isNullOrBlank()) {
                onImportCsv(content)
            }
        }
    }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .semantics { testTagsAsResourceId = true }
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            SheetHeaderRow(
                title = stringResource(R.string.settings_title),
                closeTag = "btn_close_settings",
                onDismiss = onDismiss,
            )
            ToggleSettingRow(
                label = stringResource(R.string.settings_dynamic_color),
                checked = state.settings.dynamicColorEnabled,
                onCheckedChange = onToggleDynamicColor,
                testTag = "switch_dynamic_color",
            )
            if (BuildConfig.DEBUG) {
                ToggleSettingRow(
                    label = stringResource(R.string.settings_debug_pro_preview),
                    checked = state.settings.debugProPreview,
                    onCheckedChange = onToggleDebugPro,
                    testTag = "switch_debug_pro_settings",
                )
            }
            HorizontalDivider()
            CloudSyncSettingsSection(
                signedInEmail = state.settings.signedInEmail,
                onSignIn = { activity?.let(onSignInGoogle) },
                onSyncNow = onSyncNow,
                onSignOut = onSignOut,
                onDeleteCloudData = onDeleteCloudData,
            )
            OutlinedButton(
                onClick = { runCatching { csvLauncher.launch(arrayOf("text/*", "text/csv")) } },
                modifier = Modifier.fillMaxWidth().testTag("btn_import_csv"),
            ) {
                Text(stringResource(R.string.settings_import_csv))
            }
            Text(
                text = stringResource(R.string.settings_privacy_note),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun SheetHeaderRow(
    title: String,
    closeTag: String,
    onDismiss: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(text = title, style = MaterialTheme.typography.headlineSmall, modifier = Modifier.weight(1f))
        TextButton(onClick = onDismiss, modifier = Modifier.testTag(closeTag)) {
            Text(stringResource(R.string.action_close))
        }
    }
}

@Composable
private fun ToggleSettingRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String,
) {
    Surface(
        onClick = { onCheckedChange(!checked) },
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier.fillMaxWidth().testTag(testTag),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(text = label, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
            Switch(checked = checked, onCheckedChange = null)
        }
    }
}

@Composable
private fun CloudSyncSettingsSection(
    signedInEmail: String,
    onSignIn: () -> Unit,
    onSyncNow: () -> Unit,
    onSignOut: () -> Unit,
    onDeleteCloudData: () -> Unit,
) {
    Text(text = stringResource(R.string.settings_cloud_sync), style = MaterialTheme.typography.titleMedium)
    if (signedInEmail.isNotBlank()) {
        Text(text = signedInEmail, style = MonoMetricStyle, color = MaterialTheme.colorScheme.secondary)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = onSyncNow, modifier = Modifier.weight(1f).testTag("btn_sync_now")) {
                Text(stringResource(R.string.action_sync_now))
            }
            OutlinedButton(onClick = onSignOut, modifier = Modifier.weight(1f).testTag("btn_sign_out")) {
                Text(stringResource(R.string.action_sign_out))
            }
        }
        OutlinedButton(
            onClick = onDeleteCloudData,
            modifier = Modifier.fillMaxWidth().testTag("btn_delete_cloud_data"),
        ) {
            Text("${stringResource(R.string.action_delete)} (${stringResource(R.string.settings_cloud_sync)})")
        }
    } else {
        OutlinedButton(onClick = onSignIn, modifier = Modifier.fillMaxWidth().testTag("btn_sign_in_google")) {
            Text(stringResource(R.string.action_sign_in_google))
        }
    }
}
