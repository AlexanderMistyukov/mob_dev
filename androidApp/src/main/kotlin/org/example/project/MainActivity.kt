package org.example.project

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.arkivanov.decompose.defaultComponentContext
import io.github.vinceglb.filekit.FileKit
import io.github.vinceglb.filekit.dialogs.init
import org.example.project.component.RootComponentImpl

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        // На Android FileKit dialogs использует Activity Result Registry.
        // Инициализируем библиотеку до первого вызова openFilePicker().
        FileKit.init(this)

        val rootComponent = RootComponentImpl(
            platform = getPlatform(),
            componentContext = defaultComponentContext()
        )

        setContent {
            App(rootComponent)
        }
    }
}
