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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Redo
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.AutoAwesomeMotion
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CollectionsBookmark
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DashboardCustomize
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.ViewSidebar
import androidx.compose.material.icons.filled.Workspaces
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import com.example.core.design.DonutSlice
import com.example.core.design.HapticIntensity
import com.example.core.design.InterfaceStyleRegistry
import com.example.core.design.LocalIsDarkTheme
import com.example.core.design.OmniButton
import com.example.core.design.OmniCard
import com.example.core.design.OmniDonutChart
import com.example.core.design.OmniEmptyState
import com.example.core.design.OmniIconFrame
import com.example.core.design.OmniKitTheme
import com.example.core.design.OmniOutlinedButton
import com.example.core.design.OmniSectionHeader
import com.example.core.design.OmniSegmentedControl
import com.example.core.design.OmniTextStyles
import com.example.core.design.StyleFontChoice
import com.example.core.design.ThemeMode
import com.example.core.design.rememberOmniFeedback
import com.example.core.personalization.ThemeEngine
import kotlin.math.roundToInt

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
        (query.isBlank() || s.name.contains(query, ignoreCase = true) || s.description.contains(query, ignoreCase = true) || s.motionPersonality.label.contains(query, ignoreCase = true))
    }
  }

  LazyColumn(
    modifier = Modifier
      .fillMaxSize()
      .padding(16.dp)
      .testTag("style_list"),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    item {
      OmniCard {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
          Column(modifier = Modifier.weight(1f)) {
            Text("${InterfaceStyleRegistry.styles.size} Independent Interface Styles", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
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
          label = { Text("Search interface styles or motion personalities...") },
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

    if (filtered.isEmpty()) {
      item {
        OmniEmptyState(
          icon = Icons.Default.SearchOff,
          title = "No Matching Styles",
          subtitle = "Reset your filter or search query to explore all 50 Interface Styles.",
          actionLabel = "Show All Styles",
          onAction = {
            query = ""
            selectedCat = "All"
          },
        )
      }
    } else {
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
                  Text(
                    "${style.category} • ${style.surfaceTreatment.name.lowercase().replace('_', ' ')}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                  )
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
              Column {
                Text(
                  "Radius ${style.cardCornerRadius.value.toInt()}dp • Border ${style.borderWidth.value}dp",
                  style = OmniTextStyles.tabularBody(MaterialTheme.typography.labelSmall),
                )
                Text(
                  "Motion: ${style.motionPersonality.label}",
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.tertiary,
                )
              }
              OmniButton(onClick = { vm.updateAppearance { it.copy(styleId = style.id) } }) {
                Text(if (selected) "Applied" else "Apply")
              }
            }
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ColorThemeGalleryScreen(
  vm: MainViewModel,
  onOpenThemeStudio: (String?) -> Unit = {},
) {
  val prefs by vm.prefs.collectAsStateWithLifecycle()
  val personalization by vm.personalization.collectAsStateWithLifecycle()
  val app = prefs.appearance
  val isDarkNow = LocalIsDarkTheme.current
  var query by remember { mutableStateOf("") }
  var selectedCat by remember { mutableStateOf("All") }

  val customAsApp = remember(personalization.customThemes) {
    personalization.customThemes.map { ThemeEngine.toAppColorTheme(it) }
  }
  val categories = remember { listOf("All") + ColorThemeRegistry.themes.map { it.category }.distinct() }
  val filtered = remember(query, selectedCat) {
    ColorThemeRegistry.themes.filter { t ->
      (selectedCat == "All" || t.category == selectedCat) &&
        (query.isBlank() || t.name.contains(query, ignoreCase = true) || t.category.contains(query, ignoreCase = true))
    }
  }
  val filteredCustom = remember(customAsApp, query) {
    customAsApp.filter { t -> query.isBlank() || t.name.contains(query, ignoreCase = true) }
  }

  LazyColumn(
    modifier = Modifier
      .fillMaxSize()
      .padding(16.dp)
      .testTag("theme_list"),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    item {
      OmniCard {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              "${ColorThemeRegistry.themes.size} Built-In + ${personalization.customThemes.size} Custom Themes",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
            )
            Text("Style stays '${InterfaceStyleRegistry.findById(app.styleId).name}' while palette changes.", style = MaterialTheme.typography.bodySmall)
          }
          IconButton(onClick = { vm.updateAppearance { it.copy(themeId = "classic_light", themeMode = ThemeMode.SYSTEM, useDynamicColor = false) } }) {
            Icon(Icons.Default.Refresh, contentDescription = "Restore default colour theme")
          }
        }
        Spacer(Modifier.height(8.dp))
        OmniButton(
          onClick = { onOpenThemeStudio(null) },
          modifier = Modifier.fillMaxWidth().testTag("open_theme_studio_from_gallery"),
        ) {
          Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
          Spacer(Modifier.width(6.dp))
          Text("Create or Remix in Theme Studio")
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

    if (filteredCustom.isNotEmpty() && selectedCat == "All") {
      item { OmniSectionHeader("Your Custom Studio Themes", "${filteredCustom.size} saved") }
      items(filteredCustom, key = { "custom_${it.id}" }) { theme ->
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
                Text("Custom Studio Theme" + if (theme.isOled) " • OLED" else "", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
              }
            }
            IconButton(onClick = { onOpenThemeStudio(theme.id) }) {
              Icon(Icons.Default.Tune, contentDescription = "Edit ${theme.name}")
            }
            if (selected) {
              Icon(Icons.Default.CheckCircle, contentDescription = "Active theme", tint = MaterialTheme.colorScheme.primary)
            }
          }
        }
      }
      item { OmniSectionHeader("Built-In Colour Themes", "${filtered.size} curated palettes") }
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
          IconButton(onClick = {
            val dup = vm.pc.duplicateBuiltInOrCustomTheme(theme.id, "${theme.name} Remix")
            if (dup != null) onOpenThemeStudio(dup.id)
          }) {
            Icon(Icons.Default.ContentCopy, contentDescription = "Remix ${theme.name} in Theme Studio")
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
  onOpenThemeStudio: () -> Unit = {},
  onOpenTypographyStudio: () -> Unit = {},
  onOpenIconStudio: () -> Unit = {},
  onOpenNavLayoutStudio: () -> Unit = {},
  onOpenMotionStudio: () -> Unit = {},
  onOpenWorkspaces: () -> Unit = {},
  onOpenGallery: () -> Unit = {},
) {
  val prefs by vm.prefs.collectAsStateWithLifecycle()
  val resolved by vm.resolvedPersonalization.collectAsStateWithLifecycle()
  val canUndo by vm.canUndoPersonalization.collectAsStateWithLifecycle()
  val canRedo by vm.canRedoPersonalization.collectAsStateWithLifecycle()
  val app = resolved.effectiveAppearance
  val currentStyle = InterfaceStyleRegistry.findById(app.styleId)
  val currentTheme = ThemeEngine.resolveThemeById(app.themeId, resolved.customThemes)
  var previewTab by remember { mutableIntStateOf(0) }
  var previewInput by remember { mutableStateOf("OmniKit 2.1") }
  val feedback = rememberOmniFeedback()

  Column(
    modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    OmniCard(accentColor = MaterialTheme.colorScheme.primary) {
      OmniSectionHeader(
        title = "Live Interactive Preview",
        subtitle = "${currentStyle.name} (${currentStyle.motionPersonality.label}) × ${currentTheme.name}",
      )
      Spacer(Modifier.height(10.dp))
      OmniSegmentedControl(
        options = listOf(0, 1, 2),
        selected = previewTab,
        onSelect = { previewTab = it },
        labelFor = { idx -> listOf("Components", "Chart", "Input")[idx] },
      )
      Spacer(Modifier.height(10.dp))
      when (previewTab) {
        0 -> {
          Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OmniButton(onClick = { feedback.performSuccess() }, modifier = Modifier.weight(1f)) {
              Text("Primary Action")
            }
            OmniOutlinedButton(onClick = { feedback.performTap() }, modifier = Modifier.weight(1f)) {
              Text("Secondary")
            }
          }
        }
        1 -> {
          OmniDonutChart(
            slices = listOf(
              DonutSlice("Calculators", 35.0, MaterialTheme.colorScheme.primary, "35%"),
              DonutSlice("Studio", 40.0, MaterialTheme.colorScheme.secondary, "40%"),
              DonutSlice("System", 25.0, MaterialTheme.colorScheme.tertiary, "25%"),
            ),
            centerTitle = "102",
            centerSubtitle = "Tools",
            ringSize = 112.dp,
          )
        }
        else -> {
          OutlinedTextField(
            value = previewInput,
            onValueChange = { previewInput = it },
            label = { Text("Sample Outlined Field") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
          )
        }
      }
      Spacer(Modifier.height(10.dp))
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
      Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OmniOutlinedButton(
          onClick = {
            val randStyle = InterfaceStyleRegistry.styles.random().id
            val randTheme = ColorThemeRegistry.themes.random().id
            vm.updateAppearance { it.copy(styleId = randStyle, themeId = randTheme, useDynamicColor = false) }
          },
          modifier = Modifier.weight(1f),
        ) { Text("Surprise Me") }
        OmniOutlinedButton(
          onClick = { vm.resetAppearanceDefaults() },
          modifier = Modifier.weight(1f).testTag("playground_reset_appearance"),
        ) {
          Icon(Icons.Default.RestartAlt, contentDescription = null, modifier = Modifier.size(16.dp))
          Spacer(Modifier.width(4.dp))
          Text("Restore")
        }
      }
      Spacer(Modifier.height(6.dp))
      Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text(
          "Workspace: ${resolved.activeWorkspace?.name ?: "Default"}",
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.primary,
        )
        Row {
          IconButton(onClick = { vm.pc.undo() }, enabled = canUndo, modifier = Modifier.testTag("playground_undo")) {
            Icon(Icons.AutoMirrored.Filled.Undo, contentDescription = "Undo")
          }
          IconButton(onClick = { vm.pc.redo() }, enabled = canRedo, modifier = Modifier.testTag("playground_redo")) {
            Icon(Icons.AutoMirrored.Filled.Redo, contentDescription = "Redo")
          }
        }
      }
    }

    OmniCard {
      OmniSectionHeader("Customization Studios", "Deep control over every layer of OmniKit")
      Spacer(Modifier.height(8.dp))
      FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OmniButton(onClick = onOpenDashboardCustomize, modifier = Modifier.testTag("hub_dashboard_builder")) {
          Icon(Icons.Default.DashboardCustomize, contentDescription = null, modifier = Modifier.size(16.dp))
          Spacer(Modifier.width(4.dp))
          Text("Dashboard Builder")
        }
        OmniOutlinedButton(onClick = onOpenThemeStudio, modifier = Modifier.testTag("hub_theme_studio")) {
          Icon(Icons.Default.Palette, contentDescription = null, modifier = Modifier.size(16.dp))
          Spacer(Modifier.width(4.dp))
          Text("Theme Studio")
        }
        OmniOutlinedButton(onClick = onOpenTypographyStudio, modifier = Modifier.testTag("hub_typography_studio")) {
          Icon(Icons.Default.TextFields, contentDescription = null, modifier = Modifier.size(16.dp))
          Spacer(Modifier.width(4.dp))
          Text("Typography")
        }
        OmniOutlinedButton(onClick = onOpenIconStudio, modifier = Modifier.testTag("hub_icon_studio")) {
          Icon(Icons.Default.Style, contentDescription = null, modifier = Modifier.size(16.dp))
          Spacer(Modifier.width(4.dp))
          Text("Icon Studio")
        }
        OmniOutlinedButton(onClick = onOpenNavLayoutStudio, modifier = Modifier.testTag("hub_nav_layout_studio")) {
          Icon(Icons.Default.ViewSidebar, contentDescription = null, modifier = Modifier.size(16.dp))
          Spacer(Modifier.width(4.dp))
          Text("Nav & Density")
        }
        OmniOutlinedButton(onClick = onOpenWorkspaces, modifier = Modifier.testTag("hub_workspaces")) {
          Icon(Icons.Default.Workspaces, contentDescription = null, modifier = Modifier.size(16.dp))
          Spacer(Modifier.width(4.dp))
          Text("Workspaces")
        }
        OmniOutlinedButton(onClick = onOpenMotionStudio, modifier = Modifier.testTag("hub_motion_studio")) {
          Icon(Icons.Default.AutoAwesomeMotion, contentDescription = null, modifier = Modifier.size(16.dp))
          Spacer(Modifier.width(4.dp))
          Text("Motion Studio")
        }
        OmniOutlinedButton(onClick = onOpenGallery, modifier = Modifier.testTag("hub_gallery")) {
          Icon(Icons.Default.CollectionsBookmark, contentDescription = null, modifier = Modifier.size(16.dp))
          Spacer(Modifier.width(4.dp))
          Text("Gallery & Backups")
        }
      }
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
      Text("Text Scale: ${"%.2f".format(app.fontScale)}×", style = OmniTextStyles.tabularBody(MaterialTheme.typography.bodyMedium))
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
      OmniSectionHeader("Density, Motion & Tactile Feedback")
      Spacer(Modifier.height(6.dp))
      Text("Layout Density", style = MaterialTheme.typography.labelLarge)
      FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        DensityMode.entries.forEach { d ->
          FilterChip(selected = app.densityMode == d, onClick = { vm.updateAppearance { it.copy(densityMode = d) } }, label = { Text(d.label) })
        }
      }
      Spacer(Modifier.height(6.dp))
      Text("Animation Intensity (${app.animationIntensity.summary})", style = MaterialTheme.typography.labelLarge)
      FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        AnimationIntensity.entries.forEach { a ->
          FilterChip(
            selected = app.animationIntensity == a,
            onClick = { vm.updateAppearance { it.copy(animationIntensity = a) } },
            label = { Text(a.label) },
            modifier = Modifier.testTag("motion_mode_${a.name}"),
          )
        }
      }
      Spacer(Modifier.height(6.dp))
      Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text("Haptic Touch Feedback")
        Switch(checked = app.hapticsEnabled, onCheckedChange = { h -> vm.updateAppearance { it.copy(hapticsEnabled = h) } })
      }
      if (app.hapticsEnabled) {
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          HapticIntensity.entries.forEach { h ->
            FilterChip(
              selected = app.hapticIntensity == h,
              onClick = { vm.updateAppearance { it.copy(hapticIntensity = h) } },
              label = { Text("${h.label} Haptics") },
            )
          }
        }
      }
      Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text("Subtle UI Sound Ticks")
        Switch(checked = app.soundFeedbackEnabled, onCheckedChange = { s -> vm.updateAppearance { it.copy(soundFeedbackEnabled = s) } })
      }
      if (app.soundFeedbackEnabled) {
        Text("UI Sound Volume: ${app.soundVolumePercent}%", style = OmniTextStyles.tabularBody(MaterialTheme.typography.bodySmall))
        Slider(
          value = app.soundVolumePercent.toFloat(),
          onValueChange = { v -> vm.updateAppearance { it.copy(soundVolumePercent = v.roundToInt()) } },
          valueRange = 5f..100f,
        )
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
          Text("Dashboard Layout Options", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
          TextButton(onClick = { vm.restoreDefaultLayout() }) { Text("Restore Defaults") }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
          Column(modifier = Modifier.weight(1f)) {
            Text("Compact Category Cards (3-column grid)", style = MaterialTheme.typography.bodyMedium)
            Text("Shows tighter category cards without multi-line descriptions.", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
          }
          Switch(checked = prefs.dashboardGridCompact, onCheckedChange = { vm.setDashboardGridCompact(it) })
        }
        Spacer(Modifier.height(8.dp))
        Text("Dashboard Section Order", style = MaterialTheme.typography.labelLarge)
        Spacer(Modifier.height(4.dp))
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
        Text("Tap actions to pin up to 8 shortcuts or hide individual tools.", style = MaterialTheme.typography.bodySmall)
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AppSettingsScreen(
  vm: MainViewModel,
  onOpenAppearance: () -> Unit,
  onOpenAbout: () -> Unit,
  onOpenOnboarding: () -> Unit = {},
  onOpenWorkspaces: () -> Unit = {},
  onOpenGallery: () -> Unit = {},
) {
  val prefs by vm.prefs.collectAsStateWithLifecycle()
  val resolved by vm.resolvedPersonalization.collectAsStateWithLifecycle()
  val app = resolved.effectiveAppearance
  val style = InterfaceStyleRegistry.findById(app.styleId)
  val theme = ThemeEngine.resolveThemeById(app.themeId, resolved.customThemes)

  Column(
    modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    // 1. Appearance & Workspace
    OmniCard {
      OmniSectionHeader(
        "Appearance & Workspace",
        "${resolved.activeWorkspace?.name ?: "Default"} • ${style.name} • ${theme.name} • ${app.densityMode.label}",
      )
      Spacer(Modifier.height(8.dp))
      OmniButton(onClick = onOpenAppearance, modifier = Modifier.fillMaxWidth().testTag("settings_open_appearance")) {
        Text("Personalization Studios & Playground")
      }
      Spacer(Modifier.height(8.dp))
      Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OmniOutlinedButton(onClick = onOpenWorkspaces, modifier = Modifier.weight(1f).testTag("settings_open_workspaces")) {
          Text("Workspaces")
        }
        OmniOutlinedButton(onClick = onOpenGallery, modifier = Modifier.weight(1f).testTag("settings_open_gallery")) {
          Text("Backups & Resets")
        }
      }
      Spacer(Modifier.height(8.dp))
      Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OmniOutlinedButton(onClick = onOpenOnboarding, modifier = Modifier.weight(1f).testTag("settings_open_onboarding")) {
          Text("Brand Tour")
        }
        OmniOutlinedButton(onClick = { vm.resetAppearanceDefaults() }, modifier = Modifier.weight(1f).testTag("settings_reset_appearance")) {
          Text("Reset Style")
        }
      }
    }

    // 2. Motion & Tactile Feedback
    OmniCard {
      OmniSectionHeader("Motion & Tactile Feedback", app.animationIntensity.summary)
      Spacer(Modifier.height(8.dp))
      Text("Accessibility Motion Mode", style = MaterialTheme.typography.labelLarge)
      FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        AnimationIntensity.entries.forEach { mode ->
          FilterChip(
            selected = app.animationIntensity == mode,
            onClick = { vm.updateAppearance { it.copy(animationIntensity = mode) } },
            label = { Text(mode.label) },
            modifier = Modifier.testTag("settings_motion_${mode.name}"),
          )
        }
      }
      Spacer(Modifier.height(6.dp))
      Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text("Haptic Feedback")
        Switch(checked = app.hapticsEnabled, onCheckedChange = { h -> vm.updateAppearance { it.copy(hapticsEnabled = h) } })
      }
      Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text("Subtle UI Sound Ticks")
        Switch(checked = app.soundFeedbackEnabled, onCheckedChange = { s -> vm.updateAppearance { it.copy(soundFeedbackEnabled = s) } })
      }
    }

    // 3. General Tool & Format Defaults
    OmniCard {
      OmniSectionHeader("General Tool & Format Defaults")
      Spacer(Modifier.height(8.dp))
      Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text("Use 24-Hour Time by Default")
        Switch(checked = prefs.defaultUse24HourClock, onCheckedChange = { vm.setDefaultUse24HourClock(it) })
      }
      Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text("Prefer Metric System (SI Units)")
        Switch(checked = prefs.defaultUnitMetric, onCheckedChange = { vm.setDefaultUnitMetric(it) })
      }
      Spacer(Modifier.height(6.dp))
      Text("Default Decimal Precision: ${prefs.defaultDecimalPlaces} places", style = OmniTextStyles.tabularBody(MaterialTheme.typography.labelLarge))
      FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        listOf(2, 3, 4, 6).forEach { dp ->
          FilterChip(
            selected = prefs.defaultDecimalPlaces == dp,
            onClick = { vm.setDefaultDecimalPlaces(dp) },
            label = { Text("$dp dec") },
          )
        }
      }
      Spacer(Modifier.height(6.dp))
      Text("Preferred Home Currency", style = MaterialTheme.typography.labelLarge)
      FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        listOf("USD", "EUR", "GBP", "INR", "JPY", "AUD").forEach { code ->
          FilterChip(
            selected = prefs.defaultCurrencyCode == code,
            onClick = { vm.setDefaultCurrencyCode(code) },
            label = { Text(code) },
          )
        }
      }
      if (prefs.dismissedHintToolIds.isNotEmpty()) {
        Spacer(Modifier.height(6.dp))
        TextButton(onClick = { vm.resetToolHints() }) {
          Text("Show Dismissed Tool Tips Again (${prefs.dismissedHintToolIds.size})")
        }
      }
    }

    // 4. Local History & Privacy Controls
    OmniCard {
      OmniSectionHeader("Local History & Privacy Controls")
      Spacer(Modifier.height(6.dp))
      Text(
        "Search entries: ${prefs.searchHistory.size} • Recent tools: ${prefs.recentIds.size}",
        style = OmniTextStyles.tabularBody(MaterialTheme.typography.bodySmall),
      )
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
      Spacer(Modifier.height(10.dp))
      Text(
        "• Camera: Optional — used only when opening Torch or QR/Barcode Scanner.\n" +
          "• Microphone: Optional — used only while Sound Level Detector is open.\n" +
          "• Notifications: Optional — alerts when timers finish.\n" +
          "• Storage: Uses Android Photo Picker & Storage Access Framework — zero broad storage access.\n" +
          "• Network: Used only if you explicitly tap Refresh Live Rates in Currency Converter (open.er-api.com).",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }

    // 5. About & Information Centre
    OmniCard {
      OmniSectionHeader("Project Information & About", "Version ${BuildConfig.VERSION_NAME} (Build ${BuildConfig.VERSION_CODE})")
      Spacer(Modifier.height(8.dp))
      OmniOutlinedButton(onClick = onOpenAbout, modifier = Modifier.fillMaxWidth().testTag("settings_open_about")) {
        Icon(Icons.Default.Info, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(6.dp))
        Text("About OmniKit & Project Information Centre")
      }
    }
  }
}
