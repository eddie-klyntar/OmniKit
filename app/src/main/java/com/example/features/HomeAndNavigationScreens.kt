package com.example.features

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DashboardCustomize
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Workspaces
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.core.catalog.ToolCategory
import com.example.core.catalog.ToolDefinition
import com.example.core.catalog.ToolRegistry
import com.example.core.data.DashboardSection
import com.example.core.design.ColorThemeRegistry
import com.example.core.design.InterfaceStyleRegistry
import com.example.core.design.LocalStyleTokens
import com.example.core.design.OmniButton
import com.example.core.design.OmniCard
import com.example.core.design.OmniEmptyState
import com.example.core.design.OmniIconFrame
import com.example.core.design.OmniOutlinedButton
import com.example.core.design.OmniScreenBackground
import com.example.core.design.OmniSectionHeader
import com.example.core.design.OmniTextStyles
import com.example.core.design.OmniToolScaffold
import com.example.core.design.rememberOmniFeedback
import com.example.core.design.rememberOmniMotion
import com.example.core.personalization.ComponentOverride
import com.example.core.personalization.ComponentSize
import com.example.core.personalization.DashboardLayoutMode
import com.example.core.personalization.DashboardSectionConfig
import com.example.core.personalization.DashboardSectionLayout
import com.example.core.personalization.IconResolver
import com.example.core.personalization.NavPresentation
import com.example.core.personalization.ThemeEngine
import com.example.core.personalization.ToolCollection

@Composable
fun OmniKitNavHost(vm: MainViewModel) {
  val navController = rememberNavController()
  val prefs by vm.prefs.collectAsStateWithLifecycle()
  val motion = rememberOmniMotion()

  fun openTool(toolId: String) {
    vm.recordToolOpened(toolId)
    navController.navigate("tool/$toolId")
  }

  NavHost(
    navController = navController,
    startDestination = "home",
    enterTransition = { motion.navEnterTransition(isPop = false) },
    exitTransition = { motion.navExitTransition(isPop = false) },
    popEnterTransition = { motion.navEnterTransition(isPop = true) },
    popExitTransition = { motion.navExitTransition(isPop = true) },
  ) {
    composable("home") {
      HomeDashboardScreen(
        vm = vm,
        onOpenTool = ::openTool,
        onOpenCategory = { catId -> navController.navigate("category/$catId") },
        onOpenSearch = { navController.navigate("search") },
        onOpenAppearance = { navController.navigate("appearance") },
        onOpenStyles = { navController.navigate("styles") },
        onOpenThemes = { navController.navigate("themes") },
        onOpenSettings = { navController.navigate("settings") },
        onOpenAbout = { navController.navigate("about") },
        onOpenOnboarding = { navController.navigate("onboarding") },
        onOpenDashboardBuilder = { navController.navigate("dashboard_builder") },
        onOpenWorkspaces = { navController.navigate("workspaces") },
      )
    }

    composable("search") {
      OmniToolScaffold(
        title = "Search All ${ToolRegistry.tools.size} Tools",
        onBack = { navController.popBackStack() },
      ) { pad ->
        Box(Modifier.fillMaxSize().padding(pad).navigationBarsPadding()) {
          SearchToolsScreen(vm = vm, onOpenTool = ::openTool)
        }
      }
    }

    composable(
      route = "category/{catId}",
      arguments = listOf(navArgument("catId") { type = NavType.StringType }),
    ) { backStackEntry ->
      val catId = backStackEntry.arguments?.getString("catId").orEmpty()
      val cat = ToolCategory.entries.firstOrNull { it.id == catId } ?: ToolCategory.CALCULATORS
      OmniToolScaffold(
        title = cat.title,
        onBack = { navController.popBackStack() },
      ) { pad ->
        Box(Modifier.fillMaxSize().padding(pad).navigationBarsPadding()) {
          CategoryToolsScreen(vm = vm, category = cat, onOpenTool = ::openTool)
        }
      }
    }

    composable("appearance") {
      OmniToolScaffold(title = "Appearance & Studios", onBack = { navController.popBackStack() }) { pad ->
        Box(Modifier.fillMaxSize().padding(pad).navigationBarsPadding()) {
          AppearancePlaygroundScreen(
            vm = vm,
            onOpenStyles = { navController.navigate("styles") },
            onOpenThemes = { navController.navigate("themes") },
            onOpenDashboardCustomize = { navController.navigate("dashboard_builder") },
            onOpenThemeStudio = { navController.navigate("theme_studio") },
            onOpenTypographyStudio = { navController.navigate("typography_studio") },
            onOpenIconStudio = { navController.navigate("icon_studio") },
            onOpenNavLayoutStudio = { navController.navigate("nav_layout_studio") },
            onOpenMotionStudio = { navController.navigate("motion_studio") },
            onOpenWorkspaces = { navController.navigate("workspaces") },
            onOpenGallery = { navController.navigate("customization_gallery") },
          )
        }
      }
    }

    composable("styles") {
      OmniToolScaffold(title = "Interface Styles (${InterfaceStyleRegistry.styles.size})", onBack = { navController.popBackStack() }) { pad ->
        Box(Modifier.fillMaxSize().padding(pad).navigationBarsPadding()) {
          InterfaceStyleGalleryScreen(vm = vm)
        }
      }
    }

    composable("themes") {
      OmniToolScaffold(title = "Colour Themes (${ColorThemeRegistry.themes.size}+)", onBack = { navController.popBackStack() }) { pad ->
        Box(Modifier.fillMaxSize().padding(pad).navigationBarsPadding()) {
          ColorThemeGalleryScreen(
            vm = vm,
            onOpenThemeStudio = { themeId ->
              val route = if (themeId.isNullOrBlank()) "theme_studio" else "theme_studio?themeId=$themeId"
              navController.navigate(route)
            },
          )
        }
      }
    }

    composable("customize_dashboard") {
      OmniToolScaffold(title = "Dashboard Builder", onBack = { navController.popBackStack() }) { pad ->
        Box(Modifier.fillMaxSize().padding(pad).navigationBarsPadding()) {
          DashboardBuilderScreen(vm = vm)
        }
      }
    }

    composable("dashboard_builder") {
      OmniToolScaffold(title = "Dashboard Builder", onBack = { navController.popBackStack() }) { pad ->
        Box(Modifier.fillMaxSize().padding(pad).navigationBarsPadding()) {
          DashboardBuilderScreen(vm = vm)
        }
      }
    }

    composable(
      route = "theme_studio?themeId={themeId}",
      arguments = listOf(navArgument("themeId") {
        type = NavType.StringType
        defaultValue = ""
      }),
    ) { backStackEntry ->
      val tid = backStackEntry.arguments?.getString("themeId")?.takeIf { it.isNotBlank() }
      OmniToolScaffold(title = "Theme Studio", onBack = { navController.popBackStack() }) { pad ->
        Box(Modifier.fillMaxSize().padding(pad).navigationBarsPadding()) {
          ThemeStudioScreen(vm = vm, initialThemeId = tid)
        }
      }
    }

    composable("typography_studio") {
      OmniToolScaffold(title = "Typography & Font Studio", onBack = { navController.popBackStack() }) { pad ->
        Box(Modifier.fillMaxSize().padding(pad).navigationBarsPadding()) {
          TypographyStudioScreen(vm = vm)
        }
      }
    }

    composable("icon_studio") {
      OmniToolScaffold(title = "Icon Studio", onBack = { navController.popBackStack() }) { pad ->
        Box(Modifier.fillMaxSize().padding(pad).navigationBarsPadding()) {
          IconStudioScreen(vm = vm)
        }
      }
    }

    composable("nav_layout_studio") {
      OmniToolScaffold(title = "Navigation & Density", onBack = { navController.popBackStack() }) { pad ->
        Box(Modifier.fillMaxSize().padding(pad).navigationBarsPadding()) {
          NavigationLayoutStudioScreen(vm = vm)
        }
      }
    }

    composable("motion_studio") {
      OmniToolScaffold(title = "Advanced Motion Studio", onBack = { navController.popBackStack() }) { pad ->
        Box(Modifier.fillMaxSize().padding(pad).navigationBarsPadding()) {
          MotionStudioScreen(vm = vm)
        }
      }
    }

    composable("workspaces") {
      OmniToolScaffold(title = "Workspaces", onBack = { navController.popBackStack() }) { pad ->
        Box(Modifier.fillMaxSize().padding(pad).navigationBarsPadding()) {
          WorkspaceManagerScreen(vm = vm)
        }
      }
    }

    composable("customization_gallery") {
      OmniToolScaffold(title = "Customization Gallery & Backups", onBack = { navController.popBackStack() }) { pad ->
        Box(Modifier.fillMaxSize().padding(pad).navigationBarsPadding()) {
          CustomizationGalleryScreen(
            vm = vm,
            onEditTheme = { tid ->
              val route = if (tid.isBlank()) "theme_studio" else "theme_studio?themeId=$tid"
              navController.navigate(route)
            },
            onEditDashboard = { navController.navigate("dashboard_builder") },
            onEditWorkspace = { navController.navigate("workspaces") },
          )
        }
      }
    }

    composable("settings") {
      OmniToolScaffold(title = "Settings", onBack = { navController.popBackStack() }) { pad ->
        Box(Modifier.fillMaxSize().padding(pad).navigationBarsPadding()) {
          AppSettingsScreen(
            vm = vm,
            onOpenAppearance = { navController.navigate("appearance") },
            onOpenAbout = { navController.navigate("about") },
            onOpenOnboarding = { navController.navigate("onboarding") },
            onOpenWorkspaces = { navController.navigate("workspaces") },
            onOpenGallery = { navController.navigate("customization_gallery") },
          )
        }
      }
    }

    composable("about") {
      OmniToolScaffold(title = "About OmniKit", onBack = { navController.popBackStack() }) { pad ->
        Box(Modifier.fillMaxSize().padding(pad).navigationBarsPadding()) {
          AboutScreen(
            vm = vm,
            onOpenTeam = { navController.navigate("team") },
            onOpenTechStack = { navController.navigate("tech_stack") },
            onOpenChangelog = { navController.navigate("changelog") },
            onOpenPrivacy = { navController.navigate("privacy_permissions") },
            onOpenLicenses = { navController.navigate("licenses") },
            onOpenOnboarding = { navController.navigate("onboarding") },
            onOpenCategory = { cat -> navController.navigate("category/${cat.id}") },
          )
        }
      }
    }

    composable("team") {
      OmniToolScaffold(title = "Team & Contributors", onBack = { navController.popBackStack() }) { pad ->
        Box(Modifier.fillMaxSize().padding(pad).navigationBarsPadding()) {
          TeamDirectoryScreen()
        }
      }
    }

    composable("tech_stack") {
      OmniToolScaffold(title = "Technology Behind OmniKit", onBack = { navController.popBackStack() }) { pad ->
        Box(Modifier.fillMaxSize().padding(pad).navigationBarsPadding()) {
          TechStackScreen(onOpenLicenses = { navController.navigate("licenses") })
        }
      }
    }

    composable("changelog") {
      OmniToolScaffold(title = "Version History & Changelog", onBack = { navController.popBackStack() }) { pad ->
        Box(Modifier.fillMaxSize().padding(pad).navigationBarsPadding()) {
          ChangelogScreen()
        }
      }
    }

    composable("privacy_permissions") {
      OmniToolScaffold(title = "Privacy & Permissions", onBack = { navController.popBackStack() }) { pad ->
        Box(Modifier.fillMaxSize().padding(pad).navigationBarsPadding()) {
          PrivacyPermissionsScreen()
        }
      }
    }

    composable("licenses") {
      OmniToolScaffold(title = "Open-Source Licences", onBack = { navController.popBackStack() }) { pad ->
        Box(Modifier.fillMaxSize().padding(pad).navigationBarsPadding()) {
          LicensesScreen()
        }
      }
    }

    composable("onboarding") {
      OmniToolScaffold(title = "OmniKit Brand Tour", onBack = { navController.popBackStack() }) { pad ->
        Box(Modifier.fillMaxSize().padding(pad).navigationBarsPadding()) {
          OnboardingScreen(
            onFinish = {
              vm.setOnboardingDismissed(true)
              navController.popBackStack()
            },
            onOpenAppearance = { navController.navigate("appearance") },
          )
        }
      }
    }

    composable(
      route = "tool/{toolId}",
      arguments = listOf(navArgument("toolId") { type = NavType.StringType }),
    ) { backStackEntry ->
      val toolId = backStackEntry.arguments?.getString("toolId").orEmpty()
      val def = ToolRegistry.findById(toolId)
      val isFav = toolId in prefs.favouriteIds
      var showInspector by remember { mutableStateOf(false) }

      OmniToolScaffold(
        title = def?.title ?: "OmniKit Tool",
        onBack = { navController.popBackStack() },
        isFavourite = isFav,
        onToggleFavourite = { vm.toggleFavourite(toolId) },
        onOpenInspector = { showInspector = true },
      ) { pad ->
        Box(Modifier.fillMaxSize().padding(pad).navigationBarsPadding()) {
          RenderToolScreen(toolId = toolId, vm = vm)
        }
      }

      if (showInspector) {
        ComponentInspectorSheet(
          screenId = toolId,
          screenTitle = def?.title ?: "Tool",
          vm = vm,
          onDismiss = { showInspector = false },
        )
      }
    }
  }
}

@Composable
private fun RenderToolScreen(toolId: String, vm: MainViewModel) {
  when (toolId) {
    // Calculators & Converters
    "standard_calculator" -> StandardCalculatorScreen(vm)
    "percentage_calculator" -> PercentageCalculatorScreen()
    "unit_converter" -> UnitConverterScreen(vm)
    "currency_converter" -> CurrencyConverterScreen(vm)
    "discount_calculator" -> DiscountCalculatorScreen()
    "tip_calculator" -> TipCalculatorScreen()
    "age_calculator" -> AgeCalculatorScreen()
    "date_difference" -> DateDifferenceScreen()
    "unit_price_comparator" -> UnitPriceComparatorScreen(vm)
    "ratio_calculator" -> RatioCalculatorScreen()
    "fraction_calculator" -> FractionCalculatorScreen()
    "data_transfer_time" -> DataTransferTimeScreen()
    "file_size_converter" -> FileSizeConverterScreen()

    // Text & Document Tools
    "word_counter" -> WordCounterScreen()
    "unicode_styler" -> UnicodeStylerScreen()
    "case_converter" -> CaseConverterScreen()
    "duplicate_document_finder" -> DuplicateDocumentFinderScreen()
    "text_reverser" -> TextReverserScreen()
    "find_and_replace" -> FindAndReplaceScreen()
    "lorem_ipsum" -> LoremIpsumScreen()
    "encoding_toolkit" -> EncodingToolkitScreen()
    "text_byte_size" -> TextByteSizeScreen()
    "text_diff" -> TextDiffScreen()
    "line_sorter" -> LineSorterScreen()
    "line_deduplicator" -> LineDeduplicatorScreen()
    "whitespace_cleaner" -> WhitespaceCleanerScreen()
    "slug_generator" -> SlugGeneratorScreen()
    "url_inspector" -> UrlInspectorScreen()
    "html_entity_converter" -> HtmlEntityConverterScreen()
    "unicode_explorer" -> UnicodeExplorerScreen()
    "char_frequency" -> CharFrequencyScreen()
    "word_frequency" -> WordFrequencyScreen()
    "reading_speaking_time" -> ReadingSpeakingEstimatorScreen()
    "pdf_info_viewer" -> PdfInfoViewerScreen()
    "pdf_page_reorder" -> PdfPageReorderScreen()
    "pdf_merge_split" -> PdfMergeSplitScreen()

    // Image Tools
    "image_compressor" -> ImageCompressorScreen()
    "image_resizer" -> ImageResizerScreen()
    "image_converter" -> ImageFormatConverterScreen()
    "image_cropper" -> ImageCropperScreen()
    "image_base64" -> ImageBase64Screen()
    "exif_viewer" -> ExifViewerScreen()
    "exif_remover" -> ExifRemoverScreen()

    // Random Generators
    "basic_dice" -> BasicDiceScreen(vm)
    "advanced_dice" -> AdvancedDiceScreen(vm)
    "basic_coin" -> BasicCoinScreen(vm)
    "advanced_coin" -> AdvancedCoinScreen(vm)
    "random_number" -> RandomNumberScreen()
    "password_generator" -> PasswordGeneratorScreen()
    "username_generator" -> UsernameGeneratorScreen()
    "team_generator" -> TeamGeneratorScreen()
    "decision_maker" -> DecisionMakerScreen()
    "password_strength" -> PasswordStrengthScreen()

    // Finance
    "loan_emi" -> LoanEmiScreen(vm)
    "savings_goal" -> SavingsGoalScreen()
    "interest_calculator" -> InterestCalculatorScreen()
    "tax_calculator" -> TaxCalculatorScreen()
    "bill_splitter" -> BillSplitterScreen()

    // Colours & Design
    "color_picker" -> ColorPickerScreen()
    "photo_color_picker" -> PhotoColorPickerScreen(vm)
    "image_palette_generator" -> ImagePaletteGeneratorScreen(vm)
    "random_palette_generator" -> RandomPaletteScreen(vm)
    "gradient_generator" -> GradientGeneratorScreen()
    "contrast_checker" -> ContrastCheckerScreen()
    "color_blindness_sim" -> ColorBlindnessSimScreen()

    // Sensors & Hardware
    "digital_compass" -> DigitalCompassScreen()
    "bubble_level" -> BubbleLevelScreen()
    "sound_level" -> SoundLevelScreen()
    "flashlight_screen_light" -> FlashlightScreenLightScreen()
    "screen_ruler" -> ScreenRulerScreen(vm)
    "device_info" -> DeviceHardwareInfoScreen()

    // Time & Productivity
    "countdown_timer" -> CountdownTimerScreen(vm)
    "stopwatch" -> StopwatchScreen(vm)
    "pomodoro_timer" -> PomodoroTimerScreen(vm)
    "hiit_timer" -> HiitTimerScreen(vm)
    "timezone_converter" -> TimeZoneConverterScreen()
    "world_clock" -> WorldClockScreen(vm)
    "business_day_calc" -> BusinessDayCalculatorScreen()
    "weekday_doy_finder" -> WeekdayDayOfYearScreen()

    // QR, Barcodes & Hashing
    "qr_generator" -> QrGeneratorScreen()
    "barcode_generator" -> BarcodeGeneratorScreen()
    "qr_barcode_scanner" -> QrBarcodeScannerScreen()
    "hash_checksum" -> HashChecksumScreen()

    // Developer, Stats, Shopping & Media
    "json_formatter" -> JsonFormatterScreen()
    "xml_formatter" -> XmlFormatterScreen()
    "csv_viewer" -> CsvViewerScreen()
    "csv_to_json" -> CsvToJsonScreen()
    "xml_to_json" -> XmlToJsonScreen()
    "uuid_generator" -> UuidGeneratorScreen()
    "timestamp_converter" -> TimestampConverterScreen(vm)
    "regex_tester" -> RegexTesterScreen()
    "statistics_calculator" -> StatisticsCalculatorScreen()
    "variance_stddev" -> VarianceStdDevScreen()
    "gpa_calculator" -> GpaCalculatorScreen()
    "exam_marks_calc" -> ExamMarksScreen()
    "fuel_cost_calc" -> FuelCostScreen(vm)
    "electricity_bill" -> ElectricityBillScreen()
    "video_file_size" -> VideoFileSizeScreen()
    "audio_file_size" -> AudioFileSizeScreen()
    "aspect_ratio_calc" -> AspectRatioScreen()
    "ppi_dpi_calc" -> PpiDpiScreen()
    "print_size_calc" -> PrintSizeScreen()
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeDashboardScreen(
  vm: MainViewModel,
  onOpenTool: (String) -> Unit,
  onOpenCategory: (String) -> Unit,
  onOpenSearch: () -> Unit,
  onOpenAppearance: () -> Unit,
  onOpenStyles: () -> Unit,
  onOpenThemes: () -> Unit,
  onOpenSettings: () -> Unit,
  onOpenAbout: () -> Unit,
  onOpenOnboarding: () -> Unit = {},
  onOpenDashboardBuilder: () -> Unit = {},
  onOpenWorkspaces: () -> Unit = {},
) {
  val prefs by vm.prefs.collectAsStateWithLifecycle()
  val resolved by vm.resolvedPersonalization.collectAsStateWithLifecycle()
  val personalization by vm.personalization.collectAsStateWithLifecycle()
  val style = LocalStyleTokens.current
  val currentTheme = ThemeEngine.resolveThemeById(resolved.effectiveAppearance.themeId, resolved.customThemes)
  val activeWs = resolved.activeWorkspace

  var showHomeInspector by remember { mutableStateOf(false) }
  var showWorkspaceSwitcher by remember { mutableStateOf(false) }
  var showAllToolsInWs by remember(activeWs?.id) { mutableStateOf(false) }

  val wsFocusIds = remember(activeWs, showAllToolsInWs) {
    if (activeWs != null && activeWs.toolIds.isNotEmpty() && !showAllToolsInWs) {
      activeWs.toolIds.toSet()
    } else {
      null
    }
  }

  val visibleTools = remember(prefs.hiddenToolIds, prefs.hiddenCategoryIds, wsFocusIds) {
    ToolRegistry.tools.filter { tool ->
      tool.id !in prefs.hiddenToolIds &&
        tool.category.id !in prefs.hiddenCategoryIds &&
        (wsFocusIds == null || tool.id in wsFocusIds)
    }
  }
  val toolById = remember(visibleTools) { visibleTools.associateBy { it.id } }

  val quickShortcutIds = remember(prefs.quickShortcutIds, activeWs) {
    if (activeWs != null && activeWs.quickShortcutIds.isNotEmpty()) activeWs.quickShortcutIds else prefs.quickShortcutIds
  }
  val favouriteIds = remember(prefs.favouriteIds, activeWs) {
    if (activeWs != null && activeWs.favouriteToolIds.isNotEmpty()) (prefs.favouriteIds + activeWs.favouriteToolIds).distinct() else prefs.favouriteIds
  }

  val quickShortcuts = quickShortcutIds.mapNotNull { toolById[it] }
  val favourites = favouriteIds.mapNotNull { toolById[it] }
  val recents = prefs.recentIds.mapNotNull { toolById[it] }
  val frequent = remember(prefs.usageCounts, toolById) {
    prefs.usageCounts.entries
      .sortedByDescending { it.value }
      .mapNotNull { (id, count) -> if (count > 0) toolById[id] else null }
      .take(8)
  }
  val suggested = remember(visibleTools, prefs.recentIds) {
    val seedIds = listOf("percentage_calculator", "discount_calculator", "password_generator", "qr_generator", "loan_emi", "json_formatter")
    seedIds.filter { it !in prefs.recentIds }.mapNotNull { toolById[it] }.ifEmpty { visibleTools.take(6) }
  }
  val categories = remember(prefs.categoryOrder, prefs.hiddenCategoryIds, visibleTools, wsFocusIds) {
    val ordered = prefs.categoryOrder.mapNotNull { id -> ToolCategory.entries.firstOrNull { it.id == id } } +
      ToolCategory.entries.filter { it.id !in prefs.categoryOrder }
    ordered.filter { cat ->
      cat.id !in prefs.hiddenCategoryIds &&
        (wsFocusIds == null || visibleTools.any { it.category == cat })
    }
  }

  val dash = resolved.effectiveDashboard
  val densityCfg = resolved.effectiveDensity
  val navCfg = resolved.effectiveNavigation
  val navDests = remember(navCfg.destinations) {
    navCfg.destinations.filter { it.visible || it.lockedVisible }.sortedBy { it.order }.take(8)
  }

  fun navigateNavDest(id: String) {
    when (id) {
      "home" -> Unit
      "search" -> onOpenSearch()
      "appearance", "customize" -> onOpenAppearance()
      "workspaces" -> onOpenWorkspaces()
      "dashboard" -> onOpenDashboardBuilder()
      "about" -> onOpenAbout()
      "settings" -> onOpenSettings()
      else -> Unit
    }
  }

  OmniScreenBackground {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
      val wideScreen = maxWidth >= 840.dp
      val showRail = when (navCfg.presentation) {
        NavPresentation.NAV_RAIL -> true
        NavPresentation.ADAPTIVE -> wideScreen
        else -> false
      }
      val showBottomBar = when (navCfg.presentation) {
        NavPresentation.BOTTOM_BAR, NavPresentation.COMPACT_PILL_BAR -> true
        NavPresentation.ADAPTIVE -> !wideScreen && maxHeight >= 560.dp
        else -> false
      }

      val columns = when (dash.layoutMode) {
        DashboardLayoutMode.COMPACT_LIST,
        DashboardLayoutMode.COMFORTABLE_LIST,
        DashboardLayoutMode.LARGE_CARDS,
        DashboardLayoutMode.MINIMAL_SHORTCUTS -> 1
        DashboardLayoutMode.GRID_2 -> 2
        DashboardLayoutMode.GRID_3 -> 3
        DashboardLayoutMode.GRID_4 -> if (maxWidth >= 640.dp) 4 else 3
        DashboardLayoutMode.CATEGORY_FOCUSED -> if (maxWidth >= 700.dp) 3 else 2
        DashboardLayoutMode.BENTO -> if (maxWidth >= 700.dp) 3 else 2
        DashboardLayoutMode.ADAPTIVE_GRID, DashboardLayoutMode.CUSTOM -> when {
          maxWidth >= 1000.dp -> if (prefs.dashboardGridCompact) 4 else 3
          maxWidth >= 700.dp -> if (prefs.dashboardGridCompact) 3 else 2
          else -> if (prefs.dashboardGridCompact) 3 else 2
        }
      }

      Row(modifier = Modifier.fillMaxSize()) {
        if (showRail) {
          NavigationRail(
            modifier = Modifier.fillMaxHeight().navigationBarsPadding(),
            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = if (style.surfaceAlpha < 1f) 0.85f else 1f),
          ) {
            Spacer(Modifier.height(12.dp))
            navDests.forEach { d ->
              NavigationRailItem(
                selected = d.id == "home",
                onClick = { navigateNavDest(d.id) },
                icon = { Icon(IconResolver.resolveByKey(d.iconKey, personalization.icons.family), contentDescription = d.label) },
                label = if (navCfg.showLabels) { { Text(d.label, maxLines = 1, overflow = TextOverflow.Ellipsis) } } else null,
              )
            }
          }
        }

        Scaffold(
          modifier = Modifier.weight(1f),
          containerColor = Color.Transparent,
          contentWindowInsets = WindowInsets(0, 0, 0, 0),
          topBar = {
            TopAppBar(
              title = {
                Column {
                  Text(
                    text = if (style.uppercaseHeaders) "OMNIKIT" else OmniBrandIdentity.APP_NAME,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                  )
                  Text(
                    "${OmniBrandIdentity.TAGLINE} • ${ToolRegistry.tools.size} tools",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                }
              },
              actions = {
                IconButton(onClick = { showHomeInspector = true }, modifier = Modifier.testTag("home_customize_btn")) {
                  Icon(Icons.Default.DashboardCustomize, contentDescription = "Customize Home Screen")
                }
                IconButton(onClick = onOpenSearch, modifier = Modifier.testTag("home_search_icon")) {
                  Icon(Icons.Default.Search, contentDescription = "Search tools")
                }
                IconButton(onClick = onOpenAppearance, modifier = Modifier.testTag("home_appearance_icon")) {
                  Icon(Icons.Default.Palette, contentDescription = "Appearance")
                }
                IconButton(onClick = onOpenSettings, modifier = Modifier.testTag("home_settings_icon")) {
                  Icon(Icons.Default.Settings, contentDescription = "Settings")
                }
                IconButton(onClick = onOpenAbout, modifier = Modifier.testTag("home_about_icon")) {
                  Icon(Icons.Default.Info, contentDescription = "About")
                }
              },
              colors = TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.surface.copy(alpha = if (style.surfaceAlpha < 1f) 0.85f else 1f),
              ),
            )
          },
          bottomBar = {
            if (showBottomBar) {
              if (navCfg.presentation == NavPresentation.COMPACT_PILL_BAR) {
                Box(
                  modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 18.dp, vertical = 8.dp),
                  contentAlignment = Alignment.Center,
                ) {
                  Surface(
                    shape = RoundedCornerShape(32.dp),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
                    tonalElevation = 4.dp,
                    shadowElevation = 6.dp,
                  ) {
                    Row(
                      modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                      horizontalArrangement = Arrangement.spacedBy(4.dp),
                      verticalAlignment = Alignment.CenterVertically,
                    ) {
                      navDests.take(5).forEach { d ->
                        val isHome = d.id == "home"
                        FilterChip(
                          selected = isHome,
                          onClick = { navigateNavDest(d.id) },
                          label = { if (navCfg.showLabels) Text(d.label, maxLines = 1) },
                          leadingIcon = {
                            Icon(
                              IconResolver.resolveByKey(d.iconKey, personalization.icons.family),
                              contentDescription = d.label,
                              modifier = Modifier.size(18.dp),
                            )
                          },
                        )
                      }
                    }
                  }
                }
              } else {
                NavigationBar(
                  modifier = Modifier.navigationBarsPadding(),
                  containerColor = MaterialTheme.colorScheme.surface.copy(alpha = if (style.surfaceAlpha < 1f) 0.92f else 1f),
                ) {
                  navDests.take(5).forEach { d ->
                    NavigationBarItem(
                      selected = d.id == "home",
                      onClick = { navigateNavDest(d.id) },
                      icon = { Icon(IconResolver.resolveByKey(d.iconKey, personalization.icons.family), contentDescription = d.label) },
                      label = if (navCfg.showLabels) { { Text(d.label, maxLines = 1, overflow = TextOverflow.Ellipsis) } } else null,
                    )
                  }
                }
              }
            }
          },
        ) { pad ->
          LazyColumn(
            modifier = Modifier
              .fillMaxSize()
              .padding(pad)
              .let { if (!showBottomBar) it.navigationBarsPadding() else it },
            contentPadding = PaddingValues(densityCfg.screenMarginDp.dp),
            verticalArrangement = Arrangement.spacedBy(densityCfg.sectionGapDp.dp),
          ) {
            if (!prefs.onboardingDismissed) {
              item(key = "home_welcome_banner") {
                OmniCard(
                  accentColor = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.testTag("home_onboarding_card"),
                ) {
                  Text(
                    "Welcome to OmniKit",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                  )
                  Spacer(Modifier.height(4.dp))
                  Text(
                    "${OmniBrandIdentity.TAGLINE} Explore ${ToolRegistry.tools.size} everyday utilities, ${InterfaceStyleRegistry.styles.size} interface styles, and ${ColorThemeRegistry.themes.size} colour themes.",
                    style = MaterialTheme.typography.bodySmall,
                  )
                  Spacer(Modifier.height(10.dp))
                  Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OmniButton(onClick = onOpenOnboarding, modifier = Modifier.testTag("home_onboarding_tour")) {
                      Text("Take Tour")
                    }
                    OmniOutlinedButton(
                      onClick = { vm.setOnboardingDismissed(true) },
                      modifier = Modifier.testTag("home_onboarding_dismiss"),
                    ) {
                      Text("Dismiss")
                    }
                  }
                }
              }
            }

            // Active Workspace Quick Switcher Bar
            val wsOverride = resolved.componentOverride("home", "home_workspace_bar")
            if (wsOverride?.visible != false) {
              item(key = "home_workspace_bar") {
                val wsAccent = ThemeEngine.safeColor(activeWs?.accentHex ?: "#3B5BDB", MaterialTheme.colorScheme.primary)
                OmniCard(
                  onClick = { showWorkspaceSwitcher = true },
                  accentColor = wsAccent,
                  componentOverride = wsOverride,
                  padding = 8.dp,
                  modifier = Modifier.testTag("home_workspace_switcher"),
                ) {
                  Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                      OmniIconFrame(
                        icon = IconResolver.resolveByKey(activeWs?.iconKey ?: "home", personalization.icons.family),
                        contentDescription = activeWs?.name ?: "Workspace",
                        tint = wsAccent,
                        iconKey = activeWs?.iconKey ?: "home",
                        size = 28.dp,
                      )
                      Spacer(Modifier.width(8.dp))
                      Text(
                        text = buildString {
                          append("Workspace: ")
                          append(activeWs?.name ?: "Default")
                          if (activeWs != null && activeWs.toolIds.isNotEmpty()) {
                            append(if (showAllToolsInWs) " (All ${ToolRegistry.tools.size})" else " (${activeWs.toolIds.size} tools)")
                          }
                        },
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                      )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                      if (activeWs != null && activeWs.toolIds.isNotEmpty()) {
                        TextButton(onClick = { showAllToolsInWs = !showAllToolsInWs }) {
                          Text(if (showAllToolsInWs) "Focus" else "All")
                        }
                      }
                      Icon(Icons.Default.Workspaces, contentDescription = "Switch workspace", tint = wsAccent, modifier = Modifier.size(18.dp))
                    }
                  }
                }
              }
            }

            // Search Bar Card (protected canHide = false)
            item(key = "home_search_card") {
              OmniCard(
                onClick = onOpenSearch,
                componentOverride = resolved.componentOverride("home", "home_search_card"),
                modifier = Modifier.testTag("home_search_bar"),
              ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                  Icon(Icons.Default.Search, contentDescription = "Search", tint = MaterialTheme.colorScheme.primary)
                  Text(
                    "Search ${ToolRegistry.tools.size} calculators, converters, generators...",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f),
                  )
                  Box(
                    modifier = Modifier
                      .clip(RoundedCornerShape(8.dp))
                      .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f))
                      .padding(horizontal = 8.dp, vertical = 3.dp),
                  ) {
                    Text(
                      "${ToolRegistry.tools.size}",
                      style = OmniTextStyles.tabularBody(MaterialTheme.typography.labelSmall),
                      color = MaterialTheme.colorScheme.primary,
                      fontWeight = FontWeight.Bold,
                    )
                  }
                }
              }
            }

            val bentoOverride = resolved.componentOverride("home", "home_bento_summary")
            if (bentoOverride?.visible != false && dash.layoutMode != DashboardLayoutMode.MINIMAL_SHORTCUTS) {
              item(key = "home_bento_summary") {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                  DashboardMetricBento(
                    value = "${visibleTools.size}",
                    label = "Active Tools",
                    modifier = Modifier.weight(1f),
                    onClick = onOpenSearch,
                  )
                  DashboardMetricBento(
                    value = "${favourites.size}",
                    label = "Favourites",
                    modifier = Modifier.weight(1f),
                    onClick = onOpenAppearance,
                  )
                  DashboardMetricBento(
                    value = "${InterfaceStyleRegistry.styles.size}×${ColorThemeRegistry.themes.size + resolved.customThemes.size}",
                    label = "Style Engine",
                    modifier = Modifier.weight(1f),
                    onClick = onOpenAppearance,
                  )
                }
              }
            }

            val styleCardOverride = resolved.componentOverride("home", "home_style_theme_card")
            if (styleCardOverride?.visible != false && dash.layoutMode != DashboardLayoutMode.MINIMAL_SHORTCUTS) {
              item(key = "home_style_theme_card") {
                OmniCard(
                  accentColor = MaterialTheme.colorScheme.tertiary,
                  componentOverride = styleCardOverride,
                ) {
                  Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                      Text("Style × Theme", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                      Text("${style.name} • ${currentTheme.name}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                      Text(
                        "${style.motionPersonality.label} • ${resolved.effectiveAppearance.animationIntensity.label}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                      )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                      OmniOutlinedButton(onClick = onOpenStyles, modifier = Modifier.testTag("home_styles_button")) {
                        Icon(Icons.Default.Style, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Styles")
                      }
                      OmniButton(onClick = onOpenThemes, modifier = Modifier.testTag("home_themes_button")) {
                        Icon(Icons.Default.Tune, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Themes")
                      }
                    }
                  }
                }
              }
            }

            val effectiveSections = dash.sections
              .filter { it.visible }
              .sortedBy { it.order }

            effectiveSections.forEach { secCfg ->
              when (secCfg.sectionId) {
                DashboardSection.QUICK_SHORTCUTS.id -> if (quickShortcuts.isNotEmpty() && resolved.componentOverride("home", "home_quick_shortcuts")?.visible != false) {
                  item(key = "sec_quick") {
                    DashboardToolSection(
                      title = secCfg.customTitle ?: "Quick Shortcuts",
                      tools = quickShortcuts,
                      secCfg = secCfg,
                      dashMode = dash.layoutMode,
                      onOpenTool = onOpenTool,
                      onToggleCollapse = { vm.pc.toggleSectionCollapsed(secCfg.sectionId) },
                    )
                  }
                }
                DashboardSection.FAVOURITES.id -> if (resolved.componentOverride("home", "home_favourites")?.visible != false) {
                  item(key = "sec_fav") {
                    if (favourites.isNotEmpty()) {
                      DashboardToolSection(
                        title = secCfg.customTitle ?: "Favourite Tools",
                        tools = favourites,
                        secCfg = secCfg,
                        dashMode = dash.layoutMode,
                        onOpenTool = onOpenTool,
                        onToggleCollapse = { vm.pc.toggleSectionCollapsed(secCfg.sectionId) },
                      )
                    } else {
                      OmniEmptyState(
                        icon = Icons.Outlined.StarBorder,
                        title = "No Favourites Pinned",
                        subtitle = "Open any utility and tap the star icon in the top bar to pin it here.",
                      )
                    }
                  }
                }
                DashboardSection.RECENT.id -> if (recents.isNotEmpty() && dash.layoutMode != DashboardLayoutMode.MINIMAL_SHORTCUTS) {
                  item(key = "sec_recent") {
                    DashboardToolSection(
                      title = secCfg.customTitle ?: "Recently Used",
                      tools = recents,
                      secCfg = secCfg,
                      dashMode = dash.layoutMode,
                      onOpenTool = onOpenTool,
                      onToggleCollapse = { vm.pc.toggleSectionCollapsed(secCfg.sectionId) },
                    )
                  }
                }
                DashboardSection.FREQUENT.id -> if (frequent.isNotEmpty() && dash.layoutMode != DashboardLayoutMode.MINIMAL_SHORTCUTS) {
                  item(key = "sec_freq") {
                    DashboardToolSection(
                      title = secCfg.customTitle ?: "Frequently Used",
                      tools = frequent,
                      secCfg = secCfg,
                      dashMode = dash.layoutMode,
                      onOpenTool = onOpenTool,
                      onToggleCollapse = { vm.pc.toggleSectionCollapsed(secCfg.sectionId) },
                    )
                  }
                }
                "collections" -> if (resolved.componentOverride("home", "home_collections")?.visible != false) {
                  val pinnedCols = dash.collections.filter { col ->
                    col.pinnedToDashboard || (activeWs != null && col.id in activeWs.collectionIds)
                  }
                  pinnedCols.forEach { col ->
                    val colTools = col.toolIds.mapNotNull { toolById[it] }
                    if (colTools.isNotEmpty()) {
                      item(key = "col_${col.id}") {
                        DashboardToolSection(
                          title = col.name,
                          tools = colTools,
                          secCfg = secCfg.copy(layoutStyle = col.layoutStyle),
                          dashMode = dash.layoutMode,
                          onOpenTool = onOpenTool,
                          onToggleCollapse = null,
                        )
                      }
                    }
                  }
                }
                DashboardSection.SUGGESTED.id -> if (suggested.isNotEmpty() && dash.layoutMode != DashboardLayoutMode.MINIMAL_SHORTCUTS) {
                  item(key = "sec_sugg") {
                    DashboardToolSection(
                      title = secCfg.customTitle ?: "Suggested Tools",
                      tools = suggested,
                      secCfg = secCfg,
                      dashMode = dash.layoutMode,
                      onOpenTool = onOpenTool,
                      onToggleCollapse = { vm.pc.toggleSectionCollapsed(secCfg.sectionId) },
                    )
                  }
                }
                DashboardSection.CATEGORIES.id -> {
                  item(key = "sec_cat_hdr") {
                    OmniSectionHeader(
                      title = secCfg.customTitle ?: "Tool Categories",
                      subtitle = "${categories.size} categories • ${visibleTools.size} active tools • ${dash.layoutMode.label}",
                      action = {
                        TextButton(onClick = onOpenDashboardBuilder) { Text("Builder") }
                      },
                    )
                  }
                  if (!secCfg.collapsed) {
                    if (categories.isEmpty()) {
                      item(key = "sec_cat_empty") {
                        OmniEmptyState(
                          icon = Icons.Default.Build,
                          title = "All Categories Hidden",
                          subtitle = "Your dashboard layout currently hides every category.",
                          actionLabel = "Restore Default Layout",
                          onAction = { vm.restoreDefaultLayout() },
                        )
                      }
                    } else if (columns == 1) {
                      items(categories, key = { "cat_list_${it.id}" }) { cat ->
                        val count = visibleTools.count { it.category == cat }
                        OmniCard(
                          onClick = { onOpenCategory(cat.id) },
                          modifier = Modifier.fillMaxWidth().testTag("category_card_${cat.id}"),
                          padding = if (dash.layoutMode == DashboardLayoutMode.COMPACT_LIST) 10.dp else 14.dp,
                        ) {
                          Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                            OmniIconFrame(icon = cat.icon, contentDescription = cat.title, size = if (dash.layoutMode == DashboardLayoutMode.LARGE_CARDS) 48.dp else 38.dp)
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                              Text(cat.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                              if (dash.layoutMode != DashboardLayoutMode.COMPACT_LIST) {
                                Text(cat.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
                              }
                            }
                            Text("$count", style = OmniTextStyles.tabularTitle(MaterialTheme.typography.labelLarge), color = MaterialTheme.colorScheme.primary)
                          }
                        }
                      }
                    } else {
                      val chunked = categories.chunked(columns)
                      items(chunked.size, key = { "cat_row_$it" }) { rowIdx ->
                        Row(
                          modifier = Modifier.fillMaxWidth(),
                          horizontalArrangement = Arrangement.spacedBy(densityCfg.gridSpacingDp.dp),
                        ) {
                          chunked[rowIdx].forEach { cat ->
                            val count = visibleTools.count { it.category == cat }
                            val isCompact = prefs.dashboardGridCompact || dash.layoutMode == DashboardLayoutMode.GRID_3 || dash.layoutMode == DashboardLayoutMode.GRID_4
                            val isBentoLead = dash.layoutMode == DashboardLayoutMode.BENTO && rowIdx == 0 && cat == chunked[rowIdx].first()
                            OmniCard(
                              onClick = { onOpenCategory(cat.id) },
                              modifier = Modifier
                                .weight(if (isBentoLead) 1.35f else 1f)
                                .testTag("category_card_${cat.id}"),
                              padding = if (isCompact) 10.dp else 14.dp,
                            ) {
                              OmniIconFrame(icon = cat.icon, contentDescription = cat.title)
                              Spacer(Modifier.height(if (isCompact) 6.dp else 10.dp))
                              Text(cat.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                              if (!isCompact) {
                                Text(cat.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                Spacer(Modifier.height(6.dp))
                              } else {
                                Spacer(Modifier.height(4.dp))
                              }
                              Text("$count tools", style = OmniTextStyles.tabularBody(MaterialTheme.typography.labelSmall), color = MaterialTheme.colorScheme.primary)
                            }
                          }
                          repeat(columns - chunked[rowIdx].size) {
                            Spacer(Modifier.weight(1f))
                          }
                        }
                      }
                    }
                  }
                }
              }
            }
          }
        }
      }
    }
  }

  if (showHomeInspector) {
    ComponentInspectorSheet(
      screenId = "home",
      screenTitle = "Home Dashboard",
      vm = vm,
      onDismiss = { showHomeInspector = false },
      onOpenDashboardBuilder = onOpenDashboardBuilder,
    )
  }

  if (showWorkspaceSwitcher) {
    WorkspaceQuickSwitcherSheet(
      vm = vm,
      onDismiss = { showWorkspaceSwitcher = false },
      onOpenWorkspaceManager = onOpenWorkspaces,
    )
  }
}

@Composable
private fun DashboardToolSection(
  title: String,
  tools: List<ToolDefinition>,
  secCfg: DashboardSectionConfig,
  dashMode: DashboardLayoutMode,
  onOpenTool: (String) -> Unit,
  onToggleCollapse: (() -> Unit)?,
) {
  val isLarge = secCfg.size == ComponentSize.LARGE || dashMode == DashboardLayoutMode.LARGE_CARDS
  val isSmall = secCfg.size == ComponentSize.SMALL || dashMode == DashboardLayoutMode.COMPACT_LIST
  val cardWidth = when {
    isLarge -> 208.dp
    isSmall -> 144.dp
    else -> 172.dp
  }
  Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
    OmniSectionHeader(
      title = title,
      action = if (onToggleCollapse != null) {
        {
          IconButton(onClick = onToggleCollapse, modifier = Modifier.size(32.dp)) {
            Icon(
              if (secCfg.collapsed) Icons.Default.ExpandMore else Icons.Default.ExpandLess,
              contentDescription = if (secCfg.collapsed) "Expand $title" else "Collapse $title",
            )
          }
        }
      } else null,
    )
    AnimatedVisibility(visible = !secCfg.collapsed) {
      when (secCfg.layoutStyle) {
        DashboardSectionLayout.LIST -> {
          Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            tools.take(6).forEach { tool ->
              OmniCard(
                onClick = { onOpenTool(tool.id) },
                modifier = Modifier.fillMaxWidth().testTag("tool_card_${tool.id}"),
                padding = if (isSmall) 10.dp else 12.dp,
              ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                  OmniIconFrame(icon = tool.icon, contentDescription = tool.title, toolId = tool.id, size = 34.dp)
                  Spacer(Modifier.width(10.dp))
                  Column(modifier = Modifier.weight(1f)) {
                    Text(tool.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    if (!isSmall) {
                      Text(tool.shortDescription, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                  }
                }
              }
            }
          }
        }
        DashboardSectionLayout.GRID -> {
          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            tools.take(8).chunked(2).forEach { pair ->
              Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                pair.forEach { tool ->
                  OmniCard(
                    onClick = { onOpenTool(tool.id) },
                    modifier = Modifier.weight(1f).testTag("tool_card_${tool.id}"),
                    padding = 10.dp,
                  ) {
                    OmniIconFrame(icon = tool.icon, contentDescription = tool.title, toolId = tool.id, size = 34.dp)
                    Spacer(Modifier.height(6.dp))
                    Text(tool.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                  }
                }
                if (pair.size == 1) Spacer(Modifier.weight(1f))
              }
            }
          }
        }
        DashboardSectionLayout.HORIZONTAL_STRIP -> {
          LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            items(tools, key = { "${title}_${it.id}" }) { tool ->
              OmniCard(
                onClick = { onOpenTool(tool.id) },
                modifier = Modifier.width(cardWidth).testTag("tool_card_${tool.id}"),
                padding = if (isSmall) 10.dp else 12.dp,
              ) {
                OmniIconFrame(icon = tool.icon, contentDescription = tool.title, toolId = tool.id, size = if (isLarge) 42.dp else 36.dp)
                Spacer(Modifier.height(8.dp))
                Text(tool.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                if (!isSmall) {
                  Spacer(Modifier.height(2.dp))
                  Text(tool.category.title, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                }
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun DashboardMetricBento(
  value: String,
  label: String,
  modifier: Modifier = Modifier,
  onClick: () -> Unit,
) {
  OmniCard(
    onClick = onClick,
    modifier = modifier,
    padding = 12.dp,
  ) {
    Text(
      text = value,
      style = OmniTextStyles.tabularTitle(MaterialTheme.typography.titleMedium),
      color = MaterialTheme.colorScheme.primary,
      maxLines = 1,
    )
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
  }
}

@Composable
fun CategoryToolsScreen(
  vm: MainViewModel,
  category: ToolCategory,
  onOpenTool: (String) -> Unit,
) {
  val prefs by vm.prefs.collectAsStateWithLifecycle()
  val tools = remember(category, prefs.hiddenToolIds) {
    ToolRegistry.tools.filter { it.category == category && it.id !in prefs.hiddenToolIds }
  }

  LazyColumn(
    modifier = Modifier.fillMaxSize(),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    if (tools.isEmpty()) {
      item {
        OmniEmptyState(
          icon = category.icon,
          title = "No Active Tools in ${category.title}",
          subtitle = "Tools in this category are currently hidden in your dashboard settings.",
          actionLabel = "Restore Defaults",
          onAction = { vm.restoreDefaultLayout() },
        )
      }
    } else {
      items(tools, key = { it.id }) { tool ->
        val isFav = tool.id in prefs.favouriteIds
        ToolListRowCard(
          tool = tool,
          highlightQuery = "",
          isFav = isFav,
          onClick = { onOpenTool(tool.id) },
          onToggleFav = { vm.toggleFavourite(tool.id) },
        )
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SearchToolsScreen(
  vm: MainViewModel,
  onOpenTool: (String) -> Unit,
) {
  val prefs by vm.prefs.collectAsStateWithLifecycle()
  var query by remember { mutableStateOf("") }
  var selectedCategoryId by remember { mutableStateOf<String?>(null) }

  val quickSuggestions = remember { listOf("percentage", "pdf", "base64", "emi", "qr", "compass", "json") }

  val results = remember(query, selectedCategoryId, prefs.hiddenToolIds, prefs.hiddenCategoryIds) {
    ToolRegistry.search(query, prefs.hiddenToolIds, prefs.hiddenCategoryIds).filter {
      selectedCategoryId == null || it.category.id == selectedCategoryId
    }
  }

  LazyColumn(
    modifier = Modifier.fillMaxSize().testTag("search_results_list"),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    item {
      OutlinedTextField(
        value = query,
        onValueChange = { query = it },
        label = { Text("Search tools, formulas, aliases (e.g., %, base64, pdf)...") },
        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
        trailingIcon = {
          if (query.isNotEmpty()) {
            IconButton(onClick = { query = "" }) {
              Icon(Icons.Default.Close, contentDescription = "Clear search")
            }
          }
        },
        singleLine = true,
        modifier = Modifier.fillMaxWidth().testTag("search_tools_input"),
      )
    }

    item {
      LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        item {
          FilterChip(
            selected = selectedCategoryId == null,
            onClick = { selectedCategoryId = null },
            label = { Text("All") },
          )
        }
        items(ToolCategory.entries) { cat ->
          FilterChip(
            selected = selectedCategoryId == cat.id,
            onClick = { selectedCategoryId = if (selectedCategoryId == cat.id) null else cat.id },
            label = { Text(cat.title) },
          )
        }
      }
    }

    if (query.isBlank()) {
      item {
        OmniCard {
          Text("Quick Search Suggestions", style = MaterialTheme.typography.labelLarge)
          Spacer(Modifier.height(6.dp))
          FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            quickSuggestions.forEach { term ->
              FilterChip(selected = false, onClick = { query = term }, label = { Text(term) })
            }
          }
          if (prefs.searchHistory.isNotEmpty()) {
            Spacer(Modifier.height(10.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
              Text("Recent Searches", style = MaterialTheme.typography.labelLarge)
              TextButton(onClick = { vm.clearSearchHistory() }) { Text("Clear") }
            }
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
              prefs.searchHistory.forEach { term ->
                FilterChip(selected = false, onClick = { query = term }, label = { Text(term) })
              }
            }
          }
        }
      }
    }

    item {
      Text(
        text = "${results.size} matching utilities",
        style = OmniTextStyles.tabularBody(MaterialTheme.typography.labelMedium),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }

    if (results.isEmpty()) {
      item {
        OmniEmptyState(
          icon = Icons.Default.SearchOff,
          title = "No Matching Tools Found",
          subtitle = "Try clearing filters or searching by alias like %, base64, pdf, rgb, or emi.",
          actionLabel = "Reset Search",
          onAction = {
            query = ""
            selectedCategoryId = null
          },
        )
      }
    } else {
      items(results, key = { it.id }) { tool ->
        val isFav = tool.id in prefs.favouriteIds
        ToolListRowCard(
          tool = tool,
          highlightQuery = query,
          isFav = isFav,
          onClick = {
            if (query.isNotBlank()) vm.addSearchHistory(query)
            onOpenTool(tool.id)
          },
          onToggleFav = { vm.toggleFavourite(tool.id) },
        )
      }
    }
  }
}

@Composable
private fun highlightMatch(text: String, query: String, highlightColor: Color): AnnotatedString {
  val trimmed = query.trim()
  if (trimmed.isEmpty()) return AnnotatedString(text)
  return buildAnnotatedString {
    append(text)
    val idx = text.indexOf(trimmed, ignoreCase = true)
    if (idx >= 0) {
      addStyle(
        style = SpanStyle(color = highlightColor, fontWeight = FontWeight.ExtraBold),
        start = idx,
        end = (idx + trimmed.length).coerceAtMost(text.length),
      )
    }
  }
}

@Composable
private fun ToolListRowCard(
  tool: ToolDefinition,
  highlightQuery: String,
  isFav: Boolean,
  onClick: () -> Unit,
  onToggleFav: () -> Unit,
) {
  val feedback = rememberOmniFeedback()
  val cs = MaterialTheme.colorScheme
  OmniCard(
    onClick = onClick,
    modifier = Modifier.testTag("tool_row_${tool.id}"),
    padding = 12.dp,
  ) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
      OmniIconFrame(icon = tool.icon, contentDescription = tool.title, toolId = tool.id)
      Spacer(Modifier.width(12.dp))
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = highlightMatch(tool.title, highlightQuery, cs.primary),
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold,
        )
        Text(
          text = highlightMatch(tool.shortDescription, highlightQuery, cs.primary),
          style = MaterialTheme.typography.bodySmall,
          color = cs.onSurfaceVariant,
        )
      }
      IconButton(
        onClick = {
          feedback.performSuccess()
          onToggleFav()
        },
      ) {
        Icon(
          if (isFav) Icons.Filled.Star else Icons.Outlined.StarBorder,
          contentDescription = if (isFav) "Unfavourite" else "Favourite",
          tint = if (isFav) cs.primary else cs.onSurfaceVariant,
        )
      }
    }
  }
}
