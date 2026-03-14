package com.kanso.launcher.data.db

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.kanso.launcher.data.model.GroupAppEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface GroupAppDao {
    @Query("SELECT * FROM group_apps WHERE groupId = :groupId ORDER BY position")
    fun getAppsForGroup(groupId: Long): Flow<List<GroupAppEntity>>

    @Query("SELECT * FROM group_apps ORDER BY groupId, position")
    fun getAllGroupApps(): Flow<List<GroupAppEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGroupApp(app: GroupAppEntity): Long

    @Delete
    suspend fun deleteGroupApp(app: GroupAppEntity)

    @Query("DELETE FROM group_apps WHERE groupId = :groupId AND packageName = :packageName")
    suspend fun deleteByGroupAndPackage(groupId: Long, packageName: String)

    @Update
    suspend fun updateGroupApp(app: GroupAppEntity)

    @Query("DELETE FROM group_apps WHERE packageName = :packageName")
    suspend fun deleteByPackageName(packageName: String)
}
