package com.northfield.coatcraft

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.printToString
import androidx.test.core.app.ApplicationProvider
import com.northfield.coatcraft.data.export.CoatCraftExporters
import com.northfield.coatcraft.domain.catalog.PaintCatalog
import com.northfield.coatcraft.domain.engine.ArmyRollupEngine
import com.northfield.coatcraft.domain.engine.RecipeDagEngine
import com.northfield.coatcraft.domain.model.AppTier
import com.northfield.coatcraft.ui.CoatCraftApp
import com.northfield.coatcraft.ui.CoatCraftViewModel
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class CoatCraftUiTest {
    @get:Rule
    val composeRule = createComposeRule()

    private fun launchApp(): CoatCraftViewModel {
        val app = ApplicationProvider.getApplicationContext<CoatCraftApplication>()
        val viewModel = CoatCraftViewModel(app)
        composeRule.setContent {
            CoatCraftApp(viewModel = viewModel)
        }
        return viewModel
    }

    private fun waitForTag(
        tag: String,
        viewModel: CoatCraftViewModel? = null,
        timeoutMillis: Long = 5_000L,
    ) {
        try {
            composeRule.waitUntil(timeoutMillis = timeoutMillis) {
                composeRule.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()
            }
        } catch (err: Throwable) {
            val st = viewModel?.uiState?.value
            val summary = "mode=${st?.mode}, tier=${st?.tier}, paywall=${st?.showPaywall}, ai=${st?.showAiSheet}"
            val tree = runCatching { composeRule.onRoot(useUnmergedTree = true).printToString() }.getOrDefault("")
            throw AssertionError("Timed out waiting for tag '$tag' ($summary).\n$tree", err)
        }
    }

    @Test
    fun mainActivity_launchesWithoutCrashing() {
        val controller = Robolectric.buildActivity(MainActivity::class.java).setup()
        assertNotNull(controller.get())
    }

    @Test
    fun matrixSearchAndDeltaEMatchSheet_rendersAndCalibrates() {
        val vm = launchApp()
        waitForTag("paint_matrix_grid", vm, timeoutMillis = 10_000L)
        composeRule.onNodeWithTag("input_paint_search").performTextReplacement("Mephiston")
        waitForTag("paint_card_gw_mephiston_red", vm)
        composeRule.onNodeWithTag("paint_card_gw_mephiston_red").assertIsDisplayed().performClick()

        waitForTag("delta_e_wheel_canvas", vm)
        composeRule.onNodeWithTag("delta_e_wheel_canvas").assertIsDisplayed()
        composeRule.onNodeWithTag("input_calibrate_hex").performScrollTo().performTextReplacement("#A31418")
        composeRule.onNodeWithTag("btn_apply_hex").performScrollTo().performClick()
        composeRule.onNodeWithTag("btn_close_match_sheet").performClick()
    }

    @Test
    fun recipeWorkbenchAndArmyProgress_workEndToEnd() {
        val vm = launchApp()
        waitForTag("tab_recipes", vm, timeoutMillis = 10_000L)
        composeRule.onNodeWithTag("tab_recipes").performClick()

        waitForTag("layered_coat_stack_canvas", vm)
        composeRule.onNodeWithTag("layered_coat_stack_canvas").assertIsDisplayed()
        composeRule.onNodeWithTag("recipe_steps_list").performScrollToIndex(1)
        waitForTag("btn_step_down_0", vm)
        composeRule.onNodeWithTag("btn_step_down_0").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("tab_army").assertIsDisplayed().performClick()
        waitForTag("army_summary_card", vm)
        composeRule.onNodeWithTag("army_summary_card").assertIsDisplayed()
        composeRule.onNodeWithTag("army_squads_list")
            .performScrollToNode(hasTestTag("btn_inc_painted_squad_vanguard_intercessors"))
        waitForTag("btn_inc_painted_squad_vanguard_intercessors", vm)
        composeRule.onNodeWithTag("btn_inc_painted_squad_vanguard_intercessors").performScrollTo().performClick()
        composeRule.waitUntil(timeoutMillis = 3_000L) {
            vm.uiState.value.squads.firstOrNull {
                it.id == "squad_vanguard_intercessors"
            }?.paintedModels == 6
        }
    }

    @Test
    fun proPreviewAndOfflineAiAdvisor_saveSuggestedRecipe() {
        val vm = launchApp()
        waitForTag("btn_open_paywall", vm, timeoutMillis = 10_000L)
        composeRule.onNodeWithTag("btn_open_paywall").performClick()
        waitForTag("switch_debug_pro_paywall", vm)
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("switch_debug_pro_paywall").performScrollTo().performClick()
        composeRule.waitUntil(timeoutMillis = 3_000L) {
            vm.uiState.value.tier == AppTier.PRO
        }
        composeRule.onNodeWithTag("btn_close_paywall").performScrollTo().performClick()
        composeRule.waitUntil(timeoutMillis = 3_000L) {
            !vm.uiState.value.showPaywall
        }

        composeRule.onNodeWithTag("tab_recipes").performClick()
        waitForTag("btn_open_ai", vm)
        composeRule.onNodeWithTag("btn_open_ai").performScrollTo().performClick()
        waitForTag("btn_run_ai", vm)
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("input_ai_prompt").performScrollTo().performTextReplacement("Crimson armor scheme")
        composeRule.onNodeWithTag("btn_run_ai").performScrollTo().performClick()
        waitForTag("btn_apply_ai_result", vm)
        composeRule.onNodeWithTag("btn_apply_ai_result").performScrollTo().performClick()
        composeRule.waitUntil(timeoutMillis = 3_000L) {
            !vm.uiState.value.showAiSheet
        }
    }

    @Test
    fun exporters_writeValidPdfAndZipFiles() {
        val ctx = ApplicationProvider.getApplicationContext<CoatCraftApplication>()
        val pdf = CoatCraftExporters.writeArmyGuidePdf(
            context = ctx,
            squads = ArmyRollupEngine.defaultStarterSquads(),
            recipes = RecipeDagEngine.defaultStarterRecipes(),
        )
        assertTrue(pdf.exists() && pdf.length() > 50L)

        val zip = CoatCraftExporters.writeFullBackupZip(
            context = ctx,
            paints = PaintCatalog.defaultPaints(),
            recipes = RecipeDagEngine.defaultStarterRecipes(),
            squads = ArmyRollupEngine.defaultStarterSquads(),
        )
        assertTrue(zip.exists() && zip.length() > 100L)
    }
}
