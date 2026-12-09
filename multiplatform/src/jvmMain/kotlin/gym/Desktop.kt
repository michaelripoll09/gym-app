package gym

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application

fun main() = application {
    Window(onCloseRequest = ::exitApplication, title = "Gym App") {
        App("http://localhost:8080/api/v1")
    }
}
