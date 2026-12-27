package com.northfield.coatcraft.domain.model

import kotlinx.serialization.Serializable

@Serializable
enum class PaintBrand(val displayName: String, val shortCode: String) {
    CITADEL("Citadel", "GW"),
    VALLEJO("Vallejo", "VMC"),
    ARMY_PAINTER("Army Painter", "AP"),
    AK_3RD_GEN("AK 3rd Gen", "AK"),
    PRO_ACRYL("Pro Acryl", "PA"),
    CUSTOM("Custom Mix", "MIX"),
}

@Serializable
enum class PaintFinish {
    BASE,
    LAYER,
    SHADE,
    CONTRAST,
    METALLIC,
    TECHNICAL,
}

@Serializable
enum class PotStockState {
    FULL,
    LOW,
    EMPTY,
    WISHLIST,
    UNOWNED,
    ;

    val isOwned: Boolean
        get() = this == FULL || this == LOW

    val needsShopping: Boolean
        get() = this == LOW || this == EMPTY || this == WISHLIST
}

@Serializable
enum class CoatStage(val canonicalOrder: Int) {
    PRIMER(0),
    BASE(1),
    WASH(2),
    DRYBRUSH(3),
    HIGHLIGHT(4),
    GLAZE(5),
    TECHNICAL(6),
}

@Serializable
enum class AppTier {
    FREE,
    PRO,
}

@Serializable
enum class DeltaETier {
    EXACT,
    CLOSE,
    SHIFT,
    DISTANT,
}

@Serializable
data class PaintItem(
    val id: String,
    val brand: PaintBrand,
    val name: String,
    val code: String,
    val finish: PaintFinish,
    val factoryHex: String,
    val calibratedHex: String? = null,
    val stockState: PotStockState = PotStockState.UNOWNED,
    val notes: String = "",
    val updatedAtEpochMs: Long = 0L,
) {
    val effectiveHex: String
        get() = calibratedHex ?: factoryHex

    val isCalibrated: Boolean
        get() = calibratedHex != null && !calibratedHex.equals(factoryHex, ignoreCase = true)
}

data class ColorMatchResult(
    val paint: PaintItem,
    val deltaE: Double,
    val tier: DeltaETier,
    val sameFinish: Boolean,
)

@Serializable
data class RecipeStep(
    val id: String,
    val recipeId: String,
    val stepOrder: Int,
    val stage: CoatStage,
    val paintId: String?,
    val paintName: String,
    val paintBrand: PaintBrand,
    val hex: String,
    val mixPartsA: Int = 1,
    val mixPartsB: Int = 0,
    val dilutionNote: String = "",
)

@Serializable
data class PaintRecipe(
    val id: String,
    val name: String,
    val armyName: String,
    val targetSurface: String,
    val notes: String = "",
    val steps: List<RecipeStep> = emptyList(),
    val updatedAtEpochMs: Long = 0L,
)

@Serializable
data class ArmySquad(
    val id: String,
    val name: String,
    val faction: String,
    val targetModels: Int,
    val primedModels: Int = 0,
    val basecoatedModels: Int = 0,
    val shadedModels: Int = 0,
    val paintedModels: Int = 0,
    val updatedAtEpochMs: Long = 0L,
) {
    val completionPercent: Int
        get() = if (targetModels <= 0) 0 else ((paintedModels * 100f) / targetModels).toInt().coerceIn(0, 100)
}
