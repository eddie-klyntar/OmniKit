package com.example.features

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.data.CurrencyCatalog
import com.example.core.data.CurrencyInfo
import com.example.core.data.RateSource
import com.example.core.design.BarDatum
import com.example.core.design.LocalSemanticColors
import com.example.core.design.MotionPreset
import com.example.core.design.OmniAnimatedResultText
import com.example.core.design.OmniBannerCard
import com.example.core.design.OmniBannerKind
import com.example.core.design.OmniBarChart
import com.example.core.design.OmniButton
import com.example.core.design.OmniCard
import com.example.core.design.OmniCopyRow
import com.example.core.design.OmniLoadingCard
import com.example.core.design.OmniOutlinedButton
import com.example.core.design.OmniSectionHeader
import com.example.core.design.OmniTextStyles
import com.example.core.design.OmniToolHintBanner
import com.example.core.design.rememberOmniMotion
import com.example.domain.CalculatorEngine
import com.example.domain.ProductUnit
import com.example.domain.UnitCategory
import com.example.domain.UnitConverterEngine
import com.example.domain.UnitDef
import com.example.domain.UnitPriceComparatorEngine

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UnitConverterScreen() {
  var category by remember { mutableStateOf(UnitCategory.LENGTH) }
  val units = UnitConverterEngine.unitsByCategory[category].orEmpty()
  var fromUnit by remember(category) { mutableStateOf(units.first()) }
  var toUnit by remember(category) { mutableStateOf(units.getOrElse(1) { units.first() }) }
  var inputText by remember { mutableStateOf("1") }
  var favPairs by remember { mutableStateOf(setOf("m->ft", "c->f", "kg->lb")) }

  var swapCount by remember { mutableIntStateOf(0) }
  val motion = rememberOmniMotion()
  val swapRotation by animateFloatAsState(
    targetValue = if (motion.isReduced) 0f else swapCount * 180f,
    animationSpec = motion.tweenSpec(MotionPreset.STANDARD),
    label = "unit_swap_rot",
  )

  val num = inputText.toDoubleOrNull()
  val converted = remember(num, fromUnit, toUnit) {
    if (num == null) null else UnitConverterEngine.convert(num, fromUnit, toUnit)
  }

  Column(
    modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      UnitCategory.entries.forEach { cat ->
        FilterChip(selected = category == cat, onClick = { category = cat }, label = { Text(cat.title) })
      }
    }

    OmniCard {
      OutlinedTextField(
        value = inputText,
        onValueChange = { inputText = it },
        label = { Text("Value (${fromUnit.symbol})") },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        modifier = Modifier.fillMaxWidth().testTag("unit_input"),
      )
      Spacer(Modifier.height(10.dp))
      UnitDropdown("From", units, fromUnit) { fromUnit = it }
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
        IconButton(onClick = {
          val tmp = fromUnit
          fromUnit = toUnit
          toUnit = tmp
          swapCount++
        }) {
          Icon(
            Icons.Default.SwapVert,
            contentDescription = "Swap units",
            modifier = Modifier.rotate(swapRotation),
          )
        }
      }
      UnitDropdown("To", units, toUnit) { toUnit = it }
    }

    if (converted != null) {
      OmniCard {
        Text("Converted Value", style = MaterialTheme.typography.labelMedium)
        OmniAnimatedResultText(
          text = "${CalculatorEngine.formatNumber(converted, 8)} ${toUnit.symbol}",
          style = OmniTextStyles.tabularDisplay(MaterialTheme.typography.headlineMedium),
        )
        Spacer(Modifier.height(8.dp))
        OmniCopyRow("${fromUnit.name} → ${toUnit.name}", "${CalculatorEngine.formatNumber(converted, 10)} ${toUnit.symbol}")
        Spacer(Modifier.height(8.dp))
        val pairKey = "${fromUnit.id}->${toUnit.id}"
        TextButton(onClick = {
          favPairs = if (pairKey in favPairs) favPairs - pairKey else favPairs + pairKey
        }) {
          Text(if (pairKey in favPairs) "★ Saved in Quick Favourites" else "☆ Save Conversion Pair")
        }
      }
    }

    if (num != null) {
      OmniCard {
        OmniSectionHeader("All ${category.title} Conversions")
        Spacer(Modifier.height(6.dp))
        units.forEach { u ->
          val v = UnitConverterEngine.convert(num, fromUnit, u)
          Row(modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("${u.name} (${u.symbol})", style = MaterialTheme.typography.bodyMedium)
            Text(CalculatorEngine.formatNumber(v, 6), fontWeight = FontWeight.SemiBold)
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun UnitDropdown(label: String, options: List<UnitDef>, selected: UnitDef, onSelect: (UnitDef) -> Unit) {
  var expanded by remember { mutableStateOf(false) }
  ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = !expanded }) {
    OutlinedTextField(
      value = "${selected.name} (${selected.symbol})",
      onValueChange = {},
      readOnly = true,
      label = { Text(label) },
      trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
      modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable).fillMaxWidth(),
    )
    ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
      options.forEach { u ->
        DropdownMenuItem(text = { Text("${u.name} (${u.symbol})") }, onClick = { onSelect(u); expanded = false })
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CurrencyConverterScreen(vm: MainViewModel) {
  val prefs by vm.prefs.collectAsStateWithLifecycle()
  val isLoading by vm.currencyLoading.collectAsStateWithLifecycle()
  val statusMsg by vm.currencyStatusMessage.collectAsStateWithLifecycle()
  val sem = LocalSemanticColors.current

  var amountStr by remember { mutableStateOf("100") }
  var fromCode by remember { mutableStateOf("USD") }
  var toCode by remember { mutableStateOf("INR") }
  var searchQuery by remember { mutableStateOf("") }
  var pickingForFrom by remember { mutableStateOf<Boolean?>(null) }
  var showManualDialog by remember { mutableStateOf(false) }
  var manualRateInput by remember { mutableStateOf("") }
  var recentCodes by remember { mutableStateOf(listOf("USD", "EUR", "INR", "GBP", "JPY")) }
  var favCodes by remember { mutableStateOf(setOf("USD", "INR", "EUR")) }

  val rateInfo = remember(fromCode, toCode, prefs.currencyCacheJson, prefs.currencyManualRatesJson, prefs.currencyLastUpdatedMs) {
    vm.resolveCurrencyRate(fromCode, toCode)
  }
  val fromInfo = CurrencyCatalog.find(fromCode)
  val toInfo = CurrencyCatalog.find(toCode)
  val amount = amountStr.toDoubleOrNull() ?: 0.0
  val converted = rateInfo.rate?.let { amount * it }

  Column(
    modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    OmniToolHintBanner(
      visible = "currency_converter" !in prefs.dismissedHintToolIds,
      tip = "Works completely offline with built-in baseline or manual rates. Tap Refresh only when you choose to fetch live rates from open.er-api.com.",
      onDismiss = { vm.dismissToolHint("currency_converter") },
    )

    if (isLoading) {
      OmniLoadingCard("Fetching latest exchange rates from open.er-api.com...")
    }

    OmniCard {
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Column(modifier = Modifier.weight(1f)) {
          val badgeColor = when (rateInfo.source) {
            RateSource.LIVE -> sem.success
            RateSource.MANUAL -> sem.info
            RateSource.CACHED -> sem.warning
            RateSource.BASELINE_OFFLINE -> MaterialTheme.colorScheme.secondary
          }
          Text("Rate Source: ${rateInfo.source.label}", color = badgeColor, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelLarge)
          Text("Last online sync: ${rateInfo.formattedTimestamp()}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        OmniOutlinedButton(onClick = { vm.refreshLiveRates() }, enabled = !isLoading) {
          Icon(Icons.Default.Refresh, contentDescription = "Refresh live rates")
          Spacer(Modifier.width(4.dp))
          Text(if (isLoading) "Syncing" else "Refresh")
        }
      }
      if (!statusMsg.isNullOrBlank()) {
        Spacer(Modifier.height(6.dp))
        Text(statusMsg!!, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
      }
    }

    OmniCard {
      OutlinedTextField(
        value = amountStr,
        onValueChange = { amountStr = it },
        label = { Text("Amount (${fromInfo.symbol} ${fromInfo.code})") },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        modifier = Modifier.fillMaxWidth(),
      )
      Spacer(Modifier.height(10.dp))
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
        OmniOutlinedButton(onClick = { pickingForFrom = true }, modifier = Modifier.weight(1f)) {
          Text("${fromInfo.code} (${fromInfo.symbol})")
        }
        IconButton(onClick = {
          val t = fromCode; fromCode = toCode; toCode = t
        }) {
          Icon(Icons.Default.SwapVert, contentDescription = "Reverse currencies")
        }
        OmniOutlinedButton(onClick = { pickingForFrom = false }, modifier = Modifier.weight(1f)) {
          Text("${toInfo.code} (${toInfo.symbol})")
        }
      }
      Spacer(Modifier.height(8.dp))
      FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        recentCodes.forEach { code ->
          FilterChip(
            selected = code == toCode,
            onClick = { toCode = code },
            label = { Text((if (code in favCodes) "★ " else "") + code) },
          )
        }
      }
    }

    OmniCard {
      if (converted != null && rateInfo.rate != null) {
        Text("${fromInfo.symbol} ${CalculatorEngine.formatNumber(amount, 2)} ${fromInfo.code} =", style = MaterialTheme.typography.bodyMedium)
        Text(
          "${toInfo.symbol} ${CalculatorEngine.formatNumber(converted, 4)} ${toInfo.code}",
          style = MaterialTheme.typography.headlineMedium,
          color = MaterialTheme.colorScheme.primary,
          fontWeight = FontWeight.Bold,
        )
        Spacer(Modifier.height(6.dp))
        Text("1 $fromCode = ${CalculatorEngine.formatNumber(rateInfo.rate, 6)} $toCode", style = MaterialTheme.typography.bodySmall)
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          OmniOutlinedButton(onClick = {
            manualRateInput = CalculatorEngine.formatNumber(rateInfo.rate, 6)
            showManualDialog = true
          }) {
            Icon(Icons.Default.Edit, contentDescription = null)
            Spacer(Modifier.width(4.dp))
            Text("Set Manual Rate")
          }
          if (rateInfo.source == RateSource.MANUAL) {
            TextButton(onClick = { vm.clearManualCurrencyRate(fromCode, toCode) }) {
              Text("Clear Manual")
            }
          }
        }
      } else {
        Text(rateInfo.errorMessage ?: "Unavailable", color = MaterialTheme.colorScheme.error)
      }
    }
  }

  if (pickingForFrom != null) {
    val isFrom = pickingForFrom!!
    val filtered = remember(searchQuery) {
      val q = searchQuery.trim().lowercase()
      if (q.isEmpty()) CurrencyCatalog.currencies
      else CurrencyCatalog.currencies.filter {
        it.code.lowercase().contains(q) || it.name.lowercase().contains(q) || it.symbol.lowercase().contains(q)
      }
    }
    AlertDialog(
      onDismissRequest = { pickingForFrom = null },
      title = { Text(if (isFrom) "Select Source Currency" else "Select Target Currency") },
      text = {
        Column(modifier = Modifier.height(360.dp)) {
          OutlinedTextField(value = searchQuery, onValueChange = { searchQuery = it }, label = { Text("Search currency") }, modifier = Modifier.fillMaxWidth())
          Spacer(Modifier.height(8.dp))
          Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
            filtered.forEach { c: CurrencyInfo ->
              Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                TextButton(onClick = {
                  if (isFrom) fromCode = c.code else toCode = c.code
                  recentCodes = (listOf(c.code) + recentCodes).distinct().take(6)
                  pickingForFrom = null
                }, modifier = Modifier.weight(1f)) {
                  Text("${c.code} (${c.symbol}) — ${c.name}", modifier = Modifier.fillMaxWidth())
                }
                TextButton(onClick = {
                  favCodes = if (c.code in favCodes) favCodes - c.code else favCodes + c.code
                }) {
                  Text(if (c.code in favCodes) "★" else "☆")
                }
              }
            }
          }
        }
      },
      confirmButton = { TextButton(onClick = { pickingForFrom = null }) { Text("Close") } },
    )
  }

  if (showManualDialog) {
    AlertDialog(
      onDismissRequest = { showManualDialog = false },
      title = { Text("Manual Rate: 1 $fromCode → $toCode") },
      text = {
        OutlinedTextField(
          value = manualRateInput,
          onValueChange = { manualRateInput = it },
          label = { Text("Exchange Rate") },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
          modifier = Modifier.fillMaxWidth(),
        )
      },
      confirmButton = {
        OmniButton(onClick = {
          manualRateInput.toDoubleOrNull()?.takeIf { it > 0.0 }?.let {
            vm.setManualCurrencyRate(fromCode, toCode, it)
          }
          showManualDialog = false
        }) { Text("Save Rate") }
      },
      dismissButton = { TextButton(onClick = { showManualDialog = false }) { Text("Cancel") } },
    )
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UnitPriceComparatorScreen(vm: MainViewModel) {
  val prefs by vm.prefs.collectAsStateWithLifecycle()
  var targetCurrency by remember { mutableStateOf("INR") }
  var qtyAStr by remember { mutableStateOf("100") }
  var unitA by remember { mutableStateOf(ProductUnit.GRAM) }
  var priceAStr by remember { mutableStateOf("100") }
  var curA by remember { mutableStateOf("INR") }

  var qtyBStr by remember { mutableStateOf("100") }
  var unitB by remember { mutableStateOf(ProductUnit.GRAM) }
  var priceBStr by remember { mutableStateOf("0.50") }
  var curB by remember { mutableStateOf("USD") }

  val rateA = remember(curA, targetCurrency, prefs.currencyCacheJson, prefs.currencyManualRatesJson) {
    vm.resolveCurrencyRate(curA, targetCurrency)
  }
  val rateB = remember(curB, targetCurrency, prefs.currencyCacheJson, prefs.currencyManualRatesJson) {
    vm.resolveCurrencyRate(curB, targetCurrency)
  }

  val comparison = remember(qtyAStr, unitA, priceAStr, rateA.rate, qtyBStr, unitB, priceBStr, rateB.rate) {
    val qA = qtyAStr.toDoubleOrNull() ?: 0.0
    val pA = priceAStr.toDoubleOrNull() ?: 0.0
    val qB = qtyBStr.toDoubleOrNull() ?: 0.0
    val pB = priceBStr.toDoubleOrNull() ?: 0.0
    val rA = rateA.rate ?: 1.0
    val rB = rateB.rate ?: 1.0
    UnitPriceComparatorEngine.compare(qA, unitA, pA, rA, qB, unitB, pB, rB)
  }

  Column(
    modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    OmniCard {
      OmniSectionHeader("Comparison Currency")
      Spacer(Modifier.height(6.dp))
      CurrencyPickerChipRow(selected = targetCurrency, onSelect = { targetCurrency = it })
    }

    ProductEntryCard("Product A", qtyAStr, { qtyAStr = it }, unitA, { unitA = it }, priceAStr, { priceAStr = it }, curA, { curA = it })
    ProductEntryCard("Product B", qtyBStr, { qtyBStr = it }, unitB, { unitB = it }, priceBStr, { priceBStr = it }, curB, { curB = it })

    if (!comparison.compatible) {
      OmniBannerCard(
        title = "Incompatible Dimensions",
        message = comparison.errorMessage ?: "Incompatible comparison",
        kind = OmniBannerKind.ERROR,
      )
    } else {
      val sym = CurrencyCatalog.find(targetCurrency).symbol
      OmniBannerCard(
        title = "Best Value: ${comparison.cheapestLabel}",
        message = "${CalculatorEngine.formatNumber(comparison.percentCheaper, 2)}% cheaper (${sym}${CalculatorEngine.formatNumber(comparison.absoluteDiffInTargetCurrency, 2)} saved per ${comparison.normUnitLabel})",
        kind = OmniBannerKind.SUCCESS,
      )
      OmniCard {
        OmniBarChart(
          bars = listOf(
            BarDatum("Product A", comparison.pricePerNormA, "$sym ${CalculatorEngine.formatNumber(comparison.pricePerNormA, 2)}", MaterialTheme.colorScheme.primary),
            BarDatum("Product B", comparison.pricePerNormB, "$sym ${CalculatorEngine.formatNumber(comparison.pricePerNormB, 2)}", MaterialTheme.colorScheme.tertiary),
          ),
        )
        Spacer(Modifier.height(10.dp))
        OmniCopyRow("Product A per ${comparison.normUnitLabel}", "$sym ${CalculatorEngine.formatNumber(comparison.pricePerNormA, 2)}")
        Spacer(Modifier.height(6.dp))
        OmniCopyRow("Product B per ${comparison.normUnitLabel}", "$sym ${CalculatorEngine.formatNumber(comparison.pricePerNormB, 2)}")
        if (unitA.dimension.name in listOf("WEIGHT", "VOLUME")) {
          val macroLabel = if (unitA.dimension.name == "WEIGHT") "1 kg" else "1 L"
          Spacer(Modifier.height(6.dp))
          OmniCopyRow("Product A per $macroLabel", "$sym ${CalculatorEngine.formatNumber(comparison.pricePerKgOrLOrItemA, 2)}")
          Spacer(Modifier.height(6.dp))
          OmniCopyRow("Product B per $macroLabel", "$sym ${CalculatorEngine.formatNumber(comparison.pricePerKgOrLOrItemB, 2)}")
        }
        Spacer(Modifier.height(8.dp))
        Text("Rates: 1 $curA = ${CalculatorEngine.formatNumber(rateA.rate ?: 1.0, 4)} $targetCurrency (${rateA.source.label}); 1 $curB = ${CalculatorEngine.formatNumber(rateB.rate ?: 1.0, 4)} $targetCurrency (${rateB.source.label})", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
      }
    }
  }
}

@Composable
private fun CurrencyPickerChipRow(selected: String, onSelect: (String) -> Unit) {
  Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
    listOf("INR", "USD", "EUR", "GBP", "JPY", "AUD", "CAD", "AED", "SGD").forEach { c ->
      FilterChip(selected = selected == c, onClick = { onSelect(c) }, label = { Text(c) })
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ProductEntryCard(
  title: String,
  qty: String,
  onQty: (String) -> Unit,
  unit: ProductUnit,
  onUnit: (ProductUnit) -> Unit,
  price: String,
  onPrice: (String) -> Unit,
  currency: String,
  onCurrency: (String) -> Unit,
) {
  OmniCard {
    OmniSectionHeader(title)
    Spacer(Modifier.height(6.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      OutlinedTextField(value = qty, onValueChange = onQty, label = { Text("Qty") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
      OutlinedTextField(value = price, onValueChange = onPrice, label = { Text("Price ($currency)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
    }
    Spacer(Modifier.height(6.dp))
    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
      ProductUnit.entries.forEach { u ->
        FilterChip(selected = unit == u, onClick = { onUnit(u) }, label = { Text(u.symbol) })
      }
    }
    Spacer(Modifier.height(4.dp))
    CurrencyPickerChipRow(selected = currency, onSelect = onCurrency)
  }
}

@Composable
fun FileSizeConverterScreen() {
  var valueStr by remember { mutableStateOf("1024") }
  val units = UnitConverterEngine.unitsByCategory.getValue(UnitCategory.DATA_STORAGE)
  var selected by remember { mutableStateOf(units.first { it.id == "mb" }) }
  val num = valueStr.toDoubleOrNull() ?: 0.0

  Column(
    modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    OmniCard {
      OutlinedTextField(value = valueStr, onValueChange = { valueStr = it }, label = { Text("Size Value") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.fillMaxWidth())
      Spacer(Modifier.height(8.dp))
      UnitDropdown("Unit", units, selected) { selected = it }
    }
    OmniCard {
      OmniSectionHeader("Decimal (SI) & Binary (IEC) Sizes")
      Spacer(Modifier.height(6.dp))
      units.forEach { u ->
        val res = UnitConverterEngine.convert(num, selected, u)
        OmniCopyRow("${u.name} (${u.symbol})", CalculatorEngine.formatNumber(res, 6))
        Spacer(Modifier.height(6.dp))
      }
    }
  }
}

@Composable
fun DataTransferTimeScreen() {
  var sizeGbStr by remember { mutableStateOf("4.5") }
  var speedMbpsStr by remember { mutableStateOf("100") }
  val sizeGb = sizeGbStr.toDoubleOrNull() ?: 0.0
  val speedMbps = speedMbpsStr.toDoubleOrNull() ?: 1.0
  val bits = sizeGb * 8_000_000_000.0
  val bps = (speedMbps * 1_000_000.0).coerceAtLeast(1.0)
  val totalSeconds = (bits / bps).toLong()
  val hrs = totalSeconds / 3600
  val mins = (totalSeconds % 3600) / 60
  val secs = totalSeconds % 60

  Column(
    modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    OmniCard {
      OutlinedTextField(value = sizeGbStr, onValueChange = { sizeGbStr = it }, label = { Text("File Size (GB)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.fillMaxWidth())
      Spacer(Modifier.height(8.dp))
      OutlinedTextField(value = speedMbpsStr, onValueChange = { speedMbpsStr = it }, label = { Text("Bandwidth (Mbps)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.fillMaxWidth())
    }
    OmniCard {
      OmniCopyRow("Estimated Transfer Time", "${hrs}h ${mins}m ${secs}s")
      Spacer(Modifier.height(6.dp))
      OmniCopyRow("Effective Throughput", "${CalculatorEngine.formatNumber(speedMbps / 8.0, 2)} MB/s")
    }
  }
}
