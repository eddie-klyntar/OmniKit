package com.example.core.design

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R

object OmniFonts {
  val PlusJakartaSans = FontFamily(Font(R.font.plus_jakarta_sans, FontWeight.Normal))
  val SpaceGrotesk = FontFamily(Font(R.font.space_grotesk, FontWeight.Normal))
  val JetBrainsMono = FontFamily(Font(R.font.jetbrains_mono, FontWeight.Normal))
  val PlayfairDisplay = FontFamily(Font(R.font.playfair_display, FontWeight.Normal))
  val Outfit = FontFamily(Font(R.font.outfit, FontWeight.Normal))
  val DmSans = FontFamily(Font(R.font.dm_sans, FontWeight.Normal))

  fun familyFor(choice: StyleFontChoice): FontFamily = when (choice) {
    StyleFontChoice.SYSTEM_SANS -> PlusJakartaSans
    StyleFontChoice.SPACE_GROTESK -> SpaceGrotesk
    StyleFontChoice.JETBRAINS_MONO -> JetBrainsMono
    StyleFontChoice.PLAYFAIR_SERIF -> PlayfairDisplay
    StyleFontChoice.OUTFIT_ROUNDED -> Outfit
    StyleFontChoice.DM_SANS -> DmSans
  }
}

object OmniTextStyles {
  fun tabularDisplay(base: TextStyle): TextStyle = base.copy(
    fontFeatureSettings = "tnum",
    fontWeight = FontWeight.Bold,
  )

  fun tabularTitle(base: TextStyle): TextStyle = base.copy(
    fontFeatureSettings = "tnum",
    fontWeight = FontWeight.SemiBold,
  )

  fun tabularBody(base: TextStyle): TextStyle = base.copy(
    fontFeatureSettings = "tnum",
  )

  fun monoCode(base: TextStyle): TextStyle = base.copy(
    fontFamily = OmniFonts.JetBrainsMono,
    fontFeatureSettings = "tnum",
  )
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
