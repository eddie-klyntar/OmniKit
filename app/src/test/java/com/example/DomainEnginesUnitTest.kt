package com.example

import androidx.compose.ui.graphics.Color
import com.example.core.catalog.ToolRegistry
import com.example.core.design.ColorThemeRegistry
import com.example.core.design.InterfaceStyleRegistry
import com.example.domain.CalculatorEngine
import com.example.domain.ColorEngine
import com.example.domain.DocumentEngine
import com.example.domain.DocumentRecord
import com.example.domain.DuplicateMatchKind
import com.example.domain.EncodingAlgorithm
import com.example.domain.EncodingEngine
import com.example.domain.FormatterEngine
import com.example.domain.HashAlgorithm
import com.example.domain.LoremIpsumDataset
import com.example.domain.MathStatsFinanceEngine
import com.example.domain.MathStatsFinanceEngine.PercentageMode
import com.example.domain.ProductUnit
import com.example.domain.RandomEngine
import com.example.domain.SecurityHashEngine
import com.example.domain.TextCaseMode
import com.example.domain.TextEngine
import com.example.domain.TextReverseMode
import com.example.domain.UnicodeTextStyle
import com.example.domain.UnitCategory
import com.example.domain.UnitConverterEngine
import com.example.domain.UnitPriceComparatorEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.Random

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class DomainEnginesUnitTest {
  @Test
  fun catalogAndAppearanceCountsMeetSpec() {
    assertTrue("Expected at least 102 tools, got ${ToolRegistry.tools.size}", ToolRegistry.tools.size >= 102)
    assertEquals(ToolRegistry.tools.size, ToolRegistry.tools.map { it.id }.distinct().size)
    assertTrue("Expected at least 50 interface styles", InterfaceStyleRegistry.styles.size >= 50)
    assertEquals(InterfaceStyleRegistry.styles.size, InterfaceStyleRegistry.styles.map { it.id }.distinct().size)
    assertTrue("Expected at least 30 colour themes", ColorThemeRegistry.themes.size >= 30)
    val oled = ColorThemeRegistry.findById("pure_oled_black")
    assertTrue(oled.isOled)
    assertEquals(Color.Black, oled.darkScheme.background)
    assertEquals(Color.Black, oled.darkScheme.surface)
    assertTrue("Expected >= 55 Lorem Ipsum languages", LoremIpsumDataset.languages.size >= 55)
  }

  @Test
  fun calculatorPrecedenceAndScientific() {
    assertEquals(14.0, CalculatorEngine.evaluate("2 + 3 * 4").getOrThrow().numericValue, 1e-9)
    assertEquals(20.0, CalculatorEngine.evaluate("(2 + 3) * 4").getOrThrow().numericValue, 1e-9)
    assertEquals(0.5, CalculatorEngine.evaluate("sin(30)", useDegrees = true).getOrThrow().numericValue, 1e-9)
    assertEquals(120.0, CalculatorEngine.evaluate("5!").getOrThrow().numericValue, 1e-9)
    assertEquals("0.3", CalculatorEngine.evaluate("0.1 + 0.2").getOrThrow().formatted)
    assertTrue(CalculatorEngine.evaluate("10 / 0").isFailure)
  }

  @Test
  fun unitConverterAndUnitPriceComparator() {
    assertEquals(UnitCategory.entries.size, UnitConverterEngine.unitsByCategory.size)
    val tempUnits = UnitConverterEngine.unitsByCategory.getValue(UnitCategory.TEMPERATURE)
    val c = tempUnits.first { it.id == "c" }
    val f = tempUnits.first { it.id == "f" }
    assertEquals(212.0, UnitConverterEngine.convert(100.0, c, f), 1e-6)
    assertEquals(0.0, UnitConverterEngine.convert(32.0, f, c), 1e-6)

    // Compare 500g @ 2.00 USD (rate 80) = 160 INR -> 32 INR / 100g vs 1kg @ 250 INR -> 25 INR / 100g
    val cmp = UnitPriceComparatorEngine.compare(
      qtyA = 500.0, unitA = ProductUnit.GRAM, priceA = 2.0, rateAtoTarget = 80.0,
      qtyB = 1.0, unitB = ProductUnit.KILOGRAM, priceB = 250.0, rateBtoTarget = 1.0,
    )
    assertTrue(cmp.compatible)
    assertEquals(32.0, cmp.pricePerNormA, 1e-6)
    assertEquals(25.0, cmp.pricePerNormB, 1e-6)
    assertEquals("Product B", cmp.cheapestLabel)

    val bad = UnitPriceComparatorEngine.compare(1.0, ProductUnit.KILOGRAM, 10.0, 1.0, 1.0, ProductUnit.LITRE, 10.0, 1.0)
    assertFalse(bad.compatible)
  }

  @Test
  fun percentageDiscountTipAgeFinanceStats() {
    assertEquals(30.0, MathStatsFinanceEngine.calculatePercentage(PercentageMode.X_PERCENT_OF_Y, 15.0, 200.0).getOrThrow().result, 1e-6)
    assertEquals(25.0, MathStatsFinanceEngine.calculatePercentage(PercentageMode.X_IS_WHAT_PERCENT_OF_Y, 50.0, 200.0).getOrThrow().result, 1e-6)
    assertEquals(100.0, MathStatsFinanceEngine.calculatePercentage(PercentageMode.ORIGINAL_BEFORE_INCREASE, 20.0, 120.0).getOrThrow().result, 1e-6)
    assertEquals(100.0, MathStatsFinanceEngine.calculatePercentage(PercentageMode.ORIGINAL_BEFORE_DECREASE, 20.0, 80.0).getOrThrow().result, 1e-6)

    val disc = MathStatsFinanceEngine.calculateDiscount(1000.0, listOf(20.0, 10.0), couponFlat = 20.0)
    assertEquals(700.0, disc.finalPrice, 1e-6)

    val age = MathStatsFinanceEngine.calculateAge(LocalDate.of(2000, 2, 29), LocalDate.of(2025, 3, 1)).getOrThrow()
    assertEquals(25, age.years)

    val diff = MathStatsFinanceEngine.calculateDateDifference(
      LocalDateTime.of(2026, 1, 1, 0, 0),
      LocalDateTime.of(2026, 1, 8, 0, 0),
      inclusive = false,
    )
    assertEquals(7L, diff.totalDays)
    assertEquals(1L, diff.weeks)

    val zeroInterestLoan = MathStatsFinanceEngine.calculateReducingBalanceLoan(12000.0, 0.0, 12)
    assertEquals(1000.0, zeroInterestLoan.emi, 1e-4)

    val compound = MathStatsFinanceEngine.calculateInterest(1000.0, 10.0, 2, isCompound = true, compoundsPerYear = 1)
    assertEquals(1210.0, compound.finalAmount, 0.05)

    val tax = MathStatsFinanceEngine.calculateTax(118.0, isTaxInclusive = true, components = listOf("CGST" to 9.0, "SGST" to 9.0))
    assertEquals(100.0, tax.netAmount, 1e-6)
    assertEquals(18.0, tax.taxAmount, 1e-6)

    val stats = MathStatsFinanceEngine.calculateStatistics(listOf(2.0, 4.0, 4.0, 4.0, 5.0, 5.0, 7.0, 9.0)).getOrThrow()
    assertEquals(5.0, stats.mean, 1e-6)
    assertEquals(2.0, stats.popStdDev, 1e-6)
  }

  @Test
  fun textAndEncodingEnginesWorkAccurately() {
    val styled = TextEngine.applyUnicodeStyle("OmniKit", UnicodeTextStyle.BOLD)
    assertTrue(styled.isNotEmpty() && styled != "OmniKit")
    assertEquals("omni_kit_tools", TextEngine.convertCase("OmniKit Tools", TextCaseMode.SNAKE))
    assertEquals("omniKitTools", TextEngine.convertCase("omni_kit_tools", TextCaseMode.CAMEL))

    // Emoji grapheme safety check
    val rev = TextEngine.reverseText("Hi 👋", TextReverseMode.ENTIRE)
    assertEquals("👋 iH", rev)

    val roundTripAlgos = listOf(
      EncodingAlgorithm.BASE64 to "",
      EncodingAlgorithm.BASE64_URL to "",
      EncodingAlgorithm.BASE32 to "",
      EncodingAlgorithm.BASE58 to "",
      EncodingAlgorithm.HEXADECIMAL to "",
      EncodingAlgorithm.BINARY to "",
      EncodingAlgorithm.OCTAL to "",
      EncodingAlgorithm.CAESAR to "7",
      EncodingAlgorithm.VIGENERE to "OMNI",
      EncodingAlgorithm.RAIL_FENCE to "3",
      EncodingAlgorithm.ATBASH to "",
      EncodingAlgorithm.ROT13 to "",
      EncodingAlgorithm.ROT47 to "",
    )
    for ((algo, key) in roundTripAlgos) {
      val sample = "OmniKit 2026!"
      val enc = EncodingEngine.encode(algo, sample, key).getOrThrow()
      val dec = EncodingEngine.decode(algo, enc, key).getOrThrow()
      assertEquals("Failed round-trip for ${algo.name}", sample, dec)
    }
  }

  @Test
  fun hashesBiasedRandomColorAndDuplicateDocuments() {
    assertEquals(
      "ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad",
      SecurityHashEngine.hashText("abc", HashAlgorithm.SHA256),
    )
    assertEquals("900150983cd24fb0d6963f7d28e17f72", SecurityHashEngine.hashText("abc", HashAlgorithm.MD5))
    assertEquals("352441c2", SecurityHashEngine.hashText("abc", HashAlgorithm.CRC32))

    // Verify biased coin (90% Heads) skews significantly toward Heads
    val rng = Random(42L)
    var heads = 0
    repeat(1000) {
      if (RandomEngine.flipCoin(0.90, rng) == RandomEngine.CoinSide.HEADS) heads++
    }
    assertTrue("Expected biased coin >= 840 heads, got $heads", heads >= 840)

    // Verify biased dice favors face 6 when given heavy weight
    var sixes = 0
    repeat(1000) {
      if (RandomEngine.rollWeightedDie(listOf(1.0, 1.0, 1.0, 1.0, 1.0, 20.0), rng) == 6) sixes++
    }
    assertTrue("Expected loaded sixes > 650, got $sixes", sixes > 650)

    // WCAG Black vs White is 21:1
    assertEquals(21.0, ColorEngine.contrastRatio(Color.Black, Color.White), 1e-4)

    // Document duplicate detection
    val normSame = "omnikit offline privacy utility suite contract terms"
    val d1 = DocumentRecord("u1", "a.pdf", 100, "PDF", "hash1", normSame, "th1", DocumentEngine.wordShingles(normSame), true)
    val d2 = DocumentRecord("u2", "b.pdf", 100, "PDF", "hash1", normSame, "th1", DocumentEngine.wordShingles(normSame), true)
    val d3 = DocumentRecord("u3", "c.docx", 90, "DOCX", "hash2", normSame, "th1", DocumentEngine.wordShingles(normSame), true)
    val groups = DocumentEngine.findWholeDocumentDuplicates(listOf(d1, d2, d3), 80)
    assertTrue(groups.any { it.kind == DuplicateMatchKind.EXACT_BINARY && it.documents.size == 2 })
    assertTrue(groups.any { it.kind == DuplicateMatchKind.IDENTICAL_CONTENT && it.documents.size == 3 })

    // Formatters
    val csvJson = FormatterEngine.csvToJson("k,v\na,1\nb,2").getOrThrow()
    assertTrue(csvJson.contains("\"k\": \"a\""))
    val xmlJson = FormatterEngine.xmlToJson("<root><n>42</n></root>").getOrThrow()
    assertTrue(xmlJson.contains("\"n\": \"42\""))
  }

  @Test
  fun aboutInformationCentreAndBrandIdentityAreConsistent() {
    assertEquals("OmniKit", com.example.features.OmniBrandIdentity.APP_NAME)
    assertEquals("Everything you need. All in one kit.", com.example.features.OmniBrandIdentity.TAGLINE)
    assertEquals("cuntfucker", com.example.features.OmniBrandIdentity.CREATOR_NAME)

    val departments = com.example.features.FeatureDepartmentRegistry.departments()
    assertEquals(12, departments.size)
    val departmentTools = departments.flatMap { it.tools }
    assertEquals(ToolRegistry.tools.size, departmentTools.size)
    assertEquals(ToolRegistry.tools.map { it.id }.toSet(), departmentTools.map { it.id }.toSet())

    val contributors = com.example.features.ContributorDirectory.contributors
    assertEquals(25, contributors.size)
    assertEquals(25, contributors.map { it.id }.distinct().size)
    assertTrue(contributors.all { it.name.isNotBlank() && it.role.isNotBlank() && it.initials.isNotBlank() && it.responsibilities.isNotEmpty() })

    assertEquals(8, com.example.features.WhatWeBelieve.principles.size)
    assertTrue(com.example.features.TechStackRegistry.categories.size >= 5)
    assertTrue(com.example.features.LicensesRegistry.entries.isNotEmpty())

    val releases = com.example.features.ChangelogRegistry.releases
    assertEquals(2, releases.size)
    assertEquals("2.1", releases[0].versionName)
    assertEquals("2026-11-28", releases[0].releaseDate)
    assertEquals("1.0", releases[1].versionName)
    assertEquals("2026-11-27", releases[1].releaseDate)
  }

  @Test
  fun motionModesPersonalitiesAndHapticsAreValid() {
    val modes = com.example.core.design.AnimationIntensity.entries
    assertEquals(
      listOf(
        com.example.core.design.AnimationIntensity.FULL,
        com.example.core.design.AnimationIntensity.BALANCED,
        com.example.core.design.AnimationIntensity.REDUCED,
        com.example.core.design.AnimationIntensity.MINIMAL,
      ),
      modes,
    )
    assertEquals(
      com.example.core.design.AnimationIntensity.FULL,
      com.example.core.design.AnimationIntensity.fromSerialized("EXPRESSIVE"),
    )
    assertEquals(
      com.example.core.design.AnimationIntensity.BALANCED,
      com.example.core.design.AnimationIntensity.fromSerialized("unknown_value"),
    )
    assertEquals(3, com.example.core.design.HapticIntensity.entries.size)
    assertTrue(InterfaceStyleRegistry.styles.all { it.motionPersonality.label.isNotBlank() })
  }

  @Test
  fun update1EngineRefinementsAndEdgeCases() {
    // 1. Scientific calculator extensions & domain guards
    assertEquals(kotlin.math.E, CalculatorEngine.evaluate("exp(1)").getOrThrow().numericValue, 1e-9)
    assertEquals(0.0, CalculatorEngine.evaluate("sinh(0)").getOrThrow().numericValue, 1e-9)
    assertEquals(60.0, CalculatorEngine.evaluate("acos(0.5)", useDegrees = true).getOrThrow().numericValue, 1e-9)
    assertEquals(3.0, CalculatorEngine.evaluate("log2(8)").getOrThrow().numericValue, 1e-9)
    assertEquals(3.0, CalculatorEngine.evaluate("cbrt(27)").getOrThrow().numericValue, 1e-9)
    assertTrue(CalculatorEngine.evaluate("acos(2)").isFailure)
    assertTrue(CalculatorEngine.evaluate("tan(90)", useDegrees = true).isFailure)

    // 2. Simple interest with monthly contributions & negative-input clamping
    val simpleWithContrib = MathStatsFinanceEngine.calculateInterest(
      principal = 1000.0,
      annualRatePercent = 12.0,
      years = 1,
      isCompound = false,
      monthlyContribution = 100.0,
    )
    // 1000 + 1200 contributions = 2200; principal interest = 120; deposit interest = 100 * 0.12 * (12*13/2)/12 = 78 -> 2398.0
    assertEquals(2200.0, simpleWithContrib.totalContributions, 1e-6)
    assertEquals(198.0, simpleWithContrib.totalInterest, 1e-6)
    assertEquals(2398.0, simpleWithContrib.finalAmount, 1e-6)
    val clamped = MathStatsFinanceEngine.calculateInterest(-500.0, -5.0, 1, isCompound = false, monthlyContribution = -10.0)
    assertEquals(0.0, clamped.finalAmount, 1e-6)

    // 3. Formatter XXE / blank XML guards & 12h vs 24h timestamp clock formatting
    assertTrue(FormatterEngine.formatXml("   ").isFailure)
    assertTrue(FormatterEngine.xmlToJson("").isFailure)
    val xxeSample = "<!DOCTYPE foo [<!ENTITY xxe SYSTEM \"file:///etc/passwd\">]><root>&xxe;</root>"
    assertTrue(FormatterEngine.formatXml(xxeSample).isFailure)
    assertTrue(FormatterEngine.xmlToJson(xxeSample).isFailure)
    val ts12 = FormatterEngine.fromEpoch(0L, isMillis = false, use24HourClock = false)
    val ts24 = FormatterEngine.fromEpoch(0L, isMillis = false, use24HourClock = true)
    assertTrue(ts12.localFormatted.contains("AM") || ts12.localFormatted.contains("PM"))
    assertFalse(ts24.localFormatted.contains("AM") || ts24.localFormatted.contains("PM"))

    // 4. Text byte encoding & grapheme counting
    val encInfo = TextEngine.inspectByteEncodings("A🚀")
    val utf32 = encInfo.first { it.encoding == "UTF-32BE" }
    val ascii = encInfo.first { it.encoding == "US-ASCII" }
    assertEquals(8, utf32.bytes)
    assertEquals(1, ascii.lossyCharCount)
    assertEquals(4, TextEngine.countGraphemes("Hi 👋"))

    // 5. Multi-product unit price comparison
    val multi = UnitPriceComparatorEngine.compareMultiple(
      listOf(
        UnitPriceComparatorEngine.ProductOffer(1L, "Product A", 500.0, ProductUnit.GRAM, 2.0, 80.0),
        UnitPriceComparatorEngine.ProductOffer(2L, "Product B", 1.0, ProductUnit.KILOGRAM, 250.0, 1.0),
        UnitPriceComparatorEngine.ProductOffer(3L, "Product C", 250.0, ProductUnit.GRAM, 90.0, 1.0),
      ),
    )
    assertTrue(multi.compatible)
    assertEquals("Product B", multi.cheapestName)
    assertEquals(1, multi.items.first { it.offer.name == "Product B" }.rank)
    assertEquals(2, multi.items.first { it.offer.name == "Product A" }.rank)
    assertEquals(3, multi.items.first { it.offer.name == "Product C" }.rank)

    val badMulti = UnitPriceComparatorEngine.compareMultiple(
      listOf(
        UnitPriceComparatorEngine.ProductOffer(1L, "Weight Item", 1.0, ProductUnit.KILOGRAM, 10.0, 1.0),
        UnitPriceComparatorEngine.ProductOffer(2L, "Volume Item", 1.0, ProductUnit.LITRE, 10.0, 1.0),
      ),
    )
    assertFalse(badMulti.compatible)
  }

  @Test
  fun personalizationHierarchyWorkspaceOverridesAndSafetyLocksWork() {
    val global = com.example.core.design.AppearanceConfig(
      styleId = "material_you",
      themeId = "classic_light",
      densityMode = com.example.core.design.DensityMode.COMFORTABLE,
    )
    val customWs = com.example.core.personalization.WorkspaceConfig(
      id = "ws_custom_test",
      name = "Focus",
      description = "Test workspace",
      overrideStyleId = "neo_brutalism",
      overrideThemeId = "cyber_neon",
      overrideDensity = com.example.core.design.DensityMode.COMPACT,
      overrideFontId = "jetbrains_mono",
      overrideMotionPreset = com.example.core.personalization.MotionPresetMode.MINIMAL,
      overrideDashboardLayout = com.example.core.personalization.DashboardLayoutMode.GRID_3,
      overrideNavPresentation = com.example.core.personalization.NavPresentation.COMPACT_PILL_BAR,
    )
    val state = com.example.core.personalization.PersonalizationState(
      activeWorkspaceId = "ws_custom_test",
      workspaces = com.example.core.personalization.PersonalizationState.defaultWorkspaces() + customWs,
      screenOverrides = mapOf(
        "standard_calculator" to com.example.core.personalization.ScreenLayoutConfig(
          screenId = "standard_calculator",
          compactMode = true,
          components = mapOf(
            "calc_precision_bar" to com.example.core.personalization.ComponentOverride(
              componentId = "calc_precision_bar",
              visible = false,
              size = com.example.core.personalization.ComponentSize.SMALL,
            ),
          ),
        ),
      ),
    )

    val resolvedCustom = com.example.core.personalization.PersonalizationResolver.resolve(global, state)
    assertEquals("neo_brutalism", resolvedCustom.effectiveAppearance.styleId)
    assertEquals("cyber_neon", resolvedCustom.effectiveAppearance.themeId)
    assertEquals(com.example.core.design.DensityMode.COMPACT, resolvedCustom.effectiveDensity.globalDensity)
    assertEquals("jetbrains_mono", resolvedCustom.effectiveTypography.globalFontId)
    assertEquals(com.example.core.design.AnimationIntensity.MINIMAL, resolvedCustom.effectiveMotion.intensity)
    assertEquals(com.example.core.personalization.DashboardLayoutMode.GRID_3, resolvedCustom.effectiveDashboard.layoutMode)
    assertEquals(com.example.core.personalization.NavPresentation.COMPACT_PILL_BAR, resolvedCustom.effectiveNavigation.presentation)
    assertFalse(resolvedCustom.isComponentVisible("standard_calculator", "calc_precision_bar"))

    // Default workspace restores global appearance without workspace override pollution
    val resolvedDefault = com.example.core.personalization.PersonalizationResolver.resolve(
      global,
      state.copy(activeWorkspaceId = "ws_default"),
      systemAnimationsDisabled = true,
    )
    assertEquals("material_you", resolvedDefault.effectiveAppearance.styleId)
    assertEquals("classic_light", resolvedDefault.effectiveAppearance.themeId)
    // System reduced motion clamps motion automatically when respectSystemReducedMotion == true
    assertEquals(com.example.core.design.AnimationIntensity.MINIMAL, resolvedDefault.effectiveMotion.intensity)
    assertFalse(resolvedDefault.effectiveMotion.screenTransitionsEnabled)
    assertFalse(resolvedDefault.effectiveMotion.cardEntranceEnabled)

    // Safety locks: essential components must not have canHide = true
    assertFalse(com.example.core.personalization.ComponentRegistry.findComponent("home", "home_search_card")!!.canHide)
    assertFalse(com.example.core.personalization.ComponentRegistry.findComponent("home", "home_categories")!!.canHide)
    assertFalse(com.example.core.personalization.ComponentRegistry.findComponent("standard_calculator", "calc_keypad_grid")!!.canHide)
    assertFalse(com.example.core.personalization.ComponentRegistry.findComponent("word_counter", "tool_input_section")!!.canHide)
  }

  @Test
  fun themeEngineGeneratorsContrastAndConversionWork() {
    for (strategy in com.example.core.personalization.ThemeGenerationStrategy.entries) {
      val gen = com.example.core.personalization.ThemeEngine.generateTheme(
        id = "gen_${strategy.name}",
        name = strategy.label,
        seedColor = Color(0xFF3B5BDB),
        strategy = strategy,
        isOled = strategy == com.example.core.personalization.ThemeGenerationStrategy.MONOCHROMATIC,
      )
      val appTheme = com.example.core.personalization.ThemeEngine.toAppColorTheme(gen)
      assertEquals(gen.id, appTheme.id)
      if (gen.isOled) {
        assertEquals(Color.Black, appTheme.darkScheme.background)
        assertEquals(Color.Black, appTheme.darkScheme.surface)
      }
      val roundTrip = com.example.core.personalization.ThemeEngine.fromAppColorTheme(appTheme, "rt_${strategy.name}", "RT")
      assertTrue(roundTrip.light.primaryHex.startsWith("#"))
    }

    val goodContrast = com.example.core.personalization.ThemeEngine.checkContrast(
      com.example.core.personalization.ThemePaletteColors(
        backgroundHex = "#FFFFFF",
        surfaceHex = "#FFFFFF",
        primaryTextHex = "#000000",
        secondaryTextHex = "#495057",
      ),
    )
    val primOnBg = goodContrast.first { it.pairName == "Primary Text on Background" }
    assertEquals(21.0, primOnBg.ratio, 1e-3)
    assertTrue(primOnBg.passesAA)
    assertTrue(primOnBg.passesAAA)
    assertEquals(null, primOnBg.suggestedFixHex)

    val badContrast = com.example.core.personalization.ThemeEngine.checkContrast(
      com.example.core.personalization.ThemePaletteColors(
        backgroundHex = "#FFFFFF",
        surfaceHex = "#FFFFFF",
        primaryTextHex = "#DCDCDC",
      ),
    )
    val failItem = badContrast.first { it.pairName == "Primary Text on Surface" }
    assertFalse(failItem.passesAA)
    assertTrue(failItem.suggestedFixHex != null)
  }

  @Test
  fun personalizationJsonCodecRoundTripMigrationAndGuardsWork() {
    val customTheme = com.example.core.personalization.ThemeEngine.generateTheme(
      id = "theme_codec_test",
      name = "Codec Test Theme",
      seedColor = Color(0xFF0CA678),
      strategy = com.example.core.personalization.ThemeGenerationStrategy.COMPLEMENTARY,
      isOled = true,
    )
    val state = com.example.core.personalization.PersonalizationState(
      customThemes = listOf(customTheme),
      typography = com.example.core.personalization.TypographyConfig(
        globalFontId = "space_grotesk",
        fontScale = 1.15f,
        tabularNumbers = true,
      ),
      icons = com.example.core.personalization.IconConfig(
        family = com.example.core.personalization.IconFamily.DUOTONE,
        customToolIcons = mapOf("standard_calculator" to "icon:sparkles"),
      ),
      dashboard = com.example.core.personalization.DashboardLayoutConfig(
        layoutMode = com.example.core.personalization.DashboardLayoutMode.BENTO,
      ),
    )

    val encoded = com.example.core.personalization.PersonalizationJsonCodec.encodeState(state)
    val decoded = com.example.core.personalization.PersonalizationJsonCodec.decodeState(encoded).getOrThrow()
    assertEquals(com.example.core.personalization.PERSONALIZATION_SCHEMA_VERSION, decoded.schemaVersion)
    assertEquals("space_grotesk", decoded.typography.globalFontId)
    assertEquals(1.15f, decoded.typography.fontScale, 1e-4f)
    assertEquals(com.example.core.personalization.IconFamily.DUOTONE, decoded.icons.family)
    assertEquals("icon:sparkles", decoded.icons.customToolIcons["standard_calculator"])
    assertEquals(com.example.core.personalization.DashboardLayoutMode.BENTO, decoded.dashboard.layoutMode)
    assertEquals(1, decoded.customThemes.size)
    assertTrue(decoded.customThemes.first().isOled)

    // Scoped round-trip for Theme & Workspace
    val themeJson = com.example.core.personalization.PersonalizationJsonCodec.encodeSingleTheme(customTheme)
    val themeImport = com.example.core.personalization.PersonalizationJsonCodec.decodeScopedImport(themeJson).getOrThrow()
    assertEquals(com.example.core.personalization.ExportScope.THEME_ONLY, themeImport.scope)
    assertEquals("Codec Test Theme", themeImport.theme?.name)

    // Safety locks coerced even if malicious JSON sets visible=false on home_search_card or home nav destination
    val maliciousJson = """
      {
        "omnikitPersonalization": true,
        "schemaVersion": 1,
        "navigation": {
          "presentation": "BOTTOM_BAR",
          "destinations": [
            {"id": "home", "label": "Home", "iconKey": "home", "visible": false, "order": 0},
            {"id": "settings", "label": "Settings", "iconKey": "settings", "visible": false, "order": 1}
          ]
        },
        "screenOverrides": {
          "home": {
            "screenId": "home",
            "components": {
              "home_search_card": {"componentId": "home_search_card", "visible": false},
              "home_categories": {"componentId": "home_categories", "visible": false}
            }
          }
        }
      }
    """.trimIndent()
    val migrated = com.example.core.personalization.PersonalizationJsonCodec.decodeState(maliciousJson).getOrThrow()
    assertEquals(com.example.core.personalization.PERSONALIZATION_SCHEMA_VERSION, migrated.schemaVersion)
    assertTrue(migrated.workspaces.size >= 6)
    assertTrue(migrated.navigation.destinations.first { it.id == "home" }.visible)
    assertTrue(migrated.navigation.destinations.first { it.id == "settings" }.visible)
    assertTrue(migrated.screenOverrides["home"]!!.components["home_search_card"]!!.visible)
    assertTrue(migrated.screenOverrides["home"]!!.components["home_categories"]!!.visible)

    // Hex sanitization & malformed / oversized payload rejection
    assertEquals("#3B5BDB", com.example.core.personalization.PersonalizationJsonCodec.sanitizeHex("javascript:alert(1)", "#3B5BDB"))
    assertTrue(com.example.core.personalization.PersonalizationJsonCodec.decodeState("{not valid json").isFailure)
    assertTrue(com.example.core.personalization.PersonalizationJsonCodec.decodeScopedImport("{\"hello\":1}").isFailure)

    // Fonts & 9 Icon families catalog coverage
    assertTrue(com.example.core.design.OmniFontCatalog.builtInFonts.size >= 14)
    assertEquals(11, com.example.core.personalization.DashboardLayoutMode.entries.size)
    assertEquals(9, com.example.core.personalization.IconFamily.entries.size)
    for (fam in com.example.core.personalization.IconFamily.entries) {
      val vec = com.example.core.personalization.IconResolver.resolveByKey("calc", fam)
      assertTrue(vec.name.isNotBlank())
    }
  }
}

