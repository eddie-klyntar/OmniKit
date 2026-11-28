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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.platform.LocalContext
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
import com.example.core.design.shareFileBytes
import com.example.core.design.shareTextContent
import com.example.domain.CalculatorEngine
import com.example.domain.ProductDimension
import com.example.domain.ProductUnit
import com.example.domain.UnitCategory
import com.example.domain.UnitConverterEngine
import com.example.domain.UnitDef
import com.example.domain.UnitPriceComparatorEngine

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun UnitConverterScreen(vm: MainViewModel) {
  val context = LocalContext.current
  val prefs by vm.prefs.collectAsStateWithLifecycle()
  var category by remember { mutableStateOf(UnitCategory.LENGTH) }
  val units = UnitConverterEngine.unitsByCategory[category].orEmpty()
  var fromUnit by remember(category) { mutableStateOf(units.first()) }
  var toUnit by remember(category) { mutableStateOf(units.getOrElse(1) { units.first() }) }
  var inputText by remember { mutableStateOf("1") }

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
    if (prefs.favouriteUnitPairs.isNotEmpty()) {
      OmniCard {
        OmniSectionHeader("Saved Favourites")
        Spacer(Modifier.height(6.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
          prefs.favouriteUnitPairs.forEach { encoded ->
            val catSplit = encoded.split(":")
            val pairCat = catSplit.getOrNull(0)?.let { name -> runCatching { UnitCategory.valueOf(name) }.getOrNull() }
            val arrowParts = (catSplit.getOrNull(1) ?: encoded).split("->")
            val fromId = arrowParts.getOrNull(0).orEmpty()
            val toId = arrowParts.getOrNull(1).orEmpty()
            FilterChip(
              selected = pairCat == category && fromUnit.id == fromId && toUnit.id == toId,
              onClick = {
                val targetCat = pairCat ?: UnitCategory.entries.firstOrNull { c ->
                  val list = UnitConverterEngine.unitsByCategory[c].orEmpty()
                  list.any { it.id == fromId } && list.any { it.id == toId }
                }
                if (targetCat != null) {
                  category = targetCat
                  val list = UnitConverterEngine.unitsByCategory[targetCat].orEmpty()
                  list.firstOrNull { it.id == fromId }?.let { fromUnit = it }
                  list.firstOrNull { it.id == toId }?.let { toUnit = it }
                }
              },
              label = { Text("$fromId → $toId") },
            )
          }
        }
      }
    }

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
      val displayStr = "${CalculatorEngine.formatNumber(converted, prefs.defaultDecimalPlaces)} ${toUnit.symbol}"
      val fullStr = "${CalculatorEngine.formatNumber(converted, 10)} ${toUnit.symbol}"
      OmniCard {
        Text("Converted Value", style = MaterialTheme.typography.labelMedium)
        OmniAnimatedResultText(
          text = displayStr,
          style = OmniTextStyles.tabularDisplay(MaterialTheme.typography.headlineMedium),
        )
        Spacer(Modifier.height(8.dp))
        OmniCopyRow(
          label = "${fromUnit.name} → ${toUnit.name}",
          value = fullStr,
          onShare = {
            shareTextContent(
              context,
              "Unit Conversion",
              "${inputText.trim()} ${fromUnit.symbol} = $fullStr (${category.title})",
            )
          },
        )
        Spacer(Modifier.height(8.dp))
        val pairKey = "${category.name}:${fromUnit.id}->${toUnit.id}"
        val isSaved = pairKey in prefs.favouriteUnitPairs
        TextButton(onClick = { vm.toggleFavouriteUnitPair(pairKey) }) {
          Text(if (isSaved) "★ Saved in Favourites" else "☆ Save Conversion Pair")
        }
      }
    }

    if (num != null) {
      OmniCard {
        OmniSectionHeader(
          title = "All ${category.title} Conversions",
          action = {
            Row {
              IconButton(onClick = {
                val report = buildString {
                  appendLine("${category.title} Conversions for $num ${fromUnit.symbol}")
                  units.forEach { u ->
                    val v = UnitConverterEngine.convert(num, fromUnit, u)
                    appendLine("${u.name} (${u.symbol}): ${CalculatorEngine.formatNumber(v, 6)}")
                  }
                }
                shareTextContent(context, "${category.title} Table", report)
              }) {
                Icon(Icons.Default.Share, contentDescription = "Share Conversion Table")
              }
              IconButton(onClick = {
                val report = buildString {
                  appendLine("${category.title} Conversions for $num ${fromUnit.symbol}")
                  units.forEach { u ->
                    val v = UnitConverterEngine.convert(num, fromUnit, u)
                    appendLine("${u.name} (${u.symbol}): ${CalculatorEngine.formatNumber(v, 6)}")
                  }
                }
                shareFileBytes(context, "omnikit_${category.name.lowercase()}_conversions.txt", "text/plain", report.toByteArray(), "Export Table")
              }) {
                Icon(Icons.Default.Download, contentDescription = "Export Conversion Table")
              }
            }
          },
        )
        Spacer(Modifier.height(6.dp))
        units.forEach { u ->
          val v = UnitConverterEngine.convert(num, fromUnit, u)
          Row(modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("${u.name} (${u.symbol})", style = MaterialTheme.typography.bodyMedium)
            Text(CalculatorEngine.formatNumber(v, prefs.defaultDecimalPlaces.coerceAtLeast(4)), fontWeight = FontWeight.SemiBold)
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
  val context = LocalContext.current
  val prefs by vm.prefs.collectAsStateWithLifecycle()
  val isLoading by vm.currencyLoading.collectAsStateWithLifecycle()
  val statusMsg by vm.currencyStatusMessage.collectAsStateWithLifecycle()
  val sem = LocalSemanticColors.current

  var amountStr by remember { mutableStateOf("100") }
  var fromCode by remember { mutableStateOf(prefs.defaultCurrencyCode.ifBlank { "USD" }) }
  var toCode by remember { mutableStateOf(if (prefs.defaultCurrencyCode == "INR") "USD" else "INR") }
  var initializedFromPrefs by remember { mutableStateOf(false) }
  LaunchedEffect(prefs.defaultCurrencyCode) {
    if (!initializedFromPrefs && prefs.defaultCurrencyCode.isNotBlank()) {
      fromCode = prefs.defaultCurrencyCode
      if (toCode == fromCode) toCode = if (fromCode == "USD") "INR" else "USD"
      initializedFromPrefs = true
    }
  }

  var searchQuery by remember { mutableStateOf("") }
  var pickingForFrom by remember { mutableStateOf<Boolean?>(null) }
  var showManualDialog by remember { mutableStateOf(false) }
  var manualRateInput by remember { mutableStateOf("") }

  val quickCodes = remember(prefs.favouriteCurrencies, prefs.recentCurrencies) {
    (prefs.favouriteCurrencies + prefs.recentCurrencies + listOf("USD", "EUR", "INR", "GBP", "JPY")).distinct().take(10)
  }

  val rateInfo = remember(fromCode, toCode, prefs.currencyCacheJson, prefs.currencyManualRatesJson, prefs.currencyLastUpdatedMs) {
    vm.resolveCurrencyRate(fromCode, toCode)
  }
  val fromInfo = CurrencyCatalog.find(fromCode)
  val toInfo = CurrencyCatalog.find(toCode)
  val amount = (amountStr.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0)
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
        quickCodes.forEach { code ->
          val isFav = code in prefs.favouriteCurrencies
          FilterChip(
            selected = code == toCode,
            onClick = {
              toCode = code
              vm.recordRecentCurrency(code)
            },
            label = { Text((if (isFav) "★ " else "") + code) },
          )
        }
      }
    }

    OmniCard {
      if (converted != null && rateInfo.rate != null) {
        val formattedConverted = "${toInfo.symbol} ${CalculatorEngine.formatNumber(converted, prefs.defaultDecimalPlaces)} ${toInfo.code}"
        Text("${fromInfo.symbol} ${CalculatorEngine.formatNumber(amount, 2)} ${fromInfo.code} =", style = MaterialTheme.typography.bodyMedium)
        Text(
          text = formattedConverted,
          style = MaterialTheme.typography.headlineMedium,
          color = MaterialTheme.colorScheme.primary,
          fontWeight = FontWeight.Bold,
        )
        Spacer(Modifier.height(6.dp))
        Text("1 $fromCode = ${CalculatorEngine.formatNumber(rateInfo.rate, 6)} $toCode", style = MaterialTheme.typography.bodySmall)
        Spacer(Modifier.height(8.dp))
        OmniCopyRow(
          label = "Conversion Summary",
          value = "${CalculatorEngine.formatNumber(amount, 2)} $fromCode = $formattedConverted",
          onShare = {
            shareTextContent(
              context,
              "Currency Conversion",
              "${fromInfo.symbol} ${CalculatorEngine.formatNumber(amount, 2)} $fromCode = $formattedConverted\nRate: 1 $fromCode = ${CalculatorEngine.formatNumber(rateInfo.rate, 6)} $toCode (${rateInfo.source.label})",
            )
          },
        )
        Spacer(Modifier.height(8.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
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
                  vm.recordRecentCurrency(c.code)
                  pickingForFrom = null
                }, modifier = Modifier.weight(1f)) {
                  Text("${c.code} (${c.symbol}) — ${c.name}", modifier = Modifier.fillMaxWidth())
                }
                TextButton(onClick = { vm.toggleFavouriteCurrency(c.code) }) {
                  Text(if (c.code in prefs.favouriteCurrencies) "★" else "☆")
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

private data class ProductOfferDraft(
  val id: Long,
  val name: String,
  val qty: String,
  val unit: ProductUnit,
  val price: String,
  val currency: String,
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun UnitPriceComparatorScreen(vm: MainViewModel) {
  val context = LocalContext.current
  val prefs by vm.prefs.collectAsStateWithLifecycle()
  var targetCurrency by remember { mutableStateOf(prefs.defaultCurrencyCode.ifBlank { "INR" }) }
  var nextId by remember { mutableIntStateOf(3) }
  val offers = remember {
    mutableStateListOf(
      ProductOfferDraft(1L, "Product A", "500", ProductUnit.GRAM, "120", "INR"),
      ProductOfferDraft(2L, "Product B", "1", ProductUnit.KILOGRAM, "2.50", "USD"),
    )
  }

  val domainOffers = offers.map { d ->
    val r = vm.resolveCurrencyRate(d.currency, targetCurrency).rate ?: 1.0
    UnitPriceComparatorEngine.ProductOffer(
      id = d.id,
      name = d.name.ifBlank { "Product ${d.id}" },
      qty = d.qty.toDoubleOrNull() ?: 0.0,
      unit = d.unit,
      price = d.price.toDoubleOrNull() ?: 0.0,
      rateToTarget = r,
    )
  }
  val comparison = remember(domainOffers, prefs.currencyCacheJson, prefs.currencyManualRatesJson, targetCurrency) {
    UnitPriceComparatorEngine.compareMultiple(domainOffers)
  }
  val sym = CurrencyCatalog.find(targetCurrency).symbol

  Column(
    modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    OmniCard {
      OmniSectionHeader(
        title = "Comparison Currency (${offers.size} products)",
        action = {
          if (offers.size < 8) {
            TextButton(onClick = {
              val labelChar = ('A'.code + offers.size).toChar()
              offers.add(
                ProductOfferDraft(
                  id = nextId.toLong(),
                  name = "Product $labelChar",
                  qty = "100",
                  unit = offers.firstOrNull()?.unit ?: ProductUnit.GRAM,
                  price = "10",
                  currency = targetCurrency,
                ),
              )
              nextId++
            }) {
              Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(Modifier.width(4.dp))
              Text("Add Product")
            }
          }
        },
      )
      Spacer(Modifier.height(6.dp))
      CurrencyPickerChipRow(selected = targetCurrency, onSelect = { targetCurrency = it })
    }

    offers.forEachIndexed { idx, draft ->
      ProductEntryCard(
        name = draft.name,
        onName = { offers[idx] = draft.copy(name = it) },
        qty = draft.qty,
        onQty = { offers[idx] = draft.copy(qty = it) },
        unit = draft.unit,
        onUnit = { offers[idx] = draft.copy(unit = it) },
        price = draft.price,
        onPrice = { offers[idx] = draft.copy(price = it) },
        currency = draft.currency,
        onCurrency = { offers[idx] = draft.copy(currency = it) },
        canDelete = offers.size > 2,
        onDelete = { offers.removeAt(idx) },
      )
    }

    if (!comparison.compatible) {
      OmniBannerCard(
        title = "Incompatible Comparison",
        message = comparison.errorMessage ?: "All products must share the same dimension and positive quantities.",
        kind = OmniBannerKind.ERROR,
      )
    } else {
      OmniBannerCard(
        title = "Best Value: ${comparison.cheapestName}",
        message = "Spread across ${comparison.items.size} products: up to ${CalculatorEngine.formatNumber(comparison.maxSpreadPercent, 2)}% difference vs ${comparison.costliestName}",
        kind = OmniBannerKind.SUCCESS,
      )
      OmniCard {
        val sorted = comparison.items.sortedBy { it.rank }
        val cs = MaterialTheme.colorScheme
        val sem = LocalSemanticColors.current
        OmniBarChart(
          bars = sorted.mapIndexed { idx, item ->
            BarDatum(
              label = item.offer.name.take(10),
              value = item.pricePerNorm,
              formattedValue = "$sym ${CalculatorEngine.formatNumber(item.pricePerNorm, 2)}",
              color = if (idx == 0) sem.success else cs.primary,
            )
          },
        )
        Spacer(Modifier.height(10.dp))
        sorted.forEach { item ->
          val tag = if (item.rank == 1) "#1 Best Value" else "#${item.rank} (+${CalculatorEngine.formatNumber(item.percentMoreThanCheapest, 1)}%)"
          OmniCopyRow(
            label = "$tag • ${item.offer.name} (per ${comparison.normUnitLabel})",
            value = "$sym ${CalculatorEngine.formatNumber(item.pricePerNorm, 2)}" +
              if (item.offer.unit.dimension in listOf(ProductDimension.WEIGHT, ProductDimension.VOLUME)) {
                " • $sym ${CalculatorEngine.formatNumber(item.pricePerMacro, 2)} / ${comparison.macroUnitLabel}"
              } else "",
          )
          Spacer(Modifier.height(6.dp))
        }
        val reportText = buildString {
          appendLine("OmniKit Unit Price Comparison ($targetCurrency)")
          appendLine("Normalized unit: ${comparison.normUnitLabel}")
          sorted.forEach { item ->
            appendLine("#${item.rank} ${item.offer.name}: $sym ${CalculatorEngine.formatNumber(item.pricePerNorm, 2)} / ${comparison.normUnitLabel} (+${CalculatorEngine.formatNumber(item.percentMoreThanCheapest, 1)}%)")
          }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          OmniOutlinedButton(onClick = { shareTextContent(context, "Unit Price Comparison", reportText) }) {
            Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(4.dp))
            Text("Share Report")
          }
          OmniOutlinedButton(onClick = {
            shareFileBytes(context, "omnikit_unit_price_comparison.txt", "text/plain", reportText.toByteArray(), "Export Comparison")
          }) {
            Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(4.dp))
            Text("Export TXT")
          }
        }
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
  name: String,
  onName: (String) -> Unit,
  qty: String,
  onQty: (String) -> Unit,
  unit: ProductUnit,
  onUnit: (ProductUnit) -> Unit,
  price: String,
  onPrice: (String) -> Unit,
  currency: String,
  onCurrency: (String) -> Unit,
  canDelete: Boolean,
  onDelete: () -> Unit,
) {
  OmniCard {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      OutlinedTextField(
        value = name,
        onValueChange = onName,
        label = { Text("Product Name") },
        singleLine = true,
        modifier = Modifier.weight(1f),
      )
      if (canDelete) {
        IconButton(onClick = onDelete) {
          Icon(Icons.Default.Delete, contentDescription = "Remove product", tint = MaterialTheme.colorScheme.error)
        }
      }
    }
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
