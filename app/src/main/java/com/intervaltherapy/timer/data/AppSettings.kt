package com.intervaltherapy.timer.data

enum class Lang(val code: String) {
    EN("en"), IT("it");

    companion object {
        fun from(code: String?): Lang = entries.firstOrNull { it.code == code } ?: EN
    }
}

enum class FinalSound {
    CHIME, TRIPLE, VOICE, CUSTOM;

    companion object {
        fun from(name: String?): FinalSound = entries.firstOrNull { it.name == name } ?: CHIME
    }
}

object Limits {
    const val CYCLES_MIN = 1
    const val CYCLES_MAX = 99
    const val EXERCISE_MIN = 1
    const val EXERCISE_MAX = 600
    const val PAUSE_MIN = 0
    const val PAUSE_MAX = 600
}

/** Everything the user can configure. All of it is persisted in DataStore. */
data class AppSettings(
    val cycles: Int = 5,
    val exerciseSec: Int = 30,
    val pauseSec: Int = 15,
    val language: Lang = Lang.EN,
    val darkTheme: Boolean = false,
    val soundEnabled: Boolean = true,
    val volume: Float = 0.8f,
    val vibration: Boolean = true,
    val finalSound: FinalSound = FinalSound.CHIME,
    val customAudioUri: String? = null,
    val customAudioName: String? = null,
    val logoUri: String? = null,
    /** Empty means "use the default message of the current language". */
    val finalMessage: String = "",
    val getReady: Boolean = true,
) {
    /** Same formula as the design: every cycle is exercise + pause. */
    val totalSeconds: Int get() = cycles * (exerciseSec + pauseSec)
}
