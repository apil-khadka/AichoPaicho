package dev.nyxigale.aichopaicho.data.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import dev.nyxigale.aichopaicho.data.entity.ActionLog
import kotlinx.coroutines.flow.Flow

@Dao
interface ActionLogDao {
    @Upsert
    suspend fun upsert(log: ActionLog)

    @Upsert
    suspend fun upsertAll(logs: List<ActionLog>)

    @Query("SELECT * FROM action_logs WHERE isDeleted = 0 ORDER BY timestamp DESC")
    fun getAllLogs(): Flow<List<ActionLog>>

    @Query("SELECT * FROM action_logs WHERE userId = :userId AND isDeleted = 0 ORDER BY timestamp DESC")
    fun getLogsByUserId(userId: String): Flow<List<ActionLog>>

    @Query("SELECT * FROM action_logs WHERE updatedAt > :lastSyncTime")
    suspend fun getLogsUpdatedAfter(lastSyncTime: Long): List<ActionLog>

    @Query("UPDATE action_logs SET userId = :newUserId WHERE userId = :oldUserId")
    suspend fun updateUserId(oldUserId: String, newUserId: String)

    @Query("DELETE FROM action_logs WHERE timestamp < :threshold")
    suspend fun deleteOldLogs(threshold: Long)
}
