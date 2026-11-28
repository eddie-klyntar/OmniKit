package com.example.features

import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Redo
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.DragHandle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material3.AlertDialog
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
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.catalog.ToolCategory
import com.example.core.catalog.ToolRegistry
import com.example.core.data.DashboardSection
import com.example.core.design.OmniButton
import com.example.core.design.OmniCard
import com.example.core.design.OmniIconFrame
import com.example.core.design.OmniOutlinedButton
import com.example.core.design.OmniSectionHeader
import com.example.core.design.rememberOmniFeedback
import com.example.core.personalization.BuiltInDashboardPresets
import com.example.core.personalization.ComponentSize
import com.example.core.personalization.DashboardLayoutMode
import com.example.core.personalization.DashboardSectionConfig
import com.example.core.personalization.DashboardSectionLayout
import com.example.core.personalization.IconResolver
import com.example.core.personalization.ScopedResetType
import com.example.core.personalization.ToolCollection

private fun sectionDefaultLabel(id: String): String = when (id) {
  "collections" -> "Custom Collections"
  else -> DashboardSection.entries.firstOrNull { it.id == id }?.label ?: id
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DashboardBuilderScreen(vm: MainViewModel) {
  val prefs by vm.prefs.collectAsStateWithLifecycle()
  val personalization by vm.personalization.collectAsStateWithLifecycle()
  val canUndo by vm.canUndoPersonalization.collectAsStateWithLifecycle()
  val canRedo by vm.canRedoPersonalization.collectAsStateWithLifecycle()
  val feedback = rememberOmniFeedback()

  val dash = personalization.dashboard
  val orderedSections = remember(dash.sections) { dash.sections.sortedBy { it.order } }

  var showSavePresetDialog by remember { mutableStateOf(false) }
  var editingSection by remember { mutableStateOf<DashboardSectionConfig?>(null) }
  var editingCollection by remember { mutableStateOf<ToolCollection?>(null) }
  var showToolsPicker by remember { mutableStateOf(false) }

  LazyColumn(
    modifier = Modifier
      .fillMaxSize()
      .testTag("dashboard_builder_screen"),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    // 1. Header Controls
    item {
      OmniCard(accentColor = MaterialTheme.colorScheme.primary) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
          Column(modifier = Modifier.weight(1f)) {
            Text("Dashboard Builder", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text(
              "Mode: ${dash.layoutMode.label} • Long-press handle or use arrows to reorder",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          Row {
            IconButton(onClick = { vm.pc.undo() }, enabled = canUndo, modifier = Modifier.testTag("dash_undo")) {
              Icon(Icons.AutoMirrored.Filled.Undo, contentDescription = "Undo")
            }
            IconButton(onClick = { vm.pc.redo() }, enabled = canRedo, modifier = Modifier.testTag("dash_redo")) {
              Icon(Icons.AutoMirrored.Filled.Redo, contentDescription = "Redo")
            }
            IconButton(
              onClick = { vm.pc.performScopedReset(ScopedResetType.DASHBOARD) },
              modifier = Modifier.testTag("dash_reset"),
            ) {
              Icon(Icons.Default.RestartAlt, contentDescription = "Reset dashboard")
            }
          }
        }
        Spacer(Modifier.height(8.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          OmniButton(onClick = { showSavePresetDialog = true }, modifier = Modifier.weight(1f).testTag("dash_save_preset")) {
            Icon(Icons.Default.BookmarkAdd, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
            Text("Save Layout Preset")
          }
          OmniOutlinedButton(onClick = { showToolsPicker = !showToolsPicker }, modifier = Modifier.weight(1f)) {
            Text(if (showToolsPicker) "Hide Tool Toggles" else "Shortcuts & Hidden")
          }
        }
      }
    }

    // 2. 11 Layout Modes
    item {
      OmniCard {
        OmniSectionHeader("11 Dashboard Layout Modes", dash.layoutMode.description)
        Spacer(Modifier.height(8.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
          DashboardLayoutMode.entries.forEach { mode ->
            FilterChip(
              selected = dash.layoutMode == mode,
              onClick = { vm.pc.setDashboardLayoutMode(mode) },
              label = { Text(mode.label) },
              modifier = Modifier.testTag("dash_mode_${mode.name}"),
            )
          }
        }
      }
    }

    // 3. Built-in & Saved Dashboard Presets
    item {
      OmniCard {
        OmniSectionHeader("Dashboard Presets", "7 built-in layouts + ${personalization.customDashboardPresets.size} saved")
        Spacer(Modifier.height(8.dp))
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          (BuiltInDashboardPresets.presets + personalization.customDashboardPresets).forEach { preset ->
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(preset.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Text(preset.description, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
              }
              Row(verticalAlignment = Alignment.CenterVertically) {
                if (!preset.isBuiltIn) {
                  IconButton(onClick = { vm.pc.deleteDashboardPreset(preset.id) }) {
                    Icon(Icons.Default.DeleteOutline, contentDescription = "Delete preset")
                  }
                }
                TextButton(
                  onClick = { vm.pc.applyDashboardPreset(preset) },
                  modifier = Modifier.testTag("dash_apply_preset_${preset.id}"),
                ) {
                  Text("Apply")
                }
              }
            }
          }
        }
      }
    }

    // 4. Reorderable Sections Editor (Drag & Drop + Buttons)
    item {
      OmniSectionHeader("Dashboard Sections", "Reorder, rename, resize, collapse, or switch strip/grid/list")
    }

    itemsIndexed(orderedSections, key = { _, s -> "sec_edit_${s.sectionId}" }) { idx, sec ->
      var accumulatedDrag by remember { mutableFloatStateOf(0f) }
      OmniCard(
        modifier = Modifier.testTag("dash_sec_${sec.sectionId}"),
        padding = 12.dp,
      ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
          Box(
            modifier = Modifier
              .padding(end = 8.dp)
              .pointerInput(orderedSections, idx) {
                detectDragGesturesAfterLongPress(
                  onDragStart = {
                    accumulatedDrag = 0f
                    feedback.performTap()
                  },
                  onDrag = { change, dragAmount ->
                    change.consume()
                    accumulatedDrag += dragAmount.y
                    if (accumulatedDrag < -84f && idx > 0) {
                      vm.pc.moveDashboardSection(sec.sectionId, up = true)
                      accumulatedDrag = 0f
                    } else if (accumulatedDrag > 84f && idx < orderedSections.lastIndex) {
                      vm.pc.moveDashboardSection(sec.sectionId, up = false)
                      accumulatedDrag = 0f
                    }
                  },
                )
              },
          ) {
            Icon(Icons.Default.DragHandle, contentDescription = "Long press to drag section", tint = MaterialTheme.colorScheme.primary)
          }
          Column(modifier = Modifier.weight(1f)) {
            Text(
              sec.customTitle ?: sectionDefaultLabel(sec.sectionId),
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.Bold,
            )
            Text(
              "${sec.size.label} • ${sec.layoutStyle.label}" + if (sec.collapsed) " • Collapsed" else "",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          IconButton(onClick = { editingSection = sec }) {
            Icon(Icons.Default.Edit, contentDescription = "Edit section")
          }
          IconButton(onClick = { vm.pc.moveDashboardSection(sec.sectionId, up = true) }, enabled = idx > 0) {
            Icon(Icons.Default.ArrowUpward, contentDescription = "Move up")
          }
          IconButton(onClick = { vm.pc.moveDashboardSection(sec.sectionId, up = false) }, enabled = idx < orderedSections.lastIndex) {
            Icon(Icons.Default.ArrowDownward, contentDescription = "Move down")
          }
          Switch(
            checked = sec.visible,
            onCheckedChange = { vis ->
              vm.pc.updateDashboardSectionConfig(sec.sectionId) { it.copy(visible = vis) }
            },
          )
        }
      }
    }

    // 5. Custom Tool Collections
    item {
      OmniSectionHeader(
        title = "Custom Tool Collections",
        subtitle = "${dash.collections.size} custom tool groups",
        action = {
          TextButton(
            onClick = {
              val newCol = ToolCollection(
                id = "col_${System.currentTimeMillis()}",
                name = "New Collection",
                iconKey = "folder",
                toolIds = listOf("standard_calculator"),
                pinnedToDashboard = true,
              )
              vm.pc.saveCollection(newCol)
              editingCollection = newCol
            },
            modifier = Modifier.testTag("dash_create_collection"),
          ) {
            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(4.dp))
            Text("New")
          }
        },
      )
    }

    items(dash.collections, key = { "col_${it.id}" }) { col ->
      OmniCard(padding = 12.dp) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
          OmniIconFrame(
            icon = IconResolver.resolveByKey(col.iconKey, personalization.icons.family),
            contentDescription = col.name,
            iconKey = col.iconKey,
            size = 38.dp,
          )
          Spacer(Modifier.width(10.dp))
          Column(modifier = Modifier.weight(1f)) {
            Text(col.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Text(
              "${col.toolIds.size} tools • ${if (col.pinnedToDashboard) "Pinned to Home" else "Library only"}",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          IconButton(onClick = { editingCollection = col }) {
            Icon(Icons.Default.Edit, contentDescription = "Edit collection")
          }
          IconButton(onClick = { vm.pc.deleteCollection(col.id) }) {
            Icon(Icons.Default.DeleteOutline, contentDescription = "Delete collection")
          }
        }
      }
    }

    // 6. Category Reorder & Visibility
    item {
      OmniCard {
        OmniSectionHeader("Category Order & Visibility")
        Spacer(Modifier.height(6.dp))
        val orderedCats = prefs.categoryOrder.mapNotNull { cid -> ToolCategory.entries.firstOrNull { it.id == cid } } +
          ToolCategory.entries.filter { it.id !in prefs.categoryOrder }
        orderedCats.forEachIndexed { idx, cat ->
          val visible = cat.id !in prefs.hiddenCategoryIds
          Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(cat.title, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
            IconButton(onClick = { vm.pc.moveCategoryOrder(cat.id, up = true) }, enabled = idx > 0) {
              Icon(Icons.Default.ArrowUpward, contentDescription = "Move category up")
            }
            IconButton(onClick = { vm.pc.moveCategoryOrder(cat.id, up = false) }, enabled = idx < orderedCats.lastIndex) {
              Icon(Icons.Default.ArrowDownward, contentDescription = "Move category down")
            }
            Switch(checked = visible, onCheckedChange = { vm.toggleHiddenCategory(cat.id) })
          }
        }
      }
    }

    if (showToolsPicker) {
      items(ToolRegistry.tools, key = { "picker_${it.id}" }) { tool ->
        val pinned = tool.id in prefs.quickShortcutIds
        val hidden = tool.id in prefs.hiddenToolIds
        OmniCard(padding = 10.dp) {
          Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
              Text(tool.title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
              Text(tool.category.title, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            TextButton(onClick = { vm.toggleQuickShortcut(tool.id) }) {
              Text(if (pinned) "Pinned ✓" else "Pin")
            }
            TextButton(onClick = { vm.toggleHiddenTool(tool.id) }) {
              Text(if (hidden) "Hidden" else "Visible")
            }
          }
        }
      }
    }
  }

  // Save Preset Dialog
  if (showSavePresetDialog) {
    var name by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }
    AlertDialog(
      onDismissRequest = { showSavePresetDialog = false },
      title = { Text("Save Dashboard Preset") },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Preset Name") }, singleLine = true)
          OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Short Description") }, singleLine = true)
        }
      },
      confirmButton = {
        TextButton(onClick = {
          vm.pc.saveDashboardPreset(name, desc)
          showSavePresetDialog = false
        }) { Text("Save") }
      },
      dismissButton = {
        TextButton(onClick = { showSavePresetDialog = false }) { Text("Cancel") }
      },
    )
  }

  // Section Property Editor Dialog
  editingSection?.let { sec ->
    var customTitle by remember(sec.sectionId) { mutableStateOf(sec.customTitle ?: "") }
    var size by remember(sec.sectionId) { mutableStateOf(sec.size) }
    var layoutStyle by remember(sec.sectionId) { mutableStateOf(sec.layoutStyle) }
    var collapsed by remember(sec.sectionId) { mutableStateOf(sec.collapsed) }
    AlertDialog(
      onDismissRequest = { editingSection = null },
      title = { Text("Edit '${sectionDefaultLabel(sec.sectionId)}'") },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedTextField(
            value = customTitle,
            onValueChange = { customTitle = it },
            label = { Text("Custom Section Title (blank = default)") },
            singleLine = true,
          )
          Text("Section Card Size", style = MaterialTheme.typography.labelLarge)
          FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            ComponentSize.entries.forEach { sz ->
              FilterChip(selected = size == sz, onClick = { size = sz }, label = { Text(sz.label) })
            }
          }
          Text("Arrangement", style = MaterialTheme.typography.labelLarge)
          FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            DashboardSectionLayout.entries.forEach { ls ->
              FilterChip(selected = layoutStyle == ls, onClick = { layoutStyle = ls }, label = { Text(ls.label) })
            }
          }
          Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Collapse Section by Default")
            Switch(checked = collapsed, onCheckedChange = { collapsed = it })
          }
        }
      },
      confirmButton = {
        TextButton(onClick = {
          vm.pc.updateDashboardSectionConfig(sec.sectionId) {
            it.copy(
              customTitle = customTitle.trim().takeIf { t -> t.isNotEmpty() },
              size = size,
              layoutStyle = layoutStyle,
              collapsed = collapsed,
            )
          }
          editingSection = null
        }) { Text("Apply") }
      },
      dismissButton = { TextButton(onClick = { editingSection = null }) { Text("Cancel") } },
    )
  }

  // Collection Editor Dialog
  editingCollection?.let { col ->
    var name by remember(col.id) { mutableStateOf(col.name) }
    var iconKey by remember(col.id) { mutableStateOf(col.iconKey) }
    var pinned by remember(col.id) { mutableStateOf(col.pinnedToDashboard) }
    var selectedTools by remember(col.id) { mutableStateOf(col.toolIds) }
    var filter by remember { mutableStateOf("") }
    AlertDialog(
      onDismissRequest = { editingCollection = null },
      title = { Text("Edit Tool Collection") },
      text = {
        Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Collection Name") }, singleLine = true)
          Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Pin on Home Dashboard")
            Switch(checked = pinned, onCheckedChange = { pinned = it })
          }
          Text("Collection Icon", style = MaterialTheme.typography.labelLarge)
          FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf("folder", "star", "school", "shopping", "finance", "palette", "calc", "timer").forEach { k ->
              FilterChip(selected = iconKey == k, onClick = { iconKey = k }, label = { Text(k) })
            }
          }
          OutlinedTextField(value = filter, onValueChange = { filter = it }, label = { Text("Filter tools to add/remove...") }, singleLine = true)
          LazyColumn(modifier = Modifier.height(180.dp)) {
            val list = ToolRegistry.tools.filter { filter.isBlank() || it.title.contains(filter, ignoreCase = true) }
            items(list, key = { "col_pick_${it.id}" }) { t ->
              val checked = t.id in selectedTools
              Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(t.title, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodySmall)
                IconButton(onClick = {
                  selectedTools = if (checked) selectedTools - t.id else selectedTools + t.id
                }) {
                  Icon(
                    if (checked) Icons.Default.CheckCircle else Icons.Default.Add,
                    contentDescription = "Toggle tool",
                    tint = if (checked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }
            }
          }
        }
      },
      confirmButton = {
        TextButton(onClick = {
          vm.pc.saveCollection(
            col.copy(
              name = name.trim().ifBlank { "Collection" },
              iconKey = iconKey,
              pinnedToDashboard = pinned,
              toolIds = selectedTools,
            ),
          )
          editingCollection = null
        }) { Text("Save") }
      },
      dismissButton = { TextButton(onClick = { editingCollection = null }) { Text("Cancel") } },
    )
  }
}
