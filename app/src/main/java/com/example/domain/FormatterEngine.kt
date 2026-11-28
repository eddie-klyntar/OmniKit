package com.example.domain

import org.json.JSONArray
import org.json.JSONObject
import org.json.JSONTokener
import java.io.StringReader
import java.io.StringWriter
import java.security.SecureRandom
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.UUID
import javax.xml.parsers.DocumentBuilderFactory
import javax.xml.transform.OutputKeys
import javax.xml.transform.TransformerFactory
import javax.xml.transform.dom.DOMSource
import javax.xml.transform.stream.StreamResult
import org.w3c.dom.Element
import org.w3c.dom.Node
import org.xml.sax.InputSource

object FormatterEngine {
  private fun secureXmlFactory(ignoreWhitespace: Boolean = false): DocumentBuilderFactory =
    DocumentBuilderFactory.newInstance().apply {
      isIgnoringElementContentWhitespace = ignoreWhitespace
      isExpandEntityReferences = false
      runCatching { setFeature("http://apache.org/xml/features/disallow-doctype-decl", true) }
      runCatching { setFeature("http://xml.org/sax/features/external-general-entities", false) }
      runCatching { setFeature("http://xml.org/sax/features/external-parameter-entities", false) }
    }

  fun formatJson(raw: String, indentSpaces: Int = 2, minify: Boolean = false): Result<String> = runCatching {
    val trimmed = raw.trim()
    require(trimmed.isNotEmpty()) { "JSON input is empty" }
    val tokener = JSONTokener(trimmed)
    val parsed = tokener.nextValue()
    val space = if (minify) 0 else indentSpaces.coerceIn(1, 8)
    when (parsed) {
      is JSONObject -> if (minify) parsed.toString() else parsed.toString(space)
      is JSONArray -> if (minify) parsed.toString() else parsed.toString(space)
      else -> error("Root must be a JSON object {...} or array [...]")
    }
  }

  fun formatXml(raw: String, indentSpaces: Int = 2): Result<String> = runCatching {
    val trimmed = raw.trim().removePrefix("\uFEFF")
    require(trimmed.isNotEmpty()) { "XML input is empty" }
    val doc = secureXmlFactory(ignoreWhitespace = true).newDocumentBuilder().parse(InputSource(StringReader(trimmed)))
    val transformer = TransformerFactory.newInstance().newTransformer().apply {
      setOutputProperty(OutputKeys.INDENT, "yes")
      setOutputProperty("{http://xml.apache.org/xslt}indent-amount", indentSpaces.toString())
      setOutputProperty(OutputKeys.OMIT_XML_DECLARATION, "no")
    }
    val sw = StringWriter()
    transformer.transform(DOMSource(doc), StreamResult(sw))
    sw.toString().trim()
  }

  fun parseCsv(raw: String, delimiter: Char = ','): List<List<String>> {
    if (raw.isBlank()) return emptyList()
    val rows = mutableListOf<List<String>>()
    val currentRow = mutableListOf<String>()
    val field = StringBuilder()
    var inQuotes = false
    var i = 0
    while (i < raw.length) {
      val ch = raw[i]
      if (inQuotes) {
        if (ch == '"') {
          if (i + 1 < raw.length && raw[i + 1] == '"') {
            field.append('"')
            i += 2
            continue
          } else {
            inQuotes = false
          }
        } else {
          field.append(ch)
        }
      } else {
        when (ch) {
          '"' -> inQuotes = true
          delimiter -> {
            currentRow += field.toString()
            field.clear()
          }
          '\r' -> Unit
          '\n' -> {
            currentRow += field.toString()
            field.clear()
            rows += currentRow.toList()
            currentRow.clear()
          }
          else -> field.append(ch)
        }
      }
      i++
    }
    if (field.isNotEmpty() || currentRow.isNotEmpty()) {
      currentRow += field.toString()
      rows += currentRow.toList()
    }
    return rows
  }

  fun csvToJson(raw: String, delimiter: Char = ','): Result<String> = runCatching {
    val rows = parseCsv(raw, delimiter)
    require(rows.isNotEmpty()) { "CSV input is empty" }
    val headers = rows.first()
    val arr = JSONArray()
    for (r in rows.drop(1)) {
      val obj = JSONObject()
      for (c in headers.indices) {
        val key = headers[c].ifBlank { "col_$c" }
        obj.put(key, r.getOrElse(c) { "" })
      }
      arr.put(obj)
    }
    arr.toString(2)
  }

  fun xmlToJson(raw: String): Result<String> = runCatching {
    val trimmed = raw.trim().removePrefix("\uFEFF")
    require(trimmed.isNotEmpty()) { "XML input is empty" }
    val doc = secureXmlFactory().newDocumentBuilder()
      .parse(InputSource(StringReader(trimmed)))
    val root = doc.documentElement
    val out = JSONObject()
    out.put(root.nodeName, elementToJsonValue(root))
    out.toString(2)
  }

  private fun elementToJsonValue(el: Element): Any {
    val obj = JSONObject()
    val attrs = el.attributes
    for (i in 0 until attrs.length) {
      val a = attrs.item(i)
      obj.put("@${a.nodeName}", a.nodeValue)
    }
    val children = mutableListOf<Element>()
    val textBuf = StringBuilder()
    val nodes = el.childNodes
    for (i in 0 until nodes.length) {
      val n = nodes.item(i)
      when (n.nodeType) {
        Node.ELEMENT_NODE -> children += n as Element
        Node.TEXT_NODE, Node.CDATA_SECTION_NODE -> textBuf.append(n.nodeValue.orEmpty())
      }
    }
    val text = textBuf.toString().trim()
    if (children.isEmpty() && obj.length() == 0) return text
    if (text.isNotEmpty()) obj.put("#text", text)
    val grouped = children.groupBy { it.nodeName }
    for ((name, list) in grouped) {
      if (list.size == 1) {
        obj.put(name, elementToJsonValue(list.first()))
      } else {
        val arr = JSONArray()
        list.forEach { arr.put(elementToJsonValue(it)) }
        obj.put(name, arr)
      }
    }
    return obj
  }

  enum class UuidVersion(val label: String) {
    V4("Version 4 (Random)"),
    V7("Version 7 (Time-ordered)"),
    V1("Version 1 (Time + Node)"),
    NIL("Nil UUID (All Zeros)"),
  }

  private val rng = SecureRandom()

  fun generateUuid(version: UuidVersion): String = when (version) {
    UuidVersion.V4 -> UUID.randomUUID().toString()
    UuidVersion.NIL -> "00000000-0000-0000-0000-000000000000"
    UuidVersion.V7 -> {
      val ts = System.currentTimeMillis()
      val randA = rng.nextInt(1 shl 12)
      val msb = ((ts and 0xFFFFFFFFFFFFL) shl 16) or (0x7L shl 12) or randA.toLong()
      val lsbRand = rng.nextLong()
      val lsb = (lsbRand and 0x3FFFFFFFFFFFFFFFL) or Long.MIN_VALUE
      UUID(msb, lsb).toString()
    }
    UuidVersion.V1 -> {
      // RFC 4122 100-ns intervals since 1582-10-15
      val gregorianOffset = 122192928000000000L
      val ts100ns = System.currentTimeMillis() * 10000L + gregorianOffset
      val timeLow = ts100ns and 0xFFFFFFFFL
      val timeMid = (ts100ns ushr 32) and 0xFFFFL
      val timeHi = ((ts100ns ushr 48) and 0x0FFFL) or 0x1000L
      val msb = (timeLow shl 32) or (timeMid shl 16) or timeHi
      val clockSeq = (rng.nextInt(0x3FFF) or 0x8000).toLong() shl 48
      val node = (rng.nextLong() and 0xFFFFFFFFFFFFL) or 0x010000000000L
      UUID(msb, clockSeq or node).toString()
    }
  }

  data class TimestampInfo(
    val epochSeconds: Long,
    val epochMillis: Long,
    val isoUtc: String,
    val localFormatted: String,
  )

  fun fromEpoch(value: Long, isMillis: Boolean, use24HourClock: Boolean = true): TimestampInfo {
    val ms = if (isMillis) value else value * 1000L
    val inst = Instant.ofEpochMilli(ms)
    val local = inst.atZone(ZoneId.systemDefault())
    val pattern = if (use24HourClock) "yyyy-MM-dd HH:mm:ss z" else "yyyy-MM-dd hh:mm:ss a z"
    return TimestampInfo(
      epochSeconds = ms / 1000L,
      epochMillis = ms,
      isoUtc = DateTimeFormatter.ISO_INSTANT.format(inst),
      localFormatted = DateTimeFormatter.ofPattern(pattern).format(local),
    )
  }

  data class RegexMatchItem(val index: Int, val start: Int, val end: Int, val value: String, val groups: List<String>)

  fun testRegex(pattern: String, input: String, ignoreCase: Boolean, multiline: Boolean): Result<List<RegexMatchItem>> = runCatching {
    require(pattern.isNotEmpty()) { "Regex pattern cannot be empty" }
    val opts = mutableSetOf<RegexOption>()
    if (ignoreCase) opts += RegexOption.IGNORE_CASE
    if (multiline) opts += RegexOption.MULTILINE
    val regex = Regex(pattern, opts)
    regex.findAll(input).mapIndexed { idx, m ->
      RegexMatchItem(
        index = idx + 1,
        start = m.range.first,
        end = m.range.last + 1,
        value = m.value,
        groups = m.groupValues.drop(1),
      )
    }.toList()
  }
}
