package com.example.features

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.FileOpen
import androidx.compose.material.icons.filled.Image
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.catalog.ToolRegistry
import com.example.core.design.OmniBannerCard
import com.example.core.design.OmniBannerKind
import com.example.core.design.OmniButton
import com.example.core.design.OmniCard
import com.example.core.design.OmniFontCatalog
import com.example.core.design.OmniFonts
import com.example.core.design.OmniIconFrame
import com.example.core.design.OmniOutlinedButton
import com.example.core.design.OmniSectionHeader
import com.example.core.design.OmniTextStyles
import com.example.core.personalization.ComponentAlignment
import com.example.core.personalization.IconBgStyle
import com.example.core.personalization.IconColorMode
import com.example.core.personalization.IconFamily
import com.example.core.personalization.IconResolver
import com.example.core.personalization.ScopedResetType
import kotlin.math.roundToInt

private enum class TypographyRoleTarget(val label: String) {
  GLOBAL("Global All"),
  HEADINGS("Headings"),
  BODY("Body Text"),
  NUMERICAL("Numbers"),
  MONO("Code / Mono"),
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TypographyStudioScreen(vm: MainViewModel) {
  val personalization by vm.personalization.collectAsStateWithLifecycle()
  val typo = personalization.typography
  val allFonts = remember(personalization.importedFonts) {
    OmniFontCatalog.allFonts(personalization.importedFonts)
  }

  var activeRole by remember { mutableStateOf(TypographyRoleTarget.GLOBAL) }
  var showSavePresetDialog by remember { mutableStateOf(false) }

  val fontPickerLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
    if (uri != null) {
      vm.pc.importFontFromUri(uri)
    }
  }

  val activeRoleFontId = when (activeRole) {
    TypographyRoleTarget.GLOBAL -> typo.globalFontId
    TypographyRoleTarget.HEADINGS -> typo.headingFontId
    TypographyRoleTarget.BODY -> typo.bodyFontId
    TypographyRoleTarget.NUMERICAL -> typo.numericalFontId
    TypographyRoleTarget.MONO -> typo.monoFontId
  }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .verticalScroll(rememberScrollState())
      .padding(16.dp)
      .testTag("typography_studio_screen"),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    OmniCard(accentColor = MaterialTheme.colorScheme.primary) {
      Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Column(modifier = Modifier.weight(1f)) {
          Text("Typography & Font Studio", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
          Text(
            "${allFonts.size} available fonts (11 bundled Google Fonts, 3 system, ${personalization.importedFonts.size} imported)",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        IconButton(onClick = { vm.pc.performScopedReset(ScopedResetType.TYPOGRAPHY) }) {
          Icon(Icons.Default.RestartAlt, contentDescription = "Reset typography")
        }
      }
      Spacer(Modifier.height(8.dp))
      Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OmniButton(
          onClick = { fontPickerLauncher.launch(arrayOf("font/ttf", "font/otf", "application/x-font-ttf", "application/octet-stream", "*/*")) },
          modifier = Modifier.weight(1f).testTag("typo_import_font_btn"),
        ) {
          Icon(Icons.Default.FileOpen, contentDescription = null, modifier = Modifier.size(16.dp))
          Spacer(Modifier.width(6.dp))
          Text("Import .TTF / .OTF")
        }
        OmniOutlinedButton(
          onClick = { showSavePresetDialog = true },
          modifier = Modifier.weight(1f),
        ) {
          Icon(Icons.Default.BookmarkAdd, contentDescription = null, modifier = Modifier.size(16.dp))
          Spacer(Modifier.width(6.dp))
          Text("Save Preset")
        }
      }
    }

    // Live Multilingual & Numerical Preview
    OmniCard {
      OmniSectionHeader("Live Multilingual & Numeric Preview")
      Spacer(Modifier.height(8.dp))
      val headingFam = OmniFonts.familyById(typo.headingFontId, personalization.importedFonts)
      val bodyFam = OmniFonts.familyById(typo.bodyFontId, personalization.importedFonts)
      Text(
        "OmniKit Toolkit Heading",
        style = MaterialTheme.typography.headlineSmall.copy(
          fontFamily = headingFam,
          letterSpacing = typo.letterSpacingEm.em,
        ),
        color = MaterialTheme.colorScheme.primary,
      )
      Spacer(Modifier.height(4.dp))
      Text(
        "Everyday utilities • Español • Français • हिन्दी • 日本語 — clarity across every tool card.",
        style = MaterialTheme.typography.bodyMedium.copy(
          fontFamily = bodyFam,
          lineHeight = (20f * typo.fontScale * typo.lineHeightScale).sp,
          letterSpacing = typo.letterSpacingEm.em,
        ),
      )
      Spacer(Modifier.height(6.dp))
      Text(
        "0123456789   $1,420.50   98.7654%   sin(30) = 0.5",
        style = OmniTextStyles.tabularTitle(MaterialTheme.typography.titleMedium, typo, personalization.importedFonts),
        color = MaterialTheme.colorScheme.tertiary,
      )
    }

    // Role Selection & Font List
    OmniCard {
      OmniSectionHeader("Assign Font by Interface Role")
      Spacer(Modifier.height(6.dp))
      FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        TypographyRoleTarget.entries.forEach { role ->
          FilterChip(
            selected = activeRole == role,
            onClick = { activeRole = role },
            label = { Text(role.label) },
            modifier = Modifier.testTag("typo_role_${role.name}"),
          )
        }
      }
      Spacer(Modifier.height(10.dp))
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        allFonts.forEach { font ->
          val selected = activeRoleFontId == font.id
          val fam = OmniFonts.familyById(font.id, personalization.importedFonts)
          OmniCard(
            onClick = {
              vm.pc.updateTypography { cur ->
                when (activeRole) {
                  TypographyRoleTarget.GLOBAL -> cur.copy(
                    globalFontId = font.id,
                    headingFontId = font.id,
                    bodyFontId = font.id,
                  )
                  TypographyRoleTarget.HEADINGS -> cur.copy(headingFontId = font.id)
                  TypographyRoleTarget.BODY -> cur.copy(bodyFontId = font.id)
                  TypographyRoleTarget.NUMERICAL -> cur.copy(numericalFontId = font.id)
                  TypographyRoleTarget.MONO -> cur.copy(monoFontId = font.id)
                }
              }
            },
            accentColor = if (selected) MaterialTheme.colorScheme.primary else null,
            padding = 12.dp,
            modifier = Modifier.testTag("typo_font_${font.id}"),
          ) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  font.label,
                  style = MaterialTheme.typography.titleSmall.copy(fontFamily = fam),
                  fontWeight = FontWeight.Bold,
                )
                Text(
                  "${font.category} • ${font.previewSample}",
                  style = MaterialTheme.typography.bodySmall.copy(fontFamily = fam),
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              Text(
                if (selected) "Selected" else "Use",
                style = MaterialTheme.typography.labelMedium,
                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.Bold,
              )
            }
          }
        }
      }
    }

    // Scale, Weight, Line Height, Letter Spacing, Tabular Controls
    OmniCard {
      OmniSectionHeader("Fine Typographic Tuning")
      Spacer(Modifier.height(6.dp))
      Text("Global Text Scale: ${"%.2f".format(typo.fontScale)}×", style = OmniTextStyles.tabularBody(MaterialTheme.typography.labelLarge))
      Slider(
        value = typo.fontScale,
        onValueChange = { s -> vm.pc.updateTypography { it.copy(fontScale = s) } },
        valueRange = 0.85f..1.35f,
      )
      Text("Weight Offset: ${if (typo.weightStep >= 0) "+${typo.weightStep}" else typo.weightStep}", style = MaterialTheme.typography.labelLarge)
      FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        listOf(-1 to "Lighter", 0 to "Balanced", 1 to "Medium+", 2 to "Bold+").forEach { (step, label) ->
          FilterChip(
            selected = typo.weightStep == step,
            onClick = { vm.pc.updateTypography { it.copy(weightStep = step) } },
            label = { Text(label) },
          )
        }
      }
      Spacer(Modifier.height(6.dp))
      Text("Line Height Multiplier: ${"%.2f".format(typo.lineHeightScale)}×", style = OmniTextStyles.tabularBody(MaterialTheme.typography.labelLarge))
      Slider(
        value = typo.lineHeightScale,
        onValueChange = { lh -> vm.pc.updateTypography { it.copy(lineHeightScale = lh) } },
        valueRange = 0.90f..1.40f,
      )
      Text("Letter Spacing: ${"%.3f".format(typo.letterSpacingEm)} em", style = OmniTextStyles.tabularBody(MaterialTheme.typography.labelLarge))
      Slider(
        value = typo.letterSpacingEm,
        onValueChange = { ls -> vm.pc.updateTypography { it.copy(letterSpacingEm = ls) } },
        valueRange = -0.02f..0.10f,
      )
      Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text("Tabular Fixed-Width Figures (tnum)")
        Switch(checked = typo.tabularNumbers, onCheckedChange = { v -> vm.pc.updateTypography { it.copy(tabularNumbers = v) } })
      }
      Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text("Right-Align Calculator & Table Numerals")
        Switch(checked = typo.numericalRightAlign, onCheckedChange = { v -> vm.pc.updateTypography { it.copy(numericalRightAlign = v) } })
      }
    }

    if (personalization.savedTypographyPresets.isNotEmpty()) {
      OmniCard {
        OmniSectionHeader("Saved Typography Presets")
        Spacer(Modifier.height(6.dp))
        personalization.savedTypographyPresets.forEach { preset ->
          Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
              Text(preset.name, fontWeight = FontWeight.Bold)
              Text(preset.description, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            IconButton(onClick = { vm.pc.deleteTypographyPreset(preset.id) }) {
              Icon(Icons.Default.DeleteOutline, contentDescription = "Delete")
            }
            TextButton(onClick = { vm.pc.updateTypography { preset.config } }) { Text("Apply") }
          }
        }
      }
    }
  }

  if (showSavePresetDialog) {
    var name by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }
    AlertDialog(
      onDismissRequest = { showSavePresetDialog = false },
      title = { Text("Save Typography Preset") },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Preset Name") }, singleLine = true)
          OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Notes") }, singleLine = true)
        }
      },
      confirmButton = {
        TextButton(onClick = {
          vm.pc.saveTypographyPreset(name, desc)
          showSavePresetDialog = false
        }) { Text("Save") }
      },
      dismissButton = { TextButton(onClick = { showSavePresetDialog = false }) { Text("Cancel") } },
    )
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun IconStudioScreen(vm: MainViewModel) {
  val personalization by vm.personalization.collectAsStateWithLifecycle()
  val iconCfg = personalization.icons
  var selectedToolId by remember { mutableStateOf(ToolRegistry.tools.first().id) }
  var showSavePresetDialog by remember { mutableStateOf(false) }

  val imagePickerLauncher = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
    if (uri != null) {
      vm.pc.importCustomIcon(uri, selectedToolId)
    }
  }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .verticalScroll(rememberScrollState())
      .padding(16.dp)
      .testTag("icon_studio_screen"),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    OmniBannerCard(
      title = "In-App Icons vs Device Launcher Icon",
      message = "Settings here style every tool, category, and navigation icon inside OmniKit. Your Android Home screen adaptive launcher icon remains safely anchored to the system manifest.",
      kind = OmniBannerKind.INFO,
    )

    // Live Icon Showcase
    OmniCard(accentColor = MaterialTheme.colorScheme.primary) {
      Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        OmniSectionHeader("Live Icon Preview", "${iconCfg.family.label} • ${iconCfg.bgStyle.label}")
        IconButton(onClick = { vm.pc.performScopedReset(ScopedResetType.ICONS) }) {
          Icon(Icons.Default.RestartAlt, contentDescription = "Reset icons")
        }
      }
      Spacer(Modifier.height(10.dp))
      Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
        listOf("calc", "palette", "timer", "qr", "sensors").forEach { key ->
          OmniIconFrame(
            icon = IconResolver.resolveByKey(key, iconCfg.family),
            contentDescription = key,
            iconKey = key,
          )
        }
      }
      Spacer(Modifier.height(10.dp))
      OmniOutlinedButton(onClick = { showSavePresetDialog = true }, modifier = Modifier.fillMaxWidth()) {
        Icon(Icons.Default.BookmarkAdd, contentDescription = null, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(6.dp))
        Text("Save Current Icon Style Preset")
      }
    }

    // 9 Icon Families
    OmniCard {
      OmniSectionHeader("9 Icon Families")
      Spacer(Modifier.height(6.dp))
      FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        IconFamily.entries.forEach { fam ->
          FilterChip(
            selected = iconCfg.family == fam,
            onClick = { vm.pc.updateIcons { it.copy(family = fam) } },
            label = { Text(fam.label) },
            modifier = Modifier.testTag("icon_family_${fam.name}"),
          )
        }
      }
      Spacer(Modifier.height(8.dp))
      Text("Icon Colour Behaviour", style = MaterialTheme.typography.labelLarge)
      FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        IconColorMode.entries.forEach { mode ->
          FilterChip(
            selected = iconCfg.colorMode == mode,
            onClick = { vm.pc.updateIcons { it.copy(colorMode = mode) } },
            label = { Text(mode.label) },
          )
        }
      }
      Spacer(Modifier.height(8.dp))
      Text("Container Background Style", style = MaterialTheme.typography.labelLarge)
      FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        IconBgStyle.entries.forEach { bg ->
          FilterChip(
            selected = iconCfg.bgStyle == bg,
            onClick = { vm.pc.updateIcons { it.copy(bgStyle = bg) } },
            label = { Text(bg.label) },
          )
        }
      }
      Spacer(Modifier.height(8.dp))
      Text("Inner Alignment", style = MaterialTheme.typography.labelLarge)
      FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        ComponentAlignment.entries.forEach { al ->
          FilterChip(
            selected = iconCfg.alignment == al,
            onClick = { vm.pc.updateIcons { it.copy(alignment = al) } },
            label = { Text(al.label) },
          )
        }
      }
      Spacer(Modifier.height(8.dp))
      Text("Icon Glyph Size: ${iconCfg.iconSizeDp.roundToInt()} dp", style = OmniTextStyles.tabularBody(MaterialTheme.typography.labelMedium))
      Slider(
        value = iconCfg.iconSizeDp,
        onValueChange = { sz -> vm.pc.updateIcons { it.copy(iconSizeDp = sz) } },
        valueRange = 16f..32f,
      )
      Text("Container Frame Size: ${iconCfg.containerSizeDp.roundToInt()} dp", style = OmniTextStyles.tabularBody(MaterialTheme.typography.labelMedium))
      Slider(
        value = iconCfg.containerSizeDp,
        onValueChange = { sz -> vm.pc.updateIcons { it.copy(containerSizeDp = sz) } },
        valueRange = 32f..58f,
      )
    }

    // Per-Tool Custom Icon Mapping & Local Image Upload
    OmniCard {
      OmniSectionHeader("Per-Tool Custom Icon Assignment")
      Spacer(Modifier.height(6.dp))
      Text("Select Target Tool", style = MaterialTheme.typography.labelLarge)
      FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        ToolRegistry.tools.take(12).forEach { t ->
          FilterChip(
            selected = selectedToolId == t.id,
            onClick = { selectedToolId = t.id },
            label = { Text(t.title) },
          )
        }
      }
      Spacer(Modifier.height(8.dp))
      val targetDef = ToolRegistry.findById(selectedToolId)
      if (targetDef != null) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          OmniIconFrame(icon = targetDef.icon, contentDescription = targetDef.title, toolId = targetDef.id)
          Column(modifier = Modifier.weight(1f)) {
            Text(targetDef.title, fontWeight = FontWeight.Bold)
            Text(
              iconCfg.customToolIcons[targetDef.id] ?: "Default tool icon",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          if (targetDef.id in iconCfg.customToolIcons) {
            TextButton(onClick = {
              vm.pc.updateIcons { cfg ->
                cfg.copy(customToolIcons = cfg.customToolIcons.toMutableMap().apply { remove(targetDef.id) })
              }
            }) { Text("Reset") }
          }
        }
        Spacer(Modifier.height(8.dp))
        OmniButton(
          onClick = { imagePickerLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
          modifier = Modifier.fillMaxWidth().testTag("icon_import_photo_btn"),
        ) {
          Icon(Icons.Default.Image, contentDescription = null, modifier = Modifier.size(16.dp))
          Spacer(Modifier.width(6.dp))
          Text("Assign Local Image / PNG to ${targetDef.title}")
        }
        Spacer(Modifier.height(8.dp))
        Text("Or Pick Curated Icon Symbol", style = MaterialTheme.typography.labelMedium)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
          IconResolver.curatedKeys.take(14).forEach { entry ->
            FilterChip(
              selected = iconCfg.customToolIcons[targetDef.id] == "icon:${entry.key}",
              onClick = {
                vm.pc.updateIcons { cfg ->
                  cfg.copy(customToolIcons = cfg.customToolIcons.toMutableMap().apply { put(targetDef.id, "icon:${entry.key}") })
                }
              },
              label = { Text(entry.label) },
            )
          }
        }
      }
    }

    if (personalization.savedIconPresets.isNotEmpty()) {
      OmniCard {
        OmniSectionHeader("Saved Icon Presets")
        Spacer(Modifier.height(6.dp))
        personalization.savedIconPresets.forEach { preset ->
          Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
              Text(preset.name, fontWeight = FontWeight.Bold)
              Text(preset.description, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            IconButton(onClick = { vm.pc.deleteIconPreset(preset.id) }) {
              Icon(Icons.Default.DeleteOutline, contentDescription = "Delete")
            }
            TextButton(onClick = { vm.pc.updateIcons { preset.config } }) { Text("Apply") }
          }
        }
      }
    }
  }

  if (showSavePresetDialog) {
    var name by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }
    AlertDialog(
      onDismissRequest = { showSavePresetDialog = false },
      title = { Text("Save Icon Preset") },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Preset Name") }, singleLine = true)
          OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Description") }, singleLine = true)
        }
      },
      confirmButton = {
        TextButton(onClick = {
          vm.pc.saveIconPreset(name, desc)
          showSavePresetDialog = false
        }) { Text("Save") }
      },
      dismissButton = { TextButton(onClick = { showSavePresetDialog = false }) { Text("Cancel") } },
    )
  }
}
