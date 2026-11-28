package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.core.design.AnimationIntensity
import com.example.core.design.OmniKitTheme
import com.example.features.MainViewModel
import com.example.features.OmniBrandIdentity
import com.example.features.OmniKitNavHost

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    val container = (application as OmniKitApplication).container
    setContent {
      val vm: MainViewModel = viewModel(factory = MainViewModel.Factory(applicationContext, container))
      val resolved by vm.resolvedPersonalization.collectAsStateWithLifecycle()
      val personalization by vm.personalization.collectAsStateWithLifecycle()
      var showSplash by remember { mutableStateOf(true) }
      val animIntensity = resolved.effectiveAppearance.animationIntensity

      OmniKitTheme(
        config = resolved.effectiveAppearance,
        personalization = resolved,
        importedFonts = personalization.importedFonts,
      ) {
        Box(Modifier.fillMaxSize()) {
          OmniKitNavHost(vm = vm)
          AnimatedVisibility(
            visible = showSplash,
            exit = fadeOut(tween(if (animIntensity == AnimationIntensity.MINIMAL) 0 else 160)),
          ) {
            OmniSplashOverlay(
              instantOrReduced = animIntensity == AnimationIntensity.REDUCED || animIntensity == AnimationIntensity.MINIMAL,
              onFinished = { showSplash = false },
            )
          }
        }
      }
    }
  }
}

@Composable
private fun OmniSplashOverlay(
  instantOrReduced: Boolean,
  onFinished: () -> Unit,
) {
  val progress = remember { Animatable(if (instantOrReduced) 1f else 0.72f) }
  LaunchedEffect(Unit) {
    if (!instantOrReduced) {
      progress.animateTo(1f, tween(durationMillis = 360))
    }
    onFinished()
  }

  val cs = MaterialTheme.colorScheme
  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(cs.background)
      .testTag("splash_overlay"),
    contentAlignment = Alignment.Center,
  ) {
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Center,
      modifier = Modifier
        .padding(32.dp)
        .scale(progress.value)
        .alpha(progress.value),
    ) {
      Box(
        modifier = Modifier.size(124.dp),
        contentAlignment = Alignment.Center,
      ) {
        Canvas(modifier = Modifier.matchParentSize()) {
          drawCircle(
            brush = Brush.radialGradient(
              listOf(cs.primary.copy(alpha = 0.22f), Color.Transparent),
            ),
            radius = size.minDimension * 0.52f,
          )
          drawArc(
            color = cs.primary.copy(alpha = 0.65f),
            startAngle = -90f,
            sweepAngle = 360f * progress.value,
            useCenter = false,
            style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round),
          )
        }
        Box(
          modifier = Modifier
            .size(94.dp)
            .clip(RoundedCornerShape(26.dp))
            .background(Color(0xFF1D1A4F)),
          contentAlignment = Alignment.Center,
        ) {
          Image(
            painter = painterResource(id = R.drawable.ic_launcher_art_clean),
            contentDescription = "OmniKit Brand Logo",
            modifier = Modifier.size(76.dp),
          )
        }
      }
      Spacer(Modifier.height(18.dp))
      Text(
        text = OmniBrandIdentity.APP_NAME,
        style = MaterialTheme.typography.headlineLarge,
        fontWeight = FontWeight.ExtraBold,
        color = cs.primary,
      )
      Spacer(Modifier.height(6.dp))
      Text(
        text = OmniBrandIdentity.TAGLINE,
        style = MaterialTheme.typography.titleSmall,
        color = cs.onSurfaceVariant,
      )
      Spacer(Modifier.height(20.dp))
      TextButton(
        onClick = onFinished,
        modifier = Modifier.testTag("splash_skip_button"),
      ) {
        Text("Enter Toolkit")
      }
    }
  }
}
