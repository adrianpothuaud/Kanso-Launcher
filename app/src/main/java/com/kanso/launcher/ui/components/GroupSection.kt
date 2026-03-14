package com.kanso.launcher.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.kanso.launcher.data.repository.Group
import com.kanso.launcher.data.repository.GroupApp

@Composable
fun GroupSection(
    group: Group,
    isEditMode: Boolean,
    isFirst: Boolean,
    isLast: Boolean,
    onAppClick: (GroupApp) -> Unit,
    onAppRemove: (GroupApp) -> Unit,
    onAddApp: () -> Unit,
    onRename: () -> Unit,
    onDelete: () -> Unit,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth().padding(vertical = 8.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = group.name,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f)
            )

            if (isEditMode) {
                Row {
                    if (!isFirst) {
                        IconButton(onClick = onMoveUp) {
                            Icon(
                                imageVector = Icons.Default.ArrowUpward,
                                contentDescription = "Move group up",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    if (!isLast) {
                        IconButton(onClick = onMoveDown) {
                            Icon(
                                imageVector = Icons.Default.ArrowDownward,
                                contentDescription = "Move group down",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    IconButton(onClick = onAddApp) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Add app to group",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    IconButton(onClick = onRename) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Rename group",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    IconButton(onClick = onDelete) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Delete group",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }

        if (group.apps.isEmpty() && !isEditMode) {
            Text(
                text = "No apps in this group",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )
        } else {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(items = group.apps, key = { it.id }) { app ->
                    AppItem(
                        packageName = app.packageName,
                        label = app.label,
                        isEditMode = isEditMode,
                        onClick = { onAppClick(app) },
                        onRemove = { onAppRemove(app) }
                    )
                }
            }
        }
    }
}
