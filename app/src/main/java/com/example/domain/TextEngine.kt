package com.example.domain

import java.net.URLDecoder
import java.nio.charset.Charset
import java.text.BreakIterator
import java.util.Locale
import kotlin.math.ceil

enum class UnicodeTextStyle(val label: String, val note: String? = null) {
  BOLD("Bold"),
  ITALIC("Italic"),
  BOLD_ITALIC("Bold Italic"),
  UNDERLINE("Underline"),
  STRIKETHROUGH("Strikethrough"),
  MONOSPACE("Monospace"),
  SCRIPT("Script"),
  BOLD_SCRIPT("Bold Script"),
  FRAKTUR("Fraktur"),
  DOUBLE_STRUCK("Double-Struck"),
  SMALL_CAPS("Small Capitals"),
  SUPERSCRIPT("Superscript", "Unicode superscript is incomplete for some letters; unsupported chars remain unchanged."),
  SUBSCRIPT("Subscript", "Unicode subscript only supports a subset of chars; unsupported chars remain unchanged."),
  CIRCLED("Circled"),
  FULL_WIDTH("Full-Width"),
  SMALL_TEXT("Small Text"),
}

enum class TextCaseMode(val label: String) {
  LOWER("lowercase"),
  UPPER("UPPERCASE"),
  TITLE("Title Case"),
  SENTENCE("Sentence case"),
  CAPITALIZED("Capitalized Words"),
  CAMEL("camelCase"),
  PASCAL("PascalCase"),
  SNAKE("snake_case"),
  KEBAB("kebab-case"),
  CONSTANT("CONSTANT_CASE"),
  ALTERNATING("aLtErNaTiNg cAsE"),
  INVERSE("InVeRsE CaSe"),
}

enum class TextReverseMode(val label: String) {
  ENTIRE("Reverse entire text"),
  EACH_WORD_CHARS("Reverse chars in each word"),
  WORD_ORDER("Reverse word order"),
  EACH_LINE("Reverse individual lines"),
  EACH_SENTENCE("Reverse each sentence"),
}

data class TextStats(
  val charsWithSpaces: Int,
  val charsWithoutSpaces: Int,
  val words: Int,
  val sentences: Int,
  val paragraphs: Int,
  val lines: Int,
  val utf8Bytes: Int,
  val readingSeconds: Int,
  val speakingSeconds: Int,
)

object TextEngine {
  fun analyzeStats(text: String, readingWpm: Int = 200, speakingWpm: Int = 130): TextStats {
    if (text.isEmpty()) return TextStats(0, 0, 0, 0, 0, 0, 0, 0, 0)
    val charsWith = text.length
    val charsNo = text.count { !it.isWhitespace() }
    val wordList = text.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
    val words = wordList.size
    val sentences = text.split(Regex("[.!?।。！？]+")).count { it.trim().isNotEmpty() }
    val paragraphs = text.split(Regex("\\n\\s*\\n")).count { it.trim().isNotEmpty() }
    val lines = text.split('\n').size
    val bytes = text.toByteArray(Charsets.UTF_8).size
    val readSec = if (words == 0) 0 else ceil(words * 60.0 / readingWpm.coerceAtLeast(1)).toInt()
    val speakSec = if (words == 0) 0 else ceil(words * 60.0 / speakingWpm.coerceAtLeast(1)).toInt()
    return TextStats(charsWith, charsNo, words, sentences, paragraphs, lines, bytes, readSec, speakSec)
  }

  // ---- Unicode Styled Text ----
  private val smallCapsMap = mapOf(
    'a' to 'ᴀ', 'b' to 'ʙ', 'c' to 'ᴄ', 'd' to 'ᴅ', 'e' to 'ᴇ', 'f' to 'ғ', 'g' to 'ɢ', 'h' to 'ʜ',
    'i' to 'ɪ', 'j' to 'ᴊ', 'k' to 'ᴋ', 'l' to 'ʟ', 'm' to 'ᴍ', 'n' to 'ɴ', 'o' to 'ᴏ', 'p' to 'ᴘ',
    'q' to 'ǫ', 'r' to 'ʀ', 's' to 's', 't' to 'ᴛ', 'u' to 'ᴜ', 'v' to 'ᴠ', 'w' to 'ᴡ', 'x' to 'x',
    'y' to 'ʏ', 'z' to 'ᴢ',
  )

  private val superscriptMap = mapOf(
    '0' to '⁰', '1' to '¹', '2' to '²', '3' to '³', '4' to '⁴', '5' to '⁵', '6' to '⁶', '7' to '⁷', '8' to '⁸', '9' to '⁹',
    '+' to '⁺', '-' to '⁻', '=' to '⁼', '(' to '⁽', ')' to '⁾',
    'a' to 'ᵃ', 'b' to 'ᵇ', 'c' to 'ᶜ', 'd' to 'ᵈ', 'e' to 'ᵉ', 'f' to 'ᶠ', 'g' to 'ᵍ', 'h' to 'ʰ',
    'i' to 'ⁱ', 'j' to 'ʲ', 'k' to 'ᵏ', 'l' to 'ˡ', 'm' to 'ᵐ', 'n' to 'ⁿ', 'o' to 'ᵒ', 'p' to 'ᵖ',
    'r' to 'ʳ', 's' to 'ˢ', 't' to 'ᵗ', 'u' to 'ᵘ', 'v' to 'ᵛ', 'w' to 'ʷ', 'x' to 'ˣ', 'y' to 'ʸ', 'z' to 'ᶻ',
    'A' to 'ᴬ', 'B' to 'ᴮ', 'D' to 'ᴰ', 'E' to 'ᴱ', 'G' to 'ᴳ', 'H' to 'ᴴ', 'I' to 'ᴵ', 'J' to 'ᴶ',
    'K' to 'ᴷ', 'L' to 'ᴸ', 'M' to 'ᴹ', 'N' to 'ᴺ', 'O' to 'ᴼ', 'P' to 'ᴾ', 'R' to 'ᴿ', 'T' to 'ᵀ',
    'U' to 'ᵁ', 'V' to 'ⱽ', 'W' to 'ᵂ',
  )

  private val subscriptMap = mapOf(
    '0' to '₀', '1' to '₁', '2' to '₂', '3' to '₃', '4' to '₄', '5' to '₅', '6' to '₆', '7' to '₇', '8' to '₈', '9' to '₉',
    '+' to '₊', '-' to '₋', '=' to '₌', '(' to '₍', ')' to '₎',
    'a' to 'ₐ', 'e' to 'ₑ', 'h' to 'ₕ', 'i' to 'ᵢ', 'j' to 'ⱼ', 'k' to 'ₖ', 'l' to 'ₗ', 'm' to 'ₘ',
    'n' to 'ₙ', 'o' to 'ₒ', 'p' to 'ₚ', 'r' to 'ᵣ', 's' to 'ₛ', 't' to 'ₜ', 'u' to 'ᵤ', 'v' to 'ᵥ', 'x' to 'ₓ',
  )

  private val scriptExceptions = mapOf(
    'B' to 0x212C, 'E' to 0x2130, 'F' to 0x2131, 'H' to 0x210B, 'I' to 0x2110,
    'L' to 0x2112, 'M' to 0x2133, 'R' to 0x211B, 'e' to 0x212F, 'g' to 0x210A, 'o' to 0x2134,
  )

  private val frakturExceptions = mapOf(
    'C' to 0x212D, 'H' to 0x210C, 'I' to 0x2111, 'R' to 0x211C, 'Z' to 0x2128,
  )

  private val doubleStruckExceptions = mapOf(
    'C' to 0x2102, 'H' to 0x210D, 'N' to 0x2115, 'P' to 0x2119, 'Q' to 0x211A, 'R' to 0x211D, 'Z' to 0x2124,
  )

  fun applyUnicodeStyle(input: String, style: UnicodeTextStyle): String {
    if (input.isEmpty()) return ""
    val sb = StringBuilder()
    var i = 0
    while (i < input.length) {
      val cp = input.codePointAt(i)
      i += Character.charCount(cp)
      val ch = if (cp < 0x10000) cp.toChar() else null

      when (style) {
        UnicodeTextStyle.UNDERLINE -> {
          sb.appendCodePoint(cp)
          if (!Character.isWhitespace(cp)) sb.append('\u0332')
        }
        UnicodeTextStyle.STRIKETHROUGH -> {
          sb.appendCodePoint(cp)
          if (!Character.isWhitespace(cp)) sb.append('\u0336')
        }
        UnicodeTextStyle.BOLD -> sb.appendCodePoint(mapMathBlock(cp, 0x1D400, 0x1D41A, 0x1D7CE))
        UnicodeTextStyle.ITALIC -> {
          if (cp == 'h'.code) sb.appendCodePoint(0x210E)
          else sb.appendCodePoint(mapMathBlock(cp, 0x1D434, 0x1D44E, null))
        }
        UnicodeTextStyle.BOLD_ITALIC -> sb.appendCodePoint(mapMathBlock(cp, 0x1D468, 0x1D482, null))
        UnicodeTextStyle.MONOSPACE -> sb.appendCodePoint(mapMathBlock(cp, 0x1D670, 0x1D68A, 0x1D7F6))
        UnicodeTextStyle.SCRIPT -> {
          val ex = ch?.let { scriptExceptions[it] }
          sb.appendCodePoint(ex ?: mapMathBlock(cp, 0x1D49C, 0x1D4B6, null))
        }
        UnicodeTextStyle.BOLD_SCRIPT -> sb.appendCodePoint(mapMathBlock(cp, 0x1D4D0, 0x1D4EA, null))
        UnicodeTextStyle.FRAKTUR -> {
          val ex = ch?.let { frakturExceptions[it] }
          sb.appendCodePoint(ex ?: mapMathBlock(cp, 0x1D504, 0x1D51E, null))
        }
        UnicodeTextStyle.DOUBLE_STRUCK -> {
          val ex = ch?.let { doubleStruckExceptions[it] }
          sb.appendCodePoint(ex ?: mapMathBlock(cp, 0x1D538, 0x1D552, 0x1D7D8))
        }
        UnicodeTextStyle.SMALL_CAPS -> sb.append(ch?.let { smallCapsMap[it] } ?: Character.toChars(cp).concatToString())
        UnicodeTextStyle.SUPERSCRIPT -> sb.append(ch?.let { superscriptMap[it] } ?: Character.toChars(cp).concatToString())
        UnicodeTextStyle.SUBSCRIPT -> sb.append(ch?.let { subscriptMap[it] } ?: Character.toChars(cp).concatToString())
        UnicodeTextStyle.CIRCLED -> {
          val mapped = when (cp) {
            in 'A'.code..'Z'.code -> 0x24B6 + (cp - 'A'.code)
            in 'a'.code..'z'.code -> 0x24D0 + (cp - 'a'.code)
            '0'.code -> 0x24EA
            in '1'.code..'9'.code -> 0x2460 + (cp - '1'.code)
            else -> cp
          }
          sb.appendCodePoint(mapped)
        }
        UnicodeTextStyle.FULL_WIDTH -> {
          val mapped = when (cp) {
            ' '.code -> 0x3000
            in 0x21..0x7E -> 0xFF01 + (cp - 0x21)
            else -> cp
          }
          sb.appendCodePoint(mapped)
        }
        UnicodeTextStyle.SMALL_TEXT -> {
          val mapped = ch?.let { smallCapsMap[it.lowercaseChar()] }
          if (mapped != null && ch.isLowerCase()) sb.append(mapped)
          else if (ch != null && ch in '0'..'9') sb.append(superscriptMap[ch] ?: ch)
          else sb.appendCodePoint(cp)
        }
      }
    }
    return sb.toString()
  }

  private fun mapMathBlock(cp: Int, upperStart: Int, lowerStart: Int, digitStart: Int?): Int = when (cp) {
    in 'A'.code..'Z'.code -> upperStart + (cp - 'A'.code)
    in 'a'.code..'z'.code -> lowerStart + (cp - 'a'.code)
    in '0'.code..'9'.code -> if (digitStart != null) digitStart + (cp - '0'.code) else cp
    else -> cp
  }

  // ---- Case Converter ----
  fun convertCase(input: String, mode: TextCaseMode): String {
    if (input.isEmpty()) return ""
    return when (mode) {
      TextCaseMode.LOWER -> input.lowercase(Locale.getDefault())
      TextCaseMode.UPPER -> input.uppercase(Locale.getDefault())
      TextCaseMode.CAPITALIZED -> input.split(Regex("(?<=\\s)|(?=\\s)")).joinToString("") { token ->
        if (token.isBlank()) token else token.replaceFirstChar { it.titlecase(Locale.getDefault()) }
      }
      TextCaseMode.TITLE -> {
        val minor = setOf("a", "an", "and", "as", "at", "but", "by", "for", "in", "nor", "of", "on", "or", "per", "the", "to", "vs")
        val words = input.lowercase(Locale.getDefault()).split(Regex("(?<=\\s)|(?=\\s)"))
        val nonBlankIndices = words.indices.filter { words[it].isNotBlank() }
        val firstIdx = nonBlankIndices.firstOrNull()
        val lastIdx = nonBlankIndices.lastOrNull()
        words.mapIndexed { idx, w ->
          if (w.isBlank()) w
          else if (idx != firstIdx && idx != lastIdx && w in minor) w
          else w.replaceFirstChar { it.titlecase(Locale.getDefault()) }
        }.joinToString("")
      }
      TextCaseMode.SENTENCE -> {
        val sb = StringBuilder()
        var capitalizeNext = true
        for (ch in input.lowercase(Locale.getDefault())) {
          if (capitalizeNext && ch.isLetter()) {
            sb.append(ch.titlecase(Locale.getDefault()))
            capitalizeNext = false
          } else {
            sb.append(ch)
            if (ch == '.' || ch == '!' || ch == '?' || ch == '\n') capitalizeNext = true
          }
        }
        sb.toString()
      }
      TextCaseMode.CAMEL -> {
        val words = splitIdentifierWords(input)
        words.mapIndexed { i, w ->
          val lower = w.lowercase(Locale.getDefault())
          if (i == 0) lower else lower.replaceFirstChar { it.titlecase(Locale.getDefault()) }
        }.joinToString("")
      }
      TextCaseMode.PASCAL -> splitIdentifierWords(input).joinToString("") {
        it.lowercase(Locale.getDefault()).replaceFirstChar { c -> c.titlecase(Locale.getDefault()) }
      }
      TextCaseMode.SNAKE -> splitIdentifierWords(input).joinToString("_") { it.lowercase(Locale.getDefault()) }
      TextCaseMode.KEBAB -> splitIdentifierWords(input).joinToString("-") { it.lowercase(Locale.getDefault()) }
      TextCaseMode.CONSTANT -> splitIdentifierWords(input).joinToString("_") { it.uppercase(Locale.getDefault()) }
      TextCaseMode.ALTERNATING -> {
        var upper = false
        buildString {
          for (ch in input) {
            if (ch.isLetter()) {
              append(if (upper) ch.uppercaseChar() else ch.lowercaseChar())
              upper = !upper
            } else append(ch)
          }
        }
      }
      TextCaseMode.INVERSE -> buildString {
        for (ch in input) {
          append(
            when {
              ch.isUpperCase() -> ch.lowercaseChar()
              ch.isLowerCase() -> ch.uppercaseChar()
              else -> ch
            },
          )
        }
      }
    }
  }

  private fun splitIdentifierWords(input: String): List<String> =
    input.replace(Regex("([a-z0-9])([A-Z])"), "$1 $2")
      .split(Regex("[\\s_\\-./]+"))
      .filter { it.isNotBlank() }

  // ---- Grapheme-safe Text Reverser ----
  fun reverseGraphemes(text: String): String {
    if (text.isEmpty()) return ""
    val bi = BreakIterator.getCharacterInstance(Locale.getDefault())
    bi.setText(text)
    val clusters = mutableListOf<String>()
    var start = bi.first()
    var end = bi.next()
    while (end != BreakIterator.DONE) {
      clusters += text.substring(start, end)
      start = end
      end = bi.next()
    }
    return clusters.asReversed().joinToString("")
  }

  fun reverseText(input: String, mode: TextReverseMode): String = when (mode) {
    TextReverseMode.ENTIRE -> reverseGraphemes(input)
    TextReverseMode.EACH_WORD_CHARS -> {
      Regex("\\S+|\\s+").findAll(input).joinToString("") { m ->
        if (m.value.isBlank()) m.value else reverseGraphemes(m.value)
      }
    }
    TextReverseMode.WORD_ORDER -> input.split('\n').joinToString("\n") { line ->
      line.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }.asReversed().joinToString(" ")
    }
    TextReverseMode.EACH_LINE -> input.split('\n').joinToString("\n") { reverseGraphemes(it) }
    TextReverseMode.EACH_SENTENCE -> {
      val parts = Regex("[^.!?]+|[.!?]+\\s*").findAll(input).map { it.value }.toList()
      parts.joinToString("") { seg ->
        if (seg.trim().matches(Regex("[.!?]+"))) seg
        else seg.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }.asReversed().joinToString(" ")
      }
    }
  }

  // ---- Find and Replace ----
  data class MatchRange(val start: Int, val endExclusive: Int)

  fun findMatches(
    text: String,
    query: String,
    matchCase: Boolean,
    wholeWord: Boolean,
    useRegex: Boolean,
  ): Result<List<MatchRange>> = runCatching {
    if (query.isEmpty()) return@runCatching emptyList()
    val patternStr = when {
      useRegex && wholeWord -> "\\b(?:$query)\\b"
      useRegex -> query
      wholeWord -> "\\b${Regex.escape(query)}\\b"
      else -> Regex.escape(query)
    }
    val opts = if (matchCase) emptySet() else setOf(RegexOption.IGNORE_CASE)
    Regex(patternStr, opts).findAll(text).map { MatchRange(it.range.first, it.range.last + 1) }.toList()
  }

  // ---- Additional Text Tools ----
  data class ByteEncodingInfo(
    val encoding: String,
    val bytes: Int,
    val lossyCharCount: Int,
  )

  fun byteSizes(text: String): List<Pair<String, Int>> {
    val encodings = listOf(
      "UTF-8" to Charsets.UTF_8,
      "UTF-16BE" to Charsets.UTF_16BE,
      "UTF-16LE" to Charsets.UTF_16LE,
      "UTF-32BE" to Charset.forName("UTF-32BE"),
      "US-ASCII" to Charsets.US_ASCII,
      "ISO-8859-1" to Charset.forName("ISO-8859-1"),
    )
    return encodings.map { (name, cs) -> name to text.toByteArray(cs).size }
  }

  fun inspectByteEncodings(text: String): List<ByteEncodingInfo> {
    val encodings = listOf(
      "UTF-8" to Charsets.UTF_8,
      "UTF-16BE" to Charsets.UTF_16BE,
      "UTF-16LE" to Charsets.UTF_16LE,
      "UTF-32BE" to Charset.forName("UTF-32BE"),
      "US-ASCII" to Charsets.US_ASCII,
      "ISO-8859-1" to Charset.forName("ISO-8859-1"),
    )
    return encodings.map { (name, cs) ->
      val encoder = cs.newEncoder()
      var lossy = 0
      var i = 0
      while (i < text.length) {
        val cp = text.codePointAt(i)
        val count = Character.charCount(cp)
        val sub = text.substring(i, i + count)
        if (!encoder.canEncode(sub)) lossy++
        i += count
      }
      ByteEncodingInfo(name, text.toByteArray(cs).size, lossy)
    }
  }

  fun countGraphemes(text: String): Int {
    if (text.isEmpty()) return 0
    val bi = BreakIterator.getCharacterInstance(Locale.getDefault())
    bi.setText(text)
    var count = 0
    while (bi.next() != BreakIterator.DONE) count++
    return count
  }

  enum class DiffOp { SAME, ADDED, REMOVED }
  data class DiffLine(val op: DiffOp, val text: String)

  fun diffLines(left: String, right: String): List<DiffLine> {
    val a = left.split('\n')
    val b = right.split('\n')
    val m = a.size
    val n = b.size
    val dp = Array(m + 1) { IntArray(n + 1) }
    for (i in m - 1 downTo 0) {
      for (j in n - 1 downTo 0) {
        dp[i][j] = if (a[i] == b[j]) dp[i + 1][j + 1] + 1 else maxOf(dp[i + 1][j], dp[i][j + 1])
      }
    }
    val out = mutableListOf<DiffLine>()
    var i = 0
    var j = 0
    while (i < m && j < n) {
      when {
        a[i] == b[j] -> { out += DiffLine(DiffOp.SAME, a[i]); i++; j++ }
        dp[i + 1][j] >= dp[i][j + 1] -> { out += DiffLine(DiffOp.REMOVED, a[i]); i++ }
        else -> { out += DiffLine(DiffOp.ADDED, b[j]); j++ }
      }
    }
    while (i < m) { out += DiffLine(DiffOp.REMOVED, a[i]); i++ }
    while (j < n) { out += DiffLine(DiffOp.ADDED, b[j]); j++ }
    return out
  }

  enum class SortMode(val label: String) {
    ALPHA_ASC("A → Z"),
    ALPHA_DESC("Z → A"),
    NUMERIC_ASC("Numeric ↑"),
    NUMERIC_DESC("Numeric ↓"),
    LENGTH_ASC("Shortest first"),
    LENGTH_DESC("Longest first"),
    REVERSE("Reverse line order"),
  }

  fun sortLines(text: String, mode: SortMode, ignoreCase: Boolean = true): String {
    val lines = text.split('\n')
    val sorted = when (mode) {
      SortMode.ALPHA_ASC -> lines.sortedWith { x, y -> if (ignoreCase) x.compareTo(y, true) else x.compareTo(y) }
      SortMode.ALPHA_DESC -> lines.sortedWith { x, y -> if (ignoreCase) y.compareTo(x, true) else y.compareTo(x) }
      SortMode.NUMERIC_ASC -> lines.sortedBy { it.trim().toDoubleOrNull() ?: Double.MAX_VALUE }
      SortMode.NUMERIC_DESC -> lines.sortedByDescending { it.trim().toDoubleOrNull() ?: -Double.MAX_VALUE }
      SortMode.LENGTH_ASC -> lines.sortedBy { it.length }
      SortMode.LENGTH_DESC -> lines.sortedByDescending { it.length }
      SortMode.REVERSE -> lines.asReversed()
    }
    return sorted.joinToString("\n")
  }

  fun deduplicateLines(text: String, ignoreCase: Boolean, trimFirst: Boolean): Pair<String, Int> {
    val seen = LinkedHashSet<String>()
    val result = mutableListOf<String>()
    var removed = 0
    for (line in text.split('\n')) {
      val norm = (if (trimFirst) line.trim() else line).let { if (ignoreCase) it.lowercase() else it }
      if (seen.add(norm)) result += (if (trimFirst) line.trim() else line) else removed++
    }
    return result.joinToString("\n") to removed
  }

  fun cleanWhitespace(
    text: String,
    collapseSpaces: Boolean,
    tabsToSpaces: Boolean,
    trimLines: Boolean,
    removeBlankLines: Boolean,
  ): String {
    var lines = text.split('\n')
    if (tabsToSpaces) lines = lines.map { it.replace("\t", " ") }
    if (collapseSpaces) lines = lines.map { it.replace(Regex(" {2,}"), " ") }
    if (trimLines) lines = lines.map { it.trim() }
    if (removeBlankLines) lines = lines.filter { it.isNotBlank() }
    return lines.joinToString("\n")
  }

  fun generateSlug(title: String, separator: String = "-"): String {
    val normalized = java.text.Normalizer.normalize(title, java.text.Normalizer.Form.NFD)
      .replace(Regex("\\p{InCombiningDiacriticalMarks}+"), "")
    return normalized.lowercase(Locale.US)
      .replace(Regex("[^a-z0-9\\s-]"), "")
      .trim()
      .replace(Regex("[\\s-]+"), separator)
  }

  data class UrlInspection(
    val valid: Boolean,
    val scheme: String = "",
    val host: String = "",
    val port: String = "",
    val path: String = "",
    val fragment: String = "",
    val queryParams: List<Pair<String, String>> = emptyList(),
    val error: String? = null,
  )

  fun inspectUrl(raw: String): UrlInspection {
    return runCatching {
      val uri = java.net.URI(raw.trim())
      val params = uri.rawQuery?.split("&")?.filter { it.isNotBlank() }?.map { pair ->
        val idx = pair.indexOf('=')
        if (idx < 0) URLDecoder.decode(pair, "UTF-8") to ""
        else URLDecoder.decode(pair.substring(0, idx), "UTF-8") to URLDecoder.decode(pair.substring(idx + 1), "UTF-8")
      } ?: emptyList()
      UrlInspection(
        valid = uri.scheme != null || uri.host != null,
        scheme = uri.scheme ?: "(none)",
        host = uri.host ?: "(none)",
        port = if (uri.port >= 0) uri.port.toString() else "(default)",
        path = uri.path ?: "/",
        fragment = uri.fragment ?: "(none)",
        queryParams = params,
      )
    }.getOrElse { UrlInspection(valid = false, error = it.message ?: "Invalid URL") }
  }

  data class UnicodeCharInfo(
    val symbol: String,
    val codePointHex: String,
    val decimal: Int,
    val utf8Hex: String,
    val name: String,
    val category: String,
  )

  fun inspectUnicode(text: String): List<UnicodeCharInfo> {
    val out = mutableListOf<UnicodeCharInfo>()
    var i = 0
    while (i < text.length && out.size < 200) {
      val cp = text.codePointAt(i)
      val chars = Character.charCount(cp)
      val sym = text.substring(i, i + chars)
      val utf8 = sym.toByteArray(Charsets.UTF_8).joinToString(" ") { "%02X".format(it) }
      val name = Character.getName(cp) ?: "UNKNOWN"
      val cat = when (Character.getType(cp).toByte()) {
        Character.UPPERCASE_LETTER -> "Uppercase Letter"
        Character.LOWERCASE_LETTER -> "Lowercase Letter"
        Character.DECIMAL_DIGIT_NUMBER -> "Decimal Digit"
        Character.SPACE_SEPARATOR -> "Space"
        Character.OTHER_SYMBOL -> "Symbol / Emoji"
        Character.OTHER_PUNCTUATION -> "Punctuation"
        else -> "Unicode Type ${Character.getType(cp)}"
      }
      out += UnicodeCharInfo(sym, "U+%04X".format(cp), cp, utf8, name, cat)
      i += chars
    }
    return out
  }

  fun charFrequency(text: String, ignoreWhitespace: Boolean): List<Pair<String, Int>> =
    text.filter { !ignoreWhitespace || !it.isWhitespace() }
      .groupingBy { if (it == '\n') "\\n" else if (it == ' ') "[space]" else it.toString() }
      .eachCount()
      .entries
      .sortedByDescending { it.value }
      .map { it.key to it.value }

  fun wordFrequency(text: String, ignoreStopWords: Boolean): List<Pair<String, Int>> {
    val stop = setOf("the", "a", "an", "and", "or", "but", "in", "on", "at", "to", "for", "of", "is", "are", "was", "were", "be", "it", "this", "that", "with", "as", "by")
    return Regex("[\\p{L}\\p{N}']+").findAll(text.lowercase(Locale.getDefault()))
      .map { it.value }
      .filter { !ignoreStopWords || it !in stop }
      .groupingBy { it }
      .eachCount()
      .entries
      .sortedByDescending { it.value }
      .map { it.key to it.value }
  }
}
