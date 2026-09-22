import SwiftUI
import Shared

@main
struct KineticApp: App {
    var body: some Scene {
        WindowGroup {
            // F4 replaces this with the shared Compose Multiplatform UI
            // (ComposeUIViewController from the shared framework).
            ContentView()
        }
    }
}

struct ContentView: View {
    var body: some View {
        VStack(spacing: 12) {
            Text("KINETIC")
                .font(.largeTitle)
            Text(PlatformKt.sharedGreeting())
                .font(.footnote)
                .foregroundStyle(.secondary)
        }
    }
}
