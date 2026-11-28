package com.example.features

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Redo
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.DashboardCustomize
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.design.OmniCard
import com.example.core.design.OmniOutlinedButton
import com.example.core.design.OmniSectionHeader
import com.example.core.design.OmniTextStyles
import com.example.core.personalization.ComponentAlignment
import com.example.core.personalization.ComponentOverride
import com.example.core.personalization.ComponentRegistry
import com.example.core.personalization.ComponentSize
import com.example.core.personalization.ScopedResetType

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ComponentInspectorSheet(
  screenId: String,
  screenTitle: String,
  vm: MainViewModel,
  onDismiss: () -> Unit,
  onOpenDashboardBuilder: (() -> Unit)? = null,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  val personalization by vm.personalization.collectAsStateWithLifecycle()
  val canUndo by vm.canUndoPersonalization.collectAsStateWithLifecycle()
  val canRedo by vm.canRedoPersonalization.collectAsStateWithLifecycle()

  val components = remember(screenId) { ComponentRegistry.componentsForScreen(screenId) }
  var selectedId by remember(screenId) { mutableStateOf(components.firstOrNull()?.componentId ?: "") }
  val selectedDescriptor = components.firstOrNull { it.componentId == selectedId } ?: components.firstOrNull()
  val screenLayout = personalization.screenOverrides[screenId]
  val currentOverride = selectedDescriptor?.let {
    screenLayout?.components?.get(it.componentId) ?: ComponentOverride(componentId = it.componentId)
  }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 16.dp)
        .padding(bottom = 28.dp)
        .testTag("component_inspector_sheet"),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text("Customize Interface", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
          Text("Editing: $screenTitle", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
          IconButton(onClick = { vm.pc.undo() }, enabled = canUndo, modifier = Modifier.testTag("inspector_undo")) {
            Icon(Icons.AutoMirrored.Filled.Undo, contentDescription = "Undo")
          }
          IconButton(onClick = { vm.pc.redo() }, enabled = canRedo, modifier = Modifier.testTag("inspector_redo")) {
            Icon(Icons.AutoMirrored.Filled.Redo, contentDescription = "Redo")
          }
          IconButton(
            onClick = { vm.pc.performScopedReset(ScopedResetType.CURRENT_SCREEN, screenId) },
            modifier = Modifier.testTag("inspector_reset"),
          ) {
            Icon(Icons.Default.RestartAlt, contentDescription = "Reset this screen")
          }
        }
      }

      if (onOpenDashboardBuilder != null) {
        OmniOutlinedButton(
          onClick = {
            onDismiss()
            onOpenDashboardBuilder()
          },
          modifier = Modifier.fillMaxWidth(),
        ) {
          Icon(Icons.Default.DashboardCustomize, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(Modifier.width(8.dp))
          Text("Open Full Dashboard Builder & Collections")
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text("Compact Screen Mode", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
          Text("Tighter vertical gaps for this screen only", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(
          checked = screenLayout?.compactMode == true,
          onCheckedChange = { vm.pc.setScreenCompactMode(screenId, it) },
        )
      }

      HorizontalDivider()

      OmniSectionHeader("Select Screen Component", "${components.size} editable elements")
      FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        components.forEach { comp ->
          FilterChip(
            selected = comp.componentId == selectedDescriptor?.componentId,
            onClick = { selectedId = comp.componentId },
            label = { Text(comp.displayName) },
            modifier = Modifier.testTag("inspector_comp_${comp.componentId}"),
          )
        }
      }

      if (selectedDescriptor != null && currentOverride != null) {
        OmniCard(accentColor = MaterialTheme.colorScheme.primary) {
          Text(selectedDescriptor.displayName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
          Text(selectedDescriptor.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
          Spacer(Modifier.height(10.dp))

          if (selectedDescriptor.canHide) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
              Text("Show Component", style = MaterialTheme.typography.bodyMedium)
              Switch(
                checked = currentOverride.visible,
                onCheckedChange = { vis ->
                  vm.pc.updateComponentOverride(screenId, currentOverride.copy(visible = vis))
                },
                modifier = Modifier.testTag("inspector_visible_switch"),
              )
            }
          } else {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
              Icon(Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary)
              Text(
                "Essential element — locked visible for tool usability",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
              )
            }
          }

          if (selectedDescriptor.canResize) {
            Spacer(Modifier.height(8.dp))
            Text("Component Size", style = MaterialTheme.typography.labelLarge)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
              ComponentSize.entries.forEach { sz ->
                FilterChip(
                  selected = currentOverride.size == sz,
                  onClick = { vm.pc.updateComponentOverride(screenId, currentOverride.copy(size = sz)) },
                  label = { Text(sz.label) },
                )
              }
            }
          }

          if (selectedDescriptor.supportsAlignment) {
            Spacer(Modifier.height(8.dp))
            Text("Content Alignment", style = MaterialTheme.typography.labelLarge)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
              ComponentAlignment.entries.forEach { al ->
                FilterChip(
                  selected = currentOverride.alignment == al,
                  onClick = { vm.pc.updateComponentOverride(screenId, currentOverride.copy(alignment = al)) },
                  label = { Text(al.label) },
                )
              }
            }
          }

          if (selectedDescriptor.supportsSurfaceEmphasis) {
            Spacer(Modifier.height(6.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
              Text("Surface Emphasis Accent")
              Switch(
                checked = currentOverride.surfaceEmphasis,
                onCheckedChange = { emph ->
                  vm.pc.updateComponentOverride(screenId, currentOverride.copy(surfaceEmphasis = emph))
                },
              )
            }
          }

          if (selectedDescriptor.supportsCornerRadius) {
            val curRadius = currentOverride.cornerRadiusDp ?: 18f
            Text(
              "Corner Radius: ${currentOverride.cornerRadiusDp?.toInt()?.let { "${it}dp" } ?: "Inherited"}",
              style = OmniTextStyles.tabularBody(MaterialTheme.typography.labelMedium),
            )
            Slider(
              value = curRadius,
              onValueChange = { r ->
                vm.pc.updateComponentOverride(screenId, currentOverride.copy(cornerRadiusDp = r))
              },
              valueRange = 0f..32f,
            )
            if (currentOverride.cornerRadiusDp != null) {
              TextButton(onClick = { vm.pc.updateComponentOverride(screenId, currentOverride.copy(cornerRadiusDp = null)) }) {
                Text("Inherit Style Corner Radius")
              }
            }
          }

          if (selectedDescriptor.supportsTypographyScale) {
            Text(
              "Component Spacing Scale: ${"%.2f".format(currentOverride.spacingScale)}×",
              style = OmniTextStyles.tabularBody(MaterialTheme.typography.labelMedium),
            )
            Slider(
              value = currentOverride.spacingScale,
              onValueChange = { sc ->
                vm.pc.updateComponentOverride(screenId, currentOverride.copy(spacingScale = sc))
              },
              valueRange = 0.8f..1.35f,
            )
          }
        }
      }

      ToolPresetSpecificSection(screenId = screenId, vm = vm)
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ToolPresetSpecificSection(screenId: String, vm: MainViewModel) {
  val personalization by vm.personalization.collectAsStateWithLifecycle()
  val presets = personalization.toolPresets

  when {
    screenId == "standard_calculator" -> {
      val calc = presets.calculator
      OmniCard {
        OmniSectionHeader("Calculator Appearance Preset")
        Spacer(Modifier.height(6.dp))
        Text("Keypad Size", style = MaterialTheme.typography.labelLarge)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          ComponentSize.entries.forEach { sz ->
            FilterChip(
              selected = calc.keypadSize == sz,
              onClick = { vm.pc.updateToolPresets { it.copy(calculator = calc.copy(keypadSize = sz)) } },
              label = { Text(sz.label) },
            )
          }
        }
        Text("Result Readout Size", style = MaterialTheme.typography.labelLarge)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          ComponentSize.entries.forEach { sz ->
            FilterChip(
              selected = calc.resultSize == sz,
              onClick = { vm.pc.updateToolPresets { it.copy(calculator = calc.copy(resultSize = sz)) } },
              label = { Text(sz.label) },
            )
          }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
          Text("Open Scientific Mode by Default")
          Switch(
            checked = calc.showScientificByDefault,
            onCheckedChange = { v -> vm.pc.updateToolPresets { it.copy(calculator = calc.copy(showScientificByDefault = v)) } },
          )
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
          Text("Emphasize Equals (=) Key")
          Switch(
            checked = calc.emphasizeEqualsButton,
            onCheckedChange = { v -> vm.pc.updateToolPresets { it.copy(calculator = calc.copy(emphasizeEqualsButton = v)) } },
          )
        }
      }
    }

    screenId in setOf("word_counter", "unicode_styler", "case_converter", "find_and_replace", "text_diff", "line_sorter") -> {
      val txt = presets.text
      OmniCard {
        OmniSectionHeader("Text Studio Preset")
        Text("Editor Font Scale: ${"%.2f".format(txt.editorFontScale)}×", style = OmniTextStyles.tabularBody(MaterialTheme.typography.labelMedium))
        Slider(
          value = txt.editorFontScale,
          onValueChange = { v -> vm.pc.updateToolPresets { it.copy(text = txt.copy(editorFontScale = v)) } },
          valueRange = 0.85f..1.45f,
        )
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
          Text("Show Live Word/Char Counters")
          Switch(
            checked = txt.showLiveCounters,
            onCheckedChange = { v -> vm.pc.updateToolPresets { it.copy(text = txt.copy(showLiveCounters = v)) } },
          )
        }
      }
    }

    screenId.startsWith("image_") || screenId.startsWith("exif_") -> {
      val img = presets.image
      OmniCard {
        OmniSectionHeader("Image Studio Preset")
        Text("Preview Height: ${(img.previewHeightFraction * 100).toInt()}%", style = OmniTextStyles.tabularBody(MaterialTheme.typography.labelMedium))
        Slider(
          value = img.previewHeightFraction,
          onValueChange = { v -> vm.pc.updateToolPresets { it.copy(image = img.copy(previewHeightFraction = v)) } },
          valueRange = 0.22f..0.50f,
        )
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
          Text("Show Image Metadata Banner")
          Switch(
            checked = img.showMetadataBanner,
            onCheckedChange = { v -> vm.pc.updateToolPresets { it.copy(image = img.copy(showMetadataBanner = v)) } },
          )
        }
      }
    }

    screenId.contains("color") || screenId.contains("palette") || screenId == "gradient_generator" || screenId == "contrast_checker" -> {
      val col = presets.color
      OmniCard {
        OmniSectionHeader("Colour Tool Preset")
        Text("Colour Wheel Size", style = MaterialTheme.typography.labelLarge)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          ComponentSize.entries.forEach { sz ->
            FilterChip(
              selected = col.wheelSize == sz,
              onClick = { vm.pc.updateToolPresets { it.copy(color = col.copy(wheelSize = sz)) } },
              label = { Text(sz.label) },
            )
          }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
          Text("Show Numeric HEX/RGB Panel")
          Switch(
            checked = col.showHexPanel,
            onCheckedChange = { v -> vm.pc.updateToolPresets { it.copy(color = col.copy(showHexPanel = v)) } },
          )
        }
      }
    }

    screenId.contains("timer") || screenId == "stopwatch" || screenId == "pomodoro_timer" -> {
      val tmr = presets.timer
      OmniCard {
        OmniSectionHeader("Timer Tool Preset")
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
          Text("Circular Progress Ring")
          Switch(
            checked = tmr.circularProgress,
            onCheckedChange = { v -> vm.pc.updateToolPresets { it.copy(timer = tmr.copy(circularProgress = v)) } },
          )
        }
        Text("Timer Digit Scale", style = MaterialTheme.typography.labelLarge)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          ComponentSize.entries.forEach { sz ->
            FilterChip(
              selected = tmr.digitSize == sz,
              onClick = { vm.pc.updateToolPresets { it.copy(timer = tmr.copy(digitSize = sz)) } },
              label = { Text(sz.label) },
            )
          }
        }
      }
    }
  }
}
