import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.interop.UIKitViewController
import androidx.compose.ui.window.ComposeUIViewController

import platform.UIKit.UIViewController
import kotlinx.cinterop.ExperimentalForeignApi


import app.ui.ContentView

//fun MainViewController() = ComposeUIViewController { App() }

@OptIn(ExperimentalForeignApi::class)
fun MainViewController(
    createUIViewController: () -> UIViewController
): UIViewController =
    ComposeUIViewController {
        ContentView {
            UIKitViewController(
                factory = createUIViewController,
                modifier = Modifier
                    .fillMaxSize() // .windowInsetsPadding(WindowInsets.systemBars),
            )
        }
    }

