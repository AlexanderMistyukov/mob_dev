package org.example.project.screen

import androidx.compose.foundation.text.selection.DisableSelection
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.example.project.component.DetailsComponent
import org.example.project.generated.resources.Res
import org.example.project.generated.resources.back_action
import org.example.project.generated.resources.details_comment_label
import org.example.project.generated.resources.details_missing
import org.example.project.generated.resources.details_title
import org.example.project.generated.resources.grade_item_title
import org.example.project.generated.resources.no_comment
import org.jetbrains.compose.resources.stringResource
import org.example.project.util.adaptiveHorizontalPadding

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailsScreen(component: DetailsComponent) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(Res.string.details_title)) },
                navigationIcon = {
                    IconButton(onClick = { component.goBack() }) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(Res.string.back_action)
                        )
                    }
                },
                actions = {
                    // в лабораторной работе 5 меню есть и на экране деталей
                    CommonDropDownMenu(component.commonDropDownMenuCallbacks)
                }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).adaptiveHorizontalPadding().padding(16.dp)) {
            val item = component.item
            if (item == null) {
                Text(stringResource(Res.string.details_missing))
            } else {
                SelectionContainer {
                    Column {
                        Text(
                            stringResource(Res.string.grade_item_title, item.grade),
                            style = MaterialTheme.typography.headlineSmall
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(item.comment.ifEmpty { stringResource(Res.string.no_comment) })
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
                DisableSelection {
                    OutlinedTextField(
                        value = item.comment,
                        onValueChange = component::onCommentChange,
                        label = { Text(stringResource(Res.string.details_comment_label)) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}
