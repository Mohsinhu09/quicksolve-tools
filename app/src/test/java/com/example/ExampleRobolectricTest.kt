package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import com.example.ui.QuickSolveApp
import com.example.ui.theme.QuickSolveTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun `app name and seo metadata match QuickSolve Tools`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertEquals("QuickSolve Tools", context.getString(R.string.app_name))
        assertEquals("Free Online Calculators & Everyday Tools", context.getString(R.string.app_tagline))
    }

    @Test
    fun `home search filters tools and opens percentage calculator end to end`() {
        composeTestRule.setContent {
            QuickSolveTheme {
                QuickSolveApp()
            }
        }
        composeTestRule.waitForIdle()

        // Search for percentage
        composeTestRule.onNodeWithTag("home_search_input").performTextInput("Percentage")
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("home_tool_list")
            .performScrollToNode(hasTestTag("tool_card_percentage"))
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("tool_card_percentage").performClick()
        composeTestRule.waitForIdle()

        // Verify validation error on empty input
        composeTestRule.onNodeWithTag("calculate_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("validation_error").performScrollTo().assertIsDisplayed()

        // Enter valid numbers: 20% of 150 = 30
        composeTestRule.onNodeWithTag("percent_x_input").performScrollTo().performTextInput("20")
        composeTestRule.onNodeWithTag("percent_y_input").performScrollTo().performTextInput("150")
        composeTestRule.onNodeWithTag("calculate_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("result_card").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("30").assertIsDisplayed()

        // Reset clears result
        composeTestRule.onNodeWithTag("reset_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("result_card").assertDoesNotExist()
    }

    @Test
    fun `category filter and tip calculator UI works end to end`() {
        composeTestRule.setContent {
            QuickSolveTheme {
                QuickSolveApp()
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("category_chip_finance").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("home_tool_list")
            .performScrollToNode(hasTestTag("tool_card_tip"))
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("tool_card_tip").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("tip_bill_input").performScrollTo().performTextInput("100")
        composeTestRule.onNodeWithTag("tip_split_plus").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("calculate_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()

        // $100 + 18% tip = $118 / 2 = $59.00 per person
        composeTestRule.onNodeWithTag("result_card").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("$59.00").assertIsDisplayed()
    }

    @Test
    fun `navigate to About Us, Contact Us, Privacy Policy, and Terms pages`() {
        composeTestRule.setContent {
            QuickSolveTheme {
                QuickSolveApp()
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("nav_about").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("About QuickSolve Tools").assertIsDisplayed()

        composeTestRule.onNodeWithTag("nav_contact").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Contact QuickSolve Tools").assertIsDisplayed()

        composeTestRule.onNodeWithTag("nav_legal").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("1. On-Device Processing Only").assertIsDisplayed()

        composeTestRule.onNodeWithTag("info_tab_terms_of_service").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("1. Acceptance of Terms").assertIsDisplayed()
    }
}
