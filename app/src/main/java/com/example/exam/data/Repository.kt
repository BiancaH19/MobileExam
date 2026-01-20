package com.example.exam.data

import android.util.Log
import com.example.exam.data.dto.CalorieLogAddRequest
import com.example.exam.data.dto.CalorieLogDetails
import com.example.exam.data.dto.CalorieLogSummary
import com.example.exam.data.network.ApiService
import com.example.exam.room.CalorieLog
import com.example.exam.room.LogDao
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class Repository(
    private val apiService: ApiService,
    private val logDao: LogDao
) {

    val logs: Flow<List<CalorieLogSummary>> = logDao.getAll().map { list ->
        list.map { e ->
            CalorieLogSummary(
                id = e.serverId ?: e.localId,
                date = e.date,
                type = e.type,
                category = e.category,
                amount = e.amount
            )
        }
    }

    /** A) GET /logs. Offline -> error + retry. On success, persist. */
    suspend fun fetchLogs() {
        logInteraction("SERVER", "GET /logs - start")
        try {
            val serverLogs = apiService.getLogs()
            logInteraction("SERVER", "GET /logs - success (${serverLogs.size})")

            logInteraction("DB", "clearAll calorie_logs")
            logDao.clearAll()

            val entities = serverLogs.map { dto ->
                CalorieLog(
                    serverId = dto.id,
                    date = dto.date,
                    amount = dto.amount,
                    type = dto.type,
                    category = dto.category,
                    description = dto.description
                )
            }
            logInteraction("DB", "insertAll calorie_logs (${entities.size})")
            logDao.insertAll(entities)

        } catch (e: Exception) {
            logInteraction("SERVER", "GET /logs - failed: ${e.message}")
            throw Exception("You are offline. Please retry.", e)
        }
    }

    /** B) GET /log/:id online-first + cache; offline fallback if cached. */
    suspend fun getLog(id: Int): Result<CalorieLogDetails> {
        logInteraction("SERVER", "GET /log/$id - start")
        return try {
            val dto = apiService.getLogById(id)
            logInteraction("SERVER", "GET /log/$id - success")

            val cached = CalorieLog(
                serverId = dto.id,
                date = dto.date,
                amount = dto.amount,
                type = dto.type,
                category = dto.category,
                description = dto.description
            )
            logInteraction("DB", "insert/update cached details serverId=$id")
            logDao.insert(cached)

            Result.success(dto)
        } catch (e: Exception) {
            logInteraction("SERVER", "GET /log/$id - failed: ${e.message}")
            logInteraction("DB", "try getByServerId($id)")
            val cached = logDao.getByServerId(id)

            if (cached != null) {
                logInteraction("DB", "cache HIT id=$id")
                Result.success(
                    CalorieLogDetails(
                        id = cached.serverId ?: id,
                        date = cached.date,
                        amount = cached.amount,
                        type = cached.type,
                        category = cached.category,
                        description = cached.description
                    )
                )
            } else {
                logInteraction("DB", "cache MISS id=$id")
                Result.failure(Exception("You are offline and this log is not cached yet."))
            }
        }
    }

    /** C) POST /log online-only. */
    suspend fun addLog(request: CalorieLogAddRequest): Result<CalorieLogDetails> {
        logInteraction("SERVER", "POST /log - start")
        return try {
            val dto = apiService.addLog(request)
            logInteraction("SERVER", "POST /log - success id=${dto.id}")

            // optional: keep cache consistent
            val entity = CalorieLog(
                serverId = dto.id,
                date = dto.date,
                amount = dto.amount,
                type = dto.type,
                category = dto.category,
                description = dto.description
            )
            logInteraction("DB", "insert new log after POST id=${dto.id}")
            logDao.insert(entity)

            Result.success(dto)
        } catch (e: Exception) {
            logInteraction("SERVER", "POST /log - failed: ${e.message}")
            Result.failure(Exception("Add is online-only. You appear to be offline."))
        }
    }

    /** D) DELETE /log/:id online-only. */
    suspend fun deleteLog(id: Int): Result<Unit> {
        logInteraction("SERVER", "DELETE /log/$id - start")
        return try {
            apiService.deleteLog(id)
            logInteraction("SERVER", "DELETE /log/$id - success")

            logInteraction("DB", "deleteByServerId($id)")
            logDao.deleteByServerId(id)

            Result.success(Unit)
        } catch (e: Exception) {
            logInteraction("SERVER", "DELETE /log/$id - failed: ${e.message}")
            Result.failure(Exception("Delete is online-only. You appear to be offline."))
        }
    }

    private fun logInteraction(layer: String, message: String) {
        Log.d("Repo-$layer", message)
    }
}
