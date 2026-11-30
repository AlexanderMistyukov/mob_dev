// Лаб. работа 5
// Вариант 9
package org.example.project.screen

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import org.example.project.component.CatalogComponent
import org.example.project.component.ratingToGrade
import org.example.project.generated.resources.Res
import org.example.project.generated.resources.back_action
import org.example.project.generated.resources.catalog_add_action
import org.example.project.generated.resources.catalog_added_message
import org.example.project.generated.resources.catalog_empty_message
import org.example.project.generated.resources.catalog_query_label
import org.example.project.generated.resources.catalog_rating_label
import org.example.project.generated.resources.catalog_title
import org.example.project.generated.resources.network_error_message
import org.example.project.generated.resources.retry_action
import org.example.project.generated.resources.search_action
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource
import org.example.project.util.adaptiveHorizontalPadding

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CatalogScreen(component: CatalogComponent) {
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(stringResource(Res.string.catalog_title))
                },
                navigationIcon = {
                    IconButton(onClick = { component.goBack() }) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(Res.string.back_action)
                        )
                    }
                },
                actions = {
                    // общий выпадающий список верхней панели есть на каждом экране
                    CommonDropDownMenu(component.commonDropDownMenuCallbacks)
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .adaptiveHorizontalPadding()
        ) {
            OutlinedTextField(
                value = component.searchQuery,
                onValueChange = component::onSearchQueryChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                singleLine = true,
                label = {
                    Text(stringResource(Res.string.catalog_query_label))
                },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { component.search() }),
                trailingIcon = {
                    IconButton(onClick = { component.search() }) {
                        Icon(
                            Icons.Default.Search,
                            contentDescription = stringResource(Res.string.search_action)
                        )
                    }
                }
            )
            LazyColumn(modifier = Modifier.fillMaxSize()) {
                // состояние загрузки, ошибки или результат выбирается по состоянию компонента
                when (val state = component.state) {
                    is CatalogComponent.CatalogState.Loading -> item {
                        CircularProgressIndicator(Modifier.padding(16.dp))
                    }

                    is CatalogComponent.CatalogState.Error -> item {
                        Column(Modifier.padding(16.dp)) {
                            Text(stringResource(Res.string.network_error_message))
                            Button(
                                onClick = { component.retry() },
                                modifier = Modifier.padding(top = 8.dp)
                            ) {
                                Text(stringResource(Res.string.retry_action))
                            }
                        }
                    }

                    is CatalogComponent.CatalogState.Success ->
                        if (state.products.isEmpty()) {
                            // пустой ответ - это успех, а не ошибка: сеть работает, товаров нет
                            item {
                                Text(
                                    stringResource(Res.string.catalog_empty_message),
                                    modifier = Modifier.padding(16.dp)
                                )
                            }
                        } else {
                            items(state.products, key = { it.id }) { product ->
                                Card(Modifier.padding(horizontal = 8.dp, vertical = 4.dp)) {
                                    ListItem(
                                        headlineContent = {
                                            Text(product.title)
                                        },
                                        overlineContent = {
                                            Text(product.category)
                                        },
                                        supportingContent = {
                                            Text(
                                                stringResource(
                                                    Res.string.catalog_rating_label,
                                                    formatDecimal(product.rating),
                                                    ratingToGrade(product.rating)
                                                )
                                            )
                                        },
                                        leadingContent = {
                                            ProductThumbnail(product.thumbnail)
                                        },
                                        trailingContent = {
                                            IconButton(onClick = {
                                                // оценка товара округляется и переносится в список оценок
                                                val grade = component.addToGrades(product)
                                                scope.launch {
                                                    snackbarHostState.currentSnackbarData?.dismiss()
                                                    snackbarHostState.showSnackbar(
                                                        getString(
                                                            Res.string.catalog_added_message,
                                                            grade,
                                                            product.title
                                                        )
                                                    )
                                                }
                                            }) {
                                                Icon(
                                                    Icons.Default.Add,
                                                    contentDescription = stringResource(Res.string.catalog_add_action)
                                                )
                                            }
                                        }
                                    )
                                }
                            }
                        }
                }
            }
        }
    }
}
