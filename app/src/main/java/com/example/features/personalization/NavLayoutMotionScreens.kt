package com.example.features

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material3.AlertDialog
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.design.DensityMode
import com.example.core.design.HapticIntensity
import com.example.core.design.OmniBannerCard
import com.example.core.design.OmniBannerKind
import com.example.core.design.OmniCard
import com.example.core.design.OmniSectionHeader
import com.example.core.design.OmniTextStyles
import com.example.core.design.isSystemAnimatorDisabled
import com.example.core.personalization.MotionCustomizationConfig
import com.example.core.personalization.MotionPresetMode
import com.example.core.personalization.NavDestinationConfig
import com.example.core.personalization.NavPresentation
import com.example.core.personalization.ScopedResetType
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun NavigationLayoutStudioScreen(vm: MainViewModel) {
  val personalization by vm.personalization.collectAsStateWithLifecycle()
  val nav = personalization.navigation
  val density = personalization.layoutDensity
  val sortedDests = remember(nav.destinations) { nav.destinations.sortedBy { it.order } }
  var renamingDest by remember { mutableStateOf<NavDestinationConfig?>(null) }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .verticalScroll(rememberScrollState())
      .padding(16.dp)
      .testTag("nav_layout_studio_screen"),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    // 1. Navigation Presentation
    OmniCard(accentColor = MaterialTheme.colorScheme.primary) {
      Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Column(modifier = Modifier.weight(1f)) {
          Text("Navigation & Layout Studio", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
          Text(nav.presentation.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        IconButton(onClick = { vm.pc.performScopedReset(ScopedResetType.NAVIGATION_LAYOUT) }) {
          Icon(Icons.Default.RestartAlt, contentDescription = "Reset navigation and layout")
        }
      }
      Spacer(Modifier.height(8.dp))
      Text("Navigation Mode", style = MaterialTheme.typography.labelLarge)
      FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        NavPresentation.entries.forEach { mode ->
          FilterChip(
            selected = nav.presentation == mode,
            onClick = { vm.pc.updateNavigation { it.copy(presentation = mode) } },
            label = { Text(mode.label) },
            modifier = Modifier.testTag("nav_mode_${mode.name}"),
          )
        }
      }
      Spacer(Modifier.height(6.dp))
      Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text("Show Destination Labels")
        Switch(checked = nav.showLabels, onCheckedChange = { v -> vm.pc.updateNavigation { it.copy(showLabels = v) } })
      }
      Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text("Compact Navigation Dock")
        Switch(checked = nav.compactDensity, onCheckedChange = { v -> vm.pc.updateNavigation { it.copy(compactDensity = v) } })
      }
      Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text("Pill Active Indicator Highlight")
        Switch(checked = nav.pillActiveIndicator, onCheckedChange = { v -> vm.pc.updateNavigation { it.copy(pillActiveIndicator = v) } })
      }
    }

    // 2. Navigation Destinations Order & Visibility
    OmniCard {
      OmniSectionHeader("Navigation Destinations", "Home and Settings stay locked visible for safe navigation")
      Spacer(Modifier.height(8.dp))
      sortedDests.forEachIndexed { idx, dest ->
        Row(Modifier.fillMaxWidth().padding(vertical = 3.dp), verticalAlignment = Alignment.CenterVertically) {
          Column(modifier = Modifier.weight(1f)) {
            Text(dest.label, fontWeight = FontWeight.SemiBold)
            Text(
              dest.id + if (dest.lockedVisible) " (Locked)" else "",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          IconButton(onClick = { renamingDest = dest }) {
            Icon(Icons.Default.Edit, contentDescription = "Rename ${dest.label}")
          }
          IconButton(
            onClick = {
              val mut = sortedDests.toMutableList()
              val item = mut.removeAt(idx)
              mut.add(idx - 1, item)
              vm.pc.updateNavigation { it.copy(destinations = mut) }
            },
            enabled = idx > 0,
          ) { Icon(Icons.Default.ArrowUpward, contentDescription = "Move up") }
          IconButton(
            onClick = {
              val mut = sortedDests.toMutableList()
              val item = mut.removeAt(idx)
              mut.add(idx + 1, item)
              vm.pc.updateNavigation { it.copy(destinations = mut) }
            },
            enabled = idx < sortedDests.lastIndex,
          ) { Icon(Icons.Default.ArrowDownward, contentDescription = "Move down") }
          if (dest.lockedVisible) {
            Icon(Icons.Default.Lock, contentDescription = "Required", modifier = Modifier.padding(horizontal = 10.dp).size(18.dp), tint = MaterialTheme.colorScheme.primary)
          } else {
            Switch(
              checked = dest.visible,
              onCheckedChange = { vis ->
                vm.pc.updateNavigation { n ->
                  n.copy(destinations = n.destinations.map { if (it.id == dest.id) it.copy(visible = vis) else it })
                }
              },
            )
          }
        }
      }
    }

    // 3. Per-Context Layout Density
    OmniCard {
      OmniSectionHeader("Per-Context Density")
      Spacer(Modifier.height(6.dp))
      Text("Global Density", style = MaterialTheme.typography.labelLarge)
      FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        DensityMode.entries.forEach { d ->
          FilterChip(
            selected = density.globalDensity == d,
            onClick = { vm.pc.updateLayoutDensity { it.copy(globalDensity = d) } },
            label = { Text(d.label) },
          )
        }
      }
      Spacer(Modifier.height(8.dp))
      DensityContextRow("Dashboard", density.dashboardDensity) { d -> vm.pc.updateLayoutDensity { it.copy(dashboardDensity = d) } }
      DensityContextRow("Tools & Calculators", density.toolsDensity) { d -> vm.pc.updateLayoutDensity { it.copy(toolsDensity = d) } }
      DensityContextRow("Text & Code Editors", density.editorsDensity) { d -> vm.pc.updateLayoutDensity { it.copy(editorsDensity = d) } }
      DensityContextRow("Settings & Galleries", density.settingsDensity) { d -> vm.pc.updateLayoutDensity { it.copy(settingsDensity = d) } }
      DensityContextRow("Results Output", density.resultsDensity) { d -> vm.pc.updateLayoutDensity { it.copy(resultsDensity = d) } }
    }

    // 4. Spacing, Padding, Corners & Elevation
    OmniCard {
      OmniSectionHeader("Spacing, Corners & Elevation Geometry")
      Spacer(Modifier.height(6.dp))
      Text("Card Internal Padding: ${density.cardPaddingDp.roundToInt()} dp", style = OmniTextStyles.tabularBody(MaterialTheme.typography.labelLarge))
      Slider(value = density.cardPaddingDp, onValueChange = { v -> vm.pc.updateLayoutDensity { it.copy(cardPaddingDp = v) } }, valueRange = 8f..26f)

      Text("Screen Outer Margins: ${density.screenMarginDp.roundToInt()} dp", style = OmniTextStyles.tabularBody(MaterialTheme.typography.labelLarge))
      Slider(value = density.screenMarginDp, onValueChange = { v -> vm.pc.updateLayoutDensity { it.copy(screenMarginDp = v) } }, valueRange = 8f..26f)

      Text("Section Gap: ${density.sectionGapDp.roundToInt()} dp", style = OmniTextStyles.tabularBody(MaterialTheme.typography.labelLarge))
      Slider(value = density.sectionGapDp, onValueChange = { v -> vm.pc.updateLayoutDensity { it.copy(sectionGapDp = v) } }, valueRange = 8f..26f)

      Text("Grid Card Spacing: ${density.gridSpacingDp.roundToInt()} dp", style = OmniTextStyles.tabularBody(MaterialTheme.typography.labelLarge))
      Slider(value = density.gridSpacingDp, onValueChange = { v -> vm.pc.updateLayoutDensity { it.copy(gridSpacingDp = v) } }, valueRange = 6f..22f)

      Text("Elevation Multiplier: ${"%.2f".format(density.elevationScale)}×", style = OmniTextStyles.tabularBody(MaterialTheme.typography.labelLarge))
      Slider(value = density.elevationScale, onValueChange = { v -> vm.pc.updateLayoutDensity { it.copy(elevationScale = v) } }, valueRange = 0f..2f)

      val cornerVal = density.cornerRadiusOverrideDp ?: 18f
      Text(
        "Corner Radius Override: ${density.cornerRadiusOverrideDp?.roundToInt()?.let { "${it}dp" } ?: "Style Default"}",
        style = OmniTextStyles.tabularBody(MaterialTheme.typography.labelLarge),
      )
      Slider(value = cornerVal, onValueChange = { v -> vm.pc.updateLayoutDensity { it.copy(cornerRadiusOverrideDp = v) } }, valueRange = 0f..32f)
      if (density.cornerRadiusOverrideDp != null) {
        TextButton(onClick = { vm.pc.updateLayoutDensity { it.copy(cornerRadiusOverrideDp = null) } }) {
          Text("Reset Corner Override")
        }
      }
    }
  }

  renamingDest?.let { d ->
    var newLabel by remember(d.id) { mutableStateOf(d.label) }
    AlertDialog(
      onDismissRequest = { renamingDest = null },
      title = { Text("Rename '${d.label}'") },
      text = { OutlinedTextField(value = newLabel, onValueChange = { newLabel = it }, label = { Text("Navigation Label") }, singleLine = true) },
      confirmButton = {
        TextButton(onClick = {
          vm.pc.updateNavigation { n ->
            n.copy(destinations = n.destinations.map { if (it.id == d.id) it.copy(label = newLabel.trim().ifBlank { d.label }) else it })
          }
          renamingDest = null
        }) { Text("Apply") }
      },
      dismissButton = { TextButton(onClick = { renamingDest = null }) { Text("Cancel") } },
    )
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DensityContextRow(title: String, selected: DensityMode?, onSelect: (DensityMode?) -> Unit) {
  Column(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
    Text(title, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
      FilterChip(selected = selected == null, onClick = { onSelect(null) }, label = { Text("Inherit") })
      DensityMode.entries.forEach { d ->
        FilterChip(selected = selected == d, onClick = { onSelect(d) }, label = { Text(d.label) })
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MotionStudioScreen(vm: MainViewModel) {
  val context = LocalContext.current
  val personalization by vm.personalization.collectAsStateWithLifecycle()
  val motion = personalization.motion
  val systemDisabled = remember { isSystemAnimatorDisabled(context) }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .verticalScroll(rememberScrollState())
      .padding(16.dp)
      .testTag("motion_studio_screen"),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    if (systemDisabled && motion.respectSystemReducedMotion) {
      OmniBannerCard(
        title = "System Reduced Motion Active",
        message = "Android system animator scale is 0x. Decorative transitions are currently minimized automatically.",
        kind = OmniBannerKind.INFO,
      )
    }

    OmniCard(accentColor = MaterialTheme.colorScheme.primary) {
      Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Column(modifier = Modifier.weight(1f)) {
          Text("Advanced Motion Studio", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
          Text(motion.preset.summary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        IconButton(onClick = { vm.pc.performScopedReset(ScopedResetType.MOTION) }) {
          Icon(Icons.Default.RestartAlt, contentDescription = "Reset motion settings")
        }
      }
      Spacer(Modifier.height(8.dp))
      Text("Motion Presets", style = MaterialTheme.typography.labelLarge)
      FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        MotionPresetMode.entries.forEach { preset ->
          FilterChip(
            selected = motion.preset == preset,
            onClick = {
              val next = if (preset == MotionPresetMode.CUSTOM) {
                motion.copy(preset = MotionPresetMode.CUSTOM)
              } else {
                MotionCustomizationConfig.fromPreset(preset).copy(
                  hapticsEnabled = motion.hapticsEnabled,
                  hapticIntensity = motion.hapticIntensity,
                  soundFeedbackEnabled = motion.soundFeedbackEnabled,
                  soundVolumePercent = motion.soundVolumePercent,
                  respectSystemReducedMotion = motion.respectSystemReducedMotion,
                )
              }
              vm.pc.updateMotion { next }
            },
            label = { Text(preset.label) },
            modifier = Modifier.testTag("motion_preset_${preset.name}"),
          )
        }
      }
    }

    OmniCard {
      OmniSectionHeader("Per-Category Motion Controls", "Switching any item moves preset to Custom")
      Spacer(Modifier.height(6.dp))
      MotionSwitchRow("Screen Navigation Transitions", motion.screenTransitionsEnabled) { v ->
        vm.pc.updateMotion { it.copy(preset = MotionPresetMode.CUSTOM, screenTransitionsEnabled = v) }
      }
      MotionSwitchRow("Card Entrance Effects", motion.cardEntranceEnabled) { v ->
        vm.pc.updateMotion { it.copy(preset = MotionPresetMode.CUSTOM, cardEntranceEnabled = v) }
      }
      MotionSwitchRow("Button Feedback & Ripples", motion.buttonFeedbackEnabled) { v ->
        vm.pc.updateMotion { it.copy(preset = MotionPresetMode.CUSTOM, buttonFeedbackEnabled = v) }
      }
      MotionSwitchRow("Press Scale Micro-Animations", motion.pressAnimationsEnabled) { v ->
        vm.pc.updateMotion { it.copy(preset = MotionPresetMode.CUSTOM, pressAnimationsEnabled = v) }
      }
      MotionSwitchRow("Progress & Loading Animations", motion.loadingAnimationsEnabled) { v ->
        vm.pc.updateMotion { it.copy(preset = MotionPresetMode.CUSTOM, loadingAnimationsEnabled = v) }
      }
      MotionSwitchRow("Animated Number Updates", motion.numberAnimationsEnabled) { v ->
        vm.pc.updateMotion { it.copy(preset = MotionPresetMode.CUSTOM, numberAnimationsEnabled = v) }
      }
      MotionSwitchRow("Ambient Background Patterns", motion.ambientEffectsEnabled) { v ->
        vm.pc.updateMotion { it.copy(preset = MotionPresetMode.CUSTOM, ambientEffectsEnabled = v) }
      }
      MotionSwitchRow("Respect Android System Reduced Motion", motion.respectSystemReducedMotion) { v ->
        vm.pc.updateMotion { it.copy(respectSystemReducedMotion = v) }
      }
    }

    OmniCard {
      OmniSectionHeader("Tactile Haptics & Sound Feedback")
      Spacer(Modifier.height(6.dp))
      MotionSwitchRow("Haptic Touch Feedback", motion.hapticsEnabled) { v ->
        vm.pc.updateMotion { it.copy(hapticsEnabled = v) }
      }
      if (motion.hapticsEnabled) {
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          HapticIntensity.entries.forEach { hi ->
            FilterChip(
              selected = motion.hapticIntensity == hi,
              onClick = { vm.pc.updateMotion { it.copy(hapticIntensity = hi) } },
              label = { Text("${hi.label} Haptics") },
            )
          }
        }
      }
      MotionSwitchRow("Subtle UI Sound Ticks", motion.soundFeedbackEnabled) { v ->
        vm.pc.updateMotion { it.copy(soundFeedbackEnabled = v) }
      }
      if (motion.soundFeedbackEnabled) {
        Text("Sound Volume: ${motion.soundVolumePercent}%", style = OmniTextStyles.tabularBody(MaterialTheme.typography.labelMedium))
        Slider(
          value = motion.soundVolumePercent.toFloat(),
          onValueChange = { v -> vm.pc.updateMotion { it.copy(soundVolumePercent = v.roundToInt()) } },
          valueRange = 5f..100f,
        )
      }
    }
  }
}

@Composable
private fun MotionSwitchRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
  Row(
    modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(label, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
    Switch(checked = checked, onCheckedChange = onChange)
  }
}
