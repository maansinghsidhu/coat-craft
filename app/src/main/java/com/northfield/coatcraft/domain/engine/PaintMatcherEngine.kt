package com.northfield.coatcraft.domain.engine

import com.northfield.coatcraft.domain.color.ColorSpaceMath
import com.northfield.coatcraft.domain.model.ColorMatchResult
import com.northfield.coatcraft.domain.model.PaintItem
import com.northfield.coatcraft.domain.model.PotStockState

object PaintMatcherEngine {
    fun findEquivalents(
        target: PaintItem,
        catalog: List<PaintItem>,
        ownedOnly: Boolean = false,
        excludeSameBrand: Boolean = true,
        limit: Int = 8,
    ): List<ColorMatchResult> {
        val targetLab = ColorSpaceMath.hexToLab(target.effectiveHex)
        return catalog
            .asSequence()
            .filter { it.id != target.id }
            .filter { !excludeSameBrand || it.brand != target.brand }
            .filter { !ownedOnly || it.stockState.isOwned }
            .map { candidate ->
                val candidateLab = ColorSpaceMath.hexToLab(candidate.effectiveHex)
                val dE = ColorSpaceMath.deltaE2000(targetLab, candidateLab)
                ColorMatchResult(
                    paint = candidate,
                    deltaE = dE,
                    tier = ColorSpaceMath.classifyDeltaE(dE),
                    sameFinish = candidate.finish == target.finish,
                )
            }
            .sortedWith(
                compareBy<ColorMatchResult> { it.deltaE }
                    .thenByDescending { it.sameFinish }
                    .thenBy { it.paint.name },
            )
            .take(limit)
            .toList()
    }

    fun findByHex(
        hex: String,
        catalog: List<PaintItem>,
        ownedOnly: Boolean = false,
        limit: Int = 6,
    ): List<ColorMatchResult> {
        val normalized = ColorSpaceMath.normalizeHex(hex) ?: return emptyList()
        val targetLab = ColorSpaceMath.hexToLab(normalized)
        return catalog
            .asSequence()
            .filter { !ownedOnly || it.stockState.isOwned }
            .map { candidate ->
                val dE = ColorSpaceMath.deltaE2000(targetLab, ColorSpaceMath.hexToLab(candidate.effectiveHex))
                ColorMatchResult(
                    paint = candidate,
                    deltaE = dE,
                    tier = ColorSpaceMath.classifyDeltaE(dE),
                    sameFinish = true,
                )
            }
            .sortedBy { it.deltaE }
            .take(limit)
            .toList()
    }

    fun nextStockState(current: PotStockState): PotStockState =
        when (current) {
            PotStockState.UNOWNED -> PotStockState.FULL
            PotStockState.FULL -> PotStockState.LOW
            PotStockState.LOW -> PotStockState.EMPTY
            PotStockState.EMPTY -> PotStockState.WISHLIST
            PotStockState.WISHLIST -> PotStockState.UNOWNED
        }
}
