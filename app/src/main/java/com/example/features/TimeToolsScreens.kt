package com.example.features

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.design.LocalResolvedPersonalization
import com.example.core.design.LocalSemanticColors
import com.example.core.design.OmniButton
import com.example.core.design.OmniCard
import com.example.core.design.OmniCopyRow
import com.example.core.design.OmniOutlinedButton
import com.example.core.design.OmniProgressRing
import com.example.core.design.OmniSectionHeader
import com.example.core.design.OmniTextStyles
import com.example.core.design.copyToClipboard
import com.example.core.design.shareFileBytes
import com.example.core.design.shareTextContent
import com.example.domain.MathStatsFinanceEngine
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import org.json.JSONObject
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

private fun formatDurationHms(ms: Long): String {
  val totalSec = (ms.coerceAtLeast(0L) + 999L) / 1000L
  val h = totalSec / 3600
  val m = (totalSec % 3600) / 60
  val s = totalSec % 60
  return if (h > 0) "%02d:%02d:%02d".format(h, m, s) else "%02d:%02d".format(m, s)
}

private fun formatStopwatchMs(ms: Long): String {
  val safe = ms.coerceAtLeast(0L)
  val totalSec = safe / 1000L
  val min = (totalSec / 60) % 60
  val hr = totalSec / 3600
  val sec = totalSec % 60
  val centis = (safe % 1000L) / 10L
  return if (hr > 0) "%02d:%02d:%02d.%02d".format(hr, min, sec, centis)
  else "%02d:%02d.%02d".format(min, sec, centis)
}

@Composable
private fun NotificationPermissionBanner() {
  if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return
  val context = LocalContext.current
  var granted by remember {
    mutableStateOf(
      ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
        PackageManager.PERMISSION_GRANTED,
    )
  }
  val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { ok ->
    granted = ok
  }
  if (!granted) {
    OmniCard {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          "Enable notifications to see timer completion alerts.",
          style = MaterialTheme.typography.bodySmall,
          modifier = Modifier.weight(1f),
        )
        Spacer(Modifier.width(8.dp))
        OmniOutlinedButton(onClick = { launcher.launch(Manifest.permission.POST_NOTIFICATIONS) }) {
          Text("Allow")
        }
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CountdownTimerScreen(vm: MainViewModel) {
  val timers by vm.countdownTimers.collectAsStateWithLifecycle()
  val presets by vm.timerPresets("countdown").collectAsStateWithLifecycle()
  val resolved = LocalResolvedPersonalization.current
  val timerPreset = resolved.toolPresets.timer
  val ringOverride = resolved.componentOverride("countdown_timer", "timer_progress_ring")

  var timerName by remember { mutableStateOf("Tea Steep") }
  var hoursStr by remember { mutableStateOf("0") }
  var minsStr by remember { mutableStateOf("5") }
  var secsStr by remember { mutableStateOf("0") }

  LazyColumn(
    modifier = Modifier.fillMaxSize().padding(resolved.effectiveDensity.screenMarginDp.dp),
    verticalArrangement = Arrangement.spacedBy(resolved.effectiveDensity.sectionGapDp.dp),
  ) {
    item { NotificationPermissionBanner() }

    item {
      OmniCard {
        OmniSectionHeader("Create Countdown Timer")
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
          value = timerName,
          onValueChange = { timerName = it },
          label = { Text("Timer Name") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("countdown_name_input"),
        )
        Spacer(Modifier.height(8.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedTextField(
            value = hoursStr,
            onValueChange = { hoursStr = it.filter(Char::isDigit) },
            label = { Text("Hours") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.weight(1f),
          )
          OutlinedTextField(
            value = minsStr,
            onValueChange = { minsStr = it.filter(Char::isDigit) },
            label = { Text("Mins") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.weight(1f),
          )
          OutlinedTextField(
            value = secsStr,
            onValueChange = { secsStr = it.filter(Char::isDigit) },
            label = { Text("Secs") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.weight(1f),
          )
        }
        Spacer(Modifier.height(10.dp))
        val totalMs = ((hoursStr.toLongOrNull() ?: 0L) * 3600L +
          (minsStr.toLongOrNull() ?: 0L) * 60L +
          (secsStr.toLongOrNull() ?: 0L)) * 1000L
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          OmniButton(
            onClick = {
              if (totalMs > 0L) vm.addCountdownTimer(timerName.ifBlank { "Timer" }, totalMs)
            },
            enabled = totalMs > 0L,
            modifier = Modifier.weight(1f).testTag("add_countdown_button"),
          ) {
            Icon(Icons.Default.Add, contentDescription = null)
            Spacer(Modifier.width(6.dp))
            Text("Add Timer")
          }
          OmniOutlinedButton(
            onClick = {
              if (totalMs > 0L) {
                val payload = JSONObject().put("ms", totalMs).toString()
                vm.saveTimerPreset("countdown", timerName.ifBlank { "Preset" }, payload)
              }
            },
            enabled = totalMs > 0L,
          ) { Text("Save Preset") }
        }
      }
    }

    if (presets.isNotEmpty()) {
      item {
        OmniCard {
          OmniSectionHeader("Saved Presets")
          Spacer(Modifier.height(6.dp))
          FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            presets.forEach { preset ->
              val ms = runCatching { JSONObject(preset.payloadJson).optLong("ms", 60_000L) }.getOrDefault(60_000L)
              FilterChip(
                selected = false,
                onClick = { vm.addCountdownTimer(preset.name, ms) },
                label = { Text("${preset.name} (${formatDurationHms(ms)})") },
                trailingIcon = {
                  IconButton(onClick = { vm.deleteTimerPreset(preset.id) }) {
                    Icon(Icons.Default.Delete, contentDescription = "Delete preset")
                  }
                },
              )
            }
          }
        }
      }
    }

    items(timers, key = { it.id }) { timer ->
      val progress = if (timer.totalMs > 0L) {
        (timer.remainingMs.toFloat() / timer.totalMs.toFloat()).coerceIn(0f, 1f)
      } else 0f
      OmniCard(
        accentColor = if (timer.finished) LocalSemanticColors.current.success else MaterialTheme.colorScheme.primary,
        componentOverride = ringOverride,
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          if (timerPreset.circularProgress) {
            OmniProgressRing(
              progress = progress,
              size = (76f * (ringOverride?.size?.scale ?: 1f)).dp,
              strokeWidth = 7.dp,
              activeColor = if (timer.finished) LocalSemanticColors.current.success else MaterialTheme.colorScheme.primary,
            ) {
              Text(
                "${(progress * 100).toInt()}%",
                style = OmniTextStyles.tabularBody(MaterialTheme.typography.labelSmall),
                fontWeight = FontWeight.Bold,
              )
            }
            Spacer(Modifier.width(12.dp))
          }
          Column(modifier = Modifier.weight(1f)) {
            Text(timer.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            val digitStyle = OmniTextStyles.monoCode(MaterialTheme.typography.headlineMedium).let {
              it.copy(
                fontWeight = FontWeight.Bold,
                fontSize = it.fontSize * timerPreset.digitSize.scale,
              )
            }
            Text(
              text = formatDurationHms(timer.remainingMs),
              style = digitStyle,
              color = if (timer.finished) LocalSemanticColors.current.success else MaterialTheme.colorScheme.primary,
            )
            if (!timerPreset.circularProgress) {
              Spacer(Modifier.height(4.dp))
              LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth())
            }
            if (timer.finished) {
              Text("Completed!", style = MaterialTheme.typography.labelLarge, color = LocalSemanticColors.current.success)
            }
          }
          Row {
            IconButton(
              onClick = { vm.toggleCountdown(timer.id) },
              modifier = Modifier.testTag("toggle_countdown_${timer.id}"),
            ) {
              Icon(
                if (timer.isRunning) Icons.Default.Pause else Icons.Default.PlayArrow,
                contentDescription = if (timer.isRunning) "Pause timer" else "Start timer",
              )
            }
            IconButton(onClick = { vm.resetCountdown(timer.id) }) {
              Icon(Icons.Default.Refresh, contentDescription = "Reset timer")
            }
            IconButton(onClick = { vm.removeCountdown(timer.id) }) {
              Icon(Icons.Default.Delete, contentDescription = "Delete timer")
            }
          }
        }
      }
    }
  }
}

@Composable
fun StopwatchScreen(vm: MainViewModel) {
  val context = LocalContext.current
  val state by vm.stopwatch.collectAsStateWithLifecycle()

  val splitDurations = remember(state.lapsMs) {
    // lapsMs is newest-first cumulative elapsedMs
    val chronological = state.lapsMs.reversed()
    chronological.mapIndexed { idx, cum ->
      val prev = if (idx == 0) 0L else chronological[idx - 1]
      (cum - prev).coerceAtLeast(0L)
    }.reversed()
  }
  val bestLap = splitDurations.minOrNull()
  val avgLap = if (splitDurations.isNotEmpty()) splitDurations.average().toLong() else null

  LazyColumn(
    modifier = Modifier.fillMaxSize().padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    item {
      OmniCard {
        Text("Elapsed Time (Monotonic)", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(6.dp))
        Text(
          text = formatStopwatchMs(state.elapsedMs),
          style = OmniTextStyles.monoCode(MaterialTheme.typography.displayMedium).copy(fontWeight = FontWeight.Bold),
          color = MaterialTheme.colorScheme.primary,
        )
        Spacer(Modifier.height(12.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          OmniButton(
            onClick = { vm.toggleStopwatch() },
            modifier = Modifier.weight(1f).testTag("stopwatch_start_pause"),
          ) {
            Text(if (state.isRunning) "Pause" else if (state.elapsedMs > 0L) "Resume" else "Start")
          }
          OmniOutlinedButton(
            onClick = { vm.lapStopwatch() },
            enabled = state.isRunning || state.elapsedMs > 0L,
            modifier = Modifier.weight(1f).testTag("stopwatch_lap"),
          ) { Text("Lap") }
          OmniOutlinedButton(
            onClick = { vm.resetStopwatch() },
            modifier = Modifier.weight(1f).testTag("stopwatch_reset"),
          ) { Text("Reset") }
        }
      }
    }

    if (splitDurations.isNotEmpty()) {
      item {
        val lapsReport = splitDurations.mapIndexed { idx, split ->
          val lapNo = splitDurations.size - idx
          "Lap #$lapNo: split=${formatStopwatchMs(split)}, total=${formatStopwatchMs(state.lapsMs[idx])}"
        }.joinToString("\n")
        val lapsCsv = buildString {
          appendLine("Lap,Split,Total")
          splitDurations.forEachIndexed { idx, split ->
            val lapNo = splitDurations.size - idx
            appendLine("$lapNo,${formatStopwatchMs(split)},${formatStopwatchMs(state.lapsMs[idx])}")
          }
        }
        val csvExporter = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/csv")) { uri: Uri? ->
          if (uri != null) {
            runCatching {
              context.contentResolver.openOutputStream(uri)?.use { out ->
                out.write(lapsCsv.toByteArray(Charsets.UTF_8))
              } ?: error("Unable to open output stream")
            }.onSuccess {
              Toast.makeText(context, "Exported stopwatch laps CSV", Toast.LENGTH_SHORT).show()
            }.onFailure { err ->
              Toast.makeText(context, "Export failed: ${err.message}", Toast.LENGTH_SHORT).show()
            }
          }
        }

        OmniCard {
          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
              Column {
                Text("Laps: ${splitDurations.size}", fontWeight = FontWeight.Bold)
                if (bestLap != null && avgLap != null) {
                  Text(
                    "Best: ${formatStopwatchMs(bestLap)}  |  Avg: ${formatStopwatchMs(avgLap)}",
                    style = MaterialTheme.typography.bodySmall,
                  )
                }
              }
              TextButton(onClick = { copyToClipboard(context, "Stopwatch Laps", lapsReport) }) { Text("Copy Laps") }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              OmniOutlinedButton(
                onClick = { shareTextContent(context, "Stopwatch Laps", lapsReport) },
                modifier = Modifier.weight(1f),
              ) { Text("Share") }
              OmniOutlinedButton(
                onClick = { csvExporter.launch("stopwatch_laps.csv") },
                modifier = Modifier.weight(1f),
              ) { Text("Export CSV") }
              OmniOutlinedButton(
                onClick = { shareFileBytes(context, "stopwatch_laps.csv", "text/csv", lapsCsv.toByteArray(Charsets.UTF_8), "Stopwatch Laps CSV") },
                modifier = Modifier.weight(1f),
              ) { Text("Share CSV") }
            }
          }
        }
      }

      items(splitDurations.indices.toList()) { idx ->
        val lapNo = splitDurations.size - idx
        val split = splitDurations[idx]
        val total = state.lapsMs[idx]
        val isBest = bestLap != null && split == bestLap && splitDurations.size > 1
        OmniCard(
          accentColor = if (isBest) LocalSemanticColors.current.success else null,
          padding = 12.dp,
        ) {
          Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(
              if (isBest) "Lap #$lapNo ★ Best" else "Lap #$lapNo",
              fontWeight = FontWeight.SemiBold,
              color = if (isBest) LocalSemanticColors.current.success else MaterialTheme.colorScheme.onSurface,
            )
            Text(formatStopwatchMs(split), style = OmniTextStyles.monoCode(MaterialTheme.typography.bodyMedium), color = MaterialTheme.colorScheme.primary)
            Text("Total: ${formatStopwatchMs(total)}", style = OmniTextStyles.monoCode(MaterialTheme.typography.bodySmall))
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PomodoroTimerScreen(vm: MainViewModel) {
  val state by vm.pomodoro.collectAsStateWithLifecycle()
  val prefs by vm.prefs.collectAsStateWithLifecycle()
  val presets by vm.timerPresets("pomodoro").collectAsStateWithLifecycle()

  var workStr by remember(state.workMin) { mutableStateOf(state.workMin.toString()) }
  var shortStr by remember(state.shortBreakMin) { mutableStateOf(state.shortBreakMin.toString()) }
  var longStr by remember(state.longBreakMin) { mutableStateOf(state.longBreakMin.toString()) }
  var cyclesStr by remember(state.sessionsBeforeLong) { mutableStateOf(state.sessionsBeforeLong.toString()) }
  var autoAdvance by remember(state.autoTransition) { mutableStateOf(state.autoTransition) }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .verticalScroll(rememberScrollState())
      .padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    NotificationPermissionBanner()

    val phaseTotalMs = when (state.phase) {
      PomodoroPhase.WORK -> state.workMin * 60_000L
      PomodoroPhase.SHORT_BREAK -> state.shortBreakMin * 60_000L
      PomodoroPhase.LONG_BREAK -> state.longBreakMin * 60_000L
    }.coerceAtLeast(1L)
    val pomoProgress = (state.remainingMs.toFloat() / phaseTotalMs.toFloat()).coerceIn(0f, 1f)
    val phaseAccent = when (state.phase) {
      PomodoroPhase.WORK -> MaterialTheme.colorScheme.primary
      PomodoroPhase.SHORT_BREAK -> LocalSemanticColors.current.success
      PomodoroPhase.LONG_BREAK -> LocalSemanticColors.current.info
    }

    OmniCard(accentColor = phaseAccent) {
      Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
          "${state.phase.label}  •  Cycle ${state.currentCycle}/${state.sessionsBeforeLong}",
          style = MaterialTheme.typography.titleMedium,
          color = phaseAccent,
          fontWeight = FontWeight.Bold,
        )
        Spacer(Modifier.height(12.dp))
        OmniProgressRing(
          progress = pomoProgress,
          size = 196.dp,
          strokeWidth = 14.dp,
          activeColor = phaseAccent,
        ) {
          Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
              formatDurationHms(state.remainingMs),
              style = OmniTextStyles.monoCode(MaterialTheme.typography.displaySmall).copy(fontWeight = FontWeight.Bold),
            )
            Text(
              "${prefs.pomodoroCompletedToday} completed today",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
        Spacer(Modifier.height(14.dp))
      }
      Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OmniButton(
          onClick = { vm.togglePomodoro() },
          modifier = Modifier.weight(1f).testTag("pomodoro_toggle"),
        ) { Text(if (state.isRunning) "Pause" else "Start") }
        OmniOutlinedButton(
          onClick = { vm.advancePomodoroPhase(startImmediately = false) },
          modifier = Modifier.weight(1f),
        ) {
          Icon(Icons.Default.SkipNext, contentDescription = null)
          Spacer(Modifier.width(4.dp))
          Text("Skip")
        }
        OmniOutlinedButton(onClick = { vm.resetPomodoro() }) { Text("Reset") }
      }
    }

    OmniCard {
      OmniSectionHeader("Cycle Configuration (Minutes)")
      Spacer(Modifier.height(8.dp))
      Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(value = workStr, onValueChange = { workStr = it.filter(Char::isDigit) }, label = { Text("Work") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
        OutlinedTextField(value = shortStr, onValueChange = { shortStr = it.filter(Char::isDigit) }, label = { Text("Short") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
        OutlinedTextField(value = longStr, onValueChange = { longStr = it.filter(Char::isDigit) }, label = { Text("Long") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
        OutlinedTextField(value = cyclesStr, onValueChange = { cyclesStr = it.filter(Char::isDigit) }, label = { Text("Cycles") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
      }
      Spacer(Modifier.height(6.dp))
      Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text("Auto-start next phase")
        Switch(checked = autoAdvance, onCheckedChange = { autoAdvance = it })
      }
      Spacer(Modifier.height(6.dp))
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OmniButton(
          onClick = {
            vm.configurePomodoro(
              workStr.toIntOrNull() ?: 25,
              shortStr.toIntOrNull() ?: 5,
              longStr.toIntOrNull() ?: 15,
              cyclesStr.toIntOrNull() ?: 4,
              autoAdvance,
            )
          },
          modifier = Modifier.weight(1f),
        ) { Text("Apply Schedule") }
        OmniOutlinedButton(
          onClick = {
            val w = workStr.toIntOrNull() ?: 25
            val s = shortStr.toIntOrNull() ?: 5
            val l = longStr.toIntOrNull() ?: 15
            val c = cyclesStr.toIntOrNull() ?: 4
            val json = JSONObject().put("w", w).put("s", s).put("l", l).put("c", c).toString()
            vm.saveTimerPreset("pomodoro", "${w}/${s}/${l}", json)
          },
        ) { Text("Save Preset") }
      }
      if (presets.isNotEmpty()) {
        Spacer(Modifier.height(8.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          presets.forEach { p ->
            FilterChip(
              selected = false,
              onClick = {
                val obj = runCatching { JSONObject(p.payloadJson) }.getOrNull()
                if (obj != null) {
                  vm.configurePomodoro(
                    obj.optInt("w", 25),
                    obj.optInt("s", 5),
                    obj.optInt("l", 15),
                    obj.optInt("c", 4),
                    autoAdvance,
                  )
                }
              },
              label = { Text(p.name) },
              trailingIcon = {
                IconButton(onClick = { vm.deleteTimerPreset(p.id) }) {
                  Icon(Icons.Default.Delete, contentDescription = "Delete preset")
                }
              },
            )
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HiitTimerScreen(vm: MainViewModel) {
  val state by vm.hiit.collectAsStateWithLifecycle()
  val presets by vm.timerPresets("hiit").collectAsStateWithLifecycle()

  var warmupStr by remember { mutableStateOf(state.warmupSec.toString()) }
  var workStr by remember { mutableStateOf(state.exerciseSec.toString()) }
  var restStr by remember { mutableStateOf(state.restSec.toString()) }
  var roundsStr by remember { mutableStateOf(state.roundsPerSet.toString()) }
  var setsStr by remember { mutableStateOf(state.totalSets.toString()) }
  var setRestStr by remember { mutableStateOf(state.setRestSec.toString()) }
  var namesStr by remember { mutableStateOf(state.exerciseNames.joinToString(", ")) }

  val currentExercise = state.exerciseNames.getOrElse((state.currentRound - 1) % state.exerciseNames.size.coerceAtLeast(1)) { "Exercise" }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .verticalScroll(rememberScrollState())
      .padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    NotificationPermissionBanner()

    val hiitPhaseTotalMs = when (state.phase) {
      HiitPhase.WARMUP -> state.warmupSec * 1000L
      HiitPhase.EXERCISE -> state.exerciseSec * 1000L
      HiitPhase.REST -> state.restSec * 1000L
      HiitPhase.SET_REST -> state.setRestSec * 1000L
      HiitPhase.DONE -> 1L
    }.coerceAtLeast(1L)
    val hiitProgress = if (state.phase == HiitPhase.DONE) 1f else (state.remainingMs.toFloat() / hiitPhaseTotalMs.toFloat()).coerceIn(0f, 1f)
    val hiitAccent = when (state.phase) {
      HiitPhase.WARMUP -> LocalSemanticColors.current.warning
      HiitPhase.EXERCISE -> MaterialTheme.colorScheme.primary
      HiitPhase.REST, HiitPhase.SET_REST -> LocalSemanticColors.current.success
      HiitPhase.DONE -> LocalSemanticColors.current.info
    }

    OmniCard(accentColor = hiitAccent) {
      Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
          "${state.phase.label} • Set ${state.currentSet}/${state.totalSets} • Round ${state.currentRound}/${state.roundsPerSet}",
          style = MaterialTheme.typography.titleMedium,
          color = hiitAccent,
          fontWeight = FontWeight.Bold,
        )
        if (state.phase == HiitPhase.EXERCISE || state.phase == HiitPhase.REST) {
          Text("Current / Next: $currentExercise", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
        }
        Spacer(Modifier.height(10.dp))
        OmniProgressRing(
          progress = hiitProgress,
          size = 186.dp,
          strokeWidth = 14.dp,
          activeColor = hiitAccent,
        ) {
          Text(
            formatDurationHms(state.remainingMs),
            style = OmniTextStyles.monoCode(MaterialTheme.typography.displaySmall).copy(fontWeight = FontWeight.Bold),
          )
        }
        Spacer(Modifier.height(12.dp))
      }
      Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OmniButton(
          onClick = { vm.toggleHiit() },
          modifier = Modifier.weight(1f).testTag("hiit_toggle"),
        ) { Text(if (state.isRunning) "Pause" else "Start Workout") }
        OmniOutlinedButton(onClick = { vm.resetHiit() }, modifier = Modifier.weight(1f)) { Text("Reset") }
      }
    }

    OmniCard {
      OmniSectionHeader("HIIT Parameters (Seconds)")
      Spacer(Modifier.height(8.dp))
      Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(value = warmupStr, onValueChange = { warmupStr = it.filter(Char::isDigit) }, label = { Text("Warmup") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
        OutlinedTextField(value = workStr, onValueChange = { workStr = it.filter(Char::isDigit) }, label = { Text("Work") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
        OutlinedTextField(value = restStr, onValueChange = { restStr = it.filter(Char::isDigit) }, label = { Text("Rest") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
      }
      Spacer(Modifier.height(8.dp))
      Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(value = roundsStr, onValueChange = { roundsStr = it.filter(Char::isDigit) }, label = { Text("Rounds") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
        OutlinedTextField(value = setsStr, onValueChange = { setsStr = it.filter(Char::isDigit) }, label = { Text("Sets") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
        OutlinedTextField(value = setRestStr, onValueChange = { setRestStr = it.filter(Char::isDigit) }, label = { Text("Set Rest") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
      }
      Spacer(Modifier.height(8.dp))
      OutlinedTextField(
        value = namesStr,
        onValueChange = { namesStr = it },
        label = { Text("Exercise Names (comma-separated)") },
        modifier = Modifier.fillMaxWidth(),
      )
      Spacer(Modifier.height(8.dp))
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OmniButton(
          onClick = {
            val list = namesStr.split(",").map { it.trim() }.filter { it.isNotEmpty() }
            vm.configureHiit(
              warmupStr.toIntOrNull() ?: 15,
              workStr.toIntOrNull() ?: 30,
              restStr.toIntOrNull() ?: 15,
              roundsStr.toIntOrNull() ?: 4,
              setsStr.toIntOrNull() ?: 2,
              setRestStr.toIntOrNull() ?: 45,
              list,
            )
          },
          modifier = Modifier.weight(1f),
        ) { Text("Apply Workout") }
        OmniOutlinedButton(
          onClick = {
            val w = workStr.toIntOrNull() ?: 30
            val r = restStr.toIntOrNull() ?: 15
            val json = JSONObject()
              .put("wu", warmupStr.toIntOrNull() ?: 15)
              .put("w", w)
              .put("r", r)
              .put("rounds", roundsStr.toIntOrNull() ?: 4)
              .put("sets", setsStr.toIntOrNull() ?: 2)
              .put("sr", setRestStr.toIntOrNull() ?: 45)
              .put("names", namesStr)
              .toString()
            vm.saveTimerPreset("hiit", "${w}s/${r}s HIIT", json)
          },
        ) { Text("Save") }
      }
      if (presets.isNotEmpty()) {
        Spacer(Modifier.height(8.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          presets.forEach { p ->
            FilterChip(
              selected = false,
              onClick = {
                runCatching { JSONObject(p.payloadJson) }.getOrNull()?.let { obj ->
                  vm.configureHiit(
                    obj.optInt("wu", 15),
                    obj.optInt("w", 30),
                    obj.optInt("r", 15),
                    obj.optInt("rounds", 4),
                    obj.optInt("sets", 2),
                    obj.optInt("sr", 45),
                    obj.optString("names", "Interval").split(",").map { it.trim() }.filter { it.isNotEmpty() },
                  )
                }
              },
              label = { Text(p.name) },
              trailingIcon = {
                IconButton(onClick = { vm.deleteTimerPreset(p.id) }) {
                  Icon(Icons.Default.Delete, contentDescription = "Delete preset")
                }
              },
            )
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TimeZoneConverterScreen() {
  val popularZones = remember {
    listOf(
      "UTC",
      "America/New_York",
      "America/Los_Angeles",
      "Europe/London",
      "Europe/Paris",
      "Europe/Berlin",
      "Asia/Dubai",
      "Asia/Kolkata",
      "Asia/Singapore",
      "Asia/Tokyo",
      "Australia/Sydney",
    )
  }
  var zoneSearch by remember { mutableStateOf("") }
  val allZones = remember { ZoneId.getAvailableZoneIds().sorted() }
  var sourceZone by remember { mutableStateOf(ZoneId.systemDefault().id) }
  var targetZone by remember { mutableStateOf("UTC") }
  var dateStr by remember { mutableStateOf(LocalDate.now().toString()) }
  var timeStr by remember { mutableStateOf(LocalTime.now().withSecond(0).withNano(0).toString()) }

  val filtered = remember(zoneSearch) {
    if (zoneSearch.isBlank()) popularZones
    else allZones.filter { it.contains(zoneSearch.trim(), ignoreCase = true) }.take(20)
  }

  val conversion = remember(sourceZone, targetZone, dateStr, timeStr) {
    runCatching {
      val ld = LocalDate.parse(dateStr.trim())
      val lt = LocalTime.parse(timeStr.trim())
      val src = ZonedDateTime.of(LocalDateTime.of(ld, lt), ZoneId.of(sourceZone))
      val dst = src.withZoneSameInstant(ZoneId.of(targetZone))
      val fmt = DateTimeFormatter.ofPattern("EEE, yyyy-MM-dd HH:mm (XXX z)")
      src.format(fmt) to dst.format(fmt)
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
      OmniSectionHeader("Date & Time to Convert")
      Spacer(Modifier.height(8.dp))
      Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(value = dateStr, onValueChange = { dateStr = it }, label = { Text("Date (YYYY-MM-DD)") }, modifier = Modifier.weight(1f))
        OutlinedTextField(value = timeStr, onValueChange = { timeStr = it }, label = { Text("Time (HH:MM)") }, modifier = Modifier.weight(1f))
      }
      Spacer(Modifier.height(8.dp))
      Text("Source: $sourceZone  →  Target: $targetZone", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
      Spacer(Modifier.height(6.dp))
      OmniOutlinedButton(onClick = { val tmp = sourceZone; sourceZone = targetZone; targetZone = tmp }) {
        Text("Swap Zones")
      }
    }

    conversion.onSuccess { (srcFormatted, dstFormatted) ->
      OmniCard {
        OmniCopyRow("Source Local", srcFormatted)
        Spacer(Modifier.height(8.dp))
        OmniCopyRow("Target Local", dstFormatted)
      }
    }.onFailure { err ->
      OmniCard { Text("Invalid input: ${err.message}", color = MaterialTheme.colorScheme.error) }
    }

    OmniCard {
      OmniSectionHeader("Select Source or Target Zone")
      Spacer(Modifier.height(8.dp))
      OutlinedTextField(
        value = zoneSearch,
        onValueChange = { zoneSearch = it },
        label = { Text("Filter IANA Zones (e.g., Tokyo, London, Kolkata)") },
        modifier = Modifier.fillMaxWidth(),
      )
      Spacer(Modifier.height(8.dp))
      Text("Tap for Target (long list filtered):", style = MaterialTheme.typography.bodySmall)
      Spacer(Modifier.height(4.dp))
      filtered.forEach { z ->
        Row(
          modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(z, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
          TextButton(onClick = { sourceZone = z }) { Text(if (sourceZone == z) "Source ✓" else "Set Src") }
          TextButton(onClick = { targetZone = z }) { Text(if (targetZone == z) "Target ✓" else "Set Tgt") }
        }
      }
    }
  }
}

@Composable
fun WorldClockScreen(vm: MainViewModel) {
  val prefs by vm.prefs.collectAsStateWithLifecycle()
  var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
  var customZone by remember { mutableStateOf("") }

  LaunchedEffect(Unit) {
    while (isActive) {
      nowMillis = System.currentTimeMillis()
      delay(1000L)
    }
  }

  val commonZones = remember {
    listOf("UTC", "America/New_York", "America/Chicago", "America/Los_Angeles", "Europe/London", "Europe/Paris", "Asia/Dubai", "Asia/Kolkata", "Asia/Singapore", "Asia/Tokyo", "Australia/Sydney")
  }
  val pattern = if (prefs.defaultUse24HourClock) "EEE, MMM d • HH:mm:ss (XXX)" else "EEE, MMM d • hh:mm:ss a (XXX)"
  val fmt = remember(pattern) { DateTimeFormatter.ofPattern(pattern, Locale.getDefault()) }
  val instant = Instant.ofEpochMilli(nowMillis)

  LazyColumn(
    modifier = Modifier.fillMaxSize().padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    item {
      OmniCard {
        OmniSectionHeader("Add World Clock City / Zone")
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedTextField(
            value = customZone,
            onValueChange = { customZone = it },
            label = { Text("IANA Zone (e.g., Europe/Berlin)") },
            modifier = Modifier.weight(1f),
          )
          OmniButton(
            onClick = {
              val match = ZoneId.getAvailableZoneIds().firstOrNull { it.equals(customZone.trim(), ignoreCase = true) }
                ?: ZoneId.getAvailableZoneIds().firstOrNull { it.contains(customZone.trim(), ignoreCase = true) }
              if (match != null && match !in prefs.worldClockZones) {
                vm.saveWorldClockZones(prefs.worldClockZones + match)
                customZone = ""
              }
            },
          ) { Text("Add") }
        }
        Spacer(Modifier.height(6.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          commonZones.filter { it !in prefs.worldClockZones }.take(3).forEach { z ->
            FilterChip(
              selected = false,
              onClick = { vm.saveWorldClockZones(prefs.worldClockZones + z) },
              label = { Text("+ ${z.substringAfterLast('/')}") },
            )
          }
        }
      }
    }

    items(prefs.worldClockZones, key = { it }) { zoneId ->
      val zdt = runCatching { instant.atZone(ZoneId.of(zoneId)) }.getOrNull()
      OmniCard {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
          Column(modifier = Modifier.weight(1f)) {
            Text(zoneId.replace('_', ' '), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(
              zdt?.format(fmt) ?: "Invalid zone",
              style = MaterialTheme.typography.bodyLarge.copy(fontFamily = FontFamily.Monospace),
              color = MaterialTheme.colorScheme.primary,
            )
          }
          if (prefs.worldClockZones.size > 1) {
            IconButton(onClick = { vm.saveWorldClockZones(prefs.worldClockZones - zoneId) }) {
              Icon(Icons.Default.Delete, contentDescription = "Remove clock")
            }
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BusinessDayCalculatorScreen() {
  var startStr by remember { mutableStateOf(LocalDate.now().toString()) }
  var endStr by remember { mutableStateOf(LocalDate.now().plusDays(30).toString()) }
  var holidaysStr by remember { mutableStateOf("") }
  var inclusive by remember { mutableStateOf(true) }
  var friSatWeekend by remember { mutableStateOf(false) }

  val result = remember(startStr, endStr, holidaysStr, inclusive, friSatWeekend) {
    runCatching {
      val s = LocalDate.parse(startStr.trim())
      val e = LocalDate.parse(endStr.trim())
      val hols = holidaysStr.split(",", "\n", " ")
        .mapNotNull { tok -> tok.trim().takeIf { it.isNotEmpty() }?.let { LocalDate.parse(it) } }
        .toSet()
      val weekends = if (friSatWeekend) setOf(DayOfWeek.FRIDAY, DayOfWeek.SATURDAY)
      else setOf(DayOfWeek.SATURDAY, DayOfWeek.SUNDAY)
      MathStatsFinanceEngine.countBusinessDays(s, e, weekends, hols, inclusive)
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
      Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(value = startStr, onValueChange = { startStr = it }, label = { Text("Start (YYYY-MM-DD)") }, modifier = Modifier.weight(1f))
        OutlinedTextField(value = endStr, onValueChange = { endStr = it }, label = { Text("End (YYYY-MM-DD)") }, modifier = Modifier.weight(1f))
      }
      Spacer(Modifier.height(8.dp))
      OutlinedTextField(
        value = holidaysStr,
        onValueChange = { holidaysStr = it },
        label = { Text("Exclude Holidays (YYYY-MM-DD comma-separated)") },
        modifier = Modifier.fillMaxWidth(),
      )
      Spacer(Modifier.height(6.dp))
      Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text("Include end date")
        Switch(checked = inclusive, onCheckedChange = { inclusive = it })
      }
      Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text("Fri/Sat weekend instead of Sat/Sun")
        Switch(checked = friSatWeekend, onCheckedChange = { friSatWeekend = it })
      }
    }

    result.onSuccess { days ->
      OmniCard {
        OmniCopyRow("Working Business Days", "$days days")
      }
    }.onFailure { err ->
      OmniCard { Text("Parse error (use YYYY-MM-DD): ${err.message}", color = MaterialTheme.colorScheme.error) }
    }
  }
}

@Composable
fun WeekdayDayOfYearScreen() {
  var dateStr by remember { mutableStateOf(LocalDate.now().toString()) }
  val info = remember(dateStr) {
    runCatching { MathStatsFinanceEngine.inspectDate(LocalDate.parse(dateStr.trim())) }
  }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .verticalScroll(rememberScrollState())
      .padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    OmniCard {
      OutlinedTextField(
        value = dateStr,
        onValueChange = { dateStr = it },
        label = { Text("Date (YYYY-MM-DD)") },
        modifier = Modifier.fillMaxWidth(),
      )
      Spacer(Modifier.height(6.dp))
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OmniOutlinedButton(onClick = { dateStr = LocalDate.now().toString() }) { Text("Today") }
        OmniOutlinedButton(onClick = { dateStr = "2000-02-29" }) { Text("Leap Year") }
      }
    }

    info.onSuccess { d ->
      OmniCard {
        OmniCopyRow("Weekday", d.dayOfWeek)
        Spacer(Modifier.height(6.dp))
        OmniCopyRow("Day of Year", "${d.dayOfYear} / ${if (d.isLeapYear) 366 else 365}")
        Spacer(Modifier.height(6.dp))
        OmniCopyRow("ISO Week Number", "Week ${d.isoWeekNumber}")
        Spacer(Modifier.height(6.dp))
        OmniCopyRow("Leap Year", if (d.isLeapYear) "Yes (366 days)" else "No (365 days)")
        Spacer(Modifier.height(6.dp))
        OmniCopyRow("Days in Month", "${d.daysInMonth} days")
      }
    }.onFailure {
      OmniCard { Text("Enter date in YYYY-MM-DD format.", color = MaterialTheme.colorScheme.error) }
    }
  }
}
