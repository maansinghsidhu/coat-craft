package com.northfield.coatcraft

import com.northfield.coatcraft.domain.catalog.PaintCatalog
import com.northfield.coatcraft.domain.color.ColorSpaceMath
import com.northfield.coatcraft.domain.engine.ArmyRollupEngine
import com.northfield.coatcraft.domain.engine.CsvSanitizer
import com.northfield.coatcraft.domain.engine.PaintMatcherEngine
import com.northfield.coatcraft.domain.engine.RecipeDagEngine
import com.northfield.coatcraft.domain.model.ArmySquad
import com.northfield.coatcraft.domain.model.DeltaETier
import com.northfield.coatcraft.domain.model.PotStockState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CoatCraftDomainTest {
    @Test
    fun deltaE2000_identicalColorsReturnZero() {
        val de = ColorSpaceMath.deltaEBetweenHex("#9A1115", "#9A1115")
        assertEquals(0.0, de, 1e-6)
        assertEquals(DeltaETier.EXACT, ColorSpaceMath.classifyDeltaE(de))
    }

    @Test
    fun deltaE2000_ranksCrossBrandRedCloserThanBlue() {
        val catalog = PaintCatalog.defaultPaints()
        val mephiston = catalog.first { it.id == "gw_mephiston_red" }
        val matches = PaintMatcherEngine.findEquivalents(
            target = mephiston,
            catalog = catalog,
            ownedOnly = false,
            excludeSameBrand = true,
            limit = 5,
        )
        assertTrue(matches.isNotEmpty())
        val topMatch = matches.first()
        assertTrue(topMatch.deltaE < 6.0)
        assertTrue(
            topMatch.paint.name.contains("Red", ignoreCase = true) ||
                topMatch.paint.name.contains("Dragon", ignoreCase = true),
        )
    }

    @Test
    fun normalizeHex_validatesAndUppercases() {
        assertEquals("#8F5111", ColorSpaceMath.normalizeHex(" 8f5111 "))
        assertEquals("#C67D30", ColorSpaceMath.normalizeHex("#c67d30"))
        assertNull(ColorSpaceMath.normalizeHex("#12345"))
        assertNull(ColorSpaceMath.normalizeHex("GGGGGG"))
    }

    @Test
    fun stockStateMachine_cyclesThroughAllStates() {
        var state = PotStockState.UNOWNED
        state = PaintMatcherEngine.nextStockState(state)
        assertEquals(PotStockState.FULL, state)
        state = PaintMatcherEngine.nextStockState(state)
        assertEquals(PotStockState.LOW, state)
        state = PaintMatcherEngine.nextStockState(state)
        assertEquals(PotStockState.EMPTY, state)
        state = PaintMatcherEngine.nextStockState(state)
        assertEquals(PotStockState.WISHLIST, state)
        state = PaintMatcherEngine.nextStockState(state)
        assertEquals(PotStockState.UNOWNED, state)
    }

    @Test
    fun recipeDag_reordersStepsAndDetectsMissingPaints() {
        val catalog = PaintCatalog.defaultPaints()
        val starter = RecipeDagEngine.defaultStarterRecipes().first()
        val reordered = RecipeDagEngine.reorderSteps(starter.steps, 0, 2)
        assertEquals(starter.steps[0].id, reordered[2].id)
        assertEquals(listOf(0, 1, 2, 3), reordered.map { it.stepOrder })

        val missing = RecipeDagEngine.missingPaintsForRecipe(starter, catalog)
        assertEquals(0, missing.size)
    }

    @Test
    fun csvSanitizer_neutralizesFormulaInjectionAndBoundsImport() {
        assertEquals("\"'=CMD('calc')\"", CsvSanitizer.escapeCell("=CMD('calc')"))
        assertEquals("\"'+1+1\"", CsvSanitizer.escapeCell("+1+1"))
        assertEquals("\"'-2\"", CsvSanitizer.escapeCell("-2"))
        assertEquals("\"'@SUM(A1)\"", CsvSanitizer.escapeCell("@SUM(A1)"))

        val catalog = PaintCatalog.defaultPaints().take(3)
        val csv = RecipeDagEngine.exportInventoryCsv(catalog)
        val parsed = RecipeDagEngine.parseInventoryImportCsv(csv)
        assertEquals(3, parsed.size)
        assertEquals(catalog[0].id, parsed[0].first)
        assertEquals(catalog[0].stockState, parsed[0].second)
    }

    @Test(expected = IllegalArgumentException::class)
    fun csvImport_rejectsOversizedPayload() {
        val huge = "a".repeat(RecipeDagEngine.MAX_IMPORT_BYTES + 128)
        RecipeDagEngine.parseInventoryImportCsv(huge)
    }

    @Test
    fun armyRollup_computesCompletionAndBacklog() {
        val empty = ArmyRollupEngine.summarize(emptyList())
        assertEquals(0, empty.totalModels)
        assertEquals(0, empty.completionPercent)

        val squads = listOf(
            ArmySquad("1", "Alpha", "Faction", targetModels = 10, paintedModels = 5),
            ArmySquad("2", "Beta", "Faction", targetModels = 10, paintedModels = 10),
        )
        val summary = ArmyRollupEngine.summarize(squads, activeWeeks = 3)
        assertEquals(20, summary.totalModels)
        assertEquals(15, summary.totalPainted)
        assertEquals(75, summary.completionPercent)
        assertEquals(5, summary.backlogRemaining)
        assertEquals(5.0, summary.weeklyVelocityModels, 1e-6)
        assertFalse(summary.totalModels == 0)
        assertNotNull(ArmyRollupEngine.defaultStarterSquads().firstOrNull())
    }
}
