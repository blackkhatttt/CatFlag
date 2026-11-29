# CatFlag

CatFlag 0.1.1 is a cross-platform game-configuration utility with:
- Android UI: Jetpack Compose
- Windows UI: JavaFX
- Shared application logic: Kotlin/JVM
- Configuration format: JSON
- Roblox FFlag catalog: snapshot of names published in Roblox's official local Fast Flag allowlist announcement

## Requirements
- JDK 21
- Gradle wrapper (the wrapper properties target Gradle 8.13)
- Android SDK Platform 36 and Build Tools installed for Android builds

## Modules
- `shared`: models, FFlag validation, search, JSON serialization, profile logic and Roblox allowlist catalog.
- `androidApp`: Android application.
- `windowsApp`: Windows desktop application.

## Roblox allowlist
CatFlag includes a dated snapshot of the flags named in Roblox's official announcement:

https://devforum.roblox.com/t/allowlist-for-local-client-configuration-via-fast-flags/3966569/

The catalog intentionally does not prescribe values. Roblox may change the allowlist at any time, and a name in this snapshot is not a guarantee that it remains accepted by every client version. Review the official source before relying on a flag.

CatFlag only edits user-provided configuration data. It does not modify Roblox memory, executables, security controls or bypass platform protections.

## Build
The Gradle wrapper scripts and wrapper JAR are intentionally not bundled in this starter archive.
If Gradle is installed, run once from the project root:

```bash
gradle wrapper --gradle-version 8.13
```

Then:
```bash
./gradlew :shared:test
./gradlew :windowsApp:build
./gradlew :androidApp:assembleDebug
```

On Windows PowerShell use `.\gradlew.bat` instead of `./gradlew`.

## Current limitations
- Android FFlags and allowlist selections are currently held in memory and are lost when the app closes.
- Profiles and persistent storage are still planned.
- CPU/RAM fields are placeholders until platform-specific metric providers are implemented.
