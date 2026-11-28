package com.example.features

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.design.BarDatum
import com.example.core.design.LocalResolvedPersonalization
import com.example.core.design.LocalSemanticColors
import com.example.core.design.LocalTypographyConfig
import com.example.core.design.OmniAnimatedResultText
import com.example.core.design.OmniBannerCard
import com.example.core.design.OmniBannerKind
import com.example.core.design.OmniBarChart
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
import com.example.domain.CalculatorEngine
import com.example.domain.MathStatsFinanceEngine
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

@Composable
fun StandardCalculatorScreen(vm: MainViewModel) {
  val context = LocalContext.current
  val prefs by vm.prefs.collectAsStateWithLifecycle()
  val resolved = LocalResolvedPersonalization.current
  val calcPreset = resolved.toolPresets.calculator
  val typoCfg = LocalTypographyConfig.current
  val resultOverride = resolved.componentOverride("standard_calculator", "calc_result_card")
  val precisionOverride = resolved.componentOverride("standard_calculator", "calc_precision_bar")
  val history by vm.calcHistory.collectAsStateWithLifecycle()
  var expr by remember { mutableStateOf("") }
  var scientific by remember(calcPreset.showScientificByDefault) { mutableStateOf(calcPreset.showScientificByDefault) }
  var useDegrees by remember { mutableStateOf(true) }
  var showHistory by remember { mutableStateOf(false) }
  var fullPrecisionDisplay by remember { mutableStateOf(false) }
  var finalOutput by remember { mutableStateOf<CalculatorEngine.EvalResult?>(null) }
  var errorMsg by remember { mutableStateOf<String?>(null) }

  val displayDecimals = if (fullPrecisionDisplay) 8 else prefs.defaultDecimalPlaces

  val livePreview = remember(expr, useDegrees) {
    if (expr.isBlank()) null else CalculatorEngine.evaluate(expr, useDegrees).getOrNull()
  }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .padding(resolved.effectiveDensity.screenMarginDp.dp),
    verticalArrangement = Arrangement.spacedBy((10f * calcPreset.keypadSize.scale).dp),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Row(
        modifier = Modifier.weight(1f).horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        FilterChip(
          selected = !scientific,
          onClick = { scientific = false },
          label = { Text("Standard") },
          modifier = Modifier.testTag("calc_mode_standard"),
        )
        FilterChip(
          selected = scientific,
          onClick = { scientific = true },
          label = { Text("Scientific") },
          modifier = Modifier.testTag("calc_mode_scientific"),
        )
        if (scientific) {
          FilterChip(
            selected = useDegrees,
            onClick = { useDegrees = !useDegrees },
            label = { Text(if (useDegrees) "DEG" else "RAD") },
          )
        }
        FilterChip(
          selected = fullPrecisionDisplay,
          onClick = { fullPrecisionDisplay = !fullPrecisionDisplay },
          label = { Text("${displayDecimals}dp") },
        )
      }
      IconButton(onClick = { showHistory = !showHistory }) {
        Icon(Icons.Default.History, contentDescription = "Calculation History")
      }
    }

    val resultScale = calcPreset.resultSize.scale * (resultOverride?.typographyScale ?: 1f)
    val alignEnd = typoCfg.numericalRightAlign
    OmniCard(componentOverride = resultOverride) {
      Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = if (alignEnd) Alignment.End else Alignment.Start,
      ) {
        Text(
          text = expr.ifBlank { "0" },
          style = OmniTextStyles.tabularTitle(MaterialTheme.typography.titleLarge).let {
            it.copy(fontSize = it.fontSize * resultScale)
          },
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          textAlign = if (alignEnd) TextAlign.End else TextAlign.Start,
        )
        Spacer(Modifier.height(6.dp))
        val activeNum = finalOutput?.numericValue ?: livePreview?.numericValue
        val displayVal = if (activeNum != null) CalculatorEngine.formatNumber(activeNum, displayDecimals) else "0"
        Text(
          text = errorMsg ?: displayVal,
          style = OmniTextStyles.tabularDisplay(MaterialTheme.typography.displayMedium).let {
            it.copy(fontSize = it.fontSize * resultScale)
          },
          color = if (errorMsg != null) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
          textAlign = if (alignEnd) TextAlign.End else TextAlign.Start,
          modifier = Modifier.testTag("calc_result_text"),
        )
        val full = finalOutput?.fullPrecision ?: livePreview?.fullPrecision
        val showPrecision = calcPreset.showFullPrecisionRow && (precisionOverride?.visible != false)
        if (full != null && showPrecision) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
              "Full ($full)",
              style = OmniTextStyles.tabularBody(MaterialTheme.typography.labelSmall),
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            IconButton(onClick = { copyToClipboard(context, "Calculator Result", full) }) {
              Icon(Icons.Default.ContentCopy, contentDescription = "Copy result", tint = MaterialTheme.colorScheme.primary)
            }
            IconButton(onClick = {
              val summary = if (expr.isNotBlank()) "$expr = $full" else full
              shareTextContent(context, "OmniKit Calculation", summary)
            }) {
              Icon(Icons.Default.Share, contentDescription = "Share result", tint = MaterialTheme.colorScheme.primary)
            }
          }
        }
      }
    }

    if (showHistory) {
      OmniCard(modifier = Modifier.weight(1f)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text("History (${history.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
          if (history.isNotEmpty()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              IconButton(onClick = {
                val txt = history.joinToString("\n") { "${it.expression} = ${it.result}" }
                shareTextContent(context, "OmniKit Calculation History", txt)
              }) {
                Icon(Icons.Default.Share, contentDescription = "Share History")
              }
              IconButton(onClick = {
                val txt = history.joinToString("\n") { "${it.expression} = ${it.result}" }
                shareFileBytes(context, "omnikit_calc_history.txt", "text/plain", txt.toByteArray(), "Export History")
              }) {
                Icon(Icons.Default.Download, contentDescription = "Export History")
              }
              TextButton(onClick = { vm.clearCalcHistory() }) {
                Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Clear")
              }
            }
          }
        }
        if (history.isEmpty()) {
          Spacer(Modifier.height(12.dp))
          OmniEmptyState(
            icon = Icons.Default.History,
            title = "No Calculations Saved Yet",
            subtitle = "Evaluate any expression with '=' to store it in local Room history.",
          )
        } else {
          LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            items(history, key = { it.id }) { item ->
              OmniCard(onClick = { expr = item.result; finalOutput = null; errorMsg = null; showHistory = false }, padding = 10.dp) {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                  Column(modifier = Modifier.weight(1f)) {
                    Text(item.expression, style = OmniTextStyles.tabularBody(MaterialTheme.typography.bodySmall), color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("= ${item.result}", style = OmniTextStyles.tabularTitle(MaterialTheme.typography.titleMedium), color = MaterialTheme.colorScheme.primary)
                  }
                  TextButton(onClick = { expr = item.expression; finalOutput = null; errorMsg = null; showHistory = false }) {
                    Text("Reuse")
                  }
                  IconButton(onClick = { vm.deleteCalcHistoryItem(item.id) }) {
                    Icon(Icons.Default.Delete, contentDescription = "Delete item", tint = MaterialTheme.colorScheme.error)
                  }
                }
              }
            }
          }
        }
      }
    } else {
      Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (scientific) {
          val sciRows = listOf(
            listOf("sin(", "cos(", "tan(", "√(", "^"),
            listOf("asin(", "acos(", "atan(", "exp(", "cbrt("),
            listOf("ln(", "log(", "sinh(", "cosh(", "tanh("),
            listOf("log2(", "abs(", "π", "e", "!"),
          )
          sciRows.forEach { row ->
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
              row.forEach { key ->
                val insert = if (key == "√(") "sqrt(" else key
                OmniOutlinedButton(
                  onClick = { expr += insert; errorMsg = null; finalOutput = null },
                  modifier = Modifier.weight(1f),
                ) {
                  Text(key, maxLines = 1, style = MaterialTheme.typography.labelSmall)
                }
              }
            }
          }
        }

        val rows = listOf(
          listOf("C", "(", ")", "%", "÷"),
          listOf("7", "8", "9", "×"),
          listOf("4", "5", "6", "−"),
          listOf("1", "2", "3", "+"),
          listOf("±", "0", ".", "⌫", "="),
        )
        rows.forEach { row ->
          Row(
            modifier = Modifier.fillMaxWidth().weight(1f),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            row.forEach { key ->
              val isEquals = key == "="
              val isOperator = key in setOf("÷", "×", "−", "+", "%")
              val modifier = Modifier
                .weight(if (isEquals && calcPreset.emphasizeEqualsButton) 1.15f else 1f)
                .fillMaxSize()
                .testTag("calc_key_$key")
              if (isEquals) {
                OmniButton(
                  onClick = {
                    val res = CalculatorEngine.evaluate(expr, useDegrees)
                    res.onSuccess {
                      finalOutput = it
                      errorMsg = null
                      val formatted = CalculatorEngine.formatNumber(it.numericValue, displayDecimals)
                      vm.addCalcHistory(expr, formatted)
                      expr = formatted
                    }.onFailure {
                      errorMsg = it.message ?: "Error"
                    }
                  },
                  modifier = modifier,
                  contentPadding = PaddingValues(0.dp),
                ) {
                  Text("=", style = MaterialTheme.typography.titleLarge)
                }
              } else {
                OmniOutlinedButton(
                  onClick = {
                    errorMsg = null
                    finalOutput = null
                    when (key) {
                      "C" -> expr = ""
                      "⌫" -> if (expr.isNotEmpty()) expr = expr.dropLast(1)
                      "±" -> expr = if (expr.startsWith("-")) expr.drop(1) else "-$expr"
                      else -> expr += key
                    }
                  },
                  modifier = modifier,
                ) {
                  if (key == "⌫") {
                    Icon(Icons.AutoMirrored.Filled.Backspace, contentDescription = "Backspace")
                  } else {
                    Text(
                      key,
                      style = MaterialTheme.typography.titleMedium,
                      color = if (isOperator) MaterialTheme.colorScheme.primary else if (key == "C") MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface,
                      fontWeight = if (isOperator || key == "C") FontWeight.Bold else FontWeight.Medium,
                    )
                  }
                }
              }
            }
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PercentageCalculatorScreen() {
  val context = LocalContext.current
  var mode by remember { mutableStateOf(MathStatsFinanceEngine.PercentageMode.X_PERCENT_OF_Y) }
  var xText by remember { mutableStateOf("15") }
  var yText by remember { mutableStateOf("2000") }

  val xVal = xText.toDoubleOrNull()
  val yVal = yText.toDoubleOrNull()
  val calc = remember(mode, xVal, yVal) {
    if (xVal == null || yVal == null) null else MathStatsFinanceEngine.calculatePercentage(mode, xVal, yVal)
  }

  Column(
    modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    OmniSectionHeader("Calculation Mode")
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
      MathStatsFinanceEngine.PercentageMode.entries.forEach { m ->
        FilterChip(selected = mode == m, onClick = { mode = m }, label = { Text(m.title) })
      }
    }

    OmniCard {
      OutlinedTextField(
        value = xText,
        onValueChange = { xText = it },
        label = { Text("Value X") },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        modifier = Modifier.fillMaxWidth().testTag("pct_x_input"),
      )
      Spacer(Modifier.height(10.dp))
      OutlinedTextField(
        value = yText,
        onValueChange = { yText = it },
        label = { Text("Value Y") },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        modifier = Modifier.fillMaxWidth().testTag("pct_y_input"),
      )
    }

    calc?.onSuccess { res ->
      OmniCard {
        Text("Result", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        OmniAnimatedResultText(
          text = CalculatorEngine.formatNumber(res.result),
          style = OmniTextStyles.tabularDisplay(MaterialTheme.typography.displaySmall),
        )
        Spacer(Modifier.height(10.dp))
        OmniCopyRow(
          label = "Formula & Result",
          value = res.formula,
          isMonospace = true,
          onShare = { shareTextContent(context, mode.title, "${mode.title}\n${res.formula}") },
        )
      }
    }?.onFailure { err ->
      OmniBannerCard(title = "Calculation Error", message = err.message ?: "Invalid input", kind = OmniBannerKind.ERROR)
    }
  }
}

@Composable
fun DiscountCalculatorScreen() {
  val context = LocalContext.current
  var priceStr by remember { mutableStateOf("1200") }
  var disc1Str by remember { mutableStateOf("20") }
  var disc2Str by remember { mutableStateOf("10") }
  var couponStr by remember { mutableStateOf("50") }
  var compareMode by remember { mutableStateOf(false) }
  var priceBStr by remember { mutableStateOf("1000") }
  var discBStr by remember { mutableStateOf("15") }
  var reverseFinalStr by remember { mutableStateOf("800") }
  var reverseDiscStr by remember { mutableStateOf("20") }

  val p = priceStr.toDoubleOrNull() ?: 0.0
  val d1 = disc1Str.toDoubleOrNull() ?: 0.0
  val d2 = disc2Str.toDoubleOrNull() ?: 0.0
  val coupon = couponStr.toDoubleOrNull() ?: 0.0
  val invalidDiscount = d1 !in 0.0..100.0 || d2 !in 0.0..100.0 || p < 0.0 || coupon < 0.0
  val res = MathStatsFinanceEngine.calculateDiscount(p, listOf(d1, d2).filter { it > 0 }, coupon)

  Column(
    modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    OmniCard {
      OmniSectionHeader("Sequential & Coupon Discount")
      Spacer(Modifier.height(8.dp))
      OutlinedTextField(value = priceStr, onValueChange = { priceStr = it }, label = { Text("Original Price") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.fillMaxWidth())
      Spacer(Modifier.height(8.dp))
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(value = disc1Str, onValueChange = { disc1Str = it }, label = { Text("Discount 1 (%)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
        OutlinedTextField(value = disc2Str, onValueChange = { disc2Str = it }, label = { Text("Extra Discount (%)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
      }
      Spacer(Modifier.height(8.dp))
      OutlinedTextField(value = couponStr, onValueChange = { couponStr = it }, label = { Text("Flat Coupon Deduction") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.fillMaxWidth())
      if (invalidDiscount) {
        Spacer(Modifier.height(6.dp))
        Text("Out-of-range inputs are automatically clamped to valid bounds (0..100% and ≥ 0).", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
      }
    }

    OmniCard {
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Column {
          Text("Original Price", style = MaterialTheme.typography.labelSmall)
          Text(CalculatorEngine.formatNumber(res.originalPrice, 2), style = OmniTextStyles.tabularTitle(MaterialTheme.typography.titleMedium))
        }
        Column(horizontalAlignment = Alignment.End) {
          Text("Final Selling Price", style = MaterialTheme.typography.labelSmall)
          OmniAnimatedResultText(
            text = CalculatorEngine.formatNumber(res.finalPrice, 2),
            style = OmniTextStyles.tabularDisplay(MaterialTheme.typography.headlineMedium),
          )
        }
      }
      if (res.originalPrice > 0.0) {
        Spacer(Modifier.height(10.dp))
        OmniBarChart(
          bars = listOf(
            BarDatum("Final Price", res.finalPrice, CalculatorEngine.formatNumber(res.finalPrice, 2), MaterialTheme.colorScheme.primary),
            BarDatum("Total Saved", res.totalSaved, CalculatorEngine.formatNumber(res.totalSaved, 2), LocalSemanticColors.current.success),
          ),
        )
      }
      Spacer(Modifier.height(10.dp))
      val savedSummary = "${CalculatorEngine.formatNumber(res.totalSaved, 2)} (${CalculatorEngine.formatNumber(res.effectivePercent, 2)}% effective)"
      OmniCopyRow(
        label = "Money Saved",
        value = savedSummary,
        onShare = {
          shareTextContent(
            context,
            "Discount Summary",
            "Original: ${CalculatorEngine.formatNumber(res.originalPrice, 2)}\nFinal Price: ${CalculatorEngine.formatNumber(res.finalPrice, 2)}\nSaved: $savedSummary",
          )
        },
      )
    }

    OmniCard {
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text("Compare Two Offers", style = MaterialTheme.typography.titleMedium)
        Switch(checked = compareMode, onCheckedChange = { compareMode = it })
      }
      if (compareMode) {
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedTextField(value = priceBStr, onValueChange = { priceBStr = it }, label = { Text("Offer B Price") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
          OutlinedTextField(value = discBStr, onValueChange = { discBStr = it }, label = { Text("Offer B Disc %") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
        }
        val resB = MathStatsFinanceEngine.calculateDiscount(priceBStr.toDoubleOrNull() ?: 0.0, listOf(discBStr.toDoubleOrNull() ?: 0.0))
        Spacer(Modifier.height(8.dp))
        val winner = if (res.finalPrice <= resB.finalPrice) "Offer A is cheaper" else "Offer B is cheaper"
        Text("$winner (A: ${CalculatorEngine.formatNumber(res.finalPrice, 2)} vs B: ${CalculatorEngine.formatNumber(resB.finalPrice, 2)})", fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)
      }
    }

    OmniCard {
      OmniSectionHeader("Reverse Discount (Find Original Price)")
      Spacer(Modifier.height(8.dp))
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(value = reverseFinalStr, onValueChange = { reverseFinalStr = it }, label = { Text("Final Paid Price") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
        OutlinedTextField(value = reverseDiscStr, onValueChange = { reverseDiscStr = it }, label = { Text("Discount %") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
      }
      val rDisc = reverseDiscStr.toDoubleOrNull() ?: 0.0
      val orig = MathStatsFinanceEngine.reverseOriginalFromDiscount(reverseFinalStr.toDoubleOrNull() ?: 0.0, rDisc)
      Spacer(Modifier.height(8.dp))
      if (rDisc >= 100.0) {
        Text("Discount of 100% or higher has no finite original price.", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
      } else {
        OmniCopyRow("Original Price Before Discount", CalculatorEngine.formatNumber(orig, 2))
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TipCalculatorScreen() {
  val context = LocalContext.current
  var billStr by remember { mutableStateOf("100") }
  var tipPctStr by remember { mutableStateOf("15") }
  var useCustomTip by remember { mutableStateOf(false) }
  var customTipStr by remember { mutableStateOf("18") }
  var peopleStr by remember { mutableStateOf("4") }
  var roundUp by remember { mutableStateOf(false) }
  var customWeightsStr by remember { mutableStateOf("") }

  val bill = billStr.toDoubleOrNull() ?: 0.0
  val pct = tipPctStr.toDoubleOrNull() ?: 0.0
  val customTip = if (useCustomTip) customTipStr.toDoubleOrNull() ?: 0.0 else null
  val people = (peopleStr.toIntOrNull() ?: 1).coerceAtLeast(1)
  val res = MathStatsFinanceEngine.calculateTip(bill, pct, customTip, people, roundUp)

  Column(
    modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    OmniCard {
      OutlinedTextField(value = billStr, onValueChange = { billStr = it }, label = { Text("Bill Amount") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.fillMaxWidth())
      Spacer(Modifier.height(8.dp))
      FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf(10, 12, 15, 18, 20, 25).forEach { p ->
          FilterChip(selected = !useCustomTip && tipPctStr == p.toString(), onClick = { useCustomTip = false; tipPctStr = p.toString() }, label = { Text("$p%") })
        }
        FilterChip(selected = useCustomTip, onClick = { useCustomTip = true }, label = { Text("Custom $") })
      }
      Spacer(Modifier.height(8.dp))
      if (useCustomTip) {
        OutlinedTextField(value = customTipStr, onValueChange = { customTipStr = it }, label = { Text("Custom Tip Amount") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.fillMaxWidth())
      } else {
        OutlinedTextField(value = tipPctStr, onValueChange = { tipPctStr = it }, label = { Text("Tip Percentage (%)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.fillMaxWidth())
      }
      Spacer(Modifier.height(8.dp))
      OutlinedTextField(value = peopleStr, onValueChange = { peopleStr = it }, label = { Text("Number of People") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth())
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text("Round up per person")
        Switch(checked = roundUp, onCheckedChange = { roundUp = it })
      }
    }

    OmniCard {
      OmniCopyRow("Tip Amount", CalculatorEngine.formatNumber(res.tipAmount, 2))
      Spacer(Modifier.height(6.dp))
      OmniCopyRow("Total Bill", CalculatorEngine.formatNumber(res.totalBill, 2))
      Spacer(Modifier.height(6.dp))
      OmniCopyRow("Tip Per Person", CalculatorEngine.formatNumber(res.tipPerPerson, 2))
      Spacer(Modifier.height(6.dp))
      OmniCopyRow(
        label = "Total Per Person",
        value = CalculatorEngine.formatNumber(res.totalPerPerson, 2),
        onShare = {
          shareTextContent(
            context,
            "Tip & Bill Split",
            "Bill: ${CalculatorEngine.formatNumber(bill, 2)}\nTip: ${CalculatorEngine.formatNumber(res.tipAmount, 2)}\nTotal: ${CalculatorEngine.formatNumber(res.totalBill, 2)}\nPer Person ($people): ${CalculatorEngine.formatNumber(res.totalPerPerson, 2)}",
          )
        },
      )
    }

    OmniCard {
      OmniSectionHeader("Custom Ratio Split (Optional)")
      OutlinedTextField(
        value = customWeightsStr,
        onValueChange = { customWeightsStr = it },
        label = { Text("Comma-separated shares (e.g., 1, 2, 1)") },
        modifier = Modifier.fillMaxWidth(),
      )
      val shares = customWeightsStr.split(",").mapNotNull { it.trim().toDoubleOrNull() }.filter { it > 0 }
      val sumShares = shares.sum()
      if (shares.isNotEmpty() && sumShares > 0) {
        Spacer(Modifier.height(8.dp))
        Text(
          "Total Weight: ${CalculatorEngine.formatNumber(sumShares, 2)} across ${shares.size} shares = 100% of ${CalculatorEngine.formatNumber(res.totalBill, 2)}",
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.primary,
        )
        Spacer(Modifier.height(4.dp))
        shares.forEachIndexed { idx, w ->
          val due = res.totalBill * (w / sumShares)
          val sharePct = (w / sumShares) * 100.0
          Text("Person ${idx + 1} (${CalculatorEngine.formatNumber(sharePct, 1)}%): ${CalculatorEngine.formatNumber(due, 2)}")
        }
      }
    }
  }
}

@Composable
fun AgeCalculatorScreen() {
  val today = LocalDate.now()
  var birthStr by remember { mutableStateOf("1998-05-14") }
  var targetStr by remember { mutableStateOf(today.toString()) }

  val birth = runCatching { LocalDate.parse(birthStr.trim()) }.getOrNull()
  val target = runCatching { LocalDate.parse(targetStr.trim()) }.getOrNull()
  val res = if (birth != null && target != null) MathStatsFinanceEngine.calculateAge(birth, target) else null

  Column(
    modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    OmniCard {
      OutlinedTextField(value = birthStr, onValueChange = { birthStr = it }, label = { Text("Birth Date (YYYY-MM-DD)") }, modifier = Modifier.fillMaxWidth())
      Spacer(Modifier.height(8.dp))
      OutlinedTextField(value = targetStr, onValueChange = { targetStr = it }, label = { Text("Calculate Age On (YYYY-MM-DD)") }, modifier = Modifier.fillMaxWidth())
    }
    if (res == null) {
      OmniCard { Text("Enter valid ISO dates like YYYY-MM-DD", color = MaterialTheme.colorScheme.error) }
    } else {
      res.onSuccess { a ->
        OmniCard {
          Text("${a.years} years, ${a.months} months, ${a.days} days", style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
          Spacer(Modifier.height(10.dp))
          OmniCopyRow("Born On", a.birthDayOfWeek)
          Spacer(Modifier.height(6.dp))
          OmniCopyRow("Total Days Lived", "${a.totalDays} days")
          Spacer(Modifier.height(6.dp))
          OmniCopyRow("Total Weeks", "${a.totalWeeks} weeks")
          Spacer(Modifier.height(6.dp))
          OmniCopyRow("Total Months", "${a.totalMonths} months")
          Spacer(Modifier.height(6.dp))
          OmniCopyRow("Next Birthday Countdown", "${a.daysUntilNextBirthday} days")
        }
      }.onFailure { err ->
        OmniCard { Text(err.message ?: "Error", color = MaterialTheme.colorScheme.error) }
      }
    }
  }
}

@Composable
fun DateDifferenceScreen() {
  var startDateStr by remember { mutableStateOf(LocalDate.now().minusDays(45).toString()) }
  var endDateStr by remember { mutableStateOf(LocalDate.now().toString()) }
  var includeTime by remember { mutableStateOf(false) }
  var startTimeStr by remember { mutableStateOf("09:00") }
  var endTimeStr by remember { mutableStateOf("17:30") }
  var inclusive by remember { mutableStateOf(false) }

  val sd = runCatching { LocalDate.parse(startDateStr.trim()) }.getOrNull()
  val ed = runCatching { LocalDate.parse(endDateStr.trim()) }.getOrNull()
  val st = if (includeTime) runCatching { LocalTime.parse(startTimeStr.trim()) }.getOrNull() else LocalTime.MIDNIGHT
  val et = if (includeTime) runCatching { LocalTime.parse(endTimeStr.trim()) }.getOrNull() else LocalTime.MIDNIGHT

  Column(
    modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    OmniCard {
      OutlinedTextField(value = startDateStr, onValueChange = { startDateStr = it }, label = { Text("Start Date (YYYY-MM-DD)") }, modifier = Modifier.fillMaxWidth())
      Spacer(Modifier.height(8.dp))
      OutlinedTextField(value = endDateStr, onValueChange = { endDateStr = it }, label = { Text("End Date (YYYY-MM-DD)") }, modifier = Modifier.fillMaxWidth())
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text("Inclusive counting (+1 day)")
        Switch(checked = inclusive, onCheckedChange = { inclusive = it })
      }
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text("Include time of day (HH:MM)")
        Switch(checked = includeTime, onCheckedChange = { includeTime = it })
      }
      if (includeTime) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedTextField(value = startTimeStr, onValueChange = { startTimeStr = it }, label = { Text("Start Time") }, modifier = Modifier.weight(1f))
          OutlinedTextField(value = endTimeStr, onValueChange = { endTimeStr = it }, label = { Text("End Time") }, modifier = Modifier.weight(1f))
        }
      }
    }
    if (sd != null && ed != null && st != null && et != null) {
      val diff = MathStatsFinanceEngine.calculateDateDifference(LocalDateTime.of(sd, st), LocalDateTime.of(ed, et), inclusive)
      OmniCard {
        OmniCopyRow("Calendar Span", "${diff.years}y ${diff.months}m ${diff.days}d")
        Spacer(Modifier.height(6.dp))
        OmniCopyRow("Total Days", "${diff.totalDays} days")
        Spacer(Modifier.height(6.dp))
        OmniCopyRow("Weeks + Remaining Days", "${diff.weeks} weeks, ${diff.remainingDaysAfterWeeks} days")
        if (includeTime) {
          Spacer(Modifier.height(6.dp))
          OmniCopyRow("Total Time", "${diff.hours} hours, ${diff.minutes} minutes")
        }
      }
    } else {
      OmniCard { Text("Enter valid YYYY-MM-DD dates and HH:MM times.", color = MaterialTheme.colorScheme.error) }
    }
  }
}

@Composable
fun RatioCalculatorScreen() {
  var aStr by remember { mutableStateOf("1920") }
  var bStr by remember { mutableStateOf("1080") }
  var cStr by remember { mutableStateOf("1280") }
  val a = aStr.toDoubleOrNull()
  val b = bStr.toDoubleOrNull()
  val c = cStr.toDoubleOrNull()

  Column(
    modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    OmniCard {
      OmniSectionHeader("Simplify Ratio A : B & Solve A : B = C : X")
      Spacer(Modifier.height(8.dp))
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(value = aStr, onValueChange = { aStr = it }, label = { Text("A") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
        OutlinedTextField(value = bStr, onValueChange = { bStr = it }, label = { Text("B") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
      }
      Spacer(Modifier.height(8.dp))
      OutlinedTextField(value = cStr, onValueChange = { cStr = it }, label = { Text("C (to solve X)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.fillMaxWidth())
    }
    if (a != null && b != null && b != 0.0 && a != 0.0) {
      val aInt = a.toLong()
      val bInt = b.toLong()
      val simplified = if (a == aInt.toDouble() && b == bInt.toDouble()) {
        val g = MathStatsFinanceEngine.gcd(aInt, bInt)
        "${aInt / g} : ${bInt / g}"
      } else {
        "1 : ${CalculatorEngine.formatNumber(b / a, 4)}"
      }
      OmniCard {
        OmniCopyRow("Simplified Ratio", simplified)
        if (c != null) {
          Spacer(Modifier.height(6.dp))
          OmniCopyRow("Solved X (where A:B = C:X)", CalculatorEngine.formatNumber((b * c) / a, 6))
        }
      }
    }
  }
}

@Composable
fun FractionCalculatorScreen() {
  var n1Str by remember { mutableStateOf("3") }
  var d1Str by remember { mutableStateOf("4") }
  var n2Str by remember { mutableStateOf("2") }
  var d2Str by remember { mutableStateOf("5") }
  var op by remember { mutableIntStateOf(0) } // 0:+ 1:- 2:* 3:/
  val ops = listOf("+", "−", "×", "÷")

  Column(
    modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    OmniCard {
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(value = n1Str, onValueChange = { n1Str = it }, label = { Text("Num 1") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
        OutlinedTextField(value = d1Str, onValueChange = { d1Str = it }, label = { Text("Den 1") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
      }
      Spacer(Modifier.height(8.dp))
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        ops.forEachIndexed { idx, s ->
          FilterChip(selected = op == idx, onClick = { op = idx }, label = { Text(s) })
        }
      }
      Spacer(Modifier.height(8.dp))
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(value = n2Str, onValueChange = { n2Str = it }, label = { Text("Num 2") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
        OutlinedTextField(value = d2Str, onValueChange = { d2Str = it }, label = { Text("Den 2") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
      }
    }
    val n1 = n1Str.toLongOrNull()
    val d1 = d1Str.toLongOrNull()
    val n2 = n2Str.toLongOrNull()
    val d2 = d2Str.toLongOrNull()
    if (n1 != null && d1 != null && n2 != null && d2 != null && d1 != 0L && d2 != 0L) {
      val raw = when (op) {
        0 -> MathStatsFinanceEngine.Fraction(n1 * d2 + n2 * d1, d1 * d2)
        1 -> MathStatsFinanceEngine.Fraction(n1 * d2 - n2 * d1, d1 * d2)
        2 -> MathStatsFinanceEngine.Fraction(n1 * n2, d1 * d2)
        else -> if (n2 != 0L) MathStatsFinanceEngine.Fraction(n1 * d2, d1 * n2) else null
      }
      if (raw != null) {
        val simp = raw.simplified()
        val cmp = when {
          n1 * d2 > n2 * d1 -> "Fraction 1 > Fraction 2"
          n1 * d2 < n2 * d1 -> "Fraction 1 < Fraction 2"
          else -> "Fraction 1 = Fraction 2"
        }
        OmniCard {
          OmniCopyRow("Simplified Result", simp.toString())
          Spacer(Modifier.height(6.dp))
          OmniCopyRow("Decimal", CalculatorEngine.formatNumber(simp.toDouble(), 8))
          Spacer(Modifier.height(6.dp))
          Text(cmp, style = MaterialTheme.typography.bodyMedium)
        }
      } else {
        OmniCard { Text("Cannot divide by zero fraction", color = MaterialTheme.colorScheme.error) }
      }
    }
  }
}
