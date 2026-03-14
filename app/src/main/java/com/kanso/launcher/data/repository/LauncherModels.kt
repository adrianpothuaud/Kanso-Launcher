package com.kanso.launcher.data.repository

/**
 * Runtime model representing an installed app from PackageManager.
 */
data class AppInfo(
    val packageName: String,
    val activityName: String,
    val label: String
)

/**
 * UI model representing a launcher group with its apps.
 */
data class Group(
    val id: Long,
    val name: String,
    val position: Int,
    val apps: List<GroupApp>
)

/**
 * UI model representing an app entry inside a group.
 */
data class GroupApp(
    val id: Long,
    val groupId: Long,
    val packageName: String,
    val activityName: String,
    val position: Int,
    val label: String
)
