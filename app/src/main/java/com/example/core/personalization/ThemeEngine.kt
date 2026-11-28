package com.example.core.personalization

import android.graphics.Bitmap
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.luminance
import com.example.core.design.AppColorTheme
import com.example.core.design.ColorThemeRegistry
import com.example.core.design.SemanticColors
import com.example.domain.ColorEngine
import kotlin.math.max
import kotlin.random.Random

@Immutable
data class ContrastCheckItem(
  val pairName: String,
  val foregroundHex: String,
  val backgroundHex: String,
  val ratio: Double,
  val passesAA: Boolean,
  val passesAAA: Boolean,
  val suggestedFixHex: String?,
)

enum class ThemeGenerationStrategy(val label: String) {
  SEED_HARMONY("From Seed Colour"),
  COMPLEMENTARY("Complementary Scheme"),
  MONOCHROMATIC("Monochromatic Palette"),
  RANDOM_COHESIVE("Cohesive Random"),
}

object ThemeEngine {
  fun contrastOn(bg: Color): Color =
    if (bg.luminance() > 0.42f) Color(0xFF111318) else Color(0xFFFDFEFF)

  fun safeColor(hex: String, fallback: Color = Color(0xFF3B5BDB)): Color =
    ColorEngine.parseHex(hex) ?: fallback

  fun toAppColorTheme(def: CustomThemeDefinition): AppColorTheme {
    val lPrimary = safeColor(def.light.primaryHex, Color(0xFF3B5BDB))
    val lSecondary = safeColor(def.light.secondaryHex, Color(0xFF0CA678))
    val lTertiary = safeColor(def.light.tertiaryHex, Color(0xFFAE3EC9))
    val lBg = safeColor(def.light.backgroundHex, Color(0xFFF8F9FC))
    val lSurface = safeColor(def.light.surfaceHex, Color(0xFFFFFFFF))
    val lSurfaceVar = safeColor(def.light.surfaceVariantHex, Color(0xFFECEEF5))
    val lOutline = safeColor(def.light.outlineHex, Color(0xFF747886))
    val lTextPrimary = safeColor(def.light.primaryTextHex, Color(0xFF111318))
    val lTextSecondary = safeColor(def.light.secondaryTextHex, Color(0xFF495057))
    val lError = safeColor(def.light.errorHex, Color(0xFFBA1A1A))
    val lWarning = safeColor(def.light.warningHex, Color(0xFFD97706))
    val lSuccess = safeColor(def.light.successHex, Color(0xFF1B873F))
    val lInfo = safeColor(def.light.infoHex, Color(0xFF0284C7))

    val dPrimary = safeColor(def.dark.primaryHex, Color(0xFF91A7FF))
    val dSecondary = safeColor(def.dark.secondaryHex, Color(0xFF63E6BE))
    val dTertiary = safeColor(def.dark.tertiaryHex, Color(0xFFE599F7))
    val dBg = if (def.isOled) Color.Black else safeColor(def.dark.backgroundHex, Color(0xFF10131A))
    val dSurface = if (def.isOled) Color.Black else safeColor(def.dark.surfaceHex, Color(0xFF171B24))
    val dSurfaceVar = safeColor(def.dark.surfaceVariantHex, if (def.isOled) Color(0xFF0E1016) else Color(0xFF232936))
    val dOutline = safeColor(def.dark.outlineHex, Color(0xFF8B90A0))
    val dTextPrimary = safeColor(def.dark.primaryTextHex, Color(0xFFF0F2F7))
    val dTextSecondary = safeColor(def.dark.secondaryTextHex, Color(0xFFADB5BD))
    val dError = safeColor(def.dark.errorHex, Color(0xFFFFB4AB))
    val dWarning = safeColor(def.dark.warningHex, Color(0xFFFBBF24))
    val dSuccess = safeColor(def.dark.successHex, Color(0xFF4ADE80))
    val dInfo = safeColor(def.dark.infoHex, Color(0xFF38BDF8))

    val lightScheme = lightColorScheme(
      primary = lPrimary,
      onPrimary = contrastOn(lPrimary),
      primaryContainer = lPrimary.copy(alpha = 0.16f).compositeOver(lSurface),
      onPrimaryContainer = lTextPrimary,
      secondary = lSecondary,
      onSecondary = contrastOn(lSecondary),
      secondaryContainer = lSecondary.copy(alpha = 0.16f).compositeOver(lSurface),
      onSecondaryContainer = lTextPrimary,
      tertiary = lTertiary,
      onTertiary = contrastOn(lTertiary),
      tertiaryContainer = lTertiary.copy(alpha = 0.16f).compositeOver(lSurface),
      onTertiaryContainer = lTextPrimary,
      background = lBg,
      onBackground = lTextPrimary,
      surface = lSurface,
      onSurface = lTextPrimary,
      surfaceVariant = lSurfaceVar,
      onSurfaceVariant = lTextSecondary,
      outline = lOutline,
      outlineVariant = lOutline.copy(alpha = 0.35f),
      error = lError,
      onError = contrastOn(lError),
    )

    val darkScheme = darkColorScheme(
      primary = dPrimary,
      onPrimary = contrastOn(dPrimary),
      primaryContainer = dPrimary.copy(alpha = 0.24f).compositeOver(dSurface),
      onPrimaryContainer = dTextPrimary,
      secondary = dSecondary,
      onSecondary = contrastOn(dSecondary),
      secondaryContainer = dSecondary.copy(alpha = 0.24f).compositeOver(dSurface),
      onSecondaryContainer = dTextPrimary,
      tertiary = dTertiary,
      onTertiary = contrastOn(dTertiary),
      tertiaryContainer = dTertiary.copy(alpha = 0.24f).compositeOver(dSurface),
      onTertiaryContainer = dTextPrimary,
      background = dBg,
      onBackground = dTextPrimary,
      surface = dSurface,
      onSurface = dTextPrimary,
      surfaceVariant = dSurfaceVar,
      onSurfaceVariant = dTextSecondary,
      outline = dOutline,
      outlineVariant = dOutline.copy(alpha = 0.35f),
      error = dError,
      onError = contrastOn(dError),
    )

    val lightSemantic = SemanticColors(
      success = lSuccess,
      onSuccess = contrastOn(lSuccess),
      warning = lWarning,
      onWarning = contrastOn(lWarning),
      info = lInfo,
      onInfo = contrastOn(lInfo),
      border = lOutline.copy(alpha = 0.45f),
      chartPalette = listOf(lPrimary, lSecondary, lTertiary, lSuccess, lWarning, lInfo),
      isOled = false,
    )

    val darkSemantic = SemanticColors(
      success = dSuccess,
      onSuccess = contrastOn(dSuccess),
      warning = dWarning,
      onWarning = contrastOn(dWarning),
      info = dInfo,
      onInfo = contrastOn(dInfo),
      border = dOutline.copy(alpha = 0.45f),
      chartPalette = listOf(dPrimary, dSecondary, dTertiary, dSuccess, dWarning, dInfo),
      isOled = def.isOled,
    )

    return AppColorTheme(
      id = def.id,
      name = def.name,
      category = "Custom",
      isDarkDefault = def.isDarkDefault,
      isOled = def.isOled,
      lightScheme = lightScheme,
      darkScheme = darkScheme,
      lightSemantic = lightSemantic,
      darkSemantic = darkSemantic,
    )
  }

  fun fromAppColorTheme(theme: AppColorTheme, newId: String, newName: String): CustomThemeDefinition {
    val l = theme.lightScheme
    val ls = theme.lightSemantic
    val d = theme.darkScheme
    val ds = theme.darkSemantic
    return CustomThemeDefinition(
      id = newId,
      name = newName,
      description = "Based on ${theme.name}",
      isDarkDefault = theme.isDarkDefault,
      isOled = theme.isOled,
      light = ThemePaletteColors(
        primaryHex = ColorEngine.toHex(l.primary),
        secondaryHex = ColorEngine.toHex(l.secondary),
        tertiaryHex = ColorEngine.toHex(l.tertiary),
        backgroundHex = ColorEngine.toHex(l.background),
        surfaceHex = ColorEngine.toHex(l.surface),
        surfaceVariantHex = ColorEngine.toHex(l.surfaceVariant),
        outlineHex = ColorEngine.toHex(l.outline),
        primaryTextHex = ColorEngine.toHex(l.onSurface),
        secondaryTextHex = ColorEngine.toHex(l.onSurfaceVariant),
        disabledTextHex = ColorEngine.toHex(l.onSurface.copy(alpha = 0.45f)),
        selectionHex = ColorEngine.toHex(l.primaryContainer),
        errorHex = ColorEngine.toHex(l.error),
        warningHex = ColorEngine.toHex(ls.warning),
        successHex = ColorEngine.toHex(ls.success),
        infoHex = ColorEngine.toHex(ls.info),
        accentHex = ColorEngine.toHex(l.primary),
      ),
      dark = ThemePaletteColors(
        primaryHex = ColorEngine.toHex(d.primary),
        secondaryHex = ColorEngine.toHex(d.secondary),
        tertiaryHex = ColorEngine.toHex(d.tertiary),
        backgroundHex = ColorEngine.toHex(d.background),
        surfaceHex = ColorEngine.toHex(d.surface),
        surfaceVariantHex = ColorEngine.toHex(d.surfaceVariant),
        outlineHex = ColorEngine.toHex(d.outline),
        primaryTextHex = ColorEngine.toHex(d.onSurface),
        secondaryTextHex = ColorEngine.toHex(d.onSurfaceVariant),
        disabledTextHex = ColorEngine.toHex(d.onSurface.copy(alpha = 0.45f)),
        selectionHex = ColorEngine.toHex(d.primaryContainer),
        errorHex = ColorEngine.toHex(d.error),
        warningHex = ColorEngine.toHex(ds.warning),
        successHex = ColorEngine.toHex(ds.success),
        infoHex = ColorEngine.toHex(ds.info),
        accentHex = ColorEngine.toHex(d.primary),
      ),
    )
  }

  fun resolveThemeById(themeId: String, customThemes: List<CustomThemeDefinition>): AppColorTheme {
    val custom = customThemes.firstOrNull { it.id == themeId }
    return if (custom != null) toAppColorTheme(custom) else ColorThemeRegistry.findById(themeId)
  }

  fun generateTheme(
    id: String,
    name: String,
    seedColor: Color,
    strategy: ThemeGenerationStrategy,
    isOled: Boolean = false,
  ): CustomThemeDefinition {
    val (rawH, rawS, _) = ColorEngine.rgbToHsl(seedColor.red, seedColor.green, seedColor.blue)
    val hue = if (strategy == ThemeGenerationStrategy.RANDOM_COHESIVE) Random.nextFloat() * 360f else rawH
    val sat = max(0.45f, rawS).coerceIn(0.45f, 0.88f)

    val (secHue, terHue, secSat) = when (strategy) {
      ThemeGenerationStrategy.SEED_HARMONY -> Triple((hue + 38f) % 360f, (hue + 210f) % 360f, sat * 0.85f)
      ThemeGenerationStrategy.COMPLEMENTARY -> Triple((hue + 180f) % 360f, (hue + 150f) % 360f, sat)
      ThemeGenerationStrategy.MONOCHROMATIC -> Triple(hue, hue, (sat * 0.65f).coerceIn(0.25f, 0.7f))
      ThemeGenerationStrategy.RANDOM_COHESIVE -> Triple((hue + 120f) % 360f, (hue + 240f) % 360f, sat * 0.9f)
    }

    val lPrim = ColorEngine.hslToColor(hue, sat, 0.44f)
    val lSec = ColorEngine.hslToColor(secHue, secSat, 0.40f)
    val lTer = ColorEngine.hslToColor(terHue, secSat, 0.48f)
    val lBg = ColorEngine.hslToColor(hue, 0.14f, 0.97f)
    val lSurf = ColorEngine.hslToColor(hue, 0.08f, 0.995f)
    val lSurfVar = ColorEngine.hslToColor(hue, 0.16f, 0.92f)
    val lOut = ColorEngine.hslToColor(hue, 0.14f, 0.48f)

    val dPrim = ColorEngine.hslToColor(hue, (sat + 0.08f).coerceAtMost(0.92f), 0.72f)
    val dSec = ColorEngine.hslToColor(secHue, secSat, 0.68f)
    val dTer = ColorEngine.hslToColor(terHue, secSat, 0.74f)
    val dBg = if (isOled) Color.Black else ColorEngine.hslToColor(hue, 0.18f, 0.08f)
    val dSurf = if (isOled) Color.Black else ColorEngine.hslToColor(hue, 0.16f, 0.12f)
    val dSurfVar = ColorEngine.hslToColor(hue, 0.16f, if (isOled) 0.07f else 0.17f)
    val dOut = ColorEngine.hslToColor(hue, 0.14f, 0.56f)

    return CustomThemeDefinition(
      id = id,
      name = name,
      description = "${strategy.label} from ${ColorEngine.toHex(seedColor)}",
      isDarkDefault = isOled,
      isOled = isOled,
      light = ThemePaletteColors(
        primaryHex = ColorEngine.toHex(lPrim),
        secondaryHex = ColorEngine.toHex(lSec),
        tertiaryHex = ColorEngine.toHex(lTer),
        backgroundHex = ColorEngine.toHex(lBg),
        surfaceHex = ColorEngine.toHex(lSurf),
        surfaceVariantHex = ColorEngine.toHex(lSurfVar),
        outlineHex = ColorEngine.toHex(lOut),
        primaryTextHex = "#111318",
        secondaryTextHex = "#464B57",
        disabledTextHex = "#868E96",
        selectionHex = ColorEngine.toHex(ColorEngine.hslToColor(hue, sat * 0.6f, 0.85f)),
        accentHex = ColorEngine.toHex(lPrim),
      ),
      dark = ThemePaletteColors(
        primaryHex = ColorEngine.toHex(dPrim),
        secondaryHex = ColorEngine.toHex(dSec),
        tertiaryHex = ColorEngine.toHex(dTer),
        backgroundHex = ColorEngine.toHex(dBg),
        surfaceHex = ColorEngine.toHex(dSurf),
        surfaceVariantHex = ColorEngine.toHex(dSurfVar),
        outlineHex = ColorEngine.toHex(dOut),
        primaryTextHex = "#F0F2F7",
        secondaryTextHex = "#B0B7C5",
        disabledTextHex = "#6C757D",
        selectionHex = ColorEngine.toHex(ColorEngine.hslToColor(hue, sat * 0.7f, 0.30f)),
        errorHex = "#FFB4AB",
        warningHex = "#FBBF24",
        successHex = "#4ADE80",
        infoHex = "#38BDF8",
        accentHex = ColorEngine.toHex(dPrim),
      ),
    )
  }

  fun generateFromBitmap(id: String, name: String, bitmap: Bitmap): CustomThemeDefinition {
    val palette = ColorEngine.extractPaletteFromBitmap(bitmap, count = 4)
    val seed = palette.firstOrNull() ?: Color(0xFF3B5BDB)
    val base = generateTheme(id, name, seed, ThemeGenerationStrategy.SEED_HARMONY)
    val p2 = palette.getOrNull(1)
    val p3 = palette.getOrNull(2)
    return base.copy(
      description = "Extracted from photo palette",
      light = base.light.copy(
        secondaryHex = p2?.let { ColorEngine.toHex(it) } ?: base.light.secondaryHex,
        tertiaryHex = p3?.let { ColorEngine.toHex(it) } ?: base.light.tertiaryHex,
      ),
      dark = base.dark.copy(
        secondaryHex = p2?.let {
          val (h, s, _) = ColorEngine.rgbToHsl(it.red, it.green, it.blue)
          ColorEngine.toHex(ColorEngine.hslToColor(h, max(0.5f, s), 0.70f))
        } ?: base.dark.secondaryHex,
        tertiaryHex = p3?.let {
          val (h, s, _) = ColorEngine.rgbToHsl(it.red, it.green, it.blue)
          ColorEngine.toHex(ColorEngine.hslToColor(h, max(0.5f, s), 0.72f))
        } ?: base.dark.tertiaryHex,
      ),
    )
  }

  fun checkContrast(palette: ThemePaletteColors): List<ContrastCheckItem> {
    val bg = safeColor(palette.backgroundHex, Color.White)
    val surf = safeColor(palette.surfaceHex, Color.White)
    val text1 = safeColor(palette.primaryTextHex, Color.Black)
    val text2 = safeColor(palette.secondaryTextHex, Color.DarkGray)
    val prim = safeColor(palette.primaryHex, Color.Blue)
    val onPrim = contrastOn(prim)
    val err = safeColor(palette.errorHex, Color.Red)

    fun evaluate(name: String, fg: Color, bgCol: Color): ContrastCheckItem {
      val ratio = ColorEngine.contrastRatio(fg, bgCol)
      val passAA = ratio >= 4.5
      val passAAA = ratio >= 7.0
      val fix = if (!passAA) {
        val lum = ColorEngine.relativeLuminance(bgCol)
        if (lum > 0.35) "#111318" else "#F8F9FA"
      } else null
      return ContrastCheckItem(
        pairName = name,
        foregroundHex = ColorEngine.toHex(fg),
        backgroundHex = ColorEngine.toHex(bgCol),
        ratio = ratio,
        passesAA = passAA,
        passesAAA = passAAA,
        suggestedFixHex = fix,
      )
    }

    return listOf(
      evaluate("Primary Text on Background", text1, bg),
      evaluate("Primary Text on Surface", text1, surf),
      evaluate("Secondary Text on Surface", text2, surf),
      evaluate("On-Primary Label on Primary Button", onPrim, prim),
      evaluate("Error Accent on Surface", err, surf),
    )
  }
}
