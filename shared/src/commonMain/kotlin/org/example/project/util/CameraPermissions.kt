package org.example.project.util

import androidx.compose.runtime.Composable

// Платформенная возможность: экран не знает, на какой платформе он работает.
expect fun cameraSupported(): Boolean

@Composable
expect fun RequestCameraPermission(onResult: (isGranted: Boolean) -> Unit)
