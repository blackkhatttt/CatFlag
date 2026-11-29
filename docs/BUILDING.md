# Building CatFlag

1. Install JDK 21.
2. Install Android Studio and Android SDK Platform 36 for Android builds.
3. Generate the Gradle wrapper with `gradle wrapper --gradle-version 8.13`.
4. Run `./gradlew :shared:test`.
5. Run `./gradlew :windowsApp:run` for the desktop skeleton.
6. Run `./gradlew :androidApp:assembleDebug` for the Android debug APK.

The first build downloads Gradle plugins and dependencies.
