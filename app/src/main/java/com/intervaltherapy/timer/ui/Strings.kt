package com.intervaltherapy.timer.ui

import androidx.compose.runtime.staticCompositionLocalOf
import com.intervaltherapy.timer.data.Lang
import java.util.Locale

/** All user-facing copy in English and Italian. Switching language is instant (no Activity restart). */
class Strs(val lang: Lang) {
    private fun tr(en: String, it: String) = if (lang == Lang.IT) it else en

    val locale: Locale get() = if (lang == Lang.IT) Locale.ITALIAN else Locale.ENGLISH

    // Setup
    val appTitle = tr("Interval Therapy Timer", "Timer Terapia a Intervalli")
    val soundOn = tr("Sound on", "Suono attivo")
    val soundOff = tr("Sound off", "Suono disattivato")
    val settings = tr("Settings", "Impostazioni")
    val cycles = tr("Cycles", "Cicli")
    val exerciseSeconds = tr("Exercise seconds", "Secondi di esercizio")
    val pauseSeconds = tr("Pause seconds", "Secondi di pausa")
    val unitTimes = tr("times", "volte")
    val unitSeconds = tr("seconds", "secondi")
    fun decrease(what: String) = tr("Decrease $what", "Diminuisci $what")
    fun increase(what: String) = tr("Increase $what", "Aumenta $what")
    fun totalTime(sec: Int) = tr("Total time: ", "Tempo totale: ") + duration(sec)
    val legendExercise = tr("1 beep: exercise starts", "1 beep: inizia l'esercizio")
    val legendPause = tr("2 beeps: pause starts", "2 beep: inizia la pausa")
    val legendFinal = tr("Chime: session complete", "Suono finale: sessione completata")
    val start = tr("START", "AVVIA")

    // Session
    val getReady = tr("GET READY", "PRONTI")
    val exercise = tr("EXERCISE", "ESERCIZIO")
    val pausePhase = tr("PAUSE", "PAUSA")
    fun cycleXofY(x: Int, y: Int) = tr("Cycle $x of $y", "Ciclo $x di $y")
    fun secondsRemaining(n: Int) = tr("$n seconds remaining", "$n secondi rimanenti")
    val paused = tr("Paused", "In pausa")
    val pauseButton = tr("Pause", "Pausa")
    val resumeButton = tr("Resume", "Riprendi")
    val stopButton = tr("Stop", "Ferma")
    val stopTitle = tr("Stop the session?", "Fermare la sessione?")
    val stopBody = tr("Your progress in this session will be lost.", "I progressi di questa sessione andranno persi.")
    val stopConfirm = tr("Stop", "Ferma")
    val stopCancel = tr("Keep going", "Continua")
    fun sessionProgress(percent: Int) = tr("Session progress $percent percent", "Avanzamento sessione $percent per cento")

    // Finish
    val defaultMessage = tr("Well done! Session complete", "Ben fatto! Sessione completata")
    val cyclesCompleted = tr("Cycles completed", "Cicli completati")
    val totalTimeLabel = tr("Total time", "Tempo totale")
    val repeat = tr("Repeat", "Ripeti")
    val backToSetup = tr("Back to setup", "Torna alla configurazione")

    // Settings
    val settingsTitle = tr("Settings", "Impostazioni")
    val back = tr("Back", "Indietro")
    val language = tr("Language", "Lingua")
    val volume = tr("Sound volume", "Volume del suono")
    val vibration = tr("Vibration", "Vibrazione")
    val finalSound = tr("Final sound", "Suono finale")
    val soundChime = tr("Pleasant chime", "Campanello piacevole")
    val soundTriple = tr("Triple ascending tone", "Tre note ascendenti")
    val soundVoice = tr("Voice: \"Finished\"", "Voce: \"Finito\"")
    val soundCustom = tr("Custom audio", "Audio personalizzato")
    val voiceText = tr("Finished", "Finito")
    val testSound = tr("Test final sound", "Prova il suono finale")
    val customAudio = tr("Custom audio message", "Messaggio audio personalizzato")
    val chooseFile = tr("Choose audio file", "Scegli file audio")
    val noFile = tr("No file selected", "Nessun file selezionato")
    val preview = tr("Play preview", "Ascolta anteprima")
    val stopPreview = tr("Stop preview", "Ferma anteprima")
    val removeFile = tr("Remove audio file", "Rimuovi file audio")
    val audioError = tr("This audio file could not be played.", "Impossibile riprodurre questo file audio.")
    val appLogo = tr("App logo", "Logo dell'app")
    val chooseImage = tr("Choose image", "Scegli immagine")
    val resetLogo = tr("Reset to default logo", "Ripristina logo predefinito")
    val logoPreview = tr("Logo preview", "Anteprima del logo")
    val finalMessage = tr("Final message", "Messaggio finale")
    val restAfterLastToggle = tr("Rest after the last exercise", "Pausa dopo l'ultimo esercizio")
    val getReadyToggle = tr("3-second \"Get ready\" countdown", "Conto alla rovescia \"Pronti\" di 3 secondi")
    val colourSet = tr("Colour set", "Colori")
    val paletteClassic = tr("Classic", "Classico")
    val paletteLazio = "Lazio"
    val paletteRoma = "Roma"
    val paletteLinen = "Sunlit Linen"
    val paletteMist = "Nordic Mist"
    val darkTheme = tr("Dark theme", "Tema scuro")

    fun duration(sec: Int): String {
        val h = sec / 3600
        val m = (sec % 3600) / 60
        val s = sec % 60
        return when {
            h > 0 -> "$h h $m min $s s"
            m > 0 -> "$m min $s s"
            else -> "$s s"
        }
    }

    // ---- Saved timers ----
    val savedTimers = tr("My timers", "I miei timer")
    val saveAs = tr("Save as\u2026", "Salva come\u2026")
    val update = tr("Update", "Aggiorna")
    val saveAsNew = tr("Save as new", "Salva come nuovo")
    val timerName = tr("Timer name", "Nome del timer")
    val namePrivacyTip = tr("Tip: use initials or a code, not full names.", "Suggerimento: usa le iniziali o un codice, non il nome completo.")
    val rename = tr("Rename", "Rinomina")
    val delete = tr("Delete", "Elimina")
    fun deleteTimerTitle(name: String) = tr("Delete \"$name\"?", "Eliminare \"$name\"?")
    val cancel = tr("Cancel", "Annulla")
    val save = tr("Save", "Salva")
    val errNameEmpty = tr("Please type a name.", "Scrivi un nome.")
    val errNameTooLong = tr("Use at most 30 characters.", "Usa al massimo 30 caratteri.")
    val errFull = tr("You can save up to 20 timers. Delete one first.", "Puoi salvare fino a 20 timer. Eliminane uno prima.")
    fun overwriteTitle(name: String) = tr("\"$name\" already exists. Replace it?", "\"$name\" esiste gi\u00e0. Sostituirlo?")
    val errNameUsed = tr("That name is already used.", "Questo nome \u00e8 gi\u00e0 in uso.")
    val moreOptions = tr("Rename or delete", "Rinomina o elimina")
    val modeCycles = tr("Cycles", "Cicli")
    val modeMinutes = tr("Minutes", "Minuti")
    val minutesLabel = tr("Minutes", "Minuti")
    val unitMinutes = tr("minutes", "minuti")
    fun cyclesResult(n: Int) = tr(if (n == 1) "= 1 cycle" else "= $n cycles", if (n == 1) "= 1 ciclo" else "= $n cicli")
    private fun mmss(sec: Int) = "${sec / 60}:${(sec % 60).toString().padStart(2, '0')}"
    /** Warning shown in Minutes mode when the whole cycles cannot match the target exactly. */
    fun minutesNote(totalSec: Int, targetMin: Int): String {
        val diff = totalSec - targetMin * 60
        return if (diff > 0) tr("Session lasts ${mmss(totalSec)} \u00b7 +${mmss(diff)} over $targetMin min",
            "La sessione dura ${mmss(totalSec)} \u00b7 +${mmss(diff)} oltre $targetMin min")
        else tr("Session lasts ${mmss(totalSec)} \u00b7 \u2212${mmss(-diff)} under $targetMin min",
            "La sessione dura ${mmss(totalSec)} \u00b7 \u2212${mmss(-diff)} sotto $targetMin min")
    }
    val saveRoutine = tr("+ Save routine", "+ Salva routine")
    val soundsLegendTitle = tr("What the sounds mean", "Cosa significano i suoni")
    fun moreFor(name: String) = tr("More options for $name", "Altre opzioni per $name")
    val replace = tr("Replace", "Sostituisci")
    fun loadTimer(name: String) = tr("Load timer $name", "Carica il timer $name")
}

val LocalStrs = staticCompositionLocalOf { Strs(Lang.EN) }
