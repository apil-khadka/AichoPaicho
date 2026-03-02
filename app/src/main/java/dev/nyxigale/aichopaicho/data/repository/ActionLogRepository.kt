package dev.nyxigale.aichopaicho.data.repository

import dev.nyxigale.aichopaicho.data.dao.ActionLogDao
import dev.nyxigale.aichopaicho.data.entity.ActionLog
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ActionLogRepository @Inject constructor(
    private val actionLogDao: ActionLogDao
) {
    fun getAllLogs(): Flow<List<ActionLog>> = actionLogDao.getAllLogs()

    fun getLogsByUserId(userId: String): Flow<List<ActionLog>> = actionLogDao.getLogsByUserId(userId)

    suspend fun insertLog(action: String, details: String?, userId: String?) {
        val log = ActionLog(
            userId = userId,
            action = action,
            details = details
        )
        actionLogDao.upsert(log)
    }

    suspend fun upsertAll(logs: List<ActionLog>) {
        actionLogDao.upsertAll(logs)
    }

    suspend fun getLogsUpdatedAfter(lastSyncTime: Long): List<ActionLog> {
        return actionLogDao.getLogsUpdatedAfter(lastSyncTime)
    }

    suspend fun updateUserId(oldUserId: String, newUserId: String) {
        actionLogDao.updateUserId(oldUserId, newUserId)
    }

    suspend fun deleteOldLogs(daysToKeep: Int = 30) {
        val threshold = System.currentTimeMillis() - (daysToKeep.toLong() * 24 * 60 * 60 * 1000)
        actionLogDao.deleteOldLogs(threshold)
    }
}
