// Лаб. работа 5
// Вариант 9
package org.example.project.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import org.example.project.component.HomeComponent
import org.example.project.generated.resources.Res
import org.example.project.generated.resources.add_action
import org.example.project.generated.resources.app_name
import org.example.project.generated.resources.average_grade
import org.example.project.generated.resources.cancel_action
import org.example.project.generated.resources.counts_title
import org.example.project.generated.resources.delete_action
import org.example.project.generated.resources.details_comment_label
import org.example.project.generated.resources.error_invalid_grade
import org.example.project.generated.resources.grade_count
import org.example.project.generated.resources.grade_item_title
import org.example.project.generated.resources.grade_input_label
import org.example.project.generated.resources.grades_in_list
import org.example.project.generated.resources.no_comment
import org.example.project.generated.resources.no_grades
import org.example.project.generated.resources.remove_confirm
import org.example.project.generated.resources.remove_dialog_text
import org.example.project.generated.resources.remove_dialog_title
import org.example.project.generated.resources.removed_message
import org.example.project.generated.resources.rounded_average
import org.example.project.generated.resources.undo_action
import org.example.project.model.GradeItem
import org.example.project.preferences.LocalPreferences
import org.example.project.preferences.Preferences
import org.example.project.util.adaptiveHorizontalPadding
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(component: HomeComponent) {
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val removedMessage = stringResource(Res.string.removed_message)
    val undoLabel = stringResource(Res.string.undo_action)

    // настройки (способ округления, показ гистограммы) читаются из CompositionLocal
    val preferences = LocalPreferences.current
    val distribution = component.distribution
    val expanded = isExpandedWidth()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(Res.string.app_name)) },
                navigationIcon = {
                    Icon(
                        Icons.Default.Star,
                        contentDescription = null,
                        modifier = Modifier.padding(horizontal = 12.dp)
                    )
                },
                actions = {
                    // общий выпадающий список верхней панели есть на каждом экране
                    CommonDropDownMenu(component.commonDropDownMenuCallbacks)
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            if (expanded) {
                ExtendedFloatingActionButton(
                    text = { Text(stringResource(Res.string.add_action)) },
                    icon = { Icon(Icons.Default.Add, contentDescription = null) },
                    onClick = { component.onAddItem() }
                )
            } else {
                FloatingActionButton(onClick = { component.onAddItem() }) {
                    Icon(Icons.Default.Add, contentDescription = stringResource(Res.string.add_action))
                }
            }
        }
    ) { paddingValues ->
        if (expanded) {
            // широкое окно: поле ввода и статистика слева, список справа
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .adaptiveHorizontalPadding()
            ) {
                Column(
                    modifier = Modifier
                        .width(360.dp)
                        .padding(16.dp)
                ) {
                    GradeInputFields(component, Modifier.fillMaxWidth())
                    GradeStatisticsCard(
                        average = distribution.average,
                        counts = distribution.counts,
                        preferences = preferences,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 16.dp)
                    )
                }
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    contentPadding = PaddingValues(bottom = 88.dp)
                ) {
                    gradeItems(component)
                }
            }
        } else {
            // узкое окно: всё прокручивается одним списком
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .adaptiveHorizontalPadding(),
                contentPadding = PaddingValues(bottom = 88.dp)
            ) {
                item {
                    GradeInputFields(
                        component,
                        Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                }
                item {
                    GradeStatisticsCard(
                        average = distribution.average,
                        counts = distribution.counts,
                        preferences = preferences,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                }
                gradeItems(component)
            }
        }
    }

    // --- ДИАЛОГ УДАЛЕНИЯ: состояние хранится в компоненте (pendingRemovalItem) ---
    val pendingItem = component.pendingRemovalItem
    if (pendingItem != null) {
        AlertDialog(
            onDismissRequest = { component.onDeleteDismiss() },
            icon = { Icon(Icons.Default.Delete, contentDescription = null) },
            title = { Text(stringResource(Res.string.remove_dialog_title)) },
            text = { Text(stringResource(Res.string.remove_dialog_text, pendingItem.grade)) },
            confirmButton = {
                TextButton(onClick = {
                    val removed = component.onDeleteConfirm()
                    if (removed != null) {
                        val (index, item) = removed
                        scope.launch {
                            val result = snackbarHostState.showSnackbar(
                                message = removedMessage,
                                actionLabel = undoLabel,
                                withDismissAction = true,
                                duration = SnackbarDuration.Long
                            )
                            if (result == SnackbarResult.ActionPerformed) {
                                component.onRestoreItem(index, item)
                            }
                        }
                    }
                }) { Text(stringResource(Res.string.remove_confirm)) }
            },
            dismissButton = {
                TextButton(onClick = { component.onDeleteDismiss() }) {
                    Text(stringResource(Res.string.cancel_action))
                }
            }
        )
    }
}

// Поля ввода новой оценки и комментария; счётчик оценок - множественная строка
@Composable
private fun GradeInputFields(component: HomeComponent, modifier: Modifier = Modifier) {
    val count = component.items.size
    Column(modifier) {
        OutlinedTextField(
            value = component.inputText,
            onValueChange = component::onInputTextChange,
            label = { Text(stringResource(Res.string.grade_input_label)) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            isError = component.inputError,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            supportingText = {
                Text(
                    if (component.inputError) stringResource(Res.string.error_invalid_grade)
                    else pluralStringResource(Res.plurals.grades_in_list, count, count)
                )
            },
            trailingIcon = {
                IconButton(onClick = { component.onAddItem() }) {
                    Icon(Icons.Default.Add, contentDescription = stringResource(Res.string.add_action))
                }
            }
        )
        OutlinedTextField(
            value = component.inputComment,
            onValueChange = component::onInputCommentChange,
            label = { Text(stringResource(Res.string.details_comment_label)) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
    }
}

// Среднее арифметическое, округлённое среднее и количество каждой оценки.
// Способ округления и показ гистограммы задаются настройками.
@Composable
private fun GradeStatisticsCard(
    average: Double?,
    counts: Map<Int, Int>,
    preferences: Preferences,
    modifier: Modifier = Modifier
) {
    Card(modifier) {
        Column(Modifier.padding(16.dp)) {
            if (average == null) {
                Text(stringResource(Res.string.no_grades), style = MaterialTheme.typography.titleMedium)
            } else {
                Text(
                    stringResource(Res.string.average_grade, formatDecimal(average)),
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    stringResource(
                        Res.string.rounded_average,
                        preferences.averageRounding.round(average),
                        stringResource(roundingLabel(preferences.averageRounding))
                    ),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            Text(
                stringResource(Res.string.counts_title),
                style = MaterialTheme.typography.labelLarge,
                modifier = Modifier.padding(top = 12.dp, bottom = 4.dp)
            )
            val maxCount = counts.values.maxOrNull() ?: 0
            for (grade in 5 downTo 1) {
                val count = counts[grade] ?: 0
                if (preferences.showHistogram) {
                    HistogramRow(grade, count, maxCount)
                } else {
                    Text(stringResource(Res.string.grade_count, grade, count))
                }
            }
        }
    }
}

// Строка гистограммы: оценка, полоса пропорционально количеству, количество
@Composable
private fun HistogramRow(grade: Int, count: Int, maxCount: Int) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp)
    ) {
        Text("$grade", modifier = Modifier.width(24.dp), style = MaterialTheme.typography.bodyMedium)
        Box(
            modifier = Modifier
                .weight(1f)
                .height(14.dp)
                .clip(RoundedCornerShape(7.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
        ) {
            val fraction = if (maxCount > 0) count.toFloat() / maxCount else 0f
            if (fraction > 0f) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(fraction)
                        .clip(RoundedCornerShape(7.dp))
                        .background(MaterialTheme.colorScheme.primary)
                )
            }
        }
        Text(
            "$count",
            modifier = Modifier.width(36.dp).padding(start = 8.dp),
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

// Элементы списка оценок
private fun LazyListScope.gradeItems(component: HomeComponent) {
    items(component.items, key = { it.id }) { item ->
        GradeListElement(
            item = item,
            onDelete = { component.onDeleteRequest(item) },
            onOpen = { component.openDetails(item.id) }
        )
    }
}

@Composable
private fun GradeListElement(item: GradeItem, onDelete: () -> Unit, onOpen: () -> Unit) {
    ListItem(
        modifier = Modifier.clickable(onClick = onOpen),
        headlineContent = { Text(stringResource(Res.string.grade_item_title, item.grade)) },
        supportingContent = { Text(item.comment.ifEmpty { stringResource(Res.string.no_comment) }) },
        leadingContent = {
            if (item.imageUrl != null) {
                ProductThumbnail(item.imageUrl, size = 48.dp)
            } else {
                Icon(Icons.Default.Star, contentDescription = null)
            }
        },
        trailingContent = {
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = stringResource(Res.string.delete_action))
            }
        }
    )
}
