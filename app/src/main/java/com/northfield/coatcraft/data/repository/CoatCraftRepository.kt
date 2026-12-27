package com.northfield.coatcraft.data.repository

import android.content.Context
import androidx.room.Room
import com.northfield.coatcraft.data.local.CoatCraftDatabase
import com.northfield.coatcraft.data.local.toDomain
import com.northfield.coatcraft.data.local.toEntity
import com.northfield.coatcraft.data.preferences.BenchSettings
import com.northfield.coatcraft.data.preferences.CoatCraftPreferences
import com.northfield.coatcraft.domain.catalog.PaintCatalog
import com.northfield.coatcraft.domain.engine.ArmyRollupEngine
import com.northfield.coatcraft.domain.engine.RecipeDagEngine
import com.northfield.coatcraft.domain.model.ArmySquad
import com.northfield.coatcraft.domain.model.PaintBrand
import com.northfield.coatcraft.domain.model.PaintFinish
import com.northfield.coatcraft.domain.model.PaintItem
import com.northfield.coatcraft.domain.model.PaintRecipe
import com.northfield.coatcraft.domain.model.PotStockState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID

class CoatCraftRepository(
    context: Context,
    private val preferences: CoatCraftPreferences,
) {
    private val db: CoatCraftDatabase = Room.databaseBuilder(
        context.applicationContext,
        CoatCraftDatabase::class.java,
        "coatcraft.db",
    ).build()

    private val dao = db.coatCraftDao()

    val paintsFlow: Flow<List<PaintItem>> =
        dao.observePaints().map { list -> list.map { it.toDomain() } }

    val recipesFlow: Flow<List<PaintRecipe>> =
        dao.observeRecipes().map { list -> list.map { it.toDomain() } }

    val squadsFlow: Flow<List<ArmySquad>> =
        dao.observeSquads().map { list -> list.map { it.toDomain() } }

    val settingsFlow: Flow<BenchSettings> = preferences.settingsFlow

    suspend fun ensureSeeded() {
        if (dao.countPaints() == 0) {
            dao.upsertPaints(PaintCatalog.defaultPaints().map { it.toEntity() })
        }
        if (dao.countRecipes() == 0) {
            for (recipe in RecipeDagEngine.defaultStarterRecipes()) {
                dao.saveRecipeWithSteps(
                    recipe = recipe.toEntity(),
                    steps = recipe.steps.map { it.toEntity() },
                )
            }
        }
        if (dao.countSquads() == 0) {
            dao.upsertSquads(ArmyRollupEngine.defaultStarterSquads().map { it.toEntity() })
        }
    }

    suspend fun updatePaint(paint: PaintItem) {
        dao.upsertPaint(paint.copy(updatedAtEpochMs = System.currentTimeMillis()).toEntity())
    }

    suspend fun addCustomPaint(
        name: String,
        code: String,
        hex: String,
        finish: PaintFinish,
        stockState: PotStockState,
    ) {
        val item = PaintItem(
            id = "custom_${UUID.randomUUID().toString().take(8)}",
            brand = PaintBrand.CUSTOM,
            name = name.trim(),
            code = code.trim().ifBlank { "CUSTOM" },
            finish = finish,
            factoryHex = hex,
            stockState = stockState,
            updatedAtEpochMs = System.currentTimeMillis(),
        )
        dao.upsertPaint(item.toEntity())
    }

    suspend fun applyInventoryUpdates(updates: List<Pair<String, PotStockState>>) {
        val existing = dao.getAllPaintsOnce().associateBy { it.id }
        val changed = updates.mapNotNull { (id, state) ->
            existing[id]?.copy(
                stockState = state.name,
                updatedAtEpochMs = System.currentTimeMillis(),
            )
        }
        if (changed.isNotEmpty()) {
            dao.upsertPaints(changed)
        }
    }

    suspend fun saveRecipe(recipe: PaintRecipe) {
        val stamped = recipe.copy(updatedAtEpochMs = System.currentTimeMillis())
        dao.saveRecipeWithSteps(
            recipe = stamped.toEntity(),
            steps = stamped.steps.map { it.toEntity() },
        )
    }

    suspend fun deleteRecipe(recipeId: String) {
        dao.deleteRecipe(recipeId)
    }

    suspend fun saveSquad(squad: ArmySquad) {
        dao.upsertSquad(squad.copy(updatedAtEpochMs = System.currentTimeMillis()).toEntity())
    }

    suspend fun deleteSquad(squadId: String) {
        dao.deleteSquad(squadId)
    }

    suspend fun readAllSnapshot(): Triple<List<PaintItem>, List<PaintRecipe>, List<ArmySquad>> =
        Triple(
            dao.getAllPaintsOnce().map { it.toDomain() },
            dao.getAllRecipesOnce().map { it.toDomain() },
            dao.getAllSquadsOnce().map { it.toDomain() },
        )

    suspend fun setDynamicColorEnabled(enabled: Boolean) = preferences.setDynamicColorEnabled(enabled)

    suspend fun setDebugProPreview(enabled: Boolean) = preferences.setDebugProPreview(enabled)

    suspend fun recordSyncMetadata(email: String, epochMs: Long) =
        preferences.recordSyncMetadata(email, epochMs)

    suspend fun clearSyncMetadata() = preferences.clearSyncMetadata()
}
