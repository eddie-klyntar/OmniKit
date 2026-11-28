package com.example.domain

import android.graphics.Bitmap
import android.graphics.Color as AndroidColor
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.random.Random

enum class PaletteHarmony(val label: String) {
  COMPLEMENTARY("Complementary"),
  ANALOGOUS("Analogous"),
  TRIADIC("Triadic"),
  TETRADIC("Tetradic"),
  SPLIT_COMPLEMENTARY("Split Complementary"),
  MONOCHROMATIC("Monochromatic"),
  PASTEL("Pastel"),
  DARK("Dark"),
  HIGH_CONTRAST("High Contrast"),
  RANDOM("Random"),
}

enum class ColorVisionType(val label: String, val description: String) {
  NORMAL("Normal Vision", "Trichromatic colour vision"),
  PROTANOPIA("Protanopia", "Red-blindness (L-cone deficiency)"),
  DEUTERANOPIA("Deuteranopia", "Green-blindness (M-cone deficiency)"),
  TRITANOPIA("Tritanopia", "Blue-blindness (S-cone deficiency)"),
  ACHROMATOPSIA("Achromatopsia", "Total colour blindness (monochromacy)"),
}

object ColorEngine {
  fun toHex(color: Color, includeAlpha: Boolean = false): String {
    val argb = color.toArgb()
    return if (includeAlpha) {
      "#%08X".format(argb)
    } else {
      "#%06X".format(argb and 0xFFFFFF)
    }
  }

  fun parseHex(hex: String): Color? {
    val clean = hex.trim().removePrefix("#")
    return when (clean.length) {
      6 -> clean.toLongOrNull(16)?.let { Color((0xFF000000L or it).toInt()) }
      8 -> clean.toLongOrNull(16)?.let { Color(it.toInt()) }
      else -> null
    }
  }

  fun rgbToHsl(r: Float, g: Float, b: Float): Triple<Float, Float, Float> {
    val maxC = max(r, max(g, b))
    val minC = min(r, min(g, b))
    val l = (maxC + minC) / 2f
    if (maxC == minC) return Triple(0f, 0f, l)
    val d = maxC - minC
    val s = if (l > 0.5f) d / (2f - maxC - minC) else d / (maxC + minC)
    val h = when (maxC) {
      r -> ((g - b) / d + (if (g < b) 6f else 0f))
      g -> ((b - r) / d + 2f)
      else -> ((r - g) / d + 4f)
    } * 60f
    return Triple(h, s, l)
  }

  fun hslToColor(h: Float, s: Float, l: Float, alpha: Float = 1f): Color {
    val hue = ((h % 360f) + 360f) % 360f
    val c = (1f - abs(2f * l - 1f)) * s
    val x = c * (1f - abs((hue / 60f) % 2f - 1f))
    val m = l - c / 2f
    val (r1, g1, b1) = when {
      hue < 60f -> Triple(c, x, 0f)
      hue < 120f -> Triple(x, c, 0f)
      hue < 180f -> Triple(0f, c, x)
      hue < 240f -> Triple(0f, x, c)
      hue < 300f -> Triple(x, 0f, c)
      else -> Triple(c, 0f, x)
    }
    return Color((r1 + m).coerceIn(0f, 1f), (g1 + m).coerceIn(0f, 1f), (b1 + m).coerceIn(0f, 1f), alpha)
  }

  fun rgbToHsv(r: Float, g: Float, b: Float): Triple<Float, Float, Float> {
    val arr = FloatArray(3)
    AndroidColor.RGBToHSV((r * 255).roundToInt(), (g * 255).roundToInt(), (b * 255).roundToInt(), arr)
    return Triple(arr[0], arr[1], arr[2])
  }

  fun hsvToColor(h: Float, s: Float, v: Float, alpha: Float = 1f): Color {
    val intColor = AndroidColor.HSVToColor((alpha * 255).roundToInt(), floatArrayOf(((h % 360f) + 360f) % 360f, s.coerceIn(0f, 1f), v.coerceIn(0f, 1f)))
    return Color(intColor)
  }

  fun relativeLuminance(c: Color): Double {
    fun lin(ch: Float): Double {
      val v = ch.toDouble()
      return if (v <= 0.03928) v / 12.92 else ((v + 0.055) / 1.055).pow(2.4)
    }
    return 0.2126 * lin(c.red) + 0.7152 * lin(c.green) + 0.0722 * lin(c.blue)
  }

  fun contrastRatio(fg: Color, bg: Color): Double {
    val l1 = relativeLuminance(fg)
    val l2 = relativeLuminance(bg)
    val lighter = maxOf(l1, l2)
    val darker = minOf(l1, l2)
    return (lighter + 0.05) / (darker + 0.05)
  }

  fun simulateColorBlindness(c: Color, type: ColorVisionType): Color {
    if (type == ColorVisionType.NORMAL) return c
    val r = c.red
    val g = c.green
    val b = c.blue
    val (nr, ng, nb) = when (type) {
      ColorVisionType.NORMAL -> Triple(r, g, b)
      ColorVisionType.PROTANOPIA -> Triple(0.567f * r + 0.433f * g, 0.558f * r + 0.442f * g, 0.242f * g + 0.758f * b)
      ColorVisionType.DEUTERANOPIA -> Triple(0.625f * r + 0.375f * g, 0.700f * r + 0.300f * g, 0.300f * g + 0.700f * b)
      ColorVisionType.TRITANOPIA -> Triple(0.950f * r + 0.050f * g, 0.433f * g + 0.567f * b, 0.475f * g + 0.525f * b)
      ColorVisionType.ACHROMATOPSIA -> {
        val lum = 0.299f * r + 0.587f * g + 0.114f * b
        Triple(lum, lum, lum)
      }
    }
    return Color(nr.coerceIn(0f, 1f), ng.coerceIn(0f, 1f), nb.coerceIn(0f, 1f), c.alpha)
  }

  fun generateHarmony(
    harmony: PaletteHarmony,
    count: Int = 5,
    lockedColors: List<Color?> = emptyList(),
  ): List<Color> {
    val baseHue = Random.nextFloat() * 360f
    val raw = when (harmony) {
      PaletteHarmony.COMPLEMENTARY -> listOf(
        hslToColor(baseHue, 0.72f, 0.52f),
        hslToColor(baseHue, 0.55f, 0.72f),
        hslToColor(baseHue + 180f, 0.72f, 0.52f),
        hslToColor(baseHue + 180f, 0.55f, 0.34f),
        hslToColor(baseHue, 0.25f, 0.90f),
      )
      PaletteHarmony.ANALOGOUS -> (0 until count).map { i -> hslToColor(baseHue + i * 28f, 0.68f, 0.52f) }
      PaletteHarmony.TRIADIC -> listOf(
        hslToColor(baseHue, 0.72f, 0.52f),
        hslToColor(baseHue + 120f, 0.72f, 0.52f),
        hslToColor(baseHue + 240f, 0.72f, 0.52f),
        hslToColor(baseHue, 0.55f, 0.75f),
        hslToColor(baseHue + 120f, 0.55f, 0.32f),
      )
      PaletteHarmony.TETRADIC -> listOf(
        hslToColor(baseHue, 0.7f, 0.5f),
        hslToColor(baseHue + 90f, 0.7f, 0.5f),
        hslToColor(baseHue + 180f, 0.7f, 0.5f),
        hslToColor(baseHue + 270f, 0.7f, 0.5f),
        hslToColor(baseHue, 0.3f, 0.88f),
      )
      PaletteHarmony.SPLIT_COMPLEMENTARY -> listOf(
        hslToColor(baseHue, 0.72f, 0.52f),
        hslToColor(baseHue + 150f, 0.72f, 0.52f),
        hslToColor(baseHue + 210f, 0.72f, 0.52f),
        hslToColor(baseHue, 0.45f, 0.78f),
        hslToColor(baseHue + 150f, 0.45f, 0.30f),
      )
      PaletteHarmony.MONOCHROMATIC -> (0 until count).map { i ->
        val l = 0.20f + (i.toFloat() / max(1, count - 1)) * 0.65f
        hslToColor(baseHue, 0.65f, l)
      }
      PaletteHarmony.PASTEL -> (0 until count).map { i -> hslToColor(baseHue + i * 48f, 0.55f, 0.80f) }
      PaletteHarmony.DARK -> (0 until count).map { i -> hslToColor(baseHue + i * 42f, 0.50f, 0.16f + i * 0.05f) }
      PaletteHarmony.HIGH_CONTRAST -> listOf(
        Color(0xFF000000), Color(0xFFFFFFFF),
        hslToColor(baseHue, 0.95f, 0.48f),
        hslToColor(baseHue + 180f, 0.95f, 0.55f),
        hslToColor(baseHue + 60f, 0.95f, 0.50f),
      )
      PaletteHarmony.RANDOM -> (0 until count).map {
        hslToColor(Random.nextFloat() * 360f, 0.45f + Random.nextFloat() * 0.45f, 0.25f + Random.nextFloat() * 0.55f)
      }
    }
    return (0 until count).map { idx ->
      lockedColors.getOrNull(idx) ?: raw[idx % raw.size]
    }
  }

  fun extractPaletteFromBitmap(bitmap: Bitmap, count: Int = 6): List<Color> {
    val scaled = Bitmap.createScaledBitmap(bitmap, 48, 48, true)
    val buckets = HashMap<Int, MutableList<Int>>()
    for (y in 0 until scaled.height) {
      for (x in 0 until scaled.width) {
        val px = scaled.getPixel(x, y)
        if (AndroidColor.alpha(px) < 128) continue
        val r = (AndroidColor.red(px) shr 4) shl 4
        val g = (AndroidColor.green(px) shr 4) shl 4
        val b = (AndroidColor.blue(px) shr 4) shl 4
        val key = AndroidColor.rgb(r, g, b)
        buckets.getOrPut(key) { mutableListOf() }.add(px)
      }
    }
    if (scaled != bitmap) scaled.recycle()
    if (buckets.isEmpty()) return listOf(Color.Gray)
    val sorted = buckets.values.sortedByDescending { it.size }
    val selected = mutableListOf<Color>()
    for (group in sorted) {
      val avgR = group.map { AndroidColor.red(it) }.average().toInt()
      val avgG = group.map { AndroidColor.green(it) }.average().toInt()
      val avgB = group.map { AndroidColor.blue(it) }.average().toInt()
      val candidate = Color(AndroidColor.rgb(avgR, avgG, avgB))
      val tooClose = selected.any {
        abs(it.red - candidate.red) + abs(it.green - candidate.green) + abs(it.blue - candidate.blue) < 0.22f
      }
      if (!tooClose) selected += candidate
      if (selected.size >= count) break
    }
    if (selected.isEmpty()) {
      val top = sorted.first()
      selected += Color(top.first())
    }
    return selected
  }

  fun averageColor(bitmap: Bitmap): Color {
    val scaled = Bitmap.createScaledBitmap(bitmap, 24, 24, true)
    var r = 0L; var g = 0L; var b = 0L; var n = 0L
    for (y in 0 until scaled.height) {
      for (x in 0 until scaled.width) {
        val px = scaled.getPixel(x, y)
        r += AndroidColor.red(px)
        g += AndroidColor.green(px)
        b += AndroidColor.blue(px)
        n++
      }
    }
    if (scaled != bitmap) scaled.recycle()
    if (n == 0L) return Color.Black
    return Color((r / n).toInt(), (g / n).toInt(), (b / n).toInt())
  }
}
