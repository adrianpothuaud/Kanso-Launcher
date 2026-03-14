package com.kanso.launcher.ui.screen

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.kanso.launcher.ui.components.AddAppToGroupDialog
import com.kanso.launcher.ui.components.AppItem
import com.kanso.launcher.ui.components.CreateGroupDialog
import com.kanso.launcher.ui.components.GroupSection
import com.kanso.launcher.ui.components.RenameGroupDialog
import com.kanso.launcher.ui.components.SearchBar
import com.kanso.launcher.viewmodel.LauncherViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(viewModel: LauncherViewModel) {
    val context = LocalContext.current
    val groups by viewModel.groups.collectAsState()
    val isEditMode by viewModel.isEditMode.collectAsState()
    val showSearch by viewModel.showSearch.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val searchResults by viewModel.searchResults.collectAsState()
    val installedApps by viewModel.installedApps.collectAsState()
    val showCreateGroupDialog by viewModel.showCreateGroupDialog.collectAsState()
    val renameGroupTarget by viewModel.renameGroupTarget.collectAsState()
    val addAppTarget by viewModel.addAppToGroupTarget.collectAsState()

    val sortedGroups = groups.sortedBy { it.position }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            if (!showSearch) {
                Column(horizontalAlignment = Alignment.End) {
                    if (isEditMode) {
                        ExtendedFloatingActionButton(
                            text = { Text("Done") },
                            icon = {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Exit edit mode"
                                )
                            },
                            onClick = { viewModel.exitEditMode() },
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                    } else {
                        FloatingActionButton(
                            onClick = { viewModel.toggleSettings() },
                            modifier = Modifier.padding(bottom = 8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Settings,
                                contentDescription = "Settings"
                            )
                        }
                        FloatingActionButton(
                            onClick = { viewModel.toggleEditMode() }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = "Edit mode"
                            )
                        }
                    }
                }
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .pointerInput(showSearch) {
                    if (!showSearch) {
                        detectVerticalDragGestures { _, dragAmount ->
                            if (dragAmount < -50f) {
                                viewModel.showSearch()
                            }
                        }
                    }
                }
        ) {
            // Search overlay
            AnimatedVisibility(
                visible = showSearch,
                enter = slideInVertically() + fadeIn(),
                exit = slideOutVertically() + fadeOut(),
                modifier = Modifier.fillMaxSize()
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    SearchBar(
                        query = searchQuery,
                        onQueryChange = { viewModel.updateSearchQuery(it) },
                        onClose = { viewModel.hideSearch() }
                    )
                    if (searchResults.isNotEmpty()) {
                        LazyColumn(
                            contentPadding = PaddingValues(horizontal = 8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items(searchResults) { app ->
                                AppItem(
                                    packageName = app.packageName,
                                    label = app.label,
                                    isEditMode = false,
                                    onClick = {
                                        viewModel.launchApp(context, app)
                                        viewModel.hideSearch()
                                    },
                                    onRemove = {}
                                )
                            }
                        }
                    } else if (searchQuery.isNotBlank()) {
                        Text(
                            text = "No apps found",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            }

            // Main groups content
            if (!showSearch) {
                if (sortedGroups.isEmpty()) {
                    Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "No groups yet",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Tap the pencil icon to start",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
                        )
                        if (isEditMode) {
                            Spacer(modifier = Modifier.height(24.dp))
                            Button(onClick = { viewModel.showCreateGroupDialog() }) {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = null,
                                    modifier = Modifier.padding(end = 4.dp)
                                )
                                Text("Create New Group")
                            }
                        }
                    }
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(vertical = 8.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(
                            items = sortedGroups,
                            key = { it.id }
                        ) { group ->
                            val index = sortedGroups.indexOf(group)
                            GroupSection(
                                group = group,
                                isEditMode = isEditMode,
                                isFirst = index == 0,
                                isLast = index == sortedGroups.size - 1,
                                onAppClick = { app -> viewModel.launchApp(context, app) },
                                onAppRemove = { app ->
                                    viewModel.removeAppFromGroup(group.id, app.packageName)
                                },
                                onAddApp = { viewModel.showAddAppToGroupDialog(group) },
                                onRename = { viewModel.showRenameGroupDialog(group) },
                                onDelete = { viewModel.deleteGroup(group) },
                                onMoveUp = { viewModel.moveGroupUp(group) },
                                onMoveDown = { viewModel.moveGroupDown(group) }
                            )
                        }

                        if (isEditMode) {
                            item {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Button(onClick = { viewModel.showCreateGroupDialog() }) {
                                        Icon(
                                            imageVector = Icons.Default.Add,
                                            contentDescription = null,
                                            modifier = Modifier.padding(end = 4.dp)
                                        )
                                        Text("Create New Group")
                                    }
                                }
                            }
                        }

                        item { Spacer(modifier = Modifier.height(80.dp)) }
                    }
                }
            }
        }
    }

    // Dialogs
    if (showCreateGroupDialog) {
        CreateGroupDialog(
            onConfirm = { viewModel.createGroup(it) },
            onDismiss = { viewModel.hideCreateGroupDialog() }
        )
    }

    renameGroupTarget?.let { group ->
        RenameGroupDialog(
            currentName = group.name,
            onConfirm = { newName -> viewModel.renameGroup(group, newName) },
            onDismiss = { viewModel.hideRenameGroupDialog() }
        )
    }

    addAppTarget?.let { group ->
        AddAppToGroupDialog(
            availableApps = installedApps.filter { app ->
                group.apps.none { it.packageName == app.packageName }
            },
            onAppSelected = { app -> viewModel.addAppToGroup(group, app) },
            onDismiss = { viewModel.hideAddAppToGroupDialog() }
        )
    }
}
