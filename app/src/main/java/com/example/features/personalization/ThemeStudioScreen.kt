package com.example.features

import android.graphics.BitmapFactory
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Checkbox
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
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.design.AppearanceConfig
import com.example.core.design.DonutSlice
import com.example.core.design.OmniButton
import com.example.core.design.OmniCard
import com.example.core.design.OmniDonutChart
import com.example.core.design.OmniKitTheme
import com.example.core.design.OmniOutlinedButton
import com.example.core.design.OmniSectionHeader
import com.example.core.design.OmniSegmentedControl
import com.example.core.design.OmniTextStyles
import com.example.core.design.ThemeMode
import com.example.core.personalization.CustomThemeDefinition
import com.example.core.personalization.ExportScope
import com.example.core.personalization.PersonalizationResolver
import com.example.core.personalization.ThemeEngine
import com.example.core.personalization.ThemeGenerationStrategy
import com.example.core.personalization.ThemePaletteColors
import com.example.domain.ColorEngine
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin

private enum class ThemeColorRole(val label: String) {
  PRIMARY("Primary"),
  SECONDARY("Secondary"),
  TERTIARY("Tertiary"),
  BACKGROUND("Background"),
  SURFACE("Surface"),
  SURFACE_VARIANT("Surface Variant"),
  OUTLINE("Outline"),
  PRIMARY_TEXT("Primary Text"),
  SECONDARY_TEXT("Secondary Text"),
  DISABLED_TEXT("Disabled Text"),
  SELECTION("Selection"),
  ERROR("Error"),
  WARNING("Warning"),
  SUCCESS("Success"),
  INFO("Info"),
  ACCENT("Accent"),
}

private fun ThemePaletteColors.hexFor(role: ThemeColorRole): String = when (role) {
  ThemeColorRole.PRIMARY -> primaryHex
  ThemeColorRole.SECONDARY -> secondaryHex
  ThemeColorRole.TERTIARY -> tertiaryHex
  ThemeColorRole.BACKGROUND -> backgroundHex
  ThemeColorRole.SURFACE -> surfaceHex
  ThemeColorRole.SURFACE_VARIANT -> surfaceVariantHex
  ThemeColorRole.OUTLINE -> outlineHex
  ThemeColorRole.PRIMARY_TEXT -> primaryTextHex
  ThemeColorRole.SECONDARY_TEXT -> secondaryTextHex
  ThemeColorRole.DISABLED_TEXT -> disabledTextHex
  ThemeColorRole.SELECTION -> selectionHex
  ThemeColorRole.ERROR -> errorHex
  ThemeColorRole.WARNING -> warningHex
  ThemeColorRole.SUCCESS -> successHex
  ThemeColorRole.INFO -> infoHex
  ThemeColorRole.ACCENT -> accentHex
}

private fun ThemePaletteColors.withRole(role: ThemeColorRole, hex: String): ThemePaletteColors = when (role) {
  ThemeColorRole.PRIMARY -> copy(primaryHex = hex)
  ThemeColorRole.SECONDARY -> copy(secondaryHex = hex)
  ThemeColorRole.TERTIARY -> copy(tertiaryHex = hex)
  ThemeColorRole.BACKGROUND -> copy(backgroundHex = hex)
  ThemeColorRole.SURFACE -> copy(surfaceHex = hex)
  ThemeColorRole.SURFACE_VARIANT -> copy(surfaceVariantHex = hex)
  ThemeColorRole.OUTLINE -> copy(outlineHex = hex)
  ThemeColorRole.PRIMARY_TEXT -> copy(primaryTextHex = hex)
  ThemeColorRole.SECONDARY_TEXT -> copy(secondaryTextHex = hex)
  ThemeColorRole.DISABLED_TEXT -> copy(disabledTextHex = hex)
  ThemeColorRole.SELECTION -> copy(selectionHex = hex)
  ThemeColorRole.ERROR -> copy(errorHex = hex)
  ThemeColorRole.WARNING -> copy(warningHex = hex)
  ThemeColorRole.SUCCESS -> copy(successHex = hex)
  ThemeColorRole.INFO -> copy(infoHex = hex)
  ThemeColorRole.ACCENT -> copy(accentHex = hex)
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ThemeStudioScreen(
  vm: MainViewModel,
  initialThemeId: String? = null,
) {
  val context = LocalContext.current
  val personalization by vm.personalization.collectAsStateWithLifecycle()
  val resolved by vm.resolvedPersonalization.collectAsStateWithLifecycle()

  val starterTheme = remember(initialThemeId, personalization.customThemes) {
    val targetId = initialThemeId ?: resolved.effectiveAppearance.themeId
    personalization.customThemes.firstOrNull { it.id == targetId }
      ?: ThemeEngine.generateTheme(
        id = "theme_custom_${System.currentTimeMillis()}",
        name = "My Studio Theme",
        seedColor = Color(0xFF3B5BDB),
        strategy = ThemeGenerationStrategy.SEED_HARMONY,
      )
  }

  var draft by remember(starterTheme.id) { mutableStateOf(starterTheme) }
  var editDarkTab by remember { mutableIntStateOf(0) } // 0 = Light, 1 = Dark
  var selectedRole by remember { mutableStateOf(ThemeColorRole.PRIMARY) }
  var previewToggle by remember { mutableStateOf(true) }
  var previewSlider by remember { mutableFloatStateOf(0.65f) }
  var previewInput by remember { mutableStateOf("OmniKit Live Preview") }

  val currentPalette = if (editDarkTab == 1) draft.dark else draft.light
  val activeHex = currentPalette.hexFor(selectedRole)
  val activeColor = ThemeEngine.safeColor(activeHex, Color(0xFF3B5BDB))
  var hexText by remember(activeHex, editDarkTab, selectedRole) { mutableStateOf(activeHex) }
  val (hue, sat, valHsv) = remember(activeColor) { ColorEngine.rgbToHsv(activeColor.red, activeColor.green, activeColor.blue) }
  val (_, hslS, hslL) = remember(activeColor) { ColorEngine.rgbToHsl(activeColor.red, activeColor.green, activeColor.blue) }

  fun commitColor(newColor: Color) {
    val hex = ColorEngine.toHex(newColor)
    hexText = hex
    draft = if (editDarkTab == 1) {
      draft.copy(dark = draft.dark.withRole(selectedRole, hex))
    } else {
      draft.copy(light = draft.light.withRole(selectedRole, hex))
    }
    vm.pc.recordRecentColor(hex)
  }

  val photoLauncher = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
    if (uri != null) {
      runCatching {
        context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it) }
      }.getOrNull()?.let { bmp ->
        draft = ThemeEngine.generateFromBitmap(draft.id, draft.name.ifBlank { "Photo Palette" }, bmp)
        bmp.recycle()
      }
    }
  }

  val exportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
    if (uri != null) {
      runCatching {
        context.contentResolver.openOutputStream(uri)?.use { out ->
          val json = com.example.core.personalization.PersonalizationJsonCodec.encodeSingleTheme(draft)
          out.write(json.toByteArray(Charsets.UTF_8))
        }
        vm.pc.postMessage("Exported theme '${draft.name}' to JSON")
      }
    }
  }

  val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
    if (uri != null) {
      runCatching {
        context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
      }.getOrNull()?.let { raw ->
        vm.pc.importFromJson(raw)
      }
    }
  }

  val contrastItems = remember(currentPalette) { ThemeEngine.checkContrast(currentPalette) }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .verticalScroll(rememberScrollState())
      .padding(16.dp)
      .testTag("theme_studio_screen"),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    // 1. Theme Selection, Creation & Export Header
    OmniCard(accentColor = MaterialTheme.colorScheme.primary) {
      OmniSectionHeader("Theme Studio", "${personalization.customThemes.size} custom themes saved")
      Spacer(Modifier.height(8.dp))
      OutlinedTextField(
        value = draft.name,
        onValueChange = { draft = draft.copy(name = it) },
        label = { Text("Theme Name") },
        singleLine = true,
        modifier = Modifier.fillMaxWidth().testTag("theme_studio_name_input"),
      )
      Spacer(Modifier.height(8.dp))
      Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text("Pure Black OLED Dark Mode (#000000)")
        Switch(checked = draft.isOled, onCheckedChange = { draft = draft.copy(isOled = it) })
      }
      Spacer(Modifier.height(8.dp))
      Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OmniButton(
          onClick = {
            vm.pc.saveCustomTheme(draft, applyImmediately = true)
            vm.pc.postMessage("Saved & applied '${draft.name}'")
          },
          modifier = Modifier.weight(1f).testTag("theme_studio_save_apply"),
        ) {
          Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
          Spacer(Modifier.width(6.dp))
          Text("Save & Apply")
        }
        OmniOutlinedButton(
          onClick = {
            draft = ThemeEngine.generateTheme(
              id = "theme_custom_${System.currentTimeMillis()}",
              name = "New Custom Theme",
              seedColor = activeColor,
              strategy = ThemeGenerationStrategy.SEED_HARMONY,
            )
          },
          modifier = Modifier.weight(1f),
        ) {
          Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
          Spacer(Modifier.width(4.dp))
          Text("New Blank")
        }
      }
      Spacer(Modifier.height(8.dp))
      Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OmniOutlinedButton(
          onClick = { exportLauncher.launch("${draft.name.lowercase().replace(' ', '_')}.omnikit.json") },
          modifier = Modifier.weight(1f),
        ) {
          Icon(Icons.Default.Upload, contentDescription = null, modifier = Modifier.size(16.dp))
          Spacer(Modifier.width(4.dp))
          Text("Export JSON")
        }
        OmniOutlinedButton(
          onClick = { importLauncher.launch(arrayOf("application/json", "text/plain", "*/*")) },
          modifier = Modifier.weight(1f),
        ) {
          Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(16.dp))
          Spacer(Modifier.width(4.dp))
          Text("Import JSON")
        }
      }

      if (personalization.customThemes.isNotEmpty()) {
        Spacer(Modifier.height(10.dp))
        Text("Edit Existing Custom Themes", style = MaterialTheme.typography.labelLarge)
        Spacer(Modifier.height(4.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          personalization.customThemes.forEach { t ->
            FilterChip(
              selected = draft.id == t.id,
              onClick = { draft = t },
              label = { Text(t.name) },
              trailingIcon = {
                Icon(
                  Icons.Default.DeleteOutline,
                  contentDescription = "Delete ${t.name}",
                  modifier = Modifier.size(16.dp).clickable { vm.pc.deleteCustomTheme(t.id) },
                )
              },
            )
          }
        }
      }
    }

    // 2. Theme Palette Generators
    OmniCard {
      OmniSectionHeader("Smart Palette Generators", "Generate complete balanced light & dark roles")
      Spacer(Modifier.height(8.dp))
      FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        ThemeGenerationStrategy.entries.forEach { strat ->
          FilterChip(
            selected = false,
            onClick = {
              draft = ThemeEngine.generateTheme(draft.id, draft.name.ifBlank { strat.label }, activeColor, strat, draft.isOled)
            },
            label = { Text(strat.label) },
            modifier = Modifier.testTag("theme_gen_${strat.name}"),
          )
        }
        FilterChip(
          selected = false,
          onClick = {
            photoLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
          },
          leadingIcon = { Icon(Icons.Default.PhotoLibrary, contentDescription = null, modifier = Modifier.size(16.dp)) },
          label = { Text("From Photo") },
          modifier = Modifier.testTag("theme_gen_photo"),
        )
      }
    }

    // 3. Light/Dark Mode Tab & Role Picker
    OmniCard {
      OmniSegmentedControl(
        options = listOf(0, 1),
        selected = editDarkTab,
        onSelect = { editDarkTab = it },
        labelFor = { if (it == 0) "Light Palette" else "Dark Palette" },
      )
      Spacer(Modifier.height(10.dp))
      Text("Select Colour Role to Edit", style = MaterialTheme.typography.labelLarge)
      Spacer(Modifier.height(6.dp))
      FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        ThemeColorRole.entries.forEach { role ->
          val swatchColor = ThemeEngine.safeColor(currentPalette.hexFor(role), Color.Gray)
          FilterChip(
            selected = selectedRole == role,
            onClick = { selectedRole = role },
            leadingIcon = {
              Box(
                Modifier
                  .size(14.dp)
                  .clip(CircleShape)
                  .background(swatchColor)
                  .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape),
              )
            },
            label = { Text(role.label) },
            modifier = Modifier.testTag("theme_role_${role.name}"),
          )
        }
      }
    }

    // 4. Interactive HSV Colour Wheel + HEX/RGB/HSL/HSV Inputs + Recent Swatches
    OmniCard {
      OmniSectionHeader("Editing: ${selectedRole.label}", "HSV Wheel • HEX / RGB / HSL / HSV")
      Spacer(Modifier.height(10.dp))
      Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
        // Canvas HSV Colour Wheel
        Box(
          modifier = Modifier.size(156.dp),
          contentAlignment = Alignment.Center,
        ) {
          Canvas(
            modifier = Modifier
              .fillMaxSize()
              .pointerInput(valHsv) {
                fun pickAt(pos: Offset) {
                  val cx = size.width / 2f
                  val cy = size.height / 2f
                  val maxR = min(cx, cy)
                  val dx = pos.x - cx
                  val dy = pos.y - cy
                  val r = hypot(dx, dy).coerceAtMost(maxR)
                  val deg = ((Math.toDegrees(atan2(dy.toDouble(), dx.toDouble())).toFloat()) + 360f) % 360f
                  val s = (r / maxR).coerceIn(0f, 1f)
                  commitColor(ColorEngine.hsvToColor(deg, s, valHsv.coerceAtLeast(0.15f)))
                }
                detectTapGestures { pickAt(it) }
              }
              .pointerInput(valHsv) {
                detectDragGestures { change, _ ->
                  change.consume()
                  val cx = size.width / 2f
                  val cy = size.height / 2f
                  val maxR = min(cx, cy)
                  val dx = change.position.x - cx
                  val dy = change.position.y - cy
                  val r = hypot(dx, dy).coerceAtMost(maxR)
                  val deg = ((Math.toDegrees(atan2(dy.toDouble(), dx.toDouble())).toFloat()) + 360f) % 360f
                  val s = (r / maxR).coerceIn(0f, 1f)
                  commitColor(ColorEngine.hsvToColor(deg, s, valHsv.coerceAtLeast(0.15f)))
                }
              },
          ) {
            val radius = size.minDimension / 2f
            val sweepColors = listOf(Color.Red, Color.Yellow, Color.Green, Color.Cyan, Color.Blue, Color.Magenta, Color.Red)
            drawCircle(brush = Brush.sweepGradient(sweepColors), radius = radius)
            drawCircle(
              brush = Brush.radialGradient(listOf(Color.White, Color.Transparent), radius = radius),
              radius = radius,
            )
            val rad = Math.toRadians(hue.toDouble())
            val mx = center.x + (cos(rad) * sat * radius).toFloat()
            val my = center.y + (sin(rad) * sat * radius).toFloat()
            drawCircle(Color.White, radius = 9.dp.toPx(), center = Offset(mx, my), style = Stroke(2.5.dp.toPx()))
            drawCircle(activeColor, radius = 6.dp.toPx(), center = Offset(mx, my))
          }
        }

        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .height(36.dp)
              .clip(RoundedCornerShape(10.dp))
              .background(activeColor)
              .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(10.dp)),
          )
          OutlinedTextField(
            value = hexText,
            onValueChange = { input ->
              hexText = input
              ColorEngine.parseHex(input)?.let(::commitColor)
            },
            label = { Text("HEX") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("theme_hex_input"),
          )
          Text(
            "RGB(${(activeColor.red * 255).roundToInt()}, ${(activeColor.green * 255).roundToInt()}, ${(activeColor.blue * 255).roundToInt()})",
            style = OmniTextStyles.monoCode(MaterialTheme.typography.labelSmall),
          )
          Text(
            "HSL(${hue.roundToInt()}°, ${(hslS * 100).roundToInt()}%, ${(hslL * 100).roundToInt()}%)",
            style = OmniTextStyles.monoCode(MaterialTheme.typography.labelSmall),
          )
        }
      }

      Spacer(Modifier.height(8.dp))
      Text("Brightness / Value (${(valHsv * 100).roundToInt()}%)", style = MaterialTheme.typography.labelMedium)
      Slider(
        value = valHsv,
        onValueChange = { v -> commitColor(ColorEngine.hsvToColor(hue, sat, v)) },
        valueRange = 0.05f..1f,
      )
      Text("Saturation (${(sat * 100).roundToInt()}%)", style = MaterialTheme.typography.labelMedium)
      Slider(
        value = sat,
        onValueChange = { s -> commitColor(ColorEngine.hsvToColor(hue, s, valHsv)) },
        valueRange = 0f..1f,
      )

      Text("Recent & Quick Swatches", style = MaterialTheme.typography.labelMedium)
      Spacer(Modifier.height(4.dp))
      FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        (personalization.recentColorHexes + listOf("#111318", "#FFFFFF", "#3B5BDB", "#0CA678", "#AE3EC9", "#F08C00", "#E03131"))
          .distinct()
          .take(12)
          .forEach { swatchHex ->
            val col = ColorEngine.parseHex(swatchHex) ?: Color.Gray
            Box(
              modifier = Modifier
                .size(28.dp)
                .clip(CircleShape)
                .background(col)
                .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape)
                .clickable { commitColor(col) },
            )
          }
      }
    }

    // 5. Real-Time WCAG Contrast Checker
    OmniCard(modifier = Modifier.testTag("theme_contrast_card")) {
      OmniSectionHeader("WCAG Contrast Checker", "Real-time accessibility validation for ${if (editDarkTab == 1) "Dark" else "Light"} palette")
      Spacer(Modifier.height(8.dp))
      contrastItems.forEach { item ->
        Row(
          modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(item.pairName, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
            val badge = when {
              item.passesAAA -> "AAA Pass (${"%.2f".format(item.ratio)}:1)"
              item.passesAA -> "AA Pass (${"%.2f".format(item.ratio)}:1)"
              else -> "Low Contrast (${"%.2f".format(item.ratio)}:1)"
            }
            Text(
              badge,
              style = OmniTextStyles.tabularBody(MaterialTheme.typography.labelSmall),
              color = if (item.passesAA) Color(0xFF1B873F) else MaterialTheme.colorScheme.error,
            )
          }
          if (!item.passesAA && item.suggestedFixHex != null) {
            TextButton(onClick = {
              val fix = item.suggestedFixHex
              val updated = when (item.pairName) {
                "Primary Text on Background", "Primary Text on Surface" -> currentPalette.copy(primaryTextHex = fix)
                "Secondary Text on Surface" -> currentPalette.copy(secondaryTextHex = fix)
                else -> currentPalette
              }
              draft = if (editDarkTab == 1) draft.copy(dark = updated) else draft.copy(light = updated)
            }) {
              Icon(Icons.Default.AutoFixHigh, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(Modifier.width(4.dp))
              Text("Fix")
            }
          } else if (!item.passesAA) {
            Icon(Icons.Default.WarningAmber, contentDescription = "Low contrast", tint = MaterialTheme.colorScheme.error)
          } else {
            Icon(Icons.Default.CheckCircle, contentDescription = "Contrast passes", tint = Color(0xFF1B873F))
          }
        }
      }
    }

    // 6. Live Multi-Component Theme Preview
    val previewResolved = remember(draft, editDarkTab, resolved) {
      PersonalizationResolver.resolve(
        globalAppearance = resolved.effectiveAppearance.copy(
          themeId = draft.id,
          themeMode = if (editDarkTab == 1) ThemeMode.DARK else ThemeMode.LIGHT,
          useDynamicColor = false,
        ),
        state = personalization.copy(customThemes = listOf(draft) + personalization.customThemes.filterNot { it.id == draft.id }),
      )
    }

    OmniKitTheme(personalization = previewResolved, importedFonts = personalization.importedFonts) {
      OmniCard(accentColor = MaterialTheme.colorScheme.primary) {
        OmniSectionHeader("Live Theme Preview", "${draft.name} (${if (editDarkTab == 1) "Dark" else "Light"})")
        Spacer(Modifier.height(8.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          OmniButton(onClick = {}, modifier = Modifier.weight(1f)) { Text("Primary") }
          OmniOutlinedButton(onClick = {}, modifier = Modifier.weight(1f)) { Text("Secondary") }
        }
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
          value = previewInput,
          onValueChange = { previewInput = it },
          label = { Text("Sample Input Field") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(8.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(checked = previewToggle, onCheckedChange = { previewToggle = it })
            Text("Check & Switch")
          }
          Switch(checked = previewToggle, onCheckedChange = { previewToggle = it })
        }
        Slider(value = previewSlider, onValueChange = { previewSlider = it })
        OmniDonutChart(
          slices = listOf(
            DonutSlice("Primary", 45.0, MaterialTheme.colorScheme.primary, "45%"),
            DonutSlice("Secondary", 30.0, MaterialTheme.colorScheme.secondary, "30%"),
            DonutSlice("Tertiary", 25.0, MaterialTheme.colorScheme.tertiary, "25%"),
          ),
          centerTitle = "Live",
          centerSubtitle = "Preview",
          ringSize = 104.dp,
        )
      }
    }
  }
}
