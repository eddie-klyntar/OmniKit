package com.example.core.design

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance

enum class ThemeMode(val label: String) {
  SYSTEM("Follow System"),
  LIGHT("Always Light"),
  DARK("Always Dark"),
  SCHEDULED("Scheduled (Night Dark)"),
}

@Immutable
data class SemanticColors(
  val success: Color,
  val onSuccess: Color,
  val warning: Color,
  val onWarning: Color,
  val info: Color,
  val onInfo: Color,
  val border: Color,
  val chartPalette: List<Color>,
  val isOled: Boolean = false,
)

@Immutable
data class AppColorTheme(
  val id: String,
  val name: String,
  val category: String,
  val isDarkDefault: Boolean,
  val isOled: Boolean = false,
  val lightScheme: ColorScheme,
  val darkScheme: ColorScheme,
  val lightSemantic: SemanticColors,
  val darkSemantic: SemanticColors,
) {
  fun resolveScheme(isDark: Boolean): ColorScheme = if (isDark) darkScheme else lightScheme
  fun resolveSemantic(isDark: Boolean): SemanticColors = if (isDark) darkSemantic else lightSemantic
}

private fun contrastOn(bg: Color): Color =
  if (bg.luminance() > 0.42f) Color(0xFF111318) else Color(0xFFFDFEFF)

private fun buildTheme(
  id: String,
  name: String,
  category: String,
  isDarkDefault: Boolean,
  isOled: Boolean = false,
  primaryLight: Color,
  secondaryLight: Color,
  tertiaryLight: Color,
  bgLight: Color = Color(0xFFF8F9FC),
  surfaceLight: Color = Color(0xFFFFFFFF),
  surfaceVariantLight: Color = Color(0xFFECEEF5),
  primaryDark: Color,
  secondaryDark: Color,
  tertiaryDark: Color,
  bgDark: Color = if (isOled) Color(0xFF000000) else Color(0xFF10131A),
  surfaceDark: Color = if (isOled) Color(0xFF000000) else Color(0xFF171B24),
  surfaceVariantDark: Color = if (isOled) Color(0xFF0E1016) else Color(0xFF232936),
  outlineLight: Color = Color(0xFF747886),
  outlineDark: Color = Color(0xFF8B90A0),
  onBgLight: Color = Color(0xFF111318),
  onBgDark: Color = Color(0xFFF0F2F7),
  successColor: Color = Color(0xFF1B873F),
  warningColor: Color = Color(0xFFD97706),
  infoColor: Color = Color(0xFF0284C7),
  errorLight: Color = Color(0xFFBA1A1A),
  errorDark: Color = Color(0xFFFFB4AB),
): AppColorTheme {
  val light = lightColorScheme(
    primary = primaryLight,
    onPrimary = contrastOn(primaryLight),
    primaryContainer = primaryLight.copy(alpha = 0.16f).compositeOver(surfaceLight),
    onPrimaryContainer = onBgLight,
    secondary = secondaryLight,
    onSecondary = contrastOn(secondaryLight),
    secondaryContainer = secondaryLight.copy(alpha = 0.16f).compositeOver(surfaceLight),
    onSecondaryContainer = onBgLight,
    tertiary = tertiaryLight,
    onTertiary = contrastOn(tertiaryLight),
    tertiaryContainer = tertiaryLight.copy(alpha = 0.16f).compositeOver(surfaceLight),
    onTertiaryContainer = onBgLight,
    background = bgLight,
    onBackground = onBgLight,
    surface = surfaceLight,
    onSurface = onBgLight,
    surfaceVariant = surfaceVariantLight,
    onSurfaceVariant = onBgLight.copy(alpha = 0.74f),
    outline = outlineLight,
    outlineVariant = outlineLight.copy(alpha = 0.35f),
    error = errorLight,
    onError = Color.White,
  )

  val dark = darkColorScheme(
    primary = primaryDark,
    onPrimary = contrastOn(primaryDark),
    primaryContainer = primaryDark.copy(alpha = 0.24f).compositeOver(surfaceDark),
    onPrimaryContainer = onBgDark,
    secondary = secondaryDark,
    onSecondary = contrastOn(secondaryDark),
    secondaryContainer = secondaryDark.copy(alpha = 0.24f).compositeOver(surfaceDark),
    onSecondaryContainer = onBgDark,
    tertiary = tertiaryDark,
    onTertiary = contrastOn(tertiaryDark),
    tertiaryContainer = tertiaryDark.copy(alpha = 0.24f).compositeOver(surfaceDark),
    onTertiaryContainer = onBgDark,
    background = bgDark,
    onBackground = onBgDark,
    surface = surfaceDark,
    onSurface = onBgDark,
    surfaceVariant = surfaceVariantDark,
    onSurfaceVariant = onBgDark.copy(alpha = 0.78f),
    outline = outlineDark,
    outlineVariant = outlineDark.copy(alpha = 0.35f),
    error = errorDark,
    onError = Color(0xFF690005),
  )

  val lightSem = SemanticColors(
    success = successColor,
    onSuccess = contrastOn(successColor),
    warning = warningColor,
    onWarning = contrastOn(warningColor),
    info = infoColor,
    onInfo = contrastOn(infoColor),
    border = outlineLight.copy(alpha = 0.45f),
    chartPalette = listOf(primaryLight, secondaryLight, tertiaryLight, successColor, warningColor, infoColor),
    isOled = false,
  )

  val darkSuccess = if (successColor.luminance() < 0.3f) Color(0xFF4ADE80) else successColor
  val darkWarning = if (warningColor.luminance() < 0.4f) Color(0xFFFBBF24) else warningColor
  val darkInfo = if (infoColor.luminance() < 0.4f) Color(0xFF38BDF8) else infoColor

  val darkSem = SemanticColors(
    success = darkSuccess,
    onSuccess = contrastOn(darkSuccess),
    warning = darkWarning,
    onWarning = contrastOn(darkWarning),
    info = darkInfo,
    onInfo = contrastOn(darkInfo),
    border = outlineDark.copy(alpha = 0.45f),
    chartPalette = listOf(primaryDark, secondaryDark, tertiaryDark, darkSuccess, darkWarning, darkInfo),
    isOled = isOled,
  )

  return AppColorTheme(
    id = id,
    name = name,
    category = category,
    isDarkDefault = isDarkDefault,
    isOled = isOled,
    lightScheme = light,
    darkScheme = dark,
    lightSemantic = lightSem,
    darkSemantic = darkSem,
  )
}

private fun Color.compositeOver(background: Color): Color {
  val a = alpha
  val inv = 1f - a
  return Color(
    red = red * a + background.red * inv,
    green = green * a + background.green * inv,
    blue = blue * a + background.blue * inv,
    alpha = 1f,
  )
}

object ColorThemeRegistry {
  val themes: List<AppColorTheme> = listOf(
    buildTheme(
      id = "classic_light", name = "Classic Light", category = "Core", isDarkDefault = false,
      primaryLight = Color(0xFF3B5BDB), secondaryLight = Color(0xFF5C7CFA), tertiaryLight = Color(0xFF0CA678),
      primaryDark = Color(0xFF91A7FF), secondaryDark = Color(0xFFBAC8FF), tertiaryDark = Color(0xFF63E6BE),
    ),
    buildTheme(
      id = "classic_dark", name = "Classic Dark", category = "Core", isDarkDefault = true,
      primaryLight = Color(0xFF4263EB), secondaryLight = Color(0xFF748FFC), tertiaryLight = Color(0xFF15AABF),
      primaryDark = Color(0xFF829BFF), secondaryDark = Color(0xFFA5B4FC), tertiaryDark = Color(0xFF66D9E8),
      bgDark = Color(0xFF111318), surfaceDark = Color(0xFF1A1D24), surfaceVariantDark = Color(0xFF252A34),
    ),
    buildTheme(
      id = "pure_oled_black", name = "Pure OLED Black", category = "OLED", isDarkDefault = true, isOled = true,
      primaryLight = Color(0xFF2563EB), secondaryLight = Color(0xFF0891B2), tertiaryLight = Color(0xFF7C3AED),
      primaryDark = Color(0xFF60A5FA), secondaryDark = Color(0xFF22D3EE), tertiaryDark = Color(0xFFC084FC),
      bgDark = Color(0xFF000000), surfaceDark = Color(0xFF000000), surfaceVariantDark = Color(0xFF0D0F14),
      outlineDark = Color(0xFF3E4452),
    ),
    buildTheme(
      id = "midnight_navy", name = "Midnight Navy", category = "Cool", isDarkDefault = true,
      primaryLight = Color(0xFF1E3A8A), secondaryLight = Color(0xFF2563EB), tertiaryLight = Color(0xFFF59E0B),
      primaryDark = Color(0xFF93C5FD), secondaryDark = Color(0xFF60A5FA), tertiaryDark = Color(0xFFFCD34D),
      bgDark = Color(0xFF091124), surfaceDark = Color(0xFF101B36), surfaceVariantDark = Color(0xFF1B2B4F),
    ),
    buildTheme(
      id = "arctic_blue", name = "Arctic Blue", category = "Cool", isDarkDefault = false,
      primaryLight = Color(0xFF0284C7), secondaryLight = Color(0xFF38BDF8), tertiaryLight = Color(0xFF6366F1),
      bgLight = Color(0xFFF0F9FF), surfaceLight = Color(0xFFFFFFFF), surfaceVariantLight = Color(0xFFE0F2FE),
      primaryDark = Color(0xFF7DD3FC), secondaryDark = Color(0xFF38BDF8), tertiaryDark = Color(0xFFA5B4FC),
      bgDark = Color(0xFF081826), surfaceDark = Color(0xFF0E2336), surfaceVariantDark = Color(0xFF16324B),
    ),
    buildTheme(
      id = "ocean_teal", name = "Ocean Teal", category = "Cool", isDarkDefault = false,
      primaryLight = Color(0xFF0F766E), secondaryLight = Color(0xFF14B8A6), tertiaryLight = Color(0xFF0284C7),
      bgLight = Color(0xFFF0FDFA), surfaceLight = Color(0xFFFFFFFF), surfaceVariantLight = Color(0xFFCCFBF1),
      primaryDark = Color(0xFF5EEAD4), secondaryDark = Color(0xFF2DD4BF), tertiaryDark = Color(0xFF7DD3FC),
      bgDark = Color(0xFF061B1A), surfaceDark = Color(0xFF0B2726), surfaceVariantDark = Color(0xFF133A38),
    ),
    buildTheme(
      id = "deep_cobalt", name = "Deep Cobalt", category = "Cool", isDarkDefault = true,
      primaryLight = Color(0xFF1D4ED8), secondaryLight = Color(0xFF3B82F6), tertiaryLight = Color(0xFFEC4899),
      primaryDark = Color(0xFF60A5FA), secondaryDark = Color(0xFF93C5FD), tertiaryDark = Color(0xFFF472B6),
      bgDark = Color(0xFF0A1433), surfaceDark = Color(0xFF111F4D), surfaceVariantDark = Color(0xFF1B2E6B),
    ),
    buildTheme(
      id = "emerald_green", name = "Emerald Green", category = "Nature", isDarkDefault = false,
      primaryLight = Color(0xFF047857), secondaryLight = Color(0xFF10B981), tertiaryLight = Color(0xFF0D9488),
      bgLight = Color(0xFFECFDF5), surfaceLight = Color(0xFFFFFFFF), surfaceVariantLight = Color(0xFFD1FAE5),
      primaryDark = Color(0xFF34D399), secondaryDark = Color(0xFF6EE7B7), tertiaryDark = Color(0xFF5EEAD4),
      bgDark = Color(0xFF041A12), surfaceDark = Color(0xFF09281D), surfaceVariantDark = Color(0xFF103B2C),
    ),
    buildTheme(
      id = "forest_green", name = "Forest Green", category = "Nature", isDarkDefault = true,
      primaryLight = Color(0xFF166534), secondaryLight = Color(0xFF22C55E), tertiaryLight = Color(0xFFCA8A04),
      primaryDark = Color(0xFF86EFAC), secondaryDark = Color(0xFF4ADE80), tertiaryDark = Color(0xFFFACC15),
      bgDark = Color(0xFF0A1910), surfaceDark = Color(0xFF122619), surfaceVariantDark = Color(0xFF1C3826),
    ),
    buildTheme(
      id = "sage", name = "Sage", category = "Nature", isDarkDefault = false,
      primaryLight = Color(0xFF4D6B53), secondaryLight = Color(0xFF729178), tertiaryLight = Color(0xFFA47148),
      bgLight = Color(0xFFF4F7F3), surfaceLight = Color(0xFFFBFCFA), surfaceVariantLight = Color(0xFFE4ECE2),
      primaryDark = Color(0xFFA7C9AE), secondaryDark = Color(0xFF8FB396), tertiaryDark = Color(0xFFDDB892),
      bgDark = Color(0xFF131914), surfaceDark = Color(0xFF1B241D), surfaceVariantDark = Color(0xFF273329),
    ),
    buildTheme(
      id = "mint", name = "Mint", category = "Nature", isDarkDefault = false,
      primaryLight = Color(0xFF0D9488), secondaryLight = Color(0xFF2DD4BF), tertiaryLight = Color(0xFF38BDF8),
      bgLight = Color(0xFFF2FBF9), surfaceLight = Color(0xFFFFFFFF), surfaceVariantLight = Color(0xFFD8F5EE),
      primaryDark = Color(0xFF70F3DC), secondaryDark = Color(0xFF99F6E4), tertiaryDark = Color(0xFF7DD3FC),
      bgDark = Color(0xFF091B18), surfaceDark = Color(0xFF102824), surfaceVariantDark = Color(0xFF193B35),
    ),
    buildTheme(
      id = "lavender", name = "Lavender", category = "Pastel", isDarkDefault = false,
      primaryLight = Color(0xFF6D28D9), secondaryLight = Color(0xFF8B5CF6), tertiaryLight = Color(0xFFEC4899),
      bgLight = Color(0xFFF7F5FF), surfaceLight = Color(0xFFFFFFFF), surfaceVariantLight = Color(0xFFEDE9FE),
      primaryDark = Color(0xFFC4B5FD), secondaryDark = Color(0xFFA78BFA), tertiaryDark = Color(0xFFF9A8D4),
      bgDark = Color(0xFF161124), surfaceDark = Color(0xFF201933), surfaceVariantDark = Color(0xFF2D2347),
    ),
    buildTheme(
      id = "soft_lilac", name = "Soft Lilac", category = "Pastel", isDarkDefault = false,
      primaryLight = Color(0xFF7E22CE), secondaryLight = Color(0xFFC084FC), tertiaryLight = Color(0xFFF472B6),
      bgLight = Color(0xFFFAF5FF), surfaceLight = Color(0xFFFFFFFF), surfaceVariantLight = Color(0xFFF3E8FF),
      primaryDark = Color(0xFFD8B4FE), secondaryDark = Color(0xFFE9D5FF), tertiaryDark = Color(0xFFFBCFE8),
      bgDark = Color(0xFF191221), surfaceDark = Color(0xFF241A2E), surfaceVariantDark = Color(0xFF322440),
    ),
    buildTheme(
      id = "rose_quartz", name = "Rose Quartz", category = "Pastel", isDarkDefault = false,
      primaryLight = Color(0xFFBE185D), secondaryLight = Color(0xFFF43F5E), tertiaryLight = Color(0xFF9333EA),
      bgLight = Color(0xFFFFF5F7), surfaceLight = Color(0xFFFFFFFF), surfaceVariantLight = Color(0xFFFCE7F3),
      primaryDark = Color(0xFFF9A8D4), secondaryDark = Color(0xFFFDA4AF), tertiaryDark = Color(0xFFD8B4FE),
      bgDark = Color(0xFF211017), surfaceDark = Color(0xFF2E1720), surfaceVariantDark = Color(0xFF42212E),
    ),
    buildTheme(
      id = "peach", name = "Peach", category = "Warm", isDarkDefault = false,
      primaryLight = Color(0xFFC2410C), secondaryLight = Color(0xFFFB923C), tertiaryLight = Color(0xFFE11D48),
      bgLight = Color(0xFFFFF7F2), surfaceLight = Color(0xFFFFFFFF), surfaceVariantLight = Color(0xFFFFEDD5),
      primaryDark = Color(0xFFFDBA74), secondaryDark = Color(0xFFFED7AA), tertiaryDark = Color(0xFFFDA4AF),
      bgDark = Color(0xFF21140E), surfaceDark = Color(0xFF2E1C14), surfaceVariantDark = Color(0xFF42281D),
    ),
    buildTheme(
      id = "coral", name = "Coral", category = "Warm", isDarkDefault = false,
      primaryLight = Color(0xFFE11D48), secondaryLight = Color(0xFFFB7185), tertiaryLight = Color(0xFFF59E0B),
      bgLight = Color(0xFFFFF5F6), surfaceLight = Color(0xFFFFFFFF), surfaceVariantLight = Color(0xFFFFE4E6),
      primaryDark = Color(0xFFFB7185), secondaryDark = Color(0xFFFDA4AF), tertiaryDark = Color(0xFFFCD34D),
      bgDark = Color(0xFF210F14), surfaceDark = Color(0xFF2E151C), surfaceVariantDark = Color(0xFF421F29),
    ),
    buildTheme(
      id = "sunset", name = "Sunset", category = "Warm", isDarkDefault = false,
      primaryLight = Color(0xFFEA580C), secondaryLight = Color(0xFFDB2777), tertiaryLight = Color(0xFF7C3AED),
      bgLight = Color(0xFFFFF8F3), surfaceLight = Color(0xFFFFFFFF), surfaceVariantLight = Color(0xFFFFE8D9),
      primaryDark = Color(0xFFFB923C), secondaryDark = Color(0xFFF472B6), tertiaryDark = Color(0xFFA78BFA),
      bgDark = Color(0xFF1F1118), surfaceDark = Color(0xFF2B1821), surfaceVariantDark = Color(0xFF3E2230),
    ),
    buildTheme(
      id = "ember", name = "Ember", category = "Warm", isDarkDefault = true,
      primaryLight = Color(0xFFB91C1C), secondaryLight = Color(0xFFEA580C), tertiaryLight = Color(0xFFD97706),
      primaryDark = Color(0xFFF87171), secondaryDark = Color(0xFFFB923C), tertiaryDark = Color(0xFFFBBF24),
      bgDark = Color(0xFF1A0D0C), surfaceDark = Color(0xFF261311), surfaceVariantDark = Color(0xFF381D19),
    ),
    buildTheme(
      id = "amber", name = "Amber", category = "Warm", isDarkDefault = false,
      primaryLight = Color(0xFFB45309), secondaryLight = Color(0xFFF59E0B), tertiaryLight = Color(0xFF0F766E),
      bgLight = Color(0xFFFFFBEB), surfaceLight = Color(0xFFFFFFFF), surfaceVariantLight = Color(0xFFFEF3C7),
      primaryDark = Color(0xFFFBBF24), secondaryDark = Color(0xFFFCD34D), tertiaryDark = Color(0xFF5EEAD4),
      bgDark = Color(0xFF1C1608), surfaceDark = Color(0xFF29200D), surfaceVariantDark = Color(0xFF3D3014),
    ),
    buildTheme(
      id = "solarized_light", name = "Solarized Light", category = "Developer", isDarkDefault = false,
      primaryLight = Color(0xFF268BD2), secondaryLight = Color(0xFF2AA198), tertiaryLight = Color(0xFFB58900),
      bgLight = Color(0xFFFDF6E3), surfaceLight = Color(0xFFEEE8D5), surfaceVariantLight = Color(0xFFE3DCC6),
      onBgLight = Color(0xFF073642), outlineLight = Color(0xFF93A1A1),
      primaryDark = Color(0xFF268BD2), secondaryDark = Color(0xFF2AA198), tertiaryDark = Color(0xFFB58900),
      bgDark = Color(0xFF002B36), surfaceDark = Color(0xFF073642), surfaceVariantDark = Color(0xFF0E4554),
      onBgDark = Color(0xFFEEE8D5), outlineDark = Color(0xFF586E75),
    ),
    buildTheme(
      id = "solarized_dark", name = "Solarized Dark", category = "Developer", isDarkDefault = true,
      primaryLight = Color(0xFF268BD2), secondaryLight = Color(0xFF2AA198), tertiaryLight = Color(0xFFCB4B16),
      bgLight = Color(0xFFFDF6E3), surfaceLight = Color(0xFFEEE8D5), surfaceVariantLight = Color(0xFFE3DCC6),
      onBgLight = Color(0xFF073642),
      primaryDark = Color(0xFF3DA0E3), secondaryDark = Color(0xFF2AA198), tertiaryDark = Color(0xFFCB4B16),
      bgDark = Color(0xFF002B36), surfaceDark = Color(0xFF073642), surfaceVariantDark = Color(0xFF0D4453),
      onBgDark = Color(0xFFEEE8D5), outlineDark = Color(0xFF657B83),
    ),
    buildTheme(
      id = "nord_frost", name = "Nord Frost", category = "Developer", isDarkDefault = true,
      primaryLight = Color(0xFF5E81AC), secondaryLight = Color(0xFF81A1C1), tertiaryLight = Color(0xFF88C0D0),
      bgLight = Color(0xFFECEFF4), surfaceLight = Color(0xFFE5E9F0), surfaceVariantLight = Color(0xFFD8DEE9),
      onBgLight = Color(0xFF2E3440),
      primaryDark = Color(0xFF88C0D0), secondaryDark = Color(0xFF81A1C1), tertiaryDark = Color(0xFFA3BE8C),
      bgDark = Color(0xFF2E3440), surfaceDark = Color(0xFF3B4252), surfaceVariantDark = Color(0xFF434C5E),
      onBgDark = Color(0xFFECEFF4), outlineDark = Color(0xFF6B768C),
    ),
    buildTheme(
      id = "dracula_dark", name = "Dracula-Inspired Dark", category = "Developer", isDarkDefault = true,
      primaryLight = Color(0xFF7C3AED), secondaryLight = Color(0xFFDB2777), tertiaryLight = Color(0xFF059669),
      primaryDark = Color(0xFFBD93F9), secondaryDark = Color(0xFFFF79C6), tertiaryDark = Color(0xFF50FA7B),
      bgDark = Color(0xFF282A36), surfaceDark = Color(0xFF303341), surfaceVariantDark = Color(0xFF44475A),
      onBgDark = Color(0xFFF8F8F2), outlineDark = Color(0xFF6272A4),
    ),
    buildTheme(
      id = "gruvbox_warm", name = "Gruvbox-Inspired Warm", category = "Developer", isDarkDefault = true,
      primaryLight = Color(0xFFD65D0E), secondaryLight = Color(0xFF98971A), tertiaryLight = Color(0xFFD79921),
      bgLight = Color(0xFFFBF1C7), surfaceLight = Color(0xFFF2E5BC), surfaceVariantLight = Color(0xFFEBDBB2),
      onBgLight = Color(0xFF3C3836),
      primaryDark = Color(0xFFFE8019), secondaryDark = Color(0xFFB8BB26), tertiaryDark = Color(0xFFFABD2F),
      bgDark = Color(0xFF282828), surfaceDark = Color(0xFF32302F), surfaceVariantDark = Color(0xFF3C3836),
      onBgDark = Color(0xFFEBDBB2), outlineDark = Color(0xFF928374),
    ),
    buildTheme(
      id = "monochrome", name = "Monochrome", category = "Neutral", isDarkDefault = false,
      primaryLight = Color(0xFF18181B), secondaryLight = Color(0xFF52525B), tertiaryLight = Color(0xFF71717A),
      bgLight = Color(0xFFFAFAFA), surfaceLight = Color(0xFFFFFFFF), surfaceVariantLight = Color(0xFFE4E4E7),
      primaryDark = Color(0xFFF4F4F5), secondaryDark = Color(0xFFD4D4D8), tertiaryDark = Color(0xFFA1A1AA),
      bgDark = Color(0xFF09090B), surfaceDark = Color(0xFF18181B), surfaceVariantDark = Color(0xFF27272A),
    ),
    buildTheme(
      id = "graphite", name = "Graphite", category = "Neutral", isDarkDefault = true,
      primaryLight = Color(0xFF334155), secondaryLight = Color(0xFF475569), tertiaryLight = Color(0xFF0EA5E9),
      bgLight = Color(0xFFF1F5F9), surfaceLight = Color(0xFFFFFFFF), surfaceVariantLight = Color(0xFFE2E8F0),
      primaryDark = Color(0xFFCBD5E1), secondaryDark = Color(0xFF94A3B8), tertiaryDark = Color(0xFF38BDF8),
      bgDark = Color(0xFF14171C), surfaceDark = Color(0xFF1E232B), surfaceVariantDark = Color(0xFF2A313C),
    ),
    buildTheme(
      id = "sandstone", name = "Sandstone", category = "Neutral", isDarkDefault = false,
      primaryLight = Color(0xFF8C5A3C), secondaryLight = Color(0xFFB07D58), tertiaryLight = Color(0xFF5A7D6C),
      bgLight = Color(0xFFF7F2EB), surfaceLight = Color(0xFFFCF9F5), surfaceVariantLight = Color(0xFFECE2D5),
      onBgLight = Color(0xFF2C221B),
      primaryDark = Color(0xFFE3B28E), secondaryDark = Color(0xFFC99672), tertiaryDark = Color(0xFF91B8A5),
      bgDark = Color(0xFF1C1612), surfaceDark = Color(0xFF261E18), surfaceVariantDark = Color(0xFF362B23),
    ),
    buildTheme(
      id = "cream_paper", name = "Cream Paper", category = "Neutral", isDarkDefault = false,
      primaryLight = Color(0xFF5B4636), secondaryLight = Color(0xFF8B6F4E), tertiaryLight = Color(0xFF2E6F6D),
      bgLight = Color(0xFFFAF6EE), surfaceLight = Color(0xFFFFFCF7), surfaceVariantLight = Color(0xFFF0E8D9),
      onBgLight = Color(0xFF2A2118),
      primaryDark = Color(0xFFDCC7AA), secondaryDark = Color(0xFFB89E7E), tertiaryDark = Color(0xFF7AC2BF),
      bgDark = Color(0xFF1B1712), surfaceDark = Color(0xFF252019), surfaceVariantDark = Color(0xFF332C23),
    ),
    buildTheme(
      id = "high_contrast_light", name = "High-Contrast Light", category = "Accessibility", isDarkDefault = false,
      primaryLight = Color(0xFF0033CC), secondaryLight = Color(0xFF660099), tertiaryLight = Color(0xFF006633),
      bgLight = Color(0xFFFFFFFF), surfaceLight = Color(0xFFFFFFFF), surfaceVariantLight = Color(0xFFE8ECF4),
      onBgLight = Color(0xFF000000), outlineLight = Color(0xFF000000),
      primaryDark = Color(0xFF66B2FF), secondaryDark = Color(0xFFFF80FF), tertiaryDark = Color(0xFF66FF99),
      bgDark = Color(0xFF000000), surfaceDark = Color(0xFF000000), surfaceVariantDark = Color(0xFF141414),
      onBgDark = Color(0xFFFFFFFF), outlineDark = Color(0xFFFFFFFF),
    ),
    buildTheme(
      id = "high_contrast_dark", name = "High-Contrast Dark", category = "Accessibility", isDarkDefault = true, isOled = true,
      primaryLight = Color(0xFF0044CC), secondaryLight = Color(0xFF8800AA), tertiaryLight = Color(0xFF007744),
      bgLight = Color(0xFFFFFFFF), surfaceLight = Color(0xFFFFFFFF), surfaceVariantLight = Color(0xFFEAEAEA),
      onBgLight = Color(0xFF000000), outlineLight = Color(0xFF000000),
      primaryDark = Color(0xFFFFFF00), secondaryDark = Color(0xFF00FFFF), tertiaryDark = Color(0xFF00FF66),
      bgDark = Color(0xFF000000), surfaceDark = Color(0xFF000000), surfaceVariantDark = Color(0xFF121212),
      onBgDark = Color(0xFFFFFFFF), outlineDark = Color(0xFFFFFFFF),
    ),
    buildTheme(
      id = "cyber_neon", name = "Cyber Neon", category = "Neon", isDarkDefault = true,
      primaryLight = Color(0xFFD900FF), secondaryLight = Color(0xFF00B8D4), tertiaryLight = Color(0xFFFF2A6D),
      primaryDark = Color(0xFF00F5D4), secondaryDark = Color(0xFFFF2A85), tertiaryDark = Color(0xFFB5179E),
      bgDark = Color(0xFF090814), surfaceDark = Color(0xFF121024), surfaceVariantDark = Color(0xFF1E1A3B),
      onBgDark = Color(0xFFF3F6FF), outlineDark = Color(0xFF00F5D4),
    ),
    buildTheme(
      id = "retro_terminal_green", name = "Retro Terminal Green", category = "Neon", isDarkDefault = true, isOled = true,
      primaryLight = Color(0xFF007A29), secondaryLight = Color(0xFF00A838), tertiaryLight = Color(0xFF5C8001),
      bgLight = Color(0xFFF2FBF4), surfaceLight = Color(0xFFFFFFFF), surfaceVariantLight = Color(0xFFDDF5E3),
      primaryDark = Color(0xFF39FF14), secondaryDark = Color(0xFF00E676), tertiaryDark = Color(0xFFAEEA00),
      bgDark = Color(0xFF020B04), surfaceDark = Color(0xFF051408), surfaceVariantDark = Color(0xFF0B2410),
      onBgDark = Color(0xFFC8FFD4), outlineDark = Color(0xFF22C55E),
    ),
  )

  fun findById(id: String): AppColorTheme = themes.firstOrNull { it.id == id } ?: themes.first()
}
