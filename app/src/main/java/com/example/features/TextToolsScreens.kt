package com.example.features

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.design.LocalResolvedPersonalization
import com.example.core.design.LocalSemanticColors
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
import com.example.core.design.shareTextContent
import com.example.domain.EncodingEngine
import com.example.domain.LoremIpsumDataset
import com.example.domain.LoremUnit
import com.example.domain.TextCaseMode
import com.example.domain.TextEngine
import com.example.domain.TextReverseMode
import com.example.domain.UnicodeTextStyle

@Composable
private fun rememberTextFileSaver(): (suggestedFileName: String, content: String) -> Unit {
  val context = LocalContext.current
  var pendingContent by remember { mutableStateOf("") }
  val launcher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/plain")) { uri: Uri? ->
    if (uri != null) {
      runCatching {
        context.contentResolver.openOutputStream(uri)?.use { out ->
          out.write(pendingContent.toByteArray(Charsets.UTF_8))
        } ?: error("Unable to open output stream")
      }.onSuccess {
        Toast.makeText(context, "Exported text file", Toast.LENGTH_SHORT).show()
      }.onFailure { err ->
        Toast.makeText(context, "Export failed: ${err.message}", Toast.LENGTH_SHORT).show()
      }
    }
  }
  return { name, content ->
    pendingContent = content
    launcher.launch(name)
  }
}

@Composable
fun WordCounterScreen() {
  val context = LocalContext.current
  val resolved = LocalResolvedPersonalization.current
  val textPreset = resolved.toolPresets.text
  val inputOverride = resolved.componentOverride("word_counter", "tool_input_section")
  val resultOverride = resolved.componentOverride("word_counter", "tool_result_card")
  val exportTextFile = rememberTextFileSaver()
  var text by remember { mutableStateOf("OmniKit processes all text locally on your device for instant privacy-first statistics.") }
  val stats = remember(text) { TextEngine.analyzeStats(text) }
  val summaryText = remember(stats) {
    buildString {
      appendLine("OmniKit Word Counter Report")
      appendLine("Words: ${stats.words}")
      appendLine("Characters (with spaces): ${stats.charsWithSpaces}")
      appendLine("Characters (no spaces): ${stats.charsWithoutSpaces}")
      appendLine("Sentences: ${stats.sentences}")
      appendLine("Paragraphs: ${stats.paragraphs}")
      appendLine("Lines: ${stats.lines}")
      appendLine("UTF-8 Bytes: ${stats.utf8Bytes}")
      appendLine("Reading Time (~200 wpm): ${stats.readingSeconds} sec")
      append("Speaking Time (~130 wpm): ${stats.speakingSeconds} sec")
    }
  }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .verticalScroll(rememberScrollState())
      .padding(resolved.effectiveDensity.screenMarginDp.dp),
    verticalArrangement = Arrangement.spacedBy(resolved.effectiveDensity.sectionGapDp.dp),
  ) {
    OmniCard(componentOverride = inputOverride) {
      val baseBody = MaterialTheme.typography.bodyLarge
      OutlinedTextField(
        value = text,
        onValueChange = { text = it },
        label = { Text("Enter or paste text") },
        minLines = 5,
        textStyle = baseBody.copy(
          fontSize = baseBody.fontSize * textPreset.editorFontScale,
          lineHeight = (20f * textPreset.editorFontScale * textPreset.lineSpacingMultiplier).sp,
        ),
        modifier = Modifier.fillMaxWidth(),
      )
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          TextButton(onClick = { shareTextContent(context, "Word Counter Report", summaryText) }) { Text("Share Report") }
          TextButton(onClick = { exportTextFile("word_count_report.txt", summaryText) }) { Text("Export TXT") }
        }
        TextButton(onClick = { text = "" }) { Text("Clear") }
      }
    }
    if (textPreset.showLiveCounters) {
      OmniCard(componentOverride = resultOverride) {
        OmniCopyRow("Words", stats.words.toString(), isMonospace = true)
        Spacer(Modifier.height(6.dp))
        OmniCopyRow("Characters (with spaces)", stats.charsWithSpaces.toString(), isMonospace = true)
        Spacer(Modifier.height(6.dp))
        OmniCopyRow("Characters (no spaces)", stats.charsWithoutSpaces.toString(), isMonospace = true)
        Spacer(Modifier.height(6.dp))
        OmniCopyRow("Sentences", stats.sentences.toString(), isMonospace = true)
        Spacer(Modifier.height(6.dp))
        OmniCopyRow("Paragraphs", stats.paragraphs.toString(), isMonospace = true)
        Spacer(Modifier.height(6.dp))
        OmniCopyRow("Lines", stats.lines.toString(), isMonospace = true)
        Spacer(Modifier.height(6.dp))
        OmniCopyRow("UTF-8 Byte Size", "${stats.utf8Bytes} bytes", isMonospace = true)
        Spacer(Modifier.height(6.dp))
        OmniCopyRow("Estimated Reading Time", "${stats.readingSeconds} sec (~200 wpm)", isMonospace = true)
        Spacer(Modifier.height(6.dp))
        OmniCopyRow("Estimated Speaking Time", "${stats.speakingSeconds} sec (~130 wpm)", isMonospace = true)
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun UnicodeStylerScreen() {
  val context = LocalContext.current
  var inputField by remember { mutableStateOf(TextFieldValue("Hello World 123")) }
  var selectedStyle by remember { mutableStateOf(UnicodeTextStyle.BOLD) }
  var markdownMode by remember { mutableStateOf(false) }

  val output = remember(inputField, selectedStyle, markdownMode) {
    if (markdownMode) {
      val txt = inputField.text
      when (selectedStyle) {
        UnicodeTextStyle.BOLD -> "**$txt**"
        UnicodeTextStyle.ITALIC -> "*$txt*"
        UnicodeTextStyle.BOLD_ITALIC -> "***$txt***"
        UnicodeTextStyle.STRIKETHROUGH -> "~~$txt~~"
        UnicodeTextStyle.MONOSPACE -> "`$txt`"
        else -> TextEngine.applyUnicodeStyle(txt, selectedStyle)
      }
    } else {
      val sel = inputField.selection
      if (!sel.collapsed && sel.min < sel.max && sel.max <= inputField.text.length) {
        val pre = inputField.text.substring(0, sel.min)
        val mid = TextEngine.applyUnicodeStyle(inputField.text.substring(sel.min, sel.max), selectedStyle)
        val post = inputField.text.substring(sel.max)
        pre + mid + post
      } else {
        TextEngine.applyUnicodeStyle(inputField.text, selectedStyle)
      }
    }
  }

  Column(
    modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    OmniCard {
      OutlinedTextField(
        value = inputField,
        onValueChange = { inputField = it },
        label = { Text("Input text (select range to transform selection)") },
        minLines = 3,
        modifier = Modifier.fillMaxWidth(),
      )
      Spacer(Modifier.height(6.dp))
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text("Markdown shortcut mode (**bold**, *italic*)", style = MaterialTheme.typography.bodySmall)
        Switch(checked = markdownMode, onCheckedChange = { markdownMode = it })
      }
    }

    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
      UnicodeTextStyle.entries.forEach { st ->
        FilterChip(selected = selectedStyle == st, onClick = { selectedStyle = st }, label = { Text(st.label) })
      }
    }

    selectedStyle.note?.let { note ->
      Text(note, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }

    OmniCard {
      OmniSectionHeader("Transformed Output")
      Spacer(Modifier.height(6.dp))
      Text(output, style = MaterialTheme.typography.titleMedium)
      Spacer(Modifier.height(10.dp))
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OmniButton(onClick = { copyToClipboard(context, "Styled Text", output) }) { Text("Copy Styled") }
        OmniOutlinedButton(onClick = { copyToClipboard(context, "Original Text", inputField.text) }) { Text("Copy Original") }
        TextButton(onClick = { inputField = TextFieldValue("") }) { Text("Clear") }
      }
    }
  }
}

@Composable
fun CaseConverterScreen() {
  var input by remember { mutableStateOf("hello world from omniKit") }
  Column(
    modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    OmniCard {
      OutlinedTextField(value = input, onValueChange = { input = it }, label = { Text("Text to convert") }, minLines = 3, modifier = Modifier.fillMaxWidth())
    }
    TextCaseMode.entries.forEach { mode ->
      val converted = remember(input, mode) { TextEngine.convertCase(input, mode) }
      OmniCopyRow(mode.label, converted)
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TextReverserScreen() {
  var input by remember { mutableStateOf("Hello 🌍 World!\nSecond line here.") }
  var mode by remember { mutableStateOf(TextReverseMode.ENTIRE) }
  val output = remember(input, mode) { TextEngine.reverseText(input, mode) }

  Column(
    modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    OmniCard {
      OutlinedTextField(value = input, onValueChange = { input = it }, label = { Text("Input text (emoji-safe)") }, minLines = 4, modifier = Modifier.fillMaxWidth())
    }
    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
      TextReverseMode.entries.forEach { m ->
        FilterChip(selected = mode == m, onClick = { mode = m }, label = { Text(m.label) })
      }
    }
    OmniCopyRow("Reversed Result", output)
  }
}

@Composable
fun FindAndReplaceScreen() {
  val context = LocalContext.current
  val exportTextFile = rememberTextFileSaver()
  val initialText = remember { "The quick brown fox jumps over the lazy dog. The fox is quick." }
  var text by remember { mutableStateOf(initialText) }
  var undoStack by remember { mutableStateOf(listOf<String>()) }
  var search by remember { mutableStateOf("fox") }
  var replace by remember { mutableStateOf("otter") }
  var matchCase by remember { mutableStateOf(false) }
  var wholeWord by remember { mutableStateOf(false) }
  var useRegex by remember { mutableStateOf(false) }
  var activeIdx by remember { mutableIntStateOf(0) }

  val matchesRes = remember(text, search, matchCase, wholeWord, useRegex) {
    TextEngine.findMatches(text, search, matchCase, wholeWord, useRegex)
  }
  val matches = matchesRes.getOrNull().orEmpty()
  val safeIdx = if (matches.isEmpty()) 0 else activeIdx.coerceIn(0, matches.lastIndex)

  val highlighted: AnnotatedString = remember(text, matches, safeIdx) {
    buildAnnotatedString {
      append(text)
      matches.forEachIndexed { idx, r ->
        val bg = if (idx == safeIdx) Color(0xFFFFB74D) else Color(0x88FFF176)
        addStyle(SpanStyle(background = bg, color = Color.Black), r.start, r.endExclusive)
      }
    }
  }

  Column(
    modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    OmniCard {
      OutlinedTextField(value = search, onValueChange = { search = it; activeIdx = 0 }, label = { Text("Find") }, modifier = Modifier.fillMaxWidth())
      Spacer(Modifier.height(8.dp))
      OutlinedTextField(value = replace, onValueChange = { replace = it }, label = { Text("Replace with") }, modifier = Modifier.fillMaxWidth())
      Spacer(Modifier.height(8.dp))
      Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        FilterChip(selected = matchCase, onClick = { matchCase = !matchCase }, label = { Text("Match Case") })
        FilterChip(selected = wholeWord, onClick = { wholeWord = !wholeWord }, label = { Text("Whole Word") })
        FilterChip(selected = useRegex, onClick = { useRegex = !useRegex }, label = { Text("Regex") })
      }
      Spacer(Modifier.height(6.dp))
      val err = matchesRes.exceptionOrNull()?.message
      if (err != null) {
        OmniBannerCard(
          title = "Invalid Search Pattern",
          message = err,
          kind = OmniBannerKind.ERROR,
        )
      } else {
        Text(
          "Matches: ${matches.size}" + if (matches.isNotEmpty()) " (Selected ${safeIdx + 1}/${matches.size})" else "",
          style = OmniTextStyles.tabularBody(MaterialTheme.typography.labelLarge),
          color = MaterialTheme.colorScheme.primary,
        )
      }
      Spacer(Modifier.height(8.dp))
      Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OmniOutlinedButton(enabled = matches.isNotEmpty(), onClick = {
          activeIdx = if (safeIdx - 1 < 0) matches.lastIndex else safeIdx - 1
        }) { Text("Prev") }
        OmniOutlinedButton(enabled = matches.isNotEmpty(), onClick = {
          activeIdx = (safeIdx + 1) % matches.size
        }) { Text("Next") }
        OmniButton(enabled = matches.isNotEmpty(), onClick = {
          val m = matches[safeIdx]
          undoStack = undoStack + text
          text = text.substring(0, m.start) + replace + text.substring(m.endExclusive)
        }) { Text("Replace") }
        OmniButton(enabled = matches.isNotEmpty(), onClick = {
          undoStack = undoStack + text
          var updated = text
          for (m in matches.asReversed()) {
            updated = updated.substring(0, m.start) + replace + updated.substring(m.endExclusive)
          }
          text = updated
        }) { Text("Replace All") }
        OmniOutlinedButton(enabled = undoStack.isNotEmpty(), onClick = {
          text = undoStack.last()
          undoStack = undoStack.dropLast(1)
        }) { Text("Undo") }
        OmniOutlinedButton(enabled = text != initialText, onClick = {
          undoStack = undoStack + text
          text = initialText
        }) { Text("Restore Original") }
      }
    }

    OmniCard {
      OmniSectionHeader("Match Preview")
      Spacer(Modifier.height(6.dp))
      Text(highlighted, style = MaterialTheme.typography.bodyLarge)
    }

    OmniCard {
      OutlinedTextField(value = text, onValueChange = { text = it }, label = { Text("Edit Source Text") }, minLines = 4, modifier = Modifier.fillMaxWidth())
      Spacer(Modifier.height(8.dp))
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OmniOutlinedButton(onClick = { copyToClipboard(context, "Updated Text", text) }) { Text("Copy") }
        OmniOutlinedButton(onClick = { shareTextContent(context, "Updated Text", text) }) { Text("Share") }
        OmniOutlinedButton(onClick = { exportTextFile("find_replace_output.txt", text) }) { Text("Export TXT") }
      }
    }
  }
}

@Composable
fun LoremIpsumScreen() {
  val context = LocalContext.current
  var langFilter by remember { mutableStateOf("") }
  var selectedLang by remember { mutableStateOf(LoremIpsumDataset.languages.first()) }
  var unit by remember { mutableStateOf(LoremUnit.PARAGRAPHS) }
  var countStr by remember { mutableStateOf("3") }
  var longParas by remember { mutableStateOf(false) }
  var includeHeadings by remember { mutableStateOf(false) }
  var seed by remember { mutableIntStateOf(42) }

  val count = countStr.toIntOrNull() ?: 3
  val generated = remember(selectedLang, unit, count, longParas, includeHeadings, seed) {
    LoremIpsumDataset.generate(selectedLang.code, unit, count, longParas, includeHeadings, seed)
  }
  val filteredLangs = remember(langFilter) {
    val q = langFilter.trim().lowercase()
    if (q.isEmpty()) LoremIpsumDataset.languages
    else LoremIpsumDataset.languages.filter { it.name.lowercase().contains(q) || it.nativeName.lowercase().contains(q) }
  }

  Column(
    modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    OmniCard {
      OutlinedTextField(value = langFilter, onValueChange = { langFilter = it }, label = { Text("Search 57 Offline Languages") }, modifier = Modifier.fillMaxWidth())
      Spacer(Modifier.height(8.dp))
      Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        filteredLangs.take(25).forEach { lp ->
          FilterChip(selected = lp.code == selectedLang.code, onClick = { selectedLang = lp }, label = { Text("${lp.name} (${lp.nativeName})") })
        }
      }
      Spacer(Modifier.height(8.dp))
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        LoremUnit.entries.forEach { u ->
          FilterChip(selected = unit == u, onClick = { unit = u }, label = { Text(u.label) })
        }
      }
      Spacer(Modifier.height(8.dp))
      OutlinedTextField(value = countStr, onValueChange = { countStr = it }, label = { Text("Count") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth())
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text("Long paragraphs")
        Switch(checked = longParas, onCheckedChange = { longParas = it })
      }
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text("Include headings")
        Switch(checked = includeHeadings, onCheckedChange = { includeHeadings = it })
      }
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OmniButton(onClick = { seed += 1 }) { Text("Regenerate") }
        OmniOutlinedButton(onClick = { copyToClipboard(context, "Generated Text", generated) }) { Text("Copy Output") }
      }
    }
    OmniCard {
      Text(generated, style = MaterialTheme.typography.bodyLarge)
    }
  }
}

// ===== ADDITIONAL TEXT UTILITIES (12) =====
@Composable
fun TextByteSizeScreen() {
  val context = LocalContext.current
  val exportTextFile = rememberTextFileSaver()
  var text by remember { mutableStateOf("OmniKit 🚀 नमस्ते") }
  val encodings = remember(text) { TextEngine.inspectByteEncodings(text) }
  val graphemeCount = remember(text) { TextEngine.countGraphemes(text) }
  val codePointCount = remember(text) { text.codePointCount(0, text.length) }
  val lossyEncodings = remember(encodings) { encodings.filter { it.lossyCharCount > 0 } }
  val report = remember(text, encodings, graphemeCount, codePointCount) {
    buildString {
      appendLine("Text Byte & Encoding Report")
      appendLine("Grapheme Clusters: $graphemeCount")
      appendLine("Unicode Code Points: $codePointCount")
      appendLine("UTF-16 Code Units: ${text.length}")
      encodings.forEach { info ->
        val note = if (info.lossyCharCount > 0) " (${info.lossyCharCount} unrepresentable -> replaced with '?')" else ""
        appendLine("${info.encoding}: ${info.bytes} bytes$note")
      }
    }.trimEnd()
  }

  Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
    OmniCard {
      OutlinedTextField(value = text, onValueChange = { text = it }, label = { Text("Input text") }, minLines = 3, modifier = Modifier.fillMaxWidth())
      Spacer(Modifier.height(8.dp))
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OmniOutlinedButton(onClick = { shareTextContent(context, "Text Byte Sizes", report) }) { Text("Share") }
        OmniOutlinedButton(onClick = { exportTextFile("byte_sizes.txt", report) }) { Text("Export TXT") }
      }
    }
    if (lossyEncodings.isNotEmpty()) {
      OmniBannerCard(
        title = "Lossy Character Encoding Detected",
        message = lossyEncodings.joinToString("\n") { "${it.encoding}: ${it.lossyCharCount} character(s) cannot be represented and would become '?'." },
        kind = OmniBannerKind.WARNING,
      )
    }
    OmniCard {
      OmniCopyRow("Grapheme Clusters (User-Perceived)", "$graphemeCount", isMonospace = true)
      Spacer(Modifier.height(6.dp))
      OmniCopyRow("Unicode Code Points", "$codePointCount", isMonospace = true)
      Spacer(Modifier.height(6.dp))
      OmniCopyRow("UTF-16 Code Units (String.length)", "${text.length}", isMonospace = true)
    }
    encodings.forEach { info ->
      val value = if (info.lossyCharCount > 0) "${info.bytes} bytes (${info.lossyCharCount} lossy)" else "${info.bytes} bytes"
      OmniCopyRow(info.encoding, value, isMonospace = true)
    }
  }
}

@Composable
fun TextDiffScreen() {
  val context = LocalContext.current
  val exportTextFile = rememberTextFileSaver()
  val sem = LocalSemanticColors.current
  var left by remember { mutableStateOf("Line 1: Welcome\nLine 2: Old text\nLine 3: Stay same") }
  var right by remember { mutableStateOf("Line 1: Welcome\nLine 2: Updated text\nLine 3: Stay same\nLine 4: Added line") }
  val diff = remember(left, right) { TextEngine.diffLines(left, right) }
  val diffText = remember(diff) {
    diff.joinToString("\n") { line ->
      val prefix = when (line.op) {
        TextEngine.DiffOp.ADDED -> "+ "
        TextEngine.DiffOp.REMOVED -> "- "
        TextEngine.DiffOp.SAME -> "  "
      }
      "$prefix${line.text}"
    }
  }
  Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
    OmniCard {
      OutlinedTextField(value = left, onValueChange = { left = it }, label = { Text("Original Text") }, minLines = 3, modifier = Modifier.fillMaxWidth())
      Spacer(Modifier.height(8.dp))
      OutlinedTextField(value = right, onValueChange = { right = it }, label = { Text("Modified Text") }, minLines = 3, modifier = Modifier.fillMaxWidth())
    }
    OmniCard {
      OmniSectionHeader(
        title = "Diff Output",
        action = {
          Row {
            TextButton(onClick = { shareTextContent(context, "Text Diff", diffText) }) { Text("Share") }
            TextButton(onClick = { exportTextFile("text_diff.txt", diffText) }) { Text("Export") }
          }
        },
      )
      Spacer(Modifier.height(6.dp))
      diff.forEach { line ->
        val (prefix, bg) = when (line.op) {
          TextEngine.DiffOp.ADDED -> "+ " to sem.success.copy(alpha = 0.22f)
          TextEngine.DiffOp.REMOVED -> "- " to MaterialTheme.colorScheme.error.copy(alpha = 0.22f)
          TextEngine.DiffOp.SAME -> "  " to Color.Transparent
        }
        Text(
          "$prefix${line.text}",
          modifier = Modifier.fillMaxWidth().background(bg).padding(horizontal = 6.dp, vertical = 2.dp),
          style = OmniTextStyles.monoCode(MaterialTheme.typography.bodyMedium),
        )
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LineSorterScreen() {
  val context = LocalContext.current
  val exportTextFile = rememberTextFileSaver()
  var text by remember { mutableStateOf("Banana\napple\n10\n2\nCherry") }
  var mode by remember { mutableStateOf(TextEngine.SortMode.ALPHA_ASC) }
  var ignoreCase by remember { mutableStateOf(true) }
  val sorted = remember(text, mode, ignoreCase) { TextEngine.sortLines(text, mode, ignoreCase) }
  Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
    OmniCard { OutlinedTextField(value = text, onValueChange = { text = it }, label = { Text("Lines to sort") }, minLines = 4, modifier = Modifier.fillMaxWidth()) }
    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
      TextEngine.SortMode.entries.forEach { m -> FilterChip(selected = mode == m, onClick = { mode = m }, label = { Text(m.label) }) }
    }
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
      Text("Ignore case")
      Switch(checked = ignoreCase, onCheckedChange = { ignoreCase = it })
    }
    OmniCopyRow(
      label = "Sorted Output",
      value = sorted,
      onShare = { shareTextContent(context, "Sorted Lines", sorted) },
      onExport = { exportTextFile("sorted_lines.txt", sorted) },
    )
  }
}

@Composable
fun LineDeduplicatorScreen() {
  val context = LocalContext.current
  val exportTextFile = rememberTextFileSaver()
  var text by remember { mutableStateOf("apple\nbanana\nApple\ncherry\nbanana") }
  var ignoreCase by remember { mutableStateOf(true) }
  var trimFirst by remember { mutableStateOf(true) }
  val (out, removed) = remember(text, ignoreCase, trimFirst) { TextEngine.deduplicateLines(text, ignoreCase, trimFirst) }
  Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
    OmniCard {
      OutlinedTextField(value = text, onValueChange = { text = it }, label = { Text("Input lines") }, minLines = 4, modifier = Modifier.fillMaxWidth())
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text("Ignore case"); Switch(checked = ignoreCase, onCheckedChange = { ignoreCase = it })
      }
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text("Trim whitespace"); Switch(checked = trimFirst, onCheckedChange = { trimFirst = it })
      }
    }
    OmniCopyRow(
      label = "Unique Lines ($removed duplicates removed)",
      value = out,
      onShare = { shareTextContent(context, "Unique Lines", out) },
      onExport = { exportTextFile("unique_lines.txt", out) },
    )
  }
}

@Composable
fun WhitespaceCleanerScreen() {
  val context = LocalContext.current
  val exportTextFile = rememberTextFileSaver()
  var text by remember { mutableStateOf("  Hello\t\tworld   \n\n\n  Next   line  ") }
  var collapse by remember { mutableStateOf(true) }
  var tabs by remember { mutableStateOf(true) }
  var trim by remember { mutableStateOf(true) }
  var blanks by remember { mutableStateOf(true) }
  val cleaned = remember(text, collapse, tabs, trim, blanks) { TextEngine.cleanWhitespace(text, collapse, tabs, trim, blanks) }
  Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
    OmniCard {
      OutlinedTextField(value = text, onValueChange = { text = it }, label = { Text("Messy text") }, minLines = 4, modifier = Modifier.fillMaxWidth())
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) { Text("Tabs to spaces"); Switch(checked = tabs, onCheckedChange = { tabs = it }) }
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) { Text("Collapse extra spaces"); Switch(checked = collapse, onCheckedChange = { collapse = it }) }
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) { Text("Trim lines"); Switch(checked = trim, onCheckedChange = { trim = it }) }
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) { Text("Remove blank lines"); Switch(checked = blanks, onCheckedChange = { blanks = it }) }
    }
    OmniCopyRow(
      label = "Cleaned Text",
      value = cleaned,
      onShare = { shareTextContent(context, "Cleaned Text", cleaned) },
      onExport = { exportTextFile("cleaned_text.txt", cleaned) },
    )
  }
}

@Composable
fun SlugGeneratorScreen() {
  var title by remember { mutableStateOf("10 Best Offline Android Tools in 2026!") }
  var sep by remember { mutableStateOf("-") }
  val slug = remember(title, sep) { TextEngine.generateSlug(title, sep) }
  Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
    OmniCard {
      OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title or Heading") }, modifier = Modifier.fillMaxWidth())
      Spacer(Modifier.height(8.dp))
      OmniSegmentedControl(
        options = listOf("-", "_"),
        selected = sep,
        onSelect = { sep = it },
        labelFor = { if (it == "-") "Hyphen (-)" else "Underscore (_)" },
      )
    }
    OmniCopyRow("URL Slug", slug, isMonospace = true)
  }
}

@Composable
fun UrlInspectorScreen() {
  var raw by remember { mutableStateOf("https://example.com:8443/tools/search?q=android+compose&tab=1#results") }
  val info = remember(raw) { TextEngine.inspectUrl(raw) }
  Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
    OmniCard { OutlinedTextField(value = raw, onValueChange = { raw = it }, label = { Text("URL to inspect") }, modifier = Modifier.fillMaxWidth()) }
    if (!info.valid) {
      OmniBannerCard(
        title = "Invalid URL",
        message = info.error ?: "Enter a valid http/https URL to inspect its components.",
        kind = OmniBannerKind.ERROR,
      )
    } else {
      OmniCard {
        OmniCopyRow("Protocol / Scheme", info.scheme, isMonospace = true)
        Spacer(Modifier.height(6.dp))
        OmniCopyRow("Host", info.host, isMonospace = true)
        Spacer(Modifier.height(6.dp))
        OmniCopyRow("Port", info.port, isMonospace = true)
        Spacer(Modifier.height(6.dp))
        OmniCopyRow("Path", info.path, isMonospace = true)
        Spacer(Modifier.height(6.dp))
        OmniCopyRow("Fragment", info.fragment, isMonospace = true)
        if (info.queryParams.isNotEmpty()) {
          Spacer(Modifier.height(8.dp))
          OmniSectionHeader("Query Parameters")
          info.queryParams.forEach { (k, v) ->
            Spacer(Modifier.height(4.dp))
            OmniCopyRow(k, v, isMonospace = true)
          }
        }
      }
    }
  }
}

@Composable
fun HtmlEntityConverterScreen() {
  var input by remember { mutableStateOf("<div class=\"card\">5 > 3 & \"Hello\" ©</div>") }
  var encodeMode by remember { mutableStateOf(true) }
  val output = remember(input, encodeMode) {
    if (encodeMode) EncodingEngine.encodeHtmlEntities(input) else EncodingEngine.decodeHtmlEntities(input)
  }
  Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
    OmniCard {
      OmniSegmentedControl(
        options = listOf(true, false),
        selected = encodeMode,
        onSelect = { encodeMode = it },
        labelFor = { if (it) "Encode" else "Decode" },
      )
      Spacer(Modifier.height(8.dp))
      OutlinedTextField(value = input, onValueChange = { input = it }, label = { Text("Input") }, minLines = 3, modifier = Modifier.fillMaxWidth())
    }
    OmniCopyRow("Output", output, isMonospace = true)
  }
}

@Composable
fun UnicodeExplorerScreen() {
  var text by remember { mutableStateOf("OmniKit 🚀 αβγ नमस्ते") }
  val items = remember(text) { TextEngine.inspectUnicode(text) }
  Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
    OmniCard { OutlinedTextField(value = text, onValueChange = { text = it }, label = { Text("Inspect Unicode characters") }, modifier = Modifier.fillMaxWidth()) }
    items.forEach { info ->
      OmniCard(padding = 10.dp) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
          Text(info.symbol, style = MaterialTheme.typography.headlineMedium)
          Column(modifier = Modifier.weight(1f).padding(start = 12.dp)) {
            Text(
              "${info.codePointHex} (${info.decimal}) — ${info.name}",
              style = OmniTextStyles.monoCode(MaterialTheme.typography.labelLarge),
            )
            Text(
              "${info.category} • UTF-8: ${info.utf8Hex}",
              style = OmniTextStyles.monoCode(MaterialTheme.typography.bodySmall),
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }
    }
  }
}

@Composable
fun CharFrequencyScreen() {
  var text by remember { mutableStateOf("Mississippi river") }
  var ignoreWs by remember { mutableStateOf(true) }
  val freq = remember(text, ignoreWs) { TextEngine.charFrequency(text, ignoreWs) }
  val total = freq.sumOf { it.second }.coerceAtLeast(1)
  Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
    OmniCard {
      OutlinedTextField(value = text, onValueChange = { text = it }, label = { Text("Text") }, minLines = 3, modifier = Modifier.fillMaxWidth())
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text("Ignore whitespace"); Switch(checked = ignoreWs, onCheckedChange = { ignoreWs = it })
      }
    }
    OmniCard {
      freq.take(40).forEach { (ch, cnt) ->
        val pct = cnt * 100.0 / total
        Row(modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp), horizontalArrangement = Arrangement.SpaceBetween) {
          Text("'$ch'", style = OmniTextStyles.monoCode(MaterialTheme.typography.bodyMedium), fontWeight = FontWeight.Bold)
          Text("$cnt (${"%.1f".format(pct)}%)", style = OmniTextStyles.tabularBody(MaterialTheme.typography.bodyMedium))
        }
      }
    }
  }
}

@Composable
fun WordFrequencyScreen() {
  var text by remember { mutableStateOf("Compose makes Android UI declarative and Compose makes styling modular and clean.") }
  var ignoreStop by remember { mutableStateOf(true) }
  val freq = remember(text, ignoreStop) { TextEngine.wordFrequency(text, ignoreStop) }
  Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
    OmniCard {
      OutlinedTextField(value = text, onValueChange = { text = it }, label = { Text("Text") }, minLines = 4, modifier = Modifier.fillMaxWidth())
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text("Filter common stop words"); Switch(checked = ignoreStop, onCheckedChange = { ignoreStop = it })
      }
    }
    OmniCard {
      freq.take(40).forEach { (w, cnt) ->
        Row(modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp), horizontalArrangement = Arrangement.SpaceBetween) {
          Text(w, fontWeight = FontWeight.SemiBold)
          Text("$cnt×", style = OmniTextStyles.tabularBody(MaterialTheme.typography.bodyMedium))
        }
      }
    }
  }
}

@Composable
fun ReadingSpeakingEstimatorScreen() {
  var text by remember { mutableStateOf("Paste an article or speech script here to estimate reading and presentation time.") }
  var readWpm by remember { mutableStateOf("200") }
  var speakWpm by remember { mutableStateOf("130") }
  val stats = remember(text, readWpm, speakWpm) {
    TextEngine.analyzeStats(text, readWpm.toIntOrNull() ?: 200, speakWpm.toIntOrNull() ?: 130)
  }
  Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
    OmniCard {
      OutlinedTextField(value = text, onValueChange = { text = it }, label = { Text("Article or Script") }, minLines = 5, modifier = Modifier.fillMaxWidth())
      Spacer(Modifier.height(8.dp))
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(value = readWpm, onValueChange = { readWpm = it }, label = { Text("Reading WPM") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
        OutlinedTextField(value = speakWpm, onValueChange = { speakWpm = it }, label = { Text("Speaking WPM") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
      }
    }
    OmniCard {
      OmniCopyRow("Word Count", "${stats.words} words", isMonospace = true)
      Spacer(Modifier.height(6.dp))
      OmniCopyRow("Reading Duration", "${stats.readingSeconds / 60}m ${stats.readingSeconds % 60}s", isMonospace = true)
      Spacer(Modifier.height(6.dp))
      OmniCopyRow("Speaking Duration", "${stats.speakingSeconds / 60}m ${stats.speakingSeconds % 60}s", isMonospace = true)
    }
  }
}
