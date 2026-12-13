package com.intervaltherapy.timer

import android.app.Application
import android.os.Build
import android.os.SystemClock
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.intervaltherapy.timer.audio.SoundPlayer
import com.intervaltherapy.timer.data.AppSettings
import com.intervaltherapy.timer.data.Duration
import com.intervaltherapy.timer.data.FinalSound
import com.intervaltherapy.timer.data.Lang
import com.intervaltherapy.timer.data.Limits
import com.intervaltherapy.timer.data.Palette
import com.intervaltherapy.timer.data.SaveResult
import com.intervaltherapy.timer.data.SavedTimer
import com.intervaltherapy.timer.data.SavedTimers
import com.intervaltherapy.timer.data.SettingsRepository
import com.intervaltherapy.timer.ui.Strs
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

enum class Screen { SETUP, SESSION, FINISH, SETTINGS }

enum class Phase { READY, EXERCISE, PAUSE }

data class SessionState(
    val phase: Phase = Phase.EXERCISE,
    val cycle: Int = 1,
    val totalCycles: Int = 1,
    val remainingMs: Long = 0,
    val phaseMs: Long = 1,
    /** Time spent in exercise/pause (the "Get ready" countdown does not count). */
    val elapsedMs: Long = 0,
    val totalMs: Long = 1,
    val paused: Boolean = false,
)

data class Summary(val cycles: Int = 0, val totalSeconds: Int = 0)

class TimerViewModel(app: Application) : AndroidViewModel(app) {

    private val repo = SettingsRepository(app)
    val sound = SoundPlayer(app)
    private val vibrator: Vibrator? =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            (app.getSystemService(android.content.Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager)?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            app.getSystemService(android.content.Context.VIBRATOR_SERVICE) as? Vibrator
        }

    // null until DataStore has delivered the stored settings
    private val _settings = MutableStateFlow<AppSettings?>(null)
    val settings: StateFlow<AppSettings?> = _settings.asStateFlow()

    private val _screen = MutableStateFlow(Screen.SETUP)
    val screen: StateFlow<Screen> = _screen.asStateFlow()

    private val _session = MutableStateFlow(SessionState())
    val session: StateFlow<SessionState> = _session.asStateFlow()

    private val _summary = MutableStateFlow(Summary())
    val summary: StateFlow<Summary> = _summary.asStateFlow()

    private var persistJob: Job? = null
    /** Latest settings not yet written; flushed in [onCleared] so a quick exit never loses an edit. */
    private var pendingSave: AppSettings? = null
    private var loopJob: Job? = null
    private var active: AppSettings = AppSettings()

    init {
        viewModelScope.launch { _settings.value = repo.settings.first() }
    }

    // ---- Settings editing (in memory immediately, persisted shortly after) ----------------

    private fun edit(transform: (AppSettings) -> AppSettings) {
        val current = _settings.value ?: return
        val updated = transform(current).normalized()
        _settings.value = updated
        pendingSave = updated
        persistJob?.cancel()
        persistJob = viewModelScope.launch {
            delay(150)
            repo.save(updated)
            pendingSave = null
        }
    }

    fun adjustCycles(d: Int) = edit { it.copy(cycles = (it.cycles + d).coerceIn(Limits.CYCLES_MIN, Limits.CYCLES_MAX)) }
    fun adjustMinutes(d: Int) = edit { it.copy(targetMinutes = (it.targetMinutes + d).coerceIn(Duration.MINUTES_MIN, Duration.MINUTES_MAX)) }

    /** Switching to Minutes starts from the current total (rounded to the nearest minute) so nothing jumps. */
    fun setMinutesMode(on: Boolean) = edit {
        if (on == it.minutesMode) it
        else if (on) it.copy(minutesMode = true, targetMinutes = ((it.totalSeconds + 30) / 60).coerceIn(Duration.MINUTES_MIN, Duration.MINUTES_MAX))
        else it.copy(minutesMode = false)
    }
    fun adjustExercise(d: Int) = edit { it.copy(exerciseSec = (it.exerciseSec + d).coerceIn(Limits.EXERCISE_MIN, Limits.EXERCISE_MAX)) }
    fun adjustPause(d: Int) = edit { it.copy(pauseSec = (it.pauseSec + d).coerceIn(Limits.PAUSE_MIN, Limits.PAUSE_MAX)) }
    fun toggleSound() = edit { it.copy(soundEnabled = !it.soundEnabled) }
    fun setLanguage(l: Lang) = edit { it.copy(language = l) }
    fun setDark(on: Boolean) = edit { it.copy(darkTheme = on) }
    fun setPalette(p: Palette) = edit { it.copy(palette = p) }
    fun setVolume(v: Float) = edit { it.copy(volume = v.coerceIn(0f, 1f)) }
    fun setVibration(on: Boolean) = edit { it.copy(vibration = on) }
    fun setFinalSound(s: FinalSound) = edit { it.copy(finalSound = s) }
    fun setGetReady(on: Boolean) = edit { it.copy(getReady = on) }
    fun setRestAfterLast(on: Boolean) = edit { it.copy(restAfterLast = on) }
    fun setFinalMessage(m: String) = edit { it.copy(finalMessage = m) }
    fun setLogo(uri: String?) = edit { it.copy(logoUri = uri) }

    fun setCustomAudio(uri: String?, name: String?) {
        sound.stopAll()
        edit {
            it.copy(
                customAudioUri = uri,
                customAudioName = name,
                // picking a file selects it; removing it falls back to the chime
                finalSound = if (uri != null) FinalSound.CUSTOM else if (it.finalSound == FinalSound.CUSTOM) FinalSound.CHIME else it.finalSound,
            )
        }
    }

    // ---- Saved timers -----------------------------------------------------------------------

    fun selectTimer(name: String) = edit { s ->
        val t = SavedTimers.find(s.savedTimers, name) ?: return@edit s
        s.copy(
            cycles = t.cycles, exerciseSec = t.exerciseSec, pauseSec = t.pauseSec, selectedTimer = t.name,
            minutesMode = t.minutes != null, targetMinutes = t.minutes ?: s.targetMinutes,
        )
    }

    private fun current(s: AppSettings, name: String) =
        SavedTimer(name, s.cycles, s.exerciseSec, s.pauseSec, if (s.minutesMode) s.targetMinutes else null)

    fun saveTimerAs(rawName: String): SaveResult {
        val s = _settings.value ?: return SaveResult.BadName
        val name = SavedTimers.cleanName(rawName)
        val r = SavedTimers.add(s.savedTimers, current(s, name))
        if (r is SaveResult.Ok) edit { it.copy(savedTimers = r.list, selectedTimer = name) }
        return r
    }

    /** Used after a [SaveResult.Duplicate] answer: replaces the existing timer of that name with the current numbers. */
    fun overwriteTimer(rawName: String) = edit { s ->
        val list = SavedTimers.overwrite(s.savedTimers, current(s, SavedTimers.cleanName(rawName)))
        s.copy(savedTimers = list, selectedTimer = SavedTimers.find(list, rawName)?.name ?: s.selectedTimer)
    }

    fun updateSelectedTimer() = edit { s ->
        val sel = s.selected ?: return@edit s
        s.copy(savedTimers = SavedTimers.overwrite(s.savedTimers, current(s, sel.name)))
    }

    fun renameTimer(old: String, rawNew: String): SaveResult {
        val s = _settings.value ?: return SaveResult.BadName
        val r = SavedTimers.rename(s.savedTimers, old, rawNew)
        if (r is SaveResult.Ok) {
            val wasSelected = s.selectedTimer.equals(old, ignoreCase = true)
            edit { it.copy(savedTimers = r.list, selectedTimer = if (wasSelected) SavedTimers.cleanName(rawNew) else it.selectedTimer) }
        }
        return r
    }

    fun deleteTimer(name: String) = edit { s ->
        s.copy(
            savedTimers = SavedTimers.delete(s.savedTimers, name),
            selectedTimer = if (s.selectedTimer.equals(name, ignoreCase = true)) null else s.selectedTimer,
        )
    }

    // ---- Navigation -------------------------------------------------------------------------

    fun openSettings() { _screen.value = Screen.SETTINGS }

    fun backToSetup() {
        sound.stopAll()
        _screen.value = Screen.SETUP
    }

    // ---- Session ----------------------------------------------------------------------------

    fun startSession() {
        val s = _settings.value ?: return
        active = s
        loopJob?.cancel()
        sound.stopAll()

        val firstPhase = if (s.getReady) Phase.READY else Phase.EXERCISE
        val dur = if (firstPhase == Phase.READY) READY_MS else s.exerciseSec * 1000L
        _session.value = SessionState(
            phase = firstPhase,
            cycle = 1,
            totalCycles = s.cycles,
            remainingMs = dur,
            phaseMs = dur,
            elapsedMs = 0,
            totalMs = s.totalSeconds * 1000L,
            paused = false,
        )
        _screen.value = Screen.SESSION
        if (firstPhase == Phase.EXERCISE) cueExercise()

        loopJob = viewModelScope.launch {
            var last = SystemClock.elapsedRealtime()
            while (isActive) {
                delay(TICK_MS)
                val now = SystemClock.elapsedRealtime()
                val dt = now - last
                last = now
                tick(dt)
            }
        }
    }

    fun setPaused(paused: Boolean) {
        _session.update { it.copy(paused = paused) }
    }

    fun togglePause() {
        _session.update { it.copy(paused = !it.paused) }
    }

    fun stopSession() {
        loopJob?.cancel()
        sound.stopAll()
        _screen.value = Screen.SETUP
    }

    private fun tick(dt: Long) {
        val st = _session.value
        if (st.paused || _screen.value != Screen.SESSION) return

        val remaining = st.remainingMs - dt
        val elapsed = if (st.phase == Phase.READY) st.elapsedMs else minOf(st.totalMs, st.elapsedMs + dt)
        if (remaining > 0) {
            _session.value = st.copy(remainingMs = remaining, elapsedMs = elapsed)
            return
        }

        // The current phase is over; `remaining` is <= 0 and is carried into the next phase so drift does not build up.
        val next: Pair<Phase, Int>? = when (st.phase) {
            Phase.READY -> Phase.EXERCISE to 1
            Phase.EXERCISE ->
                if (active.pauseSec > 0 && (st.cycle < st.totalCycles || active.restAfterLast)) Phase.PAUSE to st.cycle
                else if (st.cycle < st.totalCycles) Phase.EXERCISE to st.cycle + 1
                else null
            Phase.PAUSE ->
                if (st.cycle < st.totalCycles) Phase.EXERCISE to st.cycle + 1 else null
        }
        if (next == null) {
            finishSession()
            return
        }
        val dur = (if (next.first == Phase.PAUSE) active.pauseSec else active.exerciseSec) * 1000L
        _session.value = st.copy(
            phase = next.first,
            cycle = next.second,
            remainingMs = (dur + remaining).coerceAtLeast(1),
            phaseMs = dur,
            elapsedMs = elapsed,
        )
        if (next.first == Phase.PAUSE) cuePause() else cueExercise()
    }

    private fun finishSession() {
        loopJob?.cancel()
        _summary.value = Summary(active.cycles, active.totalSeconds)
        _screen.value = Screen.FINISH
        playFinalCue(active)
        if (active.vibration) vibrate(longArrayOf(0, 250, 120, 250, 120, 500))
    }

    // ---- Cues -------------------------------------------------------------------------------

    private fun cueExercise() {
        if (active.soundEnabled) sound.singleBeep(active.volume)
        if (active.vibration) vibrate(longArrayOf(0, 180))
    }

    private fun cuePause() {
        if (active.soundEnabled) sound.doubleBeep(active.volume)
        if (active.vibration) vibrate(longArrayOf(0, 120, 100, 120))
    }

    private fun playFinalCue(s: AppSettings) {
        if (!s.soundEnabled) return
        val strs = Strs(s.language)
        sound.playFinal(s.finalSound, strs.locale, strs.voiceText, s.customAudioUri, s.volume)
    }

    /** Settings screen: play the selected final sound regardless of the master sound switch. */
    fun testFinalSound() {
        val s = _settings.value ?: return
        val strs = Strs(s.language)
        sound.playFinal(s.finalSound, strs.locale, strs.voiceText, s.customAudioUri, s.volume)
        if (s.vibration) vibrate(longArrayOf(0, 250, 120, 250))
    }

    fun previewBeep() {
        val s = _settings.value ?: return
        sound.singleBeep(s.volume)
    }

    fun togglePreview(onError: () -> Unit) {
        val s = _settings.value ?: return
        val uri = s.customAudioUri ?: return
        sound.togglePreview(uri, s.volume, onError)
    }

    private fun vibrate(pattern: LongArray) {
        val v = vibrator ?: return
        if (!v.hasVibrator()) return
        try {
            v.vibrate(VibrationEffect.createWaveform(pattern, -1))
        } catch (e: Exception) {
            // ignore: vibration is a nicety
        }
    }

    override fun onCleared() {
        loopJob?.cancel()
        pendingSave?.let { p -> CoroutineScope(Dispatchers.IO).launch { repo.save(p) } }
        sound.release()
        super.onCleared()
    }

    private companion object {
        const val READY_MS = 3000L
        const val TICK_MS = 50L
    }
}
