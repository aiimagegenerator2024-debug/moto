# NEXUS 50 — Motorola Edge 40

A starter Android home-screen launcher project using a matte graphite, titanium and industrial-orange visual direction.

## Build with GitHub Actions

1. Create or open your GitHub repository.
2. Upload the **contents** of this ZIP so that `settings.gradle`, `app/`, and `.github/` are at the repository root.
3. Commit the files to the `main` branch (or `master`).
4. Open the repository's **Actions** tab.
5. Select **Build NEXUS 50 for Motorola Edge 40** and open the latest run.
6. When it succeeds, scroll to **Artifacts** and download `NEXUS-50-Moto-Edge-40-APK`.
7. Extract the downloaded artifact ZIP. It contains `app-debug.apk`.

## Current scope

This is an initial functional launcher prototype. It displays installed launchable apps, supports app-name filtering, and opens an app when tapped. It is not a custom ROM, and it does not yet include the final bespoke 3D icon pack or advanced launcher features.

## Build configuration

- Android Gradle Plugin: 8.7.3
- Gradle: 8.9
- Java: 17
- Compile SDK: 35
- Minimum Android version: API 26
- Application ID: `com.nexus50.moto`
