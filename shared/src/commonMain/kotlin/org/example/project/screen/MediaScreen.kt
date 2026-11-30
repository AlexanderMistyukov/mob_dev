package org.example.project.screen

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.kashif.cameraK.compose.CameraPreviewView
import com.kashif.cameraK.compose.rememberCameraKState
import com.kashif.cameraK.enums.Directory
import com.kashif.cameraK.result.ImageCaptureResult
import com.kashif.cameraK.state.CameraConfiguration
import com.kashif.cameraK.state.CameraKEvent
import com.kashif.cameraK.state.CameraKState
import com.kashif.cameraK.state.CameraKStateHolder
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import org.example.project.component.MediaComponent
import org.example.project.generated.resources.Res
import org.example.project.generated.resources.back_action
import org.example.project.generated.resources.media_action
import org.example.project.generated.resources.media_average_empty
import org.example.project.generated.resources.media_average_label
import org.example.project.generated.resources.media_camera_error
import org.example.project.generated.resources.media_event_label
import org.example.project.generated.resources.media_event_none
import org.example.project.generated.resources.media_no_permission
import org.example.project.generated.resources.media_photo_label
import org.example.project.generated.resources.media_pick_file
import org.example.project.generated.resources.media_take_photo
import org.example.project.generated.resources.media_title
import org.example.project.util.RequestCameraPermission
import org.example.project.util.cameraSupported
import org.example.project.util.adaptiveHorizontalPadding
import org.jetbrains.compose.resources.stringResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MediaScreen(component: MediaComponent) {
    // Выбранный пользователем файл имеет приоритет над последним снимком камеры.
    val shownImagePath by remember(component) {
        derivedStateOf { component.pickedImagePath ?: component.lastPhotoPath }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(Res.string.media_title)) },
                navigationIcon = {
                    IconButton(onClick = component::goBack) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(Res.string.back_action)
                        )
                    }
                },
                actions = { CommonDropDownMenu(component.commonDropDownMenuCallbacks) }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .adaptiveHorizontalPadding()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            if (cameraSupported()) {
                var cameraGranted by remember { mutableStateOf(false) }
                RequestCameraPermission { granted -> cameraGranted = granted }

                if (cameraGranted) {
                    CameraPreviewPanel(component)
                } else {
                    Text(stringResource(Res.string.media_no_permission))
                }
            }

            Button(
                onClick = component::pickImage,
                modifier = Modifier.padding(vertical = 8.dp)
            ) {
                Text(stringResource(Res.string.media_pick_file))
            }

            component.cameraError?.let { message ->
                Text(stringResource(Res.string.media_camera_error, message))
            }

            // И события камеры, и среднее значение можно выделить и скопировать.
            SelectionContainer {
                Column {
                    Text(
                        component.cameraEvent?.let {
                            stringResource(Res.string.media_event_label, it)
                        } ?: stringResource(Res.string.media_event_none)
                    )

                    val average = component.average
                    Text(
                        if (average == null) {
                            stringResource(Res.string.media_average_empty)
                        } else {
                            stringResource(Res.string.media_average_label, formatDecimal(average))
                        },
                        modifier = Modifier.padding(top = 12.dp)
                    )
                }
            }

            shownImagePath?.let { path ->
                Text(
                    stringResource(Res.string.media_photo_label),
                    modifier = Modifier.padding(top = 12.dp)
                )
                AsyncImage(
                    model = path,
                    contentDescription = null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 320.dp),
                    contentScale = ContentScale.Fit
                )
            }
        }
    }
}

@Composable
private fun CameraPreviewPanel(component: MediaComponent) {
    val scope = rememberCoroutineScope()
    val onPhotoTaken = rememberUpdatedState<(String) -> Unit> { path ->
        component.onPhotoTaken(path)
    }
    val onCameraEvent = rememberUpdatedState<(String) -> Unit> { message ->
        component.onCameraEvent(message)
    }
    val onCameraError = rememberUpdatedState<(String) -> Unit> { message ->
        component.onCameraError(message)
    }
    val holderRef = remember { mutableStateOf<CameraKStateHolder?>(null) }

    val cameraState by rememberCameraKState(
        config = CameraConfiguration(
            directory = Directory.PICTURES,
            returnFilePath = true
        ),
        setupPlugins = { stateHolder ->
            holderRef.value = stateHolder
            scope.launch {
                stateHolder.events.collect { event ->
                    when (event) {
                        is CameraKEvent.ImageCaptured -> {
                            val result = event.result
                            if (result is ImageCaptureResult.SuccessWithFile) {
                                onPhotoTaken.value(result.filePath)
                            }
                            onCameraEvent.value(event.toString())
                        }
                        is CameraKEvent.CaptureFailed -> {
                            onCameraError.value(event.exception.message ?: event.exception.toString())
                            onCameraEvent.value(event.toString())
                        }
                        else -> onCameraEvent.value(event.toString())
                    }
                }
            }
        }
    )

    // Ресурс камеры освобождается, когда composable покидает дерево.
    DisposableEffect(Unit) {
        onDispose { holderRef.value?.shutdown() }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(260.dp)
    ) {
        when (val state = cameraState) {
            CameraKState.Initializing -> {
                CircularProgressIndicator(modifier = Modifier.padding(24.dp))
            }
            is CameraKState.Ready -> {
                CameraPreviewView(
                    controller = state.controller,
                    modifier = Modifier.fillMaxSize()
                )
                Button(
                    onClick = { holderRef.value?.captureImage() },
                    modifier = Modifier.padding(12.dp)
                ) {
                    Icon(Icons.Default.PhotoCamera, contentDescription = null)
                    Text(
                        stringResource(Res.string.media_take_photo),
                        modifier = Modifier.padding(start = 8.dp)
                    )
                }
            }
            is CameraKState.Error -> {
                Text(
                    stringResource(Res.string.media_camera_error, state.message),
                    modifier = Modifier.padding(16.dp)
                )
            }
        }
    }
}
