// Лаб. работа 5
// Вариант 9
package org.example.project.screen

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import org.example.project.component.SettingsComponent
import org.example.project.generated.resources.Res
import org.example.project.generated.resources.back_action
import org.example.project.generated.resources.close_action
import org.example.project.generated.resources.platform_label
import org.example.project.generated.resources.rounding_down
import org.example.project.generated.resources.rounding_half_up
import org.example.project.generated.resources.rounding_up
import org.example.project.generated.resources.settings_histogram
import org.example.project.generated.resources.settings_histogram_off
import org.example.project.generated.resources.settings_histogram_on
import org.example.project.generated.resources.settings_rounding_type
import org.example.project.generated.resources.settings_set_action
import org.example.project.generated.resources.settings_theme_dark
import org.example.project.generated.resources.settings_theme_light
import org.example.project.generated.resources.settings_theme_system
import org.example.project.generated.resources.settings_theme_title
import org.example.project.generated.resources.settings_title
import org.example.project.preferences.AverageRounding
import org.example.project.preferences.LocalPreferences
import org.example.project.util.adaptiveHorizontalPadding
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

// Подпись способа округления (используется и на главном экране)
fun roundingLabel(rounding: AverageRounding): StringResource = when (rounding) {
    AverageRounding.DOWN -> Res.string.rounding_down
    AverageRounding.HALF_UP -> Res.string.rounding_half_up
    AverageRounding.UP -> Res.string.rounding_up
}

private fun themeLabel(useDarkTheme: Boolean?): StringResource = when (useDarkTheme) {
    true -> Res.string.settings_theme_dark
    false -> Res.string.settings_theme_light
    null -> Res.string.settings_theme_system
}

// Какой диалог выбора сейчас открыт (локальное состояние разметки, не бизнес-логика)
private enum class SettingsDialog { THEME, ROUNDING }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(component: SettingsComponent) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(Res.string.settings_title)) },
                navigationIcon = {
                    IconButton(onClick = { component.goBack() }) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(Res.string.back_action)
                        )
                    }
                },
                actions = {
                    CommonDropDownMenu(component.commonDropDownMenuCallbacks)
                }
            )
        }
    ) { paddingValues ->
        // текущие настройки берутся из CompositionLocal, а не из компонента
        val preferences = LocalPreferences.current
        var openDialog by remember { mutableStateOf<SettingsDialog?>(null) }

        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(paddingValues).adaptiveHorizontalPadding()
        ) {
            // способ округления среднего: три варианта - диалог с подтверждением
            item {
                ListItem(
                    modifier = Modifier.clickable { openDialog = SettingsDialog.ROUNDING },
                    leadingContent = { Icon(Icons.Default.Calculate, contentDescription = null) },
                    headlineContent = { Text(stringResource(Res.string.settings_rounding_type)) },
                    supportingContent = { Text(stringResource(roundingLabel(preferences.averageRounding))) }
                )
            }
            // показ гистограммы: включить/выключить - Switch в trailingContent, клик по всей строке
            item {
                ListItem(
                    modifier = Modifier.clickable {
                        component.updatePreferences { copy(showHistogram = !showHistogram) }
                    },
                    leadingContent = { Icon(Icons.Default.BarChart, contentDescription = null) },
                    headlineContent = { Text(stringResource(Res.string.settings_histogram)) },
                    supportingContent = {
                        Text(
                            stringResource(
                                if (preferences.showHistogram) Res.string.settings_histogram_on
                                else Res.string.settings_histogram_off
                            )
                        )
                    },
                    trailingContent = {
                        Switch(
                            checked = preferences.showHistogram,
                            onCheckedChange = null // нажатие обрабатывает вся строка
                        )
                    }
                )
            }
            // тема оформления: системная, светлая, тёмная - диалог
            item {
                ListItem(
                    modifier = Modifier.clickable { openDialog = SettingsDialog.THEME },
                    leadingContent = { Icon(Icons.Default.DarkMode, contentDescription = null) },
                    headlineContent = { Text(stringResource(Res.string.settings_theme_title)) },
                    supportingContent = { Text(stringResource(themeLabel(preferences.useDarkTheme))) }
                )
            }
            item {
                Text(
                    text = stringResource(Res.string.platform_label, component.platformName),
                    modifier = Modifier.padding(16.dp)
                )
            }
        }

        // диалоги находятся на уровне экрана, а не внутри LazyColumn
        when (openDialog) {
            SettingsDialog.ROUNDING -> ChoiceDialog(
                title = stringResource(Res.string.settings_rounding_type),
                icon = Icons.Default.Calculate,
                options = AverageRounding.entries.map { it to stringResource(roundingLabel(it)) },
                initial = preferences.averageRounding,
                onConfirm = { selected ->
                    component.updatePreferences { copy(averageRounding = selected) }
                    openDialog = null
                },
                onDismiss = { openDialog = null }
            )

            SettingsDialog.THEME -> ChoiceDialog(
                title = stringResource(Res.string.settings_theme_title),
                icon = Icons.Default.DarkMode,
                options = listOf(null, false, true).map { it to stringResource(themeLabel(it)) },
                initial = preferences.useDarkTheme,
                onConfirm = { selected ->
                    component.updatePreferences { copy(useDarkTheme = selected) }
                    openDialog = null
                },
                onDismiss = { openDialog = null }
            )

            null -> Unit
        }
    }
}

// Диалог выбора одного варианта из нескольких: настройка меняется только по кнопке «Установить»
@Composable
private fun <T> ChoiceDialog(
    title: String,
    icon: ImageVector,
    options: List<Pair<T, String>>,
    initial: T,
    onConfirm: (T) -> Unit,
    onDismiss: () -> Unit,
) {
    // значение запоминается при открытии диалога: preferences не добавляется как ключ,
    // иначе состояние обновилось бы сразу после нажатия на радиокнопку
    var selected by remember { mutableStateOf(initial) }
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(icon, contentDescription = null) },
        title = { Text(title) },
        text = {
            Column(Modifier.selectableGroup()) {
                options.forEach { (value, label) ->
                    ChoiceRadioButton(
                        label = label,
                        selected = selected == value,
                        onClick = { selected = value },
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(selected) }) {
                Text(stringResource(Res.string.settings_set_action))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(Res.string.close_action))
            }
        }
    )
}

@Composable
private fun ChoiceRadioButton(label: String, selected: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .selectable(
                selected = selected,
                onClick = onClick,
                role = Role.RadioButton,
            )
            .fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RadioButton(
            selected = selected,
            onClick = null, // обработка нажатия уже есть у строки
            modifier = Modifier.minimumInteractiveComponentSize(),
        )
        Text(label)
    }
}
