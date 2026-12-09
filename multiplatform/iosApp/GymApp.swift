import SwiftUI
import GymClient

@main
struct GymApp: App {
    var body: some Scene {
        WindowGroup {
            GymScreen().ignoresSafeArea(.container)
        }
    }
}

struct GymScreen: UIViewControllerRepresentable {
    func makeUIViewController(context: Context) -> UIViewController {
        MainViewControllerKt.MainViewController()
    }

    func updateUIViewController(_ uiViewController: UIViewController, context: Context) {}
}
