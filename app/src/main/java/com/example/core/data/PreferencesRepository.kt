package com.example.core.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.core.catalog.ToolCategory
import com.example.core.design.AnimationIntensity
import com.example.core.design.AppearanceConfig
import com.example.core.design.DensityMode
import com.example.core.design.HapticIntensity
import com.example.core.design.StyleFontChoice
import com.example.core.design.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

internal val Context.omniDataStore: DataStore<Preferences> by preferencesDataStore(name = "omnikit_prefs")

enum class DashboardSection(val id: String, val label: String) {
  QUICK_SHORTCUTS("quick_shortcuts", "Quick Shortcuts"),
  FAVOURITES("favourites", "Favourite Tools"),
  RECENT("recent", "Recently Used"),
  FREQUENT("frequent", "Frequently Used"),
  SUGGESTED("suggested", "Suggested Tools"),
  CATEGORIES("categories", "Tool Categories"),
}

data class UserPrefsSnapshot(
  val appearance: AppearanceConfig = AppearanceConfig(),
  val favouriteIds: List<String> = listOf("standard_calculator", "unit_converter", "password_generator", "qr_generator"),
  val quickShortcutIds: List<String> = listOf("standard_calculator", "currency_converter", "word_counter", "countdown_timer"),
  val recentIds: List<String> = emptyList(),
  val usageCounts: Map<String, Int> = emptyMap(),
  val hiddenToolIds: Set<String> = emptySet(),
  val hiddenCategoryIds: Set<String> = emptySet(),
  val searchHistory: List<String> = emptyList(),
  val dashboardSectionOrder: List<String> = DashboardSection.entries.map { it.id },
  val categoryOrder: List<String> = ToolCategory.entries.map { it.id },
  val dashboardGridCompact: Boolean = false,
  val defaultUse24HourClock: Boolean = false,
  val defaultDecimalPlaces: Int = 4,
  val defaultUnitMetric: Boolean = true,
  val defaultCurrencyCode: String = "USD",
  val dismissedHintToolIds: Set<String> = emptySet(),
  val rulerCalibratedPpi: Float = 0f,
  val currencyCacheJson: String = "",
  val currencyLastUpdatedMs: Long = 0L,
  val currencyManualRatesJson: String = "",
  val pomodoroCompletedToday: Int = 0,
  val worldClockZones: List<String> = listOf("UTC", "America/New_York", "Europe/London", "Asia/Kolkata", "Asia/Tokyo"),
  val onboardingDismissed: Boolean = false,
  val favouriteUnitPairs: List<String> = emptyList(),
  val favouriteCurrencies: List<String> = listOf("USD", "EUR", "INR", "GBP"),
  val recentCurrencies: List<String> = emptyList(),
)

class PreferencesRepository(private val context: Context) {
  private object Keys {
    val STYLE_ID = stringPreferencesKey("style_id")
    val THEME_ID = stringPreferencesKey("theme_id")
    val THEME_MODE = stringPreferencesKey("theme_mode")
    val DYNAMIC_COLOR = booleanPreferencesKey("dynamic_color")
    val FONT_OVERRIDE = stringPreferencesKey("font_override")
    val FONT_SCALE = floatPreferencesKey("font_scale")
    val DENSITY_MODE = stringPreferencesKey("density_mode")
    val CORNER_OVERRIDE = floatPreferencesKey("corner_override")
    val ANIMATION_INTENSITY = stringPreferencesKey("animation_intensity")
    val HAPTICS = booleanPreferencesKey("haptics")
    val HAPTIC_INTENSITY = stringPreferencesKey("haptic_intensity")
    val SOUND_FEEDBACK = booleanPreferencesKey("sound_feedback")
    val SOUND_VOLUME_PERCENT = intPreferencesKey("sound_volume_percent")

    val FAVOURITES = stringPreferencesKey("favourites")
    val QUICK_SHORTCUTS = stringPreferencesKey("quick_shortcuts")
    val RECENTS = stringPreferencesKey("recents")
    val USAGE_COUNTS = stringPreferencesKey("usage_counts")
    val HIDDEN_TOOLS = stringPreferencesKey("hidden_tools")
    val HIDDEN_CATEGORIES = stringPreferencesKey("hidden_categories")
    val SEARCH_HISTORY = stringPreferencesKey("search_history")
    val DASHBOARD_ORDER = stringPreferencesKey("dashboard_order")
    val CATEGORY_ORDER = stringPreferencesKey("category_order")
    val DASHBOARD_GRID_COMPACT = booleanPreferencesKey("dashboard_grid_compact")
    val DEFAULT_24H_CLOCK = booleanPreferencesKey("default_24h_clock")
    val DEFAULT_DECIMAL_PLACES = intPreferencesKey("default_decimal_places")
    val DEFAULT_UNIT_METRIC = booleanPreferencesKey("default_unit_metric")
    val DEFAULT_CURRENCY_CODE = stringPreferencesKey("default_currency_code")
    val DISMISSED_HINTS = stringPreferencesKey("dismissed_hints")
    val RULER_PPI = floatPreferencesKey("ruler_ppi")
    val CURRENCY_CACHE = stringPreferencesKey("currency_cache")
    val CURRENCY_UPDATED = longPreferencesKey("currency_updated")
    val CURRENCY_MANUAL = stringPreferencesKey("currency_manual")
    val POMODORO_TODAY = stringPreferencesKey("pomodoro_today")
    val WORLD_CLOCKS = stringPreferencesKey("world_clocks")
    val ONBOARDING_DISMISSED = booleanPreferencesKey("onboarding_dismissed")
    val FAV_UNIT_PAIRS = stringPreferencesKey("fav_unit_pairs")
    val FAV_CURRENCIES = stringPreferencesKey("fav_currencies")
    val RECENT_CURRENCIES = stringPreferencesKey("recent_currencies")
  }

  private fun parseAppearance(p: Preferences): AppearanceConfig {
    val cornerRaw = p[Keys.CORNER_OVERRIDE] ?: -1f
    val fontRaw = p[Keys.FONT_OVERRIDE] ?: ""
    return AppearanceConfig(
      styleId = p[Keys.STYLE_ID] ?: "material_you",
      themeId = p[Keys.THEME_ID] ?: "classic_light",
      themeMode = p[Keys.THEME_MODE]?.let { runCatching { ThemeMode.valueOf(it) }.getOrNull() } ?: ThemeMode.SYSTEM,
      useDynamicColor = p[Keys.DYNAMIC_COLOR] ?: false,
      fontOverride = fontRaw.takeIf { it.isNotEmpty() }?.let { runCatching { StyleFontChoice.valueOf(it) }.getOrNull() },
      fontScale = p[Keys.FONT_SCALE] ?: 1.0f,
      densityMode = p[Keys.DENSITY_MODE]?.let { runCatching { DensityMode.valueOf(it) }.getOrNull() } ?: DensityMode.COMFORTABLE,
      cornerOverrideDp = cornerRaw.takeIf { it >= 0f },
      animationIntensity = AnimationIntensity.fromSerialized(p[Keys.ANIMATION_INTENSITY]),
      hapticsEnabled = p[Keys.HAPTICS] ?: true,
      hapticIntensity = p[Keys.HAPTIC_INTENSITY]?.let { runCatching { HapticIntensity.valueOf(it) }.getOrNull() } ?: HapticIntensity.MEDIUM,
      soundFeedbackEnabled = p[Keys.SOUND_FEEDBACK] ?: false,
      soundVolumePercent = (p[Keys.SOUND_VOLUME_PERCENT] ?: 40).coerceIn(0, 100),
    )
  }

  val prefsFlow: Flow<UserPrefsSnapshot> = context.omniDataStore.data.map { p ->
    val defaultFavs = listOf("standard_calculator", "unit_converter", "password_generator", "qr_generator")
    val defaultShortcuts = listOf("standard_calculator", "currency_converter", "word_counter", "countdown_timer")

    UserPrefsSnapshot(
      appearance = parseAppearance(p),
      favouriteIds = p[Keys.FAVOURITES]?.split("|")?.filter { it.isNotEmpty() } ?: defaultFavs,
      quickShortcutIds = p[Keys.QUICK_SHORTCUTS]?.split("|")?.filter { it.isNotEmpty() } ?: defaultShortcuts,
      recentIds = p[Keys.RECENTS]?.split("|")?.filter { it.isNotEmpty() } ?: emptyList(),
      usageCounts = parseCountMap(p[Keys.USAGE_COUNTS] ?: ""),
      hiddenToolIds = p[Keys.HIDDEN_TOOLS]?.split("|")?.filter { it.isNotEmpty() }?.toSet() ?: emptySet(),
      hiddenCategoryIds = p[Keys.HIDDEN_CATEGORIES]?.split("|")?.filter { it.isNotEmpty() }?.toSet() ?: emptySet(),
      searchHistory = p[Keys.SEARCH_HISTORY]?.split("|")?.filter { it.isNotEmpty() } ?: emptyList(),
      dashboardSectionOrder = p[Keys.DASHBOARD_ORDER]?.split("|")?.filter { it.isNotEmpty() }
        ?: DashboardSection.entries.map { it.id },
      categoryOrder = p[Keys.CATEGORY_ORDER]?.split("|")?.filter { it.isNotEmpty() }
        ?: ToolCategory.entries.map { it.id },
      dashboardGridCompact = p[Keys.DASHBOARD_GRID_COMPACT] ?: false,
      defaultUse24HourClock = p[Keys.DEFAULT_24H_CLOCK] ?: false,
      defaultDecimalPlaces = (p[Keys.DEFAULT_DECIMAL_PLACES] ?: 4).coerceIn(2, 6),
      defaultUnitMetric = p[Keys.DEFAULT_UNIT_METRIC] ?: true,
      defaultCurrencyCode = p[Keys.DEFAULT_CURRENCY_CODE] ?: "USD",
      dismissedHintToolIds = p[Keys.DISMISSED_HINTS]?.split("|")?.filter { it.isNotEmpty() }?.toSet() ?: emptySet(),
      rulerCalibratedPpi = p[Keys.RULER_PPI] ?: 0f,
      currencyCacheJson = p[Keys.CURRENCY_CACHE] ?: "",
      currencyLastUpdatedMs = p[Keys.CURRENCY_UPDATED] ?: 0L,
      currencyManualRatesJson = p[Keys.CURRENCY_MANUAL] ?: "",
      pomodoroCompletedToday = p[Keys.POMODORO_TODAY]?.toIntOrNull() ?: 0,
      worldClockZones = p[Keys.WORLD_CLOCKS]?.split("|")?.filter { it.isNotEmpty() }
        ?: listOf("UTC", "America/New_York", "Europe/London", "Asia/Kolkata", "Asia/Tokyo"),
      onboardingDismissed = p[Keys.ONBOARDING_DISMISSED] ?: false,
      favouriteUnitPairs = p[Keys.FAV_UNIT_PAIRS]?.split("|")?.filter { it.isNotEmpty() } ?: emptyList(),
      favouriteCurrencies = p[Keys.FAV_CURRENCIES]?.split("|")?.filter { it.isNotEmpty() } ?: listOf("USD", "EUR", "INR", "GBP"),
      recentCurrencies = p[Keys.RECENT_CURRENCIES]?.split("|")?.filter { it.isNotEmpty() } ?: emptyList(),
    )
  }

  private fun parseCountMap(raw: String): Map<String, Int> {
    if (raw.isBlank()) return emptyMap()
    return raw.split("|").mapNotNull { entry ->
      val parts = entry.split("=")
      if (parts.size == 2) parts[0] to (parts[1].toIntOrNull() ?: 0) else null
    }.toMap()
  }

  private fun serializeCountMap(map: Map<String, Int>): String =
    map.entries.joinToString("|") { "${it.key}=${it.value}" }

  suspend fun updateAppearance(transform: (AppearanceConfig) -> AppearanceConfig) {
    context.omniDataStore.edit { p ->
      val next = transform(parseAppearance(p))
      p[Keys.STYLE_ID] = next.styleId
      p[Keys.THEME_ID] = next.themeId
      p[Keys.THEME_MODE] = next.themeMode.name
      p[Keys.DYNAMIC_COLOR] = next.useDynamicColor
      p[Keys.FONT_OVERRIDE] = next.fontOverride?.name ?: ""
      p[Keys.FONT_SCALE] = next.fontScale
      p[Keys.DENSITY_MODE] = next.densityMode.name
      p[Keys.CORNER_OVERRIDE] = next.cornerOverrideDp ?: -1f
      p[Keys.ANIMATION_INTENSITY] = next.animationIntensity.name
      p[Keys.HAPTICS] = next.hapticsEnabled
      p[Keys.HAPTIC_INTENSITY] = next.hapticIntensity.name
      p[Keys.SOUND_FEEDBACK] = next.soundFeedbackEnabled
      p[Keys.SOUND_VOLUME_PERCENT] = next.soundVolumePercent.coerceIn(0, 100)
    }
  }

  suspend fun resetAppearanceDefaults() {
    updateAppearance { AppearanceConfig() }
  }

  suspend fun toggleFavourite(toolId: String) {
    context.omniDataStore.edit { p ->
      val current = (p[Keys.FAVOURITES] ?: "standard_calculator|unit_converter|password_generator|qr_generator")
        .split("|").filter { it.isNotEmpty() }.toMutableList()
      if (toolId in current) current.remove(toolId) else current.add(0, toolId)
      p[Keys.FAVOURITES] = current.joinToString("|")
    }
  }

  suspend fun toggleQuickShortcut(toolId: String) {
    context.omniDataStore.edit { p ->
      val current = (p[Keys.QUICK_SHORTCUTS] ?: "standard_calculator|currency_converter|word_counter|countdown_timer")
        .split("|").filter { it.isNotEmpty() }.toMutableList()
      if (toolId in current) current.remove(toolId) else current.add(0, toolId)
      p[Keys.QUICK_SHORTCUTS] = current.take(8).joinToString("|")
    }
  }

  suspend fun recordToolOpened(toolId: String) {
    context.omniDataStore.edit { p ->
      val recents = (p[Keys.RECENTS] ?: "").split("|").filter { it.isNotEmpty() }.toMutableList()
      recents.remove(toolId)
      recents.add(0, toolId)
      p[Keys.RECENTS] = recents.take(12).joinToString("|")

      val counts = parseCountMap(p[Keys.USAGE_COUNTS] ?: "").toMutableMap()
      counts[toolId] = (counts[toolId] ?: 0) + 1
      p[Keys.USAGE_COUNTS] = serializeCountMap(counts)
    }
  }

  suspend fun addSearchHistory(query: String) {
    val trimmed = query.trim()
    if (trimmed.isEmpty()) return
    context.omniDataStore.edit { p ->
      val list = (p[Keys.SEARCH_HISTORY] ?: "").split("|").filter { it.isNotEmpty() }.toMutableList()
      list.remove(trimmed)
      list.add(0, trimmed)
      p[Keys.SEARCH_HISTORY] = list.take(10).joinToString("|")
    }
  }

  suspend fun clearSearchHistory() {
    context.omniDataStore.edit { p -> p[Keys.SEARCH_HISTORY] = "" }
  }

  suspend fun clearUsageHistory() {
    context.omniDataStore.edit { p ->
      p[Keys.RECENTS] = ""
      p[Keys.USAGE_COUNTS] = ""
      p[Keys.SEARCH_HISTORY] = ""
    }
  }

  suspend fun toggleHiddenTool(toolId: String) {
    context.omniDataStore.edit { p ->
      val set = (p[Keys.HIDDEN_TOOLS] ?: "").split("|").filter { it.isNotEmpty() }.toMutableSet()
      if (!set.add(toolId)) set.remove(toolId)
      p[Keys.HIDDEN_TOOLS] = set.joinToString("|")
    }
  }

  suspend fun toggleHiddenCategory(catId: String) {
    context.omniDataStore.edit { p ->
      val set = (p[Keys.HIDDEN_CATEGORIES] ?: "").split("|").filter { it.isNotEmpty() }.toMutableSet()
      if (!set.add(catId)) set.remove(catId)
      p[Keys.HIDDEN_CATEGORIES] = set.joinToString("|")
    }
  }

  suspend fun saveDashboardOrder(order: List<String>) {
    context.omniDataStore.edit { p -> p[Keys.DASHBOARD_ORDER] = order.joinToString("|") }
  }

  suspend fun saveCategoryOrder(order: List<String>) {
    context.omniDataStore.edit { p -> p[Keys.CATEGORY_ORDER] = order.joinToString("|") }
  }

  suspend fun restoreDefaultLayout() {
    context.omniDataStore.edit { p ->
      p[Keys.HIDDEN_TOOLS] = ""
      p[Keys.HIDDEN_CATEGORIES] = ""
      p[Keys.DASHBOARD_ORDER] = DashboardSection.entries.joinToString("|") { it.id }
      p[Keys.CATEGORY_ORDER] = ToolCategory.entries.joinToString("|") { it.id }
      p[Keys.DASHBOARD_GRID_COMPACT] = false
    }
  }

  suspend fun setDashboardGridCompact(compact: Boolean) {
    context.omniDataStore.edit { p -> p[Keys.DASHBOARD_GRID_COMPACT] = compact }
  }

  suspend fun setDefaultUse24HourClock(use24: Boolean) {
    context.omniDataStore.edit { p -> p[Keys.DEFAULT_24H_CLOCK] = use24 }
  }

  suspend fun setDefaultDecimalPlaces(places: Int) {
    context.omniDataStore.edit { p -> p[Keys.DEFAULT_DECIMAL_PLACES] = places.coerceIn(2, 6) }
  }

  suspend fun setDefaultUnitMetric(metric: Boolean) {
    context.omniDataStore.edit { p -> p[Keys.DEFAULT_UNIT_METRIC] = metric }
  }

  suspend fun setDefaultCurrencyCode(code: String) {
    context.omniDataStore.edit { p -> p[Keys.DEFAULT_CURRENCY_CODE] = code }
  }

  suspend fun dismissToolHint(toolId: String) {
    context.omniDataStore.edit { p ->
      val set = (p[Keys.DISMISSED_HINTS] ?: "").split("|").filter { it.isNotEmpty() }.toMutableSet()
      set.add(toolId)
      p[Keys.DISMISSED_HINTS] = set.joinToString("|")
    }
  }

  suspend fun resetToolHints() {
    context.omniDataStore.edit { p -> p[Keys.DISMISSED_HINTS] = "" }
  }

  suspend fun setRulerPpi(ppi: Float) {
    context.omniDataStore.edit { p -> p[Keys.RULER_PPI] = ppi }
  }

  suspend fun saveCurrencyCache(json: String, timestampMs: Long) {
    context.omniDataStore.edit { p ->
      p[Keys.CURRENCY_CACHE] = json
      p[Keys.CURRENCY_UPDATED] = timestampMs
    }
  }

  suspend fun saveManualRates(json: String) {
    context.omniDataStore.edit { p -> p[Keys.CURRENCY_MANUAL] = json }
  }

  suspend fun incrementPomodoro() {
    context.omniDataStore.edit { p ->
      val current = p[Keys.POMODORO_TODAY]?.toIntOrNull() ?: 0
      p[Keys.POMODORO_TODAY] = (current + 1).toString()
    }
  }

  suspend fun saveWorldClockZones(zones: List<String>) {
    context.omniDataStore.edit { p -> p[Keys.WORLD_CLOCKS] = zones.joinToString("|") }
  }

  suspend fun setOnboardingDismissed(dismissed: Boolean) {
    context.omniDataStore.edit { p -> p[Keys.ONBOARDING_DISMISSED] = dismissed }
  }

  suspend fun toggleFavouriteUnitPair(pairKey: String) {
    context.omniDataStore.edit { p ->
      val list = (p[Keys.FAV_UNIT_PAIRS] ?: "").split("|").filter { it.isNotEmpty() }.toMutableList()
      if (pairKey in list) list.remove(pairKey) else list.add(0, pairKey)
      p[Keys.FAV_UNIT_PAIRS] = list.take(24).joinToString("|")
    }
  }

  suspend fun toggleFavouriteCurrency(code: String) {
    context.omniDataStore.edit { p ->
      val defaultFavs = "USD|EUR|INR|GBP"
      val list = (p[Keys.FAV_CURRENCIES] ?: defaultFavs).split("|").filter { it.isNotEmpty() }.toMutableList()
      if (code in list) list.remove(code) else list.add(0, code)
      p[Keys.FAV_CURRENCIES] = list.take(16).joinToString("|")
    }
  }

  suspend fun recordRecentCurrency(code: String) {
    context.omniDataStore.edit { p ->
      val list = (p[Keys.RECENT_CURRENCIES] ?: "").split("|").filter { it.isNotEmpty() }.toMutableList()
      list.remove(code)
      list.add(0, code)
      p[Keys.RECENT_CURRENCIES] = list.take(10).joinToString("|")
    }
  }
}
