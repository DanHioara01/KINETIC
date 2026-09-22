# iosApp — iOS entry point (Mac + Xcode required)

This folder holds the iOS application. It **cannot be built on Windows**:
Apple targets need macOS with Xcode.

## Setup on a Mac

1. Open this folder in Xcode (or run the KMP wizard to generate
   `iosApp.xcodeproj`; bundle id must stay `com.example.kinetic`).
2. Add a **Framework Search Path** to the shared module output:
   `../shared/build/xcframeworks` (built via
   `./gradlew :shared:assembleSharedXCFramework` — Mac only).
3. Capabilities needed (match Android): Location (Always + When In Use),
   Notifications, Background Modes (location + fetch), HealthKit (optional).
4. Signing: personal team is enough for debug; Apple Developer ($99/an)
   for App Store.

## Staged plan

- **F0 (now):** stub SwiftUI screen calling `PlatformKt.sharedGreeting()`
  to prove the shared framework links.
- **F4:** replace `ContentView` with Compose Multiplatform UI
  (`ComposeUIViewController`), sharing all feature screens with Android.
- **F5:** App Store Connect listing, screenshots, review notes
  (location + purchases justification).

Backend / Firebase project / AI server are reused unchanged.
