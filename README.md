# CatFlag

CatFlag 0.2.0 is a cross-platform game-configuration utility with:
- Android UI: Jetpack Compose
- Windows UI: JavaFX
- Shared application logic: Kotlin/JVM
- Configuration format: JSON
- Roblox FFlag catalog: dated snapshot of names published in Roblox's official local Fast Flag allowlist announcement
- Android advanced integration: Shizuku API 13.1.5

## Requirements
- JDK 21
- Gradle wrapper (the wrapper properties target Gradle 8.13)
- Android SDK Platform 36 and Build Tools installed for Android builds

## Modules
- `shared`: models, FFlag validation, search, JSON serialization, profile logic and Roblox allowlist catalog.
- `androidApp`: Android application, Shizuku connection and permission status.
- `windowsApp`: Windows desktop application.

## Shizuku on Android
CatFlag integrates the official Shizuku API and provider. The Android Optimizer screen can:
- Detect whether the Shizuku binder/service is available.
- Check whether CatFlag has Shizuku permission.
- Request permission through Shizuku's own permission dialog.
- Display the service UID (ADB/Shell or root).

This first integration milestone only connects to Shizuku and checks authorization. It does not yet execute privileged optimization commands. Future operations will be added individually, with clear explanations and permission checks.

Shizuku does not automatically grant root. The available operations depend on whether its service runs with ADB/Shell or root identity, Android version, and device restrictions. On non-rooted devices, Shizuku must be started again after reboot. See the official documentation:
- https://github.com/RikkaApps/Shizuku-API
- https://shizuku.rikka.app/

## Roblox allowlist
CatFlag includes a dated snapshot of the flags named in Roblox's official announcement:

https://devforum.roblox.com/t/allowlist-for-local-client-configuration-via-fast-flags/3966569/

The catalog intentionally does not prescribe values. Roblox may change the allowlist at any time, and a name in this snapshot is not a guarantee that it remains accepted by every client version. Review the official source before relying on a flag.

CatFlag's shared configuration core validates every exported/imported flag against its bundled allowlist snapshot and checks each value's declared type. It can serialize valid selections to Roblox-style JSON and reject unknown names on import. Platform-specific direct application, user-approved file access and backup/restore are separate steps and must never claim success without verifying the write. CatFlag does not modify Roblox memory, executables, security controls or bypass platform protections.

## FastFlag application

- The shared module validates selected flags against the bundled Roblox allowlist and validates each value before JSON export.
- Windows includes direct file application to a `ClientSettings` folder explicitly selected by the user. If a configuration already exists, CatFlag creates a timestamped backup before replacing it. A restore control is available in the Windows editor.
- Android includes JSON import/export through Android's Storage Access Framework. Standard Android app sandboxing does not let CatFlag silently write into Roblox's private app data. Shizuku is currently only connected for service/permission detection; it does not yet perform privileged file operations.
- Export/import does not guarantee that Roblox will accept every value or that performance will improve. Restart Roblox and verify behavior. The bundled allowlist is a dated snapshot and must be checked against Roblox's current publication.

## Multi-game architecture

CatFlag now includes a shared, searchable game catalog used by both Android and Windows.

The first catalog includes:
- Roblox (existing configuration tools)
- Minecraft
- Escape the Backrooms
- Phasmophobia
- Lethal Company
- Content Warning
- Sons of the Forest
- Counter-Strike 2
- Grand Theft Auto V
- Terraria

Only Roblox is marked as available in this milestone. The other titles are planned catalog entries; their listed capabilities describe development targets, not working optimizers. Capabilities are recorded per platform because a feature available on Windows may not be possible on Android or Linux.

The shared game catalog provides stable game IDs, categories, platform support, capability declarations, and name/category search. Android and Windows render the same catalog through their own native interfaces.

Game modules are built into the application for now. CatFlag does not download or execute third-party module code. Future module distribution must use a trusted, verifiable format and must never load arbitrary scripts. Each game integration must use documented settings and supported APIs, create backups before changing files, and avoid injection, memory modification, anti-cheat interference, or protection bypasses.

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

On Windows PowerShell use `.gradlew.bat` instead of `./gradlew`.

## Current limitations
- Shizuku integration currently detects service state and handles CatFlag authorization; privileged optimization actions are not implemented yet.
- Android FFlags and allowlist selections are currently held in memory and are lost when the app closes.
- Profiles and persistent storage are still planned.
- CPU/RAM fields are placeholders until platform-specific metric providers are implemented.
