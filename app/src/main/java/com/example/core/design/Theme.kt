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
import com.example.core.personalization.FontFamilyOption
import com.example.core.personalization.IconConfig
import com.example.core.personalization.LayoutDensityConfig
import com.example.core.personalization.NavigationConfig
import com.example.core.personalization.PersonalizationResolver
import com.example.core.personalization.PersonalizationState
import com.example.core.personalization.ResolvedPersonalization
import com.example.core.personalization.ThemeEngine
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
val LocalIconConfig = staticCompositionLocalOf { IconConfig() }
val LocalLayoutDensity = staticCompositionLocalOf { LayoutDensityConfig() }
val LocalNavigationConfig = staticCompositionLocalOf { NavigationConfig() }
val LocalResolvedPersonalization = staticCompositionLocalOf {
  PersonalizationResolver.resolve(AppearanceConfig(), PersonalizationState())
}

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
  personalization: ResolvedPersonalization? = null,
  importedFonts: List<FontFamilyOption> = emptyList(),
  content: @Composable () -> Unit,
) {
  val effConfig = personalization?.effectiveAppearance ?: config
  val style = InterfaceStyleRegistry.findById(effConfig.styleId)
  val customThemes = personalization?.customThemes ?: emptyList()
  val colorTheme = ThemeEngine.resolveThemeById(effConfig.themeId, customThemes)
  val systemDark = isSystemInDarkTheme()
  val isDark = resolveIsDark(effConfig.themeMode, systemDark, colorTheme.isDarkDefault)

  val context = LocalContext.current
  val baseScheme = if (effConfig.useDynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
    if (isDark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
  } else {
    colorTheme.resolveScheme(isDark)
  }

  val colorScheme = if (colorTheme.isOled && isDark && !effConfig.useDynamicColor) {
    baseScheme.copy(background = Color.Black, surface = Color.Black)
  } else {
    baseScheme
  }

  val semantic = colorTheme.resolveSemantic(isDark)
  val cornerOverride: Dp? = effConfig.cornerOverrideDp?.dp
  val effDensity = personalization?.effectiveDensity ?: LayoutDensityConfig(globalDensity = effConfig.densityMode)
  val effectiveStyle = style.let { base ->
    val withCorner = if (cornerOverride != null) {
      base.copy(
        cardCornerRadius = cornerOverride,
        buttonCornerRadius = if (base.capsuleButtons) 50.dp else (cornerOverride * 0.8f),
        inputCornerRadius = (cornerOverride * 0.75f),
      )
    } else {
      base
    }
    withCorner.copy(
      cardElevation = (withCorner.cardElevation.value * effDensity.elevationScale).dp,
    )
  }

  val displayFont = effConfig.fontOverride ?: effectiveStyle.preferredFont
  val bodyFont = effConfig.fontOverride ?: when (effectiveStyle.preferredFont) {
    StyleFontChoice.PLAYFAIR_SERIF -> StyleFontChoice.DM_SANS
    else -> effectiveStyle.preferredFont
  }

  val typography = if (personalization != null) {
    buildOmniTypography(
      typoConfig = personalization.effectiveTypography,
      importedFonts = importedFonts,
      fallbackDisplay = displayFont,
      fallbackBody = bodyFont,
      overrideScale = effConfig.fontScale,
    )
  } else {
    buildOmniTypography(displayFont, bodyFont, effConfig.fontScale)
  }
  val shapes = buildOmniShapes(effectiveStyle, cornerOverride)
  val effResolved = personalization ?: PersonalizationResolver.resolve(effConfig, PersonalizationState())

  CompositionLocalProvider(
    LocalStyleTokens provides effectiveStyle,
    LocalSemanticColors provides semantic,
    LocalAppearanceConfig provides effConfig,
    LocalIsDarkTheme provides isDark,
    LocalIconConfig provides effResolved.effectiveIcons,
    LocalLayoutDensity provides effResolved.effectiveDensity,
    LocalNavigationConfig provides effResolved.effectiveNavigation,
    LocalMotionConfig provides effResolved.effectiveMotion,
    LocalTypographyConfig provides effResolved.effectiveTypography,
    LocalImportedFonts provides importedFonts,
    LocalResolvedPersonalization provides effResolved,
  ) {
    MaterialTheme(
      colorScheme = colorScheme,
      typography = typography,
      shapes = shapes,
      content = content,
    )
  }
}
