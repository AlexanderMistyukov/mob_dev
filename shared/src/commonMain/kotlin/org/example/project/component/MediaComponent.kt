package org.example.project.component

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.arkivanov.decompose.ComponentContext
import com.arkivanov.essenty.instancekeeper.InstanceKeeper
import com.arkivanov.essenty.instancekeeper.getOrCreate
import com.arkivanov.essenty.lifecycle.coroutines.coroutineScope
import io.github.vinceglb.filekit.FileKit
import io.github.vinceglb.filekit.dialogs.FileKitType
import io.github.vinceglb.filekit.dialogs.openFilePicker
import io.github.vinceglb.filekit.path
import kotlinx.coroutines.launch

interface MediaComponent {
    val lastPhotoPath: String?
    val pickedImagePath: String?
    val cameraError: String?
    val cameraEvent: String?
    val average: Double?

    fun onPhotoTaken(path: String)
    fun onCameraError(message: String)
    fun onCameraEvent(message: String)
    fun pickImage()
    fun goBack()

    val commonDropDownMenuCallbacks: CommonDropDownMenuCallbacks
}

class MediaComponentImpl(
    private val averageProvider: () -> Double?,
    private val onGoBack: () -> Unit,
    override val commonDropDownMenuCallbacks: CommonDropDownMenuCallbacks,
    componentContext: ComponentContext,
) : MediaComponent, ComponentContext by componentContext {

    private val scope = coroutineScope()
    private val holder = instanceKeeper.getOrCreate(KEY_HOLDER) { MediaHolder() }

    override val lastPhotoPath: String? get() = holder.lastPhotoPath
    override val pickedImagePath: String? get() = holder.pickedImagePath
    override val cameraError: String? get() = holder.cameraError
    override val cameraEvent: String? get() = holder.cameraEvent
    override val average: Double? get() = averageProvider()

    override fun onPhotoTaken(path: String) {
        holder.lastPhotoPath = path
        holder.cameraError = null
    }

    override fun onCameraError(message: String) {
        holder.cameraError = message
    }

    override fun onCameraEvent(message: String) {
        holder.cameraEvent = message
    }

    override fun pickImage() {
        scope.launch {
            // Отмена системного диалога (null) не меняет ранее выбранное изображение.
            val file = FileKit.openFilePicker(type = FileKitType.Image)
            if (file != null) {
                holder.pickedImagePath = file.path
            }
        }
    }

    override fun goBack() {
        onGoBack()
    }

    private companion object {
        private const val KEY_HOLDER = "MEDIA_HOLDER"
    }
}

private class MediaHolder : InstanceKeeper.Instance {
    var lastPhotoPath: String? by mutableStateOf(null)
    var pickedImagePath: String? by mutableStateOf(null)
    var cameraError: String? by mutableStateOf(null)
    var cameraEvent: String? by mutableStateOf(null)

    override fun onDestroy() {
        lastPhotoPath = null
        pickedImagePath = null
        cameraError = null
        cameraEvent = null
    }
}
