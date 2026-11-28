package com.example.features

import android.content.Intent
import android.graphics.Bitmap
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.provider.DocumentsContract
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.FindInPage
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Reorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.design.LocalSemanticColors
import com.example.core.design.OmniBannerCard
import com.example.core.design.OmniBannerKind
import com.example.core.design.OmniButton
import com.example.core.design.OmniCard
import com.example.core.design.OmniCopyRow
import com.example.core.design.OmniEmptyState
import com.example.core.design.OmniLoadingCard
import com.example.core.design.OmniOutlinedButton
import com.example.core.design.OmniSectionHeader
import com.example.core.design.OmniSegmentedControl
import com.example.core.design.OmniTextStyles
import com.example.core.design.copyToClipboard
import com.example.domain.DocumentEngine
import com.example.domain.DocumentRecord
import com.example.domain.PdfMetadataInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.roundToInt

@Composable
fun DuplicateDocumentFinderScreen() {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val sem = LocalSemanticColors.current

  var records by remember { mutableStateOf<List<DocumentRecord>>(emptyList()) }
  var similarityThreshold by remember { mutableFloatStateOf(80f) }
  var isScanning by remember { mutableStateOf(false) }
  var inspectDoc by remember { mutableStateOf<DocumentRecord?>(null) }
  var statusMsg by remember { mutableStateOf<String?>(null) }

  val multiDocPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenMultipleDocuments()) { uris ->
    if (uris.isNotEmpty()) {
      isScanning = true
      statusMsg = null
      scope.launch {
        val loaded = withContext(Dispatchers.IO) {
          uris.map { DocumentEngine.inspectDocumentUri(context.contentResolver, it) }
        }
        records = loaded
        isScanning = false
      }
    }
  }

  val folderPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { treeUri ->
    if (treeUri != null) {
      isScanning = true
      statusMsg = null
      scope.launch {
        val loaded = withContext(Dispatchers.IO) {
          val docId = DocumentsContract.getTreeDocumentId(treeUri)
          val childrenUri = DocumentsContract.buildChildDocumentsUriUsingTree(treeUri, docId)
          val fileUris = mutableListOf<Uri>()
          context.contentResolver.query(
            childrenUri,
            arrayOf(DocumentsContract.Document.COLUMN_DOCUMENT_ID, DocumentsContract.Document.COLUMN_MIME_TYPE),
            null, null, null,
          )?.use { c ->
            while (c.moveToNext()) {
              val id = c.getString(0)
              val mime = c.getString(1) ?: ""
              if (mime != DocumentsContract.Document.MIME_TYPE_DIR) {
                fileUris += DocumentsContract.buildDocumentUriUsingTree(treeUri, id)
              }
            }
          }
          fileUris.map { DocumentEngine.inspectDocumentUri(context.contentResolver, it) }
        }
        records = loaded
        isScanning = false
      }
    }
  }

  val groups = remember(records, similarityThreshold) {
    DocumentEngine.findWholeDocumentDuplicates(records, similarityThreshold.roundToInt())
  }

  val reportExporter = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/plain")) { outUri ->
    if (outUri != null) {
      scope.launch(Dispatchers.IO) {
        val report = buildString {
          appendLine("OmniKit Whole-Document Duplicate Report")
          appendLine("Scanned: ${records.size} files | Threshold: ${similarityThreshold.roundToInt()}%")
          appendLine()
          groups.forEachIndexed { idx, g ->
            appendLine("Group ${idx + 1}: ${g.kind.label} (${g.similarityPercent}%)")
            g.documents.forEach { d -> appendLine("  - ${d.name} (${d.format}, ${d.sizeBytes} bytes)") }
          }
        }
        context.contentResolver.openOutputStream(outUri)?.use { it.write(report.toByteArray()) }
      }
      statusMsg = "Duplicate report exported."
    }
  }

  Column(
    modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    OmniCard {
      OmniSectionHeader("Whole-Document Duplicate Finder", "Compares entire PDF, TXT, DOCX & DOC files locally")
      Spacer(Modifier.height(8.dp))
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OmniButton(onClick = {
          multiDocPicker.launch(arrayOf("application/pdf", "text/plain", "application/vnd.openxmlformats-officedocument.wordprocessingml.document", "application/msword", "*/*"))
        }, modifier = Modifier.weight(1f)) {
          Text("Pick Files")
        }
        OmniOutlinedButton(onClick = { folderPicker.launch(null) }, modifier = Modifier.weight(1f)) {
          Icon(Icons.Default.FolderOpen, contentDescription = null)
          Spacer(Modifier.width(4.dp))
          Text("Pick Folder")
        }
      }
      Spacer(Modifier.height(10.dp))
      Text("Near-duplicate whole-document similarity: ${similarityThreshold.roundToInt()}%")
      Slider(value = similarityThreshold, onValueChange = { similarityThreshold = it }, valueRange = 55f..99f)
      if (records.isNotEmpty()) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          OmniOutlinedButton(onClick = { reportExporter.launch("omnikit_duplicate_report.txt") }) {
            Text("Export Report")
          }
          TextButton(onClick = { records = emptyList() }) { Text("Clear") }
        }
      }
      statusMsg?.let { Text(it, color = sem.success, style = MaterialTheme.typography.bodySmall) }
    }

    if (isScanning) {
      OmniLoadingCard("Hashing & extracting text from documents…")
    }

    if (records.isEmpty() && !isScanning) {
      OmniEmptyState(
        icon = Icons.Default.FindInPage,
        title = "Find Exact & Near-Duplicate Documents",
        subtitle = "Pick files or a folder above to compute SHA-256 digests and normalized text similarity offline.",
        actionLabel = "Pick Documents",
        onAction = {
          multiDocPicker.launch(arrayOf("application/pdf", "text/plain", "application/vnd.openxmlformats-officedocument.wordprocessingml.document", "application/msword", "*/*"))
        },
      )
    } else if (records.isNotEmpty() && !isScanning) {
      OmniCard {
        Text(
          "Scanned ${records.size} documents • ${groups.size} duplicate group(s) found",
          style = OmniTextStyles.tabularTitle(MaterialTheme.typography.titleMedium),
        )
      }
      if (groups.isEmpty()) {
        OmniBannerCard(
          title = "No Duplicates Detected",
          message = "All scanned documents are below the ${similarityThreshold.roundToInt()}% similarity threshold.",
          kind = OmniBannerKind.SUCCESS,
        )
      }
      groups.forEachIndexed { idx, g ->
        OmniCard {
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Group ${idx + 1}: ${g.kind.label}", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            Text("${g.similarityPercent}% match", style = OmniTextStyles.tabularBody(MaterialTheme.typography.labelLarge), fontWeight = FontWeight.Bold, color = sem.warning)
          }
          Spacer(Modifier.height(6.dp))
          LinearProgressIndicator(
            progress = { (g.similarityPercent / 100f).coerceIn(0f, 1f) },
            color = if (g.similarityPercent >= 99) MaterialTheme.colorScheme.error else sem.warning,
            modifier = Modifier.fillMaxWidth().height(7.dp).clip(MaterialTheme.shapes.small),
          )
          Spacer(Modifier.height(8.dp))
          g.documents.forEach { doc ->
            Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
              Column(modifier = Modifier.weight(1f)) {
                Text(doc.name, fontWeight = FontWeight.SemiBold)
                Text("${doc.format} • ${doc.sizeBytes} bytes • SHA256 ${doc.fileSha256.take(10)}…", style = OmniTextStyles.monoCode(MaterialTheme.typography.bodySmall), color = MaterialTheme.colorScheme.onSurfaceVariant)
              }
              TextButton(onClick = { inspectDoc = doc }) { Text("Inspect") }
              TextButton(onClick = {
                runCatching {
                  context.startActivity(Intent(Intent.ACTION_VIEW).setData(Uri.parse(doc.uriString)).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION))
                }
              }) { Text("Open") }
              IconButton(onClick = {
                val deleted = runCatching {
                  DocumentsContract.deleteDocument(context.contentResolver, Uri.parse(doc.uriString))
                }.getOrDefault(false)
                if (deleted) {
                  records = records.filterNot { it.uriString == doc.uriString }
                  statusMsg = "Deleted ${doc.name}"
                } else {
                  statusMsg = "Provider requires manual deletion in Android Files for ${doc.name}."
                }
              }) {
                Icon(Icons.Default.Delete, contentDescription = "Remove document")
              }
            }
          }
        }
      }

      val unreadable = records.filter { !it.readable }
      if (unreadable.isNotEmpty()) {
        OmniBannerCard(
          title = "Unsupported / Unreadable Files (${unreadable.size})",
          message = unreadable.joinToString("\n") { "• ${it.name} (${it.format}): ${it.errorNote}" },
          kind = OmniBannerKind.WARNING,
        )
      }
    }
  }

  inspectDoc?.let { doc ->
    AlertDialog(
      onDismissRequest = { inspectDoc = null },
      title = { Text(doc.name) },
      text = {
        Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
          Text("Format: ${doc.format} (${doc.sizeBytes} bytes)", fontWeight = FontWeight.SemiBold)
          Text("File SHA-256: ${doc.fileSha256}", style = MaterialTheme.typography.bodySmall)
          Spacer(Modifier.height(8.dp))
          Text("Extracted Normalized Text Preview:", fontWeight = FontWeight.SemiBold)
          Text(doc.normalizedText.take(800).ifBlank { "(empty)" }, style = MaterialTheme.typography.bodySmall)
        }
      },
      confirmButton = {
        TextButton(onClick = {
          copyToClipboard(context, "Document Text", doc.normalizedText)
          inspectDoc = null
        }) { Text("Copy Text") }
      },
      dismissButton = { TextButton(onClick = { inspectDoc = null }) { Text("Close") } },
    )
  }
}

@Composable
fun PdfInfoViewerScreen() {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  var info by remember { mutableStateOf<PdfMetadataInfo?>(null) }
  var isLoading by remember { mutableStateOf(false) }
  var error by remember { mutableStateOf<String?>(null) }

  val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
    if (uri != null) {
      isLoading = true
      scope.launch(Dispatchers.IO) {
        var name = "document.pdf"
        context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
          if (c.moveToFirst()) name = c.getString(0) ?: name
        }
        val res = DocumentEngine.readPdfMetadata(context.contentResolver, uri, name)
        withContext(Dispatchers.Main) {
          isLoading = false
          res.onSuccess { info = it; error = null }.onFailure { error = it.message }
        }
      }
    }
  }

  Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
    if (info == null && !isLoading && error == null) {
      OmniEmptyState(
        icon = Icons.Default.Description,
        title = "Inspect PDF Metadata",
        subtitle = "Open any local PDF file to view page count, page size, PDF version, encryption flag, and author/producer fields.",
        actionLabel = "Select PDF File",
        onAction = { picker.launch(arrayOf("application/pdf")) },
      )
    } else {
      OmniCard {
        OmniOutlinedButton(onClick = { picker.launch(arrayOf("application/pdf")) }, modifier = Modifier.fillMaxWidth()) {
          Text("Select Another PDF File")
        }
      }
      if (isLoading) OmniLoadingCard("Reading PDF document structure…")
      error?.let {
        OmniBannerCard(title = "Could Not Read PDF", message = it, kind = OmniBannerKind.ERROR)
      }
      info?.let { p ->
        OmniCard {
          OmniCopyRow("File Name", p.fileName)
          Spacer(Modifier.height(6.dp))
          OmniCopyRow("Page Count", p.pageCount.toString(), isMonospace = true)
          Spacer(Modifier.height(6.dp))
          OmniCopyRow("First Page Size", p.firstPageSizePoints, isMonospace = true)
          Spacer(Modifier.height(6.dp))
          OmniCopyRow("PDF Version", p.pdfVersion, isMonospace = true)
          Spacer(Modifier.height(6.dp))
          OmniCopyRow("Encrypted", if (p.isEncrypted) "Yes" else "No")
          Spacer(Modifier.height(6.dp))
          OmniCopyRow("Title", p.title)
          Spacer(Modifier.height(6.dp))
          OmniCopyRow("Author", p.author)
          Spacer(Modifier.height(6.dp))
          OmniCopyRow("Creator", p.creator)
          Spacer(Modifier.height(6.dp))
          OmniCopyRow("Producer", p.producer)
          Spacer(Modifier.height(6.dp))
          OmniCopyRow("Created", p.createdDate, isMonospace = true)
          Spacer(Modifier.height(6.dp))
          OmniCopyRow("Modified", p.modifiedDate, isMonospace = true)
        }
      }
    }
  }
}

@Composable
fun PdfPageReorderScreen() {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  var sourceUri by remember { mutableStateOf<Uri?>(null) }
  var pageItems by remember { mutableStateOf<List<Pair<Int, Bitmap?>>>(emptyList()) }
  var selectedSet by remember { mutableStateOf<Set<Int>>(emptySet()) }
  var isLoading by remember { mutableStateOf(false) }
  var status by remember { mutableStateOf<Pair<String, Boolean>?>(null) }

  val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
    if (uri != null) {
      sourceUri = uri
      status = null
      isLoading = true
      scope.launch(Dispatchers.IO) {
        val rendered = runCatching {
          context.contentResolver.openFileDescriptor(uri, "r")?.use { pfd ->
            PdfRenderer(pfd).use { renderer ->
              (0 until renderer.pageCount).map { idx ->
                val bmp = if (idx < 20) {
                  renderer.openPage(idx).use { page ->
                    Bitmap.createBitmap(120, (120f * page.height / page.width).roundToInt().coerceAtLeast(80), Bitmap.Config.ARGB_8888).also {
                      page.render(it, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                    }
                  }
                } else null
                idx to bmp
              }
            }
          } ?: emptyList()
        }.getOrElse { emptyList() }
        withContext(Dispatchers.Main) {
          pageItems = rendered
          selectedSet = rendered.map { it.first }.toSet()
          isLoading = false
        }
      }
    }
  }

  val saver = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/pdf")) { outUri ->
    val src = sourceUri ?: return@rememberLauncherForActivityResult
    if (outUri != null) {
      val order = pageItems.map { it.first }.filter { it in selectedSet }
      isLoading = true
      scope.launch(Dispatchers.IO) {
        val res = context.contentResolver.openOutputStream(outUri)?.use { out ->
          DocumentEngine.extractReorderPdfPages(context.contentResolver, src, order, out)
        }
        withContext(Dispatchers.Main) {
          isLoading = false
          status = if (res?.isSuccess == true) ("Saved reordered PDF with ${order.size} pages." to true)
          else ("Failed: ${res?.exceptionOrNull()?.message}" to false)
        }
      }
    }
  }

  Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
    if (pageItems.isEmpty() && !isLoading) {
      OmniEmptyState(
        icon = Icons.Default.Reorder,
        title = "Reorder & Extract PDF Pages",
        subtitle = "Pick a PDF file to preview thumbnails, toggle pages in/out, move pages up or down, and save a new PDF.",
        actionLabel = "Choose PDF",
        onAction = { picker.launch(arrayOf("application/pdf")) },
      )
    } else {
      if (isLoading) OmniLoadingCard("Rendering PDF pages…")
      OmniCard {
        OmniOutlinedButton(onClick = { picker.launch(arrayOf("application/pdf")) }, modifier = Modifier.fillMaxWidth()) {
          Text("Choose Another PDF")
        }
        if (pageItems.isNotEmpty()) {
          Spacer(Modifier.height(8.dp))
          OmniButton(onClick = { saver.launch("reordered_pages.pdf") }, modifier = Modifier.fillMaxWidth()) {
            Text("Save Selected (${selectedSet.size}) Pages as New PDF")
          }
        }
      }
      status?.let { (msg, ok) ->
        OmniBannerCard(title = if (ok) "PDF Saved" else "Export Failed", message = msg, kind = if (ok) OmniBannerKind.SUCCESS else OmniBannerKind.ERROR)
      }
    }

    pageItems.forEachIndexed { listIdx, (origIdx, thumb) ->
      OmniCard(padding = 10.dp) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          Checkbox(checked = origIdx in selectedSet, onCheckedChange = { ck ->
            selectedSet = if (ck) selectedSet + origIdx else selectedSet - origIdx
          })
          thumb?.let {
            Image(bitmap = it.asImageBitmap(), contentDescription = "Page ${origIdx + 1}", modifier = Modifier.size(48.dp, 64.dp))
          }
          Text("Page ${origIdx + 1}", modifier = Modifier.weight(1f), fontWeight = FontWeight.SemiBold)
          IconButton(enabled = listIdx > 0, onClick = {
            val m = pageItems.toMutableList()
            val item = m.removeAt(listIdx)
            m.add(listIdx - 1, item)
            pageItems = m
          }) { Icon(Icons.Default.ArrowUpward, contentDescription = "Move Up") }
          IconButton(enabled = listIdx < pageItems.lastIndex, onClick = {
            val m = pageItems.toMutableList()
            val item = m.removeAt(listIdx)
            m.add(listIdx + 1, item)
            pageItems = m
          }) { Icon(Icons.Default.ArrowDownward, contentDescription = "Move Down") }
        }
      }
    }
  }
}

@Composable
fun PdfMergeSplitScreen() {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  var isMergeMode by remember { mutableStateOf(true) }
  var mergeUris by remember { mutableStateOf<List<Pair<Uri, String>>>(emptyList()) }
  var splitUri by remember { mutableStateOf<Uri?>(null) }
  var splitTotalPages by remember { mutableIntStateOf(0) }
  var splitRangeSpec by remember { mutableStateOf("1-2") }
  var status by remember { mutableStateOf<String?>(null) }

  val mergePicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenMultipleDocuments()) { uris ->
    if (uris.isNotEmpty()) {
      mergeUris = uris.map { u ->
        var name = "file.pdf"
        context.contentResolver.query(u, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
          if (c.moveToFirst()) name = c.getString(0) ?: name
        }
        u to name
      }
    }
  }

  val splitPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
    if (uri != null) {
      splitUri = uri
      scope.launch(Dispatchers.IO) {
        val info = DocumentEngine.readPdfMetadata(context.contentResolver, uri, "split.pdf").getOrNull()
        withContext(Dispatchers.Main) {
          splitTotalPages = info?.pageCount ?: 0
          if (splitTotalPages > 0) splitRangeSpec = "1-$splitTotalPages"
        }
      }
    }
  }

  val mergeSaver = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/pdf")) { outUri ->
    if (outUri != null) {
      scope.launch(Dispatchers.IO) {
        val res = context.contentResolver.openOutputStream(outUri)?.use { out ->
          DocumentEngine.mergePdfs(context.contentResolver, mergeUris.map { it.first }, out)
        }
        withContext(Dispatchers.Main) {
          status = if (res?.isSuccess == true) "Merged ${mergeUris.size} PDFs successfully." else "Merge failed: ${res?.exceptionOrNull()?.message}"
        }
      }
    }
  }

  val splitSaver = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/pdf")) { outUri ->
    val src = splitUri ?: return@rememberLauncherForActivityResult
    if (outUri != null) {
      val pagesRes = DocumentEngine.parsePageRange(splitRangeSpec, splitTotalPages)
      if (pagesRes.isFailure) {
        status = pagesRes.exceptionOrNull()?.message
        return@rememberLauncherForActivityResult
      }
      scope.launch(Dispatchers.IO) {
        val res = context.contentResolver.openOutputStream(outUri)?.use { out ->
          DocumentEngine.extractReorderPdfPages(context.contentResolver, src, pagesRes.getOrThrow(), out)
        }
        withContext(Dispatchers.Main) {
          status = if (res?.isSuccess == true) "Extracted pages ($splitRangeSpec) to new PDF." else "Split failed: ${res?.exceptionOrNull()?.message}"
        }
      }
    }
  }

  Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
    OmniSegmentedControl(
      options = listOf(true, false),
      selected = isMergeMode,
      onSelect = { isMergeMode = it },
      labelFor = { if (it) "Merge PDFs" else "Split PDF" },
    )

    OmniCard {
      if (isMergeMode) {
        OmniButton(onClick = { mergePicker.launch(arrayOf("application/pdf")) }, modifier = Modifier.fillMaxWidth()) {
          Text("Select Multiple PDFs")
        }
        Spacer(Modifier.height(8.dp))
        mergeUris.forEachIndexed { idx, (_, name) -> Text("${idx + 1}. $name") }
        if (mergeUris.size >= 2) {
          Spacer(Modifier.height(8.dp))
          OmniOutlinedButton(onClick = { mergeSaver.launch("merged.pdf") }, modifier = Modifier.fillMaxWidth()) {
            Text("Merge & Save PDF")
          }
        }
      } else {
        OmniButton(onClick = { splitPicker.launch(arrayOf("application/pdf")) }, modifier = Modifier.fillMaxWidth()) {
          Text("Select PDF to Split")
        }
        if (splitTotalPages > 0) {
          Spacer(Modifier.height(8.dp))
          Text("Total pages: $splitTotalPages", style = OmniTextStyles.tabularBody(MaterialTheme.typography.bodyMedium))
          OutlinedTextField(value = splitRangeSpec, onValueChange = { splitRangeSpec = it }, label = { Text("Page ranges (e.g., 1-3, 5)") }, modifier = Modifier.fillMaxWidth())
          Spacer(Modifier.height(8.dp))
          OmniOutlinedButton(onClick = { splitSaver.launch("split_output.pdf") }, modifier = Modifier.fillMaxWidth()) {
            Text("Split & Save PDF")
          }
        }
      }
    }
    status?.let {
      OmniBannerCard(
        title = "PDF Operation",
        message = it,
        kind = if (it.contains("fail", ignoreCase = true) || it.contains("invalid", ignoreCase = true)) OmniBannerKind.ERROR else OmniBannerKind.SUCCESS,
      )
    }
  }
}
