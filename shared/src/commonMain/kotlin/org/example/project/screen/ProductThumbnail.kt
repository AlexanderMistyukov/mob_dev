package org.example.project.screen

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BrokenImage
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import coil3.compose.AsyncImagePainter

/**
 * Круглая миниатюра товара. Состояния загрузки и ошибки обрабатываются через onState,
 * а null-ссылка не приводит к исключению и просто оставляет изображение пустым.
 */
@Composable
fun ProductThumbnail(
    thumbnail: String?,
    size: Dp = 64.dp,
) {
    var state: AsyncImagePainter.State by remember(thumbnail) {
        mutableStateOf(AsyncImagePainter.State.Empty)
    }

    Box(
        modifier = Modifier.size(size),
        contentAlignment = Alignment.Center,
    ) {
        AsyncImage(
            model = thumbnail,
            contentDescription = null,
            modifier = Modifier
                .size(size)
                .clip(CircleShape),
            contentScale = ContentScale.Crop,
            onState = { state = it },
        )

        when (state) {
            is AsyncImagePainter.State.Loading ->
                CircularProgressIndicator(modifier = Modifier.size((size.value * 0.38f).dp))

            is AsyncImagePainter.State.Error ->
                Icon(Icons.Default.BrokenImage, contentDescription = null)

            AsyncImagePainter.State.Empty,
            is AsyncImagePainter.State.Success -> Unit
        }
    }
}
