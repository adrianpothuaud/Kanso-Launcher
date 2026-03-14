package com.kanso.launcher.ui.screen

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.kanso.launcher.ui.components.CreateGroupDialog
import com.kanso.launcher.ui.components.RenameGroupDialog
import com.kanso.launcher.viewmodel.LauncherViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: LauncherViewModel,
    onBack: () -> Unit
) {
    val groups by viewModel.groups.collectAsState()
    val isEditMode by viewModel.isEditMode.collectAsState()
    val showCreateGroupDialog by viewModel.showCreateGroupDialog.collectAsState()
    val renameGroupTarget by viewModel.renameGroupTarget.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
        ) {
            // Edit Mode toggle
            ListItem(
                headlineContent = { Text("Edit Mode") },
                supportingContent = { Text("Rearrange and manage groups") },
                trailingContent = {
                    Switch(
                        checked = isEditMode,
                        onCheckedChange = { viewModel.toggleEditMode() }
                    )
                }
            )
            HorizontalDivider()

            // Groups Section
            Text(
                text = "Groups",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(start = 16.dp, top = 16.dp, bottom = 8.dp)
            )

            groups.sortedBy { it.position }.forEach { group ->
                ListItem(
                    headlineContent = { Text(group.name) },
                    supportingContent = {
                        val count = group.apps.size
                        Text("$count app${if (count == 1) "" else "s"}")
                    },
                    trailingContent = {
                        IconButton(onClick = { viewModel.showRenameGroupDialog(group) }) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = "Rename group"
                            )
                        }
                    }
                )
            }

            Button(
                onClick = { viewModel.showCreateGroupDialog() },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = null,
                    modifier = Modifier.padding(end = 8.dp)
                )
                Text("Create New Group")
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

            // About Section
            Text(
                text = "About",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(start = 16.dp, top = 8.dp, bottom = 8.dp)
            )
            ListItem(
                headlineContent = { Text("Kanso Launcher") },
                supportingContent = { Text("A minimalist Android launcher") }
            )

            Spacer(modifier = Modifier.height(32.dp))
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
}
