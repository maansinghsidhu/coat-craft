package com.northfield.coatcraft.domain.engine

import com.northfield.coatcraft.domain.model.CoatStage
import com.northfield.coatcraft.domain.model.PaintBrand
import com.northfield.coatcraft.domain.model.PaintItem
import com.northfield.coatcraft.domain.model.PaintRecipe
import com.northfield.coatcraft.domain.model.PotStockState
import com.northfield.coatcraft.domain.model.RecipeStep

object CsvSanitizer {
    private val formulaPrefixes = setOf('=', '+', '-', '@', '\t', '\r')

    fun escapeCell(raw: String): String {
        val neutralized = if (raw.isNotEmpty() && raw[0] in formulaPrefixes) "'$raw" else raw
        val escaped = neutralized.replace("\"", "\"\"")
        return "\"$escaped\""
    }

    fun parseCsvLine(line: String): List<String> {
        val out = mutableListOf<String>()
        val current = StringBuilder()
        var inQuotes = false
        var i = 0
        while (i < line.length) {
            val c = line[i]
            if (inQuotes) {
                if (c == '"' && i + 1 < line.length && line[i + 1] == '"') {
                    current.append('"')
                    i += 2
                    continue
                } else if (c == '"') {
                    inQuotes = false
                } else {
                    current.append(c)
                }
            } else {
                when (c) {
                    '"' -> inQuotes = true
                    ',' -> {
                        out.add(current.toString())
                        current.clear()
                    }
                    else -> current.append(c)
                }
            }
            i++
        }
        out.add(current.toString())
        return out
    }
}

object RecipeDagEngine {
    const val MAX_IMPORT_BYTES = 512 * 1024
    const val MAX_IMPORT_ROWS = 2000

    fun missingPaintsForRecipe(recipe: PaintRecipe, catalog: List<PaintItem>): List<RecipeStep> {
        val byId = catalog.associateBy { it.id }
        return recipe.steps.filter { step ->
            val paint = step.paintId?.let { byId[it] }
            paint == null || !paint.stockState.isOwned
        }
    }

    fun reorderSteps(steps: List<RecipeStep>, fromIndex: Int, toIndex: Int): List<RecipeStep> {
        if (fromIndex !in steps.indices || toIndex !in steps.indices || fromIndex == toIndex) {
            return steps
        }
        val mutable = steps.toMutableList()
        val moved = mutable.removeAt(fromIndex)
        mutable.add(toIndex, moved)
        return mutable.mapIndexed { idx, step -> step.copy(stepOrder = idx) }
    }

    fun sortCanonically(steps: List<RecipeStep>): List<RecipeStep> =
        steps
            .sortedWith(compareBy<RecipeStep> { it.stage.canonicalOrder }.thenBy { it.stepOrder })
            .mapIndexed { idx, step -> step.copy(stepOrder = idx) }

    fun validateStageOrder(steps: List<RecipeStep>): Boolean {
        if (steps.isEmpty()) return true
        val primerIdx = steps.indexOfFirst { it.stage == CoatStage.PRIMER }
        val highlightIdx = steps.indexOfFirst { it.stage == CoatStage.HIGHLIGHT }
        if (primerIdx >= 0 && highlightIdx >= 0 && primerIdx > highlightIdx) return false
        return true
    }

    fun buildShoppingListText(
        catalog: List<PaintItem>,
        recipes: List<PaintRecipe>,
    ): String {
        val neededFromInventory = catalog.filter { it.stockState.needsShopping }
        val byId = catalog.associateBy { it.id }
        val missingFromRecipes = recipes
            .flatMap { it.steps }
            .mapNotNull { step -> step.paintId?.let { byId[it] } }
            .filter { !it.stockState.isOwned }
            .distinctBy { it.id }
        val combined = (neededFromInventory + missingFromRecipes).distinctBy { it.id }
        if (combined.isEmpty()) return "CoatCraft Shopping List: All tracked paints are FULL in your bench."
        val header = "CoatCraft Shopping List (${combined.size} pots):"
        val rows = combined.map { paint ->
            "- [${paint.brand.displayName}] ${paint.name} (${paint.code}) — ${paint.stockState.name}"
        }
        return (listOf(header) + rows).joinToString("\n")
    }

    fun exportInventoryCsv(catalog: List<PaintItem>): String {
        val header = "id,brand,name,code,finish,factory_hex,calibrated_hex,stock_state,notes"
        val rows = catalog.map { item ->
            listOf(
                CsvSanitizer.escapeCell(item.id),
                CsvSanitizer.escapeCell(item.brand.name),
                CsvSanitizer.escapeCell(item.name),
                CsvSanitizer.escapeCell(item.code),
                CsvSanitizer.escapeCell(item.finish.name),
                CsvSanitizer.escapeCell(item.factoryHex),
                CsvSanitizer.escapeCell(item.calibratedHex ?: ""),
                CsvSanitizer.escapeCell(item.stockState.name),
                CsvSanitizer.escapeCell(item.notes),
            ).joinToString(",")
        }
        return (listOf(header) + rows).joinToString("\n")
    }

    fun parseInventoryImportCsv(rawCsv: String): List<Pair<String, PotStockState>> {
        if (rawCsv.toByteArray(Charsets.UTF_8).size > MAX_IMPORT_BYTES) {
            throw IllegalArgumentException("Import file exceeds 512 KB limit.")
        }
        val lines = rawCsv.lineSequence().filter { it.isNotBlank() }.take(MAX_IMPORT_ROWS + 1).toList()
        if (lines.size > MAX_IMPORT_ROWS) {
            throw IllegalArgumentException("Import exceeds $MAX_IMPORT_ROWS rows.")
        }
        val updates = mutableListOf<Pair<String, PotStockState>>()
        for (line in lines.drop(1)) {
            val cols = CsvSanitizer.parseCsvLine(line)
            if (cols.size >= 8) {
                val id = cols[0].trim().removePrefix("'")
                val state = runCatching { PotStockState.valueOf(cols[7].trim().uppercase()) }.getOrNull()
                if (id.isNotBlank() && state != null) {
                    updates.add(id to state)
                }
            }
        }
        return updates
    }

    fun defaultStarterRecipes(): List<PaintRecipe> = listOf(
        PaintRecipe(
            id = "recipe_crimson_vanguard",
            name = "Crimson Vanguard Armor",
            armyName = "Blood Templars",
            targetSurface = "Ceramite Plate",
            notes = "Two thin basecoats over warm bone primer.",
            steps = listOf(
                RecipeStep(
                    id = "step_cv_1",
                    recipeId = "recipe_crimson_vanguard",
                    stepOrder = 0,
                    stage = CoatStage.PRIMER,
                    paintId = "gw_wraithbone",
                    paintName = "Wraithbone",
                    paintBrand = PaintBrand.CITADEL,
                    hex = "#E8DFC8",
                    dilutionNote = "Smooth rattlecan or airbrush prime",
                ),
                RecipeStep(
                    id = "step_cv_2",
                    recipeId = "recipe_crimson_vanguard",
                    stepOrder = 1,
                    stage = CoatStage.BASE,
                    paintId = "gw_mephiston_red",
                    paintName = "Mephiston Red",
                    paintBrand = PaintBrand.CITADEL,
                    hex = "#9A1115",
                    dilutionNote = "2 thin coats (2:1 paint to water)",
                ),
                RecipeStep(
                    id = "step_cv_3",
                    recipeId = "recipe_crimson_vanguard",
                    stepOrder = 2,
                    stage = CoatStage.WASH,
                    paintId = "gw_nuln_oil",
                    paintName = "Nuln Oil",
                    paintBrand = PaintBrand.CITADEL,
                    hex = "#1E1D1B",
                    dilutionNote = "Pin-wash panel recesses only",
                ),
                RecipeStep(
                    id = "step_cv_4",
                    recipeId = "recipe_crimson_vanguard",
                    stepOrder = 3,
                    stage = CoatStage.HIGHLIGHT,
                    paintId = "gw_evil_sunz",
                    paintName = "Evil Sunz Scarlet",
                    paintBrand = PaintBrand.CITADEL,
                    hex = "#C01411",
                    dilutionNote = "Crisp edge highlight on upper armor",
                ),
            ),
            updatedAtEpochMs = 1_700_000_000_000L,
        ),
        PaintRecipe(
            id = "recipe_gilded_relic",
            name = "Aged Brass & Relic Steel",
            armyName = "Storm Wardens",
            targetSurface = "Trim & Weapons",
            notes = "Warm metallic trim with sepia patina.",
            steps = listOf(
                RecipeStep(
                    id = "step_gr_1",
                    recipeId = "recipe_gilded_relic",
                    stepOrder = 0,
                    stage = CoatStage.PRIMER,
                    paintId = "gw_abaddon_black",
                    paintName = "Abaddon Black",
                    paintBrand = PaintBrand.CITADEL,
                    hex = "#231F20",
                    dilutionNote = "Dark metallic undercoat",
                ),
                RecipeStep(
                    id = "step_gr_2",
                    recipeId = "recipe_gilded_relic",
                    stepOrder = 1,
                    stage = CoatStage.BASE,
                    paintId = "gw_leadbelcher",
                    paintName = "Leadbelcher",
                    paintBrand = PaintBrand.CITADEL,
                    hex = "#6D7378",
                    dilutionNote = "Even coverage on steel blades",
                ),
                RecipeStep(
                    id = "step_gr_3",
                    recipeId = "recipe_gilded_relic",
                    stepOrder = 2,
                    stage = CoatStage.WASH,
                    paintId = "gw_agrax_earthshade",
                    paintName = "Agrax Earthshade",
                    paintBrand = PaintBrand.CITADEL,
                    hex = "#543F2B",
                    dilutionNote = "Wash trim and rivets",
                ),
                RecipeStep(
                    id = "step_gr_4",
                    recipeId = "recipe_gilded_relic",
                    stepOrder = 3,
                    stage = CoatStage.HIGHLIGHT,
                    paintId = "gw_retributor_armour",
                    paintName = "Retributor Armour",
                    paintBrand = PaintBrand.CITADEL,
                    hex = "#C3942A",
                    dilutionNote = "Pick out raised trim edges",
                ),
            ),
            updatedAtEpochMs = 1_700_000_000_000L,
        ),
    )
}
