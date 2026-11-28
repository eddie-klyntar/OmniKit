package com.example

import android.app.Application
import com.example.core.data.CurrencyRepository
import com.example.core.data.LocalStoreRepository
import com.example.core.data.OmniDatabase
import com.example.core.data.PreferencesRepository
import com.example.core.personalization.PersonalizationRepository
import com.tom_roush.pdfbox.android.PDFBoxResourceLoader

class AppContainer(context: android.content.Context) {
  val prefsRepository: PreferencesRepository = PreferencesRepository(context)
  val database: OmniDatabase = OmniDatabase.build(context)
  val localStore: LocalStoreRepository = LocalStoreRepository(database)
  val currencyRepository: CurrencyRepository = CurrencyRepository(prefsRepository)
  val personalizationRepository: PersonalizationRepository = PersonalizationRepository(context)
}

class OmniKitApplication : Application() {
  lateinit var container: AppContainer
    private set

  override fun onCreate() {
    super.onCreate()
    runCatching { PDFBoxResourceLoader.init(applicationContext) }
    container = AppContainer(this)
  }
}
