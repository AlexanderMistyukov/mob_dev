// Лаб. работа 5
// Вариант 9
package org.example.project

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import com.arkivanov.decompose.DefaultComponentContext
import com.arkivanov.decompose.extensions.compose.lifecycle.LifecycleController
import com.arkivanov.essenty.lifecycle.LifecycleRegistry
import io.github.vinceglb.filekit.FileKit
import org.example.project.component.RootComponentImpl
import javax.swing.SwingUtilities

fun main() {
    // инициализация FileKit: идентификатор приложения определяет папку данных на десктопе;
    // главное - вызвать её до создания корневого компонента
    FileKit.init(appId = "GradesList")

    val lifecycle = LifecycleRegistry()
    val rootComponent = runOnUiThread {
        RootComponentImpl(
            platform = JVMPlatform(),
            componentContext = DefaultComponentContext(lifecycle = lifecycle)
        )
    }

    application {
        val windowState = rememberWindowState()
        LifecycleController(lifecycle, windowState)

        Window(
            state = windowState,
            onCloseRequest = ::exitApplication,
            title = "Список оценок"
        ) {
            App(rootComponent)
        }
    }
}

fun <T> runOnUiThread(block: () -> T): T {
    if (SwingUtilities.isEventDispatchThread()) {
        return block()
    }
    var error: Throwable? = null
    var result: T? = null
    SwingUtilities.invokeAndWait {
        try {
            result = block()
        } catch (e: Throwable) {
            error = e
        }
    }
    error?.also { throw it }
    @Suppress("UNCHECKED_CAST")
    return result as T
}
