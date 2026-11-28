package com.example.core.personalization

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Sensors
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Workspaces
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.QrCode2
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Sensors
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material.icons.outlined.Shuffle
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material.icons.outlined.TextFields
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.Workspaces
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Sensors
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Workspaces
import androidx.compose.material.icons.sharp.AccountBalance
import androidx.compose.material.icons.sharp.AutoAwesome
import androidx.compose.material.icons.sharp.Bolt
import androidx.compose.material.icons.sharp.Build
import androidx.compose.material.icons.sharp.Calculate
import androidx.compose.material.icons.sharp.Dashboard
import androidx.compose.material.icons.sharp.Folder
import androidx.compose.material.icons.sharp.Home
import androidx.compose.material.icons.sharp.Image
import androidx.compose.material.icons.sharp.Info
import androidx.compose.material.icons.sharp.Lock
import androidx.compose.material.icons.sharp.Palette
import androidx.compose.material.icons.sharp.QrCode2
import androidx.compose.material.icons.sharp.School
import androidx.compose.material.icons.sharp.Search
import androidx.compose.material.icons.sharp.Sensors
import androidx.compose.material.icons.sharp.Settings
import androidx.compose.material.icons.sharp.ShoppingCart
import androidx.compose.material.icons.sharp.Shuffle
import androidx.compose.material.icons.sharp.Star
import androidx.compose.material.icons.sharp.TextFields
import androidx.compose.material.icons.sharp.Timer
import androidx.compose.material.icons.sharp.Tune
import androidx.compose.material.icons.sharp.Workspaces
import androidx.compose.material.icons.twotone.AccountBalance
import androidx.compose.material.icons.twotone.AutoAwesome
import androidx.compose.material.icons.twotone.Bolt
import androidx.compose.material.icons.twotone.Build
import androidx.compose.material.icons.twotone.Calculate
import androidx.compose.material.icons.twotone.Dashboard
import androidx.compose.material.icons.twotone.Folder
import androidx.compose.material.icons.twotone.Home
import androidx.compose.material.icons.twotone.Image
import androidx.compose.material.icons.twotone.Info
import androidx.compose.material.icons.twotone.Lock
import androidx.compose.material.icons.twotone.Palette
import androidx.compose.material.icons.twotone.QrCode2
import androidx.compose.material.icons.twotone.School
import androidx.compose.material.icons.twotone.Search
import androidx.compose.material.icons.twotone.Sensors
import androidx.compose.material.icons.twotone.Settings
import androidx.compose.material.icons.twotone.ShoppingCart
import androidx.compose.material.icons.twotone.Shuffle
import androidx.compose.material.icons.twotone.Star
import androidx.compose.material.icons.twotone.TextFields
import androidx.compose.material.icons.twotone.Timer
import androidx.compose.material.icons.twotone.Tune
import androidx.compose.material.icons.twotone.Workspaces
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.vector.ImageVector
import java.io.File
import java.io.FileOutputStream

@Immutable
data class CuratedIconEntry(
  val key: String,
  val label: String,
)

object IconResolver {
  val curatedKeys: List<CuratedIconEntry> = listOf(
    CuratedIconEntry("home", "Home"),
    CuratedIconEntry("search", "Search"),
    CuratedIconEntry("workspaces", "Workspaces"),
    CuratedIconEntry("palette", "Studio Palette"),
    CuratedIconEntry("settings", "Settings"),
    CuratedIconEntry("info", "Info"),
    CuratedIconEntry("star", "Star"),
    CuratedIconEntry("calc", "Calculator"),
    CuratedIconEntry("build", "Toolkit"),
    CuratedIconEntry("folder", "Collection"),
    CuratedIconEntry("timer", "Timer"),
    CuratedIconEntry("shopping", "Shopping"),
    CuratedIconEntry("school", "Study"),
    CuratedIconEntry("finance", "Finance"),
    CuratedIconEntry("sparkles", "Sparkles"),
    CuratedIconEntry("text", "Text"),
    CuratedIconEntry("image", "Image"),
    CuratedIconEntry("qr", "QR Code"),
    CuratedIconEntry("sensors", "Sensors"),
    CuratedIconEntry("tune", "Tune"),
    CuratedIconEntry("dashboard", "Dashboard"),
    CuratedIconEntry("lock", "Security"),
    CuratedIconEntry("shuffle", "Random"),
    CuratedIconEntry("bolt", "Quick"),
  )

  fun keyForVector(icon: ImageVector): String? {
    val n = icon.name.lowercase()
    return when {
      n.contains("home") -> "home"
      n.contains("search") -> "search"
      n.contains("workspace") -> "workspaces"
      n.contains("palette") || n.contains("brush") || n.contains("color") -> "palette"
      n.contains("settings") -> "settings"
      n.contains("info") -> "info"
      n.contains("star") -> "star"
      n.contains("calculate") -> "calc"
      n.contains("build") -> "build"
      n.contains("folder") -> "folder"
      n.contains("timer") || n.contains("hourglass") || n.contains("schedule") -> "timer"
      n.contains("shopping") -> "shopping"
      n.contains("school") -> "school"
      n.contains("accountbalance") || n.contains("attachmoney") -> "finance"
      n.contains("autoawesome") -> "sparkles"
      n.contains("text") -> "text"
      n.contains("image") || n.contains("photo") -> "image"
      n.contains("qrcode") -> "qr"
      n.contains("sensor") || n.contains("explore") -> "sensors"
      n.contains("tune") -> "tune"
      n.contains("dashboard") -> "dashboard"
      n.contains("lock") -> "lock"
      n.contains("shuffle") || n.contains("casino") -> "shuffle"
      n.contains("bolt") || n.contains("flash") -> "bolt"
      else -> null
    }
  }

  fun resolveByKey(key: String, family: IconFamily): ImageVector {
    val useFamily = when (family) {
      IconFamily.FILLED, IconFamily.BOLD -> IconFamily.FILLED
      IconFamily.OUTLINED, IconFamily.MINIMAL -> IconFamily.OUTLINED
      IconFamily.ROUNDED -> IconFamily.ROUNDED
      IconFamily.SHARP, IconFamily.GEOMETRIC -> IconFamily.SHARP
      IconFamily.TWO_TONE, IconFamily.DUOTONE -> IconFamily.TWO_TONE
    }
    return when (useFamily) {
      IconFamily.FILLED -> when (key) {
        "home" -> Icons.Filled.Home
        "search" -> Icons.Filled.Search
        "workspaces", "work" -> Icons.Filled.Workspaces
        "palette" -> Icons.Filled.Palette
        "settings" -> Icons.Filled.Settings
        "info" -> Icons.Filled.Info
        "star" -> Icons.Filled.Star
        "calc" -> Icons.Filled.Calculate
        "build" -> Icons.Filled.Build
        "folder" -> Icons.Filled.Folder
        "timer" -> Icons.Filled.Timer
        "shopping" -> Icons.Filled.ShoppingCart
        "school" -> Icons.Filled.School
        "finance" -> Icons.Filled.AccountBalance
        "sparkles" -> Icons.Filled.AutoAwesome
        "text" -> Icons.Filled.TextFields
        "image" -> Icons.Filled.Image
        "qr" -> Icons.Filled.QrCode2
        "sensors" -> Icons.Filled.Sensors
        "tune" -> Icons.Filled.Tune
        "dashboard" -> Icons.Filled.Dashboard
        "lock" -> Icons.Filled.Lock
        "shuffle" -> Icons.Filled.Shuffle
        "bolt" -> Icons.Filled.Bolt
        else -> Icons.Filled.Build
      }
      IconFamily.OUTLINED -> when (key) {
        "home" -> Icons.Outlined.Home
        "search" -> Icons.Outlined.Search
        "workspaces", "work" -> Icons.Outlined.Workspaces
        "palette" -> Icons.Outlined.Palette
        "settings" -> Icons.Outlined.Settings
        "info" -> Icons.Outlined.Info
        "star" -> Icons.Outlined.Star
        "calc" -> Icons.Outlined.Calculate
        "build" -> Icons.Outlined.Build
        "folder" -> Icons.Outlined.Folder
        "timer" -> Icons.Outlined.Timer
        "shopping" -> Icons.Outlined.ShoppingCart
        "school" -> Icons.Outlined.School
        "finance" -> Icons.Outlined.AccountBalance
        "sparkles" -> Icons.Outlined.AutoAwesome
        "text" -> Icons.Outlined.TextFields
        "image" -> Icons.Outlined.Image
        "qr" -> Icons.Outlined.QrCode2
        "sensors" -> Icons.Outlined.Sensors
        "tune" -> Icons.Outlined.Tune
        "dashboard" -> Icons.Outlined.Dashboard
        "lock" -> Icons.Outlined.Lock
        "shuffle" -> Icons.Outlined.Shuffle
        "bolt" -> Icons.Outlined.Bolt
        else -> Icons.Outlined.Build
      }
      IconFamily.ROUNDED -> when (key) {
        "home" -> Icons.Rounded.Home
        "search" -> Icons.Rounded.Search
        "workspaces", "work" -> Icons.Rounded.Workspaces
        "palette" -> Icons.Rounded.Palette
        "settings" -> Icons.Rounded.Settings
        "info" -> Icons.Rounded.Info
        "star" -> Icons.Rounded.Star
        "calc" -> Icons.Rounded.Calculate
        "build" -> Icons.Rounded.Build
        "folder" -> Icons.Rounded.Folder
        "timer" -> Icons.Rounded.Timer
        "shopping" -> Icons.Rounded.ShoppingCart
        "school" -> Icons.Rounded.School
        "finance" -> Icons.Rounded.AccountBalance
        "sparkles" -> Icons.Rounded.AutoAwesome
        "text" -> Icons.Rounded.TextFields
        "image" -> Icons.Rounded.Image
        "qr" -> Icons.Rounded.QrCode2
        "sensors" -> Icons.Rounded.Sensors
        "tune" -> Icons.Rounded.Tune
        "dashboard" -> Icons.Rounded.Dashboard
        "lock" -> Icons.Rounded.Lock
        "shuffle" -> Icons.Rounded.Shuffle
        "bolt" -> Icons.Rounded.Bolt
        else -> Icons.Rounded.Build
      }
      IconFamily.SHARP -> when (key) {
        "home" -> Icons.Sharp.Home
        "search" -> Icons.Sharp.Search
        "workspaces", "work" -> Icons.Sharp.Workspaces
        "palette" -> Icons.Sharp.Palette
        "settings" -> Icons.Sharp.Settings
        "info" -> Icons.Sharp.Info
        "star" -> Icons.Sharp.Star
        "calc" -> Icons.Sharp.Calculate
        "build" -> Icons.Sharp.Build
        "folder" -> Icons.Sharp.Folder
        "timer" -> Icons.Sharp.Timer
        "shopping" -> Icons.Sharp.ShoppingCart
        "school" -> Icons.Sharp.School
        "finance" -> Icons.Sharp.AccountBalance
        "sparkles" -> Icons.Sharp.AutoAwesome
        "text" -> Icons.Sharp.TextFields
        "image" -> Icons.Sharp.Image
        "qr" -> Icons.Sharp.QrCode2
        "sensors" -> Icons.Sharp.Sensors
        "tune" -> Icons.Sharp.Tune
        "dashboard" -> Icons.Sharp.Dashboard
        "lock" -> Icons.Sharp.Lock
        "shuffle" -> Icons.Sharp.Shuffle
        "bolt" -> Icons.Sharp.Bolt
        else -> Icons.Sharp.Build
      }
      IconFamily.TWO_TONE -> when (key) {
        "home" -> Icons.TwoTone.Home
        "search" -> Icons.TwoTone.Search
        "workspaces", "work" -> Icons.TwoTone.Workspaces
        "palette" -> Icons.TwoTone.Palette
        "settings" -> Icons.TwoTone.Settings
        "info" -> Icons.TwoTone.Info
        "star" -> Icons.TwoTone.Star
        "calc" -> Icons.TwoTone.Calculate
        "build" -> Icons.TwoTone.Build
        "folder" -> Icons.TwoTone.Folder
        "timer" -> Icons.TwoTone.Timer
        "shopping" -> Icons.TwoTone.ShoppingCart
        "school" -> Icons.TwoTone.School
        "finance" -> Icons.TwoTone.AccountBalance
        "sparkles" -> Icons.TwoTone.AutoAwesome
        "text" -> Icons.TwoTone.TextFields
        "image" -> Icons.TwoTone.Image
        "qr" -> Icons.TwoTone.QrCode2
        "sensors" -> Icons.TwoTone.Sensors
        "tune" -> Icons.TwoTone.Tune
        "dashboard" -> Icons.TwoTone.Dashboard
        "lock" -> Icons.TwoTone.Lock
        "shuffle" -> Icons.TwoTone.Shuffle
        "bolt" -> Icons.TwoTone.Bolt
        else -> Icons.TwoTone.Build
      }
      else -> Icons.Rounded.Build
    }
  }

  fun resolveForToolOrFallback(
    baseIcon: ImageVector,
    family: IconFamily,
    overrideKey: String?,
  ): ImageVector {
    if (!overrideKey.isNullOrBlank() && overrideKey.startsWith("icon:")) {
      return resolveByKey(overrideKey.removePrefix("icon:"), family)
    }
    val mapped = keyForVector(baseIcon)
    return if (mapped != null) resolveByKey(mapped, family) else baseIcon
  }

  /**
   * Safely validates and imports a local image asset as a downsampled 128x128 PNG preserving alpha.
   * Never executes or interprets non-image files.
   */
  fun importCustomIconFromUri(context: Context, uri: Uri, targetId: String): Result<String> = runCatching {
    val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
      ?: error("Unable to read selected image")
    require(bytes.size <= 4 * 1024 * 1024) { "Icon file exceeds 4 MB limit" }
    val decoded = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
      ?: error("Invalid or unsupported image asset")
    val scaled = if (decoded.width > 128 || decoded.height > 128) {
      Bitmap.createScaledBitmap(decoded, 128, 128, true).also { if (it != decoded) decoded.recycle() }
    } else {
      decoded
    }
    val dir = File(context.filesDir, "custom_icons").apply { mkdirs() }
    val safeName = targetId.replace(Regex("[^a-zA-Z0-9_-]"), "_") + ".png"
    val outFile = File(dir, safeName)
    FileOutputStream(outFile).use { fos ->
      scaled.compress(Bitmap.CompressFormat.PNG, 100, fos)
    }
    scaled.recycle()
    "file:${outFile.absolutePath}"
  }
}
