# CatFlag architecture

CatFlag is split into three Gradle modules:

- Android: Jetpack Compose interface and Android-specific adapters.
- Windows: JavaFX desktop interface and Windows-specific adapters.
- Shared: Kotlin/JVM models, validation, JSON serialization and profiles.

The shared module compiles to JVM 17 bytecode for Android compatibility while using a JDK 21 toolchain. The Windows application targets JVM 21.

Platform-specific APIs must remain inside their respective application modules.
