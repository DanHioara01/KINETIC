import SwiftUI
import Shared

@main
struct KineticApp: App {
    init() {
        // F5 Mac step: add GoogleService-Info.plist to the target, then
        // FirebaseApp.configure(). Notifications: request authorization
        // here and call SharedNotifyKt.initNotifiers() + auth/location
        // inits from Kotlin (see iosApp/README.md).
    }

    var body: some Scene {
        WindowGroup {
            ComposeView()
                .ignoresSafeArea(.all, edges: .bottom)
        }
    }
}

/// Hosts the shared Compose Multiplatform UI (shared MainViewController.kt).
struct ComposeView: UIViewControllerRepresentable {
    func makeUIViewController(context: Context) -> UIViewController {
        MainViewControllerKt.MainViewController()
    }

    func updateUIViewController(_ uiViewController: UIViewController, context: Context) {}
}
