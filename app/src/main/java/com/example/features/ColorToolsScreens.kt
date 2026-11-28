package com.example.features

import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Colorize
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import com.example.core.design.LocalResolvedPersonalization
import com.example.core.design.OmniCard
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.design.LocalSemanticColors
import com.example.core.design.MotionPreset
import com.example.core.design.OmniAnimatedResultText
import com.example.core.design.OmniBannerCard
import com.example.core.design.OmniBannerKind
import com.example.core.design.OmniButton
import com.example.core.design.OmniCard
import com.example.core.design.OmniCopyRow
import com.example.core.design.OmniEmptyState
import com.example.core.design.OmniLoadingCard
import com.example.core.design.OmniOutlinedButton
import com.example.core.design.OmniSectionHeader
import com.example.core.design.OmniSegmentedControl
import com.example.core.design.OmniTextStyles
import com.example.core.design.copyToClipboard
import com.example.core.design.rememberOmniMotion
import com.example.domain.ColorEngine
import com.example.domain.ColorVisionType
import com.example.domain.ImageProcessingEngine
import com.example.domain.PaletteHarmony
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun ColorPickerScreen() {
  val motion = rememberOmniMotion()
  val resolved = LocalResolvedPersonalization.current
  val colorPreset = resolved.toolPresets.color
  val wheelOverride = resolved.componentOverride("color_picker", "color_wheel_panel")
  val hexStripOverride = resolved.componentOverride("color_picker", "color_hex_strip")
  var hue by remember { mutableFloatStateOf(255f) }
  var sat by remember { mutableFloatStateOf(0.70f) }
  var value by remember { mutableFloatStateOf(0.85f) }
  var alpha by remember { mutableFloatStateOf(1f) }
  var hexInput by remember { mutableStateOf("#6750A4") }
  var recent by remember { mutableStateOf(listOf(Color(0xFF6750A4), Color(0xFF0EA5E9), Color(0xFF10B981))) }
  var favs by remember { mutableStateOf(setOf("#6750A4")) }

  val color = remember(hue, sat, value, alpha) { ColorEngine.hsvToColor(hue, sat, value, alpha) }
  val animatedPreview by animateColorAsState(
    targetValue = color,
    animationSpec = motion.tweenSpec(MotionPreset.QUICK),
    label = "picker_swatch",
  )
  val hex = ColorEngine.toHex(color, includeAlpha = alpha < 0.999f)
  val r = (color.red * 255).roundToInt()
  val g = (color.green * 255).roundToInt()
  val b = (color.blue * 255).roundToInt()
  val (hslH, hslS, hslL) = ColorEngine.rgbToHsl(color.red, color.green, color.blue)

  fun applyColor(c: Color) {
    val (nh, ns, nv) = ColorEngine.rgbToHsv(c.red, c.green, c.blue)
    hue = nh; sat = ns; value = nv; alpha = c.alpha
    hexInput = ColorEngine.toHex(c, includeAlpha = c.alpha < 0.999f)
    recent = (listOf(c) + recent).distinct().take(8)
  }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .verticalScroll(rememberScrollState())
      .padding(resolved.effectiveDensity.screenMarginDp.dp),
    verticalArrangement = Arrangement.spacedBy(resolved.effectiveDensity.sectionGapDp.dp),
  ) {
    OmniCard(componentOverride = wheelOverride) {
      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Box(
          modifier = Modifier.size(64.dp).clip(RoundedCornerShape(14.dp)).background(animatedPreview).border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(14.dp)),
        )
        Column(modifier = Modifier.weight(1f)) {
          Text(hex, style = OmniTextStyles.monoCode(MaterialTheme.typography.titleLarge), fontWeight = FontWeight.Bold)
          Text("RGB($r, $g, $b) • A ${(alpha * 100).roundToInt()}%", style = OmniTextStyles.tabularBody(MaterialTheme.typography.bodySmall))
        }
        IconButton(onClick = {
          favs = if (hex in favs) favs - hex else favs + hex
          recent = (listOf(color) + recent).distinct().take(8)
        }) {
          Icon(if (hex in favs) Icons.Filled.Star else Icons.Outlined.StarBorder, contentDescription = "Favourite colour")
        }
      }
      Spacer(Modifier.height(12.dp))
      val wheelDp = (210f * colorPreset.wheelSize.scale * (wheelOverride?.size?.scale ?: 1f)).coerceIn(148f, 290f).dp
      Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        Canvas(
          modifier = Modifier
            .size(wheelDp)
            .pointerInput(Unit) {
              detectTapGestures { pos ->
                val cx = size.width / 2f
                val cy = size.height / 2f
                val dx = pos.x - cx
                val dy = pos.y - cy
                val radius = size.width / 2f
                val dist = hypot(dx, dy).coerceAtMost(radius)
                val angleDeg = ((Math.toDegrees(atan2(dy.toDouble(), dx.toDouble())) + 360.0) % 360.0).toFloat()
                hue = angleDeg
                sat = (dist / radius).coerceIn(0f, 1f)
                hexInput = ColorEngine.toHex(ColorEngine.hsvToColor(hue, sat, value, alpha))
              }
            },
        ) {
          val radius = size.minDimension / 2f
          val segments = 72
          for (i in 0 until segments) {
            val a1 = (i * 360f / segments)
            drawArc(
              color = ColorEngine.hsvToColor(a1, 1f, 1f),
              startAngle = a1,
              sweepAngle = 360f / segments + 1f,
              useCenter = true,
            )
          }
          drawCircle(brush = Brush.radialGradient(listOf(Color.White, Color.Transparent)), radius = radius)
          val rad = Math.toRadians(hue.toDouble())
          val px = center.x + (sat * radius * cos(rad)).toFloat()
          val py = center.y + (sat * radius * sin(rad)).toFloat()
          drawCircle(Color.Black, radius = 9.dp.toPx(), center = Offset(px, py), style = Stroke(3.dp.toPx()))
          drawCircle(Color.White, radius = 7.dp.toPx(), center = Offset(px, py), style = Stroke(2.dp.toPx()))
        }
      }
      Spacer(Modifier.height(10.dp))
      Text("Brightness (V): ${(value * 100).roundToInt()}%", style = OmniTextStyles.tabularBody(MaterialTheme.typography.bodyMedium))
      Slider(value = value, onValueChange = { value = it; hexInput = ColorEngine.toHex(ColorEngine.hsvToColor(hue, sat, value, alpha)) })
      Text("Alpha: ${(alpha * 100).roundToInt()}%", style = OmniTextStyles.tabularBody(MaterialTheme.typography.bodyMedium))
      Slider(value = alpha, onValueChange = { alpha = it; hexInput = ColorEngine.toHex(ColorEngine.hsvToColor(hue, sat, value, alpha), alpha < 0.999f) })

      Text("RGB Sliders ($r, $g, $b)", style = OmniTextStyles.tabularBody(MaterialTheme.typography.bodyMedium))
      Slider(value = color.red, onValueChange = { applyColor(Color(it, color.green, color.blue, alpha)) })
      Slider(value = color.green, onValueChange = { applyColor(Color(color.red, it, color.blue, alpha)) })
      Slider(value = color.blue, onValueChange = { applyColor(Color(color.red, color.green, it, alpha)) })

      OutlinedTextField(
        value = hexInput,
        onValueChange = { txt ->
          hexInput = txt
          ColorEngine.parseHex(txt)?.let { parsed ->
            val (nh, ns, nv) = ColorEngine.rgbToHsv(parsed.red, parsed.green, parsed.blue)
            hue = nh; sat = ns; value = nv; alpha = parsed.alpha
          }
        },
        label = { Text("HEX Input (#RRGGBB or #AARRGGBB)") },
        modifier = Modifier.fillMaxWidth(),
      )
    }

    if (colorPreset.showHexPanel) {
      OmniCard(componentOverride = hexStripOverride) {
        OmniCopyRow("HEX", hex, isMonospace = true)
        Spacer(Modifier.height(6.dp))
        OmniCopyRow("RGB", "rgb($r, $g, $b)", isMonospace = true)
        Spacer(Modifier.height(6.dp))
        OmniCopyRow("HSL", "hsl(${hslH.roundToInt()}°, ${(hslS * 100).roundToInt()}%, ${(hslL * 100).roundToInt()}%)", isMonospace = true)
        Spacer(Modifier.height(6.dp))
        OmniCopyRow("HSV", "hsv(${hue.roundToInt()}°, ${(sat * 100).roundToInt()}%, ${(value * 100).roundToInt()}%)", isMonospace = true)
      }
    }

    OmniCard {
      OmniSectionHeader("Recent & Favourite Swatches")
      Spacer(Modifier.height(6.dp))
      Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        recent.forEach { c ->
          Box(modifier = Modifier.size(36.dp).clip(CircleShape).background(c).border(1.dp, MaterialTheme.colorScheme.outline, CircleShape).clickable { applyColor(c) })
        }
        favs.mapNotNull { ColorEngine.parseHex(it) }.forEach { c ->
          Box(modifier = Modifier.size(36.dp).clip(CircleShape).background(c).border(2.dp, MaterialTheme.colorScheme.primary, CircleShape).clickable { applyColor(c) })
        }
      }
    }
  }
}

@Composable
fun PhotoColorPickerScreen(vm: MainViewModel) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  var bmp by remember { mutableStateOf<Bitmap?>(null) }
  var pickedColor by remember { mutableStateOf(Color(0xFF3B82F6)) }
  var sampledPoint by remember { mutableStateOf<Pair<Int, Int>?>(null) }
  var dominant by remember { mutableStateOf<List<Color>>(emptyList()) }
  var avgColor by remember { mutableStateOf<Color?>(null) }
  var isLoading by remember { mutableStateOf(false) }
  var status by remember { mutableStateOf<String?>(null) }

  val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
    if (uri != null) {
      isLoading = true
      scope.launch(Dispatchers.IO) {
        val loaded = ImageProcessingEngine.decodeSampledBitmap(context.contentResolver, uri, 1200)
        if (loaded != null) {
          val dom = ColorEngine.extractPaletteFromBitmap(loaded, 5)
          val avg = ColorEngine.averageColor(loaded)
          withContext(Dispatchers.Main) {
            bmp = loaded; dominant = dom; avgColor = avg; pickedColor = dom.first(); isLoading = false
          }
        } else {
          withContext(Dispatchers.Main) { isLoading = false }
        }
      }
    }
  }

  Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
    if (bmp == null && !isLoading) {
      OmniEmptyState(
        icon = Icons.Default.Colorize,
        title = "Sample Colours from Any Photo",
        subtitle = "Pick a photograph, tap anywhere to sample exact pixels with a 7×7 magnifier, and extract dominant colours.",
        actionLabel = "Select Photograph",
        onAction = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
      )
    } else {
      if (isLoading) OmniLoadingCard("Decoding photograph & extracting dominant colours…")
      OmniCard {
        OmniOutlinedButton(onClick = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }, modifier = Modifier.fillMaxWidth()) {
          Text("Select Another Photograph (Tap Pixels to Sample)")
        }
        bmp?.let { b ->
          Spacer(Modifier.height(10.dp))
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .aspectRatio(b.width.toFloat() / b.height.toFloat())
              .pointerInput(b) {
                detectTapGestures { offset ->
                  val px = ((offset.x / size.width) * b.width).roundToInt().coerceIn(0, b.width - 1)
                  val py = ((offset.y / size.height) * b.height).roundToInt().coerceIn(0, b.height - 1)
                  sampledPoint = px to py
                  pickedColor = Color(b.getPixel(px, py))
                }
              },
          ) {
            Image(bitmap = b.asImageBitmap(), contentDescription = "Sample photo", modifier = Modifier.fillMaxSize(), contentScale = ContentScale.FillBounds)
          }
          sampledPoint?.let { (px, py) ->
            Spacer(Modifier.height(8.dp))
            Text("Sampled pixel ($px, $py) — 7×7 Zoom Patch:", style = OmniTextStyles.tabularBody(MaterialTheme.typography.bodySmall))
            Spacer(Modifier.height(4.dp))
            Canvas(modifier = Modifier.size(64.dp).border(1.dp, MaterialTheme.colorScheme.outline)) {
              val half = 3
              val cellW = size.width / 7f
              for (dy in -half..half) {
                for (dx in -half..half) {
                  val sx = (px + dx).coerceIn(0, b.width - 1)
                  val sy = (py + dy).coerceIn(0, b.height - 1)
                  drawRect(Color(b.getPixel(sx, sy)), topLeft = Offset((dx + half) * cellW, (dy + half) * cellW), size = androidx.compose.ui.geometry.Size(cellW, cellW))
                }
              }
              drawRect(Color.White, topLeft = Offset(3 * cellW, 3 * cellW), size = androidx.compose.ui.geometry.Size(cellW, cellW), style = Stroke(2f))
            }
          }
        }
      }

      OmniCard {
        val hex = ColorEngine.toHex(pickedColor)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
          Box(modifier = Modifier.size(48.dp).clip(RoundedCornerShape(10.dp)).background(pickedColor))
          Column {
            Text(hex, fontWeight = FontWeight.Bold, style = OmniTextStyles.monoCode(MaterialTheme.typography.titleMedium))
            Text("RGB(${(pickedColor.red * 255).roundToInt()}, ${(pickedColor.green * 255).roundToInt()}, ${(pickedColor.blue * 255).roundToInt()})", style = OmniTextStyles.tabularBody(MaterialTheme.typography.bodySmall))
          }
        }
        Spacer(Modifier.height(8.dp))
        OmniCopyRow("Sampled HEX", hex, isMonospace = true)
        avgColor?.let { avg ->
          Spacer(Modifier.height(6.dp))
          OmniCopyRow("Average Image Colour", ColorEngine.toHex(avg), isMonospace = true)
        }
        if (dominant.isNotEmpty()) {
          Spacer(Modifier.height(8.dp))
          OmniSectionHeader("Dominant Colours")
          Spacer(Modifier.height(4.dp))
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            dominant.forEach { c ->
              Box(modifier = Modifier.size(36.dp).clip(CircleShape).background(c).border(1.dp, MaterialTheme.colorScheme.outline, CircleShape).clickable { pickedColor = c })
            }
          }
          Spacer(Modifier.height(8.dp))
          OmniOutlinedButton(onClick = {
            vm.savePalette("Photo Sample", dominant.map { ColorEngine.toHex(it) }, "Photo Picker")
            status = "Saved dominant colours to Palettes!"
          }) { Text("Save Dominant Colours to Palette") }
        }
      }
      status?.let {
        OmniBannerCard(title = "Palette Saved", message = it, kind = OmniBannerKind.SUCCESS)
      }
    }
  }
}

@Composable
fun ImagePaletteGeneratorScreen(vm: MainViewModel) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val saved by vm.savedPalettes.collectAsStateWithLifecycle()
  var colorCount by remember { mutableIntStateOf(6) }
  var extracted by remember { mutableStateOf<List<Color>>(emptyList()) }
  var paletteName by remember { mutableStateOf("My Photo Palette") }
  var showDarkVariant by remember { mutableStateOf(false) }
  var isLoading by remember { mutableStateOf(false) }
  var savedStatus by remember { mutableStateOf<String?>(null) }

  val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
    if (uri != null) {
      isLoading = true
      scope.launch(Dispatchers.IO) {
        val bmp = ImageProcessingEngine.decodeSampledBitmap(context.contentResolver, uri, 800)
        if (bmp != null) {
          val pal = ColorEngine.extractPaletteFromBitmap(bmp, colorCount)
          withContext(Dispatchers.Main) { extracted = pal; isLoading = false }
        } else {
          withContext(Dispatchers.Main) { isLoading = false }
        }
      }
    }
  }

  Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
    OmniCard {
      Text("Number of colours: $colorCount", style = OmniTextStyles.tabularBody(MaterialTheme.typography.bodyMedium))
      Slider(value = colorCount.toFloat(), onValueChange = { colorCount = it.roundToInt() }, valueRange = 3f..10f, steps = 6)
      OmniButton(onClick = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }, modifier = Modifier.fillMaxWidth()) {
        Text("Pick Photograph & Extract Palette")
      }
      Spacer(Modifier.height(8.dp))
      OmniSegmentedControl(
        options = listOf(false, true),
        selected = showDarkVariant,
        onSelect = { showDarkVariant = it },
        labelFor = { if (it) "Dark Variation" else "Balanced / Light" },
      )
    }

    if (isLoading) OmniLoadingCard("Extracting dominant colour clusters…")

    if (extracted.isEmpty() && !isLoading) {
      OmniEmptyState(
        icon = Icons.Default.Palette,
        title = "Extract a Palette from Any Photo",
        subtitle = "Pick a photograph above to extract $colorCount coordinated swatches with HEX, RGB, and HSL values.",
        actionLabel = "Pick Photograph",
        onAction = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
      )
    } else if (extracted.isNotEmpty()) {
      val shown = extracted.map { c ->
        if (!showDarkVariant) c
        else {
          val (h, s, l) = ColorEngine.rgbToHsl(c.red, c.green, c.blue)
          ColorEngine.hslToColor(h, s, (l * 0.65f).coerceIn(0.12f, 0.55f))
        }
      }
      OmniCard {
        shown.forEach { c ->
          val hex = ColorEngine.toHex(c)
          val (h, s, l) = ColorEngine.rgbToHsl(c.red, c.green, c.blue)
          Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(modifier = Modifier.size(38.dp).clip(RoundedCornerShape(8.dp)).background(c))
            Column(modifier = Modifier.weight(1f)) {
              Text(hex, style = OmniTextStyles.monoCode(MaterialTheme.typography.titleSmall), fontWeight = FontWeight.Bold)
              Text("RGB(${(c.red * 255).roundToInt()}, ${(c.green * 255).roundToInt()}, ${(c.blue * 255).roundToInt()}) • HSL(${h.roundToInt()}°, ${(s * 100).roundToInt()}%, ${(l * 100).roundToInt()}%)", style = OmniTextStyles.tabularBody(MaterialTheme.typography.bodySmall))
            }
            TextButton(onClick = { copyToClipboard(context, "Color", hex) }) { Text("Copy") }
          }
        }
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(value = paletteName, onValueChange = { paletteName = it }, label = { Text("Palette Name") }, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          OmniButton(onClick = {
            vm.savePalette(paletteName, shown.map { ColorEngine.toHex(it) }, "Image")
            savedStatus = "Saved '$paletteName' locally."
          }) { Text("Save Palette") }
          OmniOutlinedButton(onClick = { copyToClipboard(context, "Palette", shown.joinToString(", ") { ColorEngine.toHex(it) }) }) { Text("Copy All") }
        }
      }
      savedStatus?.let {
        OmniBannerCard(title = "Saved to Library", message = it, kind = OmniBannerKind.SUCCESS)
      }
    }

    if (saved.isNotEmpty()) {
      OmniCard {
        OmniSectionHeader("Saved Palettes (${saved.size})")
        saved.forEach { p ->
          Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Column(modifier = Modifier.weight(1f)) {
              Text(p.name, fontWeight = FontWeight.SemiBold)
              Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                p.hexColorsCsv.split(",").mapNotNull { ColorEngine.parseHex(it) }.forEach { c ->
                  Box(modifier = Modifier.size(20.dp).clip(CircleShape).background(c))
                }
              }
            }
            TextButton(onClick = { copyToClipboard(context, p.name, p.hexColorsCsv) }) { Text("Export") }
            TextButton(onClick = { vm.deletePalette(p.id) }) { Text("Delete") }
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RandomPaletteScreen(vm: MainViewModel) {
  val context = LocalContext.current
  val motion = rememberOmniMotion()
  var harmony by remember { mutableStateOf(PaletteHarmony.TRIADIC) }
  var colors by remember { mutableStateOf(ColorEngine.generateHarmony(PaletteHarmony.TRIADIC, 5)) }
  var locked by remember { mutableStateOf(List(5) { false }) }
  var saveMsg by remember { mutableStateOf<String?>(null) }

  Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
      PaletteHarmony.entries.forEach { h ->
        FilterChip(selected = harmony == h, onClick = { harmony = h }, label = { Text(h.label) })
      }
    }
    OmniButton(onClick = {
      val locks = colors.mapIndexed { idx, c -> if (locked.getOrElse(idx) { false }) c else null }
      colors = ColorEngine.generateHarmony(harmony, 5, locks)
      saveMsg = null
    }, modifier = Modifier.fillMaxWidth()) { Text("Generate Harmony Palette") }

    OmniCard {
      colors.forEachIndexed { idx, c ->
        val animC by animateColorAsState(c, motion.tweenSpec(MotionPreset.STANDARD), label = "pal_$idx")
        val hex = ColorEngine.toHex(c)
        val isLock = locked.getOrElse(idx) { false }
        Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          Box(modifier = Modifier.size(44.dp).clip(RoundedCornerShape(10.dp)).background(animC))
          Text(hex, style = OmniTextStyles.monoCode(MaterialTheme.typography.titleMedium), fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
          IconButton(onClick = { locked = locked.toMutableList().also { it[idx] = !isLock } }) {
            Icon(if (isLock) Icons.Default.Lock else Icons.Default.LockOpen, contentDescription = "Lock colour")
          }
          TextButton(onClick = { copyToClipboard(context, "Hex", hex) }) { Text("Copy") }
        }
      }
      Spacer(Modifier.height(6.dp))
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OmniOutlinedButton(onClick = {
          vm.savePalette("${harmony.label} Palette", colors.map { ColorEngine.toHex(it) }, harmony.label)
          saveMsg = "Saved '${harmony.label} Palette' to Palettes!"
        }) { Text("Save Palette") }
        OmniOutlinedButton(onClick = { copyToClipboard(context, "Palette", colors.joinToString(", ") { ColorEngine.toHex(it) }) }) { Text("Copy All") }
      }
    }
    saveMsg?.let {
      OmniBannerCard(title = "Palette Saved", message = it, kind = OmniBannerKind.SUCCESS)
    }
  }
}

@Composable
fun GradientGeneratorScreen() {
  var isLinear by remember { mutableStateOf(true) }
  var angle by remember { mutableFloatStateOf(135f) }
  var color1Hex by remember { mutableStateOf("#6750A4") }
  var color2Hex by remember { mutableStateOf("#D0BCFF") }
  var color3Hex by remember { mutableStateOf("") }
  var opacity by remember { mutableFloatStateOf(1f) }

  val c1 = (ColorEngine.parseHex(color1Hex) ?: Color(0xFF6750A4)).copy(alpha = opacity)
  val c2 = (ColorEngine.parseHex(color2Hex) ?: Color(0xFFD0BCFF)).copy(alpha = opacity)
  val c3 = color3Hex.takeIf { it.isNotBlank() }?.let { ColorEngine.parseHex(it)?.copy(alpha = opacity) }
  val stopColors = listOfNotNull(c1, c2, c3)

  val css = remember(isLinear, angle, color1Hex, color2Hex, color3Hex, opacity) {
    val hexList = listOfNotNull(
      ColorEngine.toHex(c1, opacity < 0.99f),
      ColorEngine.toHex(c2, opacity < 0.99f),
      c3?.let { ColorEngine.toHex(it, opacity < 0.99f) },
    ).joinToString(", ")
    if (isLinear) "background: linear-gradient(${angle.roundToInt()}deg, $hexList);"
    else "background: radial-gradient(circle, $hexList);"
  }

  Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .height(175.dp)
        .clip(MaterialTheme.shapes.large)
        .background(
          if (isLinear) {
            val rad = Math.toRadians(angle.toDouble())
            val dx = cos(rad).toFloat()
            val dy = sin(rad).toFloat()
            Brush.linearGradient(
              colors = stopColors,
              start = Offset(500f * (0.5f - dx * 0.5f), 500f * (0.5f - dy * 0.5f)),
              end = Offset(500f * (0.5f + dx * 0.5f), 500f * (0.5f + dy * 0.5f)),
            )
          } else {
            Brush.radialGradient(colors = stopColors)
          },
        ),
    )

    // Live interactive multi-stop gradient bar preview
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .height(22.dp)
        .clip(RoundedCornerShape(11.dp))
        .background(Brush.horizontalGradient(stopColors))
        .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f), RoundedCornerShape(11.dp)),
    ) {
      Row(modifier = Modifier.fillMaxSize().padding(horizontal = 4.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        stopColors.forEach { stop ->
          Box(modifier = Modifier.size(14.dp).clip(CircleShape).background(stop).border(2.dp, Color.White, CircleShape))
        }
      }
    }

    OmniCard {
      OmniSegmentedControl(
        options = listOf(true, false),
        selected = isLinear,
        onSelect = { isLinear = it },
        labelFor = { if (it) "Linear Gradient" else "Radial Gradient" },
      )
      Spacer(Modifier.height(8.dp))
      OmniOutlinedButton(onClick = {
        color1Hex = ColorEngine.toHex(ColorEngine.hslToColor(Random.nextFloat() * 360f, 0.7f, 0.5f))
        color2Hex = ColorEngine.toHex(ColorEngine.hslToColor(Random.nextFloat() * 360f, 0.7f, 0.65f))
      }, modifier = Modifier.fillMaxWidth()) { Text("Randomize Stop Colours") }
      if (isLinear) {
        Spacer(Modifier.height(6.dp))
        Text("Angle: ${angle.roundToInt()}°", style = OmniTextStyles.tabularBody(MaterialTheme.typography.bodyMedium))
        Slider(value = angle, onValueChange = { angle = it }, valueRange = 0f..360f)
      }
      Text("Opacity: ${(opacity * 100).roundToInt()}%", style = OmniTextStyles.tabularBody(MaterialTheme.typography.bodyMedium))
      Slider(value = opacity, onValueChange = { opacity = it }, valueRange = 0.1f..1f)
      OutlinedTextField(value = color1Hex, onValueChange = { color1Hex = it }, label = { Text("Stop 1 HEX") }, modifier = Modifier.fillMaxWidth())
      Spacer(Modifier.height(6.dp))
      OutlinedTextField(value = color2Hex, onValueChange = { color2Hex = it }, label = { Text("Stop 2 HEX") }, modifier = Modifier.fillMaxWidth())
      Spacer(Modifier.height(6.dp))
      OutlinedTextField(value = color3Hex, onValueChange = { color3Hex = it }, label = { Text("Optional Stop 3 HEX") }, modifier = Modifier.fillMaxWidth())
    }

    OmniCopyRow("CSS Gradient", css, isMonospace = true)
  }
}

@Composable
fun ContrastCheckerScreen() {
  val sem = LocalSemanticColors.current
  var fgHex by remember { mutableStateOf("#111318") }
  var bgHex by remember { mutableStateOf("#F8FAFC") }
  val fg = ColorEngine.parseHex(fgHex) ?: Color.Black
  val bg = ColorEngine.parseHex(bgHex) ?: Color.White
  val ratio = ColorEngine.contrastRatio(fg, bg)

  Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
    Box(
      modifier = Modifier.fillMaxWidth().clip(MaterialTheme.shapes.medium).background(bg).border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f), MaterialTheme.shapes.medium).padding(20.dp),
    ) {
      Column {
        Text("Sample Heading (Large Text)", style = MaterialTheme.typography.headlineSmall, color = fg, fontWeight = FontWeight.Bold)
        Text("Sample body paragraph demonstrating readability at this contrast ratio.", style = MaterialTheme.typography.bodyLarge, color = fg)
      }
    }
    OmniCard {
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(value = fgHex, onValueChange = { fgHex = it }, label = { Text("Foreground HEX") }, modifier = Modifier.weight(1f))
        OutlinedTextField(value = bgHex, onValueChange = { bgHex = it }, label = { Text("Background HEX") }, modifier = Modifier.weight(1f))
      }
      Spacer(Modifier.height(8.dp))
      OmniOutlinedButton(onClick = { val t = fgHex; fgHex = bgHex; bgHex = t }, modifier = Modifier.fillMaxWidth()) { Text("Swap Foreground / Background") }
    }
    OmniCard {
      OmniAnimatedResultText("Contrast Ratio: ${"%.2f".format(ratio)} : 1")
      Spacer(Modifier.height(8.dp))
      LinearProgressIndicator(
        progress = { (ratio / 21.0).toFloat().coerceIn(0f, 1f) },
        color = if (ratio >= 4.5) sem.success else if (ratio >= 3.0) sem.warning else MaterialTheme.colorScheme.error,
        modifier = Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(5.dp)),
      )
      Spacer(Modifier.height(10.dp))
      val checks = listOf(
        "WCAG AA Normal Text (>= 4.5:1)" to (ratio >= 4.5),
        "WCAG AAA Normal Text (>= 7.0:1)" to (ratio >= 7.0),
        "WCAG AA Large Text (>= 3.0:1)" to (ratio >= 3.0),
        "WCAG AAA Large Text (>= 4.5:1)" to (ratio >= 4.5),
      )
      checks.forEach { (label, pass) ->
        Row(modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp), horizontalArrangement = Arrangement.SpaceBetween) {
          Text(label)
          Text(if (pass) "PASS" else "FAIL", fontWeight = FontWeight.Bold, color = if (pass) sem.success else MaterialTheme.colorScheme.error)
        }
      }
    }
    OmniBannerCard(
      title = if (ratio >= 7.0) "AAA Accessible Contrast" else if (ratio >= 4.5) "AA Normal Text Compliant" else if (ratio >= 3.0) "Large Text Only (AA)" else "Insufficient Contrast",
      message = if (ratio >= 4.5) "Passes WCAG AA for both normal body text and large headings."
      else "Increase luminance separation between foreground and background for comfortable reading.",
      kind = if (ratio >= 4.5) OmniBannerKind.SUCCESS else if (ratio >= 3.0) OmniBannerKind.WARNING else OmniBannerKind.ERROR,
    )
  }
}

@Composable
fun ColorBlindnessSimScreen() {
  var hex by remember { mutableStateOf("#E11D48") }
  val base = ColorEngine.parseHex(hex) ?: Color(0xFFE11D48)

  Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
    OmniCard {
      OutlinedTextField(value = hex, onValueChange = { hex = it }, label = { Text("Source Colour HEX") }, modifier = Modifier.fillMaxWidth())
    }
    ColorVisionType.entries.forEach { type ->
      val sim = ColorEngine.simulateColorBlindness(base, type)
      val simHex = ColorEngine.toHex(sim)
      OmniCard {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
          Box(modifier = Modifier.size(48.dp).clip(RoundedCornerShape(10.dp)).background(sim))
          Column(modifier = Modifier.weight(1f)) {
            Text(type.label, fontWeight = FontWeight.Bold)
            Text(type.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
          }
          Text(simHex, style = OmniTextStyles.monoCode(MaterialTheme.typography.labelLarge), fontWeight = FontWeight.SemiBold)
        }
      }
    }
  }
}

