package com.example.features

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.design.OmniBannerCard
import com.example.core.design.OmniBannerKind
import com.example.core.design.OmniButton
import com.example.core.design.OmniCard
import com.example.core.design.OmniCopyRow
import com.example.core.design.OmniOutlinedButton
import com.example.core.design.OmniSectionHeader
import com.example.core.design.OmniSegmentedControl
import com.example.core.design.OmniTextStyles
import com.example.core.design.shareTextContent
import com.example.domain.CalculatorEngine
import com.example.domain.FormatterEngine
import com.example.domain.MathStatsFinanceEngine
import kotlin.math.pow
import kotlin.math.sqrt

@Composable
private fun rememberDevTextExporter(mimeType: String): (suggestedFileName: String, content: String) -> Unit {
  val context = LocalContext.current
  var pendingContent by remember { mutableStateOf("") }
  val launcher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument(mimeType)) { uri: Uri? ->
    if (uri != null) {
      runCatching {
        context.contentResolver.openOutputStream(uri)?.use { out ->
          out.write(pendingContent.toByteArray(Charsets.UTF_8))
        } ?: error("Unable to open output stream")
      }.onSuccess {
        Toast.makeText(context, "Exported file", Toast.LENGTH_SHORT).show()
      }.onFailure { err ->
        Toast.makeText(context, "Export failed: ${err.message}", Toast.LENGTH_SHORT).show()
      }
    }
  }
  return { fileName, content ->
    pendingContent = content
    launcher.launch(fileName)
  }
}

// ==========================================================
// DEVELOPER & DATA TOOLS (8)
// ==========================================================

@Composable
fun JsonFormatterScreen() {
  val context = LocalContext.current
  val exportJson = rememberDevTextExporter("application/json")
  var input by remember { mutableStateOf("{\"app\":\"OmniKit\",\"offline\":true,\"tools\":102}") }
  var indent by remember { mutableStateOf(2) }
  var minify by remember { mutableStateOf(false) }

  val result = remember(input, indent, minify) {
    FormatterEngine.formatJson(input, indentSpaces = indent, minify = minify)
  }

  Column(
    modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    OmniCard {
      OutlinedTextField(
        value = input,
        onValueChange = { input = it },
        label = { Text("JSON Input") },
        minLines = 5,
        modifier = Modifier.fillMaxWidth().testTag("json_input"),
      )
      Spacer(Modifier.height(8.dp))
      OmniSegmentedControl(
        options = listOf("2 spaces", "4 spaces", "Minify"),
        selected = when {
          minify -> "Minify"
          indent == 4 -> "4 spaces"
          else -> "2 spaces"
        },
        onSelect = { opt ->
          when (opt) {
            "Minify" -> minify = true
            "4 spaces" -> { minify = false; indent = 4 }
            else -> { minify = false; indent = 2 }
          }
        },
        labelFor = { it },
      )
    }

    result.onSuccess { formatted ->
      OmniBannerCard("Valid JSON", "Formatted and validated locally.", OmniBannerKind.SUCCESS)
      OmniCard {
        OmniCopyRow(
          label = "Formatted JSON",
          value = formatted,
          isMonospace = true,
          onShare = { shareTextContent(context, "Formatted JSON", formatted) },
          onExport = { exportJson("formatted.json", formatted) },
        )
      }
    }.onFailure { err ->
      OmniBannerCard("Invalid JSON", err.message ?: "Syntax error in JSON input.", OmniBannerKind.ERROR)
    }
  }
}

@Composable
fun XmlFormatterScreen() {
  val context = LocalContext.current
  val exportXml = rememberDevTextExporter("application/xml")
  var input by remember { mutableStateOf("<omnikit version=\"1.0\"><tool id=\"1\">Calculator</tool></omnikit>") }
  var indent by remember { mutableStateOf(2) }
  val result = remember(input, indent) { FormatterEngine.formatXml(input, indent) }

  Column(
    modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    OmniCard {
      OutlinedTextField(
        value = input,
        onValueChange = { input = it },
        label = { Text("XML Input") },
        minLines = 5,
        modifier = Modifier.fillMaxWidth().testTag("xml_input"),
      )
      Spacer(Modifier.height(8.dp))
      OmniSegmentedControl(
        options = listOf(2, 4),
        selected = indent,
        onSelect = { indent = it },
        labelFor = { "Indent $it" },
      )
    }
    result.onSuccess { xml ->
      OmniBannerCard("Valid XML", "Formatted and validated locally.", OmniBannerKind.SUCCESS)
      OmniCard {
        OmniCopyRow(
          label = "Formatted XML",
          value = xml,
          isMonospace = true,
          onShare = { shareTextContent(context, "Formatted XML", xml) },
          onExport = { exportXml("formatted.xml", xml) },
        )
      }
    }.onFailure { err ->
      OmniBannerCard("Invalid XML", err.message ?: "Syntax error in XML input.", OmniBannerKind.ERROR)
    }
  }
}

@Composable
fun CsvViewerScreen() {
  val context = LocalContext.current
  var csvText by remember { mutableStateOf("Name,Category,Offline\nCalculator,Calculators,Yes\nCurrency,Converters,Cached\nCompass,Sensors,Yes") }
  var delimiter by remember { mutableStateOf(',') }

  val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
    if (uri != null) {
      context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { r ->
        csvText = r.readText()
      }
    }
  }

  val rows = remember(csvText, delimiter) { FormatterEngine.parseCsv(csvText, delimiter) }

  Column(
    modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    OmniCard {
      OmniOutlinedButton(onClick = { picker.launch(arrayOf("text/csv", "text/plain", "*/*")) }, modifier = Modifier.fillMaxWidth()) {
        Text("Import CSV File")
      }
      Spacer(Modifier.height(8.dp))
      OutlinedTextField(
        value = csvText,
        onValueChange = { csvText = it },
        label = { Text("Paste CSV") },
        minLines = 4,
        modifier = Modifier.fillMaxWidth(),
      )
      Spacer(Modifier.height(6.dp))
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FilterChip(selected = delimiter == ',', onClick = { delimiter = ',' }, label = { Text("Comma (,)") })
        FilterChip(selected = delimiter == ';', onClick = { delimiter = ';' }, label = { Text("Semicolon (;)") })
        FilterChip(selected = delimiter == '\t', onClick = { delimiter = '\t' }, label = { Text("Tab") })
      }
    }

    if (rows.isNotEmpty()) {
      OmniCard {
        OmniSectionHeader("Table Preview (${rows.size} rows)")
        Spacer(Modifier.height(8.dp))
        Column(modifier = Modifier.horizontalScroll(rememberScrollState())) {
          rows.take(100).forEachIndexed { rIdx, cols ->
            Row(modifier = Modifier.padding(vertical = 4.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
              cols.forEach { cell ->
                Text(
                  text = cell,
                  modifier = Modifier.width(120.dp),
                  fontWeight = if (rIdx == 0) FontWeight.Bold else FontWeight.Normal,
                  color = if (rIdx == 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                  style = MaterialTheme.typography.bodySmall,
                )
              }
            }
          }
        }
      }
    }
  }
}

@Composable
fun CsvToJsonScreen() {
  val context = LocalContext.current
  val exportJson = rememberDevTextExporter("application/json")
  var csvText by remember { mutableStateOf("id,tool,status\n1,JSON,Ready\n2,CSV,Ready") }
  var delimiter by remember { mutableStateOf(',') }
  val jsonResult = remember(csvText, delimiter) { FormatterEngine.csvToJson(csvText, delimiter) }

  Column(
    modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    OmniCard {
      OutlinedTextField(value = csvText, onValueChange = { csvText = it }, label = { Text("CSV Input (first row = headers)") }, minLines = 5, modifier = Modifier.fillMaxWidth())
      Spacer(Modifier.height(6.dp))
      OmniSegmentedControl(
        options = listOf(',', ';', '\t'),
        selected = delimiter,
        onSelect = { delimiter = it },
        labelFor = {
          when (it) {
            ',' -> "Comma"
            ';' -> "Semicolon"
            else -> "Tab"
          }
        },
      )
    }
    jsonResult.onSuccess { json ->
      OmniCard {
        OmniCopyRow(
          label = "JSON Output",
          value = json,
          isMonospace = true,
          onShare = { shareTextContent(context, "CSV to JSON", json) },
          onExport = { exportJson("converted_csv.json", json) },
        )
      }
    }.onFailure { err ->
      OmniBannerCard("CSV Conversion Error", err.message ?: "Unable to parse CSV input.", OmniBannerKind.ERROR)
    }
  }
}

@Composable
fun XmlToJsonScreen() {
  val context = LocalContext.current
  val exportJson = rememberDevTextExporter("application/json")
  var xmlText by remember { mutableStateOf("<catalog><item id=\"1\">Unit Converter</item><item id=\"2\">Compass</item></catalog>") }
  val jsonResult = remember(xmlText) { FormatterEngine.xmlToJson(xmlText) }

  Column(
    modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    OmniCard {
      OutlinedTextField(value = xmlText, onValueChange = { xmlText = it }, label = { Text("XML Input") }, minLines = 5, modifier = Modifier.fillMaxWidth())
    }
    jsonResult.onSuccess { json ->
      OmniCard {
        OmniCopyRow(
          label = "JSON Output",
          value = json,
          isMonospace = true,
          onShare = { shareTextContent(context, "XML to JSON", json) },
          onExport = { exportJson("converted_xml.json", json) },
        )
      }
    }.onFailure { err ->
      OmniBannerCard("Invalid XML", err.message ?: "Unable to parse XML input.", OmniBannerKind.ERROR)
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun UuidGeneratorScreen() {
  val context = LocalContext.current
  val exportTxt = rememberDevTextExporter("text/plain")
  var version by remember { mutableStateOf(FormatterEngine.UuidVersion.V4) }
  var countStr by remember { mutableStateOf("5") }
  var uppercase by remember { mutableStateOf(false) }
  var list by remember { mutableStateOf(List(5) { FormatterEngine.generateUuid(FormatterEngine.UuidVersion.V4) }) }
  val allText = remember(list) { list.joinToString("\n") }

  Column(
    modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    OmniCard {
      OmniSectionHeader("UUID Version")
      Spacer(Modifier.height(6.dp))
      FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        FormatterEngine.UuidVersion.entries.forEach { v ->
          FilterChip(selected = version == v, onClick = { version = v }, label = { Text(v.label) })
        }
      }
      Spacer(Modifier.height(8.dp))
      Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
        OutlinedTextField(
          value = countStr,
          onValueChange = { countStr = it.filter(Char::isDigit) },
          label = { Text("Count (1-50)") },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
          modifier = Modifier.weight(1f),
        )
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          Text("UPPER", style = MaterialTheme.typography.labelSmall)
          Switch(checked = uppercase, onCheckedChange = { uppercase = it })
        }
      }
      Spacer(Modifier.height(8.dp))
      OmniButton(
        onClick = {
          val n = (countStr.toIntOrNull() ?: 5).coerceIn(1, 50)
          list = List(n) {
            val u = FormatterEngine.generateUuid(version)
            if (uppercase) u.uppercase() else u
          }
        },
        modifier = Modifier.fillMaxWidth().testTag("generate_uuid_button"),
      ) { Text("Generate UUIDs") }
    }

    OmniCard {
      OmniCopyRow(
        label = "All Generated",
        value = allText,
        isMonospace = true,
        onShare = { shareTextContent(context, "Generated UUIDs (${version.label})", allText) },
        onExport = { exportTxt("omnikit_uuids.txt", allText) },
      )
    }
  }
}

@Composable
fun TimestampConverterScreen(vm: MainViewModel) {
  val context = LocalContext.current
  val prefs by vm.prefs.collectAsStateWithLifecycle()
  var epochInput by remember { mutableStateOf((System.currentTimeMillis() / 1000L).toString()) }
  var isMillis by remember { mutableStateOf(false) }

  val info = remember(epochInput, isMillis, prefs.defaultUse24HourClock) {
    epochInput.trim().toLongOrNull()?.let {
      FormatterEngine.fromEpoch(it, isMillis, prefs.defaultUse24HourClock)
    }
  }

  Column(
    modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    OmniCard {
      OutlinedTextField(
        value = epochInput,
        onValueChange = { epochInput = it },
        label = { Text(if (isMillis) "Unix Epoch (Milliseconds)" else "Unix Epoch (Seconds)") },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        modifier = Modifier.fillMaxWidth(),
      )
      Spacer(Modifier.height(6.dp))
      Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text("Input is Milliseconds")
        Switch(checked = isMillis, onCheckedChange = { isMillis = it })
      }
      OmniOutlinedButton(
        onClick = {
          val now = System.currentTimeMillis()
          epochInput = if (isMillis) now.toString() else (now / 1000L).toString()
        },
        modifier = Modifier.fillMaxWidth(),
      ) { Text("Use Current Time (Now)") }
    }

    if (info != null) {
      val summary = "Epoch (s): ${info.epochSeconds}\nEpoch (ms): ${info.epochMillis}\nISO-8601 UTC: ${info.isoUtc}\nLocal: ${info.localFormatted}"
      OmniCard {
        OmniCopyRow("Epoch Seconds", info.epochSeconds.toString(), isMonospace = true)
        Spacer(Modifier.height(6.dp))
        OmniCopyRow("Epoch Millis", info.epochMillis.toString(), isMonospace = true)
        Spacer(Modifier.height(6.dp))
        OmniCopyRow("ISO-8601 (UTC)", info.isoUtc, isMonospace = true)
        Spacer(Modifier.height(6.dp))
        OmniCopyRow(
          label = "Local Time",
          value = info.localFormatted,
          isMonospace = true,
          onShare = { shareTextContent(context, "Timestamp Conversion", summary) },
        )
      }
    } else {
      OmniBannerCard("Invalid Timestamp", "Enter a valid integer epoch timestamp.", OmniBannerKind.ERROR)
    }
  }
}

@Composable
fun RegexTesterScreen() {
  var pattern by remember { mutableStateOf("\\b[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}\\b") }
  var sampleText by remember { mutableStateOf("Contact support@omnikit.app or hello@example.org for details.") }
  var ignoreCase by remember { mutableStateOf(false) }
  var multiline by remember { mutableStateOf(true) }

  val matches = remember(pattern, sampleText, ignoreCase, multiline) {
    FormatterEngine.testRegex(pattern, sampleText, ignoreCase, multiline)
  }

  Column(
    modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    OmniCard {
      OutlinedTextField(value = pattern, onValueChange = { pattern = it }, label = { Text("Regex Pattern") }, modifier = Modifier.fillMaxWidth())
      Spacer(Modifier.height(8.dp))
      OutlinedTextField(value = sampleText, onValueChange = { sampleText = it }, label = { Text("Test Input") }, minLines = 4, modifier = Modifier.fillMaxWidth())
      Spacer(Modifier.height(6.dp))
      Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text("Ignore Case (i)")
        Switch(checked = ignoreCase, onCheckedChange = { ignoreCase = it })
      }
      Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text("Multiline (m)")
        Switch(checked = multiline, onCheckedChange = { multiline = it })
      }
    }

    matches.onSuccess { list ->
      OmniCard {
        Text(
          "Matches Found: ${list.size}",
          style = OmniTextStyles.tabularTitle(MaterialTheme.typography.titleSmall),
          color = MaterialTheme.colorScheme.primary,
        )
        Spacer(Modifier.height(6.dp))
        if (list.isEmpty()) {
          Text("No matches.", style = MaterialTheme.typography.bodySmall)
        } else {
          list.forEach { m ->
            Text(
              "#${m.index} [${m.start}..${m.end}]: ${m.value}" +
                if (m.groups.isNotEmpty()) "  Groups: ${m.groups}" else "",
              style = OmniTextStyles.monoCode(MaterialTheme.typography.bodySmall),
            )
          }
        }
      }
    }.onFailure { err ->
      OmniBannerCard("Regex Error", err.message ?: "Invalid regular expression.", OmniBannerKind.ERROR)
    }
  }
}

// ==========================================================
// MATH, ACADEMIC, SHOPPING & MEDIA UTILITIES (12)
// ==========================================================

private fun parseNumberList(raw: String): List<Double> =
  raw.split(",", " ", "\n", ";", "\t")
    .mapNotNull { it.trim().takeIf { s -> s.isNotEmpty() }?.toDoubleOrNull() }

@Composable
fun StatisticsCalculatorScreen() {
  val context = LocalContext.current
  var raw by remember { mutableStateOf("12, 15, 18, 22, 22, 29, 34, 40") }
  val values = remember(raw) { parseNumberList(raw) }
  val stats = remember(values) { MathStatsFinanceEngine.calculateStatistics(values) }

  Column(
    modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    OmniCard {
      OutlinedTextField(value = raw, onValueChange = { raw = it }, label = { Text("Numbers (comma or space separated)") }, minLines = 3, modifier = Modifier.fillMaxWidth())
    }
    stats.onSuccess { s ->
      val modeStr = if (s.modes.isEmpty()) "No repeated values" else s.modes.joinToString { CalculatorEngine.formatNumber(it) }
      val summary = "Count: ${s.count}\nSum: ${CalculatorEngine.formatNumber(s.sum)}\nMean: ${CalculatorEngine.formatNumber(s.mean)}\nMedian: ${CalculatorEngine.formatNumber(s.median)}\nMode: $modeStr\nMin/Max/Range: ${CalculatorEngine.formatNumber(s.min)} / ${CalculatorEngine.formatNumber(s.max)} / ${CalculatorEngine.formatNumber(s.range)}"
      OmniCard {
        OmniCopyRow("Count", s.count.toString(), isMonospace = true)
        Spacer(Modifier.height(4.dp))
        OmniCopyRow("Sum", CalculatorEngine.formatNumber(s.sum), isMonospace = true)
        Spacer(Modifier.height(4.dp))
        OmniCopyRow("Mean (Average)", CalculatorEngine.formatNumber(s.mean), isMonospace = true)
        Spacer(Modifier.height(4.dp))
        OmniCopyRow("Median", CalculatorEngine.formatNumber(s.median), isMonospace = true)
        Spacer(Modifier.height(4.dp))
        OmniCopyRow("Mode", modeStr, isMonospace = true)
        Spacer(Modifier.height(4.dp))
        OmniCopyRow(
          label = "Min / Max / Range",
          value = "${CalculatorEngine.formatNumber(s.min)} / ${CalculatorEngine.formatNumber(s.max)} / ${CalculatorEngine.formatNumber(s.range)}",
          isMonospace = true,
          onShare = { shareTextContent(context, "Statistics Summary", summary) },
        )
      }
    }.onFailure { err ->
      OmniBannerCard("Invalid Dataset", err.message ?: "Enter numeric values separated by commas or spaces.", OmniBannerKind.ERROR)
    }
  }
}

@Composable
fun VarianceStdDevScreen() {
  val context = LocalContext.current
  var raw by remember { mutableStateOf("10, 12, 23, 23, 16, 23, 21, 16") }
  val values = remember(raw) { parseNumberList(raw) }
  val stats = remember(values) { MathStatsFinanceEngine.calculateStatistics(values) }

  Column(
    modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    OmniCard {
      OutlinedTextField(value = raw, onValueChange = { raw = it }, label = { Text("Dataset Values") }, minLines = 3, modifier = Modifier.fillMaxWidth())
    }
    stats.onSuccess { s ->
      val sem = if (s.count > 0) s.sampleStdDev / sqrt(s.count.toDouble()) else 0.0
      val summary = "Mean: ${CalculatorEngine.formatNumber(s.mean)}\nPop Variance: ${CalculatorEngine.formatNumber(s.popVariance)}\nPop StdDev: ${CalculatorEngine.formatNumber(s.popStdDev)}\nSample Variance: ${CalculatorEngine.formatNumber(s.sampleVariance)}\nSample StdDev: ${CalculatorEngine.formatNumber(s.sampleStdDev)}\nSE: ${CalculatorEngine.formatNumber(sem)}"
      OmniCard {
        OmniCopyRow("Mean", CalculatorEngine.formatNumber(s.mean), isMonospace = true)
        Spacer(Modifier.height(4.dp))
        OmniCopyRow("Population Variance (σ²)", CalculatorEngine.formatNumber(s.popVariance), isMonospace = true)
        Spacer(Modifier.height(4.dp))
        OmniCopyRow("Population Std Dev (σ)", CalculatorEngine.formatNumber(s.popStdDev), isMonospace = true)
        Spacer(Modifier.height(4.dp))
        OmniCopyRow("Sample Variance (s²)", CalculatorEngine.formatNumber(s.sampleVariance), isMonospace = true)
        Spacer(Modifier.height(4.dp))
        OmniCopyRow("Sample Std Dev (s)", CalculatorEngine.formatNumber(s.sampleStdDev), isMonospace = true)
        Spacer(Modifier.height(4.dp))
        OmniCopyRow(
          label = "Standard Error (SE)",
          value = CalculatorEngine.formatNumber(sem),
          isMonospace = true,
          onShare = { shareTextContent(context, "Variance & StdDev Summary", summary) },
        )
      }
    }.onFailure { err ->
      OmniBannerCard("Invalid Dataset", err.message ?: "Enter numeric values separated by commas or spaces.", OmniBannerKind.ERROR)
    }
  }
}

data class CourseRow(val name: String, val credits: String, val points: String)

@Composable
fun GpaCalculatorScreen() {
  val context = LocalContext.current
  val courses = remember {
    mutableStateListOf(
      CourseRow("Mathematics", "4", "3.7"),
      CourseRow("Computer Science", "3", "4.0"),
      CourseRow("Physics", "3", "3.3"),
    )
  }
  var maxScale by remember { mutableStateOf("4.0") }
  val scale = (maxScale.toDoubleOrNull() ?: 4.0).coerceAtLeast(1.0)
  val totalCredits = courses.sumOf { (it.credits.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0) }
  val weightedSum = courses.sumOf {
    (it.credits.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0) * (it.points.toDoubleOrNull() ?: 0.0).coerceIn(0.0, scale)
  }
  val gpa = if (totalCredits > 0) weightedSum / totalCredits else 0.0
  val gpaSummary = "Weighted GPA: ${"%.3f".format(gpa)} / $maxScale\nTotal Credits: ${CalculatorEngine.formatNumber(totalCredits)}\n" +
    courses.joinToString("\n") { "- ${it.name}: ${it.credits} cr @ ${it.points}" }

  Column(
    modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    OmniCard {
      OmniSegmentedControl(
        options = listOf("4.0", "10.0"),
        selected = maxScale,
        onSelect = { maxScale = it },
        labelFor = { if (it == "4.0") "4.0 Scale" else "10.0 CGPA" },
      )
      Spacer(Modifier.height(8.dp))
      courses.forEachIndexed { idx, row ->
        Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          OutlinedTextField(value = row.name, onValueChange = { courses[idx] = row.copy(name = it) }, label = { Text("Course") }, modifier = Modifier.weight(1.4f))
          OutlinedTextField(value = row.credits, onValueChange = { courses[idx] = row.copy(credits = it) }, label = { Text("Credits") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(0.8f))
          OutlinedTextField(value = row.points, onValueChange = { courses[idx] = row.copy(points = it) }, label = { Text("Grade Pt") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(0.9f))
        }
      }
      Spacer(Modifier.height(6.dp))
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OmniOutlinedButton(onClick = { courses.add(CourseRow("Course ${courses.size + 1}", "3", "3.5")) }) { Text("+ Add Course") }
        if (courses.size > 1) {
          TextButton(onClick = { courses.removeAt(courses.lastIndex) }) { Text("Remove Last") }
        }
      }
    }

    OmniCard {
      OmniCopyRow(
        label = "Weighted GPA",
        value = "${"%.3f".format(gpa)} / $maxScale",
        isMonospace = true,
        onShare = { shareTextContent(context, "GPA Calculation", gpaSummary) },
      )
      Spacer(Modifier.height(6.dp))
      OmniCopyRow("Total Credits", CalculatorEngine.formatNumber(totalCredits), isMonospace = true)
    }
  }
}

@Composable
fun ExamMarksScreen() {
  var obtainedStr by remember { mutableStateOf("412") }
  var maxStr by remember { mutableStateOf("500") }
  var targetPctStr by remember { mutableStateOf("85") }
  var upcomingMaxStr by remember { mutableStateOf("100") }

  val obtained = obtainedStr.toDoubleOrNull() ?: 0.0
  val max = (maxStr.toDoubleOrNull() ?: 100.0).coerceAtLeast(1.0)
  val pct = (obtained / max) * 100.0
  val targetPct = targetPctStr.toDoubleOrNull() ?: 85.0
  val upcomingMax = upcomingMaxStr.toDoubleOrNull() ?: 100.0
  val neededInNext = ((targetPct / 100.0) * (max + upcomingMax)) - obtained

  val letter = when {
    pct >= 90 -> "A+ (Distinction)"
    pct >= 80 -> "A (Excellent)"
    pct >= 70 -> "B (Good)"
    pct >= 60 -> "C (Average)"
    pct >= 50 -> "D (Pass)"
    else -> "F (Below Pass)"
  }

  Column(
    modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    OmniCard {
      Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(value = obtainedStr, onValueChange = { obtainedStr = it }, label = { Text("Obtained Marks") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
        OutlinedTextField(value = maxStr, onValueChange = { maxStr = it }, label = { Text("Max Marks") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
      }
      Spacer(Modifier.height(8.dp))
      Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(value = targetPctStr, onValueChange = { targetPctStr = it }, label = { Text("Target Overall %") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
        OutlinedTextField(value = upcomingMaxStr, onValueChange = { upcomingMaxStr = it }, label = { Text("Next Exam Max") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
      }
    }

    OmniCard {
      OmniCopyRow("Current Percentage", "${"%.2f".format(pct)}%", isMonospace = true)
      Spacer(Modifier.height(6.dp))
      OmniCopyRow("Grade", letter)
      Spacer(Modifier.height(6.dp))
      OmniCopyRow("Marks Needed in Next Exam", "${"%.1f".format(neededInNext)} / $upcomingMax", isMonospace = true)
    }
  }
}

@Composable
fun BillSplitterScreen() {
  val context = LocalContext.current
  var subtotalStr by remember { mutableStateOf("1800") }
  var taxPctStr by remember { mutableStateOf("5") }
  var tipPctStr by remember { mutableStateOf("10") }
  var peopleStr by remember { mutableStateOf("4") }

  val subtotal = subtotalStr.toDoubleOrNull() ?: 0.0
  val tax = subtotal * ((taxPctStr.toDoubleOrNull() ?: 0.0) / 100.0)
  val tip = subtotal * ((tipPctStr.toDoubleOrNull() ?: 0.0) / 100.0)
  val total = subtotal + tax + tip
  val people = (peopleStr.toIntOrNull() ?: 1).coerceAtLeast(1)
  val each = total / people
  val splitSummary = "Subtotal: ${"%.2f".format(subtotal)}\nTax: ${"%.2f".format(tax)}\nTip: ${"%.2f".format(tip)}\nGrand Total: ${"%.2f".format(total)}\nSplit ($people people): ${"%.2f".format(each)} each"

  Column(
    modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    OmniCard {
      OutlinedTextField(value = subtotalStr, onValueChange = { subtotalStr = it }, label = { Text("Bill Subtotal") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.fillMaxWidth())
      Spacer(Modifier.height(8.dp))
      Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(value = taxPctStr, onValueChange = { taxPctStr = it }, label = { Text("Tax %") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
        OutlinedTextField(value = tipPctStr, onValueChange = { tipPctStr = it }, label = { Text("Tip %") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
        OutlinedTextField(value = peopleStr, onValueChange = { peopleStr = it.filter(Char::isDigit) }, label = { Text("People") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
      }
    }
    OmniCard {
      OmniCopyRow("Grand Total (incl. Tax & Tip)", "${"%.2f".format(total)}", isMonospace = true)
      Spacer(Modifier.height(6.dp))
      OmniCopyRow(
        label = "Per Person Share",
        value = "${"%.2f".format(each)}",
        isMonospace = true,
        onShare = { shareTextContent(context, "Bill Split Summary", splitSummary) },
      )
    }
  }
}

@Composable
fun FuelCostScreen(vm: MainViewModel) {
  val context = LocalContext.current
  val prefs by vm.prefs.collectAsStateWithLifecycle()
  var distanceStr by remember { mutableStateOf("250") }
  var efficiencyStr by remember { mutableStateOf("16") }
  var priceStr by remember { mutableStateOf("102") }
  var passengersStr by remember { mutableStateOf("2") }
  var metric by remember(prefs.defaultUnitMetric) { mutableStateOf(prefs.defaultUnitMetric) }

  val dist = distanceStr.toDoubleOrNull() ?: 0.0
  val eff = (efficiencyStr.toDoubleOrNull() ?: 1.0).coerceAtLeast(0.1)
  val price = priceStr.toDoubleOrNull() ?: 0.0
  val pax = (passengersStr.toIntOrNull() ?: 1).coerceAtLeast(1)

  val fuelNeeded = dist / eff
  val totalCost = fuelNeeded * price
  val perKm = if (dist > 0) totalCost / dist else 0.0
  val fuelSummary = "Distance: $dist ${if (metric) "km" else "mi"}\nFuel Needed: ${"%.2f".format(fuelNeeded)} ${if (metric) "L" else "gal"}\nTotal Cost: ${"%.2f".format(totalCost)}\nPer Person ($pax): ${"%.2f".format(totalCost / pax)}"

  Column(
    modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    OmniCard {
      OmniSegmentedControl(
        options = listOf(true, false),
        selected = metric,
        onSelect = { metric = it },
        labelFor = { if (it) "km & Litres" else "Miles & Gallons" },
      )
      Spacer(Modifier.height(8.dp))
      OutlinedTextField(value = distanceStr, onValueChange = { distanceStr = it }, label = { Text(if (metric) "Trip Distance (km)" else "Trip Distance (miles)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.fillMaxWidth())
      Spacer(Modifier.height(8.dp))
      OutlinedTextField(value = efficiencyStr, onValueChange = { efficiencyStr = it }, label = { Text(if (metric) "Fuel Economy (km/L)" else "Fuel Economy (MPG)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.fillMaxWidth())
      Spacer(Modifier.height(8.dp))
      Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(value = priceStr, onValueChange = { priceStr = it }, label = { Text(if (metric) "Fuel Price / L" else "Fuel Price / gal") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
        OutlinedTextField(value = passengersStr, onValueChange = { passengersStr = it.filter(Char::isDigit) }, label = { Text("Split Way") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
      }
    }

    OmniCard {
      OmniCopyRow("Fuel Required", "${"%.2f".format(fuelNeeded)} ${if (metric) "L" else "gal"}", isMonospace = true)
      Spacer(Modifier.height(6.dp))
      OmniCopyRow(
        label = "Total Fuel Cost",
        value = "${"%.2f".format(totalCost)}",
        isMonospace = true,
        onShare = { shareTextContent(context, "Fuel Cost Estimate", fuelSummary) },
      )
      Spacer(Modifier.height(6.dp))
      OmniCopyRow("Cost per ${if (metric) "km" else "mile"}", "${"%.2f".format(perKm)}", isMonospace = true)
      Spacer(Modifier.height(6.dp))
      OmniCopyRow("Cost per Person ($pax)", "${"%.2f".format(totalCost / pax)}", isMonospace = true)
    }
  }
}

@Composable
fun ElectricityBillScreen() {
  var unitsStr by remember { mutableStateOf("280") }
  var wattsStr by remember { mutableStateOf("") }
  var hoursPerDayStr by remember { mutableStateOf("5") }
  var fixedStr by remember { mutableStateOf("75") }
  var slab1Rate by remember { mutableStateOf("4.50") }
  var slab2Rate by remember { mutableStateOf("6.50") }
  var slab3Rate by remember { mutableStateOf("8.50") }

  val applianceKwh = (wattsStr.toDoubleOrNull() ?: 0.0) * (hoursPerDayStr.toDoubleOrNull() ?: 0.0) * 30.0 / 1000.0
  val units = if (wattsStr.isNotBlank() && applianceKwh > 0) applianceKwh else (unitsStr.toDoubleOrNull() ?: 0.0)

  val slabs = listOf(
    MathStatsFinanceEngine.TariffSlab(100.0, slab1Rate.toDoubleOrNull() ?: 4.5),
    MathStatsFinanceEngine.TariffSlab(300.0, slab2Rate.toDoubleOrNull() ?: 6.5),
    MathStatsFinanceEngine.TariffSlab(Double.MAX_VALUE / 2, slab3Rate.toDoubleOrNull() ?: 8.5),
  )
  val totalBill = MathStatsFinanceEngine.estimateElectricityBill(units, fixedStr.toDoubleOrNull() ?: 0.0, slabs)

  Column(
    modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    OmniCard {
      OutlinedTextField(value = unitsStr, onValueChange = { unitsStr = it; wattsStr = "" }, label = { Text("Monthly Consumption (kWh / Units)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.fillMaxWidth())
      Spacer(Modifier.height(8.dp))
      Text("Or calculate from appliance Wattage × Hours/Day (30 days):", style = MaterialTheme.typography.bodySmall)
      Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(value = wattsStr, onValueChange = { wattsStr = it }, label = { Text("Watts") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
        OutlinedTextField(value = hoursPerDayStr, onValueChange = { hoursPerDayStr = it }, label = { Text("Hrs/Day") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
        OutlinedTextField(value = fixedStr, onValueChange = { fixedStr = it }, label = { Text("Fixed Fee") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
      }
      Spacer(Modifier.height(8.dp))
      Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(value = slab1Rate, onValueChange = { slab1Rate = it }, label = { Text("0-100 Rate") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
        OutlinedTextField(value = slab2Rate, onValueChange = { slab2Rate = it }, label = { Text("101-300 Rate") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
        OutlinedTextField(value = slab3Rate, onValueChange = { slab3Rate = it }, label = { Text("300+ Rate") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
      }
    }

    OmniCard {
      OmniCopyRow("Billable Units", "${"%.2f".format(units)} kWh", isMonospace = true)
      Spacer(Modifier.height(6.dp))
      OmniCopyRow("Estimated Total Bill", "${"%.2f".format(totalBill)}", isMonospace = true)
    }
  }
}

@Composable
fun VideoFileSizeScreen() {
  var durationMinStr by remember { mutableStateOf("10") }
  var videoBitrateMbpsStr by remember { mutableStateOf("12") }
  var audioBitrateKbpsStr by remember { mutableStateOf("192") }

  val sec = (durationMinStr.toDoubleOrNull() ?: 0.0) * 60.0
  val totalKbps = (videoBitrateMbpsStr.toDoubleOrNull() ?: 0.0) * 1000.0 + (audioBitrateKbpsStr.toDoubleOrNull() ?: 0.0)
  val totalBytes = (totalKbps * 1000.0 / 8.0) * sec
  val mb = totalBytes / (1000.0 * 1000.0)
  val mib = totalBytes / (1024.0 * 1024.0)

  Column(
    modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    OmniCard {
      OutlinedTextField(value = durationMinStr, onValueChange = { durationMinStr = it }, label = { Text("Duration (Minutes)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.fillMaxWidth())
      Spacer(Modifier.height(8.dp))
      Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(value = videoBitrateMbpsStr, onValueChange = { videoBitrateMbpsStr = it }, label = { Text("Video (Mbps)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
        OutlinedTextField(value = audioBitrateKbpsStr, onValueChange = { audioBitrateKbpsStr = it }, label = { Text("Audio (kbps)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
      }
      Spacer(Modifier.height(8.dp))
      Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        FilterChip(selected = false, onClick = { videoBitrateMbpsStr = "8" }, label = { Text("1080p 8Mbps") })
        FilterChip(selected = false, onClick = { videoBitrateMbpsStr = "25" }, label = { Text("4K 25Mbps") })
        FilterChip(selected = false, onClick = { videoBitrateMbpsStr = "50" }, label = { Text("4K60 50Mbps") })
      }
    }

    OmniCard {
      OmniCopyRow("Estimated Size (Decimal)", "${"%.2f".format(mb)} MB (${"%.3f".format(mb / 1000.0)} GB)", isMonospace = true)
      Spacer(Modifier.height(6.dp))
      OmniCopyRow("Estimated Size (Binary)", "${"%.2f".format(mib)} MiB (${"%.3f".format(mib / 1024.0)} GiB)", isMonospace = true)
    }
  }
}

@Composable
fun AudioFileSizeScreen() {
  var durationMinStr by remember { mutableStateOf("5") }
  var bitrateKbpsStr by remember { mutableStateOf("320") }
  var isUncompressedWav by remember { mutableStateOf(false) }

  val sec = (durationMinStr.toDoubleOrNull() ?: 0.0) * 60.0
  // Stereo 44.1kHz 16-bit PCM = 1411.2 kbps
  val effKbps = if (isUncompressedWav) 1411.2 else (bitrateKbpsStr.toDoubleOrNull() ?: 0.0)
  val totalBytes = (effKbps * 1000.0 / 8.0) * sec
  val mb = totalBytes / (1000.0 * 1000.0)

  Column(
    modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    OmniCard {
      OutlinedTextField(value = durationMinStr, onValueChange = { durationMinStr = it }, label = { Text("Duration (Minutes)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.fillMaxWidth())
      Spacer(Modifier.height(8.dp))
      Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text("Uncompressed CD WAV (44.1kHz 16-bit Stereo)")
        Switch(checked = isUncompressedWav, onCheckedChange = { isUncompressedWav = it })
      }
      if (!isUncompressedWav) {
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(value = bitrateKbpsStr, onValueChange = { bitrateKbpsStr = it }, label = { Text("Bitrate (kbps)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(6.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          listOf("128", "192", "256", "320", "900").forEach { br ->
            FilterChip(selected = bitrateKbpsStr == br, onClick = { bitrateKbpsStr = br }, label = { Text("${br}k") })
          }
        }
      }
    }
    OmniCard {
      OmniCopyRow("Effective Bitrate", "${"%.1f".format(effKbps)} kbps", isMonospace = true)
      Spacer(Modifier.height(6.dp))
      OmniCopyRow("Estimated File Size", "${"%.2f".format(mb)} MB", isMonospace = true)
    }
  }
}

@Composable
fun AspectRatioScreen() {
  var widthStr by remember { mutableStateOf("1920") }
  var heightStr by remember { mutableStateOf("1080") }
  var newWidthStr by remember { mutableStateOf("1280") }

  val w = (widthStr.toLongOrNull() ?: 1L).coerceAtLeast(1L)
  val h = (heightStr.toLongOrNull() ?: 1L).coerceAtLeast(1L)
  val g = MathStatsFinanceEngine.gcd(w, h)
  val rw = w / g
  val rh = h / g
  val nw = newWidthStr.toDoubleOrNull() ?: 0.0
  val nh = if (w > 0) (nw * h) / w else 0.0

  Column(
    modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    OmniCard {
      Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(value = widthStr, onValueChange = { widthStr = it.filter(Char::isDigit) }, label = { Text("Width (px)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
        OutlinedTextField(value = heightStr, onValueChange = { heightStr = it.filter(Char::isDigit) }, label = { Text("Height (px)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
      }
      Spacer(Modifier.height(8.dp))
      OutlinedTextField(value = newWidthStr, onValueChange = { newWidthStr = it }, label = { Text("Scale to New Width (px)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.fillMaxWidth())
    }
    OmniCard {
      OmniCopyRow("Simplified Aspect Ratio", "$rw:$rh (${"%.4f".format(w.toDouble() / h)}:1)", isMonospace = true)
      Spacer(Modifier.height(6.dp))
      OmniCopyRow("Proportional Target Size", "${nw.toInt()} × ${nh.toInt()} px", isMonospace = true)
    }
  }
}

@Composable
fun PpiDpiScreen() {
  var widthStr by remember { mutableStateOf("2400") }
  var heightStr by remember { mutableStateOf("1080") }
  var diagInchStr by remember { mutableStateOf("6.4") }

  val w = (widthStr.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0)
  val h = (heightStr.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0)
  val d = (diagInchStr.toDoubleOrNull() ?: 1.0).coerceAtLeast(0.1)
  val diagPx = sqrt(w.pow(2) + h.pow(2))
  val ppi = diagPx / d
  val dotPitchMm = if (ppi > 0) 25.4 / ppi else 0.0

  Column(
    modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    OmniCard {
      Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(value = widthStr, onValueChange = { widthStr = it }, label = { Text("Width (px)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
        OutlinedTextField(value = heightStr, onValueChange = { heightStr = it }, label = { Text("Height (px)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
        OutlinedTextField(value = diagInchStr, onValueChange = { diagInchStr = it }, label = { Text("Diag (in)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
      }
    }
    OmniCard {
      OmniCopyRow("Pixel Density (PPI)", "${"%.2f".format(ppi)} PPI", isMonospace = true)
      Spacer(Modifier.height(6.dp))
      OmniCopyRow("Total Pixels", "${"%,.0f".format(w * h)} (${"%.2f".format((w * h) / 1_000_000.0)} MP)", isMonospace = true)
      Spacer(Modifier.height(6.dp))
      OmniCopyRow("Dot Pitch", "${"%.4f".format(dotPitchMm)} mm", isMonospace = true)
    }
  }
}

@Composable
fun PrintSizeScreen() {
  var widthStr by remember { mutableStateOf("3600") }
  var heightStr by remember { mutableStateOf("2400") }
  var dpiStr by remember { mutableStateOf("300") }

  val w = widthStr.toDoubleOrNull() ?: 0.0
  val h = heightStr.toDoubleOrNull() ?: 0.0
  val dpi = (dpiStr.toDoubleOrNull() ?: 300.0).coerceAtLeast(1.0)
  val wIn = w / dpi
  val hIn = h / dpi

  Column(
    modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    OmniCard {
      Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(value = widthStr, onValueChange = { widthStr = it }, label = { Text("Width (px)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
        OutlinedTextField(value = heightStr, onValueChange = { heightStr = it }, label = { Text("Height (px)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
        OutlinedTextField(value = dpiStr, onValueChange = { dpiStr = it }, label = { Text("Target DPI") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
      }
      Spacer(Modifier.height(6.dp))
      Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        listOf("72", "150", "300", "600").forEach { d ->
          FilterChip(selected = dpiStr == d, onClick = { dpiStr = d }, label = { Text("$d DPI") })
        }
      }
    }
    OmniCard {
      OmniCopyRow("Print Size (Inches)", "${"%.2f".format(wIn)} × ${"%.2f".format(hIn)} in", isMonospace = true)
      Spacer(Modifier.height(6.dp))
      OmniCopyRow("Print Size (cm)", "${"%.2f".format(wIn * 2.54)} × ${"%.2f".format(hIn * 2.54)} cm", isMonospace = true)
    }
  }
}
