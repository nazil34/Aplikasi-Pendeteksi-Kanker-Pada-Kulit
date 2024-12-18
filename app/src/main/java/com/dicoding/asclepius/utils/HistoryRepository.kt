package com.dicoding.asclepius.utils

import android.app.Application
import com.dicoding.asclepius.local.HistoryDatabase
import com.dicoding.asclepius.local.HistoryEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class HistoryRepository(application: Application) {
    private val historyDao = HistoryDatabase.getDatabase(application).historyDao()

    suspend fun  addHistory(historyEntity: HistoryEntity){
        historyDao.addHistory(historyEntity)
    }

    suspend fun getHistory(): List<HistoryEntity> {
        return withContext(Dispatchers.IO) {
            historyDao.getHistory()
        }
    }

    suspend fun getHistoryLimit(): List<HistoryEntity> {
        return withContext(Dispatchers.IO) {
            historyDao.getHistorylimit()
        }
    }

}