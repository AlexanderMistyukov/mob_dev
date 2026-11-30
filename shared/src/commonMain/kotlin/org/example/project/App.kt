// Лаб. работа 6
// Вариант 9
package org.example.project

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import coil3.ImageLoader
import coil3.compose.setSingletonImageLoaderFactory
import coil3.disk.DiskCache
import coil3.memory.MemoryCache
import coil3.network.ktor3.KtorNetworkFetcherFactory
import coil3.request.crossfade
import com.arkivanov.decompose.extensions.compose.stack.Children
import io.github.vinceglb.filekit.FileKit
import io.github.vinceglb.filekit.cacheDir
import io.github.vinceglb.filekit.path
import io.ktor.client.HttpClient
import io.ktor.client.engine.cio.CIO
import okio.Path.Companion.toPath
import org.example.project.component.RootComponent
import org.example.project.preferences.LocalPreferences
import org.example.project.preferences.Preferences
import org.example.project.screen.CatalogScreen
import org.example.project.screen.DetailsScreen
import org.example.project.screen.HomeScreen
import org.example.project.screen.MediaScreen
import org.example.project.screen.SettingsScreen

@Composable
fun App(component: RootComponent) {
    // Coil настраивается до первого отображения изображения и используется всеми экранами.
    setSingletonImageLoaderFactory { context ->
        ImageLoader.Builder(context)
            .crossfade(true)
            .diskCache(
                DiskCache.Builder()
                    .directory((FileKit.cacheDir.path + "/coilCache").toPath())
                    .maxSizePercent(0.15)
                    .build()
            )
            .memoryCache(
                MemoryCache.Builder()
                    .maxSizePercent(context, 0.15)
                    .build()
            )
            .components {
                add(KtorNetworkFetcherFactory(httpClient = { HttpClient(CIO) }))
            }
            .build()
    }

    val preferences by component.dataStore.data.collectAsState(Preferences())
    CompositionLocalProvider(LocalPreferences provides preferences) {
        MaterialTheme(
            colorScheme = if (preferences.useDarkTheme ?: isSystemInDarkTheme()) {
                darkColorScheme()
            } else {
                lightColorScheme()
            }
        ) {
            Children(component.childStack) { child ->
                when (val instance = child.instance) {
                    is RootComponent.Child.Home -> HomeScreen(instance.component)
                    is RootComponent.Child.Details -> DetailsScreen(instance.component)
                    is RootComponent.Child.Catalog -> CatalogScreen(instance.component)
                    is RootComponent.Child.Media -> MediaScreen(instance.component)
                    is RootComponent.Child.Settings -> SettingsScreen(instance.component)
                }
            }
        }
    }
}
