package com.example.features

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.BuildConfig
import com.example.core.catalog.ToolCategory
import com.example.core.catalog.ToolRegistry
import com.example.core.data.DashboardSection
import com.example.core.design.AnimationIntensity
import com.example.core.design.ColorThemeRegistry
import com.example.core.design.DensityMode
import com.example.core.design.InterfaceStyleRegistry
import com.example.core.design.LocalIsDarkTheme
import com.example.core.design.OmniButton
import com.example.core.design.OmniCard
import com.example.core.design.OmniIconFrame
import com.example.core.design.OmniKitTheme
import com.example.core.design.OmniOutlinedButton
import com.example.core.design.OmniSectionHeader
import com.example.core.design.StyleFontChoice
import com.example.core.design.ThemeMode

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun InterfaceStyleGalleryScreen(vm: MainViewModel) {
  val prefs by vm.prefs.collectAsStateWithLifecycle()
  val currentStyleId = prefs.appearance.styleId
  var query by remember { mutableStateOf("") }
  var selectedCat by remember { mutableStateOf("All") }

  val categories = remember { listOf("All") + InterfaceStyleRegistry.styles.map { it.category }.distinct() }
  val filtered = remember(query, selectedCat) {
    InterfaceStyleRegistry.styles.filter { s ->
      (selectedCat == "All" || s.category == selectedCat) &&
        (query.isBlank() || s.name.contains(query, ignoreCase = true) || s.description.contains(query, ignoreCase = true))
    }
  }

  LazyColumn(
    modifier = Modifier.fillMaxSize().padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    item {
      OmniCard {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
          Column(modifier = Modifier.weight(1f)) {
            Text("50 Independent Interface Styles", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text("Current Style: ${InterfaceStyleRegistry.findById(currentStyleId).name} (Theme remains ${ColorThemeRegistry.findById(prefs.appearance.themeId).name})", style = MaterialTheme.typography.bodySmall)
          }
          IconButton(onClick = { vm.updateAppearance { it.copy(styleId = "material_you", fontOverride = null, cornerOverrideDp = null) } }) {
            Icon(Icons.Default.Refresh, contentDescription = "Restore default style")
          }
        }
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
          value = query,
          onValueChange = { query = it },
          label = { Text("Search 50 interface styles...") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("style_search_input"),
        )
        Spacer(Modifier.height(8.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
          categories.forEach { c ->
            FilterChip(selected = selectedCat == c, onClick = { selectedCat = c }, label = { Text(c) })
          }
        }
      }
    }

    items(filtered, key = { it.id }) { style ->
      val selected = style.id == currentStyleId
      OmniKitTheme(config = prefs.appearance.copy(styleId = style.id, fontOverride = null, cornerOverrideDp = null)) {
        OmniCard(
          onClick = { vm.updateAppearance { it.copy(styleId = style.id) } },
          modifier = Modifier.testTag("style_item_${style.id}"),
        ) {
          Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
              OmniIconFrame(icon = Icons.Default.Style, contentDescription = style.name)
              Spacer(Modifier.width(10.dp))
              Column {
                Text(style.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text("${style.category} • ${style.surfaceTreatment.name.lowercase().replace('_', ' ')}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
              }
            }
            if (selected) {
              Icon(Icons.Default.CheckCircle, contentDescription = "Active style", tint = MaterialTheme.colorScheme.primary)
            }
          }
          Spacer(Modifier.height(6.dp))
          Text(style.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
          Spacer(Modifier.height(8.dp))
          Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(
              "Radius ${style.cardCornerRadius.value.toInt()}dp • Border ${style.borderWidth.value}dp",
              style = MaterialTheme.typography.labelSmall,
            )
            OmniButton(onClick = { vm.updateAppearance { it.copy(styleId = style.id) } }) {
              Text(if (selected) "Applied" else "Apply")
            }
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ColorThemeGalleryScreen(vm: MainViewModel) {
  val prefs by vm.prefs.collectAsStateWithLifecycle()
  val app = prefs.appearance
  val isDarkNow = LocalIsDarkTheme.current
  var query by remember { mutableStateOf("") }
  var selectedCat by remember { mutableStateOf("All") }

  val categories = remember { listOf("All") + ColorThemeRegistry.themes.map { it.category }.distinct() }
  val filtered = remember(query, selectedCat) {
    ColorThemeRegistry.themes.filter { t ->
      (selectedCat == "All" || t.category == selectedCat) &&
        (query.isBlank() || t.name.contains(query, ignoreCase = true) || t.category.contains(query, ignoreCase = true))
    }
  }

  LazyColumn(
    modifier = Modifier.fillMaxSize().padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    item {
      OmniCard {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
          Column(modifier = Modifier.weight(1f)) {
            Text("${ColorThemeRegistry.themes.size} Built-In Colour Themes", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text("Style stays '${InterfaceStyleRegistry.findById(app.styleId).name}' while palette changes.", style = MaterialTheme.typography.bodySmall)
          }
          IconButton(onClick = { vm.updateAppearance { it.copy(themeId = "classic_light", themeMode = ThemeMode.SYSTEM, useDynamicColor = false) } }) {
            Icon(Icons.Default.Refresh, contentDescription = "Restore default colour theme")
          }
        }
        Spacer(Modifier.height(8.dp))
        Text("Light / Dark Mode", style = MaterialTheme.typography.labelLarge)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          ThemeMode.entries.forEach { m ->
            FilterChip(
              selected = app.themeMode == m,
              onClick = { vm.updateAppearance { it.copy(themeMode = m) } },
              label = { Text(m.label) },
              modifier = Modifier.testTag("theme_mode_${m.name}"),
            )
          }
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
          Spacer(Modifier.height(6.dp))
          Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Android 12+ Material You Dynamic Color")
            Switch(
              checked = app.useDynamicColor,
              onCheckedChange = { enabled -> vm.updateAppearance { it.copy(useDynamicColor = enabled) } },
            )
          }
        }
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
          value = query,
          onValueChange = { query = it },
          label = { Text("Search colour themes...") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("theme_search_input"),
        )
        Spacer(Modifier.height(6.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          categories.forEach { c ->
            FilterChip(selected = selectedCat == c, onClick = { selectedCat = c }, label = { Text(c) })
          }
        }
      }
    }

    items(filtered, key = { it.id }) { theme ->
      val scheme = theme.resolveScheme(isDarkNow)
      val selected = app.themeId == theme.id && !app.useDynamicColor
      OmniCard(
        onClick = { vm.updateAppearance { it.copy(themeId = theme.id, useDynamicColor = false) } },
        accentColor = scheme.primary,
        modifier = Modifier.testTag("theme_item_${theme.id}"),
      ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
          Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
              listOf(scheme.background, scheme.surface, scheme.primary, scheme.secondary, scheme.tertiary).forEach { c ->
                Box(
                  modifier = Modifier
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(c)
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape),
                )
              }
            }
            Spacer(Modifier.width(10.dp))
            Column {
              Text(theme.name, fontWeight = FontWeight.Bold)
              Text(
                theme.category + if (theme.isOled) " • Pure #000000 OLED" else "",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
          if (selected) {
            Icon(Icons.Default.CheckCircle, contentDescription = "Active theme", tint = MaterialTheme.colorScheme.primary)
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AppearancePlaygroundScreen(
  vm: MainViewModel,
  onOpenStyles: () -> Unit,
  onOpenThemes: () -> Unit,
  onOpenDashboardCustomize: () -> Unit,
) {
  val prefs by vm.prefs.collectAsStateWithLifecycle()
  val app = prefs.appearance
  val currentStyle = InterfaceStyleRegistry.findById(app.styleId)
  val currentTheme = ColorThemeRegistry.findById(app.themeId)

  Column(
    modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    OmniCard {
      OmniSectionHeader("Style × Theme Live Preview")
      Spacer(Modifier.height(6.dp))
      Text("Style: ${currentStyle.name}  •  Theme: ${currentTheme.name}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
      Spacer(Modifier.height(8.dp))
      Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OmniButton(onClick = onOpenStyles, modifier = Modifier.weight(1f).testTag("open_styles_gallery")) {
          Icon(Icons.Default.Style, contentDescription = null)
          Spacer(Modifier.width(4.dp))
          Text("50 Styles")
        }
        OmniOutlinedButton(onClick = onOpenThemes, modifier = Modifier.weight(1f).testTag("open_themes_gallery")) {
          Icon(Icons.Default.Palette, contentDescription = null)
          Spacer(Modifier.width(4.dp))
          Text("32 Themes")
        }
      }
      Spacer(Modifier.height(8.dp))
      OmniOutlinedButton(
        onClick = {
          val randStyle = InterfaceStyleRegistry.styles.random().id
          val randTheme = ColorThemeRegistry.themes.random().id
          vm.updateAppearance { it.copy(styleId = randStyle, themeId = randTheme, useDynamicColor = false) }
        },
        modifier = Modifier.fillMaxWidth(),
      ) { Text("Surprise Me (Random Style × Theme)") }
    }

    OmniCard {
      OmniSectionHeader("Typography & Shape Tuning")
      Spacer(Modifier.height(6.dp))
      Text("Font Family Override", style = MaterialTheme.typography.labelLarge)
      FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        FilterChip(
          selected = app.fontOverride == null,
          onClick = { vm.updateAppearance { it.copy(fontOverride = null) } },
          label = { Text("Style Default") },
        )
        StyleFontChoice.entries.forEach { f ->
          FilterChip(
            selected = app.fontOverride == f,
            onClick = { vm.updateAppearance { it.copy(fontOverride = f) } },
            label = { Text(f.label) },
          )
        }
      }
      Spacer(Modifier.height(8.dp))
      Text("Text Scale: ${"%.2f".format(app.fontScale)}×")
      Slider(
        value = app.fontScale,
        onValueChange = { s -> vm.updateAppearance { it.copy(fontScale = s) } },
        valueRange = 0.85f..1.35f,
      )
      Text("Corner Radius Override: ${app.cornerOverrideDp?.toInt()?.let { "${it}dp" } ?: "Style Default"}")
      Slider(
        value = app.cornerOverrideDp ?: currentStyle.cardCornerRadius.value,
        onValueChange = { c -> vm.updateAppearance { it.copy(cornerOverrideDp = c) } },
        valueRange = 0f..32f,
      )
      if (app.cornerOverrideDp != null) {
        TextButton(onClick = { vm.updateAppearance { it.copy(cornerOverrideDp = null) } }) {
          Text("Reset Corner Override")
        }
      }
    }

    OmniCard {
      OmniSectionHeader("Density & Motion")
      Spacer(Modifier.height(6.dp))
      Text("Layout Density", style = MaterialTheme.typography.labelLarge)
      FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        DensityMode.entries.forEach { d ->
          FilterChip(selected = app.densityMode == d, onClick = { vm.updateAppearance { it.copy(densityMode = d) } }, label = { Text(d.label) })
        }
      }
      Spacer(Modifier.height(6.dp))
      Text("Animation Intensity", style = MaterialTheme.typography.labelLarge)
      FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        AnimationIntensity.entries.forEach { a ->
          FilterChip(selected = app.animationIntensity == a, onClick = { vm.updateAppearance { it.copy(animationIntensity = a) } }, label = { Text(a.label) })
        }
      }
      Spacer(Modifier.height(6.dp))
      Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text("Haptic Touch Feedback")
        Switch(checked = app.hapticsEnabled, onCheckedChange = { h -> vm.updateAppearance { it.copy(hapticsEnabled = h) } })
      }
      Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text("UI Sound Feedback")
        Switch(checked = app.soundFeedbackEnabled, onCheckedChange = { s -> vm.updateAppearance { it.copy(soundFeedbackEnabled = s) } })
      }
      Spacer(Modifier.height(8.dp))
      OmniOutlinedButton(onClick = onOpenDashboardCustomize, modifier = Modifier.fillMaxWidth()) {
        Icon(Icons.Default.Tune, contentDescription = null)
        Spacer(Modifier.width(6.dp))
        Text("Customize Home Layout, Shortcuts & Hidden Tools")
      }
    }
  }
}

@Composable
fun DashboardCustomizeScreen(vm: MainViewModel) {
  val prefs by vm.prefs.collectAsStateWithLifecycle()

  LazyColumn(
    modifier = Modifier.fillMaxSize().padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    item {
      OmniCard {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
          Text("Dashboard Section Order", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
          TextButton(onClick = { vm.restoreDefaultLayout() }) { Text("Restore Defaults") }
        }
        Spacer(Modifier.height(6.dp))
        prefs.dashboardSectionOrder.forEach { secId ->
          val sec = DashboardSection.entries.firstOrNull { it.id == secId } ?: return@forEach
          Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(sec.label, style = MaterialTheme.typography.bodyMedium)
            Row {
              IconButton(onClick = { vm.moveDashboardSection(secId, up = true) }) {
                Icon(Icons.Default.ArrowUpward, contentDescription = "Move up")
              }
              IconButton(onClick = { vm.moveDashboardSection(secId, up = false) }) {
                Icon(Icons.Default.ArrowDownward, contentDescription = "Move down")
              }
            }
          }
        }
      }
    }

    item {
      OmniCard {
        OmniSectionHeader("Show / Hide Categories")
        Spacer(Modifier.height(6.dp))
        ToolCategory.entries.forEach { cat ->
          val visible = cat.id !in prefs.hiddenCategoryIds
          Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(cat.title, modifier = Modifier.weight(1f))
            Switch(checked = visible, onCheckedChange = { vm.toggleHiddenCategory(cat.id) })
          }
        }
      }
    }

    item {
      OmniCard {
        OmniSectionHeader("Quick Shortcuts & Hidden Tools")
        Text("Tap switches to pin up to 8 shortcuts or hide individual tools.", style = MaterialTheme.typography.bodySmall)
      }
    }

    items(ToolRegistry.tools, key = { it.id }) { tool ->
      val pinned = tool.id in prefs.quickShortcutIds
      val hidden = tool.id in prefs.hiddenToolIds
      OmniCard(padding = 10.dp) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
          Column(modifier = Modifier.weight(1f)) {
            Text(tool.title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
            Text(tool.category.title, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
          }
          TextButton(onClick = { vm.toggleQuickShortcut(tool.id) }) {
            Text(if (pinned) "Pinned ✓" else "Pin")
          }
          TextButton(onClick = { vm.toggleHiddenTool(tool.id) }) {
            Text(if (hidden) "Hidden" else "Visible")
          }
        }
      }
    }
  }
}

@Composable
fun AppSettingsScreen(
  vm: MainViewModel,
  onOpenAppearance: () -> Unit,
  onOpenAbout: () -> Unit,
) {
  val prefs by vm.prefs.collectAsStateWithLifecycle()

  Column(
    modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    OmniCard {
      OmniSectionHeader("Appearance & Workspace")
      Spacer(Modifier.height(8.dp))
      OmniButton(onClick = onOpenAppearance, modifier = Modifier.fillMaxWidth().testTag("settings_open_appearance")) {
        Text("Style, Theme & Layout Playground")
      }
      Spacer(Modifier.height(8.dp))
      OmniOutlinedButton(onClick = onOpenAbout, modifier = Modifier.fillMaxWidth().testTag("settings_open_about")) {
        Text("About OmniKit & Credits")
      }
    }

    OmniCard {
      OmniSectionHeader("Local History & Data Controls")
      Spacer(Modifier.height(6.dp))
      Text("Search entries: ${prefs.searchHistory.size} • Recent tools: ${prefs.recentIds.size}", style = MaterialTheme.typography.bodySmall)
      Spacer(Modifier.height(8.dp))
      Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OmniOutlinedButton(onClick = { vm.clearSearchHistory() }, modifier = Modifier.weight(1f)) {
          Text("Clear Search")
        }
        OmniOutlinedButton(onClick = { vm.clearCalcHistory() }, modifier = Modifier.weight(1f)) {
          Text("Clear Calc History")
        }
      }
      Spacer(Modifier.height(8.dp))
      OmniOutlinedButton(onClick = { vm.clearUsageHistory() }, modifier = Modifier.fillMaxWidth()) {
        Text("Clear Recent & Usage History")
      }
    }

    OmniCard {
      OmniSectionHeader("Permissions & Offline Privacy")
      Spacer(Modifier.height(6.dp))
      Text(
        "• Camera: Optional — used only when opening Torch or QR/Barcode Scanner.\n" +
          "• Microphone: Optional — used only while Sound Level Detector is open.\n" +
          "• Notifications: Optional — alerts when timers finish.\n" +
          "• Storage: Uses Android Photo Picker & Storage Access Framework — zero broad storage access.\n" +
          "• Network: Used only if you explicitly tap Refresh Live Rates in Currency Converter.",
        style = MaterialTheme.typography.bodySmall,
      )
    }
  }
}

@Composable
fun AboutScreen() {
  val libraries = remember {
    listOf(
      "Jetpack Compose, Material 3 & Material Icons Extended" to "Apache License 2.0",
      "AndroidX Navigation, Room, DataStore & WorkManager" to "Apache License 2.0",
      "AndroidX CameraX & ExifInterface" to "Apache License 2.0",
      "Google ML Kit Barcode Scanning" to "Google APIs Terms of Service",
      "ZXing Core (QR & Barcode Encoding)" to "Apache License 2.0",
      "PdfBox-Android (Local PDF Processing)" to "Apache License 2.0",
      "Coil Image Loading, OkHttp & Retrofit" to "Apache License 2.0",
    )
  }

  Column(
    modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    OmniCard {
      Text("OmniKit", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
      Spacer(Modifier.height(6.dp))
      Text(
        "A comprehensive collection of everyday calculators, converters, generators, text utilities, image tools and productivity features.",
        style = MaterialTheme.typography.bodyMedium,
      )
      Spacer(Modifier.height(8.dp))
      Text(
        "Version ${BuildConfig.VERSION_NAME} (Build ${BuildConfig.VERSION_CODE}) • 102 Built-in Utilities",
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Text(
        "Android Compatibility: Android 7.0+ (API ${24}) • Target SDK 36",
        style = MaterialTheme.typography.bodySmall,
      )
    }

    OmniCard {
      OmniSectionHeader("Credits & Attribution")
      Spacer(Modifier.height(8.dp))
      Text("Made by cuntfucker", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
      Spacer(Modifier.height(4.dp))
      Text("Concept and product direction: cuntfucker", style = MaterialTheme.typography.bodyMedium)
      Spacer(Modifier.height(4.dp))
      Text("AI assistance: ChatGPT (OpenAI), Gemini 4 Hydrogen", style = MaterialTheme.typography.bodyMedium)
    }

    OmniCard {
      OmniSectionHeader("Privacy & Offline-First Guarantee")
      Spacer(Modifier.height(6.dp))
      Text(
        "OmniKit performs calculations, text transforms, image compression/cropping, PDF inspection/merging, password checks, hashing, and QR generation completely on-device. No telemetry, analytics, or user files ever leave your phone.",
        style = MaterialTheme.typography.bodySmall,
      )
    }

    OmniCard {
      OmniSectionHeader("Open-Source Libraries & Acknowledgements")
      Spacer(Modifier.height(6.dp))
      libraries.forEach { (lib, lic) ->
        Row(Modifier.fillMaxWidth().padding(vertical = 3.dp), horizontalArrangement = Arrangement.SpaceBetween) {
          Text(lib, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
          Spacer(Modifier.width(8.dp))
          Text(lic, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
        }
      }
    }
  }
}
