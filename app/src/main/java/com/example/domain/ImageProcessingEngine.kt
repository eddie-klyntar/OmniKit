package com.example.domain

import android.content.ContentResolver
import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.util.Base64
import androidx.exifinterface.media.ExifInterface
import java.io.ByteArrayOutputStream
import kotlin.math.roundToInt

enum class ImageOutputFormat(val label: String, val ext: String, val mime: String, val supportsAlpha: Boolean) {
  JPEG("JPEG", "jpg", "image/jpeg", false),
  PNG("PNG", "png", "image/png", true),
  WEBP("WebP", "webp", "image/webp", true),
  AVIF("AVIF (Android 14+)", "avif", "image/avif", true),
}

object ImageProcessingEngine {
  fun decodeSampledBitmap(resolver: ContentResolver, uri: Uri, maxDim: Int = 2048): Bitmap? {
    val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, opts) }
    var sample = 1
    while (opts.outWidth / sample > maxDim || opts.outHeight / sample > maxDim) {
      sample *= 2
    }
    val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sample }
    return resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, decodeOpts) }
  }

  fun compressBitmap(
    bitmap: Bitmap,
    format: ImageOutputFormat,
    quality: Int,
  ): ByteArray {
    val out = ByteArrayOutputStream()
    val cf = when (format) {
      ImageOutputFormat.JPEG -> Bitmap.CompressFormat.JPEG
      ImageOutputFormat.PNG -> Bitmap.CompressFormat.PNG
      ImageOutputFormat.WEBP -> if (Build.VERSION.SDK_INT >= 30) {
        if (quality >= 100) Bitmap.CompressFormat.WEBP_LOSSLESS else Bitmap.CompressFormat.WEBP_LOSSY
      } else {
        @Suppress("DEPRECATION") Bitmap.CompressFormat.WEBP
      }
      ImageOutputFormat.AVIF -> error("Android BitmapFactory/CompressFormat does not natively encode AVIF on this API; use WebP or PNG/JPEG.")
    }
    bitmap.compress(cf, quality.coerceIn(1, 100), out)
    return out.toByteArray()
  }

  fun compressToTargetBytes(
    bitmap: Bitmap,
    format: ImageOutputFormat,
    targetKb: Int,
  ): Pair<ByteArray, Int> {
    if (format == ImageOutputFormat.PNG) {
      val bytes = compressBitmap(bitmap, format, 100)
      return bytes to 100
    }
    val targetBytes = targetKb * 1024
    var lo = 5
    var hi = 100
    var bestBytes = compressBitmap(bitmap, format, 70)
    var bestQ = 70
    while (lo <= hi) {
      val mid = (lo + hi) / 2
      val candidate = compressBitmap(bitmap, format, mid)
      if (candidate.size <= targetBytes) {
        bestBytes = candidate
        bestQ = mid
        lo = mid + 1
      } else {
        hi = mid - 1
      }
    }
    return bestBytes to bestQ
  }

  fun resizeDimensions(origW: Int, origH: Int, newW: Int?, newH: Int?, lockAspect: Boolean): Pair<Int, Int> {
    if (origW <= 0 || origH <= 0) return 1 to 1
    return when {
      newW != null && lockAspect -> newW.coerceAtLeast(1) to ((newW.toDouble() / origW) * origH).roundToInt().coerceAtLeast(1)
      newH != null && lockAspect -> ((newH.toDouble() / origH) * origW).roundToInt().coerceAtLeast(1) to newH.coerceAtLeast(1)
      else -> (newW ?: origW).coerceAtLeast(1) to (newH ?: origH).coerceAtLeast(1)
    }
  }

  fun cropAndTransform(
    src: Bitmap,
    leftFrac: Float,
    topFrac: Float,
    widthFrac: Float,
    heightFrac: Float,
    rotationDeg: Float,
    flipH: Boolean,
    flipV: Boolean,
  ): Bitmap {
    val l = (leftFrac.coerceIn(0f, 0.95f) * src.width).roundToInt()
    val t = (topFrac.coerceIn(0f, 0.95f) * src.height).roundToInt()
    val w = (widthFrac.coerceIn(0.05f, 1f - leftFrac) * src.width).roundToInt().coerceIn(1, src.width - l)
    val h = (heightFrac.coerceIn(0.05f, 1f - topFrac) * src.height).roundToInt().coerceIn(1, src.height - t)
    val matrix = Matrix().apply {
      postScale(if (flipH) -1f else 1f, if (flipV) -1f else 1f)
      if (rotationDeg != 0f) postRotate(rotationDeg)
    }
    return Bitmap.createBitmap(src, l, t, w, h, matrix, true)
  }

  fun bitmapToBase64(bytes: ByteArray): String = Base64.encodeToString(bytes, Base64.NO_WRAP)

  fun base64ToBitmap(raw: String): Result<Bitmap> = runCatching {
    val clean = raw.trim().substringAfter("base64,", raw.trim())
    val decoded = Base64.decode(clean, Base64.DEFAULT)
    BitmapFactory.decodeByteArray(decoded, 0, decoded.size) ?: error("Decoded bytes are not a valid image")
  }

  fun readExifTags(resolver: ContentResolver, uri: Uri): List<Pair<String, String>> {
    val tags = listOf(
      ExifInterface.TAG_MAKE to "Camera Make",
      ExifInterface.TAG_MODEL to "Camera Model",
      ExifInterface.TAG_DATETIME_ORIGINAL to "Date Taken",
      ExifInterface.TAG_IMAGE_WIDTH to "Width",
      ExifInterface.TAG_IMAGE_LENGTH to "Height",
      ExifInterface.TAG_ORIENTATION to "Orientation",
      ExifInterface.TAG_F_NUMBER to "Aperture (f/)",
      ExifInterface.TAG_EXPOSURE_TIME to "Exposure Time",
      ExifInterface.TAG_ISO_SPEED_RATINGS to "ISO",
      ExifInterface.TAG_FOCAL_LENGTH to "Focal Length",
      ExifInterface.TAG_FLASH to "Flash",
      ExifInterface.TAG_WHITE_BALANCE to "White Balance",
      ExifInterface.TAG_SOFTWARE to "Software",
      ExifInterface.TAG_GPS_LATITUDE to "GPS Latitude",
      ExifInterface.TAG_GPS_LONGITUDE to "GPS Longitude",
      ExifInterface.TAG_COPYRIGHT to "Copyright",
    )
    return resolver.openInputStream(uri)?.use { stream ->
      val exif = ExifInterface(stream)
      tags.mapNotNull { (tag, label) ->
        exif.getAttribute(tag)?.takeIf { it.isNotBlank() }?.let { label to it }
      }
    } ?: emptyList()
  }

  fun saveBytesToDownloadsOrPictures(
    context: Context,
    bytes: ByteArray,
    fileName: String,
    mimeType: String,
    isImage: Boolean,
  ): Result<Uri> = runCatching {
    val collection = if (isImage) {
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) MediaStore.Images.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
      else MediaStore.Images.Media.EXTERNAL_CONTENT_URI
    } else {
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) MediaStore.Downloads.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
      else MediaStore.Files.getContentUri("external")
    }
    val values = ContentValues().apply {
      put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
      put(MediaStore.MediaColumns.MIME_TYPE, mimeType)
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        put(
          MediaStore.MediaColumns.RELATIVE_PATH,
          if (isImage) Environment.DIRECTORY_PICTURES + "/OmniKit" else Environment.DIRECTORY_DOWNLOADS + "/OmniKit",
        )
      }
    }
    val resolver = context.contentResolver
    val uri = resolver.insert(collection, values) ?: error("Unable to create MediaStore entry")
    resolver.openOutputStream(uri)?.use { it.write(bytes) } ?: error("Failed to write output")
    uri
  }
}
