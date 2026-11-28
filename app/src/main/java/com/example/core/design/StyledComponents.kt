package com.example.core.design

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.core.content.FileProvider
import java.io.File
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

fun copyToClipboard(context: Context, label: String, text: String) {
  val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
  cm.setPrimaryClip(ClipData.newPlainText(label, text))
  Toast.makeText(context, "Copied to clipboard", Toast.LENGTH_SHORT).show()
}

fun shareTextContent(context: Context, subject: String, text: String) {
  if (text.isBlank()) {
    Toast.makeText(context, "Nothing to share", Toast.LENGTH_SHORT).show()
    return
  }
  val intent = Intent(Intent.ACTION_SEND).apply {
    type = "text/plain"
    putExtra(Intent.EXTRA_SUBJECT, subject)
    putExtra(Intent.EXTRA_TEXT, text)
  }
  context.startActivity(Intent.createChooser(intent, subject).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
}

fun shareFileBytes(
  context: Context,
  fileName: String,
  mimeType: String,
  bytes: ByteArray,
  subject: String = fileName,
) {
  runCatching {
    val dir = File(context.cacheDir, "exports").apply { mkdirs() }
    val safeName = fileName.replace(Regex("[^a-zA-Z0-9._-]"), "_")
    val outFile = File(dir, safeName)
    outFile.writeBytes(bytes)
    val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", outFile)
    val intent = Intent(Intent.ACTION_SEND).apply {
      type = mimeType
      putExtra(Intent.EXTRA_SUBJECT, subject)
      putExtra(Intent.EXTRA_STREAM, uri)
      addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    context.startActivity(Intent.createChooser(intent, subject).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
  }.onFailure {
    Toast.makeText(context, "Could not share file: ${it.message}", Toast.LENGTH_SHORT).show()
  }
}

@Composable
fun rememberHapticTrigger(): () -> Unit {
  val feedback = rememberOmniFeedback()
  return { feedback.performTap() }
}

@Composable
fun OmniScreenBackground(
  modifier: Modifier = Modifier,
  content: @Composable () -> Unit,
) {
  val style = LocalStyleTokens.current
  val cs = MaterialTheme.colorScheme
  val sem = LocalSemanticColors.current

  Box(
    modifier = modifier
      .fillMaxSize()
      .background(cs.background),
  ) {
    if (style.backgroundPattern != BackgroundPattern.NONE && !sem.isOled) {
      Canvas(modifier = Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        when (style.backgroundPattern) {
          BackgroundPattern.DOT_GRID -> {
            val step = 28.dp.toPx()
            val c = cs.onBackground.copy(alpha = 0.08f)
            var x = step / 2
            while (x < w) {
              var y = step / 2
              while (y < h) {
                drawCircle(c, radius = 1.5.dp.toPx(), center = Offset(x, y))
                y += step
              }
              x += step
            }
          }
          BackgroundPattern.BLUEPRINT_GRID -> {
            val step = 24.dp.toPx()
            val c = cs.primary.copy(alpha = 0.12f)
            var x = 0f
            while (x < w) {
              drawLine(c, Offset(x, 0f), Offset(x, h), strokeWidth = 1f)
              x += step
            }
            var y = 0f
            while (y < h) {
              drawLine(c, Offset(0f, y), Offset(w, y), strokeWidth = 1f)
              y += step
            }
          }
          BackgroundPattern.NOTEBOOK_RULED -> {
            val step = 30.dp.toPx()
            val lineColor = cs.primary.copy(alpha = 0.10f)
            var y = step * 2
            while (y < h) {
              drawLine(lineColor, Offset(0f, y), Offset(w, y), strokeWidth = 1.2f)
              y += step
            }
            drawLine(cs.tertiary.copy(alpha = 0.25f), Offset(32.dp.toPx(), 0f), Offset(32.dp.toPx(), h), strokeWidth = 2f)
          }
          BackgroundPattern.SCANLINES -> {
            val step = 6.dp.toPx()
            val lineColor = cs.primary.copy(alpha = 0.06f)
            var y = 0f
            while (y < h) {
              drawLine(lineColor, Offset(0f, y), Offset(w, y), strokeWidth = 1.5f)
              y += step
            }
          }
          BackgroundPattern.AURORA_WAVE -> {
            drawRect(
              brush = Brush.radialGradient(
                colors = listOf(cs.primary.copy(alpha = 0.14f), Color.Transparent),
                center = Offset(w * 0.2f, h * 0.15f),
                radius = w * 0.8f,
              ),
            )
            drawRect(
              brush = Brush.radialGradient(
                colors = listOf(cs.tertiary.copy(alpha = 0.14f), Color.Transparent),
                center = Offset(w * 0.85f, h * 0.65f),
                radius = w * 0.75f,
              ),
            )
          }
          BackgroundPattern.VAPORWAVE_HORIZON -> {
            drawRect(
              brush = Brush.verticalGradient(
                listOf(cs.primary.copy(alpha = 0.14f), Color.Transparent, cs.secondary.copy(alpha = 0.16f)),
              ),
            )
            val step = 40.dp.toPx()
            var y = h * 0.55f
            while (y < h) {
              drawLine(cs.secondary.copy(alpha = 0.15f), Offset(0f, y), Offset(w, y), strokeWidth = 1.2f)
              y += step
            }
          }
          BackgroundPattern.BAUHAUS_SHAPES -> {
            drawCircle(cs.primary.copy(alpha = 0.08f), radius = w * 0.28f, center = Offset(w * 0.9f, h * 0.12f))
            drawRect(cs.tertiary.copy(alpha = 0.07f), topLeft = Offset(0f, h * 0.78f), size = Size(w * 0.35f, h * 0.22f))
          }
          BackgroundPattern.MEMPHIS_GEO -> {
            val c1 = cs.primary.copy(alpha = 0.10f)
            val c2 = cs.secondary.copy(alpha = 0.10f)
            drawCircle(c1, radius = 26.dp.toPx(), center = Offset(w * 0.15f, h * 0.18f), style = Stroke(4.dp.toPx()))
            drawCircle(c2, radius = 16.dp.toPx(), center = Offset(w * 0.85f, h * 0.3f))
            drawRect(c1, topLeft = Offset(w * 0.75f, h * 0.82f), size = Size(44.dp.toPx(), 44.dp.toPx()))
          }
          BackgroundPattern.PIXEL_CHECKER -> {
            val cell = 24.dp.toPx()
            val c = cs.onBackground.copy(alpha = 0.03f)
            var ix = 0
            var x = 0f
            while (x < w) {
              var iy = 0
              var y = 0f
              while (y < h) {
                if ((ix + iy) % 2 == 0) drawRect(c, Offset(x, y), Size(cell, cell))
                y += cell
                iy++
              }
              x += cell
              ix++
            }
          }
          BackgroundPattern.ART_DECO_FRAMES -> {
            val c = cs.primary.copy(alpha = 0.14f)
            val pad = 12.dp.toPx()
            drawRect(c, Offset(pad, pad), Size(w - pad * 2, h - pad * 2), style = Stroke(2f))
            drawRect(c, Offset(pad * 2, pad * 2), Size(w - pad * 4, h - pad * 4), style = Stroke(1f))
          }
          BackgroundPattern.CHALK_DUST -> {
            drawRect(
              brush = Brush.radialGradient(
                listOf(cs.onBackground.copy(alpha = 0.05f), Color.Transparent),
                center = Offset(w * 0.5f, h * 0.3f),
                radius = w * 0.9f,
              ),
            )
          }
          BackgroundPattern.NONE -> Unit
        }
      }
    }
    content()
  }
}

@Composable
fun OmniCard(
  modifier: Modifier = Modifier,
  onClick: (() -> Unit)? = null,
  accentColor: Color? = null,
  padding: Dp? = null,
  content: @Composable ColumnScope.() -> Unit,
) {
  val style = LocalStyleTokens.current
  val motion = rememberOmniMotion()
  val feedback = rememberOmniFeedback()
  val density = LocalAppearanceConfig.current.densityMode.scale
  val cs = MaterialTheme.colorScheme
  val sem = LocalSemanticColors.current
  val shape = RoundedCornerShape(style.cardCornerRadius)
  val effectivePadding = padding ?: (style.cardPadding * density)

  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()
  val pressScale by animateFloatAsState(
    targetValue = if (onClick != null) motion.pressScaleTarget(isPressed) else 1f,
    animationSpec = motion.springSpec(bouncy = false),
    label = "card_press_scale",
  )

  val containerColor = when (style.surfaceTreatment) {
    SurfaceTreatment.WIREFRAME_OUTLINE -> Color.Transparent
    SurfaceTreatment.TRANSLUCENT_GLASS,
    SurfaceTreatment.LIQUID_REFRACTION,
    SurfaceTreatment.FROSTED_ACRYLIC -> cs.surface.copy(alpha = style.surfaceAlpha)
    SurfaceTreatment.METRO_BLOCK -> (accentColor ?: cs.primaryContainer).copy(alpha = 0.92f)
    SurfaceTreatment.TERMINAL_BLOCK -> cs.surfaceVariant.copy(alpha = 0.85f)
    SurfaceTreatment.CHROME_METALLIC -> cs.surfaceVariant
    else -> cs.surface
  }

  val borderColor = when {
    style.glowStrength > 0.5f -> (accentColor ?: cs.primary).copy(alpha = 0.85f)
    style.surfaceTreatment == SurfaceTreatment.HARD_BRUTALIST -> cs.onBackground
    style.surfaceTreatment == SurfaceTreatment.WIREFRAME_OUTLINE -> accentColor ?: cs.primary
    style.surfaceTreatment == SurfaceTreatment.TRANSLUCENT_GLASS ||
      style.surfaceTreatment == SurfaceTreatment.LIQUID_REFRACTION -> Color.White.copy(alpha = 0.30f)
    style.surfaceTreatment == SurfaceTreatment.CHALK_MATTE -> cs.onSurface.copy(alpha = 0.4f)
    else -> sem.border
  }

  val borderStroke = if (style.borderWidth > 0.dp) BorderStroke(style.borderWidth, borderColor) else null

  Box(
    modifier = modifier.graphicsLayer {
      scaleX = pressScale
      scaleY = pressScale
    },
  ) {
    if (style.hardShadowOffset > 0.dp) {
      Box(
        modifier = Modifier
          .matchParentSize()
          .offset(x = style.hardShadowOffset, y = style.hardShadowOffset)
          .background(cs.onBackground, shape),
      )
    }

    val clickableModifier = if (onClick != null) {
      Modifier.clickable(
        interactionSource = interactionSource,
        indication = androidx.compose.foundation.LocalIndication.current,
      ) {
        feedback.performTap()
        onClick()
      }
    } else {
      Modifier
    }

    val elevationModifier = if (style.cardElevation > 0.dp && style.hardShadowOffset == 0.dp) {
      Modifier.shadow(
        elevation = style.cardElevation,
        shape = shape,
        ambientColor = if (style.glowStrength > 0f) cs.primary else Color.Black,
        spotColor = if (style.glowStrength > 0f) cs.primary else Color.Black,
      )
    } else {
      Modifier
    }

    Surface(
      modifier = Modifier
        .fillMaxWidth()
        .then(elevationModifier)
        .clip(shape)
        .then(clickableModifier)
        .drawBehind {
          when (style.surfaceTreatment) {
            SurfaceTreatment.CHROME_METALLIC -> {
              drawRect(
                brush = Brush.linearGradient(
                  listOf(Color.White.copy(alpha = 0.16f), Color.Transparent, cs.primary.copy(alpha = 0.09f)),
                ),
              )
            }
            SurfaceTreatment.LIQUID_REFRACTION,
            SurfaceTreatment.TRANSLUCENT_GLASS -> {
              drawRect(
                brush = Brush.linearGradient(
                  listOf(Color.White.copy(alpha = 0.22f), Color.Transparent),
                  start = Offset(0f, 0f),
                  end = Offset(size.width * 0.65f, size.height * 0.65f),
                ),
              )
            }
            SurfaceTreatment.NEUMORPHIC_RAISED,
            SurfaceTreatment.INFLATED_CLAY -> {
              drawRect(
                brush = Brush.verticalGradient(
                  listOf(Color.White.copy(alpha = 0.14f), Color.Transparent, Color.Black.copy(alpha = 0.06f)),
                ),
              )
            }
            SurfaceTreatment.GRADIENT_GLOW -> {
              drawRect(
                brush = Brush.radialGradient(
                  colors = listOf((accentColor ?: cs.primary).copy(alpha = 0.12f), Color.Transparent),
                  center = Offset(size.width * 0.85f, 0f),
                  radius = size.maxDimension * 0.65f,
                ),
              )
            }
            SurfaceTreatment.CHALK_MATTE -> {
              drawRoundRect(
                color = cs.onSurface.copy(alpha = 0.25f),
                style = Stroke(width = 2f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f))),
              )
            }
            else -> Unit
          }
        },
      shape = shape,
      color = containerColor,
      border = borderStroke,
      tonalElevation = if (style.surfaceTreatment == SurfaceTreatment.SOLID) 2.dp else 0.dp,
    ) {
      Column(modifier = Modifier.fillMaxWidth()) {
        if (style.showDecorativeAccentBar) {
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .height(4.dp)
              .background(accentColor ?: cs.primary),
          )
        }
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(effectivePadding),
          content = content,
        )
      }
    }
  }
}

@Composable
fun OmniButton(
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  enabled: Boolean = true,
  contentPadding: PaddingValues = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
  content: @Composable RowScope.() -> Unit,
) {
  val style = LocalStyleTokens.current
  val motion = rememberOmniMotion()
  val feedback = rememberOmniFeedback()
  val cs = MaterialTheme.colorScheme
  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()
  val pressScale by animateFloatAsState(
    targetValue = if (enabled) motion.pressScaleTarget(isPressed) else 1f,
    animationSpec = motion.springSpec(bouncy = false),
    label = "btn_press_scale",
  )

  val shape = RoundedCornerShape(if (style.capsuleButtons) 50.dp else style.buttonCornerRadius)
  val border = if (style.surfaceTreatment == SurfaceTreatment.HARD_BRUTALIST) {
    BorderStroke(2.dp, cs.onBackground)
  } else if (style.borderWidth > 0.dp && style.surfaceTreatment == SurfaceTreatment.WIREFRAME_OUTLINE) {
    BorderStroke(style.borderWidth, cs.primary)
  } else {
    null
  }

  Button(
    onClick = {
      feedback.performTap()
      onClick()
    },
    interactionSource = interactionSource,
    modifier = modifier
      .graphicsLayer {
        scaleX = pressScale
        scaleY = pressScale
      }
      .then(
        if (style.hardShadowOffset > 0.dp) {
          Modifier.drawBehind {
            val o = (style.hardShadowOffset * 0.7f).toPx()
            drawRect(cs.onBackground, topLeft = Offset(o, o), size = size)
          }
        } else {
          Modifier
        },
      ),
    enabled = enabled,
    shape = shape,
    border = border,
    colors = ButtonDefaults.buttonColors(
      containerColor = if (style.surfaceTreatment == SurfaceTreatment.WIREFRAME_OUTLINE) Color.Transparent else cs.primary,
      contentColor = if (style.surfaceTreatment == SurfaceTreatment.WIREFRAME_OUTLINE) cs.primary else cs.onPrimary,
    ),
    contentPadding = contentPadding,
    content = content,
  )
}

@Composable
fun OmniOutlinedButton(
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  enabled: Boolean = true,
  content: @Composable RowScope.() -> Unit,
) {
  val style = LocalStyleTokens.current
  val motion = rememberOmniMotion()
  val feedback = rememberOmniFeedback()
  val cs = MaterialTheme.colorScheme
  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()
  val pressScale by animateFloatAsState(
    targetValue = if (enabled) motion.pressScaleTarget(isPressed) else 1f,
    animationSpec = motion.springSpec(bouncy = false),
    label = "outlined_btn_press_scale",
  )

  val shape = RoundedCornerShape(if (style.capsuleButtons) 50.dp else style.buttonCornerRadius)
  OutlinedButton(
    onClick = {
      feedback.performTap()
      onClick()
    },
    interactionSource = interactionSource,
    modifier = modifier.graphicsLayer {
      scaleX = pressScale
      scaleY = pressScale
    },
    enabled = enabled,
    shape = shape,
    border = BorderStroke(maxOf(1.dp, style.borderWidth), cs.primary.copy(alpha = 0.75f)),
    content = content,
  )
}

@Composable
fun OmniIconFrame(
  icon: ImageVector,
  contentDescription: String?,
  modifier: Modifier = Modifier,
  tint: Color = MaterialTheme.colorScheme.primary,
  size: Dp = 42.dp,
) {
  val style = LocalStyleTokens.current
  val shape = RoundedCornerShape(style.iconFrameCorner)
  val bg = if (style.iconFrameFilled) tint.copy(alpha = 0.15f) else Color.Transparent
  val borderModifier = if (!style.iconFrameFilled || style.borderWidth > 0.dp) {
    Modifier.border(maxOf(1.dp, style.borderWidth), tint.copy(alpha = 0.55f), shape)
  } else {
    Modifier
  }

  Box(
    modifier = modifier
      .size(size)
      .clip(shape)
      .background(bg)
      .then(borderModifier),
    contentAlignment = Alignment.Center,
  ) {
    Icon(
      imageVector = icon,
      contentDescription = contentDescription,
      tint = tint,
      modifier = Modifier.size(size * 0.54f),
    )
  }
}

@Composable
fun OmniSectionHeader(
  title: String,
  subtitle: String? = null,
  action: (@Composable () -> Unit)? = null,
) {
  val style = LocalStyleTokens.current
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = if (style.uppercaseHeaders) title.uppercase() else title,
        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
        color = MaterialTheme.colorScheme.onBackground,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      if (!subtitle.isNullOrBlank()) {
        Text(
          text = subtitle,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
    action?.invoke()
  }
}

@Composable
fun OmniCopyRow(
  label: String,
  value: String,
  modifier: Modifier = Modifier,
  isMonospace: Boolean = false,
  onShare: (() -> Unit)? = null,
  onExport: (() -> Unit)? = null,
) {
  val context = LocalContext.current
  val feedback = rememberOmniFeedback()
  val sem = LocalSemanticColors.current
  val cs = MaterialTheme.colorScheme
  var copied by remember(value) { mutableStateOf(false) }

  LaunchedEffect(copied) {
    if (copied) {
      delay(1500L)
      copied = false
    }
  }

  val tintColor by animateColorAsState(
    targetValue = if (copied) sem.success else cs.primary,
    label = "copy_row_tint",
  )

  Row(
    modifier = modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(LocalStyleTokens.current.inputCornerRadius))
      .background(cs.surfaceVariant.copy(alpha = 0.55f))
      .padding(horizontal = 12.dp, vertical = 10.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Column(modifier = Modifier.weight(1f)) {
      Text(label, style = MaterialTheme.typography.labelSmall, color = cs.onSurfaceVariant)
      Spacer(Modifier.height(2.dp))
      Text(
        text = value,
        style = if (isMonospace) OmniTextStyles.monoCode(MaterialTheme.typography.bodyMedium)
        else OmniTextStyles.tabularBody(MaterialTheme.typography.bodyMedium),
        color = cs.onSurface,
      )
    }
    Row(verticalAlignment = Alignment.CenterVertically) {
      if (onShare != null) {
        IconButton(
          onClick = {
            feedback.performTap()
            onShare()
          },
        ) {
          Icon(Icons.Default.Share, contentDescription = "Share $label", tint = cs.primary)
        }
      }
      if (onExport != null) {
        IconButton(
          onClick = {
            feedback.performTap()
            onExport()
          },
        ) {
          Icon(Icons.Default.Download, contentDescription = "Export $label", tint = cs.primary)
        }
      }
      IconButton(
        onClick = {
          feedback.performSuccess()
          copyToClipboard(context, label, value)
          copied = true
        },
        modifier = Modifier.testTag("copy_${label.lowercase().replace(' ', '_')}"),
      ) {
        AnimatedContent(
          targetState = copied,
          transitionSpec = { (fadeIn() + scaleIn(initialScale = 0.8f)).togetherWith(fadeOut() + scaleOut(targetScale = 0.8f)) },
          label = "copy_check_icon",
        ) { isCopied ->
          Icon(
            imageVector = if (isCopied) Icons.Default.Check else Icons.Default.ContentCopy,
            contentDescription = if (isCopied) "$label copied" else "Copy $label",
            tint = tintColor,
          )
        }
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OmniToolScaffold(
  title: String,
  onBack: () -> Unit,
  isFavourite: Boolean? = null,
  onToggleFavourite: (() -> Unit)? = null,
  actions: @Composable RowScope.() -> Unit = {},
  content: @Composable (PaddingValues) -> Unit,
) {
  val style = LocalStyleTokens.current
  val motion = rememberOmniMotion()
  val feedback = rememberOmniFeedback()
  val cs = MaterialTheme.colorScheme
  val favScale by animateFloatAsState(
    targetValue = if (isFavourite == true && !motion.isReduced) 1.15f else 1f,
    animationSpec = motion.springSpec(bouncy = true),
    label = "fav_star_scale",
  )

  OmniScreenBackground {
    Scaffold(
      containerColor = Color.Transparent,
      contentWindowInsets = WindowInsets(0, 0, 0, 0),
      topBar = {
        TopAppBar(
          title = {
            Text(
              text = if (style.uppercaseHeaders) title.uppercase() else title,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              style = MaterialTheme.typography.titleLarge,
            )
          },
          navigationIcon = {
            IconButton(
              onClick = {
                feedback.performTap()
                onBack()
              },
              modifier = Modifier.testTag("nav_back_button"),
            ) {
              Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
          },
          actions = {
            actions()
            if (isFavourite != null && onToggleFavourite != null) {
              IconButton(
                onClick = {
                  feedback.performSuccess()
                  onToggleFavourite()
                },
                modifier = Modifier.testTag("toggle_favourite_button"),
              ) {
                Icon(
                  imageVector = if (isFavourite) Icons.Filled.Star else Icons.Outlined.StarBorder,
                  contentDescription = if (isFavourite) "Remove from favourites" else "Add to favourites",
                  tint = if (isFavourite) cs.primary else cs.onSurfaceVariant,
                  modifier = Modifier.scale(favScale),
                )
              }
            }
          },
          colors = TopAppBarDefaults.topAppBarColors(
            containerColor = cs.surface.copy(alpha = if (style.surfaceAlpha < 1f) 0.85f else 1f),
            titleContentColor = cs.onSurface,
          ),
        )
      },
      content = content,
    )
  }
}
