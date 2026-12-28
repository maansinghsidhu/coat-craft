package com.northfield.coatcraft.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

private val Context.coatCraftDataStore: DataStore<Preferences> by preferencesDataStore(name = "coatcraft_prefs")

data class BenchSettings(
    val dynamicColorEnabled: Boolean = false,
    val debugProPreview: Boolean = false,
    val lastSyncedEpochMs: Long = 0L,
    val signedInEmail: String = "",
)

class CoatCraftPreferences(private val context: Context) {
    private val keyDynamicColor = booleanPreferencesKey("dynamic_color_enabled")
    private val keyDebugProPreview = booleanPreferencesKey("debug_pro_preview")
    private val keyLastSynced = longPreferencesKey("last_synced_epoch_ms")
    private val keySignedInEmail = stringPreferencesKey("signed_in_email")

    val settingsFlow: Flow<BenchSettings> = context.coatCraftDataStore.data.map { prefs ->
        BenchSettings(
            dynamicColorEnabled = prefs[keyDynamicColor] ?: false,
            debugProPreview = prefs[keyDebugProPreview] ?: false,
            lastSyncedEpochMs = prefs[keyLastSynced] ?: 0L,
            signedInEmail = prefs[keySignedInEmail] ?: "",
        )
    }

    suspend fun setDynamicColorEnabled(enabled: Boolean) {
        withContext(Dispatchers.IO) {
            context.coatCraftDataStore.edit { prefs ->
                prefs[keyDynamicColor] = enabled
            }
        }
    }

    suspend fun setDebugProPreview(enabled: Boolean) {
        withContext(Dispatchers.IO) {
            context.coatCraftDataStore.edit { prefs ->
                prefs[keyDebugProPreview] = enabled
            }
        }
    }

    suspend fun recordSyncMetadata(email: String, syncedAtMs: Long) {
        withContext(Dispatchers.IO) {
            context.coatCraftDataStore.edit { prefs ->
                prefs[keySignedInEmail] = email
                prefs[keyLastSynced] = syncedAtMs
            }
        }
    }

    suspend fun clearSyncMetadata() {
        withContext(Dispatchers.IO) {
            context.coatCraftDataStore.edit { prefs ->
                prefs[keySignedInEmail] = ""
                prefs[keyLastSynced] = 0L
            }
        }
    }

    suspend fun readSnapshot(): BenchSettings =
        withContext(Dispatchers.IO) {
            settingsFlow.first()
        }
}
