// Лаб. работа 7
// Вариант 9
package org.example.project

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffoldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import coil3.ImageLoader
import coil3.compose.setSingletonImageLoaderFactory
import coil3.disk.DiskCache
import coil3.memory.MemoryCache
import coil3.network.ktor3.KtorNetworkFetcherFactory
import coil3.request.crossfade
import com.arkivanov.decompose.extensions.compose.stack.Children
import com.arkivanov.decompose.extensions.compose.subscribeAsState
import io.github.vinceglb.filekit.FileKit
import io.github.vinceglb.filekit.cacheDir
import io.github.vinceglb.filekit.path
import io.ktor.client.HttpClient
import io.ktor.client.engine.cio.CIO
import okio.Path.Companion.toPath
import org.example.project.component.RootComponent
import org.example.project.component.RootDestinations
import org.example.project.generated.resources.Res
import org.example.project.preferences.LocalPreferences
import org.example.project.preferences.Preferences
import org.example.project.screen.CatalogScreen
import org.example.project.screen.DetailsScreen
import org.example.project.screen.HomeScreen
import org.example.project.screen.MediaScreen
import org.example.project.screen.SettingsScreen
import org.jetbrains.compose.resources.stringResource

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
    val activeConfig = component.childStack.subscribeAsState().value.active.configuration

    CompositionLocalProvider(LocalPreferences provides preferences) {
        MaterialTheme(
            colorScheme = if (preferences.useDarkTheme ?: isSystemInDarkTheme()) {
                darkColorScheme()
            } else {
                lightColorScheme()
            }
        ) {
            NavigationSuiteScaffold(
                // Нижняя панель или боковая рельса выбирается автоматически по ширине окна.
                layoutType = NavigationSuiteScaffoldDefaults.calculateFromAdaptiveInfo(
                    currentWindowAdaptiveInfo()
                ),
                navigationSuiteItems = {
                    RootDestinations.entries.forEach { destination ->
                        item(
                            selected = destination.config == activeConfig,
                            onClick = { component.switchTo(destination.config) },
                            icon = { Icon(destination.icon, contentDescription = null) },
                            label = { Text(stringResource(destination.label)) }
                        )
                    }
                }
            ) {
                Box(Modifier.fillMaxSize()) {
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
    }
}
