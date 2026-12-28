package com.northfield.coatcraft.domain.engine

import com.northfield.coatcraft.domain.model.ArmySquad
import kotlin.math.max

data class ArmySummaryMetrics(
    val totalModels: Int,
    val totalPainted: Int,
    val totalPrimed: Int,
    val totalBasecoated: Int,
    val totalShaded: Int,
    val completionPercent: Int,
    val backlogRemaining: Int,
    val weeklyVelocityModels: Double,
)

object ArmyRollupEngine {
    fun summarize(squads: List<ArmySquad>, activeWeeks: Int = 4): ArmySummaryMetrics {
        if (squads.isEmpty()) {
            return ArmySummaryMetrics(
                totalModels = 0,
                totalPainted = 0,
                totalPrimed = 0,
                totalBasecoated = 0,
                totalShaded = 0,
                completionPercent = 0,
                backlogRemaining = 0,
                weeklyVelocityModels = 0.0,
            )
        }
        val target = squads.sumOf { it.targetModels.coerceAtLeast(0) }
        val painted = squads.sumOf { it.paintedModels.coerceIn(0, it.targetModels.coerceAtLeast(0)) }
        val primed = squads.sumOf { it.primedModels.coerceIn(0, it.targetModels.coerceAtLeast(0)) }
        val basecoated = squads.sumOf { it.basecoatedModels.coerceIn(0, it.targetModels.coerceAtLeast(0)) }
        val shaded = squads.sumOf { it.shadedModels.coerceIn(0, it.targetModels.coerceAtLeast(0)) }
        val pct = if (target <= 0) 0 else ((painted * 100f) / target).toInt().coerceIn(0, 100)
        val backlog = (target - painted).coerceAtLeast(0)
        val velocity = painted.toDouble() / max(1, activeWeeks)

        return ArmySummaryMetrics(
            totalModels = target,
            totalPainted = painted,
            totalPrimed = primed,
            totalBasecoated = basecoated,
            totalShaded = shaded,
            completionPercent = pct,
            backlogRemaining = backlog,
            weeklyVelocityModels = velocity,
        )
    }

    fun defaultStarterSquads(): List<ArmySquad> = listOf(
        ArmySquad(
            id = "squad_vanguard_intercessors",
            name = "Vanguard Intercessors",
            faction = "Blood Templars",
            targetModels = 10,
            primedModels = 10,
            basecoatedModels = 8,
            shadedModels = 6,
            paintedModels = 5,
            updatedAtEpochMs = 1_700_000_000_000L,
        ),
        ArmySquad(
            id = "squad_blade_veterans",
            name = "Relic Blade Veterans",
            faction = "Storm Wardens",
            targetModels = 5,
            primedModels = 5,
            basecoatedModels = 5,
            shadedModels = 4,
            paintedModels = 3,
            updatedAtEpochMs = 1_700_000_000_000L,
        ),
    )
}
