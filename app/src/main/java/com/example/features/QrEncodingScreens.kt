package com.example.features

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Color as AndroidColor
import android.provider.OpenableColumns
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.OptIn
import androidx.camera.core.CameraSelector
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.core.design.LocalSemanticColors
import com.example.core.design.OmniBannerCard
import com.example.core.design.OmniBannerKind
import com.example.core.design.OmniButton
import com.example.core.design.OmniCard
import com.example.core.design.OmniCopyRow
import com.example.core.design.OmniEmptyState
import com.example.core.design.OmniOutlinedButton
import com.example.core.design.OmniSectionHeader
import com.example.core.design.OmniTextStyles
import com.example.core.design.copyToClipboard
import com.example.core.design.shareFileBytes
import com.example.core.design.shareTextContent
import com.example.domain.EncodingAlgorithm
import com.example.domain.EncodingEngine
import com.example.domain.HashAlgorithm
import com.example.domain.ImageOutputFormat
import com.example.domain.ImageProcessingEngine
import com.example.domain.QrBarcodeEngine
import com.example.domain.QrEcLevel
import com.example.domain.QrMode
import com.example.domain.SecurityHashEngine
import com.example.domain.SupportedBarcodeFormat
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.common.InputImage
import com.google.zxing.BinaryBitmap
import com.google.zxing.MultiFormatReader
import com.google.zxing.RGBLuminanceSource
import com.google.zxing.common.HybridBinarizer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.Executors

@kotlin.OptIn(ExperimentalLayoutApi::class)
@Composable
fun EncodingToolkitScreen() {
  val context = LocalContext.current
  var selected by remember { mutableStateOf(EncodingAlgorithm.BASE64) }
  var input by remember { mutableStateOf("Hello OmniKit!") }
  var key by remember { mutableStateOf("3") }
  var output by remember { mutableStateOf("") }
  var errorMsg by remember { mutableStateOf<String?>(null) }

  val groups = remember { EncodingAlgorithm.entries.groupBy { it.group } }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .verticalScroll(rememberScrollState())
      .padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    OmniBannerCard(
      title = "Reversible Format Notice",
      message = "Encodings & classical ciphers transform text representations — they are reversible formats, NOT secure cryptography.",
      kind = OmniBannerKind.WARNING,
    )

    groups.forEach { (groupName, algos) ->
      OmniCard {
        OmniSectionHeader(groupName)
        Spacer(Modifier.height(6.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
          algos.forEach { algo ->
            FilterChip(
              selected = selected == algo,
              onClick = {
                selected = algo
                key = when (algo) {
                  EncodingAlgorithm.CAESAR -> "3"
                  EncodingAlgorithm.RAIL_FENCE -> "3"
                  EncodingAlgorithm.VIGENERE -> "SECRET"
                  else -> ""
                }
                errorMsg = null
              },
              label = { Text(algo.title) },
            )
          }
        }
      }
    }

    OmniCard {
      Text(selected.explanation, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
      Spacer(Modifier.height(8.dp))
      OutlinedTextField(
        value = input,
        onValueChange = { input = it },
        label = { Text("Input Text") },
        minLines = 3,
        modifier = Modifier.fillMaxWidth().testTag("encoding_input"),
      )
      if (selected.requiresKey) {
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
          value = key,
          onValueChange = { key = it },
          label = { Text(selected.keyHint) },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("encoding_key"),
        )
      }
      Spacer(Modifier.height(10.dp))
      Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OmniButton(
          onClick = {
            EncodingEngine.encode(selected, input, key)
              .onSuccess { output = it; errorMsg = null }
              .onFailure { errorMsg = it.message }
          },
          modifier = Modifier.weight(1f).testTag("encode_button"),
        ) { Text("Encode") }
        OmniOutlinedButton(
          onClick = {
            EncodingEngine.decode(selected, input, key)
              .onSuccess { output = it; errorMsg = null }
              .onFailure { errorMsg = it.message }
          },
          modifier = Modifier.weight(1f).testTag("decode_button"),
        ) { Text("Decode") }
      }
      if (errorMsg != null) {
        Spacer(Modifier.height(8.dp))
        OmniBannerCard(title = "Encoding Error", message = errorMsg!!, kind = OmniBannerKind.ERROR)
      }
    }

    if (output.isNotEmpty()) {
      OmniCard {
        OmniCopyRow("Output (${selected.title})", output, isMonospace = true)
        Spacer(Modifier.height(6.dp))
        OmniOutlinedButton(onClick = { input = output }) { Text("Swap Output → Input") }
      }
    }
  }
}

@kotlin.OptIn(ExperimentalLayoutApi::class)
@Composable
fun QrGeneratorScreen() {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()

  var mode by remember { mutableStateOf(QrMode.TEXT) }
  var ecLevel by remember { mutableStateOf(QrEcLevel.M) }
  var sizePx by remember { mutableFloatStateOf(512f) }
  var margin by remember { mutableFloatStateOf(2f) }
  var darkForeground by remember { mutableStateOf(true) }

  // Fields across 9 modes
  var textOrUrl by remember { mutableStateOf("https://example.org") }
  var vcardName by remember { mutableStateOf("Alex Rivera") }
  var vcardPhone by remember { mutableStateOf("+1-555-0199") }
  var vcardEmail by remember { mutableStateOf("alex@example.org") }
  var vcardOrg by remember { mutableStateOf("OmniKit") }
  var wifiSsid by remember { mutableStateOf("MyNetwork") }
  var wifiPass by remember { mutableStateOf("password123") }
  var wifiSec by remember { mutableStateOf("WPA") }
  var wifiHidden by remember { mutableStateOf(false) }
  var emailTo by remember { mutableStateOf("hello@example.org") }
  var emailSubj by remember { mutableStateOf("Greeting") }
  var emailBody by remember { mutableStateOf("Sent via OmniKit QR") }
  var phoneNum by remember { mutableStateOf("+15550199") }
  var isSms by remember { mutableStateOf(true) }
  var smsMsg by remember { mutableStateOf("Hi there!") }
  var geoLat by remember { mutableStateOf("37.4220") }
  var geoLon by remember { mutableStateOf("-122.0841") }
  var geoLabel by remember { mutableStateOf("Googleplex") }
  var calTitle by remember { mutableStateOf("Project Review") }
  var calStart by remember { mutableStateOf("20261201T100000Z") }
  var calEnd by remember { mutableStateOf("20261201T110000Z") }
  var calLoc by remember { mutableStateOf("Room A") }
  var imageUriPayload by remember { mutableStateOf("") }

  val payload = remember(
    mode, textOrUrl, vcardName, vcardPhone, vcardEmail, vcardOrg,
    wifiSsid, wifiPass, wifiSec, wifiHidden, emailTo, emailSubj, emailBody,
    phoneNum, isSms, smsMsg, geoLat, geoLon, geoLabel, calTitle, calStart, calEnd, calLoc, imageUriPayload,
  ) {
    when (mode) {
      QrMode.TEXT, QrMode.URL -> textOrUrl
      QrMode.CONTACT -> QrBarcodeEngine.buildVCardPayload(vcardName, vcardPhone, vcardEmail, vcardOrg)
      QrMode.WIFI -> QrBarcodeEngine.buildWifiPayload(wifiSsid, wifiSec, wifiPass, wifiHidden)
      QrMode.EMAIL -> QrBarcodeEngine.buildEmailPayload(emailTo, emailSubj, emailBody)
      QrMode.PHONE_SMS -> QrBarcodeEngine.buildPhoneSmsPayload(isSms, phoneNum, smsMsg)
      QrMode.LOCATION -> QrBarcodeEngine.buildGeoPayload(geoLat, geoLon, geoLabel)
      QrMode.CALENDAR -> QrBarcodeEngine.buildCalendarPayload(calTitle, calStart, calEnd, calLoc)
      QrMode.IMAGE -> imageUriPayload
    }
  }

  val fgInt = if (darkForeground) AndroidColor.BLACK else 0xFF0B3D91.toInt()
  val bgInt = AndroidColor.WHITE
  val qrResult = remember(payload, sizePx, ecLevel, margin, fgInt, bgInt) {
    QrBarcodeEngine.generateQrBitmap(payload, sizePx.toInt(), ecLevel, margin.toInt(), fgInt, bgInt)
  }
  val verifiedText = remember(qrResult) {
    qrResult.getOrNull()?.let { QrBarcodeEngine.verifyQrReadability(it).getOrNull() }
  }

  val imagePicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
    if (uri != null) {
      scope.launch(Dispatchers.IO) {
        val bmp = ImageProcessingEngine.decodeSampledBitmap(context.contentResolver, uri, maxDim = 96)
        if (bmp != null) {
          val scaled = Bitmap.createScaledBitmap(bmp, 40.coerceAtMost(bmp.width), 40.coerceAtMost(bmp.height), true)
          val bytes = ImageProcessingEngine.compressBitmap(scaled, ImageOutputFormat.JPEG, 35)
          val b64 = "data:image/jpeg;base64," + ImageProcessingEngine.bitmapToBase64(bytes)
          withContext(Dispatchers.Main) { imageUriPayload = b64 }
        }
      }
    }
  }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .verticalScroll(rememberScrollState())
      .padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    OmniCard {
      OmniSectionHeader("QR Content Mode (9 Modes)")
      Spacer(Modifier.height(6.dp))
      FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        QrMode.entries.forEach { m ->
          FilterChip(selected = mode == m, onClick = { mode = m }, label = { Text(m.label) })
        }
      }
      Spacer(Modifier.height(10.dp))
      when (mode) {
        QrMode.TEXT, QrMode.URL -> OutlinedTextField(value = textOrUrl, onValueChange = { textOrUrl = it }, label = { Text(mode.label) }, modifier = Modifier.fillMaxWidth().testTag("qr_text_input"))
        QrMode.CONTACT -> Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          OutlinedTextField(value = vcardName, onValueChange = { vcardName = it }, label = { Text("Full Name") }, modifier = Modifier.fillMaxWidth())
          OutlinedTextField(value = vcardPhone, onValueChange = { vcardPhone = it }, label = { Text("Phone") }, modifier = Modifier.fillMaxWidth())
          OutlinedTextField(value = vcardEmail, onValueChange = { vcardEmail = it }, label = { Text("Email") }, modifier = Modifier.fillMaxWidth())
          OutlinedTextField(value = vcardOrg, onValueChange = { vcardOrg = it }, label = { Text("Organization") }, modifier = Modifier.fillMaxWidth())
        }
        QrMode.WIFI -> Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          OutlinedTextField(value = wifiSsid, onValueChange = { wifiSsid = it }, label = { Text("SSID") }, modifier = Modifier.fillMaxWidth())
          OutlinedTextField(value = wifiPass, onValueChange = { wifiPass = it }, label = { Text("Password") }, modifier = Modifier.fillMaxWidth())
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("WPA", "WEP", "nopass").forEach { sec ->
              FilterChip(selected = wifiSec == sec, onClick = { wifiSec = sec }, label = { Text(sec) })
            }
          }
          Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Hidden SSID")
            Switch(checked = wifiHidden, onCheckedChange = { wifiHidden = it })
          }
        }
        QrMode.EMAIL -> Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          OutlinedTextField(value = emailTo, onValueChange = { emailTo = it }, label = { Text("Recipient") }, modifier = Modifier.fillMaxWidth())
          OutlinedTextField(value = emailSubj, onValueChange = { emailSubj = it }, label = { Text("Subject") }, modifier = Modifier.fillMaxWidth())
          OutlinedTextField(value = emailBody, onValueChange = { emailBody = it }, label = { Text("Body") }, modifier = Modifier.fillMaxWidth())
        }
        QrMode.PHONE_SMS -> Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("SMS Mode (vs Call)")
            Switch(checked = isSms, onCheckedChange = { isSms = it })
          }
          OutlinedTextField(value = phoneNum, onValueChange = { phoneNum = it }, label = { Text("Phone Number") }, modifier = Modifier.fillMaxWidth())
          if (isSms) OutlinedTextField(value = smsMsg, onValueChange = { smsMsg = it }, label = { Text("Message") }, modifier = Modifier.fillMaxWidth())
        }
        QrMode.LOCATION -> Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          OutlinedTextField(value = geoLat, onValueChange = { geoLat = it }, label = { Text("Latitude") }, modifier = Modifier.fillMaxWidth())
          OutlinedTextField(value = geoLon, onValueChange = { geoLon = it }, label = { Text("Longitude") }, modifier = Modifier.fillMaxWidth())
          OutlinedTextField(value = geoLabel, onValueChange = { geoLabel = it }, label = { Text("Place Label") }, modifier = Modifier.fillMaxWidth())
        }
        QrMode.CALENDAR -> Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          OutlinedTextField(value = calTitle, onValueChange = { calTitle = it }, label = { Text("Event Summary") }, modifier = Modifier.fillMaxWidth())
          OutlinedTextField(value = calStart, onValueChange = { calStart = it }, label = { Text("Start (YYYYMMDDTHHMMSSZ)") }, modifier = Modifier.fillMaxWidth())
          OutlinedTextField(value = calEnd, onValueChange = { calEnd = it }, label = { Text("End (YYYYMMDDTHHMMSSZ)") }, modifier = Modifier.fillMaxWidth())
          OutlinedTextField(value = calLoc, onValueChange = { calLoc = it }, label = { Text("Location") }, modifier = Modifier.fillMaxWidth())
        }
        QrMode.IMAGE -> Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Text("QR codes hold up to ~2.9 KB. Pick an image for a tiny micro-thumbnail data URI or paste an image URL.", style = MaterialTheme.typography.bodySmall)
          OmniOutlinedButton(onClick = { imagePicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }) {
            Text("Pick Image (Auto Micro-Thumbnail)")
          }
          OutlinedTextField(value = imageUriPayload, onValueChange = { imageUriPayload = it }, label = { Text("Image URL or Data URI (${imageUriPayload.toByteArray().size} B)") }, modifier = Modifier.fillMaxWidth())
        }
      }
    }

    OmniCard {
      OmniSectionHeader("QR Options")
      Spacer(Modifier.height(6.dp))
      FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        QrEcLevel.entries.forEach { lvl ->
          FilterChip(selected = ecLevel == lvl, onClick = { ecLevel = lvl }, label = { Text(lvl.label) })
        }
      }
      Text("Size: ${sizePx.toInt()} px")
      Slider(value = sizePx, onValueChange = { sizePx = it }, valueRange = 256f..1024f)
      Text("Quiet Margin: ${margin.toInt()} modules")
      Slider(value = margin, onValueChange = { margin = it }, valueRange = 0f..6f, steps = 5)
      Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text("Classic Black Modules (vs Navy Blue)")
        Switch(checked = darkForeground, onCheckedChange = { darkForeground = it })
      }
    }

    qrResult.onSuccess { bmp ->
      OmniCard {
        Box(
          modifier = Modifier.fillMaxWidth().background(Color.White).padding(12.dp),
          contentAlignment = Alignment.Center,
        ) {
          Image(
            bitmap = bmp.asImageBitmap(),
            contentDescription = "Generated QR Code",
            modifier = Modifier.size(220.dp),
            contentScale = ContentScale.Fit,
          )
        }
        Spacer(Modifier.height(8.dp))
        OmniBannerCard(
          title = if (verifiedText != null) "Self-Check Passed" else "Readability Check Unavailable",
          message = if (verifiedText != null) "ZXing decoded payload cleanly (${verifiedText.length} chars)." else "Could not verify decoded payload automatically.",
          kind = if (verifiedText != null) OmniBannerKind.SUCCESS else OmniBannerKind.WARNING,
        )
        Spacer(Modifier.height(8.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          OmniButton(
            onClick = {
              val bytes = ImageProcessingEngine.compressBitmap(bmp, ImageOutputFormat.PNG, 100)
              ImageProcessingEngine.saveBytesToDownloadsOrPictures(
                context,
                bytes,
                "omnikit_qr_${System.currentTimeMillis()}.png",
                "image/png",
                isImage = true,
              ).onSuccess {
                Toast.makeText(context, "Saved QR PNG to Pictures/OmniKit", Toast.LENGTH_SHORT).show()
              }.onFailure {
                Toast.makeText(context, "Save failed: ${it.message}", Toast.LENGTH_SHORT).show()
              }
            },
            modifier = Modifier.weight(1f).testTag("qr_save_png"),
          ) { Text("Save PNG") }
          OmniOutlinedButton(
            onClick = {
              runCatching {
                val bytes = ImageProcessingEngine.compressBitmap(bmp, ImageOutputFormat.PNG, 100)
                val outFile = File(context.cacheDir, "shared_qr.png")
                FileOutputStream(outFile).use { it.write(bytes) }
                val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", outFile)
                val share = Intent(Intent.ACTION_SEND).apply {
                  type = "image/png"
                  putExtra(Intent.EXTRA_STREAM, uri)
                  addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                context.startActivity(Intent.createChooser(share, "Share QR Code"))
              }
            },
            modifier = Modifier.weight(1f),
          ) { Text("Share") }
        }
      }
    }.onFailure { err ->
      OmniCard { Text("Cannot generate QR: ${err.message}", color = MaterialTheme.colorScheme.error) }
    }
  }
}

@kotlin.OptIn(ExperimentalLayoutApi::class)
@Composable
fun BarcodeGeneratorScreen() {
  val context = LocalContext.current
  var format by remember { mutableStateOf(SupportedBarcodeFormat.CODE_128) }
  var payload by remember { mutableStateOf("OMNIKIT-2026") }

  val result = remember(format, payload) {
    QrBarcodeEngine.generateBarcodeBitmap(payload, format)
  }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .verticalScroll(rememberScrollState())
      .padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    OmniCard {
      OmniSectionHeader("Barcode Format")
      Spacer(Modifier.height(6.dp))
      FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        SupportedBarcodeFormat.entries.forEach { f ->
          FilterChip(
            selected = format == f,
            onClick = {
              format = f
              payload = when (f) {
                SupportedBarcodeFormat.EAN_13 -> "4006381333931"
                SupportedBarcodeFormat.EAN_8 -> "96385074"
                SupportedBarcodeFormat.UPC_A -> "036000291452"
                SupportedBarcodeFormat.ITF -> "1234567890"
                else -> "OMNIKIT-2026"
              }
            },
            label = { Text(f.label) },
          )
        }
      }
      Spacer(Modifier.height(8.dp))
      Text("Hint: ${format.hint}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
      Spacer(Modifier.height(6.dp))
      OutlinedTextField(value = payload, onValueChange = { payload = it }, label = { Text("Barcode Data") }, modifier = Modifier.fillMaxWidth())
    }

    result.onSuccess { bmp ->
      OmniCard {
        Box(
          modifier = Modifier.fillMaxWidth().background(Color.White).padding(12.dp),
          contentAlignment = Alignment.Center,
        ) {
          Image(bitmap = bmp.asImageBitmap(), contentDescription = "Generated Barcode", modifier = Modifier.fillMaxWidth().height(150.dp), contentScale = ContentScale.Fit)
        }
        Spacer(Modifier.height(8.dp))
        OmniButton(
          onClick = {
            val bytes = ImageProcessingEngine.compressBitmap(bmp, ImageOutputFormat.PNG, 100)
            ImageProcessingEngine.saveBytesToDownloadsOrPictures(context, bytes, "barcode_${format.name}.png", "image/png", true)
              .onSuccess { Toast.makeText(context, "Saved Barcode PNG", Toast.LENGTH_SHORT).show() }
          },
          modifier = Modifier.fillMaxWidth(),
        ) { Text("Save PNG") }
      }
    }.onFailure { err ->
      OmniCard { Text("Invalid data for ${format.label}: ${err.message}", color = MaterialTheme.colorScheme.error) }
    }
  }
}

@OptIn(ExperimentalGetImage::class)
@Composable
fun QrBarcodeScannerScreen() {
  val context = LocalContext.current
  val lifecycleOwner = LocalLifecycleOwner.current
  val scope = rememberCoroutineScope()

  var hasCameraPermission by remember {
    mutableStateOf(
      ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED,
    )
  }
  var cameraActive by remember { mutableStateOf(hasCameraPermission) }
  var scannedResult by remember { mutableStateOf<String?>(null) }
  var scanSource by remember { mutableStateOf("") }

  val permLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { ok ->
    hasCameraPermission = ok
    cameraActive = ok
  }

  val photoLauncher = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
    if (uri != null) {
      scope.launch(Dispatchers.IO) {
        val bmp = ImageProcessingEngine.decodeSampledBitmap(context.contentResolver, uri, maxDim = 1600)
        val decoded = if (bmp != null) {
          runCatching {
            val pixels = IntArray(bmp.width * bmp.height)
            bmp.getPixels(pixels, 0, bmp.width, 0, 0, bmp.width, bmp.height)
            val source = RGBLuminanceSource(bmp.width, bmp.height, pixels)
            MultiFormatReader().decode(BinaryBitmap(HybridBinarizer(source))).text
          }.getOrNull()
        } else null
        withContext(Dispatchers.Main) {
          if (decoded != null) {
            scannedResult = decoded
            scanSource = "Decoded from Photo Picker image"
          } else {
            Toast.makeText(context, "No QR/barcode found in image", Toast.LENGTH_SHORT).show()
          }
        }
      }
    }
  }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .verticalScroll(rememberScrollState())
      .padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    OmniCard {
      OmniSectionHeader("Live Camera Scanner & Image Fallback")
      Spacer(Modifier.height(8.dp))
      Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OmniButton(
          onClick = {
            if (hasCameraPermission) cameraActive = !cameraActive
            else permLauncher.launch(Manifest.permission.CAMERA)
          },
          modifier = Modifier.weight(1f),
        ) { Text(if (cameraActive) "Pause Camera" else if (hasCameraPermission) "Start Camera" else "Grant Camera") }
        OmniOutlinedButton(
          onClick = { photoLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
          modifier = Modifier.weight(1f),
        ) { Text("Scan Photo") }
      }
    }

    if (cameraActive && hasCameraPermission) {
      val executor = remember { Executors.newSingleThreadExecutor() }
      val scanner = remember { BarcodeScanning.getClient() }
      DisposableEffect(Unit) {
        onDispose {
          executor.shutdown()
          scanner.close()
        }
      }
      OmniCard(padding = 6.dp) {
        AndroidView(
          factory = { ctx ->
            val previewView = PreviewView(ctx)
            val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)
            cameraProviderFuture.addListener({
              runCatching {
                val provider = cameraProviderFuture.get()
                val preview = Preview.Builder().build().also { it.surfaceProvider = previewView.surfaceProvider }
                val analysis = ImageAnalysis.Builder()
                  .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                  .build()
                  .also { ia ->
                    ia.setAnalyzer(executor) { imageProxy ->
                      val mediaImage = imageProxy.image
                      if (mediaImage != null) {
                        val img = InputImage.fromMediaImage(mediaImage, imageProxy.imageInfo.rotationDegrees)
                        scanner.process(img)
                          .addOnSuccessListener { barcodes ->
                            barcodes.firstOrNull()?.rawValue?.let { value ->
                              scannedResult = value
                              scanSource = "Scanned live via CameraX + ML Kit"
                            }
                          }
                          .addOnCompleteListener { imageProxy.close() }
                      } else {
                        imageProxy.close()
                      }
                    }
                  }
                provider.unbindAll()
                provider.bindToLifecycle(lifecycleOwner, CameraSelector.DEFAULT_BACK_CAMERA, preview, analysis)
              }
            }, ContextCompat.getMainExecutor(ctx))
            previewView
          },
          modifier = Modifier.fillMaxWidth().height(280.dp),
        )
      }
    }

    if (!hasCameraPermission && !cameraActive && scannedResult == null) {
      OmniEmptyState(
        icon = Icons.Default.QrCodeScanner,
        title = "Scan Any QR or Barcode",
        subtitle = "Grant Camera permission for live scanning or use Scan Photo to decode any code offline from your gallery.",
        actionLabel = "Grant Camera",
        onAction = { permLauncher.launch(Manifest.permission.CAMERA) },
      )
    }

    scannedResult?.let { result ->
      OmniBannerCard(
        title = "Code Decoded",
        message = scanSource,
        kind = OmniBannerKind.SUCCESS,
      )
      OmniCard {
        OmniCopyRow("Decoded Content", result, isMonospace = true)
      }
    }
  }
}

private data class BatchFileHashResult(
  val fileName: String,
  val sizeBytes: Long,
  val digest: String?,
  val error: String? = null,
)

@kotlin.OptIn(ExperimentalLayoutApi::class)
@Composable
fun HashChecksumScreen() {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()

  var algo by remember { mutableStateOf(HashAlgorithm.SHA256) }
  var textInput by remember { mutableStateOf("OmniKit") }
  var expectedHash by remember { mutableStateOf("") }
  var fileName by remember { mutableStateOf<String?>(null) }
  var fileHash by remember { mutableStateOf<String?>(null) }

  var batchRunning by remember { mutableStateOf(false) }
  var batchCancelRequested by remember { mutableStateOf(false) }
  var batchProgress by remember { mutableIntStateOf(0) }
  var batchTotal by remember { mutableIntStateOf(0) }
  var batchResults by remember { mutableStateOf<List<BatchFileHashResult>>(emptyList()) }
  var batchAlgoUsed by remember { mutableStateOf(HashAlgorithm.SHA256) }

  val textHash = remember(textInput, algo) {
    SecurityHashEngine.hashText(textInput, algo)
  }

  val filePicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
    if (uri != null) {
      scope.launch(Dispatchers.IO) {
        var name = "Selected File"
        context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
          if (c.moveToFirst()) name = c.getString(0) ?: name
        }
        val digest = context.contentResolver.openInputStream(uri)?.use { stream ->
          SecurityHashEngine.hashStream(stream, algo)
        }
        withContext(Dispatchers.Main) {
          fileName = name
          fileHash = digest
        }
      }
    }
  }

  val batchPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenMultipleDocuments()) { uris ->
    if (uris.isNotEmpty()) {
      batchRunning = true
      batchCancelRequested = false
      batchProgress = 0
      batchTotal = uris.size
      batchResults = emptyList()
      val selectedAlgo = algo
      batchAlgoUsed = selectedAlgo
      scope.launch(Dispatchers.IO) {
        val acc = mutableListOf<BatchFileHashResult>()
        for ((idx, uri) in uris.withIndex()) {
          if (batchCancelRequested) break
          var name = "File ${idx + 1}"
          var size = 0L
          context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE), null, null, null)?.use { c ->
            if (c.moveToFirst()) {
              name = c.getString(0) ?: name
              size = c.getLong(1)
            }
          }
          val item = runCatching {
            val digest = context.contentResolver.openInputStream(uri)?.use { stream ->
              SecurityHashEngine.hashStream(stream, selectedAlgo)
            } ?: error("Cannot open file stream")
            BatchFileHashResult(name, size, digest, null)
          }.getOrElse { err ->
            BatchFileHashResult(name, size, null, err.message ?: "Read failed")
          }
          acc += item
          withContext(Dispatchers.Main) {
            batchProgress = idx + 1
            batchResults = acc.toList()
          }
        }
        withContext(Dispatchers.Main) {
          batchRunning = false
        }
      }
    }
  }

  val reportText = remember(batchResults, batchAlgoUsed, expectedHash) {
    buildString {
      appendLine("OmniKit Batch Checksum Report (${batchAlgoUsed.title})")
      batchResults.forEach { r ->
        if (r.digest != null) {
          val matchSuffix = if (expectedHash.isNotBlank()) {
            if (SecurityHashEngine.verifyChecksum(r.digest, expectedHash)) " [MATCH]" else " [MISMATCH]"
          } else ""
          appendLine("${r.digest}  ${r.fileName} (${r.sizeBytes} bytes)$matchSuffix")
        } else {
          appendLine("ERROR  ${r.fileName}: ${r.error}")
        }
      }
    }.trimEnd()
  }

  val exportReport = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/plain")) { uri ->
    if (uri != null) {
      runCatching {
        context.contentResolver.openOutputStream(uri)?.use { out ->
          out.write(reportText.toByteArray(Charsets.UTF_8))
        } ?: error("Unable to open output stream")
      }.onSuccess {
        Toast.makeText(context, "Exported checksum report", Toast.LENGTH_SHORT).show()
      }.onFailure { err ->
        Toast.makeText(context, "Export failed: ${err.message}", Toast.LENGTH_SHORT).show()
      }
    }
  }

  val activeDigest = fileHash ?: textHash
  val verifyResult = if (expectedHash.isNotBlank()) SecurityHashEngine.verifyChecksum(activeDigest, expectedHash) else null

  Column(
    modifier = Modifier
      .fillMaxSize()
      .verticalScroll(rememberScrollState())
      .padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    OmniCard {
      OmniSectionHeader("Hash Algorithm")
      Spacer(Modifier.height(6.dp))
      FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        HashAlgorithm.entries.forEach { a ->
          FilterChip(selected = algo == a, onClick = { algo = a; fileHash = null }, label = { Text(a.title) })
        }
      }
      if (algo.isLegacyWarning) {
        Spacer(Modifier.height(8.dp))
        OmniBannerCard(
          title = "Legacy Algorithm Notice",
          message = "${algo.title} is cryptographically broken for collision resistance. Use SHA-256 or SHA-512 for security.",
          kind = OmniBannerKind.WARNING,
        )
      }
    }

    OmniCard {
      OutlinedTextField(
        value = textInput,
        onValueChange = { textInput = it; fileHash = null; fileName = null },
        label = { Text("Text to Hash") },
        minLines = 2,
        modifier = Modifier.fillMaxWidth().testTag("hash_text_input"),
      )
      Spacer(Modifier.height(8.dp))
      Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OmniOutlinedButton(onClick = { filePicker.launch(arrayOf("*/*")) }, modifier = Modifier.weight(1f)) {
          Text("Pick Single File")
        }
        OmniOutlinedButton(
          enabled = !batchRunning,
          onClick = { batchPicker.launch(arrayOf("*/*")) },
          modifier = Modifier.weight(1f),
        ) {
          Text("Batch Multi-File")
        }
      }
      if (fileName != null) {
        Spacer(Modifier.height(4.dp))
        Text("Hashing file: $fileName", style = OmniTextStyles.tabularBody(MaterialTheme.typography.bodySmall), color = MaterialTheme.colorScheme.primary)
      }
    }

    OmniCard {
      OmniCopyRow(
        label = "${algo.title} Digest",
        value = activeDigest,
        isMonospace = true,
        onShare = { shareTextContent(context, "${algo.title} Checksum", "${fileName ?: "Text"}: $activeDigest") },
      )
      Spacer(Modifier.height(8.dp))
      OutlinedTextField(
        value = expectedHash,
        onValueChange = { expectedHash = it },
        label = { Text("Verify Against Expected Checksum") },
        modifier = Modifier.fillMaxWidth(),
      )
    }
    if (verifyResult != null) {
      OmniBannerCard(
        title = if (verifyResult) "Checksum Match" else "Checksum Mismatch",
        message = if (verifyResult) "Computed ${algo.title} digest matches the expected checksum." else "Digest does not match expected checksum.",
        kind = if (verifyResult) OmniBannerKind.SUCCESS else OmniBannerKind.ERROR,
      )
    }

    if (batchRunning || batchResults.isNotEmpty()) {
      OmniCard {
        OmniSectionHeader(
          title = "Batch File Hashes (${batchAlgoUsed.title})",
          subtitle = if (batchRunning) "Hashing $batchProgress / $batchTotal…" else "${batchResults.size} file(s) hashed",
          action = if (batchRunning) {
            { TextButton(onClick = { batchCancelRequested = true }) { Text("Cancel") } }
          } else null,
        )
        if (batchRunning && batchTotal > 0) {
          Spacer(Modifier.height(6.dp))
          LinearProgressIndicator(progress = { (batchProgress.toFloat() / batchTotal).coerceIn(0f, 1f) }, modifier = Modifier.fillMaxWidth())
        }
        if (batchResults.isNotEmpty()) {
          Spacer(Modifier.height(8.dp))
          batchResults.forEach { res ->
            if (res.digest != null) {
              val statusLabel = if (expectedHash.isNotBlank()) {
                if (SecurityHashEngine.verifyChecksum(res.digest, expectedHash)) " • MATCH" else " • MISMATCH"
              } else ""
              OmniCopyRow("${res.fileName} (${res.sizeBytes / 1024} KB)$statusLabel", res.digest, isMonospace = true)
            } else {
              OmniBannerCard(title = res.fileName, message = res.error ?: "Failed to hash file", kind = OmniBannerKind.ERROR)
            }
            Spacer(Modifier.height(6.dp))
          }
          Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OmniOutlinedButton(onClick = { copyToClipboard(context, "Checksum Report", reportText) }, modifier = Modifier.weight(1f)) { Text("Copy") }
            OmniOutlinedButton(onClick = { shareTextContent(context, "Checksum Report", reportText) }, modifier = Modifier.weight(1f)) { Text("Share") }
            OmniOutlinedButton(onClick = { exportReport.launch("checksums_${batchAlgoUsed.name.lowercase()}.txt") }, modifier = Modifier.weight(1f)) { Text("Export TXT") }
          }
        }
      }
    }
  }
}
