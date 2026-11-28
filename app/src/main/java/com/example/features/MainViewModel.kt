package com.example.features

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Build
import android.os.SystemClock
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.core.app.NotificationCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.AppContainer
import com.example.core.data.CalcHistoryEntity
import com.example.core.data.DashboardSection
import com.example.core.data.GeneratorPresetEntity
import com.example.core.data.RateLookupResult
import com.example.core.data.SavedPaletteEntity
import com.example.core.data.TimerPresetEntity
import com.example.core.data.UserPrefsSnapshot
import com.example.core.design.AppearanceConfig
import com.example.core.personalization.PersonalizationController
import com.example.core.personalization.PersonalizationState
import com.example.core.personalization.ResolvedPersonalization
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

data class ActiveTimerItem(
  val id: Long,
  val name: String,
  val totalMs: Long,
  val remainingMs: Long,
  val isRunning: Boolean,
  val targetElapsedMs: Long = 0L,
  val soundEnabled: Boolean = true,
  val vibrateEnabled: Boolean = true,
  val finished: Boolean = false,
)

data class StopwatchState(
  val isRunning: Boolean = false,
  val elapsedMs: Long = 0L,
  val startElapsedMs: Long = 0L,
  val lapsMs: List<Long> = emptyList(),
)

enum class PomodoroPhase(val label: String) {
  WORK("Focus Work"),
  SHORT_BREAK("Short Break"),
  LONG_BREAK("Long Break"),
}

data class PomodoroState(
  val workMin: Int = 25,
  val shortBreakMin: Int = 5,
  val longBreakMin: Int = 15,
  val sessionsBeforeLong: Int = 4,
  val autoTransition: Boolean = true,
  val phase: PomodoroPhase = PomodoroPhase.WORK,
  val currentCycle: Int = 1,
  val remainingMs: Long = 25 * 60_000L,
  val isRunning: Boolean = false,
  val targetElapsedMs: Long = 0L,
)

enum class HiitPhase(val label: String) {
  WARMUP("Warm-Up"),
  EXERCISE("Work"),
  REST("Rest"),
  SET_REST("Set Rest"),
  DONE("Workout Complete"),
}

data class HiitState(
  val warmupSec: Int = 15,
  val exerciseSec: Int = 30,
  val restSec: Int = 15,
  val roundsPerSet: Int = 4,
  val totalSets: Int = 2,
  val setRestSec: Int = 45,
  val exerciseNames: List<String> = listOf("Jumping Jacks", "Push-ups", "Squats", "Plank"),
  val phase: HiitPhase = HiitPhase.WARMUP,
  val currentRound: Int = 1,
  val currentSet: Int = 1,
  val remainingMs: Long = 15_000L,
  val isRunning: Boolean = false,
  val targetElapsedMs: Long = 0L,
  val soundEnabled: Boolean = true,
  val vibrateEnabled: Boolean = true,
)

class MainViewModel(
  private val appContext: Context,
  private val container: AppContainer,
) : ViewModel() {

  val prefs: StateFlow<UserPrefsSnapshot> = container.prefsRepository.prefsFlow
    .stateIn(viewModelScope, SharingStarted.Eagerly, UserPrefsSnapshot())

  val pc: PersonalizationController = PersonalizationController(
    appContext = appContext,
    scope = viewModelScope,
    prefsRepository = container.prefsRepository,
    repository = container.personalizationRepository,
    prefsFlow = prefs,
  )

  val personalization: StateFlow<PersonalizationState> get() = pc.state
  val resolvedPersonalization: StateFlow<ResolvedPersonalization> get() = pc.resolved
  val canUndoPersonalization: StateFlow<Boolean> get() = pc.canUndo
  val canRedoPersonalization: StateFlow<Boolean> get() = pc.canRedo

  val calcHistory: StateFlow<List<CalcHistoryEntity>> = container.localStore.calcHistory
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val savedPalettes: StateFlow<List<SavedPaletteEntity>> = container.localStore.savedPalettes
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  fun timerPresets(kind: String): StateFlow<List<TimerPresetEntity>> =
    container.localStore.timerPresets(kind)
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  fun generatorPresets(kind: String): StateFlow<List<GeneratorPresetEntity>> =
    container.localStore.generatorPresets(kind)
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  private val _currencyLoading = MutableStateFlow(false)
  val currencyLoading: StateFlow<Boolean> = _currencyLoading.asStateFlow()

  private val _currencyStatusMessage = MutableStateFlow<String?>(null)
  val currencyStatusMessage: StateFlow<String?> = _currencyStatusMessage.asStateFlow()

  private val _justFetchedLive = MutableStateFlow(false)
  val justFetchedLive: StateFlow<Boolean> = _justFetchedLive.asStateFlow()

  // Monotonic timers
  private val _countdownTimers = MutableStateFlow(
    listOf(ActiveTimerItem(id = 1L, name = "Quick 5m", totalMs = 300_000L, remainingMs = 300_000L, isRunning = false)),
  )
  val countdownTimers: StateFlow<List<ActiveTimerItem>> = _countdownTimers.asStateFlow()

  private val _stopwatch = MutableStateFlow(StopwatchState())
  val stopwatch: StateFlow<StopwatchState> = _stopwatch.asStateFlow()

  private val _pomodoro = MutableStateFlow(PomodoroState())
  val pomodoro: StateFlow<PomodoroState> = _pomodoro.asStateFlow()

  private val _hiit = MutableStateFlow(HiitState())
  val hiit: StateFlow<HiitState> = _hiit.asStateFlow()

  init {
    ensureNotificationChannel()
    viewModelScope.launch {
      while (isActive) {
        val now = SystemClock.elapsedRealtime()
        tickCountdowns(now)
        tickStopwatch(now)
        tickPomodoro(now)
        tickHiit(now)
        delay(50L)
      }
    }
  }

  // ---- Appearance & Prefs Actions ----
  fun updateAppearance(transform: (AppearanceConfig) -> AppearanceConfig) {
    pc.mutateAppearance(recordUndo = true, transform = transform)
  }

  fun resetAppearanceDefaults() {
    pc.mutateAppearance(recordUndo = true) { AppearanceConfig() }
  }

  fun toggleFavourite(toolId: String) {
    viewModelScope.launch { container.prefsRepository.toggleFavourite(toolId) }
  }

  fun toggleQuickShortcut(toolId: String) {
    viewModelScope.launch { container.prefsRepository.toggleQuickShortcut(toolId) }
  }

  fun recordToolOpened(toolId: String) {
    viewModelScope.launch { container.prefsRepository.recordToolOpened(toolId) }
  }

  fun addSearchHistory(query: String) {
    viewModelScope.launch { container.prefsRepository.addSearchHistory(query) }
  }

  fun clearSearchHistory() {
    viewModelScope.launch { container.prefsRepository.clearSearchHistory() }
  }

  fun clearUsageHistory() {
    viewModelScope.launch { container.prefsRepository.clearUsageHistory() }
  }

  fun toggleHiddenTool(toolId: String) {
    viewModelScope.launch { container.prefsRepository.toggleHiddenTool(toolId) }
  }

  fun toggleHiddenCategory(catId: String) {
    viewModelScope.launch { container.prefsRepository.toggleHiddenCategory(catId) }
  }

  fun moveDashboardSection(sectionId: String, up: Boolean) {
    pc.moveDashboardSection(sectionId, up)
  }

  fun restoreDefaultLayout() {
    pc.performScopedReset(com.example.core.personalization.ScopedResetType.DASHBOARD)
  }

  fun setDashboardGridCompact(compact: Boolean) {
    viewModelScope.launch { container.prefsRepository.setDashboardGridCompact(compact) }
  }

  fun setDefaultUse24HourClock(use24: Boolean) {
    viewModelScope.launch { container.prefsRepository.setDefaultUse24HourClock(use24) }
  }

  fun setDefaultDecimalPlaces(places: Int) {
    viewModelScope.launch { container.prefsRepository.setDefaultDecimalPlaces(places) }
  }

  fun setDefaultUnitMetric(metric: Boolean) {
    viewModelScope.launch { container.prefsRepository.setDefaultUnitMetric(metric) }
  }

  fun setDefaultCurrencyCode(code: String) {
    viewModelScope.launch { container.prefsRepository.setDefaultCurrencyCode(code) }
  }

  fun dismissToolHint(toolId: String) {
    viewModelScope.launch { container.prefsRepository.dismissToolHint(toolId) }
  }

  fun resetToolHints() {
    viewModelScope.launch { container.prefsRepository.resetToolHints() }
  }

  fun setRulerPpi(ppi: Float) {
    viewModelScope.launch { container.prefsRepository.setRulerPpi(ppi) }
  }

  fun saveWorldClockZones(zones: List<String>) {
    viewModelScope.launch { container.prefsRepository.saveWorldClockZones(zones) }
  }

  fun setOnboardingDismissed(dismissed: Boolean) {
    viewModelScope.launch { container.prefsRepository.setOnboardingDismissed(dismissed) }
  }

  fun toggleFavouriteUnitPair(pairKey: String) {
    viewModelScope.launch { container.prefsRepository.toggleFavouriteUnitPair(pairKey) }
  }

  fun toggleFavouriteCurrency(code: String) {
    viewModelScope.launch { container.prefsRepository.toggleFavouriteCurrency(code) }
  }

  fun recordRecentCurrency(code: String) {
    viewModelScope.launch { container.prefsRepository.recordRecentCurrency(code) }
  }

  // ---- Room Actions ----
  fun addCalcHistory(expr: String, result: String) {
    viewModelScope.launch { container.localStore.addCalcHistory(expr, result) }
  }

  fun deleteCalcHistoryItem(id: Long) {
    viewModelScope.launch { container.localStore.deleteCalcHistoryById(id) }
  }

  fun clearCalcHistory() {
    viewModelScope.launch { container.localStore.clearCalcHistory() }
  }

  fun savePalette(name: String, hexes: List<String>, source: String) {
    viewModelScope.launch { container.localStore.savePalette(name, hexes, source) }
  }

  fun deletePalette(id: Long) {
    viewModelScope.launch { container.localStore.deletePalette(id) }
  }

  fun saveTimerPreset(kind: String, name: String, payloadJson: String) {
    viewModelScope.launch { container.localStore.saveTimerPreset(kind, name, payloadJson) }
  }

  fun deleteTimerPreset(id: Long) {
    viewModelScope.launch { container.localStore.deleteTimerPreset(id) }
  }

  fun saveGeneratorPreset(kind: String, name: String, payloadJson: String) {
    viewModelScope.launch { container.localStore.saveGeneratorPreset(kind, name, payloadJson) }
  }

  fun deleteGeneratorPreset(id: Long) {
    viewModelScope.launch { container.localStore.deleteGeneratorPreset(id) }
  }

  // ---- Currency Actions ----
  fun refreshLiveRates() {
    if (_currencyLoading.value) return
    viewModelScope.launch {
      _currencyLoading.value = true
      _currencyStatusMessage.value = null
      val res = container.currencyRepository.fetchLiveRates()
      res.onSuccess { (_, _) ->
        _justFetchedLive.value = true
        _currencyStatusMessage.value = "Live exchange rates updated and cached locally."
      }.onFailure { err ->
        _currencyStatusMessage.value = "Offline or unavailable (${err.message}). Using cached/baseline or manual rates."
      }
      _currencyLoading.value = false
    }
  }

  fun resolveCurrencyRate(from: String, to: String): RateLookupResult {
    val snap = prefs.value
    return container.currencyRepository.resolveRate(
      from = from,
      to = to,
      cachedRatesJson = snap.currencyCacheJson,
      cachedTimestampMs = snap.currencyLastUpdatedMs,
      manualRatesJson = snap.currencyManualRatesJson,
      justFetchedLive = _justFetchedLive.value,
      useBaselineIfNoCache = true,
    )
  }

  fun setManualCurrencyRate(from: String, to: String, rate: Double) {
    viewModelScope.launch {
      container.currencyRepository.setManualPair(prefs.value.currencyManualRatesJson, from, to, rate)
    }
  }

  fun clearManualCurrencyRate(from: String, to: String) {
    viewModelScope.launch {
      container.currencyRepository.clearManualPair(prefs.value.currencyManualRatesJson, from, to)
    }
  }

  // ---- Countdown Timers ----
  fun addCountdownTimer(name: String, totalMs: Long) {
    val id = System.currentTimeMillis()
    _countdownTimers.update {
      it + ActiveTimerItem(id = id, name = name.ifBlank { "Timer" }, totalMs = totalMs, remainingMs = totalMs, isRunning = false)
    }
  }

  fun toggleCountdown(id: Long) {
    val now = SystemClock.elapsedRealtime()
    _countdownTimers.update { list ->
      list.map { t ->
        if (t.id != id) t
        else if (t.isRunning) {
          t.copy(isRunning = false, remainingMs = (t.targetElapsedMs - now).coerceAtLeast(0L))
        } else {
          val rem = if (t.remainingMs <= 0L) t.totalMs else t.remainingMs
          t.copy(isRunning = true, finished = false, remainingMs = rem, targetElapsedMs = now + rem)
        }
      }
    }
  }

  fun resetCountdown(id: Long) {
    _countdownTimers.update { list ->
      list.map { t -> if (t.id == id) t.copy(isRunning = false, finished = false, remainingMs = t.totalMs) else t }
    }
  }

  fun removeCountdown(id: Long) {
    _countdownTimers.update { list -> list.filterNot { it.id == id } }
  }

  private fun tickCountdowns(now: Long) {
    var completedNames: MutableList<String>? = null
    _countdownTimers.update { list ->
      list.map { t ->
        if (!t.isRunning) t
        else {
          val rem = t.targetElapsedMs - now
          if (rem <= 0L) {
            if (completedNames == null) completedNames = mutableListOf()
            completedNames!!.add(t.name)
            t.copy(isRunning = false, remainingMs = 0L, finished = true)
          } else {
            t.copy(remainingMs = rem)
          }
        }
      }
    }
    completedNames?.forEach { name ->
      triggerAlert("Timer Finished", "$name has completed.")
    }
  }

  // ---- Stopwatch ----
  fun toggleStopwatch() {
    val now = SystemClock.elapsedRealtime()
    _stopwatch.update { s ->
      if (s.isRunning) s.copy(isRunning = false, elapsedMs = now - s.startElapsedMs)
      else s.copy(isRunning = true, startElapsedMs = now - s.elapsedMs)
    }
  }

  fun lapStopwatch() {
    _stopwatch.update { s ->
      if (!s.isRunning && s.elapsedMs == 0L) s
      else s.copy(lapsMs = listOf(s.elapsedMs) + s.lapsMs)
    }
  }

  fun resetStopwatch() {
    _stopwatch.value = StopwatchState()
  }

  private fun tickStopwatch(now: Long) {
    val cur = _stopwatch.value
    if (cur.isRunning) {
      _stopwatch.value = cur.copy(elapsedMs = now - cur.startElapsedMs)
    }
  }

  // ---- Pomodoro ----
  fun configurePomodoro(workMin: Int, shortMin: Int, longMin: Int, cycles: Int, auto: Boolean) {
    _pomodoro.update { p ->
      val newPhaseMs = when (p.phase) {
        PomodoroPhase.WORK -> workMin * 60_000L
        PomodoroPhase.SHORT_BREAK -> shortMin * 60_000L
        PomodoroPhase.LONG_BREAK -> longMin * 60_000L
      }
      p.copy(
        workMin = workMin.coerceIn(1, 180),
        shortBreakMin = shortMin.coerceIn(1, 60),
        longBreakMin = longMin.coerceIn(1, 90),
        sessionsBeforeLong = cycles.coerceIn(1, 10),
        autoTransition = auto,
        isRunning = false,
        remainingMs = newPhaseMs,
      )
    }
  }

  fun togglePomodoro() {
    val now = SystemClock.elapsedRealtime()
    _pomodoro.update { p ->
      if (p.isRunning) p.copy(isRunning = false, remainingMs = (p.targetElapsedMs - now).coerceAtLeast(0L))
      else p.copy(isRunning = true, targetElapsedMs = now + p.remainingMs)
    }
  }

  fun advancePomodoroPhase(startImmediately: Boolean = false) {
    val now = SystemClock.elapsedRealtime()
    _pomodoro.update { p ->
      val (nextPhase, nextCycle) = when (p.phase) {
        PomodoroPhase.WORK -> {
          viewModelScope.launch { container.prefsRepository.incrementPomodoro() }
          if (p.currentCycle >= p.sessionsBeforeLong) PomodoroPhase.LONG_BREAK to 1
          else PomodoroPhase.SHORT_BREAK to (p.currentCycle + 1)
        }
        PomodoroPhase.SHORT_BREAK, PomodoroPhase.LONG_BREAK -> PomodoroPhase.WORK to p.currentCycle
      }
      val dur = when (nextPhase) {
        PomodoroPhase.WORK -> p.workMin * 60_000L
        PomodoroPhase.SHORT_BREAK -> p.shortBreakMin * 60_000L
        PomodoroPhase.LONG_BREAK -> p.longBreakMin * 60_000L
      }
      p.copy(
        phase = nextPhase,
        currentCycle = nextCycle,
        remainingMs = dur,
        isRunning = startImmediately,
        targetElapsedMs = now + dur,
      )
    }
  }

  fun resetPomodoro() {
    _pomodoro.update { p ->
      p.copy(phase = PomodoroPhase.WORK, currentCycle = 1, isRunning = false, remainingMs = p.workMin * 60_000L)
    }
  }

  private fun tickPomodoro(now: Long) {
    val p = _pomodoro.value
    if (!p.isRunning) return
    val rem = p.targetElapsedMs - now
    if (rem <= 0L) {
      triggerAlert("Pomodoro", "${p.phase.label} finished!")
      advancePomodoroPhase(startImmediately = p.autoTransition)
    } else {
      _pomodoro.value = p.copy(remainingMs = rem)
    }
  }

  // ---- HIIT Timer ----
  fun configureHiit(
    warmup: Int,
    exercise: Int,
    rest: Int,
    rounds: Int,
    sets: Int,
    setRest: Int,
    names: List<String>,
  ) {
    val initialPhase = if (warmup > 0) HiitPhase.WARMUP else HiitPhase.EXERCISE
    val initialMs = (if (warmup > 0) warmup else exercise) * 1000L
    _hiit.value = HiitState(
      warmupSec = warmup.coerceAtLeast(0),
      exerciseSec = exercise.coerceAtLeast(5),
      restSec = rest.coerceAtLeast(0),
      roundsPerSet = rounds.coerceAtLeast(1),
      totalSets = sets.coerceAtLeast(1),
      setRestSec = setRest.coerceAtLeast(0),
      exerciseNames = names.ifEmpty { listOf("Interval") },
      phase = initialPhase,
      currentRound = 1,
      currentSet = 1,
      remainingMs = initialMs,
      isRunning = false,
    )
  }

  fun toggleHiit() {
    val now = SystemClock.elapsedRealtime()
    _hiit.update { h ->
      if (h.phase == HiitPhase.DONE) h
      else if (h.isRunning) h.copy(isRunning = false, remainingMs = (h.targetElapsedMs - now).coerceAtLeast(0L))
      else h.copy(isRunning = true, targetElapsedMs = now + h.remainingMs)
    }
  }

  fun resetHiit() {
    val h = _hiit.value
    configureHiit(h.warmupSec, h.exerciseSec, h.restSec, h.roundsPerSet, h.totalSets, h.setRestSec, h.exerciseNames)
  }

  private fun tickHiit(now: Long) {
    val h = _hiit.value
    if (!h.isRunning || h.phase == HiitPhase.DONE) return
    val rem = h.targetElapsedMs - now
    if (rem <= 0L) {
      val next = computeNextHiitState(h, now)
      _hiit.value = next
      if (next.phase == HiitPhase.DONE) {
        triggerAlert("HIIT Complete", "All ${h.totalSets} sets finished!")
      } else {
        triggerAlert("HIIT Phase", next.phase.label, notify = false)
      }
    } else {
      _hiit.value = h.copy(remainingMs = rem)
    }
  }

  private fun computeNextHiitState(h: HiitState, now: Long): HiitState {
    fun go(phase: HiitPhase, sec: Int, round: Int = h.currentRound, set: Int = h.currentSet): HiitState {
      val ms = sec * 1000L
      return h.copy(phase = phase, currentRound = round, currentSet = set, remainingMs = ms, isRunning = true, targetElapsedMs = now + ms)
    }
    return when (h.phase) {
      HiitPhase.WARMUP -> go(HiitPhase.EXERCISE, h.exerciseSec)
      HiitPhase.EXERCISE -> {
        if (h.currentRound < h.roundsPerSet) {
          if (h.restSec > 0) go(HiitPhase.REST, h.restSec)
          else go(HiitPhase.EXERCISE, h.exerciseSec, round = h.currentRound + 1)
        } else if (h.currentSet < h.totalSets) {
          if (h.setRestSec > 0) go(HiitPhase.SET_REST, h.setRestSec)
          else go(HiitPhase.EXERCISE, h.exerciseSec, round = 1, set = h.currentSet + 1)
        } else {
          h.copy(phase = HiitPhase.DONE, remainingMs = 0L, isRunning = false)
        }
      }
      HiitPhase.REST -> go(HiitPhase.EXERCISE, h.exerciseSec, round = h.currentRound + 1)
      HiitPhase.SET_REST -> go(HiitPhase.EXERCISE, h.exerciseSec, round = 1, set = h.currentSet + 1)
      HiitPhase.DONE -> h
    }
  }

  private fun ensureNotificationChannel() {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
      val nm = appContext.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
      val ch = NotificationChannel("omnikit_timers", "Timers & Intervals", NotificationManager.IMPORTANCE_HIGH)
      nm.createNotificationChannel(ch)
    }
  }

  private fun triggerAlert(title: String, body: String, notify: Boolean = true) {
    runCatching {
      val tone = ToneGenerator(AudioManager.STREAM_ALARM, 75)
      tone.startTone(ToneGenerator.TONE_PROP_BEEP2, 300)
    }
    runCatching {
      val vib = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        (appContext.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager)?.defaultVibrator
      } else {
        @Suppress("DEPRECATION")
        appContext.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
      }
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        vib?.vibrate(VibrationEffect.createOneShot(250, VibrationEffect.DEFAULT_AMPLITUDE))
      } else {
        @Suppress("DEPRECATION")
        vib?.vibrate(250)
      }
    }
    if (notify) {
      runCatching {
        val nm = appContext.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
        val n = NotificationCompat.Builder(appContext, "omnikit_timers")
          .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
          .setContentTitle(title)
          .setContentText(body)
          .setAutoCancel(true)
          .build()
        nm.notify((System.currentTimeMillis() % 10000).toInt(), n)
      }
    }
  }

  class Factory(private val appContext: Context, private val container: AppContainer) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T =
      MainViewModel(appContext.applicationContext, container) as T
  }
}
