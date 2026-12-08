package com.intervaltherapy.timer.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.media.MediaPlayer
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import com.intervaltherapy.timer.data.FinalSound
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/**
 * All sound output.
 *  - Beeps and chimes are synthesised as PCM and played with AudioTrack (no bundled audio files).
 *  - The voice cue uses TextToSpeech.
 *  - The custom message uses MediaPlayer.
 */
class SoundPlayer(private val context: Context) {

    private val handler = Handler(Looper.getMainLooper())
    private val sampleRate = 44100
    private val tracks = mutableSetOf<AudioTrack>()

    private var tts: TextToSpeech? = null
    private var ttsReady = false
    private var ttsFailed = false
    private var pendingSpeech: (() -> Unit)? = null

    private var player: MediaPlayer? = null
    private val _previewPlaying = MutableStateFlow(false)
    val previewPlaying: StateFlow<Boolean> = _previewPlaying.asStateFlow()

    private class Tone(
        val freqs: DoubleArray,
        val ms: Int,
        val gapMs: Int = 0,
        /** Exponential decay time constant in ms; 0 = flat tone with short fade-out. */
        val decayMs: Double = 0.0,
        val amp: Double = 0.6,
    )

    // ---- Cues -----------------------------------------------------------------------------

    /** Exercise start: one beep. */
    fun singleBeep(volume: Float) =
        playTones(listOf(Tone(doubleArrayOf(880.0), 220)), volume)

    /** Pause start: two beeps (lower pitch so it differs from the exercise cue). */
    fun doubleBeep(volume: Float) =
        playTones(listOf(Tone(doubleArrayOf(587.33), 140, gapMs = 110), Tone(doubleArrayOf(587.33), 140)), volume)

    fun chime(volume: Float) =
        playTones(
            listOf(Tone(doubleArrayOf(1046.5, 1318.5, 1568.0), 1800, decayMs = 450.0, amp = 0.85)),
            volume,
        )

    fun tripleAscending(volume: Float) =
        playTones(
            listOf(
                Tone(doubleArrayOf(523.25), 230, gapMs = 40),
                Tone(doubleArrayOf(659.25), 230, gapMs = 40),
                Tone(doubleArrayOf(783.99, 1567.98), 700, decayMs = 250.0),
            ),
            volume,
        )

    /** Plays the selected final sound. Falls back to the chime if voice or custom audio is unavailable. */
    fun playFinal(
        sound: FinalSound,
        locale: Locale,
        voiceText: String,
        customUri: String?,
        volume: Float,
    ) {
        stopAll()
        when (sound) {
            FinalSound.CHIME -> chime(volume)
            FinalSound.TRIPLE -> tripleAscending(volume)
            FinalSound.VOICE -> speak(voiceText, locale, volume) { chime(volume) }
            FinalSound.CUSTOM ->
                if (customUri == null) chime(volume)
                else playCustom(customUri, volume, preview = false) { chime(volume) }
        }
    }

    // ---- Custom audio (MediaPlayer) --------------------------------------------------------

    fun togglePreview(uri: String, volume: Float, onError: () -> Unit) {
        if (_previewPlaying.value) {
            stopPlayer()
        } else {
            stopAll()
            playCustom(uri, volume, preview = true, onError = onError)
        }
    }

    private fun playCustom(uri: String, volume: Float, preview: Boolean, onError: () -> Unit) {
        stopPlayer()
        try {
            val mp = MediaPlayer()
            player = mp
            mp.setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build()
            )
            mp.setDataSource(context, Uri.parse(uri))
            mp.setVolume(volume, volume)
            mp.setOnPreparedListener { prepared ->
                prepared.start()
                if (preview) _previewPlaying.value = true
            }
            mp.setOnCompletionListener { stopPlayer() }
            mp.setOnErrorListener { _, _, _ ->
                stopPlayer()
                onError()
                true
            }
            mp.prepareAsync()
        } catch (e: Exception) {
            stopPlayer()
            onError()
        }
    }

    private fun stopPlayer() {
        val mp = player
        player = null
        if (mp != null) {
            try { mp.stop() } catch (e: Exception) { /* not started yet */ }
            try { mp.release() } catch (e: Exception) { /* already released */ }
        }
        _previewPlaying.value = false
    }

    // ---- Text to speech --------------------------------------------------------------------

    private fun speak(text: String, locale: Locale, volume: Float, onFail: () -> Unit) {
        val run: () -> Unit = {
            val engine = tts
            if (engine == null) {
                onFail()
            } else {
                val r = engine.setLanguage(locale)
                if (r == TextToSpeech.LANG_MISSING_DATA || r == TextToSpeech.LANG_NOT_SUPPORTED) {
                    onFail()
                } else {
                    val params = Bundle().apply { putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, volume) }
                    engine.speak(text, TextToSpeech.QUEUE_FLUSH, params, "finish")
                }
            }
        }
        when {
            ttsFailed -> onFail()
            ttsReady -> run()
            else -> {
                pendingSpeech = run
                if (tts == null) {
                    tts = TextToSpeech(context) { status ->
                        if (status == TextToSpeech.SUCCESS) {
                            ttsReady = true
                            pendingSpeech?.invoke()
                        } else {
                            ttsFailed = true
                            onFail()
                        }
                        pendingSpeech = null
                    }
                }
            }
        }
    }

    // ---- Synthesis -------------------------------------------------------------------------

    private fun playTones(tones: List<Tone>, volume: Float) {
        val samples = render(tones)
        if (samples.isEmpty()) return
        try {
            val track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(sampleRate)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(samples.size * 2)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()
            track.write(samples, 0, samples.size)
            track.setVolume(volume.coerceIn(0f, 1f))
            track.play()
            tracks.add(track)
            val durationMs = samples.size * 1000L / sampleRate
            handler.postDelayed({ releaseTrack(track) }, durationMs + 300)
        } catch (e: Exception) {
            // Audio hardware unavailable: the session simply continues silently.
        }
    }

    private fun releaseTrack(track: AudioTrack) {
        tracks.remove(track)
        try { track.stop() } catch (e: Exception) { /* ignore */ }
        try { track.release() } catch (e: Exception) { /* ignore */ }
    }

    private fun render(tones: List<Tone>): ShortArray {
        val chunks = tones.map { t ->
            val n = t.ms * sampleRate / 1000
            val gap = t.gapMs * sampleRate / 1000
            val out = ShortArray(n + gap)
            val attack = (0.005 * sampleRate).toInt().coerceAtLeast(1)
            val release = (0.03 * sampleRate).toInt().coerceAtLeast(1)
            for (i in 0 until n) {
                val time = i.toDouble() / sampleRate
                var v = 0.0
                for (f in t.freqs) v += sin(2.0 * PI * f * time)
                v /= t.freqs.size
                var env = if (i < attack) i.toDouble() / attack else 1.0
                if (t.decayMs > 0) env *= exp(-time * 1000.0 / t.decayMs)
                val tail = n - i
                if (tail < release) env *= tail.toDouble() / release
                out[i] = (v * env * t.amp * Short.MAX_VALUE).toInt().toShort()
            }
            out
        }
        val total = chunks.sumOf { it.size }
        val all = ShortArray(total)
        var pos = 0
        for (c in chunks) {
            c.copyInto(all, pos)
            pos += c.size
        }
        return all
    }

    // ---- Lifecycle -------------------------------------------------------------------------

    /** Stops everything that is currently sounding. */
    fun stopAll() {
        stopPlayer()
        try { tts?.stop() } catch (e: Exception) { /* ignore */ }
        tracks.toList().forEach { releaseTrack(it) }
    }

    fun release() {
        stopAll()
        handler.removeCallbacksAndMessages(null)
        try { tts?.shutdown() } catch (e: Exception) { /* ignore */ }
        tts = null
        ttsReady = false
    }
}
