package com.example.features

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material.icons.filled.Workspaces
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.catalog.ToolRegistry
import com.example.core.design.ColorThemeRegistry
import com.example.core.design.DensityMode
import com.example.core.design.InterfaceStyleRegistry
import com.example.core.design.OmniBannerCard
import com.example.core.design.OmniBannerKind
import com.example.core.design.OmniButton
import com.example.core.design.OmniCard
import com.example.core.design.OmniFontCatalog
import com.example.core.design.OmniIconFrame
import com.example.core.design.OmniOutlinedButton
import com.example.core.design.OmniSectionHeader
import com.example.core.design.ThemeMode
import com.example.core.personalization.BuiltInDashboardPresets
import com.example.core.personalization.DashboardLayoutMode
import com.example.core.personalization.ExportScope
import com.example.core.personalization.IconResolver
import com.example.core.personalization.MotionPresetMode
import com.example.core.personalization.NavPresentation
import com.example.core.personalization.ScopedResetType
import com.example.core.personalization.ThemeEngine
import com.example.core.personalization.WorkspaceConfig

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkspaceQuickSwitcherSheet(
  vm: MainViewModel,
  onDismiss: () -> Unit,
  onOpenWorkspaceManager: () -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  val personalization by vm.personalization.collectAsStateWithLifecycle()

  ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp)
        .padding(bottom = 28.dp)
        .testTag("workspace_switcher_sheet"),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Column {
          Text("Switch Workspace", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
          Text("Each workspace keeps its own tool focus & optional styling", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        TextButton(onClick = {
          onDismiss()
          onOpenWorkspaceManager()
        }) { Text("Manage") }
      }

      personalization.workspaces.forEach { ws ->
        val active = ws.id == personalization.activeWorkspaceId
        val accent = ThemeEngine.safeColor(ws.accentHex, MaterialTheme.colorScheme.primary)
        OmniCard(
          onClick = {
            vm.pc.switchWorkspace(ws.id)
            onDismiss()
          },
          accentColor = accent,
          padding = 12.dp,
          modifier = Modifier.testTag("ws_switch_${ws.id}"),
        ) {
          Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            OmniIconFrame(
              icon = IconResolver.resolveByKey(ws.iconKey, personalization.icons.family),
              contentDescription = ws.name,
              tint = accent,
              iconKey = ws.iconKey,
              size = 38.dp,
            )
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
              Text(ws.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
              Text(ws.description, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (active) {
              Icon(Icons.Default.CheckCircle, contentDescription = "Active workspace", tint = accent)
            }
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WorkspaceManagerScreen(vm: MainViewModel) {
  val context = LocalContext.current
  val personalization by vm.personalization.collectAsStateWithLifecycle()
  var editingWs by remember { mutableStateOf<WorkspaceConfig?>(null) }
  var exportTargetWsId by remember { mutableStateOf<String?>(null) }

  val exportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
    if (uri != null) {
      runCatching {
        context.contentResolver.openOutputStream(uri)?.use { out ->
          out.write(vm.pc.buildExportJson(ExportScope.WORKSPACE_ONLY, exportTargetWsId).toByteArray(Charsets.UTF_8))
        }
        vm.pc.postMessage("Workspace exported to JSON")
      }
    }
  }

  val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
    if (uri != null) {
      runCatching {
        context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
      }.getOrNull()?.let { vm.pc.importFromJson(it) }
    }
  }

  LazyColumn(
    modifier = Modifier
      .fillMaxSize()
      .testTag("workspace_manager_screen"),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    item {
      OmniCard(accentColor = MaterialTheme.colorScheme.primary) {
        OmniSectionHeader("Workspace Profiles", "${personalization.workspaces.size} workspaces • Active: ${personalization.activeWorkspace?.name ?: "Default"}")
        Spacer(Modifier.height(8.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          OmniButton(
            onClick = {
              val created = WorkspaceConfig(
                id = "ws_custom_${System.currentTimeMillis()}",
                name = "Custom Space",
                description = "Custom focused workspace",
                iconKey = "workspaces",
                toolIds = listOf("standard_calculator", "unit_converter", "word_counter"),
                isBuiltIn = false,
              )
              vm.pc.saveWorkspace(created)
              editingWs = created
            },
            modifier = Modifier.weight(1f).testTag("ws_create_btn"),
          ) {
            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(4.dp))
            Text("Create Workspace")
          }
          OmniOutlinedButton(
            onClick = { importLauncher.launch(arrayOf("application/json", "*/*")) },
            modifier = Modifier.weight(1f),
          ) {
            Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(4.dp))
            Text("Import JSON")
          }
        }
      }
    }

    items(personalization.workspaces, key = { it.id }) { ws ->
      val active = ws.id == personalization.activeWorkspaceId
      val accent = ThemeEngine.safeColor(ws.accentHex, MaterialTheme.colorScheme.primary)
      OmniCard(
        accentColor = if (active) accent else null,
        modifier = Modifier.testTag("ws_card_${ws.id}"),
      ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
          OmniIconFrame(
            icon = IconResolver.resolveByKey(ws.iconKey, personalization.icons.family),
            contentDescription = ws.name,
            tint = accent,
            iconKey = ws.iconKey,
          )
          Spacer(Modifier.width(10.dp))
          Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
              Text(ws.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
              if (active) {
                Text("ACTIVE", style = MaterialTheme.typography.labelSmall, color = accent, fontWeight = FontWeight.ExtraBold)
              }
            }
            Text(ws.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            val overridesSummary = buildList {
              ws.overrideStyleId?.let { add("Style: ${InterfaceStyleRegistry.findById(it).name}") }
              ws.overrideThemeId?.let { add("Theme: ${ThemeEngine.resolveThemeById(it, personalization.customThemes).name}") }
              ws.overrideDensity?.let { add(it.label) }
              ws.overrideDashboardLayout?.let { add(it.label) }
              if (ws.toolIds.isNotEmpty()) add("${ws.toolIds.size} workspace tools")
            }.joinToString(" • ").ifBlank { "Inherits global appearance & all 102 tools" }
            Text(overridesSummary, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
          }
        }
        Spacer(Modifier.height(8.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          if (!active) {
            OmniButton(onClick = { vm.pc.switchWorkspace(ws.id) }, modifier = Modifier.testTag("ws_activate_${ws.id}")) {
              Text("Activate")
            }
          }
          OmniOutlinedButton(onClick = { editingWs = ws }) {
            Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(4.dp))
            Text("Edit")
          }
          TextButton(onClick = { vm.pc.duplicateWorkspace(ws.id, "${ws.name} Copy") }) {
            Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(4.dp))
            Text("Duplicate")
          }
          TextButton(onClick = {
            exportTargetWsId = ws.id
            exportLauncher.launch("${ws.id}.omnikit.json")
          }) {
            Icon(Icons.Default.Upload, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(4.dp))
            Text("Export")
          }
          if (!ws.isBuiltIn) {
            TextButton(onClick = { vm.pc.deleteWorkspace(ws.id) }) {
              Text("Delete", color = MaterialTheme.colorScheme.error)
            }
          }
        }
      }
    }
  }

  editingWs?.let { ws ->
    var name by remember(ws.id) { mutableStateOf(ws.name) }
    var desc by remember(ws.id) { mutableStateOf(ws.description) }
    var styleId by remember(ws.id) { mutableStateOf(ws.overrideStyleId) }
    var themeId by remember(ws.id) { mutableStateOf(ws.overrideThemeId) }
    var density by remember(ws.id) { mutableStateOf(ws.overrideDensity) }
    var dashMode by remember(ws.id) { mutableStateOf(ws.overrideDashboardLayout) }
    var navMode by remember(ws.id) { mutableStateOf(ws.overrideNavPresentation) }
    var fontId by remember(ws.id) { mutableStateOf(ws.overrideFontId) }
    var motionPreset by remember(ws.id) { mutableStateOf(ws.overrideMotionPreset) }
    var toolIds by remember(ws.id) { mutableStateOf(ws.toolIds) }
    var filter by remember { mutableStateOf("") }

    AlertDialog(
      onDismissRequest = { editingWs = null },
      title = { Text("Configure '${ws.name}'") },
      text = {
        LazyColumn(modifier = Modifier.height(380.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
          item {
            OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Workspace Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(6.dp))
            OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Description") }, singleLine = true, modifier = Modifier.fillMaxWidth())
          }
          item {
            Text("Style Override (Inherit = Global)", style = MaterialTheme.typography.labelLarge)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
              FilterChip(selected = styleId == null, onClick = { styleId = null }, label = { Text("Inherit Global") })
              InterfaceStyleRegistry.styles.take(8).forEach { st ->
                FilterChip(selected = styleId == st.id, onClick = { styleId = st.id }, label = { Text(st.name) })
              }
            }
          }
          item {
            Text("Theme Override", style = MaterialTheme.typography.labelLarge)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
              FilterChip(selected = themeId == null, onClick = { themeId = null }, label = { Text("Inherit Global") })
              (personalization.customThemes.map { it.id to it.name } + ColorThemeRegistry.themes.take(6).map { it.id to it.name }).forEach { (tid, tname) ->
                FilterChip(selected = themeId == tid, onClick = { themeId = tid }, label = { Text(tname) })
              }
            }
          }
          item {
            Text("Density Override", style = MaterialTheme.typography.labelLarge)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
              FilterChip(selected = density == null, onClick = { density = null }, label = { Text("Inherit") })
              DensityMode.entries.forEach { d -> FilterChip(selected = density == d, onClick = { density = d }, label = { Text(d.label) }) }
            }
          }
          item {
            Text("Dashboard & Nav Overrides", style = MaterialTheme.typography.labelLarge)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
              FilterChip(selected = dashMode == null, onClick = { dashMode = null }, label = { Text("Dash: Inherit") })
              DashboardLayoutMode.entries.take(5).forEach { m ->
                FilterChip(selected = dashMode == m, onClick = { dashMode = m }, label = { Text(m.label) })
              }
            }
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
              FilterChip(selected = navMode == null, onClick = { navMode = null }, label = { Text("Nav: Inherit") })
              NavPresentation.entries.forEach { n ->
                FilterChip(selected = navMode == n, onClick = { navMode = n }, label = { Text(n.label) })
              }
            }
          }
          item {
            Text("Font & Motion Overrides", style = MaterialTheme.typography.labelLarge)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
              FilterChip(selected = fontId == null, onClick = { fontId = null }, label = { Text("Font: Inherit") })
              OmniFontCatalog.builtInFonts.take(5).forEach { f ->
                FilterChip(selected = fontId == f.id, onClick = { fontId = f.id }, label = { Text(f.label) })
              }
            }
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
              FilterChip(selected = motionPreset == null, onClick = { motionPreset = null }, label = { Text("Motion: Inherit") })
              MotionPresetMode.entries.filter { it != MotionPresetMode.CUSTOM }.forEach { mp ->
                FilterChip(selected = motionPreset == mp, onClick = { motionPreset = mp }, label = { Text(mp.label) })
              }
            }
          }
          item {
            Text("Focused Workspace Tools (${toolIds.size} selected; empty = all tools)", style = MaterialTheme.typography.labelLarge)
            OutlinedTextField(value = filter, onValueChange = { filter = it }, label = { Text("Filter tools...") }, singleLine = true, modifier = Modifier.fillMaxWidth())
          }
          val list = ToolRegistry.tools.filter { filter.isBlank() || it.title.contains(filter, ignoreCase = true) }.take(30)
          items(list, key = { "ws_tool_${it.id}" }) { t ->
            val checked = t.id in toolIds
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
              Text(t.title, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodySmall)
              TextButton(onClick = {
                toolIds = if (checked) toolIds - t.id else toolIds + t.id
              }) { Text(if (checked) "Included ✓" else "Add") }
            }
          }
        }
      },
      confirmButton = {
        TextButton(onClick = {
          vm.pc.saveWorkspace(
            ws.copy(
              name = name.trim().ifBlank { "Workspace" },
              description = desc.trim(),
              overrideStyleId = styleId,
              overrideThemeId = themeId,
              overrideThemeMode = ws.overrideThemeMode,
              overrideDensity = density,
              overrideFontId = fontId,
              overrideMotionPreset = motionPreset,
              overrideDashboardLayout = dashMode,
              overrideNavPresentation = navMode,
              toolIds = toolIds,
            ),
          )
          editingWs = null
        }) { Text("Save") }
      },
      dismissButton = { TextButton(onClick = { editingWs = null }) { Text("Cancel") } },
    )
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CustomizationGalleryScreen(
  vm: MainViewModel,
  onEditTheme: (String) -> Unit,
  onEditDashboard: () -> Unit,
  onEditWorkspace: () -> Unit,
) {
  val context = LocalContext.current
  val personalization by vm.personalization.collectAsStateWithLifecycle()
  val msg by vm.pc.statusMessage.collectAsStateWithLifecycle()
  var selectedTab by remember { mutableIntStateOf(0) }
  var query by remember { mutableStateOf("") }
  var sortByName by remember { mutableStateOf(false) }
  var pendingExportScope by remember { mutableStateOf(ExportScope.FULL) }
  var pendingExportId by remember { mutableStateOf<String?>(null) }
  var pendingResetType by remember { mutableStateOf<ScopedResetType?>(null) }
  var showSaveProfileDialog by remember { mutableStateOf(false) }

  val exportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
    if (uri != null) {
      runCatching {
        context.contentResolver.openOutputStream(uri)?.use { out ->
          out.write(vm.pc.buildExportJson(pendingExportScope, pendingExportId).toByteArray(Charsets.UTF_8))
        }
        vm.pc.postMessage("Saved ${pendingExportScope.label} to JSON")
      }
    }
  }

  val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
    if (uri != null) {
      runCatching {
        context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
      }.getOrNull()?.let { vm.pc.importFromJson(it) }
    }
  }

  val tabs = listOf("My Themes", "Dashboards", "Workspaces", "Typography", "Icons", "Profiles & Backup")

  LazyColumn(
    modifier = Modifier
      .fillMaxSize()
      .testTag("customization_gallery_screen"),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    if (!msg.isNullOrBlank()) {
      item {
        OmniBannerCard(
          title = "Personalization Status",
          message = msg!!,
          kind = OmniBannerKind.INFO,
          actionLabel = "Dismiss",
          onAction = { vm.pc.clearMessage() },
        )
      }
    }

    item {
      OmniCard(accentColor = MaterialTheme.colorScheme.primary) {
        OmniSectionHeader("Customization Gallery & Backups", "Manage presets, full backups, and scoped resets")
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
          value = query,
          onValueChange = { query = it },
          label = { Text("Search saved customizations...") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("gallery_search_input"),
        )
        Spacer(Modifier.height(6.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
          FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            FilterChip(selected = !sortByName, onClick = { sortByName = false }, label = { Text("Recent") })
            FilterChip(selected = sortByName, onClick = { sortByName = true }, label = { Text("Name A–Z") })
          }
          TextButton(onClick = { showSaveProfileDialog = true }) { Text("+ Snapshot Look") }
        }
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
          tabs.forEachIndexed { idx, title ->
            FilterChip(
              selected = selectedTab == idx,
              onClick = { selectedTab = idx },
              label = { Text(title) },
              modifier = Modifier.testTag("gallery_tab_$idx"),
            )
          }
        }
      }
    }

    when (selectedTab) {
      0 -> {
        val list = personalization.customThemes
          .filter { query.isBlank() || it.name.contains(query, ignoreCase = true) }
          .let { if (sortByName) it.sortedBy { t -> t.name } else it.sortedByDescending { t -> t.updatedAtMs } }
        if (list.isEmpty()) {
          item {
            OmniBannerCard(
              title = "No Custom Themes Yet",
              message = "Create or remix a theme in Theme Studio, or import a shared .json theme.",
              kind = OmniBannerKind.INFO,
              actionLabel = "Open Theme Studio",
              onAction = { onEditTheme("") },
            )
          }
        } else {
          items(list, key = { it.id }) { t ->
            OmniCard(accentColor = ThemeEngine.safeColor(t.light.primaryHex)) {
              Text(t.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
              Text(t.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
              Spacer(Modifier.height(6.dp))
              FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                OmniButton(onClick = { vm.pc.applyThemeId(t.id) }) { Text("Apply") }
                OmniOutlinedButton(onClick = { onEditTheme(t.id) }) { Text("Edit") }
                TextButton(onClick = { vm.pc.duplicateBuiltInOrCustomTheme(t.id, "${t.name} Copy") }) { Text("Duplicate") }
                TextButton(onClick = {
                  pendingExportScope = ExportScope.THEME_ONLY
                  pendingExportId = t.id
                  exportLauncher.launch("${t.name.lowercase().replace(' ', '_')}.omnikit.json")
                }) { Text("Export") }
                TextButton(onClick = { vm.pc.deleteCustomTheme(t.id) }) { Text("Delete", color = MaterialTheme.colorScheme.error) }
              }
            }
          }
        }
      }
      1 -> {
        val list = (BuiltInDashboardPresets.presets + personalization.customDashboardPresets)
          .filter { query.isBlank() || it.name.contains(query, ignoreCase = true) }
        items(list, key = { it.id }) { p ->
          OmniCard {
            Text(p.name + if (p.isBuiltIn) " (Built-in)" else "", fontWeight = FontWeight.Bold)
            Text(p.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(6.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
              OmniButton(onClick = { vm.pc.applyDashboardPreset(p) }) { Text("Apply") }
              OmniOutlinedButton(onClick = onEditDashboard) { Text("Edit") }
              if (!p.isBuiltIn) {
                TextButton(onClick = { vm.pc.deleteDashboardPreset(p.id) }) { Text("Delete", color = MaterialTheme.colorScheme.error) }
              }
            }
          }
        }
      }
      2 -> {
        val list = personalization.workspaces.filter { query.isBlank() || it.name.contains(query, ignoreCase = true) }
        items(list, key = { it.id }) { ws ->
          OmniCard {
            Text(ws.name, fontWeight = FontWeight.Bold)
            Text(ws.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(6.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
              OmniButton(onClick = { vm.pc.switchWorkspace(ws.id) }) { Text("Switch") }
              OmniOutlinedButton(onClick = onEditWorkspace) { Text("Configure") }
              TextButton(onClick = {
                pendingExportScope = ExportScope.WORKSPACE_ONLY
                pendingExportId = ws.id
                exportLauncher.launch("${ws.id}.omnikit.json")
              }) { Text("Export") }
            }
          }
        }
      }
      3 -> {
        val list = personalization.savedTypographyPresets.filter { query.isBlank() || it.name.contains(query, ignoreCase = true) }
        if (list.isEmpty()) {
          item { OmniBannerCard("No Saved Typography Presets", "Save typography presets inside Typography Studio.", OmniBannerKind.INFO) }
        } else {
          items(list, key = { it.id }) { tp ->
            OmniCard {
              Text(tp.name, fontWeight = FontWeight.Bold)
              Text(tp.description, style = MaterialTheme.typography.bodySmall)
              Row {
                TextButton(onClick = { vm.pc.updateTypography { tp.config } }) { Text("Apply") }
                TextButton(onClick = { vm.pc.deleteTypographyPreset(tp.id) }) { Text("Delete", color = MaterialTheme.colorScheme.error) }
              }
            }
          }
        }
      }
      4 -> {
        val list = personalization.savedIconPresets.filter { query.isBlank() || it.name.contains(query, ignoreCase = true) }
        if (list.isEmpty()) {
          item { OmniBannerCard("No Saved Icon Presets", "Save icon sets inside Icon Studio.", OmniBannerKind.INFO) }
        } else {
          items(list, key = { it.id }) { ip ->
            OmniCard {
              Text(ip.name, fontWeight = FontWeight.Bold)
              Text(ip.description, style = MaterialTheme.typography.bodySmall)
              Row {
                TextButton(onClick = { vm.pc.updateIcons { ip.config } }) { Text("Apply") }
                TextButton(onClick = { vm.pc.deleteIconPreset(ip.id) }) { Text("Delete", color = MaterialTheme.colorScheme.error) }
              }
            }
          }
        }
      }
      else -> {
        // Saved Profiles + Full JSON Backup/Restore + Scoped Resets
        items(personalization.appearanceProfiles, key = { it.id }) { prof ->
          OmniCard {
            Text(prof.name, fontWeight = FontWeight.Bold)
            Text(prof.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row {
              OmniButton(onClick = { vm.pc.applyAppearanceProfile(prof) }) { Text("Apply Look") }
              TextButton(onClick = { vm.pc.deleteAppearanceProfile(prof.id) }) { Text("Delete", color = MaterialTheme.colorScheme.error) }
            }
          }
        }
        item {
          OmniCard {
            OmniSectionHeader("Full Configuration Backup & Restore", "Excludes passwords, currency caches & sensitive user histories")
            Spacer(Modifier.height(8.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              OmniButton(
                onClick = {
                  pendingExportScope = ExportScope.FULL
                  pendingExportId = null
                  exportLauncher.launch("omnikit_personalization_backup.json")
                },
                modifier = Modifier.weight(1f).testTag("gallery_export_full_btn"),
              ) {
                Icon(Icons.Default.Upload, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Export Backup")
              }
              OmniOutlinedButton(
                onClick = { importLauncher.launch(arrayOf("application/json", "text/plain", "*/*")) },
                modifier = Modifier.weight(1f).testTag("gallery_import_btn"),
              ) {
                Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Import JSON")
              }
            }
          }
        }
        item {
          OmniCard {
            OmniSectionHeader("Scoped Reset Center", "Reset individual personalization areas safely")
            Spacer(Modifier.height(8.dp))
            ScopedResetType.entries.filter { it != ScopedResetType.CURRENT_SCREEN }.forEach { resetType ->
              Row(
                Modifier.fillMaxWidth().padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Column(modifier = Modifier.weight(1f)) {
                  Text(resetType.label, fontWeight = FontWeight.SemiBold)
                  Text(resetType.warning, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                TextButton(
                  onClick = { pendingResetType = resetType },
                  modifier = Modifier.testTag("reset_${resetType.name}"),
                ) {
                  Icon(Icons.Default.RestartAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                  Spacer(Modifier.width(4.dp))
                  Text("Reset")
                }
              }
            }
          }
        }
      }
    }
  }

  pendingResetType?.let { rt ->
    AlertDialog(
      onDismissRequest = { pendingResetType = null },
      title = { Text("Confirm ${rt.label}") },
      text = { Text(rt.warning) },
      confirmButton = {
        TextButton(onClick = {
          vm.pc.performScopedReset(rt)
          pendingResetType = null
        }) { Text("Confirm Reset", color = MaterialTheme.colorScheme.error) }
      },
      dismissButton = { TextButton(onClick = { pendingResetType = null }) { Text("Cancel") } },
    )
  }

  if (showSaveProfileDialog) {
    var name by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }
    AlertDialog(
      onDismissRequest = { showSaveProfileDialog = false },
      title = { Text("Save Complete Look Snapshot") },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Snapshot Name") }, singleLine = true)
          OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Description") }, singleLine = true)
        }
      },
      confirmButton = {
        TextButton(onClick = {
          vm.pc.saveCurrentAppearanceProfile(name, desc)
          showSaveProfileDialog = false
        }) { Text("Save") }
      },
      dismissButton = { TextButton(onClick = { showSaveProfileDialog = false }) { Text("Cancel") } },
    )
  }
}
