package com.example.features

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Download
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.design.DonutSlice
import com.example.core.design.LocalSemanticColors
import com.example.core.design.OmniAnimatedResultText
import com.example.core.design.OmniBannerCard
import com.example.core.design.OmniBannerKind
import com.example.core.design.OmniCard
import com.example.core.design.OmniCopyRow
import com.example.core.design.OmniDonutChart
import com.example.core.design.OmniOutlinedButton
import com.example.core.design.OmniProgressRing
import com.example.core.design.OmniSectionHeader
import com.example.core.design.OmniTextStyles
import com.example.core.design.shareFileBytes
import com.example.core.design.shareTextContent
import com.example.domain.CalculatorEngine
import com.example.domain.MathStatsFinanceEngine

@Composable
fun LoanEmiScreen(vm: MainViewModel) {
  val context = LocalContext.current
  val prefs by vm.prefs.collectAsStateWithLifecycle()
  var principalStr by remember { mutableStateOf("500000") }
  var rateStr by remember { mutableStateOf("8.5") }
  var monthsStr by remember { mutableStateOf("60") }
  var prepayStr by remember { mutableStateOf("0") }
  var paymentsPerYear by remember { mutableIntStateOf(12) }
  var useFlatRate by remember { mutableStateOf(false) }
  var showAllSchedule by remember { mutableStateOf(false) }

  val p = (principalStr.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0)
  val r = (rateStr.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0)
  val m = (monthsStr.toIntOrNull() ?: 12).coerceIn(1, 600)
  val pre = (prepayStr.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0)
  val cs = MaterialTheme.colorScheme
  val sem = LocalSemanticColors.current

  val res = remember(p, r, m, pre, paymentsPerYear, useFlatRate) {
    if (useFlatRate) MathStatsFinanceEngine.calculateFlatRateLoan(p, r, m / 12.0, paymentsPerYear)
    else MathStatsFinanceEngine.calculateReducingBalanceLoan(p, r, m, paymentsPerYear, pre)
  }

  val csvContent = remember(res) {
    buildString {
      appendLine("Period,Payment,Principal,Interest,RemainingBalance")
      res.schedule.forEach { row ->
        appendLine("${row.period},${"%.2f".format(row.payment)},${"%.2f".format(row.principalPaid)},${"%.2f".format(row.interestPaid)},${"%.2f".format(row.remainingBalance)}")
      }
    }
  }
  val saveCsvLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/csv")) { uri ->
    if (uri != null) {
      runCatching {
        context.contentResolver.openOutputStream(uri)?.use { it.write(csvContent.toByteArray()) }
        Toast.makeText(context, "Amortization schedule saved", Toast.LENGTH_SHORT).show()
      }.onFailure {
        Toast.makeText(context, "Failed to save CSV: ${it.message}", Toast.LENGTH_SHORT).show()
      }
    }
  }

  Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
    OmniCard {
      OutlinedTextField(value = principalStr, onValueChange = { principalStr = it }, label = { Text("Loan Principal (${prefs.defaultCurrencyCode})") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.fillMaxWidth())
      Spacer(Modifier.height(8.dp))
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(value = rateStr, onValueChange = { rateStr = it }, label = { Text("Annual Interest (%)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
        OutlinedTextField(value = monthsStr, onValueChange = { monthsStr = it }, label = { Text("Duration (Months)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
      }
      Spacer(Modifier.height(8.dp))
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FilterChip(selected = paymentsPerYear == 12, onClick = { paymentsPerYear = 12 }, label = { Text("Monthly") })
        FilterChip(selected = paymentsPerYear == 4, onClick = { paymentsPerYear = 4 }, label = { Text("Quarterly") })
        FilterChip(selected = paymentsPerYear == 1, onClick = { paymentsPerYear = 1 }, label = { Text("Yearly") })
      }
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text("Flat-rate calculation (instead of reducing-balance)")
        Switch(checked = useFlatRate, onCheckedChange = { useFlatRate = it })
      }
      if (!useFlatRate) {
        OutlinedTextField(value = prepayStr, onValueChange = { prepayStr = it }, label = { Text("Extra Prepayment per Period") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.fillMaxWidth())
      }
    }

    OmniCard {
      Text(if (useFlatRate) "Flat-Rate Periodic Payment" else "Reducing-Balance EMI", style = MaterialTheme.typography.labelMedium)
      OmniAnimatedResultText(
        text = CalculatorEngine.formatNumber(res.emi, 2),
        style = OmniTextStyles.tabularDisplay(MaterialTheme.typography.headlineMedium),
      )
      if (res.totalPayment > 0) {
        Spacer(Modifier.height(12.dp))
        OmniDonutChart(
          slices = listOf(
            DonutSlice("Principal", p, cs.primary, CalculatorEngine.formatNumber(p, 0)),
            DonutSlice("Interest", res.totalInterest, sem.warning, CalculatorEngine.formatNumber(res.totalInterest, 0)),
          ),
          centerTitle = CalculatorEngine.formatNumber(res.totalPayment, 0),
          centerSubtitle = "Total Outflow",
        )
      }
      Spacer(Modifier.height(10.dp))
      OmniCopyRow("Total Interest", CalculatorEngine.formatNumber(res.totalInterest, 2))
      Spacer(Modifier.height(6.dp))
      OmniCopyRow(
        label = "Total Payment (Principal + Interest)",
        value = CalculatorEngine.formatNumber(res.totalPayment, 2),
        onShare = {
          shareTextContent(
            context,
            "Loan EMI Summary",
            "Principal: ${CalculatorEngine.formatNumber(p, 2)}\nRate: $r% ($m months)\nPeriodic Payment: ${CalculatorEngine.formatNumber(res.emi, 2)}\nTotal Interest: ${CalculatorEngine.formatNumber(res.totalInterest, 2)}\nTotal Outflow: ${CalculatorEngine.formatNumber(res.totalPayment, 2)}",
          )
        },
      )
    }

    if (res.schedule.isNotEmpty()) {
      val visibleRows = if (showAllSchedule) res.schedule else res.schedule.take(24)
      OmniCard {
        OmniSectionHeader(
          title = "Amortization Schedule (${res.schedule.size} periods)",
          action = {
            Row {
              IconButton(onClick = {
                shareFileBytes(context, "loan_amortization_schedule.csv", "text/csv", csvContent.toByteArray(), "Share Amortization CSV")
              }) {
                Icon(Icons.Default.Share, contentDescription = "Share Schedule CSV")
              }
              IconButton(onClick = { saveCsvLauncher.launch("omnikit_loan_schedule.csv") }) {
                Icon(Icons.Default.Download, contentDescription = "Save Schedule CSV")
              }
            }
          },
        )
        Spacer(Modifier.height(6.dp))
        visibleRows.forEach { row ->
          Row(modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("#${row.period}", style = OmniTextStyles.tabularBody(MaterialTheme.typography.bodySmall))
            Text("P: ${CalculatorEngine.formatNumber(row.principalPaid, 0)}", style = OmniTextStyles.tabularBody(MaterialTheme.typography.bodySmall))
            Text("I: ${CalculatorEngine.formatNumber(row.interestPaid, 0)}", style = OmniTextStyles.tabularBody(MaterialTheme.typography.bodySmall))
            Text("Bal: ${CalculatorEngine.formatNumber(row.remainingBalance, 0)}", style = OmniTextStyles.tabularBody(MaterialTheme.typography.bodySmall), fontWeight = FontWeight.SemiBold)
          }
        }
        if (res.schedule.size > 24) {
          TextButton(onClick = { showAllSchedule = !showAllSchedule }) {
            Text(if (showAllSchedule) "Show First 24 Periods" else "Show All ${res.schedule.size} Periods")
          }
        }
      }
    }

    OmniBannerCard(
      title = "Calculation Basis",
      message = "Assumes fixed nominal interest and equal periodic intervals; prepayments directly reduce remaining principal.",
      kind = OmniBannerKind.INFO,
    )
  }
}

@Composable
fun SavingsGoalScreen() {
  val context = LocalContext.current
  var targetStr by remember { mutableStateOf("100000") }
  var currentStr by remember { mutableStateOf("25000") }
  var contribStr by remember { mutableStateOf("3500") }
  var contribFreq by remember { mutableIntStateOf(12) }
  var rateStr by remember { mutableStateOf("6.0") }
  var targetMonthsStr by remember { mutableStateOf("18") }

  val target = targetStr.toDoubleOrNull() ?: 0.0
  val current = currentStr.toDoubleOrNull() ?: 0.0
  val monthlyEq = (contribStr.toDoubleOrNull() ?: 0.0) * contribFreq / 12.0
  val rate = rateStr.toDoubleOrNull() ?: 0.0
  val tMonths = targetMonthsStr.toIntOrNull() ?: 12

  val res = remember(target, current, monthlyEq, rate, tMonths) {
    MathStatsFinanceEngine.calculateSavingsGoal(target, current, monthlyEq, rate, tMonths)
  }

  Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
    OmniCard {
      OutlinedTextField(value = targetStr, onValueChange = { targetStr = it }, label = { Text("Target Amount") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.fillMaxWidth())
      Spacer(Modifier.height(8.dp))
      OutlinedTextField(value = currentStr, onValueChange = { currentStr = it }, label = { Text("Current Savings") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.fillMaxWidth())
      Spacer(Modifier.height(8.dp))
      OutlinedTextField(value = contribStr, onValueChange = { contribStr = it }, label = { Text("Periodic Contribution") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.fillMaxWidth())
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FilterChip(selected = contribFreq == 52, onClick = { contribFreq = 52 }, label = { Text("Weekly") })
        FilterChip(selected = contribFreq == 12, onClick = { contribFreq = 12 }, label = { Text("Monthly") })
        FilterChip(selected = contribFreq == 1, onClick = { contribFreq = 1 }, label = { Text("Yearly") })
      }
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(value = rateStr, onValueChange = { rateStr = it }, label = { Text("Annual Interest (%)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
        OutlinedTextField(value = targetMonthsStr, onValueChange = { targetMonthsStr = it }, label = { Text("Target Months") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
      }
    }
    OmniCard {
      Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        OmniProgressRing(
          progress = (res.progressPercent / 100.0).toFloat(),
          size = 148.dp,
          activeColor = if (res.progressPercent >= 100.0) LocalSemanticColors.current.success else MaterialTheme.colorScheme.primary,
        ) {
          Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
              "${"%.1f".format(res.progressPercent)}%",
              style = OmniTextStyles.tabularDisplay(MaterialTheme.typography.headlineSmall),
              color = MaterialTheme.colorScheme.primary,
            )
            Text("Funded", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
          }
        }
      }
      Spacer(Modifier.height(10.dp))
      OmniCopyRow("Remaining Amount", CalculatorEngine.formatNumber(res.remainingAmount, 2))
      Spacer(Modifier.height(6.dp))
      val timeText = if (res.monthsToGoal >= 1200) "100+ years" else "${res.monthsToGoal} months"
      OmniCopyRow("Estimated Time to Goal", timeText)
      Spacer(Modifier.height(6.dp))
      OmniCopyRow("Estimated Interest Earned", CalculatorEngine.formatNumber(res.totalInterestEarned, 2))
      Spacer(Modifier.height(6.dp))
      OmniCopyRow(
        label = "Required Monthly for $tMonths-mo Target",
        value = CalculatorEngine.formatNumber(res.requiredMonthlyForTargetMonths, 2),
        onShare = {
          shareTextContent(
            context,
            "Savings Goal Plan",
            "Target: ${CalculatorEngine.formatNumber(target, 2)}\nCurrent: ${CalculatorEngine.formatNumber(current, 2)}\nRemaining: ${CalculatorEngine.formatNumber(res.remainingAmount, 2)}\nTime to Goal: $timeText\nRequired Monthly ($tMonths mo): ${CalculatorEngine.formatNumber(res.requiredMonthlyForTargetMonths, 2)}",
          )
        },
      )
    }
  }
}

@Composable
fun InterestCalculatorScreen() {
  val context = LocalContext.current
  val cs = MaterialTheme.colorScheme
  val sem = LocalSemanticColors.current
  var principalStr by remember { mutableStateOf("10000") }
  var rateStr by remember { mutableStateOf("7.5") }
  var yearsStr by remember { mutableStateOf("10") }
  var monthlyContribStr by remember { mutableStateOf("200") }
  var isCompound by remember { mutableStateOf(true) }
  var compFreq by remember { mutableIntStateOf(12) }
  var showYearTable by remember { mutableStateOf(false) }

  val res = remember(principalStr, rateStr, yearsStr, monthlyContribStr, isCompound, compFreq) {
    MathStatsFinanceEngine.calculateInterest(
      principal = principalStr.toDoubleOrNull() ?: 0.0,
      annualRatePercent = rateStr.toDoubleOrNull() ?: 0.0,
      years = yearsStr.toIntOrNull() ?: 1,
      isCompound = isCompound,
      compoundsPerYear = compFreq,
      monthlyContribution = monthlyContribStr.toDoubleOrNull() ?: 0.0,
    )
  }

  Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
    OmniCard {
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FilterChip(selected = isCompound, onClick = { isCompound = true }, label = { Text("Compound Interest") })
        FilterChip(selected = !isCompound, onClick = { isCompound = false }, label = { Text("Simple Interest") })
      }
      OutlinedTextField(value = principalStr, onValueChange = { principalStr = it }, label = { Text("Initial Principal") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.fillMaxWidth())
      Spacer(Modifier.height(8.dp))
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(value = rateStr, onValueChange = { rateStr = it }, label = { Text("Annual Rate (%)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
        OutlinedTextField(value = yearsStr, onValueChange = { yearsStr = it }, label = { Text("Years") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
      }
      Spacer(Modifier.height(8.dp))
      OutlinedTextField(value = monthlyContribStr, onValueChange = { monthlyContribStr = it }, label = { Text("Monthly Contribution") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.fillMaxWidth())
      if (isCompound) {
        Spacer(Modifier.height(6.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          listOf(1 to "Annual", 4 to "Quarterly", 12 to "Monthly", 365 to "Daily").forEach { (f, lbl) ->
            FilterChip(selected = compFreq == f, onClick = { compFreq = f }, label = { Text(lbl) })
          }
        }
      }
    }

    OmniCard {
      OmniDonutChart(
        slices = listOf(
          DonutSlice("Contributions", res.totalContributions, sem.info, CalculatorEngine.formatNumber(res.totalContributions, 0)),
          DonutSlice("Interest", res.totalInterest, cs.primary, CalculatorEngine.formatNumber(res.totalInterest, 0)),
        ),
        centerTitle = CalculatorEngine.formatNumber(res.finalAmount, 0),
        centerSubtitle = "Final Balance",
      )
      Spacer(Modifier.height(10.dp))
      OmniCopyRow(
        label = "Final Balance",
        value = CalculatorEngine.formatNumber(res.finalAmount, 2),
        onShare = {
          shareTextContent(
            context,
            "Interest Growth Summary",
            "${if (isCompound) "Compound" else "Simple"} Interest Summary\nContributions: ${CalculatorEngine.formatNumber(res.totalContributions, 2)}\nInterest Earned: ${CalculatorEngine.formatNumber(res.totalInterest, 2)}\nFinal Balance: ${CalculatorEngine.formatNumber(res.finalAmount, 2)}",
          )
        },
        onExport = {
          val csv = buildString {
            appendLine("Year,Contributions,Balance,InterestEarned")
            res.points.forEach { pt ->
              appendLine("${pt.year},${"%.2f".format(pt.principalTotal)},${"%.2f".format(pt.balance)},${"%.2f".format(pt.balance - pt.principalTotal)}")
            }
          }
          shareFileBytes(context, "interest_growth_schedule.csv", "text/csv", csv.toByteArray(), "Export Interest CSV")
        },
      )
      Spacer(Modifier.height(6.dp))
      OmniCopyRow("Total Contributions", CalculatorEngine.formatNumber(res.totalContributions, 2))
      Spacer(Modifier.height(6.dp))
      OmniCopyRow("Total Interest Earned", CalculatorEngine.formatNumber(res.totalInterest, 2))
      if (res.points.size >= 2) {
        Spacer(Modifier.height(12.dp))
        OmniSectionHeader(
          title = "Growth Curve",
          action = {
            TextButton(onClick = { showYearTable = !showYearTable }) {
              Text(if (showYearTable) "Hide Table" else "Year Table")
            }
          },
        )
        Spacer(Modifier.height(4.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
          LegendDot(cs.primary, "Total Balance")
          LegendDot(sem.info, "Contributions")
        }
        Canvas(modifier = Modifier.fillMaxWidth().height(160.dp).padding(top = 8.dp)) {
          val gridColor = cs.onSurface.copy(alpha = 0.1f)
          for (i in 0..3) {
            val gy = size.height * (i / 3f)
            drawLine(gridColor, Offset(0f, gy), Offset(size.width, gy), strokeWidth = 1f)
          }
          val maxVal = res.points.maxOf { it.balance }.coerceAtLeast(1.0).toFloat()
          val stepX = size.width / (res.points.size - 1).coerceAtLeast(1)
          val balPath = Path()
          val priPath = Path()
          res.points.forEachIndexed { idx, pt ->
            val x = idx * stepX
            val yBal = size.height - (pt.balance.toFloat() / maxVal) * size.height
            val yPri = size.height - (pt.principalTotal.toFloat() / maxVal) * size.height
            if (idx == 0) { balPath.moveTo(x, yBal); priPath.moveTo(x, yPri) }
            else { balPath.lineTo(x, yBal); priPath.lineTo(x, yPri) }
          }
          drawPath(priPath, color = sem.info, style = Stroke(width = 3.dp.toPx()))
          drawPath(balPath, color = cs.primary, style = Stroke(width = 4.dp.toPx()))
        }
        if (showYearTable) {
          Spacer(Modifier.height(8.dp))
          res.points.forEach { pt ->
            Row(modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp), horizontalArrangement = Arrangement.SpaceBetween) {
              Text("Yr ${pt.year}", style = OmniTextStyles.tabularBody(MaterialTheme.typography.bodySmall))
              Text("Contrib: ${CalculatorEngine.formatNumber(pt.principalTotal, 0)}", style = OmniTextStyles.tabularBody(MaterialTheme.typography.bodySmall))
              Text("Bal: ${CalculatorEngine.formatNumber(pt.balance, 0)}", style = OmniTextStyles.tabularBody(MaterialTheme.typography.bodySmall), fontWeight = FontWeight.SemiBold)
            }
          }
        }
      }
    }
  }
}

@Composable
private fun LegendDot(color: androidx.compose.ui.graphics.Color, label: String) {
  Row(verticalAlignment = Alignment.CenterVertically) {
    Box(Modifier.size(8.dp).clip(CircleShape).background(color))
    Spacer(Modifier.width(4.dp))
    Text(label, style = MaterialTheme.typography.labelSmall)
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TaxCalculatorScreen() {
  val context = LocalContext.current
  var amountStr by remember { mutableStateOf("1000") }
  var isInclusive by remember { mutableStateOf(false) }
  var splitGst by remember { mutableStateOf(true) }
  var rateStr by remember { mutableStateOf("18") }
  var comp1Name by remember { mutableStateOf("CGST") }
  var comp2Name by remember { mutableStateOf("SGST") }

  val rate = rateStr.toDoubleOrNull() ?: 0.0
  val components = if (splitGst) {
    listOf(comp1Name to rate / 2.0, comp2Name to rate / 2.0)
  } else {
    listOf("Tax" to rate)
  }
  val res = MathStatsFinanceEngine.calculateTax(amountStr.toDoubleOrNull() ?: 0.0, isInclusive, components)

  Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
    OmniCard {
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FilterChip(selected = !isInclusive, onClick = { isInclusive = false }, label = { Text("Add Tax (+)") })
        FilterChip(selected = isInclusive, onClick = { isInclusive = true }, label = { Text("Remove Tax (Reverse)") })
      }
      OutlinedTextField(value = amountStr, onValueChange = { amountStr = it }, label = { Text(if (isInclusive) "Tax-Inclusive Amount" else "Pre-Tax Amount") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.fillMaxWidth())
      Spacer(Modifier.height(8.dp))
      OutlinedTextField(value = rateStr, onValueChange = { rateStr = it }, label = { Text("Editable Tax Rate (%)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.fillMaxWidth())
      Spacer(Modifier.height(6.dp))
      FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        listOf("5", "12", "18", "28", "10", "20").forEach { p ->
          FilterChip(selected = rateStr == p, onClick = { rateStr = p }, label = { Text("$p%") })
        }
      }
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text("Split into 2 components (e.g., CGST + SGST)")
        Switch(checked = splitGst, onCheckedChange = { splitGst = it })
      }
      if (splitGst) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedTextField(value = comp1Name, onValueChange = { comp1Name = it }, label = { Text("Part 1") }, modifier = Modifier.weight(1f))
          OutlinedTextField(value = comp2Name, onValueChange = { comp2Name = it }, label = { Text("Part 2") }, modifier = Modifier.weight(1f))
        }
      }
    }
    OmniCard {
      OmniDonutChart(
        slices = listOf(
          DonutSlice("Net Amount", res.netAmount, MaterialTheme.colorScheme.primary, CalculatorEngine.formatNumber(res.netAmount, 2)),
          DonutSlice("Tax", res.taxAmount, LocalSemanticColors.current.warning, CalculatorEngine.formatNumber(res.taxAmount, 2)),
        ),
        centerTitle = CalculatorEngine.formatNumber(res.grossAmount, 2),
        centerSubtitle = "Gross Total",
      )
      Spacer(Modifier.height(10.dp))
      OmniCopyRow("Pre-Tax (Net) Amount", CalculatorEngine.formatNumber(res.netAmount, 2))
      Spacer(Modifier.height(6.dp))
      res.componentBreakdown.forEach { (name, amt) ->
        OmniCopyRow(name, CalculatorEngine.formatNumber(amt, 2))
        Spacer(Modifier.height(4.dp))
      }
      OmniCopyRow("Total Tax", CalculatorEngine.formatNumber(res.taxAmount, 2))
      Spacer(Modifier.height(6.dp))
      OmniCopyRow(
        label = "Final Gross Price",
        value = CalculatorEngine.formatNumber(res.grossAmount, 2),
        onShare = {
          val lines = buildString {
            appendLine("Net Amount: ${CalculatorEngine.formatNumber(res.netAmount, 2)}")
            res.componentBreakdown.forEach { (n, a) -> appendLine("$n: ${CalculatorEngine.formatNumber(a, 2)}") }
            appendLine("Total Tax: ${CalculatorEngine.formatNumber(res.taxAmount, 2)}")
            appendLine("Final Gross: ${CalculatorEngine.formatNumber(res.grossAmount, 2)}")
          }
          shareTextContent(context, "Tax Breakdown", lines)
        },
      )
    }
    OmniBannerCard(
      title = "Estimation Notice",
      message = "For quick estimation only; not an official tax filing or legal compliance tool.",
      kind = OmniBannerKind.INFO,
    )
  }
}
