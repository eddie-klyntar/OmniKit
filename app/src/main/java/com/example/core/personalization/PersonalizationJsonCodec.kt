package com.example.core.personalization

import com.example.core.design.AnimationIntensity
import com.example.core.design.DensityMode
import com.example.core.design.HapticIntensity
import com.example.core.design.ThemeMode
import org.json.JSONArray
import org.json.JSONObject

enum class ExportScope(val id: String, val label: String) {
  FULL("full", "Full Personalization Backup"),
  THEME_ONLY("theme", "Custom Theme"),
  WORKSPACE_ONLY("workspace", "Workspace Profile"),
  DASHBOARD_ONLY("dashboard", "Dashboard Layout"),
  TYPOGRAPHY_ONLY("typography", "Typography Preset"),
  ICON_ONLY("icons", "Icon Style Preset"),
}

data class ImportPayloadResult(
  val scope: ExportScope,
  val state: PersonalizationState? = null,
  val theme: CustomThemeDefinition? = null,
  val workspace: WorkspaceConfig? = null,
  val dashboard: DashboardLayoutConfig? = null,
  val typography: TypographyConfig? = null,
  val icons: IconConfig? = null,
)

object PersonalizationJsonCodec {
  private const val MAX_JSON_BYTES = 5 * 1024 * 1024 // 5 MB safety cap
  private val HEX_REGEX = Regex("^#([0-9A-Fa-f]{6}|[0-9A-Fa-f]{8})$")

  fun sanitizeHex(hex: String?, fallback: String): String {
    val trimmed = hex?.trim().orEmpty()
    return if (HEX_REGEX.matches(trimmed)) trimmed.uppercase() else fallback
  }

  fun encodeState(state: PersonalizationState): String {
    val root = JSONObject()
    root.put("omnikitPersonalization", true)
    root.put("schemaVersion", PERSONALIZATION_SCHEMA_VERSION)
    root.put("scope", ExportScope.FULL.id)
    root.put("activeWorkspaceId", state.activeWorkspaceId)
    root.put("workspaces", JSONArray().apply { state.workspaces.forEach { put(encodeWorkspace(it)) } })
    root.put("customThemes", JSONArray().apply { state.customThemes.forEach { put(encodeCustomTheme(it)) } })
    root.put("typography", encodeTypography(state.typography))
    root.put("savedTypographyPresets", JSONArray().apply { state.savedTypographyPresets.forEach { put(encodeSavedTypography(it)) } })
    root.put("icons", encodeIconConfig(state.icons))
    root.put("savedIconPresets", JSONArray().apply { state.savedIconPresets.forEach { put(encodeSavedIcon(it)) } })
    root.put("navigation", encodeNavigation(state.navigation))
    root.put("layoutDensity", encodeLayoutDensity(state.layoutDensity))
    root.put("motion", encodeMotion(state.motion))
    root.put("dashboard", encodeDashboard(state.dashboard))
    root.put("customDashboardPresets", JSONArray().apply { state.customDashboardPresets.forEach { put(encodeDashboardPreset(it)) } })
    root.put("screenOverrides", JSONObject().apply {
      state.screenOverrides.forEach { (k, v) -> put(k, encodeScreenLayout(v)) }
    })
    root.put("toolPresets", encodeToolPresets(state.toolPresets))
    root.put("appearanceProfiles", JSONArray().apply { state.appearanceProfiles.forEach { put(encodeAppearanceProfile(it)) } })
    root.put("importedFonts", JSONArray().apply { state.importedFonts.forEach { put(encodeFontOption(it)) } })
    root.put("recentColorHexes", JSONArray(state.recentColorHexes))
    root.put("recentWorkspaceIds", JSONArray(state.recentWorkspaceIds))
    return root.toString(2)
  }

  fun encodeSingleTheme(theme: CustomThemeDefinition): String = JSONObject().apply {
    put("omnikitPersonalization", true)
    put("schemaVersion", PERSONALIZATION_SCHEMA_VERSION)
    put("scope", ExportScope.THEME_ONLY.id)
    put("theme", encodeCustomTheme(theme))
  }.toString(2)

  fun encodeSingleWorkspace(workspace: WorkspaceConfig): String = JSONObject().apply {
    put("omnikitPersonalization", true)
    put("schemaVersion", PERSONALIZATION_SCHEMA_VERSION)
    put("scope", ExportScope.WORKSPACE_ONLY.id)
    put("workspace", encodeWorkspace(workspace))
  }.toString(2)

  fun encodeDashboardOnly(dashboard: DashboardLayoutConfig): String = JSONObject().apply {
    put("omnikitPersonalization", true)
    put("schemaVersion", PERSONALIZATION_SCHEMA_VERSION)
    put("scope", ExportScope.DASHBOARD_ONLY.id)
    put("dashboard", encodeDashboard(dashboard))
  }.toString(2)

  fun encodeTypographyOnly(typography: TypographyConfig): String = JSONObject().apply {
    put("omnikitPersonalization", true)
    put("schemaVersion", PERSONALIZATION_SCHEMA_VERSION)
    put("scope", ExportScope.TYPOGRAPHY_ONLY.id)
    put("typography", encodeTypography(typography))
  }.toString(2)

  fun encodeIconsOnly(icons: IconConfig): String = JSONObject().apply {
    put("omnikitPersonalization", true)
    put("schemaVersion", PERSONALIZATION_SCHEMA_VERSION)
    put("scope", ExportScope.ICON_ONLY.id)
    put("icons", encodeIconConfig(icons))
  }.toString(2)

  fun decodeState(rawJson: String): Result<PersonalizationState> = runCatching {
    require(rawJson.length <= MAX_JSON_BYTES) { "Backup JSON exceeds 5 MB limit" }
    val root = JSONObject(rawJson)
    val version = root.optInt("schemaVersion", 1)
    require(version in 1..PERSONALIZATION_SCHEMA_VERSION + 2) { "Unsupported schemaVersion: $version" }

    // v1 -> v2 migration guarantees built-in workspaces & sections are present cleanly
    val decodedWorkspaces = decodeList(root.optJSONArray("workspaces"), ::decodeWorkspace)
    val mergedWorkspaces = ensureDefaultWorkspacesPresent(decodedWorkspaces)
    val activeWsId = root.optString("activeWorkspaceId", "ws_default").ifBlank { "ws_default" }
      .let { id -> if (mergedWorkspaces.any { it.id == id }) id else "ws_default" }

    val customThemes = decodeList(root.optJSONArray("customThemes"), ::decodeCustomTheme)
    val typography = root.optJSONObject("typography")?.let(::decodeTypography) ?: TypographyConfig()
    val savedTypo = decodeList(root.optJSONArray("savedTypographyPresets"), ::decodeSavedTypography)
    val icons = root.optJSONObject("icons")?.let(::decodeIconConfig) ?: IconConfig()
    val savedIcons = decodeList(root.optJSONArray("savedIconPresets"), ::decodeSavedIcon)
    val navigation = root.optJSONObject("navigation")?.let(::decodeNavigation) ?: NavigationConfig()
    val density = root.optJSONObject("layoutDensity")?.let(::decodeLayoutDensity) ?: LayoutDensityConfig()
    val motion = root.optJSONObject("motion")?.let(::decodeMotion) ?: MotionCustomizationConfig()
    val dashboard = root.optJSONObject("dashboard")?.let(::decodeDashboard) ?: DashboardLayoutConfig()
    val customPresets = decodeList(root.optJSONArray("customDashboardPresets"), ::decodeDashboardPreset)

    val screenOverrides = mutableMapOf<String, ScreenLayoutConfig>()
    root.optJSONObject("screenOverrides")?.let { obj ->
      val keys = obj.keys()
      while (keys.hasNext()) {
        val k = keys.next()
        obj.optJSONObject(k)?.let { screenOverrides[k] = decodeScreenLayout(k, it) }
      }
    }

    val toolPresets = root.optJSONObject("toolPresets")?.let(::decodeToolPresets) ?: ToolAppearancePresets()
    val appearanceProfiles = decodeList(root.optJSONArray("appearanceProfiles"), ::decodeAppearanceProfile)
    val importedFonts = decodeList(root.optJSONArray("importedFonts"), ::decodeFontOption)
    val recentColors = decodeStringList(root.optJSONArray("recentColorHexes"))
      .mapNotNull { hex -> if (HEX_REGEX.matches(hex)) hex.uppercase() else null }
      .ifEmpty { PersonalizationState().recentColorHexes }
    val recentWs = decodeStringList(root.optJSONArray("recentWorkspaceIds"))
      .ifEmpty { listOf(activeWsId) }

    PersonalizationState(
      schemaVersion = PERSONALIZATION_SCHEMA_VERSION,
      activeWorkspaceId = activeWsId,
      workspaces = mergedWorkspaces,
      customThemes = customThemes,
      typography = typography,
      savedTypographyPresets = savedTypo,
      icons = icons,
      savedIconPresets = savedIcons,
      navigation = navigation,
      layoutDensity = density,
      motion = motion,
      dashboard = dashboard,
      customDashboardPresets = customPresets,
      screenOverrides = screenOverrides,
      toolPresets = toolPresets,
      appearanceProfiles = appearanceProfiles,
      importedFonts = importedFonts,
      recentColorHexes = recentColors,
      recentWorkspaceIds = recentWs,
    )
  }

  fun decodeScopedImport(rawJson: String): Result<ImportPayloadResult> = runCatching {
    require(rawJson.length <= MAX_JSON_BYTES) { "Import file exceeds 5 MB limit" }
    val root = JSONObject(rawJson)
    val isMarker = root.optBoolean("omnikitPersonalization", false) || root.has("schemaVersion")
    require(isMarker) { "File is not a valid OmniKit personalization export" }

    val scopeStr = root.optString("scope", ExportScope.FULL.id)
    val scope = ExportScope.entries.firstOrNull { it.id == scopeStr } ?: ExportScope.FULL

    when (scope) {
      ExportScope.FULL -> ImportPayloadResult(scope = ExportScope.FULL, state = decodeState(rawJson).getOrThrow())
      ExportScope.THEME_ONLY -> {
        val obj = root.optJSONObject("theme") ?: error("Missing theme object")
        ImportPayloadResult(scope = ExportScope.THEME_ONLY, theme = decodeCustomTheme(obj))
      }
      ExportScope.WORKSPACE_ONLY -> {
        val obj = root.optJSONObject("workspace") ?: error("Missing workspace object")
        ImportPayloadResult(scope = ExportScope.WORKSPACE_ONLY, workspace = decodeWorkspace(obj))
      }
      ExportScope.DASHBOARD_ONLY -> {
        val obj = root.optJSONObject("dashboard") ?: error("Missing dashboard object")
        ImportPayloadResult(scope = ExportScope.DASHBOARD_ONLY, dashboard = decodeDashboard(obj))
      }
      ExportScope.TYPOGRAPHY_ONLY -> {
        val obj = root.optJSONObject("typography") ?: error("Missing typography object")
        ImportPayloadResult(scope = ExportScope.TYPOGRAPHY_ONLY, typography = decodeTypography(obj))
      }
      ExportScope.ICON_ONLY -> {
        val obj = root.optJSONObject("icons") ?: error("Missing icons object")
        ImportPayloadResult(scope = ExportScope.ICON_ONLY, icons = decodeIconConfig(obj))
      }
    }
  }

  private fun ensureDefaultWorkspacesPresent(decoded: List<WorkspaceConfig>): List<WorkspaceConfig> {
    if (decoded.isEmpty()) return PersonalizationState.defaultWorkspaces()
    val byId = decoded.associateBy { it.id }
    val builtIns = PersonalizationState.defaultWorkspaces().map { def -> byId[def.id] ?: def }
    val builtInIds = builtIns.map { it.id }.toSet()
    val custom = decoded.filter { it.id !in builtInIds }
    return builtIns + custom
  }

  // ---- Encoders ----
  private fun encodeWorkspace(w: WorkspaceConfig) = JSONObject().apply {
    put("id", w.id)
    put("name", w.name)
    put("description", w.description)
    put("iconKey", w.iconKey)
    put("accentHex", w.accentHex)
    put("isBuiltIn", w.isBuiltIn)
    put("toolIds", JSONArray(w.toolIds))
    put("favouriteToolIds", JSONArray(w.favouriteToolIds))
    put("quickShortcutIds", JSONArray(w.quickShortcutIds))
    put("collectionIds", JSONArray(w.collectionIds))
    putOpt("overrideStyleId", w.overrideStyleId)
    putOpt("overrideThemeId", w.overrideThemeId)
    putOpt("overrideThemeMode", w.overrideThemeMode?.name)
    putOpt("overrideDensity", w.overrideDensity?.name)
    putOpt("overrideFontId", w.overrideFontId)
    putOpt("overrideMotionPreset", w.overrideMotionPreset?.name)
    putOpt("overrideDashboardLayout", w.overrideDashboardLayout?.name)
    putOpt("overrideNavPresentation", w.overrideNavPresentation?.name)
    put("createdAtMs", w.createdAtMs)
    put("updatedAtMs", w.updatedAtMs)
  }

  private fun encodePalette(p: ThemePaletteColors) = JSONObject().apply {
    put("primaryHex", p.primaryHex)
    put("secondaryHex", p.secondaryHex)
    put("tertiaryHex", p.tertiaryHex)
    put("backgroundHex", p.backgroundHex)
    put("surfaceHex", p.surfaceHex)
    put("surfaceVariantHex", p.surfaceVariantHex)
    put("outlineHex", p.outlineHex)
    put("primaryTextHex", p.primaryTextHex)
    put("secondaryTextHex", p.secondaryTextHex)
    put("disabledTextHex", p.disabledTextHex)
    put("selectionHex", p.selectionHex)
    put("errorHex", p.errorHex)
    put("warningHex", p.warningHex)
    put("successHex", p.successHex)
    put("infoHex", p.infoHex)
    put("accentHex", p.accentHex)
  }

  private fun encodeCustomTheme(t: CustomThemeDefinition) = JSONObject().apply {
    put("id", t.id)
    put("name", t.name)
    put("description", t.description)
    put("isDarkDefault", t.isDarkDefault)
    put("isOled", t.isOled)
    put("isFavourite", t.isFavourite)
    put("light", encodePalette(t.light))
    put("dark", encodePalette(t.dark))
    put("createdAtMs", t.createdAtMs)
    put("updatedAtMs", t.updatedAtMs)
  }

  private fun encodeTypography(t: TypographyConfig) = JSONObject().apply {
    put("globalFontId", t.globalFontId)
    put("headingFontId", t.headingFontId)
    put("bodyFontId", t.bodyFontId)
    put("numericalFontId", t.numericalFontId)
    put("monoFontId", t.monoFontId)
    putOpt("dashboardFontId", t.dashboardFontId)
    putOpt("navFontId", t.navFontId)
    putOpt("toolFontId", t.toolFontId)
    putOpt("resultFontId", t.resultFontId)
    put("fontScale", t.fontScale.toDouble())
    put("weightStep", t.weightStep)
    put("lineHeightScale", t.lineHeightScale.toDouble())
    put("letterSpacingEm", t.letterSpacingEm.toDouble())
    put("tabularNumbers", t.tabularNumbers)
    put("numericalRightAlign", t.numericalRightAlign)
  }

  private fun encodeSavedTypography(p: SavedTypographyPreset) = JSONObject().apply {
    put("id", p.id)
    put("name", p.name)
    put("description", p.description)
    put("config", encodeTypography(p.config))
    put("createdAtMs", p.createdAtMs)
  }

  private fun encodeIconConfig(i: IconConfig) = JSONObject().apply {
    put("family", i.family.name)
    put("iconSizeDp", i.iconSizeDp.toDouble())
    put("containerSizeDp", i.containerSizeDp.toDouble())
    put("colorMode", i.colorMode.name)
    put("bgStyle", i.bgStyle.name)
    put("alignment", i.alignment.name)
    put("customToolIcons", JSONObject().apply { i.customToolIcons.forEach { (k, v) -> put(k, v) } })
  }

  private fun encodeSavedIcon(p: SavedIconPreset) = JSONObject().apply {
    put("id", p.id)
    put("name", p.name)
    put("description", p.description)
    put("config", encodeIconConfig(p.config))
    put("createdAtMs", p.createdAtMs)
  }

  private fun encodeNavigation(n: NavigationConfig) = JSONObject().apply {
    put("presentation", n.presentation.name)
    put("showLabels", n.showLabels)
    put("compactDensity", n.compactDensity)
    put("pillActiveIndicator", n.pillActiveIndicator)
    put("destinations", JSONArray().apply {
      n.destinations.forEach { d ->
        put(JSONObject().apply {
          put("id", d.id)
          put("label", d.label)
          put("iconKey", d.iconKey)
          put("visible", d.visible)
          put("order", d.order)
          put("lockedVisible", d.lockedVisible)
        })
      }
    })
  }

  private fun encodeLayoutDensity(d: LayoutDensityConfig) = JSONObject().apply {
    put("globalDensity", d.globalDensity.name)
    putOpt("dashboardDensity", d.dashboardDensity?.name)
    putOpt("toolsDensity", d.toolsDensity?.name)
    putOpt("editorsDensity", d.editorsDensity?.name)
    putOpt("settingsDensity", d.settingsDensity?.name)
    putOpt("resultsDensity", d.resultsDensity?.name)
    put("cardPaddingDp", d.cardPaddingDp.toDouble())
    put("screenMarginDp", d.screenMarginDp.toDouble())
    put("sectionGapDp", d.sectionGapDp.toDouble())
    put("gridSpacingDp", d.gridSpacingDp.toDouble())
    putOpt("cornerRadiusOverrideDp", d.cornerRadiusOverrideDp?.toDouble())
    put("elevationScale", d.elevationScale.toDouble())
    put("componentScale", d.componentScale.toDouble())
  }

  private fun encodeMotion(m: MotionCustomizationConfig) = JSONObject().apply {
    put("preset", m.preset.name)
    put("intensity", m.intensity.name)
    put("screenTransitionsEnabled", m.screenTransitionsEnabled)
    put("cardEntranceEnabled", m.cardEntranceEnabled)
    put("buttonFeedbackEnabled", m.buttonFeedbackEnabled)
    put("pressAnimationsEnabled", m.pressAnimationsEnabled)
    put("loadingAnimationsEnabled", m.loadingAnimationsEnabled)
    put("numberAnimationsEnabled", m.numberAnimationsEnabled)
    put("ambientEffectsEnabled", m.ambientEffectsEnabled)
    put("hapticsEnabled", m.hapticsEnabled)
    put("hapticIntensity", m.hapticIntensity.name)
    put("soundFeedbackEnabled", m.soundFeedbackEnabled)
    put("soundVolumePercent", m.soundVolumePercent)
    put("respectSystemReducedMotion", m.respectSystemReducedMotion)
  }

  private fun encodeDashboard(d: DashboardLayoutConfig) = JSONObject().apply {
    put("layoutMode", d.layoutMode.name)
    put("sections", JSONArray().apply {
      d.sections.forEach { s ->
        put(JSONObject().apply {
          put("sectionId", s.sectionId)
          put("visible", s.visible)
          put("order", s.order)
          putOpt("customTitle", s.customTitle)
          put("collapsed", s.collapsed)
          put("size", s.size.name)
          put("density", s.density.name)
          put("layoutStyle", s.layoutStyle.name)
        })
      }
    })
    put("cardSizes", JSONObject().apply { d.cardSizes.forEach { (k, v) -> put(k, v.name) } })
    put("collections", JSONArray().apply {
      d.collections.forEach { c ->
        put(JSONObject().apply {
          put("id", c.id)
          put("name", c.name)
          put("iconKey", c.iconKey)
          put("toolIds", JSONArray(c.toolIds))
          put("layoutStyle", c.layoutStyle.name)
          put("pinnedToDashboard", c.pinnedToDashboard)
          put("createdAtMs", c.createdAtMs)
        })
      }
    })
  }

  private fun encodeDashboardPreset(p: DashboardPreset) = JSONObject().apply {
    put("id", p.id)
    put("name", p.name)
    put("description", p.description)
    put("isBuiltIn", p.isBuiltIn)
    put("layout", encodeDashboard(p.layout))
    put("hiddenToolIds", JSONArray(p.hiddenToolIds.toList()))
    put("hiddenCategoryIds", JSONArray(p.hiddenCategoryIds.toList()))
    put("createdAtMs", p.createdAtMs)
  }

  private fun encodeScreenLayout(s: ScreenLayoutConfig) = JSONObject().apply {
    put("screenId", s.screenId)
    put("compactMode", s.compactMode)
    put("components", JSONObject().apply {
      s.components.forEach { (id, c) ->
        put(id, JSONObject().apply {
          put("componentId", c.componentId)
          put("visible", c.visible)
          put("order", c.order)
          put("size", c.size.name)
          put("alignment", c.alignment.name)
          putOpt("cornerRadiusDp", c.cornerRadiusDp?.toDouble())
          put("spacingScale", c.spacingScale.toDouble())
          put("typographyScale", c.typographyScale.toDouble())
          put("surfaceEmphasis", c.surfaceEmphasis)
        })
      }
    })
  }

  private fun encodeToolPresets(p: ToolAppearancePresets) = JSONObject().apply {
    put("calculator", JSONObject().apply {
      put("keypadSize", p.calculator.keypadSize.name)
      put("resultSize", p.calculator.resultSize.name)
      put("showScientificByDefault", p.calculator.showScientificByDefault)
      put("emphasizeEqualsButton", p.calculator.emphasizeEqualsButton)
      put("showFullPrecisionRow", p.calculator.showFullPrecisionRow)
    })
    put("text", JSONObject().apply {
      put("editorFontScale", p.text.editorFontScale.toDouble())
      put("lineSpacingMultiplier", p.text.lineSpacingMultiplier.toDouble())
      put("compactToolbar", p.text.compactToolbar)
      put("showLiveCounters", p.text.showLiveCounters)
    })
    put("image", JSONObject().apply {
      put("previewHeightFraction", p.image.previewHeightFraction.toDouble())
      put("denseControls", p.image.denseControls)
      put("showMetadataBanner", p.image.showMetadataBanner)
    })
    put("color", JSONObject().apply {
      put("wheelSize", p.color.wheelSize.name)
      put("showHexPanel", p.color.showHexPanel)
      put("gridSwatches", p.color.gridSwatches)
    })
    put("timer", JSONObject().apply {
      put("circularProgress", p.timer.circularProgress)
      put("digitSize", p.timer.digitSize.name)
      put("inlineControls", p.timer.inlineControls)
    })
  }

  private fun encodeAppearanceProfile(a: AppearanceProfilePreset) = JSONObject().apply {
    put("id", a.id)
    put("name", a.name)
    put("description", a.description)
    put("styleId", a.styleId)
    put("themeId", a.themeId)
    put("density", a.density.name)
    put("fontId", a.fontId)
    put("iconFamily", a.iconFamily.name)
    put("motionPreset", a.motionPreset.name)
    put("createdAtMs", a.createdAtMs)
  }

  private fun encodeFontOption(f: FontFamilyOption) = JSONObject().apply {
    put("id", f.id)
    put("label", f.label)
    put("category", f.category)
    put("previewSample", f.previewSample)
    put("isSystemFont", f.isSystemFont)
    put("isImported", f.isImported)
    putOpt("filePath", f.filePath)
  }

  // ---- Decoders ----
  private fun decodeWorkspace(o: JSONObject): WorkspaceConfig = WorkspaceConfig(
    id = o.optString("id").ifBlank { "ws_custom_${System.currentTimeMillis()}" },
    name = o.optString("name", "Workspace").ifBlank { "Workspace" },
    description = o.optString("description", ""),
    iconKey = o.optString("iconKey", "work").ifBlank { "work" },
    accentHex = sanitizeHex(o.optString("accentHex"), "#3B5BDB"),
    isBuiltIn = o.optBoolean("isBuiltIn", false),
    toolIds = decodeStringList(o.optJSONArray("toolIds")),
    favouriteToolIds = decodeStringList(o.optJSONArray("favouriteToolIds")),
    quickShortcutIds = decodeStringList(o.optJSONArray("quickShortcutIds")),
    collectionIds = decodeStringList(o.optJSONArray("collectionIds")),
    overrideStyleId = optNonBlank(o, "overrideStyleId"),
    overrideThemeId = optNonBlank(o, "overrideThemeId"),
    overrideThemeMode = optEnum(o, "overrideThemeMode", ThemeMode.entries),
    overrideDensity = optEnum(o, "overrideDensity", DensityMode.entries),
    overrideFontId = optNonBlank(o, "overrideFontId"),
    overrideMotionPreset = optEnum(o, "overrideMotionPreset", MotionPresetMode.entries),
    overrideDashboardLayout = optEnum(o, "overrideDashboardLayout", DashboardLayoutMode.entries),
    overrideNavPresentation = optEnum(o, "overrideNavPresentation", NavPresentation.entries),
    createdAtMs = o.optLong("createdAtMs", System.currentTimeMillis()),
    updatedAtMs = o.optLong("updatedAtMs", System.currentTimeMillis()),
  )

  private fun decodePalette(o: JSONObject?, defaults: ThemePaletteColors): ThemePaletteColors {
    if (o == null) return defaults
    return ThemePaletteColors(
      primaryHex = sanitizeHex(o.optString("primaryHex"), defaults.primaryHex),
      secondaryHex = sanitizeHex(o.optString("secondaryHex"), defaults.secondaryHex),
      tertiaryHex = sanitizeHex(o.optString("tertiaryHex"), defaults.tertiaryHex),
      backgroundHex = sanitizeHex(o.optString("backgroundHex"), defaults.backgroundHex),
      surfaceHex = sanitizeHex(o.optString("surfaceHex"), defaults.surfaceHex),
      surfaceVariantHex = sanitizeHex(o.optString("surfaceVariantHex"), defaults.surfaceVariantHex),
      outlineHex = sanitizeHex(o.optString("outlineHex"), defaults.outlineHex),
      primaryTextHex = sanitizeHex(o.optString("primaryTextHex"), defaults.primaryTextHex),
      secondaryTextHex = sanitizeHex(o.optString("secondaryTextHex"), defaults.secondaryTextHex),
      disabledTextHex = sanitizeHex(o.optString("disabledTextHex"), defaults.disabledTextHex),
      selectionHex = sanitizeHex(o.optString("selectionHex"), defaults.selectionHex),
      errorHex = sanitizeHex(o.optString("errorHex"), defaults.errorHex),
      warningHex = sanitizeHex(o.optString("warningHex"), defaults.warningHex),
      successHex = sanitizeHex(o.optString("successHex"), defaults.successHex),
      infoHex = sanitizeHex(o.optString("infoHex"), defaults.infoHex),
      accentHex = sanitizeHex(o.optString("accentHex"), defaults.accentHex),
    )
  }

  private fun decodeCustomTheme(o: JSONObject): CustomThemeDefinition {
    val def = CustomThemeDefinition(id = "tmp", name = "tmp")
    return CustomThemeDefinition(
      id = o.optString("id").ifBlank { "theme_custom_${System.currentTimeMillis()}" },
      name = o.optString("name", "Custom Theme").ifBlank { "Custom Theme" },
      description = o.optString("description", "Custom user palette"),
      isDarkDefault = o.optBoolean("isDarkDefault", false),
      isOled = o.optBoolean("isOled", false),
      isFavourite = o.optBoolean("isFavourite", false),
      light = decodePalette(o.optJSONObject("light"), def.light),
      dark = decodePalette(o.optJSONObject("dark"), def.dark),
      createdAtMs = o.optLong("createdAtMs", System.currentTimeMillis()),
      updatedAtMs = o.optLong("updatedAtMs", System.currentTimeMillis()),
    )
  }

  private fun decodeTypography(o: JSONObject): TypographyConfig = TypographyConfig(
    globalFontId = o.optString("globalFontId", "plus_jakarta_sans").ifBlank { "plus_jakarta_sans" },
    headingFontId = o.optString("headingFontId", "plus_jakarta_sans").ifBlank { "plus_jakarta_sans" },
    bodyFontId = o.optString("bodyFontId", "dm_sans").ifBlank { "dm_sans" },
    numericalFontId = o.optString("numericalFontId", "jetbrains_mono").ifBlank { "jetbrains_mono" },
    monoFontId = o.optString("monoFontId", "jetbrains_mono").ifBlank { "jetbrains_mono" },
    dashboardFontId = optNonBlank(o, "dashboardFontId"),
    navFontId = optNonBlank(o, "navFontId"),
    toolFontId = optNonBlank(o, "toolFontId"),
    resultFontId = optNonBlank(o, "resultFontId"),
    fontScale = o.optDouble("fontScale", 1.0).toFloat().coerceIn(0.8f, 1.5f),
    weightStep = o.optInt("weightStep", 0).coerceIn(-1, 2),
    lineHeightScale = o.optDouble("lineHeightScale", 1.0).toFloat().coerceIn(0.85f, 1.5f),
    letterSpacingEm = o.optDouble("letterSpacingEm", 0.0).toFloat().coerceIn(-0.04f, 0.14f),
    tabularNumbers = o.optBoolean("tabularNumbers", true),
    numericalRightAlign = o.optBoolean("numericalRightAlign", true),
  )

  private fun decodeSavedTypography(o: JSONObject): SavedTypographyPreset = SavedTypographyPreset(
    id = o.optString("id").ifBlank { "typo_${System.currentTimeMillis()}" },
    name = o.optString("name", "Typography Preset"),
    description = o.optString("description", ""),
    config = decodeTypography(o.optJSONObject("config") ?: JSONObject()),
    createdAtMs = o.optLong("createdAtMs", System.currentTimeMillis()),
  )

  private fun decodeIconConfig(o: JSONObject): IconConfig {
    val map = mutableMapOf<String, String>()
    o.optJSONObject("customToolIcons")?.let { obj ->
      val keys = obj.keys()
      while (keys.hasNext()) {
        val k = keys.next()
        val v = obj.optString(k)
        if (v.isNotBlank()) map[k] = v
      }
    }
    return IconConfig(
      family = optEnum(o, "family", IconFamily.entries) ?: IconFamily.ROUNDED,
      iconSizeDp = o.optDouble("iconSizeDp", 22.0).toFloat().coerceIn(14f, 34f),
      containerSizeDp = o.optDouble("containerSizeDp", 42.0).toFloat().coerceIn(28f, 64f),
      colorMode = optEnum(o, "colorMode", IconColorMode.entries) ?: IconColorMode.PRIMARY,
      bgStyle = optEnum(o, "bgStyle", IconBgStyle.entries) ?: IconBgStyle.TINTED,
      alignment = optEnum(o, "alignment", ComponentAlignment.entries) ?: ComponentAlignment.CENTER,
      customToolIcons = map,
    )
  }

  private fun decodeSavedIcon(o: JSONObject): SavedIconPreset = SavedIconPreset(
    id = o.optString("id").ifBlank { "icon_${System.currentTimeMillis()}" },
    name = o.optString("name", "Icon Preset"),
    description = o.optString("description", ""),
    config = decodeIconConfig(o.optJSONObject("config") ?: JSONObject()),
    createdAtMs = o.optLong("createdAtMs", System.currentTimeMillis()),
  )

  private fun decodeNavigation(o: JSONObject): NavigationConfig {
    val defaults = NavigationConfig.defaultDestinations()
    val decodedDest = decodeList(o.optJSONArray("destinations")) { d ->
      val id = d.optString("id")
      val locked = id == "home" || id == "settings"
      NavDestinationConfig(
        id = id,
        label = d.optString("label", id).ifBlank { id },
        iconKey = d.optString("iconKey", "home"),
        visible = if (locked) true else d.optBoolean("visible", true),
        order = d.optInt("order", 0),
        lockedVisible = locked,
      )
    }.filter { it.id.isNotBlank() }

    val merged = if (decodedDest.isEmpty()) defaults else {
      val byId = decodedDest.associateBy { it.id }
      (decodedDest + defaults.filter { it.id !in byId }).sortedBy { it.order }
    }
    return NavigationConfig(
      presentation = optEnum(o, "presentation", NavPresentation.entries) ?: NavPresentation.ADAPTIVE,
      showLabels = o.optBoolean("showLabels", true),
      compactDensity = o.optBoolean("compactDensity", false),
      pillActiveIndicator = o.optBoolean("pillActiveIndicator", true),
      destinations = merged,
    )
  }

  private fun decodeLayoutDensity(o: JSONObject): LayoutDensityConfig = LayoutDensityConfig(
    globalDensity = optEnum(o, "globalDensity", DensityMode.entries) ?: DensityMode.COMFORTABLE,
    dashboardDensity = optEnum(o, "dashboardDensity", DensityMode.entries),
    toolsDensity = optEnum(o, "toolsDensity", DensityMode.entries),
    editorsDensity = optEnum(o, "editorsDensity", DensityMode.entries),
    settingsDensity = optEnum(o, "settingsDensity", DensityMode.entries),
    resultsDensity = optEnum(o, "resultsDensity", DensityMode.entries),
    cardPaddingDp = o.optDouble("cardPaddingDp", 16.0).toFloat().coerceIn(8f, 28f),
    screenMarginDp = o.optDouble("screenMarginDp", 16.0).toFloat().coerceIn(8f, 28f),
    sectionGapDp = o.optDouble("sectionGapDp", 14.0).toFloat().coerceIn(6f, 28f),
    gridSpacingDp = o.optDouble("gridSpacingDp", 12.0).toFloat().coerceIn(6f, 24f),
    cornerRadiusOverrideDp = if (o.has("cornerRadiusOverrideDp") && !o.isNull("cornerRadiusOverrideDp")) {
      o.optDouble("cornerRadiusOverrideDp", 16.0).toFloat().coerceIn(0f, 36f)
    } else null,
    elevationScale = o.optDouble("elevationScale", 1.0).toFloat().coerceIn(0f, 2f),
    componentScale = o.optDouble("componentScale", 1.0).toFloat().coerceIn(0.8f, 1.3f),
  )

  private fun decodeMotion(o: JSONObject): MotionCustomizationConfig = MotionCustomizationConfig(
    preset = optEnum(o, "preset", MotionPresetMode.entries) ?: MotionPresetMode.SMOOTH,
    intensity = AnimationIntensity.fromSerialized(o.optString("intensity")),
    screenTransitionsEnabled = o.optBoolean("screenTransitionsEnabled", true),
    cardEntranceEnabled = o.optBoolean("cardEntranceEnabled", true),
    buttonFeedbackEnabled = o.optBoolean("buttonFeedbackEnabled", true),
    pressAnimationsEnabled = o.optBoolean("pressAnimationsEnabled", true),
    loadingAnimationsEnabled = o.optBoolean("loadingAnimationsEnabled", true),
    numberAnimationsEnabled = o.optBoolean("numberAnimationsEnabled", true),
    ambientEffectsEnabled = o.optBoolean("ambientEffectsEnabled", true),
    hapticsEnabled = o.optBoolean("hapticsEnabled", true),
    hapticIntensity = optEnum(o, "hapticIntensity", HapticIntensity.entries) ?: HapticIntensity.MEDIUM,
    soundFeedbackEnabled = o.optBoolean("soundFeedbackEnabled", false),
    soundVolumePercent = o.optInt("soundVolumePercent", 40).coerceIn(0, 100),
    respectSystemReducedMotion = o.optBoolean("respectSystemReducedMotion", true),
  )

  private fun decodeDashboard(o: JSONObject): DashboardLayoutConfig {
    val defaultSecs = DashboardLayoutConfig.defaultSections()
    val decodedSecs = decodeList(o.optJSONArray("sections")) { s ->
      DashboardSectionConfig(
        sectionId = s.optString("sectionId"),
        visible = s.optBoolean("visible", true),
        order = s.optInt("order", 0),
        customTitle = optNonBlank(s, "customTitle"),
        collapsed = s.optBoolean("collapsed", false),
        size = optEnum(s, "size", ComponentSize.entries) ?: ComponentSize.MEDIUM,
        density = optEnum(s, "density", DensityMode.entries) ?: DensityMode.COMFORTABLE,
        layoutStyle = optEnum(s, "layoutStyle", DashboardSectionLayout.entries) ?: DashboardSectionLayout.HORIZONTAL_STRIP,
      )
    }.filter { it.sectionId.isNotBlank() }

    val mergedSecs = if (decodedSecs.isEmpty()) defaultSecs else {
      val existingIds = decodedSecs.map { it.sectionId }.toSet()
      (decodedSecs + defaultSecs.filter { it.sectionId !in existingIds }).sortedBy { it.order }
    }

    val cardSizes = mutableMapOf<String, ComponentSize>()
    o.optJSONObject("cardSizes")?.let { obj ->
      val keys = obj.keys()
      while (keys.hasNext()) {
        val k = keys.next()
        val v = obj.optString(k)
        ComponentSize.entries.firstOrNull { it.name == v }?.let { cardSizes[k] = it }
      }
    }

    val cols = decodeList(o.optJSONArray("collections")) { c ->
      ToolCollection(
        id = c.optString("id").ifBlank { "col_${System.currentTimeMillis()}" },
        name = c.optString("name", "Collection").ifBlank { "Collection" },
        iconKey = c.optString("iconKey", "folder"),
        toolIds = decodeStringList(c.optJSONArray("toolIds")),
        layoutStyle = optEnum(c, "layoutStyle", DashboardSectionLayout.entries) ?: DashboardSectionLayout.HORIZONTAL_STRIP,
        pinnedToDashboard = c.optBoolean("pinnedToDashboard", true),
        createdAtMs = c.optLong("createdAtMs", System.currentTimeMillis()),
      )
    }

    return DashboardLayoutConfig(
      layoutMode = optEnum(o, "layoutMode", DashboardLayoutMode.entries) ?: DashboardLayoutMode.ADAPTIVE_GRID,
      sections = mergedSecs,
      cardSizes = cardSizes,
      collections = if (o.has("collections")) cols else DashboardLayoutConfig.defaultCollections(),
    )
  }

  private fun decodeDashboardPreset(o: JSONObject): DashboardPreset = DashboardPreset(
    id = o.optString("id").ifBlank { "dash_${System.currentTimeMillis()}" },
    name = o.optString("name", "Dashboard Preset"),
    description = o.optString("description", ""),
    isBuiltIn = o.optBoolean("isBuiltIn", false),
    layout = decodeDashboard(o.optJSONObject("layout") ?: JSONObject()),
    hiddenToolIds = decodeStringList(o.optJSONArray("hiddenToolIds")).toSet(),
    hiddenCategoryIds = decodeStringList(o.optJSONArray("hiddenCategoryIds")).toSet(),
    createdAtMs = o.optLong("createdAtMs", System.currentTimeMillis()),
  )

  private fun decodeScreenLayout(screenId: String, o: JSONObject): ScreenLayoutConfig {
    val comps = mutableMapOf<String, ComponentOverride>()
    o.optJSONObject("components")?.let { obj ->
      val keys = obj.keys()
      while (keys.hasNext()) {
        val cid = keys.next()
        val co = obj.optJSONObject(cid) ?: continue
        val descriptor = ComponentRegistry.findComponent(screenId, cid)
        val rawVisible = co.optBoolean("visible", true)
        val safeVisible = if (descriptor != null && !descriptor.canHide) true else rawVisible
        comps[cid] = ComponentOverride(
          componentId = cid,
          visible = safeVisible,
          order = co.optInt("order", 0),
          size = optEnum(co, "size", ComponentSize.entries) ?: ComponentSize.MEDIUM,
          alignment = optEnum(co, "alignment", ComponentAlignment.entries) ?: ComponentAlignment.START,
          cornerRadiusDp = if (co.has("cornerRadiusDp") && !co.isNull("cornerRadiusDp")) {
            co.optDouble("cornerRadiusDp", 16.0).toFloat().coerceIn(0f, 36f)
          } else null,
          spacingScale = co.optDouble("spacingScale", 1.0).toFloat().coerceIn(0.75f, 1.4f),
          typographyScale = co.optDouble("typographyScale", 1.0).toFloat().coerceIn(0.8f, 1.4f),
          surfaceEmphasis = co.optBoolean("surfaceEmphasis", false),
        )
      }
    }
    return ScreenLayoutConfig(
      screenId = screenId,
      compactMode = o.optBoolean("compactMode", false),
      components = comps,
    )
  }

  private fun decodeToolPresets(o: JSONObject): ToolAppearancePresets {
    val calc = o.optJSONObject("calculator")?.let { c ->
      CalculatorLayoutPreset(
        keypadSize = optEnum(c, "keypadSize", ComponentSize.entries) ?: ComponentSize.MEDIUM,
        resultSize = optEnum(c, "resultSize", ComponentSize.entries) ?: ComponentSize.MEDIUM,
        showScientificByDefault = c.optBoolean("showScientificByDefault", false),
        emphasizeEqualsButton = c.optBoolean("emphasizeEqualsButton", true),
        showFullPrecisionRow = c.optBoolean("showFullPrecisionRow", true),
      )
    } ?: CalculatorLayoutPreset()

    val txt = o.optJSONObject("text")?.let { t ->
      TextToolLayoutPreset(
        editorFontScale = t.optDouble("editorFontScale", 1.0).toFloat().coerceIn(0.8f, 1.5f),
        lineSpacingMultiplier = t.optDouble("lineSpacingMultiplier", 1.15).toFloat().coerceIn(1.0f, 1.8f),
        compactToolbar = t.optBoolean("compactToolbar", false),
        showLiveCounters = t.optBoolean("showLiveCounters", true),
      )
    } ?: TextToolLayoutPreset()

    val img = o.optJSONObject("image")?.let { i ->
      ImageToolLayoutPreset(
        previewHeightFraction = i.optDouble("previewHeightFraction", 0.34).toFloat().coerceIn(0.2f, 0.55f),
        denseControls = i.optBoolean("denseControls", false),
        showMetadataBanner = i.optBoolean("showMetadataBanner", true),
      )
    } ?: ImageToolLayoutPreset()

    val col = o.optJSONObject("color")?.let { c ->
      ColorToolLayoutPreset(
        wheelSize = optEnum(c, "wheelSize", ComponentSize.entries) ?: ComponentSize.MEDIUM,
        showHexPanel = c.optBoolean("showHexPanel", true),
        gridSwatches = c.optBoolean("gridSwatches", false),
      )
    } ?: ColorToolLayoutPreset()

    val tmr = o.optJSONObject("timer")?.let { t ->
      TimerToolLayoutPreset(
        circularProgress = t.optBoolean("circularProgress", true),
        digitSize = optEnum(t, "digitSize", ComponentSize.entries) ?: ComponentSize.MEDIUM,
        inlineControls = t.optBoolean("inlineControls", true),
      )
    } ?: TimerToolLayoutPreset()

    return ToolAppearancePresets(calculator = calc, text = txt, image = img, color = col, timer = tmr)
  }

  private fun decodeAppearanceProfile(o: JSONObject): AppearanceProfilePreset = AppearanceProfilePreset(
    id = o.optString("id").ifBlank { "prof_${System.currentTimeMillis()}" },
    name = o.optString("name", "Appearance Profile"),
    description = o.optString("description", ""),
    styleId = o.optString("styleId", "material_you"),
    themeId = o.optString("themeId", "classic_light"),
    density = optEnum(o, "density", DensityMode.entries) ?: DensityMode.COMFORTABLE,
    fontId = o.optString("fontId", "plus_jakarta_sans"),
    iconFamily = optEnum(o, "iconFamily", IconFamily.entries) ?: IconFamily.ROUNDED,
    motionPreset = optEnum(o, "motionPreset", MotionPresetMode.entries) ?: MotionPresetMode.SMOOTH,
    createdAtMs = o.optLong("createdAtMs", System.currentTimeMillis()),
  )

  private fun decodeFontOption(o: JSONObject): FontFamilyOption = FontFamilyOption(
    id = o.optString("id").ifBlank { "font_${System.currentTimeMillis()}" },
    label = o.optString("label", "Custom Font"),
    category = o.optString("category", "Imported"),
    previewSample = o.optString("previewSample", "OmniKit 123.45 — abcXYZ"),
    isSystemFont = o.optBoolean("isSystemFont", false),
    isImported = o.optBoolean("isImported", true),
    filePath = optNonBlank(o, "filePath"),
  )

  private fun <T> decodeList(arr: JSONArray?, mapper: (JSONObject) -> T): List<T> {
    if (arr == null) return emptyList()
    val out = ArrayList<T>(arr.length())
    for (i in 0 until arr.length()) {
      arr.optJSONObject(i)?.let { out.add(mapper(it)) }
    }
    return out
  }

  private fun decodeStringList(arr: JSONArray?): List<String> {
    if (arr == null) return emptyList()
    val out = ArrayList<String>(arr.length())
    for (i in 0 until arr.length()) {
      val s = arr.optString(i)
      if (s.isNotBlank()) out.add(s)
    }
    return out
  }

  private fun optNonBlank(o: JSONObject, key: String): String? {
    if (!o.has(key) || o.isNull(key)) return null
    val v = o.optString(key)
    return v.takeIf { it.isNotBlank() }
  }

  private fun <E : Enum<E>> optEnum(o: JSONObject, key: String, values: List<E>): E? {
    val raw = optNonBlank(o, key) ?: return null
    return values.firstOrNull { it.name == raw }
  }
}
