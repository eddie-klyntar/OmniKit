package com.example.features

import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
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
      OmniToolScaffold(title = "Appearance & Playground", onBack = { navController.popBackStack() }) { pad ->
        Box(Modifier.fillMaxSize().padding(pad).navigationBarsPadding()) {
          AppearancePlaygroundScreen(
            vm = vm,
            onOpenStyles = { navController.navigate("styles") },
            onOpenThemes = { navController.navigate("themes") },
            onOpenDashboardCustomize = { navController.navigate("customize_dashboard") },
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
      OmniToolScaffold(title = "Colour Themes (${ColorThemeRegistry.themes.size})", onBack = { navController.popBackStack() }) { pad ->
        Box(Modifier.fillMaxSize().padding(pad).navigationBarsPadding()) {
          ColorThemeGalleryScreen(vm = vm)
        }
      }
    }

    composable("customize_dashboard") {
      OmniToolScaffold(title = "Customize Dashboard", onBack = { navController.popBackStack() }) { pad ->
        Box(Modifier.fillMaxSize().padding(pad).navigationBarsPadding()) {
          DashboardCustomizeScreen(vm = vm)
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
      OmniToolScaffold(
        title = def?.title ?: "OmniKit Tool",
        onBack = { navController.popBackStack() },
        isFavourite = isFav,
        onToggleFavourite = { vm.toggleFavourite(toolId) },
      ) { pad ->
        Box(Modifier.fillMaxSize().padding(pad).navigationBarsPadding()) {
          RenderToolScreen(toolId = toolId, vm = vm)
        }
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
) {
  val prefs by vm.prefs.collectAsStateWithLifecycle()
  val style = LocalStyleTokens.current
  val currentTheme = ColorThemeRegistry.findById(prefs.appearance.themeId)

  val visibleTools = remember(prefs.hiddenToolIds, prefs.hiddenCategoryIds) {
    ToolRegistry.tools.filter { it.id !in prefs.hiddenToolIds && it.category.id !in prefs.hiddenCategoryIds }
  }
  val toolById = remember(visibleTools) { visibleTools.associateBy { it.id } }

  val quickShortcuts = prefs.quickShortcutIds.mapNotNull { toolById[it] }
  val favourites = prefs.favouriteIds.mapNotNull { toolById[it] }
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
  val categories = remember(prefs.categoryOrder, prefs.hiddenCategoryIds) {
    val ordered = prefs.categoryOrder.mapNotNull { id -> ToolCategory.entries.firstOrNull { it.id == id } } +
      ToolCategory.entries.filter { it.id !in prefs.categoryOrder }
    ordered.filter { it.id !in prefs.hiddenCategoryIds }
  }

  OmniScreenBackground {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
      val useNavRail = maxWidth >= 840.dp
      val columns = when {
        maxWidth >= 1000.dp -> if (prefs.dashboardGridCompact) 4 else 3
        maxWidth >= 700.dp -> if (prefs.dashboardGridCompact) 3 else 2
        else -> if (prefs.dashboardGridCompact) 3 else 2
      }

      Row(modifier = Modifier.fillMaxSize()) {
        if (useNavRail) {
          NavigationRail(
            modifier = Modifier.fillMaxHeight(),
            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = if (style.surfaceAlpha < 1f) 0.85f else 1f),
          ) {
            Spacer(Modifier.height(12.dp))
            NavigationRailItem(selected = true, onClick = {}, icon = { Icon(Icons.Default.Home, contentDescription = "Home") }, label = { Text("Kit") })
            NavigationRailItem(selected = false, onClick = onOpenSearch, icon = { Icon(Icons.Default.Search, contentDescription = "Search") }, label = { Text("Search") })
            NavigationRailItem(selected = false, onClick = onOpenAppearance, icon = { Icon(Icons.Default.Palette, contentDescription = "Appearance") }, label = { Text("Design") })
            NavigationRailItem(selected = false, onClick = onOpenSettings, icon = { Icon(Icons.Default.Settings, contentDescription = "Settings") }, label = { Text("Settings") })
            NavigationRailItem(selected = false, onClick = onOpenAbout, icon = { Icon(Icons.Default.Info, contentDescription = "About") }, label = { Text("About") })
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
        ) { pad ->
          LazyColumn(
            modifier = Modifier
              .fillMaxSize()
              .padding(pad)
              .navigationBarsPadding(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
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

            item(key = "home_search_card") {
              OmniCard(
                onClick = onOpenSearch,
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
                  value = "${InterfaceStyleRegistry.styles.size}×${ColorThemeRegistry.themes.size}",
                  label = "Style Engine",
                  modifier = Modifier.weight(1f),
                  onClick = onOpenAppearance,
                )
              }
            }

            item(key = "home_style_theme_card") {
              OmniCard(accentColor = MaterialTheme.colorScheme.tertiary) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                  Column(modifier = Modifier.weight(1f)) {
                    Text("Style × Theme", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                    Text("${style.name} • ${currentTheme.name}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                    Text(
                      "${style.motionPersonality.label} • ${prefs.appearance.animationIntensity.label}",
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

            prefs.dashboardSectionOrder.forEach { secId ->
              when (secId) {
                DashboardSection.QUICK_SHORTCUTS.id -> if (quickShortcuts.isNotEmpty()) {
                  item(key = "sec_quick") {
                    HorizontalToolStrip("Quick Shortcuts", quickShortcuts, onOpenTool)
                  }
                }
                DashboardSection.FAVOURITES.id -> {
                  item(key = "sec_fav") {
                    if (favourites.isNotEmpty()) {
                      HorizontalToolStrip("Favourite Tools", favourites, onOpenTool)
                    } else {
                      OmniEmptyState(
                        icon = Icons.Outlined.StarBorder,
                        title = "No Favourites Pinned",
                        subtitle = "Open any utility and tap the star icon in the top bar to pin it here.",
                      )
                    }
                  }
                }
                DashboardSection.RECENT.id -> if (recents.isNotEmpty()) {
                  item(key = "sec_recent") {
                    HorizontalToolStrip("Recently Used", recents, onOpenTool)
                  }
                }
                DashboardSection.FREQUENT.id -> if (frequent.isNotEmpty()) {
                  item(key = "sec_freq") {
                    HorizontalToolStrip("Frequently Used", frequent, onOpenTool)
                  }
                }
                DashboardSection.SUGGESTED.id -> if (suggested.isNotEmpty()) {
                  item(key = "sec_sugg") {
                    HorizontalToolStrip("Suggested Tools", suggested, onOpenTool)
                  }
                }
                DashboardSection.CATEGORIES.id -> {
                  item(key = "sec_cat_hdr") {
                    OmniSectionHeader(
                      title = "Tool Categories",
                      subtitle = "${categories.size} categories • ${visibleTools.size} active tools",
                      action = {
                        TextButton(onClick = onOpenAppearance) { Text("Customize") }
                      },
                    )
                  }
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
                  } else {
                    val chunked = categories.chunked(columns)
                    items(chunked.size, key = { "cat_row_$it" }) { rowIdx ->
                      Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                      ) {
                        chunked[rowIdx].forEach { cat ->
                          val count = visibleTools.count { it.category == cat }
                          OmniCard(
                            onClick = { onOpenCategory(cat.id) },
                            modifier = Modifier.weight(1f).testTag("category_card_${cat.id}"),
                          ) {
                            OmniIconFrame(icon = cat.icon, contentDescription = cat.title)
                            Spacer(Modifier.height(10.dp))
                            Text(cat.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            if (!prefs.dashboardGridCompact) {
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
private fun HorizontalToolStrip(
  title: String,
  tools: List<ToolDefinition>,
  onOpenTool: (String) -> Unit,
) {
  Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
    OmniSectionHeader(title)
    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
      items(tools, key = { "${title}_${it.id}" }) { tool ->
        OmniCard(
          onClick = { onOpenTool(tool.id) },
          modifier = Modifier.width(172.dp).testTag("tool_card_${tool.id}"),
          padding = 12.dp,
        ) {
          OmniIconFrame(icon = tool.icon, contentDescription = tool.title, size = 36.dp)
          Spacer(Modifier.height(8.dp))
          Text(tool.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis)
          Spacer(Modifier.height(2.dp))
          Text(tool.category.title, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
        }
      }
    }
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
      OmniIconFrame(icon = tool.icon, contentDescription = tool.title)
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
