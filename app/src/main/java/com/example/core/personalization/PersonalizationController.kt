package com.example.core.personalization

import android.content.Context
import android.net.Uri
import com.example.core.data.PreferencesRepository
import com.example.core.data.UserPrefsSnapshot
import com.example.core.design.AnimationIntensity
import com.example.core.design.AppearanceConfig
import com.example.core.design.ColorThemeRegistry
import com.example.core.design.isSystemAnimatorDisabled
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class PersonalizationHistorySnapshot(
  val appearance: AppearanceConfig,
  val state: PersonalizationState,
)

class PersonalizationController(
  private val appContext: Context,
  private val scope: CoroutineScope,
  private val prefsRepository: PreferencesRepository,
  private val repository: PersonalizationRepository,
  private val prefsFlow: StateFlow<UserPrefsSnapshot>,
) {
  val state: StateFlow<PersonalizationState> = repository.stateFlow
    .stateIn(scope, SharingStarted.Eagerly, PersonalizationState())

  private val _previewState = MutableStateFlow<PersonalizationState?>(null)
  val previewState: StateFlow<PersonalizationState?> = _previewState.asStateFlow()

  private val _previewAppearance = MutableStateFlow<AppearanceConfig?>(null)
  val previewAppearance: StateFlow<AppearanceConfig?> = _previewAppearance.asStateFlow()

  private val _canUndo = MutableStateFlow(false)
  val canUndo: StateFlow<Boolean> = _canUndo.asStateFlow()

  private val _canRedo = MutableStateFlow(false)
  val canRedo: StateFlow<Boolean> = _canRedo.asStateFlow()

  private val _statusMessage = MutableStateFlow<String?>(null)
  val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

  private val undoStack = ArrayDeque<PersonalizationHistorySnapshot>()
  private val redoStack = ArrayDeque<PersonalizationHistorySnapshot>()
  private val maxHistory = 30

  val resolved: StateFlow<ResolvedPersonalization> = combine(
    prefsFlow,
    state,
    _previewAppearance,
    _previewState,
  ) { prefsSnap, persistedState, prevApp, prevState ->
    val effApp = prevApp ?: prefsSnap.appearance
    val effState = prevState ?: persistedState
    PersonalizationResolver.resolve(
      globalAppearance = effApp,
      state = effState,
      systemAnimationsDisabled = isSystemAnimatorDisabled(appContext),
    )
  }.stateIn(
    scope,
    SharingStarted.Eagerly,
    PersonalizationResolver.resolve(AppearanceConfig(), PersonalizationState()),
  )

  fun clearMessage() {
    _statusMessage.value = null
  }

  fun postMessage(msg: String) {
    _statusMessage.value = msg
  }

  fun setLivePreview(state: PersonalizationState? = null, appearance: AppearanceConfig? = null) {
    _previewState.value = state
    _previewAppearance.value = appearance
  }

  fun clearLivePreview() {
    _previewState.value = null
    _previewAppearance.value = null
  }

  private fun pushUndoSnapshot() {
    undoStack.addLast(
      PersonalizationHistorySnapshot(
        appearance = prefsFlow.value.appearance,
        state = state.value,
      ),
    )
    while (undoStack.size > maxHistory) undoStack.removeFirst()
    redoStack.clear()
    _canUndo.value = undoStack.isNotEmpty()
    _canRedo.value = false
  }

  fun undo() {
    if (undoStack.isEmpty()) return
    val target = undoStack.removeLast()
    redoStack.addLast(PersonalizationHistorySnapshot(prefsFlow.value.appearance, state.value))
    _canUndo.value = undoStack.isNotEmpty()
    _canRedo.value = redoStack.isNotEmpty()
    scope.launch {
      prefsRepository.updateAppearance { target.appearance }
      repository.replaceState(target.state)
      _statusMessage.value = "Reverted last customization change"
    }
  }

  fun redo() {
    if (redoStack.isEmpty()) return
    val target = redoStack.removeLast()
    undoStack.addLast(PersonalizationHistorySnapshot(prefsFlow.value.appearance, state.value))
    _canUndo.value = undoStack.isNotEmpty()
    _canRedo.value = redoStack.isNotEmpty()
    scope.launch {
      prefsRepository.updateAppearance { target.appearance }
      repository.replaceState(target.state)
      _statusMessage.value = "Reapplied customization change"
    }
  }

  fun mutateState(recordUndo: Boolean = true, transform: (PersonalizationState) -> PersonalizationState) {
    if (recordUndo) pushUndoSnapshot()
    scope.launch {
      repository.updateState(transform)
    }
  }

  fun mutateAppearance(recordUndo: Boolean = true, transform: (AppearanceConfig) -> AppearanceConfig) {
    if (recordUndo) pushUndoSnapshot()
    scope.launch {
      val nextApp = transform(prefsFlow.value.appearance)
      prefsRepository.updateAppearance { nextApp }
      // Keep motion intensity in sync when triggered from legacy appearance chips
      if (nextApp.animationIntensity != prefsFlow.value.appearance.animationIntensity ||
        nextApp.hapticsEnabled != prefsFlow.value.appearance.hapticsEnabled ||
        nextApp.hapticIntensity != prefsFlow.value.appearance.hapticIntensity ||
        nextApp.soundFeedbackEnabled != prefsFlow.value.appearance.soundFeedbackEnabled ||
        nextApp.soundVolumePercent != prefsFlow.value.appearance.soundVolumePercent
      ) {
        repository.updateState { s ->
          val preset = when (nextApp.animationIntensity) {
            AnimationIntensity.FULL -> MotionPresetMode.EXPRESSIVE
            AnimationIntensity.BALANCED -> MotionPresetMode.SMOOTH
            AnimationIntensity.REDUCED -> MotionPresetMode.SUBTLE
            AnimationIntensity.MINIMAL -> MotionPresetMode.MINIMAL
          }
          s.copy(
            motion = MotionCustomizationConfig.fromPreset(preset).copy(
              hapticsEnabled = nextApp.hapticsEnabled,
              hapticIntensity = nextApp.hapticIntensity,
              soundFeedbackEnabled = nextApp.soundFeedbackEnabled,
              soundVolumePercent = nextApp.soundVolumePercent,
              respectSystemReducedMotion = s.motion.respectSystemReducedMotion,
            ),
          )
        }
      }
    }
  }

  // ---- Workspaces ----
  fun switchWorkspace(workspaceId: String) {
    val exists = state.value.workspaces.any { it.id == workspaceId }
    if (!exists) return
    mutateState { s ->
      val recent = (listOf(workspaceId) + s.recentWorkspaceIds.filterNot { it == workspaceId }).take(6)
      s.copy(activeWorkspaceId = workspaceId, recentWorkspaceIds = recent)
    }
  }

  fun saveWorkspace(ws: WorkspaceConfig) {
    mutateState { s ->
      val existing = s.workspaces.indexOfFirst { it.id == ws.id }
      val updated = if (existing >= 0) {
        s.workspaces.toMutableList().apply { set(existing, ws.copy(updatedAtMs = System.currentTimeMillis())) }
      } else {
        s.workspaces + ws.copy(createdAtMs = System.currentTimeMillis(), updatedAtMs = System.currentTimeMillis())
      }
      s.copy(workspaces = updated)
    }
  }

  fun duplicateWorkspace(sourceId: String, newName: String) {
    val src = state.value.workspaces.firstOrNull { it.id == sourceId } ?: return
    val id = "ws_custom_${System.currentTimeMillis()}"
    saveWorkspace(
      src.copy(
        id = id,
        name = newName.ifBlank { "${src.name} Copy" },
        isBuiltIn = false,
      ),
    )
    switchWorkspace(id)
  }

  fun deleteWorkspace(workspaceId: String) {
    val target = state.value.workspaces.firstOrNull { it.id == workspaceId } ?: return
    if (target.isBuiltIn) return
    mutateState { s ->
      val remaining = s.workspaces.filterNot { it.id == workspaceId }
      val nextActive = if (s.activeWorkspaceId == workspaceId) "ws_default" else s.activeWorkspaceId
      s.copy(
        workspaces = remaining,
        activeWorkspaceId = nextActive,
        recentWorkspaceIds = s.recentWorkspaceIds.filterNot { it == workspaceId },
      )
    }
  }

  fun clearWorkspaceOverrides(workspaceId: String) {
    val src = state.value.workspaces.firstOrNull { it.id == workspaceId } ?: return
    saveWorkspace(
      src.copy(
        overrideStyleId = null,
        overrideThemeId = null,
        overrideThemeMode = null,
        overrideDensity = null,
        overrideFontId = null,
        overrideMotionPreset = null,
        overrideDashboardLayout = null,
        overrideNavPresentation = null,
      ),
    )
  }

  // ---- Custom Themes ----
  fun saveCustomTheme(theme: CustomThemeDefinition, applyImmediately: Boolean = false) {
    val now = System.currentTimeMillis()
    val cleaned = theme.copy(updatedAtMs = now)
    mutateState { s ->
      val idx = s.customThemes.indexOfFirst { it.id == cleaned.id }
      val nextThemes = if (idx >= 0) {
        s.customThemes.toMutableList().apply { set(idx, cleaned) }
      } else {
        listOf(cleaned) + s.customThemes
      }
      val recents = (listOf(cleaned.light.primaryHex) + s.recentColorHexes.filterNot { it == cleaned.light.primaryHex }).take(14)
      s.copy(customThemes = nextThemes, recentColorHexes = recents)
    }
    if (applyImmediately) {
      applyThemeId(cleaned.id)
    }
  }

  fun applyThemeId(themeId: String) {
    val ws = state.value.activeWorkspace
    if (ws != null && ws.id != "ws_default" && ws.overrideThemeId != null) {
      saveWorkspace(ws.copy(overrideThemeId = themeId))
    } else {
      mutateAppearance { it.copy(themeId = themeId, useDynamicColor = false) }
    }
  }

  fun duplicateBuiltInOrCustomTheme(themeId: String, newName: String): CustomThemeDefinition {
    val existingCustom = state.value.customThemes.firstOrNull { it.id == themeId }
    val newId = "theme_custom_${System.currentTimeMillis()}"
    val copy = if (existingCustom != null) {
      existingCustom.copy(
        id = newId,
        name = newName.ifBlank { "${existingCustom.name} Copy" },
        createdAtMs = System.currentTimeMillis(),
        updatedAtMs = System.currentTimeMillis(),
      )
    } else {
      val builtIn = ColorThemeRegistry.findById(themeId)
      ThemeEngine.fromAppColorTheme(builtIn, newId, newName.ifBlank { "${builtIn.name} Remix" })
    }
    saveCustomTheme(copy, applyImmediately = true)
    return copy
  }

  fun deleteCustomTheme(themeId: String) {
    mutateState { s ->
      s.copy(
        customThemes = s.customThemes.filterNot { it.id == themeId },
        workspaces = s.workspaces.map { ws ->
          if (ws.overrideThemeId == themeId) ws.copy(overrideThemeId = null) else ws
        },
      )
    }
    if (prefsFlow.value.appearance.themeId == themeId) {
      mutateAppearance(recordUndo = false) { it.copy(themeId = "classic_light") }
    }
  }

  fun recordRecentColor(hex: String) {
    val clean = PersonalizationJsonCodec.sanitizeHex(hex, "")
    if (clean.isEmpty()) return
    mutateState(recordUndo = false) { s ->
      s.copy(recentColorHexes = (listOf(clean) + s.recentColorHexes.filterNot { it == clean }).take(16))
    }
  }

  // ---- Dashboard Builder & Collections ----
  fun setDashboardLayoutMode(mode: DashboardLayoutMode) {
    mutateState { s -> s.copy(dashboard = s.dashboard.copy(layoutMode = mode)) }
  }

  fun updateDashboardSections(sections: List<DashboardSectionConfig>) {
    val reindexed = sections.mapIndexed { i, sec -> sec.copy(order = i) }
    mutateState { s -> s.copy(dashboard = s.dashboard.copy(sections = reindexed)) }
  }

  fun moveDashboardSection(sectionId: String, up: Boolean) {
    val current = state.value.dashboard.sections.sortedBy { it.order }.toMutableList()
    val idx = current.indexOfFirst { it.sectionId == sectionId }
    if (idx < 0) return
    val target = if (up) idx - 1 else idx + 1
    if (target in current.indices) {
      val item = current.removeAt(idx)
      current.add(target, item)
      updateDashboardSections(current)
      scope.launch {
        prefsRepository.saveDashboardOrder(current.map { it.sectionId })
      }
    }
  }

  fun moveCategoryOrder(catId: String, up: Boolean) {
    val list = prefsFlow.value.categoryOrder.toMutableList()
    val idx = list.indexOf(catId)
    if (idx < 0) return
    val target = if (up) idx - 1 else idx + 1
    if (target in list.indices) {
      val item = list.removeAt(idx)
      list.add(target, item)
      scope.launch { prefsRepository.saveCategoryOrder(list) }
    }
  }

  fun updateDashboardSectionConfig(sectionId: String, transform: (DashboardSectionConfig) -> DashboardSectionConfig) {
    mutateState { s ->
      val updated = s.dashboard.sections.map { sec ->
        if (sec.sectionId == sectionId) transform(sec) else sec
      }
      s.copy(dashboard = s.dashboard.copy(sections = updated))
    }
  }

  fun toggleSectionCollapsed(sectionId: String) {
    updateDashboardSectionConfig(sectionId) { it.copy(collapsed = !it.collapsed) }
  }

  fun saveCollection(col: ToolCollection) {
    mutateState { s ->
      val idx = s.dashboard.collections.indexOfFirst { it.id == col.id }
      val next = if (idx >= 0) {
        s.dashboard.collections.toMutableList().apply { set(idx, col) }
      } else {
        s.dashboard.collections + col
      }
      s.copy(dashboard = s.dashboard.copy(collections = next))
    }
  }

  fun deleteCollection(collectionId: String) {
    mutateState { s ->
      s.copy(dashboard = s.dashboard.copy(collections = s.dashboard.collections.filterNot { it.id == collectionId }))
    }
  }

  fun saveDashboardPreset(name: String, description: String) {
    val preset = DashboardPreset(
      id = "dash_custom_${System.currentTimeMillis()}",
      name = name.ifBlank { "Custom Dashboard" },
      description = description.ifBlank { "Saved user dashboard configuration" },
      isBuiltIn = false,
      layout = state.value.dashboard,
      hiddenToolIds = prefsFlow.value.hiddenToolIds,
      hiddenCategoryIds = prefsFlow.value.hiddenCategoryIds,
    )
    mutateState { s -> s.copy(customDashboardPresets = listOf(preset) + s.customDashboardPresets) }
    _statusMessage.value = "Saved dashboard preset '${preset.name}'"
  }

  fun applyDashboardPreset(preset: DashboardPreset) {
    mutateState { s ->
      s.copy(dashboard = preset.layout.copy(collections = s.dashboard.collections.ifEmpty { preset.layout.collections }))
    }
    _statusMessage.value = "Applied '${preset.name}' dashboard layout"
  }

  fun deleteDashboardPreset(presetId: String) {
    mutateState { s -> s.copy(customDashboardPresets = s.customDashboardPresets.filterNot { it.id == presetId }) }
  }

  // ---- Screen & Component Inspector ----
  fun updateComponentOverride(screenId: String, override: ComponentOverride) {
    val descriptor = ComponentRegistry.findComponent(screenId, override.componentId)
    val safeOverride = if (descriptor != null && !descriptor.canHide) override.copy(visible = true) else override
    mutateState { s ->
      val existingScreen = s.screenOverrides[screenId] ?: ScreenLayoutConfig(screenId = screenId)
      val nextComponents = existingScreen.components.toMutableMap().apply {
        put(safeOverride.componentId, safeOverride)
      }
      val nextMap = s.screenOverrides.toMutableMap().apply {
        put(screenId, existingScreen.copy(components = nextComponents))
      }
      s.copy(screenOverrides = nextMap)
    }
  }

  fun setScreenCompactMode(screenId: String, compact: Boolean) {
    mutateState { s ->
      val existingScreen = s.screenOverrides[screenId] ?: ScreenLayoutConfig(screenId = screenId)
      val nextMap = s.screenOverrides.toMutableMap().apply {
        put(screenId, existingScreen.copy(compactMode = compact))
      }
      s.copy(screenOverrides = nextMap)
    }
  }

  fun resetScreenLayout(screenId: String) {
    mutateState { s ->
      val nextMap = s.screenOverrides.toMutableMap().apply { remove(screenId) }
      s.copy(screenOverrides = nextMap)
    }
    _statusMessage.value = "Restored default layout for screen"
  }

  // ---- Tool Presets ----
  fun updateToolPresets(transform: (ToolAppearancePresets) -> ToolAppearancePresets) {
    mutateState { s -> s.copy(toolPresets = transform(s.toolPresets)) }
  }

  // ---- Typography, Icons, Nav, Density, Motion ----
  fun updateTypography(transform: (TypographyConfig) -> TypographyConfig) {
    mutateState { s ->
      val nextTypo = transform(s.typography)
      s.copy(typography = nextTypo)
    }
    scope.launch {
      val t = transform(state.value.typography)
      prefsRepository.updateAppearance {
        it.copy(
          fontScale = t.fontScale,
          fontOverride = t.legacyFontChoiceOrNull(),
        )
      }
    }
  }

  fun saveTypographyPreset(name: String, description: String) {
    val p = SavedTypographyPreset(
      id = "typo_${System.currentTimeMillis()}",
      name = name.ifBlank { "Custom Typography" },
      description = description.ifBlank { "Saved typography configuration" },
      config = state.value.typography,
    )
    mutateState { s -> s.copy(savedTypographyPresets = listOf(p) + s.savedTypographyPresets) }
    _statusMessage.value = "Saved typography preset '${p.name}'"
  }

  fun deleteTypographyPreset(id: String) {
    mutateState { s -> s.copy(savedTypographyPresets = s.savedTypographyPresets.filterNot { it.id == id }) }
  }

  fun importFontFromUri(uri: Uri) {
    scope.launch {
      repository.importFontFromUri(uri).onSuccess { font ->
        mutateState { s ->
          s.copy(
            importedFonts = listOf(font) + s.importedFonts,
            typography = s.typography.copy(globalFontId = font.id, headingFontId = font.id, bodyFontId = font.id),
          )
        }
        _statusMessage.value = "Imported font '${font.label}'"
      }.onFailure { err ->
        _statusMessage.value = "Font import rejected: ${err.message}"
      }
    }
  }

  fun updateIcons(transform: (IconConfig) -> IconConfig) {
    mutateState { s -> s.copy(icons = transform(s.icons)) }
  }

  fun saveIconPreset(name: String, description: String) {
    val p = SavedIconPreset(
      id = "icon_${System.currentTimeMillis()}",
      name = name.ifBlank { "Custom Icon Style" },
      description = description.ifBlank { "Saved icon configuration" },
      config = state.value.icons,
    )
    mutateState { s -> s.copy(savedIconPresets = listOf(p) + s.savedIconPresets) }
    _statusMessage.value = "Saved icon preset '${p.name}'"
  }

  fun deleteIconPreset(id: String) {
    mutateState { s -> s.copy(savedIconPresets = s.savedIconPresets.filterNot { it.id == id }) }
  }

  fun importCustomIcon(uri: Uri, targetId: String) {
    scope.launch {
      IconResolver.importCustomIconFromUri(appContext, uri, targetId).onSuccess { fileRef ->
        updateIcons { cfg ->
          cfg.copy(customToolIcons = cfg.customToolIcons.toMutableMap().apply { put(targetId, fileRef) })
        }
        _statusMessage.value = "Imported custom icon image"
      }.onFailure { err ->
        _statusMessage.value = "Icon import failed: ${err.message}"
      }
    }
  }

  fun updateNavigation(transform: (NavigationConfig) -> NavigationConfig) {
    mutateState { s ->
      val next = transform(s.navigation)
      val safeDestinations = next.destinations.mapIndexed { idx, d ->
        val locked = d.id == "home" || d.id == "settings"
        d.copy(
          visible = if (locked) true else d.visible,
          lockedVisible = locked,
          order = idx,
        )
      }
      s.copy(navigation = next.copy(destinations = safeDestinations))
    }
  }

  fun updateLayoutDensity(transform: (LayoutDensityConfig) -> LayoutDensityConfig) {
    val next = transform(state.value.layoutDensity)
    mutateState { s -> s.copy(layoutDensity = next) }
    scope.launch {
      prefsRepository.updateAppearance {
        it.copy(
          densityMode = next.globalDensity,
          cornerOverrideDp = next.cornerRadiusOverrideDp,
        )
      }
    }
  }

  fun updateMotion(transform: (MotionCustomizationConfig) -> MotionCustomizationConfig) {
    val next = transform(state.value.motion)
    mutateState { s -> s.copy(motion = next) }
    scope.launch {
      prefsRepository.updateAppearance {
        it.copy(
          animationIntensity = next.intensity,
          hapticsEnabled = next.hapticsEnabled,
          hapticIntensity = next.hapticIntensity,
          soundFeedbackEnabled = next.soundFeedbackEnabled,
          soundVolumePercent = next.soundVolumePercent,
        )
      }
    }
  }

  // ---- Appearance Profile Presets ----
  fun saveCurrentAppearanceProfile(name: String, description: String) {
    val res = resolved.value
    val prof = AppearanceProfilePreset(
      id = "prof_${System.currentTimeMillis()}",
      name = name.ifBlank { "My Look" },
      description = description.ifBlank { "${res.effectiveAppearance.styleId} × ${res.effectiveAppearance.themeId}" },
      styleId = res.effectiveAppearance.styleId,
      themeId = res.effectiveAppearance.themeId,
      density = res.effectiveDensity.globalDensity,
      fontId = res.effectiveTypography.globalFontId,
      iconFamily = res.effectiveIcons.family,
      motionPreset = res.effectiveMotion.preset,
    )
    mutateState { s -> s.copy(appearanceProfiles = listOf(prof) + s.appearanceProfiles) }
    _statusMessage.value = "Saved appearance profile '${prof.name}'"
  }

  fun applyAppearanceProfile(profile: AppearanceProfilePreset) {
    pushUndoSnapshot()
    scope.launch {
      prefsRepository.updateAppearance {
        it.copy(
          styleId = profile.styleId,
          themeId = profile.themeId,
          useDynamicColor = false,
          densityMode = profile.density,
        )
      }
      repository.updateState { s ->
        s.copy(
          typography = s.typography.copy(
            globalFontId = profile.fontId,
            headingFontId = profile.fontId,
            bodyFontId = profile.fontId,
          ),
          icons = s.icons.copy(family = profile.iconFamily),
          layoutDensity = s.layoutDensity.copy(globalDensity = profile.density),
          motion = MotionCustomizationConfig.fromPreset(profile.motionPreset).copy(
            hapticsEnabled = s.motion.hapticsEnabled,
            hapticIntensity = s.motion.hapticIntensity,
            soundFeedbackEnabled = s.motion.soundFeedbackEnabled,
            soundVolumePercent = s.motion.soundVolumePercent,
          ),
        )
      }
      _statusMessage.value = "Applied profile '${profile.name}'"
    }
  }

  fun deleteAppearanceProfile(id: String) {
    mutateState { s -> s.copy(appearanceProfiles = s.appearanceProfiles.filterNot { it.id == id }) }
  }

  // ---- Import / Export ----
  fun buildExportJson(scope: ExportScope, targetId: String? = null): String = when (scope) {
    ExportScope.FULL -> PersonalizationJsonCodec.encodeState(state.value)
    ExportScope.THEME_ONLY -> {
      val theme = state.value.customThemes.firstOrNull { it.id == targetId }
        ?: ThemeEngine.fromAppColorTheme(ColorThemeRegistry.findById(prefsFlow.value.appearance.themeId), "export_theme", "Exported Theme")
      PersonalizationJsonCodec.encodeSingleTheme(theme)
    }
    ExportScope.WORKSPACE_ONLY -> {
      val ws = state.value.workspaces.firstOrNull { it.id == targetId }
        ?: state.value.activeWorkspace
        ?: PersonalizationState.defaultWorkspaces().first()
      PersonalizationJsonCodec.encodeSingleWorkspace(ws)
    }
    ExportScope.DASHBOARD_ONLY -> PersonalizationJsonCodec.encodeDashboardOnly(state.value.dashboard)
    ExportScope.TYPOGRAPHY_ONLY -> PersonalizationJsonCodec.encodeTypographyOnly(state.value.typography)
    ExportScope.ICON_ONLY -> PersonalizationJsonCodec.encodeIconsOnly(state.value.icons)
  }

  fun importFromJson(rawJson: String): Result<String> {
    val parsed = PersonalizationJsonCodec.decodeScopedImport(rawJson)
    parsed.onSuccess { payload ->
      pushUndoSnapshot()
      when (payload.scope) {
        ExportScope.FULL -> payload.state?.let { imported ->
          scope.launch {
            repository.replaceState(imported)
            _statusMessage.value = "Restored full personalization backup"
          }
        }
        ExportScope.THEME_ONLY -> payload.theme?.let { t ->
          val newTheme = t.copy(id = "theme_imp_${System.currentTimeMillis()}")
          saveCustomTheme(newTheme, applyImmediately = true)
          _statusMessage.value = "Imported theme '${newTheme.name}'"
        }
        ExportScope.WORKSPACE_ONLY -> payload.workspace?.let { w ->
          val newWs = w.copy(id = "ws_imp_${System.currentTimeMillis()}", isBuiltIn = false)
          saveWorkspace(newWs)
          switchWorkspace(newWs.id)
          _statusMessage.value = "Imported workspace '${newWs.name}'"
        }
        ExportScope.DASHBOARD_ONLY -> payload.dashboard?.let { d ->
          mutateState { it.copy(dashboard = d) }
          _statusMessage.value = "Imported dashboard layout"
        }
        ExportScope.TYPOGRAPHY_ONLY -> payload.typography?.let { t ->
          mutateState { it.copy(typography = t) }
          _statusMessage.value = "Imported typography configuration"
        }
        ExportScope.ICON_ONLY -> payload.icons?.let { i ->
          mutateState { it.copy(icons = i) }
          _statusMessage.value = "Imported icon preset"
        }
      }
    }.onFailure { err ->
      _statusMessage.value = "Import rejected: ${err.message}"
    }
    return parsed.map { "Imported ${it.scope.label}" }
  }

  // ---- Scoped Resets ----
  fun performScopedReset(type: ScopedResetType, screenId: String? = null) {
    pushUndoSnapshot()
    scope.launch {
      when (type) {
        ScopedResetType.CURRENT_SCREEN -> if (!screenId.isNullOrBlank()) resetScreenLayout(screenId)
        ScopedResetType.DASHBOARD -> {
          repository.updateState { it.copy(dashboard = DashboardLayoutConfig()) }
          prefsRepository.restoreDefaultLayout()
          _statusMessage.value = "Dashboard layout restored"
        }
        ScopedResetType.THEME -> {
          prefsRepository.updateAppearance { it.copy(themeId = "classic_light", useDynamicColor = false) }
          _statusMessage.value = "Colour theme reset to Classic Light"
        }
        ScopedResetType.TYPOGRAPHY -> {
          repository.updateState { it.copy(typography = TypographyConfig()) }
          prefsRepository.updateAppearance { it.copy(fontOverride = null, fontScale = 1.0f) }
          _statusMessage.value = "Typography restored to defaults"
        }
        ScopedResetType.ICONS -> {
          repository.updateState { it.copy(icons = IconConfig()) }
          _statusMessage.value = "Icon settings restored"
        }
        ScopedResetType.NAVIGATION_LAYOUT -> {
          repository.updateState { it.copy(navigation = NavigationConfig(), layoutDensity = LayoutDensityConfig()) }
          prefsRepository.updateAppearance { it.copy(cornerOverrideDp = null) }
          _statusMessage.value = "Navigation & spacing restored"
        }
        ScopedResetType.WORKSPACE -> {
          clearWorkspaceOverrides(state.value.activeWorkspaceId)
          _statusMessage.value = "Workspace overrides cleared"
        }
        ScopedResetType.MOTION -> {
          repository.updateState { it.copy(motion = MotionCustomizationConfig()) }
          prefsRepository.updateAppearance {
            it.copy(
              animationIntensity = AnimationIntensity.BALANCED,
              hapticsEnabled = true,
              soundFeedbackEnabled = false,
            )
          }
          _statusMessage.value = "Motion settings restored"
        }
        ScopedResetType.ALL_CUSTOMIZATION -> {
          prefsRepository.resetAppearanceDefaults()
          prefsRepository.restoreDefaultLayout()
          repository.replaceState(PersonalizationState())
          _statusMessage.value = "All personalization settings restored to defaults"
        }
      }
    }
  }
}
