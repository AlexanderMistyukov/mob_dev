package org.example.project.util

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.rememberUpdatedState

// Для Desktop камера не включена: FileKit остаётся доступен.
actual fun cameraSupported(): Boolean = false

@Composable
actual fun RequestCameraPermission(onResult: (isGranted: Boolean) -> Unit) {
    val currentOnResult = rememberUpdatedState(onResult)
    DisposableEffect(Unit) {
        currentOnResult.value(true)
        onDispose { }
    }
}
