package com.example.features

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.provider.OpenableColumns
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTransformGestures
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AspectRatio
import androidx.compose.material.icons.filled.Compress
import androidx.compose.material.icons.filled.Crop
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.filled.Transform
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.core.design.LocalResolvedPersonalization
import com.example.core.design.LocalSemanticColors
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.core.design.LocalSemanticColors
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
import com.example.core.design.shareTextContent
import com.example.domain.ImageOutputFormat
import com.example.domain.ImageProcessingEngine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.roundToInt

private data class BatchImageItemResult(
  val sourceName: String,
  val outputKb: Int,
  val ok: Boolean,
  val message: String,
)

private fun queryDisplayNameAndSize(context: android.content.Context, uri: Uri, fallback: String): Pair<String, Long> {
  var name = fallback
  var size = 0L
  context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE), null, null, null)?.use { c ->
    if (c.moveToFirst()) {
      name = c.getString(0) ?: name
      size = c.getLong(1)
    }
  }
  return name to size
}

@Composable
private fun rememberPhotoPicker(
  onStartLoading: () -> Unit = {},
  onPicked: (Uri, Bitmap, Long) -> Unit,
): () -> Unit {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val launcher = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
    if (uri != null) {
      onStartLoading()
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
  return { launcher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }
}

@Composable
private fun PickPhotoButton(
  label: String = "Choose Photo (Photo Picker)",
  onStartLoading: () -> Unit = {},
  onPicked: (Uri, Bitmap, Long) -> Unit,
) {
  val launch = rememberPhotoPicker(onStartLoading, onPicked)
  OmniButton(
    onClick = launch,
    modifier = Modifier.fillMaxWidth(),
  ) { Text(label) }
}

@Composable
fun ImageCompressorScreen() {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val sem = LocalSemanticColors.current
  val resolved = LocalResolvedPersonalization.current
  val imgPreset = resolved.toolPresets.image
  val inputOverride = resolved.componentOverride("image_compressor", "tool_input_section")
  val resultOverride = resolved.componentOverride("image_compressor", "tool_result_card")
  var batchMode by remember { mutableStateOf(false) }
  var sourceBmp by remember { mutableStateOf<Bitmap?>(null) }
  var origSize by remember { mutableStateOf(0L) }
  var quality by remember { mutableFloatStateOf(75f) }
  var format by remember { mutableStateOf(ImageOutputFormat.JPEG) }
  var useTargetKb by remember { mutableStateOf(false) }
  var targetKbStr by remember { mutableStateOf("150") }
  var compressedBytes by remember { mutableStateOf<ByteArray?>(null) }
  var previewAfter by remember { mutableStateOf<Bitmap?>(null) }
  var showBefore by remember { mutableStateOf(false) }
  var isProcessing by remember { mutableStateOf(false) }
  var status by remember { mutableStateOf<Pair<String, Boolean>?>(null) }
  var zoom by remember { mutableFloatStateOf(1f) }
  var pan by remember { mutableStateOf(Offset.Zero) }

  var batchRunning by remember { mutableStateOf(false) }
  var batchCancelRequested by remember { mutableStateOf(false) }
  var batchDone by remember { mutableIntStateOf(0) }
  var batchTotal by remember { mutableIntStateOf(0) }
  var batchResults by remember { mutableStateOf<List<BatchImageItemResult>>(emptyList()) }

  fun recompute(bmp: Bitmap) {
    isProcessing = true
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
        isProcessing = false
      }
    }
  }

  val pickPhoto = rememberPhotoPicker(
    onStartLoading = { isProcessing = true },
    onPicked = { _, bmp, size ->
      sourceBmp = bmp
      origSize = size
      status = null
      zoom = 1f
      pan = Offset.Zero
      recompute(bmp)
    },
  )

  val batchPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickMultipleVisualMedia(20)) { uris ->
    if (uris.isNotEmpty()) {
      batchRunning = true
      batchCancelRequested = false
      batchDone = 0
      batchTotal = uris.size
      batchResults = emptyList()
      val selFormat = format
      val selQuality = quality.roundToInt()
      val selTargetKb = targetKbStr.toIntOrNull() ?: 150
      val targetEnabled = useTargetKb
      scope.launch(Dispatchers.IO) {
        val acc = mutableListOf<BatchImageItemResult>()
        val stamp = System.currentTimeMillis()
        for ((idx, uri) in uris.withIndex()) {
          if (batchCancelRequested) break
          val (name, _) = queryDisplayNameAndSize(context, uri, "Image ${idx + 1}")
          val res = runCatching {
            val bmp = ImageProcessingEngine.decodeSampledBitmap(context.contentResolver, uri)
              ?: error("Could not decode image")
            val bytes = try {
              if (targetEnabled) {
                ImageProcessingEngine.compressToTargetBytes(bmp, selFormat, selTargetKb).first
              } else {
                ImageProcessingEngine.compressBitmap(bmp, selFormat, selQuality)
              }
            } finally {
              bmp.recycle()
            }
            val saveRes = ImageProcessingEngine.saveBytesToDownloadsOrPictures(
              context,
              bytes,
              "omnikit_batch_comp_${stamp}_${idx + 1}.${selFormat.ext}",
              selFormat.mime,
              isImage = true,
            )
            saveRes.getOrThrow()
            BatchImageItemResult(name, bytes.size / 1024, true, "Saved (${bytes.size / 1024} KB)")
          }.getOrElse { err ->
            BatchImageItemResult(name, 0, false, err.message ?: "Failed")
          }
          acc += res
          withContext(Dispatchers.Main) {
            batchDone = idx + 1
            batchResults = acc.toList()
          }
        }
        withContext(Dispatchers.Main) { batchRunning = false }
      }
    }
  }

  Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
    OmniSegmentedControl(
      options = listOf(false, true),
      selected = batchMode,
      onSelect = { batchMode = it },
      labelFor = { if (it) "Batch (Up to 20)" else "Single Image" },
    )

    if (batchMode) {
      OmniCard {
        OmniSectionHeader("Batch Image Compression", "Saves new copies to Pictures/OmniKit; originals stay untouched.")
        Spacer(Modifier.height(10.dp))
        OmniSegmentedControl(
          options = listOf(ImageOutputFormat.JPEG, ImageOutputFormat.PNG, ImageOutputFormat.WEBP),
          selected = format,
          onSelect = { format = it },
          labelFor = { it.label },
        )
        Spacer(Modifier.height(8.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
          Text("Target File Size (KB)")
          Switch(checked = useTargetKb, onCheckedChange = { useTargetKb = it })
        }
        if (useTargetKb) {
          OutlinedTextField(
            value = targetKbStr,
            onValueChange = { targetKbStr = it },
            label = { Text("Target KB per image") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth(),
          )
        } else {
          Text("Quality: ${quality.roundToInt()}%", style = OmniTextStyles.tabularBody(MaterialTheme.typography.bodyMedium))
          Slider(value = quality, onValueChange = { quality = it }, valueRange = 5f..100f)
        }
        Spacer(Modifier.height(8.dp))
        OmniButton(
          enabled = !batchRunning,
          onClick = { batchPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
          modifier = Modifier.fillMaxWidth(),
        ) { Text(if (batchRunning) "Processing $batchDone / $batchTotal…" else "Select Up to 20 Photos") }
      }
      if (batchRunning || batchResults.isNotEmpty()) {
        OmniCard {
          OmniSectionHeader(
            title = "Batch Progress",
            subtitle = if (batchRunning) "$batchDone of $batchTotal completed" else "${batchResults.count { it.ok }}/${batchResults.size} saved",
            action = if (batchRunning) { { TextButton(onClick = { batchCancelRequested = true }) { Text("Cancel") } } } else null,
          )
          if (batchRunning && batchTotal > 0) {
            Spacer(Modifier.height(6.dp))
            LinearProgressIndicator(progress = { (batchDone.toFloat() / batchTotal).coerceIn(0f, 1f) }, modifier = Modifier.fillMaxWidth())
          }
          batchResults.forEach { r ->
            Spacer(Modifier.height(4.dp))
            Text(
              "${if (r.ok) "✓" else "✕"} ${r.sourceName} — ${r.message}",
              style = MaterialTheme.typography.bodySmall,
              color = if (r.ok) sem.success else MaterialTheme.colorScheme.error,
            )
          }
        }
      }
    } else if (sourceBmp == null && !isProcessing) {
      OmniEmptyState(
        icon = Icons.Default.Compress,
        title = "Compress Images Locally",
        subtitle = "Pick a photo to reduce file size by quality or exact target KB, with pinch-to-zoom Before/After inspection.",
        actionLabel = "Choose Photo",
        onAction = pickPhoto,
      )
    } else {
      OmniCard(componentOverride = inputOverride) {
        OmniOutlinedButton(onClick = pickPhoto, modifier = Modifier.fillMaxWidth()) {
          Text("Choose Another Photo")
        }
        sourceBmp?.let { bmp ->
          Spacer(Modifier.height(10.dp))
          OmniSegmentedControl(
            options = listOf(ImageOutputFormat.JPEG, ImageOutputFormat.PNG, ImageOutputFormat.WEBP),
            selected = format,
            onSelect = { format = it; recompute(bmp) },
            labelFor = { it.label },
          )
          Spacer(Modifier.height(8.dp))
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Target File Size (KB)")
            Switch(checked = useTargetKb, onCheckedChange = { useTargetKb = it; recompute(bmp) })
          }
          if (useTargetKb) {
            OutlinedTextField(
              value = targetKbStr,
              onValueChange = { targetKbStr = it },
              label = { Text("Target KB") },
              keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
              modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(6.dp))
            OmniOutlinedButton(onClick = { recompute(bmp) }) { Text("Apply Target Size") }
          } else {
            Text("Quality: ${quality.roundToInt()}%", style = OmniTextStyles.tabularBody(MaterialTheme.typography.bodyMedium))
            Slider(value = quality, onValueChange = { quality = it }, onValueChangeFinished = { recompute(bmp) }, valueRange = 5f..100f)
          }
        }
      }
    }

    if (!batchMode && isProcessing) {
      OmniLoadingCard("Compressing image & generating preview…")
    }

    val shownBmp = if (showBefore) sourceBmp else (previewAfter ?: sourceBmp)
    if (!batchMode && shownBmp != null && sourceBmp != null) {
      val origKb = (origSize / 1024.0).coerceAtLeast(0.0)
      val outBytes = compressedBytes?.size ?: 0
      val outKb = outBytes / 1024.0
      val savedPct = if (origKb > 0.0) ((origKb - outKb) / origKb) * 100.0 else 0.0
      val targetKbVal = targetKbStr.toIntOrNull() ?: 150
      if (useTargetKb && outBytes > targetKbVal * 1024) {
        OmniBannerCard(
          title = "Minimum Quality Above Target",
          message = "Even at lowest quality (${format.label}), output is ${outBytes / 1024} KB (above ${targetKbVal} KB target). Consider resizing dimensions first.",
          kind = OmniBannerKind.WARNING,
        )
      }

      OmniCard(componentOverride = resultOverride) {
        if (imgPreset.showMetadataBanner) {
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column {
              Text("Original: ${origSize / 1024} KB", style = OmniTextStyles.tabularBody(MaterialTheme.typography.bodyMedium))
              Text("Output: ${outBytes / 1024} KB", style = OmniTextStyles.tabularTitle(MaterialTheme.typography.titleMedium), color = MaterialTheme.colorScheme.primary)
            }
            if (origSize > 0L) {
              Text(
                text = if (savedPct >= 0) "-${"%.1f".format(savedPct)}%" else "+${"%.1f".format(-savedPct)}%",
                style = OmniTextStyles.tabularTitle(MaterialTheme.typography.titleMedium),
                color = if (savedPct >= 0) sem.success else sem.warning,
              )
            }
          }
          Spacer(Modifier.height(8.dp))
        }
        OmniSegmentedControl(
          options = listOf(false, true),
          selected = showBefore,
          onSelect = { showBefore = it },
          labelFor = { if (it) "Before (Original)" else "After (Compressed)" },
        )
        Spacer(Modifier.height(8.dp))
        val previewHeightDp = (760f * imgPreset.previewHeightFraction).coerceIn(180f, 380f).dp
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .height(previewHeightDp)
            .clip(MaterialTheme.shapes.medium)
            .clipToBounds()
            .pointerInput(Unit) {
              detectTransformGestures { _, panChange, zoomChange, _ ->
                val newZoom = (zoom * zoomChange).coerceIn(1f, 4f)
                zoom = newZoom
                pan = if (newZoom <= 1.01f) Offset.Zero else pan + panChange
              }
            },
          contentAlignment = Alignment.Center,
        ) {
          Image(
            bitmap = shownBmp.asImageBitmap(),
            contentDescription = if (showBefore) "Original image preview" else "Compressed image preview",
            modifier = Modifier
              .fillMaxSize()
              .graphicsLayer {
                scaleX = zoom
                scaleY = zoom
                translationX = pan.x
                translationY = pan.y
              },
            contentScale = ContentScale.Fit,
          )
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
          Text("Pinch to zoom (${"%.1f".format(zoom)}x)", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
          if (zoom > 1.05f) {
            TextButton(onClick = { zoom = 1f; pan = Offset.Zero }) { Text("Reset Zoom") }
          }
        }
        Spacer(Modifier.height(4.dp))
        OmniButton(onClick = {
          val bytes = compressedBytes ?: return@OmniButton
          scope.launch(Dispatchers.IO) {
            val res = ImageProcessingEngine.saveBytesToDownloadsOrPictures(context, bytes, "omnikit_comp_${System.currentTimeMillis()}.${format.ext}", format.mime, isImage = true)
            withContext(Dispatchers.Main) {
              status = if (res.isSuccess) ("Saved as a new image in Pictures/OmniKit." to true)
              else ("Save failed: ${res.exceptionOrNull()?.message}" to false)
            }
          }
        }, modifier = Modifier.fillMaxWidth()) { Text("Save New Compressed Image") }
      }

      status?.let { (msg, ok) ->
        OmniBannerCard(
          title = if (ok) "Image Saved" else "Save Failed",
          message = msg,
          kind = if (ok) OmniBannerKind.SUCCESS else OmniBannerKind.ERROR,
        )
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ImageResizerScreen() {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val sem = LocalSemanticColors.current
  var batchMode by remember { mutableStateOf(false) }
  var sourceBmp by remember { mutableStateOf<Bitmap?>(null) }
  var widthStr by remember { mutableStateOf("1280") }
  var heightStr by remember { mutableStateOf("720") }
  var lockAspect by remember { mutableStateOf(true) }
  var scalePct by remember { mutableFloatStateOf(100f) }
  var useScalePctForBatch by remember { mutableStateOf(true) }
  var isProcessing by remember { mutableStateOf(false) }
  var status by remember { mutableStateOf<Pair<String, Boolean>?>(null) }

  var batchRunning by remember { mutableStateOf(false) }
  var batchCancelRequested by remember { mutableStateOf(false) }
  var batchDone by remember { mutableIntStateOf(0) }
  var batchTotal by remember { mutableIntStateOf(0) }
  var batchResults by remember { mutableStateOf<List<BatchImageItemResult>>(emptyList()) }

  val pickPhoto = rememberPhotoPicker(
    onStartLoading = { isProcessing = true },
    onPicked = { _, bmp, _ ->
      sourceBmp = bmp
      widthStr = bmp.width.toString()
      heightStr = bmp.height.toString()
      scalePct = 100f
      status = null
      isProcessing = false
    },
  )

  val batchPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickMultipleVisualMedia(20)) { uris ->
    if (uris.isNotEmpty()) {
      batchRunning = true
      batchCancelRequested = false
      batchDone = 0
      batchTotal = uris.size
      batchResults = emptyList()
      val byPct = useScalePctForBatch
      val pct = scalePct
      val fixedW = (widthStr.toIntOrNull() ?: 1280).coerceIn(1, 6000)
      val fixedH = (heightStr.toIntOrNull() ?: 720).coerceIn(1, 6000)
      val keepAspect = lockAspect
      scope.launch(Dispatchers.IO) {
        val acc = mutableListOf<BatchImageItemResult>()
        val stamp = System.currentTimeMillis()
        for ((idx, uri) in uris.withIndex()) {
          if (batchCancelRequested) break
          val (name, _) = queryDisplayNameAndSize(context, uri, "Image ${idx + 1}")
          val res = runCatching {
            val bmp = ImageProcessingEngine.decodeSampledBitmap(context.contentResolver, uri)
              ?: error("Decode failed")
            val (tw, th) = if (byPct) {
              (bmp.width * pct / 100f).roundToInt().coerceIn(1, 6000) to
                (bmp.height * pct / 100f).roundToInt().coerceIn(1, 6000)
            } else if (keepAspect) {
              ImageProcessingEngine.resizeDimensions(bmp.width, bmp.height, fixedW, null, true)
            } else {
              fixedW to fixedH
            }
            val resized = Bitmap.createScaledBitmap(bmp, tw.coerceIn(1, 6000), th.coerceIn(1, 6000), true)
            bmp.recycle()
            val bytes = ImageProcessingEngine.compressBitmap(resized, ImageOutputFormat.PNG, 100)
            resized.recycle()
            ImageProcessingEngine.saveBytesToDownloadsOrPictures(
              context,
              bytes,
              "omnikit_batch_res_${stamp}_${idx + 1}_${tw}x${th}.png",
              "image/png",
              isImage = true,
            ).getOrThrow()
            BatchImageItemResult(name, bytes.size / 1024, true, "${tw}×${th} saved")
          }.getOrElse { err ->
            BatchImageItemResult(name, 0, false, err.message ?: "Failed")
          }
          acc += res
          withContext(Dispatchers.Main) {
            batchDone = idx + 1
            batchResults = acc.toList()
          }
        }
        withContext(Dispatchers.Main) { batchRunning = false }
      }
    }
  }

  Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
    OmniSegmentedControl(
      options = listOf(false, true),
      selected = batchMode,
      onSelect = { batchMode = it },
      labelFor = { if (it) "Batch (Up to 20)" else "Single Image" },
    )

    if (batchMode) {
      OmniCard {
        OmniSectionHeader("Batch Image Resizer", "Resizes up to 20 photos sequentially and saves new copies.")
        Spacer(Modifier.height(8.dp))
        OmniSegmentedControl(
          options = listOf(true, false),
          selected = useScalePctForBatch,
          onSelect = { useScalePctForBatch = it },
          labelFor = { if (it) "Scale %" else "Fixed Width / Dim" },
        )
        Spacer(Modifier.height(8.dp))
        if (useScalePctForBatch) {
          Text("Scale: ${scalePct.roundToInt()}%", style = OmniTextStyles.tabularBody(MaterialTheme.typography.bodyMedium))
          Slider(value = scalePct, onValueChange = { scalePct = it }, valueRange = 10f..200f)
        } else {
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Preserve Aspect Ratio from Width")
            Switch(checked = lockAspect, onCheckedChange = { lockAspect = it })
          }
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(value = widthStr, onValueChange = { widthStr = it.filter(Char::isDigit) }, label = { Text("Width px") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
            if (!lockAspect) {
              OutlinedTextField(value = heightStr, onValueChange = { heightStr = it.filter(Char::isDigit) }, label = { Text("Height px") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
            }
          }
        }
        Spacer(Modifier.height(10.dp))
        OmniButton(
          enabled = !batchRunning,
          onClick = { batchPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
          modifier = Modifier.fillMaxWidth(),
        ) { Text(if (batchRunning) "Resizing $batchDone / $batchTotal…" else "Select Up to 20 Photos") }
      }
      if (batchRunning || batchResults.isNotEmpty()) {
        OmniCard {
          OmniSectionHeader(
            title = "Batch Resize Progress",
            subtitle = if (batchRunning) "$batchDone of $batchTotal completed" else "${batchResults.count { it.ok }}/${batchResults.size} saved",
            action = if (batchRunning) { { TextButton(onClick = { batchCancelRequested = true }) { Text("Cancel") } } } else null,
          )
          if (batchRunning && batchTotal > 0) {
            Spacer(Modifier.height(6.dp))
            LinearProgressIndicator(progress = { (batchDone.toFloat() / batchTotal).coerceIn(0f, 1f) }, modifier = Modifier.fillMaxWidth())
          }
          batchResults.forEach { r ->
            Spacer(Modifier.height(4.dp))
            Text("${if (r.ok) "✓" else "✕"} ${r.sourceName} — ${r.message}", style = MaterialTheme.typography.bodySmall, color = if (r.ok) sem.success else MaterialTheme.colorScheme.error)
          }
        }
      }
    } else if (sourceBmp == null && !isProcessing) {
      OmniEmptyState(
        icon = Icons.Default.AspectRatio,
        title = "Resize Images Precisely",
        subtitle = "Choose a photograph to scale by percentage, enter exact pixel dimensions, or apply social presets.",
        actionLabel = "Choose Photo",
        onAction = pickPhoto,
      )
    } else {
      if (isProcessing) OmniLoadingCard("Processing image dimensions…")
      OmniCard {
        OmniOutlinedButton(onClick = pickPhoto, modifier = Modifier.fillMaxWidth()) { Text("Choose Another Photo") }
        sourceBmp?.let { bmp ->
          Spacer(Modifier.height(8.dp))
          Text("Original: ${bmp.width} × ${bmp.height} px", style = OmniTextStyles.tabularBody(MaterialTheme.typography.bodyMedium))
          Text("Scale: ${scalePct.roundToInt()}%", style = OmniTextStyles.tabularBody(MaterialTheme.typography.bodyMedium))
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
            isProcessing = true
            scope.launch(Dispatchers.Default) {
              val resized = Bitmap.createScaledBitmap(bmp, targetW.coerceIn(1, 6000), targetH.coerceIn(1, 6000), true)
              val bytes = ImageProcessingEngine.compressBitmap(resized, ImageOutputFormat.PNG, 100)
              val res = ImageProcessingEngine.saveBytesToDownloadsOrPictures(context, bytes, "omnikit_resized_${targetW}x${targetH}.png", "image/png", true)
              withContext(Dispatchers.Main) {
                isProcessing = false
                status = if (res.isSuccess) ("Saved ${targetW}×${targetH} PNG to Pictures/OmniKit." to true)
                else ("Failed: ${res.exceptionOrNull()?.message}" to false)
              }
            }
          }, modifier = Modifier.fillMaxWidth()) { Text("Resize & Save New Image") }
        }
      }
      status?.let { (msg, ok) ->
        OmniBannerCard(title = if (ok) "Resize Complete" else "Resize Failed", message = msg, kind = if (ok) OmniBannerKind.SUCCESS else OmniBannerKind.ERROR)
      }
    }
  }
}

@Composable
fun ImageFormatConverterScreen() {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val sem = LocalSemanticColors.current
  var batchMode by remember { mutableStateOf(false) }
  var sourceBmp by remember { mutableStateOf<Bitmap?>(null) }
  var targetFormat by remember { mutableStateOf(ImageOutputFormat.WEBP) }
  var quality by remember { mutableFloatStateOf(90f) }
  var isProcessing by remember { mutableStateOf(false) }
  var status by remember { mutableStateOf<Pair<String, Boolean>?>(null) }

  var batchRunning by remember { mutableStateOf(false) }
  var batchCancelRequested by remember { mutableStateOf(false) }
  var batchDone by remember { mutableIntStateOf(0) }
  var batchTotal by remember { mutableIntStateOf(0) }
  var batchResults by remember { mutableStateOf<List<BatchImageItemResult>>(emptyList()) }

  val pickPhoto = rememberPhotoPicker(
    onStartLoading = { isProcessing = true },
    onPicked = { _, bmp, _ -> sourceBmp = bmp; status = null; isProcessing = false },
  )

  val batchPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickMultipleVisualMedia(20)) { uris ->
    if (uris.isNotEmpty() && targetFormat != ImageOutputFormat.AVIF) {
      batchRunning = true
      batchCancelRequested = false
      batchDone = 0
      batchTotal = uris.size
      batchResults = emptyList()
      val selFmt = targetFormat
      val selQ = quality.roundToInt()
      scope.launch(Dispatchers.IO) {
        val acc = mutableListOf<BatchImageItemResult>()
        val stamp = System.currentTimeMillis()
        for ((idx, uri) in uris.withIndex()) {
          if (batchCancelRequested) break
          val (name, _) = queryDisplayNameAndSize(context, uri, "Image ${idx + 1}")
          val res = runCatching {
            val bmp = ImageProcessingEngine.decodeSampledBitmap(context.contentResolver, uri)
              ?: error("Decode failed")
            val bytes = try {
              ImageProcessingEngine.compressBitmap(bmp, selFmt, selQ)
            } finally {
              bmp.recycle()
            }
            ImageProcessingEngine.saveBytesToDownloadsOrPictures(
              context,
              bytes,
              "omnikit_batch_conv_${stamp}_${idx + 1}.${selFmt.ext}",
              selFmt.mime,
              isImage = true,
            ).getOrThrow()
            BatchImageItemResult(name, bytes.size / 1024, true, "Saved ${selFmt.label} (${bytes.size / 1024} KB)")
          }.getOrElse { err ->
            BatchImageItemResult(name, 0, false, err.message ?: "Failed")
          }
          acc += res
          withContext(Dispatchers.Main) {
            batchDone = idx + 1
            batchResults = acc.toList()
          }
        }
        withContext(Dispatchers.Main) { batchRunning = false }
      }
    }
  }

  Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
    OmniSegmentedControl(
      options = listOf(false, true),
      selected = batchMode,
      onSelect = { batchMode = it },
      labelFor = { if (it) "Batch (Up to 20)" else "Single Image" },
    )

    if (batchMode) {
      OmniCard {
        OmniSectionHeader("Batch Format Converter", "Converts up to 20 photos sequentially to ${targetFormat.label}.")
        Spacer(Modifier.height(10.dp))
        OmniSegmentedControl(
          options = ImageOutputFormat.entries.toList(),
          selected = targetFormat,
          onSelect = { targetFormat = it },
          labelFor = { it.label },
        )
        if (targetFormat != ImageOutputFormat.PNG && targetFormat != ImageOutputFormat.AVIF) {
          Spacer(Modifier.height(6.dp))
          Text("Quality: ${quality.roundToInt()}%", style = OmniTextStyles.tabularBody(MaterialTheme.typography.bodyMedium))
          Slider(value = quality, onValueChange = { quality = it }, valueRange = 10f..100f)
        }
        Spacer(Modifier.height(10.dp))
        OmniButton(
          enabled = !batchRunning && targetFormat != ImageOutputFormat.AVIF,
          onClick = { batchPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
          modifier = Modifier.fillMaxWidth(),
        ) { Text(if (batchRunning) "Converting $batchDone / $batchTotal…" else "Select Up to 20 Photos") }
      }
      if (!targetFormat.supportsAlpha && targetFormat != ImageOutputFormat.AVIF) {
        OmniBannerCard(title = "Transparency Notice", message = "JPEG does not support alpha transparency; transparent areas become opaque.", kind = OmniBannerKind.WARNING)
      }
      if (targetFormat == ImageOutputFormat.AVIF) {
        OmniBannerCard(title = "AVIF Encoding Unavailable", message = "Android's built-in Bitmap compressor supports JPEG, PNG, and WebP locally. AVIF encoding is not exposed natively on standard Android Bitmap APIs.", kind = OmniBannerKind.ERROR)
      }
      if (batchRunning || batchResults.isNotEmpty()) {
        OmniCard {
          OmniSectionHeader(
            title = "Batch Convert Progress",
            subtitle = if (batchRunning) "$batchDone of $batchTotal completed" else "${batchResults.count { it.ok }}/${batchResults.size} converted",
            action = if (batchRunning) { { TextButton(onClick = { batchCancelRequested = true }) { Text("Cancel") } } } else null,
          )
          if (batchRunning && batchTotal > 0) {
            Spacer(Modifier.height(6.dp))
            LinearProgressIndicator(progress = { (batchDone.toFloat() / batchTotal).coerceIn(0f, 1f) }, modifier = Modifier.fillMaxWidth())
          }
          batchResults.forEach { r ->
            Spacer(Modifier.height(4.dp))
            Text("${if (r.ok) "✓" else "✕"} ${r.sourceName} — ${r.message}", style = MaterialTheme.typography.bodySmall, color = if (r.ok) sem.success else MaterialTheme.colorScheme.error)
          }
        }
      }
    } else if (sourceBmp == null && !isProcessing) {
      OmniEmptyState(
        icon = Icons.Default.Transform,
        title = "Convert Image Formats",
        subtitle = "Convert photos locally between JPEG, PNG, and WebP with transparency awareness and quality control.",
        actionLabel = "Choose Photo",
        onAction = pickPhoto,
      )
    } else {
      if (isProcessing) OmniLoadingCard("Converting image format…")
      OmniCard {
        OmniOutlinedButton(onClick = pickPhoto, modifier = Modifier.fillMaxWidth()) { Text("Choose Another Photo") }
        Spacer(Modifier.height(10.dp))
        OmniSegmentedControl(
          options = ImageOutputFormat.entries.toList(),
          selected = targetFormat,
          onSelect = { targetFormat = it },
          labelFor = { it.label },
        )
        sourceBmp?.let { bmp ->
          Spacer(Modifier.height(10.dp))
          Image(bitmap = bmp.asImageBitmap(), contentDescription = "Source image", modifier = Modifier.fillMaxWidth().height(200.dp), contentScale = ContentScale.Fit)
          if (targetFormat != ImageOutputFormat.PNG && targetFormat != ImageOutputFormat.AVIF) {
            Spacer(Modifier.height(6.dp))
            Text("Quality: ${quality.roundToInt()}%", style = OmniTextStyles.tabularBody(MaterialTheme.typography.bodyMedium))
            Slider(value = quality, onValueChange = { quality = it }, valueRange = 10f..100f)
          }
          Spacer(Modifier.height(6.dp))
          OmniButton(enabled = targetFormat != ImageOutputFormat.AVIF, onClick = {
            isProcessing = true
            scope.launch(Dispatchers.Default) {
              val bytes = ImageProcessingEngine.compressBitmap(bmp, targetFormat, quality.roundToInt())
              val res = ImageProcessingEngine.saveBytesToDownloadsOrPictures(context, bytes, "omnikit_conv_${System.currentTimeMillis()}.${targetFormat.ext}", targetFormat.mime, true)
              withContext(Dispatchers.Main) {
                isProcessing = false
                status = if (res.isSuccess) ("Converted & saved ${targetFormat.label} (${bytes.size / 1024} KB)" to true)
                else ("Failed: ${res.exceptionOrNull()?.message}" to false)
              }
            }
          }, modifier = Modifier.fillMaxWidth()) { Text("Convert & Save") }
        }
      }
      if (!targetFormat.supportsAlpha && targetFormat != ImageOutputFormat.AVIF) {
        OmniBannerCard(
          title = "Transparency Notice",
          message = "JPEG does not support alpha transparency; transparent areas become opaque.",
          kind = OmniBannerKind.WARNING,
        )
      }
      if (targetFormat == ImageOutputFormat.AVIF) {
        OmniBannerCard(
          title = "AVIF Encoding Unavailable",
          message = "Android's built-in Bitmap compressor supports JPEG, PNG, and WebP locally. AVIF encoding is not exposed natively on standard Android Bitmap APIs.",
          kind = OmniBannerKind.ERROR,
        )
      }
      status?.let { (msg, ok) ->
        OmniBannerCard(title = if (ok) "Saved" else "Error", message = msg, kind = if (ok) OmniBannerKind.SUCCESS else OmniBannerKind.ERROR)
      }
    }
  }
}

private data class CropTransformState(
  val aspectLabel: String = "Free",
  val leftFrac: Float = 0.1f,
  val topFrac: Float = 0.1f,
  val widthFrac: Float = 0.8f,
  val heightFrac: Float = 0.8f,
  val rotation: Float = 0f,
  val flipH: Boolean = false,
  val flipV: Boolean = false,
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ImageCropperScreen() {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  var sourceBmp by remember { mutableStateOf<Bitmap?>(null) }
  var cropState by remember { mutableStateOf(CropTransformState()) }
  var undoStack by remember { mutableStateOf<List<CropTransformState>>(emptyList()) }
  var redoStack by remember { mutableStateOf<List<CropTransformState>>(emptyList()) }
  var isProcessing by remember { mutableStateOf(false) }
  var status by remember { mutableStateOf<Pair<String, Boolean>?>(null) }

  fun commitChange(next: CropTransformState) {
    if (next == cropState) return
    undoStack = (undoStack + cropState).takeLast(25)
    redoStack = emptyList()
    cropState = next
  }

  fun applyAspectPreset(label: String, ratio: Float?) {
    if (ratio != null && sourceBmp != null) {
      val bmp = sourceBmp!!
      val imgAspect = bmp.width.toFloat() / bmp.height.toFloat()
      val targetWFrac = 0.8f
      val targetHFrac = (targetWFrac * imgAspect / ratio).coerceIn(0.15f, 0.9f)
      commitChange(
        cropState.copy(
          aspectLabel = label,
          leftFrac = (1f - targetWFrac) / 2f,
          topFrac = (1f - targetHFrac) / 2f,
          widthFrac = targetWFrac,
          heightFrac = targetHFrac,
        ),
      )
    } else {
      commitChange(cropState.copy(aspectLabel = label))
    }
  }

  val pickPhoto = rememberPhotoPicker(
    onStartLoading = { isProcessing = true },
    onPicked = { _, bmp, _ ->
      sourceBmp = bmp
      cropState = CropTransformState()
      undoStack = emptyList()
      redoStack = emptyList()
      status = null
      isProcessing = false
    },
  )

  Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
    if (sourceBmp == null && !isProcessing) {
      OmniEmptyState(
        icon = Icons.Default.Crop,
        title = "Crop, Rotate & Flip",
        subtitle = "Select an image to drag the crop region, choose aspect presets, rotate 90°, or mirror horizontally/vertically.",
        actionLabel = "Choose Photo",
        onAction = pickPhoto,
      )
    } else {
      if (isProcessing) OmniLoadingCard("Exporting cropped image…")
      OmniCard {
        OmniOutlinedButton(onClick = pickPhoto, modifier = Modifier.fillMaxWidth()) { Text("Choose Another Photo") }
        sourceBmp?.let { bmp ->
          Spacer(Modifier.height(10.dp))
          FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf("Free" to null, "1:1" to 1f, "4:3" to 4f / 3f, "3:2" to 1.5f, "16:9" to 16f / 9f, "9:16" to 9f / 16f).forEach { (lbl, r) ->
              FilterChip(selected = cropState.aspectLabel == lbl, onClick = { applyAspectPreset(lbl, r) }, label = { Text(lbl) })
            }
          }
          Spacer(Modifier.height(8.dp))
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .aspectRatio(bmp.width.toFloat() / bmp.height.toFloat())
              .pointerInput(Unit) {
                var dragStartState = cropState
                detectDragGestures(
                  onDragStart = { dragStartState = cropState },
                  onDragEnd = {
                    if (cropState != dragStartState) {
                      undoStack = (undoStack + dragStartState).takeLast(25)
                      redoStack = emptyList()
                    }
                  },
                ) { change, dragAmount ->
                  change.consume()
                  cropState = cropState.copy(
                    leftFrac = (cropState.leftFrac + dragAmount.x / size.width).coerceIn(0f, 1f - cropState.widthFrac),
                    topFrac = (cropState.topFrac + dragAmount.y / size.height).coerceIn(0f, 1f - cropState.heightFrac),
                  )
                }
              },
          ) {
            Image(bitmap = bmp.asImageBitmap(), contentDescription = "Crop source", modifier = Modifier.fillMaxSize(), contentScale = ContentScale.FillBounds)
            Canvas(modifier = Modifier.fillMaxSize()) {
              val l = cropState.leftFrac * size.width
              val t = cropState.topFrac * size.height
              val w = cropState.widthFrac * size.width
              val h = cropState.heightFrac * size.height
              drawRect(Color.Black.copy(alpha = 0.45f), size = Size(size.width, t))
              drawRect(Color.Black.copy(alpha = 0.45f), topLeft = Offset(0f, t + h), size = Size(size.width, size.height - t - h))
              drawRect(Color.White, topLeft = Offset(l, t), size = Size(w, h), style = Stroke(3.dp.toPx()))
            }
          }
          Spacer(Modifier.height(8.dp))
          Text(
            "Crop Width: ${(cropState.widthFrac * 100).roundToInt()}% • Height: ${(cropState.heightFrac * 100).roundToInt()}% • Rot: ${cropState.rotation.roundToInt()}°",
            style = OmniTextStyles.tabularBody(MaterialTheme.typography.bodyMedium),
          )
          var sliderStartState by remember { mutableStateOf<CropTransformState?>(null) }
          Slider(
            value = cropState.widthFrac,
            onValueChange = {
              if (sliderStartState == null) sliderStartState = cropState
              cropState = cropState.copy(widthFrac = it.coerceAtMost(1f - cropState.leftFrac))
            },
            onValueChangeFinished = {
              sliderStartState?.let { prev ->
                if (prev != cropState) {
                  undoStack = (undoStack + prev).takeLast(25)
                  redoStack = emptyList()
                }
              }
              sliderStartState = null
            },
            valueRange = 0.1f..1f,
          )
          Slider(
            value = cropState.heightFrac,
            onValueChange = {
              if (sliderStartState == null) sliderStartState = cropState
              cropState = cropState.copy(heightFrac = it.coerceAtMost(1f - cropState.topFrac))
            },
            onValueChangeFinished = {
              sliderStartState?.let { prev ->
                if (prev != cropState) {
                  undoStack = (undoStack + prev).takeLast(25)
                  redoStack = emptyList()
                }
              }
              sliderStartState = null
            },
            valueRange = 0.1f..1f,
          )
          FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            OmniOutlinedButton(enabled = undoStack.isNotEmpty(), onClick = {
              val prev = undoStack.last()
              undoStack = undoStack.dropLast(1)
              redoStack = redoStack + cropState
              cropState = prev
            }) { Text("Undo") }
            OmniOutlinedButton(enabled = redoStack.isNotEmpty(), onClick = {
              val next = redoStack.last()
              redoStack = redoStack.dropLast(1)
              undoStack = undoStack + cropState
              cropState = next
            }) { Text("Redo") }
            OmniOutlinedButton(onClick = { commitChange(cropState.copy(rotation = (cropState.rotation + 90f) % 360f)) }) { Text("Rotate 90°") }
            OmniOutlinedButton(onClick = { commitChange(cropState.copy(flipH = !cropState.flipH)) }) { Text("Flip H") }
            OmniOutlinedButton(onClick = { commitChange(cropState.copy(flipV = !cropState.flipV)) }) { Text("Flip V") }
            TextButton(onClick = { commitChange(CropTransformState()) }) { Text("Reset") }
          }
          Spacer(Modifier.height(8.dp))
          OmniButton(onClick = {
            isProcessing = true
            scope.launch(Dispatchers.Default) {
              val cropped = ImageProcessingEngine.cropAndTransform(
                bmp,
                cropState.leftFrac,
                cropState.topFrac,
                cropState.widthFrac,
                cropState.heightFrac,
                cropState.rotation,
                cropState.flipH,
                cropState.flipV,
              )
              val bytes = ImageProcessingEngine.compressBitmap(cropped, ImageOutputFormat.PNG, 100)
              val res = ImageProcessingEngine.saveBytesToDownloadsOrPictures(context, bytes, "omnikit_crop_${System.currentTimeMillis()}.png", "image/png", true)
              withContext(Dispatchers.Main) {
                isProcessing = false
                status = if (res.isSuccess) ("Saved cropped image (${cropped.width}×${cropped.height})!" to true) else ("Failed to save cropped image." to false)
              }
            }
          }, modifier = Modifier.fillMaxWidth()) { Text("Save Cropped Image") }
        }
      }
      status?.let { (msg, ok) ->
        OmniBannerCard(title = if (ok) "Saved" else "Failed", message = msg, kind = if (ok) OmniBannerKind.SUCCESS else OmniBannerKind.ERROR)
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ImageBase64Screen() {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  var isEncode by remember { mutableStateOf(true) }
  var base64Text by remember { mutableStateOf("") }
  var decodedBmp by remember { mutableStateOf<Bitmap?>(null) }
  var isProcessing by remember { mutableStateOf(false) }
  var error by remember { mutableStateOf<String?>(null) }

  val exportTxtLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/plain")) { uri ->
    if (uri != null) {
      scope.launch(Dispatchers.IO) {
        val res = runCatching {
          context.contentResolver.openOutputStream(uri)?.use { out ->
            out.write(base64Text.toByteArray(Charsets.UTF_8))
          } ?: error("Cannot open output stream")
        }
        withContext(Dispatchers.Main) {
          Toast.makeText(
            context,
            if (res.isSuccess) "Exported Base64 .TXT file" else "Export failed: ${res.exceptionOrNull()?.message}",
            Toast.LENGTH_SHORT,
          ).show()
        }
      }
    }
  }

  Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
    OmniSegmentedControl(
      options = listOf(true, false),
      selected = isEncode,
      onSelect = { isEncode = it },
      labelFor = { if (it) "Image → Base64" else "Base64 → Image" },
    )
    if (isProcessing) OmniLoadingCard("Encoding image to Base64…")
    if (isEncode) {
      OmniCard {
        PickPhotoButton(
          onStartLoading = { isProcessing = true },
          onPicked = { _, bmp, _ ->
            scope.launch(Dispatchers.Default) {
              val bytes = ImageProcessingEngine.compressBitmap(bmp, ImageOutputFormat.PNG, 100)
              val b64 = ImageProcessingEngine.bitmapToBase64(bytes)
              withContext(Dispatchers.Main) { base64Text = b64; isProcessing = false }
            }
          },
        )
        if (base64Text.isNotEmpty()) {
          Spacer(Modifier.height(10.dp))
          if (base64Text.length > 100_000) {
            OmniBannerCard(
              title = "Large Output (${base64Text.length / 1024} KB)",
              message = "Use Export .TXT to save large Base64 payloads safely without Android clipboard limits.",
              kind = OmniBannerKind.WARNING,
            )
            Spacer(Modifier.height(8.dp))
          }
          Text(
            base64Text.take(400) + if (base64Text.length > 400) "…" else "",
            style = OmniTextStyles.monoCode(MaterialTheme.typography.bodySmall),
          )
          Spacer(Modifier.height(8.dp))
          FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            OmniButton(onClick = { copyToClipboard(context, "Image Base64", base64Text) }) { Text("Copy Base64") }
            OmniOutlinedButton(onClick = { copyToClipboard(context, "Data URI", "data:image/png;base64,$base64Text") }) { Text("Copy Data URI") }
            OmniOutlinedButton(onClick = { exportTxtLauncher.launch("omnikit_image_base64.txt") }) { Text("Export .TXT") }
            OmniOutlinedButton(onClick = { shareTextContent(context, "Image Base64", base64Text) }) { Text("Share") }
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
        error?.let {
          Spacer(Modifier.height(8.dp))
          OmniBannerCard(title = "Decode Failed", message = it, kind = OmniBannerKind.ERROR)
        }
        decodedBmp?.let { bmp ->
          Spacer(Modifier.height(8.dp))
          Image(bitmap = bmp.asImageBitmap(), contentDescription = "Decoded", modifier = Modifier.fillMaxWidth().height(220.dp), contentScale = ContentScale.Fit)
          Spacer(Modifier.height(8.dp))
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
  var isLoading by remember { mutableStateOf(false) }

  val pickPhoto = rememberPhotoPicker(
    onStartLoading = { isLoading = true },
    onPicked = { uri, _, _ ->
      scope.launch(Dispatchers.IO) {
        val found = ImageProcessingEngine.readExifTags(context.contentResolver, uri)
        withContext(Dispatchers.Main) { tags = found; loaded = true; isLoading = false }
      }
    },
  )

  Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
    if (!loaded && !isLoading) {
      OmniEmptyState(
        icon = Icons.Default.Info,
        title = "Inspect EXIF Metadata",
        subtitle = "Select a photo to inspect camera model, exposure, ISO, aperture, timestamp, and GPS metadata offline.",
        actionLabel = "Select Photo to Inspect EXIF",
        onAction = pickPhoto,
      )
    } else {
      OmniCard {
        OmniOutlinedButton(onClick = pickPhoto, modifier = Modifier.fillMaxWidth()) { Text("Inspect Another Photo") }
      }
      if (isLoading) OmniLoadingCard("Reading EXIF metadata headers…")
      if (loaded) {
        if (tags.isEmpty()) {
          OmniBannerCard(
            title = "No EXIF Tags Found",
            message = "This image contains no readable EXIF metadata headers.",
            kind = OmniBannerKind.INFO,
          )
        } else {
          OmniCard {
            OmniSectionHeader("${tags.size} Metadata Tags Found")
            Spacer(Modifier.height(8.dp))
            tags.forEach { (k, v) ->
              OmniCopyRow(k, v, isMonospace = true)
              Spacer(Modifier.height(6.dp))
            }
          }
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
  var isLoading by remember { mutableStateOf(false) }
  var status by remember { mutableStateOf<Pair<String, Boolean>?>(null) }

  val pickPhoto = rememberPhotoPicker(
    onStartLoading = { isLoading = true },
    onPicked = { uri, bmp, _ ->
      sourceBmp = bmp
      status = null
      scope.launch(Dispatchers.IO) {
        val count = ImageProcessingEngine.readExifTags(context.contentResolver, uri).size
        withContext(Dispatchers.Main) { tagsCount = count; isLoading = false }
      }
    },
  )

  Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
    if (sourceBmp == null && !isLoading) {
      OmniEmptyState(
        icon = Icons.Default.PrivacyTip,
        title = "Strip Camera & GPS Metadata",
        subtitle = "Export a clean re-encoded JPEG copy with EXIF camera, device, and GPS location headers removed.",
        actionLabel = "Select Photo to Strip EXIF",
        onAction = pickPhoto,
      )
    } else {
      if (isLoading) OmniLoadingCard("Scanning & re-encoding clean copy…")
      OmniCard {
        OmniOutlinedButton(onClick = pickPhoto, modifier = Modifier.fillMaxWidth()) { Text("Choose Another Photo") }
        sourceBmp?.let { bmp ->
          Spacer(Modifier.height(10.dp))
          OmniBannerCard(
            title = "$tagsCount Metadata Tag(s) Detected",
            message = "Includes camera details, timestamps, and GPS tags if present in the source file.",
            kind = if (tagsCount > 0) OmniBannerKind.WARNING else OmniBannerKind.INFO,
          )
          Spacer(Modifier.height(10.dp))
          OmniButton(onClick = {
            isLoading = true
            scope.launch(Dispatchers.Default) {
              val cleanBytes = ImageProcessingEngine.compressBitmap(bmp, ImageOutputFormat.JPEG, 95)
              val res = ImageProcessingEngine.saveBytesToDownloadsOrPictures(context, cleanBytes, "omnikit_clean_${System.currentTimeMillis()}.jpg", "image/jpeg", true)
              withContext(Dispatchers.Main) {
                isLoading = false
                status = if (res.isSuccess) ("Exported clean metadata-free copy to Pictures/OmniKit!" to true)
                else ("Export failed." to false)
              }
            }
          }, modifier = Modifier.fillMaxWidth()) { Text("Export Clean Copy Without Metadata") }
        }
      }
      status?.let { (msg, ok) ->
        OmniBannerCard(title = if (ok) "Clean Copy Exported" else "Failed", message = msg, kind = if (ok) OmniBannerKind.SUCCESS else OmniBannerKind.ERROR)
      }
    }
  }
}

