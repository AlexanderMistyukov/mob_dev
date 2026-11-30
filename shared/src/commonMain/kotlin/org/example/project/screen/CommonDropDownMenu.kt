package org.example.project.screen

import androidx.compose.foundation.layout.Box
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import org.example.project.component.CommonDropDownMenuCallbacks
import org.example.project.generated.resources.Res
import org.example.project.generated.resources.catalog_action
import org.example.project.generated.resources.menu_action
import org.example.project.generated.resources.media_action
import org.example.project.generated.resources.settings_title
import org.jetbrains.compose.resources.stringResource

// Один и тот же список в верхней панели каждого экрана
@Composable
fun CommonDropDownMenu(
    callbacks: CommonDropDownMenuCallbacks,
    additionalItems: @Composable () -> Unit = {}, // элементы, специфичные для экрана
) {
    var openMenu by remember { mutableStateOf(false) }
    Box {
        IconButton(onClick = { openMenu = true }) {
            Icon(
                Icons.Default.MoreVert,
                contentDescription = stringResource(Res.string.menu_action),
            )
        }
        DropdownMenu(expanded = openMenu, onDismissRequest = { openMenu = false }) {
            additionalItems() // элементы экрана размещаются выше общих
            DropdownMenuItem(
                text = { Text(stringResource(Res.string.catalog_action)) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                onClick = {
                    callbacks.goToCatalog()
                    openMenu = false
                },
            )
            DropdownMenuItem(
                text = { Text(stringResource(Res.string.media_action)) },
                leadingIcon = { Icon(Icons.Default.PhotoCamera, contentDescription = null) },
                onClick = {
                    callbacks.goToMedia()
                    openMenu = false
                },
            )
            DropdownMenuItem(
                text = { Text(stringResource(Res.string.settings_title)) },
                leadingIcon = { Icon(Icons.Default.Settings, contentDescription = null) },
                onClick = {
                    callbacks.goToSettings()
                    openMenu = false
                },
            )
        }
    }
}
