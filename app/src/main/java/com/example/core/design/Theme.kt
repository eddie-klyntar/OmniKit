package com.example.core.design

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import java.util.Calendar

@Immutable
data class AppearanceConfig(
  val styleId: String = "material_you",
  val themeId: String = "classic_light",
  val themeMode: ThemeMode = ThemeMode.SYSTEM,
  val useDynamicColor: Boolean = false,
  val fontOverride: StyleFontChoice? = null,
  val fontScale: Float = 1.0f,
  val densityMode: DensityMode = DensityMode.COMFORTABLE,
  val cornerOverrideDp: Float? = null,
  val animationIntensity: AnimationIntensity = AnimationIntensity.BALANCED,
  val hapticsEnabled: Boolean = true,
  val hapticIntensity: HapticIntensity = HapticIntensity.MEDIUM,
  val soundFeedbackEnabled: Boolean = false,
  val soundVolumePercent: Int = 40,
)

val LocalStyleTokens = staticCompositionLocalOf { InterfaceStyleRegistry.styles.first() }
val LocalSemanticColors = staticCompositionLocalOf { ColorThemeRegistry.themes.first().lightSemantic }
val LocalAppearanceConfig = staticCompositionLocalOf { AppearanceConfig() }
val LocalIsDarkTheme = staticCompositionLocalOf { false }

fun resolveIsDark(mode: ThemeMode, systemDark: Boolean, themeDefaultDark: Boolean): Boolean = when (mode) {
  ThemeMode.SYSTEM -> if (themeDefaultDark && !systemDark) true else systemDark
  ThemeMode.LIGHT -> false
  ThemeMode.DARK -> true
  ThemeMode.SCHEDULED -> {
    val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    hour < 7 || hour >= 19
  }
}

@Composable
fun OmniKitTheme(
  config: AppearanceConfig = AppearanceConfig(),
  content: @Composable () -> Unit,
) {
  val style = InterfaceStyleRegistry.findById(config.styleId)
  val colorTheme = ColorThemeRegistry.findById(config.themeId)
  val systemDark = isSystemInDarkTheme()
  val isDark = resolveIsDark(config.themeMode, systemDark, colorTheme.isDarkDefault)

  val context = LocalContext.current
  val baseScheme = if (config.useDynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
    if (isDark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
  } else {
    colorTheme.resolveScheme(isDark)
  }

  val colorScheme = if (colorTheme.isOled && isDark && !config.useDynamicColor) {
    baseScheme.copy(background = Color.Black, surface = Color.Black)
  } else {
    baseScheme
  }

  val semantic = colorTheme.resolveSemantic(isDark)
  val cornerOverride: Dp? = config.cornerOverrideDp?.dp
  val effectiveStyle = if (cornerOverride != null) {
    style.copy(
      cardCornerRadius = cornerOverride,
      buttonCornerRadius = if (style.capsuleButtons) 50.dp else (cornerOverride * 0.8f),
      inputCornerRadius = (cornerOverride * 0.75f),
    )
  } else {
    style
  }

  val displayFont = config.fontOverride ?: effectiveStyle.preferredFont
  val bodyFont = config.fontOverride ?: when (effectiveStyle.preferredFont) {
    StyleFontChoice.PLAYFAIR_SERIF -> StyleFontChoice.DM_SANS
    else -> effectiveStyle.preferredFont
  }

  val typography = buildOmniTypography(displayFont, bodyFont, config.fontScale)
  val shapes = buildOmniShapes(effectiveStyle, cornerOverride)

  CompositionLocalProvider(
    LocalStyleTokens provides effectiveStyle,
    LocalSemanticColors provides semantic,
    LocalAppearanceConfig provides config,
    LocalIsDarkTheme provides isDark,
  ) {
    MaterialTheme(
      colorScheme = colorScheme,
      typography = typography,
      shapes = shapes,
      content = content,
    )
  }
}
