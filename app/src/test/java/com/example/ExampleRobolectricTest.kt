package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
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

  private fun dismissSplashAndOnboardingIfPresent() {
    composeRule.waitForIdle()
    if (composeRule.onAllNodesWithTag("splash_skip_button").fetchSemanticsNodes().isNotEmpty()) {
      composeRule.onNodeWithTag("splash_skip_button").performClick()
      composeRule.waitForIdle()
    }
    if (composeRule.onAllNodesWithTag("home_onboarding_dismiss").fetchSemanticsNodes().isNotEmpty()) {
      composeRule.onNodeWithTag("home_onboarding_dismiss").performClick()
      composeRule.waitForIdle()
    }
  }

  @Test
  fun `app name matches OmniKit`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("OmniKit", appName)
  }

  @Test
  fun `home dashboard search onboarding and expanded about hub work`() {
    dismissSplashAndOnboardingIfPresent()
    composeRule.onNodeWithText("OmniKit").assertIsDisplayed()
    composeRule.onNodeWithText("Everything you need. All in one kit.", substring = true).assertIsDisplayed()

    // Use Search, verify empty state reset, then find Percentage Calculator
    composeRule.onNodeWithTag("home_search_bar").performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("search_tools_input").performTextInput("zzzz_nonexistent_tool")
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("search_results_list").performScrollToNode(hasText("Reset Search"))
    composeRule.onNodeWithText("No Matching Tools Found").assertIsDisplayed()
    composeRule.onNodeWithText("Reset Search").performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("search_results_list").performScrollToIndex(0)
    composeRule.onNodeWithTag("search_tools_input").performTextReplacement("percentage")
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("search_results_list").performScrollToNode(hasTestTag("tool_row_percentage_calculator"))
    composeRule.onNodeWithTag("tool_row_percentage_calculator").assertIsDisplayed()
    composeRule.onNodeWithTag("nav_back_button").performClick()
    composeRule.waitForIdle()

    // Open expanded About & Project Information Centre
    composeRule.onNodeWithTag("home_about_icon").performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("about_creator_card").performScrollTo().assertIsDisplayed()
    composeRule.onNodeWithText("cuntfucker", substring = false).assertIsDisplayed()
    composeRule.onNodeWithTag("about_ai_card").performScrollTo().assertIsDisplayed()
    composeRule.onNodeWithText("ChatGPT — OpenAI", substring = true).assertIsDisplayed()
    composeRule.onNodeWithText("Gemini 4 Hydrogen — Google", substring = true).assertIsDisplayed()

    // Navigate into Team Directory sub-screen
    composeRule.onNodeWithTag("about_open_team").performScrollTo().performClick()
    composeRule.waitForIdle()
    assertEquals(0, composeRule.onAllNodes(hasText("Fictional Organizational Directory")).fetchSemanticsNodes().size)
    assertEquals(0, composeRule.onAllNodes(hasText("Fictional Persona")).fetchSemanticsNodes().size)
    composeRule.onNodeWithText("Adrian Mitchell").assertIsDisplayed()
    composeRule.onNodeWithTag("nav_back_button").performClick()
    composeRule.waitForIdle()

    // Navigate into Tech Stack & Changelog sub-screens
    composeRule.onNodeWithTag("about_open_tech").performScrollTo().performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithText("Core Development").assertIsDisplayed()
    composeRule.onNodeWithTag("nav_back_button").performClick()
    composeRule.waitForIdle()

    composeRule.onNodeWithTag("about_open_changelog").performScrollTo().performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithText("OmniKit V2.1 introduces", substring = true).assertIsDisplayed()
  }

  @Test
  fun `interface style and colour theme switch independently`() {
    dismissSplashAndOnboardingIfPresent()
    composeRule.onNodeWithTag("home_styles_button").performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("style_list").performScrollToNode(hasTestTag("style_item_neo_brutalism"))
    composeRule.onNodeWithTag("style_item_neo_brutalism").performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("nav_back_button").performClick()
    composeRule.waitForIdle()

    composeRule.onNodeWithTag("home_themes_button").performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("theme_list").performScrollToNode(hasTestTag("theme_item_cyber_neon"))
    composeRule.onNodeWithTag("theme_item_cyber_neon").performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("nav_back_button").performClick()
    composeRule.waitForIdle()

    composeRule.onNodeWithText("Neo-Brutalism • Cyber Neon", substring = true).assertIsDisplayed()
  }

  @Test
  fun `appearance playground and settings motion modes work`() {
    dismissSplashAndOnboardingIfPresent()

    // Open Appearance Playground and verify Live Preview & Motion Modes
    composeRule.onNodeWithTag("home_appearance_icon").performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithText("Live Interactive Preview").assertIsDisplayed()
    composeRule.onNodeWithTag("motion_mode_REDUCED").performScrollTo().performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("nav_back_button").performClick()
    composeRule.waitForIdle()

    // Open Settings and verify 4 Motion Modes are exposed
    composeRule.onNodeWithTag("home_settings_icon").performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("settings_motion_FULL").performScrollTo().assertIsDisplayed()
    composeRule.onNodeWithTag("settings_motion_MINIMAL").performScrollTo().performClick()
    composeRule.waitForIdle()
  }

  @Test
  fun `standard calculator scientific mode and precision toggle work`() {
    dismissSplashAndOnboardingIfPresent()
    composeRule.onNodeWithTag("home_search_bar").performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("search_tools_input").performTextReplacement("scientific")
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("search_results_list").performScrollToNode(hasTestTag("tool_row_standard_calculator"))
    composeRule.onNodeWithTag("tool_row_standard_calculator").performClick()
    composeRule.waitForIdle()

    composeRule.onNodeWithTag("calc_mode_scientific").performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithText("DEG").assertIsDisplayed().performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithText("RAD").assertIsDisplayed()
    composeRule.onNodeWithText("sinh(").assertExists()
    composeRule.onNodeWithText("cbrt(").assertExists()
    composeRule.onNodeWithText("4dp").performScrollTo().performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithText("8dp").performScrollTo().assertIsDisplayed()
    composeRule.onNodeWithTag("calc_mode_standard").performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("calc_key_7").performClick()
    composeRule.onNodeWithTag("calc_key_+").performClick()
    composeRule.onNodeWithTag("calc_key_8").performClick()
    composeRule.onNodeWithTag("calc_key_=").performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("calc_result_text").assertIsDisplayed().assertTextEquals("15")
  }

  @Test
  fun `update 2 studios workspaces inspector and gallery flows work`() {
    dismissSplashAndOnboardingIfPresent()

    // 1. Switch workspace from Home via WorkspaceQuickSwitcherSheet
    composeRule.onNodeWithTag("home_workspace_switcher").performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("workspace_switcher_sheet").assertIsDisplayed()
    composeRule.onNodeWithTag("ws_switch_ws_study").performClick()
    composeRule.waitUntil(timeoutMillis = 3_000L) {
      composeRule.onAllNodes(hasText("Workspace: Study", substring = true)).fetchSemanticsNodes().isNotEmpty()
    }
    composeRule.onNodeWithText("Workspace: Study", substring = true).assertIsDisplayed()

    // Switch back to All-in-One workspace so full catalog is active
    composeRule.onNodeWithTag("home_workspace_switcher").performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("ws_switch_ws_default").performClick()
    composeRule.waitUntil(timeoutMillis = 3_000L) {
      composeRule.onAllNodes(hasText("Workspace: All-in-One Kit", substring = true)).fetchSemanticsNodes().isNotEmpty()
    }

    // 2. Open Home Customization Inspector & open Full Dashboard Builder
    composeRule.onNodeWithTag("home_customize_btn").performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("component_inspector_sheet").assertIsDisplayed()
    composeRule.onNodeWithTag("inspector_comp_home_search_card").performScrollTo().performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithText("Essential element", substring = true).performScrollTo().assertIsDisplayed()
    composeRule.onNodeWithText("Open Full Dashboard Builder & Collections").performScrollTo().performClick()
    composeRule.waitForIdle()

    composeRule.onNodeWithTag("dashboard_builder_screen").assertIsDisplayed()
    composeRule.onNodeWithTag("dashboard_builder_screen").performScrollToNode(hasTestTag("dash_mode_BENTO"))
    composeRule.onNodeWithTag("dash_mode_BENTO").performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("dashboard_builder_screen").performScrollToIndex(0)
    composeRule.onNodeWithTag("dash_undo").performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("dash_redo").performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("nav_back_button").performClick()
    composeRule.waitForIdle()

    // 3. Open Appearance Hub -> Theme, Typography, Icon, Nav & Density, Motion, Workspaces, Gallery & Resets
    composeRule.onNodeWithTag("home_appearance_icon").performClick()
    composeRule.waitForIdle()

    composeRule.onNodeWithTag("hub_theme_studio").performScrollTo().performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("theme_studio_screen").assertIsDisplayed()
    composeRule.onNodeWithTag("theme_contrast_card").performScrollTo().assertIsDisplayed()
    composeRule.onNodeWithTag("nav_back_button").performClick()
    composeRule.waitForIdle()

    composeRule.onNodeWithTag("hub_typography_studio").performScrollTo().performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("typography_studio_screen").assertIsDisplayed()
    composeRule.onNodeWithTag("typo_font_space_grotesk").performScrollTo().performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("nav_back_button").performClick()
    composeRule.waitForIdle()

    composeRule.onNodeWithTag("hub_icon_studio").performScrollTo().performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("icon_studio_screen").assertIsDisplayed()
    composeRule.onNodeWithText("In-App Icons vs Device Launcher Icon").assertIsDisplayed()
    composeRule.onNodeWithTag("icon_family_DUOTONE").performScrollTo().performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("nav_back_button").performClick()
    composeRule.waitForIdle()

    composeRule.onNodeWithTag("hub_nav_layout_studio").performScrollTo().performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("nav_layout_studio_screen").assertIsDisplayed()
    composeRule.onNodeWithTag("nav_mode_BOTTOM_BAR").performScrollTo().performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("nav_back_button").performClick()
    composeRule.waitForIdle()

    composeRule.onNodeWithTag("hub_motion_studio").performScrollTo().performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("motion_studio_screen").assertIsDisplayed()
    composeRule.onNodeWithTag("motion_preset_SUBTLE").performScrollTo().performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("nav_back_button").performClick()
    composeRule.waitForIdle()

    composeRule.onNodeWithTag("hub_workspaces").performScrollTo().performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("workspace_manager_screen").assertIsDisplayed()
    composeRule.onNodeWithTag("nav_back_button").performClick()
    composeRule.waitForIdle()

    composeRule.onNodeWithTag("hub_gallery").performScrollTo().performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("customization_gallery_screen").assertIsDisplayed()
    composeRule.onNodeWithTag("customization_gallery_screen").performScrollToNode(hasTestTag("gallery_tab_5"))
    composeRule.onNodeWithTag("gallery_tab_5").performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("customization_gallery_screen").performScrollToNode(hasTestTag("gallery_export_full_btn"))
    composeRule.onNodeWithTag("gallery_export_full_btn").assertIsDisplayed()
    composeRule.onNodeWithTag("customization_gallery_screen").performScrollToNode(hasTestTag("reset_DASHBOARD"))
    composeRule.onNodeWithTag("reset_DASHBOARD").performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithText("Confirm Reset Dashboard Layout").assertIsDisplayed()
    composeRule.onNodeWithText("Confirm Reset").performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("nav_back_button").performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("nav_back_button").performClick()
    composeRule.waitForIdle()

    // 4. Open Standard Calculator and open per-screen Component Inspector
    composeRule.onNodeWithTag("home_search_bar").performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("search_tools_input").performTextReplacement("scientific")
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("search_results_list").performScrollToNode(hasTestTag("tool_row_standard_calculator"))
    composeRule.onNodeWithTag("tool_row_standard_calculator").performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("tool_customize_button").performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("component_inspector_sheet").assertIsDisplayed()
    composeRule.onNodeWithText("Calculator Appearance Preset").performScrollTo().assertIsDisplayed()
  }
}
