# COMP1786 Mobile Application Design and Development – Coursework

| Folder | Coursework | Description | How to run |
|---|---|---|---|
| `CW1/` | CW1 | Conference platform: native Android admin app + .NET MAUI user app + Firebase | See [`CW1/README.md`](CW1/README.md) |
| `CW2/Exercise1-BMI/` | CW2 (logbook) Exercise 1 | BMI calculator with units, validation and colour-coded categories | Open the folder in Android Studio → Run |
| `CW2/Exercise2-EventManager/` | CW2 (logbook) Exercise 2 | Event Manager: list and add events (in memory) with validation | Open the folder in Android Studio → Run |
| `CW2/Exercise3-Persistence/` | CW2 (logbook) Exercise 3 | Event Manager with SQLite: add, edit, delete and status | Open the folder in Android Studio → Run |

All Android projects use Java, Gradle 8.7, AGP 8.5.2, compileSdk 34 and minSdk 24.

Command-line build for any Android project (run inside its folder):
```
gradlew.bat assembleDebug testDebugUnitTest
```
The APK is created at `app\build\outputs\apk\debug\app-debug.apk`.

`local.properties` (the Android SDK path) is not committed. Android Studio creates it automatically the first time a project is opened; for command-line builds create it with one line: `sdk.dir=<path to your Android SDK>`.
