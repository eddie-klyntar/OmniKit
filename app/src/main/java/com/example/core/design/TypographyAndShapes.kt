package com.example.core.design

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.core.personalization.FontFamilyOption
import com.example.core.personalization.TypographyConfig
import java.io.File

object OmniFonts {
  val PlusJakartaSans = FontFamily(Font(R.font.plus_jakarta_sans, FontWeight.Normal))
  val SpaceGrotesk = FontFamily(Font(R.font.space_grotesk, FontWeight.Normal))
  val JetBrainsMono = FontFamily(Font(R.font.jetbrains_mono, FontWeight.Normal))
  val PlayfairDisplay = FontFamily(Font(R.font.playfair_display, FontWeight.Normal))
  val Outfit = FontFamily(Font(R.font.outfit, FontWeight.Normal))
  val DmSans = FontFamily(Font(R.font.dm_sans, FontWeight.Normal))
  val Merriweather = FontFamily(Font(R.font.merriweather, FontWeight.Normal))
  val Oswald = FontFamily(Font(R.font.oswald, FontWeight.Normal))
  val Nunito = FontFamily(Font(R.font.nunito, FontWeight.Normal))
  val FiraCode = FontFamily(Font(R.font.fira_code, FontWeight.Normal))
  val RobotoSlab = FontFamily(Font(R.font.roboto_slab, FontWeight.Normal))

  fun familyFor(choice: StyleFontChoice): FontFamily = when (choice) {
    StyleFontChoice.SYSTEM_SANS -> PlusJakartaSans
    StyleFontChoice.SPACE_GROTESK -> SpaceGrotesk
    StyleFontChoice.JETBRAINS_MONO -> JetBrainsMono
    StyleFontChoice.PLAYFAIR_SERIF -> PlayfairDisplay
    StyleFontChoice.OUTFIT_ROUNDED -> Outfit
    StyleFontChoice.DM_SANS -> DmSans
  }

  fun familyById(id: String?, importedFonts: List<FontFamilyOption> = emptyList()): FontFamily {
    if (id.isNullOrBlank()) return PlusJakartaSans
    return when (id) {
      "plus_jakarta_sans" -> PlusJakartaSans
      "space_grotesk" -> SpaceGrotesk
      "jetbrains_mono" -> JetBrainsMono
      "playfair_display" -> PlayfairDisplay
      "outfit" -> Outfit
      "dm_sans" -> DmSans
      "merriweather" -> Merriweather
      "oswald" -> Oswald
      "nunito" -> Nunito
      "fira_code" -> FiraCode
      "roboto_slab" -> RobotoSlab
      "system_sans" -> FontFamily.SansSerif
      "system_serif" -> FontFamily.Serif
      "system_mono" -> FontFamily.Monospace
      else -> {
        val imp = importedFonts.firstOrNull { it.id == id }
        val path = imp?.filePath
        if (!path.isNullOrBlank()) {
          val file = File(path)
          if (file.exists() && file.canRead()) {
            runCatching { FontFamily(Font(file, FontWeight.Normal)) }.getOrNull() ?: PlusJakartaSans
          } else {
            PlusJakartaSans
          }
        } else {
          PlusJakartaSans
        }
      }
    }
  }
}

object OmniFontCatalog {
  val builtInFonts: List<FontFamilyOption> = listOf(
    FontFamilyOption("plus_jakarta_sans", "Plus Jakarta Sans", "Geometric Sans", "OmniKit 123.45 — Modern UI"),
    FontFamilyOption("dm_sans", "DM Sans", "Clean Sans", "Everyday clarity • 0123456789"),
    FontFamilyOption("space_grotesk", "Space Grotesk", "Display Tech", "Scientific 98.6° • Technical"),
    FontFamilyOption("outfit", "Outfit", "Rounded Sans", "Friendly cards & controls 24/7"),
    FontFamilyOption("nunito", "Nunito", "Soft Rounded", "Warm studio typography • 42.0%"),
    FontFamilyOption("playfair_display", "Playfair Display", "Editorial Serif", "Editorial Headlines & Craft"),
    FontFamilyOption("merriweather", "Merriweather", "Readable Serif", "Long-form documents & notes"),
    FontFamilyOption("roboto_slab", "Roboto Slab", "Slab Serif", "Structured Ledger • $1,240.00"),
    FontFamilyOption("oswald", "Oswald", "Condensed Display", "COMPACT METRICS • 102 TOOLS"),
    FontFamilyOption("jetbrains_mono", "JetBrains Mono", "Developer Mono", "0xFF3B5BDB • { \"kit\": true }"),
    FontFamilyOption("fira_code", "Fira Code", "Code Mono", "sin(30) == 0.5000 // fira"),
    FontFamilyOption("system_sans", "System Default Sans", "System", "Android System Sans-Serif", isSystemFont = true),
    FontFamilyOption("system_serif", "System Serif", "System", "Android System Serif", isSystemFont = true),
    FontFamilyOption("system_mono", "System Monospace", "System", "Android System Monospace", isSystemFont = true),
  )

  fun allFonts(imported: List<FontFamilyOption>): List<FontFamilyOption> = builtInFonts + imported
}

val LocalTypographyConfig = staticCompositionLocalOf { TypographyConfig() }
val LocalImportedFonts = staticCompositionLocalOf<List<FontFamilyOption>> { emptyList() }

object OmniTextStyles {
  fun tabularDisplay(
    base: TextStyle,
    typo: TypographyConfig? = null,
    imported: List<FontFamilyOption> = emptyList(),
  ): TextStyle {
    val resolvedFont = typo?.numericalFontId?.let { OmniFonts.familyById(it, imported) } ?: base.fontFamily
    val features = if (typo?.tabularNumbers == false) null else "tnum"
    return base.copy(
      fontFamily = resolvedFont,
      fontFeatureSettings = features,
      fontWeight = FontWeight.Bold,
    )
  }

  fun tabularTitle(
    base: TextStyle,
    typo: TypographyConfig? = null,
    imported: List<FontFamilyOption> = emptyList(),
  ): TextStyle {
    val resolvedFont = typo?.numericalFontId?.let { OmniFonts.familyById(it, imported) } ?: base.fontFamily
    val features = if (typo?.tabularNumbers == false) null else "tnum"
    return base.copy(
      fontFamily = resolvedFont,
      fontFeatureSettings = features,
      fontWeight = FontWeight.SemiBold,
    )
  }

  fun tabularBody(
    base: TextStyle,
    typo: TypographyConfig? = null,
    imported: List<FontFamilyOption> = emptyList(),
  ): TextStyle {
    val resolvedFont = typo?.numericalFontId?.let { OmniFonts.familyById(it, imported) } ?: base.fontFamily
    val features = if (typo?.tabularNumbers == false) null else "tnum"
    return base.copy(
      fontFamily = resolvedFont,
      fontFeatureSettings = features,
    )
  }

  fun monoCode(
    base: TextStyle,
    typo: TypographyConfig? = null,
    imported: List<FontFamilyOption> = emptyList(),
  ): TextStyle {
    val resolvedFont = typo?.monoFontId?.let { OmniFonts.familyById(it, imported) } ?: OmniFonts.JetBrainsMono
    return base.copy(
      fontFamily = resolvedFont,
      fontFeatureSettings = "tnum",
    )
  }
}

private fun shiftWeight(base: FontWeight, step: Int): FontWeight {
  val weights = listOf(
    FontWeight.Light,
    FontWeight.Normal,
    FontWeight.Medium,
    FontWeight.SemiBold,
    FontWeight.Bold,
    FontWeight.ExtraBold,
  )
  val curIdx = weights.indexOfFirst { it.weight >= base.weight }.let { if (it < 0) 1 else it }
  return weights[(curIdx + step).coerceIn(0, weights.lastIndex)]
}

fun buildOmniTypography(
  displayChoice: StyleFontChoice,
  bodyChoice: StyleFontChoice,
  fontScale: Float = 1.0f,
): Typography {
  val display = OmniFonts.familyFor(displayChoice)
  val body = OmniFonts.familyFor(bodyChoice)
  fun s(v: Float) = (v * fontScale).sp

  return Typography(
    displayLarge = TextStyle(fontFamily = display, fontWeight = FontWeight.Bold, fontSize = s(36f), lineHeight = s(44f)),
    displayMedium = TextStyle(fontFamily = display, fontWeight = FontWeight.Bold, fontSize = s(30f), lineHeight = s(38f)),
    headlineLarge = TextStyle(fontFamily = display, fontWeight = FontWeight.Bold, fontSize = s(26f), lineHeight = s(32f)),
    headlineMedium = TextStyle(fontFamily = display, fontWeight = FontWeight.SemiBold, fontSize = s(22f), lineHeight = s(28f)),
    headlineSmall = TextStyle(fontFamily = display, fontWeight = FontWeight.SemiBold, fontSize = s(19f), lineHeight = s(25f)),
    titleLarge = TextStyle(fontFamily = display, fontWeight = FontWeight.SemiBold, fontSize = s(18f), lineHeight = s(24f)),
    titleMedium = TextStyle(fontFamily = body, fontWeight = FontWeight.SemiBold, fontSize = s(16f), lineHeight = s(22f)),
    titleSmall = TextStyle(fontFamily = body, fontWeight = FontWeight.Medium, fontSize = s(14f), lineHeight = s(20f)),
    bodyLarge = TextStyle(fontFamily = body, fontWeight = FontWeight.Normal, fontSize = s(15.5f), lineHeight = s(22f)),
    bodyMedium = TextStyle(fontFamily = body, fontWeight = FontWeight.Normal, fontSize = s(14f), lineHeight = s(20f)),
    bodySmall = TextStyle(fontFamily = body, fontWeight = FontWeight.Normal, fontSize = s(12f), lineHeight = s(16f)),
    labelLarge = TextStyle(fontFamily = body, fontWeight = FontWeight.SemiBold, fontSize = s(14f), lineHeight = s(20f)),
    labelMedium = TextStyle(fontFamily = body, fontWeight = FontWeight.Medium, fontSize = s(12f), lineHeight = s(16f)),
    labelSmall = TextStyle(fontFamily = body, fontWeight = FontWeight.Medium, fontSize = s(11f), lineHeight = s(14f)),
  )
}

fun buildOmniTypography(
  typoConfig: TypographyConfig,
  importedFonts: List<FontFamilyOption>,
  fallbackDisplay: StyleFontChoice,
  fallbackBody: StyleFontChoice,
  overrideScale: Float? = null,
): Typography {
  val isDefaultGlobal = typoConfig.globalFontId == "plus_jakarta_sans" &&
    typoConfig.headingFontId == "plus_jakarta_sans" &&
    typoConfig.bodyFontId == "dm_sans"
  val heading = if (isDefaultGlobal && fallbackDisplay != StyleFontChoice.SYSTEM_SANS) {
    OmniFonts.familyFor(fallbackDisplay)
  } else {
    OmniFonts.familyById(typoConfig.headingFontId.ifBlank { typoConfig.globalFontId }, importedFonts)
  }
  val body = if (isDefaultGlobal && fallbackBody != StyleFontChoice.DM_SANS && fallbackBody != StyleFontChoice.SYSTEM_SANS) {
    OmniFonts.familyFor(fallbackBody)
  } else {
    OmniFonts.familyById(typoConfig.bodyFontId.ifBlank { typoConfig.globalFontId }, importedFonts)
  }
  val scale = (overrideScale ?: typoConfig.fontScale).coerceIn(0.8f, 1.5f)
  val lh = typoConfig.lineHeightScale.coerceIn(0.85f, 1.5f)
  val ls = typoConfig.letterSpacingEm.em
  val wStep = typoConfig.weightStep

  fun sz(v: Float) = (v * scale).sp
  fun line(v: Float) = (v * scale * lh).sp

  return Typography(
    displayLarge = TextStyle(fontFamily = heading, fontWeight = shiftWeight(FontWeight.Bold, wStep), fontSize = sz(36f), lineHeight = line(44f), letterSpacing = ls),
    displayMedium = TextStyle(fontFamily = heading, fontWeight = shiftWeight(FontWeight.Bold, wStep), fontSize = sz(30f), lineHeight = line(38f), letterSpacing = ls),
    headlineLarge = TextStyle(fontFamily = heading, fontWeight = shiftWeight(FontWeight.Bold, wStep), fontSize = sz(26f), lineHeight = line(32f), letterSpacing = ls),
    headlineMedium = TextStyle(fontFamily = heading, fontWeight = shiftWeight(FontWeight.SemiBold, wStep), fontSize = sz(22f), lineHeight = line(28f), letterSpacing = ls),
    headlineSmall = TextStyle(fontFamily = heading, fontWeight = shiftWeight(FontWeight.SemiBold, wStep), fontSize = sz(19f), lineHeight = line(25f), letterSpacing = ls),
    titleLarge = TextStyle(fontFamily = heading, fontWeight = shiftWeight(FontWeight.SemiBold, wStep), fontSize = sz(18f), lineHeight = line(24f), letterSpacing = ls),
    titleMedium = TextStyle(fontFamily = body, fontWeight = shiftWeight(FontWeight.SemiBold, wStep), fontSize = sz(16f), lineHeight = line(22f), letterSpacing = ls),
    titleSmall = TextStyle(fontFamily = body, fontWeight = shiftWeight(FontWeight.Medium, wStep), fontSize = sz(14f), lineHeight = line(20f), letterSpacing = ls),
    bodyLarge = TextStyle(fontFamily = body, fontWeight = shiftWeight(FontWeight.Normal, wStep), fontSize = sz(15.5f), lineHeight = line(22f), letterSpacing = ls),
    bodyMedium = TextStyle(fontFamily = body, fontWeight = shiftWeight(FontWeight.Normal, wStep), fontSize = sz(14f), lineHeight = line(20f), letterSpacing = ls),
    bodySmall = TextStyle(fontFamily = body, fontWeight = shiftWeight(FontWeight.Normal, wStep), fontSize = sz(12f), lineHeight = line(16f), letterSpacing = ls),
    labelLarge = TextStyle(fontFamily = body, fontWeight = shiftWeight(FontWeight.SemiBold, wStep), fontSize = sz(14f), lineHeight = line(20f), letterSpacing = ls),
    labelMedium = TextStyle(fontFamily = body, fontWeight = shiftWeight(FontWeight.Medium, wStep), fontSize = sz(12f), lineHeight = line(16f), letterSpacing = ls),
    labelSmall = TextStyle(fontFamily = body, fontWeight = shiftWeight(FontWeight.Medium, wStep), fontSize = sz(11f), lineHeight = line(14f), letterSpacing = ls),
  )
}

fun buildOmniShapes(tokens: StyleTokens, cornerOverride: Dp? = null): Shapes {
  val base = cornerOverride ?: tokens.cardCornerRadius
  val small = (cornerOverride ?: tokens.buttonCornerRadius).coerceAtLeast(0.dp)
  return Shapes(
    extraSmall = RoundedCornerShape((small * 0.5f).coerceAtLeast(0.dp)),
    small = RoundedCornerShape(small),
    medium = RoundedCornerShape(base),
    large = RoundedCornerShape((base * 1.15f).coerceAtLeast(0.dp)),
    extraLarge = RoundedCornerShape((base * 1.35f).coerceAtLeast(0.dp)),
  )
}
