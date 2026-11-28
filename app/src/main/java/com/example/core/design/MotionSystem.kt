package com.example.core.design

import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Build
import android.provider.Settings
import android.view.HapticFeedbackConstants
import android.view.View
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.TweenSpec
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.core.personalization.MotionCustomizationConfig

val LocalMotionConfig = staticCompositionLocalOf { MotionCustomizationConfig() }

fun isSystemAnimatorDisabled(context: Context): Boolean = runCatching {
  Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f
}.getOrDefault(false)

object OmniSpacing {
  val xs: Dp = 4.dp
  val sm: Dp = 8.dp
  val md: Dp = 12.dp
  val lg: Dp = 16.dp
  val xl: Dp = 24.dp
  val xxl: Dp = 32.dp
  val section: Dp = 16.dp
  val screen: Dp = 16.dp
}

object OmniElevation {
  val none: Dp = 0.dp
  val subtle: Dp = 2.dp
  val medium: Dp = 6.dp
  val floating: Dp = 10.dp
}

enum class HapticIntensity(val label: String) {
  LIGHT("Light"),
  MEDIUM("Medium"),
  STRONG("Strong"),
}

enum class MotionPreset(val baseDurationMs: Int) {
  QUICK(130),
  STANDARD(220),
  EXPRESSIVE(340),
  SPRING(280),
  SLOW(460),
  AMBIENT(3200),
  REDUCED(110),
  MINIMAL(0),
}

enum class MotionPersonality(
  val label: String,
  val dampingRatio: Float,
  val stiffness: Float,
  val durationScale: Float,
  val easing: Easing,
  val pressScale: Float,
) {
  FLUID_ORGANIC(
    label = "Fluid Organic",
    dampingRatio = 0.72f,
    stiffness = Spring.StiffnessMediumLow,
    durationScale = 1.08f,
    easing = CubicBezierEasing(0.22f, 1.0f, 0.36f, 1.0f),
    pressScale = 0.965f,
  ),
  SNAPPY_TACTILE(
    label = "Snappy Tactile",
    dampingRatio = 0.62f,
    stiffness = Spring.StiffnessMedium,
    durationScale = 0.92f,
    easing = CubicBezierEasing(0.18f, 0.89f, 0.32f, 1.15f),
    pressScale = 0.955f,
  ),
  PRECISE_MINIMAL(
    label = "Precise Minimal",
    dampingRatio = Spring.DampingRatioNoBouncy,
    stiffness = 2200f,
    durationScale = 0.80f,
    easing = FastOutSlowInEasing,
    pressScale = 0.985f,
  ),
  MECHANICAL_TERMINAL(
    label = "Mechanical Terminal",
    dampingRatio = Spring.DampingRatioNoBouncy,
    stiffness = Spring.StiffnessHigh,
    durationScale = 0.68f,
    easing = LinearEasing,
    pressScale = 0.98f,
  ),
  ENERGETIC_ARCADE(
    label = "Energetic Arcade",
    dampingRatio = 0.56f,
    stiffness = Spring.StiffnessMedium,
    durationScale = 0.95f,
    easing = CubicBezierEasing(0.2f, 1.1f, 0.35f, 1.0f),
    pressScale = 0.95f,
  ),
  EDITORIAL_GRACEFUL(
    label = "Editorial Graceful",
    dampingRatio = 0.86f,
    stiffness = Spring.StiffnessLow,
    durationScale = 1.15f,
    easing = CubicBezierEasing(0.25f, 0.8f, 0.25f, 1.0f),
    pressScale = 0.98f,
  ),
}

@Immutable
data class ResolvedMotion(
  val intensity: AnimationIntensity,
  val personality: MotionPersonality,
  val config: MotionCustomizationConfig = MotionCustomizationConfig(intensity = intensity),
) {
  val isInstant: Boolean get() = intensity == AnimationIntensity.MINIMAL
  val isReduced: Boolean get() = intensity == AnimationIntensity.REDUCED || isInstant

  fun durationMs(preset: MotionPreset): Int {
    if (isInstant || preset == MotionPreset.MINIMAL) return 0
    val raw = when (intensity) {
      AnimationIntensity.REDUCED -> minOf(preset.baseDurationMs, MotionPreset.REDUCED.baseDurationMs) * 0.85f
      else -> preset.baseDurationMs * intensity.multiplier * personality.durationScale
    }
    return raw.toInt().coerceIn(0, 6000)
  }

  fun <T> tweenSpec(preset: MotionPreset = MotionPreset.STANDARD): TweenSpec<T> =
    tween(
      durationMillis = durationMs(preset),
      easing = if (isReduced) FastOutSlowInEasing else personality.easing,
    )

  fun <T> springSpec(bouncy: Boolean = true): SpringSpec<T> {
    if (isReduced) {
      return spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessHigh)
    }
    val damping = if (bouncy) personality.dampingRatio else Spring.DampingRatioNoBouncy
    return spring(dampingRatio = damping, stiffness = personality.stiffness)
  }

  fun pressScaleTarget(isPressed: Boolean): Float {
    if (!isPressed || isInstant || !config.pressAnimationsEnabled || !config.buttonFeedbackEnabled) return 1f
    if (intensity == AnimationIntensity.REDUCED) return 0.99f
    return personality.pressScale
  }

  fun navEnterTransition(isPop: Boolean = false): EnterTransition {
    if (isInstant || !config.screenTransitionsEnabled) return EnterTransition.None
    val dur = durationMs(MotionPreset.STANDARD)
    if (intensity == AnimationIntensity.REDUCED) {
      return fadeIn(tween(dur))
    }
    val slideOffsetFactor = if (isPop) -5 else 5
    return fadeIn(tween(dur, easing = personality.easing)) +
      slideInHorizontally(tween(dur, easing = personality.easing)) { fullWidth -> fullWidth / slideOffsetFactor } +
      if (!isPop && intensity == AnimationIntensity.FULL) {
        scaleIn(initialScale = 0.97f, animationSpec = tween(dur, easing = personality.easing))
      } else {
        EnterTransition.None
      }
  }

  fun navExitTransition(isPop: Boolean = false): ExitTransition {
    if (isInstant || !config.screenTransitionsEnabled) return ExitTransition.None
    val dur = durationMs(MotionPreset.QUICK)
    if (intensity == AnimationIntensity.REDUCED) {
      return fadeOut(tween(dur))
    }
    val slideOffsetFactor = if (isPop) 6 else -6
    return fadeOut(tween(dur, easing = personality.easing)) +
      slideOutHorizontally(tween(dur, easing = personality.easing)) { fullWidth -> fullWidth / slideOffsetFactor } +
      if (isPop && intensity == AnimationIntensity.FULL) {
        scaleOut(targetScale = 0.97f, animationSpec = tween(dur, easing = personality.easing))
      } else {
        ExitTransition.None
      }
  }
}

@Composable
fun rememberOmniMotion(): ResolvedMotion {
  val app = LocalAppearanceConfig.current
  val style = LocalStyleTokens.current
  val motionConfig = LocalMotionConfig.current
  return remember(app.animationIntensity, style.motionPersonality, motionConfig) {
    ResolvedMotion(
      intensity = motionConfig.intensity,
      personality = style.motionPersonality,
      config = motionConfig,
    )
  }
}

class OmniFeedbackController(
  private val haptics: HapticFeedback,
  private val view: View,
  private val hapticsEnabled: Boolean,
  private val hapticIntensity: HapticIntensity,
  private val soundEnabled: Boolean,
  private val soundVolumePercent: Int,
  private val minimalMode: Boolean,
) {
  fun performTap() {
    if (hapticsEnabled) {
      when (hapticIntensity) {
        HapticIntensity.LIGHT -> haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        HapticIntensity.MEDIUM -> {
          if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
          } else {
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
          }
        }
        HapticIntensity.STRONG -> haptics.performHapticFeedback(HapticFeedbackType.LongPress)
      }
    }
    if (soundEnabled && !minimalMode && soundVolumePercent > 0) {
      playSoftTick(soundVolumePercent)
    }
  }

  fun performSuccess() {
    if (hapticsEnabled) {
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
        view.performHapticFeedback(HapticFeedbackConstants.CONFIRM)
      } else {
        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
      }
    }
    if (soundEnabled && !minimalMode && soundVolumePercent > 0) {
      playSoftConfirm(soundVolumePercent)
    }
  }

  private fun playSoftTick(volume: Int) {
    runCatching {
      val tg = ToneGenerator(AudioManager.STREAM_SYSTEM, volume.coerceIn(10, 65))
      tg.startTone(ToneGenerator.TONE_PROP_BEEP, 18)
      tg.release()
    }
  }

  private fun playSoftConfirm(volume: Int) {
    runCatching {
      val tg = ToneGenerator(AudioManager.STREAM_SYSTEM, volume.coerceIn(15, 75))
      tg.startTone(ToneGenerator.TONE_PROP_ACK, 42)
      tg.release()
    }
  }
}

@Composable
fun rememberOmniFeedback(): OmniFeedbackController {
  val haptics = LocalHapticFeedback.current
  val view = LocalView.current
  val app = LocalAppearanceConfig.current
  val motionCfg = LocalMotionConfig.current
  return remember(
    haptics,
    view,
    app.hapticsEnabled,
    app.hapticIntensity,
    app.soundFeedbackEnabled,
    app.soundVolumePercent,
    app.animationIntensity,
    motionCfg,
  ) {
    OmniFeedbackController(
      haptics = haptics,
      view = view,
      hapticsEnabled = motionCfg.hapticsEnabled && app.hapticsEnabled,
      hapticIntensity = motionCfg.hapticIntensity,
      soundEnabled = motionCfg.soundFeedbackEnabled || app.soundFeedbackEnabled,
      soundVolumePercent = motionCfg.soundVolumePercent,
      minimalMode = motionCfg.intensity == AnimationIntensity.MINIMAL,
    )
  }
}
