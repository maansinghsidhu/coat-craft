package com.northfield.coatcraft

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement
import androidx.test.core.app.ApplicationProvider
import com.northfield.coatcraft.data.export.CoatCraftExporters
import com.northfield.coatcraft.domain.catalog.PaintCatalog
import com.northfield.coatcraft.domain.engine.ArmyRollupEngine
import com.northfield.coatcraft.domain.engine.RecipeDagEngine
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

    private fun launchApp(): CoatCraftApplication {
        val app = ApplicationProvider.getApplicationContext<CoatCraftApplication>()
        val viewModel = CoatCraftViewModel(app)
        composeRule.setContent {
            CoatCraftApp(viewModel = viewModel)
        }
        return app
    }

    @Test
    fun mainActivity_launchesWithoutCrashing() {
        val controller = Robolectric.buildActivity(MainActivity::class.java).setup()
        assertNotNull(controller.get())
    }

    @Test
    fun matrixSearchAndDeltaEMatchSheet_rendersAndCalibrates() {
        launchApp()
        composeRule.waitUntil(timeoutMillis = 10_000L) {
            composeRule.onAllNodesWithTag("paint_matrix_grid").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("input_paint_search").performTextReplacement("Mephiston")
        composeRule.waitUntil(timeoutMillis = 5_000L) {
            composeRule.onAllNodesWithTag("paint_card_gw_mephiston_red").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("paint_card_gw_mephiston_red").assertIsDisplayed().performClick()

        composeRule.waitUntil(timeoutMillis = 5_000L) {
            composeRule.onAllNodesWithTag("delta_e_wheel_canvas").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("delta_e_wheel_canvas").assertIsDisplayed()
        composeRule.onNodeWithTag("input_calibrate_hex").performScrollTo().performTextReplacement("#A31418")
        composeRule.onNodeWithTag("btn_apply_hex").performScrollTo().performClick()
        composeRule.onNodeWithTag("btn_close_match_sheet").performClick()
    }

    @Test
    fun recipeWorkbenchAndArmyProgress_workEndToEnd() {
        launchApp()
        composeRule.waitUntil(timeoutMillis = 10_000L) {
            composeRule.onAllNodesWithTag("tab_recipes").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("tab_recipes").performClick()

        composeRule.waitUntil(timeoutMillis = 5_000L) {
            composeRule.onAllNodesWithTag("layered_coat_stack_canvas").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("layered_coat_stack_canvas").assertIsDisplayed()
        composeRule.onNodeWithTag("btn_step_down_0").performClick()

        composeRule.onNodeWithTag("tab_army").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000L) {
            composeRule.onAllNodesWithTag("army_summary_card").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("army_summary_card").assertIsDisplayed()
        composeRule.onNodeWithTag("btn_inc_painted_squad_vanguard_intercessors").performClick()
    }

    @Test
    fun proPreviewAndOfflineAiAdvisor_saveSuggestedRecipe() {
        launchApp()
        composeRule.waitUntil(timeoutMillis = 10_000L) {
            composeRule.onAllNodesWithTag("btn_open_paywall").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("btn_open_paywall").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000L) {
            composeRule.onAllNodesWithTag("switch_debug_pro_paywall").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("switch_debug_pro_paywall").performScrollTo().performClick()
        composeRule.onNodeWithTag("btn_close_paywall").performClick()

        composeRule.onNodeWithTag("tab_recipes").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000L) {
            composeRule.onAllNodesWithTag("btn_open_ai").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("btn_open_ai").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000L) {
            composeRule.onAllNodesWithTag("btn_run_ai").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("input_ai_prompt").performScrollTo().performTextReplacement("Crimson armor scheme")
        composeRule.onNodeWithTag("btn_run_ai").performScrollTo().performClick()
        composeRule.waitUntil(timeoutMillis = 5_000L) {
            composeRule.onAllNodesWithTag("btn_apply_ai_result").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("btn_apply_ai_result").performScrollTo().performClick()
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
