package com.kanso.launcher.data.repository

import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ResolveInfo
import android.os.Build
import com.kanso.launcher.data.db.GroupAppDao
import com.kanso.launcher.data.db.GroupDao
import com.kanso.launcher.data.model.GroupAppEntity
import com.kanso.launcher.data.model.GroupEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

class LauncherRepository(
    private val groupDao: GroupDao,
    private val groupAppDao: GroupAppDao,
    private val packageManager: PackageManager
) {
    val groups: Flow<List<GroupEntity>> = groupDao.getAllGroups()
    val groupApps: Flow<List<GroupAppEntity>> = groupAppDao.getAllGroupApps()

    /**
     * Combined flow of groups with their apps resolved against installed apps.
     */
    val groupsWithApps: Flow<List<Group>> = combine(groups, groupApps) { groupList, appList ->
        val installedApps = getInstalledApps().associateBy { it.packageName }
        groupList.map { group ->
            val apps = appList
                .filter { it.groupId == group.id }
                .sortedBy { it.position }
                .mapNotNull { appEntity ->
                    val info = installedApps[appEntity.packageName]
                    if (info != null) {
                        GroupApp(
                            id = appEntity.id,
                            groupId = appEntity.groupId,
                            packageName = appEntity.packageName,
                            activityName = appEntity.activityName,
                            position = appEntity.position,
                            label = info.label
                        )
                    } else {
                        null
                    }
                }
            Group(
                id = group.id,
                name = group.name,
                position = group.position,
                apps = apps
            )
        }
    }

    fun getInstalledApps(): List<AppInfo> {
        val intent = Intent(Intent.ACTION_MAIN, null).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }
        val resolveInfoList: List<ResolveInfo> = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            packageManager.queryIntentActivities(
                intent,
                PackageManager.ResolveInfoFlags.of(0L)
            )
        } else {
            @Suppress("DEPRECATION")
            packageManager.queryIntentActivities(intent, 0)
        }
        return resolveInfoList
            .map { ri ->
                AppInfo(
                    packageName = ri.activityInfo.packageName,
                    activityName = ri.activityInfo.name,
                    label = ri.loadLabel(packageManager).toString()
                )
            }
            .sortedBy { it.label.lowercase() }
    }

    suspend fun createGroup(name: String, position: Int): Long {
        return groupDao.insertGroup(GroupEntity(name = name, position = position))
    }

    suspend fun updateGroup(group: GroupEntity) {
        groupDao.updateGroup(group)
    }

    suspend fun deleteGroup(group: GroupEntity) {
        groupDao.deleteGroup(group)
    }

    suspend fun addAppToGroup(
        groupId: Long,
        packageName: String,
        activityName: String,
        position: Int
    ): Long {
        return groupAppDao.insertGroupApp(
            GroupAppEntity(
                groupId = groupId,
                packageName = packageName,
                activityName = activityName,
                position = position
            )
        )
    }

    suspend fun removeAppFromGroup(groupId: Long, packageName: String) {
        groupAppDao.deleteByGroupAndPackage(groupId, packageName)
    }

    suspend fun updateGroupApp(app: GroupAppEntity) {
        groupAppDao.updateGroupApp(app)
    }

    suspend fun updateGroupPositions(groups: List<GroupEntity>) {
        groups.forEach { groupDao.updateGroup(it) }
    }

    suspend fun updateAppPositions(apps: List<GroupAppEntity>) {
        apps.forEach { groupAppDao.updateGroupApp(it) }
    }
}
