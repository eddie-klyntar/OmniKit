package com.example.features

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.core.design.LocalSemanticColors
import com.example.core.design.OmniButton
import com.example.core.design.OmniCard
import com.example.core.design.OmniCopyRow
import com.example.core.design.OmniOutlinedButton
import com.example.core.design.OmniSectionHeader
import com.example.core.design.copyToClipboard
import com.example.domain.ImageOutputFormat
import com.example.domain.ImageProcessingEngine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.roundToInt

@Composable
private fun PickPhotoButton(label: String = "Choose Photo (Photo Picker)", onPicked: (Uri, Bitmap, Long) -> Unit) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val launcher = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
    if (uri != null) {
      scope.launch(Dispatchers.IO) {
        var size = 0L
        context.contentResolver.query(uri, arrayOf(OpenableColumns.SIZE), null, null, null)?.use { c ->
          if (c.moveToFirst()) size = c.getLong(0)
        }
        val bmp = ImageProcessingEngine.decodeSampledBitmap(context.contentResolver, uri)
        if (bmp != null) {
          withContext(Dispatchers.Main) { onPicked(uri, bmp, size) }
        }
      }
    }
  }
  OmniButton(
    onClick = { launcher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
    modifier = Modifier.fillMaxWidth(),
  ) { Text(label) }
}

@Composable
fun ImageCompressorScreen() {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  var sourceBmp by remember { mutableStateOf<Bitmap?>(null) }
  var origSize by remember { mutableStateOf(0L) }
  var quality by remember { mutableFloatStateOf(75f) }
  var format by remember { mutableStateOf(ImageOutputFormat.JPEG) }
  var useTargetKb by remember { mutableStateOf(false) }
  var targetKbStr by remember { mutableStateOf("150") }
  var compressedBytes by remember { mutableStateOf<ByteArray?>(null) }
  var previewAfter by remember { mutableStateOf<Bitmap?>(null) }
  var showBefore by remember { mutableStateOf(false) }
  var status by remember { mutableStateOf<String?>(null) }

  fun recompute(bmp: Bitmap) {
    scope.launch(Dispatchers.Default) {
      val (bytes, usedQ) = if (useTargetKb) {
        ImageProcessingEngine.compressToTargetBytes(bmp, format, targetKbStr.toIntOrNull() ?: 150)
      } else {
        ImageProcessingEngine.compressBitmap(bmp, format, quality.roundToInt()) to quality.roundToInt()
      }
      val after = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
      withContext(Dispatchers.Main) {
        compressedBytes = bytes
        previewAfter = after
        if (useTargetKb) quality = usedQ.toFloat()
      }
    }
  }

  Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
    OmniCard {
      PickPhotoButton { _, bmp, size ->
        sourceBmp = bmp
        origSize = size
        status = null
        recompute(bmp)
      }
      sourceBmp?.let { bmp ->
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          listOf(ImageOutputFormat.JPEG, ImageOutputFormat.PNG, ImageOutputFormat.WEBP).forEach { f ->
            FilterChip(selected = format == f, onClick = { format = f; recompute(bmp) }, label = { Text(f.label) })
          }
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
          Text("Target File Size (KB)")
          Switch(checked = useTargetKb, onCheckedChange = { useTargetKb = it; recompute(bmp) })
        }
        if (useTargetKb) {
          OutlinedTextField(value = targetKbStr, onValueChange = { targetKbStr = it }, label = { Text("Target KB") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth())
          Spacer(Modifier.height(6.dp))
          OmniOutlinedButton(onClick = { recompute(bmp) }) { Text("Apply Target Size") }
        } else {
          Text("Quality: ${quality.roundToInt()}%")
          Slider(value = quality, onValueChange = { quality = it }, onValueChangeFinished = { recompute(bmp) }, valueRange = 5f..100f)
        }
      }
    }

    val shownBmp = if (showBefore) sourceBmp else (previewAfter ?: sourceBmp)
    if (shownBmp != null && sourceBmp != null) {
      OmniCard {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
          Text("Original: ${origSize / 1024} KB")
          Text("Output: ${(compressedBytes?.size ?: 0) / 1024} KB", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          FilterChip(selected = !showBefore, onClick = { showBefore = false }, label = { Text("After") })
          FilterChip(selected = showBefore, onClick = { showBefore = true }, label = { Text("Before") })
        }
        Spacer(Modifier.height(8.dp))
        Image(bitmap = shownBmp.asImageBitmap(), contentDescription = "Preview", modifier = Modifier.fillMaxWidth().height(240.dp), contentScale = ContentScale.Fit)
        Spacer(Modifier.height(8.dp))
        OmniButton(onClick = {
          val bytes = compressedBytes ?: return@OmniButton
          scope.launch(Dispatchers.IO) {
            val res = ImageProcessingEngine.saveBytesToDownloadsOrPictures(context, bytes, "omnikit_comp_${System.currentTimeMillis()}.${format.ext}", format.mime, isImage = true)
            withContext(Dispatchers.Main) {
              status = if (res.isSuccess) "Saved as a new image in Pictures/OmniKit!" else "Save failed: ${res.exceptionOrNull()?.message}"
            }
          }
        }, modifier = Modifier.fillMaxWidth()) { Text("Save New Compressed Image") }
        status?.let { Text(it, color = MaterialTheme.colorScheme.primary) }
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ImageResizerScreen() {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  var sourceBmp by remember { mutableStateOf<Bitmap?>(null) }
  var widthStr by remember { mutableStateOf("") }
  var heightStr by remember { mutableStateOf("") }
  var lockAspect by remember { mutableStateOf(true) }
  var scalePct by remember { mutableFloatStateOf(100f) }
  var status by remember { mutableStateOf<String?>(null) }

  Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
    OmniCard {
      PickPhotoButton { _, bmp, _ ->
        sourceBmp = bmp
        widthStr = bmp.width.toString()
        heightStr = bmp.height.toString()
        scalePct = 100f
        status = null
      }
      sourceBmp?.let { bmp ->
        Spacer(Modifier.height(8.dp))
        Text("Original: ${bmp.width} × ${bmp.height} px")
        Text("Scale: ${scalePct.roundToInt()}%")
        Slider(value = scalePct, onValueChange = {
          scalePct = it
          widthStr = (bmp.width * it / 100f).roundToInt().coerceAtLeast(1).toString()
          heightStr = (bmp.height * it / 100f).roundToInt().coerceAtLeast(1).toString()
        }, valueRange = 10f..200f)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
          Text("Preserve Aspect Ratio")
          Switch(checked = lockAspect, onCheckedChange = { lockAspect = it })
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedTextField(value = widthStr, onValueChange = {
            widthStr = it
            val nw = it.toIntOrNull()
            if (lockAspect && nw != null) {
              heightStr = ImageProcessingEngine.resizeDimensions(bmp.width, bmp.height, nw, null, true).second.toString()
            }
          }, label = { Text("Width px") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
          OutlinedTextField(value = heightStr, onValueChange = {
            heightStr = it
            val nh = it.toIntOrNull()
            if (lockAspect && nh != null) {
              widthStr = ImageProcessingEngine.resizeDimensions(bmp.width, bmp.height, null, nh, true).first.toString()
            }
          }, label = { Text("Height px") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
        }
        Spacer(Modifier.height(8.dp))
        OmniSectionHeader("Presets")
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          listOf("1080×1080 (IG)" to (1080 to 1080), "1920×1080 (HD)" to (1920 to 1080), "1280×720 (YT)" to (1280 to 720), "800×600" to (800 to 600)).forEach { (lbl, dims) ->
            FilterChip(selected = false, onClick = { widthStr = dims.first.toString(); heightStr = dims.second.toString() }, label = { Text(lbl) })
          }
        }
        Spacer(Modifier.height(8.dp))
        val targetW = widthStr.toIntOrNull() ?: bmp.width
        val targetH = heightStr.toIntOrNull() ?: bmp.height
        OmniButton(onClick = {
          scope.launch(Dispatchers.Default) {
            val resized = Bitmap.createScaledBitmap(bmp, targetW.coerceIn(1, 6000), targetH.coerceIn(1, 6000), true)
            val bytes = ImageProcessingEngine.compressBitmap(resized, ImageOutputFormat.PNG, 100)
            val res = ImageProcessingEngine.saveBytesToDownloadsOrPictures(context, bytes, "omnikit_resized_${targetW}x${targetH}.png", "image/png", true)
            withContext(Dispatchers.Main) {
              status = if (res.isSuccess) "Saved ${targetW}×${targetH} PNG to Pictures/OmniKit." else "Failed: ${res.exceptionOrNull()?.message}"
            }
          }
        }, modifier = Modifier.fillMaxWidth()) { Text("Resize & Save New Image") }
        status?.let { Text(it, color = MaterialTheme.colorScheme.primary) }
      }
    }
  }
}

@Composable
fun ImageFormatConverterScreen() {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  var sourceBmp by remember { mutableStateOf<Bitmap?>(null) }
  var targetFormat by remember { mutableStateOf(ImageOutputFormat.WEBP) }
  var quality by remember { mutableFloatStateOf(90f) }
  var status by remember { mutableStateOf<String?>(null) }

  Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
    OmniCard {
      PickPhotoButton { _, bmp, _ -> sourceBmp = bmp; status = null }
      Spacer(Modifier.height(10.dp))
      Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        ImageOutputFormat.entries.forEach { f ->
          FilterChip(selected = targetFormat == f, onClick = { targetFormat = f }, label = { Text(f.label) })
        }
      }
      if (!targetFormat.supportsAlpha) {
        Text("Note: JPEG does not support transparency; transparent areas become opaque.", style = MaterialTheme.typography.bodySmall, color = LocalSemanticColors.current.warning)
      }
      if (targetFormat == ImageOutputFormat.AVIF) {
        Text("Android's built-in Bitmap compressor supports JPEG, PNG, and WebP encoding locally. AVIF encoding is not exposed natively on standard Android Bitmap APIs.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
      }
      sourceBmp?.let { bmp ->
        Spacer(Modifier.height(8.dp))
        Image(bitmap = bmp.asImageBitmap(), contentDescription = "Source image", modifier = Modifier.fillMaxWidth().height(200.dp), contentScale = ContentScale.Fit)
        if (targetFormat != ImageOutputFormat.PNG && targetFormat != ImageOutputFormat.AVIF) {
          Text("Quality: ${quality.roundToInt()}%")
          Slider(value = quality, onValueChange = { quality = it }, valueRange = 10f..100f)
        }
        OmniButton(enabled = targetFormat != ImageOutputFormat.AVIF, onClick = {
          scope.launch(Dispatchers.Default) {
            val bytes = ImageProcessingEngine.compressBitmap(bmp, targetFormat, quality.roundToInt())
            val res = ImageProcessingEngine.saveBytesToDownloadsOrPictures(context, bytes, "omnikit_conv_${System.currentTimeMillis()}.${targetFormat.ext}", targetFormat.mime, true)
            withContext(Dispatchers.Main) {
              status = if (res.isSuccess) "Converted & saved ${targetFormat.label} (${bytes.size / 1024} KB)" else "Failed: ${res.exceptionOrNull()?.message}"
            }
          }
        }, modifier = Modifier.fillMaxWidth()) { Text("Convert & Save") }
        status?.let { Text(it, color = MaterialTheme.colorScheme.primary) }
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ImageCropperScreen() {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  var sourceBmp by remember { mutableStateOf<Bitmap?>(null) }
  var aspectLabel by remember { mutableStateOf("Free") }
  var leftFrac by remember { mutableFloatStateOf(0.1f) }
  var topFrac by remember { mutableFloatStateOf(0.1f) }
  var widthFrac by remember { mutableFloatStateOf(0.8f) }
  var heightFrac by remember { mutableFloatStateOf(0.8f) }
  var rotation by remember { mutableFloatStateOf(0f) }
  var flipH by remember { mutableStateOf(false) }
  var flipV by remember { mutableStateOf(false) }
  var status by remember { mutableStateOf<String?>(null) }

  fun applyAspectPreset(label: String, ratio: Float?) {
    aspectLabel = label
    if (ratio != null && sourceBmp != null) {
      val bmp = sourceBmp!!
      val imgAspect = bmp.width.toFloat() / bmp.height.toFloat()
      val targetWFrac = 0.8f
      val targetHFrac = (targetWFrac * imgAspect / ratio).coerceIn(0.15f, 0.9f)
      leftFrac = (1f - targetWFrac) / 2f
      topFrac = (1f - targetHFrac) / 2f
      widthFrac = targetWFrac
      heightFrac = targetHFrac
    }
  }

  Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
    OmniCard {
      PickPhotoButton { _, bmp, _ -> sourceBmp = bmp; status = null }
      sourceBmp?.let { bmp ->
        Spacer(Modifier.height(10.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          listOf("Free" to null, "1:1" to 1f, "4:3" to 4f / 3f, "3:2" to 1.5f, "16:9" to 16f / 9f, "9:16" to 9f / 16f).forEach { (lbl, r) ->
            FilterChip(selected = aspectLabel == lbl, onClick = { applyAspectPreset(lbl, r) }, label = { Text(lbl) })
          }
        }
        Spacer(Modifier.height(8.dp))
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(bmp.width.toFloat() / bmp.height.toFloat())
            .pointerInput(Unit) {
              detectDragGestures { change, dragAmount ->
                change.consume()
                leftFrac = (leftFrac + dragAmount.x / size.width).coerceIn(0f, 1f - widthFrac)
                topFrac = (topFrac + dragAmount.y / size.height).coerceIn(0f, 1f - heightFrac)
              }
            },
        ) {
          Image(bitmap = bmp.asImageBitmap(), contentDescription = "Crop source", modifier = Modifier.fillMaxSize(), contentScale = ContentScale.FillBounds)
          Canvas(modifier = Modifier.fillMaxSize()) {
            val l = leftFrac * size.width
            val t = topFrac * size.height
            val w = widthFrac * size.width
            val h = heightFrac * size.height
            drawRect(Color.Black.copy(alpha = 0.45f), size = Size(size.width, t))
            drawRect(Color.Black.copy(alpha = 0.45f), topLeft = Offset(0f, t + h), size = Size(size.width, size.height - t - h))
            drawRect(Color.White, topLeft = Offset(l, t), size = Size(w, h), style = Stroke(3.dp.toPx()))
          }
        }
        Spacer(Modifier.height(8.dp))
        Text("Crop Width: ${(widthFrac * 100).roundToInt()}% • Height: ${(heightFrac * 100).roundToInt()}%")
        Slider(value = widthFrac, onValueChange = { widthFrac = it.coerceAtMost(1f - leftFrac) }, valueRange = 0.1f..1f)
        Slider(value = heightFrac, onValueChange = { heightFrac = it.coerceAtMost(1f - topFrac) }, valueRange = 0.1f..1f)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          OmniOutlinedButton(onClick = { rotation = (rotation + 90f) % 360f }) { Text("Rotate 90°") }
          OmniOutlinedButton(onClick = { flipH = !flipH }) { Text("Flip H") }
          OmniOutlinedButton(onClick = { flipV = !flipV }) { Text("Flip V") }
          TextButton(onClick = {
            leftFrac = 0.1f; topFrac = 0.1f; widthFrac = 0.8f; heightFrac = 0.8f; rotation = 0f; flipH = false; flipV = false
          }) { Text("Reset") }
        }
        Spacer(Modifier.height(8.dp))
        OmniButton(onClick = {
          scope.launch(Dispatchers.Default) {
            val cropped = ImageProcessingEngine.cropAndTransform(bmp, leftFrac, topFrac, widthFrac, heightFrac, rotation, flipH, flipV)
            val bytes = ImageProcessingEngine.compressBitmap(cropped, ImageOutputFormat.PNG, 100)
            val res = ImageProcessingEngine.saveBytesToDownloadsOrPictures(context, bytes, "omnikit_crop_${System.currentTimeMillis()}.png", "image/png", true)
            withContext(Dispatchers.Main) {
              status = if (res.isSuccess) "Saved cropped image (${cropped.width}×${cropped.height})!" else "Failed"
            }
          }
        }, modifier = Modifier.fillMaxWidth()) { Text("Save Cropped Image") }
        status?.let { Text(it, color = MaterialTheme.colorScheme.primary) }
      }
    }
  }
}

@Composable
fun ImageBase64Screen() {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  var isEncode by remember { mutableStateOf(true) }
  var base64Text by remember { mutableStateOf("") }
  var decodedBmp by remember { mutableStateOf<Bitmap?>(null) }
  var error by remember { mutableStateOf<String?>(null) }

  Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      FilterChip(selected = isEncode, onClick = { isEncode = true }, label = { Text("Image → Base64") })
      FilterChip(selected = !isEncode, onClick = { isEncode = false }, label = { Text("Base64 → Image") })
    }
    if (isEncode) {
      OmniCard {
        PickPhotoButton { _, bmp, _ ->
          scope.launch(Dispatchers.Default) {
            val bytes = ImageProcessingEngine.compressBitmap(bmp, ImageOutputFormat.PNG, 100)
            val b64 = ImageProcessingEngine.bitmapToBase64(bytes)
            withContext(Dispatchers.Main) { base64Text = b64 }
          }
        }
        if (base64Text.isNotEmpty()) {
          Spacer(Modifier.height(8.dp))
          if (base64Text.length > 100_000) {
            Text("Large output (${base64Text.length / 1024} KB). Clipboard size limits may apply on some devices.", color = LocalSemanticColors.current.warning, style = MaterialTheme.typography.bodySmall)
          }
          Text(base64Text.take(400) + if (base64Text.length > 400) "…" else "", style = MaterialTheme.typography.bodySmall)
          Spacer(Modifier.height(8.dp))
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OmniButton(onClick = { copyToClipboard(context, "Image Base64", base64Text) }) { Text("Copy Base64") }
            OmniOutlinedButton(onClick = { copyToClipboard(context, "Data URI", "data:image/png;base64,$base64Text") }) { Text("Copy Data URI") }
          }
        }
      }
    } else {
      OmniCard {
        OutlinedTextField(value = base64Text, onValueChange = { base64Text = it }, label = { Text("Paste Base64 or Data URI") }, minLines = 4, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(8.dp))
        OmniButton(onClick = {
          ImageProcessingEngine.base64ToBitmap(base64Text)
            .onSuccess { decodedBmp = it; error = null }
            .onFailure { error = it.message }
        }) { Text("Decode Image") }
        error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        decodedBmp?.let { bmp ->
          Spacer(Modifier.height(8.dp))
          Image(bitmap = bmp.asImageBitmap(), contentDescription = "Decoded", modifier = Modifier.fillMaxWidth().height(220.dp), contentScale = ContentScale.Fit)
          OmniOutlinedButton(onClick = {
            scope.launch(Dispatchers.IO) {
              val bytes = ImageProcessingEngine.compressBitmap(bmp, ImageOutputFormat.PNG, 100)
              ImageProcessingEngine.saveBytesToDownloadsOrPictures(context, bytes, "omnikit_b64_${System.currentTimeMillis()}.png", "image/png", true)
            }
          }) { Text("Save Decoded PNG") }
        }
      }
    }
  }
}

@Composable
fun ExifViewerScreen() {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  var tags by remember { mutableStateOf<List<Pair<String, String>>>(emptyList()) }
  var loaded by remember { mutableStateOf(false) }

  Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
    OmniCard {
      PickPhotoButton("Select Photo to Inspect EXIF") { uri, _, _ ->
        scope.launch(Dispatchers.IO) {
          val found = ImageProcessingEngine.readExifTags(context.contentResolver, uri)
          withContext(Dispatchers.Main) { tags = found; loaded = true }
        }
      }
    }
    if (loaded) {
      OmniCard {
        if (tags.isEmpty()) Text("No readable EXIF metadata tags found in this image.")
        else tags.forEach { (k, v) ->
          OmniCopyRow(k, v)
          Spacer(Modifier.height(6.dp))
        }
      }
    }
  }
}

@Composable
fun ExifRemoverScreen() {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  var sourceBmp by remember { mutableStateOf<Bitmap?>(null) }
  var tagsCount by remember { mutableStateOf(0) }
  var status by remember { mutableStateOf<String?>(null) }

  Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
    OmniCard {
      PickPhotoButton("Select Photo to Strip EXIF/GPS") { uri, bmp, _ ->
        sourceBmp = bmp
        status = null
        scope.launch(Dispatchers.IO) {
          val count = ImageProcessingEngine.readExifTags(context.contentResolver, uri).size
          withContext(Dispatchers.Main) { tagsCount = count }
        }
      }
      sourceBmp?.let { bmp ->
        Spacer(Modifier.height(8.dp))
        Text("Detected $tagsCount EXIF metadata tags (including camera & GPS if present).")
        Spacer(Modifier.height(8.dp))
        OmniButton(onClick = {
          scope.launch(Dispatchers.Default) {
            val cleanBytes = ImageProcessingEngine.compressBitmap(bmp, ImageOutputFormat.JPEG, 95)
            val res = ImageProcessingEngine.saveBytesToDownloadsOrPictures(context, cleanBytes, "omnikit_clean_${System.currentTimeMillis()}.jpg", "image/jpeg", true)
            withContext(Dispatchers.Main) {
              status = if (res.isSuccess) "Exported clean metadata-free copy to Pictures/OmniKit!" else "Failed"
            }
          }
        }, modifier = Modifier.fillMaxWidth()) { Text("Export Clean Copy Without Metadata") }
        status?.let { Text(it, color = MaterialTheme.colorScheme.primary) }
      }
    }
  }
}
