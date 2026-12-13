# Interval Therapy Timer

A calm, accessible interval timer for therapy exercises. Set the number of cycles (or the total minutes), the exercise time and the pause time, press START, and follow the colour: green for exercise, coral for pause. Large buttons and large numbers, readable at a glance by all ages.

Android 8.0 or newer, portrait only, English and Italian. No ads, no account, no internet access, no data leaves the phone.

| Setup | Minutes | Exercise | Pause | Colours |
|---|---|---|---|---|
| <img src="docs/screenshots/1-setup-v14.png" width="170"> | <img src="docs/screenshots/2-minutes-v14.png" width="170"> | <img src="docs/screenshots/3-exercise-v14.png" width="170"> | <img src="docs/screenshots/4-pause-v14.png" width="170"> | <img src="docs/screenshots/5-colours-v14.png" width="170"> |

## What it does

- **Setup:** cycles (1 to 99), exercise seconds (1 to 600), pause seconds (0 to 600). Tap the round - and + buttons, or hold them to repeat quickly. The total time is shown live.
- **Cycles or minutes:** a switch inside the first card lets you set the session length as a number of cycles or as total minutes (1 to 180). In Minutes mode the app picks the whole number of cycles nearest to your target and shows a warning when the real total is a little longer or shorter.
- **Saved timers:** save the current setup under a name ("Save as..."), load it with one tap from the row at the top of the setup screen, long-press a name to rename or delete. Up to 20 timers, names up to 30 characters. Tip: use initials or a code, not full names. Everything stays on the phone.
- **Session:** optional 3-second "Get ready", then a big ring with the seconds left, the phase (EXERCISE or PAUSE), "Cycle X of Y" and a bar for the whole session. One beep starts an exercise, two beeps start a pause, and a final sound ends the session. Pause/Resume and Stop (with confirmation). The screen stays on.
- **Finish:** a congratulation message you can change, a summary, and Repeat or Back to setup.
- **Settings:** English or Italiano, sound volume, vibration, final sound (chime, three rising tones, a spoken "Finished" / "Finito", or your own audio file), your own logo, final message, Get ready on or off, dark theme, and a colour set (Classic teal, Lazio, Roma, Sunlit Linen or Nordic Mist).
- All settings are remembered.

## Install

**With Obtainium (updates automatically):**
1. Install [Obtainium](https://github.com/ImranR98/Obtainium).
2. Add app, paste this repository's address, and install the latest release.

**By hand:** download the `.apk` from the [Releases](../../releases) page, open it on the phone, and allow installing from your browser or Files app when asked.

## Build

Needs JDK 17 and the Android SDK 36.

```
./gradlew assembleDebug        # Windows: .\gradlew.bat assembleDebug
./gradlew testDebugUnitTest    # unit tests (saved timers, minutes mode)
```

The APK is in `app/build/outputs/apk/debug/`. Create `local.properties` with `sdk.dir=<path to your Android SDK>` if you do not use Android Studio.

## Made with

Kotlin, Jetpack Compose, Material Design 3, Jetpack DataStore. Sounds are synthesised in the app. Font: Poppins (SIL Open Font License 1.1).

## License

MIT, see [LICENSE](LICENSE). The Poppins font keeps its own SIL Open Font License 1.1.
