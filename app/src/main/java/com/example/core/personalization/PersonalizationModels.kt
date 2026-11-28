package com.example.core.personalization

import androidx.compose.runtime.Immutable
import com.example.core.catalog.ToolCategory
import com.example.core.data.DashboardSection
import com.example.core.design.AnimationIntensity
import com.example.core.design.AppearanceConfig
import com.example.core.design.DensityMode
import com.example.core.design.HapticIntensity
import com.example.core.design.StyleFontChoice
import com.example.core.design.ThemeMode

const val PERSONALIZATION_SCHEMA_VERSION = 2

enum class DashboardLayoutMode(val label: String, val description: String) {
  COMPACT_LIST("Compact List", "Dense single-column rows with quick icons"),
  COMFORTABLE_LIST("Comfortable List", "Airy list rows with tool summaries"),
  GRID_2("Two-Column Grid", "Balanced 2-column category & tool cards"),
  GRID_3("Three-Column Grid", "High-density 3-column grid layout"),
  GRID_4("Four-Column Grid", "Wide-screen 4-column grid (adapts safely on phones)"),
  ADAPTIVE_GRID("Adaptive Grid", "Automatically adapts columns to window width"),
  BENTO("Bento Layout", "Mixed featured highlights and asymmetric tiles"),
  LARGE_CARDS("Large Cards", "Showcase cards with rich descriptions"),
  MINIMAL_SHORTCUTS("Minimal Shortcuts", "Focused shortcut bar with minimal clutter"),
  CATEGORY_FOCUSED("Category Focused", "Prioritizes tool category exploration"),
  CUSTOM("Custom Arrangement", "Your manually ordered & sized dashboard"),
}

enum class DashboardSectionLayout(val label: String) {
  HORIZONTAL_STRIP("Horizontal Strip"),
  GRID("Grid"),
  LIST("Vertical List"),
}

enum class ComponentSize(val label: String, val scale: Float) {
  SMALL("Compact", 0.85f),
  MEDIUM("Standard", 1.0f),
  LARGE("Large", 1.22f),
}

enum class ComponentAlignment(val label: String) {
  START("Start"),
  CENTER("Center"),
  END("End"),
}

enum class NavPresentation(val label: String, val description: String) {
  ADAPTIVE("Adaptive (Auto)", "Bottom bar on phones, navigation rail on tablets"),
  BOTTOM_BAR("Bottom Bar", "Persistent bottom navigation bar on compact screens"),
  COMPACT_PILL_BAR("Floating Pill Bar", "Compact pill navigation dock"),
  NAV_RAIL("Side Navigation Rail", "Left-edge navigation rail"),
  TOP_ACTIONS_ONLY("Top Bar Only", "Classic clean top app bar without bottom bar"),
}

enum class IconFamily(val label: String, val description: String) {
  FILLED("Filled", "Solid Material filled symbols"),
  OUTLINED("Outlined", "Clean uniform stroke icons"),
  ROUNDED("Rounded", "Soft rounded terminal strokes"),
  SHARP("Sharp", "Crisp geometric corners"),
  TWO_TONE("Two-Tone", "Layered foreground & translucent fill"),
  MINIMAL("Minimal", "Light borderless hairline presentation"),
  BOLD("Bold", "Heavy accented framing with high contrast"),
  GEOMETRIC("Geometric", "Architectural diamond/octagonal emblem styling"),
  DUOTONE("Duotone", "High-contrast dual-tint emblem"),
}

enum class IconColorMode(val label: String) {
  PRIMARY("Theme Primary"),
  MONOCHROME("Monochrome Neutral"),
  CATEGORY_ACCENT("Category Accent"),
  PASTEL("Soft Pastel"),
  HIGH_CONTRAST("High Contrast"),
}

enum class IconBgStyle(val label: String) {
  TINTED("Tinted Container"),
  FILLED_ACCENT("Solid Accent"),
  OUTLINED("Crisp Outline"),
  MINIMAL_NONE("No Background"),
  SOFT_CIRCLE("Circular Badge"),
  DIAMOND_BADGE("Geometric Pill"),
}

enum class MotionPresetMode(val label: String, val summary: String) {
  EXPRESSIVE("Expressive", "Rich springs, transitions, number rolls & ambient flair"),
  SMOOTH("Smooth", "Fluid everyday motion with balanced timing"),
  SUBTLE("Subtle", "Restrained quick fades with minimal bounce"),
  MINIMAL("Minimal", "Instant state changes and zero decorative motion"),
  CUSTOM("Custom", "Granular per-category motion & feedback rules"),
}

@Immutable
data class FontFamilyOption(
  val id: String,
  val label: String,
  val category: String,
  val previewSample: String = "OmniKit 123.45 — abcXYZ",
  val isSystemFont: Boolean = false,
  val isImported: Boolean = false,
  val filePath: String? = null,
)

@Immutable
data class TypographyConfig(
  val globalFontId: String = "plus_jakarta_sans",
  val headingFontId: String = "plus_jakarta_sans",
  val bodyFontId: String = "dm_sans",
  val numericalFontId: String = "jetbrains_mono",
  val monoFontId: String = "jetbrains_mono",
  val dashboardFontId: String? = null,
  val navFontId: String? = null,
  val toolFontId: String? = null,
  val resultFontId: String? = null,
  val fontScale: Float = 1.0f,
  val weightStep: Int = 0, // -1 lighter, 0 normal, +1 medium/semibold, +2 bold
  val lineHeightScale: Float = 1.0f,
  val letterSpacingEm: Float = 0f,
  val tabularNumbers: Boolean = true,
  val numericalRightAlign: Boolean = true,
) {
  fun legacyFontChoiceOrNull(): StyleFontChoice? = when (globalFontId) {
    "plus_jakarta_sans" -> null
    "space_grotesk" -> StyleFontChoice.SPACE_GROTESK
    "jetbrains_mono" -> StyleFontChoice.JETBRAINS_MONO
    "playfair_display" -> StyleFontChoice.PLAYFAIR_SERIF
    "outfit" -> StyleFontChoice.OUTFIT_ROUNDED
    "dm_sans" -> StyleFontChoice.DM_SANS
    else -> null
  }
}

@Immutable
data class SavedTypographyPreset(
  val id: String,
  val name: String,
  val description: String,
  val config: TypographyConfig,
  val createdAtMs: Long = System.currentTimeMillis(),
)

@Immutable
data class IconConfig(
  val family: IconFamily = IconFamily.ROUNDED,
  val iconSizeDp: Float = 22f,
  val containerSizeDp: Float = 42f,
  val colorMode: IconColorMode = IconColorMode.PRIMARY,
  val bgStyle: IconBgStyle = IconBgStyle.TINTED,
  val alignment: ComponentAlignment = ComponentAlignment.CENTER,
  val customToolIcons: Map<String, String> = emptyMap(), // toolId/collectionId -> "icon:<key>" or "file:<path>"
)

@Immutable
data class SavedIconPreset(
  val id: String,
  val name: String,
  val description: String,
  val config: IconConfig,
  val createdAtMs: Long = System.currentTimeMillis(),
)

@Immutable
data class NavDestinationConfig(
  val id: String, // "home", "search", "workspaces", "customize", "settings", "about"
  val label: String,
  val iconKey: String,
  val visible: Boolean = true,
  val order: Int = 0,
  val lockedVisible: Boolean = false,
)

@Immutable
data class NavigationConfig(
  val presentation: NavPresentation = NavPresentation.ADAPTIVE,
  val showLabels: Boolean = true,
  val compactDensity: Boolean = false,
  val pillActiveIndicator: Boolean = true,
  val destinations: List<NavDestinationConfig> = defaultDestinations(),
) {
  companion object {
    fun defaultDestinations(): List<NavDestinationConfig> = listOf(
      NavDestinationConfig("home", "Kit", "home", visible = true, order = 0, lockedVisible = true),
      NavDestinationConfig("search", "Search", "search", visible = true, order = 1, lockedVisible = false),
      NavDestinationConfig("workspaces", "Spaces", "workspaces", visible = true, order = 2, lockedVisible = false),
      NavDestinationConfig("customize", "Studios", "palette", visible = true, order = 3, lockedVisible = false),
      NavDestinationConfig("settings", "Settings", "settings", visible = true, order = 4, lockedVisible = true),
      NavDestinationConfig("about", "About", "info", visible = false, order = 5, lockedVisible = false),
    )
  }
}

@Immutable
data class LayoutDensityConfig(
  val globalDensity: DensityMode = DensityMode.COMFORTABLE,
  val dashboardDensity: DensityMode? = null,
  val toolsDensity: DensityMode? = null,
  val editorsDensity: DensityMode? = null,
  val settingsDensity: DensityMode? = null,
  val resultsDensity: DensityMode? = null,
  val cardPaddingDp: Float = 16f,
  val screenMarginDp: Float = 16f,
  val sectionGapDp: Float = 14f,
  val gridSpacingDp: Float = 12f,
  val cornerRadiusOverrideDp: Float? = null,
  val elevationScale: Float = 1.0f,
  val componentScale: Float = 1.0f,
)

@Immutable
data class MotionCustomizationConfig(
  val preset: MotionPresetMode = MotionPresetMode.SMOOTH,
  val intensity: AnimationIntensity = AnimationIntensity.BALANCED,
  val screenTransitionsEnabled: Boolean = true,
  val cardEntranceEnabled: Boolean = true,
  val buttonFeedbackEnabled: Boolean = true,
  val pressAnimationsEnabled: Boolean = true,
  val loadingAnimationsEnabled: Boolean = true,
  val numberAnimationsEnabled: Boolean = true,
  val ambientEffectsEnabled: Boolean = true,
  val hapticsEnabled: Boolean = true,
  val hapticIntensity: HapticIntensity = HapticIntensity.MEDIUM,
  val soundFeedbackEnabled: Boolean = false,
  val soundVolumePercent: Int = 40,
  val respectSystemReducedMotion: Boolean = true,
) {
  companion object {
    fun fromPreset(mode: MotionPresetMode): MotionCustomizationConfig = when (mode) {
      MotionPresetMode.EXPRESSIVE -> MotionCustomizationConfig(
        preset = mode,
        intensity = AnimationIntensity.FULL,
        screenTransitionsEnabled = true,
        cardEntranceEnabled = true,
        buttonFeedbackEnabled = true,
        pressAnimationsEnabled = true,
        loadingAnimationsEnabled = true,
        numberAnimationsEnabled = true,
        ambientEffectsEnabled = true,
      )
      MotionPresetMode.SMOOTH -> MotionCustomizationConfig(
        preset = mode,
        intensity = AnimationIntensity.BALANCED,
        screenTransitionsEnabled = true,
        cardEntranceEnabled = true,
        buttonFeedbackEnabled = true,
        pressAnimationsEnabled = true,
        loadingAnimationsEnabled = true,
        numberAnimationsEnabled = true,
        ambientEffectsEnabled = true,
      )
      MotionPresetMode.SUBTLE -> MotionCustomizationConfig(
        preset = mode,
        intensity = AnimationIntensity.REDUCED,
        screenTransitionsEnabled = true,
        cardEntranceEnabled = false,
        buttonFeedbackEnabled = true,
        pressAnimationsEnabled = false,
        loadingAnimationsEnabled = true,
        numberAnimationsEnabled = false,
        ambientEffectsEnabled = false,
      )
      MotionPresetMode.MINIMAL -> MotionCustomizationConfig(
        preset = mode,
        intensity = AnimationIntensity.MINIMAL,
        screenTransitionsEnabled = false,
        cardEntranceEnabled = false,
        buttonFeedbackEnabled = false,
        pressAnimationsEnabled = false,
        loadingAnimationsEnabled = false,
        numberAnimationsEnabled = false,
        ambientEffectsEnabled = false,
      )
      MotionPresetMode.CUSTOM -> MotionCustomizationConfig(preset = mode)
    }
  }
}

@Immutable
data class ThemePaletteColors(
  val primaryHex: String = "#3B5BDB",
  val secondaryHex: String = "#0CA678",
  val tertiaryHex: String = "#AE3EC9",
  val backgroundHex: String = "#F8F9FC",
  val surfaceHex: String = "#FFFFFF",
  val surfaceVariantHex: String = "#ECEEF5",
  val outlineHex: String = "#747886",
  val primaryTextHex: String = "#111318",
  val secondaryTextHex: String = "#495057",
  val disabledTextHex: String = "#868E96",
  val selectionHex: String = "#BAC8FF",
  val errorHex: String = "#BA1A1A",
  val warningHex: String = "#D97706",
  val successHex: String = "#1B873F",
  val infoHex: String = "#0284C7",
  val accentHex: String = "#5C7CFA",
)

@Immutable
data class CustomThemeDefinition(
  val id: String,
  val name: String,
  val description: String = "Custom user palette",
  val isDarkDefault: Boolean = false,
  val isOled: Boolean = false,
  val isFavourite: Boolean = false,
  val light: ThemePaletteColors = ThemePaletteColors(),
  val dark: ThemePaletteColors = ThemePaletteColors(
    primaryHex = "#91A7FF",
    secondaryHex = "#63E6BE",
    tertiaryHex = "#E599F7",
    backgroundHex = "#10131A",
    surfaceHex = "#171B24",
    surfaceVariantHex = "#232936",
    outlineHex = "#8B90A0",
    primaryTextHex = "#F0F2F7",
    secondaryTextHex = "#ADB5BD",
    disabledTextHex = "#6C757D",
    selectionHex = "#364FC7",
    errorHex = "#FFB4AB",
    warningHex = "#FBBF24",
    successHex = "#4ADE80",
    infoHex = "#38BDF8",
    accentHex = "#748FFC",
  ),
  val createdAtMs: Long = System.currentTimeMillis(),
  val updatedAtMs: Long = System.currentTimeMillis(),
)

@Immutable
data class DashboardSectionConfig(
  val sectionId: String,
  val visible: Boolean = true,
  val order: Int = 0,
  val customTitle: String? = null,
  val collapsed: Boolean = false,
  val size: ComponentSize = ComponentSize.MEDIUM,
  val density: DensityMode = DensityMode.COMFORTABLE,
  val layoutStyle: DashboardSectionLayout = DashboardSectionLayout.HORIZONTAL_STRIP,
)

@Immutable
data class ToolCollection(
  val id: String,
  val name: String,
  val iconKey: String = "folder",
  val toolIds: List<String> = emptyList(),
  val layoutStyle: DashboardSectionLayout = DashboardSectionLayout.HORIZONTAL_STRIP,
  val pinnedToDashboard: Boolean = true,
  val createdAtMs: Long = System.currentTimeMillis(),
)

@Immutable
data class DashboardLayoutConfig(
  val layoutMode: DashboardLayoutMode = DashboardLayoutMode.ADAPTIVE_GRID,
  val sections: List<DashboardSectionConfig> = defaultSections(),
  val cardSizes: Map<String, ComponentSize> = emptyMap(),
  val collections: List<ToolCollection> = defaultCollections(),
) {
  companion object {
    fun defaultSections(): List<DashboardSectionConfig> {
      val ordered = listOf(
        DashboardSection.QUICK_SHORTCUTS.id,
        DashboardSection.FAVOURITES.id,
        DashboardSection.RECENT.id,
        DashboardSection.FREQUENT.id,
        "collections",
        DashboardSection.SUGGESTED.id,
        DashboardSection.CATEGORIES.id,
      )
      return ordered.mapIndexed { idx, id ->
        DashboardSectionConfig(
          sectionId = id,
          visible = true,
          order = idx,
          layoutStyle = if (id == DashboardSection.CATEGORIES.id) DashboardSectionLayout.GRID else DashboardSectionLayout.HORIZONTAL_STRIP,
        )
      }
    }

    fun defaultCollections(): List<ToolCollection> = listOf(
      ToolCollection(
        id = "col_daily",
        name = "My Daily Tools",
        iconKey = "star",
        toolIds = listOf("standard_calculator", "unit_converter", "word_counter", "countdown_timer"),
        pinnedToDashboard = false,
      ),
      ToolCollection(
        id = "col_study",
        name = "Study & Math",
        iconKey = "school",
        toolIds = listOf("percentage_calculator", "statistics_calculator", "gpa_calculator", "pomodoro_timer"),
        pinnedToDashboard = false,
      ),
    )
  }
}

@Immutable
data class DashboardPreset(
  val id: String,
  val name: String,
  val description: String,
  val isBuiltIn: Boolean = false,
  val layout: DashboardLayoutConfig,
  val hiddenToolIds: Set<String> = emptySet(),
  val hiddenCategoryIds: Set<String> = emptySet(),
  val createdAtMs: Long = System.currentTimeMillis(),
)

@Immutable
data class ComponentOverride(
  val componentId: String,
  val visible: Boolean = true,
  val order: Int = 0,
  val size: ComponentSize = ComponentSize.MEDIUM,
  val alignment: ComponentAlignment = ComponentAlignment.START,
  val cornerRadiusDp: Float? = null,
  val spacingScale: Float = 1.0f,
  val typographyScale: Float = 1.0f,
  val surfaceEmphasis: Boolean = false,
)

@Immutable
data class ScreenLayoutConfig(
  val screenId: String,
  val compactMode: Boolean = false,
  val components: Map<String, ComponentOverride> = emptyMap(),
)

@Immutable
data class CalculatorLayoutPreset(
  val keypadSize: ComponentSize = ComponentSize.MEDIUM,
  val resultSize: ComponentSize = ComponentSize.MEDIUM,
  val showScientificByDefault: Boolean = false,
  val emphasizeEqualsButton: Boolean = true,
  val showFullPrecisionRow: Boolean = true,
)

@Immutable
data class TextToolLayoutPreset(
  val editorFontScale: Float = 1.0f,
  val lineSpacingMultiplier: Float = 1.15f,
  val compactToolbar: Boolean = false,
  val showLiveCounters: Boolean = true,
)

@Immutable
data class ImageToolLayoutPreset(
  val previewHeightFraction: Float = 0.34f,
  val denseControls: Boolean = false,
  val showMetadataBanner: Boolean = true,
)

@Immutable
data class ColorToolLayoutPreset(
  val wheelSize: ComponentSize = ComponentSize.MEDIUM,
  val showHexPanel: Boolean = true,
  val gridSwatches: Boolean = false,
)

@Immutable
data class TimerToolLayoutPreset(
  val circularProgress: Boolean = true,
  val digitSize: ComponentSize = ComponentSize.MEDIUM,
  val inlineControls: Boolean = true,
)

@Immutable
data class ToolAppearancePresets(
  val calculator: CalculatorLayoutPreset = CalculatorLayoutPreset(),
  val text: TextToolLayoutPreset = TextToolLayoutPreset(),
  val image: ImageToolLayoutPreset = ImageToolLayoutPreset(),
  val color: ColorToolLayoutPreset = ColorToolLayoutPreset(),
  val timer: TimerToolLayoutPreset = TimerToolLayoutPreset(),
)

@Immutable
data class WorkspaceConfig(
  val id: String,
  val name: String,
  val description: String,
  val iconKey: String = "work",
  val accentHex: String = "#3B5BDB",
  val isBuiltIn: Boolean = false,
  val toolIds: List<String> = emptyList(),
  val favouriteToolIds: List<String> = emptyList(),
  val quickShortcutIds: List<String> = emptyList(),
  val collectionIds: List<String> = emptyList(),
  val overrideStyleId: String? = null,
  val overrideThemeId: String? = null,
  val overrideThemeMode: ThemeMode? = null,
  val overrideDensity: DensityMode? = null,
  val overrideFontId: String? = null,
  val overrideMotionPreset: MotionPresetMode? = null,
  val overrideDashboardLayout: DashboardLayoutMode? = null,
  val overrideNavPresentation: NavPresentation? = null,
  val createdAtMs: Long = System.currentTimeMillis(),
  val updatedAtMs: Long = System.currentTimeMillis(),
)

@Immutable
data class AppearanceProfilePreset(
  val id: String,
  val name: String,
  val description: String,
  val styleId: String,
  val themeId: String,
  val density: DensityMode,
  val fontId: String,
  val iconFamily: IconFamily,
  val motionPreset: MotionPresetMode,
  val createdAtMs: Long = System.currentTimeMillis(),
)

@Immutable
data class PersonalizationState(
  val schemaVersion: Int = PERSONALIZATION_SCHEMA_VERSION,
  val activeWorkspaceId: String = "ws_default",
  val workspaces: List<WorkspaceConfig> = defaultWorkspaces(),
  val customThemes: List<CustomThemeDefinition> = emptyList(),
  val typography: TypographyConfig = TypographyConfig(),
  val savedTypographyPresets: List<SavedTypographyPreset> = emptyList(),
  val icons: IconConfig = IconConfig(),
  val savedIconPresets: List<SavedIconPreset> = emptyList(),
  val navigation: NavigationConfig = NavigationConfig(),
  val layoutDensity: LayoutDensityConfig = LayoutDensityConfig(),
  val motion: MotionCustomizationConfig = MotionCustomizationConfig(),
  val dashboard: DashboardLayoutConfig = DashboardLayoutConfig(),
  val customDashboardPresets: List<DashboardPreset> = emptyList(),
  val screenOverrides: Map<String, ScreenLayoutConfig> = emptyMap(),
  val toolPresets: ToolAppearancePresets = ToolAppearancePresets(),
  val appearanceProfiles: List<AppearanceProfilePreset> = emptyList(),
  val importedFonts: List<FontFamilyOption> = emptyList(),
  val recentColorHexes: List<String> = listOf("#3B5BDB", "#0CA678", "#AE3EC9", "#F08C00", "#E03131"),
  val recentWorkspaceIds: List<String> = listOf("ws_default"),
) {
  val activeWorkspace: WorkspaceConfig?
    get() = workspaces.firstOrNull { it.id == activeWorkspaceId } ?: workspaces.firstOrNull()

  companion object {
    fun defaultWorkspaces(): List<WorkspaceConfig> = listOf(
      WorkspaceConfig(
        id = "ws_default",
        name = "All-in-One Kit",
        description = "Global OmniKit workspace using your main preferences across all 102 tools",
        iconKey = "home",
        accentHex = "#3B5BDB",
        isBuiltIn = true,
      ),
      WorkspaceConfig(
        id = "ws_study",
        name = "Study",
        description = "Calculators, statistics, word tools & Pomodoro focus sessions",
        iconKey = "school",
        accentHex = "#7048E8",
        isBuiltIn = true,
        toolIds = listOf("standard_calculator", "percentage_calculator", "statistics_calculator", "word_counter", "unicode_styler", "countdown_timer", "pomodoro_timer"),
        favouriteToolIds = listOf("standard_calculator", "statistics_calculator", "word_counter", "pomodoro_timer"),
        quickShortcutIds = listOf("standard_calculator", "statistics_calculator", "word_counter", "pomodoro_timer"),
        overrideStyleId = "material_you",
        overrideThemeId = "lavender_bloom",
      ),
      WorkspaceConfig(
        id = "ws_shopping",
        name = "Shopping",
        description = "Discounts, currency conversion, unit pricing, taxes & tips",
        iconKey = "shopping",
        accentHex = "#0CA678",
        isBuiltIn = true,
        toolIds = listOf("discount_calculator", "currency_converter", "unit_price_comparator", "tax_calculator", "tip_calculator"),
        favouriteToolIds = listOf("discount_calculator", "currency_converter", "unit_price_comparator", "tip_calculator"),
        quickShortcutIds = listOf("discount_calculator", "currency_converter", "unit_price_comparator", "tax_calculator"),
        overrideStyleId = "swiss_minimalism",
        overrideThemeId = "arctic_blue",
      ),
      WorkspaceConfig(
        id = "ws_creative",
        name = "Creative",
        description = "Image studio, colour picker, palettes, gradients & text styler",
        iconKey = "palette",
        accentHex = "#AE3EC9",
        isBuiltIn = true,
        toolIds = listOf("image_compressor", "image_resizer", "image_converter", "color_picker", "image_palette_generator", "gradient_generator", "unicode_styler"),
        favouriteToolIds = listOf("color_picker", "image_palette_generator", "gradient_generator", "image_compressor"),
        quickShortcutIds = listOf("color_picker", "gradient_generator", "image_compressor", "image_resizer"),
        overrideStyleId = "glassmorphism",
        overrideThemeId = "aurora_teal",
      ),
      WorkspaceConfig(
        id = "ws_finance",
        name = "Finance",
        description = "Loan EMI, compound interest, savings goals, taxes & bills",
        iconKey = "finance",
        accentHex = "#1B873F",
        isBuiltIn = true,
        toolIds = listOf("loan_emi", "interest_calculator", "savings_goal", "tax_calculator", "currency_converter", "bill_splitter"),
        favouriteToolIds = listOf("loan_emi", "interest_calculator", "savings_goal", "currency_converter"),
        quickShortcutIds = listOf("loan_emi", "savings_goal", "tax_calculator", "currency_converter"),
        overrideDensity = DensityMode.COMFORTABLE,
      ),
      WorkspaceConfig(
        id = "ws_productivity",
        name = "Productivity",
        description = "Stopwatch, timers, HIIT intervals, text cleaners & PDF tools",
        iconKey = "timer",
        accentHex = "#D97706",
        isBuiltIn = true,
        toolIds = listOf("stopwatch", "countdown_timer", "pomodoro_timer", "hiit_timer", "word_counter", "find_and_replace", "pdf_merge_split"),
        favouriteToolIds = listOf("stopwatch", "countdown_timer", "pomodoro_timer", "word_counter"),
        quickShortcutIds = listOf("stopwatch", "pomodoro_timer", "hiit_timer", "find_and_replace"),
        overrideDensity = DensityMode.COMPACT,
      ),
    )
  }
}

/**
 * Resolved effective configuration applying the 5-level hierarchy:
 * 1. Application Defaults
 * 2. Global User Preferences
 * 3. Active Workspace Preferences
 * 4. Screen-Specific Overrides
 * 5. Individual Component Overrides
 */
@Immutable
data class ResolvedPersonalization(
  val effectiveAppearance: AppearanceConfig,
  val activeWorkspace: WorkspaceConfig?,
  val effectiveTypography: TypographyConfig,
  val effectiveIcons: IconConfig,
  val effectiveNavigation: NavigationConfig,
  val effectiveDensity: LayoutDensityConfig,
  val effectiveMotion: MotionCustomizationConfig,
  val effectiveDashboard: DashboardLayoutConfig,
  val toolPresets: ToolAppearancePresets,
  val customThemes: List<CustomThemeDefinition>,
  val screenOverrides: Map<String, ScreenLayoutConfig>,
) {
  fun componentOverride(screenId: String, componentId: String): ComponentOverride? =
    screenOverrides[screenId]?.components?.get(componentId)

  fun isComponentVisible(screenId: String, componentId: String): Boolean =
    componentOverride(screenId, componentId)?.visible ?: true

  fun densityForContext(context: String): DensityMode = when (context) {
    "dashboard" -> effectiveDensity.dashboardDensity ?: effectiveDensity.globalDensity
    "tools" -> effectiveDensity.toolsDensity ?: effectiveDensity.globalDensity
    "editors" -> effectiveDensity.editorsDensity ?: effectiveDensity.globalDensity
    "settings" -> effectiveDensity.settingsDensity ?: effectiveDensity.globalDensity
    "results" -> effectiveDensity.resultsDensity ?: effectiveDensity.globalDensity
    else -> effectiveDensity.globalDensity
  }
}

object PersonalizationResolver {
  fun resolve(
    globalAppearance: AppearanceConfig,
    state: PersonalizationState,
    systemAnimationsDisabled: Boolean = false,
  ): ResolvedPersonalization {
    val ws = state.activeWorkspace
    val isDefaultWs = ws == null || ws.id == "ws_default"

    val effStyleId = if (!isDefaultWs && !ws?.overrideStyleId.isNullOrBlank()) ws!!.overrideStyleId!! else globalAppearance.styleId
    val effThemeId = if (!isDefaultWs && !ws?.overrideThemeId.isNullOrBlank()) ws!!.overrideThemeId!! else globalAppearance.themeId
    val effThemeMode = if (!isDefaultWs && ws?.overrideThemeMode != null) ws.overrideThemeMode else globalAppearance.themeMode
    val effDensityMode = if (!isDefaultWs && ws?.overrideDensity != null) ws.overrideDensity else state.layoutDensity.globalDensity

    val wsFontId = if (!isDefaultWs && !ws?.overrideFontId.isNullOrBlank()) ws!!.overrideFontId!! else state.typography.globalFontId
    val effTypography = if (wsFontId != state.typography.globalFontId) {
      state.typography.copy(
        globalFontId = wsFontId,
        headingFontId = wsFontId,
        bodyFontId = wsFontId,
      )
    } else {
      state.typography
    }

    val effMotion = if (!isDefaultWs && ws?.overrideMotionPreset != null) {
      MotionCustomizationConfig.fromPreset(ws.overrideMotionPreset).copy(
        hapticsEnabled = state.motion.hapticsEnabled,
        hapticIntensity = state.motion.hapticIntensity,
        soundFeedbackEnabled = state.motion.soundFeedbackEnabled,
        soundVolumePercent = state.motion.soundVolumePercent,
      )
    } else {
      state.motion
    }.let { m ->
      if (systemAnimationsDisabled && m.respectSystemReducedMotion) {
        m.copy(
          intensity = AnimationIntensity.MINIMAL,
          screenTransitionsEnabled = false,
          cardEntranceEnabled = false,
          ambientEffectsEnabled = false,
        )
      } else {
        m
      }
    }

    val effNav = if (!isDefaultWs && ws?.overrideNavPresentation != null) {
      state.navigation.copy(presentation = ws.overrideNavPresentation)
    } else {
      state.navigation
    }

    val effDash = if (!isDefaultWs && ws?.overrideDashboardLayout != null) {
      state.dashboard.copy(layoutMode = ws.overrideDashboardLayout)
    } else {
      state.dashboard
    }

    val effAppearance = globalAppearance.copy(
      styleId = effStyleId,
      themeId = effThemeId,
      themeMode = effThemeMode,
      useDynamicColor = if (!isDefaultWs && !ws?.overrideThemeId.isNullOrBlank()) false else globalAppearance.useDynamicColor,
      fontOverride = effTypography.legacyFontChoiceOrNull() ?: globalAppearance.fontOverride,
      fontScale = effTypography.fontScale,
      densityMode = effDensityMode,
      cornerOverrideDp = state.layoutDensity.cornerRadiusOverrideDp ?: globalAppearance.cornerOverrideDp,
      animationIntensity = effMotion.intensity,
      hapticsEnabled = effMotion.hapticsEnabled,
      hapticIntensity = effMotion.hapticIntensity,
      soundFeedbackEnabled = effMotion.soundFeedbackEnabled,
      soundVolumePercent = effMotion.soundVolumePercent,
    )

    val effDensity = state.layoutDensity.copy(globalDensity = effDensityMode)

    return ResolvedPersonalization(
      effectiveAppearance = effAppearance,
      activeWorkspace = ws,
      effectiveTypography = effTypography,
      effectiveIcons = state.icons,
      effectiveNavigation = effNav,
      effectiveDensity = effDensity,
      effectiveMotion = effMotion,
      effectiveDashboard = effDash,
      toolPresets = state.toolPresets,
      customThemes = state.customThemes,
      screenOverrides = state.screenOverrides,
    )
  }
}

enum class ScopedResetType(val label: String, val warning: String) {
  CURRENT_SCREEN("Reset Screen Layout", "Restores component visibility, order, and sizing for this screen only."),
  DASHBOARD("Reset Dashboard Layout", "Restores default dashboard sections, card sizes, and category order."),
  THEME("Reset Colour Theme", "Restores the default colour theme without deleting saved custom themes."),
  TYPOGRAPHY("Reset Typography", "Restores default OmniKit font families, text scale, and spacing."),
  ICONS("Reset Icon Settings", "Restores default icon family, sizing, and per-tool icon assignments."),
  NAVIGATION_LAYOUT("Reset Navigation & Density", "Restores default navigation bar and interface spacing."),
  WORKSPACE("Reset Current Workspace", "Clears workspace-specific appearance overrides while keeping your tools and files."),
  MOTION("Reset Motion & Feedback", "Restores default Balanced motion and haptic preferences."),
  ALL_CUSTOMIZATION("Reset All Personalization", "Restores global defaults across styles, themes, layout, typography, icons, navigation, and motion. Saved histories remain untouched."),
}

object BuiltInDashboardPresets {
  val presets: List<DashboardPreset> = listOf(
    DashboardPreset(
      id = "preset_all_in_one",
      name = "All-in-One",
      description = "Complete dashboard with shortcuts, favourites, recents, and categories",
      isBuiltIn = true,
      layout = DashboardLayoutConfig(),
    ),
    DashboardPreset(
      id = "preset_minimal",
      name = "Minimal",
      description = "Distraction-free shortcut cards & clean category access",
      isBuiltIn = true,
      layout = DashboardLayoutConfig(
        layoutMode = DashboardLayoutMode.MINIMAL_SHORTCUTS,
        sections = DashboardLayoutConfig.defaultSections().map { sec ->
          sec.copy(
            visible = sec.sectionId in setOf(DashboardSection.QUICK_SHORTCUTS.id, DashboardSection.CATEGORIES.id),
          )
        },
      ),
    ),
    DashboardPreset(
      id = "preset_productivity",
      name = "Productivity",
      description = "Recents, frequent tools & custom collections up front",
      isBuiltIn = true,
      layout = DashboardLayoutConfig(
        layoutMode = DashboardLayoutMode.GRID_2,
        sections = listOf(
          DashboardSectionConfig(DashboardSection.FAVOURITES.id, true, 0),
          DashboardSectionConfig(DashboardSection.FREQUENT.id, true, 1),
          DashboardSectionConfig(DashboardSection.RECENT.id, true, 2),
          DashboardSectionConfig("collections", true, 3),
          DashboardSectionConfig(DashboardSection.QUICK_SHORTCUTS.id, true, 4),
          DashboardSectionConfig(DashboardSection.CATEGORIES.id, true, 5, layoutStyle = DashboardSectionLayout.GRID),
          DashboardSectionConfig(DashboardSection.SUGGESTED.id, false, 6),
        ),
      ),
    ),
    DashboardPreset(
      id = "preset_calc_focus",
      name = "Calculator Focus",
      description = "Compact list keeping math, finance & converters front and centre",
      isBuiltIn = true,
      layout = DashboardLayoutConfig(
        layoutMode = DashboardLayoutMode.COMPACT_LIST,
        sections = DashboardLayoutConfig.defaultSections(),
      ),
    ),
    DashboardPreset(
      id = "preset_creative",
      name = "Creative Bento",
      description = "Bento grid highlights for image, colour, and writing workflows",
      isBuiltIn = true,
      layout = DashboardLayoutConfig(
        layoutMode = DashboardLayoutMode.BENTO,
        sections = DashboardLayoutConfig.defaultSections().map {
          it.copy(size = if (it.sectionId == DashboardSection.FAVOURITES.id) ComponentSize.LARGE else ComponentSize.MEDIUM)
        },
      ),
    ),
    DashboardPreset(
      id = "preset_compact",
      name = "Compact Grid",
      description = "Three-column compact grid fitting maximum tools per screen",
      isBuiltIn = true,
      layout = DashboardLayoutConfig(
        layoutMode = DashboardLayoutMode.GRID_3,
        sections = DashboardLayoutConfig.defaultSections().map { it.copy(size = ComponentSize.SMALL) },
      ),
    ),
    DashboardPreset(
      id = "preset_large",
      name = "Large Cards",
      description = "Extra-readable showcase cards with generous spacing",
      isBuiltIn = true,
      layout = DashboardLayoutConfig(
        layoutMode = DashboardLayoutMode.LARGE_CARDS,
        sections = DashboardLayoutConfig.defaultSections().map { it.copy(size = ComponentSize.LARGE) },
      ),
    ),
  )

  fun defaultCategoryOrder(): List<String> = ToolCategory.entries.map { it.id }
}
