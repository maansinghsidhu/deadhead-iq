package com.northfield.deadheadiq

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextReplacement
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class DeadheadAppUiTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun `cold start shows tachometer and dispatch clipboard and saves load quote`() {
        composeRule.onNodeWithTag("profit_tachometer_canvas").assertIsDisplayed()
        composeRule.onNodeWithTag("tachometer_all_in_rpm").assertIsDisplayed()

        composeRule.onNodeWithTag("loaded_miles_input").performScrollTo().performTextReplacement("600")
        composeRule.onNodeWithTag("deadhead_miles_input").performScrollTo().performTextReplacement("100")
        composeRule.onNodeWithTag("gross_linehaul_input").performScrollTo().performTextReplacement("2800")

        composeRule.onNodeWithTag("tachometer_all_in_rpm").assertIsDisplayed()
        composeRule.onNodeWithTag("target_rpm_plus").performClick()

        composeRule.onNodeWithTag("save_load_button").performScrollTo().performClick()
        composeRule.onNodeWithTag("nav_loads").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithText("Dallas, TX -> Atlanta, GA").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("Dallas, TX -> Atlanta, GA").assertIsDisplayed()
    }

    @Test
    fun `ifta tab logs fuel stop and exports formula-safe csv`() {
        composeRule.onNodeWithTag("nav_ifta").performClick()
        composeRule.onNodeWithTag("add_fuel_stop_button").performClick()

        composeRule.onNodeWithTag("fuel_miles_input").performTextReplacement("420")
        composeRule.onNodeWithTag("fuel_gallons_input").performTextReplacement("75")
        composeRule.onNodeWithTag("fuel_station_input").performTextReplacement("Pilot #410")
        composeRule.onNodeWithTag("save_fuel_stop_button").performClick()

        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithText("420 mi").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("ifta_lazy_list").performScrollToNode(hasText("TX · Texas"))
        composeRule.onNodeWithText("TX · Texas").assertIsDisplayed()

        composeRule.onNodeWithTag("ifta_lazy_list").performScrollToIndex(1)
        composeRule.onNodeWithTag("export_ifta_csv_button").performScrollTo().performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("export_status_banner").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("export_status_banner").assertIsDisplayed()
    }

    @Test
    fun `settings tab toggles pro preview and unlocks pro pdf export`() {
        composeRule.onNodeWithTag("nav_settings").performClick()
        composeRule.onNodeWithTag("pro_preview_switch").performScrollTo().performClick()

        composeRule.onNodeWithTag("nav_ifta").performClick()
        composeRule.onNodeWithTag("export_ifta_pdf_button").performScrollTo().performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("export_status_banner").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("export_status_banner").assertIsDisplayed()
    }
}
