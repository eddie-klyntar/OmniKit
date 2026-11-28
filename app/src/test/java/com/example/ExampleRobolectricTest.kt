package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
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
  val composeRule = createAndroidComposeRule<MainActivity>()

  @Test
  fun `app name matches OmniKit`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("OmniKit", appName)
  }

  @Test
  fun `home dashboard search onboarding and expanded about hub work`() {
    composeRule.waitForIdle()
    composeRule.onNodeWithText("OmniKit").assertIsDisplayed()
    composeRule.onNodeWithText("Everything you need. All in one kit.", substring = true).assertIsDisplayed()

    // Dismiss onboarding banner and use search
    composeRule.onNodeWithTag("home_onboarding_dismiss").performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("home_search_bar").performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("search_tools_input").performTextInput("percentage")
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("tool_row_percentage_calculator").assertIsDisplayed()
    composeRule.onNodeWithTag("nav_back_button").performClick()
    composeRule.waitForIdle()

    // Open expanded About & Project Information Centre
    composeRule.onNodeWithTag("home_about_icon").performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("about_creator_card").performScrollTo().assertIsDisplayed()
    composeRule.onNodeWithText("cuntfucker", substring = true).assertIsDisplayed()
    composeRule.onNodeWithTag("about_ai_card").performScrollTo().assertIsDisplayed()
    composeRule.onNodeWithText("ChatGPT — OpenAI", substring = true).assertIsDisplayed()
    composeRule.onNodeWithText("Gemini 4 Hydrogen — Google", substring = true).assertIsDisplayed()

    // Navigate into Team Directory sub-screen
    composeRule.onNodeWithTag("about_open_team").performScrollTo().performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithText("Fictional Organizational Directory").assertIsDisplayed()
    composeRule.onNodeWithText("Adrian Mitchell").assertIsDisplayed()
    composeRule.onNodeWithTag("nav_back_button").performClick()
    composeRule.waitForIdle()

    // Navigate into Tech Stack & Licences
    composeRule.onNodeWithTag("about_open_tech").performScrollTo().performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithText("Technology Behind OmniKit").assertIsDisplayed()
  }

  @Test
  fun `interface style and colour theme switch independently`() {
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("home_onboarding_dismiss").performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("home_styles_button").performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("style_item_neubrutalism").performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("nav_back_button").performClick()
    composeRule.waitForIdle()

    composeRule.onNodeWithTag("home_themes_button").performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("theme_item_cyber_neon").performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("nav_back_button").performClick()
    composeRule.waitForIdle()

    composeRule.onNodeWithText("Neubrutalism • Cyber Neon", substring = true).assertIsDisplayed()
  }
}
