package com.example.features

import android.os.Build
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.AssistChip
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.BuildConfig
import com.example.R
import com.example.core.catalog.ToolCategory
import com.example.core.catalog.ToolRegistry
import com.example.core.design.AnimationIntensity
import com.example.core.design.ColorThemeRegistry
import com.example.core.design.InterfaceStyleRegistry
import com.example.core.design.LocalAppearanceConfig
import com.example.core.design.LocalSemanticColors
import com.example.core.design.LocalStyleTokens
import com.example.core.design.OmniButton
import com.example.core.design.OmniCard
import com.example.core.design.OmniIconFrame
import com.example.core.design.OmniOutlinedButton
import com.example.core.design.OmniSectionHeader
import kotlinx.coroutines.delay

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AboutScreen(
  vm: MainViewModel,
  onOpenTeam: () -> Unit,
  onOpenTechStack: () -> Unit,
  onOpenChangelog: () -> Unit,
  onOpenPrivacy: () -> Unit,
  onOpenLicenses: () -> Unit,
  onOpenOnboarding: () -> Unit,
  onOpenCategory: (ToolCategory) -> Unit,
) {
  val prefs by vm.prefs.collectAsStateWithLifecycle()
  val appConfig = prefs.appearance
  val style = InterfaceStyleRegistry.findById(appConfig.styleId)
  val theme = ColorThemeRegistry.findById(appConfig.themeId)
  val departments = remember { FeatureDepartmentRegistry.departments() }
  val cs = MaterialTheme.colorScheme
  val animIntensity = LocalAppearanceConfig.current.animationIntensity

  val instantOrReduced = animIntensity == AnimationIntensity.REDUCED || animIntensity == AnimationIntensity.MINIMAL
  val scaleAnim = remember { Animatable(if (instantOrReduced) 1f else 0.94f) }
  var taglineIdx by remember { mutableIntStateOf(0) }
  var showPhilosophy by remember { mutableStateOf(true) }
  var showDepartments by remember { mutableStateOf(true) }
  var expandedDeptId by remember { mutableStateOf<String?>(null) }

  LaunchedEffect(instantOrReduced) {
    if (!instantOrReduced) {
      scaleAnim.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow))
    }
    while (true) {
      delay(4000L)
      taglineIdx = (taglineIdx + 1) % OmniBrandIdentity.ALTERNATIVE_TAGLINES.size
    }
  }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .verticalScroll(rememberScrollState())
      .padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    // 2.1 OmniKit Brand Introduction Hero Card
    OmniCard(
      accentColor = cs.primary,
      modifier = Modifier
        .scale(scaleAnim.value)
        .testTag("about_brand_card"),
    ) {
      Box(modifier = Modifier.fillMaxWidth()) {
        Canvas(modifier = Modifier.matchParentSize()) {
          drawCircle(
            brush = Brush.radialGradient(
              listOf(cs.primary.copy(alpha = 0.14f), Color.Transparent),
            ),
            radius = size.maxDimension * 0.55f,
            center = androidx.compose.ui.geometry.Offset(size.width * 0.88f, size.height * 0.18f),
          )
          drawCircle(
            color = cs.tertiary.copy(alpha = 0.12f),
            radius = 52.dp.toPx(),
            center = androidx.compose.ui.geometry.Offset(size.width * 0.88f, size.height * 0.18f),
            style = Stroke(2.dp.toPx()),
          )
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(
              modifier = Modifier
                .size(64.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(Color(0xFF1D1A4F)),
              contentAlignment = Alignment.Center,
            ) {
              Image(
                painter = painterResource(id = R.drawable.ic_launcher_art_clean),
                contentDescription = "OmniKit Brand Emblem",
                modifier = Modifier.size(52.dp),
              )
            }
            Column(modifier = Modifier.weight(1f)) {
              Text(
                OmniBrandIdentity.APP_NAME,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.ExtraBold,
                color = cs.primary,
              )
              Text(
                OmniBrandIdentity.TAGLINE,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = cs.onSurface,
              )
              Text(
                OmniBrandIdentity.ALTERNATIVE_TAGLINES[taglineIdx],
                style = MaterialTheme.typography.labelMedium,
                color = cs.tertiary,
              )
            }
          }

          Text(OmniBrandIdentity.SHORT_SUMMARY, style = MaterialTheme.typography.bodyMedium)
          Text(
            OmniBrandIdentity.PHILOSOPHY_DESCRIPTION,
            style = MaterialTheme.typography.bodySmall,
            color = cs.onSurfaceVariant,
          )

          FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            AssistChip(
              onClick = onOpenChangelog,
              label = { Text("v${BuildConfig.VERSION_NAME} (Build ${BuildConfig.VERSION_CODE})") },
              leadingIcon = { Icon(Icons.Default.Verified, contentDescription = null, modifier = Modifier.size(16.dp)) },
            )
            AssistChip(
              onClick = onOpenChangelog,
              label = { Text(if (BuildConfig.DEBUG) "Debug Build" else "Release Channel") },
            )
            AssistChip(
              onClick = onOpenTechStack,
              label = { Text("Android 7.0+ (API 24–36)") },
            )
          }

          Box(
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(LocalStyleTokens.current.inputCornerRadius))
              .background(cs.surfaceVariant.copy(alpha = 0.55f))
              .padding(10.dp),
          ) {
            Text(
              "Active Configuration: ${style.name} Style • ${theme.name} (${appConfig.themeMode.label}) • ${appConfig.densityMode.label} • ${ToolRegistry.tools.size} Tools" +
                if (appConfig.useDynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) " • Dynamic Color" else "",
              style = MaterialTheme.typography.labelMedium,
              color = cs.onSurface,
            )
          }

          OmniOutlinedButton(
            onClick = onOpenOnboarding,
            modifier = Modifier.fillMaxWidth().testTag("about_open_onboarding"),
          ) {
            Icon(Icons.Default.Explore, contentDescription = null)
            Spacer(Modifier.width(6.dp))
            Text("Launch OmniKit Brand Tour")
          }
        }
      }
    }

    // 2.2 Prominent Project Creator Card (Clearly distinguished)
    OmniCard(
      accentColor = cs.secondary,
      modifier = Modifier.testTag("about_creator_card"),
    ) {
      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        OmniIconFrame(icon = Icons.Default.Star, contentDescription = "Project Creator", tint = cs.secondary)
        Column(modifier = Modifier.weight(1f)) {
          Text(
            "PROJECT CREATOR & PRODUCT DIRECTION",
            style = MaterialTheme.typography.labelSmall,
            color = cs.secondary,
            fontWeight = FontWeight.Bold,
          )
          Text(
            OmniBrandIdentity.CREATOR_NAME,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.ExtraBold,
          )
        }
      }
      Spacer(Modifier.height(8.dp))
      Text("Primary Authorial Responsibilities:", style = MaterialTheme.typography.labelLarge, color = cs.onSurfaceVariant)
      Spacer(Modifier.height(4.dp))
      FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        OmniBrandIdentity.CREATOR_RESPONSIBILITIES.forEach { item ->
          Box(
            modifier = Modifier
              .clip(RoundedCornerShape(10.dp))
              .background(cs.secondaryContainer.copy(alpha = 0.7f))
              .padding(horizontal = 10.dp, vertical = 5.dp),
          ) {
            Text(item, style = MaterialTheme.typography.labelMedium, color = cs.onSecondaryContainer)
          }
        }
      }
    }

    // 2.4 AI Assistance and Acknowledgements (Distinct from Creator and Fictional Personas)
    OmniCard(modifier = Modifier.testTag("about_ai_card")) {
      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        OmniIconFrame(icon = Icons.Default.AutoAwesome, contentDescription = "AI Assistance")
        OmniSectionHeader(
          title = "AI Assistance & Acknowledgements",
          subtitle = "Development support tools — distinct from product creation",
        )
      }
      Spacer(Modifier.height(10.dp))
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(cs.surfaceVariant.copy(alpha = 0.45f))
            .padding(12.dp),
        ) {
          Column {
            Text("ChatGPT — OpenAI", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(2.dp))
            Text(
              "Acknowledged for assistance with ideation, product planning, feature requirements, software architecture discussions and development assistance.",
              style = MaterialTheme.typography.bodySmall,
            )
          }
        }
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(cs.surfaceVariant.copy(alpha = 0.45f))
            .padding(12.dp),
        ) {
          Column {
            Text("Gemini 4 Hydrogen — Google", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(2.dp))
            Text(
              "Acknowledged for assistance with ideation and application development.",
              style = MaterialTheme.typography.bodySmall,
            )
          }
        }
        Text(
          "Note: AI assistance supported engineering and ideation during development, while the original product concept, requirements, and product direction belong exclusively to ${OmniBrandIdentity.CREATOR_NAME}.",
          style = MaterialTheme.typography.labelSmall,
          color = cs.onSurfaceVariant,
        )
      }
    }

    // 2.7 What We Believe (Collapsible Project Philosophy)
    OmniCard {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .clickable { showPhilosophy = !showPhilosophy },
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        OmniSectionHeader("What We Believe", "8 core product & engineering principles")
        Icon(
          if (showPhilosophy) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
          contentDescription = if (showPhilosophy) "Collapse principles" else "Expand principles",
        )
      }
      AnimatedVisibility(
        visible = showPhilosophy,
        enter = fadeIn(tween(220)) + expandVertically(),
        exit = fadeOut(tween(160)) + shrinkVertically(),
      ) {
        Column(modifier = Modifier.padding(top = 10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
          WhatWeBelieve.principles.forEach { (title, desc) ->
            Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              Icon(Icons.Default.CheckCircle, contentDescription = null, tint = LocalSemanticColors.current.success, modifier = Modifier.size(18.dp).padding(top = 2.dp))
              Column {
                Text(title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                Text(desc, style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
              }
            }
          }
        }
      }
    }

    // 2.6 Feature Departments (Calculated dynamically from ToolRegistry)
    OmniCard {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .clickable { showDepartments = !showDepartments },
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        OmniSectionHeader(
          title = "Feature Departments",
          subtitle = "${departments.size} departments • ${departments.sumOf { it.tools.size }} implemented tools",
        )
        Icon(
          if (showDepartments) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
          contentDescription = if (showDepartments) "Collapse departments" else "Expand departments",
        )
      }
      AnimatedVisibility(
        visible = showDepartments,
        enter = fadeIn(tween(220)) + expandVertically(),
        exit = fadeOut(tween(160)) + shrinkVertically(),
      ) {
        Column(modifier = Modifier.padding(top = 10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
          departments.forEach { dept ->
            val isExp = expandedDeptId == dept.id
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(cs.surfaceVariant.copy(alpha = 0.45f))
                .clickable { expandedDeptId = if (isExp) null else dept.id }
                .padding(10.dp),
            ) {
              Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OmniIconFrame(icon = dept.icon, contentDescription = dept.title, size = 36.dp)
                Column(modifier = Modifier.weight(1f)) {
                  Text(dept.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                  Text(dept.description, style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
                }
                Box(
                  modifier = Modifier
                    .clip(RoundedCornerShape(50.dp))
                    .background(cs.primary.copy(alpha = 0.14f))
                    .padding(horizontal = 10.dp, vertical = 4.dp),
                ) {
                  Text("${dept.tools.size}", style = MaterialTheme.typography.labelLarge, color = cs.primary, fontWeight = FontWeight.Bold)
                }
              }
              AnimatedVisibility(visible = isExp) {
                Column(modifier = Modifier.padding(top = 8.dp)) {
                  Text(
                    dept.tools.joinToString(" • ") { it.title },
                    style = MaterialTheme.typography.bodySmall,
                    color = cs.onSurface,
                  )
                  Spacer(Modifier.height(4.dp))
                  TextButton(onClick = { onOpenCategory(dept.targetCategory) }) {
                    Text("Browse ${dept.targetCategory.title} Category →")
                  }
                }
              }
            }
          }
        }
      }
    }

    // Hub Navigation Cards to Dedicated Information Centre Pages
    OmniSectionHeader("Project Information Centre", "Explore detailed team, technology, release & legal pages")

    AboutHubLinkCard(
      title = "Team & Contributor Directory",
      subtitle = "25 fictional project personas across 6 disciplines (clearly labelled)",
      icon = Icons.Default.Groups,
      testTag = "about_open_team",
      onClick = onOpenTeam,
    )
    AboutHubLinkCard(
      title = "Technology Behind OmniKit",
      subtitle = "Kotlin, Compose, CameraX, ML Kit, ZXing, PdfBox, Room & DataStore",
      icon = Icons.Default.Memory,
      testTag = "about_open_tech",
      onClick = onOpenTechStack,
    )
    AboutHubLinkCard(
      title = "Version History & Changelog",
      subtitle = "Version ${BuildConfig.VERSION_NAME} (Build ${BuildConfig.VERSION_CODE}) release notes & limitations",
      icon = Icons.Default.History,
      testTag = "about_open_changelog",
      onClick = onOpenChangelog,
    )
    AboutHubLinkCard(
      title = "Privacy, Permissions & Network",
      subtitle = "Offline processing, optional live currency fetch & runtime permissions",
      icon = Icons.Default.PrivacyTip,
      testTag = "about_open_privacy",
      onClick = onOpenPrivacy,
    )
    AboutHubLinkCard(
      title = "Open-Source Licences",
      subtitle = "${LicensesRegistry.entries.size} third-party & AndroidX attributions",
      icon = Icons.Default.Gavel,
      testTag = "about_open_licenses",
      onClick = onOpenLicenses,
    )
  }
}

@Composable
private fun AboutHubLinkCard(
  title: String,
  subtitle: String,
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  testTag: String,
  onClick: () -> Unit,
) {
  OmniCard(onClick = onClick, modifier = Modifier.testTag(testTag)) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
      OmniIconFrame(icon = icon, contentDescription = title)
      Spacer(Modifier.width(12.dp))
      Column(modifier = Modifier.weight(1f)) {
        Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
      }
      Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Open $title")
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TeamDirectoryScreen() {
  var selectedDiscipline by remember { mutableStateOf("All") }
  var expandedId by remember { mutableIntStateOf(-1) }
  val disciplines = remember { listOf("All") + ContributorDirectory.contributors.map { it.discipline }.distinct() }
  val filtered = remember(selectedDiscipline) {
    if (selectedDiscipline == "All") ContributorDirectory.contributors
    else ContributorDirectory.contributors.filter { it.discipline == selectedDiscipline }
  }
  val cs = MaterialTheme.colorScheme

  LazyColumn(
    modifier = Modifier.fillMaxSize().padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    item {
      OmniCard(accentColor = LocalSemanticColors.current.info) {
        Text("Fictional Organizational Directory", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = LocalSemanticColors.current.info)
        Spacer(Modifier.height(4.dp))
        Text(ContributorDirectory.FICTIONAL_DISCLAIMER, style = MaterialTheme.typography.bodySmall)
      }
    }

    item {
      FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        disciplines.forEach { d ->
          FilterChip(selected = selectedDiscipline == d, onClick = { selectedDiscipline = d }, label = { Text(d) })
        }
      }
    }

    items(filtered, key = { it.id }) { person ->
      val expanded = expandedId == person.id
      OmniCard(
        onClick = { expandedId = if (expanded) -1 else person.id },
        modifier = Modifier.testTag("contributor_card_${person.id}"),
      ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
          Box(
            modifier = Modifier
              .size(44.dp)
              .clip(CircleShape)
              .background(cs.primary.copy(alpha = 0.16f))
              .border(1.dp, cs.primary.copy(alpha = 0.4f), CircleShape),
            contentAlignment = Alignment.Center,
          ) {
            Text(person.initials, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = cs.primary)
          }
          Column(modifier = Modifier.weight(1f)) {
            Text(person.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(person.role, style = MaterialTheme.typography.bodySmall, color = cs.primary)
            Text("${person.discipline} • Fictional Persona", style = MaterialTheme.typography.labelSmall, color = cs.onSurfaceVariant)
          }
          Icon(
            if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
            contentDescription = if (expanded) "Collapse profile" else "Expand profile",
          )
        }
        AnimatedVisibility(visible = expanded) {
          Column(modifier = Modifier.padding(top = 10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(person.description, style = MaterialTheme.typography.bodySmall)
            Text("Focus Areas:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
              person.responsibilities.forEach { r ->
                Box(
                  modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(cs.surfaceVariant)
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                ) {
                  Text(r, style = MaterialTheme.typography.labelSmall)
                }
              }
            }
          }
        }
      }
    }
  }
}

@Composable
fun TechStackScreen(onOpenLicenses: () -> Unit) {
  Column(
    modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    OmniCard {
      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        OmniIconFrame(icon = Icons.Default.Code, contentDescription = "Technology Stack")
        Column(modifier = Modifier.weight(1f)) {
          Text("Technology Behind OmniKit", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
          Text("Actual libraries and Android platform APIs integrated into this build.", style = MaterialTheme.typography.bodySmall)
        }
      }
      Spacer(Modifier.height(8.dp))
      OmniOutlinedButton(onClick = onOpenLicenses, modifier = Modifier.fillMaxWidth()) {
        Text("View Open-Source Licences & Notices →")
      }
    }

    TechStackRegistry.categories.forEach { cat ->
      OmniCard {
        OmniSectionHeader(cat.title)
        Spacer(Modifier.height(8.dp))
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          cat.items.forEach { item ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
              Column(modifier = Modifier.weight(1f)) {
                Text(item.name, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                Text(item.detail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
              }
              Spacer(Modifier.width(8.dp))
              Text(item.version, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
            }
          }
        }
      }
    }
  }
}

@Composable
fun ChangelogScreen() {
  Column(
    modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    ChangelogRegistry.releases.forEach { rel ->
      var expanded by remember { mutableStateOf(true) }
      OmniCard(onClick = { expanded = !expanded }) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
          Column(modifier = Modifier.weight(1f)) {
            Text("Version ${rel.versionName} (Build ${rel.versionCode})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text("${rel.channel} • Released ${rel.releaseDate}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
          }
          Icon(if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore, contentDescription = "Toggle release details")
        }
        Spacer(Modifier.height(6.dp))
        Text(rel.notes, style = MaterialTheme.typography.bodySmall)
        AnimatedVisibility(visible = expanded) {
          Column(modifier = Modifier.padding(top = 10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            ChangelogBulletSection("Added", rel.added)
            ChangelogBulletSection("Improvements", rel.improvements)
            ChangelogBulletSection("Fixes & Verification", rel.fixes)
            ChangelogBulletSection("Known Limitations", rel.knownLimitations)
          }
        }
      }
    }
  }
}

@Composable
private fun ChangelogBulletSection(title: String, items: List<String>) {
  if (items.isEmpty()) return
  Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
    Text(title, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
    items.forEach { line ->
      Text("• $line", style = MaterialTheme.typography.bodySmall)
    }
  }
}

@Composable
fun PrivacyPermissionsScreen() {
  Column(
    modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    OmniCard {
      OmniSectionHeader("Privacy Policy Summary")
      Spacer(Modifier.height(6.dp))
      Text(
        "OmniKit is designed offline-first. No analytics SDKs, advertising trackers, or cloud accounts are included. Calculations, text formatting, password auditing, file hashing, image compression/cropping, and PDF editing happen locally on your Android device.",
        style = MaterialTheme.typography.bodySmall,
      )
    }

    OmniCard {
      OmniSectionHeader("Network Access Disclosure")
      Spacer(Modifier.height(6.dp))
      Text(
        "OmniKit uses the network ONLY if you manually tap 'Refresh Live Rates' inside Currency Converter, which requests public exchange rates from open.er-api.com and caches them locally. All other 101 utilities never initiate network connections.",
        style = MaterialTheme.typography.bodySmall,
      )
    }

    OmniCard {
      OmniSectionHeader("Local Data Storage")
      Spacer(Modifier.height(6.dp))
      Text(
        "• Jetpack DataStore: Saves your selected Interface Style, Colour Theme, shortcuts, ruler PPI calibration, world clocks, and cached exchange rates.\n" +
          "• Room Database: Stores local calculator history, saved colour palettes, and timer presets.\n" +
          "• Photo Picker & SAF: Images and documents are read strictly via user-selected system pickers with zero broad storage permissions.",
        style = MaterialTheme.typography.bodySmall,
      )
    }

    OmniCard {
      OmniSectionHeader("Runtime & Normal Permissions")
      Spacer(Modifier.height(6.dp))
      Text(
        "• CAMERA (Runtime): Requested only when activating Flashlight/Torch or Live QR/Barcode Scanner.\n" +
          "• RECORD_AUDIO (Runtime): Requested only while Sound Level Detector is open to sample real-time PCM amplitude (nothing is recorded or saved).\n" +
          "• POST_NOTIFICATIONS (Runtime, API 33+): Shows local completion notifications for Countdown, Pomodoro, and HIIT timers.\n" +
          "• VIBRATE (Normal): Optional tactile touch feedback and timer alerts.",
        style = MaterialTheme.typography.bodySmall,
      )
    }
  }
}

@Composable
fun LicensesScreen() {
  var query by remember { mutableStateOf("") }
  val filtered = remember(query) {
    if (query.isBlank()) LicensesRegistry.entries
    else LicensesRegistry.entries.filter {
      it.library.contains(query, ignoreCase = true) || it.license.contains(query, ignoreCase = true)
    }
  }

  LazyColumn(
    modifier = Modifier.fillMaxSize().padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    item {
      OutlinedTextField(
        value = query,
        onValueChange = { query = it },
        label = { Text("Filter licences or dependencies...") },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
      )
    }
    items(filtered, key = { it.library }) { entry ->
      OmniCard {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
          Text(entry.library, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
          Spacer(Modifier.width(8.dp))
          Text(entry.version, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
        }
        Spacer(Modifier.height(4.dp))
        Text("Licence: ${entry.license}", style = MaterialTheme.typography.labelMedium, color = LocalSemanticColors.current.info)
        Text(entry.attribution, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(entry.homepage, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
      }
    }
  }
}

@Composable
fun OnboardingScreen(
  onFinish: () -> Unit,
  onOpenAppearance: () -> Unit,
) {
  var step by remember { mutableIntStateOf(0) }
  val pages = remember {
    listOf(
      Triple(
        "Welcome to OmniKit",
        OmniBrandIdentity.TAGLINE,
        "OmniKit brings 102 everyday calculators, converters, text tools, image editors, PDF utilities, RNGs, sensors, and productivity timers into one cohesive Android toolkit.",
      ),
      Triple(
        "Organized & Searchable",
        "One app. Endless utilities.",
        "Pin Quick Shortcuts, star Favourite Tools, browse 12 categories, or search instantly by keyword or alias (like '%', 'base64', or 'pdf').",
      ),
      Triple(
        "50 Styles × 32 Colour Themes",
        "More tools. Less hassle.",
        "Customize geometry, glass/brutalist/editorial surface treatments, typography, and OLED or High-Contrast colour palettes completely independently.",
      ),
      Triple(
        "Offline-First & Private",
        "The toolkit for everything.",
        "All core utilities execute locally on your device. No accounts, no tracking, and zero broad storage permissions.",
      ),
    )
  }
  val current = pages[step]
  val stepIcons = remember { listOf(Icons.Default.Verified, Icons.Default.Explore, Icons.Default.Palette, Icons.Default.PrivacyTip) }

  Column(
    modifier = Modifier.fillMaxSize().padding(20.dp),
    verticalArrangement = Arrangement.SpaceBetween,
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Spacer(Modifier.height(12.dp))
    OmniCard(accentColor = MaterialTheme.colorScheme.primary) {
      Column(
        modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Box(
          modifier = Modifier
            .size(84.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(Color(0xFF1D1A4F)),
          contentAlignment = Alignment.Center,
        ) {
          Image(
            painter = painterResource(id = R.drawable.ic_launcher_art_clean),
            contentDescription = "OmniKit Icon",
            modifier = Modifier.size(64.dp),
          )
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          Icon(stepIcons[step], contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
          Text("Step ${step + 1} of ${pages.size}", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
        }
        Text(current.first, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
        Text(current.second, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary, textAlign = TextAlign.Center)
        Text(current.third, style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.onSurfaceVariant)
      }
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
      Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
        pages.indices.forEach { idx ->
          Box(
            modifier = Modifier
              .padding(horizontal = 4.dp)
              .size(if (idx == step) 12.dp else 8.dp)
              .clip(CircleShape)
              .background(if (idx == step) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant),
          )
        }
      }
      if (step == 2) {
        OmniOutlinedButton(onClick = onOpenAppearance, modifier = Modifier.fillMaxWidth()) {
          Icon(Icons.Default.Palette, contentDescription = null)
          Spacer(Modifier.width(6.dp))
          Text("Try Style × Theme Playground")
        }
      }
      Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        if (step > 0) {
          OmniOutlinedButton(onClick = { step-- }, modifier = Modifier.weight(1f)) { Text("Back") }
        } else {
          OmniOutlinedButton(onClick = onFinish, modifier = Modifier.weight(1f)) { Text("Skip") }
        }
        OmniButton(
          onClick = { if (step < pages.lastIndex) step++ else onFinish() },
          modifier = Modifier.weight(1f).testTag("onboarding_next_button"),
        ) {
          Text(if (step < pages.lastIndex) "Next" else "Get Started")
        }
      }
    }
  }
}
