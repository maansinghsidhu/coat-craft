package com.northfield.coatcraft.data.ai

import android.content.Context
import android.graphics.Bitmap
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.content
import com.northfield.coatcraft.domain.model.CoatStage
import com.northfield.coatcraft.domain.model.PaintBrand
import com.northfield.coatcraft.domain.model.PaintItem
import com.northfield.coatcraft.domain.model.PaintRecipe
import com.northfield.coatcraft.domain.model.RecipeStep
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.UUID

data class AiSchemeSuggestion(
    val title: String,
    val summary: String,
    val isLiveGemini: Boolean,
    val identifiedPaintIds: List<String>,
    val suggestedRecipe: PaintRecipe,
)

class GeminiPaintAdvisor(private val context: Context) {
    fun isFirebaseConfigured(): Boolean =
        runCatching { FirebaseApp.getApps(context).isNotEmpty() }.getOrDefault(false)

    suspend fun generateOwnedPaintScheme(
        prompt: String,
        ownedPaints: List<PaintItem>,
        allPaints: List<PaintItem>,
        photo: Bitmap? = null,
    ): AiSchemeSuggestion = withContext(Dispatchers.IO) {
        val pool = ownedPaints.ifEmpty { allPaints.take(6) }
        val poolSummary = pool.joinToString("\n") {
            "- ${it.id}: [${it.brand.displayName}] ${it.name} (${it.code}, ${it.finish.name}, ${it.effectiveHex})"
        }

        if (isFirebaseConfigured()) {
            val liveText = runCatching {
                val model = Firebase.ai.generativeModel("gemini-2.5-flash")
                val instruction = buildString {
                    appendLine("You are CoatCraft's tabletop miniature painting advisor.")
                    appendLine("User request: ${prompt.ifBlank { "Suggest a 4-step painting recipe." }}")
                    appendLine("Use ONLY paints from this Owned Inventory list:")
                    appendLine(poolSummary)
                    appendLine("Return concise step-by-step recipe notes citing exact paint names from the list.")
                }
                val response = if (photo != null) {
                    model.generateContent(
                        content {
                            image(photo)
                            text(instruction)
                        },
                    )
                } else {
                    model.generateContent(instruction)
                }
                response.text?.trim()
            }.getOrNull()

            if (!liveText.isNullOrBlank()) {
                val matched = pool.filter { paint ->
                    liveText.contains(paint.name, ignoreCase = true)
                }.ifEmpty { pool.take(4) }
                val recipe = buildRecipeFromPaints(
                    title = prompt.ifBlank { "Gemini Bench Scheme" }.take(38),
                    notes = liveText.take(420),
                    paints = matched.take(4),
                )
                return@withContext AiSchemeSuggestion(
                    title = recipe.name,
                    summary = liveText,
                    isLiveGemini = true,
                    identifiedPaintIds = matched.map { it.id },
                    suggestedRecipe = recipe,
                )
            }
        }

        buildOfflineDeterministicSuggestion(
            prompt = prompt,
            ownedPaints = pool,
            isRackImport = photo != null && prompt.contains("rack", ignoreCase = true),
        )
    }

    private fun buildOfflineDeterministicSuggestion(
        prompt: String,
        ownedPaints: List<PaintItem>,
        isRackImport: Boolean,
    ): AiSchemeSuggestion {
        val keywords = prompt.lowercase()
        val chosen = ownedPaints
            .sortedByDescending { paint ->
                val nameHit = if (keywords.contains(paint.name.lowercase().substringBefore(" "))) 3 else 0
                val brandHit = if (keywords.contains(paint.brand.displayName.lowercase())) 2 else 0
                nameHit + brandHit
            }
            .take(4)

        val title = when {
            isRackImport -> "Rack Shelf Import (${chosen.size} pots)"
            prompt.isNotBlank() -> prompt.trim().take(36)
            else -> "Owned-Bench Tabletop Scheme"
        }

        val summary = buildString {
            appendLine("Offline deterministic preview (connect Firebase + network for live Gemini 2.5 Flash):")
            chosen.forEachIndexed { idx, paint ->
                appendLine("${idx + 1}. [${paint.brand.displayName}] ${paint.name} (${paint.effectiveHex})")
            }
        }.trim()

        val recipe = buildRecipeFromPaints(
            title = title,
            notes = summary,
            paints = chosen,
        )

        return AiSchemeSuggestion(
            title = title,
            summary = summary,
            isLiveGemini = false,
            identifiedPaintIds = chosen.map { it.id },
            suggestedRecipe = recipe,
        )
    }

    private fun buildRecipeFromPaints(
        title: String,
        notes: String,
        paints: List<PaintItem>,
    ): PaintRecipe {
        val recipeId = "recipe_${UUID.randomUUID().toString().take(8)}"
        val stages = listOf(CoatStage.PRIMER, CoatStage.BASE, CoatStage.WASH, CoatStage.HIGHLIGHT)
        val steps = paints.mapIndexed { idx, paint ->
            val stage = stages.getOrElse(idx) { CoatStage.HIGHLIGHT }
            RecipeStep(
                id = "${recipeId}_s$idx",
                recipeId = recipeId,
                stepOrder = idx,
                stage = stage,
                paintId = paint.id,
                paintName = paint.name,
                paintBrand = paint.brand,
                hex = paint.effectiveHex,
                mixPartsA = 1,
                mixPartsB = 0,
                dilutionNote = "Thin 2:1 with water or Lahmian Medium",
            )
        }
        return PaintRecipe(
            id = recipeId,
            name = title,
            armyName = "AI Workbench",
            targetSurface = if (steps.isNotEmpty()) "Primary Armor" else "General",
            notes = notes,
            steps = steps.ifEmpty {
                listOf(
                    RecipeStep(
                        id = "${recipeId}_s0",
                        recipeId = recipeId,
                        stepOrder = 0,
                        stage = CoatStage.BASE,
                        paintId = null,
                        paintName = "Neutral Basecoat",
                        paintBrand = PaintBrand.CUSTOM,
                        hex = "#8F5111",
                        dilutionNote = "2 thin coats",
                    ),
                )
            },
            updatedAtEpochMs = System.currentTimeMillis(),
        )
    }
}
