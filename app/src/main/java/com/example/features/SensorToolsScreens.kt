package com.example.features

import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.app.ActivityManager
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Paint
import android.graphics.Typeface
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaCodecList
import android.media.MediaRecorder
import android.os.BatteryManager
import android.os.Build
import android.os.Environment
import android.os.StatFs
import android.view.WindowManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.design.LocalSemanticColors
import com.example.core.design.MotionPreset
import com.example.core.design.OmniBannerCard
import com.example.core.design.OmniBannerKind
import com.example.core.design.OmniButton
import com.example.core.design.OmniCard
import com.example.core.design.OmniCopyRow
import com.example.core.design.OmniOutlinedButton
import com.example.core.design.OmniSectionHeader
import com.example.core.design.OmniSegmentedControl
import com.example.core.design.OmniTextStyles
import com.example.core.design.rememberOmniMotion
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.log10
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

@Composable
fun DigitalCompassScreen() {
  val context = LocalContext.current
  val motion = rememberOmniMotion()
  val sensorManager = remember { context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager }
  val accel = remember { sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER) }
  val mag = remember { sensorManager?.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD) }
  val available = accel != null && mag != null

  var azimuthDeg by remember { mutableFloatStateOf(0f) }
  var unwrappedAngle by remember { mutableFloatStateOf(0f) }
  var accuracyLabel by remember { mutableStateOf("Initializing") }

  LaunchedEffect(azimuthDeg) {
    val target = -azimuthDeg
    val delta = ((target - unwrappedAngle) % 360f + 540f) % 360f - 180f
    unwrappedAngle += delta
  }

  DisposableEffect(sensorManager, available) {
    if (!available || sensorManager == null) return@DisposableEffect onDispose {}
    val gravity = FloatArray(3)
    val geomagnetic = FloatArray(3)
    val rMat = FloatArray(9)
    val orientation = FloatArray(3)
    var hasG = false
    var hasM = false
    val alpha = 0.15f

    val listener = object : SensorEventListener {
      override fun onSensorChanged(event: SensorEvent) {
        if (event.sensor.type == Sensor.TYPE_ACCELEROMETER) {
          for (i in 0..2) gravity[i] = alpha * event.values[i] + (1f - alpha) * gravity[i]
          hasG = true
        } else if (event.sensor.type == Sensor.TYPE_MAGNETIC_FIELD) {
          for (i in 0..2) geomagnetic[i] = alpha * event.values[i] + (1f - alpha) * geomagnetic[i]
          hasM = true
        }
        if (hasG && hasM && SensorManager.getRotationMatrix(rMat, null, gravity, geomagnetic)) {
          SensorManager.getOrientation(rMat, orientation)
          val deg = ((Math.toDegrees(orientation[0].toDouble()) + 360.0) % 360.0).toFloat()
          azimuthDeg = deg
        }
      }

      override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
        accuracyLabel = when (accuracy) {
          SensorManager.SENSOR_STATUS_ACCURACY_HIGH -> "High"
          SensorManager.SENSOR_STATUS_ACCURACY_MEDIUM -> "Medium"
          SensorManager.SENSOR_STATUS_ACCURACY_LOW -> "Low — Move phone in a figure-8"
          else -> "Unreliable — Calibrate in a figure-8"
        }
      }
    }
    sensorManager.registerListener(listener, accel, SensorManager.SENSOR_DELAY_UI)
    sensorManager.registerListener(listener, mag, SensorManager.SENSOR_DELAY_UI)
    onDispose { sensorManager.unregisterListener(listener) }
  }

  val animatedAngle by animateFloatAsState(
    targetValue = unwrappedAngle,
    animationSpec = motion.tweenSpec(MotionPreset.QUICK),
    label = "compass",
  )
  val cardinal = remember(azimuthDeg) {
    val dirs = listOf("N", "NE", "E", "SE", "S", "SW", "W", "NW")
    dirs[((azimuthDeg + 22.5f) / 45f).toInt() % 8]
  }
  val cs = MaterialTheme.colorScheme
  val density = LocalDensity.current

  Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
    if (!available) {
      OmniBannerCard(
        title = "Magnetometer or Accelerometer Unavailable",
        message = "This device does not expose both a magnetometer and accelerometer, so a real magnetic compass cannot be computed.",
        kind = OmniBannerKind.ERROR,
      )
    } else {
      OmniCard {
        Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
          Text(
            "${azimuthDeg.roundToInt()}° $cardinal (Magnetic North)",
            style = OmniTextStyles.tabularDisplay(MaterialTheme.typography.headlineSmall),
            fontWeight = FontWeight.Bold,
            color = cs.primary,
          )
          Text("Sensor Accuracy: $accuracyLabel", style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
          Spacer(Modifier.height(16.dp))
          val textPx = with(density) { 14.dp.toPx() }
          val labelPaint = remember(cs.onSurface, cs.error, textPx) {
            Paint().apply {
              textAlign = Paint.Align.CENTER
              textSize = textPx
              typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
              isAntiAlias = true
            }
          }
          Canvas(modifier = Modifier.size(260.dp)) {
            val r = size.minDimension / 2f
            drawCircle(cs.outline, radius = r - 4.dp.toPx(), style = Stroke(3.dp.toPx()))
            // Fixed lubber triangle at top
            drawLine(cs.primary, start = Offset(center.x, 0f), end = Offset(center.x, 14.dp.toPx()), strokeWidth = 4.dp.toPx(), cap = StrokeCap.Round)
            rotate(animatedAngle) {
              for (deg in 0 until 360 step 15) {
                val rad = Math.toRadians(deg.toDouble() - 90.0)
                val inner = if (deg % 90 == 0) r * 0.72f else if (deg % 45 == 0) r * 0.80f else r * 0.88f
                val outer = r * 0.94f
                drawLine(
                  color = if (deg == 0) Color.Red else cs.onSurface,
                  start = Offset(center.x + (inner * cos(rad)).toFloat(), center.y + (inner * sin(rad)).toFloat()),
                  end = Offset(center.x + (outer * cos(rad)).toFloat(), center.y + (outer * sin(rad)).toFloat()),
                  strokeWidth = if (deg % 90 == 0) 4.dp.toPx() else 2.dp.toPx(),
                )
              }
              listOf(0 to "N", 90 to "E", 180 to "S", 270 to "W").forEach { (deg, lbl) ->
                val rad = Math.toRadians(deg.toDouble() - 90.0)
                val lr = r * 0.57f
                val lx = center.x + (lr * cos(rad)).toFloat()
                val ly = center.y + (lr * sin(rad)).toFloat() + textPx * 0.35f
                labelPaint.color = if (lbl == "N") Color.Red.toArgb() else cs.onSurface.toArgb()
                drawContext.canvas.nativeCanvas.drawText(lbl, lx, ly, labelPaint)
              }
              drawLine(Color.Red, start = center, end = Offset(center.x, center.y - r * 0.42f), strokeWidth = 6.dp.toPx(), cap = StrokeCap.Round)
              drawLine(cs.onSurfaceVariant, start = center, end = Offset(center.x, center.y + r * 0.42f), strokeWidth = 4.dp.toPx(), cap = StrokeCap.Round)
            }
          }
          Spacer(Modifier.height(10.dp))
          Text("Note: Displays Magnetic North. True North requires regional magnetic declination.", style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
        }
      }
    }
  }
}

@Composable
fun BubbleLevelScreen() {
  val context = LocalContext.current
  val sensorManager = remember { context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager }
  val accel = remember { sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER) }

  var rawPitch by remember { mutableFloatStateOf(0f) }
  var rawRoll by remember { mutableFloatStateOf(0f) }
  var offsetPitch by remember { mutableFloatStateOf(0f) }
  var offsetRoll by remember { mutableFloatStateOf(0f) }

  DisposableEffect(sensorManager, accel) {
    if (sensorManager == null || accel == null) return@DisposableEffect onDispose {}
    val smooth = FloatArray(3)
    val alpha = 0.14f
    val listener = object : SensorEventListener {
      override fun onSensorChanged(e: SensorEvent) {
        for (i in 0..2) smooth[i] = alpha * e.values[i] + (1f - alpha) * smooth[i]
        val x = smooth[0]; val y = smooth[1]; val z = smooth[2]
        rawRoll = Math.toDegrees(atan2(x.toDouble(), sqrt((y * y + z * z).toDouble()))).toFloat()
        rawPitch = Math.toDegrees(atan2(y.toDouble(), sqrt((x * x + z * z).toDouble()))).toFloat()
      }
      override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
    }
    sensorManager.registerListener(listener, accel, SensorManager.SENSOR_DELAY_GAME)
    onDispose { sensorManager.unregisterListener(listener) }
  }

  val pitch = rawPitch - offsetPitch
  val roll = rawRoll - offsetRoll
  val isLevel = kotlin.math.abs(pitch) < 1.0f && kotlin.math.abs(roll) < 1.0f
  val cs = MaterialTheme.colorScheme
  val sem = LocalSemanticColors.current

  Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
    if (accel == null) {
      OmniBannerCard(
        title = "Accelerometer Unavailable",
        message = "This device does not expose an accelerometer sensor for tilt calculation.",
        kind = OmniBannerKind.ERROR,
      )
    } else {
      OmniCard(accentColor = if (isLevel) sem.success else null) {
        Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
          Text(
            if (isLevel) "LEVEL" else "Tilt: X ${"%.1f".format(roll)}° • Y ${"%.1f".format(pitch)}°",
            style = OmniTextStyles.tabularTitle(MaterialTheme.typography.headlineSmall),
            fontWeight = FontWeight.Bold,
            color = if (isLevel) sem.success else cs.primary,
          )
          Spacer(Modifier.height(14.dp))
          Canvas(modifier = Modifier.size(220.dp)) {
            val r = size.minDimension / 2f
            drawCircle(cs.surfaceVariant, radius = r)
            if (isLevel) {
              drawCircle(sem.success.copy(alpha = 0.16f), radius = r * 0.45f)
            }
            drawCircle(if (isLevel) sem.success else cs.outline, radius = r, style = Stroke(3.dp.toPx()))
            drawCircle((if (isLevel) sem.success else cs.outline).copy(alpha = 0.6f), radius = r * 0.25f, style = Stroke(2.dp.toPx()))
            val bx = center.x + (roll / 45f).coerceIn(-1f, 1f) * (r * 0.78f)
            val by = center.y - (pitch / 45f).coerceIn(-1f, 1f) * (r * 0.78f)
            drawCircle(if (isLevel) sem.success else cs.primary, radius = 18.dp.toPx(), center = Offset(bx, by))
          }
          Spacer(Modifier.height(12.dp))
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OmniButton(onClick = { offsetPitch = rawPitch; offsetRoll = rawRoll }) { Text("Zero / Calibrate") }
            OmniOutlinedButton(onClick = { offsetPitch = 0f; offsetRoll = 0f }) { Text("Reset Zero") }
          }
        }
      }
    }
  }
}

@SuppressLint("MissingPermission")
@Composable
fun SoundLevelScreen() {
  val context = LocalContext.current
  var hasPermission by remember {
    mutableStateOf(ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED)
  }
  val permLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
    hasPermission = granted
  }

  var isMeasuring by remember { mutableStateOf(false) }
  var currentDb by remember { mutableFloatStateOf(0f) }
  var minDb by remember { mutableFloatStateOf(120f) }
  var maxDb by remember { mutableFloatStateOf(0f) }
  var samples by remember { mutableStateOf<List<Float>>(emptyList()) }
  var elapsedSec by remember { mutableIntStateOf(0) }

  DisposableEffect(isMeasuring, hasPermission) {
    if (!isMeasuring || !hasPermission) return@DisposableEffect onDispose {}
    val rate = 16000
    val minBuf = AudioRecord.getMinBufferSize(rate, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT).coerceAtLeast(1024)
    val recorder = runCatching {
      AudioRecord(MediaRecorder.AudioSource.MIC, rate, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT, minBuf)
    }.getOrNull()
    if (recorder == null || recorder.state != AudioRecord.STATE_INITIALIZED) {
      isMeasuring = false
      return@DisposableEffect onDispose {}
    }

    var running = true
    val thread = Thread {
      val buf = ShortArray(minBuf / 2)
      recorder.startRecording()
      val startMs = System.currentTimeMillis()
      while (running) {
        val read = recorder.read(buf, 0, buf.size)
        if (read > 0) {
          var sumSq = 0.0
          for (i in 0 until read) sumSq += buf[i].toDouble() * buf[i].toDouble()
          val rms = sqrt(sumSq / read).coerceAtLeast(1.0)
          val db = (20.0 * log10(rms / 32767.0) + 95.0).toFloat().coerceIn(20f, 120f)
          currentDb = db
          if (db < minDb) minDb = db
          if (db > maxDb) maxDb = db
          samples = (samples + db).takeLast(50)
          elapsedSec = ((System.currentTimeMillis() - startMs) / 1000L).toInt()
        }
        Thread.sleep(120)
      }
      runCatching { recorder.stop(); recorder.release() }
    }
    thread.start()
    onDispose {
      running = false
    }
  }

  val avgDb = if (samples.isEmpty()) 0f else samples.average().toFloat()
  val cs = MaterialTheme.colorScheme
  val sem = LocalSemanticColors.current

  Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
    if (!hasPermission) {
      OmniBannerCard(
        title = "Microphone Permission Needed",
        message = "Microphone access is requested only to measure local ambient volume. Audio is never saved or uploaded.",
        kind = OmniBannerKind.INFO,
        actionLabel = "Grant Microphone Permission",
        onAction = { permLauncher.launch(Manifest.permission.RECORD_AUDIO) },
      )
    } else {
      OmniCard {
        Text(
          "~${currentDb.roundToInt()} dB (Approx.)",
          style = OmniTextStyles.tabularDisplay(MaterialTheme.typography.displaySmall),
          fontWeight = FontWeight.Bold,
          color = if (currentDb > 85f) cs.error else if (currentDb > 70f) sem.warning else cs.primary,
        )
        Text(
          "Duration: ${elapsedSec}s • Min ${if (samples.isEmpty()) 0 else minDb.roundToInt()} • Avg ${avgDb.roundToInt()} • Max ${maxDb.roundToInt()} dB",
          style = OmniTextStyles.tabularBody(MaterialTheme.typography.bodyMedium),
        )
        Spacer(Modifier.height(12.dp))
        Canvas(modifier = Modifier.fillMaxWidth().height(130.dp)) {
          val maxBars = 36
          val shown = samples.takeLast(maxBars)
          if (shown.isNotEmpty()) {
            val barW = (size.width / maxBars) * 0.65f
            val step = size.width / maxBars
            shown.forEachIndexed { idx, v ->
              val frac = ((v - 20f) / 100f).coerceIn(0.06f, 1f)
              val barH = size.height * frac
              val col = when {
                v > 85f -> cs.error
                v > 70f -> sem.warning
                else -> cs.primary
              }
              drawRect(
                color = col.copy(alpha = 0.35f),
                topLeft = Offset(idx * step, size.height - barH),
                size = Size(barW, barH),
              )
            }
          }
          if (samples.size >= 2) {
            val step = size.width / (samples.size - 1)
            samples.forEachIndexed { idx, v ->
              if (idx > 0) {
                val y0 = size.height - ((samples[idx - 1] - 20f) / 100f) * size.height
                val y1 = size.height - ((v - 20f) / 100f) * size.height
                drawLine(cs.primary, Offset((idx - 1) * step, y0), Offset(idx * step, y1), strokeWidth = 3.dp.toPx())
              }
            }
          }
        }
        Spacer(Modifier.height(10.dp))
        OmniButton(onClick = {
          if (!isMeasuring) { minDb = 120f; maxDb = 0f; samples = emptyList(); elapsedSec = 0 }
          isMeasuring = !isMeasuring
        }, modifier = Modifier.fillMaxWidth()) { Text(if (isMeasuring) "Stop Measurement" else "Start Measurement") }
      }
      OmniBannerCard(
        title = "Calibration Disclaimer",
        message = "Smartphone microphones are uncalibrated; readings are approximate unless calibrated with reference equipment.",
        kind = OmniBannerKind.INFO,
      )
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FlashlightScreenLightScreen() {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val cameraManager = remember { context.getSystemService(Context.CAMERA_SERVICE) as? CameraManager }
  val torchInfo = remember(cameraManager) {
    runCatching {
      cameraManager?.cameraIdList?.firstOrNull { id ->
        cameraManager.getCameraCharacteristics(id).get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
      }
    }.getOrNull()
  }
  val maxStrength = remember(cameraManager, torchInfo) {
    if (Build.VERSION.SDK_INT >= 33 && torchInfo != null && cameraManager != null) {
      runCatching { cameraManager.getCameraCharacteristics(torchInfo).get(CameraCharacteristics.FLASH_INFO_STRENGTH_MAXIMUM_LEVEL) ?: 1 }.getOrDefault(1)
    } else 1
  }

  var tab by remember { mutableIntStateOf(0) } // 0=Torch, 1=Screen Light
  var torchOn by remember { mutableStateOf(false) }
  var patternMode by remember { mutableStateOf("Steady") }
  var strength by remember { mutableIntStateOf(maxStrength) }
  var autoOffSec by remember { mutableIntStateOf(0) }
  var screenColor by remember { mutableStateOf(Color.White) }
  var screenBrightness by remember { mutableFloatStateOf(0.9f) }
  var fullScreenActive by remember { mutableStateOf(false) }

  val batteryPct = remember {
    val bm = context.getSystemService(Context.BATTERY_SERVICE) as? BatteryManager
    bm?.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY) ?: -1
  }

  fun setHardwareTorch(on: Boolean) {
    val id = torchInfo ?: return
    runCatching {
      if (on && Build.VERSION.SDK_INT >= 33 && maxStrength > 1) {
        cameraManager?.turnOnTorchWithStrengthLevel(id, strength.coerceIn(1, maxStrength))
      } else {
        cameraManager?.setTorchMode(id, on)
      }
    }
  }

  DisposableEffect(Unit) {
    onDispose {
      setHardwareTorch(false)
      (context as? Activity)?.window?.let { win ->
        val lp = win.attributes
        lp.screenBrightness = WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE
        win.attributes = lp
      }
    }
  }

  LaunchedEffect(torchOn, patternMode, strength, autoOffSec) {
    if (!torchOn || torchInfo == null) {
      setHardwareTorch(false)
      return@LaunchedEffect
    }
    val endAt = if (autoOffSec > 0) System.currentTimeMillis() + autoOffSec * 1000L else Long.MAX_VALUE
    when (patternMode) {
      "Steady" -> {
        setHardwareTorch(true)
        while (isActive && System.currentTimeMillis() < endAt) delay(250)
        torchOn = false
      }
      "Slow Pulse" -> {
        while (isActive && System.currentTimeMillis() < endAt) {
          setHardwareTorch(true); delay(650)
          setHardwareTorch(false); delay(650)
        }
        torchOn = false
      }
      "SOS" -> {
        val pattern = listOf(200L, 200L, 200L, 600L, 600L, 600L, 200L, 200L, 200L)
        while (isActive && System.currentTimeMillis() < endAt) {
          for (dur in pattern) {
            if (!isActive || System.currentTimeMillis() >= endAt) break
            setHardwareTorch(true); delay(dur)
            setHardwareTorch(false); delay(200)
          }
          delay(800)
        }
        torchOn = false
      }
    }
  }

  LaunchedEffect(fullScreenActive, screenBrightness) {
    (context as? Activity)?.window?.let { win ->
      val lp = win.attributes
      lp.screenBrightness = if (fullScreenActive) screenBrightness.coerceIn(0.05f, 1f) else WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE
      win.attributes = lp
    }
  }

  if (fullScreenActive) {
    Box(
      modifier = Modifier.fillMaxSize().background(screenColor).clickable { fullScreenActive = false },
      contentAlignment = Alignment.BottomCenter,
    ) {
      Text("Tap anywhere to exit Screen Light", modifier = Modifier.padding(32.dp), color = if (screenColor == Color.White) Color.Black else Color.White)
    }
    return
  }

  Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
    OmniSegmentedControl(
      options = listOf(0, 1),
      selected = tab,
      onSelect = { tab = it },
      labelFor = { if (it == 0) "Hardware Flashlight" else "Screen Light" },
    )
    if (tab == 0) {
      if (torchInfo == null) {
        OmniBannerCard(
          title = "Flash Hardware Unavailable",
          message = "No camera flash hardware detected on this device. Try the Screen Light tab instead.",
          kind = OmniBannerKind.ERROR,
        )
      } else {
        if (batteryPct in 0..15) {
          OmniBannerCard(
            title = "Low Battery ($batteryPct%)",
            message = "Continuous flashlight use drains remaining battery rapidly.",
            kind = OmniBannerKind.WARNING,
          )
        }
        OmniCard(accentColor = if (torchOn) MaterialTheme.colorScheme.primary else null) {
          OmniButton(onClick = { torchOn = !torchOn }, modifier = Modifier.fillMaxWidth()) {
            Text(if (torchOn) "Turn Flashlight OFF" else "Turn Flashlight ON")
          }
          if (maxStrength > 1) {
            Spacer(Modifier.height(8.dp))
            Text("Brightness Level: $strength / $maxStrength", style = OmniTextStyles.tabularBody(MaterialTheme.typography.bodyMedium))
            Slider(value = strength.toFloat(), onValueChange = { strength = it.roundToInt() }, valueRange = 1f..maxStrength.toFloat())
          }
          Spacer(Modifier.height(8.dp))
          Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf("Steady", "Slow Pulse", "SOS").forEach { m ->
              FilterChip(selected = patternMode == m, onClick = { patternMode = m }, label = { Text(m) })
            }
          }
          Spacer(Modifier.height(6.dp))
          Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf(0 to "No Timer", 30 to "30s", 60 to "1m", 300 to "5m").forEach { (sec, lbl) ->
              FilterChip(selected = autoOffSec == sec, onClick = { autoOffSec = sec }, label = { Text(lbl) })
            }
          }
        }
        if (patternMode != "Steady") {
          OmniBannerCard(
            title = "Photosensitivity Warning",
            message = "Flashing light patterns may affect sensitive individuals.",
            kind = OmniBannerKind.WARNING,
          )
        }
      }
    } else {
      OmniCard {
        OmniSectionHeader("Full-Screen Illumination")
        Spacer(Modifier.height(8.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          listOf("White" to Color.White, "Warm" to Color(0xFFFFD8A8), "Cool" to Color(0xFFD0EBFF), "Red" to Color.Red, "Green" to Color.Green, "Blue" to Color.Blue).forEach { (lbl, col) ->
            FilterChip(selected = screenColor == col, onClick = { screenColor = col }, label = { Text(lbl) })
          }
        }
        Text("Brightness: ${(screenBrightness * 100).roundToInt()}%", style = OmniTextStyles.tabularBody(MaterialTheme.typography.bodyMedium))
        Slider(value = screenBrightness, onValueChange = { screenBrightness = it }, valueRange = 0.1f..1f)
        OmniButton(onClick = { fullScreenActive = true }, modifier = Modifier.fillMaxWidth()) { Text("Launch Full-Screen Light") }
      }
    }
  }
}

@Composable
fun ScreenRulerScreen(vm: MainViewModel) {
  val prefs by vm.prefs.collectAsStateWithLifecycle()
  val dm = LocalContext.current.resources.displayMetrics
  val defaultPpi = (dm.xdpi + dm.ydpi) / 2f
  val activePpi = if (prefs.rulerCalibratedPpi > 0f) prefs.rulerCalibratedPpi else defaultPpi
  val isCalibrated = prefs.rulerCalibratedPpi > 0f

  var useInches by remember { mutableStateOf(false) }
  var calibrating by remember { mutableStateOf(false) }
  var calibSliderPx by remember { mutableFloatStateOf(activePpi * (85.6f / 25.4f)) } // standard 85.6mm card
  val cs = MaterialTheme.colorScheme

  Column(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
    OmniCard {
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text(if (isCalibrated) "Calibrated (${activePpi.roundToInt()} PPI)" else "Approximate (Uncalibrated ~${activePpi.roundToInt()} PPI)", fontWeight = FontWeight.Bold, color = if (isCalibrated) LocalSemanticColors.current.success else LocalSemanticColors.current.warning)
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          FilterChip(selected = !useInches, onClick = { useInches = false }, label = { Text("cm / mm") })
          FilterChip(selected = useInches, onClick = { useInches = true }, label = { Text("Inches") })
        }
      }
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OmniOutlinedButton(onClick = { calibrating = !calibrating }) { Text(if (calibrating) "Cancel Calibration" else "Calibrate w/ Card") }
        if (isCalibrated) {
          OmniOutlinedButton(onClick = { vm.setRulerPpi(0f) }) { Text("Reset") }
        }
      }
      if (calibrating) {
        Spacer(Modifier.height(8.dp))
        Text("Place a standard 85.6 mm (3.37 in) credit/ID card horizontally and match the bar width:")
        Box(modifier = Modifier.width(with(LocalDensity.current) { calibSliderPx.toDp() }).height(24.dp).background(cs.primary))
        Slider(value = calibSliderPx, onValueChange = { calibSliderPx = it }, valueRange = 200f..1400f)
        OmniButton(onClick = {
          val newPpi = calibSliderPx / (85.6f / 25.4f)
          vm.setRulerPpi(newPpi)
          calibrating = false
        }) { Text("Save Calibration") }
      }
    }

    OmniCard(modifier = Modifier.weight(1f)) {
      Canvas(modifier = Modifier.fillMaxSize()) {
        val pxPerMm = activePpi / 25.4f
        val pxPerInch = activePpi
        // Vertical ruler along left edge
        if (!useInches) {
          val totalMm = (size.height / pxPerMm).toInt()
          for (mm in 0..totalMm) {
            val y = mm * pxPerMm
            val len = when {
              mm % 10 == 0 -> 44.dp.toPx()
              mm % 5 == 0 -> 28.dp.toPx()
              else -> 16.dp.toPx()
            }
            drawLine(cs.onSurface, Offset(0f, y), Offset(len, y), strokeWidth = if (mm % 10 == 0) 2.5f else 1.2f)
          }
          val totalHorizMm = (size.width / pxPerMm).toInt()
          for (mm in 0..totalHorizMm) {
            val x = mm * pxPerMm
            val len = if (mm % 10 == 0) 36.dp.toPx() else if (mm % 5 == 0) 22.dp.toPx() else 12.dp.toPx()
            drawLine(cs.primary, Offset(x, 0f), Offset(x, len), strokeWidth = if (mm % 10 == 0) 2.5f else 1.2f)
          }
        } else {
          val sixteenth = pxPerInch / 16f
          val totalSteps = (size.height / sixteenth).toInt()
          for (s in 0..totalSteps) {
            val y = s * sixteenth
            val len = when {
              s % 16 == 0 -> 48.dp.toPx()
              s % 8 == 0 -> 34.dp.toPx()
              s % 4 == 0 -> 24.dp.toPx()
              else -> 14.dp.toPx()
            }
            drawLine(cs.onSurface, Offset(0f, y), Offset(len, y), strokeWidth = if (s % 16 == 0) 2.5f else 1.2f)
          }
        }
      }
    }
  }
}

@Composable
fun DeviceHardwareInfoScreen() {
  val context = LocalContext.current
  var advanced by remember { mutableStateOf(false) }

  val dm = context.resources.displayMetrics
  val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
  val memInfo = ActivityManager.MemoryInfo().also { am?.getMemoryInfo(it) }
  val statFs = StatFs(Environment.getDataDirectory().path)
  val bm = context.getSystemService(Context.BATTERY_SERVICE) as? BatteryManager
  val sm = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
  val sensors = sm?.getSensorList(Sensor.TYPE_ALL).orEmpty()
  val wm = context.getSystemService(Context.WINDOW_SERVICE) as? WindowManager
  @Suppress("DEPRECATION")
  val refreshHz = runCatching {
    if (Build.VERSION.SDK_INT >= 30) context.display?.refreshRate else wm?.defaultDisplay?.refreshRate
  }.getOrNull()

  val camManager = context.getSystemService(Context.CAMERA_SERVICE) as? CameraManager
  val camCount = runCatching { camManager?.cameraIdList?.size ?: 0 }.getOrDefault(0)
  val hasFlash = runCatching {
    camManager?.cameraIdList?.any {
      camManager.getCameraCharacteristics(it).get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
    } ?: false
  }.getOrDefault(false)

  val hasVulkan = context.packageManager.hasSystemFeature(PackageManager.FEATURE_VULKAN_HARDWARE_LEVEL)
  val glVersion = am?.deviceConfigurationInfo?.glEsVersion ?: "Unavailable"
  val codecCount = runCatching { MediaCodecList(MediaCodecList.REGULAR_CODECS).codecInfos.size }.getOrDefault(0)

  Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
    OmniSegmentedControl(
      options = listOf(false, true),
      selected = advanced,
      onSelect = { advanced = it },
      labelFor = { if (it) "Advanced Specs" else "Basic Info" },
    )
    if (!advanced) {
      OmniCard {
        OmniCopyRow("Manufacturer", Build.MANUFACTURER)
        Spacer(Modifier.height(6.dp))
        OmniCopyRow("Model", Build.MODEL)
        Spacer(Modifier.height(6.dp))
        OmniCopyRow("Device / Product", "${Build.DEVICE} (${Build.PRODUCT})")
        Spacer(Modifier.height(6.dp))
        OmniCopyRow("Android Version", "Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})")
        Spacer(Modifier.height(6.dp))
        OmniCopyRow("Screen Resolution", "${dm.widthPixels} × ${dm.heightPixels} px", isMonospace = true)
        Spacer(Modifier.height(6.dp))
        OmniCopyRow("Screen Density", "${dm.densityDpi} dpi (${dm.density}x)", isMonospace = true)
        Spacer(Modifier.height(6.dp))
        OmniCopyRow("Refresh Rate", refreshHz?.let { "${it.roundToInt()} Hz" } ?: "Unavailable", isMonospace = true)
        Spacer(Modifier.height(6.dp))
        OmniCopyRow("RAM (Avail / Total)", "${memInfo.availMem / (1024 * 1024)} MB / ${memInfo.totalMem / (1024 * 1024)} MB", isMonospace = true)
        Spacer(Modifier.height(6.dp))
        OmniCopyRow("Internal Storage", "${statFs.availableBytes / (1024 * 1024 * 1024)} GB free / ${statFs.totalBytes / (1024 * 1024 * 1024)} GB total", isMonospace = true)
        Spacer(Modifier.height(6.dp))
        val cap = bm?.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY) ?: -1
        val charging = bm?.isCharging ?: false
        OmniCopyRow("Battery", if (cap >= 0) "$cap% (${if (charging) "Charging" else "Discharging"})" else "Unavailable")
        Spacer(Modifier.height(6.dp))
        OmniCopyRow("Sensors Available", "${sensors.size} sensors")
      }
    } else {
      OmniCard {
        OmniCopyRow("Supported ABIs", Build.SUPPORTED_ABIS.joinToString(", "), isMonospace = true)
        Spacer(Modifier.height(6.dp))
        OmniCopyRow("Hardware / Board", "${Build.HARDWARE} / ${Build.BOARD}", isMonospace = true)
        Spacer(Modifier.height(6.dp))
        OmniCopyRow("OpenGL ES Version", glVersion, isMonospace = true)
        Spacer(Modifier.height(6.dp))
        OmniCopyRow("Vulkan Feature", if (hasVulkan) "Supported" else "Not Advertised")
        Spacer(Modifier.height(6.dp))
        OmniCopyRow("Cameras / Flash", "$camCount camera(s) • Flash: ${if (hasFlash) "Yes" else "No"}")
        Spacer(Modifier.height(6.dp))
        OmniCopyRow("Media Codecs", "$codecCount codecs registered")
        Spacer(Modifier.height(6.dp))
        OmniCopyRow("Build Fingerprint", Build.DISPLAY, isMonospace = true)
      }
      OmniCard {
        OmniSectionHeader("Detected Hardware Sensors (${sensors.size})")
        sensors.forEach { s ->
          Text("• ${s.name} (${s.vendor})", style = MaterialTheme.typography.bodySmall)
        }
      }
    }
  }
}
