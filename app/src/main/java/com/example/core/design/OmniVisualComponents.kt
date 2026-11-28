package com.example.core.design

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun <T> OmniSegmentedControl(
  options: List<T>,
  selected: T,
  onSelect: (T) -> Unit,
  labelFor: (T) -> String,
  modifier: Modifier = Modifier,
) {
  val style = LocalStyleTokens.current
  val motion = rememberOmniMotion()
  val feedback = rememberOmniFeedback()
  val cs = MaterialTheme.colorScheme
  val shape = RoundedCornerShape(if (style.capsuleButtons) 50.dp else style.buttonCornerRadius)

  Row(
    modifier = modifier
      .fillMaxWidth()
      .clip(shape)
      .background(cs.surfaceVariant.copy(alpha = 0.65f))
      .border(1.dp, LocalSemanticColors.current.border.copy(alpha = 0.5f), shape)
      .padding(4.dp),
    horizontalArrangement = Arrangement.spacedBy(4.dp),
  ) {
    options.forEach { opt ->
      val active = opt == selected
      val bgColor by animateColorAsState(
        targetValue = if (active) cs.primary else Color.Transparent,
        animationSpec = motion.tweenSpec(MotionPreset.QUICK),
        label = "seg_bg",
      )
      val textColor by animateColorAsState(
        targetValue = if (active) cs.onPrimary else cs.onSurfaceVariant,
        animationSpec = motion.tweenSpec(MotionPreset.QUICK),
        label = "seg_fg",
      )
      Box(
        modifier = Modifier
          .weight(1f)
          .clip(shape)
          .background(bgColor)
          .clickable {
            feedback.performTap()
            onSelect(opt)
          }
          .padding(horizontal = 8.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = labelFor(opt),
          style = MaterialTheme.typography.labelLarge,
          fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
          color = textColor,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
  }
}

@Composable
fun OmniEmptyState(
  icon: ImageVector,
  title: String,
  subtitle: String,
  modifier: Modifier = Modifier,
  actionLabel: String? = null,
  onAction: (() -> Unit)? = null,
) {
  val cs = MaterialTheme.colorScheme
  OmniCard(modifier = modifier) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(vertical = 14.dp, horizontal = 8.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Box(
        modifier = Modifier.size(72.dp),
        contentAlignment = Alignment.Center,
      ) {
        Canvas(modifier = Modifier.matchParentSize()) {
          drawCircle(
            color = cs.primary.copy(alpha = 0.12f),
            radius = size.minDimension * 0.48f,
          )
          drawCircle(
            color = cs.primary.copy(alpha = 0.30f),
            radius = size.minDimension * 0.48f,
            style = Stroke(width = 1.5.dp.toPx()),
          )
        }
        Icon(
          imageVector = icon,
          contentDescription = title,
          tint = cs.primary,
          modifier = Modifier.size(32.dp),
        )
      }
      Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        textAlign = TextAlign.Center,
      )
      Text(
        text = subtitle,
        style = MaterialTheme.typography.bodySmall,
        color = cs.onSurfaceVariant,
        textAlign = TextAlign.Center,
      )
      if (actionLabel != null && onAction != null) {
        OmniButton(onClick = onAction) {
          Text(actionLabel)
        }
      }
    }
  }
}

@Composable
fun OmniLoadingCard(
  message: String,
  modifier: Modifier = Modifier,
) {
  val cs = MaterialTheme.colorScheme
  OmniCard(modifier = modifier) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      CircularProgressIndicator(
        modifier = Modifier.size(26.dp),
        strokeWidth = 2.8.dp,
        color = cs.primary,
      )
      Column(modifier = Modifier.weight(1f)) {
        Text("Processing Locally", style = MaterialTheme.typography.labelLarge, color = cs.primary)
        Text(message, style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
      }
    }
  }
}

enum class OmniBannerKind { INFO, SUCCESS, WARNING, ERROR }

@Composable
fun OmniBannerCard(
  title: String,
  message: String,
  kind: OmniBannerKind,
  modifier: Modifier = Modifier,
  actionLabel: String? = null,
  onAction: (() -> Unit)? = null,
) {
  val sem = LocalSemanticColors.current
  val errorColor = MaterialTheme.colorScheme.error
  val (accent, icon) = when (kind) {
    OmniBannerKind.INFO -> sem.info to Icons.Default.Info
    OmniBannerKind.SUCCESS -> sem.success to Icons.Default.CheckCircle
    OmniBannerKind.WARNING -> sem.warning to Icons.Default.WarningAmber
    OmniBannerKind.ERROR -> errorColor to Icons.Default.ErrorOutline
  }

  OmniCard(accentColor = accent, modifier = modifier) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.Top,
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Icon(icon, contentDescription = kind.name, tint = accent, modifier = Modifier.size(22.dp))
      Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = accent)
        Text(message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
        if (actionLabel != null && onAction != null) {
          Spacer(Modifier.height(4.dp))
          OmniOutlinedButton(onClick = onAction) {
            Text(actionLabel)
          }
        }
      }
    }
  }
}

@Composable
fun OmniToolHintBanner(
  visible: Boolean,
  tip: String,
  onDismiss: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val cs = MaterialTheme.colorScheme
  val motion = rememberOmniMotion()
  AnimatedVisibility(
    visible = visible,
    enter = fadeIn(motion.tweenSpec(MotionPreset.STANDARD)) + expandVertically(),
    exit = fadeOut(motion.tweenSpec(MotionPreset.QUICK)) + shrinkVertically(),
    modifier = modifier,
  ) {
    OmniCard(
      accentColor = LocalSemanticColors.current.info,
      padding = 12.dp,
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Icon(
          Icons.Default.Lightbulb,
          contentDescription = "Helpful tip",
          tint = LocalSemanticColors.current.info,
          modifier = Modifier.size(20.dp),
        )
        Text(
          text = tip,
          style = MaterialTheme.typography.bodySmall,
          color = cs.onSurface,
          modifier = Modifier.weight(1f),
        )
        IconButton(onClick = onDismiss, modifier = Modifier.size(32.dp)) {
          Icon(Icons.Default.Close, contentDescription = "Dismiss tip", modifier = Modifier.size(16.dp))
        }
      }
    }
  }
}

@Composable
fun OmniProgressRing(
  progress: Float,
  modifier: Modifier = Modifier,
  size: Dp = 180.dp,
  strokeWidth: Dp = 12.dp,
  activeColor: Color = MaterialTheme.colorScheme.primary,
  trackColor: Color = MaterialTheme.colorScheme.surfaceVariant,
  centerContent: @Composable BoxScope.() -> Unit,
) {
  val motion = rememberOmniMotion()
  val clamped = progress.coerceIn(0f, 1f)
  val animatedProgress by animateFloatAsState(
    targetValue = clamped,
    animationSpec = motion.tweenSpec(MotionPreset.STANDARD),
    label = "progress_ring",
  )

  Box(
    modifier = modifier.size(size),
    contentAlignment = Alignment.Center,
  ) {
    Canvas(modifier = Modifier.matchParentSize().padding(strokeWidth / 2)) {
      val sw = strokeWidth.toPx()
      drawArc(
        color = trackColor,
        startAngle = 0f,
        sweepAngle = 360f,
        useCenter = false,
        style = Stroke(width = sw, cap = StrokeCap.Round),
      )
      drawArc(
        color = activeColor,
        startAngle = -90f,
        sweepAngle = 360f * animatedProgress,
        useCenter = false,
        style = Stroke(width = sw, cap = StrokeCap.Round),
      )
    }
    centerContent()
  }
}

@Immutable
data class DonutSlice(
  val label: String,
  val value: Double,
  val color: Color,
  val formattedValue: String,
)

@Composable
fun OmniDonutChart(
  slices: List<DonutSlice>,
  centerTitle: String,
  centerSubtitle: String,
  modifier: Modifier = Modifier,
  ringSize: Dp = 136.dp,
) {
  val motion = rememberOmniMotion()
  val total = slices.sumOf { it.value.coerceAtLeast(0.0) }
  val sweepFactor by animateFloatAsState(
    targetValue = if (total > 0.0) 1f else 0f,
    animationSpec = motion.tweenSpec(MotionPreset.EXPRESSIVE),
    label = "donut_sweep",
  )
  val trackColor = MaterialTheme.colorScheme.surfaceVariant

  Row(
    modifier = modifier.fillMaxWidth(),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    Box(
      modifier = Modifier.size(ringSize),
      contentAlignment = Alignment.Center,
    ) {
      Canvas(modifier = Modifier.matchParentSize().padding(12.dp)) {
        val sw = 18.dp.toPx()
        if (total <= 0.0) {
          drawCircle(trackColor, style = Stroke(sw))
        } else {
          var startAngle = -90f
          slices.forEach { slice ->
            val fraction = (slice.value.coerceAtLeast(0.0) / total).toFloat()
            val sweep = fraction * 360f * sweepFactor
            if (sweep > 0.5f) {
              drawArc(
                color = slice.color,
                startAngle = startAngle,
                sweepAngle = (sweep - 1.5f).coerceAtLeast(1f),
                useCenter = false,
                style = Stroke(width = sw, cap = StrokeCap.Butt),
              )
            }
            startAngle += sweep
          }
        }
      }
      Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
          text = centerTitle,
          style = OmniTextStyles.tabularTitle(MaterialTheme.typography.titleSmall),
          color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
          text = centerSubtitle,
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }

    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
      slices.forEach { slice ->
        val pct = if (total > 0.0) (slice.value.coerceAtLeast(0.0) / total) * 100.0 else 0.0
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
            Box(
              modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(slice.color),
            )
            Spacer(Modifier.width(8.dp))
            Text(
              text = slice.label,
              style = MaterialTheme.typography.bodySmall,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
          Spacer(Modifier.width(6.dp))
          Text(
            text = "${slice.formattedValue} (${"%.0f".format(pct)}%)",
            style = OmniTextStyles.tabularBody(MaterialTheme.typography.labelMedium),
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
          )
        }
      }
    }
  }
}

@Immutable
data class BarDatum(
  val label: String,
  val value: Double,
  val formattedValue: String,
  val color: Color,
)

@Composable
fun OmniBarChart(
  bars: List<BarDatum>,
  modifier: Modifier = Modifier,
) {
  val motion = rememberOmniMotion()
  val maxVal = (bars.maxOfOrNull { it.value.coerceAtLeast(0.0) } ?: 1.0).coerceAtLeast(1e-9)
  val track = MaterialTheme.colorScheme.surfaceVariant

  Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
    bars.forEach { bar ->
      val fraction by animateFloatAsState(
        targetValue = (bar.value.coerceAtLeast(0.0) / maxVal).toFloat().coerceIn(0f, 1f),
        animationSpec = motion.tweenSpec(MotionPreset.STANDARD),
        label = "bar_${bar.label}",
      )
      Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
          Text(bar.label, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
          Text(
            bar.formattedValue,
            style = OmniTextStyles.tabularBody(MaterialTheme.typography.labelMedium),
            color = bar.color,
            fontWeight = FontWeight.Bold,
          )
        }
        Canvas(
          modifier = Modifier
            .fillMaxWidth()
            .height(10.dp)
            .clip(RoundedCornerShape(5.dp)),
        ) {
          drawRect(track, Offset.Zero, Size(size.width, size.height))
          drawRect(bar.color, Offset.Zero, Size(size.width * fraction, size.height))
        }
      }
    }
  }
}

@Composable
fun OmniAnimatedResultText(
  text: String,
  modifier: Modifier = Modifier,
  style: androidx.compose.ui.text.TextStyle = OmniTextStyles.tabularDisplay(MaterialTheme.typography.headlineSmall),
  color: Color = MaterialTheme.colorScheme.primary,
) {
  val motion = rememberOmniMotion()
  AnimatedContent(
    targetState = text,
    transitionSpec = {
      if (motion.isReduced) {
        fadeIn(motion.tweenSpec(MotionPreset.QUICK)).togetherWith(fadeOut(motion.tweenSpec(MotionPreset.QUICK)))
      } else {
        (fadeIn(motion.tweenSpec(MotionPreset.QUICK)) + scaleIn(initialScale = 0.96f))
          .togetherWith(fadeOut(motion.tweenSpec(MotionPreset.QUICK)))
      }
    },
    modifier = modifier,
    label = "animated_result",
  ) { value ->
    Text(text = value, style = style, color = color)
  }
}
