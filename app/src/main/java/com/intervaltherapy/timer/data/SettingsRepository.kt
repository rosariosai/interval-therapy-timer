package com.intervaltherapy.timer.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "interval_therapy_settings")

class SettingsRepository(private val context: Context) {

    private object K {
        val cycles = intPreferencesKey("cycles")
        val exercise = intPreferencesKey("exercise_sec")
        val pause = intPreferencesKey("pause_sec")
        val language = stringPreferencesKey("language")
        val dark = booleanPreferencesKey("dark_theme")
        val palette = stringPreferencesKey("palette")
        val sound = booleanPreferencesKey("sound_enabled")
        val volume = floatPreferencesKey("volume")
        val vibration = booleanPreferencesKey("vibration")
        val finalSound = stringPreferencesKey("final_sound")
        val customUri = stringPreferencesKey("custom_audio_uri")
        val customName = stringPreferencesKey("custom_audio_name")
        val logoUri = stringPreferencesKey("logo_uri")
        val message = stringPreferencesKey("final_message")
        val getReady = booleanPreferencesKey("get_ready")
        val restAfterLast = booleanPreferencesKey("rest_after_last")
        val minutesMode = booleanPreferencesKey("minutes_mode")
        val targetMinutes = intPreferencesKey("target_minutes")
        val savedTimers = stringPreferencesKey("saved_timers")
        val selectedTimer = stringPreferencesKey("selected_timer")
    }

    val settings: Flow<AppSettings> = context.dataStore.data
        .catch { if (it is IOException) emit(emptyPreferences()) else throw it }
        .map { p ->
            val d = AppSettings()
            val timers = SavedTimers.decode(p[K.savedTimers])
            AppSettings(
                cycles = (p[K.cycles] ?: d.cycles).coerceIn(Limits.CYCLES_MIN, Limits.CYCLES_MAX),
                exerciseSec = (p[K.exercise] ?: d.exerciseSec).coerceIn(Limits.EXERCISE_MIN, Limits.EXERCISE_MAX),
                pauseSec = (p[K.pause] ?: d.pauseSec).coerceIn(Limits.PAUSE_MIN, Limits.PAUSE_MAX),
                language = Lang.from(p[K.language]),
                darkTheme = p[K.dark] ?: d.darkTheme,
                palette = Palette.from(p[K.palette]),
                soundEnabled = p[K.sound] ?: d.soundEnabled,
                volume = (p[K.volume] ?: d.volume).coerceIn(0f, 1f),
                vibration = p[K.vibration] ?: d.vibration,
                finalSound = FinalSound.from(p[K.finalSound]),
                customAudioUri = p[K.customUri],
                customAudioName = p[K.customName],
                logoUri = p[K.logoUri],
                finalMessage = p[K.message] ?: d.finalMessage,
                getReady = p[K.getReady] ?: d.getReady,
                restAfterLast = p[K.restAfterLast] ?: d.restAfterLast,
                minutesMode = p[K.minutesMode] ?: d.minutesMode,
                targetMinutes = (p[K.targetMinutes] ?: d.targetMinutes).coerceIn(Duration.MINUTES_MIN, Duration.MINUTES_MAX),
                savedTimers = timers,
                selectedTimer = SavedTimers.find(timers, p[K.selectedTimer])?.name,
            ).normalized()
        }

    suspend fun save(s: AppSettings) {
        context.dataStore.edit { p ->
            p[K.cycles] = s.cycles
            p[K.exercise] = s.exerciseSec
            p[K.pause] = s.pauseSec
            p[K.language] = s.language.code
            p[K.dark] = s.darkTheme
            p[K.palette] = s.palette.name
            p[K.sound] = s.soundEnabled
            p[K.volume] = s.volume
            p[K.vibration] = s.vibration
            p[K.finalSound] = s.finalSound.name
            p[K.message] = s.finalMessage
            p[K.getReady] = s.getReady
            p[K.restAfterLast] = s.restAfterLast
            p[K.minutesMode] = s.minutesMode
            p[K.targetMinutes] = s.targetMinutes
            setOrRemove(p, K.savedTimers, if (s.savedTimers.isEmpty()) null else SavedTimers.encode(s.savedTimers))
            setOrRemove(p, K.selectedTimer, s.selectedTimer)
            setOrRemove(p, K.customUri, s.customAudioUri)
            setOrRemove(p, K.customName, s.customAudioName)
            setOrRemove(p, K.logoUri, s.logoUri)
        }
    }

    private fun setOrRemove(p: androidx.datastore.preferences.core.MutablePreferences, key: Preferences.Key<String>, v: String?) {
        if (v == null) p.remove(key) else p[key] = v
    }
}
