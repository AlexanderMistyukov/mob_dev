package org.example.project.util

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat

actual fun cameraSupported(): Boolean = true

@Composable
actual fun RequestCameraPermission(onResult: (isGranted: Boolean) -> Unit) {
    val context = LocalContext.current
    val currentOnResult = rememberUpdatedState(onResult)

    if (ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) !=
        PackageManager.PERMISSION_GRANTED
    ) {
        val launcher = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.RequestPermission(),
        ) { granted ->
            currentOnResult.value(granted)
        }

        // Системный диалог запускается как побочный эффект, а не во время композиции.
        LaunchedEffect(launcher) {
            launcher.launch(Manifest.permission.CAMERA)
        }
    } else {
        DisposableEffect(context) {
            currentOnResult.value(true)
            onDispose { }
        }
    }
}
