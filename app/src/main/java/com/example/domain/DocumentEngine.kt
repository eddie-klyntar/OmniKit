package com.example.domain

import android.content.ContentResolver
import android.net.Uri
import android.provider.OpenableColumns
import com.tom_roush.pdfbox.multipdf.PDFMergerUtility
import com.tom_roush.pdfbox.multipdf.Splitter
import com.tom_roush.pdfbox.pdmodel.PDDocument
import com.tom_roush.pdfbox.pdmodel.PDPage
import com.tom_roush.pdfbox.text.PDFTextStripper
import org.xmlpull.v1.XmlPullParser
import org.xmlpull.v1.XmlPullParserFactory
import java.io.ByteArrayInputStream
import java.io.OutputStream
import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.zip.ZipInputStream
import kotlin.math.roundToInt

data class DocumentRecord(
  val uriString: String,
  val name: String,
  val sizeBytes: Long,
  val format: String,
  val fileSha256: String,
  val normalizedText: String,
  val textSha256: String,
  val shingles: Set<Int>,
  val readable: Boolean,
  val errorNote: String? = null,
)

enum class DuplicateMatchKind(val label: String) {
  EXACT_BINARY("Exact File Duplicate (100%)"),
  IDENTICAL_CONTENT("Identical Extracted Text (Different Container)"),
  NEAR_DUPLICATE("Near-Identical Document"),
}

data class DuplicateGroup(
  val kind: DuplicateMatchKind,
  val similarityPercent: Int,
  val documents: List<DocumentRecord>,
)

data class PdfMetadataInfo(
  val fileName: String,
  val pageCount: Int,
  val pdfVersion: String,
  val isEncrypted: Boolean,
  val title: String,
  val author: String,
  val subject: String,
  val creator: String,
  val producer: String,
  val createdDate: String,
  val modifiedDate: String,
  val firstPageSizePoints: String,
)

object DocumentEngine {
  fun normalizeDocumentText(raw: String): String =
    raw.lowercase(Locale.US)
      .replace(Regex("[\\p{Punct}\\s]+"), " ")
      .trim()

  fun wordShingles(normalizedText: String, k: Int = 5): Set<Int> {
    if (normalizedText.isBlank()) return emptySet()
    val words = normalizedText.split(' ').filter { it.isNotEmpty() }
    if (words.size < k) return setOf(normalizedText.hashCode())
    val set = HashSet<Int>(words.size)
    for (i in 0..(words.size - k)) {
      val sb = StringBuilder()
      for (j in 0 until k) {
        if (j > 0) sb.append(' ')
        sb.append(words[i + j])
      }
      set += sb.toString().hashCode()
    }
    return set
  }

  fun jaccardSimilarity(a: Set<Int>, b: Set<Int>): Double {
    if (a.isEmpty() && b.isEmpty()) return 1.0
    if (a.isEmpty() || b.isEmpty()) return 0.0
    val inter = a.count { it in b }
    val union = a.size + b.size - inter
    return if (union == 0) 0.0 else inter.toDouble() / union.toDouble()
  }

  fun findWholeDocumentDuplicates(
    records: List<DocumentRecord>,
    similarityThresholdPercent: Int = 80,
  ): List<DuplicateGroup> {
    val readable = records.filter { it.readable }
    val groups = mutableListOf<DuplicateGroup>()
    val assignedExact = HashSet<String>()

    // 1. Exact binary file duplicates
    readable.groupBy { it.fileSha256 }.values.filter { it.size > 1 }.forEach { grp ->
      groups += DuplicateGroup(DuplicateMatchKind.EXACT_BINARY, 100, grp)
      grp.forEach { assignedExact += it.uriString }
    }

    // 2. Identical normalized extracted text across different files/containers
    val nonExact = readable.filter { it.normalizedText.isNotBlank() }
    nonExact.groupBy { it.textSha256 }.values.filter { grp ->
      grp.size > 1 && grp.map { it.fileSha256 }.distinct().size > 1
    }.forEach { grp ->
      groups += DuplicateGroup(DuplicateMatchKind.IDENTICAL_CONTENT, 100, grp)
    }

    // 3. Near-identical whole documents above threshold (excluding pairs already 100% identical)
    val threshold = similarityThresholdPercent.coerceIn(50, 99) / 100.0
    val visited = HashSet<String>()
    for (i in nonExact.indices) {
      val a = nonExact[i]
      if (a.uriString in visited) continue
      val cluster = mutableListOf(a)
      var minSim = 1.0
      for (j in i + 1 until nonExact.size) {
        val b = nonExact[j]
        if (a.fileSha256 == b.fileSha256 || a.textSha256 == b.textSha256) continue
        val sim = jaccardSimilarity(a.shingles, b.shingles)
        if (sim >= threshold) {
          cluster += b
          if (sim < minSim) minSim = sim
          visited += b.uriString
        }
      }
      if (cluster.size > 1) {
        visited += a.uriString
        groups += DuplicateGroup(
          kind = DuplicateMatchKind.NEAR_DUPLICATE,
          similarityPercent = (minSim * 100.0).roundToInt(),
          documents = cluster,
        )
      }
    }
    return groups
  }

  fun inspectDocumentUri(resolver: ContentResolver, uri: Uri): DocumentRecord {
    var name = "Unknown Document"
    var size = 0L
    resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE), null, null, null)?.use { c ->
      if (c.moveToFirst()) {
        val nameIdx = c.getColumnIndex(OpenableColumns.DISPLAY_NAME)
        val sizeIdx = c.getColumnIndex(OpenableColumns.SIZE)
        if (nameIdx >= 0) name = c.getString(nameIdx) ?: name
        if (sizeIdx >= 0) size = c.getLong(sizeIdx)
      }
    }
    val ext = name.substringAfterLast('.', "").lowercase(Locale.US)
    val bytes = resolver.openInputStream(uri)?.use { it.readBytes() }
      ?: return DocumentRecord(uri.toString(), name, size, ext.uppercase(), "", "", "", emptySet(), false, "Unable to read file stream")

    if (size == 0L) size = bytes.size.toLong()
    val fileHash = sha256Hex(bytes)

    return runCatching {
      val extracted = when (ext) {
        "txt", "md", "csv", "log", "json", "xml" -> bytes.toString(Charsets.UTF_8)
        "pdf" -> extractPdfText(bytes)
        "docx" -> extractDocxText(bytes)
        "doc" -> extractLegacyDocText(bytes)
        else -> error("Unsupported document format '.$ext'")
      }
      val norm = normalizeDocumentText(extracted)
      val textHash = sha256Hex(norm.toByteArray(Charsets.UTF_8))
      val shingles = wordShingles(norm)
      DocumentRecord(
        uriString = uri.toString(),
        name = name,
        sizeBytes = size,
        format = ext.uppercase().ifEmpty { "FILE" },
        fileSha256 = fileHash,
        normalizedText = norm,
        textSha256 = textHash,
        shingles = shingles,
        readable = true,
      )
    }.getOrElse { err ->
      DocumentRecord(
        uriString = uri.toString(),
        name = name,
        sizeBytes = size,
        format = ext.uppercase().ifEmpty { "UNKNOWN" },
        fileSha256 = fileHash,
        normalizedText = "",
        textSha256 = "",
        shingles = emptySet(),
        readable = false,
        errorNote = err.message ?: "Could not parse document",
      )
    }
  }

  private fun sha256Hex(bytes: ByteArray): String =
    MessageDigest.getInstance("SHA-256").digest(bytes).joinToString("") { "%02x".format(it) }

  private fun extractPdfText(bytes: ByteArray): String =
    PDDocument.load(ByteArrayInputStream(bytes)).use { doc ->
      if (doc.isEncrypted) error("Encrypted PDF cannot be extracted without password")
      PDFTextStripper().getText(doc)
    }

  fun extractDocxText(bytes: ByteArray): String {
    val sb = StringBuilder()
    ZipInputStream(ByteArrayInputStream(bytes)).use { zis ->
      var entry = zis.nextEntry
      while (entry != null) {
        if (entry.name == "word/document.xml") {
          val xmlBytes = zis.readBytes()
          val factory = XmlPullParserFactory.newInstance()
          val parser = factory.newPullParser()
          parser.setInput(ByteArrayInputStream(xmlBytes), "UTF-8")
          var event = parser.eventType
          while (event != XmlPullParser.END_DOCUMENT) {
            if (event == XmlPullParser.START_TAG && parser.name?.endsWith("t") == true) {
              sb.append(parser.nextText()).append(' ')
            } else if (event == XmlPullParser.END_TAG && parser.name?.endsWith("p") == true) {
              sb.append('\n')
            }
            event = parser.next()
          }
          break
        }
        entry = zis.nextEntry
      }
    }
    val res = sb.toString().trim()
    require(res.isNotEmpty()) { "DOCX contains no extractable word/document.xml text" }
    return res
  }

  private fun extractLegacyDocText(bytes: ByteArray): String {
    // Best-effort text run extraction from OLE2 .doc binary streams
    val asciiRuns = Regex("[\\p{Print}\\s]{12,}").findAll(bytes.toString(Charsets.ISO_8859_1))
      .map { it.value.trim() }
      .filter { it.any(Char::isLetter) }
      .joinToString(" ")
    require(asciiRuns.length > 20) { "Legacy binary .doc could not be reliably decoded on-device; save as .docx or .pdf" }
    return asciiRuns
  }

  // ---- PDF Info, Merge, Split, Extract/Reorder ----
  fun readPdfMetadata(resolver: ContentResolver, uri: Uri, fileName: String): Result<PdfMetadataInfo> = runCatching {
    resolver.openInputStream(uri)?.use { stream ->
      PDDocument.load(stream).use { doc ->
        val info = doc.documentInformation
        val df = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
        val firstSize = if (doc.numberOfPages > 0) {
          val box = doc.getPage(0).mediaBox
          "${box.width.roundToInt()} × ${box.height.roundToInt()} pt"
        } else "N/A"
        PdfMetadataInfo(
          fileName = fileName,
          pageCount = doc.numberOfPages,
          pdfVersion = doc.version.toString(),
          isEncrypted = doc.isEncrypted,
          title = info.title ?: "Unavailable",
          author = info.author ?: "Unavailable",
          subject = info.subject ?: "Unavailable",
          creator = info.creator ?: "Unavailable",
          producer = info.producer ?: "Unavailable",
          createdDate = info.creationDate?.let { df.format(it.time) } ?: "Unavailable",
          modifiedDate = info.modificationDate?.let { df.format(it.time) } ?: "Unavailable",
          firstPageSizePoints = firstSize,
        )
      }
    } ?: error("Cannot open PDF")
  }

  fun mergePdfs(resolver: ContentResolver, uris: List<Uri>, outStream: OutputStream): Result<Unit> = runCatching {
    require(uris.size >= 2) { "Select at least 2 PDF files to merge" }
    val merger = PDFMergerUtility()
    val streams = uris.mapNotNull { resolver.openInputStream(it) }
    try {
      streams.forEach { merger.addSource(it) }
      merger.destinationStream = outStream
      merger.mergeDocuments(null)
    } finally {
      streams.forEach { runCatching { it.close() } }
    }
  }

  fun extractReorderPdfPages(
    resolver: ContentResolver,
    uri: Uri,
    zeroBasedPageOrder: List<Int>,
    outStream: OutputStream,
  ): Result<Unit> = runCatching {
    require(zeroBasedPageOrder.isNotEmpty()) { "Select at least one page" }
    resolver.openInputStream(uri)?.use { stream ->
      PDDocument.load(stream).use { src ->
        PDDocument().use { dst ->
          for (idx in zeroBasedPageOrder) {
            require(idx in 0 until src.numberOfPages) { "Page ${idx + 1} out of range" }
            val page: PDPage = src.getPage(idx)
            dst.importPage(page)
          }
          dst.save(outStream)
        }
      }
    } ?: error("Cannot open source PDF")
  }

  fun parsePageRange(rangeSpec: String, totalPages: Int): Result<List<Int>> = runCatching {
    val pages = mutableListOf<Int>()
    for (part in rangeSpec.split(',')) {
      val t = part.trim()
      if (t.isEmpty()) continue
      if ('-' in t) {
        val bounds = t.split('-')
        require(bounds.size == 2) { "Invalid range '$t'" }
        val start = bounds[0].trim().toInt()
        val end = bounds[1].trim().toInt()
        require(start in 1..totalPages && end in 1..totalPages && start <= end) {
          "Range '$t' outside 1..$totalPages"
        }
        for (p in start..end) pages += (p - 1)
      } else {
        val p = t.toInt()
        require(p in 1..totalPages) { "Page $p outside 1..$totalPages" }
        pages += (p - 1)
      }
    }
    require(pages.isNotEmpty()) { "No valid pages specified" }
    pages
  }
}
