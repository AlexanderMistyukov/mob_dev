package org.example.project.component

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.ui.graphics.vector.ImageVector
import org.example.project.generated.resources.Res
import org.example.project.generated.resources.grades_navigation_title
import org.example.project.generated.resources.catalog_title
import org.example.project.generated.resources.media_title
import org.example.project.generated.resources.settings_title
import org.jetbrains.compose.resources.StringResource

/** Пункты навигации верхнего уровня; экран деталей намеренно не входит в список. */
enum class RootDestinations(
    val config: Config,
    val label: StringResource,
    val icon: ImageVector,
) {
    Home(Config.Home, Res.string.grades_navigation_title, Icons.Filled.Home),
    Catalog(Config.Catalog, Res.string.catalog_title, Icons.Filled.ShoppingCart),
    Media(Config.Media, Res.string.media_title, Icons.Filled.PhotoCamera),
    Settings(Config.Settings, Res.string.settings_title, Icons.Filled.Settings),
}
