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
    /** When false (default) the session ends with the last exercise; when true the last cycle also runs its pause. */
    val restAfterLast: Boolean = false,
) {
    /** Every cycle is exercise + pause; the pause after the last exercise only counts when [restAfterLast] is on. */
    val totalSeconds: Int get() = cycles * (exerciseSec + pauseSec) - if (restAfterLast) 0 else pauseSec
}
