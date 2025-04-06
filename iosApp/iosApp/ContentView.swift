import UIKit
import SwiftUI
import ComposeApp

struct ComposeView: UIViewControllerRepresentable {

    func makeUIViewController(context: Context) -> UIViewController {
        MainViewControllerKt.MainViewController()
//            createUIViewController: {
//                let viewController = UIViewController()
//                viewController.view = UIImageView(image: UIImage(named: "screengrab"))
//                return viewController
//            }
//        )
    }

    func updateUIViewController(_ uiViewController: UIViewController, context: Context) {}
}

struct ContentView: View {
    var body: some View {
        ComposeView()
            .ignoresSafeArea(.all)
            // .ignoresSafeArea(.keyboard) // Compose has own keyboard handler
    }
}
