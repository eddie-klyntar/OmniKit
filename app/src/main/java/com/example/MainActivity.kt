package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.core.design.OmniKitTheme
import com.example.features.MainViewModel
import com.example.features.OmniKitNavHost

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    val container = (application as OmniKitApplication).container
    setContent {
      val vm: MainViewModel = viewModel(factory = MainViewModel.Factory(applicationContext, container))
      val prefs by vm.prefs.collectAsStateWithLifecycle()
      OmniKitTheme(config = prefs.appearance) {
        OmniKitNavHost(vm = vm)
      }
    }
  }
}
