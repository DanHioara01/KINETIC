# iosApp — iOS entry point (Mac + Xcode required)

This folder holds the iOS application. It **cannot be built on Windows**:
Apple targets + CocoaPods + Xcode all need macOS.

## F5 Mac runbook

### 0. Precondiții
- Mac cu Xcode 16+ (comandă `xcode-select --install` pentru tool-uri)
- CocoaPods: `sudo gem install cocoapods`
- Cont Apple Developer (99$/an) pentru device real + App Store
  (simulatorul merge și fără, cu signing automat pe echipă personală)
- `pod repo update` înainte de prima instalare

### 1. XCFramework din modulul shared (fără plugin CocoaPods, ca să nu rupă build-ul de Windows)
```bash
cd Kinetic
./gradlew :shared:linkReleaseFrameworkIosArm64 :shared:linkReleaseFrameworkIosSimulatorArm64
xcodebuild -create-xcframework \
  -framework shared/build/bin/iosArm64/releaseFramework/Shared.framework \
  -framework shared/build/bin/iosSimulatorArm64/releaseFramework/Shared.framework \
  -output iosApp/Shared.xcframework
```
(Verifică exact căile de output la prima rulare — pot varia cu versiunea KGP.)

### 2. Proiectul Xcode
- Trage `Shared.xcframework` (construit la pasul 1) în target → Embed & Sign.
- Creează `iosApp.xcodeproj` în folderul ăsta (iOS App, SwiftUI, bundle id
  **`com.example.kinetic`** — trebuie să coincidă cu Android/Firebase).
- Adaugă `Podfile` (doar SDK-uri iOS — shared vine ca xcframework local):
  ```ruby
  platform :ios, '16.0'
  target 'iosApp' do
    use_frameworks!
    pod 'FirebaseAuth', '~> 11.0'
    pod 'RevenueCat', '~> 5.0'
  end
  ```
- `pod install` → deschide mereu `iosApp.xcworkspace` (nu `.xcodeproj`).
- Adaugă în target `GoogleService-Info.plist` (Firebase Console → proiectul
  `gymlog-6d133` → Add app iOS, același bundle id).

### 3. Capabilities + Info.plist (paritate cu AndroidManifest)
- Signing & Capabilities → **Background Modes**: Location updates, Background fetch, Remote notifications
- **Push Notifications** capability (pentru FCM, când se portează serviciul)
- Info.plist (Privacy keys — textele trebuie să explice DE CE, contează la review):
  - `NSLocationWhenInUseUsageDescription` — traseu cardio cât e deschisă aplicația
  - `NSLocationAlwaysAndWhenInUseUsageDescription` — continuare tracking în fundal
  - `NSCameraUsageDescription` — scanare coduri de bare alimente
  - `NSMotionUsageDescription` — estimare pași
- `KineticApp.swift` apelează deja `MainViewControllerKt.MainViewController()`
  (UI Compose shared). După `FirebaseApp.configure()`, cheamă din Swift:
  `SharedNotifyKt.initNotifiers()`, `AuthKt`/`LocationKt` init-urile —
  vezi comentariile din `KineticApp.swift`.

### 4. Hărți iOS
OSMDroid e Android-only. Pe iOS se folosește MapKit sau Google Maps SDK
(decizie F5 târziu, odată cu ecranul cardio shared). Până atunci, ecranul
de tracking live rămâne nativ per platformă.

### 5. TestFlight + App Store
- Scheme `iosApp` → Archive → Distribute → TestFlight.
- La review pregătește: justificare locație-background, flow de test pentru
  `Kinetic Pro` (cont sandbox), Politică de confidențialitate URL.
- Backend/AI: aceleași URL-uri de producție ca Androidul (vezi `ApiHosts`).

### Stadiu actual (Windows)
- `KineticApp.swift` hostează UI-ul Compose shared (neverificat pe Mac încă).
- Fișierele `*.ios.kt` din `shared/` (DB, Ktor Darwin, Auth, Location,
  Notify, Billing stub) se compilează prima oară pe Mac — marchează F5
  complet doar după `./gradlew :shared:compileKotlinIosSimulatorArm64` verde
  + rularea în simulator.
