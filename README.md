# CatFlag

CatFlag 0.1.0 is a cross-platform game-configuration utility with:
- Android UI: Jetpack Compose
- Windows UI: JavaFX
- Shared application logic: Kotlin/JVM
- Configuration format: JSON

## Requirements
- JDK 21
- Gradle wrapper (the wrapper properties target Gradle 8.13)
- Android SDK Platform 36 and Build Tools installed for Android builds

## Modules
- `shared`: models, FFlag validation, search, JSON serialization and profile logic.
- `androidApp`: Android application.
- `windowsApp`: Windows desktop application.

## Build
The Gradle wrapper scripts and wrapper JAR are intentionally not bundled in this starter archive.
If Gradle is installed, run once from the project root:

```bash
gradle wrapper --gradle-version 8.13
```

Then:
```bash
./gradlew :shared:test
./gradlew :windowsApp:run
./gradlew :androidApp:assembleDebug
```

On Windows PowerShell use `.\gradlew.bat` instead of `./gradlew`.

## Scope notes
- The current UI is a functional navigation skeleton, not the finished editor.
- CPU/RAM fields are placeholders until platform-specific metric providers are implemented.
- Roblox integration is not implemented. Future integration must use currently supported, user-accessible configuration mechanisms and must not modify Roblox memory, executables or security controls.
- A flag name or JSON value is not proof that Roblox currently accepts that flag. Compatibility data must be sourced and dated before being presented as verified.
