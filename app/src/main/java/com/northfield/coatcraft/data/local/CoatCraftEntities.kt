package com.northfield.coatcraft.data.local

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation
import com.northfield.coatcraft.domain.model.ArmySquad
import com.northfield.coatcraft.domain.model.CoatStage
import com.northfield.coatcraft.domain.model.PaintBrand
import com.northfield.coatcraft.domain.model.PaintFinish
import com.northfield.coatcraft.domain.model.PaintItem
import com.northfield.coatcraft.domain.model.PaintRecipe
import com.northfield.coatcraft.domain.model.PotStockState
import com.northfield.coatcraft.domain.model.RecipeStep

@Entity(tableName = "paint_inventory")
data class PaintInventoryEntity(
    @PrimaryKey val id: String,
    val brand: String,
    val name: String,
    val code: String,
    val finish: String,
    val factoryHex: String,
    val calibratedHex: String?,
    val stockState: String,
    val notes: String,
    val updatedAtEpochMs: Long,
)

@Entity(tableName = "paint_recipes")
data class PaintRecipeEntity(
    @PrimaryKey val id: String,
    val name: String,
    val armyName: String,
    val targetSurface: String,
    val notes: String,
    val updatedAtEpochMs: Long,
)

@Entity(
    tableName = "recipe_steps",
    foreignKeys = [
        ForeignKey(
            entity = PaintRecipeEntity::class,
            parentColumns = ["id"],
            childColumns = ["recipeId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index(value = ["recipeId"])],
)
data class RecipeStepEntity(
    @PrimaryKey val id: String,
    val recipeId: String,
    val stepOrder: Int,
    val stage: String,
    val paintId: String?,
    val paintName: String,
    val paintBrand: String,
    val hex: String,
    val mixPartsA: Int,
    val mixPartsB: Int,
    val dilutionNote: String,
)

data class RecipeWithSteps(
    @Embedded val recipe: PaintRecipeEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "recipeId",
    )
    val steps: List<RecipeStepEntity>,
)

@Entity(tableName = "army_projects")
data class ArmyProjectEntity(
    @PrimaryKey val id: String,
    val name: String,
    val faction: String,
    val targetModels: Int,
    val primedModels: Int,
    val basecoatedModels: Int,
    val shadedModels: Int,
    val paintedModels: Int,
    val updatedAtEpochMs: Long,
)

fun PaintInventoryEntity.toDomain(): PaintItem = PaintItem(
    id = id,
    brand = runCatching { PaintBrand.valueOf(brand) }.getOrDefault(PaintBrand.CUSTOM),
    name = name,
    code = code,
    finish = runCatching { PaintFinish.valueOf(finish) }.getOrDefault(PaintFinish.BASE),
    factoryHex = factoryHex,
    calibratedHex = calibratedHex,
    stockState = runCatching { PotStockState.valueOf(stockState) }.getOrDefault(PotStockState.UNOWNED),
    notes = notes,
    updatedAtEpochMs = updatedAtEpochMs,
)

fun PaintItem.toEntity(): PaintInventoryEntity = PaintInventoryEntity(
    id = id,
    brand = brand.name,
    name = name,
    code = code,
    finish = finish.name,
    factoryHex = factoryHex,
    calibratedHex = calibratedHex,
    stockState = stockState.name,
    notes = notes,
    updatedAtEpochMs = updatedAtEpochMs,
)

fun RecipeStepEntity.toDomain(): RecipeStep = RecipeStep(
    id = id,
    recipeId = recipeId,
    stepOrder = stepOrder,
    stage = runCatching { CoatStage.valueOf(stage) }.getOrDefault(CoatStage.BASE),
    paintId = paintId,
    paintName = paintName,
    paintBrand = runCatching { PaintBrand.valueOf(paintBrand) }.getOrDefault(PaintBrand.CITADEL),
    hex = hex,
    mixPartsA = mixPartsA,
    mixPartsB = mixPartsB,
    dilutionNote = dilutionNote,
)

fun RecipeStep.toEntity(): RecipeStepEntity = RecipeStepEntity(
    id = id,
    recipeId = recipeId,
    stepOrder = stepOrder,
    stage = stage.name,
    paintId = paintId,
    paintName = paintName,
    paintBrand = paintBrand.name,
    hex = hex,
    mixPartsA = mixPartsA,
    mixPartsB = mixPartsB,
    dilutionNote = dilutionNote,
)

fun RecipeWithSteps.toDomain(): PaintRecipe = PaintRecipe(
    id = recipe.id,
    name = recipe.name,
    armyName = recipe.armyName,
    targetSurface = recipe.targetSurface,
    notes = recipe.notes,
    steps = steps.sortedBy { it.stepOrder }.map { it.toDomain() },
    updatedAtEpochMs = recipe.updatedAtEpochMs,
)

fun PaintRecipe.toEntity(): PaintRecipeEntity = PaintRecipeEntity(
    id = id,
    name = name,
    armyName = armyName,
    targetSurface = targetSurface,
    notes = notes,
    updatedAtEpochMs = updatedAtEpochMs,
)

fun ArmyProjectEntity.toDomain(): ArmySquad = ArmySquad(
    id = id,
    name = name,
    faction = faction,
    targetModels = targetModels,
    primedModels = primedModels,
    basecoatedModels = basecoatedModels,
    shadedModels = shadedModels,
    paintedModels = paintedModels,
    updatedAtEpochMs = updatedAtEpochMs,
)

fun ArmySquad.toEntity(): ArmyProjectEntity = ArmyProjectEntity(
    id = id,
    name = name,
    faction = faction,
    targetModels = targetModels,
    primedModels = primedModels,
    basecoatedModels = basecoatedModels,
    shadedModels = shadedModels,
    paintedModels = paintedModels,
    updatedAtEpochMs = updatedAtEpochMs,
)
