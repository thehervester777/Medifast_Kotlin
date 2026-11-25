import SwiftUI
import UIKit
import Shared

/// Hosts the shared Compose Multiplatform UI.
struct ComposeView: UIViewControllerRepresentable {
    func makeUIViewController(context: Context) -> UIViewController {
        MainViewControllerKt.MainViewController()
    }

    func updateUIViewController(_ uiViewController: UIViewController, context: Context) {}
}

struct ContentView: View {
    var body: some View {
        // Compose draws edge to edge and handles safe-area and keyboard insets itself.
        ComposeView()
            .ignoresSafeArea(.all)
            .ignoresSafeArea(.keyboard)
    }
}
