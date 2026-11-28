package com.example.features

import androidx.compose.animation.core.animateFloatAsState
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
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
import com.example.core.design.OmniOutlinedButton
import com.example.core.design.OmniSectionHeader
import com.example.core.design.OmniSegmentedControl
import com.example.core.design.OmniTextStyles
import com.example.core.design.copyToClipboard
import com.example.core.design.rememberOmniFeedback
import com.example.core.design.rememberOmniMotion
import com.example.domain.RandomEngine
import org.json.JSONArray
import org.json.JSONObject
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BasicDiceScreen(vm: MainViewModel) {
  val motion = rememberOmniMotion()
  val feedback = rememberOmniFeedback()
  val presets by vm.generatorPresets("DICE").collectAsStateWithLifecycle()
  var sides by remember { mutableIntStateOf(6) }
  var diceCount by remember { mutableIntStateOf(2) }
  var rollTrigger by remember { mutableIntStateOf(0) }
  var latestRolls by remember { mutableStateOf(listOf(3, 5)) }
  var history by remember { mutableStateOf<List<String>>(emptyList()) }
  val spin by animateFloatAsState(
    targetValue = if (motion.isInstant) 0f else rollTrigger * 360f,
    animationSpec = motion.tweenSpec(MotionPreset.EXPRESSIVE),
    label = "diceSpin",
  )
  val tilt by animateFloatAsState(
    targetValue = if (motion.isReduced) 0f else (rollTrigger % 2) * 360f,
    animationSpec = motion.tweenSpec(MotionPreset.STANDARD),
    label = "diceTilt",
  )

  Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
    OmniCard {
      OmniSectionHeader("Fair Dice (Unbiased)")
      Spacer(Modifier.height(6.dp))
      FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        listOf(4, 6, 8, 10, 12, 20, 100).forEach { s ->
          FilterChip(selected = sides == s, onClick = { sides = s }, label = { Text("D$s") })
        }
      }
      Spacer(Modifier.height(8.dp))
      Text("Dice count: $diceCount")
      Slider(value = diceCount.toFloat(), onValueChange = { diceCount = it.roundToInt() }, valueRange = 1f..10f, steps = 8)
      Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OmniButton(onClick = {
          feedback.performSuccess()
          val rolled = List(diceCount) { RandomEngine.rollFairDie(sides) }
          latestRolls = rolled
          rollTrigger++
          history = (listOf("${diceCount}×D$sides → ${rolled.joinToString(", ")} (Sum ${rolled.sum()})") + history).take(20)
        }, modifier = Modifier.weight(1f)) { Text("Roll ${diceCount}×D$sides") }
        OmniOutlinedButton(onClick = {
          val json = JSONObject().put("sides", sides).put("qty", diceCount).put("loaded", false).toString()
          vm.saveGeneratorPreset("DICE", "${diceCount}×D$sides", json)
        }) { Text("Save Preset") }
      }
    }

    if (presets.isNotEmpty()) {
      OmniCard {
        OmniSectionHeader("Saved Dice Presets")
        Spacer(Modifier.height(6.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
          presets.forEach { p ->
            FilterChip(
              selected = false,
              onClick = {
                runCatching { JSONObject(p.payloadJson) }.getOrNull()?.let { obj ->
                  sides = obj.optInt("sides", 6).coerceIn(2, 100)
                  diceCount = obj.optInt("qty", 2).coerceIn(1, 10)
                }
              },
              label = { Text(p.name) },
              trailingIcon = {
                IconButton(onClick = { vm.deleteGeneratorPreset(p.id) }) {
                  Icon(Icons.Default.Delete, contentDescription = "Delete preset")
                }
              },
            )
          }
        }
      }
    }

    OmniCard {
      FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        latestRolls.forEach { v ->
          Box(
            modifier = Modifier
              .size(56.dp)
              .graphicsLayer {
                rotationZ = spin
                rotationX = tilt
                cameraDistance = 12f * density
              }
              .clip(MaterialTheme.shapes.medium)
              .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center,
          ) {
            Text(v.toString(), style = OmniTextStyles.tabularTitle(MaterialTheme.typography.titleLarge), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimaryContainer)
          }
        }
      }
      Spacer(Modifier.height(8.dp))
      Text("Total: ${latestRolls.sum()} • Average: ${"%.2f".format(latestRolls.average())}", style = OmniTextStyles.tabularBody(MaterialTheme.typography.titleSmall), fontWeight = FontWeight.SemiBold)
    }

    if (history.isNotEmpty()) {
      OmniCard {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
          Text("Roll History", style = MaterialTheme.typography.titleMedium)
          TextButton(onClick = { history = emptyList() }) { Text("Clear") }
        }
        history.forEach { Text("• $it", style = MaterialTheme.typography.bodySmall) }
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdvancedDiceScreen(vm: MainViewModel) {
  val sem = LocalSemanticColors.current
  val presets by vm.generatorPresets("DICE").collectAsStateWithLifecycle()
  var sidesStr by remember { mutableStateOf("6") }
  val sides = (sidesStr.toIntOrNull() ?: 6).coerceIn(2, 20)
  var qty by remember { mutableIntStateOf(1) }
  var loadedMode by remember { mutableStateOf(false) }
  var weights by remember(sides) {
    mutableStateOf(
      if (sides == 6) listOf(5f, 5f, 10f, 15f, 25f, 40f)
      else List(sides) { 100f / sides },
    )
  }
  var lastRolls by remember { mutableStateOf<List<Int>>(emptyList()) }
  var allIndividualRolls by remember { mutableStateOf<List<Int>>(emptyList()) }

  val totalW = weights.sum().coerceAtLeast(0.001f)

  Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
    if (loadedMode) {
      OmniBannerCard(
        title = "Loaded / Biased Dice Mode Active",
        message = "Custom face probabilities are enabled. Results do not represent a fair uniform die.",
        kind = OmniBannerKind.WARNING,
      )
    }
    OmniCard {
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Column(modifier = Modifier.weight(1f)) {
          Text("LOADED / BIASED MODE", fontWeight = FontWeight.Bold, color = if (loadedMode) sem.warning else MaterialTheme.colorScheme.onSurface)
          Text(if (loadedMode) "ACTIVE: Custom face probabilities enabled" else "OFF: Using fair uniform distribution", style = MaterialTheme.typography.bodySmall)
        }
        Switch(checked = loadedMode, onCheckedChange = { loadedMode = it })
      }
      Spacer(Modifier.height(8.dp))
      OutlinedTextField(value = sidesStr, onValueChange = { sidesStr = it }, label = { Text("Custom Sides (2–20)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth())
      Spacer(Modifier.height(6.dp))
      Text("Quantity: $qty")
      Slider(value = qty.toFloat(), onValueChange = { qty = it.roundToInt() }, valueRange = 1f..20f)
      FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        FilterChip(selected = false, onClick = {
          sidesStr = "6"; loadedMode = true; weights = listOf(5f, 5f, 10f, 15f, 25f, 40f)
        }, label = { Text("Preset: High-6 Loaded") })
        FilterChip(selected = false, onClick = {
          weights = List(sides) { 100f / sides }
        }, label = { Text("Equalize Weights") })
        FilterChip(selected = false, onClick = {
          val wArr = JSONArray().apply { weights.forEach { put(it.toDouble()) } }
          val json = JSONObject()
            .put("sides", sides)
            .put("qty", qty)
            .put("loaded", loadedMode)
            .put("weights", wArr)
            .toString()
          val label = "${qty}×D$sides${if (loadedMode) " (Loaded)" else ""}"
          vm.saveGeneratorPreset("DICE", label, json)
        }, label = { Text("+ Save Preset") })
      }
    }

    if (presets.isNotEmpty()) {
      OmniCard {
        OmniSectionHeader("Saved Dice Presets")
        Spacer(Modifier.height(6.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
          presets.forEach { p ->
            FilterChip(
              selected = false,
              onClick = {
                runCatching { JSONObject(p.payloadJson) }.getOrNull()?.let { obj ->
                  val s = obj.optInt("sides", 6).coerceIn(2, 20)
                  sidesStr = s.toString()
                  qty = obj.optInt("qty", 1).coerceIn(1, 20)
                  loadedMode = obj.optBoolean("loaded", false)
                  val arr = obj.optJSONArray("weights")
                  if (arr != null && arr.length() == s) {
                    weights = List(s) { idx -> arr.optDouble(idx, 100.0 / s).toFloat() }
                  }
                }
              },
              label = { Text(p.name) },
              trailingIcon = {
                IconButton(onClick = { vm.deleteGeneratorPreset(p.id) }) {
                  Icon(Icons.Default.Delete, contentDescription = "Delete preset")
                }
              },
            )
          }
        }
      }
    }

    if (loadedMode) {
      OmniCard {
        OmniSectionHeader("Face Probability Distribution (Biased)")
        weights.forEachIndexed { idx, w ->
          val pct = (w / totalW) * 100f
          Text("Face ${idx + 1}: ${"%.1f".format(pct)}%", style = MaterialTheme.typography.bodySmall)
          Slider(value = w, onValueChange = { nv ->
            weights = weights.toMutableList().also { it[idx] = nv }
          }, valueRange = 0f..100f)
        }
      }
    }

    OmniButton(onClick = {
      val res = List(qty) {
        if (loadedMode) RandomEngine.rollWeightedDie(weights.map { it.toDouble() })
        else RandomEngine.rollFairDie(sides)
      }
      lastRolls = res
      allIndividualRolls = (res + allIndividualRolls).take(100)
    }, modifier = Modifier.fillMaxWidth()) {
      Text(if (loadedMode) "Roll Biased Dice (Loaded)" else "Roll Fair Dice")
    }

    if (lastRolls.isNotEmpty()) {
      OmniCard {
        if (loadedMode) {
          Text("⚠ BIASED / LOADED RESULT", color = sem.warning, fontWeight = FontWeight.Bold)
        }
        Text("Rolled: ${lastRolls.joinToString(", ")}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Text("Batch Sum: ${lastRolls.sum()} • Batch Avg: ${"%.2f".format(lastRolls.average())}")
        if (allIndividualRolls.isNotEmpty()) {
          Text("Session (${allIndividualRolls.size} rolls) Avg: ${"%.2f".format(allIndividualRolls.average())}", style = MaterialTheme.typography.bodySmall)
        }
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BasicCoinScreen(vm: MainViewModel) {
  val motion = rememberOmniMotion()
  val feedback = rememberOmniFeedback()
  val presets by vm.generatorPresets("COIN").collectAsStateWithLifecycle()
  var flipCount by remember { mutableIntStateOf(1) }
  var trigger by remember { mutableIntStateOf(0) }
  var lastFlip by remember { mutableStateOf(RandomEngine.CoinSide.HEADS) }
  var headsTotal by remember { mutableIntStateOf(0) }
  var tailsTotal by remember { mutableIntStateOf(0) }
  var history by remember { mutableStateOf<List<String>>(emptyList()) }
  val rot by animateFloatAsState(
    targetValue = if (motion.isInstant) 0f else trigger * 540f,
    animationSpec = motion.tweenSpec(MotionPreset.EXPRESSIVE),
    label = "coin",
  )

  Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
    OmniCard {
      Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
          modifier = Modifier
            .size(114.dp)
            .graphicsLayer {
              rotationY = rot
              cameraDistance = 12f * density
            }
            .clip(CircleShape)
            .background(if (lastFlip == RandomEngine.CoinSide.HEADS) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary),
          contentAlignment = Alignment.Center,
        ) {
          Text(if (lastFlip == RandomEngine.CoinSide.HEADS) "HEADS" else "TAILS", color = if (lastFlip == RandomEngine.CoinSide.HEADS) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSecondary, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(12.dp))
        Text("Flips per tap: $flipCount", style = OmniTextStyles.tabularBody(MaterialTheme.typography.bodyMedium))
        Slider(value = flipCount.toFloat(), onValueChange = { flipCount = it.roundToInt() }, valueRange = 1f..20f)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          OmniButton(onClick = {
            feedback.performSuccess()
            val flips = List(flipCount) { RandomEngine.flipCoin(0.5) }
            lastFlip = flips.last()
            val h = flips.count { it == RandomEngine.CoinSide.HEADS }
            val t = flips.size - h
            headsTotal += h
            tailsTotal += t
            trigger++
            history = (listOf("${flips.size}× → ${h}H / ${t}T") + history).take(15)
          }, modifier = Modifier.weight(1f)) { Text("Flip Fair Coin") }
          OmniOutlinedButton(onClick = {
            val json = JSONObject().put("biased", false).put("headsPct", 50).put("count", flipCount).toString()
            vm.saveGeneratorPreset("COIN", "Fair ×$flipCount", json)
          }) { Text("Save Preset") }
        }
      }
    }
    if (presets.isNotEmpty()) {
      OmniCard {
        OmniSectionHeader("Saved Coin Presets")
        Spacer(Modifier.height(6.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
          presets.forEach { p ->
            FilterChip(
              selected = false,
              onClick = {
                runCatching { JSONObject(p.payloadJson) }.getOrNull()?.let { obj ->
                  flipCount = obj.optInt("count", 1).coerceIn(1, 20)
                }
              },
              label = { Text(p.name) },
              trailingIcon = {
                IconButton(onClick = { vm.deleteGeneratorPreset(p.id) }) {
                  Icon(Icons.Default.Delete, contentDescription = "Delete preset")
                }
              },
            )
          }
        }
      }
    }
    val total = (headsTotal + tailsTotal).coerceAtLeast(1)
    OmniCard {
      OmniCopyRow("Heads / Tails Stats", "Heads: $headsTotal (${"%.1f".format(headsTotal * 100.0 / total)}%) • Tails: $tailsTotal (${"%.1f".format(tailsTotal * 100.0 / total)}%)")
      TextButton(onClick = { headsTotal = 0; tailsTotal = 0; history = emptyList() }) { Text("Reset Stats") }
      history.forEach { Text("• $it", style = MaterialTheme.typography.bodySmall) }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdvancedCoinScreen(vm: MainViewModel) {
  val sem = LocalSemanticColors.current
  val presets by vm.generatorPresets("COIN").collectAsStateWithLifecycle()
  var biasedMode by remember { mutableStateOf(true) }
  var headsPct by remember { mutableFloatStateOf(70f) }
  var flipCount by remember { mutableIntStateOf(10) }
  var headsTotal by remember { mutableIntStateOf(0) }
  var tailsTotal by remember { mutableIntStateOf(0) }
  var lastBatch by remember { mutableStateOf("") }

  val effectiveHeadsProb = if (biasedMode) headsPct / 100.0 else 0.5

  Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
    if (biasedMode) {
      OmniBannerCard(
        title = "Weighted / Biased Coin Mode Active",
        message = "Coin bias is set to Heads ${headsPct.roundToInt()}% / Tails ${(100 - headsPct).roundToInt()}%.",
        kind = OmniBannerKind.WARNING,
      )
    }
    OmniCard {
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Column {
          Text("BIASED / WEIGHTED COIN MODE", fontWeight = FontWeight.Bold, color = if (biasedMode) sem.warning else MaterialTheme.colorScheme.onSurface)
          Text(if (biasedMode) "Heads ${headsPct.roundToInt()}% / Tails ${(100 - headsPct).roundToInt()}%" else "Fair 50% / 50%", style = MaterialTheme.typography.bodySmall)
        }
        Switch(checked = biasedMode, onCheckedChange = { biasedMode = it })
      }
      if (biasedMode) {
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          FilterChip(selected = headsPct == 70f, onClick = { headsPct = 70f }, label = { Text("70 / 30") })
          FilterChip(selected = headsPct == 90f, onClick = { headsPct = 90f }, label = { Text("90 / 10") })
          FilterChip(selected = headsPct == 30f, onClick = { headsPct = 30f }, label = { Text("30 / 70") })
        }
        Slider(value = headsPct, onValueChange = { headsPct = it }, valueRange = 0f..100f)
      }
      Text("Multi-flip batch: $flipCount")
      Slider(value = flipCount.toFloat(), onValueChange = { flipCount = it.roundToInt() }, valueRange = 1f..50f)
      Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OmniButton(onClick = {
          val flips = List(flipCount) { RandomEngine.flipCoin(effectiveHeadsProb) }
          val h = flips.count { it == RandomEngine.CoinSide.HEADS }
          val t = flips.size - h
          headsTotal += h
          tailsTotal += t
          lastBatch = "${if (biasedMode) "[BIASED ${headsPct.roundToInt()}/${(100 - headsPct).roundToInt()}] " else "[FAIR] "}Batch: $h Heads, $t Tails"
        }, modifier = Modifier.weight(1f)) { Text("Flip $flipCount×") }
        OmniOutlinedButton(onClick = {
          val json = JSONObject().put("biased", biasedMode).put("headsPct", headsPct.roundToInt()).put("count", flipCount).toString()
          val name = "${if (biasedMode) "${headsPct.roundToInt()}%H" else "Fair"} ×$flipCount"
          vm.saveGeneratorPreset("COIN", name, json)
        }) { Text("Save Preset") }
      }
    }
    if (presets.isNotEmpty()) {
      OmniCard {
        OmniSectionHeader("Saved Coin Presets")
        Spacer(Modifier.height(6.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
          presets.forEach { p ->
            FilterChip(
              selected = false,
              onClick = {
                runCatching { JSONObject(p.payloadJson) }.getOrNull()?.let { obj ->
                  biasedMode = obj.optBoolean("biased", false)
                  headsPct = obj.optDouble("headsPct", 50.0).toFloat().coerceIn(0f, 100f)
                  flipCount = obj.optInt("count", 10).coerceIn(1, 50)
                }
              },
              label = { Text(p.name) },
              trailingIcon = {
                IconButton(onClick = { vm.deleteGeneratorPreset(p.id) }) {
                  Icon(Icons.Default.Delete, contentDescription = "Delete preset")
                }
              },
            )
          }
        }
      }
    }
    OmniCard {
      if (lastBatch.isNotEmpty()) Text(lastBatch, fontWeight = FontWeight.Bold, color = if (biasedMode) sem.warning else MaterialTheme.colorScheme.primary)
      val tot = (headsTotal + tailsTotal).coerceAtLeast(1)
      Text("Session Total: $headsTotal Heads (${"%.1f".format(headsTotal * 100.0 / tot)}%) • $tailsTotal Tails")
      TextButton(onClick = { headsTotal = 0; tailsTotal = 0; lastBatch = "" }) { Text("Reset") }
    }
  }
}

@Composable
fun RandomNumberScreen() {
  var minStr by remember { mutableStateOf("1") }
  var maxStr by remember { mutableStateOf("100") }
  var countStr by remember { mutableStateOf("5") }
  var stepStr by remember { mutableStateOf("1") }
  var decimals by remember { mutableStateOf(false) }
  var unique by remember { mutableStateOf(true) }
  var sortAsc by remember { mutableStateOf(true) }
  var setsCount by remember { mutableIntStateOf(1) }
  var setsOutput by remember { mutableStateOf<List<List<Double>>>(emptyList()) }
  var error by remember { mutableStateOf<String?>(null) }

  Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
    OmniCard {
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(value = minStr, onValueChange = { minStr = it }, label = { Text("Min") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
        OutlinedTextField(value = maxStr, onValueChange = { maxStr = it }, label = { Text("Max") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
      }
      Spacer(Modifier.height(8.dp))
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(value = countStr, onValueChange = { countStr = it }, label = { Text("Count") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
        OutlinedTextField(value = stepStr, onValueChange = { stepStr = it }, label = { Text("Step") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
      }
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) { Text("Decimal numbers"); Switch(checked = decimals, onCheckedChange = { decimals = it }) }
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) { Text("No repeats (unique)"); Switch(checked = unique, onCheckedChange = { unique = it }) }
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) { Text("Sort ascending"); Switch(checked = sortAsc, onCheckedChange = { sortAsc = it }) }
      Text("Sets: $setsCount")
      Slider(value = setsCount.toFloat(), onValueChange = { setsCount = it.roundToInt() }, valueRange = 1f..5f, steps = 3)
      OmniButton(onClick = {
        val min = minStr.toDoubleOrNull() ?: 1.0
        val max = maxStr.toDoubleOrNull() ?: 100.0
        val cnt = countStr.toIntOrNull() ?: 5
        val stp = stepStr.toDoubleOrNull() ?: 1.0
        val out = mutableListOf<List<Double>>()
        var err: String? = null
        repeat(setsCount) {
          RandomEngine.generateNumbers(min, max, cnt, decimals, unique, stp, sortAsc)
            .onSuccess { out += it }
            .onFailure { err = it.message }
        }
        if (err != null) error = err else { error = null; setsOutput = out }
      }, modifier = Modifier.fillMaxWidth()) { Text("Generate Secure Random Numbers") }
      error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
    }
    setsOutput.forEachIndexed { idx, list ->
      val text = list.joinToString(", ") { if (decimals) "%.4f".format(it) else it.toLong().toString() }
      OmniCopyRow("Set ${idx + 1}", text)
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PasswordGeneratorScreen() {
  val context = LocalContext.current
  val sem = LocalSemanticColors.current
  var mode by remember { mutableStateOf(RandomEngine.PasswordMode.STANDARD) }
  var length by remember { mutableIntStateOf(16) }
  var wordCount by remember { mutableIntStateOf(4) }
  var bulkCount by remember { mutableIntStateOf(3) }
  var sep by remember { mutableStateOf("-") }
  var upper by remember { mutableStateOf(true) }
  var lower by remember { mutableStateOf(true) }
  var digits by remember { mutableStateOf(true) }
  var symbols by remember { mutableStateOf(true) }
  var unicodeScript by remember { mutableStateOf(false) }
  var avoidAmbiguous by remember { mutableStateOf(false) }
  var excluded by remember { mutableStateOf("") }
  var customChars by remember { mutableStateOf("") }
  var maskPasswords by remember { mutableStateOf(false) }
  var generatedList by remember { mutableStateOf<List<Pair<String, Double>>>(emptyList()) }
  var error by remember { mutableStateOf<String?>(null) }

  fun regenerate() {
    val opts = RandomEngine.PasswordOptions(mode, length, wordCount, sep, upper, lower, digits, symbols, unicodeScript, avoidAmbiguous, excluded, customChars)
    val items = mutableListOf<Pair<String, Double>>()
    var err: String? = null
    repeat(bulkCount) {
      RandomEngine.generatePassword(opts).onSuccess { items += it }.onFailure { err = it.message }
    }
    if (err != null) error = err else { error = null; generatedList = items }
  }

  Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
    OmniCard {
      OmniSegmentedControl(
        options = RandomEngine.PasswordMode.entries.toList(),
        selected = mode,
        onSelect = { mode = it },
        labelFor = { it.label },
      )
      Spacer(Modifier.height(8.dp))
      if (mode == RandomEngine.PasswordMode.PASSPHRASE) {
        Text("Words: $wordCount", style = OmniTextStyles.tabularBody(MaterialTheme.typography.bodyMedium))
        Slider(value = wordCount.toFloat(), onValueChange = { wordCount = it.roundToInt() }, valueRange = 2f..10f)
        OutlinedTextField(value = sep, onValueChange = { sep = it }, label = { Text("Separator") }, modifier = Modifier.fillMaxWidth())
      } else {
        Text("Length: $length", style = OmniTextStyles.tabularBody(MaterialTheme.typography.bodyMedium))
        Slider(value = length.toFloat(), onValueChange = { length = it.roundToInt() }, valueRange = 4f..64f)
      }
      if (mode == RandomEngine.PasswordMode.STANDARD) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) { Text("Uppercase (A-Z)"); Switch(checked = upper, onCheckedChange = { upper = it }) }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) { Text("Lowercase (a-z)"); Switch(checked = lower, onCheckedChange = { lower = it }) }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) { Text("Numbers (0-9)"); Switch(checked = digits, onCheckedChange = { digits = it }) }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) { Text("Special symbols"); Switch(checked = symbols, onCheckedChange = { symbols = it }) }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) { Text("Avoid ambiguous (0O1lI)"); Switch(checked = avoidAmbiguous, onCheckedChange = { avoidAmbiguous = it }) }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) { Text("Include Unicode (Devanagari/Arabic)"); Switch(checked = unicodeScript, onCheckedChange = { unicodeScript = it }) }
        if (unicodeScript) {
          OmniBannerCard(title = "Unicode Password Notice", message = "Many websites reject non-ASCII characters in passwords.", kind = OmniBannerKind.WARNING)
          Spacer(Modifier.height(6.dp))
        }
        OutlinedTextField(value = excluded, onValueChange = { excluded = it }, label = { Text("Exclude characters") }, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(6.dp))
        OutlinedTextField(value = customChars, onValueChange = { customChars = it }, label = { Text("Extra custom characters") }, modifier = Modifier.fillMaxWidth())
      }
      Text("Count: $bulkCount passwords", style = OmniTextStyles.tabularBody(MaterialTheme.typography.bodyMedium))
      Slider(value = bulkCount.toFloat(), onValueChange = { bulkCount = it.roundToInt() }, valueRange = 1f..10f)
      OmniButton(onClick = { regenerate() }, modifier = Modifier.fillMaxWidth()) { Text("Generate Locally (SecureRandom)") }
      error?.let {
        Spacer(Modifier.height(6.dp))
        OmniBannerCard(title = "Invalid Options", message = it, kind = OmniBannerKind.ERROR)
      }
    }

    if (generatedList.isNotEmpty()) {
      val entropy = generatedList.first().second
      OmniCard {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
          Text("Entropy: ~${entropy.roundToInt()} bits", style = OmniTextStyles.tabularTitle(MaterialTheme.typography.titleMedium))
          Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { maskPasswords = !maskPasswords }) {
              Icon(if (maskPasswords) Icons.Default.Visibility else Icons.Default.VisibilityOff, contentDescription = "Toggle password masking")
            }
            TextButton(onClick = { copyToClipboard(context, "Password List", generatedList.joinToString("\n") { it.first }) }) { Text("Copy All") }
          }
        }
        LinearProgressIndicator(
          progress = { (entropy / 128.0).toFloat().coerceIn(0.05f, 1f) },
          color = if (entropy >= 80) sem.success else if (entropy >= 50) sem.warning else MaterialTheme.colorScheme.error,
          modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
        )
        Spacer(Modifier.height(8.dp))
        generatedList.forEachIndexed { idx, (pwd, _) ->
          OmniCopyRow("Password ${idx + 1}", if (maskPasswords) "•".repeat(pwd.length.coerceAtMost(24)) else pwd, isMonospace = true)
          Spacer(Modifier.height(6.dp))
        }
      }
    }
  }
}

@Composable
fun PasswordStrengthScreen() {
  val sem = LocalSemanticColors.current
  var pwd by remember { mutableStateOf("") }
  var hidden by remember { mutableStateOf(false) }
  val report = remember(pwd) { RandomEngine.analyzePasswordStrength(pwd) }
  val barColor = when {
    report.score0to100 >= 75 -> sem.success
    report.score0to100 >= 45 -> sem.warning
    else -> MaterialTheme.colorScheme.error
  }
  Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
    OmniCard {
      OutlinedTextField(
        value = pwd,
        onValueChange = { pwd = it },
        label = { Text("Enter password to test locally") },
        visualTransformation = if (hidden) PasswordVisualTransformation() else VisualTransformation.None,
        trailingIcon = {
          IconButton(onClick = { hidden = !hidden }) {
            Icon(if (hidden) Icons.Default.Visibility else Icons.Default.VisibilityOff, contentDescription = "Toggle visibility")
          }
        },
        modifier = Modifier.fillMaxWidth(),
      )
      Spacer(Modifier.height(6.dp))
      Text("Evaluated 100% locally in memory; never logged or transmitted.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
    OmniCard {
      OmniAnimatedResultText("${report.label} (${report.score0to100}/100)", color = barColor)
      Spacer(Modifier.height(6.dp))
      LinearProgressIndicator(progress = { report.score0to100 / 100f }, color = barColor, modifier = Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(5.dp)))
      Spacer(Modifier.height(8.dp))
      Text("Estimated Entropy: ${"%.1f".format(report.entropyBits)} bits", style = OmniTextStyles.tabularBody(MaterialTheme.typography.bodyMedium))
      Text("Estimated Offline Brute-Force Time: ${report.estimatedCrackTime}", style = OmniTextStyles.tabularBody(MaterialTheme.typography.bodyMedium))
    }
    if (report.warnings.isNotEmpty()) {
      OmniBannerCard(title = "Weakness Advisories", message = report.warnings.joinToString("\n") { "• $it" }, kind = OmniBannerKind.WARNING)
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun UsernameGeneratorScreen() {
  val context = LocalContext.current
  var isUsernames by remember { mutableStateOf(true) }
  var style by remember { mutableStateOf("English") }
  var sep by remember { mutableStateOf("_") }
  var addNumbers by remember { mutableStateOf(true) }
  var maxLen by remember { mutableIntStateOf(18) }
  var count by remember { mutableIntStateOf(8) }
  var results by remember { mutableStateOf(RandomEngine.generateUsernames("_", true, 18, 8)) }

  Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
    OmniCard {
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FilterChip(selected = isUsernames, onClick = { isUsernames = true }, label = { Text("Usernames") })
        FilterChip(selected = !isUsernames, onClick = { isUsernames = false }, label = { Text("Full Names") })
      }
      if (isUsernames) {
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          listOf("_", ".", "-", "").forEach { s ->
            FilterChip(selected = sep == s, onClick = { sep = s }, label = { Text(if (s.isEmpty()) "None" else "'$s'") })
          }
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) { Text("Number suffix"); Switch(checked = addNumbers, onCheckedChange = { addNumbers = it }) }
        Text("Max length: $maxLen")
        Slider(value = maxLen.toFloat(), onValueChange = { maxLen = it.roundToInt() }, valueRange = 8f..28f)
      } else {
        Spacer(Modifier.height(8.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          listOf("English", "Indian", "Fantasy", "Japanese").forEach { st ->
            FilterChip(selected = style == st, onClick = { style = st }, label = { Text(st) })
          }
        }
      }
      Text("Bulk count: $count")
      Slider(value = count.toFloat(), onValueChange = { count = it.roundToInt() }, valueRange = 1f..30f)
      OmniButton(onClick = {
        results = if (isUsernames) RandomEngine.generateUsernames(sep, addNumbers, maxLen, count)
        else RandomEngine.generateNames(style, count)
      }, modifier = Modifier.fillMaxWidth()) { Text("Generate") }
      Text("Note: External website username availability is not checked offline.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
    OmniCard {
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        OmniSectionHeader("Generated Results")
        TextButton(onClick = { copyToClipboard(context, "Generated List", results.joinToString("\n")) }) { Text("Copy All") }
      }
      results.forEachIndexed { idx, item ->
        OmniCopyRow("#${idx + 1}", item)
        Spacer(Modifier.height(4.dp))
      }
    }
  }
}

@Composable
fun TeamGeneratorScreen() {
  val context = LocalContext.current
  var inputRaw by remember { mutableStateOf("Alice:8, Bob:5, Charlie:7, Diana:6, Evan:9, Fiona:4") }
  var teamCount by remember { mutableIntStateOf(2) }
  var balanceSkill by remember { mutableStateOf(true) }
  var lockedText by remember { mutableStateOf("") }
  var teamNamesStr by remember { mutableStateOf("Alpha, Beta, Gamma, Delta") }
  var teams by remember { mutableStateOf<List<List<RandomEngine.Participant>>>(emptyList()) }

  fun generate() {
    val lockedMap = lockedText.split(",").mapNotNull { entry ->
      val p = entry.split("=")
      if (p.size == 2) p[0].trim() to (p[1].trim().toIntOrNull()?.minus(1)) else null
    }.toMap()
    val participants = inputRaw.split(",", "\n").mapNotNull { token ->
      val t = token.trim()
      if (t.isEmpty()) null else {
        val parts = t.split(":")
        val name = parts[0].trim()
        val skill = parts.getOrNull(1)?.trim()?.toIntOrNull() ?: 5
        RandomEngine.Participant(name, skill.coerceIn(1, 10), lockedMap[name])
      }
    }
    teams = RandomEngine.generateTeams(participants, teamCount, balanceSkill)
  }

  Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
    OmniCard {
      OutlinedTextField(value = inputRaw, onValueChange = { inputRaw = it }, label = { Text("Participants (Name:Skill, comma/newline)") }, minLines = 3, modifier = Modifier.fillMaxWidth())
      Spacer(Modifier.height(6.dp))
      OutlinedTextField(value = teamNamesStr, onValueChange = { teamNamesStr = it }, label = { Text("Team Names") }, modifier = Modifier.fillMaxWidth())
      Spacer(Modifier.height(6.dp))
      OutlinedTextField(value = lockedText, onValueChange = { lockedText = it }, label = { Text("Lock to team (e.g., Alice=1, Bob=2)") }, modifier = Modifier.fillMaxWidth())
      Text("Number of teams: $teamCount")
      Slider(value = teamCount.toFloat(), onValueChange = { teamCount = it.roundToInt() }, valueRange = 2f..8f, steps = 5)
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text("Balance by skill rating")
        Switch(checked = balanceSkill, onCheckedChange = { balanceSkill = it })
      }
      OmniButton(onClick = { generate() }, modifier = Modifier.fillMaxWidth()) { Text("Generate / Re-roll Teams") }
    }

    val customNames = teamNamesStr.split(",").map { it.trim() }.filter { it.isNotEmpty() }
    if (teams.isNotEmpty()) {
      val exportText = teams.mapIndexed { idx, members ->
        val tName = customNames.getOrElse(idx) { "Team ${idx + 1}" }
        "$tName (Skill ${members.sumOf { it.skill }}): ${members.joinToString(", ") { "${it.name}(${it.skill})" }}"
      }.joinToString("\n")
      OmniOutlinedButton(onClick = { copyToClipboard(context, "Teams", exportText) }, modifier = Modifier.fillMaxWidth()) { Text("Copy Teams") }
      teams.forEachIndexed { idx, members ->
        val tName = customNames.getOrElse(idx) { "Team ${idx + 1}" }
        OmniCard {
          Text("$tName • ${members.size} members • Total Skill ${members.sumOf { it.skill }}", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
          members.forEach { m -> Text("• ${m.name} (Skill ${m.skill}${if (m.lockedTeamIndex != null) ", Locked" else ""})") }
        }
      }
    }
  }
}

@Composable
fun DecisionMakerScreen() {
  var choicesRaw by remember { mutableStateOf("Yes:40, No:40, Maybe:20") }
  var result by remember { mutableStateOf("Tap Decide!") }
  var history by remember { mutableStateOf<List<String>>(emptyList()) }

  Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
    OmniCard {
      OutlinedTextField(value = choicesRaw, onValueChange = { choicesRaw = it }, label = { Text("Choices & Weights (Choice:Weight)") }, minLines = 2, modifier = Modifier.fillMaxWidth())
      Spacer(Modifier.height(8.dp))
      OmniButton(onClick = {
        val pairs = choicesRaw.split(",").mapNotNull { tok ->
          val parts = tok.trim().split(":")
          val label = parts[0].trim()
          if (label.isEmpty()) null else label to (parts.getOrNull(1)?.trim()?.toDoubleOrNull() ?: 1.0)
        }
        val picked = RandomEngine.pickWeightedChoice(pairs)
        result = picked
        history = (listOf(picked) + history).take(15)
      }, modifier = Modifier.fillMaxWidth()) { Text("Decide!") }
    }
    OmniCard {
      OmniAnimatedResultText(result, style = MaterialTheme.typography.displaySmall)
    }
    OmniBannerCard(
      title = "Entertainment Disclaimer",
      message = "Please don't entrust your life savings, medical care, legal contracts, or major life choices to a random button.",
      kind = OmniBannerKind.INFO,
    )
    if (history.isNotEmpty()) {
      OmniCard {
        OmniSectionHeader("Recent Decisions")
        history.forEach { Text("• $it") }
      }
    }
  }
}
