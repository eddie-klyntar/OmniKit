package com.example.core.personalization

import androidx.compose.runtime.Immutable

@Immutable
data class CustomizableComponentDescriptor(
  val componentId: String,
  val displayName: String,
  val category: String,
  val description: String,
  val canHide: Boolean = true,
  val canResize: Boolean = true,
  val canReorder: Boolean = true,
  val supportsAlignment: Boolean = true,
  val supportsCornerRadius: Boolean = true,
  val supportsTypographyScale: Boolean = true,
  val supportsSurfaceEmphasis: Boolean = true,
)

object ComponentRegistry {
  private val homeComponents = listOf(
    CustomizableComponentDescriptor(
      componentId = "home_search_card",
      displayName = "Search Bar Card",
      category = "Dashboard",
      description = "Quick search trigger across all 102 utilities",
      canHide = false, // Essential discoverability safety lock
      canResize = true,
      canReorder = false,
    ),
    CustomizableComponentDescriptor(
      componentId = "home_workspace_bar",
      displayName = "Active Workspace Banner",
      category = "Dashboard",
      description = "Quick workspace badge and switcher shortcut",
      canHide = true,
      canResize = true,
      canReorder = false,
    ),
    CustomizableComponentDescriptor(
      componentId = "home_bento_summary",
      displayName = "Toolkit Summary Bento",
      category = "Dashboard",
      description = "Active tools, favourites & style engine quick metrics",
      canHide = true,
      canResize = true,
      canReorder = false,
    ),
    CustomizableComponentDescriptor(
      componentId = "home_style_theme_card",
      displayName = "Style × Theme Strip",
      category = "Dashboard",
      description = "Direct switcher for 50 Interface Styles and Colour Themes",
      canHide = true,
      canResize = true,
      canReorder = false,
    ),
    CustomizableComponentDescriptor(
      componentId = "home_quick_shortcuts",
      displayName = "Quick Shortcuts Strip",
      category = "Dashboard Sections",
      description = "Pinned immediate utility shortcuts",
    ),
    CustomizableComponentDescriptor(
      componentId = "home_favourites",
      displayName = "Favourite Tools Section",
      category = "Dashboard Sections",
      description = "Starred tools in your active workspace",
    ),
    CustomizableComponentDescriptor(
      componentId = "home_collections",
      displayName = "Custom Tool Collections",
      category = "Dashboard Sections",
      description = "User-created topic groups",
    ),
    CustomizableComponentDescriptor(
      componentId = "home_categories",
      displayName = "Tool Categories Section",
      category = "Dashboard Sections",
      description = "Main utility category grid/list",
      canHide = false, // Prevents locking user out of categories
    ),
  )

  private val calculatorComponents = listOf(
    CustomizableComponentDescriptor(
      componentId = "calc_result_card",
      displayName = "Calculator Result Display",
      category = "Calculator",
      description = "Expression & evaluated numerical display card",
      canHide = false,
      canResize = true,
      canReorder = true,
    ),
    CustomizableComponentDescriptor(
      componentId = "calc_keypad_grid",
      displayName = "Calculator Keypad",
      category = "Calculator",
      description = "Standard digits, operators & scientific functions",
      canHide = false,
      canResize = true,
      canReorder = false,
      supportsAlignment = false,
    ),
    CustomizableComponentDescriptor(
      componentId = "calc_precision_bar",
      displayName = "Full Precision & Actions",
      category = "Calculator",
      description = "Full-precision readout with Copy & Share controls",
      canHide = true,
      canResize = false,
      canReorder = false,
    ),
  )

  private val genericToolComponents = listOf(
    CustomizableComponentDescriptor(
      componentId = "tool_summary_header",
      displayName = "Summary Header Banner",
      category = "Tool Screen",
      description = "Optional explanatory banner or mode indicator",
      canHide = true,
      canResize = true,
      canReorder = true,
    ),
    CustomizableComponentDescriptor(
      componentId = "tool_input_section",
      displayName = "Primary Input Section",
      category = "Tool Screen",
      description = "Core fields & controls required for calculation/processing",
      canHide = false, // Essential input cannot be hidden
      canResize = true,
      canReorder = true,
    ),
    CustomizableComponentDescriptor(
      componentId = "tool_result_card",
      displayName = "Result Output Card",
      category = "Tool Screen",
      description = "Primary result display, copy, share & export row",
      canHide = false,
      canResize = true,
      canReorder = true,
    ),
    CustomizableComponentDescriptor(
      componentId = "tool_presets_panel",
      displayName = "Saved Presets & Quick Pills",
      category = "Tool Screen",
      description = "Optional favourite pairs, templates & quick presets",
      canHide = true,
      canResize = true,
      canReorder = true,
    ),
    CustomizableComponentDescriptor(
      componentId = "tool_history_panel",
      displayName = "History / Details Breakdown",
      category = "Tool Screen",
      description = "Optional secondary breakdown, schedule or history table",
      canHide = true,
      canResize = true,
      canReorder = true,
    ),
  )

  private val colorToolComponents = genericToolComponents + listOf(
    CustomizableComponentDescriptor(
      componentId = "color_wheel_panel",
      displayName = "Interactive Colour Wheel",
      category = "Colour Studio",
      description = "Size & emphasis of the colour wheel canvas",
      canHide = false,
      canResize = true,
      canReorder = false,
    ),
    CustomizableComponentDescriptor(
      componentId = "color_hex_strip",
      displayName = "HEX / RGB / HSL Values Strip",
      category = "Colour Studio",
      description = "Quick numeric codes & copy actions",
      canHide = true,
      canResize = true,
      canReorder = false,
    ),
  )

  private val timerToolComponents = genericToolComponents + listOf(
    CustomizableComponentDescriptor(
      componentId = "timer_progress_ring",
      displayName = "Countdown Progress Display",
      category = "Timers",
      description = "Switch between circular arc or compact linear progress",
      canHide = false,
      canResize = true,
      canReorder = false,
    ),
  )

  fun componentsForScreen(screenId: String): List<CustomizableComponentDescriptor> = when {
    screenId == "home" -> homeComponents
    screenId == "standard_calculator" -> calculatorComponents
    screenId.contains("color") || screenId.contains("palette") || screenId == "gradient_generator" || screenId == "contrast_checker" -> colorToolComponents
    screenId.contains("timer") || screenId == "stopwatch" || screenId == "pomodoro_timer" -> timerToolComponents
    else -> genericToolComponents
  }

  fun findComponent(screenId: String, componentId: String): CustomizableComponentDescriptor? =
    componentsForScreen(screenId).firstOrNull { it.componentId == componentId }
}
