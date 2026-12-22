# M4 Pure Launcher

A small, native Android TV launcher project prepared for the Haier MatrixTV DR / Android TV 14 target.

## Current implementation

- A clean home screen with one prominent **Все приложения** button.
- Automatically discovers launchable apps through Android's `LEANBACK_LAUNCHER` and `LAUNCHER` intent categories.
- Prefers the TV/Leanback entry when a package offers one; falls back to a normal launcher entry for packages without a TV entry.
- Displays each package once, with its installed app icon and label.
- Opens apps using their exported launcher activity.
- Refreshes the list on demand and when packages are installed, removed, or changed while the app list is open.
- Supports D-pad navigation and OK/Enter selection.
- No Internet permission, no root, no overlay, no boot-time service, no usage-access request, and no `QUERY_ALL_PACKAGES` permission.

## Target configuration

- Application ID: `com.haier.m4pure`
- Minimum Android: API 23
- Compile SDK: 35
- Target SDK: 34 (Android 14)
- Java source compatibility: 11
- No third-party runtime libraries

The project is configured for Android TV 14, but it has not yet been tested on the physical Haier television. The television's exact chipset and firmware-specific launcher behavior have not been independently verified.

## Build an APK

The current execution environment does not contain the Android SDK or Gradle and has no access to download them, so an APK could not be compiled here. To build on a computer with Android Studio installed:

1. Install Android Studio with Android SDK Platform 35 and Android SDK Build-Tools.
2. Open this `M4PureLauncher` folder as an existing Gradle project.
3. Allow Gradle sync to complete. The project uses Android Gradle Plugin 8.6.1 and needs Gradle 8.7 or a compatible Gradle 8.x release.
4. Select **Build → Build Bundle(s) / APK(s) → Build APK(s)**.
5. The debug APK will be created under `app/build/outputs/apk/debug/` (with application ID `com.haier.m4pure.debug`). For a normal installable release build, use the `release` variant and sign it with your own key.

If building from a terminal with Gradle installed, run:

```bash
gradle assembleDebug
```

## Install and choose as Home app

Install the generated APK with Android Studio's device tools or `adb install`. Press the TV remote's Home button and choose **M4 Pure Launcher** if the firmware offers a Home-app chooser. The exact menu for changing the default Home app varies by TV firmware.

Keep the original Haier launcher installed. If the firmware allows changing the default Home app, you can switch back to the original launcher from the system's default-app/Home-app settings.

## Scope and limitations

The app lists applications that expose a standard Android launcher activity. Apps with no exported launcher activity, disabled apps, some system-only components, and apps hidden by the TV's profile/firmware may not appear. No launcher can safely start an app that the app itself or the firmware does not expose for launching.

This project does not modify firmware, system partitions, CPU/GPU settings, or system applications. Performance and compatibility still need to be verified on the actual TV before making it the default launcher.
