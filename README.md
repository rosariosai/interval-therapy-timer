# Interval Therapy Timer

A calm, accessible interval timer for therapy exercises. Set the number of cycles, the exercise time and the pause time, press START, and follow the colour: green for exercise, coral for pause. Large buttons and large numbers, readable at a glance by all ages.

Android 8.0 or newer, portrait only, English and Italian. No ads, no account, no internet access, no data leaves the phone.

| Setup | Exercise | Pause | Settings |
|---|---|---|---|
| <img src="docs/screenshots/1-setup.png" width="200"> | <img src="docs/screenshots/2-exercise.png" width="200"> | <img src="docs/screenshots/3-pause.png" width="200"> | <img src="docs/screenshots/5-settings.png" width="200"> |

## What it does

- **Setup:** cycles (1 to 99), exercise seconds (1 to 600), pause seconds (0 to 600). Tap the round - and + buttons, or hold them to repeat quickly. The total time is shown live.
- **Session:** optional 3-second "Get ready", then a big ring with the seconds left, the phase (EXERCISE or PAUSE), "Cycle X of Y" and a bar for the whole session. One beep starts an exercise, two beeps start a pause, and a final sound ends the session. Pause/Resume and Stop (with confirmation). The screen stays on.
- **Finish:** a congratulation message you can change, a summary, and Repeat or Back to setup.
- **Settings:** English or Italiano, sound volume, vibration, final sound (chime, three rising tones, a spoken "Finished" / "Finito", or your own audio file), your own logo, final message, Get ready on or off, dark theme.
- All settings are remembered.

## Install

**With Obtainium (updates automatically):**
1. Install [Obtainium](https://github.com/ImranR98/Obtainium).
2. Add app, paste this repository's address, and install the latest release.

**By hand:** download the `.apk` from the [Releases](../../releases) page, open it on the phone, and allow installing from your browser or Files app when asked.

## Build

Needs JDK 17 and the Android SDK 35.

```
./gradlew assembleDebug        # Windows: .\gradlew.bat assembleDebug
```

The APK is in `app/build/outputs/apk/debug/`. Create `local.properties` with `sdk.dir=<path to your Android SDK>` if you do not use Android Studio.

## Made with

Kotlin, Jetpack Compose, Material Design 3, Jetpack DataStore. Sounds are synthesised in the app. Font: Poppins (SIL Open Font License 1.1).

## License

MIT, see [LICENSE](LICENSE). The Poppins font keeps its own SIL Open Font License 1.1.
