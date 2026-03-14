package com.kanso.launcher.viewmodel

import android.app.Application
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.kanso.launcher.data.db.AppDatabase
import com.kanso.launcher.data.model.GroupAppEntity
import com.kanso.launcher.data.model.GroupEntity
import com.kanso.launcher.data.repository.AppInfo
import com.kanso.launcher.data.repository.Group
import com.kanso.launcher.data.repository.GroupApp
import com.kanso.launcher.data.repository.LauncherRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class LauncherViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    private val repository = LauncherRepository(
        db.groupDao(),
        db.groupAppDao(),
        application.packageManager
    )

    // --- Groups with apps ---
    val groups: StateFlow<List<Group>> = repository.groupsWithApps
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // --- All installed apps (loaded once) ---
    private val _installedApps = MutableStateFlow<List<AppInfo>>(emptyList())
    val installedApps: StateFlow<List<AppInfo>> = _installedApps.asStateFlow()

    // --- Edit mode ---
    private val _isEditMode = MutableStateFlow(false)
    val isEditMode: StateFlow<Boolean> = _isEditMode.asStateFlow()

    // --- Settings visibility ---
    private val _showSettings = MutableStateFlow(false)
    val showSettings: StateFlow<Boolean> = _showSettings.asStateFlow()

    // --- Search ---
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _showSearch = MutableStateFlow(false)
    val showSearch: StateFlow<Boolean> = _showSearch.asStateFlow()

    val searchResults: StateFlow<List<AppInfo>> = combine(_searchQuery, _installedApps) { query, apps ->
        if (query.isBlank()) emptyList()
        else apps.filter { it.label.contains(query, ignoreCase = true) }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // --- Dialog state ---
    private val _showCreateGroupDialog = MutableStateFlow(false)
    val showCreateGroupDialog: StateFlow<Boolean> = _showCreateGroupDialog.asStateFlow()

    private val _renameGroupTarget = MutableStateFlow<Group?>(null)
    val renameGroupTarget: StateFlow<Group?> = _renameGroupTarget.asStateFlow()

    // --- Add app to group ---
    private val _addAppToGroupTarget = MutableStateFlow<Group?>(null)
    val addAppToGroupTarget: StateFlow<Group?> = _addAppToGroupTarget.asStateFlow()

    init {
        loadInstalledApps()
    }

    private fun loadInstalledApps() {
        viewModelScope.launch {
            val apps = withContext(Dispatchers.IO) {
                repository.getInstalledApps()
            }
            _installedApps.value = apps
        }
    }

    fun refreshInstalledApps() {
        loadInstalledApps()
    }

    // --- Edit mode ---
    fun toggleEditMode() {
        _isEditMode.value = !_isEditMode.value
    }

    fun exitEditMode() {
        _isEditMode.value = false
    }

    // --- Settings ---
    fun toggleSettings() {
        _showSettings.value = !_showSettings.value
    }

    // --- Search ---
    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun showSearch() {
        _showSearch.value = true
        _searchQuery.value = ""
    }

    fun hideSearch() {
        _showSearch.value = false
        _searchQuery.value = ""
    }

    // --- Group management ---
    fun showCreateGroupDialog() {
        _showCreateGroupDialog.value = true
    }

    fun hideCreateGroupDialog() {
        _showCreateGroupDialog.value = false
    }

    fun createGroup(name: String) {
        if (name.isBlank()) return
        viewModelScope.launch {
            val currentGroups = groups.value
            val position = currentGroups.size
            repository.createGroup(name.trim(), position)
        }
        _showCreateGroupDialog.value = false
    }

    fun showRenameGroupDialog(group: Group) {
        _renameGroupTarget.value = group
    }

    fun hideRenameGroupDialog() {
        _renameGroupTarget.value = null
    }

    fun renameGroup(group: Group, newName: String) {
        if (newName.isBlank()) return
        viewModelScope.launch {
            repository.updateGroup(
                GroupEntity(id = group.id, name = newName.trim(), position = group.position)
            )
        }
        _renameGroupTarget.value = null
    }

    fun deleteGroup(group: Group) {
        viewModelScope.launch {
            repository.deleteGroup(
                GroupEntity(id = group.id, name = group.name, position = group.position)
            )
            // Re-index remaining groups
            val remaining = groups.value
                .filter { it.id != group.id }
                .sortedBy { it.position }
                .mapIndexed { index, g ->
                    GroupEntity(id = g.id, name = g.name, position = index)
                }
            repository.updateGroupPositions(remaining)
        }
    }

    fun moveGroupUp(group: Group) {
        viewModelScope.launch {
            val currentGroups = groups.value.sortedBy { it.position }
            val index = currentGroups.indexOfFirst { it.id == group.id }
            if (index <= 0) return@launch
            val updated = currentGroups.toMutableList()
            val prev = updated[index - 1]
            updated[index - 1] = updated[index]
            updated[index] = prev
            val reindexed = updated.mapIndexed { i, g ->
                GroupEntity(id = g.id, name = g.name, position = i)
            }
            repository.updateGroupPositions(reindexed)
        }
    }

    fun moveGroupDown(group: Group) {
        viewModelScope.launch {
            val currentGroups = groups.value.sortedBy { it.position }
            val index = currentGroups.indexOfFirst { it.id == group.id }
            if (index < 0 || index >= currentGroups.size - 1) return@launch
            val updated = currentGroups.toMutableList()
            val next = updated[index + 1]
            updated[index + 1] = updated[index]
            updated[index] = next
            val reindexed = updated.mapIndexed { i, g ->
                GroupEntity(id = g.id, name = g.name, position = i)
            }
            repository.updateGroupPositions(reindexed)
        }
    }

    // --- App management ---
    fun showAddAppToGroupDialog(group: Group) {
        _addAppToGroupTarget.value = group
    }

    fun hideAddAppToGroupDialog() {
        _addAppToGroupTarget.value = null
    }

    fun addAppToGroup(group: Group, app: AppInfo) {
        viewModelScope.launch {
            val currentApps = groups.value
                .find { it.id == group.id }
                ?.apps ?: emptyList()
            val alreadyInGroup = currentApps.any { it.packageName == app.packageName }
            if (alreadyInGroup) return@launch
            repository.addAppToGroup(
                groupId = group.id,
                packageName = app.packageName,
                activityName = app.activityName,
                position = currentApps.size
            )
        }
        _addAppToGroupTarget.value = null
    }

    fun removeAppFromGroup(groupId: Long, packageName: String) {
        viewModelScope.launch {
            repository.removeAppFromGroup(groupId, packageName)
        }
    }

    fun moveApp(app: GroupApp, fromGroupId: Long, toGroupId: Long) {
        viewModelScope.launch {
            repository.removeAppFromGroup(fromGroupId, app.packageName)
            val targetGroup = groups.value.find { it.id == toGroupId } ?: return@launch
            repository.addAppToGroup(
                groupId = toGroupId,
                packageName = app.packageName,
                activityName = app.activityName,
                position = targetGroup.apps.size
            )
        }
    }

    // --- Launch app ---
    fun launchApp(context: Context, packageName: String, activityName: String) {
        try {
            val intent = Intent(Intent.ACTION_MAIN).apply {
                addCategory(Intent.CATEGORY_LAUNCHER)
                component = ComponentName(packageName, activityName)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)
            }
            context.startActivity(intent)
        } catch (e: Exception) {
            // App may have been uninstalled; refresh the list
            refreshInstalledApps()
        }
    }

    fun launchApp(context: Context, app: AppInfo) {
        launchApp(context, app.packageName, app.activityName)
    }

    fun launchApp(context: Context, app: GroupApp) {
        launchApp(context, app.packageName, app.activityName)
    }
}
